package name.interstellar_universe_craft.screen;

import name.interstellar_universe_craft.block.entity.StarGazingTableBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.BlockPos;

public class StarGazingTableScreenHandler extends ScreenHandler {
    private final StarGazingTableBlockEntity blockEntity;
    private final ArrayPropertyDelegate properties;

    public StarGazingTableScreenHandler(int syncId, PlayerInventory playerInventory, StarGazingTableBlockEntity blockEntity) {
        super(ModScreenHandlers.STAR_GAZING_TABLE, syncId);
        this.blockEntity = blockEntity;
        this.properties = blockEntity != null ? blockEntity.getPropertyDelegate() : new ArrayPropertyDelegate(3);
        this.addProperties(this.properties);
    }

    public StarGazingTableScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
        this(syncId, playerInventory, resolve(playerInventory, buf.readBlockPos()));
    }

    private static StarGazingTableBlockEntity resolve(PlayerInventory playerInventory, BlockPos pos) {
        return playerInventory.player.getWorld().getBlockEntity(pos) instanceof StarGazingTableBlockEntity table
                ? table : null;
    }

    public int getBuffer() {
        return properties.get(0);
    }

    public boolean isNight() {
        return properties.get(1) != 0;
    }

    public int getBufferMax() {
        return properties.get(2);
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
