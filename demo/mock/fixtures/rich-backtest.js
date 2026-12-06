// Independent backtest preview. No modification or migration of old local scenarios.
function richBacktestFixture(){
 const s=v4StartFixture();s.demoScenario='rich-backtest';s.account.identity='SPOT · QSP-DEMO-BACKTEST';
 for(const spec of RICH_BT_SPECS)richBacktestHistory(s.pairs[spec.symbol],spec);
 return s;
}
