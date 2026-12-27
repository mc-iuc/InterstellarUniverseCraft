package name.interstellar_universe_craft.client;

import name.interstellar_universe_craft.element.ElementAttributes;
import name.interstellar_universe_craft.element.ElementPanelNetworking;
import name.interstellar_universe_craft.element.ElementParameter;
import name.interstellar_universe_craft.element.ElementProfile;
import name.interstellar_universe_craft.element.ElementType;
import name.interstellar_universe_craft.element.MetalVulnerability;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.Locale;

/**
 * 元素参数面板（HUD，默认 K 键开关）。
 * - 始终展示完整的 8 元素 × 4 参数矩阵表（元素为横轴、参数为纵轴，表头固定）
 * - 默认展示玩家自身；准星瞄准生物时切换展示该生物
 * - 未指定元素归属（含玩家默认）归属显示「空」，无数值的格子显示「—」
 * - 面板宽度按表格内容自适应
 * 仅展示，不改动任何伤害计算或数值机制。
 */
public final class ElementPanelHud {
    private static boolean visible = false;

    private static final int PAD = 6;
    private static final int TITLE_H = 12;
    private static final int LINE_H = 11;
    private static final int ROW_H = 12;
    private static final int CELL_PAD = 4;
    private static final int MIN_COL_W = 24;
    private static final String NO_VALUE = "—";

    private static final int BG_COLOR = 0xC8121018;
    private static final int BORDER_COLOR = 0xFFD9A441;
    private static final int GRID_COLOR = 0x40FFFFFF;
    private static final int TITLE_COLOR = 0xFFFFD24A;
    private static final int TEXT_COLOR = 0xFFEDEDED;
    private static final int LABEL_COLOR = 0xFFCCCCCC;
    private static final int NO_VALUE_COLOR = 0xFF8A8A8A;

