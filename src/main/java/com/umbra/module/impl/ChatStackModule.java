package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.Setting;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Junta mensagens iguais no chat: fica so a mais recente, com o contador ao lado, ex.: "Ola (3x)".
 * O MixinChatStack chama tratar() antes de cada linha entrar no chat.
 */
public final class ChatStackModule extends Module {

    private static final Setting SO_SEGUIDAS = new Setting("consecutive", "Only stack messages in a row", false);
    private static final Setting[] SETTINGS = {SO_SEGUIDAS};
    /** quantas mensagens diferentes recentes sao lembradas (para achar a igual mais acima) */
    private static final int MEMORIA = 100;
    /** ids de linha proprios, longe dos usados pelo jogo/servidor */
    private static final int ID_BASE = 0x55E00000;

    private static final class Pilha {
        final int id;
        int vezes = 1;
        Pilha(int id) { this.id = id; }
    }

    private final LinkedHashMap<String, Pilha> pilhas = new LinkedHashMap<String, Pilha>(128, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Pilha> e) {
            return size() > MEMORIA;
        }
    };
    private String ultima;
    private int proximoId;

    public ChatStackModule() {
        super("chatstack", "Chat Stack", "Joins identical chat messages into one with a (2x), (3x)... counter.", "chat", Category.UTILITY, false);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    protected void onDisable() {
        limpar();
    }

    public void limpar() {
        pilhas.clear();
        ultima = null;
    }

    /**
     * Resultado para o mixin: id da linha a usar e, se for repetida, o id da linha antiga para apagar.
     * Devolve null se a mensagem deve seguir normal.
     */
    public int[] tratar(IChatComponent msg, int idOriginal) {
        if (!enabled() || msg == null || idOriginal != 0) return null;
        String chave = msg.getFormattedText();
        if (EnumChatFormatting.getTextWithoutFormattingCodes(chave).trim().isEmpty()) { ultima = null; return null; }
        Pilha p = pilhas.get(chave);
        boolean repetida = p != null && (!SO_SEGUIDAS.value || chave.equals(ultima));
        ultima = chave;
        if (!repetida) {
            p = new Pilha(ID_BASE + (proximoId++ & 0xFFFFF));
            pilhas.put(chave, p);
            return new int[]{p.id, 0, 1};
        }
        p.vezes++;
        return new int[]{p.id, p.id, p.vezes};
    }

    /** mensagem com o contador no fim: "texto (3x)" */
    public static IChatComponent comContador(IChatComponent msg, int vezes) {
        if (vezes <= 1) return msg;
        IChatComponent c = msg.createCopy();
        c.appendSibling(new ChatComponentText(" " + EnumChatFormatting.GRAY + "(" + vezes + "x)"));
        return c;
    }

    /** remove uma pilha especifica (ex.: o jogo apagou a linha) */
    public void esquecer(int id) {
        for (Iterator<Pilha> it = pilhas.values().iterator(); it.hasNext(); ) if (it.next().id == id) it.remove();
    }
}
