package com.github.gabrielnxt99pixel.umbra.cosmetics;

import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Destino;
import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Parte;
import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Pet;

import java.util.Map;

import static com.github.gabrielnxt99pixel.umbra.cosmetics.PetsExtras.*;
import static com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.*;

/**
 * Asas, chapeus e auras de mao novos, no mesmo motor dos pets (blocos + particulas).
 * Espaco P do corpo parado: pes y=0, pescoco y=24, topo da cabeca y=32, frente +z, lado direito -x.
 * Asas presas ao tronco, chapeus a cabeca e maos aos bracos (acompanham o movimento no jogo).
 */
public final class CosmeticosUmbra {

    private CosmeticosUmbra() {}

    public static final String[][] ASAS = {
            {"asaneon", "Asas de Borboleta Neon"}, {"asamecanica", "Asas Mecânicas"}, {"asafenix", "Asas de Fênix"},
            {"asamorcego", "Asas de Morcego Gigante"}, {"asagelo", "Asas de Gelo"}, {"asaossos", "Asas de Ossos"},
            {"asafumaca", "Asas de Fumaça"}, {"asapetala", "Asas de Pétalas"}, {"asaenergia", "Asas de Energia"},
            {"asacorvo", "Asas de Corvo"}};

    public static final String[][] CHAPEUS = {
            {"chgelo", "Coroa de Gelo"}, {"chceifador", "Capuz de Ceifador"}, {"chbruxa", "Chapéu de Bruxa Assombrado"},
            {"chfogo", "Coroa de Espinhos de Fogo"}, {"chviking", "Elmo Viking"}, {"chflores", "Coroa de Flores"},
            {"chaureola", "Auréola Quebrada"}, {"chkabuto", "Kabuto Samurai"}, {"chpirata", "Chapéu de Pirata"},
            {"chnuvem", "Nuvenzinha Chuvosa"}};

    public static final String[][] MAOS = {
            {"maoraio", "Mãos de Raio Roxo"}, {"maosangue", "Mãos de Sangue Lunar"}, {"maocristal", "Mãos de Cristal"},
            {"maosol", "Mãos Solares"}, {"maosombra", "Mãos de Sombra"}, {"maoagua", "Mãos de Água"},
            {"maoareia", "Mãos de Areia"}, {"maocosmos", "Mãos Cósmicas"}, {"maofolha", "Mãos de Folha"},
            {"maoecto", "Mãos de Ectoplasma"}};

    public static boolean existe(String id) {
        for (String[][] l : new String[][][]{ASAS, CHAPEUS, MAOS})
            for (String[] i : l) if (i[0].equals(id)) return true;
        return false;
    }

    static void registrar(Map<String, Pet> m) {
        m.put("asaneon", new AsaNeon());
        m.put("asamecanica", new AsaMecanica());
        m.put("asafenix", new AsaFenix());
        m.put("asamorcego", new AsaMorcego());
        m.put("asagelo", new AsaGelo());
        m.put("asaossos", new AsaOssos());
        m.put("asafumaca", new AsaFumaca());
        m.put("asapetala", new AsaPetala());
        m.put("asaenergia", new AsaEnergia());
        m.put("asacorvo", new AsaCorvo());
        m.put("chgelo", new ChGelo());
        m.put("chceifador", new ChCeifador());
        m.put("chbruxa", new ChBruxa());
        m.put("chfogo", new ChFogo());
        m.put("chviking", new ChViking());
        m.put("chflores", new ChFlores());
        m.put("chaureola", new ChAureola());
        m.put("chkabuto", new ChKabuto());
        m.put("chpirata", new ChPirata());
        m.put("chnuvem", new ChNuvem());
        m.put("maoraio", new MaoRaio());
        m.put("maosangue", new MaoSangue());
        m.put("maocristal", new MaoCristal());
        m.put("maosol", new MaoSol());
        m.put("maosombra", new MaoSombra());
        m.put("maoagua", new MaoAgua());
        m.put("maoareia", new MaoAreia());
        m.put("maocosmos", new MaoCosmos());
        m.put("maofolha", new MaoFolha());
        m.put("maoecto", new MaoEcto());
    }

    // =====================================================================
    // ajudantes
    // =====================================================================

    static float graus(double a) {
        return (float) Math.toDegrees(a);
    }

    static int arcoIris(float h, float s, float v) {
        return java.awt.Color.HSBtoRGB(fr(h), s, v) & 0xFFFFFF;
    }

