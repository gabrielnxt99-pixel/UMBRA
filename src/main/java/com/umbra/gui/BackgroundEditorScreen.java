package com.umbra.gui;

import com.umbra.Umbra;
import com.umbra.cosmetics.Backgrounds;
import com.umbra.render.Draw;
import com.umbra.render.Tex;
import com.umbra.render.Theme;
import com.umbra.render.UFont;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

/** Choose the picture behind the main menu and the server list. */
public final class BackgroundEditorScreen extends UScreen {

    private final GuiScreen parent;
    private Backgrounds.Target target;
    private final List<float[]> boxes = new ArrayList<>();
    private final List<Runnable> actions = new ArrayList<>();
    private boolean preview, draggingDim, wasPicking;
    private float dimX, dimW, scroll, scrollMax;
    private float clipTop = -1e9f, clipBottom = 1e9f;
    private String confirm, beforePick, status = "";
    private long confirmTime, statusTime;
    private int statusColor;

    // layout (recomputed every frame)
    private float px0, py0, pw, ph;

    public BackgroundEditorScreen(GuiScreen parent, Backgrounds.Target target) {
        this.parent = parent;
        this.target = target;
    }

    private void hit(float x, float y, float w, float h, Runnable r) {
        float top = Math.max(y, clipTop), bottom = Math.min(y + h, clipBottom);
        if (bottom <= top) return;
        boxes.add(new float[]{x, top, w, bottom - top});
        actions.add(r);
    }

    private void say(String text, boolean ok) {
        status = text;
        statusColor = ok ? Theme.GREEN : Theme.RED;
        statusTime = System.currentTimeMillis();
    }

    private void layout() {
        pw = Math.min(vw - 60, 760);
        ph = Math.min(vh - 60, 420);
        px0 = (vw - pw) / 2f;
        py0 = (vh - ph) / 2f;
    }

    @Override
    protected void render(float partial) {
        boxes.clear();
        actions.clear();
        layout();
        Backgrounds bg = Umbra.backgrounds();
        if (target == Backgrounds.Target.INVENTORY) {
            bg.poll();
            Draw.cover("bg_main.jpg", 0, 0, vw, vh, 0xFFFFFFFF);
            Draw.rect(0, 0, vw, vh, 0x99000000);
        } else {
            bg.draw(target, 0, 0, vw, vh);
        }
        String err = bg.takeError();
        if (err != null) say(err, false);
        if (wasPicking && !bg.picking() && err == null && !bg.selected(target).equals(beforePick)) say("Picture added.", true);
        wasPicking = bg.picking();

        if (preview) {
            if (target == Backgrounds.Target.INVENTORY) drawInventory((vw - 352) / 2f, (vh - 332) / 2f - 14, 352);
            else if (target == Backgrounds.Target.MAIN) Draw.image("logo.png", (vw - 400) / 2f, 70, 400, 120, 0xFFFFFFFF);
            else Draw.image("mp_title.png", (vw - 330) / 2f, 12, 330, 330 * 262f / 1000f, 0xFFFFFFFF);
            String t = "Preview  -  click anywhere to go back";
            float tw = UFont.MEDIUM.width(t, 9) + 32;
            Draw.panel((vw - tw) / 2f, vh - 52, tw, 26, 13, 0xD915130F, 0x40FFFFFF);
            UFont.MEDIUM.center(t, vw / 2f, vh - 43.5f, 9, Theme.TEXT);
            return;
        }

        Draw.glow(px0, py0, pw, ph, 18, 0x60000000);
        Draw.panel(px0, py0, pw, ph, 12, Theme.WINDOW, 0x55F2C94C);
        Draw.moldura(px0, py0, pw, ph, 12);
        UFont.SEMIBOLD.draw("Backgrounds", px0 + 24, py0 + 20, 15, Theme.TEXT);
        boolean showStatus = bg.picking() || !status.isEmpty() && System.currentTimeMillis() - statusTime < 4000;
        if (bg.picking()) UFont.REGULAR.draw("Choose a picture in the window that opened...", px0 + 24, py0 + 40, 8, 0xFFFFEEC8);
        else if (showStatus) UFont.REGULAR.draw(status, px0 + 24, py0 + 40, 8, statusColor);
        else UFont.REGULAR.draw("Pick the picture for each screen. Only you see it.", px0 + 24, py0 + 40, 8, Theme.MUTED);

        float bx = px0 + pw - 24 - 70;
        boolean dh = hover(bx, py0 + 20, 70, 24);
        Draw.round(bx, py0 + 20, 70, 24, 6, dh ? 0xFFFFD87D : Theme.ACCENT);
        UFont.SEMIBOLD.center("Done", bx + 35, py0 + 27.5f, 9, 0xFFFFFFFF);
        hit(bx, py0 + 20, 70, 24, this::close);
        button("Preview", "eye", bx - 8 - 88, py0 + 20, 88, 24, () -> preview = true);

        drawTabs();
        drawGrid(bg);
        drawBottom(bg);
    }

