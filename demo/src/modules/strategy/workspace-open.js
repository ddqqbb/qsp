const STR=((hostDraw,hostIcons,hostShow)=>{
let pair=null,tx=null;
const icons={...hostIcons};
const icon=k=>`<svg viewBox="0 0 24 24" aria-hidden="true">${icons[k]||icons.home}</svg>`;
const btn=(label,action,id='',cls='',ico='')=>`<button type="button" class="btn ${cls}" data-action="${esc(action)}" data-id="${esc(id)}">${ico?icon(ico):''}${esc(label)}</button>`;
function bind(){pair=p();return pair;}
function persist(){if(!tx)return;if(JSON.stringify(state)!==tx.before){state.rev=(state.rev||0)+1;state.seq=Math.max(state.seq||200,sourceSeq,runSeq);write();tx.before=JSON.stringify(state);tx.committed=true;}}
function draw(keep=false){persist();hostDraw(keep);}
const tabs=(names,selected)=>`<div class="tabs" role="tablist">${names.map(n=>`<button type="button" class="tab ${n===selected?'active':''}" data-action="tab" data-id="${esc(n)}" role="tab" aria-selected="${n===selected}">${esc(n==='策略管理'?'策略库':n)}</button>`).join('')}</div>`;
function show(title,body,wide=false,footer=''){hostShow(title,body,wide,footer||btn('关闭','close'));}
Object.assign(icons,{search:'<circle cx="10.5" cy="10.5" r="6.5"/><path d="m15.5 15.5 4 4"/>',plus:'<path d="M12 5v14M5 12h14"/>',copy:'<rect x="8" y="8" width="12" height="12" rx="2.5"/><path d="M15 5V4H6a2 2 0 0 0-2 2v9h1"/>',compare:'<rect x="3" y="4.5" width="18" height="15" rx="2.5"/><path d="M12 5v14M6.5 9h2M15.5 9h2M6.5 13h2M15.5 13h2"/>',info:'<circle cx="12" cy="12" r="9"/><path d="M12 11v6M12 7v.5"/>',arrow:'<path d="M7 17 17 7M8 7h9v9"/>'});
