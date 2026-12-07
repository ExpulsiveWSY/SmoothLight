package com.smoothlight.client.modules;

import com.smoothlight.client.modules.combat.AimAssist;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public final List<Module> modules = new ArrayList<>();
    public AimAssist aimAssist;

    public void init() {
        aimAssist = new AimAssist();
        modules.add(aimAssist);
    }

    public void tick() {
        for (Module m : modules) if (m.enabled) m.onTick();
    }
}
