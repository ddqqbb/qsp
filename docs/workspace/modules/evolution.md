# evolution 功能讨论稿

## A. 模块简介

用途：组织候选演化和晋升依据，最终管理正式版本切换与回退；当前仅保存09B已读的证据聚合功能，其他职责必须待10A、11B/C及后续材料全文提取，不以本稿开头冒充模块完成。

原文职责边界：09B推荐evolution通过backtest、experiment/research、shadow公共接口组装通用PromotionEvidence，Shadow指标／规则仍归shadow；旧材料条件性允许先经shadow.api提供Facade，不是已批准V2架构。个人使用方向按DIR-001，多人审批权限不继承。

固定来源提交：`2d9cdddbf2862c9e9557e5ea0b20d79244a7fab7`；本点依据09B与15K全文，10A仅原地图L1–290、11B/C仅INVENTORY所列部分，15L等尚未读。具体功能均未讨论，无批准方案、确认依据或方案修订。

## B. 功能树

### 跨研究阶段的证据

#### EVL-001 组装并查询不可变的晋升证据包

用途：把候选的版本身份和各阶段证据连成可核查来源链，交给后续晋升判断。

- V1 来源：[09B](../../V1.0/QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md) §99–108/134–137/140/146/155–157/163/228–233，L1880–2073、L2505–2604、L2631–2642、L2729–2745、L2869–2918、L3007–3026、L3733–3799。
- 原文归属与关联：09B推荐evolution聚合，通过SHD-012/015/024、BKT-024/031、EXP-035/044读取冻结结果；COM-150/151/153负责证据展示与产物保留。shadow只提供公共证据，不反向循环依赖。
- 原文性质与限制：V1证据包绑定StrategyVersion/definitionHash、ConfigSnapshot/hash、runtime revision及Backtest、Walk-Forward、Robustness、Shadow活动／Run／指标／评价／参照身份和hash，统一evidenceSchema和canonical hash；只组合冻结引用，不重跑、不把各域指标揉成可变总表。缺前序研究如实标missing，不造空hash；是否允许缺项进入Gate由后续policy决定。创建后append-only，新证据新snapshot且旧包保留；查询列表／详情及来源链。Shadow PASS只记录其规则通过，不设置approvedForChampion、不启Live；AI可只读解释但不可改指标、评价、hash或执行晋升。
- 证据：09B全文明确聚合用途及条件性归属，10A／15L和11系关联尚缺。讨论：未讨论。
- 15K关联：[15K](../../V1.0/QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md) §8–9/246–259，L349–415、L3343–3540。证据hash明确含missing-evidence typed states，缺项政策仍交后续Gate；§8示例把builder放shadow.application，与09B §136/235的条件性evolution聚合安排并存。此为原文实现边界差异，本稿按功能用途保留同一主点，不宣布架构已统一。

## C. 必要关联与待核实

- 晋升门槛、个人确认、Champion替换／回退及候选生成／验证循环尚未建树；按STATE继续10A等，不据此批准缺证据晋升。
- 原文模块推荐仅用于功能讨论主记录，未裁决新架构。后续相同证据能力复用EVL-001，不再新号。

## D. 讨论位置

前四步仍未全部完成，尚未准备首卡或开始产品决定。
