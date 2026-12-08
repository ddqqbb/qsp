"""UX05-F Chromium same-task stored synthetic comparison checks; samples are test-only."""
from pathlib import Path
import argparse, json, hashlib, os, shutil
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]
p=argparse.ArgumentParser();p.add_argument('--report',type=Path);p.add_argument('--baseline',type=Path,required=True);p.add_argument('--screenshots',type=Path);a=p.parse_args()
raw=(D/'index.html').read_bytes();html=raw.decode('utf-8')
report={'mode':'Chromium set_content','status':'FAIL','checks':[],'pageerrors':[],'external_requests':[],'sha256':hashlib.sha256(raw).hexdigest(),'limitations':['仅同任务合成原记录的比较；不证明正式模型版本、真实回测经济或精确复现。测试专用丰富记录不进入产品。','未验证独立 HTTP/file://、真实窗口、刷新持久化和跨窗口通信。']}
def check(label,condition):
    if not condition:raise AssertionError(label)
    report['checks'].append(label);print('PASS',label,flush=True)
opts={'headless':True,'args':['--disable-dev-shm-usage','--no-sandbox']}
if os.getenv('QSP_CHROMIUM') or shutil.which('chromium'):opts['executable_path']=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
try:
 with sync_playwright() as pw:
    b=pw.chromium.launch(**opts);q=b.new_page(viewport={'width':1440,'height':900});q.goto("about:blank?scenario=default",wait_until="load");q.set_default_timeout(5000)
    q.on('pageerror',lambda e:report['pageerrors'].append(str(e)));q.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
    q.set_content(html,wait_until='load')
    def go(sym='BTC',tab='回测结果'):q.evaluate('([z,t])=>{view.sym=z;view.page="backtest";view.tab=t;view.resultTask="";view.resultChild="";draw()}',[sym,tab])
    def state():return q.evaluate('JSON.stringify(state)')
    def act(k,i=None):return q.locator(f'#main [data-action="{k}"]'+(f'[data-id="{i}"]' if i is not None else ''))
    def row(i):return q.locator(f'.bt-compare tr[data-run-id="{i}"]')
    def ids():return q.locator('.bt-compare tbody tr').evaluate_all('rs=>rs.map(r=>r.dataset.runId)')
    def bar(i,kind):return row(i).locator('.bt-'+kind+'-bar i')
    def width(i,kind):return float(bar(i,kind).evaluate('e=>parseFloat(e.style.width)'))
    def shot(n):
        if a.screenshots:a.screenshots.mkdir(parents=True,exist_ok=True);q.wait_for_timeout(300);q.screenshot(path=str(a.screenshots/f'QSP_UX05F_{n}.png'))
    def close():q.locator('#modalClose').click();q.locator('dialog[open]').wait_for(state='hidden')
    go();old=state();q.wait_for_timeout(350)
    check('原BTC双策略原序及准确原子运行',ids()==['BT-RUN-1','BT-RUN-2'])
    check('旧任务固定依据不足禁用两种排序',act('btCompareOrder','BTC-BT-001|nav').is_disabled() and act('btCompareOrder','BTC-BT-001|drawdown').is_disabled() and '依据不足' in q.locator('.bt-compare-hint').inner_text())
    check('原两条已完成原记录数值无改写',row('BT-RUN-1').locator('td').all_text_contents()[2:6]==['10,342.60 U','+342.60 U','3.43%','2.31%'] and row('BT-RUN-2').locator('td').all_text_contents()[2:6]==['10,108.20 U','+108.20 U','1.08%','1.24%'])
    check('原收益与回撤条使用共同原值尺度',abs(width('BT-RUN-1','nav')-50)<1e-8 and abs(width('BT-RUN-2','nav')/50-0.01082/0.03426)<1e-3 and abs(width('BT-RUN-2','dd')/100-.0124/.0231)<1e-3)
    check('原当前子运行独立标记',row('BT-RUN-1').get_attribute('class')=='bt-compare-current' and row('BT-RUN-1').locator('[aria-current=true]').count()==1)
    check('原两条比较记录保持1440×900首屏',row('BT-RUN-2').bounding_box()['y']+row('BT-RUN-2').bounding_box()['height']<=q.locator('#main').bounding_box()['y']+q.locator('#main').bounding_box()['height']+1)
    shot('original_comparison');act('resultSelect','BTC-BT-001|BT-RUN-2').click()
    check('点击准确第二策略结果不写模型',row('BT-RUN-2').locator('[aria-current=true]').count()==1 and 'BT-RUN-2' in q.locator('.bt-result-context').inner_text() and state()==old)
    act('btConfig','BTC-BT-001|BT-RUN-2').click();check('切换后的原固定配置身份准确','BT-RUN-2' in q.locator('.bt-result-basis').inner_text() and 'BT-RUN-1' not in q.locator('.bt-result-basis').inner_text());close()
    # All records below are transient test injections; no product fixture changes.
    q.evaluate('''()=>{const z=p(),t=z.tasks[0],cfg=v4StartFixture().pairs.BTC.strategies[0].config;
      const fresh=(i,name,status,pct,r)=>{const config=CP(cfg);config.takeProfit.target=String(10+i);return {id:'TEST-RUN-'+i,name,sourceStrategyId:'BTC-TEST-SRC-'+i,sourceRevision:'1',config,status,progress:pct,result:r}};
      const result=(pnl,dd,trades=10,held=.002)=>({equity:10000+pnl,pnl,nav:1+pnl/10000,drawdown:dd,trades,held});
      Object.assign(t,{id:'BTC-COMPARE-TEST',schedule:{...STR.fixedInterval('15'),revision:'1',anchorAt:'2026-10-31T16:00:00.000Z'},children:[
        fresh(1,'同名策略','已完成',100,result(400,.025)),fresh(2,'亏损样本','已完成',100,result(-250,.055)),fresh(3,'无成交样本','已完成',100,result(0,0,0,0)),
        fresh(4,'取消部分记录','已取消',53,result(900,.01)),fresh(5,'失败样本','失败',31,null),fresh(6,'待核记录','待核',67,{equity:10400,pnl:400,nav:null,drawdown:null,trades:null,held:null}),
        fresh(7,'尚未执行','排队',0,null),fresh(8,'缺估值样本','已完成',100,{equity:null,pnl:null,nav:null,drawdown:.012,trades:8,held:.003}),
        fresh(9,'同配置甲','已完成',100,result(250,.015)),fresh(10,'同配置乙','已完成',100,result(500,.01)),fresh(11,'同名策略','已完成',100,result(120,.03))]});
      t.children[9].config=CP(t.children[8].config);const legacy=fixture().pairs.BTC.tasks[0].children[0];t.children.push({...CP(legacy),id:'TEST-RUN-12'});
      const other=CP(t);other.id='BTC-OTHER-TEST';other.children=[fresh(20,'另一独立任务','已完成',100,result(850,.004))];z.tasks.push(other);view.resultTask=t.id;view.resultChild='TEST-RUN-1';draw() }''')
    old=state();initial=ids();task='BTC-COMPARE-TEST';check('混合状态原序保留全部12项',initial==[f'TEST-RUN-{i}' for i in range(1,13)])
    check('同名策略按原子运行ID区分',row('TEST-RUN-1').locator('.bt-compare-name').inner_text()==row('TEST-RUN-11').locator('.bt-compare-name').inner_text() and row('TEST-RUN-1').locator('.bt-compare-id').inner_text()!=row('TEST-RUN-11').locator('.bt-compare-id').inner_text())
    check('完整本地依据启用本人排序而不自动排序',not act('btCompareOrder',task+'|nav').is_disabled() and act('btCompareOrder',task+'|original').get_attribute('aria-pressed')=='true')
    check('收益正负统一尺度且负向左',abs(width('TEST-RUN-1','nav')-50)<1e-8 and abs(width('TEST-RUN-2','nav')-31.25)<1e-3 and abs(float(bar('TEST-RUN-2','nav').evaluate('e=>parseFloat(e.style.left)'))-18.75)<1e-3 and bar('TEST-RUN-2','nav').get_attribute('class')=='bad')
    check('原净收益亏损明确红色，回撤仍原正值',row('TEST-RUN-2').locator('td').all_text_contents()[3:6]==['-250.00 U','-2.50%','5.50%'] and row('TEST-RUN-2').locator('td').nth(3).locator('.bad').count()==1)
    check('回撤独立统一尺度，未使用收益比例',abs(width('TEST-RUN-1','dd')-100*.025/.055)<1e-3 and width('TEST-RUN-2','dd')==100)
    check('已记录零值与无成交保留',row('TEST-RUN-3').locator('td').all_text_contents()[2:6]==['10,000.00 U','0.00 U','0.00%','0.00%'] and '无成交' in row('TEST-RUN-3').inner_text() and width('TEST-RUN-3','nav')==0 and width('TEST-RUN-3','dd')==0)
    check('取消的原部分结果保持但不参与比较条',row('TEST-RUN-4').locator('td').all_text_contents()[2:6]==['10,900.00 U','+900.00 U','9.00%','1.00%'] and '仅原记录' in row('TEST-RUN-4').inner_text() and row('TEST-RUN-4').locator('.bt-compare-bar').count()==0)
    check('失败及排队无结果保持原状态且不填零',all(row(f'TEST-RUN-{i}').locator('td').all_text_contents()[2:6]==['—','—','—','—'] and row(f'TEST-RUN-{i}').locator('[data-action=resultSelect]').count()==0 for i in [5,7]))
    check('待核部分记录保留且不画假条',row('TEST-RUN-6').locator('td').all_text_contents()[2:6]==['10,400.00 U','+400.00 U','—','—'] and row('TEST-RUN-6').locator('.bt-compare-bar').count()==0)
    check('完成但缺估值明确待核，保留已知回撤',row('TEST-RUN-8').locator('td').all_text_contents()[2:6]==['—','—','—','1.20%'] and '结果依据待核' in row('TEST-RUN-8').inner_text() and row('TEST-RUN-8').locator('.bt-compare-bar').count()==0)
    check('同固定配置记录差异两份均保留并排除比较条',all('同配置记录差异' in row(f'TEST-RUN-{i}').inner_text() and row(f'TEST-RUN-{i}').get_attribute('data-sortable')=='false' and row(f'TEST-RUN-{i}').locator('.bt-compare-bar').count()==0 for i in [9,10]))
    check('旧固定版本仍可看合成记录但不参与排序',row('TEST-RUN-12').get_attribute('data-sortable')=='false' and row('TEST-RUN-12').locator('.bt-compare-bar').count()==2)
    check('同任务范围内四项本地可排序，其余不隐去',q.locator('.bt-compare tr[data-sortable=true]').count()==4)
    # Scroll to the comparison for a real rendered screenshot, preserving the complete HTML as deliverable.
    q.locator('.bt-compare').scroll_into_view_if_needed();shot('mixed_comparison')
    act('btCompareOrder',task+'|nav').click();check('本人收益排序只对完整记录按原NAV降序',ids()==['TEST-RUN-1','TEST-RUN-11','TEST-RUN-3','TEST-RUN-2','TEST-RUN-4','TEST-RUN-5','TEST-RUN-6','TEST-RUN-7','TEST-RUN-8','TEST-RUN-9','TEST-RUN-10','TEST-RUN-12'])
    check('非可排序记录原相对顺序与明确标注保持',q.locator('.bt-compare-status-note').filter(has_text='未参与排序').count()==8 and state()==old)
    check('排序不改变当前结果或比较尺度',row('TEST-RUN-1').locator('[aria-current=true]').count()==1 and abs(width('TEST-RUN-2','nav')-31.25)<1e-3 and 'TEST-RUN-1' in q.locator('.bt-result-context').inner_text())
    act('btCompareOrder',task+'|drawdown').click();check('本人回撤排序只对完整记录按原回撤升序',ids()[:4]==['TEST-RUN-3','TEST-RUN-1','TEST-RUN-11','TEST-RUN-2'] and state()==old);shot('sorted_comparison')
    act('btCompareOrder',task+'|original').click();check('恢复原登记顺序',ids()==initial and state()==old)
    act('resultSelect',task+'|TEST-RUN-4').click();check('取消的原结果可准确进入且保留非正常完成警告','TEST-RUN-4' in q.locator('.bt-result-context').inner_text() and '不是正常完成状态' in q.locator('#main').inner_text() and state()==old)
    act('resultSelect',task+'|TEST-RUN-11').click();check('同名另一策略不误跳','TEST-RUN-11' in q.locator('.bt-result-context').inner_text() and row('TEST-RUN-11').locator('[aria-current=true]').count()==1)
    act('btConfig',task+'|TEST-RUN-11').click();check('比较结果后固定配置身份保持','BTC-TEST-SRC-11' in q.locator('.bt-result-basis').inner_text() and 'TEST-RUN-11' in q.locator('.bt-result-basis').inner_text());close()
    act('btCompareOrder',task+'|nav').click();act('resultSelect','BTC-OTHER-TEST|').click();check('其他任务独立结果而非跨任务排名',ids()==['TEST-RUN-20'] and act('btCompareOrder','BTC-OTHER-TEST|nav').is_disabled() and '独立查看，不跨任务比较' in q.locator('.bt-other-results').inner_text())
    act('resultSelect',task+'|').click();check('每任务显示排序独立记忆且不写模型',act('btCompareOrder',task+'|nav').get_attribute('aria-pressed')=='true' and ids()[:4]==['TEST-RUN-1','TEST-RUN-11','TEST-RUN-3','TEST-RUN-2'] and state()==old)
    q.evaluate('p().strategies=[];draw()');old=state();check('源配置删除不改变原固定配置排序资格',q.locator('.bt-compare tr[data-sortable=true]').count()==4 and act('btCompareOrder',task+'|nav').get_attribute('aria-pressed')=='true' and state()==old)
    q.evaluate('p().datasets[0].deleted=true;p().datasets[0].status="正文已删除";draw()');old=state();check('固定数据集失效回到原序且原结果保留',act('btCompareOrder',task+'|nav').is_disabled() and ids()==initial and '无法保证精确复现' in q.locator('#main').inner_text() and state()==old)
    q.evaluate('p().datasets[0].deleted=false;p().datasets[0].status="READY";draw()');check('恢复本地依据不自动恢复排序',act('btCompareOrder',task+'|original').get_attribute('aria-pressed')=='true')
    q.evaluate('''()=>{const t=p().tasks[0],src=t.children[0];for(let i=13;i<=26;i++){let x=CP(src);x.id='TEST-PAGE-'+i;x.name='分页样本 '+i;x.sourceStrategyId='BTC-TEST-SRC-PAGE-'+i;x.config.takeProfit.target=String(100+i);x.result={equity:10100,pnl:100,nav:1.01,drawdown:.02,trades:6,held:.002};if(i===26)x.result={equity:11200,pnl:1200,nav:1.12,drawdown:.08,trades:16,held:.003};t.children.push(x);}draw()}''')
    old=state();check('比较表每页20个，第一屏仍用全任务尺度',len(ids())==20 and abs(width('TEST-RUN-1','nav')-50*.04/.12)<1e-3 and abs(width('TEST-RUN-2','dd')-100*.055/.08)<1e-3)
    act('btComparePage',task+'|1').click();check('下一页显示剩余真实6项且不改变模型',len(ids())==6 and ids()[-1]=='TEST-PAGE-26' and width('TEST-PAGE-26','nav')==50 and width('TEST-PAGE-26','dd')==100 and state()==old)
    act('resultSelect',task+'|TEST-PAGE-26').click();check('分页后准确选择原结果而非按位置','TEST-PAGE-26' in q.locator('.bt-result-context').inner_text() and row('TEST-PAGE-26').locator('[aria-current=true]').count()==1)
    act('btCompareOrder',task+'|nav').click();check('排序回到第一页且全任务最高原值可查',ids()[0]=='TEST-PAGE-26' and state()==old)
    q.evaluate('''()=>{const t=p().tasks[1];for(let i=1;i<=21;i++){let x=CP(t);x.id='BTC-OTHER-'+i;x.children[0].id='OTHER-RUN-'+i;p().tasks.push(x);}draw()}''');old=state();check('其他任务结果有界20项',q.locator('.bt-other-results tbody tr').count()==20);act('btOtherResultPage','1').click();check('其他任务分页剩余2项且原记录未改',q.locator('.bt-other-results tbody tr').count()==2 and state()==old)
    act('resultSelect','BTC-OTHER-21|').click();check('其他任务分页后准确切换','BTC-OTHER-21' in q.locator('.bt-result-context').inner_text() and ids()==['OTHER-RUN-21'] and state()==old)
    go('ETH');check('其他币种空态不泄漏本币种比较或任务','BTC-COMPARE-TEST' not in q.locator('#main').inner_text() and q.locator('.bt-compare').count()==0)
    go('BTC');old=state();q.set_viewport_size({'width':390,'height':680});q.wait_for_timeout(350)
    check('窄屏无全页横向溢出',q.evaluate('document.documentElement.scrollWidth===document.documentElement.clientWidth&&document.querySelector("#main").scrollWidth===document.querySelector("#main").clientWidth'))
    check('窄屏比较表局部横向滚动',q.locator('.bt-compare .table-wrap').evaluate('(e)=>e.scrollWidth>e.clientWidth'));check('窄屏浏览无模型写入',state()==old)
    # Baseline compare of non-comparison surfaces and exact original result inputs.
    base=b.new_page(viewport={'width':1440,'height':900});base.goto("about:blank?scenario=default",wait_until="load");base.set_content(a.baseline.read_text(encoding='utf-8'));comp=b.new_page(viewport={'width':1440,'height':900});comp.goto("about:blank?scenario=default",wait_until="load");comp.set_content(html)
    for pg in (base,comp):pg.evaluate('view.sym="BTC";view.page="backtest";view.tab="回测结果";draw()')
    check('UX05-E原任务记录逐字一致',base.evaluate('JSON.stringify(p().tasks)')==comp.evaluate('JSON.stringify(p().tasks)'))
    check('UX05-E权益曲线、结果概要与运行身份DOM逐字一致',all(base.locator(s).inner_html()==comp.locator(s).inner_html() for s in ['.bt-result-context','.bt-result-hero']))
    for pg in (base,comp):pg.locator('#main [data-action=btConfig]').click()
    check('UX05-E固定配置弹窗DOM逐字一致',base.locator('.bt-result-basis').inner_html()==comp.locator('.bt-result-basis').inner_html())
    for pg in (base,comp):pg.locator('#modalClose').click()
    for tab in ['回测任务','数据集管理']:
      for pg in (base,comp):pg.evaluate('(t)=>{view.tab=t;draw()}',tab)
      check('UX05-E未调整区域DOM逐字一致：'+tab,base.locator('#main').inner_html()==comp.locator('#main').inner_html())
    base.close();comp.close();check('无脚本异常',not report['pageerrors']);check('无外部请求',not report['external_requests']);b.close()
 report['status']='PASS'
finally:
 report['count']=len(report['checks'])
 if a.report:a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
 print(json.dumps(report,ensure_ascii=False,indent=2))
