"""M02 actual Chromium content-load checks, with isolated storage and no real account."""
import argparse, hashlib, json, os, shutil
from pathlib import Path
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]; raw=(D/'index.html').read_bytes()
p=argparse.ArgumentParser();p.add_argument('--report',type=Path);p.add_argument('--screenshots',type=Path);a=p.parse_args()
checks=[];errors=[];external=[]
def check(n,v):
    if not v:raise AssertionError(n)
    checks.append(n);print('PASS '+n,flush=True)
opts={'headless':True,'args':['--no-sandbox','--disable-dev-shm-usage']};exe=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
if exe:opts['executable_path']=exe
with sync_playwright() as pw:
    browser=pw.chromium.launch(**opts)
    q=browser.new_page(viewport={'width':1440,'height':900});q.goto('about:blank?symbol=BTC&scenario=rich-trading');q.set_default_timeout(5000)
    q.on('pageerror',lambda e:errors.append(str(e)));q.on('request',lambda r:external.append(r.url) if r.url.startswith(('http:','https:')) else None)
    q.evaluate('''()=>{const data=new Map();window.__store=data;Object.defineProperty(window,'localStorage',{configurable:true,value:{getItem:k=>data.get(k)??null,setItem:(k,v)=>data.set(k,String(v))}});window.open=(url,name)=>{window.__popup={url,name};return {focus(){}}};}''');q.set_content(raw.decode(),wait_until='load')
    def state():return q.evaluate('CP(state)')
    def nav(k):q.locator(f'.nav-item[data-id={k}]').click()
    def tab(k):q.locator(f'[data-print-tab={k}]').click()
    def pane(k):return q.locator(f'[data-print-pane={k}]')
    def log(k):return q.locator(f'[data-print-log={k}]')
    def switch(k):return q.get_by_role('switch',name=('实盘' if k=='real' else '模拟')+'判断打印')
    def refresh(k):pane(k).locator('[data-action=print]').click()
    def shot(n):
        if a.screenshots:a.screenshots.mkdir(parents=True,exist_ok=True);q.screenshot(path=str(a.screenshots/n))
    def on(k):return q.evaluate('k=>printDesk.panes[k].on',k)
    def snapshot(k):return q.evaluate('k=>CP(p()[k])',k)
    before=state();check('Home label only, original home action',q.locator('.rail-link').inner_text()=='首页');q.locator('.rail-link').click();check('Original home popup scope retained',q.evaluate("new URL(__popup.url).searchParams.get('scenario')==='rich-trading'&&!new URL(__popup.url).searchParams.has('symbol')"))
    nav('trading');check('Redundant trading shortcut removed, current orders remain',q.get_by_role('button',name='资金与控制',exact=True).count()==0 and q.locator('#main tbody tr').count()>0)
    nav('portfolio');check('Portfolio retains exactly three original functional tabs',q.locator('#main .tabs [role=tab]').all_text_contents()==['当前持仓','资金变动','运行配置'])
    nav('shadow');check('Shadow retains five functional tabs with independent configuration',q.locator('#main .tabs [role=tab]').all_text_contents()==['当前持仓','模拟订单','虚拟资金','运行配置','历史周期']);nav('market')
    check('Two tabs, REAL selected and both demands initially off',q.locator('[data-print-tab]').count()==2 and q.locator('[data-print-tab=real]').get_attribute('aria-selected')=='true' and not on('real') and not on('shadow') and state()==before);shot('market-closed.png')
    switch('real').click();check('Opening REAL is display-only',on('real') and not on('shadow') and state()==before and log('real').is_visible())
    tab('shadow');check('Selecting Shadow preserves REAL demand and keeps Shadow off',on('real') and not on('shadow') and log('real').count()==0 and switch('shadow').get_attribute('aria-checked')=='false');switch('shadow').click();check('Shadow independently enabled without mutation',on('real') and on('shadow') and state()==before)
    old_real=snapshot('real');old_shadow=snapshot('shadow');refresh('shadow');check('Shadow refresh only appends one Shadow observation',snapshot('real')==old_real and len(snapshot('shadow')['events'])==len(old_shadow['events'])+1 and snapshot('shadow')['cash']==old_shadow['cash'] and snapshot('shadow')['orders']==old_shadow['orders']);tab('real');check('REAL remains on and restores own output',on('real') and on('shadow') and log('real').get_attribute('aria-label')=='REAL 临时判断打印')
    # A hidden pane receives a normal saved-state change through the original storage-event path.
    q.evaluate('''()=>{const n=transition(state,'BTC','shadow','print',{}).state;localStorage.setItem(KEY,JSON.stringify(n));receiveStorageUpdate({key:KEY});}''');check('Hidden enabled demand remains active across passive state refresh',on('shadow') and on('real') and log('shadow').count()==0);tab('shadow');check('Returning to hidden pane reads the actual updated scoped records',log('shadow').locator('.line').count()==len(snapshot('shadow')['events']))
    # Native HTML drag/drop via Playwright pointer movement, not invoking the implementation directly.
    q.locator('#printArea').scroll_into_view_if_needed();target=q.locator('#printArea');bounds=target.bounding_box();q.locator('[data-print-tab=shadow]').drag_to(target,target_position={'x':int(bounds['width']*.83),'y':int(bounds['height']*.6)});check('Dragging Shadow to right opens two side-by-side panes',q.locator('.print-split').count()==1 and pane('real').bounding_box()['x']<pane('shadow').bounding_box()['x'] and log('real').is_visible() and log('shadow').is_visible() and on('real') and on('shadow'));shot('market-split.png')
    split_before=state();sep=q.locator('.print-divider');b=sep.bounding_box();q.mouse.move(b['x']+b['width']/2,b['y']+18);q.mouse.down();q.mouse.move(b['x']+b['width']/2+100,b['y']+18,steps=8);q.mouse.up();check('Pointer divider adjusts width without changing state',q.evaluate('printDesk.ratio')>50 and state()==split_before);sep.focus();q.keyboard.press('ArrowLeft');check('Keyboard divider adjusts within bounded range',25<=q.evaluate('printDesk.ratio')<=75)
    q.evaluate('''()=>{for(const k of PRINT_KINDS)p()[k].events=Array.from({length:200},(_,i)=>({kind:['普通','买入','卖出','风险','控制'][i%5],at:k+' '+String(i).padStart(3,'0'),msg:'测试原记录 '+i+(i%7?'':'\\n第二行')}));write();draw(true)}''')
    check('Each log independently retains last 120 complete blocks',all(log(k).locator('.line').count()==120 and k+' 080' in log(k).locator('.line').first.inner_text() for k in ['real','shadow']))
    log('real').evaluate('e=>e.scrollTop=e.scrollHeight');log('shadow').evaluate('e=>e.scrollTop=e.scrollHeight');q.wait_for_timeout(100);q.locator('[data-print-jump=real]').click();check('REAL top jump leaves Shadow at latest',log('real').evaluate('e=>e.scrollTop')==0 and log('shadow').evaluate('e=>e.scrollHeight-e.clientHeight-e.scrollTop<2'))
    log('shadow').evaluate('e=>e.scrollTop=400');q.wait_for_timeout(100)
    def anchor(k):return log(k).evaluate('''e=>{let t=e.getBoundingClientRect().top,x=[...e.querySelectorAll('.line')].find(x=>x.getBoundingClientRect().bottom>t+1);return [x.textContent,x.getBoundingClientRect().top-t]}''')
    old=anchor('shadow');refresh('shadow');new=anchor('shadow');check('Shadow FIFO preserves visible block and REAL reading position',old[0]==new[0] and abs(old[1]-new[1])<3 and log('real').evaluate('e=>e.scrollTop')==0)
    # Merge by actual tab drag onto header; both original demands remain active.
    q.locator('[data-print-tab=shadow]').drag_to(q.locator('[data-print-pane=real] .print-desk-head'));check('Dragging tab back to header merges without changing demands',q.locator('.print-split').count()==0 and on('real') and on('shadow'));tab('shadow');check('Hidden reading anchor survives merge and reselect',anchor('shadow')[0]==new[0]);q.locator('[data-action=printLayout]').click();check('Accessible split button preserves both demands',q.locator('.print-split').count()==1 and on('real') and on('shadow'))
    for field,value in [('phase','已暂停'),('started',None),('recovery',True)]:
        original=snapshot('shadow');q.evaluate('([f,v])=>{p().shadow[f]=v;write();draw(true)}',[field,value]);s=state();check('Restricted Shadow refresh disabled: '+field,pane('shadow').locator('[data-action=print]').is_disabled() and pane('real').locator('[data-action=print]').is_enabled());q.evaluate("()=>{let b=$('[data-print-pane=shadow] [data-action=print]');b.disabled=false;b.click()}");check('Forced stale/disabled action rejected: '+field,state()==s);q.evaluate('r=>{p().shadow=r;write();draw(true)}',original)
    q.evaluate("p().market='缺口';write();draw(true)");check('Shared missing quote disables both refreshes, logs remain visible',all(pane(k).locator('[data-action=print]').is_disabled() and log(k).locator('.line').count()==120 for k in ['real','shadow']));q.evaluate("p().market='正常';write();draw(true)")
    old_real=snapshot('real');old_shadow=snapshot('shadow');refresh('real');check('REAL refresh never changes Shadow',snapshot('shadow')==old_shadow and snapshot('real')['events'][-1]['kind']=='普通' and snapshot('real')['orders']==old_real['orders'] and snapshot('real')['cash']==old_real['cash'])
    before=state();switch('shadow').click();check('Closing Shadow leaves REAL active and original records intact',not on('shadow') and on('real') and log('shadow').count()==0 and state()==before);switch('shadow').click();check('Reopening restores own bounded records without model writes',on('shadow') and on('real') and log('shadow').locator('.line').count()==120 and state()==before)
    old_scope=switch('shadow').get_attribute('data-id');q.evaluate("p().shadow.id='NEW-SHADOW-ID';write();draw(true)");check('New Shadow identity closes only original Shadow demand',not on('shadow') and on('real') and log('shadow').count()==0);s=state();q.evaluate('old=>{let b=$(\'[data-print-pane=shadow] [data-action=printToggle]\');b.dataset.id=old;b.click()}',old_scope);check('Old scoped toggle rejected',not on('shadow') and state()==s);q.evaluate("p().shadow=null;write();draw(true)");check('Missing Shadow cycle stays explicit, REAL unaffected',switch('shadow').is_disabled() and '暂无活动模拟周期' in pane('shadow').inner_text() and on('real'))
    nav('portfolio');check('Leaving Market releases both temporary view demands',q.evaluate('printDesk===null'));nav('market');check('Re-entry resets both off and default REAL',not on('real') and not on('shadow') and q.locator('[data-print-tab=real]').get_attribute('aria-selected')=='true')
    q.evaluate("view.sym='SOL';draw()") ;check('Other symbol cannot inherit BTC demands',not on('real') and not on('shadow'))
    q.evaluate("view.sym='BTC';draw();p().shadow=scenarioFixture('rich-trading').pairs.BTC.shadow;write();draw(true)");q.locator('[data-action=printLayout]').click();switch('real').click();switch('shadow').click();q.set_viewport_size({'width':390,'height':844});q.wait_for_timeout(250);check('Narrow split uses stacked panes without page overflow',pane('real').bounding_box()['y']<pane('shadow').bounding_box()['y'] and q.evaluate('$("#main").scrollWidth<=$("#main").clientWidth+2'));shot('market-narrow.png')
    check('No script errors or external requests',not errors and not external);browser.close()
report={'status':'PASS','count':len(checks),'checks':checks,'sha256':hashlib.sha256(raw).hexdigest(),'limitations':['Actual Chromium content loading with isolated storage and popup stubs; no native multi-window, persistence or formal-engine verification.','Hidden log update exercised using a storage-event handler with the original synthetic transition, not a new automatic decision engine.']}
if a.report:a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n')
print(json.dumps(report,ensure_ascii=False,indent=2))
