package com.umbra.cosmetics;

import com.google.gson.JsonObject;
import com.umbra.Umbra;
import com.umbra.render.Draw;
import com.umbra.render.Tex;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Your own pictures behind the main menu and the server list. Pictures live in config/umbra/backgrounds/;
 * "Add picture" copies the chosen file there (shrunk to at most 2560x1440), the original is never touched.
 */
public final class Backgrounds {

    public enum Target {
        MAIN("main", "Main menu", "bg_main.jpg"),
        SERVERS("servers", "Servers", "bg_servers.jpg"),
        /** The survival inventory: the picture goes behind the slots (the client builds the texture). */
        INVENTORY("inventory", "Inventory", "bg_main.jpg");

        public final String id, title, fallback;
        String file = "";
        float dim;

        Target(String id, String title, String fallback) {
            this.id = id;
            this.title = title;
            this.fallback = fallback;
        }
    }

    private static final int MAX_W = 2560, MAX_H = 1440;
    public static final ResourceLocation INVENTORY_TEXTURE = new ResourceLocation("textures/gui/container/inventory.png");
    private static final String VANILLA_INVENTORY = "/assets/minecraft/textures/gui/container/inventory.png";
    /** The inventory texture is rebuilt at 4x the vanilla size, so the picture stays sharp. */
    private static final int INV_SCALE = 4;

