# Trading｜请求、发撤、交易事实与交付数据

[模块目录](../modules/trading/README.md#functions) · [字段与用途](#ownership) · [请求](#request) · [对象](#subject) · [认领](#claim) · [订单](#order) · [别名](#alias) · [成交](#fill) · [费用](#fee) · [修订](#revision) · [接收](#merge) · [子项](#part) · [经济交付](#delivery) · [取消](#cancel) · [原操作](#operation) · [影响](#impact) · [独立保护](#protection) · [独立订单](#legacy-order) · [模拟单](#sim-order) · [逐秒观察](#sim-observation) · [覆盖](#sim-coverage) · [并发](#atomic) · [清理](#cleanup) · [数据验收](#verify)

<a id="ownership"></a>

## 1　事实边界、字段与用途

Trading 独占本卷数据的写入及私有查询。实际观察由 [Account](ACCOUNT.md#observation) 保存，正式建议由 [Strategy](STRATEGY.md#candidate) 保存，实际资金效果由 [Portfolio](PORTFOLIO.md#application) 保存。以[原业务身份](../03-DATABASE.md#keys)经普通方法在同一事务或分步确认，不复制账本。真实发撤和传输秘密严格隔离。

### 字段通则

- 未标 `?` 非空，带 `?` 只允许对应条件为空。`id` 为 UUID，`rev` 为正 BIGINT，首次 1，实变递增禁止溢出。`us` 为 UTC Unix 微秒 BIGINT，原精度及不确定边界随证据。`flag` 为 BOOLEAN。状态及类别用受约束 TEXT，不能用空串代表缺失。
- `amount` 为无损 NUMERIC，数量附币种，价格用 USDT/基础币，名义额用 USDT。按[精度](../03-DATABASE.md#values)核单位、范围和合法符号。精确派生用成对整数分子与正分母。外部号保来源实际文本，不截断、不借内部 ID 代替。
- `key` 为规范化、类型明确的非空业务键，单项为 TEXT 或对应原类型，复合项展开为有约束的有序列组，不用可歧义拼接或摘要取代。`scope` 展开为 `purpose TEXT,business_run_id id`。`account` 展开为交易所、环境、稳定账户域。交易对 `symbol` 另列。完整域随所有唯一键和反查。
- `basis` 为有 `formatVersion` 和规定成员的 JSONB。先核资源、重复键、字段、数值无损、来源和范围。只存所列证据、版本、前序及有寿命保证的准确引用。用于唯一、排他、关联、早序锁和分页的键独立成列。不能把任意原包、秘密、签名、会话或可执行许可写入。
- 同域同寿命的父子用准确外键或复合约束。跨寿命的对象需有可独立核实的原值及后继关系。原键未决不能因关联缺失改挂同币新周期。下列索引方向在真实数据量上核执行计划，已有唯一索引不重复建。

### 适用组合

| 数据域 | 必须有 | 必须隔离 |
| --- | --- | --- |
| REAL 活动原请求 | 原运行、symbol、account、原授权、客户订单号及执行依据 | 模拟身份为空。真实订单与成交只有取得事实才写 |
| 真实外部及未明 | 实际账户和交易对、来源、原事实和影响。核不清时保待核范围 | 未证归属不填运行请求。没有真实订单身份不造订单，不能给外单创建本系统授权 |
| 独立遗留 | 真实域和原来源、独立持有者、原身份与处置修订。真实事实、认领及未清交付按原责任连续 | 原授权对象、当前持有和实际存放分别核。独立新卖单复用请求、授权对象、原操作和实际预占的共表，按独立资产授权，不要求旧周期行存续 |
| SHADOW、BACKTEST 共用交易分量 | 各自 scope、交易对、虚拟来源、固定模型和业务位置。共用原请求、对象、成交、费项、版本、交付与适用的控制效果时均按本域核 | account、真实客户号、真实订单别名、真实防自成交、认领及私有能力均空或禁止建行。模拟订单和观察只在其用途内。回测无本人交易操作 |
| 真实独立保护 | 原原因及真实影响、数据身份、实际生效与原解除操作 | 不依赖任一活动周期存续，不能用虚拟对象解除 |

<a id="request"></a>

## 2　trading_request　意图和接纳请求

[接纳](../modules/trading/EXECUTION.md#accept)时一行固定一个意图及原请求。主键 request_id，intent_id 单独唯一，`(source_domain,source_key)` 另唯一。来源用实际原运行及候选，或本人原确认及意图。换操作号不换来源。原拒绝走[操作回执](#operation)，不造空请求。

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `request_id,intent_id,origin_kind,scope?,symbol,origin_cycle_id?` | id、id、TEXT、scope?、TEXT、id? | 运行新单 RUN 必有原 scope，交接后原值不动。独立新卖单 LEGACY_EXIT 只给真实原周期来源值、不可变原截止和独立授权，不填活动 scope。两种实盘来源都核稳定账户域 |
| `origin_ended_at_us?,asset_revision?` | us?、rev? | LEGACY_EXIT 必有原截止和来源资产修订，来源唯一键含独立资产、确认身份和 SELL，实际资产与原授权主体一致。仅 SELL LIMIT GTC。运行原单不因交接改写本组字段 |
| `source_domain,source_key,source_kind,authorization` | key、key、TEXT、basis | 自动 BUY、FIXED_PROFIT、TRAILING_PROFIT、STOP 给候选和控制历史。MANUAL_EXIT 给原确认、风险接受及本人身份。独立新卖出给原资产及该次独立确认。TAKEOVER 不是新卖单 |
| `account?,client_order_id?,stp_mode?` | account?、TEXT?、TEXT? | 实盘活动与独立新卖出三者必有，模式 EXPIRE_TAKER。虚拟三者均空。客户号见下 |
| `side,order_type,time_in_force,price,quantity` | TEXT、TEXT、TEXT、amount、amount | 价格、数量均正。仅 BUY LIMIT IOC、SELL LIMIT GTC，与来源一致 |
| `budget?,protection_basis?,execution_basis` | amount?、basis?、basis | 买入必有正 B，自动卖出必有原目标或止损计划及触发。固定量价、网格、费用覆盖、许可、期限、控制和前序必有 |
| `accepted_at_us,reservation_id,acceptance_basis` | us、id、basis | 同次预占唯一引用，保原回执和实际效果。模拟按合法业务位置另存原时钟依据 |

`client_order_id` 非空时仅 24 位 ASCII 数字，字段单列唯一，不按账户、交易对或日期分组。虚拟空值不占号。仅[本表撞号](../modules/trading/DISPATCH.md#number)按该约束固定拒绝，不换号重试。按 `(scope,accepted_at_us,request_id)`、原来源及预占引用查。原正文不随交出、订单状态、换钥和恢复变动。原单交接保留原行、原号与全部必要关联，只转当前处置权。接手记录区分原单与独立新卖出，不另登记客户号。

<a id="subject"></a>

## 3　trading_request_subject　真实授权子对象

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `request_id,subject_kind,subject_key` | id、TEXT、key | 联合主键。原买入、实际份额或原授权来源的非空准确键 |
| `scope?,logical_buy_id?,share_id?,legacy_asset_ref?,subject_basis` | scope?、id?、id?、key?、basis | 原运行买入给 scope 及本笔，活动卖出再给这一个份额，两者不填遗留资产。独立新卖单仅给独立原资产，不借用前三项。保原成员、绑定及授权范围，不复制成本 |

同请求同角色限制为唯一实际目标。来源证明不能扩大主体，活动卖出必须恰有一个份额主体，独立新卖出必须恰有一个独立原资产主体。按 `(scope,logical_buy_id,request_id)` 及实际份额反查在途和冲突，按原支出和授权查交接。与请求、预占和相应管理影响同写。

<a id="claim"></a>

## 4　trading_dispatch_claim　唯一发撤认领

仅实盘。`(action,original_id)` 主键，NEW 取原请求、CANCEL 取原取消操作。用固定命名域的稳定动作身份保证转交前后仍是同一键。任何新密钥、进程、调用或持有者都不增加一次机会。

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `action,original_id,account,symbol` | TEXT、id、account、TEXT | 原授权及真实对象须一致，发单和单撤各核自身原键 |
| `call_id,execution_epoch,subject,body_basis,admission_basis` | id、id、key、basis、basis | 固定原调用、原业务正文、权限代次、当前控制、实际影响和时效。关联同次原责任。不能保存 Permit |
| `claimed_at_us,handoff_evidence?,outcome_ref?,revision` | us、basis?、key?、rev | 无证不填。原认领不可改，后两项按有证交出、响应和冲突推进，实际未知保影响。不能根据插入时刻推算 H |

[首次插入](../modules/trading/DISPATCH.md#claim)在接纳或取消登记之后单独提交。按原调用、稳定域和实际未清范围查。原路径、迟到、取消、真实责任和核查全部封闭前不能删。无重领队列、失效租期或可恢复许可。

<a id="order"></a>

## 5　trading_exchange_order　真实订单

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `order_ref,account,symbol,order_id` | id、account、TEXT、key | 主键 order_ref，`(account,symbol,order_id)` 唯一。无实单证据不建 |
| `relation,original_request_ref?,holder_ref?,association` | TEXT、key?、key?、basis | OWN、EXTERNAL、UNRESOLVED。自有须有原请求及当前实际归属，外单无本地授权，未解保候选和限制。独立持有核原承接证明 |
| `side,order_terms,business_at_us?` | TEXT、basis、us? | 实际委托类型、数量和适用价格及原精度。外部不同类型只据真实字段，时间未核标缺口 |
| `status_basis,cumulative,terminal_known,revision` | basis、basis、flag、rev | 外部状态及语义、累计量额、未成、已撤、防自成交量、实际覆盖及完整性。已终态不消除未清费与迟到影响 |

按同域的原请求、持有者及活动或未明范围查询，按业务时点加 order_ref 分页。已证同一原单只有一个准确映射。另一个外部号冲突时保事实和待核，不覆盖。原请求没有真实映射时仍由[原请求查询](../modules/trading/QUERY.md#requests)呈现。

<a id="alias"></a>

## 6　trading_order_alias　订单别名及后继

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `order_ref,alias_kind,alias_value,validity_key` | id、TEXT、TEXT、key | 联合主键，含别名类型、原值及实际适用范围。同值不保证跨单唯一 |
| `account,symbol,source_ref,proof,successor_ref?` | account、TEXT、key、basis、key? | 原关联依据、时间与修订范围。确有更替才给后继，禁止循环或混域 |

按 `(account,symbol,alias_kind,alias_value)` 及有效范围查候选，按原订单和后继核依赖。只保有用识别依据，不作永久用号表。[归属](../modules/trading/FACTS.md#orders)仍需原调用或独立对应证明。

<a id="fill"></a>

## 7　trading_fill　逐笔成交根

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `fill_ref,fact_domain,trade_key` | id、key、key | 主键 fill_ref。`(fact_domain,trade_key)` 唯一，见下 |
| `order_ref?,sim_order_ref?,relation_basis` | id?、key?、basis | 实单对应真实 order_ref，虚拟仅模拟订单。真实原单未核可暂缺并保未解限制，不能两者并存 |
| `business_at_us,side,gross_qty,price,quote_amount,role?` | us、TEXT、amount、amount、amount、TEXT? | 真实逐笔时间、正毛量、正成交价、原计价额、适用角色。核方向和原精度。原要素不足只存待核证据，不补造数值 |
| `coverage,revision,current_fact_ref` | basis、rev、key | 真实来源、订单对应、费项范围、时点可信度、当前已证版本及矛盾 |

真实域展开为 account 和 symbol，trade_key 为原 tradeId，**不加入 orderId**。冲突关联保原版，不另建成交。虚拟域展开为用途、运行和交易对，trade_key 按模拟订单与原合法成交观察位置唯一。按所属订单、业务时间加 fill_ref 排序，按原根查所有版本、分量和前序。同刻先后另核来源。

<a id="fee"></a>

## 8　trading_fee_item　逐笔费项与估值

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `fill_ref,fee_item_key` | id、key | 联合主键。原分项 ID 或有证稳定语义键，无证不能拆项 |
| `payer,asset,signed_amount,business_at_us,fee_basis` | key、TEXT、amount、us、basis | 原承担者、币种、实际带符号费用、扣费时点和精度、汇总与明细覆盖及退款依据。未知费用不填零 |
| `valuation_state,valuation_ref?,price?,value_usdt?,revision` | TEXT、basis?、amount?、amount?、rev | 不适用、待核、已证。实扣 BNB 已证时须有原秒、时距、价格和本项等值，原币影响可先成立 |

按根、待估状态和真实时点查，按估值引用查依赖。缺键、缺承担或时间不明保原证据及对应未解，不能生成虚构明细。真实更正与[补估](../modules/trading/FACTS.md#fees)各核原事实与已用影响，不重复扣币。

<a id="revision"></a>

## 9　trading_fact_revision　事实与更正证据

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `fact_kind,fact_key,fact_revision` | TEXT、key、rev | 联合主键。真实订单、成交、费项、估值、发撤结果按类型及原域隔离。冲突版本另立记录，不表示已替代 |
| `source_ref,source_revision,predecessor?,classification` | key、key、key?、TEXT | 原交付与版本、适用前序。初次无前序，补齐、更正须核原版，未知关联保冲突 |
| `content,proof,impact_scope,recorded_at_us` | basis、basis、basis、us | 必要原内容、原时间与覆盖、差异、影响资源和实际接手者。原值不可改 |

按原根及前序、来源修订和待核范围查。到达序不决定业务有效性。[同值重交](../modules/trading/FACTS.md#fills)仅保必要接收关系。版本破损、前序不连续或同身份不同内容先保留冲突，不能用新时间赋予覆盖权。

<a id="merge"></a>

## 10　trading_merge_receipt　原输入接收

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `receipt_id,input_domain,delivery_key,input_revision` | id、key、key、key | 主键 receipt_id。后面三组联合唯一。Account 原观察交付、原调用直达响应和虚拟输入分别定位 |
| `input_basis,required_parts,accepted_parts,unresolved` | basis、basis、basis、basis | 固定目标、原内容与覆盖，必要全集、实际接收和余项依据。与实际子项核一致 |
| `received_at_us,confirmation_basis?,revision` | us、basis?、rev | 记录本次可靠接收。需要确认且有证才记上游确认，不能以此代替 Account 当前交付版本 |

按原交付及实际未清查。[同一次归并](../modules/trading/FACTS.md#merge)写真实事实、必要修订、子项、待交经济及影响。输入内容不明不能只认键。直达响应不虚造观察父行。已接收不代表经济已生效。

<a id="part"></a>

## 11　trading_merge_part　子范围与事实对应

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `receipt_id,part_key,relation_key` | id、key、key | 联合主键。实际源子项加准确关联键，同一事实可对应多个不同原交付 |
| `part_range,fact_ref?,fact_revision?,resolution,impact_ref?` | basis、key?、rev?、basis、key? | 有归并给准确事实和版本。未明用原子项自身稳定身份，保内容、影响和责任方。无需经济影响须给有证理由 |

按事实及修订反查全部接收，按父交付及子范围核覆盖。补齐按原子范围及实际后继查证。不能以子项数相同推断覆盖相同。父级确认前核完整接收及未解承担，独立可清范围按真实使用检查。

<a id="delivery"></a>

## 12　trading_economic_delivery　待交经济与后续管理

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `delivery_ref,origin_key,dependency_key,consumer_key` | id、key、key、key | 主键 delivery_ref。原根或未明来源、固定事实依赖版本集与接收职责联合唯一。实际转交不换经济根 |
| `dependency_basis,predecessor?,components,impact_ref` | basis、key?、basis、key | 原事实各修订、前序、目标分量、业务时间、待核范围及同次登记的影响。新事实不得改写旧目标 |
| `holder,progress,receipt_ref?,receipt_basis?,revision` | key、basis、key?、basis?、rev | 当前承接方、待交、已接收、已用和剩余责任。取得[实际回执](PORTFOLIO.md#receipt)才记录对应引用及内容 |
| `binding_work?,next_check_us?,first_pending_us` | basis?、us?、us | 新份额给准确分配、原应用、初绑前序及结果，未完成可发现。有可证再查时点才给，最早未结顺序不被新消息挤掉 |

按接收人、未清阶段、到期及首次未结时间加 delivery_ref 有界扫描。按原根、具体分量、承接方、经济回执和待初绑对象反查。未解根先登记影响，查清后核原映射及覆盖再交付。只有准确依赖已接收且未解已有保护才确认传递，初绑按[实际结果](../modules/trading/FACTS.md#binding)单独推进。

<a id="cancel"></a>

## 13　trading_cancel_operation　单撤责任

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `cancel_operation_id,target_domain,target_key,origin,origin_key` | id、key、key、TEXT、key | 主键 cancel_operation_id，原域、原因和原授权业务键唯一。目标核准确原单，与当前持有者分开 |
| `authorization,confirmed_remaining?,registered_remaining,target_revision` | basis、amount?、amount、rev | MANUAL 保原确认余量及原条件，PROTECTION 保确证更正及原保护，TAKEOVER 保计划、触发及替换假设。END 仅 SHADOW 正常结束，保原结束授权、准确原单和全体影响依据。登记时实际正余量，禁止扩大确认 |
| `registered_at_us,open_responsibility,outcome,revision` | us、flag、basis、rev | 原交出、撤单结果、目标实际处置、成交覆盖与待核。全部适用余责已清才可关闭此次排他 |

对 `open_responsibility=true` 的 `(target_domain,target_key)` 条件唯一，目标键规范到同一原订单，不含不同取消原因、操作者或转交后的持有人。核原单排他及条件唯一。按目标与登记时点、原操作和未决查。实盘认领按本次取消 ID。SHADOW 只用模拟目标及其真实处理先后，无实盘 Claim。回测无本人撤。共同规则见[单张撤单](../modules/trading/CANCEL.md#register)。

<a id="operation"></a>

## 14　trading_operation　本人操作或原来源结果

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `operation_domain,operation_id,source_key,action` | key、id、key、TEXT | 前两项联合主键。原业务来源在本域另唯一。本人操作、自动受理、独立保护解除按域核，T 与 D 不互投 |
| `target,original_content,expected_revision,confirmation_ref?` | key、basis、rev、key? | 准确对象、作用范围、规范输入、原授权及期望版本。要求本人确认时必须给原确认身份、风险和依据。禁止留可执行凭据 |
| `status,result_known,effect_basis,request_id?,cancel_operation_id?` | TEXT、flag、basis、id?、id? | 按[共同五态](../02-SYSTEM.md#operation)约束。给已成、待核、原因及原结果。成功接纳或登记各给对应主项。撞号拒绝两项都空 |
| `balance_refresh_once?,observed_at_us,revision` | basis?、us、rev | 仅本人明确选择的单项解除可登记唯一补读资格和结果，原范围及实际影响不可丢。记录本次观察和原效果版本 |
| `origin_cycle_id?,entry_operation_id?,responsibility_key?,established_revision?` | id?、id?、key?、rev? | 按原操作适用。创建前按稳定账户、symbol 与空闲修订定位，成功给周期。最终核原进入键。遗留核原来源与当次成立依据，不从当前活动头推断 |
| `review_key?,review_generation?,read_work_ref?,review_state?` | id?、rev?、id?、TEXT? | 仅有效进入操作有唯一核对键。登记后代次必有，确用账户工作时保引用。区分待核、在办、已有证据、完成、受限、耗尽及不能继续。终结不能退回 |
| `review_scope?,review_consumption?,review_progress?,stopped_reason?,inflight_basis?` | basis?、basis?、basis?、TEXT?、basis? | 原机会的范围、剩余额度依据、实耗、覆盖、续点、缺口、停止依据及旧在途接手。开始前先登记，失败未知计消耗，旧时限不跨进程续领 |
| `cleanup_mode?,selection_basis?,retained_uses?` | TEXT?、basis?、basis? | 历史清理明确 DETAILS 或 ENTIRE，核完整选定成员、内容、修订及应留用途。按现有对象及必要原键可无损还原，不能只记数量或摘要 |

**本人操作的唯一范围。** 按[原入口和动作](../modules/trading/README.md#domains)固定 `operation_domain`，由 `target` 保存原目标，`original_content` 保留适用的交易对、用途、运行、原主体和规范内容。原域与操作号一同传递给参与方及反查者。自动受理另用其原域，禁止混入本人操作域。

- 同域同号争用同一主键。核权后比对原动作、目标和内容，相同只读原效果或未决，冲突拒绝。不能将动作、目标、币种、运行、密钥代次或是否已结束加入主键来绕过冲突。
- 异域同号可分别定位。创建后补得的周期号只作关联核实，交接、清理或后继责任不改原域。反查先用完整原键，不按裸号查第一行。另一域同号或同一业务换号仍须核业务来源、唯一确认、撤单排他及真实应用，均不能增加处置权。

按原命令、来源、请求或撤单反查。共用操作表时，生命周期和独立遗留有各自准确操作域、原目标与主体，实盘进入结束时以原核对键保处理代次、工作引用、范围、预算、进度、停止原因及在途知识。生命周期、单撤、解除各自不用的专属字段留空，不能形成另一套处置权。原确认使用按准确域和原意图排他，避免不同操作号重复消费。预览无记录。原接纳与最终传输分别记录。不能把回滚事务中的拒绝、无响应或其他域结果显示成本次有证拒绝。与原受理责任和迟到风险共同保留。

[原结果](../modules/trading/QUERY.md#original)按安装、稳定账户、实际域、命令及原目标联合核实。创建可无周期号，原确认仍唯一。确证首次尚无头时，以服务端核准的首用条件和对应初始版本作为期望依据，原内容区分首次空位与已有行，不能把缺失的头当作初始版本。进入按账户及周期只容一个可靠成立的进入操作，核对键与原进入一一对应。最终操作另键，按原进入唯一成立。新键不能再消费同一次确认。核对进度可前进，不改进入已成的原结果。与专用核对无关的原命令不得分配机会。使用同一 [Account 读取](../modules/account/SOURCE.md#jobs) 的实际消耗，不建立另一套工作。

<a id="impact"></a>

## 15　trading_impact_head　成员与影响保护

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `resource_domain,resource_kind,resource_key` | key、TEXT、key | 联合主键。按稳定账户交易对、原请求或订单、运行和实际资产等必要维度分开，虚拟按用途及运行隔离 |
| `member_revision,fact_revision,protection_revision,revision` | rev、rev、rev、rev | 成员、事实、保护及整体修订。首次和空集合也能锁核。删除、归属转移及更正均推进受影响头 |
| `coverage,unresolved,holder_basis` | basis、basis、basis | 完整性、已知缺口、未清和后继、当前持有者及真实影响范围。按实际引用能枚举所有依赖 |

按稳定保护键及未清范围查。冲突集合含其他来源、外部、独立遗留及可能已发。成员新增、取消、交付、保护变化与头同事务。不能只看最大订单号、查询结果行数、一次空集合或单一就绪位。跨范围影响同时保护两端。

<a id="protection"></a>

## 16　trading_protection　独立保护及实际解除

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `protection_id,cause,origin_key,range_key,data_identity` | id、TEXT、key、key、key | 主键 protection_id。同一数据身份、原故障或原影响、原因和范围联合唯一。独立原因互不覆盖 |
| `detected_at_us,scope_basis,impact_revision,checks` | us、basis、rev、basis | 真实时间、影响成员、旧执行与处置权、数据和来源证据、缺口。范围不明按可能影响扩大 |
| `blocked_actions,effect_state,release_ref?,effect_basis,revision` | basis、TEXT、key?、basis、rev | 保护中、解除待核、已证解除。禁令与真实生效证据分列。需本人解除时实际原操作与确认依据必有 |

按当前原因及范围、原责任、数据身份和实际生效状态查。灾后项与普通交易限制、原单保护失效分别核。不得通过解除灾后项取消其他限制。存储不可靠仍须在真实出口阻断。按[解除](../modules/trading/RECOVERY.md#release)只对本项生效，周期清理不抹灾后保护。

<a id="legacy-order"></a>

## 17　trading_legacy_pending_order　独立订单当次责任

[交接](../modules/trading/HANDOVER.md#orders)、[独立新卖单](../modules/trading/LEGACY.md#sell)及[真实后继](../modules/trading/LATE-FACTS.md#successor)共用。只持当前仍需处理的一笔责任。主键 `legacy_id`，按稳定账户、交易对及 `responsibility_key` 联合唯一。原请求非空唯一，已证真实订单按账户、交易对和交易所订单号条件唯一。另核两者全部实际别名与原使用者。

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `legacy_id,account,symbol,origin_cycle_id,origin_ended_at_us` | id、account、TEXT、id、us | 实盘原来源与截止为不可变值，账户含稳定账户 ID。无旧周期、策略或份额存活要求，不跨域使用 |
| `responsibility_key,origin_kind,responsibility_revision,established_basis` | key、TEXT、rev、basis | 原受管单交接或 LEGACY_EXIT。核原交接或新接纳、当次成立的原因、证据与事实修订。后继沿可证同一身份使用新修订 |
| `request_id?,order_id?,side?,original_terms` | id?、TEXT?、TEXT?、basis | 有 QSP 原请求必须引用。无请求必须有已证受管真实订单键。实际单号后得补同一关联，已知方向 BUY 或 SELL。原量价及条款沿原请求或可靠原值，缺项明确 |
| `dispatch_knowledge,cancel_basis,outstanding_basis` | TEXT、basis、basis | 按原 Claim 和真实交出取知识，核原发撤、成交、费项、待交、处理范围及其版本。可反查所有取消，不能汇成一次撤成标志 |
| `protection_ref?,legacy_asset_id?,association_basis` | key?、id?、basis | 关联原对象、实际预占及资产。无币买单可无资产。多项按[原主体](#subject)和实际分量核。固定额只在 [Portfolio](PORTFOLIO.md#component) 维护 |
| `current_operation_ref?,updated_at_us` | key?、us | 当前处置与本次责任版本共同核实，原结果按原操作域查。更新时点不替代修订 |

按 `(account,symbol,side,legacy_id)` 和账户下稳定页键查，按原来源、请求、真实订单、关联资产及处置操作反查。必要原请求与主体按同域强约束保留。没有本地请求的真实受管单不伪造接纳。普通外单不转入。无第二列客户号、发送许可或重复订单账。

**争用与寿命。** 有行核版本，无行在原责任及真实别名同一保护下裁决。补别名、处置、完成与新归并同序。完成移除当前行，有必要的成立及完成依据沿原事实修订和操作保留。仍可证原身份的新未清责任以可靠前序为下界推进，不能删行后从 1 匹配旧确认。无可靠前序先限制影响，不凭客户号复造。保留用途全清后不留空待办或永久身份档案。

<a id="sim-order"></a>

## 18　trading_sim_order　模拟建单与待观察位置

仅 BACKTEST、SHADOW。`scope` 含用途及准确子运行或周期。`(scope,sim_order_id id)` 主键，`request_id id` 唯一且按同一 scope、交易对及来源关联[原请求](#request)。原来源一对一，原域固定 SIMULATED。按运行、未结状态、下一目标、稳定祖先序查。

| 字段 | 类型 | 规则 |
| --- | --- | --- |
| `symbol,source_ref,model_ref,model_basis,reference_basis` | TEXT、key、key、basis、basis | [模型](../modules/trading/SIMULATION.md#model)、原建议或本人授权、必要参考原值及可知性、规则与控制修订。禁止真实账户和实盘号码 |
| `side,source_kind,time_in_force,price,quantity,remaining` | TEXT、TEXT、TEXT、amount、amount、amount | 与请求一致，仅限价。买 IOC、卖 GTC。原量正，原未成量按事实保存，实际可撤量与已撤分开。无部分成交 |
| `build_at_us,first_target_from,first_target_to,build_basis` | us、us、us、basis | [实际建单](../modules/trading/SIMULATION.md#build)生效及首个完整目标。核整秒、差一秒、首目标不早于生效且不能再提前一秒 |
| `ancestor_key,order_version,sequence_basis` | key、rev、basis | 建单时序、计划点、原位置、祖先及子序、算法版本，实时含实际处理序。随机身份不裁定先后 |
| `state,next_target_from?,previous_observation_id?,outcome,revision` | TEXT、us?、id?、basis、rev | 区分待观察、原目标未决、全成、零成结束、已撤、受限及截止封闭。保回执、实际余量、影响及限制。只有可继续才有下一目标，首查无前项 |

与请求、对象、预占、适用冻结及可靠回执同成。不得写真实订单、认领或别名。已证全成余量为零。仅按余量、未见目标或封闭不能证明撤清或可释放。取消按[单撤](#cancel)同一目标唯一排他。

<a id="sim-observation"></a>

## 19　trading_sim_observation　一个原单的一次目标

`observation_id id` 主键，`(scope,sim_order_id,target_from_us)` 唯一并按同一运行关联模拟单。索引按运行、目标及原序查。受保护的原目标键只允许原结果或有证的后序推进。

| 字段 | 类型 | 必要依据 |
| --- | --- | --- |
| `target_from_us,target_to_us,coverage_id` | us、us、id | 整秒半开、恰一秒。首目标遵守原建单。IOC 不换秒，GTC 不回看已封范围 |
| `input_basis?,sequence_basis,protection_basis,member_order` | basis?、basis、basis、key | [实际输入](../modules/trading/SIMULATION.md#observe)的原秒及修订、成交类型、收盘、质量、来源、完成和可知边界。实时时序含接收、核验发布及实际 F 关系。缺输入必须有隔离原因 |
| `before_qty,after_qty,conclusion,reason?,effective_at_us?` | amount、amount、TEXT、TEXT?、us? | 核原量、先后、是否成交、缺口与生效时点。触价未证保护不可记普通零成。原结果未决不推进到有利秒 |
| `fill_id?,delivery_basis?,closure_basis?,revision` | id?、basis?、basis?、rev | 只有全成有原成交和费用交付依据。分开存已成、应用、回执及封闭依据。未决与终态互斥 |

全成对原单条件唯一，原观察至多一[成交根](#fill)。同次记观察、订单、覆盖、成交、[原币费用](#fee)、[经济待交](#delivery)及 Portfolio 待核影响。仅未成观察不造费用。模拟原键含用途、运行、交易对、模拟单及观察，不能套实盘外部号。经济应用已成只补必要原回执。

<a id="sim-coverage"></a>

## 20　trading_sim_coverage　已处理、未决及缺口

`coverage_id id` 主键。`(scope,coverage_kind,coverage_key)` 非空唯一，按运行、原对象及时间范围查。保 `symbol,sim_order_id?,from_us,to_us,member_basis,sequence_basis,predecessor_ref?,outcome_refs,gaps,pending,closure_basis?,revision`。原单覆盖必有本域原单，整组须有完整成员及真实顺序。时间为 us 范围，引用为原键，范围、影响、结果与缺项为 basis，首段可无前序。已证观察、确定错过、待核、截止封闭分开。

- 相邻同类范围只有全部成员、原序及逐秒证据可核才合并。不能跨缺口、吞未决或仅存最大秒。单个计划点不证明错过。新输入不能越过真实封闭边界。
- [截止请求](../modules/trading/SIMULATION.md#close)核建单、观察、取消、交付和原回执。回测保历史挂单及占用，模拟正常结束逐单核清，异常或失败保真实未知及永久封闭。旧单终态与运行停止分开。
- 清理按[原运行](#cleanup)连同对应请求、取消及适用事实处理。范围、未用引用、实际读者与永久封闭未证不删。不得更改同币其他运行。

<a id="atomic"></a>

## 21　写入和恢复边界

按[实际锁序](../03-DATABASE.md#locks)先核原操作和资格，再取来源、交易对象、资本和末端。相同层按完整稳定键。首次无行用稳定父对象或唯一键裁决，不能靠两次普通查空。等待后复读成员和依赖。需更早保护或成员变更退出重新准备。写锁内不做联网、文件工作、完整求解、长等待。

| 动作 | 同成同败的实际范围 | 未知时核什么 |
| --- | --- | --- |
| 原接纳 | 原请求和全部主体、意图与授权、完整预占、容量或卖出冻结、原回执与影响 | 查原来源及全部实际效果。明确撞号只留拒绝原结果 |
| 单撤登记 | 原资格、目标唯一未决、授权、余量、保护、操作回执 | 查原目标及取消责任，不重领发撤 |
| 真实认领 | 首次 Claim、原责任及关联影响 | 提交后原短门连续到 H 或退出。查到 Claim 也没有新许可 |
| 归并 | 父与子范围、事实和版本、待交及本方影响、Portfolio 待核保护 | 未成由原来源保留。释放归并锁才另办上游确认 |
| 应用及确认 | 资金方实际分量与回执同写。交易方在随后独立事务核准确版本并确认 | 查资金和份额实际效果，再核传递及初绑，不因旧确认消除新影响 |
| 封闭或转交 | 原授权、旧路径封闭、实际持有者、原事实、影响、费用和分量后继 | 查实际处置方和前后保护，未明不得双处置或释放 |
| 创建、首启及进入 | 原操作、资格和控制、适用资本、计划或封闭及进入依据 | 核原建立时点、实际双方效果和核对唯一机会 |
| 最终交接 | 同一截止、旧执行终止、尾量、冻结、转属、独立订单、活动资格与总结果 | 逐分量查已用及当前接手，不按挂单数量推断 |
| 遗留处置或历史清理 | 当次责任和实际影响、保护、转属或移除、真实存续及原结果 | 核原键、版本和确认范围，禁止从当前缺行重做 |
| 单项解除 | 原原因、证据、实际影响与原操作 | 实际生效未证保持禁令，唯一余额补读资格先独立可靠登记 |

[提交未知](../03-DATABASE.md#unknown)先封闭旧尝试，取得同一原键与实际保护后用新语句查完整状态。任何一项不清都保对应责任，不能从缺子行或当前余额推断整次失败。

<a id="cleanup"></a>

## 22　按真实使用关系保留和清除

1. `inspectOrderHistory` 枚举原操作、请求、对象、认领、取消、订单和别名、逐笔、费项及修订，沿接收与经济交付核每项来源、前序、可迟到路径、真实使用者和保护头。与其他模块在同一实际截面核双向关系。只有最后使用者消失且已封闭旧执行才回收。
2. 原周期和独立遗留分别核权。转交后真实未清订单、原位识别、预占和事实版本必须能独立使用，不能级联删除或要求旧周期长期在场。撤核、费用、交付或真实路径未清，不删仍需的请求与 Claim。只清明细保护日值、两图和冻结摘要。
3. 共用页和事实按真实分量拆分，必要原证据不能拆则保最小依赖并列明未完成范围。接收和应用各自确认，清理不能先毁上游用于核查的最后证据。灾后保护、账户安全及实际限流按各自责任保留。
4. 虚拟数据仅随所属任务或周期合法范围清理，真实终态、旧执行停止和必要回执由原持有者保证。已可靠失败或异常结束的专属虚拟事实按[清理例外](../03-DATABASE.md#lifetime)办理，保留必要原操作和删除证据。不同用途和同币新运行互不级联。
5. 实盘两端结清且无依赖后清除无用专属明细、关联和回执，不建永久号码、逐笔、已删标记或永久删除回执。后来无可靠关联的消息先核影响，不复活旧授权、不自动判外单。主动初始化另按[专属业务清空](../03-DATABASE.md#reset)。

`eraseOrderHistory` 仅在[组织方同次提交](../modules/trading/CLEANUP.md#commit)内核真实依赖并删除本方已确认无用的成员。`checkLastUse` 含原别名、认领、事实根、交付分量、回执和相竞晚写。清理结果仍未明保最小恢复依据，实际终局无用途后随最后解除清除，禁止另建永久删除凭据。

<a id="verify"></a>

## 23　数据验收

- 在隔离结构核同来源不同操作、同号码不同来源、两次认领、三类撤单同目标、首次空集合竞争。分别证明业务唯一、准确拒绝及实际保护，没有重复效果或隐藏发送。撤单确认前后单向减少只按原单真实对应处理。
- 同一原周期在 `RUN_TRADE` 和 `REAL_LIFECYCLE` 各用相同操作号，核两份内容、两次定位和各自参与分量。再并发提交同域同号异目标，只容原键的一份效果。改键重用同一确认不得再占。
- 真实和模拟同裸号、同账户跨币、换钥前后、客户号删后相同、同 tradeId 异 orderId，核各域真实唯一和冲突。拒绝跨域引用、真实必填缺失及虚拟填入签名域。
- 重复来源、同刻满页、费项拆合、补价和更正乱序，核前序、原值、已用目标与余责。每个交付边界前后中断及重复确认，保护连续，经济总量只变一次。
- 重启、结束、移交和清理竞争时核双向依赖、旧路径封闭、唯一当前处置权、最后一个使用者、安全保护及冻结成绩。实际数据库约束、执行计划、还原业务先后和传输条件须在工程中分别取证。

- 同一进入丢响应、刷新及重启不产生第二个核对键。新建预览不占用位置。原请求已交接仍为同一行同一客户号。
- 真实单号后补与同一责任并发完成，必须核稳定键和别名实际版本。完成后新责任不可重用旧确认。新卖单重号整次拒绝，原资产与保护不动。
- 两端整清后按真实原键、别名、请求、主体、Claim、取消、交付与操作反查，核实没有无用专属记录。旧号晚到不误认同号新请求。

- 同一模拟原单重复提交相同目标、相邻合法秒并发、观察与单撤竞争，核 IOC 一次、GTC 原序、唯一全成与原费用。封闭未证时禁止重观察及提前释放。删除与旧写竞争时核原作用域和实际剩余。
