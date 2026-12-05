'use strict';
/* Optional regression runner: node tests/mock-regression.js from demo/.
 * No dependencies, network, or real-account access. Executes the actual assembled
 * script's model and fixtures, not a second implementation. DOM/storage stubs only
 * permit the original initialization and are not browser or persistence tests.
 */
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const html = fs.readFileSync(path.join(__dirname,'../index.html'),'utf8');
const script = html.split('<script>')[1].split('</script>')[0];
new Function(script);
const cut = script.indexOf("root.addEventListener('click'");
assert(cut > 0, 'Original UI boot seam not found; update the harness deliberately');
const element = {addEventListener(){}};
const documentStub = {querySelector(){return element},addEventListener(){}};
const storageStub = {getItem(){return null},setItem(){}};
const api = new Function('document','window','location','localStorage',script.slice(0,cut)+`
return {fixture,transition,STR,candleSeries,curve,quoteRatio,ratioValues,available,sellReserved,capacity,slot,HISTORY_SIZE};
`)(documentStub,{}, {search:''},storageStub);
const {fixture,transition,STR,candleSeries,curve,quoteRatio,ratioValues,available,sellReserved,slot,HISTORY_SIZE}=api;
const copy=x=>JSON.parse(JSON.stringify(x));
const checks=[];
function check(name,fn){fn();checks.push(name);console.log('PASS '+name)}
function change(s,action,a={},sym='BTC',purpose='real'){
  const before=copy(s);
  const t=transition(s,sym,purpose,action,a);
  assert.deepEqual(s,before,'Input state changed during simulated transition');
  assert.equal(t.state.rev,s.rev+1);
  return t.state;
}
function reject(s,action,a={},sym='BTC',purpose='real',message){
  const before=copy(s);
  assert.throws(()=>transition(s,sym,purpose,action,a),message);
  assert.deepEqual(s,before,'Rejected action mutated source state');
}
function addSource(p,id='MOCK-REG-ST'){
  const z={id,name:id,description:'Regression-only synthetic source',revision:'1',config:STR.validateV4(STR.defaultV4(id))};
  p.strategies.push(z);return z;
}
function run(s,k='real'){return s.pairs.BTC[k]}
function order(s,id,k='real'){return run(s,k).orders.find(o=>o.id===id)}
check('Initial fixture reproducible and independently allocated',()=>{
  const a=fixture(),b=fixture();assert.deepEqual(a,b);
  a.pairs.BTC.strategies[0].config.profit.T=999;
  assert.equal(b.pairs.BTC.strategies[0].config.profit.T,10);
  assert.equal(a.pairs.BTC.snapshots[0].config.profit.T,10);
  assert.equal(a.pairs.BTC.tasks[0].children[0].config.profit.T,10);
});
check('Active cycles, snapshot scopes, and legacy gaps preserved',()=>{
  const s=fixture();assert.deepEqual(Object.keys(s.pairs),['BTC','ETH','SOL']);
  assert(s.pairs.SOL.real===null&&s.pairs.SOL.shadow===null);
  for(const p of Object.values(s.pairs))for(const k of ['real','shadow']){
    const r=p[k];if(!r)continue;
    const scoped=p.snapshots.filter(x=>x.purpose===k&&x.run===r.id);
    assert.equal(scoped.filter(x=>x.id===r.snapshot).length,1);
    for(const q of r.positions)for(const id of [q.buySnap,q.sellSnap])assert.equal(scoped.filter(x=>x.id===id).length,1);
    for(const o of r.orders)assert.equal(scoped.filter(x=>x.id===o.snap).length,1);
    assert.equal(r.schedule,undefined);
  }
});
check('Candle generator deterministic, bounded, chronological and non-mutating',()=>{
  const p=fixture().pairs.BTC,before=copy(p),a=candleSeries(p,0,HISTORY_SIZE);
  assert.equal(HISTORY_SIZE,3072);assert.equal(a.length,HISTORY_SIZE);
  assert.deepEqual(candleSeries(p,0,HISTORY_SIZE),a);assert.deepEqual(p,before);
  assert.equal(a.at(-1).b,p.price);assert(a.every((o,i)=>!i||o.j===a[i-1].j+1));
  for(const o of a){assert(o.lo<=Math.min(o.a,o.b)&&o.hi>=Math.max(o.a,o.b));assert(o.volume>0&&o.quoteVolume>0&&o.takerBuyQuote>=0&&o.takerBuyQuote<=o.quoteVolume);}
  assert(a.some(o=>Math.abs(o.quoteVolume-o.volume*o.b)>1));
});
check('Market gap preserves positions and prevents unsupported moving averages',()=>{
  const p=fixture().pairs.BTC,normal=candleSeries(p,0,170);p.market='近期根存在缺口';const bad=candleSeries(p,0,170);
  assert.deepEqual(bad.map(o=>o.j),normal.map(o=>o.j));
  assert.equal(bad.filter(o=>o.gap).length,3);
  for(const o of bad.filter(o=>o.gap)){assert(o.ma.every(x=>x===null));assert(o.vm.every(x=>x===null));assert.equal(quoteRatio(o),null)}
  const lastGap=bad.findLastIndex(o=>o.gap);assert(bad[lastGap+1].ma.every(x=>x===null));
  assert.equal(bad[lastGap+1].vm[0],null);assert.equal(bad[lastGap+7].ma[1],null);assert(Number.isFinite(bad[lastGap+7].ma[0]));
});
check('Quote amount ratio uses actual synthetic quote fields and rejects unavailable data',()=>{
  assert.equal(quoteRatio({quoteVolume:250,takerBuyQuote:125}),50);
  for(const x of [null,{quoteVolume:0,takerBuyQuote:0},{quoteVolume:20,takerBuyQuote:21},{quoteVolume:20,takerBuyQuote:-1},{quoteVolume:20},{gap:true,quoteVolume:20,takerBuyQuote:10}]){
    assert.equal(quoteRatio(x),null);assert.equal(ratioValues(x).available,false);
  }
  const r=ratioValues({quoteVolume:3,takerBuyQuote:1});assert(r.available);assert.equal(parseFloat(r.buy)+parseFloat(r.sell),100);
});
check('Curve SVG reproducible for same seed and responds to seed change',()=>{
  const a=curve(10000,10342.6,'equity',1);assert(a.includes('预置权益曲线')&&a.includes('<polyline'));
  assert.equal(a,curve(10000,10342.6,'equity',1));assert.notEqual(a,curve(10000,10342.6,'equity',2));
});
check('Quote tick does not create orders, fills, or account movements',()=>{
  const s=fixture(),t=change(s,'tick'),expected=copy(s);expected.rev++;expected.pairs.BTC.tick++;expected.pairs.BTC.price=t.pairs.BTC.price;
  assert.notEqual(t.pairs.BTC.price,s.pairs.BTC.price);assert.deepEqual(t,expected);
});
check('Market gap and recovery change only selected quote quality',()=>{
  const s=fixture(),t=change(s,'marketScene',{value:'block'}),expected=copy(s);expected.rev++;expected.pairs.BTC.market='近期根存在缺口';assert.deepEqual(t,expected);
  const c=change(t,'marketScene',{value:'clear'});expected.rev++;expected.pairs.BTC.market='正常';assert.deepEqual(c,expected);
  reject(t,'sell',{id:'BTC-LB-21',qty:.001,price:68450},'BTC','real',/价格缺证/);
});
check('Public restriction is separate and blocks real write scenario',()=>{
  const s=fixture(),t=change(s,'accountScene',{value:'block'});assert(t.account.restriction);assert.deepEqual(t.pairs,s.pairs);
  reject(t,'sell',{id:'BTC-LB-21',qty:.001,price:68450},'BTC','real',/权限受限/);
  const c=change(t,'accountScene',{value:'clear'});assert.equal(c.account.restriction,'');assert.deepEqual(c.pairs,s.pairs);
});
check('Legacy reconciliation requires evidence, preserves other scopes and frozen history',()=>{
  const s=fixture();reject(s,'legacyCheck',{id:'LEG-002'});
  const t=change(s,'legacyCheck',{id:'LEG-001'});assert.equal(t.account.cash,s.account.cash-200);assert.equal(t.account.assets.BTC,.0329);
  assert.deepEqual(t.account.legacy,s.account.legacy.filter(x=>x.id!=='LEG-001'));assert.deepEqual(t.pairs,s.pairs);
});
check('Unknown buy order preserves reservation and rejects cancellation',()=>{
  const s=fixture(),t=change(s,'orderUnknown',{id:'BTC-O-120'});assert.equal(order(t,'BTC-O-120').status,'结果未知');
  assert.equal(available(run(t)),available(run(s)));assert.equal(order(t,'BTC-O-120').reserve,1000);assert.deepEqual(run(t).positions,run(s).positions);
  reject(t,'cancel',{id:'BTC-O-120'});const c=change(t,'orderCheck',{id:'BTC-O-120'});assert.deepEqual(c.pairs.BTC.real.orders,s.pairs.BTC.real.orders);
});
check('Partial sell cancellation preserves fill, fee, other orders and positions',()=>{
  const s=fixture(),t=change(s,'cancel',{id:'BTC-O-121'}),o=order(t,'BTC-O-121');
  assert.equal(o.status,'部分成交 · 余量取消');assert.equal(o.reserve,0);assert.equal(o.filled,.004);assert.equal(o.fee,order(s,'BTC-O-121').fee);
  assert.equal(sellReserved(run(t),'BTC-LB-18'),0);assert.deepEqual(run(t).positions,run(s).positions);
  assert.deepEqual(run(t).orders.filter(o=>o.id!=='BTC-O-121'),run(s).orders.filter(o=>o.id!=='BTC-O-121'));
});
check('Manual sell creates a pending order without booking a fill',()=>{
  const s=fixture(),t=change(s,'sell',{id:'BTC-LB-21',qty:.001,price:68450});const o=run(t).orders[0];
  assert.equal(o.filled,0);assert.equal(o.status,'未成交');assert.equal(o.reserve,.001);assert.equal(o.snap,run(s).positions[1].sellSnap);
  assert.deepEqual(run(t).positions,run(s).positions);assert.equal(run(t).cash,run(s).cash);assert.deepEqual(t.account,s.account);
});
check('Print adds only temporary observation; restart keeps orders and key records',()=>{
  const s=fixture(),t=change(s,'print');assert.equal(run(t).events.length,run(s).events.length+1);assert.deepEqual(run(t).records,run(s).records);
  assert.deepEqual(run(t).orders,run(s).orders);const u=change(t,'reboot');assert.equal(run(u).events.length,0);assert(run(u).recovery);assert.deepEqual(run(u).records,run(t).records);assert.deepEqual(run(u).orders,run(t).orders);
  reject(u,'print');const gap=change(u,'marketScene',{value:'block'});reject(gap,'recover');
  const c=change(u,'recover');assert.equal(run(c).recovery,false);assert.equal(run(c).phase,run(u).phase);
});
check('Shadow funding and ending never transfer real account or REAL state',()=>{
  const s=fixture(),t=change(s,'fund',{kind:'add',amount:100},'BTC','shadow');assert.deepEqual(t.account,s.account);assert.deepEqual(run(t),run(s));assert.equal(run(t,'shadow').cash,run(s,'shadow').cash+100);
  const end=change(t,'end',{},'BTC','shadow');assert.equal(run(end,'shadow'),null);assert.deepEqual(end.account,s.account);assert.deepEqual(run(end),run(s));assert.equal(end.pairs.BTC.simHistory[0].id,run(t,'shadow').id);
});
check('REAL initialization fixes plan and debit only; Shadow remains virtual',()=>{
  const s=fixture(),z=addSource(s.pairs.SOL);const a={strategy:z.id,capital:'100',budget:'10',target:'3',interval:'15'};
  const t=change(s,'init',a,'SOL','real'),r=t.pairs.SOL.real;assert.equal(r.started,null);assert.equal(r.schedule.intervalUs,'15000000');assert.equal(r.schedule.anchorAt,null);assert.equal(t.account.cash,s.account.cash-100);assert.equal(t.pairs.SOL.shadow,null);
  const h=change(s,'init',{...a,interval:'12.5',buyFee:'.08',sellFee:'.08'},'SOL','shadow');assert.equal(h.pairs.SOL.shadow.schedule.intervalUs,'12500000');assert(h.pairs.SOL.shadow.schedule.anchorAt);assert.deepEqual(h.account,s.account);assert.equal(h.pairs.SOL.real,null);
  reject(s,'init',{...a,strategy:'SOL-ST1'},'SOL','real',/版本未核/);
});
check('Application preview honors the designated synthetic share-proof seam',()=>{
  const s=fixture(),p=s.pairs.BTC,r=p.real,z=addSource(p);r.phase='已暂停';r.roundFence='CLOSED';
  const key=JSON.stringify([p.symbol,'real',r.id]),a={type:'SOURCE',sourceId:z.id,expectedRevision:'1',selected:['BTC-LB-21']},before=copy(p);
  const v=STR.buildApplication(p,'real',key,a);assert.equal(v.outcome,'APPLIED');assert.deepEqual(v.changed,['BTC-LB-21']);assert.deepEqual(p,before);
  assert.throws(()=>STR.buildApplication(p,'real',key,{...a,selected:['BTC-LB-18','BTC-LB-21']}),/尚未结清/);assert.deepEqual(p,before);
  p.real.positions.find(x=>x.id==='BTC-LB-21').cashCost+=1;assert.throws(()=>STR.buildApplication(p,'real',key,a),/未取得完整原经济/);
});
check('Dataset fixture and task result remain fixed; active reference prevents deletion',()=>{
  const s=fixture(),p=s.pairs.BTC,z=addSource(p),z2=addSource(p,'MOCK-REG-ST2');
  const a={dataset:'BTC-D-001',start:'2026-11-01',end:'2026-11-08',strategies:[z.id,z2.id],capital:10000,budget:1000,target:6,buyFee:.08,sellFee:.08,interval:'20'};
  const t=change(s,'task',a),task=t.pairs.BTC.tasks[0];assert.equal(task.children.length,2);assert.equal(task.schedule.intervalUs,'20000000');assert(task.children.every(x=>x.status==='排队'&&x.result===null));
  reject(t,'datasetDelete',{id:'BTC-D-001'});t.pairs.BTC.strategies.find(x=>x.id===z.id).name='Renamed';assert.equal(task.children[0].name,z.name);
  assert.deepEqual(t.account,s.account);assert.deepEqual(t.pairs.BTC.real,s.pairs.BTC.real);
});
check('Backtest progression holds one global slot and releases on completion',()=>{
  const s=fixture(),z=addSource(s.pairs.BTC),a={dataset:'BTC-D-001',start:'2026-11-01',end:'2026-11-08',strategies:[z.id],capital:10000,budget:1000,target:6,buyFee:.08,sellFee:.08,interval:'15'};
  let t=change(s,'task',a);const first=t.pairs.BTC.tasks[0].id;t=change(t,'task',a);const second=t.pairs.BTC.tasks[0].id;
  t=change(t,'advanceTask',{id:first});assert(slot(t));reject(t,'advanceTask',{id:second},'BTC','real',/历史槽忙/);
  t=change(t,'advanceTask',{id:first});assert.equal(t.pairs.BTC.tasks.find(x=>x.id===first).children[0].progress,50);
  t=change(t,'advanceTask',{id:first});assert.equal(t.pairs.BTC.tasks.find(x=>x.id===first).children[0].status,'已完成');assert(!slot(t));
  t=change(t,'advanceTask',{id:second});assert(slot(t));assert.deepEqual(t.account,s.account);assert.deepEqual(t.pairs.BTC.real,s.pairs.BTC.real);
});
console.log(JSON.stringify({status:'PASS',count:checks.length,checks,limitations:['Node model harness with DOM/storage stubs; no browser or real cross-window persistence verification','Asserts original synthetic prototype behavior only; not formal V4 execution or economic validation','New regression inputs are test-only; default UI fixture unchanged']},null,2));
