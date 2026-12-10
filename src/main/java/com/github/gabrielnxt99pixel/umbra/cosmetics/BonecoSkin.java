package com.github.gabrielnxt99pixel.umbra.cosmetics;

import com.umbra.cosmetics.SkinManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Boneco 3D de uma skin (igual aos sites de skin): cabeca, corpo, bracos e pernas com a segunda camada e a capa.
 * Nao depende de mundo aberto: funciona no menu, nas telas do UMBRA e dentro do jogo.
 * A conta 3D e feita aqui (giro + inclinacao) e cada face vira um quadrado 2D desenhado de tras para frente,
 * entao nao mexe no depth buffer da tela.
 */
public final class BonecoSkin {

    private BonecoSkin() {}

    /** Pose: angulos em graus dos bracos e pernas (positivo = para frente). */
    public static final class Pose {
        float bracoDir, bracoEsq, pernaDir, pernaEsq, abre = 4f;

        public static Pose parado() {
            Pose p = new Pose();
            p.bracoDir = 12f; p.bracoEsq = -12f; p.pernaDir = -9f; p.pernaEsq = 9f;
            return p;
        }

        /** Andando: fase em radianos (o tempo passa a fase). */
        public static Pose andando(double fase) {
            Pose p = new Pose();
            float s = (float) Math.sin(fase);
            p.bracoDir = 32f * s; p.bracoEsq = -32f * s; p.pernaDir = -30f * s; p.pernaEsq = 30f * s;
            p.abre = 3f;
            return p;
        }
    }

    // ---- uma face pronta para desenhar
    private static final class Face {
        final float[] x = new float[4], y = new float[4], u = new float[4], v = new float[4];
        float luz;
        int textura; // 0 = skin, 1 = capa
    }

    private static final class Parte {
        final List<Face> faces = new ArrayList<Face>();
        float fundo; // profundidade do centro (maior = mais perto)
    }

    // ---- matriz da camera (giro em Y, depois inclinacao em X)
    private static float cg, sg, ci, si;

    /**
     * Desenha o boneco.
     * @param cx     centro na tela
     * @param pe     y do pe (sem inclinacao)
     * @param altura altura do boneco na tela
     * @param giro   graus em volta do eixo vertical (0 = de frente, 180 = de costas)
     * @param incl   graus olhando de cima (+) ou de baixo (-)
     */
    public static void desenhar(ResourceLocation skin, boolean fino, ResourceLocation capa,
                                float cx, float pe, float altura, float giro, float incl, Pose pose) {
        desenhar(skin, fino, capa, cx, pe, altura, giro, incl, pose, 0xFFFFFF, 1f);
    }

    /** Fantasmas do passado nos cartoes e no menu: copias translucidas da skin em volta (atras = as que ficam atras do boneco). */
    public static void fantasmas(ResourceLocation skin, boolean fino, float cx, float pe, float altura, float giro, float incl, float t, boolean atras) {
        float s = altura / 32f;
        float cg2 = (float) Math.cos(Math.toRadians(giro)), sg2 = (float) Math.sin(Math.toRadians(giro));
        float si2 = (float) Math.sin(Math.toRadians(incl));
        for (int k = 0; k < 3; k++) {
            float[] f = AurasEpicas.Ecos.fantasma(k, t);
            if (f[2] < 0.02f) continue;
            float x = f[0] * 16f, z = -f[1] * 16f;
            float x2 = x * cg2 + z * sg2, z2 = -x * sg2 + z * cg2;
            if ((z2 < 0) != atras) continue;
            float fase = t * 5.5f - f[3] * 5.5f;
            desenhar(skin, fino, null, cx + x2 * s, pe + z2 * si2 * s, altura, giro, incl,
                    Pose.andando(fase * 0.35f), 0x9AD8FF, f[2]);
        }
    }

