package com.umbra.perf;

import com.google.gson.JsonObject;
import com.umbra.Config;
import com.umbra.Umbra;
import com.umbra.module.Setting;
import com.umbra.module.Slider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityCrit2FX;
import net.minecraft.client.particle.EntityCritFX;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.client.particle.EntityExplodeFX;
import net.minecraft.client.particle.EntityHugeExplodeFX;
import net.minecraft.client.particle.EntityLargeExplodeFX;
import net.minecraft.client.particle.EntitySpellParticleFX;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.Display;

import java.lang.reflect.Field;
import java.util.List;

/**
 * FPS Boost: each optimization can be turned on or off by itself. Vanilla options it takes over
 * (particles, clouds, shadows, frame limit) are given back exactly as they were when it is turned off.
 */
public final class FpsBoost {

    public static final Setting ENABLED = new Setting("enabled", "FPS Boost", true);

    public static final Setting FEWER = new Setting("fewerParticles", "Fewer particles", false);
    public static final Setting EXPLOSIONS = new Setting("explosions", "Hide explosions", false);
    public static final Setting BLOCKS = new Setting("blockParticles", "Hide block particles", false);
    public static final Setting POTIONS = new Setting("potionSwirls", "Hide potion swirls", false);
    public static final Setting CRITS = new Setting("crits", "Hide hit particles", false);
    public static final Setting NO_PARTICLES = new Setting("noParticles", "Hide all particles", false);

    public static final Setting ITEMS = new Setting("items", "Hide dropped items", false);
    public static final Setting XP = new Setting("xp", "Hide XP orbs", false);
    public static final Setting STANDS = new Setting("armorStands", "Hide armor stands", false);
    public static final Setting FRAMES = new Setting("frames", "Hide item frames & paintings", false);
    public static final Setting FALLING = new Setting("fallingBlocks", "Hide falling blocks", false);
    public static final Setting TNT = new Setting("tnt", "Hide lit TNT", false);
    public static final Setting MOBS = new Setting("mobDistance", "Limit mob distance", false);
    public static final Slider MOB_RANGE = new Slider("mobRange", "Distance (blocks)", 8, 64, 4, 24);

    public static final Setting SHADOWS = new Setting("shadows", "No entity shadows", false);
    public static final Setting CLOUDS = new Setting("clouds", "Hide clouds", false);
    public static final Setting WEATHER = new Setting("weather", "Hide rain & snow", false);
    public static final Setting BACKGROUND = new Setting("background", "Lower FPS in background", true);
    public static final Slider BG_FPS = new Slider("backgroundFps", "Background FPS", 5, 60, 5, 15);

    /** One row of the FPS Boost tab. */
    public static final class Option {
        public final Setting setting;
        public final String help;
        public final Slider slider;

        Option(Setting setting, String help, Slider slider) {
            this.setting = setting;
            this.help = help;
            this.slider = slider;
        }
    }

    /** One column of the FPS Boost tab. */
    public static final class Group {
        public final String title, icon;
        public final Option[] options;

        Group(String title, String icon, Option... options) {
            this.title = title;
            this.icon = icon;
            this.options = options;
        }
    }

    public static final Group[] GROUPS = {
            new Group("Particles", "sun",
                    new Option(FEWER, "Same as Particles: Minimal in Video Settings.", null),
                    new Option(EXPLOSIONS, "Big gain with TNT cannons and raids.", null),
                    new Option(BLOCKS, "Breaking, running and falling dust.", null),
                    new Option(POTIONS, "Bubbles around players with effects.", null),
                    new Option(CRITS, "Crit and Sharpness stars when hitting.", null),
                    new Option(NO_PARTICLES, "Removes every particle. Biggest gain.", null)),
            new Group("Entities", "cube",
                    new Option(ITEMS, "Items on the ground are not drawn.", null),
                    new Option(XP, "Experience orbs are not drawn.", null),
                    new Option(STANDS, "Also hides holograms made with them.", null),
                    new Option(FRAMES, "Good on servers full of maps.", null),
                    new Option(FALLING, "Sand and gravel from cannons.", null),
                    new Option(TNT, "TNT ESP still shows the boxes.", null),
                    new Option(MOBS, "Far mobs are not drawn (players always are).", MOB_RANGE)),
            new Group("World", "globe",
                    new Option(SHADOWS, "The round shadows under mobs and items.", null),
                    new Option(CLOUDS, "Clouds are not drawn.", null),
                    new Option(WEATHER, "No rain, snow, splashes or rain sound.", null),
                    new Option(BACKGROUND, "Saves PC power while you alt-tab.", BG_FPS)),
    };

    private static final Setting[] SETTINGS = {ENABLED, FEWER, EXPLOSIONS, BLOCKS, POTIONS, CRITS, NO_PARTICLES,
            ITEMS, XP, STANDS, FRAMES, FALLING, TNT, MOBS, SHADOWS, CLOUDS, WEATHER, BACKGROUND};
    private static final Slider[] SLIDERS = {MOB_RANGE, BG_FPS};
    private static final Setting[] RECOMMENDED = {FEWER, EXPLOSIONS, BLOCKS, FALLING, MOBS, SHADOWS, CLOUDS, BACKGROUND};

    private final Minecraft mc = Minecraft.getMinecraft();
    private final int[] history = new int[60];
    private int historyPos, historyCount, ticks;
    private int savedParticles = -1, savedClouds = -1, savedLimit = -1;
    private Boolean savedShadows;
    private Field layersField;
    private boolean layersMissing;

    private static boolean on(Setting s) {
        return ENABLED.value && s.value;
    }

