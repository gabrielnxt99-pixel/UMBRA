package com.github.gabrielnxt99pixel.umbra.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * AutoClicker:
 * 1) Funciona so no singleplayer (mundo local). Em servidor ele nao clica.
 * 2) Conserto das "travadas": no Minecraft 1.8.9, clicar no ar no modo sobrevivencia trava o ataque
 *    por meio segundo (10 ticks). O AutoClicker clicava mesmo mirando no ar entre um mob e outro,
 *    e ficava travando. Agora ele so clica quando esta mirando em algo.
 */
@Mixin(targets = "com.umbra.module.impl.AutoClickerModule", remap = false)
public abstract class MixinAutoClicker {

    private static boolean umbra$avisou = false;

    @Inject(method = "onFrame", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void umbra$soSingleplayer(CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.isSingleplayer()) return;
        if (!umbra$avisou && mc.thePlayer != null && mc.currentScreen == null && Mouse.isButtonDown(0)) {
            umbra$avisou = true;
            mc.thePlayer.addChatMessage(new ChatComponentText(EnumChatFormatting.DARK_PURPLE + "[UMBRA] "
                    + EnumChatFormatting.GRAY + "O AutoClicker funciona so no singleplayer."));
        }
        ci.cancel();
    }

    @Inject(method = "canAttack", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void umbra$naoClicarNoAr(CallbackInfoReturnable<Boolean> cir) {
        MovingObjectPosition alvo = Minecraft.getMinecraft().objectMouseOver;
        if (alvo == null || alvo.typeOfHit == MovingObjectPosition.MovingObjectType.MISS) {
            cir.setReturnValue(false);
        }
    }
}
