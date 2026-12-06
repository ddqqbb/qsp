// UX04-C: the existing shared read-only share detail, without a second economic model.
const shareDetailKnown=n=>typeof n==='number'&&Number.isFinite(n)&&n>=0;
function shareDetailMoney(n){return shareDetailKnown(n)?fmt(n)+' USDT':'—';}
function shareDetailParam(n,unit){
 const value=typeof n==='number'&&Number.isFinite(n)?String(n):typeof n==='string'&&/^[0-9]+(?:\.[0-9]+)?$/.test(n)?n:'';
 return value&&Number.isFinite(Number(value))&&Number(value)>0&&['USDT','PERCENT','%'].includes(unit)?value+(unit==='USDT'?' USDT':'%'):'待核';
}
function shareDetailSnapshot(p,r,id){return typeof id==='string'&&id?STR.tryRunSnapshot(p,r.purpose,r,id):null;}
function shareDetailReferences(p,r,x){
 const one=(label,id)=>{const snap=shareDetailSnapshot(p,r,id);return `<div class="share-detail-reference"><div><small>${esc(label)}</small><strong>${esc(snap?.name||id||'未记录')}</strong>${snap?`<span class="mono share-detail-ref-id">${esc(snap.id)}</span>`:'<span class="warn">原固定快照待核</span>'}</div>${snap?btn('快照详情','snapshotDetail',STR.snapshotKey(p,snap),'small','external'):''}</div>`;};
 return x.buySnap&&x.buySnap===x.sellSnap?one('原买入快照 / 当前卖出快照',x.buySnap):one('原买入快照',x.buySnap)+one('当前卖出快照',x.sellSnap);
}
function shareDetailExit(p,r,x){
 const snap=shareDetailSnapshot(p,r,x.sellSnap),c=snap?.config;
 // Only read known original formats. Legacy values remain legacy; never upgrade or backfill.
 const v4=c?.formatVersion==='strategy-config-r01',legacy=c&&!c.formatVersion;
 const t=v4?c.takeProfit:legacy?c.profit:null,s=v4?c.stopLoss:legacy?c.stop:null;
 const mode=t?.mode;
 const profitMode=mode==='FIXED'?'固定止盈':mode==='TRAILING'?'浮动止盈':'待核';
 let fields=orderDetailField('止盈方式',profitMode,profitMode==='待核'?'warn':'');
 if(mode==='FIXED')fields+=orderDetailField('目标净盈利 T',shareDetailParam(v4?t.target:t.T,t.unit));
 if(mode==='TRAILING'){
  const kind=v4?t.drawdown?.kind:t.draw,value=v4?t.drawdown?.value:kind==='RATE'?t.r:t.D;
  fields+=orderDetailField('激活净盈利 A',shareDetailParam(v4?t.activation:t.A,t.unit))+orderDetailField('最低净盈利 F',shareDetailParam(v4?t.floor:t.F,t.unit))+orderDetailField('回吐设置',kind==='RATE'?'r · '+shareDetailParam(value,'%'):kind==='AMOUNT'?'D · '+shareDetailParam(value,'USDT'):'待核')+orderDetailField('H 峰值（预置）',typeof x.H==='number'&&Number.isFinite(x.H)?fmt(x.H)+' USDT':'未记录');
 }
 const stop=s?.enabled===false?'关闭':s?.enabled===true?shareDetailParam(v4?s.loss:s.S,s.unit):'待核';
 fields+=orderDetailField('独立止损',stop)+orderDetailField('预定止损价',s?.enabled===false?'不适用':s?.enabled===true?'未实现 · 待核':'待核','muted')+orderDetailField('预计退出净盈利','未实现 · 待核','muted');
 return `<div class="share-detail-exit">${fields}</div>${note((legacy?'旧配置版本待核，仅展示原记录。':!v4?'原固定配置缺失或格式待核。':'仅展示原固定参数。')+(mode==='TRAILING'?' H 为预置字段，不是实时触发证明。':'')+' 正式止损价和退出净盈利依赖完整经济、价格与收费情景，演示不推算。')}`;
}
function shareDetailRelated(r,x){return (r.orders||[]).filter(o=>o.position===x.id||o.logicalBuyId===x.id);}
function shareDetailOrderKey(p,r,x,o){return JSON.stringify([scenarioId,p.symbol,r.purpose,r.id,x.id,o.id]);}
function shareDetailOrders(p,r,x){
 const os=shareDetailRelated(r,x),counts=new Map();for(const o of r.orders||[])counts.set(o.id,(counts.get(o.id)||0)+1);
 const rows=os.map(o=>{const q=currentOrderQuantities(o),side=o.side==='买入'?'good':o.side==='卖出'?'bad':'muted',isKnown=typeof o.id==='string'&&o.id&&counts.get(o.id)===1;
  return [isKnown?link(o.id,'shareOrderDetail',shareDetailOrderKey(p,r,x,o))+small(orderDetailText(o.at,'时间未记录')):esc(o.id||'未记录')+small('原订单身份待核'),`<span class="${side}">${esc(orderDetailText(o.side))}</span>`+small(orderDetailText(o.kind,'触发待核'))+(o.position!==x.id?small('原逻辑买入关联'):''),esc(orderDetailUnit(o.price,'USDT')),esc(q.ordered)+small('已记录成交 '+q.filled),orderActionStatus(orderDetailText(o.status)),active(o)?`<span class="${o.status==='结果未知'?'warn':''}">${esc(orderDetailUnit(o.reserve,o.side==='买入'?'USDT':o.side==='卖出'?p.symbol:''))}</span>`:'—'];
 });
 return `<div class="share-detail-order-table">${table(['原订单 / 时间','方向 / 来源','原限价','委托量 · '+p.symbol,'状态','未结原占用'],rows,'暂无已记录关联订单')}</div>${note('仅展示本周期已有明确份额或原逻辑买入关联的订单。未记录关联不等于无原责任；点击订单可查看原成交、费用与快照。')}`;
}
function openShareOrderDetail(pair,run,id){
 let key;try{key=JSON.parse(id);}catch{throw Error('原关联身份待核');}
 need(Array.isArray(key)&&key.length===6&&pair&&run&&key[0]===scenarioId&&key[1]===pair.symbol&&key[2]===run.purpose&&key[3]===run.id,'原持仓周期已变化，请重新进入');
 const shares=run.positions.filter(x=>x.id===key[4]),orders=run.orders.filter(o=>o.id===key[5]);
 need(shares.length===1&&orders.length===1&&shareDetailRelated(run,shares[0]).includes(orders[0]),'原份额或订单关联待核，请重新进入');
 showOrderDetail(pair,run,orders[0].id);
}
function positionDetail(p,r,id){
 need(p&&r,'当前周期不存在');const matches=r.positions.filter(x=>x.id===id);need(matches.length===1,'原持仓不存在或身份待核');const x=matches[0];
 const os=shareDetailRelated(r,x),sells=(r.orders||[]).filter(o=>active(o)&&o.side==='卖出'&&o.position===x.id),reserve=sellReserved(r,x.id),reserveKnown=sells.every(o=>shareDetailKnown(o.reserve))&&shareDetailKnown(reserve),qtyKnown=shareDetailKnown(x.qty),canShow=qtyKnown&&reserveKnown&&reserve<=x.qty+1e-8,free=canShow?rnd(x.qty-reserve):null;
 const unknown=sells.some(o=>o.status==='结果未知'),unknownLink=(r.orders||[]).some(o=>active(o)&&o.status==='结果未知'&&!o.position&&!o.logicalBuyId);
 const priceKnown=displayPriceKnown(p),marketValue=priceKnown&&qtyKnown?x.qty*p.price:null,diff=marketValue!==null&&shareDetailKnown(x.econ)?marketValue-x.econ:null;
 const managed=x.locked===true?pill('人工锁定','warn'):x.locked===false?pill('策略管理','good'):pill('锁状态待核','warn');
 const facts=orderDetailField('账面可卖量',free!==null&&free>=0?orderDetailUnit(free,p.symbol):'—',unknown||!canShow?'warn':'')+orderDetailField(unknown?'原卖单占用 · 待核':'原卖单占用',reserveKnown?orderDetailUnit(reserve,p.symbol):'—',unknown||!reserveKnown?'warn':'')+orderDetailField('剩余现金成本',shareDetailMoney(x.cashCost))+orderDetailField('当前持仓估值',shareDetailMoney(marketValue))+orderDetailField('原 VWAP',shareDetailMoney(x.vwap))+orderDetailField('原固定预算 B',shareDetailMoney(x.budget));
 const issues=[unknown?'结果未知的原卖单占用保持。':'',!canShow?'数量或占用依据待核。':'',unknownLink?'本周期另有未知订单尚无明确份额关联，不能据此确认无影响。':''].filter(Boolean);
 const content=`<div class="share-detail"><div class="share-detail-scope"><div>${pill(r.purpose==='shadow'?'Shadow · 模拟':'REAL · 实盘演示')}<span class="mono">${esc(symName(p))}</span>${managed}</div><span class="mono">${esc(r.id)}</span></div><div class="share-detail-time">原持仓时间 <b>${esc(orderDetailText(x.at,'未记录'))}</b></div>${metrics([['实际剩余数量',qtyKnown?quantity(x.qty):'—',p.symbol],['当前估值差',diff===null?'—':signed(diff),'USDT','未扣未来卖费',tone(diff)],['剩余完整成本',shareDetailKnown(x.econ)?fmt(x.econ):'—','USDT']],3,true)}<div class="share-detail-facts">${facts}</div>${issues.length?notice(issues.join(' ')):''}${note('账面可卖量已扣原卖单占用，不是卖出许可；估值差不是预计退出净盈利。')}${orderDetailSection('固定策略依据',`<div class="share-detail-strategy"><div class="share-detail-snapshots">${shareDetailReferences(p,r,x)}</div><div class="share-detail-parameters">${shareDetailExit(p,r,x)}</div></div>`)}${orderDetailSection('关联订单',shareDetailOrders(p,r,x),`<small>${os.length} 笔已记录关联</small>`)}</div>`;
 info('持仓详情 · '+x.id,content,true);
}
function historyDetail(z,pp,id){let pair=state.pairs[z],x=(pp==='real'?pair.history:pair.simHistory).find(y=>y.id===id);need(x&&!x.summaryDeleted,'摘要不存在');info('冻结结束摘要 · '+id,metrics([['期末权益',fmt(x.equity),'USDT'],['完整已实现净收益',signed(x.pnl),'USDT','',tone(x.pnl)],['NAV 收益',x.nav==null?'—':percent(x.nav-1)],['最大回撤',percent(x.dd)]])+kv([['用途 / 交易对',pp+' / '+z+'/USDT'],['可靠结束时点（预置）',x.at],['首次启动',x.started||'未启动'],['初始本金',amount(x.initialCapital)],['结束时授权本金',amount(x.capital)],['留存现金盈利',amount(x.profit)],['剩余数量',quantity(x.qty)+' '+z],['剩余完整成本',amount(x.econ)],['结束时估值',amount(x.marketValue)],['公共 BNB 累计消耗',pp==='real'?quantity(x.bnb)+' BNB':'不适用'],['BNB 历史费值',pp==='real'?amount(x.bnbValue):'不适用'],['明细状态',x.cleaned?'已清理':'保留']])+notice('冻结时点的虚构摘要；后续遗留核对不重算。',true));}

