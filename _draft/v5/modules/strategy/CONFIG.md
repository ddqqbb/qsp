# Strategy｜配置与参数校验

[策略目录](README.md#functions) · [页面协议](README.md#http) · [数据分卷](../../database/STRATEGY.md#ownership) · [全局索引](../../01-INDEX.md#strategy)

[ST-07 组件目录与配置校验](#validate) · [ST-08 编辑信号树与权重](#structure) · [ST-09 设置买入限制与退出条件](#conditions)

源、应用快照与回测固定项共用 `StrategyConfig`。只在实际选用时核[运行适用性](APPLICATION.md#fix)。例如源策略可以保存 100 USDT 的金额止损，用到单笔预算 100 USDT 的运行时必须拒绝。

<a id="validate"></a>

## ST-07　组件目录与配置校验

### 编辑器从哪里取得字段

GET `S/components` 以 `kind?=INDICATOR / SIGNAL` 和翻页参数取 `Page<ComponentDescriptor>`。按种类、固定编号、算法版本稳定排序。前端按需读完所选范围，不能因某版本不在当前页就擅自替换。注册项由后端 `descriptors` 提供，编辑器就地提示，保存时由同一组服务端校验器裁决。

| 编号与展示名 | componentId | algorithmVersion | 实际输出 |
| --- | --- | --- | --- |
| IND-01 指数移动平均线 | `EMA` | `ema-r02` | 按固定起点递推的价格 |
| IND-02 简单移动平均线 | `SMA` | `sma-r01` | 连续窗口平均价格 |
| SIG-01 双均线多头 | `MA_ABOVE` | `ma-above-r01` | 短线严格高于长线 |
| SIG-02 前收盘价比较 | `PRICE_ABOVE_PREV_CLOSE` | `price-above-prev-close-r01` | 所选价格严格高于前收盘 |
| SIG-03 主动买入成交额占比 | `TAKER_BUY_QUOTE_RATIO` | `taker-buy-quote-ratio-r01` | 主动买入计价额比例达到阈值 |

- `ComponentDescriptor` 给 `code, kind, componentId, displayName, algorithmVersion, parameters[], requiredInputCapabilities[], outputs[], stateRequirement?, compatible, description?`。参数含 `fieldPath, type, required, description` 和适用的 `unit?, defaultValue?, bounds?, options?`，边界注明是否含端点。说明所需价格字段、成交额、位置及连续状态，输出说明数值有效性或信号三态。结构复杂的参数可以用专用表单。
- 编号用于查阅，与展示名称都不写入业务参数。一个编号对应一种组件，增加版本沿用编号。按 `componentId, algorithmVersion` 唯一注册。冲突时限制受影响项，不能以注册顺序选实现。公式、种子、允许起点、缺数或舍入语义有变化时区分算法版本。EMA 的版本明确包含首次 6N 及短历史语义。状态格式单独核实。
- 当前不再支持的已存版本照实显示并说明受限用途，不自动换版本。仅改基础信息走[独立校验范围](README.md#edit)。真实数据损坏与算法不支持分别报告。恢复时不能把不同起点、版本或输入的状态当作当前前态。

<a id="name"></a>

### 名称和说明

先核有效 Unicode，单行名称在去空白前拒绝 CR、LF、VT、FF、NEL、LS、PS。仅去两端 Unicode White_Space（十六进制 0009～000D、0020、0085、00A0、1680、2000～200A、2028、2029、202F、205F、3000）。结果须有 1～80 个码点。保留显示大小写和内部空格。`nameKey` 仅将 ASCII A～Z 转为 a～z，不合并空格，不作其他字符等价变换。[同交易对唯一](../../database/STRATEGY.md#source)。可选说明最多 2,000 个码点，可多行，不因名称去空白规则改写。存储不能无损表达的字符要明确报错。

### 完整校验次序

1. 严格读取原 JSON，逐层拒绝重复键、未知业务字段、非法编码、不匹配的类型、互斥字段和错误的缺省值。有限资源下先核原文及展开规模。不得先转为可吞掉重复键的对象或 JSONB。按[无损值](../../03-DATABASE.md#values)读取整数及十进制字符串，拒绝非有限值、空值、带单位文本及超出可准确处理范围的值。布尔不接受字符串替代。
2. 对含源信息的输入核名称和说明。`StrategyConfig` 恰含 `formatVersion="strategy-config-r01", signalGroup, opportunities, takeProfit, stopLoss` 五项。交易对、名称和说明在外层。配置不带资金、容量、运行身份或实际开关。格式标记和组件算法版本各自解析。
3. `StrategyConfigApi.validate(config)` 是纯校验。核[树、位置与组件](#structure)及全部版本，再按实际活动性核组合，最后核[机会和退出](#conditions)。应用固定也要核同一规则。无网络、无行情准备、不写库、不用真实账户。
4. 返回 `ValidationView={valid,issues[],reasons[]}`，每项 `fieldPath, code, itemId?, groupId?, message?`。按原路径和从零起的下标定位，节点身份可识别才给。例 `config.signalGroup.members[1].params.long.n`。向页面返回对应 `Reason`，可用 `data.issues` 传可靠原结果中的明细。尽量一次列出独立错误，超限说明尚未核完的范围。只有完整通过才给不可变、补齐合法缺省值的配置。

<a id="example"></a>

### 可直接对照的文件结构

以下为一项[策略文件](README.md#export)。数值保留字符串。新增源时只取本币项的名称、说明及 `config`。文件版本只说明封装格式。

```json
{
  "formatVersion": "strategy-library-r01",
  "strategies": [{
    "symbol": "BTCUSDT",
    "name": "趋势 A",
    "description": "形成根，短线高于长线",
    "config": {
      "formatVersion": "strategy-config-r01",
      "signalGroup": {
        "groupId": "g1",
        "operator": "AND",
        "members": [{
          "itemId": "i1",
          "enabled": true,
          "componentId": "MA_ABOVE",
          "algorithmVersion": "ma-above-r01",
          "position": {"kind": "FORMING"},
          "params": {
            "short": {"kind": "EMA", "algorithmVersion": "ema-r02", "n": "7", "field": "CLOSE"},
            "long": {"kind": "SMA", "algorithmVersion": "sma-r01", "n": "25", "field": "CLOSE"}
          }
        }]
      },
      "opportunities": [],
      "takeProfit": {"mode": "FIXED", "unit": "USDT", "target": "10.25"},
      "stopLoss": {"enabled": false}
    }
  }]
}
```

<a id="verify-validate"></a>

**验收**　名称「　Ab  c 」与「ab  c」同键，`ab c` 为另一键。末尾换行先拒绝。80 个合法码点可用，81 个拒绝。说明 2,001 个码点拒绝。名称竞争只有一个成功。完整新建遇不支持的版本、重复字段或未知组件时拒绝，不能因停用而忽略。示例导入后以同一配置再导出，精确值和语义不变。

<a id="structure"></a>

## ST-08　编辑信号树与权重

每项信号选择位置、参数、是否启用。可分组，子组先得出独立结果，再以一名成员参加父组。每组采用全部满足、任一满足或加权达标。

| 对象 | 字段和约束 |
| --- | --- |
| 根组 | `groupId, operator, members[], thresholdPercent?`。始终启用，无父权重。直接成员为叶或子组 |
| 子组 | 同组字段，加 `enabled, weightPercent?`。只能是根的直接成员，内部只放叶 |
| 叶 | `itemId, enabled, componentId, algorithmVersion, position, params, weightPercent?`。每项信号各有身份，重复使用同一算法也独立 |
| 位置 | `{kind:FORMING}` 取当前可知前缀，不能带 k。`{kind:CLOSED_OFFSET,k}` 的 k 为非负整数字符串，0 为最近应完成格。见[准确位置](INDICATORS.md#requirements) |

组 ID 与叶 ID 各自在整棵树内唯一，取非空稳定字符串。禁止环、共享可变节点、第三层组、自定义表达式或反向运算。只保留实际成员顺序。活动要求本项和祖先全部启用。每个活动组至少一个活动成员。停用组不强制具有活动成员或满足活动合计，仍核所有已存结构、版本和参数，重启用时重新验证。

- `AND / OR` 不带阈值，直接成员不带权重。组自身作为另一个加权组的成员时可有父权重。
- `WEIGHTED` 组给 `thresholdPercent`，大于 0 且不超过 100。直接活动成员的 `weightPercent` 各自为正，精确合计 100。非活动成员可保留合法正权重，暂不参加。切换逻辑要提交适用字段。不得自动归一化、重新分配、裁掉节点或合并相同信号。

| 信号 | `params` | 校验边界 |
| --- | --- | --- |
| `MA_ABOVE` | `short, long` 各为 `{kind,algorithmVersion,n,field?}` | `kind=EMA / SMA`，版本对应上表，n 为正整数。字段 `OPEN / HIGH / LOW / CLOSE`，省略才取 CLOSE。两侧可混用，独立选择参数，使用同一个位置 |
| `PRICE_ABOVE_PREV_CLOSE` | `{}` | 固定取紧邻前一完成根，不能填额外偏移或阈值作为前价 |
| `TAKER_BUY_QUOTE_RATIO` | `thresholdPercent` | 0 至 100，含两端。用同一根计价成交额 |

<a id="verify-structure"></a>

**验收**　父组内子组权重 60、另一叶 40，子组内部两叶各 50 合法。把内部两个 50 直接加到父组应检出。直接活动权重和 99.999 不合格。所有成员停用、组内重复叶 ID、形成根同时给偏移或停用叶参数非法均拒绝。双均线周期相等允许，不能自动调整长短线。

<a id="conditions"></a>

## ST-09　设置买入限制与退出条件

### 买入前的六项可选限制

`opportunities` 为 `{kind,enabled,params}` 数组。下列每类至多一项，停用也核参数和重复。可空。启用项均须满足，信号达标不代替资金、容量、费用、风险和实际订单核验。

| 类型 | 参数 | 约束及含义 |
| --- | --- | --- |
| `COOLDOWN` | `durationSeconds` | 正秒数，按首成交计算冷却 |
| `BAR_INTERVAL` | `bars` | 正整数，按固定 15 分钟格计算间隔 |
| `CURRENT_BUCKET_MAX` | `max` | 正整数，每个固定时段的笔数上限 |
| `ROLLING_MAX` | `minutes, max` | 正分钟数，正整数上限。滚动左端不计，跨整点不清零 |
| `MIN_PRICE_GAP` | `gap` | 正价差，USDT/基础币，等于边界允许 |
| `NEARBY_MAX` | `radius, max` | 非负半径，USDT/基础币，正整数上限。距离等于半径计入 |

秒数乘 1,000,000，分钟数乘 60,000,000，须精确得到可表示的整数微秒。格数、笔数必须为整数。例 12:14:59 到 12:15:00 跨一格，但只过了一秒。参数不记录实际首成交时间、当前计数、均价或在途占用。实际判断另按逻辑买入去重核实。

### 退出条件

`unit` 只允许 `USDT / PERCENT`。金额用正的 USDT，百分数按人读的数值输入，1 代表 1%。只在需要比例的计算边界精确除以 100 一次，权重与占比阈值按百分数直接比较。

| 选择 | 字段 | 要求 |
| --- | --- | --- |
| `takeProfit.mode=FIXED` | `unit, target` | 单目标大于 0，盈利百分数不设额外 100% 上限。不得混入激活、底线或回吐字段 |
| `takeProfit.mode=TRAILING` | `unit, activation, floor, drawdown` | 同一单位，0 < 最低盈利 floor < 激活盈利 activation。回吐 `{kind,value}` 二选一。AMOUNT 为正 USDT，RATE 为大于 0 小于 100 的百分数 |
| `stopLoss` | `enabled, unit?, loss?` | 默认关闭。开启给正的亏损额或大于 0 小于 100 的百分数。关闭可不带参数，保留时两项齐全且合法，关闭期间不生成止损计划 |

配置保留原值，浮动回吐的金额单位不随激活单位改变。使用时另核[金额止损与预算](APPLICATION.md#fix)，实际份额再按当时适用的成本、费用和规则换算。源中不保存运行峰值、实际止损限价或成交保证。

<a id="verify-conditions"></a>

**验收**　零半径合法，零价差不合法。冷却 0.000001 秒正好一微秒，0.0000001 秒拒绝。重复同类即使一项停用也拒绝。固定盈利 120% 合法，回吐比例或止损比例 100% 不合法。最低盈利等于激活值、关闭止损但只提供单位均拒绝。
