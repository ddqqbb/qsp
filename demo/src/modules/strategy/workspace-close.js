function exactKey(id){if(id.startsWith('[')){exactSnapshot(pair,id);return id;}const k=runPurpose(),r=pair[k];need(r,'缺少原运行身份');const x=runSnapshot(pair,k,r,id);need(x,'原快照不可取');return snapshotKey(pair,x);}
function cancelDraft(){deleteBasis=null;applyDraft=applyBasis=controlBasis=null;}
function resetScenarioScope(){cancelDraft();initBasis=btBasis=null;sourceSeq=200;runSeq=300;bind();}
const stratActions=new Set(['strategyPage','clearSearch','newStrategy','editStrategy','copyStrategy','sourceUse','compatibility','libraryHelp','snapshotFilter','snapshotDetail','snapshotUse','snapHelp','clearSnapFilters','clearSnapSource','clearSnapName','snapPage','deleteStrategy','confirmDelete','compareStrategy','editorSection','edExpand','edToggle','treeAddLeaf','treeAddGroup','treeRemove','oppAdd','oppRemove','profitMode','stopClear','saveEditor','confirmRecompile','exitEditor','copySnapshot']);
function route(act,id){
 if(act==='close'){modal.close();cancelDraft();return true;}
 if(!bind())return false;
 const isStrategy=(view.page==='strategy'&&(act==='tab'||stratActions.has(act)))||['snapshotDetail','copySnapshot','snapshotUse','runSnapshot'].includes(act);
 const isRun=['apply','runApply','applyTarget','applyPreview','applyBack','applyConfirm','control','start','direction','runControl','runConfirmControl','runDirection'].includes(act);
 if(!isStrategy&&!isRun)return false;
 sourceSeq=runSeq=Math.max(state.seq||200,sourceSeq,runSeq);
 const backup=CP(state);tx={before:JSON.stringify(state),committed:false};
 try{
 let ok=true;
 if(isStrategy){if(['snapshotDetail','copySnapshot','snapshotUse','runSnapshot'].includes(act)){id=exactKey(id);if(act==='runSnapshot')act='snapshotDetail';}ok=strategyAction(act,id);}
 else switch(act){
 case 'apply':case 'runApply':openApplication(runPurpose());break;
 case 'applyTarget':need(applyDraft,'原选择失效');need(['SOURCE','CURRENT'].includes(id),'目标不合法');applyDraft.type=id;applyDraft.sourceId='';applyDraft.expectedRevision='';applyDraft.error='';applyBasis=null;renderApplicationSelection();break;
 case 'applyPreview':previewApplication();break;
 case 'applyBack':need(applyDraft,'原选择失效');applyBasis=null;renderApplicationSelection();break;
 case 'applyConfirm':try{confirmApplication()}catch(e){applyBasis=null;if(applyDraft){applyDraft.error=e.message;renderApplicationSelection()}else throw e;}break;
 case 'start':openControl('start');break;
 case 'control':case 'runControl':openControl(id);break;
 case 'runConfirmControl':confirmControl();break;
 case 'direction':case 'runDirection':toggleRunDirection(id);break;
 default:ok=false;
 }
 persist();return ok;
 }catch(e){if(!tx.committed&&JSON.stringify(state)!==tx.before){state=backup;bind();}throw e;}finally{tx=null;}
}
return {renderStrategy:(p0,v)=>{pair=p0;return renderStrategy(p0,v)},route,cancelDraft,resetScenarioScope,safeFixedSummary,validateV4,defaultV4,fixedInterval,scheduleLabel,scheduleReady,sourceCompatibility,validatedSource,runSnapshot,tryRunSnapshot,fixedMode,applicationGate,buildApplication,controlAllowed,snapshotKey,sourceRows,sourceUse};
})(draw,icons,show);