    /** matriz em a, com o eixo z apontando para b (e o comprimento) */
    static float[] ao(float[] a, float[] b) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        return mul(T(a[0], a[1], a[2]), RY(graus(Math.atan2(dx, dz))), RX(graus(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)))));
    }

    /** matriz em a, no plano da asa (xy), com o eixo -y apontando para b */
    static float[] plano(float[] a, float[] b) {
        return mul(T(a[0], a[1], a[2]), RZ(graus(Math.atan2(b[0] - a[0], -(b[1] - a[1])))));
    }

    static float dist2(float[] a, float[] b) {
        float dx = b[0] - a[0], dy = b[1] - a[1];
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    /** pena de verdade, deitada no plano da asa: base larga, afina ate a ponta, com a haste no meio dos dois lados */
    static void penaBoa(Parte p, float[] a, float[] b, float w, float e, int cor, int meio, int ponta, int haste) {
        float len = dist2(a, b);
        float[] m = plano(a, b);
        p.bloco(m, -w * 0.5f, -len * 0.58f, -e / 2f, w * 0.5f, 0, e / 2f, cor);
        p.bloco(m, -w * 0.43f, -len * 0.8f, -e / 2f, w * 0.43f, -len * 0.58f, e / 2f, meio);
        p.bloco(m, -w * 0.3f, -len * 0.93f, -e / 2f, w * 0.3f, -len * 0.8f, e / 2f, ponta);
        p.bloco(m, -w * 0.14f, -len, -e / 2f, w * 0.14f, -len * 0.93f, e / 2f, ponta);
        if (haste >= 0) p.bloco(m, -0.11f, -len * 0.9f, -e / 2f - 0.07f, 0.11f, 0.2f, e / 2f + 0.07f, haste);
    }

    static float dist(float[] a, float[] b) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** pena chata de a ate b: largura w no plano da asa, espessura e; a ponta (ultimos 28%) com outra cor */
    static void pena(Parte p, float[] a, float[] b, float w, float e, int cor, int ponta) {
        float len = dist(a, b);
        float[] m = ao(a, b);
        float corte = ponta == cor ? len : len * 0.72f;
        p.bloco(m, -w / 2f, -e / 2f, 0, w / 2f, e / 2f, corte, cor);
        if (corte < len) p.bloco(m, -w * 0.42f, -e / 2f, corte, w * 0.42f, e / 2f, len, ponta);
    }

    /** enche um poligono (x,y em pixels, no plano z) com faixas de 1 pixel; bordas com outra cor */
    static void poli(Parte p, float[][] pts, float z, float esp, int cor, int borda) {
        float y0 = 1e9f, y1 = -1e9f;
        for (float[] q : pts) { y0 = Math.min(y0, q[1]); y1 = Math.max(y1, q[1]); }
        int a = (int) Math.floor(y0), b = (int) Math.ceil(y1);
        for (int y = a; y < b; y++) {
            float yc = y + 0.5f;
            float[] xs = new float[pts.length];
            int n = 0;
            for (int i = 0; i < pts.length; i++) {
                float[] p1 = pts[i], p2 = pts[(i + 1) % pts.length];
                if ((p1[1] <= yc && p2[1] > yc) || (p2[1] <= yc && p1[1] > yc))
                    xs[n++] = p1[0] + (yc - p1[1]) / (p2[1] - p1[1]) * (p2[0] - p1[0]);
            }
            java.util.Arrays.sort(xs, 0, n);
            for (int k = 0; k + 1 < n; k += 2) {
                float x0 = Math.round(xs[k]), x1 = Math.round(xs[k + 1]);
                if (x1 - x0 < 0.5f) continue;
                boolean beira = y == a || y == b - 1;
                p.bloco(I(), x0, y, z - esp / 2f, x1, y + 1, z + esp / 2f, beira && borda >= 0 ? borda : cor);
                if (borda >= 0 && !beira) {
                    p.bloco(I(), x0 - 0.02f, y, z - esp / 2f - 0.06f, Math.min(x1, x0 + 0.9f), y + 1, z + esp / 2f + 0.06f, borda);
                    p.bloco(I(), Math.max(x0, x1 - 0.9f), y, z - esp / 2f - 0.06f, x1 + 0.02f, y + 1, z + esp / 2f + 0.06f, borda);
                }
            }
        }
    }

    /** o poligono espelhado para o lado l (-1 direita, 1 esquerda) */
    static float[][] espelha(float[][] pts, int l) {
        float[][] r = new float[pts.length][];
        for (int i = 0; i < pts.length; i++) r[i] = new float[]{pts[i][0] * l, pts[i][1]};
        return r;
    }

    // =====================================================================
    // ASAS (presas nas costas; braco e mao articulados)
    // =====================================================================

    /** raiz, pulso e ponta do osso da frente da asa (lado esquerdo; o direito e espelhado) */
    static final float RAIZ_X = 2.5f, RAIZ_Y = 22f, COSTAS = -2.8f, PULSO_X = 11f, PULSO_Y = 27f, PONTA_X = 21f, PONTA_Y = 30f;

    /** altura do osso da frente em x (pixels, lado esquerdo) */
    static float topo(float x) {
        return x < PULSO_X ? RAIZ_Y + (x - RAIZ_X) * (PULSO_Y - RAIZ_Y) / (PULSO_X - RAIZ_X) : PULSO_Y + (x - PULSO_X) * (PONTA_Y - PULSO_Y) / (PONTA_X - PULSO_X);
    }

    /** altura da borda de baixo da asa em x */
    static float base(float x) {
        float[][] b = {{2.5f, 12}, {8, 6}, {14, 7}, {19, 14}, {21.5f, 26}};
        for (int i = 0; i < b.length - 1; i++)
            if (x <= b[i + 1][0]) return b[i][1] + (x - b[i][0]) / (b[i + 1][0] - b[i][0]) * (b[i + 1][1] - b[i][1]);
        return 26;
    }

    /** leque de penas de voo (lado esquerdo): raiz, ponta e se esta na mao. Secundarias no braco, primarias abrindo na mao */
    static final int NSEC = 7, NPRI = 8, NPEN = NSEC + NPRI;
    static final float[][] PA = new float[NPEN][], PB = new float[NPEN][];
    static final boolean[] PM = new boolean[NPEN];
    static final float[] PANG = new float[NPEN];

    static {
        for (int k = 0; k < NPEN; k++) {
            boolean mao = k >= NSEC;
            float u = mao ? (k - NSEC) / (NPRI - 1f) : k / (NSEC - 1f);
            float x = mao ? 11.4f + u * 8.2f : 3.2f + u * 7.6f;
            float ang = mao ? 22f + u * 42f : 5f + u * 14f;
            float len = mao ? 12.5f - u * 5.5f : 9.5f + u * 3.5f;
            float y = topo(x) - 0.4f;
            double r = Math.toRadians(ang);
            PA[k] = new float[]{x, y};
            PB[k] = new float[]{x + (float) Math.sin(r) * len, y - (float) Math.cos(r) * len};
            PM[k] = mao;
            PANG[k] = ang;
        }
    }

    /** angulo do leque numa posicao x da asa */
    static float angEm(float x) {
        for (int k = 0; k < NPEN - 1; k++) if (x <= PA[k + 1][0]) {
            float u = lim((x - PA[k][0]) / (PA[k + 1][0] - PA[k][0]));
            return PANG[k] + (PANG[k + 1] - PANG[k]) * u;
        }
        return PANG[NPEN - 1];
    }

    static float zDe(boolean mao) {
        return COSTAS - (mao ? 0.3f : 0f);
    }

    /** plumagem de passaro: penas de voo em leque + 2 fileiras de penas de cobertura dos dois lados + a borda da frente */
    static void plumagem(Parte[] p, int l, int cob, int cob2, int sec, int sec2, int pri, int pri2, int ponta, int haste, int borda) {
        for (int k = 0; k < NPEN; k++) {
            Parte q = PM[k] ? p[1] : p[0];
            float z = zDe(PM[k]) - (k % 2) * 0.07f;
            boolean par = k % 2 == 0;
            penaBoa(q, new float[]{l * PA[k][0], PA[k][1], z}, new float[]{l * PB[k][0], PB[k][1], z}, PM[k] ? 2.4f : 2.6f, 0.28f,
                    PM[k] ? (par ? pri : pri2) : (par ? sec : sec2), PM[k] ? (par ? pri2 : pri) : (par ? sec2 : sec), ponta, haste);
        }
        for (int row = 1; row >= 0; row--) {
            float comp = row == 0 ? 3.6f : 6.4f, passo = row == 0 ? 1.45f : 1.7f;
            int i = 0;
            for (float x = 3f + row * 0.6f; x < (row == 0 ? 20.5f : 19.5f); x += passo, i++) {
                boolean mao = x >= PULSO_X;
                Parte q = mao ? p[1] : p[0];
                double r = Math.toRadians(angEm(x) * 0.8f);
                float y = topo(x) - 0.2f;
                float c = comp * (mao ? 1f - (x - PULSO_X) / 22f : 1f);
                for (int s = -1; s <= 1; s += 2) {
                    float z = zDe(mao) + s * (0.24f + (1 - row) * 0.18f);
                    penaBoa(q, new float[]{l * x, y, z}, new float[]{l * (x + (float) Math.sin(r) * c), y - (float) Math.cos(r) * c, z},
                            row == 0 ? 2.0f : 2.3f, 0.2f, i % 2 == 0 ? cob : cob2, row == 0 ? cob2 : cob, row == 0 ? cob2 : sec, -1);
                }
            }
        }
        float[] R = {l * RAIZ_X, RAIZ_Y, COSTAS}, W = {l * PULSO_X, PULSO_Y, COSTAS - 0.3f}, P = {l * PONTA_X, PONTA_Y, COSTAS - 0.5f};
        p[0].seg(R, W, 1.25f, borda);
        p[1].seg(W, P, 1.0f, borda);
        rb(p[0], W[0], W[1], W[2], 1.7f, 1.7f, 1.4f, borda, 0.45f);
        rb(p[0], R[0], R[1], R[2], 2.0f, 2.0f, 1.6f, borda, 0.5f);
    }

    abstract static class Asa extends Pet {
        Parte[] D, E;

        @Override
        void montar() {
            D = lado(-1);
            E = lado(1);
            extra();
        }

        abstract Parte[] lado(int l);

        void extra() {
        }

        abstract void tudo(Destino d, float[] r, float t);

        @Override
        float[] ancora() {
            return new float[]{0, 21, -2.4f};
        }

        @Override
        void desenhar(Destino d, float t) {
            d.membro(TRONCO);
            tudo(d, I(), t);
            d.membro(CORPO);
        }

        @Override
        void cartao(Destino d, float t) {
            desenhar(d, t);
        }

        /** braco da asa do lado l: abre = varre para tras, ergue = sobe */
        float[] braco(float[] r, int l, float abre, float ergue) {
            Parte[] a = l < 0 ? D : E;
            return mul(r, giro(a[0], 0, l * abre, l * ergue));
        }

        float[] mao(float[] b, int l, float dobra) {
            Parte[] a = l < 0 ? D : E;
            return mul(b, giro(a[1], 0, l * dobra, 0));
        }

        void par(Destino d, float[] r, float abre, float ergue, float dobra) {
            for (int l = -1; l <= 1; l += 2) {
                Parte[] a = l < 0 ? D : E;
                float[] b = braco(r, l, abre, ergue);
                d.parte(a[0], b);
                if (a[1] != null) d.parte(a[1], mao(b, l, dobra));
            }
        }

        static Parte[] novo(int l) {
            return new Parte[]{new Parte(l * RAIZ_X, RAIZ_Y, COSTAS), new Parte(l * PULSO_X, PULSO_Y, COSTAS - 0.3f)};
        }
    }

    /** Borboleta neon: asa escura com contorno, veias e olhos de neon que mudam de cor em ondas; bate devagar e as vezes rapido */
    static final class AsaNeon extends Asa {
        static final float[][] CIMA = {{2.5f, 22}, {6, 28}, {10, 32}, {15, 34}, {19, 33.5f}, {21.5f, 30.5f}, {21.5f, 26}, {19, 22.5f}, {14, 20}, {8, 19}, {3, 19.6f}};
        static final float[][] BAIXO = {{2.5f, 19}, {8, 18}, {12.5f, 15.5f}, {14, 11.5f}, {12.5f, 7.5f}, {10, 4.5f}, {7, 4}, {4.5f, 6.5f}, {3, 11}};
        static final float[][] OLHOS = {{14.5f, 28.5f, 2.7f}, {9.2f, 10.5f, 2.1f}, {19, 29.5f, 1.2f}, {9.5f, 25.5f, 1.3f}};
        static final float[][] VEIAS = {{10, 31.6f}, {15, 33.6f}, {19, 33.1f}, {21.2f, 30.4f}, {21.1f, 26.4f}, {18.6f, 22.6f}, {13.6f, 20.3f},
                {12.2f, 15.6f}, {13.6f, 11.6f}, {12.2f, 7.7f}, {9.8f, 4.8f}, {6.8f, 4.3f}, {4.6f, 6.8f}};

        @Override
        Parte[] lado(int l) {
            Parte a = new Parte(l * RAIZ_X, RAIZ_Y, COSTAS);
            poli(a, espelha(CIMA, l), COSTAS, 0.3f, 0x140C26, -1);
            poli(a, espelha(BAIXO, l), COSTAS - 0.04f, 0.3f, 0x110920, -1);
            rb(a, l * 2.4f, 19.5f, COSTAS, 1.6f, 3.5f, 1.2f, 0x1E1236, 0.4f);
            return new Parte[]{a, null};
        }

        static void contorno(Destino d, float[] b, float[][] pts, int l, float t, float g) {
            for (int i = 0; i < pts.length; i++) {
                float[] p1 = pts[i], p2 = pts[(i + 1) % pts.length];
                float dr = (float) Math.sqrt((p1[0] - 2.5f) * (p1[0] - 2.5f) + (p1[1] - 20) * (p1[1] - 20));
                int cor = arcoIris(t * 0.22f - dr / 26f, 0.85f, 1f);
                fio(d, b, new float[]{l * p1[0], p1[1], COSTAS}, new float[]{l * p2[0], p2[1], COSTAS}, g, cor, 0.95f);
            }
        }

        /** mancha de olho redonda: aro colorido, miolo de outra cor e pupila escura, nos dois lados da asa */
        static void olho(Destino d, float[] b, float x, float y, float r, int c1, int c2) {
            for (int s = -1; s <= 1; s += 2) {
                float z = COSTAS + s * 0.17f;
                for (int k = 0; k < 3; k++) {
                    float[] m = mul(b, T(x, y, z), RZ(k * 30f));
                    d.caixa(m, -r, -r * 0.42f, -0.03f, r, r * 0.42f, 0.03f, c1, 0.95f, true);
                    d.caixa(m, -r * 0.42f, -r, -0.03f, r * 0.42f, r, 0.03f, c1, 0.95f, true);
                    float[] m2 = mul(m, T(0, 0, s * 0.04f));
                    d.caixa(m2, -r * 0.62f, -r * 0.26f, -0.03f, r * 0.62f, r * 0.26f, 0.03f, c2, 0.95f, true);
                    d.caixa(m2, -r * 0.26f, -r * 0.62f, -0.03f, r * 0.26f, r * 0.62f, 0.03f, c2, 0.95f, true);
                }
                d.caixa(mul(b, T(x, y, z + s * 0.08f)), -r * 0.25f, -r * 0.25f, -0.03f, r * 0.25f, r * 0.25f, 0.03f, 0x05030A, 1f, false);
            }
        }

        @Override
        void tudo(Destino d, float[] r, float t) {
            float rajada = plato(acao(t, 7f, 1.6f, 2f), 0.1f, 0.2f);
            float bate = 0.5f + 0.5f * sen(t * (2.0f + 9f * rajada));
            for (int l = -1; l <= 1; l += 2) {
                float[] b = braco(r, l, 6f + 48f * bate, 4f * sen(t * 1.3));
                d.parte(l < 0 ? D[0] : E[0], b);
                contorno(d, b, espelha(CIMA, l), 1, t, 0.42f);
                contorno(d, b, espelha(BAIXO, l), 1, t + 0.4f, 0.42f);
                for (int v = 0; v < VEIAS.length; v++) {
                    float dr = (float) Math.sqrt((VEIAS[v][0] - 2.5f) * (VEIAS[v][0] - 2.5f) + (VEIAS[v][1] - 20) * (VEIAS[v][1] - 20));
                    int cor = arcoIris(t * 0.22f - dr / 52f, 0.75f, 0.85f);
                    float ox = v < 7 ? 3.5f : 3.2f, oy = v < 7 ? 20.5f : 18.5f;
                    for (int s = -1; s <= 1; s += 2)
                        fio(d, b, new float[]{l * ox, oy, COSTAS + s * 0.19f}, new float[]{l * (ox + (VEIAS[v][0] - ox) * 0.9f), oy + (VEIAS[v][1] - oy) * 0.9f, COSTAS + s * 0.19f}, 0.2f, cor, 0.75f);
                }
                for (int i = 0; i < OLHOS.length; i++) {
                    float[] o = OLHOS[i];
                    float dr = (float) Math.sqrt((o[0] - 2.5f) * (o[0] - 2.5f) + (o[1] - 20) * (o[1] - 20));
                    olho(d, b, l * o[0], o[1], o[2], arcoIris(t * 0.22f - dr / 26f, 0.9f, 1f), arcoIris(t * 0.22f - dr / 26f + 0.45f, 0.8f, 1f));
                }
                for (int i = 0; i < 7; i++) {
                    float f = fr(t * 0.45f + i / 7f + (l < 0 ? 0.1f : 0.6f));
                    float x = 5f + 15f * rnd(i, l + 3), y = 8f + 22f * rnd(i, l + 5);
                    ponto(d, b, l * (x + f * 2f), y - f * 7f, COSTAS - 0.4f, 0.22f * (1f - f) + 0.08f, arcoIris(t * 0.3f + i * 0.2f, 0.7f, 1f), 1f - f, true);
                }
            }
        }
    }

    /** Asas mecanicas: placas de bronze e aco que abrem como leque, engrenagens girando, rebites e vapor quando recolhem */
    static final class AsaMecanica extends Asa {
        Parte placaB, placaA, engrenagem, pistao;

        @Override
        Parte[] lado(int l) {
            Parte[] p = novo(l);
            float[] R = {l * RAIZ_X, RAIZ_Y, COSTAS}, W = {l * PULSO_X, PULSO_Y, COSTAS - 0.3f}, P = {l * PONTA_X, PONTA_Y, COSTAS - 0.5f};
            p[0].seg(R, W, 1.6f, 0x8A8F9A);
            p[0].seg(new float[]{R[0], R[1] - 1.5f, R[2] - 0.6f}, new float[]{W[0], W[1] - 1.3f, W[2] - 0.6f}, 0.7f, 0x5A5F6A);
            rb(p[0], R[0], R[1], R[2], 2.6f, 2.6f, 2.2f, 0x6A707C, 0.5f);
            bx(p[0], R[0], R[1], R[2] - 1.2f, 1.0f, 1.0f, 0.3f, 0xB8862A);
            for (int k = 1; k < 5; k++) {
                float u = k / 5f;
                for (int s = -1; s <= 1; s += 2)
                    bx(p[0], R[0] + (W[0] - R[0]) * u, R[1] + (W[1] - R[1]) * u, R[2] + s * 0.85f, 0.4f, 0.4f, 0.2f, 0xD8DCE6);
            }
            p[1].seg(W, P, 1.25f, 0x7A808C);
            rb(p[1], W[0], W[1], W[2], 2.0f, 2.0f, 1.9f, 0x6A707C, 0.4f);
            for (int k = 1; k < 4; k++) {
                float u = k / 4f;
                for (int s = -1; s <= 1; s += 2)
                    bx(p[1], W[0] + (P[0] - W[0]) * u, W[1] + (P[1] - W[1]) * u, W[2] + s * 0.7f, 0.35f, 0.35f, 0.2f, 0xD8DCE6);
            }
            p[1].seg(P, new float[]{P[0] + l * 2.2f, P[1] + 1.2f, P[2]}, 0.7f, 0xB8862A);
            p[1].seg(new float[]{P[0] + l * 2.2f, P[1] + 1.2f, P[2]}, new float[]{P[0] + l * 3.0f, P[1] - 0.4f, P[2]}, 0.45f, 0x8A6420);
            return p;
        }

        static Parte placa(int cor, int borda, int escuro) {
            Parte p = new Parte(0, 0, 0);
            p.bloco(I(), -1.2f, -6.5f, -0.22f, 1.2f, 0, 0.22f, cor);
            p.bloco(I(), -0.95f, -8.4f, -0.22f, 0.95f, -6.5f, 0.22f, cor);
            p.bloco(I(), -0.55f, -9.2f, -0.22f, 0.55f, -8.4f, 0.22f, borda);
            p.bloco(I(), -1.3f, -0.9f, -0.3f, 1.3f, 0.2f, 0.3f, borda);
            for (int s = -1; s <= 1; s += 2) {
                p.bloco(I(), s * 1.2f - 0.12f, -6.5f, -0.25f, s * 1.2f + 0.12f, -0.6f, 0.25f, escuro);
                for (int f = -1; f <= 1; f += 2) {
                    p.bloco(I(), s * 0.55f - 0.18f, -0.6f, f * 0.3f - 0.06f, s * 0.55f + 0.18f, -0.25f, f * 0.3f + 0.06f, 0xE6E8EE);
                    p.bloco(I(), -0.18f, -7.6f, f * 0.22f - 0.06f, 0.18f, -7.25f, f * 0.22f + 0.06f, 0xE6E8EE);
                }
            }
            p.bloco(I(), -0.1f, -7f, -0.27f, 0.1f, -1.2f, 0.27f, escuro);
            return p;
        }

        @Override
        void extra() {
            placaB = placa(0xB8862A, 0x8A6420, 0x6A4A16);
            placaA = placa(0x9AA0AA, 0x6E747E, 0x50555E);
            Parte g = engrenagem = new Parte(0, 0, 0);
            bx(g, 0, 0, 0, 3.0f, 3.0f, 0.5f, 0xB8862A);
            for (int k = 0; k < 8; k++) bxm(g, mul(RZ(k * 45 + 22.5f), T(0, 1.85f, 0)), 0.75f, 0.8f, 0.5f, 0xC8963A);
            bx(g, 0, 0, 0, 1.4f, 1.4f, 0.6f, 0x6A4A16);
            bx(g, 0, 0, 0, 0.6f, 0.6f, 0.75f, 0xE6E8EE);
            Parte q = pistao = new Parte(0, 0, 0);
            q.seg(new float[]{0, 0, 0}, new float[]{0, -3.5f, 0}, 0.9f, 0x6E747E);
            q.seg(new float[]{0, -3.5f, 0}, new float[]{0, -6.5f, 0}, 0.5f, 0xD8DCE6);
        }

        @Override
        void tudo(Destino d, float[] r, float t) {
            float ciclo = acao(t, 9f, 2.8f, 1f);
            float leque = ciclo < 0 ? 1f : (ciclo < 0.35f ? 1f - suave(ciclo / 0.35f) : (ciclo < 0.5f ? 0f : suave((ciclo - 0.5f) / 0.5f)));
            float tique = (float) Math.floor(t * 2) + suave(lim(fr(t * 2) * 4f));
            float abre = 16f + 5f * sen(tique * 0.8) + 18f * (1f - leque);
            for (int l = -1; l <= 1; l += 2) {
                float[] b = braco(r, l, abre, 2f * sen(tique * 0.5) - 6f * (1f - leque));
                float[] h = mao(b, l, 20f * (1f - leque));
                d.parte(l < 0 ? D[0] : E[0], b);
                d.parte(l < 0 ? D[1] : E[1], h);
                for (int k = 0; k < NPEN; k++) {
                    float[] q = PM[k] ? h : b;
                    float len = dist2(PA[k], PB[k]);
                    float ang = PANG[k] * (0.25f + 0.75f * leque) + (1f - leque) * 50f;
                    float esc = len / 9.2f * (0.4f + 0.6f * leque);
                    d.parte(k % 2 == 0 ? placaB : placaA, mul(q, T(l * PA[k][0], PA[k][1], zDe(PM[k]) - 0.5f - (k % 2) * 0.12f), RZ(l * ang), S3(1, esc, 1)));
                }
                d.parte(engrenagem, mul(b, T(l * (RAIZ_X + 1f), RAIZ_Y - 0.5f, COSTAS - 1.5f), RZ(tique * 45f * l)));
                d.parte(engrenagem, mul(b, T(l * (RAIZ_X + 3.4f), RAIZ_Y + 1.6f, COSTAS - 1.45f), RZ(-tique * 45f * l + 22.5f), S(0.62f)));
                d.parte(engrenagem, mul(h, T(l * PULSO_X, PULSO_Y, COSTAS - 1.4f), RZ(-tique * 60f * l), S(0.8f)));
                d.parte(pistao, mul(b, T(l * 4f, 20.5f, COSTAS - 0.9f), RZ(l * (35f - 25f * (1f - leque)))));
                boolean vapor = ciclo > 0.25f && ciclo < 0.8f;
                for (int i = 0; i < (vapor ? 12 : 3); i++) {
                    float f = fr(t * (vapor ? 1.4f : 0.35f) + i / (vapor ? 12f : 3f));
                    float sx = i % 2 == 0 ? RAIZ_X + 1f : PULSO_X;
                    float sy = i % 2 == 0 ? RAIZ_Y - 0.5f : PULSO_Y;
                    ponto(d, i % 2 == 0 ? b : h, l * (sx + f * 2.5f), sy + 0.8f + f * 6f, COSTAS - 1.6f - f * 2.5f, 0.45f + f * 1.3f, 0xE6E8EE, 0.55f * (1f - f), false);
                }
            }
        }
    }

    /** Asas de fenix: plumagem de fogo com pontas em brasa, chamas saindo das pontas e uma batida forte que solta labaredas */
    static final class AsaFenix extends Asa {
        @Override
        Parte[] lado(int l) {
            Parte[] p = novo(l);
            plumagem(p, l, 0xF59A2A, 0xFFB43A, 0xD8401A, 0xC8341A, 0xE85A1E, 0xDA4A18, 0xFFE04A | BRILHO, 0xFFD27A, 0xB8301A);
            for (int k = NSEC + 2; k < NPEN; k += 2) {
                float[] e = {l * PB[k][0], PB[k][1], zDe(true) - 0.1f};
                float dx = PB[k][0] - PA[k][0], dy = PB[k][1] - PA[k][1], n = (float) Math.sqrt(dx * dx + dy * dy);
                p[1].seg(e, new float[]{e[0] + l * dx / n * 2.2f, e[1] + dy / n * 2.2f, e[2]}, 0.5f, 0xFFF4B0 | BRILHO);
            }
            return p;
        }

        @Override
        void tudo(Destino d, float[] r, float t) {
            float forte = acao(t, 8f, 1.6f, 3f), g = sino(forte);
            float abre = 20f + 16f * sen(t * (3.0f + 5f * g)) - 10f * g;
            for (int l = -1; l <= 1; l += 2) {
                float[] b = braco(r, l, abre, 8f * g + 3f * sen(t * 1.4));
                float[] h = mao(b, l, 10f * Math.max(0f, -sen(t * 3.0)) - 8f * g);
                d.parte(l < 0 ? D[0] : E[0], b);
                d.parte(l < 0 ? D[1] : E[1], h);
                for (int k = 0; k < NPEN; k++) {
                    float[] q = PM[k] ? h : b;
                    for (int j = 0; j < 2; j++) {
                        float f = fr(t * 1.4f + rnd(k * 2 + j, l + 12));
                        int cor = f < 0.3f ? 0xFFF0A0 : (f < 0.65f ? 0xFFA01A : 0xFF4A10);
                        ponto(d, q, l * (PB[k][0] + (rnd(k, j + 7) - 0.5f) * 1.2f), PB[k][1] + 0.4f + f * 4.5f, zDe(PM[k]) - 0.2f,
                                0.5f * (1f - f) + 0.12f, cor, 0.95f * (1f - f), true);
                    }
                }
                for (int i = 0; i < 6; i++) {
                    float f = fr(t * 0.55f + i / 6f + (l < 0 ? 0.3f : 0f));
                    int k = (int) (rnd(i, l + 13) * NPEN);
                    ponto(d, PM[k] ? h : b, l * (PB[k][0] + f * 3f), PB[k][1] - f * 9f, zDe(PM[k]) - f * 3f, 0.16f, 0xFFB02A, 1f - f, true);
                }
                if (forte > 0f)
                    for (int k = 0; k < NPEN; k++) {
                        float f = lim(forte * 1.6f - k * 0.02f);
                        ponto(d, PM[k] ? h : b, l * (PB[k][0] + f * 2f), PB[k][1] - f * 2f, zDe(PM[k]) - 0.4f - f * 6f, 1.1f * (1f - f) + 0.2f,
                                k % 2 == 0 ? 0xFF7A1A : 0xFFD040, (1f - f) * 0.85f, true);
                    }
            }
        }
    }

    /** Asas de morcego gigante: dedos de osso com garras, membrana com veias e rasgos; batidas fortes levantam poeira */
    static final class AsaMorcego extends Asa {
        static final int OSSO = 0x3A2A34, NO = 0x4A3644, MEMB = 0x4A2436, MEMB2 = 0x3A1A2A, VEIA = 0x6A3048, GARRA = 0xE8E0CC;
        static final float[][] DEDOS = {{21.5f, 31}, {20.5f, 17}, {16.5f, 8.5f}, {11.5f, 5}};

        @Override
        Parte[] lado(int l) {
            Parte[] p = novo(l);
            float[] R = {l * RAIZ_X, RAIZ_Y, COSTAS}, W = {l * PULSO_X, PULSO_Y, COSTAS - 0.3f};
            p[0].seg(R, W, 1.5f, OSSO);
            rb(p[0], R[0], R[1], R[2], 2.0f, 2.0f, 1.8f, NO, 0.5f);
            rb(p[0], W[0], W[1], W[2], 1.9f, 1.9f, 1.7f, NO, 0.5f);
            poli(p[0], espelha(new float[][]{{2.5f, 22.6f}, {11, 27.4f}, {11.5f, 5}, {9.2f, 7.2f}, {7.4f, 6.2f}, {5.4f, 8.8f}, {2.5f, 11}}, l), COSTAS, 0.3f, MEMB, MEMB2);
            for (int k = 0; k < 3; k++) {
                float x0 = 4f + k * 2.4f;
                p[0].seg(new float[]{l * x0, topo(x0) - 0.8f, COSTAS + 0.17f}, new float[]{l * (x0 + 0.4f + k * 0.5f), 9.5f + k * 0.5f, COSTAS + 0.17f}, 0.2f, VEIA);
                p[0].seg(new float[]{l * x0, topo(x0) - 0.8f, COSTAS - 0.17f}, new float[]{l * (x0 + 0.4f + k * 0.5f), 9.5f + k * 0.5f, COSTAS - 0.17f}, 0.2f, VEIA);
            }
            p[0].seg(W, new float[]{l * 11.6f, 30.2f, COSTAS - 0.3f}, 0.6f, OSSO);
            p[0].seg(new float[]{l * 11.6f, 30.2f, COSTAS - 0.3f}, new float[]{l * 12.8f, 30.8f, COSTAS - 0.3f}, 0.4f, GARRA);
            p[0].seg(new float[]{l * 12.8f, 30.8f, COSTAS - 0.3f}, new float[]{l * 13.3f, 30.0f, COSTAS - 0.3f}, 0.3f, GARRA);
            for (float[] f : DEDOS) {
                float[] e = {l * f[0], f[1], COSTAS - 0.35f};
                float[] m = {(W[0] + e[0]) / 2f, (W[1] + e[1]) / 2f, (W[2] + e[2]) / 2f};
                p[1].seg(W, m, 0.75f, OSSO);
                p[1].seg(m, e, 0.6f, OSSO);
                rb(p[1], m[0], m[1], m[2], 1.0f, 1.0f, 1.0f, NO, 0.3f);
                p[1].seg(e, new float[]{e[0] + l * 0.4f, e[1] - 1.2f, e[2]}, 0.35f, GARRA);
            }
            float[][] memb = {{11, 27.4f}, {21.5f, 31}, {20, 25.5f}, {19.2f, 23.8f}, {20.5f, 17}, {18.4f, 13.5f}, {17.6f, 14.4f}, {16.5f, 8.5f}, {14, 7.2f}, {13.2f, 7.8f}, {11.5f, 5}};
            poli(p[1], espelha(memb, l), COSTAS - 0.35f, 0.3f, MEMB, MEMB2);
            for (int i = 0; i < DEDOS.length - 1; i++) {
                float mx = (DEDOS[i][0] + DEDOS[i + 1][0]) / 2f, my = (DEDOS[i][1] + DEDOS[i + 1][1]) / 2f;
                for (int s = -1; s <= 1; s += 2) {
                    float z = COSTAS - 0.35f + s * 0.17f;
                    p[1].seg(new float[]{l * 12.5f, 26f - i * 3f, z}, new float[]{l * (mx - 1.2f), my + 0.5f, z}, 0.18f, VEIA);
                    p[1].seg(new float[]{l * (mx - 1.2f), my + 0.5f, z}, new float[]{l * (mx - 0.2f), my - 1.8f, z}, 0.15f, VEIA);
                }
            }
            return p;
        }

        @Override
        void tudo(Destino d, float[] r, float t) {
            float grande = acao(t, 8f, 1.8f, 2f);
            float vel = grande >= 0f ? 6.5f : 2.2f;
            float bate = 0.5f + 0.5f * sen(t * vel);
            for (int l = -1; l <= 1; l += 2) {
                float[] b = braco(r, l, 8f + 36f * bate, 6f * sen(t * vel + 1) + (grande >= 0f ? 6f : 0f));
                float[] h = mao(b, l, 28f * Math.max(0f, -sen(t * vel)) + (grande < 0f ? 6f : 0f));
                d.parte(l < 0 ? D[0] : E[0], b);
                d.parte(l < 0 ? D[1] : E[1], h);
            }
            if (grande >= 0f)
                for (int i = 0; i < 16; i++) {
                    float f = fr(grande * 2f + i / 16f);
                    double an = i * 0.3927;
                    ponto(d, I(), (3f + f * 10f) * sen(an), 0.4f + f * 1.6f + rnd(i, 3) * 0.8f, (3f + f * 10f) * cos(an) - 1f, 0.45f + f * 0.9f,
                            i % 2 == 0 ? 0x8A7A6A : 0x6E6052, 0.45f * (1f - f), false);
                }
        }
    }

    /** Asas de gelo: penas de cristal transparentes, cobertura de cristais solidos, geada passando em onda e neve caindo */
    static final class AsaGelo extends Asa {
        @Override
        Parte[] lado(int l) {
            Parte[] p = novo(l);
            float[] R = {l * RAIZ_X, RAIZ_Y, COSTAS}, W = {l * PULSO_X, PULSO_Y, COSTAS - 0.3f}, P = {l * PONTA_X, PONTA_Y, COSTAS - 0.5f};
            p[0].seg(R, W, 1.3f, 0x8ACDEB);
            p[1].seg(W, P, 1.05f, 0x8ACDEB);
            rb(p[0], W[0], W[1], W[2], 1.8f, 1.8f, 1.6f, 0xBDEBFA, 0.45f);
            rb(p[0], R[0], R[1], R[2], 2.0f, 2.0f, 1.7f, 0xBDEBFA, 0.5f);
            int i = 0;
            for (float x = 3.4f; x < 21f; x += 1.25f, i++) {
                Parte q = x < PULSO_X ? p[0] : p[1];
                float y = topo(x);
                for (int s = -1; s <= 1; s += 2) {
                    float z = zDe(x >= PULSO_X) + s * 0.35f;
                    float c = 2.4f + (i % 3) * 0.7f;
                    float[] a = {l * x, y + 0.2f, z}, e = {l * (x + 0.6f), y - c, z};
                    penaBoa(q, a, e, 1.4f, 0.4f, i % 2 == 0 ? 0xCFF3FF : 0xA8E2F8, 0xE6FAFF, 0xFFFFFF | BRILHO, -1);
                }
                float[] m = mul(T(l * x, y + 0.5f, zDe(x >= PULSO_X)), RZ(l * (-25f + (i % 3) * 22f)));
                rbm(q, mul(m, T(0, 0.9f, 0)), 0.65f, 1.9f, 0.65f, 0xD8F6FF, 0.2f);
                bxm(q, mul(m, T(0, 2.05f, 0)), 0.32f, 0.5f, 0.32f, 0xF2FDFF | BRILHO);
            }
            return p;
        }

        @Override
        void tudo(Destino d, float[] r, float t) {
            float abre = 16f + 14f * sen(t * 1.8);
            for (int l = -1; l <= 1; l += 2) {
                float[] b = braco(r, l, abre, 3f * sen(t * 1.1));
                float[] h = mao(b, l, 10f * Math.max(0f, -sen(t * 1.8)));
                d.parte(l < 0 ? D[0] : E[0], b);
                d.parte(l < 0 ? D[1] : E[1], h);
                for (int k = 0; k < NPEN; k++) {
                    float[] q = PM[k] ? h : b;
                    float z = zDe(PM[k]) - (k % 2) * 0.07f;
                    float[] a = {l * PA[k][0], PA[k][1], z}, e = {l * PB[k][0], PB[k][1], z};
                    float len = dist2(a, e), w = PM[k] ? 2.2f : 2.4f;
                    float[] m = mul(q, plano(a, e));
                    float onda = (float) Math.pow(Math.max(0f, sen(t * 2.6 - k * 0.45)), 8);
                    int c = k % 2 == 0 ? 0xA8E6FF : 0x8AD6FA;
                    d.caixa(m, -w / 2f, -len * 0.62f, -0.13f, w / 2f, 0, 0.13f, c, 0.58f, false);
                    d.caixa(m, -w * 0.36f, -len * 0.88f, -0.13f, w * 0.36f, -len * 0.62f, 0.13f, c, 0.58f, false);
                    d.caixa(m, -w * 0.16f, -len, -0.13f, w * 0.16f, -len * 0.88f, 0.13f, 0xE6FAFF, 0.75f, true);
                    d.caixa(m, -0.11f, -len * 0.9f, -0.16f, 0.11f, 0, 0.16f, 0xEAFBFF, 0.9f, true);
                    if (onda > 0.04f) {
                        d.caixa(m, -w * 0.55f, -len * 0.64f, -0.17f, w * 0.55f, 0.05f, 0.17f, 0xFFFFFF, 0.45f * onda, true);
                        ponto(d, q, e[0], e[1], e[2], 0.3f * onda, 0xFFFFFF, onda, true);
                    }
                }
                for (int i = 0; i < 9; i++) {
                    float f = fr(t * 0.35f + i / 9f + (l < 0 ? 0.5f : 0f));
                    int k = (int) (rnd(i, l + 21) * NPEN);
                    ponto(d, PM[k] ? h : b, l * (PB[k][0] + sen(t * 2 + i) * 0.8f), PB[k][1] + 2f - f * 13f, zDe(PM[k]) - 0.3f, 0.2f, 0xFFFFFF, 0.9f * (1f - f), true);
                }
            }
        }
    }

    /** Asas de ossos: esqueleto de asa com fogo azul vivo tremulando entre os dedos e brasas azuis subindo */
    static final class AsaOssos extends Asa {
        static final int OSSO = 0xE8E0CC, OSSO2 = 0xCFC6B0, NO = 0xB8AE96;
        static final float[][] DEDOS = {{21.5f, 31}, {20.5f, 17}, {16.5f, 8.5f}, {11.5f, 5}};
        static final float[][] AREA = {{2.5f, 22.6f}, {11, 27.4f}, {21.5f, 31}, {20.5f, 17}, {16.5f, 8.5f}, {11.5f, 5}, {6, 7.5f}, {2.5f, 11}};
        float[][] chamas;

        @Override
        Parte[] lado(int l) {
            Parte[] p = novo(l);
            float[] R = {l * RAIZ_X, RAIZ_Y, COSTAS}, W = {l * PULSO_X, PULSO_Y, COSTAS - 0.3f};
            float[] M1 = {(R[0] + W[0]) / 2f, (R[1] + W[1]) / 2f, (R[2] + W[2]) / 2f};
            p[0].seg(R, M1, 1.2f, OSSO);
            p[0].seg(M1, W, 1.1f, OSSO);
            p[0].seg(new float[]{R[0], R[1] - 1.1f, R[2]}, new float[]{W[0], W[1] - 1.1f, W[2]}, 0.55f, OSSO2);
            rb(p[0], R[0], R[1], R[2], 2.1f, 2.1f, 1.9f, NO, 0.6f);
            rb(p[0], M1[0], M1[1] - 0.5f, M1[2], 1.2f, 2.0f, 1.2f, NO, 0.35f);
            rb(p[0], W[0], W[1], W[2], 1.8f, 1.8f, 1.7f, NO, 0.5f);
            p[0].seg(W, new float[]{l * 11.6f, 30.2f, COSTAS - 0.3f}, 0.55f, OSSO);
            p[0].seg(new float[]{l * 11.6f, 30.2f, COSTAS - 0.3f}, new float[]{l * 12.7f, 30.8f, COSTAS - 0.3f}, 0.35f, 0x2A2A34);
            for (float[] f : DEDOS) {
                float[] e = {l * f[0], f[1], COSTAS - 0.4f};
                float[] m1 = {W[0] + (e[0] - W[0]) * 0.45f, W[1] + (e[1] - W[1]) * 0.45f, W[2] + (e[2] - W[2]) * 0.45f};
                float[] m2 = {W[0] + (e[0] - W[0]) * 0.78f, W[1] + (e[1] - W[1]) * 0.78f, W[2] + (e[2] - W[2]) * 0.78f};
                p[1].seg(W, m1, 0.7f, OSSO);
                p[1].seg(m1, m2, 0.6f, OSSO);
                p[1].seg(m2, e, 0.5f, OSSO2);
                rb(p[1], m1[0], m1[1], m1[2], 1.0f, 1.0f, 1.0f, NO, 0.3f);
                rb(p[1], m2[0], m2[1], m2[2], 0.8f, 0.8f, 0.8f, NO, 0.25f);
                p[1].seg(e, new float[]{e[0] + l * 0.4f, e[1] - 1.2f, e[2]}, 0.35f, 0x2A2A34);
            }
            return p;
        }

        static boolean dentro(float[][] pol, float x, float y) {
            boolean in = false;
            for (int i = 0, j = pol.length - 1; i < pol.length; j = i++)
                if ((pol[i][1] > y) != (pol[j][1] > y) && x < (pol[j][0] - pol[i][0]) * (y - pol[i][1]) / (pol[j][1] - pol[i][1]) + pol[i][0]) in = !in;
            return in;
        }

        @Override
        void extra() {
            java.util.List<float[]> l = new java.util.ArrayList<float[]>();
            for (float x = 3.2f; x < 21.5f; x += 1.15f)
                for (float y = 5.5f; y < 31f; y += 1.15f) {
                    float jx = x + (hash((int) (x * 10), (int) (y * 10), 3, 7) % 100) / 200f, jy = y + (hash((int) (x * 10), (int) (y * 10), 5, 9) % 100) / 200f;
                    if (dentro(AREA, jx, jy)) l.add(new float[]{jx, jy, (hash((int) (x * 10), (int) (y * 10), 1, 2) % 1000) / 1000f});
                }
            chamas = l.toArray(new float[0][]);
        }

        @Override
        void tudo(Destino d, float[] r, float t) {
            float bate = 0.5f + 0.5f * sen(t * 2.0);
            for (int l = -1; l <= 1; l += 2) {
                float[] b = braco(r, l, 10f + 28f * bate, 3f * sen(t * 1.2));
                float[] h = mao(b, l, 20f * Math.max(0f, -sen(t * 2.0)));
                d.parte(l < 0 ? D[0] : E[0], b);
                d.parte(l < 0 ? D[1] : E[1], h);
                for (float[] c : chamas) {
                    boolean naMao = c[0] > PULSO_X - 0.5f && c[1] > 4f;
                    float[] q = naMao ? h : b;
                    float sobe = fr(t * (0.8f + c[2] * 0.6f) + c[2]);
                    float pisca = 0.55f + 0.45f * sen(t * 11 + c[2] * 40);
                    float y = c[1] + sobe * 1.6f;
                    int cor = sobe < 0.3f ? 0x9AE6FF : (sobe < 0.7f ? 0x3A9CFF : 0x1A4ADF);
                    ponto(d, q, l * c[0], y, COSTAS - 0.25f + (c[2] - 0.5f) * 0.4f, (0.62f - sobe * 0.34f) * (0.8f + 0.2f * pisca), cor, 0.42f * pisca * (1f - sobe * 0.6f), true);
                }
                for (int i = 0; i < 8; i++) {
                    float f = fr(t * 0.7f + i / 8f + (l < 0 ? 0.4f : 0f));
                    float x = 4f + 16f * rnd(i, l + 33);
                    ponto(d, x < PULSO_X ? b : h, l * (x + sen(t * 3 + i) * 0.6f), 14f + 14f * rnd(i, l + 34) + f * 7f, COSTAS - 0.5f, 0.2f * (1f - f) + 0.06f, 0xBFEFFF, 1f - f, true);
                }
            }
        }
    }

    /** Asas de fumaca: penas feitas de fumaca escura que escorrem da raiz ate a ponta e se desfazem em fiapos */
    static final class AsaFumaca extends Asa {
        @Override
        Parte[] lado(int l) {
            Parte[] p = novo(l);
            p[0].seg(new float[]{l * RAIZ_X, RAIZ_Y, COSTAS}, new float[]{l * PULSO_X, PULSO_Y, COSTAS - 0.3f}, 0.55f, 0x16161C);
            p[1].seg(new float[]{l * PULSO_X, PULSO_Y, COSTAS - 0.3f}, new float[]{l * PONTA_X, PONTA_Y, COSTAS - 0.5f}, 0.45f, 0x16161C);
            return p;
        }

        @Override
        void tudo(Destino d, float[] r, float t) {
            float abre = 18f + 10f * sen(t * 1.4);
            int[] cores = {0x2A2A34, 0x1C1C24, 0x121218, 0x34303E};
            for (int l = -1; l <= 1; l += 2) {
                float[] b = braco(r, l, abre, 3f * sen(t));
                float[] h = mao(b, l, 8f * sen(t * 1.4));
                d.parte(l < 0 ? D[0] : E[0], b);
                d.parte(l < 0 ? D[1] : E[1], h);
                for (int k = 0; k < NPEN; k++) {
                    float[] q = PM[k] ? h : b;
                    float z = zDe(PM[k]);
                    for (int j = 0; j < 5; j++) {
                        float f = fr(t * 0.32f + j / 5f + rnd(k, l + 40) * 0.2f);
                        float x = PA[k][0] + (PB[k][0] - PA[k][0]) * f, y = PA[k][1] + (PB[k][1] - PA[k][1]) * f;
                        float tam = (PM[k] ? 1.25f : 1.4f) * (1f - f * 0.55f) * (0.85f + 0.3f * rnd(k * 5 + j, 41));
                        float wob = sen(t * 2 + k + j) * 0.35f;
                        ponto(d, q, l * (x + wob), y, z + (rnd(k * 5 + j, 42) - 0.5f) * 0.9f, tam, cores[(k + j) % 4], 0.62f * Math.min(1f, (1f - f) * 3f) * Math.min(1f, f * 6f + 0.3f), false);
                    }
                    for (int j = 0; j < 2; j++) {
                        float f = fr(t * 0.5f + j / 2f + rnd(k, l + 43));
                        float dx = PB[k][0] - PA[k][0], dy = PB[k][1] - PA[k][1], n = (float) Math.sqrt(dx * dx + dy * dy);
                        ponto(d, q, l * (PB[k][0] + dx / n * f * 3f + f * 1.5f), PB[k][1] + dy / n * f * 3f + f * 2.5f, z - f * 1.5f,
                                0.5f + f * 1.1f, cores[(k + j) % 4], 0.4f * (1f - f), false);
                    }
                }
                for (int i = 0; i < 6; i++) {
                    float u = i / 6f, x = RAIZ_X + (PONTA_X - RAIZ_X) * u;
                    ponto(d, x < PULSO_X ? b : h, l * x, topo(x) + 0.3f + 0.3f * sen(t * 3 + i), COSTAS - 0.2f, 0.95f, 0x26222E, 0.55f, false);
                }
            }
        }
    }

    /** Asas de petalas: penas montadas com petalas de cerejeira; petalas caem com o vento e de vez em quando vem uma rajada */
    static final class AsaPetala extends Asa {
        Parte petala;
        static final int[] ROSAS = {0xF8B4C8, 0xF29AB8, 0xFFD0DC, 0xF7A6C0, 0xFFE4EC, 0xEE8AAE};

        @Override
        Parte[] lado(int l) {
            Parte[] p = novo(l);
            float[] R = {l * RAIZ_X, RAIZ_Y, COSTAS}, W = {l * PULSO_X, PULSO_Y, COSTAS - 0.3f}, P = {l * PONTA_X, PONTA_Y, COSTAS - 0.5f};
            p[0].seg(R, W, 1.0f, 0x5A3A2A);
            p[1].seg(W, P, 0.8f, 0x5A3A2A);
            for (int s = 0; s < 3; s++) {
                float u = 0.2f + s * 0.3f;
                float bx0 = R[0] + (W[0] - R[0]) * u, by0 = R[1] + (W[1] - R[1]) * u + 0.6f;
                p[0].seg(new float[]{bx0, by0, COSTAS}, new float[]{bx0 + l * 0.8f, by0 + 1.6f, COSTAS}, 0.35f, 0x5A3A2A);
                rb(p[0], bx0 + l * 0.9f, by0 + 1.9f, COSTAS, 1.3f, 1.3f, 0.8f, 0xFFFFFF, 0.3f);
                bx(p[0], bx0 + l * 0.9f, by0 + 1.9f, COSTAS - 0.45f, 0.5f, 0.5f, 0.2f, 0xF5D04A);
                bx(p[0], bx0 + l * 0.9f, by0 + 1.9f, COSTAS + 0.45f, 0.5f, 0.5f, 0.2f, 0xF5D04A);
            }
            int i = 0;
            for (int k = 0; k < NPEN; k++) {
                Parte q = PM[k] ? p[1] : p[0];
                float len = dist2(PA[k], PB[k]);
                int n = (int) (len / 1.25f);
                for (int j = 0; j <= n; j++, i++) {
                    float f = j / (float) n;
                    float x = PA[k][0] + (PB[k][0] - PA[k][0]) * f + (rnd(i, 51) - 0.5f) * 0.5f;
                    float y = PA[k][1] + (PB[k][1] - PA[k][1]) * f + (rnd(i, 52) - 0.5f) * 0.4f;
                    float tam = 1f - f * 0.35f;
                    float[] m = M(l * x, y, zDe(PM[k]) - (k % 2) * 0.12f + (rnd(i, 53) - 0.5f) * 0.25f, 0, 0, l * (PANG[k] + 90f + (rnd(i, 54) - 0.5f) * 50f));
                    rbm(q, m, 1.9f * tam, 1.3f * tam, 0.28f, ROSAS[i % ROSAS.length], 0.4f);
                    bxm(q, mul(m, T(0.7f * tam, 0, 0)), 0.5f, 0.35f, 0.34f, 0xFFF0F4);
                }
            }
            return p;
        }

        @Override
        void extra() {
            Parte p = petala = new Parte(0, 0, 0);
            rb(p, 0, 0, 0, 1.5f, 1.0f, 0.25f, 0xF7A6C0, 0.3f);
            bx(p, 0.5f, 0, 0, 0.45f, 0.35f, 0.3f, 0xFFE4EC);
        }

        @Override
        void tudo(Destino d, float[] r, float t) {
            float rajada = acao(t, 8f, 2.0f, 4f);
            float abre = 16f + 13f * sen(t * 1.7) + (rajada >= 0f ? 8f * sino(rajada) : 0f);
            for (int l = -1; l <= 1; l += 2) {
                float[] b = braco(r, l, abre, 3f * sen(t * 1.1));
                float[] h = mao(b, l, 8f * sen(t * 1.7));
                d.parte(l < 0 ? D[0] : E[0], b);
                d.parte(l < 0 ? D[1] : E[1], h);
                int n = rajada >= 0f ? 24 : 9;
                for (int i = 0; i < n; i++) {
                    int k = (int) (rnd(i, l + 55) * NPEN);
                    float[] q = PM[k] ? h : b;
                    float f = fr(t * (rajada >= 0f ? 0.85f : 0.3f) + rnd(i, l + 56));
                    float u = 0.3f + 0.7f * rnd(i, l + 57);
                    float x = PA[k][0] + (PB[k][0] - PA[k][0]) * u, y = PA[k][1] + (PB[k][1] - PA[k][1]) * u;
                    float wx = px(q, l * x, y, COSTAS), wy = py(q, l * x, y, COSTAS), wz = pz(q, l * x, y, COSTAS);
                    float vento = rajada >= 0f ? 10f : 3f;
                    d.parte(petala, mul(T(wx + l * f * vento + sen(t * 2 + i) * 1.4f, wy - f * 15f, wz - f * (rajada >= 0f ? 7f : 2.5f)),
                            RZ(t * 190f + i * 40f), RX(t * 120f + i * 25f), S(0.9f * (1f - f * 0.4f))));
                }
            }
        }
    }

    /** Asas de energia: grade de hexagonos de luz que acendem em ondas, faixa de varredura e, de vez em quando, a asa se monta do zero */
    static final class AsaEnergia extends Asa {
        float[][] hexes;
        static final float RH = 1.7f;
        static final float[][] AREA = {{2.5f, 22.6f}, {11, 27.4f}, {21.5f, 31}, {25.5f, 26}, {22f, 17}, {15, 11}, {8, 9}, {2.5f, 12}};

        float[][] centros() {
            java.util.List<float[]> l = new java.util.ArrayList<float[]>();
            for (int c = 0; c < 12; c++)
                for (int r = 0; r < 12; r++) {
                    float x = 3.8f + c * RH * 1.5f, y = 8f + r * RH * 1.732f + (c % 2) * RH * 0.866f;
                    if (AsaOssos.dentro(AREA, x, y) && y < topo(Math.min(x, PONTA_X)) - 0.8f) l.add(new float[]{x, y});
                }
            return l.toArray(new float[0][]);
        }

        @Override
        Parte[] lado(int l) {
            Parte[] p = novo(l);
            if (hexes == null) hexes = centros();
            p[0].seg(new float[]{l * RAIZ_X, RAIZ_Y, COSTAS}, new float[]{l * PULSO_X, PULSO_Y, COSTAS - 0.3f}, 0.7f, 0x4AE8FF | BRILHO);
            p[1].seg(new float[]{l * PULSO_X, PULSO_Y, COSTAS - 0.3f}, new float[]{l * PONTA_X, PONTA_Y, COSTAS - 0.5f}, 0.6f, 0x4AE8FF | BRILHO);
            rb(p[0], l * RAIZ_X, RAIZ_Y, COSTAS, 2.0f, 2.0f, 1.4f, 0x1A2A3A, 0.4f);
            bx(p[0], l * RAIZ_X, RAIZ_Y, COSTAS - 0.75f, 0.9f, 0.9f, 0.2f, 0xBFF8FF | BRILHO);
            for (float[] c : hexes) {
                Parte q = c[0] < PULSO_X ? p[0] : p[1];
                float z = zDe(c[0] >= PULSO_X);
                for (int e = 0; e < 6; e++) {
                    double a1 = Math.toRadians(e * 60), a2 = Math.toRadians(e * 60 + 60);
                    q.seg(new float[]{l * (c[0] + RH * (float) Math.cos(a1)), c[1] + RH * (float) Math.sin(a1), z},
                            new float[]{l * (c[0] + RH * (float) Math.cos(a2)), c[1] + RH * (float) Math.sin(a2), z}, 0.17f, 0x8AF4FF | BRILHO);
                }
            }
            return p;
        }

        @Override
        void tudo(Destino d, float[] r, float t) {
            float monta = acao(t, 10f, 2.2f, 5f);
            float abre = 18f + 8f * sen(t * 1.2);
            for (int l = -1; l <= 1; l += 2) {
                float[] b = braco(r, l, abre, 2f * sen(t * 0.9));
                float[] h = mao(b, l, 4f * sen(t * 1.2));
                d.parte(l < 0 ? D[0] : E[0], b);
                d.parte(l < 0 ? D[1] : E[1], h);
                float varre = 2f + 26f * fr(t * 0.32f);
                for (float[] c : hexes) {
                    float[] q = c[0] < PULSO_X ? b : h;
                    float dr = (float) Math.sqrt((c[0] - 2.5f) * (c[0] - 2.5f) + (c[1] - 22) * (c[1] - 22));
                    float aparece = monta < 0 ? 1f : lim((monta * 30f - dr) / 3f);
                    float onda = Math.max(0f, sen(t * 3 - dr * 0.35f));
                    float perto = Math.max(0f, 1f - Math.abs(c[0] - varre) / 2.5f);
                    float a = (0.1f + 0.3f * onda + 0.45f * perto) * aparece;
                    float z = zDe(c[0] >= PULSO_X);
                    int cor = perto > 0.5f ? 0xBFF8FF : 0x4AE8FF;
                    for (int k = 0; k < 3; k++)
                        d.caixa(mul(q, T(l * c[0], c[1], z), RZ(k * 60f)), -RH * 0.86f, -RH * 0.5f, -0.06f, RH * 0.86f, RH * 0.5f, 0.06f, cor, a, true);
                    if (aparece < 1f && aparece > 0f) ponto(d, q, l * c[0], c[1], z - 0.2f, 0.4f, 0xFFFFFF, 1f - aparece, true);
                }
                if (monta >= 0f) ponto(d, b, l * (2.5f + monta * 23f), 20f, COSTAS, 0.6f, 0xFFFFFF, 0.9f, true);
                for (int i = 0; i < 4; i++) {
                    float f = fr(t * 0.6f + i / 4f);
                    float[] c = hexes[(int) (rnd(i, l + 61 + (int) (t * 0.6f + i / 4f)) * hexes.length)];
                    ponto(d, c[0] < PULSO_X ? b : h, l * c[0], c[1] + f * 3f, zDe(c[0] >= PULSO_X) - 0.3f - f, 0.25f, 0x8AF4FF, 1f - f, true);
                }
            }
        }
    }

    /** Asas de corvo: plumagem preta com brilho azulado, pontas abertas como dedos; de vez em quando chacoalham e soltam penas */
    static final class AsaCorvo extends Asa {
        Parte solta;
        static final int PRETO = 0x14141B, PRETO2 = 0x1C1F2C, AZUL = 0x34405E, AZUL2 = 0x2A3350;

        @Override
        Parte[] lado(int l) {
            Parte[] p = novo(l);
            plumagem(p, l, PRETO2, AZUL2, PRETO, PRETO2, PRETO, 0x181A24, PRETO2, AZUL, 0x101016);
            return p;
        }

        @Override
        void extra() {
            Parte s = solta = new Parte(0, 0, 0);
            penaBoa(s, new float[]{0, 0, 0}, new float[]{0, -4.2f, 0}, 1.5f, 0.25f, PRETO2, PRETO, PRETO, AZUL);
        }

        @Override
        void tudo(Destino d, float[] r, float t) {
            float sacode = acao(t, 7f, 1.0f, 2f);
            float abre = 18f + 16f * sen(t * 1.9) + (sacode >= 0f ? 7f * sen(t * 30) : 0f);
            for (int l = -1; l <= 1; l += 2) {
                float[] b = braco(r, l, abre, 3f * sen(t * 1.2) + (sacode >= 0f ? 5f * sen(t * 26) : 0f));
                float[] h = mao(b, l, 12f * Math.max(0f, -sen(t * 1.9)));
                d.parte(l < 0 ? D[0] : E[0], b);
                d.parte(l < 0 ? D[1] : E[1], h);
                for (int k = NSEC; k < NPEN; k += 2) {
                    float bri = (float) Math.pow(Math.max(0f, sen(t * 1.5 - k * 0.5)), 10);
                    if (bri > 0.05f) {
                        float z = zDe(true) - 0.25f;
                        fio(d, h, new float[]{l * PA[k][0], PA[k][1], z}, new float[]{l * (PA[k][0] + (PB[k][0] - PA[k][0]) * 0.85f), PA[k][1] + (PB[k][1] - PA[k][1]) * 0.85f, z}, 0.16f, 0x6A84C0, 0.6f * bri);
                    }
                }
            }
            float desde = fr((t - 2f) / 7f) * 7f;
            if (desde < 4.5f)
                for (int i = 0; i < 4; i++) {
                    float f = lim((desde - i * 0.12f) / 4.2f);
                    if (f <= 0f || f >= 1f) continue;
                    float lx = (i % 2 == 0 ? -1 : 1) * (6f + i * 2.5f) + sen(t * 2 + i) * 2f * f;
                    d.parte(solta, mul(T(lx, 20f - f * 19f + i * 0.5f, -5f - f * 4f), RZ(sen(t * 3 + i) * 55f), RY(t * 80f + i * 90)));
                }
        }
    }

    // =====================================================================
    // CHAPEUS (presos na cabeca: topo y=32, lados x/z = +-4)
    // =====================================================================

    /** ponto num quadrado arredondado (em volta da cabeca): a = angulo, h = meia largura */
    static float[] sq(double a, float h) {
        double c = Math.cos(a), s = Math.sin(a);
        return new float[]{h * (float) (Math.signum(c) * Math.pow(Math.abs(c), 0.35)), h * (float) (Math.signum(s) * Math.pow(Math.abs(s), 0.35))};
    }

    abstract static class Chapeu extends Pet {
        @Override
        void desenhar(Destino d, float t) {
            d.membro(CABECA);
            tudo(d, t);
            d.membro(CORPO);
        }

        abstract void tudo(Destino d, float t);

        @Override
        void cartao(Destino d, float t) {
            desenhar(d, t);
        }

        @Override
        float[] ancora() {
            return new float[]{0, 32, 0};
        }
    }

    /** Coroa de gelo: aro de gelo com espinhos de cristal, joia azul, brilho de geada girando, estrelinhas nas pontas e neve */
    static final class ChGelo extends Chapeu {
        Parte coroa;
        static final float[][] ESP = {{0, 5.6f}, {0.32f, 3.0f}, {0.62f, 4.1f}, {0.93f, 3.2f}, {1.25f, 3.9f}, {1.57f, 3.4f}, {1.89f, 3.9f}, {2.2f, 3.2f},
                {2.51f, 4.1f}, {2.82f, 3.0f}, {3.14f, 4.6f}};
        float[][] pontas;

        @Override
        void montar() {
            Parte p = coroa = new Parte(0, 32, 0);
            int[] gelo = {0xA8E2F8, 0x8FD4F2, 0xC8F0FF, 0x9ADCF4};
            int n = 0;
            for (int s = 0; s < 4; s++)
                for (int i = 0; i < 9; i++, n++) {
                    float a = -4.5f + i, b = a + 1f;
                    float[][] q = {{a, 4.15f, b, 4.75f}, {a, -4.75f, b, -4.15f}, {4.15f, a, 4.75f, b}, {-4.75f, a, -4.15f, b}};
                    float[] r = q[s];
                    p.bloco(I(), r[0], 30.9f, r[1], r[2], 32.6f, r[3], gelo[(n * 7 + i) % 4]);
                    p.bloco(I(), r[0] - 0.02f, 30.5f, r[1] - 0.02f, r[2] + 0.02f, 30.95f, r[3] + 0.02f, 0x5AA8D8);
                    p.bloco(I(), r[0] - 0.02f, 32.6f, r[1] - 0.02f, r[2] + 0.02f, 32.9f, r[3] + 0.02f, i % 2 == 0 ? 0xEAFBFF : 0xD0F2FF);
                }
            pontas = new float[ESP.length * 2 - 2][];
            int k = 0;
            for (int i = 0; i < ESP.length; i++)
                for (int s = -1; s <= 1; s += 2) {
                    if ((i == 0 || i == ESP.length - 1) && s > 0) continue;
                    double a = Math.PI / 2 + s * ESP[i][0];
                    float[] c = sq(a, 4.45f);
                    float h = ESP[i][1];
                    float[] m = mul(T(c[0], 32.6f, c[1]), RY(graus(Math.atan2(c[0], c[1]))), RX(10f));
                    float[] w = {1.5f, 1.15f, 0.8f, 0.45f};
                    int[] cc = {0x9ADCF4, 0xBDEBFA, 0xDDF7FF, 0xFFFFFF | BRILHO};
                    float y = 0;
                    for (int j = 0; j < 4; j++) {
                        float hh = h * (j == 3 ? 0.18f : (j == 0 ? 0.36f : 0.23f));
                        p.bloco(m, -w[j] / 2f, y, -w[j] / 2f * 0.8f, w[j] / 2f, y + hh, w[j] / 2f * 0.8f, cc[j]);
                        if (j < 3) p.bloco(m, -w[j] / 2f - 0.02f, y, w[j] * 0.15f, -w[j] / 2f + 0.25f, y + hh, w[j] / 2f * 0.8f + 0.02f, 0xEAFBFF);
                        y += hh;
                    }
                    pontas[k++] = new float[]{px(m, 0, y, 0), py(m, 0, y, 0), pz(m, 0, y, 0), h, (float) a};
                }
            rb(p, 0, 31.75f, 4.85f, 1.5f, 1.7f, 0.6f, 0x2A6FE0, 0.35f);
            bx(p, 0, 31.75f, 5.18f, 0.7f, 0.8f, 0.1f, 0x6AB8FF | BRILHO);
            bx(p, -0.25f, 32.1f, 5.2f, 0.25f, 0.25f, 0.1f, 0xFFFFFF | BRILHO);
            for (int s = -1; s <= 1; s += 2) {
                rb(p, s * 2.6f, 31.75f, 4.82f, 0.8f, 0.8f, 0.4f, 0x6AB8FF, 0.2f);
                bx(p, s * 4.85f, 31.75f, 0, 0.4f, 1.0f, 1.0f, 0x2A6FE0);
            }
            for (int i = 0; i < 14; i++) {
                double a = i / 14.0 * Math.PI * 2 + 0.1;
                float[] c = sq(a, 4.5f);
                if (c[1] > 3.5f && Math.abs(c[0]) < 2.5f) continue;
                float len = 0.6f + 0.9f * rnd(i, 3);
                bx(p, c[0], 30.5f - len / 2f, c[1], 0.38f, len, 0.38f, 0xCFF3FF);
                bx(p, c[0], 30.5f - len - 0.15f, c[1], 0.2f, 0.3f, 0.2f, 0xFFFFFF | BRILHO);
            }
        }

        @Override
        void tudo(Destino d, float t) {
            d.parte(coroa, I());
            for (int i = 0; i < pontas.length; i++) {
                float[] p = pontas[i];
                float brilho = (float) Math.pow(Math.max(0f, sen(t * 1.8 - p[4])), 10);
                if (brilho > 0.03f) {
                    float[] m = mul(T(p[0], 32.6f, p[2]), RY(graus(Math.atan2(p[0], p[2]))), RX(10f));
                    d.caixa(m, -0.8f, 0, -0.65f, 0.8f, p[3] * 0.95f, 0.65f, 0xFFFFFF, 0.5f * brilho, true);
                }
                float tw = fr(t * 0.6f + rnd(i, 7));
                if (tw < 0.18f) {
                    float s = sino(tw / 0.18f);
                    d.caixa(T(p[0], p[1] + 0.3f, p[2]), -0.9f * s, -0.12f, -0.12f, 0.9f * s, 0.12f, 0.12f, 0xFFFFFF, 0.95f, true);
                    d.caixa(T(p[0], p[1] + 0.3f, p[2]), -0.12f, -0.9f * s, -0.12f, 0.12f, 0.9f * s, 0.12f, 0xFFFFFF, 0.95f, true);
                }
            }
            for (int i = 0; i < 12; i++) {
                float f = fr(t * 0.22f + rnd(i, 11));
                double a = rnd(i, 12) * Math.PI * 2 + t * 0.3;
                float r = 4.8f + 2.2f * rnd(i, 13);
                ponto(d, I(), r * cos(a) + sen(t * 1.3 + i) * 0.5f, 39f - f * 13f, r * sen(a), 0.16f + 0.06f * rnd(i, 14), 0xFFFFFF, 0.9f * sino(f), true);
            }
            float sopro = acao(t, 7f, 1.6f, 1f);
            if (sopro >= 0f)
                for (int i = 0; i < 20; i++) {
                    double a = i / 20.0 * Math.PI * 2;
                    float r = 4.6f + sopro * 5f;
                    ponto(d, I(), r * cos(a), 31.5f + sopro * 1.5f, r * sen(a), 0.5f + sopro * 0.7f, 0xDDF7FF, 0.35f * (1f - sopro), false);
                }
        }
    }

    /** Capuz do ceifador: capuz de pano escuro com dobras, rosto na sombra e olhos vermelhos brilhando; barra rasgada balancando e fumaca */
    static final class ChCeifador extends Chapeu {
        Parte capuz, bico, gola;
        Parte[] franja;
        static final int PANO = 0x1E1A26, DOBRA = 0x141118, BORDA = 0x2C2636;

        @Override
        void montar() {
            Parte p = capuz = new Parte(0, 32, 0);
            p.bloco(I(), -4.8f, 32.2f, -4.9f, 4.8f, 32.9f, 4.7f, PANO);
            p.bloco(I(), -4.35f, 32.9f, -4.6f, 4.35f, 33.5f, 4.3f, PANO);
            p.bloco(I(), -3.6f, 33.5f, -4.0f, 3.6f, 34.0f, 3.5f, BORDA);
            for (int s = -1; s <= 1; s += 2) {
                p.bloco(I(), s * 4.8f - (s > 0 ? 0.4f : 0f), 22.4f, -5.1f, s * 4.8f + (s > 0 ? 0f : 0.4f), 25.2f, 4.9f, DOBRA);
                p.bloco(I(), s * 3.3f - (s > 0 ? 0.9f : 0f), 29.9f, 4.0f, s * 3.3f + (s > 0 ? 0f : 0.9f), 30.6f, 5.1f, BORDA);
                p.bloco(I(), s * 2.4f - (s > 0 ? 1.0f : 0f), 30.25f, 4.0f, s * 2.4f + (s > 0 ? 0f : 1.0f), 30.6f, 5.1f, BORDA);
            }
            for (int s = -1; s <= 1; s += 2) {
                p.bloco(I(), s * 4.2f, 22.8f, -4.9f, s * 4.85f, 32.2f, 4.7f, PANO);
                for (int k = 0; k < 4; k++) {
                    float z = -3.6f + k * 2.3f;
                    p.bloco(I(), s * 4.85f - (s > 0 ? 0 : 0.1f), 23.2f, z - 0.3f, s * 4.85f + (s > 0 ? 0.1f : 0), 31.5f - k * 0.6f, z + 0.3f, DOBRA);
                }
                p.bloco(I(), s * 3.3f, 22.8f, 4.0f, s * 4.85f, 32.2f, 4.85f, BORDA);
                p.bloco(I(), s * 3.15f, 23.4f, 4.6f, s * 3.45f, 31.3f, 4.95f, 0x3A3348);
            }
            p.bloco(I(), -4.85f, 22.2f, -4.95f, 4.85f, 32.2f, -4.3f, PANO);
            for (int k = 0; k < 4; k++) {
                float x = -3.3f + k * 2.2f;
                p.bloco(I(), x - 0.3f, 22.6f, -5.05f, x + 0.3f, 31.6f, -4.9f, DOBRA);
            }
            p.bloco(I(), -4.85f, 30.6f, 4.0f, 4.85f, 33.3f, 5.1f, BORDA);
            p.bloco(I(), -4.6f, 30.3f, 5.1f, 4.6f, 32.9f, 6.0f, PANO);
            p.bloco(I(), -4.2f, 30.0f, 6.0f, 4.2f, 32.2f, 6.6f, BORDA);
            p.bloco(I(), -3.3f, 29.9f, 6.5f, 3.3f, 30.4f, 6.75f, 0x3A3348);
            for (int s = -1; s <= 1; s += 2) {
                p.bloco(I(), s * 3.5f - (s > 0 ? 0 : 1.2f), 23.6f, 4.9f, s * 3.5f + (s > 0 ? 1.2f : 0), 30.6f, 5.9f, PANO);
                p.bloco(I(), s * 3.4f - (s > 0 ? 0 : 0.5f), 24.0f, 5.9f, s * 3.4f + (s > 0 ? 0.5f : 0), 30.2f, 6.5f, BORDA);
                p.bloco(I(), s * 3.4f - (s > 0 ? 0 : 0.25f), 24.2f, 6.45f, s * 3.4f + (s > 0 ? 0.25f : 0), 29.9f, 6.7f, 0x3A3348);
            }
            Parte b = bico = new Parte(0, 33.4f, -3.5f);
            b.seg(new float[]{0, 33.4f, -3.0f}, new float[]{0, 33.9f, -5.2f}, 2.4f, PANO);
            b.seg(new float[]{0, 33.9f, -5.2f}, new float[]{0, 33.2f, -6.8f}, 1.7f, PANO);
            b.seg(new float[]{0, 33.2f, -6.8f}, new float[]{0, 31.8f, -7.6f}, 1.1f, DOBRA);
            b.seg(new float[]{0, 31.8f, -7.6f}, new float[]{0, 30.6f, -7.8f}, 0.6f, DOBRA);
            Parte g = gola = new Parte(0, 24, 0);
            g.bloco(I(), -4.4f, 22.2f, -2.75f, 4.4f, 24.6f, 2.75f, PANO);
            g.bloco(I(), -4.5f, 24.0f, -2.85f, 4.5f, 24.7f, 2.85f, BORDA);
            for (int k = 0; k < 6; k++) {
                float y1 = 22.4f - k * 0.85f, y0 = y1 - 0.85f, w = 4.2f - k * 0.68f;
                g.bloco(I(), -w, y0, 2.05f, w, y1, 2.4f, k % 2 == 0 ? PANO : DOBRA);
                g.bloco(I(), -w - 0.02f, y0, 2.38f, -w + 0.45f, y1, 2.5f, BORDA);
                g.bloco(I(), w - 0.45f, y0, 2.38f, w + 0.02f, y1, 2.5f, BORDA);
            }
            g.bloco(I(), -4.3f, 17.6f, -2.45f, 4.3f, 22.4f, -2.05f, PANO);
            for (int k = 0; k < 4; k++) g.bloco(I(), -3.2f + k * 2.1f - 0.25f, 17.8f, -2.55f, -3.2f + k * 2.1f + 0.25f, 22.2f, -2.4f, DOBRA);
            g.bloco(I(), -0.7f, 22.6f, 2.5f, 0.7f, 24.0f, 2.95f, 0x8A8070);
            g.bloco(I(), -0.35f, 22.95f, 2.9f, 0.35f, 23.65f, 3.05f, 0x5A5248);
            franja = new Parte[9];
            for (int i = 0; i < franja.length; i++) {
                float x = -4.0f + i * 1.0f;
                Parte f = franja[i] = new Parte(x, 17.7f, -2.25f);
                float len = 1.4f + 1.6f * rnd(i, 5);
                f.bloco(I(), x - 0.48f, 17.7f - len, -2.42f, x + 0.48f, 17.8f, -2.08f, i % 2 == 0 ? PANO : DOBRA);
                f.bloco(I(), x - 0.25f, 17.7f - len - 0.6f, -2.42f, x + 0.2f, 17.7f - len, -2.08f, DOBRA);
            }
        }

        @Override
        void desenhar(Destino d, float t) {
            d.membro(TRONCO);
            d.parte(gola, I());
            for (int i = 0; i < franja.length; i++)
                d.parte(franja[i], giro(franja[i], -8f - 10f * sen(t * 2.2 + i * 0.9) - 6f * sen(t * 5.1 + i * 2), 0, 3f * sen(t * 1.7 + i)));
            for (int i = 0; i < 6; i++) {
                float f = fr(t * 0.4f + i / 6f);
                ponto(d, I(), -4f + 8f * rnd(i, 21) + f * 1.5f, 15.5f - f * 4f, -2.6f - f * 1.5f, 0.6f + f * 0.9f, 0x241C2E, 0.5f * (1f - f), false);
            }
            d.membro(CABECA);
            tudo(d, t);
            d.membro(CORPO);
        }

        @Override
        void tudo(Destino d, float t) {
            d.parte(capuz, I());
            d.parte(bico, giro(bico, 4f * sen(t * 1.3), 6f * sen(t * 0.9), 0));
            d.caixa(I(), -3.3f, 23.6f, 4.02f, 3.3f, 30.5f, 4.12f, 0x050308, 0.88f, false);
            d.caixa(I(), -3.4f, 23.8f, 4.9f, 3.4f, 30.3f, 5.0f, 0x050308, 0.35f, false);
            float pisca = piscando(t, 0.4f) ? 0.15f : 1f;
            float pulso = 0.75f + 0.25f * sen(t * 2.4);
            float olha = 0.5f * sen(t * 0.7);
            for (int s = -1; s <= 1; s += 2) {
                float x = s * 1.55f + olha, y = 27.4f;
                d.caixa(I(), x - 0.75f, y - 0.32f * pisca, 4.14f, x + 0.75f, y + 0.32f * pisca, 4.2f, 0xFF2020, 0.95f, true);
                d.caixa(I(), x - 0.3f, y - 0.14f * pisca, 4.21f, x + 0.3f, y + 0.14f * pisca, 4.25f, 0xFFD0C8, 0.95f, true);
                d.caixa(I(), x - 1.4f, y - 0.9f, 4.13f, x + 1.4f, y + 0.9f, 4.15f, 0xFF1A1A, 0.3f * pulso * pisca, true);
                float f = fr(t * 0.9f + (s > 0 ? 0.5f : 0f));
                ponto(d, I(), x + s * f * 1.2f, y + f * 1.5f, 4.3f + f * 0.8f, 0.14f, 0xFF4A3A, 0.8f * (1f - f) * pisca, true);
            }
            for (int i = 0; i < 10; i++) {
                float f = fr(t * 0.35f + i / 10f);
                float x = (rnd(i, 31) - 0.5f) * 9f, z = rnd(i, 32) < 0.5f ? -4.5f + rnd(i, 33) * 9f : (rnd(i, 34) < 0.5f ? -1f : 1f) * 4.9f;
                float zz = Math.abs(z) > 4.8f ? x * 0.5f : z;
                float xx = Math.abs(z) > 4.8f ? z : x;
                ponto(d, I(), xx * (1f + f * 0.15f), 22.8f - f * 3.5f, zz, 0.55f + f * 1.0f, i % 2 == 0 ? 0x1E1828 : 0x2A2234, 0.5f * (1f - f), false);
            }
            for (int i = 0; i < 3; i++) {
                float f = fr(t * 0.5f + i / 3f);
                float[] q = mul(giro(bico, 4f * sen(t * 1.3), 6f * sen(t * 0.9), 0));
                ponto(d, q, 0, 30.3f - f * 2.5f, -7.8f - f, 0.4f + f * 0.6f, 0x241C2E, 0.45f * (1f - f), false);
            }
        }
    }

    /** Chapeu de bruxa assombrado: aba larga, ponta torta balancando, fivela, vela acesa na aba e um fantasminha dando voltas */
    static final class ChBruxa extends Chapeu {
        Parte chapeu, ponta;
        static final int ROXO = 0x2A1840, ROXO2 = 0x23143A, ROXO3 = 0x3A2258;

        @Override
        void montar() {
            Parte p = chapeu = new Parte(0, 32, 0);
            for (int z = -8; z < 8; z++) {
                float zc = z + 0.5f;
                float w = (float) Math.sqrt(Math.max(0, 7.9f * 7.9f - zc * zc));
                if (w < 0.5f) continue;
                float x = Math.round(w);
                p.bloco(I(), -x, 31.75f, z, x, 32.3f, z + 1, Math.abs(z) % 3 == 0 ? ROXO2 : ROXO);
                p.bloco(I(), -x - 0.02f, 32.3f, z, -x + 1f, 32.6f, z + 1, ROXO3);
                p.bloco(I(), x - 1f, 32.3f, z, x + 0.02f, 32.6f, z + 1, ROXO3);
            }
            p.bloco(I(), -7f, 32.3f, 7.4f, 7f, 32.6f, 7.95f, ROXO3);
            p.bloco(I(), -7f, 32.3f, -7.95f, 7f, 32.6f, -7.4f, ROXO3);
            float[] w = {4.4f, 4.0f, 3.55f, 3.1f, 2.65f, 2.25f, 1.85f};
            float y = 32.3f;
            for (int i = 0; i < w.length; i++) {
                float h = 1.45f, dz = -i * 0.32f;
                p.bloco(I(), -w[i], y, -w[i] + dz, w[i], y + h, w[i] + dz, i % 2 == 0 ? ROXO : ROXO2);
                y += h;
            }
            p.bloco(I(), -4.5f, 32.3f, -4.5f, 4.5f, 33.7f, 4.5f, 0x6A2A9A);
            p.bloco(I(), -1.3f, 32.2f, 4.45f, 1.3f, 33.8f, 4.75f, 0xE0B040);
            p.bloco(I(), -0.7f, 32.6f, 4.6f, 0.7f, 33.4f, 4.85f, 0x6A2A9A);
            p.bloco(I(), -0.15f, 32.7f, 4.7f, 0.15f, 33.3f, 4.95f, 0xC09030);
            p.bloco(I(), 1.2f, 35.2f, 3.7f, 2.8f, 36.6f, 3.98f, 0x4A2A6A);
            for (int k = 0; k < 4; k++) {
                p.bloco(I(), 1.25f + k * 0.42f, 35.1f, 3.9f, 1.45f + k * 0.42f, 35.35f, 4.05f, 0xC8B8A0);
                p.bloco(I(), 1.25f + k * 0.42f, 36.45f, 3.9f, 1.45f + k * 0.42f, 36.7f, 4.05f, 0xC8B8A0);
            }
            p.bloco(I(), -5.9f, 32.3f, 2.6f, -4.7f, 32.6f, 3.8f, 0x5A4A3A);
            p.bloco(I(), -5.7f, 32.6f, 2.8f, -4.9f, 34.8f, 3.6f, 0xEDE6D0);
            p.bloco(I(), -5.75f, 33.6f, 3.55f, -5.4f, 34.6f, 3.68f, 0xFFF8E8);
            p.bloco(I(), -4.95f, 33.2f, 2.85f, -4.82f, 34.4f, 3.15f, 0xFFF8E8);
            p.bloco(I(), -5.33f, 34.8f, 3.13f, -5.27f, 35.25f, 3.27f, 0x2A2A2A);
            Parte q = ponta = new Parte(0, y, -2.2f);
            q.bloco(mul(T(0, y, -2.2f), RX(-18f)), -1.45f, 0, -1.45f, 1.45f, 1.6f, 1.45f, ROXO);
            q.bloco(mul(T(0, y, -2.2f), RX(-18f), T(0, 1.5f, 0), RX(-30f)), -1.05f, 0, -1.05f, 1.05f, 1.5f, 1.05f, ROXO2);
            q.bloco(mul(T(0, y, -2.2f), RX(-18f), T(0, 1.5f, 0), RX(-30f), T(0, 1.4f, 0), RX(-40f)), -0.7f, 0, -0.7f, 0.7f, 1.4f, 0.7f, ROXO);
            q.bloco(mul(T(0, y, -2.2f), RX(-18f), T(0, 1.5f, 0), RX(-30f), T(0, 1.4f, 0), RX(-40f), T(0, 1.3f, 0), RX(-30f)), -0.4f, 0, -0.4f, 0.4f, 1.2f, 0.4f, ROXO3);
            topoY = y;
        }

        float topoY;

        void fantasma(Destino d, float[] m, float t, float boo) {
            float a = 0.78f;
            int b = 0xEEF2FF;
            d.caixa(m, -1.3f, -0.6f, -1.0f, 1.3f, 1.6f, 1.0f, b, a, false);
            d.caixa(m, -0.9f, 1.6f, -0.8f, 0.9f, 2.2f, 0.8f, b, a, false);
            for (int i = 0; i < 3; i++) {
                float x = -0.9f + i * 0.9f, dy = 0.3f * sen(t * 7 + i * 2.1);
                d.caixa(m, x - 0.42f, -1.5f + dy, -0.9f, x + 0.42f, -0.6f, 0.9f, b, a * 0.85f, false);
            }
            float ab = 0.3f + 0.5f * boo;
            for (int s = -1; s <= 1; s += 2)
                d.caixa(m, s * 0.5f - 0.22f, 0.7f, 1.0f, s * 0.5f + 0.22f, 1.25f + 0.2f * boo, 1.08f, 0x14141E, 1f, false);
            d.caixa(m, -0.28f * (1f + boo), 0.05f - ab * 0.5f, 1.0f, 0.28f * (1f + boo), 0.05f + ab * 0.5f, 1.08f, 0x14141E, 1f, false);
            d.caixa(m, -1.7f, -1.0f, -1.3f, 1.7f, 2.4f, 1.3f, 0xB8C8FF, 0.12f, true);
        }

        @Override
        void tudo(Destino d, float t) {
            d.parte(chapeu, I());
            d.parte(ponta, giro(ponta, 8f * sen(t * 1.4), 0, 10f * sen(t * 1.1)));
            float fl = 0.8f + 0.2f * sen(t * 13) + 0.1f * sen(t * 29);
            d.caixa(T(-5.3f, 35.3f, 3.2f), -0.28f * fl, 0, -0.28f * fl, 0.28f * fl, 1.1f * fl, 0.28f * fl, 0xFFB030, 0.95f, true);
            d.caixa(T(-5.3f + 0.08f * sen(t * 17), 35.45f, 3.2f), -0.14f, 0, -0.14f, 0.14f, 0.7f * fl, 0.14f, 0xFFF4B0, 1f, true);
            d.caixa(T(-5.3f, 35.6f, 3.2f), -0.9f, -0.9f, -0.9f, 0.9f, 0.9f, 0.9f, 0xFFA020, 0.12f * fl, true);
            for (int i = 0; i < 3; i++) {
                float f = fr(t * 0.6f + i / 3f);
                ponto(d, I(), -5.3f + sen(t * 2 + i) * 0.4f * f, 36.6f + f * 3f, 3.2f, 0.2f + f * 0.35f, 0x8A8A96, 0.35f * (1f - f), false);
            }
            float boo = sino(acao(t, 9f, 1.2f, 6f));
            double a = t * 0.9;
            float r = 6.8f - 1.5f * boo;
            float gx = r * cos(a), gz = r * sen(a), gy = 36.5f + 0.8f * sen(t * 2.3);
            float[] m = mul(T(gx, gy, gz), RY(graus(-a)), RZ(12f * sen(t * 2.3 + 1)), S(0.85f + 0.35f * boo));
            fantasma(d, m, t, boo);
            for (int i = 0; i < 5; i++) {
                double b = a - 0.15 - i * 0.14;
                ponto(d, I(), r * cos(b), gy - 0.6f + 0.3f * sen(t * 2.3 - i), r * sen(b), 0.35f - i * 0.05f, 0xD8E0FF, 0.25f - i * 0.04f, true);
            }
            float[] pm = mul(giro(ponta, 8f * sen(t * 1.4), 0, 10f * sen(t * 1.1)));
            for (int i = 0; i < 5; i++) {
                float f = fr(t * 0.5f + i / 5f);
                ponto(d, pm, (rnd(i, 61) - 0.5f) * 2f, topoY + 3.4f + f * 2.5f, -5.5f + (rnd(i, 62) - 0.5f) * 2f, 0.14f, i % 2 == 0 ? 0xC88AFF : 0x8AFFC8, 1f - f, true);
            }
        }
    }

    /** Coroa de espinhos de fogo: galhos carbonizados trançados com espinhos em brasa e fogo saindo das pontas; as vezes o fogo explode mais alto */
    static final class ChFogo extends Chapeu {
        Parte coroa;
        float[][] pontas;

        @Override
        void montar() {
            Parte p = coroa = new Parte(0, 32, 0);
            int n = 72;
            for (int fio = 0; fio < 2; fio++) {
                float[] ant = null;
                for (int i = 0; i <= n; i++) {
                    double a = i / (double) n * Math.PI * 2;
                    double ph = a * 7 + fio * Math.PI;
                    float[] c = sq(a, 4.55f + 0.3f * (float) Math.cos(ph));
                    float[] q = {c[0], 31.6f + 0.55f * (float) Math.sin(ph), c[1]};
                    if (ant != null) p.seg(ant, q, 0.62f, (i + fio) % 5 == 0 ? 0x4A2C1C : (fio == 0 ? 0x2A1A14 : 0x3A2418));
                    if (i % 9 == 4) bx(p, q[0], q[1], q[2], 0.3f, 0.3f, 0.3f, 0xFF6A1A | BRILHO);
                    ant = q;
                }
            }
            int k = 0;
            pontas = new float[16][];
            for (int i = 0; i < 16; i++) {
                double a = Math.PI / 2 + i / 16.0 * Math.PI * 2;
                float[] c = sq(a, 4.6f);
                boolean alto = i % 2 == 0;
                float h = alto ? (i == 0 ? 4.2f : 3.0f + 0.6f * rnd(i, 4)) : 1.8f;
                double out = alto ? 0.25 : 0.9;
                float nx = c[0] / 4.6f, nz = c[1] / 4.6f;
                float[] b = {c[0], 31.9f, c[1]};
                float[] m1 = {c[0] + nx * (float) out * h * 0.45f, 31.9f + h * 0.5f, c[1] + nz * (float) out * h * 0.45f};
                float[] e = {c[0] + nx * (float) out * h, 31.9f + h, c[1] + nz * (float) out * h};
                p.seg(b, m1, 0.75f, 0x2A1A14);
                p.seg(m1, e, 0.42f, 0x3A2418);
                p.seg(new float[]{(m1[0] + e[0]) / 2f, (m1[1] + e[1]) / 2f, (m1[2] + e[2]) / 2f}, e, 0.3f, 0xFF7A1A | BRILHO);
                bx(p, e[0], e[1], e[2], 0.2f, 0.2f, 0.2f, 0xFFE070 | BRILHO);
                if (alto) {
                    float[] s1 = {m1[0] - nz * 0.9f, m1[1] + 0.4f, m1[2] + nx * 0.9f};
                    p.seg(m1, s1, 0.25f, 0x3A2418);
                    bx(p, s1[0], s1[1], s1[2], 0.14f, 0.14f, 0.14f, 0xFF7A1A | BRILHO);
                }
                pontas[k++] = new float[]{e[0], e[1], e[2], alto ? 1 : 0};
            }
        }

        @Override
        void tudo(Destino d, float t) {
            d.parte(coroa, I());
            float explode = plato(acao(t, 6f, 1.4f, 2f), 0.15f, 0.5f);
            for (int i = 0; i < pontas.length; i++) {
                float[] p = pontas[i];
                int n = p[3] > 0 ? 4 : 2;
                float alt = (p[3] > 0 ? 3.2f : 1.8f) * (1f + 1.2f * explode);
                for (int j = 0; j < n; j++) {
                    float f = fr(t * (1.6f + 0.3f * rnd(i, 5)) + j / (float) n + rnd(i, 6));
                    int cor = f < 0.25f ? 0xFFF0A0 : (f < 0.55f ? 0xFFA01A : (f < 0.8f ? 0xFF5A10 : 0xC82A08));
                    ponto(d, I(), p[0] + sen(t * 6 + i + j) * 0.25f * f, p[1] + f * alt, p[2] + cos(t * 5 + i * 2 + j) * 0.25f * f,
                            0.42f * (1f - f * 0.75f) * (1f + 0.4f * explode), cor, 0.95f * (1f - f * 0.7f), true);
                }
            }
            for (int i = 0; i < 26; i++) {
                double a = i / 26.0 * Math.PI * 2 + t * 0.2;
                float[] c = sq(a, 4.6f);
                float f = fr(t * 2.2f + rnd(i, 8));
                ponto(d, I(), c[0], 32.2f + f * (1.4f + 1.6f * explode), c[1], 0.3f * (1f - f) + 0.08f, f < 0.4f ? 0xFFB02A : 0xFF5A10, 0.85f * (1f - f), true);
            }
            for (int i = 0; i < 8; i++) {
                float f = fr(t * 0.45f + i / 8f);
                double a = rnd(i, 9) * Math.PI * 2 + f * 2;
                float r = 3f + 3f * rnd(i, 10) + f * 1.5f;
                ponto(d, I(), r * cos(a), 33f + f * 9f, r * sen(a), 0.12f, 0xFFD060, 1f - f, true);
            }
            float g = 0.5f + 0.5f * sen(t * 3);
            d.caixa(I(), -5.2f, 30.8f, -5.2f, 5.2f, 33.2f, 5.2f, 0xFF5A10, 0.06f + 0.06f * g + 0.1f * explode, true);
        }
    }

    /** Elmo viking: capacete de aco com reforcos de bronze e rebites, protetor de nariz, chifres curvos, pelo nas costas, tranças balancando e um brilho de metal passando */
    static final class ChViking extends Chapeu {
        Parte elmo;
        Parte[] tranca;
        float[][][] chifres;

        @Override
        void montar() {
            Parte p = elmo = new Parte(0, 32, 0);
            int ACO = 0x8A9098, ACO2 = 0x7A8088, ACO3 = 0xA8AEB6, BRONZE = 0xB8862A, BRONZE2 = 0x8A6420;
            p.bloco(I(), -4.45f, 30.4f, -4.45f, 4.45f, 32.6f, 4.45f, ACO);
            p.bloco(I(), -3.9f, 32.6f, -3.9f, 3.9f, 33.7f, 3.9f, ACO2);
            p.bloco(I(), -2.9f, 33.7f, -2.9f, 2.9f, 34.4f, 2.9f, ACO);
            p.bloco(I(), -1.6f, 34.4f, -1.6f, 1.6f, 34.8f, 1.6f, ACO3);
            for (int s = -1; s <= 1; s += 2) {
                p.bloco(I(), s * 4.46f - 0.05f, 31.0f, -4.46f, s * 4.46f + 0.05f, 32.4f, -3.2f, ACO3);
                p.bloco(I(), -3.4f, 32.65f, s * 3.92f - 0.05f, -1.5f, 33.5f, s * 3.92f + 0.05f, ACO3);
            }
            p.bloco(I(), -0.45f, 30.4f, -4.6f, 0.45f, 35.0f, 4.6f, BRONZE);
            p.bloco(I(), -4.6f, 30.4f, -0.45f, 4.6f, 35.0f, 0.45f, BRONZE);
            p.bloco(I(), -0.45f, 33.7f, -3.0f, 0.45f, 34.85f, 3.0f, BRONZE);
            p.bloco(I(), -3.0f, 33.7f, -0.45f, 3.0f, 34.85f, 0.45f, BRONZE);
            p.bloco(I(), -4.6f, 29.6f, -4.6f, 4.6f, 30.7f, 4.6f, BRONZE);
            p.bloco(I(), -4.62f, 29.5f, -4.62f, 4.62f, 29.75f, 4.62f, BRONZE2);
            for (int i = 0; i < 24; i++) {
                double a = i / 24.0 * Math.PI * 2;
                float[] c = sq(a, 4.66f);
                bx(p, c[0], 30.15f, c[1], 0.32f, 0.32f, 0.32f, 0xE6D08A);
            }
            for (int k = 0; k < 4; k++) {
                bx(p, 0, 31.2f + k * 0.9f, 4.62f, 0.3f, 0.3f, 0.2f, 0xE6D08A);
                bx(p, 0, 31.2f + k * 0.9f, -4.62f, 0.3f, 0.3f, 0.2f, 0xE6D08A);
            }
            p.bloco(I(), -0.5f, 26.4f, 4.5f, 0.5f, 29.6f, 4.95f, ACO2);
            p.bloco(I(), -0.32f, 26.2f, 4.75f, 0.32f, 29.4f, 5.05f, ACO3);
            for (int s = -1; s <= 1; s += 2) {
                p.bloco(I(), s * 1.0f - 1.3f, 28.6f, 4.5f, s * 1.0f + 1.3f, 29.65f, 4.9f, ACO2);
                p.bloco(I(), s * 3.9f - 0.3f, 27.8f, 4.5f, s * 3.9f + 0.3f, 29.6f, 4.85f, ACO2);
            }
            for (int i = 0; i < 18; i++) {
                double a = Math.PI * 1.5 + (i / 17.0 - 0.5) * Math.PI * 0.8;
                float[] c = sq(a, 4.75f);
                float l = 0.9f + 0.7f * rnd(i, 7);
                p.bloco(I(), c[0] - 0.65f, 29.5f - l, c[1] - 0.65f, c[0] + 0.65f, 29.9f, c[1] + 0.65f, i % 3 == 0 ? 0x6A4A2E : (i % 3 == 1 ? 0x5A3E26 : 0x7A5636));
            }
            chifres = new float[2][][];
            for (int s = -1; s <= 1; s += 2) {
                float[][] h = {{s * 4.3f, 31.4f, 0.4f}, {s * 6.0f, 31.9f, 0.7f}, {s * 7.5f, 33.1f, 1.0f}, {s * 8.3f, 34.9f, 1.3f}, {s * 8.4f, 36.8f, 1.7f},
                        {s * 7.9f, 38.4f, 2.1f}, {s * 7.1f, 39.4f, 2.5f}};
                float[] g = {1.9f, 1.65f, 1.4f, 1.15f, 0.9f, 0.6f};
                for (int i = 0; i < h.length - 1; i++) {
                    p.seg(h[i], h[i + 1], g[i], i >= 4 ? 0x6A5A48 : (i % 2 == 0 ? 0xE8DCC0 : 0xD8CBA8));
                    if (i < 4) {
                        float[] m = {(h[i][0] + h[i + 1][0]) / 2f, (h[i][1] + h[i + 1][1]) / 2f, (h[i][2] + h[i + 1][2]) / 2f};
                        p.seg(new float[]{m[0] - (h[i + 1][0] - h[i][0]) * 0.06f, m[1] - (h[i + 1][1] - h[i][1]) * 0.06f, m[2]},
                                new float[]{m[0] + (h[i + 1][0] - h[i][0]) * 0.06f, m[1] + (h[i + 1][1] - h[i][1]) * 0.06f, m[2]}, g[i] + 0.15f, 0xC8B890);
                    }
                }
                rb(p, s * 4.6f, 31.4f, 0.4f, 1.0f, 2.4f, 2.4f, BRONZE, 0.3f);
                for (int k = -1; k <= 1; k += 2) bx(p, s * 4.85f, 31.4f + k * 0.7f, 0.4f, 0.25f, 0.3f, 0.3f, 0xE6D08A);
                chifres[s < 0 ? 0 : 1] = h;
            }
            tranca = new Parte[2];
            for (int s = -1; s <= 1; s += 2) {
                Parte b = tranca[s < 0 ? 0 : 1] = new Parte(s * 3.0f, 28.8f, -4.2f);
                for (int i = 0; i < 6; i++) {
                    float y = 28.4f - i * 1.05f;
                    float off = (i % 2 == 0 ? 0.25f : -0.25f);
                    b.bloco(I(), s * 3.0f - 0.6f + off, y - 0.95f, -4.75f, s * 3.0f + 0.6f + off, y, -3.65f, i % 2 == 0 ? 0xE0B858 : 0xC89A40);
                }
                b.bloco(I(), s * 3.0f - 0.7f, 22.1f, -4.8f, s * 3.0f + 0.7f, 22.6f, -3.6f, 0x8A3A2A);
                b.bloco(I(), s * 3.0f - 0.45f, 21.0f, -4.6f, s * 3.0f + 0.45f, 22.1f, -3.8f, 0xD8AE50);
            }
        }

        @Override
        void tudo(Destino d, float t) {
            d.parte(elmo, I());
            for (int s = 0; s < 2; s++)
                d.parte(tranca[s], giro(tranca[s], -6f - 5f * sen(t * 1.8 + s), 0, 4f * sen(t * 1.3 + s * 2)));
            float brilho = acao(t, 5f, 1.1f, 1f);
            if (brilho >= 0f) {
                float x = -6f + brilho * 12f;
                d.caixa(mul(T(x, 32.5f, 0), RZ(-25f)), -0.4f, -3f, -4.75f, 0.4f, 3f, 4.75f, 0xFFFFFF, 0.38f * sino(brilho), true);
                for (int s = 0; s < 2; s++) {
                    float[][] h = chifres[s];
                    int i = Math.min(h.length - 2, (int) (brilho * (h.length - 1)));
                    float u = brilho * (h.length - 1) - i;
                    ponto(d, I(), h[i][0] + (h[i + 1][0] - h[i][0]) * u, h[i][1] + (h[i + 1][1] - h[i][1]) * u + 0.6f, h[i][2] + (h[i + 1][2] - h[i][2]) * u + 0.4f,
                            0.28f, 0xFFFFFF, 0.9f * sino(brilho), true);
                }
            }
        }
    }

    /** Coroa de flores: ramo trancado com folhas e flores de varias cores que abrem e fecham em ondas; borboletas voam em volta e pousam nas flores */
    static final class ChFlores extends Chapeu {
        Parte ramo, miolo, borb;
        Parte[] petalas;
        Parte[][] asinhas;
        static final int[] CORES = {0xF29AB8, 0xF4F4F0, 0xF5D04A, 0xB89AE8, 0xF07A5A, 0x7AB8F0};
        float[][] flores;

        @Override
        void montar() {
            Parte p = ramo = new Parte(0, 32, 0);
            int n = 64;
            for (int f = 0; f < 2; f++) {
                float[] ant = null;
                for (int i = 0; i <= n; i++) {
                    double a = i / (double) n * Math.PI * 2;
                    double ph = a * 6 + f * Math.PI;
                    float[] c = sq(a, 4.5f + 0.25f * (float) Math.cos(ph));
                    float[] q = {c[0], 31.4f + 0.45f * (float) Math.sin(ph), c[1]};
                    if (ant != null) p.seg(ant, q, 0.5f, f == 0 ? 0x3A7A2A : 0x2E6422);
                    ant = q;
                }
            }
            for (int i = 0; i < 22; i++) {
                double a = (i + 0.5) / 22.0 * Math.PI * 2;
                float[] c = sq(a, 4.75f);
                float nx = c[0] / 4.75f, nz = c[1] / 4.75f;
                float[] m = mul(T(c[0], 31.2f + (i % 2) * 0.5f, c[1]), RY(graus(Math.atan2(nx, nz))), RX(i % 2 == 0 ? 55f : 110f), RZ((i % 3 - 1) * 25f));
                p.bloco(m, -0.55f, 0, -0.12f, 0.55f, 1.5f, 0.12f, i % 2 == 0 ? 0x4A9A34 : 0x3A8A2C);
                p.bloco(m, -0.32f, 1.5f, -0.12f, 0.32f, 2.0f, 0.12f, 0x5AAA3E);
                p.bloco(m, -0.08f, 0.1f, -0.16f, 0.08f, 1.7f, 0.16f, 0x7AC85A);
            }
            petalas = new Parte[CORES.length];
            for (int c = 0; c < CORES.length; c++) {
                Parte q = petalas[c] = new Parte(0, 0, 0);
                q.bloco(I(), -0.45f, 0.1f, -0.12f, 0.45f, 1.2f, 0.12f, CORES[c]);
                q.bloco(I(), -0.3f, 1.2f, -0.12f, 0.3f, 1.6f, 0.12f, CORES[c]);
                q.bloco(I(), -0.12f, 0.15f, 0.12f, 0.12f, 0.9f, 0.16f, mistura(CORES[c], 0xFFFFFF, 0.45f));
            }
            Parte m = miolo = new Parte(0, 0, 0);
            m.bloco(I(), -0.5f, -0.5f, -0.2f, 0.5f, 0.5f, 0.45f, 0xE8A82A);
            m.bloco(I(), -0.25f, -0.25f, 0.45f, 0.25f, 0.25f, 0.55f, 0x8A5A1A);
            flores = new float[9][];
            for (int i = 0; i < 9; i++) {
                double a = Math.PI / 2 + i / 9.0 * Math.PI * 2;
                float[] c = sq(a, 4.85f);
                flores[i] = new float[]{c[0], 32.1f + (i % 2) * 0.4f, c[1], graus(Math.atan2(c[0], c[1])), i % CORES.length};
            }
            Parte b = borb = new Parte(0, 0, 0);
            b.bloco(I(), -0.15f, -0.15f, -0.7f, 0.15f, 0.15f, 0.7f, 0x2A2A2A);
            b.seg(new float[]{0.05f, 0.1f, 0.65f}, new float[]{0.35f, 0.6f, 1.1f}, 0.07f, 0x2A2A2A);
            b.seg(new float[]{-0.05f, 0.1f, 0.65f}, new float[]{-0.35f, 0.6f, 1.1f}, 0.07f, 0x2A2A2A);
            asinhas = new Parte[2][2];
            int[][] cb = {{0xF28A1A, 0x2A1A0A}, {0x5AB8F0, 0x1A2A4A}};
            for (int k = 0; k < 2; k++)
                for (int s = 0; s < 2; s++) {
                    int l = s == 0 ? -1 : 1;
                    Parte w = asinhas[k][s] = new Parte(0, 0, 0);
                    w.bloco(I(), l * 0.15f, -0.05f, -0.1f, l * 1.5f, 0.05f, 1.1f, cb[k][0]);
                    w.bloco(I(), l * 0.15f, -0.05f, -0.9f, l * 1.1f, 0.05f, -0.1f, cb[k][0]);
                    w.bloco(I(), l * 1.25f, -0.07f, 0.6f, l * 1.55f, 0.07f, 1.15f, cb[k][1]);
                    w.bloco(I(), l * 0.7f, -0.07f, 0.3f, l * 0.95f, 0.07f, 0.55f, 0xFFFFFF);
                }
        }

        static int mistura(int a, int b, float u) {
            int r = (int) (((a >> 16) & 255) * (1 - u) + ((b >> 16) & 255) * u), g = (int) (((a >> 8) & 255) * (1 - u) + ((b >> 8) & 255) * u), bb = (int) ((a & 255) * (1 - u) + (b & 255) * u);
            return (r << 16) | (g << 8) | bb;
        }

        float[] flor(int i) {
            float[] f = flores[i];
            return mul(T(f[0], f[1], f[2]), RY(f[3]), RX(-55f));
        }

        void borboleta(Destino d, int k, float t) {
            float ciclo = 11f, u = fr((t + k * 5.3f) / ciclo) * ciclo;
            int alvo = (int) (fr((float) Math.floor((t + k * 5.3f) / ciclo) * 0.37f + k * 0.5f) * flores.length);
            double a = t * (0.9 + 0.2 * k) * (k == 0 ? 1 : -1) + k * 3;
            float r = 6.2f + 0.8f * sen(t * 0.7 + k);
            float[] voo = {r * cos(a), 35.5f + 1.5f * sen(t * 1.6 + k * 2), r * sen(a)};
            float[] fm = flor(alvo);
            float[] pouso = {px(fm, 0, 0, 0.9f), py(fm, 0, 0, 0.9f) + 0.4f, pz(fm, 0, 0, 0.9f)};
            float w = u < 6.8f ? 0f : (u < 7.6f ? suave((u - 6.8f) / 0.8f) : (u < 10.2f ? 1f : 1f - suave((u - 10.2f) / 0.8f)));
            float x = voo[0] + (pouso[0] - voo[0]) * w, y = voo[1] + (pouso[1] - voo[1]) * w, z = voo[2] + (pouso[2] - voo[2]) * w;
            float dir = w > 0.5f ? f3(fm) : graus(-a) + (k == 0 ? 0 : 180);
            float bate = w > 0.95f ? 30f + 25f * sen(t * 2.5) : 15f + 55f * Math.abs(sen(t * 16 + k));
            float[] m = mul(T(x, y, z), RY(dir), RX(-10f));
            d.parte(borb, m);
            d.parte(asinhas[k][0], mul(m, RZ(-bate)));
            d.parte(asinhas[k][1], mul(m, RZ(bate)));
        }

        float f3(float[] m) {
            return graus(Math.atan2(m[8], m[10]));
        }

        @Override
        void tudo(Destino d, float t) {
            d.parte(ramo, I());
            for (int i = 0; i < flores.length; i++) {
                float[] m = flor(i);
                float abre = suave(lim(0.5f + 1.2f * sen(t * 0.6 - i * 0.7)));
                float ang = 75f - 70f * abre;
                d.parte(miolo, mul(m, S(0.8f + 0.2f * abre)));
                for (int k = 0; k < 5; k++)
                    d.parte(petalas[(int) flores[i][4]], mul(m, RZ(k * 72f + i * 11), RX(ang)));
                if (abre > 0.9f && fr(t * 0.4f + i * 0.31f) < 0.12f)
                    ponto(d, m, sen(t * 3 + i) * 0.6f, cos(t * 3 + i) * 0.6f, 1.2f + fr(t * 0.4f + i * 0.31f) * 8f, 0.1f, 0xFFF080, 0.9f, true);
            }
            borboleta(d, 0, t);
            borboleta(d, 1, t);
        }
    }

    /** Aureola quebrada: anel dourado flutuando com um pedaco faltando, cacos girando perto da quebra, faiscas pulando na rachadura e po de luz caindo */
    static final class ChAureola extends Chapeu {
        Parte anel, caco1, caco2, caco3;
        static final int N = 28, FALTA0 = 4, FALTA1 = 7;
        static final float R = 4.4f;

        static float[] noAnel(double a, float r) {
            return new float[]{r * (float) Math.cos(a), 0, r * (float) Math.sin(a)};
        }

        @Override
        void montar() {
            Parte p = anel = new Parte(0, 0, 0);
            for (int i = 0; i < N; i++) {
                if (i >= FALTA0 && i < FALTA1) continue;
                double a0 = i / (double) N * Math.PI * 2, a1 = (i + 1) / (double) N * Math.PI * 2;
                float[] b = noAnel(a0, R), e = noAnel(a1, R);
                boolean racha = i == FALTA0 - 1 || i == FALTA1;
                p.seg(b, e, 0.95f, racha ? 0xC89A3A : 0xFFD86A | BRILHO);
                float[] bi = noAnel(a0, R - 0.45f), ei = noAnel(a1, R - 0.45f);
                p.seg(new float[]{bi[0], 0.1f, bi[2]}, new float[]{ei[0], 0.1f, ei[2]}, 0.35f, racha ? 0xD8B050 : 0xFFF2B0 | BRILHO);
            }
            float[] f0 = noAnel(FALTA0 / (double) N * Math.PI * 2, R), f1 = noAnel(FALTA1 / (double) N * Math.PI * 2, R);
            bx(p, f0[0], 0.3f, f0[2], 0.45f, 0.5f, 0.45f, 0xB8902A);
            bx(p, f0[0], -0.35f, f0[2], 0.35f, 0.35f, 0.35f, 0xE0B850);
            bx(p, f1[0], -0.3f, f1[2], 0.45f, 0.55f, 0.45f, 0xB8902A);
            bx(p, f1[0], 0.35f, f1[2], 0.3f, 0.35f, 0.3f, 0xE0B850);
            caco1 = caco(0, 1.0f);
            caco2 = caco(1, 0.75f);
            caco3 = caco(2, 0.5f);
        }

        static Parte caco(int s, float tam) {
            Parte p = new Parte(0, 0, 0);
            p.bloco(I(), -tam, -0.45f, -0.45f, tam, 0.45f, 0.45f, 0xFFD86A | BRILHO);
            p.bloco(I(), -tam * 0.6f, 0.45f, -0.3f, tam * 0.3f, 0.7f, 0.3f, 0xFFF2B0 | BRILHO);
            p.bloco(I(), tam * 0.4f, -0.6f, -0.35f, tam + 0.15f, 0.1f, 0.35f, 0xC89A3A);
            if (s == 0) p.bloco(I(), -tam - 0.2f, -0.2f, -0.25f, -tam, 0.3f, 0.25f, 0xC89A3A);
            return p;
        }

        @Override
        void tudo(Destino d, float t) {
            float[] base = mul(T(0, 36.2f + 0.35f * sen(t * 1.5), 0), RX(10f + 3f * sen(t * 0.8)), RZ(4f * sen(t * 0.6)), RY(t * 12f));
            float tenta = acao(t, 6f, 1.5f, 2f);
            float junta = tenta < 0 ? 0f : (tenta < 0.55f ? suave(tenta / 0.55f) : 1f - suave((tenta - 0.55f) / 0.45f));
            float choque = tenta > 0.5f && tenta < 0.62f ? 1f : 0f;
            float tremor = choque * 0.15f;
            float[] b2 = mul(base, T(sen(t * 60) * tremor, 0, cos(t * 55) * tremor));
            d.parte(anel, b2);
            Parte[] cacos = {caco1, caco2, caco3};
            for (int i = 0; i < 3; i++) {
                double a = (FALTA0 + 0.5 + i) / N * Math.PI * 2;
                float[] lugar = noAnel(a, R);
                float[] fora = {lugar[0] * (1.35f + 0.1f * i), 0.9f + i * 0.55f + 0.35f * sen(t * 1.7 + i * 2), lugar[2] * (1.35f + 0.1f * i)};
                float x = fora[0] + (lugar[0] - fora[0]) * junta * 0.85f, y = fora[1] + (lugar[1] - fora[1]) * junta * 0.85f, z = fora[2] + (lugar[2] - fora[2]) * junta * 0.85f;
                d.parte(cacos[i], mul(b2, T(x, y, z), RY(graus(-a) + 90f + (1f - junta) * t * (40f + i * 25f)), RX((1f - junta) * t * (60f + i * 30f))));
            }
            float[] f0 = noAnel(FALTA0 / (double) N * Math.PI * 2, R), f1 = noAnel(FALTA1 / (double) N * Math.PI * 2, R);
            int q = (int) (t * 14);
            boolean faisca = fr(t * 0.7f) < 0.35f || choque > 0;
            if (faisca) {
                float[] ant = f0;
                for (int k = 1; k <= 5; k++) {
                    float u = k / 5f;
                    float[] c = {f0[0] + (f1[0] - f0[0]) * u + (k < 5 ? (rnd(k, q) - 0.5f) * 1.4f : 0), (k < 5 ? (rnd(k, q + 3) - 0.5f) * 1.6f : 0),
                            f0[2] + (f1[2] - f0[2]) * u + (k < 5 ? (rnd(k, q + 5) - 0.5f) * 1.4f : 0)};
                    fio(d, b2, ant, c, 0.2f + 0.15f * choque, k % 2 == 0 ? 0xFFFFFF : 0xFFF6B0, 0.9f);
                    ant = c;
                }
            }
            float pisca = faisca ? 0.7f + 0.3f * sen(t * 40) : 1f;
            for (int i = 0; i < N; i++) {
                if (i >= FALTA0 && i < FALTA1) continue;
                double a0 = (i + 0.5) / N * Math.PI * 2;
                float[] c = noAnel(a0, R);
                ponto(d, b2, c[0], 0, c[2], 0.95f, 0xFFE07A, 0.14f * pisca, true);
            }
            if (choque > 0)
                for (int i = 0; i < 10; i++) {
                    double a = i * 0.628;
                    float f = (tenta - 0.5f) / 0.12f;
                    ponto(d, b2, (f0[0] + f1[0]) / 2f + cos(a) * f * 2.5f, sen(a) * f * 2.5f, (f0[2] + f1[2]) / 2f, 0.2f, 0xFFFFFF, 1f - f, true);
                }
            for (int i = 0; i < 10; i++) {
                float f = fr(t * 0.3f + i / 10f);
                double a = rnd(i, 71) * Math.PI * 2;
                float[] c = noAnel(a, R + (rnd(i, 72) - 0.5f) * 0.8f);
                ponto(d, base, c[0] + sen(t + i) * 0.3f, -f * 5f, c[2], 0.12f, 0xFFE89A, 0.9f * (1f - f), true);
            }
        }
    }

    /** Kabuto samurai: capacete laqueado com nervuras e rebites dourados, protecao de nuca em placas com amarras, abas laterais e o crescente dourado na frente; cordoes vermelhos balancando */
    static final class ChKabuto extends Chapeu {
        Parte elmo;
        Parte[] cordao;

        @Override
        void montar() {
            Parte p = elmo = new Parte(0, 32, 0);
            int PRETO = 0x1A1A1E, PRETO2 = 0x26262C, VERM = 0x8A1A1A, VERM2 = 0x6A1414, OURO = 0xE8B83A, OURO2 = 0xB8902A, CORDA = 0x2A2A6A;
            p.bloco(I(), -4.45f, 29.9f, -4.45f, 4.45f, 32.5f, 4.45f, PRETO);
            p.bloco(I(), -3.95f, 32.5f, -3.95f, 3.95f, 33.5f, 3.95f, PRETO2);
            p.bloco(I(), -3.0f, 33.5f, -3.0f, 3.0f, 34.1f, 3.0f, PRETO);
            p.bloco(I(), -0.6f, 34.1f, -0.6f, 0.6f, 34.5f, 0.6f, OURO);
            p.bloco(I(), -0.3f, 34.5f, -0.3f, 0.3f, 34.7f, 0.3f, OURO2);
            for (int i = 0; i < 8; i++) {
                float x = -3.5f + i * 1.0f;
                for (int s = -1; s <= 1; s += 2) {
                    p.bloco(I(), x - 0.1f, 30.0f, s * 4.45f - 0.08f, x + 0.1f, 32.5f, s * 4.45f + 0.08f, 0x34343C);
                    p.bloco(I(), s * 4.45f - 0.08f, 30.0f, x - 0.1f, s * 4.45f + 0.08f, 32.5f, x + 0.1f, 0x34343C);
                }
                if (i % 2 == 1) for (int s = -1; s <= 1; s += 2) {
                    bx(p, x, 32.2f, s * 4.5f, 0.25f, 0.25f, 0.12f, OURO);
                    bx(p, s * 4.5f, 32.2f, x, 0.12f, 0.25f, 0.25f, OURO);
                }
            }
            p.bloco(I(), -4.6f, 29.7f, -4.6f, 4.6f, 30.15f, 4.6f, OURO2);
            p.bloco(mul(T(0, 29.9f, 4.3f), RX(18f)), -4.3f, -0.3f, 0, 4.3f, 0.25f, 1.6f, PRETO);
            p.bloco(mul(T(0, 29.9f, 4.3f), RX(18f)), -4.35f, -0.38f, 1.45f, 4.35f, 0.3f, 1.65f, OURO2);
            for (int i = 0; i < 4; i++) {
                float y0 = 29.8f - i * 1.2f, r = 4.6f + i * 0.55f;
                int c = i % 2 == 0 ? VERM : VERM2;
                p.bloco(I(), -r, y0 - 1.35f, -r, r, y0, -r + 0.45f, c);
                for (int s = -1; s <= 1; s += 2) {
                    p.bloco(I(), s * r - (s > 0 ? 0.45f : 0f), y0 - 1.35f, -r, s * r + (s > 0 ? 0 : 0.45f), y0, 1.6f - i * 0.25f, c);
                    for (int k = 0; k < 4; k++) {
                        float z = -r + 1.2f + k * 1.6f;
                        if (z > 1.4f - i * 0.25f) continue;
                        p.bloco(I(), s * r - 0.05f, y0 - 1.2f, z - 0.12f, s * r + 0.05f, y0 - 0.15f, z + 0.12f, CORDA);
                    }
                }
                for (int k = 0; k < 6; k++) {
                    float x = -r + 1.0f + k * (2 * r - 2f) / 5f;
                    p.bloco(I(), x - 0.12f, y0 - 1.2f, -r - 0.05f, x + 0.12f, y0 - 0.15f, -r + 0.05f, CORDA);
                }
                if (i == 3) {
                    p.bloco(I(), -r - 0.02f, y0 - 1.45f, -r - 0.02f, r + 0.02f, y0 - 1.25f, -r + 0.5f, OURO);
                    for (int s = -1; s <= 1; s += 2)
                        p.bloco(I(), s * r - 0.25f, y0 - 1.45f, -r, s * r + 0.25f, y0 - 1.25f, 0.7f, OURO);
                }
            }
            for (int s = -1; s <= 1; s += 2) {
                float[] m = mul(T(s * 4.5f, 29.6f, 2.6f), RY(s * 35f));
                p.bloco(m, -0.25f + (s > 0 ? 0 : -0.1f), -2.6f, -0.2f, 0.25f, 0.6f, 2.4f, VERM);
                p.bloco(m, s * 0.2f - 0.1f, -2.7f, -0.25f, s * 0.2f + 0.12f, 0.7f, 2.5f, OURO2);
                p.bloco(m, s * 0.3f - 0.06f, -1.4f, 0.6f, s * 0.3f + 0.08f, -0.2f, 1.8f, OURO);
                p.bloco(m, s * 0.35f - 0.06f, -1.1f, 0.9f, s * 0.35f + 0.08f, -0.5f, 1.5f, VERM2);
            }
            rb(p, 0, 31.3f, 4.65f, 1.6f, 1.6f, 0.4f, 0xC81E1E, 0.4f);
            bx(p, 0, 31.3f, 4.9f, 1.0f, 1.0f, 0.12f, OURO);
            bx(p, 0, 31.3f, 4.98f, 0.5f, 0.5f, 0.1f, 0xC81E1E);
            for (int s = -1; s <= 1; s += 2) {
                float[][] c = {{s * 0.6f, 31.6f, 4.9f}, {s * 1.9f, 33.0f, 5.15f}, {s * 3.0f, 35.0f, 5.35f}, {s * 3.6f, 37.3f, 5.45f}, {s * 3.4f, 39.2f, 5.5f}, {s * 2.7f, 40.3f, 5.5f}};
                float[] g = {0.9f, 0.85f, 0.75f, 0.6f, 0.45f};
                for (int i = 0; i < c.length - 1; i++) {
                    p.seg(c[i], c[i + 1], g[i], OURO);
                    p.seg(new float[]{c[i][0] - s * 0.3f, c[i][1], c[i][2] + 0.15f}, new float[]{c[i + 1][0] - s * 0.3f, c[i + 1][1], c[i + 1][2] + 0.15f}, g[i] * 0.4f, 0xFFE08A);
                }
            }
            cordao = new Parte[2];
            for (int s = -1; s <= 1; s += 2) {
                Parte c = cordao[s < 0 ? 0 : 1] = new Parte(s * 1.2f, 29.0f, -6.6f);
                c.seg(new float[]{s * 1.2f, 29.0f, -6.6f}, new float[]{s * 1.6f, 26.0f, -6.9f}, 0.4f, 0xC81E1E);
                c.seg(new float[]{s * 1.6f, 26.0f, -6.9f}, new float[]{s * 1.8f, 23.4f, -7.1f}, 0.35f, 0xC81E1E);
                c.bloco(I(), s * 1.8f - 0.45f, 21.6f, -7.55f, s * 1.8f + 0.45f, 23.5f, -6.65f, 0xD82A2A);
                c.bloco(I(), s * 1.8f - 0.5f, 23.3f, -7.6f, s * 1.8f + 0.5f, 23.7f, -6.6f, OURO);
            }
            p.bloco(I(), -1.4f, 28.4f, -6.9f, 1.4f, 29.6f, -6.3f, 0xC81E1E);
            p.bloco(I(), -0.5f, 28.6f, -7.0f, 0.5f, 29.4f, -6.2f, 0xE83A3A);
        }

        @Override
        void tudo(Destino d, float t) {
            d.parte(elmo, I());
            for (int s = 0; s < 2; s++)
                d.parte(cordao[s], giro(cordao[s], -8f - 6f * sen(t * 1.7 + s * 1.3), 0, (s == 0 ? -1 : 1) * (3f + 3f * sen(t * 1.2 + s))));
            float brilho = acao(t, 4.5f, 0.9f, 0.5f);
            if (brilho >= 0f) {
                for (int s = -1; s <= 1; s += 2) {
                    float u = brilho;
                    float y = 31.6f + u * 8.7f;
                    float x = s * (0.6f + 3.0f * sen(u * 2.6));
                    ponto(d, I(), x, y, 5.9f, 0.3f, 0xFFFFFF, sino(brilho), true);
                    d.caixa(T(x, y, 5.9f), -0.9f * sino(brilho), -0.08f, -0.08f, 0.9f * sino(brilho), 0.08f, 0.08f, 0xFFFFFF, 0.9f, true);
                    d.caixa(T(x, y, 5.9f), -0.08f, -0.9f * sino(brilho), -0.08f, 0.08f, 0.9f * sino(brilho), 0.08f, 0xFFFFFF, 0.9f, true);
                }
            }
        }
    }

    /** Chapeu de pirata: tricornio preto com debrum dourado, caveira com ossos cruzados e uma pluma grande balancando com o vento */
    static final class ChPirata extends Chapeu {
        Parte chapeu, pluma, plumaPonta;
        static final float[][] TRI = {{0, 7.2f}, {-6.8f, -4.6f}, {6.8f, -4.6f}};

        @Override
        void montar() {
            Parte p = chapeu = new Parte(0, 32, 0);
            int PRETO = 0x18181C, PRETO2 = 0x222228, OURO = 0xD4A830, OURO2 = 0xA8842A;
            p.bloco(I(), -4.4f, 30.4f, -4.4f, 4.4f, 32.9f, 4.4f, PRETO);
            p.bloco(I(), -3.7f, 32.9f, -3.7f, 3.7f, 33.5f, 3.7f, PRETO2);
            p.bloco(I(), -4.5f, 30.4f, -4.5f, 4.5f, 31.0f, 4.5f, 0x5A1A1A);
            for (int z = -5; z < 8; z++) {
                float zc = z + 0.5f;
                float xl = 99, xr = -99;
                for (int i = 0; i < 3; i++) {
                    float[] a = TRI[i], b = TRI[(i + 1) % 3];
                    if ((a[1] <= zc && b[1] > zc) || (b[1] <= zc && a[1] > zc)) {
                        float x = a[0] + (zc - a[1]) / (b[1] - a[1]) * (b[0] - a[0]);
                        xl = Math.min(xl, x);
                        xr = Math.max(xr, x);
                    }
                }
                if (xr - xl < 0.5f) continue;
                p.bloco(I(), Math.round(xl * 2) / 2f, 30.3f, z, Math.round(xr * 2) / 2f, 30.75f, z + 1, PRETO2);
            }
            for (int i = 0; i < 3; i++) {
                float[] a = TRI[i], b = TRI[(i + 1) % 3];
                float dx = b[0] - a[0], dz = b[1] - a[1], len = (float) Math.sqrt(dx * dx + dz * dz);
                float[] m0 = mul(T(a[0], 30.3f, a[1]), RY(graus(Math.atan2(dx, dz))));
                float nx = -dz / len, nz = dx / len;
                float cx = (a[0] + b[0]) / 2f, cz = (a[1] + b[1]) / 2f;
                float para = (nx * -cx + nz * -cz) > 0 ? 1f : -1f;
                float[] m = mul(m0, RZ(para * 14f));
                int segs = 7;
                for (int k = 0; k < segs; k++) {
                    float u0 = k / (float) segs, u1 = (k + 1) / (float) segs;
                    float meio = 1f - Math.abs((u0 + u1) / 2f - 0.5f) * 2f;
                    float h = 2.6f + 1.4f * (1f - meio);
                    float in = 0.25f * meio * para;
                    p.bloco(m, -0.28f + in, 0, u0 * len, 0.28f + in, h, u1 * len + 0.02f, k % 2 == 0 ? PRETO : PRETO2);
                    p.bloco(m, -0.34f + in, h - 0.35f, u0 * len, 0.34f + in, h, u1 * len + 0.02f, OURO);
                }
                for (int k = 0; k < 3; k++) {
                    float u = 0.25f + k * 0.25f;
                    p.bloco(m, -0.33f, 2.0f, u * len - 0.15f, 0.33f, 2.3f, u * len + 0.15f, OURO2);
                }
            }
            for (float[] c : TRI) {
                bx(p, c[0], 33.9f, c[1], 0.7f, 0.8f, 0.7f, OURO);
                bx(p, c[0], 34.4f, c[1], 0.4f, 0.3f, 0.4f, 0xF0D060);
            }
            float zf = 5.6f, yf = 32.6f;
            float[] mf = mul(T(0, yf, zf), RX(-15f));
            p.bloco(mf, -1.1f, -0.6f, 0, 1.1f, 1.0f, 0.3f, 0xF2EEE0);
            p.bloco(mf, -0.75f, -1.1f, 0, 0.75f, -0.6f, 0.3f, 0xF2EEE0);
            for (int s = -1; s <= 1; s += 2) p.bloco(mf, s * 0.45f - 0.3f, 0.05f, 0.25f, s * 0.45f + 0.3f, 0.55f, 0.38f, 0x18181C);
            p.bloco(mf, -0.12f, -0.45f, 0.25f, 0.12f, -0.15f, 0.36f, 0x18181C);
            for (int k = -1; k <= 1; k++) p.bloco(mf, k * 0.4f - 0.1f, -1.1f, 0.25f, k * 0.4f + 0.1f, -0.8f, 0.36f, 0x18181C);
            for (int s = -1; s <= 1; s += 2) {
                float[] mo = mul(mf, T(0, -1.6f, 0.1f), RZ(s * 35f));
                p.bloco(mo, -2.0f, -0.22f, 0, 2.0f, 0.22f, 0.25f, 0xE6E0CC);
                p.bloco(mo, -2.3f, -0.4f, 0, -1.8f, 0.4f, 0.27f, 0xF2EEE0);
                p.bloco(mo, 1.8f, -0.4f, 0, 2.3f, 0.4f, 0.27f, 0xF2EEE0);
            }
            Parte q = pluma = new Parte(5.2f, 33.2f, -2.4f);
            float[][] esp = {{5.2f, 33.2f, -2.4f}, {6.0f, 35.8f, -3.2f}, {6.4f, 38.4f, -4.4f}};
            q.seg(esp[0], esp[1], 0.4f, 0xE8E0D0);
            q.seg(esp[1], esp[2], 0.35f, 0xE8E0D0);
            barbas(q, esp[0], esp[1], 0, 1.6f, 0xB81E1E, 0xD82A2A);
            barbas(q, esp[1], esp[2], 1, 1.9f, 0xF2F2F2, 0xE6E2DA);
            Parte r = plumaPonta = new Parte(6.4f, 38.4f, -4.4f);
            float[][] e2 = {{6.4f, 38.4f, -4.4f}, {6.3f, 40.6f, -6.0f}, {5.8f, 42.0f, -7.8f}};
            r.seg(e2[0], e2[1], 0.3f, 0xE8E0D0);
            r.seg(e2[1], e2[2], 0.22f, 0xE8E0D0);
            barbas(r, e2[0], e2[1], 2, 1.8f, 0xF2F2F2, 0xFFFFFF);
            barbas(r, e2[1], e2[2], 3, 1.2f, 0xFFFFFF, 0xF2F2F2);
            r.seg(e2[2], new float[]{5.5f, 42.5f, -8.6f}, 0.5f, 0xD82A2A);
        }

        /** barbas da pena dos dois lados da haste, caindo um pouco */
        static void barbas(Parte p, float[] a, float[] b, int seed, float larg, int c1, int c2) {
            for (int k = 0; k < 6; k++) {
                float u = (k + 0.5f) / 6f;
                float[] m = {a[0] + (b[0] - a[0]) * u, a[1] + (b[1] - a[1]) * u, a[2] + (b[2] - a[2]) * u};
                for (int s = -1; s <= 1; s += 2) {
                    float l = larg * (0.8f + 0.3f * rnd(k * 2 + s, seed));
                    p.seg(m, new float[]{m[0] + s * l * 0.35f, m[1] - l * 0.45f, m[2] + s * l * 0.75f}, 0.45f, (k + s) % 2 == 0 ? c1 : c2);
                }
            }
        }

        @Override
        void tudo(Destino d, float t) {
            d.parte(chapeu, I());
            float vento = sen(t * 1.6) + 0.5f * sen(t * 3.7 + 1);
            float[] m = giro(pluma, 6f * vento, 4f * sen(t * 0.9), -5f + 5f * vento);
            d.parte(pluma, m);
            d.parte(plumaPonta, mul(m, giro(plumaPonta, 10f * sen(t * 2.4 + 0.7), 0, -8f + 8f * sen(t * 2.1))));
            float brilho = acao(t, 6f, 1.0f, 3f);
            if (brilho >= 0f) {
                int i = (int) (brilho * 3) % 3;
                float u = fr(brilho * 3);
                float[] a = TRI[i], b = TRI[(i + 1) % 3];
                ponto(d, I(), a[0] + (b[0] - a[0]) * u, 33.2f, a[1] + (b[1] - a[1]) * u, 0.3f, 0xFFF8C0, 0.9f * sino(brilho), true);
            }
        }
    }

    /** Nuvenzinha chuvosa: nuvem de pixel fofa com carinha; de vez em quando fecha o tempo e chove na cabeca (com um raio), depois sai um arco-iris */
    static final class ChNuvem extends Chapeu {
        Parte clara, escura;
        static final float[][] BOL = {{0, 2.2f, 0, 2.8f}, {-2.8f, 1.4f, 0.2f, 2.2f}, {3f, 1.5f, -0.2f, 2.3f}, {-5f, 0.8f, 0, 1.4f}, {5.2f, 0.8f, 0, 1.3f},
                {-1.2f, 3.6f, 0, 1.9f}, {1.5f, 3.4f, 0, 1.8f}, {0, 1.0f, 1.2f, 2.3f}, {0, 1.0f, -1.2f, 2.3f}};
        static final int[] ARCO = {0xFF4A4A, 0xFF9A2A, 0xFFE04A, 0x5AD85A, 0x4AA8FF, 0x9A6AFF};

        Parte faz(boolean chuva) {
            Parte n = new Parte(0, 0, 0);
            for (int x = -7; x <= 7; x++)
                for (int y = 0; y <= 6; y++)
                    for (int z = -4; z <= 4; z++) {
                        boolean dentro = false;
                        for (float[] b : BOL) {
                            float dx = (x + 0.5f - b[0]) / b[3], dy = (y + 0.5f - b[1]) / b[3], dz = (z + 0.5f - b[2]) / (b[3] * 0.85f);
                            if (dx * dx + dy * dy + dz * dz <= 1f) { dentro = true; break; }
                        }
                        if (!dentro) continue;
                        int c;
                        if (chuva) c = y == 0 ? 0x3E4554 : (y == 1 ? 0x4A5262 : (y <= 3 ? (hash(x, y, z, 6) % 4 == 0 ? 0x56606F : 0x646E7E) : 0x737E8F));
                        else c = y == 0 ? 0xC4CCD8 : (y == 1 ? 0xD6DCE6 : (y <= 3 ? (hash(x, y, z, 6) % 5 == 0 ? 0xE2E7EE : 0xEDF0F5) : 0xFAFBFD));
                        n.caixa(x, y, z, x, y, z, cor(c));
                    }
            return n;
        }

        @Override
        void montar() {
            clara = faz(false);
            escura = faz(true);
        }

        @Override
        void tudo(Destino d, float t) {
            float u = fr(t / 14f) * 14f;
            float chuva = u < 4f ? 0f : (u < 4.6f ? (u - 4f) / 0.6f : (u < 8.4f ? 1f : (u < 9f ? 1f - (u - 8.4f) / 0.6f : 0f)));
            float arco = u < 8.8f ? 0f : (u < 9.6f ? (u - 8.8f) / 0.8f : (u < 12.4f ? 1f : (u < 13.2f ? 1f - (u - 12.4f) / 0.8f : 0f)));
            float[] m = mul(T(0.8f * sen(t * 0.5), 36.4f + 0.5f * sen(t * 1.4), 0), RY(5f * sen(t * 0.3)), RZ(2f * sen(t * 0.9)), S(0.62f));
            d.parte(chuva > 0.5f ? escura : clara, m);
            float zf = 3.55f;
            boolean pisca = piscando(t, 0.8f);
            for (int s = -1; s <= 1; s += 2) {
                float x = s * 1.6f;
                if (chuva > 0.5f) {
                    d.caixa(m, x - 0.6f, 2.0f, zf, x + 0.6f, 2.35f, zf + 0.15f, 0x1A1A24, 1f, false);
                    d.caixa(m, x - (s > 0 ? -0.2f : 0.6f), 2.35f, zf, x + (s > 0 ? 0.6f : -0.2f), 2.7f, zf + 0.15f, 0x1A1A24, 1f, false);
                    float f = fr(t * 0.8f + (s > 0 ? 0.5f : 0f));
                    d.caixa(m, x - 0.18f, 1.6f - f * 2.5f, zf + 0.1f, x + 0.18f, 1.95f - f * 2.5f, zf + 0.3f, 0x6FB4E0, 1f - f, true);
                } else if (arco > 0.5f) {
                    d.caixa(m, x - 0.6f, 2.3f, zf, x - 0.2f, 2.65f, zf + 0.15f, 0x1A1A24, 1f, false);
                    d.caixa(m, x - 0.2f, 2.65f, zf, x + 0.2f, 3.0f, zf + 0.15f, 0x1A1A24, 1f, false);
                    d.caixa(m, x + 0.2f, 2.3f, zf, x + 0.6f, 2.65f, zf + 0.15f, 0x1A1A24, 1f, false);
                } else {
                    float h = pisca ? 0.18f : 0.5f;
                    d.caixa(m, x - 0.35f, 2.5f - h, zf, x + 0.35f, 2.5f + h, zf + 0.15f, 0x1A1A24, 1f, false);
                    if (!pisca) d.caixa(m, x - 0.25f, 2.6f, zf + 0.15f, x, 2.85f, zf + 0.2f, 0xFFFFFF, 1f, false);
                }
                d.caixa(m, s * 2.9f - 0.55f, 1.4f, zf - 0.1f, s * 2.9f + 0.55f, 1.85f, zf + 0.1f, 0xF5A0B8, chuva > 0.5f ? 0.2f : 0.9f, false);
            }
            if (chuva > 0.5f) d.caixa(m, -0.5f, 0.9f, zf, 0.5f, 1.25f, zf + 0.15f, 0x1A1A24, 1f, false);
            else {
                d.caixa(m, -0.7f, 1.1f, zf, -0.35f, 1.4f, zf + 0.15f, 0x1A1A24, 1f, false);
                d.caixa(m, -0.35f, 0.85f, zf, 0.35f, 1.15f, zf + 0.15f, 0x1A1A24, 1f, false);
                d.caixa(m, 0.35f, 1.1f, zf, 0.7f, 1.4f, zf + 0.15f, 0x1A1A24, 1f, false);
            }
            if (chuva > 0f) {
                float cy = py(m, 0, 0, 0);
                for (int i = 0; i < 14; i++) {
                    float f = fr(t * 1.6f + rnd(i, 81));
                    float x = (rnd(i, 82) - 0.5f) * 6.5f, z = (rnd(i, 83) - 0.5f) * 4.5f;
                    float y = cy - f * (cy - 32f);
                    fio(d, I(), new float[]{x, y, z}, new float[]{x, y - 0.9f, z}, 0.2f, 0x6FB4E0, 0.85f * chuva);
                    float g = fr(t * 1.6f + rnd(i, 81) + 0.04f);
                    if (g < f && Math.abs(x) < 4.2f && Math.abs(z) < 4.2f) anel(d, T(x, 32.1f, z), 0.5f, 0, 6, 0.1f, 0xBFE4FF, 0.8f * chuva);
                }
                float raio = u - 6.3f;
                if (raio > 0f && raio < 0.35f) {
                    int q = (int) (t * 25);
                    float[] ant = {px(m, 0.5f, 0, 0), cy, pz(m, 0.5f, 0, 0)};
                    for (int k = 1; k <= 4; k++) {
                        float v = k / 4f;
                        float[] c = {ant[0] * 0f + (rnd(k, q) - 0.5f) * 1.6f * (1f - v), cy - (cy - 32.4f) * v, (rnd(k, q + 1) - 0.5f) * 1.2f * (1f - v)};
                        fio(d, I(), ant, c, 0.28f, 0xFFF6B0, 1f);
                        ant = c;
                    }
                    d.caixa(m, -8f, -1f, -5f, 8f, 7f, 5f, 0xFFFFFF, 0.25f * (1f - raio / 0.35f), true);
                    for (int k = 0; k < 6; k++) {
                        double a = k * 1.047;
                        ponto(d, I(), cos(a) * raio * 6f, 32.4f + raio * 2f, sen(a) * raio * 6f, 0.15f, 0xFFF6B0, 1f - raio / 0.35f, true);
                    }
                }
            }
            if (arco > 0f) {
                for (int b = 0; b < ARCO.length; b++) {
                    float r = 6.2f - b * 0.62f;
                    int n = 22;
                    float corte = arco;
                    for (int k = 0; k <= n; k++) {
                        float v = k / (float) n;
                        if (v > corte) break;
                        double a = Math.PI * v;
                        d.caixa(m, -r * (float) Math.cos(a) - 0.33f, 2.5f + r * (float) Math.sin(a) - 0.33f, -0.6f, -r * (float) Math.cos(a) + 0.33f, 2.5f + r * (float) Math.sin(a) + 0.33f, 0.6f,
                                ARCO[b], 0.75f * Math.min(1f, arco * 1.5f), true);
                    }
                }
                for (int i = 0; i < 5; i++) {
                    float f = fr(t * 0.5f + i / 5f);
                    double a = Math.PI * rnd(i, 84);
                    ponto(d, m, -6.5f * cos(a), 2.5f + 6.5f * sen(a) - f * 3f, 0.8f, 0.25f, 0xFFFFFF, arco * (1f - f), true);
                }
            }
        }
    }

    // =====================================================================
    // AURAS DE MAO (presas nos bracos: mao em x = -+6, y = 12, lado direito l = -1)
    // =====================================================================

    static final float MY = 11.4f, MX = 6f;

    abstract static class Mao extends Pet {
        @Override
        void desenhar(Destino d, float t) {
            for (int l = -1; l <= 1; l += 2) {
                d.membro(l < 0 ? BRACO_D : BRACO_E);
                lado(d, l, t + (l > 0 ? 0.37f : 0f));
            }
            d.membro(CORPO);
        }

        abstract void lado(Destino d, int l, float t);

        @Override
        void cartao(Destino d, float t) {
            desenhar(d, t);
        }

        @Override
        void montar() {
        }
    }

    /** caminho em zigue-zague de a ate b (raio) */
    static void raio(Destino d, float[] m, float[] a, float[] b, int seed, int n, float amp, float g, int cor, int miolo, float alfa) {
        float[] ant = a;
        for (int k = 1; k <= n; k++) {
            float u = k / (float) n;
            float j = k < n ? amp * sen(u * Math.PI) : 0f;
            float[] c = {a[0] + (b[0] - a[0]) * u + (rnd(k, seed) - 0.5f) * j, a[1] + (b[1] - a[1]) * u + (rnd(k, seed + 1) - 0.5f) * j,
                    a[2] + (b[2] - a[2]) * u + (rnd(k, seed + 2) - 0.5f) * j};
            fio(d, m, ant, c, g, cor, alfa);
            fio(d, m, ant, c, g * 0.4f, miolo, alfa);
            ant = c;
        }
    }

    /** Maos de raio roxo: raios estalando em volta da mao, um brilho roxo pulsando e de vez em quando um raio grande descendo ate o chao */
    static final class MaoRaio extends Mao {
        @Override
        void lado(Destino d, int l, float t) {
            float cx = l * MX, cy = 12.6f;
            float pulso = 0.6f + 0.4f * sen(t * 9) * sen(t * 3.7);
            d.caixa(I(), cx - 2.15f, 11.2f, -2.15f, cx + 2.15f, 14.6f, 2.15f, 0xA050FF, 0.08f * pulso, true);
            int q = (int) (t * 11);
            for (int i = 0; i < 6; i++) {
                int s = q * 7 + i * 13;
                double a1 = rnd(i, s) * Math.PI * 2, a2 = a1 + 1.2 + rnd(i, s + 1) * 2;
                float y1 = 11f + 4f * rnd(i, s + 2), y2 = 10f + 6f * rnd(i, s + 3);
                float r1 = 2.15f, r2 = 2.6f + 1.4f * rnd(i, s + 4);
                float[] a = {cx + r1 * cos(a1), y1, r1 * sen(a1)}, b = {cx + r2 * cos(a2), y2, r2 * sen(a2)};
                if (fr(t * 5 + i * 0.37f) < 0.75f) raio(d, I(), a, b, s, 4, 1.6f, 0.3f, i % 2 == 0 ? 0xB86AFF : 0x8A4AFF, 0xF4E8FF, 0.95f);
            }
            float grande = acao(t, 3.2f, 0.32f, l > 0 ? 1.6f : 0f);
            if (grande >= 0f) {
                int s = (int) (t * 30);
                float[] chao = {cx + l * 2.5f + (rnd(1, s) - 0.5f) * 2f, 0.3f, (rnd(2, s) - 0.5f) * 3f};
                raio(d, I(), new float[]{cx, 10.6f, 0}, chao, s, 7, 2.6f, 0.36f, 0xC88AFF, 0xFFFFFF, 1f - grande * 0.6f);
                for (int k = 0; k < 8; k++) {
                    double a = k * 0.785;
                    ponto(d, I(), chao[0] + cos(a) * grande * 3f, 0.3f + sen(grande * Math.PI) * 1.2f, chao[2] + sen(a) * grande * 3f, 0.18f, 0xE0C8FF, 1f - grande, true);
                }
                d.caixa(I(), cx - 2.3f, 10.6f, -2.3f, cx + 2.3f, 15f, 2.3f, 0xC88AFF, 0.12f * (1f - grande), true);
            }
            for (int i = 0; i < 6; i++) {
                float f = fr(t * 1.4f + i / 6f);
                double a = rnd(i, l + 5 + (int) (t * 1.4f + i / 6f)) * Math.PI * 2;
                float v = 3.5f * f;
                ponto(d, I(), cx + cos(a) * (2f + v), 12f + 2.5f * f - 4f * f * f, sen(a) * (2f + v), 0.13f, 0xE0C8FF, 1f - f, true);
            }
        }
    }

    /** Maos de sangue lunar: lua crescente vermelha orbitando a mao, gotas de sangue pingando e uma nevoa vermelha girando */
    static final class MaoSangue extends Mao {
        Parte lua;

        @Override
        void montar() {
            Parte p = lua = new Parte(0, 0, 0);
            for (int x = -3; x < 3; x++)
                for (int y = -3; y < 3; y++) {
                    float cx = x + 0.5f, cy = y + 0.5f;
                    boolean dentro = cx * cx + cy * cy <= 7.6f, fora = (cx - 1.4f) * (cx - 1.4f) + (cy - 0.6f) * (cy - 0.6f) <= 5.2f;
                    if (!dentro || fora) continue;
                    boolean borda = cx * cx + cy * cy > 4.6f;
                    int c = borda ? 0xE0404A | BRILHO : (hash(x, y, 0, 3) % 3 == 0 ? 0x8A1020 : 0xB0182A);
                    p.bloco(I(), x * 0.5f, y * 0.5f, -0.25f, x * 0.5f + 0.5f, y * 0.5f + 0.5f, 0.25f, c);
                }
        }

        @Override
        void lado(Destino d, int l, float t) {
            float cx = l * MX;
            double a = t * 1.3 * l;
            float r = 3.4f;
            float[] m = mul(T(cx + r * cos(a), 13.5f + 0.8f * sen(t * 1.7), r * sen(a)), RY(graus(-a) + 90f), RZ(20f * sen(t * 0.9)));
            d.parte(lua, mul(m, S(1.3f)));
            d.caixa(m, -1.5f, -1.5f, -0.4f, 1.5f, 1.5f, 0.4f, 0xFF2A3A, 0.07f + 0.04f * sen(t * 2), true);
            for (int i = 0; i < 4; i++) {
                double b = a - 0.25 * (i + 1) * l;
                ponto(d, I(), cx + r * cos(b), 13.5f + 0.8f * sen(t * 1.7 - i * 0.2), r * sen(b), 0.35f - i * 0.07f, 0xC81E2E, 0.5f - i * 0.1f, true);
            }

            for (int i = 0; i < 3; i++) {
                float u = fr(t * 0.45f + i / 3f) * 2.2f;
                float x = cx + (i - 1) * 1.2f * l, z = (i - 1) * 0.6f;
                if (u < 1f) {
                    float s = suave(u);
                    d.caixa(I(), x - 0.28f, 12f - 0.6f * s - 0.3f, z - 0.28f, x + 0.28f, 12f, z + 0.28f, 0x9A0A18, 1f, false);
                    d.caixa(I(), x - 0.36f * s, 11.4f - 0.6f * s - 0.4f * s, z - 0.36f * s, x + 0.36f * s, 11.4f - 0.6f * s + 0.2f, z + 0.36f * s, 0xB0101E, 1f, false);
                } else if (u < 1.7f) {
                    float f = (u - 1f) / 0.7f;
                    float y = 10.6f - f * f * 10f;
                    d.caixa(I(), x - 0.3f, y - 0.45f, z - 0.3f, x + 0.3f, y + 0.35f, z + 0.3f, 0xB0101E, 1f, false);
                    d.caixa(I(), x - 0.12f, y + 0.05f, z + 0.18f, x + 0.05f, y + 0.3f, z + 0.32f, 0xFF6070, 1f, true);
                } else {
                    float f = (u - 1.7f) / 0.5f;
                    anel(d, T(x, 0.2f, z), 0.3f + f * 1.2f, 0, 8, 0.14f * (1f - f) + 0.05f, 0xB0101E, 1f - f);
                    d.caixa(I(), x - 0.6f, 0.05f, z - 0.6f, x + 0.6f, 0.15f, z + 0.6f, 0x8A0A16, 0.8f * (1f - f), false);
                }
            }
            for (int i = 0; i < 9; i++) {
                double b = t * 0.8 * -l + i * 0.698;
                float rr = 2.6f + 0.6f * sen(t * 1.3 + i);
                ponto(d, I(), cx + rr * cos(b), 11f + 3.5f * rnd(i, l + 7) + 0.5f * sen(t + i), rr * sen(b), 0.7f + 0.3f * sen(t * 2 + i), i % 2 == 0 ? 0x6A0A14 : 0x9A1020, 0.18f, false);
            }
        }
    }

    /** Maos de cristal: bracelete de cristais de ametista que crescem e brilham, lascas orbitando e brilhinhos nas pontas */
    static final class MaoCristal extends Mao {
        Parte[] cristais;
        float[][] onde;
        Parte lasca;

        static Parte cristal(int seed) {
            Parte p = new Parte(0, 0, 0);
            int[] c = {0x9A5AE8, 0xB88AF8, 0x8A4AD8, 0xC8A0FF};
            for (int k = 0; k < 3; k++) {
                float ang = (k - 1) * 28f + (rnd(k, seed) - 0.5f) * 14f, h = (k == 1 ? 2.6f : 1.7f) * (0.85f + 0.3f * rnd(k, seed + 1));
                float w = k == 1 ? 0.75f : 0.55f;
                float[] m = mul(RZ(ang), RY((k - 1) * 30f));
                p.bloco(m, -w, 0, -w, w, h * 0.7f, w, c[(k + seed) % 4]);
                p.bloco(m, -w * 0.6f, h * 0.7f, -w * 0.6f, w * 0.6f, h * 0.9f, w * 0.6f, c[(k + seed + 1) % 4]);
                p.bloco(m, -w * 0.25f, h * 0.9f, -w * 0.25f, w * 0.25f, h * 1.05f, w * 0.25f, 0xF0E4FF | BRILHO);
                p.bloco(m, -w - 0.03f, 0.2f, w * 0.3f, -w + 0.18f, h * 0.68f, w + 0.03f, 0xE0CCFF);
            }
            p.bloco(I(), -1.0f, -0.25f, -0.8f, 1.0f, 0.3f, 0.8f, 0x5A3A8A);
            return p;
        }

        @Override
        void montar() {
            cristais = new Parte[6];
            for (int i = 0; i < 6; i++) cristais[i] = cristal(i * 3);
            onde = new float[][]{{2.1f, 13.6f, 0, 0}, {-2.1f, 13.2f, 0, 180}, {0, 14.2f, 2.1f, 90}, {0, 13.0f, -2.1f, -90}, {1.2f, 15.6f, 2.1f, 45}, {-1.3f, 15.2f, -2.1f, -135}};
            Parte s = lasca = new Parte(0, 0, 0);
            s.bloco(I(), -0.3f, -0.6f, -0.3f, 0.3f, 0.6f, 0.3f, 0xB88AF8);
            s.bloco(I(), -0.15f, 0.6f, -0.15f, 0.15f, 0.95f, 0.15f, 0xF0E4FF | BRILHO);
            s.bloco(I(), -0.15f, -0.95f, -0.15f, 0.15f, -0.6f, 0.15f, 0xD8C0FF);
        }

        @Override
        void lado(Destino d, int l, float t) {
            float cx = l * MX;
            float cresce = sino(acao(t, 5f, 1.4f, l > 0 ? 2.5f : 0f));
            for (int i = 0; i < onde.length; i++) {
                float[] o = onde[i];
                float ang = o[3] * (l < 0 ? -1 : 1) + (l < 0 ? 180 : 0);
                float sx = l < 0 ? -o[0] : o[0];
                float esc = 1f + 0.38f * cresce * (0.7f + 0.3f * rnd(i, 4));
                float[] m = mul(T(cx + sx, o[1], o[2]), RY(ang + 90f), RX(0), RZ(-90f), S(0.85f * esc));
                d.parte(cristais[i], m);
                float g = 0.5f + 0.5f * sen(t * 2.2 + i * 1.1);
                d.caixa(m, -1.4f, 0, -1.4f, 1.4f, 3.0f, 1.4f, 0xB070FF, (0.07f + 0.1f * cresce) * g, true);
                float tw = fr(t * 0.5f + rnd(i, l + 9));
                if (tw < 0.15f) {
                    float s = sino(tw / 0.15f);
                    float[] p = {px(m, 0, 2.7f, 0), py(m, 0, 2.7f, 0), pz(m, 0, 2.7f, 0)};
                    d.caixa(T(p[0], p[1], p[2]), -0.8f * s, -0.1f, -0.1f, 0.8f * s, 0.1f, 0.1f, 0xFFFFFF, 1f, true);
                    d.caixa(T(p[0], p[1], p[2]), -0.1f, -0.8f * s, -0.1f, 0.1f, 0.8f * s, 0.1f, 0xFFFFFF, 1f, true);
                }
            }
            for (int i = 0; i < 4; i++) {
                double a = t * 1.6 * l + i * Math.PI / 2;
                float r = 3.4f + 0.4f * sen(t * 2 + i);
                d.parte(lasca, mul(T(cx + r * cos(a), 12f + 1.2f * sen(t * 1.5 + i * 1.6), r * sen(a)), RY(t * 120f + i * 40), RZ(25f)));
            }
            for (int i = 0; i < 5; i++) {
                float f = fr(t * 0.6f + i / 5f);
                ponto(d, I(), cx + (rnd(i, l + 3) - 0.5f) * 4f, 11f + f * 6f, (rnd(i, l + 4) - 0.5f) * 4f, 0.1f, 0xE0CCFF, 1f - f, true);
            }
        }
    }

    /** Maos solares: mini sol girando embaixo da mao, raios pulsando em volta, coroa de luz e de vez em quando uma labareda em arco */
    static final class MaoSol extends Mao {
        Parte sol;

        @Override
        void montar() {
            Parte p = sol = new Parte(0, 0, 0);
            rb(p, 0, 0, 0, 3.4f, 3.4f, 3.4f, 0xFFC03A | BRILHO, 0.9f);
            rb(p, 0, 0, 0, 2.6f, 3.6f, 2.6f, 0xFFB02A | BRILHO, 0.6f);
            rb(p, 0, 0, 0, 3.6f, 2.6f, 2.6f, 0xFFD050 | BRILHO, 0.6f);
            rb(p, 0, 0, 0, 2.6f, 2.6f, 3.6f, 0xFFC03A | BRILHO, 0.6f);
            int[][] manchas = {{1, 1, 1}, {-1, 0, 1}, {0, -1, -1}, {1, -1, 0}, {-1, 1, -1}};
            for (int[] k : manchas) bx(p, k[0] * 1.2f, k[1] * 1.2f, k[2] * 1.2f, 0.8f, 0.8f, 0.8f, 0xFF8A1A | BRILHO);
            for (int[] k : manchas) bx(p, -k[1] * 1.3f, k[2] * 1.3f, -k[0] * 1.3f, 0.6f, 0.6f, 0.6f, 0xFFF0A0 | BRILHO);
        }

        @Override
        void lado(Destino d, int l, float t) {
            float cx = l * MX, cy = 9.2f + 0.4f * sen(t * 1.8);
            float[] m = mul(T(cx, cy, 0.6f), RY(t * 40f * l), RX(18f));
            d.parte(sol, mul(m, S(0.62f)));
            float pulso = 0.5f + 0.5f * sen(t * 3);
            d.caixa(m, -1.4f, -1.4f, -1.4f, 1.4f, 1.4f, 1.4f, 0xFFE070, 0.22f + 0.1f * pulso, true);
            float[] mr = mul(T(cx, cy, 0.6f), RY(-t * 25f * l), RX(t * 15f));
            int nr = 14;
            for (int i = 0; i < nr; i++) {
                float yy = 1f - 2f * (i + 0.5f) / nr, rr = (float) Math.sqrt(1f - yy * yy);
                double a = i * 2.39996;
                float dx = rr * cos(a), dz = rr * sen(a);
                float len = (i % 2 == 0 ? 1.9f : 1.1f) * (0.7f + 0.3f * sen(t * 4 + i * 1.7));
                float r0 = 1.45f;
                fio(d, mr, new float[]{r0 * dx, r0 * yy, r0 * dz}, new float[]{(r0 + len) * dx, (r0 + len) * yy, (r0 + len) * dz}, i % 2 == 0 ? 0.3f : 0.2f, i % 3 == 0 ? 0xFFF0A0 : 0xFFC030, 0.85f);
            }
            float flare = acao(t, 4f, 1.2f, l > 0 ? 2f : 0f);
            if (flare >= 0f) {
                float[] mf = mul(T(cx, cy, 0.6f), RY(rnd(1, (int) (t / 4f)) * 360f));
                for (int k = 0; k < 10; k++) {
                    float u = k / 9f;
                    if (u > flare * 1.6f) break;
                    double a = Math.PI * 0.15 + u * Math.PI * 0.7;
                    float r = 1.7f + 1.8f * sen(u * Math.PI) * sino(flare);
                    ponto(d, mf, r * cos(a), r * sen(a), 0, 0.32f * (1f - u * 0.4f), u < 0.5f ? 0xFFE070 : 0xFF7A1A, 0.9f * (1f - flare * 0.6f), true);
                }
            }
            for (int i = 0; i < 6; i++) {
                float f = fr(t * 0.8f + i / 6f);
                double a = rnd(i, l + 4) * Math.PI * 2;
                ponto(d, I(), cx + cos(a) * (1.5f + f), cy + f * 5f, 0.6f + sen(a) * (1.5f + f), 0.14f, f < 0.5f ? 0xFFF0A0 : 0xFF9A2A, 1f - f, true);
            }

        }
    }

    /** Maos de sombra: tentaculos de fumaca escura saindo da mao e se enrolando, fumaca subindo e as vezes dois olhinhos roxos aparecem */
    static final class MaoSombra extends Mao {
        @Override
        void lado(Destino d, int l, float t) {
            float cx = l * MX;
            for (int i = 0; i < 5; i++) {
                double base = i * Math.PI * 2 / 5 + t * 0.3 * l;
                float[] p = {cx + 1.6f * cos(base), 11.4f, 1.6f * sen(base)};
                float yaw = (float) base, pitch = -0.9f;
                int n = 11;
                for (int k = 0; k < n; k++) {
                    float u = k / (float) (n - 1);
                    yaw += 0.22f * sen(t * 1.6 + i * 1.3 + k * 0.5);
                    pitch += 0.17f + 0.08f * sen(t * 2.1 + i + k * 0.7);
                    float seg = 0.85f - 0.25f * u;
                    float[] q = {p[0] + seg * cos(pitch) * cos(yaw), p[1] + seg * sen(pitch), p[2] + seg * cos(pitch) * sen(yaw)};
                    float g = 0.95f - 0.7f * u;
                    float[] m = mul(ao(p, q));
                    d.caixa(m, -g / 2f, -g / 2f, -0.05f, g / 2f, g / 2f, dist(p, q) + 0.05f, k % 3 == 0 ? 0x2A1838 : 0x1A1024, 1f - 0.4f * u * u, false);
                    if (k % 2 == 0) ponto(d, I(), q[0], q[1], q[2], g * 0.75f, 0x241430, 0.25f, false);
                    p = q;
                }
                ponto(d, I(), p[0], p[1], p[2], 0.18f, 0xB06AFF, 0.9f, true);
            }
            for (int i = 0; i < 8; i++) {
                double a = i * 0.785 + t * 0.6 * l;
                ponto(d, I(), cx + 1.7f * cos(a), 11.6f + 0.8f * sen(t * 2 + i), 1.7f * sen(a), 0.75f + 0.2f * sen(t * 3 + i), 0x1A1024, 0.55f, false);
            }
            for (int i = 0; i < 10; i++) {
                float f = fr(t * 0.45f + i / 10f);
                double a = rnd(i, l + 21) * Math.PI * 2;
                float r = 1.5f + 1.5f * rnd(i, l + 22);
                ponto(d, I(), cx + r * cos(a) + f * 0.5f, 11.5f + f * 6f, r * sen(a), 0.5f + f * 0.8f, i % 2 == 0 ? 0x1E1428 : 0x2A1C38, 0.45f * (1f - f), false);
            }
            float olhos = plato(acao(t, 7f, 2.2f, l > 0 ? 3.5f : 0.5f), 0.15f, 0.15f);
            if (olhos > 0.01f) {
                float pisca = piscando(t * 1.5f, 0.2f) ? 0.2f : 1f;
                float ox = cx + l * 1.8f, oy = 9.2f, oz = 1.6f;
                for (int s = -1; s <= 1; s += 2) {
                    d.caixa(I(), ox + s * 0.45f - 0.22f, oy - 0.15f * pisca, oz, ox + s * 0.45f + 0.22f, oy + 0.15f * pisca, oz + 0.1f, 0xC88AFF, olhos, true);
                    d.caixa(I(), ox + s * 0.45f - 0.5f, oy - 0.4f, oz - 0.05f, ox + s * 0.45f + 0.5f, oy + 0.4f, oz, 0x8A4AFF, 0.2f * olhos, true);
                }
            }
        }
    }

    /** Maos de agua: anel de bolhas girando no pulso, outro anel inclinado ao contrario, um fio de agua em espiral, bolhas estourando e pingos */
    static final class MaoAgua extends Mao {
        static void bolha(Destino d, float x, float y, float z, float r, float a) {
            d.caixa(T(x, y, z), -r, -r, -r, r, r, r, 0x5AB8F0, 0.42f * a, false);
            d.caixa(T(x, y, z), -r * 0.75f, -r * 0.75f, -r * 0.75f, r * 0.75f, r * 0.75f, r * 0.75f, 0x9AD8FF, 0.25f * a, true);
            d.caixa(T(x - r * 0.35f, y + r * 0.4f, z + r * 0.35f), -r * 0.22f, -r * 0.22f, -r * 0.22f, r * 0.22f, r * 0.22f, r * 0.22f, 0xFFFFFF, 0.9f * a, true);
        }

        @Override
        void lado(Destino d, int l, float t) {
            float cx = l * MX;
            int estoura = (int) (t / 1.3f) % 10;
            float fe = fr(t / 1.3f);
            for (int i = 0; i < 10; i++) {
                double a = t * 1.2 * l + i * Math.PI / 5;
                float r = 3.0f + 0.25f * sen(t * 3 + i);
                float x = cx + r * cos(a), z = r * sen(a), y = 13.6f + 0.3f * sen(t * 2.5 + i * 1.7);
                float tam = 0.42f + 0.12f * sen(t * 4 + i * 2);
                if (i == estoura) {
                    if (fe < 0.7f) bolha(d, x, y, z, tam * (1f + 0.8f * fe / 0.7f), 1f);
                    else {
                        float f = (fe - 0.7f) / 0.3f;
                        for (int k = 0; k < 6; k++) {
                            double b = k * 1.047;
                            ponto(d, I(), x + cos(b) * f * 1.6f, y + 0.5f * sen(f * Math.PI) + (k % 2) * 0.3f, z + sen(b) * f * 1.6f, 0.12f, 0x9AD8FF, 1f - f, true);
                        }
                    }
                } else bolha(d, x, y, z, tam, 1f);
            }
            float[] inc = mul(T(cx, 11.6f, 0), RX(35f), RZ(-20f * l));
            for (int i = 0; i < 8; i++) {
                double a = -t * 1.8 * l + i * Math.PI / 4;
                float r = 2.3f;
                float wx = px(inc, r * cos(a), 0, r * sen(a)), wy = py(inc, r * cos(a), 0, r * sen(a)), wz = pz(inc, r * cos(a), 0, r * sen(a));
                bolha(d, wx, wy, wz, 0.26f + 0.06f * sen(t * 5 + i), 1f);
            }
            for (int i = 0; i < 26; i++) {
                float u = fr(i / 26f + t * 0.4f);
                double a = u * Math.PI * 5 + t * 2 * l;
                float r = 2.3f + 0.3f * sen(u * 12 + t);
                ponto(d, I(), cx + r * cos(a), 10.6f + u * 5f, r * sen(a), 0.16f * sen(u * Math.PI) + 0.05f, i % 3 == 0 ? 0xDDF2FF : 0x6AC0F0, 0.75f * sen(u * Math.PI), true);
            }

            for (int i = 0; i < 2; i++) {
                float f = fr(t * 0.7f + i / 2f);
                float x = cx + (i == 0 ? -0.8f : 0.9f), z = (i == 0 ? 0.6f : -0.5f);
                float y = 11f - f * f * 10f;
                d.caixa(I(), x - 0.16f, y - 0.3f, z - 0.16f, x + 0.16f, y + 0.2f, z + 0.16f, 0x6AC0F0, 0.8f, true);
                if (f > 0.92f) anel(d, T(x, 0.2f, z), 0.4f + (f - 0.92f) * 10f, 0, 6, 0.1f, 0xBFE4FF, 0.8f);
            }
        }
    }

    /** Maos de areia: tres espirais de areia dourada subindo pelo antebraco, graos caindo e de vez em quando um redemoinho que abre */
    static final class MaoAreia extends Mao {
        static final int[] AREIA = {0xE8C878, 0xD8B060, 0xF4DC9A, 0xC8A050};

        @Override
        void lado(Destino d, int l, float t) {
            float cx = l * MX;
            float gira = plato(acao(t, 6f, 1.8f, l > 0 ? 3f : 0f), 0.2f, 0.4f);
            for (int s = 0; s < 3; s++)
                for (int i = 0; i < 26; i++) {
                    float u = fr(i / 26f + t * 0.35f + s * 0.13f);
                    double a = u * Math.PI * 4 + t * 2.4 * l + s * Math.PI * 2 / 3;
                    float r = 2.6f + 0.6f * sen(u * Math.PI) + gira * 2.5f * u;
                    float y = 9.8f + u * 9f;
                    int c = (i + s) % 9 == 0 ? 0xFFE680 : AREIA[(i + s) % 4];
                    ponto(d, I(), cx + r * cos(a), y, r * sen(a), 0.14f + 0.08f * rnd(i, s + 3), c, 0.95f * sen(u * Math.PI) + 0.05f, c == 0xFFE680);
                }
            if (gira > 0f)
                for (int i = 0; i < 18; i++) {
                    double a = t * 5 * l + i * 0.349;
                    float r = 3.2f + 2.5f * gira + 0.6f * rnd(i, 9);
                    ponto(d, I(), cx + r * cos(a), 10.5f + 5f * rnd(i, 10), r * sen(a), 0.3f + 0.2f * rnd(i, 11), AREIA[i % 4], 0.35f * gira, false);
                }
            for (int i = 0; i < 8; i++) {
                float f = fr(t * 0.9f + i / 8f);
                float x = cx + (rnd(i, l + 12) - 0.5f) * 2.5f, z = (rnd(i, l + 13) - 0.5f) * 2.5f;
                ponto(d, I(), x + f * 0.4f, 11f - f * 10.5f, z, 0.1f, AREIA[i % 4], 0.9f * (1f - f * 0.5f), false);
            }

        }
    }

    /** Maos cosmicas: planetinha com anel orbitando a mao (com uma lua em volta dele), estrelas piscando, nebulosa girando e um cometa passando */
    static final class MaoCosmos extends Mao {
        Parte planeta, anelP, luaP;

        @Override
        void montar() {
            Parte p = planeta = new Parte(0, 0, 0);
            rb(p, 0, 0, 0, 2.6f, 2.6f, 2.6f, 0x5A7AE8, 0.7f);
            bx(p, 0, 0.5f, 0, 2.65f, 0.4f, 2.65f, 0x8A5AE8);
            bx(p, 0, -0.4f, 0, 2.62f, 0.35f, 2.62f, 0x4AC0D8);
            bx(p, 0.6f, 0.9f, 1.0f, 0.7f, 0.4f, 0.7f, 0xB8D0FF);
            bx(p, -0.7f, -0.9f, -0.9f, 0.6f, 0.3f, 0.7f, 0x3A4AB8);
            Parte a = anelP = new Parte(0, 0, 0);
            for (int k = 0; k < 8; k++) {
                float[] m = RY(k * 45f);
                a.bloco(m, -1.15f, -0.08f, 2.0f, 1.15f, 0.08f, 2.7f, k % 2 == 0 ? 0xE8D8A8 : 0xD0BC88);
                a.bloco(m, -0.9f, -0.1f, 2.25f, 0.9f, 0.1f, 2.4f, 0xA89870);
            }
            Parte l = luaP = new Parte(0, 0, 0);
            rb(l, 0, 0, 0, 0.8f, 0.8f, 0.8f, 0xC8C8D0, 0.2f);
            bx(l, 0.2f, 0.2f, 0.42f, 0.25f, 0.25f, 0.05f, 0x9A9AA4);
        }

        @Override
        void lado(Destino d, int l, float t) {
            float cx = l * MX;
            float[] orb = mul(T(cx, 12.5f, 0), RX(25f), RZ(-15f * l));
            double a = t * 0.9 * l;
            float r = 3.6f;
            float x = r * cos(a), z = r * sen(a);
            float[] pm = mul(orb, T(x, 0, z));
            float wx = px(pm, 0, 0, 0), wy = py(pm, 0, 0, 0), wz = pz(pm, 0, 0, 0);
            float[] mp = mul(T(wx, wy, wz), RZ(22f), RY(t * 60f));
            d.parte(planeta, mul(mp, S(0.8f)));
            d.parte(anelP, mul(T(wx, wy, wz), RZ(22f), RX(12f), RY(t * 20f), S(0.78f)));
            d.caixa(mp, -1.25f, -1.25f, -1.25f, 1.25f, 1.25f, 1.25f, 0x8AA8FF, 0.1f, true);
            double b = t * 3.2;
            d.parte(luaP, mul(T(wx + 1.9f * cos(b), wy + 0.5f * sen(b), wz + 1.9f * sen(b)), S(0.55f)));
            for (int i = 0; i < 24; i++) {
                double c = a - 0.05 * (i + 1) * l;
                if (i % 3 != 0) continue;
                ponto(d, orb, r * cos(c), 0, r * sen(c), 0.08f, 0xB8C8FF, 0.6f - i * 0.022f, true);
            }
            for (int i = 0; i < 9; i++) {
                double c = rnd(i, l + 31) * Math.PI * 2 + t * 0.15;
                float rr = 2.2f + 2.2f * rnd(i, l + 32), y = 9.5f + 7f * rnd(i, l + 33);
                float tw = 0.3f + 0.7f * Math.max(0f, sen(t * (2 + rnd(i, 34) * 3) + i * 2));
                float s = 0.35f * tw;
                float[] p = {cx + rr * cos(c), y, rr * sen(c)};
                d.caixa(T(p[0], p[1], p[2]), -s, -0.06f, -0.06f, s, 0.06f, 0.06f, 0xFFFFFF, tw, true);
                d.caixa(T(p[0], p[1], p[2]), -0.06f, -s, -0.06f, 0.06f, s, 0.06f, 0xFFFFFF, tw, true);
            }
            for (int i = 0; i < 12; i++) {
                double c = t * 0.35 * -l + i * 0.524;
                float rr = 2.4f + 0.8f * sen(t * 0.7 + i * 1.3);
                ponto(d, I(), cx + rr * cos(c), 11f + 3f * rnd(i, l + 35) + 0.4f * sen(t + i), rr * sen(c), 0.9f + 0.3f * sen(t * 1.5 + i),
                        i % 3 == 0 ? 0x8A4AE8 : (i % 3 == 1 ? 0x4A6AE8 : 0xE84AB8), 0.1f, true);
            }
            float cometa = acao(t, 6f, 0.9f, l > 0 ? 3.3f : 0.3f);
            if (cometa >= 0f) {
                float[] c0 = {cx - 5f * l, 17f, -3f}, c1 = {cx + 5f * l, 9f, 3f};
                float[] p = {c0[0] + (c1[0] - c0[0]) * cometa, c0[1] + (c1[1] - c0[1]) * cometa, c0[2] + (c1[2] - c0[2]) * cometa};
                ponto(d, I(), p[0], p[1], p[2], 0.25f, 0xFFFFFF, 1f, true);
                for (int k = 1; k < 8; k++) {
                    float u = cometa - k * 0.03f;
                    if (u < 0) break;
                    ponto(d, I(), c0[0] + (c1[0] - c0[0]) * u, c0[1] + (c1[1] - c0[1]) * u, c0[2] + (c1[2] - c0[2]) * u, 0.22f - k * 0.025f, k < 3 ? 0xDDE8FF : 0x8AA8FF, 0.8f - k * 0.1f, true);
                }
            }
        }
    }

    /** Maos de folha: cipos enrolados no antebraco com folhas balancando e florzinhas que abrem; folhas caindo e polen */
    static final class MaoFolha extends Mao {
        Parte[] cipo;
        Parte folha, folha2, petala, miolo;
        float[][][] folhas;

        @Override
        void montar() {
            cipo = new Parte[2];
            folhas = new float[2][][];
            for (int l = 0; l < 2; l++) {
                int s = l == 0 ? -1 : 1;
                Parte p = cipo[l] = new Parte(0, 0, 0);
                java.util.List<float[]> fl = new java.util.ArrayList<float[]>();
                for (int v = 0; v < 2; v++) {
                    float[] ant = null;
                    int n = 40;
                    for (int i = 0; i <= n; i++) {
                        float u = i / (float) n;
                        double a = u * Math.PI * 2 * 2.2 + v * Math.PI;
                        float[] c = sq(a, 2.35f + 0.1f * (float) Math.sin(u * 30));
                        float[] q = {s * MX + c[0], 11.8f + u * 8f, c[1]};
                        if (ant != null) p.seg(ant, q, 0.42f, v == 0 ? 0x3A7A2A : 0x2E6422);
                        if (i % 6 == 3) fl.add(new float[]{q[0], q[1], q[2], graus(Math.atan2(c[0], c[1])), i + v * 50});
                        ant = q;
                    }
                }
                folhas[l] = fl.toArray(new float[0][]);
            }
            Parte f = folha = new Parte(0, 0, 0);
            f.bloco(I(), -0.5f, 0, -0.1f, 0.5f, 1.3f, 0.1f, 0x4A9A34);
            f.bloco(I(), -0.3f, 1.3f, -0.1f, 0.3f, 1.8f, 0.1f, 0x5AAA3E);
            f.bloco(I(), -0.07f, 0.05f, -0.14f, 0.07f, 1.5f, 0.14f, 0x7AC85A);
            Parte f2 = folha2 = new Parte(0, 0, 0);
            f2.bloco(I(), -0.45f, 0, -0.1f, 0.45f, 1.1f, 0.1f, 0x3A8A2C);
            f2.bloco(I(), -0.25f, 1.1f, -0.1f, 0.25f, 1.5f, 0.1f, 0x4A9A34);
            Parte p = petala = new Parte(0, 0, 0);
            p.bloco(I(), -0.3f, 0.05f, -0.08f, 0.3f, 0.75f, 0.08f, 0xF8B4D0);
            p.bloco(I(), -0.18f, 0.75f, -0.08f, 0.18f, 1.0f, 0.08f, 0xFFD0E4);
            Parte m = miolo = new Parte(0, 0, 0);
            m.bloco(I(), -0.3f, -0.3f, -0.1f, 0.3f, 0.3f, 0.3f, 0xF5D04A);
        }

        @Override
        void lado(Destino d, int l, float t) {
            int li = l < 0 ? 0 : 1;
            d.parte(cipo[li], I());
            float[][] fs = folhas[li];
            for (int i = 0; i < fs.length; i++) {
                float[] f = fs[i];
                float balanca = 12f * sen(t * 2.2 + f[4] * 0.7) + 6f * sen(t * 5.3 + f[4]);
                float[] m = mul(T(f[0], f[1], f[2]), RY(f[3]), RX(55f + balanca), RZ((i % 3 - 1) * 30f));
                if (i % 4 == 1) {
                    float abre = suave(lim(0.5f + sen(t * 0.7 + i)));
                    float[] fm = mul(T(f[0], f[1], f[2]), RY(f[3]), RX(-10f + balanca * 0.3f));
                    d.parte(miolo, fm);
                    for (int k = 0; k < 5; k++) d.parte(petala, mul(fm, RZ(k * 72f), RX(70f - 65f * abre)));
                } else d.parte(i % 2 == 0 ? folha : folha2, m);
            }
            float cai = fr(t / 3.5f + (l > 0 ? 0.5f : 0f));
            if (cai < 0.8f) {
                float f = cai / 0.8f;
                float x = l * MX + l * 2.6f + sen(f * 9) * 1.2f, y = 17f - f * 16f, z = 1.2f + cos(f * 7) * 1f;
                d.parte(folha2, mul(T(x, y, z), RZ(sen(f * 9) * 50f), RX(60f + 30f * sen(f * 7)), RY(f * 200f)));
            }
            for (int i = 0; i < 4; i++) {
                float f = fr(t * 0.4f + i / 4f);
                ponto(d, I(), l * MX + (rnd(i, l + 7) - 0.5f) * 5f + sen(t + i) * 0.5f, 12f + 7f * rnd(i, l + 8) + f * 3f, (rnd(i, l + 9) - 0.5f) * 5f, 0.1f, 0xFFF080, 1f - f, true);
            }
        }
    }

    /** Maos de ectoplasma: gosma verde cobrindo a mao, pingos que esticam, caem e espirram, bolhas subindo e vapor fantasma */
    static final class MaoEcto extends Mao {
        @Override
        void lado(Destino d, int l, float t) {
            float cx = l * MX;
            for (int i = 0; i < 7; i++) {
                double a = i * 0.898 + 0.3;
                float r = 1.65f + 0.25f * sen(t * 2 + i);
                float x = cx + r * cos(a), z = r * sen(a), y = 12.6f + 0.6f * sen(t * 1.7 + i * 2) - (i % 2) * 0.8f;
                float s = 0.75f + 0.15f * sen(t * 2.6 + i * 1.3);
                d.caixa(I(), x - s, y - s, z - s, x + s, y + s, z + s, 0x5AE85A, 0.55f, false);
            }
            d.caixa(I(), cx - 2.15f, 11.4f, -2.15f, cx + 2.15f, 14.2f, 2.15f, 0x6AF05A, 0.38f, false);
            d.caixa(I(), cx - 2.3f, 11.0f, -2.3f, cx + 2.3f, 14.6f, 2.3f, 0x7AFF6A, 0.05f + 0.03f * sen(t * 3), true);
            for (int i = 0; i < 4; i++) {
                float u = fr(t * 0.38f + i / 4f + (l > 0 ? 0.12f : 0f)) * 2f;
                float x = cx + (i % 2 == 0 ? -1f : 1f) * (0.4f + i * 0.35f) * l, z = (i - 1.5f) * 0.7f;
                if (u < 1f) {
                    float s = suave(u);
                    float len = 0.4f + 2.2f * s;
                    d.caixa(I(), x - 0.2f, 11.4f - len, z - 0.2f, x + 0.2f, 11.5f, z + 0.2f, 0x5AE85A, 0.75f, false);
                    float b = 0.25f + 0.3f * s;
                    d.caixa(I(), x - b, 11.4f - len - b * 1.4f, z - b, x + b, 11.4f - len + b * 0.4f, z + b, 0x6AF05A, 0.8f, false);
                    d.caixa(I(), x - b * 0.4f, 11.4f - len - b * 0.6f, z + b * 0.6f, x, 11.4f - len, z + b, 0xD8FFC8, 0.9f, true);
                } else if (u < 1.6f) {
                    float f = (u - 1f) / 0.6f;
                    float y = 8.8f - f * f * 8.6f;
                    d.caixa(I(), x - 0.42f, y - 0.6f, z - 0.42f, x + 0.42f, y + 0.4f, z + 0.42f, 0x6AF05A, 0.8f, false);
                    d.caixa(I(), x - 0.2f, y + 0.4f, z - 0.15f, x + 0.2f, y + 1.2f * (1f - f), z + 0.15f, 0x5AE85A, 0.6f, false);
                } else {
                    float f = (u - 1.6f) / 0.4f;
                    d.caixa(I(), x - 0.6f - f * 0.8f, 0.05f, z - 0.6f - f * 0.8f, x + 0.6f + f * 0.8f, 0.2f, z + 0.6f + f * 0.8f, 0x5AE85A, 0.65f * (1f - f), false);
                    for (int k = 0; k < 6; k++) {
                        double a = k * 1.047 + i;
                        ponto(d, I(), x + cos(a) * f * 1.8f, 0.3f + sen(f * Math.PI) * 1.4f, z + sen(a) * f * 1.8f, 0.16f, 0x7AFF6A, 1f - f, true);
                    }
                }
            }
            for (int i = 0; i < 6; i++) {
                float f = fr(t * 0.7f + i / 6f);
                float x = cx + (rnd(i, l + 41) - 0.5f) * 3f, z = (rnd(i, l + 42) - 0.5f) * 3f;
                float r = 0.18f + 0.12f * rnd(i, 43);
                if (f < 0.85f) d.caixa(I(), x - r, 11.8f + f * 2.4f - r, z - r, x + r, 11.8f + f * 2.4f + r, z + r, 0xC8FFB8, 0.7f, true);
                else anel(d, T(x, 14.2f, z), 0.2f + (f - 0.85f) * 4f, 0, 6, 0.06f, 0xC8FFB8, 1f);
            }
            for (int i = 0; i < 6; i++) {
                float f = fr(t * 0.32f + i / 6f);
                ponto(d, I(), cx + (rnd(i, l + 44) - 0.5f) * 3f + sen(t * 2 + i) * 0.6f * f, 13.5f + f * 6f, (rnd(i, l + 45) - 0.5f) * 3f, 0.5f + f * 0.8f, 0x8AFF7A, 0.22f * (1f - f), true);
            }
        }
    }
}
