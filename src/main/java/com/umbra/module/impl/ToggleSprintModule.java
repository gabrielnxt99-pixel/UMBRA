package com.umbra.module.impl;

import com.umbra.module.HudModule;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import com.umbra.util.KeyToggle;

public final class ToggleSprintModule extends HudModule implements ModuleManager.Ticking {

    private static final Setting TEXT = new Setting("text", "Show status text", true);
    private static final Setting[] SETTINGS = {TEXT};
    private static final String SPRINT = "[Sprinting (Toggled)]", VANILLA = "[Sprinting (Vanilla)]";

    private KeyToggle toggle;
    private String text = "";

    public ToggleSprintModule() {
        super("togglesprint", "Toggle Sprint", "Press sprint once to keep sprinting.", "run", Category.UTILITY, true, 0.005f, 0.95f);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    private KeyToggle t() {
        if (toggle == null) toggle = new KeyToggle(mc.gameSettings.keyBindSprint);
        return toggle;
    }

    @Override
    public void onTick() {
        t().update(mc);
    }

    @Override
    public void onInput() {
        t().update(mc);
    }

    @Override
    protected void onDisable() {
        t().reset();
    }

    @Override
    public void update() {
        String s;
        if (!TEXT.value) s = "";
        else if (mc.thePlayer != null && mc.thePlayer.isSneaking() && !editing()) s = ""; // Toggle Sneak shows its own text
        else if (t().on()) s = SPRINT;
        else if (mc.thePlayer != null && mc.thePlayer.isSprinting()) s = VANILLA;
        else s = editing() ? SPRINT : "";
        if (s != text) {
            text = s;
            width = mc.fontRendererObj.getStringWidth(s);
        }
        height = 9;
    }

    @Override
    public void draw() {
        mc.fontRendererObj.drawString(text, 0f, 0f, 0xFFFFFFFF, true);
    }
}
