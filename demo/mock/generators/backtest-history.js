/* UX05-G: bounded, reproducible summary fixtures, not history acquisition or an execution engine.
 * Only the rich-backtest scenario consumes these records. All pages read the same
 * dataset/task/fixed configuration/result identities. No 1s bodies or fills are invented.
 */
const RICH_BT_SPECS=Object.freeze([
 Object.freeze({symbol:'BTC',seed:60507,datasets:36,tasks:12,sources:24,capital:10000,budget:1000}),
 Object.freeze({symbol:'ETH',seed:70507,datasets:8,tasks:3,sources:6,capital:8000,budget:800}),
 Object.freeze({symbol:'SOL',seed:80507,datasets:5,tasks:2,sources:4,capital:5000,budget:500})
]);
function richBacktestHistory(p,spec){
 const {symbol,capital,budget}=spec,pad=i=>String(i).padStart(3,'0'),date=i=>new Date(Date.UTC(2026,7,25)+i*86400000).toISOString().slice(0,10);
 let seed=spec.seed;const rand=n=>{seed=(Math.imul(seed,1664525)+1013904223)>>>0;return seed%n;};
 const original=p.strategies[0].config,variants=['趋势确认','均线回吐','量额确认','稳健退出','短周期观察','区间过滤'];
 p.strategies=Array.from({length:spec.sources},(_,i)=>{
  const id=symbol+'-BTS-'+pad(i+1),config=JSON.parse(JSON.stringify(original).replaceAll(symbol+'-V4START-',id+'-'));
  config.takeProfit.target=String(6+2*i);
  config.signalGroup.members[1].params.thresholdPercent=String(51+(i%10));
  return {id,name:variants[i%variants.length]+' · '+pad(i+1),revision:'1',description:'固定种子回测演示源配置；仅合成样本，不代表策略效果。',config};
 });
 p.datasets=Array.from({length:spec.datasets},(_,i)=>{
  const start=date(i*2),end=date(i*2+7+(i%3)*7),deleted=i===2||i>3&&i%11===0,saving=i===3||i>3&&i%13===0;
  return {id:symbol+'-BTD-'+pad(i+1),name:(i===0?'多策略对照':i===1?'执行与排队':deleted?'历史输入':saving?'待保存输入':'历史区间')+' · '+start.slice(5),start,end,status:deleted?'正文已删除':saving?'保存中':'READY',quality:saving?'待核 · 1s':'完整 · 1s（预置记录）',note:'固定合成输入身份；未实际下载 1s 正文。',deleted};
 });
 function result(t,i,kind='normal'){
  if(kind==='empty')return {equity:t.capital,pnl:0,nav:1,drawdown:0,trades:0,held:0};
  // The synthetic checkpoint summary is generated once and kept in the task.
  // NAV/PnL/equity agree; drawdown is derived from bounded synthetic checkpoints,
  // not from the separate illustrative curve shown by the existing renderer.
  const bp=kind==='loss'?-(120+rand(480)):kind==='gain'?160+rand(600):rand(1201)-450;
  const pnl=rnd(t.capital*bp/10000,2),equity=rnd(t.capital+pnl,2),nav=equity/t.capital;
  const peak=t.capital*(1+(30+rand(500))/10000),dip=peak*(1-(30+rand(450))/10000);
  const drawdown=rnd((peak-Math.min(dip,equity))/peak,8),trades=4+rand(45);
  const held=i%4===0?0:rnd(Math.min(equity*.15,t.budget*(.25+rand(61)/100))/p.price,8);
  const r={equity,pnl,nav,drawdown,trades,held};
  return kind==='missing'?{...r,equity:null,pnl:null,nav:null}:r;
 }
 const historyInputs=p.datasets.filter(x=>x.status==='READY'&&x.id!==p.datasets[1].id);
 p.tasks=Array.from({length:spec.tasks},(_,i)=>{
  // A single live synthetic historical slot: BTC task 002. Queues may wait
  // across symbols, and a missing estimate is NOT a second execution owner.
  const active=i===1,d=active?p.datasets[1]:i===2?p.datasets[2]:i===0?p.datasets[0]:historyInputs[(i-2)%historyInputs.length];
  const id=symbol+'-BTT-'+pad(i+1),t={id,dataset:d.id,start:d.start,end:d.end,capital,budget,target:6,buyFee:.08,sellFee:.08,schedule:{seconds:'15',intervalUs:'15000000',revision:'1',anchorAt:new Date(d.start+'T00:00:00+08:00').toISOString()},at:'2026-11-29 '+String(18-Math.floor(i/3)).padStart(2,'0')+':'+String(50-(i%3)*15).padStart(2,'0')+':00 +08:00',children:[]};
  const n=i===0?spec.sources:active?3:2;
  t.children=Array.from({length:n},(_,j)=>{
   const st=p.strategies[(i===0?j:i+j)%p.strategies.length],c={id:symbol+'-BTR-'+pad(i+1)+'-'+pad(j+1),name:st.name,sourceStrategyId:st.id,sourceRevision:st.revision,config:CP(st.config),status:'已完成',progress:100,result:null};
   if(active){c.status=symbol==='BTC'&&j===0?'运行中':'排队';c.progress=c.status==='运行中'?50:0;return c;}
   if(i===0&&j===3){c.status='已取消';c.progress=50;c.result=result(t,j,'gain');return c;}
   if(i===0&&j===4){c.status='失败';c.progress=35;return c;}
   c.result=result(t,j,i===0&&j===0?'gain':i===0&&j===1?'loss':i===0&&j===2?'empty':i===0&&j===5?'missing':'normal');return c;
  });return t;
 });
}
