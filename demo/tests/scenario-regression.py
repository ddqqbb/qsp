"""Actual Chromium scenario UI; uses isolated storage and popup-argument stubs.
Native windows are deliberately covered separately by window-regression.py.
"""
from pathlib import Path
from playwright.sync_api import sync_playwright
import json, argparse, os, shutil
D=Path(__file__).resolve().parents[1];html=(D/'index.html').read_text(encoding='utf-8')
parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--report',type=Path);parser.add_argument('--screenshots',type=Path);parser.add_argument('--suite',choices=['all','lifecycle','storage'],default='all');args=parser.parse_args()
if args.screenshots:args.screenshots.mkdir(parents=True,exist_ok=True)
launch={'headless':True,'args':['--disable-dev-shm-usage']};exe=os.environ.get('QSP_CHROMIUM') or shutil.which('chromium')
if exe:launch['executable_path']=exe
if hasattr(os,'geteuid') and os.geteuid()==0:launch['args'].append('--no-sandbox')
checks=[];errors=[];external=[]
def check(label,condition=True):
    if not condition:raise AssertionError(label)
    checks.append(label);print('PASS '+label,flush=True)
def exercise(q):
    q.set_default_timeout(5000)
    q.evaluate('''() => {const data=new Map();window.__sceneProbe={data,writes:[],fail:false};Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>data.get(k)??null,setItem:(k,v)=>{if(window.__sceneProbe.fail)throw Error('quota');data.set(k,String(v));window.__sceneProbe.writes.push(k)}}});}''')
    q.set_content(html,wait_until='load');q.locator('.home-dashboard').wait_for()
    def state():return q.evaluate('JSON.stringify(state)')
    def saved(id):return q.evaluate('id=>window.__sceneProbe.data.get(scenarioKey(id))??null',id)
    def choose(id,confirm=True):
        q.locator('.scenario-entry').click();q.locator(f'dialog [data-action="scenarioChoose"][data-id="{id}"]').click()
        q.locator('#confirmDialogYes' if confirm else '#confirmDialogNo').click();q.wait_for_timeout(90)
    def nav(pg):q.locator(f'.nav-item[data-id="{pg}"]').click()
    def open_pair():q.evaluate("view.sym='BTC';view.page='market';view.tab='';draw()")
    def close():q.locator('#modalClose').click();q.wait_for_timeout(90)
    def shot(name):
        if args.screenshots:q.screenshot(path=str(args.screenshots/name))
    if args.suite in ('all','lifecycle'):
        check('Default scenario loads exact original fixture and original key',q.evaluate("scenarioId==='default'&&KEY==='qsp-ui-demo-str05b-preview-v1'&&JSON.stringify(state)===JSON.stringify(fixture())"))
        original=saved('default');check('Opening default creates only default record',original==state() and saved('v4-start') is None)
        q.locator('.scenario-entry').click();check('Four explicit scenario cards with current and unused progress',q.locator('.scenario-card').count()==4 and '尚未开始' in q.locator('.scenario-cards').inner_text());shot('scenario-picker.png');close()
        choose('v4-start',False);check('Cancel scenario switch changes neither data nor namespace',q.evaluate("scenarioId==='default'") and saved('default')==original and saved('v4-start') is None)
        q.evaluate("applyAction('tick',{}, {sym:'BTC',purpose:'real'})");original=saved('default');check('Default progress is saved before switch',q.evaluate('state.pairs.BTC.tick')==1 and original==state())
        choose('v4-start');check('V4 choice returns to independent public homepage',q.evaluate("scenarioId==='v4-start'&&view.sym===''&&view.page==='home'&&state.demoScenario===scenarioId") and q.locator('.home-dashboard').is_visible());check('New fixture no automatic initialization or real responsibility',q.evaluate("Object.values(state.pairs).every(p=>!p.real&&!p.shadow&&p.snapshots.length===0)&&state.account.cash===15000&&state.account.legacy.length===0"));check('Default bytes protected and new key initialized',saved('default')==original and saved('v4-start')==state());shot('v4-home.png')
        q.evaluate("window.__sceneOpen=null;window.open=(url,name)=>{window.__sceneOpen={url,name};return {focus(){}}}")
        q.locator('[data-action="openPair"][data-id="BTC"]').click();check('V4 popup receives unique scenario URL and name',q.evaluate("window.__sceneOpen.name==='qsp_r02_v4-start_BTC'&&new URL(window.__sceneOpen.url).searchParams.get('scenario')==='v4-start'&&new URL(window.__sceneOpen.url).searchParams.get('symbol')==='BTC'"))
        open_pair();nav('strategy');check('Seed V4 source is compatible, not migrated old configuration',q.evaluate("state.pairs.BTC.strategies.length===1&&STR.sourceCompatibility(state.pairs.BTC.strategies[0]).state==='ok'") and 'V4 起步' in q.locator('#strategyResults').inner_text());shot('v4-strategy.png')
        q.locator('[data-action="newStrategy"]').click();q.locator('[data-bind="name"]').fill('UX02A 新建回归');choose('default',False);check('Switch cancellation retains unsaved editor',q.locator('[data-bind="name"]').input_value()=='UX02A 新建回归' and q.evaluate("scenarioId==='v4-start'&&!!view.editor"))
        q.locator('[data-action="saveEditor"]').click();q.locator('#strategyResults').wait_for();check('Explicitly saved new source in V4 only',q.evaluate("state.pairs.BTC.strategies.length===2&&state.pairs.BTC.snapshots.length===0") and saved('default')==original)
        nav('portfolio');q.locator('[data-action="init"]').click();q.locator('#opForm [name="strategy"]').select_option('BTC-V4-ST-01');before=state();q.locator('#confirmOp').click();check('Initialize preview remains read-only',state()==before and q.locator('#confirmOp').inner_text()=='确认执行');shot('v4-init-preview.png');q.locator('#confirmOp').click()
        check('REAL initialization fixes snapshot and interval, waits for independent start',q.evaluate("state.pairs.BTC.real.phase==='待启动'&&state.pairs.BTC.real.started===null&&state.pairs.BTC.real.schedule.anchorAt===null&&state.pairs.BTC.real.schedule.intervalUs==='15000000'&&state.account.cash===10000&&state.pairs.BTC.snapshots.length===1"))
        q.locator('[data-action="start"]').click();before=state();check('Start opens independent confirmation',q.locator('[data-action="runConfirmControl"]').count()==1 and state()==before);q.locator('[data-action="runConfirmControl"]').click();check('Explicit start establishes REAL anchor only',q.evaluate("state.pairs.BTC.real.phase==='运行中'&&!!state.pairs.BTC.real.schedule.anchorAt&&state.pairs.BTC.real.orders.length===0"));shot('v4-running.png')
        q.locator('[data-action="control"][data-id="pause"]').click();q.locator('[data-action="runConfirmControl"]').click();anchor=q.evaluate('state.pairs.BTC.real.schedule.anchorAt');source=q.evaluate("state.pairs.BTC.strategies.find(x=>x.name==='UX02A 新建回归').id");q.locator('#main [data-action="apply"]').first.click();q.locator('#applySource').select_option(source);before=state();q.locator('[data-action="applyPreview"]').click();check('New source apply preview leaves original run intact',state()==before);q.locator('[data-action="applyConfirm"]').click();check('Apply new source retains pause and fixed plan',q.evaluate("state.pairs.BTC.real.phase==='已暂停'&&state.pairs.BTC.snapshots.length===2") and q.evaluate('state.pairs.BTC.real.schedule.anchorAt')==anchor)
        q.locator('[data-action="control"][data-id="resume"]').click();q.locator('[data-action="runConfirmControl"]').click();check('Resume retains original REAL anchor',q.evaluate("state.pairs.BTC.real.phase==='运行中'") and q.evaluate('state.pairs.BTC.real.schedule.anchorAt')==anchor)
        nav('market');q.locator('[data-action="printToggle"]').click();q.locator('[data-action="print"]').click();check('V4 print reports fixed snapshot and unevaluated formal signals',q.evaluate("state.pairs.BTC.real.events.at(-1).msg.includes('正式信号结果未执行')&&state.pairs.BTC.real.events.at(-1).msg.includes(state.pairs.BTC.real.snapshot)&&!state.pairs.BTC.real.events.at(-1).msg.includes('S01 TRUE')"));check('V4 observation has no simulated order creation',q.evaluate('state.pairs.BTC.real.orders.length===0'))
        real=q.evaluate('JSON.stringify(state.pairs.BTC.real)');account=q.evaluate('JSON.stringify(state.account)');nav('shadow');q.locator('[data-action="init"]').click();q.locator('#opForm [name="strategy"]').select_option('BTC-V4-ST-01');q.locator('#opForm [name="buyFee"]').fill('0.08');q.locator('#opForm [name="sellFee"]').fill('0.08');q.locator('#confirmOp').click();q.locator('#confirmOp').click();check('Shadow independently initialized with its original initialization anchor',q.evaluate("state.pairs.BTC.shadow.phase==='待启动'&&!!state.pairs.BTC.shadow.schedule.anchorAt") and q.evaluate('JSON.stringify(state.account)')==account and q.evaluate('JSON.stringify(state.pairs.BTC.real)')==real)
        anchor_sh=q.evaluate('state.pairs.BTC.shadow.schedule.anchorAt');q.locator('[data-action="start"]').click();q.locator('[data-action="runConfirmControl"]').click();check('Shadow start does not change initialization anchor or REAL',q.evaluate("state.pairs.BTC.shadow.phase==='运行中'") and q.evaluate('state.pairs.BTC.shadow.schedule.anchorAt')==anchor_sh and q.evaluate('JSON.stringify(state.pairs.BTC.real)')==real)
        progress=saved('v4-start');check('All V4 mutations leave default byte-identical',saved('default')==original and progress==state())
        q.evaluate("window.dispatchEvent(new StorageEvent('storage',{key:scenarioKey('default'),newValue:window.__sceneProbe.data.get(scenarioKey('default'))}))");check('Foreign scenario storage event ignored',state()==progress and q.evaluate("scenarioId==='v4-start'"))
        choose('default');check('Return to original restores exact saved progress and fixed legacy configurations',state()==original and q.evaluate("state.pairs.BTC.real.schedule===undefined&&state.pairs.BTC.tick===1"));check('V4 progress remains unchanged on switch back',saved('v4-start')==progress)
        choose('v4-start');check('Re-enter V4 restores saved lifecycle and sources without overwrite',state()==progress and q.evaluate("state.pairs.BTC.real.phase==='运行中'&&state.pairs.BTC.shadow.phase==='运行中'"))
    if args.suite=='storage':
        original=saved('default');choose('v4-start');q.evaluate("applyAction('tick',{}, {sym:'BTC',purpose:'real'})");progress=saved('v4-start')
    if args.suite in ('all','storage'):
        open_pair();nav('portfolio');q.locator('[data-action="demoTools"]').click();q.locator('dialog [data-action="reset"]').click();check('Reset explicitly names only current V4 scenario','V4 全新周期' in q.locator('.modalbody').inner_text() and '其他情景' in q.locator('.modalbody').inner_text());q.locator('#confirmDialogNo').click();check('Cancel scoped reset does not write',state()==progress and saved('default')==original)
        q.locator('[data-action="demoTools"]').click();q.locator('dialog [data-action="reset"]').click();q.locator('#confirmDialogYes').click();check('Scoped reset restores only V4 fixture and advances its revision',q.evaluate("JSON.stringify({...state,rev:0})===JSON.stringify(v4StartFixture())") and saved('default')==original and q.evaluate('state.rev')==json.loads(progress)['rev']+1)
        choose('default');q.evaluate("window.__sceneProbe.data.set(scenarioKey('v4-start'),'{bad json')");choose('v4-start');check('Corrupted scenario is not overwritten by opening it',saved('v4-start')=='{bad json' and not q.evaluate('stored') and '原数据未覆盖' in q.locator('#saveStatus').inner_text());q.evaluate("applyAction('tick',{}, {sym:'BTC',purpose:'real'})");temp=state();check('Corrupted raw storage protected after temporary operation',saved('v4-start')=='{bad json' and q.evaluate('state.pairs.BTC.tick')==1)
        choose('default');check('Corrupt foreign scenario does not disturb healthy default',state()==original and q.evaluate('stored'));choose('v4-start');check('Re-enter restores temporary progress without corrupt overwrite',state()==temp and saved('v4-start')=='{bad json')
        choose('default');q.evaluate('window.__sceneProbe.fail=true');q.evaluate("applyAction('tick',{}, {sym:'BTC',purpose:'real'})");temp_default=state();check('Failed write leaves saved record unchanged and reports temporary state',saved('default')==original and not q.evaluate('stored'));choose('v4-start');choose('default');check('Quota-failed progress remains in window when reselected',state()==temp_default and saved('default')==original)
        q.evaluate("window.__sceneProbe.fail=false;const conflict=JSON.parse(window.__sceneProbe.data.get(scenarioKey('default')));conflict.rev+=10;conflict.pairs.BTC.price=123;window.__sceneProbe.data.set(scenarioKey('default'),JSON.stringify(conflict));")
        persisted=saved('default');q.evaluate("applyAction('tick',{}, {sym:'BTC',purpose:'real'})");check('Temporary conflict never overwrites newer saved progress',saved('default')==persisted and not q.evaluate('stored') and '不自动覆盖' in q.locator('#saveStatus').inner_text())
        q.set_viewport_size({'width':390,'height':700});q.locator('.scenario-entry').click();check('Narrow scenario chooser and bottom controls visible',q.locator('.scenario-cards').is_visible() and q.locator('#infoClose').is_visible());shot('scenario-mobile.png');close()

with sync_playwright() as pw:
    b=pw.chromium.launch(**launch);c=b.new_context(viewport={'width':1440,'height':900});q=c.new_page();q.goto("about:blank?scenario=default",wait_until="load");q.on('pageerror',lambda e:errors.append(str(e)));q.on('request',lambda r:external.append(r.url) if r.url.startswith(('http:','https:')) else None)
    exercise(q);check('No script errors or external HTTP requests',not errors and not external);c.close();b.close()
report={'status':'PASS','count':len(checks),'checks':checks,'pageerrors':errors,'external_requests':external,'mode':'Chromium content load, isolated storage and popup-argument stubs','limitations':['Same-window real DOM interaction; storage stub and synthetic event, not native HTTP popup/reload or storage transport','No real accounts, formal execution or trading verification']}
if args.report:args.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print(json.dumps(report,ensure_ascii=False,indent=2))
