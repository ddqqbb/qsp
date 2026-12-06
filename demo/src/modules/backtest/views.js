// UX05-E: display the stored result only. The existing curve is a synthetic illustration,
// not a sampled equity history or the source of drawdown/transaction statistics.
const btKnown=v=>typeof v==='number'&&Number.isFinite(v);
const btResultValue=(v,format=fmt)=>btKnown(v)?format(v):'—';
const btResultTone=v=>!btKnown(v)||v===0?'muted':tone(v);
const btResultNav=r=>btKnown(r?.nav)?r.nav-1:null;
function btResultSigned(v,unit=' U'){return btKnown(v)?signed(v)+unit:'—';}
function btResultFee(t){return `${btResultValue(t.buyFee,v=>fmt(v)+'%')} / ${btResultValue(t.sellFee,v=>fmt(v)+'%')}`;}
function btResultCurve(t,r){
 const canDraw=btKnown(t.capital)&&t.capital>0&&btKnown(r.equity)&&r.equity>=0;
 const dir=canDraw?btResultTone(r.equity-t.capital):'muted';
 return `<div class="chartbox bt-result-chart"><div class="section-title"><h2>权益曲线</h2><small>合成示意 · USDT</small></div><div class="bt-chart-endpoints"><span>初始 <b class="mono">${btResultValue(t.capital,amount)}</b></span><span>期末 <b class="mono ${dir}">${btResultValue(r.equity,amount)}</b></span></div>${canDraw?`<div class="bt-curve ${dir}">${curve(t.capital,r.equity,'equity',2)}</div>`:'<div class="bt-curve-unavailable">起止权益缺少有效记录 · 曲线不可用</div>'}<div class="bt-curve-caption"><span>${esc(t.start)} — ${esc(t.end)}</span><span>仅起止权益生成 · 非逐时历史</span></div></div>`;
}
function btResultSummary(p,t,c){const r=c.result,nav=btResultNav(r);return `<div class="result-summary bt-result-metrics"><div><div class="metric-label">净收益（预置）</div><div class="metric-value ${btResultTone(r.pnl)}">${btResultValue(r.pnl,signed)}${btKnown(r.pnl)?' <em>USDT</em>':''}</div><div class="bt-result-return"><span>NAV 收益</span><strong class="${btResultTone(nav)} mono">${btResultValue(nav,v=>(v>0?'+':'')+percent(v))}</strong></div></div>${kv([['期末虚拟权益',btResultValue(r.equity,amount)],['记录最大回撤',btResultValue(r.drawdown,percent)],['成交统计',btResultValue(r.trades,v=>fmt(v,0)+' 笔')],['期末剩余基础资产',btResultValue(r.held,v=>quantity(v)+' '+p.symbol)],['模拟买 / 卖费率',btResultFee(t)]])}</div>`;}
function btResultInputWarning(d){return d?.deleted?'输入正文已删除，无法保证精确复现。':!d?'原数据集身份待核，无法保证精确复现。':d.status!=='READY'?'原数据集状态非 READY，无法保证精确复现。':'';}
function btResultBasis(p,t,c){const d=p.datasets.find(x=>x.id===t.dataset),warning=btResultInputWarning(d);return `<div class="bt-result-basis"><div class="bt-result-basis-heading"><strong>${esc(c.name)}</strong>${statePill(c.status)}<small>${esc(symName(p))}</small></div>${warning?notice(warning):''}<div class="bt-result-basis-grid"><section><h3>固定运行身份</h3>${kv([['任务',t.id],['子运行',c.id],['原策略名称',c.name],['原源身份',c.sourceStrategyId??'未记录'],['原源修订',c.sourceRevision??'未记录'],['固定评估间隔',STR.scheduleLabel(t)],['任务登记时间',t.at??'未记录']])}</section><section><h3>固定输入与虚拟资金</h3>${kv([['固定输入',t.dataset],['数据集当前名称',d?.name??'未记录'],['数据集当前状态',d?.status??'待核'],['固定区间（右开）',t.start+' — '+t.end],['独立初始虚拟本金',btResultValue(t.capital,amount)],['固定预算 B',btResultValue(t.budget,amount)],['目标容量',btResultValue(t.target,v=>fmt(v,0))],['固定买 / 卖费率',btResultFee(t)]])}</section></div><section class="bt-result-evidence"><h3>结果与证据范围</h3>${note('仅展示原已记录的合成结果。权益曲线由初始和期末权益生成，不能用于逐时收益、最大回撤发生时间或交易点定位。最大回撤及成交数直接来自原结果，不从示意曲线反推。')}${note('期末剩余基础资产不等于强制平仓结果；没有记录的逐笔成交、累计费用、现金、成本及占用明细不补造。原配置与结果独立于当前源策略；原设置新建仍是独立任务。')}</section><section class="bt-result-fixed"><h3>原固定策略配置</h3>${configSummary(c.config)}</section></div>`;}
// UX05-F: bounded, read-only comparison of same-task stored synthetic records.
// No formal model/version/economic proof is manufactured from these fixture values.
const BT_COMPARE_SIZE=20,BT_OTHER_RESULT_SIZE=20;
const btComparePages=new Map(),btCompareOrders=new Map(),btOtherResultPages=new Map();
const btCompareKey=(p,t)=>JSON.stringify([scenarioId,p.symbol,t.id]);
const btOtherResultKey=p=>JSON.stringify([scenarioId,p.symbol]);
const btCompareFields=['equity','pnl','nav','drawdown','trades','held'];
function btCompareFixedKey(c){try{const fixed=STR.validateV4(c.config);const canonical=x=>Array.isArray(x)?x.map(canonical):x&&typeof x==='object'?Object.fromEntries(Object.keys(x).sort().map(k=>[k,canonical(x[k])])):x;return JSON.stringify(canonical(fixed));}catch{return null;}}
function btCompareRecordComplete(c){const r=c.result;return c.status==='已完成'&&c.progress===100&&!!r&&btCompareFields.every(k=>btKnown(r[k]))&&r.equity>=0&&r.nav>=0&&r.drawdown>=0&&r.drawdown<=1&&Number.isInteger(r.trades)&&r.trades>=0&&r.held>=0;}
function btCompareContext(p,t){
 const d=p.datasets.filter(x=>x.id===t.dataset),ds=d.length===1?d[0]:null;
 const shared=!!(ds&&ds.status==='READY'&&!ds.deleted&&typeof t.start==='string'&&typeof t.end==='string'&&t.start>=ds.start&&t.end<=ds.end&&t.start<t.end&&STR.scheduleReady(t)&&btKnown(t.capital)&&t.capital>0&&btKnown(t.budget)&&t.budget>0&&Number.isInteger(t.target)&&t.target>=1&&[t.buyFee,t.sellFee].every(x=>btKnown(x)&&x>=0&&x<=5));
 const identities=new Map(),fixedGroups=new Map();
 for(const c of t.children)identities.set(c.id,(identities.get(c.id)||0)+1);
 const rows=t.children.map((c,i)=>{const complete=btCompareRecordComplete(c),fixed=complete?btCompareFixedKey(c):null,identity=typeof c.id==='string'&&!!c.id&&identities.get(c.id)===1;
  const x={c,i,complete,fixed,identity,conflict:false,sortable:false};
  if(complete&&fixed){const group=fixedGroups.get(fixed)||[];group.push(x);fixedGroups.set(fixed,group);}return x;});
 // Exact equal fixed content only. Different recorded outcomes are a local warning,
 // not a claim that the formal engine has proved or disproved reproducibility.
 for(const group of fixedGroups.values()){if(new Set(group.map(x=>JSON.stringify(btCompareFields.map(k=>x.c.result[k])))).size>1)for(const x of group)x.conflict=true;}
 for(const x of rows){x.visual=x.complete&&x.identity&&!x.conflict;x.sortable=x.visual&&shared&&!!x.fixed&&typeof x.c.sourceStrategyId==='string'&&!!x.c.sourceStrategyId&&typeof x.c.sourceRevision==='string'&&!!x.c.sourceRevision;}
 let navMax=0,ddMax=0;for(const x of rows)if(x.visual){navMax=Math.max(navMax,Math.abs(btResultNav(x.c.result)));ddMax=Math.max(ddMax,x.c.result.drawdown);}
 return {rows,shared,navMax,ddMax,eligible:rows.filter(x=>x.sortable).length,conflicts:rows.filter(x=>x.conflict).length};
}
function btCompareOrder(p,t,ctx){const key=btCompareKey(p,t),order=btCompareOrders.get(key)||'original';if(ctx.eligible<2||!['original','nav','drawdown'].includes(order)){btCompareOrders.set(key,'original');return 'original';}return order;}
function btCompareRows(ctx,order){if(order==='original')return ctx.rows;const ranked=ctx.rows.filter(x=>x.sortable).sort((a,b)=>(order==='nav'?b.c.result.nav-a.c.result.nav:a.c.result.drawdown-b.c.result.drawdown)||a.i-b.i);return [...ranked,...ctx.rows.filter(x=>!x.sortable)];}
function btCompareBar(v,scale,kind){if(!btKnown(v))return '';const rate=scale>0?Math.min(1,Math.abs(v)/scale):0;const width=kind==='nav'?50*rate:100*rate,left=kind==='nav'?(v<0?50-width:50):0;const cls=kind==='nav'?btResultTone(v):'bt-dd';return `<span class="bt-compare-bar ${kind==='nav'?'bt-nav-bar':'bt-dd-bar'}" aria-hidden="true"><i class="${cls}" style="left:${left}%;width:${width}%"></i></span>`;}
function btCompareStatus(x,order){const c=x.c,r=c.result;let reason=x.conflict?'同配置记录差异':!x.identity?'身份待核':!r?'无结果':c.status!=='已完成'?'仅原记录':!x.complete?'结果依据待核':r.trades===0?'无成交':'';if(order!=='original'&&!x.sortable)reason+=(reason?' · ':'')+'未参与排序';return statePill(c.status)+(reason?`<small class="bt-compare-status-note ${x.conflict||!x.identity||c.status==='待核'?'warn':''}">${esc(reason)}</small>`:'');}
function btCompareTable(p,t,c){
 const ctx=btCompareContext(p,t),key=btCompareKey(p,t),order=btCompareOrder(p,t,ctx),items=btCompareRows(ctx,order),slice=btTaskSlice(items,btComparePages,key,BT_COMPARE_SIZE);
 const choice=(v,label)=>`<button type="button" class="btn small ${order===v?'active':''}" data-action="btCompareOrder" data-id="${esc(t.id+'|'+v)}" aria-pressed="${order===v}"${v!=='original'&&ctx.eligible<2?' disabled':''}>${label}</button>`;
 const heading=`<div class="bt-compare-heading"><div><h2>同任务策略比较 <small>${t.children.length}</small></h2><small class="bt-compare-hint">合成记录 · 收益中线为零 · ${ctx.eligible>=2?'仅完整本地依据可排序':'固定或结果依据不足，保持原顺序'}${ctx.conflicts?' · 同配置记录差异待核':''}</small></div><div class="actions" aria-label="比较显示顺序">${choice('original','原顺序')}${choice('nav','收益 ↓')}${choice('drawdown','回撤 ↑')}</div></div>`;
 const heads=['固定策略','状态','期末权益','净收益','NAV 收益','回撤','操作'];
 const body=slice.items.map(x=>{const z=x.c,r=z.result,nav=btResultNav(r),selected=z.id===c.id&&x.identity;const name=`<span class="bt-compare-name" title="${esc(z.name)}">${esc(z.name)}</span><small class="mono bt-compare-id" title="${esc(z.id)}">${esc(z.id)}</small>`;
  const cells=[name,btCompareStatus(x,order),btResultValue(r?.equity,amount),`<span class="${btResultTone(r?.pnl)}">${btResultSigned(r?.pnl)}</span>`,`<div class="bt-compare-metric"><span class="${btResultTone(nav)}">${btResultValue(nav,percent)}</span>${x.visual?btCompareBar(nav,ctx.navMax,'nav'):''}</div>`,`<div class="bt-compare-metric"><span>${btResultValue(r?.drawdown,percent)}</span>${x.visual?btCompareBar(r?.drawdown,ctx.ddMax,'dd'):''}</div>`,r&&x.identity?`<button type="button" class="table-link" data-action="resultSelect" data-id="${esc(t.id+'|'+z.id)}"${selected?' aria-current="true"':''}>${selected?'当前结果':'查看结果'}</button>`:'—'];
  return `<tr data-run-id="${esc(z.id)}" data-sortable="${x.sortable}"${selected?' class="bt-compare-current"':''}>${cells.map(v=>`<td>${v}</td>`).join('')}</tr>`;}).join('');
 return `<section class="section bt-compare" data-task="${esc(t.id)}">${heading}<div class="table-wrap"><table class="data-table bt-compare-table"><thead><tr>${heads.map(h=>`<th scope="col">${h}</th>`).join('')}</tr></thead><tbody>${body}</tbody></table></div>${btTaskPager(slice,'btComparePage',t.id+'|','个子运行')}</section>`;
}
function btOtherResults(p,t,tasks){const others=tasks.filter(x=>x.id!==t.id);if(!others.length)return '';const slice=btTaskSlice(others,btOtherResultPages,btOtherResultKey(p),BT_OTHER_RESULT_SIZE);return `<section class="section bt-other-results"><div class="section-title"><h2>其他任务结果</h2><small>独立查看，不跨任务比较 · ${others.length}</small></div>${table(['任务','区间','结果数','操作'],slice.items.map(x=>[esc(x.id),esc(x.start+' — '+x.end),x.children.filter(y=>y.result).length+'/'+x.children.length,link('查看','resultSelect',x.id+'|')]))}${btTaskPager(slice,'btOtherResultPage','','项任务')}</section>`;}
function btCompareAction(p,action,id,button){need(view.page==='backtest'&&view.tab==='回测结果'&&p,'请选择本交易对结果');if(action==='btOtherResultPage'){need(button.closest('.bt-other-results'),'原结果列表不可取');const n=Number(id);need(Number.isInteger(n)&&n>=0,'页码不合法');btOtherResultPages.set(btOtherResultKey(p),n);draw(true);return;}
 const [task,value]=id.split('|'),t=btTaskById(p,task);need(button.closest('.bt-compare')?.dataset.task===task&&(!view.resultTask||view.resultTask===task)&&t.children.some(c=>c.result),'原比较任务不可取');const key=btCompareKey(p,t);if(action==='btCompareOrder'){need(['original','nav','drawdown'].includes(value),'排序方式不合法');const ctx=btCompareContext(p,t);need(value==='original'||ctx.eligible>=2,'固定或结果依据不足，不能按记录值排序');btCompareOrders.set(key,value);btComparePages.set(key,0);}else{const n=Number(value);need(Number.isInteger(n)&&n>=0,'页码不合法');btComparePages.set(key,n);}draw(true);}

