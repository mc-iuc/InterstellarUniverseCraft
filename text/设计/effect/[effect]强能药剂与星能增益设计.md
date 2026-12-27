# 效果：强能药剂与星能增益设计规格

> 整理日期：2026-12-23
> 状态：**已实现（2026-12-23），待游戏内实测**
> 实现：`effect/EnergyRegenSurgeEffect.java`、`effect/EnergyCapBreakthroughEffect.java`、`effect/EnergyRegenSustainedEffect.java`、`item/EnergyPotionItem.java`、`energy/StarEnergy.java`、`mixin/StatusEffectNameMixin.java`、`InterstellarUniverseCraftClient.java`

---

## 一、概述

强能药剂体系重构为 **3 类 × A/B/C = 9 种药剂**，对应 **3 类 × I/II/III = 3 个可分级 Buff**。
药剂名一律用 **A/B/C**，Buff 名一律用 **I/II/III**；等级由 `StatusEffectInstance` 的 `amplifier` 0/1/2 表示。
旧版 `potent_energy_potion` 与 `energy_regen_boost` 已彻底删除（文件、注册、翻译、模型、贴图均移除）。

---

## 二、3 个 Buff（纯标记效果，逻辑在客户端 STE tick）

| ID | 中文名 | 英文名 | 类型 | 颜色 | 等级含义（amplifier 0/1/2 = I/II/III） | 图标 |
| --- | --- | --- | --- | --- | --- | --- |
| `energy_regen_surge` | 能量恢复效率暴增 | Energy Regen Surge | 有益 BENEFICIAL | 橙红 `#FF6B35` | 恢复速率 **10 / 25 / 40** 每秒 | `textures/mob_effect/energy_regen_surge.png`（18×18，橙红闪电） |
| `energy_cap_breakthrough` | 能量恢复上限突破 | Energy Cap Breakthrough | 有益 BENEFICIAL | 紫色 `#B06BFF` | STE 上限 **+40 / +100 / +200**（基础上限 200 → 240 / 300 / 400） | `textures/mob_effect/energy_cap_breakthrough.png`（18×18，紫色向上箭头突破横条） |
| `energy_regen_sustained` | 能量恢复持续提升 | Energy Regen Sustained | 有益 BENEFICIAL | 青蓝 `#33CCFF` | 恢复速率 **8 / 11 / 15** 每秒 | `textures/mob_effect/energy_regen_sustained.png`（18×18，青蓝循环箭头 + 加号） |

- 3 个效果类均为 `StatusEffect` 子类，**纯标记**，不重写 `applyUpdateEffect` / `canApplyUpdateEffect`。
- 名称带等级：`mixin/StatusEffectNameMixin.java` 注入 `AbstractInventoryScreen#getStatusEffectDescription`，对上述 3 个效果按 `amplifier` 钳制到 0~2 后拼接翻译键 `effect.interstellar-universe-craft.<id>.<1|2|3>`，直接返回完整名称（避免原版对 amplifier 0 不显示、amplifier 1 显示 II 的错位）。
- 翻译：`zh_cn.json` 与 `ModLangGenerator.java`（datagen → `en_us.json`）各 9 条等级名称（`.1` / `.2` / `.3`），另各 3 条无等级基础名。

---

## 三、9 种药剂

物品类统一为可配置的 `item/EnergyPotionItem.java`：
构造参数 `(Settings settings, StatusEffect effect, int amplifier, int durationTicks)`；
`UseAction.DRINK`、`getMaxUseTime = 32` 刻；`finishUsing` 在服务端施加
`new StatusEffectInstance(effect, durationTicks, amplifier, false, true, true)`；非创造模式消耗 1 个。

