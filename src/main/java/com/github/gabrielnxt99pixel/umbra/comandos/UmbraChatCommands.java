package com.github.gabrielnxt99pixel.umbra.comandos;

import com.umbra.Umbra;
import com.umbra.account.AccountManager;
import com.umbra.account.Friends;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

import java.util.ArrayList;
import java.util.List;

/**
 * Comandos do client digitados no chat comecando com "." (nunca vao para o servidor).
 * Usa a mesma lista de amigos da aba Friends (Umbra.friends(), salva em config/umbra/friends.json).
 *
 *   .add friend <nick>     .remove friend <nick>     .friends     .addall <TAG>
 */
public final class UmbraChatCommands {

    private static final String PREFIXO = EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.RESET;

    private UmbraChatCommands() {}

    /** true = era comando do client (ja tratado; nao enviar ao servidor) */
    public static boolean tratar(String msg) {
        if (msg == null) return false;
        String t = msg.trim();
        if (!t.startsWith(".")) return false;
        String[] a = t.substring(1).trim().split("\\s+");
        String cmd = a.length > 0 ? a[0].toLowerCase() : "";
        try {
            if (cmd.equals("add") && a.length >= 2 && a[1].equalsIgnoreCase("friend")) addFriend(a.length >= 3 ? a[2] : null);
            else if ((cmd.equals("remove") || cmd.equals("del")) && a.length >= 2 && a[1].equalsIgnoreCase("friend")) removeFriend(a.length >= 3 ? a[2] : null);
            else if (cmd.equals("friends")) listar();
            else if (cmd.equals("addall")) addAll(a.length >= 2 ? a[1] : null);
            else if (cmd.equals("config")) {
                String sub = a.length >= 2 ? a[1].toLowerCase() : "";
                if (sub.equals("enviar") || sub.equals("share")) com.github.gabrielnxt99pixel.umbra.online.UmbraConfigShare.enviar();
                else if (sub.equals("usar") || sub.equals("use")) com.github.gabrielnxt99pixel.umbra.online.UmbraConfigShare.usar(a.length >= 3 ? a[2] : null);
                else dizer("Use " + EnumChatFormatting.YELLOW + ".config enviar" + EnumChatFormatting.WHITE + " para gerar um codigo, ou "
                        + EnumChatFormatting.YELLOW + ".config usar <codigo>" + EnumChatFormatting.WHITE + " para ficar com a config de alguem.");
            }
            else if (cmd.equals("discord")) discord(a.length >= 2 ? t.substring(1).trim().substring(7).trim() : null);
            else ajuda();
        } catch (Throwable e) {
            dizer(EnumChatFormatting.RED + "Erro no comando: " + e.getMessage());
        }
        return true;
    }

    private static void addFriend(String nick) {
        if (nick == null || nick.isEmpty()) { dizer(EnumChatFormatting.RED + "Use: .add friend <nick>"); return; }
        Friends f = Umbra.friends();
        if (!AccountManager.validName(nick)) { dizer(EnumChatFormatting.RED + "Nick invalido: " + nick); return; }
        if (f.isFriend(nick)) { dizer(EnumChatFormatting.YELLOW + nick + " ja e seu amigo"); return; }
        f.add(nick);
        dizer(EnumChatFormatting.GREEN + nick + EnumChatFormatting.WHITE + " adicionado aos amigos");
    }

    private static void removeFriend(String nick) {
        if (nick == null || nick.isEmpty()) { dizer(EnumChatFormatting.RED + "Use: .remove friend <nick>"); return; }
        Friends f = Umbra.friends();
        if (!f.isFriend(nick)) { dizer(EnumChatFormatting.YELLOW + nick + " nao esta nos amigos"); return; }
        f.remove(nick);
        dizer(EnumChatFormatting.RED + nick + EnumChatFormatting.WHITE + " removido dos amigos");
    }

    private static void listar() {
        List<String> l = Umbra.friends().list();
        if (l.isEmpty()) { dizer("Voce ainda nao tem amigos. Use .add friend <nick>"); return; }
        dizer("Amigos (" + l.size() + "): " + EnumChatFormatting.GREEN + juntar(l));
    }

