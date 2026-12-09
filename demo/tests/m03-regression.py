"""M03 seven approved presentation changes; actual Chromium, isolated demo storage."""
import argparse, hashlib, json, os, shutil
from pathlib import Path
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1];raw=(D/'index.html').read_bytes()
p=argparse.ArgumentParser();p.add_argument('--report',type=Path);p.add_argument('--screenshots',type=Path);a=p.parse_args()
checks=[];errors=[];external=[]
def check(n,v):
 if not v:raise AssertionError(n)
 checks.append(n);print('PASS '+n,flush=True)
opts={'headless':True,'args':['--no-sandbox','--disable-dev-shm-usage']};exe=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
if exe:opts['executable_path']=exe
with sync_playwright() as pw:
 b=pw.chromium.launch(**opts);q=b.new_page(viewport={'width':1440,'height':900});q.goto('about:blank?symbol=BTC&scenario=rich-trading');q.set_default_timeout(8000)
 q.on('pageerror',lambda e:errors.append(str(e)));q.on('request',lambda r:external.append(r.url) if r.url.startswith(('http:','https:')) else None)
 q.evaluate('''()=>{const d=new Map();Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>d.get(k)??null,setItem:(k,v)=>d.set(k,String(v))}});window.open=(url,name)=>{window.__popup={url,name};return {focus(){}}};}''');q.set_content(raw.decode(),wait_until='load')
 def nav(k):q.locator(f'.nav-item[data-id={k}]').click()
 def tab(t):q.locator(f'#main [role=tab][data-id="{t}"]').click()
 def act(k,id=None):return q.locator(f'#main [data-action="{k}"]'+(f'[data-id="{id}"]' if id is not None else ''))
 def state():return q.evaluate('CP(state)')
 def close():q.locator('#modalClose').click()
 def shot(n):
  if a.screenshots:a.screenshots.mkdir(parents=True,exist_ok=True);q.evaluate("$('#toast').className=''");q.screenshot(path=str(a.screenshots/n))
 def fits():return q.evaluate('$("#main").scrollWidth<=$("#main").clientWidth+2')
 before=state();link=q.locator('.rail-link');check('04 centered home text without arrow',link.inner_text()=='首页' and link.evaluate('''e=>{let a=e.querySelector('svg').getBoundingClientRect(),b=e.querySelector('span').getBoundingClientRect();return Math.abs(a.x+a.width/2-b.x-b.width/2)<1}'''))
 link.click();check('04 original popup scope retained',q.evaluate("__popup.name===scenarioWindowName('','rich-trading')&&new URL(__popup.url).searchParams.get('scenario')==='rich-trading'"))
 for k in ['real','shadow']:
  q.locator(f'[data-print-tab={k}]').click();q.get_by_role('switch',name=('实盘' if k=='real' else '模拟')+'判断打印').click()
 def header_ok(k):return q.evaluate('''k=>{const p=$(`[data-print-pane=${k}]`),h=p.querySelector('.print-desk-head'),a=h.querySelector('.print-actions'),l=p.querySelector('.console'),bs=[...a.querySelectorAll('button')],centers=bs.map(e=>e.getBoundingClientRect().y+e.getBoundingClientRect().height/2);return bs.some(e=>e.dataset.action==='print')&&bs.some(e=>e.dataset.printJump===k)&&bs.at(-1).dataset.action==='printToggle'&&Math.max(...centers)-Math.min(...centers)<2&&!p.querySelector('.print-panel-tools,.print-status')&&l.getBoundingClientRect().top-h.getBoundingClientRect().bottom<12}''',k)
 check('01 single header combines both original tools and switch',header_ok('shadow'));q.locator('[data-action=printLayout]').click();check('01 each split pane has a compact single header',all(header_ok(k) for k in ['real','shadow']));q.locator('#printArea').scroll_into_view_if_needed();shot('market-split.png')
 q.evaluate("p().real.phase='已暂停';write();draw(true)");check('01 restriction remains accessible and refresh disabled',q.locator('[data-print-pane=real] [data-action=print]').is_disabled() and '当前未运行' in q.locator('[data-print-tab=real]').get_attribute('title') and '当前未运行' in q.locator('[data-print-pane=real] [data-action=print]').get_attribute('aria-description'));q.evaluate("p().real.phase='运行中';write();draw(true)");q.locator('[data-action=printLayout]').click();check('01 merge preserves independent on states',q.evaluate('printDesk.panes.real.on&&printDesk.panes.shadow.on'))
 for purpose,pg in [('real','trading'),('shadow','shadow')]:
  nav(pg)
  if purpose=='shadow':tab('模拟订单');check('03 only two Shadow order queries',act('shadowOrderView').evaluate_all('(es)=>es.map(e=>e.dataset.id)')==['当前订单','历史订单'])
  else:check('03 only three REAL tabs',q.locator('#main .tabs [role=tab]').all_text_contents()==['当前订单','历史订单','关键记录'])
  check('02 '+purpose+' short labels preserve both actions',act('cancel').count()>0 and act('orderCheck').count()>0 and set(act('cancel').all_inner_texts())=={'取消'} and set(act('orderCheck').all_inner_texts())=={'核查'})
  orders=q.evaluate('k=>CP(p()[k].orders)',purpose);current=act('orderDetail').evaluate_all('(es)=>es.map(e=>e.dataset.id)');history=[];s=state()
  act('cancel').first.click();check('02 '+purpose+' cancel opens original read-only preview',q.locator('#confirmOrderAction').is_visible() and state()==s);close();act('orderCheck').first.click();check('02 '+purpose+' lookup retains original impact preview',q.locator('#confirmOrderAction').is_visible() and '原占用' in q.locator('dialog').inner_text() and state()==s);close()
  o=next(o for o in orders if o['id'] in current and o.get('demoFills'));act('orderDetail',o['id']).click();check('03 '+purpose+' current partial/unknown retains exact fills',all(f['id'] in q.locator('dialog').inner_text() for f in o['demoFills']));close()
  if purpose=='real':tab('历史订单')
  else:act('shadowOrderView','历史订单').click()
  while True:
   ids=q.locator('#tradeHistoryResults [data-action=orderDetail]').evaluate_all('(es)=>es.map(e=>e.dataset.id)');check('03 '+purpose+' bounded history page '+str(len(history)//30+1),len(ids)<=30);history+=ids
   n=q.locator('#tradeHistoryNext')
   if not n.count() or n.is_disabled():break
   n.click()
  check('03 '+purpose+' complete disjoint original order coverage',len(current+history)==len(orders)==len(set(current+history)) and set(current+history)=={o['id'] for o in orders});o=next(o for o in orders if o['id'] in history and o.get('demoFills'));q.locator('#tradeHistorySearch').fill(o['id']);act('orderDetail',o['id']).click();check('03 '+purpose+' historical exact fills, fees and snapshot retained',all(f['id'] in q.locator('dialog').inner_text() for f in o['demoFills']) and o['fee'] in q.locator('dialog').inner_text() and o['snap'] in q.locator('dialog').inner_text());close();check('03 '+purpose+' queries read-only',state()==s);shot(purpose+'-orders.png')
 for purpose,pg,t in [('real','portfolio','资金变动'),('shadow','shadow','虚拟资金')]:
  nav(pg);check('05/06 '+purpose+' no heading or holding fund shortcut',act('fund').count()==0);tab(t);check('05/06 '+purpose+' only one record-header action',act('fund').count()==1 and q.locator('.fund-flow-head [data-action=fund]').inner_text()=='资金调整' and not q.locator('.fund-flow-tools,.shadow-fund-kinds,.shadow-configuration').count());check('05/06 '+purpose+' correct public authority boundary',('公共活动周期可授权' in q.locator('.fund-flow-head').inner_text())==(purpose=='real'));shot(purpose+'-funds.png')
  s=state();act('fund').click();kind=q.locator('#opForm [name=kind]');check('05/06 '+purpose+' original three independent kinds',kind.locator('option').evaluate_all('(es)=>es.map(e=>e.value)')==['add','remove','profit'])
  for k in ['add','remove','profit']:
   kind.select_option(k);q.locator('#opForm [name=amount]').fill('1');q.locator('#confirmOp').click();check('05/06 '+purpose+' '+k+' read-only impact preview',q.locator('#preview').is_visible() and state()==s);kind.select_option('remove' if k=='add' else 'add');check('05/06 '+purpose+' '+k+' category change invalidates preview',q.locator('#preview').is_hidden() and state()==s)
  close();tab('运行配置');check('07 '+purpose+' original configuration and lifecycle only',act('fund').count()==0 and act('end').count()==1 and q.locator('.fund-flow-table').count()==0 and '未来资金与风险配置' in q.locator('#main').inner_text());shot(purpose+'-config.png')
  if purpose=='shadow':check('07 original fixed fee, initial capital and plan facts preserved',q.locator('.shadow-fixed-money .portfolio-config-fact').count()==3 and q.locator('.portfolio-config-application .portfolio-config-fact').count()==2);act('end').click();check('07 original end preview requires confirmation',q.locator('#shadowLifecycleConfirm').is_visible() and state()==s);close()
 for w,h in [(1280,720),(390,844)]:
  q.set_viewport_size({'width':w,'height':h});q.wait_for_timeout(250)
  for pg,t in [('portfolio','资金变动'),('shadow','虚拟资金'),('shadow','运行配置')]:nav(pg);tab(t);check(f'{w}x{h} {pg}/{t} fits',fits())
 check('No script errors or external requests',not errors and not external);b.close()
report={'status':'PASS','count':len(checks),'checks':checks,'sha256':hashlib.sha256(raw).hexdigest(),'limitations':['Actual Chromium content loading with isolated storage, not native HTTP/file or production validation.']}
if a.report:a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n')
print(json.dumps(report,ensure_ascii=False,indent=2))
