# V2 开发手册编制入口

导航修订：r17。P0及P1-01～03既有Human验收保持。Human已正式接受P1-EXIT准确提交`26f3b5958042a42fc7bd14e15877703d721be409`的独立审核`PASS_WITH_NOTES`，批准`P1_EXIT_HUMAN_PASS`，仅表示P1文档设计阶段通过。八份核心规格原P1范围保持CONFIRMED；API r02、FRONTEND r02、PERSISTENCE r01、RECOVERY r02及其余已确认规格修订不变。Human已接受准确提交`513f43bdf7886c564d78e6cd04cf586591d1cd7f`的P2-02独立审核PASS_WITH_NOTES并批准文档PASS；TRADING／PORTFOLIO r01及四文p202-r01接续CONFIRMED，技术正文保持。Human另已接受准确提交`accbb37e408da87c90f42c2501e1da18b41c59f5`的P2-03独立审核`PASS_WITH_NOTES`并批准文档PASS；ACCOUNT／SECURITY r01及四文p203-r01的历史CONFIRMED保持。Human已接受准确提交`e4e9bdd76bdd0fd17736fa58017ff9d4581b9cb5`的独立定向审核`PASS_WITH_NOTES`，批准凭据r02文档设计验收：SECURITY r02、ACCOUNT credential-r02及四文p203-r02凭据范围接续CONFIRMED，未改范围沿用原验收。本地AES-256-GCM文件／同机主密钥／完全自动解锁、96位随机nonce及无永久台账方案保持。Human已正式接受准确提交`faa50a5b9ffca109b3581a01f017479f218cebe5`的P2-EXIT阶段完整性独立审核`PASS_WITH_NOTES`，批准`P2_EXIT_HUMAN_PASS`，仅表示P2文档设计阶段通过；P3未启动。工程验证尚未实测通过，不据此授予代码、main或真实账户／交易权限；准确验收事实与后续授权见[STATE](../STATE.md)。

本目录是`docs/replan`上的V2手册编制区。[HANDBOOK-PLAN r10](HANDBOOK-PLAN.md)保留七模块70项计划级能力、四类手册目录、七份初始模块主规格、四份核心合同及P0～P5依赖路线。其页首及P0停点保留原入库记录，本批不改计划正文；新的验收与授权以STATE为准。P0通过不等于整本手册完成，SYSTEM落盘也不构成业务开发授权。

