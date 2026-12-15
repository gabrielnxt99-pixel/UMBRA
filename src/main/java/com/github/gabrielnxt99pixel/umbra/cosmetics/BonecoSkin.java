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

        /** Acenando com a mao direita de vez em quando (t em segundos); o resto do tempo fica parado respirando. */
        public static Pose acenando(Pose p, double t) {
            double ciclo = t % 7.0;
            float resp = (float) Math.sin(t * 1.6) * 3f;
            p.bracoEsq = -10f - resp; p.pernaDir = -6f; p.pernaEsq = 6f; p.abre = 4f;
            if (ciclo < 2.2) {
                double sobe = Math.min(1.0, Math.min(ciclo / 0.35, (2.2 - ciclo) / 0.35));
                p.bracoDir = (float) (10f + (160f - 10f) * sobe + Math.sin(ciclo * 14.0) * 14f * sobe);
                p.abre = (float) (4f + 18f * sobe);
            } else {
                p.bracoDir = 10f + resp;
            }
            return p;
        }

        /** Andando: fase em radianos (o tempo passa a fase). */
        public static Pose andando(double fase) {
            return andando(new Pose(), fase);
        }

        /** mesma coisa, reaproveitando uma Pose (sem criar objeto por frame) */
        public static Pose andando(Pose p, double fase) {
            float s = (float) Math.sin(fase);
            p.bracoDir = 32f * s; p.bracoEsq = -32f * s; p.pernaDir = -30f * s; p.pernaEsq = 30f * s;
            p.abre = 3f;
            return p;
        }
    }

    /** pecas da armadura (bits) para desenharComArmadura */
    public static final int CAPACETE = 1, PEITORAL = 2, CALCA = 4, BOTAS = 8, CONJUNTO = 15;

    // ---- uma face pronta para desenhar
    private static final class Face {
        final float[] x = new float[4], y = new float[4], u = new float[4], v = new float[4];
        float luz;
        int textura; // 0 = skin, 1 = capa, 2 = armadura camada 1, 3 = armadura camada 2
    }

    private static final class Parte {
        final Face[] faces = new Face[6];
        int n;
        float fundo; // profundidade do centro (maior = mais perto)
        Parte() {
            for (int i = 0; i < faces.length; i++) faces[i] = new Face();
        }
    }

    // ---- tudo reaproveitado a cada desenho: nada e criado por frame
    private static final int MAX_PARTES = 40;
    private static final Parte[] POOL = new Parte[MAX_PARTES];
    private static final Parte[] ORDEM = new Parte[MAX_PARTES];
    private static int usadas;
    private static final ResourceLocation[] TEX = new ResourceLocation[4];
    private static final float[] P = new float[3]; // saida do mover()
    private static final Pose PARADO = Pose.parado(), FANTASMA = new Pose();

    static {
        for (int i = 0; i < MAX_PARTES; i++) POOL[i] = new Parte();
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
                    Pose.andando(FANTASMA, fase * 0.35f), 0x9AD8FF, f[2]);
        }
    }

    public static void desenhar(ResourceLocation skin, boolean fino, ResourceLocation capa,
                                float cx, float pe, float altura, float giro, float incl, Pose pose, int tint, float alfa) {
        interno(skin, fino, capa, null, null, 0, cx, pe, altura, giro, incl, pose, tint, alfa);
    }

    /**
     * Boneco vestindo armadura (aba Textures). camada1 = capacete/peitoral/botas, camada2 = calca (formato 64x32 do
     * Minecraft, qualquer resolucao). pecas = CAPACETE | PEITORAL | CALCA | BOTAS.
     */
    public static void desenharComArmadura(ResourceLocation skin, boolean fino, ResourceLocation camada1, ResourceLocation camada2, int pecas,
                                           float cx, float pe, float altura, float giro, float incl, Pose pose) {
        interno(skin, fino, null, camada1, camada2, pecas, cx, pe, altura, giro, incl, pose, 0xFFFFFF, 1f);
    }

    private static void interno(ResourceLocation skin, boolean fino, ResourceLocation capa, ResourceLocation arm1, ResourceLocation arm2,
                                int pecas, float cx, float pe, float altura, float giro, float incl, Pose pose, int tint, float alfa) {
        if (skin == null) return;
        if (pose == null) pose = PARADO;
        float s = altura / 32f;
        double g = Math.toRadians(giro), i = Math.toRadians(incl);
        cg = (float) Math.cos(g); sg = (float) Math.sin(g);
        ci = (float) Math.cos(i); si = (float) Math.sin(i);
        TEX[0] = skin; TEX[1] = capa; TEX[2] = arm1; TEX[3] = arm2;
        usadas = 0;

        float b = fino ? 3f : 4f;
        // camada de cima logo depois da de baixo (vies 0.001)
        // cabeca (8x8x8) + chapeu
        caixa(0, 0, 8, 8, 8, -4, 24, -4, 0, 0, 0, 0, 0, 0f, 0, false, 0f);
        caixa(32, 0, 8, 8, 8, -4, 24, -4, 0.5f, 0, 0, 0, 0, 0f, 0, false, 0.001f);
        // corpo + jaqueta
        caixa(16, 16, 8, 12, 4, -4, 12, -2, 0, 0, 0, 0, 0, 0f, 0, false, 0f);
        caixa(16, 32, 8, 12, 4, -4, 12, -2, 0.25f, 0, 0, 0, 0, 0f, 0, false, 0.001f);
        // braco direito (lado esquerdo da tela) + manga
        float ombroDir = -4f - b / 2f, ombroEsq = 4f + b / 2f;
        caixa(40, 16, b, 12, 4, -4 - b, 12, -2, 0, ombroDir, 22, pose.bracoDir, -pose.abre, 0f, 0, false, 0f);
        caixa(40, 32, b, 12, 4, -4 - b, 12, -2, 0.25f, ombroDir, 22, pose.bracoDir, -pose.abre, 0f, 0, false, 0.001f);
        // braco esquerdo + manga
        caixa(32, 48, b, 12, 4, 4, 12, -2, 0, ombroEsq, 22, pose.bracoEsq, pose.abre, 0f, 0, false, 0f);
        caixa(48, 48, b, 12, 4, 4, 12, -2, 0.25f, ombroEsq, 22, pose.bracoEsq, pose.abre, 0f, 0, false, 0.001f);
        // perna direita + calca
        caixa(0, 16, 4, 12, 4, -4, 0, -2, 0, -2, 12, pose.pernaDir, 0, 0f, 0, false, 0f);
        caixa(0, 32, 4, 12, 4, -4, 0, -2, 0.25f, -2, 12, pose.pernaDir, 0, 0f, 0, false, 0.001f);
        // perna esquerda + calca
        caixa(16, 48, 4, 12, 4, 0, 0, -2, 0, 2, 12, pose.pernaEsq, 0, 0f, 0, false, 0f);
        caixa(0, 48, 4, 12, 4, 0, 0, -2, 0.25f, 2, 12, pose.pernaEsq, 0, 0f, 0, false, 0.001f);
        // capa: pendurada nas costas, um pouco aberta para tras
        if (capa != null) caixa(0, 0, 10, 16, 1, -5, 8, -3, 0, 0, 24, -10f, 0, 180f, 1, false, 0f);

        // armadura: mesmas caixas um pouco maiores (1.0 na camada 1, 0.5 na calca), lado esquerdo espelhado como no jogo
        if (arm1 != null && (pecas & CAPACETE) != 0) {
            caixa(0, 0, 8, 8, 8, -4, 24, -4, 1.0f, 0, 0, 0, 0, 0f, 2, false, 0.003f);
            caixa(32, 0, 8, 8, 8, -4, 24, -4, 1.5f, 0, 0, 0, 0, 0f, 2, false, 0.004f);
        }
        if (arm2 != null && (pecas & CALCA) != 0) {
            caixa(16, 16, 8, 12, 4, -4, 12, -2, 0.5f, 0, 0, 0, 0, 0f, 3, false, 0.002f);
            caixa(0, 16, 4, 12, 4, -4, 0, -2, 0.5f, -2, 12, pose.pernaDir, 0, 0f, 3, false, 0.002f);
            caixa(0, 16, 4, 12, 4, 0, 0, -2, 0.5f, 2, 12, pose.pernaEsq, 0, 0f, 3, true, 0.002f);
        }
        if (arm1 != null && (pecas & PEITORAL) != 0) {
            caixa(16, 16, 8, 12, 4, -4, 12, -2, 1.0f, 0, 0, 0, 0, 0f, 2, false, 0.003f);
            // braco da armadura tem sempre 4 de largura, centrado no braco da skin (fino ou normal)
            caixa(40, 16, 4, 12, 4, ombroDir - 2, 12, -2, 1.0f, ombroDir, 22, pose.bracoDir, -pose.abre, 0f, 2, false, 0.003f);
            caixa(40, 16, 4, 12, 4, ombroEsq - 2, 12, -2, 1.0f, ombroEsq, 22, pose.bracoEsq, pose.abre, 0f, 2, true, 0.003f);
        }
        if (arm1 != null && (pecas & BOTAS) != 0) {
            caixa(0, 16, 4, 12, 4, -4, 0, -2, 1.0f, -2, 12, pose.pernaDir, 0, 0f, 2, false, 0.003f);
            caixa(0, 16, 4, 12, 4, 0, 0, -2, 1.0f, 2, 12, pose.pernaEsq, 0, 0f, 2, true, 0.003f);
        }

        // de tras para frente (insercao: estavel e sem criar nada)
        for (int a = 1; a < usadas; a++) {
            Parte p = ORDEM[a];
            int j = a - 1;
            while (j >= 0 && ORDEM[j].fundo > p.fundo) { ORDEM[j + 1] = ORDEM[j]; j--; }
            ORDEM[j + 1] = p;
        }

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
        float tr = ((tint >> 16) & 255) / 255f, tg = ((tint >> 8) & 255) / 255f, tb = (tint & 255) / 255f;
        for (int k = 0; k < usadas; k++) {
            Parte p = ORDEM[k];
            for (int n = 0; n < p.n; n++) {
                Face f = p.faces[n];
                if (TEX[f.textura] == null) continue;
                if (f.textura != atual) {
                    if (atual != -1) t.draw();
                    atual = f.textura;
                    Minecraft.getMinecraft().getTextureManager().bindTexture(TEX[atual]);
                    wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
                }
                boolean arm = f.textura >= 2;
                float r = arm ? f.luz : f.luz * tr, gg = arm ? f.luz : f.luz * tg, bb = arm ? f.luz : f.luz * tb;
                for (int q = 0; q < 4; q++) {
                    wr.pos(cx + f.x[q] * s, baseY - f.y[q] * s, 0).tex(f.u[q], f.v[q]).color(r, gg, bb, alfa).endVertex();
                }
            }
        }
        if (atual != -1) t.draw();
        TEX[0] = TEX[1] = TEX[2] = TEX[3] = null;
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1f);
        com.umbra.render.Draw.begin();
    }

    /**
     * Uma caixa do modelo com a textura no formato do Minecraft.
     * (u, v) canto da textura; w,h,d tamanho; (x0,y0,z0) canto de baixo/tras/direita; cresce = camada de cima;
     * (px,py) ponto onde gira; anguloX = para frente/tras; anguloZ = abrir para o lado; virar = giro em Y da peca;
     * tex = qual textura; espelhar = lado esquerdo da armadura (igual ao jogo); vies = desempate na ordem de desenho.
     */
    private static void caixa(float u, float v, float w, float h, float d, float x0, float y0, float z0, float cresce,
                              float px, float py, float anguloX, float anguloZ, float virar, int tex, boolean espelhar, float vies) {
        if (usadas >= MAX_PARTES) return;
        Parte parte = POOL[usadas];
        ORDEM[usadas++] = parte;
        parte.n = 0;
        float tw = 64f, th = tex == 0 ? 64f : 32f;
        float x1 = x0 + w, y1 = y0 + h, z1 = z0 + d;
        float ax = x0 - cresce, bx = x1 + cresce, ay = y0 - cresce, by = y1 + cresce, az = z0 - cresce, bz = z1 + cresce;
        float cxz = (x0 + x1) / 2f, czz = (z0 + z1) / 2f;
        // centro da peca (para ordenar)
        mover(cxz, (y0 + y1) / 2f, czz, px, py, anguloX, anguloZ, virar, cxz, czz);
        parte.fundo = P[2] + vies;
        // origem depois dos giros (para as normais)
        mover(0, 0, 0, px, py, anguloX, anguloZ, virar, cxz, czz);
        float n0x = P[0], n0y = P[1], n0z = P[2];
        float ladoDir = espelhar ? u + d + w : u, ladoEsq = espelhar ? u : u + d + w;

        // frente (z+): textura (u+d, v+d), w x h; esquerda->direita da tela = x crescente
        face(parte, tex, tw, th, u + d, v + d, w, h, espelhar, ax, by, bz, bx, by, bz, bx, ay, bz, ax, ay, bz, 0, 0, 1,
                px, py, anguloX, anguloZ, virar, cxz, czz, n0x, n0y, n0z);
        // costas (z-): textura (u+2d+w, v+d), da esquerda da textura = x maior
        face(parte, tex, tw, th, u + d + w + d, v + d, w, h, espelhar, bx, by, az, ax, by, az, ax, ay, az, bx, ay, az, 0, 0, -1,
                px, py, anguloX, anguloZ, virar, cxz, czz, n0x, n0y, n0z);
        // lado direito do boneco (x-): textura (u, v+d), d x h; de tras (z-) para frente (z+)
        face(parte, tex, tw, th, ladoDir, v + d, d, h, espelhar, ax, by, az, ax, by, bz, ax, ay, bz, ax, ay, az, -1, 0, 0,
                px, py, anguloX, anguloZ, virar, cxz, czz, n0x, n0y, n0z);
        // lado esquerdo (x+): textura (u+d+w, v+d); da frente para tras
        face(parte, tex, tw, th, ladoEsq, v + d, d, h, espelhar, bx, by, bz, bx, by, az, bx, ay, az, bx, ay, bz, 1, 0, 0,
                px, py, anguloX, anguloZ, virar, cxz, czz, n0x, n0y, n0z);
        // topo (y+): textura (u+d, v), w x d; linha de baixo da textura encosta na frente
        face(parte, tex, tw, th, u + d, v, w, d, espelhar, ax, by, az, bx, by, az, bx, by, bz, ax, by, bz, 0, 1, 0,
                px, py, anguloX, anguloZ, virar, cxz, czz, n0x, n0y, n0z);
        // embaixo (y-): textura (u+d+w, v)
        face(parte, tex, tw, th, u + d + w, v, w, d, espelhar, ax, ay, bz, bx, ay, bz, bx, ay, az, ax, ay, az, 0, -1, 0,
                px, py, anguloX, anguloZ, virar, cxz, czz, n0x, n0y, n0z);
    }

    /** cantos na ordem: cima-esquerda, cima-direita, baixo-direita, baixo-esquerda da regiao da textura */
    private static void face(Parte parte, int tex, float tw, float th, float fu, float fv, float fw, float fh, boolean espelhar,
                             float c0x, float c0y, float c0z, float c1x, float c1y, float c1z,
                             float c2x, float c2y, float c2z, float c3x, float c3y, float c3z,
                             float nx, float ny, float nz,
                             float px, float py, float anguloX, float anguloZ, float virar, float cx, float cz,
                             float n0x, float n0y, float n0z) {
        // normal depois de todos os giros (so a rotacao, sem posicao)
        mover(nx, ny, nz, px, py, anguloX, anguloZ, virar, cx, cz);
        float nxz = P[0] - n0x, nyz = P[1] - n0y, nzz = P[2] - n0z;
        if (nzz <= 0.0001f) return; // virada para tras: nao aparece
        Face f = parte.faces[parte.n++];
        f.textura = tex;
        float ua = (espelhar ? fu + fw : fu) / tw, ub = (espelhar ? fu : fu + fw) / tw, va = fv / th, vb = (fv + fh) / th;
        canto(f, 0, c0x, c0y, c0z, ua, va, px, py, anguloX, anguloZ, virar, cx, cz);
        canto(f, 1, c1x, c1y, c1z, ub, va, px, py, anguloX, anguloZ, virar, cx, cz);
        canto(f, 2, c2x, c2y, c2z, ub, vb, px, py, anguloX, anguloZ, virar, cx, cz);
        canto(f, 3, c3x, c3y, c3z, ua, vb, px, py, anguloX, anguloZ, virar, cx, cz);
        // luz vindo de cima e da frente
        float lx = -0.25f, ly = 0.55f, lz = 0.8f, ln = (float) Math.sqrt(lx * lx + ly * ly + lz * lz);
        float dot = (nxz * lx + nyz * ly + nzz * lz) / ln;
        f.luz = 0.58f + 0.42f * Math.max(0f, dot);
    }

    private static void canto(Face f, int q, float x, float y, float z, float u, float v,
                              float px, float py, float anguloX, float anguloZ, float virar, float cx, float cz) {
        mover(x, y, z, px, py, anguloX, anguloZ, virar, cx, cz);
        f.x[q] = P[0];
        f.y[q] = P[1];
        f.u[q] = u;
        f.v[q] = v;
    }

    /** ponto do modelo -> ponto da camera em P (x para a direita, y para cima, z para quem olha), centro em y = 16 */
    private static void mover(float x, float y, float z, float px, float py, float anguloX, float anguloZ,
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
        P[0] = x2;
        P[1] = yy * ci - z2 * si;
        P[2] = yy * si + z2 * ci;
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
