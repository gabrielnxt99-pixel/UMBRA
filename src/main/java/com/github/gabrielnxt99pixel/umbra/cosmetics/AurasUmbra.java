package com.github.gabrielnxt99pixel.umbra.cosmetics;

import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Destino;
import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Parte;
import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Pet;

import java.util.Map;

import static com.github.gabrielnxt99pixel.umbra.cosmetics.PetsExtras.*;
import static com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.*;

/**
 * Auras novas, feitas a partir do video: usam o mesmo motor dos pets (blocos + particulas),
 * desenhadas em volta do jogador. Espaco P: pes y=0, topo da cabeca y=32, frente +z.
 */
public final class AurasUmbra {

    private AurasUmbra() {}

    /** id -> nome (ids curtos: o servidor aceita no maximo 24 letras no valor) */
    public static final String[][] LISTA = juntar(AurasEpicas.LISTA, new String[][]{
            {"folhas", "Cristais Verdes"}, {"almas", "Almas Penadas"}, {"fumaca", "Fumaça Sombria"},
            {"vazio", "Vórtice do Vazio"}, {"runas", "Runas Negras"}, {"brasas", "Brasas"}, {"onda", "Onda"},
            {"aneldagua", "Anel d'Água"}, {"tempestade", "Tempestade"}, {"sombras", "Sombras"}, {"nevoa", "Névoa"}});

    private static String[][] juntar(String[][] a, String[][] b) {
        String[][] r = new String[a.length + b.length][];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }

    public static boolean existe(String id) {
        for (String[] l : LISTA) if (l[0].equals(id)) return true;
        return false;
    }

    static void registrar(Map<String, Pet> m) {
        m.put("folhas", new Folhas());
        m.put("almas", new Almas());
        m.put("fumaca", new Fumaca());
        m.put("vazio", new Vazio());
        m.put("runas", new Runas());
        m.put("brasas", new Brasas());
        m.put("onda", new Onda());
        m.put("aneldagua", new AnelDagua());
        m.put("tempestade", new Tempestade());
        m.put("sombras", new Sombras());
        m.put("nevoa", new Nevoa());
    }

    abstract static class Aura extends Pet {
        @Override
        void montar() {
        }

        @Override
        void cartao(Destino d, float t) {
            desenhar(d, t);
        }
    }

    static float graus(double a) {
        return (float) Math.toDegrees(a);
    }

    /** caminho "aleatorio" e suave em volta do jogador (soma de ondas que nunca se repetem), sempre fora do corpo */
    static float[] vaga(int i, float t, float raio, float y0, float y1) {
        float x = raio * (0.6f * sen(t * 0.31 + i * 1.7) + 0.4f * sen(t * 0.77 + i * 2.9) + 0.2f * sen(t * 1.37 + i * 4.1));
        float z = raio * (0.6f * cos(t * 0.27 + i * 2.3) + 0.4f * sen(t * 0.63 + i * 0.9) + 0.2f * cos(t * 1.21 + i * 3.3));
        float r = (float) Math.sqrt(x * x + z * z), min = 7.5f;
        if (r < min) {
            if (r < 0.001f) { x = min; z = 0; } else { x *= min / r; z *= min / r; }
        }
        float y = y0 + (y1 - y0) * lim(0.5f + 0.3f * sen(t * 0.45 + i * 1.3) + 0.2f * sen(t * 1.1 + i * 0.4));
        return new float[]{x, y, z};
    }

