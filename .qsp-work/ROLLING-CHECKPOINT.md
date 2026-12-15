# QSP V4｜滚动工作记录

> 2026-12-15；R13-1～4 HUMAN_PASS；R13-5正式同步及完整回读已交付，待Human阶段认可。专用维护分支：work/checkpoint。供当前R13及以后开发手册专项复用，不是正式设计、第二业务权威、产品新决议或工程授权。正式正文、Human最新明确授权及固定Git证据优先。仅在实际获准工作中更新，不后台自动运行。

## 1. 新会话恢复

继续原QSP V4开发手册工作。优先读取本文件（ddqqbb/qsp，work/checkpoint，.qsp-work/ROLLING-CHECKPOINT.md），核当前正式远端身份及实际有效授权，按005完整工作标准、008效率优化、025轻量GitHub维护、026彻底净化和原有效协作约定继续。按固定对象恢复最近真实检查点，不重复已完成阶段，不把临时候选当正式权威，不自动扩大授权。保留完整授权、方案确认及阶段认可交互按钮（点击直接发送完整指令，而非短句或仅复制摘要）。当前状态、必要证据及下一步优先，不重放整个历史会话。

## 2. 唯一最新状态

- 仓库 ddqqbb/qsp；当前正式专项 docs/r13。main/docs为正式手册入口，专项获准正式设计及后续main合入分别管理。临时分支不是正式正文来源。
- R13-1 固定本金及公共资金：HUMAN_PASS（N01已闭合）。
- R13-2 Account及真实资产：HUMAN_PASS（N01 CLOSED，R13-1-N01-NOTE01已定向承接）。
- R13-3 遗留独立存储及实际原子交接：HUMAN_PASS，联合静态自检PASS_WITH_NOTES，实际正式同步SYNC_PASS。Human已明确认可完整交付及中断恢复。
- R13-4 遗留实际操作：HUMAN_PASS，完整正文、联合静态自检PASS_WITH_NOTES、正式SYNC_PASS及24份全文回读已获Human正式认可；R13-5当前边界见第5节；R13-6/FINAL未启动、未授权。
- 全部工程NOT_EXECUTED。禁止未另行授权的main合入、Codex、代码、DDL或真实账户操作。
- R13-4 HUMAN_PASS已在R13-5的WORKFLOW及PENDING自然承接，无单独正式状态提交。
- 原R13-4实施授权已完成，不扩展至后续阶段。

### 当前R13-5正式交付（尚待Human阶段认可）

docs/r13 HEAD `8b9ee41c7bf4dd73b9e1d86a4dd3a38a52e6fe8c`，Root Tree `7353f08995840ffdc9be565f25768aa1d8e4d77a`，Docs Tree `60eec570bb4cced75b2e00bd4c39ba5f1f5dfe23`。唯一父为下列R13-4正式验收HEAD。静态证据 `d528253851ed3eae583c687a9e1f620148e6c19a`，正式快进与回读证据 `caceedd73af07b98cfe755932225966c2c2dbeda`。下次优先核这组对象及最新授权，禁止重推。

### R13-4正式设计验收基线（历史）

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

### 必要历史索引（仅追溯，不重复全量检查）

- R13-3固定HEAD `0e2628bc6732ecc80ddee1f8667e1990f6f69005`；Root `567742cf64b0e528b1d7c2b8fe276a46b1ef4189`；Docs `0a06df061db7e869e07668e5e58b9cd163b3882d`；联合核查 `8a81fb979fa50c9cd3c322614933004895d5130e`、回读 `4fb8704808a1f02b97384f08e35095671a102b1f`。原适用P0/D/E05-N01～05及工程门槛保留。
- R13-2固定HEAD `1e39603925fde9bab011fe99b9b22caf81afd054`；Root `c32b0ceae89fba9c23fbe56ff5aa000ed5d87812`；Docs `45ac66f82be9be6473f2a7383b9c8740cb7e13f2`；证据 `5c35b45fe63115c354a8f0e2d55d013ddd5eb47a`；72表。
- R13-1/N01固定HEAD `d544f6fa961fa77d11ba0f0e59c9daffb98da539`；Root `7717e7aba9f920d684cdf01d746a383d0ace50be`；Docs `f52c444d1559e1121b2a09ecc8c521b8a4924465`。
- 必要正式共同正文：docs/00-README.md、01-INDEX.md、02-SYSTEM.md、唯一03-DATABASE.md、04-DEVELOPMENT.md、05-PENDING.md、06-WORKFLOW.md。原批准历史及其它决议经固定WORKFLOW/Git引用追溯，不复制全历史。

