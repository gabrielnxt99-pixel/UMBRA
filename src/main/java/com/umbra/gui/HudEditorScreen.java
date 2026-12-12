package com.umbra.gui;

import com.umbra.Umbra;
import com.umbra.module.HudModule;
import com.umbra.render.Theme;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.List;

/** Drag to move, wheel to resize, right click to reset size, ESC to go back. */
public final class HudEditorScreen extends GuiScreen {

    private final GuiScreen parent;
    private HudModule dragging;
    private int offX, offY;
    private boolean snapX, snapY;

    public HudEditorScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        ScaledResolution sr = new ScaledResolution(mc);
        Gui.drawRect(0, 0, width, height, 0x50000000);
        if (dragging != null && snapX) Gui.drawRect(width / 2, 0, width / 2 + 1, height, Theme.ACCENT);
        if (dragging != null && snapY) Gui.drawRect(0, height / 2, width, height / 2 + 1, Theme.ACCENT);
        List<HudModule> list = Umbra.modules().hud();
        for (int i = 0; i < list.size(); i++) if (list.get(i).enabled()) list.get(i).renderAt(sr);
        HudModule over = dragging != null ? dragging : at(mouseX, mouseY, sr);
        for (int i = 0; i < list.size(); i++) {
            HudModule m = list.get(i);
            if (!m.enabled()) continue;
            int x = m.x(sr), y = m.y(sr), w = Math.max(m.scaledW(), 6), h = Math.max(m.scaledH(), 6);
            int c = m == over ? Theme.ACCENT : 0x60FFFFFF;
            Gui.drawRect(x - 1, y - 1, x + w + 1, y, c);
            Gui.drawRect(x - 1, y + h, x + w + 1, y + h + 1, c);
            Gui.drawRect(x - 1, y, x, y + h, c);
            Gui.drawRect(x + w, y, x + w + 1, y + h, c);
            if (m == over) {
                String label = m.name() + " " + Math.round(m.scale() * 100) + "%";
                fontRendererObj.drawString(label, x, y > 12 ? y - 11 : y + h + 3, Theme.ACCENT, true);
            }
        }
        String a = "Drag to move  |  Scroll to resize", b = "Right click resets size  |  ESC to go back";
        fontRendererObj.drawString(a, (width - fontRendererObj.getStringWidth(a)) / 2f, height / 2f - 10, 0x90FFFFFF, true);
        fontRendererObj.drawString(b, (width - fontRendererObj.getStringWidth(b)) / 2f, height / 2f + 2, 0x90FFFFFF, true);
    }

    private HudModule at(int mx, int my, ScaledResolution sr) {
        List<HudModule> list = Umbra.modules().hud();
        for (int i = list.size() - 1; i >= 0; i--) {
            HudModule m = list.get(i);
            if (!m.enabled()) continue;
            int x = m.x(sr), y = m.y(sr);
            if (mx >= x && mx < x + Math.max(m.scaledW(), 6) && my >= y && my < y + Math.max(m.scaledH(), 6)) return m;
        }
        return null;
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        ScaledResolution sr = new ScaledResolution(mc);
        HudModule m = at(mx, my, sr);
        if (m == null) return;
        if (button == 0) {
            dragging = m;
            offX = mx - m.x(sr);
            offY = my - m.y(sr);
        } else if (button == 1) {
            m.setScale(1f);
            Umbra.config().markDirty();
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int button, long time) {
        if (dragging == null) return;
        ScaledResolution sr = new ScaledResolution(mc);
        int w = dragging.scaledW(), h = dragging.scaledH();
        int x = mx - offX, y = my - offY;
        snapX = snapY = false;
        if (!isShiftKeyDown()) {
            if (Math.abs(x + w / 2 - width / 2) <= 5) {
                x = width / 2 - w / 2;
                snapX = true;
            }
            if (Math.abs(y + h / 2 - height / 2) <= 5) {
                y = height / 2 - h / 2;
                snapY = true;
            }
        }
        dragging.move(Math.max(0, Math.min(width - w, x)), Math.max(0, Math.min(height - h, y)), sr);
        Umbra.config().markDirty();
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        dragging = null;
        snapX = snapY = false;
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int mx = Mouse.getEventX() * width / mc.displayWidth;
        int my = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        ScaledResolution sr = new ScaledResolution(mc);
        HudModule m = dragging != null ? dragging : at(mx, my, sr);
        if (m != null) {
            m.setScale(m.scale() + (wheel > 0 ? 0.05f : -0.05f));
            Umbra.config().markDirty();
        }
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        if (code == Keyboard.KEY_ESCAPE) mc.displayGuiScreen(parent);
    }

    @Override
    public void onGuiClosed() {
        Umbra.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
