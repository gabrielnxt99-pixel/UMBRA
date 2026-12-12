package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import com.umbra.render.Render3D;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.BlockPos;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Outlines chests, trapped chests, ender chests, dispensers and droppers through walls. */
public final class StorageEspModule extends Module implements ModuleManager.Ticking, ModuleManager.World3D {

    private static final Setting CHESTS = new Setting("chests", "Chests", true);
    private static final Setting TRAPPED = new Setting("trapped", "Trapped chests", true);
    private static final Setting ENDER = new Setting("ender", "Ender chests", true);
    private static final Setting DISPENSERS = new Setting("dispensers", "Dispensers & droppers", true);
    private static final Setting FILL = new Setting("fill", "Filled boxes", true);
    private static final Setting[] SETTINGS = {CHESTS, TRAPPED, ENDER, DISPENSERS, FILL};

    private static final int C_CHEST = 0xFFFFA126, C_TRAPPED = 0xFFFF4545, C_ENDER = 0xFFB15CFF, C_DISP = 0xFFB8B8C6;
    private static final int MAX = 4096;
    private static final double P = 1 / 16.0;

    // boxes rebuilt every tick (world coordinates), drawn every frame
    private final double[] box = new double[MAX * 6];
    private final int[] colors = new int[MAX];
    private int count;
    private final Set<Long> normal = new HashSet<>(), trapped = new HashSet<>();

    public StorageEspModule() {
        super("storageesp", "Storage ESP", "Shows chests and containers through walls.", "chest", Category.FACTIONS, false);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    protected void onDisable() {
        count = 0;
    }

    private static long key(int x, int y, int z) {
        return ((long) x & 0x3FFFFFFL) << 38 | ((long) y & 0xFFFL) << 26 | ((long) z & 0x3FFFFFFL);
    }

    @Override
    public void onTick() {
        count = 0;
        if (mc.theWorld == null) return;
        List<TileEntity> list = mc.theWorld.loadedTileEntityList;
        normal.clear();
        trapped.clear();
        for (int i = 0; i < list.size(); i++) {
            TileEntity te = list.get(i);
            if (te instanceof TileEntityChest) {
                BlockPos p = te.getPos();
                (((TileEntityChest) te).getChestType() == 1 ? trapped : normal).add(key(p.getX(), p.getY(), p.getZ()));
            }
        }
        for (int i = 0; i < list.size() && count < MAX; i++) {
            TileEntity te = list.get(i);
            BlockPos p = te.getPos();
            int x = p.getX(), y = p.getY(), z = p.getZ();
            if (te instanceof TileEntityChest) {
                boolean isTrapped = ((TileEntityChest) te).getChestType() == 1;
                if (isTrapped ? !TRAPPED.value : !CHESTS.value) continue;
                Set<Long> same = isTrapped ? trapped : normal;
                // double chests are drawn once, as one box
                if (same.contains(key(x - 1, y, z)) || same.contains(key(x, y, z - 1))) continue;
                double x1 = same.contains(key(x + 1, y, z)) ? x + 2 - P : x + 1 - P;
                double z1 = same.contains(key(x, y, z + 1)) ? z + 2 - P : z + 1 - P;
                add(x + P, y, z + P, x1, y + 14 * P, z1, isTrapped ? C_TRAPPED : C_CHEST);
            } else if (te instanceof TileEntityEnderChest) {
                if (ENDER.value) add(x + P, y, z + P, x + 1 - P, y + 14 * P, z + 1 - P, C_ENDER);
            } else if (te instanceof TileEntityDispenser) {
                if (DISPENSERS.value) add(x, y, z, x + 1, y + 1, z + 1, C_DISP);
            }
        }
    }

    private void add(double x0, double y0, double z0, double x1, double y1, double z1, int color) {
        int o = count * 6;
        box[o] = x0;
        box[o + 1] = y0;
        box[o + 2] = z0;
        box[o + 3] = x1;
        box[o + 4] = y1;
        box[o + 5] = z1;
        colors[count++] = color;
    }

    @Override
    public void render3D(float pt) {
        if (count == 0) return;
        RenderManager rm = mc.getRenderManager();
        double ox = rm.viewerPosX, oy = rm.viewerPosY, oz = rm.viewerPosZ;
        Render3D.begin(true);
        if (FILL.value) {
            WorldRenderer w = Render3D.batch(7);
            for (int i = 0; i < count; i++) {
                int o = i * 6;
                Render3D.faces(w, box[o] - ox, box[o + 1] - oy, box[o + 2] - oz, box[o + 3] - ox, box[o + 4] - oy, box[o + 5] - oz,
                        (colors[i] & 0xFFFFFF) | 0x30000000);
            }
            Render3D.flush();
        }
        WorldRenderer w = Render3D.batch(1);
        for (int i = 0; i < count; i++) {
            int o = i * 6;
            Render3D.edges(w, box[o] - ox, box[o + 1] - oy, box[o + 2] - oz, box[o + 3] - ox, box[o + 4] - oy, box[o + 5] - oz, colors[i]);
        }
        Render3D.flush();
        Render3D.end();
    }
}
