import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * 生成 STE 星能条贴图（8x120）：
 *  - ste_frame.png：白框 + 透明内部（框在上层，内部透明让下层蓝条透出）
 *  - ste_fill.png ：蓝色填充（带一点明暗，纯色也可自行改）
 * 输出：src/main/resources/assets/interstellar-universe-craft/textures/gui/
 */
public class GenSteTexture {
    static final String OUT = "E:/Interstellar Universe Craft/interstellar-universe-craft/src/main/resources/assets/interstellar-universe-craft/textures/gui";
    static final int W = 8, H = 120;

    public static void main(String[] args) throws Exception {
        new File(OUT).mkdirs();

        // 框：白边 1px，内部透明（让下层蓝条透出）；每边外扩 20px 透明，框内容仍从 (20,20) 开始
        int pad = 20;
        int fw = W + pad * 2, fh = H + pad * 2;
        BufferedImage frame = new BufferedImage(fw, fh, BufferedImage.TYPE_INT_ARGB);
        int white = 0xFFFFFFFF, transparent = 0x00000000;
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                boolean border = (x == 0 || x == W - 1 || y == 0 || y == H - 1);
                frame.setRGB(x + pad, y + pad, border ? white : transparent);
            }
        }
        ImageIO.write(frame, "PNG", new File(OUT + "/ste_frame.png"));

        // 填充：左高光、主蓝、右暗
        BufferedImage fill = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        int hi = 0xFF6A9BFF, main = 0xFF3A7BFF, dark = 0xFF2A5BDF;
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int c = (x == 1) ? hi : (x == W - 2) ? dark : main;
                fill.setRGB(x, y, c);
            }
        }
        ImageIO.write(fill, "PNG", new File(OUT + "/ste_fill.png"));

        System.out.println("DONE: ste_frame.png (" + fw + "x" + fh + ", 每边20px透明), ste_fill.png (8x120)");
    }
}
