let applyDraft=null,applyBasis=null,controlBasis=null,initBasis=null,btBasis=null,runSeq=300,runScenario='original',savedScenario=null;
const RUN_DOCS='5bb5d3acf67f217c5960c43d35df09c91c55f32b';
const runPurpose=()=>view.page==='shadow'?'shadow':'real';
const runKey=(p,k,r)=>JSON.stringify([p.symbol,k,r.id]);
function runNow(p,k,key){const r=p[k];need(['real','shadow'].includes(k)&&r&&r.purpose===k&&runKey(p,k,r)===key,'原运行身份已变化，请重新进入');return r;}
function runSnapshot(p,k,r,id=r.snapshot){if(!id)return null;const rows=p.snapshots.filter(x=>validSnapshot(x)&&x.purpose===k&&x.run===r.id&&x.id===id);need(rows.length===1,'原固定快照不可取或身份待核');return rows[0];}
function tryRunSnapshot(p,k,r,id=r.snapshot){try{return runSnapshot(p,k,r,id);}catch{return null;}}
function v4Canonical(c){const normalized=validateV4(c);function canonical(x){if(Array.isArray(x))return x.map(canonical);if(x&&typeof x==='object')return Object.fromEntries(Object.keys(x).sort().map(k=>[k,canonical(x[k])]));return x;}return JSON.stringify(canonical(normalized));}
function equalConfig(a,b){try{return v4Canonical(a)===v4Canonical(b);}catch{return false;}}
function validatedSource(p,id){const x=p.strategies.find(z=>z.id===id);need(x,'原源策略不存在');need(x.revision&&sourceCompatibility(x).state==='ok','源配置版本未核或不受支持，请先在策略库明确按 V4 编制并保存');const config=validateV4(x.config);return {source:x,config};}
function fixedMode(c){return c?.formatVersion?c.takeProfit?.mode:c?.profit?.mode;}
function clockNow(){return new Date().toISOString();}
function fixedInterval(seconds){let s=duration(String(seconds),'interval',1000000n),d=exactDecimal(s,'interval');return {seconds:s,intervalUs:String(d.n*1000000n/10n**BigInt(d.k))};}
function scheduleLabel(r){if(!r?.schedule)return '未记录 · 待核';return r.schedule.seconds+' 秒 · 已固定';}
function scheduleReady(r){if(!r?.schedule||!r.schedule.anchorAt||!r.schedule.revision)return false;try{return fixedInterval(r.schedule.seconds).intervalUs===r.schedule.intervalUs;}catch{return false;}}
function recordRun(r,msg){const event={kind:'控制',msg,at:timeText()};r.records=[...(r.records||[]),event];r.events=[...(r.events||[]),event].slice(-120);}
function newRunId(k){return pair.symbol+'-'+(k==='real'?'REAL':'SH')+'-DEMO-'+(++runSeq);}
function newFixed(p,k,r,source,config){let id;do{id=r.id+'-S'+(++runSeq)}while(p.snapshots.some(x=>x.id===id));return {id,run:r.id,purpose:k,source:source.id,name:source.name,sourceRevision:source.revision,config:CP(config),at:timeText()};}
