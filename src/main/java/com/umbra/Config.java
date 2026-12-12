package com.umbra;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.umbra.module.Module;
import com.umbra.module.Setting;
import com.umbra.module.Slider;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** config/umbra/config.json: modules (on/off, position, scale, options) and client options. */
public final class Config {

    /** Client-wide options shown in the Settings tab. */
    public static final Setting MAIN_MENU = new Setting("mainMenu", "Custom title & server screens", true);
    public static final Setting HIDE_IN_F3 = new Setting("hideInF3", "Hide HUD while F3 is open", true);
    public static final Setting MENU_BLUR = new Setting("darkMenu", "Darken world behind menus", true);
    public static final Setting MIDDLE_FRIEND = new Setting("middleFriend", "Middle-click a player to add/remove friend", true);
    public static final Setting[] CLIENT = {MAIN_MENU, HIDE_IN_F3, MENU_BLUR, MIDDLE_FRIEND};

    private final File file;
    private boolean dirty;

    Config(File file) {
        this.file = file;
    }

    public void markDirty() {
        dirty = true;
    }

    public void load() {
        if (!file.isFile()) return;
        try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            JsonElement parsed = new JsonParser().parse(r);
            if (!parsed.isJsonObject()) return;
            JsonObject root = parsed.getAsJsonObject();
            if (root.has("client")) readSettings(root.getAsJsonObject("client"), CLIENT);
            if (root.has("cape")) Umbra.capes().setSelectedQuietly(root.get("cape").getAsString());
            if (root.has("backgrounds")) Umbra.backgrounds().load(root.getAsJsonObject("backgrounds"));
            if (root.has("skins")) Umbra.skins().load(root.getAsJsonObject("skins"));
            if (root.has("fpsBoost")) Umbra.fpsBoost().load(root.getAsJsonObject("fpsBoost"));
            if (!root.has("modules")) return;
            JsonObject mods = root.getAsJsonObject("modules");
            List<Module> list = Umbra.modules().all();
            for (int i = 0; i < list.size(); i++) {
                Module m = list.get(i);
                if (mods.has(m.id())) {
                    try {
                        m.load(mods.getAsJsonObject(m.id()));
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception ignored) {
        }
        dirty = false;
    }

    public void saveIfDirty() {
        if (dirty) save();
    }

    public void save() {
        JsonObject mods = new JsonObject();
        List<Module> list = Umbra.modules().all();
        for (int i = 0; i < list.size(); i++) {
            JsonObject o = new JsonObject();
            list.get(i).save(o);
            mods.add(list.get(i).id(), o);
        }
        JsonObject root = new JsonObject();
        root.add("client", writeSettings(CLIENT));
        root.addProperty("cape", Umbra.capes().selectedId());
        root.add("backgrounds", Umbra.backgrounds().save());
        root.add("skins", Umbra.skins().save());
        root.add("fpsBoost", Umbra.fpsBoost().save());
        root.add("modules", mods);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(new GsonBuilder().setPrettyPrinting().create().toJson(root));
            dirty = false;
        } catch (Exception ignored) {
        }
    }

    public static JsonObject writeSettings(Setting[] settings) {
        JsonObject o = new JsonObject();
        for (Setting s : settings) o.addProperty(s.id, s.value);
        return o;
    }

    public static JsonObject writeSliders(Slider[] sliders) {
        JsonObject o = new JsonObject();
        for (Slider s : sliders) o.addProperty(s.id, s.value);
        return o;
    }

    public static void readSliders(JsonObject o, Slider[] sliders) {
        for (Slider s : sliders) {
            if (o.has(s.id)) s.set(o.get(s.id).getAsFloat());
        }
    }

    public static void readSettings(JsonObject o, Setting[] settings) {
        for (Setting s : settings) {
            if (o.has(s.id)) s.value = o.get(s.id).getAsBoolean();
        }
    }
}
