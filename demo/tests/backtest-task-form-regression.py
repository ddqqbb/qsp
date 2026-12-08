"""UX05-C task form and fixed-input preview, Chromium content-load only."""
from pathlib import Path
import argparse, json, hashlib, os, shutil
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]
p=argparse.ArgumentParser();p.add_argument('--report',type=Path);p.add_argument('--baseline',type=Path);p.add_argument('--screenshots',type=Path);a=p.parse_args()
html=(D/'index.html').read_text(encoding='utf-8')
report={'mode':'Chromium set_content','status':'FAIL','checks':[],'pageerrors':[],'external_requests':[],'sha256':hashlib.sha256((D/'index.html').read_bytes()).hexdigest(),'limitations':['真实独立 HTTP/file:// 窗口、刷新持久化、跨窗口存储及正式回测算法未验证。','多策略及数据集样本仅在专项测试中注入；实际候选夹具未修改。']}
def comparison_rows(pg):
    return pg.locator('#main .data-table tbody tr').evaluate_all('rows=>rows.map(r=>{const c=[...r.cells];return [c[0].querySelector(".bt-compare-name")?.textContent??c[0].textContent,c[1].querySelector(".pill")?.textContent??c[1].textContent,...c.slice(2).map(x=>x.textContent)]})')

def check(label,cond):
    if not cond:raise AssertionError(label)
    report['checks'].append(label);print('PASS',label,flush=True)
