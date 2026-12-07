package com.smoothlight.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class RotationUtil {

    public static class Rotation {
        public final float yaw, pitch;
        public Rotation(float y, float p) { yaw = y; pitch = p; }
    }

    public static Rotation rotationTo(Vec3d from, Vec3d to) {
        Vec3d d = to.subtract(from);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
        return new Rotation(yaw, pitch);
    }

    public static float gcd() {
        MinecraftClient mc = MinecraftClient.getInstance();
        double f = mc.options.mouseSensitivity * 0.6 + 0.2;
        return (float)(f * f * f * 1.2);
    }

    public static float applyGcd(float delta) {
        float g = gcd();
        if (g <= 0.001f) return delta;
        return Math.round(delta / g) * g;
    }
}
