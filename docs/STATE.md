# QSP 当前状态

## 授权与位置

| 字段 | 值 |
| --- | --- |
| 工作模式 | DOCS_ONLY |
| 仓库 / 工作分支 | ddqqbb/qsp / docs/replan |
| 当前阶段 | D00：已验收，停止在 D00 |
| 本检查点 | D00-ACCEPT-01 |
| 执行状态 | D00_ACCEPTED |
| 用户验收 | ACCEPTED；基线见下 |
| D01 | NOT_AUTHORIZED / NOT_STARTED |
| 业务开发 | NOT_AUTHORIZED / NOT_STARTED |
| 合并 main | NOT_AUTHORIZED |
| 规划系列 | V2.0 文档规划；未决定软件产品版本 |
| D00 验收基线 | 2333d7c672de71d07c26ebe246c4517967d4616a |
| 原 D00 分析和迁移起点 | 65506f5076deb305ad99a45ed2850a44007681ea |
| D00-B01 修复起点 BASE_SHA | 735dcad0fdba224d9e55f350255ede897a0554fa |
| D00-B01 远端 main 起点 | 65506f5076deb305ad99a45ed2850a44007681ea |
| 前轮已发布并核验的内容提交 | 248ae40ea77b3b0d5299ec7bb696014866621efe（D00-PARTIAL-01） |
| D00-B01 已发布并核验的入口提交 | 2e2892709586a2a53abfc5cc65bcad1c3dcbc70d（D00-B01-01） |

授权及验收依据：[GOV-001、GOV-002](DECISIONS.md)。用户已明确验收上述 D00 基线；本验收记录的检查点提交与验收基线是不同提交。最终发布 HEAD 由远端读取和交付回执确认，不追写自身提交 SHA。

## 前轮已完成的部分交付

原始 99 份 V1 文档已移入 docs/V1.0，文件名、mode 和 blob 保持不变。新增 8 份 docs 内流程/入口文件：本状态、README、WORKFLOW、DECISIONS、V1.0/README、V2.0/README、workspace/README、workspace/INVENTORY。

新流程已写入有限授权、单主写入端、决策卡、默认保存核验、风险分级检查及恢复步骤。V2.0 只有入口，没有业务规格。未执行 D01、功能取舍、开发任务规划或业务实现。

## D00-B01 的前轮阻断记录

包含根目录 README.md 更新及 AGENTS.md 创建的 GitHub create_tree 调用被工具安全检查拦截，原始提示为“因 OpenAI 无法确定请求的安全状态，已拦截此工具调用。”工具未给出进一步原因。

前轮未绕过检查，也未改用其他工具执行这两项。当时根 README 仍为源版本，AGENTS 未创建；只发布不含这两项的 docs 变更。

这是原因未诊断的远端工具执行阻断，不是用户拒绝批准，也不能改写成用户尚未授权。当时不能宣布 D00 完整完成、根入口恢复链通过或 D00 验收通过。本轮用户明确选择本地补齐和正常 Git 提交，不改变前轮阻断事实。

## 前轮核验证据

| 检查 | 实际结果 |
| --- | --- |
| 源集合 | 99 个普通 Markdown blob，6,948,533 字节，无子目录或附属资源 |
| 源清单完整性 | 根据逐项文件名、mode、blob SHA 重算 tree = 9d633a9c24766c1a0373061e1e293e9e0d4dfeeb，与源 docs 完全一致 |
| 归档完整性 | 原 99 个 blob 加新归档 README 重算 tree = d43dabd1ba88c0092213b1ee10737cef1f1f6ff2，与已发布归档一致 |
| 发布内容一致性 | D00-PARTIAL-01 根 tree c4710d969ea8a0f404df2867a56c04b7188481f2、docs tree 35a69f81a3a111739a86412ad98c67c88805899b 均已远端回读，匹配本轮准备内容 |
| 新导航目标 | 实际发布的 8 份新文件中，28 处 Markdown 链接的目标路径检查通过；不包含未创建的 AGENTS 链接 |
| 远端可读 | docs/replan 已指向 248ae40ea77b3b0d5299ec7bb696014866621efe；该 SHA 下 STATE 正文回读成功 |
| main 保护 | 核验时仍为 65506f5076deb305ad99a45ed2850a44007681ea，未合并或写入 |
| 非文档内容 | .gitignore 和根 README 的 blob 与源相同；未写业务代码、测试、迁移、CI 或运行配置 |
| 完整根入口恢复 | 前轮未通过：AGENTS 缺失，根 README 未更新 |
| 独立新会话恢复 / 人工验收 | 均未执行，不标记通过 |

