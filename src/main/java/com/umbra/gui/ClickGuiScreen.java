package com.umbra.gui;

import com.umbra.Config;
import com.umbra.Umbra;
import com.umbra.account.Account;
import com.umbra.account.SkinHeads;
import com.umbra.cosmetics.Backgrounds;
import com.umbra.cosmetics.CapeManager;
import com.umbra.module.HudModule;
import com.umbra.module.Module;
import com.umbra.module.Setting;
import com.umbra.module.Slider;
import com.umbra.module.impl.AutoTextModule;
import com.umbra.module.impl.CrosshairModule;
import com.umbra.perf.FpsBoost;
import com.umbra.render.Draw;
import com.umbra.render.Theme;
import com.umbra.render.UFont;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.GameSettings;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

/** The in-game client menu (Right Shift). Clickable areas are recorded while drawing, so layout and clicks always match. */
public final class ClickGuiScreen extends UScreen {

    private static final String[] TABS = {"Modules", "HUD Editor", "Cosmetics", "FPS Boost", "Friends", "Profiles", "Configs", "Settings", "Textures", "Conquistas", "Prints"};
    private static final String[] TAB_ICONS = {"cube", "monitor", "cape", "bolt", "users", "user", "file", "gear", "image", "sun", "camera"};
    private static final int T_MODULES = 0, T_HUD = 1, T_COSMETICS = 2, T_FPS = 3, T_FRIENDS = 4, T_PROFILES = 5, T_CONFIGS = 6, T_SETTINGS = 7, T_TEXTURES = 8,
            T_CONQUISTAS = 9, T_PRINTS = 10;
    /** ordem na barra: Textures logo depois de Cosmetics (os indices continuam os mesmos para os mixins) */
    private static final int[] TAB_ORDER = {T_MODULES, T_HUD, T_COSMETICS, T_TEXTURES, T_CONQUISTAS, T_PRINTS, T_FPS, T_FRIENDS, T_PROFILES, T_CONFIGS, T_SETTINGS};
    private static final float CARD_H = 54;

    private static int tab;
    private static Module.Category category = Module.Category.HUD;
    private static Module selected;
    /** What is waiting for a key: a Module or an AutoText entry. */
    private static Object binding;

    private final TextField search = new TextField("Search modules...", 24, false);
    private final TextField friendField = new TextField("Friend's nick", 16, true);
    private final List<TextField> textFields = new ArrayList<>();
    private final List<Module> visible = new ArrayList<>();
    private final List<Hit> hits = new ArrayList<>();
    private float gridScroll, gridMax, detailScroll, detailMax, friendScroll, friendMax, capeScroll, capeMax, fpsScroll, fpsMax;
    private float clipY0 = -1e9f, clipY1 = 1e9f;
    private Slider dragging;
    private float dragX, dragW;
    private String status = "";
    private int statusColor = Theme.GREEN;
    private long statusTime, last = System.currentTimeMillis();

    // layout (recomputed every frame)
    private float x0, y0, W, H, bodyTop, bodyBottom, cx, cw, rx, RW, gridY, cardW, tabW;
    private int cols;

    private static final class Hit {
        final float x, y, w, h;
        final Runnable left, right;
        final Slider slider;

