"""UX05-G actual Chromium content-load of the fourth scenario; storage/popup stubs are not native window tests."""
from pathlib import Path
from playwright.sync_api import sync_playwright
import argparse,hashlib,json,os,shutil
D=Path(__file__).resolve().parents[1];raw=(D/'index.html').read_bytes();html=raw.decode('utf-8')
p=argparse.ArgumentParser();p.add_argument('--report',type=Path);p.add_argument('--screenshots',type=Path);a=p.parse_args()
r={'status':'FAIL','mode':'Chromium set_content + isolated storage/popup stubs','sha256':hashlib.sha256(raw).hexdigest(),'checks':[],'pageerrors':[],'external_requests':[],'limitations':['原生 HTTP/file://、独立窗口、刷新持久化及跨窗口同步不由本测试证明；无真实历史正文、撮合或正式经济计算。']}
def check(name,ok):
    if not ok:raise AssertionError(name)
    r['checks'].append(name);print('PASS '+name,flush=True)
opts={'headless':True,'args':['--disable-dev-shm-usage','--no-sandbox']};exe=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
if exe:opts['executable_path']=exe
try:
 with sync_playwright() as pw:
    b=pw.chromium.launch(**opts);q=b.new_page(viewport={'width':1440,'height':900});q.goto("about:blank?scenario=default",wait_until="load");q.set_default_timeout(6000)
    q.on('pageerror',lambda e:r['pageerrors'].append(str(e)));q.on('request',lambda req:r['external_requests'].append(req.url) if req.url.startswith(('http:','https:')) else None)
    q.evaluate('''()=>{const data=new Map();window.__sceneProbe={data,writes:[]};Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>data.get(k)??null,setItem:(k,v)=>{data.set(k,String(v));window.__sceneProbe.writes.push(k)}}});}''')
    q.set_content(html,wait_until='load')
    def shot(n):
        if a.screenshots:a.screenshots.mkdir(parents=True,exist_ok=True);q.wait_for_timeout(250);q.screenshot(path=str(a.screenshots/f'QSP_UX05G_{n}.png'))
    def state():return q.evaluate('JSON.stringify(state)')
    def saved(id):return q.evaluate('id=>window.__sceneProbe.data.get(scenarioKey(id))??null',id)
    def choose(id,yes=True):
        q.locator('.scenario-entry').click();q.locator(f'dialog [data-action=scenarioChoose][data-id="{id}"]').click();q.locator('#confirmDialogYes' if yes else '#confirmDialogNo').click()
    def act(k,id=None):return q.locator(f'#main [data-action="{k}"]'+(f'[data-id="{id}"]' if id else ''))
    def go(sym='BTC',tab='回测结果'):q.evaluate('([z,t])=>{view.sym=z;view.page="backtest";view.tab=t;view.resultTask="";view.resultChild="";draw()}',[sym,tab])
    def close():q.locator('#modalClose').click();q.locator('dialog[open]').wait_for(state='hidden')
    def tools():q.locator('.top-actions [data-action=demoTools]').click()
    def row(i):return q.locator(f'.bt-compare tr[data-run-id="BTC-BTR-001-{i:03d}"]')
    # Establish distinct modified records for each original scenario.
    old={}
    for id in ['default','v4-start','rich-trading']:
        if id!='default':choose(id)
        q.evaluate("applyAction('tick',{}, {sym:'BTC',purpose:'real'})");old[id]=saved(id)
    check('三个原情景已有真实操作进度且第四情景未开始',all(old.values()) and saved('rich-backtest') is None)
    q.locator('.scenario-entry').click();check('四个情景名称和入口完整',q.locator('.scenario-card').count()==4 and '丰富回测' in q.locator('.scenario-cards').inner_text());shot('scenario_selector');close()
    choose('rich-backtest',False);check('取消切换不创建第四存储或改写原情景',saved('rich-backtest') is None and state()==old['rich-trading'] and all(saved(k)==v for k,v in old.items()))
    choose('rich-backtest');initial=state();check('第四情景独立首页和命名空间',q.evaluate("scenarioId==='rich-backtest'&&view.page==='home'&&state.account.identity==='SPOT · QSP-DEMO-BACKTEST'") and saved('rich-backtest')==initial and all(saved(k)==v for k,v in old.items()))
    q.evaluate('window.__sceneOpen=null;window.open=(url,name)=>{window.__sceneOpen={url,name};return {focus(){}}}')
    q.locator('[data-action=openPair][data-id=BTC]').click();check('BTC窗口参数绑定第四情景而非原情景',q.evaluate("window.__sceneOpen.name==='qsp_r02_rich-backtest_BTC'&&new URL(window.__sceneOpen.url).searchParams.get('scenario')==='rich-backtest'"))
    go();check('实际候选默认结果属于BTC首任务且比较有界20行','BTC-BTT-001' in q.locator('.bt-result-context').inner_text() and q.locator('.bt-compare tbody tr').count()==20)
    check('真实第四情景中正负零和无成交样本可直接看到',all(row(i).count()==1 for i in [1,2,3]) and row(1).locator('.bt-nav-bar i.good').count()==1 and row(2).locator('.bt-nav-bar i.bad').count()==1 and '无成交' in row(3).inner_text())
    check('取消、失败、缺估值状态不造比较条',all(row(i).locator('.bt-compare-bar').count()==0 for i in [4,5,6]) and '结果依据待核' in row(6).inner_text());shot('results');q.locator('.bt-compare').scroll_into_view_if_needed();shot('comparison')
    before=state();width=row(1).locator('.bt-nav-bar i').get_attribute('style');act('btComparePage','BTC-BTT-001|1').click();check('实际第二页4行且分页无写入',q.locator('.bt-compare tbody tr').count()==4 and row(24).count()==1 and state()==before)
    act('btComparePage','BTC-BTT-001|0').click();check('回原页比较尺度不变',row(1).locator('.bt-nav-bar i').get_attribute('style')==width)
    act('btCompareOrder','BTC-BTT-001|nav').click();check('实际多策略支持本人收益排序且不修改记录',act('btCompareOrder','BTC-BTT-001|nav').get_attribute('aria-pressed')=='true' and state()==before);act('btCompareOrder','BTC-BTT-001|original').click()
    act('resultSelect','BTC-BTT-001|BTC-BTR-001-002').click();check('亏损结果准确切换','BTC-BTR-001-002' in q.locator('.bt-result-context').inner_text() and q.locator('.bt-result-metrics .metric-value.bad').count()==1)
    act('resultSelect','BTC-BTT-001|BTC-BTR-001-006').click();check('缺估值结果明确无曲线且不填零',q.locator('.bt-curve-unavailable').is_visible() and q.locator('.bt-result-metrics .metric-value').inner_text()=='—')
    act('resultSelect','BTC-BTT-003|').click();check('删除输入仍显示原结果与复现限制','BTC-BTT-003' in q.locator('.bt-result-context').inner_text() and '无法保证精确复现' in q.locator('#main').inner_text());act('btConfig').click();check('历史固定配置仍可读且原输入墓碑身份准确','BTC-BTD-003' in q.locator('.bt-result-basis').inner_text());close()
    go(tab='数据集管理');check('36份数据集实际首屏30行和活动引用保护',q.locator('.bt-datasets tbody tr').count()==30 and '1–30 / 36' in q.locator('.bt-dataset-foot').inner_text() and '活动引用 · 阻止删除' in q.locator('.bt-datasets').inner_text());shot('datasets')
    act('datasetPage','1').click();check('真实数据集第二页余6条',q.locator('.bt-datasets tbody tr').count()==6 and '31–36 / 36' in q.locator('.bt-dataset-foot').inner_text());act('datasetPage','0').click()
    act('datasetDelete','BTC-BTD-002').click();check('活动引用拒绝删除正文',q.locator('#confirmDatasetAction').is_disabled() and '活动任务' in q.locator('#dialogError').inner_text());close()
    act('datasetDetail','BTC-BTD-003').click();check('已删正文仍有原任务与结果','无法保证精确复现' in q.locator('.bt-dataset-detail').inner_text());close()
    act('datasetReady','BTC-BTD-004').click();check('保存完成打开只读影响预览',q.locator('.bt-dataset-impact').is_visible());q.locator('#confirmDatasetAction').click();check('仅本人确认后预置READY',q.evaluate("p().datasets.find(d=>d.id==='BTC-BTD-004').status==='READY'"))
    go(tab='回测任务');check('12个实际任务首组24子运行有界展示',q.locator('.bt-task-group').count()==10 and q.locator('#bt-task-table-BTC-BTT-001 tbody tr').count()==20);act('btChildPage','BTC-BTT-001|1').click();check('实际子运行第二页4条',q.locator('#bt-task-table-BTC-BTT-001 tbody tr').count()==4);act('btChildPage','BTC-BTT-001|0').click();act('btTaskPage','1').click();check('实际任务第二页2组',q.locator('.bt-task-group').count()==2);act('btTaskPage','0').click();q.locator('#bt-task-table-BTC-BTT-002').scroll_into_view_if_needed();shot('tasks')
    go('ETH','回测任务');check('ETH独立等待历史槽且没有BTC任务身份','等待资源' in q.locator('.bt-task-slot-note').inner_text() and 'BTC-BTT-' not in q.locator('#main').inner_text());tools();check('其他交易对不能推进原BTC执行者',q.locator('dialog [data-action=advanceTask]').count()==0 and 'BTC-BTT-' not in q.locator('dialog').inner_text());close()
    go('BTC','回测任务');before=state();tools();check('原BTC运行中任务是唯一演示推进目标',q.locator('[name=btDemoTask]').input_value()=='BTC-BTT-002' and q.locator('[name=btDemoTask] option').count()==1);q.locator('dialog [data-action=advanceTask]').click();check('原转换推进50%执行项到完成并释放槽',q.evaluate("p().tasks[1].children[0].status==='已完成'&&!slot(state)"))
    go('ETH','回测任务');tools();q.locator('[name=btDemoTask]').select_option('ETH-BTT-002');q.locator('dialog [data-action=advanceTask]').click();check('释放后仅ETH原排队项合法推进',q.evaluate("p().tasks[1].children[0].status==='运行中'&&slot(state)&&state.pairs.BTC.tasks[1].children[0].status==='已完成'"))
    act('cancelTask','ETH-BTT-002').click();before=state();check('整批取消预览仅原三项且不写入',q.locator('.bt-task-cancel tbody tr').count()==3 and '使用中 → 空闲' in q.locator('.bt-task-cancel').inner_text());q.locator('#cancelTaskAction').click();check('取消预览返回不改原状态',state()==before);act('cancelTask','ETH-BTT-002').click();q.locator('#confirmTaskCancel').click();check('明确确认后释放ETH槽但不影响BTC原结果',q.evaluate("p().tasks[1].children.every(c=>c.status==='已取消')&&!slot(state)&&state.pairs.BTC.tasks[1].children[0].result!==null"))
    go('BTC','回测任务');act('newTask').click();check('24个真实源配置可选择且有搜索',q.locator('#btTaskSearch').is_visible() and q.locator('[name=strategies]:not(:disabled)').count()==24);q.locator('#btTaskSearch').fill('BTC-BTS-024');q.locator('[name=strategies][value=BTC-BTS-024]').check();q.locator('#btTaskSearch').fill('BTC-BTS-001');q.locator('[name=strategies][value=BTC-BTS-001]').check();check('搜索不丢已选策略','已选 2 / 24' in q.locator('#btTaskSelected').inner_text());q.locator('[name=buyFee]').fill('0');q.locator('[name=sellFee]').fill('0');q.locator('#confirmOp').click();check('拟固定两策略独立本金预览',q.locator('.bt-task-preview').is_visible() and '2 个独立子运行' in q.locator('.bt-task-preview').inner_text());shot('new_task');q.locator('#confirmOp').click();check('登记独立新任务且不领取历史槽',q.evaluate("p().tasks.length===13&&p().tasks[0].children.length===2&&p().tasks[0].children.every(c=>c.status==='排队')&&!slot(state)"))
    progressed=state();check('全部实际操作未改账户或三个旧情景',q.evaluate('state.account.cash===15000&&Object.values(state.pairs).every(p=>!p.real&&!p.shadow&&!p.snapshots.length)') and saved('rich-backtest')==progressed and all(saved(k)==v for k,v in old.items()))
    for id in old:choose(id);check('返回旧情景保留全部操作进度 '+id,state()==old[id]);
    choose('rich-backtest');check('回到第四情景恢复准确原进度',state()==progressed)
    q.set_viewport_size({'width':390,'height':700});go();q.wait_for_timeout(250);check('窄屏回测只允许表格局部滚动',q.evaluate('document.documentElement.scrollWidth===document.documentElement.clientWidth&&document.querySelector("#main").scrollWidth===document.querySelector("#main").clientWidth'));q.locator('.scenario-entry').click();check('窄屏四情景及关闭入口可访问',q.locator('.scenario-card').count()==4 and q.locator('#infoClose').is_visible());close()
    tools();q.locator('dialog [data-action=reset]').click();q.locator('#confirmDialogYes').click();check('重置只恢复第四情景而保留旧情景字节',q.evaluate('JSON.stringify({...state,rev:0})===JSON.stringify(scenarioFixture("rich-backtest"))') and all(saved(k)==v for k,v in old.items()))
    check('无脚本异常',not r['pageerrors']);check('无外部网络请求',not r['external_requests']);b.close()
 r['status']='PASS'
finally:
 r['count']=len(r['checks'])
 if a.report:a.report.write_text(json.dumps(r,ensure_ascii=False,indent=2)+'\n')