// UX04-D: original fund transition for both preview and confirmation. No new economic formulas.
function showPortfolioFund(pair,run,kind){
 need(view.page==='portfolio'&&pair&&run?.purpose==='real'&&Object.hasOwn(portfolioFundKinds,kind),'请选择准确的实盘演示周期及资金类别');
 const sym=pair.symbol,runId=run.id,scene=scenarioId,source=JSON.stringify(state),sourceState=CP(state),original=sourceState.pairs[sym].real;
 const descriptions={add:'从公共活动周期可授权资金增加本周期本金。',remove:'只减少已扣原买单占用的可周转本金。',profit:'只退出留存现金盈利；返回公共账户后仍保留原分类，不增加活动周期可授权本金。'};
 const basis=k=>{const v=portfolioFundKinds[k];return `<div class="fund-form-basis-head"><small>${esc(v.limit)}（打开时）</small><strong>${esc(portfolioFundMoney(portfolioFundLimit(sourceState,original,k)))}</strong></div><div class="fund-form-route">${esc(v.route)}</div><p class="note">${esc(descriptions[k])}</p>`;};
 const fmtNav=(p,r)=>displayPriceKnown(p)&&Number.isFinite(nav(p,r))?fmt(nav(p,r),4):'—';
 const preview=(a,before,after)=>{
  const b=before.pairs[sym].real,c=after.pairs[sym].real;
  const row=(label,x,y,format=portfolioFundMoney)=>`<div class="fund-impact-row"><small>${esc(label)}</small><span>${esc(format(x))}</span><span class="fund-impact-arrow" aria-hidden="true">→</span><strong>${esc(format(y))}</strong></div>`;
  return `<div class="fund-impact" aria-label="资金影响对照"><div class="fund-impact-title"><span>${esc(portfolioFundKinds[a.kind].route)}</span><strong>${esc(portfolioFundMoney(Number(a.amount)))}</strong></div><div class="fund-impact-labels"><small>本周期</small><small>调整前</small><span></span><small>预计调整后</small></div>${row('授权本金',b.capital,c.capital)}${row('本金现金',b.cash,c.cash)}${row('可周转本金',available(b),available(c))}${row('留存现金盈利',b.profit,c.profit)}${row('单位净值（预置）',fmtNav(before.pairs[sym],b),fmtNav(after.pairs[sym],c),x=>x)}<div class="fund-impact-labels fund-impact-public"><small>公共账户</small><small>调整前</small><span></span><small>预计调整后</small></div>${row('公共 USDT 余额',before.account.cash,after.account.cash)}${row('活动周期可授权',eligible(before,false),eligible(after,false))}${a.kind==='profit'?row('本周期退出盈利分类',before.account.activeProfit[runId]||0,after.account.activeProfit[runId]||0):''}<p class="note">原买单预占 ${esc(portfolioFundMoney(reserved(b)))} 保持；原订单、预算、完整交易净收益及风险设置不变。${displayPriceKnown(before.pairs[sym])?'':' 当前行情待核，NAV 不展示；本预览仍只是原合成模型结果，不代表真实资金资格。'}</p></div>`;
 };
 let lastArgs=null;
 const form=operation('资金调整',`<div class="wide fund-form-identity"><div><small>${esc(symName(pair))} · REAL 实盘演示</small><strong class="mono">${esc(runId)}</strong></div>${pill('仅本地模拟')}</div>${sel('kind','调整类别',Object.entries(portfolioFundKinds).map(([k,v])=>[k,v.label]),kind)}${n('amount','金额 USDT','')}<div class="wide fund-form-basis" id="fundFormBasis">${basis(kind)}</div>`,'fund',a=>{
  need(scenarioId===scene&&view.sym===sym&&view.page==='portfolio'&&purpose()==='real'&&state.pairs[sym]?.real?.id===runId&&JSON.stringify(state)===source,'原周期或资金依据已变化，请关闭后重新预览。');
  need(Object.hasOwn(portfolioFundKinds,a.kind),'资金调整类别待核');lastArgs=a;return a;
 },{sym,purpose:'real',preview,after:result=>{const v=portfolioFundKinds[lastArgs.kind];result.message=`${runId} · ${v.label} ${portfolioFundMoney(Number(lastArgs.amount))} · ${stored?'本地调整已保存':'本窗口临时进度，保存受限'}；非交易收益`;}});
 modal.classList.add('portfolio-fund-dialog');
 const update=()=>{const k=form.elements.kind.value;if(Object.hasOwn(portfolioFundKinds,k))$('#fundFormBasis').innerHTML=basis(k);};
 form.elements.kind.addEventListener('input',update);form.elements.kind.addEventListener('change',update);
}

