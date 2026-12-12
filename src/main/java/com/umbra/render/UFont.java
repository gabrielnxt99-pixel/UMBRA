package com.umbra.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;

/** Smooth TrueType text for the menus (glyph atlas generated once from the bundled DM Sans). */
public final class UFont {

    public static final UFont REGULAR = new UFont("dmsans-regular.ttf");
    public static final UFont MEDIUM = new UFont("dmsans-medium.ttf");
    public static final UFont SEMIBOLD = new UFont("dmsans-semibold.ttf");

    private static final float BASE = 32f;
    private static final int PAD = 3;
    private static final int FIRST = 32, LAST = 255;

    private final String file;
    private Tex.Image atlas;
    private final float[] u0 = new float[LAST + 1], v0 = new float[LAST + 1], u1 = new float[LAST + 1], v1 = new float[LAST + 1];
    private final float[] cellW = new float[LAST + 1], advance = new float[LAST + 1];
    private float cellH, lineH;

    private UFont(String file) {
        this.file = file;
    }

    private void build() {
        Font font;
        try (InputStream in = UFont.class.getResourceAsStream("/assets/umbra/fonts/" + file)) {
            font = Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(BASE);
        } catch (Exception e) {
            font = new Font("SansSerif", Font.PLAIN, (int) BASE);
        }
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pg = probe.createGraphics();
        pg.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        FontMetrics fm = pg.getFontMetrics(font);
        pg.dispose();

        int h = fm.getAscent() + fm.getDescent() + PAD * 2;
        int size = 512;
        while (!fits(fm, size, h)) size *= 2;

        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setFont(font);
        g.setColor(Color.WHITE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        int x = 0, y = 0;
        for (int c = FIRST; c <= LAST; c++) {
            if (c >= 127 && c < 160) continue;
            float adv = (float) font.getStringBounds(String.valueOf((char) c), g.getFontRenderContext()).getWidth();
            int w = (int) Math.ceil(adv) + PAD * 2 + 2;
            if (x + w > size) {
                x = 0;
                y += h;
            }
            g.drawString(String.valueOf((char) c), x + PAD, y + PAD + fm.getAscent());
            u0[c] = x / (float) size;
            v0[c] = y / (float) size;
            u1[c] = (x + w) / (float) size;
            v1[c] = (y + h) / (float) size;
            cellW[c] = w;
            advance[c] = adv;
            x += w;
        }
        g.dispose();
        cellH = h;
        lineH = fm.getAscent() + fm.getDescent();
        atlas = Tex.upload(img, true);
    }

    private static boolean fits(FontMetrics fm, int size, int h) {
        int x = 0, y = 0;
        for (int c = FIRST; c <= LAST; c++) {
            if (c >= 127 && c < 160) continue;
            int w = fm.charWidth(c) + PAD * 2 + 4;
            if (x + w > size) {
                x = 0;
                y += h;
            }
            x += w;
        }
        return y + h <= size;
    }

    private static int idx(char c) {
        return c >= FIRST && c <= LAST && (c < 127 || c >= 160) ? c : '?';
    }

    public float width(String s, float size) {
        if (atlas == null) build();
        float w = 0;
        for (int i = 0; i < s.length(); i++) w += advance[idx(s.charAt(i))];
        return w * size / BASE;
    }

    /** Height of a line of text at this size (ascent + descent). */
    public float height(float size) {
        if (atlas == null) build();
        return lineH * size / BASE;
    }

    /** Draws text with its top at y. */
    public float draw(String s, float x, float y, float size, int argb) {
        if (atlas == null) build();
        float k = size / BASE;
        atlas.bind();
        Draw.color(argb);
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(7, DefaultVertexFormats.POSITION_TEX);
        float px = x - PAD * k, py = y - PAD * k, ch = cellH * k;
        for (int i = 0; i < s.length(); i++) {
            int c = idx(s.charAt(i));
            float cw = cellW[c] * k;
            wr.pos(px, py + ch, 0).tex(u0[c], v1[c]).endVertex();
            wr.pos(px + cw, py + ch, 0).tex(u1[c], v1[c]).endVertex();
            wr.pos(px + cw, py, 0).tex(u1[c], v0[c]).endVertex();
            wr.pos(px, py, 0).tex(u0[c], v0[c]).endVertex();
            px += advance[c] * k;
        }
        Tessellator.getInstance().draw();
        GlStateManager.color(1f, 1f, 1f, 1f);
        return px + PAD * k - x;
    }

    public void center(String s, float cx, float y, float size, int argb) {
        draw(s, cx - width(s, size) / 2f, y, size, argb);
    }

    public void right(String s, float rx, float y, float size, int argb) {
        draw(s, rx - width(s, size), y, size, argb);
    }

    /** Draws text vertically centered on cy. */
    public void middle(String s, float x, float cy, float size, int argb) {
        draw(s, x, cy - height(size) / 2f, size, argb);
    }

    /** Draws with extra spacing between letters (for small caps labels). */
    public void spaced(String s, float x, float y, float size, float spacing, int argb) {
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            x += draw(ch, x, y, size, argb) + spacing;
        }
    }

    private static final int[] MC = {0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};

    /** Width of text that may contain Minecraft colour codes. */
    public float widthMC(String s, float size) {
        if (atlas == null) build();
        float w = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\u00a7') {
                i++;
                continue;
            }
            w += advance[idx(c)];
        }
        return w * size / BASE;
    }

    /** Draws text honouring Minecraft colour codes (formats like bold are ignored). */
    public void drawMC(String s, float x, float y, float size, int argb) {
        int alpha = argb & 0xFF000000, color = argb;
        int start = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) != '\u00a7' || i + 1 >= s.length()) continue;
            if (i > start) x += draw(s.substring(start, i), x, y, size, color);
            int code = "0123456789abcdef".indexOf(Character.toLowerCase(s.charAt(i + 1)));
            if (code >= 0) color = alpha | MC[code];
            else if (Character.toLowerCase(s.charAt(i + 1)) == 'r') color = argb;
            i++;
            start = i + 1;
        }
        if (start < s.length()) draw(s.substring(start), x, y, size, color);
    }

    public String trim(String s, float size, float maxW) {
        if (width(s, size) <= maxW) return s;
        String dots = "...";
        float dw = width(dots, size);
        int end = s.length();
        while (end > 0 && width(s.substring(0, end), size) + dw > maxW) end--;
        return s.substring(0, end) + dots;
    }
}
