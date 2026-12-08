"""UX02-B: actual Chromium content-load rich scenario, isolated storage/popup stubs.
The default and V4 start records are not mutated by this scenario. Native transport
is tested separately in window-regression.py, never inferred from this suite.
"""
from pathlib import Path
from playwright.sync_api import sync_playwright
import argparse, json, os, shutil
D=Path(__file__).resolve().parents[1]
html=(D/'index.html').read_text(encoding='utf-8')
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--report',type=Path)
parser.add_argument('--screenshots',type=Path)
args=parser.parse_args()
if args.screenshots:args.screenshots.mkdir(parents=True,exist_ok=True)
launch={'headless':True,'args':['--disable-dev-shm-usage']}
exe=os.environ.get('QSP_CHROMIUM') or shutil.which('chromium')
if exe:launch['executable_path']=exe
if hasattr(os,'geteuid') and os.geteuid()==0:launch['args'].append('--no-sandbox')
checks=[];errors=[];external=[]
def check(label,condition=True):
    if not condition:raise AssertionError(label)
    checks.append(label);print('PASS '+label,flush=True)
def exercise(q):
    q.set_default_timeout(6000)
    q.evaluate('''() => {const data=new Map();window.__sceneProbe={data,writes:[],fail:false};Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>data.get(k)??null,setItem:(k,v)=>{if(window.__sceneProbe.fail)throw Error('quota');data.set(k,String(v));window.__sceneProbe.writes.push(k)}}});}''')
    q.set_content(html,wait_until='load');q.locator('.home-dashboard').wait_for()
    def state():return q.evaluate('JSON.stringify(state)')
    def saved(id):return q.evaluate('id=>window.__sceneProbe.data.get(scenarioKey(id))??null',id)
    def choose(id,confirm=True):
        q.locator('.scenario-entry').click();q.locator(f'dialog [data-action="scenarioChoose"][data-id="{id}"]').click();q.locator('#confirmDialogYes' if confirm else '#confirmDialogNo').click();q.wait_for_timeout(100)
    def nav(pg):q.locator(f'.nav-item[data-id="{pg}"]').click()
    def tab(name):q.locator(f'#main [role="tab"][data-id="{name}"]').click()
    def close():q.locator('#modalClose').click();q.wait_for_timeout(90)
    def shot(name):
        if args.screenshots:q.screenshot(path=str(args.screenshots/name))
    # Start from actual mutated records for both existing scenarios, not empty names alone.
    q.evaluate("applyAction('tick',{}, {sym:'BTC',purpose:'real'})");base=saved('default')
    choose('v4-start');q.evaluate("applyAction('tick',{}, {sym:'ETH',purpose:'real'})");v4=saved('v4-start')
    check('Original and V4 start both retain independent progress',base is not None and v4==state() and saved('default')==base and saved('rich-trading') is None)
    q.locator('.scenario-entry').click();check('Rich trading remains a third explicit card among four',q.locator('.scenario-card').count()==4 and '丰富交易' in q.locator('.scenario-cards').inner_text());shot('scenario-picker.png');close()
    choose('rich-trading',False);check('Cancel rich scenario switch is read-only',q.evaluate("scenarioId==='v4-start'") and state()==v4 and saved('rich-trading') is None)
    choose('rich-trading');initial=state();check('Rich scenario independent account and persisted namespace',q.evaluate("scenarioId==='rich-trading'&&state.account.identity==='SPOT · QSP-DEMO-RICH'&&state.account.cash===13000&&view.page==='home'&&stored") and saved('rich-trading')==initial and saved('default')==base and saved('v4-start')==v4);shot('rich-home.png')
    q.evaluate("window.__sceneOpen=null;window.open=(url,name)=>{window.__sceneOpen={url,name};return {focus(){}}}")
    q.locator('[data-action="openPair"][data-id="BTC"]').click();check('Rich BTC window has isolated scenario URL and identity',q.evaluate("window.__sceneOpen.name==='qsp_r02_rich-trading_BTC'&&new URL(window.__sceneOpen.url).searchParams.get('scenario')==='rich-trading'"))
    # Host window navigation is blocked in this environment. Enter the original real runtime in-place.
    q.evaluate("view.sym='BTC';view.page='market';view.tab='';draw()");nav('trading');data=json.loads(state());r=data['pairs']['BTC']['real'];active=[o for o in r['orders'] if o['status'] in ('未成交','部分成交','结果未知')];history=[o for o in r['orders'] if o not in active];filled=[o for o in r['orders'] if o['filled']>0]
    check('Current orders match all live original responsibilities',q.locator('#main .data-table tbody tr').count()==len(active) and len(r['orders'])==246 and len(active)>10)
    check('Current UI separates unknown lookup from cancel; no inline demo fault action',q.locator('#main [data-action="orderUnknown"]').count()==0 and q.locator('#main [data-action="orderCheck"]').count()==sum(o['status']=='结果未知' for o in active) and q.locator('#main [data-action="cancel"]').count()==sum(o['status']!='结果未知' for o in active));shot('trading-current.png')
    tab('历史订单');shot('trading-history.png');seen=[];bounded=True
    for i in range((len(history)+29)//30):
        ids=q.locator('#tradeHistoryResults [data-action=orderDetail]').evaluate_all('(es)=>es.map(e=>e.dataset.id)');seen.extend(ids);bounded=bounded and 0<len(ids)<=30
        if i+1<(len(history)+29)//30:q.locator('#tradeHistoryNext').click()
    check('Bounded history renders every original terminal order exactly once in newest-first order',bounded and len(history)>200 and seen==[o['id'] for o in sorted(history,key=lambda o:o['at'],reverse=True)])
    tab('成交与费用');seen=[];bounded=True;ordered=sorted(filled,key=lambda o:o['at'],reverse=True)
    for i in range((len(ordered)+29)//30):
        ids=q.locator('#tradeFillResults [data-action=orderDetail]').evaluate_all('(es)=>es.map(e=>e.dataset.id)');seen.extend(ids);bounded=bounded and 0<len(ids)<=30
        if i+1<(len(ordered)+29)//30:q.locator('#tradeFillNext').click()
    check('Bounded Fill summary contains every order with prior filled quantity exactly once',bounded and seen==[o['id'] for o in ordered]);
    # Navigate to the same original BUY used by the former unbounded regression.
    o=next(o for o in filled if len(o['demoFills'])==2 and o['side']=='买入');target_page=next(i for i,x in enumerate(ordered) if x['id']==o['id'])//30
    for _ in range((len(ordered)-1)//30-target_page):q.locator('#tradeFillPrev').click()
    q.locator(f'#main [data-action="orderDetail"][data-id="{o["id"]}"]').click();check('Order detail displays both original synthetic Fill rows',q.locator('dialog .data-table tbody tr').count()==2 and all(f['id'] in q.locator('dialog').inner_text() for f in o['demoFills']) and '逐笔成交（合成）' in q.locator('dialog').inner_text());shot('fill-detail.png')
    check('Reading Fill detail makes no new transaction or write',state()==initial)
    q.locator('dialog [data-action="snapshotDetail"]').click();check('Order detail resolves exact immutable original snapshot',o['snap'] in q.locator('dialog').inner_text() and '快照' in q.locator('#dialogTitle').inner_text());close()
    nav('portfolio');check('Portfolio shows only positive remaining shares',q.locator('#main [data-action="positionDetail"]').count()==24 and len(r['positions'])==124);shot('positions.png')
    q.locator('#main [data-action="positionDetail"]').first.click();check('Share details preserve both cost bases and original snapshot references','现金成本' in q.locator('dialog').inner_text() and '原买入快照' in q.locator('dialog').inner_text() and '当前卖出快照' in q.locator('dialog').inner_text());close()
    nav('trading');tab('当前订单');partial=next(x for x in active if x['status']=='部分成交' and x['side']=='卖出');q.locator(f'#main [data-action="cancel"][data-id="{partial["id"]}"]').click();check('Partial cancellation preview is read-only',state()==initial and q.locator('.order-action-impact').is_visible());q.locator('#cancelOrderAction').click();check('Cancel preview preserves all rich original data',state()==initial)
    q.locator(f'#main [data-action="cancel"][data-id="{partial["id"]}"]').click();q.locator('#confirmOrderAction').click();after=json.loads(state());a=after['pairs']['BTC']['real'];z=next(x for x in a['orders'] if x['id']==partial['id']);check('Confirm partial cancellation retains all Fill/fee facts and clears only remainder',z['status']=='部分成交 · 余量取消' and z['reserve']==0 and z['demoFills']==partial['demoFills'] and z['fee']==partial['fee'] and a['positions']==r['positions'] and a['cash']==r['cash'] and [x for x in a['orders'] if x['id']!=z['id']]==[x for x in r['orders'] if x['id']!=z['id']]);check('Partial cancellation never changes other scenario or purpose',saved('default')==base and saved('v4-start')==v4 and after['pairs']['BTC']['shadow']==data['pairs']['BTC']['shadow'] and after['account']==data['account'])
    unknown=next(x for x in active if x['status']=='结果未知' and x['filled']>0);check('Unknown filled order requires original lookup; no cancellation control',q.locator(f'#main [data-action="orderCheck"][data-id="{unknown["id"]}"]').count()==1 and q.locator(f'#main [data-action="cancel"][data-id="{unknown["id"]}"]').count()==0)
    q.locator(f'#main [data-action="orderCheck"][data-id="{unknown["id"]}"]').click();q.locator('#confirmOrderAction').click();n=q.evaluate('(id)=>state.pairs.BTC.real.orders.find(o=>o.id===id)',unknown['id']);check('Original lookup preserves unknown order reservation and Fill',n['status']=='部分成交' and n['reserve']==unknown['reserve'] and n['demoFills']==unknown['demoFills'])
    nav('shadow');sh=data['pairs']['BTC']['shadow'];share_ids=q.locator('#main [data-action="positionDetail"]').evaluate_all('(es)=>es.map(e=>e.dataset.id)')
    print('Shadow purpose/identity diagnostic:',json.dumps({'label':q.locator('.shadow-purpose').inner_text(),'share_count':len(share_ids),'run':q.evaluate('r().id'),'purpose':q.evaluate('r().purpose')},ensure_ascii=False),flush=True)
    check('Shadow rich shares retain independent purpose and balance',len(share_ids)==10 and share_ids==[x['id'] for x in sh['positions'] if x['qty']>0] and q.locator('.shadow-purpose').inner_text()=='模拟盘 · 独立虚拟资金' and q.evaluate('view.page==="shadow"&&r().purpose==="shadow"') and q.evaluate('CP(r())')==sh and q.evaluate('CP(state.account)')==data['account']);q.get_by_role('button',name='查看未完委托',exact=True).click();check('Shadow jump lists only its own active orders',q.evaluate("view.tab==='模拟订单'") and q.locator('#main .data-table tbody tr').count()==sum(o['status'] in ('未成交','部分成交','结果未知') for o in sh['orders']) and set(q.locator('#main [data-action="orderDetail"]').evaluate_all('(es)=>es.map(e=>e.dataset.id)'))=={o['id'] for o in sh['orders'] if o['status'] in ('未成交','部分成交','结果未知')});shot('shadow-current.png')
    q.evaluate("view.sym='ETH';view.page='trading';view.tab='当前订单';draw()");check('ETH rich smaller sample remains separate from BTC',q.locator('#main [data-action="orderDetail"]').count()==sum(o['status'] in ('未成交','部分成交','结果未知') for o in data['pairs']['ETH']['real']['orders']) and 'ETH/USDT' in q.locator('#main').inner_text());q.evaluate("view.sym='SOL';view.page='trading';view.tab='';draw()");check('SOL retains genuine empty run experience', '无活动实盘周期' in q.locator('#main').inner_text())
    progress=saved('rich-trading');check('Rich mutations remain scoped and persist to third key',progress==state() and progress!=initial and saved('default')==base and saved('v4-start')==v4)
    choose('default');check('Returning to original restores exact prior saved record',state()==base);choose('v4-start');check('Returning to V4 start restores exact prior saved record',state()==v4);choose('rich-trading');check('Re-enter rich restores modified order states, no regeneration',state()==progress and saved('rich-trading')==progress)
    q.evaluate("view.sym='BTC';view.page='trading';view.tab='当前订单';draw()");q.locator('[data-action="demoTools"]').click();q.locator('dialog [data-action="reset"]').click();check('Reset dialog names only rich scenario','丰富交易' in q.locator('.modalbody').inner_text() and '其他情景' in q.locator('.modalbody').inner_text());q.locator('#confirmDialogYes').click();check('Rich reset regenerates deterministic fixture only',q.evaluate("JSON.stringify({...state,rev:0})===JSON.stringify(richTradingFixture())") and saved('default')==base and saved('v4-start')==v4)
    # Narrow viewport: confirm actual ability to read detail without losing fixed close action.
    q.set_viewport_size({'width':390,'height':700});q.locator('.scenario-entry').click();check('All four cards and fixed close control in narrow window',q.locator('.scenario-card').count()==4 and q.locator('#infoClose').is_visible());close()
    q.set_viewport_size({'width':1440,'height':900});
    check('No implicit external data requests or scripts errors',not errors and not external)
    return {'status':'PASS','count':len(checks),'checks':checks,'pageerrors':errors,'external_requests':external,'mode':'Actual Chromium content-load with storage/popup stubs','limitations':['Native independent-window navigation, reload and storage transport not asserted here','Synthetic ledger samples, not actual exchange Fill or formal fee/transaction evidence']}
with sync_playwright() as pw:
    b=pw.chromium.launch(**launch);c=b.new_context(viewport={'width':1440,'height':900});q=c.new_page();q.goto("about:blank?scenario=default",wait_until="load");q.on('pageerror',lambda e:errors.append(str(e)));q.on('request',lambda r:external.append(r.url) if r.url.startswith(('http:','https:')) else None)
    report=exercise(q);c.close();b.close()
if args.report:args.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
print(json.dumps(report,ensure_ascii=False,indent=2))
