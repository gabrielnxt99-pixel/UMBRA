package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.online.UmbraBadge;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.network.NetworkPlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * TAB: selo dourado do UMBRA antes do nick de quem usa o client.
 * O nome ganha uma marca invisivel + 3 espacos (a coluna do TAB ja cresce sozinha),
 * e na hora de escrever o nome o selo e desenhado no lugar da marca.
 */
@Mixin(GuiPlayerTabOverlay.class)
public abstract class MixinTabBadge {

    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true, require = 0)
    private void umbra$marcarNome(NetworkPlayerInfo info, CallbackInfoReturnable<String> cir) {
        try {
            if (info == null || info.getGameProfile() == null) return;
            String r = cir.getReturnValue();
            if (r == null || r.contains(UmbraBadge.MARCA)) return;
            if (UmbraBadge.tem(info.getGameProfile().getName())) cir.setReturnValue(UmbraBadge.MARCA + UmbraBadge.ESPACO + r);
        } catch (Throwable ignored) {
        }
    }

    @Redirect(method = "renderPlayerlist", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;FFI)I"))
    private int umbra$desenharSelo(FontRenderer f, String s, float x, float y, int cor) {
        int i = s == null ? -1 : s.indexOf(UmbraBadge.MARCA);
        if (i >= 0) {
            try {
                UmbraBadge.desenhar(x + f.getStringWidth(s.substring(0, i)), y, 8f, 1f);
            } catch (Throwable ignored) {
            }
        }
        return f.drawStringWithShadow(s, x, y, cor);
    }
}
