# V4 临时决议与R13分阶段边界

| 编号 | 事项 | 状态 |
| --- | --- | --- |
| V4-R12 | Backtest轻量化 | HUMAN_PASS；原固定验收正文及状态收口见[WORKFLOW](06-WORKFLOW.md#checkpoint) |
| R13-PRE-R1 | 定向修订、PRE-R1-N01～03 | HUMAN_CONFIRMED，联合准备自检PASS_WITH_NOTES |
| R13-1 / A05 | 固定周期本金及公共资金重构 | HUMAN_PASS；原成果及N01定点闭合均已Human认可 |
| R13-PRE A01 | 相关来源确认退出 | HUMAN_CONFIRMED（不再作为本金资格合同） |
| R13-PRE A03/A04 | 原来源/人工资金流相关提案 | 作废，不恢复 |
| R13-PRE A02、B01～B03 | 仍适用的已确认原则 | 适用原则保持，未完成事项转交 V5 |
| R13-2 | Account及真实资产重构 | HUMAN_PASS；联合静态自检PASS_WITH_NOTES、N01 CLOSED、实际SYNC_PASS及固定验收基线已Human认可 |
| R13-3 | 独立遗留数据与实际交接 | HUMAN_PASS；实际SYNC_PASS及固定验收基线已Human认可 |
| R13-4 / A01、B01 | 遗留实际本人操作及轻量页面 | HUMAN_PASS，24路径联合静态自检PASS_WITH_NOTES、SYNC_PASS及完整回读均获认可，见[正式基线](06-WORKFLOW.md#r13-five) |
| R13-5 / A01、B01 | 不可交易尾量及三用途经济 | 均选 A，阶段成果已获 HUMAN_PASS。按独立活动share、人工锁及整笔遗留资产核数量与责任；[非成交退出结算](modules/portfolio/ECONOMICS.md#tail-settlement)及[数据约束](03-DATABASE.md#tail-effect)承接。固定验收见[工作流程](06-WORKFLOW.md#r13-five)。 |

## 专项分阶段承接

初始基线 main `3652160b96cad218d5d47738524bd995023dbc2b`，Root Tree `b1be835620c8744f6e7ac3b4c1a34727bab1d3d9`。原专项分支为 `docs/r13`。现行正式入口为 `main/docs/`。R13-1仅固定本金、公共实际可用、实际初始化归属、固定E0及相关owner、数据、接口、验收；唯一有效主定义见[索引](01-INDEX.md)、[资本](modules/portfolio/CAPITAL.md#pf-05)、[NAV](modules/portfolio/RISK.md#pf-17)、[初始化](modules/portfolio/LIFECYCLE.md#pf-40)。原历史确认/验收按固定Git正文保留，不在此建立重复规格。

R13-2 Account及真实资产完整成果已获Human最终认可，固定docs/r13 HEAD `1e39603925fde9bab011fe99b9b22caf81afd054`、Root `c32b0ceae89fba9c23fbe56ff5aa000ed5d87812`、Docs `45ac66f82be9be6473f2a7383b9c8740cb7e13f2`、最终联合核查证据Blob `5c35b45fe63115c354a8f0e2d55d013ddd5eb47a`；不另做状态同步。R13-3独立存储及真实END交接已获Human最终认可，固定HEAD `0e2628bc6732ecc80ddee1f8667e1990f6f69005`、Root `567742cf64b0e528b1d7c2b8fe276a46b1ef4189`、Docs `0a06df061db7e869e07668e5e58b9cd163b3882d`，联合核查Blob `8a81fb979fa50c9cd3c322614933004895d5130e`、实际同步回读Blob `4fb8704808a1f02b97384f08e35095671a102b1f`。R13-4仅本人独立遗留卖出/准确撤单/确证未H取消/整笔RETURN及既有核查/ADJUST/COMPLETE实际接缝，A01=A、B01=A，不建资产独立核查/定时任务。R13-5沿PRE A02统一对应数量条件，REAL归普通公共原币，模拟仅退出原虚拟运行。R13 已阶段性收尾，整体未最终验收。R13-6 和 R13-FINAL 原计划停止。完整删除、已确认但尚未落实的取舍、未决候选及联合核查分别按原状态转交 V5。未决事项不改变现行规则。保实际自身事实、必要资源及原安全、E05固定保留/遗留和历史删除安全、真实订单及尾量责任；普通外部资产流水、人工变化确认、归属候选及混用解除已退出。禁止提前删除必要安全依据、恢复退役资金分类或人工调资、启用代码/DDL/真实交易。

### R13-1-N01：跨owner接缝定点闭合

Human正式认可原R13-1授权范围43文件修改、23项验收映射、三表三HTTP退出、R12状态收口及专项同步成果，并独立授权本次四路径最小定点闭合。固定父提交 [da1e92ba](https://github.com/ddqqbb/qsp/tree/da1e92ba4b69435c594e040b390a1e83bdb0eae6/docs)，Root Tree `3253c3f75881aa0974d1b1b8f19d03a996d1f152`。原N01发现的两份白名单外文件旧口径，现已实际定向替换：[MK-21](modules/market/PRICE.md#mk-21)及其相关待验共8行（215/217/256/278/279/291/294/385），[TR-31](modules/trading/QUERY.md#tr-31)及联合承接共4行（245/248/285/340）。原两文件27+112条验收行及编号/映射保持；仅MK-21-T04/T07、TR-31-T22定向承接固定E0/实际资产归属和原安全验证目标。两文件未新增功能、表、接口或数据权威；N01两目标文件定点正文闭合，实际同步证据随交付，最终阶段Human认可已在后续明确指令完成。

本轮复核另见[PF-44原批量只读DTO](modules/portfolio/LIFECYCLE.md#legacy-protection-read)固定父版本673行“原来源及剩余资格”的历史措辞。该文件不属本次四路径授权，保持原Blob；此措辞不得作为恢复已退出的历史资金类别、来源认领或单独额度资格的依据。实际证据及只读责任依PF-05/10/44与TR-31主定义；在后续获准的含该文件批次（优先R13-2实际接缝核查，必要在R13-3/4重构承接）定向净化。登记为R13-1-N01-NOTE01，非新增A/B取舍，不阻本次两文件定点闭合，不宣称全局R13净化完成；不另启动专项步骤或先行修改。原真实外部事实、价格时序、责任占用、已应用差额、未知和安全依据不删除。

R13-2已在获准Portfolio/LIFECYCLE正文实际定向净化N01-NOTE01，静态引用与语义承接核查完成；不另设闭合流程。原R13-1最终固定HEAD `d544f6fa961fa77d11ba0f0e59c9daffb98da539`。

全部工程NOT_EXECUTED。原专项实施期间 main 和 docs/replan 保持不变。阶段同步证据由实际Git对象及回读交付。PRE-R1-N01～03及全部适用NOTE、P0/D和待验证责任保持。

### R13-2-N01 定点引用接缝（CLOSED）

Human独立授权仅Portfolio/RISK.md第13行三退役引用及PF-01～04范围措辞。实际仅改该行（原199行及其它198行不变、原36项验收及原安全/NAV/风险保持），转接AC-22、PF-03/25、PF-01～03。实际Blob `c5194970ef36e3636ba3193ec46a2fcd21bfe5f0`，完整回读一致。R13-2-N01 CLOSED；不额外启动验收或状态同步流程。现行全部相对引用核查通过，原193项退役验收逐项映射保留。

R13-2联合静态自检PASS_WITH_NOTES：原适用技术待验不关闭。实际读取job/需求原键及计量、可靠在途/同库短门/故障及权限/真实来源（J08-2、J06-5-N02、B-01～04/SEC）；资产截面与受管责任可比性、共享资源缺口/费用/人工部分退出、真实时效及H边界（AC-22、PF-05/10、B-05及原N1/N2/N3适用部分）；遗留原责任、费用迟到、E05-N04及实际历史安全保留由 V5 继续核查，均D待验。全部NOT_EXECUTED，不视静态设计为实际工程通过。
