"""UX06-A real Chromium content-load checks with isolated test storage.
Original HTML must be supplied for the unaffected DOM and Shadow table checks.
No native window, network, or formal-engine claims.
"""
from pathlib import Path
from m02_surface import m02_dom
import argparse, hashlib, json, os, shutil
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]
p=argparse.ArgumentParser();p.add_argument('--baseline',type=Path,required=True);p.add_argument('--report',type=Path);p.add_argument('--screenshots',type=Path);p.add_argument('--dom-baseline',type=Path,help='Later accepted display baseline for unaffected-module DOM only; original layout and identity comparisons still use --baseline');a=p.parse_args()
html=(D/'index.html').read_text(encoding='utf-8');base=a.baseline.read_text(encoding='utf-8')
report={'mode':'Chromium set_content, isolated storage stub','status':'FAIL','checks':[],'pageerrors':[],'external_requests':[],'sha256':hashlib.sha256((D/'index.html').read_bytes()).hexdigest(),'baseline_sha256':hashlib.sha256(a.baseline.read_bytes()).hexdigest(),'limitations':['非独立 HTTP/file:// 窗口测试；跨窗口、刷新持久化与正式工程均待验。','只核已存在的模拟状态及操作，测试存储、异常状态为隔离夹具。']}
def check(label,ok):
    if not ok: raise AssertionError(label)
    report['checks'].append(label);print('PASS',label,flush=True)
