"""UX05-B: dataset presentation and original state/confirmation protections.
Chromium content-load only; no real dataset download, file storage or cross-window claims.
"""
from pathlib import Path
import argparse, json, hashlib, os, shutil
from playwright.sync_api import sync_playwright
D=Path(__file__).resolve().parents[1]
a=argparse.ArgumentParser();a.add_argument('--report',type=Path);a.add_argument('--baseline',type=Path);a.add_argument('--screenshots',type=Path);a=a.parse_args()
html=(D/'index.html').read_text(encoding='utf-8')
report={'mode':'Chromium set_content','status':'FAIL','sha256':hashlib.sha256((D/'index.html').read_bytes()).hexdigest(),'checks':[],'pageerrors':[],'external_requests':[],'limitations':['本地内容加载和合成状态注入，未测试真实独立窗口、HTTP/file://、刷新、原生跨窗口通信、真实1s获取或文件保存/删除。','活动引用计数仅来自现有演示模型，非正式引用完整性或经济执行证明。']}
def comparison_rows(pg):
    return pg.locator('#main .data-table tbody tr').evaluate_all('rows=>rows.map(r=>{const c=[...r.cells];return [c[0].querySelector(".bt-compare-name")?.textContent??c[0].textContent,c[1].querySelector(".pill")?.textContent??c[1].textContent,...c.slice(2).map(x=>x.textContent)]})')

def check(label,cond):
    if not cond:raise AssertionError(label)
    report['checks'].append(label);print('PASS',label,flush=True)
