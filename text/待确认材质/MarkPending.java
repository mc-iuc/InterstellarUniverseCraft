import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * 给「已放入材质清单」中的 21 张 item 贴图左上角加 3 个黑色像素，标记「待定」。
 * 用法：java MarkPending.java add    （加标记）
 *      java MarkPending.java remove （去标记，还原左上角为透明）
 * 输出直接覆盖资源目录中的贴图。
 */
public class MarkPending {
    static final String DIR = "E:/Interstellar Universe Craft/interstellar-universe-craft/src/main/resources/assets/interstellar-universe-craft/textures/item";

    static final String[] FILES = {
        "aluminium_nugget", "earth_phase_dust_crystal", "elastic_alloy", "energy_core_module",
        "energy_storage_battery", "integrator_sulfur_bow", "manifest_star_metal", "metal_coin",
        "metal_dust", "niobium_ingot", "niobium_nugget", "potent_energy_potion", "raw_aluminium",
        "raw_niobium", "raw_tungsten", "spring", "starcluster_stone", "sulfur_bow_blueprint",
        "sulfur_metal_crown", "sulfur_metal_star", "sunken_earth_heavy_metal"
    };

    public static void main(String[] args) throws Exception {
        boolean add = args.length == 0 || "add".equals(args[0]);
        for (String name : FILES) {
            File f = new File(DIR + "/" + name + ".png");
            BufferedImage im = ImageIO.read(f);
            if (im == null) { System.out.println("跳过(不存在): " + name); continue; }
            // 左上角三个像素 (0,0) (1,0) (2,0)
            for (int x = 0; x < 3; x++) {
                im.setRGB(x, 0, add ? 0xFF000000 : 0x00000000);
            }
            ImageIO.write(im, "PNG", f);
        }
        System.out.println((add ? "已加待定标记" : "已去除标记") + "：" + FILES.length + " 张");
    }
}
