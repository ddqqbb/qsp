# 共性能力讨论稿

## 简介与边界

把个人操作 QSP 时跨模块共用的界面、安装启动、配置、保护、诊断与恢复放在这里。它不是业务模块，不接管行情、策略、交易、资金或研究事实。业务能力在其模块稿维护，本稿只记录共用操作方式及关联。

固定 V1 来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；下列行号均在该提交的 `docs/V1.0` 文件中。各点的 V1 归属为前端／跨模块支撑，非新模块。讨论状态默认未讨论；建树不等于采用原设计。

## 第4步共性分组复核

- COM-001–043：已读本组全部条目及后续证据，核对11个业务模块主记录、COM-193/242–244/248及相关安全／时钟支撑；来源、性质、主要归属及可讨论性已核。图上定位、列表详情、因果图分别是同一事实的查阅用途；命令发起、后台幂等、表单冲突和会话进度各有主位置。重复的页面技术要求只保留来源引用，不新增业务功能或内部字段号。
- 本组真实缺口：SSE snapshot/cursor无遗漏交接、无ref的UNKNOWN命令跨刷新恢复、界面与领域状态别名、Paper完整创建／启停页面、AI解释可选性、移动端操作及UTC/LOCAL偏好适用。不得把旧待读标签当缺口，也不在这里裁决去留。全部普通功能未讨论，COM-003只沿DIR-001既有排除。
- COM-044–064：已读全组及附加证据，核对账户／交易／风险／研究与发布、凭据、时钟、完整性、验收主点。来源／性质／主归属／可讨论性已核；域恢复、对账、扫描、修复、复扫与独立ReArm不相互替代。诊断与审计、秘密提供与凭据元数据／轮换、身份与自动来源、总览与源事项分别有主位置，未按字段／探针添号。
- 本组准确缺口：个人认证／存储／部署适用尚未选择，14K自动收紧与12A Actor上限、12B激活后Abort、10C与12M签名补偿、host NTP可选与DR前提、显示状态映射、正式不可改删与受控留存、非金融修复自动权限仍须明确。复查12M §57/122–126纠正COM-024/058的WARN误写为WARNING并保留STALE；14N SAFE/DEGRADED仅视图示例，未增领域状态。
- COM-065–100：已读全组与附加来源，核对各域run／UNKNOWN恢复及配置／留存／发布／时钟／研究／验收主记录。SLI查看与政策、告警检测与处理、事故创建／响应／结案／复盘、Job查询与持久交付、重试与有意重跑、worker与DB资源分别有单一主位置。技术分类、锁、SQLSTATE、字段不新增编号；各点保持可独立讨论的用途。
- 本组具体缺口：10D Live Incident与12D一般事故的MITIGATING适配、独立mitigation note命令、专门SLI/SLO表单、worker state/health/pressure视图、12H与12M非UTC生产调度、12J不同用例锁序及维护计划到Change映射。定向复查12J §63–66确有两种锁序示例且禁止反向交叉，保留事务边界问题。外部模糊副作用不能通用重试；研究失败重跑和备份还原后的接续仍回领域规则，不据文件自检宣称恢复实测。
- COM-101–117：已读全组与附加证据，关联研究冻结输入、凭据／Actor、留存／恢复、验收／供应链和前后端状态。配置查询、变更、激活、回退与漂移各有不同结果；发布产物、批准、运行变更、迁移、部署、核验、恢复分别有主位置，不把重复字段或技术步骤扩成产品功能。
- 本组保留的准确差异：Flag scope组合、ConfigBundle与ChangeSet的批准／消费、漂移分类投影、部署锁时机与状态别名、SBOM要求强度、构建实例／摘要／旧产物复用，以及个人本地的CI与多层确认适用。全部17点未讨论；备份及数据治理整组复核见下一组，具体原文差异仍保留。
- COM-118–146：已读备份／DR／生命周期／隐私／完整性组全部条目和关联来源，核对交易现实、来源版本、研究冻结数据与精选记忆、发布exact bytes、Actor、时钟、界面及验收。备份与冷归档用途不同，恢复／核验／切换／ReArm分步；规则／政策／扫描／finding／批准／执行各自单一主点，技术字段不添号。29点保持未讨论。
- 本组实际缺口：备份删除及自动hold权限、备份／还原／barrier／隐私状态投影、事故接受与critical discrepancy、研究不硬删与资产purge映射、journal与DB崩溃一致性、扫描政策激活、finding OPEN语义、数据页例外／DR登记／匿名化缺正式后端契约。已知来源的要求／未来／排除性质分别保留，未执行清理、还原或验证。
- COM-147–166：已读研究／AI／演化界面及FakeAI全组，关联400个业务点中的对应研究主记录、保留治理与系统验收支撑；清理11系过期待读和中间历史进度总述。运行、评价、证据、批准分开；界面观察与领域计算各有主位置，不重复造规则。20点未讨论。
- 本组真实差异：研究状态／hash／质量与可比性显示、可选实验DRAFT物化、会话与上层Run投影、记忆类别、反事实媒介、Mutation操作、Program自治与暂停修改、11A只读工具与11E执行工具、Gate消费和未知外部计费。Fake通过不证明真实模型或盈利，所有缺口留对应点。
- COM-167–193：已读上线验收／就绪／计划／启用／观察、安全网络、时钟与接口全组，核对TRD/ACC/POR/EVL主规则及14E/J/K/N/O/Q、15D/S与验收来源。历史验收、当前就绪、个人批准、即时预检、实际启用和运行观察不同结果分别定位；通用API不取代领域恢复，不按检查项或接口字段添号。27点未讨论。
- 本组具体缺口：验收false→true失效、授权ACTIVE/CONSUMED、Guard自身变更失效、stage cap原子准入与启用顺序、DISABLED/EXIT_ONLY初态及abort可退出组合、跨文状态映射；通用安全发现缺命令、host时间适用、API各scope/状态适配及无ref跨reload发现。保留原文要求强度和个人采用待讨论，不声明投产或故障实测通过。
- COM-194–221：已读系统验收／追溯／RC／发布准备全部条目及后续证据，核对12K/L/N、13A–E、14M、15Q/R/S与发布投产、业务异常及保留主记录。要求、场景、前置、实际执行、证据、覆盖、门槛、包、发布判断各有主位置；28点未讨论，不按assertion／阶段／脚本添功能号。
- 本组真实缺口：页面单场景请求到隔离runner、请求失效审查转态、原始子gate与聚合例外表示、AcceptanceDebt转态／到期、冻结candidate与构建命令、exact产物无failpoint类、包最后required stage与gate hash自依赖、Human/SYSTEM发布权限、政策激活／并发、个人CI与独立Exit／签收适用。13E READY复用12E已明确，未保留为虚假缺口；其余差异不替用户裁决。
- COM-222–248：已读平台／质量／性能／供应链／表单／命令观察／偏好／浏览器／本地开发／对象定位全组，核对12K/L/N、14A–Q及15C/D/P/Q/R/S已有主记录；27点来源／性质／用途／讨论状态齐全。SLO、容量与性能实验不同用途；质量／供应链／性能门槛及其例外不互相授予权限；开发bootstrap不冒充个人实际部署安装器。
- 本组准确缺口：诊断snapshot/finding正式契约、例外撤销及完整转态、性能运行／基线并发、2h与4h长会话、WARNING与BLOCKED投影、复现等级／批准、产物copy中断恢复、storage allowlist与UNKNOWN跨reload、时区偏好性质、个人浏览器支持／部署入口、跨对象查找后端。无新增字段号或自动产品取舍。
- 11业务模块及COM-001–248逐组来源／必要关联／主要归属／重复／可讨论性检查均已记录；99份当前覆盖总表及最终核验见INVENTORY，首卡进度与停点见STATE；没有产品取舍结论。全量来源记录见[INVENTORY](INVENTORY.md)。

## 界面操作与导航

### COM-001 按操作任务导航

用途：从观察行情、交易、策略或研究任务进入相应界面。

- V1 来源：[14A](../../../V1.0/QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md) §11–14，L437–516。
- 原文归属：Operator Console；前端按任务组织，原文列九项一级导航，不是九个业务模块。
- 关联：各模块只提供事实与命令；14B–N页面能力已对应本稿各组，页面不重新拥有领域规则。
- 证据：已核实本点任务导航用途；具体导航取舍未决定。性质：V1 明确要求。
- 讨论：未讨论，无用户结论。

- 14A导航补核：[14A](../../../V1.0/QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md) §15–45/73–89/195–203/239–257/272–285/337–342，L518–1069、L1414–1639、L2856–2939、L3380–3590、L3739–3905、L4541–4804。typed code-defined route catalog支撑九类任务、稳定ID深链、breadcrumb和返回原筛选；refresh/new tab仍查权威实体，不依赖内存先加载。登录返回仅安全内部地址，bookmark改名保留至少一release安全GET别名，不产生业务动作。可选最近查看仅本地短期type/opaque ID/safe label，logout/session失效清除；不保存敏感payload，不变成行为追踪，favorites原文不要求。组织角色菜单按DIR-001排除，个人身份/可信来源与后台实际操作边界继续引用COM-053/054；准确ID查找单列COM-248。

### COM-002 从界面发起明确操作

用途：在界面查看事实并明确发出配置或研究命令。

- V1 来源：[02](../../../V1.0/QSP-02-前端架构-v1.0.md) §1，L15–46。
- 原文归属：前端负责 Observe、Configure、Operate、Research、Explain，不重新实现交易规则。
- 关联：策略编辑、回测与实验启动等命令语义由各业务模块维护；个人必要确认沿COM-053/054及已读各正式命令；通用交互沿COM-002/242/243。
- 证据：已核实前端职责；不是逐页操作清单。性质：V1 明确要求。
- 讨论：未讨论，无用户结论。
- 关联补核：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §264–278/336–354/429–441（L3448–3591、L4232–4398、L5103–5235）：共用命令表单包含目标、环境／账户、原因、当前修订，一次人类意图一个幂等键；网络重试同键同载荷，未知结果先查状态，刷新丢键不能猜结果重发。202 是已请求不是已完成；409 刷新能力，不做乐观金融终态或 Undo；多标签页靠后端并发保护。禁止任意订单创建／改状态／覆盖 clientOrderId，长流程显示 operation ref。

- 旧实施补核：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §286–295（L4579–4744）再次限定有类型命令、来源／原因、修订和幂等；GET 不隐式启动扫描或修改状态，不用通用状态 PATCH 绕过流程。

- 14L 共用命令补核：数据页 GET 不启动扫描／备份／修复／对账／还原／清理／hold release／cutover；按钮依后端 capability、阻因、当前 revision/hash，未知结果查询原 run/plan，不新起第二次还原／清理／修复。禁用通用 SQL、FORCE_REPAIR／DELETE／RESTORE 权限；旧多人分权继续排除，个人确认与 SYSTEM/AI 上限保留。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §10–11/185–205/210，L686–733、L2972–3260、L3315–3326。
- 14H关联：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §171–185/283，L2421–2591、L3789–3799。研究start/run/materialize/取消用幂等typed命令；同key异payload冲突，超时查权威结果不盲重建；期望修订冲突显示409，不从页面GET产生model/tool副作用。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §186–213/302–305/317–338，L2670–2952、L3889–3932、L4040–4233。安全动作绑定exact context/current expectedRevision及同意图幂等key；timeout先查权威控制，409刷新capability，权限／状态／环境／policy共同决定allowed，后端提交再次校验。typed reason或magic phrase只能防误触；不使用任意safety/Risk PATCH、不允许client随意选actor。放宽前刷新capability并对比revision，不乐观显示成功。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §179–200/213–214，L2686–2956、L3136–3155。生产动作全部typed、幂等、expected revision/hash与必要If-Match，timeout先查authority不盲发新意图；后台capability不是根据前端enum猜权限，提交重新校验。高风险review显exact对象、当前/目标状态、hash和阻断证据，不能只有Are you sure；GET无部署／迁移／配置／flag／Arm／Enable副作用。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §159–172/196–206，L2498–2692、L3028–3179。GET审计／凭据只读且不触发外部validation；变更typed、有来源／reason、expectedRevision/If-Match及同意图幂等key，timeout先查command结果，不制造第二次轮换。权限与前置失败禁操作但可保持允许的读取；按钮隐藏不是后端边界，未正式支持的会话／access-review命令不能由页面发明。
- 12I接口关联：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §39–69/106–129/159–167/247–267/293–308/349–369/375–380，L844–1299、L1819–2171、L2538–2648、L3597–3866、L4196–4392、L4915–5206、L5250–5313。统一typed客户端按稳定errorCode处理，human message仅解释；business rejection不全转500，校验400／并发409／If-Match 412／语义422按契约，重试提示不授予外部副作用重试。未知command enum要求刷新或升级；生产request未知字段／类型错误拒绝，response新增可选字段可忽略。敏感命令一个用户意图一key，重复／reload查原run；仅endpoint允许且同key可自动HTTP重试，明确前次终态拒绝后个人新尝试才新key。AbortController／proxy超时不等业务取消；业务取消用专门命令。202仅接纳，长流程返回既有domain run，只有必要时建ApiOperation，不复制Backtest/Reconciliation/DeploymentRun权威。mutable对象修订冲突显式拒绝，GET不变更，不提供任意state setter/force=true或泛admin命令。后台重复命令持久保护主记录COM-193。
- 14M验收界面关联：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §172–187，L2752–2975。scenario/registry/gate读查询不启动运行／重跑／失效／证据包构建／批准；命令用后台capability和exact candidate hash／scenario version／policy hash／revision及同意图幂等key，timeout先查原run/stage/pack。不能提供PATCH result=PASS或手工mark covered；实际业务规则见COM-194–206。
- 14N平台界面补核：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §137–154/185–195，L2248–2483、L2908–3067。平台GET不触发采样同步/restart/build/SBOM更新/修复/JVM命令；仅在正式支持时有安全diagnostic snapshot请求和供应链waiver请求。后者expectedRevision+findingHash+12Ikey，UNKNOWN先查同请求，不重发新key；权限由后端判，UI无任意shell/jcmd/heap dump/JVM flags/loglevel/restart。
- 14O共用交互补核：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §38–93/194–213/249–256/271–284/303–307，L868–1620、L2801–3021、L3462–3571、L3732–3887、L4069–4109。Query/transport/business/command状态分层。命令从validation/confirmation/submitting到ACCEPTED/PENDING仅代表受理；SUCCEEDED/FAILED来自权威终态，可能已送出的timeout/abort为UNKNOWN_OUTCOME，不当失败重建key。一次意图一key，连点/Enter共用guard，GET可有界重试，mutation默认不自动重试、仅正式endpoint允许时同key重试；429/Retry-After不授新意图。409/412先刷新revision/capability；用户确认必须显具体env/target/current/requested/reason/影响，typed phrase只高风险防误触，非权限。后端当前权限/业务约束最终校验，金融/Live/配置/凭据/修复等不乐观成功；配置还需convergence、修复还需验证。route leave/AbortController仅停止观察不取消服务端，业务cancel独立。未知结果依command/resource/key恢复，订单UNKNOWN沿交易专用流程；登录失效不自动重发已受理操作。

## 已明确排除的旧多人方案

### COM-003 多人角色与权限导航

用途（旧方案）：按角色对应的权限显示导航和可操作入口。

- V1 来源：[14A](../../../V1.0/QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md) §6–7，L354–391。
- 原文归属：前端与 12A 身份权限规则；不是交易所账户管理。
- 证据：已核实旧方案存在；新规划状态：按 [DIR-001](../DECISIONS.md) 已明确不纳入多人角色、权限分工与组织协作。
- 关联：账户事实、密钥保护和个人必要确认不随之删除；12A/B、14K已核，对应COM-053–057等；认证形式仍需个人产品讨论。
- 讨论：本轮未新讨论；沿用 DIR-001，不要求重复确认，不把该确认扩展至其他点。
- 关联补核：[10D](../../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §148–153（L2298–2357）列 VIEWER/LIVE_OPERATOR/LIVE_ADMIN，这是已排除的旧多人分权，不重新纳入。§146–147/154–158 的个人操作原因、可信来源与记录不随之取消；12A/B已核，原OIDC／DEV_STATIC适用与个人认证形式仍待讨论，见COM-053。

- 旧实施对应：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §14–17/26–34/44–46（L601–660、L811–959、L1116–1159）中的多角色目录／授权分工、角色授予撤销和目录版本依赖按 DIR-001 排除，不搬入本地产品树。可信个人操作来源与历史记录保留见 COM-047/053/054，不把整份 security 一并删除。

- 总览旧权限：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §8–13/191–192/270–279（L379–458、L2619–2629、L3524–3638）定义按 permission 分区而非按角色另建首页；多人角色／目录／分工按 DIR-001 排除，个人可信入口、服务端不泄露敏感数据与登录失效清理仍分别由 COM-053/057 承接。
- 12A关联：[12A](../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) §8–9/49–77/155–158/185–189/194–197/334–335，L382–419、L997–1409、L2562–2612、L2947–3012、L3068–3130、L4504–4654。全文已核：单workspace的八角色目录、code-defined role-permission映射／版本、授予撤销、principal管理页、one-time SYSTEM_ADMIN bootstrap、strict双人分权及未来多租户/ACL均是旧多人治理，按DIR-001不建立新功能。12A原本也允许单操作者请求并批准，禁止虚称双人控制。此排除不去掉COM-053个人可信入口／会话、COM-054自动来源上限、COM-047历史真实归因；不把角色bootstrap改写成已批准个人安装方案。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §18–59/149–151，L677–1251、L2345–2394。principal目录／角色分配／scope与expiry／周期或事件AccessReview及KEEP/REVOKE/REDUCE_SCOPE等均属旧多人权限治理，按DIR-001不新增个人功能。旧显示Principal ACTIVE/DISABLED/REVOKED/UNKNOWN与12A ACTIVE/SUSPENDED/DISABLED不完全相同，不能把界面enum改作正式身份模型；个人会话与真实来源沿COM-053/054。

## 行情工作台中的跨模块操作

以下主要依据 14C，固定源提交沿用本稿顶部；正文已全读，计算与事实规则只引用业务模块。没有把前端权限要求带回新规划；相关旧多人内容仍按 COM-003 排除。

### 行情观察上下文

#### COM-004 选择行情与运行上下文

用途：切换品种、周期以及实时、历史数据集、回测或 Shadow 视图。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §12–23/75–80/439–444，L506–663、L1262–1314、L5094–5157。
- 原文归属与关联：前端／跨模块观察；market 提供目录与事实；backtest／shadow 提供运行来源；关联 MKT-001/008。
- 原文性质与限制：V1 明确；查询范围来自后端目录，历史／运行视图绑定其数据修订与策略来源，改变视图不改策略配置。
- 证据：已核实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。
- 14O共用交互补核：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §130–141/279–284，L2043–2160、L3827–3887。query key绑定resource/typed filters/cursor/env/actor-session；切环境hard invalidate相关cache/draft/selection/subscription，不将acceptance显示为production。未知env禁关键动作、production环境醒目；logout/actor切换清敏感store/cache/连接，BroadcastChannel仅可选会话/环境提示，不承担金融锁或事实同步。

- 14A导航补核：[14A](../../../V1.0/QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md) §46–72/343–348/365–377，L1070–1413、L4805–4866、L5027–5201。全局生产上下文来自可信后端元数据，持续显示环境/账户/Live/Guard/限制/新鲜度；环境与executionMode不同，Shadow/Paper/Backtest不冒充LIVE。生产身份不可只靠hostname/颜色或关闭提示，元数据不明禁敏感mutation，SSE失败保留REST但显断开。这里只选择/呈现上下文，不在浏览器切生产事实。

#### COM-005 区分未收盘与正式 K 线

用途：让用户看出当前 Candle 仍在变化，避免当成正式策略输入。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §27–44，L694–910。
- 原文归属与关联：前端／跨模块观察；market 的 MKT-005/006 是事实来源；前端只呈现。
- 原文性质与限制：V1 明确；保留原始数值精度、市场时间与接收时间，展示更新不倒退收盘状态。
- 证据：已核实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。
- 14P呈现规则补核：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §134–155，L1998–2260。chart显source/time range/interval/asOf/sampling/gap policy；OHLC/volume/openTime/closed state清楚，open/provisional与closed正式历史有区别；Signal/Edge/Intent/Order/Fill/Position用不同marker，BUY_TRIGGER不是order，SELL_CANDIDATE不是fill，指标warmup或失败是NOT_READY/gap不是零。

#### COM-006 查看行情概览与健康原因

用途：从总览下钻品种周期，查看连接、行情就绪、新鲜度与异常原因。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §45–50/61–67/249–255，L914–973、L1078–1146、L3111–3187。
- 原文归属与关联：前端／跨模块观察；market MKT-013/017/018；交易是否可执行另由 trading 判断。
- 原文性质与限制：V1 明确；前端不用浏览器时钟自行判断就绪，状态映射差异引用 MKT-017。
- 证据：已核实，状态映射见 MKT-017。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

#### COM-007 查看缺口与恢复来源

用途：在图表和恢复列表中定位缺失范围、补回来源及恢复结果。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §51–60/68–71/331/455–457，L975–1076、L1150–1201、L3954–3975、L5275–5298。
- 原文归属与关联：前端／跨模块观察；market MKT-012/014/016/018；刷新与手动恢复是不同能力。
- 原文性质与限制：V1 明确；不补造 Candle，补回历史的边沿标为回放，页面默认只读。恢复留存衔接引用 MKT-018。
- 证据：已核实，记录范围衔接见 MKT-018。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。
- 14P呈现规则补核：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §134–144/330–341，L1998–2142、L4266–4402。默认smooth=false，市场缺口显示gap不可connectNulls静默插值；明确标注的presentation-only derived metric才可不同策略。旧图失败保留STALE+asOf/error，不能画假0线。视觉平滑/采样不改market原事实或策略输入。

### 图表查询与解释

#### COM-008 查看时间窗口与跟随最新行情

用途：缩放、平移或选择时间范围查看有界历史，并返回最新行情。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §81–95/204–214/224–228/405–408，L1316–1455、L2650–2734、L2835–2889、L4693–4726。
- 原文归属与关联：前端／跨模块观察；market MKT-008；操作只查询，不启用实盘。
- 原文性质与限制：V1 明确缩放／平移／返回最新；跳到指定时间为原文可选，对数轴 V1 可不实现，预设范围是界面便利。
- 证据：已核实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。
- 14P呈现规则补核：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §134–141/156–188/262–266，L1998–2104、L2261–2650、L3494–3544。图表缩放只view，normalize/aggregate/downsample/smooth/interpolate变换显式；采样注明method/original/rendered count，不用渲染序列作decision数据。tooltip有timestamp/series/value/unit/source状态并有表格或摘要替代；PnL零线、equity与cost-basis、utilization定义、DD参考peak来自backend，非浏览器重算。LIVE/PAPER/BACKTEST/SHADOW+环境明示，研究图不winner色暗示推广；真实事实可drilldown表格/detail，无readiness/security/integrity百分仪表。ECharts resize/dispose只资源治理。

#### COM-009 图上查看指标结果

用途：显示对应策略版本的指标曲线、参数与就绪状态。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §96–123，L1457–1743。
- 原文归属与关联：前端／跨模块观察；strategy STR-023–040 拥有计算结果；market 提供行情；不在此重复指标定义。
- 原文性质与限制：V1 明确；列 EMA/SMA/RSI/MACD/成交量均线与比例/主动买入比例/ATR/近期高低/价格变化，实际系列按后端可用性。缺失不补零。
- 证据：展示要求与 04B 的指标类型／结果归属已核对。
- 讨论记录：本点尚未整体讨论／确认。关联记录时间：2026-10-23 21:06:52Z（系统UTC记录时间）；[具体指标组确认](modules/strategy.md#具体指标组-r01-确认与使用选择小结)已保留STR-029–039的11种计算能力及已呈现口径，本点仅引用上游结果，不重复定义算法；不据此批准完整图表、指标开关／交互或展示实现。

#### COM-010 图上查看信号与边沿

用途：区分信号颜色、分数、就绪以及新触发或回放产生的边沿。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §124–135，L1745–1878。
- 原文归属与关联：前端／跨模块观察；strategy STR-049–055 权威输出；MKT-016 的恢复边界影响标识。
- 原文性质与限制：V1 明确；分数不是概率，前端不得自己从颜色变化推导正式边沿。
- 证据：已与 04C/E 核对权威计算／决策事实归属。
- 讨论记录：本点尚未整体讨论／确认。关联记录时间：2026-10-23 21:26:27Z（系统UTC记录时间）；[信号评分组确认](modules/strategy.md#信号评分组-r01-确认与使用选择小结)已明确评分范围、权重、红绿／中性边界及查看各项贡献。本点仅引用上游权威结果，不据此批准完整图表、边沿规则或展示／留存实现。

- 本轮关联（2026-10-23 21:47:06Z，系统UTC记录时间）：仅承接[信号状态组确认](modules/strategy.md#信号状态组-r01-确认与使用选择小结)的未就绪／失败与历史颜色、新触发／恢复区分；上游规则已有采用，不扩为本图表完整方案或前端自行推导边沿。

#### COM-011 图上解释策略决策

用途：定位决策对应的 K 线、版本和原因。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §136–140，L1880–1944。
- 原文归属与关联：前端／跨模块观察；strategy STR-059–066 决策事实与 trading 执行事实分别读取。
- 原文性质与限制：V1 明确；决策标记不冒充已经执行的交易。
- 证据：已与 04C/E 核对权威计算／决策事实归属。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

#### COM-012 图上查看订单

用途：显示订单发生时间和状态并能进入订单详情。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §141–145，L1947–2024；§166–167，L2245–2263。
- 原文归属与关联：前端／跨模块观察；trading 的 Order；不在行情图提供下单／撤单动作。
- 原文性质与限制：V1 明确；UNKNOWN 与已成交区别呈现，不从策略决策猜订单。
- 证据：已与TRD-014–024订单／成交／费用／恢复事实及COM-039/040详情核对；图上入口不另算或改变事实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

#### COM-013 图上查看实际成交

用途：查看每次 Fill 的数量、价格、时间和实际手续费。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §146–150，L2026–2073。
- 原文归属与关联：前端／跨模块观察；trading 的 Fill 权威事实；不能仅凭订单状态推导。
- 原文性质与限制：V1 明确；部分成交独立记录，视觉聚合不伪造成交均价。
- 证据：已与TRD-014–024订单／成交／费用／恢复事实及COM-039/040详情核对；图上入口不另算或改变事实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

#### COM-014 图上查看仓位过程

用途：观察仓位持有区间、状态、来源版本和后端提供的盈亏。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §151–159，L2075–2178。
- 原文归属与关联：前端／跨模块观察；[portfolio](modules/portfolio.md) POR-011–020/023–026 仓位／盈亏、trading 成交、strategy 来源版本。
- 原文性质与限制：V1 明确；保留历史来源版本，退出成交以 Fill 为依据，前端不计算正式盈亏。
- 证据：已核实展示要求，05A/B/F 资金、仓位和盈亏关联已核实，05D Fill 基础已核实，Live成交／费用及本组必要关联已核，具体契约差异仍留原业务点。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

#### COM-015 事件定位与详情跳转

用途：从事件列表或标记定位图中时点，并查看摘要和原始业务详情。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §160–167/215–218/386–390，L2180–2263、L2736–2778、L4529–4568。
- 原文归属与关联：前端／跨模块观察；各模块保有实体详情，跨模块时间轴只是展示。
- 原文性质与限制：V1 明确；高密度标记可聚合但可展开，十字线帮助同时查看不同事实，详情可用侧栏。
- 证据：已核实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。
- 关联补核：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §207–210（L2935–2991）：订单聚焦提交／事件时点、Fill 聚焦成交、Position 聚焦开闭范围，周期优先原策略版本；缺失而用当前默认周期时显式标 view context default，不冒充原始周期。

#### COM-016 比较策略版本叠加

用途：在同一视图分辨主版本与一个对比版本的结果。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §190–194，L2505–2558。
- 原文归属与关联：前端／跨模块观察；strategy 版本与 backtest／shadow 运行来源必须匹配。
- 原文性质与限制：原文可选，建议至多两层；实际订单不得复制为对比版本的交易成果。
- 证据：已核实为可选。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

#### COM-017 控制图层显示

用途：按偏好开关指标或标记图层以减少视觉干扰。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §195–203/259–265，L2560–2647、L3216–3307。
- 原文归属与关联：前端／跨模块观察；仅界面偏好；不改变策略定义或任何业务事实。
- 原文性质与限制：V1 明确显示／隐藏，保存本地偏好为可选；缺口、UNKNOWN 订单等重要提示仍在图外可见。
- 证据：已核实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

### 界面状态与复现

#### COM-018 断线后的视图同步

用途：看到实时断开与陈旧状态，并在恢复连接后重载最新事实。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §229–240/317–325/398–404，L2895–3017、L3838–3905、L4631–4691。
- 原文归属与关联：前端／跨模块观察；共用实时通信与显示状态；market 的实际恢复是 MKT-014。
- 原文性质与限制：V1 明确；合并重复与乱序事件，静态历史视图不随实时行情移动；不是触发 market 恢复命令。
- 补充来源与操作：14F §282–296（L3382–3515）补充版本／信号／决策视图按修订刷新，断线不重算信号，离线只能带陈旧提示读取。
- 资金／仓位操作补充：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) 14D §296–312（L3767–3942）：资金／仓位通过 REST 权威快照和带修订事件失效重取；不能在浏览器累加余额／PnL 增量；只有完整权威快照及修订才可直接替换。离线标陈旧，重连先刷新事实再恢复可用操作。
- 证据：已核实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

- 总览同步：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §216–228/291–294（L2877–3021、L3755–3790）采用 REST 快照、SSE 使相关分区失效后重取，普通高频事件有界合并，安全事件可立即刷新；断开明确提示并有界轮询，重连按需 resync，按修订防旧响应覆盖。后台标签返回刷新关键区，离线旧数据标陈旧，不当当前健康。

- 14L 同步补核：各 finding／backup／restore／DR／archive／hold／purge／privacy／journal 事件默认 invalidate＋权威重取，去重／拒旧修订，RESYNC_REQUIRED 全量 REST 重载；离线时只可看标记过时的数据、不得发变更。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §206–210，L3261–3326。
- 14H关联：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §186–192，L2592–2668。研究事件复用正式契约，默认失效重取，revision防乱序，重复不增行，RESYNC权威reload；离线可stale读但禁启动／取消／materialize／curate等写。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §214–238，L2953–3264。全局与安全页复用同源revision，冲突显示UNKNOWN/INCONSISTENT并刷新，不能选择更宽松值。SSE仅invalidate+refetch并刷新相关capability，duplicate不触发命令，RESYNC重载；离线收紧和放宽默认都禁用，显示last-confirmed+STALE，不提供假离线急停，真正应急沿后台Runbook。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §201–207，L2957–3042。事件invalidate+权威refetch，只有稳定event sequence的timeline可append，duplicate不重复动作、乱序不倒退revision，RESYNC重载；离线只带stale读，生产变更禁用。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §183–189，L2823–2925。审计新事件只通知增量可用，不广播完整敏感payload；自身份／凭据／安全变化invalidate权威read model，离线禁变更，重新连接先refresh能力，UI不因凭据事件自行clear限制。
- 12I接口关联：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §168–196/277–279/330–336/418–419，L2649–2996、L3994–4037、L4654–4732、L5813–5832。SSE是带eventType/version的有界projection/ref流，eventId仅续传标识，非domainEventId或全域因果顺序；同连接发出顺序，不承诺exactly-once，短窗口dedup及subjectRevision防回退。Last-Event-ID过旧／慢client溢出RESYNC_REQUIRED，REST重载后订阅；buffer可短期PostgreSQL或内存+resync，非领域authority。未知type安全忽略诊断，未知version刷新／升级，scope变更属敏感契约。心跳不证明Market freshness，离线不推断业务没发生；§189 snapshot first→subscribe/resume没有完整写snapshot与cursor的无遗漏交接，14O已补bootstrap方向但逐资源契约仍缺，见本点后续关联。
- 14M验收界面关联：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §188–192，L2976–3040。验收SSE invalidate+REST refetch，重复／乱序不生成新attempt或回退覆盖，RESYNC权威重载，offline仅stale读、禁run/invalidate/build/validate。仍未补12I snapshot/cursor精确无遗漏交接协议，保留该共性缺口。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §170–178/270–272，L2836–2946、L4240–4271。关键UI系统场景使用真实unm+unx artifact，不能mock后端API；真实SSE验证revision顺序／reconnect/resync与慢client边界，UNKNOWN/STALE/INDETERMINATE不绿。测试义务不等补出snapshot/cursor无遗漏交接的实现契约。
- 14N平台界面补核：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §137–154，L2248–2483。平台SSE只invalidate后REST取权威；高频clock/runtime指标聚合节流，旧事件不得回滚generation/revision/health/finding。RESYNC_REQUIRED重取；离线页面显示stale并禁写，不由browser计算健康。
- 12L性能核心补核：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §94–99/132–136/267–287/414–421/432–434，L1738–1809、L2291–2354、L4072–4329、L6169–6258、L6373–6413。负载证据区分published/delivered/slow-client buffer丢弃/resync，满buffer必须disconnect/resync不能静默缺projection；browser长期SSE历史/订阅/DOM/heap有界。测多连接/reconnect storm不建立第二套SSE业务协议，也未补12I snapshot/cursor交接缺口。
- 14O共用交互补核：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §94–141/256–270，L1621–2160、L3558–3731。transport CONNECTED与数据SYNCED独立；resume/online/重连先REST resync并刷新权限/关键状态再标同步，navigator在线仅hint。§99提出两种bootstrap：先订阅记cursor再snapshot并协调更晚事件，或带revision的snapshot后从该cursor/revision订阅；需后端正式支持，补了无遗漏方向但未给12I逐资源snapshot/cursor的实际契约。eventId去重、subjectRevision拒旧、gap/未知修订关键数据invalidate；revision是opaque string，比较必须契约定义，不自行lexical排序。默认invalidate+REST，完整typed patch仅有正式revision语义时；高频可合并呈现不丢业务事实。路由退出解绑/取消GET及poll/timer、requestGeneration拒旧回包；hidden/sleep不保证定时器，唤醒超阈值STALE重载。offline禁mutation且无浏览器离线队列/replay；共享有界SSE连接与capped backoff不掩盖stale。
- 14Q前端运行补核：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §150–167/299–308/314–321，L2198–2392、L3812–3928、L3987–4071。long-session要求subscription/timer/chart/buffer有界，复用manager不是每widget一个SSE；hidden减少render/noncriticalpoll不暂停server，resume及bfcache pageshow persisted先兼容/freshness/resync。read query短期inflight合并不等mutation幂等；beforeunload/cleanup request不保证送到，server正确性独立。事件风暴coalesce呈现、重连/GETretry有界，不改变金融事实。

#### COM-019 局部加载、无数据与失败提示

用途：区分没有数据、数据缺口和某个叠加层读取失败。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §295–304/394–399，L3624–3716、L4588–4647。
- 原文归属与关联：前端／跨模块观察；跨模块查询独立反馈；14O 共性规则已补核于本点。
- 原文性质与限制：V1 明确；行情仍可看时单独提示叠加层不可用，旧数据显示陈旧而非正常。
- 证据：已核实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

- 总览失败隔离：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §20–34/184–186/205–206/244–247/280–294（L538–701、L2529–2559、L2773–2788、L3216–3265、L3643–3790）各分区保留自己的来源时点／可用性／新鲜度；整体 PARTIAL 可与正常分区并存，单卡异常不清空其他卡。失败／超时不是零，陈旧不等于已恢复；可只重试读取，原因／关联 ID 可追查。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §339–343，L4234–4292。风险panel失效时可保留成功的Live状态，但总体不得据部分成功显示健康；分panel loading/error，reload仅GET。
- 14O共用交互补核：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §1–37/163–178/179–193，L37–867、L2411–2613、L2614–2800。INITIAL/LOADING只首次无可用值；EMPTY须成功且确为空；刷新失败保留旧值标STALE+error，不清空成EMPTY或全屏skeleton。UNAUTHORIZED/NOT_FOUND/INDETERMINATE各有语义，长loading不自动FAILED；backend freshness/revision/asOf为权威，浏览器仅相对显示。API ONLINE/DEGRADED/OFFLINE与业务健康独立。toast适合短暂结果，关键结果留持久页面，202提示已受理非成功；banner持续offline/stale/限制。render error有safe fallback/reload且panel隔离，尽量保留环境/Live限制；不自动发命令恢复。
- 14P呈现规则补核：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §230–237/330–341/349–353，L3082–3180、L4266–4402、L4488–4553。empty细分NO_DATA/NO_MATCHING_FILTERS/NOT_CONFIGURED/NOT_APPLICABLE；Unknown/Not Collected/N/A按DTO不统一为横线或0。无事故不证明全面健康；stale旧数据仍可读，unsupported backend enum是兼容问题不是新的业务UNKNOWN。

- 15Q缺失能力关联：[15Q](../../../V1.0/QSP-15Q-M14-Operator-Console-Core-Execution-Spec-v1.0.md) §227–233/242–245/297，L3437–3548、L3649–3713、L4432–4454。旧M14先于M15时验收页可路由，但正式backend capability缺失应明确NOT_AVAILABLE；不是空列表、PASS或服务故障。已有Quality/Performance/SupplyChain/Readiness证据不能冒称SystemAcceptanceGate、ReleaseCoverageGate、RC Validation或EvidencePack。后端能力提供后沿同一页面契约接入，不用前端模拟命令；这是如实呈现能力状态，不据旧分期批准产品延期。

#### COM-020 复制并恢复观察视图链接

用途：复制当前范围与上下文，并通过刷新或浏览器返回恢复观察位置。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §222–223/305–310/471，L2813–2833、L3718–3776、L5418–5427。
- 原文归属与关联：前端／跨模块观察；共性导航关联 COM-001；精确实体仍按 COM-015 跳转。
- 原文性质与限制：V1 明确；URL 不放秘密，只恢复观察范围，不恢复为交易命令。
- 补充来源与操作：14F §270–272/336–340（L3266–3296、L3914–3946）补充可复制的版本比较链接和信号／决策筛选状态。
- 资金／仓位操作补充：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) 14D §211–226/367–377（L2995–3127、L4534–4630）：按适用资源保存筛选与关系链接，服务器搜索／排序、游标分页，刷新保持选择和历史事件检查位置。保存命名筛选器是原文可选。
- 证据：已核实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。
- 关联补核：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §359–366（L4445–4529）：补核状态快速筛选；可保存列名／宽度偏好，不持久存敏感列值，窄视图仍须显示 UNKNOWN、数量和必要来源。

- 12J 补核：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §69–80/156–160（L1264–1412、L2402–2468）有序查询显式排序与稳定唯一 tie-breaker、匹配 filter／sort 索引，大历史游标不依赖物理行顺序或巨型 OFFSET/COUNT；有界列／batch 避免 N+1，频繁过滤字段不用 JSONB 藏起。性能优化不改变原业务排序／幂等／精度；同身份 Fill 内容冲突进入异常／对账而不覆盖，行情仍循 03D 来源规则。COPY 是未来／可选离线导入方式，不提升为当前独立功能。

- 14L 查询补核：当前摘要与历史详情分开，按状态／范围／规则／严重性／政策／时间在服务端筛选、cursor 分页，证据按需加载；查询及 worker 使用 12J/12H 的资源准入，不逐过滤器或索引拆点。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §215–227，L3428–3627。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §344–351，L4293–4382。风险／对账／timeline有界游标；不全拉历史／审计，不让UI占满交易DB池。长run沿SSE+有界polling fallback；operation/workload采用12J正式类，不凭示例另建业务功能。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §215–226，L3156–3331。历史游标、typed filters、证据懒加载、有界metadata防N+1；按12J operation catalog分资源等级，页面称LIVE_CRITICAL须映射正式类，Redis不作发布／配置／上线权威。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §222–233，L3353–3494。审计查询有界时间／cursor／可用索引及懒加载，大导出async；12J operation/resource catalog统一归类，Redis不可作审计／凭据／身份权威，UI不能自行把示例OPERATIONAL_LOW当新正式资源类。
- 12I接口关联：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §130–150/309–314/413–419，L2172–2433、L4393–4459、L5755–5832。增长历史用opaque cursor绑定filter hash／排序键／稳定tie-breaker，变filter旧cursor无效；小有界catalog可简单list或offset。typed筛选／排序allowlist／时间范围／页长有界，默认不昂贵COUNT(*)，不是任意SQL/Lucene查询。金融与Live状态no-store，静态catalog可ETag；read默认read-committed/projection一致性，多个endpoint不承诺全局snapshot，必要组合查询带各自asOf/revision，前端不自行Join推导Ready或RiskAllowed。
- 14M验收界面关联：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §225–231，L3478–3591。需求图有界展开／服务端筛选／cursor，证据懒载，coverage可预计算但Redis非Gate/Coverage/Evidence/Pack权威；验收与构包任务不能饿死Live。RESEARCH/ACCEPTANCE或MAINTENANCE/ACCEPTANCE仅页面示例，实际沿12H/J registered资源类。
- 14O共用交互补核：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §214–233/297–302/308–312，L3022–3247、L4004–4068、L4110–4162。URL只安全view filters/sort/cursor/time/tab/resource refs，typed bounded query未知值安全默认；禁secret/token/credential/raw command/key/敏感批准hash及未保存草稿。back/forward不发POST，returnTo仅内部allowlist；filter变化清cursor/selection，跨页批量默认不保留，正式批命令必须exact IDs/revisions。列表实时更新避免用户点击时行移位，用new updates提示/refetch；搜索debounce/abort仅GET。下载走安全server文件名/受控地址，未来upload规范不新增本轮业务上传功能。
- 14P呈现规则补核：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §84–100/217–229/317–320，L1420–1611、L2921–3081、L4099–4154。游标仅Next/Previous不伪造total/pagecount；整行点击不同时承担selection/navigation/mutation，row动作明确且可键盘。关键列窄屏不静默隐藏，comparison有两侧label/unit/revision/hash与old/new/delta，不只有红绿或无base百分变化。

#### COM-021 导出视图元数据

用途：保存观察范围、版本和数据修订信息用于复现问题。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §219–221/460–461，L2780–2811、L5316–5335。
- 原文归属与关联：前端／跨模块观察；共性诊断；引用 market／strategy／backtest 的已有元数据。
- 原文性质与限制：原文允许／可选；不等于大批原始行情导出，不自动提交故障报告；专门截图系统非必需。
- 证据：已核实为可选。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。
- 14P呈现规则补核：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §185–188，L2603–2650。chart图片只是presentation；完整数据导出必须正式backend export，不能把downsampled ECharts内存CSV称全部事实。该规则不自行增加所有页面导出端点，已有视图metadata可选性质不变。

- 14D排除范围：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §417，L4996–5005。原文不提供全账户订单／成交CSV，除非后续数据导出治理；与本点可选视图元数据不同，不据清理历史进度段落丢掉该排除。

#### COM-022 时间显示与精确值查看

用途：用个人时区阅读图表，同时能查看准确 UTC 和原始数值。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §28–29/206–209，L723–751、L2666–2690。
- 原文归属与关联：前端／跨模块观察；跨模块展示能力；市场时间事实归 market，14A/P显示来源已核，UTC／LOCAL偏好性质差异见COM-244。
- 原文性质与限制：V1 明确；显示转换不改变市场时间、计算精度或时点归属。
- 补充来源与操作：14F §242–250（L3037–3087）补充精确 Decimal／UTC 及版本、配置、运行和决策指纹复制。
- 资金／仓位操作补充：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) 14D §378–392/418–419（L4632–4774、L5008–5023）：区分创建、成交、观察、开平仓和估值时点；时区仅显示，后端给出新鲜度。费用分解保留原币种与折算来源，不能重舍入历史事实；可复制 ID／原因／哈希，不复制秘密。
- 证据：已核实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

- 总览数值与时点：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §22–24/88–95/188–189/289–290（L566–595、L1440–1527、L2591–2606、L3725–3751）聚合 generatedAt、来源 asOf 与相对年龄分开，精确 UTC 可查；DecimalString 和计价币种保留，不把缓存读取时刻写成来源刷新。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §323–335，L4101–4209。金融值／百分比来自后台精确字符串，区分policy激活、快照asOf、run起止、交易所观察和cause/control时间，UTC权威、本地显示可选；浏览器clock不决定freshness或放宽资格。
- 12M时间关联：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §15–23/91–95/115–120，L473–593、L1500–1568、L1809–1873。API/持久时间为UTC Instant语义，UI本地时间仅展示；用户输入维护／安排需显式UTC或时区，生产默认UTC。范围一般建议[start,end)，06A既有evaluationStart/End inclusive明确保留，不用全局默认偷偷改历史数据边界。
- 12I接口关联：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §24–38/375–394，L639–843、L5250–5482。金融数值输入输出JSON decimal string／plain form，字段scale与单位明示，rate 0.01=1%，非固定quote需currency；溢出／NaN/Infinity／未经契约允许的科学计数与coercion拒绝，不截断。UTC ISO Instant、UTC riskDay、ISO duration分开，opaque IDs不能JS number或解析结构推业务。DTO与内部entity分离，schema／helper字段不是独立产品功能。
- 14O共用交互补核：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §179–193，L2614–2800。DTO Decimal字符串精确展示不JS float重算PnL；UTC来源与本地呈现分离。Signal GREEN/RED不得混为操作SUCCESS/FAILURE，UNKNOWN/INDETERMINATE文字明确，不用模糊绿色推定安全。
- 14P呈现规则补核：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §97–133/238–247/334–343，L1568–1997、L3181–3299、L4307–4420。decimal-string按asset/unit和显示precision，显示price精度不等tick-size资格，fee金额与fee asset/quote折算区别，Realized/Unrealized与净收益分开。rate contract明确0.01还是1，不由组件猜；rounding只展示，可展开/Copy Exact canonical plain，不通过JS float重算，极小值科学计数只显式policy。非关键count可compact，关键值精确；NaN/Infinity/decimal-time parse失败显Unknown/Invalid/INDET不变0，-0.00按语义处理。hash/ID缩略可看/复制完整，前缀碰撞扩展示；UTC Instant仍canonical，local/relative辅助绝对UTC、candle open/close/interval清楚，duration不当timestamp。i18n-ready不等V1全多语言，locale分隔符不改单位和数值。

#### COM-023 使用可访问的界面与图表替代操作

用途：通过键盘、可读文字和图表替代视图理解状态并完成界面操作。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §381–393，L4473–4584。
- 原文归属与关联：前端／跨模块观察；共性可访问性；14P/Q已核，具体设备取舍未讨论，不改变各模块规则。
- 原文性质与限制：V1 明确；状态不只靠颜色，窄屏保持重要状态可见，不扩为移动原生交易应用。
- 补充来源与操作：14F §427–433（L4710–4775）补充信号文字、可键盘时间线、差异增删改标签、表格替代和表单／确认框焦点；移动端原文主要只读。
- 资金／仓位操作补充：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) 14D §420–422（L5024–5055）：仓位状态、部分成交和资金值有文字标签，时间线可键盘访问，关系图提供有序文字节点，表格保留语义。
- 证据：已核实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。
- 关联补核：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §423–428（L5056–5099）：确认对话框焦点／键盘保护、无取消／恢复快捷键、窄屏仍保留状态／品种／数量／UNKNOWN／PnL／版本。移动端只读可用，生产取消／恢复可要求桌面；屏幕大小不是权限依据。

- 总览可访问性：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §378–383（L4791–4851）卡片有标题、状态文字、可键盘进入事项与详情，趋势图有数值摘要；窄屏保留环境／注意事项／Live 限制与重要事故，不把关键信息只放在图中。

- 14L 可访问性补核：严重性、repairability、验证、RPO/RTO、hold 与阻因有文字，时间线可键盘操作、矩阵有表格替代。V1 mobile 只读摘要，不执行 repair／restore／cutover／purge 或破坏性隐私动作；本轮尚未批准端侧取舍。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §235–236，L3726–3766。
- 14H关联：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §210/264–265，L2915–2926、L3529–3559。DAG文字顺序、谱系表格替代、状态文字和预算数值；mobile只读，复杂研究写可限desktop，非新业务能力。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §370–379，L4573–4682。状态非仅颜色、limits精确文本、表格／安全动作键盘可达及确认焦点约束；明确Apply Execution Halt/Request Restriction Release/Disable Live而非Stop/Resume。窄屏优先环境与Live/Guard/限制原因，V1建议desktop mutation、mobile只读紧急观察，是否允许手机收紧是未讨论产品选择。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §239–240，L3458–3489。状态／兼容性／drift／blocker用文字、timeline／hash复制键盘可达；原文mobile只读、敏感动作建议desktop，作为界面建议待讨论，不私定产品设备范围。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §276–278，L4043–4087。actor/credential/finding/audit等状态用文字和键盘可达表格／对话框，敏感确认聚焦可理解的具体对象与影响，不能只靠颜色。
- 14M验收界面关联：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §203–208/235–236，L3236–3299、L3636–3674。门槛／覆盖／场景边界／pipeline／attempt／manifest有文字和表格替代图，不靠绿／红或奖杯排名；历史FAIL与INVALIDATED数量明确可见。desktop优先和mobile只读属于原界面限制，具体个人设备方案未批准。
- 14N平台界面补核：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §155–184/204–205，L2484–2907、L3177–3207。时钟图表有表格替代、UTC及明确local tooltip；production与健康同时文本/图标不只色彩、hash可键盘完整复制、SBOM服务器分页/过滤。14N移动端READ_ONLY/no approve属原限制，是否沿用个人产品未讨论；不扩成新角色体系。
- 14O共用交互补核：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §234–238，L3248–3289。aria-busy/读屏通知、表单错误焦点、键盘确认与错误摘要、reduced-motion及状态文字沿共性实现；toast同时需要持久结果，不每个a11y属性独立建功能。
- 14P呈现规则补核：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §23–44/61–100/161–165/189–229/292–299，L653–934、L1148–1611、L2318–2376、L2651–3081、L3815–3908。目标为WCAG 2.2 AA设计开发而非已认证；全导航/表单/表格/命令键盘可达、可见focus、语义label/heading/landmarks/skip link、route/提交错误/对话框focus转移与返回，关键提示不能hover-only。critical文字+非颜色形状，signal/financial/severity各自辨识；aria-live仅重要状态不刷行情tick。reduced-motion禁快速闪烁，200% zoom保留blocker/主动作，高对比可读；重要chart有summary/table、selected OHLC详情。DESKTOP_PRIMARY、mobile不承诺完整生产操作且各页可禁是V1 UX限制，不是身份权限；窄屏用横滚/stack/detail保留env/status/risk/PnL/order/severity，density不隐藏关键信息，具体个人设备取舍未批准。

#### COM-024 解释标记及状态含义

用途：查看原因代码和帮助说明以区分行情、信号、决策与成交。

- V1 来源：[14C](../../../V1.0/QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md) §418–422，L4837–4908。
- 原文归属与关联：前端／跨模块观察；共性解释；相关业务事实和规则仍由其模块提供。
- 原文性质与限制：V1 明确；人类可读标签保留原始代码，分数／主动买入比例不包装为买入概率。
- 证据：已核实。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

- 总览状态解释：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §61–75/265–269（L1050–1286、L3465–3520）多维状态保留领域原状态，显示映射未知时落 UNKNOWN，提供状态含义帮助；Redis 为可重建缓存，不以缓存故障推断金融事实丢失。§70 Clock DEGRADED 示例与 15M 的 WARNING 等已与12M §57正式UNKNOWN/HEALTHY/WARNING/UNSAFE/STALE模型对照；15M WARNING同名，14B DEGRADED仍需显示适配，不把 UI token 直接增成领域枚举。
- 14P呈现规则补核：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §1–15/40–70/248–261/273–291/304–329/344–353，L36–573、L874–1261、L3300–3493、L3614–3814、L3951–4265、L4421–4553。全workspace共用typed状态/语义token映射，status/severity/Signal/PnL正负/环境分开：GREEN不是success、RED不是error、负PnL不是incident，restrictive安全动作也不等destructive删除。UNKNOWN/STALE有文字与原因/时点；后端unrecognized enum显示Unsupported state及诊断，区别canonical UNKNOWN，不crash或绿。AI-generated research与权威指标区别，candidate/hypothesis不译confirmed，个人APPROVED与executed分开；历史actor snapshot与current身份不混、最终成功不抹历史失败。帮助inline或安全docs链接不只hover；registry/tokens/CSS/组件封装是实现支撑，不每组件建功能，不能成为第二业务规则引擎。

## 策略版本工作台

来源 [14F](../../../V1.0/QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md) 已全文读取；版本操作在本节，信号和决策操作在下节；业务规则见 [strategy](modules/strategy.md)，晋升与个人确认已与evolution核对，具体状态映射差异留原点。

### COM-025 浏览策略目录与版本列表

用途：按条件找到策略、具体版本和当前正式使用的版本。

- V1 来源：14F §11–43/334–341，L517–965、L3900–3955。
- 原文归属与关联：前端／跨模块导航；strategy STR-001/008 提供身份与当前版本；可进入研究、交易与审计关联。
- 原文性质与限制：V1 明确；区分最新版本与 Champion，过滤／排序／分页由后端支持，精确版本详情可直接链接并刷新。
- 证据：已核实本组界面操作；14O通用交互已归COM-002/018/019/020/242/243。
- 讨论记录：关联记录时间2026-10-23 19:24:54Z；[STR-008/r01](modules/strategy.md#str-008--r01-确认记录)已由用户采用，仅承接区分最新版本／当前正式版本、准确当前状态与历史查询；不整体批准目录筛选排序、其他模块导航或切换操作。

### COM-026 查看版本配置、来源和验证证据

用途：从一个准确版本查看其配置、运行身份、研究来源、验证结果及仍关联的旧仓位。

- V1 来源：14F §37–43/65–73/231–235/253–269，L866–965、L1166–1261、L2922–2957、L3115–3262。
- 原文归属与关联：前端跨模块查询；STR-006/009/011 提供版本证据，portfolio／backtest／experiment／shadow／evolution 提供各自事实。
- 原文性质与限制：V1 明确；原始配置 JSON 仅只读且可选；验证结果绑定确切运行，不混合成“好策略”标签；配置不能含秘密，退役版本及旧仓位关系仍可查。版本语义比较主记录仅在 STR-012。
- 证据：已核实展示能力；验证链已与BKT/EXP/SHD及EVL-001/021/022核对，通用证据查看不代替各域评价。
- 讨论记录：关联记录时间2026-10-23 19:01:51Z；[STR-006/r01](modules/strategy.md#str-006--r01-确认记录)已由用户“采用”，仅承接固定版本配置的分区只读查看、按需展开原文／技术标识与读取异常如实提示。主规则及确认依据留在strategy，来源／研究验证／晋升／旧仓等详情未整体批准；语义比较仍以STR-012为主，当时候选未采用。后续关联（2026-10-23 19:12:25Z）：用户已采用[STR-012/r01](modules/strategy.md#str-012--r01-确认记录)的只读配置比较，主规则留在该点，不扩大本点其他详情范围。 后续关联（2026-10-23 19:24:54Z）：[STR-008/r01](modules/strategy.md#str-008--r01-确认记录)另确认当前正式版本与真实切换历史的只读查看，具体切换及其他证据详情仍未整体批准。 后续关联（2026-10-23 19:50:38Z）：用户“全部采用”本组r01第08–09项，承接[STR-011/r01](modules/strategy.md#str-011--r01-确认记录)版本来源与自动变更时间线查看；研究验证详情、AI生成及其他领域证据功能仍未整体采用。
- 10A关联：[10A](../../../V1.0/QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md) §175–182，L3184–3322。显示EVL-002–011的Gate政策／检查／来源／年龄、当前与目标及expected revision；明确确认入口披露退役／不迁仓／不自动Live，STALE禁批准，回退仅列曾Champion不可变版本。具体个人确认主点EVL-005，14H页面已对应COM-160/164/165，不另按字段建号。
- 15L关联：[15L](../../../V1.0/QSP-15L-M9-Promotion-Governance-Execution-Spec-v1.0.md) §177–185，L3143–3318。明确区分验证PASS／Gate资格／个人批准／切换／Live；展示精确证据和预期修订、已有仓位按原版本分组，批准不启Live，回退不平仓。14H完整界面已核，正式晋升沿EVL-005，研究继续沿RSH-029。

### COM-027 通过结构化表单保存与冻结草稿

用途：在支持编辑的界面中明确保存草稿或另行确认冻结，并看懂失败和冲突。

- V1 来源：14F §180–200/295–299/307–319/418–422，L2401–2607、L3505–3581、L3660–3762、L4619–4677。
- 原文归属与关联：前端操作；STR-002–005 提供编辑、克隆、校验、冻结语义；通用操作反馈沿COM-002/242，冻结语义仍STR-005。
- 原文性质与限制：原文将表单列为可选／有正式能力时提供；仅编辑 DRAFT，显式保存不自动提交，离开提示未保存更改；冻结另行确认准确版本／哈希，冲突先重读，结果未知先查询，不以新意图自动重试；离线不提交。
- 证据：已核实为条件性界面能力，不把后端必有草稿能力推定为界面必选。
- 讨论记录：本点未整体审批。关联记录时间：2026-10-21 20:02:57Z（系统UTC记录时间，不代替用户确认时刻）；[STR-002](modules/strategy.md#str-002-建立与编辑策略草稿) / r01、r02已分别由用户“选 A”确认草稿保存门槛、手动保存及相关反馈保护，主记录留在strategy；这里只承接该部分。后续关联记录时间：2026-10-22 18:43:37Z；用户对STR-002/r03明确“采用”，结构化表单及其实际边界按该点确认记录承接。关联记录时间：2026-10-22 19:09:14Z；STR-002/r04已由用户“采用”，未保存输入仅内存暂存、正式恢复依靠已保存DRAFT的边界沿该确认记录。后续关联记录时间：2026-10-22 19:23:38Z；STR-002/r05已获用户“采用”，保存异常人工恢复及未决参数沿主记录承接。后续关联记录时间：2026-10-22 20:10:53Z；[STR-003](modules/strategy.md#str-003-从已有版本克隆新草稿)/r01已获用户“采用”，仅承接同策略克隆与其复制边界。后续关联记录时间：2026-10-22 20:35:22Z；STR-003/r02已由用户“选 A”确认仅从已冻结版本克隆、DRAFT不作来源，必要阻断与原版保护沿主记录。后续关联记录时间：2026-10-22 20:44:18Z；STR-002/r06已由用户“选B”确认每策略最多1份DRAFT及满额拒绝新增、不覆盖既有内容的边界。后续关联记录时间：2026-10-22 20:59:41Z；STR-002/r07已由用户“采用”，只承接明确放弃、只读历史及手动重新开始的边界；后续关联记录时间：2026-10-22 21:09:59Z；r08已由用户“采用”，仅承接已有策略下刷新后查询已登记操作结果的入口；后续关联记录时间：2026-10-22 23:47:21Z；r09已由用户“采用”，查询窗口／分页与观察预算沿主记录，未授权清理；后续关联记录时间：2026-10-23 01:25:59Z；[STR-004](modules/strategy.md#str-004-验证策略定义和配置)/r01已由用户“采用”，仅承接独立完整校验与修订绑定；后续关联记录时间：2026-10-23 01:48:18Z；[STR-005](modules/strategy.md#str-005-冻结草稿为候选版本)/r01已由用户“采用”，仅承接个人手动冻结、不可原地解冻及近期操作关联。完整冻结契约仍待收口，其余未确认界面能力不因此获批。

## 信号与决策观察

业务计算与历史事实见 [strategy](modules/strategy.md) STR-042–067；本节只记录个人查阅、定位和解释操作。

### COM-028 查询当前与历史信号

用途：按策略版本、品种周期、运行上下文和时段查看信号、边沿以及参与计算的指标证据。

- V1 来源：[14F](../../../V1.0/QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md) §74–110/201–202/236–242/328–332，L1262–1651、L2608–2640、L2961–3039、L3848–3890。
- 原文归属与关联：前端跨模块观察；strategy STR-049–055 提供权威事实，COM-010 图中定位、COM-009 指标叠加、market 提供源 K 线。
- 原文性质与限制：V1 明确；可筛选／分页、查看时间线及详情；当前指后端最新事实，不是缓存最后一行。旧 GREEN、未就绪、失败、新鲜／恢复／回测／Shadow 来源均明确，不由浏览器重算颜色或边沿。
- 证据：已与 04C 核对计算归属和恢复语义；14O交互已归共性主点。
- 讨论记录：本点尚未整体讨论／确认；仅承接下述已确认关联。

- 总览信号：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §114–122/256–258（L1730–1852、L3360–3392）旧 GREEN 在 NOT_READY 时不能冒充当前有效信号，分数不是下单概率、回放边沿不是新交易触发，当前 Champion 不改旧仓位来源；READY/NOT_READY/FAILED 已与 04C §24（L585–605）核对一致。

- 本轮关联（2026-10-23 21:47:06Z，系统UTC记录时间）：仅承接[STR-049/r01](modules/strategy.md#str-049--r01-确认记录)的当前状态／历史颜色区分和[STR-055/r01](modules/strategy.md#str-055--r01-确认记录)已确认的保存并查看正式信号依据；完整筛选、分页、时间线与查询实现仍未整体批准。

### COM-029 浏览决策原因与后续执行链

用途：从一条策略决定查到准确输入、原因、目标仓位及实际存在的交易后续。

- V1 来源：[14F](../../../V1.0/QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md) §111–138/203/215–222/251–255，L1655–1989、L2645–2649、L2766–2843、L3091–3145。
- 原文归属与关联：前端跨模块查询；STR-059/064/065 提供决策事实，trading／portfolio 提供意图、准入、订单、成交和仓位；COM-011 是图上入口。
- 原文性质与限制：V1 明确；支持条件筛选、详情、准确来源和时间线；没有意图或订单可能正常，缺少时间不伪造延迟，页面查询不触发策略重算。后续拒绝原因不覆盖原决定。
- 证据：已与 04E 核对；14F §114 举例动作名须适配 04E，未裁决新枚举。
- 讨论记录：本点未整体讨论／确认；仅承接下述已确认关联。

- 决定显示适配：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §119–120（L1806–1829）的 OPEN_POSITION／CLOSE_POSITION 是“按正式模型”的 UI 示例；04E §11（L271–280）正式 BUY/SELL/HOLD/SKIP/NO_ACTION 不变，不能因此再建决定类型；BUY trigger 也不表示订单或成交已发生。

- 本轮关联（2026-10-23 22:11:54Z，系统UTC记录时间）：仅承接[决策组确认](modules/strategy.md#决策组-r01-确认与使用选择小结)的结果区分、当时原因／输入／配置／信号查看、按版本／时间／运行／结果／原因／仓位筛选与分页；后续下单结果另记，查询不重算策略。本点完整页面、时间线与跨模块查询实现尚未整体批准。

### COM-030 查看策略当前运行状态

用途：分辨“有当前正式版本”与“该版本现在可评估”，并找到预热或失败原因。

- V1 来源：[14F](../../../V1.0/QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md) §223–230/325–327/386–390，L2847–2918、L3820–3844、L4315–4355。
- 原文归属与关联：前端跨模块状态观察；STR-008/019/024/049，market 健康问题可下钻 COM-006。
- 原文性质与限制：V1 明确；显示最后评估、信号就绪和决策；有 Champion 但尚未预热是允许的状态，失败不能继续以无警告的旧信号冒充当前成功，浏览器不自定新鲜度门槛。
- 证据：已与 04A–C 核对展示含义。
- 讨论记录：关联记录时间2026-10-23 20:16:08Z；[STR-019/r01](modules/strategy.md#str-019--r01-确认记录)已由用户“全部采用”，仅承接区分未就绪／出错／待核实／正常无动作、显示原因及旧结果不冒充当前。完整状态页、刷新／历史明细及其他共性能力未整体批准。

- 本轮关联（2026-10-23 21:47:06Z，系统UTC记录时间）：仅补充[STR-049/r01](modules/strategy.md#str-049--r01-确认记录)已确认的缺输入未就绪、计算异常失败、旧颜色只作历史参考；保留STR-019既有待核实等语义，不扩大为完整状态页方案。

### COM-031 显示辅助的 AI 决策说明

用途：需要时以易读说明辅助理解既有决策证据。

- V1 来源：[14F](../../../V1.0/QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md) §397–399，L4431–4454。
- 原文归属与关联：前端解释；ai 提供辅助说明，strategy STR-064 保留权威结构化事实。
- 原文性质与限制：原文可选；标明 AI 生成且非权威，不改写原因代码、计算或决策；11A会话／冻结上下文／校验产物沿AIR-001/002/006，完整研究功能不授实时交易决定权。
- 证据：已核实界面可选能力，并与AIR-001/002/006及COM-156事实／解释分区核对。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。
- 关联补核：[10D](../../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §177–178（L2696–2724）：事故场景可解释、总结和建议诊断，UI 标 advisory；AI 不能实盘写操作、解除限制、启用、重新授权、确认紧急取消或绕过确定检查解决事故。AI模块已提取，生产操作仍受COM-054来源上限，未建立自动执行权限。
- 14H关联：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §21–27/138–147，L723–804、L2080–2194。研究上下文事实／解释分区见COM-156，决策说明沿此点；AI输出不提供权威指标或支持状态。

## 资金与仓位工作台

14D全文已读并对应本组，资金／仓位事实与交易订单／恢复已分别核对；下列页面操作不重建业务计算。

### COM-032 查看资金构成并下钻冻结来源

用途：从可用、冻结、持仓成本、权益和盈亏定位资金去向。

- V1 来源：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §16–31/256/457–459，L627–841、L3364–3375、L5366–5401。
- 原文归属与关联：前端观察；[portfolio](modules/portfolio.md) POR-003/004/007/008/023–026 提供权威数据。
- 原文性质与限制：V1 明确；冻结金额必须能查到预留事实、用途及关联请求／仓位，收益与估算明确，浏览器不计算另一套会计公式。资金视图不是交易所余额。
- 证据：资金／仓位界面已与POR资金／PnL和TRD成交／费用／恢复核对，本组必要关联已核。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

- 总览摘要：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §87–96/248–250（L1432–1534、L3270–3300）区分可用／冻结／持仓成本、权益、已实现与未实现收益以及待入／待退／深套仓数量；由后端给定，不用单一“Profit”或盈利好坏标签替代事实，详情仍走本资金入口。

### COM-033 筛选独立仓位并查看成本与退出详情

用途：从当前或历史仓位查看实际数量、费用、部分盈亏、退出条件和原版本。

- V1 来源：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §32–62/189–206/257/483–484，L845–1232、L2731–2934、L3376–3385、L5640–5667。
- 原文归属与关联：前端观察；portfolio POR-011–026 与 [strategy](modules/strategy.md) STR-010/069–071；通用筛选见 COM-020。
- 原文性质与限制：V1 明确列表／详情；活动过滤包括未完成开仓和退出，原版本及冻结退出配置永久可见。DEEP_HOLD 中性显示，尾量不假关闭；估值不可用或陈旧须标明。只读页面，无任意改仓或 Sell Now；PROTECTION 名称适配 05F 正式 TRAILING_PROFIT，不能增枚举。
- 证据：资金／仓位界面已与POR资金／PnL和TRD成交／费用／恢复核对，本组必要关联已核。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

### COM-034 沿仓位时间线检查真实业务来源

用途：解释仓位从开仓依据到成交、部分退出和结算的过程，并跳转关联详情。

- V1 来源：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §41–43/63–65/374–377/503–510，L958–1000、L1236–1284、L4596–4630、L5833–5956。
- 原文归属与关联：前端观察；portfolio POR-019，strategy STR-064，trading 各链路事实；图上定位仍用 COM-015。
- 原文性质与限制：V1 明确；时间线按业务事件时间排列，不能由状态差异编造事件。当前状态与选中的历史事件分开，来源不因 Champion 变化重绑。跨实体图与时间线统一见 COM-038，交易操作见COM-036–043及业务主点。
- 证据：资金／仓位界面已与POR资金／PnL和TRD成交／费用／恢复核对，本组必要关联已核。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

### COM-035 可选查看资金趋势

用途：观察近期权益、已实现收益和资金利用率的变化。

- V1 来源：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §355–357，L4403–4424。
- 原文归属与关联：前端观察；portfolio POR-008 提供快照或权威读模型。
- 原文性质与限制：原文可选；浏览器显示时间序列，不重建资金账本；独立功能去留未决定。
- 证据：资金／仓位界面已与POR资金／PnL和TRD成交／费用／恢复核对，本组必要关联已核。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

- 总览可选趋势：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §251–253/404–407（L3304–3329、L5054–5083）短趋势来自权威时序／读模型，Dashboard 不另建历史快照账本；验收可捕获快照引用不代表运行时持久化要求。

## 意图与执行准备观察

### COM-036 查看交易意图及拒绝原因

用途：从策略决定追踪交易是否获得准入以及停在哪一层。

- V1 来源：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §111–124，L1838–1998。
- 原文归属与关联：前端观察；trading TRD-001–011/014；portfolio 的冻结与 strategy 的原决定保留独立归属。
- 原文性质与限制：V1 明确列表／详情、来源决定、准入证据与风控结果分开展示。无资金未创建订单是意图拒绝，不显示订单失败；ALLOW/DENY 等 UI 示例以正式后端模型适配，浏览器不重算准入。10E风险规则已归POR-028–041及TRD-004/005。
- 证据：已与 [trading](modules/trading.md) 准入／订单／恢复及portfolio资金事实核对，本组必要关联已核。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

### COM-037 查看执行请求身份和关联恢复进度

用途：知道已准入动作的请求、订单、后台任务和恢复之间的关系。

- V1 来源：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §125–135，L2002–2119。
- 原文归属与关联：前端观察；trading TRD-012/014；10C订单恢复沿TRD-021/022，12H通用Job沿COM-085–093，不把两者当同一状态机。
- 原文性质与限制：V1 明确列表／详情；显示稳定业务身份和请求状态，不把 Job 当执行权威；订单尚未建立可明确显示 pending identity，不伪造已发送或已成交。恢复／重试命令不能由此页面自行发明。
- 证据：已与 [trading](modules/trading.md) 准入／订单／恢复及portfolio资金事实核对，本组必要关联已核。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

### COM-038 沿交易因果关系图和时间线查证

用途：从决定、意图、准入、预留、请求、订单、成交到仓位和资金结果逐层追踪。

- V1 来源：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §136–157，L2123–2375。
- 原文归属与关联：前端观察；前端跨模块解释；trading TRD-014、portfolio POR-019；COM-034 为仓位入口，COM-015 为行情图定位。
- 原文性质与限制：V1 明确关系解释，通用图组件和时间线复用是推荐。拒绝后下游未创建是正常节点，不造流程事实；可深链版本、行情、审计、事件、对账和风险。按业务时间与稳定次序排列，不能按浏览器到达顺序。发起来源与实际执行者分开，AI 发起元数据不等于实盘执行权限；多人权限按 DIR-001 排除，个人来源追踪保留。
- 证据：已与 [trading](modules/trading.md) 准入／订单／恢复及portfolio资金事实核对，本组必要关联已核。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。
- 关联补核：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §235–248/393–410（L3178–3296、L4775–4935）：当前风险与历史准入分开，资金预留与风险预留不混为单个 Reserved；对账带新鲜度、恢复导入事实保留 provenance，孤儿／外部活动不自动归当前 Champion。完整性 finding、事故、告警各保留类型，安全限制下事实页面仍可读，深链正式运行页面；10E/10B/12O已核，分别引用POR风险、ACC对账、COM-059/141–145完整性主记录。

## 订单、成交与条件操作

### COM-039 查看订单状态、实际成交和恢复上下文

用途：区分请求、确认、部分成交与未知结果，查看实际交易因果链。

- V1 来源：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §66–87/158–175，L1288–1560、L2376–2558。
- 原文归属与关联：前端观察／受控操作；trading TRD-015–024、portfolio 预留和仓位。
- 原文性质与限制：V1 明确列表／详情，UNKNOWN 独立高可见且可无 exchangeOrderId；同时显示请求／规范／实际数量、费用、预留和来源，部分成交有精确数值。恢复时长阈值由后端给，前端不设新严重性规则，不提供 Retry Submit／复制订单。
- 证据：本组正文及 05D 基础语义已核实，10C 恢复／取消能力已补核，10D/14D 已核实，10E风险及共性命令／恢复关联已核，原领域差异保留。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。
- 关联补核：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §359/393–408/429–441（L4445–4452、L4775–4916、L5103–5235）：请求／规范／交易所接受值分别显示，不编辑 clientOrderId；观察来源／事实时间／接收时间分开。详情 404 不证明交易所订单消失；动作后重新查询，未知结果保持提示。

- 执行工作台补核：[15N](../../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §47/229–233（L1091–1104、L3966–4037）提示 MARKET 最终价不保证，展示原请求与规范值、规则、提交结果、实际费用与恢复证据；UNKNOWN 没有“作为新订单重试”，取消请求也不保证已取消。能力仍由 COM-041/042 的真实后端流程提供。

### COM-040 查看不可变成交与原始费用明细

用途：确认每笔真实或模拟成交的数量、价格、原费资产和折算证据。

- V1 来源：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §100–110，L1721–1837。
- 原文归属与关联：前端观察／受控操作；trading TRD-018–020/024，portfolio PnL 仅读取这些事实。
- 原文性质与限制：V1 明确成交列表／详情与订单、仓位、版本、决定关联。只有后端有权威折算和来源才显示 quote value，不拿配置 feeRate 冒充真实手续费，不提供编辑／删除 Fill。
- 证据：本组正文及 05D 基础语义已核实，10C 恢复／取消能力已补核，10D/14D 已核实，10E风险及共性命令／恢复关联已核，原领域差异保留。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

### COM-041 有正式能力时显式请求原订单恢复检查

用途：需要人工介入时请求查询既有订单身份，并观察恢复进度。

- V1 来源：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §88–92/176–181，L1565–1623、L2562–2643。
- 原文归属与关联：前端观察／受控操作；trading TRD-021；10C §150（L2430–2435）已明确 RecoverLiveOrderCommand，关联 TRD-021。
- 原文性质与限制：原文条件能力；10C 正式命令已核实，仍仅在后端 capability 允许时显示，指定原 Order／clientOrderId、原因、幂等键并确认；已在恢复中不鼓励重复请求。它查询／对账原订单，不重提新订单；多人权限机制按 DIR-001 排除，个人显式操作与保护保留。
- 证据：本组正文及 05D 基础语义已核实，10C 恢复／取消能力已补核，10D/14D 已核实，10E风险及共性命令／恢复关联已核，原领域差异保留。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

### COM-042 有正式能力时请求取消订单并跟踪结果

用途：明确取消对象和剩余影响，避免把已发出请求当作取消完成。

- V1 来源：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §93–99/182–188，L1627–1716、L2648–2730。
- 原文归属与关联：前端观察／受控操作；trading TRD-023；10C §110–120/220（L1840–1990、L3389–3399）已明确取消能力，关联 TRD-023。
- 原文性质与限制：原文条件能力；依据后端可取消状态和修订，确认环境、账户、原身份、已成／剩余数量及仓位影响。状态变更冲突须刷新；CANCEL_PENDING 和未知超时保持真实状态，UNKNOWN 默认不暴露取消除非 10C 明确支持；前端不直连交易所、不乐观改成 CANCELLED。
- 证据：本组正文及 05D 基础语义已核实，10C 恢复／取消能力已补核，10D/14D 已核实，10E风险及共性命令／恢复关联已核，原领域差异保留。
- 讨论记录：未讨论；没有已确认方案、确认依据或方案修订。

## Paper 观察与运行上下文

### COM-043 查看模拟会话和明确区分执行环境

用途：看清正在观察哪次模拟、采用何种假设及其历史成交解释，避免与真实订单混淆。

- V1 来源：[15H](../../../V1.0/QSP-15H-M5-Paper-Trading-End-to-End-Execution-Spec-v1.0.md) §245/252–258/287–288，L3759–3772、L3865–3935、L4292–4314；[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §249–255，L3300–3363。
- 原文归属与关联：前端／跨模块查询；[trading](modules/trading.md) TRD-025–035 提供会话语义；COM-004/038–040 复用上下文、因果链和订单／成交显示。
- 原文性质与限制：V1 明确显示会话状态、策略与模型来源、参考价、成交价、滑点和费用；PAPER/SIMULATED 与 LIVE 显著区分，列表默认当前执行范围，混合视图逐行标模式。Backtest 不进入 production Orders；SHD-004已明确按独立run复用标准模拟实体；Shadow详情仍明确run与模拟范围，研究总览归COM-150。原文未在此确定完整会话创建表单／启停页面，不自行发明按钮。
- 证据：05E/15H、14D和通用交互已核实；完整Paper创建／启停界面契约仍留缺，TRD-026的后端能力不能自行补出页面。讨论：未讨论，无用户方案批准。

## 私有执行的时间、凭据与诊断

### COM-044 维护交易所签名时间与安全请求窗口

用途：识别本机和交易所时差，避免带失效时间的私有请求继续发送。

- V1 来源：[10C](../../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §52–57/244，L977–1064、L3749–3758。
- 原文归属与关联：infrastructure 交易协议；trading TRD-042；业务 QspClock 与签名协议时间分开。
- 原文性质与限制：V1 明确维护与刷新 exchange offset，超安全阈值降低通道就绪并阻发送，recvWindow 有界配置；时间戳失败刷新复核，不无限放宽窗口或自动重下订单。12M时钟治理已对应COM-058/190/191，不重复每个时间字段为功能。
- 证据：10C 已读核实；时钟／配置及业务发送前核验已关联。讨论：未讨论。
- 12M时间关联：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §61/251–258，L1093–1108、L3474–3572。签名请求由SystemQspClock与adapter policy构造，禁止固定+3000ms或盲扩大recvWindow；timestamp错误触发新观察，可能发出的订单按UNKNOWN恢复，明确presend拒绝也不自动第二placement。12M把measured offset compensation列未来且建议保持host正确，而10C/15N已有偏移维护／有界补偿描述；保留其当前实现范围差异，不据此删除既有协议保护。

### COM-045 隔离实盘凭据并核对交易环境

用途：个人运行中保护密钥，防止测试与生产账户配置混用。

- V1 来源：[10C](../../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §58–61/213–214/269/368–374，L1068–1122、L3291–3307、L4137–4146、L4906–5005。
- 原文归属与关联：infrastructure 凭据／配置保护，account 交易所账户绑定；TRD-007/042 使用动作许可。
- 原文性质与限制：V1 明确 credential material 只在适配器短期使用，不进入领域事件、业务库、前端、日志或指标，落私有事件前去认证材料；前端只见配置状态／脱敏别名／就绪。生产／测试运行、账户和 credentialRef 环境不匹配硬阻断。12B秘密来源／元数据／轮换及12G有效配置已对应COM-045/055/056/101，ACTIVATED后的Abort等准确缺口仍留COM-056；DIR-001 不删除个人密钥保护。
- 证据：10C 已核实；不把多人 RBAC 当必要条件，12B/12G配置／安全已关联，个人存储与安装方案仍未批准。讨论：未讨论。
- 关联补核：[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §411–416/446–447（L4939–4991、L5282–5294）：调试只显示脱敏协议元数据，默认不展示完整原始报文，不往浏览器控制台／错误遥测／分析发送完整账户或财务敏感值。

- 秘密读取保护：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §47–52/64/76（L1164–1248、L1383–1391、L1531–1548）明确 API key 本身也敏感，业务只拿引用；按用途／调用者取得短寿命 SecretLease，安全显示、尽力清理内存，不把值放 DB/Redis、事件、异常、日志、前端或 AI/研究上下文。ENVIRONMENT、FILE_MOUNT 与外部 secret store 接口为原文提供途径，禁止数据库／Redis 秘密 provider；这不是已选定个人本地存储方案。

- 缺失凭据：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §316 Req-012（L5205）要求缺失／无效 secret 关闭相应能力，不能偷偷用默认凭据或其他环境回退；部署／配置沿COM-109–117/101，个人实际采用方式未讨论。

- 私有资料留存：[15N](../../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §150/218（L2786–2797、L3791–3799）要求脱敏私有原始事件有受限访问与保留政策，不能把不含 secret 误作可任意公开账户事件；安全／留存已对应COM-057/127/128，具体个人政策未批准。
- 12B关联：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §6–43/56–57/65–88/193–199/207–214/403–414，L300–837、L973–1004、L1089–1372、L2596–2681、L2781–2874、L4459–4885。12B全文补齐秘密来源：ENVIRONMENT／FILE_MOUNT及vendor-neutral EXTERNAL_SECRET_STORE SPI，生产优先file/external，ENV并非绝对禁止但须明确policy。DB只存引用／profile，Redis不存material；仅purpose/consumer allowlist适配器取有界lease／内存cache，短寿命尽力清理不保证Java完美zeroization，轮换／撤销立即失效，miss／外部source有界timeout，不每order必读vault/DB。FILE_MOUNT受base路径、realpath/symlink、遍历及权限policy约束，只按规则处理末尾newline，不任意trim秘密；只解析已注册Ref，不接受任意环境变量名。API key本身按秘密；UI/API既不读也不提交明文，不写外部store，用户在外部source更新，QSP仅Ref版本元数据。示例cache TTL/大小非硬编码产品决定。

### COM-046 查看实盘执行通道健康与待恢复异常

用途：判断无法发送或事实不完整的原因，并找到具体订单或对账证据。

- V1 来源：[10C](../../../V1.0/QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md) §145–149/215–220/259–269/366–367，L2349–2426、L3311–3399、L3962–4146、L4883–4902。
- 原文归属与关联：前端诊断／运行观察；trading TRD-021/024/043/044，COM-039/041/042 原订单入口。
- 原文性质与限制：V1 明确显示连接／订阅、代次、事件及私有调用时间、对账需求、限流和时差；可查未决订单及提交／恢复证据。UNKNOWN、私有流断线、认证失败、毒事件、过久无进展与配额耗尽等可告警；状态、指标、日志不替代账户事实，不在界面手填成交结果。告警／事故路由及交互沿COM-065–084，列表字段和每个 metric 不另拆功能。
- 证据：10C 已核实；14B 总览已对照，14I运行界面与COM-065–079/222诊断主记录已对应。讨论：未讨论。

- 健康观察补核：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §267–271（L4252–4335）区分进程存活、应用就绪与 Live 就绪，普通 health UP 不证明允许交易；指标低基数且不带秘密，不代替权威事实。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §6–12/68–78/91–94（L185–453、L2162–2518、L2790–2878）补齐跨模块安全指标／结构日志／采样 trace 与分层 health；业务 ID 不作高基数 metric label，traceId 不代幂等键，普通日志不是审计、trace 不是业务事实。查询关联依靠安全结构字段，导出异步有界，不阻塞交易事务。匿名仅简单 liveness，详细健康／metrics 入口受保护。外部 metrics/log/trace 故障可降级，SLO 缺数据不 PASS；必要审计持久化仍按 12A fail-closed（已核，见COM-047的12A关联）。告警评估停摆、关键来源缺失、时钟失效或必要通知路由故障形成 OBSERVABILITY_BLINDNESS；是否收紧 Live 由受影响业务就绪规则决定，不能因监控故障一概启停。生产直接安全检测器不可整体关闭；每个探针／指标不独立编号。

- 12J 补核：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §166–177/328–336/359–361（L2536–2734、L4713–4826、L5112–5144）DB 诊断按注册 operationId／低基数 group 采样聚合，不把 SQL、literal、订单 ID 或任意表名写 metric label，证据／日志不含 bind 值和 DB 凭据。采集器低频有界、不是每请求全库统计／EXPLAIN；SEV1 DB 事故可暂停可选重诊断，保留轻健康。具体 DB 调查与计划证据见 COM-095/096，原通道健康不重建。

- 12F 留存补核：遥测不放个人身份 metric tag，日志／trace 最小化并按类轮转与容量上限，外部留存政策有据可查；普通 debug 留存不等同审计。生命周期 backlog／健康只观察告警，不以监控值自动批准删除，外部处理结果见 COM-139。 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §148–150/189–196/249–251，L2478–2516、L3029–3113、L3814–3864。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §352–356，L4383–4437。查询失败可告警但不由UI改变restriction；实际安全来源不可用由后台detector判断。业务metrics沿domain权威，console只低基数请求／延迟，不重复统计权威经济事实。
- 12A关联：[12A](../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) §216–221，L3366–3464。认证异常、AI/自动化企图操作生产、catalog不可用／hash异常及必需审计失败可观测；低基数mode/result/reason/actor-type统计不把个人标识塞label。组织角色授予／管理员剩余量告警属COM-003排除项，不新建个人功能。
- 12B关联：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §279–289，L3600–3733。provider失联／缺秘密／重复拒绝／auth失败／轮换失败／可得expiry、危险TLS/Actuator/logger基线可告警；仅type/provider/purpose/result低基数，alias/path/value不作metric标签，安全基线当前结果见COM-188。
- 12M时间关联：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §154–165/237–243，L2298–2452、L3301–3366。时钟来源／offset／不确定性／年龄／跳变指标低基数，不用sampleId/hostname/accountID标签。严重时钟可请求TIME_SYNCHRONIZATION限制／事故；12D未有CLOCK时原文仅建议扩类别，非新业务模块。latency用monotonic，日志／trace时间不替代金融事实；alert持续时间避免回拨负值，监测SLO窗口与回放时间分离。
- 12I接口关联：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §217–224/327–329，L3205–3313、L4622–4653。route template／有限operation_group、error_group等低基数指标覆盖latency、4xx/5xx、409/412、幂等UNKNOWN和SSE resync；4xx激增须区分滥用／客户端bug／版本错配，不自动算系统故障。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §184–188/195–196/240–244，L3011–3069、L3154–3171、L3709–3769。系统验收核metrics/alert与fake notification sink送达、真实Incident/domain审计、correlation和安全标签；验收自身按group/result记录低基数指标，CI失败默认release工作提示，严重缺陷可开发／发布incident，不当真实生产事故。E2E整体耗时仅粗有界运行，不能声称12L性能门槛通过。
- 13B正式环境补核：[13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) §215–217/285–294/305–308，L2950–2986、L3774–3876、L4005–4050。环境日志带environment/run与业务correlation，指标不以runId作label；guard/reset/hash/drift/orphan失败走验收／release提示，不自动当生产on-call事故。验收资源足够防虚假失败，但功能环境耗时不等12L性能基线。
- 13C正式追溯补核：[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) §276–278，L3881–3915。追溯按risk/status/type有界指标，禁止requirementId标签；Q0/Q1 gap、stale critical trace、invalid registry/catalog与coverage失败发发布治理告警，不自动当交易业务事故。
- 13D正式验证补核：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §204–208/324，L3029–3088、L4456–4467。profile/category/result与failure class低基数指标，不candidateId label；验证失败默认release工程通知，critical production-safety regression可建release-blocking defect/incident，但普通validation失败不直接触发生产交易限制。
- 13E发布准备补核：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §74–78/149–150/180–184，L1357–1422、L2391–2414、L2878–2936。release所需critical metrics/alert/dashboard须随功能具备；后补alert仅当feature保持安全OFF且policy允许，required critical runbook漂移阻断。handoff/RC blocker/expiry/STALE低基数发布提示不加candidateId label，默认不混生产交易告警，critical safety defect可建release-blocking incident。
- 14N平台界面补核：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §60–70/119–136/185–203，L1268–1403、L2026–2247、L2908–3176。平台综合JVM/GC/线程/模块/event/job/gateway及DBRedis健康是safe聚合；runtime snapshot/finding详COM-222。只低频有界汇总，不每秒全量profile或stream大SBOM；操作按OPERATIONAL/MAINTENANCE预算不得抢Live。clock transition可记运行事件，触发restriction时有关审计/incident；普通页面读取不制造业务审计噪声。
- 12K质量核心补核：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §252–254/269–279/350–354，L3852–3899、L4079–4220、L5119–5193。quality metrics按suite/gate/risk聚合不test name/candidate标签，失败报告含安全refs/seed/correlation/env及有界截图trace；12F留存保护release/incident证据。gate绕过、当前artifact缺required evidence、Q0 flaky回归或contract drift可触发治理incident；新CI失败本身不自动停Live，须证明当前生产受影响后按10D限制。
- 12L性能核心补核：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §219–228/262–275/365–376/438–443/506–509，L3457–3565、L4018–4190、L5334–5461、L6465–6530、L6969–7024。性能报告关联同run测量窗口的既有12D/12J指标，低基数scenario group不runId标签，错误按稳定code聚合不大量body/log；perf告警与生产分开。profiling/JFR/trace配置及overhead记入env，两边不同不能直接比；client latency用monotonic，不简单相减不同clock定义得到network。raw histogram/report保artifact refs/hash/tool/parser version，12F治理；不执行profiler或另造业务metrics。
- 12N供应链核心补核：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §214–225，L3092–3232。供应链指标按result/severity/status/type/scan_group低基数，无component name爆炸；digest漂移、部署不受信、新critical CVE、例外将到期/过期、SBOM/provenance缺失及scan stale可告警。安全详细provenance不放public endpoint，检测器不改runtime或source，处置仍依12D/12E。
- 14Q前端运行补核：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §133–141/209–217/309–333/342–348，L1972–2085、L2796–2891、L3929–4176、L4285–4362。可收build/route template/engine版本bucket/env与navigation/route/API/chunk/longtask/SSE/resync指标；PerformanceObserver或memory API缺失仅降级诊断，不影响critical UI。client timing只是UX，不替12M，error SLI非Live readiness；错误上升可incident但不自动rollback。可选typed performance/error端点采样/rate-limit/schema验证，无rawlog/完整URL/业务IDs labels/prompt/body/secret或fingerprint；telemetry故障不能拖垮app。System可链接aggregate frontend质量摘要，不新建APM SaaS。

## 实盘运行观察与个人操作证据

### COM-047 查看不可改写的运行操作记录

用途：查清谁或哪个自动来源在何时收紧、恢复或维护了运行，以及依据和结果。

- V1 来源：[10D](../../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §146–158/199–204/228，L2276–2430、L2997–3066、L3399–3409。
- 原文归属与关联：跨模块审计／operations 查询；trading TRD-049–057，COM-038 因果链。
- 原文性质与限制：V1 明确操作原因、可信上下文来源、目标、前后状态／修订、请求、证据与实际结果，追加不可经普通 API 改删，控制变更和审计一致提交。可按时间、来源、动作、结果、事故和状态变更查；审计不替代控制／事故事实，不要求保留完整 IP／user agent。旧 actorRole 分权按 DIR-001 排除，个人及自动来源可追踪保留；12D 已补核，12A/B真实来源／敏感记录已补核。
- 证据：10D 本组正文已核实；没有用户采用决定。讨论：未讨论。

- 历史来源补核：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §16/20–24/44–46（L637–642、L693–788、L1116–1159）要求敏感动作保留不可变有效／发起来源、委托与当时审计证据；显示名变化不改旧记录，异步不丢来源；认证失败与敏感动作拒绝／成功／失败可追溯。角色目录／分配等多人部分已排除，不因此删除个人／系统操作记录。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §33/60–62/86/91–92（L1142–1181、L1901–1971、L2666–2687、L2790–2830）事故状态／时间线／审计保持一致，更正追加 correction；通知提交后异步。事故与复盘不硬删除，活动或事故关联告警保留；重启后事故、静音到期、复盘和既有运行限制不能丢失，历史告警不重写。

- 12H 补核：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §209–218（L3100–3250）手动触发、取消／requeue、死信确认、pool 与 schedule 变更保留可信 Actor 快照和审计；高频 claim/run/success 不要求逐次 security audit，用 attempt／结构日志／指标即可。Schedule 不硬删除；Job／Attempt／DeadLetter 按 12F 留存，金融关联需支撑恢复与审计，12F 通用留存已补核，Job各类数据与引用保护仍须在明确资产政策中落实，COM-127/128保留对象适配缺口。

- 12J 补核：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §351–352（L5009–5028）容量政策变更、维护计划创建／执行、索引候选 review 和保护请求追加可信操作记录；实际执行由正式变更流程负责，本轮只提取能力。

- 12C 灾备关联：[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §204–208/271–276/283–287，L2867–2930、L3811–3897、L4007–4093。恢复后的审计追加新 recovery record，明示可能丢失窗口；DB 不可用时安全 JSON＋SHA-256 离线记录可后续附引用，hash 不是签名。OFFLINE_OPERATOR 记录 OS／部署来源，无法验证 OIDC 时不冒充在线 Human Principal；原文离线 break-glass 身份仍为未来项。

- 12F 留存补核：审计不能经普通业务 API 改删，不等于所有显示字段无限保存；按明确政策、引用和 hold 保护，清理保留范围、原因与结果而不复制已删 payload。当前事故、晋升、发布／恢复证据受保护；显示去标识由 COM-138 承接，post-restore journal 由 COM-140 承接。 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §151–157/185–188/222–223，L2517–2622、L2979–3028、L3466–3499。

- 12O 补核：发现、复核、修复批准／执行／失败和结案留下可追溯记录；缺失关键历史审计通常不能补造，只能事故／治理核对。审计不当作业务事实源，hash 用于篡改证据、计划确认与验收绑定，不等于密码学账本。 来源：[12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) §75–77/187–194/252–256，L1485–1532、L3119–3222、L4033–4095。

- 14L 记录补核：高风险数据命令保留可信 Actor、目标、plan/manifest hash、政策、修订、原因与实际结果；不把存储凭据、加密密钥或原始个人数据塞审计。沿既有记录入口，不建第二套业务权威。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §233–234，L3677–3725。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §133–138/266–269/357–362，L2073–2153、L3517–3554、L4438–4505。安全timeline来自真实domain/application/audit，保留effective/initiator、reason、old/new及evidence；SYSTEM自动收紧明确来源，AI建议不能冒充执行actor，后台写审计而非客户端伪造。
- 12P关联：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §171–176/307–308/361，L2851–2943、L4837–4856、L5574–5579。治理动作保留real actor、exact hashes、旧新状态与关联，关键Human审计写失败禁止放行，修正追加不重写。持久化只存治理绑定不复制Order/Fill/Portfolio权威事实。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §231–238，L3385–3457。后台留effective/initiator与目标refs、旧新、exact artifact/change/plan/config hashes、reason/request/correlation，配置敏感值只hash/ref，客户端不成为审计权威。
- 12A关联：[12A](../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) §100–120/173–179/190–192/201–221/330–332，L1768–2120、L2783–2865、L3013–3054、L3188–3464、L4257–4290。12A统一不可变Actor快照及domain audit引用，保留当时effective/initiator、scope、能力依据/hash与correlation/causation，历史改名／停用不改来源；安全记录不取代各域审计。认证失败、拒绝、敏感ALLOW/DENY/SUCCESS/FAIL可追，低风险成功读不必逐条记录，高频拒绝可有界聚合而非消失。可按actor/event/decision/permission/date/correlation/target查及看历史来源，与当前能力分开；旧role快照只作为历史事实不恢复多人产品。敏感mutation与所需审计一致，必需审计写失败fail-closed，不在安全DB事务内做OIDC网络验证。长期append-only、普通API不改删与12F按政策隐私／保留的分层边界仍要明确，不能视为所有PII永久保存。
- 12B关联：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §38–43/104–116/218–229，L767–837、L1553–1688、L2907–3050。轮换／激活／暂停／撤销完整记录实际Human、版本refs、检查结果、hash与时间；resolve成功可采样／聚合，失败／拒绝不能消失，事件仅IDs/refs/status/hash不含值。metadata事实可更新过程状态，完成／激活历史不可改写；在途请求不能因撤销记录就假称未发送。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §110–139/207–221/288–290，L1840–2229、L3180–3352、L4217–4251。审计浏览区分历史effective/initiator快照与当前身份；ACCEPTED不等SUCCEEDED，DENIED可检索，原记录不可编辑删除，纠错追加补充／supersession。宽查要求时间范围、游标及有界导出，可异步附query/asOf/actor/hash manifest；metadata按typed allowlist，不默认raw JSON或请求体。审计与业务timeline互链，不伪合并权威；eventHash／可选chainHash与VERIFIED/NOT_VERIFIED/FAILED/INDETERMINATE只在正式后端支持时展示，前端重算不成为验证权威。安全操作有审计，运行安全telemetry可独立存储；可疑行为detector若存在只展示权威finding，不凭UI创建事实。
- 12M时间关联：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §89–90/207–211/291，L1474–1499、L2968–3021、L4274–4288。Audit recordedAt为处理时间，因果不能只靠timestamp，排序加稳定唯一tie breaker；updatedAt不当rowVersion，same-second不当幂等identity。时钟政策激活／放宽批准／unsafe／恢复／跳变／手动sample留审计，不改旧记录时间。
- 12I接口关联：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §66–69/215–216/327–329/343–348，L1246–1299、L3176–3204、L4622–4653、L4805–4914。保留requestId单次HTTP、correlation/causation链、实际actor、operation/resource、key hash／expectedRevision及结果；HTTP key不直接变Job key或clientOrderId。冲突／UNKNOWN／权威恢复／breaking变更批准／弃用访问均可追，组织权限按COM-003排除，审计真实性不随之取消。
- 14M验收界面关联：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §232–234，L3592–3635。运行／取消／失效／重建registry／validation／重跑／复用决定／构包／核包记录Actor、candidate、scenario/stage、policy/hash、reason、旧新、request/correlation；追加审计不能取代不可变证据本身。
- 13C正式追溯补核：[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) §197–204/255–259/270–275，L2844–2945、L3659–3709、L3822–3880。registry/catalog发布、trace变化、gap/debt创建或解决、例外批准、gate评价均审计并保留RELEASE_CHANGE_AUDIT历史；canonical definitions code/docs、DB存版本快照/results/governance。manual例外不改原状态证据，当前重评另建结果。
- 13D正式验证补核：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §199–203/239–248/284–291，L2955–3028、L3460–3582、L3938–4038。记录create/start/complete/rerun/cancel/exception/gate/reuse/pack create-validate-publish；reuse能查旧evidence、why与who/policy，formal invalidation有reason+审计，旧product失败仍显示。packed历史不删除，revocation仅治理状态。
- 13E发布准备补核：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §164–167/221–226，L2626–2714、L3576–3663。exit/criterion/blocker/known issue/risk/manifest/signoff/handoff状态变更审计，已决定的ExitDecision、已签manifest/风险问题snapshot/signoff/acceptance不可变；变化新版本或失效记录，不覆盖旧决定。并发必须在仍current的hash/revision下才增加权限，具体锁/事务协议未给，不以测试清单冒充实现。

### COM-048 查看实盘有效状态、事故与恢复前提

用途：从运行页了解当前能做什么、被什么限制，以及为何仍不能恢复。

- V1 来源：[10D](../../../V1.0/QSP-10D-Live-Operations与Kill-Switch-v1.0.md) §215–230，L3218–3432；[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §244–248，L3252–3296。
- 原文归属与关联：前端运行观察；trading TRD-049–057 为控制／命令主记录，COM-046 为通道诊断，COM-002 为共用命令交互。
- 原文性质与限制：V1 明确持续状态横幅及控制、限制、启动保护、修订、各项就绪、未决订单、事故证据；不因配置 true 就显示 NORMAL。分级停止与恢复入口分开，恢复展示目标及失败前提，没有 Resume Anyway；紧急取消先审阅计划再看逐单结果，不提供 Sell All。SSE 只更新投影，重载查询后端权威；页面组件不是新的可写状态机。
- 证据：10D、14D 已全文；10E 风险已对应 COM-049/050，14B 总览已全文对照，14I 完整运行页面已对应 COM-065–079。讨论：未讨论，无用户批准。

- 账户关联：[10B](../../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) §232/236–239（L3991–4006、L4070–4124）补充 Champion、账户／资金、最新对账、快照年龄、通道和预检有效结果；ENABLED 是操作意图，最终能力见 ACC-012/013，不把配置或预检 PASS 直接显示为已经启用。

- 安全矩阵补核：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §296–299（L4750–4810）分开显示控制／限制／Guard／就绪／行情／对账／凭据／时钟／风险／完整性／Champion／通道，UNKNOWN、STALE、INDETERMINATE 不显示绿色；14B 总览已对照，14E/K运行／安全界面已补核。

- 总览入口：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §76–86/137–149/327–334（L1293–1427、L2003–2125、L4147–4235）把 acceptance／readiness／approval／Guard／Live／restriction 分开，首页只链接专用页面，不直接 enable、arm、清锁。全局上下文和总览须同源，不一致要显示并刷新，不能静默选绿色；告警恢复、事故解决、修复进行和限制清除分开。完整事故页面已对应 14I／12D，正式生产治理沿COM-167–185。

- 12O 安全关联：critical 或政策指定的不确定性要立即在本地阻新 entry，再关联 12D 事故与 10D 限制，不能只等异步消费者。默认 ENTRY_BLOCK；不能可信确定订单／仓位／资金时是否 EXECUTION_HALT 由 10D 政策决定，可信减仓可保留，不自动生成 SELL。扫描不阻事实接收／恢复／对账；finding 条件消失仍锁存到单独 ReArm。DataIntegrity 健康不等同 DB 健康／账户对账／Live 就绪。启动、部署迁移、还原、导入和投产须相应新鲜定向证据，10F/12P/15S投产证据已关联COM-167–185，观察与执行权限仍分开。 来源：[12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) §137–153/241–246/334–339，L2440–2659、L3883–3973、L5136–5233。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §1–7/70–138/171–185/266–308/313–322，L42–411、L1290–2153、L2508–2669、L3517–3969、L4014–4100。正式运行页整合exact环境／账户／release/schema/config/Champion/risk及各安全来源、cause/latch、来源时间与真实timeline；验收历史和动态readiness分开。所有active/recovered/unknown causes显示，不自行猜primary cause，恢复不等解除。收紧动作集中本页，明确禁入场／停执行／禁Live，快速但有reason与确认；放宽用专用review列新鲜Risk/对账/Clock/Market/Integrity/Incident/UNKNOWN及预期结果，后台capability与最终复核决定。提交成功以权威新revision为准，202不等动作已完成；不提供Reset/Force Clear或清限制+启Live。正式动作语义沿TRD-049–054，Go-Live/Arm导航独立（12P已核，COM-181–184）；可一次导航到安全页，不在每个风险／对账页复制按钮。
- 12P关联：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §177–191/393–396，L2944–3154、L5970–6008。readiness/plan/preflight/观察各有可导航事实，风险／限制页继续保留Guard/Live/Restriction分栏；启用导航到COM-181–184，审查后变化页展示旧新context，不在安全页提供盲目Force Enable或总分放行。

- 14A导航补核：[14A](../../../V1.0/QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md) §60–67/129–138，L1247–1345、L2095–2220。14A全局Live枚举只列ENABLED/DISABLED/UNKNOWN，Guard用DISARMED，而10D有EXIT_ONLY、10F用BLOCKED；同14E的视图适配缺口，不能把遗漏当取消。收紧固定入口且一次导航可达，增加权限单独明确确认；后台权威不因路由/flag/按钮可见而放宽。

## 风险观察与政策审阅

### COM-049 查看资金风险余量、预警与保护证据

用途：理解已用、已预留和拟新增风险，并追踪实际超限与运行限制的关系。

- V1 来源：[10E](../../../V1.0/QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md) §278–282/286–298，L4003–4071、L4115–4297；[14D](../../../V1.0/QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md) §235–239/244–248，L3178–3214、L3252–3296。
- 原文归属与关联：前端观察，portfolio POR-028–040 是业务事实主记录，COM-038/048 关联意图与运行事故。
- 原文性质与限制：V1 明确政策版本、快照就绪／时点、利用率／余额、仓位／待入场、日活动／损失、权益高点／回撤及品种 settled／pending 暴露；显示当前、预留、适用投影、上限与余量。警告、硬超限、事实未就绪和锁定的资金保护区分，盈利不代表整体安全，限制新开仓不暗示已清仓；breach 可关联事故和限制原因。SSE 更新投影，重载查询权威；预留恢复／跨日卡住、HWM 无效等可告警，指标和字段不各建新功能。
- 证据：10E／14D 相关正文已对应；14I／12D 运行与告警关联已查，本组安全／运行／界面必要关联已核。讨论：未讨论。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §18–40/148–159/239–249/309–310，L567–904、L2251–2374、L3265–3367、L3970–3985。风险工作台以观察为主，显示policy/hash/激活来源、snapshot及各输入revision/asOf、entry backend状态、资金保护、逐limit exact current/limit/unit/state/reason/source/影响范围与时间线；禁止自设80%warning／总风险评分／inline阈值编辑。APPROVED及INDETERMINATE/FAILED等显示例须适配10E DRAFT/ACTIVE/RETIRED与READY/NOT_READY/STALE/INCONSISTENT，不能扩域enum。仓位数／单仓预算／品种取policy，profit-exit目标不当风险阈值；risk recovered不解运行锁。

### COM-050 编辑并预览、审阅风险政策变更

用途：以明确单位和变更比较确认个人资金上限，避免把预览误当真实准入。

- V1 来源：[10E](../../../V1.0/QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md) §187–208/250–251/264–277/282–285，L2841–3118、L3687–3705、L3849–3999、L4069–4111。
- 原文归属与关联：前端操作；POR-028/029 管政策、POR-038 管预览；COM-002/022/047 共用命令、单位和记录。
- 原文性质与限制：V1 明确只编辑 DRAFT、ACTIVE 只读，激活前看旧值／新值及收紧／放宽／混合分类；百分比显示与小数提交明确转换。预览不锁定容量或授权执行；放宽／混合须原因和显式确认，结果保留追加操作记录。承认 breach 与恢复 Live 分开，恢复跳转既有 10D 证据流程，无忽略风险继续执行或清空计数按钮。旧角色分权按 DIR-001 排除，保留个人操作保护。
- 证据：10E 已核实，完整运行页面、配置与安全交互已关联COM-048/101/053/054。讨论：未讨论。

## 账户与对账观察

### COM-051 查看交易所账户、受管资产与外部活动

用途：区分交易所真实余额、QSP 所需覆盖和未分配资产，及时看见短缺或外部活动。

- V1 来源：[10B](../../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) §232–235/240，L3991–4066、L4129–4137。
- 原文归属与关联：前端账户观察；ACC-001–004/009/010 是事实主记录，COM-032 是 QSP 资金观察。
- 原文性质与限制：V1 明确显示真实账户、交易所许可、快照年龄、余额／受管要求／未分配额／短缺、基线与游标状态，标签区分 Exchange Balance、QSP Managed Requirement、QSP Portfolio Capital。外部订单／成交及孤儿 QSP 订单须高可见，不能仅写日志；不提供编辑余额、仓位量、Fill fee 或按交易所重设 QSP 资金的按钮。
- 证据：10B 已全文，14D 账户／对账上下文已关联；14B 总览已对照，14I 关联运行页面已查。讨论：未讨论。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §49–58/143–147，L1028–1151、L2196–2250。展示余额期望／观察／delta、外部manual order/fill及可检测转入转出分类；未绑定明确UNBOUND，保留观察时间／source／exchange identity，链接订单／成交／仓位／完整性／事故，绝不绑定当前Champion或按余额造仓。接受外部活动仅导航正式治理，不在账户页改真值。

### COM-052 发起并查看对账过程与差异证据

用途：手动请求核对后追踪实际进度、严重差异、已补事实和结果依据。

- V1 来源：[10B](../../../V1.0/QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md) §197/222/231–235/346，L3414–3423、L3824–3837、L3978–4066、L5024–5026。
- 原文归属与关联：前端对账查询／命令入口；ACC-005–008 定义运行与修复；COM-002/018/020 共用命令、同步与查询。
- 原文性质与限制：V1 明确可手动 StartAccountReconciliation，重复触发沿后端返回已有 run 或明确冲突；显示触发原因、阶段／状态、起止、按严重性分组的 finding、实际修复引用、源快照与结果 hash。对账中不显示已一致，完成也须显示时效；SSE 丢失后查询权威状态，不在前端猜 repair 成功或添加强制认领／手改真值操作。
- 证据：10B 已核实；运行控制台、Job／事故／完整性主点已对应，本组必要关联已核。讨论：未讨论。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §41–69/139–147/160–170/195–196/205–209/250–265/311–312，L905–1289、L2154–2250、L2375–2507、L2763–2788、L2869–2909、L3368–3516、L3986–4013。完整对账页分运行过程、各维度结果和freshness；MATCHED+STALE不能绿色，失败／不可判不等mismatch。展示balance/order/fill/fee/position derivation/external activity的expected/observed/delta与source time，finding各状态计数分开，不在浏览器算tolerance或插入缺Fill。历史有界游标，trigger/actor/job/window/hash可追。手动入口沿ACC-005已明确能力，exact account/reason/idempotency→durable job；返回请求已接受不称同步成功，同run不鼓励重复。GET只读持久事实、不probe交易所，UI不Repair All；后台正常事实补录和独立repair边界见ACC-008。MATCHED/MISMATCH等展示状态对10B正式CONSISTENT/INCONSISTENT需适配。

## 可信操作来源、凭据与时钟保护

### COM-053 从可信入口识别当前操作者

用途：使敏感个人操作有真实来源，避免请求自行伪装身份。

- V1 来源：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §10–17/23–25，L534–660、L754–806。
- 原文归属与关联：安全入口／common；COM-002 个人命令、COM-047 操作证据；多人治理排除见 COM-003。
- 原文性质与限制：原 V1 正式 production OIDC、DEV_STATIC 仅开发／测试并由启动配置校验隔离；稳定身份来自 issuer＋subject，不能信任请求头 X-User/X-Role/X-Actor-Type 或 body actorId，改显示名不改变历史来源。认证故障不能破坏持久 Live 控制、清限制或重写审计。此处保留可信个人操作来源能力；原多人 PrincipalAccount 管理／角色分工不自动纳入，个人本地是否需要 OIDC、用何种登录方式须后续讨论，不能因旧文将 local 视为 dev 就改变 DIR-001 定位。
- 证据：15M 所列正文已核实；15M 已全文对照，12A/B/M、完整交互和验收义务已对应本组必要关联。讨论：未讨论，未批准个人本地采用方案。

- 会话失效：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §295（L3795–3797）要求清除总览敏感数据并回登录入口；沿 COM-053 的个人认证方式待讨论，不继承多人角色平台。
- 12A关联：[12A](../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) §10–24/43–48/121–130/145–150/180–184/193–200/222–226，L420–657、L902–996、L2121–2239、L2422–2509、L2866–2946、L3055–3187、L3465–3542。12A正式认证层沿旧production OIDC、DEV_STATIC仅开发测试，production禁关闭security；稳定身份issuer+subject而非email，显示信息同步不改身份／历史，Suspended禁新特权、Disabled禁认证访问及旧session后续请求。Web推荐服务端session，HttpOnly/Secure/SameSite、cookie命令CSRF、CORS显式allowlist、可配idle timeout、me/logout与401/403区别；缓存失效不授未知旧权，敏感操作查当前权威。Assurance ELEVATED只是契约，MFA／reauth、bearer、独立M2M和离线break-glass为未来／非目标，不虚称已实现。IdP故障可使新登录失败而不停止已有Live／恢复，仍有效个人会话可正式禁Live；没有硬编码应急密码。DIR-001下个人本地是否采用外部OIDC和何种会话形式仍未讨论，不把local强制当dev。
- 12B关联：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §169–179/269–277，L2300–2425、L3489–3587。可信proxy才决定外部HTTPS／cookie语义，登录redirect只allowlisted relative路径，OIDC state/nonce保持，logout清本地session并按IdP能力处理。敏感操作re-auth/MFA仅预留ELEVATED policy hook，未实现不得标ELEVATED；Web输入／暴露控制见COM-186。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §18–29/173–178/184–189，L677–881、L2693–2762、L2842–2925。个人可查看安全的身份／会话元数据，issuer+subject不随email变；不显示token，会话撤销只在12A正式命令支持时可用，完整session管理套件为原非目标，不能由UI说明推定已有逐session管理员撤销能力。能力／身份变化或SSE断线重连后重新取权威session及capability，禁用陈旧敏感动作；提交后台仍再检查。
- 12M时间关联：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §248–250，L3430–3473。token expiry和证书有效期依赖wall clock，严重drift或集中not-yet-valid/expired应关联clock incident；不得由此忽略token/TLS校验。
- 14O共用交互补核：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §194–213/271–284，L2801–3021、L3732–3887。login/session/403/身份事件/唤醒后refresh capability，未知关键动作禁用；按钮HIDDEN/READ_ONLY/DISABLED_WITH_REASON/ENABLED是交互不是后端授权。已接纳workflow在session过期后可能继续，重新登录查原结果；撤权后继续/取消/再认证由后端语义决定，不由浏览器当作已取消。跨标签仅可选logout/session提示；组织角色管理继续按DIR-001排除。

### COM-054 限制 AI 与自动化可执行的敏感操作

用途：让人发起的后台任务仍保持自身边界，不继承无限操作权限。

- V1 来源：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §18–24/35–43/143，L665–788、L963–1111、L2571–2579。
- 原文归属与关联：跨模块自动来源与执行边界；COM-031 AI 建议、TRD-051/054/059 控制、POR-029 激活；RSH-028/029/033与EVL-005/007明确研究和生产边界。
- 原文性质与限制：V1 明确记录 initiator 与 effective actor，异步任务显式携带来源，委托有范围和期限且只取许可交集；人类发起不使自动化获得 Live enable。AI／研究自动化不做正式晋升批准／执行、启用／停用 Live、Guard 操作、风险政策激活、清限制、凭据更改或修复批准。SYSTEM 只做注册能力（如定时对账／扫描、刷新、启动 reset、收紧限制），不是通用超级用户；§143 明确允许注册 SYSTEM 安全动作阻断最终副作用。角色授权目录按 DIR-001 排除，保留个人确认与自动化边界；不把 AI 判断等同安全检测器。
- 证据：15M 所列正文已核实；15M 已全文对照，12A/B/M、完整交互和验收义务已对应本组必要关联。讨论：未讨论，未批准个人本地采用方案。

- 12H 补核：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §152–160/216–219/241–245（L2365–2497、L3204–3270、L3560–3614）任务记录 requestedBy，实际执行受注册 SYSTEM 能力上限约束，不继承 Human 请求者权限。AI 只能看研究任务／建议重跑，不能管理生产关键池、取消恢复任务、激活生产调度或生成 Live Job；专门 producer 调用原模块公共契约，不能从通用 context 获得 SQL／shell 或越模块内部写入口。旧多角色目录排除，自动来源边界保留。

- 12J 补核：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §235–239/351–354（L3474–3558、L5009–5051）生产 DB maintenance／capacity policy 需 Human；AI 可总结慢查询和建议索引候选，不能执行 SQL/DDL、改生产池大小或 PostgreSQL 配置。SYSTEM collector 只采集／生成快照预测／检测压力、发事实，不拥有 DDL；旧多人分权仍排除，个人与自动来源边界保留。
- 14H关联：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §3–4/9–10/168–170/212–213，L250–415、L522–564、L2391–2420、L2941–2965。AI_SESSION保留initiator但不继承其生产权限，禁止交易／晋升／Guard／风险激活／清限制／密钥／任意SQL-shell-code-deploy与无界研究；工具调用可核查见COM-162，旧多人角色目录排除。
- 12A关联：[12A](../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) §25–45/78–104/131–172/327–332，L658–955、L1410–1850、L2240–2782、L4224–4290。effectiveActor与initiator明确分开，HTTP与应用用例均核来源和能力，客户端X-Actor/Role/User及委托body不可信；委托只能内部创建，权限取delegator范围∩actor-type ceiling∩workflow profile，缺上下文／未知能力／无效主体／resolver失败拒绝。AI_SESSION与AUTOMATION不能审批或操作生产控制，包括Live disable；SYSTEM只注册的恢复／确定性任务，SERVICE未来显式read-only范围且无生产治理，ANONYMOUS无业务命令。异步持久携snapshot/ref与causation，ThreadLocal非恢复依据；纯SYSTEM恢复不依赖原人登录持续有效。12A ceiling示例AI仅research read/create、mutation propose、draft create，研究执行由AUTOMATION；与11E工具适配应按实际effective actor交集，不借工具名字扩大AI直接执行权。
- 12B关联：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §30–38/101–103/148–150/202–210，L650–784、L1531–1552、L2063–2092、L2714–2838。profile创建／轮换／暂停／撤销均Human，AI及研究自动化无secret-read／任意provider URL或凭据操作能力。adapter底层resolve可为SYSTEM/service-internal，但留causation而不冒充人读取；即便管理员也无明文read/write业务API。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §11–17/140–148/282–283，L557–676、L2230–2344、L4144–4166。界面明确发起来源、实际来源、有限委托及actor ceiling，不提供任意act-as或客户端actor选择。§17列AI_SESSION/AUTOMATION可有“明确设计的自动收紧安全动作”，与12A §98及15M禁止两类actor直接生产控制存在差异；本稿不据此授予Disable/Kill，确定性SYSTEM保护仍按正式规则区分。授权／批准／capability／成功是不同事实。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §82–83/222–225/314–318，L1584–1622、L3473–3530、L4728–4763。隔离CI SYSTEM_ACCEPTANCE_RUNNER可执行／收集／评价，仅预批准非生产目标无生产权限；Human管理验收政策/waiver，AI可总结失败／建议缺场景／草拟分析，不能改required目录、mark PASS、批准waiver或开生产。测试Human actor的模拟批准不构成真实生产授权，COM-003旧组织角色矩阵仍排除。
- 13B正式环境补核：[13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) §127–131/188–199/300–304/357–358，L1950–1999、L2631–2774、L3932–4004、L4550–4588。SYSTEM_ACCEPTANCE_RUNNER只在隔离环境bootstrap/reset/materialize/fault/teardown、生产零权限，manual destructive staging reset需明确Human/CI权限；组织测试角色矩阵按DIR-001排除，不取消个人认证及SYSTEM/AI来源边界测试。AI仅建议fixture/fault和分析故障，不改guard或关闭生产检测。内部专用credential、无browser CORS且不混/api/v1；QSP adapter只调用fake正常协议，harness独占control。
- 13C正式追溯补核：[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) §23/155–161/193–196/300，L593–616、L2311–2383、L2778–2843、L4305–4323。Human管理正式registry并批准允许的coverage例外，SYSTEM仅确定性算coverage/gap/impact、不能waive Q0，AI建议links/gaps/impact但不能mark covered/批准closure/waiver/改risk。traceability不下单/取消订单/改资金/风险/Champion/Live或mark scenario PASS；产品确认权不由工程ownerArea产生。
- 13D正式验证补核：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §187–198/284–291/318，L2803–2954、L3938–4038、L4364–4384。CI SYSTEM可create/execute/确定性evaluate/assemble draft，Human例外批准独立，AI仅总结／建议分类／草拟报告；无改PASS、不兼容证据选择、生产deploy/Live/Promotion/RiskPolicy权限。pack发布§188 Human-only与§291 policy可SYSTEM矛盾留COM-213，不因UIcapability给自动授权。
- 13E发布准备补核：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §21–26/34–42/98–109/160–167/219–225，L651–739、L830–950、L1692–1862、L2545–2714、L3528–3646。SYSTEM只算criteria/检测STALE/生成draft manifest与报告，AI只总结/草拟notes/建议runbook，不accept risk/approve exit/handoff/signoff/deploy/Live/Guard。Human exact hash/revision确认不赋予来源代理权限；多人角色签字矩阵已排除，个人需要几次不可分或独立确认尚待讨论，不能由建树自动增加审批负担。

### COM-055 维护凭据用途、环境与有效性状态

用途：知道账户或服务凭据是否可解析、环境匹配、认证有效，以及此刻可用于什么。

- V1 来源：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §47–71，L1164–1476。
- 原文归属与关联：基础凭据／安全；COM-045 秘密隔离、ACC-001/003/011 账户，TRD-042 发送前核验。
- 原文性质与限制：V1 明确业务持有 SecretRef／CredentialProfileRef；凭据元数据有类型、能力、环境、活动版本、状态和 hash。DRAFT 不可用于认证调用，ACTIVE 也不等于业务许可／Live READY；SUSPENDED 阻新认证操作，REVOKED 永久禁止 QSP 再用，FAILED 不自动恢复。健康记录解析、格式、可用的远端认证／观察许可、观察时间与有效期，不暴露秘密；填写 ORDER_SUBMIT 元数据不证明交易所已授权。TESTNET/LIVE 凭据不能混用，账户仅关联 profile；旧 M10 只读调用限制是实施阶段边界，不取消已有后续真实执行能力。
- 证据：15M 所列正文已核实；15M 已全文对照，12A/B/M、完整交互和验收义务已对应本组必要关联。讨论：未讨论，未批准个人本地采用方案。

- 失效补核：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §277/316（L4393–4395、L5205）要求重启保留 SUSPENDED／REVOKED 等状态，缺失／无效秘密不回退默认值；只查元数据不能变更或显示 secret。
- 12B关联：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §44–64/85–95/117–120/200–206/215–216/230–238/279–281，L838–1088、L1322–1458、L1689–1732、L2682–2780、L2875–2900、L3051–3149、L3600–3625。正式profile由Human创建元数据，DRAFT/ACTIVE/ROTATING/SUSPENDED/REVOKED/FAILED，health独立UNKNOWN/HEALTHY/DEGRADED/UNHEALTHY及观察时间、原因和可得expiry；ACTIVE仍须账户／环境／capability匹配及全部业务gate。健康可以有界signed account/time/远端权限或model-list验证，不能下单或默认昂贵推理；远端不支持权限核验只记configured expectation，不假称已证实。缺值／空值／非法provider拒绝，失败不默认换其他profile／账户；健康降级由正式Live规则判影响。UI只看元数据、健康／版本／rotation，默认隐藏完整locator、rawproviderresponse和秘密，旧SYSTEM_ADMIN分工不继承。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §75–92/105–109/155–156/201–205，L1444–1672、L1787–1839、L2442–2470、L3093–3163。凭据页只展示profile/ref元数据及明确环境、账户、用途、允许能力、过期来源和实际依赖；验证是请求后端健康检查，不是浏览器测试秘密。原UI ACTIVE/ROTATION_DUE/EXPIRED/REVOKED/INVALID/UNKNOWN与12B正式六态、VALID/INVALID/NOT_VALIDATED/INDETERMINATE与health四态均需显式适配，不丢DRAFT/ROTATING/SUSPENDED/FAILED；EXTERNAL_PROVIDER也只是EXTERNAL_SECRET_STORE显示别名。withdrawal非需要时的禁止／finding提示以实际支持的权限证据与policy为准，不推定所有交易所可查询权限或实际发提现测试。

### COM-056 验证后更换凭据并显式停用或撤销

用途：更换密钥时保持使用版本明确，避免无效新凭据悄然生效或旧密钥仍被误用。

- V1 来源：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §55–60/72–75，L1288–1335、L1480–1527。
- 原文归属与关联：基础凭据操作；COM-055 状态／健康、COM-047 不可变来源记录。
- 原文性质与限制：V1 明确轮换、暂停、撤销仅限可信人类操作；ACTIVE(old)→ROTATING，先验证新值的解析／格式／环境账户和可支持的远端认证，再短事务切换活动元数据、失效缓存，ACTIVE(new) 后记录外部旧凭据撤销确认。远端验证不在长数据库事务中；QSP REVOKED 与交易所端真正撤销需区分，不能假称 QSP 标记完成就已远端吊销。秘密值管理与提供方式见 COM-045，12B已补完整轮换阶段，激活后Abort／外部撤销衔接仍未完整，不补造。
- 证据：15M 所列正文已核实；15M 已全文对照，12A/B/M、完整交互和验收义务已对应本组必要关联。讨论：未讨论，未批准个人本地采用方案。
- 12B关联：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §96–120/207–238/403–407/415–417，L1459–1732、L2781–3149、L4459–4517、L4886–4935。轮换分Begin/Validate/Activate/Complete/Abort，STARTED/VALIDATING/READY_TO_ACTIVATE/ACTIVATED/COMPLETED/ABORTED/FAILED；同profile一个active rotation，验证新Ref可解析／格式／可支持的远端auth／环境账户／capability后原子切活动版本并失效cache，网络验证不放长DB事务。终端激活／完成事实不可重写。旧provider撤销由个人／provider完成，QSP可记checklist/status，未经明确远端成功不声称已撤销；已发出的in-flight请求不能保证撤回，继续准确审计／恢复。泄漏时先QSP暂停撤销、外部撤销轮换、invalidate、验证新健康、核暴露范围再明确恢复就绪，不能只删日志继续；不自动轮换不支持provider。Abort命令已列，但ACTIVATED以后回退旧版本／外部已撤销时Abort精确前提未完整定义，保留契约缺口。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §93–104/202–206/287–288，L1673–1786、L3111–3179、L4203–4227。外部先准备SecretRef，个人请求验证／轮换／撤销；轮换不启Live，旧secret实际撤销仍需外部provider。撤销确认显示环境／账户／用途／依赖及当前Live与readiness影响，不偷偷组合Revoke+DisableLive或cancel-all／清仓；当前阻断由backend重新判定。无SecretLease管理UI。

### COM-057 限制诊断信息暴露并验证外部安全连接

用途：在连接服务与排查问题时保护实际凭据和敏感运行信息。

- V1 来源：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §76–78，L1531–1583。
- 原文归属与关联：基础安全／诊断；COM-045 统一脱敏、COM-053 可信入口，诊断按COM-046/222，暴露面COM-186/187。
- 原文性质与限制：V1 明确统一脱敏覆盖 HTTP 认证／Cookie、密钥／敏感参数、凭据异常、客户端日志与配置转储。原 production 不公开 env、原始敏感 configprops、heap dump 或不受控 thread dump，详细 health 需访问保护；outbound HTTPS/WSS 校验证书及主机名，连接／读取超时有界，不设置 trustAll 或关 hostname verification。作为共性保护记录，不把每个端点／配置项拆为用户功能；12B已对应COM-186–189，个人本地实际部署暴露面仍待方案讨论。
- 证据：15M 所列正文已核实；15M 已全文对照，12A/B/M、完整交互和验收义务已对应本组必要关联。讨论：未讨论，未批准个人本地采用方案。

- 入口保护关联：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §315（L5162–5173）测试要求还覆盖会话／CSRF、生产 CORS 白名单、安全头及依部署模式设置 Secure／HttpOnly／SameSite Cookie；错误无秘密，认证授权拒绝与业务拒绝分开。作为原文保护要求提取，未声称测试已运行，12B有原配置边界，具体个人部署方式仍待讨论。

- 总览暴露面：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §296–298/410–417（L3801–3828、L5104–5188）只保留安全 profile 身份，不返回秘密引用值、过量凭据元数据、原始 AI 提示／敏感审计报文；错误给稳定原因和关联 ID，不给堆栈。生产缓存策略服从 12B，重载不能沿用旧安全状态，具体本地部署采用方式仍待讨论。

- 14L 安全补核：数据页不暴露 shell／SQL／DB 超级凭据／备份密钥／秘密库材料，V1 无生产 DB backup 浏览器下载；原始个人数据非默认展示。归档受控下载是原条件性、非核心项，见 COM-130；不等同 COM-135 有明确范围的隐私导出。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §237–239，L3767–3811。
- 14H关联：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §138–145/233–248/260–263，L2080–2172、L3210–3359、L3469–3528。研究输入最小化且无秘密，界面和analytics不泄露raw prompts/response；safe markdown禁raw HTML/iframe，日志低基数，tool输入只safe summaries/hashes/refs；未来debug也须sanitized，未继承多人debug角色。
- 14E关联：[14E](../../../V1.0/QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md) §363–369，L4506–4572。页面不显示secret/signature/token/DBcredential，raw exchange payload默认不展示，不console打印完整账户／对账数据；V1不提供raw account reconciliation dump，copy仅安全IDs/hash/reason/ref。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §227–230，L3332–3384。界面无shell/SSH/rawSQL/Docker/kubectl/Flywayrepair/Actuatorenv/RedisCONFIG或environmentdump；敏感值redacted／存在性，内部artifact下载走受控端点，不泄存储凭据。
- 12A关联：[12A](../../../V1.0/QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md) §109–110/120–125/177–180/198–200/217–221，L1919–1945、L2111–2181、L2827–2892、L3131–3187、L3383–3464。身份资料最小化，可存principalKeyHash，审计／事件／前端me不带token/cookie/password/APIkey或全claims；服务器默认不长期持久OIDC tokens。403只给必要reason，不泄全内部安全策略；日志默认不打完整email，metrics不带actor/subject/email/correlation等高基数标识。
- 12B关联：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §75–79/121–156/200–201/208–217/253–277/282–289/402/415–417，L1191–1261、L1733–2172、L2682–2713、L2799–2906、L3321–3587、L3626–3733、L4434–4458、L4886–4935。统一secret-aware保护headers/query/exception/toString/log/audit/event/metric/trace/DTO/AI/context/memory，默认完整REDACTED不露真secret尾数；非secret identifier可mask。禁止credential-bearing full wire/body及原始signed query/JDBCURL/环境dump；安全错误只code/message/correlation，客户端无stack，服务端exception也不能嵌密钥。浏览器无secret/localStorage token，AI Markdown禁任意HTML/script、外链防opener，原始研究prompt日志另按11A。repo scan/.gitignore/placeholder、跨全链路sentinel测试是防泄验证支撑，redactor与pattern scan不保证找到所有secret，首要不把值交给logger。本轮未跑测试；泄漏事故只记profile与受影响面，实际撤销见COM-056。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §8–10/75–80/121–126/173–182/250–251，L493–556、L1444–1523、L2003–2063、L2693–2822、L3694–3730。所有UI/DTO/浏览器状态/URL/剪贴板/日志/导出无SecretMaterial；复制仅安全IDs、允许的masked Ref或hash。§8–10及12B不收原始秘密的明确边界不因其他“若严格需要”的笼统描述放宽；provider故障无明文应急兜底。错误不泄身份存在性，AI Markdown仍清理不可信内容。
- 12I接口关联：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §55–65/190–192/215–220/259–269/281–283/337–344，L1066–1245、L2918–2950、L3176–3253、L3747–3891、L4048–4092、L4733–4832。错误／审计／snapshot／SSE只安全摘要、hash/ref，无stack/SQL/signedURL/token/secret或完整个人body，documentationRef仅安全相对标识；query日志allowlist脱敏，幂等key仅hash前缀。§283提出未来rotation的dedicated secret channel，与12B/14K当前UI/API不收明文的规则边界需区分：它不授权本轮增加明文凭据入口，未来通道契约尚缺。
- 14M验收界面关联：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §7/147–148/220–224，L466–488、L2464–2485、L3434–3477。证据仅安全metadata与有界excerpt，HTML/Markdown清理，禁止Secret/生产token/Auth/raw env；下载受控且hash核验，浏览器不持storage credential。无任意shell/test editor，安全下载不意味着正式证据内容可编辑。
- 14O共用交互补核：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §152–158/239–248/308–312/374，L2281–2363、L3290–3461、L4110–4162、L5509–5721。业务draft默认memory，sessionStorage只无害偏好/筛选，localStorage不存金融快照/权限/秘密/token/敏感凭据meta/生产命令状态。安全copy仅code/request/command ref，无raw response/stack/SQL；telemetry route/op/code/latency/连接状态不带敏感完整请求或高基数ID label。命令drawer §161另允许最小安全refs进sessionStorage，与§155/374偏好allowlist的例外边界须明确，不能存权威状态或URL key。跨刷新UNKNOWN且尚未收到ref时如何保留/找回原key，原文未完整说明，见COM-243/193。
- 14P呈现规则补核：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §258/300–303，L3441–3451、L3909–3950。组件不接受raw unsafe HTML/随意状态色；凭据仍metadata-only，REDACTED明确显示不装空，禁止copy redacted值，不增加SecretMaterial输入。
- 14Q前端运行补核：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §48–61/124–128/209–212/235–245/309–315，L980–1130、L1881–1928、L2796–2848、L3122–3248、L3929–4011。production .map默认不公开，可受控保存hidden/private source map与release/access/retention；report不含source或CI绝对路径。无任意runtime CDN JS/remote code/plugin/eval，CSP约束、system font优先、icons bundle；polyfill只明确有界capability且进lock/SBOM/report，非任意旧浏览器包。安全诊断copy build/browser/API/generation/ref不导出history/token/localStorage/full browser dump；logout清stores/businessdata/SSE/commandactivity投影。

### COM-058 观察时钟偏移、跳变与健康并限制不安全执行

用途：发现时间证据失效会影响数据新鲜度或交易请求时，给出可追踪的限制依据。

- V1 来源：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §149–167，L2668–2907。
- 原文归属与关联：基础 time／clock；COM-044 交易所签名时间，TRD-052/054 限制／恢复，ACC-012 就绪。
- 原文性质与限制：V1 明确业务通过 QspClock 使用 UTC，与受控 monotonic 基础抽象分开；观察系统、交易所和数据库时间，NTP 元数据可选，考虑往返时延／不确定性。ClockHealth 分 UNKNOWN/HEALTHY/WARNING/UNSAFE/STALE，版本化阈值、样本年龄、往返约束、跳变与恢复稳定期，不硬编码。对比墙钟与单调流逝检测正负跳变，旧健康即失效，缺样本不假健康。UNSAFE 至少阻新 entry，严重签名安全问题可更强暂停；可安全构造请求的退出按实际能力判断，不自动 SELL。健康恢复仅标原因恢复，不自动 ReArm；只读有界采样，timestamp error 不盲重发交易。
- 证据：15M 所列正文已核实；15M 已全文对照，12A/B/M、完整交互和验收义务已对应本组必要关联。讨论：未讨论，未批准个人本地采用方案。

- 采样入口：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §292（L4688–4700）列出时钟观察与手动 sample；采样仍只读、有界，不能借此清运行限制。

- 执行关联：[15N](../../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §60–64/297（L1355–1442、L5174–5198）明确签名偏移须有界、显式且可观察，recvWindow 不因失败持续扩大；协议约束不另创业务时钟或竞争健康阈值。timestamp 错误能否确定拒绝仍依发送证据，不盲重提订单。
- 12M时间关联：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §44–69/121–170/177–187/212–226/233–236/260–263/290–291/297–299，L862–1192、L1874–2521、L2597–2754、L3022–3192、L3254–3300、L3583–3646、L4260–4288、L4358–4399。全文补核：交易所／DB多次有界样本含offset估计、RTT／uncertainty和年龄，host NTP观察可选，host synced不能投票抵消关键source UNSAFE；样本过期STALE、不足UNKNOWN，DEGRADED evidence不新增第六健康enum。跳变用wall增量与monotonic流逝差，长GC不必是跳变；暂停恢复／新进程／部署／DR后重新采样，历史snapshot不当当前健康。周期与手动采样走READ_ONLY OPERATIONAL job、有界频率／retry，不阻core线程，不自动restart或改OS/NTP。WARNING是否阻entry按exchange容差policy，UNSAFE阻entry，签名不安全可HALT，安全exit仍由10C/D判断，不造SELL、不自动ReArm。显示来源／offset／年龄／RTT／跳变和UTC，非只NTP OK；重要转态／unsafe／incident／验收证据持久，raw samples按12F保留。host可选与§187 DR要求fresh host/exchange/database的适用性须明确，不能凭缺可选host一概拒绝或省略必需检查。政策调整主记录见COM-191。
- 14N平台界面补核：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §12–40/157–166/235–239，L611–985、L2549–2691、L3560–3618。界面显式12M为权威，但列SAFE/DEGRADED/UNSAFE/UNKNOWN/STALE，12M §57正式为UNKNOWN/HEALTHY/WARNING/UNSAFE/STALE，SAFE与DEGRADED均需显示适配，不能把WARNING简写为新域状态WARN。offset正值是source领先local，年龄/RTT/jitter/健康来自backend及实际policy，缺exchange样本UNKNOWN而非零；browser时间只显示/提示本机漂移，不直连Binance、不设置OS/NTP、不Mark Safe。每次重启processGeneration新样本，图表分代断开，旧SAFE不可续用；unsafe仅依后台风险限制，不forced SELL或自动ReArm。

## 事实完整性检查与修复验证

### COM-059 检查跨模块事实是否一致

用途：在启动、运行或指定范围复核时，发现资金、仓位、订单和风险事实违反已定义的不变量。

- V1 来源：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §209–219/225–227，L3406–3544、L3626–3692。
- 原文归属与关联：基础 operational integrity；portfolio、trading、account 保持各自真值，COM-048 显示，TRD-052 消费限制依据；12O 规则补核见本点后文及 COM-141/142。
- 原文性质与限制：V1 明确版本化规则目录、适用范围／必需来源、严重性与规则 hash；在线轻量／定向、启动、投产证据兼容与修复验证扫描有界，不全表锁住 Live／Recovery。结果 PASS/FAIL/INDETERMINATE，缺必需来源不能 PASS；只有真正无适用实体才能记不适用。跨来源记录修订向量与事务／有界修订快照语义，变化超容忍为 INDETERMINATE，不假装全局原子快照。CRITICAL 或政策指定的阻断不确定性阻新 entry 并产生限制原因；扫描只读，不能造 Fill、关仓、改资金／预留、激活政策或启用 Live。旧 OFFLINE_DEEP 在 M10 可仅框架是实施范围，12O 已补完整深扫描述，未作产品延期决定；规则分类／字段不逐一建功能。
- 证据：15M 已全文，初始规则对应已有资金／交易／风险主编号；12O 已全文补核，本组业务／界面／安全关联已核，全局结果见[INVENTORY](INVENTORY.md)。讨论：未讨论。

- 12O 全文补核：ONLINE_LIGHT／TARGETED、OFFLINE_DEEP、STARTUP_GUARD、PRODUCTION_ACCEPTANCE 和 REPAIR_VERIFICATION 都按固定 scope／规则版本／来源修订向量评价；深扫分批、游标 checkpoint 可续，未覆盖全部必需分区必须 INDETERMINATE，取消不改变业务事实。Scan 的 PASS/WARNING/FAIL/INDETERMINATE 与单条 observation PASS/FAIL/INDETERMINATE 分开，当前总览 HEALTHY/DEGRADED/UNSAFE/INDETERMINATE 还受 validUntil 限制。活跃数据修订跨越容忍度不能假装全局一致；对活跃尾部定向查，不用数小时全库事务。资金三桶／成本／权益／PnL、数量／费用／预留、日预算／HWM、意图／订单／Fill、幂等／任务／审计、归档／删除标记、版本／研究来源、产物／配置与时钟证据都引用各主领域的不变量，字段和示例 FIN/TRD/RSK 编码不成为本功能树新点。UNKNOWN 不是损坏、有效 dust 不是错误，CLOSED 仍剩数量才异常；同一入站事件被幂等忽略不等于重复经济效果。Exchange 余额不能直接等于受管仓位，缺真实 Fill 交正式对账，不能用累计字段合成。研究 FAIL 不等于腐坏，Job SUCCEEDED 只证明该任务职责的结果引用存在。 来源：[12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) §19–43/53–104/109–117/154–160/195–200/213–227/241–251/318–325，L580–924、L1068–1967、L2029–2145、L2660–2738、L3223–3323、L3502–3692、L3883–4032、L4781–4866。

- 14L 扫描界面补核：展示关键 finding、各域覆盖、近期轻量／深扫及最近可证明干净点，不以 96/100 总分掩盖 critical。§14 的 HEALTHY/DEGRADED/CRITICAL/UNKNOWN/STALE 是界面建议，12O 正式 snapshot 为 HEALTHY/DEGRADED/UNSAFE/INDETERMINATE＋有效期；§18 ONLINE/DEEP 是界面分组，不能取代 12O 六类 scan。§23 QUEUED/RUNNING/COMPLETED/FAILED 等运行标签与 12O scan PASS/WARNING/FAIL/INDETERMINATE 需分离映射，COMPLETED 不等于检查通过；具体适配仍未定义。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §12–25/40–43/213–214，L734–935、L1166–1206、L3407–3427。

### COM-060 调查并复核完整性异常

用途：依据观察值、预期值与来源解释差异，区分待处理、条件恢复、误报和已验证解决。

- V1 来源：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §220–224/230/292，L3548–3621、L3715–3723、L4688–4700。
- 原文归属与关联：基础 integrity finding 与查询／定向扫描；COM-059 检查、COM-047 操作证据、COM-002 明确命令。
- 原文性质与限制：V1 明确保存规则版本、范围、严重性、预期／观察证据、发现／最近观察和出现次数，保留稳定 hash。OPEN、ACKNOWLEDGED、修复提出／批准／进行中、RECOVERED、RESOLVED、FALSE_POSITIVE、INDETERMINATE 不混同；RESOLVED 须验证复扫 PASS，误报需人、原因、证据和规则版本，AI 不自动判误报。条件消失不清已锁定运行限制；目录、扫描、发现查询及定向启动不是随意改状态接口。12O 去重／episode 与修复审批见后文及 COM-143。
- 证据：15M 已核实，12O/14L完整基础规范及界面已关联，具体状态适配差异留本点。讨论：未讨论。

- 12O 补核：同规则／范围／root identity 的当前问题累加 occurrence，恢复后再出现建新 episode，保留首次证据和后续 observation，不覆盖历史。详情区别 observed／expected／delta／authority／repairability／safety impact；证据大内容用引用、列表游标分页，不复制第二套权威业务库。ACK 不解决问题，RECOVERED 表示条件消失但尚待收口，RESOLVED 仍须复扫 PASS。误报仅 Human 用证据证明不适用／模型例外／判断错误，不能因不想处理而忽略；不支持 ignore forever，长期误报应新规则版本／scope。异常与修复证据按 12F 治理保留，critical 金融证据更长。 来源：[12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) §14–18/44–46/161–168/185–194/238–240/257–260/309–311，L506–579、L925–981、L2739–2842、L3095–3222、L3841–3882、L4096–4145、L4678–4709。

- 14L finding 补核：typed 脱敏事实／预期／来源、关联恢复／事故／限制／修复和复扫历史，前端不判 repairability。§27 INVESTIGATING/RECOVERY_IN_PROGRESS/REPAIR_PLANNED/VERIFICATION_REQUIRED/ACCEPTED_EXCEPTION 与 12O §14 正式状态不一致；§29 RECOVERABLE_FROM_AUTHORITY/DETERMINISTIC_RECOMPUTE/TYPED_REPAIR_ALLOWED/HUMAN_INVESTIGATION_REQUIRED/UNKNOWN 也不是 12O §47 原枚举，映射待定，不替换后端。非关键异常限时接受单列 COM-144，不伪装 FALSE_POSITIVE 或已恢复。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §26–43/53–54/201，L936–1206、L1322–1344、L3195–3207。

### COM-061 将完整性问题交给原职责修复并复扫验证

用途：找回真实缺失事实或重建派生结果后，证明异常已解决，避免检查器自行改账。

- V1 来源：[15M](../../../V1.0/QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md) §222–230/340，L3589–3723、L5670–5692。
- 原文归属与关联：integrity 记录修复能力与验证；account ACC-008、trading TRD-021/022 执行原有事实恢复，TRD-054 单独管 ReArm。
- 原文性质与限制：V1 区分不可修复、派生状态重建、权威来源恢复、领域命令修复及人工调查。缺失交易所事实交给对账／订单恢复，派生投影可经有类型 rebuild 用例重建；不授权扫描器直接补造 Fill、释放预留或改经济事实。执行修复不等于异常解决，复扫验证通过后按 finding 流程收口，也不自动 ReArm。§340 是旧测试演示，不是本轮已执行修复；12O 方案／审批／部分执行见本点后文与 COM-143。
- 证据：15M 正文已核实，12O 已全文补核，14L 已补界面，具体状态适配仍有原文设计缺口；不臆造命令或修复成功。讨论：未讨论。

- 12O 补核：COM-143 保存与批准 exact plan，执行调用原模块 typed use case。权威事实缺失先对账／订单恢复，派生 projection 可重建；权威 Portfolio aggregate 不能通用覆盖，只能本领域 correction，历史更正是原未来能力，需追加来源记录。确证全部相关生命周期终态且无 ambiguity 才能释放 stale reservation，不能按 age 判 orphan，UNKNOWN 仍有合法 owner。多步骤逐动作持久结果，崩溃／取消不假装回滚已提交动作，FAILED/INDETERMINATE 后重新扫描；安全派生重建可有界幂等重试，触发对账保持同 request identity，无 generic 外部副作用重试。SUCCEEDED 仅指动作执行完成，原范围＋依赖规则复扫才证明恢复。无直接下单／撤单／改账 SQL 接口；紧急 DBA 手术属于另行事故／变更／备份／Human 审查的外部流程，不是本轮或普通维护授权。生产修复批准及金融权威修复执行 Human-only；§263 对 approve/execute 又列 Human permission，非金融自动执行范围需正式权限注册说明，不推定 SYSTEM 有执行权。 来源：[12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) §47–52/120–136/169–180/201–208/228–237/263–269/275–279，L982–1067、L2187–2439、L2843–3029、L3324–3443、L3693–3840、L4162–4243、L4307–4367。

- 14L 修复界面补核：只从后端支持的 RepairTemplate 建计划，重算／派生重建、补投缺失持久工作、重新关联已有权威和 typed correction 不代表任意写账。14L §45 的类型标签与 12O §120 正式动作需适配，关联权威不等于认领外部孤儿。展示执行完成＋verification PASS，不能仅按 HTTP 200 标成功；12O execution SUCCEEDED 仍只代表动作完成，finding 收口另有验证。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §31–36/44–52/240–246/289–290，L1024–1125、L1207–1321、L3812–3931、L4474–4502。

## 受控执行验证

### COM-062 按有界计划验证测试网交易并保留证据

用途：在隔离测试环境证明真实交易链、对账与恢复能正确衔接，并清楚知道哪些验证没有执行。

- V1 来源：[15N](../../../V1.0/QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md) §241–269/282/312/322–324/334，L4186–4671、L4913–4950、L5541–5547、L5675–5723、L5888–5906。
- 原文归属与关联：共性验收支撑；trading／portfolio／account 保留正常执行与账务权威，TRD-059 为最终屏障；10F/12P/15S投产与13A/B隔离验收已对应，相关查看沿COM-167–185/194–209，不是新增业务模块。
- 原文性质与限制：V1 明确专用 TESTNET profile、账户、凭据及非生产 Guard 授权，显式 opt-in；缺配置不默认开启，生产凭据不得用于 CI。验证计划绑定源码／产物／配置、账户、品种、有界小预算、风险政策、策略或验收 fixture 来源、期限和中止条件，不硬编码金额。真实 round trip 经正常准入请求买入形成 QSP Position，再针对该仓位卖出；核验实际 Fill／commission、预留、PnL、账户对账、通道和重启／重连，残余 dust 如实保留，盈利不是通过条件。fixture 或截图不能冒充完整往返证据。
- 验证与限制：无法稳定在 Testnet 制造的超时、崩溃、乱序、重复和取消竞态由隔离假交易所／故障注入补证，不能用 smoke 成功代替；这些是同能力验证支撑，不每个测试另立功能。UNKNOWN、环境错配、对账／时钟／风险／完整性异常等按计划中止并收紧能力，不盲撤单、清仓或伪造终态。结果记录 PASS/FAIL/NOT RUN，未运行不得假通过，是否接受缺项由实际验收者决定；不自动 arm／enable production，也不是生产投产批准。
- 证据：15N 全文已核实，生产验收、配置、安全和完整交互本组必要关联已核；本轮仅提取，没有连接交易所、执行测试或批准测试网运行。讨论：未讨论。

## 跨模块总览与问题导航

### COM-063 查看跨模块运行总览与各项来源时效

用途：进入 QSP 时确认环境、运行状态及各模块最新已知事实，并进入对应详情继续查看。

- V1 来源：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §1–7/14–44/61–86/156–177/178–215/321–334/384–419/463，L39–374、L462–810、L1050–1427、L2177–2456、L2461–2872、L4082–4235、L4855–5208、L6289–6477。
- 原文归属与关联：只读前端／跨模块组合，无新增 dashboard 业务模块；业务卡片引用 COM-004–007/028–029/032–040/046/048–049/051–052/058–061 和原业务权威。
- 原文性质与限制：V1 明确环境／账户／品种范围，默认所有活动品种，周期来自策略或配置，不写死 BTC／15m。总览使用各模块公开只读结果；按分区保存 asOf、修订、新鲜度、不可用和不确定性，不声称全局事务快照，不计算 PnL／风险／就绪或推断成交。展示矩阵保留领域状态，不用一个健康分数覆盖未知源；后台健康不证明交易就绪。平台区分应用、数据库权威与可重建缓存、Live／恢复／研究队列、监控盲点、配置漂移、备份演练和容量；发布区分候选、实际部署、验收、就绪、批准与启用。这里只提取观察入口，操作流程和基础来源均引用本稿各专项主点。
- 读取与刷新：查询有界、按分区超时，不全历史扫描／跨模块大事务或因打开首页直接探测交易所／AI／认证服务；已有后台观察供读。页面与刷新均不触发交易、对账、恢复、Job 重试或治理命令，具体只读同步／失败／精度／帮助复用 COM-018/019/022/024；安全摘要不得被长缓存盖住，快照 hash 仅作观察证据。Dashboard 自身失败不自动停交易，真正监控盲点限制须由运行权威判定；普通查看不制造每次刷新的业务审计。
- 原文范围：可选短缓存、分卡刷新、趋势图保持可选；§5 不含自定义搭建、拖拽／widget 市场、预测异常评分、完整研究／Grafana 替代、首页买卖或一键投产。§304 的未来紧急限制入口需另行设计，当前只跳详情；以上均为原文范围记录，没有新的保留／取消／延期决定。角色权限部分按 COM-003 已排除。
- 证据：14B 全文已核实，12/13平台与验收及其完整界面已对应主点；本组只核总览关联，不替各专项宣布整组完成。讨论：未讨论。

### COM-064 从待处理事项定位异常并进入原职责页面

用途：优先看见需要查看或处理的异常，携带对象与证据进入正确页面，避免遗漏未知订单等问题。

- V1 来源：[14B](../../../V1.0/QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md) §45–60/97–105/175–177/240–243/299–320/325–326，L814–1046、L1539–1625、L2428–2456、L3176–3211、L3832–4078、L4120–4142。
- 原文归属与关联：跨模块 attention 投影／导航；COM-063 总览，订单恢复／事故／完整性等仍由原业务或基础专项处理，不新建第二套告警或事故状态机。
- 原文性质与限制：V1 明确 UNKNOWN Order、限制、行情／通道／对账、时钟、完整性、风险、平台／配置／备份／监控盲点与生产就绪等来源事项；每项带稳定对象键、来源／修订／时间、原因、严重性和正式详情链接。同一根因避免同义重复，确为不同待处理动作才分项。优先来源严重性，可按 CRITICAL→UNKNOWN→HIGH→WARNING→INFO、同级最早未解决排序，这是展示顺序。数量有界并可看更多，重要计数仍可见；生产 Live ENABLED 可作为持续醒目提示，不当故障。研究失败通常不占最高区，影响生产平台时另判。
- 操作限制：高危事项不在浏览器本地 dismiss，ACK 进入源页面，不发明首页 ACK／隐藏表；无事项只表示已监控源当前无事项，不表示允许交易。缺／未知来源不能被正常关联状态压掉，监控盲点时零事故不当健康。§51 Guard DISARMED＋Live ENABLED 的严重性示例明确以“架构判定不安全”为条件；DISARMED 显示适配 TRD-059 canonical BLOCKED，不能凭总览例子裁决全部控制组合非法。
- 证据：14B 正文已核实；14I 运行页面已对应 COM-065–079；12D 源告警／事故已核对，12O完整性与12P就绪／上线已对应COM-059/141–145/177–185。讨论：未讨论。
- 14O共用交互补核：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §163–170，L2411–2532。原文可选NotificationCenter聚合短暂产品通知，仍不是Incident/Alert或持久业务结果authority；是否和已有attention/drawer合并显示留讨论，不新建第二套事故处理状态。critical结果必须留源页面，toast不能替代。

## 运行观测、事故响应与后台工作台

### COM-065 查看可靠性指标与服务目标

用途：分清进程存活、应用就绪、Live 就绪，以及哪些可靠性指标偏离服务目标。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §9–28，L497–763。
- 原文归属与关联：跨模块 observability；COM-046/048 的健康和 Live 观察、COM-063 总览继续复用，不将监控指标当安全事实。
- 原文性质与限制：V1 明确显示 SLI 的定义／版本／窗口／状态与 SLO 目标、当前值和 error budget，注明来源、修订、asOf 与 UNKNOWN／STALE。可靠性 SLO 不含 PnL、胜率或收益率，error budget 不是资金或风险额度。SLI/SLO 由后端正式来源计算，浏览器不写 PromQL、不持有外部监控凭据；日志／trace 仅安全有界摘要及链接。12D 正式目录、计算与告警政策见下述补核。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §13–19/50/53–55/65/73–80/83（L457–702、L1640–1661、L1717–1773、L2095–2119、L2265–2569、L2612–2626）正式定义版本化 SLI/SLO 及历史评估；PASS/WARNING/BREACH/INDETERMINATE，数据缺失或低样本不能 PASS。正常 HOLD／资金不足／仓位限额／盈利门槛和普通 4xx／幂等冲突不混入系统 error rate，负延迟标 INVALID/CLOCK_SKEW 而不截成零；零分母用有类型结果，非 JSON NaN。私有流新鲜度结合心跳，不能低流量误判；对账取最新 CONSISTENT、风险取最新 READY。error budget／burn rate 只测量报告告警，不自行阻断发布、启停 Live 或改风险。可观察事故发现／接手／恢复时长及复盘过期，样本不足明确标注，不做人事排名；定义变更见 COM-080。

### COM-066 查看告警条件及事故关联

用途：查明告警正在发生、已恢复还是仅被确认或静音，并进入实际关联事故。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §29–34/41–42，L767–854、L937–959。
- 原文归属与关联：跨模块告警观察；COM-064 只是总览入口，本点维护告警详情；COM-069 维护事故详情。
- 原文性质与限制：V1 明确列表／详情／规则／严重性／来源证据／SLI-SLO／政策／时间线和 Runbook 关联。告警 FIRING 不等于已收紧运行，RECOVERED 不等于事故 RESOLVED；前端不按自创条件生成事故。ACK／Silence 的显示不得抹掉底层条件；14I 状态与 12D 正式模型的核对见下。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §20–25（L706–899）确认 14I 的六种告警状态与正式模型一致；同 dedupKey 仅一项活动告警，保留规则版本及证据。缺失数据政策显式区分 ALERT／INDETERMINATE／IGNORE，关键行情／风险／对账／私有流 freshness 默认不得静默忽略；规则配置与评估主记录 COM-081。

### COM-067 确认已看到告警

用途：记录个人已经看到并开始处理告警。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §35/143/155，L856–874、L2290–2299、L2432–2440。
- 原文归属与关联：跨模块有类型告警命令；复用 COM-002/047 的可信请求和记录。
- 原文性质与限制：原文条件性能力：仅当 12D 正式支持、后端 capability 允许时提供 Acknowledge；含义是看见／接手响应，不是修复、解除限制或停止所有通知。不是旧多人角色分配。12D 正式能力已核实见下。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §58/61/63（L1835–1863、L1935–1957、L1975–2007）正式列 AcknowledgeAlertCommand 与审计，可确认该能力在 V1 存在；14I 的“若支持”关联已核实，未因此批准采用或继承多人权限目录。

### COM-068 有期限地静音告警通知

用途：在明确原因与到期时间下暂停特定告警通知。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §36–40/206/214，L878–933、L3092–3098、L3181–3189。
- 原文归属与关联：跨模块告警通知操作；COM-066 保留底层条件，COM-002/047 提供确认和审计。
- 原文性质与限制：原文条件性能力：需正式 policy／capability；显示受影响通知范围、原因、开始与到期时间，默认不永久静音，critical 静音要求 Human。Silence 只抑制通知，不改写告警实际状态、不 resolve 事故、不解除运行限制。12D 正式 policy 已补核见下；并非已批准采用。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §24/58/61/63/84（L833–860、L1835–1863、L1935–2007、L2630–2639）正式支持创建及撤销静音，HIGH/CRITICAL 需 Human、critical 必须到期。静音与维护不互相自动创建；API 的 CancelAlertSilenceCommand 是显式提前结束抑制，未另拆字段或重复命令功能。

### COM-069 调查事故证据与影响链

用途：从一个事故追踪严重性、已知或疑似原因、真实时间线和受影响对象。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §43–52/132–141，L963–1123、L2173–2275。
- 原文归属与关联：跨模块 Incident 查询；COM-048 保持 Live 状态入口，TRD-053 的 Live 事故仍是业务控制关联，不复制其解除限制规则。
- 原文性质与限制：V1 明确列表／详情／真实追加时间线和订单、仓位、对账、容量、发布、恢复等关联。CONFIRMED、SUSPECTED、UNKNOWN 原因分开，不猜根因、不虚构事件。14I 有 MITIGATING 示例而 10D 的 Live Incident 状态表未列该值；保留差异，12D 补核后一般事故与 Live 事故映射仍未明确，不自动合并状态机。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §29–33/49/85–86（L1008–1181、L1612–1635、L2643–2687）正式通用 Incident 的确含 MITIGATING，与 14I 一致；10D §42（L833–844）Live 列表仍未列该值，12D 未给显式模型映射，作为跨模块未决保留。创建时冻结运行／产物／配置／schema／策略／风险／控制及就绪证据；近期发布、配置、风险、晋升、凭据变化仅关联证据，不能推定因果。严重性使用版本化政策，不仅按利润损失估计。

### COM-070 记录事故响应与缓解进展

用途：记录已经接手事故以及正在做的缓解操作或说明。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §53–55/144/156，L1127–1168、L2303–2313、L2443–2453。
- 原文归属与关联：跨模块 Incident 操作界面；业务缓解动作仍回原控制、对账或恢复流程，关联 TRD-053 和 COM-047。
- 原文性质与限制：原文条件性命令按正式能力支持 ACK 和 mitigation notes／action refs；ACK 不等于已处理，记录说明不冒充动作成功。没有通用 Fix Incident 按钮，也不能借运维能力启用 Live、激活风险政策或切 Champion。12D 已核实 ACK／证据／恢复进展，独立 mitigation note 命令仍只是 14I 条件性设计。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §33/37/43/58/63（L1142–1181、L1258–1293、L1441–1473、L1835–1863、L1975–2007）正式支持 ACK、变更严重性、增加证据和记录恢复进行中，均有当前修订与追加记录；AI 不能 ACK／resolve／close 事故或擅标根因 confirmed。原 Incident Commander 只协调不授额外能力，旧多人协调分工按 DIR-001 排除，不影响个人接手记录。

### COM-071 依据恢复证据请求事故结案

用途：在原因与恢复证据满足要求后明确请求结束事故处理。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §56–59/207/215，L1170–1212、L3102–3108、L3194–3202。
- 原文归属与关联：跨模块 Incident 收口界面；TRD-053 保留 Live 事故语义，TRD-054/059 的 ReArm 与 Guard 仍单独处理。
- 原文性质与限制：V1 明确 Human 请求、后端校验当前证据、active causes、限制状态说明及要求的复盘；RESOLVED 不自动解除限制、重新授权或启用 Live。CLOSED 是后续行政收口，不能与恢复证明混称；两者正式前置与能力已按 12D 补核见下。本点只提处理入口，未自动决定两种收口是否保留或合并。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §36–38/58/87（L1222–1314、L1835–1863、L2691–2701）证据带来源、观察与到期时间且不可变，过期不能 resolve／ReArm；类型政策限定所需证据和最大年龄。系统 READY_TO_RESOLVE 只是建议，生产敏感 resolve 与 close 由 Human；结果绑定事故修订／证据 hashes 并不可变。CLOSED 前要求 RESOLVED、按严重性完成必要复盘并记录后续事项；事项可以结案后继续。CLOSED 前复发可按政策 RESOLVED→OPEN，关闭后新建关联事故，不抹旧史。仍不放宽 TRD-054/059 控制。

### COM-072 整理并确认事故复盘

用途：保留事故处理后的原因、改进与复盘材料状态。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §60–61/225，L1216–1246、L3312–3314。
- 原文归属与关联：跨模块事故学习／运维支撑；关联 COM-069/071、AI 辅助说明 COM-031。
- 原文性质与限制：V1 明确复盘 requirement／state／owner／document ref／dueAt，默认 SEV1/SEV2 要求复盘；AI 可起草但标 AI draft，由 Human 最终确认，不把时间线自动当复盘。多人职责分配按 DIR-001 排除，个人复盘不随之删除。具体政策已按 12D 补核，11系AI会话／上下文／产物及个人复核已关联AIR-001/002/006、RSH-005，具体事故复盘不冒充研究结论。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §40–43/58/66/87（L1332–1473、L1835–1863、L2123–2140、L2691–2701）复盘为 DRAFT→IN_REVIEW→APPROVED，Human 确认后不可改写，修改走 amendment／新修订。总结影响、发现、原因证据、促成因素、有效／无效措施；强调控制与恢复缺口，不做操作者评分／责备排名。AI 只用脱敏证据起草或建议；后续行动单列 COM-084。

### COM-073 查看后台任务及尝试和调度来源

用途：查明一项持久工作为何等待、失败或需要领域恢复，以及各次尝试实际发生了什么。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §62–84/96–100/138，L1250–1593、L1715–1773、L2230–2244。
- 原文归属与关联：跨模块 Job／worker 支撑；COM-037 是已有执行请求观察入口，交易对象仍由 trading 负责，正式 Job 模型已按 12H 补核见下。
- 原文性质与限制：V1 明确任务定义／载荷版本、queue、side-effect class、稳定业务身份、时间线、attempt、lease／fencing、重试政策与领域对象链接；只显示安全载荷。Job、Attempt、Schedule 分开；lease 到期不能证明旧 worker 已停，fencing 不替代业务幂等，不能声称运行 exactly-once。调度显示 occurrence／misfire，漏掉交易动作不得追赶补单，策略评估仍由 KlineClosedEvent 驱动。字段、状态、队列和 API 不逐个拆功能。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12H 补核：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §9–18/49–64/190–200/224–226/289–296（L452–606、L1037–1293、L2857–2980、L3324–3370、L4228–4311）确认 14I Job 状态／队列对应正式模型；定义 code-first、有界且版本化载荷、来源与业务键可追溯，不允许 UI/AI 注册任意可执行类型。进度可未知总量且仅提示，不假 100%，Job SUCCESS/NO_OP 与 Backtest／Experiment Run FAILED 可以并存，业务结果回原对象。长任务操作 cursor 不能重复建立业务 run 真值，持久交付见 COM-085。

### COM-074 请求取消后台任务

用途：对正式允许的任务请求停止后续工作并查看实际取消结果。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §83/88–90/145，L1570–1583、L1637–1661、L2317–2328。
- 原文归属与关联：跨模块 Job 命令；COM-002/047 复用，交易所取消仍由 TRD-023／COM-042 独立处理。
- 原文性质与限制：原文条件性能力由后端 capability 决定，保留 CANCEL_REQUESTED 与 CANCELLED 差别；Job 取消不表示交易所副作用已取消或回滚。不直接 PATCH Job 状态为成功或取消。12H 正式取消边界已补核见下。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12H 补核：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §100–106/240（L1733–1806、L3527–3555）正式支持 RequestJobCancellationCommand。按定义可不可取消／协作取消／仅开始前／领域控制；QUEUED/RETRY_WAIT 可原子取消，RUNNING 先 CANCEL_REQUESTED，handler 在安全点配合。已产生副作用则 CANCELLATION_TOO_LATE 并完成或进入恢复，不伪称已回滚；取消 Job 永不隐式取消交易所订单。

### COM-075 请求安全任务再次执行或进入领域恢复

用途：对可重试工作请求受控再次尝试，对模糊交易副作用进入原恢复流程。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §79–87/145/203–205，L1514–1633、L2317–2328、L3048–3088。
- 原文归属与关联：跨模块 Job 恢复操作；TRD-021/022 与 COM-041 承接 UNKNOWN Order，COM-073 显示证据。
- 原文性质与限制：原文条件性 Safe Requeue 只用于后端确认安全且幂等的类型，优先同一逻辑 Job 新 attempt 或正式 lineage，不任意复制 payload。下单和取消外部副作用 generic retry 为 NEVER，RECOVERY_REQUIRED 不是 Retry；UNKNOWN 下单只进入领域恢复。超时不推定安全重试，没有 Retry All 或 force-success。12H 正式重试分类已补核见下。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12H 补核：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §41–51/59–64/109–116/220–222/344/425（L917–1085、L1221–1293、L1841–1952、L3275–3307、L4701–4703、L5556–5631）正式区分自动 attempt 重试与有意 rerun：自动重试同 Job 新 attempt、持久 nextAttemptAt 且总次数有界；有意重跑保留 parentJob／reason／new generation，不删除绕幂等。死信不得复活旧状态，安全重跑新 Job。下单／取消 dispatch generic retry NEVER，manual trigger/requeue/schedule 也禁；即使 submit pre-send failure 也不由通用 scheduler 再发。只读订单恢复／对账可按定义有界重试，不能 retry 所有异常。

### COM-076 复核死信任务并保留失败证据

用途：查阅自动处理耗尽或停止的任务，按能力确认已审阅并寻找恢复办法。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §91–95/157/232，L1663–1710、L2457–2466、L3402–3406。
- 原文归属与关联：跨模块任务异常处理；COM-073 的尝试记录、COM-069 事故和 COM-079 Runbook 关联。
- 原文性质与限制：V1 明确保留 DEAD_LETTER 与全部失败／attempt 历史，不能删除以清空列表；若正式 capability 支持 ACK，仅代表个人已审阅，不改写失败。不能借死信恢复重新发送模糊外部副作用。12H 持久与恢复模型已补核见下。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12H 补核：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §107–110/217/229/240（L1810–1866、L3222–3230、L3397–3407、L3527–3555）正式持久 JobDeadLetter 与 AcknowledgeDeadLetterCommand，生产死信管理 Human-only；失败记录关联 final attempt／原因／确认／resolution，不 log-and-forget。安全 rerun 新 Job／generation 且 parentJob 保留，外部变更死信走领域恢复；与 14I 优先同 Job 新 attempt 的一般建议按自动重试／死信重跑情境区分，不一概套用。

### COM-077 观察隔离队列和工作池压力

用途：分辨 Live、恢复、研究等工作是否积压，避免把研究饱和误当实盘故障。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §101–111/194/208，L1776–1899、L2918–2940、L3112–3114。
- 原文归属与关联：跨模块 worker／资源支撑；COM-073 提供任务详情、COM-063 仅总览。
- 原文性质与限制：V1 明确按 queue class 显示并发、深度、最老等待、心跳和后端判定状态，突出 LIVE_CRITICAL／RECOVERY 队列年龄，资源隔离不被研究占用；UI 不猜饱和门槛或严重性。无进程重启／杀线程按钮；formal graceful drain 有能力才显示状态，不在本页发明命令。12H/J 资源治理已补核，配置COM-101–108与研究RSH-030/032/034及EVL-025已关联。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §51–52（L1665–1713）观察研究队列、worker、AI 延迟、研究 DB 超时和 Live 饥饿；研究影响 Live 时优先暂停／限制研究。这里为保护方向，资源执行边界已按 12H/J 补核，研究模块已提取，实际业务调度／取消仍遵RSH-032/035/036和EVL-029/030。

- 12H 补核：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §175/233–236/259–270（L2678–2693、L3451–3493、L3800–3958）需区分正式 WorkerPoolState STARTING/RUNNING/PAUSED/DRAINING/STOPPED/FAILED、WorkerHealth HEALTHY/DEGRADED/UNHEALTHY/UNKNOWN，以及 14I §103 的 HEALTHY/SATURATED/DEGRADED/UNAVAILABLE/UNKNOWN 页面压力示例。12H 未明确这三者的完整适配，不擅自替换枚举；后台池控制另见 COM-092。关键积压综合年龄／数量／领域状态判断，正常空队列不告警；研究积压不默认 Live 事故。BACKGROUND_JOB 是可新增或映射原领域的建议，未擅自改写 12D 类型目录。
- 12L性能核心补核：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §117–124/175–181/237–243/286–308/361–364/411–413/510–512，L2068–2181、L2864–2962、L3663–3771、L4302–4592、L5290–5333、L6134–6168、L7025–7065。性能验证critical/recovery保留资源、research先节流、priority/fairness按policy观察；允许critical优先但积压可见有界，不无条件要求严格公平。429/503仅未接纳工作，已202必须durable状态不silently drop；Order/Fill/Position/critical recovery/必需audit不可load shed。停止负载后queue需收敛，稳定场景backlog永不drain FAIL，不只看入队速度。

### COM-078 查看数据库与缓存容量压力及预测

用途：了解资源压力的证据、增长预测和已经采取的限制措施。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §112–125/209，L1903–2070、L3118–3120。
- 原文归属与关联：跨模块容量观察；12J 为正式来源，COM-063 是摘要，关联 COM-077 队列和 COM-069 事故。
- 原文性质与限制：V1 明确 PostgreSQL／Redis、存储／WAL／连接池／表增长、研究准入、留存归档积压、备份大小与预测；使用后端 policy 阈值，显示 estimate／method／confidence／asOf，不保证预测。只显示节流、维护阻断或收紧请求，不由前端执行；CRITICAL 不变成强制清仓。没有任意 SQL／数据库维护按钮，Redis 可重建且非真值。12J 正式能力已补核见下及 COM-094–100，本组资源／配置／留存／恢复／研究必要关联已核。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

- 12J 补核：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §103–107/114–137/161–165/178–184/224–225/264–265/363–369（L1697–1761、L1841–2170、L2472–2532、L2738–2844、L3346–3367、L3890–3915、L5154–5240）正式快照 READY/PARTIAL/INDETERMINATE 与压力 NORMAL/WARNING/HIGH/CRITICAL/UNKNOWN 分开；缺磁盘指标不能假无限空间或正常。周期有界采集表／索引／WAL／bloat／连接／备份与留存积压，bloat 是估计；可用 headroom 须考虑 WAL 突增、索引／迁移临时空间、本地备份及 work files。预测采用一种版本化简单可解释趋势／近期速率法，保留样本窗口、低样本／波动／不可判定、突增限制，不承诺精确满盘日期；历史快照／预测追加，方法变化不重写旧值。不新增“每字段一个功能”，政策动作见 COM-097、维护建议 COM-098。
- 12L性能核心补核：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §156–181/205–213/237–243/257–266/510–514，L2606–2962、L3273–3390、L3663–3771、L3943–4071、L7025–7089。性能saturation/resource曲线、WAL/连接/查询趋势仅capacity review证据，不自动转forecast/扩容/承诺RTO；本地/共享CI/FakeExchange不证明production capacity或Binance实际latency。压力演练可降测试threshold，不能真打满磁盘；HIGH先节流research/maintenance、CRITICAL依10D请求限制、恢复不auto ReArm。调pool/concurrency走12G，DB/JVM/OS走12E，不由harness自动调生产。

### COM-079 查阅与当前故障相关的操作指南

用途：从告警、事故、任务或容量证据进入适用的版本化 Runbook。

- V1 来源：[14I](../../../V1.0/QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md) §126–131/141/212/264，L2074–2169、L2268–2275、L3155–3159、L3783–3789。
- 原文归属与关联：跨模块 Runbook 目录与上下文导航，关联 COM-066/069/073/078；真正动作回原正式系统。
- 原文性质与限制：V1 明确类型目录、版本、关联对象、文档链接与 review time；可打开和复制指南，包括命令示例，浏览器不执行 shell、SQL、维护或交易命令。导航本身只读，不隐式启动恢复；并非任意管理终端。12系与10F/15S指南要求已对应本入口；只核功能来源，没有生成或执行这些旧实施指南。
- 证据：14I 本点正文及后文测试／需求／验收描述已对照；未执行旧开发／测试命令，未将条件性能力当成已采用。讨论：未讨论。

共用要求只补核原编号：14I §142–167/178–217（L2278–2579、L2762–3220）的只读 GET、有类型 capability／修订／幂等、超时先查状态与离线禁写，分别由 COM-002 承接；SSE 去重／乱序／RESYNC 由 COM-018，筛选游标／有界查询由 COM-020，状态文字／键盘与移动端只读由 COM-023/024，脱敏日志／trace 与禁止凭据暴露由 COM-045/057，追加审计由 COM-047 承接。旧角色目录／权限分工仍按 COM-003 与 DIR-001 排除，个人必要保护不删除。§218–278（L3224–4626）只作证据与一致性对照，不生成旧实施文档、不执行命令、不把要求视为验证通过。

- 12D 补核：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §44–46/99（L1477–1536、L3241–3254）critical 告警必须有版本化 Runbook；指南须说明权威事实、安全／禁止动作、预期限制、恢复证据与为什么结案不 ReArm。UNKNOWN 指南沿原 clientOrderId 查询及真实对账，不创建新 ID 重试。原开发命令要求生成指南不在本轮执行。

- 12H 补核：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §271–276（L3962–4058）后台任务指南覆盖队列、心跳、租约、死信分类、安全重跑 lineage、调度错过范围／政策及重启；Live dispatch 超时／崩溃先停通用 retry，再查原订单／请求／clientOrderId、对账和真实资金／仓位，不另创新发单。仍只导航／复制，未执行原文命令或生成旧实施指南。

- 12J 补核：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §266–272/370（L3920–4038、L5244–5257）DB 指南说明 workload、连接池／慢查询／锁／事务、索引／计划、WAL／vacuum、容量与 Redis 恢复，明确先节流谁、重试何时安全、哪些维护阻塞及哪些需要变更记录。继续只导航，不因命令示例执行 SQL 或新建旧 runbook 文件。

- 12F 指南补核：留存、归档校验／重新载入、清理、hold、隐私处理与还原后重放指南仍沿本入口，不另拆功能，不生成旧实施指南或运行原文命令。 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §325–331/447，L4852–4967、L5772–5786。

- 12O 指南补核：财务差异、订单／Fill、预留孤儿、修复及灾后完整性均沿已有 Runbook 入口，强调权威来源／修订、先恢复再有类型修复和独立 ReArm；不生成或执行原文要求的指南脚本。 来源：[12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) §326–332，L4867–4987。
- 10F关联：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §160–167，L2291–2397。上线所需startup/shutdown、断流、UNKNOWN、对账／shortfall／external activity、kill/ReArm/managed cancel、DB/Redis/crash、risk/Champion、credential/backup/release rollback指南须绑定release；关键演练与个人操作能力见COM-171，不照搬备岗与多人角色要求。

- 15S实施对照：[15S](../../../V1.0/QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md) §290–292，L4818–4859。UI不可用时另有authenticated CLI/HTTP的有类型、留审计安全路径；不是浏览器执行任意shell，也不允许直接改DB来enable。极端DB break-glass仍需独立正式流程，不把本入口升级为通用管理终端。

## 观测政策、事故登记与后续事项

### COM-080 设置并保存可靠性目标版本

用途：用可追溯版本调整可靠性定义与目标，并保留旧评估的实际标准。

- V1 来源：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §13–16/58/61/65/79–80，L457–594、L1835–1863、L1935–1957、L2095–2119、L2523–2569。
- 原文归属与关联：跨模块 SLI/SLO 支撑，COM-065 负责查看结果；不接管策略盈利评价或资本预算。
- 原文性质与限制：V1 明确 SLI 定义、聚合／有效性／频率及 SLO 目标、比较／窗口／burn-rate 窗口／严重性均版本化配置；激活记录可追溯，SLO_MANAGE 为 Human-only。修改 target 不重写旧版本评估，历史版本可查；没有硬编码可靠性承诺，不将 SLO 当 SLA 或自动发布闸门。12G配置治理与14I/J已核，但本点专门SLI/SLO编辑表单契约仍未完整给出，不能凭字段发明编辑器。
- 证据：12D 全文及 14I 相关界面已核实，测试／验收仅作原文对照，未做运行验证。讨论：未讨论。

### COM-081 按版本化规则发现和去重告警

用途：把有明确定义的异常持续条件转成可追踪告警，避免遗漏与重复通知风暴。

- V1 来源：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §20–28/60–61/81/94，L706–1003、L1901–1957、L2573–2590、L2853–2878。
- 原文归属与关联：跨模块告警评估；COM-066–068 查询与处理，TRD-052 保留直接安全事实检测，业务判断仍属原模块。
- 原文性质与限制：V1 明确来源、阈值类型、窗口／最短持续时间、严重性、缺失政策、去重键、Runbook 与可选收紧映射均受版本配置约束，按规则版本和评估 slot 幂等，启动校验来源／类型／时长及关键指南。没有任意脚本 DSL；关键规则非法按生产政策 warning/fail。直接安全路径不等待外部 scrape，使用既有公共事实并优先持久收紧；告警恢复不自动释放锁。§28 强度映射是语义建议，不冒充每种情况都已批准固定阈值／动作。
- 证据：12D 全文及 14I 相关界面已核实，测试／验收仅作原文对照，未做运行验证。讨论：未讨论。

### COM-082 登记事故并关联同一故障的证据

用途：把人工报告或被配置为需响应的异常建立为一个可追踪处理对象。

- V1 来源：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §29–35/38/60/63，L1008–1218、L1298–1314、L1901–1930、L1975–2007。
- 原文归属与关联：跨模块通用 Incident 创建与确定性关联；COM-069 查询、COM-070/071 处理、TRD-053 保留 Live 关联。
- 原文性质与限制：V1 明确 HUMAN_REPORTED／自动告警等来源与 CreateIncidentCommand；指定 HIGH/CRITICAL 规则可自动创建 OPEN，不自动 ACK／resolve／close。按有类型确定规则和活动事故语义键去重，独立 critical 不为减少数量强行合并。AI 只能建议关联，不能权威合并；关闭后复发新建并链接旧事故。本点是提取原文事故能力，不替用户合并本功能树编号。
- 证据：12D 全文及 14I 相关界面已核实，测试／验收仅作原文对照，未做运行验证。讨论：未讨论。

### COM-083 发送安全的故障通知并追踪送达问题

用途：让需要处理的告警或事故通过选定通知渠道到达操作者。

- V1 来源：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §56–57/71–72/82/91/95 Task18，L1778–1830、L2224–2260、L2595–2607、L2790–2814、L3065–3067。
- 原文归属与关联：跨模块 NotificationPort；业务通知 TRD-013／STR-066 不复制其触发语义，静音见 COM-068。
- 原文性质与限制：V1 至少 LOG adapter，EMAIL／WEBHOOK 可选，不强制全实现。通知提交后异步、有界重试；失败不删除告警或事故，必要路由失效列监控盲点。Webhook 若用需 HTTPS／allowlist／SecretRef／安全摘要，不带秘密、原账户、完整堆栈或签名请求。原文可选超时未 ACK 通知下一个目标，不自动 ACK；多人轮值分工按 DIR-001 排除，个人通知目标与提醒是否采用仍未讨论。本轮不发送任何外部通知。
- 证据：12D 全文及 14I 相关界面已核实，测试／验收仅作原文对照，未做运行验证。讨论：未讨论。

- 12H 补核：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §297–299（L4316–4344）通知可有界重试但保留通知幂等／去重；provider 若支持幂等应使用，不能把通知投递的可重复语义扩到交易副作用。通知死信不影响原事故存在。
- 12P关联：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §198–205/365–367，L3233–3332、L5616–5655。批准／preflight失败／实际启用／critical异常／abort／完成通知沿既有通道，通知失败不回滚治理事实但告警；若policy要求上线沟通且所有通道不可用可阻断初次上线，保留个人可达用途，不恢复组织沟通分工。

### COM-084 跟踪事故复盘后续改进事项

用途：记住事故后应做的修复、测试、告警或流程改进及未做的理由。

- V1 来源：[12D](../../../V1.0/QSP-12D-Observability-SLO与Incident-Response-v1.0.md) §42/50/63/66/87，L1398–1437、L1640–1661、L1975–2007、L2123–2140、L2691–2701。
- 原文归属与关联：跨模块复盘跟踪；COM-072 保持复盘材料，具体代码／测试／容量／恢复工作仍回原职责。
- 原文性质与限制：V1 明确类型、说明、期限、关联 issue 与 OPEN/IN_PROGRESS/DONE/WONT_DO；WONT_DO 必须有理由。事故结案后事项可继续，不自动执行改进或授权业务开发。个人跟踪保留，旧多人 owner 分配不作为新规划要求。
- 证据：12D 全文及 14I 相关界面已核实，测试／验收仅作原文对照，未做运行验证。讨论：未讨论。

## 持久任务交付、调度与资源保护

### COM-085 可靠交付持久后台工作

用途：让已产生的后台工作在重启或重复投递后仍能被追踪并安全执行。

- V1 来源：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §1–18/35–40/54–78/156–163/310–317，L31–606、L838–912、L1135–1478、L2424–2531、L4460–4517。
- 原文归属与关联：跨模块任务基础支撑；COM-073 是观察入口，原模块负责业务结果／幂等，TRD-016/021/023/042 保持交易副作用规则。
- 原文性质与限制：V1 明确注册类型、typed/versioned/bounded 载荷与允许 producer，经校验／幂等后入 PostgreSQL 持久队列，Redis 只提示。after-commit 事件重复只产生一项逻辑工作，调度／claim／完成短事务且无网络；至少一次交付假定下，lease/fencing 防旧 worker 写任务完成，领域写仍独立幂等／乐观锁。handler 已提交业务而 Job 完成写失败可被再次调用，不能重复经济效果；不承诺 exactly-once。定义未知或 schema 不支持 fail-closed；没有任意用户 job／SQL／shell。
- 证据：12H 全文及已读 14I／12D 关联已核实；旧实现／测试／验收仅作来源对照，未执行。讨论：未讨论。
- 12P关联：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §192–197/316–317，L3155–3232、L4987–5003。证据刷新与观察采样以持久jobs有界执行，execution+samplePoint幂等；operational轻任务不饿死交易，不每秒全库完整性扫，12H资源类别与12J预算保持权威。
- 12M时间关联：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §81–86/203–205，L1343–1429、L2930–2959。持久notBefore/deadline用Instant，attempt timeout与heartbeat间隔用monotonic；12M将durable multi-worker lease expiry固定为共享DB时间，补强12H推荐，不能用各JVM wall clock判断所有权。数据库时间跳变仍需健康观察，DB权威不表示绝对不漂移。
- 12I接口关联：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §106–110/343–348，L1819–1892、L4805–4914。HTTP重复仅映射同一应用命令／run，Job仍独立按领域key去重，不能直接透传HTTP key。manual reconciliation重复返回同Request/Run并且Job层独立保护，不能因此生成新的ExecutionRequest或Order。

### COM-086 发现并补入遗漏的持久工作

用途：在事件未可靠到达时从现存事实找回尚缺的后台处理任务。

- V1 来源：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §164–167/168/375–376，L2535–2613、L4887–4895。
- 原文归属与关联：跨模块 DurableWorkReconciler；交易／账户／行情提供公共事实，COM-085 入队，TRD-021/022 和 ACC-005 保持真正恢复职责。
- 原文性质与限制：V1 明确检查已就绪但缺 dispatch 的 ExecutionRequest、需要恢复的 UNKNOWN Order、陈旧对账请求等，幂等补入缺失工作。扫描器只发现与入队，不创建第二个 Order、不改账务真值；dispatch handler 仍检查原 local Order/clientOrderId。不是可任意改业务状态的后台修复入口。
- 证据：12H 全文及已读 14I／12D 关联已核实；旧实现／测试／验收仅作来源对照，未执行。讨论：未讨论。

### COM-087 控制后台资源准入并保护实盘恢复容量

用途：在研究或维护积压时限制非关键新工作，保留 Live 与恢复所需资源。

- V1 来源：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §19–34/80–92/179–189/254–258，L611–833、L1495–1653、L2721–2852、L3721–3795。
- 原文归属与关联：跨模块 worker／queue admission；COM-077 观察，COM-092 管理池，COM-094 DB与RSH-030/032研究资源已关联，各自准入必须同时满足。
- 原文性质与限制：V1 明确隔离且有界的池／线程、队列和 DB 并发／超时，优先 LIVE_CRITICAL、RECOVERY、OPERATIONAL，再节流 RESEARCH／MAINTENANCE；仅优先级高低不足以代替隔离。准入可 ALLOW/DEFER/REJECT_NON_CRITICAL/PAUSE_SOURCE，拒绝明确返回；关键队列满报 incident 不静默 drop。SEV1/2 或维护按政策先暂停自主研究／重维护准入，恢复不随之停；研究默认不能借关键池，恢复可选有界借 operational 容量。每账号对账 singleton、研究 run／归档按 typed key 防并发，属于同能力约束不按锁拆号。普通 config 不随意把关键池设零，研究扩容受安全上限。
- 证据：12H 全文及已读 14I／12D 关联已核实；旧实现／测试／验收仅作来源对照，未执行。讨论：未讨论。

- 12J 补核：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §8–16/23–37/143–144/219（L422–553、L659–859、L2251–2268、L3273–3280）Job queue 与 DatabaseWorkloadClass 是不同分类，研究获 worker 后还须数据库准入，避免线程隔离但 DB 连接仍耗尽。数据库预算主记录 COM-094；Redis fallback 负载升高也可先节流研究／维护。

### COM-088 建立和启用有类型的定时工作版本

用途：为允许定时运行的后台工作设置可验证、可追溯的触发安排。

- V1 来源：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §117–129/141–142/201–208/230–232/240/287–288/303–310，L1957–2115、L2243–2261、L2985–3096、L3412–3446、L3527–3555、L4203–4224、L4384–4468。
- 原文归属与关联：跨模块 JobSchedule 专项；COM-085 负责交付，COM-090 处理错过安排，正式业务动作仍由原模块。
- 原文性质与限制：V1 明确 CRON/FIXED_INTERVAL/ONE_SHOT，typed form 仅用于 registered scheduleAllowed JobType；validate／approve／activate，生产敏感需 Human。ACTIVE version 不原地编辑，变化新版本；默认／建议生产 UTC，其他时区须明确 DST；固定间隔基于 activation anchor，不随 worker 完成漂移。调度仅产生 occurrence 与任务，无业务／网络调用；频率上下限与安全上限不可被普通 config 绕过，cron 不藏进 raw config。禁止用调度创建 BUY/SELL、回放信号／Kline 决策或 dispatch 下单／取消，策略仍由 KlineClosedEvent 驱动。
- 证据：12H 全文及已读 14I／12D 关联已核实；旧实现／测试／验收仅作来源对照，未执行。讨论：未讨论。
- 12M时间关联：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §76–80/91–95/201–202，L1275–1342、L1500–1568、L2912–2929。occurrence唯一(scheduleVersionId,scheduledFor)，前跳按misfire，回拨不重复已有时刻；12H允许显式其他zone并处理DST，而12M称V1默认不支持production local-time schedule，需明确“默认”与可配置支持边界，未据此删功能。

### COM-089 暂停、恢复或退役定时工作安排

用途：停止或恢复未来触发，同时保留已经产生的工作和历史。

- V1 来源：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §143–145/201/209/240，L2265–2295、L2985–3000、L3100–3111、L3527–3555。
- 原文归属与关联：跨模块 schedule 操作；COM-088 维护版本，COM-074 单独取消已入队任务，COM-090 管错过时刻。
- 原文性质与限制：V1 明确 ACTIVE→PAUSED→ACTIVE；暂停不取消 ENQUEUED/RUNNING，恢复按 misfire policy 处理暂停期间时刻，退役不再生成未来工作并保留历史。关键对账／备份／DR 安排禁用按 policy warning/incident；不是停交易或 Pause All 的捷径。
- 证据：12H 全文及已读 14I／12D 关联已核实；旧实现／测试／验收仅作来源对照，未执行。讨论：未讨论。

### COM-090 按明确政策处理错过的调度时刻

用途：恢复调度时明确跳过、合并当前一次、限量补跑或转当前对账。

- V1 来源：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §125–140/172–173/207–208/285–286，L2065–2238、L2647–2659、L3080–3096、L4185–4199。
- 原文归属与关联：跨模块调度恢复；COM-088/089 管安排，COM-093 管重启／还原，业务决定不由 scheduler 生成。
- 原文性质与限制：V1 明确 SKIP、FIRE_ONCE_NOW、CATCH_UP_BOUNDED、DOMAIN_RECONCILE；每个 occurrence 按版本＋scheduledFor 唯一，保留 skipped/misfire 证据，不一次性无限补跑。对账推荐一次当前领域核对，备份推荐当前一次或 12C 政策，研究可跳过／限量补跑；生产交易不 catch-up，不重建历史 BUY/SELL 或决策。12C备份与RSH-040可选研究定时已关联；具体个人政策未批准，不把推荐当默认。
- 证据：12H 全文及已读 14I／12D 关联已核实；旧实现／测试／验收仅作来源对照，未执行。讨论：未讨论。

### COM-091 手动触发已允许的后台工作

用途：以明确原因启动注册且允许人工触发的一项维护、验证或恢复工作。

- V1 来源：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §146–155/237–245/425，L2299–2420、L3497–3614、L5556–5631。
- 原文归属与关联：跨模块统一触发机制；具体对账 COM-052、订单恢复 COM-041 及备份验证保留原职责，不复制业务功能。
- 原文性质与限制：V1 明确按 JobDefinition 手动允许政策、typed 表单／原因与注册 producer 校验，不能任意 JSON raw enqueue；下单和取消 dispatch 不提供手动 trigger，不能由 Job UI 绕过业务许可。原文允许人工对账和备份验证；请求者与执行 SYSTEM 分开，不继承人的能力。多人 ADMIN/OPERATOR 分工已排除，个人明确触发与执行限制保留。
- 证据：12H 全文及已读 14I／12D 关联已核实；旧实现／测试／验收仅作来源对照，未执行。讨论：未讨论。

### COM-092 明确暂停或恢复指定后台工作池

用途：控制一个工作池是否接收新任务，并看到已有任务与关键恢复受到的影响。

- V1 来源：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §174–178/213–219/234–236/240/256–257，L2663–2716、L3150–3270、L3468–3493、L3527–3555、L3754–3783。
- 原文归属与关联：跨模块 worker pool 操作；COM-077 查看事实，COM-087 负责资源上限，TRD-049–055 保持生产控制／维护权威。
- 原文性质与限制：V1 正式提供 PauseWorkerPoolCommand／ResumeWorkerPoolCommand；暂停不取消 in-flight，DRAINING 不领新任务并有界等待当前工作。生产 LIVE_CRITICAL/RECOVERY 管理 Human-only，暂停显示严重提示，不给随意 Pause All，也没有 kill-thread 或 restart-process 按钮。14I 未详列 pause/resume，但 12H 已明确，保留此原文能力供讨论，不自行以页面省略取消。控制池不能代替 10D 停生产，不能绕配置资源边界。
- 证据：12H 全文及已读 14I／12D 关联已核实；旧实现／测试／验收仅作来源对照，未执行。讨论：未讨论。

### COM-093 在重启或还原后核对后台工作并安全接续

用途：避免旧任务因进程中断或备份还原而丢失、重复发单或盲目恢复。

- V1 来源：[12H](../../../V1.0/QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md) §93–99/168–178/190–200/278–286/316，L1657–1728、L2601–2716、L2857–2980、L4082–4199、L4501–4510。
- 原文归属与关联：跨模块 worker 恢复与部署／灾备衔接；COM-086 补漏、COM-090 调度错过、TRD-021/022/056 订单恢复；12C/E备份还原／部署恢复沿COM-112–125，领域运行恢复仍见下。
- 原文性质与限制：V1 明确启动校验注册、回收过期 lease、核对陈旧 CLAIMED/RUNNING、处理 due schedule／缺失工作后 polling；不把 RUNNING 一律标失败。安全幂等任务按定义重新排队，模糊外部变更 RECOVERY_REQUIRED，未过 job deadline 仍重做当前执行 preflight。过期交易意图不能因为 worker 恢复而执行。优雅关闭 stop claims／有界 drain，强退走 lease 恢复；还原后按类型、恢复时点、真实外部状态与期限核对，旧 submit/cancel 默认 RECOVERY_REQUIRED、自主研究默认不自动恢复、维护按当前生命周期重评，不整批重放。长任务 checkpoint／心跳／协作取消不替代领域 run 真值。
- 证据：12H 全文及已读 14I／12D 关联已核实；旧实现／测试／验收仅作来源对照，未执行。讨论：未讨论。

- 12C 灾备关联：[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §323–330，L4520–4615。RUNNING 研究工作需核对或标中断，AI 已结束但丢结果不伪造成功，自主研究默认不自动恢复；错过备份可取下一合格时刻，具体 catch-up 按类型政策，不回放交易。主记录继续本点与 COM-090，不另建第二套 Job。

- 06C 研究运行关联：[06C](../../../V1.0/QSP-06C-Backtest-Runner与Determinism-v1.0.md) §69–76，L1126–1238。BKT-020/021 记录 FAILED/CANCELLED 终态新 run 从头重放；一般 worker 可重试不等于领域允许原地 resume，15I §271–274 已补核推荐旧进程 RUNNING→FAILED／PROCESS_INTERRUPTED，保留事实并新 run 重放，详见 BKT-020/021；不是通用 job 自动 resume。

## 数据库性能、容量政策与缓存恢复

### COM-094 保护数据库并发、连接和事务预算

用途：限制重查询、等锁和重试对实盘持久化与恢复造成的资源挤占。

- V1 来源：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §8–68/143–159，L422–1259、L2251–2452。
- 原文归属与关联：跨模块 DB admission，与 COM-087 worker 隔离分层；trading／portfolio／account 保持事务业务意义。
- 原文性质与限制：V1 明确 LIVE_CRITICAL/RECOVERY/OPERATIONAL/RESEARCH/MAINTENANCE/MIGRATION 分类，code-first 稳定操作目录和有界并发／等待、连接 headroom、语句／锁／事务预算；默认一个 Hikari pool 加 class limiter，多物理 pool 是未来选项。关键资源耗尽明确失败／告警或安全请求，研究／维护延后或拒绝，不自动扩大池。外部调用在已提交本地意图与结果提交之间，不跨 DB 锁；重试仅 allowlisted SQLSTATE 且只读或内部幂等、有界且不占连接等待，绝不通用重放交易所副作用。默认 READ COMMITTED，具体用例才可要求更强隔离；字段／锁／timeout／SQLSTATE 不逐个拆点。§64 推荐 Portfolio→Reservation/Risk→Position→Order，§65 又举 Account→Order→Position→Portfolio 且禁止反向交叉；跨用例事务边界与一致锁顺序尚未明确，不自行选一套覆盖另一套。
- 证据：12J 全文及已读 14I／12D／12H 关联已对照；原实现／测试／验收命令未执行。讨论：未讨论。

### COM-095 调查数据库慢查询、锁和维护压力

用途：通过安全证据判断延迟来自连接、查询、事务、WAL、vacuum 或资源负载。

- V1 来源：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §37–54/67–68/101–117/134–137/166–177/221–223/231/355–358，L852–1087、L1239–1259、L1681–1881、L2127–2170、L2536–2734、L3298–3342、L3430–3445、L5056–5107。
- 原文归属与关联：跨模块数据库诊断，COM-046 提供共用安全遥测、COM-078 容量、COM-096 计划对照。
- 原文性质与限制：V1 按稳定 operationId/workload 查询分位延迟（若有）、超时、行数、慢证据、锁等待与 deadlock、长事务／idle transaction、临时文件、autovacuum／dead tuples／bloat 和 WAL；保留关联 ID 而无敏感 literal。生产 autovacuum 保持开启，例外须明确替代方案；不能观察到 bloat 就自动 VACUUM FULL。慢一次不必成事故，按频率／关键性／年龄和 12D 政策判断；DB health 不是 Live readiness。没有任意 SQL/EXPLAIN／kill connection／pg_cancel_backend API，只能取消自身超时 statement。
- 证据：12J 全文及已读 14I／12D／12H 关联已对照；原实现／测试／验收命令未执行。讨论：未讨论。
- 14N平台界面补核：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §119–136/185–203，L2026–2247、L2908–3176。平台诊断仅安全DB/Redis connectivity、latency/pool/schema与rebuildable cache状态，不直接查询原始连接串、执行SQL、杀连接或清Redis；缓存丢失不应丢历史权威证据。详细慢查询调查仍在本点，不重复编号。

### COM-096 核对关键查询索引及执行计划退化

用途：查清关键查询依赖哪些索引，以及版本变化后是否出现有证据的性能退化。

- V1 来源：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §81–100/230–234/253–259/274–278/339–350，L1416–1677、L3415–3470、L3731–3832、L4216–4315、L4856–5004。
- 原文归属与关联：跨模块查询正确性与发布证据支撑，COM-095 提供慢查询，COM-099 索引候选、12E发布／迁移沿COM-112/114/116。
- 原文性质与限制：V1 维护索引需求／状态／所支持操作及理由，检查关键索引、幂等唯一约束、重复候选和写入／WAL／空间代价；不所有字段建索引。计划仅采集已注册操作并绑定 schema/DB 版本与 dataset profile，比较 PASS/WARNING/FAIL/INDETERMINATE，重视意外无界扫描／缺索引／基数爆炸／spill，不能以 raw planner cost 或固定节点名作绝对结论。生产默认禁 EXPLAIN ANALYZE，优先不执行的计划与安全统计，pg_stat_statements 可选不当正确性依赖；足够规模 synthetic 性能验证是旧规格要求，本轮未执行。分区不强制，未来月度行情等候选须正式变更，不因本点自动实施。
- 证据：12J 全文及已读 14I／12D／12H 关联已对照；原实现／测试／验收命令未执行。讨论：未讨论。
- 12L性能核心补核：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §11/125–128/227–236/294–308/422–434，L478–492、L2182–2254、L3542–3662、L4416–4592、L6259–6413。复用12J registered query，真实Postgres/代表规模/确定schema/index/ANALYZE与cache/bloat状态，load和plan证据一起保留。raw query仅component证明，完整路径必须走admission；无法控制OS cold cache就标限制。普通deadlock默认FAIL，明确fault场景才按有界recover且无外部重复判断；优化保持result/order/幂等/事务与semantic fingerprint，不自动建索引、改并发或reactive重写。

### COM-097 配置容量阈值并按压力请求保护

用途：用可追溯政策判定容量风险，并逐级限制非关键负载。

- V1 来源：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §121–142/235–239/366，L1940–2246、L3474–3558、L5188–5195。
- 原文归属与关联：跨模块容量政策；COM-078 测量预测、COM-087/094 资源准入；12D/10D 提供正式限制权威。
- 原文性质与限制：V1 阈值／最少样本／预测窗口／保护政策配置化，绝对空间与百分比同时评价，ACTIVE policy 不改写，Human 经 12G ConfigChangeSet 新版本；server 设置走 12E ChangeRequest，12G配置与12E变更已分别对应COM-102/103与112/114，具体采用未讨论。WARNING 告警／review；HIGH 先 throttle/pause 研究／维护并挡新重实验回测；CRITICAL 继续减负，只有持久化安全受威胁才请求 ENTRY_BLOCK，不能保证执行正确时才可能更强 EXECUTION_HALT。12J 发事实／建议／安全信号，不直接改 Live；尽量保留订单恢复／对账，不强卖仓位，容量恢复不自动 ReArm。
- 证据：12J 全文及已读 14I／12D／12H 关联已对照；原实现／测试／验收命令未执行。讨论：未讨论。

### COM-098 依据容量证据准备数据库维护或扩容计划

用途：在执行可能锁表、改写或占用大量空间的维护前记录影响与恢复安排。

- V1 来源：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §105/108–113/178–200/239–244/253–265/355–358/367，L1727–1735、L1765–1836、L2738–3022、L3545–3631、L3731–3915、L5056–5107、L5200–5217。
- 原文归属与关联：跨模块 DatabaseMaintenancePlan，关联 COM-078 容量与 COM-096/099 索引，执行走 12E Change/Flyway；12C灾备沿COM-118–125、12F留存沿COM-126–140，计划不能绕引用／hold保护。
- 原文性质与限制：V1 计划绑定目标对象、原因、锁／WAL／存储影响、前置、回退或恢复计划及 ChangeRequest，批准后不可变；routine vacuum 依正常 autovacuum，手动须证据，VACUUM FULL/大 REINDEX/索引构建等需明确维护计划。评估临时空间、WAL、连接、DDL 等锁和备份新鲜度，迁移锁等不到就中止，不长期阻塞 Live；purge 有界且看 WAL 压力，备份 staging／还原／RTO/RPO 都进容量评估。服务器调优不由应用 ALTER SYSTEM，索引以 Flyway 为准，紧急 DDL 仍需 Human/Incident/Change 和事后迁移对齐；无自动扩容／回滚／Web 维护按钮，界面进入 Change 或 Runbook。12E ChangeRequest／迁移／恢复已关联，但本DatabaseMaintenancePlan与Change的详细映射仍未完整给出，不臆造第二套执行状态。
- 证据：12J 全文及已读 14I／12D／12H 关联已对照；原实现／测试／验收命令未执行。讨论：未讨论。

- 12E 关联补核：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §76–90/235–240，L1438–1663、L3661–3731。正式迁移与故障流程见 COM-114/117；容量维护计划在本点保留，不再标为 12E 全文未读。备份与保留详文已对应COM-118–140，容量证据不等于清理或还原授权。

### COM-099 审查有证据的索引优化候选

用途：权衡查询收益与写入、WAL、空间成本，再决定候选是否形成正式迁移。

- V1 来源：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §81–88/226–228/244–247/351，L1416–1535、L3372–3394、L3626–3674、L5009–5018。
- 原文归属与关联：跨模块 IndexCandidateEvidence；COM-096 检查需求和计划，COM-098 正式维护，AI 仅建议。
- 原文性质与限制：V1 候选绑定 operationIds／慢证据／定义／预期收益／写成本／空间估计及 PROPOSED/REVIEWED/REJECTED/MATERIALIZED_AS_MIGRATION。自动遥测或 AI 最多形成候选，Human/工程审阅后才走 Flyway；删索引先证明没有必需操作依赖，不自动 materialize 或创建索引。本点是旧方案能力提取，本轮未批准任何索引变更。
- 证据：12J 全文及已读 14I／12D／12H 关联已对照；原实现／测试／验收命令未执行。讨论：未讨论。

### COM-100 在缓存失效后有界重建并保持事实正确

用途：缓存丢失或逐出时从权威存储恢复加速数据，同时避免集中回源压垮数据库。

- V1 来源：[12J](../../../V1.0/QSP-12J-Database-Performance与Capacity-Planning-v1.0.md) §201–219/229/314–319/360，L3027–3280、L3399–3410、L4559–4591、L5122–5131。
- 原文归属与关联：跨模块 Redis／缓存支撑；COM-078 观察、COM-087/094 回源保护，业务事实始终原模块 PostgreSQL。
- 原文性质与限制：V1 Redis 可重建，只是缓存／临时投影；不能承载订单、成交、仓位、预留、风险、持久 Job、API 幂等、配置或审计唯一真值。业务提交后失效／更新失败可最终重建，不回滚权威事务，金融事实不能采用 write-behind。显式 TTL/生命周期及 key 总量限制、内存／逐出政策验证；回源重建有界，可用 single-flight/适当 jitter TTL，不依赖这些保证业务正确。Redis 故障能从 PostgreSQL 继续时降级，回源压力先节流研究／维护；应用不 CONFIG SET 自动改逐出政策，丢失演练只是 12C/10F 关联要求，本轮未运行。
- 证据：12J 全文及已读 14I／12D／12H 关联已对照；原实现／测试／验收命令未执行。讨论：未讨论。

- 12C 灾备关联：[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §119–123，L1836–1888。Redis dump 不作恢复权威；可选操作备份仅加速，仍验证从 PostgreSQL／行情的权威重建，DR 成功不依赖 RDB/AOF。
- 12L性能核心补核：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §129–131/237–243/414–421/422–434，L2255–2290、L3663–3771、L6169–6258、L6259–6413。warm/cold/down/eviction/stampede load验证同权威结果、bounded fallback/single-flight及research优先节流。cold只清允许的可重建cache不删facts；TTL keys长期有界，cache miss不得改变语义。SSE可合并中间projection但需latest subject revision，策略accepted closed Kline不得coalesce丢失；此处验证义务不改MKT/COM-018权威。

## 系统配置与功能开关治理

### COM-101 查看有效配置、来源及历史快照

用途：解释当前或指定历史时刻的配置值来自哪里、为何生效及适用范围。

- V1 来源：[12G](../../../V1.0/QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md) §8–61/171–173/200–205/260–263，L399–1174、L2738–2782、L3129–3195、L4039–4100。
- 原文归属与关联：跨模块 ConfigCatalog／Resolver／Snapshot；COM-055/057 保护秘密，策略语义仍由 STR-005/006 的冻结版本决定。
- 原文性质与限制：V1 明确 code-first 注册键、类型／范围／允许来源／可变性与重载政策，按每键许可的确定优先级解释 effective value/source/revision。同用例观察一个不可变快照，历史可按 revision／time／hash 查询；只对相关行为参数生成规范指纹，不把 Secret、时间戳等掺入。系统配置不接管策略、风险、Live／Safety、晋升或秘密材料；仅安全展示 SecretRef。原文可选安全目录导出、建议 CLI 共用这些查询／变更语义，不新建独立业务功能。回测与 Paper 的经济模型仍冻结，不能中途读动态配置改含义。
- 证据：12G 全文及已有配置／策略／Paper 关联已对照；BKT/EXP/SHD/EVL/RSH的来源冻结与12E/C/F已有提取已对照，系统配置不改运行冻结输入，未做运行验证。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §92–107/218，L1641–1855、L3195–3207。配置页是typed目录／定义／有效值／来源与exact快照revision/hash、scope、mutability/reload及敏感展示，类型形式不逐项成为功能；Secret只按定义允许Ref，系统配置明确排除策略／Risk／Live／restriction／晋升／secret值。未知dynamic行为默认重启，不在浏览器猜热生效。

### COM-102 准备、校验并明确批准配置变更

用途：先看一组配置变化及影响，再形成可追溯的有效变更请求。

- V1 来源：[12G](../../../V1.0/QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md) §24–32/62–80/128–132/143–147/174–183/209–218/262–264，L666–781、L1175–1455、L2082–2184、L2344–2424、L2783–2901、L3232–3372、L4071–4112。
- 原文归属与关联：跨模块 ConfigChangeSet；COM-002/047/054 复用命令、审计与来源上限；容量政策 COM-097、worker 预算 COM-087 经本流程但不复制领域规则。
- 原文性质与限制：V1 typed form 只选注册键，diff 展示旧／新值、来源、范围、变更类别、reload 与 validation；检查类型、跨字段、环境、来源、安全上限，结果 PASS/FAIL/INDETERMINATE。生产敏感及需重启的变更 Human 批准，AI 可建议／草拟但不能批准激活，SYSTEM 仅预批准收紧；多人审批分工沿 COM-003 排除。禁止 raw property PATCH／任意 YAML／脚本或配置安全上限；不能改 Live／Risk／Promotion、启用 AI 生产副作用或放宽下单自动重试。未知 reload 按重启处理，DYNAMIC_RESTRICTIVE_ONLY 不允许借热更新放宽。生命周期与字段在本点定位，不逐个拆号。
- 证据：12G 全文已核实，个人明确批准能力待讨论；本轮没有实际批准任何配置。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §108–111/185–186/199，L1856–1926、L2752–2780、L2926–2941。按Definition typed编辑，列原值／目标值／expected revision/hash／change class与validation/approval，不以raw JSON或任意key PATCH绕过ChangeSet；capability来自后台，Forbidden generic change拒绝。

### COM-103 激活配置并核对各模块实际生效

用途：区分变更已批准、已持久化与所有必需模块已应用的状态。

- V1 来源：[12G](../../../V1.0/QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md) §81–91/147–149/175–176/192–199/219–221/227–232/249–258，L1456–1602、L2415–2449、L2798–2820、L3026–3128、L3373–3419、L3472–3561、L3916–4026。
- 原文归属与关联：跨模块 activation／convergence；COM-101 快照、COM-102 许可、COM-046/081 观察；restart-required 与 bootstrap file 改动走 12E 发布。
- 原文性质与限制：V1 核对 expected revision、批准与完整校验后一次事务提交全部键／单调 revision／审计，同基线竞争一胜一 STALE，同变更至多一次成功激活；提交后发布，listener 应用指定 revision。模块失败须暴露，不能撤销已提交事实或伪报 applied revision；必需模块收敛前不能声称生产生效完成，关键收紧未应用 fail-closed。需重启不由 API 偷偷 restart。启动缺必要配置、目录不符或关键漂移按政策关闭 readiness；DB 不可用不能以未知旧缓存开启 Live。部署期间生产 config 默认阻断，除非同一已批准 ChangeRequest；敏感 flag 默认阻断，研究 flag 推荐冻结，12E并发变更与重启关联见下文。
- 证据：12G 全文已核实；真实激活／并发／恢复测试未执行，与发布／灾备功能记录已对照，未据此验证实际流程。讨论：未讨论。

- 12E 关联补核：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §73–75/143–144/209，L1399–1437、L2434–2458、L3372–3383。动态 reload 仍需治理、指纹与验证，生产配置不可与部署竞争（同 ChangeRequest 除外）；需重启转 COM-115，配置激活与部署不混作一次成功。ChangeRequest 与 ConfigChangeSet 绑定细节仍缺，见 COM-112。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §112–120，L1927–2019。原子激活全部或无，持久成功与模块appliedConfigRevision收敛分别显示；CONVERGED/PARTIAL/FAILED/UNKNOWN不能混为已生效，收紧只部分应用为critical问题。需重启可生成正式变更／部署要求，不偷偷restart。

### COM-104 用新的配置修订恢复旧值

用途：在变更出现问题时有记录地恢复兼容的旧配置，而不改写历史。

- V1 来源：[12G](../../../V1.0/QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md) §92–95/130/239，L1603–1650、L2124–2139、L3635–3653。
- 原文归属与关联：跨模块 ConfigRollback；COM-102/103 复用校验／批准／激活／收敛，COM-101 保留历史。
- 原文性质与限制：V1 回滚生成更高的新 revision 并恢复选定旧值，不倒退 revision、不改旧 snapshot；仍验证当前 Catalog／schema 兼容性及生产敏感 Human 许可。恢复配置不清除已锁定安全原因，Live ReArm 另行处理。功能开关恢复旧状态用新 flag version，归 COM-106。
- 证据：12G 原文已核实；配置回退沿当前Catalog/schema重校验；涉及应用兼容则走COM-117/219，原值存在不证明当前可用。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §97–99/185，L1707–1748、L2752–2768。配置回退使用新单调revision，保留历史快照，不倒退修订；与部署rollback路径分开呈现。

### COM-105 发现并调查配置漂移与未收敛

用途：找出批准快照、运行环境和模块实际应用之间的差异，再走受控纠正。

- V1 来源：[12G](../../../V1.0/QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md) §133–142/184–195/233–235/240/242/246，L2185–2343、L2902–3078、L3562–3599、L3654–3671、L3690–3705、L3858–3884。
- 原文归属与关联：跨模块 ConfigDrift／Health；COM-103 收敛、COM-066/069 告警事故，10D 保持限制与 ReArm 权威。
- 原文性质与限制：V1 对照批准快照、bootstrap/env、部署指纹和模块 revision，分类 SOURCE/VALUE/REVISION/MODULE_CONVERGENCE/UNREGISTERED/MISSING_REQUIRED；严重度按键政策。检查缺失不当正常，Health 不等于 Live readiness；关键放宽／未应用收紧可关闭就绪并请求 10D 限制，不自动覆盖源配置。配置恢复可恢复告警，但不自动清除锁定原因或 ReArm。12G 建议 CONFIGURATION incident type，若 12D 尚无则需正式扩展，本轮不把建议写成已完成目录变更。恢复后仍核 environment／bootstrap／SecretRef／部署兼容，恢复后的配置核验归COM-123，不能因此继承旧Live许可。
- 证据：12G 全文及既有 12D/10D 关联已对照，事故类型适配仍未决。讨论：未讨论。

- 12E 关联补核：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §69–75/247–251/383，L1350–1437、L3806–3876、L5023–5038。部署漂移 EXPECTED/UNAPPROVED/INDETERMINATE 是审批分类，12G SOURCE/VALUE 等是差异类型，分开显示不互相替换。未经批准漂移阻止部署完成，按影响请求限制，不自动覆盖；14J的显示分类与12E批准分类仍未定义完整共同投影，见下文。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §121–126，L2020–2088。展示期望／观察revision/fingerprint、差异type、时间／reason，不静默纠正或覆盖源；安全放宽漂移由backend按policy关就绪／请求限制，恢复不解latch。14J列12G六类差异，12E EXPECTED/UNAPPROVED/INDETERMINATE审批分类的共同展示契约未进一步展开。

### COM-106 建立、批准并解释功能开关版本

用途：以明确范围和版本控制可选能力，并知道一次判断为何为 ON 或 OFF。

- V1 来源：[12G](../../../V1.0/QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md) §96–112/116–132/162–170/177–183/196–198/206–218/222–224，L1651–1891、L1936–2184、L2621–2737、L2821–2901、L3079–3118、L3196–3372、L3420–3449。
- 原文归属与关联：跨模块 FeatureFlagDefinition／Version／Evaluator；COM-101/102 提供配置背景，COM-054 来源上限，COM-107 管退出。
- 原文性质与限制：V1 注册且有版本的 OFF/ON，DRAFT/ACTIVE/RETIRED；ACTIVE 后不改，回退新建版本，同键／范围至多一个 active。本地确定性评价绑定 revision 与版本并说明原因，未知／缺失默认 OFF，只有明确安全定义例外；无随机、百分比、用户或策略实验 targeting。范围可 GLOBAL/ENVIRONMENT/INSTALLATION/MODULE；原文先列 specificity 又建议每定义只允许一个 scope kind，组合歧义尚未被正式消除，不自行批准实现选择。生产敏感 Human 批准；ON 不授予身份权限、不启 Live、不改风险／Champion／旧仓位／历史结果，策略逻辑变更必须新 StrategyVersion。不得因配置可热更新就改变研究冻结模型。
- 证据：12G 全文已核实；12A Actor上限、BKT/EXP/SHD冻结输入及12E并行变更已关联；开关ON不增加权限或改变已冻结运行。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §127–146/187/200/219，L2089–2295、L2781–2792、L2942–2956、L3208–3219。开关页用注册definition／version／scope／ON/OFF，不提供percentage/random/user/strategy targeting；生产缺失未知／过期OFF，敏感激活个人批准。ON不启Live／授权／改风险与决策语义，策略逻辑变化要新STR版本；到期／退役目标／年龄可查，scope组合歧义仍沿12G待明确。

### COM-107 处理开关到期与退役提醒

用途：避免临时开关长期遗留，并在到期时可解释地关闭其可选能力。

- V1 来源：[12G](../../../V1.0/QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md) §113–117/129–132/177/225–226/236/241，L1892–1967、L2104–2184、L2821–2839、L3450–3471、L3600–3611、L3672–3689。
- 原文归属与关联：跨模块开关生命周期；COM-106 维护版本，COM-058/QspClock 决定到期时刻，COM-081/088 关联提醒／有界扫描。
- 原文性质与限制：V1 expiresAt <= now 评价 OFF 并告警，有界 expiry job 不替代每次评价的过期检查；退役目标与陈旧开关提醒可见，后续经发布移除旧代码路径，保留治理历史。SYSTEM 处理到期不因此获得批准／开启生产敏感开关能力；Human 退役所需个人确认保留，旧多人分工不继承。本轮只提取能力，不退役任何实际功能或执行代码清理。
- 证据：12G 全文已核实；12F治理历史保护与12E新产物发布已关联；代码移除属于后续获准实现，不删除治理记录。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §138–146，L2190–2295。生命周期从OFF介绍到明确激活／核验／正式路径与旧代码移除／退役，页面可看expiry和retirementTarget并发正式retirement request，不把无期限toggle当默认永久需求。
- 12M时间关联：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §87–88/206，L1430–1473、L2960–2967。配置／开关expiry须明确QspClock或跨实例shared authority；不能让不同worker本机偏移产生不一致生效。时间语义见COM-190，具体过期动作仍归本点。

### COM-108 在目录变化时校验并迁移配置

用途：升级配置定义时明确处理旧键、改名和类型变化，避免静默误用旧值。

- V1 来源：[12G](../../../V1.0/QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md) §150–161/193–195/227–235，L2450–2620、L3043–3078、L3472–3599。
- 原文归属与关联：跨模块 code-first Catalog／ConfigSchemaMigration；COM-101 来源解释、COM-105 漂移，12E 负责版本发布与重启。
- 原文性质与限制：V1 Catalog hash 不符先校验／迁移，deprecated 仍兼容可 warning，已删除键作为 UNREGISTERED 漂移不静默忽略。仅 typed 的 rename/copy/default-if-absent/enum-remap/safe-type/remove-deprecated 等迁移，不执行任意脚本，无法安全转换 FAIL、不猜值。ReleaseManifest／DeploymentPlan 记录预期 catalog/schema/config hash，部署后核实 observed revision/fingerprint/convergence；备份含元数据／快照而非 Secret 值，还原不免兼容校验。
- 证据：12G 全文已核实；12E/C发布与恢复关系已对应COM-115/116/123，ConfigBundle与Catalog/Snapshot的精确绑定仍见下文，不以本点声称迁移可运行。讨论：未讨论。

- 12E 关联补核：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §32–33/65–75/91–93/111–119，L747–792、L1289–1437、L1664–1711、L1990–2134。发布绑定 schema/config，启动及部署后核验见 COM-115/116。12E ConfigBundle 与 12G ConfigSnapshot／Catalog 的具体绑定契约未完整定义，保留关联缺口。

## 发布产物、运行变更与部署恢复

### COM-109 追溯不可变发布产物及当前运行版本

用途：确认运行中的前后端究竟是哪份构建产物，并追溯来源与验证证据。

- V1 来源：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §8–22/32–37/163–180/201–203/220–227/378–379/391–394，L395–633、L747–856、L2723–2960、L3300–3327、L3478–3574、L4943–4972、L5135–5175。
- 原文归属与关联：跨模块 BuildIdentity／Artifact／ReleaseManifest 与安全版本观察；COM-047/057 保护记录，COM-110 管发布准入。
- 原文性质与限制：V1 固定 commit、build provenance、依赖解析／lockfile／base image 与 exact digest，生产默认拒绝 dirty build、要求 CI provenance，不在生产现场 rebuild 或挂源目录。构建一次按同 digest 跨环境推进，tag／humanVersion 仅人类别名；不强制逐字节可复现。SBOM 推荐、格式可选，安全扫描证据可关联；包字节放 artifact store、不塞业务 DB。展示精确运行 revision、schema、配置指纹与 startupGeneration；浏览器旧前端与后端不兼容应提示 reload／兼容处理，不靠旧 UI 擅发命令。发布记录不硬删，当前运行／回退目标／事故所需产物受保留保护；12F 政策见 COM-127/128，产物清理需12F引用／hold检查并保留回退及DR exact bytes，实际可删条件见COM-128/133。
- 证据：12E 全文及已读 12G/J/H/D、10D 相关边界已对照；12C/F备份与生命周期、10F投产、14J/N/Q界面及13D/E/12N后续证据已关联，具体差异见各点，原开发／测试／发布命令未执行。讨论：未讨论。

- 12F 关联：发布／部署、事故与恢复记录作为治理数据受版本化保留政策保护，不能仅按日志短期轮转；当前运行／回退引用仍须保护。清理应核当前部署、回退、DR、事故与治理证据引用；不能只按age删除，具体引用检查实现仍未验证。 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §185–188，L2979–3028。
- 10F关联：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §8–22，L309–542。ProductionRelease状态CANDIDATE/ACCEPTANCE_RUNNING/ACCEPTED/REJECTED/DEPLOYED/RETIRED与12E ReleaseCandidate/Release并非同一生命周期；保留用途和exact artifact/manifest/environment来源，状态映射未统一，不另建重复发布功能。环境fingerprint还绑定DB/account等身份且不含secret。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §11–25/210–212/215，L568–774、L3111–3135、L3156–3169。发布目录／详情独立呈现Candidate与Release、exact source/digest／dirty build／provenance／SBOM／quality/security／在用部署和撤销记录；可短显hash但完整复制，不用latest或tag当生产身份。UI不构建或改生产源码、不同环境不重复build；14J SBOM至少字段与12E推荐性质保留，12N正式要求已补核见下文，保留与12E推荐表述的性质差异。
- 12I接口关联：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §225–236，L3314–3463。release manifest保留apiMajorVersion／openApiSpecHash／sseCatalogVersion，API major独立于app release/schema/策略版本；runtime catalogHash仅诊断，hash不同不必不兼容。实际兼容检查由COM-192，部署后核预期schema hash与前后端支持。
- 14N平台界面补核：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §41–59/71–85/113–118/155–156/170–184/196–203，L986–1267、L1404–1602、L1951–2025、L2484–2548、L2737–2907、L3068–3176。运行清单按runtimeInstance/processGeneration展示backend自报identity与release/deployment registry的expected/observed build/artifact/image/runtimeRevision/schema/config；APPLICATION默认monolith，WORKER/ACCEPTANCE仅真实隔离才列。RuntimeRevision指策略实现，不等app/config；浏览器静态frontendBuild无生产Node就不捏造Node进程。状态STARTING/RUNNING/DEGRADED/STOPPING/OFFLINE/UNKNOWN、heartbeat非orchestrator/liveness权威。drift NONE/DETECTED/RECOVERING/RESOLVED/UNKNOWN来自后台，与expected摘要不同需证据，UI不归一化/修复/回退；后台可依规则阻deployment/readiness或关联Incident。构建页只读clean/source/tools/依赖/provenance/复现证据，不Build Now或Rebuild；同commit不证明复现，byte-identical/functional-equivalence等14N视图等级与12N正式复现类别的差异见COM-238。12N正式要求SBOM，与12E推荐及14N必备视图存在要求强度差异，不把页面字段当取舍批准。
- 12N供应链核心补核：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §1–3/33–73/118–130/166–187/209–221/226–236，L27–275、L715–1244、L1793–1981、L2446–2734、L3018–3181、L3233–3389。12N完整BuildInputManifest绑定clean source/descriptor/lock/Dockerfile/config/生成器输入输出及base/toolchain/env，jOOQ绑Flyway schema、OpenAPI绑spec hash；构建UTC/locale固定，工具/CI action/runner可固定则immutable，不可完全固定则明确兼容限制。每次rebuild新buildId，即使同commit/同digest；digest相同仅字节相同，不是同Release批准。构建一次测试后晋级exact bytes；环境运行配置外置，前端若必须env build-time配置则不同digest分别测试治理。production approved CI-only、Human local不能正式发布是V1原限制，和DIR-001个人本地的实际工具适用性仍待讨论，不假定必须云平台或已批准排除本地构建。详细复现COM-238、跨registry晋级COM-239；startup仅safe summary，详细provenance受个人认证保护，不需另部署runtime agent。
- 14Q前端运行补核：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §6–16/48–61/235–245/246–255，L406–584、L980–1130、L3122–3248、L3249–3365。FrontendBuildIdentity绑定exact source/tree/toolchain/lock与bundleManifest/entry/CSS digest，runtime嵌入安全build/source/hash/loadedAt；同commit不等same build。machine-readable manifest为assets/chunks/relations/sizes/hashes，不含source/secret/private path；bundle report含gzip/可选brotli、dependency贡献/baseline差异但不替SBOM。production dist无dev mock/failpoint/auth controls，frozen统一lock、受控source-map；此排除仍未解释13B frontend同exact产物验收的failpoint机制，不假已解。新frontend digest和browser/perf policy变更须重核证据适用，依赖/框架升级同时核bundle/安全/a11y/浏览器。

- 15C构建基线关联：[15C](../../../V1.0/QSP-15C-M0-Repository-Bootstrap与Build-Baseline-Execution-Spec-v1.0.md) §140–175，L2281–2807；§263–267，L3999–4061。本地开发可真实标DIRTY或UNKNOWN，不捏造SHA，也不把其当正式生产Release；无app image时无须虚构image digest。稳定输入身份hash与每次构建实例分开：原建议BuildInstanceId / ReproducibleBuildKey，或规范化／排除volatile builtAt后求稳定input hash；与12N每次rebuild新buildId并不相互替代。相同输入hash不证明exact bytes相同，复现比较仍见COM-238。M0报告不是正式Release Evidence Pack，技术版本与旧实施阶段不在本轮采纳或执行。

- 15P实施对照与原文差异：[15P](../../../V1.0/QSP-15P-M13-Production-Governance-Foundation-Execution-Spec-v1.0.md) §22–26/133–144/206/222，L635–719、L2102–2240、L3273–3402、L3632–3644。§26写rebuild同时new BuildIdentity/new artifact digest，而§136/222按每次构建实例绑定实际摘要，REQ-007又给exact bytes/provenance证明同一retained artifact的例外；12N允许不同buildId产出相同digest。保留为“构建实例、字节身份和旧产物复用如何命名”的原文差异，不把必然新摘要当事实。exact retained bytes跨环境晋级／回退仍对应COM-239/117，未因同commit或同digest继承批准。

### COM-110 验证并批准发布候选进入目标环境

用途：把确切产物与测试、安全及迁移证据绑定后，明确是否允许进入部署流程。

- V1 来源：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §23–37/163–175/184–194/202–203/379/402，L634–856、L2723–2885、L3004–3195、L3310–3327、L4957–4972、L5841–6050。
- 原文归属与关联：跨模块 ReleaseCandidate／Release／EnvironmentPromotionRecord；与 strategy 晋升分开，COM-115 才实际部署。
- 原文性质与限制：V1 候选 DRAFT 可编辑，进入 VALIDATING 冻结核心 artifact refs；READY 需所要求的后端／前端／集成、安全、digest、迁移与 manifest 证据。生产 Release Human 批准，APPROVED/ACTIVE 定义不可变；ACTIVE 表示至少一个受控环境在运行，不表示 Live。环境推进复用相同产物并绑定该环境所需证据，hotfix 为新候选／新发布而非改旧产物。旧多角色审批分工按 COM-003 排除；个人放行与 AI 无生产批准权保留，本轮仅记录能力、未作任何实际发布批准。
- 证据：12E 全文及已读 12G/J/H/D、10D 相关边界已对照；12C/F备份与生命周期、10F投产、14J/N/Q界面及13D/E/12N后续证据已关联，具体差异见各点，原开发／测试／发布命令未执行。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §15–18/26–30，L619–688、L775–836。质量／安全证据绑定candidate/artifact，policy例外展示scope/reason/批准来源/到期，过期不当PASS；Quality PASS不代替验收或当前就绪。Candidate和Release正式枚举与12E对应，不按页面另建发布状态。
- 12B关联：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §249–252，L3278–3320。12B要求依赖版本管理／已知高危漏洞扫描hook，production critical默认阻断且有明确waiver record；原文此处不建完整漏洞治理或指定厂商，12N具体门槛与有界例外见COM-225/226/237，不能凭该概述自动豁免其他不可豁免投产条件。
- 14M验收界面关联：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §144–145/215–216，L2415–2439、L3376–3394。Release Review绑定exact candidate+ValidationGateHash+EvidencePackHash；14M只显示批准关系与可用ProductionHandoffManifest/ReleaseSignoff链接，审批仍14J/12E职责，不在验收页偷偷批准／部署／生产验收或GoLive。13D/E映射见下文，验证、退出、交接与发布批准分别有主位置。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §204–221/281–286/320–324，L3257–3472、L4351–4428、L4779–4830。exact artifact的SystemAcceptanceGateRef作为release证据，与Quality/SupplyChain/Performance依policy组合，Human发布批准仍独立；ProductionAcceptance可引用、12P验证归属已部署artifact及动态证据，不重复全系统验收或自动enable。旧CI/staging岗位和流程适用性按DIR-001待讨论，不自动成为个人产品审批层。
- 13D正式验证补核：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §169–174/257–259/284–291/315–317，L2559–2659、L3661–3681、L3938–4038、L4330–4363。13D要求12E Human release approval同时绑定candidateId/ValidationGateHash/EvidencePackHash；新exception、新artifact或新selected evidence使旧批准STALE，不从验证PASS自动批准／部署／Live。批准前新CVE可使证据过期重评，批准后新CVE另current exposure/security evaluation不改历史已知事实；stale/revoked pack不能审批。13D§171建议candidate DRAFT→VALIDATING→READY与12E正式状态仍须显式映射；pack正式publish是否Human由COM-213保留原文差异。
- 13E发布准备补核：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §6–7/115–124/185–192，L403–440、L1934–2079、L2937–3028。13E要求12E Release引用ExitDecision/HandoffAcceptance/ValidationGate/EvidencePack，Exit或handoff通过仅具备进入发布部署治理的资格，不是Release批准或Deployment授权。§118明确复用12E状态机，可validationReady/handoffReady/releaseEligibility元数据表达，不另造冲突READY状态，回应13D建议状态映射；是否保留多层个人确认仍未讨论，COM-215/221只提取来源。组织多岗位签字按COM-003排除，不能据此删除兼容性／风险／exact evidence信息。

### COM-111 退役或撤销不再适合部署的发布版本

用途：阻止有问题的产物被新部署，同时保留当前运行实例的明确处理决定。

- V1 来源：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §27–31/171–175/243–244，L700–746、L2813–2885、L3759–3785。
- 原文归属与关联：跨模块 Release 生命周期；COM-109 保留产物证据，COM-069/112 处理在用版本问题。
- 原文性质与限制：V1 RETIRED 不再推荐新部署、历史可运行；REVOKED 因安全／完整性问题禁止新部署。已运行被撤销版本发告警，由 Human 事故／变更决定是否下线，不自动 kill 进程，不自动改为其他产物。撤销、退役不是删除发布历史或自动确认某产品功能取消。
- 证据：12E 全文及已读 12G/J/H/D、10D 相关边界已对照；12C/F备份与生命周期、10F投产、14J/N/Q界面及13D/E/12N后续证据已关联，具体差异见各点，原开发／测试／发布命令未执行。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §18–21，L674–739。REVOKED禁止新部署但不自动移除运行实例，页面显示当前部署数／环境和撤销历史，后续沿事故／变更处理，不隐含kill或回退。

### COM-112 准备并批准有明确影响的运行变更

用途：记录为什么改、影响什么、何时执行、如何验证和失败后如何处理。

- V1 来源：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §38–55/56–64/138/143–152/184–196/204–212/226–233/380，L857–1131、L1132–1288、L2365–2394、L2434–2596、L3004–3238、L3328–3409、L3550–3647、L4973–4990。
- 原文归属与关联：跨模块 ChangeRequest／Approval／Window／MaintenancePlan；COM-102 管配置项变更、COM-114/115 管迁移部署，COM-068 静音与 TRD-055 维护各自保留。
- 原文性质与限制：V1 区分应用、配置、schema、基础设施、观测、安全和紧急修复的运行风险，不能代替市场风控或 Strategy/Risk/Secret/Live/DR 专项批准。生产批准绑定 changeHash，内容变化旧批准失效，已批准核心内容须新修订或新请求；窗口持久时间 UTC，维护与静音独立。个人可以请求／批准／执行但不可冒充四眼审批。紧急修复可缩短窗口／评审安排，仍需 exact artifact、Human、回退、记录及验证，事故中修复明确链接 incident。技术 Live flag true 仍不能启 Live；clientOrder namespace／endpoint 变化核碰撞、历史恢复与环境兼容。12E 将 config 经 ConfigBundle→ChangeRequest，12G 动态 DB 配置经 ConfigChangeSet；两者 ID／审批绑定关系未完整说明，不能默认双重审批或自动互认。
- 证据：12E 全文及已读 12G/J/H/D、10D 相关边界已对照；12C/F备份与生命周期、10F投产、14J/N/Q界面及13D/E/12N后续证据已关联，具体差异见各点，原开发／测试／发布命令未执行。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §31–42/180/216，L837–1013、L2701–2711、L3170–3182。变更页面列类型／风险级／当前与目标状态／exact changeHash／环境／refs／backup／核验／rollback或forwardfix，批准与执行分开；变更后由后台判STALE。加入configChangeSetRef明确关联12G对象，但仍未完整定义ConfigBundle与ChangeSet的审批互认／消费；不据引用擅设双重批准。紧急变更不免digest／identity／audit／postverify，多人岗位分离按DIR-001排除。
- 13E发布准备补核：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §79–90/115–124/138–153/185–186，L1423–1576、L1934–2079、L2252–2465、L2937–2965。13E运行准备包可预填ChangeRequest/DeploymentPlan的artifact/migration/rollback/runbook/expected config，仍形成12E immutable计划及个人明确批准；窗口是建议／约束非自动调度。production base变更后重评，不能沿用旧兼容性；部门owner矩阵／separation of duties已排除，个人安排窗口/必要在场/回退决定点不据此删除。

### COM-113 设置变更冻结并记录必要的紧急例外

用途：在灾备、重大事故或计划窗口阻止普通生产改动，保留有理由的人工例外。

- V1 来源：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §139–142/229–233/245–246，L2395–2433、L3595–3647、L3786–3805。
- 原文归属与关联：跨模块 ChangeFreezePolicy；COM-112 变更、COM-115 执行前检查，COM-054 限定来源能力。
- 原文性质与限制：V1 可按生产应用／schema／配置设冻结，活跃 DR、关键事故或计划冻结阻止非紧急变化；执行前重查。紧急 override 必须 Human、原因与审计，AI 不可 override；EMERGENCY_FIX 保持验证与安全条件，不是恢复实盘捷径。仅明确例外与完整绑定的变更可继续，未替用户批准任何冻结或例外。
- 证据：12E 全文及已读 12G/J/H/D、10D 相关边界已对照；12C/F备份与生命周期、10F投产、14J/N/Q界面及13D/E/12N后续证据已关联，具体差异见各点，原开发／测试／发布命令未执行。讨论：未讨论。

### COM-114 校验并明确执行数据库迁移计划

用途：在改变 schema 前确认兼容性、资源与恢复条件，并核验实际迁移结果。

- V1 来源：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §63–64/76–90/210–212/225/235–240/268/374–377/399，L1255–1288、L1438–1663、L3384–3409、L3538–3549、L3661–3731、L4097–4115、L4890–4942、L5659–5680。
- 原文归属与关联：跨模块 DatabaseMigrationPlan／Flyway；COM-094/098 保留 DB 资源和维护计划，COM-117 评估应用回退，12C 管真正 restore。
- 原文性质与限制：V1 计划冻结 from/to、版本、锁／重写风险、预估时长、验证与回退语义；UNKNOWN 生产拒绝，DESTRUCTIVE 需明确高风险人工审查、新鲜已验证备份与 Runbook。Flyway 为迁移事实来源，validate 通过、使用同 Release migration bundle，迁移是显式步骤，不偷偷在生产启动中执行；原文推荐生产 auto-migrate=false。一次一个迁移，审批不持长 DB 锁。重迁移可拆 prepare/backfill/validate/switch/cleanup，backfill 幂等、可重启、有界；不强制所有迁移零停机。失败／超时／部分迁移记录 FAILED 并调查真实 Flyway 状态，不自动 repair 或盲目启动；验证 history/schema/索引约束／关键不变量及应用兼容。
- 证据：12E 全文及已读 12G/J/H/D、10D 相关边界已对照；12C/F备份与生命周期、10F投产、14J/N/Q界面及13D/E/12N后续证据已关联，具体差异见各点，原开发／测试／发布命令未执行。讨论：未讨论。
- 10F关联：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §45–55，L866–999。验收核manifest支持的运行时／DB版本及migrationSet，validate与隔离克隆dry-run记录锁／时长／大表影响；不假定自动down migration，禁止普通上线删除权威交易表／历史。12E允许有审查的DESTRUCTIVE分类并不等于10F允许普通上线删交易事实，例外处理仍须明确而非借技术分类放行。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §70–83/183–184，L1376–1542、L2738–2751。迁移页显示from/to、计划hash、compatibility、锁/WAL/磁盘空间/连接压力／backup与validate结果；UNKNOWN生产拒绝，显式批准执行，可先prepare再部署，backfill有界可恢复。不提供Flyway repair／盲down migration／任意SQL入口，兼容性由backend证据而非UI猜测。
- 13E发布准备补核：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §48–66/138–153，L1028–1264、L2252–2465。迁移handoff列exact set/from/to、lock/WAL/storage headroom、backup/窗口/验证/rollback；敏感迁移成本UNKNOWN阻断，不把SMALL/MEDIUM/HEAVY当秒数保证。13E仅交代期望与计划，不执行、不auto Flyway repair、不重写12E顺序；部署前比较当前base，已有migration验证不证明任意生产规模/窗口安全。

### COM-115 按冻结计划执行受控重启部署

用途：在当前环境和前置条件匹配时，把确切产物安装到目标环境并保留步骤证据。

- V1 来源：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §6–7/50–64/91–110/192–194/206–225/229–237/252–257/263–265/374–377/381/398，L336–394、L1041–1288、L1664–1989、L3129–3195、L3350–3549、L3595–3696、L3877–3956、L4026–4061、L4890–4942、L4991–5007、L5618–5658。
- 原文归属与关联：跨模块 DeploymentPlan／Run／typed executor；COM-112 审批、COM-114 迁移、COM-116 验证；恢复复用 COM-093、ACC-005 和 TRD-021/056。
- 原文性质与限制：V1 默认 CONTROLLED_RESTART；BLUE_GREEN 标为 UNSUPPORTED，不当本轮产品取消决定。冻结 planHash 与 exact artifacts/current runtime/schema/config，执行前不符拒绝；检查备份、空间/WAL、秘密引用、事件、观测等。每环境一个部署，typed 已注册步骤、已知 Compose 模板或适配器，不接任意 shell/SQL；UI 不可用时有等价 CLI，生产确认参数不替代批准。Human 发起、SYSTEM 仅代执行固定已批准步骤，不批准／改计划／启 Live。部署默认 Live DISABLED，停止新的应用侧生产变更并保存恢复点，不 cancel-all；启动 guard 后恢复对账，失败保持／收紧限制并留事故证据，required step 不静默跳过。锁恢复需 expired 且无活动 worker，强制操作 Human＋原因＋审计；lease 过期本身不证明 worker 死亡。§94 先 acquire lock，§398 则在维护／备份校验之后，两序列的统一锁定时机仍待明确。
- 证据：12E 全文及已读 12G/J/H/D、10D 相关边界已对照；12C/F备份与生命周期、10F投产、14J/N/Q界面及13D/E/12N后续证据已关联，具体差异见各点，原开发／测试／发布命令未执行。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §43–66/181–182/198/217，L1014–1351、L2712–2737、L2910–2925、L3183–3194。部署页展示不可变plan和expected release/schema/config、precheck PASS/FAIL/INDETERMINATE、新鲜backup与restore verification分列、维护及Live要求、typed steps和真实timeline。生产不可判阻断，CONTROLLED_RESTART不叫零停机；需要禁Live时导航正式安全页，不能隐含cancel-all／arm／enable。14J PLANNED/SUCCEEDED/ROLLBACK_REQUIRED/INDETERMINATE显示例须与12E §100 CREATED/COMPLETED/ROLLBACK_PENDING等正式Run态适配，不改后台枚举；未知结果先查持久事实。
- 14Q前端运行补核：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §62–70/192–208/267–281，L1131–1236、L2619–2795、L3490–3641。静态发布contract：hashed JS/CSS/image immutable cache，HTML no-cache/must-revalidate非immutable，新HTML可见前新assets齐备；bounded old-asset grace按最长tab期或明确reload策略，非无限保留。前后端非原子切换需grace内兼容matrix；HTML/JS共享build marker，不符INCOMPATIBLE，hash/manifest mismatch为fatal integrity并禁critical UI，无unversioned app.js兜底。API敏感no-store与静态缓存分开，V1无ServiceWorker/PWA/offline mutation queue；gzip统一budget、brotli可选，HTTP2/3仅优化，不新建部署技术要求。用户旧tab恢复主点COM-245。

### COM-116 核验部署实际结果并刷新投产证据

用途：证明运行环境与目标一致，区分部署完成、证据有效和真正允许实盘。

- V1 来源：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §111–119/153–162/176–182/234/241–242/258–262/381–388/398，L1990–2134、L2597–2722、L2886–2991、L3648–3660、L3732–3758、L3957–4025、L4991–5105、L5618–5658。
- 原文归属与关联：跨模块 PostDeploymentVerification／ReleaseHealth；COM-115 部署，COM-048 观察实盘状态，10F正式验收见COM-167–172，部署结果不等实盘许可。
- 原文性质与限制：V1 验证 exact runtime/artifact/schema/config、安全、DB/Redis、行情／私有流恢复、账户对账／UNKNOWN 已知或解决、风险可用及观测／前后端兼容。PASS/FAIL/INDETERMINATE 不把未知当通过；Deployment COMPLETED、PostVerification PASS 与完整证据才 Change COMPLETED。短观察窗口证明运行一致，不宣称长期 SLO 已验证。部署或回退改变 startupGeneration 等事实，使旧 exact-build Acceptance STALE，首次／升级／hotfix 均刷新动态证据；PASS 仍不启 Live 或 arm guard，后续 Human 生产许可独立。近期变更可以是 incident 证据但不自动是根因，SSE 只投影。
- 证据：12E 全文及已读 12G/J/H/D、10D 相关边界已对照；12C/F备份与生命周期、10F投产、14J/N/Q界面及13D/E/12N后续证据已关联，具体差异见各点，原开发／测试／发布命令未执行。讨论：未讨论。
- 10F关联：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §176–186/226–233，L2504–2648、L3182–3315。部署后验证沿原能力，完整实盘验收/新鲜证据/个人授权新增主点COM-167–172；两种PASS不等，环境/配置/产物改变不能静默继承旧上线许可。
- 14N平台界面补核：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §51–59/119–136，L1142–1267、L2026–2247。RuntimeRevision/drift/诊断发现是当前运行证据入口；JVM/module READY、DB连接和gateway健康均不能代替正式PostDeploymentVerification或LiveReadiness。预期digest A实测B不得UI标正常；发现可链接发布/事故/容量，但无自动修复或deployment入口。
- 12L性能核心补核：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §205–213/329–339，L3273–3390、L4883–5042。12L部署后仅可能低速/有界/只读无破坏smoke，专用PerformanceProductionSmokePolicy V1默认allowed=false；没有自动heavy stress/soak或synthetic订单。专用non-production lab UI触发原文“未来/现在可选”，不据此开放生产stress API或宣称已获启动授权。
- 12N供应链核心补核：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §214–232/274–276，L3092–3337、L3846–3898。actual digest与ReleaseManifest不符是critical governance/security signal，最终SEV按12D，不能自动rebuild修复；调查registry/promotion/deployment/provenance后安全地重部署exact已批产物。10F核actual授权digest、SBOM/provenance、scan freshness、无不可豁免项和有效例外。新CVE进入当前exposure review，不直接默许旧acceptance永远有效。

### COM-117 评估兼容性后回退应用或选择其他恢复路径

用途：变更失败时明确可否运行旧产物，避免错误地倒退数据库或隐瞒恢复风险。

- V1 来源：[12E](../../../V1.0/QSP-12E-Release-Deployment与Change-Management-v1.0.md) §120–137/172/234–242/269/382–384/400，L2135–2364、L2831–2844、L3648–3758、L4116–4130、L5008–5050、L5681–5700。
- 原文归属与关联：跨模块 RollbackPlan／CompatibilityEvaluator／Run；COM-104 配置回退、COM-114 schema、COM-116 回退后验证，12C restore 独立。
- 原文性质与限制：V1 每个生产 change 预备回退计划，区分 APPLICATION_ONLY/CONFIG_ONLY/APPLICATION_AND_CONFIG/FORWARD_FIX/RESTORE_REQUIRED。旧应用必须兼容当前 schema，确定性评估 ALLOW_APPLICATION_ROLLBACK/FORWARD_FIX_REQUIRED/RESTORE_REQUIRED/INDETERMINATE，不能盲目 down migration 或因 SLO 告警自动回退。生产 Human 明确发起，部署精确旧产物或另建修复 release；数据库必须还原则转 12C，不伪作普通 rollback。回退后核 runtime/schema/config/health/对账/观测、刷新验收，仍 Live DISABLED；失败保留事故与限制。恢复旧配置仍走 COM-104 新 revision，ConfigBundle与ConfigSnapshot具体审批／消费映射在12E/12G/14J仍未完整定义。
- 证据：12E 全文及已读 12G/J/H/D、10D 相关边界已对照；12C/F备份与生命周期、10F投产、14J/N/Q界面及13D/E/12N后续证据已关联，具体差异见各点，原开发／测试／发布命令未执行。讨论：未讨论。
- 10F关联：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §168–175，L2398–2503。必须有production-like回退演练；旧app不能读新schema时除已演练backup-restore停机方案否则上线失败。应用／配置回退与EVL-010 Champion回退分别记录，不能丢Order/Fill/Position/Portfolio/risk/audit。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §84–91，L1543–1640。按后台allowed modes展示应用／配置／组合／forwardfix／restore，旧app不兼容当前schema禁应用回退，restore仅导航12C；SLO告警进入个人复核，不自动回退，回退成功仍不启Live。
- 13E发布准备补核：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §48–66/138–148，L1028–1264、L2252–2390。回退准备须核previous approved exact bytes可取、旧config与新schema兼容；存在旧包不等safe rollback，也不能重build旧commit替旧产物。DESTRUCTIVE默认可能无法app rollback，需FORWARD_FIX或RESTORE_REQUIRED明确路径；backup何时创建／核验与DR/lifecycle重放/对账/完整性条件显式，不拿旧backup或restore做快捷回退。compatibility预评归COM-219，实际回退／restore仍12E/12C。
- 12K质量核心补核：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §412–425，L5889–6058。声明application rollback兼容前须实际new schema→old app启动/关键读取验证，未测不能compatible；upgrade还覆盖retention holds/tombstones、旧job payload typed拒绝/reconcile、旧API幂等记录、config migration和archive/AI schema支持范围。具体测试义务不新建回退功能或自动执行迁移。
- 12N供应链核心补核：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §188–195/226–236，L2735–2819、L3233–3389。rollback与DR都需保留的approved exact artifacts，不能假设旧commit未来还能build或包仓库仍存在。release artifact/SBOM/provenance生命周期及scan/exception历史按12F保护至release/DR/audit允许，不仅保代码；旧依赖撤回不妨碍取已保留产物。正常包repo不可用只阻新build不应阻当前运行，不自动切随机mirror。

## 备份、隔离还原与灾备切换

### COM-118 配置恢复目标、备份政策和独立存储

用途：明确可接受的数据损失与恢复时长，并据此安排备份及安全存储。

- V1 来源：[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §6–18/31–51/69–70/293–296/304–311，L301–486、L683–958、L1178–1201、L4146–4195、L4284–4367。
- 原文归属与关联：跨模块 RecoveryObjectiveProfile／BackupPolicy／RepositoryProfile；COM-088/090 定时安排、COM-055/057 秘密与路径保护。
- 原文性质与限制：V1 生产明确 RPO/RTO、频率、WAL 要求、恢复点数量／年龄、演练频率和版本，不硬编码 SLA、不保证零 RPO/RTO。支持 LOGICAL_SNAPSHOT 与 PHYSICAL_BASE_WAL 契约，生产推荐 physical+WAL；备份可由外部 scheduler／CLI 触发，不依赖主应用存活。生产备份不能仅同主库主机／卷，推荐独立 object store 或等价存储，具体云 provider 是扩展接口，不伪造已实现厂商。业务数据即使不含秘密仍敏感，生产要求静态加密、访问保护／独立凭据与可用时的不可变／版本存储；只记安全加密元数据，不虚称 APP_ENCRYPTED。Secret store 的灾备另有来源，数据库只含 SecretRef／credential 元数据；恢复还需要兼容应用包、身份／秘密服务与账户凭据。独立 manifest 签名／KMS 在原文属未来能力，未批准保留或延期。
- 证据：12C 全文已读并与已读 12E/G/H/J 及账户／交易／资金必要关联对照；12F/O、14L、10F/12P及BKT/EXP/SHD/EVL/RSH恢复关联已对应，状态与权限差异见各点，旧实施／测试／Runbook 命令未执行。讨论：未讨论。

- 14L 政策展示补核：查看政策 hash、频率／保留／加密／独立存储、RPO 与演练规则，合规结果由后端按政策计算，不在浏览器猜测。§57 FULL/INCREMENTAL/WAL 示例须适配 12C LOGICAL_SNAPSHOT／PHYSICAL_BASE_WAL；不能据显示标签扩大为已确认的增量备份实现。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §55–71，L1345–1559。

### COM-119 创建一致备份并保留可离线发现的清单

用途：在数据库丢失后仍能找到一份完整、可识别并带验证结果的备份。

- V1 来源：[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §18–30/52–60/243–248/262–264/278–279/291–296/308–319/439–446/449，L477–682、L959–1070、L3383–3467、L3686–3732、L3930–3955、L4126–4195、L4319–4463、L5387–5491、L5845–5868。
- 原文归属与关联：跨模块 BackupRun／Manifest／Catalog；COM-118 政策、COM-120 验证、COM-122 还原。
- 原文性质与限制：V1 PostgreSQL 一致快照／官方物理备份，不逐表异时导出；运行幂等，同时间槽至多一个活动 run，同库默认一个重备份并限资源。artifact 与自包含 manifest 放主库以外 repository，DB catalog 仅辅助；清单绑定 DB／环境／版本／schema／应用修订、备份时点、LSN、校验与加密信息。COMPLETED 需产物／清单写完、校验和及所需验证通过，exit 0 不够。支持安全查询目录／实际 PITR 区间，WAL 有缺口就拆区间；完整备份不可原地改，重验追加结果、迁移副本追加目录元数据但同内容校验。流式压缩／有界进程输出和超时，普通浏览器无大备份下载或任意 dump 上传，长流程用状态查询／SSE／CLI。
- 证据：12C 全文已读并与已读 12E/G/H/J 及账户／交易／资金必要关联对照；12F/O、14L、10F/12P及BKT/EXP/SHD/EVL/RSH恢复关联已对应，状态与权限差异见各点，旧实施／测试／Runbook 命令未执行。讨论：未讨论。

- 14L 备份操作补核：请求用类型／reason／policyRef，目的地由已有注册政策限定，无任意文件系统／S3 管理。清单只显示安全文件名／大小／hash／存储类和生命周期 checkpoint；COMPLETED 与 verification 分开。§59 运行状态及 §75 MAINTENANCE/BACKUP 示例需适配 12C/12H 正式模型，BACKUP 不自动成为新 canonical queue。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §58–66/72–76/187，L1387–1511、L1560–1601、L3003–3015。

### COM-120 验证备份可用性并观察灾备准备状态

用途：辨别备份是否仍满足新鲜度、完整性、恢复点覆盖和演练要求。

- V1 来源：[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §31–33/55–68/234–243/254–260/297–303/312–319，L683–721、L993–1177、L3257–3398、L3531–3641、L4196–4283、L4368–4463。
- 原文归属与关联：跨模块 BackupValidation／DR readiness；COM-119 清单、COM-125 真实演练、COM-066/081 观测，10F投产证据沿COM-169/171，和备份当前readiness分开。
- 原文性质与限制：V1 验证 manifest／artifact checksum、可读性、工具版本和适用的 PostgreSQL 验证；PASS/FAIL/INDETERMINATE 明确保留缺证。checksum 只验证完整性，不证明来源身份；真正 restore drill 更强。readiness 看 age、policy、repository、PITR 覆盖与演练时效，可 UNKNOWN/READY/DEGRADED/NOT_READY；不以“有备份”判可恢复。WAL 缺失目标不可用，归档失败与磁盘压力告警。12C 默认备份故障／仓库不可用不自动 Kill Live、不让普通核心启动依赖仓库在线，长期故障限制留未来 operational policy；10F/12P另在投产前核所需备份／演练证据，12D告警不能被解释成自动Kill政策，不将只读状态直接当启停指令。
- 证据：12C 全文已读并与已读 12E/G/H/J 及账户／交易／资金必要关联对照；12F/O、14L、10F/12P及BKT/EXP/SHD/EVL/RSH恢复关联已对应，状态与权限差异见各点，旧实施／测试／Runbook 命令未执行。讨论：未讨论。

- 14L 验证展示补核：区分最后完成／验证／离主存储验证、恢复点年龄和最近演练；off-primary pending/unknown 不能装成 verified，加密 UNKNOWN 不装成成功。§67 VERIFIED/FAILED/NOT_VERIFIED/INDETERMINATE 是页面标签，与 12C 验证 PASS/FAIL/INDETERMINATE 的映射需明确；备份可验证仍不等于演练或现实灾备已通过。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §60–71/247–250/291，L1423–1559、L3932–3967、L4503–4521。

### COM-121 保护恢复点并按政策清理过期备份

用途：在控制存储增长时保留事故、演练及明确保护所需的恢复证据。

- V1 来源：[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §69–78/293–294/317–319/449，L1178–1301、L4146–4169、L4428–4463、L5845–5868。
- 原文归属与关联：跨模块 BackupRetentionPolicy／prune；COM-118 政策、COM-119 目录，12F 全局保留关联见本点后文。
- 原文性质与限制：V1 生产显式保留数量／年龄／日周月政策与宽限，不硬编码；active incident、legal hold、待演练引用及明确 protected backup 不自动 prune。删除仅限政策确认可删并留审计，不改已完成 artifact。§72 说 human/system authorized，§75 又把 BACKUP_DELETE 列 Human-only，SYSTEM 执行预批准清理和 Human 删除的具体边界未说明，保留差异、不擅自授权自动删除。AI 无仓库读取／删除工具，个人明确删除与恢复保护保留，旧多人权限分工不继承。
- 证据：12C 全文已读并与已读 12E/G/H/J 及账户／交易／资金必要关联对照；12F/O、14L、10F/12P及BKT/EXP/SHD/EVL/RSH恢复关联已对应，状态与权限差异见各点，旧实施／测试／Runbook 命令未执行。讨论：未讨论。

- 12F 关联：备份按 12C 政策到期，不就地编辑以处理隐私；archive 自有政策与 payload 保持独立。12F 对 SYSTEM 的有界预批准 purge 规定不直接解决 12C BACKUP_DELETE 的 Human-only 差异，继续未决；还原防资料复现见 COM-140。 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §158–159/171–177/320，L2623–2648、L2793–2892、L4783–4802。

### COM-122 按精确恢复点在隔离目标还原数据库

用途：保留故障现场，在明确来源与兼容条件下恢复可验证的数据库副本。

- V1 来源：[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §55–60/79–112/275–287/439–446/448，L993–1070、L1302–1750、L3870–4093、L5387–5491、L5800–5844。
- 原文归属与关联：跨模块 RestoreRequest／Plan／Run／CLI；COM-114 计划内迁移、COM-123 恢复验证、COM-124 独立切换，COM-047 离线记录。
- 原文性质与限制：V1 READY 后冻结 manifestHash／restorePoint／目标／应用与 schema／校验计划，生产不含糊 restore latest，默认隔离目标、不原地覆盖现库；保留故障数据供取证。支持 BACKUP_END、精确 UTC time／LSN 的 PITR；验证产物、环境／加密／PG 与备份模式兼容，WAL 缺口不伪造目标。TEST→PROD 默认拒绝，跨环境仅演练／明确测试且无生产副作用。先 Flyway validate 确认恢复事实，不自动 migrate/repair；较新应用需要显式计划迁移。DATABASE_RESTORED 仅说明数据库完成，不保证金融现实一致。生产 restore 需 Human 发起授权，SYSTEM 可代执行固定恢复工作；UI/DB 不可用仍有离线 CLI，确认参数不替代身份／治理，离线操作者不冒充在线 HUMAN。
- 证据：12C 全文已读并与已读 12E/G/H/J 及账户／交易／资金必要关联对照；12F/O、14L、10F/12P及BKT/EXP/SHD/EVL/RSH恢复关联已对应，状态与权限差异见各点，旧实施／测试／Runbook 命令未执行。讨论：未讨论。

- 14L 还原界面补核：精确 backup manifest、目标环境、时间线及后端投影 stepper；点击步骤不产生状态推进。§83 DRILL/PRODUCTION_RECOVERY/PITR 与 §84 DATABASE_RESTORED/REBUILDING/CUTOVER_APPROVED 等阶段不取代 12C 正式 RestoreType/Status。DB 恢复只是中间阶段，不能显示最终成功；无 restore-and-enable 操作。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §81–93/188–189/292，L1644–1838、L3016–3032、L4522–4538。

### COM-123 在恢复模式中逐域核验并处理一致性缺口

用途：看清数据库、交易现实和治理记录的恢复进度，阻止未解决关键差异进入切换。

- V1 来源：[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §113–129/161–166/190–221/265–276/320–333/448，L1751–1957、L2368–2431、L2703–3105、L3733–3897、L4464–4653、L5800–5844。
- 原文归属与关联：跨模块 RECOVERY_MODE／RecoveryVerification／Discrepancy；ACC-014 对账恢复、POR-041 仓位来源、TRD-012/021/059 订单与屏障、COM-059/061 原有完整性检查。
- 原文性质与限制：V1 恢复时禁止生产 submit/cancel、默认停自主研究、挡晋升／风险激活，允许只读外部查询和受控本地事实核对；紧急撤外部订单是独立未来 Human 控制，不由还原自动执行。PostRestoreExecutionBarrier 从 ACTIVE 经 RECONCILING/VERIFIED 到切换后的 RELEASED，release 仍不启 Live。DB、schema、定点 hash／引用、财务守恒、行情、账户、订单成交、仓位资金、治理及安全逐域 PASS/FAIL/INDETERMINATE；不无界重算全库。未解决 critical 不可用理由豁免，non-critical 可 ACCEPTED_WITH_JUSTIFICATION；关键域全通过才 READY_FOR_CUTOVER。丢失晋升／审批需 Human 审查，不从交易猜 Champion；已有快照明确版本保留。审计缺失窗口明确记录，修复追加不覆盖，不用外部日志伪造旧审计。研究恢复按各模块中断／核对，AI 不伪造结果、自主演化默认不续跑，缺失调度不补放交易。12C 的 Market 恢复过程词及 Guard DISARMED 不代替 03E／15M 正式状态，14L恢复阶段与03E／15M领域状态的完整映射仍未给出，见下文。
- 证据：12C 全文已读并与已读 12E/G/H/J 及账户／交易／资金必要关联对照；12F/O、14L、10F/12P及BKT/EXP/SHD/EVL/RSH恢复关联已对应，状态与权限差异见各点，旧实施／测试／Runbook 命令未执行。讨论：未讨论。

- 12F 补核：恢复核验需包含 RestorePoint 后的生命周期 journal 重放；完整性／覆盖不足而会重现禁止个人数据时 INDETERMINATE、阻止正常切换。COM-140 维护具体能力，原文集成测试只是要求，本轮未做灾备演练。 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §160–172/252–253/438，L2649–2816、L3865–3887、L5682–5697。

- 12O 灾备补核：还原后核对 Order/Fill、数量／资金、风险预留、幂等／Job、tombstone 与产物／配置身份；archive 重新载入还需来源 hash。Flyway 成功不证明数据完整性，验收绑定新 snapshot/hash/catalogVersion；COM-059 保持扫描主记录，COM-140 保持隐私重放主记录。 来源：[12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) §151–153/247–251/332，L2613–2659、L3974–4032、L4967–4987。

- 14L 灾后核验补核：矩阵展示 Market／Account／Order／Fill／Position／资金／治理及 journal 重放，明确 Exchange 时间线在本地离线时仍推进；孤儿事实保留证据，不随意丢弃或配当前 Champion，namespace/generation 只安全元数据展示。Guard DISARMED 仍需适配 15M BLOCKED；§88 READY_FOR_RELEASE 与 12C ACTIVE/RECONCILING/VERIFIED/RELEASED、§104 ORPHAN_EXTERNAL_FACT 与 12C 恢复来源分类均待明确，不由 UI 发明正式状态。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §86–111/251–257/293–294，L1721–2072、L3968–4067、L4539–4564。

### COM-124 以绑定最新证据的个人批准切换恢复环境

用途：在完整核验后切换到恢复数据库，同时保持恢复实盘为后续独立操作。

- V1 来源：[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §190–194/220–233/250–252/265–270/320–322/448，L2703–2755、L3082–3256、L3484–3516、L3733–3810、L4464–4519、L5800–5844。
- 原文归属与关联：跨模块 DR cutover；COM-122/123 提供目标及证据，ACC-012/013 和 TRD-049/054/059 保持投产／实盘许可。
- 原文性质与限制：V1 RestoreRun READY_FOR_CUTOVER、关键校验 PASS、账户／交易所核对完成、open orders 已完整跟踪、秘密／应用／安全有效、barrier VERIFIED。Human 批准绑定 restorePlan/manifest/restorePoint/verification/reconciliation hash 与目标 DB identity，任一变化失效。切换是独立基础设施动作并留事实记录，之后仍 Live DISABLED、Guard DISARMED（canonical 适配见 TRD-059），重新走正常生产验收／就绪与显式 Human 实盘治理；没有 Restore And Resume Trading 合并按钮。非关键研究缓存可在后续重建，但不能掩盖交易正确性缺口。
- 证据：12C 全文已读并与已读 12E/G/H/J 及账户／交易／资金必要关联对照；12F/O、14L、10F/12P及BKT/EXP/SHD/EVL/RSH恢复关联已对应，状态与权限差异见各点，旧实施／测试／Runbook 命令未执行。讨论：未讨论。

- 14L 切换补核：Human 确认前展示最新逐域核验与 barrier，完成后仍 Live DISABLED／Guard 未 armed，再进入独立 12P readiness与Go-Live（COM-177–185已提取）。§113 写 critical incidents resolved or formally accepted，而 12C §267–270 禁接受 critical discrepancy；两者对象／政策映射未说明，不能用“事故已接受”跳过未解决 critical 差异。旧灾后认领／风险基线未决也未由此补全。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §112–117/258，L2073–2135、L4068–4084。

### COM-125 执行隔离灾备演练并记录真实覆盖与耗时

用途：证明备份和恢复工具确实可用，区分演练过的能力与仍未验证的环节。

- V1 来源：[12C](../../../V1.0/QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md) §93–96/234–242/253/288–290/434–438/450，L1494–1534、L3257–3382、L3517–3530、L4094–4125、L5320–5386、L5869–5888。
- 原文归属与关联：跨模块 DisasterRecoveryDrill／Report；复用 COM-119/122/123，COM-120 消费演练新鲜度，COM-118 目标用于比较。
- 原文性质与限制：V1 演练隔离 DB／Redis，不触生产 DB／路由／切换，不启 Live，不改 Champion/Risk，不调用交易写入；默认不挂生产交易秘密。如需验证真实只读账户，独立显式只读凭据。可用录制／sandbox 或跳过生产对账，但逐项说明 simulated/not-exercised，关键缺测必须 PARTIAL，不能 PASS。不可变报告绑定 manifest、目标、检查／跳过、结果及 measured duration，比较实际 RTO 而不许诺固定 SLA。工具集成／真实还原是旧验收要求，本轮未执行演练或承诺已可恢复。
- 证据：12C 全文已读并与已读 12E/G/H/J 及账户／交易／资金必要关联对照；12F/O、14L、10F/12P及BKT/EXP/SHD/EVL/RSH恢复关联已对应，状态与权限差异见各点，旧实施／测试／Runbook 命令未执行。讨论：未讨论。

- 14L 演练补核：备份详情关联精确演练历史，隔离非生产环境验证所测流程；不证明所有未来灾难都满足 RTO。演练 finding 可形成事故／改进事项，不直接修改生产。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §77–80/133–134，L1602–1643、L2320–2342。

## 数据保留、归档与隐私处理

### COM-126 查看持久资产分类与个人数据用途

用途：知道哪些数据被保存、为什么保存，以及各类数据受什么保护。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §7–14/115–122/226–235，L386–556、L1989–2117、L3523–3667。
- 原文归属与关联：跨模块 DataInventory／PersonalDataInventory；COM-045 秘密、COM-047 来源记录，研究与AI分层保护关联AIR-005/006、RSH-007/009、EVL-005及COM-128。
- 原文性质与限制：V1 要求所有持久资产注册 typed descriptor，区分金融、治理、研究、身份、遥测和恢复数据；个人数据与 Secret 分开，未知持久资产使政策校验失败。个人字段只保留必要目的，稳定 actor key 不以显示名或邮箱充当；外部处理方用途与已知政策可追踪，但不是法律义务判定或合规保证。字段清单不逐项拆号，旧多人角色分工按 DIR-001 排除，个人数据与秘密保护仍待讨论。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


- 14L 资产界面补核：展示资产所属模块、authority、敏感性、留存／归档／隐私／恢复需要；§137 的领域 data class 列表与 12F 分类、§139 SECRET_REFERENCE 示例都需适配实际 descriptor，SecretMaterial 不成为普通可归档资产。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §135–139，L2343–2419。

### COM-127 创建、校验并激活保留政策版本

用途：为不同资产设定可追踪的保留规则，并看清缩短期限的影响。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §15–24/84–86/180–184/205–207/268–269/289–297/449–450，L557–715、L1567–1605、L2917–2978、L3240–3286、L4085–4111、L4395–4523、L5991–6068。
- 原文归属与关联：跨模块 RetentionPolicyVersion；COM-101–104 通用配置不接管本政策，COM-128 评价、COM-133 清理。
- 原文性质与限制：V1 每环境一个 ACTIVE 版本，DRAFT 校验后生产由 Human 批准激活、旧版 RETIRED；活动版本不可直接编辑。规则明确业务 retention anchor、HOT 窗口、归档与清理条件，不硬编码天数或将日历年偷换为 365 天。缩短期限属于 TIGHTENING_PURGE，需重新评价与计划，不立刻删除；历史动作仍引用原政策 hash。热数据窗口须满足 warmup、重建、订单对账与恢复，引用／hold／秘密／仓库等条件不满足则不能激活。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：本点未整体确认；关联记录时间2026-10-23 20:42:12Z，[STR-027/r01](modules/strategy.md#str-027--r01-确认记录)已确认判断所用指标值及来源默认不自动删除、不长期保存全部中间序列。这里只承接该类证据的保留底线，政策平台／期限／清理及其他资产未整体批准。


- 14L 留存展示补核：查每个动作当时所据政策版本，过期只是进入资格评价，不意味着立即删除。金融事实、治理证据与可重建 cache 区别处理；页面展示 policy 不隐含任意编辑活动期限或绕最低留存。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §140–144，L2420–2488。

- 本轮关联（2026-10-23 21:47:06Z，系统UTC记录时间）：仅补充[STR-EVIDENCE-001/r02](../DECISIONS.md#str-evidence-001--r02正式信号依据的保留边界)与[STR-055/r01](modules/strategy.md#str-055--r01-确认记录)的每次正式评估信号依据默认不自动删除，接受本地空间持续占用；原指标保留确认保持，具体记录／容量／归档清理待设计，不批准政策平台或其他资产完整留存规则。

- 本轮关联（2026-10-23 22:11:54Z，系统UTC记录时间）：仅补充[STR-EVIDENCE-001/r03](../DECISIONS.md#str-evidence-001--r03正式评估与决策历史的保留边界)已确认的每次正式评估及全部决策默认不自动删除，包括无交易记录；历史不改写，接受本地空间持续占用。原指标／信号保留确认保持，具体容量、引用及归档清理待设计，不批准政策平台或其他资产完整留存规则。

### COM-128 评估生命周期候选与不可清理原因

用途：查看哪些数据可进入归档或清理，以及哪些仍因业务或保护条件被保留。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §25–41/95–114/185–188/245–248/267/305–311，L716–938、L1709–1988、L2979–3028、L3758–3813、L4067–4084、L4596–4677。
- 原文归属与关联：跨模块 LifecycleEvaluation；MKT-010 行情保留、STR-006/010 版本与来源、POR-041／ACC-014 恢复、COM-078/097 容量保护。
- 原文性质与限制：V1 分页有界扫描，呈现 PASS/PARTIAL/FAILED、候选范围与保护原因，生命周期状态不代业务状态。非终态、活动仓位、UNKNOWN／可恢复订单、被引用版本、Champion／晋升证据、事故与 DR 记录不能仅因过期就删除；资金事实默认不自动 purge。关闭仓位须连同订单、成交、费用与决策来源整组可追溯，退休但仍管退出的版本保持可用。研究摘要／明细／失败临时文件、AI 原始会话／精选记忆分别留存，晋升所用研究证据升级保护；研究原始trace与摘要／候选／精选记忆分层已由AIR-005/006、RSH-007/009及EVL-005关联；普通不硬删与受控purge的精确资产／引用检查仍须具体设计。生命周期故障不自行停 Live，实际持久化风险交既有容量／控制流程。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


### COM-129 设置和解除数据保留保护

用途：在事故或明确保留需求期间阻止数据被清理，并追踪解除依据。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §76–83/185–186/201–204/277–278/313–315/364–366，L1462–1566、L2979–3004、L3156–3239、L4202–4227、L4692–4723、L5195–5212。
- 原文归属与关联：跨模块 LegalHold／GovernanceHold；COM-069/082 事故证据、COM-128/133 评价与清理。
- 原文性质与限制：V1 hold 按资产／时间／主体／事故限定范围，ACTIVE 保护不可被 purge 覆盖；解除仅 Human、留理由审计，解除不等于立即删除，每批执行重新检查新 hold。AI 只能建议。§202 将 DATA_HOLD_CREATE 列 Human-only，但 §185/314/365 明确允许注册 SYSTEM 自动增加事故保护，自动解除禁止；该收紧例外与权限表的准确绑定未写明，保留未决，不扩成通用自动建 hold 权限。旧法务／多人分工不继承，也不据此删除个人证据保护能力。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


- 14L hold 补核：展示依据、范围、状态、应用／解除历史，创建／解除是明确请求，release 后仍需新清理计划复核。§155 多出 EXPIRED，12F §77 仅 ACTIVE/RELEASED，且解除 Human-only；到期如何影响保护未定义，不从过期字段推导自动解除。12A通用Actor上限不能补出12F该例外的具体注册／授权映射，仍未决。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §153–157/193/264–265/296，L2587–2644、L3066–3074、L4143–4160、L4581–4593。

### COM-130 创建一致归档并查看归档目录

用途：把可离线保留的数据形成有明确范围和来源的冷归档，能查到运行进度与清单。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §42–57/173–174/197–200/208–218/236–239/243–244/266–271/298–304/437，L939–1197、L2817–2850、L3114–3155、L3287–3427、L3668–3709、L3741–3757、L4053–4140、L4524–4595、L5666–5681。
- 原文归属与关联：跨模块 ArchivePlan／Run／Bundle／Repository；COM-085/087/088 承接任务、资源隔离与调度，COM-131 验证。
- 原文性质与限制：V1 冻结资产范围、源 schema、政策、cutoff 与 manifest；多表金融 bundle 保持一致快照，迟到事实需复核。流式压缩／加密和有界重试、租约／checkpoint 属于本能力保护，失败续跑不能在不确定状态删除。生产仓库在业务 DB 之外、要求真实加密，秘密不得进入 payload；JSONL 为推荐，CSV 仅适合安全扁平格式，Parquet 属可选／未来形式，未作取舍。目录查元数据与范围，默认不在浏览器预览／下载原始 payload；仓库故障暂停相关归档／purge，Live 热路径不依赖冷库。归档 payload 的灾备由部署存储负责，不能假定业务 DB backup 已包含它。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


- 14L 归档界面补核：查看运行／不可变 bundle、范围／政策／清单／条数／存储与可读性；HASH_VERIFIED 和 READABILITY_VERIFIED 分项不能替代 12F 正式综合 verification。§239 受控下载须限定范围、授权、审计与后端安全处理，属原条件性非核心要求，不能当默认 raw payload 浏览器下载。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §145–152/192/239，L2489–2586、L3056–3065、L3795–3811。

### COM-131 验证归档完整性并处理损坏

用途：在清理源数据或再利用归档前核实归档是否完整可信。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §48/58–60/254–255/318–319/347–354，L1055–1071、L1198–1242、L3888–3912、L4750–4782、L5093–5140。
- 原文归属与关联：跨模块 ArchiveVerification；COM-130 归档、COM-133 清理、COM-082 事故与 COM-122 隔离恢复。
- 原文性质与限制：V1 核验 manifest、SHA-256、记录数、范围／schema 与抽样解码；写入返回成功不等于验证 PASS，COMPLETED 且 PASS 才满足 archive-first purge，PARTIAL 不能删源。Checksum 表示完整性，不证明签名身份。源数据仍在时可重新归档；源已删后的损坏要保留事故，检查副本或隔离备份恢复，不盲目用备份覆盖现有库。验证失败不隐藏，后续状态和证据保留。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


### COM-132 将归档重新载入只读查询或研究数据集

用途：在不改实盘事实的前提下复查冷数据或复现历史研究。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §61–66/87–94/173–179/240/355–357，L1243–1321、L1606–1708、L2817–2916、L3710–3721、L5141–5158。
- 原文归属与关联：跨模块 ArchiveRehydration；MKT-010行情、backtest BKT-003/004冻结修订与读取、BKT-021精确重跑保持主记录；本组关联已核。
- 原文性质与限制：V1 支持 READ_ONLY_QUERY、TEMPORARY_RESEARCH_DATASET、ISOLATED_RESTORE；当前归档重新载入不能写生产 Live 表。行情值、顺序、时间、closed 标记和 gap／质量信息需保真，研究重新物化须生成含archive manifest的new dataset provenance；§65未规定所有载入都新建revision，既有冻结DatasetRevision按§93仍须保持物化或引用已验证归档，不能因运行行情清理而失去可复现性。归档查询显式发起，不在交易热路径自动取冷数据；全库数据湖／全文检索是原非目标，不代表本轮产品取舍。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


- 14L 范围差异：§152 把 controlled retrieval 写为“如果未来需要”，但 12F §61–66 已明确只读／研究／隔离重新载入。界面交付范围与后端能力的关系待定，不据“未来”自行延期或删掉该功能。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §152，L2573–2586。

### COM-133 预览并执行有边界的数据清理计划

用途：在清楚知道将删除什么及为何可删之后，按固定计划清理源数据或归档。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §67–75/132–134/175–177/215–223/241–244/272–273/280–283/298–304/358–371，L1322–1461、L2246–2291、L2851–2892、L3372–3499、L3722–3757、L4141–4165、L4244–4319、L4524–4595、L5159–5242。
- 原文归属与关联：跨模块 PurgePlan／Run；COM-128 候选、COM-129 hold、COM-131 验证、COM-134 隐私决定及 COM-140 删除记录。
- 原文性质与限制：V1 计划冻结选择范围、政策、archive/hold/ref/operational 结果、预算和 hash；生产破坏性计划需 Human 明确批准，SYSTEM 只执行预批准且有界的固定政策／计划，无覆盖保护权，AI 不批准。每批重新检查新引用、迟到 Fill、hold 和源变化；流式小事务可恢复且幂等，未知状态不猜删。归档 payload 最终删除同样检查保护，可独立长期保留最小 manifest/tombstone。API 仅注册资产／typed 条件，不接受任意表名、SQL 或无界删除；分区删除只在整分区符合条件时考虑，非新增必需功能。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


- 14L 清理补核：preview 显示范围、政策、archive 验证、hold 数、预算与 exact planHash；执行后还验证目标已删、保护对象保留、必要归档可读、journal 已追加。页面 DRAFT/READY_FOR_REVIEW/APPROVED/VERIFYING/BLOCKED 等把计划和执行阶段并列，与 12F PurgeRun 状态需明确适配；暂停／恢复仍在有界 checkpoint 与当前保护下，无 Delete Older Than X 通用按钮。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §158–167/194/225/269–270/297，L2645–2768、L3075–3086、L3553–3564、L4195–4217、L4594–4608。

### COM-134 受理并逐资产复核隐私处理请求

用途：明确请求范围、可做的处理与必须保留的数据，并如实反馈部分完成或拒绝。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §123–135/201–204/222–225/256–259/274–276/413/430–431，L2118–2303、L3156–3239、L3466–3522、L3913–3976、L4166–4201、L5489–5494、L5591–5602。
- 原文归属与关联：跨模块 PrivacyActionRequest／Decision；COM-135–139 具体动作与外部证据，DELETE_ELIGIBLE 复用 COM-133，COM-047 审计。
- 原文性质与限制：V1 记录有来源的身份核验状态／依据，不伪造完整身份核验产品；Human review 后逐资产 ALLOW/PARTIAL/DENY/INDETERMINATE。请求不等于自动全删，交易经济事实、必要治理／审批、事故与恢复证据仍受政策／hold／完整性约束；无法删时明确保留或去标识。完成状态必须对应实际成功范围，外部必要确认缺失不能 COMPLETED。§259 使用请求 INDETERMINATE，但 §128 请求状态表未列该值（decision 有）；状态到页面映射待明确，不新增 canonical 状态。多人自助申请流程为原未来项，个人用途和保留代价尚未讨论。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


- 14L 隐私补核：逐资产展示方案、批准／执行／验证与必须保留理由；§175 的 PURGE/ANONYMIZE/DE_IDENTIFY/RESTRICT/NO_ACTION_REQUIRED 与 12F §123 五类正式请求动作不是同一枚举。NO_ACTION_REQUIRED 可能是处理结果而非新命令，适配待定；匿名化单列 COM-146，不能把 UI 名称混成已存在的后端接口。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §173–184/195/267–268/298，L2831–2971、L3087–3097、L4172–4194、L4609–4621。

### COM-135 安全导出本人可访问的隐私数据

用途：获取明确范围的个人数据副本，并控制临时文件的访问和到期。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §140–145/260–265/392/442，L2374–2446、L3977–4052、L5363–5368、L5725–5734。
- 原文归属与关联：跨模块 ACCESS_EXPORT／PrivacyExport；COM-134 范围批准，COM-057 安全展示。
- 原文性质与限制：V1 导出当前资料、符合范围的治理／研究记录，排除秘密、其他人的信息与受限内部详情；JSON＋manifest 标明来源／范围／校验。临时外置 artifact 流式生成，静态加密、认证 HTTPS 下载且短时授权，到期自动删除；默认不使用公开预签名永久 URL，不把浏览器当永久归档。旧角色变更历史只作为原范围记录，按 DIR-001 不恢复多人角色产品。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


### COM-136 更正当前个人资料元数据

用途：修正显示名或联系信息，同时保留历史动作的真实来源。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §115–122/136/382–384，L1989–2117、L2304–2322、L5303–5320。
- 原文归属与关联：跨模块 RECTIFY_METADATA；COM-047 审计来源与 COM-138 显示去标识。
- 原文性质与限制：V1 只改当前 profile／metadata，不重写历史 StrategyDecision、审批、权限或 Actor 身份；稳定 opaque actor key 保留。原文建议最小化个人资料，不默认引入复杂 tokenization 系统；这不是改变交易事实或历史批准者的入口。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


### COM-137 限制非必要的个人数据处理

用途：阻止受限制信息继续进入研究、AI 上下文或可选分析。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §137–139/229–231/323–324/389，L2323–2373、L3575–3615、L4827–4851、L5345–5350。
- 原文归属与关联：跨模块 RESTRICT_PROCESSING；AIR-002上下文与RSH-007/009记忆筛选已关联，COM-140 恢复重放。
- 原文性质与限制：V1 处理限制有明确范围与标记，后续 AI context／非必要分析须遵守；不阻止为金融正确性、必要安全、审计或事故处理保留的数据，也不删除原始交易事实。不能只在 UI 隐藏而后台继续用；11A研究上下文不得输入不相关个人信息，12F处理限制也约束后续筛选；具体restriction在各资产adapter上的执行映射未完整给出。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


### COM-138 去标识个人显示信息并保留事实链

用途：减少可识别资料暴露，同时维持金融和治理记录的可追溯性。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §118–122/134–135/153–157/321–322/385，L2037–2117、L2279–2303、L2545–2622、L4803–4826、L5321–5326。
- 原文归属与关联：跨模块 DE_IDENTIFY／AuditIdentityDisplayOverride；COM-047 原始审计，COM-140 外置动作记录。
- 原文性质与限制：V1 以去标识 overlay／查询 projection 改显示，不重写带 hash 的不可变原始审计；原始证据按受控留存政策处理。稳定 actor identity 与必要审批 lineage 不丢失，不把 Human 改成 SYSTEM，不改 Fill/Fee/PnL；去标识与删除、Secret 脱敏是不同动作。需要保留何种个人历史显示属于待讨论条件，不能声称去标识后所有资料已删除。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


### COM-139 追踪外部处理方的数据保留和处理结果

用途：知道本地隐私处理之外还剩哪些外部副本与未确认结果。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §114/146–147/227–228/258–259/381/431，L1969–1988、L2447–2477、L3547–3574、L3947–3976、L5297–5302、L5597–5602。
- 原文归属与关联：跨模块 ExternalProcessor 元数据／action status；COM-134 请求结果、COM-046 遥测及 ai provider 关联。
- 原文性质与限制：V1 对 AI、OIDC、观测及通知服务记录已知用途、政策链接和配置；本地删除不保证 provider 已删。外部动作区分 NOT_APPLICABLE/REQUESTED/CONFIRMED/FAILED/UNKNOWN，保存所需证据，UNKNOWN 不能包装为成功。第三方自动删除 API 是原非目标，本轮不增加发送调用；本点也不是法律合同或辖区合规引擎。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


### COM-140 在还原后重放删除与隐私限制记录

用途：防止恢复旧备份时重新暴露后来已删除、去标识或限制的数据。

- V1 来源：[12F](../../../V1.0/QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md) §158–172/252–253/299/320/331/397–402/438，L2623–2816、L3865–3887、L4535–4544、L4783–4802、L4952–4967、L5393–5428、L5682–5697。
- 原文归属与关联：跨模块 LifecycleTombstone／ActionJournal／PostRestoreReplay；COM-121 备份保留、COM-123 核验与 COM-124 切换。
- 原文性质与限制：V1 不原地修改已完成备份；破坏性处理留下不含已删 payload 的 tombstone 和主 DB 之外的持久 journal，以获得 RestorePoint 之后的动作。还原后加载校验 journal，重放删除／去标识／restriction，再做隐私核验；日志不完整而可能复现禁止资料时 INDETERMINATE、阻止正常 cutover。Hash chain 是可选完整性保护，不当签名。§252 要求外置日志写入失败时破坏性动作 fail-closed，但日志和 DB 提交间崩溃原子契约未完全说明，不能据文字宣称防复现已验证。
- 证据：12F 全文已读，与已读 12C/D/E/G/H/J 及行情／资金／交易必要关联对照；12A/B/O、14L及BKT/EXP/SHD/EVL/RSH/AIR已有主记录已关联，留存对象与正式动作适配的具体差异仍保留。旧开发／测试／Runbook 命令未执行。讨论：未讨论。


- 14L 重放展示补核：journal 列表／条目 hash、backup checkpoint 与后续 purge/隐私/保留动作可查，旧备份还原按后端重放状态核验；备份自身到期不等于应用记录删除。14L 把 archive/hold/ANONYMIZED 也列 journal 事件，与 12F 破坏性动作外置日志具体映射及崩溃契约仍需核对，UI 不以“看见列表”证明重放完整。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §110–111/168–172/180–184/256/294，L2046–2072、L2769–2830、L2915–2971、L4039–4057、L4553–4564。
- 12M时间关联：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §244–247，L3367–3429。备份createdAt不等内容恢复点，PITR依DB/WAL语义；tombstone重放优先journal sequence/LSN/revision/event identity，timestamp只辅助，不能仅按时间判断完整恢复。

## 完整性规则、扫描政策与修复批准

### COM-141 查阅与维护版本化完整性规则目录

用途：明确每项检查的依据、适用范围和影响，并保留历史结果的解释能力。

- V1 来源：[12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) §8–13/97–98/195–200/209–218/312–316/334–339，L413–505、L1848–1884、L3223–3323、L3444–3592、L4710–4766、L5136–5233。
- 原文归属与关联：跨模块 IntegrityRuleCatalog；COM-059 执行、COM-060 误报、原业务模块提供不变量。
- 原文性质与限制：V1 typed 规则列稳定 ID／版本、必需来源、确定性求值、严重性、repairability 与范围；变更语义／严重性用新 catalog/policy 版本，退役不删旧语义，新规则可另扫历史但不重写旧结果。初始阻断规则按金融／交易／风险／操作／幂等／任务／留存分类，逐条指定 blocksNewEntry／blocksExecution／incident／Human review，不能代码猜严重性或由 AI 猜期望资金。原文 Q0 规则需所属模块 review／测试及误报说明，不恢复多人岗位分工。可查注册目录，不能通过用户 SQL／任意动态脚本自造规则；typed read model 或经批准只读查询不越界写私有仓库。
- 证据：12O 全文与已读 15M、12C/E/F/H/J 及现有模块相关点对照；14L、12A/I/K/L/N、10F与研究已有记录已关联；权限／枚举／政策命令的具体缺口见各点。原测试与开发命令未执行。讨论：未讨论。


- 14L 规则目录补核：只读呈现规则所属领域、适用扫描、事实来源、实体、repairability、版本/hash；领域列表不是新增业务模块，页面不允许任意 SQL 规则编写。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §16–17，L790–829。

### COM-142 配置有版本的完整性扫描政策

用途：按重要性和成本选择扫描范围、频率及资源预算。

- V1 来源：[12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) §107–117/177–181/220–226/317–325，L1998–2145、L2980–3041、L3597–3680、L4767–4866。
- 原文归属与关联：跨模块 IntegrityScanPolicy／DeepScanPolicy；COM-088–090 调度、COM-087/094 资源准入、COM-059 实际扫描。
- 原文性质与限制：V1 DRAFT/ACTIVE/RETIRED，活动政策不可变，规定在线／启动／深扫／验收规则集、来源新鲜度、并发／行数／时长预算。在线 OPERATIONAL 轻量、深扫 MAINTENANCE、修复验证按类型 RECOVERY/OPERATIONAL；同 scope 深扫只一个，DB 压力推迟深扫，不能在 critical 事故启动全库重扫。频率按严重性／成本／波动配置，轻廉价不变量可 transition 后检查，重规则提交后定向检查，周期扫补事件丢失；不是每 Fill 重算全部历史。正文未完整给出独立政策激活命令与批准者，与12G/12A未形成完整正式绑定，不继承无限自动变更权。
- 证据：12O 全文与已读 15M、12C/E/F/H/J 及现有模块相关点对照；14L、12A/I/K/L/N、10F与研究已有记录已关联；权限／枚举／政策命令的具体缺口见各点。原测试与开发命令未执行。讨论：未讨论。


### COM-143 准备并批准绑定当前证据的修复计划

用途：在执行前明确每项修复的目标、依据、预期影响和风险。

- V1 来源：[12O](../../../V1.0/QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md) §118–125/136/165–175/212/263–266，L2146–2283、L2425–2439、L2788–2968、L3488–3501、L4162–4213。
- 原文归属与关联：跨模块 RepairProposal／Plan；COM-060 finding、COM-061 执行与复扫。
- 原文性质与限制：V1 Human/SYSTEM 可提出方案，AI 只能建议／草稿，不能批准执行。计划列 typed actions、目标、预期修订向量／前提、证据、效果与恢复代价；先校验、按 exact planHash 生产 Human 批准，审批不执行。执行前再次核对当前 finding／事实／修订且无冲突 recovery，变化变 STALE，不沿用旧批准。页面无 Edit Balance／Mark Filled／Delete Duplicate Fill；长执行返回 202＋引用，超时先查旧请求不新建计划。§125 要求 finding still OPEN，但 §14 列 REPAIR_APPROVED/IN_PROGRESS 等阶段；这里是否指未关闭而非字面 OPEN 未说明，保留状态前提适配缺口。
- 证据：12O 全文与已读 15M、12C/E/F/H/J 及现有模块相关点对照；14L、12A/I/K/L/N、10F与研究已有记录已关联；权限／枚举／政策命令的具体缺口见各点。原测试与开发命令未执行。讨论：未讨论。


- 14L 计划补核：来源 refs、模板动作、前提／预期影响、验证计划与风险在批准前可审阅，capability 限定创建／批准／执行／取消；不把浏览器推断的安全性作为执行依据。 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §44–52/198–205，L1207–1321、L3146–3260。

## 数据治理界面补充的待核能力

### COM-144 审阅有期限的非关键完整性异常例外

用途：对确实存在但不可修复的非关键异常保留明确接受依据与到期时间。

- V1 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §27/53–54/201/313，L960–977、L1322–1344、L3195–3207、L5177–5421。
- 原文归属与关联：14L 界面明确提出 ACCEPTED_EXCEPTION／canAcceptException；COM-060 误报与复扫收口保持独立。
- 原文性质与限制：仅限已知 non-critical、non-repairable finding，有 owner／reason／expiry，critical financial 默认不可豁免。12O 正式 finding 状态／API 未定义 ACCEPTED_EXCEPTION，只列 FALSE_POSITIVE 等；真实例外不能冒充误报或已恢复。后端命令、批准主体、到期后处理与限制关系尚缺，此点仅保留原文可讨论能力，不认可界面具备绕过限制权；owner 不自动恢复多人分工。
- 证据：14L 全文与已读 12C/F/O、15M 及原有共性点关联；正式后端缺口如上，12A/P、10F及全局验收主点已关联，后端缺失不能由验收要求或页面字段补成实现。没有执行原开发／测试命令。讨论：未讨论。


### COM-145 声明并追踪具体场景的灾备任务

用途：把事故、恢复计划、实际损失窗口和恢复耗时串成可核对的一次灾备记录。

- V1 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §118–134/190/197–203/259–262/295/307，L2136–2342、L3033–3044、L3116–3234、L4085–4123、L4565–4580、L4779–4795。
- 原文归属与关联：14L DisasterRecoveryPlan／Run；COM-118 恢复目标、COM-122/123 还原核验、COM-124 切换、COM-125 演练。
- 原文性质与限制：V1 页面按 DB／主机丢失、Redis、应用主机、凭据服务／交易所连接故障、部分腐坏组织场景，跨站点仅 if supported。声明绑定计划 hash、事故、目标、依赖／指南和实际里程碑；Redis 丢失通常走重建，不自动触发全 DB 还原。RPO 记录持久点／事故时间及估计或实际损失窗口，RTO 分声明／恢复／对账／切换阶段，MET/MISSED/INDETERMINATE 来自后端，不伪造保证。声明 Human／policy-governed，但 12C 已读正文未给对应独立 DR Plan/Run 状态契约，完整登记和自动声明权限未在12C/12A正式命令中补全；不因声明自动平仓、cancel-all 或启 Live。
- 证据：14L 全文与已读 12C/F/O、15M 及原有共性点关联；正式后端缺口如上，12A/P、10F及全局验收主点已关联，后端缺失不能由验收要求或页面字段补成实现。没有执行原开发／测试命令。讨论：未讨论。


### COM-146 按资产方案匿名化可处置的个人元数据

用途：在明确保留要求下处理个人身份资料，并逐资产验证结果。

- V1 来源：[14L](../../../V1.0/QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md) §169/173–180/298/301，L2789–2804、L2831–2926、L4609–4621、L4645–4696。
- 原文归属与关联：14L ANONYMIZE／ANONYMIZED 处置；COM-134 请求、COM-138 去标识、COM-140 重放。
- 原文性质与限制：14L 明确把 identity metadata anonymized 与 audit de-identification overlay、derived cache purge、financial fact retain 分开；金融／审计不被盲删，处理追加 journal 以支持以后还原。12F §123 正式动作未列 ANONYMIZE，也未提供此词与 DE_IDENTIFY 的可逆性／证明标准／命令映射；原文概念差异保留，不擅自合并、声称不可逆匿名或法律合规，不把界面用词当已批准功能。
- 证据：14L 全文与已读 12C/F/O、15M 及原有共性点关联；正式后端缺口如上，12A/P、10F及全局验收主点已关联，后端缺失不能由验收要求或页面字段补成实现。没有执行原开发／测试命令。讨论：未讨论。


## 研究工作台与候选证据界面

### COM-147 浏览回测结果并检查来源和验证状态

用途：在同一界面区分运行完成、表现评价、复现验证和模拟限制。

- V1 来源：[14G](../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §12–28/130–132/145/153–154，L443–825、L2489–2532、L2702–2716、L2831–2855。
- 原文归属与关联：研究界面；BKT-001–007/013–034 为数据、运行与报告主记录，COM-004 行情上下文。
- 原文性质与限制：V1 列表／详情显示确切版本、数据修订／hash／质量、Runtime、模拟假设、运行及评价状态、指标／曲线／交易／决定／审计；可链接 BACKTEST_RUN 行情工作台。关键 provenance 缺失使正式证据 INDETERMINATE。Determinism VERIFIED 不代表无未来泄漏或未来盈利；如有 leakage checks 独立显示。指标只格式化，样本量与胜率同看，实体明确 SIMULATED。14G 的 decisionSequenceHash/economicResultHash 与06C resultFingerprint、quality VALID与06A READY/质量分类须适配，Exposure 没有在已读06D提供算法，不凭界面标签新增公式。
- 证据：14G全文；06A–D/15I及已读共性必要关联已核，14H已全文关联，11A–E及研究各模块主记录已关联，具体界面映射差异保留。讨论：未讨论。

### COM-148 浏览实验候选并对照参数与失败结果

用途：看到有界参数研究的全部结果，并区别排序与产品选择。

- V1 来源：[14G](../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §29–40/91/113–114/133/146–147/155–156，L826–1072、L1787–1804、L2153–2206、L2533–2547、L2717–2747、L2856–2881。
- 原文归属与关联：研究界面；experiment EXP-001–019 已按07A/B提取；STR-003/005 的草稿与冻结保持分离。
- 原文性质与限制：V1 参数空间 typed INTEGER/DECIMAL/BOOLEAN/ENUM，后端校验／估算／限制候选数，前端不生成巨大笛卡尔积。列表保留失败／取消／未知／负结果，过滤显式标示；按收益排序只写排序依据，不叫 Best/Winner 或生产推荐。可并列2–5候选和描述性分布，不能自判稳健性。若07B正式支持 materialize，则生成有实验／candidate／参数hash／源版本来源的新 DRAFT，不继承冻结或晋升批准；07A §85–105已明确回测前冻结CANDIDATE，时点／状态差异见EXP-009；尚不能假定两处materialize是同一操作，07B只接受已物化不可变候选，未补可选DRAFT契约；15J仍要求正式回测前冻结CANDIDATE，独立DRAFT契约仍未补足。
- 07B关联：[07B](../../../V1.0/QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md) §38–39/61–62，L1105–1167、L1763–1833。默认ordinal、基线单列、runnable分母、失败／评价状态分开；业务规则见EXP-013–019，SSE沿COM-018。
- 15J关联：[15J](../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §8/48–52/256–260/279–281，L396–426、L1036–1118、L3822–3923、L4148–4192。EXP-009明确公共生命周期物化，14G独立DRAFT动作仍缺明确后端契约；查询不产生候选／启动／物化副作用，先预览数量并明确结果排序不是winner。
- 证据：14G全文；06A–D/15I及已读共性必要关联已核，14H已全文关联，11A–E及研究各模块主记录已关联，具体界面映射差异保留。讨论：未讨论。

### COM-149 查看滚动验证窗口及完整样本外证据

用途：保留每个窗口的好坏结果，防止平均值掩盖验证缺陷。

- V1 来源：[14G](../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §41–51/92/134/148/157–158，L1073–1246、L1805–1817、L2548–2563、L2748–2762、L2882–2902。
- 原文归属与关联：研究界面；experiment 下Walk-Forward EXP-020–047已提取08A/B/C，15J已核，主点来源／必要关联已完成本组复核。
- 原文性质与限制：V1 展示 WindowPlan 的 IS／selection／OOS／step／count／overlap，视觉与语义分离；逐窗选定配置、状态、reason及全部 OOS 结果可见，包括负值／失败／未知。汇总离散度、窗口数、失败负值数和极值，稳健性来自后端，不用平均收益自行认定 PASS。窗口非法或 leakage risk 显著呈现并阻正式 PASS；图表有表／文本替代。
- 08A关联：[08A](../../../V1.0/QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md) §114–116/124–128，L2427–2471、L2608–2707。正式计划与DRAFT preview、ROLLING/ANCHORED时间轴、有效边界和未用数据见EXP-020–025；预览不执行，不填未产生的收益，窗口业务由experiment主记录。
- 08B关联：[08B](../../../V1.0/QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md) §135–141，L2596–2735。新增执行plan／阶段／选择轨迹与排除原因查询沿EXP-011/029–034，No Selection与系统失败明确区分，选中不表示Champion。
- 08C关联：[08C](../../../V1.0/QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md) §165–172，L3306–3444。POLICY／BASELINE曲线、窗口边界、现金未选、显著覆盖率、泛化与选择／参数稳定性、逐约束理由及PRE_REGISTERED/POST_HOC见EXP-035–045；指数不冒充账户资金，低覆盖不隐藏，null显N/A，不凭stability判好坏。
- 15J关联：[15J](../../../V1.0/QSP-15J-M7-Experiment-Walk-Forward-Execution-Spec-v1.0.md) §257–260/279–285，L3847–3923、L4148–4238。业务已提取EXP-020–047；展示三阶段、选择比较轨迹、coverage、POLICY/CASH与BASELINE，不以Robustness PASS显示生产批准；GET不触发聚合或评价。
- 证据：14G全文；06A–D/15I及已读共性必要关联已核，14H已全文关联，11A–E及研究各模块主记录已关联，具体界面映射差异保留。讨论：未讨论。

### COM-150 查看 Shadow 候选观察与样本充分性

用途：解释实时模拟观察覆盖了哪些市场时段和样本。

- V1 来源：[14G](../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §52–59/93/101/135/149/159，L1247–1368、L1818–1830、L1914–1935、L2564–2580、L2763–2777、L2903–2914。
- 原文归属与关联：研究界面；SHD-001–024活动执行及09B指标／评价已核；模拟模型主记录TRD-028–033。
- 原文性质与限制：V1 永久标 SHADOW／无生产下单权限，候选与基线精确绑定；显示信号／决定／模拟执行、时间线、时长／样本／经济指标／差异与证据。样本 SUFFICIENT/INSUFFICIENT/INDETERMINATE 由后端给出，不能按“已7天”猜足够；COMPLETED 不等于 Promotion Evidence READY。模拟对象不可混为 Live，不能因看见盈利就启用生产。
- 证据：14G全文；06A–D/15I及已读共性必要关联已核，07/08及15J已核，15K已核，10A／11和14H主记录已关联，观察PASS不等晋升资格。讨论：未讨论。
- 09A关联：[09A](../../../V1.0/QSP-09A-Shadow领域模型与Execution-v1.0.md) §230–235，L4541–4634。SHD-001–014已提取活动／共同起点／隔离／观察来源／停止和完成证据；页面显示结束仍OPEN，不造exchange ID，不能把手动stop映射为启动前CANCELLED。09B指标与充分性已核，界面仍不先行补阈值。
- 09B关联：[09B](../../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §158–163，L2919–3026。SHD-015–024和EVL-001分别对应收益／风险／交易／行为／来源覆盖、参照差异、充分性、逐规则与证据包；N/A／∞显式，delta不自动染色判优劣，PASS显著标仅证据，不授生产权限。
- 15K关联：[15K](../../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §263–274，L3594–3820。只读GET与明确计算请求分开；revision-aware SSE及重同步沿COM-018；N/A／∞、中立差异、逐check、PASS无晋升权已对照，不新增页面字段编号。

### COM-151 跟踪候选验证阶段与证据完整性

用途：定位候选还缺哪段证据，而不从界面颜色猜通过。

- V1 来源：[14G](../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §60–68/94/114–118/136–137/150/160–161，L1369–1515、L1831–1847、L2175–2283、L2581–2609、L2778–2792、L2915–2938。
- 原文归属与关联：跨研究界面；EVL-001–011/020–033与RSH-025–040维护验证及编排规则。
- 原文性质与限制：V1 按 Backtest→Walk-Forward→Shadow→Promotion Evidence 展示确切 run IDs、阶段和 evidence completeness，缺阶段为 NOT_RUN/INCOMPLETE；整体结果后端给出，不能全绿就算 PASS。stepper 只导航；后台 capability允许才看／建 Promotion Request，无 Promote Now/Make Champion。Evolution 列表按时间／阶段／状态而非默认收益造赢家，AI可在受控边界生成研究和 DRAFT，不获审批／执行晋升、Live、RiskPolicy激活权。多人权限划分按DIR-001排除，个人必要批准与来源边界仍保留。
- 证据：14G全文；06A–D/15I及已读共性必要关联已核，14H已全文关联，11A–E及研究各模块主记录已关联，具体界面映射差异保留。讨论：未讨论。
- 14H关联：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §116–127，L1846–1972。演化界面复用正式验证链，细节见COM-165；证据到请求交接沿EVL-001–005，不能另造全绿即晋升路径。
- 11C关联：[11C](../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §272–280/285–289，L3843–3960、L4013–4071。验证主记录EVL-021–024/033；明确NOT_RUN／评价FAIL／执行故障／INDETERMINATE及run completed不等PASS，钻取权威hash／条件，无手工Mark PASS。

### COM-152 并列研究结果并说明可比性限制

用途：在跨运行查看差异时说明哪些条件不相同。

- V1 来源：[14G](../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §69–79/132/147，L1516–1630、L2518–2532、L2732–2747。
- 原文归属与关联：研究界面共同比较；BKT-033 是回测比较主记录，EXP-008/013/035–045、SHD-016–024及RSH-014/017/018维护各自比较政策，跨域页面不补出统一可比性算法。
- 原文性质与限制：V1 展示后端 dataset/runtime/simulator/evaluator/windowPlan/marketPeriod 兼容性和原因，状态COMPATIBLE/PARTIALLY_COMPATIBLE/INCOMPATIBLE/UNKNOWN。不兼容仍可并列看，但不可算正式改善差值／百分比或赢家；显著标来源与时段差异。UNKNOWN 是研究展示扩展，不能默当06D的正式判断；规则与部分兼容细分未由本页面定义，不由浏览器补算。
- 证据：14G全文；06A–D/15I及已读共性必要关联已核，14H已全文关联，11A–E及研究各模块主记录已关联，具体界面映射差异保留。讨论：未讨论。

### COM-153 查看研究产物元数据与保留情况

用途：按需读取大结果并知道其身份、大小和保留条件。

- V1 来源：[14G](../../../V1.0/QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md) §111–112/122–127，L2106–2152、L2336–2446。
- 原文归属与关联：研究产物界面；COM-126–132 数据资产／保留／归档、COM-094/097资源及COM-100缓存已有主记录。
- 原文性质与限制：V1 metadata先行，显示 artifact ref/type/hash/size/retentionState，再按需读取，大文件不内嵌普通JSON；图表／时序有界范围、分页／安全降采样和懒加载，不改指标权威。关联Promotion evidence可提高保留级别，UI不自行删除；缓存不是真值。本文没有明确通用导出／下载命令，不从lazy access推导任意下载能力。
- 证据：14G全文；06A–D/15I及已读共性必要关联已核，14H已全文关联，11A–E及研究各模块主记录已关联，具体界面映射差异保留。讨论：未讨论。

- 14H关联：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §247–259，L3340–3468。研究timeline/tool calls/iteration/graph分页有界，RESEARCH负载不能饿死Live；memory与tool policy不以Redis为权威。留存规则沿既有COM-126–140，不另按资产类型重复编号。

## 已读关联与剩余缺口

研究共用交互沿 COM-002 类型命令／幂等／超时查证、COM-018/019 SSE失效重取／乱序／断线／离线、COM-020/022/023 筛选／格式／可访问性，COM-047/054 来源审计／自动化上限，COM-073–075/085/087/093 Job／协作取消／运行隔离与恢复，不重复建立规则。14G §8/78–89/102–108：UI 统一状态需显式映射领域；job attempt 不等于 run，排队／容量阻断不等于策略失败；总量未知显示不定进度，离线禁止 create/cancel/rerun/materialize。14G 的 durable RESEARCH job 与15I原 bounded executor推荐有来源强度差异，后续实现须统一，当前仅记录。

## 讨论记录与关联定位

本稿只有原文提取及第4步分组复核，没有用户逐点结论。各点保存准确原文差异与缺失契约，已读来源／历史续读事实见[INVENTORY](INVENTORY.md)，当前组进度见本稿开头及[STATE](../STATE.md)。多人角色按DIR-001已排除，其余取舍均未批准；前四步检查见INVENTORY；已准备的首卡与等待位置见STATE。

## AI研究与演化工作台（14H界面组）

以下为全文界面提取；11A–E及15O业务主记录已互引。界面状态与操作示例服从对应正式域，未统一部分明确保留，不重复编号。固定来源提交沿本稿 BASE_SHA。

### COM-154 查看AI研究总览与服务可用情况

用途：知道研究工作、模型服务和待处理事项目前处于什么状态。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §11–16/194–198/229–232，L565–643、L2722–2786、L3163–3209。
- 原文归属与关联：跨研究总览；COM-063跨模块首页、COM-046诊断，AIR-001–010维护模型调用规则。
- 原文性质与限制：V1汇集活动会话／Program、近期假设／提案、Evolution、拒绝调用／预算告警和记忆／验证交接。Provider只展示安全profile/model引用、可用／退化／不可用／限流／未知及asOf；可用不代表正确，不显示key。AI中断可能暂停研究，不应成为确定性策略／Live的直接依赖。若追踪token／成本，只作研究预算，不混为交易PnL。正常DENY不自动渲染为系统故障，是否事故由政策决定。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。

### COM-155 启动并跟踪有明确范围的AI研究会话

用途：把一次研究的目标、上下文、进展及产物对应到真实执行记录。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §17–20/148–159/168–171/196，L644–722、L2195–2325、L2391–2435、L2739–2758。
- 原文归属与关联：AI会话界面；实际调用AIR-001/009/010及上层Run RSH-028/032/034/038；COM-002/018/047/054处理命令、更新和来源。
- 原文性质与限制：V1列表／详情展示目标、Program、固定autonomy／context／budget、工具调用、假设／反事实／提案／记忆、人工等待、产物与后台timeline。显式typed start可后台返回202，打开页面不能调用模型；支持时请求取消，requested不等于cancelled。重跑创建新session保留来源；完成后的timeline/outputs不可编辑。effectiveActor为AI_SESSION，保留initiator，不能全归为发起人。UI失败／预算耗尽／不可判不隐藏，状态映射须遵正式域。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。
- 11A关联：[11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §9–13/160–165/321–322，L310–403、L2435–2509、L4040–4071。业务主记录AIR-001/009/010；正式细分context构建／调用／校验阶段，14H额外等待／预算需投影11E的RSH-028/029/030，完整会话与上层Run显示映射仍未定义。已调用provider取消best-effort，迟到只审计不自动发布；重复request与有意新session区分。
- 15O关联：[15O](../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §274–278/335–338，L4860–4952、L5954–6016。会话完成、artifact校验、假设支持、候选验证、证据包、Gate、Champion及Live分别展示，不合成SUCCESS；timeout只标AI调用，不污染已存在研究事实。

### COM-156 核对研究上下文并区分事实与AI解释

用途：看清模型实际依据哪些时间、版本和来源作出说明。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §21–27/138–147/233–246，L723–804、L2080–2194、L3210–3339。
- 原文归属与关联：研究上下文界面；实际构建与校验见AIR-002–006；COM-031决策说明、COM-057脱敏、COM-134隐私。
- 原文性质与限制：V1上下文结构化、有限范围而非数据库dump，每块显示source/asOf/revision/hash；QSP FACT与非权威AI EXPLANATION分区，不仅用颜色区分。Prompt默认只看template版本和context摘要，模型引用／可用安全hash保留；未来raw debug也须脱敏，原多人debug角色不继承。后台provider请求限大小／超时／速率，返回先parse/validate，坏输出拒绝而非猜结构；AI非确定性不替代QSP确定计算。正文安全渲染，不执行HTML/iframe/SQL/任意URL／代码；正式约束见下列11A及AIR主记录。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。
- 11A关联：[11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §14–48/63–80，L404–943、L1141–1378。主记录AIR-002–006；输入frozen且来源精确，claim类型／引用／numeric自动校验；缺权威metric不能模型补值，confidence不是概率。

### COM-157 检索并整理有来源的研究记忆

用途：找回研究结论并知道哪些已被新证据替代。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §28–37/128–137/178/225–228/247–248，L805–919、L1973–2079、L2505–2515、L3104–3162、L3340–3359。
- 原文归属与关联：research记忆界面；实际语义见RSH-006–010，COM-126–140已有保留／隐私主记录。
- 原文性质与限制：V1区分raw transcript、curated memory及各类summary/note，展示source、创建与整理来源、有效范围、supersession、retention与hash。可按type/strategy/version/hypothesis/experiment/date/status检索；如正式命令支持，可整理、注释、supersede，不能改不可变证据。旧与新或矛盾记忆可共存保留来源，整段会话不默认变curated真值。原始对话默认短于curated保留，正式证据引用按政策提升保留。未来embedding只作只读检索、不是权威；PG元数据／source refs仍为正式记录。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。
- 11A关联：[11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §99–130/170–181，L1644–2074、L2561–2701。主记录RSH-006–010；append-only修订、scope/confidence/creator、contradiction和CONTESTED、确定有界检索及可选embedding。11A memory类型／状态不同于14H展示分类／保留状态，保留适配差异，不互相覆盖。

### COM-158 查看假设、可证伪条件与评价证据

用途：把可检验主张和AI的解说分开审阅。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §38–48/172–173/199–201，L920–1062、L2436–2458、L2787–2817。
- 原文归属与关联：research假设界面；具体模型与评估见RSH-002/012–015；COM-156事实来源。
- 原文性质与限制：V1列表／详情展示statement、assumptions、预期观察、falsification、scope、证据／运行链接和evaluator来源。AI可提PROPOSED，不能凭文字设置SUPPORTED；状态由正式确定性证据与评价产生，不提供generic status PATCH。不能只写“改进策略”，要明确变更、预期影响、范围及标准。SUPPORTED不等于因果证明，14H状态示例服从11D。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。
- 11A关联：[11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §81–84，L1379–1440。主记录RSH-002；11A TESTING/INCONCLUSIVE/RETIRED与14H UNDER_TEST/INDETERMINATE/SUPERSEDED由下列11D沿用11A正式状态，页面仍需适配，不擅自改域状态。
- 11D关联：[11D](../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §246–253/259–265，L3555–3658、L3725–3804。主记录RSH-002/012–015；11D沿11A状态，不采14H示例作新枚举。显示origin、完整variants、primary/secondary、反证／充分性／复验与评价历史；无Mark Supported，事后假设可新建独立证据的事前follow-up。

### COM-159 比较反事实重放结果及其适用范围

用途：理解同一重放条件下改变某项后结果怎样不同。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §49–58/174/202–203，L1063–1189、L2459–2469、L2818–2845。
- 原文归属与关联：research反事实界面；重放／时序验证契约见RSH-016–024，复用Backtest权威计算。
- 原文性质与限制：V1显示baseline/treatment、dataset/version、scope/replayType、假设／限制及测得差异；EVENT_LOCAL不能证明完整组合经济表现，完整策略／组合重放状态服从11D。明确replay不是因果证明，不写“导致盈利”；权威结果来自QSP replay/calculators，AI只解释可能原因或下一实验。时序／输入须验证无未来泄漏，取消／创建沿typed命令。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。
- 11A关联：[11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §139–145，L2190–2279。RSH-004先记录反事实设想；未跑实际研究只能hypothesis，不能当measured result，11D重放详规及14H媒介差异见下文。
- 11D关联：[11D](../../../V1.0/QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md) §254–258/263–265，L3659–3724、L3777–3804。RSH-016–024补正式研究／结果；披露baseline/intervention/allowed differences、typed delta、历史模拟或forward媒介、compound和future-aware slice限制。14H EVENT_LOCAL/FULL_STRATEGY_REPLAY/FULL_PORTFOLIO_REPLAY未在11D正式模型定义，仍是待适配显示示例，不声称已提取三类实现。

### COM-160 审阅类型化策略提案并确认生成草稿

用途：看清提案会改变什么，再把有效计划转成可继续验证的草稿。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §59–79/175/204–208，L1190–1406、L2470–2479、L2846–2898。
- 原文归属与关联：evolution/ai提案界面，Mutation Engine见EVL-012–019；STR-002/005草稿／冻结、COM-027已有编辑入口。
- 原文性质与限制：V1 Proposal并非StrategyVersion，分开proposal状态与validation状态；展示base、objective/rationale、typed操作before/after、MutationPlan/hash、结果与来源会话／假设。禁止源码diff或任意JSON Patch作为正式计划，不从AIprose自动生成配置。Materialize经确定性校验只生成DRAFT，并deep-link策略编辑；不自动Freeze/Promotion。确认披露base、proposal、hash、typed changes和预期DRAFT；11E若许可自动materialize仍只DRAFT，未据界面裁决具体自治权限。操作类型示例服从正式Engine。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。
- 11A关联：[11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §85–96/166–169/198–203，L1441–1612、L2510–2560、L2904–2964。候选物化主记录EVL-012，实验建议RSH-011；draft-only、hash/review/过期检查和来源，11B详规见下文及EVL主记录。
- 11B关联：[11B](../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §244–254，L3556–3728。主记录EVL-012–019及RSH-011；typed变更／正式操作名按11B，不沿14H概括示例。显示semantic diff/warmup/compatibility/duplicate链接，preview不承诺绩效、range建Experiment DRAFT，实际物化门槛由后台提供。

### COM-161 查看并配置有边界的研究计划

用途：明确自动研究可以做哪些步骤、在什么范围内运行。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §80–90/160–167/176/209–213，L1407–1542、L2326–2390、L2480–2491、L2899–2965。
- 原文归属与关联：research编排Program界面；实际归属／生命周期见RSH-025–028/031–040；工具COM-162、预算COM-163、人工等待COM-164。
- 原文性质与限制：V1详情展示目标、自治级别、typed DAG、工具／预算／人工门政策、会话、产物、验证及审计；MANUAL/ASSISTED/BOUNDED_AUTONOMOUS为界面示例服从11E。节点只来自有界目录，不是任意代码。仅DRAFT/PAUSED等正式允许状态可编辑，ACTIVE关键语义建议新ProgramVersion，禁止热改；运行session冻结Program/工具/预算/自治snapshot，后改不追溯改写运行或完成会话。原多角色owner分工排除，个人研究范围和自动化上限仍待讨论。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。
- 11E关联：[11E](../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §319–325/332–337，L4234–4318、L4401–4478。RSH-025–028/031–040已补Program/Run/Workflow与正式ASSISTED/SUPERVISED/BOUNDED_AUTONOMOUS，14H示例MANUAL命名须适配。ACTIVE Workflow改版供newRun，不在暂停时热改旧frozenRun；操作披露本次继续范围。

### COM-162 检查研究工具政策与每次允许或拒绝的调用

用途：知道AI请求了什么、为何被允许或拦截、实际得到什么。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §91–102/156–159/197–198/211–213，L1543–1677、L2272–2325、L2759–2786、L2927–2965。
- 原文归属与关联：研究工具界面；实际注册／执行边界见RSH-033/034，COM-054已有敏感操作上限，COM-047审计。
- 原文性质与限制：V1展示正式registry的schema、范围、side effect class、actor/autonomy上限、成本与状态；不必注册不存在的危险工具来展示禁用。调用按schema→scope→权限→budget→production boundary，ALLOW/DENY和原因及safe typed输入摘要永留timeline，执行结果指向exact artifact/run。ALLOW不是结果正确或正式证据，拒绝不隐藏也无override按钮；禁止工具目录沿COM-054，不另造权限功能。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。
- 11A关联：[11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §187–193，L2772–2853。11A工具只读frozen context／已授权证据／schema校验，14H研究Job创建与mutation工具须11E说明范围分层，当前不认定相互替代。
- 11E关联：[11E](../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §61–68/137–152/317–318/330–331，L1079–1211、L2106–2287、L4211–4233、L4375–4400。主记录RSH-033/034；registry version、ALLOW/DENY、hash结果／原因与overlay可查；11A只读session与11E研究执行policy协商仍是待明确边界，不把所有model会话扩权。
- 15O关联：[15O](../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §279–280/337，L4953–4979、L5990–6002。拒绝请求高可见并留审计；WAITING_HUMAN显示exact gate/scope hash/budget effect/requested task，不能静默丢掉越界尝试。

### COM-163 查看研究预算及耗尽原因

用途：在自动研究消耗超出边界前看到限额、用量和剩余。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §103–107/214–215/231–232，L1678–1735、L2966–2984、L3191–3209。
- 原文归属与关联：研究预算界面；计量／准入契约见RSH-030及AIR-007/EVL-025，不能和POR风险预算混用。
- 原文性质与限制：V1显示tool calls/jobs/candidates/runtime及启用时token/cost各limit/used/remaining/state/asOf；UNKNOWN不得显示0。耗尽按正式policy停止或暂停，AI不能自增预算。预算图有数值文本；这不是策略资金、收益或生产Kill Switch。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。
- 11A关联：[11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §49–52，L944–1010。AIR-007按每日session/单次tokens/每日cost限制新模型调用；11E更广工具／Job预算见下文，不替代AIR本地上限。
- 11E关联：[11E](../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §95–118/326，L1568–1878、L4319–4337。主记录RSH-030，Run冻结预算、原子reserve/consume/release、child扣减和耗尽停止；总数与局部AIR/EVL额度均受约束，不与交易capital混用。

### COM-164 处理等待个人决定的研究继续请求

用途：在看清范围与证据后决定是否让研究继续。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §108–111/216–217，L1736–1782、L2985–3008。
- 原文归属与关联：research个人Human Gate界面；正式用例见RSH-029，正式晋升仍EVL-005。
- 原文性质与限制：V1 WAITING明确需要什么决定、关联请求、上下文／证据及原因；若允许个人approve，明确仅研究继续，例如继续研究、生成draft或扩大研究范围。NOT_REQUIRED/WAITING/APPROVED/REJECTED/EXPIRED示例服从正式域；不能继承为Promotion批准或生产操作权限。多人权限角色按DIR-001排除，不连带删除必要个人确认。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。
- 11A关联：[11A](../../../V1.0/QSP-11A-AI-Research-Context与Research-Memory-v1.0.md) §166–171，L2510–2588。RSH-005 artifact复核与RSH-006记忆发布政策已补；仍不等EVL-005晋升批准，11E继续研究Gate见下文，和产物复核不同对象。
- 11E关联：[11E](../../../V1.0/QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md) §85–94/327–329，L1433–1567、L4338–4374。主记录RSH-029；正式Gate PENDING/APPROVED/REJECTED/EXPIRED/CANCELLED，hash精确绑定、一次对象状态、expiry与HUMAN来源。14H WAITING/NOT_REQUIRED为显示示例需适配，不能审批新对象或自动超时同意。

### COM-165 查看演化迭代、候选谱系与停止原因

用途：追溯候选从何产生、验证到哪一步以及为何停止研究。

- V1 来源：[14H](../../../V1.0/QSP-14H-AI-Research与Evolution-Workbench-v1.0.md) §112–127/218–224，L1783–1972、L3009–3103。
- 原文归属与关联：evolution界面；候选生成／循环见EVL-012–033，验证展示复用COM-151，正式晋升EVL-001–011。
- 原文性质与限制：V1列表／详情展示base、Program、iteration、budget、parent→proposal→MutationPlan→DRAFT→freeze→Backtest/WF/Shadow→评价／next action及来源图。状态与计数来自后台，不算单一Evolution Score或把某节点标winner，当前Champion最多作外部参照。停止原因如上限、无有效变更、人停止、全部失败和预算耗尽如实显示，不等于生产Kill。完成不自动Promotion ready；只可在正式capability允许时查看／创建请求，不在此执行切换或拖拽晋升。图须有表格替代、候选数有界，页面不能隐式开始下一轮。
- 证据：14H L1–5087全文已读；11A–E/15O及AIR/RSH/EVL主记录已关联，页面差异见本点。讨论：未讨论。
- 11B关联：[11B](../../../V1.0/QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md) §156–170/253–254，L2375–2601、L3704–3728。mutation派生来源沿STR-011，不另建立第二谱系权威；正式迭代／验证见下列11C。
- 11C关联：[11C](../../../V1.0/QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md) §272–289，L3843–4071。EVL-020–033已补完整活动／预算／代际／复核／停止与恢复。显示稳定候选列表不自动排名，Pause／Stop Gracefully／Cancel分开，已验证仅Build Promotion Evidence；模型面板标解释建议。

## 研究验收支撑

### COM-166 用固定模型场景复查研究边界与故障处理

用途：不用远程模型和真实资金，也能重复检查研究流程、权限及恢复是否符合预期。

- V1 来源：[15O](../../../V1.0/QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md) §243–250/289–319/358–360/368–371，L4340–4474、L5135–5753、L6409–6453、L6814–6900。
- 原文归属与关联：AI研究验收支撑，AIR-005/008/009、RSH-028–038、EVL-012–033提供被核能力；COM-062测试网验证独立，13A/B系统场景与隔离环境见COM-195/196/206/209，FakeAI只是其中一类支撑。
- 原文性质与限制：V1要求test/acceptance-only FakeAIModelGateway，按固定scenario模拟合法／坏schema／假引用／未知与禁止tool／timeout／暂时或永久故障／取消后迟到／usage。验证有限循环、预算并发、恢复不重复、禁止生产副作用、AI关闭或故障时核心独立。FakeModel在production禁止加载；CI不依赖付费远程模型。真实provider smoke仅可选且未运行如实NOT RUN；fake通过不证明真实模型质量、盈利或可上线。这里仅记录验收能力及证据条件，不执行任何旧测试／开发指令，不把测试类拆成功能点。
- 证据：15O全文读取并与11A–E、14H已提取规则关联；13A/B及15Q/R工程验收已有主点已关联；本点不证明真实provider质量或运行验收通过。讨论：未讨论。

## 上线验收与分阶段启用

### COM-167 制定版本化的实盘上线验收计划

用途：明确进入真实资金阶段前必须拿出哪些证据。

- V1 来源：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §1–7/23–36/240–245，L35–308、L543–756、L3420–3496。
- 原文归属与关联：跨模块ProductionAcceptancePlan；COM-109/110发布候选、COM-168执行与COM-169证据，11个业务模块提供既有权威事实。
- 原文性质与限制：V1不可变versioned plan明确required/conditional checks、drills、approvals与hash，覆盖build/dependency/config/DB/backup/security/market/account/reconciliation/strategy/promotion/risk/execution/recovery/ops/observability/frontend/runbook/operator/rollback/launch。required必须PASS，无手工override；NOT_APPLICABLE只给plan声明的optional/conditional项。部署成功、Champion、Shadow PASS或账户READY各自都不能代替验收；验收证明工程／恢复条件，不保证盈利、不自动启Live。多人备岗与角色分工按DIR-001排除，个人操作证据仍见COM-171。
- 证据：10F全文已读提取，与已有发布／恢复／交易及风险规则对应；14E/J、12P及13系/15S验收主记录已关联，具体投产差异见各点。讨论：未讨论。

### COM-168 运行上线检查并追溯结果与重试

用途：从每个失败或缺证结果定位原因，避免用勾选代替验证。

- V1 来源：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §19–36/45–55/68–101/143–159/234–245/257–260/382–386，L476–756、L866–999、L1158–1556、L2063–2290、L3316–3496、L3627–3679、L4607–4660。
- 原文归属与关联：跨模块ProductionAcceptanceRun/Check；COM-167计划，COM-109/101运行环境／配置，COM-169最终结果。
- 原文性质与限制：V1绑定exact release/plan/environment，执行typed check并保留actual/expected/source/hash/观察时间与expiry；状态CREATED/RUNNING/PASS/FAIL/INDETERMINATE/CANCELLED。全部required通过且无blocking证据才PASS；至少required FAIL则FAIL，缺证／中断／hash不符可INDETERMINATE，混合两类情况的完整优先表未说明。重试创建新attempt不覆盖，final使用latest valid completed并固定引用，同run/check不能并发两个权威final。按分类查看矩阵、hash/时间/有效期并钻取证据；前端不自算通过。验收核对当前账户／策略／资金／风险等来源，不复制其权威、不修改交易事实；保留withdraw权限即blocking、TESTNET/PRODUCTION错配拒绝、required告警路由可达等原条件。
- 证据：10F全文已读提取，与已有发布／恢复／交易及风险规则对应；14E/J、12P及13系/15S验收主记录已关联，具体投产差异见各点。讨论：未讨论。

### COM-169 冻结最终验收证据并检查是否仍然适用

用途：确认验收结论对应当前产物、环境及仍新鲜的证据。

- V1 来源：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §37–44/102–110/226–238，L757–865、L1557–1649、L3182–3393。
- 原文归属与关联：跨模块ProductionAcceptanceSnapshot；COM-101/105配置与漂移，COM-172授权引用，COM-153证据产物及COM-127/128保留政策。
- 原文性质与限制：V1finalize重新核每类validFor/hash，新鲜度失效不能沿旧PASS；冻结semantic acceptanceHash及release/environment/config/migration和各域证据。新artifact（即使一行代码）或关键环境变化新Run；plan允许且未过期可复用既有证据但保存source/hash/expiry，最终snapshot新建。配置行为值冻结、只保存secret引用，live flags/凭据绑定/执行与恢复政策等重大变更新验收，小显示偏好可分类豁免。§102验收时双flag=false而§43将flag变化列为完整重验，向真实启用配置过渡的规则未完整给出；不擅自加豁免。正式验收与授权不由普通API硬删；12F受控清理须保护治理引用／hold，具体资产与最小证据保留映射尚待设计。
- 证据：10F全文已读提取，与已有发布／恢复／交易及风险规则对应；14E/J、12P及13系/15S验收主记录已关联，具体投产差异见各点。讨论：未讨论。
- 12P关联：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §1–8/264–268，L43–469、L4066–4114。12P正式引用已完成10F ProductionAcceptance，通过关联记录绑定readiness，不能修改旧不可变验收。验收通过不等当前就绪，更不等批准启用；动态后续证据独立记录。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §67–69/147–156，L1352–1375、L2296–2422。readiness页分开历史Acceptance PASS/FAIL/INDETERMINATE及适用性STALE与当前动态证据，deployment/schema/敏感配置/关键flag或实质漂移由backend判旧证据失效。不能把UI的STALE当改写已冻结验收快照，也不将当前READY当永久证书。
- 12M时间关联：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §183–187/233–236，L2687–2754、L3254–3300。上线验收／部署后／DR切换需fresh ClockHealth与source证据、预期policyHash、无近期unsafe jump及有效监测；启动或恢复可运行应用但Live未就绪，旧snapshot不可跨process generation复用。host observer是否必需按COM-058所留适用性差异核对，不把验收PASS当持续健康。
- 12I接口关联：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §233–236，L3413–3463。验收要求OpenAPI生成／diff、major兼容、无未解决breaking、幂等持久化健康、SSE认证及敏感操作边界证据；这是一组验收来源，不表示本轮已运行。COM-192契约变更与COM-193恢复保留主记录。
- 14M验收界面关联：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §1–5/85–91，L45–419、L1678–1773。COM-194–206为系统验收／RC证据链，不能据SystemAcceptanceGate或CoverageGate PASS直接生成10F ProductionAcceptance；ReleaseApproval、Deployment、当前Readiness、GoLive继续分开。此处是源码要求映射，不把本次文档自检当任何运行验收。
- 13E发布准备补核：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §125–129/185–195/219–220，L2080–2162、L2937–3080、L3528–3575。13E handoff只expected生产状态，10F/12P仍以actual deployed artifact/config/schema/account/readiness重新证明；handoff hash可记provenance但不代替动态证据。部署后Live仍DISABLED，另行ProductionAcceptance/Readiness/GoLive，known issue/residual risk不能豁免Clock UNSAFE等实时阻断。

### COM-170 在不下真实订单的情况下预演执行请求

用途：验证准入、风险与订单构造链是否能正确到达最终屏障。

- V1 来源：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §102–119/272，L1557–1770、L3838–3863。
- 原文归属与关联：共性验收执行预演，TRD-007/016/059拥有正式准入／发送边界，COM-062另管真实测试网验证。
- 原文性质与限制：V1验收Live双开关默认false、Guard BLOCKED；dry-run复用正式request builder/clientOrderId/filter/fee/preflight/risk guard，BUY及隔离fixture SELL保留intent/eligibility/risk/normalized request/expected block证据。允许必要生产只读time/account/exchangeInfo/known-order query，绝不生产place/cancel，不对真实Position产生写入。EXPECTED_BLOCK区别异常告警。真实小额测试单不是验收前置，首单属于独立staged launch；如何在上游disabled正常拒绝与预演下游builder之间分离上下文仍须实现契约，不能绕过真实守卫。
- 证据：10F全文已读提取，与已有发布／恢复／交易及风险规则对应；14E/J、12P及13系/15S验收主记录已关联，具体投产差异见各点。讨论：未讨论。

### COM-171 按隔离场景演练故障恢复及个人操作

用途：验证系统出错后能恢复事实，并确认操作者会使用必要控制。

- V1 来源：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §56–67/79–80/117–142/143–175，L1000–1157、L1296–1320、L1730–2062、L2063–2503。
- 原文归属与关联：共性验收drill；COM-062测试网、COM-079指南、COM-118–125备份恢复、COM-117发布回退及TRD/ACC/POR既有规则提供能力。
- 原文性质与限制：V1在隔离mock/fault-injection/Testnet或production-like环境记录UNKNOWN同ID查询且保留预算、断流补Fill、重复／乱序、kill-vs-submit、ReArm拒绝过期证据、托管撤单竞态、并发限额、crash points与DB/Redis重启；不重复经济效果、不fake close、无SellAll。备份必须实际restore核counts/hashes/Flyway/关键交易事实并比较配置RPO/RTO，不能只证明文件存在；发布回退需schema兼容或已演练restore停机方案。HIGH/CRITICAL告警实际触发并核路由／去重／恢复；关键Runbook与个人识别UNKNOWN／限制执行／按证据ReArm的操作要留演练证据，阅读文档不等通过。旧primary/backup operator与多人LIVE_ADMIN/VIEWER安排已排除，不自动去掉个人恢复能力。这里仅提取，未运行演练。
- 证据：10F全文已读提取，与已有发布／恢复／交易及风险规则对应；14E/J、12P及13系/15S验收主记录已关联，具体投产差异见各点。讨论：未讨论。

- 15S实施对照：[15S](../../../V1.0/QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md) §26–58/206–213，L779–1261、L3307–3415。UNKNOWN/恢复破坏性场景在fake/Testnet/隔离环境，生产只验证接线与不发单dry-run，不能故意制造真实资金结果不明。备份实际restore与告警实际可达个人渠道、Runbook操作演练都有证据；旧多人协作排除不取消个人可操作性，模拟演练通过不等真实投产通过。

### COM-172 为具体环境与证据作出可失效的个人上线许可

用途：防止旧验收或别的账户版本被用来放行当前真实执行。

- V1 来源：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §176–186/251–256/261，L2504–2648、L3549–3626、L3680–3694。
- 原文归属与关联：跨模块LaunchAuthorization；COM-169验收证据，TRD-059独立Guard与TRD-049运行意图，EVL-005策略晋升批准另行。
- 原文性质与限制：V1只有PASS才可显式Human授权，精确绑定release/acceptance/environment/config/account/portfolio/Champion+revision/riskPolicy/launchPlan及expiry/hash，可ACTIVE/EXPIRED/REVOKED/CONSUMED。任一关键对象／blocking incident／required reconciliation改变使旧授权失效，Champion或风险变更新delta验收与授权；AI无此权力。首stage成功可CONSUMED而§251仍要求ACTIVE才能ARM，消费时序／后续重启re-arm没有完整衔接，保留缺口。准许上线不绕过正常准入、不默认满额，旧角色分工不继承。
- 证据：10F全文已读提取，与已有发布／恢复／交易及风险规则对应；14E/J、12P及13系/15S验收主记录已关联，具体投产差异见各点。讨论：未讨论。
- 12P关联：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §88–108/419，L1545–1875、L6708–6948。12P新增exact GoLiveApproval及激活执行层见COM-182/184，仍要求保留10F边界，未明确消除本点CONSUMED与ARM需ACTIVE的矛盾；不假定两个approval只是别名。

### COM-173 配置分阶段上线计划与额外资金限额

用途：在正常风险上限内先以更小规模观察真实运行。

- V1 来源：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §187–199，L2649–2828。
- 原文归属与关联：跨模块ProductionLaunchPlan/LaunchStageRiskCap；POR-028–040风险规则保持主记录，COM-174执行阶段。
- 原文性质与限制：V1至少2stage，首stage显著收紧且不能直接全部允许资金；不硬编码三阶段或金额。计划明确caps、minimum duration、可选minimum completed trades、advance要求、rollback triggers及hash。cap可限active positions、单仓quote预算、总deployed capital、daily open notional，只收紧原ACTIVE风险，effectiveLimit=min(policy,cap)，不修改不可变风险政策。阶段PENDING/ACTIVE/COMPLETED/FAILED/CANCELLED；具体总资金口径及stage变更与并发预留原子边界仍需同POR规则精确对接，不产生第二套资金账。
- 证据：10F全文已读提取，与已有发布／恢复／交易及风险规则对应；14E/J、12P及13系/15S验收主记录已关联，具体投产差异见各点。讨论：未讨论。
- 12P关联：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §115–116/221/335–336，L1970–1999、L3501–3522、L5218–5241。12P要求初期保守资金由既有RiskPolicy／StrategyConfig／capital配置表达，拒绝隐藏launch-only规则，§221将渐进ramp列未来；10F却明确至少两stage及额外LaunchStageRiskCap。可分离阶段治理与限额来源，但两层正式对接原文未全，保留差异，不自动取消分阶段或另造第二风控。

- 15S实施对照：[15S](../../../V1.0/QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md) §79–104/163–172，L1574–1918、L2775–2871。仍明确至少两stage，Stage1通常严格小于既有RiskPolicy；只有Human证明原policy已经最小才允许例外。四类cap取min、不写第二套资金事实；扩容依运行证据与个人批准，非盈利自动加额。12P渐进ramp列未来的差异仍在；stage更新和并发资金预留的正式原子接线未补全。

### COM-174 核对当前条件后人工启用或扩大上线阶段

用途：每次扩大真实执行能力前复核运行稳定性与当前限制。

- V1 来源：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §200–207/213–217/246–256/263–266，L2829–2920、L2993–3074、L3497–3626、L3712–3768。
- 原文归属与关联：跨模块stage activation/advance，TRD-049/054/056/059控制／恢复／Guard，COM-172授权、COM-173计划。
- 原文性质与限制：V1人工显式activate/advance，核持续时间、配置时的完成交易数、UNKNOWN=0、无critical incident/hard breach、对账／风险／私有流／执行通道健康；盈利不自动加额。上线依次exact产物环境、startup恢复、对账／Champion／risk、stage cap、Guard arm、明确LiveControl及再评价；可先EXIT_ONLY再ENABLED，部署不会自动启用。UI分开Guard与Control，明确启用真实交易所副作用、比较旧新cap和证据，不用模糊Start。授权CONSUMED与重新ARM、验收配置false→enabled的衔接分别见COM-172/169，未补造原子状态机。
- 证据：10F全文已读提取，与已有发布／恢复／交易及风险规则对应；14E/J、12P及13系/15S验收主记录已关联，具体投产差异见各点。讨论：未讨论。

### COM-175 降低上线阶段或中止上线且保留现存交易事实

用途：发生关键异常时迅速限制继续扩大风险并保留恢复依据。

- V1 来源：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §205–207/218–221/267–268，L2898–2920、L3075–3132、L3769–3786。
- 原文归属与关联：跨模块launch regression/abort；TRD-049/050/059最终权限，COM-069事故和COM-117发布回退独立。
- 原文性质与限制：V1降cap或halt可自动／个人快速收紧，扩大只人工；关键gate失败abort，记录reason/stage/actor/Positions/Orders/UNKNOWN/control，不被复杂审批阻塞。默认DISABLED或EXIT_ONLY并Guard BLOCKED；已有仓位不删除／fake close，原文建议由operator据10D考虑EXIT_ONLY持续管理。但Guard BLOCKED拒绝全部mutation，怎样保持必要exit执行未完整说明；记录冲突，不凭此授权绕屏障或清仓。
- 证据：10F全文已读提取，与已有发布／恢复／交易及风险规则对应；14E/J、12P及13系/15S验收主记录已关联，具体投产差异见各点。讨论：未讨论。
- 12P关联：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §125–140/292–294/330/412，L2139–2375、L4639–4678、L5156–5167、L6186–6191。12P策略化异常至少ENTRY_BLOCK，严重时HALT/quarantine，自动只能收紧、现存订单继续事实恢复；若执行可信可安全管理原仓位，不默认cancel-all或强卖。abort留exact原因、证据与控制结果，关联Incident/Postmortem；发布回退归12E，restore归12C，均不自动恢复Live，任何abort后旧批准不可复用，需新review。10F默认Guard BLOCKED与这里保留安全退出条件的对接未完整，不能据此绕Guard。

- 15S实施对照：[15S](../../../V1.0/QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md) §146–162，L2534–2774。15S将Guard BLOCKED限定为safe/appropriate且交正式规则决定，并建议已有仓位通常EXIT_ONLY；比10F默认全部BLOCKED更有条件，但仍没有精确列出Guard与允许exit的组合表。abort保留订单/仓位/UNKNOWN并按既有恢复，rollback可NO/APP/FORWARD_FIX/RESTORE/HOLD，不能自动强卖或必然回退；恢复后旧readiness/approval/preflight不复用。

### COM-176 重点观察首单、首笔往返与上线稳定窗口

用途：核实真实成交和账务链一致后，再判断是否具备扩大阶段的运行条件。

- V1 来源：[10F](../../../V1.0/QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md) §208–212/222–225/262，L2921–2992、L3133–3181、L3695–3711。
- 原文归属与关联：跨模块上线监测；TRD订单／Fill、POR成本／PnL／资金释放、ACC对账保持各自权威，COM-067确认告警。
- 原文性质与限制：V1首真实order仍过全部正常gate、UI/告警加强观察；首Fill核order/quantity/price/commission/Position/Portfolio/exchange balance/reconciliation，首完整entry/exit核PnL/cost/fee/capital release。稳定窗口跟踪UNKNOWN、reject、对账／断流／Fill lag、风险拒绝、capital drift、fee valuation、告警与个人干预；HIGH/CRITICAL须ack且无未解critical才可advance。首单成功不免minimum duration和已配置最少交易数，收益仅参考；不把一次成功扩大成全面恢复验收。
- 证据：10F全文已读提取，与已有发布／恢复／交易及风险规则对应；14E/J、12P及13系/15S验收主记录已关联，具体投产差异见各点。讨论：未讨论。
- 12P关联：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §109–124/245–251/287–291/339–345，L1876–2138、L3807–3905、L4557–4638、L5258–5340。12P强制有policy规定最小／最大时长及采样点的观察窗口，分钟示例非固定数；轻量typed健康／异常证据cover核心源，ACTIVE/HEALTHY/DEGRADED/ABORT_REQUIRED/COMPLETED独立显示。没有自然信号不强制交易，可按policy以FIRST_LIVE_TRADE_PENDING完成观察，之后首单仍补证据；与10F已配置最少完成交易数的条件需区别适用。UNKNOWN首单立刻禁入并正常恢复，不第二次提交；首Fill核实际费用／账务。正常亏损不等技术上线失败，盈利不等技术成功或自动扩容。

- 15S实施对照：[15S](../../../V1.0/QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md) §130–145/163–180/263–264，L2265–2533、L2775–2973、L4329–4365。首单未自然发生不算失败、不制造订单；政策明确首单证据是完成前必需还是后续阶段补齐，已配置minCompletedTrades仍须满足。由此区分12P FIRST_LIVE_TRADE_PENDING与10F可选最少交易数的适用条件，不能概括为无首单一律完成或一律失败。真正Fill/往返发生后仍核账务/费用/对账，不用Testnet冒充。

## 当前投产就绪与上线治理

### COM-177 配置版本化投产要求、适用性及新鲜度政策

用途：使每次审查明确哪些证据必需、何时过期以及哪些条件不可例外。

- V1 来源：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §9–13/46–72/147–160/381–392，L470–562、L1044–1359、L2464–2668、L5818–5969。
- 原文归属与关联：ReadinessRequirementCatalog／ProductionReadinessPolicy；COM-167是10F验收计划，本点是12P当前投产治理规则。
- 原文性质与限制：V1目录逐类定义typed requirement、severity、blocking、freshness、compatibility与waivable，政策DRAFT/ACTIVE/RETIRED、ACTIVE不可变，放宽需个人明确原因与审计。首次Live全目录不缩减，常规重新部署可复用适用静态证据而不删安全类别；生产环境身份来自可信部署配置，不可套DEV/PAPER减配政策。覆盖产物／质量性能供应链／配置身份凭据／行情账户恢复／资金风险Champion／时钟完整性／DB容量缓存／备份灾备／观测事故／指南及个人可操作性。首次Kill/ReArm/UNKNOWN恢复/对账/还原核验/告警送达演练不可伪造或豁免；具体多人值班／分权按DIR-001排除，个人上线时可联系与有能力处理异常仍保留。
- 证据：12P全文已读，10F/14E及现有发布／风险／恢复必要关联已核；14J、15S及既有保护／治理／验收主记录已关联，未决契约见各点。讨论：未讨论。

### COM-178 收集当前上下文的就绪证据并呈现阻断项

用途：让个人知道现在要启用的确切版本是否具备仍然适用的依据。

- V1 来源：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §14–28/37–40/147–160/177–184/319–324/358–361/393–399，L563–796、L908–968、L2464–2668、L2944–3056、L5010–5103、L5516–5579、L5970–6050。
- 原文归属与关联：ProductionReadinessReview／ReadinessEvidenceSnapshot／Blocker；引用COM-169历史验收，COM-177政策和各模块权威read model。
- 原文性质与限制：V1显式新review收集typed证据，固定release/deployment/artifact/config/schema/risk/Champion/account/environment/policy与hash；PASS/FAIL/INDETERMINATE/NOT_APPLICABLE和适用性／STALE分别显示，缺必需证据不可判，不能拿截图、绿色总分或自由备注代替机器可验证关键事实。静态产物证据可按兼容性复用，动态证据必须有效期；变化使旧批准失效，历史review不重开。阻断项OPEN/ACK/RECOVERED/RESOLVED/WAIVED区别保留，恢复不等消除。页面展示阻断、豁免、未知、证据时间、批准与当前context差异，可导出带refs/hash的ReadinessReport，DB记录仍权威。§358是跨对象总流程，不能合并成§28单Review枚举；§399并发示例SUPERSEDED不在原Review枚举，需适配。
- 证据：12P全文已读，10F/14E及现有发布／风险／恢复必要关联已核；14J、15S及既有保护／治理／验收主记录已关联，未决契约见各点。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §147–156/171–178，L2296–2422、L2600–2685。当前就绪matrix列每项state/asOf/freshness/source/reasons/blocking，具体阻断可跳到行情／clock／对账／risk／完整性／订单／incident／config／capacity。READY/NOT_READY/STALE/INDETERMINATE是当前read model，不替代12P Review审批生命周期；来源未知不可READY。

### COM-179 对精确就绪审查作出个人批准、拒绝或暂候决定

用途：把人的投产判断和系统收集的事实分开保存。

- V1 来源：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §27–36/165–170/369–374/397–399，L763–907、L2732–2850、L5666–5749、L6009–6050。
- 原文归属与关联：ReadinessDecision；COM-178提供冻结证据，COM-182为另一次Go-Live计划批准。
- 原文性质与限制：V1只有Human可APPROVE/REJECT/HOLD，HOLD不伪装拒绝或批准；决定带reason、context/snapshot hash与来源并追加历史，一次仅有当前exact context批准。关键context变化并发批准须拒绝／失效，无中间假批准；人工确认仅适用于个人在场、沟通可用等不能自动核验事项，并绑定窗口期限，不能手填Clock/UNKNOWN/产物digest为正常。AI可整理建议、SYSTEM可集证据，均无批准权；多reviewer、部署者与批准者分离是已排除组织安排，不从原文恢复。
- 证据：12P全文已读，10F/14E及现有发布／风险／恢复必要关联已核；14J、15S及既有保护／治理／验收主记录已关联，未决契约见各点。讨论：未讨论。

### COM-180 审阅有范围、有期限的非关键投产例外

用途：让被容许的暂时缺口公开可见且不会被冒充检查通过。

- V1 来源：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §41–45/239–244/278–279，L969–1043、L3719–3806、L4439–4474。
- 原文归属与关联：ReadinessWaiver；COM-178阻断项，区别COM-144完整性异常例外和COM-167必需验收不覆盖。
- 原文性质与限制：V1只对policy明确可豁免的要求，以个人批准、风险评估、补偿控制、exact context、期限留证；WAIVED不等PASS，到期使review失效或阻断。UNKNOWN、digest不符、关键凭据／授权／Clock／完整性／对账／风险／Guard或fail-closed失效、Q0与供应链关键不符等不可豁免，无waiver-all或最后一刻忽略。不能把blocking issue移到follow-up规避，也不能借12P例外改写10F全部required PASS规则；两层具体兼容条件留待明确。
- 证据：12P全文已读，10F/14E及现有发布／风险／恢复必要关联已核；14J、15S及既有保护／治理／验收主记录已关联，未决契约见各点。讨论：未讨论。

### COM-181 准备绑定变更和时间窗口的上线计划

用途：在开始前明确要执行的步骤、观察要求和异常时的收紧路径。

- V1 来源：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §73–87/215–224/351–357/385–388，L1360–1544、L3431–3558、L5416–5515、L5862–5928。
- 原文归属与关联：GoLivePlan／GoLiveWindow；COM-112变更、COM-113冻结、COM-173分阶段限额。
- 原文性质与限制：V1计划引用ChangeRequest／DeploymentPlan／就绪审查和exact context，列UTC窗口、步骤、观察、abort与回退条件；INITIAL_LIVE、POST_DEPLOYMENT_REENABLE、POST_INCIDENT_REENABLE、POST_DR_REENABLE分别补对应证据，无NORMAL捷径。窗口过期未启动须新final review；冻结禁止普通部署／配置／risk／Champion／凭据／schema变更，但允许恢复／对账／事故减损，紧急修正仍需变更记录、个人批准及新证据。首投产需人在场，时机由人选，不由AI预测市场。DR须切换批准／tombstone重放／完整对账和完整性等，不以restore成功当启用。
- 证据：12P全文已读，10F/14E及现有发布／风险／恢复必要关联已核；14J、15S及既有保护／治理／验收主记录已关联，未决契约见各点。讨论：未讨论。

### COM-182 批准确切上线计划并在变化后重新批准

用途：防止同意过的旧方案被用于不同窗口、账户或运行状态。

- V1 来源：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §88–91/165–170/279/359–361/378–384，L1545–1608、L2732–2850、L4460–4474、L5542–5579、L5778–5861。
- 原文归属与关联：GoLiveApproval；COM-179就绪判断、COM-172的10F LaunchAuthorization独立来源待对接。
- 原文性质与限制：V1个人显式批准exact planHash/contextHash/evidence snapshot与有效期；修改步骤、窗口、context或abort条件即旧批准失效，审批只留事实、不自动arm/enable。AI、SYSTEM、AUTOMATION、CI均不可批准；未来assistant也只可承载真实个人授权的typed命令。原文没有完整说明GoLiveApproval与10F ACTIVE/CONSUMED LaunchAuthorization的消费映射；同时§26把Guard状态变化列失效条件，而计划本身先arm，计划内预期改变如何排除误失效仍缺精确契约。
- 证据：12P全文已读，10F/14E及现有发布／风险／恢复必要关联已核；14J、15S及既有保护／治理／验收主记录已关联，未决契约见各点。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §157–166，L2423–2565。上线页显示exact release/deployment/acceptance/readiness/config/risk/Champion/environment及批准hash与来源；关键状态改变STALE，Approve与Enable独立，无一次点击自动启用。正式12P还绑定plan/window/context等，14J简化view不能丢这些审批依据。

### COM-183 在扩大生产权限前即时核验权威状态

用途：避免审查后出现的新异常被旧的绿色证据掩盖。

- V1 来源：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §92–97/155–160/280/300–302/403–405，L1609–1682、L2584–2668、L4475–4491、L4748–4786、L6079–6117。
- 原文归属与关联：FinalPreFlightSnapshot；COM-182批准，COM-184启用，业务模块提供权威状态。
- 原文性质与限制：V1执行前即时查实际artifact/config/risk/Champion/clock/行情私有流/对账/UNKNOWN/完整性/事故限制/DB/Guard/凭据，PASS/FAIL/INDETERMINATE与refs/hash/time保存；任一阻断FAIL或不可判停止，无last-second ignore。不用UI缓存或昂贵全库深扫替代有界权威检查；治理store、关键审计／事务失败则fail-closed。preflight后并发新UNKNOWN、Kill或abort仍须由原控制和执行边界最终阻断，不能把一张PASS快照当持续放行锁。
- 证据：12P全文已读，10F/14E及现有发布／风险／恢复必要关联已核；14J、15S及既有保护／治理／验收主记录已关联，未决契约见各点。讨论：未讨论。

### COM-184 按顺序启用、核实结果并恢复中断的上线执行

用途：每一步都能判断实际完成情况，超时后不重复增加权限。

- V1 来源：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §98–108/185–191/281–286/299–308/400–415，L1683–1875、L3057–3154、L4492–4556、L4733–4856、L6051–6231。
- 原文归属与关联：GoLiveExecution／ActivationStep；只编排TRD-059 Guard和TRD-049 Live正式命令，不自建交易或限制引擎。
- 原文性质与限制：V1从Live DISABLED和Guard DISARMED开始，个人Arm→查已ARMED→另行个人Enable→查持久ENABLED与ready→观察；Guard失败不启Live，Enable失败可留ARMED/DISABLED供人查明后disarm或按原已批命令重试。过程CREATED/PRE_FLIGHT/ACTIVATING/LIVE_ENABLED/OBSERVING/STABILIZED/COMPLETED及异常态独立于review；步骤保存前后状态／命令／hash／actor，exact plan+expectedRevision幂等、同环境一active execution／一观察窗口。超时查询已提交事实，重启查控制／订单／对账／完整性并重建新鲜证据，不能自动继续enable；异常发现Live已启用先ENTRY_BLOCK+事故+个人复核。launch recovery是执行恢复而非新增global mode。Guard DISARMED与10F BLOCKED的别名、12P必须DISABLED初态与10F可EXIT_ONLY过渡需适配，未覆盖或取消原能力。
- 证据：12P全文已读，10F/14E及现有发布／风险／恢复必要关联已核；14J、15S及既有保护／治理／验收主记录已关联，未决契约见各点。讨论：未讨论。
- 14J界面关联：[14J](../../../V1.0/QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md) §162–178/189–191，L2497–2685、L2802–2823。backend GoLiveCapabilities决定可批准／Arm／Enable与blockers，提交时再核freshness/acceptance/restriction/Guard/risk/account/config；Guard独立步骤、restriction非NONE阻断，解除只能导航安全页。12P明确先Arm再Enable，14J“如果规定”不是可省略Arm；不得合并部署+上线或批准+启用。

- 15S实施对照：[15S](../../../V1.0/QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md) §105–129/282–286，L1919–2264、L4675–4778。15S§111允许初始DISABLED或计划允许的EXIT_ONLY，§117–118支持EXIT_ONLY再个人ENABLED；§282清单仍写DISABLED，12P初态与10F过渡的适用条件须统一。§111要求初始Stage1 cap已active，§284却按preflight PASS后activate cap叙述；计划内cap/Guard变化对已批准context及preflight失效的顺序没有完整契约。正常cap→ARM并回读→再核→Live并回读→观察，超时查询同命令事实、崩溃不自动enable；不得据此补造10F flag/authorization消费映射。

### COM-185 依据稳定观察证据完成上线并保留后续事项

用途：明确何时结束特别观察，同时保留尚未关闭的运行问题。

- V1 来源：[12P](../../../V1.0/QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md) §141–146/191/264–268/295/322–338/346–347/413，L2376–2463、L3142–3154、L4066–4114、L4679–4690、L5069–5257、L5341–5368、L6192–6203。
- 原文归属与关联：LaunchCompletion／GoLiveReport；COM-176观察、COM-084后续事项、COM-175中止。
- 原文性质与限制：V1观察充分且无未解critical异常才STABILIZED后完成，首次建议个人确认；后续可由SYSTEM提出／Human确认依policy。保存不可变final health、异常／非阻断待办、actor与依据，完成不清限制、不提高risk或加品种、不改变策略。Readiness／GoLive报告可导出Markdown/JSON和hash证据包，含批准／preflight／步骤／观察／首单（如有）／abort／完成，不含秘密，权威仍DB，长期RELEASE_CHANGE_AUDIT保留依COM-127而非随意硬删。重启后须重新建立观察证据；后续事项不能藏blocking问题，自由备注不是决策覆盖。
- 证据：12P全文已读，10F/14E及现有发布／风险／恢复必要关联已核；14J、15S及既有保护／治理／验收主记录已关联，未决契约见各点。讨论：未讨论。

- 15S实施对照：[15S](../../../V1.0/QSP-15S-M16-Production-Readiness与Go-Live-Drill-Execution-Spec-v1.0.md) §173–180/293–299，L2872–2973、L4860–5824。完成要求实际生产观察及政策要求的证据；旧M16 implementation-ready可以成立但必须明记actual drill NOT_RUN、INITIAL_PRODUCTION_OPERATIONAL=NO。没发生首单/Fill不能伪造，未实际GoLive不能用测试或文档完整自报投产成功。完成依policy的Human确认，不解除限制或扩风险。

## 网络与安全基线支撑

### COM-186 保护网络入口、管理端点与不可信输入

用途：限制被暴露的管理能力并防止异常请求影响个人操作和交易服务。

- V1 来源：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §136–147/157/169–186/253–277，L1929–2062、L2173–2182、L2300–2521、L3321–3587。
- 原文归属与关联：跨模块HTTP／管理端口与输入保护；COM-053会话、COM-057秘密展示、COM-094资源预算。
- 原文性质与限制：V1生产外部入口TLS，反向代理信任明确，不无条件信任Forwarded；Actuator默认不公开env/configprops/heapdump/logfile/mappings/beans，仅明确health/info/metrics受网络与认证保护，脱敏不等可公开dump。Web按拓扑配置安全headers/CSP/frame/nosniff/referrer与CSRF/CORS；request/上传/JSON深度长度集合、SSE连接／buffer/backlog有界，敏感入口可轻量限流，不要求分布式网关。禁止不可信反序列化／表达式eval、用户拼SQL或任意排序列；未来上传仅预留大小／类型／文件名／受控目录防遍历，不因此新增dataset上传功能。个人本地实际暴露拓扑和具体限额待讨论，不把旧production外网假设照搬为已选方案。
- 证据：12B全文已读，12A/15M及现有交易／AI／配置必要关联已核；14K、12I及工程／验收已有主记录已关联；个人部署拓扑和具体策略未批准。讨论：未讨论。
- 12I接口关联：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §197–214/315–322/337–340，L2997–3175、L4460–4561、L4733–4782。复用12A/B认证、cookie CSRF与CORS，body/JSON深度/数组/文字/SSE连接有限，生产mutation application/json，不把text/plain伪JSON接受；Swagger生产默认禁或受控，Actuator分离。简单HTTP限流可保护登录／人工生产／昂贵研究，但不能影响内部恢复job；429/503需说明命令是否已接纳，不以限流代授权。未来上传专用契约仍非本轮新增导入。

### COM-187 约束外部服务连接目标与凭据传输

用途：确保认证请求只到指定服务，并避免重定向或错误证书暴露凭据。

- V1 来源：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §157–168/187–192/403–407，L2173–2299、L2522–2595、L4459–4517。
- 原文归属与关联：跨模块outbound client／URL policy；COM-045短期秘密、COM-101受控配置、各gateway保留请求语义。
- 原文性质与限制：V1生产Exchange HTTPS/WSS、AI/OIDC HTTPS且证书／hostname核验，开发localhost例外仅显式；自定义CA用truststore，不trust-all或旧TLS。connect/response有限timeout，认证跨host redirect默认禁或严格限，避免Auth转发。个人配置scheme/host allowlist或trusted endpoints，AI不能自选URL，研究artifact链接不自动由后端抓取；重定向到internal/metadata也须重校验。V1无通用fetcher，未来才需单独考虑私网／DNSrebind等完整策略，不据例子引入网络爬取功能。不得把业务UNKNOWN重试规则改变为通用HTTP重试。
- 证据：12B全文已读，12A/15M及现有交易／AI／配置必要关联已核；14K、12I及工程／验收已有主记录已关联；个人部署拓扑和具体策略未批准。讨论：未讨论。

### COM-188 检查并查看当前安全基线结果

用途：在启动或检查时明确危险配置和待修复项，而不暴露敏感值。

- V1 来源：[12B](../../../V1.0/QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md) §239–248/282–289/381–384/410，L3150–3277、L3626–3733、L4280–4303、L4752–4791。
- 原文归属与关联：SecurityHardeningValidator／可选Hardening状态页；COM-186/187/053/045为实际保护，COM-046告警与COM-177就绪证据。
- 原文性质与限制：V1检查auth/security/CSRF/CORS、外部TLS／证书、管理端暴露、secret provider／必需Ref／inline secret、危险wire日志，PASS/FAIL/WARNING分开；关键生产不安全配置建议fail startup，例如关闭security、DEV_STATIC、trust-all、内嵌exchange秘密或敏感管理口匿名暴露。ENV source按policy可允许同时建议改file/external，warning不伪装fail或pass；报错只点属性名不echo值。可选只读页显示各policy/status与危险日志检测，不提供一键关保护。仍属旧production规则待个人部署讨论，不宣称本轮真实环境已通过任何检查。
- 证据：12B全文已读，12A/15M及现有交易／AI／配置必要关联已核；14K、12I及工程／验收已有主记录已关联；个人部署拓扑和具体策略未批准。讨论：未讨论。
- 14K界面关联：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §60–67/152–154/285，L1252–1361、L2395–2441、L4180–4192。安全总览分别呈现认证、TLS、CSP、CORS/CSRF、凭据与provider健康、近期敏感拒绝、发现／事故和供应链链接；不将其折成绿色总分或把健康等于操作授权。AccessReview旧组织项仍排除，发现跟踪见COM-189。

### COM-189 跟踪安全发现、处置依据与有期限的风险接受

用途：让安全问题从发现到复核有可追踪证据，避免恢复后被无条件忽略。

- V1 来源：[14K](../../../V1.0/QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md) §68–74/136–139/249，L1362–1443、L2178–2229、L3679–3693。
- 原文归属与关联：SecurityFindingView／Security Console；COM-188当前基线、COM-069/071事故与关闭、COM-110供应链证据、COM-180就绪例外分别保留主记录。
- 原文性质与限制：V1展示来源／影响／证据／事故与修复关联及OPEN/INVESTIGATING/MITIGATING/RECOVERED/RESOLVED/ACCEPTED_RISK，恢复不等关闭；发现不必成为事故，critical可由后台policy创建。风险接受仅在正式支持时有Human、原因、owner、expiry或review date，无永久Ignore，也不把接受当PASS或豁免生产硬阻断。14K提供视图／验证要求，12B基线并未给完整finding转态／风险接受命令契约；12N供应链专用发现不能补齐这个通用契约，见COM-224/226，不能将界面字段视为已完整后台设计。组织owner分工不自动继承，个人责任记录仍可讨论。
- 证据：14K全文已读并对照12A/B既有提取；12N及工程／验收已有记录已关联，通用安全发现契约仍未补足。讨论：未讨论。
- 14N平台界面补核：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §86–118，L1603–2025。平台的vulnerability/license及SupplyChainWaiver是供应链专用发现与例外，主记录COM-224/226；与SecurityFinding可能关联但不自动合并状态或关闭。14N依赖12N正式后台命令，不能据此补齐14K通用安全风险接受契约。

## 统一时间基础与政策

### COM-190 跨运行模式保持一致的时间语义

用途：让实时、回放、任务与查询对时间的含义一致，避免错日、未来数据或超时失真。

- V1 来源：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §1–43/70–88/107–120/207–211，L35–861、L1193–1473、L1713–1873、L2968–3021。
- 原文归属与关联：跨模块time支撑；COM-058观察健康、COM-044签名、BKT-006回放、STR-016上下文、POR-034日归属和COM-085/088任务仍为各自主记录。
- 原文性质与限制：V1业务事实使用source event time，处理用QspClock UTC Instant，timeout/耗时用封装monotonic，回放用每run独立ReplayClock；四种时间不混同。单调数值不持久化、不跨重启比较；数据库now不替代exchange executedAt，UTC LocalDate只表示日。未来时间policy有warning/reject/incident容差，不改源timestamp；迟到／负lag保留调查证据。时间范围显式包含／排除边界，06A既有inclusive例外不改；precision按source，序列／revision／identity独立于timestamp。Clock接口、方法、DB类型和字段是此支撑契约，不各建用户功能。PTP/GPS/全球排序／自改OS时钟等为原非目标，未作本轮取舍。
- 证据：12M全文已读并对应已读业务／时钟／调度／恢复来源；14N、13B及15D/Q/S已有工程／验收记录已关联，时间权威与适用性差异见COM-058及各使用点。讨论：未讨论。
- 13B正式环境补核：[13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) §135–143/269–284，L2026–2121、L3626–3773。AcceptanceClock FIXED/CONTROLLABLE/SYSTEM_UTC优先可控墙钟，harness推进后须触发due scheduler；QSP/fake exchange/OIDC业务时间显式同步或有意skew，异步处理等待仍用独立monotonic有界计时。ReplayClock独立，生产API不得设置时间；这些是COM-209验收支撑边界，不新增生产时钟调节功能。

### COM-191 调整并追溯时钟健康政策

用途：为允许偏移、样本新鲜度和来源要求设定明确版本与个人确认依据。

- V1 来源：[12M](../../../V1.0/QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md) §59–64/174–178/218–232/292–298，L1064–1144、L2557–2634、L3080–3253、L4289–4381。
- 原文归属与关联：ClockHealthPolicyVersion／ClockSourcePolicy／ClockSafetyCeiling；COM-058消费政策，COM-102配置治理与COM-047审计关联。
- 原文性质与限制：V1建议DRAFT/ACTIVE/RETIRED，ACTIVE不可变，新版本声明阈值、样本年龄／RTT／恢复稳定期、来源requiredForLive及stale/unsafe处理；关键source不安全整体不能靠平均变健康。Exchange在Live必需，DB推荐必需，host可选但jump检测仍需；移除来源要审计。TIGHTENING/LOOSENING/MIXED/SAME有分类，生产管理Human-only，放宽需原因与批准，AI不改阈值或解除事故。12G typed change或政策操作受不可配置安全上界限制，普通config禁用必需监测只能UNKNOWN/fail-closed，不能继续Live。政策激活不解除既有latch；安全上界具体数值及MIXED批准分类契约尚未量化，不把建议值当用户批准。
- 证据：12M全文已读并对应已读业务／时钟／调度／恢复来源；14N、13B及15D/Q/S已有工程／验收记录已关联，时间权威与适用性差异见COM-058及各使用点。讨论：未讨论。
- 14N平台界面补核：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §25–40/164–169，L811–985、L2650–2736。平台页阈值仅展示权威policy，不硬编码500/1000ms或直接修改；正式变更沿12G/12M治理，不因页面无编辑按钮删除政策调整能力。ReplayClock、验收可控钟与生产钟分开，不允许生产时间设置。

## 接口兼容与重复命令恢复

### COM-192 检查客户端与服务端契约兼容并说明变更

用途：避免版本不兼容时继续发出错误操作，也让升级后的接口变化有据可查。

- V1 来源：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §6–23/151–158/173–175/225–236/270–271/284–292/330–336/375–394/410–412，L361–638、L2434–2537、L2728–2759、L3314–3463、L3892–3917、L4093–4195、L4654–4732、L5250–5482、L5720–5754。
- 原文归属与关联：ApiContractCatalog／OpenAPI／error与SSE catalogs；COM-109发布、COM-169验收、COM-002操作、COM-018同步关联。
- 原文性质与限制：V1 /api/v1按major显式版本，endpoint稳定operationId、DTO/错误／分页／auth／幂等／并发／审计契约；兼容可加安全默认request字段和可选response字段，移除/改单位/类型/副作用/幂等/分页等breaking须新major或明确adapter。契约生成与baseline差异分NON_BREAKING/BREAKING/UNKNOWN，breaking阻检查除已批准major变更，不盲更新golden；frontend typed client检验支持major，不支持时阻断兼容页，catalogHash不同不自动判不兼容。弃用有替代与计划major至少一次有文档过渡，无静默移除。SSE payload breaking独立升eventVersion，权限scope变更也敏感。代码生成／库与tests只是支撑，未运行；公众开发者平台、GraphQL等原非目标不自动转成本轮取消决定。
- 证据：12I全文已读并对应已有操作／安全／发布／交易／任务提取；14O/Q、15D及13系验收已有记录已关联，逐端点故障协议和客户端跨刷新恢复仍须具体落实。讨论：未讨论。
- 14Q前端运行补核：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §71–100/199–208/231–234/256–266/339–341，L1237–1610、L2675–2795、L3051–3121、L3366–3489、L4248–4284。frontend currency与API兼容、browser能力、权限、业务资格分别显示原因，不合成opaque boolean。build声明supported major/可选contract range，backend兼容projection，不能semver猜；UNKNOWN/INCOMPATIBLE禁生产critical mutation，可安全stale只读。bootstrap读embedded identity→session/env→API兼容→feature检测，discovery故障仍能显示基础error shell但禁关键写；deploymentGeneration/event变化、tab重开刷新，poll有界visibility-aware。前后端grace矩阵入handoff，COM-245处理旧tab/asset恢复；只是客户端UX防误用，后台独立校验，无POST强制reload所有用户接口。

### COM-193 持久识别重复命令并核对中断后的真实结果

用途：在重复请求或网络中断后找到同一次操作，避免制造第二次副作用。

- V1 来源：[12I](../../../V1.0/QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md) §70–110/237–256/273/280–281/293–308/323–326/343–352/400–401，L1300–1892、L3464–3726、L3930–3946、L4038–4063、L4196–4392、L4562–4621、L4805–4978、L5548–5593。
- 原文归属与关联：API入口的ApiIdempotencyRecord／Reconciler；COM-002用户交互、COM-085 Job及各领域命令／订单／Fill身份独立。
- 原文性质与限制：V1每endpoint声明REQUIRED/OPTIONAL/NOT_SUPPORTED、scope、保留与响应策略；敏感命令需key，按parsed typed canonical request/fingerprint判同语义（Decimal尾零按字段契约），PostgreSQL唯一约束保留单owner，Redis/浏览器非权威。同key同请求返回同logical result或既有resource/ref，异payload409；IN_PROGRESS提供可用查询ref，UNKNOWN不得删记录重做。纯DB命令建议与reserve/result原子或可靠编排，外部网络不包在DB事务，API仅确保同domain command，领域自行维护安全。校验/授权失败在reserve前，业务明确拒绝建议记COMPLETED logical rejection，环境变好也不让旧key突然执行；只有前次明确终态且新个人意图才新key。按policy保留key hash/最小安全结果，过期不故意复用，tombstone窗口可拒过期key。崩溃后从command/resource权威查询恢复stale IN_PROGRESS/UNKNOWN，不能HTTP层直接查交易所或手工force-complete；外部UNKNOWN沿领域恢复。正式来源提出同库原子/编排建议，但所有endpoint的提交前后故障协议仍需落实，不宣称已经端到端验证。
- 证据：12I全文已读并对应已有操作／安全／发布／交易／任务提取；14O/Q、15D及13系验收已有记录已关联，逐端点故障协议和客户端跨刷新恢复仍须具体落实。讨论：未讨论。
- 14O共用交互补核：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §51–93/271–278，L1057–1620、L3732–3826。前端UNKNOWN应查询commandId/domain resource，若只有key则依正式恢复契约，不生成新逻辑请求；刷新可发现服务端workflow，browser pending不是authority。尚未收到command/resource ref时的跨reload key保存/查询协议没有完整给出，尤其storage限制存在；不能用“可恢复”笼统保证所有断点。

- 15D工程基础关联：[15D](../../../V1.0/QSP-15D-M1-Architecture-Persistence与Core-Infrastructure-Execution-Spec-v1.0.md) §165–230/300–311/460–493，L2550–3520、L4315–4478、L6555–6931。M1只完整实施LOCAL_ATOMIC：claim、DB变更与安全结果snapshot同事务，commit后发送响应，丢响应后同key重放；DOMAIN_RECOVERABLE/EXTERNAL_AMBIGUOUS只定义契约，后者stale IN_PROGRESS不能通用takeover，须交领域恢复。不同key独立，同key单owner；snapshot有界且不存secret，重放业务结果不重新计算，新transport仍有新requestId。Fingerprint按typed语义保留missing/null及有意义顺序／scale。原M1推荐operationId+key唯一且尚未接Actor，12I §74–75另有ACTOR_ENDPOINT/ACTOR_OPERATION/GLOBAL_OPERATION/RESOURCE_OPERATION且生产敏感命令推荐Actor scope，不把阶段性匿名技术表当生产安全契约；15D §182/183的FAILED_REPLAYABLE或TERMINAL_RESPONSE选择与12I UNKNOWN/EXPIRED完整状态也须明确映射。此文不补跨reload丢ref时的客户端key发现协议，不声称该缺口已解。

## 系统验收、需求追溯与发布证据

以下先据14M完整界面规格提取，13A–E系统验收、环境、追溯、RC验证及发布准备核心已补核，12K/L/N及15Q/R和后续界面已有证据已关联，不能把界面view当完整后端契约；差异保留在同编号下。与COM-167–185生产验收／投产流程分开，具体保留或简化均未讨论。

### COM-194 追溯正式要求及其验收义务

用途：从一条要求找到出处、风险级别、场景、断言和实际证据。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §3–4/15–24/76–84/149–156/180/237–238，L276–312、L638–775、L1556–1677、L2486–2575、L2860–2879、L3675–3700。
- 原文归属与关联：Derived Requirement Registry／AcceptanceObligation；COM-195场景、COM-199覆盖、COM-200变更影响。
- 原文性质与限制：V1正式Markdown是上游权威，registry派生、版本/hash与source section可追，要求stable ID与ACTIVE/SUPERSEDED/RETIRED/INVALID_SOURCE，风险Q0–Q3。义务区分系统／契约／架构／确定性／安全／性能／恢复／人工复核，需要相应场景、断言和证据。UI只读原义，不随意编辑要求或mark covered；需要时从正式源发registry regeneration request再做影响分析，双向导航不是单纯链接数当覆盖。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13C正式追溯补核：[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) §6–30/155–161/179–184/193–200/270–275/306–320，L327–701、L2311–2383、L2589–2662、L2778–2899、L3822–3880、L4391–4572。正式registry为人工／code-reviewed metadata派生物，逐requirement稳定ID/version、source章节/hash、Q0–Q3风险与义务，发布版本immutable；ACTIVE/DEPRECATED/RETIRED/SUPERSEDED保留替代及历史。义务按UNIT/INTEGRATION/SYSTEM/FAILURE/UI/DRILL/MANUAL_GOVERNANCE等声明，不把每句普通文字都建要求；Q0至少系统验收、适用故障恢复，Human判断可manual但非Human拒绝仍需机器证据。source hash变更必须review，registry与formal Markdown冲突则registry无效，不静默反改spec。完整性由RequirementRegistryReview含included/excluded specs和reviewer判COMPLETE_FOR_Q0或INCOMPLETE，正式发布须前者；AI仅候选提取不能批准registry完整。当前功能树整理不是执行V1 registry发布或生产release验收。旧Q0/Q1→Q2实施分期不延期本轮完整功能考虑；治理主要code/docs+DB版本snapshot，无runtime可执行场景热编辑。
- 12K质量核心补核：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §1–26/314–318/374–386，L36–701、L4679–4737、L5408–5589。正式要求按Q0–Q3风险分层，Q0/Q1 invariant必须trace到具体test/gate/evidence，缺Q0 trace阻发布；不逐文本行造要求。unit/property/architecture/module/repository/contract/system/E2E/fault/performance/recovery/DR是证明层次，不各自增用户功能，不能用coverage百分比替代正确性。金融exact/明示rounding、状态机正反向、独立幂等层、真实DB并发、外部歧义、恢复和生产权限均须对应断言；只assertNotNull/抛异常不足。不继承已排除的多角色岗位矩阵，个人来源/自动能力拒绝仍保留。

### COM-195 查看验收场景实际验证的行为与前置条件

用途：确认某次通过证明了哪些行为，哪些只是测试前准备好的状态。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §25–39/177/239–241，L776–1021、L2820–2836、L3701–3747。
- 原文归属与关联：AcceptanceScenario／ScenarioBoundary／Assertion；COM-194义务、COM-196运行、COM-206环境。
- 原文性质与限制：V1场景由code/repository治理、UI只读，语义改变新version/hash，绑定要求、fixture版本、环境、断言和证据契约。BEHAVIOR_UNDER_TEST、FIXTURE_PRECONDITION、OUT_OF_SCOPE、FORBIDDEN_BYPASS明确区分；SELL场景可预置完整OPEN仓位前提，BUY场景不能预造Fill/Position来声称买入链已测。Q0断言要DB/domain API/audit/fake等权威状态，截图不能单独证明关键正确性。场景分组与assertion字段是本能力支撑，不逐项拆新功能。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §23–29/36–51/52–109/139–150/227–228/325–329/334–337，L634–746、L823–1030、L1031–2077、L2452–2593、L3549–3572、L4831–4877、L4910–4982。code-defined versioned catalog、不可变fixture/seed与typed前置／step／assertion／fault/restart，实际业务走正式use case，不任意shell或直接写结果。独立有界场景替代一个EVERYTHING测试；stateful GoLive/DR/Incident只在一个明确场景内多阶段，完整隔离才可并行。13A类目与GROUP-A–G覆盖交易闭环、恢复、研究／晋升／AI边界、治理、部署上线、DR与UI，对应各业务主编号见INVENTORY，不生成第二套功能。风险级Q0_CRITICAL/Q1_HIGH/Q2_STANDARD与14M Q0–Q3显示需适配；13A RETIRED与14M场景状态列表也需映射。旧首阶段／扩展顺序仅实施建议，不按DIR-001据此延期功能。
- 13B正式环境补核：[13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) §53–93/176–183/223–250/326–338，L1044–1527、L2484–2576、L3031–3406、L4221–4370。场景目录只引用COM-208版本化fixture及COM-209模拟／注入能力；前置事实、真实scenario生成事实、recovered/imported事实必须分清。SELL fixture需完整entry Strategy/Order/Fill/fee/Portfolio/risk lineage，UNKNOWN须intent/risk admission/request/reservation及fake外部真实状态；不能用一行Position或少一侧authority掩盖缺陷。测试Config/Risk activation/Promotion/GoLive/Scheduler时必须走对应正式流，仅当明确out-of-scope才seed已批准状态；无新业务能力或测试即通过的含义。
- 13C正式追溯补核：[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) §31–54/108–141/177–180/187/209–222/244–253，L702–1041、L1772–2158、L2559–2624、L2692–2708、L3006–3243、L3519–3636。正式scenario ACTIVE/EXPERIMENTAL/DEPRECATED/RETIRED，仅ACTIVE满足required；明确requirement版本兼容范围和断言ID，禁止通配宣称覆盖；具体behavior/前置/out-of-scope/forbiddenBypass和covered/not-covered维度必填。Q0须直接主场景，supporting可冗余不能替代。review触发requirements/fixture/fake/refactor/incident/flaky，结果UNCHANGED_VALID/UPDATE_REQUIRED/RETIRE/SPLIT/MERGE保留replacement历史，ownerArea仅维护归属非权限。ScenarioReliabilityRecord分执行次数、产品/infra失败及flake嫌疑；禁止反复重跑直到绿，flaky Q0仍不豁免且须修harness。blocking断言须具体、machine-verifiable及authority-backed，金融遵域内精度，negative有观察窗口，NO_SIDE_EFFECT有前后及外部authority证据；关键UI同时需后端断言。13C四档风险/RETIRED补足14M展示，但与13A三档scenario风险仍需显式兼容，不静默改来源enum。GROUP-A–G沿13A业务映射，不另建测试同名功能。
- 13E发布准备补核：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §229–235，L3700–3787。13E建议RC-EXIT-HANDOFF、RC-EXIT-STALE、RC-ROLLBACK-HANDOFF系统场景，覆盖exact hashes/no secret/no deploy/no Live、new critical issue失效与rollback兼容；13C registry/coverage须包含新增Q0/Q1。沿COM-214–221及114/117/110映射，组织多角色签字部分按DIR-001不继承，测试目录不自动批准这套多层流程。

### COM-196 执行指定候选的系统验收并查看历次结果

用途：在确切版本和隔离环境下运行场景，并保留每次通过或失败的依据。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §40–50/57–59/172–173/178–179/194–199/206–208/244–245，L1022–1174、L1252–1296、L2752–2782、L2837–2859、L3092–3182、L3264–3299、L3777–3803。
- 原文归属与关联：AcceptanceRun；COM-195场景、COM-197失效、COM-198证据、COM-206环境。
- 原文性质与限制：V1绑定exact candidate/artifact、scenarioVersion、environment fingerprint、fixtureCatalog与运行前核实initialStateHash；不以branch/tag代版本。运行QUEUED/RUNNING/COMPLETED/FAILED_TO_EXECUTE/CANCELLED/INDETERMINATE与PASS/FAIL/INDETERMINATE结果分开，COMPLETED+FAIL有效。可发start/cancel/rerun请求依后台capability；重跑新attempt，历史FAIL/invalidated不可覆盖或藏掉。当前由后台选latest applicable valid attempt，较新有效FAIL不能挑旧PASS替代。取消与正式run枚举见下列13A，14M单场景view仍需显式适配，不能从UI列举推定完整状态转移。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §30–31/110–125/197–208/214–216/277–280/292–301/312–320，L747–779、L2078–2288、L3172–3316、L3367–3398、L4312–4350、L4487–4595、L4702–4796。13A AcceptanceRun是exact catalog的一次完整执行，含scenarioResults，正式status CREATED/PREPARING/RUNNING/PASS/FAIL/INDETERMINATE/CANCELLED；scenario结果另有PASS/FAIL/INDETERMINATE/SKIPPED，与14M单scenario+attempt的同名view必须区分适配，不能直接覆盖enum。runner按机器前置→typed steps／有界条件等待→权威断言→收集证据／cleanup，不bare sleep；identity mismatch、生产endpoint、schema迁移失败fast-fail，独立场景可继续收集失败但gate不洗绿，依赖与停止策略显式。运行中未预期config/schema变化INDETERMINATE，专门测试该变化场景例外。结果生成immutable JSON/Markdown系统报告，含scenario failures/indeterminate/waiver/gate/hash，原始大文件存artifact、DB只refs/hash，不整库复制。13A主要CI/scripts执行、生产UI建议只读，14M有run/cancel等请求；需要明确console与预批准隔离runner之间的控制边界。原正式发布只认approved CI/staging、local仅开发预查，和DIR-001个人本地产品适用方案待讨论，不能将本地实际使用降为dev或擅改来源。
- 13B正式环境补核：[13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) §20–28/200–222/318–325/367–371，L576–698、L2775–3030、L4135–4220、L4718–4776。13B仅LOCAL_SYSTEM可local build且不作正式发布证据，CI build一次exact image，STAGING按immutable digest拉取；DIR-001本地正式使用的环境政策仍未讨论。正式独立run不复用脏状态，同一环境默认不并行scenario，只多隔离环境并行，CPU/memory/DB连接/worker限额入fingerprint。bootstrap失败清partial资源，keep-on-failure限TTL/test secrets且不当正式CI证据。环境API在harness侧，浏览器不能直达内部acceptance control；13D验证API已补，但14M单场景运行请求如何代理隔离runner仍未完整给出，非开放底层控制。

### COM-197 凭依据请求验收运行或阶段证据失效

用途：在测试环境或证据本身无效时说明原因，同时保留真实产品失败。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §51–56/115–116/173–175/209–210/246–247/294，L1175–1251、L2080–2099、L2769–2808、L3300–3332、L3804–3823、L4402–4416。
- 原文归属与关联：Run/Stage Invalidation；COM-196/202历次运行，COM-198证据。
- 原文性质与限制：V1仅harness/environment/fixture/fake/evidence/clock control/wrong candidate或policy等执行有效性问题；请求需scope、reason、evidence、actor/time与后果，Human governed审查，VALID/INVALIDATION_REQUESTED/INVALIDATED可见。产品缺陷不可用invalidation抹掉，需要修复产物新digest／新candidate再验证；历史仍保留，不能手工调数据后洗成绿。具体批准与生效缺口见下列13A/D/E及15R，不将发请求视作批准完成。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §133–138/253/273–275，L2387–2451、L3866–3881、L4272–4301。正式区分PRODUCT_DEFECT/TEST_HARNESS_DEFECT/ENVIRONMENT_FAILURE/EXTERNAL_DEPENDENCY_FAILURE/DATA_FIXTURE_FAILURE/INDETERMINATE；harness修正新run不改旧，环境可重建，非法fixture INDETERMINATE并改fixtureVersion。外部故障分类仅可选testnet等，不让fake核心因此跳过。13A没有完整14M INVALIDATION_REQUESTED批准转态模型，后续13D/E及15R的补充与剩余缺口见下文。
- 13D正式验证补核：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §49–66/141–145/239–248/301，L985–1233、L2230–2285、L3460–3582、L4165–4182。13D正式validity VALID/INVALIDATED/SUPERSEDED独立于run原结果；只有有证据的harness/environment invalid run，经reason、Human/release治理或typed SYSTEM规则与审计才能从selection排除，不能把product failure冒充harness。旧FAIL和invalidation仍可见，AI只建议分类。14M请求态INVALIDATION_REQUESTED不是13D正式validity；完整请求批准链、typed SYSTEM规则范围仍未给定，不能凭字段视为已完成。
- 13E发布准备补核：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §19–42/98–114，L612–950、L1692–1933。13E的ExitDecision、风险接受和handoff acceptance均独立发布准备对象，未补14M验收run INVALIDATION_REQUESTED审核链；13A–E核心已读后仍明确该契约不足，13D已有reason+证据+Human或typed SYSTEM原则继续有效，不借发布批准代替失效审查。

- 15R实施对照：[15R](../../../V1.0/QSP-15R-M15-System-Acceptance与Release-Evidence-Execution-Spec-v1.0.md) §78–81/242–244/265/271–273，L1526–1572、L3759–3798、L4094–4103、L4150–4200。15R已给attempt invalidation请求API及Human/reason/evidence、专门permission，产品缺陷须新artifact/candidate，不能Ignore Failure；不是13A–E完全无入口。仍未给14M INVALIDATION_REQUESTED完整请求→审查→生效转态／拒绝／并发契约，13D typed SYSTEM失效范围与此Human治理要求需映射，保留该限定缺口。

### COM-198 核对验收证据的对象、适用性和有效期

用途：判断一份结果是否能证明当前候选，而不是只看它新不新或是否通过。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §60–69/75/169–171/200/248–251，L1297–1471、L1537–1555、L2726–2751、L3183–3200、L3824–3864。
- 原文归属与关联：EvidenceRecord；COM-203复用、COM-199门槛、COM-204/205证据包。
- 原文性质与限制：V1 immutable记录绑定candidate/artifact/environment/scenario/stage/tool/policy/hash及安全artifact，不能改结果或绑定。先兼容／适用，再freshness、integrity与sufficiency；APPLICABLE/NOT_APPLICABLE/PARTIALLY_APPLICABLE/UNKNOWN独立FRESH/STALE/NON_EXPIRING/UNKNOWN及VERIFIED/FAILED/NOT_VERIFIED/INDETERMINATE。静态digest/SBOM/provenance仅对exact artifact可不时限，动态结果按policy validUntil，浏览器本地时间不作有效性权威。同commit不同digest不自动适用，各种evidenceType不各自建产品功能。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §49–51/121–125/179–190/204–208/230–231/274–289/297，L1001–1030、L2205–2288、L2947–3094、L3257–3316、L3589–3614、L4284–4460、L4543–4555。CrossModuleTrace串Kline→Decision/Intent/Order/Fill/Position与audit/events但不替业务ID；证据从受控只读domain/DB/API/audit/metric/alert/UI采集，真实UI不等金融权威，测试DB直读不放宽生产模块边界。正式大文件ref/hash与最小快照，安全sentinel不进报告；关键失败长期RELEASE_CHANGE_AUDIT，raw video/log可较短按12F，保存runner/tool/workflow来源。13A系统验收通常artifact-bound、不按小时自动过期，外部testnet可有freshness；14M动态证据可validUntil须按具体类型policy，不一律时限。相同commit重build改digest旧验收不适用，新active required场景需新验收；生产config改变仍要12P当前证据，不能只凭旧artifact验收。
- 13B正式环境补核：[13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) §29/172–180/200–203/247–250/285–294/309–311/326–332/372–374，L699–724、L2438–2543、L2775–2828、L3363–3406、L3774–3876、L4051–4077、L4221–4299、L4777–4806。environment/fixture/effective compose/runtime/self-check manifests各SHA-256进入13A子包，含infra/fake版本、资源限额、配置refs、声明的seed bypass与materialization initial hash；大fixture artifact immutable/hash，受控调试dump先防泄。详尽fixture状态只在harness/CI artifact，不灌生产DB或为了provenance改业务schema；正式元数据只引用manifest/fixture hash。
- 13C正式追溯补核：[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) §48–76/134–146/201–208/226–230/244–253/270–275/298，L934–1293、L2054–2212、L2900–3005、L3292–3366、L3519–3636、L3822–3880、L4279–4289。Requirement↔Scenario→Assertion→Evidence→Run→Gate双向精确trace，DIRECT/INDIRECT_SUPPORTING/NEGATIVE/RECOVERY/OPERATOR_UI/DRILL不混，fixture bypass不可计实测。每blocking assertion至少一个证据ref，无证据即INDETERMINATE即便runner认为true，hash改动INDETERMINATE/FAIL依policy。金融需DB/domain/trace，安全需backend DENY/no-side-effect，UI截图不能替代；DR真实隔离restore，时间受控证据，供应链runtime digest。release report JSON/Markdown同语义hash、registry/catalog/双gate绑定，历史RELEASE_CHANGE_AUDIT不可被新catalog覆盖；当前重新评价归COM-210。
- 13D正式验证补核：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §67–97/126–137/150–155/175–178/199–203/214–226/239–259/261–272，L1234–1677、L2046–2187、L2322–2382、L2660–2699、L2955–3028、L3135–3298、L3460–3681、L3695–3832。正式ValidationEvidence按producerStage、subject/tool/policy/environment/content hash绑定；先APPLICABLE/INCOMPATIBLE/STALE/SUPERSEDED/UNKNOWN，再STATIC/FRESH/STALE/NOT_APPLICABLE，UNKNOWN required不PASS。unit/provenance/SBOM为exact artifact静态证据不按小时过期，vulnerability/testnet/DR依freshness窗口；scanner与规则/漏洞DB版本、性能profile/配置/环境必须显式。每executor先执行后typed extractor校验报告，unknown output不假PASS。大文件artifact store，DB metadata/hash/ref；selected/historical/supporting分类且JSON/MD报告不替pack。治理timestamp UTC，耗时monotonic；安全归COM-057，已有source-bound例外范围见COM-203。

### COM-199 分别核对系统验收成功与要求覆盖门槛

用途：发现已运行场景全部通过但关键要求仍缺证明的情况。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §12–14/76–91/149–152/252–255/289，L578–637、L1556–1773、L2486–2534、L3865–3910、L4345–4355。
- 原文归属与关联：SystemAcceptanceGate／ReleaseCoverageGate；COM-194–198提供来源，COM-202消费。
- 原文性质与限制：V1系统门槛回答所需场景是否执行成功，覆盖门槛回答正式要求是否由有效边界／断言／适用且新鲜证据证明，两者都要按policy满足。覆盖COVERED/PARTIAL/MISSING/STALE/INDETERMINATE分开，门槛PASS/FAIL/INDETERMINATE/BLOCKED的界面示例按下列13A/C适配。Q0缺失／陈旧／无效边界或证据阻断，数量或百分比不能平均掉；Q1/Q2只在正式policy允许时typed exception记录个人责任、scope/reason/expiry/剩余风险及批准，显示EXCEPTION ACCEPTED而不是PASS。13C例外及子gate组合缺口见下文，不预设可以豁免未核义务。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §126–132/142–144/217–221/281–285/321–324，L2289–2386、L2478–2511、L3399–3472、L4351–4418、L4797–4830。13A正式SystemAcceptanceGate只PASS/FAIL/INDETERMINATE，14M BLOCKED为view需映射；required全PASS+环境兼容+必需证据齐才PASS，required FAIL则FAIL，missing/不可判/SKIPPED不能PASS，Q0重复经济效果／UNKNOWN／资金PnL／幂等／风险／Kill／无自动ReArm／AI生产拒绝／digest／秘密／DR禁Live不可豁免。部分Q1例外引用12K QualityGateWaiver，不另造无限豁免；例外与全required PASS规则的组合在下列12K/13C/D仍存在表达差异。13A缺Q0 trace已阻SystemAcceptanceGate，14M另立ReleaseCoverageGate不会取消此要求，13C同时要求两个gate PASS，见下文。optional testnet不可用按policy判是否阻断，不跳fake核心。Quality/SupplyChain/Performance/SystemAcceptance各自门槛，不平均分，不自动发布。
- 13C正式追溯补核：[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) §59–87/147–161/162–167/184–190/225–230/251–259/288–289/297–299，L1102–1446、L2213–2383、L2384–2447、L2648–2752、L3282–3366、L3603–3709、L4150–4173、L4263–4304。13C明确正式RC须SystemAcceptanceGate PASS与ReleaseCoverageGate PASS同时成立；前者执行、后者义务完整，不能用一方取代13A的Q0 trace要求。coverage正式NOT_REQUIRED/COVERED/PARTIALLY_COVERED/MISSING/STALE/INDETERMINATE，COVERED需ACTIVE兼容场景+所需断言+适用run有效证据；14M PARTIAL等view需映射。Gate仅PASS/FAIL/INDETERMINATE，Q0任一缺口不可PASS且不能豁免；Q1默认阻断，policy且Human有效CoverageException才可治理，Q2有限debt可见。例外绑定gap/reason/compensatingEvidence/expiry/批准hash，不改变原coverage/evidence、不是mark-covered API。13C补coverage侧Q1规则，但13A required scenarios全PASS与12K waiver的组合差异见下列12K/13D，13C本身不提供将FAIL改PASS的授权。
- 13D正式验证补核：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §101–111/209–213/299，L1724–1869、L3089–3134、L4135–4149。13D聚合允许“可豁免stage原FAIL保留、aggregate policy PASS附exception”，且Q0系统验收失败／coverage gap不可豁免；沿COM-212记录例外，不改13A/C原gate。它说明聚合层可能的例外，不自动解决13A所有required PASS与Q1 waiver的子gate组合，12K仍保留raw FAIL、仅允许WAIVED_FOR_RELEASE，见下文；各gate为何被接受必须逐层解释。
- 12K质量核心补核：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §149–155/447–453，L2490–2582、L6479–6611。12K明确quality原FAIL/INDETERMINATE保留，允许时治理显示WAIVED_FOR_RELEASE；没有把子gate改PASS的权限。non-waivable Q0自动阻10F acceptance。由此13A required全PASS、13C两个gate都PASS与13D aggregate允许exception仍须明确“raw结果／release eligibility”的字段和合成；12K给原结果保真但没补13A/C接口的全部表达，保留原文差异，不替用户放宽。

### COM-200 分析变更对验收与证据复用的影响

用途：说明修改后哪些要求或场景需要重验，哪些证据仍可能适用。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §92–97/213–214/256–257，L1774–1850、L3352–3375、L3911–3938。
- 原文归属与关联：ChangeImpactAnalysis；COM-194要求、COM-203复用、COM-202候选验证。
- 原文性质与限制：V1针对spec/code/schema/API/config/scenario/fixture/fake/policy/toolchain变化，保留受影响requirement/scenario/evidence、rerun requirements、reuse候选及风险/hash。要求或场景新版本不自动继承旧结果，FakeExchange变化须复查恢复场景；hotfix也需影响分析、必须重验的Q0/Q1、新gate和新pack，不能改旧包。UI展示不替后台自动裁决或新增任意代码分析工具。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13B正式环境补核：[13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) §333–338，L4300–4370。fixture新版本重跑所有依赖scenario；fake contract变化重跑全部相关交易所场景，environment definition变化重跑受影响目录，使用fixture→scenario依赖图；缓存只加速准备，不能代替适用性和验收证据。
- 13C正式追溯补核：[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) §88–101/125–126/223/235–240/260–275，L1447–1633、L1958–1984、L3244–3262、L3412–3482、L3710–3880。typed changed refs经metadata graph计算impacted requirements/scenarios/fixtures/assertions、required reruns/review，仍需Human语义审查；可选module/domain/API/event映射，不硬绑易变源码行。要求版本变更使对应断言STALE直到review，fixture/fake/schema/API变更按依赖重验；spec-only正式行为变更也需追溯核验，PR/main/RC层级成本策略属旧工程安排，RC full required catalog。此处formal spec change不是当前只读原文功能树整理，不触发执行旧CI任务。

### COM-201 把缺陷和事故暴露的质量／验收缺口关联到回归工作

用途：防止已发现的问题在后续版本中失去对应验证。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §98–103/258/297，L1851–1932、L3939–3950、L4441–4452。
- 原文归属与关联：Defect/Incident Regression Trace与AcceptanceDebt；COM-084事故后续事项、COM-194/199需求覆盖。
- 原文性质与限制：V1缺陷关联root要求／回归场景／修复release／验证证据，事故暴露gap形成CoverageGap/AcceptanceDebt。记录source、要求、缺场景说明、风险、责任和可选due；OPEN/PLANNED/IN_PROGRESS/RESOLVED/ACCEPTED_TEMPORARILY可见，Q0 debt默认阻发布，不隐形backlog或当已测。这是验收关联而非另造通用bug tracker，组织分工不自动继承；debt转态/暂接受前提未由13C/E及15R完整定义，见下文。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §244–250/290–291/330–333，L3756–3833、L4461–4486、L4878–4909。跨模块defect修复后须新增／加强scenario或assertion并取得证据；纯module-local问题由12K unit/integration回归即可，避免每个缺陷都复制系统场景。Q0缺场景默认阻发布且不永久manual-only，Q1/Q2 open debt在release review可见。13A确认缺口语义但未补14M debt完整转态/暂接受契约，下列13C/E及15R仍保留该限定缺口。
- 13C正式追溯补核：[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) §81–87/125–133/162–178/193–204/224–225/233–234/255–259/290–297，L1345–1446、L1958–2053、L2384–2588、L2778–2945、L3263–3291、L3390–3411、L3659–3709、L4174–4278。CoverageGap正式OPEN/ACKNOWLEDGED/PLANNED/RESOLVED/WAIVED，含缺scenario/failure/negative/UI/drill/assertion/evidence、STALE、FIXTURE_BYPASS、环境不足；与14M AcceptanceDebt view状态是不同对象，不混enum。AcceptanceDebt保存type/risk/reason/planned scenario/due/status但13C仍未给完整转态契约，14M暂接受契约未由下列13E补全。Q0 debt无V1 emergency放行政策，Q1默认阻断仅有Human例外，Q2可见。跨模块/生产安全/DR/治理defect或incident必须复查真实测试语义、更新scenario/assertion/fault/fixture和新run，局部unit问题不强迫系统场景；已有测试却漏检须查不真实fixture/弱assertion/env/config差异，postmortem引用永久trace。ResolveAcceptanceDebt仅建议治理API，不等无证据人工关闭。
- 13E发布准备补核：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §27–42/110–114/229–235，L740–950、L1863–1933、L3700–3787。13E给KnownIssue/ResidualRisk/ExitBlocker及新的handoff场景，未给AcceptanceDebt的完整转态或14M ACCEPTED_TEMPORARILY契约，13A–E读完后此项仍原文契约缺口。不能用KnownIssue ACCEPTED_FOR_RELEASE、Risk ACCEPTED或ExitBlocker WAIVED代替debt状态／CoverageException；主记录分别COM-216/217/215，具体gate仍COM-199。
- 12K质量核心补核：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §387–411/343–354，L5590–5888、L5032–5193。扩展同一回归缺口主点：QualityDebtItem用于missing/quarantined/manual-only test，OPEN/PLANNED/RESOLVED/ACCEPTED_TEMPORARILY，暂接受须expiry+waiver，Q0/Q1不永久won’t-test。它与14M AcceptanceDebt及13C CoverageGap分属对象，未提供AcceptanceDebt状态映射或完整转态，不能认为12K已经补齐。Q0/Q1逃逸缺陷原则需回归证据，技术可行时先证明old fails再fix passes；postmortem可关联新test/fault/gate，局部问题不强加系统场景。manual drill/external证据可结构化保actor/time/exact artifact/步骤/result/hash，但Q0 correctness不能仅靠manual。

- 15R实施对照：[15R](../../../V1.0/QSP-15R-M15-System-Acceptance与Release-Evidence-Execution-Spec-v1.0.md) §128–142，L2259–2476。AcceptanceDebt明确OPEN/PLANNED/IN_PROGRESS/RESOLVED/ACCEPTED_TEMPORARILY，与14M展示枚举相合；Q0默认阻发布，defect/incident对应要求→回归场景→新candidate证据。它补状态目录，仍未给每条转态及暂接受的资格／批准／到期契约，不借12K QualityDebt或KnownIssue代替。

### COM-202 运行确切发布候选的分阶段验证

用途：将质量、兼容性和系统验收证据按正式门槛汇总到同一个候选。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §104–132/172/181/201/213–214/259–263，L1933–2276、L2752–2768、L2880–2892、L3201–3218、L3352–3375、L3951–4007。
- 原文归属与关联：ReleaseValidation／ValidationStageRun；COM-109产物、COM-192接口、COM-199双gate、COM-204包。
- 原文性质与限制：V1冻结source/artifact/image/build/migration/schema/API/requirements/scenario/fixture/policy身份，阶段覆盖identity/provenance/backend/frontend/architecture/API/migration/secret/supplychain/performance/system/traceability/compatibility/pack，不逐阶段另建用户功能。全部必需阶段依policy满足才PASS，运行态与result分开；start／stage rerun经正式命令，重跑新attempt，当前选latest applicable valid，不能旧PASS压新FAIL。invalidation沿COM-197，产品修复须新candidate；validation PASS不等发布批准或生产上线。阶段依赖、恢复及正式状态见下列13D与15R。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13D正式验证补核：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §6–11/22–66/98–106/138–155/179–198/209–213/227–230/235–272/274–283/311–318/332–335，L380–488、L613–1233、L1678–1798、L2188–2382、L2700–2954、L3089–3134、L3299–3345、L3413–3832、L3843–3937、L4287–4384、L4692–4749。开始固定context，artifact/config schema/migration变化新candidate/context；code-defined stage DAG分REQUIRES_PASS/REQUIRES_COMPLETE/EVIDENCE_ONLY，身份/provenance错fail-fast，允许独立阶段并行，CI调度不替gate判断。StageRun正式CREATED/QUEUED/RUNNING/PASS/FAIL/INDETERMINATE/SKIPPED/CANCELLED/TIMED_OUT，ValidationRun CREATED/RUNNING/PASS/FAIL/INDETERMINATE/CANCELLED，与14M独立status/result视图需适配；TIMED_OUT依stage policy不一概产品FAIL，scanner timeout/runner crash/required report缺失即INDETERMINATE，JUnit真实失败FAIL，exit0不够。不可变attempt，same context且harness/env修复可新attempt，product代码修复需新artifact，复现可重跑但禁止rerun-until-green。latest completed applicable valid决定当前结果，不旧PASS压新FAIL；正式invalidation归COM-197。取消阻后续queued、running安全协作取消，保留完成证据、不得产PASS；candidate revoke阻新执行并保留旧历史。API可create/rerun/cancel/evaluate，12I key+expectedRevision/contextHash，长任务202；可policy限制每candidate/pipeline一个active formal run、重复返已有或冲突，具体并发原子协议未给定。ValidationGate按Quality/SupplyChain/requiredPerformance/SystemAcceptance/Coverage/Migration/Compatibility逐项policy组合，不平均；PASS须gate PASS且pack finalized。13D正式API支持14M验证请求，但CI优先编排、QSP存/评metadata，不新建通用CI平台；13A单scenario入口到13B控制面的具体桥接仍未给定。§38 frontend quality列build而核心禁止validation重build candidate，验证副产物与正式bundle的接线缺口见下列12N/15R。
- 12K质量核心补核：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §166–202/255–259/331–347/369–386，L2713–3230、L3900–3950、L4883–5096、L5343–5589。12K分COMMIT/PR/MAIN/RC/PRODUCTION_ACCEPTANCE质量stage，流水线可合并job但证据分辨；早失败与RC独立suite完整收集依policy，只有INFRA/EXTERNAL_FAILURE可自动rerun，PRODUCT/TEST_DEFECT修复后新证据不改旧失败。品质门槛归COM-228，生产UI不Run Tests On Production，CI可发布RC产物但不自动部署/Live/Promotion/Risk。12K构建命令是旧实施要求，13D exact candidate验证不得以另一次build替被测产物，12N与15R坚持exact bytes，但具体构建／候选冻结接线仍未补全，见下文。
- 12N供应链核心补核：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §53–73/121–130/166–187/280–282/285，L987–1244、L1836–1981、L2446–2734、L4091–4152、L4558–4764。12N明确Build→Test→promote same artifact，重build新identity；12K frontend build/13D验证stage不能拿新输出替被测candidate。12N仍未逐命令解释13D验证阶段哪些build是验证副产物，须实施时保持exact bytes；13B“production artifact不含failpoint classes且验收exact artifact”形式问题也未给解。§282/285概览将ProductionAcceptance写在deployment前，而10F/12P要求actual deployed identity证据，顺序图简写与正式阶段关系留明，不据图提前签actual证据。
- 15A旧实施对照：[15A](../../../V1.0/QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md) §21–23/81，L1720–1943、L3197–3264。M15再次要求exact candidate、历史FAIL/invalidated保留，RC顺序仍含RC-EVIDENCE-PACK，未解释13D自包含stage/hash细节。M16及§81明确使用exact validated bytes、回退用retained artifacts、不rebuild；部署→ProductionAcceptance→Readiness→HumanGoLive→fresh preflight/Arm/Verify/Enable/观察，支持10F/12P分层，未因此重写12N简图。M0–M16是旧实施依赖及出口投影，非本轮任务/完成状态或产品延期授权，M12 AI不在确定交易硬路径不等删AI研究。

- 15R实施对照：[15R](../../../V1.0/QSP-15R-M15-System-Acceptance与Release-Evidence-Execution-Spec-v1.0.md) §39–40/145–173/245–258/293/314–318，L974–1004、L2503–2852、L3799–3956、L4557–4568、L5033–5138。冻结RC后的formal acceptance与CI明确不得mvn package/npm build重新生成candidate；Playwright运行exact frontend，产品fix新artifact/newRC。13D/15R质量阶段列build/verify是验证输入／旧工程命令，不能替换已冻结字节；构建与候选冻结实现接线仍需明确。stage重跑保留所有attempt并取latest applicable valid，不能选旧PASS盖新FAIL。15R所有required stage PASS措辞与13D部分非关键例外组合仍需政策映射，不以新措辞擅自取消例外。

### COM-203 在兼容性核实后复用验收证据

用途：减少不必要重验，同时明确复用范围及必须重新验证的部分。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §70–75/174–175/211–214/250–251/262–263/291，L1472–1555、L2783–2808、L3333–3375、L3855–3864、L3990–4007、L4367–4378。
- 原文归属与关联：EvidenceReuseDecision；COM-198证据、COM-200影响分析、COM-202pipeline。
- 原文性质与限制：V1逐来源evidence与目标candidate评估artifact/schema/config/runtime/environment/policy/tool/fixture/scenario、适用性／新鲜度及impact，得REUSE_ALLOWED/REUSE_DENIED/RERUN_REQUIRED/INDETERMINATE和reason/hash。允许时才正式接受复用，仍可请求强制重跑；不可Reuse All，CI cache或同commit不是复用批准。静态证据也须绑定兼容artifact，hotfix的非可复用必需Q0/Q1仍重跑。capability不等授权已生效，自动与Human处理必须依13D typed policy，不从页面capability猜批准，见下文。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13C正式追溯补核：[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) §142–146/203–208，L2159–2212、L2930–3005。13C系统验收evidence仅same exact artifact+compatible scenario/catalog可复用；digest变化旧证据不适用，requirement新版本先STALE直到兼容review，scenario新版本不能自动迁移旧证据。14M广义reuse view与13D其他类型静态证据需逐类区分，不能将旧系统验收挪到新artifact。旧release对新registry复核独立COM-210，不重写原验收。
- 13D正式验证补核：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §3/112–140/203/229–248，L193–315、L1870–2229、L3017–3028、L3330–3582。正式reuse classes NEVER/EXACT_CANDIDATE/EXACT_ARTIFACT/EXACT_ARTIFACT_AND_POLICY/EXACT_ARTIFACT_AND_ENVIRONMENT_CLASS/FRESHNESS_BOUND，逐stage context comparator输出IDENTICAL/COMPATIBLE_FOR_STAGE/INCOMPATIBLE/INDETERMINATE；记录EvidenceReuseDecision REUSABLE/NOT_REUSABLE/INDETERMINATE、检查与hash，不等14Mview枚举。identity/compatibility/final pack每run重算，static证据仅相同相关artifact按policy可复用，系统验收还需compatible环境定义与catalog，catalog新必需场景需新证据。frontend-only可保留未变backend静态，frontend/API/联合验收重跑；backend变同理不能跳联合场景。tool/漏洞库/policy/benchmark版本、schema/API及依赖证据hash改变需按stage重验，cache命中仍验证hash。hotfix仍重验identity/provenance/secret/supply integrity/impacted Q0Q1/system/traceability/compatibility及新pack，不移除不可复用Q0。§3禁止跨artifact digest复用，§232允许仅source-bound且policy明确的例外，需按证据subject范围解释、Production RC默认保守；不将此例外套系统验收或任意artifact-bound报告。
- 12K质量核心补核：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §187–190/347–368/412–425，L3007–3074、L5079–5342、L5889–6058。quality证据固定exact artifact/report hash，rebuild digest变后STALE；unit/architecture/artifact-bound contract通常不随日历自然过期，外部testnet/security/vulnerability evidence有policy freshness。新policy用于新release而不改旧history，报告缺失INDET/hash mismatch FAIL，缺shard不能当完整。旧schema/job/idempotency/archive/AI artifact读取与新旧app-schema兼容须真实验证，不能只存在旧artifact就声明rollback compatible。

### COM-204 构建绑定候选与验证门槛的不可变证据包

用途：把可审查的证据、失败历史和例外一起保存为一次完整发布依据。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §132–143/172–175/183/202/213–216/264/295，L2267–2414、L2752–2808、L2903–2913、L3219–3235、L3352–3394、L4008–4026、L4417–4430。
- 原文归属与关联：EvidencePack／canonical manifest；COM-198/202/203来源、COM-205核验、COM-110发布复核。
- 原文性质与限制：V1构包绑定exact candidate与ValidationGateHash，manifest列selected evidence、required stages、历史FAIL/invalidated、例外、coverage、impact/reuse、tool/environment/hashes，不能只打包最后绿色结果或随机文件夹。canonical hash与packHash、candidateHash不同；重建新包不改旧包，hotfix同样新包，排除秘密。构包完成不等VALID、批准、部署、ProductionAcceptance或Live；gate与pack阶段相互绑定的hash顺序缺口见下列13D及15R。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §123–125/277–280，L2233–2288、L4312–4350。13A SystemAcceptanceEvidencePack按acceptanceRun/catalog/results/evidence形成系统验收子证据包，SystemAcceptanceReport再包含gateResult；它与13D/14M最终Release EvidencePack及ValidationGateHash不同，不以同名Pack合并权威。13A没有解决最终RC pack阶段与gate hash生成次序，下列13D及15R只部分说明次序，剩余缺口明确保留。
- 13D正式验证补核：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §6–8/24/48/85–108/156–178/214–226/249–259/284–296/311–316/321–323/332–335，L380–439、L660–682、L973–984、L1503–1837、L2383–2699、L3135–3298、L3583–3681、L3938–4096、L4287–4349、L4422–4455、L4692–4749。13D给出gate→pack freeze顺序，ValidationGate本身无packHash字段；pack manifest引用aggregateGate、context/pipeline/policy、selected/历史失败/waiver/exception及entry hash。semantic hash规范排序/Decimal/UTC，generatedAt在语义hash外或规范化，相同context+selected hashes+policy可重复；zip/tar archiveSha256另算，SHA-256不是数字签名（V1不强制）。重建呈现包newID但相同规范输入可samehash，同validationRun+manifest的发布重试归COM-213；新rerun采用新证据必须新pack，不改冻包及gate。正式CI/release runner生成，非手工zip；app artifact不嵌最终release证据，受控store+12F至少release生命周期，external refs须URI/hash/size，后续丢失使完整性降级/无效。已有顺序减少循环，但RC-EVIDENCE-PACK仍列required stage，而gate泛称required全满足，是否从自身预冻结selection排除及hash自包含边界未明确，保留契约缺口，不自选算法。

- 15R实施对照：[15R](../../../V1.0/QSP-15R-M15-System-Acceptance与Release-Evidence-Execution-Spec-v1.0.md) §145–173/190–200，L2503–2852、L3044–3191。15R将RC-EVIDENCE-PACK列最后required stage，前面required可接受后build/validate，而最终Gate要求全部required PASS；manifest仍含validationGateHash。仍未说明预冻结gate selection是否排除自身pack stage或分两次gate，不能声称循环hash疑点已解。状态BUILDING/VALID/INVALID/STALE/SUPERSEDED是此实施视图，和13D发布/验证状态须区分；build/VALID不等publish或Release批准。

### COM-205 核验证据包完整性并取得安全报告

用途：发现缺失或被改动的证据，确认下载的报告对应确切候选。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §137–148/183/220–224/264–267/296，L2336–2485、L2903–2913、L3434–3477、L4008–4058、L4431–4440。
- 原文归属与关联：EvidencePack validation及受控artifact下载；COM-204构包、COM-057防泄。
- 原文性质与限制：V1显式请求核验manifest schema、refs存在、hash、candidate/gate绑定、无秘密／缺必需stage／陈旧或无效selected evidence；VALID/INVALID/INDETERMINATE清楚，任一artifact/hash被改不能通过。下载仅受控安全artifact/report并hash校验，敏感取用按需审计；浏览器不持storage凭据或任意执行HTML。证据包VALID仅证明包的规定核验结果，不替代所有生产前置。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13D正式验证补核：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §156–168/214–226/284–296/297/307–310/321–323，L2383–2558、L3135–3298、L3938–4096、L4097–4114、L4239–4286、L4422–4455。正式EvidencePackValidator核schema/entries/hash/bindings/secret/gate refs与版本，required evidence缺失、stale/revoked/unknownmedia/duplicateID及sentinel都不能放行；review前需validator PASS。14M VALID/INVALID/INDETERMINATE展示与13D验证结果需适配。安全下载zip/tar只是传输形式，manifest内容hash仍权威，保留校验版本以验证历史；外部artifact retention与pack同保护，DR后仍应可解析。发布和撤销另归COM-213，不把VALIDATE当发布。

### COM-206 核对验收环境隔离、测试替身与重置状态

用途：避免把测试发到真实生产系统，或在残留脏环境中得到误导结果。

- V1 来源：[14M](../../../V1.0/QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md) §37–42/58–59/157–168/217–219/242–243，L980–1067、L1275–1296、L2576–2725、L3395–3433、L3748–3776。
- 原文归属与关联：AcceptanceEnvironmentIdentity read model；COM-196运行、COM-195场景、COM-208前置、COM-209模拟／注入；13B正式环境已补核。
- 原文性质与限制：V1运行前显示exact artifact/schema/config、namespace、fixture/fake版本、独立AcceptanceClock、initialStateHash与fingerprint/reset generation。DB/Redis身份与production隔离，真实交易所credentials和SecretRef不可用；生产身份未知／碰撞fail closed，guard PASS才运行，reset失败或dirty禁下一run。FakeExchange模拟发送前后timeout/partial/duplicate/乱序/cancel race等，FakeMarket模拟gap/reconnect/future，FakeAI scripted deterministic，标识不能混真实服务。failpoint仅acceptance profile且生产artifact/runtime不可用，control plane内部隔离；与exact candidate构建方式的差异在13B/N及15R仍未完整解决，不能凭14M先选实现或实际重置环境。
- 证据：14M全文已读，已与10F/12P及发布／API／安全既有提取区分；13A–E、12K/L/N及15Q/R已有主记录已关联，未决状态／执行／证据契约见各点。讨论：未讨论。
- 13A正式核心补核：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §7–22/145–178/197–203/292–310/312–318，L401–633、L2512–2946、L3172–3256、L4487–4687、L4702–4763。13A补正式准备／重置：LOCAL_SYSTEM/CI_SYSTEM/STAGING_ACCEPTANCE/DRILL_ENVIRONMENT使用已构建exact前后端artifact，独立namespace/DB/compose，test-only全部凭据与fake交易/行情/AI/OIDC/通知；acceptance config值可不同但schema/feature/safety语义同。每完整run已知空/seed态，通常每scenario fresh reset，DB/Redis/fakes/clock/jobs/audit一起可复现；失败禁止脏状态接续，结束销毁隔离环境，可短期留安全失败snapshot。只预批准environment IDs，不任意URL；fake Live仍完整Eligibility/Risk/Guard/审计/对账，真实restart/container crash与隔离restore，typed corruption仅测试场景，非生产注入或SQL入口。生产profile无failpoints、harness/injector不进production image，同时又要求same released artifact；适配钩子与外部harness的边界未由13B/N及15R补齐，不能凭profile名认安全。
- 13B正式环境补核：[13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) §9–52/153–175/184–222/251–268/285–299/309–325/339–358/367–374，L414–1043、L2225–2483、L2577–3030、L3407–3625、L3774–3931、L4051–4220、L4371–4588、L4718–4806。版本化environment definition绑定拓扑／网络／artifact／config／clock／reset／self-check，独立run namespace隔离DB/Redis/fakes/clock/ports/output；共享仅immutable images/fixtures/cache。bootstrap按exact前后端digest→infra/fakes→同Flyway迁移→markers→app→self-check→base fixture/hash→READY，container healthy不等业务ready；实际endpoint/DB身份/SecretRef/account/OIDC多层guard，未知拒绝，不能只认profile或名称。默认Live DISABLED、Guard DISARMED，无业务残留，特殊fixture须声明。fixture开始即DIRTY；FAST_RESET须证明等价full recreate，正式critical组推荐重建，reset清DB/Redis/clock/identity/job/审计/幂等/fake/failpoint并验证；失败保留证据、停止后续，不当产品FAIL已证实。所有结束finally teardown，删隔离容器/卷/网络/临时secret/token但保留证据，重复清理安全；失败单记hygiene FAIL/WARNING不改scenario产品结果，可选marker+TTL有界reaper只清验收资源。debug snapshot先脱敏扫描，不能直接复用为fixture；known clean DB模板须schema+fixture匹配，迁移失效重建且至少一组空库迁移，不用生产备份，正式run不缓存可变状态。13B§184/358仍要求production image无failpoint runtime类，同时§20–26要求same exact artifact，内部control hooks与外部harness如何兼容尚未给定，12N/13D及15R未补出两者兼容的具体方式，不伪称已解决。

- 15R实施对照：[15R](../../../V1.0/QSP-15R-M15-System-Acceptance与Release-Evidence-Execution-Spec-v1.0.md) §10–11/35–51/66–72/258/296/320，L540–570、L916–1145、L1360–1442、L3941–3956、L4614–4749、L5156–5169。15R坚持same exact production candidate运行隔离验收，又要求生产image无fixture/failpoint/injector；REQ-059写无active能力，§11/320则写不包含runtime组件。外部harness与内部控制钩子如何同时满足仍未给出，不用profile配置自动消除13B差异。LOCAL_SYSTEM作为隔离环境类型存在，但13A正式CI/staging证据适用范围仍须按policy判断，不能将任意本地测试自动认作正式发布验收。

### COM-207 维护系统验收政策及必需场景版本

用途：明确一个发布候选必须通过哪些场景、环境与证据要求，并保留政策变更依据。

- V1 来源：[13A](../../../V1.0/QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md) §23–35/126–132/222–225/238–239/287–289/292–293，L634–822、L2289–2386、L3473–3530、L3685–3708、L4429–4460、L4487–4505。
- 原文归属与关联：SystemAcceptancePolicyVersion；COM-195场景目录、COM-196执行、COM-199门槛、12K QualityGateWaiver见COM-230，子gate与聚合表达差异见COM-199。
- 原文性质与限制：V1版本DRAFT/ACTIVE/RETIRED、ACTIVE不可改；绑定requiredScenarioIds、环境／证据／external integration／waiver／report规则，限制总时长／并发环境／artifact/log大小，catalog按stable IDs+version+hash规范排序。发布需所有required Q0/Q1满足政策；新active必需场景不能用旧run冒充，optional testnet采集频率与阻断按政策。生产政策管理和例外批准Human-only，AI不能减少required目录；Q0列明不可豁免，允许的部分Q1例外引用12K并精确scenario/reason/risk/expiry/批准来源，不改原FAIL结果。13A未给全激活API/并发协议，不能仅以版本字段宣称完整。旧阶段实施顺序不改变个人完整考虑方向。
- 证据：13A全文已读并与14M/10F/12P对应；13B–E/12K/L/N及15R已有主记录已关联，个人采用和政策命令细节未决定。讨论：未讨论。

### COM-208 构造并核验可复现的验收前置状态

用途：使每个场景从明确、合法且可重复的条件开始，防止提前制造待验证的结果。

- V1 来源：[13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) §53–93/153–183/223–250/326–338，L1044–1527、L2225–2576、L3031–3406、L4221–4370。
- 原文归属与关联：FixtureCatalog/Definition/Materialization；COM-195声明scenario boundary、COM-206环境与reset、COM-200影响。
- 原文性质与限制：V1版本化immutable fixture、typed参数／builder、无环依赖拓扑顺序、explicit seed/time/stable IDs、规范decimal/time/collection形成hash；initial state只含fixture治理的确定事实，失配禁scenario。DIRECT_AUTHORITY_SEED只构造被测范围外前置并披露bypass，DOMAIN_API_SEED走用例、EXTERNAL_FAKE_SEED控制外界、COMPOSED组合。Validator核lineage/经济约束/外部一致，corruption独立named injector且只破指定规则，不能任意SQL；少量固定versioned/hash-bound经审SQL资源只是允许实现。正常fixture生命周期DEFINED/MATERIALIZING/READY/IN_USE/DIRTY/RESETTING/CLEARED/FAILED，reset归COM-206，不每个字段／builder建功能。代码目录维护与review是工程要求，不推断UI任意fixture编辑器。
- 证据：13B全文已读，13A/14M已核；13C–E/12K/L/N及15Q/R已有主记录已关联，产物形式／fake协议范围差异保留。讨论：未讨论。
- 12K质量核心补核：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §13–22/27–41/128–143/205–228/406–411，L484–642、L702–905、L2194–2416、L3253–3557、L5825–5888。补质量测试fixture来源分类、版本/hash/seed/时钟/locale与环境fingerprint。默认synthetic及公开历史，录制外部payload去账号/凭据且保source/spec date，未来production-like先12F脱敏，V1不直接复制production DB；市场fixture明确closed/gap且沿DatasetRevision。真实Postgres/Redis及Flyway fresh+upgrade证明，H2/ORM建表不能替代；CI隔离且每test reset/namespace，parallel须证明隔离。builder默认合法，破坏状态显式命名；黄金预期需人审原因，不把当前代码输出盲设golden。testkit类和私有方法只实现细节，无新产品能力。

### COM-209 用受控外部替身和故障注入验证异常路径

用途：在隔离环境可重复验证超时、重复、乱序及崩溃恢复，不接触真实生产资源。

- V1 来源：[13B](../../../V1.0/QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md) §91–152/184–199/218–222/262–284/357–366，L1493–2224、L2577–2774、L2987–3030、L3542–3773、L4550–4717。
- 原文归属与关联：FakeExchange/Market/AI/OIDC/Notification、AcceptanceClock与Failpoints；COM-206隔离、COM-208前置、TRD-015/018/022/043等真实功能只引用。
- 原文性质与限制：V1 FakeExchange是有状态外部authority，保留订单/Fill/free-lock余额/ID/event/rate/time；可控accept前、accept后、Fill后timeout、partial/重复/乱序/cancel-race/人工外部活动与真实fee；withdraw-like只特定场景余额注入、默认禁withdrawal行为。FakeMarket分eventTime与deliveryTime，支持WS/REST闭合／未闭合、gap/历史/reconnect/late/future；FakeAI脚本确定响应/延迟/schema错/限流，真实AI仅可选非核心集成；fakeOIDC合成身份/expiry，通知默认sink不真实发送。failpoint位于真实transaction/side-effect边界，ONCE/N_TIMES/ALWAYS_UNTIL_DISABLED有界且默认关闭、scenario后清除；真实container/DB/Redis停机由隔离harness，不提供生产host kill API。13B建议core fake+可选Binance facade，但§267又列Binance兼容REST/WS子集为V1最低要求；保留适用差异，统一gateway fake只证gateway集成不能代替Binance adapter协议验证。signature/window/server skew/429/503/坏payload均是测试支撑，非新业务功能。
- 证据：13B全文已读，13A/14M已核；13C–E/12K/L/N及15Q/R已有主记录已关联，产物形式／fake协议范围差异保留。讨论：未讨论。
- 12K质量核心补核：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §43–50/63–81/239–251/294–308/406–411，L922–1053、L1227–1487、L3682–3851、L4411–4600、L5825–5888。质量层也要求typed stateful exchange/fake market、独立external testnet可选，不以第三方可用性替核心验证。真实事务barrier/latch调度并发，不靠sleep碰race；crash按提交/外部may-have-sent/Fill边界，断言最终权威状态及无二次经济效果，回滚事务不广播已提交事件。测试入口硬拒production DB/endpoint/secret，production不加载test beans、不开放reset；12K test-only failpoint隔离仍未解决13B“exact runtime artifact且无failpoint classes”的产物形式差异。
- 12L性能核心补核：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §87–124/244–256/333–343/504–507，L1635–2181、L3772–3942、L4939–5078、L6942–6986。performance默认复用seeded FakeExchange/Market/AI/notification，latency分布单独报告；不得用真实生产交易凭据/DB/订单，target是approved env profile非任意URL。testnet仅专用可选/遵守provider限流，不与fake基线直接比；公开行情用recorded fixture，不把第三方高频REST当压测对象。预准入ExecutionRequest fixture仅component，不证明完整Decision→Risk→FakeExchange授权链；完整E2E另测。

### COM-210 按当前要求复核历史发布的覆盖适用性

用途：说明旧版本面对新要求是否出现缺口，同时保留当年验收依据。

- V1 来源：[13C](../../../V1.0/QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md) §201–208/230–231/293–294，L2900–3005、L3353–3377、L4222–4245。
- 原文归属与关联：CURRENT_COMPATIBILITY；COM-194新registry、COM-198旧历史、COM-199覆盖门槛、COM-203复用、COM-178当前就绪。
- 原文性质与限制：V1允许用新registry评价old release，另得COMPATIBLE/GAP_FOUND/INDETERMINATE；新安全要求可发现旧版当前缺口，但不能改旧Release依据的registry/catalog/evidence或历史PASS。相同artifact重新部署时12P可依policy要求current traceability compatibility，不能直接沿用历史绿色结果或凭新评价自动重新批准生产上线。
- 证据：13C全文已读并与13A/B/14M对应；13D/E、12K/L/N已有主记录已关联，当前重新评价不改历史结果。讨论：未讨论。

### COM-211 维护版本化发布验证流水线与执行政策

用途：明确各类验证必须执行的阶段、依赖及可复用证据，避免临时跳过门槛。

- V1 来源：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §12–33/107–140/141–145/227–230/274–281，L489–785、L1799–2229、L2230–2285、L3299–3345、L3843–3917。
- 原文归属与关联：ValidationPipelineVersion/StageDefinition与RerunPolicy；COM-202执行、COM-203复用、COM-212例外。
- 原文性质与限制：V1 DRAFT/ACTIVE/RETIRED、ACTIVE不可变；PR_FAST/MAINLINE/RELEASE_CANDIDATE/HOTFIX_RELEASE_CANDIDATE/DR_VALIDATION各有versioned stage/dependency/gate/evidence/reuse/freshness/retry/timeout/waiver政策。PR快检与DR验证不替正式RC，hotfix不跳不可复用关键阶段。stage仅repo/code-defined known commands，DB不存任意shell，gate在typed evaluator不散落CI YAML；RerunPolicy限attempts/classes/backoff/reset/必要Human ACK，禁止无限试绿。本文给维护模型和发布治理边界，没有完整pipeline激活命令/并发协议；个人本地正式验证政策仍按DIR-001讨论。
- 证据：13D全文已读并与13A–C/14M既有点对应；13E、12K/L/N及15R已有主记录已关联，具体权限／状态／证据差异保留。讨论：未讨论。

### COM-212 按允许范围批准发布验证例外

用途：让可豁免问题的风险、补偿证据和期限可见，并保留原失败事实。

- V1 来源：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §101–111/187–191/209–213/299，L1724–1869、L2803–2875、L3089–3134、L4135–4149。
- 原文归属与关联：ValidationException；COM-202聚合gate、COM-199系统与覆盖子gate，沿12K/L/N各自例外政策。
- 原文性质与限制：V1例外精确绑定stage/evidence/context、reason/risk/compensatingEvidence/批准来源/期限/hash，Human-only；stage FAIL不改，只有该stage及policy允许时aggregate可PASS附exception。artifact/provenance不符、生产secret、Q0质量／生产边界、必需migration、供应链完整性、系统验收Q0与coverage Q0缺口均不可豁免。漏洞与性能例外继承12N/12L，不在聚合器另开宽松规则；撤销／到期及子gate合成须沿下列12K/L/N各自规则；跨类型不统一套用供应链PASS附例外的表示，不推断任意make-green能力。
- 证据：13D全文已读并与13A–C/14M既有点对应；13E、12K/L/N及15R已有主记录已关联，具体权限／状态／证据差异保留。讨论：未讨论。
- 12K质量核心补核：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §151–155/260–266/447–453，L2521–2582、L3951–4051、L6479–6611。QualityGateWaiver沿COM-230，绑定failed evidence、compensation、risk、期限及Human；12K原result永不改PASS，治理可WAIVED_FOR_RELEASE，13D ValidationException只能消费有效且允许的子政策。Q0最小不可豁免包括重复经济效果/资金PnL/Live Kill/Human权限/secret/生产API幂等/job外部重试/DB外部调用边界/restore完整性；过期FAIL，不自动延期。Q0 test quarantine紧急替代证据是隔离坏test，非豁免已失败的安全invariant。
- 12L性能核心补核：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §187–213/440–442，L3054–3390、L6490–6524。12L给性能子gate PASS/WARNING/FAIL/INDET，P0 FAIL/INDET阻断；上层ValidationException只能按COM-230允许的latency-only政策引用，correctness/critical isolation不可豁免，不借RC聚合扩权。性能证据供QualityEvidence/12E/10F，生产仍独立capacity/readiness。
- 12N供应链核心补核：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §144–165，L2137–2445。供应链正式例外与合成已在12N给出：DependencyException按允许scope/time生效，SupplyChainGate可PASS+exceptionRefs而scan/finding原风险保留；ValidationException不得豁免不可waive的digest/integrity/source/provenance/secret。此补核仅供应链，不把同样表示自动套用13A/C SystemAcceptance或Quality原gate。

### COM-213 发布或撤销已核验的正式证据包

用途：使发布复核引用固定、可追查的证据版本，发现损坏时停止使用而保留历史。

- V1 来源：[13D](../../../V1.0/QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md) §165–174/187–198/257–259/284–296/311–317，L2498–2659、L2803–2954、L3661–3681、L3938–4096、L4287–4363。
- 原文归属与关联：EvidencePack publication；COM-204构包、COM-205校验、COM-110批准release。
- 原文性质与限制：V1 DRAFT/VALIDATED/PUBLISHED/REVOKED；validate→metadata→immutable store，同validationRunId+manifestHash重试返回同logical pack，different manifest新ID/版本，冻结后rerun不改旧包。REVOKED仅治理标记不删证据，corruption为例，撤销包禁新审批；candidate revoke也阻新验证。§188列正式pack publish Human-only，§291又允许policy决定SYSTEM在确定性验证后publish且推荐Human；两条原文并存，保留待讨论，不自行放宽或认已统一。旧CI/release role按DIR-001需本地个人流程适用；不会自动形成部署或Live授权。
- 证据：13D全文已读并与13A–C/14M既有点对应；13E、12K/L/N及15R已有主记录已关联，具体权限／状态／证据差异保留。讨论：未讨论。

## 发布前准备与个人确认（13E）

以下保留原文各能力的定位。原组织OperationalOwnership、四类岗位signoff、职责分离、Operations团队接收按DIR-001/COM-003已排除；个人是否需要独立Exit／签收步骤、能否合并到既有发布确认均未讨论，不因建树自动继承层数。预期部署信息和正确性／秘密／回退边界仍有个人价值。

### COM-214 维护发布候选退出验证阶段的条件

用途：明确交给部署准备前必须具备的证据、风险与运行资料。

- V1 来源：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §8–18/110–114/193–195，L441–611、L1863–1933、L3029–3080。
- 原文归属与关联：ReleaseCandidateExitPolicyVersion；COM-211验证政策、COM-215评估。
- 原文性质与限制：V1 DRAFT/ACTIVE/RETIRED、ACTIVE immutable，required criteria/known-issue/residual-risk/handoff/signoff/staleness版本化；criterion PASS/FAIL/INDETERMINATE/WAIVED/NOT_APPLICABLE，缺required不可当PASS。criteria引用exact identity、ValidationGate、EvidencePack、Quality/SupplyChain/Performance/SystemAcceptance/Coverage、迁移回退/DR/config/observability/runbooks/notes。waiver只允许项+Human+context+复查/期限；identity不符、ValidationGate非PASS、pack hash错、Q0质量/验收/coverage、秘密/供应链/迁移完整性、破坏迁移回退未知及critical integrity均不可豁免。原岗位配置不继承，个人适用政策未确定，未给完整激活API。
- 证据：13E全文已读并与12E/10F/12P及13A–D关联；14N、12K/L/N及15R/S已有主记录已关联；多层个人确认适用尚未讨论。讨论：未讨论。

### COM-215 评估候选是否具备进入发布准备的条件

用途：把阻断、尚未知的信息和确切证据集中给个人判断。

- V1 来源：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §19–26/107–120/154–179/203–204/223–225，L612–739、L1819–2030、L2466–2877、L3303–3342、L3603–3646。
- 原文归属与关联：ReleaseCandidateExitEvaluation/Decision/Blocker；COM-110最终Release批准、COM-220准备包。
- 原文性质与限制：V1绑定candidate/source/digests/build/migration/ValidationGate/EvidencePack/registry/catalog及policy，评估DRAFT/EVALUATING/READY_FOR_REVIEW/BLOCKED/APPROVED/REJECTED/STALE/CANCELLED；decision APPROVE_EXIT/REJECT_EXIT/HOLD由Human作出并固定manifest/issues/risk snapshots/reason/actor。blocker OPEN/ACKNOWLEDGED/RECOVERED/RESOLVED/WAIVED，critical不可waive；未恢复不以ACK当通过。context/selected evidence/新exception/过期改变须重评，artifact新candidate；缺窗口、runbook或回退明晰可HOLD。API key+expectedRevision/context/manifest，async assessment可202；本步骤不部署、不armGuard、不改Risk/Champion/Live。原文只是资格判断，个人是否需要独立Exit审批未批准。
- 证据：13E全文已读并与12E/10F/12P及13A–D关联；14N、12K/L/N及15R/S已有主记录已关联；多层个人确认适用尚未讨论。讨论：未讨论。

### COM-216 登记并复核发布版本的已知问题

用途：让尚未修复的问题、使用影响与替代办法在发布前清楚可见。

- V1 来源：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §27–33/43–47/130–137/173/205，L740–829、L951–1027、L2163–2251、L2780–2793、L3343–3354。
- 原文归属与关联：KnownIssue与Snapshot；COM-201验收缺口、COM-189安全发现、COM-217剩余风险。
- 原文性质与限制：V1记录user/operation/production影响、severity、workaround、责任、defectRef与计划；LOW/MEDIUM/HIGH/CRITICAL，critical默认阻exit，HIGH按policy明确review。OPEN/MITIGATED/ACCEPTED_FOR_RELEASE/FIXED/DEFERRED，accepted不等fixed；不可藏非豁免failed gate。签收时freeze snapshot，新critical立即使exit/handoff STALE，非critical默认生产发布前refresh、依policy判断。DEFERRED是旧issue状态，不自动把本轮产品功能延期。
- 证据：13E全文已读并与12E/10F/12P及13A–D关联；14N、12K/L/N及15R/S已有主记录已关联；多层个人确认适用尚未讨论。讨论：未讨论。

### COM-217 在允许范围内记录个人剩余风险接受

用途：说明保留哪些已知限制、如何应对，以及何时重新检查。

- V1 来源：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §34–42/134–137/161–167/174/188–190/206，L830–950、L2206–2251、L2565–2714、L2794–2809、L2979–3014、L3355–3368。
- 原文归属与关联：ResidualRisk/Acceptance；关联COM-212验证例外、COM-216问题，非交易RiskPolicy。
- 原文性质与限制：V1来源known issue/validation/performance/security exception、operational limitation/external dependency；记录likelihood/impact class、mitigation/detection/contingency、责任/review/expiry，PROPOSED/ACCEPTED/REJECTED/EXPIRED/CLOSED。Human接受绑定candidate/context/rationale/时间，AI与SYSTEM无接受权，时限到期使适用准备失效，不要求数字风险分。重复下单/Fill双应用/资金PnL守恒缺陷/UNKNOWN盲retry/不能failclosed/Kill无效/AI生产越权/秘密泄露/产物不明/critical integrity/无治理restore的不可恢复迁移不可接受；不能绕过runtime readiness blocker或修改原gate。个人是否使用独立风险登记流程未讨论。
- 证据：13E全文已读并与12E/10F/12P及13A–D关联；14N、12K/L/N及15R/S已有主记录已关联；多层个人确认适用尚未讨论。讨论：未讨论。

### COM-218 整理绑定版本的发布说明与影响摘要

用途：让个人升级前知道功能、配置、数据与操作上的实际变化。

- V1 来源：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §43–47/130–137/151–152/207，L951–1027、L2163–2251、L2415–2447、L3369–3380。
- 原文归属与关联：ReleaseNote/ReleaseImpactSummary；COM-220运行准备清单与COM-192API兼容。
- 原文性质与限制：V1 typed canonical notes覆盖user/operation/DB/config/security/observability/runbook/known issue/compatibility/upgrade/rollback，Markdown只是render，candidate/version/hash绑定。影响NONE/LOW/MEDIUM/HIGH/CRITICAL/UNKNOWN，required area UNKNOWN不能通过准备。签字后改notes新hash使signoff STALE；API breaking需说明前后端顺序/兼容，即使monorepo一起部署；实际使用CDN/browser缓存才说明version/invalidation，不强加未用CDN。不在本轮生成某个真实发布的说明。
- 证据：13E全文已读并与12E/10F/12P及13A–D关联；14N、12K/L/N及15R/S已有主记录已关联；多层个人确认适用尚未讨论。讨论：未讨论。

### COM-219 预评升级目标与当前运行环境的兼容性

用途：在实施前确认迁移、配置和回退方案适用于当前实际版本。

- V1 来源：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §48–66/85–90/138–153/191–192/208–211/215–218，L1028–1264、L1499–1576、L2252–2465、L3015–3028、L3381–3427、L3466–3527。
- 原文归属与关联：DeploymentCompatibilityAssessment；COM-114迁移执行、COM-117回退、COM-122/124restore，不替这些功能。
- 原文性质与限制：V1绑定当前release/schema/config baseline与目标，核old-app/new-schema、new-app/old-schema、config/API/rollback/rolling及maintenance；BACKWARD_COMPATIBLE/FORWARD_ONLY/DESTRUCTIVE/UNKNOWN沿12E，UNKNOWN阻断，V1 CONTROLLED_RESTART不假称零停机。迁移锁/WAL/headroom/成本/backup窗口，旧exact artifact/config可取及schema回退可行，破坏迁移需forwardfix或正式restore；运行时/DB/Redis/timezone/storage/network/SecretRefs期望比较。另一个release先部署或schema/base变化使旧评估STALE，12E执行前仍重比actual，不全局假设一次只有一个候选。这里只预评和交代条件，不运行迁移或自动恢复。
- 证据：13E全文已读并与12E/10F/12P及13A–D关联；14N、12K/L/N及15R/S已有主记录已关联；多层个人确认适用尚未讨论。讨论：未讨论。

### COM-220 生成不可变的部署准备资料包

用途：把确切产物、运行要求和失败后的处理依据放在同一份可检查资料中。

- V1 来源：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §55–97/107–109/123–153/164–179/193–195/212–224，L1109–1691、L1819–1862、L2056–2465、L2626–2877、L3029–3080、L3428–3627。
- 原文归属与关联：ProductionHandoffManifest/Package；COM-204证据包证明已验证，此包说明预期如何部署，COM-221个人复核。
- 原文性质与限制：V1 manifest绑定candidate/context/gate/pack/notes/impact/compatibility、migration/rollback/restore/config/security/observability/runbook、window/environment及issues/risk snapshots，refs+hash不复制巨大证据。列明确配置/重启/动态项/flags初态与退役/SecretRefs/轮换要求但不含秘密，不激活config或轮换；critical监控/runbook应随版本可用，不可仅存在未部署。window是约束非schedule，backup明确何时取并核验，DR变化需刷新证据。JSON/DB snapshot权威、MD/清单供个人阅读，checkbox不等criterion/evidence；签收后不可改，关键内容、风险期限、生产base改变需新manifest及新确认。原组织owner分工排除，不因此删个人需掌握的恢复步骤。本轮不新增窗口交接报告，功能来源中的产品部署资料包与当前聊天交接不同。
- 证据：13E全文已读并与12E/10F/12P及13A–D关联；14N、12K/L/N及15R/S已有主记录已关联；多层个人确认适用尚未讨论。讨论：未讨论。

### COM-221 复核确切部署准备资料并记录个人确认

用途：避免在证据、回退条件或准备资料已变化后沿用旧确认。

- V1 来源：[13E](../../../V1.0/QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md) §98–124/154–179/185–195/213–225，L1692–2079、L2466–2877、L2937–3080、L3440–3646。
- 原文归属与关联：ReleaseSignoff/ProductionHandoffAcceptance原文；COM-110 Release批准与COM-112变更批准保持分开定位，个人是否合并待讨论。
- 原文性质与限制：V1 signoff绑定ExitDecision/manifest/gate/pack；原RELEASE_OWNER/OPERATIONS/SECURITY/DATABASE多岗位与同人签多岗组织政策已按DIR-001排除，记录原义不作为新增角色功能。原Human acceptance ACCEPTED/REJECTED/HOLD/STALE绑定exact manifest，不可用缺回退、未知迁移、缺critical监控/runbook、过期risk、无效pack或环境不兼容资料。关键内容改变须新manifest/signoff/acceptance，不静默刷新；原ELIGIBLE需Exit Approved+Handoff Accepted仍不等Release/Change批准或部署。个人保留哪些明确确认点尚未决定，不自动继承组织多道签收，也不由SYSTEM/AI代答。
- 证据：13E全文已读并与12E/10F/12P及13A–D关联；14N、12K/L/N及15R/S已有主记录已关联；多层个人确认适用尚未讨论。讨论：未讨论。

## 运行诊断与供应链可见性（14N，12N正式规则补核见各点）

### COM-222 查看安全运行诊断并留存确切快照

用途：定位进程或通道异常，并保存可追溯的运行证据供调查。

- V1 来源：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §60–70/119–136/137–154/185–203，L1268–1403、L2026–2247、L2248–2483、L2908–3176。
- 原文归属与关联：RuntimeDiagnostics/RuntimeDiagnosticFinding/Snapshot；COM-046遥测、COM-095数据库、COM-109identity、COM-069事故。
- 原文性质与限制：V1按当前generation提供heap/GC/thread/class/uptime安全聚合、模块public状态/版本与安全error、event/job滞后和gateway健康；module READY不等Live ready。finding OPEN/INVESTIGATING/RECOVERED/RESOLVED/INDETERMINATE按clock/runtime/DB/cache/gateway等分类，可链接Incident而不等同Incident。immutable snapshot绑定identity/clock/config/schema与摘要/hash；自动周期capture，手动Request及JSON下载只有正式支持时有界/脱敏/audit。V1不提供raw heap；thread dump仅未来正式支持时restricted/sanitized/bounded，默认不暴露。禁raw env/properties/secret/classpath敏感路径/任意shell/jcmd/强制GC/debugger，不擅自补成运维控制台；具体后台snapshot/finding契约仍不足，先保存界面能力定位。
- 证据：14N L1–4730全文已读，已读时钟／发布／安全关联已核；12K/L/N、14O/P/Q及15C/D/P/Q/R/S已有记录已关联，后台缺口与性质差异见各点。讨论：未讨论。
- 14Q前端运行补核：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §9–10/123–124/309–311/331–333，L462–489、L1863–1894、L3929–3958、L4146–4176。System/About/Runtime可显示当前loaded build/source/loadedAt/API兼容及coarse browser/features和aggregate frontend质量摘要，安全复制build/engine/version/API/generation，不full browser dump或fingerprinting。frontend missingfeature/compatibility见COM-246/245，不以浏览器诊断伪服务端health。

### COM-223 查验发布产物的SBOM与依赖来源

用途：查清确切版本包含什么依赖、从何处取得及是否有完整证据。

- V1 来源：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §86–98/113–118/172–180/197–203，L1603–1762、L1951–2025、L2764–2870、L3086–3176。
- 原文归属与关联：SupplyChain/SBOM/DependencyInventory；COM-109artifact/provenance、COM-224findings。
- 原文性质与限制：V1 SBOM绑定exact artifact、generator/format/version/hash/integrity及components，CycloneDX/SPDX依12N实际支持；组件/依赖按Maven/NPM/container base及有覆盖时OS package查询，含version/source/checksum/directness/scope/license/finding关联。Maven不假称必须lockfile，正式resolved manifest/repository provenance/checksums；前端用实际package-manager lock hash。base image pinned digest，approved repo identity不含凭据。UI只读/服务器分页过滤，不升级dependency或重新生成SBOM。12E推荐SBOM与12N正式必需的强度差异见下文，不能仅依视图断言全部依赖已被证明安全。
- 证据：14N L1–4730全文已读，已读时钟／发布／安全关联已核；12K/L/N、14O/P/Q及15C/D/P/Q/R/S已有记录已关联，后台缺口与性质差异见各点。讨论：未讨论。
- 12N供应链核心补核：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §6–45/74–78/99–117/188–208/237–248，L344–891、L1245–1314、L1570–1792、L2735–3017、L3390–3518。12N明确backend/frontend SBOM必需，container release带container SBOM/provenance，生产missing SBOM FAIL；这是比12E“推荐”更严格的后续正式要求，保留出处不再仅记待核。CycloneDX/SPDX选一主格式、推荐前者非两套强制。actual resolved direct+transitive/Maven plugins/lock/base/可得OS packages及generated inputs可追，runtime与build/test inventory区分，build plugins高信任、test-only不进runtime SBOM仍有CI风险。SBOM immutable/hash绑exact artifact/build，新的漏洞产生新scan而不改旧SBOM；component查询只是derived projection。Maven resolver checksum FAILED阻release、UNAVAILABLE按policy INDET/REVIEW，npm integrity字段要验证，local cache不是真值。source声明相同但graph/lock/base/OS变属于drift，canonical sorted graph hash与transitive变化可见。

### COM-224 查看漏洞和许可证发现及处置证据

用途：区分已发现风险、评估不足、缓解与真正解决，避免把豁免当修复。

- V1 来源：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §99–118/172–184，L1763–2025、L2764–2907。
- 原文归属与关联：Vulnerability/LicenseFinding；COM-189通用安全发现、COM-225供应链准入、COM-226例外。
- 原文性质与限制：V1漏洞OPEN/NOT_AFFECTED/MITIGATED/WAIVED/RESOLVED/INDETERMINATE，严重度与exploitability分开；后端给scanner/version/assessment/evidence/适用artifact，UI不推断NOT_AFFECTED。许可证ALLOWED/REVIEW_REQUIRED/DENIED/UNKNOWN依版本policy，无结果不当允许。WAIVED不等RESOLVED，版本/来源/扫描时间及waiver可追溯；正式枚举与视图差异见下列12N，完整转态不能由字段推定，不借此自动重写SecurityFinding。
- 证据：14N L1–4730全文已读，已读时钟／发布／安全关联已核；12K/L/N、14O/P/Q及15C/D/P/Q/R/S已有记录已关联，后台缺口与性质差异见各点。讨论：未讨论。
- 12N供应链核心补核：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §79–94/144–148/159–165/193–204，L1315–1520、L2137–2203、L2343–2445、L2792–2965。正式漏洞状态OPEN/NOT_AFFECTED/MITIGATED/ACCEPTED_TEMPORARILY/FIXED/FALSE_POSITIVE，不等14N的WAIVED/RESOLVED/INDETERMINATE视图；FALSE_POSITIVE必须evidence+reviewer+reason，severity不等actual exposure，reachability可UNKNOWN/LIKELY_USED/NOT_RUNTIME等人工/工具评估，不要求静态调用图或自动exploit proof。正式license ALLOW/REVIEW_REQUIRED/FORBIDDEN/UNKNOWN与14N ALLOWED/DENIED名称不同，unknown不得自动PASS，只政策分类不是法律结论。scanner identity/tool/database version/time与resolved set固定；当前部署重新评估主点COM-241。泛SecurityFinding完整状态仍未在12N补齐，不混对象。

### COM-225 查看供应链检查对当前产物的准入结论

用途：明确哪些证据或发现阻止该产物进入后续发布判断。

- V1 来源：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §86–118/181–184/196–203，L1603–2025、L2871–2907、L3068–3176。
- 原文归属与关联：SupplyChainGateView；COM-110发布、COM-199验收、COM-204pack各自保留。
- 原文性质与限制：V1综合provenance/SBOM/dependency integrity/vulnerability/license/base image/expiry及版本policy；视图PASS/FAIL/INDETERMINATE/BLOCKED与下列12N正式模型须显式适配，缺证据不PASS。runtime→artifact→build→SBOM→finding/waiver可追溯，gate PASS不代替Release/Acceptance/Readiness/Live批准。UI不能Ignore、改gate或生成release授权，过期/新证据影响由后端治理。
- 证据：14N L1–4730全文已读，已读时钟／发布／安全关联已核；12K/L/N、14O/P/Q及15C/D/P/Q/R/S已有记录已关联，后台缺口与性质差异见各点。讨论：未讨论。
- 12N供应链核心补核：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §95–106/153–165/225–232，L1521–1660、L2276–2445、L3223–3337。正式SupplyChainGate PASS/FAIL/INDET；14N BLOCKED需view适配。missing SBOM/provenance、unknown digest直接FAIL，不笼统算INDET；incompatible scan INDET，freshness不足不能PASS。§159明确允许的DependencyException可显示PASS_WITH_EXCEPTION或统一PASS+exceptionRefs，原finding仍OPEN/ACCEPTED_TEMPORARILY、扫描不改CLEAN，已补供应链子gate例外组合；这不自动解决COM-199系统验收层的独立组合差异。artifact mismatch/integrity FAILED/unapproved source/production SNAPSHOT/latest身份/缺provenance/嵌secret不可waive，其他依version policy。production actual digest/base/scan有效性需10F再核，不等Live/部署许可。

### COM-226 在正式支持范围内申请有期限的供应链例外

用途：记录例外所针对的发现、残余风险与失效时间，供个人明确判断。

- V1 来源：[14N](../../../V1.0/QSP-14N-Platform-Time-Supply-Chain与Runtime-Diagnostics-Console-v1.0.md) §104–112/137–145/179–184/190–195，L1833–1950、L2248–2370、L2855–2907、L2977–3067。
- 原文归属与关联：SupplyChainWaiver；COM-212验证例外、COM-217剩余风险关联，非同一批准对象。
- 原文性质与限制：V1仅12N正式支持且Human capability允许才出现申请/批准，绑定findingRefs/reason/residual risk/owner/approved/expiry/hash；production有期限，到期恢复后台blocking，不永久Ignore、不标RESOLVED。命令revision+findingHash+key并审计，无API支持时只读显示。个人是否采用独立例外步骤尚未讨论，不把界面假设当已完整后台权限／批准契约。
- 证据：14N L1–4730全文已读，已读时钟／发布／安全关联已核；12K/L/N、14O/P/Q及15C/D/P/Q/R/S已有记录已关联，后台缺口与性质差异见各点。讨论：未讨论。
- 12N供应链核心补核：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §83–86/144–160/203–208/252–253，L1377–1420、L2137–2386、L2924–3017、L3580–3608。14N条件性SupplyChainWaiver现核正式对象DependencyException，支持Approve/Expire命令，type VULNERABILITY_TEMP_ACCEPT/LICENSE_TEMP_REVIEW/SOURCE_EXCEPTION/INTEGRITY_EXCEPTION；enum有该type不等允许FAILED hash或不受信production source，后两者V1默认不可豁免。绑定component/finding/reason/compensatingControls/Human/time/expiry/hash；critical CVE仅policy允许且短期限+exposure+补偿+incident/change link，不永久ignore，过期阻断。AI/SYSTEM不能approve，底层scan不改clean。已补正式主体与批准/到期API，撤销/完整状态转移、14N view名映射仍未详述；不擅自判几层个人确认保留。

## 质量证据、门槛与测试例外（12K）

测试分类、断言、工具、具体并发／故障／恢复案例作为各能力的验证义务记录在INVENTORY；不按每个test class、字段、工具或私有方法扩成功能。以下是个人可查看或治理的共性能力，未执行原文测试或批准测试实现。

### COM-227 维护版本化质量检查政策

用途：明确一个发布阶段需要哪些质量证据及可接受的例外边界。

- V1 来源：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §144–165/175–186/260–266/355–368/447–453，L2417–2712、L2836–3006、L3951–4051、L5194–5342、L6479–6611。
- 原文归属与关联：QualityGatePolicyVersion；COM-211全RC管线政策、COM-207系统验收政策分别消费。
- 原文性质与限制：V1 DRAFT/ACTIVE/RETIRED，ACTIVE immutable，新版本替代旧active；门槛定义stage/required suites/checks/risk/waiver/freshness，coverage line/branch只缺口指标，不magic全局百分比或quality score，exclude业务代码须review，不能用无断言测试刷数。生成代码/合理boilerplate可排除，mutation测试optional非必需，static工具依项目采用而非全部强加。生产policy管理/放宽Human+reason/audit，AI不能loosen/disable；新release用新policy不retroactively改历史。具体个人采用哪些质量流程仍待讨论。
- 证据：12K L1–7323全文已读，13A–E/14M及已读模块验证义务已对应；12L/N、前端系列及15Q/R的已有证据已关联，政策及例外适用未获批准。讨论：未讨论。

### COM-228 评估并查看确切产物的质量证据与门槛

用途：区分真实失败、缺失证据和满足发布要求的证明。

- V1 来源：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §175–204/255–259/276–279/319–342/347–368/398–405/447–453，L2836–3252、L3900–3950、L4181–4220、L4738–5031、L5079–5342、L5736–5824、L6479–6611。
- 原文归属与关联：QualityGateRun/QualityEvidence；COM-202 RC汇总、COM-169生产验收、COM-194追溯。
- 原文性质与限制：V1 run RUNNING/PASS/FAIL/INDETERMINATE/CANCELLED，单gate result另有NOT_APPLICABLE；required失败FAIL、缺报告/缺shard INDET、篡改hash FAIL，不能默认绿或平均评分。证据绑定source/build/artifacts/suite/report+hash/统计与环境fingerprint，raw报告CI store、DB仅refs/history；修test或重跑形成新证据不改旧FAIL。static exact-artifact证据通常不日历过期，security/testnet等随policy，digest变化STALE。UI显required suites/failed checks/age/waiver，低频SSE投影、只读查询与治理，不Mark Passed或生产Run Tests。手动演练证据同样结构化并精确绑定，不能代替Q0自动证明；PASS不授权部署/Live/晋升/风险改变。
- 证据：12K L1–7323全文已读，13A–E/14M及已读模块验证义务已对应；12L/N、前端系列及15Q/R的已有证据已关联，政策及例外适用未获批准。讨论：未讨论。
- 14P呈现规则补核：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §267–281/347–390，L3545–3719、L4450–5046。shared semantic变化须核受影响workspace/a11y/业务歧义，受控Playwright截图固定viewport/theme/locale/timezone/font/fixture/time并关动画；pixel PASS不等功能/a11y/业务正确性。关键token/formatter/status exhaustive与未知enum、安全精度/键盘/gap等正反场景沿已有质量／系统验收证据，非新增业务点。Storybook/internal dev catalog仅可选、不默认生产暴露，不强制外部视觉SaaS或新axe依赖；本轮未运行这些验证。

### COM-229 识别并有期限地隔离不稳定测试

用途：在修复测试可靠性期间保留失败可见性和发布影响。

- V1 来源：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §144–150/260–268/343–347/363–368/436–438，L2417–2520、L3951–4078、L5032–5096、L5283–5342、L6179–6224。
- 原文归属与关联：TestQuarantineRecord；COM-201缺口、COM-230quality waiver、COM-228gate。
- 原文性质与限制：V1同source/input/env间歇失败视为defect，detector仅flag不auto quarantine；必须reason/owner/expiry/issue/gateImpact/hash，Q0默认禁止、紧急Human且没有替代证据仍阻release，Q1默认gate FAIL除正式waiver。到期gate FAIL不得自动延长，移除隔离要重复稳定证据；生产Q0/Q1管理Human-only，AI不能隔离Q0或重试刷绿。适用API Create/Expire及清单，具体完整状态机未给；组织责任排名不做，不将隔离坏test解释为免除Q0安全要求。
- 证据：12K L1–7323全文已读，13A–E/14M及已读模块验证义务已对应；12L/N、前端系列及15Q/R的已有证据已关联，政策及例外适用未获批准。讨论：未讨论。

### COM-230 明确批准并展示允许的质量例外

用途：让尚未通过的质量检查、补偿证据和期限留在发布判断中。

- V1 来源：[12K](../../../V1.0/QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md) §149–155/260–266/319–330/359–368/439–440/447–453，L2490–2582、L3951–4051、L4738–4882、L5246–5342、L6225–6262、L6479–6611。
- 原文归属与关联：QualityGateWaiver；COM-212聚合验证例外、COM-199系统验收及COM-201缺口。
- 原文性质与限制：V1 Human-only，绑定gate/failedEvidenceRefs/reason/riskAssessment/compensatingEvidence/expiry/approver/hash，immutable history，AI/SYSTEM不能approve，过期FAIL不得永久延期。只policy明确允许项；重复经济效果、Order/Fill幂等、资金PnL、Live/Kill、Human权限、secret、生产API幂等、Job外部副作用重试、DB事务外部调用和restore关键完整性不可waive。原FAIL/INDETERMINATE保持，治理可WAIVED_FOR_RELEASE，UI明确exception而非全绿；13A/C raw PASS要求与13D aggregate例外的表达尚未统一，不能自行改放行逻辑。
- 证据：12K L1–7323全文已读，13A–E/14M及已读模块验证义务已对应；12L/N、前端系列及15Q/R的已有证据已关联，政策及例外适用未获批准。讨论：未讨论。
- 12L性能核心补核：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §187–195/315–319/440–442，L3054–3154、L4674–4755、L6490–6524。性能例外直接继承12K QualityWaiver而非新建独立waiver体系。仅政策允许的latency-only可Human+reason+expiry+capacity/risk assessment；负载下correctness、重复经济效果、秘密、外部变更安全，以及§442资金PnL/幂等/Recovery正确性/critical queue隔离均不可豁免。AI/SYSTEM不能接受baseline、改budget或waive；P0 FAIL/INDET默认阻release，WARNING如何聚合由policy显式，不能平均成绿。
- 14Q前端运行补核：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §293–301，L3752–3847。前端performance例外同样需reason/scope/owner/expiry-review/impact，显示accepted exception而非把原结果PASS；critical workflow可用性回归仍应阻RC。14Q未独立定义新豁免API/权力，不因工程阈值可调整就静默抬预算。

## 性能场景、基线与证据（12L）

各模块在负载下的幂等、金融、恢复和资源隔离验证对应既有主点；P0/P1场景目录不是新增业务功能。下列仅提取性能支撑能力，不运行压测、不安装工具、不批准生产阈值。

### COM-231 定义可重复的性能场景与负载条件

用途：说明性能数字测的是哪条路径、何种数据规模和运行条件。

- V1 来源：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §1–47/48–80/81–86/109–113/344–360/384–386/435，L37–1066、L1067–1525、L1526–1634、L1938–2015、L5079–5289、L5749–5847、L6414–6437。
- 原文归属与关联：PerformanceScenario/WorkloadModel/DatasetProfile/EnvironmentFingerprint；COM-208fixture、COM-209fake。
- 原文性质与限制：V1版本化target/arrival/concurrency/mix/hot-cold distribution/seed与dataset/env/hash；MICRO/COMPONENT/QUERY/LOAD/STRESS/SOAK/RECOVERY/FRONTEND是类型，P0–P2是风险，不逐字段拆功能。OPEN_LOOP优先暴露P0排队，CLOSED_LOOP用于有限操作并显式coordinated omission，EVENT_DRIVEN按固定事件；真实CPU/memory/storage/DB/JVM/network/工具/trace/config/flags及适用strategy/risk绑定，不用十行数据或本机结果冒充生产容量。component直seed/直接query须声明绕过边界，E2E走正常准入。默认合成或冻结公开历史，不copy生产；工具建议JMH/单一获准load工具是实现选择，本轮未采用。
- 证据：12L L1–7839全文已读，并与12J/K/13D及已读共性验证关联；12N、14Q及15Q/R已有证据已关联，性能政策／实验条件和状态适配仍需明确。讨论：未讨论。
- 14Q前端运行补核：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §17–34/133–155/168–191/267–292，L585–816、L1972–2279、L2393–2618、L3490–3751。前端CI_DESKTOP/DEGRADED_DESKTOP/LONG_SESSION固定engine/viewport/CPU/network/fixture，production build及clean browser profile，cold initial/warm route分测。建议nightly 2h soak非每PR强制；routecycles/subscription/chart/poller/timer计数+heap趋势，不能跨browser统一MB断leak。大表cursor/有界DOM/最大page，chart sampling仅呈现；virtualization/worker需确实场景与profiling证据，不替分页或业务计算。code splitting/按需UI与chart/有界prefetch是实现支撑、不过拆tinychunks或重vendor，不逐import建功能。

- 15Q长会话实施参数关联：[15Q](../../../V1.0/QSP-15Q-M14-Operator-Console-Core-Execution-Spec-v1.0.md) §123–124/290–291/314/334，L2072–2105、L4319–4351、L4819–4840、L5416–5433。§314提出至少4h synthetic session或accelerated equivalent，14Q的2h nightly是另一参考要求；正式适用时长／加速可比性需由版本化场景／政策说明，不能用较短运行自动宣称两者均通过。资源清理与有界buffer/DOM、hidden-tab降低非必要渲染但保持安全同步仍沿已有规则，NOT RUN不计PASS。

### COM-232 有界运行负载、压力、长时与恢复性能验证

用途：在隔离环境测量负载行为，并在异常或结束后检查恢复与正确性。

- V1 来源：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §48–80/156–184/196–204/227–243/293–314/329–343/347–369/387–397/411–421，L1067–1525、L2606–3014、L3155–3272、L3542–3771、L4402–4673、L4883–5078、L5116–5388、L5848–5982、L6134–6258。
- 原文归属与关联：PerformanceRun/harness；COM-206隔离、COM-231条件、COM-236结果。
- 原文性质与限制：V1 CREATED/PREPARING/WARMING_UP/RUNNING/COOLING_DOWN/ANALYZING/PASS/WARNING/FAIL/INDETERMINATE/CANCELLED；warmup与正式测量分开，未稳定INDET，测p50/p95/p99及有样本才p99.9、attempted/accepted/completed/successful/errors/reject/goodput和资源。generator饱和/缺指标/配置漂移INDET，不错认server能力；正常deadlock默认FAIL。stress逐级有上限，correctness破坏立即停止新load→FAIL并有界处理inflight；soak看after-GC/threads/connections/keys/queue趋势，不单点猜漏。stop→cooldown→收证据/核正确→隔离teardown，backlog不收敛按scenario FAIL/WARNING，稳定处理场景FAIL。默认CI/scripts，不通用生产stress接口；原专用lab UI可选须证明nonproduction，生产smoke另有默认关闭只读政策。取消的精确后台HTTP状态/幂等契约原文未详述，不假设所有环境有按钮。
- 证据：12L L1–7839全文已读，并与12J/K/13D及已读共性验证关联；12N、14Q及15Q/R已有证据已关联，性能政策／实验条件和状态适配仍需明确。讨论：未讨论。

### COM-233 维护版本化性能预算和饱和边界

用途：为具体环境与场景规定可判断的延迟、有效吞吐及资源要求。

- V1 来源：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §137–144/156–167/187–195/315–319/398–410/440–442，L2355–2470、L2606–2772、L3054–3154、L4674–4755、L5983–6133、L6490–6524。
- 原文归属与关联：PerformanceBudgetPolicyVersion/ScenarioBudget/SaturationDefinition；COM-080生产SLO、COM-097容量policy分开。
- 原文性质与限制：V1 DRAFT/ACTIVE/RETIRED，ACTIVE immutable；按env/scenario设置typed percentile ceilings、throughput/goodput floors、error/resource/queue limits与correctness要求、comparison/noise/evidence规则，明确<=或>=，不magic universal ms或quality score。performance budget是工程测试阈值不是SLO，saturation是goodput停涨/尾延迟/错误/不收敛/资源上限的证据，不自动视bug或调生产。生产policy Human-only，SYSTEM评估但不改budget，AI只建议；具体数值未批准。
- 证据：12L L1–7839全文已读，并与12J/K/13D及已读共性验证关联；12N、14Q及15Q/R已有证据已关联，性能政策／实验条件和状态适配仍需明确。讨论：未讨论。
- 14Q前端运行补核：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §35–47/142–149/272–300/349–352，L817–979、L2086–2197、L3534–3835、L4363–4428。前端另有source-controlled bundle/runtime/profile policy文件，属于build/release review，明确不是普通Operator运行时可编辑budget；不能把12L政策管理API自动套到这些文件。bundle absolute+baseline regression，gzip一致基准/小chunk绝对delta，超required threshold FAIL不只warning；初始350KiB JS/120KiB CSS等与10%回归是V1工程建议值非本轮批准。runtime100ms本地反馈/路由progress、无连续>1s主线程阻塞是UX参考而非网络业务完成SLA。baseline显式review不每main自动漂移，多次/median-p75/noise策略；exception需owner/reason/scope/expiry/impact且不把原失败改PASS，主点COM-230。

### COM-234 个人复核并接受或退役性能基线

用途：保存有明确环境和测试条件的比较参照，防止用改基线隐藏退化。

- V1 来源：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §145–148/214–218/293–308/315–319/325–331/398–401，L2471–2518、L3391–3456、L4402–4592、L4674–4755、L4827–4930、L5983–6024。
- 原文归属与关联：PerformanceBaseline；COM-235做比较，COM-236提供候选证据。
- 原文性质与限制：V1接受后不可变，绑定scenario/workload/dataset/env/build/result与Human审阅时间，环境/代码/DB/JVM/index/workload/规模变化用新baseline+reason/audit，旧RETIRED历史comparison仍保留，可按env/scenario多基线。仅兼容accepted run可接受，CI/AI不能见慢就换baseline。独立重复全部按policy汇总median/variation，不只取最快；有明确env/infra失败才能排除且审计。原文没有给完整accept版本冲突协议，个人是否采用此独立确认未讨论。
- 证据：12L L1–7839全文已读，并与12J/K/13D及已读共性验证关联；12N、14Q及15Q/R已有证据已关联，性能政策／实验条件和状态适配仍需明确。讨论：未讨论。

### COM-235 比较候选与兼容基线并定位性能退化

用途：判断变化是否可比、是否超出预算或噪声范围，并保留原因。

- V1 来源：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §42–47/149–155/214–243/293–308/322–328/392–410/422–439，L979–1066、L2519–2605、L3391–3771、L4402–4592、L4784–4882、L5911–6133、L6259–6489。
- 原文归属与关联：PerformanceRegressionComparison；COM-234基线、COM-096query计划、COM-222安全诊断。
- 原文性质与限制：V1 compatibility COMPATIBLE/PARTIALLY_COMPATIBLE/INCOMPATIBLE，comparison PASS/WARNING/FAIL/INDET；不兼容INDET非FAIL/PASS，部分兼容哪些指标可比较未完整细化。结合absolute预算、noise/sample/env稳定性而非只百分点；shared CI宽边界，不固定2%或1ms。报告指出scenario/percentile/resource/operation/env、profile overhead，不可比trace/TLS/storage/cache不硬拼。shard p99不能平均，合histogram或逐shard判断；吞吐count只对齐时窗求和。优化前后留证据并保semantic hash/金融/排序/幂等，不自动改生产配置。
- 证据：12L L1–7839全文已读，并与12J/K/13D及已读共性验证关联；12N、14Q及15Q/R已有证据已关联，性能政策／实验条件和状态适配仍需明确。讨论：未讨论。

### COM-236 查看并评估性能证据对发布的影响

用途：让个人看到性能结果的适用环境、缺失信息和实际阻断原因。

- V1 来源：[12L](../../../V1.0/QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md) §182–195/205–213/315–328/344–351/384–386/392–410/440–442/506–514，L2963–3154、L3273–3390、L4674–4882、L5079–5188、L5749–5847、L5911–6133、L6490–6524、L6969–7089。
- 原文归属与关联：PerformanceEvidence/PerformanceGateResult；COM-228QualityEvidence与COM-202RC聚合、COM-169实际投产分别保留。
- 原文性质与限制：V1证据绑定exact source/build/scenario/workload/dataset/env/config及warmup/measurement、metrics/correctness/generator/baseline/report hashes，raw直方图在artifact store、DB refs/summary。Gate PASS/WARNING/FAIL/INDET，correctness最高优先FAIL，missing metric/generator或tooling故障INDET，P0 FAIL与默认INDET阻release，其他按policy。UI展示尾延迟/goodput/errors/resource/baseline/saturation/soak趋势及Not directly comparable，无单一score；12K引用该证据，性能PASS仅tested environment，不承诺production capacity/RTO/SLO或开启Live。旧失败rerun仍保留；latency-only例外沿COM-230，测试规模增长不自动变个人产品规模要求。
- 证据：12L L1–7839全文已读，并与12J/K/13D及已读共性验证关联；12N、14Q及15Q/R已有证据已关联，性能政策／实验条件和状态适配仍需明确。讨论：未讨论。
- 14Q前端运行补核：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §12–16/35–47/218–224/246–255/283–308/331–338/347–348/374–376，L506–584、L817–979、L2892–2987、L3249–3365、L3654–3928、L4146–4247、L4334–4362、L4667–4696。FrontendBundleGate/BrowserCompatibilityGate/FrontendRuntimePerformanceGate各绑定exact build/digest/policy/profile/route/scenario/required matrix、report和baseline，入RC-FRONTEND-QUALITY/RC-PERFORMANCE；建议四态PASS/FAIL/INDET/BLOCKED，与12L含WARNING的perf gate须明确adapter而非直接同enum。required browser缺项目INDET/FAIL不能skipPASS；UI critical冻结或回归阻RC。新digest默认不可直接复用，policy变也重核；approvedexception不伪rawPASS，不等Release/投产/就绪/GoLive许可。正式证据后台持久时可GET三类摘要，不触发build/reload/重跑命令。

## 供应链政策、复现和产物晋级（12N）

### COM-237 维护版本化的依赖来源与供应链政策

用途：让依赖、工具及产物进入发布前有明确的来源、完整性和风险规则。

- V1 来源：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §6–40/95–117/144–165/166–187/237–248，L344–826、L1521–1792、L2137–2445、L2446–2734、L3390–3518。
- 原文归属与关联：SupplyChainPolicyVersion/RepositoryPolicy；COM-223 inventory、COM-225评估。
- 原文性质与限制：V1 DRAFT/ACTIVE/RETIRED，ACTIVE immutable，repository/dependency/vulnerability/license/image/reproducibility/waiver/freshness新版本治理，production Human-only。批准HTTPS Maven/npm/OCI/binary来源，Maven默认禁止SNAPSHOT/LATEST/RELEASE/ranges及浮动plugin，npm单一manager/lock与frozen install、mismatch FAIL；未审git/path/tarball依赖禁止除明确允许policy。release每stage base digest固定，工具download固定version+integrity，运行时不下载可执行依赖，build-only/test/plugin同受治理。无法取依赖不能改随机mirror；校验失败不例外，UNAVAILABLE按政策不假verified。组织mirror只是来源选项，不新增组织管理需求；本轮不引入新工具/仓库。
- 证据：12N L1–4764全文已读，已与14N/12E/K/L/13D及相关保护对应；14O/P/Q及15C/P/R/S已有证据已关联，精确产物／权限／状态差异仍保留。讨论：未讨论。

### COM-238 比较构建复现证据并调查实质差异

用途：确认同一受控输入产生的产物是否相同，保留不能比较和仅语义相同的限制。

- V1 来源：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §41–68/166–187/203–213/249/265–268/278，L827–1184、L2446–2734、L2924–3091、L3519–3546、L3736–3769、L3918–3936。
- 原文归属与关联：ReproducibilityComparison/AcceptReproducibilityEvidence；COM-109构建来源、COM-239晋级。
- 原文性质与限制：V1分别比backend JAR/frontend bundle/OCI，REPRODUCIBLE为字节digest一致；SEMANTICALLY_EQUIVALENT需解释不可避免timestamp/archive metadata差异及规范化业务内容一致，不等任意功能测试通过。DIFFERENT是同输入实质差异须调查且release FAIL，输入/env不兼容INDET；14N VERIFIED_BYTE_IDENTICAL/VERIFIED_FUNCTIONAL_EQUIVALENCE/NOT_VERIFIED等view未完整映射。周期clean空cache复验推荐，不每PR双build、不要求full hermetic/offline/SLSA；明确generated inputs/UTC/locale/archive顺序/cache/工具兼容。AcceptEvidence只建议API，具体权限/状态流程未详，不让AI自动接受baseline；任何语义等价都不替代部署和晋级exact bytes。
- 证据：12N L1–4764全文已读，已与14N/12E/K/L/13D及相关保护对应；14O/P/Q及15C/P/R/S已有证据已关联，精确产物／权限／状态差异仍保留。讨论：未讨论。

### COM-239 将已验证产物按原摘要晋级到指定仓库或环境

用途：让部署取得与验证时相同的字节，并留下可核查的移动记录。

- V1 来源：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §114–130/149–152/202–208/226–236/254–257，L1749–1981、L2204–2275、L2911–3017、L3233–3389、L3609–3664。
- 原文归属与关联：ArtifactPromotion；COM-109artifact、COM-110Release批准、COM-115部署、COM-117回退分别保留。
- 原文性质与限制：V1仅已知ArtifactDescriptor且digest/SBOM/provenance齐、quality/supply gate acceptable、source/target trusted才可copy/reference existing bytes；digest变化FAIL，同artifactDigest+targetRegistry重复是同逻辑结果，不任意push或rebuild。记录source/target环境与registry、actor/time/hash，生产管理Human-only，AI不能promote/publish/sign/deploy，CI可以build/scan/evaluate但不自己批准例外。前后端同digest推进，runtime config另置；若env-specific build-time frontend配置不可避免则新artifact各测治理，不假称same bytes。不同Release批准仍不同治理对象，产物晋级不部署或授Live权；copy失败／并发的完整durable recovery协议未详述。
- 证据：12N L1–4764全文已读，已与14N/12E/K/L/13D及相关保护对应；14O/P/Q及15C/P/R/S已有证据已关联，精确产物／权限／状态差异仍保留。讨论：未讨论。

### COM-240 复核依赖变更计划与直接、间接依赖差异

用途：在升级或降级前看清影响、所需验证及确切变更范围。

- V1 来源：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §107–113/136–143/149–152/193–204/237–248/274–278，L1661–1748、L2036–2136、L2204–2275、L2792–2965、L3390–3518、L3846–3936。
- 原文归属与关联：DependencyUpgradePlan/CompareReleaseDependencies；COM-112change、COM-223inventory、COM-224findings。
- 原文性质与限制：V1 plan有components/from/to/reason/security/breaking/migration/required suites/hash；PATCH/MINOR/MAJOR/SECURITY/TOOLCHAIN/BASE_IMAGE/TRANSITIVE_ONLY都可定位，added/removed/up/down/transitive/license/vuln变化可见，downgrade不静默。major需ChangeRequest与相关完整测试/契约迁移审阅；security可加急但不跳Q0，transitive-only同样SBOM/security/license/tests，适用determinism/performance。AI可草拟建议无merge/publish权，UI/API不直接upgrade改source；变更走代码及release治理，不为每个dependency另立功能。新依赖目的/维护/许可证/替代及build-only风险须明确，个人是否采用独立plan文档待讨论。
- 证据：12N L1–4764全文已读，已与14N/12E/K/L/13D及相关保护对应；14O/P/Q及15C/P/R/S已有证据已关联，精确产物／权限／状态差异仍保留。讨论：未讨论。

### COM-241 重新评估已部署版本对新漏洞的暴露

用途：在漏洞信息变化后查清哪些实际运行版本受到影响。

- V1 来源：[12N](../../../V1.0/QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md) §79–94/188–201/214–236/274–275，L1315–1520、L2735–2910、L3092–3389、L3846–3882。
- 原文归属与关联：HistoricalReleaseReScan/ExposureQuery；COM-224处置发现、COM-223 immutable SBOM、COM-109 deployed inventory。
- 原文性质与限制：V1用deployed digest→SBOM→当前scan→exposure，不需rebuild或改旧SBOM；新scan追加记录scanner/tool/database version/time与finding，历史保留当时和后来已知风险。可按dependency/CVE找affected release/env、runtime exposure/fix/compensation，severity不自动证明可利用或绝对安全；新critical可incident/change/upgrade/rescan，按12D最终SEV及实际规则限制，不从scanner直接改代码/解除guard。10F可要求fresh scan及未过期例外，历史PASS不被重写成从未通过。
- 证据：12N L1–4764全文已读，已与14N/12E/K/L/13D及相关保护对应；14O/P/Q及15C/P/R/S已有证据已关联，精确产物／权限／状态差异仍保留。讨论：未讨论。

## 表单修改与命令观察（14O）

### COM-242 保存中的表单修改与并发冲突复核

用途：避免页面更新、离开或他处修改使未提交内容悄然丢失或覆盖。

- V1 来源：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §142–158/285–296，L2161–2363、L3888–4003。
- 原文归属与关联：共用编辑体验；业务DRAFT仍由原模块持久化，COM-002提交、COM-020视图。
- 原文性质与限制：V1编辑以baseRevision/hash绑定，dirty期间服务端更新保留local fields并提示冲突；409可取current、比较base/current/local、明确放弃draft，不能last-write-wins或自动合并关键配置。非关键notes/preferences只有契约允许才可合并，diff不可含Secret。离开dirty route提醒，浏览器关闭仅有限beforeunload提示，不能保证浏览器崩溃不丢；默认memory draft，真正跨刷新业务draft用后端DRAFT，不自动浏览器持久化。前端syntax validation只辅助，backend domain/governance最终校验，未映射field error放form summary。
- 证据：14O L1–5721全文已读；共用状态与规则归入已有点，14P/Q、14A和15Q已有证据已关联，草稿及UNKNOWN跨刷新限制不扩大保证。讨论：本点未整体审批。关联记录时间：2026-10-22 19:09:14Z；[STR-002](modules/strategy.md#str-002-建立与编辑策略草稿) / r02–r04已确认的未保存提示、输入保护及内存暂存边界按主记录承接；后续关联记录时间：2026-10-22 19:23:38Z；r05保存异常人工恢复已由用户“采用”，共有查询／超时／重试窗口和跨刷新发现缺口仍待收口；其他模块未获批。

### COM-243 查看本次会话命令进度并找回服务端结果

用途：离开原页面后仍能定位已发操作，分清正在观察、未知和实际完成。

- V1 来源：[14O](../../../V1.0/QSP-14O-Frontend-Interaction-State与Realtime-Resilience-Governance-v1.0.md) §74–93/159–172/271–278，L1331–1620、L2364–2548、L3732–3826。
- 原文归属与关联：原文推荐Global Command Activity Drawer；COM-002发起、COM-193重复保护、COM-047审计独立。
- 原文性质与限制：V1推荐session级drawer展示recent command目标/时间/state/ref/request ID与结果入口，memory投影并查后端；不是audit log或长期业务authority。路由离开可由全局drawer接续有界观察，停止poll不取消服务端；刷新可按safe ref恢复或发现backend long workflow，非仅browser pending。§161可选sessionStorage最小安全refs，与§155/374仅无害偏好allowlist存在需明确例外；不能持久化秘密/权威权限或把状态作已成功。无ref且UNKNOWN的跨刷新原key发现方式仍未详，不承诺所有断点自动恢复；可选NotificationCenter沿COM-064，不扩第二套事件库。
- 证据：14O L1–5721全文已读；共用状态与规则归入已有点，14P/Q、14A和15Q已有证据已关联，草稿及UNKNOWN跨刷新限制不扩大保证。讨论：本点未整体审批。关联记录时间：2026-10-22 20:59:41Z；[STR-002](modules/strategy.md#str-002-建立与编辑策略草稿)/r08提出已有策略的服务端结果发现建议。后续关联记录时间：2026-10-22 21:09:59Z；用户已“采用”r08，只承接已登记的保存／新建草稿／克隆／放弃结果入口及原卡限制；后续关联记录时间：2026-10-22 23:47:21Z；r09已由用户“采用”，只承接本策略近期操作的查询窗口／分页与观察预算，不作为全局保留政策或物理清理授权；稳定映射／登记前断点等仍未完成。后续关联记录时间：2026-10-23 01:25:59Z；[STR-005](modules/strategy.md#str-005-冻结草稿为候选版本)/r01提出将已登记冻结结果纳入同一近期操作入口，复用STR-002/r08–r09。后续关联记录时间：2026-10-23 01:48:18Z；用户已“采用”r01，该冻结结果关联获确认，具体绑定／登记与完整故障契约仍未完成。不批准全局命令抽屉、浏览器持久化或其他模块工作流，完整规则留在strategy主记录。

- 后续关联记录时间：2026-10-23 04:07:54Z；用户已“采用”[STR-001/r05](modules/strategy.md#str-001--r05-确认记录)，仅承接策略目录中新建策略／首稿、改名与启用／禁用／归档／恢复的近期查询，以及业务登记与结果可靠对应；沿用STR-002/r08–r09。不把目录入口视为全部断点已恢复，原标识丢失／登记前断点／迟到请求等仍未决。当时STR-002/r10另提出人工核实，未获采用。后续调整（2026-10-23 18:34:31Z）：按DIR-001/r02撤回该独立人工入口；已确认的只读结果查询继续保留，内部故障核对仍待设计／验证，不新增用户审批流程。

## 个人显示偏好（14P）

### COM-244 调整界面主题、密度与时间显示偏好

用途：在不改变业务事实和关键提示的前提下适配个人阅读习惯。

- V1 来源：[14P](../../../V1.0/QSP-14P-Frontend-Design-System-Accessibility与Visualization-Governance-v1.0.md) §16–22/33–35/122–133/238–247/262，L574–652、L786–828、L1866–1997、L3181–3299、L3494–3506。
- 原文归属与关联：共用呈现偏好；COM-017图层、COM-020筛选/列偏好、COM-022精确格式和COM-023可访问性分别主记。
- 原文性质与限制：LIGHT/DARK/SYSTEM仅“如果产品设置支持”；COMFORTABLE/COMPACT亦条件性、默认建议COMPACT but accessible；UTC/LOCAL时区偏好明确未来能力。只改显示，不改变API时间、金融值/单位、后台env或权限，dark不等production、密度不隐藏revision/状态/blocker，主题仍对比可读。i18n-ready并不要求本版全部翻译，不由此新建多语言管理平台。原非目标user-custom CSS/任意配色编辑/主题市场/拖拽dashboard不自动纳入；各偏好是否保留未讨论。
- 证据：14P L1–5926全文已读；14Q、14A及15Q已有证据已关联，当前／未来偏好性质差异保留。讨论：未讨论。

- 14A导航补核：[14A](../../../V1.0/QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md) §101–103/391–394，L1756–1786、L5312–5347。14A允许保存local timezone preference，默认UTC或已配置操作者时区且详情能看exact UTC；02§18也允许本地显示，14P将UTC/LOCAL偏好列未来。可配置程度与默认呈现仍需讨论，不据“未来”删除已记能力；市场边界与业务时钟仍归COM-022/190。

## 浏览器兼容与旧页面恢复（14Q）

### COM-245 识别旧前端页面并安全刷新或恢复资源加载

用途：升级或资源失配时明确当前页面能否继续操作，避免刷新丢掉未知命令。

- V1 来源：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §71–100/199–208/256–266/339–341/368–373，L1237–1610、L2675–2795、L3366–3489、L4248–4284、L4616–4666。
- 原文归属与关联：FrontendCurrencyState/ChunkLoadError；COM-109产物、COM-115发布缓存、COM-192契约、COM-242草稿/243命令观察。
- 原文性质与限制：V1 loaded build与current deployed build明确区分CURRENT/OUTDATED_COMPATIBLE/OUTDATED_RELOAD_RECOMMENDED/INCOMPATIBLE/UNKNOWN，安全discovery可API或version.json、具体选择未定；outdated不自动等incompatible，backend正式major/contract/政策判而非semver猜。旧tab提示reload recommended/required，默认不惊喜自动hardreload；dirty关键form、UNKNOWN/unreconciled命令或未持久研究文字存在时不自动刷新，用户刷新也先查。PENDING有backend ref可再发现才可安全reload，UNKNOWN先查权威结果，reload不取消服务端。ChunkLoadError先判network/version/cache/corruption→version check→safe prompt，不重发POST，reloadAttempt防循环、持续失败明确fatal。HTML/JS marker或asset hash失配禁critical UI且无generic旧app兜底；discovery需后端契约，未解决无ref UNKNOWN跨刷新原key缺口。
- 证据：14Q L1–6156全文已读；14A–Q及15Q工程记录已关联，版本发现契约／支持政策与UNKNOWN恢复限制如实保留。讨论：未讨论。

### COM-246 查看浏览器支持范围与缺失能力的操作限制

用途：说明当前浏览器哪些功能可用、哪些需要更换环境，保留安全的只读查看。

- V1 来源：[14Q](../../../V1.0/QSP-14Q-Frontend-Performance-Bundle与Browser-Compatibility-Governance-v1.0.md) §101–132/218–234/309–333/335–338/374–395，L1611–1971、L2892–3121、L3929–4176、L4196–4247、L4667–4868。
- 原文归属与关联：BrowserSupportPolicy/ClientCapabilityView；COM-192 API兼容、COM-245版本、COM-023设备/a11y、COM-236验证证据独立。
- 原文性质与限制：V1版本化policy建议Tier A Chrome/Edge current+previous stable major、Tier B Firefox同类及supported macOS Safari current+previous，具体版本每release解析记录而非本轮推荐。IE/EdgeHTML/过旧WebView为原不支持，mobile只best-effort读取非critical承诺，个人支持范围未裁决。feature检测优先，UA只支持诊断，SUPPORTED/DEGRADED/UNSUPPORTED/UNKNOWN；缺非关键展示可降级，secure-random/必要SSE/fetch等关键能力缺则影响范围内critical UI禁用且解释，浏览器能力不是身份权限、后台照常校验。crypto.randomUUID需支持policy或getRandomValues安全fallback，禁Math.random幂等key。展示engine/version/features/兼容/blockers/安全只读与allowlisted帮助，无fingerprint或自动升级。required Chromium/Firefox/WebKit关键旅程证据不等真实厂商认证；若声明Safari/实际Edge支持则需相应真实browser smoke，完整政策/实际测试尚未执行。
- 证据：14Q L1–6156全文已读；14A–Q及15Q工程记录已关联，版本发现契约／支持政策与UNKNOWN恢复限制如实保留。讨论：未讨论。

## 本地开发与验证环境（15C）

### COM-247 准备并启动本地开发或验证环境

用途：从干净检出核对工具链并启动隔离依赖，使构建、验证和停止过程可复现。

- V1 来源：[15C](../../../V1.0/QSP-15C-M0-Repository-Bootstrap与Build-Baseline-Execution-Spec-v1.0.md) §87–139/196–205/223–245/289–302/303–337/344–346/360–361，L1561–2280、L3241–3377、L3545–3808、L4279–4399、L4400–4764、L4945–5050、L5399–5680；固定来源沿本稿BASE_SHA。
- 原文归属与关联：M0工程支撑，非新业务模块。配置COM-101、网络／凭据COM-057/186、构建COM-109、正式部署COM-115、隔离验收COM-206/208分别为主记录。
- 原文性质与限制：V1明确开发／测试用途；原固定版本、wrapper、lock及显式依赖镜像提供可复现基础，检测工具缺失后报告，不自动安装或运行远程安装脚本。Compose提供PostgreSQL/Redis，应用可在host运行，按项目隔离名称／端口／volume；示例无真实凭据，默认本地入口，按infra→backend→frontend启动并验证实际健康。普通stop/down保留数据，down -v单独标明删除开发数据，不触及生产资源。Testcontainers测试独立于手工Compose，不能用H2代替数据库语义；验证fail-fast且失败返回非零，不隐藏重试。启动失败清理本次拥有的进程，不能留下孤儿进程／占用端口或删除别人资源。
- 适用边界：health UP／Backend Reachable只是进程／连接事实，不等Live Ready；数据库缺失选择失败或显式降级须记录实际基线，Redis不可成为金融事实权威。CI与local依赖失败可ENV_BLOCKED，NOT RUN不算PASS。源码M0分期和默认禁Live不是DIR-001产品延期；00/01/02补读后只核实本地开发Compose／环境配置／README启动与后端健康基础；个人实际使用的安装／启动入口及具体方式仍属与COM-115的产品讨论，原文没有规定生产一键安装功能，不据此新增建议或执行启动。
- 证据：15C L1–5680全文；仅文档提取，工具链、构建、容器、测试和网络连接均未执行。讨论：未讨论。

- 基线补核：[01](../../../V1.0/QSP-01-后端架构与Spring-Modulith-v1.0.md) §28–29/40–45/59–60，L917–974、L1300–1457、L1751–1797；[02](../../../V1.0/QSP-02-前端架构-v1.0.md) §57–59/79–80，L1649–1714、L2143–2289。Compose有volume/healthcheck及环境注入，production profile仍默认禁Live，Vite proxy不关闭浏览器保护，无API明确不可用，不伪造数据或连接。技术工具链与旧实施任务只作证据，不执行。

## 跨任务对象定位

### COM-248 按准确编号查找并打开业务对象

用途：拿到订单、仓位、事故或发布证据编号后，直接定位相应详情。

- V1 来源：[14A](../../../V1.0/QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md) §90–94/308–309/337/407，L1640–1685、L4178–4203、L4541–4645、L5641–5853；固定来源沿本稿BASE_SHA。
- 原文归属与关联：Operator Console全局entity jump，COM-001导航、COM-020页面筛选与链接、COM-041订单专用查询各保留原用途；领域后端负责对象存在性与可读范围。
- 原文性质与限制：§90为V1可实现的exact ID/known prefix搜索，目标Order/clientOrderId/Position/StrategyVersion/Incident/RC/ValidationRun；§337 Task19及验收项86–87又将搜索与授权列完成要求，原文可选与实施必需措辞差异保留。结果只能是当前可读对象，不能先探测无权对象是否存在；不以显示名字猜ID，不从敏感客户端缓存跨域检索。全量全文搜索、导航个性化/行为追踪与AI控制导航在原文排除/延后清单，不自动纳入或批准取消。具体跨对象backend查询契约没有在14A给出，不能用UI私自拼合同名对象；这是待明确设计，不再标正文未读。
- 证据：14A本次已全文读取并核对既有查询点，非重复的字段或路由编号。讨论：未讨论。
