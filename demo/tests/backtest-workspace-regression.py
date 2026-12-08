"""UX05-A targeted Chromium content-load checks. No real window/storage claims."""
from pathlib import Path
import argparse, json, hashlib, os, shutil
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]
p=argparse.ArgumentParser();p.add_argument('--report',type=Path);p.add_argument('--baseline',type=Path);a=p.parse_args()
html=(D/'index.html').read_text(encoding='utf-8')
report={'mode':'Chromium set_content','status':'FAIL','checks':[],'pageerrors':[],'external_requests':[],'sha256':hashlib.sha256((D/'index.html').read_bytes()).hexdigest(),'limitations':['本地内容加载，不代表独立 HTTP/file:// 窗口、真实跨窗口存储、正式模型、真实数据获取或工程验收。','状态设置仅用于测试场景；候选原夹具未修改。']}
def check(label,cond):
    if not cond: raise AssertionError(label)
    report['checks'].append(label); print('PASS',label,flush=True)
opts={'headless':True,'args':['--disable-dev-shm-usage','--no-sandbox']}
if os.getenv('QSP_CHROMIUM') or shutil.which('chromium'):opts['executable_path']=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
try:
 with sync_playwright() as pw:
    b=pw.chromium.launch(**opts);q=b.new_page(viewport={'width':1440,'height':900});q.goto("about:blank?scenario=default",wait_until="load");q.set_default_timeout(5000)
    q.on('pageerror',lambda e:report['pageerrors'].append(str(e)))
    q.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
    q.set_content(html,wait_until='load')
    def state():return q.evaluate('JSON.stringify(state)')
    def tab(t):q.locator(f'[role="tab"][data-id="{t}"]').click()
    def go(sym,t='回测结果'):q.evaluate('([z,t])=>{view.sym=z;view.page="backtest";view.tab=t;view.resultTask="";view.resultChild="";draw()}',[sym,t])
    def action(act):return q.locator(f'#main [data-action="{act}"]')
    def preview():
        old=state();q.locator('#confirmOp').click();check('预览无写入：'+q.locator('#dialogTitle').inner_text(),state()==old and q.locator('#preview').is_visible());return old
    def commit():q.locator('#confirmOp').click();q.locator('dialog[open]').wait_for(state='hidden')
    def close():q.locator('#modalClose').click()
    def advance():
        q.locator('.top-actions [data-action="demoTools"]').click();q.locator('dialog [data-action="advanceTask"]').click();q.locator('dialog[open]').wait_for(state="hidden")
    go('BTC');old=state();q.wait_for_timeout(400)
    check('三页入口及默认结果',q.locator('[role="tab"]').all_text_contents()==['回测结果','回测任务','数据集管理'] and q.locator('[aria-selected="true"]').inner_text()=='回测结果')
    check('固定币种身份',q.locator('.bt-head .strategy-symbol').inner_text()=='BTC/USDT')
    check('本币种数据集/任务/结果计数',q.locator('.bt-overview-item>strong').all_text_contents()==['1','1','2'])
    check('历史槽空闲',q.locator('.bt-slot .pill').inner_text()=='空闲')
    check('原结果经济数值保持','10,342.60' in q.locator('.result-summary').inner_text() and '+342.60' in q.locator('.result-summary').inner_text())
    check('准确子运行与状态','BTC-BT-001 / BT-RUN-1' in q.locator('.bt-result-context').inner_text() and '已完成' in q.locator('.bt-result-context').inner_text())
    check('曲线明确是合成示意','合成示意' in q.locator('.chartbox').inner_text() and q.locator('.chartbox svg').count()==1)
    check('1440x900 同任务比较两条记录位于首屏',q.locator('.bt-workspace .data-table tbody tr').count()==2 and q.locator('.bt-workspace .data-table tbody tr').last.bounding_box()['y']+q.locator('.bt-workspace .data-table tbody tr').last.bounding_box()['height']<=q.locator('#main').bounding_box()['y']+q.locator('#main').bounding_box()['height']+1)
    check('没有其他结果时不显示空表',q.get_by_role('heading',name='其他任务结果').count()==0)
    q.locator('#main [data-action="resultSelect"][data-id="BTC-BT-001|BT-RUN-2"]').click();check('原第二策略结果准确切换','BT-RUN-2' in q.locator('.bt-result-context').inner_text() and '10,108.20' in q.locator('.result-summary').inner_text() and state()==old)
    action('btConfig').click();check('固定配置弹窗准确原子运行','BT-RUN-2' in q.locator('dialog').inner_text());close()
    action('reuseTask').click();check('原设置新建保留两必填费率','0.08'==q.locator('[name="buyFee"]').input_value() and '0.08'==q.locator('[name="sellFee"]').input_value());q.locator('#cancelOp').click();check('取消原设置新建不写模型',state()==old)
    tab('回测任务');check('已完成任务原固定配置和结果入口',action('btConfig').count()==2 and action('resultSelect').count()==1 and action('cancelTask').count()==0)
    tab('数据集管理');check('上下文主按钮与原操作入口',action('newDataset').count()==1 and 'primary' in action('newDataset').get_attribute('class') and action('newTask').count()==1 and action('renameDataset').count()==1 and action('datasetDelete').count()==1)
    check('数据集原始身份/区间/状态保持','BTC-D-001' in q.locator('#main').inner_text() and '2026-11-01 — 2026-11-08' in q.locator('#main').inner_text() and 'READY' in q.locator('#main').inner_text() and state()==old)
    go('SOL');check('无结果交易对空态不回退其他币种',q.locator('.bt-overview-item>strong').all_text_contents()==['0','0','0'] and q.locator('.empty-state').is_visible() and 'BTC-BT-001' not in q.locator('#main').inner_text() and action('newTask').count()==1)
    action('newTask').click();check('无 READY 数据集保留限制',q.locator('dialog[open]').count()==0 and 'READY' in q.locator('#toast').inner_text())
    # Exercise original actions in fresh V4 scenario, only test-local storage/state.
    q.evaluate("enterScenario('v4-start')");go('BTC','数据集管理');check('新情景独立且不要求 REAL',q.evaluate('state.pairs.BTC.real===null') and q.locator('.bt-overview-item>strong').all_text_contents()==['0','0','0'])
    action('newDataset').click();q.locator('[name="name"]').fill('UX05A 测试集');preview();commit();check('新数据集保存中不计 READY',q.locator('.bt-overview-item>strong').all_text_contents()==['0','0','0'] and action('datasetReady').count()==1)
    old=state();action('datasetReady').click();check('保存完成直接预览且无写入',q.locator('.bt-dataset-impact').is_visible() and state()==old);q.locator('#confirmDatasetAction').click();q.locator('dialog[open]').wait_for(state='hidden');check('明确保存后计 READY',q.locator('.bt-overview-item>strong').all_text_contents()==['1','0','0'])
    action('renameDataset').click();q.locator('[name="name"]').fill('UX05A 改名');preview();commit();check('原数据集编辑路径','UX05A 改名' in q.locator('#main').inner_text() and q.locator('.bt-overview-item>strong').first.inner_text()=='1')
    action('newTask').click();check('新任务原默认固定计划与两费率未预填',q.locator('[name="interval"]').input_value()=='15' and q.locator('[name="buyFee"]').input_value()=='' and q.locator('[name="sellFee"]').input_value()=='')
    q.locator('[name="buyFee"]').fill('0');q.locator('[name="sellFee"]').fill('0');q.locator('[name="strategies"]').first.check();preview();commit();check('任务排队计数和无结果不错误跳转',q.locator('.bt-overview-item>strong').all_text_contents()==['1','1','0'] and '排队子运行 1' in q.locator('.bt-overview').inner_text() and action('resultSelect').count()==0 and '暂无结果' in q.locator('.taskhead').inner_text())
    tab('数据集管理');old=state();action('datasetDelete').click();check('活动引用禁止删除原保护',q.locator('#dialogError').is_visible() and '活动任务' in q.locator('#dialogError').inner_text() and q.locator('#confirmDatasetAction').is_disabled() and state()==old);q.locator('#cancelDatasetAction').click()
    tab('回测任务');old=state();action('cancelChild').click();check('取消单项直接预览无写入',q.locator('.bt-task-cancel').is_visible() and state()==old);q.locator('#cancelTaskAction').click();check('取消单项预览不执行',q.evaluate("state.pairs.BTC.tasks[0].children[0].status==='排队'"))
    advance();check('原单历史槽取得',q.locator('.bt-slot .pill').inner_text()=='使用中' and q.evaluate("state.pairs.BTC.tasks[0].children[0].status==='运行中'"))
    go('ETH','回测任务');check('其他币种仅见忙状态不泄漏身份',q.locator('.bt-slot .pill').inner_text()=='使用中' and q.locator('.bt-overview-item>strong').all_text_contents()==['0','0','0'] and 'UX05A' not in q.locator('#main').inner_text() and action('advanceTask').count()==0)
    go('BTC','回测任务');advance();check('原推进进度 50%',q.evaluate('state.pairs.BTC.tasks[0].children[0].progress===50'));advance();check('完成后释放槽并更新结果数',q.locator('.bt-slot .pill').inner_text()=='空闲' and q.locator('.bt-overview-item>strong').all_text_contents()==['1','1','1'] and action('resultSelect').count()==1)
    action('resultSelect').click();check('新任务结果入口精确',q.locator('.bt-result-context').is_visible() and q.evaluate('view.resultTask===state.pairs.BTC.tasks[0].id'))
    tab('数据集管理');old=state();action('datasetDelete').click();check('删除正文直接预览且无写入',q.locator('.bt-dataset-impact').is_visible() and state()==old);q.locator('#confirmDatasetAction').click();q.locator('dialog[open]').wait_for(state='hidden');check('已终结历史保留墓碑和结果',q.locator('.bt-overview-item>strong').all_text_contents()==['0','1','1'] and '保留墓碑' in q.locator('#main').inner_text())
    tab('回测结果');check('已删除正文结果警告保留','无法保证精确复现' in q.locator('#main').inner_text())
    # Original scenario mobile layout and table scroll; no main-level horizontal overflow.
    q.evaluate("enterScenario('default')");go('BTC');old=state()
    for w,h in [(1280,720),(390,680)]:
      q.set_viewport_size({'width':w,'height':h});q.wait_for_timeout(300)
      for t in ['回测结果','回测任务','数据集管理']:
        tab(t);q.wait_for_timeout(250)
        check(f'{w}×{h} {t}无页面横向溢出',q.evaluate('document.documentElement.scrollWidth===document.documentElement.clientWidth&&document.querySelector("#main").scrollWidth===document.querySelector("#main").clientWidth'))
      if w==390:
        check('窄屏数据表局部可滚动',q.locator('.bt-workspace .table-wrap').evaluate('(e)=>e.scrollWidth>e.clientWidth'))
        action('newTask').click();check('窄屏回测表单底部按钮可见',q.locator('#confirmOp').is_visible() and q.locator('#cancelOp').is_visible() and q.locator('#modal>.modalfoot').bounding_box()['y']+q.locator('#modal>.modalfoot').bounding_box()['height']<=h);q.locator('#cancelOp').click()
    check('窄屏浏览未写原模型',state()==old)
    if a.baseline:
      base=b.new_page(viewport={'width':1440,'height':900});base.goto("about:blank?scenario=default",wait_until="load");base.set_content(a.baseline.read_text(encoding='utf-8'));comp=b.new_page(viewport={'width':1440,'height':900});comp.goto("about:blank?scenario=default",wait_until="load");comp.set_content(html)
      # Use same original fixture for rendering; compare markup of unaffected modules, not global clock/footer metadata.
      for sym,page,tabs in [('','home',['']),('','settings',['']),('BTC','market',['']),('BTC','strategy',['策略管理','应用快照']),('BTC','trading',['当前订单','历史订单','成交与费用','关键记录']),('BTC','portfolio',['当前持仓','资金变动','运行配置','实时判断']),('BTC','shadow',['当前持仓','模拟订单','虚拟资金','实时判断','历史周期'])]:
        for t in tabs:
          for x in (base,comp):x.evaluate('([z,pg,t])=>{view.sym=z;view.page=pg;view.tab=t;view.printing=false;draw()}',[sym,page,t])
          # The live clock is not a static DOM identity; all other nodes and attributes remain compared.
          dom=lambda pg:pg.locator('#main').evaluate('(el)=>{const c=el.cloneNode(true);const clock=c.querySelector("#clock");if(clock)clock.textContent="北京时间";return c.innerHTML;}')
          check('未调整区域 DOM 与原母版相同：'+page+'/'+t,dom(base)==dom(comp))
      base.close();comp.close()
    check('无脚本异常',not report['pageerrors']);check('无外部网络请求',not report['external_requests']);b.close()
 report['status']='PASS'
finally:
 report['count']=len(report['checks'])
 if a.report:a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
 print(json.dumps(report,ensure_ascii=False,indent=2))
