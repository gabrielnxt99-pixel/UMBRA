package com.umbra.cosmetics;

import com.umbra.Umbra;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Capes that only you see. Bundled capes plus any PNG in config/umbra/capes/.
 * A cape is a 2:1 image on the vanilla cape template (64x32, or any multiple for HD).
 */
public final class CapeManager {

    public static final class Cape {
        public final String id, name;
        ResourceLocation texture;

        Cape(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public ResourceLocation texture() {
            return texture;
        }
    }

    private final Minecraft mc = Minecraft.getMinecraft();
    private final List<Cape> capes = new ArrayList<>();
    private String selected = "";
    private boolean loaded;
    private Field capeField;
    private NetworkPlayerInfo lastInfo;
    private ResourceLocation original;
    private int counter;

    public File folder() {
        File f = new File(Umbra.configDir(), "capes");
        f.mkdirs();
        return f;
    }

    public List<Cape> capes() {
        if (!loaded) reload();
        return Collections.unmodifiableList(capes);
    }

    public String selectedId() {
        return selected;
    }

    public void select(String id) {
        selected = id == null ? "" : id;
        Umbra.config().markDirty();
    }

    /** Used by the config loader (does not mark the config dirty). */
    public void setSelectedQuietly(String id) {
        selected = id == null ? "" : id;
    }

    public Cape current() {
        if (selected.isEmpty()) return null;
        for (Cape c : capes()) if (c.id.equals(selected)) return c;
        return null;
    }

    /** (Re)loads bundled and custom capes. Must run on the game thread (uploads textures). */
    public void reload() {
        for (Cape c : capes) mc.getTextureManager().deleteTexture(c.texture);
        capes.clear();
        loaded = true;
        try (InputStream in = CapeManager.class.getResourceAsStream("/assets/umbra/capes/capes.txt")) {
            if (in != null) {
                BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                String line;
                while ((line = r.readLine()) != null) {
                    int eq = line.indexOf('=');
                    if (eq <= 0) continue;
                    String id = line.substring(0, eq).trim();
                    try (InputStream img = CapeManager.class.getResourceAsStream("/assets/umbra/capes/" + id + ".png")) {
                        if (img != null) add(new Cape(id, line.substring(eq + 1).trim()), ImageIO.read(img));
                    }
                }
            }
        } catch (Exception ignored) {
        }
        File[] files = folder().listFiles();
        if (files != null) {
            java.util.Arrays.sort(files);
            for (File f : files) {
                String n = f.getName();
                if (!n.toLowerCase().endsWith(".png")) continue;
                try {
                    String base = n.substring(0, n.length() - 4);
                    add(new Cape("custom:" + base, base), ImageIO.read(f));
                } catch (Exception ignored) {
                }
            }
        }
    }

    private void add(Cape cape, BufferedImage img) {
        if (img == null) return;
        int w = img.getWidth(), h = w / 2;
        if (w < 64 || img.getHeight() < h) return;
        BufferedImage tex = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB); // taller images: only the top 2:1 part is used
        tex.getGraphics().drawImage(img.getSubimage(0, 0, w, h), 0, 0, null);
        cape.texture = mc.getTextureManager().getDynamicTextureLocation("umbra_cape_" + (counter++), new DynamicTexture(tex));
        capes.add(cape);
    }

    /** Called every client tick: puts the chosen cape on your own player (only on your screen). */
    public void tick() {
        if (mc.thePlayer == null || mc.getNetHandler() == null) {
            lastInfo = null;
            return;
        }
        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        if (info == null) return;
        try {
            if (capeField == null) capeField = findCapeField();
            ResourceLocation now = (ResourceLocation) capeField.get(info);
            if (info != lastInfo) {
                lastInfo = info;
                original = isOurs(now) ? null : now;
            } else if (now != null && !isOurs(now)) {
                original = now; // the real (Mojang) cape finished loading
            }
            Cape c = current();
            capeField.set(info, c != null ? c.texture : original);
        } catch (Exception ignored) {
        }
    }

    private boolean isOurs(ResourceLocation r) {
        if (r == null) return false;
        for (Cape c : capes) if (r.equals(c.texture)) return true;
        return false;
    }

    private static Field findCapeField() throws NoSuchFieldException {
        for (String name : new String[]{"locationCape", "field_178862_f"}) {
            try {
                Field f = NetworkPlayerInfo.class.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException("locationCape");
    }
}
