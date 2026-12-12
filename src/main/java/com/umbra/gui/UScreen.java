package com.umbra.gui;

import com.umbra.Umbra;
import com.umbra.render.Draw;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

/**
 * Base screen that lays out in a virtual canvas 540 units tall (width follows the window's aspect),
 * so menus look the same at any resolution or GUI scale.
 */
public abstract class UScreen extends GuiScreen {

    protected float vw, vh, k;
    protected float mx, my;
    private TextField focused;

    protected abstract void render(float partial);

    protected void click(float x, float y, int button) {
    }

    protected void release(float x, float y, int button) {
    }

    protected void drag(float x, float y) {
    }

    protected void scroll(float x, float y, int dir) {
    }

    protected void key(char c, int code) {
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        layout();
    }

    private void layout() {
        k = mc.displayHeight / 540f;
        if (k <= 0) k = 1;
        vw = mc.displayWidth / k;
        vh = mc.displayHeight / k;
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        Umbra.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        layout();
        mx = Mouse.getX() / k;
        my = (mc.displayHeight - Mouse.getY() - 1) / k;
        ScaledResolution sr = new ScaledResolution(mc);
        float s = k / sr.getScaleFactor();
        GlStateManager.pushMatrix();
        GlStateManager.scale(s, s, 1f);
        Draw.begin();
        render(partial);
        Draw.end();
        GlStateManager.popMatrix();
    }

    private float ex() {
        return Mouse.getEventX() / k;
    }

    private float ey() {
        return (mc.displayHeight - Mouse.getEventY() - 1) / k;
    }

    @Override
    protected void mouseClicked(int x, int y, int button) throws IOException {
        if (focused != null && !focused.hover(ex(), ey())) focused = null;
        click(ex(), ey(), button);
    }

    @Override
    protected void mouseReleased(int x, int y, int button) {
        release(ex(), ey(), button);
    }

    @Override
    protected void mouseClickMove(int x, int y, int button, long time) {
        drag(ex(), ey());
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int w = Mouse.getEventDWheel();
        if (w != 0) scroll(ex(), ey(), w > 0 ? 1 : -1);
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        if (focused != null && focused.type(c, code)) return;
        key(c, code);
    }

    protected void focus(TextField f) {
        focused = f;
    }

    protected boolean isFocused(TextField f) {
        return focused == f;
    }

    protected static boolean in(float px, float py, float x, float y, float w, float h) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    protected boolean hover(float x, float y, float w, float h) {
        return in(mx, my, x, y, w, h);
    }

    protected void clickSound() {
        mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1f));
    }

    /** Clips drawing to a virtual-space rectangle. */
    protected void scissor(float x, float y, float w, float h) {
        GL11.glEnable(3089);
        GL11.glScissor((int) (x * k), (int) (mc.displayHeight - (y + h) * k), (int) (w * k), (int) (h * k));
    }

    protected void endScissor() {
        GL11.glDisable(3089);
    }

    /** Simple single-line text input. */
    protected final class TextField {
        public String text = "";
        public final String placeholder;
        public final int max;
        public final boolean nickOnly;
        float x, y, w, h;

        public TextField(String placeholder, int max, boolean nickOnly) {
            this.placeholder = placeholder;
            this.max = max;
            this.nickOnly = nickOnly;
        }

        boolean hover(float px, float py) {
            return in(px, py, x, y, w, h);
        }

        /** Draws the field; call click() on it from the screen's click handler. */
        public void draw(float x, float y, float w, float h, float size, int fill, int line) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            boolean f = isFocused(this);
            Draw.panel(x, y, w, h, 5, fill, f ? 0xAAFFD87C : (hover(mx, my) ? 0x40FFFFFF : line));
            float tx = x + 10;
            com.umbra.render.UFont font = com.umbra.render.UFont.REGULAR;
            if (text.isEmpty() && !f) {
                font.middle(placeholder, tx, y + h / 2, size, 0xFF90897A);
            } else {
                String shown = text;
                while (font.width(shown, size) > w - 20 && shown.length() > 0) shown = shown.substring(1);
                font.middle(shown, tx, y + h / 2, size, 0xFFF0F0F5);
                if (f && System.currentTimeMillis() / 500 % 2 == 0) {
                    float cx = tx + font.width(shown, size) + 1;
                    Draw.rect(cx, y + h / 2 - size * 0.55f, 0.8f, size * 1.1f, 0xFFF0F0F5);
                }
            }
        }

        public boolean click(float px, float py) {
            if (hover(px, py)) {
                focus(this);
                return true;
            }
            return false;
        }

        boolean type(char c, int code) {
            if (code == Keyboard.KEY_ESCAPE) {
                focus(null);
                return true;
            }
            if (code == Keyboard.KEY_BACK) {
                if (!text.isEmpty()) text = isCtrlKeyDown() ? "" : text.substring(0, text.length() - 1);
                return true;
            }
            if (isCtrlKeyDown() && code == Keyboard.KEY_V) {
                for (char ch : getClipboardString().toCharArray()) add(ch);
                return true;
            }
            if (code == Keyboard.KEY_RETURN || code == Keyboard.KEY_TAB) return false;
            if (c >= 32 && c != 127) {
                add(c);
                return true;
            }
            return false;
        }

        private void add(char c) {
            if (text.length() >= max) return;
            if (nickOnly && !(c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_')) return;
            if (c < 32 || c == 127) return;
            text += c;
        }
    }
}
