package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturas;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Aba Textures (Armadura): troca diamond_layer_1 / diamond_layer_2 pela variante equipada.
 * getArmorResource(Entity, ItemStack, int, String) e do Forge (slot 2 = calca = layer_2), por isso remap = false.
 * A textura nova carrega na primeira vez que aparece e fica em cache no TextureManager.
 */
@Mixin(LayerArmorBase.class)
public abstract class MixinLayerArmorBase {

    @Inject(method = "getArmorResource(Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;ILjava/lang/String;)Lnet/minecraft/util/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void umbra$textura(Entity entity, ItemStack stack, int slot, String type, CallbackInfoReturnable<ResourceLocation> cir) {
        if (type != null) return;
        ResourceLocation rl = UmbraTexturas.armadura(stack, slot);
        if (rl != null) cir.setReturnValue(rl);
    }
}
