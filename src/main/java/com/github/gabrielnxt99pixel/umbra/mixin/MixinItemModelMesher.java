package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturas;
import net.minecraft.client.renderer.ItemModelMesher;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Aba Textures: todo item desenhado (mao em 1a e 3a pessoa, inventario, hotbar, item no chao e a ender pearl jogada)
 * pega o modelo aqui. Se a categoria tem variante equipada, devolve o modelo pronto da variante (fica em cache).
 */
@Mixin(ItemModelMesher.class)
public abstract class MixinItemModelMesher {

    @Inject(method = "getItemModel(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/client/resources/model/IBakedModel;",
            at = @At("RETURN"), cancellable = true)
    private void umbra$textura(ItemStack stack, CallbackInfoReturnable<IBakedModel> cir) {
        IBakedModel m = UmbraTexturas.trocarItem(stack, cir.getReturnValue());
        if (m != null) cir.setReturnValue(m);
    }
}
