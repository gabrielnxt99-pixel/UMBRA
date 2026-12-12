package com.umbra.module.impl;

import com.umbra.Umbra;
import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import com.umbra.render.Render3D;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;

import java.util.List;

/** Boxes around other players, visible through walls. Friends green, red flash when they take a hit. */
public final class PlayerEspModule extends Module implements ModuleManager.World3D {

    private static final Setting FILL = new Setting("fill", "Filled boxes", true);
    private static final Setting FRIENDS = new Setting("friends", "Friends in green", true);
    private static final Setting HURT = new Setting("hurt", "Red when hit", true);
    private static final Setting INVISIBLE = new Setting("invisible", "Show invisible players", true);
    private static final Setting NPCS = new Setting("npcs", "Ignore NPCs (bots)", true);
    private static final Setting[] SETTINGS = {FILL, FRIENDS, HURT, INVISIBLE, NPCS};

    private static final int C_PLAYER = 0xFFFFFFFF, C_FRIEND = 0xFF4CFF7A, C_HURT = 0xFFFF4545, C_INVISIBLE = 0xFFB15CFF;

    public PlayerEspModule() {
        super("playeresp", "Player ESP", "Boxes around players, through walls.", "esp", Category.RENDER, false);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    public void render3D(float pt) {
        if (mc.theWorld == null) return;
        List<EntityPlayer> players = mc.theWorld.playerEntities;
        RenderManager rm = mc.getRenderManager();
        int n = 0;
        double[] b = new double[players.size() * 6];
        int[] c = new int[players.size()];
        for (int i = 0; i < players.size(); i++) {
            EntityPlayer p = players.get(i);
            if (!TracersModule.target(p, NPCS.value)) continue;
            if (p.isInvisible() && !INVISIBLE.value) continue;
            double x = p.lastTickPosX + (p.posX - p.lastTickPosX) * pt - rm.viewerPosX;
            double y = p.lastTickPosY + (p.posY - p.lastTickPosY) * pt - rm.viewerPosY;
            double z = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * pt - rm.viewerPosZ;
            double hw = p.width / 2 + 0.06;
            int o = n * 6;
            b[o] = x - hw;
            b[o + 1] = y - 0.02;
            b[o + 2] = z - hw;
            b[o + 3] = x + hw;
            b[o + 4] = y + p.height + 0.08;
            b[o + 5] = z + hw;
            int color = C_PLAYER;
            if (FRIENDS.value && Umbra.friends().isFriend(p.getName())) color = C_FRIEND;
            else if (HURT.value && p.hurtTime > 0) color = C_HURT;
            else if (p.isInvisible()) color = C_INVISIBLE;
            c[n++] = color;
        }
        if (n == 0) return;
        Render3D.begin(true);
        if (FILL.value) {
            WorldRenderer w = Render3D.batch(7);
            for (int i = 0; i < n; i++) {
                int o = i * 6;
                Render3D.faces(w, b[o], b[o + 1], b[o + 2], b[o + 3], b[o + 4], b[o + 5], (c[i] & 0xFFFFFF) | 0x26000000);
            }
            Render3D.flush();
        }
        WorldRenderer w = Render3D.batch(1);
        for (int i = 0; i < n; i++) {
            int o = i * 6;
            Render3D.edges(w, b[o], b[o + 1], b[o + 2], b[o + 3], b[o + 4], b[o + 5], (c[i] & 0xFFFFFF) | 0xE6000000);
        }
        Render3D.flush();
        Render3D.end();
    }
}
