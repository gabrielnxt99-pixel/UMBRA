package com.github.gabrielnxt99pixel.umbra.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * AutoText sem delay: o modulo esperava 1 segundo (1000 ms) entre um envio e outro da
 * mesma tecla. Agora cada aperto envia na hora.
 */
@Mixin(targets = "com.umbra.module.impl.AutoTextModule", remap = false)
public abstract class MixinAutoText {

    @ModifyConstant(method = "press", constant = @Constant(longValue = 1000L), require = 0, remap = false)
    private long umbra$semDelay(long original) {
        return 0L;
    }
}
