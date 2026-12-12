package com.umbra.module.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.umbra.module.Module;
import com.umbra.module.Setting;
import com.umbra.module.Slider;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Arrays;

/** Replaces the vanilla crosshair with a 15x15 pixel drawing made in the Crosshair Editor. */
public final class CrosshairModule extends Module {

    public static final int N = 15, C = N / 2;
    public static final String[] PRESETS = {"Vanilla", "Cross", "Dot", "Circle", "X", "T", "Square", "Clear"};

    public static final Setting OUTLINE = new Setting("outline", "Black outline", false);
    private static final Setting TARGET = new Setting("target", "Red when aiming at a player", false);
    private static final Setting INVERT = new Setting("invert", "Invert colors (like vanilla)", false);
    private static final Setting THIRD = new Setting("thirdPerson", "Show in third person", false);
    private static final Setting[] SETTINGS = {OUTLINE, TARGET, INVERT, THIRD};
    public static final Slider SIZE = new Slider("size", "Size", 0.5f, 3f, 0.25f, 1f);
    public static final Slider RED = new Slider("red", "Red", 0, 255, 1, 255);
    public static final Slider GREEN = new Slider("green", "Green", 0, 255, 1, 255);
    public static final Slider BLUE = new Slider("blue", "Blue", 0, 255, 1, 255);
    public static final Slider OPACITY = new Slider("opacity", "Opacity %", 10, 100, 5, 100);
    private static final Slider[] SLIDERS = {SIZE, RED, GREEN, BLUE, OPACITY};

    /** Row by row, N * N cells; true = painted. */
    public final boolean[] pixels = new boolean[N * N];

    public CrosshairModule() {
        super("crosshair", "Crosshair", "Your own crosshair, drawn in the editor.", "crosshair", Category.HUD, false);
        preset("Vanilla");
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    public Slider[] sliders() {
        return SLIDERS;
    }

    public boolean get(int x, int y) {
        return pixels[y * N + x];
    }

    public void set(int x, int y, boolean on) {
        if (x >= 0 && y >= 0 && x < N && y < N) pixels[y * N + x] = on;
    }

    public void preset(String name) {
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                int dx = x - C, dy = y - C, ax = Math.abs(dx), ay = Math.abs(dy);
                boolean on;
                switch (name) {
                    case "Vanilla":
                        on = dx == 0 && ay <= 4 || dy == 0 && ax <= 4;
                        break;
                    case "Cross":
                        on = dx == 0 && ay >= 2 && ay <= 5 || dy == 0 && ax >= 2 && ax <= 5;
                        break;
                    case "Dot":
                        on = ax + ay <= 1;
                        break;
                    case "Circle":
                        on = Math.abs(Math.sqrt(dx * dx + dy * dy) - 5) < 0.5 || ax + ay == 0;
                        break;
                    case "X":
                        on = ax == ay && ax >= 2 && ax <= 5;
                        break;
                    case "T":
                        on = dy == 0 && ax >= 2 && ax <= 5 || dx == 0 && dy >= 2 && dy <= 5;
                        break;
                    case "Square":
                        on = Math.max(ax, ay) == 4 || ax + ay == 0;
                        break;
                    default:
                        on = false;
                }
                pixels[y * N + x] = on;
            }
        }
    }

    /** ARGB colour picked by the user. */
    public int baseColor() {
        return Math.round(OPACITY.value * 2.55f) << 24 | Math.round(RED.value) << 16 | Math.round(GREEN.value) << 8 | Math.round(BLUE.value);
    }

    /** ARGB colour right now (red while aiming at a player, if that option is on). */
    private int color() {
        int c = baseColor();
        if (TARGET.value && mc.objectMouseOver != null && mc.objectMouseOver.entityHit instanceof EntityPlayer) return c & 0xFF000000 | 0xFF3B3B;
        return c;
    }

    /** Size of one crosshair cell in real screen pixels. */
    public static int cellPixels(int guiScale) {
        return Math.max(1, Math.round(guiScale * SIZE.value));
    }

    private boolean visible() {
        if (mc.thePlayer == null) return false;
        if (mc.gameSettings.thirdPersonView != 0 && !THIRD.value) return false;
        if (mc.gameSettings.showDebugInfo && !mc.thePlayer.hasReducedDebug() && !mc.gameSettings.reducedDebugInfo) return false;
        return !mc.playerController.isSpectator() || mc.pointedEntity != null;
    }

    /** Draws the crosshair at the centre of the screen, pixel-exact. Called instead of the vanilla one. */
    public void render(ScaledResolution sr) {
        if (!visible()) return;
        int sf = sr.getScaleFactor(), px = cellPixels(sf);
        // centre of the vanilla crosshair's middle pixel, doubled to stay in whole numbers
        int cx2 = sr.getScaledWidth() / 2 * sf * 2 + sf, cy2 = sr.getScaledHeight() / 2 * sf * 2 + sf;
        int left = (cx2 - px) / 2 - C * px, top = (cy2 - px) / 2 - C * px;
        GlStateManager.pushMatrix();
        GlStateManager.scale(1f / sf, 1f / sf, 1f);
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        if (INVERT.value) {
            GlStateManager.tryBlendFuncSeparate(775, 769, 1, 0);
            cells(left, top, px, 0, 0xFFFFFFFF);
        } else {
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            int c = color();
            if (OUTLINE.value) cells(left, top, px, Math.max(1, px / 2), c & 0xFF000000);
            cells(left, top, px, 0, c);
        }
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.popMatrix();
    }

    /** One batch of quads for all painted cells, each grown by {@code grow} pixels (for the outline). */
    private void cells(int left, int top, int px, int grow, int argb) {
        GlStateManager.color((argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f, (argb & 255) / 255f, (argb >>> 24) / 255f);
        WorldRenderer wr = Tessellator.getInstance().getWorldRenderer();
        wr.begin(7, DefaultVertexFormats.POSITION);
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                if (!pixels[y * N + x]) continue;
                double x0 = left + x * px - grow, y0 = top + y * px - grow, x1 = x0 + px + grow * 2, y1 = y0 + px + grow * 2;
                wr.pos(x0, y1, 0).endVertex();
                wr.pos(x1, y1, 0).endVertex();
                wr.pos(x1, y0, 0).endVertex();
                wr.pos(x0, y0, 0).endVertex();
            }
        }
        Tessellator.getInstance().draw();
    }

    @Override
    protected void saveExtra(JsonObject o) {
        JsonArray rows = new JsonArray();
        for (int y = 0; y < N; y++) {
            StringBuilder b = new StringBuilder(N);
            for (int x = 0; x < N; x++) b.append(pixels[y * N + x] ? '#' : '.');
            rows.add(new JsonPrimitive(b.toString()));
        }
        o.add("pixels", rows);
    }

    @Override
    protected void loadExtra(JsonObject o) {
        if (!o.has("pixels") || !o.get("pixels").isJsonArray()) return;
        Arrays.fill(pixels, false);
        int y = 0;
        for (JsonElement row : o.get("pixels").getAsJsonArray()) {
            String r = row.getAsString();
            for (int x = 0; x < N && x < r.length() && y < N; x++) pixels[y * N + x] = r.charAt(x) == '#';
            y++;
        }
    }
}
