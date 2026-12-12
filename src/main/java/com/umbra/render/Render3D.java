package com.umbra.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

/** Lines, boxes and labels in the world, relative to the camera. */
public final class Render3D {

    private Render3D() {
    }

    public static void begin(boolean throughWalls) {
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableAlpha();
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);
        if (throughWalls) GlStateManager.disableDepth();
        GL11.glLineWidth(2f);
    }

    public static void end() {
        GL11.glLineWidth(1f);
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.popMatrix();
    }

    /** Filled box + outline. Coordinates are already camera-relative. */
    public static void box(double x0, double y0, double z0, double x1, double y1, double z1, int fill, int line) {
        Tessellator t = Tessellator.getInstance();
        WorldRenderer w = t.getWorldRenderer();
        if ((fill >>> 24) != 0) {
            Draw.color(fill);
            w.begin(7, DefaultVertexFormats.POSITION);
            w.pos(x0, y0, z0).endVertex(); w.pos(x1, y0, z0).endVertex(); w.pos(x1, y0, z1).endVertex(); w.pos(x0, y0, z1).endVertex();
            w.pos(x0, y1, z0).endVertex(); w.pos(x0, y1, z1).endVertex(); w.pos(x1, y1, z1).endVertex(); w.pos(x1, y1, z0).endVertex();
            w.pos(x0, y0, z0).endVertex(); w.pos(x0, y1, z0).endVertex(); w.pos(x1, y1, z0).endVertex(); w.pos(x1, y0, z0).endVertex();
            w.pos(x0, y0, z1).endVertex(); w.pos(x1, y0, z1).endVertex(); w.pos(x1, y1, z1).endVertex(); w.pos(x0, y1, z1).endVertex();
            w.pos(x0, y0, z0).endVertex(); w.pos(x0, y0, z1).endVertex(); w.pos(x0, y1, z1).endVertex(); w.pos(x0, y1, z0).endVertex();
            w.pos(x1, y0, z0).endVertex(); w.pos(x1, y1, z0).endVertex(); w.pos(x1, y1, z1).endVertex(); w.pos(x1, y0, z1).endVertex();
            t.draw();
        }
        if ((line >>> 24) != 0) {
            Draw.color(line);
            w.begin(1, DefaultVertexFormats.POSITION);
            edge(w, x0, y0, z0, x1, y0, z0); edge(w, x1, y0, z0, x1, y0, z1); edge(w, x1, y0, z1, x0, y0, z1); edge(w, x0, y0, z1, x0, y0, z0);
            edge(w, x0, y1, z0, x1, y1, z0); edge(w, x1, y1, z0, x1, y1, z1); edge(w, x1, y1, z1, x0, y1, z1); edge(w, x0, y1, z1, x0, y1, z0);
            edge(w, x0, y0, z0, x0, y1, z0); edge(w, x1, y0, z0, x1, y1, z0); edge(w, x1, y0, z1, x1, y1, z1); edge(w, x0, y0, z1, x0, y1, z1);
            t.draw();
        }
    }

    private static void edge(WorldRenderer w, double ax, double ay, double az, double bx, double by, double bz) {
        w.pos(ax, ay, az).endVertex();
        w.pos(bx, by, bz).endVertex();
    }

    /** Starts a batch of coloured quads (mode 7) or lines (mode 1). */
    public static WorldRenderer batch(int mode) {
        WorldRenderer w = Tessellator.getInstance().getWorldRenderer();
        w.begin(mode, DefaultVertexFormats.POSITION_COLOR);
        return w;
    }

    public static void flush() {
        Tessellator.getInstance().draw();
    }

    private static void v(WorldRenderer w, double x, double y, double z, float r, float g, float b, float a) {
        w.pos(x, y, z).color(r, g, b, a).endVertex();
    }

    /** Adds the 6 faces of a box to a quad batch. */
    public static void faces(WorldRenderer w, double x0, double y0, double z0, double x1, double y1, double z1, int c) {
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f, a = (c >>> 24) / 255f;
        v(w, x0, y0, z0, r, g, b, a); v(w, x1, y0, z0, r, g, b, a); v(w, x1, y0, z1, r, g, b, a); v(w, x0, y0, z1, r, g, b, a);
        v(w, x0, y1, z0, r, g, b, a); v(w, x0, y1, z1, r, g, b, a); v(w, x1, y1, z1, r, g, b, a); v(w, x1, y1, z0, r, g, b, a);
        v(w, x0, y0, z0, r, g, b, a); v(w, x0, y1, z0, r, g, b, a); v(w, x1, y1, z0, r, g, b, a); v(w, x1, y0, z0, r, g, b, a);
        v(w, x0, y0, z1, r, g, b, a); v(w, x1, y0, z1, r, g, b, a); v(w, x1, y1, z1, r, g, b, a); v(w, x0, y1, z1, r, g, b, a);
        v(w, x0, y0, z0, r, g, b, a); v(w, x0, y0, z1, r, g, b, a); v(w, x0, y1, z1, r, g, b, a); v(w, x0, y1, z0, r, g, b, a);
        v(w, x1, y0, z0, r, g, b, a); v(w, x1, y1, z0, r, g, b, a); v(w, x1, y1, z1, r, g, b, a); v(w, x1, y0, z1, r, g, b, a);
    }

    /** Adds the 12 edges of a box to a line batch. */
    public static void edges(WorldRenderer w, double x0, double y0, double z0, double x1, double y1, double z1, int c) {
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f, a = (c >>> 24) / 255f;
        seg(w, x0, y0, z0, x1, y0, z0, r, g, b, a); seg(w, x1, y0, z0, x1, y0, z1, r, g, b, a);
        seg(w, x1, y0, z1, x0, y0, z1, r, g, b, a); seg(w, x0, y0, z1, x0, y0, z0, r, g, b, a);
        seg(w, x0, y1, z0, x1, y1, z0, r, g, b, a); seg(w, x1, y1, z0, x1, y1, z1, r, g, b, a);
        seg(w, x1, y1, z1, x0, y1, z1, r, g, b, a); seg(w, x0, y1, z1, x0, y1, z0, r, g, b, a);
        seg(w, x0, y0, z0, x0, y1, z0, r, g, b, a); seg(w, x1, y0, z0, x1, y1, z0, r, g, b, a);
        seg(w, x1, y0, z1, x1, y1, z1, r, g, b, a); seg(w, x0, y0, z1, x0, y1, z1, r, g, b, a);
    }

    private static void seg(WorldRenderer w, double ax, double ay, double az, double bx, double by, double bz, float r, float g, float b, float a) {
        v(w, ax, ay, az, r, g, b, a);
        v(w, bx, by, bz, r, g, b, a);
    }

    /** Adds one line to a line batch. */
    public static void line(WorldRenderer w, double x0, double y0, double z0, double x1, double y1, double z1, int c) {
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f, a = (c >>> 24) / 255f;
        v(w, x0, y0, z0, r, g, b, a);
        v(w, x1, y1, z1, r, g, b, a);
    }

    /** Connected line through camera-relative points (count points). */
    public static void strip(double[] xs, double[] ys, double[] zs, int count, double ox, double oy, double oz, int color) {
        if (count < 2) return;
        Draw.color(color);
        WorldRenderer w = Tessellator.getInstance().getWorldRenderer();
        w.begin(3, DefaultVertexFormats.POSITION);
        for (int i = 0; i < count; i++) w.pos(xs[i] - ox, ys[i] - oy, zs[i] - oz).endVertex();
        Tessellator.getInstance().draw();
    }

    /** Billboard text facing the camera, readable at any distance. */
    public static void label(String text, double x, double y, double z, int color) {
        Minecraft mc = Minecraft.getMinecraft();
        RenderManager rm = mc.getRenderManager();
        FontRenderer fr = mc.fontRendererObj;
        float dist = (float) Math.sqrt(x * x + y * y + z * z);
        float s = 0.025f * Math.max(1f, dist / 7f);
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, (float) z);
        GlStateManager.rotate(-rm.playerViewY, 0f, 1f, 0f);
        GlStateManager.rotate(mc.gameSettings.thirdPersonView == 2 ? -rm.playerViewX : rm.playerViewX, 1f, 0f, 0f);
        GlStateManager.scale(-s, -s, s);
        int w = fr.getStringWidth(text);
        Draw.rect(-w / 2f - 2, -2, w + 4, 11, 0x90000000);
        fr.drawString(text, -w / 2f, 0f, color, false);
        GlStateManager.disableTexture2D();
        GlStateManager.popMatrix();
    }
}
