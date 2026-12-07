package com.smoothlight.client.util;

import com.smoothlight.client.SmoothLightClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TargetFinder {

    public static Entity findTarget(MinecraftClient mc, float fov, float range, boolean throughWalls, int priority) {
        if (mc.player == null || mc.world == null) return null;
        Vec3d eye = mc.player.getPos().add(0, mc.player.getStandingEyeHeight(), 0);
        double rangeSq = range * range;
        List<String> friends = SmoothLightClient.CONFIG.friends;
        List<LivingEntity> cands = new ArrayList<>();

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity)) continue;
            if (e == mc.player || !e.isAlive() || e.isInvulnerable()) continue;
            if (e.getPos().squaredDistanceTo(eye) > rangeSq) continue;
            if (isFriend(friends, e)) continue;
            if (!inFov(mc, e, fov)) continue;
            if (!throughWalls && !visible(mc, eye, e)) continue;
            cands.add((LivingEntity) e);
        }

        if (cands.isEmpty()) return null;
        if (priority == 1) cands.sort(Comparator.comparingDouble(LivingEntity::getHealth));
        else if (priority == 2) cands.sort(Comparator.comparingDouble(LivingEntity::getHealth).reversed());
        else cands.sort(Comparator.comparingDouble(e -> e.getPos().squaredDistanceTo(eye)));
        return cands.get(0);
    }

    private static boolean isFriend(List<String> friends, Entity e) {
        if (friends == null || friends.isEmpty()) return false;
        String n = e.getEntityName();
        if (n == null) return false;
        for (String f : friends) if (f.equalsIgnoreCase(n)) return true;
        return false;
    }

    public static Vec3d getAimPoint(Entity e, boolean head) {
        return e.getPos().add(0, e.getHeight() * (head ? 0.85 : 0.5), 0);
    }

    private static boolean inFov(MinecraftClient mc, Entity e, float fov) {
        Vec3d eye = mc.player.getPos().add(0, mc.player.getStandingEyeHeight(), 0);
        Vec3d aim = getAimPoint(e, true);
        Vec3d d = aim.subtract(eye);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        return Math.abs(MathHelper.wrapDegrees(yaw - mc.player.yaw)) <= fov / 2f;
    }

    private static boolean visible(MinecraftClient mc, Vec3d eye, Entity e) {
        Vec3d aim = getAimPoint(e, true);
        HitResult r = mc.world.raycast(new RaycastContext(eye, aim,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player));
        return r.getType() == HitResult.Type.MISS || r.getPos().squaredDistanceTo(aim) < 1.0;
    }
}
