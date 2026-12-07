package com.smoothlight.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SmoothLightConfig {
    public boolean aimEnabled = true;
    public int aimKey = 344;         // Right Shift
    public boolean aimToggle = false; // false = hold, true = toggle
    public float fov = 90f;
    public float range = 4.5f;
    public float aimSpeed = 0.7f;
    public boolean throughWalls = false;
    public boolean boneHead = true;
    public boolean clickAssist = false;
    public float clickCps = 8f;
    public boolean gcdFix = true;
    public boolean microJitter = true;
    public float jitterAmount = 0.05f;
    public int targetPriority = 0;    // 0 closest, 1 lowest hp, 2 highest hp

    public int menuKey = 344;         // Right Shift
    public int menuX = 100;
    public int menuY = 100;

    public List<String> friends = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("smoothlight.json");
    }

    public void load() {
        Path p = path();
        if (!Files.exists(p)) { save(); return; }
        try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            SmoothLightConfig o = GSON.fromJson(r, SmoothLightConfig.class);
            if (o != null) copy(o);
        } catch (Throwable ignored) {}
    }

    public void save() {
        try (Writer w = Files.newBufferedWriter(path(), StandardCharsets.UTF_8)) {
            GSON.toJson(this, w);
        } catch (Throwable ignored) {}
    }

    private void copy(SmoothLightConfig o) {
        aimEnabled = o.aimEnabled; aimKey = o.aimKey; aimToggle = o.aimToggle;
        fov = o.fov; range = o.range; aimSpeed = o.aimSpeed;
        throughWalls = o.throughWalls; boneHead = o.boneHead;
        clickAssist = o.clickAssist; clickCps = o.clickCps;
        gcdFix = o.gcdFix; microJitter = o.microJitter; jitterAmount = o.jitterAmount;
        targetPriority = o.targetPriority;
        menuKey = o.menuKey; menuX = o.menuX; menuY = o.menuY;
        friends = new ArrayList<>(o.friends != null ? o.friends : new ArrayList<>());
    }
}
