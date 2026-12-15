package com.umbra.module;

import com.umbra.module.impl.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {

    private final List<Module> all = new ArrayList<>();
    private final List<HudModule> hud = new ArrayList<>();
    private final List<Module> tickers = new ArrayList<>();
    private final List<World3D> world3d = new ArrayList<>();

    public final ZoomModule zoom = new ZoomModule();
    public final ToggleSneakModule toggleSneak = new ToggleSneakModule();
    public final FreeCamModule freeCam = new FreeCamModule();
    public final NameTagsModule nameTags = new NameTagsModule();
    public final AutoTextModule autoText = new AutoTextModule();
    public final CrosshairModule crosshair = new CrosshairModule();
    public final ChatStackModule chatStack = new ChatStackModule();
    private final List<Overlay2D> overlays = new ArrayList<>();
    private final List<Frame> frames = new ArrayList<>();

    public ModuleManager() {
        add(new ArmorStatusModule());
        add(new PotionEffectsModule());
        add(new KeystrokesModule());
        add(new DirectionsModule());
        add(new CoordinatesModule());
        add(crosshair);
        add(new FpsModule());
        add(new CpsModule());
        add(new PingModule());
        add(new ClockModule());
        add(new FullbrightModule());
        add(zoom);
        add(new TntEspModule());
        add(new TntTrailsModule());
        add(freeCam);
        add(new StorageEspModule());
        add(new AutoClickerModule());
        add(new FastPlaceModule());
        add(autoText);
        add(new PlayerEspModule());
        add(nameTags);
        add(new TracersModule());
        add(new ToggleSprintModule());
        add(toggleSneak);
        add(chatStack);
        add(new MacroModule());
        add(new DiscordPrintsModule());
        add(new SessaoModule());
        add(new StreamerModule());
        add(new NickBrilhanteModule());
        add(new TabPingModule());
        add(new NotasModule());
    }

    private void add(Module m) {
        all.add(m);
        if (m instanceof HudModule) hud.add((HudModule) m);
        if (m instanceof Ticking) tickers.add(m);
        if (m instanceof World3D) world3d.add((World3D) m);
        if (m instanceof Overlay2D) overlays.add((Overlay2D) m);
        if (m instanceof Frame) frames.add((Frame) m);
    }

    public List<Module> all() {
        return Collections.unmodifiableList(all);
    }

    public List<HudModule> hud() {
        return hud;
    }

    /** Only modules that implement {@link Ticking} are called every tick / input. */
    public List<Module> tickers() {
        return tickers;
    }

    public int count(Module.Category c) {
        int n = 0;
        for (int i = 0; i < all.size(); i++) if (all.get(i).category() == c) n++;
        return n;
    }

    public List<World3D> world3d() {
        return world3d;
    }

    public List<Frame> frames() {
        return frames;
    }

    /** Modules called once per rendered frame (before the frame is drawn). */
    public interface Frame {
        void onFrame();
    }

    /** Marker for modules that need onTick()/onInput(). */
    public interface Ticking {
    }

    public List<Overlay2D> overlays() {
        return overlays;
    }

    /** Modules that draw on the HUD pass (after the HUD modules). */
    public interface Overlay2D {
        void render2D(net.minecraft.client.gui.ScaledResolution sr);
    }

    /** Modules that draw in the 3D world. */
    public interface World3D {
        void render3D(float partialTicks);
    }
}
