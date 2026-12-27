package name.interstellar_universe_craft.element;

/**
 * 单个生物（含玩家）的元素参数档案：大元素归属 + 8 元素 × 4 参数（乘区数值）。
 * bigElement == null 即「空」：任一方为空时克制乘区 C = 1.0。
 * 用于面板展示与元素伤害结算（见 {@link ElementDamage}）。
 */
public final class ElementProfile {
    /** 默认「空」档案：无大元素归属，所有参数为 0 */
    public static final ElementProfile EMPTY = new ElementProfile(null);

    private final BigElement bigElement;
    private final float[][] values = new float[ElementType.values().length][ElementParameter.values().length];

    private ElementProfile(BigElement bigElement) {
        this.bigElement = bigElement;
    }

    /** 创建一个指定大元素归属的空参数档案 */
    public static ElementProfile of(BigElement bigElement) {
        return new ElementProfile(bigElement);
    }

    /** 创建一个指定大元素归属的档案，并批量填入 8×4 参数 */
    public static ElementProfile of(BigElement bigElement, float[][] values) {
        ElementProfile profile = new ElementProfile(bigElement);
        for (ElementType e : ElementType.values()) {
            for (ElementParameter p : ElementParameter.values()) {
                if (e.ordinal() < values.length && p.ordinal() < values[e.ordinal()].length) {
                    profile.values[e.ordinal()][p.ordinal()] = values[e.ordinal()][p.ordinal()];
                }
            }
        }
        return profile;
    }

    /** 大元素归属；null 表示「空」 */
    public BigElement getBigElement() {
        return bigElement;
    }

    /** 是否为「空」（未指定大元素归属） */
    public boolean isEmpty() {
        return bigElement == null;
    }

    /** 是否存在任意非零参数值（用于「空」档案叠加附魔加成后仍能显示对应数值） */
    public boolean hasAnyValue() {
        for (float[] row : values) {
            for (float v : row) {
                if (v != 0.0f) return true;
            }
        }
        return false;
    }

    public float get(ElementType element, ElementParameter parameter) {
        return values[element.ordinal()][parameter.ordinal()];
    }

    /** 链式设置参数（构建期使用） */
    public ElementProfile set(ElementType element, ElementParameter parameter, float value) {
        values[element.ordinal()][parameter.ordinal()] = value;
        return this;
    }
}
