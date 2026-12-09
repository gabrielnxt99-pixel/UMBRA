package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.online.UmbraCapes;
import com.github.gabrielnxt99pixel.umbra.online.UmbraOnline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mostra, em cada jogador que esta com o UMBRA aberto, a capa que ELE escolheu no menu do UMBRA.
 * A sua propria capa continua sendo aplicada pelo proprio UMBRA Client.
 */
@Mixin(AbstractClientPlayer.class)
public abstract class MixinAbstractClientPlayer {

    private static final ResourceLocation UMBRA_CAPE_PADRAO = new ResourceLocation("umbra", "textures/cape.png");

    @Inject(method = "getLocationCape", at = @At("HEAD"), cancellable = true)
    private void umbra$capa(CallbackInfoReturnable<ResourceLocation> cir) {
        String nome = ((AbstractClientPlayer) (Object) this).getName();
        if (nome == null) return;

        String meuNome = Minecraft.getMinecraft().getSession().getUsername();
        boolean souEu = nome.equalsIgnoreCase(meuNome);

        if (UmbraCapes.disponivel()) {
            if (souEu) return; // o UMBRA Client ja cuida da sua capa
            ResourceLocation tex = UmbraCapes.textura(UmbraOnline.capaDe(nome));
            if (tex != null) cir.setReturnValue(tex);
        } else if (souEu || UmbraOnline.temUmbra(nome)) {
            // sem o UMBRA Client carregado: usa a capa padrao
            cir.setReturnValue(UMBRA_CAPE_PADRAO);
        }
    }
}