## 3. 现行产品方向索引（不是新决议）

**R13-1/2：** 周期本金固定，只在唯一初始化授权实际公共USDT；活动盈利不直接复投，不恢复来源认领或人工调资。QSP不管理Binance外部资金活动经济归属；普通外部变化以真实资产证据体现，不造普通外部经济根、差异账、归属候选或混用解除。不定时读资产余额、不因普通策略轮或GET取私有证据；实际交易候选/发送及合法明确刷新、初始化/原责任核查按实际依赖取证，仍有效的同次证据可复用。不足/缺证限制实际依赖动作，不随意分摊、改内部归属或全局冻结；独立可证退出、准确取消及既成事实另核实际条件。A真实证据，P实际归属/经济/占用并集/可用量，T事实与执行。保持唯一H、Claim不可重领、原根防重、未知/灾后客观禁写、安全解绑及真实费用保护。主定义：account/RECOVERY.md#ac-22、account/SOURCE.md、portfolio/CAPITAL.md#pf-05/#pf-10、trading/EXECUTION.md#real-evidence-orchestration（均docs/modules/下）。

**R13-3：** T独立遗留订单trading_legacy_pending_order，P新增portfolio_legacy_asset（真实账户＋原scope来源＋asset唯一，含无挂单持仓）。不造伪订单、不复制旧份额/成本/NAV/完整历史及公共余额、不增第四用途。可靠可释放现金归普通公共；实际剩余受管基础资产、订单/未知独立承接。必要原事实、原应用、占用按真实存续归属迁属，原键/已应用/费用/防重不重置；真正共享原根只一份。原scope来源值不作活周期FK。END同库原子交接、E04冻结、S旧管理永久封闭、P资产及保护、T订单及必要原行迁属、活动资格释放及回执；无法保全真实责任则保ENDING，未知保实际影响。后继按独立原根/实际资源，不依赖旧周期或S管理；旧prepared失效重备。旧买晚成基础资产归独立资产，可靠释放旧卖净款归公共，真实差额一次、旧冻结成绩不变。固定R、实际归属/locked/消费及独立负担分开，有证并集防双扣。订单COMPLETE不自动卖出/归还/删除独立资产；资产仍需的原根同事务迁属或共享，无被删待办的存活依赖。主定义：DATABASE#legacy-data/#table-portfolio-legacy-asset，trading/LEGACY.md#tr-23，portfolio/LIFECYCLE.md#pf-43，trading/LIFECYCLE.md#tr-22，trading/FACTS.md#tr-04。完整删除执行仍R13-6，工程未验。

**R13-4（HUMAN_PASS）：** R13-4独立遗留人工限价卖出、已发送订单撤单、未发送且可可靠封闭的请求取消、实际资产归还公共、实际处理完成及页面/接口/安全闭环。按最新Human产品决议及实际正式owner核查；A01=A，独立资产本人部分/全量合法LIMIT GTC，RETURN仅整笔已核清实际剩余；B01=A，复用唯一真实预占、原E05保护、按需核查和独立完成，不复制R。资产只有卖出/归还，无独立核查按钮；ADJUST仅详情可证条件及本人独立确认；普通读取预览不隐式联网；不强制全部卖出、不恢复旧策略资格、不管理普通外部活动。R13-5尾量/三用途经济，R13-6完整删除及最终安全保留，R13-FINAL联合净化收口。031 A01=A、B01=A、最新核查优化及24路径实施成果均已获Human正式阶段认可。

