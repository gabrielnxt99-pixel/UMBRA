package com.umbra.module.impl;

import com.umbra.Umbra;
import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import com.umbra.render.Draw;
import com.umbra.render.UFont;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.List;

/**
 * Clean 2D name tags above players, visible through walls: name, health and (optionally) armor + held item.
 * Positions are projected during world rendering and drawn on the HUD pass.
 */
public final class NameTagsModule extends Module implements ModuleManager.World3D, ModuleManager.Overlay2D {

    private static final Setting HEALTH = new Setting("health", "Show health", true);
    private static final Setting ARMOR = new Setting("armor", "Show armor & held item", true);
    private static final Setting INVIS = new Setting("invisible", "Show invisible players", false);
    private static final Setting NPCS = new Setting("npcs", "Ignore NPCs (bots)", true);
    private static final Setting FRIENDS = new Setting("friends", "Highlight friends", true);
    /** GLAD: so o nick real, amigos em verde e o resto em vermelho (sem tag, rank nem cores do servidor) */
    private static final Setting GLAD = new Setting("glad", "GLAD (nick only: friends green, enemies red)", false);
    private static final Setting[] SETTINGS = {HEALTH, ARMOR, INVIS, NPCS, FRIENDS, GLAD};
    private static final int MAX = 128;

    private final FloatBuffer model = floats(16), proj = floats(16), win = floats(3);
    private final IntBuffer view = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asIntBuffer();
    private final EntityPlayer[] tags = new EntityPlayer[MAX];
    private final float[] tx = new float[MAX], ty = new float[MAX], dist = new float[MAX];
    private int count;

    public NameTagsModule() {
        super("nametags", "NameTags", "Clean name tags with health and armor, through walls.", "tag", Category.RENDER, false);
    }

