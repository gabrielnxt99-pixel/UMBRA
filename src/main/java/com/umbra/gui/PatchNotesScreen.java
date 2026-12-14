package com.umbra.gui;

import com.umbra.cosmetics.Backgrounds;
import com.umbra.Umbra;
import com.umbra.render.Draw;
import com.umbra.render.Theme;
import com.umbra.render.UFont;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * "Patchs de atualizacoes": lista do que mudou em cada build (assets/umbra/patchnotes.txt).
 * Aberto pelo botao no canto inferior direito do menu inicial.
 */
public final class PatchNotesScreen extends UScreen {

    private static final class Build {
        final String titulo;
        final List<String> itens = new ArrayList<>();
        Build(String titulo) { this.titulo = titulo; }
    }

    private static List<Build> cache;

    private final GuiScreen parent;
    private float scroll, scrollMax, alvo;
    // linhas ja quebradas para a largura atual
    private float larguraQuebra = -1;
    private final List<Object[]> linhas = new ArrayList<>(); // {tipo(0=titulo,1=topico,2=continuacao), texto}

    private static final float FONTE = 10.5f, FONTE_T = 14f, LH = 16, LH_T = 30, ESPACO_BUILD = 14;

    public PatchNotesScreen(GuiScreen parent) {
        this.parent = parent;
    }