## 4. 已获准工作机制（可跨专项复用）

1. 角色：Human产品/重要技术安全事务取舍及认可、授权；ChatGPT实际编制、必要核查、C类等价优化、获准GitHub同步及交叉复核；Codex仅经授权独立审核，不代取舍或改正文。A/B及超白名单独立确认。005不降质量；008不重复已通过工作/另开无意义PRE或状态提交；025轻量定点GitHub维护；026净化现行退役引用并保护适用历史映射和真实安全责任，不恢复旧兼容层。
2. 每次新任务先读此记录及实际正式基线，核必要owner正文、有效WORKFLOW和决议。实际必要阅读和核查在工具处理中完成，优先输出差异、异常、计数及证据ID，不将大段正文或所有旧历史反复送回会话；已核验未变Blob/mode证据可复用，不拿摘要替代实际核查。小批调用，失败不覆盖已保存成果。无精确上下文剩余量时按长任务风险提前保存，不等达到上限。
3. 分批编制按固定源路径、授权、实际Blob；每个重要实际检查点保存真实候选Tree/commit或证据Blob、已完成及未完范围，候选不等发布。最终实质/结构联合自检、白名单及非目标Blob/mode保护、正式父基线唯一父提交、预期HEAD保护、force=false正常快进、完整远端正文回读；正式同步成功不等回读完成。恢复先核实际远端，不重推、不重做。临时Git对象能否读取须按SHA实际核验，不能假定未引用对象永久保存；必要长期证据保护仍依获准正式机制。
4. 本记录采用通用work/checkpoint独立分支，初始父为R13-3正式HEAD，继承其正式文件但仅新增并维护.qsp-work/ROLLING-CHECKPOINT.md；继承的docs仅冻结副本，绝不作为现行设计来源、不得改动或合入任何正式分支。后续专项更换时只滚动此记录的当前阶段、正式基线、授权与未完成检查点，不因更新记录修改其他文件。每次重要实际成果/候选批次、实质决议、同步前后、回读批次、中断及阶段认可都在获准工作中真实更新；仅正常非强制维护临时分支，按当前临时HEAD核对及回读，禁止覆盖并发变化、改其它分支、混入秘密或私有账户数据。检查点写失败如实报告，不冒称已保存。不在无新任务时自动执行。固定正式历史只留必要索引，不追加整段过程，目标约3～6千中文字。
5. 回复只展示真实结果、关键变化、必要待验/阻断、证据和下一步；保持完整交互按钮，不每小批重复全量历史。当前记录来源为已实际读取的QSP-V4-滚动工作记录.md、最新Human认可及通用命名授权，已替代其中拟本地上传/尚未授权远端维护等旧状态。记录更新不替代Human认可，不因记录中的下一步自动启动下一阶段。

## 5. 当前检查点（按真实进度滚动覆盖）

- 实施前衔接031。来源 work/checkpoint HEAD `2a7e60ba9d43365fed3e80b7d1adf5ab216b9898`，Blob `ea467fa90c88fd7bbca63fb03d33b1ce46258c76`。分支及固定提交全文一致，唯一父e180fdc64b91f89616c8ccf2fb11a28a950d9e58；临时树只比R13-3增加本记录，其余52文件Blob/mode相同。正式分支HEAD、唯一父、Root及Docs、52文件递归未截断，第2节两证据Blob实读，24项身份/全文回读记录与现树一致。main `3652160b96cad218d5d47738524bd995023dbc2b`、docs/replan `fe3d571955e99f49e40866791649253514a9fa5b`、qsp-v1 `d813604e99ee8dca3e5bb22ba01203cdb81f98b7`、test/ui-demo `ae52728e6bd120a57afd20d0ae65043adcf52dce`保持。已读两分支入口、WORKFLOW/PENDING，R13-4阶段认可依031明确Human及本次指令，后续已自然承接。衔接PASS，未重做R13-4自检或重推。
- 031末讨论保留至R13-6另行确认：建议最终处理与完整安全删除结合，不新增独立删除按钮或已处理历史页面，不无理由永久保留已无实际责任的数据；仍有实际责任或必要共享安全依据不得误删。尚未正式确认或授权，不在R13-5提前实施。
- R13-6、R13-FINAL、main合入、Codex、代码、DDL、真实账户及资金操作均未授权、未启动。全部工程NOT_EXECUTED。

