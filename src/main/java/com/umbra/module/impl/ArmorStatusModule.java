package com.umbra.module.impl;

import com.umbra.module.HudModule;
import com.umbra.module.Setting;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public final class ArmorStatusModule extends HudModule {

    private static final Setting HELD = new Setting("held", "Show held item", true);
    private static final Setting[] SETTINGS = {HELD};
    private static final int ROW = 18;

    private final ItemStack[] items = new ItemStack[5];
    private final String[] labels = new String[5];
    private final int[] colors = new int[5];
    private final int[] keys = new int[5];
    private int count;
    private ItemStack[] preview;

    public ArmorStatusModule() {
        super("armor", "Armor Status", "Shows armor durability and equipment status.", "shield", Category.HUD, true, 0.92f, 0.40f);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    public void update() {
        int n = 0;
        if (mc.thePlayer != null) {
            ItemStack[] armor = mc.thePlayer.inventory.armorInventory;
            for (int i = armor.length - 1; i >= 0; i--) if (armor[i] != null) n = put(n, armor[i]);
            ItemStack held = HELD.value ? mc.thePlayer.getHeldItem() : null;
            if (held != null) n = put(n, held);
        }
        if (n == 0 && editing()) {
            if (preview == null) preview = new ItemStack[]{new ItemStack(Items.diamond_helmet), new ItemStack(Items.diamond_chestplate),
                    new ItemStack(Items.diamond_leggings), new ItemStack(Items.diamond_boots), new ItemStack(Items.diamond_sword)};
            for (ItemStack s : preview) n = put(n, s);
        }
        count = n;
        int w = 0;
        for (int i = 0; i < n; i++) w = Math.max(w, mc.fontRendererObj.getStringWidth(labels[i]));
        width = n == 0 ? 0 : 18 + Math.max(w, 16);
        height = n * ROW - 2;
    }

    /** Stores a stack, rebuilding its label only if damage/size changed. */
    private int put(int i, ItemStack s) {
        int key = s.isItemStackDamageable() ? s.getItemDamage() * 31 + s.getMaxDamage() : -s.stackSize;
        if (items[i] != s || keys[i] != key || labels[i] == null) {
            items[i] = s;
            keys[i] = key;
            if (s.isItemStackDamageable()) {
                int left = s.getMaxDamage() - s.getItemDamage();
                float r = left / (float) s.getMaxDamage();
                labels[i] = String.valueOf(left);
                colors[i] = r > 0.6f ? 0x55FF55 : r > 0.3f ? 0xFFFF55 : r > 0.15f ? 0xFFAA00 : 0xFF5555;
            } else {
                labels[i] = s.stackSize > 1 ? String.valueOf(s.stackSize) : "";
                colors[i] = 0xFFFFFF;
            }
        }
        return i + 1;
    }

    @Override
    public void draw() {
        RenderItem ri = mc.getRenderItem();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < count; i++) ri.renderItemAndEffectIntoGUI(items[i], 0, i * ROW);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        for (int i = 0; i < count; i++) mc.fontRendererObj.drawString(labels[i], 18f, i * ROW + 4f, colors[i], true);
    }
}
