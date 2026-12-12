package com.umbra.gui;

import com.umbra.Umbra;
import com.umbra.module.Slider;
import com.umbra.module.impl.CrosshairModule;
import com.umbra.render.Draw;
import com.umbra.render.Theme;
import com.umbra.render.UFont;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

/** Paint your own crosshair on a 15x15 grid: left click paints, right click erases. */
public final class CrosshairEditorScreen extends UScreen {

    private static final int N = CrosshairModule.N;
    private static final int[] SWATCHES = {0xFFFFFF, 0xFF4D4D, 0x4DFF88, 0x3FD7FF, 0xFFE14D, 0xFF7AD9, 0x9A8CFF, 0xFF9A3C, 0x000000};
    private static boolean mirror = true;

    private final GuiScreen parent;
    private final CrosshairModule ch = Umbra.modules().crosshair;
    private final List<float[]> hitBoxes = new ArrayList<>();
    private final List<Runnable> hitActions = new ArrayList<>();
    private int paint = -1; // 1 = painting, 0 = erasing
    private Slider dragging;
    private float dragX, dragW;

    // layout (recomputed every frame)
    private float px0, py0, pw, ph, gx, gy, cell, rx, rw;

    public CrosshairEditorScreen(GuiScreen parent) {
        this.parent = parent;
    }

    private void hit(float x, float y, float w, float h, Runnable r) {
        hitBoxes.add(new float[]{x, y, w, h});
        hitActions.add(r);
    }

    private void layout() {
        pw = Math.min(vw - 40, 640);
        ph = Math.min(vh - 40, 420);
        px0 = (vw - pw) / 2f;
        py0 = (vh - ph) / 2f;
        cell = Math.min(18, (ph - 100) / N);
        gx = px0 + 24;
        gy = py0 + 70;
        rx = gx + cell * N + 30;
        rw = px0 + pw - 24 - rx;
    }

    @Override
    protected void render(float partial) {
        hitBoxes.clear();
        hitActions.clear();
        layout();
        if (mc.theWorld == null) Draw.cover("bg_main.jpg", 0, 0, vw, vh, 0xFFFFFFFF);
        Draw.rect(0, 0, vw, vh, 0x99000000);
        Draw.glow(px0, py0, pw, ph, 18, 0x50000000);
        Draw.panel(px0, py0, pw, ph, 12, Theme.WINDOW, 0x55F2C94C);
        Draw.moldura(px0, py0, pw, ph, 12);

        UFont.SEMIBOLD.draw("Crosshair Editor", px0 + 24, py0 + 20, 15, Theme.TEXT);
        UFont.REGULAR.draw("Left click paints, right click erases. Drag to paint faster.", px0 + 24, py0 + 40, 8, Theme.MUTED);
        float bx = px0 + pw - 24 - 70;
        boolean dh = hover(bx, py0 + 20, 70, 24);
        Draw.round(bx, py0 + 20, 70, 24, 6, dh ? 0xFFFFD87D : Theme.ACCENT);
        UFont.SEMIBOLD.center("Done", bx + 35, py0 + 27.5f, 9, 0xFFFFFFFF);
        hit(bx, py0 + 20, 70, 24, this::close);
        if (!ch.enabled()) {
            float tx = bx - 8 - 76;
            boolean th = hover(tx, py0 + 20, 76, 24);
            Draw.panel(tx, py0 + 20, 76, 24, 6, th ? 0xFF3A3528 : 0xFF2A261C, th ? 0x99FFD87C : 0x33FFFFFF);
            UFont.MEDIUM.center("Turn on", tx + 38, py0 + 27.5f, 8.5f, Theme.TEXT);
            hit(tx, py0 + 20, 76, 24, () -> {
                ch.setEnabled(true);
                clickSound();
            });
            UFont.REGULAR.right("The Crosshair module is off.", tx - 10, py0 + 28, 8, Theme.MUTED);
        }

        drawGrid();
        drawSide();
    }

