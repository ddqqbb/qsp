/* The original fixture had no complete owner evidence. Only the explicitly designated test case LB-21
   has synthetic closed economic/quantity/fee/order evidence for a legal change of its sell binding.
   This does not infer coverage from the absence of a row. */
function demoShareProof(p,k,r,q){return runScenario==='original'&&p.symbol==='BTC'&&k==='real'&&r.id==='BTC-REAL-001'&&q.id==='BTC-LB-21'&&q.qty===.02&&q.econ===1381.6&&q.cashCost===1380&&q.budget===1000&&q.vwap===69000&&q.buySnap==='BTC-REAL-001-S1'&&q.at==='11/30 10:20';}
