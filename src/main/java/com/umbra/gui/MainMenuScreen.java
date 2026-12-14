package com.umbra.gui;

import com.umbra.Umbra;
import com.umbra.account.AccountManager;
import com.umbra.account.SkinHeads;
import com.umbra.cosmetics.Backgrounds;
import com.umbra.render.Draw;
import com.umbra.render.Theme;
import com.umbra.render.UFont;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraftforge.fml.client.GuiModList;

/** UMBRA main menu (replaces the vanilla title screen). */
public final class MainMenuScreen extends UScreen {

    private static final String[] TITLES = {"Singleplayer", "Multiplayer", "Alt Manager", "Settings", "Quit"};
    private static final String[] SUBS = {"Play on your worlds.", "Play with others.", "Manage your accounts.", "Customize your experience.", "See you soon."};
    private static final String[] ICONS = {"cube", "signal", "user", "gear", "power"};
    private static final float CH = 104, GAP = 9;
    private float CW = 138;

    private final float[] hoverAnim = new float[5];
    private float editAnim, bgAnim, notasAnim;
    private static final float NOTAS_W = 172, NOTAS_H = 24;
    private long last = System.currentTimeMillis();

    private float cardsX() {
        CW = Math.min(138, (vw - 40 - GAP * 4) / 5f);
        return (vw - (CW * 5 + GAP * 4)) / 2f;
    }

    @Override
    protected void render(float partial) {
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1f, (now - last) / 1000f);
        last = now;

        Umbra.backgrounds().draw(Backgrounds.Target.MAIN, 0, 0, vw, vh);
        bgAnim = backgroundButton(this, bgAnim, dt);
        float lw = 400, lh = lw * 0.3f;
        Draw.image("logo.png", (vw - lw) / 2f, 70, lw, lh, 0xFFFFFFFF);

        float x0 = cardsX(), y0 = 232;
        for (int i = 0; i < 5; i++) {
            float x = x0 + i * (CW + GAP);
            boolean h = hover(x, y0, CW, CH);
            hoverAnim[i] = approach(hoverAnim[i], h ? 1f : 0f, dt * 7f);
            float a = hoverAnim[i], y = y0 - a * 3f;
            if (a > 0.01f) Draw.glow(x, y, CW, CH, 14, Draw.alpha(0x80FFD36C, a));
            Draw.panel(x, y, CW, CH, 9, Draw.mix(0xD915130F, 0xE6221F1A, a), Draw.mix(0x40F2C94C, 0xCCFFD87C, a));
            Draw.realce(x, y + 0.6f, CW, 9, Draw.alpha(0xFFFFE6A0, 0.35f + 0.5f * a));
            if (a > 0.01f) Draw.cantos(x + 3, y + 3, CW - 6, CH - 6, 8, 1f, Draw.alpha(0xFFF2C94C, a));
            Draw.icon(ICONS[i], x + CW / 2 - 12, y + 20, 24, Draw.mix(0xFFFFE7B0, 0xFFFFFFFF, a));
            UFont.MEDIUM.center(TITLES[i], x + CW / 2, y + 58, 12.5f, Theme.TEXT);
            UFont.REGULAR.center(SUBS[i], x + CW / 2, y + 77, 8.5f, Theme.MUTED);
        }

        // profile bar
        AccountManager acc = Umbra.accounts();
        float pw = 370, ph = 60, px = (vw - pw) / 2f, py = 376;
        Draw.panel(px, py, pw, ph, 9, 0xD915130F, 0x40F2C94C);
        Draw.realce(px, py + 0.6f, pw, 9, 0x80FFE6A0);
        Draw.round(px + 12, py + 10, 40, 40, 4, 0xFF2C2924);
        SkinHeads.draw(acc.current(), px + 14, py + 12, 36);
        UFont.MEDIUM.draw(acc.current(), px + 64, py + 15, 12, Theme.TEXT);
        UFont.REGULAR.draw(acc.currentIsOriginal() ? "Original account" : "Offline account", px + 64, py + 33, 8.5f, Theme.MUTED);
        float bw = 98, bh = 24, bx = px + pw - bw - 14, by = py + (ph - bh) / 2;
        boolean eh = hover(bx, by, bw, bh);
        editAnim = approach(editAnim, eh ? 1f : 0f, dt * 8f);
        Draw.panel(bx, by, bw, bh, bh / 2, Draw.mix(0xFF2A2720, 0xFF403B2F, editAnim), Draw.mix(0x30FFFFFF, 0x99FFD87C, editAnim));
        Draw.icon("pencil", bx + 13, by + 6, 12, 0xFFFFE7B0);
        UFont.MEDIUM.middle("Edit Profile", bx + 31, by + bh / 2, 8.5f, Theme.TEXT);

