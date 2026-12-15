package com.github.gabrielnxt99pixel.umbra.chat;

import net.minecraft.client.gui.ChatLine;

import java.util.List;

/** Acesso ao historico do chat (o GuiNewChat ganha esta interface pelo MixinChatHistorico). */
public interface ChatAcesso {

    /** mensagens inteiras, a mais nova primeiro */
    List<ChatLine> umbra$linhas();

    /** linhas como aparecem na tela (mensagens longas quebradas), a mais nova primeiro */
    List<ChatLine> umbra$linhasDesenhadas();

    int umbra$rolagem();
}
