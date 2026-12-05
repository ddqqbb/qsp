const active=o=>['未成交','部分成交','结果未知'].includes(o.status);
const holdings=r=>r.positions.filter(p=>p.qty>0);
const reserved=r=>sum(r.orders.filter(o=>active(o)&&o.side==='买入'),o=>o.reserve);
const sellReserved=(r,id)=>sum(r.orders.filter(o=>active(o)&&o.side==='卖出'&&o.position===id),o=>o.reserve);
const valueOf=(p,r)=>sum(holdings(r),x=>x.qty*p.price);
const equity=(p,r)=>r.cash+r.profit+valueOf(p,r);
const nav=(p,r)=>r.units>0?equity(p,r)/r.units:null;
const dd=(p,r)=>nav(p,r)==null?null:Math.max(0,1-nav(p,r)/Math.max(r.high,nav(p,r)));
const available=r=>Math.max(0,r.cash-reserved(r));
const capacity=r=>holdings(r).length+r.orders.filter(o=>active(o)&&o.side==='买入'&&!o.position).length;
const legacyCash=s=>sum(s.account.legacy.filter(x=>x.asset==='USDT'),x=>x.reserve);
const activeProfit=s=>sum(Object.values(s.account.activeProfit),x=>x);
const eligible=(s,newRun=false)=>Math.max(0,s.account.cash-legacyCash(s)-activeProfit(s)-(newRun?0:s.account.newOnly));
const total=s=>s.account.cash+s.account.bnb*s.account.bnbPrice+sum(Object.entries(s.account.assets),([sym,q])=>q*(s.pairs[sym]?.price||0))+sum(Object.values(s.pairs),p=>p.real?equity(p,p.real):0);
const allTasks=s=>Object.values(s.pairs).flatMap(p=>p.tasks);const slot=s=>allTasks(s).some(t=>t.children.some(c=>c.status==='运行中'||c.status==='待核'));
const need=(x,m)=>{if(!x)throw Error(m)};const num=(x,label='数值',min=0,max=Infinity,integer=false)=>{let n=Number(x);need(x!==''&&x!=null&&Number.isFinite(n)&&n>=min&&n<=max&&(!integer||Number.isInteger(n)),label+'不合法');return n};
function validateConfig(c){const checkGroup=(g,depth)=>{need(g.children&&depth<=2&&['AND','OR','WEIGHTED'].includes(g.type),'条件组最多两层，组合类型合法');let activeMembers=g.children.filter(x=>x.enabled);need(activeMembers.length>0,'每个启用条件组至少一个启用成员');if(g.type==='WEIGHTED'){need(activeMembers.every(x=>Number(x.weight)>0)&&Math.abs(sum(activeMembers,x=>Number(x.weight))-100)<1e-8,'启用成员权重必须为正且合计 100%');num(g.threshold,'组合阈值',.000001,100)}for(let x of activeMembers){if(x.children)checkGroup(x,depth+1);else{need(Object.hasOwn(signalNames,x.type),'仅支持 S01/S03/S08');if(x.position==='CLOSED_OFFSET')num(x.offset,'完成根偏移',0,Infinity,true);if(x.type==='S01'){num(x.shortN,'短均线周期',1,Infinity,true);num(x.longN,'长均线周期',1,Infinity,true)}if(x.type==='S08')num(x.threshold,'主动买入占比',0,100)}}};checkGroup(c.root,1);num(c.interval,'正式评估间隔',1,Infinity,true);for(let [k,, ,fields] of oppDefs){let x=c.opps[k];if(x.enabled)for(let [f,l] of fields)num(x[f],l,k==='near'&&f==='radius'?0:.000001,Infinity,['max','bars'].includes(f))}if(c.profit.mode==='FIXED')num(c.profit.T,'目标 T',.000001);else{num(c.profit.A,'激活 A',.000001);num(c.profit.F,'最低 F',.000001);need(Number(c.profit.F)<Number(c.profit.A),'浮动止盈需 0 < F < A');if(c.profit.draw==='RATE')num(c.profit.r,'回吐比例',.000001,99.999999);else num(c.profit.D,'回吐金额',.000001)}if(c.stop.enabled)num(c.stop.S,'止损阈值',.000001);return c}
