"""UX05-E actual Chromium content-load result detail checks; no new fixture data or formal engine claims."""
from pathlib import Path
import argparse, json, hashlib, os, shutil
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]
p=argparse.ArgumentParser();p.add_argument('--report',type=Path);p.add_argument('--baseline',type=Path,required=True);p.add_argument('--screenshots',type=Path);a=p.parse_args()
html=(D/'index.html').read_text(encoding='utf-8')
report={'mode':'Chromium set_content','status':'FAIL','checks':[],'pageerrors':[],'external_requests':[],'sha256':hashlib.sha256((D/'index.html').read_bytes()).hexdigest(),'limitations':['原曲线合成示意，非逐时实际回测。结果异常样本仅在测试进程注入。','未验证独立 HTTP/file://、真实窗口、刷新持久化、跨窗口通信及正式回测算法、经济与事务。']}
def comparison_rows(pg):
    return pg.locator('#main .data-table tbody tr').evaluate_all('rows=>rows.map(r=>{const c=[...r.cells];return [c[0].querySelector(".bt-compare-name")?.textContent??c[0].textContent,c[1].querySelector(".pill")?.textContent??c[1].textContent,...c.slice(2).map(x=>x.textContent)]})')

def check(label,condition):
    if not condition:raise AssertionError(label)
    report['checks'].append(label);print('PASS',label,flush=True)
