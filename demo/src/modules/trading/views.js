// Demo-only entry: keep synthetic fault injection outside the product order actions.
function unknownSceneOrders(run){return (run?.orders||[]).filter(o=>['未成交','部分成交'].includes(o.status));}
function orderSceneTools(pair,run){if(!pair||!run)return '';const orders=unknownSceneOrders(run),scope=run.purpose==='shadow'?'模拟周期':'实盘演示周期';return section('订单异常情景',`<div class="info-strip"><div class="block"><small>${esc(symName(pair))} · ${scope}</small><strong>${orders.length} 笔可选原订单</strong><small>仅切换选中订单的模拟状态，保留原占用及已成交事实。</small></div>${orders.length?`<div class="actions">${btn('模拟结果未知','orderUnknown','','small')}</div>`:''}</div>`+(!orders.length?note('当前没有可切换的未成交或部分成交订单。') : ''));}
function orderTable(p,r,t){if(t==='关键记录')return table(['时间','类型','实际事件 / 依据'],r.records.map(e=>[esc(e.at),pill(e.kind,e.kind==='风险'?'warn':e.kind==='控制'?'blue':e.kind==='卖出'?'bad':'good'),esc(e.msg)]))+note('关键记录与普通临时打印分离；重启清空临时打印，不删除关键事实。');let list=r.orders.filter(active);return table(['委托 / 原身份','方向 / 触发','委托数量 / 已成交','限价','状态','操作'],list.map(o=>[link(o.id,'orderDetail',o.id)+small(o.at),`<span class="${o.side==='买入'?'good':'bad'}">${esc(o.side)}</span>${small(o.kind)}`,quantity(o.qty)+small('成交 '+quantity(o.filled)),fmt(o.price,p.price<1?4:2),statePill(o.status),`<div class="actions">${o.status==='结果未知'?btn('核查原结果','orderCheck',o.id,'small'):active(o)?btn('单张取消','cancel',o.id,'small'):link('详情','orderDetail',o.id)}</div>`]),'没有符合当前范围的订单')}
// UX03-B / UX06-B: shared read-only current-order projection; no changes to state or permissions.
function currentOrderQuantities(o){
 const validQty=x=>typeof x==='number'&&Number.isFinite(x)&&x>=0;
 const valid=validQty(o.qty)&&o.qty>0&&validQty(o.filled)&&o.filled<=o.qty;
 return {valid,ordered:validQty(o.qty)&&o.qty>0?quantity(o.qty):'—',filled:validQty(o.filled)?quantity(o.filled):'—',remaining:valid?quantity(rnd(o.qty-o.filled,8)):'—',ratio:valid?o.filled/o.qty:null};
}
function currentRealOrderTable(p,r){
 const orders=r.orders.filter(active),unit=esc(p.symbol);
 const rows=orders.map(o=>{
  const unknown=o.status==='结果未知',q=currentOrderQuantities(o),side=o.side==='买入'?'good':o.side==='卖出'?'bad':'muted';
  const ratio=q.ratio===null?'—':q.ratio===0?'0%':q.ratio===1?'100%':q.ratio<.001?'<0.1%':q.ratio>.999?'>99.9%':(q.ratio*100).toFixed(1).replace(/\.0$/,'')+'%';
  const reserve=typeof o.reserve==='number'&&Number.isFinite(o.reserve)&&o.reserve>=0?quantity(o.reserve)+' '+(o.side==='买入'?'USDT':o.side==='卖出'?p.symbol:''):'—';
  const progress=`<div class="trade-fill-line"><span class="trade-number">${esc(q.filled)}</span><span class="trade-fill-percent ${unknown?'warn':q.ratio>0?'good':'muted'}">${esc(ratio)}</span></div><div class="trade-fill-track ${unknown?'is-unknown':''}" aria-hidden="true">${q.ratio===null?'':`<span style="width:${q.ratio*100}%"></span>`}</div>${q.valid?(unknown?small('已记录成交'):''):small('数量待核')}`;
  const remaining=`<span class="trade-number ${unknown?'warn':''}">${esc(q.remaining)}</span>${unknown?small('账面余量 · 待核'):!q.valid?small('数量待核'):''}`;
  return [link(o.id,'orderDetail',o.id)+small(o.at),`<span class="trade-side ${side}">${esc(o.side)}</span>${small(o.kind)}`,`<span class="trade-number">${fmt(o.price,p.price<1?4:2)}</span>`,`<span class="trade-number">${esc(q.ordered)}</span>`,progress,remaining,`<span class="trade-number">${esc(reserve)}</span>${unknown?small('原占用保持'):''}`,(o.status==='部分成交'?pill(o.status,'blue'):statePill(o.status)),`<div class="actions">${unknown?btn('核查原结果','orderCheck',o.id,'small'):btn('单张取消','cancel',o.id,'small')}</div>`];
 });
 return `<div class="trade-current-orders">${table(['委托 / 时间','方向 / 触发','限价 · USDT','委托量 · '+unit,'已成交 · '+unit,'剩余量 · '+unit,'原占用','状态','操作'],rows,'当前没有未结订单')}<div class="trade-list-footer"><span>${orders.length} 笔当前订单</span><span>结果未知时仅显示已记录成交，账面余量待核，原占用不释放。</span></div></div>`;
}
// UX03-C / UX06-B: bounded read-only history of the exact REAL or Shadow cycle.
const TRADE_HISTORY_PAGE_SIZE=30;
function historyFilterState(p,r){
 const shadow=r.purpose==='shadow',key=shadow?'shadowHistory':'tradeHistory',scope=JSON.stringify(shadow?[scenarioId,p.symbol,'shadow',r.id]:[scenarioId,p.symbol,r.id]);
 if(view[key]?.scope!==scope)view[key]={scope,side:'',status:'',query:'',page:0,fillPage:0};
 return view[key];
}
function historyOrderTime(o){
 const t=o.at;
 if(typeof t!=='string'||!/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2} [+-]\d{2}:\d{2}$/.test(t))return null;
 const v=Date.parse(t.replace(' ','T').replace(' ',''));return Number.isFinite(v)?v:null;
}
function orderedTradeRows(rows){
 const stamped=rows.map(o=>({o,time:historyOrderTime(o)})),chronological=rows.length>0&&stamped.every(x=>x.time!==null);
 return {chronological,rows:chronological?stamped.sort((a,b)=>b.time-a.time).map(x=>x.o):rows};
}
function historyOrderPage(p,r){
 const f=historyFilterState(p,r),all=r.orders.filter(o=>!active(o)),query=f.query.trim().toLowerCase();
 const statuses=[...new Set(all.map(o=>o.status).filter(x=>typeof x==='string'&&x))];
 let matching=all.filter(o=>(!f.side||o.side===f.side)&&(!f.status||o.status===f.status)&&(!query||[o.id,o.position,o.snap].some(v=>typeof v==='string'&&v.toLowerCase().includes(query))));
 // Legacy records without a reliable full timestamp retain their original sequence.
 const chronological=all.length>0&&all.every(o=>historyOrderTime(o)!==null);
 if(chronological)matching=orderedTradeRows(matching).rows;
 const pages=Math.max(1,Math.ceil(matching.length/TRADE_HISTORY_PAGE_SIZE));
 f.page=Math.max(0,Math.min(Number.isSafeInteger(f.page)?f.page:0,pages-1));
 return {f,all,matching,statuses,chronological,pages,rows:matching.slice(f.page*TRADE_HISTORY_PAGE_SIZE,(f.page+1)*TRADE_HISTORY_PAGE_SIZE)};
}
function historyOrderTable(p,model){
 const unit=esc(p.symbol),rows=model.rows.map(o=>{
  const q=currentOrderQuantities(o),side=o.side==='买入'?'good':o.side==='卖出'?'bad':'muted';
  const price=typeof o.price==='number'&&Number.isFinite(o.price)&&o.price>0?fmt(o.price,p.price<1?4:2):'—';
  const partial=q.valid&&q.ratio>0&&q.ratio<1;
  const ratio=partial?(q.ratio<.001?'<0.1%':q.ratio>.999?'>99.9%':(q.ratio*100).toFixed(1).replace(/\.0$/,'')+'%'):'';
  const fee=typeof o.fee==='string'&&o.fee&&o.fee!=='待成交'?o.fee:'—';
  const status=o.status==='部分成交 · 余量取消'?pill(o.status,'blue'):statePill(o.status||'状态待核');
  return [link(o.id,'orderDetail',o.id)+small(o.at||'时间待核'),`<span class="trade-side ${side}">${esc(o.side||'待核')}</span>${small(o.kind||'触发待核')}`,`<span class="trade-number">${esc(price)}</span>`,`<span class="trade-number">${esc(q.ordered)}</span>`,`<span class="trade-number">${esc(q.filled)}</span>${!q.valid?small('数量待核'):partial?small(ratio+' 成交'):''}`,`<span class="trade-number">${esc(fee)}</span>`,status];
 });
 return table(['委托 / 时间','方向 / 触发','限价 · USDT','委托量 · '+unit,'已成交 · '+unit,'费用（原记录）','状态'],rows,model.all.length?'没有符合筛选条件的历史订单':'当前周期暂无历史订单');
}
function tradePagerButtons(page,pages,prefix,action,label){
 return pages>1?`<button type="button" id="${prefix}Prev" class="btn small" data-action="${action}" data-id="${page-1}" ${page===0?'disabled':''} aria-label="${label}上一页">上一页</button><span>${page+1} / ${pages}</span><button type="button" id="${prefix}Next" class="btn small" data-action="${action}" data-id="${page+1}" ${page===pages-1?'disabled':''} aria-label="${label}下一页">下一页</button>`:'';
}
function historyOrderPager(m){
 const {f,all,matching,pages,chronological}=m,n=matching.length,start=n?f.page*TRADE_HISTORY_PAGE_SIZE+1:0,end=Math.min((f.page+1)*TRADE_HISTORY_PAGE_SIZE,n),filtered=!!(f.side||f.status||f.query);
 return `<div class="trade-history-count"><span role="status" aria-live="polite">${n?`${start}–${end} / ${n} 笔`:'0 笔匹配'}${filtered?` · 共 ${all.length} 笔`:''}</span><span class="trade-history-order" title="${chronological?'按完整原委托时间排序':'原记录时间不完整时不推断年份或时序'}">${chronological?'最新委托在前':'原记录顺序'}</span>${filtered?btn('清除筛选','tradeHistoryClear','','small ghost'):''}</div><div class="trade-history-pager">${tradePagerButtons(f.page,pages,'tradeHistory','tradeHistoryPage','历史订单')}</div>`;
}
function historyRealOrderTable(p,r){
 const m=historyOrderPage(p,r),f=m.f,statuses=m.statuses.slice();if(f.status&&!statuses.includes(f.status))statuses.push(f.status);
 const options=(values,chosen,empty)=>`<option value="">${empty}</option>`+values.map(v=>`<option value="${esc(v)}" ${v===chosen?'selected':''}>${esc(v)}</option>`).join('');
 return `<div class="trade-history-orders"><div class="trade-history-tools"><div class="trade-history-filters"><label class="snap-select" for="tradeHistorySide">方向<select id="tradeHistorySide">${options(['买入','卖出'],f.side,'全部方向')}</select></label><label class="snap-select" for="tradeHistoryStatus">状态<select id="tradeHistoryStatus">${options(statuses,f.status,'全部状态')}</select></label></div><label class="library-search trade-history-search" for="tradeHistorySearch">${icon('search')}<input id="tradeHistorySearch" type="search" aria-label="搜索历史订单、关联份额或快照身份" placeholder="搜索订单 / 份额 / 快照" value="${esc(f.query)}" autocomplete="off"></label></div><div id="tradeHistoryPager" class="trade-history-listhead">${historyOrderPager(m)}</div><div id="tradeHistoryResults">${historyOrderTable(p,m)}</div><div class="trade-history-hint">点击原订单身份查看详情 · 费用仅展示已有原记录</div></div>`;
}
function tradeListRun(mode){
 const pair=p();if(!pair)return null;
 if(view.page==='trading'&&view.tab===mode)return pair.real;
 if(view.page==='shadow'&&view.tab==='模拟订单'&&pair.shadow&&shadowOrderView(pair,pair.shadow).mode===mode)return pair.shadow;
 return null;
}
function updateHistoryResults(){
 const pair=p(),run=tradeListRun('历史订单'),pager=$('#tradeHistoryPager'),results=$('#tradeHistoryResults');
 if(!run||!pager||!results)return;
 const m=historyOrderPage(pair,run),old=results.querySelector('.table-wrap'),left=old?.scrollLeft||0;
 pager.innerHTML=historyOrderPager(m);results.innerHTML=historyOrderTable(pair,m);results.querySelector('.table-wrap').scrollLeft=left;
}
function handleHistoryFilter(el){
 const run=tradeListRun('历史订单');if(!run)return;
 const field=({tradeHistorySide:'side',tradeHistoryStatus:'status',tradeHistorySearch:'query'})[el.id];if(!field)return;
 const f=historyFilterState(p(),run);f[field]=el.value;f.page=0;updateHistoryResults();
}
function historyOrderAction(act,id){
 const run=tradeListRun('历史订单');if(!run)return;
 const f=historyFilterState(p(),run);
 if(act==='tradeHistoryClear'){Object.assign(f,{side:'',status:'',query:'',page:0});draw(true);$('#tradeHistorySearch')?.focus({preventScroll:true});return;}
 if(act==='tradeHistoryPage'){const old=f.page,n=Number(id);if(Number.isSafeInteger(n)&&n>=0)f.page=n;draw(true);const next=n>=old?'#tradeHistoryNext':'#tradeHistoryPrev',other=n>=old?'#tradeHistoryPrev':'#tradeHistoryNext';const el=$(next);(el&&!el.disabled?el:$(other))?.focus({preventScroll:true});}
}
// UX03-F: bounded order-level Fill summary, not a new Fill or fee ledger.
function fillRealOrderPage(p,r){
 const f=historyFilterState(p,r),all=r.orders.filter(o=>typeof o.filled==='number'&&Number.isFinite(o.filled)&&o.filled>0),ordered=orderedTradeRows(all),pages=Math.max(1,Math.ceil(all.length/TRADE_HISTORY_PAGE_SIZE));
 f.fillPage=Math.max(0,Math.min(Number.isSafeInteger(f.fillPage)?f.fillPage:0,pages-1));
 const start=f.fillPage*TRADE_HISTORY_PAGE_SIZE;
 return {f,all,pages,start,chronological:ordered.chronological,rows:ordered.rows.slice(start,start+TRADE_HISTORY_PAGE_SIZE)};
}
function fillRealOrderTable(p,r){
 const m=fillRealOrderPage(p,r),n=m.all.length,unit=esc(p.symbol),rows=m.rows.map(o=>{
  const q=currentOrderQuantities(o),facts=orderDetailFillFacts(p,r,o),snap=typeof o.snap==='string'&&o.snap?STR.tryRunSnapshot(p,r.purpose,r,o.snap):null;
  const evidence=facts.kind==='recorded'&&facts.rows.length?facts.rows.length+' 笔逐笔记录':'逐笔记录待核';
  const side=o.side==='买入'?'good':o.side==='卖出'?'bad':'muted';
  const price=typeof o.price==='number'&&Number.isFinite(o.price)&&o.price>0?orderDetailNumber(o.price):'—';
  const fee=typeof o.fee==='string'&&o.fee&&o.fee!=='待成交'?o.fee:'—';
  const original=orderDetailText(o.snap,'未记录');
  return [link(o.id,'orderDetail',o.id)+small(o.at||'时间待核')+small(o.position||'未关联份额'),`<span class="trade-side ${side}">${esc(o.side||'待核')}</span>${small(o.kind||'触发待核')}`,`<span class="trade-number">${esc(price)}</span>`,`<span class="trade-number">${esc(q.filled)}</span>${small(!q.valid?'数量待核':evidence)}`,`<span class="trade-number">${esc(fee)}</span>`,snap?link(original,'snapshotDetail',STR.snapshotKey(p,snap)):`<span class="muted">${esc(original)}</span>${small('原快照待核')}`,(o.status==='部分成交 · 余量取消'?pill(o.status,'blue'):orderActionStatus(o.status))];
 });
 return `<div class="trade-fill-orders"><div class="trade-history-listhead"><div class="trade-history-count"><span role="status" aria-live="polite">${n?`${m.start+1}–${Math.min(m.start+TRADE_HISTORY_PAGE_SIZE,n)} / ${n} 笔订单`:'0 笔订单'}</span><span class="trade-history-order">${m.chronological?'最新委托在前':'原记录顺序'}</span></div><div class="trade-history-pager">${tradePagerButtons(m.f.fillPage,m.pages,'tradeFill','tradeFillPage','成交摘要')}</div></div><div id="tradeFillResults">${table(['原委托 / 时间 / 份额','方向 / 触发','原限价 · USDT','已记录成交量 · '+unit,'费用（原记录）','原固定快照','订单状态'],rows,'当前周期暂无已记录成交的订单')}</div><div class="trade-history-hint">按订单汇总已有成交 · 原限价不是成交价 · 点击订单查看逐笔成交及原费用依据</div></div>`;
}
function fillOrderAction(id){
 const run=tradeListRun('成交与费用');if(!run)return;
 const f=historyFilterState(p(),run),old=f.fillPage,n=Number(id);if(!Number.isSafeInteger(n)||n<0)return;
 f.fillPage=n;draw(true);const next=n>=old?'#tradeFillNext':'#tradeFillPrev',other=n>=old?'#tradeFillPrev':'#tradeFillNext';const el=$(next);(el&&!el.disabled?el:$(other))?.focus({preventScroll:true});
}
function renderTrading(s,p,view){
 const r=p.real,t=view.tab||'当前订单';
 if(r)historyFilterState(p,r);else view.tradeHistory=null;
 const title=`<header class="strategy-head trade-head"><div class="strategy-head-title"><h1>交易</h1><span class="strategy-symbol">${esc(symName(p))}</span></div>${r?`<div class="actions">${btn('资金与控制','page','portfolio')}</div>`:''}</header>`;
 if(!r)return `<div class="trade-workspace">${title}${empty('无活动实盘周期','初始化和首次启动必须由本人独立确认。',btn('进入资金页','page','portfolio','primary'))}</div>`;
 const live=r.orders.filter(active).length,unknown=r.orders.filter(o=>o.status==='结果未知').length,issues=runStatus(s,p,r);
 const summary=`<div class="trade-summary"><div class="trade-scope"><div class="trade-scope-top">${pill('REAL')} ${statePill(r.phase)}</div><div class="trade-run-id mono">${esc(r.id)}</div><small>实盘演示 · 方向开关独立</small></div>${metric('未结订单',live,'笔')}${metric('结果未知',unknown,'笔',unknown?'原占用保持':'',unknown?'warn':'')}${metric('买单预占',fmt(reserved(r)),'USDT')}</div>`;
 return `<div class="trade-workspace">${title}${summary}${issues.length?notice(issues.join('；')):''}${tabs(tabsBy.trading,t)}${t==='当前订单'?currentRealOrderTable(p,r):t==='历史订单'?historyRealOrderTable(p,r):t==='成交与费用'?fillRealOrderTable(p,r):orderTable(p,r,t)}${note('单张取消不逆转已经发生的成交；候选、建立委托和实际成交不是同一状态。')}</div>`;
}

