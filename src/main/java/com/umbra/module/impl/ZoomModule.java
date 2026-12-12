package com.umbra.module.impl;

import com.umbra.Umbra;
import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;

/** Hold the zoom key (default Z); mouse wheel adjusts while zooming. */
public final class ZoomModule extends Module implements ModuleManager.Ticking {

    private static final Setting SMOOTH = new Setting("smooth", "Smooth camera", true);
    private static final Setting SCROLL = new Setting("scroll", "Scroll to adjust", true);
    private static final Setting[] SETTINGS = {SMOOTH, SCROLL};

    private boolean zooming, prevSmooth;
    private float factor = 0.25f;

    public ZoomModule() {
        super("zoom", "Zoom", "Hold Z to zoom. Scroll to adjust.", "zoom", Category.WORLD, true);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    public void onTick() {
        boolean want = Umbra.KEY_ZOOM.isKeyDown() && mc.currentScreen == null && mc.thePlayer != null;
        if (want && !zooming) {
            zooming = true;
            factor = 0.25f;
            prevSmooth = mc.gameSettings.smoothCamera;
            if (SMOOTH.value) mc.gameSettings.smoothCamera = true;
        } else if (!want && zooming) {
            stop();
        }
    }

    @Override
    protected void onDisable() {
        if (zooming) stop();
    }

    private void stop() {
        zooming = false;
        mc.gameSettings.smoothCamera = prevSmooth;
    }

    public boolean scroll(int wheel) {
        if (!zooming || !SCROLL.value) return false;
        factor = Math.max(0.1f, Math.min(0.5f, factor * (wheel > 0 ? 0.8f : 1.25f)));
        return true;
    }

    public boolean zooming() {
        return zooming && enabled();
    }

    public float factor() {
        return factor;
    }
}
