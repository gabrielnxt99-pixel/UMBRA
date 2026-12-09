package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.online.UmbraCapes;
import com.github.gabrielnxt99pixel.umbra.online.UmbraOnline;
import com.github.gabrielnxt99pixel.umbra.online.UmbraSkins;
import com.github.gabrielnxt99pixel.umbra.perf.UmbraPerf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mostra, em cada jogador com o UMBRA aberto, a capa e a skin que ELE escolheu.
 * Skin: a sua vem do UMBRA Client (aba Cosmetics > Skins); a dos outros vem do UMBRA Online.
 * Respeita "Hide other players' cosmetics" e "Friends' cosmetics only" (aba FPS Boost).
 * A sua propria capa continua sendo aplicada pelo proprio UMBRA Client.
 */
@Mixin(AbstractClientPlayer.class)
public abstract class MixinAbstractClientPlayer {

    @Inject(method = "getLocationCape", at = @At("HEAD"), cancellable = true)
    private void umbra$capa(CallbackInfoReturnable<ResourceLocation> cir) {
        String nome = ((AbstractClientPlayer) (Object) this).getName();
        if (nome == null || nome.equalsIgnoreCase(Minecraft.getMinecraft().getSession().getUsername())) return;

        String id = UmbraOnline.capaDe(nome);
        if (id == null || id.isEmpty()) return;
        if (!UmbraPerf.mostrarCosmeticosDe(nome)) return;

        ResourceLocation tex = UmbraCapes.textura(id);
        if (tex != null) cir.setReturnValue(tex);
    }

    @Inject(method = "getLocationSkin", at = @At("HEAD"), cancellable = true)
    private void umbra$skin(CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation tex = UmbraSkins.textura(((AbstractClientPlayer) (Object) this).getName());
        if (tex != null) cir.setReturnValue(tex);
    }

    @Inject(method = "getSkinType", at = @At("HEAD"), cancellable = true)
    private void umbra$bracos(CallbackInfoReturnable<String> cir) {
        Boolean fino = UmbraSkins.fino(((AbstractClientPlayer) (Object) this).getName());
        if (fino != null) cir.setReturnValue(fino ? "slim" : "default");
    }
}
