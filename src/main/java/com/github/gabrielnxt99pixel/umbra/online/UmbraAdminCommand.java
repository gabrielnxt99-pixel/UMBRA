package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

import java.util.Arrays;
import java.util.List;

/**
 * /ub login <chave>        -> salva a chave de admin neste PC e reconecta mandando a chave
 * /ub ban <nick> [motivo]  -> bane o nick (e o ID/IP dele, se o Worker conhecer)
 * /ub unban <nick>         -> tira o ban
 * /ub kick <nick> [motivo] -> derruba a conexao do nick (ele pode voltar depois)
 * /ub bans                 -> lista os banidos
 * /ub anunciar <texto>     -> mensagem para todos os online
 * O client so manda o pedido: quem confere se voce e admin e o Worker.
 */
public class UmbraAdminCommand extends CommandBase {

    @Override
    public String getCommandName() {
        return "ub";
    }

    @Override
    public List<String> getCommandAliases() {
        return Arrays.asList("umbraban");
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/ub <login|ban|unban|kick|bans|anunciar>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    private static void avisar(ICommandSender sender, String texto) {
        sender.addChatMessage(new ChatComponentText(EnumChatFormatting.DARK_PURPLE + "[UMBRA] " + texto));
    }

    private static String juntar(String[] args, int de) {
        StringBuilder sb = new StringBuilder();
        for (int i = de; i < args.length; i++) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(args[i]);
        }
        return sb.toString();
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length == 0) {
            avisar(sender, EnumChatFormatting.GRAY + "Comandos: /ub login <chave>, /ub ban <nick> [motivo], /ub unban <nick>, "
                    + "/ub kick <nick> [motivo], /ub bans, /ub anunciar <texto>, /ub medalha <nick> <medalha>, /ub tirarmedalha <nick> <medalha>");
            return;
        }
        String sub = args[0].toLowerCase();

        if (sub.equals("login")) {
            if (args.length < 2) {
                avisar(sender, EnumChatFormatting.RED + "Use: /ub login <chave>");
                return;
            }
            if (!UmbraAdmin.salvarChave(juntar(args, 1))) {
                avisar(sender, EnumChatFormatting.RED + "Não consegui salvar a chave em config/umbra-admin.txt.");
                return;
            }
            avisar(sender, EnumChatFormatting.GRAY + "Chave salva. Reconectando ao UMBRA...");
            UmbraOnline.reconectar();
            return;
        }

        if (sub.equals("ban") || sub.equals("kick")) {
            if (args.length < 2) {
                avisar(sender, EnumChatFormatting.RED + "Use: /ub " + sub + " <nick> [motivo]");
                return;
            }
            UmbraOnline.enviarAdmin(sub, args[1], juntar(args, 2), null);
            return;
        }

        if (sub.equals("unban")) {
            if (args.length < 2) {
                avisar(sender, EnumChatFormatting.RED + "Use: /ub unban <nick>");
                return;
            }
            UmbraOnline.enviarAdmin("unban", args[1], null, null);
            return;
        }

        if (sub.equals("bans")) {
            UmbraOnline.enviarAdmin("bans", null, null, null);
            return;
        }

        if (sub.equals("medalha") || sub.equals("tirarmedalha")) {
            if (args.length < 3) {
                avisar(sender, EnumChatFormatting.RED + "Use: /ub " + sub + " <nick> <medalha>  (ex.: testador, secreta, staff)");
                return;
            }
            UmbraOnline.enviarAdmin(sub, args[1], null, args[2].toLowerCase());
            return;
        }

        if (sub.equals("anunciar")) {
            if (args.length < 2) {
                avisar(sender, EnumChatFormatting.RED + "Use: /ub anunciar <texto>");
                return;
            }
            UmbraOnline.enviarAdmin("anunciar", null, null, juntar(args, 1));
            return;
        }

        avisar(sender, EnumChatFormatting.RED + "Comando desconhecido. Use /ub para ver a lista.");
    }
}
