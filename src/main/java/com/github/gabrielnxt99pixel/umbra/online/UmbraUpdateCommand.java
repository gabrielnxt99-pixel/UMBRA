package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

/** /umbraupdate -> fecha o jogo e instala a versao nova do UMBRA */
public class UmbraUpdateCommand extends CommandBase {
    @Override public String getCommandName() { return "umbraupdate"; }
    @Override public String getCommandUsage(ICommandSender sender) { return "/umbraupdate"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean canCommandSenderUseCommand(ICommandSender sender) { return true; }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (UmbraUpdater.novaBuild <= 0) {
            sender.addChatMessage(new ChatComponentText(EnumChatFormatting.DARK_PURPLE + "[UMBRA] "
                    + EnumChatFormatting.GRAY + "Voce ja esta na versao mais nova."));
            return;
        }
        sender.addChatMessage(new ChatComponentText(EnumChatFormatting.DARK_PURPLE + "[UMBRA] "
                + EnumChatFormatting.GREEN + (UmbraUpdater.pronto
                ? "Fechando o jogo para atualizar... depois e so abrir de novo!"
                : "Terminando de baixar... o jogo fecha sozinho em seguida.")));
        UmbraUpdater.atualizarAgora();
    }
}