    public static void desenhar(ResourceLocation skin, boolean fino, ResourceLocation capa,
                                float cx, float pe, float altura, float giro, float incl, Pose pose, int tint, float alfa) {
        if (skin == null) return;
        if (pose == null) pose = Pose.parado();
        float s = altura / 32f;
        double g = Math.toRadians(giro), i = Math.toRadians(incl);
        cg = (float) Math.cos(g); sg = (float) Math.sin(g);
        ci = (float) Math.cos(i); si = (float) Math.sin(i);

        List<Parte> partes = new ArrayList<Parte>();
        float b = fino ? 3f : 4f;

        // cabeca (8x8x8) + chapeu
        partes.add(caixa(0, 0, 8, 8, 8, -4, 24, -4, 0, 0, 0, 0, 0, 0f, 0));
        partes.add(caixa(32, 0, 8, 8, 8, -4, 24, -4, 0.5f, 0, 0, 0, 0, 0f, 0));
        // corpo + jaqueta
        partes.add(caixa(16, 16, 8, 12, 4, -4, 12, -2, 0, 0, 0, 0, 0, 0f, 0));
        partes.add(caixa(16, 32, 8, 12, 4, -4, 12, -2, 0.25f, 0, 0, 0, 0, 0f, 0));
        // braco direito (lado esquerdo da tela) + manga
        float ombroDir = -4f - b / 2f, ombroEsq = 4f + b / 2f;
        partes.add(caixa(40, 16, b, 12, 4, -4 - b, 12, -2, 0, ombroDir, 22, pose.bracoDir, -pose.abre, 0f, 0));
        partes.add(caixa(40, 32, b, 12, 4, -4 - b, 12, -2, 0.25f, ombroDir, 22, pose.bracoDir, -pose.abre, 0f, 0));
        // braco esquerdo + manga
        partes.add(caixa(32, 48, b, 12, 4, 4, 12, -2, 0, ombroEsq, 22, pose.bracoEsq, pose.abre, 0f, 0));
        partes.add(caixa(48, 48, b, 12, 4, 4, 12, -2, 0.25f, ombroEsq, 22, pose.bracoEsq, pose.abre, 0f, 0));
        // perna direita + calca
        partes.add(caixa(0, 16, 4, 12, 4, -4, 0, -2, 0, -2, 12, pose.pernaDir, 0, 0f, 0));
        partes.add(caixa(0, 32, 4, 12, 4, -4, 0, -2, 0.25f, -2, 12, pose.pernaDir, 0, 0f, 0));
        // perna esquerda + calca
        partes.add(caixa(16, 48, 4, 12, 4, 0, 0, -2, 0, 2, 12, pose.pernaEsq, 0, 0f, 0));
        partes.add(caixa(0, 48, 4, 12, 4, 0, 0, -2, 0.25f, 2, 12, pose.pernaEsq, 0, 0f, 0));
        // capa: pendurada nas costas, um pouco aberta para tras
        if (capa != null) partes.add(caixa(0, 0, 10, 16, 1, -5, 8, -3, 0, 0, 24, -10f, 0, 180f, 1));

        // camada de cima logo depois da de baixo, e de tras para frente
        for (int k = 0; k < partes.size(); k++) partes.get(k).fundo += (k % 2) * 0.001f;
        Collections.sort(partes, new Comparator<Parte>() {
            @Override public int compare(Parte a, Parte c) { return Float.compare(a.fundo, c.fundo); }
        });

        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.05f);
        GlStateManager.color(1f, 1f, 1f, 1f);
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        int atual = -1;
        float baseY = pe - 16f * s;
        for (Parte p : partes) {
            for (Face f : p.faces) {
                if (f.textura != atual) {
                    if (atual != -1) t.draw();
                    atual = f.textura;
                    Minecraft.getMinecraft().getTextureManager().bindTexture(atual == 0 ? skin : capa);
                    wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
                }
                for (int q = 0; q < 4; q++) {
                    wr.pos(cx + f.x[q] * s, baseY - f.y[q] * s, 0).tex(f.u[q], f.v[q])
                            .color(f.luz * ((tint >> 16) & 255) / 255f, f.luz * ((tint >> 8) & 255) / 255f, f.luz * (tint & 255) / 255f, alfa).endVertex();
                }
            }
        }
        if (atual != -1) t.draw();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1f);
        com.umbra.render.Draw.begin();
    }

    /**
     * Uma caixa do modelo com a textura no formato do Minecraft.
     * (u, v) canto da textura; w,h,d tamanho; (x0,y0,z0) canto de baixo/tras/direita; cresce = camada de cima;
     * (px,py) ponto onde gira; anguloX = para frente/tras; anguloZ = abrir para o lado; virar = giro em Y da peca.
     */
    private static Parte caixa(float u, float v, float w, float h, float d, float x0, float y0, float z0, float cresce,
                               float px, float py, float anguloX, float anguloZ, float virar, int tex) {
        float tw = 64f, th = tex == 1 ? 32f : 64f;
        float x1 = x0 + w, y1 = y0 + h, z1 = z0 + d;
        float ax = x0 - cresce, bx = x1 + cresce, ay = y0 - cresce, by = y1 + cresce, az = z0 - cresce, bz = z1 + cresce;
        float cxz = (x0 + x1) / 2f, czz = (z0 + z1) / 2f;
        Parte parte = new Parte();
        // centro da peca (para ordenar)
        float[] c = mover(cxz, (y0 + y1) / 2f, czz, px, py, anguloX, anguloZ, virar, cxz, czz);
        parte.fundo = c[2];

        // frente (z+): textura (u+d, v+d), w x h; esquerda->direita da tela = x crescente
        face(parte, tex, tw, th, u + d, v + d, w, h,
                new float[][]{{ax, by, bz}, {bx, by, bz}, {bx, ay, bz}, {ax, ay, bz}}, 0, 0, 1,
                px, py, anguloX, anguloZ, virar, cxz, czz);
        // costas (z-): textura (u+2d+w, v+d), da esquerda da textura = x maior
        face(parte, tex, tw, th, u + d + w + d, v + d, w, h,
                new float[][]{{bx, by, az}, {ax, by, az}, {ax, ay, az}, {bx, ay, az}}, 0, 0, -1,
                px, py, anguloX, anguloZ, virar, cxz, czz);
        // lado direito do boneco (x-): textura (u, v+d), d x h; de tras (z-) para frente (z+)
        face(parte, tex, tw, th, u, v + d, d, h,
                new float[][]{{ax, by, az}, {ax, by, bz}, {ax, ay, bz}, {ax, ay, az}}, -1, 0, 0,
                px, py, anguloX, anguloZ, virar, cxz, czz);
        // lado esquerdo (x+): textura (u+d+w, v+d); da frente para tras
        face(parte, tex, tw, th, u + d + w, v + d, d, h,
                new float[][]{{bx, by, bz}, {bx, by, az}, {bx, ay, az}, {bx, ay, bz}}, 1, 0, 0,
                px, py, anguloX, anguloZ, virar, cxz, czz);
        // topo (y+): textura (u+d, v), w x d; linha de baixo da textura encosta na frente
        face(parte, tex, tw, th, u + d, v, w, d,
                new float[][]{{ax, by, az}, {bx, by, az}, {bx, by, bz}, {ax, by, bz}}, 0, 1, 0,
                px, py, anguloX, anguloZ, virar, cxz, czz);
        // embaixo (y-): textura (u+d+w, v)
        face(parte, tex, tw, th, u + d + w, v, w, d,
                new float[][]{{ax, ay, bz}, {bx, ay, bz}, {bx, ay, az}, {ax, ay, az}}, 0, -1, 0,
                px, py, anguloX, anguloZ, virar, cxz, czz);
        return parte;
    }

    /** cantos na ordem: cima-esquerda, cima-direita, baixo-direita, baixo-esquerda da regiao da textura */
    private static void face(Parte parte, int tex, float tw, float th, float fu, float fv, float fw, float fh,
                             float[][] cantos, float nx, float ny, float nz,
                             float px, float py, float anguloX, float anguloZ, float virar, float cx, float cz) {
        // normal depois de todos os giros (so a rotacao, sem posicao)
        float[] n0 = mover(0, 0, 0, px, py, anguloX, anguloZ, virar, cx, cz);
        float[] n1 = mover(nx, ny, nz, px, py, anguloX, anguloZ, virar, cx, cz);
        float nxz = n1[0] - n0[0], nyz = n1[1] - n0[1], nzz = n1[2] - n0[2];
        if (nzz <= 0.0001f) return; // virada para tras: nao aparece
        Face f = new Face();
        f.textura = tex;
        float[] uu = {fu, fu + fw, fu + fw, fu};
        float[] vv = {fv, fv, fv + fh, fv + fh};
        for (int q = 0; q < 4; q++) {
            float[] p = mover(cantos[q][0], cantos[q][1], cantos[q][2], px, py, anguloX, anguloZ, virar, cx, cz);
            f.x[q] = p[0];
            f.y[q] = p[1];
            f.u[q] = uu[q] / tw;
            f.v[q] = vv[q] / th;
        }
        // luz vindo de cima e da frente
        float lx = -0.25f, ly = 0.55f, lz = 0.8f, ln = (float) Math.sqrt(lx * lx + ly * ly + lz * lz);
        float dot = (nxz * lx + nyz * ly + nzz * lz) / ln;
        f.luz = 0.58f + 0.42f * Math.max(0f, dot);
        parte.faces.add(f);
    }

    /** ponto do modelo -> ponto da camera (x para a direita, y para cima, z para quem olha), centro em y = 16 */
    private static float[] mover(float x, float y, float z, float px, float py, float anguloX, float anguloZ,
                                 float virar, float cx, float cz) {
        // giro da propria peca em Y (capa vira de costas)
        if (virar != 0f) {
            double r = Math.toRadians(virar);
            float c = (float) Math.cos(r), sn = (float) Math.sin(r);
            float dx = x - cx, dz = z - cz;
            x = cx + dx * c + dz * sn;
            z = cz - dx * sn + dz * c;
        }
        // braco/perna: abre para o lado (Z) e balanca (X) em volta do ombro/quadril
        if (anguloZ != 0f) {
            double r = Math.toRadians(anguloZ);
            float c = (float) Math.cos(r), sn = (float) Math.sin(r);
            float dx = x - px, dy = y - py;
            x = px + dx * c - dy * sn;
            y = py + dx * sn + dy * c;
        }
        if (anguloX != 0f) {
            double r = Math.toRadians(anguloX);
            float c = (float) Math.cos(r), sn = (float) Math.sin(r);
            float dy = y - py, dz = z;
            y = py + dy * c + dz * sn;
            z = -dy * sn + dz * c;
        }
        // camera: giro em Y e inclinacao em X, em volta do meio do boneco
        float yy = y - 16f;
        float x2 = x * cg + z * sg;
        float z2 = -x * sg + z * cg;
        float y3 = yy * ci - z2 * si;
        float z3 = yy * si + z2 * ci;
        return new float[]{x2, y3, z3};
    }

    // ------------------------------------------------------------------ skin normal da conta (menu)

    private static ResourceLocation contaTex;
    private static boolean contaFina;
    private static volatile BufferedImage contaPronta;
    private static volatile boolean contaPedida;

    /** Skin normal da sua conta, baixada uma vez (para mostrar no menu, fora de um mundo). Null enquanto baixa. */
    public static ResourceLocation skinDaConta() {
        BufferedImage img = contaPronta;
        if (img != null && contaTex == null) {
            contaFina = fina(img);
            contaTex = Minecraft.getMinecraft().getTextureManager()
                    .getDynamicTextureLocation("umbra_skin_conta", new DynamicTexture(img));
            contaPronta = null;
        }
        if (contaTex == null && !contaPedida) {
            contaPedida = true;
            final String nome = Minecraft.getMinecraft().getSession().getUsername();
            Thread th = new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        HttpURLConnection c = (HttpURLConnection) new URL("https://mc-heads.net/skin/" + nome).openConnection();
                        c.setConnectTimeout(8000);
                        c.setReadTimeout(8000);
                        c.setRequestProperty("User-Agent", "UMBRA-Client");
                        try (InputStream in = c.getInputStream()) {
                            contaPronta = SkinManager.normalize(ImageIO.read(in));
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }, "UMBRA skin da conta");
            th.setDaemon(true);
            th.start();
        }
        return contaTex;
    }

    public static boolean contaFina() {
        return contaFina;
    }

    /** bracos finos: a coluna 54-55 do braco direito e transparente */
    private static boolean fina(BufferedImage img) {
        if (img == null || img.getWidth() < 64 || img.getHeight() < 64) return false;
        for (int x = 54; x < 56; x++)
            for (int y = 20; y < 32; y++)
                if ((img.getRGB(x, y) >>> 24) != 0) return false;
        return true;
    }
}
