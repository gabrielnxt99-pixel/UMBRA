package com.umbra.module.impl;

import com.umbra.module.HudModule;
import com.umbra.render.Theme;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

/** Compass strip: N / NE / E ... scrolling with your view. */
public final class DirectionsModule extends HudModule {

    private static final String[] LABELS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
    private static final int W = 150, H = 18, RANGE = 70;
    private final int[] labelW = new int[LABELS.length];

    public DirectionsModule() {
        super("directions", "Directions", "Adds a clean direction display.", "compass", Category.HUD, false, 0.43f, 0.01f);
    }

    @Override
    public void update() {
        width = W;
        height = H;
        if (labelW[0] == 0) for (int i = 0; i < LABELS.length; i++) labelW[i] = mc.fontRendererObj.getStringWidth(LABELS[i]);
    }

    @Override
    public void draw() {
        FontRenderer fr = mc.fontRendererObj;
        Gui.drawRect(0, 0, W, H, Theme.HUD_BG);
        float heading = mc.thePlayer == null ? 0f : ((mc.thePlayer.rotationYaw + 180f) % 360f + 360f) % 360f;
        float center = W / 2f;
        for (int a = 0; a < 360; a += 15) {
            float d = ((a - heading + 540f) % 360f) - 180f;
            if (d < -RANGE || d > RANGE) continue;
            int x = Math.round(center + d);
            if (a % 45 == 0) {
                int i = a / 45;
                fr.drawString(LABELS[i], x - labelW[i] / 2f, 2f, i % 2 == 0 ? 0xFFFFFFFF : 0xFFAAAAAA, true);
            } else {
                Gui.drawRect(x, 12, x + 1, 15, 0x80FFFFFF);
            }
        }
        Gui.drawRect((int) center, H - 3, (int) center + 1, H, Theme.ACCENT);
    }
}