function btResult(p,view){
 const tasks=p.tasks.filter(t=>t.children.some(c=>c.result)),t=view.resultTask?tasks.find(t=>t.id===view.resultTask):tasks[0],c=t&&(view.resultChild?t.children.find(c=>c.id===view.resultChild&&c.result):t.children.find(c=>c.result));
 if(!c){const stale=!!(view.resultTask||view.resultChild),first=tasks[0];return empty(stale?'原指定结果不可取':'暂无可信完成结果',stale?'原任务或子运行结果缺失，不自动显示其他结果。':'创建回测任务并推进预置历史，完成后可在此查看独立结果。',first?btn('查看可用结果','resultSelect',first.id+'|','small'):'');}
 const r=c.result,d=p.datasets.find(x=>x.id===t.dataset),warning=btResultInputWarning(d);
 return `<div class="bt-result-context"><div class="bt-result-identity"><div class="bt-result-name"><strong>${esc(c.name)}</strong>${statePill(c.status)}<small class="mono">${esc(t.id)} / ${esc(c.id)}</small></div><small>${esc(t.start)} — ${esc(t.end)} · 初始虚拟本金 ${btResultValue(t.capital,amount)}</small></div><div class="actions">${btn('固定配置','btConfig',t.id+'|'+c.id,'small')}${btn('原设置新建','reuseTask',t.id,'small')}</div></div>${warning?notice(warning):''}${c.status!=='已完成'?notice('此子运行不是正常完成状态，仅展示原已记录结果，不代表完整终态。'):''}<div class="result-hero bt-result-hero">${btResultCurve(t,r)}${btResultSummary(p,t,c)}</div>`+btCompareTable(p,t,c)+btOtherResults(p,t,tasks)+note('合成回测结果，不保证真实成交、收益或精确复现。无记录不填零；未强制平仓。');
}
function backtestWorkspaceHeader(s,p,t){
 const children=p.tasks.flatMap(x=>x.children),ready=p.datasets.filter(d=>d.status==='READY'&&!d.deleted).length,queued=children.filter(c=>c.status==='排队').length,results=children.filter(c=>c.result).length,busy=slot(s);
 const actions=btn('创建数据集','newDataset','',t==='数据集管理'?'primary':'',t==='数据集管理'?'plus':'')+btn('新建回测','newTask','',t==='数据集管理'?'':'primary',t==='数据集管理'?'':'plus');
 return `<header class="strategy-head bt-head"><div class="strategy-head-title"><h1>历史回测</h1><span class="strategy-symbol">${esc(symName(p))}</span></div><div class="actions">${actions}</div></header><div class="bt-overview" aria-label="本交易对回测概览"><div class="bt-overview-item"><small>可用数据集</small><strong>${ready}</strong></div><div class="bt-overview-item"><small>回测任务</small><strong>${p.tasks.length}</strong><small>排队子运行 ${queued}</small></div><div class="bt-overview-item"><small>已记录结果</small><strong>${results}</strong></div><div class="bt-overview-item bt-slot"><small>唯一历史执行槽</small>${pill(busy?'使用中':'空闲',busy?'warn':'')}<small>仅展示本交易对任务</small></div></div>${tabs(tabsBy.backtest,t)}`;
}
function renderBacktest(s,p,view){
 const t=view.tab||'回测结果';
 return `<div class="bt-workspace">${backtestWorkspaceHeader(s,p,t)}${backtestWorkspaceBody(s,p,view,t)}</div>`;
}
function backtestWorkspaceBody(s,p,view,t){if(t==='回测结果')return btResult(p,view);if(t==='数据集管理')return btDatasetWorkspace(p);return btTaskWorkspace(s,p);}

