package name.interstellar_universe_craft.block.entity;

import name.interstellar_universe_craft.element.ElementType;
import name.interstellar_universe_craft.item.ManifestStarItem;
import name.interstellar_universe_craft.item.ModItems;
import name.interstellar_universe_craft.multiblock.ManifestStarMultiblock;
import name.interstellar_universe_craft.starlight.StarlightNetwork;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3f;

import java.util.Arrays;

/**
 * 仪式输入台方块实体：保存展示在台内小架子上的一件物品（单格，最大数量 1）。
 * 右键手持物品放入展示，空手右键取回；破坏时掉落。
 * <p>
 * 中心输入台同时承载夜间仪式流程（显星体多方块结构）：
 * 每个输入台需经正下方仪式基座从星辉网络充入 100 星辉激活（未激活时展示物品不旋转、不发光）；
 * 5 个输入台全部激活且物品就位、为夜间时自动开始，四角依次向邻近棱镜发射属性粒子光线、
 * 棱镜折射向中心，随后中心按权重抽签发出属性光芒，停 2 秒再发更大光芒（70% 同上次、
 * 30% 同属相另一属性），最终光芒决定结果：载体变为对应属性显星体，显星体-属性获得副属性；
 * 四角粉尘与中心原物品消耗，粒子效果结束。
 */