    private ElementPanelHud() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register(ElementPanelHud::render);
        // 接收服务端回传的目标金属性易伤 MV（非玩家生物的状态效果客户端不可见，需服务端计算）
        ClientPlayNetworking.registerGlobalReceiver(ElementPanelNetworking.SYNC_CHANNEL,
                (client, handler, buf, responseSender) -> {
                    int entityId = buf.readInt();
                    float mv = buf.readFloat();
                    client.execute(() -> SYNCED_MV.put(entityId,
                            new SyncedMv(mv, System.currentTimeMillis())));
                });
    }

    /** 服务端回传的金属性易伤 MV 缓存（实体 ID → MV + 收到时刻） */
    private record SyncedMv(float mv, long timeMs) {
    }

    private static final java.util.Map<Integer, SyncedMv> SYNCED_MV = new java.util.concurrent.ConcurrentHashMap<>();
    private static int lastQueriedEntityId = -1;
    private static long lastQueryMs = 0L;
    private static final long QUERY_INTERVAL_MS = 150L;
    private static final long SYNC_VALID_MS = 1000L;

    public static void toggle() {
        visible = !visible;
    }

    public static boolean isVisible() {
        return visible;
    }

    private static void render(DrawContext context, float tickDelta) {
        if (!visible) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        // 准星瞄准生物（排除自身）时展示该生物，否则展示玩家自身
        LivingEntity aimed = findAimedLivingEntity(client, tickDelta);
        LivingEntity targetEntity = aimed != null ? aimed : client.player;
        ElementProfile profile = ElementAttributes.get(targetEntity);
        String targetName = aimed != null ? aimed.getDisplayName().getString() : "自身";
        // 归属仍以元素档案的大元素为准；参数值可能来自「星芒」附魔加成，因此单独判断
        boolean hasAttribution = !profile.isEmpty();
        boolean hasValues = hasAttribution || profile.hasAnyValue();
        // 金属性易伤 MV：自身取本地（玩家效果已同步）；瞄准其他实体时向服务端查询真实状态
        float metalVulnerability;
        if (aimed != null) {
            long now = System.currentTimeMillis();
            SyncedMv synced = SYNCED_MV.get(aimed.getId());
            metalVulnerability = (synced != null && now - synced.timeMs() <= SYNC_VALID_MS)
                    ? synced.mv() : 0.0f;
            if (now - lastQueryMs >= QUERY_INTERVAL_MS || lastQueriedEntityId != aimed.getId()) {
                lastQueryMs = now;
                lastQueriedEntityId = aimed.getId();
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeInt(aimed.getId());
                ClientPlayNetworking.send(ElementPanelNetworking.QUERY_CHANNEL, buf);
            }
        } else {
            metalVulnerability = MetalVulnerability.get(client.player);
        }

        TextRenderer textRenderer = client.textRenderer;
        ElementType[] elements = ElementType.values();
        ElementParameter[] params = ElementParameter.values();

        // 按内容自适应计算列宽：参数列取行标签最大宽度，元素列取表头与各格内容最大宽度
        int labelW = textRenderer.getWidth("参数");
        for (ElementParameter param : params) {
            labelW = Math.max(labelW, textRenderer.getWidth(rowLabel(param)));
        }
        labelW += CELL_PAD * 2;

        int[] colW = new int[elements.length];
        for (int c = 0; c < elements.length; c++) {
            ElementType element = elements[c];
            int w = textRenderer.getWidth(headerLabel(element));
            for (ElementParameter param : params) {
                w = Math.max(w, textRenderer.getWidth(
                        cellText(profile, hasAttribution, metalVulnerability, element, param)));
            }
            colW[c] = Math.max(MIN_COL_W, w + CELL_PAD * 2);
        }
        int sumColW = 0;
        for (int w : colW) sumColW += w;
        int tableW = labelW + sumColW;

        // 标题行宽度（标题 + 按键提示）也纳入面板宽度
        String title = "元素参数";
        String toggleHint = "[K]";
        int titleRowW = textRenderer.getWidth(title) + 12 + textRenderer.getWidth(toggleHint);
        int panelW = Math.max(tableW, titleRowW) + PAD * 2;
        int panelH = PAD * 2 + TITLE_H + LINE_H + 14 + ROW_H * (params.length + 1);
        int x0 = 8;
        int y0 = 8;

        // 背景与边框
        context.fill(x0, y0, x0 + panelW, y0 + panelH, BG_COLOR);
        context.fill(x0, y0, x0 + panelW, y0 + 1, BORDER_COLOR);
        context.fill(x0, y0 + panelH - 1, x0 + panelW, y0 + panelH, BORDER_COLOR);
        context.fill(x0, y0, x0 + 1, y0 + panelH, BORDER_COLOR);
        context.fill(x0 + panelW - 1, y0, x0 + panelW, y0 + panelH, BORDER_COLOR);

        int cx = x0 + PAD;
        int cy = y0 + PAD;

        // 标题与按键提示
        context.drawTextWithShadow(textRenderer, title, cx, cy, TITLE_COLOR);
        context.drawTextWithShadow(textRenderer, toggleHint,
                x0 + panelW - PAD - textRenderer.getWidth(toggleHint), cy, LABEL_COLOR);
        cy += TITLE_H;

        // 目标名
        context.drawTextWithShadow(textRenderer, "目标：" + targetName, cx, cy, TEXT_COLOR);
        cy += LINE_H;

        // 大元素归属：空档案显示「空」
        String attribution = hasAttribution
                ? "归属：" + profile.getBigElement().getDisplayName()
                        + "（" + profile.getBigElement().getCode() + "）"
                : "归属：空";
        context.drawTextWithShadow(textRenderer, attribution, cx, cy, LABEL_COLOR);
        cy += 14;

        // 固定表头：元素为横轴
        int tableTopY = cy;
        int tableX = cx;
        context.drawTextWithShadow(textRenderer, "参数", cx, cy + 1, LABEL_COLOR);
        int colX = cx + labelW;
        for (int c = 0; c < elements.length; c++) {
            ElementType element = elements[c];
            String header = headerLabel(element);
            context.drawTextWithShadow(textRenderer, header,
                    colX + (colW[c] - textRenderer.getWidth(header)) / 2, cy + 1, element.getColor());
            colX += colW[c];
        }
        context.fill(tableX, cy + ROW_H - 1, tableX + tableW, cy + ROW_H, GRID_COLOR);
        cy += ROW_H;

        // 固定 4 行：参数为纵轴
        for (ElementParameter param : params) {
            String rowLabel = rowLabel(param);
            context.drawTextWithShadow(textRenderer, rowLabel, cx, cy + 2, LABEL_COLOR);
            colX = cx + labelW;
            for (int c = 0; c < elements.length; c++) {
                ElementType element = elements[c];
                String value = cellText(profile, hasAttribution, metalVulnerability, element, param);
                int color = (hasValues || !NO_VALUE.equals(value)) ? TEXT_COLOR : NO_VALUE_COLOR;
                context.drawTextWithShadow(textRenderer, value,
                        colX + (colW[c] - textRenderer.getWidth(value)) / 2, cy + 2, color);
                // 列分隔线
                context.fill(colX, cy, colX + 1, cy + ROW_H, GRID_COLOR);
                colX += colW[c];
            }
            context.fill(tableX, cy + ROW_H - 1, tableX + tableW, cy + ROW_H, GRID_COLOR);
            cy += ROW_H;
        }
        // 参数列与元素列分隔线
        context.fill(cx + labelW - 1, tableTopY, cx + labelW, cy, GRID_COLOR);
    }

    /**
     * 获取准星瞄准的生物：优先使用原版 crosshairTarget（近距 3 格），
     * 未命中时沿视线对周围生物做射线-包围盒检测（最远 64 格），受方块遮挡限制，取最近命中。
     */
    private static LivingEntity findAimedLivingEntity(MinecraftClient client, float tickDelta) {
        if (client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living
                && living != client.player) {
            return living;
        }
        PlayerEntity player = client.player;
        World world = client.world;
        if (player == null || world == null) return null;

        double maxDist = 64.0;
        Vec3d start = player.getCameraPosVec(tickDelta);
        Vec3d dir = player.getRotationVec(tickDelta);
        Vec3d end = start.add(dir.multiply(maxDist));

        // 方块遮挡：命中方块时缩短检测距离
        var blockHit = world.raycast(new RaycastContext(start, end,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getPos();
            maxDist = start.distanceTo(end);
        }

        Box searchBox = player.getBoundingBox().stretch(dir.multiply(maxDist)).expand(1.5);
        LivingEntity best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (net.minecraft.entity.Entity e : world.getOtherEntities(player, searchBox,
                e -> e != player && e.isAlive() && !e.isSpectator() && e instanceof LivingEntity)) {
            LivingEntity living = (LivingEntity) e;
            Box box = living.getBoundingBox().expand(Math.max(0.3, living.getTargetingMargin()));
            var hitOpt = box.raycast(start, end);
            if (hitOpt.isEmpty()) continue;
            double distSq = start.squaredDistanceTo(hitOpt.get());
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = living;
            }
        }
        return best;
    }

    private static String headerLabel(ElementType element) {
        return element.getDisplayName() + element.getCode();
    }

    private static String rowLabel(ElementParameter param) {
        return param.getDisplayName() + " " + param.getCode();
    }

    /**
     * 格子文本：无数值（空档案 / NaN）显示「—」，否则按参数格式化为百分比。
     * 金属性易伤 MV 格取「静态档案 MV + [金爆]/[锍金爆] 加成」后的实际值，
     * 即使档案为空，只要带有对应效果也显示 +20% / +80% 等加成。
     */
    private static String cellText(ElementProfile profile, boolean hasAttribution, float metalVulnerability,
                                   ElementType element, ElementParameter param) {
        if (element == ElementType.METAL && param == ElementParameter.VULNERABILITY) {
            if (hasAttribution || metalVulnerability != 0.0f) {
                return formatValue(param, metalVulnerability);
            }
            return NO_VALUE;
        }
        float value = profile.get(element, param);
        if (Float.isNaN(value)) return NO_VALUE;
        // 空档案但叠加了「星芒」附魔加成：仅显示非零的加成格，其余仍显示「—」
        if (!hasAttribution && value == 0.0f) return NO_VALUE;
        return formatValue(param, value);
    }

    private static String formatValue(ElementParameter param, float value) {
        int pct = Math.round(value * 100.0f);
        if (param.isSigned()) {
            return String.format(Locale.ROOT, "%+d%%", pct);
        }
        return pct + "%";
    }
}