### R13-5 定点核查及已确认范围（Human确认A01=A、B01=A）

- 衔接检查点 `bf86d5a6a662542c8d85a75af93334b32558f542`，Blob `5fbd9c5c53b121d5fa9090adb5f1e6565a339c58`，仅本文件正常快进、全文回读CHECKPOINT_SYNC_PASS。中断后复核同一远端及证据，未重办。定点核查PASS_WITH_NOTES，证据Blob `68ffab3594806f682f75ba01bef1fdafc4d321ba` 已实读一致，含固定路径、行号、静态算例及拟白名单。正式docs下50份Markdown按固定HEAD读取，UTF-8字节及Git Blob重算一致，29份184行词命中含历史、反例，非缺陷数或全量重新验收。
- F01 PF-26/TR-07/10区分完整拟卖量与真正不可交易尾量。F02 PF-13/14/16、TR-04及ST-13/19/35/41～45需覆盖归并、初绑、容量、人工锁、机会、H/S及接续。F03 PF-23～25/32、PF-17～19/42/48须分开真实成交与尾量退出、统计及NAV。F04 DATABASE 1731三类根，1803无Fill责任分支禁记损益，1799/1803/2291/2359仍有第六/五类遗留措辞，定向净化，不恢复旧根。F05 PF-43/44、TR-21～25订单COMPLETE和资产归属独立。F06 AC-04/05/09/22、TR-12/34真实证据、资源并集与解绑不放宽。F07 TR-16/17、SH-13/15、BT-20及结果须保持真实截止差异。
- 继承PRE A02三用途对应一致及既有尾量方向。真实正余量按适用数量网格及最小数量确证无法形成任何正合法卖量且责任核清，才自动退出，无逐次确认、不扫尾/兑换/补买/拼仓。价格致最低名义额不足、暂停、最大量额、可用不足、显示零、锁定或缺证不构成判据。仍有合法量时保完整Q/C，不先剥尾。REAL归普通公共原币，模拟仅退出本scope。以下细化已获Human本轮确认。
- R13-5-A01确认A：活动按独立可卖share整份余量，不跨份额拼量；可再归并/到账未证保留，含首笔到账即不足；人工锁生效时暂不自动转出。遗留按真实账户＋原scope＋asset独立整笔，不拆订单，不承袭旧管理。订单完成不代尾量核验，不自动调整R/完成/删除；正常可交易遗留仍本人操作。原合法经济交付、责任闭包、补证和正常截止有界复核，复用有效证据，仅沿原获准用途，不定时、不借普通轮/GET/预览取证。缺口、可能H、订单/取消/费用/占用/未应用或必要归属未清保受影响责任。退出后按原完整集合核容量，旧候选失效、初绑不悬空、不复活H/S。
- R13-5-B01确认A：P沿原应用、原分配及操作回执记录独立非成交退出效果。以原scope及share创建分配或独立遗留资产、真实取得批次及稳定效果键定位，覆盖全部实际原根和成员，修订不换键。保三类经济根，不向RESPONSIBILITY塞损益；同库全序锁核、原键防重、提交未知核原结果、修订按真实前序差额，新增到账独立核。活动余现金成本计未回收，完整经济成本负值一次入退出损益，与逐Fill收益分列并汇总，不双扣或重分类。退出生效业务日，补正回原日；无现金流、假成交或本金/E0变动。NAV仅移出受管量，风险按真实观察；正常截止先核再冻结，未证REAL安全交接，遗留只改归属不改旧成绩。SH正常原核撤、BT保原截止GTC，失败/异常封闭不补账。TR-16例成交+10、余成本0.5，符合退出才合计9.5；PF-26例余经济成本9027/10009，同价同费退出后合计10.985。
- 授权上限38路径，仅必要才改，所有名称加.md。docs/{01-INDEX,02-SYSTEM,03-DATABASE,04-DEVELOPMENT,05-PENDING,06-WORKFLOW}；docs/modules/下account/{README,RECOVERY,SECURITY,SOURCE}，portfolio/{README,CAPITAL,DECISION-INPUT,ECONOMICS,LIFECYCLE,POSITION,QUERY,RISK}，trading/{README,ACCOUNT-BINDING,EXECUTION,FACTS,LEGACY,LIFECYCLE,QUERY,SIMULATION}，strategy/{README,APPLICATION,BUY,CONTROL,STOP-LOSS,TAKE-PROFIT}，shadow及backtest各{README,EXECUTION,RESULT}。六模块README及策略CONTROL仅必要目录/管理接续。其余14及所有未改Blob/mode保护。
- 最新Human明确认可衔接PASS、定点PASS_WITH_NOTES/F01～07、CHECKPOINT_SYNC_PASS及0fdcb606eabe0122db8ad7f2fc50f46b003e434c第5节完整方案。正式授权以上38路径上限，按005/008/025/026、固定第2节R13-4唯一父基线、原决议完整编制R13-5、C类优化净化、自然承接R13-4 HUMAN_PASS。保护原222功能/2864验收身份和适用语义/193退役映射、接口、73表、P0/D/NOTE、工程门槛和全部未改Blob/mode，新增验收完整映射。实际检查点同步；联合静态自检通过无阻断、预期HEAD保护后正常非强制快进docs/r13，完整回读全部目标正文/Blob、父及Tree。新增A/B或超范围另确认。交付后停待Human阶段认可；禁令不变。
- R13-5已交付正式提交 8b9ee41c7bf4dd73b9e1d86a4dd3a38a52e6fe8c，唯一父 6cac9a179c6fb3fd1bc2620ed6ee55d017a69091，Root 7353f08995840ffdc9be565f25768aa1d8e4d77a，Docs 60eec570bb4cced75b2e00bd4c39ba5f1f5dfe23。联合静态自检PASS_WITH_NOTES，证据Blob d528253851ed3eae583c687a9e1f620148e6c19a 实读一致。33份目标候选全文与Blob逐份回读，38上限内未改account/strategy/shadow/backtest各README及strategy/CONTROL，19非目标Blob/mode保持。222功能、2827主定义+55跨owner=2882，保原2864身份/映射，PF-13-T03/TR-25-T38定向澄清，新增PF-13+4/PF-24+6/TR-16+4/TR-25+4；193退役映射原行及目标保持。原142HTTP/SSE、23组136方法及73表保持，原6134链接及锚点保护，41新增全部有效。保真实来源/精度、并发/故障、迟到/恢复、P0/D/NOTE等全部工程门槛。R13-4 HUMAN_PASS已在本提交承接。
- SYNC_PASS。正式预期父保护且force=false，ahead 1/behind 0，仅一提交33文件。docs/r13分支实际全文及Blob 33/33一致，共1660924字符。提交、唯一父、Root及Docs、全部文件Blob/mode、其余原分支均复核一致。同步前检查点 4d6e3383d5a1dba1a317a301676ed171322c422b。本次实施授权已执行完，停待Human阶段认可，绝不自动启动R13-6或其它禁项。全部工程NOT_EXECUTED。
