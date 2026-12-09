"""UX07-B: actual Chromium interaction, synthetic storage conflict injection only."""
from pathlib import Path
import argparse, hashlib, json, os, shutil, sys
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]
p=argparse.ArgumentParser();p.add_argument('--baseline',type=Path,help='Historical UX07-A HTML, only needed to reproduce the old defects');p.add_argument('--report',type=Path,required=True);p.add_argument('--screenshots',type=Path);a=p.parse_args()
report={'status':'FAIL','mode':'Chromium content load; isolated storage stub; real input and click/keyboard actions','sha256':hashlib.sha256((D/'index.html').read_bytes()).hexdigest(),'baseline_sha256':hashlib.sha256(a.baseline.read_bytes()).hexdigest() if a.baseline else None,'checks':[],'pageerrors':[],'external_requests':[],'limits':['同修订分歧通过独立存储桩注入，不代表真实跨窗口或事务验收。','演示资金、成交及数据均为合成。']}
def check(name,ok):
 if not ok:raise AssertionError(name)
 report['checks'].append(name);print('PASS',name,flush=True)
opts={'headless':True,'args':['--no-sandbox','--disable-dev-shm-usage']};exe=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
if exe:opts['executable_path']=exe
try:
 with sync_playwright() as pw:
  b=pw.chromium.launch(**opts)
  def make(path):
   q=b.new_page(viewport={'width':1440,'height':900});q.goto("about:blank?scenario=default",wait_until="load");q.set_default_timeout(5000);q.on('pageerror',lambda e:report['pageerrors'].append(str(e)));q.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
   q.evaluate('''()=>{let m=new Map();Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>m.get(k)??null,setItem:(k,v)=>m.set(k,String(v))}})}''');q.set_content(path.read_text(),wait_until='load');return q
  def go(q,pg='backtest',tab='数据集管理'):
   q.evaluate('([pg,t])=>{view.sym="BTC";view.page=pg;view.tab=t;draw()}',[pg,tab]);q.wait_for_timeout(100)
  def state(q):return q.evaluate('CP(state)')
  def act(q,k,id=None):return q.locator(f'#main [data-action="{k}"]'+(f'[data-id="{id}"]' if id else '')).first
  def field(q,n):return q.locator(f'#opForm [name="{n}"]')
  def button(q):return q.locator('#confirmOp')
  def error(q):return q.locator('#formError').inner_text()
  def close(q):q.keyboard.press('Escape');q.locator('dialog[open]').wait_for(state='hidden');q.wait_for_timeout(130)
  def shot(q,name):
   if a.screenshots:a.screenshots.mkdir(parents=True,exist_ok=True);q.wait_for_timeout(180);q.screenshot(path=str(a.screenshots/name))
  def create(q,name):act(q,'newDataset').click();field(q,'name').fill(name)
  def rename(q):act(q,'renameDataset').click();field(q,'name').fill('待确认名称')
  def divergent(q):return q.evaluate('''()=>{let v=CP(state);v.pairs.BTC.datasets[0].note='同修订外部新说明';localStorage.setItem(KEY,JSON.stringify(v));return v;}''')
  if a.baseline:
   old=make(a.baseline);go(old);before=state(old);create(old,'母版回车复现');old.keyboard.press('Enter');check('母版第一次回车仅预览',state(old)==before and old.locator('#preview').is_visible());old.keyboard.press('Enter');check('母版第二次输入框回车直接提交缺陷复现',state(old)['rev']==before['rev']+1 and not old.locator('dialog[open]').count());old.close()
   old=make(a.baseline);go(old);rename(old);button(old).click();changed=divergent(old);button(old).click();check('母版同修订说明被旧表单覆盖缺陷复现',state(old)['rev']==changed['rev']+1 and state(old)['pairs']['BTC']['datasets'][0]['note']!='同修订外部新说明');old.close()
  q=make(D/'index.html');go(q);before=state(q);create(q,'UX07-B 键盘确认');q.keyboard.press('Enter');check('第一次回车只预览并转移焦点',state(q)==before and q.locator('#preview').is_visible() and q.evaluate("document.activeElement.id==='preview'"));q.keyboard.press('Enter');check('连续回车不执行且预览保留',state(q)==before and q.locator('#preview').is_visible());field(q,'name').focus();q.keyboard.press('Enter');check('预览后输入框回车不作为本人确认',state(q)==before and q.locator('#preview').is_visible());shot(q,'QSP_UX07B_keyboard_preview.png');button(q).focus();q.keyboard.press('Enter');check('明确键盘确认仅登记一次',state(q)['rev']==before['rev']+1 and len(state(q)['pairs']['BTC']['datasets'])==len(before['pairs']['BTC']['datasets'])+1 and not q.locator('dialog[open]').count());check('数据集登记不启动任务或改变账户',state(q)['account']==before['account'] and state(q)['pairs']['BTC']['tasks']==before['pairs']['BTC']['tasks'] and state(q)['pairs']['BTC']['datasets'][0]['status']=='保存中')
  before=state(q);create(q,'双击保护');button(q).dblclick(delay=30);check('双击预览按钮不直接写入',state(q)==before and q.locator('#preview').is_visible());close(q);check('取消保留原数据集',state(q)==before)
  rename(q);button(q).click();changed=divergent(q);button(q).click();check('同修订实际说明变化拒绝旧确认',state(q)==changed and '原依据已变化' in error(q) and q.locator('#preview').is_hidden());shot(q,'QSP_UX07B_stale_preview.png');close(q);check('关闭后保留外部记录',state(q)==changed);rename(q);check('重开读取真实最新说明',field(q,'note').input_value()=='同修订外部新说明');field(q,'note').fill('明确新说明');button(q).click();field(q,'name').fill('重新预览名称');check('修改输入撤销旧预览且不写入',q.locator('#preview').is_hidden() and state(q)==changed);button(q).click();button(q).click();check('明确两步编辑保留原固定数据身份',state(q)['rev']==changed['rev']+1 and state(q)['pairs']['BTC']['datasets'][0]['id']==changed['pairs']['BTC']['datasets'][0]['id'] and state(q)['pairs']['BTC']['datasets'][0]['note']=='明确新说明');q.close()
  q=make(D/'index.html');go(q,'portfolio','当前持仓');before=state(q);act(q,'lock').click();button(q).click();check('份额锁定预览不改变原订单',state(q)==before);changed=q.evaluate('''()=>{let v=CP(state),id=document.activeElement.id;v.pairs.BTC.real.positions[0].locked=!v.pairs.BTC.real.positions[0].locked;localStorage.setItem(KEY,JSON.stringify(v));return v;}''');button(q).click();check('人工锁同修订分歧拒绝旧切换',state(q)==changed and '原依据已变化' in error(q));close(q)
  act(q,'sell').click();button(q).click();before=state(q);q.evaluate('view.sym="ETH"');button(q).click();check('原页面身份改变拒绝旧卖出预览',state(q)==before and '原操作页面或身份已变化' in error(q));close(q);go(q,'portfolio','当前持仓');
  go(q,'portfolio','资金变动');before=state(q);act(q,'fund','add').click();field(q,'amount').fill('10');button(q).click();check('REAL 增资仍仅预览',state(q)==before and q.locator('#preview').is_visible());button(q).click();after=state(q);check('REAL 资金确认一次且独立模拟保持',after['rev']==before['rev']+1 and after['pairs']['BTC']['real']['capital']==before['pairs']['BTC']['real']['capital']+10 and after['pairs']['BTC']['shadow']==before['pairs']['BTC']['shadow']);go(q,'shadow','虚拟资金');before=state(q);act(q,'fund','add').click();field(q,'amount').fill('5');button(q).click();button(q).click();after=state(q);check('Shadow 资金确认一次且公共及 REAL 保持',after['rev']==before['rev']+1 and after['pairs']['BTC']['shadow']['capital']==before['pairs']['BTC']['shadow']['capital']+5 and after['account']==before['account'] and after['pairs']['BTC']['real']==before['pairs']['BTC']['real']);q.close()
  q=make(D/'index.html');go(q);before=state(q);create(q,'保存受限测试');button(q).click();q.evaluate("()=>{localStorage.setItem=()=>{throw Error('test storage unavailable')};}");button(q).click();check('存储失败保留原临时进度且不冒称已保存',state(q)['rev']==before['rev']+1 and q.evaluate('!stored') and '保存受限' in q.locator('#toast').inner_text());shot(q,'QSP_UX07B_temporary_feedback.png');q.close()
  check('无脚本异常',not report['pageerrors']);check('无外部网络请求',not report['external_requests']);b.close()
 report['status']='PASS'
except Exception as e:report['error']=str(e);print('FAIL',str(e),flush=True)
finally:
 report['count']=len(report['checks']);a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n');print(report['status'],report['count'],flush=True)
sys.exit(0 if report['status']=='PASS' else 1)
