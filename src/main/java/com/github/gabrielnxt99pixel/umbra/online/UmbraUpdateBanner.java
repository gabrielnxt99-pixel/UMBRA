package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.event.ClickEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;

import java.awt.Desktop;
import java.net.URI;

/**
 * Aviso na tela quando sai versao nova do UMBRA, com o link do GitHub.
 * - Nos menus: faixa no topo da tela; clicar nela abre o link.
 * - Dentro do jogo: faixa por 15 segundos + mensagem no chat com o link clicavel.
 */
public class UmbraUpdateBanner {

    private static final int W = 300, H = 30;
    private long inicioNoJogo = 0;
    private boolean avisouNoChat = false;
    private boolean fechado = false;

    private static boolean ativo() {
        return UmbraUpdater.novaBuild > 0;
    }

    private static String linha1() {
        return EnumChatFormatting.LIGHT_PURPLE + "UMBRA build " + UmbraUpdater.novaBuild + " disponivel! "
                + (UmbraUpdater.pronto
                ? EnumChatFormatting.GREEN + "Feche e abra o jogo para atualizar."
                : EnumChatFormatting.GRAY + "Baixando...");
    }

    private static String linha2() {
        return EnumChatFormatting.AQUA + UmbraUpdater.link.replace("https://", "");
    }

    private void desenhar(int larguraTela) {
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer f = mc.fontRendererObj;
        int x = (larguraTela - W) / 2, y = 4;
        Gui.drawRect(x, y, x + W, y + H, 0xE0120A1F);
        Gui.drawRect(x, y + H - 2, x + W, y + H, 0xFF8A5CD6);
        f.drawStringWithShadow(linha1(), x + 8, y + 5, 0xFFFFFF);
        f.drawStringWithShadow(linha2(), x + 8, y + 16, 0xFFFFFF);
    }

    /** Nos menus (inclusive o menu inicial do UMBRA). */
    @SubscribeEvent
    public void onTela(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (!ativo() || fechado) return;
        desenhar(e.gui.width);
    }

    /** Clique na faixa abre o link do GitHub. */
    @SubscribeEvent
    public void onClique(GuiScreenEvent.MouseInputEvent.Pre e) {
        if (!ativo() || fechado) return;
        if (!Mouse.getEventButtonState() || Mouse.getEventButton() != 0) return;
        Minecraft mc = Minecraft.getMinecraft();
        int mx = Mouse.getEventX() * e.gui.width / mc.displayWidth;
        int my = e.gui.height - Mouse.getEventY() * e.gui.height / mc.displayHeight - 1;
        int x = (e.gui.width - W) / 2, y = 4;
        if (mx >= x && mx <= x + W && my >= y && my <= y + H) {
            abrirLink();
            fechado = true;
            e.setCanceled(true);
        }
    }

    /** Dentro do jogo: faixa por 15 segundos e link clicavel no chat. */
    @SubscribeEvent
    public void onHud(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL || !ativo()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        if (!avisouNoChat) {
            avisouNoChat = true;
            inicioNoJogo = System.currentTimeMillis();
            ChatComponentText msg = new ChatComponentText(EnumChatFormatting.DARK_PURPLE + "[UMBRA] "
                    + EnumChatFormatting.GREEN + "Saiu a build " + UmbraUpdater.novaBuild + "! "
                    + EnumChatFormatting.AQUA + "" + EnumChatFormatting.UNDERLINE + "Clique aqui para ver no GitHub");
            msg.setChatStyle(new ChatStyle().setChatClickEvent(
                    new ClickEvent(ClickEvent.Action.OPEN_URL, UmbraUpdater.link)));
            mc.thePlayer.addChatMessage(msg);
        }
        if (System.currentTimeMillis() - inicioNoJogo < 15000) {
            desenhar(new ScaledResolution(mc).getScaledWidth());
        }
    }

    private static void abrirLink() {
        try {
            Desktop.getDesktop().browse(new URI(UmbraUpdater.link));
        } catch (Throwable t) {
            try {
                Runtime.getRuntime().exec(new String[]{"rundll32", "url.dll,FileProtocolHandler", UmbraUpdater.link});
            } catch (Throwable ignored) {
            }
        }
    }
}