    private static FloatBuffer floats(int n) {
        return ByteBuffer.allocateDirect(n * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    protected void onDisable() {
        count = 0;
    }

    /** True if vanilla name tags should be hidden for this entity. */
    public boolean replaces(Object entity) {
        return enabled() && entity instanceof EntityPlayer;
    }

    @Override
    public void render3D(float pt) {
        count = 0;
        if (mc.theWorld == null) return;
        GL11.glGetFloat(2982, model);
        GL11.glGetFloat(2983, proj);
        GL11.glGetInteger(2978, view);
        RenderManager rm = mc.getRenderManager();
        List<EntityPlayer> players = mc.theWorld.playerEntities;
        for (int i = 0; i < players.size() && count < MAX; i++) {
            EntityPlayer p = players.get(i);
            if (!TracersModule.target(p, NPCS.value) || p.isInvisible() && !INVIS.value) continue;
            double x = p.lastTickPosX + (p.posX - p.lastTickPosX) * pt - rm.viewerPosX;
            double y = p.lastTickPosY + (p.posY - p.lastTickPosY) * pt - rm.viewerPosY + p.height + (p.isSneaking() ? 0.15 : 0.35);
            double z = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * pt - rm.viewerPosZ;
            win.clear();
            if (!GLU.gluProject((float) x, (float) y, (float) z, model, proj, view, win)) continue;
            float wz = win.get(2);
            if (wz < 0f || wz >= 1f) continue;
            tags[count] = p;
            tx[count] = win.get(0);
            ty[count] = mc.displayHeight - win.get(1);
            dist[count] = (float) Math.sqrt(x * x + y * y + z * z);
            count++;
        }
        // far tags first, so near ones are drawn on top
        for (int i = 1; i < count; i++) {
            for (int j = i; j > 0 && dist[j] > dist[j - 1]; j--) {
                swap(j, j - 1);
            }
        }
    }

    private void swap(int a, int b) {
        EntityPlayer p = tags[a];
        tags[a] = tags[b];
        tags[b] = p;
        float t = tx[a];
        tx[a] = tx[b];
        tx[b] = t;
        t = ty[a];
        ty[a] = ty[b];
        ty[b] = t;
        t = dist[a];
        dist[a] = dist[b];
        dist[b] = t;
    }

    @Override
    public void render2D(ScaledResolution sr) {
        if (count == 0) return;
        float sf = sr.getScaleFactor();
        for (int i = 0; i < count; i++) {
            EntityPlayer p = tags[i];
            float s = Math.max(0.7f, Math.min(1f, 1.1f - dist[i] / 90f));
            GlStateManager.pushMatrix();
            GlStateManager.translate(tx[i] / sf, ty[i] / sf, 0f);
            GlStateManager.scale(s, s, 1f);
            drawTag(p);
            GlStateManager.popMatrix();
        }
        Draw.end();
    }

    private void drawTag(EntityPlayer p) {
        Draw.begin();
        boolean glad = GLAD.value;
        boolean brilho = !glad && NickBrilhanteModule.naNametag() && com.github.gabrielnxt99pixel.umbra.online.UmbraBadge.tem(p.getGameProfile().getName());
        String name = glad || brilho ? p.getGameProfile().getName() : p.getDisplayName().getFormattedText();
        float size = 8.5f, nameW = glad || brilho ? UFont.MEDIUM.width(name, size) : UFont.MEDIUM.widthMC(name, size);
        String hp = null;
        float hpW = 0;
        int hpColor = 0xFFFFFFFF;
        if (HEALTH.value) {
            float h = p.getHealth() + p.getAbsorptionAmount();
            int half = Math.round(h * 2f);
            hp = (half / 2) + (half % 2 == 1 ? ".5" : "");
            float ratio = p.getHealth() / Math.max(1f, p.getMaxHealth());
            hpColor = p.getAbsorptionAmount() > 0 ? 0xFFFFD24A : ratio > 0.6f ? 0xFF5BE38A : ratio > 0.3f ? 0xFFFFC44A : 0xFFFF5B5B;
            hpW = UFont.SEMIBOLD.width(hp, size) + 10;
        }
        boolean amigo = Umbra.friends().isFriend(p.getGameProfile().getName());
        boolean friend = !glad && FRIENDS.value && amigo;
        float dot = friend ? 7 : 0;
        boolean selo = com.github.gabrielnxt99pixel.umbra.online.UmbraBadge.tem(p.getGameProfile().getName());
        float seloW = selo ? 10 : 0;
        float gap = hp != null ? 6 : 0, w = dot + seloW + nameW + gap + hpW, h = 13, x = -w / 2f;
        Draw.round(x - 5, -h, w + 10, h, 3.5f, 0xA0101016);
        if (friend) {
            Draw.border(x - 5, -h, w + 10, h, 3.5f, 0xCC4CFF7A);
            Draw.circle(x + 2, -h / 2f, 2.2f, 0xFF4CFF7A);
            x += dot;
        }
        if (selo) {
            Draw.image("umbra_badge.png", x, -h + 2.5f, 8.5f, 8.5f, 0xFFFFFFFF);
            x += seloW;
        }
        if (glad) UFont.MEDIUM.draw(name, x, -h + 2.2f, size, amigo ? 0xFF4CFF7A : 0xFFFF4B4B);
        else if (brilho) {
            long agora = System.currentTimeMillis();
            float cx = x;
            for (int i = 0; i < name.length(); i++) {
                String c = String.valueOf(name.charAt(i));
                UFont.MEDIUM.draw(c, cx, -h + 2.2f, size, 0xFF000000 | NickBrilhanteModule.cor(i, agora));
                cx += UFont.MEDIUM.width(c, size);
            }
        }
        else UFont.MEDIUM.drawMC(name, x, -h + 2.2f, size, 0xFFFFFFFF);
        if (hp != null) {
            float hx = x + nameW + gap;
            Draw.icon("heart", hx, -h + 3, 7.5f, hpColor);
            UFont.SEMIBOLD.draw(hp, hx + 9.5f, -h + 2.2f, size, hpColor);
        }
        if (ARMOR.value) drawItems(p, -h - 2);
    }

    private static void drawItems(EntityPlayer p, float bottom) {
        ItemStack[] armor = p.inventory.armorInventory;
        ItemStack held = p.getHeldItem();
        int n = held != null ? 1 : 0;
        for (ItemStack s : armor) if (s != null) n++;
        if (n == 0) return;
        float scale = 0.75f, size = 16 * scale, x = -n * size / 2f;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, bottom - size, 0f);
        GlStateManager.scale(scale, scale, 1f);
        GlStateManager.enableAlpha();
        GlStateManager.enableRescaleNormal();
        RenderHelper.enableGUIStandardItemLighting();
        int i = 0;
        for (int a = armor.length - 1; a >= 0; a--) {
            if (armor[a] != null) mc.getRenderItem().renderItemAndEffectIntoGUI(armor[a], 16 * i++, 0);
        }
        if (held != null) mc.getRenderItem().renderItemAndEffectIntoGUI(held, 16 * i, 0);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }
}
