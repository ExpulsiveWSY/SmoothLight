package com.smoothlight.client.ui;

import com.smoothlight.client.SmoothLightClient;
import com.smoothlight.client.config.SmoothLightConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ClickGUI extends Screen {
    private static final String[] TABS = { "Combat", "General", "Friends", "Config" };
    private static final int W = 420, H = 300;

    private int tab = 0;
    private int px, py;
    private boolean dragging = false;
    private int dragOffX, dragOffY;
    private boolean binding = false;
    private String bindTarget = null;
    private String activeSlider = null;

    private String friendInput = "";
    private boolean friendInputActive = false;
    private int inputX = -1, inputY = -1, inputW = 0, inputH = 0;

    private final List<ClickableArea> clickables = new ArrayList<>();
    private final List<SliderBinding> sliders = new ArrayList<>();

    public ClickGUI() {
        super(new LiteralText("SmoothLight"));
        this.px = SmoothLightClient.CONFIG.menuX;
        this.py = SmoothLightClient.CONFIG.menuY;
    }

    @Override
    protected void init() {
        super.init();
        if (px < 0 || px + W > width) px = Math.max(10, (width - W) / 2);
        if (py < 0 || py + H > height) py = Math.max(10, (height - H) / 2);
        inputX = inputY = -1;
        friendInputActive = false;
    }

    @Override
    public void render(MatrixStack m, int mx, int my, float delta) {
        renderBackground(m);
        clickables.clear();
        sliders.clear();
        SmoothLightConfig cfg = SmoothLightClient.CONFIG;

        fill(m, px, py, px + W, py + H, 0xE6101010);
        fill(m, px, py, px + W, py + 28, 0xFF1E1E1E);
        fill(m, px, py + 27, px + W, py + 28, 0xFF5A8FD6);
        textRenderer.drawWithShadow(m, "SmoothLight", px + 10, py + 9, 0xFFE0E0E0);
        textRenderer.drawWithShadow(m, "v" + SmoothLightClient.VERSION, px + W - 60, py + 9, 0xFF888888);

        int tabX = px + 10;
        for (int i = 0; i < TABS.length; i++) {
            boolean sel = i == tab;
            int tx = tabX + i * 90;
            fill(m, tx, py + 32, tx + 85, py + 52, sel ? 0xFF2D4A6B : 0xFF181818);
            textRenderer.drawWithShadow(m, TABS[i], tx + 6, py + 38, sel ? 0xFFFFFFFF : 0xFFAAAAAA);
            final int idx = i;
            clickables.add(new ClickableArea(tx, py + 32, 85, 20, () -> { tab = idx; friendInputActive = false; }));
        }

        int top = py + 60;
        if (tab == 0) combatTab(m, top);
        else if (tab == 1) generalTab(m, top);
        else if (tab == 2) friendsTab(m, top);
        else configTab(m, top);

        if (binding) {
            fill(m, 0, 0, width, height, 0x80000000);
            String s = "Press a key for " + bindTarget + "  (Esc=cancel, Del=unbind)";
            int tw = textRenderer.getWidth(s);
            textRenderer.drawWithShadow(m, s, (width - tw) / 2, height / 2, 0xFFFFFF);
        }

        super.render(m, mx, my, delta);
    }

    private void combatTab(MatrixStack m, int top) {
        SmoothLightConfig cfg = SmoothLightClient.CONFIG;
        int x1 = px + 20, y = top;
        toggle(m, "Aim Assist", x1, y, cfg.aimEnabled, v -> cfg.aimEnabled = v); y += 24;
        slider(m, "FOV", x1, y, 180, cfg.fov, 10, 360, v -> cfg.fov = v); y += 24;
        slider(m, "Range", x1, y, 180, cfg.range, 1, 8, v -> cfg.range = v); y += 24;
        slider(m, "Aim Speed", x1, y, 180, cfg.aimSpeed, 0.05f, 2f, v -> cfg.aimSpeed = v); y += 24;
        toggle(m, "Through Walls", x1, y, cfg.throughWalls, v -> cfg.throughWalls = v); y += 24;
        toggle(m, "Head Target", x1, y, cfg.boneHead, v -> cfg.boneHead = v); y += 24;
        toggle(m, "GCD Fix", x1, y, cfg.gcdFix, v -> cfg.gcdFix = v); y += 24;
        toggle(m, "Micro Jitter", x1, y, cfg.microJitter, v -> cfg.microJitter = v); y += 24;
        slider(m, "Jitter Amount", x1, y, 180, cfg.jitterAmount, 0, 1, v -> cfg.jitterAmount = v);

        int x2 = x1 + 200, y2 = top;
        bind(m, "Aim Key", x2, y2, cfg.aimKey, "aimKey"); y2 += 24;
        toggle(m, "Toggle Mode", x2, y2, cfg.aimToggle, v -> cfg.aimToggle = v); y2 += 24;
        toggle(m, "Click Assist", x2, y2, cfg.clickAssist, v -> cfg.clickAssist = v); y2 += 24;
        slider(m, "CPS", x2, y2, 180, cfg.clickCps, 1, 20, v -> cfg.clickCps = v); y2 += 24;

        String[] prio = { "Closest", "Lowest HP", "Highest HP" };
        int i = cfg.targetPriority % prio.length;
        fill(m, x2, y2, x2 + 180, y2 + 18, 0xFF1E1E1E);
        textRenderer.drawWithShadow(m, "Priority: " + prio[i], x2 + 5, y2 + 4, 0xFFFFFFFF);
        clickables.add(new ClickableArea(x2, y2, 180, 18, () -> {
            cfg.targetPriority = (cfg.targetPriority + 1) % prio.length;
            cfg.save();
        }));
    }

    private void generalTab(MatrixStack m, int top) {
        SmoothLightConfig cfg = SmoothLightClient.CONFIG;
        int x = px + 20, y = top;
        bind(m, "Menu Key", x, y, cfg.menuKey, "menuKey"); y += 26;
        textRenderer.drawWithShadow(m, "Right Shift (default) opens this menu.", x, y, 0xFF888888);
    }

    private void friendsTab(MatrixStack m, int top) {
        SmoothLightConfig cfg = SmoothLightClient.CONFIG;
        int x = px + 20, y = top;

        inputX = x;
        inputY = y;
        inputW = 240;
        inputH = 18;

        fill(m, inputX, inputY, inputX + inputW, inputY + inputH, 0xFF1E1E1E);
        if (friendInputActive) fill(m, inputX, inputY, inputX + inputW, inputY + 1, 0xFF5A8FD6);
        String disp = friendInput;
        if (disp.isEmpty() && !friendInputActive) disp = "Enter nickname...";
        textRenderer.drawWithShadow(m, disp, inputX + 5, inputY + 5, friendInputActive ? 0xFFFFFFFF : 0xFF777777);
        if (friendInputActive) {
            int cx = inputX + 5 + textRenderer.getWidth(friendInput);
            fill(m, cx, inputY + 3, cx + 1, inputY + 15, 0xFFFFFFFF);
        }
        button(m, "Add", x + 248, y, 60, 18, this::addFriend);

        y += 28;
        List<String> friends = cfg.friends;
        if (friends.isEmpty()) {
            textRenderer.drawWithShadow(m, "No friends added. Aimbot ignores listed nicknames.", x, y, 0xFF888888);
            return;
        }
        for (String f : new ArrayList<>(friends)) {
            if (y + 18 > py + H - 10) break;
            fill(m, x, y, x + 308, y + 18, 0xFF1E1E1E);
            textRenderer.drawWithShadow(m, f, x + 5, y + 5, 0xFFFFFFFF);
            final String name = f;
            fill(m, x + 288, y + 2, x + 306, y + 16, 0xFF552222);
            textRenderer.drawWithShadow(m, "x", x + 293, y + 5, 0xFFFFFFFF);
            clickables.add(new ClickableArea(x + 288, y + 2, 18, 14, () -> {
                cfg.friends.remove(name);
                cfg.save();
            }));
            y += 20;
        }
    }

    private void configTab(MatrixStack m, int top) {
        SmoothLightConfig cfg = SmoothLightClient.CONFIG;
        int x = px + 20, y = top;
        button(m, "Save Config", x, y, 160, 20, cfg::save); y += 26;
        button(m, "Reload Config", x, y, 160, 20, cfg::load); y += 26;
        textRenderer.drawWithShadow(m, "File: .minecraft/config/smoothlight.json", x, y, 0xFF888888);
    }

    private void addFriend() {
        String n = friendInput.trim();
        if (n.isEmpty() || n.length() > 16) { friendInput = ""; return; }
        for (String f : SmoothLightClient.CONFIG.friends) {
            if (f.equalsIgnoreCase(n)) { friendInput = ""; return; }
        }
        SmoothLightClient.CONFIG.friends.add(n);
        friendInput = "";
        SmoothLightClient.CONFIG.save();
    }

    private void toggle(MatrixStack m, String label, int x, int y, boolean state, Consumer<Boolean> set) {
        fill(m, x, y, x + 180, y + 18, state ? 0xFF2D4A6B : 0xFF1E1E1E);
        textRenderer.drawWithShadow(m, label, x + 5, y + 4, state ? 0xFFFFFFFF : 0xFFAAAAAA);
        textRenderer.drawWithShadow(m, state ? "ON" : "OFF", x + 155, y + 4, state ? 0xFF5AFF5A : 0xFFFF5A5A);
        clickables.add(new ClickableArea(x, y, 180, 18, () -> {
            set.accept(!state);
            SmoothLightClient.CONFIG.save();
        }));
    }

    private void slider(MatrixStack m, String label, int x, int y, int w, float value, float min, float max, Consumer<Float> set) {
        fill(m, x, y, x + w, y + 18, 0xFF1E1E1E);
        float pct = (value - min) / (max - min);
        fill(m, x, y, x + (int)(w * pct), y + 18, 0xFF2D4A6B);
        textRenderer.drawWithShadow(m, label + ": " + String.format("%.2f", value), x + 5, y + 4, 0xFFFFFFFF);
        sliders.add(new SliderBinding(x, y, w, 18, min, max, set));
    }

    private void bind(MatrixStack m, String label, int x, int y, int key, String target) {
        fill(m, x, y, x + 180, y + 18, 0xFF1E1E1E);
        String k = binding && target.equals(bindTarget) ? "..." : (key < 0 ? "NONE" : keyName(key));
        textRenderer.drawWithShadow(m, label + ": " + k, x + 5, y + 4, 0xFFFFFFFF);
        clickables.add(new ClickableArea(x, y, 180, 18, () -> { binding = true; bindTarget = target; }));
    }

    private void button(MatrixStack m, String label, int x, int y, int w, int h, Runnable action) {
        fill(m, x, y, x + w, y + h, 0xFF1E1E1E);
        textRenderer.drawWithShadow(m, label, x + 5, y + (h - 8) / 2, 0xFFFFFFFF);
        clickables.add(new ClickableArea(x, y, w, h, action));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (button != 0) return false;

        boolean overInput = tab == 2 && inputX >= 0
                && mx >= inputX && mx <= inputX + inputW
                && my >= inputY && my <= inputY + inputH;
        if (overInput) { friendInputActive = true; return true; }
        friendInputActive = false;

        if (mx >= px && mx <= px + W && my >= py && my <= py + 28) {
            dragging = true;
            dragOffX = (int)(mx - px);
            dragOffY = (int)(my - py);
            return true;
        }
        for (SliderBinding s : sliders) {
            if (mx >= s.x && mx <= s.x + s.w && my >= s.y && my <= s.y + s.h) {
                activeSlider = s.id;
                applySlider(s, mx);
                return true;
            }
        }
        for (ClickableArea c : clickables) {
            if (c.contains(mx, my)) { c.action.run(); return true; }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = false;
        activeSlider = null;
        SmoothLightClient.CONFIG.menuX = px;
        SmoothLightClient.CONFIG.menuY = py;
        SmoothLightClient.CONFIG.save();
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) { px = (int) mx - dragOffX; py = (int) my - dragOffY; return true; }
        if (activeSlider != null) {
            for (SliderBinding s : sliders) if (s.id.equals(activeSlider)) { applySlider(s, mx); return true; }
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    private void applySlider(SliderBinding s, double mx) {
        float pct = (float)((mx - s.x) / s.w);
        pct = Math.max(0, Math.min(1, pct));
        s.set.accept(s.min + (s.max - s.min) * pct);
        SmoothLightClient.CONFIG.save();
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (friendInputActive) {
            if (key == GLFW.GLFW_KEY_ESCAPE) { friendInputActive = false; return true; }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { addFriend(); return true; }
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!friendInput.isEmpty()) friendInput = friendInput.substring(0, friendInput.length() - 1);
                return true;
            }
            return true;
        }
        if (binding && bindTarget != null) {
            if (key == GLFW.GLFW_KEY_ESCAPE) { binding = false; bindTarget = null; return true; }
            if (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE) {
                if ("aimKey".equals(bindTarget)) SmoothLightClient.CONFIG.aimKey = -1;
                else if ("menuKey".equals(bindTarget)) SmoothLightClient.CONFIG.menuKey = -1;
                binding = false; bindTarget = null;
                SmoothLightClient.CONFIG.save();
                return true;
            }
            if ("aimKey".equals(bindTarget)) SmoothLightClient.CONFIG.aimKey = key;
            else if ("menuKey".equals(bindTarget)) SmoothLightClient.CONFIG.menuKey = key;
            binding = false; bindTarget = null;
            SmoothLightClient.CONFIG.save();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) { this.onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (friendInputActive) {
            if (chr >= 32 && chr < 127 && friendInput.length() < 16) {
                friendInput += chr;
            }
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private static String keyName(int key) {
        String n = GLFW.glfwGetKeyName(key, 0);
        if (n != null && !n.isEmpty()) return n.toUpperCase();
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) return "RSHIFT";
        if (key == GLFW.GLFW_KEY_LEFT_SHIFT) return "LSHIFT";
        return "K" + key;
    }

    private static class ClickableArea {
        final int x, y, w, h; final Runnable action;
        ClickableArea(int x, int y, int w, int h, Runnable a) { this.x = x; this.y = y; this.w = w; this.h = h; this.action = a; }
        boolean contains(double mx, double my) { return mx >= x && mx <= x + w && my >= y && my <= y + h; }
    }

    private static class SliderBinding {
        final String id = java.util.UUID.randomUUID().toString();
        final int x, y, w, h; final float min, max; final Consumer<Float> set;
        SliderBinding(int x, int y, int w, int h, float min, float max, Consumer<Float> set) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.min = min; this.max = max; this.set = set;
        }
    }
}
