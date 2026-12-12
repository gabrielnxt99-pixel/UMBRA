package com.github.gabrielnxt99pixel.umbra.texturas;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Formato (partes opacas) de uma textura de item, usado para montar as bordas 3D do item na mao.
 * A frente e o verso usam a textura inteira, em qualquer resolucao. Para as bordas, a imagem e lida em blocos de no
 * maximo 64x64 celulas: uma textura 512x512 nao vira milhares de quadradinhos (seria pesado em PC fraco).
 * Lida uma vez por variante e guardada.
 */
final class Mascara {

    static final int MAX = 64;

    final int colunas, linhas, larg, alt, celula;
    private final boolean[] cheio;

    private static final Map<String, Mascara> CACHE = new HashMap<String, Mascara>();

    private Mascara(int colunas, int linhas, int larg, int alt, int celula, boolean[] cheio) {
        this.colunas = colunas;
        this.linhas = linhas;
        this.larg = larg;
        this.alt = alt;
        this.celula = celula;
        this.cheio = cheio;
    }

    boolean cheio(int col, int lin) {
        return col >= 0 && lin >= 0 && col < colunas && lin < linhas && cheio[lin * colunas + col];
    }

    /** fracao (0..1) da largura onde comeca a coluna */
    float fx(int col) {
        return Math.min(col * celula, larg) / (float) larg;
    }

    float fy(int lin) {
        return Math.min(lin * celula, alt) / (float) alt;
    }

    static synchronized void limpar() {
        CACHE.clear();
    }

    /** null se nao der para ler (o item fica so com frente e verso) */
    static synchronized Mascara ler(String arquivo, int categoria) {
        String chave = categoria + "/" + arquivo;
        if (CACHE.containsKey(chave)) return CACHE.get(chave);
        Mascara m = null;
        try {
            ResourceLocation rl = new ResourceLocation("umbra", "textures/texturas/" + UmbraTexturas.PASTA[categoria] + "/" + arquivo + ".png");
            InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(rl).getInputStream();
            BufferedImage img;
            try {
                img = ImageIO.read(in);
            } finally {
                in.close();
            }
            if (img != null) m = de(img);
        } catch (Throwable t) {
            System.out.println("[UMBRA] Textures: nao consegui ler " + arquivo + ": " + t);
        }
        CACHE.put(chave, m);
        return m;
    }

    static Mascara de(BufferedImage img) {
        int w = img.getWidth(), h = img.getHeight();
        if (h > w && h % w == 0) h = w; // textura animada: so o primeiro quadro
        int cel = Math.max(1, (Math.max(w, h) + MAX - 1) / MAX);
        int cols = (w + cel - 1) / cel, lins = (h + cel - 1) / cel;
        int[] px = img.getRGB(0, 0, w, h, null, 0, w);
        boolean[] cheio = new boolean[cols * lins];
        for (int ly = 0; ly < lins; ly++) {
            for (int cx = 0; cx < cols; cx++) {
                int opacos = 0, total = 0;
                int x1 = Math.min(w, (cx + 1) * cel), y1 = Math.min(h, (ly + 1) * cel);
                for (int y = ly * cel; y < y1; y++) {
                    for (int x = cx * cel; x < x1; x++) {
                        total++;
                        if ((px[y * w + x] >>> 24) > 25) opacos++;
                    }
                }
                cheio[ly * cols + cx] = opacos * 2 >= total && opacos > 0;
            }
        }
        return new Mascara(cols, lins, w, h, cel, cheio);
    }
}
