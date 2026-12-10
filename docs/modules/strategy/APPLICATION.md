# Strategy / APPLICATION — 应用快照、旧份额改绑与固定配置

> P03-MIG-5 正式定向合入：本文件原P02验收及独立审核结论仅适用于原批准基线；本次P03变化按[WORKFLOW](../../06-WORKFLOW.md#p03-human-pass)记录，P03设计阶段已获Human正式验收 `HUMAN_PASS`，固定设计验收基线 `1a2cf311451255a9389472aedd1f15f31aded33e`。原P02批次题注及当时审核/验收说明为历史记录。全部工程NOT_EXECUTED。 P04适用合同及增补已正式合入，P04设计阶段已获Human正式验收HUMAN_PASS，见[P04正式验收记录](../../06-WORKFLOW.md#p04-human-pass)；原P01～P03批准基线保持。

> P02 正式迁移稿（S02 收口） · A-01 方案 A 已获 Human 确认并落实；ST-11～17 编制完成，待独立审核/Human 验收，未开发。正式素材：`201a8e8773e10e83506f9b994025412e6e71b888`；本次收口基线：`20ae25b3e96504ec6cfabb4e1a107ea60565b716`。继承 [CONFIG](CONFIG.md#functions)、R01～R10 相关规则及 P01。

<a id="functions"></a>
## 功能目录

运行路径前缀：`/api/strategy/{symbol}/runs/{purpose}/{businessRunId}`，本文件运行入口仅 REAL/SHADOW。源路径前缀：`/api/strategy/{symbol}`。

| 功能 | Method / 入口 |
| --- | --- |
| [ST-11 查询当前应用](#st-11) | GET `/application`（运行） |
| [ST-12 应用及改绑预览](#st-12) | POST `/application/preview`（运行） |
| [ST-13 确认应用及改绑](#st-13) | POST `/application/confirm`（运行） |
| [ST-14 查询应用快照列表](#st-14) | GET `/snapshots`（源路径） |
| [ST-15 查询快照详情](#st-15) | GET `/snapshots/{snapshotId}`（运行路径） |
| [ST-16 固定配置复制为新策略](#st-16) | ST-15 + ST-03；Backtest 原owner详情 + ST-03 |
| [ST-17 确认事务内固定已保存配置](#st-17) | StrategyConfigApi.fixSavedConfig |

五个本文件 HTTP 入口，不增加独立应用操作回执、快照复制、直接应用历史快照或独立快照删除接口。原应用/控制回执合并使用 ST-24 运行 GET `/operations/{operationId}`，本稿定义应用回执内容及原未知边界，具体共用查询见 [ST-24](CONTROL.md#st-24)。

<a id="common"></a>
### 共用约定

| 项目 | 合同 |
| --- | --- |
| 身份 | symbol 与 RunScope={purpose,businessRunId} 分别核；应用快照仅属准确 REAL/SHADOW 原运行。源策略库按同symbol共用，不以名称、当前活动周期或裸运行ID替代。Backtest 不使用应用快照。 |
| 会话/类型 | 继承 [CONFIG](CONFIG.md#common)、[SYSTEM HTTP][http]：有效同源会话；GET/HEAD 只读；POST 精确 Host/Origin、JSON、CSRF。Id/Revision/Cursor不透明、Decimal/IntegerText/TimeUs无损文本，OperationView/Reason/Page复用。 |
| 权威 | Strategy 管源、应用指针、卖出绑定及追踪/止损/必要状态；Portfolio 管原实际份额、成本、容量及经济事实；Trading 管原订单及交付。Strategy 经 Portfolio/Market 公开能力取得必要事实，不反向查询 Account/Trading/Backtest/Shadow 私表，不设第二账本。 |
| 控制 | 已START的运行必须先经本人明确暂停并可靠封旧正式轮、当前无未完轮，才可应用；合法未启动的原生命周期按原准入，不利用 RUNNING 两轮间隙、双方向关闭或重启待恢复代替暂停。应用不自动恢复、开启方向或清除客观限制。 |
| 资源 | [SYSTEM 资源顺序][source-order]：门外准备实际配置及经济/兼容证据；REAL 相关短操作按共同门、原操作、scope/control、实际必要公开影响资源、末端源/应用/share 稳定全序；模拟不取REAL门、不读真实账户。用户确认、网络、文件、分页及大计算均不持短门或数据库写锁。 |
| 数据 | [DATABASE Strategy][strategy-data] 主定义既有表；不新增快照管理状态机、预览表、跨运行快照去重、全局引用服务、历史配置恢复或H重置平台。 |
| 读取/未知 | GET/HEAD只观察可靠结果，保最后可信值及实际读取时点，未知不填0；每资源一个GET在途、有限预算。原操作观察独立；新会话/刷新/重挂不重提未知命令。 |

所有验收 `NOT_EXECUTED`。S02 A-01 为 R08 应用效果的已确认补充，不新增 R11、运行时状态、接口或表；本次仅编制收口及静态自检，没有真实工程执行。

<a id="snapshot-contract"></a>
### 固定配置及快照通用对象

沿 [CONFIG StrategyConfig](CONFIG.md#strategy-config) 和 [StrategyConfigApi](CONFIG.md#config-api)。FixedConfig={sourceStrategyId,sourceName,sourceRevision,symbol,config,formatVersion,algorithmVersions}；algorithmVersions 是实际 {componentId,algorithmVersion}[] 去重版本对，不能用单值 map 覆盖多版本实例。IND/SIG 技术标识、算法版本及原完整配置固定；展示编号/名称不另作业务主键。固定内容保原实际值，不回读最新源代替。

| 对象 | 字段与含义 |
| --- | --- |
| SnapshotSummary | snapshotId,scope,symbol,sourceStrategyId,sourceName,sourceRevision,sourcePresence:PRESENT/DELETED/UNKNOWN,appliedAt,actualUse:UseView,compatible:Boolean?,compatibilityReasons:Reason[],readAt:TimeUs；必要 sourcePresenceReason?。 |
| SnapshotDetail | SnapshotSummary + {fixedConfig:StrategyConfig,formatVersion,algorithmVersions,applyOperationId,appliedBasis,revisionOrFixedIdentity}。后者使用原不可复用的 snapshotId 作为不透明固定内容身份（同scope/symbol核实际内容）；不是当前源revision或展示版本号。 |
| UseView | 复用 [CONFIG](CONFIG.md#use-view) 的真实已知/未知引用；按该snapshotId 的实际应用/旧份额/原责任及历史关系映射，不能用源级汇总代替快照引用。 |

sourceName/sourceRevision 是实际固定时的历史事实；源改名、删除、同名重建不改快照字段。compatible 是当前程序对原固定内容的支持情况，未知不冒充兼容；不兼容仍可读原内容，不自动换算法版本或回填参数，不一概禁止无关可信旧仓处理。快照仅保存原完整配置一份，实际应用/判断/订单按准确引用关联；仍需独立保存实际量价、经济、控制及正式计算证据。

---

<a id="st-11"></a>
## ST-11 查询当前应用

**P04正式用途补充：** SH实际APPLICATION_PAGE由P readShadowBasis提供真实P成员/事实，S按本scope批读实际快照/绑定，不从S行猜P成员或用页当完整所选；同切面有证才声明，真实ELIGIBLE/INELIGIBLE/UNKNOWN。详见[真实查询](HISTORY.md#simulation-history-query)。

**GET `/application`** — 当前 Portfolio/Shadow 等运行页面读取实际应用及旧份额改绑候选；不启动应用，不自动暂停。

### 请求 / 响应

| 参数 | 约束 |
| --- | --- |
| symbol / purpose / businessRunId | 路径必有；仅准确本 REAL/SHADOW 运行。不得因旧运行不存在而切至现行周期。 |
| cursor?, limit? | 份额有界分页，默认/上限100（共同初值待验），绑定准确scope、实际份额排序/读修订，失效409重新读。REAL内部由本实际入口选择APPLICATION用途并有证映射P原稳定位置；不能接收PF-47浏览器或CONTROL游标，也不承诺跨页固定快照。 |

**ApplicationView**：{scope,symbol,currentSnapshot:SnapshotSummary?,currentSnapshotState:PRESENT/ABSENT/UNKNOWN,control:ControlView,applicationRevision,shares:Page<ShareApplicationView>,restrictions:Reason[],readAt}。ControlView 沿 [原控制合同][control]，S03 为主定义：scope/symbol/lifecycle/mainControl/buyEnabled/sellEnabled/controlGeneration/applicationRevision/executionEpoch/recoveryRequired/restrictions/revision。当前无快照只在原生命周期允许且可证时为空；读故障以限制及明确当前快照状态 UNKNOWN 表达，不能误作待首次应用。

shares页附readEvidence={portfolio,strategy}：分别为本页实际readAt、适用revision?、availability、coverage与reasons，沿原共同元数据/FactPart语义；它们不是全局revision。只有有证共同一致读才能声明同一边界。部分分量缺证仍显示已证成员和各自已知值；页读取整体失败按共同错误合同返回不可读，不构造成功空页，客户端最后可信显示须标非当前。readAt仍为实际返回读取时点，不刷新源事实年龄。

<a id="share-view"></a>
| ShareApplicationView | 字段 / 含义 |
| --- | --- |
| 身份/数量 | shareId,logicalBuyId,quantity:Decimal?,sellSnapshotId?,bindingRevision?；实际完整剩余数量Q来自Portfolio并含尾量，不能用free或可卖量q替代。P原身份保留；S绑定仅真实可信时有值，缺失/不可读不填默认，状态及原因随下列读取分量表达。 |
| baselineEligibility | ELIGIBLE/INELIGIBLE/UNKNOWN；实际基础改绑资格及reasons[]，不是任意目标的最终许可。原P/S必要条件可信且满足ST-12基础准入时可给ELIGIBLE；有证不合格或仅历史可读为INELIGIBLE，必要分量或一致性缺证为UNKNOWN；不能为回避缺接口而在证据齐全时永久UNKNOWN。 |
| manualLock | 实际logicalBuy人工锁及可信性，来自P页对应原logicalBuy；锁定本身不禁止其它条件齐全的合格改绑，不能当作解锁。 |
| tracking / stop及读取分量 | 原trackingEpoch/激活/H/冻结/兼容状态摘要、预定S/计划及触发有效性摘要由S自身可靠状态提供；数量、人工锁及相关责任缺证沿P FactPart转为相应availability/reasons，S状态另给实际availability/reasons。缺S行时保真实P份额及独立已知值，S绑定/H/计划无值且明确UNKNOWN，不补建状态、不生成新值。 |

### 处理及数据

1. 核准确归属、生命周期、有效会话；读 [strategy_runtime][runtime] 原应用指针/控制/实际修订，按同scope读取 [strategy_snapshot][snapshot]，禁止补建缺失指针。允许原合法历史观察；结束、结束未知、恢复限制等如实显示，不授新应用。页面读取不额外要求先暂停，写入准入仍按ST-12/13独立核定。
2. REAL通过原[PortfolioRealLifecycleApi.readRealCycleBasis](../portfolio/LIFECYCLE.md#real-cycle-api)显式displaySelection.use=APPLICATION及PAGE取得[P唯一应用页合同](../portfolio/QUERY.md#real-application-display)的applicationShares；P在本页真实截面批量返回成员、Q、原买入依据/管理归属、人工锁与相关未清买/卖/费用/归属/占用/待应用影响。页成员按PF-47 POSITION及原(logicalBuyId,shareId)稳定排序，不以S状态存在或资格合格性筛选；不先全仓读取再裁页，不用PF-34空选择发现ID，也不假造PF-33正式轮/复核/选择上下文。
3. 以P实际页的每个scope/symbol/shareId批读并关联 [strategy_share_state][share]、实际快照及S状态。缺S行或关系未证不漏真实P成员、不新增行；独立P已知值照显、S必要分量UNKNOWN且基础资格受限。读取实际兼容状态、来源是否仍现存、适用引用；源已删除只标DELETED，当前固定配置独立，来源失败UNKNOWN。不同owner时点/修订可不同，不能证明原必要一致性就不宣称可改绑；不得在分页期间持短门/写锁或等待用户确认。
4. 页面默认不选旧份额；本人按实际可选择项勾选，保跨页明确选中的精确ID；未选页不等于自动选中。分页/源变化不能悄悄丢掉已选身份后提交部分集合。切换目标重新预览；查询不登记草稿、调用私有账户、重建状态或触发正式轮。显示页不生成selectedShareIds或ShareApplicationBasis；ST-12/13只对本人明确集合经原PF-34及独立目标/当前性复核，空选择不扫全仓；基准资格和页面事实均不替代最终确认或写保护。
5. SHADOW原应用/改绑承诺、虚拟scope隔离及原验收保持，实际同形只读接线按[模拟实际查询](HISTORY.md#simulation-history-query)及[Portfolio APPLICATION_PAGE](../portfolio/QUERY.md#simulation-history-query)，不把模拟身份传入REAL方法。原ST-18/19 CONTROL身份展示与CONTROL_SUMMARY零份额读取不因ST-11增读分量而变化。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-11-T01 · V-01/04/13/18 | 两币种、REAL/Shadow同symbol、旧周期、无快照合法边界及源已删；真实REAL应用页与CONTROL用途、原运行观察及已ENDED历史 | 精确原scope、现行固定值、独立控制；无可信值不假造初始化/换周期；GET写入/新判断0；REAL应用页显式APPLICATION，错用途拒，不要求为了看页先暂停；历史不授改绑，SHADOW不落入REAL且原承诺留P04。 |
| ST-11-T02 · V-01/10 / X-02/30 | 原份额锁定、未清卖单、买入未首结、费用/数量未知、H缺证；Q含尾量与free不同、P成员缺S行、各必要条件完整可信的对照 | 有证基础资格及实际原因；锁单独表达，不能据free或H空值猜可切；无隐式改绑/解锁；缺S不漏P成员，已知Q/锁照显，S绑定/H无值且明确UNKNOWN；锁不单独否决其它条件齐全的合格改绑，证据齐全正常路径不永久UNKNOWN。 |
| ST-11-T03 · V-01/18 | 分页、原份额状态变化、跨页选择、DB/owner读取失败；固定101真实份额且一项缺S行，本人未选择，limit100翻页；游标错用途、页间变更及责任超预算 | 准确有界读取及失效处理，保未核状态；不自动加入/删选中份额，不将基准资格当确认许可；稳定可读无并发时100+1且缺S行成员仍可见，禁止全仓裁页；真实失效409重读，正常动态变化不声称跨页完整，失败不返回假空/零或以S行补P；页集合不变成本人选择，确认仍读原完整选择及当前依据。 |

ST-11-T01末尾为P02原分期记录，现行SHADOW应用、固定快照及页面责任见[SH-04](../shadow/CYCLE.md#sh-04)、[SH-10](../shadow/EXECUTION.md#sh-10)及[SH-14～16](../shadow/RESULT.md#sh-14)；原精确scope、用途及查询零业务写断言保持，工程待验。 实际P同形成员读取为 [PortfolioShadowLifecycleApi.readShadowBasis](../portfolio/LIFECYCLE.md#portfolio-shadow-lifecycle) 的 [APPLICATION_PAGE](../portfolio/QUERY.md#simulation-history-query)；不改原ST-11-T01验收行。


---

<a id="st-12"></a>
## ST-12 应用及旧份额改绑预览

**P04正式用途补充：** SH已START按原PAUSED及真实NO_PENDING_PROVEN、待START按原允许；原选中集合/未选保护与P真实依赖、S实际早序及末端源同序，普通页面成员不授确认。

**POST `/application/preview`** — 对本人实际目标及明确选中份额计算影响。预览不持久化、不预占、不发撤单、不应用、不推进 H。实际新应用、无变化及复用现行的唯一判定见 [应用效果](#application-effect)。

<a id="apply-request"></a>
### 请求 / 响应

| ApplyRequest | 类型 / 规则 |
| --- | --- |
| targetType | SOURCE / CURRENT，必填。 |
| strategyId, expectedSourceRevision | SOURCE 时必填；核同symbol准确现存源及原修订；CURRENT 禁传。 |
| selectedShareIds | Id[]，必填，唯一显式集合；空表示不改绑旧份额；不接受 ALL 或服务器静默扩大/剔除。 |

CURRENT 仅表示本次预览读取的**实际现行**快照；没有当前快照则拒。不存在任意旧快照直接应用、回滚或跨运行应用入口。CURRENT 的准确 snapshotId/applicationRevision 进入确认依据，不能确认时改成后来新的现行快照。

| ApplicationPreview | 字段 / 语义 |
| --- | --- |
| scope,symbol,currentSnapshotId?,applicationRevision | 本次准确实际运行/现行应用。 |
| target | {type:SOURCE/CURRENT,fixed:FixedConfig,snapshotId?,selectedSourceRevision?:Revision}；fixed 是拟实际使用的完整固定依据，CURRENT及复用现行时取现行原固定值和ID，需新快照时取实际目标源值、不预分配snapshotId。selectedSourceRevision 在 SOURCE 时必有（等于本次核实的 expectedSourceRevision），CURRENT 不传。SOURCE 另保实际选源名称/修订及原确认依据，复用时明确区分本次源修订和历史 fixed.sourceRevision，不改写既有 fixedConfig。 |
| createSnapshot, confirmable, previewBasis? | 按 [应用效果](#application-effect) 判定 createSnapshot；confirmable 必须全部实际依赖通过，previewBasis 为有界确认依据。 |
| effects | {rebindShareIds,unchangedShareCount?:IntegerText,unchangedShareCountReason?,trackingEffects:TrackingEffect[],stopEffects:StopEffect[],cancelOrders:false,resumeAutomatically:false}；未选保留，已同绑定的合法选中项不重复更新；数量未知明示。 |
| restrictions | Reason[]；逐对象/作用域/目标实际原因；必要即时退出提示为预览信息而非订单。effects.rebindShareIds 是实际需要变更绑定的选中子集；必须另核请求中每个明确选中身份，不能以只包含可切子集规避整体拒绝。 |

TrackingEffect={shareId,kind,oldTrackingEpoch?,oldH?,stageEffect?,basisRef?,reason?,mayExitOnNextLegalRound?}；kind 为本节实际阶段处理（保留/合法转换/新阶段/结束/受限），不建第二状态机。StopEffect={shareId,kind,oldPlanId?,oldTriggerId?,reason?}，表达保留/原计划需重核或失效/关闭及触发失效；预览不分配实际新计划/触发。无证 nextH 不填0，预览阶段不可用的当前价格影响只作准确未知；不得冒称下一轮必退出。 预览的stageEffect按ST-41 KEEP/NEW_STAGE/END/RESTRICTED；旧H仅有证当前或历史诊断，NEW_STAGE不预测H、不分配epoch；原具体兼容DTO等价组织不增方法。

<a id="application-effect"></a>
### 实际新应用与无变化

比较实际固定内容而不是名称、源修订或哈希相等。完整业务配置、格式、实际组件及算法版本按 [CONFIG](CONFIG.md#validation) 的精确结构/数值语义；保原节点结构及实际版本，不能擅自忽略真实参数、启用、权重或布局层次。不使用仅激活子树、显示文本、当前计算结果或自称数学等价代替完整内容。来源身份不同不因参数相等合并。仅比较同scope/symbol的实际现行快照，不扫描全历史找相同 JSON 复用。

| 情况 | 快照 / 绑定结果 |
| --- | --- |
| 本运行尚无实际应用且原生命周期允许首次固定 | 首次可靠固定由原初始化/应用 owner 建立实际初始快照；不靠 GET/预览或额外 START 创建第二生命周期。 |
| SOURCE 同一来源ID、完整业务配置、配置格式及实际算法版本均相同 | 无论源revision是否相同，复用实际现行快照（A-01）；无实际改绑则NO_CHANGE，有明确合格旧份额需改绑则仅改绑、APPLIED。 |
| 不同源ID，即使参数相同 | 实际新应用，创建新不可变快照。 |
| 同源实际业务配置/格式或算法版本有真实差异 | 实际新应用，创建新不可变快照。 |
| X→Y→X 实际应用已可靠发生 | 新建本次X的实际新快照，不复用更早X。 |
| CURRENT 明确选择实际现行快照 | 不创建新快照；仅合法实际改绑或无变化。无现行快照拒绝。 |

<a id="a01-application-effect"></a>
**A-01 — HUMAN_CONFIRMED / 方案 A（S02 应用效果补充，已落实本稿）**

同一源策略身份、完整业务配置、配置格式及算法版本均相同，即使名称、说明或未应用的中间编辑导致源revision变化，再次明确应用仍复用现行快照。无实际改绑则NO_CHANGE；明确选择的合格旧份额需改绑时复用现行快照。原 snapshotId、sourceName、sourceRevision、appliedAt、applyOperationId、appliedBasis 及固定内容均保持原历史事实；快照计数不增加。普通保存不生成快照。不同源身份同参数、实际业务配置/格式/算法版本变化及真实X→Y→X保持新应用历史。

源保存 revision 是实际选源、预览及确认的并发依据，不能因为预期复用现行就省略锁核。SOURCE 必须核本次实际源的存在、准确 ID/symbol、expectedSourceRevision、当前合法性及完整内容，且确认时复核原预览的全部实际依赖。源在预览后再次改名、改说明、编辑恢复或删除，仍使尚未生效的旧 SOURCE 确认失效（重预览或准确拒绝）；不能以配置最终相同跳过。CURRENT 不依赖源继续存在，仍核原现行快照/应用修订和必要资格。可靠原 operation 的同键重送先返回原结果，不因后续源状态重做。

预览的 target.fixed 表示**实际拟使用的固定依据**，复用时必须返回原现行 snapshotId 及其历史 sourceName/sourceRevision；另保本次选源 selectedSourceRevision 与实际选源名称/原确认依据。页面明确区分“当前源名称/修订”和“已应用快照当时名称/修订”；不因新名称覆盖历史或伪造新的应用时点。原源与现行一致且无实际改绑时，仅保存必要原操作回执，不推进应用/绑定/执行代次、不新建快照、应用事件或重新初始化指标、H/止损；原暂停及独立保护仍生效。仅实际改绑时仍执行全部所选份额资格与兼容性复核及原子提交，不影响未选份额，不以A-01为解锁/清H入口。

```text
chooseTarget(current, validatedSource, targetType):
    # 前置：真实scope/symbol、生命周期、确认及原依据均通过
    if targetType == CURRENT:
        require actual current snapshot still matches preview
        return existing(current)
    require validatedSource matches exact selected source id/revision
    if current exists
       and current.sourceStrategyId == validatedSource.sourceStrategyId
       and exactConfigEqual(current.fixedConfig, validatedSource.config)
       and current.formatVersion == validatedSource.formatVersion
       and exactVersionSetEqual(current.algorithmVersions, validatedSource.algorithmVersions):
        return existing(current)   # 源revision不参与应用效果相等判定
    return newApplication(validatedSource)

# 核全选份额；newApplication或实际改绑才APPLIED
# existing且无实际改绑 -> NO_CHANGE；不得跳过原准入/确认
```

<a id="application-eligibility"></a>
### 实际准入、旧份额及原订单保护

先核准确运行生命周期、已START则PAUSED、无活动/未核正式轮、原恢复及实际影响限制；真正的新应用不得借短暂无活动轮、两个方向关或当前行情受限绕暂停。合法初始化/未启动原固定流程保持。应用不是交易新许可，不要求为了显示预览执行外部核查请求；独立于实际应用所需的未清责任不一概阻断所有新源应用。无法隔离实际影响时才保守限制相应操作。

| 份额情况 | 判定 |
| --- | --- |
| 未选中 | 默认维持其原 sellSnapshotId、原H/计划、原请求与责任；不自动补切。 |
| 明确选择且准确存续、原买/卖责任及必要费用/经济/归属已核清、无未清相关占用 | 可进入目标相关兼容性检查；整体确认后才实际切换。 |
| 原买单仍可能成交、迟到Fill/费用/归属未清 | 受影响份额不能改绑；与同logicalBuy原责任准确关联，不因其他独立份额受限连带。 |
| 原有效卖单、未知发送/取消、相关占用/经济未应用 | 整份不合格，不只切可用部分；不能在应用中自动撤单/释放预占或替代旧原责任。 |
| 人工logicalBuy锁 | 若其他条件可证，可以改绑，人工锁和适用冻结原因保持；不解锁、不恢复H行情推进。 |
| 目标TRAILING且原追踪必须兼容而无证 | 实际依赖H的切换受限，保原状态及证据；不清H强行切换。可不选此份额；若符合原受控FIXED路径，按独立完整依据处理。 |
| 已全退出、不可管理、错scope、数量/绑定/必要依据未知 | 不合格或UNKNOWN，不造可改绑份额。 |

选中任一不合格或必要资格未知，整次应用/改绑拒绝，不能新建快照而只改部分份额；本人可以重新预览只选合格份额或空集合。不可用目标不通过“默认继续旧”静默忽略选中项。选中本就绑定目标者亦核明确选择的原资格；有证同绑定无额外状态变化不重复写/不重置H/止损。

<a id="application-basis"></a>
### 需要的实际经济/订单依据

ST-12/13复用原 [PortfolioDecisionInput.readApplicationBasis][economic-input]，实际P公开主定义见[PF-34](../portfolio/DECISION-INPUT.md#pf-34)，并按真实目标需要使用 [Market 固定输入](../market/INPUT.md#freeze)、[价格证据](../market/PRICE.md#price-api)。本功能仅锁核/消费原事实，不复制经济表或读取Trading私表。ST-11 REAL普通页面另经[readRealCycleBasis](../portfolio/LIFECYCLE.md#real-cycle-api)的[APPLICATION有界页及基础事实](../portfolio/QUERY.md#real-application-display)读取真实成员；展示页与本人selectedShareIds及本节ShareApplicationBasis严格分离，不能以页面集合替代选择或确认依据。PF-34仍仅接受实际明确选中集合，空选择不扫全仓，PF-33原三用途不扩展。SHADOW展示接线已由 [Portfolio/LIFECYCLE portfolio-shadow-lifecycle](../portfolio/LIFECYCLE.md#portfolio-shadow-lifecycle)、[Portfolio/QUERY simulation-history-query](../portfolio/QUERY.md#simulation-history-query) 定义，实际readShadowBasis的APPLICATION_PAGE仅读准确虚拟scope，不走REAL分支；以上为文档调用合同，不代表工程已实施。

| 依据 | 必须能表达 |
| --- | --- |
| ShareApplicationBasis | 准确scope/symbol、实际 selectedShareIds（完整集合），各shareId/logicalBuyId、原买入依据、实际剩余量、份额修订、未清买/卖/费用/归属/占用、人工锁及必要资格原因。事实缺失不是无责任；空选择不查询全份额经济以假造影响。 |
| 依赖及当前性 | 适用实际Account/Trading待交与Portfolio事实/经济/影响头、相关原请求及可靠结局证据/占用实际范围、所选份额原binding/状态修订、实际控制/应用/恢复代次；由允许方向公开能力提供可核依据，不反向查私表。 |
| 兼容/计划依据 | 实际ShareEconomicBasis（B/C/Q/q/W、来源/数量/费用/规则及原修订等）、旧新经济定义、原H/激活/峰值/冻结、实际阶段及原责任闭包证据；需要价格时固定实际用途及相关price/qualityRevision、到期。不把图表值、当前P或新源配置当旧证据。 |

Portfolio PF-33/34/37及Trading原事实/订单保护提供实际公开保护/锁核、原事实/费用闭包与真实阶段影响依据，S判断阶段；模拟各自控制/处理栅栏及固定费用模型按 [共同模拟顺序](../trading/SIMULATION.md#simulation-common-order)、[模拟费用保护](../trading/SIMULATION.md#simulation-fee-protection) 及 [BT固定条件](../backtest/TASK.md#fixed-task)、[SH实际处理](../shadow/EXECUTION.md#sh-10)。S02 只定义所需合同及失败边界。确认需要的是本操作实际影响依据，不要求每个无关行情头或其他symbol状态保持不变；若无法证明变化无关，重新预览或限制。模拟只读自身固定条件及原事实，不取真实账户、私有费率或公共BNB。

<a id="tracking-switch"></a>
### 改绑的追踪及止损影响

与 [原TRAILING追踪][trailing]、[R07][r07]、[R05][r05]、[原止损][stop] 一致；实际算法见 [ST-41阶段](TAKE-PROFIT.md#st-41)、[ST-42～45止损](STOP-LOSS.md#st-42)，经济证明沿 [PF-34](../portfolio/DECISION-INPUT.md#pf-34)、[PF-37](../portfolio/DECISION-INPUT.md#pf-37) 及 [完整经济合同](../portfolio/ECONOMICS.md#pf-26)。以下是应用时的调用与状态处理，不是新的 H 算法。

| 原卖出模式 → 目标模式 | 本次状态处理 |
| --- | --- |
| FIXED → FIXED | 无H/activation或trackingEpoch；仅实际绑定/规则变更，原历史保留。 |
| FIXED → TRAILING | 实际合格改绑后新 trackingEpoch，未激活，尚无H；仅生效后的新合法正式观察可激活，不用预览P、旧利润或停机峰值作种子。 |
| TRAILING → 兼容 TRAILING | 已证无实质经济变化且原状态可信，保原epoch/激活/H；改A不取消激活，F/D/r改变可使下一合法轮退出；未激活仍未激活。确证真实实变且原改绑准入、新basis和相关责任可靠时才NEW_STAGE未激活无H；影响/状态未证整体拒或重预览。 |
| TRAILING → TRAILING，兼容未证 | 不为切换清H/补历史/按成本比例机械缩放；保原证据及限制，不能以缺证目标强制变成可执行追踪。 |
| TRAILING → FIXED | 合格受控切换结束原追踪阶段，保原激活/H/必要历史；即使旧H不可恢复，数量、订单、成本及其他实际必要依据均可信时允许此独立合法路径；不自动清人工锁、风险或其他责任。 |

真实阶段依据与处理沿[ST-41](TAKE-PROFIT.md#st-41)。预览只显示实际KEEP/NEW_STAGE/END/RESTRICTED、实际影响、旧H诊断与新阶段未激活，不预测转换H，不分配epoch。取消历史正仿射映射、a/b及H_new，普通参数修改不能重置。实际实变须真实原经济、原前态、相关责任及新basis可信，必要依赖变化重预览；所有所选份额全有全无。原S02 A-01 NO_CHANGE、真实旧买/固定卖出授权、原人工锁、R05 H02实际sellSnapshotId变化及原计划/触发失效保持，不能借新阶段授发撤许可。原exact/适用投影、真实峰值观察、原阶段及必要旧证据安全保留，不为未来转换存完整轨迹。

止损在真实 sellSnapshotId 变化时按 R05 H02 可靠失效原未完成触发，保原实际依据和责任；旧计划对新绑定的适用性失效/需重核，启用时按新实际剩余经济及新快照在后续合法正式轮建立适用计划，关闭则不生成计划。预览不正式建S或触发。未发生实际绑定变化不因应用请求或源名称编辑失效原计划/触发；暂停本身的H02原规则独立。普通BNB市价/已覆盖收费情景变化不改变原固定S，不将H01变成重新定价入口。原已可靠订单仍保原S及原授权。

<a id="preview-basis"></a>
### 预览及确认依据

1. 核安全、准确scope及请求形状；SOURCE 只读 [CONFIG ST-02](CONFIG.md#st-02) 实际源/修订及完整合法配置（当前注册校验），CURRENT 固定实际现行原内容/版本。不能以任意历史快照作为目标；旧源删除时仍可仅改绑实际现行合法快照。
2. 按实际目标和 [新应用判定](#application-effect) 确定创建/复用及明确目的；复用时把本次实际源revision与原目的快照历史修订分别绑定到预览依据。读取原控制、应用、选中实际份额与必要 basis，核全选集合、真实影响、追踪及止损。无关未选份额继续旧绑定。费用/行情暂缺只限实际必要依据；不为所有旧仓预先计算P/H或发单。检查新配置实际适用性不等于交易条件已齐。
3. 在短锁外准备准确有界 previewBasis（服务器不可伪造临时引用或等价验证摘要），绑定有效本人会话/期限、scope/symbol、原request的真实目标及完整选中集合、实际目标内容/版本及源修订、现行快照、控制/应用/执行代次及无活动轮证明、全部实际受影响份额的原状态/绑定/经济/订单/费用/必要价格及兼容依据、真正影响和确认正文。不能只有hash而没有可复核实际依据；不保存持久草稿、预占或确认期间持锁。
4. 全部适用证据满足才 confirmable=true 并给可核依据；必要依赖变化、预览丢失/过期、源修改/删除、绑定/数量/费用/实际责任变化需重新预览与本人确认。实际不合格准确指出对象原因；资源不足不截断选中集合或半确认。页面显示是否新快照、明确改绑/保持的份额、H/止损影响及可能即时退出；不会自动撤单或恢复。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-12-T01 · V-01/04/10 / X-02/30 | RUNNING两轮间隙/双关、暂停未完轮、合法PAUSED及待启动；错scope | 不绕暂停/原轮封闭，准确准入；预览不写快照/运行/资产或真实发撤。 |
| ST-12-T02 · V-01/10 / X-02/30 | S1合格、S2未清，选两者、仅选S1、空选择；手工锁 | 两者整体不可确认，独立选择/空集合不连带，锁中合格可提示改绑且锁保留；不缩量/暗删选中。 |
| ST-12-T03 · V-01/10 / X-02/30 | 同源同revision/配置、不同源同参数、X→Y→X、CURRENT无现行/源已删 | 已确定分支准确决定新快照/复用/拒绝，旧历史不作为任意目标；预览新增快照0。 |
| ST-12-T04 · V-01/10 / X-30 | 同源同完整业务配置/格式/版本，名称或说明改变，或未应用的中间编辑恢复使revision不同；预览后再改名/恢复；另测不同源同参数、格式/版本改变 | A-01：前者createSnapshot=false，target.fixed/snapshotId为现行原历史依据，selectedSourceRevision为本次实际源修订；明确区分名称，预览不写；确认前源修订变化仍旧预览失效。不同源或实际格式/版本变化仍新应用。 |
| ST-12-T05 · V-10 / X-04/30 | FIXED→TRAILING、TRAILING→FIXED、兼容TRAILING改A/F、原锁、H缺证 | 实际阶段/保留/可能即时退出与缺证原因准确；不预先激活、预测H或分配epoch、不解锁；实变须原准入/闭包可信、缺证整体拒或重预览；独立可信固定路径保持。 |
| ST-12-T06 · V-01/04/10 / X-02/30 | 预览过期/丢失、源修订/份额/订单/费用/控制变化、错会话或篡改selectedShareIds | 确认必须重核完整实际依据；不凭摘要hash放行，不建立持久预览表或跨用户锁。 |
| ST-12-T07 · V-10/20 / X-03/26/30 | 需要BNB/报价/历史费等证据，价格/质量到期，独立未选份额缺证 | 只核实际依赖；未证兼容/影响不猜值、不套图表价、不过期；不全局阻断独立可证目标。 |

---

<a id="st-13"></a>
## ST-13 确认应用及旧份额改绑

**P04正式用途补充：** SH实际应用确认先同P早序再S，核真实原资格/阶段/epoch及所选P经济、末端源/快照/绑定，原NO_CHANGE及J04/R05/R09、未清/未选保护不减；ENDING/SEALED及删除封闭拒新写。

**POST `/application/confirm`** — 原明确预览后本人确认一次，可靠原子保存实际新应用或仅改绑，不自动恢复、不向交易所发撤改。按已确认 [A-01](#a01-application-effect) 判定新应用与复用；无实际改绑时可靠NO_CHANGE。

| 请求 / 响应 | 合同 |
| --- | --- |
| ConfirmApplication | 原 [ApplyRequest](#apply-request) + operationId:Id + previewBasis，均按适用必填；准确scope/symbol路径不变。 |
| ApplicationResult | {previousSnapshotId?,currentSnapshotId,applicationRevision,reboundShareIds:Id[],mainControl,resumed:false}；表示本次原可靠结果，不代表当前时刻仍是该应用/控制。 |
| OperationView | 共同原回执：target=APPLICATION_CONFIRM及准确作用域，data:ApplicationResult（可靠应用或无变化），原revision/reasons/resultKnown；APPLIED/NO_CHANGE/REJECTED/PENDING/RESULT_UNKNOWN，202待核。 |

合成请求（选中范围明确，不携带由浏览器伪造的快照正文、H或价格）：

```json
{
  "targetType":"SOURCE",
  "strategyId":"strategy-2",
  "expectedSourceRevision":"8",
  "selectedShareIds":["share-1"],
  "operationId":"apply-op-1",
  "previewBasis":"actual-preview-basis-example"
}
```

<a id="application-transaction"></a>
### 可靠确认顺序及原子事务

| 顺序 | 必须执行 |
| --- | --- |
| 1. 原操作 | 核访问、原scope/symbol/动作、operationId及实际原内容。已有可靠同键原结果优先返回（即使源后来删除、预览过期、控制/快照变化）；异内容409，原未知查原身份、不新操作。 |
| 2. 门外准备 | 核原previewBasis/本人确认、实际完整源/当前固定目标、全选份额及必要经济、兼容与计划影响。复用现行时仍准备本次所选真实源及其修订、原固定目的身份和完整影响；不把历史sourceRevision当本次expectedSourceRevision。解析、必要公开证据读取及较大计算均门外完成。 |
| 3. 当前性 | 按 [共同全序][source-order]：REAL取统一短门，模拟按本scope等价本地保护；原操作→scope/control→实际必要原影响资源（经允许方向公开能力）→末端准确源、应用、选中份额/绑定及必要固定内容资源稳定排序。短门内采用有界资源取得/核验；需等待原长事务或不确定资源时退出短门，在适当原保护下等待旧事务结束，重取必要全序并以新READ COMMITTED核原操作、生命周期/PAUSED、可靠无活动轮及原控制/执行代次，不在REAL门内长等待。资源集合改变退出重取。 |
| 4. 原源及影响 | SOURCE 通过 [ST-17](#st-17) 同一事务锁核本次实际选源修订/内容、当前注册合法性（包括预计复用时）；CURRENT核实际现行原身份及合法配置。重新按 [应用效果](#application-effect) 核原拟新建/复用及目的快照，与原确认一致；不以当前业务配置相同放过变化的expectedSourceRevision。逐项复核原预览的实际影响、全选资格、经济/订单/费用/绑定/必要价格及H兼容依据；必要价格自然到期也拒用旧证据。不查私表、不在门内联网或大计算。任一已确认影响实质变化409重预览；实际明确不合格拒，整次不部分生效。 |
| 5. 业务效果 | 按 [应用效果](#application-effect)：若新应用，INSERT本次独立不可变快照、更新当前指针；若只改绑现行，直接引用原实际快照，实际改绑为APPLIED；复用现行且无实际改绑，可靠NO_CHANGE，仅必要原回执，原指针、应用时间/代次及历史来源不变。仅更新本人明确选中且实际需改绑的合法份额、必要H/止损状态及原旧资格栅栏。 |
| 6. 可靠提交 | 新快照（必要）、指针/应用修订、选中绑定及状态、必要关键事件、原operation回执同一短本地事务。COMMIT可靠后发布实际头/只读结果；未证成功不得先切内存状态。提交未知沿原范围待核，不自动恢复。 |

不得在源锁后反向取得共同门或运行前序资源。对实际影响依据的验证使用相应owner可靠公开保护/当前头及事务参与，不让 Strategy 自行实现跨owner资源协调器。原已保存的实际快照不依赖源继续存在；源删除先成立则新 SOURCE 依据不成立，原预览失效；新应用先可靠成立则源删除不改该快照。只读预览结果不享有先成立的权利。

<a id="binding-state"></a>
### 数据及资格更新

| 对象 | 本事务真实效果 |
| --- | --- |
| [strategy_config][config-table] | 仅SOURCE锁核准确ID/symbol/revision，读取固定内容，不改源。 |
| [strategy_snapshot][snapshot] | 实际新应用才插入 snapshot_id/purpose/business_run_id/symbol/source_strategy_id/source_name/source_revision/fixed_config/format_version/algorithm_versions/apply_operation_id/applied_at/applied_basis；同scope原应用操作至多一次实际新快照，不按JSON与历史去重。 |
| [strategy_runtime][runtime] | 核原scope/current_snapshot_id/control_generation/application_revision/execution_epoch/可信进度及pending_round/closed_boundary等；实际新应用更新指针，实际应用/改绑推进相应 application_revision 及必要旧资格栅栏、可信revision。NO_CHANGE 不推进应用、绑定或执行代次；不改主控制/双开关、调度频率或恢复资格，不凭切版关闭原未知。 |
| [strategy_share_state][share] | 只锁核并更新实际选中需切换share的 sell_snapshot_id、binding_revision、revision、必要tracking_epoch/activated/peak_h/peak_basis/observation/activation/freeze_reasons/实际阶段basis及生效边界/stop_plan及trigger相关字段和state_reason。真实旧值及必要原阶段/原回执依据留存；当前绑定单值，不建数组/拆分份额；原buySnapshot不改。 |
| [strategy_calc_state][calc-state] | 不因应用一律清空或复用旧递推；新配置只使用原R04准确兼容状态，实际不兼容的按真实输入序列/版本/合法起点/计算代次限制或合法重建。正式计算及可靠提交由BUY/EVALUATION定义，不在应用预览补算或启动正式轮。 |
| [strategy_key_event][key-event] | 仅必要真实应用/改绑、真实阶段建立/结束及止损失效等关键变化的实际依据；保旧新身份、实际原因/证明及原操作，不保存普通无动作轮或全部历史P/H。 |
| [strategy_operation][operation-table] | operation_id、symbol、scope、target、expected_revision（准确源/控制/应用及必要确认修订）、content_identity及原可靠 receipt；与真实效果同事务；NO_CHANGE保存必要原回执，不造空快照/空绑定。 |
| Portfolio/Trading原事实 | 经公开能力锁核实际依赖，不直接写数量/成本、订单/Fill/费用、预占或资金；既成事实及原经济应用继续。 |

可靠改变应用/绑定后，新候选必须使用实际当前应用（新买入）或对应份额当前卖出快照（退出），以及原控制、适用应用/绑定及实际依赖修订；旧未接纳候选按适用原资格失效，不能把原 Candidate 改绑到新快照。已T-ACCEPT的原请求/量价/快照及预占保持固定；未越发送H时仍按原控制/资格独立复核，确定未发及封旧路径后才由原owner处理未用责任。已越发送H或可靠建立的旧订单保原责任，不因应用撤回、自动撤改、重领Claim/Permit或重复发送。策略峰值H、实际发送H及Portfolio净值高点H_nav 分离。未选份额的卖出快照及原H不因新当前应用改变；原暂停所导致的触发/候选保护仍独立有效。

<a id="late-fill"></a>
### 迟到买入、部分成交及原身份

| 情况 | 原规则 |
| --- | --- |
| 新应用前原买入请求或订单在新应用后到账 | 每个logicalBuyId的原buySnapshotId终身固定。新到账份额初始sellSnapshotId取原买入快照，不按到账时当前应用选择。 |
| 同一原逻辑买入后续实际Fill | 仍属同logicalBuy；经济归属可信、原份额尚未建立trackingEpoch且未开始卖出时才可按原条件归并，不能为省行覆盖已经追踪的状态。 |
| 已建立trackingEpoch（含未激活）或已开始卖出后必要到账 | 独立新份额、原真实买入依据、独立追踪及计划，不继承旧H、不改变旧独立份额实际买入来源W；不重复首次成交次数或容量。 |
| 原卖单partial | 未可靠终结及实际占用/费用/经济未清时整份不可改绑，原单量价及快照不变。可靠结束后余份额仍旧绑定，本人另行明确切换；原历史卖单各保存实际卖出快照。 |

例：v1买入0.05，已按合法改绑v2卖出0.02且可靠结束，再明确改绑v3卖剩余0.03。原buySnapshot始终v1，原卖单分别固定v2/v3；不建立“当前卖出快照列表”。若原买单尚可能成交或未清，受影响份额不具备上述改绑资格。实际份额/成本/订单关联、迟到Fill原根与数量结转由 [Trading/FACTS tr-04](../trading/FACTS.md#tr-04)、[Portfolio/ECONOMICS share-allocation-work](../portfolio/ECONOMICS.md#share-allocation-work)、[Portfolio/POSITION pf-14](../portfolio/POSITION.md#pf-14) 权威owner在其可靠事实处理时完成；Strategy按实际合法份额建立/读取绑定，不以应用动作人为拆仓、不创造第二经济事实。新到账也不能在应用事务/同一新买正式轮虚构自动退出。

<a id="application-recovery"></a>
### 原回执、未知及页面

沿 [CONFIG 原操作](CONFIG.md#operation-recovery) 与 [SYSTEM 原操作恢复][operation-recovery]，应用原回执为运行scope的原operation。可靠同键重送返回本次原 ApplicationResult，不以后来的指针或状态伪造原结果；跨scope/动作不混查。与 S03/ST-24 共用运行回执 GET，不另加 /application/operations；GET只读已有实际回执/核查状态。

任一写失败且可证未提交，整次无实际效果（原已发生的独立外部事实另由原owner处理）；可靠成功必须原子完整、恰一次。COMMIT/ACK未知，禁止后续依赖新动作及未经核验的恢复，保原操作、scope/影响资源及原可能责任；按原写相同排他等待旧事务结束，用新 READ COMMITTED 核完整原结果、实际快照/指针/绑定/关键依据/回执。查无只有可靠封闭全部旧迟到路径且证明原未生效才可给可靠拒绝/合法重准入；普通SELECT/404/超时/旧行或后续来源删除不够。未知不换键、不新造快照、不删旧依据、不全局停其他独立可信业务。原真实订单、经济应用继续按其真实责任核。

页面：明确选择→预览→本人确认→提交中→可靠成功/拒绝/待核。预览实质变化重预览；未知仅查原operation，保选择及最后可信状态。可靠成功重读当前应用和份额，保持原暂停/未启动控制，后续恢复另走原 S03 本人确认。通知或刷新不自动恢复、不重新提交。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-13-T01 · V-01/10 / X-02/30 | 连续源保存、初始应用、同原operation重送、同源同revision配置无变化、不同源同参数、X→Y→X | 保存/重复/无变化无新快照；实际新应用独立新快照，X→Y→X保历史；NO_CHANGE不推进代次，不按旧JSON去重。 |
| ST-13-T02 · V-01/10 / X-02/30 | CURRENT仅改绑S1，S2未选；同源同完整业务配置/格式/版本但源revision因名称/说明或未应用编辑恢复而变化：分别空选、选已同绑定、选需改绑的合格S1、混选不合格S2；同键重送及源预览后变更 | CURRENT及SOURCE同配置分支均复用现行。空选/合格已同绑定无实际改绑为NO_CHANGE，仅原回执，快照/应用代次/H/止损变更0；需改绑的合格S1才APPLIED，原目的快照、历史名称/修订/应用时点及快照数不变，S2未选不动；混选整体拒绝；源修订变化重预览，可靠同键返回原结果。 |
| ST-13-T03 · V-01/04/10 / X-02/30 | RUN瞬时空闲、未完轮、选中未清或资格未知、预览后源/费用/数量/实际控制变化 | 整体拒/重新预览，快照/指针/绑定及H变化0；不半切、暗剔除或自动暂停。 |
| ST-13-T04 · V-01/10 / X-02/30 | v1买0.05，v2卖0.02终结后v3余0.03；旧买迟到、trackingEpoch已建立未激活、卖出后到账 | 原买入终身v1，每单固定各自v2/v3；原买迟到初始v1；合法归并/独立新份额准确，不继承H或重复首次数/容量，不为快照拆仓。 |
| ST-13-T05 · V-01/10 / X-04/30 | 锁中改绑、FIXED→TRAILING、TRAILING→FIXED、兼容改A；C400/H16卖半或成本1003→1005/H20 | 锁保留，新阶段未激活；实际经济实变且新basis/相关责任可信才新阶段未激活无H，不算H8/H18；无实变接续，缺证保限制；保原依据，不自动强制切换。 |
| ST-13-T06 · V-04/05/10 / X-02/03/30 | 改绑与候选、T-ACCEPT/发送H、已挂单、暂停竞争；旧触发/计划和固定S | 原资格复核，已发生责任不改/不撤；真实绑定变化原触发失效，新计划须合法轮，普通BNB变化不追价；未选绑定保持。 |
| ST-13-T07 · V-01/04/19 / X-02 | 真实PG逐注入snapshot INSERT/runtime/share_state/key_event/receipt写失败、COMMIT ACK丢 | 已证未提交全无效果，可靠成功全有一次；未知不提前发布、不自动恢复，不新键。 |
| ST-13-T08 · V-01/15/18/19 | 源删除/保存与确认两种顺序、重送原操作、结果未知/迟到路径、原快照后清理 | 同源资源竞争，固定先保原、删除先拒新；原已知回执独立，未知原排他/新RC/可靠封闭，不据404推无效果。 |
| ST-13-T09 · V-01/04/13/18 / F05-N07 | 多窗口、REAL/Shadow独立、旧运行页面、共同源应用、会话重配/SSE | 准确scope隔离、本人确认及可靠结果；模拟无真实门/私有调用；显示恢复不恢复应用/交易。 |

---

<a id="initial-share-binding"></a>
### ST-13 附属｜可靠新份额自动初绑（P06-F01）

在原 StrategyApplicationApi 增补 initializeShareBinding(ShareBindingCommand) → ShareBindingReceipt，仅真实TR-04后端事实接续使用，不是本人应用confirm，不新增HTTP、ST编号、任意编辑或恢复入口。原T-ECON必须先可靠成立新share；不在经济提交中预写S状态，不令P调用S，不从GET、当前应用、缺行或新轮临时补建。

| 类型 | 合同 |
| --- | --- |
| ShareBindingKey | (scope,shareId,creationAllocationRef)；真实P首次建立分配身份，固定logicalBuy、symbol、原买入依据；后继费用/数量修订、重复交付及worker代次不生成新初绑键。原规范内容同键不可变，异内容冲突。 |
| ShareBindingCommand | 原键、准确T原交付/根/依赖、可靠P创建回执及原分配、门外取得的P当前创建与阶段经济依据、固定原buySnapshot或BT fixedConfig、适用实际原生命周期/早序资源及原执行栅栏；必须是同一真实T外层短事务，不接受客户端自报或伪造本人操作。 |
| ShareBindingReceipt | 原键、原实际规范内容/引用、可靠初始绑定及适用阶段效果/原关键事件、实际生效边界及原修订；CREATED / ALREADY_CREATED / PENDING_EVIDENCE / CONFLICT / RESULT_UNKNOWN；原已成结果与当前绑定分开，封闭后的只读原回执及确证不适用由实际原终结证据表达，不冒称已初绑。 |

1. T从[PF-03](../portfolio/ECONOMICS.md#share-allocation-work)已可靠回执取得准确新建而非归并的原创建身份，门外固定实际原买入配置及当前P必要经济/归属、真实阶段basis和原状态/历史依据；S只读实际固定原配置，不从最新源或运行应用取替代值。确证原初绑已成优先返回历史效果，不重做计算。没有足够证据不得造可信状态；已可靠资产不撤回。
2. 原接续独立于T-ECON及经济ACK。T按SYSTEM原全序取得原交付/初绑稳定排他、适用P早序/S scope/control、A/T前序及P资本、实际末端资源全序；S早序以[ST-19 CHECK_LOCKED](CONTROL.md#share-management-evidence)实际取得。P在本事务通过readShareAllocationWork(CHECK_LOCKED)锁核真实创建关系、当前归属/生命周期及准备所需经济依据；S在全部真实必要资源已按序保护后验证同事务P权威结果、原固定配置及本S稳定share键/原历史，不能后序补锁、持锁等待外部I/O或大计算。空键排他须实际成立，等待旧事务后另发新RC。变化退出重备，不因T自报已锁或旧回执而通过。
3. 首次可靠初始化仅对真实仍适用管理的新share：按原买入依据固定唯一初始卖出绑定；BT只用固定子运行配置，不造应用快照。FIXED不建epoch/H；TRAILING仅必要完整阶段basis有证时同事务建立新epoch、未激活且无H，初始真实阶段生效边界不冒充原成交时刻或正式轮观察。适用basis未证保原待接续/限制，禁止猜阶段或以当前应用补齐。原人工锁/占用及其他客观保护不解除；初绑不改变原控制/应用代次、经济、容量、订单或原首次成交次数，不生成止损触发、H观察、Candidate；必要计划仍按ST-42合法路径。
4. S初始绑定、适用阶段、原initialBindingRef、实际管理历史头及必要初绑关键事件/可靠原结果在同一短事务全有全无；无独立COMMIT/REQUIRES_NEW。T只在外层可靠提交后按该准确S结果确认本次接续，T的交付接续知识不是S权威。原已成键在S状态后来合法改绑/结束时仍返回原真实历史结果，不覆盖现行；同键异规范内容或无证既有状态拒绝，不能补半状态。未知沿原初绑键/真实排他、新RC查完整S原结果及T原接续；查无须可靠封闭旧执行者及旧写路径后才可同键续办，封闭未知不推进。旧worker不能凭新代次重领或换键。
5. 普通暂停/关方向/重启不阻合法既成事实的必要初绑接续，也不授权新观察/新交易。已可靠结束或永久封闭后不新增S绑定/阶段；按原END/FINAL_SEAL真实封闭和实际保留证据收口尚未适用的管理效果，旧REAL事实继续公共经济而不复活旧仓。正常结束/异常四条件及删除门槛不得被初绑状态字样替代。见[TR-04](../trading/FACTS.md#share-handoff)。

<a id="st-14"></a>
## ST-14 查询应用快照列表

**GET `/api/strategy/{symbol}/snapshots`** — 当前交易对“应用快照”独立只读区域；包括源策略已删除的现存快照，按所属运行分组，不纳入Backtest固定配置。

| 参数 | 类型 / 规则 |
| --- | --- |
| purpose? | REAL/SHADOW；无值两类均查；BACKTEST不作为快照用途。 |
| businessRunId? | 若指定必须同时有准确 purpose，核原scope/symbol；不接受裸运行ID。 |
| sourceStrategyId? | 原历史来源稳定ID，允许源已经删除；按真实snapshot来源匹配。 |
| sourceName? | 原快照保存的当时名称，按 [CONFIG 名称确定性口径](CONFIG.md#name-key) 的有限查询；不据最新源名合并历史。 |
| cursor?,limit? | 有界分页（共同初值100）；绑定真实symbol、过滤、稳定排序及读修订，失效重读。 |

响应 Page<SnapshotSummary>；按实际(scope、appliedAt、snapshotId)稳定分组/排序，可用 purpose/businessRunId 稳定排序后组内 appliedAt 倒序、snapshotId消歧（C类候选）；组跨页时前端按准确scope接续，不把本页条数当历史总数。轻量版本显示标识可从可靠原应用顺序/实际数据派生，不作业务主键或另建全局快照序列。若无法证实序号，只显示原实际身份/时间。

**数据及处理：** SELECT [strategy_snapshot][snapshot] 准确 symbol 及实际筛选；按(sourceStrategyId,symbol)查询历史来源，不要求当前 source 行存在、不内连接过滤被删源；运行相关状态/当前应用及份额绑定来自本模块实际可靠关联，外部真实原责任沿允许方向或所属页面公开组合。已删除/结束/历史使用不等于快照独立状态机。snapshotCount 用 [CONFIG ST-01](CONFIG.md#st-01) 的实际现存统计，不另维护累计应用数。sourcePresence 按可证原ID及symbol核（不存在且可靠才DELETED），读取失败UNKNOWN；同名新ID不替代原源。列表/计数/状态读取失败保明确实际范围及限制，不触发恢复写或重建已清理历史。

**留存：** 当前REAL周期的快照即使没有交易，也按所属运行保留；源删除、暂停、重启、策略切换不独删。REAL可靠结束后的独立安全清理按 [R01/R10][real-end] 原规则，保冻结摘要及实际仍需责任，不将旧快照用作继续策略计算；Shadow及Backtest不套REAL删除例外；Shadow专属快照随符合P04-A01安全条件的完整历史周期实际删除，Backtest不建应用快照。可靠结束本身不删，源及已独立复制新策略不受影响。无独立快照删除、过期、归档、引用GC或恢复接口。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-14-T01 · V-01/13/15/18 | purpose/run/sourceId/原name过滤，源改名/删除、同名重建、不同symbol | 分组按准确scope及原ID，历史名称/配置保留；不混同名来源、错归属拒；GET写0。 |
| ST-14-T02 · V-01/18 | 有界分页跨组、现存快照2及回测配置3、原引用部分未知/读取失败 | 实际快照计数2不含BT，组跨页准确，未知不报0；不建立累计状态或虚假完整页。 |
| ST-14-T03 · V-01/13/15/17 | REAL当前周期未交易快照、源删、正常重启、已结束安全清理；Shadow结束/BT结果 | 未清理范围保实际历史；REAL仅独立获准安全清理，其他用途不自动删；已清理对象不可恢复。 |

---

<a id="st-15"></a>
## ST-15 查询应用快照详情

**GET `/snapshots/{snapshotId}`**（准确运行前缀） — 从应用快照区、Portfolio持仓、Trading原订单、Shadow运行等页面打开原固定依据。仅返回准确所属 REAL/SHADOW 已保留快照。

| 请求 / 响应 | 合同 |
| --- | --- |
| 请求 | symbol、purpose、businessRunId、snapshotId 路径必填；核原归属，不以当前应用替代原ID。 |
| 响应 | [SnapshotDetail](#snapshot-contract)：原完整fixedConfig、格式与版本对、原sourceId/name/revision、实际应用时间/依据、兼容性及实际使用/来源状态；revisionOrFixedIdentity 为原snapshotId不透明固定身份。 |

处理：可靠只读 SELECT 原snapshot行，以准确scope/symbol/snapshotId 检查原归属；原来源存在性及实际用途按 ST-14，原配置失去支持则保持原内容/版本及准确原因，不静默迁移、伪造可运行或按最新组件重算。源已删除不阻断独立原详情；真正按原生命周期清理后的详情返回404/实际不可取，不能从原回执/hash/同名策略重建。若事实缺证，限制相应字段，保已证独立内容。复用 CONFIG 只读展示，不提供编辑、删除、直接应用历史快照入口；可从仍有权读取的实际固定内容复制（ST-16）。

订单可通过可靠原意图、请求或实际关联取得当时买入/卖出快照，P03核实际身份字段及原根；不强制每张订单重复保存完整配置，不伪造人工订单自动快照。Backtest详情由其owner返回本子运行实际固定配置，不调用本快照入口。运行原候选/交易依据仍需真实行情/指标/费用/经济/保护等实际证据，快照只证明固定规则。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-15-T01 · V-01/10/13/18 | 原source改名/删除、同名重建、历史应用非现行、来自原订单/持仓详情 | 精确原snapshotId及固定名称/配置/版本；不回读当前源或现行绑定替代；只读无写。 |
| ST-15-T02 · V-01/13/15/17 | 错purpose/run/symbol、原快照已清理、原组件不支持/读故障 | 拒跨scope；已清理不可取，旧不兼容保原证据/原因，不伪造恢复或新许可。 |

---

<a id="st-16"></a>
## ST-16 从固定配置复制为新策略

**复用 ST-15 原详情 + [CONFIG ST-03](CONFIG.md#st-03)** — 保留从仍存在的同symbol应用快照或Backtest固定配置复制的原功能，不新增复制HTTP、历史版本回滚或直接应用入口。

| 来源 | 本次复制合同 |
| --- | --- |
| REAL / Shadow 应用快照 | 读取 ST-15 原完整配置、scope、snapshotId 及 revisionOrFixedIdentity；预填独立本地编辑表单，最终create带 [CONFIG CopySource](CONFIG.md#copy-source)={kind:SNAPSHOT,purpose,businessRunId,snapshotId,revisionOrFixedIdentity}，同symbol严格核归属。 |
| Backtest 固定配置 | 由Backtest owner准确原子运行/结果详情提供原固定内容，页面预填普通create；准确原详情、同symbol边界及留存可用性按 [BT-25](../backtest/RESULT.md#bt-25)；不让Strategy反向查询Backtest、虚构原接口或把Backtest ID作为可越权复制来源。 |

复制仅实际完整业务配置及版本、独立参数/节点；本人可改名称和参数，当前权威校验通过后新源新ID。同名冲突拒，不自动后缀；原旧组件不支持时提示实际原因，允许本人修改后正常创建，不静默迁移。原源已删除不影响仍存在的独立快照复制；原固定内容已清理不提供恢复。SNAPSHOT 明确复制与原清理在最终create事务中使用同一准确原快照资源、稳定末端资源序，核仍存在/原身份和内容；不持后序锁反取所属运行资源。清理先成立则拒未成立复制，已可靠创建新源则其独立存在；不自动去掉原CopySource重试。原生命周期清理设计见 [Portfolio/LIFECYCLE pf-45](../portfolio/LIFECYCLE.md#pf-45)、[02-SYSTEM simulation-history-deletion](../../02-SYSTEM.md#simulation-history-deletion)，完整物理证明仍待工程。

新源不继承原运行、订单、资金、H、持仓、计数、历史、检查点、授权或持续来源关系，不生成快照、不自动应用。Backtest使用原设置新建是独立新任务：原固定配置/公共条件预填及核对，原源若仍准确适用可正常选择，源改删时先从现存固定内容普通创建新策略，再由原任务预览确认。不能用最新源冒充原参数，不能重用原任务结果或在原任务内重试。新运行的适用性/精确复现限制仍按 [固定任务](../backtest/TASK.md#fixed-task) 及 [BT-24复现冲突](../backtest/RESULT.md#bt-24)，不因复制成功获得许可。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-16-T01 · V-01/13/15 | 源已删但同symbol快照仍存、旧不兼容参数、合法修正/名称冲突、错symbol | 只复制实际完整配置，合法新源新ID；原固定不变，非法拒、不静默升级、不继承运行。 |
| ST-16-T02 · V-01/15/17 | 复制预填后原快照清理、创建先成功或清理先行；原create ACK丢 | 同原固定身份资源竞争；清理先拒未成立复制，新源先成立独立；原回执防重，不复活已清理内容。 |
| ST-16-T03 · V-01/12/13 | Backtest已改删原源、现存固定配置、原设置新建；跨币种及已清理来源 | 原owner准确固定内容，普通create严格校验；不反向依赖、不复用运行/状态，P04保实际固定/清理及复现验证。 |

---

<a id="st-17"></a>
## ST-17 确认事务内固定准确已保存配置

**P04正式用途补充：** BT-12原task登记同事务固定各合法源完整配置，BT无快照；SH-04真实CREATE在P/S早序和必要资本保护后末端源锁内核原全文/修订并建立唯一初始快照。原同键/源改删保护不变。

**StrategyConfigApi.fixSavedConfig(Symbol symbol, StrategyId id, Revision expected) → FixedConfig** — 复用 [CONFIG 公开接口](CONFIG.md#config-api)；仅在实际获准原应用/初始化/任务创建可靠事务中取得原合法配置。不是新的HTTP、独立保存/确认动作或源版本生成接口。

<a id="fixed-source"></a>
### 输入、输出及原事务

| 项目 | 合同 |
| --- | --- |
| 输入 | 准确symbol、现存原StrategyId、expectedRevision；调用者是允许方向的原业务owner，已有实际确认及同库原事务/原操作保护，不由浏览器直接调用。 |
| 输出 | [FixedConfig](#snapshot-contract) 的不可变实际完整业务配置、原sourceStrategyId/sourceName/sourceRevision/symbol及实际格式与组件版本对；内容真实且可独立保存，不是“最新源”句柄。 |
| 失败 | 原源已删除、错symbol、修订/确认变化、实际当前合法性/版本无法证实、事务/资源不可信，按实际Reason/冲突拒绝；调用方不得继续提交缺配置或换源。 |

1. 原owner在短锁外预读源及校验合法性，准备实际本人确认的目标、版本及适用影响；预览只准备，不固定任务/快照。进入可靠确认事务时已有共同原操作和适用真实资源；不先持源锁获取前序资源。
2. 在该事务内取准确源资源排他（与CONFIG save/delete/复制源相同），多源固定按稳定原源ID顺序取得全体所需集合，任一变化退出重核。锁核原ID、symbol、expectedRevision、完整配置及当前实际格式/注册合法性；门外大验证结果只在能证明相同实际内容和版本/依赖时复用。不在真实短门内遍历不受控大配置/大计算，必要失败退出重新准备。
3. 返回实际不可变FixedConfig 给本次原事务。此方法自身不独立COMMIT、不创建应用快照、不更新源/运行；其调用成功不证明原owner已经可靠保存。原owner在同一事务中保存所有实际固定内容、原业务身份及必要回执；原任何写失败则原固定未可靠成立。不得在队列领取、START、正式轮或恢复时重新读取源策略。
4. 原应用/任务固定先可靠成立时，源后改删不影响固定依据；删除/修改先成立时，旧确认失败或重新核查确认；不得用名称查替代策略或补最新源。原调用未知按其原owner操作身份恢复，不能把再次调用fixSavedConfig当新确认。

### 实际owner保存责任

| 调用者 | 同事务固定效果 |
| --- | --- |
| REAL 原周期初始化 | 原活动周期资格、本金/初始状态、初始实际固定依据及必要原回执同可靠确认；初始受管基础资产零，另本人START，不增第二生命周期。具体资金/资格见[PF-39/40](../portfolio/LIFECYCLE.md#pf-39)及[TR-18/19](../trading/LIFECYCLE.md#tr-18)；S仅通过[StrategyRealLifecycleApi](CONTROL.md#real-runtime-participation)在原CREATE末端fixSavedConfig、初始快照/计划/原回执同外层，START不再fix。 |
| REAL/Shadow 后续应用 | 按 ST-13 实际创建新快照或复用现行及原绑定规则；源预览不单独固定。A-01 不因源revision不同而新建快照，但本方法仍必须核本次实际选源及其修订；复用现行时不覆盖其原固定值。 |
| Shadow 原周期初始化 | 原模拟固定条件、虚拟资产、初始应用快照及单活动资格可靠保存；本人另行首次启动。具体模拟owner事务见 [SH-04](../shadow/CYCLE.md#sh-04)及[P虚拟经济](../portfolio/LIFECYCLE.md#portfolio-shadow-lifecycle)，不接真实账户。 |
| Backtest 原任务确认 | 固定一个symbol、准确数据集身份/实际范围及公共测试条件/模型、各独立子运行原身份及各自完整不可变配置/版本、任务登记/队列/恢复责任；多策略同一原确认事务准确核所有实际选源。公共条件可一份多引用，各子运行资金/状态/经济独立。使用同一合法独立数据集正文，不拷贝全部行情，不创建REAL/Shadow应用快照。 |

Backtest 固定配置由Backtest owner 的实际子运行字段保存（[DATABASE Backtest][bt-data]）；Strategy不建第二份回测快照，不保存运行期间动态可切策略，不反向查Backtest。任务已可靠确认后的排队/执行/检查点/恢复只读原实际固定配置；旧版本不支持则按真实不兼容及原恢复规则，不自动升级或以原源最新值续跑。现存原设置复用见ST-16。Portfolio/Trading原经济、真实执行、原请求及条件字段由 [Portfolio/ECONOMICS pf-01](../portfolio/ECONOMICS.md#pf-01)、[Trading/EXECUTION tr-05](../trading/EXECUTION.md#tr-05)、[Trading/SIMULATION tr-14](../trading/SIMULATION.md#tr-14) 定义，实际实现待工程，不在本方法复制账本。

### 验收

| 用例（原覆盖） | 输入 / 操作 | 预期及禁止 |
| --- | --- | --- |
| ST-17-T01 · V-01/15 / X-02/13 | 保存/改名/删除与应用、初始化、多源BT确认并发，两种提交先后 | 同原源资源竞争，多源稳定顺序；固定先可靠成立独立，变更先旧确认拒/重预览；不返回最新/同名替代。 |
| ST-17-T02 · V-01/12/13/15 | BT任务确认后排队源改删，多个子运行，共享条件及数据集；Shadow待启动 | 固定时点为真实确认，不延迟START/领取；各运行独立、BT应用快照新增0、原合法数据集共享不复制；不接真实账户。 |
| ST-17-T03 · V-01/04/19 / X-02 | fix返回后原owner保存/回执失败、COMMIT未知，旧版本不兼容 | 同一原事务效果或无效果；未知查原owner原操作，不重调用冒称成功；不静默升级、不建独立固定源事务。 |

---

<a id="verification"></a>
## S02 编制收口与自检

本稿完成 ST-11～17 七项功能。A-01 方案 A 已获 Human 明确确认，应用效果、预览与确认、固定源及 ST-12-T04/ST-13-T02 相关验收已定向收口；取消废弃候选，不新增 R11。其余已编制功能及原保护不变。S02 编制自检 PASS_WITH_NOTES，非独立审核/Human 验收；原P03 H进一步轻量化及P04整体历史删除不提前决定。

C 类技术细化：复用 CONFIG FixedConfig/组件版本对/源排他，快照固定身份用于复制；五个HTTP保持，运行回执沿ST-24共用；有界当前应用/快照列表及真实引用，不维护累计计数/快照独立状态机；原选中集合、明确确认与实际兼容影响、原回执和原子提交集中定义。无需第二预览表、单独H重置或回滚历史配置。公开 StrategyApplicationApi 保原 getCurrent、preview、confirm、readOperation、readSnapshot 语义；原 readOperation 作为应用/控制共用的运行查询实现与 S03 ST-24 收口，不新增第二公开回执权威。

```java
interface StrategyApplicationApi {
    ApplicationView getCurrent(RunScope scope, PageRequest page);
    ApplicationPreview preview(RunScope scope, ApplyRequest request);
    OperationView confirm(RunScope scope, ConfirmApplication request);
    OperationView readOperation(RunScope scope, OperationId id);
    SnapshotDetail readSnapshot(RunScope scope, SnapshotId id);
    ShareBindingReceipt initializeShareBinding(ShareBindingCommand command);
}
```

所有调用核准确scope及实际symbol；HTTP路径symbol必须与原归属一致；Java调用从原实际scope核固定symbol，不能仅凭调用者自报对象。公开preview/confirm的实际调用者仍按原受保护本人确认或获准owner操作；不因为Java可调用绕过授权。S03/ST-24 核共有回执签名及投影；S09再统一完整Java接口清单。

| 原 RW01 verify-strategy-application 详细场景 | 本稿承接 |
| --- | --- |
| 第1项：保存/重复/无变化/X→Y→X/仅改绑 | ST-12-T03/T04、ST-13-T01/T02；A-01 同源同配置复用、源修订并发复核及原历史保留均已纳入。 |
| 第2项：v1/v2/v3、未清、预览事实变化、晚到买入、H/计数 | ST-12-T02/T05/T06、ST-13-T03～06。 |
| 第3项：计数/删源/复制、BT排队、REAL清理 | ST-14-T01～03、ST-15-T01/T02、ST-16-T01～03、ST-17-T02。 |
| 第4项：RUN暂停、整体拒绝、影响重核、CURRENT、原锁 | ST-11-T02、ST-12-T01/T02/T05/T06、ST-13-T02/T03/T05/T06/T09。 |
| 第5项：原子写入及ACK丢、原键、源后删 | ST-13-T07/T08、ST-17-T01/T03。 |
| 第6项：快照筛选、源已删/同名重建、准确详情及固定复制 | ST-14-T01/T02、ST-15-T01/T02、ST-16-T01～03。 |

[原应用验收][verify-application] 六条映射均保留，30项验收用例完整保留编号，仅 ST-12-T04/ST-13-T02 定向补齐已确认预期。R01/R02/R03/R04/R05/R07/R08/R09/R10 及 P01 原全部适用技术待验保持；R08 NOTE-01～04、R07相关H及必要证据NOTE、R09 NOTE-03/04、F05-N07/N08、P02-PRE-N03/N04/N05/N06、B/N/V/X/NOTE 原责任不关闭（[原待验][notes]）。实际PG事务/共同资源顺序、真实无活动轮封闭、源固定/删除/清理并发、H共同映射及精度证据、实际份额/晚到/费用及原订单依据、实际owner公开保护及未知恢复、跨scope及会话安全、快照分页及资源性能仍须工程验证。所有用例 NOT_EXECUTED。

S02 原批次已完成，A-01 规则保持。后续已完成的控制见 [CONTROL](CONTROL.md)、H/止损见 [TAKE-PROFIT](TAKE-PROFIT.md)/[STOP-LOSS](STOP-LOSS.md)、正式轮及历史见 [EVALUATION](EVALUATION.md)/[HISTORY](HISTORY.md)。P03/P04 原owner责任、独立审核及Human验收仍待授权。

[返回功能目录](#functions) · [CONFIG](CONFIG.md#functions) · [WORKFLOW](../../06-WORKFLOW.md#checkpoint)

[http]: ../../02-SYSTEM.md#http-contract
[source-order]: ../../02-SYSTEM.md#source-application-order
[operation-recovery]: ../../02-SYSTEM.md#operation-recovery
[strategy-data]: ../../03-DATABASE.md#strategy-data
[config-table]: ../../03-DATABASE.md#table-strategy-config
[snapshot]: ../../03-DATABASE.md#table-strategy-snapshot
[runtime]: ../../03-DATABASE.md#table-strategy-runtime
[share]: ../../03-DATABASE.md#table-strategy-share-state
[calc-state]: ../../03-DATABASE.md#table-strategy-calc-state
[key-event]: ../../03-DATABASE.md#table-strategy-key-event
[operation-table]: ../../03-DATABASE.md#table-strategy-operation
[bt-data]: ../../03-DATABASE.md#backtest-data
[control]: CONTROL.md#control-api
[economic-input]: TAKE-PROFIT.md#economic-api
[trailing]: TAKE-PROFIT.md#st-39
[stop]: STOP-LOSS.md#st-42
[r05]: ../../01-INDEX.md#joint-stop-loss
[r07]: ../../01-INDEX.md#joint-history
[real-end]: ../../01-INDEX.md#joint-real
[verify-application]: ../../04-DEVELOPMENT.md#verify-strategy-application
[notes]: ../../04-DEVELOPMENT.md#decision-verification
