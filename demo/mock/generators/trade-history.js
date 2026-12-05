/* UX02-B synthetic ledger generator. Bounded deterministic samples, not a trading engine.
 * All money arithmetic for the fixture uses integer micro-USDT, and quantities use
 * whole sample lots. Real sample fees are paid in BNB; Shadow sample fees in USDT.
 * No live matching, actual fee schedule, market permissions, or formal owner proof.
 */
const RICH_TRADE_SPECS=Object.freeze([
 Object.freeze({symbol:'BTC',purpose:'real',seed:3107,capital:25000,scale:1000,closed:100,held:24,sells:12,pending:10,phase:'运行中'}),
 Object.freeze({symbol:'ETH',purpose:'real',seed:4207,capital:12000,scale:100,closed:16,held:8,sells:4,pending:3,phase:'已暂停'}),
 Object.freeze({symbol:'BTC',purpose:'shadow',seed:5107,capital:10000,scale:1000,closed:20,held:10,sells:4,pending:4,phase:'运行中'})
]);
function richTradeRun(p,spec){
 const {symbol,purpose,capital,scale,closed,held,sells,pending,phase}=spec,real=purpose==='real';
 const id=symbol+'-RICH-'+(real?'REAL':'SH'),money=x=>x/1000000,qty=x=>x/scale,fmtFee=x=>String(x/(real?100000000:1000000))+' '+(real?'BNB':'USDT');
 let seed=spec.seed,seq=0,shareSeq=0,minute=0,heldCost=0,cashProfit=0,netProfit=0,bnbAtoms=0,feeMicros=0,high=1;
 const orders=[],positions=[],records=[],oldSource=p.strategies[0],newSource=p.strategies[1];
 const epoch=Date.UTC(2026,10,20,0,0,0),clock=()=>{const t=new Date(epoch+minute++*11*60000+8*3600000);return t.toISOString().slice(0,19).replace('T',' ')+' +08:00';};
 const rand=n=>{seed=(Math.imul(seed,1664525)+1013904223)>>>0;return seed%n;};
 const created=clock(),started=clock(),snapshots=[];
 const addSnap=source=>{const x={id:id+'-S'+(snapshots.length+1),run:id,purpose,source:source.id,name:source.name,sourceRevision:source.revision,config:CP(source.config),at:clock()};snapshots.push(x);return x.id;};
 let snap=addSnap(oldSource);
 const record=(kind,msg,at)=>records.push({kind,msg,at});
 record('控制','合成起始截面 · 周期和固定计划已预置，不代表真实启动授权',started);
 function gross(lots,price){const v=lots*price*1000000/scale;if(!Number.isSafeInteger(v))throw Error('Rich fixture nonintegral quote');return v;}
 function fee(quote){const atoms=real?quote/5000:quote/1000;if(!Number.isSafeInteger(atoms))throw Error('Rich fixture nonintegral fee');return {atoms,value:real?atoms*6:atoms};}
 function priceFor(i){const base=symbol==='BTC'?64000:3300,step=symbol==='BTC'?100:10;return base+step*((rand(80)+i)%80);}
 function order(side,lots,filled,price,status,position,kind){
  const oid=id+'-O-'+String(++seq).padStart(4,'0'),at=clock(),fills=[];let atoms=0,value=0;
  const slices=filled>=2?[Math.floor(filled/2),filled-Math.floor(filled/2)]:filled?[filled]:[];
  for(const [i,n] of slices.entries()){
   const quote=gross(n,price),f=fee(quote);atoms+=f.atoms;value+=f.value;
   fills.push({id:oid+'-F'+(i+1),orderId:oid,symbol,purpose,runId:id,position,snapshot:snap,side,qty:qty(n),price,quote:money(quote),feeAsset:real?'BNB':'USDT',feeQty:f.atoms/(real?100000000:1000000),feeValue:money(f.value),at:clock()});
  }
  if(real){bnbAtoms+=atoms;feeMicros+=value;}
  const isActive=['未成交','部分成交','结果未知'].includes(status),rest=lots-filled;
  // Remaining buy reservation uses the fixture's quote budget (plus synthetic USDT fee for Shadow).
  const quoteRest=gross(rest,price),reserve=isActive?(side==='买入'?money(quoteRest+(real?0:fee(quoteRest).value)):qty(rest)):0;
  const o={id:oid,side,kind,status,qty:qty(lots),price,reserve,position,snap,fee:filled?fmtFee(atoms):'待成交',filled:qty(filled),at,demoFills:fills};orders.push(o);
  record(side,'合成委托 '+oid+' · '+status+' · 已成交 '+o.filled+' '+symbol,at);
  if(status==='结果未知')record('风险','合成结果待核 '+oid+' · 保留原剩余占用',clock());
  return {o,quote:gross(filled,price),fee:value};
 }
 function acquire(lots,fillLots,price,status){
  const sid=id+'-LB-'+String(++shareSeq).padStart(4,'0'),a=order('买入',lots,fillLots,price,status,sid,'自动买入');
  const cash=a.quote+(real?0:a.fee),econ=a.quote+a.fee;heldCost+=cash;
  const q={id:sid,qty:qty(fillLots),cashCost:money(cash),econ:money(econ),vwap:price,H:null,budget:1000,at:a.o.at,buySnap:snap,sellSnap:snap,locked:false};
  positions.push(q);return {q,lots:fillLots,price,buyStatus:status,cashPerLot:cash/fillLots,econPerLot:econ/fillLots};
 }
 function exit(a,lots,filled,price,status,kind='人工卖出'){
  const f=order('卖出',lots,filled,price,status,a.q.id,kind),cc=a.cashPerLot*filled,ec=a.econPerLot*filled;
  const proceeds=f.quote-(real?0:f.fee);heldCost-=cc;cashProfit+=proceeds-cc;netProfit+=f.quote-f.fee-ec;
  // All seeded realized exits are profitable. Negative mark-to-market shares remain open.
  if(cashProfit<0||netProfit<0||!Number.isSafeInteger(heldCost))throw Error('Rich fixture cash/fee basis invalid');
  a.lots-=filled;a.q.qty=qty(a.lots);a.q.cashCost=money(a.lots*a.cashPerLot);a.q.econ=money(a.lots*a.econPerLot);
 }
 function mark(){const value=positions.reduce((n,q)=>n+q.qty*p.price,0),v=(capital-money(heldCost)+money(cashProfit)+value)/capital;high=Math.max(high,v);}
 for(let i=0;i<closed;i++){
  const lots=2+rand(7),price=priceFor(i),a=acquire(lots,lots,price,'已成交');
  mark();const exitPrice=price+(symbol==='BTC'?1000+100*rand(30):100+10*rand(15));
  const profit=gross(lots,exitPrice)-fee(gross(lots,exitPrice)).value-a.econPerLot*lots;
  exit(a,lots,lots,exitPrice,'已成交',i%3===0&&profit>=10000000?'固定止盈':'人工卖出');mark();
 }
 snap=addSnap(newSource);record('控制','合成历史应用 · 新固定配置 '+snap,snapshots.at(-1).at);
 const heldRefs=[];
 for(let i=0;i<held;i++){
  const n=4+rand(5),price=priceFor(i+closed);let total=n,status='已成交';
  if(i%6===1){total=n+2;status='部分成交';}else if(i%6===3){total=n+2;status='部分成交 · 余量取消';}
  const a=acquire(total,n,price,status);a.q.locked=i%7===5;if(a.q.locked)record('控制','合成人工锁 · '+a.q.id,clock());heldRefs.push(a);mark();
 }
 const sellable=heldRefs.filter(a=>a.buyStatus!=='部分成交'&&!a.q.locked);
 if(sellable.length<sells)throw Error('Rich fixture sell sample overflow');
 for(let i=0;i<sells;i++){
  const a=sellable[i],price=a.price+(symbol==='BTC'?2000:150);
  const status=['未成交','部分成交','结果未知','部分成交 · 余量取消','已取消','未成交'][i%6];
  const filled=['部分成交','部分成交 · 余量取消'].includes(status)||(status==='结果未知'&&i%2===0)?1:0;
  exit(a,2,filled,price,status);mark();
 }
 for(let i=0;i<pending;i++){
  const status=['未成交','结果未知','已取消','未成交'][i%4],price=priceFor(i+closed+held);
  order('买入',2+rand(5),0,price,status,'','自动买入');
 }
 const r={id,purpose,phase,buy:true,sell:true,recovery:false,restriction:'',initialCapital:capital,capital,cash:capital-money(heldCost),profit:money(cashProfit),pnl:money(netProfit),budget:1000,target:held+pending+12,risk:15,units:capital,high,positions:positions.slice().reverse(),orders:orders.slice().reverse(),snapshot:snap,bnb:bnbAtoms/100000000,bnbValue:money(feeMicros),buyFee:real?null:.1,sellFee:real?null:.1,created,started,schedule:{seconds:'15',intervalUs:'15000000',revision:'1',anchorAt:started.replace(' ','T').replace(' +08:00','+08:00')},roundFence:phase==='已暂停'?'CLOSED':'OPEN',controlRevision:'1',applicationRevision:'2',records,events:records.slice(-120),flows:[],demoFixture:'rich-trading-v1'};
 // Only bounded initial fixture, never later transitions. Preserve unknown-order reserves.
 if(r.cash<0||r.cash<reserved(r)||capacity(r)>r.target||positions.some(q=>q.qty<0||sellReserved(r,q.id)>q.qty+1e-9))throw Error('Rich fixture insufficient quantity or capital');
 p.snapshots.push(...snapshots);p[purpose]=r;return r;
}
