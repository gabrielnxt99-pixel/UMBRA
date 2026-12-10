package com.github.gabrielnxt99pixel.umbra.mixin;

import com.umbra.Umbra;
import com.umbra.cosmetics.Backgrounds;
import com.umbra.gui.UScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Configuracoes abertas pelo menu inicial (sem mundo): desenha o fundo do menu atras. */
@Mixin(targets = "com.umbra.gui.ClickGuiScreen", remap = false)
public abstract class MixinClickGuiNoMenu extends UScreen {

    @Inject(method = "render(F)V", at = @At("HEAD"), remap = false)
    private void umbra$fundo(float partial, CallbackInfo ci) {
        if (mc.theWorld != null) return;
        try {
            Umbra.backgrounds().draw(Backgrounds.Target.MAIN, 0, 0, vw, vh);
        } catch (Throwable ignored) {
        }
    }
}
