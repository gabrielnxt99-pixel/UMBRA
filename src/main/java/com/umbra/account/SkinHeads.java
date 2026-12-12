package com.umbra.account;

import com.umbra.render.Draw;
import com.umbra.render.Tex;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/** Player head icons, downloaded in the background by nick; Steve face while loading or offline. */
public final class SkinHeads {

    private static final ResourceLocation STEVE = new ResourceLocation("textures/entity/steve.png");
    private static final Map<String, Entry> CACHE = new HashMap<>();

    private static final class Entry {
        volatile BufferedImage pending;
        Tex.Image tex;
    }

    private SkinHeads() {
    }

    public static void draw(String name, float x, float y, float size) {
        Entry e = CACHE.get(name.toLowerCase());
        if (e == null) {
            e = new Entry();
            CACHE.put(name.toLowerCase(), e);
            fetch(name, e);
        }
        if (e.tex == null && e.pending != null) {
            e.tex = Tex.upload(e.pending, false);
            e.pending = null;
        }
        Draw.color(0xFFFFFFFF);
        if (e.tex != null) {
            e.tex.bind();
            Draw.tex(x, y, size, size, 0, 0, 1, 1);
        } else {
            Minecraft.getMinecraft().getTextureManager().bindTexture(STEVE);
            Draw.tex(x, y, size, size, 8 / 64f, 8 / 64f, 16 / 64f, 16 / 64f);
            Draw.tex(x, y, size, size, 40 / 64f, 8 / 64f, 48 / 64f, 16 / 64f);
        }
    }

    private static void fetch(final String name, final Entry e) {
        Thread t = new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL("https://mc-heads.net/avatar/" + name + "/64").openConnection();
                c.setConnectTimeout(5000);
                c.setReadTimeout(5000);
                c.setRequestProperty("User-Agent", "UmbraClient");
                try (InputStream in = c.getInputStream()) {
                    e.pending = ImageIO.read(in);
                }
            } catch (Exception ignored) {
            }
        }, "Umbra head");
        t.setDaemon(true);
        t.start();
    }
}
