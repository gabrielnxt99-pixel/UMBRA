package com.umbra.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Friends list (config/umbra/friends.json). Names are matched ignoring case. */
public final class Friends {

    private final File file;
    private final List<String> names = new ArrayList<>();
    private final Set<String> lower = new HashSet<>();

    public Friends(File file) {
        this.file = file;
        load();
    }

    public boolean isFriend(String name) {
        return name != null && lower.contains(name.toLowerCase());
    }

    public boolean add(String name) {
        if (!AccountManager.validName(name) || isFriend(name)) return false;
        names.add(name);
        lower.add(name.toLowerCase());
        save();
        return true;
    }

    public void remove(String name) {
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).equalsIgnoreCase(name)) {
                names.remove(i);
                break;
            }
        }
        lower.remove(name.toLowerCase());
        save();
    }

    /** Adds or removes; returns true if the player is now a friend. */
    public boolean toggle(String name) {
        if (isFriend(name)) {
            remove(name);
            return false;
        }
        return add(name);
    }

    public List<String> list() {
        return Collections.unmodifiableList(names);
    }

    private void load() {
        if (!file.isFile()) return;
        try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            JsonElement root = new JsonParser().parse(r);
            if (!root.isJsonArray()) return;
            for (JsonElement e : root.getAsJsonArray()) {
                String n = e.getAsString();
                if (AccountManager.validName(n) && lower.add(n.toLowerCase())) names.add(n);
            }
        } catch (Exception ignored) {
        }
    }

    private void save() {
        JsonArray arr = new JsonArray();
        for (String n : names) arr.add(new JsonPrimitive(n));
        try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            w.write(arr.toString());
        } catch (Exception ignored) {
        }
    }
}