    private static void addAll(String tagIn) {
        if (tagIn == null || tagIn.isEmpty()) { dizer(EnumChatFormatting.RED + "Use: .addall <TAG>"); return; }
        String tag = limparTag(tagIn);
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.getNetHandler() == null || tag.isEmpty()) { dizer(EnumChatFormatting.RED + "Entre em um servidor primeiro"); return; }
        String eu = mc.thePlayer != null ? mc.thePlayer.getName() : "";
        Friends f = Umbra.friends();
        List<String> novos = new ArrayList<String>();
        for (NetworkPlayerInfo info : mc.getNetHandler().getPlayerInfoMap()) {
            if (info == null || info.getGameProfile() == null) continue;
            String nick = info.getGameProfile().getName();
            if (nick == null || nick.equalsIgnoreCase(eu) || f.isFriend(nick) || !AccountManager.validName(nick)) continue;
            String tab = info.getDisplayName() != null ? info.getDisplayName().getFormattedText()
                    : ScorePlayerTeam.formatPlayerName(info.getPlayerTeam(), nick);
            tab = EnumChatFormatting.getTextWithoutFormattingCodes(tab);
            if (tab != null && temTag(tab, nick, tag) && f.add(nick)) novos.add(nick);
        }
        dizer(EnumChatFormatting.GREEN + "" + novos.size() + EnumChatFormatting.WHITE
                + (novos.size() == 1 ? " jogador do cla " : " jogadores do cla ") + EnumChatFormatting.GOLD + tag + EnumChatFormatting.WHITE + " adicionados");
        if (!novos.isEmpty()) dizer(EnumChatFormatting.GREEN + juntar(novos));
    }

    /** a tag aparece antes ou depois do nick no nome do TAB? ([ABC], ABC, (ABC)...), sem diferenciar maiusculas */
    static boolean temTag(String tab, String nick, String tag) {
        String resto = tab;
        int i = tab.toLowerCase().indexOf(nick.toLowerCase());
        if (i >= 0) resto = tab.substring(0, i) + " " + tab.substring(i + nick.length());
        for (String palavra : resto.split("[^A-Za-z0-9_]+")) if (palavra.equalsIgnoreCase(tag)) return true;
        return false;
    }

    private static String limparTag(String t) {
        return t.replaceAll("[\\[\\](){}<>]", "").trim();
    }

    private static String juntar(List<String> l) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < l.size(); i++) sb.append(i > 0 ? ", " : "").append(l.get(i));
        return sb.toString();
    }

    /** .discord colar (le o link copiado) | .discord <link> | .discord off | .discord */
    private static void discord(String arg) throws Exception {
        if (arg != null && (arg.equalsIgnoreCase("colar") || arg.equalsIgnoreCase("paste"))) {
            // o chat do Minecraft corta em 100 letras e o link e maior: le direto da area de transferencia
            String c = net.minecraft.client.gui.GuiScreen.getClipboardString();
            arg = c == null ? "" : c.trim();
            if (arg.isEmpty()) {
                dizer(EnumChatFormatting.RED + "A area de transferencia esta vazia. Copie o link do webhook e tente de novo.");
                return;
            }
        }
        if (arg == null || arg.isEmpty()) {
            String u = com.github.gabrielnxt99pixel.umbra.online.DiscordPrints.url();
            if (u == null) dizer("Prints no Discord: " + EnumChatFormatting.RED + "sem link." + EnumChatFormatting.WHITE
                    + " Copie o link do webhook e digite " + EnumChatFormatting.YELLOW + ".discord colar");
            else dizer("Prints no Discord: " + EnumChatFormatting.GREEN + "configurado" + EnumChatFormatting.GRAY + " ("
                    + com.github.gabrielnxt99pixel.umbra.online.DiscordPrints.mascarado(u) + ")"
                    + (com.umbra.module.impl.DiscordPrintsModule.ligado() ? "" : EnumChatFormatting.RED + " - modulo Discord Prints desligado"));
            return;
        }
        if (arg.equalsIgnoreCase("off") || arg.equalsIgnoreCase("remover")) {
            com.github.gabrielnxt99pixel.umbra.online.DiscordPrints.definir(null);
            dizer("Link do Discord removido. Os prints voltam a ser salvos na pasta.");
            return;
        }
        if (!com.github.gabrielnxt99pixel.umbra.online.DiscordPrints.linkValido(arg)) {
            dizer(EnumChatFormatting.RED + "Isso nao e um link de webhook do Discord (https://discord.com/api/webhooks/...)."
                    + EnumChatFormatting.WHITE + " Copie o link inteiro e digite " + EnumChatFormatting.YELLOW + ".discord colar");
            return;
        }
        com.github.gabrielnxt99pixel.umbra.online.DiscordPrints.definir(arg);
        if (com.umbra.module.impl.DiscordPrintsModule.INSTANCIA != null && !com.umbra.module.impl.DiscordPrintsModule.ligado())
            com.umbra.module.impl.DiscordPrintsModule.INSTANCIA.setEnabled(true);
        dizer(EnumChatFormatting.GREEN + "Pronto! " + EnumChatFormatting.WHITE + "Agora o F2 manda o print direto pro Discord.");
    }

    private static void ajuda() {
        dizer("Comandos: " + EnumChatFormatting.YELLOW + ".add friend <nick>" + EnumChatFormatting.WHITE + ", "
                + EnumChatFormatting.YELLOW + ".remove friend <nick>" + EnumChatFormatting.WHITE + ", "
                + EnumChatFormatting.YELLOW + ".friends" + EnumChatFormatting.WHITE + ", "
                + EnumChatFormatting.YELLOW + ".addall <TAG>" + EnumChatFormatting.WHITE + ", "
                + EnumChatFormatting.YELLOW + ".discord colar" + EnumChatFormatting.WHITE + ", "
                + EnumChatFormatting.YELLOW + ".config enviar/usar");
    }

    private static void dizer(String s) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) mc.thePlayer.addChatMessage(new ChatComponentText(PREFIXO + s));
    }
}