// UX05-D: read-only task/child summaries and bounded presentation; original transitions own all state changes.
const BT_TASK_PAGE_SIZE=10,BT_CHILD_PAGE_SIZE=20;
const btTaskPages=new Map(),btChildPages=new Map();
const btTaskKey=p=>JSON.stringify([scenarioId,p.symbol]);
const btChildKey=(p,t)=>JSON.stringify([scenarioId,p.symbol,t.id]);
const btCancelable=c=>['排队','运行中'].includes(c.status);
function btTaskById(p,id){const xs=p?.tasks.filter(t=>t.id===id)||[];need(xs.length===1,'原回测任务不存在或身份待核');return xs[0];}
function btChildById(t,id){const xs=t.children.filter(c=>c.id===id);need(xs.length===1,'原子运行不存在或身份待核');return xs[0];}
function btTaskCounts(children){const count=status=>children.filter(c=>c.status===status).length;return {queued:count('排队'),running:count('运行中'),unknown:count('待核'),done:count('已完成'),cancelled:count('已取消'),failed:count('失败'),results:children.filter(c=>c.result).length,other:children.filter(c=>!['排队','运行中','待核','已完成','已取消','失败'].includes(c.status)).length};}
function btTaskCountText(cs){return [['运行中',cs.running,'good'],['排队',cs.queued,'warn'],['待核',cs.unknown,'warn'],['已完成',cs.done,''],['已取消',cs.cancelled,''],['失败',cs.failed,'bad'],['其他',cs.other,'muted']].filter(x=>x[1]).map(([k,n,cls])=>`<span class="${cls}">${esc(k)} <b>${n}</b></span>`).join('')||'<span class="muted">暂无子运行</span>';}
function btTaskProgress(c){const n=c.progress,known=typeof n==='number'&&Number.isFinite(n)&&n>=0&&n<=100;if(!known)return '<span class="muted">—</span><small>进度未记录</small>';const label=['已取消','失败','待核'].includes(c.status)?'最后记录进度':'';return `<div class="bt-child-progress"><span class="progress" aria-hidden="true"><i style="width:${n}%"></i></span><span class="mono">${esc(n)}%</span></div>${label?`<small>${label}</small>`:''}`;}
function btTaskSlice(items,map,key,size){const pages=Math.max(1,Math.ceil(items.length/size)),page=Math.min(Math.max(0,map.get(key)||0),pages-1);map.set(key,page);return {page,pages,items:items.slice(page*size,(page+1)*size),size,total:items.length};}
function btTaskPager(x,action,prefix='',unit='项任务'){return x.pages>1?`<div class="bt-task-pager"><small>${x.page*x.size+1}–${Math.min((x.page+1)*x.size,x.total)} / ${x.total} ${unit}</small><div class="actions">${x.page>0?btn('上一页',action,prefix+String(x.page-1),'small'):''}<small>${x.page+1} / ${x.pages}</small>${x.page<x.pages-1?btn('下一页',action,prefix+String(x.page+1),'small'):''}</div></div>`:'';}
function btSlotReason(s,p){const cs=btTaskCounts(p.tasks.flatMap(t=>t.children));if(cs.unknown)return ['待核','本交易对存在待核子运行；原历史槽责任未释放。'];if(cs.running)return ['使用中','本交易对有子运行正在推进；其余排队任务继续等待。'];if(slot(s))return ['等待',cs.queued?'历史槽使用中；本交易对排队任务等待资源。':'历史槽使用中；本交易对暂无待推进任务。'];return ['空闲',cs.queued?'历史槽空闲；已登记子运行等待执行。':'历史槽空闲；暂无本交易对待推进任务。'];}
function btTaskWorkspace(s,p){const slice=btTaskSlice(p.tasks,btTaskPages,btTaskKey(p),BT_TASK_PAGE_SIZE),counts=btTaskCounts(p.tasks.flatMap(t=>t.children)),reason=btSlotReason(s,p);
 const heading=`<div class="bt-task-list-head"><h2>回测任务 <small>${p.tasks.length}</small></h2><div class="bt-task-counts">${btTaskCountText(counts)}</div></div><div class="bt-task-slot-note ${reason[0]==='待核'||reason[0]==='等待'?'warn':''}">${esc(reason[1])}${counts.queued||counts.running?'<small>预置历史推进位于右上角演示工具。</small>':''}</div>`;
 const groups=slice.items.map(t=>{const cs=btTaskCounts(t.children),page=btTaskSlice(t.children,btChildPages,btChildKey(p,t),BT_CHILD_PAGE_SIZE),ds=p.datasets.find(d=>d.id===t.dataset),actions=btn('原设置新建','reuseTask',t.id,'small')+(cs.results?btn('查看结果','resultSelect',t.id+'|','small'):'<small class="muted">暂无结果</small>')+(t.children.some(btCancelable)?btn('取消整批','cancelTask',t.id,'small danger'):'');
 const rows=page.items.map(c=>[ `<div class="bt-child-name"><b title="${esc(c.name)}">${esc(c.name)}</b><small class="mono" title="${esc(c.id)}">${esc(c.id)}</small></div>`,statePill(c.status),btTaskProgress(c),c.result?'<span class="good">已记录</span>':'<span class="muted">—</span>',`<div class="actions">${link('固定配置','btConfig',t.id+'|'+c.id)}${btCancelable(c)?btn('取消本项','cancelChild',t.id+'|'+c.id,'small'):''}</div>`]);
 return `<section class="task bt-task-group"><div class="taskhead"><div><div class="bt-task-identity"><b>${esc(t.id)}</b><small>${t.children.length} 个独立子运行</small></div><small>${esc(t.start)} — ${esc(t.end)} · 每策略 ${amount(t.capital)}</small><small class="bt-task-input">固定输入 ${esc(t.dataset)}${ds?.deleted?' · 正文已删除':!ds?' · 身份待核':''} · ${esc(STR.scheduleLabel(t))}</small></div><div class="actions">${actions}</div></div><div class="bt-task-counts bt-task-group-counts">${btTaskCountText(cs)}</div>${table(['固定策略 / 子运行','状态','已记录进度','结果','操作'],rows).replace('<div class="table-wrap">',`<div class="table-wrap" id="bt-task-table-${esc(t.id)}">`)}${btTaskPager(page,'btChildPage',t.id+'|','个子运行')}</section>`;}).join('');
 return `<section class="section bt-task-list">${heading}${p.tasks.length?groups+btTaskPager(slice,'btTaskPage'):empty('尚无回测任务','创建 READY 数据集并明确选择一份或多份本币种策略。')}</section>`;
}
function btTaskDemoTools(s,p){const reason=btSlotReason(s,p),running=p.tasks.filter(t=>t.children.some(c=>c.status==='运行中')),eligible=running.length?running:!slot(s)?p.tasks.filter(t=>t.children.some(c=>c.status==='排队')):[];
 return `<section class="section bt-task-demo" data-rev="${esc(s.rev)}" data-sym="${esc(p.symbol)}" data-scenario="${esc(scenarioId)}"><div class="section-title"><h2>预置历史推进</h2><small>${esc(symName(p))}</small></div>${note(reason[1])}${eligible.length?`<div class="bt-task-demo-controls">${sel('btDemoTask','本地演示目标任务',eligible.map(t=>[t.id,t.id+' · '+(t.children.some(c=>c.status==='运行中')?'运行中':'排队')]),eligible[0].id)}${btn('推进预置历史','advanceTask','','small','play')}</div>`:''}${note('仅推进原合成情景的下一步，不是正式任务启动、手动调度、抢占或优先级操作。不会推进其他交易对任务。')}</section>`;
}

