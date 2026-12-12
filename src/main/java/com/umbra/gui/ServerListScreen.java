package com.umbra.gui;

import com.umbra.Umbra;
import com.umbra.cosmetics.Backgrounds;
import com.umbra.render.Draw;
import com.umbra.render.Tex;
import com.umbra.render.Theme;
import com.umbra.render.UFont;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenAddServer;
import net.minecraft.client.gui.GuiScreenServerList;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.network.OldServerPinger;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.FMLClientHandler;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.net.UnknownHostException;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** UMBRA server list (replaces the vanilla Multiplayer screen). */
public final class ServerListScreen extends UScreen {

    private static final ResourceLocation UNKNOWN = new ResourceLocation("textures/misc/unknown_server.png");
    private static final ExecutorService PINGER = Executors.newFixedThreadPool(5, r -> {
        Thread t = new Thread(r, "Umbra ping");
        t.setDaemon(true);
        return t;
    });
    private static final String[] BTN = {"Join Server", "Direct Connect", "Add Server", "Refresh", "Cancel"};
    private static final String[] BTN_SUB = {"Join the selected server.", "Enter an IP address.", "Add to your server list.", "Reload server list.", "Back to title screen."};
    private static final String[] BTN_ICON = {"link", "world", "plus", "refresh", "close"};
    private static final int ADD = 1, EDIT = 2, DIRECT = 3, DELETE = 4;
    private static final float ROW = 40;
    /** The list and the buttons are drawn this much bigger, centred, below the title. */
    private static final float S = 1.25f, OY = 312 - S * 308;

    private final GuiScreen parent;
    private final OldServerPinger pinger = new OldServerPinger();
    private final Map<ServerData, Object[]> motdCache = new HashMap<>();
    private final Map<String, Object[]> icons = new HashMap<>();
    private final float[] btnAnim = new float[5];
    private float bgAnim;
    private ServerList servers;
    private int selected = -1, pending;
    private ServerData temp;
    private float scrollY;
    private long lastClick, last = System.currentTimeMillis();

    // layout
    private float lx, ly, lw, lh, by, bw;

