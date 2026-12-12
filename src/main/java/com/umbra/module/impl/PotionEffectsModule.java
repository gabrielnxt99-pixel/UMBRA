package com.umbra.module.impl;

import com.umbra.module.HudModule;
import com.umbra.module.Setting;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

public final class PotionEffectsModule extends HudModule {

    private static final Setting ICONS = new Setting("icons", "Show icons", true);
    private static final Setting[] SETTINGS = {ICONS};
    private static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/container/inventory.png");
    private static final String[] ROMAN = {"", " II", " III", " IV", " V", " VI", " VII", " VIII", " IX", " X"};
    private static final int ROW = 22, MAX = 12;

    private final Gui gui = new Gui();
    private final String[][] nameCache = new String[32][10];
    private final Potion[] potions = new Potion[MAX];
    private final String[] names = new String[MAX], times = new String[MAX];
    private final int[] secs = new int[MAX];
    private int count;
    private PotionEffect[] preview;

    public PotionEffectsModule() {
        super("potions", "Potion Effects", "Displays active potion effects and duration.", "potion", Category.HUD, true, 0.84f, 0.02f);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    public void update() {
        int n = 0;
        if (mc.thePlayer != null) {
            for (PotionEffect e : mc.thePlayer.getActivePotionEffects()) {
                if (n == MAX) break;
                n = put(n, e);
            }
        }
        if (n == 0 && editing()) {
            if (preview == null) preview = new PotionEffect[]{new PotionEffect(Potion.moveSpeed.id, 1800, 1),
                    new PotionEffect(Potion.damageBoost.id, 900, 0), new PotionEffect(Potion.fireResistance.id, 3600, 0)};
            for (PotionEffect e : preview) n = put(n, e);
        }
        count = n;
        int w = 0;
        for (int i = 0; i < n; i++) {
            w = Math.max(w, mc.fontRendererObj.getStringWidth(names[i]));
            w = Math.max(w, mc.fontRendererObj.getStringWidth(times[i]));
        }
        int icon = ICONS.value ? 21 : 0;
        width = n == 0 ? 0 : icon + Math.max(w, 40);
        height = n * ROW - 4;
    }

    private int put(int i, PotionEffect e) {
        int id = e.getPotionID(), amp = e.getAmplifier();
        if (id < 0 || id >= Potion.potionTypes.length || Potion.potionTypes[id] == null) return i;
        Potion p = Potion.potionTypes[id];
        int a = amp < 0 ? 0 : Math.min(amp, 9);
        String name = id < 32 ? nameCache[id][a] : null;
        if (name == null) {
            name = I18n.format(p.getName()) + ROMAN[a];
            if (id < 32) nameCache[id][a] = name;
        }
        int sec = e.getDuration() / 20;
        if (potions[i] != p || secs[i] != sec || times[i] == null) {
            secs[i] = sec;
            times[i] = Potion.getDurationString(e);
        }
        potions[i] = p;
        names[i] = name;
        return i + 1;
    }

    @Override
    public void draw() {
        int x = 0;
        if (ICONS.value) {
            x = 21;
            GlStateManager.color(1f, 1f, 1f, 1f);
            GlStateManager.enableBlend();
            mc.getTextureManager().bindTexture(INVENTORY);
            for (int i = 0; i < count; i++) {
                if (!potions[i].hasStatusIcon()) continue;
                int idx = potions[i].getStatusIconIndex();
                gui.drawTexturedModalRect(0, i * ROW, idx % 8 * 18, 198 + idx / 8 * 18, 18, 18);
            }
        }
        for (int i = 0; i < count; i++) {
            mc.fontRendererObj.drawString(names[i], x, i * ROW + 1f, 0xFFFFFFFF, true);
            mc.fontRendererObj.drawString(times[i], x, i * ROW + 10f, 0xFFAAAAAA, true);
        }
    }
}
