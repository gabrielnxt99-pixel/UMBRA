package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import com.umbra.render.Render3D;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityTNTPrimed;

import java.util.List;

/** Shows primed TNT through walls, with the fuse timer. */
public final class TntEspModule extends Module implements ModuleManager.World3D {

    private static final Setting TIMER = new Setting("timer", "Show fuse timer", true);
    private static final Setting FILL = new Setting("fill", "Filled box", true);
    private static final Setting[] SETTINGS = {TIMER, FILL};

    public TntEspModule() {
        super("tntesp", "TNT ESP", "Shows lit TNT through walls with its timer.", "tnt", Category.FACTIONS, false);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    public void render3D(float pt) {
        if (mc.theWorld == null) return;
        RenderManager rm = mc.getRenderManager();
        List<Entity> list = mc.theWorld.loadedEntityList;
        boolean started = false;
        for (int i = 0; i < list.size(); i++) {
            Entity e = list.get(i);
            if (!(e instanceof EntityTNTPrimed)) continue;
            if (!started) {
                Render3D.begin(true);
                started = true;
            }
            double x = e.lastTickPosX + (e.posX - e.lastTickPosX) * pt - rm.viewerPosX;
            double y = e.lastTickPosY + (e.posY - e.lastTickPosY) * pt - rm.viewerPosY;
            double z = e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * pt - rm.viewerPosZ;
            int fuse = ((EntityTNTPrimed) e).fuse;
            int color = fuse > 40 ? 0xFF55FF7A : fuse > 20 ? 0xFFFFD84A : 0xFFFF4A3D;
            Render3D.box(x - 0.5, y, z - 0.5, x + 0.5, y + 1.0, z + 0.5, FILL.value ? (color & 0xFFFFFF) | 0x38000000 : 0, color);
            if (TIMER.value) {
                int tenths = Math.max(0, (int) Math.ceil((fuse - pt) / 2f));
                Render3D.label(tenths / 10 + "." + tenths % 10 + "s", x, y + 1.35, z, color);
            }
        }
        if (started) Render3D.end();
    }
}
