// UX06-C: Shadow-only funding/configuration presentation; transition() remains the original authority.
const shadowFundKinds=Object.freeze({
 add:{label:'增加虚拟本金',route:'虚拟注入 → 本周期本金',limit:'虚拟增资',description:'独立虚拟注入；原合成模型未设固定增资额度，不取用公共账户。'},
 remove:{label:'减少虚拟本金',route:'本周期本金 → 虚拟退出',limit:'可周转本金',description:'只减少已扣原买单预占的可周转本金。'},
 profit:{label:'减少留存现金盈利',route:'本周期留存盈利 → 虚拟退出',limit:'留存现金盈利',description:'只退出留存现金盈利，不转为可周转本金，不进入公共账户。'}
});
function shadowStartedButton(r,label,action,id='',cls=''){
 const b=btn(label,action,id,cls);
 return r.started?b:b.replace('<button type="button"','<button type="button" disabled title="请先完成独立首次启动"');
}
function shadowFundLimit(r,kind){return kind==='add'?'按本次输入':portfolioFundMoney(kind==='remove'?available(r):kind==='profit'?r.profit:null);}
function shadowFundPage(p,r){
 const scope=JSON.stringify([scenarioId,p.symbol,r.purpose,r.id]);
 if(view.shadowFunds?.scope!==scope)view.shadowFunds={scope,page:0};
 const v=view.shadowFunds;v.page=clamp(v.page,0,Math.max(0,Math.ceil(r.flows.length/30)-1));return v;
}
function selectShadowFundPage(id){
 const pair=p(),run=pair?.shadow;need(view.page==='shadow'&&view.tab==='虚拟资金'&&run&&['prev','next'].includes(id),'请选择本模拟周期资金记录');
 const v=shadowFundPage(pair,run);v.page=clamp(v.page+(id==='next'?1:-1),0,Math.max(0,Math.ceil(run.flows.length/30)-1));draw(true);
}
function shadowFundsPanel(p,r){
 const page=shadowFundPage(p,r).page,count=r.flows.length,last=Math.max(1,Math.ceil(count/30));
 const rows=r.flows.slice(page*30,page*30+30).map(x=>{
  const k=Object.hasOwn(shadowFundKinds,x.kind)?shadowFundKinds[x.kind]:null,valid=typeof x.amount==='number'&&Number.isFinite(x.amount)&&x.amount>0;
  return [esc(x.at||'时间待核'),esc(k?.label||'类别待核'),esc(k?.route||'流向待核'),`<span class="fund-flow-number ${k&&valid&&x.kind==='add'?'cyan':''}">${esc(k&&valid?(x.kind==='add'?'+':'−')+portfolioFundMoney(x.amount):'—')}</span>${!k&&valid?small('原记录 '+portfolioFundMoney(x.amount)):''}`];
 });
 const controls=Object.entries(shadowFundKinds).map(([k,v])=>`<div class="shadow-fund-kind"><div><small>${esc(v.limit)}</small><strong>${esc(shadowFundLimit(r,k))}</strong></div>${shadowStartedButton(r,v.label,'fund',k,k==='add'?'primary':'')}</div>`).join('');
 const paging=last>1?`<div class="shadow-fund-paging"><small>第 ${page+1} / ${last} 页 · 每页30笔</small><div class="actions"><button type="button" class="btn small" data-action="shadowFundPage" data-id="prev" ${page===0?'disabled':''}>上一页</button><button type="button" class="btn small" data-action="shadowFundPage" data-id="next" ${page+1>=last?'disabled':''}>下一页</button></div></div>`:'';
 return `<section class="section portfolio-funds shadow-funds"><div class="section-title"><h2>虚拟资金调整</h2><small>独立虚拟资金 · 非交易收益</small></div>${!r.started?'<p class="note shadow-fund-gate">尚未首次启动；增减虚拟资金及未来配置在首次启动后办理。</p>':''}<div class="shadow-fund-kinds">${controls}</div><div class="fund-flow-head"><h2>资金变动记录</h2><small>${count} 笔 · 当前模拟周期</small></div><div class="fund-flow-table">${table(['时间','变动类别','资金流向','本周期资金变动'],rows,'暂无资金变动记录')}</div>${paging}<p class="note">虚拟资金流不属于交易净收益；不连接公共账户，不改变原买单占用、已有订单或历史经济事实。</p></section>`;
}
function shadowSettingsPanel(p,r){
 const snap=STR.tryRunSnapshot(p,'shadow',r),used=capacity(r),known=displayPriceKnown(p),drawdown=known?dd(p,r):null;
 const val=(n,unit='')=>typeof n==='number'&&Number.isFinite(n)?String(n)+unit:'—';
 const fixed=`<div class="portfolio-config-application"><div class="portfolio-config-source"><small>当前固定策略</small><strong>${esc(snap?.name||'原快照待核')}</strong>${snap?link(snap.id,'snapshotDetail',STR.snapshotKey(p,snap)):`<span class="warn">${esc(r.snapshot||'未记录')} · 待核</span>`}</div>${portfolioConfigFact('正式评估间隔',STR.scheduleLabel(r),'固定计划，不从旧源补值')}${portfolioConfigFact('调度锚点',r.schedule?.anchorAt||(!r.started?'未记录 / 待启动':'未记录 · 待核'))}</div><div class="portfolio-config-grid shadow-fixed-money">${portfolioConfigFact('初始虚拟本金',amount(r.initialCapital),'原初始化值')}${portfolioConfigFact('固定模拟买费率',val(r.buyFee,'%'),'原记录 · 不可运行中修改')}${portfolioConfigFact('固定模拟卖费率',val(r.sellFee,'%'),'原记录 · 不可运行中修改')}</div>`;
 const future=`<div class="portfolio-config-grid">${portfolioConfigFact('未来买入预算 B',amount(r.budget),'不改原预算及订单')}${portfolioConfigFact('容量占用 / 目标',val(used)+' / '+val(r.target),'仅账面容量统计')}${portfolioConfigFact('NAV 回撤阈值（原演示）',val(r.risk,'%'),'当前回撤 '+percent(drawdown))}</div>${used>r.target?notice('当前责任超过目标容量；不自动平仓、撤单或释放原占用。'):''}`;
 const lifecycle=`<div class="portfolio-config-grid portfolio-cycle-facts">${portfolioConfigFact('初始化时点',r.created||'未记录')}${portfolioConfigFact('首次启动时点',r.started||'尚未首次启动')}${portfolioConfigFact('当前恢复责任',r.recovery?'待本人恢复':'无预置待恢复责任')}</div><div class="portfolio-cycle-end"><div><b>结束当前模拟周期</b><small>原本地模型收尾未结模拟订单并冻结终态；不强制平仓，不交接真实账户资产。</small></div>${btn('结束周期','end','','danger small')}</div>`;
 return `<div class="portfolio-configuration shadow-configuration"><section class="section"><div class="section-title"><h2>固定策略与初始化条件</h2></div>${fixed}</section><section class="section"><div class="section-title"><h2>未来资金与风险配置</h2></div>${future}</section>${section('周期管理',lifecycle)}<p class="note portfolio-config-note">固定评估计划及费率保持。已启动的应用须按原规则暂停并确认；回撤阈值保留原演示字段，不代表新增正式运行中编辑权限。模拟重启及预置风险操作在演示工具中办理。</p></div>`;
}
function shadowCycleOperation(pair,run,title,body,action,ctx={}){
 need(view.page==='shadow'&&pair&&run?.purpose==='shadow','请选择准确的模拟周期');
 const sym=pair.symbol,runId=run.id,scene=scenarioId,source=JSON.stringify(state);
 const identity=`<div class="wide fund-form-identity"><div><small>${esc(symName(pair))} · SHADOW 模拟盘</small><strong class="mono">${esc(runId)}</strong></div>${pill('独立虚拟资金')}</div>`;
 const form=operation(title,identity+body,action,a=>{
  need(scenarioId===scene&&view.sym===sym&&view.page==='shadow'&&purpose()==='shadow'&&state.pairs[sym]?.shadow?.id===runId&&JSON.stringify(state)===source,'原模拟周期或操作依据已变化，请关闭后重新预览。');
  return ctx.map?ctx.map(a):a;
 },{sym,purpose:'shadow',preview:ctx.preview,after:result=>{if(ctx.after)ctx.after(result);result.message+=` · ${stored?'本地已保存':'本窗口临时进度，保存受限'}`;}});
 modal.classList.add(action==='fund'?'portfolio-fund-dialog':'portfolio-cycle-dialog');return form;
}
function showShadowFund(pair,run,kind){
 need(run?.started,'请先完成独立首次启动');need(Object.hasOwn(shadowFundKinds,kind),'资金调整类别待核');
 const sym=pair.symbol,runId=run.id,original=CP(run);
 const basis=k=>{const v=shadowFundKinds[k];return `<div class="fund-form-basis-head"><small>${esc(v.limit)}（打开时）</small><strong>${esc(shadowFundLimit(original,k))}</strong></div><div class="fund-form-route">${esc(v.route)}</div><p class="note">${esc(v.description)}</p>`;};
 const fmtNav=(pair,r)=>displayPriceKnown(pair)&&Number.isFinite(nav(pair,r))?fmt(nav(pair,r),4):'—';
 let lastArgs=null;
 const form=shadowCycleOperation(pair,run,'虚拟资金调整',sel('kind','调整类别',Object.entries(shadowFundKinds).map(([k,v])=>[k,v.label]),kind)+n('amount','金额 USDT','')+`<div class="wide fund-form-basis" id="fundFormBasis">${basis(kind)}</div>`,'fund',{
  map:a=>{need(Object.hasOwn(shadowFundKinds,a.kind),'资金调整类别待核');lastArgs=a;return a;},
  preview:(a,before,after)=>{
   const b=before.pairs[sym].shadow,c=after.pairs[sym].shadow;
   return `<div class="fund-impact-title"><span>${esc(shadowFundKinds[a.kind].route)}</span><strong>${esc(portfolioFundMoney(Number(a.amount)))}</strong></div>`+portfolioCycleCompare('本模拟周期',[
    ['当前虚拟本金',portfolioFundMoney(b.capital),portfolioFundMoney(c.capital)],['本金现金',portfolioFundMoney(b.cash),portfolioFundMoney(c.cash)],['可周转本金',portfolioFundMoney(available(b)),portfolioFundMoney(available(c))],['留存现金盈利',portfolioFundMoney(b.profit),portfolioFundMoney(c.profit)],['单位净值（预置）',fmtNav(before.pairs[sym],b),fmtNav(after.pairs[sym],c)]])+note('原买单预占 '+portfolioFundMoney(reserved(b))+' 保持；原订单、预算、完整交易净收益及风险设置不变。公共账户及 REAL 不受影响。'+(!displayPriceKnown(before.pairs[sym])?' 当前行情待核，NAV 不展示；原合成模型预览不证明正式资金资格。':''));
  },after:result=>{if(view.tab==='虚拟资金')shadowFundPage(p(),r()).page=0;result.message=`${runId} · ${shadowFundKinds[lastArgs.kind].label} ${portfolioFundMoney(Number(lastArgs.amount))}；非交易收益`;}
 });
 const update=()=>{const k=form.elements.kind.value;if(Object.hasOwn(shadowFundKinds,k))$('#fundFormBasis').innerHTML=basis(k);};
 form.elements.kind.addEventListener('input',update);form.elements.kind.addEventListener('change',()=>{form.oninput?.();update();});
}
function showShadowSettings(pair,run){
 need(run?.started,'请先完成独立首次启动');
 const sym=pair.symbol;
 const body=n('budget','未来固定预算 B（USDT）',run.budget)+n('target','目标逻辑买入容量',run.target)+n('risk','NAV 回撤阈值 %（原演示）',run.risk)+`<div class="wide portfolio-cycle-note">当前容量占用 ${esc(capacity(run))}。仅修改未来配置，保留原初始化本金、模拟费率、评估计划、原订单、原持仓和已锁存限制；不自动恢复。回撤阈值仅为原演示可编辑字段。</div>`;
 shadowCycleOperation(pair,run,'未来资金与风险配置',body,'settings',{preview:(a,before,after)=>{
  const b=before.pairs[sym].shadow,c=after.pairs[sym].shadow;
  return portfolioCycleCompare('未来配置',[['未来预算 B',amount(b.budget),amount(c.budget)],['目标容量',String(b.target),String(c.target)],['回撤阈值',b.risk+'%',c.risk+'%']])+note('原容量占用 '+capacity(b)+' 保持，固定费率、原计划和原订单不变。'+(capacity(b)>c.target?' 新目标低于当前占用，不强平、撤单或释放既有责任。':''));
 }});
}
