package name.interstellar_universe_craft.item;

import name.interstellar_universe_craft.element.ElementType;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * 显星体-属性（8 种，对应 8 个细分元素）。
 * 可携带 0–2 个副属性（最多 2 个）：写入 NBT {@link #SECONDARIES_KEY}（字符串列表），
 * tooltip 备注逐条显示如「-金」「-叶」；旧版单副属性字段 {@link #SECONDARY_KEY} 仍兼容读取。
 */
public class ManifestStarItem extends Item {
    /** 旧版单副属性字段，仅兼容读取 */
    public static final String SECONDARY_KEY = "SecondaryElement";
    /** 副属性列表字段（NBT 字符串列表） */
    public static final String SECONDARIES_KEY = "SecondaryElements";
    /** 副属性数量上限 */
    public static final int MAX_SECONDARIES = 2;

    public ManifestStarItem(Settings settings) {
        super(settings);
    }

    /** 对应元素对应的显星体-属性物品 */
    public static Item forElement(ElementType element) {
        return switch (element) {
            case POISON -> ModItems.MANIFEST_STAR_POISON;
            case ICE -> ModItems.MANIFEST_STAR_ICE;
            case RAY -> ModItems.MANIFEST_STAR_RAY;
            case ELECTRICITY -> ModItems.MANIFEST_STAR_ELECTRICITY;
            case STONE -> ModItems.MANIFEST_STAR_STONE;
            case METAL -> ModItems.MANIFEST_STAR_METAL;
            case FOREST -> ModItems.MANIFEST_STAR_FOREST;
            case LEAF -> ModItems.MANIFEST_STAR_LEAF;
        };
    }

    public static ItemStack stackForElement(ElementType element) {
        return new ItemStack(forElement(element));
    }

    /** 物品对应的主属性；不是显星体-属性则返回 null */
    public static ElementType getPrimary(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        Item item = stack.getItem();
        for (ElementType type : ElementType.values()) {
            if (forElement(type) == item) return type;
        }
        return null;
    }

    public static boolean isManifestStar(ItemStack stack) {
        return getPrimary(stack) != null;
    }

    /** 读取全部副属性（去重，忽略非法数据）；无副属性返回空列表 */
    public static List<ElementType> getSecondaries(ItemStack stack) {
        List<ElementType> result = new ArrayList<>();
        if (stack == null || stack.isEmpty() || !stack.hasNbt()) return result;
        NbtCompound nbt = stack.getNbt();
        if (nbt == null) return result;
        if (nbt.contains(SECONDARIES_KEY, NbtElement.LIST_TYPE)) {
            NbtList list = nbt.getList(SECONDARIES_KEY, NbtElement.STRING_TYPE);
            for (int i = 0; i < list.size(); i++) {
                try {
                    ElementType type = ElementType.valueOf(list.getString(i));
                    if (!result.contains(type)) {
                        result.add(type);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        } else if (nbt.contains(SECONDARY_KEY, NbtElement.STRING_TYPE)) {
            try {
                result.add(ElementType.valueOf(nbt.getString(SECONDARY_KEY)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return result;
    }

    public static int getSecondaryCount(ItemStack stack) {
        return getSecondaries(stack).size();
    }

    public static boolean hasSecondary(ItemStack stack) {
        return getSecondaryCount(stack) > 0;
    }

    /** 是否还能再增加副属性：显星体-属性且当前副属性少于 2 个（0→1、1→2，2 个不可再加） */
    public static boolean canAddSecondary(ItemStack stack) {
        return isManifestStar(stack) && getSecondaryCount(stack) < MAX_SECONDARIES;
    }

    /** 追加一个副属性；已达上限或已存在该属性时返回 false 且不修改 */
    public static boolean addSecondary(ItemStack stack, ElementType element) {
        List<ElementType> list = getSecondaries(stack);
        if (list.contains(element) || list.size() >= MAX_SECONDARIES) return false;
        list.add(element);
        NbtCompound nbt = stack.getOrCreateNbt();
        nbt.remove(SECONDARY_KEY);
        NbtList tag = new NbtList();
        for (ElementType type : list) {
            tag.add(NbtString.of(type.name()));
        }
        nbt.put(SECONDARIES_KEY, tag);
        return true;
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        for (ElementType secondary : getSecondaries(stack)) {
            tooltip.add(Text.literal("-" + secondary.getDisplayName()).formatted(Formatting.GRAY));
        }
    }
}