前轮 D00-VERIFY-02 记录仅更新 docs/STATE.md 和 docs/README.md 的执行结果说明；没有改变原归档、流程授权或业务范围。

## D00-B01 本地执行与远端核验（验收前）

D00-B01 执行时在 `/home/pt-asky/ai/qsp` 核验：origin 的 fetch/push 均为 `git@github.com:ddqqbb/qsp.git`；初始 `main` 工作区和暂存区均干净，无进行中的 merge/rebase；本地原无 `docs/replan`，且未被其他 worktree 占用。远端 `docs/replan` 为上述 BASE_SHA，`main` 为上述起点；抓取后建立本地跟踪分支，未发现领先提交或分叉。

本地已补齐根 README.md 和 AGENTS.md，并更新 docs/README.md 的导航及本 STATE。仅这四个文件属于本轮变更。`docs/V1.0` 相对 BASE_SHA 无变化；按 INVENTORY 逐项核对原始 99 份归档与源提交，路径、mode、blob 和大小全部一致，共 6,948,533 字节。已检查四份入口中的 19 个本地 Markdown 导航目标，均存在；`git diff --check` 和首个提交的暂存差异检查通过，暂存区仅含这四个文件，权限均为 `100644`。入口可定位阶段、授权、未决问题及下一步；未进行独立新会话恢复或人工验收。

提交前及首次推送前重新读取远端，`docs/replan` 均为 BASE_SHA，`main` 均为上述起点；没有发现并发变化。正常推送 D00-B01-01 后，重新 fetch 两个远端分支：`origin/docs/replan` 为 `2e2892709586a2a53abfc5cc65bcad1c3dcbc70d`，`origin/main` 仍为上述起点。按远端提交读取根 README.md、AGENTS.md、docs/README.md 和 docs/STATE.md，四份内容均与本地入口提交逐字节一致。D00-B01 的“入口缺失”已补齐并核验；前轮远端工具拦截原因仍未诊断。本核验记录写入时自身尚待正常提交、推送并回读，最终 HEAD 以交付回执为准。

## D00 人工验收与当前限制

用户明确以 `2333d7c672de71d07c26ebe246c4517967d4616a` 为基线验收 D00 通过，决定记录见 [GOV-002](DECISIONS.md)。D00-B01 的入口缺失已解决；前轮远端工具拦截的原因仍未诊断。D00 验收不等于独立新会话恢复已实测，也不扩大旧文档正文的阅读覆盖。

本检查点只同步验收决定、状态和必要入口说明；没有 D01、业务开发或合并 main 的授权。验收记录提交及其远端回读结果由 Git 和本轮交付回执提供，不预写尚未发生的发布结果。

## 阅读覆盖与其他限制

[INVENTORY](workspace/INVENTORY.md)保存完整映射和覆盖。D00 只核对元数据；旧 INDEX 的 1–100 行用于识别历史入口，其余 98 份正文本轮未读。没有全量扫描历史正文内链、锚点或外部 URL，不声称全部有效；原始同目录关系保留，旧路径可据源提交和映射定位。

最初的远端 API 操作中，用户本地工作区未挂载，未检查本地未提交改动，也未同步或修改本地；D00-B01 修复轮已按上节实际核验本地仓库。D00-B01 修复轮当时没有业务运行验证或独立人工评审；本次用户验收不推定这些验证已补做。

## 当前停点与下一步

本轮只需完成 D00-ACCEPT-01 的文档检查点闭环。完成后下一项已授权工作为无，停在 D00 已验收停点；后续动作等待用户另行明确授权。

D01 仅为后续候选，须用户另行明确授权后才能开始。“继续”不越过此停点；不合并 main、不生成审计结论、功能取舍、开发任务包或业务实现。
