"""UX07-A: actual content-loaded Chromium navigation and visual boundary checks.
Uses isolated localStorage stubs, not native window, HTTP or formal-engine validation.
"""
from pathlib import Path
import argparse, hashlib, json, os, shutil, sys
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]
p=argparse.ArgumentParser();p.add_argument('--report',type=Path);p.add_argument('--screenshots',type=Path);p.add_argument('--baseline',type=Path);a=p.parse_args()
html=(D/'index.html').read_text(encoding='utf-8')
report={'mode':'Chromium set_content; isolated storage stub; actual keyboard/pointer interaction','status':'FAIL','checks':[],'pageerrors':[],'external_requests':[],'sha256':hashlib.sha256((D/'index.html').read_bytes()).hexdigest(),'surface_checks':[],'limitations':['不代表 HTTP/file:// 独立窗口、真实刷新持久化、跨窗口通信或正式业务验收。','以内容加载与独立存储桩测试演示；由脚本准备固定交易对及情景，使用真实键盘和按钮操作导航。']}
def check(name,value):
    if not value: raise AssertionError(name)
    report['checks'].append(name);print('PASS',name,flush=True)
opts={'headless':True,'args':['--no-sandbox','--disable-dev-shm-usage']};exe=os.environ.get('QSP_CHROMIUM') or shutil.which('chromium')
if exe:opts['executable_path']=exe
try:
 with sync_playwright() as pw:
    b=pw.chromium.launch(**opts)
    def make(content):
      q=b.new_page(viewport={'width':1440,'height':900});q.goto("about:blank?scenario=default",wait_until="load");q.set_default_timeout(5000)
      q.on('pageerror',lambda e:report['pageerrors'].append(str(e)));q.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
      q.evaluate('''()=>{const m=new Map();Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>m.get(k)??null,setItem:(k,v)=>m.set(k,String(v))}})}''');q.set_content(content,wait_until='load');return q
    q=make(html)
    def shot(name):
      if a.screenshots:
        a.screenshots.mkdir(exist_ok=True,parents=True);q.wait_for_timeout(210);q.screenshot(path=str(a.screenshots/name))
    def state():return q.evaluate('JSON.stringify(state)')
    def press(sel):
      x=q.locator(sel).first;x.focus();q.keyboard.press('Enter')
    def focus(sel):return q.evaluate('s=>document.activeElement.matches(s)',sel)
    def nav(pg):press(f'.nav-item[data-id="{pg}"]')
    def tab(t):press(f'#main .tabs[role=tablist] [role=tab][data-id="{t}"]')
    def surface():
      return q.evaluate('''()=>{let m=$('#main'),foot=$('.statusbar'),rail=$('.rail'),t=$('#main .tabs[role=tablist] [role=tab][aria-selected=true]'),a=t?.getBoundingClientRect(),z=t?.closest('.tabs').getBoundingClientRect();return {page:view.page,tab:view.tab,focus:document.activeElement.tagName+':'+(document.activeElement.dataset.action||'')+':'+(document.activeElement.dataset.id||''),body:[document.documentElement.clientWidth,document.documentElement.scrollWidth],main:[m.clientWidth,m.scrollWidth],footer:[foot.clientWidth,foot.scrollWidth],rail:rail?[rail.clientHeight,rail.scrollHeight]:null,selectedVisible:!t||(a.left>=z.left-1&&a.right<=z.right+1),selectedTab:t?.dataset.id||null,unlabelled:[...root.querySelectorAll('button')].filter(e=>!e.disabled&&!e.textContent.trim()&&!e.getAttribute('aria-label')&&!e.title).map(e=>e.dataset.action),clipped:[...root.querySelectorAll('.statusbar button,.rail button,.topbar button')].filter(e=>{let a=e.getBoundingClientRect();return a.width&&a.height&&(a.right>innerWidth+1||a.left< -1||a.bottom>innerHeight+1||a.top< -1)}).map(e=>e.dataset.action)}}''')
    def safe(s):return all(x[1]<=x[0]+2 for x in [s['body'],s['main'],s['footer']]) and not s['unlabelled'] and not s['clipped']
    initial=state();shot('QSP_UX07A_home.png')
    check('公共首页无币种模块导航且不改状态',q.locator('.rail').count()==0 and q.locator('.home-dashboard').count()==1 and state()==initial)
    press('.home-top-settings');check('首页键盘进入设置保留顶栏入口焦点',q.evaluate("view.page==='settings'") and focus('.home-top-settings') and q.locator('.home-top-settings').get_attribute('aria-label')=='返回首页' and state()==initial)
    press('.home-top-settings');check('设置键盘返回首页保留焦点',q.evaluate("view.page==='home'") and focus('.home-top-settings') and state()==initial)
    press('.home-brand-button');check('品牌首页入口重绘保持焦点',focus('.home-brand-button') and state()==initial)
    # Record an actual popup request in a stub, without claiming native window behavior.
    q.evaluate("window.__requestedWindow=null;window.open=(url,name)=>{window.__requestedWindow={url,name};return {focus(){}}}")
    q.locator('[data-action=openPair][data-id=BTC]').first.click();check('公共首页 BTC 入口传递准确窗口参数',q.evaluate("new URL(__requestedWindow.url).searchParams.get('symbol')==='BTC'&&__requestedWindow.name===scenarioWindowName('BTC',scenarioId)") and state()==initial)
    q.evaluate("view.sym='BTC';view.page='market';view.tab='';draw()")
    modules={'market':[],'strategy':['策略管理','应用快照'],'trading':['当前订单','历史订单','成交与费用','关键记录'],'portfolio':['当前持仓','资金变动','运行配置','实时判断'],'backtest':['回测结果','回测任务','数据集管理'],'shadow':['当前持仓','模拟订单','虚拟资金','实时判断','历史周期']}
    for w,h in [(1440,900),(1280,720),(390,844)]:
      q.set_viewport_size({'width':w,'height':h})
      for pg,ts in modules.items():
        nav(pg);s=surface();report['surface_checks'].append({'size':[w,h],'operation':'module',**s})
        check(f'{w}×{h} 模块 {pg}：准确激活、焦点、页面边界及只读状态',s['page']==pg and s['focus']==f'BUTTON:page:{pg}' and q.locator('.nav-item[aria-current=page]').count()==1 and safe(s) and state()==initial)
        if w==1440:shot(f'QSP_UX07A_{pg}.png')
        for t in ts:
          tab(t);s=surface();report['surface_checks'].append({'size':[w,h],'operation':'tab',**s})
          check(f'{w}×{h} {pg}/{t}：选中标签可见、焦点、边界及只读状态',s['tab']==t and s['selectedTab']==t and s['focus']==f'BUTTON:tab:{t}' and s['selectedVisible'] and safe(s) and state()==initial)
      if w==390:shot('QSP_UX07A_narrow_history.png')
    q.set_viewport_size({'width':1440,'height':900});nav('market');press('.rail-logo');check('工作区 Q 标志返回行情保持自身焦点',focus('.rail-logo') and q.evaluate("view.page==='market'") and state()==initial)
    # Confirmation paths use the existing draft guard and modal origin logic.
    nav('strategy');q.locator('[data-action=newStrategy]').click();q.locator('[data-bind=name]').fill('UX07-A 未保存草稿')
    nav('portfolio');check('离开编辑仍先确认且默认安全焦点',q.locator('#dialogTitle').inner_text()=='放弃未保存的编辑？' and focus('#confirmDialogNo') and state()==initial)
    q.keyboard.press('Escape');q.wait_for_timeout(120);check('取消离开保留草稿及原导航焦点',q.locator('[data-bind=name]').input_value()=='UX07-A 未保存草稿' and focus('.nav-item[data-id=portfolio]') and state()==initial)
    nav('portfolio');q.locator('#confirmDialogYes').click();q.wait_for_timeout(150);check('确认离开恢复新模块导航焦点，不写模型',q.evaluate("view.page==='portfolio'&&view.editor===null") and focus('.nav-item[data-id=portfolio]') and state()==initial)
    # Shared tab routes from the actual cross-module button.
    q.get_by_role('button',name='查看未完委托',exact=True).click();check('资金到当前订单保持原准确入口与焦点',q.evaluate("view.page==='trading'&&view.tab==='当前订单'") and focus('.nav-item[data-id=trading],#main [role=tab][aria-selected=true]') and state()==initial)
    nav('shadow');q.get_by_role('button',name='查看未完委托',exact=True).click();check('模拟持仓到模拟订单原入口与焦点',q.evaluate("view.page==='shadow'&&view.tab==='模拟订单'") and focus('#main [role=tab][aria-selected=true]') and state()==initial)
    # No-active context and other scenarios use the exact existing fixtures; navigation only.
    for scenario in ['v4-start','rich-trading','rich-backtest']:
      q.evaluate('id=>enterScenario(id)',scenario);q.evaluate("view.sym='BTC';view.page='market';view.tab='';draw()")
      before=state()
      for pg in modules:
        nav(pg);s=surface();check(f'{scenario}/{pg} 正确导航与原独立情景不写入',s['page']==pg and s['focus']==f'BUTTON:page:{pg}' and safe(s) and state()==before)
    q.evaluate("enterScenario('default')");check('四情景切换后原始进度完全保留',state()==initial)
    # Compare actual selected-tab defect before/after at the same viewport.
    if a.baseline:
      old=make(a.baseline.read_text(encoding='utf-8'));old.set_viewport_size({'width':390,'height':844});old.evaluate("view.sym='BTC';view.page='shadow';view.tab='';draw()");old.locator('#main [role=tab][data-id="历史周期"]').focus();old.keyboard.press('Enter');old.wait_for_timeout(150)
      v=old.evaluate('''()=>{let t=$('#main [role=tab][aria-selected=true]'),s=t.closest('.tabs');return {focus:document.activeElement.tagName,selectedVisible:t.getBoundingClientRect().right<=s.getBoundingClientRect().right+1,scrollLeft:s.scrollLeft}}''');report['baseline_sha256']=hashlib.sha256(a.baseline.read_bytes()).hexdigest();report['baseline_observed']=v;check('原母版缺陷在同尺寸实际复现',v['focus']=='BODY' and not v['selectedVisible']);old.close()
    check('无脚本异常',not report['pageerrors']);check('无外部 HTTP 请求',not report['external_requests']);b.close()
 report['status']='PASS'
except Exception as e:
 report['error']=str(e);print('FAIL',str(e),flush=True)
finally:
 if a.report:a.report.parent.mkdir(exist_ok=True,parents=True);a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n')
print(report['status'],len(report['checks']),'checks',flush=True);sys.exit(0 if report['status']=='PASS' else 1)