    /** matriz no ponto do caminho, virada para onde esta indo */
    static float[] vagaOlhando(int i, float t, float raio, float y0, float y1) {
        float[] a = vaga(i, t, raio, y0, y1), b = vaga(i, t + 0.08f, raio, y0, y1);
        float dx = b[0] - a[0], dz = b[2] - a[2], dy = b[1] - a[1];
        float yaw = graus(Math.atan2(dx, dz)), pitch = graus(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz) + 1e-4));
        return mul(T(a[0], a[1], a[2]), RY(yaw), RX(Math.max(-35f, Math.min(35f, pitch))));
    }

    // =====================================================================

    /** Cristais verdes: aglomerados de cristal verde-limao com pontas brilhando, girando e flutuando, com lascas soltas */
    static final class Folhas extends Aura {
        Parte grande, medio, lasca;

        @Override
        void montar() {
            grande = aglomerado(6, 5.2f, 1);
            medio = aglomerado(4, 3.6f, 2);
            Parte l = lasca = new Parte(0, 0, 0);
            prisma(l, I(), 0.8f, 2.0f, 0x9AE830);
        }

        /** prisma de cristal em pe na matriz m: corpo chanfrado, ponta mais clara e brilho na pontinha */
        static void prisma(Parte p, float[] m, float w, float h, int cor) {
            rbm(p, mul(m, T(0, h / 2f, 0)), w, h, w, cor, w * 0.32f);
            rbm(p, mul(m, T(0, h + w * 0.28f, 0)), w * 0.62f, w * 0.6f, w * 0.62f, 0xC8FF6A, w * 0.18f);
            bxm(p, mul(m, T(0, h + w * 0.7f, 0)), w * 0.28f, w * 0.35f, w * 0.28f, 0xF0FFB0 | BRILHO);
            p.bloco(mul(m, T(w * 0.32f, h * 0.5f, w * 0.32f), RY(45)), -0.06f, -h * 0.4f, -0.06f, 0.06f, h * 0.4f, 0.06f, 0xE0FF9A | BRILHO);
        }

        static Parte aglomerado(int n, float alto, int semente) {
            Parte p = new Parte(0, 0, 0);
            rb(p, 0, 0, 0, 2.6f, 1.4f, 2.6f, 0x4E8A1E, 0.5f);
            int[] cores = {0x9AE830, 0x86D42A, 0xA8F03A, 0x7CC824};
            for (int k = 0; k < n; k++) {
                float ang = k * 360f / n + rnd(k, semente) * 30f;
                float inc = k == 0 ? 0f : 25f + 20f * rnd(k, semente + 5);
                float h = k == 0 ? alto : alto * (0.45f + 0.35f * rnd(k, semente + 9));
                float w = k == 0 ? 1.5f : 0.9f + 0.4f * rnd(k, semente + 3);
                prisma(p, mul(T(0, 0.3f, 0), RY(ang), RX(inc)), w, h, cores[k % 4]);
            }
            return p;
        }

        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < 5; i++) {
                float[] pos = vaga(i, t * 0.8f, 10f, 4f, 28f);
                float[] m = mul(T(pos[0], pos[1], pos[2]), RY(t * (30f + i * 8f) + i * 70f), RX(25f * sen(t * 0.7 + i)), RZ(20f * sen(t * 0.5 + i * 2)));
                d.parte(i % 2 == 0 ? grande : medio, m);
                ponto(d, m, 0, 3f + 2f * sen(t * 3 + i), 0, 0.9f, 0xC8FF6A, 0.18f + 0.1f * sen(t * 4 + i), true);
                for (int k = 0; k < 2; k++) {
                    float f = fr(t * 0.6f + i * 0.37f + k * 0.5f);
                    ponto(d, I(), pos[0] + (rnd(i, k + 7) - 0.5f) * 4f, pos[1] - f * 4f, pos[2] + (rnd(i, k + 9) - 0.5f) * 4f, 0.22f, 0xE8FF8A, 1f - f, true);
                }
            }
            for (int i = 0; i < 6; i++) {
                double an = -t * 0.9 + i * Math.PI / 3;
                float y = 6f + i * 4f + 1.5f * sen(t * 2 + i);
                d.parte(lasca, mul(T(8.5f * sen(an), y, 8.5f * cos(an)), RY(t * 120f + i * 60), RX(40f + i * 20)));
            }
        }
    }

    /** Almas penadas: cabecas de capuz roxo vagando sem rumo em volta, com o rabo de fantasma seguindo o caminho */
    static final class Almas extends Aura {
        Parte cabeca, gomo;

        @Override
        void montar() {
            Parte h = cabeca = new Parte(0, 0, 0);
            rb(h, 0, 0, 0, 4.4f, 4.2f, 4.2f, 0x2A1A40, 0.8f);
            rb(h, 0, 0.7f, -0.4f, 4.8f, 3.4f, 3.8f, 0x3A2456, 0.7f);
            rb(h, 0, 2.4f, -1.4f, 2.0f, 1.4f, 2.0f, 0x3A2456, 0.4f);
            rb(h, 0, -0.3f, 1.95f, 3.0f, 2.8f, 0.6f, 0x120A1E, 0.3f);
            for (int l = -1; l <= 1; l += 2)
                h.bloco(M(l * 0.75f, 0.15f, 2.28f, 0, 0, l * 20), -0.6f, -0.3f, 0, 0.6f, 0.3f, 0.15f, 0x3FFFD0 | BRILHO);
            bx(h, 0, -1.0f, 2.3f, 1.3f, 0.22f, 0.12f, 0x2FD8B0 | BRILHO);
            gomo = PetsExtras.gomo(0x2FD8B0 | BRILHO, 0x1FA890 | BRILHO);
        }

        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < 4; i++) {
                float[][] p = new float[7][];
                for (int j = 0; j < 7; j++) {
                    float[] q = vaga(i + 10, t - j * 0.18f, 12f, 7f, 28f);
                    p[j] = new float[]{q[0], q[1] - 0.8f - j * 0.25f + 0.4f * sen(t * 5 - j + i), q[2]};
                }
                corrente(d, I(), gomo, p, 1.5f, 0.3f);
                d.parte(cabeca, mul(vagaOlhando(i + 10, t, 12f, 7f, 28f), RZ(10f * sen(t * 3 + i)), S(1.2f)));
                float f = fr(t * 1.2f + i * 0.3f);
                ponto(d, I(), p[6][0], p[6][1] - f * 2f, p[6][2], 0.3f * (1f - f) + 0.1f, 0x6FFFE0, 0.7f * (1f - f), true);
            }
        }
    }

    /** Fumaca sombria: nuvens de fumaca escura subindo e girando em volta do corpo, com fiapos */
    static final class Fumaca extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < 70; i++) {
                float vida = fr(t * (0.22f + 0.08f * rnd(i, 61)) + rnd(i, 62));
                double an = rnd(i, 63) * Math.PI * 2 + t * (0.7 + 0.4 * rnd(i, 64)) * (i % 2 == 0 ? 1 : -1) + vida * 2.0;
                float r = 5f + 3.5f * rnd(i, 65) + vida * 2.5f;
                float y = 1f + vida * 30f + 1.5f * sen(t + i);
                float s = 0.8f + 2.2f * vida * (0.6f + 0.6f * rnd(i, 66));
                int cor = i % 4 == 0 ? 0x2A2A32 : (i % 4 == 1 ? 0x1A1A20 : 0x0E0E12);
                float alfa = (0.55f + 0.2f * rnd(i, 67)) * sino(vida);
                ponto(d, mul(T(r * sen(an), y, r * cos(an)), RY(t * 40f + i * 23), RX(i * 31f)), 0, 0, 0, s, cor, alfa, false);
            }
            for (int i = 0; i < 6; i++) {
                float y = 4f + i * 4.5f + sen(t + i);
                double a0 = t * 1.4 * (i % 2 == 0 ? 1 : -1) + i * 1.7;
                float vida = fr(t * 0.35f + rnd(i, 7)), alfa = 0.8f * sino(vida);
                float[] ant = null;
                for (int k = 0; k <= 7; k++) {
                    double an = a0 - (i % 2 == 0 ? 1 : -1) * 1.6f * k / 7f;
                    float rr = 7f + rnd(i, 5) * 2f;
                    float[] p = {rr * sen(an), y + 0.5f * sen(an * 2 + t), rr * cos(an)};
                    if (ant != null) fio(d, I(), ant, p, 1.1f * (1f - k / 8f) + 0.2f, 0x0C0C10, alfa);
                    ant = p;
                }
            }
        }
    }

    /** Vortice do vazio: cubos pretos subindo em espiral dos pes e engolindo o corpo (nada passa para dentro do chao) */
    static final class Vazio extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < 46; i++) {
                float f = fr(t * 0.3f + rnd(i, 11));
                double an = rnd(i, 12) * Math.PI * 2 + t * (0.9 + 0.5 * rnd(i, 13)) + f * 2.5;
                float r = (7.5f - f * 3.5f) * (0.8f + 0.4f * rnd(i, 14));
                float s = (2.6f - f * 1.8f) * (0.7f + 0.6f * rnd(i, 15));
                float alfa = 0.95f * Math.min(1f, (1f - f) * 3f) * Math.min(1f, f * 8f);
                // o cubo gira, entao a meia diagonal (s * 1.75) e o quanto ele pode descer: fica sempre acima do chao
                float y = Math.max(s * 1.75f + 0.05f, f * 24f);
                float[] m = mul(T(r * sen(an), y, r * cos(an)), RY(graus(an) + t * 60f), RX(i * 37f + t * 40f));
                ponto(d, m, 0, 0, 0, s, i % 5 == 0 ? 0x1A0C26 : 0x050507, alfa, false);
            }
            for (int k = 0; k < 14; k++) {
                double an = k * Math.PI / 7 + t * 0.6;
                d.caixa(mul(T(6f * sen(an), 0, 6f * cos(an)), RY(graus(an))), -1.6f, 0.05f, -1.4f, 1.6f, 1.6f, 1.4f, 0x050507, 0.85f, false);
            }
        }
    }

    /** Runas negras: losangos duplos pretos girando devagar e flutuando em volta */
    static final class Runas extends Aura {
        Parte runa;

        @Override
        void montar() {
            Parte p = runa = new Parte(0, 0, 0);
            for (int l = -1; l <= 1; l += 2) {
                float ox = l * 0.9f;
                float[][] v = {{ox, 2.2f}, {ox + 1.6f, 0}, {ox, -2.2f}, {ox - 1.6f, 0}};
                for (int k = 0; k < 4; k++) {
                    float[] a = v[k], b = v[(k + 1) % 4];
                    p.seg(new float[]{a[0], a[1], l * 0.3f}, new float[]{b[0], b[1], l * 0.3f}, 0.55f, l < 0 ? 0x141418 : 0x22222A);
                    p.seg(new float[]{ox + (a[0] - ox) * 0.5f, a[1] * 0.5f, l * 0.3f}, new float[]{ox + (b[0] - ox) * 0.5f, b[1] * 0.5f, l * 0.3f}, 0.3f, 0x2E2E38);
                }
            }
        }

        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < 9; i++) {
                double an = t * 0.35 + i * 0.7;
                float r = 8f + 3f * rnd(i, 31);
                float y = 4f + 26f * rnd(i, 32) + 1.2f * sen(t * 1.4 + i);
                d.parte(runa, mul(T(r * sen(an), y, r * cos(an)), RY(t * 70f + i * 40f), RZ(20f * sen(t + i)), S(0.7f + 0.4f * rnd(i, 33))));
            }
            for (int i = 0; i < 12; i++) {
                float f = fr(t * 0.25f + rnd(i, 34));
                double an = rnd(i, 35) * Math.PI * 2 + t * 0.3;
                ponto(d, I(), 10f * sen(an), 2f + f * 30f, 10f * cos(an), 0.25f, 0x0C0C10, 0.8f * sino(f), false);
            }
        }
    }

    /** Brasas: chaminhas laranja e magenta subindo em espiral, piscando, com faiscas */
    static final class Brasas extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < 16; i++) {
                float f = fr(t * 0.42f + rnd(i, 21));
                double an = rnd(i, 22) * Math.PI * 2 + t * 0.5 + f * 1.5;
                float r = 7f + 3f * rnd(i, 23);
                float x = r * sen(an), y = 2f + f * 28f, z = r * cos(an);
                float pisca = 0.75f + 0.25f * sen(t * 14 + i * 3);
                float alfa = sino(f);
                int base = i % 3 == 0 ? 0xE8307A : 0xFF6A1A;
                ponto(d, I(), x, y, z, 0.8f * pisca, base, alfa, true);
                ponto(d, I(), x, y + 1.1f, z, 0.56f * pisca, i % 3 == 0 ? 0xFF5AA0 : 0xFFA02A, alfa, true);
                ponto(d, I(), x + 0.15f * sen(t * 9 + i), y + 2.0f, z, 0.32f * pisca, 0xFFE07A, alfa, true);
            }
            for (int i = 0; i < 10; i++) {
                float f = fr(t * 0.9f + rnd(i, 24));
                double an = rnd(i, 25) * Math.PI * 2;
                ponto(d, I(), 8f * sen(an), 3f + f * 26f, 8f * cos(an), 0.15f, 0xFFD040, 1f - f, true);
            }
        }
    }

    /** Onda: tres ondas que quebram girando em volta dos pes, espuma, respingos e um estouro de agua de vez em quando */
    static final class Onda extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            for (int k = 0; k < 20; k++) {
                double an = k * Math.PI / 10 + t * 0.4;
                d.caixa(mul(T(5f * sen(an), 0, 5f * cos(an)), RY(graus(an))), -1.0f, 0.05f, -2.0f, 1.0f, 0.4f, 2.0f, 0x2A7AE8, 0.55f, false);
            }
            float vao = 2.1f;
            for (int c = 0; c < 3; c++) {
                double centro = t * 1.8 + c * Math.PI * 2 / 3;
                for (int k = 0; k < 15; k++) {
                    float u = k / 14f;
                    double an = centro - vao * u;
                    float forma = (float) Math.pow(Math.sin(u * Math.PI), 0.8);
                    float h = 0.6f + 7f * forma * (0.85f + 0.15f * sen(t * 4 + k + c));
                    float r = 6f + 0.4f * sen(t * 3 + k);
                    float curva = 1.0f * forma;
                    float[] m = mul(T(r * sen(an), 0, r * cos(an)), RY(graus(an)));
                    d.caixa(m, -0.55f, 0.05f, -0.75f, 0.55f, h * 0.55f, 0.75f, 0x1F6FD8, 0.9f, false);
                    d.caixa(m, -0.5f + curva * 0.4f, h * 0.55f, -0.6f, 0.5f + curva * 0.4f, h * 0.85f, 0.6f, 0x4A9CFF, 0.9f, false);
                    d.caixa(m, -0.45f + curva, h * 0.8f, -0.55f, 0.45f + curva, h, 0.45f, 0x8FD0FF, 0.92f, false);
                    d.caixa(m, -0.4f + curva * 1.2f, h, -0.45f, 0.4f + curva * 1.2f, h + 0.35f, 0.35f, 0xF2FAFF, 0.95f, true);
                }
                for (int i = 0; i < 5; i++) {
                    float f = fr(t * 1.5f + i / 5f + c * 0.3f);
                    double an = centro - vao * 0.5 + f * 0.5;
                    float rr = 6f + f * 2.5f;
                    ponto(d, I(), rr * sen(an), 7.5f + f * 3f - f * f * 8f, rr * cos(an), 0.32f, 0xCFEFFF, 1f - f, false);
                }
            }
            float estouro = acao(t, 4f, 1.2f, 1f);
            if (estouro >= 0f)
                for (int i = 0; i < 18; i++) {
                    double an = i * Math.PI / 9;
                    float rr = 2f + estouro * 7f;
                    ponto(d, I(), rr * sen(an), 0.5f + 12f * estouro - 14f * estouro * estouro, rr * cos(an), 0.4f, i % 2 == 0 ? 0x9FD8FF : 0xFFFFFF, 1f - estouro, false);
                }
            for (int k = 0; k < 2; k++) {
                float f = fr(t * 0.7f + k * 0.5f);
                anel(d, I(), 7f + f * 5f, 0.15f, 24, 0.25f, 0xBFE6FF, 0.6f * (1f - f));
            }
        }
    }

    /** Anel d'agua: a fita de agua sobe e desce pelo corpo, inclina para todo lado e troca o sentido do giro */
    static final class AnelDagua extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            float y = 15f + 9f * sen(t * 0.5);
            float[] base = mul(T(0, y, 0), RX(25f * sen(t * 0.8)), RZ(20f * cos(t * 0.6)));
            double a0 = 6.9 * sen(t * 0.35) + t * 0.5;
            float sentido = cos(t * 0.35) * 2.4f + 0.5f >= 0 ? 1f : -1f;
            float raioBase = 7.5f + 1f * sen(t * 0.9);
            int n = 32;
            float arco = 5.0f;
            for (int k = 0; k < n; k++) {
                float u = k / (float) (n - 1);
                double an = a0 - sentido * arco * u;
                float r = raioBase + 0.5f * sen(an * 3 + t * 4);
                float corpo = (float) Math.sin(u * Math.PI);
                float esp = 0.6f + 2.2f * corpo, alt = 0.8f + 3.2f * corpo * (0.8f + 0.2f * sen(t * 5 + k));
                float[] m = mul(base, T(r * sen(an), 0.6f * sen(an * 2 + t * 3), r * cos(an)), RY(graus(an)));
                d.caixa(m, -0.8f, -alt / 2f, -esp / 2f, 0.8f, alt / 2f, esp / 2f, k % 3 == 0 ? 0x4AA0FF : 0x2F86F0, 0.95f, false);
                d.caixa(m, -0.8f, alt / 2f - 0.35f, esp / 2f - 0.2f, 0.8f, alt / 2f, esp / 2f + 0.05f, 0xBFE6FF, 0.85f, true);
            }
            for (int i = 0; i < 10; i++) {
                float f = fr(t * 1.4f + i / 10f);
                double an = a0 + sentido * f * 0.8;
                float rr = raioBase + f * 3f;
                ponto(d, mul(base, T(rr * sen(an), (rnd(i, 41) - 0.5f) * 3f - f * f * 3f, rr * cos(an))), 0, 0, 0, 0.3f, 0x9FD8FF, 1f - f, false);
            }
        }
    }

    /** Tempestade: uma nuvem fofa de pixel (branca em cima, azulada embaixo) em cima da cabeca, chuva, respingos e raio */
    static final class Tempestade extends Aura {
        Parte nuvem;

        /** bolotas da nuvem: (x, y, z, raio) em pixels; a base e cortada reta */
        static final float[][] BOLOTAS = {{0, 5, 0, 6.2f}, {-6.5f, 3, 0.5f, 4.8f}, {7, 3.5f, -0.5f, 5.2f}, {-11.5f, 1.6f, 0, 3.2f},
                {12, 1.6f, 0.5f, 3.0f}, {-3, 7.5f, 0, 4.0f}, {3.5f, 7.0f, 0, 3.8f}, {0, 2, 2.5f, 5f}, {0, 2, -2.5f, 5f}};

        @Override
        void montar() {
            Parte n = nuvem = new Parte(0, 0, 0);
            for (int x = -16; x <= 16; x++)
                for (int y = 0; y <= 14; y++)
                    for (int z = -7; z <= 7; z++) {
                        boolean dentro = false;
                        for (float[] b : BOLOTAS) {
                            float dx = (x + 0.5f - b[0]) / b[3], dy = (y + 0.5f - b[1]) / b[3], dz = (z + 0.5f - b[2]) / (b[3] * 0.72f);
                            if (dx * dx + dy * dy + dz * dz <= 1f) { dentro = true; break; }
                        }
                        if (!dentro) continue;
                        int cor;
                        // cores de tempestade: escura embaixo, cinza-azulada no meio, mais clara em cima
                        if (y == 0) cor = 0x2E3440;
                        else if (y == 1) cor = 0x3A414E;
                        else if (y == 2) cor = hash(x, y, z, 5) % 3 == 0 ? 0x3A414E : 0x48505E;
                        else if (y <= 4) cor = hash(x, y, z, 6) % 4 == 0 ? 0x48505E : 0x56606F;
                        else if (y <= 7) cor = hash(x, y, z, 7) % 5 == 0 ? 0x56606F : 0x646E7E;
                        else cor = hash(x, y, z, 8) % 6 == 0 ? 0x646E7E : 0x737E8F;
                        n.caixa(x, y, z, x, y, z, cor(cor));
                    }
        }

        @Override
        void desenhar(Destino d, float t) {
            float raio = acao(t, 7f, 0.4f, 3f);
            float[] nm = mul(T(0, 39f + 0.6f * sen(t * 0.8), 0), RY(6f * sen(t * 0.25)), RZ(2f * sen(t * 0.6)));
            d.parte(nuvem, nm);
            // nevoa de agua nas bordas da nuvem: tufos azulados translucidos girando devagar em volta
            for (int i = 0; i < 42; i++) {
                float[] b = BOLOTAS[i % 5];
                double an = rnd(i, 91) * Math.PI * 2 + t * (0.25 + 0.2 * rnd(i, 92)) * (i % 2 == 0 ? 1 : -1);
                float rr = b[3] + 0.8f + 1.2f * rnd(i, 93);
                float x = b[0] + rr * cos(an), z = b[2] + rr * 0.72f * sen(an), y = Math.max(0.5f, b[1] - 0.5f + 2.5f * (rnd(i, 94) - 0.5f) + 0.6f * sen(t + i));
                float s = 1.0f + 0.9f * rnd(i, 95) + 0.3f * sen(t * 1.3 + i);
                ponto(d, nm, x, y, z, s, i % 3 == 0 ? 0xB8CCDD : 0x93A8BC, 0.22f + 0.08f * sen(t * 1.7 + i), false);
            }
            for (int i = 0; i < 10; i++) {
                float f = fr(t * 0.25f + rnd(i, 96));
                ponto(d, nm, (rnd(i, 97) - 0.5f) * 26f, -f * 4f, (rnd(i, 98) - 0.5f) * 9f, 1.2f + f * 1.2f, 0xA9BDD0, 0.2f * (1f - f), false);
            }
            if (raio >= 0f) {
                ponto(d, nm, 0, 5f, 0, 8f, 0xFFFFFF, 0.3f * (1f - raio), true);
                int q = (int) (t * 20);
                float[] ant = {0, 38.5f, 0};
                float gx = (rnd(q, 1) - 0.5f) * 10f, gz = (rnd(q, 2) - 0.5f) * 6f;
                for (int k = 1; k <= 8; k++) {
                    float u = k / 8f;
                    float[] c = {gx * u + (rnd(k, q) - 0.5f) * 3f * (1f - u), 38.5f * (1f - u), gz * u + (rnd(k, q + 1) - 0.5f) * 3f * (1f - u)};
                    fio(d, I(), ant, c, 0.4f, 0xFFF6B0, 1f - raio * 0.5f);
                    ant = c;
                }
            }
            for (int i = 0; i < 24; i++) {
                float f = fr(t * 1.3f + rnd(i, 41));
                float x = (rnd(i, 42) - 0.5f) * 24f, z = (rnd(i, 43) - 0.5f) * 8f, y = 38.5f - f * 38.5f;
                fio(d, I(), new float[]{x, y, z}, new float[]{x, y - 1.8f, z}, 0.28f, 0x6FB4E0, 0.85f);
            }
            for (int i = 0; i < 7; i++) {
                float f = fr(t * 1.5f + rnd(i, 44));
                anel(d, T((rnd(i, 45) - 0.5f) * 10f, 0, (rnd(i, 46) - 0.5f) * 6f), 0.4f + f * 1.2f, 0.15f, 8, 0.16f, 0xE8F2FF, 0.9f * (1f - f));
            }
        }
    }

    /** Sombras: fantasminhas pretos de mascara branca vagando sem rumo e, as vezes, encarando o jogador */
    static final class Sombras extends Aura {
        Parte fantasma, gomo;

        @Override
        void montar() {
            Parte f = fantasma = new Parte(0, 0, 0);
            rb(f, 0, 0, 0, 3.6f, 3.8f, 3.2f, 0x0E0E12, 0.9f);
            rb(f, 0, 1.6f, -0.2f, 3.0f, 1.6f, 2.8f, 0x141418, 0.7f);
            rb(f, 0, 0.4f, 1.7f, 2.5f, 1.9f, 0.25f, 0xF2F2F2, 0.35f);
            bxm(f, M(0, -0.7f, 1.7f, 0, 0, 45), 1.0f, 1.0f, 0.24f, 0xF2F2F2);
            for (int l = -1; l <= 1; l += 2) {
                f.bloco(M(l * 0.55f, 0.55f, 1.85f, 0, 0, l * 18), -0.35f, -0.3f, 0, 0.35f, 0.3f, 0.08f, 0x0E0E12);
                f.seg(new float[]{l * 1.6f, -0.4f, 0.2f}, new float[]{l * 2.3f, -1.4f, 0.6f}, 0.6f, 0x0E0E12);
            }
            gomo = PetsExtras.gomo(0x0E0E12, -1);
        }

        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < 4; i++) {
                float[][] p = new float[6][];
                for (int j = 0; j < 6; j++) {
                    float[] q = vaga(i + 20, t * 0.9f - j * 0.16f, 11f, 5f, 26f);
                    p[j] = new float[]{q[0], q[1] - 1.2f - j * 0.2f + 0.3f * sen(t * 6 - j + i), q[2]};
                }
                corrente(d, I(), gomo, p, 1.2f, 0.25f);
                float encara = plato(acao(t, 6f, 2f, i * 1.4f), 0.2f, 0.3f);
                float[] pos = vaga(i + 20, t * 0.9f, 11f, 5f, 26f);
                float[] m = vagaOlhando(i + 20, t * 0.9f, 11f, 5f, 26f);
                if (encara > 0f) {
                    float paraJogador = graus(Math.atan2(-pos[0], -pos[2]));
                    float[] olha = mul(T(pos[0], pos[1], pos[2]), RY(paraJogador));
                    for (int e = 0; e < 16; e++) m[e] = m[e] * (1f - encara) + olha[e] * encara;
                }
                d.parte(fantasma, mul(m, RZ(10f * sen(t * 2.5 + i)), S(1.25f)));
            }
        }
    }

    /** Nevoa: brilho branco e macio em camadas abracando o contorno do corpo, respirando, com fiapos subindo */
    static final class Nevoa extends Aura {
        static final float[][] CAIXAS = {{-4, 24, -4, 4, 32, 4}, {-4, 12, -2, 4, 24, 2}, {-8, 12, -2, -4, 24, 2}, {4, 12, -2, 8, 24, 2}, {-4, 0, -2, 4, 12, 2}};

        @Override
        void desenhar(Destino d, float t) {
            float[] afasta = {0.5f, 1.2f, 2.1f, 3.1f};
            float[] alfa = {0.2f, 0.13f, 0.08f, 0.045f};
            for (int c = 0; c < afasta.length; c++) {
                float o = afasta[c] + 0.25f * sen(t * 1.4 + c * 0.9);
                for (float[] b : CAIXAS)
                    d.caixa(I(), b[0] - o, Math.max(0.02f, b[1] - o), b[2] - o, b[3] + o, b[4] + o, b[5] + o, 0xFFFFFF, alfa[c], true);
            }
            for (int i = 0; i < 22; i++) {
                float f = fr(t * 0.35f + rnd(i, 59));
                float[] b = CAIXAS[i % CAIXAS.length];
                float x = b[0] + (b[3] - b[0]) * rnd(i, 60), z = (rnd(i, 61) < 0.5f ? b[2] - 2f : b[5] + 2f);
                ponto(d, I(), x + 0.6f * sen(t + i), b[4] - 2f + f * 6f, z, 1.0f + f * 1.6f, 0xFFFFFF, 0.18f * sino(f), true);
            }
        }
    }
}