    private void drawTabs() {
        float x = px0 + 24, y = py0 + 60;
        Draw.panel(x - 3, y - 3, Backgrounds.Target.values().length * 112 + 6, 30, 15, 0x80181612, 0x1FFFFFFF);
        for (Backgrounds.Target t : Backgrounds.Target.values()) {
            boolean sel = t == target, h = hover(x, y, 112, 24);
            if (sel) Draw.panel(x, y, 112, 24, 12, 0xFF3A3324, 0x66FFD36C);
            else if (h) Draw.round(x, y, 112, 24, 12, 0x14FFFFFF);
            UFont.MEDIUM.center(t.title, x + 56, y + 7.5f, 9, sel ? Theme.TEXT : Theme.MUTED);
            hit(x, y, 112, 24, () -> {
                target = t;
                scroll = 0;
                confirm = null;
                clickSound();
            });
            x += 112;
        }
    }

    private void drawGrid(Backgrounds bg) {
        List<String> files = bg.files();
        boolean inv = target == Backgrounds.Target.INVENTORY;
        float gx = px0 + 24, gw = pw - 48 - (inv ? 214 : 0), top = py0 + 98, bottom = py0 + ph - 60, areaH = bottom - top;
        if (inv) {
            float iw = 196, ix = px0 + pw - 24 - iw;
            UFont.SEMIBOLD.spaced("PREVIEW", ix, top - 2, 7, 0.6f, Theme.MUTED);
            drawInventory(ix, top + 12, iw);
            UFont.REGULAR.draw("Square pictures fit best.", ix, top + 12 + iw * 166 / 176f + 8, 7.5f, Theme.DIM);
        }
        int cols = Math.max(2, (int) ((gw + 12) / (150 + 12)));
        float cardW = (gw - (cols - 1) * 12) / cols, imgH = cardW * 9 / 16f, cardH = imgH + 24;
        int total = files.size() + 1, rows = (total + cols - 1) / cols;
        scrollMax = Math.max(0, rows * (cardH + 12) - 12 - areaH);
        scroll = Math.max(0, Math.min(scroll, scrollMax));
        scissor(gx - 4, top - 4, gw + 8, areaH + 8);
        clipTop = top - 4;
        clipBottom = bottom + 4;
        String current = bg.selected(target);
        for (int i = 0; i < total; i++) {
            String file = i == 0 ? "" : files.get(i - 1);
            float x = gx + (i % cols) * (cardW + 12), y = top + (i / cols) * (cardH + 12) - scroll;
            if (y > bottom + 4 || y + cardH < top - 4) continue;
            boolean sel = file.equals(current), h = hover(x, y, cardW, cardH) && my >= top - 4 && my <= bottom + 4;
            Draw.panel(x, y, cardW, cardH, 7, h ? Theme.CARD_HOVER : Theme.CARD, sel ? 0xDDFFD87C : (h ? Theme.LINE_HOVER : Theme.LINE));
            float ix = x + 4, iy = y + 4, iw = cardW - 8, ih = imgH - 4;
            if (file.isEmpty() && inv) {
                Draw.rect(ix, iy, iw, ih, 0xFF181612);
                Tex.Image van = bg.vanillaInventory();
                if (van != null) {
                    float h2 = ih - 8, w2 = h2 * 176 / 166f;
                    van.bind();
                    Draw.color(0xFFFFFFFF);
                    Draw.tex(ix + (iw - w2) / 2, iy + 4, w2, h2, 0, 0, 176 / 256f, 166 / 256f);
                }
            } else if (file.isEmpty()) {
                Draw.cover(target.fallback, ix, iy, iw, ih, 0xFFFFFFFF);
            } else {
                Tex.Image th = bg.thumb(file);
                if (th != null) Draw.cover(th, ix, iy, iw, ih, 0xFFFFFFFF);
                else {
                    Draw.rect(ix, iy, iw, ih, 0xFF181612);
                    UFont.REGULAR.center(bg.unreadable(file) ? "Can't read this file" : "Loading...", x + cardW / 2, iy + ih / 2 - 4, 8, Theme.DIM);
                }
            }
            if (sel) {
                Draw.round(ix + 5, iy + 5, 16, 16, 8, Theme.ACCENT);
                Draw.icon("check", ix + 8, iy + 8, 10, 0xFFFFFFFF);
            }
            String name = file.isEmpty() ? (inv ? "Minecraft (default)" : "UMBRA (default)") : file.replaceAll("\\.[^.]*$", "");
            UFont.MEDIUM.draw(UFont.MEDIUM.trim(name, 8.5f, cardW - 16), x + 8, y + imgH + 7, 8.5f, sel ? 0xFFFFEEC8 : Theme.TEXT);
            hit(x, y, cardW, cardH, () -> {
                bg.select(target, file);
                confirm = null;
                clickSound();
            });
            if (!file.isEmpty() && (h || file.equals(confirm))) {
                boolean asking = file.equals(confirm) && System.currentTimeMillis() - confirmTime < 3000;
                float tx = ix + iw - 22, ty = iy + 4;
                boolean th = hover(tx, ty, 18, 18);
                Draw.round(tx, ty, 18, 18, 5, asking ? 0xFFD9455A : (th ? 0xE0302D25 : 0xB0181612));
                Draw.icon("trash", tx + 3.5f, ty + 3.5f, 11, asking || th ? 0xFFFFFFFF : 0xFFDCD8D0);
                if (asking) {
                    String q = "Click again to delete";
                    float qw = UFont.REGULAR.width(q, 7.5f) + 12;
                    Draw.panel(ix + iw - qw - 26, ty + 1, qw, 16, 5, 0xE0181612, 0x66D9455A);
                    UFont.REGULAR.center(q, ix + iw - qw / 2 - 26, ty + 5, 7.5f, Theme.TEXT);
                }
                hit(tx, ty, 18, 18, () -> {
                    clickSound();
                    if (asking) {
                        bg.delete(file);
                        confirm = null;
                        say("Picture deleted.", true);
                    } else {
                        confirm = file;
                        confirmTime = System.currentTimeMillis();
                    }
                });
            }
        }
        clipTop = -1e9f;
        clipBottom = 1e9f;
        endScissor();
        if (files.isEmpty()) {
            UFont.REGULAR.draw("No pictures yet. Click Add picture, or put .jpg / .png", gx + cardW + 16, top + 8, 8.5f, Theme.MUTED);
            UFont.REGULAR.draw("files in config/umbra/backgrounds and click Reload.", gx + cardW + 16, top + 22, 8.5f, Theme.MUTED);
        }
        if (scrollMax > 0) {
            float bar = areaH * areaH / (areaH + scrollMax);
            Draw.round(gx + gw + 6, top + (areaH - bar) * scroll / scrollMax, 2.5f, bar, 1.2f, 0x40FFFFFF);
        }
    }

