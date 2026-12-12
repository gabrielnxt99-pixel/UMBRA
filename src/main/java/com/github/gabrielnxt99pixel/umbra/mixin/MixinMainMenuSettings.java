package com.github.gabrielnxt99pixel.umbra.mixin;

import com.umbra.gui.UScreen;
import com.umbra.render.Draw;
import com.umbra.render.Theme;
import com.umbra.render.UFont;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Botao "Client Settings" no canto de cima do menu inicial: abre as configuracoes do UMBRA (mods, HUD, cosmeticos...). */
@Mixin(targets = "com.umbra.gui.MainMenuScreen", remap = false)
public abstract class MixinMainMenuSettings extends UScreen {

    private float umbra$anim;
    private long umbra$ultimo = System.currentTimeMillis();

    private static final float BW = 128, BH = 24, BX = 16, BY = 14;

    @Inject(method = "render(F)V", at = @At("TAIL"), remap = false)
    private void umbra$desenharBotao(float partial, CallbackInfo ci) {
        long agora = System.currentTimeMillis();
        float dt = Math.min(0.1f, (agora - umbra$ultimo) / 1000f);
        umbra$ultimo = agora;
        boolean em = in(mx, my, BX, BY, BW, BH);
        float alvo = em ? 1f : 0f, passo = dt * 8f;
        umbra$anim = umbra$anim < alvo ? Math.min(alvo, umbra$anim + passo) : Math.max(alvo, umbra$anim - passo);
        Draw.panel(BX, BY, BW, BH, BH / 2, Draw.mix(0xC015130F, 0xE0403B2F, umbra$anim), Draw.mix(0x30FFFFFF, 0x99FFD87C, umbra$anim));
        Draw.icon("gear", BX + 13, BY + 6, 12, 0xFFFFE7B0);
        UFont.MEDIUM.middle("Client Settings", BX + 31, BY + BH / 2, 8.5f, Theme.TEXT);
    }

    @Inject(method = "click(FFI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void umbra$clicarBotao(float x, float y, int botao, CallbackInfo ci) {
        if (botao != 0 || !in(x, y, BX, BY, BW, BH)) return;
        clickSound();
        mc.displayGuiScreen(new com.umbra.gui.ClickGuiScreen());
        ci.cancel();
    }
}