opts={'headless':True,'args':['--disable-dev-shm-usage','--no-sandbox']}
if os.getenv('QSP_CHROMIUM') or shutil.which('chromium'):opts['executable_path']=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
try:
 with sync_playwright() as pw:
    b=pw.chromium.launch(**opts);q=b.new_page(viewport={'width':1440,'height':900});q.goto("about:blank?scenario=default",wait_until="load");q.set_default_timeout(5000)
    q.on('pageerror',lambda e:report['pageerrors'].append(str(e)));q.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
    q.set_content(html,wait_until='load')
    def go(sym='BTC',tab='回测结果'):q.evaluate('([z,t])=>{view.sym=z;view.page="backtest";view.tab=t;view.resultTask="";view.resultChild="";draw()}',[sym,tab])
    def state():return q.evaluate('JSON.stringify(state)')
    def act(k,i=None):return q.locator(f'#main [data-action="{k}"]'+(f'[data-id="{i}"]' if i is not None else ''))
    def close():q.locator('#modalClose').click();q.locator('dialog[open]').wait_for(state='hidden')
    def metric(k):return q.locator('.result-summary dt').filter(has_text=k).locator('xpath=following-sibling::dd[1]').inner_text()
    def shot(n):
        if a.screenshots:a.screenshots.mkdir(parents=True,exist_ok=True);q.wait_for_timeout(300);q.screenshot(path=str(a.screenshots/f'QSP_UX05E_{n}.png'))
    go();old=state();q.wait_for_timeout(350)
    check('净收益主数字直接来自原pnl','+342.60' in q.locator('.bt-result-metrics .metric-value').inner_text())
    check('NAV收益直接来自原nav','+3.43%' in q.locator('.bt-result-return').inner_text())
    check('期末权益直接来自原记录',metric('期末虚拟权益')=='10,342.60 U')
    check('原记录最大回撤不从曲线反推',metric('记录最大回撤')=='2.31%')
    check('原成交统计、剩余资产、固定费率',metric('成交统计')=='18 笔' and metric('期末剩余基础资产')=='0.013 BTC' and metric('模拟买 / 卖费率')=='0.08% / 0.08%')
    check('起止权益、币种及日期明确','10,000.00 U' in q.locator('.bt-chart-endpoints').inner_text() and '10,342.60 U' in q.locator('.bt-chart-endpoints').inner_text() and '2026-11-01 — 2026-11-08' in q.locator('.bt-curve-caption').inner_text())
    check('原曲线标为合成且非逐时历史','合成示意' in q.locator('.chartbox').inner_text() and '非逐时历史' in q.locator('.bt-curve-caption').inner_text() and q.locator('.chartbox polyline').count()==1)
    check('结果浏览只读',state()==old)
    check('1440x900保持原同任务比较首屏',q.locator('.bt-workspace .data-table tbody tr').last.bounding_box()['y']+q.locator('.bt-workspace .data-table tbody tr').last.bounding_box()['height']<=q.locator('#main').bounding_box()['y']+q.locator('#main').bounding_box()['height']+1)
    shot('results')
    act('btConfig','BTC-BT-001|BT-RUN-1').click();txt=q.locator('dialog').inner_text()
    check('固定依据准确原子运行、数据集及交易对',all(x in txt for x in ['BTC-BT-001','BT-RUN-1','BTC-D-001','BTC/USDT','2026-11-01 — 2026-11-08']))
    check('固定输入、预算容量与两费率独立展示',all(x in txt for x in ['独立初始虚拟本金','10,000.00 U','固定预算 B','1,000.00 U','目标容量','0.08% / 0.08%']))
    check('旧原源及计划缺证不补造',q.locator('.bt-result-basis-grid').inner_text().count('未记录')>=2 and '待核' in txt)
    check('完整原配置及证据边界',q.locator('.bt-result-fixed').is_visible() and '不能用于逐时收益' in txt and '累计费用' in txt and '不补造' in txt)
    shot('fixed_basis');close();check('固定详情关闭不改变模型',state()==old)
    act('resultSelect','BTC-BT-001|BT-RUN-2').click();check('原第二策略独立结果准确显示','BT-RUN-2' in q.locator('.bt-result-context').inner_text() and metric('期末虚拟权益')=='10,108.20 U' and state()==old)
    act('btConfig','BTC-BT-001|BT-RUN-2').click();check('第二策略固定配置准确身份','BT-RUN-2' in q.locator('.bt-result-basis').inner_text() and 'BT-RUN-1' not in q.locator('.bt-result-basis').inner_text());close()
    act('reuseTask','BTC-BT-001').click();check('原设置新建仍为独立任务表单',q.locator('[name=buyFee]').input_value()=='0.08' and '原设置' in q.locator('#dialogTitle').inner_text());q.locator('#cancelOp').click();check('取消重建无写入',state()==old)
    # Missing/stale identities and original dataset warning. Test-only changes to state.
    q.evaluate('view.resultChild="MISSING";draw()');check('指定子运行失效不退回其他结果','原指定结果不可取' in q.locator('#main').inner_text() and q.locator('.result-summary').count()==0);act('resultSelect','BTC-BT-001|').click();check('明确返回可用原结果','BT-RUN-1' in q.locator('.bt-result-context').inner_text() and state()==old)
    q.evaluate('view.resultTask="MISSING";draw()');check('指定任务失效不偷换其他任务',q.locator('.empty-state h2').inner_text()=='原指定结果不可取');act('resultSelect','BTC-BT-001|').click()
    q.evaluate('p().datasets[0].deleted=true;p().datasets[0].status="正文已删除";draw()');old=state();check('删除正文保留原结果和复现限制','无法保证精确复现' in q.locator('#main').inner_text() and metric('期末虚拟权益')=='10,342.60 U');act('btConfig','BTC-BT-001|BT-RUN-1').click();check('删除状态在固定依据中明确','正文已删除' in q.locator('.bt-result-basis').inner_text() and state()==old);close()
    q.evaluate('p().datasets=[];draw()');check('数据集不存在明确待核','原数据集身份待核' in q.locator('#main').inner_text() and metric('期末虚拟权益')=='10,342.60 U')
    # Explicit zero values remain known, missing or invalid fields never become zero.
    q.evaluate('p().tasks[0].children[0].result={equity:10000,pnl:0,nav:1,drawdown:0,trades:0,held:0};draw()');old=state();check('真实零值保留且中性',q.locator('.bt-result-metrics .metric-value').inner_text().strip().startswith('0.00') and 'muted' in q.locator('.bt-result-metrics .metric-value').get_attribute('class') and metric('记录最大回撤')=='0.00%' and metric('成交统计')=='0 笔' and metric('期末剩余基础资产')=='0 BTC');check('零收益非无记录',q.locator('.bt-result-return strong').inner_text()=='0.00%' and q.locator('.chartbox svg').count()==1 and state()==old)
    q.evaluate('p().tasks[0].children[0].result={equity:9700,pnl:-300,nav:0.97,drawdown:0.045,trades:9,held:.004};draw()');old=state();check('负收益红色语义及原负NAV','-300.00' in q.locator('.bt-result-metrics .metric-value').inner_text() and 'bad' in q.locator('.bt-result-metrics .metric-value').get_attribute('class') and q.locator('.bt-result-return strong').inner_text()=='-3.00%' and q.locator('.bt-curve.bad').count()==1);check('负收益记录不改变回撤或成交事实',metric('记录最大回撤')=='4.50%' and metric('成交统计')=='9 笔' and state()==old);shot('loss_sample')
    q.evaluate('p().tasks[0].children[0].result={equity:null,pnl:null,nav:null,drawdown:null,trades:null,held:null};p().tasks[0].children[0].status="待核";draw()');old=state();check('待核部分记录不冒充正常完成','不是正常完成状态' in q.locator('#main').inner_text() and '待核' in q.locator('.bt-result-context').inner_text());check('缺少起止依据不画假曲线',q.locator('.chartbox svg').count()==0 and '曲线不可用' in q.locator('.bt-curve-unavailable').inner_text());check('全部缺失指标显示不可用',q.locator('.bt-result-metrics .metric-value').inner_text()=='—' and q.locator('.bt-result-return strong').inner_text()=='—' and all(metric(k)=='—' for k in ['期末虚拟权益','记录最大回撤','成交统计','期末剩余基础资产']) and 'NaN' not in q.locator('#main').inner_text());check('比较原记录缺失值不补零',q.locator('.bt-workspace .data-table tbody tr').first.locator('td').all_text_contents()[2:6]==['—','—','—','—'] and state()==old);shot('missing_sample')
    q.evaluate('p().tasks[0].children[0].result={equity:10000,pnl:"42",nav:NaN,drawdown:Infinity,trades:null,held:null};p().tasks[0].buyFee=null;p().tasks[0].sellFee=0;draw()');check('非数值与非有限字段不当作经济事实',q.locator('.bt-result-metrics .metric-value').inner_text()=='—' and metric('记录最大回撤')=='—' and metric('模拟买 / 卖费率')=='— / 0.00%')
    go('SOL');check('空币种不暴露BTC结果',q.locator('.empty-state').is_visible() and 'BTC-BT-001' not in q.locator('#main').inner_text())
    # Fresh clean pages; exact prior model, chart data, comparison values, untouched two tabs and shared task config modal.
    base=b.new_page(viewport={'width':1440,'height':900});base.goto("about:blank?scenario=default",wait_until="load");base.set_content(a.baseline.read_text(encoding='utf-8'));comp=b.new_page(viewport={'width':1440,'height':900});comp.goto("about:blank?scenario=default",wait_until="load");comp.set_content(html)
    for pg in (base,comp):pg.evaluate('view.sym="BTC";view.page="backtest";view.tab="回测结果";draw()')
    check('原UX05-D结果记录逐字不变',base.evaluate('JSON.stringify(p().tasks)')==comp.evaluate('JSON.stringify(p().tasks)'))
    check('原生成曲线点逐字不变',base.locator('.chartbox polyline').get_attribute('points')==comp.locator('.chartbox polyline').get_attribute('points'))
    check('同任务比较原记录值与顺序保持',comparison_rows(base)==comparison_rows(comp))
    for tab in ['回测任务','数据集管理']:
        for pg in (base,comp):pg.evaluate('(t)=>{view.tab=t;draw()}',tab)
        check('未调整区域DOM逐字一致：'+tab,base.locator('#main').inner_html()==comp.locator('#main').inner_html())
    for pg in (base,comp):pg.evaluate('view.tab="回测任务";draw()');pg.locator('#main [data-action=btConfig]').first.click()
    check('原任务固定配置弹窗保持',base.locator('.modalbody').inner_html()==comp.locator('.modalbody').inner_html());base.close();comp.close()
    # Actual small viewport rendering using clean original state.
    q.close();q=b.new_page(viewport={'width':1280,'height':720});q.goto("about:blank?scenario=default",wait_until="load");q.on('pageerror',lambda e:report['pageerrors'].append(str(e)));q.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None);q.set_content(html);go();old=state()
    for w,h in [(1280,720),(390,680)]:
        q.set_viewport_size({'width':w,'height':h});q.wait_for_timeout(300)
        check(f'{w}×{h} 结果页面无横向溢出',q.evaluate('document.documentElement.scrollWidth===document.documentElement.clientWidth&&document.querySelector("#main").scrollWidth===document.querySelector("#main").clientWidth'))
        act('btConfig').click();check(f'{w}×{h} 固定详情可滚动且关闭可达',q.locator('#infoClose').is_visible() and q.locator('.modalbody').evaluate('(e)=>e.scrollWidth<=e.clientWidth+1') and q.locator('#infoClose').bounding_box()['y']+q.locator('#infoClose').bounding_box()['height']<=h);close()
    check('窄屏只读操作不写入',state()==old);check('无脚本异常',not report['pageerrors']);check('无外部请求',not report['external_requests']);b.close()
 report['status']='PASS'
finally:
 report['count']=len(report['checks'])
 if a.report:a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
 print(json.dumps(report,ensure_ascii=False,indent=2))
