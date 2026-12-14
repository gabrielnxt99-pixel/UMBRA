package com.github.gabrielnxt99pixel.umbra.mixin;

import com.umbra.Umbra;
import com.umbra.module.impl.ChatStackModule;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Modulo Chat Stack: mensagem igual a uma recente apaga a linha antiga e entra de novo embaixo com "(2x)", "(3x)"...
 * Cada mensagem ganha um id de linha proprio para poder ser apagada depois (deleteChatLine).
 */
@Mixin(GuiNewChat.class)
public abstract class MixinChatStack {

    @Unique
    private boolean umbra$dentro;

    @Shadow
    public abstract void printChatMessageWithOptionalDeletion(IChatComponent chatComponent, int chatLineId);

    @Shadow
    public abstract void deleteChatLine(int id);

    @Inject(method = "printChatMessageWithOptionalDeletion", at = @At("HEAD"), cancellable = true)
    private void umbra$juntar(IChatComponent msg, int id, CallbackInfo ci) {
        if (umbra$dentro) return;
        ChatStackModule m = Umbra.modules().chatStack;
        int[] r = m.tratar(msg, id);
        if (r == null) return;
        ci.cancel();
        umbra$dentro = true;
        try {
            if (r[1] != 0) deleteChatLine(r[1]);
            printChatMessageWithOptionalDeletion(ChatStackModule.comContador(msg, r[2]), r[0]);
        } finally {
            umbra$dentro = false;
        }
    }

    @Inject(method = "clearChatMessages", at = @At("HEAD"))
    private void umbra$limpar(CallbackInfo ci) {
        Umbra.modules().chatStack.limpar();
    }
}
