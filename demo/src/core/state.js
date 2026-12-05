const $=q=>document.querySelector(q),root=$('#app'),modal=$('#modal'),KEY='qsp-ui-demo-str05b-preview-v1';let stored=true;
function read(){try{let t=localStorage.getItem(KEY);return t?JSON.parse(t):null}catch(e){stored=false;return null}}
let state=read()||fixture();function write(){try{localStorage.setItem(KEY,JSON.stringify(state));stored=true}catch(e){stored=false}}
write();const fixed=new URLSearchParams(location.search).get('symbol')?.toUpperCase()||'';
const entry=new URLSearchParams(location.search).get('entry');
const view={sym:state.pairs[fixed]?fixed:'',page:state.pairs[fixed]?(['portfolio','shadow'].includes(entry)?entry:'market'):'home',tab:'',homeDetail:'',homeRecovery:false,zoom:1,offset:0,showMA:true,printing:false,playing:false,chartWidth:1100,chartHeight:0,editor:null,snapFilter:'',strategyQuery:'',strategyPage:0,snapPurpose:'',snapRun:'',snapName:'',snapPage:0,resultTask:'',resultChild:''};
let timer=null,toastTimer=null;const p=()=>state.pairs[view.sym],purpose=()=>view.page==='shadow'?'shadow':'real',r=()=>p()?.[purpose()];
function refreshState(){let x=read();if(x&&x.version===VERSION&&x.rev>=state.rev)state=x;return state}
function toast(message,error=false){let node=$('#toast');node.textContent=message;node.className='visible'+(error?' error':'');clearTimeout(toastTimer);toastTimer=setTimeout(()=>node.className='',4500)}
function normalize(){if(view.sym&&!state.pairs[view.sym]){view.sym='';view.page='home'}let mods=view.sym?modules:homeModules;if(!mods.some(x=>x[0]===view.page))view.page=mods[0][0];if(tabsBy[view.page]&&!tabsBy[view.page].includes(view.tab))view.tab=tabsBy[view.page][0];}
