package com.smoothlight.client.mixin;

import com.smoothlight.client.SmoothLightClient;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void smoothlight$tick(CallbackInfo ci) {
        if (SmoothLightClient.KEYBINDS != null) SmoothLightClient.KEYBINDS.tick();
        if (SmoothLightClient.MODULES != null) SmoothLightClient.MODULES.tick();
    }
}
