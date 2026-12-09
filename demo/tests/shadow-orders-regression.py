"""UX06-B: actual Chromium content load, isolated storage, existing synthetic facts only."""
from pathlib import Path
from m02_surface import m02_dom
import argparse, hashlib, json, os, shutil
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1];parser=argparse.ArgumentParser();parser.add_argument('--baseline',type=Path,required=True);parser.add_argument('--report',type=Path,required=True);parser.add_argument('--screenshots',type=Path);a=parser.parse_args()
html=(D/'index.html').read_text();base=a.baseline.read_text();report={'status':'FAIL','sha256':hashlib.sha256((D/'index.html').read_bytes()).hexdigest(),'baseline_sha256':hashlib.sha256(a.baseline.read_bytes()).hexdigest(),'mode':'Chromium set_content with isolated storage stub','checks':[],'pageerrors':[],'external_requests':[],'limitations':['非真实 HTTP/file:// 独立窗口、跨窗口及持久化验收','原丰富交易夹具含部分成交和买单USDT费用；只展示原记录，非正式撮合或经济验证']}
def check(name,ok):
 if not ok:raise AssertionError(name)
 report['checks'].append(name);print('PASS',name,flush=True)
opts={'headless':True,'args':['--disable-dev-shm-usage','--no-sandbox']};exe=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
if exe:opts['executable_path']=exe
try:
 with sync_playwright() as pw:
  b=pw.chromium.launch(**opts)
  def page(content):
   q=b.new_page(viewport={'width':1440,'height':900});q.goto("about:blank?scenario=default",wait_until="load");q.set_default_timeout(6000);q.on('pageerror',lambda e:report['pageerrors'].append(str(e)));q.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
   q.evaluate('''()=>{const data=new Map();Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>data.get(k)??null,setItem:(k,v)=>data.set(k,String(v))}})}''');q.set_content(content,wait_until='load');return q
  q=page(html);old=page(base)
  def state():return q.evaluate('JSON.stringify(state)')
  def run():return q.evaluate('CP(r())')
  def go(x=q,sym='BTC',pg='shadow',tab='当前持仓'):
   x.evaluate('([z,pg,t])=>{view.sym=z;view.page=pg;view.tab=t;view.printing=false;draw()}',[sym,pg,tab]);x.wait_for_timeout(220)
  def scene(x,id):x.evaluate('id=>enterScenario(id)',id)
  def tab(t):q.locator(f'#main [role=tab][data-id="{t}"]').click()
  def mode(m):q.locator(f'#main [data-action=shadowOrderView][data-id="{m}"]').click()
  def act(k,id=None,ctx='#main'):return q.locator(f'{ctx} [data-action="{k}"]'+(f'[data-id="{id}"]' if id is not None else ''))
  def ids(sel):return q.locator(sel).evaluate_all('(es)=>es.map(e=>e.dataset.id)')
  def row(k,id):return act(k,id).locator('xpath=ancestor::tr')
  def close():q.locator('#modalClose').click()
  def shot(n):
   if a.screenshots:
    a.screenshots.mkdir(parents=True,exist_ok=True);q.evaluate("$('#toast').className=''");q.wait_for_timeout(300);q.screenshot(path=str(a.screenshots/n))
  def unchanged_others(before,after):
   a0=json.loads(before);a1=json.loads(after);return a0['account']==a1['account'] and all(a0['pairs'][z]==a1['pairs'][z] for z in a0['pairs'] if z!='BTC') and a0['pairs']['BTC']['real']==a1['pairs']['BTC']['real'] and a0['pairs']['BTC']['tasks']==a1['pairs']['BTC']['tasks'] and a0['pairs']['BTC']['datasets']==a1['pairs']['BTC']['datasets']
  go();before=state();data=run();check('默认持仓原身份和顺序',ids('#main [data-action=positionDetail]')==[x['id'] for x in data['positions'] if x['qty']>0]);check('剩余数量/账面可卖/原占用/双成本逐项展示',all(x in q.locator('.portfolio-share-table').inner_text() for x in ['0.0074','0.0054','0.002','完整','现金','500.00','估值差','固定策略依据']))
  act('runSnapshot').first.click();check('原 Shadow 快照准确进入详情','BTC-SH-001-S1' in q.locator('dialog').inner_text() and 'BTC-SH-001' in q.locator('dialog').inner_text());close()
  act('positionDetail','BTC-SH-LB-1').click();check('共享持仓详情原范围和卖单占用','BTC-SH-001' in q.locator('dialog').inner_text() and '0.002 BTC' in q.locator('dialog').inner_text());check('原关联订单可以直接查询',act('shareOrderDetail',ctx='dialog').count()>0);act('shareOrderDetail',ctx='dialog').first.click();check('共享关联订单详情仅 Shadow','BTC-SH-001' in q.locator('dialog').inner_text() and 'Shadow · 模拟' in q.locator('dialog').inner_text());close();check('详情只读',state()==before)
  shot('QSP_UX06B_default_holdings.png');act('tab','模拟订单').last.click();check('五个主标签保留，当前/历史两个局部视图',q.locator('#main [role=tab]').count()==5 and act('shadowOrderView').count()==2 and act('shadowOrderView','当前订单').get_attribute('aria-pressed')=='true');check('原当前订单及占用保持',ids('#main [data-action=orderDetail]')==[o['id'] for o in data['orders'] if o['status'] in ['未成交','部分成交','结果未知']] and '原占用' in q.locator('#main').inner_text())
  mode('历史订单');check('原历史只显示非活动原单，无取消入口',set(ids('#tradeHistoryResults [data-action=orderDetail]'))=={o['id'] for o in data['orders'] if o['status'] not in ['未成交','部分成交','结果未知']} and act('cancel').count()==0);old_hist=ids('#tradeHistoryResults [data-action=orderDetail]');mode('当前订单');old_current=ids('#main [data-action=orderDetail]');check('旧成交仍有准确原订单入口',set(old_hist+old_current)=={o['id'] for o in data['orders']});old_fill=next((o for o in data['orders'] if o['filled']>0),None)
  if old_fill:
   mode('历史订单' if old_fill['id'] in old_hist else '当前订单');act('orderDetail',old_fill['id']).click();check('旧记录不补造逐笔成交','未提供逐笔成交' in q.locator('dialog').inner_text());close()
  check('所有查询不写模型',state()==before)
  scene(q,'rich-trading');scene(old,'rich-trading');go();go(old);before=state();data=run();check('丰富交易10份 Shadow 持仓准确保留',len(ids('#main [data-action=positionDetail]'))==10 and ids('#main [data-action=positionDetail]')==[x['id'] for x in data['positions'] if x['qty']>0]);unknown=next(o for o in data['orders'] if o['status']=='结果未知' and o['side']=='卖出');partial=next(o for o in data['orders'] if o['status']=='部分成交' and o['side']=='卖出');x=row('positionDetail',unknown['position']);check('未知卖单仍显示账面数量及待核占用', '账面可卖' in x.inner_text() and '占用 · 待核' in x.inner_text());check('锁定和人工卖出原入口均保留',act('lock').count()==10 and act('sell').count()==10);shot('QSP_UX06B_rich_holdings.png')
  q.get_by_role('button',name='查看未完委托',exact=True).click();check('持仓捷径明确进入当前模拟订单',act('shadowOrderView','当前订单').get_attribute('aria-pressed')=='true');check('8 笔当前订单、2 笔待核',act('orderDetail').count()==8 and act('orderCheck').count()==2 and act('cancel').count()==6 and '2 笔结果待核' in q.locator('.shadow-order-toolbar').inner_text());check('未知订单已记录成交、账面余量、占用分开',all(v in row('orderDetail',unknown['id']).inner_text() for v in ['已记录成交','账面余量 · 待核','原占用保持','核查','50%']));check('部分成交显示原百分比与取消入口','50%' in row('orderDetail',partial['id']).inner_text() and act('cancel',partial['id']).count()==1);shot('QSP_UX06B_current_orders.png')
  act('orderDetail',unknown['id']).click();check('未知订单详情逐笔事实及原范围',unknown['id']+'-F1' in q.locator('dialog').inner_text() and 'BTC-RICH-SH' in q.locator('dialog').inner_text() and '占用保持，不释放' in q.locator('dialog').inner_text());shot('QSP_UX06B_order_detail.png');close()
  mode('历史订单');hist=[o for o in data['orders'] if o['status'] not in ['未成交','部分成交','结果未知']];check('50历史订单每页30',len(hist)==50 and act('orderDetail').count()==30 and q.locator('#tradeHistoryNext').is_enabled());first=ids('#tradeHistoryResults [data-action=orderDetail]');q.locator('#tradeHistoryNext').click();second=ids('#tradeHistoryResults [data-action=orderDetail]');check('分页无遗漏重复且只本周期',len(second)==20 and len(set(first+second))==50 and set(first+second)=={o['id'] for o in hist});q.locator('#tradeHistoryPrev').click();q.locator('#tradeHistorySide').select_option('卖出');check('方向筛选准确',set(ids('#tradeHistoryResults [data-action=orderDetail]'))=={o['id'] for o in hist if o['side']=='卖出'});q.locator('#tradeHistoryStatus').select_option('已成交');check('方向及状态组合筛选准确',set(ids('#tradeHistoryResults [data-action=orderDetail]'))=={o['id'] for o in hist if o['side']=='卖出' and o['status']=='已成交'});act('tradeHistoryClear').click();q.locator('#tradeHistorySearch').fill(hist[0]['id']);check('原订单身份搜索准确',ids('#tradeHistoryResults [data-action=orderDetail]')==[hist[0]['id']]);q.locator('#tradeHistorySearch').fill('not-found');check('无匹配空态','没有符合筛选条件' in q.locator('#tradeHistoryResults').inner_text());act('tradeHistoryClear').click();shot('QSP_UX06B_history_orders.png');check('筛选分页只读',state()==before)
  filled=[o for o in data['orders'] if o['filled']>0];mode('当前订单');current_ids=ids('#main [data-action=orderDetail]');mode('历史订单');check('53原成交订单由当前和历史覆盖',len(filled)==53 and len(set(first+second+current_ids))==len(data['orders']) and {o['id'] for o in filled}.issubset(set(first+second+current_ids)));o=next(o for o in hist if o['filled']>0);q.locator('#tradeHistorySearch').fill(o['id']);act('orderDetail',o['id']).click();check('原费用及逐笔原成交价仍在详情',o['fee'] in q.locator('dialog').inner_text() and '成交价 · USDT' in q.locator('dialog').inner_text() and all(f['id'] in q.locator('dialog').inner_text() for f in o['demoFills']));close();act('tradeHistoryClear').click()
  # Independent filters in the same symbol, different purpose; and different symbols.
  mode('历史订单');q.locator('#tradeHistorySearch').fill(hist[0]['id']);go(q,'BTC','trading','历史订单');check('REAL 查询状态与 Shadow 分开',q.locator('#tradeHistorySearch').input_value()=='' and set(ids('#tradeHistoryResults [data-action=orderDetail]')).issubset({o['id'] for o in q.evaluate('p().real.orders')}));q.locator('#tradeHistorySearch').fill('REAL-not-found');go(q,'BTC','shadow','模拟订单');check('同周期 Shadow 筛选仍独立',q.locator('#tradeHistorySearch').input_value()==hist[0]['id']);go(q,'ETH','shadow','模拟订单');check('其他币种无活动模拟时不泄露 BTC 订单',act('shadowOrderView').count()==0 and act('orderDetail').count()==0 and '尚未初始化模拟周期' in q.locator('#main').inner_text());go(q);q.get_by_role('button',name='查看未完委托',exact=True).click();check('持仓跳转不会停在历史或成交子页',act('shadowOrderView','当前订单').get_attribute('aria-pressed')=='true');check('切换查询与币种未写业务状态',state()==before)
  # Existing direct previews and action contracts, not a new simulation mechanism.
  act('cancel',partial['id']).click();check('单张取消直接预览，未确认不写入',state()==before and q.locator('#confirmOrderAction').is_enabled() and '确认后的预期影响' in q.locator('dialog').inner_text());shot('QSP_UX06B_cancel_preview.png');q.locator('#cancelOrderAction').click();check('退出预览无写入',state()==before)
  act('orderCheck',unknown['id']).click();check('未知核查直接预览保留占用',state()==before and '原占用' in q.locator('dialog').inner_text());shot('QSP_UX06B_unknown_preview.png');q.locator('#confirmOrderAction').click();after=state();new=next(o for o in run()['orders'] if o['id']==unknown['id']);check('核查仅变原单状态而保留原费用/占用/Fill',new['status']=='部分成交' and all(new[k]==unknown[k] for k in ['reserve','fee','filled','demoFills']) and unchanged_others(before,after));check('核查后才出现单张取消入口',act('cancel',unknown['id']).count()==1)
  before=state();act('cancel',partial['id']).click();q.locator('#confirmOrderAction').click();after=state();new=next(o for o in run()['orders'] if o['id']==partial['id']);check('取消只清原余量并保留成交费及独立经济',new['status']=='部分成交 · 余量取消' and new['reserve']==0 and all(new[k]==partial[k] for k in ['fee','filled','demoFills']) and json.loads(before)['pairs']['BTC']['shadow']['positions']==run()['positions'] and unchanged_others(before,after));check('取消原单从当前进入历史',act('orderDetail',partial['id']).count()==0);mode('历史订单');q.locator('#tradeHistorySearch').fill(partial['id']);check('取消后原订单仍可读',act('orderDetail',partial['id']).count()==1 and '部分成交 · 余量取消' in q.locator('#tradeHistoryResults').inner_text())
  tab('当前持仓');before=state();x=next(x for x in run()['positions'] if x['qty']>0 and not x['locked']);act('lock',x['id']).click();q.locator('#confirmOp').click();q.locator('#confirmOp').click();after=state();check('原锁定操作只变所选份额管理状态',next(y for y in run()['positions'] if y['id']==x['id'])['locked'] and unchanged_others(before,after) and json.loads(before)['pairs']['BTC']['shadow']['orders']==run()['orders']);
  # Read-only missing price, missing ref and unknown reserve display: isolated test mutation.
  q.evaluate("applyAction('marketScene',{value:'block'});draw()");check('行情缺证不伪造估值',all(v=='—' for v in q.locator('.portfolio-share-table tbody tr td:nth-child(4)').all_inner_texts()));q.evaluate("applyAction('marketScene',{value:'clear'});draw()");
  q.evaluate("r().positions[0].sellSnap='missing-original';write();draw()");check('固定依据缺失明确待核且不生成替代快照','missing-original · 待核' in q.locator('.portfolio-share-table').inner_text());
  for w,h in [(1280,720),(390,700)]:
   q.set_viewport_size({'width':w,'height':h});q.wait_for_timeout(250);tab('当前持仓');check(f'{w}×{h}持仓整页不横向溢出',q.evaluate('document.documentElement.scrollWidth===document.documentElement.clientWidth&&$("#main").scrollWidth===$("#main").clientWidth'));tab('模拟订单')
   for m in ['当前订单','历史订单']:
    mode(m);check(f'{w}×{h} {m}仅表格局部滚动',q.evaluate('document.documentElement.scrollWidth===document.documentElement.clientWidth&&$("#main").scrollWidth===$("#main").clientWidth'))
   if w==390:shot('QSP_UX06B_narrow_orders.png')
  # Fresh equivalent baseline and candidate, all REAL tabs unchanged even in rich fixture.
  q.close();old.close();q=page(html);old=page(base);scene(q,'rich-trading');scene(old,'rich-trading')
  for pg,ts in [('portfolio',['当前持仓','资金变动','运行配置']),('trading',['当前订单','历史订单','关键记录'])]:
   for t in ts:
    go(q,'BTC',pg,t);go(old,'BTC',pg,t);check('原 REAL 页面 DOM 保持 '+pg+'/'+t,m02_dom(q)==m02_dom(old))
  check('无脚本异常',not report['pageerrors']);check('无外部网络请求',not report['external_requests']);b.close()
 report['status']='PASS'
finally:
 report['count']=len(report['checks']);a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n');print(json.dumps(report,ensure_ascii=False,indent=2))
