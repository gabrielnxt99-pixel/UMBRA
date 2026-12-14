package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.comandos.UmbraChatCommands;
import net.minecraft.client.entity.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mensagens do chat que comecam com "." sao comandos do UMBRA e nunca vao para o servidor.
 * (Na 1.8.9 nao existe ClientChatEvent; o GuiChat ja guardou a mensagem no historico antes de chegar aqui.)
 */
@Mixin(EntityPlayerSP.class)
public abstract class MixinChatComandos {

    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void umbra$comando(String message, CallbackInfo ci) {
        if (UmbraChatCommands.tratar(message)) ci.cancel();
    }
}
