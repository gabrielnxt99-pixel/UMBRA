package com.umbra.module.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.umbra.module.Module;

import java.util.ArrayList;
import java.util.List;

/** Sends a saved message or command (like /loja) when you press its key. */
public final class AutoTextModule extends Module {

    public static final int MAX = 8;

    public static final class Entry {
        public String text;
        public int key;
        long last;

        public Entry(String text, int key) {
            this.text = text;
            this.key = key;
        }
    }

    public final List<Entry> entries = new ArrayList<>();

    public AutoTextModule() {
        super("autotext", "AutoText", "Send saved messages or commands with a key.", "chat", Category.FACTIONS, true);
        entries.add(new Entry("/loja", 0));
    }

    /** Called for every key press in game; returns true if a message was sent. */
    public boolean press(int code) {
        if (!enabled() || code == 0 || mc.thePlayer == null || mc.currentScreen != null) return false;
        boolean sent = false;
        long now = System.currentTimeMillis();
        for (Entry e : entries) {
            String t = e.text == null ? "" : e.text.trim();
            if (e.key != code || t.isEmpty() || now - e.last < 1000L) continue;
            e.last = now;
            mc.thePlayer.sendChatMessage(t.length() > 100 ? t.substring(0, 100) : t);
            sent = true;
        }
        return sent;
    }

    @Override
    protected void saveExtra(JsonObject o) {
        JsonArray arr = new JsonArray();
        for (Entry e : entries) {
            JsonObject m = new JsonObject();
            m.addProperty("text", e.text == null ? "" : e.text);
            m.addProperty("key", e.key);
            arr.add(m);
        }
        o.add("messages", arr);
    }

    @Override
    protected void loadExtra(JsonObject o) {
        if (!o.has("messages")) return;
        entries.clear();
        for (JsonElement el : o.get("messages").getAsJsonArray()) {
            if (entries.size() >= MAX) break;
            JsonObject m = el.getAsJsonObject();
            entries.add(new Entry(m.has("text") ? m.get("text").getAsString() : "", m.has("key") ? m.get("key").getAsInt() : 0));
        }
    }
}
