"""Only the three intentionally changed M02 main-area projections may be excluded
from older DOM comparisons. Actual current layout and relocated print behavior are
checked separately by print-desk-regression.py; do not exclude whole modules.
"""
M02_CLONE='''const c=el.cloneNode(true);
const jump=[...c.querySelectorAll('.trade-head [data-action=page][data-id=portfolio]')].find(e=>e.textContent.trim()==='资金与控制');
if(jump){const group=jump.parentElement;jump.remove();if(group.classList.contains('actions')&&!group.children.length)group.remove();}
c.querySelectorAll('.portfolio-workspace .tabs [data-action=tab][data-id="实时判断"]').forEach(e=>e.remove());
c.querySelector('.market #printArea')?.remove();
// M03 approved relocation and label changes; preserve data tables and configuration bodies.
c.querySelectorAll('.tabs [data-id="成交与费用"],.shadow-order-modes [data-id="成交与费用"],.shadow-workspace .tabs [data-id="运行配置"]').forEach(e=>e.remove());
c.querySelectorAll('.page-heading [data-action="fund"]').forEach(e=>e.remove());
c.querySelectorAll('[data-action="cancel"],[data-action="orderCheck"]').forEach(e=>{if(e.textContent.trim()==='单张取消')e.textContent='取消';if(e.textContent.trim()==='核查原结果')e.textContent='核查';});
c.querySelectorAll('.portfolio-funds .section-title,.portfolio-funds .fund-flow-tools,.portfolio-funds .shadow-fund-kinds,.portfolio-funds .fund-flow-head').forEach(e=>e.remove());
if(c.querySelector('.shadow-funds'))c.querySelector('.shadow-configuration')?.remove();'''
def m02_dom(page,clock=False,shadow_control=False):
    js='(el)=>{'+M02_CLONE
    if clock:js+='const t=c.querySelector("#clock");if(t)t.textContent="北京时间";'
    if shadow_control:js+='if(c.querySelector(".shadow-workspace"))c.querySelector(".run-control")?.remove();'
    return page.locator('#main').evaluate(js+'return c.innerHTML;}')