    /** 0 = everything off, 1 = recommended, 2 = everything on. */
    public void preset(int level) {
        for (Setting s : SETTINGS) if (s != ENABLED) s.value = level >= 2;
        if (level == 1) for (Setting s : RECOMMENDED) s.value = true;
        ENABLED.value = true;
        Umbra.config().markDirty();
    }

    /** Every client tick: vanilla options, FPS history. */
    public void tick() {
        GameSettings gs = mc.gameSettings;
        if (on(FEWER)) {
            if (savedParticles < 0) savedParticles = gs.particleSetting;
            gs.particleSetting = 2;
        } else if (savedParticles >= 0) {
            gs.particleSetting = savedParticles;
            savedParticles = -1;
        }
        if (on(CLOUDS)) {
            if (savedClouds < 0) savedClouds = gs.clouds;
            gs.clouds = 0;
        } else if (savedClouds >= 0) {
            gs.clouds = savedClouds;
            savedClouds = -1;
        }
        if (on(SHADOWS)) {
            if (savedShadows == null) savedShadows = gs.entityShadows;
            gs.entityShadows = false;
        } else if (savedShadows != null) {
            gs.entityShadows = savedShadows;
            savedShadows = null;
        }
        if (on(BACKGROUND) && !Display.isActive()) {
            if (savedLimit < 0) savedLimit = gs.limitFramerate;
            gs.limitFramerate = Math.round(BG_FPS.value);
        } else if (savedLimit >= 0) {
            gs.limitFramerate = savedLimit;
            savedLimit = -1;
        }
        if (++ticks % 20 == 0) {
            history[historyPos] = Minecraft.getDebugFPS();
            historyPos = (historyPos + 1) % history.length;
            historyCount = Math.min(history.length, historyCount + 1);
        }
    }

    /** Every frame, before the world is drawn: hidden entities, weather, particles. */
    public void frame() {
        WorldClient w = mc.theWorld;
        if (w == null) return;
        List<Entity> list = w.loadedEntityList;
        for (int i = 0; i < list.size(); i++) {
            Entity e = list.get(i);
            if (hidden(e)) e.renderDistanceWeight = 0;
            else if (e.renderDistanceWeight == 0) e.renderDistanceWeight = 1; // the vanilla value for all of these
        }
        if (!ENABLED.value) return;
        if (WEATHER.value) {
            w.setRainStrength(0f);
            w.setThunderStrength(0f);
        }
        EffectRenderer er = mc.effectRenderer;
        if (er == null) return;
        if (NO_PARTICLES.value) {
            er.clearEffects(w);
        } else if (EXPLOSIONS.value || BLOCKS.value || POTIONS.value || CRITS.value) {
            List<?>[][] layers = layers(er);
            if (layers == null) return;
            for (List<?>[] row : layers) {
                if (row == null) continue;
                for (List<?> l : row) if (l != null && !l.isEmpty()) l.removeIf(FpsBoost::hiddenParticle);
            }
        }
    }

    private static boolean hidden(Entity e) {
        if (!ENABLED.value) return false;
        return ITEMS.value && e instanceof EntityItem
                || XP.value && e instanceof EntityXPOrb
                || FRAMES.value && (e instanceof EntityItemFrame || e instanceof EntityPainting)
                || FALLING.value && e instanceof EntityFallingBlock
                || TNT.value && e instanceof EntityTNTPrimed;
    }

    private static boolean hiddenParticle(Object p) {
        return EXPLOSIONS.value && (p instanceof EntityHugeExplodeFX || p instanceof EntityLargeExplodeFX || p instanceof EntityExplodeFX)
                || BLOCKS.value && p instanceof EntityDiggingFX
                || POTIONS.value && p instanceof EntitySpellParticleFX
                || CRITS.value && (p instanceof EntityCrit2FX || p instanceof EntityCritFX);
    }

    /** Armor stands ignore the normal render distance, so they (and far mobs) are skipped in the render event. */
    public boolean hideLiving(EntityLivingBase e, double x, double y, double z) {
        if (!ENABLED.value) return false;
        if (e instanceof EntityArmorStand) return STANDS.value;
        if (!MOBS.value || e instanceof EntityPlayer) return false;
        double r = MOB_RANGE.value;
        return x * x + y * y + z * z > r * r;
    }

    private List<?>[][] layers(EffectRenderer er) {
        if (layersField == null && !layersMissing) {
            for (Field f : EffectRenderer.class.getDeclaredFields()) {
                if (f.getType() == List[][].class) {
                    f.setAccessible(true);
                    layersField = f;
                }
            }
            layersMissing = layersField == null;
        }
        try {
            return layersField == null ? null : (List<?>[][]) layersField.get(er);
        } catch (Exception e) {
            return null;
        }
    }

    /** FPS of the last seconds, oldest first. */
    public int[] history() {
        int[] out = new int[historyCount];
        for (int i = 0; i < historyCount; i++) out[i] = history[(historyPos - historyCount + i + history.length) % history.length];
        return out;
    }

    public static int countOn(Group g) {
        int n = 0;
        for (Option o : g.options) if (o.setting.value) n++;
        return n;
    }

    public JsonObject save() {
        JsonObject o = new JsonObject();
        o.add("settings", Config.writeSettings(SETTINGS));
        o.add("sliders", Config.writeSliders(SLIDERS));
        return o;
    }

    public void load(JsonObject o) {
        if (o.has("settings")) Config.readSettings(o.getAsJsonObject("settings"), SETTINGS);
        if (o.has("sliders")) Config.readSliders(o.getAsJsonObject("sliders"), SLIDERS);
    }
}
