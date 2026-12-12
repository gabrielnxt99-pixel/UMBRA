package com.umbra.module;

import com.google.gson.JsonObject;
import com.umbra.Config;
import com.umbra.Umbra;
import net.minecraft.client.Minecraft;

public abstract class Module {

    public enum Category {
        HUD("HUD", "monitor", "Information and HUD modules."),
        VISUAL("Visual", "eye", "Counters and on-screen info."),
        WORLD("World", "globe", "Change how you see the world."),
        RENDER("Render", "crosshair", "ESP, name tags and tracers."),
        FACTIONS("Factions", "tnt", "TNT, raids, clicks and commands."),
        UTILITY("Utility", "plus", "Quality of life helpers.");

        public final String title, icon, description;

        Category(String title, String icon, String description) {
            this.title = title;
            this.icon = icon;
            this.description = description;
        }
    }

    protected static final Minecraft mc = Minecraft.getMinecraft();
    private static final Setting[] NONE = new Setting[0];
    private static final Slider[] NO_SLIDERS = new Slider[0];

    private final String id, name, description, icon;
    private final Category category;
    private boolean enabled;
    /** Toggle key: keyboard code, or -100 + mouse button; 0 = none. */
    private int key;

    /** UI-only animation state for the toggle switch. */
    public float anim;

    protected Module(String id, String name, String description, String icon, Category category, boolean enabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.category = category;
        this.enabled = enabled;
        this.anim = enabled ? 1f : 0f;
    }

    public final void setEnabled(boolean on) {
        if (enabled == on) return;
        enabled = on;
        if (on) onEnable();
        else onDisable();
        Umbra.config().markDirty();
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    public void onTick() {
    }

    public void onInput() {
    }

    public Setting[] settings() {
        return NONE;
    }

    public Slider[] sliders() {
        return NO_SLIDERS;
    }

    public final int key() {
        return key;
    }

    public final void setKey(int k) {
        key = k;
        Umbra.config().markDirty();
    }

    /** Sets the default toggle key (call from the constructor). */
    protected final void defaultKey(int k) {
        key = k;
    }

    /** False for modules that must always start disabled (their on/off state is not saved). */
    protected boolean persistent() {
        return true;
    }

    public final void load(JsonObject o) {
        loadExtra(o);
        if (o.has("settings")) Config.readSettings(o.getAsJsonObject("settings"), settings());
        if (o.has("sliders")) Config.readSliders(o.getAsJsonObject("sliders"), sliders());
        if (o.has("key")) key = o.get("key").getAsInt();
        if (o.has("enabled") && persistent()) {
            setEnabled(o.get("enabled").getAsBoolean());
            anim = enabled ? 1f : 0f;
        }
    }

    public final void save(JsonObject o) {
        o.addProperty("enabled", persistent() && enabled);
        if (settings().length > 0) o.add("settings", Config.writeSettings(settings()));
        if (sliders().length > 0) o.add("sliders", Config.writeSliders(sliders()));
        o.addProperty("key", key);
        saveExtra(o);
    }

    protected void loadExtra(JsonObject o) {
    }

    protected void saveExtra(JsonObject o) {
    }

    public final boolean enabled() {
        return enabled;
    }

    public final String id() {
        return id;
    }

    public final String name() {
        return name;
    }

    public final String description() {
        return description;
    }

    public final String icon() {
        return icon;
    }

    public final Category category() {
        return category;
    }
}