// UX03-D: read-only detail of the exact order. Recorded Fill facts are not reconstructed.
function orderDetailNumber(v){return typeof v==='number'&&Number.isFinite(v)&&v>=0?quantity(v):'—';}
function orderDetailUnit(v,unit){const n=orderDetailNumber(v);return n==='—'?'—':n+' '+unit;}
function orderDetailText(v,fallback='待核'){return typeof v==='string'&&v.trim()?v:fallback;}
function orderDetailField(label,value,cls='',id=''){return `<div class="order-detail-field"${id?' id="'+esc(id)+'"':''}><small>${esc(label)}</small><strong class="${cls}">${esc(value)}</strong></div>`;}
function orderDetailSection(title,body,extra=''){return `<section class="order-detail-section"><header><h3>${esc(title)}</h3>${extra}</header>${body}</section>`;}
function orderDetailFillFacts(p,r,o){
 if(!Array.isArray(o.demoFills))return {kind:'legacy',rows:[]};
 const ids=new Set(),rows=[];
 for(const f of o.demoFills){
  if(!f||typeof f.id!=='string'||!f.id||ids.has(f.id)||f.orderId!==o.id||f.symbol!==p.symbol||f.purpose!==r.purpose||f.runId!==r.id||f.position!==o.position||f.snapshot!==o.snap||f.side!==o.side)return {kind:'unknown',rows:[]};
  ids.add(f.id);rows.push(f);
 }
 return {kind:'recorded',rows};
}
function orderDetailSum(rows,key,precision){return rows.length&&rows.every(f=>typeof f[key]==='number'&&Number.isFinite(f[key])&&f[key]>=0)?orderDetailNumber(rnd(sum(rows,f=>f[key]),precision)):'—';}
function orderDetailFills(p,r,o){
 const facts=orderDetailFillFacts(p,r,o),rows=facts.rows,unit=p.symbol;
 const fee=o.fee&&o.fee!=='待成交'?orderDetailText(o.fee):o.fee==='待成交'?'待成交':'未记录';
 const feeField=orderDetailField('原订单费用',fee,'','orderDetailFee');
 if(facts.kind!=='recorded')return orderDetailSection('成交与费用',`<div class="order-detail-fees">${feeField}</div>${note(facts.kind==='legacy'?'旧演示仅有原订单成交摘要及费用记录，未提供逐笔成交及费用价值依据。':'逐笔成交身份或归属待核；不合并其他订单记录，不推算费用。')}`);
 if(!rows.length)return orderDetailSection('逐笔成交（合成）',`<div class="order-detail-fees">${orderDetailField('已记录成交笔数','0 笔','muted','orderDetailFillCount')}${feeField}</div>${note(o.filled===0?'此原订单没有预置成交；未成交或未知占用不代表已有 Fill。':'原订单有成交摘要，但无对应逐笔记录，成交依据待核。')}`);
 const totalQuote=orderDetailSum(rows,'quote',6),totalFee=orderDetailSum(rows,'feeValue',6),totalQty=orderDetailSum(rows,'qty',8),qtyMatch=orderDetailNumber(o.filled)!=='—'&&totalQty===orderDetailNumber(o.filled);
 const fields=orderDetailField('已记录成交笔数',rows.length+' 笔','','orderDetailFillCount')+orderDetailField('已记录成交额',totalQuote==='—'?'—':totalQuote+' USDT','','orderDetailFillQuote')+feeField+orderDetailField('已记录费用价值',totalFee==='—'?'—':totalFee+' USDT','','orderDetailFeeValue');
 const fillTable=table(['成交身份 / 时间','数量 · '+unit,'成交价 · USDT','成交额 · USDT','费用原币','费用价值 · USDT'],rows.map(f=>[esc(f.id)+small(orderDetailText(f.at,'时间未记录')),esc(orderDetailNumber(f.qty)),esc(orderDetailNumber(f.price)),esc(orderDetailNumber(f.quote)),esc(typeof f.feeAsset==='string'&&f.feeAsset?orderDetailUnit(f.feeQty,f.feeAsset):'—'),esc(orderDetailNumber(f.feeValue))]));
 return orderDetailSection('逐笔成交（合成）',`<div class="order-detail-fees">${fields}</div>${qtyMatch?'':notice('逐笔数量与原成交摘要不一致或待核，仅展示各自已有记录。')}<div class="order-detail-fills">${fillTable}</div>${note('仅汇总当前已记录的合成 Fill 和费用价值；不代表真实费用、最终经济结算或未来费用。')}`);
}
function orderDetailAssociations(p,r,o){
 const snap=typeof o.snap==='string'&&o.snap?STR.tryRunSnapshot(p,r.purpose,r,o.snap):null,posList=typeof o.position==='string'&&o.position?(r.positions||[]).filter(x=>x.id===o.position):[],pos=posList.length===1?posList[0]:null;
 const originalSnap=orderDetailText(o.snap,'未记录'),originalPos=orderDetailText(o.position,'未关联');
 const snapRow=`<div class="order-detail-reference"><div><small>原固定策略快照</small><strong>${esc(snap?.name||originalSnap)}</strong>${snap?`<span class="order-detail-ref-id mono">${esc(snap.id)}</span>`:`<span class="warn">原快照待核</span>`}</div>${snap?btn('原快照详情','snapshotDetail',STR.snapshotKey(p,snap),'small','external'):''}</div>`;
 const posRow=`<div class="order-detail-reference"><div><small>关联份额</small><strong class="mono">${esc(originalPos)}</strong>${pos?`<span class="order-detail-ref-id">${esc('当前记录剩余量 '+orderDetailUnit(pos.qty,p.symbol))}</span>`:o.position==='已结算'?'<span class="order-detail-ref-id">旧记录仅保留结算标记</span>':o.position?'<span class="warn">原份额详情待核</span>':'<span class="order-detail-ref-id">尚无原份额记录</span>'}</div>${pos?btn('关联份额详情','positionDetail',pos.id,'small','external'):''}</div>`;
 return orderDetailSection('关联依据',`<div class="order-detail-links">${snapRow}${posRow}</div>`);
}
function orderDetailContent(p,r,o){
 const q=currentOrderQuantities(o),unknown=o.status==='结果未知',canceled=['已取消','部分成交 · 余量取消'].includes(o.status),side=o.side==='买入'?'good':o.side==='卖出'?'bad':'muted';
 const unit=p.symbol,ratio=q.ratio===null?'—':q.ratio===0?'0%':q.ratio===1?'100%':q.ratio<.001?'<0.1%':q.ratio>.999?'>99.9%':(q.ratio*100).toFixed(1).replace(/\.0$/,'')+'%';
 const remainLabel=unknown?'账面余量 · 待核':canceled?'已取消余量':active(o)?'剩余委托量':'未成交余量';
 const qtyUnit=n=>n==='—'?'—':n+' '+unit;
 const status=o.status==='部分成交'?pill(o.status,'blue'):statePill(orderDetailText(o.status));
 const reservation=orderDetailUnit(o.reserve,o.side==='买入'?'USDT':o.side==='卖出'?unit:'');
 const progress=`<div class="order-detail-progress"><div class="trade-fill-line"><small>${unknown?'已记录成交进度':'成交进度'}</small><b class="trade-fill-percent ${unknown||!q.valid?'warn':q.ratio>0?'good':'muted'}">${esc(ratio)}</b></div><div class="trade-fill-track ${unknown?'is-unknown':''}" aria-hidden="true">${q.ratio===null?'':`<span style="width:${q.ratio*100}%"></span>`}</div></div>`;
 return `<div class="order-detail"><div class="order-detail-scope"><div><span class="trade-side ${side}">${esc(orderDetailText(o.side))}</span><span>${esc(orderDetailText(o.kind,'触发待核'))}</span>${status}</div><div>${pill(r.purpose==='shadow'?'Shadow · 模拟':'REAL · 实盘演示')}<span class="mono">${esc(symName(p))}</span></div></div><div class="order-detail-meta"><span>原周期 <b class="mono">${esc(r.id)}</b></span><span>委托时间 <b>${esc(orderDetailText(o.at,'未记录'))}</b></span></div><div class="order-detail-quantities">${orderDetailField('原限价',orderDetailUnit(o.price,'USDT'),'','orderDetailPrice')}${orderDetailField('原委托量',qtyUnit(q.ordered),'','orderDetailOrdered')}${orderDetailField('已记录成交量',qtyUnit(q.filled),unknown?'warn':'','orderDetailFilled')}${orderDetailField(remainLabel,qtyUnit(q.remaining),unknown||!q.valid?'warn':'','orderDetailRemaining')}</div>${progress}<div class="order-detail-reserve">${orderDetailField('原占用',reservation,unknown?'warn':'','orderDetailReserve')}${unknown?'<span class="warn">原结果待核 · 占用保持，不释放</span>':canceled?'<span class="muted">余量取消不逆转已发生的成交及费用</span>':''}${!q.valid?'<span class="warn">原数量待核</span>':''}</div>${orderDetailFills(p,r,o)}${orderDetailAssociations(p,r,o)}</div>`;
}
function showOrderDetail(p,r,id){need(p&&r,'当前周期不存在');const found=r.orders.filter(o=>o.id===id);need(found.length===1,'原订单不存在或身份待核');const o=found[0];info('订单详情 · '+o.id,orderDetailContent(p,r,o),Array.isArray(o.demoFills)&&o.demoFills.length>0);}

