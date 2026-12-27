import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * 程序化生成 Minecraft 像素材质（拟物简化风格）。
 * 物品/方块 16x16，村民职业贴图 64x64（基于现有 star_hunter.png 做色调变换，保留 UV 布局）。
 * 输出目录：text/待确认材质/{item,block,entity}/
 */
public class GenTextures {
    static final String OUT = "E:/Interstellar Universe Craft/interstellar-universe-craft/text/待确认材质";

    static class C {
        BufferedImage im = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = im.createGraphics();
        C() { g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF); }
        void px(int x, int y, Color c) { g.setColor(c); g.fillRect(x, y, 1, 1); }
        void r(int x, int y, int w, int h, Color c) { g.setColor(c); g.fillRect(x, y, w, h); }
    }

    static Color col(String s) { return Color.decode(s); }

    static void save(String dir, String name, BufferedImage im) throws Exception {
        ImageIO.write(im, "PNG", new File(OUT + "/" + dir + "/" + name + ".png"));
    }

    public static void main(String[] args) throws Exception {
        // ---- 21 个独立物品 ----
        ore("raw_tungsten", "#5A5A66", "#8A8A99", "#3A3A44");
        ore("raw_aluminium", "#B8BCC8", "#E0E4EC", "#888C98");
        nugget("aluminium_nugget", "#B8BCC8", "#E0E4EC", "#888C98");
        ingot("niobium_ingot", "#5A7088", "#88A0B8", "#3A5068");
        ore("raw_niobium", "#5A7088", "#88A0B8", "#3A5068");
        nugget("niobium_nugget", "#5A7088", "#88A0B8", "#3A5068");
        crystal("earth_phase_dust_crystal", "#8B6F47", "#C0A070", "#5A4530");
        alloy("elastic_alloy");
        bow("integrator_sulfur_bow");
        star("manifest_star_metal", "#C8A030", "#FFD860", "#8A6A10");
        stoneStar("starcluster_stone");
        coin("metal_coin", "#C8A030", "#FFD860", "#8A6A10");
        spring("spring");
        dust("metal_dust", "#C8A030", "#FFD860");
        core("energy_core_module");
        battery("energy_storage_battery");
        crown("sulfur_metal_crown", "#C8A030", "#FFD860", "#8A6A10");
        heavy("sunken_earth_heavy_metal");
        potion("potent_energy_potion");
        star("sulfur_metal_star", "#C8A030", "#FFD860", "#8A6A10");
        scroll("sulfur_bow_blueprint");

        // ---- 5 个方块 ----
        metalBlock("tungsten_block", "#5A5A66", "#8A8A99", "#3A3A44");
        metalBlock("aluminium_block", "#B8BCC8", "#E0E4EC", "#888C98");
        oreBlock("aluminium_ore", "#7A7A7A", "#9A9A9A", "#5A5A5A", "#D8DCE4");
        oreBlock("deepslate_aluminium_ore", "#3A3A42", "#55555E", "#282830", "#D8DCE4");
        lamp("lamp");

        // ---- 1 个村民职业（64x64）----
        villagerStargazer();

        System.out.println("DONE: 21 items + 5 blocks + 1 villager profession");
    }

    // ---------- 物品绘制 ----------

    static void ore(String name, String bs, String ls, String ds) throws Exception {
        C c = new C(); Color b = col(bs), l = col(ls), d = col(ds);
        c.r(6, 2, 4, 1, d); c.r(4, 3, 8, 1, d); c.r(3, 4, 10, 1, d);
        c.r(2, 5, 12, 1, d); c.r(2, 6, 12, 1, d); c.r(2, 7, 12, 1, d);
        c.r(3, 8, 10, 1, d); c.r(4, 9, 8, 1, d); c.r(5, 10, 6, 1, d);
        c.r(6, 3, 4, 1, b); c.r(4, 4, 8, 1, b); c.r(3, 5, 10, 1, b);
        c.r(3, 6, 10, 1, b); c.r(3, 7, 10, 1, b); c.r(4, 8, 8, 1, b);
        c.r(5, 9, 6, 1, b);
        c.r(6, 4, 2, 1, l); c.r(5, 5, 2, 1, l); c.px(8, 5, l);
        c.r(7, 6, 2, 1, l); c.px(10, 7, l); c.r(6, 8, 2, 1, l);
        save("item", name, c.im);
    }

    static void ingot(String name, String bs, String ls, String ds) throws Exception {
        C c = new C(); Color b = col(bs), l = col(ls), d = col(ds);
        c.r(6, 4, 4, 1, d); c.r(5, 5, 6, 1, d); c.r(4, 6, 8, 1, d);
        c.r(3, 7, 10, 1, d); c.r(3, 8, 10, 1, d); c.r(4, 9, 8, 1, d);
        c.r(5, 10, 6, 1, d);
        c.r(6, 5, 4, 1, b); c.r(5, 6, 6, 1, b); c.r(4, 7, 8, 1, b);
        c.r(4, 8, 8, 1, b); c.r(5, 9, 6, 1, b);
        c.r(6, 4, 4, 1, l); c.r(5, 5, 6, 1, l); c.r(4, 6, 2, 1, l);
        save("item", name, c.im);
    }

    static void nugget(String name, String bs, String ls, String ds) throws Exception {
        C c = new C(); Color b = col(bs), l = col(ls), d = col(ds);
        c.r(7, 5, 2, 1, d); c.r(6, 6, 4, 1, d); c.r(5, 7, 6, 1, d);
        c.r(5, 8, 6, 1, d); c.r(6, 9, 4, 1, d); c.r(7, 10, 2, 1, d);
        c.r(7, 6, 2, 1, b); c.r(6, 7, 4, 1, b); c.r(6, 8, 4, 1, b);
        c.r(7, 9, 2, 1, b); c.r(7, 6, 1, 1, l); c.px(6, 7, l);
        save("item", name, c.im);
    }

    static void crystal(String name, String bs, String ls, String ds) throws Exception {
        C c = new C(); Color b = col(bs), l = col(ls), d = col(ds);
        c.r(7, 2, 2, 1, d); c.r(6, 3, 4, 1, d); c.r(5, 4, 6, 1, d);
        c.r(4, 5, 8, 1, d); c.r(4, 6, 8, 1, d); c.r(4, 7, 8, 1, d);
        c.r(5, 8, 6, 1, d); c.r(6, 9, 4, 1, d); c.r(7, 10, 2, 1, d);
        c.r(7, 3, 2, 1, b); c.r(6, 4, 4, 1, b); c.r(5, 5, 6, 1, b);
        c.r(5, 6, 6, 1, b); c.r(5, 7, 6, 1, b); c.r(6, 8, 4, 1, b);
        c.r(7, 9, 2, 1, b);
        c.px(7, 4, l); c.px(6, 5, l); c.r(7, 6, 2, 1, l); c.px(9, 7, l);
        save("item", name, c.im);
    }

    static void alloy(String name) throws Exception {
        C c = new C(); Color d = col("#5A5A66"), b = col("#9AA0AA"), l = col("#D0D4DC"), a = col("#C8A030");
        c.r(3, 3, 10, 10, d); c.r(4, 4, 8, 8, b);
        c.r(5, 5, 6, 1, l); c.r(5, 6, 6, 1, l);
        c.r(4, 8, 8, 1, d); c.r(4, 10, 8, 1, d);
        c.r(6, 8, 4, 1, a); c.r(6, 10, 4, 1, a);
        save("item", name, c.im);
    }

    static void bow(String name) throws Exception {
        C c = new C(); Color w = col("#8D6E63"), m = col("#C8A030"), s = col("#E0E0E0"), d = col("#5D4037");
        int[][] arc = {{10, 2}, {8, 3}, {7, 4}, {6, 5}, {5, 6}, {5, 7}, {5, 8}, {5, 9}, {6, 10}, {7, 11}, {8, 12}, {10, 13}};
        for (int[] p : arc) c.px(p[0], p[1], w);
        for (int y = 3; y <= 12; y++) c.px(11, y, s);
        c.r(9, 7, 2, 2, m); c.px(9, 7, d); c.px(10, 8, col("#FFD860"));
        save("item", name, c.im);
    }

    static void star(String name, String bs, String ls, String ds) throws Exception {
        C c = new C(); Color b = col(bs), l = col(ls), d = col(ds);
        c.r(7, 2, 2, 2, d); c.r(6, 4, 4, 1, d); c.r(3, 5, 10, 1, d);
        c.r(4, 6, 8, 1, d); c.r(5, 7, 6, 2, d); c.r(4, 9, 8, 1, d);
        c.r(3, 10, 10, 1, d); c.r(6, 11, 4, 1, d); c.r(7, 12, 2, 2, d);
        c.r(7, 3, 2, 1, b); c.r(6, 5, 4, 1, b); c.r(4, 6, 8, 1, b);
        c.r(5, 7, 6, 2, b); c.r(5, 9, 6, 1, b); c.r(4, 10, 8, 1, b);
        c.r(7, 11, 2, 1, b);
        c.r(7, 4, 2, 1, l); c.r(6, 6, 4, 1, l); c.px(7, 7, l); c.px(8, 8, l);
        save("item", name, c.im);
    }

    static void stoneStar(String name) throws Exception {
        C c = new C(); Color d = col("#4A4A52"), b = col("#72727C"), l = col("#9A9AA4"), s = col("#4FC3F7");
        c.r(5, 3, 6, 1, d); c.r(3, 4, 10, 1, d); c.r(2, 5, 12, 6, d);
        c.r(3, 11, 10, 1, d); c.r(5, 12, 6, 1, d);
        c.r(5, 4, 6, 1, b); c.r(3, 5, 10, 6, b); c.r(5, 11, 6, 1, b);
        c.px(6, 5, l); c.px(10, 6, l); c.r(8, 8, 2, 1, l); c.px(5, 10, l);
        c.px(7, 6, s); c.px(8, 7, s); c.px(7, 8, s); c.px(6, 7, s);
        save("item", name, c.im);
    }

    static void coin(String name, String bs, String ls, String ds) throws Exception {
        C c = new C(); Color b = col(bs), l = col(ls), d = col(ds);
        c.r(6, 3, 4, 1, d); c.r(4, 4, 8, 1, d); c.r(3, 5, 10, 1, d);
        c.r(3, 6, 10, 3, d); c.r(4, 9, 8, 1, d); c.r(6, 10, 4, 1, d);
        c.r(6, 4, 4, 1, b); c.r(4, 5, 8, 1, b); c.r(4, 6, 8, 3, b);
        c.r(4, 9, 8, 1, b); c.r(6, 10, 4, 1, b);
        c.r(6, 5, 4, 1, l); c.px(7, 7, l); c.px(8, 7, l); c.r(7, 8, 2, 1, l);
        save("item", name, c.im);
    }

    static void spring(String name) throws Exception {
        C c = new C(); Color m = col("#9E9E9E"), l = col("#E0E0E0"), d = col("#616161");
        c.r(5, 3, 6, 1, d); c.r(4, 4, 1, 1, m); c.px(11, 5, m);
        c.px(4, 6, m); c.px(11, 7, m); c.px(4, 8, m); c.px(11, 9, m);
        c.r(5, 10, 6, 1, d); c.r(5, 5, 1, 1, l); c.px(10, 8, l); c.r(6, 11, 4, 1, l);
        save("item", name, c.im);
    }

    static void dust(String name, String bs, String ls) throws Exception {
        C c = new C(); Color b = col(bs), l = col(ls);
        int[][] pts = {{3, 4}, {6, 3}, {9, 5}, {12, 3}, {4, 7}, {7, 6}, {11, 7},
                {2, 9}, {5, 10}, {8, 9}, {12, 10}, {4, 12}, {9, 12}, {7, 13}, {11, 13}, {6, 8}};
        for (int[] p : pts) c.px(p[0], p[1], b);
        for (int[] p : new int[][]{{4, 4}, {7, 6}, {12, 10}, {5, 10}}) c.px(p[0], p[1], l);
        save("item", name, c.im);
    }

    static void core(String name) throws Exception {
        C c = new C(); Color d = col("#37474F"), b = col("#546E7A"), a = col("#40C4FF"), l = col("#B3E5FC");
        c.r(3, 3, 10, 10, d); c.r(4, 4, 8, 8, b);
        c.r(5, 4, 2, 1, a); c.r(9, 11, 2, 1, a); c.r(4, 6, 1, 2, a); c.r(11, 8, 1, 2, a);
        c.r(6, 6, 4, 4, d); c.r(7, 7, 2, 2, l); c.px(7, 7, Color.WHITE);
        save("item", name, c.im);
    }

    static void battery(String name) throws Exception {
        C c = new C(); Color d = col("#37474F"), b = col("#607D8B"), a = col("#66BB6A"), l = col("#A5D6A7"), t = col("#FFD860");
        c.r(6, 2, 4, 1, d); c.r(4, 3, 8, 1, d); c.r(3, 4, 10, 9, d); c.r(4, 13, 8, 1, d);
        c.r(4, 4, 8, 1, b); c.r(4, 5, 8, 7, b); c.r(4, 12, 8, 1, b);
        c.r(5, 6, 6, 5, a); c.r(6, 7, 1, 3, t); c.r(6, 9, 4, 1, t);
        c.px(5, 6, l); c.px(10, 10, l);
        save("item", name, c.im);
    }

    static void crown(String name, String bs, String ls, String ds) throws Exception {
        C c = new C(); Color b = col(bs), l = col(ls), d = col(ds), g = col("#EF5350");
        c.r(3, 4, 2, 4, d); c.r(7, 3, 2, 5, d); c.r(11, 4, 2, 4, d); c.r(3, 8, 10, 4, d);
        c.r(4, 5, 1, 3, b); c.r(7, 4, 2, 4, b); c.r(11, 5, 1, 3, b); c.r(4, 9, 8, 2, b);
        c.px(7, 3, l); c.px(3, 4, l); c.px(11, 4, l); c.r(7, 10, 2, 1, g);
        save("item", name, c.im);
    }

    static void heavy(String name) throws Exception {
        C c = new C(); Color d = col("#3E2F27"), b = col("#6D5442"), l = col("#95775C");
        c.r(2, 3, 12, 11, d); c.r(3, 4, 10, 9, b);
        c.r(4, 5, 8, 1, l); c.r(4, 6, 2, 5, l); c.r(10, 6, 2, 5, l);
        c.r(6, 9, 4, 2, d); c.px(7, 10, col("#FFD860"));
        save("item", name, c.im);
    }

    static void potion(String name) throws Exception {
        C c = new C(); Color d = col("#5D4037"), gl = col("#B3E5FC"), a = col("#7E57C2"), l = col("#D1C4E9"), w = col("#E1F5FE");
        c.r(7, 2, 2, 2, d); c.r(6, 4, 4, 1, d); c.r(5, 5, 6, 1, d);
        c.r(4, 6, 8, 7, d); c.r(5, 13, 6, 1, d);
        c.r(5, 6, 6, 1, gl); c.r(5, 7, 6, 6, gl); c.r(6, 13, 4, 1, gl);
        c.r(5, 9, 6, 4, a); c.r(6, 10, 1, 3, l); c.px(8, 11, w);
        save("item", name, c.im);
    }

    static void scroll(String name) throws Exception {
        C c = new C(); Color wood = col("#8D6E63"), paper = col("#EFEBD8"), ink = col("#37474F"), gold = col("#C8A030");
        c.r(3, 2, 10, 2, wood); c.r(3, 12, 10, 2, wood);
        c.r(4, 4, 8, 8, paper); c.r(3, 4, 1, 8, wood); c.r(12, 4, 1, 8, wood);
        c.r(5, 6, 6, 1, ink); c.r(5, 8, 6, 1, ink); c.r(5, 10, 4, 1, ink);
        c.px(6, 5, gold); c.px(10, 11, gold);
        save("item", name, c.im);
    }

    // ---------- 方块绘制 ----------

    static void metalBlock(String name, String bs, String ls, String ds) throws Exception {
        C c = new C(); Color d = col(ds), b = col(bs), l = col(ls);
        c.r(0, 0, 16, 16, d); c.r(1, 1, 14, 14, b);
        c.r(2, 2, 12, 1, l); c.r(2, 2, 1, 12, l);
        c.px(3, 3, l); c.px(12, 3, l); c.px(3, 12, l); c.px(12, 12, l);
        c.r(5, 7, 6, 2, d); c.r(6, 8, 4, 1, b);
        save("block", name, c.im);
    }

    static void oreBlock(String name, String ss, String sl, String sd, String os) throws Exception {
        C c = new C(); Color d = col(sd), s = col(ss), l = col(sl), o = col(os);
        c.r(0, 0, 16, 16, d); c.r(1, 1, 14, 14, s);
        c.r(2, 2, 12, 1, l); c.px(2, 3, l); c.px(3, 2, l);
        c.r(3, 4, 3, 2, o); c.r(9, 3, 3, 3, o);
        c.r(5, 9, 4, 3, o); c.r(11, 10, 2, 2, o);
        c.px(4, 4, Color.WHITE); c.px(10, 4, Color.WHITE); c.px(6, 10, Color.WHITE);
        save("block", name, c.im);
    }

    static void lamp(String name) throws Exception {
        C c = new C(); Color d = col("#5D4037"), g = col("#FFF9C4"), l = col("#FFEB3B"), w = col("#FFFFFF");
        c.r(2, 2, 12, 12, d); c.r(3, 3, 10, 10, g);
        c.r(5, 5, 6, 6, l); c.r(7, 7, 2, 2, w);
        c.px(4, 4, w); c.px(11, 11, w); c.px(4, 11, w); c.px(11, 4, w);
        save("block", name, c.im);
    }

    // ---------- 村民职业（64x64）----------

    static void villagerStargazer() throws Exception {
        File src = new File("E:/Interstellar Universe Craft/interstellar-universe-craft/src/main/resources/assets/interstellar-universe-craft/textures/entity/villager/profession/star_hunter.png");
        BufferedImage im = ImageIO.read(src);
        int w = im.getWidth(), h = im.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = im.getRGB(x, y);
                int a = (argb >> 24) & 0xFF;
                if (a == 0) { out.setRGB(x, y, argb); continue; }
                int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
                // 暖色（棕/橙/金）→ 紫蓝星象色调，保留明暗关系
                int nr = clamp((int) (r * 0.62));
                int ng = clamp((int) (g * 0.52));
                int nb = clamp((int) (b * 1.05 + 55));
                out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        // 在身体正面区域点缀星星（村民皮肤身体约 x=20..43, y=20..31）
        g2.setColor(col("#B39DDB"));
        g2.fillRect(24, 22, 2, 2); g2.fillRect(31, 24, 1, 1); g2.fillRect(36, 21, 2, 2);
        g2.fillRect(28, 27, 1, 1); g2.fillRect(22, 26, 1, 1);
        g2.setColor(col("#E1BEE7"));
        g2.fillRect(24, 22, 1, 1); g2.fillRect(36, 21, 1, 1);
        g2.dispose();
        save("entity", "stargazer", out);
    }

    static int clamp(int v) { return Math.max(0, Math.min(255, v)); }
}
