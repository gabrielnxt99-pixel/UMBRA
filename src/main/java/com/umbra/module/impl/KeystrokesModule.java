package com.umbra.module.impl;

import com.umbra.module.HudModule;
import com.umbra.module.Setting;
import com.umbra.util.CpsTracker;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

public final class KeystrokesModule extends HudModule {

    private static final Setting MOUSE = new Setting("mouse", "Show mouse buttons", true);
    private static final Setting SPACE = new Setting("space", "Show space bar", true);
    private static final Setting CPS = new Setting("cps", "Show CPS on mouse keys", true);
    private static final Setting[] SETTINGS = {MOUSE, SPACE, CPS};

    private static final int KEY = 22, GAP = 2, W = KEY * 3 + GAP * 2;
    private static final int OFF_BG = 0x80000000, ON_BG = 0xDDFFFFFF;

    private final float[] anim = new float[7];
    private final int[] codes = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
    private final String[] labels = new String[4];
    private final int[] labelW = new int[4];
    private String lcps = "", rcps = "";
    private int lastL = -1, lastR = -1;
    private long lastFrame;
    private KeyBinding[] keys;

    public KeystrokesModule() {
        super("keystrokes", "Keystrokes", "Shows your key presses on screen.", "keyboard", Category.HUD, true, 0.005f, 0.30f);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    public void update() {
        GameSettings gs = mc.gameSettings;
        if (keys == null) keys = new KeyBinding[]{gs.keyBindForward, gs.keyBindLeft, gs.keyBindBack, gs.keyBindRight};
        for (int i = 0; i < 4; i++) {
            int code = keys[i].getKeyCode();
            if (code != codes[i]) {
                codes[i] = code;
                labels[i] = GameSettings.getKeyDisplayString(code);
                labelW[i] = mc.fontRendererObj.getStringWidth(labels[i]);
            }
        }
        int l = CpsTracker.left(), r = CpsTracker.right();
        if (l != lastL || r != lastR) {
            lastL = l;
            lastR = r;
            lcps = l + " CPS";
            rcps = r + " CPS";
        }
        width = W;
        height = KEY * 2 + GAP + (MOUSE.value ? GAP + KEY : 0) + (SPACE.value ? GAP + 10 : 0);
    }

    @Override
    public void draw() {
        long now = System.currentTimeMillis();
        float dt = Math.min(100f, now - lastFrame);
        lastFrame = now;
        GameSettings gs = mc.gameSettings;
        int s = KEY + GAP;
        key(0, s, 0, KEY, KEY, labels[0], labelW[0], null, gs.keyBindForward.isKeyDown(), dt);
        key(1, 0, s, KEY, KEY, labels[1], labelW[1], null, gs.keyBindLeft.isKeyDown(), dt);
        key(2, s, s, KEY, KEY, labels[2], labelW[2], null, gs.keyBindBack.isKeyDown(), dt);
        key(3, s * 2, s, KEY, KEY, labels[3], labelW[3], null, gs.keyBindRight.isKeyDown(), dt);
        int y = s * 2;
        if (MOUSE.value) {
            int mw = (W - GAP) / 2;
            key(4, 0, y, mw, KEY, "LMB", 0, CPS.value ? lcps : null, gs.keyBindAttack.isKeyDown(), dt);
            key(5, mw + GAP, y, mw, KEY, "RMB", 0, CPS.value ? rcps : null, gs.keyBindUseItem.isKeyDown(), dt);
            y += KEY + GAP;
        }
        if (SPACE.value) {
            float a = step(6, gs.keyBindJump.isKeyDown(), dt);
            Gui.drawRect(0, y, W, y + 10, mix(OFF_BG, ON_BG, a));
            Gui.drawRect(W / 2 - 12, y + 5, W / 2 + 12, y + 6, mix(0xFFFFFFFF, 0xFF000000, a));
        }
    }

    private void key(int i, int x, int y, int w, int h, String label, int lw, String sub, boolean down, float dt) {
        float a = step(i, down, dt);
        Gui.drawRect(x, y, x + w, y + h, mix(OFF_BG, ON_BG, a));
        int color = mix(0xFFFFFFFF, 0xFF000000, a);
        FontRenderer fr = mc.fontRendererObj;
        if (lw == 0) lw = fr.getStringWidth(label);
        float cx = x + w / 2f;
        if (sub == null) {
            fr.drawString(label, cx - lw / 2f, y + (h - 8) / 2f, color, false);
        } else {
            fr.drawString(label, cx - lw / 2f, y + 3, color, false);
            GlStateManager.pushMatrix();
            GlStateManager.translate(cx, y + 13, 0f);
            GlStateManager.scale(0.7f, 0.7f, 1f);
            fr.drawString(sub, -fr.getStringWidth(sub) / 2f, 0f, color, false);
            GlStateManager.popMatrix();
        }
    }

    private float step(int i, boolean down, float dt) {
        float d = (down ? 1f : 0f) - anim[i], sp = dt / 70f;
        anim[i] += d > sp ? sp : (d < -sp ? -sp : d);
        return anim[i];
    }

    private static int mix(int a, int b, float t) {
        if (t <= 0f) return a;
        if (t >= 1f) return b;
        int r = 0;
        for (int sh = 0; sh < 32; sh += 8) {
            int ca = a >>> sh & 255, cb = b >>> sh & 255;
            r |= (int) (ca + (cb - ca) * t) << sh;
        }
        return r;
    }
}
