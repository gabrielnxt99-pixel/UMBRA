package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import com.umbra.render.Render3D;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityTNTPrimed;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Draws the path each TNT travelled and a small square where it exploded. */
public final class TntTrailsModule extends Module implements ModuleManager.Ticking, ModuleManager.World3D {

    private static final Setting WALLS = new Setting("walls", "Show through walls", true);
    private static final Setting MARKER = new Setting("marker", "Explosion marker", true);
    private static final Setting LONG = new Setting("long", "Long trails (15s)", false);
    private static final Setting[] SETTINGS = {WALLS, MARKER, LONG};
    private static final int MAX_POINTS = 240, MAX_TRAILS = 400;
    private static final int COLOR = 0xFFFF9A3C, MARK = 0xFFFF4A3D;

    private static final class Trail {
        final double[] xs = new double[MAX_POINTS], ys = new double[MAX_POINTS], zs = new double[MAX_POINTS];
        int n, fuse, seen;
        boolean alive = true, exploded;
        long death;
    }

    private final Map<Integer, Trail> trails = new HashMap<>();
    private Object world;
    private int tick;

    public TntTrailsModule() {
        super("tnttrails", "TNT Trails", "Marks the path of TNT and where it exploded.", "trail", Category.FACTIONS, false);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    protected void onDisable() {
        trails.clear();
    }

    private long duration() {
        return LONG.value ? 15000L : 6000L;
    }

    @Override
    public void onTick() {
        if (mc.theWorld != world) {
            trails.clear();
            world = mc.theWorld;
        }
        if (mc.theWorld == null) return;
        tick++;
        List<Entity> list = mc.theWorld.loadedEntityList;
        for (int i = 0; i < list.size(); i++) {
            Entity e = list.get(i);
            if (!(e instanceof EntityTNTPrimed)) continue;
            Trail t = trails.get(e.getEntityId());
            if (t == null) {
                if (trails.size() >= MAX_TRAILS) continue;
                t = new Trail();
                trails.put(e.getEntityId(), t);
            }
            double x = e.posX, y = e.posY + 0.49, z = e.posZ;
            if (t.n == 0) {
                add(t, x, y, z);
            } else if (t.n < MAX_POINTS) {
                double dx = x - t.xs[t.n - 1], dy = y - t.ys[t.n - 1], dz = z - t.zs[t.n - 1];
                if (dx * dx + dy * dy + dz * dz > 0.0025) add(t, x, y, z);
            }
            t.fuse = ((EntityTNTPrimed) e).fuse;
            t.seen = tick;
        }
        long now = System.currentTimeMillis();
        for (Iterator<Trail> it = trails.values().iterator(); it.hasNext(); ) {
            Trail t = it.next();
            if (t.alive && t.seen != tick) {
                t.alive = false;
                t.death = now;
                t.exploded = t.fuse <= 2;
            }
            if (!t.alive && now - t.death > duration()) it.remove();
        }
    }

    private static void add(Trail t, double x, double y, double z) {
        t.xs[t.n] = x;
        t.ys[t.n] = y;
        t.zs[t.n] = z;
        t.n++;
    }

    @Override
    public void render3D(float pt) {
        if (trails.isEmpty()) return;
        RenderManager rm = mc.getRenderManager();
        double ox = rm.viewerPosX, oy = rm.viewerPosY, oz = rm.viewerPosZ;
        long now = System.currentTimeMillis();
        float dur = duration();
        Render3D.begin(WALLS.value);
        for (Trail t : trails.values()) {
            float a = t.alive ? 1f : 1f - (now - t.death) / dur;
            if (a <= 0f) continue;
            Render3D.strip(t.xs, t.ys, t.zs, t.n, ox, oy, oz, alpha(COLOR, a * 0.9f));
            if (t.exploded && MARKER.value && t.n > 0) {
                double x = t.xs[t.n - 1] - ox, y = t.ys[t.n - 1] - oy, z = t.zs[t.n - 1] - oz, s = 0.15;
                Render3D.box(x - s, y - s, z - s, x + s, y + s, z + s, alpha(MARK, a * 0.45f), alpha(MARK, a));
            }
        }
        Render3D.end();
    }

    private static int alpha(int c, float a) {
        return (Math.round(Math.max(0f, Math.min(1f, a)) * 255) << 24) | (c & 0xFFFFFF);
    }
}
