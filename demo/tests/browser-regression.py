from pathlib import Path
from playwright.sync_api import sync_playwright
import json
import argparse
import os
import shutil
D=Path(__file__).resolve().parents[1];html=(D/'index.html').read_text(encoding='utf-8')
parser=argparse.ArgumentParser(description='Browser content-load regression of the generated HTML')
parser.add_argument('--report',type=Path)
args=parser.parse_args()
executable=os.environ.get('QSP_CHROMIUM') or shutil.which('chromium')
launch={'headless':True,'args':['--disable-dev-shm-usage']}
if executable: launch['executable_path']=executable
if hasattr(os,'geteuid') and os.geteuid()==0: launch['args'].append('--no-sandbox')
results={'mode':'Chromium set_content','checks':[],'limitations':['内容加载测试不验证 file:// 或 HTTP 独立窗口、刷新与真实跨窗口存储；使用独立 window-regression.py 检查 HTTP。','不代表全部正式业务、经济或异常分支验收'],'pageerrors':[],'external_requests':[]}
def check(label,value=True):
    if not value:raise AssertionError(label)
    results['checks'].append(label);print('PASS',label,flush=True)
with sync_playwright() as pw:
    b=pw.chromium.launch(**launch)
    c=b.new_context(viewport={'width':1440,'height':900})
    q=c.new_page();q.on('pageerror',lambda e:results['pageerrors'].append(str(e)));q.on('request',lambda r:results['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
    q.set_content(html,wait_until='load');q.locator('.home-dashboard').wait_for(timeout=5000)
    check('H04 公共首页实际渲染',q.locator('.home-dashboard').count()==1)
    q.evaluate("switchPage('settings')");check('公共设置实际渲染',q.locator('.home-settings').count()==1)
    q.evaluate("view.sym='BTC';view.page='market';view.tab='';draw()")
    q.locator('#candles').wait_for(timeout=5000);q.wait_for_timeout(200)
    check('M05 图表和成交量占比',q.locator('#ratioTrack').count()==1)
    canvas=q.locator('#candles').bounding_box();x=canvas['x']+canvas['width']*.45;y=canvas['y']+canvas['height']*.4
    q.mouse.move(x,y);q.wait_for_timeout(120);first=q.evaluate('Number(view.offset)');q.mouse.down();q.mouse.move(x+90,y,steps=8);q.mouse.up();q.wait_for_timeout(250)
    check('图表真实鼠标拖动历史',q.evaluate('view.offset')>first)
    zoom=q.evaluate('view.zoom');q.mouse.wheel(0,-120);q.wait_for_timeout(400);check('图表滚轮缩放',q.evaluate('view.zoom')>zoom)
    q.mouse.move(5,5)
    for pg in ['strategy','trading','portfolio','backtest','shadow']:
        q.locator(f'.nav-item[data-action="page"][data-id="{pg}"]').click()
        check('模块导航 '+pg,q.locator(f'.nav-item[data-id="{pg}"]').get_attribute('aria-current')=='page' and len(q.locator('#main').inner_text())>40)
    q.locator('.nav-item[data-id="strategy"]').click();q.locator('#strategySearch').fill('趋势确认')
    check('策略搜索', '趋势确认' in q.locator('#strategyResults').inner_text() and '均线与回吐' not in q.locator('#strategyResults').inner_text())
    q.locator('#strategySearch').fill('');q.locator('[data-action="tab"][data-id="应用快照"]').click();q.locator('[data-action="snapshotDetail"]').first.click()
    check('快照详情',q.locator('dialog[open]').count()==1 and '应用快照详情' in q.locator('dialog').inner_text())
    q.locator('dialog [data-action="close"]').first.click();q.locator('[data-action="tab"][data-id="策略管理"]').click()
    old=q.evaluate("JSON.stringify({snapshots:state.pairs.BTC.snapshots,real:state.pairs.BTC.real})")
    q.locator('[data-action="newStrategy"]').click();check('新版策略编辑器',q.locator('.str-editor').count()==1)
    q.locator('[data-bind="name"]').fill('QSP 浏览器回归策略');q.locator('[data-action="saveEditor"]').click();q.locator('#strategyResults').wait_for(timeout=4000)
    check('策略保存', 'QSP 浏览器回归策略' in q.locator('#strategyResults').inner_text())
    check('保存不改原运行及快照',q.evaluate("JSON.stringify({snapshots:state.pairs.BTC.snapshots,real:state.pairs.BTC.real})")==old)
    q.locator('.nav-item[data-id="portfolio"]').click();q.locator('[role="tab"][data-id="运行配置"]').click()
    orders=q.evaluate('JSON.stringify(state.pairs.BTC.real.orders)');plan=q.evaluate('JSON.stringify(state.pairs.BTC.real.schedule??null)')
    q.locator('[data-action="control"][data-id="pause"]').click();q.locator('[data-action="runConfirmControl"]').click()
    check('独立暂停确认',q.evaluate("state.pairs.BTC.real.phase==='已暂停'&&state.pairs.BTC.real.roundFence==='CLOSED'"))
    source=q.evaluate("state.pairs.BTC.strategies.find(s=>s.name==='QSP 浏览器回归策略').id")
    def apply():
        q.locator('#main [data-action="apply"]').first.click();q.locator('#applySource').select_option(source);q.locator('[data-action="applyPreview"]').click();q.locator('[data-action="applyConfirm"]').wait_for(timeout=3000)
    count=q.evaluate('state.pairs.BTC.snapshots.length');apply();q.locator('[data-action="applyConfirm"]').click()
    check('应用独立确认与快照增加',q.evaluate('state.pairs.BTC.snapshots.length')==count+1 and q.evaluate("state.pairs.BTC.real.phase==='已暂停'"))
    check('原订单和固定计划保持',q.evaluate('JSON.stringify(state.pairs.BTC.real.orders)')==orders and q.evaluate('JSON.stringify(state.pairs.BTC.real.schedule??null)')==plan)
    rev=q.evaluate('state.rev');count=q.evaluate('state.pairs.BTC.snapshots.length');apply();check('同源同配置无变化预览','无实际改动' in q.locator('dialog').inner_text());q.locator('[data-action="applyConfirm"]').click()
    check('NO_CHANGE 不新增快照或修订',q.evaluate('state.rev')==rev and q.evaluate('state.pairs.BTC.snapshots.length')==count)
    q.locator('[data-action="control"][data-id="resume"]').click();check('旧周期缺证不自动补计划','固定评估计划未记录' in q.locator('dialog').inner_text());q.locator('dialog [data-action="close"]').first.click()
    q.locator('.nav-item[data-id="strategy"]').click()
    for width,height in [(1280,800),(390,844)]:
        q.set_viewport_size({'width':width,'height':height});q.wait_for_timeout(250);check(f'{width}×{height} 策略页面渲染',q.locator('.strategy-library').is_visible())
    check('无 pageerror',not results['pageerrors']);check('无外部网络请求',not results['external_requests'])
    c.close();b.close()
results['status']='PASS';results['count']=len(results['checks'])
if args.report: args.report.write_text(json.dumps(results,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print(json.dumps(results,ensure_ascii=False,indent=2))
