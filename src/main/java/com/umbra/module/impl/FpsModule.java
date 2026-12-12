package com.umbra.module.impl;

import com.umbra.module.TextHudModule;
import net.minecraft.client.Minecraft;

public final class FpsModule extends TextHudModule {

    private int last = -1;

    public FpsModule() {
        super("fps", "FPS", "Shows your frames per second.", "bolt", Category.VISUAL, true, 0.005f, 0.01f);
    }

    @Override
    public void update() {
        int fps = Minecraft.getDebugFPS();
        if (fps != last) {
            last = fps;
            text(fps + " FPS");
        }
    }
}
