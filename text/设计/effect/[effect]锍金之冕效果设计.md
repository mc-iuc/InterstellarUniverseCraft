# 效果：[锍金之冕] 设计规格

> 整理日期：2026-12-27
> 状态：**已实现（2026-12-25），待游戏内实测**
> 关联：
> - 实现于 `effect/SulfurMetalCrownEffect.java`（纯标记）+ `effect/SulfurMetalCrownUtil.java` + `mixin/SulfurMetalCrownDamageMixin.java`
> - 来源装备：锍金之冕（`item/SulfurMetalCrownItem.java`），见 `../锍金之冕设计.md`
> - 金属性伤害公式见 `../集成器/锍曲弓设计.md` 与 `element/ElementDamage.java`

---

## 一、定位

- **效果 ID**：`sulfur_metal_crown`（中文名：[锍金之冕] / 英文：Sulfur Metal Crown）
- **类型**：有害（HARMFUL）
- **颜色**：深橙金 `#E8A317`（0xE8A317）
- **图标**：`textures/mob_effect/sulfur_metal_crown.png`（18×18，金冠）
- **定位**：锍金之冕的基础加成 debuff，削弱目标的金属性抗性
- **触发来源**：佩戴锍金之冕（Trinkets 冠冕槽 `crown/crown`）的实体，以**任意伤害来源**命中目标后触发

---

## 二、效果行为

### 2.1 金属性抗性削减

- 带有 [锍金之冕] 的目标，其**金属性抗性 R 直接减少 30%**（`RESISTANCE_REDUCTION = 0.30`）
- 最低减到 0，不为负：`MR_eff = max(0, MR − 0.30) × (1 − MP)`
- 代入现有伤害公式：`T = B × (1 + D) × [1 − R × (1 − P)] × (1 + V) × C × M` 中的 R 取削减后的值
- 仅影响**金属性（金 M）**伤害结算；其他元素不变
- 实现位置：`element/ElementDamage.java`，当 `element == ElementType.METAL` 且 `SulfurMetalCrownUtil.hasDebuff(target)` 时执行 `resistance = Math.max(0.0f, resistance - 0.30f)`

### 2.2 施加范围与冷却

- 触发时机：佩戴者命中目标且 `LivingEntity.damage` 成功结算后（`mixin/SulfurMetalCrownDamageMixin` 注入 `RETURN`，服务端执行）
- 范围：以**佩戴者**为中心，半径 **10 格**（`RADIUS = 10.0`）内所有**除佩戴者自身以外**的存活、非旁观生物
- 持续：**15 秒**（`DEBUFF_DURATION = 300` 刻），重复施加刷新持续时间
- 触发冷却：**15 秒**（`TRIGGER_COOLDOWN = 300` 刻），按佩戴者 UUID 记录世界刻；冷却期间命中不再触发
- 施加时 `ambient = false, showParticles = true, showIcon = true`

---

## 三、与其他系统的关系

| 系统 | 关系 |
| --- | --- |
| 锍金之冕 | 佩戴者触发该 debuff；冠冕暂时无法附魔，只能自然携带星芒附魔 |
| 金属性伤害（锍曲弓、金爆、锍金爆附加等） | 结算时读取目标的金属性抗性 R，受本 debuff 的 −30% 影响 |
| [金爆] / [锍金爆] | 提供金属性易伤 MV（+20% / +80%），与本 debuff 的抗性削减分别作用于 R 与 V 两个乘区，互不替代 |

---

## 四、状态流转

```
佩戴锍金之冕的实体命中目标（任意伤害来源）
   │ 触发冷却（15 秒）结束
   ▼
以佩戴者为中心 10 格内所有其他存活生物
   │ 施加 [锍金之冕] 15 秒
   ▼
[锍金之冕] 持续期间：
   - 目标金属性抗性 R = max(0, MR − 0.30)
   - 金属性伤害按 MR_eff = max(0, MR − 0.30) × (1 − MP) 结算
   │ 持续结束
   ▼
   [无效果]
```

---

## 五、实现文件

| 文件 | 作用 |
| --- | --- |
| `effect/SulfurMetalCrownEffect.java` | 效果类（纯标记）：`HARMFUL`，颜色 `0xE8A317` |
| `effect/SulfurMetalCrownUtil.java` | 佩戴判定（`isWearingCrown`）、范围施加 debuff（`onDamageDealt` / `applyDebuffAround`）、15 秒触发冷却、抗性削减常量 `RESISTANCE_REDUCTION = 0.30` |
| `effect/ModEffects.java` | 注册 `SULFUR_METAL_CROWN`（`sulfur_metal_crown`） |
| `mixin/SulfurMetalCrownDamageMixin.java` | 注入 `LivingEntity.damage` RETURN，佩戴者命中目标时触发 |
| `element/ElementDamage.java` | 金属性伤害结算时按 `max(0, MR − 0.30)` 应用抗性削减 |
| `gen/ModLangGenerator.java` / `zh_cn.json` | 英文 `Sulfur Metal Crown` / 中文 `锍金之冕`（效果名与物品名共用翻译键） |
| `textures/mob_effect/sulfur_metal_crown.png` | 18×18 图标：金冠 |

---

## 六、待验证

- [ ] 游戏内实测：佩戴冠冕以任意伤害来源命中目标后，周围 10 格内其他存活生物获得 [锍金之冕] 15 秒
- [ ] 触发冷却 15 秒内再次命中不刷新、不重复施加
- [ ] 金属性抗性 R 减少 30% 且最低为 0（R < 0.30 时不出现负抗性）
- [ ] 仅金属性伤害受影响，其他元素伤害不变