| 物品 ID | 中文名 | 英文名 | Buff | amplifier | 时长 |
| --- | --- | --- | --- | --- | --- |
| `potent_energy_potion_excitation_a` | 强能药剂·兴奋型 A | Potent Energy Potion (Excitation A) | `energy_regen_surge` | 0 (I) | 120 刻 (6s) |
| `potent_energy_potion_excitation_b` | 强能药剂·兴奋型 B | Potent Energy Potion (Excitation B) | `energy_regen_surge` | 1 (II) | 120 刻 (6s) |
| `potent_energy_potion_excitation_c` | 强能药剂·兴奋型 C | Potent Energy Potion (Excitation C) | `energy_regen_surge` | 2 (III) | 120 刻 (6s) |
| `potent_energy_potion_breakthrough_a` | 强能药剂·突破型 A | Potent Energy Potion (Breakthrough A) | `energy_cap_breakthrough` | 0 (I) | 1200 刻 (60s) |
| `potent_energy_potion_breakthrough_b` | 强能药剂·突破型 B | Potent Energy Potion (Breakthrough B) | `energy_cap_breakthrough` | 1 (II) | 1200 刻 (60s) |
| `potent_energy_potion_breakthrough_c` | 强能药剂·突破型 C | Potent Energy Potion (Breakthrough C) | `energy_cap_breakthrough` | 2 (III) | 1200 刻 (60s) |
| `potent_energy_potion_sustained_a` | 强能药剂·持续型 A | Potent Energy Potion (Sustained A) | `energy_regen_sustained` | 0 (I) | 600 刻 (30s) |
| `potent_energy_potion_sustained_b` | 强能药剂·持续型 B | Potent Energy Potion (Sustained B) | `energy_regen_sustained` | 1 (II) | 1200 刻 (60s) |
| `potent_energy_potion_sustained_c` | 强能药剂·持续型 C | Potent Energy Potion (Sustained C) | `energy_regen_sustained` | 2 (III) | 2400 刻 (120s) |

- 9 个物品均已注册到 `ModItems.java`、加入 `ModItemGroups.MISC`（杂物/星能药剂分组）、登记 `ModItemModelGenerator`、补齐中英文翻译与 9 张 16×16 贴图（`textures/item/potent_energy_potion_*.png`，3 类底色 + A/B/C 右上角标；当前为**待定占位**，左上角带 3 像素黑点）。

---

## 四、STE 系统改造

### 4.1 `energy/StarEnergy.java`
- 保留 `BASE_MAX = 200`；移除固定 `MAX`，改为动态上限：
  - `getMax() = BASE_MAX + capBonus`
  - `set(value)` 按 `[0, getMax()]` 钳制；`get()` / `add()` 签名不变
  - `setCapBonus(int bonus)`：`bonus` 取 `max(0, bonus)`，设置后立即按新上限重新钳制 `current`（效果到期自动截断超出 200 的部分）
- `mixin/StarEnergyHudMixin.java` 的填充比例与 `当前/上限` 文本改用 `StarEnergy.getMax()`。

### 4.2 客户端 STE 恢复 tick（`InterstellarUniverseCraftClient.java`）
- **速率取最高、不叠乘**：
  - 基础 `5` 每秒
  - `energy_regen_surge` I/II/III → `10 / 25 / 40`
  - `energy_regen_sustained` I/II/III → `8 / 11 / 15`
  - `rate = max(5, surge, sustained)`
- **浮点累加器**：每刻 `steAccumulator += rate / 20.0f`，取整部分 `StarEnergy.add(whole)`，`steAccumulator -= whole` 保留余数。
- **上限加成**：每刻检测 `energy_cap_breakthrough` 的 amplifier → `0/1/2 → +40/+100/+200`，调用 `StarEnergy.setCapBonus(...)`；无该效果时 `setCapBonus(0)`。**即使 G/H 蓄力暂停恢复，上限检测仍每刻执行**。
- 其余不变：G/H 蓄力期间暂停自然恢复（累加器余数保留不清零）；死亡清除状态；蓄力扣费与失败返还逻辑不动。

---

## 五、叠加与边界规则

