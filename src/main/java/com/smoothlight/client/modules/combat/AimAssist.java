package com.smoothlight.client.modules.combat;

import com.smoothlight.client.SmoothLightClient;
import com.smoothlight.client.config.SmoothLightConfig;
import com.smoothlight.client.modules.Module;
import com.smoothlight.client.util.RotationUtil;
import com.smoothlight.client.util.TargetFinder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class AimAssist extends Module {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private Entity target;
    private float outYaw, outPitch;
    private boolean hasTarget;
    private long lastClick;

    public AimAssist() { super("AimAssist"); }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) { hasTarget = false; return; }
        SmoothLightConfig cfg = SmoothLightClient.CONFIG;
        if (!cfg.aimEnabled) { hasTarget = false; return; }

        boolean active;
        if (cfg.aimToggle) active = enabled;
        else active = enabled || isKeyDown(cfg.aimKey);

        if (!active) { hasTarget = false; return; }

        Entity t = TargetFinder.findTarget(mc, cfg.fov, cfg.range, cfg.throughWalls, cfg.targetPriority);
        if (t == null) { hasTarget = false; return; }

        target = t;
        hasTarget = true;

        Vec3d eye = mc.player.getPos().add(0, mc.player.getStandingEyeHeight(), 0);
        Vec3d aim = TargetFinder.getAimPoint(t, cfg.boneHead);
        RotationUtil.Rotation goal = RotationUtil.rotationTo(eye, aim);

        float dYaw = MathHelper.wrapDegrees(goal.yaw - mc.player.yaw);
        float dPitch = goal.pitch - mc.player.pitch;

        if (cfg.microJitter) {
            dYaw += (float)((Math.random() - 0.5) * 2 * cfg.jitterAmount);
            dPitch += (float)((Math.random() - 0.5) * 2 * cfg.jitterAmount * 0.5);
        }

        float step = Math.min(1f, cfg.aimSpeed * 0.5f);
        float sYaw = dYaw * step;
        float sPitch = dPitch * step;

        if (cfg.gcdFix) {
            sYaw = RotationUtil.applyGcd(sYaw);
            sPitch = RotationUtil.applyGcd(sPitch);
        }

        outYaw = mc.player.yaw + sYaw;
        outPitch = MathHelper.clamp(mc.player.pitch + sPitch, -90f, 90f);

        if (cfg.clickAssist) {
            long now = System.currentTimeMillis();
            long interval = (long)(1000.0 / Math.max(1.0, cfg.clickCps));
            if (now - lastClick >= interval && mc.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
                if (mc.interactionManager != null && t.isAlive()) {
                    mc.interactionManager.attackEntity(mc.player, t);
                    mc.player.swingHand(mc.player.getActiveHand());
                    lastClick = now;
                }
            }
        }
    }

    public boolean hasActiveTarget() { return hasTarget && target != null && target.isAlive(); }
    public float getYaw() { return outYaw; }
    public float getPitch() { return outPitch; }
    public Entity getTarget() { return target; }

    private static boolean isKeyDown(int key) {
        if (key < 0) return false;
        long win = mc.getWindow().getHandle();
        return GLFW.glfwGetKey(win, key) == GLFW.GLFW_PRESS;
    }
}
