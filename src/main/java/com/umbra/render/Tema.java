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

    public static final String[] NOMES = {"Dourado", "Roxo", "Vermelho", "Azul", "Verde", "Rosa"};
    /** matiz alvo de cada tema (graus); o dourado original fica perto de 42 */
    private static final float[] MATIZ = {-1, 272, 356, 212, 140, 325};
    public static final int[] AMOSTRA = {0xFFE0AB2F, 0xFF9B4DFF, 0xFFE8323C, 0xFF2F86FF, 0xFF2FC25A, 0xFFF04DB0};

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
            Files.write(arquivo().toPath(), String.valueOf(i).getBytes(Charset.forName("UTF-8")));
        } catch (Throwable ignored) {
        }
    }

    /** cor com o tema aplicado (so mexe em cores douradas/amareladas com saturacao) */
    public static int cor(int argb) {
        if (!lido) carregar();
        if (atual == 0 || (argb >>> 24) == 0xFE) return argb; // alfa 0xFE = cor que nao muda com o tema (ex.: raridade)
        Integer c = CACHE.get(argb);
        if (c != null) return c;
        int r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255;
        float[] hsb = java.awt.Color.RGBtoHSB(r, g, b, null);
        float h = hsb[0] * 360f;
        int out = argb;
        if (hsb[1] > 0.18f && hsb[2] > 0.08f && h >= 18f && h <= 62f) {
            float novo = (MATIZ[atual] + (h - 42f) + 360f) % 360f;
            int rgb = java.awt.Color.HSBtoRGB(novo / 360f, Math.min(1f, hsb[1] * (atual == 3 ? 1.0f : 0.95f)), hsb[2]);
            out = (argb & 0xFF000000) | (rgb & 0xFFFFFF);
        }
        if (CACHE.size() > 4096) CACHE.clear();
        CACHE.put(argb, out);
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
                int i = Integer.parseInt(new String(Files.readAllBytes(f.toPath()), Charset.forName("UTF-8")).trim());
                if (i >= 0 && i < NOMES.length) atual = i;
            }
        } catch (Throwable ignored) {
        }
    }
}
