package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Conta os blocos que voce quebra (medalha Quebra-Tudo). */
@Mixin(PlayerControllerMP.class)
public abstract class MixinBlocosQuebrados {

    @Inject(method = "onPlayerDestroyBlock", at = @At("RETURN"), require = 0)
    private void umbra$contarBloco(BlockPos pos, EnumFacing lado, CallbackInfoReturnable<Boolean> cir) {
        try {
            if (Boolean.TRUE.equals(cir.getReturnValue())) UmbraConquistas.somar("blocos", 1);
        } catch (Throwable ignored) {
        }
    }
}
