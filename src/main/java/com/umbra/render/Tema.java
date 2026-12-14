package com.umbra.render;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

/**
 * Temas do client: troca o dourado de todos os menus por outra cor.
 * Funciona trocando o tom (matiz) das cores douradas na hora de desenhar (Draw.color e degrades).
 */
public final class Tema {

    // nome, matiz alvo (graus; -1 = sem mudar), multiplicador de saturacao, multiplicador de brilho
    // matiz -2 = arco-iris (muda com o tempo)
    private static final Object[][] TEMAS = {
            {"Dourado", -1f, 1f, 1f}, {"Amarelo", 54f, 1f, 1.05f}, {"Laranja", 26f, 1f, 1f}, {"Bronze", 24f, .7f, .85f},
            {"Vermelho", 356f, 1f, 1f}, {"Carmesim", 343f, .95f, .85f}, {"Rosa", 325f, .85f, 1.05f}, {"Chiclete", 312f, .6f, 1.1f},
            {"Magenta", 298f, 1f, 1f}, {"Roxo", 272f, 1f, 1f}, {"Violeta", 255f, .8f, 1.05f}, {"Índigo", 236f, 1f, .95f},
            {"Azul", 212f, 1f, 1f}, {"Celeste", 198f, .75f, 1.1f}, {"Ciano", 184f, 1f, 1f}, {"Turquesa", 168f, 1f, .95f},
            {"Menta", 152f, .6f, 1.1f}, {"Verde", 136f, 1f, 1f}, {"Esmeralda", 145f, 1f, .8f}, {"Lima", 92f, 1f, 1.05f},
            {"Oliva", 70f, .7f, .8f}, {"Prata", 0f, 0f, 1.05f}, {"Grafite", 0f, 0f, .7f}, {"Arco-íris", -2f, 1f, 1f},
    };
    public static final String[] NOMES = new String[TEMAS.length];
    public static final int[] AMOSTRA = new int[TEMAS.length];

    static {
        for (int i = 0; i < TEMAS.length; i++) {
            NOMES[i] = (String) TEMAS[i][0];
            float h = (Float) TEMAS[i][1], sm = (Float) TEMAS[i][2], vm = (Float) TEMAS[i][3];
            if (h == -1f) AMOSTRA[i] = 0xFFE0AB2F;
            else if (h == -2f) AMOSTRA[i] = 0xFFFF4FD8;
            else AMOSTRA[i] = 0xFF000000 | java.awt.Color.HSBtoRGB(h / 360f, Math.min(1f, .78f * sm), Math.min(1f, .88f * vm)) & 0xFFFFFF;
        }
    }

    private static int atual;
    private static boolean lido;
    private static final Map<Integer, Integer> CACHE = new HashMap<Integer, Integer>();

    private Tema() {}

    public static int atual() {
        if (!lido) carregar();
        return atual;
    }

    public static void escolher(int i) {
        if (i < 0 || i >= NOMES.length) return;
        atual = i;
        lido = true;
        CACHE.clear();
        try {
            Files.write(arquivo().toPath(), NOMES[i].getBytes(Charset.forName("UTF-8")));
        } catch (Throwable ignored) {
        }
    }

    /** cor com o tema aplicado (so mexe em cores douradas/amareladas com saturacao) */
    public static int cor(int argb) {
        if (!lido) carregar();
        if (atual == 0 || (argb >>> 24) == 0xFE) return argb; // alfa 0xFE = cor que nao muda com o tema (ex.: raridade)
        float alvo = (Float) TEMAS[atual][1];
        boolean arco = alvo == -2f;
        if (!arco) {
            Integer c = CACHE.get(argb);
            if (c != null) return c;
        }
        int r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255;
        float[] hsb = java.awt.Color.RGBtoHSB(r, g, b, null);
        float h = hsb[0] * 360f;
        int out = argb;
        if (hsb[1] > 0.18f && hsb[2] > 0.08f && h >= 18f && h <= 62f) {
            if (arco) alvo = (System.currentTimeMillis() % 6000L) / 6000f * 360f;
            float sm = (Float) TEMAS[atual][2], vm = (Float) TEMAS[atual][3];
            float novo = (alvo + (h - 42f) + 720f) % 360f;
            int rgb = java.awt.Color.HSBtoRGB(novo / 360f, Math.min(1f, hsb[1] * sm), Math.min(1f, hsb[2] * vm));
            out = (argb & 0xFF000000) | (rgb & 0xFFFFFF);
        }
        if (!arco) {
            if (CACHE.size() > 4096) CACHE.clear();
            CACHE.put(argb, out);
        }
        return out;
    }

    private static File arquivo() {
        return new File(com.umbra.Umbra.configDir(), "tema.txt");
    }

    private static void carregar() {
        lido = true;
        try {
            File f = arquivo();
            if (f.isFile()) {
                String t = new String(Files.readAllBytes(f.toPath()), Charset.forName("UTF-8")).trim();
                for (int i = 0; i < NOMES.length; i++) if (NOMES[i].equalsIgnoreCase(t)) { atual = i; return; }
                // formato antigo (numero da lista de 6 temas)
                String[] antigos = {"Dourado", "Roxo", "Vermelho", "Azul", "Verde", "Rosa"};
                int n = Integer.parseInt(t);
                if (n >= 0 && n < antigos.length) for (int i = 0; i < NOMES.length; i++) if (NOMES[i].equals(antigos[n])) atual = i;
            }
        } catch (Throwable ignored) {
        }
    }
}