opts={'headless':True,'args':['--disable-dev-shm-usage','--no-sandbox']};exe=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
if exe:opts['executable_path']=exe
try:
 with sync_playwright() as pw:
    b=pw.chromium.launch(**opts)
    def page(content):
      q=b.new_page(viewport={'width':1440,'height':900});q.goto("about:blank?scenario=default",wait_until="load");q.set_default_timeout(5000)
      q.on('pageerror',lambda e:report['pageerrors'].append(str(e)));q.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
      q.evaluate('''()=>{const data=new Map();Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>data.get(k)??null,setItem:(k,v)=>data.set(k,String(v))}})}''')
      q.set_content(content,wait_until='load');return q
    q=page(html);old=page(base)
    def state():return q.evaluate('JSON.stringify(state)')
    def go(x,sym='BTC',pg='shadow',t='当前持仓'):
      x.evaluate('([z,pg,t])=>{view.sym=z;view.page=pg;view.tab=t;view.printing=false;draw()}',[sym,pg,t])
    def scene(x,id):x.evaluate('id=>enterScenario(id)',id)
    def tab(t):q.locator(f'#main [role="tab"][data-id="{t}"]').click()
    def act(k):return q.locator(f'#main [data-action="{k}"]')
    def close():q.locator('#modalClose').click()
    def shot(n):
      if a.screenshots:
        a.screenshots.mkdir(exist_ok=True,parents=True);q.evaluate("$('#toast').className=''");q.wait_for_timeout(240);q.screenshot(path=str(a.screenshots/n))
    def markup(x,sel):return x.locator(sel).evaluate('(e)=>{const c=e.cloneNode(true);const t=c.querySelector("#clock");if(t)t.textContent="北京时间";return c.innerHTML}')
    go(q);go(old);q.wait_for_timeout(250);before=state()
    check('五个 Shadow 功能标签页及默认持仓（打印已迁至行情）',q.locator('#main [role=tab]').all_text_contents()==['当前持仓','模拟订单','虚拟资金','运行配置','历史周期'] and q.locator('[aria-selected=true]').inner_text()=='当前持仓')
    check('固定交易对与明确虚拟用途',q.locator('.shadow-head .strategy-symbol').inner_text()=='BTC/USDT' and '模拟盘' in q.locator('.shadow-head').inner_text() and 'BTC-SH-001' in q.locator('.run-control').inner_text())
    check('原控制动作和方向开关保持（UX06-D 控制区布局明确调整）',q.locator('.run-control [data-action]').evaluate_all('(es)=>es.map(e=>[e.dataset.action,e.dataset.id,e.getAttribute("aria-pressed")])')==old.locator('.run-control [data-action]').evaluate_all('(es)=>es.map(e=>[e.dataset.action,e.dataset.id,e.getAttribute("aria-pressed")])'))
    check('权益摘要保持原四项金额',q.locator('.shadow-overview .metric-value').all_inner_texts()==old.locator('#main .metrics .metric-value').all_inner_texts())
    check('本金现金与买单预占独立',q.locator('.portfolio-cashline b').all_inner_texts()==q.evaluate('[amount(r().cash),amount(reserved(r()))]'))
    check('原策略与 NAV 回撤预算容量不变',all(x in q.locator('.portfolio-context').inner_text() for x in ['BTC-SH-001-S1','1.0099','3.35%','1 / 6','500.00 U']))
    check('持仓表保留原份额顺序、锁定与卖出入口',act('positionDetail').evaluate_all('(es)=>es.map(e=>e.dataset.id)')==old.locator('#main [data-action=positionDetail]').evaluate_all('(es)=>es.map(e=>e.dataset.id)') and act('lock').count()==old.locator('#main [data-action=lock]').count() and act('sell').count()==old.locator('#main [data-action=sell]').count())
    check('摘要原持仓数量和未完委托计数',q.locator('.portfolio-holdings-count strong').inner_text()=='1' and '1 笔未完' in q.locator('.shadow-order-jump').inner_text())
    check('首个持仓行提前且仍完整可见',q.locator('#main tbody tr').first.bounding_box()['y']<old.locator('#main tbody tr').first.bounding_box()['y'] and q.locator('#main tbody tr').first.bounding_box()['y']+q.locator('#main tbody tr').first.bounding_box()['height']<=q.locator('#main').bounding_box()['y']+q.locator('#main').bounding_box()['height'])
    shot('QSP_UX06A_workspace.png');act('positionDetail').first.click();check('原 Shadow 持仓详情准确', 'BTC-SH-LB-1' in q.locator('dialog').inner_text() and 'BTC-SH-001' in q.locator('dialog').inner_text());close()
    q.get_by_role('button',name='查看未完委托',exact=True).click();go(old,t='模拟订单');check('一键直达当前模拟订单且保留原订单及操作',q.locator('[aria-selected=true]').inner_text()=='模拟订单' and act('orderDetail').evaluate_all('(es)=>es.map(e=>e.dataset.id)')==old.locator('#main [data-action=orderDetail]').evaluate_all('(es)=>es.map(e=>e.dataset.id)') and act('cancel').count()==old.locator('#main [data-action=cancel]').count() and act('orderCheck').count()==old.locator('#main [data-action=orderCheck]').count())
    act('orderDetail').first.click();check('原订单详情只显示 Shadow 订单','BTC-SH-O-6' in q.locator('dialog').inner_text());close()
    tab('虚拟资金');go(old,t='虚拟资金');check('虚拟资金不重复现金指标',q.locator('#main .metric-label').count()==4 and q.locator('.portfolio-cashline').count()==1)
    check('原资金及配置入口完整且不重复（UX06-C 去除重复资金入口）',act('apply').count()==1 and act('settings').count()==1 and act('fund').count()==1 and act('end').count()==0)
    check('原资金记录保持','暂无资金变动记录' in q.locator('.fund-flow-table').inner_text());tab('运行配置');check('固定配置依据保持且独立归类',act('end').count()==1 and act('fund').count()==0 and all(v in q.locator('.shadow-configuration').inner_text() for v in ['BTC-SH-001-S1','500.00 U','5,000.00 U','0.08%','15%','未记录']) and state()==before)
    go(q,pg='market',t='');q.locator('[data-print-tab=shadow]').click();check('迁入行情的 Shadow 打印仍默认关闭',act('printToggle').get_attribute('aria-checked')=='false' and q.locator('[data-print-log=shadow]').count()==0);act('printToggle').click();check('原打印可展开且打开不写模型',q.locator('[data-print-log=shadow]').is_visible() and state()==before);go(q,t='当前持仓')
    tab('历史周期');go(old,t='历史周期');check('历史仍可直接进入全部五页',q.locator('#main [role=tab]').count()==5 and q.locator('[aria-selected=true]').inner_text()=='历史周期')
    check('历史不显示当前周期控制或资金入口',act('control').count()==act('direction').count()==act('fund').count()==0 and q.locator('.shadow-overview').count()==0)
    check('历史冻结表原身份、结束时点、权益、净收益及NAV保持（UX06-E 新结构）',q.locator('#main tbody tr').first.locator('td').all_inner_texts()[:5]==['BTC-SH-OLD','2026-11-20 12:00','5,100.00 U','+100.00 U','2.00%'] and act('historyDetail').evaluate_all('(es)=>es.map(e=>e.dataset.id)')==old.locator('#main [data-action=historyDetail]').evaluate_all('(es)=>es.map(e=>e.dataset.id)') and '冻结终态' in q.locator('#main').inner_text());shot('QSP_UX06A_history.png')
    act('historyDetail').first.click();check('原冻结摘要准确且只读','BTC-SH-OLD' in q.locator('dialog').inner_text() and state()==before);close();tab('当前持仓');check('五页浏览与详情不写任何模型',state()==before)
    # Unknown price and order states: original test-local transitions, not invented economics.
    q.evaluate("applyAction('marketScene',{value:'block'});draw()");check('行情缺证隐藏权益与 NAV、保留已知现金及收益',q.locator('.shadow-overview .metric-value').first.inner_text().startswith('—') and '—' in q.locator('.portfolio-context-item').nth(1).inner_text() and '4,500.00' in q.locator('.portfolio-cashline').inner_text() and '+43.20' in q.locator('.shadow-overview').inner_text());q.evaluate("applyAction('marketScene',{value:'clear'});draw()")
    # Actual rich-trading fixture, preserve original cross-purpose evidence.
    scene(q,'rich-trading');scene(old,'rich-trading');go(q);go(old);before=state();check('丰富交易原10份 Shadow 持仓身份及顺序保留',act('positionDetail').count()==10 and act('positionDetail').evaluate_all('(es)=>es.map(e=>e.dataset.id)')==old.locator('#main [data-action=positionDetail]').evaluate_all('(es)=>es.map(e=>e.dataset.id)') and act('lock').count()==10 and act('sell').count()==10)
    check('原预占、未知责任与账面值分别展示','8 笔未完' in q.locator('.shadow-order-jump').inner_text() and '2 待核' in q.locator('.shadow-order-jump').inner_text() and q.locator('.portfolio-cashline b').all_inner_texts()==q.evaluate('[amount(r().cash),amount(reserved(r()))]'));shot('QSP_UX06A_rich_workspace.png')
    for w,h in [(1280,720),(390,680)]:
      q.set_viewport_size({'width':w,'height':h});q.wait_for_timeout(250)
      for t in ['当前持仓','模拟订单','虚拟资金','运行配置','历史周期']:
        # Tab may initially be clipped in a narrow scrolling strip; locator click scrolls into view.
        tab(t);q.wait_for_timeout(200)
        check(f'{w}×{h} {t} 无整页横向溢出',q.evaluate('document.documentElement.scrollWidth===document.documentElement.clientWidth&&$("#main").scrollWidth===$("#main").clientWidth'))
      if w==390:tab('当前持仓');shot('QSP_UX06A_narrow.png');check('窄屏持仓表局部滚动',q.locator('#main .table-wrap').evaluate('(e)=>e.scrollWidth>e.clientWidth'))
    check('窄屏和丰富情景浏览不写模型',state()==before)
    q.set_viewport_size({'width':1440,'height':900});q.wait_for_timeout(250)
    scene(q,'v4-start');go(q);before=state();check('无活动周期只提供当前与历史入口',q.locator('#main [role=tab]').all_text_contents()==['当前持仓','历史周期'] and act('init').count()==1 and act('start').count()==0 and q.locator('.run-control').count()==0);shot('QSP_UX06A_empty.png')
    tab('历史周期');check('无活动且无历史可明确查看空态','暂无已结束模拟周期' in q.locator('#main').inner_text());tab('当前持仓');check('无活动历史与当前切换不初始化',state()==before)
    act('init').click();q.locator('#opForm [name=strategy]').select_option('BTC-V4-ST-01');q.locator('#opForm [name=buyFee]').fill('0');q.locator('#opForm [name=sellFee]').fill('0');q.locator('#confirmOp').click();check('原初始化仍两阶段预览且未写入',state()==before);q.locator('#confirmOp').click();q.locator('dialog[open]').wait_for(state='hidden')
    check('初始化后单一待启动周期及独立虚拟本金',q.evaluate('r().phase==="待启动"&&r().cash===5000&&r().started===null&&p().real===null&&state.account.cash===15000') and act('init').count()==0 and act('start').count()==1 and q.locator('#main [role=tab]').count()==5);shot('QSP_UX06A_initialized.png')
    before=state();act('start').click();check('原首次启动仍需独立确认',state()==before and q.locator('[data-action=runConfirmControl]').count()==1);q.locator('[data-action=runConfirmControl]').click();q.locator('dialog[open]').wait_for(state='hidden');check('首次启动原资格与锚点不变',q.evaluate('r().phase==="运行中"&&r().orders.length===0&&p().real===null&&state.account.cash===15000'))
    anchor=q.evaluate('r().schedule.anchorAt');q.locator('#main [data-action=control][data-id=pause]').click();q.locator('[data-action=runConfirmControl]').click();check('暂停保持原计划',q.evaluate('r().phase')=='已暂停' and q.evaluate('r().schedule.anchorAt')==anchor)
    q.locator('#main [data-action=direction][data-id=buy]').click();check('方向独立且暂停保持',q.evaluate('r().phase==="已暂停"&&!r().buy&&r().sell'))
    q.locator('#main [data-action=control][data-id=resume]').click();q.locator('[data-action=runConfirmControl]').click();check('原恢复保留方向、锚点及 REAL 隔离',q.evaluate('r().phase==="运行中"&&!r().buy&&r().sell&&p().real===null&&state.account.cash===15000') and q.evaluate('r().schedule.anchorAt')==anchor)
    # All unaffected modules in a fresh equivalent viewport and original fixture.
    q.close();old.close();q=page(html);dom_base=a.dom_baseline.read_text(encoding='utf-8') if a.dom_baseline else base;old=page(dom_base)
    report['dom_baseline_sha256']=hashlib.sha256(dom_base.encode('utf-8')).hexdigest()
    for sym,pg,ts in [('','home',['']),('','settings',['']),('BTC','market',['']),('BTC','strategy',['策略管理','应用快照']),('BTC','portfolio',['当前持仓','资金变动','运行配置']),('BTC','trading',['当前订单','历史订单','关键记录']),('BTC','backtest',['回测结果','回测任务','数据集管理'])]:
      for t in ts:
        go(q,sym,pg,t);go(old,sym,pg,t);q.wait_for_timeout(200);old.wait_for_timeout(200);check('未调整页面 DOM 一致 '+pg+'/'+t,m02_dom(q,clock=True)==m02_dom(old,clock=True))
    check('无脚本异常',not report['pageerrors']);check('无外部网络请求',not report['external_requests']);b.close()
 report['status']='PASS'
finally:
 report['count']=len(report['checks']);print(json.dumps(report,ensure_ascii=False,indent=2));
 if a.report:a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
