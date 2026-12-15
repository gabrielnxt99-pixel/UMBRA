package com.github.gabrielnxt99pixel.umbra.chat;

import com.umbra.gui.UScreen;
import com.umbra.render.Draw;
import com.umbra.render.Theme;
import com.umbra.render.UFont;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Bloco de notas do UMBRA. Salva sozinho em config/umbra/notas.txt. */
public final class NotasScreen extends UScreen {

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final float TAM = 10.5f, LH = 15;

    private final GuiScreen parent;
    private final List<String> linhas = new ArrayList<String>();
    private int linha, coluna;
    private float rolagem;
    private long mudouEm, salvoEm = 1;

    public NotasScreen(GuiScreen parent) {
        this.parent = parent;
        carregar();
        linha = linhas.size() - 1;
        coluna = linhas.get(linha).length();
    }

    private static File arquivo() {
        return new File(com.umbra.Umbra.configDir(), "notas.txt");
    }

    private void carregar() {
        linhas.clear();
        try {
            File f = arquivo();
            if (f.isFile()) linhas.addAll(Arrays.asList(new String(Files.readAllBytes(f.toPath()), UTF8).replace("\r", "").split("\n", -1)));
        } catch (Throwable ignored) {
        }
        if (linhas.isEmpty()) linhas.add("");
    }

    private void salvar() {
        try {
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < linhas.size(); i++) {
                if (i > 0) b.append('\n');
                b.append(linhas.get(i));
            }
            Files.write(arquivo().toPath(), b.toString().getBytes(UTF8));
            salvoEm = System.currentTimeMillis();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        if (mudouEm > salvoEm) salvar();
    }

    private float painelW() { return Math.min(640, vw - 40); }

    @Override
    protected void render(float partial) {
        Draw.rect(0, 0, vw, vh, 0x99000000);
        float pw = painelW(), ph = vh - 50, px = (vw - pw) / 2f, py = 25;
        Draw.panel(px, py, pw, ph, 12, 0xF5141210, 0x88F2C94C);
        Draw.icon("file", px + 18, py + 16, 18, 0xFFFFD36B);
        UFont.SEMIBOLD.draw("Bloco de notas", px + 44, py + 14, 15, 0xFFFFFFFF);
        boolean salvo = mudouEm <= salvoEm;
        UFont.REGULAR.draw(salvo ? "Salvo  •  Esc para fechar" : "Salvando...", px + 44, py + 33, 8.5f, salvo ? Theme.MUTED : 0xFFFFD36B);
        if (!salvo && System.currentTimeMillis() - mudouEm > 800) salvar();

        float tx = px + 18, ty = py + 52, tw = pw - 36, th = py + ph - 14 - ty;
        Draw.panel(tx - 4, ty - 4, tw + 8, th + 8, 8, 0xFF0F0D09, 0x445E4E2A);
        float cursorY = linha * LH;
        if (cursorY - rolagem > th - LH) rolagem = cursorY - th + LH;
        if (cursorY < rolagem) rolagem = cursorY;
        scissor(tx - 2, ty - 2, tw + 4, th + 4);
        for (int i = 0; i < linhas.size(); i++) {
            float y = ty + i * LH - rolagem;
            if (y + LH < ty || y > ty + th) continue;
            UFont.REGULAR.draw(linhas.get(i), tx + 4, y + 2, TAM, Theme.TEXT);
        }
        if (System.currentTimeMillis() / 500 % 2 == 0) {
            String antes = linhas.get(linha).substring(0, Math.min(coluna, linhas.get(linha).length()));
            float cx = tx + 4 + UFont.REGULAR.width(antes, TAM);
            Draw.rect(cx, ty + linha * LH - rolagem + 1, 1.2f, LH - 2, 0xFFFFD36B);
        }
        endScissor();
    }

    @Override
    protected void key(char c, int code) {
        if (code == Keyboard.KEY_ESCAPE) {
            salvar();
            mc.displayGuiScreen(parent);
            return;
        }
        String l = linhas.get(linha);
        coluna = Math.min(coluna, l.length());
        boolean mudou = true;
        if (code == Keyboard.KEY_RETURN || code == Keyboard.KEY_NUMPADENTER) {
            linhas.set(linha, l.substring(0, coluna));
            linhas.add(linha + 1, l.substring(coluna));
            linha++;
            coluna = 0;
        } else if (code == Keyboard.KEY_BACK) {
            if (coluna > 0) {
                linhas.set(linha, l.substring(0, coluna - 1) + l.substring(coluna));
                coluna--;
            } else if (linha > 0) {
                String acima = linhas.get(linha - 1);
                linhas.set(linha - 1, acima + l);
                linhas.remove(linha);
                linha--;
                coluna = acima.length();
            }
        } else if (code == Keyboard.KEY_DELETE) {
            if (coluna < l.length()) linhas.set(linha, l.substring(0, coluna) + l.substring(coluna + 1));
            else if (linha < linhas.size() - 1) {
                linhas.set(linha, l + linhas.get(linha + 1));
                linhas.remove(linha + 1);
            }
        } else if (code == Keyboard.KEY_LEFT) {
            mudou = false;
            if (coluna > 0) coluna--;
            else if (linha > 0) { linha--; coluna = linhas.get(linha).length(); }
        } else if (code == Keyboard.KEY_RIGHT) {
            mudou = false;
            if (coluna < l.length()) coluna++;
            else if (linha < linhas.size() - 1) { linha++; coluna = 0; }
        } else if (code == Keyboard.KEY_UP) {
            mudou = false;
            if (linha > 0) { linha--; coluna = Math.min(coluna, linhas.get(linha).length()); }
        } else if (code == Keyboard.KEY_DOWN) {
            mudou = false;
            if (linha < linhas.size() - 1) { linha++; coluna = Math.min(coluna, linhas.get(linha).length()); }
        } else if (code == Keyboard.KEY_HOME) {
            mudou = false;
            coluna = 0;
        } else if (code == Keyboard.KEY_END) {
            mudou = false;
            coluna = l.length();
        } else if (code == Keyboard.KEY_V && GuiScreen.isCtrlKeyDown()) {
            String cl = GuiScreen.getClipboardString();
            if (cl == null || cl.isEmpty()) return;
            String[] partes = cl.replace("\r", "").split("\n", -1);
            String fim = l.substring(coluna);
            linhas.set(linha, l.substring(0, coluna) + partes[0]);
            for (int i = 1; i < partes.length; i++) linhas.add(linha + i, partes[i]);
            linha += partes.length - 1;
            coluna = linhas.get(linha).length();
            linhas.set(linha, linhas.get(linha) + fim);
        } else if (c >= ' ' && c != 127 && l.length() < 300) {
            linhas.set(linha, l.substring(0, coluna) + c + l.substring(coluna));
            coluna++;
        } else {
            mudou = false;
        }
        if (mudou) mudouEm = System.currentTimeMillis();
    }

    @Override
    protected void scroll(float x, float y, int dir) {
        rolagem = Math.max(0, rolagem - dir * LH * 2);
    }
}
