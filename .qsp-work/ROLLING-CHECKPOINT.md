# QSP V4｜滚动工作记录

> 2026-12-13；当前停点：R13-4 HUMAN_PASS；R13-5尚未启动。专用维护分支：work/checkpoint。供当前R13及以后开发手册专项复用，不是正式设计、第二业务权威、产品新决议或工程授权。正式正文、Human最新明确授权及固定Git证据优先。仅在实际获准工作中更新，不后台自动运行。

## 1. 新会话恢复

继续原QSP V4开发手册工作。优先读取本文件（ddqqbb/qsp，work/checkpoint，.qsp-work/ROLLING-CHECKPOINT.md），核当前正式远端身份及实际有效授权，按005完整工作标准、008效率优化、025轻量GitHub维护、026彻底净化和原有效协作约定继续。按固定对象恢复最近真实检查点，不重复已完成阶段，不把临时候选当正式权威，不自动扩大授权。保留完整授权、方案确认及阶段认可交互按钮（点击直接发送完整指令，而非短句或仅复制摘要）。当前状态、必要证据及下一步优先，不重放整个历史会话。

## 2. 唯一最新状态

- 仓库 ddqqbb/qsp；当前正式专项 docs/r13。main/docs为正式手册入口，专项获准正式设计及后续main合入分别管理。临时分支不是正式正文来源。
- R13-1 固定本金及公共资金：HUMAN_PASS（N01已闭合）。
- R13-2 Account及真实资产：HUMAN_PASS（N01 CLOSED，R13-1-N01-NOTE01已定向承接）。
- R13-3 遗留独立存储及实际原子交接：HUMAN_PASS，联合静态自检PASS_WITH_NOTES，实际正式同步SYNC_PASS。Human已明确认可完整交付及中断恢复。
- R13-4 遗留实际操作：HUMAN_PASS，完整正文、联合静态自检PASS_WITH_NOTES、正式SYNC_PASS及24份全文回读已获Human正式认可；R13-5/6/FINAL未启动、未授权。
- 全部工程NOT_EXECUTED。禁止未另行授权的main合入、Codex、代码、DDL或真实账户操作。
- R13-3 HUMAN_PASS已在R13-4正式正文承接；R13-4 HUMAN_PASS不单独产生正式状态提交，下一次获准WORKFLOW/PENDING时自然承接。当前正式正文仍为原交付状态，不是业务设计遗漏。
- 本次仅阶段认可及滚动记录维护；原R13-4实施授权已完成，不扩展至后续阶段。

### 当前固定R13-4正式设计验收基线

| 对象 | SHA |
| --- | --- |
| docs/r13 HEAD | `6cac9a179c6fb3fd1bc2620ed6ee55d017a69091` |
| Root Tree | `17e80ecbddb0ddfefe065d6f72e6e6c6d75c7852` |
| Docs Tree | `dd0a1e776af087a4b73dce7c58647ae10b6db491` |
| 最终联合核查证据Blob | `e7343fe26499a79d555cb548136e95bb228c53bb` |
| 最终同步回读证据Blob | `173f84236a11c0ba746ddebce50a6796737c1d73` |
| 唯一父提交（R13-3） | `0e2628bc6732ecc80ddee1f8667e1990f6f69005` |

