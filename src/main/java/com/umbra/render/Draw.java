package com.umbra.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

/** 2D drawing in float coordinates: rects, gradients, textures, rounded panels (9-slice), icons. */
public final class Draw {

    private static final int QUADS = 7;
    private static final int SMOOTH = 7425;
    private static final int FLAT = 7424;

    private Draw() {
    }

    /** Call before a batch of UI drawing. */
    public static void begin() {
        // Each state is switched both ways so the real OpenGL state matches Minecraft's cache even when the cache is stale
        // (right after Forge's loading screen it is, and then only the first picture of the menu would show).
        GlStateManager.enableDepth();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(true);
        GlStateManager.depthMask(false);
        GlStateManager.enableCull();
        GlStateManager.disableCull();
        GlStateManager.enableLighting();
        GlStateManager.disableLighting();
        GlStateManager.disableTexture2D();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.disableAlpha();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    /** Call after a batch of UI drawing. */
    public static void end() {
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    public static void color(int argb) {
        argb = Tema.cor(argb);
        GlStateManager.color((argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
    }

    public static int alpha(int argb, float mul) {
        int a = Math.round((argb >>> 24) * Math.max(0f, Math.min(1f, mul)));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    public static int mix(int a, int b, float t) {
        if (t <= 0f) return a;
        if (t >= 1f) return b;
        int aa = a >>> 24, ar = a >> 16 & 255, ag = a >> 8 & 255, ab = a & 255;
        int ba = b >>> 24, br = b >> 16 & 255, bg = b >> 8 & 255, bb = b & 255;
        return (int) (aa + (ba - aa) * t) << 24 | (int) (ar + (br - ar) * t) << 16 | (int) (ag + (bg - ag) * t) << 8 | (int) (ab + (bb - ab) * t);
    }

    public static void rect(float x, float y, float w, float h, int argb) {
        GlStateManager.disableTexture2D();
        color(argb);
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(QUADS, DefaultVertexFormats.POSITION);
        wr.pos(x, y + h, 0).endVertex();
        wr.pos(x + w, y + h, 0).endVertex();
        wr.pos(x + w, y, 0).endVertex();
        wr.pos(x, y, 0).endVertex();
        Tessellator.getInstance().draw();
        GlStateManager.enableTexture2D();
    }

    public static void gradientV(float x, float y, float w, float h, int top, int bottom) {
        GlStateManager.disableTexture2D();
        GlStateManager.shadeModel(SMOOTH);
        GlStateManager.color(1f, 1f, 1f, 1f);
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(QUADS, DefaultVertexFormats.POSITION_COLOR);
        vc(wr, x, y + h, bottom);
        vc(wr, x + w, y + h, bottom);
        vc(wr, x + w, y, top);
        vc(wr, x, y, top);
        Tessellator.getInstance().draw();
        GlStateManager.shadeModel(FLAT);
        GlStateManager.enableTexture2D();
    }

    private static void vc(WorldRenderer wr, float x, float y, int c) {
        c = Tema.cor(c);
        wr.pos(x, y, 0).color((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, (c >>> 24) / 255f).endVertex();
    }

    /** Textured quad; texture must already be bound. */
    public static void tex(float x, float y, float w, float h, float u0, float v0, float u1, float v1) {
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(QUADS, DefaultVertexFormats.POSITION_TEX);
        wr.pos(x, y + h, 0).tex(u0, v1).endVertex();
        wr.pos(x + w, y + h, 0).tex(u1, v1).endVertex();
        wr.pos(x + w, y, 0).tex(u1, v0).endVertex();
        wr.pos(x, y, 0).tex(u0, v0).endVertex();
        Tessellator.getInstance().draw();
    }

    public static void image(String name, float x, float y, float w, float h, int argb) {
        Tex.get(name).bind();
        color(argb);
        tex(x, y, w, h, 0, 0, 1, 1);
    }

    /** Draws an image scaled to cover the area (cropping the overflow), like CSS background-size: cover. */
    public static void cover(String name, float x, float y, float w, float h, int argb) {
        cover(Tex.get(name), x, y, w, h, argb);
    }

    public static void cover(Tex.Image img, float x, float y, float w, float h, int argb) {
        img.bind();
        color(argb);
        float ia = img.width / (float) img.height, a = w / h;
        float u0 = 0, v0 = 0, u1 = 1, v1 = 1;
        if (a > ia) {
            float vh = ia / a;
            v0 = (1 - vh) / 2;
            v1 = v0 + vh;
        } else {
            float uw = a / ia;
            u0 = (1 - uw) / 2;
            u1 = u0 + uw;
        }
        tex(x, y, w, h, u0, v0, u1, v1);
    }

    /** Draws a region of an image (u/v in 0..1) scaled to cover the area. */
    public static void crop(String name, float x, float y, float w, float h, float cu, float cv, float cw, float ch, int argb) {
        Tex.Image img = Tex.get(name);
        img.bind();
        color(argb);
        float ia = cw * img.width / (ch * img.height), a = w / h;
        float u0 = cu, v0 = cv, u1 = cu + cw, v1 = cv + ch;
        if (a > ia) {
            float vh = ch * ia / a;
            v0 = cv + (ch - vh) / 2;
            v1 = v0 + vh;
        } else {
            float uw = cw * a / ia;
            u0 = cu + (cw - uw) / 2;
            u1 = u0 + uw;
        }
        tex(x, y, w, h, u0, v0, u1, v1);
    }

    public static void icon(String name, float x, float y, float size, int argb) {
        image("icon_" + name + ".png", x, y, size, size, argb);
    }

    public static void round(float x, float y, float w, float h, float r, int argb) {
        nine("round.png", x, y, w, h, r, 0.25f, argb);
    }

    public static void border(float x, float y, float w, float h, float r, int argb) {
        nine("round_border.png", x, y, w, h, r, 0.25f, argb);
    }

    public static void panel(float x, float y, float w, float h, float r, int fill, int line) {
        round(x, y, w, h, r, fill);
        border(x, y, w, h, r, line);
    }

    /** Soft glow around a rectangle. */
    public static void glow(float x, float y, float w, float h, float spread, int argb) {
        nine("glow.png", x - spread, y - spread, w + spread * 2, h + spread * 2, spread * 1.6f, 0.375f, argb);
    }

    public static void circle(float cx, float cy, float r, int argb) {
        image("circle.png", cx - r, cy - r, r * 2, r * 2, argb);
    }

    /** 9-slice: corner size c (screen units) maps to fraction cf of the texture. */
    private static void nine(String name, float x, float y, float w, float h, float c, float cf, int argb) {
        c = Math.min(c, Math.min(w, h) / 2f);
        Tex.get(name).bind();
        color(argb);
        float[] xs = {x, x + c, x + w - c, x + w};
        float[] ys = {y, y + c, y + h - c, y + h};
        float[] us = {0, cf, 1 - cf, 1};
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(QUADS, DefaultVertexFormats.POSITION_TEX);
        for (int j = 0; j < 3; j++) {
            for (int i = 0; i < 3; i++) {
                if (xs[i + 1] <= xs[i] || ys[j + 1] <= ys[j]) continue;
                wr.pos(xs[i], ys[j + 1], 0).tex(us[i], us[j + 1]).endVertex();
                wr.pos(xs[i + 1], ys[j + 1], 0).tex(us[i + 1], us[j + 1]).endVertex();
                wr.pos(xs[i + 1], ys[j], 0).tex(us[i + 1], us[j]).endVertex();
                wr.pos(xs[i], ys[j], 0).tex(us[i], us[j]).endVertex();
            }
        }
        Tessellator.getInstance().draw();
    }

    public static void gradientH(float x, float y, float w, float h, int left, int right) {
        GlStateManager.disableTexture2D();
        GlStateManager.shadeModel(SMOOTH);
        GlStateManager.color(1f, 1f, 1f, 1f);
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(QUADS, DefaultVertexFormats.POSITION_COLOR);
        vc(wr, x, y + h, left);
        vc(wr, x + w, y + h, right);
        vc(wr, x + w, y, right);
        vc(wr, x, y, left);
        Tessellator.getInstance().draw();
        GlStateManager.shadeModel(FLAT);
        GlStateManager.enableTexture2D();
    }

    /** losango (diamante) cheio */
    public static void losango(float cx, float cy, float r, int argb) {
        GlStateManager.disableTexture2D();
        color(argb);
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(QUADS, DefaultVertexFormats.POSITION);
        wr.pos(cx - r, cy, 0).endVertex();
        wr.pos(cx, cy + r, 0).endVertex();
        wr.pos(cx + r, cy, 0).endVertex();
        wr.pos(cx, cy - r, 0).endVertex();
        Tessellator.getInstance().draw();
        GlStateManager.enableTexture2D();
    }

    /** cantos em L (moldura dourada) */
    public static void cantos(float x, float y, float w, float h, float len, float esp, int argb) {
        len = Math.min(len, Math.min(w, h) / 3f);
        rect(x, y, len, esp, argb);
        rect(x, y, esp, len, argb);
        rect(x + w - len, y, len, esp, argb);
        rect(x + w - esp, y, esp, len, argb);
        rect(x, y + h - esp, len, esp, argb);
        rect(x, y + h - len, esp, len, argb);
        rect(x + w - len, y + h - esp, len, esp, argb);
        rect(x + w - esp, y + h - len, esp, len, argb);
        losango(x + esp / 2f, y + esp / 2f, esp * 1.6f, argb);
        losango(x + w - esp / 2f, y + esp / 2f, esp * 1.6f, argb);
        losango(x + esp / 2f, y + h - esp / 2f, esp * 1.6f, argb);
        losango(x + w - esp / 2f, y + h - esp / 2f, esp * 1.6f, argb);
    }

    /** linha que some nas pontas, com um losango no meio */
    public static void divisor(float x, float y, float w, int argb) {
        float m = x + w / 2f;
        gradientH(x, y, w / 2f - 7, 0.7f, alpha(argb, 0f), argb);
        gradientH(m + 7, y, w / 2f - 7, 0.7f, argb, alpha(argb, 0f));
        losango(m, y + 0.35f, 2.8f, argb);
        losango(m - 5f, y + 0.35f, 1.2f, argb);
        losango(m + 5f, y + 0.35f, 1.2f, argb);
    }

    /** brilho fino no topo de um painel (luz batendo na borda de cima) e um reflexo leve embaixo dele */
    public static void realce(float x, float y, float w, float r, int argb) {
        float a = x + r, b = x + w - r, m = (a + b) / 2f;
        if (b <= a) return;
        gradientH(a, y, m - a, 0.8f, alpha(argb, 0f), argb);
        gradientH(m, y, b - m, 0.8f, argb, alpha(argb, 0f));
        gradientV(a, y + 0.8f, b - a, 10f, alpha(argb, 0.12f), alpha(argb, 0f));
    }

    /** moldura completa dos paineis grandes: realce em cima e cantos dourados */
    public static void moldura(float x, float y, float w, float h, float r) {
        realce(x, y + 0.6f, w, r, 0xB0FFE6A0);
        cantos(x + 5, y + 5, w - 10, h - 10, 14, 1.2f, 0xA0F2C94C);
    }

    /** Pill toggle switch; t = 0 (off) .. 1 (on). */
    public static void toggle(float x, float y, float w, float h, float t) {
        round(x, y, w, h, h / 2, mix(0xFF36332E, Theme.ACCENT, t));
        float k = h - 4;
        circle(x + 2 + (w - k - 4) * t + k / 2, y + h / 2, k / 2, 0xFFFFFFFF);
    }

    public static void checkbox(float x, float y, float s, boolean on, boolean hover) {
        if (on) {
            round(x, y, s, s, 2.5f, Theme.ACCENT);
            icon("check", x + 1, y + 1, s - 2, 0xFFFFFFFF);
        } else {
            panel(x, y, s, s, 2.5f, 0x40000000, hover ? 0x90FFFFFF : 0x50FFFFFF);
        }
    }
}
