package com.umbra.module.impl;

import com.umbra.module.HudModule;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import com.umbra.util.KeyToggle;
import net.minecraft.client.entity.EntityPlayerSP;

/** Press sneak once to keep sneaking, with its own status text (like Lunar/Badlion). */
public final class ToggleSneakModule extends HudModule implements ModuleManager.Ticking {

    private static final Setting TEXT = new Setting("text", "Show status text", true);
    private static final Setting RIDING = new Setting("riding", "Pause while riding (no dismount)", true);
    private static final Setting FLYING = new Setting("flying", "Pause while flying", true);
    private static final Setting[] SETTINGS = {TEXT, RIDING, FLYING};
    private static final String TOGGLED = "[Sneaking (Toggled)]", HELD = "[Sneaking (Key Held)]", PAUSED = "[Sneak Paused]",
            FLYING_TEXT = "[Flying]", DESCENDING = "[Descending]";

    private KeyToggle toggle;
    private String text = "";

    public ToggleSneakModule() {
        super("togglesneak", "Toggle Sneak", "Press sneak once to keep sneaking.", "sneak", Category.UTILITY, false, 0.005f, 0.92f);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    private KeyToggle t() {
        if (toggle == null) toggle = new KeyToggle(mc.gameSettings.keyBindSneak);
        return toggle;
    }

    /** Riding: a held sneak key would get you off the horse/minecart. Flying: you would keep going down. */
    private boolean paused() {
        EntityPlayerSP p = mc.thePlayer;
        return p != null && (RIDING.value && p.isRiding() || FLYING.value && p.capabilities.isFlying);
    }

    @Override
    public void onTick() {
        t().update(mc, paused());
    }

    @Override
    public void onInput() {
        t().update(mc, paused());
    }

    @Override
    protected void onDisable() {
        t().reset();
    }

    @Override
    public void update() {
        EntityPlayerSP p = mc.thePlayer;
        String s = "";
        if (TEXT.value) {
            boolean down = mc.gameSettings.keyBindSneak.isKeyDown();
            if (p != null && p.capabilities.isFlying) s = down ? DESCENDING : FLYING_TEXT;
            else if (t().on()) s = paused() ? PAUSED : TOGGLED;
            else if (down && p != null) s = HELD;
            else if (editing()) s = TOGGLED;
        }
        if (!s.equals(text)) {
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
