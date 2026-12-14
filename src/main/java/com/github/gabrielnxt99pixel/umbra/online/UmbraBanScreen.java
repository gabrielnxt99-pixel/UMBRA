package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

/** Tela de banido: nao sai com ESC e nao deixa abrir nada; so da para fechar o jogo. Preto e dourado. */
public final class UmbraBanScreen extends GuiScreen {

    private static final int OURO = 0xF2C94C, OURO_CLARO = 0xFFD36B, TEXTO = 0xFFF9EC, CINZA = 0xB8AC90;
    private final String motivo;

    public UmbraBanScreen(String motivo) {
        this.motivo = motivo == null ? "sem motivo" : motivo;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        buttonList.add(new GuiButton(0, width / 2 - 100, height / 2 + 40, 200, 20, "Sair do jogo"));
    }

    @Override
    protected void actionPerformed(GuiButton b) {
        if (b.id == 0) mc.shutdown();
    }

    @Override
    protected void keyTyped(char c, int key) {
        // ESC e qualquer tecla nao fazem nada
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawRect(0, 0, width, height, 0xFF070605);
        int cx = width / 2, cy = height / 2;
        int w = 300, h = 130;
        drawRect(cx - w / 2 - 1, cy - 70 - 1, cx + w / 2 + 1, cy - 70 + h + 1, 0xFF000000 | OURO);
        drawRect(cx - w / 2, cy - 70, cx + w / 2, cy - 70 + h, 0xFF100E0A);
        drawCenteredString(fontRendererObj, "UMBRA", cx, cy - 60, 0xFF000000 | OURO);
        drawCenteredString(fontRendererObj, "Você foi banido do UMBRA", cx, cy - 40, 0xFF000000 | OURO_CLARO);
        drawCenteredString(fontRendererObj, "Motivo: " + motivo, cx, cy - 20, 0xFF000000 | TEXTO);
        drawCenteredString(fontRendererObj, "Você não pode entrar em servidores nem mundos com este client.", cx, cy - 2, 0xFF000000 | CINZA);
        drawCenteredString(fontRendererObj, "Se achar que foi um erro, fale com a equipe do UMBRA.", cx, cy + 12, 0xFF000000 | CINZA);
        super.drawScreen(mx, my, pt);
    }
}
