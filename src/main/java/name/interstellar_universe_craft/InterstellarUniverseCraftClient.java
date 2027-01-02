package name.interstellar_universe_craft;

import name.interstellar_universe_craft.block.ModBlocks;
import name.interstellar_universe_craft.client.ElementPanelHud;
import name.interstellar_universe_craft.client.screen.IntegrationForgeTableScreen;
import name.interstellar_universe_craft.client.screen.ScrollRepairTableScreen;
import name.interstellar_universe_craft.client.screen.StarGazingTableScreen;
import name.interstellar_universe_craft.client.screen.StarStorageTableScreen;
import name.interstellar_universe_craft.screen.ModScreenHandlers;
import name.interstellar_universe_craft.client.IntegrationRangePreview;
import name.interstellar_universe_craft.block.entity.ModBlockEntities;
import name.interstellar_universe_craft.client.particle.StarGazingDispersingParticle;
import name.interstellar_universe_craft.client.particle.StarGazingStarlightParticle;
import name.interstellar_universe_craft.client.particle.StarStorageStarlightParticle;
import name.interstellar_universe_craft.effect.ModEffects;
import name.interstellar_universe_craft.particle.ModParticles;
import name.interstellar_universe_craft.enchantment.ModEnchantments;
import name.interstellar_universe_craft.enchantment.StarRadianceEnchantments;
import name.interstellar_universe_craft.energy.StarEnergy;
import name.interstellar_universe_craft.entity.ModEntities;
import name.interstellar_universe_craft.entity.client.MetalDomainRenderer;
import name.interstellar_universe_craft.entity.client.SulfurArrowRenderer;
import name.interstellar_universe_craft.client.render.RitualInputTableRenderer;
import name.interstellar_universe_craft.integration.IntegrationChargeState;
import name.interstellar_universe_craft.integration.IntegrationCooldown;
import name.interstellar_universe_craft.integration.IntegrationNetworking;
import name.interstellar_universe_craft.integration.IntegrationRegistry;
import name.interstellar_universe_craft.integration.ultimate.SulfurBowUltimate;
import name.interstellar_universe_craft.item.SulfurBowState;
import name.interstellar_universe_craft.item.SulfurBowItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.Map;

public class InterstellarUniverseCraftClient implements ClientModInitializer {
    // 星能（STE）自然恢复的浮点累加器：每刻 += rate/20，取整部分入账，余数保留
    private float steAccumulator = 0f;

    // G 键：锍曲弓按住蓄力（模式二）
    private static final KeyBinding CHARGE_STE = new KeyBinding(
            "key.interstellar-universe-craft.charge_ste",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.category.interstellar-universe-craft"
    );

    // H 键：释放集成大招（手持集成器 + 装备对应集成卡）
    private static final KeyBinding INTEGRATION_RELEASE = new KeyBinding(
            "key.interstellar-universe-craft.integration",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.category.interstellar-universe-craft"
    );