[固定正式正文](https://github.com/ddqqbb/qsp/tree/6cac9a179c6fb3fd1bc2620ed6ee55d017a69091/docs)。

222功能、2809主定义＋55跨owner＝2864验收、原193退役映射、142HTTP/SSE（7 SSE）、23组136Java方法、73详细表、6134相对引用零失效；24目标全文及Blob一致，累计1,344,735字符；28非目标Blob/mode保持、52文件、正常非强制快进ahead 1/behind 0。全部适用原P0/D/NOTE及工程门槛保留。

### 历史R13-3正式验收基线（仅追溯）

| 对象 | SHA |
| --- | --- |
| docs/r13 HEAD | `0e2628bc6732ecc80ddee1f8667e1990f6f69005` |
| Root Tree | `567742cf64b0e528b1d7c2b8fe276a46b1ef4189` |
| Docs Tree | `0a06df061db7e869e07668e5e58b9cd163b3882d` |
| 最终联合静态核查证据Blob | `8a81fb979fa50c9cd3c322614933004895d5130e` |
| 最终正式同步回读证据Blob | `4fb8704808a1f02b97384f08e35095671a102b1f` |
| 唯一父提交（R13-2） | `1e39603925fde9bab011fe99b9b22caf81afd054` |

[固定正式正文](https://github.com/ddqqbb/qsp/tree/0e2628bc6732ecc80ddee1f8667e1990f6f69005/docs)。

R13-3原实际正常非强制快进ahead 1/behind 0，26目标完整正文回读一致（1,447,362字符，非字节数），27路径上限、26实际修改、26非目标Blob/mode保持、52文件规模、零新增/删除/异常mode/超白名单。222功能，2786唯一主定义＋55原P04跨owner验收＝2841项，14项原验收定向承接且原ID及映射保持，193项退役验收逐项处置及有效目标保持，138 HTTP/SSE（7 SSE），23组135Java公开方法，73详细设计表（非最终物理表数），51份Markdown，6129处相对引用零失效。保原适用69场景、52原编号NOTE、77非编号待验、P0/D/E05-N01～05、原决议、安全合同及真实工程启用门槛；数量不代替语义核查。

当前实际检查的原分支：docs/r13为上述R13-4 HEAD；main `3652160b96cad218d5d47738524bd995023dbc2b`；docs/replan `fe3d571955e99f49e40866791649253514a9fa5b`；qsp-v1 `d813604e99ee8dca3e5bb22ba01203cdb81f98b7`；test/ui-demo `ae52728e6bd120a57afd20d0ae65043adcf52dce`。实际固定Root/Docs Tree与52文件一致，递归Tree未截断；work/checkpoint无命名冲突，原基线无.qsp-work记录。建立后的记录分支身份、正文回读及其他分支保护以实际GitHub结果为准，不在正文自填本提交SHA造成循环引用。

### 必要历史索引（不重复全量检查）

- R13-2固定HEAD `1e39603925fde9bab011fe99b9b22caf81afd054`；Root `c32b0ceae89fba9c23fbe56ff5aa000ed5d87812`；Docs `45ac66f82be9be6473f2a7383b9c8740cb7e13f2`；证据 `5c35b45fe63115c354a8f0e2d55d013ddd5eb47a`；72表。
- R13-1/N01固定HEAD `d544f6fa961fa77d11ba0f0e59c9daffb98da539`；Root `7717e7aba9f920d684cdf01d746a383d0ace50be`；Docs `f52c444d1559e1121b2a09ecc8c521b8a4924465`。
- 必要正式共同正文：docs/00-README.md、01-INDEX.md、02-SYSTEM.md、唯一03-DATABASE.md、04-DEVELOPMENT.md、05-PENDING.md、06-WORKFLOW.md。原批准历史及其它决议经固定WORKFLOW/Git引用追溯，不复制全历史。

## 3. 现行产品方向索引（不是新决议）

**R13-1/2：** 周期本金固定，只在唯一初始化授权实际公共USDT；活动盈利不直接复投，不恢复来源认领或人工调资。QSP不管理Binance外部资金活动经济归属；普通外部变化以真实资产证据体现，不造普通外部经济根、差异账、归属候选或混用解除。不定时读资产余额、不因普通策略轮或GET取私有证据；实际交易候选/发送及合法明确刷新、初始化/原责任核查按实际依赖取证，仍有效的同次证据可复用。不足/缺证限制实际依赖动作，不随意分摊、改内部归属或全局冻结；独立可证退出、准确取消及既成事实另核实际条件。A真实证据，P实际归属/经济/占用并集/可用量，T事实与执行。保持唯一H、Claim不可重领、原根防重、未知/灾后客观禁写、安全解绑及真实费用保护。主定义：account/RECOVERY.md#ac-22、account/SOURCE.md、portfolio/CAPITAL.md#pf-05/#pf-10、trading/EXECUTION.md#real-evidence-orchestration（均docs/modules/下）。

**R13-3：** T独立遗留订单trading_legacy_pending_order，P新增portfolio_legacy_asset（真实账户＋原scope来源＋asset唯一，含无挂单持仓）。不造伪订单、不复制旧份额/成本/NAV/完整历史及公共余额、不增第四用途。可靠可释放现金归普通公共；实际剩余受管基础资产、订单/未知独立承接。必要原事实、原应用、占用按真实存续归属迁属，原键/已应用/费用/防重不重置；真正共享原根只一份。原scope来源值不作活周期FK。END同库原子交接、E04冻结、S旧管理永久封闭、P资产及保护、T订单及必要原行迁属、活动资格释放及回执；无法保全真实责任则保ENDING，未知保实际影响。后继按独立原根/实际资源，不依赖旧周期或S管理；旧prepared失效重备。旧买晚成基础资产归独立资产，可靠释放旧卖净款归公共，真实差额一次、旧冻结成绩不变。固定R、实际归属/locked/消费及独立负担分开，有证并集防双扣。订单COMPLETE不自动卖出/归还/删除独立资产；资产仍需的原根同事务迁属或共享，无被删待办的存活依赖。主定义：DATABASE#legacy-data/#table-portfolio-legacy-asset，trading/LEGACY.md#tr-23，portfolio/LIFECYCLE.md#pf-43，trading/LIFECYCLE.md#tr-22，trading/FACTS.md#tr-04。完整删除执行仍R13-6，工程未验。

**R13-4（HUMAN_PASS）：** R13-4独立遗留人工限价卖出、已发送订单撤单、未发送且可可靠封闭的请求取消、实际资产归还公共、实际处理完成及页面/接口/安全闭环。按最新Human产品决议及实际正式owner核查；A/B实质取舍独立确认；不强制全部卖出、不恢复旧策略资格、不管理普通外部活动。R13-5尾量/三用途经济，R13-6完整删除及最终安全保留，R13-FINAL联合净化收口。031 A01=A、B01=A、最新核查优化及24路径实施成果均已获Human正式阶段认可。

## 4. 已获准工作机制（可跨专项复用）

1. 角色：Human产品/重要技术安全事务取舍及认可、授权；ChatGPT实际编制、必要核查、C类等价优化、获准GitHub同步及交叉复核；Codex仅经授权独立审核，不代取舍或改正文。A/B及超白名单独立确认。005不降质量；008不重复已通过工作/另开无意义PRE或状态提交；025轻量定点GitHub维护；026净化现行退役引用并保护适用历史映射和真实安全责任，不恢复旧兼容层。
2. 每次新任务先读此记录及实际正式基线，核必要owner正文、有效WORKFLOW和决议。实际必要阅读和核查在工具处理中完成，优先输出差异、异常、计数及证据ID，不将大段正文或所有旧历史反复送回会话；已核验未变Blob/mode证据可复用，不拿摘要替代实际核查。小批调用，失败不覆盖已保存成果。无精确上下文剩余量时按长任务风险提前保存，不等达到上限。
3. 分批编制按固定源路径、授权、实际Blob；每个重要实际检查点保存真实候选Tree/commit或证据Blob、已完成及未完范围，候选不等发布。最终实质/结构联合自检、白名单及非目标Blob/mode保护、正式父基线唯一父提交、预期HEAD保护、force=false正常快进、完整远端正文回读；正式同步成功不等回读完成。恢复先核实际远端，不重推、不重做。临时Git对象能否读取须按SHA实际核验，不能假定未引用对象永久保存；必要长期证据保护仍依获准正式机制。
4. 本记录采用通用work/checkpoint独立分支，初始父为R13-3正式HEAD，继承其正式文件但仅新增并维护.qsp-work/ROLLING-CHECKPOINT.md；继承的docs仅冻结副本，绝不作为现行设计来源、不得改动或合入任何正式分支。后续专项更换时只滚动此记录的当前阶段、正式基线、授权与未完成检查点，不因更新记录修改其他文件。每次重要实际成果/候选批次、实质决议、同步前后、回读批次、中断及阶段认可都在获准工作中真实更新；仅正常非强制维护临时分支，按当前临时HEAD核对及回读，禁止覆盖并发变化、改其它分支、混入秘密或私有账户数据。检查点写失败如实报告，不冒称已保存。不在无新任务时自动执行。固定正式历史只留必要索引，不追加整段过程，目标约3～6千中文字。
5. 回复只展示真实结果、关键变化、必要待验/阻断、证据和下一步；保持完整交互按钮，不每小批重复全量历史。当前记录来源为已实际读取的QSP-V4-滚动工作记录.md、最新Human认可及通用命名授权，已替代其中拟本地上传/尚未授权远端维护等旧状态。记录更新不替代Human认可，不因记录中的下一步自动启动下一阶段。

## 5. 当前检查点（每次实际进展覆盖本节）

- 031最新Human正式认可实际衔接PASS、R13-4定点PASS_WITH_NOTES/F01～F07、CHECKPOINT_SYNC_PASS；明确A01方案A（独立遗留资产本人部分/全部合法量LIMIT GTC卖出；仅整笔已核清实际剩余资产归还）、B01方案A（新遗留卖单唯一真实预占及原适用E05保护、核查和独立完成确认；不复制旧R或第二占用）。资产仅卖出/归还，无独立核查按钮/命令；订单按需核查及真实状态撤单/取消/完成；实际安全核验、有效证据复用、普通读取及预览不隐式联网；原卖出/确认/结果组件复用；ADJUST仅详情中可证条件及本人独立确认，不任填、不新增页面/第二权威。
- Human授权：按005/008/025/026及全部有效决议完整R13-4正式正文、必要定点核查、C类优化、联合静态自检、正常非强制正式同步及完整远端回读。固定唯一父、Root/Docs见第2节。白名单24路径：docs/01-INDEX.md、02-SYSTEM.md、03-DATABASE.md、04-DEVELOPMENT.md、05-PENDING.md、06-WORKFLOW.md；docs/modules/account/{README,RECOVERY,SECURITY,SOURCE}.md；docs/modules/trading/{README,ACCOUNT-BINDING,EXECUTION,FACTS,LEGACY,LIFECYCLE,QUERY}.md；docs/modules/portfolio/{README,CAPITAL,DECISION-INPUT,ECONOMICS,LIFECYCLE,POSITION,QUERY}.md。必要才改，保其余28文件；不增正式文件、业务表、第四用途、独立执行器、定时任务、兼容层；不恢复旧周期/S，不管理普通外部，不自动卖撤归还/强制释放。保护全部适用原222功能、2841验收、193退役映射、P0/D/NOTE/安全及工程门槛；新实质A/B及超白名单另确认。获准WORKFLOW/PENDING承接R13-3 HUMAN_PASS，不另增状态提交。保存重要候选/核查/同步回读检查点，完整交付后停止待阶段认可（此授权已执行完毕）。禁止R13-5/6/FINAL、main合入、Codex、代码、DDL、真实账户操作。
- 本轮实际恢复：临时源HEAD 3cb5016ed97096476780b268f995d4c5ca9e3e14、Blob fbc953393388fd028d6bba71800e10049a35a46c；正式HEAD/Root/Docs及52文件未截断、五原分支HEAD均匹配。F01～F07已在031定点核查：TR-10/11原run/share与遗留授权限制、TR-12未H关闭复用、PF-43无归还、TR-31无资产列表、DATABASE原运行身份/新卖单生命周期、只准Binance处理口径。不得重做准备。
- 当前实际阶段：24份全部正式候选正文及联合静态自检PASS_WITH_NOTES完成；实际已正式快进HEAD `6cac9a179c6fb3fd1bc2620ed6ee55d017a69091`、Root `17e80ecbddb0ddfefe065d6f72e6e6c6d75c7852`、Docs `dd0a1e776af087a4b73dce7c58647ae10b6db491`，唯一正式父R13-3。最终证据Blob `e7343fe26499a79d555cb548136e95bb228c53bb`，全局结构证据 `4f175b4534b19c06bd16e93bb3377a87cfec2746`，24份原/新全文结构批次 `ce653715454e45d648c861253a77944aeef20fb0`、`483eca55620c9e8726715cc8afa226a6355eb36b`、`06b89396689e395981a45b63440e7824e896a391`。复用原27未变Markdown Blob/mode已验证；51 Markdown、52文件，24目标、28非目标、零新增/删除/超白名单/mode变化，222功能、2809主定义＋55原跨owner=2864验收，原2786主定义ID/VX映射保持，23新增（TR-23+2/TR-24+4/TR-25+8/TR-31+4/PF-44+5），193退役映射逐行一致且目标有效，6134引用零失效，73表，142HTTP/SSE（+4，7 SSE不变），23组136方法（P原REAL组+readLegacyAssetPage）。04原NOTE ID保持，E05-N01～05/F05-N06只扩实际映射与适用效果，全部原开放责任保持。最后5路径定点修订、全文回读及验收行/引用/锚点/HTTP保持核验通过；PF-44同签名mode类型联合，目录历史口径及本次自检状态承接。源匹配中止及单批调用上限失败均已拆批恢复。无新增实质A/B或超授权。所有目标候选全文回读一致。实际正式update_ref成功，force=false，原HEAD保护；compare ahead 1/behind 0、单提交24文件，其他五分支同步前后不变；实际同步证据Blob `3e5e9e5da565e9b7722f222ad8fe3acd9113167f`。当前正式分支已移动，不重推；完整远端正文24/24全文及Blob逐份一致，累计1,344,735字符（非字节）；第三批证据 `10e271eafa2fdd292297b304c46074836d18698d`，前两批 `3dcccdd7a27a64b504a23cf0996dc639bc26086c`、`9ffcebe01462ff912ba2d20aa168ffe6b8fc21e2`。最终实际同步/全文回读证据Blob `173f84236a11c0ba746ddebce50a6796737c1d73`，SYNC_PASS。正式HEAD/Root/Docs/唯一父及其他四原分支最终复核匹配，正式单提交正常快进，不重推。R13-4完整设计已交付，联合静态自检PASS_WITH_NOTES及正式SYNC_PASS均已获最新Human认可，现HUMAN_PASS。按授权立即停止；不启动R13-5/6/FINAL、main合入、Codex、代码、DDL或真实账户操作。全部工程NOT_EXECUTED。后续新会话先实际读取本checkpoint，核固定正式HEAD及证据，再依Human后续独立授权行事，不重复准备、已完成审阅或重推，不另造状态提交。

- 最新阶段认可：Human正式认可R13-4 A01/B01方案A、全部最新遗留管理优化、24路径完整正文、原222功能及2841验收身份与适用语义保护、新增23验收与映射、2864验收、193退役映射、142HTTP/SSE、23组136Java方法、73表、6134引用零失效、28非目标Blob/mode保护、原P0/D/NOTE、SYNC_PASS及24份完整回读；固定对象见当前基线。认可原滚动HEAD `e180fdc64b91f89616c8ccf2fb11a28a950d9e58` 及CHECKPOINT_SYNC_PASS。仅登记HUMAN_PASS及本记录更新，不重新验收或同步，不新增正式状态提交；停止等待后续独立授权。
- R13-6待讨论：最终处理后完整安全删除、是否无需独立删除按钮/已处理历史页的建议，尚未获得独立设计或实施授权。不得将其作为R13-4新增正式决议，不提前改变现行安全保留。