    private void drawGrid() {
        float size = cell * N;
        Draw.panel(gx - 6, gy - 6, size + 12, size + 12, 7, 0xFF12110D, 0x26FFFFFF);
        int color = 0xFF000000 | ch.baseColor();
        int hx = -1, hy = -1;
        if (hover(gx, gy, size, size)) {
            hx = (int) ((mx - gx) / cell);
            hy = (int) ((my - gy) / cell);
        }
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                float cx = gx + x * cell, cy = gy + y * cell;
                int c = ch.get(x, y) ? color : ((x + y) % 2 == 0 ? 0xFF27241F : 0xFF1F1D18);
                if (!ch.get(x, y) && (x == CrosshairModule.C || y == CrosshairModule.C)) c = 0xFF383326;
                Draw.rect(cx + 0.5f, cy + 0.5f, cell - 1, cell - 1, c);
                if (ch.get(x, y) && (color & 0xFFFFFF) == 0) Draw.border(cx + 0.5f, cy + 0.5f, cell - 1, cell - 1, 1, 0x55FFFFFF);
            }
        }
        if (hx >= 0 && hx < N && hy >= 0 && hy < N) {
            Draw.border(gx + hx * cell, gy + hy * cell, cell, cell, 2, 0xCCFFD87C);
            if (mirror) {
                Draw.border(gx + (N - 1 - hx) * cell, gy + hy * cell, cell, cell, 2, 0x55FFD87C);
                Draw.border(gx + hx * cell, gy + (N - 1 - hy) * cell, cell, cell, 2, 0x55FFD87C);
                Draw.border(gx + (N - 1 - hx) * cell, gy + (N - 1 - hy) * cell, cell, cell, 2, 0x55FFD87C);
            }
        }
        float by = gy + size + 14;
        check("Mirror painting (draws all 4 sides)", mirror, gx, by, size, () -> mirror = !mirror);
    }

    private void drawSide() {
        float y = gy - 6;
        UFont.SEMIBOLD.spaced("PREVIEW", rx, y, 7, 0.6f, Theme.MUTED);
        y += 13;
        float bh = 96;
        Draw.crop("bg_main.jpg", rx, y, rw, bh, 0.30f, 0.35f, 0.40f, 0.40f, 0xFFFFFFFF);
        Draw.border(rx, y, rw, bh, 6, 0x33FFFFFF);
        drawPreview(rx + rw / 2f, y + bh / 2f);
        UFont.REGULAR.right("Real size", rx + rw - 8, y + bh - 14, 7, 0xAAFFFFFF);
        y += bh + 12;

        UFont.SEMIBOLD.spaced("PRESETS", rx, y, 7, 0.6f, Theme.MUTED);
        y += 13;
        float bw = (rw - 3 * 6) / 4f;
        for (int i = 0; i < CrosshairModule.PRESETS.length; i++) {
            float x = rx + (i % 4) * (bw + 6), yy = y + (i / 4) * 26;
            boolean h = hover(x, yy, bw, 20);
            Draw.panel(x, yy, bw, 20, 5, h ? 0xFF3A3528 : 0xFF2A261C, h ? 0x99FFD87C : 0x33FFFFFF);
            UFont.MEDIUM.center(CrosshairModule.PRESETS[i], x + bw / 2, yy + 5.5f, 8, Theme.TEXT);
            final String name = CrosshairModule.PRESETS[i];
            hit(x, yy, bw, 20, () -> {
                ch.preset(name);
                Umbra.config().markDirty();
                clickSound();
            });
        }
        y += 52 + 6;

        UFont.SEMIBOLD.spaced("COLOR", rx, y, 7, 0.6f, Theme.MUTED);
        y += 13;
        int rgb = ch.baseColor() & 0xFFFFFF;
        for (int i = 0; i < SWATCHES.length; i++) {
            float x = rx + i * 22, s = 16;
            boolean sel = rgb == SWATCHES[i], h = hover(x, y, s, s);
            if (sel || h) Draw.border(x - 2.5f, y - 2.5f, s + 5, s + 5, 5, sel ? 0xFFFFE7B0 : 0x66FFFFFF);
            Draw.round(x, y, s, s, 4, 0xFF000000 | SWATCHES[i]);
            if (SWATCHES[i] == 0) Draw.border(x, y, s, s, 4, 0x55FFFFFF);
            final int c = SWATCHES[i];
            hit(x - 2, y - 2, s + 4, s + 4, () -> {
                CrosshairModule.RED.set(c >> 16 & 255);
                CrosshairModule.GREEN.set(c >> 8 & 255);
                CrosshairModule.BLUE.set(c & 255);
                Umbra.config().markDirty();
                clickSound();
            });
        }
        y += 26;
        y = slider(CrosshairModule.SIZE, rx, y, rw);
        y = slider(CrosshairModule.OPACITY, rx, y, rw);
        check(CrosshairModule.OUTLINE.name, CrosshairModule.OUTLINE.value, rx, y + 2, rw, () -> {
            CrosshairModule.OUTLINE.value = !CrosshairModule.OUTLINE.value;
            Umbra.config().markDirty();
        });
        UFont.REGULAR.draw("Custom RGB and more options: module settings.", rx, y + 24, 7.5f, Theme.DIM);
    }

    /** The crosshair at the exact size it has in game. */
    private void drawPreview(float cx, float cy) {
        int sf = new ScaledResolution(mc).getScaleFactor();
        float px = CrosshairModule.cellPixels(sf) / k;
        float left = cx - px * N / 2f, top = cy - px * N / 2f;
        int color = ch.baseColor();
        if (CrosshairModule.OUTLINE.value) {
            float o = Math.max(1, CrosshairModule.cellPixels(sf) / 2) / k;
            for (int y = 0; y < N; y++)
                for (int x = 0; x < N; x++)
                    if (ch.get(x, y)) Draw.rect(left + x * px - o, top + y * px - o, px + o * 2, px + o * 2, color & 0xFF000000);
        }
        for (int y = 0; y < N; y++)
            for (int x = 0; x < N; x++)
                if (ch.get(x, y)) Draw.rect(left + x * px, top + y * px, px, px, color);
    }

    private void check(String label, boolean on, float x, float y, float w, Runnable toggle) {
        boolean h = hover(x, y, w, 16);
        Draw.checkbox(x, y + 3, 10, on, h);
        UFont.REGULAR.middle(label, x + 17, y + 8, 8.5f, h ? Theme.TEXT : 0xFFE0DDD6);
        hit(x, y, w, 16, () -> {
            toggle.run();
            clickSound();
        });
    }

    private float slider(Slider s, float x, float y, float w) {
        UFont.REGULAR.draw(s.name, x, y + 2, 8.5f, 0xFFE0DDD6);
        UFont.SEMIBOLD.right(s == CrosshairModule.SIZE ? s.text() + "x" : s.text(), x + w, y + 2, 8.5f, 0xFFFFEEC8);
        float ty = y + 17, f = s.fraction();
        Draw.round(x, ty, w, 4, 2, 0xFF36332E);
        Draw.round(x, ty, Math.max(4, w * f), 4, 2, Theme.ACCENT);
        boolean h = dragging == s || hover(x, ty - 5, w, 14);
        Draw.circle(x + w * f, ty + 2, h ? 5.5f : 4.5f, 0xFFFFFFFF);
        hit(x - 4, ty - 6, w + 8, 16, () -> {
            dragging = s;
            dragX = x;
            dragW = w;
            drag(mx, my);
        });
        return y + 28;
    }

    private void paintAt(float x, float y) {
        if (paint < 0) return;
        int cx = (int) Math.floor((x - gx) / cell), cy = (int) Math.floor((y - gy) / cell);
        if (cx < 0 || cy < 0 || cx >= N || cy >= N) return;
        boolean on = paint == 1;
        ch.set(cx, cy, on);
        if (mirror) {
            ch.set(N - 1 - cx, cy, on);
            ch.set(cx, N - 1 - cy, on);
            ch.set(N - 1 - cx, N - 1 - cy, on);
        }
        Umbra.config().markDirty();
    }

    private void close() {
        clickSound();
        mc.displayGuiScreen(parent);
    }

    @Override
    protected void click(float x, float y, int button) {
        layout();
        if (in(x, y, gx, gy, cell * N, cell * N) && (button == 0 || button == 1)) {
            paint = button == 0 ? 1 : 0;
            paintAt(x, y);
            return;
        }
        if (button != 0) return;
        for (int i = hitBoxes.size() - 1; i >= 0; i--) {
            float[] b = hitBoxes.get(i);
            if (in(x, y, b[0], b[1], b[2], b[3])) {
                hitActions.get(i).run();
                return;
            }
        }
    }

    @Override
    protected void drag(float x, float y) {
        if (dragging != null) {
            dragging.set(dragging.min + (dragging.max - dragging.min) * Math.max(0f, Math.min(1f, (x - dragX) / dragW)));
            Umbra.config().markDirty();
        } else {
            paintAt(x, y);
        }
    }

    @Override
    protected void release(float x, float y, int button) {
        paint = -1;
        dragging = null;
    }

    @Override
    protected void key(char c, int code) {
        if (code == Keyboard.KEY_ESCAPE) close();
    }
}