// UX03-E: fixed-target actions preview the existing pure transition on open.
// No new business command, eligibility rule, state field or persistence path.
function orderActionStatus(status){return status==='部分成交'?pill(status,'blue'):statePill(orderDetailText(status));}
function orderActionContent(pair,run,o,next,action){
 const cancel=action==='cancel',q=currentOrderQuantities(o),unit=o.side==='买入'?'USDT':pair.symbol;
 const qty=n=>n==='—'?'—':n+' '+pair.symbol;
 const reserve=x=>orderDetailUnit(x.reserve,unit);
 return `<div class="order-action-preview"><div class="order-action-identity"><div><small>原订单 · ${esc(symName(pair))}</small><strong class="mono">${esc(o.id)}</strong></div>${pill(run.purpose==='shadow'?'Shadow · 模拟':'REAL · 实盘演示')}</div><div class="order-action-context"><span class="trade-side ${o.side==='买入'?'good':'bad'}">${esc(orderDetailText(o.side))}</span><span>${esc(orderDetailText(o.kind,'触发待核'))}</span><span class="mono">${esc(run.id)}</span></div><div class="order-action-facts">${orderDetailField('原限价',orderDetailUnit(o.price,'USDT'))}${orderDetailField('原委托量',qty(q.ordered))}${orderDetailField('已记录成交',qty(q.filled))}${orderDetailField(o.status==='结果未知'?'账面余量 · 待核':'未成交余量',qty(q.remaining),o.status==='结果未知'?'warn':'')}</div><div class="order-action-impact"><div class="order-action-impact-head"><h3>${next?'确认后的预期影响':'当前记录'}</h3><small>${next?'本地预览 · 未执行':'不具备当前演示执行条件'}</small></div><div class="order-action-change"><small>订单状态</small><div>${orderActionStatus(o.status)}${next?`<span class="order-action-arrow" aria-hidden="true">→</span>${orderActionStatus(next.status)}`:''}</div></div><div class="order-action-change"><small>原订单占用</small><div><strong class="${o.status==='结果未知'?'warn':''}">${esc(reserve(o))}</strong>${next?`<span class="order-action-arrow" aria-hidden="true">→</span><strong class="${cancel?'':'warn'}">${esc(reserve(next))}</strong>`:''}</div></div><div class="order-action-change"><small>已记录费用</small><div><span>${esc(orderDetailText(o.fee,'待核'))}</span>${next?'<small>保持</small>':''}</div></div></div><p class="order-action-note">${cancel?'仅取消该单未成交余量，保留已有成交、费用及其他订单；占用清零仅为本次预置结果，不代表真实资金到账。':'仅采用原单仍有效的预置证据核查原结果；不发送、撤单或重试，原占用、已记录成交及费用保持。'}</p></div>`;
}
function showOrderAction(pair,run,id,action){
 need(['cancel','orderCheck'].includes(action),'未知订单操作');
 need(['trading','shadow'].includes(view.page)&&pair&&run&&run.purpose===purpose(),'请选择准确的交易或模拟周期');
 const matches=run.orders.filter(o=>o.id===id);need(matches.length===1,'原订单不存在或身份待核');
 const o=matches[0],cancel=action==='cancel',sym=pair.symbol,pp=run.purpose,scope=scenarioId,runId=run.id,rev=state.rev;
 // Also protect same-revision divergent local snapshots; never carry a preview into a different run.
 const source=JSON.stringify(state);let next=null,problem='';
 try{const candidate=transition(state,sym,pp,action,{id});next=candidate.state.pairs[sym][pp].orders.find(x=>x.id===id);need(next,'原结果待核');}catch(e){problem=String(e.message||e);next=null;}
 show(cancel?'单张取消':'核查原订单结果',orderActionContent(pair,run,o,next,action),false,`<span class="hint">仅本地模拟 · 无真实请求</span><button type="button" class="btn" id="cancelOrderAction" data-action="close" data-dialog-initial>返回</button><button type="button" class="btn ${cancel?'danger':'primary'}" id="confirmOrderAction"${problem?' disabled':''}>${cancel?'确认取消订单':'确认核查'}</button>`);
 modal.classList.add('order-action-dialog');
 const yes=$('#confirmOrderAction');if(problem)setDialogError(problem);
 yes.onclick=()=>{
  if(yes.disabled||!modal.open)return;yes.disabled=true;
  try{
   refreshState();
   need(scenarioId===scope&&view.sym===sym&&purpose()===pp&&['trading','shadow'].includes(view.page)&&state.pairs[sym]?.[pp]?.id===runId,'原周期或演示情景已变化，请返回重新预览。');
   need(state.rev===rev&&JSON.stringify(state)===source,'其他窗口已更新演示状态或原依据已变化。请返回后重新预览。');
   const result=transition(state,sym,pp,action,{id});
   const actual=result.state.pairs[sym][pp].orders.find(x=>x.id===id);need(actual,'原结果待核');
   state=result.state;write();modal.close();draw(true);
   toast(`${id} · ${actual.status} · ${cancel?'原单占用已清零，成交与费用保留':'原单仍有效，原占用保持'}${stored?'':' · 本窗口临时进度，保存受限'}`);
  }catch(e){setDialogError(String(e.message||e));}
 };
}
