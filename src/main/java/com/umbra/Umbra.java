package com.umbra;

import com.umbra.account.AccountManager;
import com.umbra.account.Friends;
import com.umbra.cosmetics.Backgrounds;
import com.umbra.cosmetics.CapeManager;
import com.umbra.cosmetics.SkinManager;
import com.umbra.module.ModuleManager;
import com.umbra.perf.FpsBoost;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;

import java.io.File;

@Mod(modid = "umbra", name = Umbra.NAME, version = Umbra.VERSION, clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class Umbra {

    public static final String NAME = "Umbra Client";
    public static final String VERSION = "1.10.0";

    public static final KeyBinding KEY_MENU = new KeyBinding("Menu", Keyboard.KEY_RSHIFT, "Umbra");
    public static final KeyBinding KEY_ZOOM = new KeyBinding("Zoom", Keyboard.KEY_Z, "Umbra");

    private static File dir;
    private static ModuleManager modules;
    private static AccountManager accounts;
    private static Friends friends;
    private static final CapeManager capes = new CapeManager();
    private static final Backgrounds backgrounds = new Backgrounds();
    private static final SkinManager skins = new SkinManager();
    private static final FpsBoost fpsBoost = new FpsBoost();
    private static Config config;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        dir = new File(event.getModConfigurationDirectory(), "umbra");
        dir.mkdirs();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(KEY_MENU);
        ClientRegistry.registerKeyBinding(KEY_ZOOM);
        modules = new ModuleManager();
        accounts = new AccountManager(new File(dir, "accounts.json"));
        friends = new Friends(new File(dir, "friends.json"));
        config = new Config(new File(dir, "config.json"));
        config.load();
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
        Display.setTitle("UMBRA Client " + VERSION + " | 1.8.9");
        Runtime.getRuntime().addShutdownHook(new Thread(Umbra::save));
    }

    public static File configDir() {
        return dir;
    }

    public static ModuleManager modules() {
        return modules;
    }

    public static AccountManager accounts() {
        return accounts;
    }

    public static CapeManager capes() {
        return capes;
    }

    public static SkinManager skins() {
        return skins;
    }

    public static Backgrounds backgrounds() {
        return backgrounds;
    }

    public static FpsBoost fpsBoost() {
        return fpsBoost;
    }

    public static Friends friends() {
        return friends;
    }

    public static Config config() {
        return config;
    }

    /** Saves only if something changed. */
    public static void save() {
        if (config != null) config.saveIfDirty();
    }
}
