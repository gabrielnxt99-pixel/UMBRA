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
    public static final String[][] LISTA = {
            {"folhas", "Cristais Verdes"}, {"almas", "Almas Penadas"}, {"fumaca", "Fumaça Sombria"},
            {"vazio", "Vórtice do Vazio"}, {"runas", "Runas Negras"}, {"brasas", "Brasas"}, {"onda", "Onda"},
            {"aneldagua", "Anel d'Água"}, {"tempestade", "Tempestade"}, {"sombras", "Sombras"}, {"nevoa", "Névoa"}};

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

    // =====================================================================

    /** Cristais verdes: tufos serrilhados verde-limao girando e passeando em volta */
    static final class Folhas extends Aura {
        Parte a, b;

        @Override
        void montar() {
            a = tufo(0xA8F03A, 0x86D42A, 0xD8FF7A);
            b = tufo(0x9AE830, 0x74C020, 0xC8FF6A);
        }

        static Parte tufo(int c1, int c2, int c3) {
            Parte p = new Parte(0, 0, 0);
            rb(p, 0, 0, 0, 1.0f, 1.0f, 7.0f, c1, 0.3f);
            for (int k = 0; k < 5; k++) {
                float z = -2.6f + k * 1.3f, comp = 2.0f - Math.abs(k - 2) * 0.35f;
                for (int l = -1; l <= 1; l += 2) {
                    p.seg(new float[]{0, 0, z}, new float[]{l * comp, 0.35f, z + 0.9f}, 0.75f, k % 2 == 0 ? c2 : c1);
                    bx(p, l * comp, 0.4f, z + 0.95f, 0.45f, 0.45f, 0.45f, c3 | BRILHO);
                }
                bx(p, 0, 0.62f, z, 0.6f, 0.5f, 0.6f, c3 | BRILHO);
            }
            p.seg(new float[]{0, 0, 3.4f}, new float[]{0, 0.3f, 4.9f}, 0.55f, c3 | BRILHO);
            p.seg(new float[]{0, 0, -3.4f}, new float[]{0, -0.2f, -4.4f}, 0.5f, c2);
            return p;
        }

        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < 7; i++) {
                double an = t * (0.45 + 0.15 * (i % 3)) + i * 0.9;
                float r = 9f + 3f * rnd(i, 1);
                float y = 3f + 27f * rnd(i, 2) + 1.5f * sen(t * 1.3 + i);
                float[] m = mul(T(r * sen(an), y, r * cos(an)), RY(graus(an) + 90f + 40f * sen(t + i)), RX(30f * sen(t * 0.8 + i)),
                        RZ(t * 40f + i * 50), S(1.2f + 0.5f * rnd(i, 3)));
                d.parte(i % 2 == 0 ? a : b, m);
                float f = fr(t * 0.7f + i * 0.31f);
                ponto(d, m, 0, 1.4f, (f - 0.5f) * 7f, 0.25f, 0xE8FF8A, 0.8f * sino(f), true);
            }
        }
    }

    /** Almas penadas: cabecas de capuz roxo com olhos verde-agua e um rabo de fantasma brilhando */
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
                double an = t * 0.9 + i * Math.PI / 2;
                float r = 10f + 1.5f * sen(t * 0.7 + i);
                float y = 9f + i * 5f + 2.5f * sen(t * 1.6 + i * 1.3);
                float[][] p = new float[6][];
                for (int j = 0; j < 6; j++) {
                    double aj = an - j * 0.13;
                    p[j] = new float[]{r * sen(aj) + 0.6f * sen(t * 5 - j + i), y - 0.6f - j * 0.9f + 0.6f * sen(t * 3 - j * 0.8f), r * cos(aj)};
                }
                corrente(d, I(), gomo, p, 1.5f, 0.35f);
                d.parte(cabeca, mul(T(r * sen(an), y, r * cos(an)), RY(graus(an) + 90f + 25f * sen(t * 2 + i)), RZ(8f * sen(t * 3 + i)), S(1.2f)));
                for (int k = 0; k < 2; k++) {
                    float f = fr(t * 1.2f + i * 0.3f + k * 0.5f);
                    double ak = an - 0.4 - f * 0.4;
                    ponto(d, I(), r * sen(ak), y - 3f - f * 3f, r * cos(ak), 0.3f * (1f - f) + 0.1f, 0x6FFFE0, 0.7f * (1f - f), true);
                }
            }
        }
    }

    /** Fumaca sombria: rastros pretos finos girando em volta do corpo, aparecendo e sumindo */
    static final class Fumaca extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < 10; i++) {
                float y = 3f + i * 2.7f + sen(t + i);
                float r = 6.5f + 2.5f * rnd(i, 5);
                double a0 = t * (1.2 + 0.5 * rnd(i, 6)) * (i % 2 == 0 ? 1 : -1) + i * 1.7;
                float vida = fr(t * 0.35f + rnd(i, 7));
                float alfa = 0.92f * sino(vida);
                float arco = 1.2f + 1.4f * sino(vida);
                float[] ant = null;
                for (int k = 0; k <= 8; k++) {
                    double an = a0 - (i % 2 == 0 ? 1 : -1) * arco * k / 8f;
                    float[] p = {r * sen(an), y + 0.5f * sen(an * 2 + t), r * cos(an)};
                    if (ant != null) fio(d, I(), ant, p, 1.4f * (1f - k / 9f) + 0.3f, k % 3 == 0 ? 0x1E1E24 : 0x0C0C10, alfa);
                    ant = p;
                }
            }
        }
    }

    /** Vortice do vazio: cubos pretos subindo em espiral dos pes e engolindo o corpo */
    static final class Vazio extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < 46; i++) {
                float f = fr(t * 0.3f + rnd(i, 11));
                double an = rnd(i, 12) * Math.PI * 2 + t * (0.9 + 0.5 * rnd(i, 13)) + f * 2.5;
                float r = (7.5f - f * 3.5f) * (0.8f + 0.4f * rnd(i, 14));
                float s = (2.6f - f * 1.8f) * (0.7f + 0.6f * rnd(i, 15));
                float alfa = 0.95f * Math.min(1f, (1f - f) * 3f) * Math.min(1f, f * 8f);
                float[] m = mul(T(r * sen(an), f * 24f, r * cos(an)), RY(graus(an) + t * 60f), RX(i * 37f + t * 40f));
                ponto(d, m, 0, 0, 0, s, i % 5 == 0 ? 0x1A0C26 : 0x050507, alfa, false);
            }
            for (int k = 0; k < 14; k++) {
                double an = k * Math.PI / 7 + t * 0.6;
                ponto(d, I(), 6f * sen(an), 0.4f, 6f * cos(an), 1.8f, 0x050507, 0.85f, false);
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

    /** Onda: coroa de agua batendo nos pes, gotas voando e marolas no chao */
    static final class Onda extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            int n = 26;
            for (int k = 0; k < n; k++) {
                double an = k * Math.PI * 2 / n + t * 0.6;
                float onda = 0.5f + 0.5f * sen(t * 3.2 - k * 0.9);
                float h = 2.5f + 8.5f * onda * (0.7f + 0.3f * rnd(k, 31));
                float r = 6.4f + 0.6f * sen(t * 2 + k);
                float[] m = mul(T(r * sen(an), 0, r * cos(an)), RY(graus(an)), RX(15f * onda));
                d.caixa(m, -1.0f, 0, -0.8f, 1.0f, h * 0.6f, 0.8f, 0x2A7AE8, 0.92f, false);
                d.caixa(m, -0.6f, h * 0.6f, -0.5f, 0.6f, h * 0.9f, 0.5f, 0x5AAEFF, 0.9f, false);
                d.caixa(m, -0.4f, h * 0.9f, -0.32f, 0.4f, h, 0.32f, 0xCFEFFF, 0.9f, true);
                float[] m2 = mul(T(3.8f * sen(an + 0.12), 0, 3.8f * cos(an + 0.12)), RY(graus(an)));
                float h2 = 1.6f + 2.6f * (0.5f + 0.5f * sen(t * 4 - k * 1.3));
                d.caixa(m2, -0.6f, 0, -0.5f, 0.6f, h2, 0.5f, 0x3A90FF, 0.85f, false);
            }
            for (int i = 0; i < 16; i++) {
                float f = fr(t * 0.9f + rnd(i, 32));
                double an = rnd(i, 33) * Math.PI * 2;
                float rr = 5f + f * 5f;
                ponto(d, I(), rr * sen(an), 1f + 8f * f - 9f * f * f, rr * cos(an), 0.3f, 0x9FD8FF, 1f - f, false);
            }
            for (int k = 0; k < 2; k++) {
                float f = fr(t * 0.7f + k * 0.5f);
                anel(d, I(), 6f + f * 5f, 0.15f, 22, 0.25f, 0xBFE6FF, 0.6f * (1f - f));
            }
        }
    }

    /** Anel d'agua: uma fita de agua girando em volta da cintura, inclinando, soltando gotas */
    static final class AnelDagua extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            float[] base = mul(T(0, 14f + 2f * sen(t * 1.1), 0), RX(18f * sen(t * 0.7)), RZ(10f * sen(t * 0.9)));
            int n = 32;
            float arco = 5.4f;
            double a0 = t * 2.2;
            for (int k = 0; k < n; k++) {
                float u = k / (float) (n - 1);
                double an = a0 - arco * u;
                float r = 7.5f + 0.5f * sen(an * 3 + t * 4);
                float corpo = (float) Math.sin(u * Math.PI);
                float esp = 0.6f + 2.2f * corpo, alt = 0.8f + 3.2f * corpo * (0.8f + 0.2f * sen(t * 5 + k));
                float[] m = mul(base, T(r * sen(an), 0.5f * sen(an * 2 + t * 3), r * cos(an)), RY(graus(an)));
                d.caixa(m, -0.8f, -alt / 2f, -esp / 2f, 0.8f, alt / 2f, esp / 2f, k % 3 == 0 ? 0x4AA0FF : 0x2F86F0, 0.95f, false);
                d.caixa(m, -0.8f, alt / 2f - 0.35f, esp / 2f - 0.2f, 0.8f, alt / 2f, esp / 2f + 0.05f, 0xBFE6FF, 0.85f, true);
            }
            for (int i = 0; i < 10; i++) {
                float f = fr(t * 1.4f + i / 10f);
                double an = a0 + f * 0.8;
                float rr = 7.5f + f * 3f;
                float[] p = mul(base, T(rr * sen(an), (rnd(i, 41) - 0.5f) * 3f - f * f * 3f, rr * cos(an)));
                ponto(d, p, 0, 0, 0, 0.3f, 0x9FD8FF, 1f - f, false);
            }
        }
    }

    /** Tempestade: nuvem escura em cima da cabeca, chuva, respingos nos pes e um raio de vez em quando */
    static final class Tempestade extends Aura {
        Parte nuvem;

        @Override
        void montar() {
            Parte n = nuvem = new Parte(0, 0, 0);
            rb(n, 0, 0, 0, 14, 4, 10, 0x4A5260, 1.4f);
            rb(n, -3.5f, 2.2f, 0.5f, 7, 4, 7, 0x5A6372, 1.4f);
            rb(n, 3.0f, 2.6f, -0.8f, 7.5f, 4.6f, 7, 0x525A68, 1.5f);
            rb(n, 0.4f, 4.2f, 0.2f, 5, 3, 5, 0x626B7A, 1.0f);
            rb(n, -5.6f, 0.4f, -1, 4.6f, 3, 6, 0x464E5C, 1.0f);
            rb(n, 6.0f, 0.2f, 1.0f, 4.4f, 2.8f, 5.4f, 0x434A57, 1.0f);
            rb(n, 0, -1.8f, 0, 12, 0.8f, 8, 0x3A414C, 0.3f);
        }

        @Override
        void desenhar(Destino d, float t) {
            float raio = acao(t, 6f, 0.4f, 2f);
            d.parte(nuvem, mul(T(0, 43f + 0.6f * sen(t), 0), RY(t * 8f), S(1.35f)));
            if (raio >= 0f) {
                ponto(d, I(), 0, 41f, 0, 6f, 0xFFFFFF, 0.35f * (1f - raio), true);
                int q = (int) (t * 20);
                float[] ant = {0, 39f, 0};
                float gx = (rnd(q, 1) - 0.5f) * 10f, gz = (rnd(q, 2) - 0.5f) * 8f;
                for (int k = 1; k <= 8; k++) {
                    float u = k / 8f;
                    float[] b = {gx * u + (rnd(k, q) - 0.5f) * 3f * (1f - u), 39f * (1f - u), gz * u + (rnd(k, q + 1) - 0.5f) * 3f * (1f - u)};
                    fio(d, I(), ant, b, 0.4f, 0xFFFFFF, 1f - raio * 0.5f);
                    ant = b;
                }
                anel(d, I(), 1f + raio * 4f, 0.3f, 12, 0.3f, 0xEAF4FF, 1f - raio);
            }
            for (int i = 0; i < 32; i++) {
                float f = fr(t * 1.6f + rnd(i, 41));
                float x = (rnd(i, 42) - 0.5f) * 12f, z = (rnd(i, 43) - 0.5f) * 8f, y = 40f - f * 40f;
                fio(d, I(), new float[]{x, y, z}, new float[]{x, y - 2.2f, z}, 0.18f, 0x9FC8FF, 0.7f);
            }
            for (int i = 0; i < 8; i++) {
                float f = fr(t * 1.8f + rnd(i, 44));
                float x = (rnd(i, 45) - 0.5f) * 11f, z = (rnd(i, 46) - 0.5f) * 7f;
                anel(d, T(x, 0, z), 0.3f + f * 1.4f, 0.15f, 8, 0.15f, 0xBFE0FF, 0.8f * (1f - f));
            }
        }
    }

    /** Sombras: fantasminhas pretos de mascara branca flutuando e espiando o jogador */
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
                double an = t * 0.55 + i * Math.PI / 2;
                float espia = plato(acao(t, 6f, 2f, i * 1.4f), 0.2f, 0.3f);
                float r = 9.5f - 3f * espia;
                float y = 7f + i * 5f + 1.6f * sen(t * 2 + i);
                float x = r * sen(an), z = r * cos(an);
                float[][] p = new float[5][];
                for (int j = 0; j < 5; j++) {
                    double aj = an - j * 0.1;
                    p[j] = new float[]{r * sen(aj) + 0.4f * sen(t * 6 - j + i), y - 1.2f - j * 0.8f, r * cos(aj)};
                }
                corrente(d, I(), gomo, p, 1.2f, 0.3f);
                float yaw = graus(an) + 90f * (1f - espia) + 180f * espia;
                d.parte(fantasma, mul(T(x, y, z), RY(yaw), RZ(10f * sen(t * 2.5 + i)), S(1.25f)));
            }
        }
    }

    /** Nevoa: fumaca branca e macia cobrindo o contorno do corpo e se mexendo */
    static final class Nevoa extends Aura {
        float[][] pontos;

        @Override
        void montar() {
            // caixas do corpo: cabeca, tronco, bracos e pernas (x0,y0,z0,x1,y1,z1)
            float[][] caixas = {{-4.4f, 24, -4.4f, 4.4f, 32.4f, 4.4f}, {-4.2f, 12, -2.4f, 4.2f, 24, 2.4f},
                    {-8.2f, 12, -2.2f, -4f, 24, 2.2f}, {4f, 12, -2.2f, 8.2f, 24, 2.2f}, {-4.2f, 0, -2.4f, 4.2f, 12, 2.4f}};
            float[] peso = {0.24f, 0.24f, 0.14f, 0.14f, 0.24f};
            int n = 110;
            pontos = new float[n][];
            for (int i = 0; i < n; i++) {
                float sorte = rnd(i, 51), acc = 0;
                int c = 0;
                for (int k = 0; k < peso.length; k++) { acc += peso[k]; if (sorte <= acc) { c = k; break; } c = k; }
                float[] b = caixas[c];
                int lado = (int) (rnd(i, 52) * 6);
                float u = rnd(i, 53), v = rnd(i, 54);
                float x = b[0] + (b[3] - b[0]) * u, y = b[1] + (b[4] - b[1]) * v, z = b[2] + (b[5] - b[2]) * u;
                float fora = 1.2f + 1.0f * rnd(i, 55);
                if (lado == 0) x = b[3] + fora;
                else if (lado == 1) x = b[0] - fora;
                else if (lado == 2) z = b[5] + fora;
                else if (lado == 3) z = b[2] - fora;
                else if (lado == 4) { y = b[4] + fora; z = b[2] + (b[5] - b[2]) * v; }
                else { z = b[2] + (b[5] - b[2]) * v; x = b[0] + (b[3] - b[0]) * u; y = b[1] + (b[4] - b[1]) * rnd(i, 56); z = (rnd(i, 57) < 0.5f ? b[2] - fora : b[5] + fora); }
                pontos[i] = new float[]{x, y, z};
            }
        }

        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < pontos.length; i++) {
                float[] p = pontos[i];
                float s = 1.1f + 0.7f * rnd(i, 58) + 0.35f * sen(t * 1.7 + i);
                float x = p[0] + 0.7f * sen(t * 1.3 + i * 1.1), y = p[1] + 0.6f * sen(t * 1.1 + i * 0.7), z = p[2] + 0.7f * cos(t * 1.2 + i);
                ponto(d, I(), x, y, z, s, 0xFFFFFF, 0.22f + 0.08f * sen(t * 2 + i), true);
            }
            for (int i = 0; i < 10; i++) {
                float f = fr(t * 0.3f + rnd(i, 59));
                float[] p = pontos[(i * 7) % pontos.length];
                ponto(d, I(), p[0], p[1] + f * 5f, p[2], 1.2f + f * 1.5f, 0xFFFFFF, 0.25f * (1f - f), true);
            }
        }
    }
}
