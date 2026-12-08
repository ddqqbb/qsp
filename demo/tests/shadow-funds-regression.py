"""UX06-C: Chromium content load with isolated test storage, original transitions only."""
from pathlib import Path
import argparse, hashlib, json, os, shutil
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]
p=argparse.ArgumentParser();p.add_argument('--baseline',type=Path,required=True);p.add_argument('--report',type=Path,required=True);p.add_argument('--screenshots',type=Path);p.add_argument('--suite',choices=['funds','config','protect','all'],default='all');a=p.parse_args()
html=(D/'index.html').read_text();base=a.baseline.read_text()
report={'status':'FAIL','suite':a.suite,'sha256':hashlib.sha256((D/'index.html').read_bytes()).hexdigest(),'baseline_sha256':hashlib.sha256(a.baseline.read_bytes()).hexdigest(),'mode':'Chromium set_content, isolated storage stub','checks':[],'pageerrors':[],'external_requests':[],'limitations':['非真实 HTTP/file:// 窗口、刷新、跨窗口存储验收','经济与风险仅使用原合成转换；分页与缺证测试输入不进入产品夹具']}
def check(name,ok):
 if not ok:raise AssertionError(name)
 report['checks'].append(name);print('PASS',name,flush=True)
opts={'headless':True,'args':['--disable-dev-shm-usage','--no-sandbox']};exe=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
if exe:opts['executable_path']=exe
try:
 with sync_playwright() as pw:
  b=pw.chromium.launch(**opts)
  def page(content):
   x=b.new_page(viewport={'width':1440,'height':900});x.goto("about:blank?scenario=default",wait_until="load");x.set_default_timeout(5000);x.on('pageerror',lambda e:report['pageerrors'].append(str(e)));x.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
   x.evaluate('''()=>{const data=new Map();Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>data.get(k)??null,setItem:(k,v)=>data.set(k,String(v))}})}''');x.set_content(content,wait_until='load');return x
  q=page(html)
  def state():return q.evaluate('CP(state)')
  def run():return q.evaluate('CP(r())')
  def go(x=None,sym='BTC',pg='shadow',tab='虚拟资金'):
   x=x or q;x.evaluate('([z,pg,t])=>{view.sym=z;view.page=pg;view.tab=t;view.printing=false;draw()}',[sym,pg,tab]);x.wait_for_timeout(100)
  def scene(x,id):x.evaluate('id=>enterScenario(id)',id)
  def act(k,id=None,ctx='#main'):return q.locator(f'{ctx} [data-action="{k}"]'+(f'[data-id="{id}"]' if id is not None else ''))
  def form(name):return q.locator('#opForm [name="'+name+'"]')
  def preview():q.locator('#confirmOp').click()
  def confirm():q.locator('#confirmOp').click();q.locator('dialog[open]').wait_for(state='hidden')
  def close():q.locator('#modalClose').click()
  def shot(name):
   if a.screenshots:
    a.screenshots.mkdir(parents=True,exist_ok=True);q.evaluate("$('#toast').className=''");q.wait_for_timeout(250);q.screenshot(path=str(a.screenshots/name))
  def others(before,after):return before['account']==after['account'] and all(before['pairs'][z]==after['pairs'][z] for z in before['pairs'] if z!='BTC') and all(before['pairs']['BTC'][k]==after['pairs']['BTC'][k] for k in before['pairs']['BTC'] if k!='shadow')
  def same_run(before,after,except_keys):return all(before[k]==after[k] for k in before if k not in except_keys)
  def stable_economy(before,after):return same_run(before,after,{'cash','capital','units','profit','flows','records','events'})
  def open_fund(k,n=None):
   act('fund',k).click();q.locator('#opForm').wait_for()
   if n is not None:form('amount').fill(str(n))
  def nav_value():return q.evaluate('nav(p(),r())')
  if a.suite in ['funds','all']:
   go();initial=state();orig=run();n0=nav_value()
   check('五主标签和虚拟资金独立范围',q.locator('#main [role=tab]').count()==5 and 'BTC-SH-001' in q.locator('.run-control').inner_text() and '模拟盘' in q.locator('.shadow-head').inner_text())
   check('三类资金调整、应用、配置和结束无重复入口',act('fund').count()==3 and act('settings').count()==1 and act('apply').count()==1 and act('end').count()==1)
   check('原可用额度与公共资金隔离',all(v in q.locator('.shadow-fund-kinds').inner_text() for v in ['按本次输入','4,500.00 U','43.20 U']))
   check('无资金流明确空态','暂无资金变动记录' in q.locator('.fund-flow-table').inner_text())
   check('原初始本金、两费率及缺失计划','5,000.00 U' in q.locator('.shadow-fixed-money').inner_text() and q.locator('.shadow-fixed-money').inner_text().count('0.08%')==2 and '未记录' in q.locator('.portfolio-config-application').inner_text())
   check('浏览不写入',state()==initial);shot('QSP_UX06C_funds.png');q.locator('.shadow-configuration').scroll_into_view_if_needed();shot('QSP_UX06C_config.png');q.evaluate("$('#main').scrollTop=0")
   q.locator('.shadow-configuration').get_by_text('BTC-SH-001-S1',exact=True).click();check('固定快照详情原用途及身份','BTC-SH-001' in q.locator('dialog').inner_text() and 'Shadow' in q.locator('dialog').inner_text());close();check('固定配置只读',state()==initial)
   open_fund('add',250);check('表单绑定本周期、无公共可授权额度','BTC-SH-001' in q.locator('dialog').inner_text() and 'SHADOW' in q.locator('dialog').inner_text() and '未设固定增资额度' in q.locator('#fundFormBasis').inner_text() and '公共活动周期可授权' not in q.locator('dialog').inner_text())
   preview();check('增资预览原模型前后值、不写入',state()==initial and q.locator('#preview').is_visible() and '5,250.00 U' in q.locator('#preview').inner_text() and '4,750.00 U' in q.locator('#preview').inner_text());shot('QSP_UX06C_add_preview.png')
   form('kind').select_option('remove');check('切换类别更新额度、撤销预览',q.locator('#preview').is_hidden() and '4,500.00 U' in q.locator('#fundFormBasis').inner_text() and state()==initial)
   form('kind').select_option('profit');check('退出盈利类别独立','43.20 U' in q.locator('#fundFormBasis').inner_text() and '不转为可周转本金' in q.locator('#fundFormBasis').inner_text());form('kind').select_option('add');preview();q.locator('#cancelOp').click();check('取消资金预览无写入',state()==initial)
   open_fund('add',250);preview();confirm();after=state();cur=run();check('增资仅独立本金现金增加',cur['capital']==orig['capital']+250 and cur['cash']==orig['cash']+250 and cur['profit']==orig['profit'] and after['rev']==initial['rev']+1 and others(initial,after));check('增资固定依据、订单及NAV保持',stable_economy(orig,cur) and abs(nav_value()-n0)<1e-9 and cur['flows'][0]['kind']=='add' and cur['flows'][0]['amount']==250)
   check('流入青色及准确流向','+250.00 U' in q.locator('.fund-flow-table').inner_text() and q.locator('.fund-flow-number.cyan').count()==1 and '虚拟注入' in q.locator('.fund-flow-table').inner_text())
   before=state();prior=run();open_fund('remove',1000000);preview();check('超过可周转本金拒绝',state()==before and '可减少本金不足' in q.locator('#formError').inner_text() and q.locator('#preview').is_hidden());form('amount').fill('125');preview();check('减资预览准确',state()==before and '5,125.00 U' in q.locator('#preview').inner_text());shot('QSP_UX06C_remove_preview.png');confirm();cur=run();check('减资125、隔离及NAV保持',cur['capital']==prior['capital']-125 and cur['cash']==prior['cash']-125 and cur['profit']==prior['profit'] and stable_economy(prior,cur) and others(before,state()) and abs(nav_value()-n0)<1e-9)
   before=state();prior=run();open_fund('profit',100);preview();check('超额留存盈利拒绝',state()==before and '可退出留存盈利不足' in q.locator('#formError').inner_text());form('amount').fill('12.5');preview();check('退出盈利预览本金保持','5,125.00 U' in q.locator('#preview').inner_text() and '30.70 U' in q.locator('#preview').inner_text() and state()==before);shot('QSP_UX06C_profit_preview.png');confirm();cur=run();check('退出盈利仅减少留存类别及NAV份额',cur['capital']==prior['capital'] and cur['cash']==prior['cash'] and cur['profit']==30.7 and stable_economy(prior,cur) and others(before,state()) and abs(nav_value()-n0)<1e-9)
   check('原三笔资金流新到旧、流出中性',[v['kind'] for v in cur['flows']]==['profit','remove','add'] and q.locator('.fund-flow-number').all_inner_texts()==['−12.50 U','−125.00 U','+250.00 U'] and q.locator('.fund-flow-number.cyan').all_inner_texts()==['+250.00 U']);shot('QSP_UX06C_flow_records.png')
   before=state();open_fund('add',10);preview();form('amount').fill('15');check('修改金额清除旧预览',q.locator('#preview').is_hidden() and state()==before);preview();q.evaluate("r().cash+=1;write()");stale=state();preview();check('同修订依据变化拒绝旧确认',state()==stale and '依据已变化' in q.locator('#formError').inner_text());close()
   q.evaluate("applyAction('accountScene',{value:'block'});draw()");before=state();open_fund('add',5);preview();check('公共来源待核不改变独立虚拟操作',q.locator('#preview').is_visible() and state()==before);confirm();check('公共账户差额及REAL逐字保持',others(before,state()));q.evaluate("applyAction('accountScene',{value:'clear'});draw()")
   q.evaluate("applyAction('marketScene',{value:'block'});draw()");before=state();open_fund('add',10);preview();check('行情缺证不展示可信NAV','当前行情待核，NAV 不展示' in q.locator('#preview').inner_text() and q.locator('.fund-impact-row').last.locator('strong').inner_text()=='—' and state()==before);close()
  if a.suite in ['config','all']:
   q.close();q=page(html);scene(q,'rich-trading');go();before=state();orig=run();used=q.evaluate('capacity(r())');check('丰富交易原预占及可减额度分开',q.evaluate('reserved(r())>0&&available(r())<r().cash'))
   act('settings').click();check('未来配置只有原三字段、费率计划只读',q.locator('#opForm input[name]').evaluate_all('(es)=>es.map(e=>e.name)')==['budget','target','risk'] and '原演示' in q.locator('dialog').inner_text());form('target').fill('0');preview();check('原目标容量校验保持',state()==before and '容量不合法' in q.locator('#formError').inner_text());form('target').fill('1');form('budget').fill('700');form('risk').fill('12.5');preview();check('低于占用明确保护旧责任',used>1 and '低于当前占用' in q.locator('#preview').inner_text() and state()==before);shot('QSP_UX06C_settings_preview.png');confirm();cur=run();check('未来配置仅修改原三字段',cur['budget']==700 and cur['target']==1 and cur['risk']==12.5 and same_run(orig,cur,{'budget','target','risk'}) and others(before,state()));check('超过目标容量提示保留','当前责任超过目标容量' in q.locator('.shadow-configuration').inner_text())
   before=state();open_fund('remove',q.evaluate('available(r())+0.01'));preview();check('原买单占用仍阻止超额减少',state()==before and '可减少本金不足' in q.locator('#formError').inner_text());close()
   check('周期结束入口保留且无演示按钮',act('end').count()==1 and act('reboot').count()==0 and act('risk').count()==0);act('demoTools',ctx='#app').click();check('演示工具保留原重启与风险情景',act('reboot',ctx='dialog').count()==1 and act('risk',ctx='dialog').count()==2 and run()['id'] in q.locator('dialog').inner_text());close()
   q.evaluate("for(let i=0;i<31;i++)state=transition(state,'BTC','shadow','fund',{kind:'add',amount:'1'}).state;write();draw()");before=state();check('资金流水每页30条',q.locator('.fund-flow-table tbody tr').count()==30 and q.locator('.shadow-fund-paging').is_visible());act('shadowFundPage','next').click();check('第二页剩余原记录',q.locator('.fund-flow-table tbody tr').count()==len(run()['flows'])-30 and state()==before);act('shadowFundPage','prev').click();check('分页往返不写入',q.locator('.fund-flow-table tbody tr').count()==30 and state()==before)
   q.evaluate("r().flows.unshift({at:'test',kind:'unverified',amount:12});write();draw()");check('未知资金类别不补造方向','类别待核' in q.locator('.fund-flow-table').inner_text() and '原记录 12.00 U' in q.locator('.fund-flow-table').inner_text())
   q.evaluate("r().snapshot='missing-original';r().buyFee=null;r().sellFee=null;delete r().schedule;write();draw()");check('缺失固定依据不补默认费率计划','missing-original · 待核' in q.locator('.shadow-configuration').inner_text() and q.locator('.shadow-fixed-money strong').all_inner_texts()[1:]==['—','—'] and '未记录' in q.locator('.portfolio-config-application').inner_text())
   for w,h in [(1280,720),(390,700)]:
    q.set_viewport_size({'width':w,'height':h});q.wait_for_timeout(150);go();check(f'{w}×{h}虚拟资金不整页横向溢出',q.evaluate('document.documentElement.scrollWidth===document.documentElement.clientWidth&&$("#main").scrollWidth===$("#main").clientWidth'));open_fund('add',5);preview();check(f'{w}×{h}弹窗无整体横向溢出',q.locator('.modalbody').evaluate('(e)=>e.scrollWidth===e.clientWidth'));close()
   q.set_viewport_size({'width':1440,'height':900});scene(q,'v4-start');go(tab='当前持仓');act('init').click();form('strategy').select_option('BTC-V4-ST-01');form('buyFee').fill('0');form('sellFee').fill('0');preview();confirm();q.locator('#main [role=tab][data-id="虚拟资金"]').click();before=state();check('待启动资金设置禁用、应用结束保留',act('fund').count()==3 and all(act('fund',k).is_disabled() for k in ['add','remove','profit']) and act('settings').is_disabled() and act('apply').is_enabled() and act('end').is_enabled());check('零费率明确0、计划实际固定','0%' in q.locator('.shadow-fixed-money').inner_text() and '15' in q.locator('.portfolio-config-application').inner_text());shot('QSP_UX06C_wait_start.png');check('待启动浏览不写入',state()==before)
   act('start').click();act('runConfirmControl',ctx='dialog').click();q.locator('dialog[open]').wait_for(state='hidden');check('首次启动后原操作可用且公共资金不变',all(act('fund',k).is_enabled() for k in ['add','remove','profit']) and act('settings').is_enabled() and state()['account']==before['account'])
  if a.suite in ['protect','all']:
   q.close();q=page(html);old=page(base)
   for pg,tabs in [('portfolio',['当前持仓','资金变动','运行配置','实时判断']),('trading',['当前订单','历史订单','成交与费用','关键记录']),('backtest',['回测结果','回测任务','数据集管理']),('shadow',['当前持仓','模拟订单','实时判断','历史周期'])]:
    for tab in tabs:
     go(q,'BTC',pg,tab);go(old,'BTC',pg,tab)
     if pg=='shadow' and tab=='实时判断':
      check('Shadow 新打印布局保留默认关闭及原事件（UX06-E）',q.locator('#main [data-action=printToggle]').get_attribute('aria-checked')=='false' and q.locator('#console').count()==0 and q.evaluate('CP(r().events)')==old.evaluate('CP(r().events)'))
     elif pg=='shadow' and tab=='历史周期':
      check('Shadow 新历史布局保留原摘要及查询身份（UX06-E）',q.evaluate('CP(p().simHistory)')==old.evaluate('CP(p().simHistory)') and q.locator('#main [data-action=historyDetail]').evaluate_all('(es)=>es.map(e=>e.dataset.id)')==old.locator('#main [data-action=historyDetail]').evaluate_all('(es)=>es.map(e=>e.dataset.id)'))
     else:check('未调整页面DOM一致（Shadow 明确调整的控制区除外） '+pg+'/'+tab,q.locator('#main').evaluate('(e)=>{const c=e.cloneNode(true);if(c.querySelector(".shadow-workspace"))c.querySelector(".run-control")?.remove();return c.innerHTML}')==old.locator('#main').evaluate('(e)=>{const c=e.cloneNode(true);if(c.querySelector(".shadow-workspace"))c.querySelector(".run-control")?.remove();return c.innerHTML}'))
   old.close()
  check('无脚本异常',not report['pageerrors']);check('无外部网络请求',not report['external_requests']);b.close()
 report['status']='PASS'
finally:
 report['count']=len(report['checks']);a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n');print(json.dumps(report,ensure_ascii=False,indent=2))
