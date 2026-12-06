// UX05-C: only the task creation surface and its fixed-input preview change.
function btTaskSourceRows(pair,old){
 return pair.strategies.map(source=>{
  let valid=false,reason='',config=null;try{config=STR.validatedSource(pair,source.id).config;valid=true;}catch(e){reason=String(e.message||e);}
  const refs=(old?.children||[]).filter(c=>c.sourceStrategyId===source.id);
  const exact=valid&&refs.some(c=>{if(c.sourceRevision!==source.revision)return false;try{return JSON.stringify(STR.validateV4(c.config))===JSON.stringify(config);}catch{return false;}});
  return {source,valid,reason,exact,prior:refs.length>0};
 });
}
function btTaskPreview(sym,before,after){
 const pair=after.pairs[sym],t=pair.tasks[0],d=btDatasetById(pair,t.dataset);
 return `<div class="bt-task-preview"><div class="bt-task-preview-head"><div><small>待登记 · 独立新任务</small><strong>${t.children.length} 个独立子运行</strong></div><div><small>每个子运行初始本金</small><strong class="mono">${esc(String(t.capital))} <small>USDT</small></strong></div></div>${kv([['固定交易对',symName(pair)],['原数据集',d.name+' / '+d.id],['测试区间（右开）',t.start+' — '+t.end],['固定预算 B / 目标容量',String(t.budget)+' U / '+String(t.target)],['拟固定评估间隔',t.schedule.seconds+' 秒'],['买入费率 / 卖出费率',t.buyFee+'% / '+t.sellFee+'%']])}<div class="bt-task-preview-sources"><b>本次固定的源策略</b>${t.children.map(c=>`<details class="bt-task-fixed"><summary><span><b>${esc(c.name)}</b><small class="mono">${esc(c.sourceStrategyId)} · 修订 ${esc(c.sourceRevision)}</small></span><span class="muted">查看固定配置</span></summary>${configSummary(c.config)}</details>`).join('')}</div><p class="note">登记后各子运行独立排队，不立即推进历史；全程序仍仅一个历史槽。${slot(before)?'当前历史槽使用中，登记不代表已领取。':''} 不占用公共资金或 REAL/Shadow 本金，不生成运行应用快照。源配置后续修改不改变本次固定内容。</p></div>`;
}
function btForm(old=null){
 refreshState();const pair=p();need(pair&&view.page==='backtest','请选择准确的回测工作窗口');
 const sym=pair.symbol,scope=scenarioId,pp=purpose(),ds=pair.datasets.filter(x=>x.status==='READY'),rows=btTaskSourceRows(pair,old);
 if(!ds.length){toast('先创建并保存 READY 数据集',true);return;}
 const prior=old?ds.find(x=>x.id===old.dataset):null,d=old?prior:ds[0],hasOld=!!old;
 const datasetBasis=new Map(ds.map(x=>[x.id,JSON.stringify(x)])),sourceBasis=new Map(rows.filter(x=>x.valid).map(x=>[x.source.id,JSON.stringify(x.source)]));
 const sourceRows=rows.map(({source:z,valid,reason,exact,prior})=>`<label class="bt-task-source${valid?'':' bt-task-source-unavailable'}"><input type="checkbox" name="strategies" value="${esc(z.id)}" ${exact?'checked':''} ${valid?'':'disabled'}><span class="bt-task-source-text"><span class="bt-task-source-name">${esc(z.name)}</span><small class="mono">${esc(z.id)} · ${z.revision?'修订 '+esc(z.revision):'修订未记录'}</small>${!valid?`<small class="bt-task-source-reason" title="${esc(reason)}">${esc(reason)}</small>`:prior&&!exact?'<small class="bt-task-source-reason">与原固定来源不完全一致 · 请重新选择</small>':exact?'<small class="muted">与原固定来源一致</small>':''}</span><span class="bt-task-source-state ${valid?'good':'warn'}">${valid?'可选':'待核'}</span></label>`).join('');
 const reuseNote=hasOld?`<div class="bt-task-origin"><small>原设置新建 · ${esc(old.id)}</small><p>独立新任务，不重试或续跑原任务。${prior?'':'原 READY 数据集不可用，须明确选择新输入。'}${old.schedule?.seconds!=null?'':'原评估计划未记录；15 秒为新任务默认值，不是原计划。'}${(old.children||[]).some(c=>!c.sourceStrategyId||!c.sourceRevision)?'原来源身份或修订缺证，不按名称预选。':''}</p></div>`:'';
 const datasetOptions=[...(hasOld&&!d?[['','请选择新的 READY 数据集']]:[]),...ds.map(x=>[x.id,x.name+' · '+x.id])];
 const body=`<div class="wide bt-task-form"><div class="bt-task-form-context"><strong>${esc(symName(pair))}</strong><small>固定 1s 输入 · 独立虚拟资金</small></div>${reuseNote}<div class="bt-task-form-columns"><div class="bt-task-form-parameters"><section class="bt-task-form-section"><h3>历史输入</h3><div class="formgrid"><div class="wide">${sel('dataset','READY 数据集',datasetOptions,d?.id||'')}<div class="bt-task-dataset-summary" id="btTaskDatasetSummary"></div></div>${f('start','测试起点',d?(old?.start??d.start):'','date')}${f('end','测试终点（不含）',d?(old?.end??d.end):'','date')}</div></section><section class="bt-task-form-section"><h3>独立资金与评估</h3><div class="formgrid">${n('capital','每策略初始本金（USDT）',old?.capital??10000)}${f('interval','固定评估间隔（秒）',old?.schedule?.seconds??'15')}${n('budget','固定预算 B（USDT）',old?.budget??1000)}${n('target','目标容量',old?.target??6)}</div></section><section class="bt-task-form-section"><h3>模拟费率 <small>分别必填 0～5%</small></h3><div class="formgrid">${n('buyFee','买入费率（%）',old?.buyFee??'')}${n('sellFee','卖出费率（%）',old?.sellFee??'')}</div><p class="note">0 表示零费；买费扣基础资产，卖费扣 USDT。</p></section></div><section class="bt-task-form-section bt-task-source-section"><div class="bt-task-source-head"><h3>本交易对策略</h3><small id="btTaskSelected" aria-live="polite"></small></div><p class="note">选择一份或多份已核源配置，每份独立运行。</p>${rows.length>6?'<label class="field bt-task-search">搜索策略<input type="search" id="btTaskSearch" placeholder="名称或身份" autocomplete="off"></label>':''}<div class="bt-task-source-list">${sourceRows||'<p class="note">尚无已保存源策略，请先在策略库创建并保存。</p>'}</div><p class="note" id="btTaskNoMatch" hidden>没有匹配策略；原选择保持。</p>${!rows.some(x=>x.valid)?'<p class="bt-task-source-warning">当前没有可用于新任务的策略。请先在策略库明确按 V4 编制并保存；原配置不会自动升级。</p>':''}<div class="bt-task-choice-summary" id="btTaskChoiceSummary" aria-live="polite"></div><p class="note">确认时固定完整配置与版本，不按名称替换旧来源，也不会自动应用至其他运行。</p></section></div></div>`;
 const form=operation(old?'按原设置创建独立新回测':'新建回测任务',body,'task',a=>{
  need(scenarioId===scope&&view.sym===sym&&view.page==='backtest'&&purpose()===pp,'原交易对或演示情景已变化，请关闭后重新预览。');
  const current=state.pairs[sym],selected=current.datasets.find(x=>x.id===a.dataset);
  need(selected&&selected.status==='READY'&&datasetBasis.get(a.dataset)===JSON.stringify(selected),'固定数据集原依据已变化，请关闭后重新选择。');
  for(const id of a.strategies||[]){const x=current.strategies.find(z=>z.id===id);need(x&&sourceBasis.get(id)===JSON.stringify(x),'所选源策略原依据已变化，请关闭后重新选择。');}
  return a;
 },{sym,purpose:pp,wide:true,previewMessage:'确认仅登记新的独立回测任务及各固定子运行，不自动执行历史。',preview:(a,before,after)=>btTaskPreview(sym,before,after),after:()=>{view.tab='回测任务';}});
 const preview=$('#preview'),edit=document.createElement('button');edit.type='button';edit.id='btTaskEdit';edit.className='btn';edit.textContent='返回修改';edit.hidden=true;$('#cancelOp').before(edit);
 const inputs=form.elements,summary=$('#btTaskDatasetSummary'),count=$('#btTaskSelected'),choice=$('#btTaskChoiceSummary');
 const updateDataset=()=>{const x=ds.find(x=>x.id===inputs.dataset.value);summary.textContent=x?x.id+' · '+btDatasetRange(x):'请选择固定输入';};
 const updateChoice=()=>{const chosen=[...form.querySelectorAll('[name="strategies"]:checked:not(:disabled)')].length,value=inputs.capital.value;count.textContent='已选 '+chosen+' / '+rows.filter(x=>x.valid).length;const valid=value!==''&&Number.isFinite(Number(value))&&Number(value)>=.01;choice.innerHTML=`<small>每个子运行独立本金</small><strong class="mono">${valid?esc(value)+' U':'—'}</strong><span>${chosen?'将建立 '+chosen+' 个独立子运行':'尚未选择策略'} · 不共用本金</span>`;};
 inputs.dataset.addEventListener('change',()=>{const x=ds.find(x=>x.id===inputs.dataset.value);inputs.start.value=x?.start||'';inputs.end.value=x?.end||'';updateDataset();});
 const invalidate=form.oninput,submit=form.onsubmit;
 const reviewMode=on=>{form.classList.toggle('bt-task-review',on);edit.hidden=!on;};
 edit.onclick=()=>{invalidate();reviewMode(false);modal.querySelector('.modalbody').scrollTop=0;inputs.dataset.focus({preventScroll:true});};
 form.onsubmit=e=>{const wasReview=!preview.hidden;submit(e);if(!modal.open||!form.isConnected)return;const reviewing=!preview.hidden;reviewMode(reviewing);if(reviewing&&!wasReview){modal.querySelector('.modalbody').scrollTop=0;edit.focus({preventScroll:true});}};
 form.oninput=e=>{if(e.target.id==='btTaskSearch'){const q=e.target.value.trim().toLowerCase();let visible=0;for(const label of form.querySelectorAll('.bt-task-source')){const match=label.querySelector('.bt-task-source-text').textContent.toLowerCase().includes(q);label.hidden=!match;if(match)visible++;}$('#btTaskNoMatch').hidden=visible!==0;return;}invalidate(e);reviewMode(false);updateChoice();};
 updateDataset();updateChoice();
}