        // Patchs de atualizacoes (canto inferior direito)
        float nx = vw - NOTAS_W - 16, ny = vh - 54;
        notasAnim = approach(notasAnim, hover(nx, ny, NOTAS_W, NOTAS_H) ? 1f : 0f, dt * 8f);
        if (notasAnim > 0.01f) Draw.glow(nx, ny, NOTAS_W, NOTAS_H, 8, Draw.alpha(0x80FFD36C, notasAnim));
        Draw.panel(nx, ny, NOTAS_W, NOTAS_H, NOTAS_H / 2, Draw.mix(0xD915130F, 0xE0403B2F, notasAnim), Draw.mix(0x66F2C94C, 0xCCFFD87C, notasAnim));
        Draw.icon("file", nx + 13, ny + 6, 12, 0xFFFFE7B0);
        UFont.MEDIUM.middle("Patchs de atualizações", nx + 31, ny + NOTAS_H / 2, 8.5f, Theme.TEXT);

        // footer
        boolean mh = hover(14, vh - 24, 50, 16);
        UFont.REGULAR.draw("Mods", 16, vh - 21, 9, mh ? Theme.TEXT : Theme.DIM);
        UFont.REGULAR.right("UMBRA Client " + Umbra.VERSION + "  |  Minecraft 1.8.9", vw - 16, vh - 21, 9, Theme.DIM);
    }

    /** Top-right "Background" button (also used by the server list). Returns the new hover animation value. */
    static float backgroundButton(UScreen s, float anim, float dt) {
        float bw = 108, bh = 24, bx = s.vw - bw - 16, by = 14;
        anim = approach(anim, s.hover(bx, by, bw, bh) ? 1f : 0f, dt * 8f);
        Draw.panel(bx, by, bw, bh, bh / 2, Draw.mix(0xC015130F, 0xE0403B2F, anim), Draw.mix(0x30FFFFFF, 0x99FFD87C, anim));
        Draw.icon("image", bx + 13, by + 6, 12, 0xFFFFE7B0);
        UFont.MEDIUM.middle("Background", bx + 31, by + bh / 2, 8.5f, Theme.TEXT);
        return anim;
    }

    static boolean backgroundButtonHit(UScreen s, float x, float y) {
        return in(x, y, s.vw - 108 - 16, 14, 108, 24);
    }

    private static float approach(float v, float target, float step) {
        return v < target ? Math.min(target, v + step) : Math.max(target, v - step);
    }

    @Override
    protected void click(float x, float y, int button) {
        if (button != 0) return;
        if (backgroundButtonHit(this, x, y)) {
            clickSound();
            mc.displayGuiScreen(new BackgroundEditorScreen(this, Backgrounds.Target.MAIN));
            return;
        }
        float x0 = cardsX();
        for (int i = 0; i < 5; i++) {
            if (in(x, y, x0 + i * (CW + GAP), 232 - 3, CW, CH + 3)) {
                clickSound();
                open(i);
                return;
            }
        }
        if (in(x, y, vw - NOTAS_W - 16, vh - 54, NOTAS_W, NOTAS_H)) {
            clickSound();
            mc.displayGuiScreen(new PatchNotesScreen(this));
            return;
        }
        float pw = 370, px = (vw - pw) / 2f, bw = 98, bh = 24;
        if (in(x, y, px + pw - bw - 14, 376 + (60 - bh) / 2, bw, bh)) {
            clickSound();
            mc.displayGuiScreen(new AltManagerScreen(this));
        } else if (in(x, y, 14, vh - 24, 50, 16)) {
            clickSound();
            mc.displayGuiScreen(new GuiModList(this));
        }
    }

    private void open(int i) {
        switch (i) {
            case 0:
                mc.displayGuiScreen(new GuiSelectWorld(this));
                break;
            case 1:
                mc.displayGuiScreen(new ServerListScreen(this));
                break;
            case 2:
                mc.displayGuiScreen(new AltManagerScreen(this));
                break;
            case 3:
                mc.displayGuiScreen(new GuiOptions(this, mc.gameSettings));
                break;
            default:
                mc.shutdown();
        }
    }

    @Override
    protected void key(char c, int code) {
        // ESC does nothing on the title screen
    }
}
