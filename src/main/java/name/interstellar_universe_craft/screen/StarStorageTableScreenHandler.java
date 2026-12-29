package name.interstellar_universe_craft.screen;

import name.interstellar_universe_craft.block.entity.StarStorageTableBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.BlockPos;

public class StarStorageTableScreenHandler extends ScreenHandler {
    private final StarStorageTableBlockEntity blockEntity;
    private final ArrayPropertyDelegate properties;

    public StarStorageTableScreenHandler(int syncId, PlayerInventory playerInventory, StarStorageTableBlockEntity blockEntity) {
        super(ModScreenHandlers.STAR_STORAGE_TABLE, syncId);
        this.blockEntity = blockEntity;
        this.properties = blockEntity != null ? blockEntity.getPropertyDelegate() : new ArrayPropertyDelegate(2);
        this.addProperties(this.properties);
    }

    public StarStorageTableScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
        this(syncId, playerInventory, resolve(playerInventory, buf.readBlockPos()));
    }

    private static StarStorageTableBlockEntity resolve(PlayerInventory playerInventory, BlockPos pos) {
        return playerInventory.player.getWorld().getBlockEntity(pos) instanceof StarStorageTableBlockEntity table
                ? table : null;
    }

    public int getStored() {
        return properties.get(0);
    }

    public int getStoredMax() {
        return properties.get(1);
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return blockEntity != null && !blockEntity.isRemoved() && Inventory.canPlayerUse(blockEntity, player);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }
}
