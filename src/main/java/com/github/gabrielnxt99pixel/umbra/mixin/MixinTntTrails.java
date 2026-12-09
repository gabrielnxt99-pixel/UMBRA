package com.github.gabrielnxt99pixel.umbra.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Conserta o "Explosion marker" do TNT Trails.
 *
 * O modulo so marcava a explosao se o pavio (fuse) visto no cliente estivesse em 2 ou menos
 * quando a TNT sumia. Mas o pavio NAO e enviado pelo servidor: o cliente sempre conta a partir
 * de 80, e em servidores de cannon (pavio diferente, TNT que aparece atrasada, lag) a TNT explode
 * bem antes do cliente chegar em 2 - entao a marca nunca aparecia.
 * Agora: TNT acesa que some = explodiu = marca no lugar.
 */
@Mixin(targets = "com.umbra.module.impl.TntTrailsModule", remap = false)
public abstract class MixinTntTrails {

    @ModifyConstant(method = "onTick", constant = @Constant(intValue = 2), require = 0, remap = false)
    private int umbra$qualquerPavio(int original) {
        return Integer.MAX_VALUE;
    }
}