    private void drawBottom(Backgrounds bg) {
        float y = py0 + ph - 44, x = px0 + 24;
        Draw.rect(px0 + 12, y - 10, pw - 24, 0.6f, 0x1AFFFFFF);
        boolean ah = hover(x, y, 124, 28) && !bg.picking();
        Draw.round(x, y, 124, 28, 7, bg.picking() ? 0xFF605335 : (ah ? 0xFFFFD87D : Theme.ACCENT));
        Draw.icon("plus", x + 12, y + 8, 12, 0xFFFFFFFF);
        UFont.SEMIBOLD.middle("Add picture", x + 30, y + 14, 9, 0xFFFFFFFF);
        hit(x, y, 124, 28, () -> {
            if (bg.picking()) return;
            clickSound();
            beforePick = bg.selected(target);
            bg.pick(target);
        });
        button("Open folder", "file", x + 132, y, 112, 28, () -> Sys.openURL(bg.folder().toURI().toString()));
        button("Reload", "refresh", x + 252, y, 92, 28, () -> {
            bg.reload();
            say("Pictures reloaded.", true);
        });

        float sw = Math.min(170, pw - 48 - 360 - 90), sx = px0 + pw - 24 - sw;
        if (sw < 60) return;
        float d = bg.dim(target);
        UFont.REGULAR.right("Darken", sx - 44, y + 9.5f, 8.5f, 0xFFE0DDD6);
        UFont.SEMIBOLD.right(Math.round(d * 100) + "%", sx - 12, y + 9.5f, 8.5f, 0xFFFFEEC8);
        float f = d / 0.8f, ty = y + 12;
        Draw.round(sx, ty, sw, 4, 2, 0xFF36332E);
        Draw.round(sx, ty, Math.max(4, sw * f), 4, 2, Theme.ACCENT);
        boolean h = draggingDim || hover(sx, ty - 6, sw, 16);
        Draw.circle(sx + sw * f, ty + 2, h ? 5.5f : 4.5f, 0xFFFFFFFF);
        hit(sx - 4, ty - 8, sw + 8, 20, () -> {
            draggingDim = true;
            dimX = sx;
            dimW = sw;
            drag(mx, my);
        });
    }

