"""UX07-C: actual assembled HTML visual consistency; no formal engineering claims."""
import argparse, hashlib, json, os, re, shutil, sys
from pathlib import Path
from m02_surface import m02_dom, M02_CLONE
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]
ap=argparse.ArgumentParser();ap.add_argument('--baseline',type=Path,required=True);ap.add_argument('--report',type=Path,required=True);ap.add_argument('--screenshots',type=Path);a=ap.parse_args()
raw=(D/'index.html').read_bytes();base=a.baseline.read_bytes()
report={'status':'FAIL','mode':'Chromium set_content, isolated storage stubs','sha256':hashlib.sha256(raw).hexdigest(),'baseline_sha256':hashlib.sha256(base).hexdigest(),'checks':[],'surfaces':[],'pageerrors':[],'external_requests':[],'limitations':['Synthetic demo only. No native HTTP/file:// windows, real persistence, cross-window synchronization, or formal engineering acceptance.','Invalid values injected only in isolated display tests. Finite nonempty numeric strings retain display compatibility.']}
def check(n,ok):
 if not ok:raise AssertionError(n)
 report['checks'].append(n);print('PASS',n,flush=True)
opts={'headless':True,'args':['--no-sandbox','--disable-dev-shm-usage']};exe=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
if exe:opts['executable_path']=exe
try:
 with sync_playwright() as pw:
  b=pw.chromium.launch(**opts)
  def make(content):
   p=b.new_page(viewport={'width':1440,'height':900});p.goto("about:blank?scenario=default",wait_until="load");p.set_default_timeout(4000);p.on('pageerror',lambda e:report['pageerrors'].append(str(e)));p.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
   p.evaluate('''()=>{const m=new Map();Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>m.get(k)??null,setItem:(k,v)=>m.set(k,String(v))}})}''');p.set_content(content.decode(),wait_until='load');return p
  old=make(base);q=make(raw)
  def shot(n,p=q):
   if a.screenshots:a.screenshots.mkdir(exist_ok=True,parents=True);p.wait_for_timeout(240);p.screenshot(path=str(a.screenshots/f'QSP_UX07C_{n}.png'))
  def go(p,pg,t=''):
   p.evaluate('''([pg,t])=>{view.sym=['home','settings'].includes(pg)?'':'BTC';view.page=pg;view.tab=t;view.homeDetail='';view.printing=false;view.resultTask='';view.resultChild='';draw()}''',[pg,t])
  def state(p):return p.evaluate('JSON.stringify(state)')
  def scene(p,s):p.evaluate('id=>enterScenario(id)',s)
  def align(p,sel,cols,side='right'):
   return p.locator(sel).first.evaluate('''(t,[cols,side])=>cols.every(c=>[...t.rows].every(r=>!r.cells[c-1]||getComputedStyle(r.cells[c-1]).textAlign===side))''',[cols,side])
  def surface(p):return p.evaluate('''()=>{let m=$('#main'),b=document.documentElement;let clockOriginal=m.querySelector('#clock');const el=m;'''+M02_CLONE+'''const copy=c,clock=copy.querySelector('#clock');if(clock)clock.textContent='北京时间';return {clock:clockOriginal?clockOriginal.textContent.trim():null,text:copy.textContent.replace(/\\s+/g,' ').trim(),buttons:[...copy.querySelectorAll('button')].map(x=>[x.dataset.action||'',x.dataset.id||'',x.disabled,x.textContent.trim()]),main:[m.clientWidth,m.scrollWidth],body:[b.clientWidth,b.scrollWidth],unlabelled:[...m.querySelectorAll('button')].filter(x=>!x.disabled&&!x.textContent.trim()&&!x.title&&!x.getAttribute('aria-label')).length}}''')
  def same(label):
   s,t=surface(old),surface(q);report['surfaces'].append({'label':label,'body':t['body'],'main':t['main'],'buttons':len(t['buttons'])})
   check(label+' 原数据、动作、页面边界保持',re.sub(r'(?<![\d.])\+0\.00(?!\d)','0.00',s['text'])==t['text'] and ((s['clock'] is None and t['clock'] is None) or (s['clock'] is not None and t['clock'] is not None and all(re.fullmatch(r'\d{2}:\d{2}:\d{2} 北京时间',v) for v in (s['clock'],t['clock'])))) and s['buttons']==t['buttons'] and t['main'][1]<=t['main'][0]+2 and t['body'][1]<=t['body'][0]+2 and t['unlabelled']==0)
  for p in [old,q]:p.locator('[data-action=homeDetailTab][data-id=reconcile]').click();p.locator('#homeDetailContent').scroll_into_view_if_needed()
  diff=lambda p:p.locator('#homeDetailContent tbody tr').first.locator('td').nth(3).locator('span')
  check('母版实际复现：零差额标为正收益色',diff(old).inner_text()=='+0.00 U' and 'good' in diff(old).get_attribute('class'));shot('reconcile_before',old)
  check('当前零差额保留零且非红绿',diff(q).inner_text()=='0.00 U' and diff(q).get_attribute('class')=='');shot('reconcile_after')
  check('母版格式化缺证问题实际复现',old.evaluate("fmt('')==='0.00'&&fmt(false)==='0.00'&&quantity(NaN)==='NaN'&&percent(Infinity)==='—%'&&amount(Infinity)==='— U'"))
  check('缺证不填零、不附符号单位',q.evaluate("[null,undefined,'','  ',false,true,NaN,Infinity,-Infinity,{},[]].every(v=>[fmt(v),quantity(v),signed(v),amount(v),percent(v)].every(x=>x==='—')&&tone(v)==='muted')"))
  check('合法数值、原精度、零和正负色',q.evaluate("fmt('12.34')==='12.34'&&fmt(1000.125,3)==='1,000.125'&&quantity(.12345678)==='0.12345678'&&signed(100)==='+100.00'&&signed(-100)==='-100.00'&&tone(100)==='good'&&tone(-100)==='bad'&&signed(0)==='0.00'&&signed(-0)==='0.00'&&tone(0)===''&&percent(0)==='0.00%'&&amount(0)==='0.00 U'"))
  for p in [old,q]:go(p,'home')
  initial=state(q);check('原始情景完整模型相同',state(old)==initial);same('公共首页');check('首页本金、权益、收益对齐',align(q,'.home-windows table',[3,4,5]));shot('home')
  surfaces={'market':[''],'strategy':['策略管理','应用快照'],'portfolio':['当前持仓','资金变动','运行配置'],'trading':['当前订单','历史订单','成交与费用','关键记录'],'backtest':['回测结果','回测任务','数据集管理'],'shadow':['当前持仓','模拟订单','虚拟资金','历史周期']}
  for pg,ts in surfaces.items():
   for t in ts:
    for p in [old,q]:go(p,pg,t)
    same('原始 '+pg+'/'+t)
   check('原始 '+pg+' 浏览不写入',state(q)==initial==state(old))
  for p in [old,q]:scene(p,'rich-trading');go(p,'portfolio','当前持仓')
  before=state(q);check('丰富交易原数据相同',state(old)==before);check('母版持仓数字列左对齐实测',align(old,'.portfolio-share-table table',[2,3,4],'left'));same('丰富交易 REAL 持仓');check('持仓数字列对齐且操作列左对齐',align(q,'.portfolio-share-table table',[2,3,4]) and align(q,'.portfolio-share-table table',[7],'left'));shot('holdings_before',old);shot('holdings_after')
  for pg in ['trading','shadow']:
   for p in [old,q]:go(p,pg,'当前订单' if pg=='trading' else '模拟订单')
   same('丰富交易 '+pg+' 当前订单');check(pg+' 限价、委托量、余量、占用对齐且操作列保持',align(q,'.trade-current-orders table',[3,4,6,7]) and align(q,'.trade-current-orders table',[9],'left'))
   if pg=='trading':shot('orders_before',old);shot('orders_after')
   else:shot('shadow_orders')
   for mode,sel,cols in [('历史订单','.trade-history-orders table',[3,4,5]),('成交与费用','.trade-fill-orders table',[3,4])]:
    for p in [old,q]:
     if pg=='trading':go(p,pg,mode)
     else:p.locator(f'[data-action=shadowOrderView][data-id="{mode}"]').click()
    same('丰富交易 '+pg+' '+mode);check(pg+' '+mode+' 对齐',align(q,sel,cols))
   q.locator('.trade-fill-orders [data-action=orderDetail]').first.click();check(pg+' 原成交详情数量金额列对齐',q.locator('.order-detail-fills table').count()==1 and align(q,'.order-detail-fills table',[2,3,4,6]));q.locator('#modalClose').click()
  check('丰富交易只读查询不写入',state(q)==before==state(old))
  for p in [old,q]:scene(p,'rich-backtest');go(p,'backtest','回测结果');p.evaluate('''()=>{let t=p().tasks[0],c=t.children.find(c=>c.result?.pnl===0);view.resultTask=t.id;view.resultChild=c.id;draw()}''')
  before=state(q);same('丰富回测 原零成交结果');check('零收益和零NAV保留且中性',q.locator('.bt-result-metrics .metric-value').inner_text().startswith('0.00') and 'muted' in q.locator('.bt-result-metrics .metric-value').get_attribute('class') and q.locator('.bt-result-return strong').inner_text()=='0.00%' and state(q)==before==state(old));shot('backtest_zero')
  scene(q,'default')
  for pg,purpose in [('portfolio','real'),('shadow','shadow')]:
   go(q,pg,'当前持仓');q.evaluate(f'p().{purpose}.pnl=0;draw()');v=q.locator('.portfolio-overview .metric-value').nth(2);check(pg+' 零收益中性',v.inner_text().startswith('0.00') and not any(x in v.get_attribute('class').split() for x in ['good','bad']));q.evaluate(f'p().{purpose}.pnl=null;draw()');check(pg+' 缺失收益不是零',v.inner_text().startswith('—') and 'muted' in v.get_attribute('class'))
  for p in [old,q]:scene(p,'rich-trading')
  for w,h in [(1280,720),(390,844)]:
   for p in [old,q]:p.set_viewport_size({'width':w,'height':h})
   for pg,t in [('home',''),('portfolio','当前持仓'),('trading','当前订单'),('shadow','模拟订单')]:
    for p in [old,q]:go(p,pg,t)
    same(f'{w}×{h} {pg}')
  shot('narrow_shadow_orders');check('无脚本异常',not report['pageerrors']);check('无外部HTTP请求',not report['external_requests']);b.close()
 report['status']='PASS'
except Exception as e:report['error']=str(e);print('FAIL',str(e),flush=True)
finally:a.report.parent.mkdir(exist_ok=True,parents=True);a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n')
print(report['status'],len(report['checks']),'checks',flush=True);sys.exit(0 if report['status']=='PASS' else 1)
