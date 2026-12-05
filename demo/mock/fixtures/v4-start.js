// Explicit new synthetic fixture, never a migration of the default stored account.
// Configuration generated and checked from the existing V4 editor default; revalidated by tests.
function v4StartFixture(){
 const s=fixture();s.demoScenario='v4-start';
 s.account={...s.account,identity:'SPOT · QSP-DEMO-V4-START',cash:15000,newOnly:0,activeProfit:{},assets:{},legacy:[],notes:[],restriction:''};
 const template={"formatVersion":"strategy-config-r01","signalGroup":{"groupId":"V4START-root","operator":"OR","members":[{"groupId":"V4START-g1","operator":"AND","members":[{"itemId":"V4START-a","enabled":true,"componentId":"MA_ABOVE","algorithmVersion":"ma-above-r01","position":{"kind":"FORMING"},"params":{"short":{"kind":"EMA","algorithmVersion":"ema-r01","n":"7","field":"CLOSE"},"long":{"kind":"SMA","algorithmVersion":"sma-r01","n":"25","field":"CLOSE"}}},{"itemId":"V4START-b","enabled":true,"componentId":"PRICE_ABOVE_PREV_CLOSE","algorithmVersion":"price-above-prev-close-r01","position":{"kind":"FORMING"},"params":{}}],"enabled":true},{"itemId":"V4START-c","enabled":true,"componentId":"TAKER_BUY_QUOTE_RATIO","algorithmVersion":"taker-buy-quote-ratio-r01","position":{"kind":"FORMING"},"params":{"thresholdPercent":"55"}}]},"opportunities":[{"kind":"COOLDOWN","enabled":true,"params":{"durationSeconds":"60"}},{"kind":"BAR_INTERVAL","enabled":true,"params":{"bars":"1"}},{"kind":"CURRENT_BUCKET_MAX","enabled":false,"params":{"max":"2"}},{"kind":"ROLLING_MAX","enabled":false,"params":{"minutes":"15","max":"3"}},{"kind":"MIN_PRICE_GAP","enabled":false,"params":{"gap":"50"}},{"kind":"NEARBY_MAX","enabled":false,"params":{"radius":"100","max":"2"}}],"takeProfit":{"mode":"FIXED","unit":"USDT","target":"10"},"stopLoss":{"enabled":false}};
 for(const p of Object.values(s.pairs)){
  const id=p.symbol+'-V4START';const config=JSON.parse(JSON.stringify(template).replaceAll('V4START-',id+'-'));
  Object.assign(p,{strategies:[{id:p.symbol+'-V4-ST-01',name:'V4 起步 · 趋势确认',description:'全新情景预置的可编辑源配置；仅本地结构校验，不代表策略效果或正式算法。',revision:'1',config}],snapshots:[],real:null,shadow:null,history:[],simHistory:[],datasets:[],tasks:[]});
 }
 return s;
}
