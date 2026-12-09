package com.github.gabrielnxt99pixel.umbra.cosmetics;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tela "UMBRA Cosmetics": escolher aura, asas, pet e luvas (ligar/desligar, estilo e cor),
 * com o seu personagem girando na esquerda para ver como fica.
 */
public class UmbraCosmeticsScreen extends GuiScreen {

    private static final int FUNDO = 0xF0100A1A, PAINEL = 0xFF160E26, BORDA = 0xFF8A5CD6, TEXTO = 0xFFEDE7F6, CINZA = 0xFF9A90AE;
    private static final String[] TITULOS = {"Aura", "Wings", "Pet", "Gloves"};
    private static final String[] DICAS = {
            "Glowing rings and orbs around you",
            "Dragon, angel or demon wings",
            "Mini dragons flying around you",
            "Voxel gloves with effects"};

    private final GuiScreen anterior;
    private int aba = 0;
    private final List<Botao> botoes = new ArrayList<Botao>();
    private int px, py, pw, ph;
    private int barX, barY, barW;
    private boolean barraVisivel = false, arrastando = false;

    private void moverBarra(int mx, boolean enviar) {
        float f = Math.max(0f, Math.min(1f, (mx - barX) / (float) barW));
        UmbraCosmetics.escolherTamanho(Math.round(UmbraCosmetics.TAM_MIN + f * (UmbraCosmetics.TAM_MAX - UmbraCosmetics.TAM_MIN)), enviar);
    }

    @Override
    protected void mouseClickMove(int mx, int my, int botao, long tempo) {
        if (arrastando) moverBarra(mx, false);
        super.mouseClickMove(mx, my, botao, tempo);
    }

    @Override
    protected void mouseReleased(int mx, int my, int estado) {
        if (arrastando) {
            arrastando = false;
            moverBarra(mx, true);
        }
        super.mouseReleased(mx, my, estado);
    }

    public UmbraCosmeticsScreen(GuiScreen anterior) {
        this.anterior = anterior;
    }

