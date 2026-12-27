package name.interstellar_universe_craft.element;

/**
 * 世界观 4 大元素及克制环：水 → 火 → 木 → 土 → 水。
 * 「空」由 {@link ElementProfile#EMPTY}（bigElement == null）表示，不在此枚举中。
 */
public enum BigElement {
    WATER("水", "水"),
    FIRE("火", "火"),
    EARTH("土", "土"),
    WOOD("木", "木");

    private final String displayName;
    private final String code;

    BigElement(String displayName, String code) {
        this.displayName = displayName;
        this.code = code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCode() {
        return code;
    }

    /** 克制目标：水→火→木→土→水 */
    public BigElement restrains() {
        return switch (this) {
            case WATER -> FIRE;
            case FIRE -> WOOD;
            case WOOD -> EARTH;
            case EARTH -> WATER;
        };
    }

    /** 克制乘区 C：克制 1.2 / 被克制 0.8 / 无关系或任一方为空 1.0 */
    public static float restraintMultiplier(BigElement attacker, BigElement defender) {
        if (attacker == null || defender == null) return 1.0f;
        if (attacker.restrains() == defender) return 1.2f;
        if (defender.restrains() == attacker) return 0.8f;
        return 1.0f;
    }
}
