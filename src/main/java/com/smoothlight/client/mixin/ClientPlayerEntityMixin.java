package com.smoothlight.client.mixin;

import com.smoothlight.client.SmoothLightClient;
import com.smoothlight.client.modules.combat.AimAssist;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {
    @Shadow public float yaw;
    @Shadow public float pitch;

    @Inject(method = "sendMovementPackets", at = @At("HEAD"))
    private void smoothlight$applyAim(CallbackInfo ci) {
        AimAssist aa = SmoothLightClient.MODULES.aimAssist;
        if (aa != null && aa.hasActiveTarget()) {
            this.yaw = aa.getYaw();
            this.pitch = aa.getPitch();
        }
    }
}