    private static final class Botao {
        final int x, y, w, h;
        final Runnable acao;
        Botao(int x, int y, int w, int h, Runnable acao) { this.x = x; this.y = y; this.w = w; this.h = h; this.acao = acao; }
        boolean em(int mx, int my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    @Override
    public void initGui() {
        pw = Math.min(380, width - 20);
        ph = Math.min(250, height - 10);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        drawRect(0, 0, width, height, 0x99000000);
        botoes.clear();

        // painel
        drawRect(px - 1, py - 1, px + pw + 1, py + ph + 1, BORDA);
        drawRect(px, py, px + pw, py + ph, FUNDO);

        // titulo
        String titulo = EnumChatFormatting.BOLD + "U M B R A";
        fontRendererObj.drawStringWithShadow(titulo, px + 10, py + 8, 0xFFFFFF);
        fontRendererObj.drawString("COSMETICS", px + 12 + fontRendererObj.getStringWidth(titulo), py + 8, CINZA);
        int xFechar = px + pw - 16;
        boolean emFechar = mx >= xFechar && mx < xFechar + 10 && my >= py + 6 && my < py + 18;
        fontRendererObj.drawString("x", xFechar + 2, py + 8, emFechar ? 0xFFFFFF : CINZA);
        botoes.add(new Botao(xFechar, py + 6, 10, 12, new Runnable() { public void run() { mc.displayGuiScreen(anterior); } }));

        // preview do personagem
        int prevW = 110;
        drawRect(px + 8, py + 24, px + 8 + prevW, py + ph - 8, PAINEL);
        if (mc.thePlayer != null) {
            int cx = px + 8 + prevW / 2, cy = py + ph - 42;
            GlStateManager.color(1f, 1f, 1f, 1f);
            GuiInventory.drawEntityOnScreen(cx, cy, 52, cx - mx, cy - 75 - my, mc.thePlayer);
        } else {
            String s = "Join a world";
            String s2 = "to see the preview";
            fontRendererObj.drawString(s, px + 8 + (prevW - fontRendererObj.getStringWidth(s)) / 2, py + ph / 2 - 8, CINZA);
            fontRendererObj.drawString(s2, px + 8 + (prevW - fontRendererObj.getStringWidth(s2)) / 2, py + ph / 2 + 2, CINZA);
        }

        // abas
        int ax = px + 8 + prevW + 8, aw = pw - prevW - 24;
        int tabW = aw / 4;
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            int x = ax + i * tabW, y = py + 24;
            boolean sel = aba == i, em = mx >= x && mx < x + tabW - 2 && my >= y && my < y + 16;
            drawRect(x, y, x + tabW - 2, y + 16, sel ? 0xFF6B2FB3 : (em ? 0xFF2E1D4D : PAINEL));
            String cat = UmbraCosmetics.CATEGORIAS[i];
            boolean ligado = !UmbraCosmetics.meu(cat).isEmpty();
            String t = TITULOS[i] + (ligado ? EnumChatFormatting.GREEN + " •" : "");
            fontRendererObj.drawStringWithShadow(t, x + (tabW - 2 - fontRendererObj.getStringWidth(t)) / 2, y + 4, TEXTO);
            botoes.add(new Botao(x, y, tabW - 2, 16, new Runnable() { public void run() { aba = idx; } }));
        }

        // rodape: remover tudo / mostrar cosmeticos dos outros
        int yRod = py + ph - 22, xRod = ax;
        xRod = chip(xRod, yRod, EnumChatFormatting.RED + "Remove all my cosmetics", false, mx, my,
                new Runnable() { public void run() { UmbraCosmetics.removerTodos(); } });
        boolean outros = UmbraCosmetics.mostrandoOutros();
        chip(xRod, yRod, "Others' cosmetics: " + (outros ? EnumChatFormatting.GREEN + "ON" : EnumChatFormatting.RED + "OFF"),
                false, mx, my, new Runnable() { public void run() { UmbraCosmetics.alternarOutros(); } });

        final String cat = UmbraCosmetics.CATEGORIAS[aba];
        int y = py + 46;
        fontRendererObj.drawString(DICAS[aba], ax, y, CINZA);
        y += 14;

        // estilo (Off + estilos)
        fontRendererObj.drawString("STYLE", ax, y, 0xFFB79CF0);
        y += 11;
        String atual = UmbraCosmetics.estilo(UmbraCosmetics.meu(cat));
        String[][] estilos = UmbraCosmetics.ESTILOS.get(cat);
        int x = ax;
        x = chip(x, y, "Off", atual.isEmpty(), mx, my, new Runnable() { public void run() { UmbraCosmetics.escolherEstilo(cat, ""); } });
        for (final String[] e : estilos) {
            if (x + fontRendererObj.getStringWidth(e[1]) + 14 > ax + aw) { x = ax; y += 18; }
            x = chip(x, y, e[1], atual.equals(e[0]), mx, my, new Runnable() { public void run() { UmbraCosmetics.escolherEstilo(cat, e[0]); } });
        }
        y += 22;

        // tamanho (so asas)
        if (cat.equals(UmbraCosmetics.WINGS) && !atual.isEmpty()) {
            fontRendererObj.drawString("SIZE", ax, y + 3, 0xFFB79CF0);
            barX = ax + 32; barY = y + 2; barW = Math.min(150, aw - 80);
            int tam = UmbraCosmetics.tamanhoAsa();
            float f = (tam - UmbraCosmetics.TAM_MIN) / (float) (UmbraCosmetics.TAM_MAX - UmbraCosmetics.TAM_MIN);
            drawRect(barX, barY + 3, barX + barW, barY + 6, 0xFF2A1F3D);
            drawRect(barX, barY + 3, barX + (int) (barW * f), barY + 6, BORDA);
            int kx = barX + (int) (barW * f);
            drawRect(kx - 3, barY, kx + 3, barY + 9, 0xFFFFFFFF);
            fontRendererObj.drawStringWithShadow(tam + "%", barX + barW + 8, y + 3, 0xFFFFFF);
            barraVisivel = true;
            y += 16;
            boolean capa = UmbraCosmetics.capaComAsas();
            chip(ax, y, "Cape: " + (capa ? EnumChatFormatting.GREEN + "Shown (wings on top)" : EnumChatFormatting.RED + "Hidden"),
                    false, mx, my, new Runnable() { public void run() { UmbraCosmetics.alternarCapaComAsas(); } });
            y += 20;
        } else {
            barraVisivel = false;
        }

        // cores (asas desenhadas usam as cores do proprio desenho)
        if (UmbraCosmetics.temCoresProprias(cat, atual)) {
            fontRendererObj.drawString("COLOR", ax, y, 0xFFB79CF0);
            fontRendererObj.drawString("This design uses its own colors", ax, y + 12, CINZA);
            super.drawScreen(mx, my, partialTicks);
            return;
        }
        fontRendererObj.drawString("COLOR", ax, y, 0xFFB79CF0);
        y += 11;
        String corAtual = UmbraCosmetics.corEscolhida(cat);
        int sw = 18, gap = 5, porLinha = Math.max(1, (aw + gap) / (sw + gap));
        for (int i = 0; i < UmbraCosmetics.CORES.length; i++) {
            final String c = UmbraCosmetics.CORES[i];
            int cxp = ax + (i % porLinha) * (sw + gap), cyp = y + (i / porLinha) * (sw + gap);
            boolean sel = c.equals(corAtual), em = mx >= cxp && mx < cxp + sw && my >= cyp && my < cyp + sw;
            drawRect(cxp - 1, cyp - 1, cxp + sw + 1, cyp + sw + 1, sel ? 0xFFFFFFFF : (em ? 0xFF8A5CD6 : 0xFF2A1F3D));
            drawRect(cxp + 1, cyp + 1, cxp + sw - 1, cyp + sw - 1, 0xFF000000 | UmbraCosmetics.swatch(c));
            botoes.add(new Botao(cxp, cyp, sw, sw, new Runnable() { public void run() { UmbraCosmetics.escolherCor(cat, c); } }));
            if (em) fontRendererObj.drawStringWithShadow(UmbraCosmetics.nomeCor(c), mx + 8, my - 10, 0xFFFFFF);
        }
        int linhas = (UmbraCosmetics.CORES.length + porLinha - 1) / porLinha;
        y += linhas * (sw + gap) + 4;
        fontRendererObj.drawString("Selected: " + UmbraCosmetics.nomeCor(corAtual), ax, y, CINZA);


        super.drawScreen(mx, my, partialTicks);
    }