// UX05-B: original transitions remain authoritative; only presentation and confirmation steps change.
function showBtDatasetCreate(pair){
 const body=`<div class="wide bt-dataset-form-head"><small>固定输入</small><strong>${esc(symName(pair))} · 1s 历史数据</strong><p class="note">仅登记本地模拟获取，不读取 Market 缓存或 Binance。</p></div>`+`<div class="wide">${f('name','数据集名称')}</div>`+f('start','起点','2026-11-01','date')+f('end','终点（不含）','2026-11-08','date')+`<div class="wide">${f('note','说明（可选）','','text',null,false)}</div><p class="note wide">区间采用原日期规则；确认后建立独立保存记录，只有另行完成预置保存才成为 READY。修改区间须新建。</p>`;
 operation('创建独立 1s 数据集',body,'dataset',x=>x,{sym:pair.symbol,preview:(a,before,after)=>{const d=after.pairs[pair.symbol].datasets[0];return kv([['交易对',symName(pair)],['名称',d.name],['固定区间',btDatasetRange(d)],['状态',d.status],['质量',d.quality]])+note('此次确认不发布 READY，不登记回测任务。');},after:()=>{btDatasetPages.set(btDatasetPageKey(pair),0);view.tab='数据集管理';}});
}
function showBtDatasetRename(pair,id){
 const d=btDatasetById(pair,id);need(!d.deleted,'正文已删除；保留原墓碑');
 operation('编辑数据集名称和说明',`<div class="wide bt-dataset-form-head"><small>原数据集 · ${esc(symName(pair))}</small><strong class="mono">${esc(d.id)}</strong><small>${esc(btDatasetRange(d))} · 终点不含</small></div><div class="wide">${f('name','名称',d.name)}</div><div class="wide">${f('note','说明（可选）',d.note,'text',null,false)}</div><p class="note wide">仅编辑名称及说明；原固定身份、区间、正文状态及任务引用保持。</p>`,'renameDataset',a=>({...a,id}),{sym:pair.symbol,preview:(a,before,after)=>{const next=btDatasetById(after.pairs[pair.symbol],id);return kv([['原名称',d.name],['新名称',next.name],['新说明',next.note||'—'],['固定区间',btDatasetRange(d)]])+note('不会重新获取正文或改变已有回测任务。');}});
}
function showBtDatasetAction(pair,id,action){
 need(['datasetReady','datasetDelete'].includes(action),'未知数据集操作');need(view.page==='backtest'&&pair&&view.sym===pair.symbol,'请选择准确的交易对工作窗口');
 const d=btDatasetById(pair,id),sym=pair.symbol,scope=scenarioId,pp=purpose(),rev=state.rev,source=JSON.stringify(state),deleting=action==='datasetDelete';let next=null,problem='';
 try{next=btDatasetById(transition(state,sym,pp,action,{id}).state.pairs[sym],id);}catch(e){problem=String(e.message||e);}
 const impact=next?`<div class="bt-dataset-impact"><small>确认后的预期状态 · 本地预览，未执行</small><div>${statePill(d.status)}<span aria-hidden="true">→</span>${statePill(next.status)}</div>${note(deleting?'仅删除原输入正文；保留墓碑、原任务及固定结果，无法保证精确复现。':'仅发布该数据集的预置 READY 状态；不启动任务，也不代表真实数据保存完成。')}</div>`:'';
 show(deleting?'删除数据集正文':'模拟保存完成',btDatasetDetailBody(pair,d)+impact,false,`<span class="hint">本地模拟 · 未执行</span><button type="button" class="btn" id="cancelDatasetAction" data-action="close" data-dialog-initial>返回</button><button type="button" class="btn ${deleting?'danger':'primary'}" id="confirmDatasetAction"${problem?' disabled':''}>${deleting?'确认删除正文':'确认发布 READY'}</button>`);
 const yes=$('#confirmDatasetAction');if(problem)setDialogError(problem);
 yes.onclick=()=>{if(yes.disabled||!modal.open)return;yes.disabled=true;try{refreshState();need(scenarioId===scope&&view.sym===sym&&view.page==='backtest'&&purpose()===pp,'原交易对或演示情景已变化，请返回重新预览。');need(state.rev===rev&&JSON.stringify(state)===source,'原依据已变化，请返回后重新预览。');const result=transition(state,sym,pp,action,{id});btDatasetById(result.state.pairs[sym],id);state=result.state;write();modal.close();draw(true);toast(result.message+(stored?'':' · 本窗口临时进度，保存受限'));}catch(e){setDialogError(String(e.message||e));}};
}