public class RitualInputTableBlockEntity extends BlockEntity {
    private static final int[][] CORNER_SIGNS = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};

    private static final int PHASE_IDLE = 0;
    private static final int PHASE_BEAMS = 1;
    private static final int PHASE_FIRST_GLOW = 2;
    private static final int PHASE_FINAL_GLOW = 3;

    /** 每个外缘输入台发射光线的持续刻数（依次发射，共四次） */
    private static final int BEAM_STEP_TICKS = 30;
    /** 第一次属性光芒持续刻数（2 秒） */
    private static final int FIRST_GLOW_TICKS = 40;
    /** 第二次更大光芒持续刻数（2 秒），结束后决定结果 */
    private static final int FINAL_GLOW_TICKS = 40;

    private ItemStack displayed = ItemStack.EMPTY;
    /** 已充入的星辉（0 ~ INPUT_TABLE_STARLIGHT_MAX），充满即激活 */
    private int starlight = 0;

    private int ritualPhase = PHASE_IDLE;
    private int ritualTicks = 0;
    private int ritualCooldown = 0;
    private int firedBeams = 0;
    private final ElementType[] cornerElements = new ElementType[4];
    private ElementType firstElement;
    private ElementType finalElement;

    public RitualInputTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RITUAL_INPUT_TABLE, pos, state);
    }

    public ItemStack getDisplayed() {
        return displayed;
    }

    public void setDisplayed(ItemStack stack) {
        this.displayed = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        markDirty();
        if (world != null && !world.isClient) {
            world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
        }
    }

    /** 仅清空字段（破坏掉落时使用，不再触发方块更新） */
    public void clearDisplayed() {
        this.displayed = ItemStack.EMPTY;
        markDirty();
    }

    /** 仪式进行中（期间禁止玩家取放展示物品） */
    public boolean isRitualActive() {
        return ritualPhase != PHASE_IDLE;
    }

    /** 已充入的星辉量 */
    public int getStarlight() {
        return starlight;
    }

    /** 是否已充满 100 星辉（激活：展示物品旋转并发光，可参与仪式） */
    public boolean isActivated() {
        return starlight >= StarlightNetwork.INPUT_TABLE_STARLIGHT_MAX;
    }

    public static void serverTick(World world, BlockPos pos, BlockState state) {
        if (world.getBlockEntity(pos) instanceof RitualInputTableBlockEntity table) {
            table.tick(world, pos);
        }
    }

    private void tick(World world, BlockPos pos) {
        if (world.isClient) return;
        chargeStarlight(world, pos);
        tickRitual(world, pos);
    }

    /** 从连通的星辉网络（经正下方仪式基座向上）抽取星辉充能，每刻 1 点，上限 100 */
    private void chargeStarlight(World world, BlockPos pos) {
        int max = StarlightNetwork.INPUT_TABLE_STARLIGHT_MAX;
        if (starlight >= max) return;
        int want = Math.min(StarlightNetwork.INPUT_TABLE_CHARGE_PER_TICK, max - starlight);
        int drawn = drawStarlight(world, pos, want);
        if (drawn <= 0) return;
        boolean wasActivated = isActivated();
        starlight += drawn;
        markDirty();
        // 激活状态变化时同步到客户端（渲染旋转与光效）
        if (!wasActivated && isActivated()) {
            world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
        }
    }

    /** 从连通的储星台、再不足时从连通的观星台缓冲抽取星辉，返回实际抽取量 */
    private static int drawStarlight(World world, BlockPos pos, int amount) {
        int remaining = amount;
        for (StarStorageTableBlockEntity storage : StarlightNetwork.findStorages(world, pos)) {
            if (remaining <= 0) break;
            remaining -= storage.extractEnergy(remaining);
        }
        if (remaining > 0) {
            for (StarGazingTableBlockEntity gazing : StarlightNetwork.findGazingTables(world, pos)) {
                if (remaining <= 0) break;
                remaining -= gazing.extractBuffer(remaining);
            }
        }
        return amount - remaining;
    }

    private void tickRitual(World world, BlockPos pos) {
        if (!(world instanceof ServerWorld serverWorld)) return;
        if (ritualCooldown > 0) ritualCooldown--;
        BlockPos centerBase = pos.down();

        if (ritualPhase == PHASE_IDLE) {
            if (ritualCooldown == 0 && StarlightNetwork.isNight(world)
                    && ManifestStarMultiblock.isFormed(world, centerBase)
                    && allInputTablesActivated(world, centerBase)
                    && collectCornerElements(world, centerBase)
                    && ManifestStarMultiblock.isValidCenterItem(displayed)) {
                startRitual();
            }
            return;
        }

        // 仪式进行中结构或中心物品被破坏/更换则中止
        if (!ManifestStarMultiblock.isFormed(world, centerBase)
                || !ManifestStarMultiblock.isValidCenterItem(displayed)) {
            abortRitual();
            return;
        }

        if (ritualPhase == PHASE_BEAMS) {
            int step = ritualTicks / BEAM_STEP_TICKS;
            if (step < 4 && firedBeams <= step) {
                firedBeams = step + 1;
            }
        }
        // 已发射的光线在仪式结束前保持常驻（每刻沿路径补充粒子）
        spawnActiveBeams(serverWorld, centerBase);

        if (ritualPhase == PHASE_BEAMS) {
            ritualTicks++;
            if (ritualTicks >= BEAM_STEP_TICKS * 4) {
                ritualPhase = PHASE_FIRST_GLOW;
                ritualTicks = 0;
                firstElement = drawWeighted(world);
            }
        } else if (ritualPhase == PHASE_FIRST_GLOW) {
            spawnCenterGlow(serverWorld, centerBase, firstElement);
            ritualTicks++;
            if (ritualTicks >= FIRST_GLOW_TICKS) {
                ritualPhase = PHASE_FINAL_GLOW;
                ritualTicks = 0;
                finalElement = world.random.nextFloat() < 0.70f
                        ? firstElement
                        : otherOfSameBigElement(firstElement);
                // 确认最终属性：从输入台内部向外喷出一圈粒子（小幅喷发）
                spawnFinalBurst(serverWorld, centerBase, finalElement);
            }
        } else if (ritualPhase == PHASE_FINAL_GLOW) {
            ritualTicks++;
            if (ritualTicks >= FINAL_GLOW_TICKS) {
                applyResult(world, centerBase);
                ritualPhase = PHASE_IDLE;
                ritualTicks = 0;
                firedBeams = 0;
                ritualCooldown = 40;
            }
        }
    }

    /** 五个输入台（中心 + 四角）全部充满 100 星辉激活，任一未激活则仪式无法开始 */
    private boolean allInputTablesActivated(World world, BlockPos centerBase) {
        if (!isActivated()) return false;
        for (int i = 0; i < 4; i++) {
            if (!(world.getBlockEntity(cornerTablePos(centerBase, i)) instanceof RitualInputTableBlockEntity table)
                    || !table.isActivated()) {
                return false;
            }
        }
        return true;
    }

    private void startRitual() {
        ritualPhase = PHASE_BEAMS;
        ritualTicks = 0;
        firedBeams = 0;
        firstElement = null;
        finalElement = null;
    }

    private void abortRitual() {
        ritualPhase = PHASE_IDLE;
        ritualTicks = 0;
        firedBeams = 0;
        ritualCooldown = 20;
    }

    private boolean collectCornerElements(World world, BlockPos centerBase) {
        for (int i = 0; i < 4; i++) {
            BlockPos cornerPos = cornerTablePos(centerBase, i);
            if (!(world.getBlockEntity(cornerPos) instanceof RitualInputTableBlockEntity table)) {
                return false;
            }
            ElementType element = ManifestStarMultiblock.getDustElement(table.getDisplayed());
            if (element == null) {
                return false;
            }
            cornerElements[i] = element;
        }
        return true;
    }

    private static BlockPos cornerTablePos(BlockPos centerBase, int i) {
        int sx = CORNER_SIGNS[i][0];
        int sz = CORNER_SIGNS[i][1];
        return centerBase.add(sx * 3, 1, sz * 3);
    }

    private static BlockPos prismPos(BlockPos centerBase, int i) {
        int sx = CORNER_SIGNS[i][0];
        int sz = CORNER_SIGNS[i][1];
        return centerBase.add(sx * 2, 2, sz * 2);
    }

    /** 各属性初始 2 权重，每份对应粉尘 +1（4 份粉尘，总权重 20） */
    private ElementType drawWeighted(World world) {
        ElementType[] types = ElementType.values();
        int[] weights = new int[types.length];
        Arrays.fill(weights, 2);
        for (ElementType element : cornerElements) {
            if (element != null) {
                weights[element.ordinal()]++;
            }
        }
        int total = 0;
        for (int weight : weights) {
            total += weight;
        }
        int roll = world.random.nextInt(total);
        for (int i = 0; i < types.length; i++) {
            roll -= weights[i];
            if (roll < 0) return types[i];
        }
        return types[0];
    }

    /** 同属相（大元素）的另一属性：水 毒/冰、火 光/电、土 石/金、木 林/叶 */
    private static ElementType otherOfSameBigElement(ElementType type) {
        for (ElementType candidate : ElementType.values()) {
            if (candidate != type && candidate.getBigElement() == type.getBigElement()) {
                return candidate;
            }
        }
        return type;
    }

    /** 结算仪式：载体→对应属性显星体；显星体-属性→追加副属性（最多 2 个）；消耗四角粉尘与中心原物品 */
    private void applyResult(World world, BlockPos centerBase) {
        ItemStack result;
        if (displayed.isOf(ModItems.MANIFEST_STAR_CARRIER)) {
            result = ManifestStarItem.stackForElement(finalElement);
        } else if (ManifestStarItem.canAddSecondary(displayed)) {
            result = displayed.copyWithCount(1);
            ManifestStarItem.addSecondary(result, finalElement);
        } else {
            return;
        }
        // 消耗四角输入台内的属性粉尘
        for (int i = 0; i < 4; i++) {
            if (world.getBlockEntity(cornerTablePos(centerBase, i)) instanceof RitualInputTableBlockEntity table) {
                table.setDisplayed(ItemStack.EMPTY);
            }
        }
        // 中心输入台原物品消耗，替换为仪式结果
        setDisplayed(result);
    }

    // ---------- 粒子表现 ----------

    private void spawnActiveBeams(ServerWorld world, BlockPos centerBase) {
        Vec3d center = new Vec3d(centerBase.getX() + 0.5, centerBase.getY() + 1.5625, centerBase.getZ() + 0.5);
        for (int i = 0; i < firedBeams; i++) {
            ElementType element = cornerElements[i];
            if (element == null) continue;
            BlockPos cornerPos = cornerTablePos(centerBase, i);
            BlockPos prismBlockPos = prismPos(centerBase, i);
            Vec3d from = new Vec3d(cornerPos.getX() + 0.5, cornerPos.getY() + 0.95, cornerPos.getZ() + 0.5);
            Vec3d prism = new Vec3d(prismBlockPos.getX() + 0.5, prismBlockPos.getY() + 0.5, prismBlockPos.getZ() + 0.5);
            spawnBeam(world, from, prism, element, false);
            spawnBeam(world, prism, center, element, true);
            // 棱镜折射点微光
            spawnDust(world, prism.x, prism.y, prism.z, element, 0.55f, 1, 0.02, 0.02, 0.02, 0.0);
        }
    }

    private static void spawnBeam(ServerWorld world, Vec3d from, Vec3d to, ElementType element, boolean refracted) {
        int samples = 18;
        float scale = refracted ? 0.45f : 0.35f;
        for (int i = 0; i <= samples; i++) {
            double t = i / (double) samples;
            double x = from.x + (to.x - from.x) * t + (world.random.nextDouble() - 0.5) * 0.03;
            double y = from.y + (to.y - from.y) * t + (world.random.nextDouble() - 0.5) * 0.03;
            double z = from.z + (to.z - from.z) * t + (world.random.nextDouble() - 0.5) * 0.03;
            spawnDust(world, x, y, z, element, scale, 1, 0.0, 0.0, 0.0, 0.0);
        }
        if (world.getTime() % 2 == 0) {
            double t = world.random.nextDouble();
            world.spawnParticles(ParticleTypes.END_ROD,
                    from.x + (to.x - from.x) * t,
                    from.y + (to.y - from.y) * t,
                    from.z + (to.z - from.z) * t,
                    1, 0.02, 0.02, 0.02, 0.01);
        }
    }

    private static void spawnCenterGlow(ServerWorld world, BlockPos centerBase, ElementType element) {
        double cx = centerBase.getX() + 0.5;
        double cy = centerBase.getY() + 1.5625;
        double cz = centerBase.getZ() + 0.5;
        int ring = 6;
        double radius = 0.55;
        float scale = 1.2f;
        for (int i = 0; i < ring; i++) {
            double angle = world.random.nextDouble() * Math.PI * 2.0;
            double r = radius * (0.35 + world.random.nextDouble() * 0.65);
            double px = cx + Math.cos(angle) * r;
            double pz = cz + Math.sin(angle) * r;
            double py = cy - 0.1 + world.random.nextDouble() * 0.5;
            spawnDust(world, px, py, pz, element, scale, 1, 0.0, 0.02, 0.0, 0.01);
        }
        world.spawnParticles(ParticleTypes.END_ROD, cx, cy + 0.1, cz,
                1, 0.06, 0.25, 0.06, 0.02);
    }

    /** 最终属性确认时的喷发粒子效果：从输入台内部向四周小幅喷出高饱和度属性颜色粒子 */
    private static void spawnFinalBurst(ServerWorld world, BlockPos centerBase, ElementType element) {
        double cx = centerBase.getX() + 0.5;
        double cy = centerBase.getY() + 1.5625;
        double cz = centerBase.getZ() + 0.5;
        Vector3f rgb = vividColor(element.getColor());
        int count = 26;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0) * i / count + (world.random.nextDouble() - 0.5) * 0.35;
            double horizontal = 0.10 + world.random.nextDouble() * 0.12;
            double vx = Math.cos(angle) * horizontal;
            double vz = Math.sin(angle) * horizontal;
            double vy = 0.05 + world.random.nextDouble() * 0.10;
            world.spawnParticles(new DustParticleEffect(rgb, 0.55f), cx, cy, cz, 0, vx, vy, vz, 1.0);
        }
        // 少量更小的同色亮粒点缀（不再使用白色 END_ROD）
        for (int i = 0; i < 8; i++) {
            double angle = world.random.nextDouble() * Math.PI * 2.0;
            double horizontal = 0.06 + world.random.nextDouble() * 0.10;
            world.spawnParticles(new DustParticleEffect(rgb, 0.35f), cx, cy, cz, 0,
                    Math.cos(angle) * horizontal, 0.06 + world.random.nextDouble() * 0.12,
                    Math.sin(angle) * horizontal, 1.0);
        }
    }

    /** 将属性颜色提升为高饱和度、满亮度的鲜明颜色，避免浅色属性（光/石/冰/电等）看起来发白 */
    private static Vector3f vividColor(int color) {
        float r = ((color >> 16) & 255) / 255.0f;
        float g = ((color >> 8) & 255) / 255.0f;
        float b = (color & 255) / 255.0f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float delta = max - min;
        float hue;
        if (delta == 0.0f) {
            hue = 0.0f;
        } else if (max == r) {
            hue = ((g - b) / delta) % 6.0f;
        } else if (max == g) {
            hue = (b - r) / delta + 2.0f;
        } else {
            hue = (r - g) / delta + 4.0f;
        }
        hue = (hue / 6.0f + 1.0f) % 1.0f;
        float sat = Math.max(delta == 0.0f ? 0.0f : delta / max, 0.80f);
        // HSV -> RGB（V = 1）
        float h6 = hue * 6.0f;
        int sector = (int) Math.floor(h6);
        float f = h6 - sector;
        float p = 1.0f - sat;
        float q = 1.0f - sat * f;
        float t = 1.0f - sat * (1.0f - f);
        return switch (sector % 6) {
            case 0 -> new Vector3f(1.0f, t, p);
            case 1 -> new Vector3f(q, 1.0f, p);
            case 2 -> new Vector3f(p, 1.0f, t);
            case 3 -> new Vector3f(p, q, 1.0f);
            case 4 -> new Vector3f(t, p, 1.0f);
            default -> new Vector3f(1.0f, p, q);
        };
    }

    private static void spawnDust(ServerWorld world, double x, double y, double z, ElementType element,
                                  float scale, int count, double dx, double dy, double dz, double speed) {
        int color = element.getColor();
        Vector3f rgb = new Vector3f(
                ((color >> 16) & 255) / 255.0f,
                ((color >> 8) & 255) / 255.0f,
                (color & 255) / 255.0f);
        world.spawnParticles(new DustParticleEffect(rgb, scale), x, y, z, count, dx, dy, dz, speed);
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        // 始终写入 DisplayedItem 键：清空时写入空 compound，保证 NBT 非空，
        // 否则 BlockEntityUpdateS2CPacket 会把空 NBT 折叠成 null，客户端跳过 readNbt，展示物品无法被清除
        nbt.put("DisplayedItem", displayed.isEmpty()
                ? new NbtCompound()
                : displayed.writeNbt(new NbtCompound()));
        nbt.putInt("Starlight", starlight);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.contains("DisplayedItem")) {
            displayed = ItemStack.fromNbt(nbt.getCompound("DisplayedItem"));
        } else {
            displayed = ItemStack.EMPTY;
        }
        starlight = nbt.getInt("Starlight");
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        return createNbt();
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }
}
