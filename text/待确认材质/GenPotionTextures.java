import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * 强能药剂 16x16 像素画模板生成器（原版药剂尺寸）。
 * - 瓶内中心：八芒星（4 主芒 + 4 斜芒），呼应星能
 * - 右下角徽标：像素字母 A / B / C，直接标明等级
 * - 三类配色：兴奋型（橙红）/ 突破型（紫金）/ 持续型（青蓝）
 * 输出：src/main/resources/assets/interstellar-universe-craft/textures/item/potent_energy_potion_*.png
 *       text/待确认材质/potion_preview.png（3x3 放大预览，不进游戏资源）
 */
public class GenPotionTextures {
    static final String OUT = "E:/Interstellar Universe Craft/interstellar-universe-craft/src/main/resources/assets/interstellar-universe-craft/textures/item";
    static final String PREVIEW = "E:/Interstellar Universe Craft/interstellar-universe-craft/text/待确认材质/potion_preview.png";
    static final int S = 16;

    static class Theme {
        final String key, cn;
        final int liquidTop, liquidMid, liquidBot, glow, accent, collar, collarHi, collarDark;
        Theme(String key, String cn, int top, int mid, int bot, int glow, int accent,
              int collar, int collarHi, int collarDark) {
            this.key = key; this.cn = cn;
            this.liquidTop = top; this.liquidMid = mid; this.liquidBot = bot;
            this.glow = glow; this.accent = accent;
            this.collar = collar; this.collarHi = collarHi; this.collarDark = collarDark;
        }
    }

    static final Theme[] THEMES = {
        new Theme("excitation", "兴奋型",
                0xFFFFC46B, 0xFFFF6B35, 0xFFAD2318, 0xFFFFE0A8, 0xFFFFE08A,
                0xFFD9A441, 0xFFFFE59A, 0xFF8C5A1B),
        new Theme("breakthrough", "突破型",
                0xFFE0B3FF, 0xFFB06BFF, 0xFF6D28D9, 0xFFF1DEFF, 0xFFFFD166,
                0xFFE0B04A, 0xFFFFE9A8, 0xFF8A5E1A),
        new Theme("sustained", "持续型",
                0xFFB8F2FF, 0xFF33CCFF, 0xFF0E6E9E, 0xFFDDF8FF, 0xFFBAE6FD,
                0xFF9CC8DC, 0xFFE0F7FF, 0xFF4A7890)
    };

    static final int OUTLINE = 0xFF2A2238;
    static final int CORK = 0xFF9C6638;
    static final int CORK_HI = 0xFFC48B52;
    static final int CORK_DARK = 0xFF5B361A;

    // 3x5 像素字母 A / B / C
    static final String[][] GLYPHS = {
        {"010", "101", "111", "101", "101"}, // A
        {"110", "101", "110", "101", "110"}, // B
        {"011", "100", "100", "100", "011"}  // C
    };

    public static void main(String[] args) throws Exception {
        new File(OUT).mkdirs();
        new File(PREVIEW).getParentFile().mkdirs();

        int scale = 10;
        int tile = S * scale;
        int gap = 24, head = 44;
        BufferedImage sheet = new BufferedImage(gap * 2 + tile * 3 + gap * 2,
                head + tile * 3 + gap, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(0xFFF4F1EA));
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        g.setColor(new Color(0xFF2A2238));
        g.drawString("强能药剂 16x16 模板（行 A/B/C · 列 兴奋/突破/持续 · 八芒星 + 字母角标）", gap, 28);

        for (int t = 0; t < 3; t++) {
            Theme th = THEMES[t];
            for (int lv = 0; lv < 3; lv++) {
                String grade = "abc".substring(lv, lv + 1);
                BufferedImage icon = draw(th, lv);
                ImageIO.write(icon, "PNG", new File(OUT + "/potent_energy_potion_" + th.key + "_" + grade + ".png"));

                int x = gap * 2 + t * tile;
                int y = head + lv * tile;
                for (int by = 0; by < tile; by += 40) {
                    for (int bx = 0; bx < tile; bx += 40) {
                        g.setColor(((bx / 40 + by / 40) % 2 == 0) ? new Color(0xFFFFFFFF) : new Color(0xFFE9E6DE));
                        g.fillRect(x + bx, y + by, 40, 40);
                    }
                }
                g.drawImage(icon.getScaledInstance(tile, tile, BufferedImage.SCALE_FAST), x, y, null);
                g.setColor(new Color(0xFF2A2238));
                g.setFont(new Font("Microsoft YaHei", Font.BOLD, 13));
                g.drawString(th.cn + " " + Character.toUpperCase(grade.charAt(0)), x + 4, y + 16);
            }
        }
        g.dispose();
        ImageIO.write(sheet, "PNG", new File(PREVIEW));
        System.out.println("DONE: 9 potion textures (16x16) + preview");
    }

    static BufferedImage draw(Theme th, int level) {
        BufferedImage img = new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB);

        // 1) 柔和外发光
        for (int y = 5; y < 16; y++) {
            for (int x = 1; x < 15; x++) {
                double d = bodyDist(x, y);
                if (d > 1.0 && d < 1.30) {
                    px(img, x, y, alpha(th.glow, (int) (45 * (1.30 - d) / 0.30)));
                }
            }
        }