    private int chip(int x, int y, String texto, boolean sel, int mx, int my, Runnable acao) {
        int w = fontRendererObj.getStringWidth(texto) + 12, h = 15;
        boolean em = mx >= x && mx < x + w && my >= y && my < y + h;
        Gui.drawRect(x, y, x + w, y + h, sel ? BORDA : (em ? 0xFF3A2766 : 0xFF241838));
        if (sel) Gui.drawRect(x, y + h - 1, x + w, y + h, 0xFFFFFFFF);
        fontRendererObj.drawStringWithShadow(texto, x + 6, y + 4, sel ? 0xFFFFFF : TEXTO);
        botoes.add(new Botao(x, y, w, h, acao));
        return x + w + 5;
    }

    @Override
    protected void mouseClicked(int mx, int my, int botao) throws IOException {
        if (botao == 0 && barraVisivel && mx >= barX - 4 && mx <= barX + barW + 4 && my >= barY - 2 && my <= barY + 11) {
            arrastando = true;
            moverBarra(mx, false);
            return;
        }
        if (botao == 0) {
            for (Botao b : new ArrayList<Botao>(botoes)) {
                if (b.em(mx, my)) {
                    mc.getSoundHandler().playSound(net.minecraft.client.audio.PositionedSoundRecord.create(
                            new net.minecraft.util.ResourceLocation("gui.button.press"), 1.0F));
                    b.acao.run();
                    return;
                }
            }
        }
        super.mouseClicked(mx, my, botao);
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(anterior);
            return;
        }
        super.keyTyped(c, key);
    }
}
