package com.umbra.module.impl;

import com.google.gson.JsonObject;
import com.umbra.module.Module;
import com.umbra.module.ModuleManager;

public final class FullbrightModule extends Module implements ModuleManager.Ticking {

    private float previous = 1f;

    public FullbrightModule() {
        super("fullbright", "Fullbright", "See clearly in caves and at night.", "sun", Category.WORLD, false);
    }

    @Override
    protected void onEnable() {
        if (mc.gameSettings.gammaSetting <= 1f) previous = mc.gameSettings.gammaSetting;
        mc.gameSettings.gammaSetting = 100f;
    }

    @Override
    protected void onDisable() {
        mc.gameSettings.gammaSetting = previous;
    }

    @Override
    public void onTick() {
        if (mc.gameSettings.gammaSetting != 100f) mc.gameSettings.gammaSetting = 100f;
    }

    @Override
    protected void saveExtra(JsonObject o) {
        o.addProperty("previous", previous);
    }

    @Override
    protected void loadExtra(JsonObject o) {
        if (o.has("previous")) previous = o.get("previous").getAsFloat();
    }
}
