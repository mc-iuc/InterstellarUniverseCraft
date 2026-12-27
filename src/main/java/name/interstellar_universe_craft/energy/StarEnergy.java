package name.interstellar_universe_craft.energy;

/**
 * 星能（STE）状态：基础上限 200，可被 [能量恢复上限突破] 临时提高（capBonus），随时间自动增长。
 */
public class StarEnergy {
    public static final int BASE_MAX = 200;
    private static int capBonus = 0;
    private static int current = 0;

    public static int getMax() {
        return BASE_MAX + capBonus;
    }

    public static int get() {
        return current;
    }

    public static void set(int value) {
        current = Math.max(0, Math.min(getMax(), value));
    }

    public static void add(int amount) {
        set(current + amount);
    }

    /** 设置上限加成（>= 0）；调用后立即按新上限重新钳制当前值（用于效果到期截断）。 */
    public static void setCapBonus(int bonus) {
        capBonus = Math.max(0, bonus);
        set(current);
    }
}
