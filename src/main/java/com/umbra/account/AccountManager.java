package com.umbra.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Accounts: the launcher account ("original") plus saved offline nicks ("pirata").
 * Switching changes the game session, so it only works from the main menu, not inside a world.
 */
public final class AccountManager {

    private final File file;
    private final Session launcher;
    private final List<Account> saved = new ArrayList<>();
    private Field sessionField;

    public AccountManager(File file) {
        this.file = file;
        this.launcher = Minecraft.getMinecraft().getSession();
        load();
    }

    /** True if the launcher started the game with a real (premium) account. */
    public boolean launcherPremium() {
        String t = launcher.getToken();
        return t != null && t.length() > 30 && !"null".equals(t);
    }

    public String launcherName() {
        return launcher.getUsername();
    }

    public String current() {
        return Minecraft.getMinecraft().getSession().getUsername();
    }

    public boolean currentIsOriginal() {
        return Minecraft.getMinecraft().getSession() == launcher && launcherPremium();
    }

    /** Launcher account first, then saved nicks. */
    public List<Account> list() {
        List<Account> out = new ArrayList<>(saved.size() + 1);
        out.add(new Account(launcher.getUsername(), launcherPremium()));
        out.addAll(saved);
        return out;
    }

    public static boolean validName(String n) {
        if (n.length() < 3 || n.length() > 16) return false;
        for (int i = 0; i < n.length(); i++) {
            char c = n.charAt(i);
            if (!(c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_')) return false;
        }
        return true;
    }

    public boolean loginOffline(String name, boolean remember) {
        if (!validName(name)) return false;
        String uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)).toString().replace("-", "");
        if (!setSession(new Session(name, uuid, "0", "legacy"))) return false;
        if (remember && find(name) < 0) {
            saved.add(new Account(name, false));
            save();
        }
        return true;
    }

    public boolean restoreOriginal() {
        return setSession(launcher);
    }

    public boolean remove(String name) {
        int i = find(name);
        if (i < 0) return false;
        saved.remove(i);
        save();
        return true;
    }

    private int find(String name) {
        for (int i = 0; i < saved.size(); i++) if (saved.get(i).name.equalsIgnoreCase(name)) return i;
        return -1;
    }

    private boolean setSession(Session s) {
        try {
            if (sessionField == null) {
                for (Field f : Minecraft.class.getDeclaredFields()) {
                    if (f.getType() == Session.class) {
                        f.setAccessible(true);
                        sessionField = f;
                        break;
                    }
                }
            }
            sessionField.set(Minecraft.getMinecraft(), s);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void load() {
        if (!file.isFile()) return;
        try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            JsonElement root = new JsonParser().parse(r);
            if (!root.isJsonArray()) return;
            for (JsonElement e : root.getAsJsonArray()) {
                String n = e.getAsJsonObject().get("name").getAsString();
                if (validName(n) && find(n) < 0) saved.add(new Account(n, false));
            }
        } catch (Exception ignored) {
        }
    }

    private void save() {
        JsonArray arr = new JsonArray();
        for (Account a : saved) {
            JsonObject o = new JsonObject();
            o.addProperty("name", a.name);
            arr.add(o);
        }
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(arr.toString());
        } catch (Exception ignored) {
        }
    }
}