    static List<Build> notas() {
        if (cache != null) return cache;
        List<Build> out = new ArrayList<>();
        int atual = 0;
        try {
            atual = com.github.gabrielnxt99pixel.umbra.online.UmbraUpdater.minhaBuild();
        } catch (Throwable ignored) {
        }
        try (InputStream in = PatchNotesScreen.class.getResourceAsStream("/assets/umbra/patchnotes.txt")) {
            if (in != null) {
                BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
                Build b = null;
                for (String l; (l = r.readLine()) != null; ) {
                    l = l.trim();
                    if (l.isEmpty() || l.startsWith("#") && !l.startsWith("##")) continue;
                    if (l.startsWith("##")) {
                        String n = l.substring(2).trim();
                        if (n.equalsIgnoreCase("NOVA")) n = atual > 0 ? String.valueOf(atual) : "nova";
                        b = new Build("Build " + n);
                        out.add(b);
                    } else if (b != null) {
                        b.itens.add(l.startsWith("-") ? l.substring(1).trim() : l);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        cache = out;
        return out;
    }

    private float painelW() { return Math.min(620, vw - 60); }

    private void quebrar(float largura) {
        if (largura == larguraQuebra) return;
        larguraQuebra = largura;
        linhas.clear();
        for (Build b : notas()) {
            linhas.add(new Object[]{0, b.titulo});
            for (String item : b.itens) {
                boolean primeira = true;
                String resto = item;
                while (!resto.isEmpty()) {
                    String parte = cortar(resto, largura);
                    linhas.add(new Object[]{primeira ? 1 : 2, parte});
                    resto = resto.substring(parte.length()).trim();
                    primeira = false;
                }
            }
        }
    }

    /** maior pedaco do texto (ate um espaco) que cabe na largura */
    private static String cortar(String s, float largura) {
        if (UFont.REGULAR.width(s, FONTE) <= largura) return s;
        int corte = -1;
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) == ' ' && UFont.REGULAR.width(s.substring(0, i), FONTE) <= largura) corte = i;
        }
        if (corte <= 0) {
            corte = 1;
            while (corte < s.length() && UFont.REGULAR.width(s.substring(0, corte + 1), FONTE) <= largura) corte++;
        }
        return s.substring(0, corte);
    }

    @Override
    protected void render(float partial) {
        Umbra.backgrounds().draw(Backgrounds.Target.MAIN, 0, 0, vw, vh);
        Draw.rect(0, 0, vw, vh, 0x99000000);
        float pw = painelW(), ph = vh - 60, px = (vw - pw) / 2f, py = 30;
        Draw.glow(px, py, pw, ph, 18, 0x50000000);
        Draw.panel(px, py, pw, ph, 12, 0xF0141210, 0x66F2C94C);
        Draw.moldura(px, py, pw, ph, 12);
        Draw.icon("file", px + 20, py + 18, 22, 0xFFFFD36B);
        UFont.SEMIBOLD.draw("Patchs de atualizações", px + 52, py + 16, 18, 0xFFFFFFFF);
        UFont.REGULAR.draw("Tudo que mudou em cada build do UMBRA Client", px + 52, py + 39, 9.5f, Theme.MUTED);

        // fechar
        float fx = px + pw - 40, fy = py + 18;
        boolean fh = hover(fx, fy, 24, 24);
        Draw.panel(fx, fy, 24, 24, 12, fh ? 0xFF2A2417 : 0xFF16140E, fh ? 0xFFFFD36B : 0xFF5E4E2A);
        Draw.icon("close", fx + 6, fy + 6, 12, fh ? 0xFFFFFFFF : Theme.MUTED);
        Draw.divisor(px + 16, py + 62, pw - 32, 0x77F2C94C);

        float lx = px + 26, ly = py + 74, lw = pw - 52, lh = py + ph - 16 - ly;
        quebrar(lw - 18);
        float total = 0;
        for (int i = 0; i < linhas.size(); i++) {
            int tipo = (Integer) linhas.get(i)[0];
            total += tipo == 0 ? LH_T + (i > 0 ? ESPACO_BUILD : 0) : LH;
        }
        scrollMax = Math.max(0, total - lh);
        alvo = Math.max(0, Math.min(scrollMax, alvo));
        scroll += (alvo - scroll) * 0.3f;
        if (Math.abs(alvo - scroll) < 0.3f) scroll = alvo;

        scissor(px + 2, ly - 4, pw - 4, lh + 8);
        float y = ly - scroll;
        boolean primeiro = true;
        for (Object[] l : linhas) {
            int tipo = (Integer) l[0];
            String t = (String) l[1];
            if (tipo == 0) {
                if (!primeiro) y += ESPACO_BUILD;
                if (y + LH_T > ly - 4 && y < ly + lh + 4) {
                    Draw.round(lx - 6, y, lw + 12, 24, 6, primeiro ? 0x33FFC53D : 0x22FFFFFF);
                    UFont.SEMIBOLD.draw(t, lx + 4, y + 4, FONTE_T, primeiro ? 0xFFFFD36B : 0xFFFFE7B0);
                    if (primeiro) {
                        float bw = UFont.MEDIUM.width("ATUAL", 8) + 12, bx = lx + 12 + UFont.SEMIBOLD.width(t, FONTE_T);
                        Draw.round(bx, y + 6, bw, 13, 6, 0xFFE0AB2F);
                        UFont.MEDIUM.center("ATUAL", bx + bw / 2f, y + 8.5f, 8, 0xFF1A1408);
                    }
                }
                y += LH_T;
                primeiro = false;
            } else {
                if (y + LH > ly - 4 && y < ly + lh + 4) {
                    if (tipo == 1) UFont.SEMIBOLD.draw("•", lx + 4, y, FONTE, 0xFFFFC53D);
                    UFont.REGULAR.draw(t, lx + 18, y, FONTE, Theme.TEXT);
                }
                y += LH;
            }
        }
        endScissor();

        // barra de rolagem
        if (scrollMax > 0) {
            float bh = Math.max(30, lh * lh / (lh + scrollMax)), by = ly + (lh - bh) * (scroll / scrollMax);
            Draw.round(px + pw - 12, by, 4, bh, 2, 0x88FFD36B);
        }
        if (linhas.isEmpty()) UFont.REGULAR.center("Nenhuma nota encontrada.", px + pw / 2f, ly + 20, 10, Theme.MUTED);
    }

    @Override
    protected void scroll(float x, float y, int dir) {
        alvo -= dir * 40;
    }

    @Override
    protected void click(float x, float y, int button) {
        if (button != 0) return;
        float pw = painelW(), px = (vw - pw) / 2f;
        if (in(x, y, px + pw - 40, 48, 24, 24) || !in(x, y, px, 30, pw, vh - 60)) {
            clickSound();
            mc.displayGuiScreen(parent);
        }
    }

    @Override
    protected void key(char c, int code) {
        if (code == Keyboard.KEY_ESCAPE) mc.displayGuiScreen(parent);
        else if (code == Keyboard.KEY_DOWN) alvo += 40;
        else if (code == Keyboard.KEY_UP) alvo -= 40;
    }
}
