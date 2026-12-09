package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.event.ClickEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

import java.awt.Desktop;
import java.net.URI;

/**
 * Tudo que aparece na tela sobre atualizacao:
 * - Versao nova: faixa no topo com "Atualizar agora" e "Ver no GitHub" (menus) + mensagem no chat (jogo).
 * - Menu principal: botao "Verificar atualizacao" no canto inferior esquerdo.
 * - Resultado da verificacao manual: aparece na tela (menus) ou no chat (jogo).
 */
public class UmbraUpdateBanner {

    private static final int W = 300, H = 46;
    private static final int BTN_W = 140, BTN_H = 14;
    private static final int CHECK_W = 150, CHECK_H = 14;

    private int buildAvisadaNoChat = 0;
    private long inicioFaixaNoJogo = 0;
    private String ultimoStatusNoChat = null;

    private static boolean temVersaoNova() {
        return UmbraUpdater.novaBuild > 0;
    }

    private static boolean ehMenuPrincipal(GuiScreen g) {
        return g instanceof GuiMainMenu || (g != null && g.getClass().getName().equals("com.umbra.gui.MainMenuScreen"));
    }

    // ---------- posicoes ----------
    private static int bx(int x) { return x + 6; }
    private static int gx(int x) { return x + W - 6 - BTN_W; }
    private static int by(int y) { return y + H - BTN_H - 5; }
    private static int cx() { return 4; }
    private static int cy(int alturaTela) { return alturaTela - CHECK_H - 4; }

    // ---------- desenho ----------
    private void faixaVersaoNova(int larguraTela, int mx, int my) {
        FontRenderer f = Minecraft.getMinecraft().fontRendererObj;
        int x = (larguraTela - W) / 2, y = 4;
        Gui.drawRect(x, y, x + W, y + H, 0xE6120A1F);
        Gui.drawRect(x, y + H - 1, x + W, y + H, 0xFF8A5CD6);
        f.drawStringWithShadow(EnumChatFormatting.LIGHT_PURPLE + "Nova versao do UMBRA: build " + UmbraUpdater.novaBuild,
                x + 6, y + 5, 0xFFFFFF);
        f.drawStringWithShadow(EnumChatFormatting.GRAY + UmbraUpdater.link.replace("https://", ""),
                x + 6, y + 15, 0xFFFFFF);
        botao(f, bx(x), by(y), BTN_W, BTN_H, UmbraUpdater.pronto ? "Atualizar agora" : "Baixando...", 0xFF6B2FB3, mx, my);
        botao(f, gx(x), by(y), BTN_W, BTN_H, "Ver no GitHub", 0xFF2A1547, mx, my);
    }

    private static void status(int larguraTela, int y) {
        String s = UmbraUpdater.status;
        if (s == null || System.currentTimeMillis() > UmbraUpdater.statusAte) return;
        FontRenderer f = Minecraft.getMinecraft().fontRendererObj;
        int w = f.getStringWidth(s) + 12, x = (larguraTela - w) / 2;
        Gui.drawRect(x, y, x + w, y + 14, 0xE6120A1F);
        f.drawStringWithShadow(s, x + 6, y + 3, 0xFFFFFF);
    }

    private static void botao(FontRenderer f, int x, int y, int w, int h, String txt, int cor, int mx, int my) {
        boolean em = dentro(mx, my, x, y, w, h);
        Gui.drawRect(x, y, x + w, y + h, em ? 0xFF8A5CD6 : cor);
        f.drawStringWithShadow(txt, x + (w - f.getStringWidth(txt)) / 2, y + (h - 8) / 2, 0xFFFFFF);
    }

    private static boolean dentro(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    // ---------- menus ----------
    @SubscribeEvent
    public void onAbrirTela(GuiOpenEvent e) {
        if (ehMenuPrincipal(e.gui)) UmbraUpdater.aoVoltarMenu();
    }

    @SubscribeEvent
    public void onTela(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (temVersaoNova()) {
            faixaVersaoNova(e.gui.width, e.mouseX, e.mouseY);
            status(e.gui.width, H + 8);
        } else {
            status(e.gui.width, 6);
        }
        if (ehMenuPrincipal(e.gui) && UmbraUpdater.ativo() && !temVersaoNova()) {
            FontRenderer f = Minecraft.getMinecraft().fontRendererObj;
            botao(f, cx(), cy(e.gui.height), CHECK_W, CHECK_H,
                    "Build " + UmbraUpdater.minhaBuild() + "  |  Verificar atualizacao", 0xCC2A1547, e.mouseX, e.mouseY);
        }
    }

    @SubscribeEvent
    public void onClique(GuiScreenEvent.MouseInputEvent.Pre e) {
        if (!Mouse.getEventButtonState() || Mouse.getEventButton() != 0) return;
        Minecraft mc = Minecraft.getMinecraft();
        int mx = Mouse.getEventX() * e.gui.width / mc.displayWidth;
        int my = e.gui.height - Mouse.getEventY() * e.gui.height / mc.displayHeight - 1;

        if (temVersaoNova()) {
            int x = (e.gui.width - W) / 2, y = 4;
            if (dentro(mx, my, bx(x), by(y), BTN_W, BTN_H)) {
                UmbraUpdater.atualizarAgora();
                e.setCanceled(true);
            } else if (dentro(mx, my, gx(x), by(y), BTN_W, BTN_H)) {
                abrirLink();
                e.setCanceled(true);
            }
        } else if (ehMenuPrincipal(e.gui) && UmbraUpdater.ativo()
                && dentro(mx, my, cx(), cy(e.gui.height), CHECK_W, CHECK_H)) {
            UmbraUpdater.verificar(true);
            e.setCanceled(true);
        }
    }

    // ---------- dentro do jogo ----------
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        // resultado do /umbraupdate ou do botao, quando voce esta num mundo
        String s = UmbraUpdater.status;
        if (s != null && !s.equals(ultimoStatusNoChat) && System.currentTimeMillis() <= UmbraUpdater.statusAte
                && mc.currentScreen == null) {
            ultimoStatusNoChat = s;
            mc.thePlayer.addChatMessage(new ChatComponentText(EnumChatFormatting.DARK_PURPLE + "[UMBRA] "
                    + EnumChatFormatting.GRAY + s));
        }

        // versao nova pronta: avisa uma vez por build
        if (temVersaoNova() && UmbraUpdater.pronto && buildAvisadaNoChat != UmbraUpdater.novaBuild) {
            buildAvisadaNoChat = UmbraUpdater.novaBuild;
            inicioFaixaNoJogo = System.currentTimeMillis();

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
    }

    @SubscribeEvent
    public void onHud(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL || !temVersaoNova()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.currentScreen != null) return;
        if (inicioFaixaNoJogo > 0 && System.currentTimeMillis() - inicioFaixaNoJogo < 15000) {
            faixaVersaoNova(new ScaledResolution(mc).getScaledWidth(), -1, -1);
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