    private final Map<String, Tex.Image> full = new HashMap<>();
    private final Map<String, Tex.Image> thumbs = new HashMap<>();
    private final Set<String> requested = new HashSet<>(), failed = new HashSet<>();
    private final ConcurrentLinkedQueue<Object[]> decoded = new ConcurrentLinkedQueue<>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Umbra backgrounds");
        t.setDaemon(true);
        return t;
    });
    private List<String> files;
    /** Pictures that come inside the client; copied once into the folder (so you can still delete them). */
    private static final int BUNDLE_VERSION = 1;
    private int bundled;
    private String inventoryApplied = "", inventoryWorking;
    private boolean inventoryCustom;
    private volatile Object[] inventoryResult;
    private Tex.Image vanillaInventory;
    private volatile boolean picking;
    private volatile String picked, pickError;
    private volatile Target pickTarget;

    public File folder() {
        File f = new File(Umbra.configDir(), "backgrounds");
        f.mkdirs();
        return f;
    }

    private static boolean isImage(String name) {
        String n = name.toLowerCase();
        return n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg");
    }

    /** Picture files in the folder, sorted by name. */
    public List<String> files() {
        if (files == null) {
            List<String> list = new ArrayList<>();
            String[] names = folder().list();
            if (names != null) {
                Arrays.sort(names, String.CASE_INSENSITIVE_ORDER);
                for (String n : names) if (isImage(n) && new File(folder(), n).isFile()) list.add(n);
            }
            files = list;
        }
        return files;
    }

    public String selected(Target t) {
        return t.file;
    }

    public float dim(Target t) {
        return t.dim;
    }

    public void select(Target t, String file) {
        t.file = file == null ? "" : file;
        Umbra.config().markDirty();
    }

    public void setDim(Target t, float dim) {
        t.dim = Math.max(0f, Math.min(0.8f, dim));
        Umbra.config().markDirty();
    }

    /** True when the target shows one of your pictures (not the client's own art). */
    public boolean custom(Target t) {
        return !t.file.isEmpty() && picture(t.file) != null;
    }

    /** Draws the background of a screen (scaled to cover), darkened by its dim value. */
    public void draw(Target t, float x, float y, float w, float h) {
        poll();
        Tex.Image img = t.file.isEmpty() ? null : picture(t.file);
        if (img != null) Draw.cover(img, x, y, w, h, 0xFFFFFFFF);
        else Draw.cover(t.fallback, x, y, w, h, 0xFFFFFFFF);
        if (t.dim > 0.005f) Draw.rect(x, y, w, h, Draw.alpha(0xFF000000, t.dim));
    }

    private Tex.Image picture(String file) {
        if (!full.containsKey(file)) {
            File f = new File(folder(), file);
            full.put(file, f.isFile() ? Tex.file(f, MAX_W, MAX_H) : null);
        }
        return full.get(file);
    }

    /** Small preview, loaded in the background; null while it is still loading. */
    public Tex.Image thumb(String file) {
        Tex.Image t = thumbs.get(file);
        if (t != null || !requested.add(file)) return t;
        File f = new File(folder(), file);
        worker.execute(() -> {
            BufferedImage small = null;
            try {
                BufferedImage src = ImageIO.read(f);
                if (src != null) small = Tex.cover(src, 320, 180);
            } catch (Throwable ignored) {
            }
            decoded.add(new Object[]{file, small});
        });
        return null;
    }

    public boolean unreadable(String file) {
        return failed.contains(file);
    }

    /** Uploads finished previews and applies a picture chosen in the file window. Game thread only. */
    public void poll() {
        if (bundled < BUNDLE_VERSION) installBundled();
        Object[] d;
        while ((d = decoded.poll()) != null) {
            if (d[1] != null) thumbs.put((String) d[0], Tex.upload((BufferedImage) d[1], true));
            else failed.add((String) d[0]);
        }
        pollInventory();
        String p = picked;
        if (p != null) {
            picked = null;
            files = null;
            Tex.free(full.remove(p));
            Tex.free(thumbs.remove(p));
            requested.remove(p);
            failed.remove(p);
            select(pickTarget, p);
        }
    }

    private void installBundled() {
        int from = bundled;
        bundled = BUNDLE_VERSION;
        try (InputStream list = Backgrounds.class.getResourceAsStream("/assets/umbra/backgrounds/list.txt")) {
            if (list == null) return;
            java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(list, "UTF-8"));
            for (String name; (name = r.readLine()) != null; ) {
                name = name.trim();
                File out = new File(folder(), name);
                if (name.isEmpty() || out.exists()) continue;
                try (InputStream in = Backgrounds.class.getResourceAsStream("/assets/umbra/backgrounds/" + name)) {
                    if (in != null) java.nio.file.Files.copy(in, out.toPath());
                }
            }
        } catch (Exception ignored) {
        }
        if (from < 1) { // first time: Manchester City on the menus, 777 on the inventory
            if (Target.MAIN.file.isEmpty()) {
                Target.MAIN.file = "Manchester City.jpg";
                Target.MAIN.dim = 0.2f;
            }
            if (Target.SERVERS.file.isEmpty()) {
                Target.SERVERS.file = "Maine Road.jpg";
                Target.SERVERS.dim = 0.35f;
            }
            if (Target.INVENTORY.file.isEmpty()) Target.INVENTORY.file = "777.jpg";
        }
        files = null;
        Umbra.config().markDirty();
    }

    /** Keeps the inventory texture in step with the chosen picture (built on the worker thread, applied here). */
    private void pollInventory() {
        Target t = Target.INVENTORY;
        String key = t.file + "|" + Math.round(t.dim * 100);
        Object[] r = inventoryResult;
        if (r != null) {
            inventoryResult = null;
            inventoryWorking = null;
            TextureManager tm = Minecraft.getMinecraft().getTextureManager();
            BufferedImage img = (BufferedImage) r[1];
            if (img != null) {
                tm.deleteTexture(INVENTORY_TEXTURE); // frees the texture it replaces
                tm.loadTexture(INVENTORY_TEXTURE, new DynamicTexture(img));
                inventoryCustom = true;
            } else if (inventoryCustom) {
                tm.deleteTexture(INVENTORY_TEXTURE); // the game loads the normal one again (from your resource pack)
                inventoryCustom = false;
            }
            inventoryApplied = (String) r[0];
        }
        if (inventoryWorking != null || key.equals(inventoryApplied)) return;
        inventoryWorking = key;
        File f = t.file.isEmpty() ? null : new File(folder(), t.file);
        float dim = t.dim;
        worker.execute(() -> {
            BufferedImage img = null;
            try {
                if (f != null && f.isFile()) img = composeInventory(ImageIO.read(f), dim);
            } catch (Throwable ignored) {
            }
            inventoryResult = new Object[]{key, img};
        });
    }

    /** The untouched vanilla inventory texture (for the "default" card). */
    public Tex.Image vanillaInventory() {
        if (vanillaInventory == null) {
            try (InputStream in = Backgrounds.class.getResourceAsStream(VANILLA_INVENTORY)) {
                if (in != null) vanillaInventory = Tex.upload(ImageIO.read(in), false);
            } catch (Exception ignored) {
            }
        }
        return vanillaInventory;
    }

    /**
     * Vanilla inventory texture with the picture behind it: the grey panel becomes the picture, slots and the player
     * box become darker see-through parts of it, borders and the rest of the texture stay as they are.
     */
    static BufferedImage composeInventory(BufferedImage photo, float dim) throws Exception {
        if (photo == null) return null;
        BufferedImage base;
        try (InputStream in = Backgrounds.class.getResourceAsStream(VANILLA_INVENTORY)) {
            base = ImageIO.read(in);
        }
        int s = INV_SCALE, size = base.getWidth() * s;
        BufferedImage pic = Tex.cover(photo, 176 * s, 166 * s);
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        float light = 1f - dim;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int bx = x / s, by = y / s, o = base.getRGB(bx, by);
                if (bx < 176 && by < 166 && o >>> 24 == 255) {
                    int rgb = o & 0xFFFFFF;
                    if (rgb == 0xC6C6C6) o = shade(pic.getRGB(x, y), light);
                    else if (rgb == 0x8B8B8B) o = shade(pic.getRGB(x, y), light * 0.55f);
                    else if (rgb == 0 && bx >= 26 && bx <= 77 && by >= 8 && by <= 77) o = shade(pic.getRGB(x, y), light * 0.4f);
                }
                out.setRGB(x, y, o);
            }
        }
        return out;
    }

    private static int shade(int rgb, float f) {
        int r = (int) ((rgb >> 16 & 255) * f), g = (int) ((rgb >> 8 & 255) * f), b = (int) ((rgb & 255) * f);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** Error message from the last file window, once. */
    public String takeError() {
        String e = pickError;
        pickError = null;
        return e;
    }

    public boolean picking() {
        return picking;
    }

    /** Opens the system file window (on its own thread, the game keeps running). */
    public void pick(Target t) {
        if (picking) return;
        picking = true;
        pickTarget = t;
        Thread th = new Thread(() -> {
            try {
                File chosen = choose();
                if (chosen != null) picked = importPicture(chosen);
            } catch (Throwable e) {
                pickError = e instanceof IllegalArgumentException ? e.getMessage() : "Couldn't open the file window. Use Open folder.";
            } finally {
                picking = false;
            }
        }, "Umbra picture chooser");
        th.setDaemon(true);
        th.start();
    }

    private static File choose() {
        return chooseFile("Choose a background picture", "*.jpg;*.jpeg;*.png", (dir, name) -> isImage(name));
    }

    /** The system file window (call from a background thread). Null if cancelled; throws if there is no window. */
    public static File chooseFile(String title, String pattern, java.io.FilenameFilter filter) {
        if (GraphicsEnvironment.isHeadless() || System.getProperty("os.name", "").toLowerCase().contains("mac")) {
            throw new IllegalStateException("no file window");
        }
        Frame owner = new Frame();
        try {
            owner.setUndecorated(true);
            owner.setAlwaysOnTop(true); // keeps the window above the game
            owner.setLocationRelativeTo(null);
            owner.setVisible(true);
            owner.toFront();
            FileDialog d = new FileDialog(owner, title, FileDialog.LOAD);
            d.setFile(pattern);
            d.setFilenameFilter(filter);
            d.setVisible(true);
            String name = d.getFile(), dir = d.getDirectory();
            d.dispose();
            return name == null || dir == null ? null : new File(dir, name);
        } finally {
            owner.dispose();
        }
    }

    /** Copies a picture into the folder as a JPG (shrunk to at most 2560x1440). Returns its file name. */
    private String importPicture(File src) throws Exception {
        File dir = folder();
        boolean inFolder = dir.getCanonicalFile().equals(src.getCanonicalFile().getParentFile());
        if (inFolder && isImage(src.getName())) return src.getName();
        BufferedImage img = ImageIO.read(src);
        if (img == null) throw new IllegalArgumentException("That file is not a JPG or PNG picture.");
        img = Tex.resize(img, img.getWidth(), img.getHeight()); // opaque RGB for JPG
        img = Tex.fit(img, MAX_W, MAX_H);
        String base = src.getName().replaceAll("\\.[^.]*$", "").replaceAll("[^A-Za-z0-9 _-]", "").trim();
        if (base.isEmpty()) base = "background";
        File out = new File(dir, base + ".jpg");
        for (int i = 2; out.exists(); i++) out = new File(dir, base + "-" + i + ".jpg");
        ImageWriter w = ImageIO.getImageWritersByFormatName("jpg").next();
        try (ImageOutputStream os = ImageIO.createImageOutputStream(out)) {
            w.setOutput(os);
            ImageWriteParam p = w.getDefaultWriteParam();
            p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            p.setCompressionQuality(0.92f);
            w.write(null, new IIOImage(img, null, null), p);
        } finally {
            w.dispose();
        }
        return out.getName();
    }

    /** Deletes a picture from the folder (screens using it go back to the client's art). */
    public void delete(String file) {
        for (Target t : Target.values()) if (t.file.equals(file)) select(t, "");
        Tex.free(full.remove(file));
        Tex.free(thumbs.remove(file));
        requested.remove(file);
        failed.remove(file);
        new File(folder(), file).delete();
        files = null;
    }

    /** Forgets everything loaded and scans the folder again. */
    public void reload() {
        for (Tex.Image i : full.values()) Tex.free(i);
        for (Tex.Image i : thumbs.values()) Tex.free(i);
        full.clear();
        thumbs.clear();
        requested.clear();
        failed.clear();
        files = null;
    }

    public JsonObject save() {
        JsonObject o = new JsonObject();
        for (Target t : Target.values()) {
            JsonObject e = new JsonObject();
            e.addProperty("file", t.file);
            e.addProperty("dim", t.dim);
            o.add(t.id, e);
        }
        o.addProperty("bundled", bundled);
        return o;
    }

    public void load(JsonObject o) {
        if (o.has("bundled")) bundled = o.get("bundled").getAsInt();
        for (Target t : Target.values()) {
            if (!o.has(t.id)) continue;
            JsonObject e = o.getAsJsonObject(t.id);
            if (e.has("file")) t.file = e.get("file").getAsString();
            if (e.has("dim")) t.dim = Math.max(0f, Math.min(0.8f, e.get("dim").getAsFloat()));
        }
    }
}