opts={'headless':True,'args':['--disable-dev-shm-usage','--no-sandbox']}
if os.getenv('QSP_CHROMIUM') or shutil.which('chromium'):opts['executable_path']=os.getenv('QSP_CHROMIUM') or shutil.which('chromium')
try:
 with sync_playwright() as pw:
    b=pw.chromium.launch(**opts);q=b.new_page(viewport={'width':1440,'height':900});q.goto("about:blank?scenario=default",wait_until="load");q.set_default_timeout(5000)
    q.on('pageerror',lambda e:report['pageerrors'].append(str(e)))
    q.on('request',lambda r:report['external_requests'].append(r.url) if r.url.startswith(('http:','https:')) else None)
    q.set_content(html,wait_until='load')
    def state():return q.evaluate('JSON.stringify(state)')
    def go(sym='BTC',tab='数据集管理'):q.evaluate('([z,t])=>{view.sym=z;view.page="backtest";view.tab=t;view.resultTask="";view.resultChild="";draw()}',[sym,tab]);q.wait_for_timeout(260)
    def act(name,id=None):return q.locator(f'#main [data-action="{name}"]'+(f'[data-id="{id}"]' if id is not None else ''))
    def snapshot(name):
        if a.screenshots:a.screenshots.mkdir(exist_ok=True,parents=True);q.screenshot(path=str(a.screenshots/f'{name}.png'))
    def confirm_fixed():q.locator('#confirmDatasetAction').click();q.locator('dialog[open]').wait_for(state='hidden')
    def close_fixed():q.locator('#cancelDatasetAction').click();q.locator('dialog[open]').wait_for(state='hidden')
    def preview_form():q.locator('#confirmOp').click();q.locator('#preview').wait_for(state='visible')
    def confirm_form():q.locator('#confirmOp').click();q.locator('dialog[open]').wait_for(state='hidden')
    go();old=state();text=q.locator('.bt-datasets').inner_text()
    check('原数据集固定身份、区间和1s粒度',all(x in text for x in ['BTC-D-001','2026-11-01 — 2026-11-08','终点不含','1s']))
    check('准确历史引用与两条结果',all(x in text for x in ['1 项任务 · 2 个结果','仅历史引用']))
    check('名称与原操作分离、无多余分页',act('datasetDetail').count()==1 and act('renameDataset').count()==1 and act('datasetDelete').count()==1 and act('datasetPage').count()==0)
    check('编辑与删除复用正确图形，区别于首页回退',q.evaluate("icons.edit!==icons.home&&icons.trash!==icons.home&&icons.edit!==icons.trash&&document.querySelector('[data-action=renameDataset] svg').innerHTML.includes('14.5 5.5')&&document.querySelector('[data-action=datasetDelete] svg').innerHTML.includes('M4 7h16')"))
    check('列表只读不修改原状态',state()==old)
    snapshot('QSP_UX05B_datasets')
    act('datasetDetail','BTC-D-001').click();text=q.locator('.bt-dataset-detail').inner_text()
    check('详情固定身份及质量、引用来源',all(x in text for x in ['BTC/USDT','BTC-D-001','预置 READY','完整 · 1s','已记录结果','2']))
    check('明确不冒充实际内容哈希与来源证明','未真实获取' in text and '内容哈希' in text and state()==old)
    snapshot('QSP_UX05B_dataset_detail');q.locator('#infoClose').click()
    act('datasetDelete','BTC-D-001').click();check('删除打开即预览、默认聚焦安全返回',q.locator('.bt-dataset-impact').is_visible() and q.evaluate('document.activeElement.id')=='cancelDatasetAction')
    check('删除预览原状态与墓碑状态','READY' in q.locator('.bt-dataset-impact').inner_text() and '正文已删除' in q.locator('.bt-dataset-impact').inner_text())
    check('删除预览保留结果且不写入','固定结果' in q.locator('.bt-dataset-impact').inner_text() and state()==old)
    snapshot('QSP_UX05B_dataset_delete');close_fixed();check('返回无删除及原结果保留',state()==old)
    act('datasetDelete','BTC-D-001').click();q.evaluate('state.rev++;state.pairs.BTC.datasets[0].note="外部修改";write()');changed=state();q.locator('#confirmDatasetAction').click()
    check('原修订变化拒绝旧确认并禁重击','原依据已变化' in q.locator('#dialogError').inner_text() and q.locator('#confirmDatasetAction').is_disabled() and state()==changed);close_fixed();go()
    act('datasetDelete','BTC-D-001').click();q.evaluate('state.pairs.BTC.datasets[0].note="同修订变化";write()');changed=state();q.locator('#confirmDatasetAction').click()
    check('同修订但实际依据变化仍拒绝',q.locator('#confirmDatasetAction').is_disabled() and '原依据已变化' in q.locator('#dialogError').inner_text() and state()==changed);close_fixed();go()
    old_tasks=q.evaluate('JSON.stringify(state.pairs.BTC.tasks)');old_other=q.evaluate('JSON.stringify([state.account,state.pairs.ETH,state.pairs.SOL,state.pairs.BTC.real,state.pairs.BTC.shadow])');old_dataset=q.evaluate('JSON.stringify(state.pairs.BTC.datasets[0])')
    act('datasetDelete','BTC-D-001').click();confirm_fixed()
    check('删除只改变正文标识与状态',q.evaluate('(old)=>{const d=JSON.parse(old);d.deleted=true;d.status="正文已删除";return JSON.stringify(d)===JSON.stringify(state.pairs.BTC.datasets[0])}',old_dataset))
    check('删除保留全部原任务和结果',q.evaluate('JSON.stringify(state.pairs.BTC.tasks)')==old_tasks)
    check('删除不影响其他交易对、账户、REAL、Shadow',q.evaluate('JSON.stringify([state.account,state.pairs.ETH,state.pairs.SOL,state.pairs.BTC.real,state.pairs.BTC.shadow])')==old_other)
    check('墓碑不可编辑或再次删除、仍可查看',act('renameDataset').count()==0 and act('datasetDelete').count()==0 and act('datasetDetail').count()==1 and '保留墓碑' in q.locator('.bt-datasets').inner_text())
    act('datasetDetail','BTC-D-001').click();check('墓碑详情原质量及复现限制','原质量记录' in q.locator('.bt-dataset-detail').inner_text() and '无法保证精确复现' in q.locator('.bt-dataset-detail').inner_text());q.locator('#infoClose').click()
    go(tab='回测结果');check('删除后原结果提示仍有效','无法保证精确复现' in q.locator('#main').inner_text() and '10,342.60' in q.locator('.result-summary').inner_text())
    q.evaluate("enterScenario('v4-start')");go();old=state()
    check('全新情景空态与唯一创建入口',q.locator('.bt-datasets .empty-state').is_visible() and act('newDataset').count()==1 and act('datasetDelete').count()==0)
    act('newDataset').click();snapshot('QSP_UX05B_dataset_create');check('创建明确固定交易对、1s、右开区间、非Market缓存','BTC/USDT · 1s' in q.locator('.bt-dataset-form-head').inner_text() and '不读取 Market 缓存' in q.locator('.bt-dataset-form-head').inner_text() and q.get_by_text('终点（不含）',exact=True).count()==1)
    q.locator('[name="name"]').fill('数据集 <测试>');q.locator('[name="note"]').fill('原说明 & 证据');q.locator('[name="end"]').fill('2026-11-01');q.locator('#confirmOp').click();check('拒绝非法日期区间且不登记','合法日期区间' in q.locator('#formError').inner_text() and state()==old)
    q.locator('[name="end"]').fill('2026-11-09');preview_form();check('创建预览准确范围和保存中状态','2026-11-01 — 2026-11-09' in q.locator('#preview').inner_text() and '保存中' in q.locator('#preview').inner_text() and state()==old)
    q.locator('[name="name"]').fill('数据集 <测试> B');check('编辑参数使旧预览失效',q.locator('#preview').is_hidden() and q.locator('#confirmOp').inner_text()=='预览影响' and state()==old);preview_form();confirm_form()
    d=q.evaluate('state.pairs.BTC.datasets[0]');id=d['id'];check('创建只登记保存中、不建任务或REAL',d['status']=='保存中' and d['name']=='数据集 <测试> B' and q.evaluate('state.pairs.BTC.tasks.length===0&&state.pairs.BTC.real===null'))
    check('名称/说明正确转义，保存中无删除入口','数据集 <测试> B' in q.locator('.bt-datasets').inner_text() and act('datasetReady',id).count()==1 and act('datasetDelete',id).count()==0)
    old=state();act('datasetReady',id).click();check('保存完成预览展示原身份和READY、无写入',id in q.locator('.bt-dataset-detail').inner_text() and 'READY' in q.locator('.bt-dataset-impact').inner_text() and state()==old);close_fixed();check('保存完成取消无写入',state()==old)
    act('datasetReady',id).click();confirm_fixed();check('本人确认后才发布 READY',q.evaluate('state.pairs.BTC.datasets[0].status')=='READY' and act('datasetReady',id).count()==0)
    old_d=q.evaluate('JSON.stringify(state.pairs.BTC.datasets[0])');old=state();act('renameDataset',id).click();check('编辑仅名称和说明字段',q.locator('#opForm [name]').count()==2 and id in q.locator('.bt-dataset-form-head').inner_text())
    q.locator('[name="name"]').fill('改名');q.locator('[name="note"]').fill('修改说明');preview_form();check('编辑预览新旧名称及固定区间','改名' in q.locator('#preview').inner_text() and '数据集 <测试> B' in q.locator('#preview').inner_text() and '2026-11-01 — 2026-11-09' in q.locator('#preview').inner_text() and state()==old);confirm_form();check('编辑不改原身份、范围、状态、质量',q.evaluate('(old)=>{const d=JSON.parse(old);d.name="改名";d.note="修改说明";return JSON.stringify(d)===JSON.stringify(state.pairs.BTC.datasets[0])}',old_d))
    # Existing task flow; tests inject only subsequent status variants, not product data.
    act('newTask').click();check('READY 数据集仍可用于回测任务',q.locator('[name="dataset"]').input_value()==id);q.locator('[name="buyFee"]').fill('0');q.locator('[name="sellFee"]').fill('0');q.locator('[name="strategies"]').first.check();preview_form();confirm_form()
    for status in ['排队','运行中','待核']:
        q.evaluate('(s)=>{state.pairs.BTC.tasks[0].children[0].status=s;write()}',status);go();old=state()
        check(status+'活动引用列表可见','1 项活动引用 · 阻止删除' in q.locator('.bt-datasets').inner_text());act('datasetDelete',id).click();check(status+'禁止删除且不写入',q.locator('#confirmDatasetAction').is_disabled() and '活动任务' in q.locator('#dialogError').inner_text() and state()==old);close_fixed()
    q.evaluate('state.pairs.BTC.tasks[0].children[0].status="已取消";write()');go();old=state();act('datasetDelete',id).click();check('取消后仅历史引用允许预览',not q.locator('#confirmDatasetAction').is_disabled() and state()==old);close_fixed()
    # Bounded rendering and scope-isolated presentation state; synthetic fixtures only inside test.
    q.evaluate('()=>{const p=state.pairs.BTC;for(let i=0;i<31;i++)p.datasets.push({id:"TEST-D-"+i,name:"测试集 "+i,start:"2026-10-01",end:"2026-10-02",quality:"待核 · 1s",status:"保存中",deleted:false,note:"测试"});write()}');go();old=state();check('数据集列表单页有界30行',q.locator('.bt-datasets tbody tr').count()==30 and '1–30 / 32' in q.locator('.bt-dataset-foot').inner_text());act('datasetPage','1').click();check('翻页余2行及原状态不变',q.locator('.bt-datasets tbody tr').count()==2 and '31–32 / 32' in q.locator('.bt-dataset-foot').inner_text() and state()==old)
    go('ETH');check('其他币种没有数据泄漏和页码串用',q.locator('.bt-datasets .empty-state').is_visible() and 'TEST-D-' not in q.locator('#main').inner_text());go();check('同交易对页码保留','31–32 / 32' in q.locator('.bt-dataset-foot').inner_text());act('datasetPage','0').click()
    for w,h in [(1280,720),(390,680)]:
        q.set_viewport_size({'width':w,'height':h});q.wait_for_timeout(300)
        check(f'{w}×{h} 无全页横向溢出',q.evaluate('document.documentElement.scrollWidth===document.documentElement.clientWidth&&document.querySelector("#main").scrollWidth===document.querySelector("#main").clientWidth'))
        if w==390:
            check('窄屏列表局部横向滚动',q.locator('.bt-datasets .table-wrap').evaluate('(e)=>e.scrollWidth>e.clientWidth'));act('newDataset').click();check('窄屏创建表单确认/取消底栏可见',q.locator('#confirmOp').is_visible() and q.locator('#cancelOp').is_visible() and q.locator('#modal>.modalfoot').bounding_box()['y']+q.locator('#modal>.modalfoot').bounding_box()['height']<=h);q.locator('#cancelOp').click();act('datasetDetail',id).click();check('窄屏详情可见且关闭按钮可达',q.locator('#infoClose').is_visible());q.locator('#infoClose').click()
    if a.baseline:
        q.set_viewport_size({'width':1440,'height':900});base=b.new_page(viewport={'width':1440,'height':900});base.goto("about:blank?scenario=default",wait_until="load");base.set_content(a.baseline.read_text(encoding='utf-8'));q.evaluate("enterScenario('default')")
        # Recreate clean original state in a new page, no persisted fixture modifications.
        comp=b.new_page(viewport={'width':1440,'height':900});comp.goto("about:blank?scenario=default",wait_until="load");comp.set_content(html)
        for t in ['回测结果','回测任务']:
            for x in (base,comp):x.evaluate('(t)=>{view.sym="BTC";view.page="backtest";view.tab=t;draw()}',t)
            if t=='回测任务':
                keys=lambda pg:pg.locator('#main [data-action=btConfig],#main [data-action=resultSelect],#main [data-action=reuseTask]').evaluate_all('(els)=>els.map(e=>[e.dataset.action,e.dataset.id]).sort()')
                check('UX05-A 原任务固定配置、结果及重建入口身份保持',keys(base)==keys(comp) and base.evaluate('JSON.stringify(p().tasks)')==comp.evaluate('JSON.stringify(p().tasks)'))
            elif t=='回测结果':
                keys=lambda pg:pg.locator('#main [data-action=btConfig],#main [data-action=resultSelect],#main [data-action=reuseTask]').evaluate_all('(els)=>els.map(e=>[e.dataset.action,e.dataset.id]).sort()')
                check('UX05-A 原结果、原曲线点与操作身份保持',keys(base)==keys(comp) and base.evaluate('JSON.stringify(p().tasks)')==comp.evaluate('JSON.stringify(p().tasks)') and base.locator('.chartbox polyline').get_attribute('points')==comp.locator('.chartbox polyline').get_attribute('points') and comparison_rows(base)==comparison_rows(comp))
            else:check('UX05-A 未调整区域 DOM 保持：'+t,base.locator('#main').inner_html()==comp.locator('#main').inner_html())
        base.close();comp.close()
    check('无脚本异常',not report['pageerrors']);check('无外部网络请求',not report['external_requests']);b.close()
 report['status']='PASS'
finally:
 report['count']=len(report['checks'])
 if a.report:a.report.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
 print(json.dumps(report,ensure_ascii=False,indent=2))
