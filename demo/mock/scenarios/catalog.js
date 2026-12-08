// Stable allowlisted scenario identities, not arbitrary storage namespaces.
const ORIGINAL_SCENARIO='default',ENTRY_SCENARIO='rich-trading',DEFAULT_STORAGE_KEY='qsp-ui-demo-str05b-preview-v1';
const DEMO_SCENARIOS=Object.freeze({
 'rich-trading':Object.freeze({name:'丰富交易',tag:'丰富交易',description:'新版产品默认体验：已固定 V4 源策略与应用快照，包含 BTC/ETH 交易、持仓及独立 Shadow 合成记录。',detail:'固定生成 · 多笔成交、部分成交、未知占用、历史快照 · 仅本地样本',create:richTradingFixture}),
 'v4-start':Object.freeze({name:'V4 全新周期',tag:'V4 起步',description:'独立合成账户，三个交易对均无活动周期。可使用已保存 V4 源策略，体验初始化、首次启动和应用。',detail:'15,000 USDT 初始公共现金 · 每交易对 1 份 V4 源策略 · 无旧订单责任',create:v4StartFixture}),
 'rich-backtest':Object.freeze({name:'丰富回测',tag:'丰富回测',description:'独立合成回测工作区。BTC 多策略结果、历史输入与任务；ETH / SOL 独立排队及结果。无活动实盘或模拟周期。',detail:'49 份数据集 · 17 项任务 · 固定种子 · 唯一历史槽 · 合成摘要，非真实回测',create:richBacktestFixture}),
 default:Object.freeze({name:'原始演示',tag:'原始',description:'保留原账户、持仓、订单、历史及旧版配置；用于兼容性体验或恢复原有进度。',detail:'原有 BTC / ETH / SOL · 旧配置与原固定快照不自动升级',create:fixture})
});
const validScenario=id=>typeof id==='string'&&Object.hasOwn(DEMO_SCENARIOS,id);
function scenarioKey(id){need(validScenario(id),'未知演示情景');return id===ORIGINAL_SCENARIO?DEFAULT_STORAGE_KEY:DEFAULT_STORAGE_KEY+'--'+id;}
function scenarioFixture(id){need(validScenario(id),'未知演示情景');return DEMO_SCENARIOS[id].create();}
function scenarioFromSearch(search){const raw=new URLSearchParams(search).get('scenario');return raw===null?ENTRY_SCENARIO:validScenario(raw)?raw:null;}
function scenarioStateMatches(id,s){const obj=x=>!!x&&typeof x==='object'&&!Array.isArray(x),lists=(x,keys)=>keys.every(k=>Array.isArray(x[k]));return obj(s)&&s.version===VERSION&&Number.isSafeInteger(s.rev)&&s.rev>=0&&Number.isSafeInteger(s.seq)&&s.seq>=0&&obj(s.account)&&obj(s.account.assets)&&obj(s.account.activeProfit)&&lists(s.account,['legacy','notes'])&&obj(s.pairs)&&Object.values(s.pairs).every(p=>obj(p)&&typeof p.symbol==='string'&&lists(p,['strategies','snapshots','history','simHistory','datasets','tasks'])&&['real','shadow'].every(k=>p[k]===null||(obj(p[k])&&p[k].purpose===k&&lists(p[k],['positions','orders','records','events','flows']))))&&(id===ORIGINAL_SCENARIO?s.demoScenario===undefined:s.demoScenario===id);}
function scenarioWindowName(sym,id){return 'qsp_r02_'+(id===ORIGINAL_SCENARIO?'':id+'_')+(sym||'home');}
function scenarioSearch(sym,entry,id){const q=new URLSearchParams();if(sym)q.set('symbol',sym);if(sym&&entry)q.set('entry',entry);q.set('scenario',id);return q.toString();}
