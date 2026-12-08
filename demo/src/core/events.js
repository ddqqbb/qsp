root.addEventListener('click',handleUIAction);
root.addEventListener('input',e=>{if(e.target.id==='tradeHistorySearch')handleHistoryFilter(e.target);});
root.addEventListener('change',e=>{if(['tradeHistorySide','tradeHistoryStatus'].includes(e.target.id))handleHistoryFilter(e.target);});
function handleUIAction(e){const b=e.target.closest('[data-action]');if(!b)return;let act=b.dataset.action,id=b.dataset.id||'';refreshState();let pair=p(),run=r(),pp=purpose();try{if(STR.route(act,id))return;switch(act){
 case 'page':switchPage(id);break;
 case 'tradeHistoryPage':case 'tradeHistoryClear':historyOrderAction(act,id);break;
 case 'tradeFillPage':fillOrderAction(id);break;
 case 'shadowOrderView':selectShadowOrderView(id);break;
 case 'shadowFundPage':selectShadowFundPage(id);break;
 case 'shadowHistoryPage':selectShadowHistoryPage(id);break;
 case 'tab':discardEditor(()=>{if(view.page==='shadow'&&id==='模拟订单'&&pair?.shadow)shadowOrderView(pair,pair.shadow).mode='当前订单';view.editor=null;view.tab=id;view.printing=false;view.snapFilter='';draw()});break;
 case 'homeDetail':case 'homeDetailTab':{need(!view.sym&&(id==='recovery'||homeDetails.some(x=>x[0]===id)),'当前入口仅适用于公共首页');modal.close();view.page='home';view.homeDetail=act==='homeDetailTab'&&view.homeDetail===id?'':id;draw(true);if(view.homeDetail)$('#homeDetailContent')?.scrollIntoView({block:'nearest',behavior:'instant'});break}
 case 'homeRecovery':{need(!view.sym,'当前入口仅适用于公共首页');if(homeRecoveries(state).length){view.homeRecovery=!view.homeRecovery;draw(true);if(view.homeRecovery)$('#main .home-recovery-list')?.scrollIntoView({block:'nearest',behavior:'instant'})}else toast('当前无待恢复运行');break}
 case 'openRecovery':{need(!view.sym,'当前入口仅适用于公共首页');let [z,k]=id.split('|');need(state.pairs[z]?.[k]?.recovery,'原周期已无待恢复责任');openWindow(z,k==='real'?'portfolio':'shadow');break}
 case 'exportCandidate':{let doc=document.documentElement.cloneNode(true);for(const id of ['app','modal','toast']){const el=doc.querySelector('#'+id);if(el){el.innerHTML='';el.removeAttribute('open');el.removeAttribute('class');el.removeAttribute('style')}}const blob=new Blob(['<!doctype html>\n'+doc.outerHTML],{type:'text/html;charset=utf-8'});const url=URL.createObjectURL(blob);const a=document.createElement('a');a.href=url;a.download='QSP_'+THEME_PREVIEW+'_Complete.html';document.body.appendChild(a);a.click();a.remove();setTimeout(()=>URL.revokeObjectURL(url),1000);break}
 case 'openPair':openWindow(id);break;
 case 'homeWindow':openWindow('');break;
 case 'newPair':operation('打开交易对工作窗口',f('symbol','基础资产代码（USDT 固定）','')+`<p class="note wide">例如 BTC、ETH、SOL。原型仅识别少量虚构身份；不是正式币种白名单。不会自动建立交易周期。</p>`,'pair',x=>x,{after:result=>openWindow(result.openSymbol)});break;
 case 'boundary':info('演示边界',`<p>模拟演示 · 非真实交易</p>${kv([['当前演示版本',THEME_PREVIEW],['当前演示情景',scenarioLabel()],['情景隔离',stored?'独立本地存储':'临时进度 · 不覆盖其他情景'],['本次阶段成果','UX01～UX06 已获 Human 认可并授权同步；UX06-A～F 模拟工作区、持仓订单、虚拟资金、周期控制、实时判断及历史周期整体收口'],['实际演示源码父基线','0fad6674e40c547a2ca984f6a894e39f6d45a685'],['UX06 实际只读设计 HEAD','55a53827a6fac77d4669298df36f5e7a16420a54'],['UX06 发布前最新只读设计 HEAD','f30ae560f110653802ce7927cdc7620a78d69955'],['本次范围','UX06-A～F 模拟模块整体收口；原四情景、原模型及存储协议保持；不吸收未经独立审核及正式验收的 P03 迁移内容'],['本次演示父基线','0ede84303d0dcacace2754c4f83b8af5a1d1ac5c'],['STR05-B 实际合并设计基线','794bf9922348b124d68854025106be2dd1a66daa'],['发布前最新只读核对设计 HEAD','96a068e3b1f07b538e4e12d9234a4676d6a96443'],['行情数据','固定15m · 有界预置序列；USDT 量额为独立合成字段，比例与均线仅展示；行情临时打印显示最多120块，不产生真实交易'],['本地模拟状态',stored?'存储可用 · rev '+state.rev:'存储不可用 · 跨窗口同步受限 · rev '+state.rev],['本次主题核对基线',THEME_REVIEW_BASE],['母版演示提交',THEME_PARENT],['首页调整核对基线',HOME_REVIEW_BASE],['R02 原设计读取基线',BASE],['上一原始演示远端基线',OLD],['视觉参考','QSP V2 R08；H04 极简首页；Apple Liquid Glass 视觉参考（CSS 近似）'],['设计状态','P01/P02 原验收 HUMAN_PASS；P03 已迁入正式目录，独立审核及正式验收尚未完成，全部工程待验保持'],['数据与联网','合成数据 · 无真实交易；无外部资源、真实 API 或数据库'],['发布状态','UX06-F Human 已授权正式发布；实际提交及 Pages 部署状态以 GitHub 回读为准']])}${notice('全部金额、图表、状态和操作为虚构情景，使用 JS Number。本演示不实现正式 N1/N2/N3、ExactRatio、来源、费用保护、算法、事务与恢复协议。本版使用独立本地存储键，避免改写原 M05 演示数据。完整文件保留独立窗口；嵌入预览使用同页切换，受宿主存储、下载和弹窗策略限制。',true)}${btn('导出完整 HTML','exportCandidate','','primary')}`);break;
 case 'demoTools':info('演示工具',`<p class="note">以下入口仅用于切换原型情景，不是正式产品附加功能。</p><div class="actions" style="justify-content:flex-start;margin-top:16px">${btn('演示情景 · '+scenarioLabel(),'scenarioList','','small')}${btn('重置当前情景','reset','','danger')}${pair?btn('模拟行情缺口','marketScene','block')+btn('恢复预置行情','marketScene','clear'):btn('模拟公共账户差额','accountScene','block')+btn('预置证据核清','accountScene','clear')}</div>${['trading','shadow'].includes(view.page)?orderSceneTools(pair,run):''}${(view.page==='portfolio'&&run?.purpose==='real'||view.page==='shadow'&&run?.purpose==='shadow')?portfolioCycleDemoTools(pair,run):''}${marketToolsExtra(pair,view)}${pair&&view.page==='backtest'?btTaskDemoTools(state,pair):''}`);break;
 case 'scenarioList':showScenarioList();break;
 case 'scenarioChoose':chooseScenario(id);break;
 case 'reset':resetActiveScenario();break;
 case 'accountScene':modal.close();direct(id==='clear'?'使用预置证据核清公共差额':'模拟公共账户来源差额','accountScene',{value:id});break;
 case 'legacyScene':direct('预置外部已处理证据（未调用 Binance）','legacyScene',{id});break;
 case 'legacyCheck':{let l=state.account.legacy.find(x=>x.id===id);operation('核对并确认遗留责任完成',`<div class="wide">${kv([['原周期',l.origin],['原订单',l.order],['方向',l.side],['保留额度',quantity(l.reserve)+' '+l.asset],['终态证据',l.evidence],['实际结果（预置）',l.outcome]])}</div>`,'legacyCheck',()=>({id}));break}
 case 'historyDetail':{let [z,pp,k]=id.split('|');if(pp==='shadow')showShadowHistoryDetail(z,k);else historyDetail(z,pp,k);break}
 case 'cleanHistory':case 'deleteSummary':{let [z,k]=id.split('|');direct(act==='cleanHistory'?'清理已可靠结束周期的旧明细；保留公共未清责任':'独立删除冻结摘要；明细清理资格及遗留待办不变',act,{id:k},{sym:z});break}
 case 'marketStatus':info('行情来源与质量',marketStatusContent(pair));break;
 case 'marketScene':modal.close();stopPlay();direct('切换预置行情质量情景','marketScene',{value:id});break;
 case 'profitOverview':{let real=pair.real;info('本交易对盈利概览',metrics([['运行实际权益',displayPriceKnown(pair)?fmt(equity(pair,real)):'—','USDT'],['完整已实现净收益',signed(real.pnl),'USDT','',tone(real.pnl)],['留存现金盈利',fmt(real.profit),'USDT']],3,true)+(displayPriceKnown(pair)?`<div class="chartbox">${curve(1,nav(pair,real)||1,'nav',2)}</div>`:notice('行情待核 · 当前权益与 NAV 曲线暂不可用；已实现收益及现金盈利仍可查看。'))+note('曲线为合成示意，不是历史经济权威；公共 BNB 排除在本周期 NAV 之外。'));break}
 case 'chartPlay':if(modal.open)modal.close();if(view.playing){stopPlay();draw(true)}else{view.playing=true;draw(true);timer=setInterval(()=>{if(view.page!=='market'||modal.open)return;if(view.offset>0){view.offset=clamp(view.offset+1,0,MAX_OFFSET);if(drag)drag.offset+=1;}applyAction('tick',{}, {},true)},2000)}break;
 case 'tick':if(modal.open)modal.close();if(view.offset>0){view.offset=clamp(view.offset+1,0,MAX_OFFSET);if(drag)drag.offset+=1;}applyAction('tick');break;
 case 'chart':if(modal.open)modal.close();zoomMotion=null;if(id==='latest')view.offset=0;else if(id==='ma'){view.showMA=!view.showMA;document.querySelectorAll('.market-main .mkt-legend span').forEach(el=>el.style.opacity=view.showMA?1:.4);}else view.zoom=Math.max(.55,Math.min(3.5,view.zoom+(id==='in'?.25:-.25)));if(view.page==='market')refreshChart();else draw(true);break;
 case 'printToggle':if(view.page==='shadow')checkShadowPrintTarget(pair,run,id);view.printing=!view.printing;if(view.page==='market'){redrawPrint();$('.market-main [data-action=printToggle]')?.focus({preventScroll:true});if(view.printing)$('#console')?.scrollIntoView({block:'nearest'});}else{draw(true);if(view.page==='portfolio'||view.page==='shadow')$('.portfolio-print [data-action=printToggle]')?.focus({preventScroll:true});}break;
 case 'printTop':{let log=$('#console');if(log&&$('#printJump')){log.scrollTop=0;syncPrintJump();}break;}
 case 'printLatest':{let log=$('#console');if(log&&$('#printJump')){log.scrollTop=log.scrollHeight;syncPrintJump();}break;}
 case 'print':if(view.page==='shadow')checkShadowPrintTarget(pair,run,id,true);applyAction('print');break;
 case 'newStrategy':editStart();break;
 case 'editStrategy':case 'copyStrategy':editStart(pair.strategies.find(x=>x.id===id),act==='copyStrategy');break;
 case 'copySnapshot':editStart(pair.snapshots.find(x=>x.id===id),true);break;
 case 'editorSection':view.editor.section=id;draw();break;
 case 'treeAddLeaf':{let x=getAt(view.editor,id);x.children.push(leaf('item-'+Date.now()+'-'+view.editor.next++));draw(true);break}
 case 'treeAddGroup':{let g=getAt(view.editor,id);need(id==='config.root','不允许第三层组');let k='item-'+Date.now()+'-'+view.editor.next++;g.children.push(group(k,[leaf(k+'-s')]));draw(true);break}
 case 'treeRemove':{let bits=id.split('.'),i=Number(bits.pop()),arr=getAt(view.editor,bits.join('.'));arr.splice(i,1);draw(true);break}
 case 'saveEditor':{let ed=view.editor;need(ed.rev===state.rev,'其他窗口状态已变化，请重新打开源配置，避免覆盖新修订');let result=transition(state,view.sym,'real','saveStrategy',{id:ed.id,name:ed.name,config:ed.config});state=result.state;write();view.editor=null;view.tab='策略管理';draw();toast(result.message);break}
 case 'exitEditor':discardEditor(()=>{view.editor=null;draw()});break;
 case 'snapshotFilter':view.tab='应用快照';view.snapFilter=id;draw();break;
 case 'snapshotDetail':{let x=pair.snapshots.find(x=>x.id===id);need(x,'快照不存在');info('不可变应用快照',kv([['原策略名称',x.name],['所属周期',x.run],['快照',x.id],['实际应用时点',x.at],['源状态',pair.strategies.some(z=>z.id===x.source)?'存在':'源配置已删除']])+configSummary(x.config),true);break}
 case 'deleteStrategy':direct('永久删除源策略；不会停止当前交易，现存快照和回测固定配置保留','deleteStrategy',{id});break;
 case 'compareStrategy':{need(pair.strategies.length>=2,'至少保存两份策略');show('两份同币种策略并排比较',`<div class="formgrid">${sel('left','左侧策略',stratOptions(pair),pair.strategies[0].id)}${sel('right','右侧策略',stratOptions(pair),pair.strategies[1].id)}</div><div id="compareBody" style="margin-top:16px"></div>`,true);let update=()=>{let a=pair.strategies.find(x=>x.id===modal.querySelector('[name=left]').value),b=pair.strategies.find(x=>x.id===modal.querySelector('[name=right]').value);$('#compareBody').innerHTML=a&&b&&a.id!==b.id?`<div class="split equal"><section class="panel"><h3>${esc(a.name)}</h3>${configSummary(a.config)}</section><section class="panel"><h3>${esc(b.name)}</h3>${configSummary(b.config)}</section></div>`:note('请选择两份不同策略')};modal.querySelectorAll('select').forEach(el=>el.onchange=update);update();break}
 case 'init':if(view.page==='shadow'){showShadowInit(pair);break}if(pp==='real'&&view.page==='portfolio'){showPortfolioInit(pair);break}operation('初始化 '+(pp==='real'?'实盘演示周期':'模拟周期'),sel('strategy','同交易对合法已保存源策略',stratOptions(pair))+n('capital',pp==='real'?'实际授权本金（虚构 U）':'初始虚拟本金 U',5000)+n('budget','固定买入预算 B',1000)+n('target','目标容量',5)+f('interval','正式评估间隔（秒）','15')+(pp==='shadow'?n('buyFee','买费率 %（必填）','')+n('sellFee','卖费率 %（必填）',''):`<div class="wide notice normal">新周期可授权 ${amount(eligible(state,true))}；不会自动认领旧基础资产。</div>`)+`<p class="note wide">初始化与首次启动分开；固定评估间隔只在初始化选择，运行期间不可改。双开关默认开启。</p>`,'init',x=>x,{after:()=>{view.tab='当前持仓'}});break;
 case 'start':direct('首次启动当前准确周期；核对必要条件','start');break;
 case 'control':applyAction('control',{value:id});break;
 case 'direction':applyAction('direction',{value:id});break;
 case 'reboot':direct('模拟重启：保留原控制和既有责任，临时打印清空','reboot',{}, {after:()=>{view.printing=false}});break;
 case 'recover':if(view.page==='shadow'){showShadowLifecycleAction(pair,run,'recover');break}direct('确认本周期恢复新自动判断；主控制与方向保持','recover');break;
 case 'risk':direct(id==='clear'?'按预置证据单独解除风险':'模拟 NAV 风险锁存','risk',{value:id});break;
 case 'apply':{let x=run;operation('应用源策略到本周期',sel('strategy','已保存源策略',stratOptions(pair))+`<div class="wide"><b>旧份额是否改绑卖出快照？</b><p class="note">默认不勾选。原买入快照、原订单及不合格份额不被改写。</p></div>`+checkList('positions',holdings(x).map(q=>[q.id,q.id+(sellReserved(x,q.id)>0?' · 有卖单占用（不可改绑）':' · 可选择'),false,sellReserved(x,q.id)>0])),'apply');break}
 case 'fund':{if(pp==='real')showPortfolioFund(pair,run,id);else showShadowFund(pair,run,id);break}
 case 'settings':if(pp==='real'&&view.page==='portfolio')showPortfolioSettings(pair,run);else showShadowSettings(pair,run);break;
 case 'lock':direct('切换人工锁；原订单和成交事实保留','lock',{id});break;
 case 'positionDetail':positionDetail(pair,run,id);break;
 case 'shareOrderDetail':openShareOrderDetail(pair,run,id);break;
 case 'sell':{let x=run.positions.find(x=>x.id===id);operation('人工限价卖出 · '+id,n('qty','数量 '+pair.symbol,rnd(x.qty-sellReserved(run,id)))+n('price','限价 USDT / '+pair.symbol,pair.price)+`<div class="wide">${check('lowConfirm','若低价偏离达到提醒阈值 5%，明确接受本次风险',false)}</div><p class="note wide">仅在已有可卖数量内建立 LIMIT GTC。此动作不自动成交，不撤改已有委托。</p>`,'sell',a=>({...a,id}));break}
 case 'orderDetail':showOrderDetail(pair,run,id);break;
 case 'cancel':showOrderAction(pair,run,id,'cancel');break;
 case 'orderUnknown':{need(['trading','shadow'].includes(view.page)&&pair&&run,'请选择准确的交易或模拟周期');const orders=unknownSceneOrders(run);need(orders.length,'当前没有可切换的未成交或部分成交订单');const choices=[['','请选择原订单'],...orders.map(o=>[o.id,o.id+' · '+o.side+' · '+o.status])];operation('模拟订单结果未知',`<div class="wide">${kv([['交易对',symName(pair)],['用途',pp==='shadow'?'SHADOW · 虚拟资金':'REAL · 实盘演示'],['原周期',run.id]])}</div><div class="wide">${sel('id','选择原订单',choices,'')}</div><p class="note wide">仅改变该原订单的合成结果状态。原占用、已成交数量及费用保持；不提交真实请求。</p>`,'orderUnknown',a=>{need(orders.some(o=>o.id===a.id),'请选择本周期允许切换的原订单');return {id:a.id}},{sym:pair.symbol,purpose:pp,previewMessage:'确认后仅将选中的原订单标记为结果未知，原占用不释放。',preview:(a,before,after)=>{const old=before.pairs[pair.symbol][pp].orders.find(o=>o.id===a.id),next=after.pairs[pair.symbol][pp].orders.find(o=>o.id===a.id);return kv([['原订单',old.id],['状态',old.status+' → '+next.status],['原占用保持',quantity(old.reserve)+(old.side==='买入'?' U':' '+pair.symbol)],['已成交保持',quantity(old.filled)+' '+pair.symbol],['费用保持（预置）',old.fee]]);}});break;}
 case 'orderCheck':showOrderAction(pair,run,id,'orderCheck');break;
 case 'end':{if(view.page==='shadow'){showShadowLifecycleAction(pair,run,'end');break}if(pp==='real'&&view.page==='portfolio'){showPortfolioEnd(pair,run);break}let x=run,real=pp==='real';operation('结束 '+(real?'实盘':'模拟')+' 周期',`<div class="wide">${kv([['准确周期',x.id],['期末权益（预置）',amount(equity(pair,x))],['现金与盈利',amount(x.cash+x.profit)],['剩余基础资产',quantity(sum(holdings(x),z=>z.qty))+' '+pair.symbol],['未清原订单',x.orders.filter(active).length+' 笔'],['完整已实现净收益',amount(x.pnl)]])}</div><p class="note wide">${real?'冻结结束摘要并交接剩余资产与原责任；不会自动清仓、撤单或划转。':'可靠收尾本周期未结模拟订单；不强制平仓，不进入公共真实账户。'}</p>`,'end',()=>({}),{after:()=>{view.tab=real?'当前持仓':'历史周期';view.printing=false}});break}
 case 'newDataset':showBtDatasetCreate(pair);break;
 case 'datasetDetail':showBtDatasetDetail(pair,id);break;
 case 'datasetPage':{need(view.page==='backtest'&&view.tab==='数据集管理'&&pair,'请选择本交易对数据集');let page=Number(id);need(Number.isInteger(page)&&page>=0,'页码不合法');btDatasetPages.set(btDatasetPageKey(pair),page);draw();break}
 case 'renameDataset':showBtDatasetRename(pair,id);break;
 case 'datasetReady':case 'datasetDelete':showBtDatasetAction(pair,id,act);break;
 case 'newTask':btForm();break;
 case 'reuseTask':{const old=pair.tasks.find(x=>x.id===id);need(old,'原回测任务不可取，请重新进入');btForm(old);break;}
 case 'btTaskPage':case 'btChildPage':{need(view.page==='backtest'&&view.tab==='回测任务'&&pair,'请选择本交易对任务');const parts=id.split('|'),page=Number(parts.at(-1));need(Number.isInteger(page)&&page>=0,'页码不合法');if(act==='btTaskPage')btTaskPages.set(btTaskKey(pair),page);else btChildPages.set(btChildKey(pair,btTaskById(pair,parts[0])),page);draw(act==='btChildPage');break;}
 case 'advanceTask':{need(view.page==='backtest'&&pair&&modal.open&&b.closest('.bt-task-demo'),'仅从本交易对演示工具推进预置历史');const panel=b.closest('.bt-task-demo');need(panel.dataset.rev===String(state.rev)&&panel.dataset.sym===pair.symbol&&panel.dataset.scenario===scenarioId,'演示依据已变化，请关闭后重新打开工具');const select=modal.querySelector('[name="btDemoTask"]');need(select&&select.value,'请选择原演示任务');const t=btTaskById(pair,select.value);if(applyAction('advanceTask',{id:t.id}))modal.close();break;}
 case 'cancelTask':showBtTaskCancel(pair,id);break;
 case 'cancelChild':{let [k,c]=id.split('|');showBtTaskCancel(pair,k,c);break}
 case 'btCompareOrder':case 'btComparePage':case 'btOtherResultPage':btCompareAction(pair,act,id,b);break;
 case 'resultSelect':{need(view.page==='backtest'&&pair,'请选择本交易对结果');let [k,c]=id.split('|'),t=btTaskById(pair,k);need(c?!!btChildById(t,c).result:t.children.some(x=>x.result),'原指定结果不可取');view.resultTask=k;view.resultChild=c;view.tab='回测结果';draw();break}
 case 'btConfig':{need(view.page==='backtest'&&pair,'请选择本交易对固定配置');let [k,c]=id.split('|'),t=btTaskById(pair,k),x=btChildById(t,c);if((view.tab||'回测结果')==='回测结果'){info('固定回测配置',btResultBasis(pair,t,x),true);break;}info('固定回测配置',kv([['任务',t.id],['子运行',x.id],['原策略名称',x.name],['独立初始虚拟本金',amount(t.capital)],['固定费率',t.buyFee+'% / '+t.sellFee+'%'],['固定评估间隔',STR.scheduleLabel(t)],['原源修订',x.sourceRevision||'未记录'],['固定输入',t.dataset],['固定区间',t.start+' — '+t.end]])+configSummary(x.config),true);break}
 default:toast('未定义操作',true)
 }}catch(e){interactionError(e.message)}}
// Delegate real controls directly; do not clone dialog buttons into the page.
modal.addEventListener('click',handleUIAction);
modal.addEventListener('close',()=>{if(modal.open)return;flushPassiveRefresh();restoreDialogOrigin();});
window.addEventListener('storage',receiveStorageUpdate);document.addEventListener('compositionstart',e=>{if(root.contains(e.target))composingView=true;});document.addEventListener('compositionend',()=>{if(!composingView)return;composingView=false;setTimeout(flushPassiveRefresh,0);});let resizeTimer;window.addEventListener('resize',()=>{clearTimeout(resizeTimer);resizeTimer=setTimeout(resizeView,180)});setInterval(()=>{const el=$('#clock');if(el)el.textContent=timeText().slice(11,19)+' 北京时间'},1000);draw();
