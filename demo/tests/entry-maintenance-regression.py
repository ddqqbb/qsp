"""M01: new preferred demo entry, preserving all existing scenario records.
Actual generated HTML in Chromium; test-local storage and popup-argument stubs.
No claim of native browser persistence, independent window transport, or formal engineering.
"""
import argparse, hashlib, json, os, shutil
from pathlib import Path
from playwright.sync_api import sync_playwright

D=Path(__file__).resolve().parents[1]
raw=(D/'index.html').read_bytes()
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--report',type=Path)
parser.add_argument('--screenshots',type=Path)
args=parser.parse_args()
checks=[]; errors=[]; external=[]

def check(name,ok):
    if not ok: raise AssertionError(name)
    checks.append(name); print('PASS '+name,flush=True)

opts={'headless':True,'args':['--no-sandbox','--disable-dev-shm-usage']}
exe=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
if exe: opts['executable_path']=exe

with sync_playwright() as pw:
    browser=pw.chromium.launch(**opts)
    def page(query='',saved=None,name=''):
        q=browser.new_page(viewport={'width':1440,'height':900})
        if query:q.goto('about:blank'+query,wait_until='load')
        q.set_default_timeout(5000)
        q.on('pageerror',lambda e:errors.append(str(e)))
        q.on('request',lambda r:external.append(r.url) if r.url.startswith(('http:','https:')) else None)
        q.evaluate('''([saved,name])=>{window.name=name;const data=new Map(Object.entries(saved));window.__probe={data,writes:[],popup:null};Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>data.get(k)??null,setItem:(k,v)=>{data.set(k,String(v));window.__probe.writes.push(k)}}});window.open=(url,name)=>{window.__probe.popup={url,name};return {focus(){}}};}''',[saved or {},name])
        q.set_content(raw.decode('utf-8'),wait_until='load')
        q.locator('#main').wait_for()
        return q
    def saved(q):return q.evaluate('Object.fromEntries(__probe.data)')
    def choose(q,id,yes=True):
        q.locator('.scenario-entry').click()
        q.locator(f'dialog [data-action=scenarioChoose][data-id="{id}"]').click()
        q.locator('#confirmDialogYes' if yes else '#confirmDialogNo').click()
    def shot(q,name):
        if args.screenshots:
            args.screenshots.mkdir(exist_ok=True,parents=True)
            q.screenshot(path=str(args.screenshots/name))
    legacy=page('?scenario=default')
    legacy.evaluate("applyAction('tick',{}, {sym:'BTC',purpose:'real'})")
    records=saved(legacy);original_key=legacy.evaluate('KEY');original=records[original_key]
    check('Explicit original scenario retains exact legacy storage key and existing fixture',original_key=='qsp-ui-demo-str05b-preview-v1' and legacy.evaluate("scenarioId==='default'&&state.pairs.BTC.tick===1"))
    legacy.close()
    home=page(saved=records)
    check('Unqualified entry boots the existing rich-trading scenario',home.evaluate("scenarioId==='rich-trading'&&view.page==='home'&&stored"))
    check('Opening modern entry does not overwrite original progress',saved(home)[original_key]==original and home.evaluate('__probe.writes.length===1&&__probe.writes[0]===KEY'))
    check('Default fixture actually contains versioned V4 strategies, not suppressed warnings',home.evaluate("Object.values(state.pairs).every(p=>p.strategies.every(s=>STR.sourceCompatibility(s).state==='ok'&&s.config.formatVersion==='strategy-config-r01'))"))
    home.locator('.scenario-entry').click()
    cards=home.locator('.scenario-card')
    check('All four scenario choices remain accessible; modern experience listed first',cards.count()==4 and cards.first.locator('b').inner_text()=='丰富交易' and cards.last.locator('b').inner_text()=='原始演示')
    check('Chooser explicitly explains legacy data and default modern entry','默认打开丰富交易' in home.locator('dialog').inner_text() and '不自动升级' in home.locator('dialog').inner_text())
    home.locator('#modalClose').click()
    shot(home,'home.png')
    home.locator('[data-action=openPair][data-id=BTC]').first.click()
    route=home.evaluate('__probe.popup')
    check('BTC popup request explicitly carries rich-trading and its own window name','scenario=rich-trading' in route['url'] and route['name']=='qsp_r02_rich-trading_BTC')
    rich_records=saved(home);rich_key=home.evaluate('KEY');rich_raw=rich_records[rich_key]
    pair=page('?symbol=BTC&scenario=rich-trading',rich_records,route['name'])
    pair.locator('.nav-item[data-id=strategy]').click()
    check('New BTC strategy library has real preconfigured rows and no version-warning indicator',pair.locator('.library-table tbody tr[data-source-id]').count()>0 and pair.locator('.version-hint').count()==0)
    check('New strategy rows resolve fixed source IDs and pass the actual validator',pair.evaluate("p().strategies.every(s=>STR.sourceCompatibility(s).state==='ok')"))
    check('Legitimate reference uncertainty remains visible',pair.locator('.library-table').get_by_text('引用待核',exact=False).count()>0)
    shot(pair,'strategy.png')
    check('Viewing the strategy library is read-only',saved(pair)==rich_records and pair.evaluate('__probe.writes.length===0'))
    pair.close()
    choose(home,'default',False)
    check('Cancel switch preserves current scenario and all saved bytes',home.evaluate("scenarioId==='rich-trading'") and saved(home)==rich_records)
    choose(home,'default')
    check('Switch back restores exact original state without rewriting either record',home.evaluate("scenarioId==='default'&&state.pairs.BTC.tick===1") and saved(home)==rich_records)
    home.locator('[data-action=openPair][data-id=BTC]').first.click()
    old_route=home.evaluate('__probe.popup')
    check('Original popup retains old window name and now carries explicit original route','scenario=default' in old_route['url'] and old_route['name']=='qsp_r02_BTC')
    pair_old=page('?symbol=BTC&scenario=default',rich_records,old_route['name'])
    pair_old.locator('.nav-item[data-id=strategy]').click()
    check('Legacy configurations still show version warnings; no silent upgrade',pair_old.locator('.version-hint').count()==2 and all('版本待核' in t for t in pair_old.locator('.version-hint').all_inner_texts()) and saved(pair_old)[original_key]==original)
    pair_old.close()
    choose(home,'rich-trading')
    check('Return to modern experience restores its exact saved state',home.evaluate("scenarioId==='rich-trading'") and saved(home)[rich_key]==rich_raw and saved(home)[original_key]==original)
    old_named=page('?symbol=BTC',rich_records,'qsp_r02_BTC')
    check('An unqualified old popup reload follows new entry and corrects the window identity',old_named.evaluate("scenarioId==='rich-trading'&&window.name==='qsp_r02_rich-trading_BTC'") and saved(old_named)==rich_records)
    old_named.close();home.close()
    check('No script errors or external HTTP requests',not errors and not external)
    browser.close()

report={'status':'PASS','count':len(checks),'checks':checks,'sha256':hashlib.sha256(raw).hexdigest(),'mode':'Chromium set_content with actual candidate, isolated storage and popup stubs','pageerrors':errors,'external_requests':external,'limitations':['No native HTTP/file:// navigation, native cross-window storage or real persistence evidence.','No formal algorithm, transaction or account verification.']}
if args.report:args.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print(json.dumps(report,ensure_ascii=False,indent=2))