// UX05-B: bounded dataset presentation. Read-only references use exactly the original transition guard.
const BT_DATASET_PAGE_SIZE=30;
const btDatasetPages=new Map();
function btDatasetRefs(p,d){
 const tasks=p.tasks.filter(t=>t.dataset===d.id),active=tasks.filter(t=>t.children.some(c=>['排队','运行中','待核'].includes(c.status)));
 return {tasks,active,ended:tasks.length-active.length,results:tasks.reduce((n,t)=>n+t.children.filter(c=>c.result).length,0)};
}
function btDatasetById(p,id){const ds=p?.datasets.filter(d=>d.id===id)||[];need(ds.length===1,'原数据集不存在或身份待核');return ds[0];}
function btDatasetRange(d){return `${d.start??'—'} — ${d.end??'—'}`;}
function btDatasetPageKey(p){return JSON.stringify([scenarioId,p.symbol]);}
function btDatasetIcon(label,action,d,ico,cls=''){return `<button type="button" class="btn icon row-icon ${cls}" data-action="${esc(action)}" data-id="${esc(d.id)}" aria-label="${esc(label)}" title="${esc(label)}">${icon(ico)}</button>`;}
function btDatasetWorkspace(p){
 const ds=p.datasets,ready=ds.filter(d=>d.status==='READY'&&!d.deleted).length,saving=ds.filter(d=>d.status==='保存中'&&!d.deleted).length,deleted=ds.filter(d=>d.deleted).length,other=ds.length-ready-saving-deleted;
 const key=btDatasetPageKey(p),pages=Math.max(1,Math.ceil(ds.length/BT_DATASET_PAGE_SIZE)),page=Math.min(Math.max(0,btDatasetPages.get(key)||0),pages-1);btDatasetPages.set(key,page);
 const rows=ds.slice(page*BT_DATASET_PAGE_SIZE,(page+1)*BT_DATASET_PAGE_SIZE).map(d=>{
  const refs=btDatasetRefs(p,d);
  const title=`<button class="table-link bt-dataset-name" data-action="datasetDetail" data-id="${esc(d.id)}" title="${esc(d.name)}">${esc(d.name)}</button><small class="mono">${esc(d.id)}</small>${d.note?`<small class="bt-dataset-note" title="${esc(d.note)}">${esc(d.note)}</small>`:''}`;
  const quality=`${statePill(d.status)}<small>${d.deleted?'原质量 · ':''}${esc(d.quality||'待核')}</small>`;
  const usage=`<span>${refs.tasks.length} 项任务 · ${refs.results} 个结果</span><small class="${refs.active.length?'warn':'muted'}">${refs.active.length?refs.active.length+' 项活动引用 · 阻止删除':refs.ended?'仅历史引用':'无任务引用'}</small>`;
  const actions=d.deleted?'<small class="muted">保留墓碑</small>':`<div class="actions bt-dataset-actions">${btDatasetIcon('编辑名称和说明','renameDataset',d,'edit')}${d.status==='保存中'?btn('演示保存完成','datasetReady',d.id,'small'):d.status==='READY'?btDatasetIcon(refs.active.length?'查看删除限制':'删除正文','datasetDelete',d,'trash',refs.active.length?'':'danger'):''}</div>`;
  return [title,`<span class="mono">${esc(btDatasetRange(d))}</span><small>终点不含 · 1s</small>`,quality,usage,actions];
 });
 const pager=`<div class="bt-dataset-foot"><small>${ds.length?`${page*BT_DATASET_PAGE_SIZE+1}–${Math.min((page+1)*BT_DATASET_PAGE_SIZE,ds.length)} / ${ds.length} 份数据集`:'0 份数据集'}</small>${pages>1?`<div class="actions">${page>0?btn('上一页','datasetPage',String(page-1),'small'):''}<small>${page+1} / ${pages}</small>${page<pages-1?btn('下一页','datasetPage',String(page+1),'small'):''}</div>`:''}</div>`;
 const summary=`<div class="bt-dataset-heading"><h2>独立 1s 数据集</h2><div class="bt-dataset-counts"><span>READY <b class="${ready?'good':''}">${ready}</b></span><span>保存中 <b class="${saving?'warn':''}">${saving}</b></span><span>正文已删除 <b>${deleted}</b></span>${other?`<span>其他状态 <b>${other}</b></span>`:''}</div></div>`;
 return `<section class="section bt-datasets">${summary}${ds.length?table(['名称 / 身份','固定区间','状态 / 质量','任务引用','操作'],rows)+pager:empty('尚无独立数据集','从上方创建数据集。READY 后才可用于本交易对的回测任务。')}${note('固定 1s 输入独立于 Market 缓存。名称及说明可编辑；区间、身份与内容不可改。删除正文保留历史身份和结果。')}</section>`;
}
function btDatasetDetailBody(p,d){
 const refs=btDatasetRefs(p,d);
 return `<div class="bt-dataset-detail"><div class="bt-dataset-detail-head"><div><small>${esc(symName(p))} · 固定 1s 输入</small><h3>${esc(d.name)}</h3><small class="mono">${esc(d.id)}</small></div>${statePill(d.status)}</div>${kv([['固定区间（终点不含）',btDatasetRange(d)],['数据粒度','1s'],[d.deleted?'原质量记录':'质量记录',d.quality||'待核'],['说明',d.note||'—'],['正文状态',d.deleted?'已删除 · 保留墓碑':d.status==='READY'?'预置 READY':d.status==='保存中'?'预置保存中':'待核']])}<div class="bt-dataset-ref-summary"><span>关联任务 <b>${refs.tasks.length}</b></span><span class="${refs.active.length?'warn':''}">活动引用 <b>${refs.active.length}</b></span><span>已记录结果 <b>${refs.results}</b></span></div>${refs.active.length?notice('排队、运行中或待核任务仍需要正文，当前禁止删除。'):''}${d.deleted?notice('输入正文已删除，原固定配置和结果保留，无法保证精确复现。'):''}${note('本地合成数据集身份；未真实获取 1s 正文、来源证明、内容哈希或保存回执。')}</div>`;
}
function showBtDatasetDetail(pair,id){const d=btDatasetById(pair,id);info('数据集详情',btDatasetDetailBody(pair,d));}
