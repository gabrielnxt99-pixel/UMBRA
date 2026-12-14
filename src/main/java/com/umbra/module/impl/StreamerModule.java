package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.regex.Pattern;

/**
 * Modo streamer: esconde o IP do servidor, os nicks no chat e as mensagens privadas,
 * para gravar ou fazer live sem expor nada. Ligue/desligue por uma tecla (Keybind do modulo).
 */
public final class StreamerModule extends Module {

    private static final Setting IP = new Setting("ip", "Hide server IP", true);
    private static final Setting NICKS = new Setting("nicks", "Hide nicks in chat", true);
    private static final Setting PRIVADAS = new Setting("pm", "Hide private messages", true);
    private static final Setting MEU_NICK = new Setting("mynick", "Hide my own nick", false);
    private static final Setting[] SETTINGS = {IP, NICKS, PRIVADAS, MEU_NICK};

    private static final Pattern PM = Pattern.compile(
            "(?i)(\\bwhispers\\b|\\bsussurr|\\[\\s*msg\\b|\\[\\s*privad|\\[\\s*pm\\b"
                    + "|^\\s*[\\(\\[]\\s*(de|para|from|to)\\s+\\S+\\s*[\\)\\]]"
                    + "|\\[\\s*\\S+\\s*(->|➜|»)\\s*\\S+\\s*\\]"
                    + "|^\\s*\\S+\\s*(->|➜)\\s*(eu|voce|você|me|you)\\b)");

    public static StreamerModule INSTANCIA;
    private static String ipAtual = "", ipCurto = "";
    private static long ipEm;

    public StreamerModule() {
        super("streamer", "Streamer Mode", "Hides the server IP, nicks in chat and private messages. Bind a key to toggle.", "eye", Category.UTILITY, false);
        INSTANCIA = this;
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    public static boolean ligado() {
        return INSTANCIA != null && INSTANCIA.enabled();
    }

    private static void atualizarIp() {
        long agora = System.currentTimeMillis();
        if (agora - ipEm < 1000) return;
        ipEm = agora;
        try {
            Minecraft mc = Minecraft.getMinecraft();
            String ip = mc.getCurrentServerData() != null && mc.getCurrentServerData().serverIP != null ? mc.getCurrentServerData().serverIP.trim() : "";
            int dois = ip.lastIndexOf(':');
            ipAtual = ip;
            ipCurto = dois > 0 ? ip.substring(0, dois) : ip;
        } catch (Throwable t) {
            ipAtual = ipCurto = "";
        }
    }

    /** filtro aplicado em todo texto desenhado pelo Minecraft enquanto o modo esta ligado */
    public static String filtrar(String s) {
        if (s == null || s.isEmpty() || !ligado()) return s;
        if (IP.value) {
            atualizarIp();
            if (ipCurto.length() >= 4) s = trocar(s, ipCurto, "••••••");
            if (ipAtual.length() >= 4 && !ipAtual.equals(ipCurto)) s = trocar(s, ipAtual, "••••••");
        }
        if (MEU_NICK.value) {
            String eu = Minecraft.getMinecraft().getSession().getUsername();
            if (eu != null && eu.length() >= 3) s = trocar(s, eu, "Streamer");
        }
        return s;
    }

    private static String trocar(String s, String alvo, String por) {
        int i = indexIgnoreCase(s, alvo);
        if (i < 0) return s;
        StringBuilder b = new StringBuilder();
        int de = 0;
        while (i >= 0) {
            b.append(s, de, i).append(por);
            de = i + alvo.length();
            i = indexIgnoreCase(s, alvo, de);
        }
        return b.append(s.substring(de)).toString();
    }

    private static int indexIgnoreCase(String s, String alvo) {
        return indexIgnoreCase(s, alvo, 0);
    }

    private static int indexIgnoreCase(String s, String alvo, int de) {
        int n = alvo.length();
        for (int i = de; i + n <= s.length(); i++) if (s.regionMatches(true, i, alvo, 0, n)) return i;
        return -1;
    }

    @SubscribeEvent
    public void chat(ClientChatReceivedEvent e) {
        if (!ligado() || e.type == 2 || e.message == null) return;
        try {
            String puro = e.message.getUnformattedText();
            if (PRIVADAS.value && PM.matcher(puro).find()) {
                e.setCanceled(true);
                return;
            }
            if (!NICKS.value) return;
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.getNetHandler() == null) return;
            String txt = e.message.getFormattedText();
            String eu = mc.getSession().getUsername();
            boolean mudou = false;
            for (NetworkPlayerInfo info : mc.getNetHandler().getPlayerInfoMap()) {
                if (info.getGameProfile() == null) continue;
                String n = info.getGameProfile().getName();
                if (n == null || n.length() < 3 || n.equalsIgnoreCase(eu)) continue;
                String novo = trocarPalavra(txt, n, "Jogador");
                if (!novo.equals(txt)) { txt = novo; mudou = true; }
            }
            if (mudou) e.message = new ChatComponentText(txt);
        } catch (Throwable ignored) {
        }
    }

    /** troca o nick so quando e uma palavra inteira (nao troca "Ana" dentro de "Banana") */
    private static String trocarPalavra(String s, String nick, String por) {
        StringBuilder b = new StringBuilder();
        int de = 0, i = indexIgnoreCase(s, nick, 0);
        boolean mudou = false;
        while (i >= 0) {
            int fim = i + nick.length();
            boolean antesOk = i == 0 || !Character.isLetterOrDigit(s.charAt(i - 1)) && s.charAt(i - 1) != '_' || (i >= 2 && s.charAt(i - 2) == '§');
            boolean depoisOk = fim >= s.length() || !Character.isLetterOrDigit(s.charAt(fim)) && s.charAt(fim) != '_';
            if (antesOk && depoisOk) {
                b.append(s, de, i).append(por);
                de = fim;
                mudou = true;
            }
            i = indexIgnoreCase(s, nick, fim);
        }
        return mudou ? b.append(s.substring(de)).toString() : s;
    }
}