// UX05-D: fixed-target cancellation uses the original transition, with exact impact and one explicit confirmation.
function showBtTaskCancel(pair,id,childId=''){
 need(view.page==='backtest'&&pair&&view.sym===pair.symbol,'请选择准确的交易对工作窗口');
 const t=btTaskById(pair,id),sym=pair.symbol,scope=scenarioId,pp=purpose(),rev=state.rev,source=JSON.stringify(state),args={id,...(childId?{child:childId}:{})};
 if(childId)btChildById(t,childId);
 let after=null,problem='';try{after=transition(state,sym,pp,'cancelTask',args).state;}catch(e){problem=String(e.message||e);}
 const next=after?btTaskById(after.pairs[sym],id):null,affected=t.children.filter(c=>(!childId||childId===c.id)&&btCancelable(c)),selected=childId?[btChildById(t,childId)]:affected;
 const rows=selected.map(c=>[esc(c.name)+small(c.id),statePill(c.status),next?statePill(btChildById(next,c.id).status):'—',btTaskProgress(c)]);
 const impact=next?`${kv([['本次拟取消',affected.length+' 个子运行'],['不受影响',t.children.length-affected.length+' 个同任务子运行'],['全程序历史槽',`${slot(state)?'使用中':'空闲'} → ${slot(after)?'使用中':'空闲'}`],['已记录结果',t.children.filter(c=>c.result).length+' 个 · 保留']])}${note('仅按原合成状态转换取消排队或运行中项；保留原固定配置、已记录进度及结果。待核、已完成和其他任务不变；不强制平仓。')}`:notice('当前没有合法取消预览。原责任和状态保持。');
 show(childId?'取消单项回测':'取消整批回测',`<div class="bt-task-cancel"><div class="bt-dataset-detail-head"><div><small>${esc(symName(pair))} · ${childId?'准确子运行':'准确任务'}</small><h3 class="mono">${esc(t.id)}</h3><small>${esc(t.start)} — ${esc(t.end)}</small></div></div>${note('以下为本地影响预览，尚未执行。')}${table(['固定策略 / 子运行','原状态','预期状态','原进度'],rows,'无可取消子运行')}${impact}</div>`,true,`<span class="hint">本地模拟 · 未执行</span><button type="button" class="btn" id="cancelTaskAction" data-action="close" data-dialog-initial>返回</button><button type="button" class="btn danger" id="confirmTaskCancel"${problem?' disabled':''}>${childId?'确认取消本项':'确认取消整批'}</button>`);
 const yes=$('#confirmTaskCancel');if(problem)setDialogError(problem);
 yes.onclick=()=>{if(yes.disabled||!modal.open)return;yes.disabled=true;try{refreshState();need(scenarioId===scope&&view.sym===sym&&view.page==='backtest'&&purpose()===pp,'原交易对或演示情景已变化，请返回重新预览。');need(state.rev===rev&&JSON.stringify(state)===source,'原依据已变化，请返回后重新预览。');const current=btTaskById(state.pairs[sym],id);if(childId)btChildById(current,childId);const result=transition(state,sym,pp,'cancelTask',args);state=result.state;write();modal.close();draw(true);toast(result.message+(stored?'':' · 本窗口临时进度，保存受限'));}catch(e){setDialogError(String(e.message||e));}};
}
