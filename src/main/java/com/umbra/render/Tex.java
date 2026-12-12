package com.umbra.render;

import com.umbra.Umbra;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Loads the client's images with smooth filtering. A file in config/umbra/ overrides the bundled one. */
public final class Tex {

    public static final class Image {
        public final int id, width, height;

        Image(int id, int width, int height) {
            this.id = id;
            this.width = width;
            this.height = height;
        }

        public void bind() {
            GlStateManager.bindTexture(id);
        }
    }

    private static final Map<String, Image> CACHE = new HashMap<>();
    private static final Image MISSING = new Image(0, 1, 1);

    private Tex() {
    }

    public static Image get(String name) {
        Image img = CACHE.get(name);
        if (img == null) {
            img = load(name);
            CACHE.put(name, img);
        }
        return img;
    }

    public static Image upload(BufferedImage image, boolean smooth) {
        int id = GL11.glGenTextures();
        TextureUtil.uploadTextureImageAllocate(id, image, smooth, true);
        return new Image(id, image.getWidth(), image.getHeight());
    }

    /** Reads a picture file, shrinks it to fit maxW x maxH and uploads it. Null if it can't be read. */
    public static Image file(File f, int maxW, int maxH) {
        try {
            BufferedImage img = ImageIO.read(f);
            return img == null ? null : upload(fit(img, maxW, maxH), true);
        } catch (Exception | OutOfMemoryError e) {
            return null;
        }
    }

    public static void free(Image img) {
        if (img != null && img.id != 0) GlStateManager.deleteTexture(img.id);
    }

    /** Shrinks (never enlarges) to fit inside maxW x maxH, keeping the aspect ratio. */
    public static BufferedImage fit(BufferedImage src, int maxW, int maxH) {
        float s = Math.min(maxW / (float) src.getWidth(), maxH / (float) src.getHeight());
        if (s >= 1f) return src;
        return resize(src, Math.max(1, Math.round(src.getWidth() * s)), Math.max(1, Math.round(src.getHeight() * s)));
    }

    /** Centre crop to the w:h aspect, then resize to exactly w x h. */
    public static BufferedImage cover(BufferedImage src, int w, int h) {
        int cw = src.getWidth(), ch = src.getHeight();
        if (cw * h > ch * w) cw = Math.max(1, ch * w / h);
        else ch = Math.max(1, cw * h / w);
        return resize(src.getSubimage((src.getWidth() - cw) / 2, (src.getHeight() - ch) / 2, cw, ch), w, h);
    }

    /** Smooth resize to an opaque RGB image (halves step by step when shrinking a lot, for quality). */
    public static BufferedImage resize(BufferedImage src, int w, int h) {
        BufferedImage cur = src;
        int cw = src.getWidth(), ch = src.getHeight();
        do {
            cw = cw / 2 >= w ? cw / 2 : w;
            ch = ch / 2 >= h ? ch / 2 : h;
            BufferedImage next = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = next.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(cur, 0, 0, cw, ch, null);
            g.dispose();
            cur = next;
        } while (cw != w || ch != h);
        return cur;
    }

    private static Image load(String name) {
        try {
            BufferedImage image = null;
            File custom = new File(Umbra.configDir(), name);
            if (custom.isFile()) {
                image = ImageIO.read(custom);
            }
            if (image == null) {
                try (InputStream in = Tex.class.getResourceAsStream("/assets/umbra/textures/" + name)) {
                    if (in != null) {
                        image = ImageIO.read(in);
                    }
                }
            }
            return image == null ? MISSING : upload(image, true);
        } catch (Exception e) {
            return MISSING;
        }
    }
}
