package com.smoothlight.client.input;

import com.smoothlight.client.SmoothLightClient;
import com.smoothlight.client.ui.ClickGUI;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class KeybindManager {
    private boolean menuPressed = false;

    public void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen != null) { menuPressed = false; return; }
        long win = mc.getWindow().getHandle();
        int key = SmoothLightClient.CONFIG.menuKey;
        boolean pressed = key >= 0 && GLFW.glfwGetKey(win, key) == GLFW.GLFW_PRESS;
        if (pressed && !menuPressed) mc.openScreen(new ClickGUI());
        menuPressed = pressed;
    }
}
