package name.interstellar_universe_craft.element;

/**
 * 8 个细分元素（各属一个大元素）：
 * 水：毒 Poison(P)、冰 Ice(I)
 * 火：光 Ray(R)、电 Electricity(E)
 * 土：石 Stone(S)、金 Metal(M)
 * 木：林 Forest(F)、叶 Leaf(L)
 * 枚举声明顺序即面板横轴顺序：毒 冰 光 电 石 金 林 叶。
 */
public enum ElementType {
    POISON("P", "毒", BigElement.WATER, 0x8FBF3F),
    ICE("I", "冰", BigElement.WATER, 0x7FD8FF),
    RAY("R", "光", BigElement.FIRE, 0xFFF2A8),
    ELECTRICITY("E", "电", BigElement.FIRE, 0xC78CFF),
    STONE("S", "石", BigElement.EARTH, 0xB8A898),
    METAL("M", "金", BigElement.EARTH, 0xFFD24A),
    FOREST("F", "林", BigElement.WOOD, 0x3FAE5A),
    LEAF("L", "叶", BigElement.WOOD, 0x9BE06A);

    private final String code;
    private final String displayName;
    private final BigElement bigElement;
    private final int color;

    ElementType(String code, String displayName, BigElement bigElement, int color) {
        this.code = code;
        this.displayName = displayName;
        this.bigElement = bigElement;
        this.color = color;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public BigElement getBigElement() {
        return bigElement;
    }

    public int getColor() {
        return color;
    }
}
