package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.chat.ChatAcesso;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiNewChat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import java.util.List;

/**
 * Chat sem limite de historico: o Minecraft guarda so as ultimas 100 mensagens; aqui guarda 20.000
 * (na pratica, tudo da sessao). Tambem expoe o historico para a busca (Ctrl+F) e para copiar mensagens.
 */
@Mixin(GuiNewChat.class)
public abstract class MixinChatHistorico implements ChatAcesso {

    @Shadow @Final private List<ChatLine> chatLines;
    @Shadow @Final private List<ChatLine> drawnChatLines;
    @Shadow private int scrollPos;

    @ModifyConstant(method = "setChatLine", constant = @Constant(intValue = 100), require = 0)
    private int umbra$semLimite(int original) {
        return 20000;
    }

    @Override
    public List<ChatLine> umbra$linhas() {
        return chatLines;
    }

    @Override
    public List<ChatLine> umbra$linhasDesenhadas() {
        return drawnChatLines;
    }

    @Override
    public int umbra$rolagem() {
        return scrollPos;
    }
}
