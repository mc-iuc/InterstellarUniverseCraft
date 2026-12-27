package name.interstellar_universe_craft.element;

/**
 * 元素 4 个参数（矩阵纵轴）：
 * D 增伤、R 抗性、P 穿透、V 易伤。
 * 组合码 = 元素首字母 + 参数首字母，如 MD = 金元素增伤。
 */
public enum ElementParameter {
    DAMAGE_BONUS("D", "增伤", true),
    RESISTANCE("R", "抗性", false),
    PENETRATION("P", "穿透", false),
    VULNERABILITY("V", "易伤", true);

    private final String code;
    private final String displayName;
    private final boolean signed;

    ElementParameter(String code, String displayName, boolean signed) {
        this.code = code;
        this.displayName = displayName;
        this.signed = signed;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** 展示时是否带正负号（增伤/易伤为增益向，抗性/穿透为普通百分比） */
    public boolean isSigned() {
        return signed;
    }

    /** 组合码：元素首字母 + 参数首字母，如 METAL + DAMAGE_BONUS = "MD" */
    public String combinedCode(ElementType element) {
        return element.getCode() + code;
    }
}
