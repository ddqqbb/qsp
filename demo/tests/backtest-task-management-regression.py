"""UX05-D: actual Chromium content-load regression; injected test fixtures do not enter product state."""
from pathlib import Path
import argparse, json, hashlib, os, shutil
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]
p=argparse.ArgumentParser();p.add_argument('--report',type=Path);p.add_argument('--baseline',type=Path);p.add_argument('--screenshots',type=Path);a=p.parse_args()
html=(D/'index.html').read_text(encoding='utf-8')
report={'mode':'Chromium set_content','status':'FAIL','checks':[],'pageerrors':[],'external_requests':[],'sha256':hashlib.sha256((D/'index.html').read_bytes()).hexdigest(),'limitations':['专项状态样本仅在测试进程注入，不进入正式演示夹具。','实际 Chromium 内容加载；未验证真实独立窗口、跨窗口存储、持久化、正式回测算法和事务。']}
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
    def go(sym='BTC',tab='回测任务'):q.evaluate('([z,t])=>{view.sym=z;view.page="backtest";view.tab=t;view.resultTask="";view.resultChild="";draw()}',[sym,tab])
    def act(action,id=None):return q.locator(f'#main [data-action="{action}"]'+(f'[data-id="{id}"]' if id else ''))
    def tools():q.locator('.top-actions [data-action=demoTools]').click()
    def close():q.locator('#modalClose').click();q.locator('dialog[open]').wait_for(state='hidden')
    def confirm():q.locator('#confirmTaskCancel').click();q.locator('dialog[open]').wait_for(state='hidden')
    def advance(t):
        tools();q.locator('[name=btDemoTask]').select_option(t);q.locator('dialog [data-action=advanceTask]').click();q.locator('dialog[open]').wait_for(state='hidden')
    def shot(name):
        if a.screenshots:a.screenshots.mkdir(parents=True,exist_ok=True);q.wait_for_timeout(250);q.screenshot(path=str(a.screenshots/f'QSP_UX05D_{name}.png'))
    go();old=state();check('原完成任务与两个固定子运行仍显示',q.locator('.bt-task-group').count()==1 and act('btConfig').count()==2 and '已完成 2' in q.locator('.bt-task-group-counts').inner_text());check('原任务固定输入及计划缺证如实显示','BTC-D-001' in q.locator('.bt-task-input').inner_text() and '未记录' in q.locator('.bt-task-input').inner_text());check('原任务完成不提供取消或推进',act('cancelTask').count()==0 and act('cancelChild').count()==0 and act('advanceTask').count()==0);act('btConfig','BTC-BT-001|BT-RUN-1').click();check('固定配置仍准确打开','BT-RUN-1' in q.locator('dialog').inner_text());close();check('只读打开不改模型',state()==old);shot('original_tasks')
    # Test-only fixtures preserve original task fields and explicitly separate completed/active runs.
    q.evaluate('''()=>{const p=state.pairs.BTC,t=p.tasks[0],e=state.pairs.ETH;const child=(id,name,status,progress,result)=>({...CP(t.children[0]),id,name,status,progress,result});const mk=(id,children)=>({...CP(t),id,children});p.tasks.unshift(mk('BTC-TEST-1',[child('TEST-RUN-11','趋势确认 · 执行','运行中',50,null),child('TEST-RUN-12','均线回吐 · 等待','排队',0,null),child('TEST-RUN-13','低波动 · 已完成','已完成',100,CP(t.children[0].result))]));p.tasks.push(mk('BTC-TEST-2',[child('TEST-RUN-21','另任务 · 等待','排队',0,null)]));e.tasks=[{...mk('ETH-PRIVATE-TASK',[child('ETH-PRIVATE-RUN-1','ETH-PRIVATE-STRATEGY','排队',0,null)]),dataset:'ETH-PRIVATE-DATA'}];state.rev++;write();draw()}''')
    check('混合状态逐子运行显示，不构造平均完成率','运行中 1' in q.locator('.bt-task-list-head').inner_text() and '排队 2' in q.locator('.bt-task-list-head').inner_text() and '已完成 3' in q.locator('.bt-task-list-head').inner_text())
    check('运行中记录50%与排队0%分别显示',q.locator('.bt-task-group').first.locator('.bt-child-progress').all_text_contents()==['50%','0%','100%'])
    check('当前槽说明只显示本交易对状态','本交易对有子运行' in q.locator('.bt-task-slot-note').inner_text() and q.locator('.bt-slot .pill').inner_text()=='使用中');check('操作栏无预置历史推进入口',act('advanceTask').count()==0 and act('cancelTask').count()==2 and act('cancelChild').count()==3)
    check('结果入口只存在于实际有结果的任务',act('resultSelect','BTC-TEST-1|').count()==1 and act('resultSelect','BTC-TEST-2|').count()==0)
    check('各任务组对应列宽一致',q.locator('.bt-task-group .data-table').evaluate_all('(ts)=>ts.every(t=>Array.from(t.querySelectorAll("th")).every((th,i)=>Math.abs(th.getBoundingClientRect().x-ts[0].querySelectorAll("th")[i].getBoundingClientRect().x)<1))'));shot('mixed_tasks');old=state();tools();check('演示工具只提供当前执行任务，排队不抢占',q.locator('[name=btDemoTask] option').count()==1 and q.locator('[name=btDemoTask]').input_value()=='BTC-TEST-1' and '不是正式任务启动' in q.locator('.bt-task-demo').inner_text());shot('demo_tools');close();check('打开演示工具无写入',state()==old)
    go('ETH');check('其他交易对等待资源不泄漏BTC身份','等待资源' in q.locator('.bt-task-slot-note').inner_text() and 'BTC-TEST' not in q.locator('#main').inner_text());tools();check('历史槽占用时其他交易对没有推进命令',q.locator('dialog [data-action=advanceTask]').count()==0 and 'BTC-TEST' not in q.locator('dialog').inner_text());close();go();old=state()
    act('cancelChild','BTC-TEST-1|TEST-RUN-12').click();check('单项直接预览且默认聚焦返回',q.locator('.bt-task-cancel').is_visible() and q.evaluate('document.activeElement.id')=='cancelTaskAction' and state()==old);text=q.locator('.bt-task-cancel').inner_text();check('单项影响精确，不影响执行槽',all(x in text for x in ['BTC-TEST-1','TEST-RUN-12','排队','已取消','1 个子运行','2 个同任务子运行','使用中 → 使用中']) and 'TEST-RUN-11' not in text);q.keyboard.press('Escape');q.locator('dialog[open]').wait_for(state='hidden');check('Escape不取消排队项',state()==old)
    act('cancelChild','BTC-TEST-1|TEST-RUN-11').click();check('运行中取消准确展示预计释放槽及保留原进度','使用中 → 空闲' in q.locator('.bt-task-cancel').inner_text() and '50%' in q.locator('.bt-task-cancel').inner_text());shot('cancel_child')
    q.evaluate('state.pairs.BTC.tasks[0].children[0].progress=51;write()');changed=state();q.locator('#confirmTaskCancel').click();check('同修订原依据变化拒绝确认且不写入','原依据已变化' in q.locator('#dialogError').inner_text() and state()==changed and q.locator('#confirmTaskCancel').is_disabled());close();go()
    expected=q.evaluate('JSON.stringify(transition(state,"BTC","real","cancelTask",{id:"BTC-TEST-1",child:"TEST-RUN-11"}).state)');act('cancelChild','BTC-TEST-1|TEST-RUN-11').click();confirm();check('明确单项取消与原转换完整状态逐字一致',state()==expected);check('取消保留原51%进度与原结果，其他项排队','最后记录进度' in q.locator('.bt-task-group').first.inner_text() and '51%' in q.locator('.bt-task-group').first.inner_text() and q.evaluate('p().tasks[0].children[1].status==="排队"&&p().tasks[0].children[2].result!==null&&!slot(state)'));check('结果任务和固定配置仍可查看',act('btConfig','BTC-TEST-1|TEST-RUN-11').count()==1 and act('resultSelect','BTC-TEST-1|').count()==1)
    old=state();tools();check('空槽本交易对可选两个原待推进任务',q.locator('[name=btDemoTask] option').count()==2);q.evaluate('state.rev++;write()');changed=state();q.locator('dialog [data-action=advanceTask]').click();check('旧演示工具修订变化不推进','演示依据已变化' in q.locator('#dialogError').inner_text() and state()==changed);close();go()
    expected=q.evaluate('JSON.stringify(transition(state,"BTC","real","advanceTask",{id:"BTC-TEST-1"}).state)');advance('BTC-TEST-1');check('推进登记原排队项而非另建任务',state()==expected and q.evaluate('p().tasks[0].children[1].status==="运行中"&&slot(state)'));advance('BTC-TEST-1');check('原推进50%','50%' in q.locator('.bt-task-group').first.inner_text() and q.evaluate('p().tasks[0].children[1].progress===50'));advance('BTC-TEST-1');check('原预置完成生成结果释放历史槽',q.evaluate('p().tasks[0].children[1].status==="已完成"&&p().tasks[0].children[1].result!==null&&!slot(state)'))
    # Batch: one active, one queued, one completed, other task remains independent.
    q.evaluate('''()=>{const p=state.pairs.BTC,t=p.tasks[0];p.tasks.unshift({...CP(t),id:'BTC-TEST-BATCH',children:[{...CP(t.children[0]),id:'BATCH-RUN-1',status:'运行中',progress:25,result:null},{...CP(t.children[0]),id:'BATCH-RUN-2',status:'排队',progress:0,result:null},{...CP(t.children[2]),id:'BATCH-RUN-3'}]});state.rev++;write();draw()}''');old=state();act('cancelTask','BTC-TEST-BATCH').click();text=q.locator('.bt-task-cancel').inner_text();check('整批取消仅列两个可取消项且保留完成结果',q.locator('.bt-task-cancel tbody tr').count()==2 and all(x in text for x in ['BATCH-RUN-1','BATCH-RUN-2','2 个子运行','1 个同任务子运行','1 个 · 保留','使用中 → 空闲']) and 'BATCH-RUN-3' not in text and state()==old);shot('cancel_batch');q.locator('#cancelTaskAction').click();check('返回整批不写入',state()==old)
    expected=q.evaluate('JSON.stringify(transition(state,"BTC","real","cancelTask",{id:"BTC-TEST-BATCH"}).state)');act('cancelTask','BTC-TEST-BATCH').click();confirm();check('明确整批取消与原转换完整状态逐字一致',state()==expected and q.evaluate('p().tasks.find(t=>t.id==="BTC-TEST-2").children[0].status==="排队"'))
    # Unknown remains protected, no fake completion, no release or other-pair progress.
    q.evaluate('''()=>{const t=p().tasks.find(t=>t.id==='BTC-TEST-2');t.children[0].status='待核';delete t.children[0].progress;state.rev++;write();draw()}''');old=state();check('待核缺进度显示不可用，不显示0%或成功','待核' in q.locator('.bt-task-slot-note').inner_text() and '进度未记录' in q.locator('.bt-task-group').last.inner_text() and act('cancelTask','BTC-TEST-2').count()==0 and act('cancelChild','BTC-TEST-2|TEST-RUN-21').count()==0 and q.evaluate('slot(state)'));tools();check('待核原责任阻止推进且未写入',q.locator('dialog [data-action=advanceTask]').count()==0 and state()==old);close();go('ETH');tools();check('其他交易对不得推进且不披露待核任务详情',q.locator('dialog [data-action=advanceTask]').count()==0 and 'BTC-TEST-2' not in q.locator('dialog').inner_text());close();go()
    q.evaluate('''()=>{const p=state.pairs.BTC,ref=p.tasks[1],child=ref.children[2];p.tasks.unshift({...CP(ref),id:'BTC-PAGE-CHILD',children:Array.from({length:23},(_,i)=>({...CP(child),id:'PAGE-RUN-'+i,name:'分页策略 '+i}))});for(let i=0;i<11;i++)p.tasks.push({...CP(ref),id:'BTC-PAGE-'+i,children:[{...CP(child),id:'PAGE-ONE-'+i}]});state.rev++;write();draw()}''');old=state();check('任务组及子运行均按原顺序有界渲染',q.locator('.bt-task-group').count()==10 and q.locator('.bt-task-group').first.locator('tbody tr').count()==20 and 'PAGE-RUN-0' in q.locator('.bt-task-group').first.inner_text());act('btChildPage','BTC-PAGE-CHILD|1').click();check('子运行下一页只显示剩余3项且模型不变',q.locator('.bt-task-group').first.locator('tbody tr').count()==3 and 'PAGE-RUN-20' in q.locator('.bt-task-group').first.inner_text() and state()==old);act('btTaskPage','1').click();check('任务下一页无重复且模型不变',q.locator('.bt-task-group').count()==6 and 'BTC-PAGE-CHILD' not in q.locator('#main').inner_text() and state()==old);go('ETH');check('交易对独立分页且无BTC身份',q.locator('.bt-task-group').count()==1 and 'ETH-PRIVATE-TASK' in q.locator('#main').inner_text());go();check('返回本交易对保留任务页',q.locator('.bt-task-group').count()==6);act('btTaskPage','0').click();check('返回首组保留子运行分页',q.locator('.bt-task-group').first.locator('tbody tr').count()==3)
    for w,h in [(1280,720),(390,680)]:
        q.set_viewport_size({'width':w,'height':h});q.wait_for_timeout(250);check(f'{w}×{h} 无页面横向溢出',q.evaluate('document.documentElement.scrollWidth===document.documentElement.clientWidth&&document.querySelector("#main").scrollWidth===document.querySelector("#main").clientWidth'))
        if w==390:check('窄屏任务表局部横向滚动',q.locator('.bt-task-group .table-wrap').first.evaluate('(e)=>e.scrollWidth>e.clientWidth'))
    check('分页浏览没有写入',state()==old)
    if a.baseline:
        base=b.new_page(viewport={'width':1440,'height':900});base.goto("about:blank?scenario=default",wait_until="load");base.set_content(a.baseline.read_text(encoding='utf-8'));comp=b.new_page(viewport={'width':1440,'height':900});comp.goto("about:blank?scenario=default",wait_until="load");comp.set_content(html)
        for tab in ['回测结果','数据集管理']:
            for pg in (base,comp):pg.evaluate('(t)=>{view.sym="BTC";view.page="backtest";view.tab=t;draw()}',tab)
            if tab=='回测结果':
                keys=lambda pg:pg.locator('#main [data-action=btConfig],#main [data-action=resultSelect],#main [data-action=reuseTask]').evaluate_all('(els)=>els.map(e=>[e.dataset.action,e.dataset.id]).sort()')
                check('UX05-C 原结果、原曲线点与操作身份保持',keys(base)==keys(comp) and base.evaluate('JSON.stringify(p().tasks)')==comp.evaluate('JSON.stringify(p().tasks)') and base.locator('.chartbox polyline').get_attribute('points')==comp.locator('.chartbox polyline').get_attribute('points') and comparison_rows(base)==comparison_rows(comp))
            else:check('UX05-C 未调整区域 DOM 保持：'+tab,base.locator('#main').inner_html()==comp.locator('#main').inner_html())
        base.close();comp.close()
    check('无脚本异常',not report['pageerrors']);check('无外部网络请求',not report['external_requests']);b.close()
 report['status']='PASS'
finally:
 report['count']=len(report['checks'])
 if a.report:a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
 print(json.dumps(report,ensure_ascii=False,indent=2))
