package com.smoothlight.client;

import com.smoothlight.client.config.SmoothLightConfig;
import com.smoothlight.client.input.KeybindManager;
import com.smoothlight.client.modules.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SmoothLightClient implements ClientModInitializer {
    public static final String VERSION = "1.0.0";
    public static SmoothLightConfig CONFIG;
    public static ModuleManager MODULES;
    public static KeybindManager KEYBINDS;

    @Override
    public void onInitializeClient() {
        CONFIG = new SmoothLightConfig();
        CONFIG.load();
        MODULES = new ModuleManager();
        MODULES.init();
        KEYBINDS = new KeybindManager();
    }
}
