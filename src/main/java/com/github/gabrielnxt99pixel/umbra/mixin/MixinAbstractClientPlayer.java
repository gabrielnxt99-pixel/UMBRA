package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.online.UmbraOnline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mostra a capa do UMBRA em voce e em todo jogador que esta com o UMBRA aberto
 * (quem aparece na lista online do servidor do UMBRA).
 */
@Mixin(AbstractClientPlayer.class)
public abstract class MixinAbstractClientPlayer {

    private static final ResourceLocation UMBRA_CAPE = new ResourceLocation("umbra", "textures/cape.png");

    @Inject(method = "getLocationCape", at = @At("HEAD"), cancellable = true)
    private void umbra$capa(CallbackInfoReturnable<ResourceLocation> cir) {
        String nome = ((AbstractClientPlayer) (Object) this).getName();
        if (nome == null) return;

        String meuNome = Minecraft.getMinecraft().getSession().getUsername();
        if (nome.equalsIgnoreCase(meuNome) || UmbraOnline.temUmbra(nome)) {
            cir.setReturnValue(UMBRA_CAPE);
        }
    }
}
