// UX06-A: Shadow workspace presentation only. Reuse the existing REAL layout primitives,
// original model projections, same-scope detail/action handlers and five Shadow tabs.
function shadowHeading(p,r,history=false,tab=''){
 const actions=r&&!history?btn('应用策略','apply','','ghost')+shadowStartedButton(r,'资金设置','settings','','ghost')+(tab==='虚拟资金'?'':shadowStartedButton(r,'调整虚拟资金','fund','add','primary')):'';
 return `<header class="page-heading strategy-head portfolio-head shadow-head"><div class="strategy-head-title"><h1>实时模拟</h1><span class="strategy-symbol">${esc(symName(p))}</span><span class="shadow-purpose">模拟盘 · 独立虚拟资金</span></div>${actions?`<div class="heading-actions actions">${actions}</div>`:''}</header>`;
}
function shadowOverview(p,r,known){
 return `<div class="portfolio-overview shadow-overview">${metric('当前虚拟权益',fmt(known?equity(p,r):null),'USDT',known?'独立模拟资产':'行情待核 · 当前估值不可用')}${metric('可周转本金',fmt(available(r)),'USDT','已扣买单预占')}${metric('完整已实现净收益',signed(r.pnl),'USDT','完整费用价值（预置）',tone(r.pnl))}${metric('留存现金盈利',fmt(r.profit),'USDT','不可自动复投')}</div><div class="portfolio-cashline"><span>当前本金现金 <b>${amount(r.cash)}</b></span><span>实际买单预占 <b>${amount(reserved(r))}</b></span></div>`;
}
function shadowHoldingSummary(r){
 const open=r.orders.filter(active),unknown=open.filter(o=>o.status==='结果未知').length;
 return `<div class="portfolio-holdings-head shadow-holdings-head"><div class="portfolio-holdings-count"><strong>${holdings(r).length}</strong><span> 份当前持仓</span></div><div class="portfolio-holdings-meta"><span>剩余完整成本 <b>${amount(sum(holdings(r),x=>x.econ))}</b></span><span>模拟费率（买 / 卖） <b>${esc(r.buyFee==null?'—':r.buyFee+'%')} / ${esc(r.sellFee==null?'—':r.sellFee+'%')}</b></span></div><div class="shadow-order-jump"><span><b>${open.length}</b> 笔未完${unknown?` <span class="warn">· ${unknown} 待核</span>`:''}</span>${link('查看未完委托','tab','模拟订单')}</div></div>`;
}
function renderShadow(s,p,r,t,view){
 const history=t==='历史周期',title=shadowHeading(p,r,history,t),navTabs=tabs(r?tabsBy.shadow:['当前持仓','历史周期'],history?'历史周期':r?t:'当前持仓');
 if(history)return `<div class="portfolio-workspace shadow-workspace shadow-history">${title}${navTabs}${shadowHistoryWorkspace(p)}</div>`;
 if(!r){view.printing=false;view.shadowPrintScope=null;return `<div class="portfolio-workspace shadow-workspace shadow-no-cycle">${title}${navTabs}${empty('尚未初始化模拟周期','每个交易对最多一个未可靠结束的模拟周期。独立于实盘，不使用真实本金、API 或公共 BNB。',btn('初始化周期','init','','primary','plus'))}</div>`;}
 const known=displayPriceKnown(p),body=t==='虚拟资金'?shadowFundsPanel(p,r)+shadowSettingsPanel(p,r):t==='实时判断'?shadowPrintWorkspace(p,r,view):t==='模拟订单'?shadowOrderWorkspace(p,r):shadowHoldingSummary(r)+portfolioShareTable(p,r);
 return `<div class="portfolio-workspace shadow-workspace">${title}${shadowRunControl(s,p,r)}${shadowOverview(p,r,known)}${portfolioContext(p,r,known)}${known?'':notice('持仓、成本与已实现收益仍可查；依赖现价的估值、NAV 与正式退出依据显示未知。')}${navTabs}${body}</div>`;
}

// UX06-B: presentation-only order views within the existing Shadow tab.
// Current, history and Fill summaries reuse the same scoped read-only Trading projections.
const SHADOW_ORDER_VIEWS=['当前订单','历史订单','成交与费用'];
function shadowOrderView(p,r){
 const scope=JSON.stringify([scenarioId,p.symbol,'shadow',r.id]);
 if(view.shadowOrders?.scope!==scope)view.shadowOrders={scope,mode:'当前订单'};
 return view.shadowOrders;
}
function shadowOrderWorkspace(p,r){
 const selected=shadowOrderView(p,r).mode,live=r.orders.filter(active),unknown=live.filter(o=>o.status==='结果未知').length;
 const counts=[live.length,r.orders.length-live.length,r.orders.filter(o=>typeof o.filled==='number'&&Number.isFinite(o.filled)&&o.filled>0).length];
 const controls=SHADOW_ORDER_VIEWS.map((label,i)=>`<button type="button" class="shadow-order-mode ${selected===label?'selected':''}" data-action="shadowOrderView" data-id="${esc(label)}" aria-pressed="${selected===label}">${esc(label)} <span>${counts[i]}</span></button>`).join('');
 const body=selected==='历史订单'?historyRealOrderTable(p,r):selected==='成交与费用'?fillRealOrderTable(p,r):currentRealOrderTable(p,r);
 return `<div class="shadow-orders"><div class="shadow-order-toolbar"><div role="group" aria-label="模拟订单查询范围" class="shadow-order-modes">${controls}</div>${unknown?`<span class="warn shadow-order-unknown">${unknown} 笔结果待核 · 原占用保持</span>`:''}</div>${body}<p class="note shadow-order-evidence">仅本周期已有合成记录。原部分成交和费用按夹具原样展示；正式模拟买费扣基础资产、卖费扣 USDT，不使用 BNB，本夹具不证明正式模型。原限价不等于逐笔成交价。</p></div>`;
}
function selectShadowOrderView(id){
 need(view.page==='shadow'&&view.tab==='模拟订单'&&p()?.shadow&&SHADOW_ORDER_VIEWS.includes(id),'请选择本模拟周期订单查询范围');
 shadowOrderView(p(),p().shadow).mode=id;draw(true);
 document.querySelector('.shadow-order-mode[aria-pressed="true"]')?.focus({preventScroll:true});
}
