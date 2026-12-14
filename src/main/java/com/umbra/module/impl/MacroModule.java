package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import com.umbra.module.Slider;
import com.umbra.render.Draw;
import com.umbra.render.UFont;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.KeyBinding;

/**
 * Macro (Factions): para ficar AFK. Envia /back e /compactar de tempos em tempos, segura o Shift e o botao de
 * quebrar blocos. Baseado no MacroMod, sem o anti-captcha. Ligar/desligar o modulo = chave geral do macro.
 */
public final class MacroModule extends Module implements ModuleManager.Ticking, ModuleManager.Overlay2D {

    private static final Setting BACK = new Setting("back", "Send /back", false);
    private static final Setting COMPACTAR = new Setting("compactar", "Send /compactar", false);
    private static final Setting SNEAK = new Setting("sneak", "Hold sneak (Shift)", true);
    private static final Setting BREAK = new Setting("break", "Hold break blocks", true);
    private static final Setting HUD = new Setting("hud", "Show status on screen", true);
    private static final Setting[] SETTINGS = {BACK, COMPACTAR, SNEAK, BREAK, HUD};
    private static final Slider DELAY_BACK = new Slider("delayBackMs", "/back every (ms)", 50, 60000, 50, 5000);
    private static final Slider DELAY_COMPACTAR = new Slider("delayCompactarMs", "/compactar every (ms)", 50, 120000, 50, 10000);
    private static final Slider[] SLIDERS = {DELAY_BACK, DELAY_COMPACTAR};

    private long ultimoBack, ultimoCompactar;
    private boolean segurandoSneak, segurandoBreak;

    public MacroModule() {
        super("macro", "Macro", "AFK macro: /back, /compactar, hold sneak and break blocks.", "bolt", Category.FACTIONS, false);
    }

    @Override public Setting[] settings() { return SETTINGS; }
    @Override public Slider[] sliders() { return SLIDERS; }

    @Override
    protected void onEnable() {
        long agora = System.currentTimeMillis();
        ultimoBack = ultimoCompactar = agora;
    }

    @Override
    protected void onDisable() {
        soltar();
    }

    private void soltar() {
        if (segurandoSneak) KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
        if (segurandoBreak) KeyBinding.setKeyBindState(mc.gameSettings.keyBindAttack.getKeyCode(), false);
        segurandoSneak = segurandoBreak = false;
    }

    @Override
    public void onTick() {
        if (mc.thePlayer == null || mc.theWorld == null) return;
        long agora = System.currentTimeMillis();
        if (SNEAK.value) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
            segurandoSneak = true;
        } else if (segurandoSneak) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
            segurandoSneak = false;
        }
        boolean quebrar = BREAK.value && mc.currentScreen == null;
        if (quebrar) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindAttack.getKeyCode(), true);
            segurandoBreak = true;
        } else if (segurandoBreak) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindAttack.getKeyCode(), false);
            segurandoBreak = false;
        }
        if (BACK.value && agora - ultimoBack >= (long) DELAY_BACK.value) {
            mc.thePlayer.sendChatMessage("/back");
            ultimoBack = agora;
        }
        if (COMPACTAR.value && agora - ultimoCompactar >= (long) DELAY_COMPACTAR.value) {
            mc.thePlayer.sendChatMessage("/compactar");
            ultimoCompactar = agora;
        }
    }

    @Override
    public void render2D(ScaledResolution sr) {
        if (!HUD.value || mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;
        Draw.begin();
        String t = "Macro ligado";
        float w = UFont.MEDIUM.width(t, 9) + 18;
        Draw.round(4, 4, w, 15, 4, 0xC00F0D09);
        Draw.border(4, 4, w, 15, 4, 0xAAF2C94C);
        Draw.circle(11, 11.5f, 2.5f, 0xFFF2C94C);
        UFont.MEDIUM.draw(t, 16, 7.5f, 9, 0xFFFFF9EC);
        Draw.end();
    }
}