    // K 键：打开/关闭元素参数面板（P 为社交键，避免冲突）
    private static final KeyBinding ELEMENT_PANEL = new KeyBinding(
            "key.interstellar-universe-craft.element_panel",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "key.category.interstellar-universe-craft"
    );

    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.STAR_STORAGE_TABLE, RenderLayer.getTranslucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.STAR_GAZING_TABLE, RenderLayer.getTranslucent());
        // 仪式输入台使用 cutout 渲染层（贴图透明像素镂空）
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.RITUAL_INPUT_TABLE, RenderLayer.getCutout());
        // 棱镜使用 cutout 渲染层（贴图透明像素镂空）
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.PRISM, RenderLayer.getCutout());

        // 注册自定义箭矢渲染器
        EntityRendererRegistry.register(ModEntities.SULFUR_ARROW, SulfurArrowRenderer::new);
        // 注册锍金爆领域法阵渲染器
        EntityRendererRegistry.register(ModEntities.METAL_DOMAIN, MetalDomainRenderer::new);
        // 仪式输入台展示物品渲染器
        BlockEntityRendererRegistry.register(ModBlockEntities.RITUAL_INPUT_TABLE, RitualInputTableRenderer::new);

        KeyBindingHelper.registerKeyBinding(CHARGE_STE);
        KeyBindingHelper.registerKeyBinding(INTEGRATION_RELEASE);
        KeyBindingHelper.registerKeyBinding(ELEMENT_PANEL);

        // 元素参数面板（K 键开关的 HUD）
        ElementPanelHud.register();

        // 观星台 / 储星台 / 卷轴修补台 独立 GUI
        ScreenRegistry.register(ModScreenHandlers.STAR_GAZING_TABLE, StarGazingTableScreen::new);
        ScreenRegistry.register(ModScreenHandlers.STAR_STORAGE_TABLE, StarStorageTableScreen::new);
        ScreenRegistry.register(ModScreenHandlers.SCROLL_REPAIR_TABLE, ScrollRepairTableScreen::new);
        // 集成锻造台独立 GUI
        ScreenRegistry.register(ModScreenHandlers.INTEGRATION_FORGE_TABLE, IntegrationForgeTableScreen::new);

        // 观星台夜间星辉粒子 / 白天发散粒子 / 储星台环绕橙色粒子
        ParticleFactoryRegistry.getInstance().register(ModParticles.STAR_GAZING_STARLIGHT, StarGazingStarlightParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.STAR_GAZING_DISPERSING, StarGazingDispersingParticle.Factory::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.STAR_STORAGE_STARLIGHT, StarStorageStarlightParticle.Factory::new);

        // 本模组附魔书 tooltip 备注：星改 → 作用于[锍曲弓]；星芒 → 作用于[集成器]
        ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
            if (!stack.isOf(Items.ENCHANTED_BOOK)) return;
            Map<net.minecraft.enchantment.Enchantment, Integer> enchants = EnchantmentHelper.get(stack);
            boolean hasReform = enchants.containsKey(ModEnchantments.STAR_REFORM_BEAM_CONVERGENCE);
            boolean hasRadiance = false;
            for (net.minecraft.enchantment.Enchantment e : enchants.keySet()) {
                if (StarRadianceEnchantments.isStarRadiance(e)) {
                    hasRadiance = true;
                    break;
                }
            }
            if (hasReform) {
                lines.add(Text.translatable("tooltip.interstellar-universe-craft.star_reform_enchanted_book.note")
                        .formatted(Formatting.GRAY));
            }
            if (hasRadiance) {
                lines.add(Text.translatable("tooltip.interstellar-universe-craft.star_radiance_enchanted_book.note")
                        .formatted(Formatting.GRAY));
            }
        });

        // 锍曲弓模型谓词：
        // 原版 pulling / pull 只对 minecraft:bow 注册，自定义弓需要自己注册，否则右键蓄力不会切换模型
        ModelPredicateProviderRegistry.register(
                name.interstellar_universe_craft.item.ModItems.INTEGRATOR_SULFUR_BOW,
                new Identifier("pulling"),
                (stack, world, entity, seed) -> entity != null && entity.isUsingItem() && entity.getActiveItem() == stack ? 1.0f : 0.0f);
        ModelPredicateProviderRegistry.register(
                name.interstellar_universe_craft.item.ModItems.INTEGRATOR_SULFUR_BOW,
                new Identifier("pull"),
                (stack, world, entity, seed) -> {
                    if (entity == null) return 0.0f;
                    return entity.getActiveItem() != stack ? 0.0f : (stack.getMaxUseTime() - entity.getItemUseTimeLeft()) / 20.0f;
                });
        // g_charge —— G 键蓄力进度（0~1），驱动拉弓蓄力贴图
        // 每把锍曲弓按槽位独立记录状态；只有当前主手拿着的那把弓显示蓄力进度
        ModelPredicateProviderRegistry.register(
                name.interstellar_universe_craft.item.ModItems.INTEGRATOR_SULFUR_BOW,
                new Identifier(InterstellarUniverseCraft.MOD_ID, "g_charge"),
                (stack, world, entity, seed) -> {
                    PlayerEntity player = MinecraftClient.getInstance().player;
                    if (player != null && player.getMainHandStack() == stack) {
                        SulfurBowState.State st = SulfurBowState.get(player, SulfurBowState.mainHandSlot(player));
                        if (st.gCharging) {
                            return Math.min(1.0f, st.gChargeTicks / (float) SulfurBowState.G_CHARGE_TICKS);
                        }
                    }
                    return 0.0f;
                });
        // charged_shots —— 充能状态下剩余发射次数，映射到 0~1：displayShots/4 = 0.25 / 0.5 / 0.75
        // 注意：ModelPredicateProvider 的返回值会被 MathHelper.clamp 到 [0,1]，不能直接返回 1/2/3（会被钳成 1）
        // 只读取当前手持的这把弓所在槽位的状态，避免另一把弓继承充能显示
        ModelPredicateProviderRegistry.register(
                name.interstellar_universe_craft.item.ModItems.INTEGRATOR_SULFUR_BOW,
                new Identifier(InterstellarUniverseCraft.MOD_ID, "charged_shots"),
                (stack, world, entity, seed) -> {
                    PlayerEntity player = MinecraftClient.getInstance().player;
                    if (player != null) {
                        int slot = SulfurBowState.slotForStack(player, stack);
                        if (slot >= 0) {
                            SulfurBowState.State st = SulfurBowState.get(player, slot);
                            if (st.isCharged()) return st.displayShots / 4.0f;
                        }
                    }
                    return 0.0f;
                });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            PlayerEntity player = client.player;
            if (player == null || client.world == null) return;

            // K 键：打开/关闭元素参数面板
            if (ELEMENT_PANEL.wasPressed()) {
                ElementPanelHud.toggle();
            }

            int heldSlot = SulfurBowState.mainHandSlot(player);
            SulfurBowState.State st = SulfurBowState.get(player, heldSlot);
            IntegrationChargeState.State ic = IntegrationChargeState.get(player);

            // 死亡：清除所有状态（死亡不保留）
            if (player.isDead()) {
                SulfurBowState.clear(player);
                IntegrationChargeState.clear(player);
                return;
            }

            // STE 上限加成（[能量恢复上限突破]）：每刻检测，即使 G/H 蓄力暂停恢复也照常执行
            // amplifier 0/1/2 → I/II/III → +40 / +100 / +200；无该效果时归零，到期自动把超出 200 的 STE 截断
            int capBonus = 0;
            StatusEffectInstance capEffect = player.getStatusEffect(ModEffects.ENERGY_CAP_BREAKTHROUGH);
            if (capEffect != null) {
                int capAmp = MathHelper.clamp(capEffect.getAmplifier(), 0, 2);
                capBonus = capAmp == 0 ? 40 : (capAmp == 1 ? 100 : 200);
            }
            StarEnergy.setCapBonus(capBonus);

            // H 键：长按蓄力释放集成大招（客户端蓄力并持续扣 STE，蓄满后发 C2S 包由服务端校验执行）
            ItemStack mainHand = player.getMainHandStack();
            IntegrationRegistry.Entry entry = IntegrationRegistry.get(mainHand.getItem());
            long integrationCooldown = entry == null ? 0
                    : IntegrationCooldown.getRemainingTicks(player.getUuid(), player.getWorld().getTime(), entry.integrator());
            boolean hChargingAllowed = entry != null
                    && entry.ultimate().chargeTicks() > 0
                    && INTEGRATION_RELEASE.isPressed()
                    && IntegrationNetworking.hasCardEquipped(player, entry.card())
                    && integrationCooldown <= 0;
            // 按下 H 时的反馈（未装备卡 / 集成冷却中）
            if (INTEGRATION_RELEASE.wasPressed() && entry != null && entry.ultimate().chargeTicks() > 0
                    && !IntegrationNetworking.hasCardEquipped(player, entry.card())) {
                // 未装备对应集成卡：交给服务端提示（服务端会先校验卡，不会释放）
                ClientPlayNetworking.send(IntegrationNetworking.RELEASE_CHANNEL, PacketByteBufs.empty());
            } else if (INTEGRATION_RELEASE.wasPressed() && entry != null && entry.ultimate().chargeTicks() > 0
                    && integrationCooldown > 0) {
                // 大招效果存续期间提示「正在释放中」，其余冷却时间提示剩余秒数
                if (entry.ultimate().isCasting(player)) {
                    player.sendMessage(Text.translatable("message.interstellar-universe-craft.integration.casting"), true);
                } else {
                    player.sendMessage(Text.translatable("message.interstellar-universe-craft.integration.cooldown",
                            (integrationCooldown + 19) / 20), true);
                }
            }
            if (hChargingAllowed) {
                if (!ic.charging) {
                    ic.charging = true;
                    ic.ticks = 0;
                    ic.spent = 0;
                }
                ic.ticks++;
                int totalTicks = entry.ultimate().chargeTicks();
                int totalCost = entry.ultimate().steCost();
                // 按进度持续扣 STE：第 ticks 刻累计应扣 ceil(cost * ticks / totalTicks)
                int targetSpent = (int) Math.ceil(totalCost * (double) ic.ticks / totalTicks);
                int delta = targetSpent - ic.spent;
                if (delta > 0) {
                    if (StarEnergy.get() >= delta) {
                        StarEnergy.add(-delta);
                        ic.spent += delta;
                    } else {
                        // STE 不足：蓄力失败，返还已扣
                        StarEnergy.add(ic.spent);
                        resetIntegrationCharge(ic);
                    }
                }
                if (ic.charging && ic.ticks >= totalTicks) {
                    // 蓄满：发送释放包；冷却由服务端记在集成上，冷却视觉显示在对应集成卡上
                    ClientPlayNetworking.send(IntegrationNetworking.RELEASE_CHANNEL, PacketByteBufs.empty());
                    player.getItemCooldownManager().set(entry.card(),
                            entry.ultimate().effectiveCooldownTicks(player));
                    resetIntegrationCharge(ic);
                }
            } else if (ic.charging) {
                // 松开 H / 切换物品 / 无卡 / 冷却中：取消蓄力，返还已扣
                StarEnergy.add(ic.spent);
                resetIntegrationCharge(ic);
            }

            // 按住 H 蓄力期间：以玩家为圆心绘制领域覆盖范围粒子圆圈（仅视觉预览）
            if (ic.charging && entry != null && entry.ultimate() instanceof SulfurBowUltimate) {
                IntegrationRangePreview.tick(player);
            }

            // 星能自然恢复：速率取最高、不叠乘
            // base = 5；[能量恢复效率暴增] I/II/III = 10/25/40；[能量恢复持续提升] I/II/III = 8/11/15
            // G / H 蓄力期间暂停累加（保留余数不清零）
            if (!st.gCharging && !ic.charging) {
                float rate = 5.0f;
                StatusEffectInstance surge = player.getStatusEffect(ModEffects.ENERGY_REGEN_SURGE);
                if (surge != null) {
                    int amp = MathHelper.clamp(surge.getAmplifier(), 0, 2);
                    rate = Math.max(rate, amp == 0 ? 10.0f : (amp == 1 ? 25.0f : 40.0f));
                }
                StatusEffectInstance sustained = player.getStatusEffect(ModEffects.ENERGY_REGEN_SUSTAINED);
                if (sustained != null) {
                    int amp = MathHelper.clamp(sustained.getAmplifier(), 0, 2);
                    rate = Math.max(rate, amp == 0 ? 8.0f : (amp == 1 ? 11.0f : 15.0f));
                }
                steAccumulator += rate / 20.0f;
                int whole = (int) steAccumulator;
                if (whole > 0) {
                    StarEnergy.add(whole);
                    steAccumulator -= whole;
                }
            }

            // 逐刻处理所有槽位的状态（每把弓独立 CD / 充能倒计时）
            for (java.util.Map.Entry<Integer, SulfurBowState.State> e : SulfurBowState.all(player).entrySet()) {
                SulfurBowState.State s = e.getValue();
                // CD 倒计时（冷却遮罩由 DrawContextCooldownMixin 按每把弓的槽位状态单独绘制）
                // 大招「锍金爆领域」存续期间 G 技能无 CD：已有 CD 不倒计时
                if (s.cooldownTicksLeft > 0 && !SulfurBowUltimate.isDomainActive(player)) {
                    s.cooldownTicksLeft--;
                }

                // 充能状态倒计时（15s）：到时结束充能、进入 CD
                if (s.charged) {
                    s.chargedTicksLeft--;
                    if (s.chargedTicksLeft <= 0) {
                        endCharge(player, s);
                    }
                }

                // 切换到别的槽位：遗留在旧槽位上的 G 蓄力视为取消，返还已扣 STE
                if (e.getKey() != heldSlot && s.gCharging) {
                    StarEnergy.add(s.gSpent);
                    resetGCharge(s);
                }
            }

            // 是否手持锍曲弓
            ItemStack held = player.getMainHandStack();
            boolean holdingBow = held != null && held.getItem() instanceof SulfurBowItem;

            // 同一槽位里的弓被换成附魔等级不同的弓：原充能作废（避免未附魔弓继承聚合充能）
            if (st.charged && EnchantmentHelper.getLevel(ModEnchantments.STAR_REFORM_BEAM_CONVERGENCE, held) != st.chargeLevel) {
                st.charged = false;
                st.shotsLeft = 0;
                st.displayShots = 0;
                st.chargedTicksLeft = 0;
                st.chargeLevel = 0;
            }

            // 模式二：按住 G 蓄力
            if (holdingBow && CHARGE_STE.isPressed() && !st.inCooldown() && !st.charged) {
                st.gCharging = true;
                // 一边蓄力一边扣 STE：每刻扣 1，严格走满 34 刻；蓄满时再补扣 1 使总额 = 35
                int perTick = 1;
                if (StarEnergy.get() >= perTick) {
                    StarEnergy.add(-perTick);
                    st.gSpent += perTick;
                    st.gChargeTicks++;
                } else {
                    // STE 扣到 0 仍未蓄满 → 失败，返还已扣
                    StarEnergy.add(st.gSpent);
                    resetGCharge(st);
                }

                // 蓄满 34 刻：按附魔「星改·光束聚合」等级补扣到总额（0/I=35, II=40, III=45），进入充能状态
                if (st.gChargeTicks >= SulfurBowState.G_CHARGE_TICKS && st.gCharging) {
                    int level = EnchantmentHelper.getLevel(ModEnchantments.STAR_REFORM_BEAM_CONVERGENCE, held);
                    int totalCost = SulfurBowState.gChargeCostFor(level);
                    int remain = totalCost - st.gSpent;
                    if (remain > 0) StarEnergy.add(-remain);
                    st.chargeLevel = level;
                    st.charged = true;
                    st.chargedTicksLeft = SulfurBowState.CHARGED_DURATION;
                    // 有附魔：只射 1 束聚合光束；无附魔：原 3 发连射
                    int shots = level >= 1 ? 1 : SulfurBowState.CHARGED_SHOTS;
                    st.shotsLeft = shots;
                    st.displayShots = shots;
                    resetGCharge(st);
                }
            } else if (st.gCharging) {
                // 松开 G：取消蓄力，返还已扣
                StarEnergy.add(st.gSpent);
                resetGCharge(st);
            }
        });
    }

    private void resetIntegrationCharge(IntegrationChargeState.State ic) {
        ic.charging = false;
        ic.ticks = 0;
        ic.spent = 0;
    }

    private void resetGCharge(SulfurBowState.State st) {
        st.gCharging = false;
        st.gChargeTicks = 0;
        st.gSpent = 0;
    }

    private void endCharge(PlayerEntity player, SulfurBowState.State st) {
        st.charged = false;
        st.shotsLeft = 0;
        st.displayShots = 0;
        st.chargedTicksLeft = 0;
        // 大招「锍金爆领域」存续期间 G 充能结束不产生 CD
        int cd = SulfurBowUltimate.isDomainActive(player) ? 0
                : StarRadianceEnchantments.scaleCooldown(player, SulfurBowState.cooldownFor(st.chargeLevel));
        st.cooldownTicksLeft = cd;
        st.cooldownTotalTicks = cd;
        st.chargeLevel = 0;
    }
}
