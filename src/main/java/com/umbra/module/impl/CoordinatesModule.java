package com.umbra.module.impl;

import com.umbra.module.HudModule;
import com.umbra.module.Setting;
import com.umbra.render.Theme;
import net.minecraft.client.gui.Gui;

public final class CoordinatesModule extends HudModule {

    private static final Setting BG = new Setting("background", "Background", true);
    private static final Setting FACING = new Setting("facing", "Show facing", true);
    private static final String[] FACES = {"South (+Z)", "West (-X)", "North (-Z)", "East (+X)"};
    private final String[] lines = new String[4];
    private int lx = Integer.MIN_VALUE, ly, lz, lf = -1, count;

    public CoordinatesModule() {
        super("coords", "Coordinates", "Displays your world coordinates.", "pin", Category.HUD, true, 0.005f, 0.62f);
    }

    private static final Setting[] SETTINGS = {BG, FACING};

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    private static String fmt(char axis, int tenths) {
        StringBuilder sb = new StringBuilder(12).append(axis).append(": ");
        if (tenths < 0) {
            sb.append('-');
            tenths = -tenths;
        }
        return sb.append(tenths / 10).append('.').append(tenths % 10).toString();
    }

    @Override
    public void update() {
        int x = 0, y = 640, z = 0, f = 2;
        if (mc.thePlayer != null) {
            x = (int) Math.floor(mc.thePlayer.posX * 10);
            y = (int) Math.floor(mc.thePlayer.posY * 10);
            z = (int) Math.floor(mc.thePlayer.posZ * 10);
            f = Math.round(mc.thePlayer.rotationYaw / 90f) & 3;
        }
        int n = FACING.value ? 4 : 3;
        if (x != lx || y != ly || z != lz || f != lf || n != count) {
            lx = x;
            ly = y;
            lz = z;
            lf = f;
            count = n;
            lines[0] = fmt('X', x);
            lines[1] = fmt('Y', y);
            lines[2] = fmt('Z', z);
            lines[3] = FACES[f];
            int w = 0;
            for (int i = 0; i < n; i++) w = Math.max(w, mc.fontRendererObj.getStringWidth(lines[i]));
            width = Math.max(64, w + 8);
            height = n * 10 + 6;
        }
    }

    @Override
    public void draw() {
        if (BG.value) Gui.drawRect(0, 0, width, height, Theme.HUD_BG);
        for (int i = 0; i < count; i++) mc.fontRendererObj.drawString(lines[i], 4f, 4f + i * 10, i == 3 ? Theme.ACCENT : 0xFFFFFFFF, true);
    }
}
