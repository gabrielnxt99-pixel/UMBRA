package com.umbra.module;

import com.umbra.render.Theme;
import net.minecraft.client.gui.Gui;

/** One line of text in a box. Subclasses call {@link #text(String)} only when the value changes. */
public abstract class TextHudModule extends HudModule {

    private final Setting background = new Setting("background", "Background", true);
    private final Setting[] settings;
    private String text = "";
    private float textX;

    protected TextHudModule(String id, String name, String desc, String icon, Category cat, boolean on, float x, float y, Setting... extra) {
        super(id, name, desc, icon, cat, on, x, y);
        settings = new Setting[extra.length + 1];
        settings[0] = background;
        System.arraycopy(extra, 0, settings, 1, extra.length);
    }

    @Override
    public Setting[] settings() {
        return settings;
    }

    protected final void text(String s) {
        text = s;
        int w = mc.fontRendererObj.getStringWidth(s);
        width = Math.max(52, w + 10);
        height = 16;
        textX = (width - w) / 2f;
    }

    @Override
    public void draw() {
        if (background.value) Gui.drawRect(0, 0, width, height, Theme.HUD_BG);
        mc.fontRendererObj.drawString(text, textX, 4f, 0xFFFFFFFF, true);
    }
}
