import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * 观星台 / 储星台 GUI 底图：沿用原设计，仅把最外圈边框改为原版凹陷角样式。
 * - 176x120，与 Screen 的 backgroundWidth/Height 一致
 * - 四角 2x2 透明切角、2px 深灰外框、内侧 1px 白高光 / 深灰阴影、角凹陷黑描边
 * - 内部像素（大内凹框、底部星空带、星点、月亮/星辉徽标）全部保留原图
 */
public class GenGuiTextures {
    static final String GUI = "E:/Interstellar Universe Craft/interstellar-universe-craft/src/main/resources/assets/interstellar-universe-craft/textures/gui";
    static final String BASE = "E:/Interstellar Universe Craft/interstellar-universe-craft/text/待确认材质";
    static final String PREVIEW = BASE + "/gui_preview.png";
    static final int W = 176, H = 120;

    static final int BORDER_DARK = 0xFF373737;
    static final int BORDER_SHADOW = 0xFF000000;
    static final int HIGHLIGHT = 0xFFFFFFFF;
    static final int SHADOW_LINE = 0xFF555555;

    public static void main(String[] args) throws Exception {
        BufferedImage gazing = build(BASE + "/gui_base_gazing.png");
        BufferedImage storage = build(BASE + "/gui_base_storage.png");
        ImageIO.write(gazing, "PNG", new File(GUI + "/star_gazing_table.png"));
        ImageIO.write(storage, "PNG", new File(GUI + "/star_storage_table.png"));

        int scale = 2, gap = 30, head = 50;
        BufferedImage sheet = new BufferedImage(gap * 3 + W * scale * 2, head + H * scale + gap,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(0xFFF4F1EA));
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        g.setColor(new Color(0xFF2A2238));
        g.drawString("观星台 / 储星台 GUI 底图（仅改原版凹陷角边框）", gap, 32);
        g.drawImage(gazing.getScaledInstance(W * scale, H * scale, BufferedImage.SCALE_FAST), gap, head, null);
        g.drawImage(storage.getScaledInstance(W * scale, H * scale, BufferedImage.SCALE_FAST),
                gap * 2 + W * scale, head, null);
        ImageIO.write(sheet, "PNG", new File(PREVIEW));
        System.out.println("GUI textures generated: " + W + "x" + H);
    }

    static BufferedImage build(String basePath) throws Exception {
        BufferedImage img = ImageIO.read(new File(basePath));
        if (img.getWidth() != W || img.getHeight() != H) {
            throw new IllegalArgumentException("Base size mismatch: " + basePath);
        }
        // 只处理最外圈 0..2px，其余像素原样保留
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int dl = x, dr = W - 1 - x, dt = y, db = H - 1 - y;
                if (dl >= 3 && dr >= 3 && dt >= 3 && db >= 3) continue;
                boolean corner = (dl < 2 && dt < 2) || (dr < 2 && dt < 2)
                        || (dl < 2 && db < 2) || (dr < 2 && db < 2);
                if (corner) {
                    img.setRGB(x, y, 0x00000000);
                } else if (dl < 2 || dr < 2 || dt < 2 || db < 2) {
                    img.setRGB(x, y, BORDER_DARK);
                } else if (dt == 2 || dl == 2) {
                    img.setRGB(x, y, HIGHLIGHT);
                } else {
                    img.setRGB(x, y, SHADOW_LINE);
                }
            }
        }
        // 凹陷切角内侧 1px 黑描边
        for (int[] c : new int[][]{{2, 0}, {W - 3, 0}, {2, H - 1}, {W - 3, H - 1},
                {0, 2}, {W - 1, 2}, {0, H - 3}, {W - 1, H - 3}}) {
            img.setRGB(c[0], c[1], BORDER_SHADOW);
        }
        return img;
    }
}
