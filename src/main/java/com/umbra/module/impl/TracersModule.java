package com.umbra.module.impl;

import com.umbra.Umbra;
import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import com.umbra.render.Render3D;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import java.util.List;

/** Draws a line from your crosshair to every other player, through walls. */
public final class TracersModule extends Module implements ModuleManager.World3D {

    private static final Setting DISTANCE = new Setting("distance", "Color by distance", true);
    private static final Setting NPCS = new Setting("npcs", "Ignore NPCs (bots)", true);
    private static final Setting FRIENDS = new Setting("friends", "Friends in green", true);
    private static final Setting[] SETTINGS = {DISTANCE, NPCS, FRIENDS};

    public TracersModule() {
        super("tracers", "Tracers", "Draws a line to other players through walls.", "tracer", Category.RENDER, false);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    /** Shared filter for tracers and nametags: other real players. */
    public static boolean target(EntityPlayer p, boolean ignoreNpcs) {
        if (p == mc.thePlayer || p == mc.getRenderViewEntity() || p.getEntityId() == FreeCamModule.BODY_ID || p.isDead) return false;
        return !ignoreNpcs || mc.getNetHandler() == null || mc.getNetHandler().getPlayerInfo(p.getUniqueID()) != null;
    }

    @Override
    public void render3D(float pt) {
        if (mc.theWorld == null) return;
        Entity view = mc.getRenderViewEntity();
        if (view == null) return;
        List<EntityPlayer> players = mc.theWorld.playerEntities;
        RenderManager rm = mc.getRenderManager();
        float yaw = (float) Math.toRadians(view.prevRotationYaw + (view.rotationYaw - view.prevRotationYaw) * pt);
        float pitch = (float) Math.toRadians(view.prevRotationPitch + (view.rotationPitch - view.prevRotationPitch) * pt);
        double lx = -Math.sin(yaw) * Math.cos(pitch), ly = -Math.sin(pitch), lz = Math.cos(yaw) * Math.cos(pitch);
        double sx = lx * 0.5, sy = view.getEyeHeight() + ly * 0.5, sz = lz * 0.5;
        boolean started = false;
        WorldRenderer w = null;
        for (int i = 0; i < players.size(); i++) {
            EntityPlayer p = players.get(i);
            if (!target(p, NPCS.value)) continue;
            if (!started) {
                Render3D.begin(true);
                w = Render3D.batch(1);
                started = true;
            }
            double x = p.lastTickPosX + (p.posX - p.lastTickPosX) * pt - rm.viewerPosX;
            double y = p.lastTickPosY + (p.posY - p.lastTickPosY) * pt - rm.viewerPosY + p.height / 2;
            double z = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * pt - rm.viewerPosZ;
            int color = 0xD9FFFFFF;
            if (FRIENDS.value && Umbra.friends().isFriend(p.getName())) {
                color = 0xE64CFF7A;
            } else if (DISTANCE.value) {
                float t = (float) Math.min(1, Math.sqrt(x * x + y * y + z * z) / 48.0);
                int r = (int) (255 * Math.min(1f, 2f - 2f * t)), g = (int) (255 * Math.min(1f, 2f * t));
                color = 0xD9000000 | r << 16 | g << 8 | 0x40;
            }
            Render3D.line(w, sx, sy, sz, x, y, z, color);
        }
        if (started) {
            Render3D.flush();
            Render3D.end();
        }
    }
}
