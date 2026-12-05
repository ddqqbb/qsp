let sourceSeq=200,deleteBasis=null;
function refreshLibraryResults(){const node=$('#strategyResults');if(node)node.innerHTML=strategyTable(pair);const clear=$('.clear-search');if(clear)clear.hidden=!view.strategyQuery;}
document.addEventListener('input',e=>{if(view.page!=='strategy'||!p())return;bind();let el=e.target;if(el.id==='strategySearch'){view.strategyQuery=el.value;view.strategyPage=0;refreshLibraryResults();return;}if(el.id==='snapName'){view.snapName=el.value;view.snapPage=0;refreshSnapshotResults();return;}if(el.id==='snapPurpose'){view.snapPurpose=el.value;view.snapRun='';view.snapPage=0;draw(false);return;}if(el.id==='snapRun'){view.snapRun=el.value;view.snapPage=0;refreshSnapshotResults();return;}if(view.editor&&el.dataset.bind){try{changeEditor(el.dataset.bind,el.value);if(el.tagName==='SELECT')draw(true);else{if($('#editorError'))$('#editorError').textContent='';el.removeAttribute('aria-invalid');el.closest('.ed-field')?.classList.remove('invalid');updateEditorWeights();}}catch(err){showEditorError(err);}}});
function strategyAction(act,id){switch(act){
 case 'tab':if(view.editor&&!confirm('放弃未保存编辑？'))return true;view.tab=id;resetSnapshotFilters(view);view.editor=null;draw(false);return true;
 case 'strategyPage':view.strategyPage=Math.max(0,Number(id)||0);refreshLibraryResults();return true;
 case 'clearSearch':view.strategyQuery='';view.strategyPage=0;if($('#strategySearch')){$('#strategySearch').value='';refreshLibraryResults();$('#strategySearch').focus();}return true;
 case 'newStrategy':editStart();return true;
 case 'editStrategy':case 'copyStrategy':{const z=pair.strategies.find(x=>x.id===id);need(z,'源策略不存在');editStart(z,act==='copyStrategy');return true;}
 case 'copySnapshot':copyFromSnapshot(pair,id);return true;
 case 'sourceUse':{const z=pair.strategies.find(x=>x.id===id);need(z,'源策略不存在');show('策略引用详情',useContent(pair,z));return true;}
 case 'compatibility':{const z=pair.strategies.find(x=>x.id===id);need(z,'源策略不存在');let c=sourceCompatibility(z);show('配置兼容性',kv([['源策略',z.name],['状态',c.label],['配置格式版本',z.config?.formatVersion||'未记录'],['算法版本',versionPairs(z.config).map(x=>x.join(' · ')).join(' / ')||'未记录']])+note(c.reason));return true;}
 case 'libraryHelp':show('策略库说明',note('策略库仅管理本交易对当前已保存的源策略。保存、复制和删除不自动应用策略，也不启动或暂停交易。')+note('快照数量按原 source ID 统计，不含回测固定配置；部分引用无法核清时明确提示。')+note('新编辑器按 V4 结构保存源配置；历史快照保持原值。应用与评估计划在运行配置中独立管理。'));return true;
 case 'snapshotFilter':view.tab='应用快照';resetSnapshotFilters(view,id);draw(false);return true;
 case 'snapshotDetail':{const x=exactSnapshot(pair,id);show('应用快照详情',snapshotDetailContent(pair,x),true);return true;}
 case 'snapshotUse':{const x=exactSnapshot(pair,id);show('快照引用详情',kv([['原策略名称',x.name],['快照',x.id],['用途 / 周期',scopeName(x.purpose)+' / '+x.run]])+snapshotReferenceContent(pair,x));return true;}
 case 'snapHelp':show('应用快照说明',note('仅列本交易对现存 REAL / Shadow 快照，按准确用途与周期分组。历史名称搜索针对固定时的名称，不按当前源名合并。')+note('原快照只读；允许从仍存在的固定内容复制为新策略，不提供编辑、独立删除、回滚或直接应用。回测固定配置不计入数量。')+note('本地预览不证明跨模块引用完整性或正式算法兼容。'));return true;
 case 'clearSnapFilters':resetSnapshotFilters(view);draw(false);return true;
 case 'clearSnapSource':view.snapFilter='';view.snapPage=0;draw(false);return true;
 case 'clearSnapName':view.snapName='';view.snapPage=0;if($('#snapName')){$('#snapName').value='';refreshSnapshotResults();$('#snapName').focus();}return true;
 case 'snapPage':view.snapPage=Math.max(0,Number(id)||0);draw(false);return true;
 case 'deleteStrategy':openDelete(id);return true;
 case 'confirmDelete':confirmDelete(id);return true;
 case 'compareStrategy':openCompare();return true;
 case 'editorSection':view.editor.section=id;view.editor.error=null;draw(false);return true;
 case 'edExpand':{let a=view.editor.openNodes,i=a.indexOf(id);if(i<0)a.push(id);else a.splice(i,1);draw(true);return true;}
 case 'edToggle':{let e=view.editor,v=!getAt(e,id);setAt(e,id,v);if(id==='config.stopLoss.enabled'&&v){let o=e.config.stopLoss;if(o.unit===undefined)o.unit='USDT';if(o.loss===undefined)o.loss='';}if(id.endsWith('.enabled')&&v){let path=id.slice(0,-8),i=path.lastIndexOf('.members.');if(i>=0){let g=getAt(e,path.slice(0,i)),x=getAt(e,path);if(g.operator==='WEIGHTED'&&x.weightPercent===undefined)x.weightPercent='';}}e.error=null;draw(true);return true;}
 case 'treeAddLeaf':{let g=getAt(view.editor,id),x=v4Leaf(localId());if(g.operator==='WEIGHTED')x.weightPercent='';g.members.push(x);view.editor.openNodes.push(x.itemId);view.editor.error=null;draw(true);return true;}
 case 'treeAddGroup':{let g=getAt(view.editor,id);need(id==='config.signalGroup','不允许第三层组');let k=localId(),x={groupId:k,operator:'AND',enabled:true,members:[v4Leaf(k+'-s')]};if(g.operator==='WEIGHTED')x.weightPercent='';g.members.push(x);view.editor.openNodes.push(x.members[0].itemId);view.editor.error=null;draw(true);return true;}
 case 'treeRemove':{let bits=id.split('.'),i=Number(bits.pop()),arr=getAt(view.editor,bits.join('.'));arr.splice(i,1);view.editor.error=null;draw(true);return true;}
 case 'oppAdd':{let def=OPPS.find(x=>x[0]===id);need(def&&!view.editor.config.opportunities.some(x=>x.kind===id),'机会已配置');view.editor.config.opportunities.push({kind:id,enabled:true,params:Object.fromEntries(def[3].map(([f,,v])=>[f,v]))});draw(true);return true;}
 case 'oppRemove':view.editor.config.opportunities=view.editor.config.opportunities.filter(x=>x.kind!==id||x.enabled);view.editor.error=null;draw(true);return true;
 case 'profitMode':{let c=view.editor.config,t=c.takeProfit;if(t.mode!==id){c.takeProfit=id==='FIXED'?{mode:id,unit:t.unit,target:''}:{mode:id,unit:t.unit,activation:'',floor:'',drawdown:{kind:'RATE',value:''}};view.editor.error=null;draw(true);}return true;}
 case 'stopClear':need(!view.editor.config.stopLoss.enabled,'先关闭止损');view.editor.config.stopLoss={enabled:false};view.editor.error=null;draw(true);return true;
 case 'saveEditor':case 'confirmRecompile':try{saveEditor(act==='confirmRecompile')}catch(e){if(modal.open)modal.close();showEditorError(e);}return true;
 case 'exitEditor':if(confirm('放弃未保存编辑？')){view.editor=null;draw(false)}return true;
 default:return false;
 }}