        // 2) 瓶身：圆底烧瓶 + 瓶颈
        for (int y = 2; y < 16; y++) {
            for (int x = 1; x < 15; x++) {
                boolean inBody = bodyDist(x, y) <= 1.0;
                boolean inNeck = (x >= 6 && x <= 9 && y >= 2 && y <= 7);
                if (!inBody && !inNeck) continue;

                boolean neckEdge = inNeck && (x == 6 || x == 9);
                boolean bodyEdge = inBody && (bodyDist(x, y) > 0.80
                        || bodyDist(x - 1, y) > 1.0 || bodyDist(x + 1, y) > 1.0
                        || bodyDist(x, y - 1) > 1.0 || bodyDist(x, y + 1) > 1.0);

                if (inNeck && y <= 4) {
                    px(img, x, y, neckEdge ? OUTLINE : 0xFFDCE8F5);
                    continue;
                }
                if (neckEdge || bodyEdge) {
                    px(img, x, y, OUTLINE);
                    continue;
                }
                double t = Math.max(0.0, Math.min(1.0, (y - 6) / 9.0));
                int c = t < 0.45 ? mix(th.liquidTop, th.liquidMid, (int) (t / 0.45 * 100))
                                 : mix(th.liquidMid, th.liquidBot, (int) ((t - 0.45) / 0.55 * 100));
                if ((x + y) % 4 == 0) c = mix(c, th.glow, 16);
                px(img, x, y, c);
            }
        }

        // 3) 液面高光
        for (int x = 4; x <= 11; x++) {
            if (bodyDist(x, 7) <= 0.84 && (x + level) % 3 != 0) {
                px(img, x, 7, mix(th.liquidTop, th.glow, 55));
            }
        }

        // 4) 玻璃反光
        for (int y = 8; y <= 10; y++) {
            if (bodyDist(4, y) <= 0.86) px(img, 4, y, alpha(0xFFFFFFFF, 140));
        }
        px(img, 10, 13, alpha(0xFFFFFFFF, 90));

        // 5) 八芒星（4 主芒 + 4 斜芒），中心 (7,10)，芒间留液体色空隙形成清晰八角
        int cx = 7, cy = 10;
        // 柔光底（沿八芒分布）
        for (int d = -3; d <= 3; d++) {
            glowPx(img, cx + d, cy, th.glow, 55);
            glowPx(img, cx, cy + d, th.glow, 55);
        }
        for (int d = -2; d <= 2; d += 4) {
            glowPx(img, cx + d, cy + d, th.glow, 45);
            glowPx(img, cx + d, cy - d, th.glow, 45);
        }
        // 4 主芒（横竖长 3）
        for (int d = -3; d <= 3; d++) {
            int a = Math.abs(d) == 3 ? 185 : 245;
            px(img, cx + d, cy, alpha(0xFFFFFFFF, a));
            px(img, cx, cy + d, alpha(0xFFFFFFFF, a));
        }
        // 4 斜芒（仅外端两点，与主芒之间留 1px 空隙）
        px(img, cx - 2, cy - 2, alpha(0xFFFFFFFF, 225));
        px(img, cx + 2, cy - 2, alpha(0xFFFFFFFF, 225));
        px(img, cx - 2, cy + 2, alpha(0xFFFFFFFF, 225));
        px(img, cx + 2, cy + 2, alpha(0xFFFFFFFF, 225));
        px(img, cx, cy, 0xFFFFFFFF);

        // 6) 金属颈环（y=5..6, x=5..10）
        for (int x = 5; x <= 10; x++) {
            px(img, x, 5, x == 5 || x == 10 ? OUTLINE : th.collarHi);
            px(img, x, 6, x == 5 || x == 10 ? OUTLINE : th.collarDark);
        }
        px(img, 7, 5, th.accent);

        // 7) 木塞（y=0..2, x=6..9）
        for (int y = 0; y <= 2; y++) {
            for (int x = 6; x <= 9; x++) {
                if (y == 0 || x == 6 || x == 9) px(img, x, y, CORK_DARK);
                else if (y == 1) px(img, x, y, CORK_HI);
                else px(img, x, y, CORK);
            }
        }
        px(img, 7, 0, CORK_HI);

        // 8) 右下角等级徽标 + 像素字母 A/B/C（内部 4x5，完整容纳 3x5 字形）
        int bx = 11, by = 9;
        int badgeBg = mix(th.liquidBot, OUTLINE, 45);
        for (int y = by; y <= 15; y++) {
            for (int x = bx; x <= 15; x++) {
                boolean border = (x == bx || x == 15 || y == by || y == 15);
                px(img, x, y, border ? OUTLINE : badgeBg);
            }
        }
        String[] glyph = GLYPHS[level];
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 3; col++) {
                if (glyph[row].charAt(col) == '1') {
                    px(img, bx + 1 + col, by + 1 + row, 0xFFFFFFFF);
                }
            }
        }
        return img;
    }

    /** 归一化椭圆距离：中心 (7.5, 10.5)，rx=5.2, ry=4.9 */
    static double bodyDist(double x, double y) {
        double dx = (x - 7.5) / 5.2;
        double dy = (y - 10.5) / 4.9;
        return Math.sqrt(dx * dx + dy * dy);
    }

    static void glowPx(BufferedImage img, int x, int y, int color, int a) {
        int old = img.getRGB(x, y);
        if ((old >>> 24) == 0) px(img, x, y, alpha(color, a));
        else px(img, x, y, mix(old, color, a * 35 / 255));
    }

    static void px(BufferedImage img, int x, int y, int argb) {
        if (x >= 0 && x < S && y >= 0 && y < S) img.setRGB(x, y, argb);
    }

    static int alpha(int argb, int a) {
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    static int mix(int a, int b, int pct) {
        pct = Math.max(0, Math.min(100, pct));
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int r = ar + (br - ar) * pct / 100;
        int g = ag + (bg - ag) * pct / 100;
        int bl = ab + (bb - ab) * pct / 100;
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
