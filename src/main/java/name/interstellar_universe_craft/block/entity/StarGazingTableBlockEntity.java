package name.interstellar_universe_craft.block.entity;

import name.interstellar_universe_craft.particle.ModParticles;
import name.interstellar_universe_craft.screen.StarGazingTableScreenHandler;
import name.interstellar_universe_craft.starlight.StarlightNetwork;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.List;

/**
 * 观星台方块实体：夜间（13000–23000 刻）且正上方没有不透明方块（与信标一致：透明方块不阻挡）时，
 * 以 1 星辉/秒的速度收集能量到内部缓冲（上限 1000），
 * 每 10 刻经相邻能量管道 / 能量方块把缓冲推入连通的储星台。
 */
public class StarGazingTableBlockEntity extends BlockEntity implements ExtendedScreenHandlerFactory {
    private int buffer = 0;
    /** 属性同步：0 缓冲量，1 是否夜间（0/1），2 缓冲上限 */
    private final ArrayPropertyDelegate properties = new ArrayPropertyDelegate(3);

    public StarGazingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STAR_GAZING_TABLE, pos, state);
        properties.set(2, StarlightNetwork.GAZING_BUFFER_MAX);
    }

    public ArrayPropertyDelegate getPropertyDelegate() {
        return properties;
    }

    public int getBuffer() {
        return buffer;
    }

    public static void serverTick(World world, BlockPos pos, BlockState state) {
        if (world.getBlockEntity(pos) instanceof StarGazingTableBlockEntity table) {
            table.tick(world, pos);
        }
    }

    private void tick(World world, BlockPos pos) {
        boolean night = StarlightNetwork.isNight(world);
        // 与信标一致：正上方有不透明方块时无法收集星辉；玻璃、水等透明方块不阻挡
        boolean canCollect = night && !hasBlockAbove(world, pos);
        boolean dirty = false;
        if (canCollect && buffer < StarlightNetwork.GAZING_BUFFER_MAX
                && world.getTime() % StarlightNetwork.GAZING_COLLECT_INTERVAL == 0) {
            buffer++;
            dirty = true;
        }
        // 夜间收集时生成星辉粒子（仅视觉表现，汇聚到顶部中央小孔 x+8.5 / z+8.5 / y+16）
        if (canCollect && buffer < StarlightNetwork.GAZING_BUFFER_MAX
                && world.getTime() % StarlightNetwork.GAZING_PARTICLE_INTERVAL == 0
                && world instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ModParticles.STAR_GAZING_STARLIGHT,
                    pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                    1, 0.0, 0.0, 0.0, 0.0);
        }
        // 白天缓冲中的星辉未清空时，向外发散星辉粒子（仅视觉表现）
        if (!night && buffer > 0
                && world.getTime() % StarlightNetwork.GAZING_DISPERSE_PARTICLE_INTERVAL == 0
                && world instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ModParticles.STAR_GAZING_DISPERSING,
                    pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                    1, 0.0, 0.0, 0.0, 0.0);
        }
        // 白天缓冲中的星辉每秒消散 1 点
        if (!night && buffer > 0 && world.getTime() % StarlightNetwork.GAZING_DECAY_INTERVAL == 0) {
            buffer--;
            dirty = true;
        }
        if (buffer > 0 && world.getTime() % StarlightNetwork.GAZING_PUSH_INTERVAL == 0) {
            if (pushEnergy(world, pos) > 0) {
                dirty = true;
            }
        }
        int nightFlag = night ? 1 : 0;
        if (properties.get(0) != buffer || properties.get(1) != nightFlag) {
            properties.set(0, buffer);
            properties.set(1, nightFlag);
        }
        if (dirty) {
            markDirty();
        }
    }

    /**
     * 正上方是否存在不透明方块：与信标光束判定一致，getOpacity >= 15 的方块阻挡，
     * 玻璃、水等透明方块（opacity < 15）不阻挡。使用 WORLD_SURFACE 高度图限定扫描上界。
     */
    private static boolean hasBlockAbove(World world, BlockPos pos) {
        int topY = world.getTopY(Heightmap.Type.WORLD_SURFACE, pos.getX(), pos.getZ());
        BlockPos.Mutable mutable = new BlockPos.Mutable(pos.getX(), pos.getY() + 1, pos.getZ());
        for (int y = pos.getY() + 1; y < topY; y++) {
            mutable.setY(y);
            if (world.getBlockState(mutable).getOpacity(world, mutable) >= 15) {
                return true;
            }
        }
        return false;
    }

    /** 尝试从缓冲取出星辉（供直连的卷轴修补台使用），返回实际取出量 */
    public int extractBuffer(int amount) {
        if (amount <= 0) return 0;
        int taken = Math.min(amount, buffer);
        if (taken <= 0) return 0;
        buffer -= taken;
        properties.set(0, buffer);
        markDirty();
        return taken;
    }

    /** 尝试把星辉存回缓冲（取出但未消耗时退回），返回实际存入量 */
    public int addBuffer(int amount) {
        if (amount <= 0) return 0;
        int accepted = Math.min(amount, StarlightNetwork.GAZING_BUFFER_MAX - buffer);
        if (accepted <= 0) return 0;
        buffer += accepted;
        properties.set(0, buffer);
        markDirty();
        return accepted;
    }

    private int pushEnergy(World world, BlockPos pos) {
        if (buffer <= 0) return 0;
        List<StarStorageTableBlockEntity> storages = StarlightNetwork.findStorages(world, pos);
        int moved = 0;
        for (StarStorageTableBlockEntity storage : storages) {
            if (buffer <= 0) break;
            int accepted = storage.addEnergy(buffer);
            buffer -= accepted;
            moved += accepted;
        }
        return moved;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Buffer", buffer);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        buffer = nbt.getInt("Buffer");
        properties.set(0, buffer);
    }

    @Override
    public Text getDisplayName() {
        return Text.translatable("container.interstellar-universe-craft.star_gazing_table");
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new StarGazingTableScreenHandler(syncId, playerInventory, this);
    }

    @Override
    public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
        buf.writeBlockPos(pos);
    }
}
