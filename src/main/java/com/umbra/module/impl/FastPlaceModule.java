package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import com.umbra.module.Slider;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Field;

/**
 * Places blocks faster while you hold right click. Vanilla waits 4 ticks between blocks (5 per second);
 * this lowers that wait down to 1 tick (20 per second).
 */
public final class FastPlaceModule extends Module implements ModuleManager.Ticking {

    private static final Setting BLOCKS_ONLY = new Setting("blocksOnly", "Only when holding blocks", true);
    private static final Setting[] SETTINGS = {BLOCKS_ONLY};
    private static final Slider DELAY = new Slider("delay", "Delay in ticks (1 = fastest)", 1, 4, 1, 1);
    private static final Slider[] SLIDERS = {DELAY};

    private Field timer;
    private boolean missing;

    public FastPlaceModule() {
        super("fastplace", "Fast Place", "Place blocks faster (up to 20 per second).", "fastplace", Category.FACTIONS, false);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    public Slider[] sliders() {
        return SLIDERS;
    }

    @Override
    public void onTick() {
        if (mc.thePlayer == null || mc.currentScreen != null) return;
        if (BLOCKS_ONLY.value) {
            ItemStack held = mc.thePlayer.getHeldItem();
            if (held == null || !(held.getItem() instanceof ItemBlock)) return;
        }
        Field f = timer();
        if (f == null) return;
        try {
            int max = Math.round(DELAY.value);
            if (f.getInt(mc) > max) f.setInt(mc, max);
        } catch (Exception ignored) {
        }
    }

    /** Minecraft's private right-click delay counter (set to 4 after every block placed). */
    private Field timer() {
        if (timer == null && !missing) {
            for (String name : new String[]{"rightClickDelayTimer", "field_71467_ac"}) {
                try {
                    Field f = Minecraft.class.getDeclaredField(name);
                    f.setAccessible(true);
                    timer = f;
                    break;
                } catch (NoSuchFieldException ignored) {
                }
            }
            missing = timer == null;
        }
        return timer;
    }
}