    public ServerListScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        super.initGui();
        if (servers == null) {
            // Forge keeps per-server data (ping extras, blocked servers) in maps that only this call creates;
            // joining or pinging without it crashes with a NullPointerException.
            FMLClientHandler.instance().setupServerList();
            servers = new ServerList(mc);
            servers.loadServerList();
            for (int i = 0; i < servers.countServers(); i++) ping(servers.getServerData(i));
        }
    }

    private void ping(final ServerData s) {
        s.field_78841_f = true;
        s.pingToServer = -2L;
        s.serverMOTD = "";
        s.populationInfo = "";
        PINGER.submit(() -> {
            try {
                pinger.ping(s);
            } catch (UnknownHostException e) {
                s.pingToServer = -1L;
                s.serverMOTD = "§4Can't resolve hostname";
            } catch (Exception e) {
                s.pingToServer = -1L;
                s.serverMOTD = "§4Can't connect to server.";
            }
        });
    }

    @Override
    public void updateScreen() {
        pinger.pingPendingNetworks();
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        pinger.clearPendingNetworks();
    }

    private float ivw() {
        return vw / S;
    }

    private void layoutAll() {
        float vw = ivw();
        lw = Math.min(450, vw - 60);
        lx = (vw - lw) / 2f;
        ly = 158;
        lh = 244;
        bw = Math.min(152, (vw - 40 - 32) / 5f);
        by = 418;
    }

    @Override
    protected void render(float partial) {
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1f, (now - last) / 1000f);
        last = now;
        layoutAll();

        Backgrounds bgs = Umbra.backgrounds();
        bgs.draw(Backgrounds.Target.SERVERS, 0, 0, vw, vh);
        float tw = 330, th = tw * 262f / 1000f;
        Draw.image("mp_title.png", (vw - tw) / 2f, 12, tw, th, 0xFFFFFFFF);
        bgAnim = MainMenuScreen.backgroundButton(this, bgAnim, dt);
        float sw = 150, sideX = Math.min(vw * 0.84f, vw - 90) - sw / 2f;
        if (!bgs.custom(Backgrounds.Target.SERVERS) && sideX > (lx + lw) * S + 12) { // the side text belongs to the client's own art
            Draw.image("mp_side.png", sideX, 150, sw, sw * 104f / 460f, 0xFFFFFFFF);
        }

        // everything below is drawn in the enlarged space
        float omx = mx, omy = my;
        mx = mx / S;
        my = (my - OY) / S;
        GlStateManager.pushMatrix();
        GlStateManager.translate(0f, OY, 0f);
        GlStateManager.scale(S, S, 1f);

        // list panel
        Draw.glow(lx, ly, lw, lh, 16, 0x40000000);
        Draw.panel(lx, ly, lw, lh, 10, 0xC00E0C09, 0x66F2C94C);
        Draw.moldura(lx, ly, lw, lh, 10);
        float ix = lx + 8, iy = ly + 8, iw = lw - 16, ih = lh - 16;
        Draw.panel(ix, iy, iw, ih, 7, 0xCC0A0907, 0x33F2C94C);
        int count = servers.countServers();
        float content = count * ROW;
        float maxScroll = Math.max(0, content - (ih - 8));
        scrollY = Math.max(0, Math.min(scrollY, maxScroll));
        scissor(ix + 2, iy + 4, iw - 4, ih - 8);
        for (int i = 0; i < count; i++) {
            float ry = iy + 4 + i * ROW - scrollY;
            if (ry + ROW < iy || ry > iy + ih) continue;
            drawEntry(servers.getServerData(i), i, ix + 4, ry, iw - 18);
        }
        endScissor();
        if (count == 0) UFont.REGULAR.center("No servers yet. Click Add Server.", lx + lw / 2, ly + lh / 2 - 6, 9, Theme.MUTED);
        if (maxScroll > 0) {
            float trackH = ih - 12, bar = Math.max(20, trackH * (ih - 8) / content);
            Draw.round(ix + iw - 7, iy + 6, 3, trackH, 1.5f, 0x14FFFFFF);
            Draw.round(ix + iw - 7, iy + 6 + (trackH - bar) * scrollY / maxScroll, 3, bar, 1.5f, 0xAAFFDF95);
        }

        // buttons
        float bx0 = (ivw() - (bw * 5 + 32)) / 2f;
        for (int i = 0; i < 5; i++) {
            float x = bx0 + i * (bw + 8);
            boolean enabled = i != 0 || selected >= 0;
            boolean h = enabled && hover(x, by, bw, 40);
            btnAnim[i] += ((h ? 1f : 0f) - btnAnim[i]) * Math.min(1f, dt * 12f);
            float a = btnAnim[i];
            if (a > 0.02f) Draw.glow(x, by, bw, 40, 10, Draw.alpha(0x70FFD36C, a));
            Draw.panel(x, by, bw, 40, 7, Draw.mix(0xCC13110D, 0xE024211A, a), Draw.mix(0x40FFFFFF, 0xAAFFDF95, a));
            int c = enabled ? Theme.TEXT : Theme.DIM;
            Draw.icon(BTN_ICON[i], x + 12, by + 12, 16, enabled ? 0xFFFFF2D3 : Theme.DIM);
            UFont.MEDIUM.draw(BTN[i], x + 38, by + 9, 9, c);
            UFont.REGULAR.draw(UFont.REGULAR.trim(BTN_SUB[i], 6.8f, bw - 44), x + 38, by + 22, 6.8f, enabled ? Theme.MUTED : Theme.DIM);
        }
        GlStateManager.popMatrix();
        mx = omx;
        my = omy;
    }

    @Override
    protected void scissor(float x, float y, float w, float h) {
        super.scissor(x * S, y * S + OY, w * S, h * S);
    }

    private void drawEntry(ServerData s, int i, float x, float y, float w) {
        boolean sel = i == selected;
        boolean h = hover(x, y, w, ROW - 2) && my > ly + 12 && my < ly + lh - 12;
        if (sel) {
            Draw.round(x, y + 1, w, ROW - 3, 5, 0x2AFFD87C);
            Draw.round(x, y + 8, 2.5f, ROW - 18, 1.2f, Theme.ACCENT);
        } else if (h) {
            Draw.round(x, y + 1, w, ROW - 3, 5, 0x0EFFFFFF);
        }
        if (i > 0) Draw.rect(x + 40, y, w - 46, 0.5f, 0x16FFFFFF);

        drawIcon(s, x + 8, y + 5, 30);
        float tx = x + 46, right = x + w - 6;
        UFont.MEDIUM.draw(UFont.MEDIUM.trim(s.serverName, 9.5f, w - 150), tx, y + 4, 9.5f, Theme.TEXT);

        // MOTD (vanilla font for colour codes)
        String[] lines = motd(s, (int) ((w - 110) / 0.72f));
        FontRenderer fr = mc.fontRendererObj;
        GlStateManager.pushMatrix();
        GlStateManager.translate(tx, y + 17.5f, 0f);
        GlStateManager.scale(0.72f, 0.72f, 1f);
        for (int l = 0; l < lines.length && l < 2; l++) fr.drawString(lines[l], 0f, l * 10f, 0xFFB8B3A8, true);
        GlStateManager.popMatrix();
        Draw.color(0xFFFFFFFF);

        // status: players + ping bars
        long ping = s.pingToServer;
        if (ping == -2L) {
            int phase = (int) (System.currentTimeMillis() / 150 % 8);
            bars(right - 16, y + 7, phase < 5 ? phase + 1 : 9 - phase, 0xFFC9B586);
        } else if (ping < 0) {
            Draw.icon("close", right - 16, y + 6, 13, 0xFFFF4B4B);
        } else {
            int lvl = ping < 150 ? 5 : ping < 300 ? 4 : ping < 600 ? 3 : ping < 1000 ? 2 : 1;
            bars(right - 16, y + 7, lvl, 0xFFFFD46F);
            boolean wrongVersion = s.version != 47;
            String info = strip(wrongVersion ? s.gameVersion : s.populationInfo);
            UFont.REGULAR.right(info, right - 22, y + 5.5f, 8.2f, wrongVersion ? Theme.RED : 0xFFCCC6B9);
        }
        if (h) {
            boolean he = hover(right - 34, y + 22, 12, 12), hd = hover(right - 16, y + 22, 12, 12);
            Draw.icon("pencil", right - 33, y + 23, 10, he ? Theme.TEXT : Theme.DIM);
            Draw.icon("trash", right - 15, y + 23, 10, hd ? Theme.RED : Theme.DIM);
        }
    }

    private static void bars(float x, float y, int level, int color) {
        for (int b = 0; b < 5; b++) {
            float bh = 2.5f + b * 1.6f;
            Draw.rect(x + b * 3f, y + 9 - bh, 2f, bh, b < level ? color : 0x30FFFFFF);
        }
    }

    private String[] motd(ServerData s, int width) {
        String text = s.serverMOTD == null || s.serverMOTD.isEmpty() ? (s.pingToServer == -2L ? "§8Pinging..." : "") : s.serverMOTD;
        Object[] c = motdCache.get(s);
        if (c == null || c[0] != text) {
            List<String> l = mc.fontRendererObj.listFormattedStringToWidth(text, width);
            c = new Object[]{text, l.toArray(new String[0])};
            motdCache.put(s, c);
        }
        return (String[]) c[1];
    }

    private void drawIcon(ServerData s, float x, float y, float size) {
        String b64 = s.getBase64EncodedIconData();
        Object[] c = icons.get(s.serverIP);
        if (b64 != null && (c == null || c[0] != b64)) {
            if (c != null && c[1] != null) GL11.glDeleteTextures(((Tex.Image) c[1]).id);
            Tex.Image img = null;
            try {
                BufferedImage bi = ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(b64.replace("\n", ""))));
                if (bi != null && bi.getWidth() == 64 && bi.getHeight() == 64) img = Tex.upload(bi, true);
            } catch (Exception ignored) {
            }
            c = new Object[]{b64, img};
            icons.put(s.serverIP, c);
        }
        Draw.color(0xFFFFFFFF);
        if (b64 != null && c != null && c[1] != null) {
            ((Tex.Image) c[1]).bind();
        } else {
            mc.getTextureManager().bindTexture(UNKNOWN);
        }
        Draw.tex(x, y, size, size, 0, 0, 1, 1);
    }

    private static String strip(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '§') i++;
            else b.append(ch);
        }
        return b.toString();
    }

    // ------------------------------------------------------------------ actions

    private void join(ServerData s) {
        FMLClientHandler.instance().connectToServer(this, s);
    }

    private void action(int i) {
        switch (i) {
            case 0:
                if (selected >= 0) join(servers.getServerData(selected));
                break;
            case 1:
                pending = DIRECT;
                temp = new ServerData(I18n.format("selectServer.defaultName"), "", false);
                mc.displayGuiScreen(new GuiScreenServerList(this, temp));
                break;
            case 2:
                pending = ADD;
                temp = new ServerData(I18n.format("selectServer.defaultName"), "", false);
                mc.displayGuiScreen(new GuiScreenAddServer(this, temp));
                break;
            case 3:
                mc.displayGuiScreen(new ServerListScreen(parent));
                break;
            default:
                mc.displayGuiScreen(parent);
        }
    }

    private void edit(int i) {
        ServerData s = servers.getServerData(i);
        selected = i;
        pending = EDIT;
        temp = new ServerData(s.serverName, s.serverIP, false);
        temp.copyFrom(s);
        mc.displayGuiScreen(new GuiScreenAddServer(this, temp));
    }

    private void delete(int i) {
        String name = servers.getServerData(i).serverName;
        selected = i;
        pending = DELETE;
        mc.displayGuiScreen(new GuiYesNo(this, I18n.format("selectServer.deleteQuestion"),
                "'" + name + "' " + I18n.format("selectServer.deleteWarning"),
                I18n.format("selectServer.deleteButton"), I18n.format("gui.cancel"), i));
    }

    @Override
    public void confirmClicked(boolean ok, int id) {
        int p = pending;
        pending = 0;
        if (ok) {
            if (p == ADD) {
                servers.addServerData(temp);
                servers.saveServerList();
                selected = servers.countServers() - 1;
                ping(temp);
            } else if (p == EDIT && selected >= 0) {
                ServerData s = servers.getServerData(selected);
                s.serverName = temp.serverName;
                s.serverIP = temp.serverIP;
                s.copyFrom(temp);
                servers.saveServerList();
                ping(s);
            } else if (p == DIRECT) {
                join(temp);
                return;
            } else if (p == DELETE && selected >= 0) {
                servers.removeServerData(selected);
                servers.saveServerList();
                selected = -1;
            }
        }
        mc.displayGuiScreen(this);
    }

    @Override
    protected void click(float x, float y, int button) {
        layoutAll();
        if (button == 0 && MainMenuScreen.backgroundButtonHit(this, x, y)) {
            clickSound();
            mc.displayGuiScreen(new BackgroundEditorScreen(this, Backgrounds.Target.SERVERS));
            return;
        }
        x = x / S;
        y = (y - OY) / S;
        float bx0 = (ivw() - (bw * 5 + 32)) / 2f;
        for (int i = 0; i < 5; i++) {
            if (in(x, y, bx0 + i * (bw + 8), by, bw, 40) && (i != 0 || selected >= 0)) {
                clickSound();
                action(i);
                return;
            }
        }
        float ix = lx + 8, iy = ly + 8, iw = lw - 16, ih = lh - 16;
        if (!in(x, y, ix, iy + 4, iw - 10, ih - 8)) return;
        int i = (int) ((y - iy - 4 + scrollY) / ROW);
        if (i < 0 || i >= servers.countServers()) return;
        float ry = iy + 4 + i * ROW - scrollY, right = ix + 4 + iw - 18 - 6;
        if (in(x, y, right - 34, ry + 22, 12, 12)) {
            clickSound();
            edit(i);
            return;
        }
        if (in(x, y, right - 16, ry + 22, 12, 12)) {
            clickSound();
            delete(i);
            return;
        }
        boolean dbl = i == selected && System.currentTimeMillis() - lastClick < 300;
        selected = i;
        lastClick = System.currentTimeMillis();
        if (dbl) join(servers.getServerData(i));
    }

    @Override
    protected void scroll(float x, float y, int dir) {
        scrollY -= dir * ROW;
    }

    @Override
    protected void key(char c, int code) {
        int n = servers.countServers();
        if (code == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
        } else if (code == Keyboard.KEY_RETURN && selected >= 0) {
            join(servers.getServerData(selected));
        } else if (code == Keyboard.KEY_DELETE && selected >= 0) {
            delete(selected);
        } else if (code == Keyboard.KEY_F5) {
            action(3);
        } else if (code == Keyboard.KEY_UP && n > 0) {
            selected = selected <= 0 ? 0 : selected - 1;
            keepVisible();
        } else if (code == Keyboard.KEY_DOWN && n > 0) {
            selected = Math.min(n - 1, selected + 1);
            keepVisible();
        }
    }

    private void keepVisible() {
        float view = lh - 24, top = selected * ROW;
        if (top < scrollY) scrollY = top;
        if (top + ROW > scrollY + view) scrollY = top + ROW - view;
    }
}
