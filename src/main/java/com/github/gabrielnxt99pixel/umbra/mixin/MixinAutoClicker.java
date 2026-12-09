package com.github.gabrielnxt99pixel.umbra.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * AutoClicker (para farm de mobs):
 * 1) So clica em MOBS - nunca em jogadores.
 * 2) Conserto das "travadas": no Minecraft 1.8.9, clicar no ar no modo sobrevivencia trava o ataque
 *    por meio segundo (10 ticks). O AutoClicker clicava mesmo mirando no ar entre um mob e outro,
 *    e ficava travando. Agora ele so clica quando esta mirando em algo.
 */
@Mixin(targets = "com.umbra.module.impl.AutoClickerModule", remap = false)
public abstract class MixinAutoClicker {

    @Inject(method = "canAttack", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void umbra$soMobs(CallbackInfoReturnable<Boolean> cir) {
        MovingObjectPosition alvo = Minecraft.getMinecraft().objectMouseOver;
        if (alvo == null || alvo.typeOfHit == MovingObjectPosition.MovingObjectType.MISS) {
            cir.setReturnValue(false);
            return;
        }
        if (alvo.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && alvo.entityHit instanceof EntityPlayer) {
            cir.setReturnValue(false);
        }
    }
}
