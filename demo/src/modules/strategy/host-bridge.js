const stratOptions=pair=>[['','请选择已保存源策略'],...pair.strategies.map(x=>[x.id,x.name+(STR.sourceCompatibility(x).state==='ok'?'':' · 版本待核')])];
function configSummary(c){return STR.safeFixedSummary(c);}
function editStart(source=null,copy=false){let tag='ed'+Date.now();view.editor={id:source&&!copy?source.id:null,name:source?(copy?source.name+' · 副本':source.name):'',config:source?CP(source.config):defaultConfig(tag),section:'基础配置',next:1,rev:state.rev};if(copy){let idx=0;const rename=g=>{g.id=tag+'-'+(++idx);if(g.children)g.children.forEach(rename)};rename(view.editor.config.root)}view.page='strategy';draw()}
function getAt(o,path){return path.split('.').reduce((a,k)=>a[k],o)}
function setAt(o,path,value){let bits=path.split('.'),key=bits.pop(),parent=bits.reduce((a,k)=>a[k],o);parent[key]=value}