| 阅读入口 | 用途 |
| --- | --- |
| [SYSTEM一页概览](architecture/SYSTEM.md#overview) · [依赖与权威](architecture/SYSTEM.md#modules) | 已验收的P1-01架构规格；七模块、单体运行、通信与故障边界 |
| [MARKET-DECISION](contracts/MARKET-DECISION.md#overview) | P1-02共同合同：时间、固定输入、质量、正式轮及候选可靠交接，P1-02已验收 |
| [MARKET](modules/MARKET.md#overview) | P1-02行情规格：适配、获取、重试／重连、缓存、API及查看／另存边界，P1-02已验收 |
| [STRATEGY](modules/STRATEGY.md#overview) | P1-02策略规格：版本、算法／组合／机会／止盈、正式保存与恢复、API及页面，P1-02已验收 |
| [API](architecture/API.md#overview) | P1公共REST／SSE、身份／表示、原操作只读查询与分页；P1-03已验收 |
| [FRONTEND](architecture/FRONTEND.md#overview) | P1页面／表单／状态、默认5秒展示、有界自动恢复及即时重要反馈；P1-03已验收 |
| [PERSISTENCE](architecture/PERSISTENCE.md#overview) | P1数据模型、唯一约束、事务锁序及真实PostgreSQL验收设计；P1-03已验收 |
| [RECOVERY](architecture/RECOVERY.md#overview) | P1来源恢复、原操作／原轮排他核查及故障矩阵；P1-03已验收 |
| [ORDER-ECONOMICS](contracts/ORDER-ECONOMICS.md#overview) | P2-01共同合同：稳定身份、预占及发送边界、成交费用与一次经济效果；准确基线Human PASS已接续，CONFIRMED，正文保持 |
| [ACCOUNT-RECONCILIATION](contracts/ACCOUNT-RECONCILIATION.md#overview) | P2-01共同合同：唯一有界核对、可靠读存与业务核清、覆盖差异及灾后边界；Human PASS已接续，CONFIRMED，正文保持 |
| [TRADING r01](modules/TRADING.md#overview) | P2-02已确认：原意图／请求、唯一发送交接、三类委托、成交费用与持久交付，正文保持 |
| [PORTFOLIO r01](modules/PORTFOLIO.md#overview) | P2-02已确认：资金／组／预占、份额成本、精确分配及原应用差额、现金流中性风险，正文保持 |
| [API增补](architecture/API.md#p202-api) · [前端增补](architecture/FRONTEND.md#p202-frontend) · [持久化增补](architecture/PERSISTENCE.md#p202-model) · [恢复增补](architecture/RECOVERY.md#p202-recovery) | P2-02新增范围接续CONFIRMED；P1／P2-02原技术正文保持 |
| [ACCOUNT r01／credential-r02](modules/ACCOUNT.md#overview) | 身份、C/G、核清、N2-C和恢复沿已确认r01；本地凭据引用／故障差异亦已获Human文档PASS |
| [SECURITY r02](architecture/SECURITY.md#secrets) | 本地AES-256-GCM／同机密钥／自动解锁，随机nonce无永久台账，r02定向差异已获Human文档PASS；r01历史验收及未改安全合同保持，实际实现／账户待验 |
| [API增补](architecture/API.md#p203-api) · [前端增补](architecture/FRONTEND.md#p203-frontend) · [持久化增补](architecture/PERSISTENCE.md#p203-model) · [恢复增补](architecture/RECOVERY.md#p203-recovery) | p203-r02凭据字段／流程／故障差异已获Human文档PASS；其他接入／分页／待交／核清沿已确认p203-r01 |
| [SYSTEM后续交接](architecture/SYSTEM.md#handoff) · [架构验收](architecture/SYSTEM.md#acceptance) | 未完成合同的责任与阶段；未来结构、真实数据库及整链检查要求，尚未运行 |
| [P0一页概览](HANDBOOK-PLAN.md#quick) | 原P0交付与计划范围；当前验收、授权与停点见STATE |
| [阶段与目录](HANDBOOK-PLAN.md#phase) · [目标文件责任](HANDBOOK-PLAN.md#directory) | P1～P5按依赖编制；未开始文件和空目录不预建 |
| [质量要求](HANDBOOK-PLAN.md#quality) · [自检与执行](HANDBOOK-PLAN.md#gate) | 完整性、可实施性、可验证性、可读性、可维护性及风险分级 |
| [覆盖附录](HANDBOOK-PLAN.md#coverage) · [RD/IRR与补充验收](HANDBOOK-PLAN.md#testing) | 七模块来源、唯一主定义与未来测试去向 |
| [技术继承](HANDBOOK-PLAN.md#inheritance) · [开发经验](HANDBOOK-PLAN.md#lessons) | V1定向证据、V2 `com.qsp.infra`及E01～E10防返工要求 |
| [main正式交付](HANDBOOK-PLAN.md#main) · [未来有限并行](HANDBOOK-PLAN.md#parallel) | P5后另行授权的自足手册接入与开发组织原则 |

现行产品输入以[planning入口](../workspace/planning/README.md#v2编制的有效输入边界)确定的层级、七模块最新主定义及[PLAN-014～016](../DECISIONS.md#plan-014)准确替代范围为准；[IMPLEMENTATION-READINESS](../workspace/planning/IMPLEMENTATION-READINESS.md)提供15个RD与8组IRR工程待验，不能当作已通过测试。V1仅按具体技术和经验问题定向溯源，不恢复排除功能，不复制旧业务体系。

后续正式规格在相应批次获准后逐步编制，标明文档ID、修订、范围、来源、状态和验收引用；落盘不自动变为CONFIRMED。P1起按需使用Work，其结果先经普通ChatGPT会话独立审核。P5后，审核通过的自足正式手册经独立授权才接入`main:docs/`；不直接合并整个`docs/replan`，不把本计划或planning当作main开发必读依赖。

当前任务、授权、未决与最终停点统一见[STATE](../STATE.md)。本批准确基线`faa50a5b9ffca109b3581a01f017479f218cebe5`，仅更新STATE、本README和WORKFLOW三文的正式验收记录与导航；十份P2核心规格及其他受保护文件保持不变，没有新技术设计或工程实测。用户明确允许安全自检、本地提交、正常推送及准确远端SHA三文全文回读。N1-V／N2-V／N2-C／N3-V／SEC-V／N4及P1工程待验全部保持开放；身份元数据复用与稳定性、证据不足时既有保护、证据新鲜度／核对预算／本地可用性的三项非阻断意见继续保留，详见STATE，不构成本次文档验收返工要求。本批停于`P2_EXIT_HUMAN_PASS_RECORDED_READY_FOR_STATE_VERIFICATION`，随后交ChatGPT对实际GitHub状态独立只读复核。P3规划与正式执行另行授权；不启动P3、业务开发、工程测试、真实账户／密钥／私有API／交易或main操作，V2手册尚未完成。

[文档入口](../README.md) · [工作状态](../STATE.md) · [讨论区](../workspace/README.md) · [重要决定](../DECISIONS.md)
