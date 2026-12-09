package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.online.UmbraOnline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Aba "Friends" do UMBRA Client: a bolinha ao lado do nick fica
 * VERDE se o amigo esta com o UMBRA aberto agora e VERMELHA se nao esta.
 */
@Mixin(targets = "com.umbra.gui.ClickGuiScreen", remap = false)
public abstract class MixinFriendsTab {

    private static final int VERDE = 0xFF4CFF7A;
    private static final int VERMELHO = 0xFFF0525A;

    private static String umbra$amigoAtual = null;

    // A cabeca da skin e desenhada logo antes da bolinha: guardamos de quem e a linha
    @ModifyArg(method = "drawFriends",
            at = @At(value = "INVOKE", target = "Lcom/umbra/account/SkinHeads;draw(Ljava/lang/String;FFF)V", remap = false),
            index = 0, require = 0, remap = false)
    private String umbra$guardarNome(String nome) {
        umbra$amigoAtual = nome;
        return nome;
    }

    @ModifyArg(method = "drawFriends",
            at = @At(value = "INVOKE", target = "Lcom/umbra/render/Draw;circle(FFFI)V", remap = false),
            index = 3, require = 0, remap = false)
    private int umbra$corDaBolinha(int cor) {
        if (umbra$amigoAtual == null) return cor;
        return UmbraOnline.temUmbra(umbra$amigoAtual) ? VERDE : VERMELHO;
    }
}
