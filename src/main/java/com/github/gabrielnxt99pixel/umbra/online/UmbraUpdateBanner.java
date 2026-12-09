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
 * Aviso de versao nova do UMBRA.
 * - Nos menus (inclusive ESC): faixa no topo com os botoes "Atualizar agora" e "Ver no GitHub".
 * - Dentro do jogo: faixa por 15 segundos + mensagem no chat com [Atualizar agora] e [Ver no GitHub].
 * "Atualizar agora" fecha o Minecraft; o jar novo e instalado e e so abrir de novo.
 */
public class UmbraUpdateBanner {

    private static final int W = 300, H = 46;
    private static final int BTN_W = 140, BTN_H = 14;
    private long inicioNoJogo = 0;
    private boolean avisouNoChat = false;
    private boolean fechou = false;

    private static boolean ativo() {
        return UmbraUpdater.novaBuild > 0;
    }

    private static int bx(int x) { return x + 6; }                 // botao Atualizar
    private static int gx(int x) { return x + W - 6 - BTN_W; }     // botao GitHub
    private static int by(int y) { return y + H - BTN_H - 5; }

    private void desenhar(int larguraTela, int mx, int my) {
        Minecraft mc = Minecraft.getMinecraft();
        FontRenderer f = mc.fontRendererObj;
        int x = (larguraTela - W) / 2, y = 4;
        Gui.drawRect(x, y, x + W, y + H, 0xE6120A1F);
        Gui.drawRect(x, y + H - 1, x + W, y + H, 0xFF8A5CD6);

        f.drawStringWithShadow(EnumChatFormatting.LIGHT_PURPLE + "Nova versao do UMBRA: build " + UmbraUpdater.novaBuild,
                x + 6, y + 5, 0xFFFFFF);
        f.drawStringWithShadow(EnumChatFormatting.GRAY + UmbraUpdater.link.replace("https://", ""),
                x + 6, y + 15, 0xFFFFFF);

        botao(f, bx(x), by(y), UmbraUpdater.pronto ? "Atualizar agora" : "Baixando...", 0xFF6B2FB3, mx, my);
        botao(f, gx(x), by(y), "Ver no GitHub", 0xFF2A1547, mx, my);
    }

    private static void botao(FontRenderer f, int x, int y, String txt, int cor, int mx, int my) {
        boolean em = mx >= x && mx <= x + BTN_W && my >= y && my <= y + BTN_H;
        Gui.drawRect(x, y, x + BTN_W, y + BTN_H, em ? 0xFF8A5CD6 : cor);
        f.drawStringWithShadow(txt, x + (BTN_W - f.getStringWidth(txt)) / 2, y + 3, 0xFFFFFF);
    }

    @SubscribeEvent
    public void onTela(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (!ativo() || fechou) return;
        desenhar(e.gui.width, e.mouseX, e.mouseY);
    }

    @SubscribeEvent
    public void onClique(GuiScreenEvent.MouseInputEvent.Pre e) {
        if (!ativo() || fechou) return;
        if (!Mouse.getEventButtonState() || Mouse.getEventButton() != 0) return;
        Minecraft mc = Minecraft.getMinecraft();
        int mx = Mouse.getEventX() * e.gui.width / mc.displayWidth;
        int my = e.gui.height - Mouse.getEventY() * e.gui.height / mc.displayHeight - 1;
        int x = (e.gui.width - W) / 2, y = 4;

        if (dentro(mx, my, bx(x), by(y))) {
            UmbraUpdater.atualizarAgora();
            e.setCanceled(true);
        } else if (dentro(mx, my, gx(x), by(y))) {
            abrirLink();
            e.setCanceled(true);
        }
    }

    private static boolean dentro(int mx, int my, int x, int y) {
        return mx >= x && mx <= x + BTN_W && my >= y && my <= y + BTN_H;
    }

    @SubscribeEvent
    public void onHud(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL || !ativo()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.currentScreen != null) return;

        if (!avisouNoChat && UmbraUpdater.pronto) {
            avisouNoChat = true;
            inicioNoJogo = System.currentTimeMillis();

            ChatComponentText msg = new ChatComponentText(EnumChatFormatting.DARK_PURPLE + "[UMBRA] "
                    + EnumChatFormatting.GREEN + "Saiu a build " + UmbraUpdater.novaBuild + "! ");
            ChatComponentText atualizar = new ChatComponentText(EnumChatFormatting.LIGHT_PURPLE + "" + EnumChatFormatting.BOLD + "[Atualizar agora]");
            atualizar.setChatStyle(new ChatStyle().setChatClickEvent(
                    new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/umbraupdate")));
            ChatComponentText github = new ChatComponentText(" " + EnumChatFormatting.AQUA + "[Ver no GitHub]");
            github.setChatStyle(new ChatStyle().setChatClickEvent(
                    new ClickEvent(ClickEvent.Action.OPEN_URL, UmbraUpdater.link)));
            msg.appendSibling(atualizar);
            msg.appendSibling(github);
            mc.thePlayer.addChatMessage(msg);
        }
        if (avisouNoChat && System.currentTimeMillis() - inicioNoJogo < 15000) {
            desenhar(new ScaledResolution(mc).getScaledWidth(), -1, -1);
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
