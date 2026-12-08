// UX06-E: Shadow-only projections; no new event generation or historical data authority.
function shadowPrintScope(p,r){return JSON.stringify([scenarioId,p.symbol,'shadow',r.id]);}
function shadowPrintRestriction(p,r){
 return !r.started?'尚未首次启动':r.recovery?'新自动判断待本人恢复':r.phase!=='运行中'?'当前未运行':p.market!=='正常'?'行情待核':'';
}
function shadowPrintWorkspace(p,r,v){
 const scope=shadowPrintScope(p,r);if(v.shadowPrintScope!==scope){v.printing=false;v.shadowPrintScope=scope;}
 const reason=shadowPrintRestriction(p,r),count=r.events.length,shown=Math.min(120,count);
 return `<section class="portfolio-print shadow-print" aria-label="本模拟周期实时判断">${marketPrintPanel(p,r,v,{scope,purpose:'SHADOW',reason})}${v.printing?`<div class="shadow-print-status"><small>${esc(r.id)} · ${shown} 条 / 最近120条</small>${reason?`<small class="warn">${esc(reason)} · 仅查看原记录</small>`:'<small>预置观察 · 不执行正式算法</small>'}</div><p class="note">仅本周期已有临时模拟观察，刷新只推进原合法预置观察；不重建遗漏判断、不触发实际交易。${count>120?'超出显示上限的旧记录不在此展示。':''}</p>`:''}</section>`;
}
function checkShadowPrintTarget(pair,run,id,refresh=false){
 need(view.page==='shadow'&&view.tab==='实时判断'&&run&&id===shadowPrintScope(pair,run)&&view.shadowPrintScope===id,'原模拟周期或实时判断入口已变化，请重新打开。');
 if(refresh)need(view.printing&&!shadowPrintRestriction(pair,run),'当前没有合法新正式观察');
}
// Keep the visible block through bounded FIFO eviction when it still exists.
// There are no stable event IDs in the original mock: match overlapping recorded text,
// not invented identities. If the visible block was evicted, fall back to the first available block.
function captureShadowPrintPosition(log,follow){
 if(!log?.dataset.shadowScope||follow)return null;
 const rows=[...log.querySelectorAll('.line')],top=log.getBoundingClientRect().top;
 const index=rows.findIndex(x=>x.getBoundingClientRect().bottom>top+1);
 return index<0?null:{scope:log.dataset.shadowScope,rows:rows.map(x=>x.textContent),index,offset:rows[index].getBoundingClientRect().top-top};
}
function restoreShadowPrintPosition(log,saved){
 if(!saved||log?.dataset.shadowScope!==saved.scope)return;
 const rows=[...log.querySelectorAll('.line')],next=rows.map(x=>x.textContent),old=saved.rows;
 let overlap=Math.min(old.length,next.length);
 while(overlap>0&&!old.slice(-overlap).every((x,i)=>x===next[i]))overlap--;
 const i=saved.index-(old.length-overlap);
 if(!overlap||i<0||!rows[i]){log.scrollTop=0;return;}
 log.scrollTop+=rows[i].getBoundingClientRect().top-log.getBoundingClientRect().top-saved.offset;
}
const SHADOW_HISTORY_PAGE_SIZE=30;
function shadowHistoryNumber(v){return typeof v==='number'&&Number.isFinite(v);}
function shadowHistoryMoney(v){return shadowHistoryNumber(v)?amount(v):'—';}
function shadowHistoryPercent(v){return shadowHistoryNumber(v)?percent(v):'—';}
function shadowHistoryTone(v){return shadowHistoryNumber(v)&&v!==0?tone(v):'';}
function shadowHistoryPnl(v){return shadowHistoryNumber(v)?`<span class="${shadowHistoryTone(v)}">${signed(v)} U</span>`:'—';}
function shadowHistoryStarted(h){return h.started===null?'未启动':typeof h.started==='string'&&h.started.trim()?h.started:'未记录 · 待核';}
function shadowHistoryTime(v){return typeof v==='string'&&v.trim()?v:'未记录 · 待核';}
function shadowHistoryQty(v,sym){return shadowHistoryNumber(v)?quantity(v)+' '+sym:'—';}
function shadowHistoryReturn(h){return shadowHistoryNumber(h.nav)?shadowHistoryPercent(h.nav-1):'—';}
function shadowHistoryView(p){
 const scope=JSON.stringify([scenarioId,p.symbol,'shadow-history']);if(view.shadowHistory?.scope!==scope)view.shadowHistory={scope,page:0};
 const v=view.shadowHistory;v.page=clamp(v.page,0,Math.max(0,Math.ceil(p.simHistory.length/SHADOW_HISTORY_PAGE_SIZE)-1));return v;
}
function shadowHistoryWorkspace(p){
 const v=shadowHistoryView(p),n=p.simHistory.length,pages=Math.max(1,Math.ceil(n/SHADOW_HISTORY_PAGE_SIZE));
 const rows=p.simHistory.slice(v.page*SHADOW_HISTORY_PAGE_SIZE,(v.page+1)*SHADOW_HISTORY_PAGE_SIZE).map(h=>[
  `<b>${esc(h.id)}</b>`,esc(shadowHistoryTime(h.at)),esc(shadowHistoryMoney(h.equity)),shadowHistoryPnl(h.pnl),`<span class="${shadowHistoryTone(shadowHistoryNumber(h.nav)?h.nav-1:null)}">${esc(shadowHistoryReturn(h))}</span>`,esc(shadowHistoryPercent(h.dd)),esc(shadowHistoryQty(h.qty,p.symbol)),pill(h.summaryDeleted?'摘要已删':h.cleaned?'明细已清理':'冻结摘要'),h.summaryDeleted?'—':link('查看摘要','historyDetail',p.symbol+'|shadow|'+h.id)
 ]);
 const paging=pages>1?`<div class="shadow-history-paging"><small>第 ${v.page+1} / ${pages} 页 · 每页30项</small><div class="actions"><button class="btn small" type="button" data-action="shadowHistoryPage" data-id="prev" ${v.page===0?'disabled':''}>上一页</button><button class="btn small" type="button" data-action="shadowHistoryPage" data-id="next" ${v.page===pages-1?'disabled':''}>下一页</button></div></div>`:'';
 return `<div class="shadow-history-head"><div><h2>历史模拟周期</h2><small>冻结终态 · 不随当前价格重新计算</small></div><small>${n} 个周期 · ${esc(symName(p))}</small></div><div class="shadow-history-table">${table(['原模拟周期','结束时点','期末权益（预置）','完整净收益','NAV 收益','最大回撤','剩余资产','状态','操作'],rows,'暂无已结束模拟周期')}</div>${paging}${n?'<p class="note shadow-history-note">仅展示原冻结记录；旧摘要可能缺少启动、成本或估值来源。无历史删除或恢复入口，不代表正式可靠结束。</p>':''}`;
}
function selectShadowHistoryPage(id){const pair=p();need(view.page==='shadow'&&view.tab==='历史周期'&&pair&&['prev','next'].includes(id),'请选择本交易对历史模拟周期');const v=shadowHistoryView(pair);v.page=clamp(v.page+(id==='next'?1:-1),0,Math.max(0,Math.ceil(pair.simHistory.length/SHADOW_HISTORY_PAGE_SIZE)-1));draw(true);}
function showShadowHistoryDetail(z,id){
 const pair=state.pairs[z];need(view.page==='shadow'&&view.tab==='历史周期'&&view.sym===z&&pair,'仅可查看本交易对历史模拟周期');
 const matches=pair.simHistory.filter(x=>x.id===id);need(matches.length===1&&!matches[0].summaryDeleted,'原历史摘要不存在或身份待核');const h=matches[0];
 const count=k=>Array.isArray(h[k])?h[k].length+' 项原记录':'未记录 · 待核';
 const missing=['created','started','marketValue','econ','cashCost'].some(k=>!Object.hasOwn(h,k));
 const pnl=shadowHistoryNumber(h.pnl)?signed(h.pnl):'—';
 info('冻结模拟周期 · '+id,`<div class="shadow-history-detail"><div class="fund-form-identity"><div><small>${esc(symName(pair))} · SHADOW 模拟盘</small><strong class="mono">${esc(id)}</strong></div>${pill('冻结摘要 · 只读')}</div>${metrics([['期末虚拟权益（预置）',shadowHistoryNumber(h.equity)?fmt(h.equity):'—','USDT'],['完整已实现净收益',pnl,'USDT','',shadowHistoryTone(h.pnl)],['NAV 收益',shadowHistoryReturn(h),'','',shadowHistoryTone(shadowHistoryNumber(h.nav)?h.nav-1:null)],['最大回撤',shadowHistoryPercent(h.dd)]],4,true)}<div class="shadow-history-detail-grid">${section('原周期与虚拟资金',kv([['初始化时点',shadowHistoryTime(h.created)],['首次启动',shadowHistoryStarted(h)],['结束时点（预置）',shadowHistoryTime(h.at)],['初始虚拟本金',shadowHistoryMoney(h.initialCapital)],['结束时虚拟本金',shadowHistoryMoney(h.capital)],['留存现金盈利',shadowHistoryMoney(h.profit)]]))}${section('剩余资产与原冻结依据',kv([['剩余基础资产',shadowHistoryQty(h.qty,z)],['剩余现金成本',shadowHistoryMoney(h.cashCost)],['剩余完整成本',shadowHistoryMoney(h.econ)],['结束时资产估值（预置）',shadowHistoryMoney(h.marketValue)],['原 NAV',shadowHistoryNumber(h.nav)?fmt(h.nav,4):'—'],['明细状态',h.cleaned?'已清理（原记录）':'原记录保留']]))}</div>${section('原归档记录',`<div class="shadow-history-records"><span>持仓 <b>${esc(count('positions'))}</b></span><span>订单 <b>${esc(count('orders'))}</b></span><span>关键记录 <b>${esc(count('records'))}</b></span></div><p class="note">计数仅反映原归档数组，不证明完整归档、零成交或正式留存；不从现有周期或源策略补建。</p>`)}${missing?notice('旧摘要存在缺证字段；未记录项显示待核或 —，不将缺失启动时点判定为未启动。',true):''}<p class="note">全部为原冻结合成记录，未保存独立可信估值证明；不以当前价格重算，不强平、不交接公共资产，不提供历史删除或复活。</p></div>`,true);
 modal.classList.add('shadow-history-dialog');
}
