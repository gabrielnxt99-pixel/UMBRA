package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmetics;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.layers.LayerCape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Capa + asas:
 * - "Cape with wings: Shown" (padrao): a capa aparece e as ASAS FICAM POR CIMA dela.
 *   Truque: a capa e desenhada sem gravar profundidade, entao as asas (desenhadas depois)
 *   sempre aparecem na frente da capa.
 * - "Hidden": quem usa asas fica sem capa.
 */
@Mixin(LayerCape.class)
public abstract class MixinLayerCape {

    private static boolean umbra$mexeu = false;

    @Inject(method = "doRenderLayer(Lnet/minecraft/client/entity/AbstractClientPlayer;FFFFFFF)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void umbra$antes(AbstractClientPlayer p, float a, float b, float c, float d, float e, float f, float g,
                             CallbackInfo ci) {
        umbra$mexeu = false;
        if (p == null || UmbraCosmetics.de(p.getName(), UmbraCosmetics.WINGS).isEmpty()) return;
        if (!UmbraCosmetics.capaComAsas()) {
            ci.cancel();
            return;
        }
        GlStateManager.depthMask(false);
        umbra$mexeu = true;
    }

    @Inject(method = "doRenderLayer(Lnet/minecraft/client/entity/AbstractClientPlayer;FFFFFFF)V",
            at = @At("RETURN"), require = 0)
    private void umbra$depois(AbstractClientPlayer p, float a, float b, float c, float d, float e, float f, float g,
                              CallbackInfo ci) {
        if (umbra$mexeu) {
            GlStateManager.depthMask(true);
            umbra$mexeu = false;
        }
    }
}
