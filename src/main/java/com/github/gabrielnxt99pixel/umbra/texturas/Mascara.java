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
 * Frente, verso e bordas seguem a textura pixel a pixel, em qualquer resolucao (sem reduzir: reduzir deixava as
 * bordas das texturas HD tortas). Pixels vizinhos na mesma linha/coluna viram uma faixa so, para ficar leve.
 * Lida uma vez por variante e guardada.
 */
final class Mascara {

    /** sem limite: a borda segue cada pixel da textura, em qualquer resolucao (igual ao Minecraft) */
    static final int MAX = 1 << 16;

    final int colunas, linhas, larg, alt, celula;
    private final boolean[] cheio;
    /** texel opaco que representa cada celula em cada lado (0 cima, 1 baixo, 2 esquerda, 3 direita): x + y * larg */
    private final int[] texel;

    private static final Map<String, Mascara> CACHE = new HashMap<String, Mascara>();

    private Mascara(int colunas, int linhas, int larg, int alt, int celula, boolean[] cheio, int[] texel) {
        this.texel = texel;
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

    /** texel opaco mais perto do lado indicado dentro da celula (para a borda nunca pegar cor transparente) */
    int texel(int col, int lin, int lado) {
        return texel[(lin * colunas + col) * 4 + lado];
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
        int[] tx = new int[cols * lins * 4];
        for (int ly = 0; ly < lins; ly++) {
            for (int cx = 0; cx < cols; cx++) {
                int x0 = cx * cel, y0 = ly * cel, x1 = Math.min(w, x0 + cel), y1 = Math.min(h, y0 + cel);
                int i = (ly * cols + cx) * 4;
                tx[i] = tx[i + 1] = tx[i + 2] = tx[i + 3] = -1;
                if (!cheio[ly * cols + cx]) continue;
                int mx = (x0 + x1) / 2, my = (y0 + y1) / 2;
                // cima: primeira linha (de cima para baixo) com texel opaco, o mais perto do meio
                outer0:
                for (int y = y0; y < y1; y++) for (int d = 0; d < x1 - x0; d++) {
                    int x = mx + ((d & 1) == 0 ? d / 2 : -(d / 2 + 1));
                    if (x >= x0 && x < x1 && (px[y * w + x] >>> 24) > 25) { tx[i] = x + y * w; break outer0; }
                }
                outer1:
                for (int y = y1 - 1; y >= y0; y--) for (int d = 0; d < x1 - x0; d++) {
                    int x = mx + ((d & 1) == 0 ? d / 2 : -(d / 2 + 1));
                    if (x >= x0 && x < x1 && (px[y * w + x] >>> 24) > 25) { tx[i + 1] = x + y * w; break outer1; }
                }
                outer2:
                for (int x = x0; x < x1; x++) for (int d = 0; d < y1 - y0; d++) {
                    int y = my + ((d & 1) == 0 ? d / 2 : -(d / 2 + 1));
                    if (y >= y0 && y < y1 && (px[y * w + x] >>> 24) > 25) { tx[i + 2] = x + y * w; break outer2; }
                }
                outer3:
                for (int x = x1 - 1; x >= x0; x--) for (int d = 0; d < y1 - y0; d++) {
                    int y = my + ((d & 1) == 0 ? d / 2 : -(d / 2 + 1));
                    if (y >= y0 && y < y1 && (px[y * w + x] >>> 24) > 25) { tx[i + 3] = x + y * w; break outer3; }
                }
            }
        }
        return new Mascara(cols, lins, w, h, cel, cheio, tx);
    }
}
