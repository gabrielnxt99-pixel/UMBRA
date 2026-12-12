package com.umbra.cosmetics;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.umbra.Umbra;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Player skins: your own skins live in config/umbra/skins (PNG). Every skin is turned into a standard
 * 64x64 skin (old 64x32 and HD skins are converted). Skins of other players come from the UMBRA Online
 * server and are cached in config/umbra/skins/.cache.
 */
public final class SkinManager {

    /** Biggest PNG accepted for upload/download (a 64x64 skin is usually 1-6 KB). */
    public static final int MAX_BYTES = 16 * 1024;

    private final Map<String, Boolean> slim = new ConcurrentHashMap<>();
    private final Map<String, Local> local = new java.util.HashMap<>();
    private final Map<String, Remote> remote = new ConcurrentHashMap<>();
    private final ConcurrentLinkedQueue<Object[]> ready = new ConcurrentLinkedQueue<>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Umbra skins");
        t.setDaemon(true);
        return t;
    });
    private List<String> files;
    private String selected = "";
    private volatile String preview;
    private volatile int version;
    private volatile boolean picking;
    private volatile String message, picked;
    private String uploadKey;
    private String uploadData = "";
    private int counter;

    private static final class Local {
        long modified;
        ResourceLocation texture;
    }

    private static final class Remote {
        final String hash;
        final boolean slim;
        volatile ResourceLocation texture;

        Remote(String hash, boolean slim) {
            this.hash = hash;
            this.slim = slim;
        }
    }

    public File folder() {
        File f = new File(Umbra.configDir(), "skins");
        f.mkdirs();
        return f;
    }

    private File cacheFolder() {
        File f = new File(folder(), ".cache");
        f.mkdirs();
        return f;
    }

    private static boolean isPng(String name) {
        return name.toLowerCase().endsWith(".png");
    }

    // ------------------------------------------------------------------ your skins

    /** Skin files in the folder, sorted by name. */
    public List<String> files() {
        if (files == null) {
            List<String> list = new ArrayList<>();
            String[] names = folder().list();
            if (names != null) {
                Arrays.sort(names, String.CASE_INSENSITIVE_ORDER);
                for (String n : names) if (isPng(n) && new File(folder(), n).isFile()) list.add(n);
            }
            files = list;
        }
        return files;
    }

    /** File name of the skin you wear ("" = your normal Minecraft skin). */
    public String selectedId() {
        return selected;
    }

    public void select(String file) {
        selected = file == null ? "" : file;
        version++;
        Umbra.config().markDirty();
    }

    /** Skin shown on your own player while browsing the list (null = the one you wear). */
    public void setPreview(String file) {
        preview = file;
    }

    public boolean slim(String file) {
        Boolean b = slim.get(file);
        if (b != null) return b;
        boolean auto = detectSlim(new File(folder(), file));
        slim.put(file, auto);
        return auto;
    }

    public void setSlim(String file, boolean value) {
        slim.put(file, value);
        if (file.equals(selected)) version++;
        Umbra.config().markDirty();
    }

    /** Changes every time what others should see changes (skin or arms). */
    public int version() {
        return version;
    }

    /** Texture of one of your skin files (game thread). Null if the file can't be used. */
    public ResourceLocation texture(String file) {
        if (file == null || file.isEmpty()) return null;
        File f = new File(folder(), file);
        Local l = local.get(file);
        if (l != null && l.modified != f.lastModified()) {
            free(l.texture);
            l = null;
        }
        if (l == null) {
            l = new Local();
            l.modified = f.lastModified();
            try {
                BufferedImage img = normalize(ImageIO.read(f));
                if (img != null) l.texture = upload(img);
            } catch (Exception | OutOfMemoryError ignored) {
            }
            local.put(file, l);
        }
        return l.texture;
    }

    /** What your own player wears right now (preview while browsing, else the chosen skin). */
    public ResourceLocation selfTexture() {
        String f = preview != null ? preview : selected;
        return f.isEmpty() ? null : texture(f);
    }

    public boolean selfSlim() {
        String f = preview != null ? preview : selected;
        return !f.isEmpty() && slim(f);
    }

    /** Your chosen skin as a base64 64x64 PNG for UMBRA Online ("" = none). Safe from any thread. */
    public synchronized String uploadData() {
        String f = selected;
        if (f.isEmpty()) return "";
        File file = new File(folder(), f);
        String key = f + "|" + file.lastModified();
        if (!key.equals(uploadKey)) {
            uploadKey = key;
            uploadData = "";
            try {
                BufferedImage img = normalize(ImageIO.read(file));
                if (img != null) {
                    byte[] png = png(img);
                    if (png.length <= MAX_BYTES) uploadData = Base64.getEncoder().encodeToString(png);
                }
            } catch (Exception ignored) {
            }
        }
        return uploadData;
    }

    public boolean uploadSlim() {
        return !selected.isEmpty() && slim(selected);
    }

    // ------------------------------------------------------------------ adding skins

    public boolean picking() {
        return picking;
    }

    /** A short message for the screen (once), e.g. why a file was refused. */
    public String takeMessage() {
        String m = message;
        message = null;
        return m;
    }

    /** Opens the system file window; the chosen skin is copied to the folder and worn. */
    public void pick() {
        if (picking) return;
        picking = true;
        Thread t = new Thread(() -> {
            try {
                File f = Backgrounds.chooseFile("Choose a Minecraft skin (PNG)", "*.png", (d, n) -> isPng(n));
                if (f != null) picked = importSkin(f);
            } catch (IllegalArgumentException e) {
                message = e.getMessage();
            } catch (Throwable e) {
                message = "Couldn't open the file window. Use Open folder.";
            } finally {
                picking = false;
            }
        }, "Umbra skin chooser");
        t.setDaemon(true);
        t.start();
    }

    /** Checks the file and copies it into the folder as a standard 64x64 PNG. Returns its file name. */
    String importSkin(File src) throws Exception {
        BufferedImage img;
        try {
            img = ImageIO.read(src);
        } catch (Exception e) {
            img = null;
        }
        boolean wasSlim = img != null && detectSlim(img);
        BufferedImage skin = normalize(img);
        if (skin == null) throw new IllegalArgumentException("Not a skin: use a 64x64 or 64x32 PNG.");
        File dir = folder();
        String base = src.getName().replaceAll("\\.[^.]*$", "").replaceAll("[^A-Za-z0-9 _-]", "").trim();
        if (base.isEmpty()) base = "skin";
        File out = new File(dir, base + ".png");
        if (dir.getCanonicalFile().equals(src.getCanonicalFile().getParentFile())) out = src;
        else for (int i = 2; out.exists(); i++) out = new File(dir, base + "-" + i + ".png");
        if (out != src) Files.write(out.toPath(), png(skin));
        slim.put(out.getName(), wasSlim);
        return out.getName();
    }

    /** Game thread: applies a skin chosen in the file window, uploads finished downloads. */
    public void poll() {
        String p = picked;
        if (p != null) {
            picked = null;
            files = null;
            Local l = local.remove(p);
            if (l != null) free(l.texture);
            select(p);
            message = "Skin added and equipped.";
        }
        Object[] r;
        while ((r = ready.poll()) != null) {
            Remote rm = (Remote) r[0];
            rm.texture = upload((BufferedImage) r[1]);
        }
    }

    public void reload() {
        for (Local l : local.values()) free(l.texture);
        local.clear();
        files = null;
        version++;
    }

    // ------------------------------------------------------------------ other players (UMBRA Online)

    /**
     * Skin of another UMBRA player (any thread). hash = "" removes it. The PNG is downloaded from
     * baseUrl + hash once and kept in the cache folder.
     */
    public void setRemote(String name, String hash, boolean isSlim, String baseUrl) {
        String key = name.toLowerCase();
        if (hash == null || hash.isEmpty() || !hash.matches("[0-9a-f]{8,64}")) {
            remote.remove(key);
            return;
        }
        Remote old = remote.get(key);
        if (old != null && old.hash.equals(hash) && old.slim == isSlim) return;
        Remote r = new Remote(hash, isSlim);
        if (old != null && old.hash.equals(hash)) r.texture = old.texture;
        remote.put(key, r);
        if (r.texture == null) worker.execute(() -> download(r, baseUrl));
    }

    /** Forget every other player's skin (e.g. disconnected from UMBRA Online). */
    public void clearRemote() {
        remote.clear();
    }

    public ResourceLocation remoteTexture(String name) {
        if (name == null) return null;
        poll();
        Remote r = remote.get(name.toLowerCase());
        return r == null ? null : r.texture;
    }

    /** null = no UMBRA skin for this player. */
    public Boolean remoteSlim(String name) {
        Remote r = name == null ? null : remote.get(name.toLowerCase());
        return r == null || r.texture == null ? null : r.slim;
    }

    private void download(Remote r, String baseUrl) {
        try {
            File cached = new File(cacheFolder(), r.hash + ".png");
            byte[] data = null;
            if (cached.isFile()) data = Files.readAllBytes(cached.toPath());
            if (data == null) {
                HttpURLConnection c = (HttpURLConnection) new URL(baseUrl + r.hash).openConnection();
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                c.setRequestProperty("User-Agent", "UMBRA-Client");
                if (c.getResponseCode() != 200) throw new IllegalStateException("http " + c.getResponseCode());
                try (InputStream in = c.getInputStream()) {
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buf = new byte[4096];
                    for (int n; (n = in.read(buf)) > 0; ) {
                        out.write(buf, 0, n);
                        if (out.size() > MAX_BYTES) throw new IllegalStateException("too big");
                    }
                    data = out.toByteArray();
                }
                Files.write(cached.toPath(), data);
            }
            BufferedImage img = normalize(ImageIO.read(new java.io.ByteArrayInputStream(data)));
            if (img == null) throw new IllegalStateException("not a skin");
            ready.add(new Object[]{r, img});
        } catch (Throwable ignored) {
            // no skin for this player (offline server, bad file): the normal skin stays
        }
    }

    // ------------------------------------------------------------------ images

    /**
     * Any skin -> standard 64x64 ARGB: HD skins are scaled down, old 64x32 skins get their left arm and
     * leg copied like vanilla does, and the base layer is made opaque. Null if it isn't a skin.
     */
    public static BufferedImage normalize(BufferedImage src) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        if (w < 64 || w % 64 != 0 || (h != w && h != w / 2)) return null;
        int s = w / 64;
        boolean legacy = h == w / 2;
        BufferedImage in = new BufferedImage(64, legacy ? 32 : 64, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < in.getHeight(); y++)
            for (int x = 0; x < 64; x++) in.setRGB(x, y, src.getRGB(x * s, y * s));
        BufferedImage out = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(in, 0, 0, null);
        if (legacy) {
            g.drawImage(in, 24, 48, 20, 52, 4, 16, 8, 20, null);
            g.drawImage(in, 28, 48, 24, 52, 8, 16, 12, 20, null);
            g.drawImage(in, 20, 52, 16, 64, 8, 20, 12, 32, null);
            g.drawImage(in, 24, 52, 20, 64, 4, 20, 8, 32, null);
            g.drawImage(in, 28, 52, 24, 64, 0, 20, 4, 32, null);
            g.drawImage(in, 32, 52, 28, 64, 12, 20, 16, 32, null);
            g.drawImage(in, 40, 48, 36, 52, 44, 16, 48, 20, null);
            g.drawImage(in, 44, 48, 40, 52, 48, 16, 52, 20, null);
            g.drawImage(in, 36, 52, 32, 64, 48, 20, 52, 32, null);
            g.drawImage(in, 40, 52, 36, 64, 44, 20, 48, 32, null);
            g.drawImage(in, 44, 52, 40, 64, 40, 20, 44, 32, null);
            g.drawImage(in, 48, 52, 44, 64, 52, 20, 56, 32, null);
        }
        g.dispose();
        opaque(out, 0, 0, 32, 16);
        clearIfSolid(out, 32, 0, 64, 32);
        opaque(out, 0, 16, 64, 32);
        opaque(out, 16, 48, 48, 64);
        return out;
    }

    private static void opaque(BufferedImage img, int x0, int y0, int x1, int y1) {
        for (int y = y0; y < y1; y++) for (int x = x0; x < x1; x++) img.setRGB(x, y, img.getRGB(x, y) | 0xFF000000);
    }

    /** Old skins often fill the hat layer with a solid colour; vanilla treats that as "no hat". */
    private static void clearIfSolid(BufferedImage img, int x0, int y0, int x1, int y1) {
        for (int y = y0; y < y1; y++) for (int x = x0; x < x1; x++) if (img.getRGB(x, y) >>> 24 < 128) return;
        for (int y = y0; y < y1; y++) for (int x = x0; x < x1; x++) img.setRGB(x, y, img.getRGB(x, y) & 0xFFFFFF);
    }

    /** Slim ("Alex") skins leave the 2 columns at the back of the right arm empty. */
    static boolean detectSlim(BufferedImage img) {
        if (img == null || img.getHeight() != img.getWidth() || img.getWidth() < 64) return false;
        int s = img.getWidth() / 64;
        for (int y = 20; y < 32; y++)
            for (int x = 54; x < 56; x++) if (img.getRGB(x * s, y * s) >>> 24 != 0) return false;
        return true;
    }

    private static boolean detectSlim(File f) {
        try {
            return detectSlim(ImageIO.read(f));
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] png(BufferedImage img) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    private ResourceLocation upload(BufferedImage img) {
        return Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("umbra_skin_" + (counter++), new DynamicTexture(img));
    }

    private static void free(ResourceLocation r) {
        if (r != null) Minecraft.getMinecraft().getTextureManager().deleteTexture(r);
    }

    // ------------------------------------------------------------------ config

    public JsonObject save() {
        JsonObject o = new JsonObject();
        o.addProperty("selected", selected);
        JsonObject s = new JsonObject();
        for (Map.Entry<String, Boolean> e : slim.entrySet()) s.addProperty(e.getKey(), e.getValue());
        o.add("slim", s);
        return o;
    }

    public void load(JsonObject o) {
        if (o.has("selected")) selected = o.get("selected").getAsString();
        if (o.has("slim") && o.get("slim").isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("slim").entrySet()) slim.put(e.getKey(), e.getValue().getAsBoolean());
        }
        version++;
    }
}
