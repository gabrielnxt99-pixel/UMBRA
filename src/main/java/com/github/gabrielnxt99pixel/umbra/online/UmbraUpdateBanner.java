package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

import java.awt.Desktop;
import java.net.URI;

/**
 * Atualizacao: aparece SO no menu inicial, num cantinho (inferior esquerdo).
 * - Sem versao nova: botao "Verificar atualizacao".
 * - Com versao nova: "Build X disponivel" + [Atualizar agora] [GitHub].
 * Dentro de servidor/mundo nao aparece nada (so o resultado do /umbraupdate, se voce usar).
 */
public class UmbraUpdateBanner {

    private static final int W = 176, H_BTN = 13;
    private String ultimoStatusNoChat = null;

    private static boolean ehMenuPrincipal(GuiScreen g) {
        return g instanceof GuiMainMenu || (g != null && g.getClass().getName().equals("com.umbra.gui.MainMenuScreen"));
    }

    private static boolean dentro(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // posicoes (canto inferior esquerdo, acima do texto "Mods")
    private static int x0() { return 4; }
    private static int y0(GuiScreen g) { return g.height - 52; }

    private static void botao(FontRenderer f, int x, int y, int w, String txt, int cor, int mx, int my) {
        boolean em = dentro(mx, my, x, y, w, H_BTN);
        Gui.drawRect(x, y, x + w, y + H_BTN, em ? 0xFF8A5CD6 : cor);
        f.drawStringWithShadow(txt, x + (w - f.getStringWidth(txt)) / 2, y + 3, 0xFFFFFF);
    }

    @SubscribeEvent
    public void onAbrirTela(GuiOpenEvent e) {
        if (ehMenuPrincipal(e.gui)) UmbraUpdater.aoVoltarMenu();
        // configuracoes abertas pelo menu inicial: o editor de HUD precisa do jogador, entao nao abre sem mundo
        if (e.gui != null && Minecraft.getMinecraft().thePlayer == null
                && e.gui.getClass().getName().equals("com.umbra.gui.HudEditorScreen")) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onTela(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (!ehMenuPrincipal(e.gui) || !UmbraUpdater.botaoVisivel()) return;
        FontRenderer f = Minecraft.getMinecraft().fontRendererObj;
        int x = x0(), y = y0(e.gui);

        if (UmbraUpdater.novaBuild > 0 && UmbraUpdater.mostrarAviso) {
            Gui.drawRect(x, y, x + W, y + 34, 0xE0120A1F);
            Gui.drawRect(x, y, x + 2, y + 34, 0xFF8A5CD6);
            f.drawStringWithShadow(EnumChatFormatting.LIGHT_PURPLE + "Build " + UmbraUpdater.novaBuild + " disponivel"
                    + EnumChatFormatting.GRAY + " (voce: " + UmbraUpdater.minhaBuild() + ")", x + 6, y + 4, 0xFFFFFF);
            botao(f, x + 6, y + 17, 104, UmbraUpdater.pronto ? "Atualizar agora" : "Baixando...", 0xFF6B2FB3, e.mouseX, e.mouseY);
            botao(f, x + 114, y + 17, 56, "GitHub", 0xFF2A1547, e.mouseX, e.mouseY);
        } else {
            botao(f, x, y + 21, W, "Build " + UmbraUpdater.minhaBuild() + "  |  Verificar atualizacao", 0xCC2A1547, e.mouseX, e.mouseY);
        }

        // resultado da verificacao (logo acima)
        String s = UmbraUpdater.status;
        if (s != null && System.currentTimeMillis() <= UmbraUpdater.statusAte) {
            int w = f.getStringWidth(s) + 10;
            Gui.drawRect(x, y - 15, x + w, y - 2, 0xE0120A1F);
            f.drawStringWithShadow(s, x + 5, y - 12, 0xFFFFFF);
        }
    }

    @SubscribeEvent
    public void onClique(GuiScreenEvent.MouseInputEvent.Pre e) {
        if (!ehMenuPrincipal(e.gui) || !UmbraUpdater.botaoVisivel()) return;
        if (!Mouse.getEventButtonState() || Mouse.getEventButton() != 0) return;
        Minecraft mc = Minecraft.getMinecraft();
        int mx = Mouse.getEventX() * e.gui.width / mc.displayWidth;
        int my = e.gui.height - Mouse.getEventY() * e.gui.height / mc.displayHeight - 1;
        int x = x0(), y = y0(e.gui);

        if (UmbraUpdater.novaBuild > 0 && UmbraUpdater.mostrarAviso) {
            if (dentro(mx, my, x + 6, y + 17, 104, H_BTN)) {
                UmbraUpdater.atualizarAgora();
                e.setCanceled(true);
            } else if (dentro(mx, my, x + 114, y + 17, 56, H_BTN)) {
                abrirLink();
                e.setCanceled(true);
            }
        } else if (dentro(mx, my, x, y + 21, W, H_BTN)) {
            UmbraUpdater.verificar(true);
            e.setCanceled(true);
        }
    }

    /** so o resultado do /umbraupdate aparece no chat (quando voce mesmo pede) */
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.currentScreen != null || !UmbraUpdater.pedidoPeloChat) return;
        String s = UmbraUpdater.status;
        if (s != null && !s.equals(ultimoStatusNoChat) && System.currentTimeMillis() <= UmbraUpdater.statusAte) {
            ultimoStatusNoChat = s;
            mc.thePlayer.addChatMessage(new ChatComponentText(EnumChatFormatting.DARK_PURPLE + "[UMBRA] " + EnumChatFormatting.GRAY + s));
        }
    }

    private static void abrirLink() {
        try {
            Desktop.getDesktop().browse(new URI(UmbraUpdater.link));
            return;
        } catch (Throwable ignored) {
        }
        try {
            if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
                Runtime.getRuntime().exec(new String[]{"rundll32", "url.dll,FileProtocolHandler", UmbraUpdater.link});
                return;
            }
        } catch (Throwable ignored) {
        }
        // celular / sem navegador: copia o link
        GuiScreen.setClipboardString(UmbraUpdater.link);
        UmbraUpdater.status = "Link copiado! Cole no navegador.";
        UmbraUpdater.statusAte = System.currentTimeMillis() + 6000;
    }
}