opts={'headless':True,'args':['--disable-dev-shm-usage','--no-sandbox']}
if os.getenv('QSP_CHROMIUM') or shutil.which('chromium'):opts['executable_path']=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
try:
 with sync_playwright() as pw:
    b=pw.chromium.launch(**opts);q=b.new_page(viewport={'width':1440,'height':900});q.goto("about:blank?scenario=default",wait_until="load");q.set_default_timeout(5000)
    q.on('pageerror',lambda e:report['pageerrors'].append(str(e)))
    q.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
    q.set_content(html,wait_until='load')
    def state():return q.evaluate('JSON.stringify(state)')
    def act(action):return q.locator(f'#main [data-action="{action}"]')
    def go(sym='BTC',tab='回测任务'):q.evaluate('([s,t])=>{view.sym=s;view.page="backtest";view.tab=t;view.resultTask="";view.resultChild="";draw()}',[sym,tab])
    def field(n):return q.locator(f'#opForm [name="{n}"]')
    def openform():act('newTask').click()
    def close():q.locator('#cancelOp').click();q.locator('dialog[open]').wait_for(state='hidden')
    def preview():q.locator('#confirmOp').click();q.locator('#preview').wait_for(state='visible')
    def commit():q.locator('#confirmOp').click();q.locator('dialog[open]').wait_for(state='hidden')
    def edit():q.locator('#btTaskEdit').click();q.locator('.bt-task-form').wait_for(state='visible')
    def shot(name):
        if a.screenshots:a.screenshots.mkdir(parents=True,exist_ok=True);q.wait_for_timeout(250);q.screenshot(path=str(a.screenshots/f'QSP_UX05C_{name}.png'))
    go();old=state();openform()
    check('固定交易对及历史/本金/费用分区','BTC/USDT' in q.locator('.bt-task-form-context').inner_text() and q.locator('.bt-task-form-section h3').count()==4)
    check('原始两策略版本待核均不可选',field('strategies').count()==2 and field('strategies').first.is_disabled() and field('strategies').last.is_disabled() and '不会自动升级' in q.locator('.bt-task-source-warning').inner_text())
    check('新任务双费率必填且不预填',field('buyFee').input_value()=='' and field('sellFee').input_value()=='' and field('buyFee').get_attribute('required') is not None and field('sellFee').get_attribute('required') is not None)
    check('原新任务默认15秒及10000本金',field('interval').input_value()=='15' and field('capital').input_value()=='10000')
    shot('legacy_sources');close();check('查看及取消不写模型',state()==old)
    act('reuseTask').click();check('原任务缺少原计划和原来源时明确说明',all(x in q.locator('.bt-task-origin').inner_text() for x in ['BTC-BT-001','15 秒为新任务默认值','不按名称预选','不重试或续跑']))
    check('保留准确旧数据集与两个明确旧费率',field('dataset').input_value()=='BTC-D-001' and field('buyFee').input_value()=='0.08' and field('sellFee').input_value()=='0.08' and q.locator('[name=strategies]:checked').count()==0);close()
    go('SOL');openform();check('无READY仍不开放创建','READY' in q.locator('#toast').inner_text() and not q.locator('dialog[open]').count())
    # Actual V4 scenario, normal dataset creation and publication.
    q.evaluate("enterScenario('v4-start')");go(tab='数据集管理');act('newDataset').click();field('name').fill('11 月历史样本');q.locator('#confirmOp').click();q.locator('#confirmOp').click();q.locator('dialog[open]').wait_for(state='hidden');act('datasetReady').click();q.locator('#confirmDatasetAction').click();q.locator('dialog[open]').wait_for(state='hidden')
    # Additional test-only fixtures use original V4 schema and same symbol; not written to product files.
    q.evaluate('''()=>{const p=state.pairs.BTC;const z=p.strategies[0];p.strategies.push({...CP(z),id:'BTC-V4-SECOND',name:'回吐确认 · 对照',revision:'2'});const d=p.datasets[0];p.datasets.push({...CP(d),id:'BTC-D-ALT',name:'12 月样本',start:'2026-12-01',end:'2026-12-05'});p.datasets.push({...CP(d),id:'BTC-D-PENDING',status:'保存中',name:'未完成'});p.datasets.push({...CP(d),id:'BTC-D-DELETED',status:'正文已删除',deleted:true,name:'已删'});write()}''');go();old=state();openform();first=field('dataset').input_value()
    check('选择仅同币种READY数据集','BTC-D-PENDING' not in field('dataset').inner_text() and 'BTC-D-DELETED' not in field('dataset').inner_text() and field('dataset').locator('option').count()==2)
    field('dataset').select_option('BTC-D-ALT');check('选择其他输入时准确更新完整区间',field('start').input_value()=='2026-12-01' and field('end').input_value()=='2026-12-05' and 'BTC-D-ALT' in q.locator('#btTaskDatasetSummary').inner_text())
    field('dataset').select_option(first);check('原数据集范围准确恢复',field('start').input_value()=='2026-11-01' and field('end').input_value()=='2026-11-08')
    check('仅当前币种两份已核策略可选',field('strategies').count()==2 and not field('strategies').first.is_disabled() and 'BTC-V4-SECOND' in q.locator('.bt-task-source-list').inner_text() and 'ETH-' not in q.locator('.bt-task-source-list').inner_text())
    field('buyFee').fill('0');field('sellFee').fill('0.08');q.locator('#confirmOp').click();check('未选择策略拒绝预览','至少选择' in q.locator('#formError').inner_text() and q.locator('#preview').is_hidden() and state()==old)
    field('strategies').first.check();field('strategies').last.check();field('capital').fill('12345.678');check('两份选择实时显示各自完整本金而不当资金池','已选 2 / 2' in q.locator('#btTaskSelected').inner_text() and '12345.678 U' in q.locator('#btTaskChoiceSummary').inner_text() and '2 个独立子运行' in q.locator('#btTaskChoiceSummary').inner_text())
    field('start').fill('2026-10-01');q.locator('#confirmOp').click();check('越界历史区间拒绝且不登记','测试区间' in q.locator('#formError').inner_text() and state()==old);field('start').fill('2026-11-02')
    field('sellFee').fill('5.1');q.locator('#confirmOp').click();check('超费率拒绝且不登记','卖费率' in q.locator('#formError').inner_text() and state()==old);field('sellFee').fill('0.08')
    field('target').fill('1.5');q.locator('#confirmOp').click();check('非整数目标容量拒绝','目标容量' in q.locator('#formError').inner_text() and state()==old);field('target').fill('6')
    field('interval').fill('0.0000001');q.locator('#confirmOp').click();check('无法精确换算微秒的原规则保持','微秒' in q.locator('#formError').inner_text() and state()==old);field('interval').fill('12.5')
    field('budget').fill('1500');shot('create_multistrategy');preview();text=q.locator('#preview').inner_text()
    check('预览无写入且聚焦返回修改',state()==old and q.locator('.bt-task-form').is_hidden() and q.evaluate('document.activeElement.id')=='btTaskEdit')
    check('预览准确数据集、区间、本金、预算、容量及计划',all(x in text for x in [first,'2026-11-02 — 2026-11-08','12345.678','1500 U / 6','12.5 秒','2 个独立子运行','0% / 0.08%','拟固定评估间隔']))
    check('原源身份与修订准确、明确不是应用快照或资金池',all(x in text for x in ['BTC-V4-ST-01 · 修订 1','BTC-V4-SECOND · 修订 2','不占用公共资金','不生成运行应用快照','不立即推进历史']))
    check('固定配置按需展开且仍不写入',q.locator('.bt-task-fixed').count()==2 and q.locator('.bt-task-fixed[open]').count()==0);q.locator('.bt-task-fixed summary').first.click();check('固定原配置实际可查看',q.locator('.bt-task-fixed[open]').count()==1 and state()==old);q.locator('.bt-task-fixed summary').first.click();shot('confirm_multistrategy')
    edit();check('返回修改保留全部参数与选择、旧预览作废',field('capital').input_value()=='12345.678' and field('interval').input_value()=='12.5' and q.locator('[name=strategies]:checked').count()==2 and q.locator('#preview').is_hidden() and q.locator('#confirmOp').inner_text()=='预览影响' and state()==old)
    preview();close();check('确认前取消不登记、不消耗序号',state()==old)
    # Model reference snapshots from original inputs, then real two-step registration.
    openform();field('buyFee').fill('0');field('sellFee').fill('0.08');field('interval').fill('12.5');field('capital').fill('12345.678');field('strategies').first.check();field('strategies').last.check();other=q.evaluate('JSON.stringify([state.account,state.pairs.ETH,state.pairs.SOL,state.pairs.BTC.real,state.pairs.BTC.shadow,state.pairs.BTC.snapshots])');sources=q.evaluate('JSON.stringify(state.pairs.BTC.strategies)');datasets=q.evaluate('JSON.stringify(state.pairs.BTC.datasets)');preview();commit()
    task=q.evaluate('state.pairs.BTC.tasks[0]');check('确认可靠登记新任务与两个排队子运行',len(task['children'])==2 and len({c['id'] for c in task['children']})==2 and all(c['status']=='排队' and c['progress']==0 and c['result'] is None for c in task['children']))
    check('准确保存原固定条件而非显示四舍五入',task['capital']==12345.678 and task['buyFee']==0 and task['sellFee']==.08 and task['schedule']['seconds']=='12.5' and task['schedule']['intervalUs']=='12500000')
    check('每个固定配置取准确所选源版本',q.evaluate('state.pairs.BTC.tasks[0].children.every(c=>{const x=state.pairs.BTC.strategies.find(z=>z.id===c.sourceStrategyId);return c.sourceRevision===x.revision&&JSON.stringify(c.config)===JSON.stringify(STR.validateV4(x.config))})'))
    check('未使用原账户/REAL/Shadow/应用快照、未改源和输入',q.evaluate('JSON.stringify([state.account,state.pairs.ETH,state.pairs.SOL,state.pairs.BTC.real,state.pairs.BTC.shadow,state.pairs.BTC.snapshots])')==other and q.evaluate('JSON.stringify(state.pairs.BTC.strategies)')==sources and q.evaluate('JSON.stringify(state.pairs.BTC.datasets)')==datasets)
    q.locator('.top-actions [data-action=demoTools]').click();check('登记不占历史槽且进入原任务列表，推进仅在演示工具',q.evaluate('!slot(state)&&view.tab==="回测任务"') and act('advanceTask').count()==0 and q.locator('dialog [data-action=advanceTask]').count()==1);q.locator('#modalClose').click()
    act('reuseTask').click();check('同源身份、修订及内容准确一致时预选两份','已选 2 / 2' in q.locator('#btTaskSelected').inner_text() and q.locator('[name=strategies]:checked').count()==2 and field('capital').input_value()=='12345.678' and field('interval').input_value()=='12.5');close()
    fixed=q.evaluate('JSON.stringify(state.pairs.BTC.tasks[0])');q.evaluate('state.pairs.BTC.strategies[1].revision="3";state.pairs.BTC.strategies[1].name="新修订";state.rev++;write()');go();act('reuseTask').click();check('源修订变化只预选仍一致的原配置','已选 1 / 2' in q.locator('#btTaskSelected').inner_text() and '与原固定来源不完全一致' in q.locator('.bt-task-source-list').inner_text());close();check('源修改不改原任务固定配置',q.evaluate('JSON.stringify(state.pairs.BTC.tasks[0])')==fixed)
    # Simulate same-revision basis mutation during preview, not actual browser storage events.
    openform();field('buyFee').fill('0');field('sellFee').fill('0');field('strategies').first.check();preview();q.evaluate('state.pairs.BTC.strategies[0].name="原依据变化";write()');changed=state();q.locator('#confirmOp').click();check('同修订实际源依据变化拒绝原预览','所选源策略原依据已变化' in q.locator('#formError').inner_text() and state()==changed and q.locator('#preview').is_hidden());close();go()
    openform();field('buyFee').fill('0');field('sellFee').fill('0');field('strategies').first.check();preview();q.evaluate('state.pairs.BTC.datasets[0].note="原输入依据变化";write()');changed=state();q.locator('#confirmOp').click();check('同修订实际数据集依据变化拒绝原确认','固定数据集原依据已变化' in q.locator('#formError').inner_text() and state()==changed);close();go()
    # Previous input no longer available; test-only mutation after original task termination.
    q.evaluate('()=>{const p=state.pairs.BTC;p.tasks[0].children.forEach(x=>x.status="已取消");p.datasets[0].status="正文已删除";p.datasets[0].deleted=true;state.rev++;write()}');go();act('reuseTask').click();check('原输入已删时不自动选其他输入',field('dataset').input_value()=='' and field('start').input_value()=='' and '须明确选择新输入' in q.locator('.bt-task-origin').inner_text());field('dataset').select_option('BTC-D-ALT');check('本人明确选择后采用新数据集范围',field('start').input_value()=='2026-12-01' and field('end').input_value()=='2026-12-05');close()
    # Local search is not a business parameter; hidden selected sources stay selected.
    q.evaluate('()=>{const p=state.pairs.BTC;for(let i=0;i<7;i++)p.strategies.push({...CP(p.strategies[0]),id:"BTC-TEST-"+i,name:"测试策略 "+i});write()}');go();openform();field('strategies').first.check();q.locator('#btTaskSearch').fill('测试策略 6');check('搜索仅过滤显示并保留隐藏选择',q.locator('.bt-task-source:visible').count()==1 and q.locator('[name=strategies]:checked').count()==1 and '已选 1 / 9' in q.locator('#btTaskSelected').inner_text());q.locator('#btTaskSearch').fill('无匹配');check('搜索空态不清除原选择',q.locator('#btTaskNoMatch').is_visible() and q.locator('[name=strategies]:checked').count()==1);close()
    for w,h in [(1280,720),(390,680)]:
        q.set_viewport_size({'width':w,'height':h});openform();field('buyFee').fill('0');field('sellFee').fill('0');field('strategies').first.check();check(f'{w}×{h} 表单无弹窗横向溢出且底栏可达',q.evaluate('document.querySelector(".modalbody").scrollWidth<=document.querySelector(".modalbody").clientWidth+1') and q.locator('#confirmOp').bounding_box()['y']+q.locator('#confirmOp').bounding_box()['height']<=h);preview();check(f'{w}×{h} 预览与返回修改底栏可达',q.locator('#btTaskEdit').is_visible() and q.locator('#confirmOp').bounding_box()['y']+q.locator('#confirmOp').bounding_box()['height']<=h);edit();close()
    if a.baseline:
        q.set_viewport_size({'width':1440,'height':900});base=b.new_page(viewport={'width':1440,'height':900});base.goto("about:blank?scenario=default",wait_until="load");base.set_content(a.baseline.read_text(encoding='utf-8'));comp=b.new_page(viewport={'width':1440,'height':900});comp.goto("about:blank?scenario=default",wait_until="load");comp.set_content(html)
        for tab in ['回测结果','回测任务','数据集管理']:
            for x in (base,comp):x.evaluate('(t)=>{view.sym="BTC";view.page="backtest";view.tab=t;draw()}',tab)
            if tab=='回测任务':
                # UX05-D intentionally reorganizes this tab; retain exact original action identities and fixed task data.
                keys=lambda pg:pg.locator('#main [data-action=btConfig],#main [data-action=resultSelect],#main [data-action=reuseTask]').evaluate_all('(els)=>els.map(e=>[e.dataset.action,e.dataset.id]).sort()')
                check('UX05-B 原任务固定配置、结果及重建入口身份保持',keys(base)==keys(comp) and base.evaluate('JSON.stringify(p().tasks)')==comp.evaluate('JSON.stringify(p().tasks)'))
            elif tab=='回测结果':
                keys=lambda pg:pg.locator('#main [data-action=btConfig],#main [data-action=resultSelect],#main [data-action=reuseTask]').evaluate_all('(els)=>els.map(e=>[e.dataset.action,e.dataset.id]).sort()')
                check('UX05-B 原结果、原曲线点与操作身份保持',keys(base)==keys(comp) and base.evaluate('JSON.stringify(p().tasks)')==comp.evaluate('JSON.stringify(p().tasks)') and base.locator('.chartbox polyline').get_attribute('points')==comp.locator('.chartbox polyline').get_attribute('points') and comparison_rows(base)==comparison_rows(comp))
            else:check('UX05-B 未调整区域 DOM 保持：'+tab,base.locator('#main').inner_html()==comp.locator('#main').inner_html())
        base.close();comp.close()
    check('无脚本异常',not report['pageerrors']);check('无外部网络请求',not report['external_requests']);b.close()
 report['status']='PASS'
finally:
 report['count']=len(report['checks'])
 if a.report:a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
 print(json.dumps(report,ensure_ascii=False,indent=2))
