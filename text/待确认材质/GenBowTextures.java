import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * 生成锍曲弓相关占位贴图（拟物简化），输出到 text/待确认材质/，不进游戏。
 *  - sulfur_bow.png          16x16 物品贴图（弓）
 *  - sulfur_arrow.png        32x32 箭矢实体贴图
 * 用户确认后可自行替换/挪入。
 */
public class GenBowTextures {
    static final String OUT = "E:/Interstellar Universe Craft/interstellar-universe-craft/text/待确认材质";

    public static void main(String[] args) throws Exception {
        new File(OUT + "/item").mkdirs();
        new File(OUT + "/entity/projectiles").mkdirs();

        // 弓物品贴图 16x16
        BufferedImage bow = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        int wood = 0xFF8D6E63, darkwood = 0xFF5D4037, metal = 0xFFC8A030, stringc = 0xFFE0E0E0;
        int[][] arc = {{10,2},{8,3},{7,4},{6,5},{5,6},{5,7},{5,8},{5,9},{6,10},{7,11},{8,12},{10,13}};
        for (int[] p : arc) bow.setRGB(p[0], p[1], wood);
        for (int y = 3; y <= 12; y++) bow.setRGB(11, y, stringc);
        bow.setRGB(9, 7, metal); bow.setRGB(10, 8, metal); bow.setRGB(4, 6, darkwood);
        ImageIO.write(bow, "PNG", new File(OUT + "/item/integrator_sulfur_bow.png"));

        // 箭矢实体贴图 32x32（居中一根箭）
        BufferedImage arrow = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        int stick = 0xFF8D6E63, tip = 0xFFC8A030, feather = 0xFF3A7BFF;
        for (int y = 6; y <= 26; y++) { arrow.setRGB(16, y, stick); arrow.setRGB(15, y, stick); }
        for (int y = 4; y <= 7; y++) { arrow.setRGB(16, y, tip); arrow.setRGB(15, y, tip); }
        arrow.setRGB(16, 3, tip); arrow.setRGB(15, 3, tip);
        for (int y = 22; y <= 27; y++) {
            for (int x = 10; x <= 14; x++) if (x + y % 2 < 16) arrow.setRGB(x, y, feather);
            for (int x = 17; x <= 21; x++) if (x - y % 2 > 15) arrow.setRGB(x, y, feather);
        }
        ImageIO.write(arrow, "PNG", new File(OUT + "/entity/projectiles/sulfur_arrow.png"));

        System.out.println("DONE: integrator_sulfur_bow.png (16x16), sulfur_arrow.png (32x32)");
    }
}