1. **兴奋型与持续型**同属速率加成：取最高值生效，不叠乘；同类型不同等级并存取最高等级。
2. **突破型**可与任意速率型叠加；到期后超出 200 的 STE 自动截断到 200。
3. **G/H 蓄力期间**仍暂停 STE 自然恢复（三类药剂都不改变该规则）。
4. **不同等级覆盖**：高等级覆盖低等级；低等级不覆盖、不刷新高等级（沿用原版 `StatusEffectInstance#upgrade`：低等级更长时长只作为 hiddenEffect 不改变当前生效等级与时长）。

---

## 六、预期联动

- **突破型 III（上限 400）+ 兴奋型 III（40/秒）**：6 秒内可灌入 `40 × 6 = 240` 点 STE，全程不超过 400 上限，不会被 200 截断。
- 突破型到期（或死亡/效果结束）后，若当前 STE > 200，下一次 tick 立即截断到 200。

---

## 七、实现文件清单

| 文件 | 说明 |
| --- | --- |
| `effect/EnergyRegenSurgeEffect.java` | [能量恢复效率暴增] 纯标记，橙红 `#FF6B35` |
| `effect/EnergyCapBreakthroughEffect.java` | [能量恢复上限突破] 纯标记，紫色 `#B06BFF` |
| `effect/EnergyRegenSustainedEffect.java` | [能量恢复持续提升] 纯标记，青蓝 `#33CCFF` |
| `effect/ModEffects.java` | 注册 3 个新效果，删除 `ENERGY_REGEN_BOOST` |
| `item/EnergyPotionItem.java` | 可配置药剂类（效果 / 等级 / 时长） |
| `item/ModItems.java` | 注册 9 种强能药剂，删除旧 `POTENT_ENERGY_POTION` |
| `item/ModItemGroups.java` | 9 种药剂加入 `MISC` 物品组 |
| `gen/ModLangGenerator.java` | 3 个效果基础名 + 9 条等级名 + 9 个物品英文名 |
| `gen/ModItemModelGenerator.java` | 9 个物品模型注册 |
| `assets/.../lang/zh_cn.json` | 3 个效果基础名 + 9 条等级名 + 9 个物品中文名 |
| `energy/StarEnergy.java` | 动态上限 `getMax()` / `setCapBonus()` |
| `InterstellarUniverseCraftClient.java` | STE 恢复速率取最高 + 浮点累加器 + 每刻上限检测 |
| `mixin/StarEnergyHudMixin.java` | HUD 改用 `StarEnergy.getMax()` |
| `mixin/StatusEffectNameMixin.java` | 3 个效果按 amplifier 显示 I/II/III |
| `resources/.../mixins.json` | 注册 `StatusEffectNameMixin`（client） |
| `textures/item/potent_energy_potion_*.png` | 9 张 16×16 药剂贴图（待定占位，左上角黑点） |
| `textures/mob_effect/energy_regen_*.png`、`energy_cap_breakthrough.png` | 3 张 18×18 效果图标 |

已删除：`item/PotentEnergyPotionItem.java`、`effect/EnergyRegenBoostEffect.java`、旧 `potent_energy_potion.png`、旧模型 JSON、旧效果图标 `energy_regen_boost.png`、`[effect]能量回复速率提升效果设计.md`。

---

## 八、待验证

- [ ] 9 种药剂右键可正常喝完、非创造消耗 1 个、创造不消耗
- [ ] 兴奋 I/II/III = 10/25/40 每秒；持续 I/II/III = 8/11/15 每秒；基础 5
- [ ] 兴奋与持续同时存在取最高值，不叠乘
- [ ] 突破 I/II/III 上限 = 240/300/400；到期后超出 200 部分截断
- [ ] 突破 III + 兴奋 III 同时生效 6 秒内可恢复 240 点且不被 200 截断
- [ ] 效果名在物品栏效果列表显示 `I / II / III` 后缀
- [ ] G/H 蓄力期间不恢复，蓄力结束后恢复继续
