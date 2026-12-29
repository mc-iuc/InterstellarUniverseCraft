package name.interstellar_universe_craft.block.entity;

import name.interstellar_universe_craft.particle.ModParticles;
import name.interstellar_universe_craft.screen.StarStorageTableScreenHandler;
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
import net.minecraft.world.World;

/**
 * 储星台方块实体：接收观星台经管道送来的星辉并储存（上限 5000），
 * 供连通的卷轴修补台在修补时实时扣能。
 */
public class StarStorageTableBlockEntity extends BlockEntity implements ExtendedScreenHandlerFactory {
    private int stored = 0;
    /** 属性同步：0 已储存量，1 储量上限 */
    private final ArrayPropertyDelegate properties = new ArrayPropertyDelegate(2);

    public StarStorageTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STAR_STORAGE_TABLE, pos, state);
        properties.set(1, StarlightNetwork.STORAGE_MAX);
    }

    public ArrayPropertyDelegate getPropertyDelegate() {
        return properties;
    }

    public int getStored() {
        return stored;
    }

    public static void serverTick(World world, BlockPos pos, BlockState state) {
        if (world.getBlockEntity(pos) instanceof StarStorageTableBlockEntity table) {
            table.tick(world, pos);
        }
    }

    private void tick(World world, BlockPos pos) {
        // 储有星辉时，方块周围生成环绕的橙色粒子（仅视觉表现）
        if (stored > 0 && world.getTime() % StarlightNetwork.STORAGE_PARTICLE_INTERVAL == 0
                && world instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ModParticles.STAR_STORAGE_STARLIGHT,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    /** 尝试存入星辉，返回实际存入量 */
    public int addEnergy(int amount) {
        if (amount <= 0) return 0;
        int accepted = Math.min(amount, StarlightNetwork.STORAGE_MAX - stored);
        if (accepted <= 0) return 0;
        stored += accepted;
        properties.set(0, stored);
        markDirty();
        return accepted;
    }

    /** 尝试取出星辉，返回实际取出量 */
    public int extractEnergy(int amount) {
        if (amount <= 0) return 0;
        int taken = Math.min(amount, stored);
        if (taken <= 0) return 0;
        stored -= taken;
        properties.set(0, stored);
        markDirty();
        return taken;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Stored", stored);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        stored = nbt.getInt("Stored");
        properties.set(0, stored);
    }

    @Override
    public Text getDisplayName() {
        return Text.translatable("container.interstellar-universe-craft.star_storage_table");
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new StarStorageTableScreenHandler(syncId, playerInventory, this);
    }

    @Override
    public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
        buf.writeBlockPos(pos);
    }
}