        Hit(float x, float y, float w, float h, Runnable left, Runnable right, Slider slider) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.left = left;
            this.right = right;
            this.slider = slider;
        }
    }

    private void hit(float x, float y, float w, float h, Runnable left) {
        hit(x, y, w, h, left, null, null);
    }

    private void hit(float x, float y, float w, float h, Runnable left, Runnable right, Slider slider) {
        float top = Math.max(y, clipY0), bottom = Math.min(y + h, clipY1);
        if (bottom > top) hits.add(new Hit(x, top, w, bottom - top, left, right, slider));
    }

    private void clip(float y0, float y1) {
        clipY0 = y0;
        clipY1 = y1;
    }

    private void unclip() {
        clipY0 = -1e9f;
        clipY1 = 1e9f;
    }

    private void say(String text, boolean ok) {
        status = text;
        statusColor = ok ? Theme.GREEN : Theme.RED;
        statusTime = System.currentTimeMillis();
    }

    private void layoutWindow() {
        W = Math.min(vw - 50, 800);
        H = Math.min(vh - 40, 480);
        x0 = (vw - W) / 2f;
        y0 = (vh - H) / 2f;
        tabW = Math.min(92, (W - 40) / TABS.length);
        bodyTop = y0 + 124;
        bodyBottom = y0 + H - 28;
        RW = Math.min(236, Math.max(190, W * 0.29f));
        rx = x0 + W - RW - 10;
        cx = x0 + 152;
        cw = rx - 10 - cx;
        cols = Math.max(1, Math.min(3, (int) ((cw + 8) / 158)));
        cardW = (cw - (cols - 1) * 8) / cols;
        gridY = bodyTop + 30;
    }

    private void filter() {
        visible.clear();
        String q = search.text.trim().toLowerCase();
        for (Module m : Umbra.modules().all()) {
            if (q.isEmpty() ? m.category() == category : m.name().toLowerCase().contains(q)) visible.add(m);
        }
        if (selected == null || !visible.contains(selected) && !visible.isEmpty() && q.isEmpty()) {
            selected = visible.isEmpty() ? selected : visible.get(0);
        }
    }

    private static String keyName(int code) {
        return code == 0 ? "None" : GameSettings.getKeyDisplayString(code);
    }

    private static float approach(float v, float target, float step) {
        return v < target ? Math.min(target, v + step) : Math.max(target, v - step);
    }

    // ================================================================== drawing

    @Override
    protected void render(float partial) {
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1f, (now - last) / 1000f);
        last = now;
        hits.clear();
        unclip();
        layoutWindow();

        Draw.rect(0, 0, vw, vh, Config.MENU_BLUR.value ? 0xA0000000 : 0x40000000);
        Draw.glow(x0, y0, W, H, 18, 0x50000000);
        Draw.panel(x0, y0, W, H, 12, Theme.WINDOW, 0x55F2C94C);
        Draw.moldura(x0, y0, W, H, 12);
        Draw.gradientV(x0 + 1, y0 + 1, W - 2, 90, 0x22403825, 0x00000000);
        Draw.image("logo.png", x0 + (W - 200) / 2f, y0 + 6, 200, 60, 0xFFFFFFFF);
        drawTopRight();
        drawTabs();
        Draw.divisor(x0 + 10, y0 + 116, W - 20, 0x88F2C94C);

        switch (tab) {
            case T_MODULES:
                filter();
                drawSidebar();
                drawGrid(dt);
                drawDetails();
                break;
            case T_COSMETICS:
                drawCosmetics();
                break;
            case T_FPS:
                drawFpsBoost();
                break;
            case T_FRIENDS:
                drawFriends();
                break;
            case T_PROFILES:
                drawProfiles();
                break;
            case T_CONFIGS:
                drawConfigs();
                break;
            case T_SETTINGS:
                drawSettings();
                break;
            case T_TEXTURES:
                com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturasPanel.desenhar(x0 + 20, bodyTop, W - 40, bodyBottom - 6 - bodyTop, mx, my, k);
                break;
            case T_CONQUISTAS:
                com.github.gabrielnxt99pixel.umbra.conquistas.ConquistasPanel.desenhar(x0 + 20, bodyTop, W - 40, bodyBottom - 6 - bodyTop, mx, my, k);
                break;
            case T_PRINTS:
                com.github.gabrielnxt99pixel.umbra.conquistas.GaleriaPanel.desenhar(x0 + 20, bodyTop, W - 40, bodyBottom - 6 - bodyTop, mx, my, k);
                break;
            default:
                break;
        }
        drawStatusBar();
        if (perfil != null && tab == T_FRIENDS) drawPerfil(dt);
        else perfil = null;
    }

    private void drawTopRight() {
        float bx = x0 + W - 66, by = y0 + 16;
        String ver = "v" + Umbra.VERSION + "   |   Minecraft 1.8.9";
        float pw = UFont.REGULAR.width(ver, 8) + 24;
        Draw.panel(bx - pw - 8, by, pw, 20, 10, 0x80181612, 0x26FFFFFF);
        UFont.REGULAR.middle(ver, bx - pw + 4, by + 10, 8, Theme.MUTED);
        Draw.panel(bx, by, 52, 20, 10, 0x80181612, 0x26FFFFFF);
        Draw.icon("minus", bx + 7, by + 4, 12, hover(bx, by, 26, 20) ? Theme.TEXT : Theme.MUTED);
        Draw.icon("close", bx + 33, by + 4, 12, hover(bx + 26, by, 26, 20) ? Theme.RED : Theme.MUTED);
        hit(bx, by, 52, 20, () -> mc.displayGuiScreen(null));
    }

    private void drawTabs() {
        float tx = x0 + (W - TABS.length * tabW) / 2f, ty = y0 + 74;
        Draw.panel(tx - 6, ty - 4, TABS.length * tabW + 12, 36, 18, 0x80181612, 0x1FFFFFFF);
        for (int slot = 0; slot < TAB_ORDER.length; slot++) {
            int i = TAB_ORDER[slot];
            float x = tx + slot * tabW;
            boolean h = hover(x, ty, tabW, 28);
            if (i == tab) {
                Draw.glow(x + 10, ty + 24, tabW - 20, 4, 8, 0x90FFD36C);
                Draw.panel(x, ty, tabW, 28, 14, 0xFF2A2417, 0x88FFD36C);
                Draw.gradientH(x + 14, ty + 25.5f, (tabW - 28) / 2f, 1.1f, 0x00F2C94C, 0xFFF2C94C);
                Draw.gradientH(x + tabW / 2f, ty + 25.5f, (tabW - 28) / 2f, 1.1f, 0xFFF2C94C, 0x00F2C94C);
            } else if (h) {
                Draw.round(x, ty, tabW, 28, 14, 0x14FFFFFF);
            }
            int c = i == tab ? Theme.TEXT : (h ? 0xFFDCD8D0 : Theme.MUTED);
            float tw = UFont.MEDIUM.width(TABS[i], 9);
            float ix = x + (tabW - tw - 18) / 2f;
            Draw.icon(TAB_ICONS[i], ix, ty + 7, 13, i == tab ? 0xFFFFE7B0 : c);
            UFont.MEDIUM.middle(TABS[i], ix + 18, ty + 14, 9, c);
            final int index = i;
            hit(x, ty, tabW, 28, () -> {
                clickSound();
                if (index == T_HUD) mc.displayGuiScreen(new HudEditorScreen(this));
                else tab = index;
            });
        }
    }

    private void drawSidebar() {
        float sx = x0 + 10, sw = 128;
        search.draw(sx, bodyTop, sw, 22, 8.5f, 0x80181612, 0x26FFFFFF);
        if (search.text.isEmpty() && !isFocused(search)) Draw.icon("search", sx + sw - 18, bodyTop + 6, 10, Theme.DIM);
        hit(sx, bodyTop, sw, 22, () -> focus(search));
        float y = bodyTop + 30;
        boolean searching = !search.text.trim().isEmpty();
        for (Module.Category c : Module.Category.values()) {
            boolean sel = !searching && c == category, h = hover(sx, y, sw, 24);
            if (sel) {
                Draw.round(sx, y, sw, 24, 5, 0xFF3A3324);
                Draw.round(sx, y + 4, 2.5f, 16, 1.2f, Theme.ACCENT);
            } else if (h) {
                Draw.round(sx, y, sw, 24, 5, 0x10FFFFFF);
            }
            int col = sel ? Theme.TEXT : Theme.MUTED;
            Draw.icon(c.icon, sx + 10, y + 5, 14, sel ? 0xFFFFE7B0 : col);
            UFont.MEDIUM.middle(c.title, sx + 30, y + 12, 9.5f, col);
            UFont.REGULAR.right(String.valueOf(Umbra.modules().count(c)), sx + sw - 10, y + 7.5f, 8, Theme.DIM);
            hit(sx, y, sw, 24, () -> {
                category = c;
                search.text = "";
                gridScroll = 0;
                detailScroll = 0;
                selected = null;
                clickSound();
            });
            y += 27;
        }
        float th = bodyBottom - 6 - (y + 8);
        if (th > 50) {
            th = Math.min(th, 120);
            float ty = bodyBottom - 6 - th;
            Draw.crop("bg_main.jpg", sx, ty, sw, th, 0.0f, 0.15f, 0.32f, 0.6f, 0xFFFFFFFF);
            Draw.border(sx, ty, sw, th, 6, 0x33FFFFFF);
        }
        Draw.rect(x0 + 144, bodyTop, 0.6f, bodyBottom - bodyTop - 4, 0x1AFFFFFF);
        Draw.rect(rx - 6, bodyTop, 0.6f, bodyBottom - bodyTop - 4, 0x1AFFFFFF);
    }

    private void drawGrid(float dt) {
        boolean searching = !search.text.trim().isEmpty();
        String title = searching ? "Search" : category.title;
        UFont.SEMIBOLD.draw(title, cx, bodyTop + 1, 15, Theme.TEXT);
        float tw = UFont.SEMIBOLD.width(title, 15);
        String sub = searching ? "Results for \"" + search.text.trim() + "\"" : category.description;
        UFont.REGULAR.draw(UFont.REGULAR.trim(sub, 8, cw - tw - 80), cx + tw + 12, bodyTop + 6, 8, Theme.MUTED);
        UFont.REGULAR.right(visible.size() + " modules", cx + cw, bodyTop + 6, 8, Theme.MUTED);

        float areaH = bodyBottom - 6 - gridY;
        int rows = (visible.size() + cols - 1) / cols;
        gridMax = Math.max(0, rows * (CARD_H + 8) - 8 - areaH);
        gridScroll = Math.max(0, Math.min(gridScroll, gridMax));
        scissor(cx - 4, gridY - 4, cw + 8, areaH + 8);
        clip(gridY - 4, gridY + areaH + 4);
        for (int i = 0; i < visible.size(); i++) {
            Module m = visible.get(i);
            float x = cx + (i % cols) * (cardW + 8), y = gridY + (i / cols) * (CARD_H + 8) - gridScroll;
            m.anim = approach(m.anim, m.enabled() ? 1f : 0f, dt * 8f);
            if (y > bodyBottom || y + CARD_H < gridY - 4) continue;
            boolean h = hover(x, y, cardW, CARD_H) && my >= gridY - 4 && my < gridY + areaH + 4;
            Draw.panel(x, y, cardW, CARD_H, 6, h ? Theme.CARD_HOVER : Theme.CARD, m == selected ? 0xCCFFD87C : (h ? Theme.LINE_HOVER : Theme.LINE));
            Draw.panel(x + 8, y + 8, 26, 26, 5, 0x10FFFFFF, 0x26FFFFFF);
            Draw.icon(m.icon(), x + 13, y + 13, 16, 0xFFF0EDE6);
            UFont.MEDIUM.draw(UFont.MEDIUM.trim(m.name(), 10, cardW - 86), x + 42, y + 10, 10, Theme.TEXT);
            if (m.key() != 0) {
                String k = keyName(m.key());
                UFont.REGULAR.draw(UFont.REGULAR.trim("[" + k + "]", 7, cardW - 86), x + 42, y + 23, 7, 0xFFFFE7B0);
            }
            Draw.toggle(x + cardW - 36, y + 11, 26, 13, m.anim);
            UFont.REGULAR.draw(UFont.REGULAR.trim(m.description(), 7.8f, cardW - 16), x + 8, y + 39, 7.8f, Theme.MUTED);
            hit(x, y, cardW, CARD_H, () -> {
                if (selected != m) detailScroll = 0;
                selected = m;
                clickSound();
            }, () -> {
                m.toggle();
                clickSound();
            }, null);
            hit(x + cardW - 44, y + 4, 42, 26, () -> { // after the card, so the switch gets the click
                m.toggle();
                selected = m;
                clickSound();
            });
        }
        unclip();
        endScissor();
        if (gridMax > 0) {
            float bar = areaH * areaH / (areaH + gridMax);
            Draw.round(cx + cw + 2, gridY + (areaH - bar) * gridScroll / gridMax, 2.5f, bar, 1.2f, 0x40FFFFFF);
        }
    }

    private void drawDetails() {
        float top = bodyTop, w = RW;
        Draw.crop("bg_main.jpg", rx, top, w, 64, 0.33f, 0.05f, 0.34f, 0.34f, 0xFFFFFFFF);
        Draw.border(rx, top, w, 64, 6, 0x33FFFFFF);
        Module m = selected;
        if (m == null) return;
        float py = top + 72, ph = bodyBottom - 6 - py;
        Draw.panel(rx, py, w, ph, 8, 0x60181612, 0x1FFFFFFF);
        scissor(rx, py + 1, w, ph - 2);
        clip(py + 1, py + ph - 1);

        float y = py + 10 - detailScroll;
        Draw.panel(rx + 10, y, 30, 30, 6, 0x10FFFFFF, 0x26FFFFFF);
        Draw.icon(m.icon(), rx + 16, y + 6, 18, 0xFFF0EDE6);
        UFont.MEDIUM.draw(UFont.MEDIUM.trim(m.name(), 13, w - 100), rx + 48, y, 13, Theme.TEXT);
        UFont.REGULAR.draw(UFont.REGULAR.trim(m.description(), 7.8f, w - 58), rx + 48, y + 18, 7.8f, Theme.MUTED);
        Draw.toggle(rx + w - 40, y + 2, 28, 14, m.anim);
        hit(rx + w - 44, y - 2, 36, 22, () -> {
            m.toggle();
            clickSound();
        });
        y += 40;
        Draw.rect(rx + 10, y, w - 20, 0.6f, 0x1AFFFFFF);
        y += 10;

        y = bindRow("Keybind", m.key(), m, rx + 10, y, w - 20);
        if (m instanceof CrosshairModule) y = wideButton("Open crosshair editor", rx + 10, y, w - 20, () -> mc.displayGuiScreen(new CrosshairEditorScreen(this))) + 4;
        y += 6;
        UFont.SEMIBOLD.spaced("SETTINGS", rx + 10, y, 7, 0.6f, Theme.MUTED);
        y += 14;
        y = checkRow("Module enabled", m.enabled(), rx + 14, y, w - 28, () -> m.toggle());
        for (Setting s : m.settings()) {
            y = checkRow(s.name, s.value, rx + 14, y, w - 28, () -> {
                s.value = !s.value;
                Umbra.config().markDirty();
            });
        }
        for (Slider s : m.sliders()) y = sliderRow(s, rx + 14, y, w - 28);
        if (m instanceof AutoTextModule) y = autoTextEditor((AutoTextModule) m, rx + 10, y + 4, w - 20);
        if (m instanceof HudModule) y = wideButton("Edit HUD position", rx + 10, y + 6, w - 20, () -> mc.displayGuiScreen(new HudEditorScreen(this)));

        detailMax = Math.max(0, y + detailScroll - py - ph + 10);
        detailScroll = Math.min(detailScroll, detailMax);
        unclip();
        endScissor();
        if (detailMax > 0) {
            float bar = ph * ph / (ph + detailMax);
            Draw.round(rx + w - 5, py + (ph - bar) * detailScroll / detailMax, 2.5f, bar, 1.2f, 0x40FFFFFF);
        }
    }

    private float wideButton(String label, float x, float y, float w, Runnable action) {
        boolean h = hover(x, y, w, 22);
        Draw.panel(x, y, w, 22, 5, h ? 0xFF3A3528 : 0xFF2A261C, h ? 0x99FFD87C : 0x33FFFFFF);
        UFont.MEDIUM.center(label, x + w / 2, y + 6.5f, 8.5f, Theme.TEXT);
        hit(x, y, w, 22, () -> {
            clickSound();
            action.run();
        });
        return y + 22;
    }

    private float bindRow(String label, int code, Object target, float x, float y, float w) {
        UFont.REGULAR.middle(label, x + 4, y + 8, 8.5f, 0xFFE0DDD6);
        boolean waiting = binding == target;
        String text = waiting ? "Press a key..." : keyName(code);
        float bw = Math.max(64, UFont.MEDIUM.width(text, 8) + 18), bx = x + w - bw;
        boolean h = hover(bx, y, bw, 16);
        Draw.panel(bx, y, bw, 16, 4, waiting ? 0xFF504325 : (h ? 0xFF3A3528 : 0xFF2A261C), waiting ? 0xCCFFD87C : 0x33FFFFFF);
        UFont.MEDIUM.center(text, bx + bw / 2, y + 4.2f, 8, waiting ? 0xFFFFEEC8 : Theme.TEXT);
        hit(bx, y, bw, 16, () -> {
            focus(null);
            binding = target;
            clickSound();
        });
        return y + 22;
    }

    private float checkRow(String label, boolean on, float x, float y, float w, Runnable toggle) {
        boolean h = hover(x, y, w, 16);
        Draw.checkbox(x, y + 3, 10, on, h);
        UFont.REGULAR.middle(UFont.REGULAR.trim(label, 8.5f, w - 20), x + 17, y + 8, 8.5f, h ? Theme.TEXT : 0xFFE0DDD6);
        hit(x, y, w, 16, () -> {
            toggle.run();
            Umbra.config().markDirty();
            clickSound();
        });
        return y + 18;
    }

    private float sliderRow(Slider s, float x, float y, float w) {
        UFont.REGULAR.draw(s.name, x, y + 2, 8.5f, 0xFFE0DDD6);
        UFont.SEMIBOLD.right(s.text(), x + w, y + 2, 8.5f, 0xFFFFEEC8);
        float ty = y + 17, f = s.fraction();
        Draw.round(x, ty, w, 4, 2, 0xFF36332E);
        Draw.round(x, ty, Math.max(4, w * f), 4, 2, Theme.ACCENT);
        boolean h = dragging == s || hover(x, ty - 5, w, 14);
        Draw.circle(x + w * f, ty + 2, h ? 5.5f : 4.5f, 0xFFFFFFFF);
        hit(x - 4, ty - 6, w + 8, 16, null, null, s);
        return y + 28;
    }

    private float autoTextEditor(AutoTextModule at, float x, float y, float w) {
        List<AutoTextModule.Entry> entries = at.entries;
        if (textFields.size() != entries.size()) {
            textFields.clear();
            for (AutoTextModule.Entry e : entries) {
                TextField f = new TextField("Message or /command", 100, false);
                f.text = e.text == null ? "" : e.text;
                textFields.add(f);
            }
        }
        UFont.SEMIBOLD.spaced("MESSAGES", x, y, 7, 0.6f, Theme.MUTED);
        y += 14;
        for (int i = 0; i < entries.size(); i++) {
            AutoTextModule.Entry e = entries.get(i);
            TextField f = textFields.get(i);
            if (!f.text.equals(e.text)) {
                e.text = f.text;
                Umbra.config().markDirty();
            }
            float fw = w - 58 - 16;
            f.draw(x, y, fw, 18, 7.8f, 0x80181612, 0x26FFFFFF);
            final TextField field = f;
            hit(x, y, fw, 18, () -> focus(field));
            boolean waiting = binding == e;
            String k = waiting ? "..." : keyName(e.key);
            float bx = x + fw + 4;
            boolean bh = hover(bx, y, 52, 18);
            Draw.panel(bx, y, 52, 18, 4, waiting ? 0xFF504325 : (bh ? 0xFF3A3528 : 0xFF2A261C), waiting ? 0xCCFFD87C : 0x33FFFFFF);
            UFont.MEDIUM.center(UFont.MEDIUM.trim(k, 7.5f, 46), bx + 26, y + 5, 7.5f, Theme.TEXT);
            hit(bx, y, 52, 18, () -> {
                focus(null);
                binding = e;
                clickSound();
            });
            float dx = x + w - 12;
            Draw.icon("close", dx, y + 4, 10, hover(dx - 2, y, 14, 18) ? Theme.RED : Theme.DIM);
            final int index = i;
            hit(dx - 2, y, 14, 18, () -> {
                entries.remove(index);
                textFields.remove(index);
                if (binding == e) binding = null;
                Umbra.config().markDirty();
                clickSound();
            });
            y += 22;
        }
        if (entries.size() < AutoTextModule.MAX) {
            boolean h = hover(x, y, w, 20);
            Draw.panel(x, y, w, 20, 5, h ? 0xFF3A3528 : 0xFF2A261C, h ? 0x99FFD87C : 0x33FFFFFF);
            Draw.icon("plus", x + w / 2 - 40, y + 5, 10, 0xFFFFE7B0);
            UFont.MEDIUM.draw("Add message", x + w / 2 - 26, y + 5.5f, 8.5f, Theme.TEXT);
            hit(x, y, w, 20, () -> {
                entries.add(new AutoTextModule.Entry("", 0));
                Umbra.config().markDirty();
                clickSound();
            });
            y += 24;
        }
        UFont.REGULAR.draw("Commands start with /  (ex: /loja)", x, y + 2, 7.5f, Theme.DIM);
        return y + 16;
    }

    private void drawCosmetics() {
        CapeManager cm = Umbra.capes();
        List<CapeManager.Cape> capes = cm.capes();
        CapeManager.Cape current = cm.current();

        // left: spinning preview of your player with the cape
        float px = x0 + 20, py = bodyTop, pw = 196, ph = bodyBottom - 6 - bodyTop;
        Draw.panel(px, py, pw, ph, 8, 0x60181612, 0x1FFFFFFF);
        Draw.glow(px + pw / 2 - 40, py + ph * 0.55f, 80, 30, 30, 0x40FFD36C);
        UFont.SEMIBOLD.center(current == null ? "No cape" : current.name, px + pw / 2, py + 12, 11, Theme.TEXT);
        UFont.REGULAR.center("Only you can see your cape", px + pw / 2, py + 28, 7.5f, Theme.MUTED);
        if (mc.thePlayer != null) {
            int ex = (int) (px + pw / 2), ey = (int) (py + ph - 44), scale = (int) Math.min(80, ph * 0.28f);
            float angle = 180f + (System.currentTimeMillis() % 9000L) / 9000f * 360f;
            Draw.end();
            GlStateManager.pushMatrix();
            GlStateManager.translate(ex, ey, 50f);
            GlStateManager.rotate(angle, 0f, 1f, 0f);
            GlStateManager.translate(-ex, -ey, -50f);
            GuiInventory.drawEntityOnScreen(ex, ey, scale, 0f, 0f, mc.thePlayer);
            GlStateManager.popMatrix();
            Draw.begin();
        }
        float bw = (pw - 30) / 2f, by = py + ph - 30;
        smallButton("Open folder", px + 10, by, bw, () -> Sys.openURL(cm.folder().toURI().toString()));
        smallButton("Reload", px + 20 + bw, by, bw, () -> {
            cm.reload();
            say("Capes reloaded.", true);
        });

        // right: cape grid
        float gx = x0 + 232, gw = x0 + W - 20 - gx;
        UFont.SEMIBOLD.draw("Capes", gx, bodyTop + 1, 15, Theme.TEXT);
        UFont.REGULAR.draw(capes.size() + " capes", gx + 58, bodyTop + 6, 8, Theme.MUTED);
        if (!status.isEmpty() && System.currentTimeMillis() - statusTime < 3000) {
            UFont.REGULAR.right(status, gx + gw, bodyTop + 6, 8.5f, statusColor);
        }
        float cardW = 70, cardH = 118, gap = 10, top = bodyTop + 28, areaH = bodyBottom - 6 - 26 - top;
        int cols = Math.max(1, (int) ((gw + gap) / (cardW + gap)));
        int total = capes.size() + 1, rows = (total + cols - 1) / cols;
        capeMax = Math.max(0, rows * (cardH + gap) - gap - areaH);
        capeScroll = Math.max(0, Math.min(capeScroll, capeMax));
        scissor(gx - 4, top - 4, gw + 8, areaH + 8);
        clip(top - 4, top + areaH + 4);
        for (int i = 0; i < total; i++) {
            CapeManager.Cape c = i == 0 ? null : capes.get(i - 1);
            float x = gx + (i % cols) * (cardW + gap), y = top + (i / cols) * (cardH + gap) - capeScroll;
            if (y > top + areaH || y + cardH < top - 4) continue;
            boolean sel = c == current, h = hover(x, y, cardW, cardH);
            Draw.panel(x, y, cardW, cardH, 6, h ? Theme.CARD_HOVER : Theme.CARD, sel ? 0xCCFFD87C : (h ? Theme.LINE_HOVER : Theme.LINE));
            if (c == null) {
                Draw.icon("close", x + cardW / 2 - 12, y + 40, 24, Theme.DIM);
            } else {
                mc.getTextureManager().bindTexture(c.texture());
                Draw.color(0xFFFFFFFF);
                Draw.tex(x + 7, y + 7, 56, 89.6f, 1 / 64f, 1 / 32f, 11 / 64f, 17 / 32f);
            }
            UFont.MEDIUM.center(UFont.MEDIUM.trim(c == null ? "None" : c.name, 8.5f, cardW - 8), x + cardW / 2, y + 101, 8.5f, sel ? 0xFFFFEEC8 : Theme.TEXT);
            final String id = c == null ? "" : c.id;
            hit(x, y, cardW, cardH, () -> {
                cm.select(id);
                clickSound();
            });
        }
        unclip();
        endScissor();
        UFont.REGULAR.draw("Your own capes: PNG on the cape template (64x32 or HD 2:1) in config/umbra/capes, then Reload.", gx, bodyBottom - 22, 7.5f, Theme.DIM);
        UFont.REGULAR.draw("The cape must be ON in Options > Skin Customization.", gx, bodyBottom - 12, 7.5f, Theme.DIM);
    }

    private void drawFpsBoost() {
        float x = x0 + 20, w = W - 40, top = bodyTop, hh = 70;
        boolean master = FpsBoost.ENABLED.value;

        // header: master switch, presets, live FPS and the last 60 seconds
        Draw.panel(x, top, w, hh, 8, Theme.CARD, Theme.LINE);
        Draw.panel(x + 12, top + 12, 32, 32, 7, 0x33FFD36C, 0x66FFD36C);
        Draw.icon("bolt", x + 20, top + 20, 16, 0xFFFFEEC8);
        UFont.SEMIBOLD.draw("FPS Boost", x + 54, top + 10, 13, Theme.TEXT);
        float tx = x + 54 + UFont.SEMIBOLD.width("FPS Boost", 13) + 10;
        Draw.toggle(tx, top + 12, 26, 13, master ? 1f : 0f);
        hit(tx - 4, top + 8, 34, 21, () -> {
            FpsBoost.ENABLED.value = !master;
            Umbra.config().markDirty();
            clickSound();
        });
        UFont.REGULAR.draw(master ? "Turn on only what you want. It applies right away." : "FPS Boost is off: nothing below is applied.",
                x + 54, top + 29, 7.8f, master ? Theme.MUTED : 0xFFFFB86B);
        float bx = x + 54;
        String[] presets = {"Recommended", "Max FPS", "All off"};
        for (int i = 0; i < presets.length; i++) {
            float bw = UFont.MEDIUM.width(presets[i], 8) + 20;
            final int level = i == 0 ? 1 : (i == 1 ? 2 : 0);
            smallButton(presets[i], bx, top + 44, bw, () -> {
                Umbra.fpsBoost().preset(level);
                say(level == 0 ? "Everything turned off." : (level == 1 ? "Recommended options on." : "Everything on."), true);
            });
            bx += bw + 6;
        }
        int[] hist = Umbra.fpsBoost().history();
        int now = net.minecraft.client.Minecraft.getDebugFPS(), min = now, sum = 0, peak = 60;
        for (int f : hist) {
            min = Math.min(min, f);
            sum += f;
            peak = Math.max(peak, f);
        }
        float fx = x + Math.max(300, bx - x + 14);
        UFont.SEMIBOLD.draw(String.valueOf(now), fx, top + 10, 24, Theme.TEXT);
        UFont.MEDIUM.draw("FPS", fx + UFont.SEMIBOLD.width(String.valueOf(now), 24) + 4, top + 22, 9, 0xFFFFE7B0);
        String stats = hist.length == 0 ? "measuring..." : "avg " + sum / hist.length + "   min " + min;
        UFont.REGULAR.draw(stats, fx, top + 44, 8, Theme.MUTED);
        if (!status.isEmpty() && System.currentTimeMillis() - statusTime < 3000) UFont.REGULAR.draw(status, fx, top + 56, 7.5f, statusColor);
        float gx = fx + 96, gw = x + w - 12 - gx, gy = top + 12, gh = hh - 24;
        if (gw > 60) {
            Draw.round(gx, gy, gw, gh, 5, 0x50181612);
            UFont.REGULAR.draw("last 60 s", gx + 6, gy + 4, 7, Theme.DIM);
            float bar = gw / 60f;
            for (int i = 0; i < hist.length; i++) {
                float h = Math.max(1.5f, (gh - 19) * hist[i] / (float) peak);
                Draw.rect(gx + gw - (hist.length - i) * bar + 0.4f, gy + gh - 3 - h, Math.max(0.8f, bar - 0.8f), h, i == hist.length - 1 ? 0xFFFFE7B0 : 0xAAFFD36C);
            }
        }

        // the options, in three columns
        float ctop = top + hh + 10, cbottom = bodyBottom - 6, ch = cbottom - ctop, colW = (w - 20) / 3f, tallest = 0;
        scissor(x - 2, ctop - 2, w + 4, ch + 4);
        clip(ctop - 2, cbottom + 2);
        for (int gi = 0; gi < FpsBoost.GROUPS.length; gi++) {
            FpsBoost.Group g = FpsBoost.GROUPS[gi];
            float gx0 = x + gi * (colW + 10), y = ctop - fpsScroll, gh0 = 26 + 4;
            for (FpsBoost.Option o : g.options) gh0 += 26 + (o.slider != null ? 28 : 0);
            tallest = Math.max(tallest, gh0);
            Draw.panel(gx0, y, colW, gh0, 8, 0x60181612, 0x1FFFFFFF);
            Draw.icon(g.icon, gx0 + 12, y + 8, 12, 0xFFFFE7B0);
            UFont.SEMIBOLD.draw(g.title, gx0 + 30, y + 7, 10, Theme.TEXT);
            UFont.REGULAR.right(FpsBoost.countOn(g) + " of " + g.options.length + " on", gx0 + colW - 12, y + 9.5f, 7.5f, Theme.DIM);
            y += 26;
            for (FpsBoost.Option o : g.options) {
                Setting st = o.setting;
                boolean hv = hover(gx0 + 4, y, colW - 8, 25) && my >= ctop && my <= cbottom;
                if (hv) Draw.round(gx0 + 4, y, colW - 8, 25, 5, 0x10FFFFFF);
                int nameColor = !master ? Theme.DIM : (st.value ? Theme.TEXT : 0xFFD4D0C8);
                UFont.MEDIUM.draw(UFont.MEDIUM.trim(st.name, 8.5f, colW - 56), gx0 + 12, y + 2.5f, 8.5f, nameColor);
                UFont.REGULAR.draw(UFont.REGULAR.trim(o.help, 7, colW - 52), gx0 + 12, y + 14, 7, master ? Theme.MUTED : 0xFF6A6455);
                Draw.toggle(gx0 + colW - 36, y + 6.5f, 24, 12, st.value ? 1f : 0f);
                hit(gx0 + 4, y, colW - 8, 25, () -> {
                    st.value = !st.value;
                    Umbra.config().markDirty();
                    clickSound();
                });
                y += 26;
                if (o.slider != null) y = sliderRow(o.slider, gx0 + 12, y, colW - 24);
            }
        }
        unclip();
        endScissor();
        fpsMax = Math.max(0, tallest - ch);
        fpsScroll = Math.min(fpsScroll, fpsMax);
        if (fpsMax > 0) {
            float bar = ch * ch / (ch + fpsMax);
            Draw.round(x + w + 4, ctop + (ch - bar) * fpsScroll / fpsMax, 2.5f, bar, 1.2f, 0x40FFFFFF);
        }
    }

    private void smallButton(String label, float x, float y, float w, Runnable action) {
        boolean h = hover(x, y, w, 20);
        Draw.panel(x, y, w, 20, 5, h ? 0xFF3A3528 : 0xFF2A261C, h ? 0x99FFD87C : 0x33FFFFFF);
        UFont.MEDIUM.center(label, x + w / 2, y + 5.5f, 8, Theme.TEXT);
        hit(x, y, w, 20, () -> {
            clickSound();
            action.run();
        });
    }

    private void drawFriends() {
        float x = x0 + 20, y = bodyTop + 4, w = W - 40;
        UFont.SEMIBOLD.draw("Friends", x, y, 15, Theme.TEXT);
        UFont.REGULAR.draw("Friends show in green on Tracers and NameTags, and AutoClicker won't hit them.", x + 70, y + 6, 8, Theme.MUTED);
        float fy = y + 30;
        friendField.draw(x, fy, 220, 26, 9, 0x80181612, 0x26FFFFFF);
        hit(x, fy, 220, 26, () -> focus(friendField));
        boolean ah = hover(x + 228, fy, 74, 26);
        Draw.round(x + 228, fy, 74, 26, 6, ah ? 0xFFFFD87D : Theme.ACCENT);
        UFont.SEMIBOLD.center("Add", x + 265, fy + 8, 9, 0xFFFFFFFF);
        hit(x + 228, fy, 74, 26, this::addFriend);
        UFont.REGULAR.draw("Clique no nick de um amigo para ver o perfil. Botao do meio num jogador adiciona/remove.", x + 316, fy + 9, 8, Theme.DIM);

        List<String> list = Umbra.friends().list();
        if (!status.isEmpty() && System.currentTimeMillis() - statusTime < 3000) {
            UFont.REGULAR.draw(status, x, fy + 32, 8.5f, statusColor);
        }
        float ly = fy + 50, lh = bodyBottom - 6 - ly, colW = (w - 10) / 2f;
        int rows = (list.size() + 1) / 2;
        friendMax = Math.max(0, rows * 32 - 4 - lh);
        friendScroll = Math.max(0, Math.min(friendScroll, friendMax));
        if (list.isEmpty()) UFont.REGULAR.draw("No friends yet.", x, ly + 6, 9, Theme.MUTED);
        scissor(x - 2, ly - 2, w + 4, lh + 4);
        clip(ly - 2, ly + lh + 2);
        for (int i = 0; i < list.size(); i++) {
            String name = list.get(i);
            float rx0 = x + (i % 2) * (colW + 10), ry = ly + (i / 2) * 32 - friendScroll;
            if (ry > ly + lh || ry + 28 < ly) continue;
            boolean rh = perfil == null && hover(rx0, ry, colW - 26, 28);
            Draw.panel(rx0, ry, colW, 28, 6, rh ? Theme.CARD_HOVER : Theme.CARD, rh ? Theme.LINE_HOVER : Theme.LINE);
            hit(rx0, ry, colW - 26, 28, () -> {
                perfil = name;
                perfilGiro = 20f;
                clickSound();
            });
            Draw.round(rx0 + 6, ry + 4, 20, 20, 3, 0xFF2C2924);
            SkinHeads.draw(name, rx0 + 7, ry + 5, 18);
            Draw.circle(rx0 + 34, ry + 14, 2.5f, 0xFF4CFF7A);
            UFont.MEDIUM.middle(name, rx0 + 42, ry + 14, 9.5f, Theme.TEXT);
            if (com.github.gabrielnxt99pixel.umbra.online.UmbraBadge.tem(name)) {
                Draw.image("umbra_badge.png", rx0 + 46 + UFont.MEDIUM.width(name, 9.5f), ry + 8, 12, 12, 0xFFFFFFFF);
            }
            float dx = rx0 + colW - 22;
            Draw.icon("trash", dx, ry + 8, 12, hover(dx - 3, ry, 18, 28) ? Theme.RED : Theme.DIM);
            hit(dx - 3, ry, 18, 28, () -> {
                Umbra.friends().remove(name);
                say(name + " removed.", true);
                clickSound();
            });
        }
        unclip();
        endScissor();
    }

    // ---------------- perfil do amigo ----------------
    private String perfil;
    private float perfilGiro = 20f;

    private void drawPerfil(float dt) {
        final String n = perfil;
        Draw.rect(0, 0, vw, vh, 0xB0000000);
        hit(0, 0, vw, vh, () -> perfil = null);
        float w = 440, h = 280, x = (vw - w) / 2f, y = (vh - h) / 2f;
        hit(x, y, w, h, () -> { });
        Draw.glow(x, y, w, h, 16, 0x55FFC53D);
        Draw.panel(x, y, w, h, 12, 0xF5141210, 0xFFE0B03F);
        Draw.moldura(x, y, w, h, 12);

        // boneco 3D girando
        float mw = 160, mx0 = x + 14, my0 = y + 14, mh = h - 28;
        Draw.panel(mx0, my0, mw, mh, 10, 0xFF0F0D09, 0xFF3A3020);
        Draw.glow(mx0 + mw / 2f - 10, my0 + mh * 0.45f - 10, 20, 20, mw * 0.35f, 0x40FFC53D);
        perfilGiro += dt * 35f;
        net.minecraft.util.ResourceLocation skin = null;
        boolean fino = false;
        try {
            Object[] sk = com.github.gabrielnxt99pixel.umbra.online.PerfilSkins.skin(n);
            skin = (net.minecraft.util.ResourceLocation) sk[0];
            fino = (Boolean) sk[1];
        } catch (Throwable ignored) {
        }
        if (skin == null) skin = net.minecraft.client.resources.DefaultPlayerSkin.getDefaultSkinLegacy();
        String capaId = com.github.gabrielnxt99pixel.umbra.online.UmbraOnline.capaDe(n);
        net.minecraft.util.ResourceLocation capa = null;
        try {
            capa = com.github.gabrielnxt99pixel.umbra.online.UmbraCapes.textura(capaId);
        } catch (Throwable ignored) {
        }
        Draw.round(mx0 + mw * 0.22f, my0 + mh - 22, mw * 0.56f, 6, 3, 0x55000000);
        try {
            com.github.gabrielnxt99pixel.umbra.cosmetics.BonecoSkin.desenhar(skin, fino, capa, mx0 + mw / 2f, my0 + mh - 20,
                    mh * 0.78f, perfilGiro, 8f, com.github.gabrielnxt99pixel.umbra.cosmetics.BonecoSkin.Pose.parado());
        } catch (Throwable ignored) {
        }
        Draw.begin();

        // informacoes
        float rx = mx0 + mw + 18, ry = y + 22, rw = x + w - 16 - rx;
        UFont.SEMIBOLD.draw(UFont.SEMIBOLD.trim(n, 20, rw - 40), rx, ry, 20, 0xFFFFFFFF);
        float fx = x + w - 38, fy = y + 16;
        boolean fh = hover(fx, fy, 24, 24);
        Draw.panel(fx, fy, 24, 24, 12, fh ? 0xFF2A2417 : 0xFF16140E, fh ? 0xFFFFD36B : 0xFF5E4E2A);
        Draw.icon("close", fx + 6, fy + 6, 12, fh ? 0xFFFFFFFF : Theme.MUTED);
        hit(fx, fy, 24, 24, () -> { perfil = null; clickSound(); });

        float aw = UFont.MEDIUM.width("Amigo", 8.5f) + 14;
        Draw.round(rx, ry + 30, aw, 15, 7, 0x334CFF7A);
        UFont.MEDIUM.center("Amigo", rx + aw / 2f, ry + 33, 8.5f, 0xFF4CFF7A);
        Object[] pf = com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.perfil(n);
        if (pf != null) {
            String nv = "Nível " + pf[0];
            float nw = UFont.MEDIUM.width(nv, 8.5f) + 14, nx = rx + aw + 6;
            Draw.round(nx, ry + 30, nw, 15, 7, 0x33FFC53D);
            UFont.MEDIUM.center(nv, nx + nw / 2f, ry + 33, 8.5f, 0xFFFFD36B);
            @SuppressWarnings("unchecked")
            java.util.List<String> top = (java.util.List<String>) pf[1];
            float medX = rx + rw - 26;
            for (int i = top.size() - 1; i >= 0; i--) {
                String id = top.get(i);
                if (hover(medX, ry + 24, 26, 26)) {
                    com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.Medalha md = com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.medalha(id);
                    if (md != null) {
                        float tw = UFont.MEDIUM.width(md.nome, 8) + 12;
                        Draw.panel(medX + 13 - tw / 2f, ry + 6, tw, 15, 6, 0xF0141210, com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.corRaridade(md.rar));
                        UFont.MEDIUM.center(md.nome, medX + 13, ry + 9, 8, 0xFFFFFFFF);
                    }
                }
                Draw.image("medalhas/" + id + ".png", medX, ry + 24, 26, 26, 0xFFFFFFFF);
                medX -= 28;
            }
        }
        Draw.divisor(rx, ry + 54, rw, 0x55F2C94C);

        float ly = ry + 66;
        boolean umbra = com.github.gabrielnxt99pixel.umbra.online.UmbraBadge.tem(n);
        if (umbra) {
            Draw.image("umbra_badge.png", rx, ly - 1, 14, 14, 0xFFFFFFFF);
            UFont.MEDIUM.draw("Usando o UMBRA Client agora", rx + 20, ly, 10, 0xFFFFD36B);
        } else {
            Draw.circle(rx + 7, ly + 6, 4, 0xFFF0525A);
            UFont.MEDIUM.draw("Fora do UMBRA agora", rx + 20, ly, 10, Theme.MUTED);
        }
        ly += 24;
        String servidor = null, perto = null;
        try {
            if (mc.getNetHandler() != null) {
                net.minecraft.client.network.NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(n);
                if (info != null) servidor = "No mesmo servidor que você  •  " + info.getResponseTime() + " ms";
            }
            if (mc.theWorld != null && mc.thePlayer != null) {
                net.minecraft.entity.player.EntityPlayer p = mc.theWorld.getPlayerEntityByName(n);
                if (p != null && p != mc.thePlayer) {
                    float vida = p.getHealth() + p.getAbsorptionAmount();
                    perto = "Perto de você  •  " + Math.round(mc.thePlayer.getDistanceToEntity(p)) + " m  •  "
                            + (Math.round(vida * 2) / 2f) + " de vida";
                }
            }
        } catch (Throwable ignored) {
        }
        String linhaSv = servidor;
        int corSv = Theme.TEXT, corIcone = Theme.GREEN;
        if (linhaSv == null) {
            String sv = umbra ? com.github.gabrielnxt99pixel.umbra.online.UmbraOnline.servidorDe(n) : null;
            String meu = com.github.gabrielnxt99pixel.umbra.online.UmbraOnline.meuServidor();
            if (sv == null) {
                linhaSv = umbra ? "Servidor não informado" : "Não está no seu servidor";
                corSv = Theme.MUTED;
                corIcone = Theme.DIM;
            } else if (sv.isEmpty()) {
                linhaSv = "No menu do jogo";
                corSv = Theme.MUTED;
                corIcone = Theme.DIM;
            } else if (sv.equals("singleplayer")) {
                linhaSv = "Jogando no singleplayer";
                corIcone = Theme.GOLD_LIGHT;
            } else if (sv.equals(meu)) {
                linhaSv = "No mesmo servidor que você";
            } else {
                linhaSv = "Jogando em " + sv;
                corIcone = Theme.GOLD_LIGHT;
            }
        }
        Draw.icon("globe", rx, ly - 1, 13, corIcone);
        UFont.REGULAR.draw(UFont.REGULAR.trim(linhaSv, 10, rw - 20), rx + 20, ly, 10, corSv);
        ly += 22;
        if (perto != null) {
            Draw.icon("compass", rx, ly - 1, 13, Theme.GOLD_LIGHT);
            UFont.REGULAR.draw(UFont.REGULAR.trim(perto, 10, rw - 20), rx + 20, ly, 10, Theme.TEXT);
            ly += 22;
        }
        String capaNome = null;
        if (capaId != null && !capaId.isEmpty()) {
            capaNome = capaId;
            try {
                for (String[] c : com.github.gabrielnxt99pixel.umbra.online.UmbraCapes.lista()) if (c[0].equals(capaId)) capaNome = c[1];
            } catch (Throwable ignored) {
            }
        }
        Draw.icon("cape", rx, ly - 1, 13, capaNome != null ? Theme.GOLD_LIGHT : Theme.DIM);
        UFont.REGULAR.draw(capaNome != null ? "Capa: " + capaNome : (umbra ? "Sem capa" : "Capa: só aparece com o UMBRA aberto"),
                rx + 20, ly, 10, capaNome != null ? Theme.TEXT : Theme.MUTED);

        // botoes
        float by = y + h - 46, bw = (rw - 8) / 2f;
        boolean rh = hover(rx, by, bw, 32);
        Draw.panel(rx, by, bw, 32, 9, rh ? 0xFF3A1A1A : 0xFF16140E, rh ? Theme.RED : 0xFF6A3030);
        Draw.icon("trash", rx + 14, by + 10, 12, Theme.RED);
        UFont.MEDIUM.middle("Remover amigo", rx + 32, by + 16, 9.5f, rh ? 0xFFFFFFFF : Theme.TEXT);
        hit(rx, by, bw, 32, () -> {
            Umbra.friends().remove(n);
            say(n + " removed.", true);
            perfil = null;
            clickSound();
        });
        float b2 = rx + bw + 8;
        boolean ch = hover(b2, by, bw, 32);
        Draw.panel(b2, by, bw, 32, 9, ch ? 0xFFFFCC55 : 0xFFE0AB2F, 0xFFFFD36B);
        UFont.MEDIUM.center("Fechar", b2 + bw / 2f, by + 10, 10, 0xFFFFFFFF);
        hit(b2, by, bw, 32, () -> { perfil = null; clickSound(); });
    }

    private void addFriend() {
        String n = friendField.text.trim();
        if (Umbra.friends().add(n)) {
            say(n + " added.", true);
            friendField.text = "";
        } else {
            say(Umbra.friends().isFriend(n) ? n + " is already a friend." : "Invalid nick.", false);
        }
        clickSound();
    }

    private void drawProfiles() {
        float x = x0 + 20, y = bodyTop + 4, w = W - 40;
        UFont.SEMIBOLD.draw("Profiles", x, y, 15, Theme.TEXT);
        UFont.REGULAR.draw("Your current account and saved nicks.", x + 80, y + 6, 8, Theme.MUTED);
        float cy = y + 30;
        Draw.panel(x, cy, w, 64, 8, Theme.CARD, Theme.LINE);
        Draw.round(x + 12, cy + 10, 44, 44, 5, 0xFF2C2924);
        SkinHeads.draw(Umbra.accounts().current(), x + 14, cy + 12, 40);
        UFont.MEDIUM.draw(Umbra.accounts().current(), x + 68, cy + 15, 13, Theme.TEXT);
        UFont.REGULAR.draw(Umbra.accounts().currentIsOriginal() ? "Original account (launcher)" : "Offline account", x + 68, cy + 35, 8.5f, Theme.MUTED);
        UFont.REGULAR.draw("Switch accounts from the Alt Manager on the main menu.", x, cy + 80, 8.5f, Theme.DIM);
        float ly = cy + 100;
        List<Account> list = Umbra.accounts().list();
        for (int i = 0; i < list.size() && ly + 26 < bodyBottom - 6; i++) {
            Account a = list.get(i);
            Draw.panel(x, ly, w, 24, 5, 0x60181612, Theme.LINE);
            UFont.MEDIUM.middle(a.name, x + 12, ly + 12, 9.5f, Theme.TEXT);
            badge(a.original ? "ORIGINAL" : "OFFLINE", x + w - 10, ly + 5, a.original);
            ly += 28;
        }
    }

    static void badge(String text, float right, float y, boolean accent) {
        float bw = UFont.SEMIBOLD.width(text, 7) + 14;
        Draw.panel(right - bw, y, bw, 14, 4, accent ? 0x33FFD36C : 0x20FFFFFF, accent ? 0x99FFD36C : 0x40FFFFFF);
        UFont.SEMIBOLD.center(text, right - bw / 2, y + 3.3f, 7, accent ? 0xFFFFEEC8 : 0xFFD4D0C8);
    }

    private static final String[] CONFIG_BUTTONS = {"Save config", "Reload config", "Reset HUD positions", "Open config folder"};

    private void drawConfigs() {
        float x = x0 + 20, y = bodyTop + 4;
        UFont.SEMIBOLD.draw("Configs", x, y, 15, Theme.TEXT);
        UFont.REGULAR.draw("Saved in .minecraft/config/umbra/", x + 76, y + 6, 8, Theme.MUTED);
        for (int i = 0; i < CONFIG_BUTTONS.length; i++) {
            float by = y + 32 + i * 34;
            boolean h = hover(x, by, 220, 28);
            Draw.panel(x, by, 220, 28, 6, h ? Theme.CARD_HOVER : Theme.CARD, h ? 0x99FFD87C : Theme.LINE);
            UFont.MEDIUM.middle(CONFIG_BUTTONS[i], x + 14, by + 14, 9.5f, Theme.TEXT);
            final int index = i;
            hit(x, by, 220, 28, () -> configAction(index));
        }
        if (!status.isEmpty() && System.currentTimeMillis() - statusTime < 3000) {
            UFont.REGULAR.draw(status, x, y + 32 + 4 * 34 + 6, 8.5f, statusColor);
        }
        // compartilhar config (.config)
        float sx = x + 260, sy = y + 32;
        UFont.SEMIBOLD.spaced("COMPARTILHAR", sx, sy, 7, 0.6f, Theme.MUTED);
        UFont.REGULAR.draw("Gera um código para um amigo ficar com seus módulos, HUD e texturas.", sx, sy + 14, 8, Theme.DIM);
        boolean ch = hover(sx, sy + 30, 240, 28);
        Draw.panel(sx, sy + 30, 240, 28, 6, ch ? 0xFFFFCC55 : 0xFFE0AB2F, 0xFFFFD36B);
        UFont.MEDIUM.middle("Compartilhar minha config", sx + 14, sy + 44, 9.5f, 0xFF1A1408);
        hit(sx, sy + 30, 240, 28, () -> {
            clickSound();
            com.github.gabrielnxt99pixel.umbra.online.UmbraConfigShare.enviar();
            say("Código enviado no chat (e copiado).", true);
        });
        UFont.REGULAR.draw("Para usar a config de alguém, digite no chat:", sx, sy + 70, 8, Theme.DIM);
        UFont.MEDIUM.draw(".config usar CODIGO", sx, sy + 84, 9.5f, 0xFFFFD36B);
    }

    private void configAction(int i) {
        clickSound();
        switch (i) {
            case 0:
                Umbra.config().save();
                say("Config saved.", true);
                break;
            case 1:
                Umbra.config().load();
                textFields.clear();
                say("Config reloaded.", true);
                break;
            case 2:
                for (HudModule h : Umbra.modules().hud()) h.resetPosition();
                Umbra.config().markDirty();
                say("HUD positions reset.", true);
                break;
            default:
                Sys.openURL(Umbra.configDir().toURI().toString());
                say("Opening folder...", true);
        }
    }

    private void drawSettings() {
        float x = x0 + 20, y = bodyTop + 4;
        UFont.SEMIBOLD.draw("Settings", x, y, 15, Theme.TEXT);
        UFont.REGULAR.draw("Client options.", x + 80, y + 6, 8, Theme.MUTED);
        float cy = y + 34;
        for (Setting s : Config.CLIENT) {
            cy = checkRow(s.name, s.value, x + 2, cy, 300, () -> s.value = !s.value) + 4;
        }
        cy += 10;
        UFont.SEMIBOLD.spaced("BACKGROUNDS", x, cy, 7, 0.6f, Theme.MUTED);
        UFont.REGULAR.draw("Your own picture on the main menu, the server list and the inventory.", x, cy + 14, 8, Theme.DIM);
        wideButton("Edit backgrounds", x, cy + 28, 220, () -> mc.displayGuiScreen(new BackgroundEditorScreen(this, Backgrounds.Target.MAIN)));
        cy += 66;
        UFont.SEMIBOLD.spaced("KEYBINDS", x, cy, 7, 0.6f, Theme.MUTED);
        UFont.REGULAR.draw("Open menu:  " + GameSettings.getKeyDisplayString(Umbra.KEY_MENU.getKeyCode()), x, cy + 16, 9, Theme.TEXT);
        UFont.REGULAR.draw("Zoom:  " + GameSettings.getKeyDisplayString(Umbra.KEY_ZOOM.getKeyCode()), x, cy + 32, 9, Theme.TEXT);
        UFont.REGULAR.draw("Module binds: select a module and set its Keybind.", x, cy + 50, 8, Theme.DIM);

        // tema do client
        float tx = x + 360, ty = y + 34;
        UFont.SEMIBOLD.spaced("TEMA DO CLIENT", tx, ty, 7, 0.6f, Theme.MUTED);
        UFont.REGULAR.draw("Troca a cor de todos os menus do UMBRA.", tx, ty + 14, 8, Theme.DIM);
        float disp = x0 + W - 20 - tx;
        int colunas = Math.max(3, Math.min(6, (int) ((disp + 6) / 76)));
        float pw = (disp - (colunas - 1) * 6) / colunas;
        for (int i = 0; i < com.umbra.render.Tema.NOMES.length; i++) {
            float bx = tx + (i % colunas) * (pw + 6), by = ty + 32 + (i / colunas) * 28;
            boolean sel = com.umbra.render.Tema.atual() == i, h = hover(bx, by, pw, 24);
            int amostra = com.umbra.render.Tema.AMOSTRA[i] & 0x00FFFFFF | 0xFE000000;
            Draw.panel(bx, by, pw, 24, 7, sel ? 0xFF2A2417 : (h ? Theme.CARD_HOVER : Theme.CARD), sel ? amostra : (h ? 0x99FFFFFF : Theme.LINE));
            Draw.circle(bx + 12, by + 12, 5, amostra);
            UFont.MEDIUM.middle(UFont.MEDIUM.trim(com.umbra.render.Tema.NOMES[i], 8, pw - 26), bx + 21, by + 12, 8, sel ? 0xFFFFFFFF : Theme.TEXT);
            final int idx = i;
            hit(bx, by, pw, 24, () -> {
                clickSound();
                com.umbra.render.Tema.escolher(idx);
            });
        }
    }

    private void drawStatusBar() {
        float y = y0 + H - 22;
        Draw.rect(x0 + 10, y - 4, W - 20, 0.6f, 0x1AFFFFFF);
        UFont.REGULAR.draw("Minecraft 1.8.9   |   UMBRA Client   |   v" + Umbra.VERSION, x0 + 16, y + 3, 7.5f, Theme.DIM);
        String acc = "Account: " + Umbra.accounts().current();
        float aw = UFont.REGULAR.width(acc, 7.5f);
        UFont.REGULAR.draw(acc, x0 + W - 16 - aw, y + 3, 7.5f, Theme.DIM);
        float rxp = x0 + W - 16 - aw - 54;
        Draw.circle(rxp, y + 7.5f, 2.8f, Theme.ACCENT);
        UFont.REGULAR.draw(binding != null ? "Binding" : "Ready", rxp + 7, y + 3, 7.5f, 0xFFFFE7B0);
    }

    // ================================================================== input

    private void setBind(int code) {
        if (binding instanceof Module) ((Module) binding).setKey(code);
        else if (binding instanceof AutoTextModule.Entry) {
            ((AutoTextModule.Entry) binding).key = code;
            Umbra.config().markDirty();
        }
        binding = null;
    }

    @Override
    protected void click(float x, float y, int button) {
        if (tab == T_TEXTURES && binding == null && com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturasPanel.clicar(x, y, button)) return;
        if (tab == T_CONQUISTAS && binding == null && com.github.gabrielnxt99pixel.umbra.conquistas.ConquistasPanel.clicar(x, y, button)) return;
        if (tab == T_PRINTS && binding == null && com.github.gabrielnxt99pixel.umbra.conquistas.GaleriaPanel.clicar(x, y, button)) return;
        if (binding != null) {
            if (button >= 2) setBind(button - 100);
            else binding = null;
            return;
        }
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (!in(x, y, h.x, h.y, h.w, h.h)) continue;
            if (h.slider != null) {
                if (button == 0) {
                    dragging = h.slider;
                    dragX = h.x + 4;
                    dragW = h.w - 8;
                    drag(x, y);
                }
                return;
            }
            Runnable r = button == 1 ? h.right : (button == 0 ? h.left : null);
            if (r != null) {
                r.run();
                return;
            }
        }
    }

    @Override
    protected void drag(float x, float y) {
        if (tab == T_TEXTURES) com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturasPanel.arrastar(x, y);
        if (dragging == null) return;
        dragging.set(dragging.min + (dragging.max - dragging.min) * Math.max(0f, Math.min(1f, (x - dragX) / dragW)));
        Umbra.config().markDirty();
    }

    @Override
    protected void release(float x, float y, int button) {
        if (tab == T_TEXTURES) com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturasPanel.soltar(x, y);
        dragging = null;
    }

    @Override
    protected void scroll(float x, float y, int dir) {
        if (tab == T_MODULES) {
            if (x >= rx) detailScroll = Math.max(0, Math.min(detailMax, detailScroll - dir * 24));
            else gridScroll = Math.max(0, Math.min(gridMax, gridScroll - dir * 24));
        } else if (tab == T_FRIENDS) {
            friendScroll = Math.max(0, Math.min(friendMax, friendScroll - dir * 24));
        } else if (tab == T_COSMETICS) {
            capeScroll = Math.max(0, Math.min(capeMax, capeScroll - dir * 30));
        } else if (tab == T_TEXTURES) {
            com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturasPanel.rolar(dir);
        } else if (tab == T_CONQUISTAS) {
            com.github.gabrielnxt99pixel.umbra.conquistas.ConquistasPanel.rolar(dir);
        } else if (tab == T_PRINTS) {
            com.github.gabrielnxt99pixel.umbra.conquistas.GaleriaPanel.rolar(dir);
        } else if (tab == T_FPS) {
            fpsScroll = Math.max(0, Math.min(fpsMax, fpsScroll - dir * 24));
        }
    }

    @Override
    protected void key(char c, int code) {
        if (binding != null) {
            if (code == Keyboard.KEY_ESCAPE) binding = null;
            else if (code == Keyboard.KEY_BACK || code == Keyboard.KEY_DELETE) setBind(0);
            else if (code != 0) setBind(code);
            return;
        }
        if (perfil != null && code == Keyboard.KEY_ESCAPE) {
            perfil = null;
            return;
        }
        if (tab == T_TEXTURES && com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturasPanel.tecla(c, code)) return;
        if (tab == T_PRINTS && com.github.gabrielnxt99pixel.umbra.conquistas.GaleriaPanel.tecla(code)) return;
        if (code == Keyboard.KEY_RETURN && tab == T_FRIENDS && isFocused(friendField)) {
            addFriend();
            return;
        }
        if (code == Keyboard.KEY_ESCAPE || code == Umbra.KEY_MENU.getKeyCode()) {
            while (Umbra.KEY_MENU.isPressed()) {
                // consume so the menu does not reopen
            }
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public void onGuiClosed() {
        binding = null;
        super.onGuiClosed();
    }
}
