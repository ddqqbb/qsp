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
return {fixture,transition,STR,candleSeries,curve,quoteRatio,ratioValues,available,sellReserved,capacity,slot,HISTORY_SIZE,scenarioFixture,scenarioKey,scenarioFromSearch,scenarioStateMatches,scenarioWindowName,scenarioSearch};
`)(documentStub,{}, {search:'?scenario=default'},storageStub);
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
// UX02-A: data-only scenario checks, in addition to the original 19 checks.
check('New entry selects rich trading; explicit original retains key and exact fixture',()=>{
  assert.equal(api.scenarioFromSearch(''),'rich-trading');assert.equal(api.scenarioFromSearch('?scenario=default'),'default');assert.equal(api.scenarioKey('default'),'qsp-ui-demo-str05b-preview-v1');
  assert.deepEqual(api.scenarioFixture('default'),fixture());assert(api.scenarioStateMatches('default',fixture()));
});
check('V4 start has deterministic, independent valid source configurations',()=>{
  const a=api.scenarioFixture('v4-start'),b=api.scenarioFixture('v4-start');assert.deepEqual(a,b);assert.equal(a.demoScenario,'v4-start');assert.equal(a.account.cash,15000);assert.equal(a.account.legacy.length,0);assert.deepEqual(a.account.assets,{});assert.equal(a.account.newOnly,0);
  for(const p of Object.values(a.pairs)){assert.equal(p.real,null);assert.equal(p.shadow,null);for(const k of ['snapshots','history','simHistory','datasets','tasks'])assert.deepEqual(p[k],[]);assert.equal(p.strategies.length,1);const z=p.strategies[0];assert.equal(z.revision,'1');assert.deepEqual(STR.validateV4(z.config),STR.validateV4(STR.defaultV4(p.symbol+'-V4START')));assert.equal(STR.sourceCompatibility(z).state,'ok');}
  a.pairs.BTC.strategies[0].config.takeProfit.target='11';assert.equal(b.pairs.BTC.strategies[0].config.takeProfit.target,'10');assert.equal(a.pairs.ETH.strategies[0].config.takeProfit.target,'10');assert.equal(fixture().pairs.BTC.strategies[0].config.formatVersion,undefined);
});
check('Scenario keys, URL and popup names preserve default and isolate new workspace',()=>{
  assert.notEqual(api.scenarioKey('default'),api.scenarioKey('v4-start'));assert.equal(api.scenarioFromSearch('?scenario=v4-start&symbol=BTC'),'v4-start');assert.equal(api.scenarioFromSearch('?scenario=../../other'),null);assert.throws(()=>api.scenarioKey('toString'));
  assert.equal(api.scenarioWindowName('BTC','default'),'qsp_r02_BTC');assert.notEqual(api.scenarioWindowName('BTC','default'),api.scenarioWindowName('BTC','v4-start'));assert.equal(api.scenarioSearch('BTC','portfolio','v4-start'),'symbol=BTC&entry=portfolio&scenario=v4-start');
});
check('Stored data must match scenario marker and structural identity',()=>{
  const s=api.scenarioFixture('v4-start');assert(api.scenarioStateMatches('v4-start',s));assert(!api.scenarioStateMatches('default',s));assert(!api.scenarioStateMatches('v4-start',fixture()));assert(!api.scenarioStateMatches('v4-start',{...s,pairs:{BTC:{}}}));assert(!api.scenarioStateMatches('default',{...fixture(),rev:-1}));
});
check('V4 fixture initialization uses original transitions and distinct purposes',()=>{
  const s=api.scenarioFixture('v4-start'),a={strategy:'BTC-V4-ST-01',capital:'5000',budget:'1000',target:'5',interval:'15'};
  const t=change(s,'init',a),r=t.pairs.BTC.real;assert.equal(t.demoScenario,'v4-start');assert.equal(t.account.cash,10000);assert.equal(r.phase,'待启动');assert.equal(r.started,null);assert.equal(r.schedule.anchorAt,null);assert.equal(r.schedule.intervalUs,'15000000');assert.deepEqual(r.orders,[]);assert.equal(t.pairs.BTC.snapshots[0].sourceRevision,'1');
  const u=change(t,'init',{...a,buyFee:'.08',sellFee:'.08'},'BTC','shadow');assert.deepEqual(u.account,t.account);assert.deepEqual(u.pairs.BTC.real,r);assert(u.pairs.BTC.shadow.schedule.anchorAt);assert.equal(u.pairs.BTC.snapshots.length,2);
});
check('New V4 observation identifies fixed snapshot without invented signal outcomes',()=>{
  const s=api.scenarioFixture('v4-start'),a={strategy:'BTC-V4-ST-01',capital:'5000',budget:'1000',target:'5',interval:'15'};const t=change(s,'init',a);const r=t.pairs.BTC.real;r.started='2026-12-05';r.phase='运行中';r.schedule.anchorAt='2026-12-05T00:00:00.000Z';
  const u=change(t,'print');const e=u.pairs.BTC.real.events.at(-1);assert(e.msg.includes(r.snapshot)&&e.msg.includes('正式信号结果未执行'));assert(!/S01 TRUE|S03 FALSE|S08 TRUE|SIG-0[123] (TRUE|FALSE)/.test(e.msg));assert.deepEqual(u.pairs.BTC.real.orders,r.orders);assert.deepEqual(u.account,t.account);assert.deepEqual(u.pairs.BTC.real.records,r.records);
});
// Exercise real initialization with explicit URL and existing records, without native browser IO.
function bootScenario(search,initial={},fail=false){
 const data=new Map(Object.entries(initial)),writes=[];const storage={getItem:k=>data.get(k)??null,setItem:(k,v)=>{if(fail)throw Error('quota');writes.push(k);data.set(k,String(v));}};
 const a=new Function('document','window','location','localStorage',script.slice(0,cut)+`\nreturn {scenarioId,KEY,state,view,stored,storageProblem,scenarioRouteWarning,write};`)(documentStub,{}, {search},storage);
 return {...a,data,writes};
}
check('Boot with saved legacy default never rewrites old state',()=>{
 const key=api.scenarioKey('default'),s=fixture();s.rev=12;s.pairs.BTC.tick=2;const raw=JSON.stringify(s),a=bootScenario('?symbol=BTC&scenario=default',{[key]:raw});assert.equal(a.scenarioId,'default');assert.equal(a.view.sym,'BTC');assert.deepEqual(a.state,s);assert.deepEqual(a.writes,[]);assert.equal(a.data.get(key),raw);
});
check('Explicit scenario URL loads only its existing saved record',()=>{
 const k=api.scenarioKey('v4-start'),d=api.scenarioKey('default'),s=api.scenarioFixture('v4-start');s.rev=9;s.pairs.BTC.price=68000;const old=JSON.stringify(fixture());const a=bootScenario('?symbol=BTC&entry=portfolio&scenario=v4-start',{[k]:JSON.stringify(s),[d]:old});assert.equal(a.scenarioId,'v4-start');assert.equal(a.KEY,k);assert.equal(a.view.sym,'BTC');assert.equal(a.view.page,'portfolio');assert.deepEqual(a.state,s);assert.deepEqual(a.writes,[]);assert.equal(a.data.get(d),old);
});
check('Mismatched scope or invalid saved JSON stays intact during boot',()=>{
 const k=api.scenarioKey('v4-start'),wrong=JSON.stringify(fixture());for(const raw of [wrong,'{broken']){const a=bootScenario('?scenario=v4-start',{[k]:raw});assert.equal(a.state.demoScenario,'v4-start');assert(!a.stored);assert(a.storageProblem.includes('未覆盖'));assert.equal(a.data.get(k),raw);assert.deepEqual(a.writes,[]);a.write();assert.equal(a.data.get(k),raw);}
});
check('Unknown URL parameters do not create arbitrary storage keys',()=>{
 const a=bootScenario('?scenario=unrecognized');assert.equal(a.scenarioId,'default');assert(a.scenarioRouteWarning.includes('未知情景'));assert.deepEqual(a.writes,[]);
});
// M01: only preferred route changes. No migration or cross-scenario writes.
check('M01 bare route uses compatible rich sources and leaves existing original bytes untouched',()=>{
 const old=fixture(),oldKey=api.scenarioKey('default'),richKey=api.scenarioKey('rich-trading');old.rev=13;old.pairs.BTC.tick=2;const raw=JSON.stringify(old),a=bootScenario('',{[oldKey]:raw});assert.equal(a.scenarioId,'rich-trading');assert.equal(a.KEY,richKey);assert.deepEqual(a.state,api.scenarioFixture('rich-trading'));assert.equal(a.data.get(oldKey),raw);assert.deepEqual(a.writes,[richKey]);for(const p of Object.values(a.state.pairs))for(const z of p.strategies){assert.equal(STR.sourceCompatibility(z).state,'ok');assert.deepEqual(STR.validateV4(z.config),z.config);}
 const s=api.scenarioFixture('rich-trading');s.rev=15;s.pairs.BTC.tick=3;const progressed=JSON.stringify(s),b=bootScenario('?symbol=BTC',{[oldKey]:raw,[richKey]:progressed});assert.deepEqual(b.state,s);assert.equal(b.view.sym,'BTC');assert.deepEqual(b.writes,[]);assert.equal(b.data.get(oldKey),raw);
});
check('M01 explicit route round trips all four original namespaces; legacy warnings remain',()=>{
 const ids=['default','v4-start','rich-trading','rich-backtest'];for(const id of ids){const q=api.scenarioSearch('BTC','portfolio',id);assert.equal(new URLSearchParams(q).get('scenario'),id);assert.equal(api.scenarioFromSearch('?'+q),id);assert.equal(api.scenarioFromSearch('?'+api.scenarioSearch('','',id)),id);}assert.equal(api.scenarioSearch('BTC','portfolio','default'),'symbol=BTC&entry=portfolio&scenario=default');for(const p of Object.values(fixture().pairs))for(const z of p.strategies)assert.equal(STR.sourceCompatibility(z).state,'unknown');
});
// UX02-B: independent reconstruction from generated fill facts. No reuse of generator arithmetic.
const near=(a,b,message)=>assert(Math.abs(a-b)<1e-7,message||`${a} != ${b}`);
const rich=()=>api.scenarioFixture('rich-trading');
const richRuns=s=>Object.values(s.pairs).flatMap(p=>['real','shadow'].filter(k=>p[k]).map(k=>({p,k,r:p[k]})));
check('Rich fixture is reproducible, bounded and isolated from original and V4 start',()=>{
 const a=rich(),b=rich(),d=fixture(),v=api.scenarioFixture('v4-start');assert.deepEqual(a,b);assert.equal(a.demoScenario,'rich-trading');assert.equal(a.account.identity,'SPOT · QSP-DEMO-RICH');assert.equal(a.account.legacy.length,0);assert.equal(a.pairs.SOL.real,null);assert.equal(a.pairs.SOL.shadow,null);assert.equal(a.pairs.ETH.shadow,null);assert.equal(richRuns(a).length,3);assert.equal(a.pairs.BTC.real.orders.length,246);assert.equal(a.pairs.ETH.real.orders.length,47);assert.equal(a.pairs.BTC.shadow.orders.length,58);
 a.pairs.BTC.real.orders[0].status='changed';assert.notEqual(a.pairs.BTC.real.orders[0].status,b.pairs.BTC.real.orders[0].status);assert.deepEqual(fixture(),d);assert.deepEqual(api.scenarioFixture('v4-start'),v);assert(JSON.stringify(b).length<700000);
});
check('Three scenario storage and window names remain distinct; rich bootstrap restores only its own bytes',()=>{
 const ids=['default','v4-start','rich-trading'],keys=ids.map(api.scenarioKey);assert.equal(new Set(keys).size,3);assert.equal(new Set(ids.map(x=>api.scenarioWindowName('BTC',x))).size,3);assert.equal(api.scenarioSearch('BTC','portfolio','rich-trading'),'symbol=BTC&entry=portfolio&scenario=rich-trading');
 const s=rich(),base=JSON.stringify(fixture()),v4=JSON.stringify(api.scenarioFixture('v4-start'));s.rev=8;const raw=JSON.stringify(s),a=bootScenario('?scenario=rich-trading&symbol=BTC&entry=portfolio',{[keys[0]]:base,[keys[1]]:v4,[keys[2]]:raw});assert.equal(a.scenarioId,'rich-trading');assert.equal(a.KEY,keys[2]);assert.equal(a.view.page,'portfolio');assert.deepEqual(a.state,s);assert.deepEqual(a.writes,[]);assert.equal(a.data.get(keys[0]),base);assert.equal(a.data.get(keys[1]),v4);
 assert(api.scenarioStateMatches('rich-trading',s));assert(!api.scenarioStateMatches('default',s));assert(!api.scenarioStateMatches('v4-start',s));const bad=bootScenario('?scenario=rich-trading',{[keys[2]]:v4});assert(!bad.stored);bad.write();assert.equal(bad.data.get(keys[2]),v4);
});
check('All rich sources and fixed snapshots are valid V4 and scoped to the correct run',()=>{
 const s=rich();for(const p of Object.values(s.pairs)){assert.equal(p.strategies.length,2);for(const z of p.strategies)assert.equal(STR.sourceCompatibility(z).state,'ok');}
 for(const {p,k,r} of richRuns(s)){assert(STR.scheduleReady(r));const snaps=p.snapshots.filter(x=>x.purpose===k&&x.run===r.id);assert.equal(snaps.length,2);for(const x of snaps){assert.deepEqual(STR.validateV4(x.config),x.config);assert.equal(x.sourceRevision,'1');assert.deepEqual(x.config,p.strategies.find(z=>z.id===x.source).config);}assert.equal(r.snapshot,snaps[1].id);assert.notEqual(snaps[0].id,snaps[1].id);for(const o of r.orders){assert.equal(STR.runSnapshot(p,k,r,o.snap).id,o.snap);}for(const q of r.positions){assert(STR.runSnapshot(p,k,r,q.buySnap));assert(STR.runSnapshot(p,k,r,q.sellSnap));}}
});
check('Every seeded order and Fill has a unique immutable sample identity, exact aggregate, scope and chronology',()=>{
 const seen=new Set(),s=rich();for(const {p,k,r} of richRuns(s))for(const o of r.orders){assert(!seen.has(o.id));seen.add(o.id);assert(o.qty>0&&o.filled>=0&&o.filled<=o.qty);const fills=o.demoFills;assert(Array.isArray(fills));near(fills.reduce((n,f)=>n+f.qty,0),o.filled);let fees=0;for(const f of fills){assert(!seen.has(f.id));seen.add(f.id);assert.equal(f.orderId,o.id);assert.equal(f.symbol,p.symbol);assert.equal(f.purpose,k);assert.equal(f.runId,r.id);assert.equal(f.position,o.position);assert.equal(f.snapshot,o.snap);assert.equal(f.side,o.side);assert(f.qty>0&&f.at>=o.at);assert.equal(f.price,o.price);near(f.quote,f.qty*f.price);assert.equal(f.feeAsset,k==='real'?'BNB':'USDT');near(f.feeValue,f.feeQty*(k==='real'?600:1));fees+=f.feeQty;}if(fills.length){near(Number(o.fee.split(' ')[0]),fees);assert.equal(o.fee.split(' ')[1],k==='real'?'BNB':'USDT');}else assert.equal(o.fee,'待成交');assert(o.at>=r.started);if(o.position)assert.equal(r.positions.filter(q=>q.id===o.position).length,1);}
});
check('Rich status distribution includes both open and terminal orders, with correct remaining reserves',()=>{
 const s=rich();for(const {p,k,r} of richRuns(s)){const states=new Set(r.orders.map(o=>o.status));for(const x of ['未成交','部分成交','结果未知','已成交','已取消','部分成交 · 余量取消'])assert(states.has(x),x);let buyReserve=0;for(const o of r.orders){const active=['未成交','部分成交','结果未知'].includes(o.status);if(!active){assert.equal(o.reserve,0);continue;}const remain=o.qty-o.filled;assert(remain>0);const expected=o.side==='卖出'?remain:remain*o.price*(k==='real'?1:1.001);near(o.reserve,expected);if(o.side==='买入')buyReserve+=o.reserve;}near(reservedAmount(r),buyReserve);assert(available(r)>0);assert(api.capacity(r)<=r.target);for(const q of r.positions)assert(sellReserved(r,q.id)<=q.qty+1e-9);}
});
function reservedAmount(r){return r.cash-available(r);}
check('Independently reconstruct each remaining share quantity, cash cost and full economic cost from Fills',()=>{
 const s=rich();for(const {p,k,r} of richRuns(s)){for(const q of r.positions){const orders=r.orders.filter(o=>o.position===q.id),buy=orders.filter(o=>o.side==='买入').flatMap(o=>o.demoFills),sell=orders.filter(o=>o.side==='卖出').flatMap(o=>o.demoFills);assert.equal(orders.filter(o=>o.side==='买入').length,1);const bq=buy.reduce((n,f)=>n+f.qty,0),sq=sell.reduce((n,f)=>n+f.qty,0),bval=buy.reduce((n,f)=>n+f.quote,0),fee=buy.reduce((n,f)=>n+f.feeValue,0);assert(bq>0&&sq<=bq+1e-9);near(q.qty,bq-sq);near(q.vwap,bval/bq);near(q.cashCost,(bval+(k==='real'?0:fee))*(q.qty/bq));near(q.econ,(bval+fee)*(q.qty/bq));assert.equal(q.budget,1000);assert(q.cashCost>=0&&q.econ>=q.cashCost);if(q.qty===0)assert.equal(sellReserved(r,q.id),0);}}
});
check('Reconstruct run principal, retained cash profit and realized full net profit; only REAL consumes public BNB',()=>{
 const s=rich();let allBnb=0,allocated=0;for(const {p,k,r} of richRuns(s)){let cash=0,net=0,bnb=0,feeValue=0;for(const q of r.positions){const os=r.orders.filter(o=>o.position===q.id),b=os.filter(o=>o.side==='买入').flatMap(o=>o.demoFills),x=os.filter(o=>o.side==='卖出').flatMap(o=>o.demoFills);const qty=b.reduce((n,f)=>n+f.qty,0),sold=x.reduce((n,f)=>n+f.qty,0),bv=b.reduce((n,f)=>n+f.quote,0),bf=b.reduce((n,f)=>n+f.feeValue,0),sv=x.reduce((n,f)=>n+f.quote,0),sf=x.reduce((n,f)=>n+f.feeValue,0);cash+=sv-(k==='real'?0:sf)-(bv+(k==='real'?0:bf))*sold/qty;net+=sv-sf-(bv+bf)*sold/qty;}
 const fills=r.orders.flatMap(o=>o.demoFills);if(k==='real'){bnb=fills.reduce((n,f)=>n+f.feeQty,0);feeValue=fills.reduce((n,f)=>n+f.feeValue,0);allBnb+=bnb;allocated+=r.capital;}near(r.bnb,bnb);near(r.bnbValue,feeValue);near(r.cash,r.capital-r.positions.reduce((n,q)=>n+q.cashCost,0));near(r.profit,cash);near(r.pnl,net);assert(r.profit>=r.pnl-1e-8);assert(r.high>=1);}
 near(s.account.cash,50000-allocated);near(s.account.bnb,5-allBnb);assert.deepEqual(s.account.assets,{});assert.equal(s.account.newOnly,0);
});
check('Rich partial cancellation preserves prior Fill, costs, fee and every unrelated order',()=>{
 const s=rich(),r=s.pairs.BTC.real,o=r.orders.find(x=>x.side==='卖出'&&x.status==='部分成交'),t=change(s,'cancel',{id:o.id}),n=t.pairs.BTC.real,z=n.orders.find(x=>x.id===o.id);assert.equal(z.status,'部分成交 · 余量取消');assert.equal(z.reserve,0);assert.equal(z.filled,o.filled);assert.deepEqual(z.demoFills,o.demoFills);assert.equal(z.fee,o.fee);assert.deepEqual(n.positions,r.positions);assert.equal(n.cash,r.cash);assert.deepEqual(n.orders.filter(x=>x.id!==o.id),r.orders.filter(x=>x.id!==o.id));assert.deepEqual(t.account,s.account);assert.deepEqual(t.pairs.BTC.shadow,s.pairs.BTC.shadow);
});
check('Unknown order retains reserve and Fill evidence; original lookup is required before cancellation',()=>{
 const s=rich(),r=s.pairs.BTC.real,o=r.orders.find(x=>x.status==='结果未知'&&x.filled>0);assert(o);reject(s,'cancel',{id:o.id});const t=change(s,'orderCheck',{id:o.id}),n=t.pairs.BTC.real.orders.find(x=>x.id===o.id);assert.equal(n.status,'部分成交');assert.equal(n.reserve,o.reserve);assert.deepEqual(n.demoFills,o.demoFills);near(available(t.pairs.BTC.real),available(r));assert.deepEqual(t.pairs.BTC.real.positions,r.positions);assert.deepEqual(t.account,s.account);
});
check('Rich manual order is not a new Fill; over-reserve attempt is rejected and Shadow stays isolated',()=>{
 const s=rich(),r=s.pairs.BTC.shadow,q=r.positions.find(x=>x.qty>0&&!x.locked&&sellReserved(r,x.id)===0);const a={id:q.id,qty:q.qty/2,price:s.pairs.BTC.price};const t=change(s,'sell',a,'BTC','shadow'),o=t.pairs.BTC.shadow.orders[0];assert.equal(o.status,'未成交');assert.equal(o.filled,0);assert.equal(o.demoFills,undefined);assert.equal(o.reserve,a.qty);assert.deepEqual(t.pairs.BTC.shadow.positions,r.positions);assert.deepEqual(t.pairs.BTC.real,s.pairs.BTC.real);assert.deepEqual(t.account,s.account);reject(s,'sell',{...a,qty:q.qty+1},'BTC','shadow');
});
check('Rich fixed configuration observation never creates a formal signal or Fill; no automatic proof for rebind',()=>{
 const s=rich(),t=change(s,'print'),r=s.pairs.BTC.real;assert.deepEqual(t.pairs.BTC.real.orders,r.orders);assert(t.pairs.BTC.real.events.at(-1).msg.includes('正式信号结果未执行'));assert.deepEqual(t.account,s.account);const p=s.pairs.BTC;r.phase='已暂停';r.roundFence='CLOSED';const q=r.positions.find(x=>x.qty>0&&!r.orders.some(o=>o.position===x.id&&['未成交','部分成交','结果未知'].includes(o.status)));assert(q);assert.throws(()=>STR.buildApplication(p,'real',JSON.stringify([p.symbol,'real',r.id]),{type:'SOURCE',sourceId:p.strategies[0].id,expectedRevision:'1',selected:[q.id]}),/待核|未取得完整原经济|未知订单/);
});
console.log(JSON.stringify({status:'PASS',count:checks.length,checks,limitations:['Node model harness with DOM/storage stubs; no browser or real cross-window persistence verification','Asserts original synthetic prototype behavior only; not formal V4 execution or economic validation','New regression inputs are test-only; default UI fixture unchanged']},null,2));
