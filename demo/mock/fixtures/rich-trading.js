// Independent synthetic order/position workspace. Existing scenario fixtures are untouched.
function richTradingFixture(){
 const s=v4StartFixture();s.demoScenario='rich-trading';s.account={...s.account,identity:'SPOT · QSP-DEMO-RICH',cash:50000,bnb:5,bnbPrice:600,observed:'2026-11-30 18:00:00 +08:00'};
 for(const p of Object.values(s.pairs)){
  const cfg=p.strategies[0].config;
  p.strategies=[1,2].map(i=>{const id=p.symbol+'-RICH-ST-'+i,config=JSON.parse(JSON.stringify(cfg).replaceAll(p.symbol+'-V4START-',id+'-'));config.takeProfit.target=i===1?'10':'20';return {id,name:i===1?'历史固定 · 稳健':'当前固定 · 趋势',description:'丰富交易情景的合成固定配置，不代表正式判断或执行结果。',revision:'1',config};});
 }
 for(const spec of RICH_TRADE_SPECS){const r=richTradeRun(s.pairs[spec.symbol],spec);if(spec.purpose==='real'){s.account.cash-=r.capital;s.account.bnb=rnd(s.account.bnb-r.bnb,8);}}
 return s;
}