    /** The inventory as the game will draw it (your picture once it is built, or the normal one). */
    private void drawInventory(float x, float y, float w) {
        float h = w * 166 / 176f;
        Draw.glow(x, y, w, h, 10, 0x60000000);
        mc.getTextureManager().bindTexture(Backgrounds.INVENTORY_TEXTURE);
        Draw.color(0xFFFFFFFF);
        Draw.tex(x, y, w, h, 0, 0, 176 / 256f, 166 / 256f);
        UFont.REGULAR.draw("Crafting", x + 86 * w / 176f, y + 6 * w / 176f, 5.5f * w / 176f * 1.6f, 0xFF404040);
    }

    private void button(String label, String icon, float x, float y, float w, float h, Runnable action) {
        boolean hv = hover(x, y, w, h);
        Draw.panel(x, y, w, h, 7, hv ? 0xFF3A3528 : 0xFF2A261C, hv ? 0x99FFD87C : 0x33FFFFFF);
        float tw = UFont.MEDIUM.width(label, 8.5f) + 18, tx = x + (w - tw) / 2f;
        Draw.icon(icon, tx, y + h / 2 - 6, 12, 0xFFFFE7B0);
        UFont.MEDIUM.middle(label, tx + 18, y + h / 2, 8.5f, Theme.TEXT);
        hit(x, y, w, h, () -> {
            clickSound();
            action.run();
        });
    }

    private void close() {
        clickSound();
        mc.displayGuiScreen(parent);
    }

    @Override
    protected void click(float x, float y, int button) {
        if (preview) {
            preview = false;
            return;
        }
        if (button != 0) return;
        for (int i = boxes.size() - 1; i >= 0; i--) {
            float[] b = boxes.get(i);
            if (in(x, y, b[0], b[1], b[2], b[3])) {
                actions.get(i).run();
                return;
            }
        }
    }

    @Override
    protected void drag(float x, float y) {
        if (draggingDim) Umbra.backgrounds().setDim(target, 0.8f * Math.max(0f, Math.min(1f, (x - dimX) / dimW)));
    }

    @Override
    protected void release(float x, float y, int button) {
        draggingDim = false;
    }

    @Override
    protected void scroll(float x, float y, int dir) {
        scroll = Math.max(0, Math.min(scrollMax, scroll - dir * 30));
    }

    @Override
    protected void key(char c, int code) {
        if (code != Keyboard.KEY_ESCAPE) return;
        if (preview) preview = false;
        else close();
    }
}
