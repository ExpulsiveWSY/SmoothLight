package com.smoothlight.client.modules;

public abstract class Module {
    public final String name;
    public boolean enabled = false;

    protected Module(String name) { this.name = name; }

    public abstract void onTick();
    public void toggle() { enabled = !enabled; }
}