// UX04-E: the existing transition remains the only simulated economic/state-changing authority.
function portfolioCycleIdentity(pair,run){return `<div class="wide fund-form-identity"><div><small>${esc(symName(pair))} · REAL 实盘演示</small><strong class="mono">${esc(run?.id||'新独立周期')}</strong></div>${pill('仅本地模拟')}</div>`;}
function portfolioCycleCompare(title,rows){return `<div class="fund-impact"><div class="fund-impact-labels"><small>${esc(title)}</small><small>调整前</small><span></span><small>预计调整后</small></div>${rows.map(([label,before,after])=>`<div class="fund-impact-row"><small>${esc(label)}</small><span>${esc(before)}</span><span class="fund-impact-arrow" aria-hidden="true">→</span><strong>${esc(after)}</strong></div>`).join('')}</div>`;}
function portfolioCycleOperation(pair,run,title,body,action,ctx={}){
 need(view.page==='portfolio'&&pair&&(action==='init'?!run:run?.purpose==='real'),'请选择准确的 REAL 演示周期');
 const sym=pair.symbol,runId=run?.id||null,scene=scenarioId,source=JSON.stringify(state),after=ctx.after;
 const form=operation(title,portfolioCycleIdentity(pair,run)+body,action,a=>{
  need(scenarioId===scene&&view.sym===sym&&view.page==='portfolio'&&purpose()==='real'&&(state.pairs[sym]?.real?.id||null)===runId&&JSON.stringify(state)===source,'原周期或操作依据已变化，请关闭后重新预览。');
  return action==='end'?{}:a;
 },{...ctx,sym,purpose:'real',after:result=>{if(after)after(result);result.message=`${result.message} · ${stored?'本地已保存':'本窗口临时进度，保存受限'}`;}});
 modal.classList.add('portfolio-cycle-dialog');return form;
}
function showPortfolioInit(pair){
 const fields=`<div class="wide portfolio-cycle-source"><small>新周期可授权（打开时）</small><strong>${esc(portfolioFundMoney(eligible(state,true)))}</strong><p class="note">只认领本次本人授权的 USDT；初始基础资产为零，不继承旧订单、旧持仓或旧周期资格。</p></div>${sel('strategy','同交易对已保存源策略',stratOptions(pair))}${n('capital','实际授权本金（虚构 U）',5000)}${n('budget','固定买入预算 B（USDT）',1000)}${n('target','目标逻辑买入容量',5)}${f('interval','正式评估间隔（秒）','15')}<div class="wide portfolio-cycle-note">初始化与首次启动独立；评估间隔只在初始化选择。本地模型初始回撤阈值预置 15%，不代表正式初始化参数合同。</div>`;
 portfolioCycleOperation(pair,null,'初始化实盘演示周期',fields,'init',{preview:(a,before,after)=>{const p=after.pairs[pair.symbol],r=p.real,snap=currentSnap(p,r);return kv([['新周期（预期身份）',r.id],['当前固定策略',snap?.name||'待核'],['正式评估间隔',STR.scheduleLabel(r)],['授权本金',amount(r.capital)],['固定预算 / 目标容量',amount(r.budget)+' / '+r.target],['初始基础资产','0 '+pair.symbol],['初始化后状态',r.phase],['买入 / 卖出','开启 / 开启']])+portfolioCycleCompare('公共资金',[['公共 USDT 余额',amount(before.account.cash),amount(after.account.cash)],['新周期可授权',amount(eligible(before,true)),amount(eligible(after,true))]])+notice('确认只建立待启动周期；仍须独立本人首次启动，不产生订单。',true);},after:()=>{view.tab='当前持仓';}});
}
function showPortfolioSettings(pair,run){
 const body=n('budget','未来固定预算 B（USDT）',run.budget)+n('target','目标逻辑买入容量',run.target)+n('risk','NAV 回撤阈值 %（原演示）',run.risk)+`<div class="wide portfolio-cycle-note">当前容量占用 ${esc(capacity(run))}。保存仅更新未来配置，原订单、原持仓、固定计划、方向及已锁存限制不变；不自动恢复。回撤阈值保留原演示字段，不作为正式运行中编辑授权。</div>`;
 portfolioCycleOperation(pair,run,'未来资金与风险配置',body,'settings',{preview:(a,before,after)=>{const b=before.pairs[pair.symbol].real,c=after.pairs[pair.symbol].real;return portfolioCycleCompare('未来配置',[['未来预算 B',amount(b.budget),amount(c.budget)],['目标容量',String(b.target),String(c.target)],['回撤阈值',b.risk+'%',c.risk+'%']])+note('原容量占用 '+capacity(b)+' 保持，原订单与固定计划不变。'+(capacity(b)>c.target?'新目标低于当前占用，不强平、撤单或释放既有责任。':''));}});
}
function showPortfolioEnd(pair,run){
 const known=displayPriceKnown(pair),os=run.orders.filter(active),qty=sum(holdings(run),x=>x.qty);
 const body=`<div class="wide portfolio-cycle-end-basis">${kv([['当前状态',run.phase],['本金现金 / 留存盈利',amount(run.cash)+' / '+amount(run.profit)],['剩余基础资产',quantity(qty)+' '+pair.symbol],['未清原订单',os.length+' 笔'],['当前权益（预置）',known&&run.started?amount(equity(pair,run)):'不可用 / 未启动']])}</div><div class="wide notice">结束后不恢复本周期。冻结原结束摘要，交还资产和原未清责任；不会自动清仓、撤单或划转。此处是原本地结束模型，不实现正式分阶段结束及可靠事务。</div>`;
 portfolioCycleOperation(pair,run,'结束 实盘 周期',body,'end',{preview:(a,before,after)=>{const p=after.pairs[pair.symbol],h=p.history.find(x=>x.id===run.id),old=p.history.filter(x=>x.id===run.id);need(h&&old.length===1&&!p.real,'原模拟结束结果待核');const added=after.account.legacy.filter(l=>!before.account.legacy.some(x=>x.id===l.id));const value=known&&run.started?amount(h.equity):'不可用 / 未启动';return `<div class="portfolio-end-preview">${kv([['冻结摘要（预期）',h.id],['冻结权益（预置）',value],['完整已实现净收益',run.started?amount(h.pnl):'不适用'],['剩余基础资产交接',quantity(h.qty)+' '+pair.symbol],['新增遗留待办',added.length+' 笔 · 保留原占用'],['活动周期',p.real?'待核':'原周期结束']])}${portfolioCycleCompare('公共账户',[['公共 USDT 余额',amount(before.account.cash),amount(after.account.cash)],['新周期可授权',amount(eligible(before,true)),amount(eligible(after,true))]])}${note('遗留待办独立核对，不因结束自动解除；冻结摘要不随之后的核对重算。'+(!known?' 当前行情待核，原模型仍可能保存预置估值，本预览不将其作为可信权益。':''))}</div>`;},after:()=>{view.tab='当前持仓';view.printing=false;}});
}
