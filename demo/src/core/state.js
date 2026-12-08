const $=q=>document.querySelector(q),root=$('#app'),modal=$('#modal');
let scenarioId=scenarioFromSearch(location.search)||ORIGINAL_SCENARIO,KEY=scenarioKey(scenarioId),stored=true,storageProblem='',scenarioRouteWarning=scenarioFromSearch(location.search)===null?'未知情景参数，已打开原始演示。':'',scenarioAddressSynced=true;
const scenarioMemory=new Map();
function scenarioRecord(id){try{const raw=localStorage.getItem(scenarioKey(id));if(raw===null)return {kind:'missing',raw:null};let value;try{value=JSON.parse(raw)}catch{return {kind:'invalid',raw};}return scenarioStateMatches(id,value)?{kind:'saved',raw,value}:{kind:'invalid',raw};}catch{return {kind:'unavailable',raw:null};}}
function storageStatus(problem=''){storageProblem=problem;stored=!problem;}
function recordProblem(rec){return rec.kind==='invalid'?'已保存情景无法读取 · 原数据未覆盖':rec.kind==='unavailable'?'本地存储不可用 · 当前窗口临时进度':'';}
function rememberTemporary(id,value,baseRaw){scenarioMemory.set(id,{value:CP(value),baseRaw,dirty:true});}
function loadScenarioState(id){const rec=scenarioRecord(id),cached=scenarioMemory.get(id);if(cached?.dirty){if(rec.kind==='saved'&&rec.raw===JSON.stringify(cached.value)){scenarioMemory.delete(id);}else{storageStatus(recordProblem(rec)||'本窗口有临时进度 · 尚未保存');return CP(cached.value);}}if(rec.kind==='saved'){storageStatus();return rec.value;}const value=scenarioFixture(id);storageStatus(recordProblem(rec));if(!stored)rememberTemporary(id,value,rec.raw);return value;}
function read(){const rec=scenarioRecord(scenarioId),cached=scenarioMemory.get(scenarioId);if(rec.kind==='invalid'||rec.kind==='unavailable'){storageStatus(recordProblem(rec));return null;}if(cached?.dirty){if(rec.kind==='saved'&&rec.raw===JSON.stringify(state)){scenarioMemory.delete(scenarioId);storageStatus();return rec.value;}if(rec.raw!==cached.baseRaw){storageStatus('本窗口临时进度与已保存数据不同 · 不自动覆盖');return null;}storageStatus('本窗口有临时进度 · 尚未保存');return null;}storageStatus();return rec.kind==='saved'?rec.value:null;}
let state=loadScenarioState(scenarioId);
function write(){const rec=scenarioRecord(scenarioId),cached=scenarioMemory.get(scenarioId),raw=JSON.stringify(state);const base=cached?.dirty?cached.baseRaw:rec.raw;if(!scenarioStateMatches(scenarioId,state)){storageStatus('情景身份不一致 · 拒绝保存');return;}if(rec.kind==='invalid'||rec.kind==='unavailable'||(cached?.dirty&&rec.raw!==base&&rec.raw!==raw)){rememberTemporary(scenarioId,state,base);storageStatus(recordProblem(rec)||'本窗口临时进度与已保存数据不同 · 不自动覆盖');return;}try{localStorage.setItem(KEY,raw);scenarioMemory.delete(scenarioId);storageStatus();}catch{rememberTemporary(scenarioId,state,base);storageStatus('本地存储不可用 · 当前窗口临时进度');}}
// Do not rewrite an existing saved scenario just because a window opens.
if(scenarioRecord(scenarioId).kind==='missing'&&scenarioFromSearch(location.search)!==null)write();
const fixed=new URLSearchParams(location.search).get('symbol')?.toUpperCase()||'';
const entry=new URLSearchParams(location.search).get('entry');
const view={sym:state.pairs[fixed]?fixed:'',page:state.pairs[fixed]?(['portfolio','shadow'].includes(entry)?entry:'market'):'home',tab:'',homeDetail:'',homeRecovery:false,zoom:1,offset:0,showMA:true,printing:false,playing:false,chartWidth:1100,chartHeight:0,editor:null,snapFilter:'',strategyQuery:'',strategyPage:0,snapPurpose:'',snapRun:'',snapName:'',snapPage:0,resultTask:'',resultChild:''};
try{if(window.name?.startsWith('qsp_r02_'))window.name=scenarioWindowName(view.sym,scenarioId);}catch{}
let timer=null,toastTimer=null;const p=()=>state.pairs[view.sym],purpose=()=>view.page==='shadow'?'shadow':'real',r=()=>p()?.[purpose()];
function refreshState(){let x=read();if(x&&x.version===VERSION&&x.rev>=state.rev)state=x;return state}
function toast(message,error=false){let node=$('#toast');node.textContent=message;node.className='visible'+(error?' error':'');clearTimeout(toastTimer);toastTimer=setTimeout(()=>node.className='',4500)}
function normalize(){if(view.sym&&!state.pairs[view.sym]){view.sym='';view.page='home'}let mods=view.sym?modules:homeModules;if(!mods.some(x=>x[0]===view.page))view.page=mods[0][0];if(tabsBy[view.page]&&!tabsBy[view.page].includes(view.tab))view.tab=tabsBy[view.page][0];}
