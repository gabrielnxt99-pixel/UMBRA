package com.umbra.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Turns a "hold" key into a "press once to toggle" key (sprint / sneak). */
public final class KeyToggle {

    private final KeyBinding key;
    private boolean on;

    public KeyToggle(KeyBinding key) {
        this.key = key;
    }

    public void update(Minecraft mc) {
        update(mc, false);
    }

    /** @param paused keep the toggle but act like the key is up (except when it is really held) */
    public void update(Minecraft mc, boolean paused) {
        while (key.isPressed()) {
            if (mc.currentScreen == null) {
                on = !on;
                if (!on) release();
            }
        }
        if (!on || mc.thePlayer == null || key.getKeyCode() == 0) return;
        if (paused) release();
        else KeyBinding.setKeyBindState(key.getKeyCode(), true);
    }

    public void reset() {
        if (on) {
            on = false;
            release();
        }
    }

    public boolean on() {
        return on;
    }

    private void release() {
        int code = key.getKeyCode();
        if (code != 0) KeyBinding.setKeyBindState(code, code < 0 ? Mouse.isButtonDown(code + 100) : code < 256 && Keyboard.isKeyDown(code));
    }
}
