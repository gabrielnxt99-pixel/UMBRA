package com.umbra.module;

import com.google.gson.JsonObject;
import com.umbra.gui.HudEditorScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;

/**
 * A module drawn on the HUD. Each frame: {@link #update()} refreshes the cached content/size
 * (rebuilding strings only when values change), then {@link #draw()} renders at (0, 0).
 */
public abstract class HudModule extends Module {

    private float relX, relY, scale = 1f;
    private final float defX, defY;

    /** Cached size in unscaled pixels, set by update(). */
    protected int width, height;

    protected HudModule(String id, String name, String desc, String icon, Category cat, boolean on, float x, float y) {
        super(id, name, desc, icon, cat, on);
        relX = defX = x;
        relY = defY = y;
    }

    public abstract void update();

    public abstract void draw();

    protected static boolean editing() {
        return mc.currentScreen instanceof HudEditorScreen;
    }

    public final void renderAt(ScaledResolution sr) {
        update();
        if (width <= 0 || height <= 0) return;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x(sr), y(sr), 0f);
        if (scale != 1f) GlStateManager.scale(scale, scale, 1f);
        draw();
        GlStateManager.popMatrix();
    }

    public final int scaledW() {
        return Math.round(width * scale);
    }

    public final int scaledH() {
        return Math.round(height * scale);
    }

    public final int x(ScaledResolution sr) {
        int max = sr.getScaledWidth() - scaledW();
        int x = Math.round(relX * sr.getScaledWidth());
        return x < 0 ? 0 : (x > max ? Math.max(0, max) : x);
    }

    public final int y(ScaledResolution sr) {
        int max = sr.getScaledHeight() - scaledH();
        int y = Math.round(relY * sr.getScaledHeight());
        return y < 0 ? 0 : (y > max ? Math.max(0, max) : y);
    }

    public final void move(int x, int y, ScaledResolution sr) {
        relX = x / (float) sr.getScaledWidth();
        relY = y / (float) sr.getScaledHeight();
    }

    public final float scale() {
        return scale;
    }

    public final void setScale(float s) {
        scale = Math.max(0.5f, Math.min(2.5f, Math.round(s * 20f) / 20f));
    }

    public final void resetPosition() {
        relX = defX;
        relY = defY;
        scale = 1f;
    }

    @Override
    protected void saveExtra(JsonObject o) {
        o.addProperty("x", relX);
        o.addProperty("y", relY);
        o.addProperty("scale", scale);
    }

    @Override
    protected void loadExtra(JsonObject o) {
        if (o.has("x")) relX = o.get("x").getAsFloat();
        if (o.has("y")) relY = o.get("y").getAsFloat();
        if (o.has("scale")) setScale(o.get("scale").getAsFloat());
    }
}
