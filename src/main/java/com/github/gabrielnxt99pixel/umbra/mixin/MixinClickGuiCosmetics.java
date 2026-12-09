package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmeticsPanel;
import com.umbra.gui.UScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Troca o conteudo da aba "Cosmetics" do UMBRA pela tela nova de cosmeticos. */
@Mixin(targets = "com.umbra.gui.ClickGuiScreen", remap = false)
public abstract class MixinClickGuiCosmetics extends UScreen {

    @Shadow private static int tab;
    @Shadow private float x0;
    @Shadow private float W;
    @Shadow private float bodyTop;
    @Shadow private float bodyBottom;

    private static final int ABA_COSMETICOS = 2;

    @Inject(method = "drawCosmetics()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void umbra$desenhar(CallbackInfo ci) {
        UmbraCosmeticsPanel.desenhar(x0 + 20, bodyTop, W - 40, bodyBottom - 6 - bodyTop, mx, my, k);
        ci.cancel();
    }

    @Inject(method = "click(FFI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void umbra$clique(float x, float y, int b, CallbackInfo ci) {
        if (tab == ABA_COSMETICOS && UmbraCosmeticsPanel.clicar(x, y, b)) ci.cancel();
    }

    @Inject(method = "drag(FF)V", at = @At("HEAD"), remap = false)
    private void umbra$arrastar(float x, float y, CallbackInfo ci) {
        if (tab == ABA_COSMETICOS) UmbraCosmeticsPanel.arrastar(x, y);
    }

    @Inject(method = "release(FFI)V", at = @At("HEAD"), remap = false)
    private void umbra$soltar(float x, float y, int b, CallbackInfo ci) {
        if (tab == ABA_COSMETICOS) UmbraCosmeticsPanel.soltar(x, y);
    }

    @Inject(method = "scroll(FFI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void umbra$rolar(float x, float y, int d, CallbackInfo ci) {
        if (tab == ABA_COSMETICOS) {
            UmbraCosmeticsPanel.rolar(d);
            ci.cancel();
        }
    }

    @Inject(method = "key(CI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void umbra$tecla(char c, int k, CallbackInfo ci) {
        if (tab == ABA_COSMETICOS && UmbraCosmeticsPanel.tecla(c, k)) ci.cancel();
    }
}
