package name.interstellar_universe_craft.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** 客户端按键状态查询（仅客户端环境调用） */
public final class ClientKeyState {
    private ClientKeyState() {
    }

    /** 当前是否按住 W（物品栏悬停物品时用于展开/收起技能详情） */
    public static boolean isWDown() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getWindow() == null) return false;
        return InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_W);
    }
}
