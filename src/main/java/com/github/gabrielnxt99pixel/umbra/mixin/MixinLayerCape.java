package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmetics;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.layers.LayerCape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Quem esta com asas fica sem capa (para a capa nao cobrir as asas). Da para mudar na aba Wings. */
@Mixin(LayerCape.class)
public abstract class MixinLayerCape {

    @Inject(method = "doRenderLayer(Lnet/minecraft/client/entity/AbstractClientPlayer;FFFFFFF)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void umbra$semCapaComAsas(AbstractClientPlayer p, float a, float b, float c, float d, float e, float f, float g,
                                      CallbackInfo ci) {
        if (UmbraCosmetics.capaComAsas() || p == null) return;
        if (!UmbraCosmetics.de(p.getName(), UmbraCosmetics.WINGS).isEmpty()) ci.cancel();
    }
}
