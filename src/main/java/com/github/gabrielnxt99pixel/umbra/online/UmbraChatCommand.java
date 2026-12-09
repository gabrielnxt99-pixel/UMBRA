package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

import java.util.Arrays;
import java.util.List;

/**
 * /uc <mensagem>  -> manda mensagem no chat do UMBRA
 * /uc             -> mostra quem esta online no UMBRA
 */
public class UmbraChatCommand extends CommandBase {

    @Override
    public String getCommandName() {
        return "uc";
    }

    @Override
    public List<String> getCommandAliases() {
        return Arrays.asList("umbrachat");
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/uc <mensagem>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length == 0) {
            String lista = UmbraOnline.ONLINE.isEmpty() ? "ninguem" : String.join(", ", UmbraOnline.ONLINE);
            sender.addChatMessage(new ChatComponentText(EnumChatFormatting.DARK_PURPLE + "[UMBRA] "
                    + EnumChatFormatting.GRAY + "Online (" + UmbraOnline.ONLINE.size() + "): "
                    + EnumChatFormatting.WHITE + lista));
            return;
        }
        UmbraOnline.enviarChat(String.join(" ", args));
    }
}
