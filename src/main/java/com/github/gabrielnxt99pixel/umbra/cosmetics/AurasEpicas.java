package com.github.gabrielnxt99pixel.umbra.cosmetics;

import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Destino;
import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Parte;
import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Pet;

import java.util.Map;

import static com.github.gabrielnxt99pixel.umbra.cosmetics.CosmeticosUmbra.ao;
import static com.github.gabrielnxt99pixel.umbra.cosmetics.CosmeticosUmbra.penaBoa;
import static com.github.gabrielnxt99pixel.umbra.cosmetics.CosmeticosUmbra.raio;
import static com.github.gabrielnxt99pixel.umbra.cosmetics.PetsExtras.*;
import static com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.*;

/**
 * Auras epicas (segunda leva): eclipse, rei esqueleto, fenda dimensional, supernova, anjo caido,
 * tempestade divina, kraken, sangue do demonio, galaxia viva e fantasmas do passado.
 * Espaco P: pes y=0, topo da cabeca y=32, frente +z, lado direito -x.
 */
final class AurasEpicas {

    private AurasEpicas() {}

    static final String[][] LISTA = {
            {"eclipse", "Eclipse"}, {"reiossos", "Rei Esqueleto"}, {"fenda", "Fenda Dimensional"}, {"supernova", "Supernova"},
            {"anjocaido", "Anjo Caído em Chamas"}, {"divina", "Tempestade Divina"}, {"abismo", "Kraken das Profundezas"},
            {"demonio", "Sangue do Demônio"}, {"galaxia", "Galáxia Viva"}, {"ecos", "Fantasmas do Passado"}};

    static void registrar(Map<String, Pet> m) {
        m.put("eclipse", new Eclipse());
        m.put("reiossos", new ReiOssos());
        m.put("fenda", new Fenda());
        m.put("supernova", new Supernova());
        m.put("anjocaido", new AnjoCaido());
        m.put("divina", new Divina());
        m.put("abismo", new Abismo());
        m.put("demonio", new Demonio());
        m.put("galaxia", new Galaxia());
        m.put("ecos", new Ecos());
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

    /** caixa comprida de a ate b (osso, tentaculo, raio de luz), grossura g */
    static void barra(Destino d, float[] a, float[] b, float g, int cor, float alfa, boolean brilho) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.001f || alfa <= 0.01f) return;
        float e = g / 2f;
        d.caixa(ao(a, b), -e, -e, -e * 0.4f, e, e, len + e * 0.4f, cor, Math.min(1f, alfa), brilho);
    }

    /** "bola" de luz: tres caixas giradas (fica quase redonda de qualquer lado) */
    static void bola(Destino d, float[] m, float x, float y, float z, float r, int cor, float a, boolean brilho) {
        if (a <= 0.01f || r <= 0.01f) return;
        float[] c = mul(m, T(x, y, z));
        d.caixa(c, -r, -r * 0.72f, -r * 0.72f, r, r * 0.72f, r * 0.72f, cor, a, brilho);
        d.caixa(c, -r * 0.72f, -r, -r * 0.72f, r * 0.72f, r, r * 0.72f, cor, a, brilho);
        d.caixa(c, -r * 0.72f, -r * 0.72f, -r, r * 0.72f, r * 0.72f, r, cor, a, brilho);
    }

    /** disco deitado (chao) ou em pe: tres faixas giradas, alfa baixo */
    static void disco(Destino d, float[] m, float r, float esp, int cor, float a) {
        for (int k = 0; k < 4; k++)
            d.caixa(mul(m, RY(k * 22.5f)), -r, -esp, -r * 0.42f, r, esp, r * 0.42f, cor, a, true);
    }

    /** quanto o jogador esta parado (0 = andando, 1 = parado ha um tempo); -1 = cartao/menu */
    static float quieto() {
        return PetsUmbra.quieto;
    }

    // =====================================================================

    /** Eclipse: sol negro nas costas com coroa de fogo tremulando, raios de luz vazando, anel de diamante e cinzas escuras */
    static final class Eclipse extends Aura {
        Parte disco;

        @Override
        void montar() {
            Parte p = disco = new Parte(0, 0, 0);
            float r = 6.6f;
            for (int y = -7; y < 7; y++) {
                float yc = y + 0.5f;
                float w = (float) Math.sqrt(Math.max(0, r * r - yc * yc));
                if (w < 0.3f) continue;
                float x = Math.round(w * 2) / 2f;
                p.bloco(I(), -x, y, -0.35f, x, y + 1, 0.35f, 0x07060C);
                p.bloco(I(), -x - 0.02f, y, -0.36f, -x + 0.6f, y + 1, 0.36f, 0x120E1C);
                p.bloco(I(), x - 0.6f, y, -0.36f, x + 0.02f, y + 1, 0.36f, 0x120E1C);
            }
            int n = 48;
            for (int i = 0; i < n; i++) {
                double a0 = i * Math.PI * 2 / n, a1 = (i + 1) * Math.PI * 2 / n;
                p.seg(new float[]{6.85f * (float) Math.cos(a0), 6.85f * (float) Math.sin(a0), 0}, new float[]{6.85f * (float) Math.cos(a1), 6.85f * (float) Math.sin(a1), 0}, 0.42f, 0xFFF4D0 | BRILHO);
                p.seg(new float[]{7.3f * (float) Math.cos(a0), 7.3f * (float) Math.sin(a0), 0}, new float[]{7.3f * (float) Math.cos(a1), 7.3f * (float) Math.sin(a1), 0}, 0.5f, 0xFFB040 | BRILHO);
            }
        }

        @Override
        void desenhar(Destino d, float t) {
            float[] c = mul(T(0, 27f + 0.3f * sen(t * 0.9), -6.2f), RZ(t * 5f));
            for (int k = 0; k < 4; k++)
                d.caixa(mul(c, RZ(k * 22.5f), T(0, 0, -0.5f)), -10.5f, -4.4f, -0.05f, 10.5f, 4.4f, 0.05f, 0x05030A, 0.22f, false);
            d.parte(disco, c);
            for (int i = 0; i < 44; i++) {
                double a = i * Math.PI * 2 / 44 + rnd(i, 3) * 0.08;
                float onda = 0.5f + 0.5f * sen(t * 2.3 + i * 1.7) * sen(t * 0.9 + i * 0.6);
                float L = (1.2f + 2.8f * onda) * (i % 3 == 0 ? 1.7f : 1f);
                float r0 = 7.4f;
                float[] p0 = {r0 * cos(a), r0 * sen(a), 0}, p1 = {(r0 + L) * cos(a), (r0 + L) * sen(a), 0};
                float[] pm = {(r0 + L * 0.5f) * cos(a), (r0 + L * 0.5f) * sen(a), 0};
                fio(d, c, p0, p1, 0.9f, 0xFF6A10, 0.28f);
                fio(d, c, p0, pm, 0.42f, 0xFFB43A, 0.85f);
                fio(d, c, pm, p1, 0.25f, 0xFFE6A0, 0.6f * onda);
            }
            for (int k = 0; k < 3; k++)
                for (int i = 0; i < 28; i++) {
                    double a = i * Math.PI * 2 / 28 + k * 0.11;
                    float r = 7.9f + k * 1.3f;
                    ponto(d, c, r * cos(a), r * sen(a), 0, 1.1f + k * 0.5f, k == 0 ? 0xFFA030 : 0xFF6A1A, 0.11f - k * 0.03f, true);
                }
            for (int k = 0; k < 5; k++) {
                double a = Math.toRadians(t * 9 + k * 72 + 18 * sen(t * 0.5 + k));
                float br = 0.5f + 0.5f * sen(t * 1.3 + k * 2.1);
                float[] a0 = {7.2f * cos(a), 7.2f * sen(a), 0}, a1 = {12f * cos(a), 12f * sen(a), 0}, a2 = {17.5f * cos(a), 17.5f * sen(a), 0};
                fio(d, c, a0, a1, 0.45f, 0xFFE8B0, 0.4f * br);
                fio(d, c, a1, a2, 0.3f, 0xFFE8B0, 0.15f * br);
            }
            float diamante = acao(t, 9f, 1.4f, 2f);
            if (diamante >= 0f) {
                float s = sino(diamante);
                float[] m = mul(c, T(6.9f * cos(1.0), 6.9f * sen(1.0), 0.4f));
                bola(d, m, 0, 0, 0, 1.3f * s, 0xFFFFFF, 0.95f, true);
                bola(d, m, 0, 0, 0, 2.6f * s, 0xFFF2C0, 0.25f, true);
                d.caixa(m, -6f * s, -0.12f, -0.12f, 6f * s, 0.12f, 0.12f, 0xFFFFFF, 0.9f, true);
                d.caixa(m, -0.12f, -6f * s, -0.12f, 0.12f, 6f * s, 0.12f, 0xFFFFFF, 0.9f, true);
                d.caixa(mul(m, RZ(45)), -3f * s, -0.08f, -0.08f, 3f * s, 0.08f, 0.08f, 0xFFFFFF, 0.8f, true);
                d.caixa(mul(m, RZ(-45)), -3f * s, -0.08f, -0.08f, 3f * s, 0.08f, 0.08f, 0xFFFFFF, 0.8f, true);
            }
            for (int i = 0; i < 18; i++) {
                float f = fr(t * 0.12f + rnd(i, 5));
                double a = rnd(i, 6) * Math.PI * 2 + t * 0.2;
                float r = 6f + 6f * rnd(i, 7);
                ponto(d, I(), r * cos(a) + sen(t + i) * 0.6f, 38f - f * 38f, r * sen(a), 0.22f, i % 3 == 0 ? 0x3A2A48 : 0x1E1626, 0.75f * sino(f), false);
            }
        }
    }

    /** Rei esqueleto: maos de esqueleto saem do chao, agarram o ar e afundam; parado um tempo, um trono de ossos sobe atras de voce */
    static final class ReiOssos extends Aura {
        Parte trono;
        static final int OSSO = 0xE8E0CC, OSSO2 = 0xCFC6B0, JUNTA = 0xB8AE96, ESC = 0x14101A;

        static void caveira(Parte p, float[] m, float s) {
            rbm(p, m, 2.6f * s, 2.3f * s, 2.5f * s, OSSO, 0.6f * s);
            rbm(p, mul(m, T(0, -1.4f * s, 0.35f * s)), 1.8f * s, 0.9f * s, 1.7f * s, OSSO2, 0.3f * s);
            for (int k = -1; k <= 1; k += 2) {
                bxm(p, mul(m, T(k * 0.6f * s, 0.05f * s, 1.2f * s)), 0.75f * s, 0.75f * s, 0.2f * s, ESC);
                bxm(p, mul(m, T(k * 0.6f * s, 0.05f * s, 1.28f * s)), 0.3f * s, 0.3f * s, 0.12f * s, 0xB070FF | BRILHO);
            }
            bxm(p, mul(m, T(0, -0.6f * s, 1.25f * s)), 0.35f * s, 0.45f * s, 0.15f * s, ESC);
            for (int k = -1; k <= 1; k++) bxm(p, mul(m, T(k * 0.4f * s, -1.35f * s, 1.2f * s)), 0.25f * s, 0.35f * s, 0.12f * s, 0xF4F0E4);
        }

        static void osso(Parte p, float[] a, float[] b, float g) {
            p.seg(a, b, g, OSSO);
            rb(p, a[0], a[1], a[2], g * 1.9f, g * 1.6f, g * 1.9f, OSSO2, g * 0.4f);
            rb(p, b[0], b[1], b[2], g * 1.9f, g * 1.6f, g * 1.9f, OSSO2, g * 0.4f);
        }

        @Override
        void montar() {
            Parte p = trono = new Parte(0, 0, 0);
            for (int k = 0; k < 3; k++) {
                float r = 9f - k * 1.6f;
                p.bloco(I(), -r, k * 0.55f, -6.5f - k * 0.3f, r, (k + 1) * 0.55f, 3.6f - k * 1.3f, k % 2 == 0 ? 0x2A2630 : 0x3A3442);
            }
            for (int i = 0; i < 7; i++) {
                float x = -4.8f + i * 1.6f, h = 26f + (3 - Math.abs(i - 3)) * 1.6f;
                osso(p, new float[]{x, 1.6f, -5.2f}, new float[]{x, h, -5.2f}, 0.75f);
            }
            for (int k = 0; k < 4; k++) {
                float y = 8f + k * 5.5f;
                p.seg(new float[]{-5.4f, y, -4.6f}, new float[]{5.4f, y, -4.6f}, 0.6f, OSSO2);
                for (int s = -1; s <= 1; s += 2) p.seg(new float[]{s * 0.8f, y + 0.4f, -4.4f}, new float[]{s * 3.2f, y + 1.2f, -4.4f}, 0.4f, OSSO);
            }
            p.bloco(I(), -5.6f, 1.6f, -6.0f, 5.6f, 4.6f, -4.4f, 0x2A2630);
            caveira(p, mul(T(0, 33.4f, -5.0f), RX(-8f)), 1.25f);
            caveira(p, mul(T(-4.2f, 31.2f, -5.0f), RY(15f)), 0.95f);
            caveira(p, mul(T(4.2f, 31.2f, -5.0f), RY(-15f)), 0.95f);
            for (int s = -1; s <= 1; s += 2) {
                for (int k = 0; k < 3; k++) osso(p, new float[]{s * 6.6f, 1.6f, -4.2f + k * 2.6f}, new float[]{s * 6.6f, 11.2f, -4.2f + k * 2.6f}, 0.6f);
                osso(p, new float[]{s * 6.6f, 11.6f, -4.8f}, new float[]{s * 6.6f, 11.6f, 2.6f}, 0.7f);
                caveira(p, mul(T(s * 6.6f, 12.8f, 3.6f), RY(s * -10f)), 0.8f);
                for (int k = 0; k < 4; k++) {
                    float a = 30f + k * 35f;
                    p.seg(new float[]{s * 5.6f, 26f + k * 0.6f, -5.0f}, new float[]{s * (5.6f + 3.5f * sen(Math.toRadians(a))), 26f + 3.5f * cos(Math.toRadians(a)) + k * 0.6f, -5.6f}, 0.35f, OSSO);
                }
            }
        }

        /** uma mao de esqueleto na matriz m (y para cima, palma para +z); fecha = 0 aberta .. 1 fechada */
        static void mao(Destino d, float[] m, float fecha) {
            float[] r0 = {-0.35f, -9f, 0}, r1 = {-0.35f, 0, 0}, u0 = {0.4f, -9f, 0.1f}, u1 = {0.4f, 0, 0.1f};
            barra(d, tr(m, r0), tr(m, r1), 0.55f, OSSO, 1f, false);
            barra(d, tr(m, u0), tr(m, u1), 0.45f, OSSO2, 1f, false);
            bola(d, m, 0, 0.1f, 0, 0.55f, JUNTA, 1f, false);
            bola(d, m, 0, -9f, 0, 0.6f, JUNTA, 1f, false);
            d.caixa(m, -0.85f, 0.35f, -0.3f, 0.85f, 1.3f, 0.3f, OSSO2, 1f, false);
            for (int f = 0; f < 4; f++) {
                float x = -0.72f + f * 0.48f;
                float[] mc = mul(m, T(x, 1.3f, 0), RZ((f - 1.5f) * -5f));
                float[] p0 = tr(mc, new float[]{0, 0, 0});
                float[] mm = mul(mc, RX(18f * fecha));
                float l1 = f == 1 || f == 2 ? 1.05f : 0.9f;
                float[] p1 = tr(mm, new float[]{0, l1, 0});
                mm = mul(mm, T(0, l1, 0), RX(55f * fecha + 8f));
                float[] p2 = tr(mm, new float[]{0, 0.8f, 0});
                mm = mul(mm, T(0, 0.8f, 0), RX(45f * fecha + 6f));
                float[] p3 = tr(mm, new float[]{0, 0.6f, 0});
                barra(d, p0, p1, 0.28f, OSSO, 1f, false);
                barra(d, p1, p2, 0.24f, OSSO, 1f, false);
                barra(d, p2, p3, 0.2f, OSSO2, 1f, false);
                ponto(d, I(), p1[0], p1[1], p1[2], 0.17f, JUNTA, 1f, false);
                ponto(d, I(), p2[0], p2[1], p2[2], 0.15f, JUNTA, 1f, false);
            }
            float[] mt = mul(m, T(0.95f, 0.6f, 0.15f), RZ(-45f + 25f * fecha), RX(30f * fecha));
            float[] t0 = tr(mt, new float[]{0, 0, 0}), t1 = tr(mt, new float[]{0, 0.9f, 0});
            float[] mt2 = mul(mt, T(0, 0.9f, 0), RX(40f * fecha));
            float[] t2 = tr(mt2, new float[]{0, 0.7f, 0});
            barra(d, t0, t1, 0.28f, OSSO, 1f, false);
            barra(d, t1, t2, 0.22f, OSSO2, 1f, false);
        }

        static float[] tr(float[] m, float[] p) {
            return new float[]{px(m, p[0], p[1], p[2]), py(m, p[0], p[1], p[2]), pz(m, p[0], p[1], p[2])};
        }

        @Override
        void desenhar(Destino d, float t) {
            float q = quieto();
            float nivel;
            if (q < 0) {
                float u = fr(t / 14f) * 14f;
                nivel = u < 4f ? 0f : (u < 5.2f ? (u - 4f) / 1.2f : (u < 12f ? 1f : (u < 13f ? 1f - (u - 12f) : 0f)));
            } else nivel = q;
            if (nivel > 0.01f) {
                float y = -34f * (1f - suave(nivel));
                d.parte(trono, T(0, y, -0.6f));
                if (nivel > 0.05f && nivel < 0.98f)
                    for (int i = 0; i < 14; i++) {
                        float f = fr(t * 1.2f + i / 14f);
                        ponto(d, I(), -8f + 16f * rnd(i, 3), f * 3f, -6f + 9f * rnd(i, 4), 0.35f, 0x4A3A2A, 0.8f * (1f - f), false);
                    }
            }
            for (int k = 0; k < 6; k++) {
                float cic = 5.2f;
                float u = fr(t / cic + k / 6f) * cic;
                int geracao = (int) Math.floor(t / cic + k / 6f);
                double a = (k / 6.0 + rnd(geracao, k + 11) * 0.12) * Math.PI * 2;
                float r = 8.2f + 1.6f * rnd(geracao, k + 12);
                float x = r * sen(a), z = r * cos(a);
                float sobe = u < 0.9f ? suave(u / 0.9f) : (u < 2.9f ? 1f : (u < 3.7f ? 1f - suave((u - 2.9f) / 0.8f) : 0f));
                float fecha = u < 0.9f ? 0.1f : (u < 2.9f ? sino((u - 0.9f) / 2f) * 0.95f : 0.15f);
                float[] chao = {x, 0.06f, z};
                if (u < 3.9f) {
                    for (int c = 0; c < 6; c++) {
                        double b = c * 1.047 + k;
                        float l = 1.2f + 0.8f * rnd(c, k);
                        d.caixa(mul(T(x, 0.03f, z), RY(graus(b))), -0.12f, 0, 0, 0.12f, 0.06f, l, ESC, 1f, false);
                    }
                    d.caixa(T(x, 0.02f, z), -1.1f, 0, -1.1f, 1.1f, 0.05f, 1.1f, 0x1A1418, 0.85f, false);
                    for (int i = 0; i < 4; i++) {
                        float f = fr(t * 0.8f + i / 4f + k * 0.3f);
                        ponto(d, I(), x + sen(t * 2 + i) * 0.6f, 0.5f + f * 4f, z + cos(t * 2 + i) * 0.6f, 0.3f * (1f - f) + 0.1f, 0xA060FF, 0.5f * (1f - f) * sobe, true);
                    }
                }
                if (sobe <= 0.01f) continue;
                float[] m = mul(T(x, -15.8f + 17.6f * sobe, z), RY(graus(Math.atan2(-x, -z))), RX(-14f + 8f * sen(t * 1.5 + k)), RZ(8f * sen(t * 1.1 + k * 2)), S(1.65f));
                mao(d, m, fecha);
                if ((u > 0f && u < 0.9f) || (u > 2.9f && u < 3.7f)) {
                    float f = u < 0.9f ? u / 0.9f : (u - 2.9f) / 0.8f;
                    for (int i = 0; i < 8; i++) {
                        double b = i * 0.785 + k;
                        float v = fr(f + i * 0.13f);
                        ponto(d, I(), x + cos(b) * (0.6f + v * 1.8f), 0.3f + sen(v * Math.PI) * 1.8f, z + sen(b) * (0.6f + v * 1.8f), 0.22f, i % 2 == 0 ? 0x5A4632 : 0x3A2E22, 0.9f * (1f - v), false);
                    }
                }
            }
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8 + t * 0.15;
                ponto(d, I(), 8.8f * sen(a), 0.15f, 8.8f * cos(a), 0.8f, 0x7A40D0, 0.07f + 0.04f * sen(t * 2 + i), true);
            }
        }
    }

    /** Fenda dimensional: rachaduras roxas se abrem no ar; de dentro um olho espia ou tentaculos saem; fecham com um estalo */
    static final class Fenda extends Aura {
        static final int N = 9;

        @Override
        void desenhar(Destino d, float t) {
            for (int k = 0; k < 4; k++) {
                float cic = 6.4f;
                float u = fr(t / cic + k * 0.27f) * cic;
                int g = (int) Math.floor(t / cic + k * 0.27f) * 4 + k;
                double a = (k * 0.25 + rnd(g, 1) * 0.18) * Math.PI * 2;
                float r = 8.4f + 1.8f * rnd(g, 2), y = 9f + 16f * rnd(g, 3);
                float abre = u < 0.6f ? suave(u / 0.6f) : (u < 4.9f ? 1f : (u < 5.15f ? 1f - (u - 4.9f) / 0.25f : 0f));
                float[] m = mul(T(r * sen(a), y, r * cos(a)), RY(graus(Math.atan2(-sen(a), -cos(a)))), RZ((rnd(g, 4) - 0.5f) * 40f), S(1.45f));
                if (u > 5.15f && u < 5.9f) {
                    float f = (u - 5.15f) / 0.75f;
                    bola(d, m, 0, 0, 0, 1.6f * (1f - f) + 0.2f, 0xF0C0FF, 0.8f * (1f - f), true);
                    for (int i = 0; i < 14; i++) {
                        double b = i * 0.449;
                        float v = f * (2f + 2.5f * rnd(i, g));
                        ponto(d, m, cos(b) * v, sen(b) * v, (rnd(i, g + 1) - 0.5f) * v, 0.18f, i % 2 == 0 ? 0xD040FF : 0xFFFFFF, 1f - f, true);
                    }
                }
                if (abre <= 0.01f) continue;
                float h = 6.2f;
                float[][] L = new float[N][], R = new float[N][];
                for (int i = 0; i < N; i++) {
                    float v = i / (N - 1f);
                    float x0 = (i == 0 || i == N - 1) ? 0 : (rnd(i, g + 5) - 0.5f) * 1.3f;
                    float w = 1.5f * sen(v * Math.PI) * abre * (0.75f + 0.25f * sen(t * 3 + i));
                    float yy = -h / 2f + v * h;
                    L[i] = new float[]{x0 - w, yy, 0};
                    R[i] = new float[]{x0 + w, yy, 0};
                }
                for (int i = 0; i < N - 1; i++) {
                    float x0 = Math.min(L[i][0], L[i + 1][0]), x1 = Math.max(R[i][0], R[i + 1][0]);
                    d.caixa(m, x0 + 0.1f, L[i][1], -0.06f, x1 - 0.1f, L[i + 1][1], 0.06f, 0x0A0414, 0.94f, false);
                    fio(d, m, L[i], L[i + 1], 0.45f, 0xD040FF, 0.9f);
                    fio(d, m, R[i], R[i + 1], 0.45f, 0xD040FF, 0.9f);
                    fio(d, m, L[i], L[i + 1], 0.16f, 0xFFE8FF, 0.95f);
                    fio(d, m, R[i], R[i + 1], 0.16f, 0xFFE8FF, 0.95f);
                }
                for (int i = 0; i < N; i++) {
                    float v = fr(t * 0.6f + rnd(i, g + 9));
                    float tw = 0.5f + 0.5f * sen(t * 5 + i * 2);
                    ponto(d, m, (rnd(i, g + 6) - 0.5f) * 1.6f * abre, -h * 0.35f + h * 0.7f * rnd(i, g + 7), 0.12f, 0.1f + 0.06f * tw, i % 3 == 0 ? 0xFF9AF0 : 0xFFFFFF, abre * tw, true);
                }
                bola(d, m, 0, 0, 0, 2.2f * abre, 0xA030FF, 0.12f * abre, true);
                if (k % 2 == 0) {
                    float pisca = piscando(t, k * 0.7f) ? 0.12f : 1f;
                    float olha = 0.4f * sen(t * 1.1 + k) + 0.2f * sen(t * 2.9);
                    float ey = 0.4f * sen(t * 0.8 + k);
                    float s = abre;
                    d.caixa(m, -0.95f * s, -0.55f * s * pisca, 0.08f, 0.95f * s, 0.55f * s * pisca, 0.2f, 0xEDE4CF, 1f, false);
                    d.caixa(m, -0.6f * s, -0.75f * s * pisca, 0.08f, 0.6f * s, 0.75f * s * pisca, 0.19f, 0xEDE4CF, 1f, false);
                    if (pisca > 0.5f) {
                        d.caixa(m, olha - 0.45f, ey * 0.3f - 0.45f, 0.2f, olha + 0.45f, ey * 0.3f + 0.45f, 0.28f, 0xA030E0, 1f, true);
                        d.caixa(m, olha - 0.09f, ey * 0.3f - 0.38f, 0.28f, olha + 0.09f, ey * 0.3f + 0.38f, 0.34f, 0x080008, 1f, false);
                        d.caixa(m, olha - 0.32f, ey * 0.3f + 0.12f, 0.29f, olha - 0.16f, ey * 0.3f + 0.28f, 0.33f, 0xFFFFFF, 1f, true);
                    }
                    for (int v = -1; v <= 1; v += 2) d.caixa(m, v * 0.7f * s - 0.2f, -0.05f, 0.21f, v * 0.7f * s + 0.2f, 0.03f, 0.23f, 0xC03050, 0.9f, false);
                } else {
                    for (int e = 0; e < 2; e++) {
                        float[] p = {(e - 0.5f) * 0.8f, (e - 0.5f) * 1.2f, 0};
                        double yaw = 0, pit = 0;
                        int n = 9;
                        for (int i = 0; i < n; i++) {
                            float v = i / (float) n;
                            yaw += 0.35f * sen(t * 2.2 + i * 0.6 + e * 2);
                            pit += 0.25f * sen(t * 1.7 + i * 0.5 + e);
                            float seg = 0.7f * abre;
                            float[] qn = {p[0] + seg * sen(yaw) * cos(pit), p[1] + seg * sen(pit), p[2] + seg * cos(yaw) * cos(pit)};
                            float g2 = 0.75f * (1f - v) + 0.15f;
                            float[] wa = RX0(m, p), wb = RX0(m, qn);
                            barra(d, wa, wb, g2, i % 2 == 0 ? 0x3A1450 : 0x4A1A64, 1f, false);
                            if (i % 2 == 1) ponto(d, m, qn[0], qn[1] - g2 * 0.4f, qn[2], 0.12f, 0xE080FF, 0.9f, true);
                            p = qn;
                        }
                        ponto(d, m, p[0], p[1], p[2], 0.22f, 0xE080FF, 1f, true);
                    }
                }
                for (int i = 0; i < 6; i++) {
                    double b = t * (0.8 + 0.2 * i) + i;
                    float rr = 2.4f + 0.6f * sen(t + i);
                    float[] mc = mul(m, T(rr * cos(b) * 0.6f, rr * sen(b), 0.5f * cos(b)), RZ(t * 90f + i * 40), RX(t * 60f));
                    d.caixa(mc, -0.32f, -0.5f, -0.1f, 0.32f, 0.5f, 0.1f, 0x2A0A3A, abre, false);
                    d.caixa(mc, -0.36f, 0.42f, -0.12f, 0.36f, 0.55f, 0.12f, 0xD040FF, abre, true);
                }
            }
        }

        static float[] RX0(float[] m, float[] p) {
            return new float[]{px(m, p[0], p[1], p[2]), py(m, p[0], p[1], p[2]), pz(m, p[0], p[1], p[2])};
        }
    }

    /** Supernova: estrela se forma no peito puxando particulas, colapsa, explode num flash com onda no chao e sobra um pulsar girando */
    static final class Supernova extends Aura {
        static final float[][] DIRS = new float[64][];

        static {
            for (int i = 0; i < DIRS.length; i++) {
                float y = 1f - 2f * (i + 0.5f) / DIRS.length, r = (float) Math.sqrt(1f - y * y);
                double a = i * 2.39996;
                DIRS[i] = new float[]{r * (float) Math.cos(a), y, r * (float) Math.sin(a)};
            }
        }

        @Override
        void desenhar(Destino d, float t) {
            float u = fr(t / 7.5f) * 7.5f;
            float[] c = T(0, 17f, 4.2f);
            if (u < 3.6f) {
                float forma = u < 3f ? suave(u / 3f) : 1f - suave((u - 3f) / 0.6f) * 0.8f;
                float r = 0.35f + 1.85f * forma;
                float pulso = 0.85f + 0.15f * sen(t * (8 + 14 * forma));
                bola(d, c, 0, 0, 0, r * pulso, 0xFFFFFF, 1f, true);
                bola(d, c, 0, 0, 0, r * 1.5f * pulso, 0x8AE8FF, 0.45f, true);
                bola(d, c, 0, 0, 0, r * 2.3f * pulso, 0xFF9A4A, 0.16f, true);
                float rot = t * 120f;
                for (int k = 0; k < 2; k++) {
                    float[] mf = mul(c, RZ(rot + k * 90f));
                    d.caixa(mf, -r * 4f, -0.08f, -0.08f, r * 4f, 0.08f, 0.08f, 0xDDF6FF, 0.8f, true);
                }
                int n = 46;
                for (int i = 0; i < n; i++) {
                    float f = fr(t * (0.5f + 0.25f * forma) + i / (float) n);
                    float[] dd = DIRS[(i * 7) % DIRS.length];
                    float rr = 9.5f * (1f - f) + 0.6f;
                    double gira = f * 3.0 + i;
                    float x = dd[0] * rr, y = dd[1] * rr * 0.7f, z = dd[2] * rr;
                    float xs = x * cos(gira) - z * sen(gira), zs = x * sen(gira) + z * cos(gira);
                    int cor = i % 4 == 0 ? 0xFFFFFF : (i % 4 == 1 ? 0x8AE8FF : (i % 4 == 2 ? 0xFF8AE0 : 0xFFD27A));
                    ponto(d, c, xs, y, zs, 0.12f + 0.12f * f, cor, sino(f) * (0.4f + 0.6f * forma), true);
                }
                if (u > 3f) bola(d, c, 0, 0, 0, 4f * (u - 3f), 0xFFFFFF, 0.15f, true);
            } else if (u < 5.6f) {
                float f = (u - 3.6f) / 2f, e = 1f - (1f - f) * (1f - f);
                float flash = Math.max(0f, 1f - f * 3f);
                bola(d, c, 0, 0, 0, 1.5f + 3.5f * e, 0xFFFFFF, 0.8f * flash, true);
                bola(d, c, 0, 0, 0, 1.2f + 1.5f * e, 0xBFF0FF, 0.6f * (1f - f), true);
                for (int i = 0; i < DIRS.length; i++) {
                    float[] dd = DIRS[i];
                    float v = (10f + 8f * rnd(i, 3)) * e;
                    int cor = f < 0.3f ? 0xFFFFFF : (i % 3 == 0 ? 0x8AE8FF : (i % 3 == 1 ? 0xFF6AD8 : 0xFFB04A));
                    ponto(d, c, dd[0] * v, dd[1] * v, dd[2] * v, 0.4f * (1f - f) + 0.1f, cor, 1f - f * 0.9f, true);
                    if (i % 4 == 0) fio(d, c, new float[]{dd[0] * v * 0.7f, dd[1] * v * 0.7f, dd[2] * v * 0.7f}, new float[]{dd[0] * v, dd[1] * v, dd[2] * v}, 0.18f, 0xFFFFFF, 0.7f * (1f - f));
                }
                float rr = 1f + 19f * e;
                int n = 56;
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n;
                    float[] m = mul(T(rr * sen(a), 0.25f, rr * cos(a)), RY(graus(a)));
                    d.caixa(m, -rr * 0.06f - 0.3f, 0, -0.35f, rr * 0.06f + 0.3f, 0.35f + 0.6f * (1f - f), 0.35f, i % 2 == 0 ? 0xBFF0FF : 0xFFFFFF, 0.8f * (1f - f), true);
                }
                disco(d, T(0, 0.1f, 0), rr, 0.04f, 0x8AE8FF, 0.12f * (1f - f));
            } else {
                float f = (u - 5.6f) / 1.9f;
                for (int i = 0; i < 26; i++) {
                    float[] dd = DIRS[(i * 5) % DIRS.length];
                    float v = 13f + 4f * f + 3f * rnd(i, 7);
                    int cor = i % 3 == 0 ? 0xC04AE0 : (i % 3 == 1 ? 0x3A8AE0 : 0xE04A8A);
                    bola(d, c, dd[0] * v, dd[1] * v * 0.6f, dd[2] * v, 1.6f + f, cor, 0.1f * (1f - f), true);
                }
                bola(d, c, 0, 0, 0, 0.45f, 0xFFFFFF, 0.6f + 0.4f * sen(t * 20), true);
                float[] mp = mul(c, RY(t * 260f), RZ(25f));
                d.caixa(mp, -0.18f, 0, -0.18f, 0.18f, 9f * (1f - f * 0.5f), 0.18f, 0xBFF0FF, 0.6f, true);
                d.caixa(mp, -0.18f, -9f * (1f - f * 0.5f), -0.18f, 0.18f, 0, 0.18f, 0xBFF0FF, 0.6f, true);
            }
        }
    }

    /** Anjo caido em chamas: auréola rachada pegando fogo, penas pretas queimando caindo do ceu e virando cinza, brasas e fumaca */
    static final class AnjoCaido extends Aura {
        Parte aureola, pena;

        @Override
        void montar() {
            Parte p = aureola = new Parte(0, 0, 0);
            int n = 26;
            for (int i = 0; i < n; i++) {
                if (i == 5 || i == 6) continue;
                double a0 = i * Math.PI * 2 / n, a1 = (i + 1) * Math.PI * 2 / n;
                float[] b = {4.3f * (float) Math.cos(a0), 0, 4.3f * (float) Math.sin(a0)}, e = {4.3f * (float) Math.cos(a1), 0, 4.3f * (float) Math.sin(a1)};
                p.seg(b, e, 0.85f, i % 4 == 0 ? 0x8A6A2A : 0xB8923A);
                if (i % 3 == 1) bx(p, (b[0] + e[0]) / 2f, 0.38f, (b[2] + e[2]) / 2f, 0.4f, 0.12f, 0.4f, 0xFF5A10 | BRILHO);
            }
            Parte q = pena = new Parte(0, 0, 0);
            penaBoa(q, new float[]{0, 2.6f, 0}, new float[]{0, -2.6f, 0}, 1.6f, 0.22f, 0x16141A, 0x1E1A24, 0xFF6A1A | BRILHO, 0x3A3440);
            q.bloco(I(), -0.85f, -1.2f, -0.13f, -0.6f, 0.9f, 0.13f, 0xC8401A | BRILHO);
        }

        @Override
        void desenhar(Destino d, float t) {
            float[] h = mul(T(0, 36.5f + 0.3f * sen(t * 1.3), 0), RX(12f), RZ(5f * sen(t * 0.7)), RY(t * 10f));
            d.parte(aureola, h);
            for (int i = 0; i < 26; i++) {
                if (i == 5 || i == 6) continue;
                double a = (i + 0.5) * Math.PI * 2 / 26;
                float[] p = {4.3f * cos(a), 0, 4.3f * sen(a)};
                for (int j = 0; j < 2; j++) {
                    float f = fr(t * 1.5f + rnd(i, j) + j * 0.5f);
                    int cor = f < 0.3f ? 0xFFE070 : (f < 0.6f ? 0xFF8A1A : 0xD8301A);
                    ponto(d, h, p[0] + sen(t * 5 + i) * 0.2f, 0.4f + f * 2.4f, p[2], 0.35f * (1f - f) + 0.08f, cor, 0.9f * (1f - f * 0.6f), true);
                }
            }
            for (int i = 0; i < 6; i++) {
                float f = fr(t * 0.4f + i / 6f);
                ponto(d, h, (rnd(i, 9) - 0.5f) * 6f, 2.5f + f * 4f, (rnd(i, 10) - 0.5f) * 6f, 0.6f + f, 0x241E22, 0.4f * (1f - f), false);
            }
            for (int i = 0; i < 14; i++) {
                float cic = 4.6f + 1.5f * rnd(i, 21);
                float f = fr(t / cic + rnd(i, 22));
                int g = (int) Math.floor(t / cic + rnd(i, 22));
                double a = rnd(g, i + 31) * Math.PI * 2;
                float r = 6.2f + 5f * rnd(g, i + 32);
                float y = 44f - f * 44f;
                float sway = 2.2f * sen(f * 9 + i);
                float x = r * sen(a) + sway, z = r * cos(a) + 1.2f * cos(f * 7 + i);
                float esc = y < 7f ? lim(y / 7f) : 1f;
                float[] m = mul(T(x, y, z), RY(f * 300f + i * 40), RZ(35f * sen(f * 9 + i)), RX(20f * cos(f * 6 + i)), S(1.35f * esc + 0.01f));
                if (esc > 0.05f) d.parte(pena, m);
                if (esc > 0.2f)
                    for (int j = 0; j < 2; j++) {
                        float v = fr(t * 2f + j * 0.5f + i * 0.3f);
                        ponto(d, m, 0, -2.4f + v * 1.6f, 0, 0.3f * (1f - v), v < 0.4f ? 0xFFC040 : 0xFF5A10, 0.9f * (1f - v), true);
                    }
                if (y < 7f)
                    for (int j = 0; j < 4; j++) {
                        float v = 1f - esc;
                        ponto(d, I(), x + (rnd(j, i) - 0.5f) * 2f * v, y + v * 1.5f + j * 0.3f, z + (rnd(j, i + 5) - 0.5f) * 2f * v, 0.18f, 0x6A6470, 0.7f * esc + 0.1f, false);
                    }
            }
            for (int i = 0; i < 10; i++) {
                float f = fr(t * 0.35f + i / 10f);
                double a = rnd(i, 41) * Math.PI * 2;
                float r = 3f + 6f * rnd(i, 42);
                ponto(d, I(), r * sen(a) + sen(t + i) * 0.8f, f * 30f, r * cos(a), 0.12f, f < 0.5f ? 0xFFB040 : 0xFF5A10, 1f - f, true);
            }
        }
    }

    /** Tempestade divina: funil de nuvens girando em cima, luz dourada descendo, raios caindo no chao em volta e o corpo eletrificado */
    static final class Divina extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            for (int k = 0; k < 5; k++) {
                float y = 36.5f + k * 2.3f, r = 2.8f + k * 1.7f;
                int n = 9 + k * 3;
                float vel = (1.4f - k * 0.2f);
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n + t * vel + k * 0.4;
                    float rr = r + 0.5f * sen(t * 1.3 + i * 1.7);
                    float s = 1.2f + 0.25f * k + 0.3f * sen(t * 2 + i);
                    int cor = k == 0 ? 0x9AA6BE : (k < 3 ? 0x6A7488 : 0x4E5668);
                    ponto(d, I(), rr * cos(a), y + 0.4f * sen(t * 1.7 + i), rr * sen(a), s, cor, 0.5f, false);
                    if (k < 2 && i % 2 == 0) ponto(d, I(), (rr - 0.8f) * cos(a), y - 0.6f, (rr - 0.8f) * sen(a), s * 0.7f, 0xFFE6A0, 0.18f, true);
                }
            }
            float luz = 0.7f + 0.3f * sen(t * 2.4);
            for (int k = 0; k < 3; k++)
                d.caixa(RY(k * 30f + t * 20f), -1.6f, 0, -1.6f, 1.6f, 36f, 1.6f, 0xFFE07A, 0.05f * luz, true);
            bola(d, I(), 0, 37f, 0, 2.2f, 0xFFF0B0, 0.3f * luz, true);
            for (int i = 0; i < 8; i++) {
                float f = fr(t * 0.5f + i / 8f);
                double a = rnd(i, 3) * Math.PI * 2;
                ponto(d, I(), 1.3f * cos(a), 36f - f * 36f, 1.3f * sen(a), 0.15f, 0xFFF0B0, 0.8f * sino(f), true);
            }
            for (int b = 0; b < 3; b++) {
                float cic = 2.6f + b * 0.7f;
                float f = fr(t / cic + b * 0.37f);
                if (f > 0.22f) continue;
                int g = (int) Math.floor(t / cic + b * 0.37f) * 3 + b;
                double a = rnd(g, 1) * Math.PI * 2;
                float r = 5f + 4f * rnd(g, 2);
                float[] chao = {r * sen(a), 0.2f, r * cos(a)}, topo = {2.8f * sen(a + 0.5), 36f, 2.8f * cos(a + 0.5)};
                float al = 1f - f / 0.22f * 0.6f;
                raio(d, I(), topo, chao, g * 13, 10, 3.2f, 0.42f, 0xFFF0A0, 0xFFFFFF, al);
                bola(d, I(), chao[0], 0.5f, chao[2], 1.8f * (1f - f / 0.22f) + 0.4f, 0xFFF6C8, 0.5f * al, true);
                anel(d, T(chao[0], 0.15f, chao[2]), 0.6f + f * 18f, 0, 12, 0.16f, 0xFFF0A0, al);
                d.caixa(T(chao[0], 0.03f, chao[2]), -1.3f, 0, -1.3f, 1.3f, 0.05f, 1.3f, 0x1A1610, 0.6f, false);
                for (int i = 0; i < 8; i++) {
                    double c = i * 0.785;
                    float v = f / 0.22f;
                    ponto(d, I(), chao[0] + cos(c) * v * 2.5f, 0.3f + sen(v * Math.PI) * 2f, chao[2] + sen(c) * v * 2.5f, 0.12f, 0xFFFFFF, 1f - v, true);
                }
            }
            float[][] corpo = {{-4, 12, -2, 4, 24, 2}, {-4, 24, -4, 4, 32, 4}, {-8, 12, -2, -4, 24, 2}, {4, 12, -2, 8, 24, 2}, {-4, 0, -2, 4, 12, 2}};
            int q = (int) (t * 12);
            for (int i = 0; i < 5; i++) {
                if (fr(t * 3 + i * 0.37f) > 0.6f) continue;
                float[] bx = corpo[(int) (rnd(i, q) * 5)];
                float[] a = naSuperficie(bx, i, q), b = naSuperficie(bx, i + 7, q);
                raio(d, I(), a, b, q * 5 + i, 4, 0.8f, 0.16f, 0xBFE4FF, 0xFFFFFF, 0.9f);
            }
            float entre = acao(t, 3.5f, 0.5f, 1f);
            if (entre >= 0f) raio(d, I(), new float[]{-6f, 11.5f, 0.5f}, new float[]{6f, 11.5f, 0.5f}, (int) (t * 20), 9, 2.4f, 0.28f, 0xFFF0A0, 0xFFFFFF, 1f - entre * 0.5f);
        }

        static float[] naSuperficie(float[] b, int i, int q) {
            int face = (int) (rnd(i, q + 1) * 6);
            float u = rnd(i, q + 2), v = rnd(i, q + 3);
            float x = b[0] + (b[3] - b[0]) * u, y = b[1] + (b[4] - b[1]) * v, z = b[2] + (b[5] - b[2]) * u;
            switch (face) {
                case 0: x = b[0] - 0.3f; break;
                case 1: x = b[3] + 0.3f; break;
                case 2: z = b[2] - 0.3f; break;
                case 3: z = b[5] + 0.3f; break;
                case 4: y = b[4] + 0.3f; break;
                default: z = b[5] + 0.3f; break;
            }
            return new float[]{x, y, z};
        }
    }

    /** Kraken das profundezas: redemoinho de agua nos pes e tentaculos gigantes saindo dela, se enrolando no ar e mergulhando de volta */
    static final class Abismo extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            for (int b = 0; b < 4; b++) {
                float r0 = 3.2f + b * 2.2f, r1 = r0 + 2.2f;
                int n = 14 + b * 5;
                double gira = t * (1.6f - b * 0.3f);
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n + gira;
                    float rm = (r0 + r1) / 2f;
                    float[] m = mul(T(rm * sen(a), 0.12f + b * 0.04f, rm * cos(a)), RY(graus(a)));
                    int cor = b == 0 ? 0x0A2A4A : (b == 1 ? 0x1A4A7A : (b == 2 ? 0x2A6AA0 : 0x3A86C0));
                    d.caixa(m, -rm * 0.24f, 0, -1.1f, rm * 0.24f, 0.14f, 1.1f, cor, b == 0 ? 0.8f : 0.55f - b * 0.08f, false);
                }
            }
            for (int s = 0; s < 4; s++)
                for (int i = 0; i < 18; i++) {
                    float u = i / 18f;
                    double a = s * Math.PI / 2 + u * 3.2 + t * 1.8;
                    float r = 3.2f + u * 8f;
                    ponto(d, I(), r * sen(a), 0.32f, r * cos(a), 0.2f + 0.1f * sen(t * 3 + i), 0xE6F6FF, 0.75f * (1f - u * 0.5f), false);
                }
            for (int k = 0; k < 4; k++) {
                float cic = 7.2f;
                float u = fr(t / cic + k * 0.25f) * cic;
                double a = k * Math.PI / 2 + 0.6 + 0.25 * sen(t * 0.2 + k);
                float sobe = u < 1.3f ? suave(u / 1.3f) : (u < 5.2f ? 1f : (u < 6.4f ? 1f - suave((u - 5.2f) / 1.2f) : 0f));
                float bx = 9.2f * sen(a), bz = 9.2f * cos(a);
                if (u < 6.6f) {
                    float sp = u < 1.3f ? 1f - u / 1.3f : (u > 5.2f && u < 6.4f ? (u - 5.2f) / 1.2f : 0f);
                    if (sp > 0f)
                        for (int i = 0; i < 12; i++) {
                            double c = i * 0.524;
                            float v = fr(t * 1.5f + i * 0.17f);
                            ponto(d, I(), bx + cos(c) * (1f + v * 2.5f), 0.4f + sen(v * Math.PI) * 3f, bz + sen(c) * (1f + v * 2.5f), 0.22f, 0xDDF2FF, sp * (1f - v), false);
                        }
                    anel(d, T(bx, 0.35f, bz), 2.2f + 0.4f * sen(t * 3 + k), 0, 12, 0.18f, 0xE6F6FF, 0.8f);
                }
                if (sobe <= 0.01f) continue;
                int n = 18;
                float L = 1.7f * sobe;
                float ox = sen(a), oz = cos(a);
                float sx = cos(a), sz = -sen(a);
                float th = -12f, ph = 0f;
                float[] p = {bx, -0.5f, bz};
                for (int i = 0; i < n; i++) {
                    float v = i / (float) n;
                    th += 7.5f + 5f * sen(t * 1.4 + k * 2) + v * 9f;
                    ph = 22f * sen(t * 1.9 + i * 0.35 + k);
                    double tr = Math.toRadians(th), pr = Math.toRadians(ph);
                    float up = (float) Math.cos(tr), out = (float) Math.sin(tr);
                    float dx = ox * out * (float) Math.cos(pr) + sx * (float) Math.sin(pr) * 0.8f;
                    float dz = oz * out * (float) Math.cos(pr) + sz * (float) Math.sin(pr) * 0.8f;
                    float[] q = {p[0] + dx * L, p[1] + up * L * 1.1f, p[2] + dz * L};
                    float g = 2.5f * (float) Math.pow(1f - v, 0.75) + 0.3f;
                    barra(d, p, q, g, i % 2 == 0 ? 0x5A1A3A : 0x6A2246, 1f, false);
                    barra(d, new float[]{p[0] - ox * g * 0.3f, p[1], p[2] - oz * g * 0.3f}, new float[]{q[0] - ox * g * 0.3f, q[1], q[2] - oz * g * 0.3f}, g * 0.8f, 0xC86A7A, 1f, false);
                    if (i % 2 == 0 && i < n - 2) {
                        float[] sm = {(p[0] + q[0]) / 2f - ox * g * 0.62f, (p[1] + q[1]) / 2f, (p[2] + q[2]) / 2f - oz * g * 0.62f};
                        ponto(d, I(), sm[0], sm[1], sm[2], g * 0.22f, 0xF0C8D0, 1f, false);
                        ponto(d, I(), sm[0] - ox * 0.08f, sm[1], sm[2] - oz * 0.08f, g * 0.1f, 0x8A3A4A, 1f, false);
                    }
                    if (i % 5 == 2) {
                        float f = fr(t * 0.9f + i * 0.3f + k);
                        ponto(d, I(), q[0] + ox * 0.5f, q[1] - f * q[1], q[2] + oz * 0.5f, 0.14f, 0x8ACFFF, 0.8f * (1f - f), false);
                    }
                    p = q;
                }
            }
            for (int i = 0; i < 10; i++) {
                float f = fr(t * 0.5f + i / 10f);
                double a = rnd(i, 51) * Math.PI * 2;
                float r = 4f + 7f * rnd(i, 52);
                ponto(d, I(), r * sen(a), 0.4f + f * 5f, r * cos(a), 0.18f + 0.1f * f, 0xBFE8FF, 0.6f * (1f - f), false);
            }
        }
    }

    /** Sangue do demonio: circulo de invocacao no chao com pentagrama e runas acendendo uma a uma, chifres de sombra atras da cabeca, brasas e raios vermelhos */
    static final class Demonio extends Aura {
        static final float[][][] RUNAS = new float[10][][];

        static {
            for (int r = 0; r < RUNAS.length; r++) {
                int n = 3 + (int) (rnd(r, 77) * 2);
                RUNAS[r] = new float[n][];
                for (int k = 0; k < n; k++) {
                    float x0 = (rnd(k, r * 3) - 0.5f) * 1.3f, y0 = (rnd(k, r * 3 + 1) - 0.5f) * 1.6f;
                    boolean vert = rnd(k, r * 3 + 2) < 0.5f;
                    float l = 0.6f + 0.7f * rnd(k, r * 5);
                    RUNAS[r][k] = vert ? new float[]{x0, y0 - l / 2f, x0, y0 + l / 2f} : new float[]{x0 - l / 2f, y0, x0 + l / 2f, y0 + (rnd(k, r * 7) - 0.5f) * 0.6f};
                }
            }
        }

        static void circulo(Destino d, float[] m, float r, int n, float g, int cor, float a) {
            for (int i = 0; i < n; i++) {
                double a0 = i * Math.PI * 2 / n, a1 = (i + 1) * Math.PI * 2 / n;
                fio(d, m, new float[]{r * cos(a0), 0, r * sen(a0)}, new float[]{r * cos(a1), 0, r * sen(a1)}, g, cor, a);
            }
        }

        @Override
        void desenhar(Destino d, float t) {
            float[] m = mul(T(0, 0.08f, 0), RY(t * 9f));
            float pulso = 0.75f + 0.25f * sen(t * 2.2);
            disco(d, T(0, 0.04f, 0), 9.4f, 0.02f, 0xFF1A10, 0.07f * pulso);
            circulo(d, m, 9.1f, 64, 0.26f, 0xFF2A1A, 0.95f * pulso);
            circulo(d, m, 8.5f, 64, 0.18f, 0xFF2A1A, 0.8f * pulso);
            circulo(d, m, 5.6f, 48, 0.2f, 0xFF3A1A, 0.85f * pulso);
            float[][] pt = new float[5][];
            for (int i = 0; i < 5; i++) {
                double a = i * Math.PI * 2 / 5 + Math.PI / 2;
                pt[i] = new float[]{8.5f * cos(a), 0, 8.5f * sen(a)};
            }
            for (int i = 0; i < 5; i++) fio(d, m, pt[i], pt[(i + 2) % 5], 0.22f, 0xFF3A1A, 0.9f * pulso);
            for (int i = 0; i < 5; i++) circulo(d, mul(m, T(pt[i][0], 0, pt[i][2])), 0.9f, 12, 0.14f, 0xFF6A3A, 0.9f);
            int passo = (int) (t * 2.6f) % 15;
            for (int r = 0; r < RUNAS.length; r++) {
                double a = r * Math.PI * 2 / RUNAS.length + 0.31;
                float rr = 7.05f;
                float[] mr = mul(m, T(rr * cos(a), 0, rr * sen(a)), RY(graus(-a) + 90f), RX(90f));
                boolean acesa = passo >= 10 ? (passo < 13) : r <= passo;
                float br = acesa ? (passo >= 10 ? 1f : (r == passo ? 1f : 0.85f)) : 0.22f;
                int cor = acesa ? (passo >= 10 ? 0xFFB08A : 0xFF4A2A) : 0x8A1A10;
                for (float[] s : RUNAS[r]) fio(d, mr, new float[]{s[0], s[1], 0}, new float[]{s[2], s[3], 0}, 0.16f, cor, br);
                if (acesa && r == passo) bola(d, mr, 0, 0, 0, 1.2f, 0xFF3A1A, 0.2f, true);
            }
            if (passo >= 10 && passo < 13) {
                for (int i = 0; i < 5; i++) fio(d, m, pt[i], pt[(i + 2) % 5], 0.7f, 0xFF6A3A, 0.3f);
                bola(d, I(), 0, 0.6f, 0, 3.4f, 0xFF2A1A, 0.1f, true);
            }
            for (int i = 0; i < 16; i++) {
                float f = fr(t * 0.45f + i / 16f);
                double a = rnd(i, 81) * Math.PI * 2;
                float r = 2f + 7f * rnd(i, 82);
                ponto(d, I(), r * sen(a) + sen(t * 2 + i) * 0.4f, f * 16f, r * cos(a), 0.15f * (1f - f) + 0.06f, f < 0.4f ? 0xFFB040 : 0xFF3A10, 1f - f, true);
            }
            for (int i = 0; i < 18; i++) {
                double a = i * Math.PI * 2 / 18 + t * 0.3;
                float f = fr(t * 0.3f + rnd(i, 83));
                ponto(d, I(), 9.4f * sen(a), 0.6f + f * 2.5f, 9.4f * cos(a), 0.7f + f, i % 2 == 0 ? 0x1A0808 : 0x2A0A0A, 0.45f * (1f - f), false);
            }
            float rr = acao(t, 4.2f, 0.25f, 1.3f);
            if (rr >= 0f) {
                int g = (int) (t * 30);
                double a0 = rnd(1, (int) (t / 4.2f)) * Math.PI * 2, a1 = a0 + 1.8 + rnd(2, (int) (t / 4.2f));
                float[] p0 = {9.1f * sen(a0), 0.2f, 9.1f * cos(a0)}, p1 = {9.1f * sen(a1), 0.2f, 9.1f * cos(a1)};
                float[] meio = {(p0[0] + p1[0]) * 0.3f, 9f, (p0[2] + p1[2]) * 0.3f};
                raio(d, I(), p0, meio, g, 5, 2f, 0.3f, 0xFF2A1A, 0xFFC0A0, 1f - rr);
                raio(d, I(), meio, p1, g + 9, 5, 2f, 0.3f, 0xFF2A1A, 0xFFC0A0, 1f - rr);
            }
            float chifre = plato(acao(t, 8f, 6f, 0f), 0.15f, 0.2f);
            if (chifre > 0.01f)
                for (int s = -1; s <= 1; s += 2) {
                    float[] p = {s * 2.6f, 31.2f, -3.6f};
                    double yaw = 0, pit = 0;
                    int n = 12;
                    float cres = suave(lim(chifre * 1.4f));
                    for (int i = 0; i < n; i++) {
                        float v = i / (float) n;
                        float[] q = {p[0] + s * (1.05f - v * 1.1f) * cres, p[1] + (1.2f - v * 0.95f) * cres + 0.12f * sen(t * 2 + i), p[2] - (0.7f - v * 1.7f) * cres};
                        float g = (1.8f * (1f - v) + 0.25f) * cres;
                        barra(d, p, q, g, 0x120610, 0.82f * chifre, false);
                        barra(d, new float[]{p[0], p[1] + g * 0.35f, p[2] + g * 0.3f}, new float[]{q[0], q[1] + g * 0.35f, q[2] + g * 0.3f}, g * 0.28f, 0xFF2A1A, 0.75f * chifre, true);
                        p = q;
                    }
                    ponto(d, I(), p[0], p[1], p[2], 0.25f, 0xFF6A3A, chifre, true);
                }
        }
    }

    /** Galaxia viva: galaxia em espiral deitada girando na cintura, nucleo brilhante, nuvens de poeira, planetas em orbitas e estrela cadente */
    static final class Galaxia extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            float[] g = mul(T(0, 14.5f + 0.4f * sen(t * 0.6), 0), RX(22f + 4f * sen(t * 0.3)), RZ(6f * sen(t * 0.25)), RY(t * 22f));
            for (int arm = 0; arm < 3; arm++)
                for (int j = 0; j < 72; j++) {
                    float u = (j + 0.5f) / 72f;
                    double th = arm * Math.PI * 2 / 3 + u * 4.6 + (rnd(j, arm * 7) - 0.5f) * 0.45f;
                    float r = 3.2f + 11.5f * u + (rnd(j, arm * 7 + 1) - 0.5f) * 1.2f;
                    float y = (rnd(j, arm * 7 + 2) - 0.5f) * (1.2f - u * 0.7f);
                    int cor = u < 0.25f ? 0xFFF0C8 : (u < 0.55f ? (j % 3 == 0 ? 0xFFFFFF : 0xCFE0FF) : (j % 3 == 0 ? 0xE08AFF : (j % 3 == 1 ? 0x8AA8FF : 0xFF9AD8)));
                    float tw = 0.65f + 0.35f * sen(t * (2 + rnd(j, arm)) + j);
                    ponto(d, g, r * cos(th), y, r * sen(th), (0.14f + 0.18f * rnd(j, arm * 7 + 3)) * (1.2f - u * 0.4f), cor, tw, true);
                    if (j % 6 == 3) ponto(d, g, (r - 0.8f) * cos(th - 0.12), y, (r - 0.8f) * sen(th - 0.12), 0.7f, 0x24123A, 0.3f, false);
                    if (j % 8 == 1) ponto(d, g, r * cos(th + 0.1), y, r * sen(th + 0.1), 1.4f, u < 0.5f ? 0x8A6AFF : 0xFF6AD8, 0.07f, true);
                }
            for (int k = 0; k < 4; k++)
                d.caixa(mul(g, RY(k * 22.5f)), -4.6f, -0.35f, -1.9f, 4.6f, 0.35f, 1.9f, 0xFFE6B0, 0.08f, true);
            bola(d, g, 0, 0, 0, 2.2f, 0xFFF2D0, 0.14f, true);
            float[][] pl = {{6.2f, 0.75f, 1.1f, 0x6A9AFF}, {9.4f, 1.0f, -0.6f, 0xE0A060}, {13f, 0.65f, 0.4f, 0x7AE0B0}};
            for (int i = 0; i < pl.length; i++) {
                double a = t * (0.9f - i * 0.22f) + i * 2.1;
                float[] p = {pl[i][0] * cos(a), pl[i][2] + 0.5f * sen(a * 2), pl[i][0] * sen(a)};
                float[] mp = mul(g, T(p[0], p[1], p[2]), RY(t * 80f));
                bola(d, mp, 0, 0, 0, pl[i][1], (int) pl[i][3], 1f, false);
                d.caixa(mp, -pl[i][1] * 0.7f, pl[i][1] * 0.2f, -pl[i][1] * 0.7f, pl[i][1] * 0.7f, pl[i][1] * 0.45f, pl[i][1] * 0.7f, 0xFFFFFF, 0.25f, true);
                if (i == 1)
                    for (int k = 0; k < 8; k++)
                        d.caixa(mul(mp, RZ(18f), RY(k * 45f)), -0.75f, -0.05f, 1.45f, 0.75f, 0.05f, 2.1f, 0xE8D8A8, 0.9f, false);
                for (int k = 1; k < 6; k++) {
                    double b = a - k * 0.06;
                    ponto(d, g, pl[i][0] * cos(b), pl[i][2] + 0.5f * sen(b * 2), pl[i][0] * sen(b), 0.08f, 0xCFE0FF, 0.5f - k * 0.08f, true);
                }
            }
            for (int i = 0; i < 26; i++) {
                float y = (rnd(i, 91) - 0.3f) * 30f + 14f;
                double a = rnd(i, 92) * Math.PI * 2 + t * 0.05;
                float r = 9f + 8f * rnd(i, 93);
                float tw = Math.max(0f, sen(t * (1.5 + rnd(i, 94) * 2.5) + i * 1.3));
                float s = 0.35f * tw;
                float[] m = T(r * cos(a), y, r * sen(a));
                d.caixa(m, -s, -0.05f, -0.05f, s, 0.05f, 0.05f, 0xFFFFFF, tw, true);
                d.caixa(m, -0.05f, -s, -0.05f, 0.05f, s, 0.05f, 0xFFFFFF, tw, true);
            }
            float cad = acao(t, 5f, 0.8f, 2f);
            if (cad >= 0f) {
                int g2 = (int) (t / 5f);
                double a = rnd(g2, 5) * Math.PI * 2;
                float[] p0 = {16f * cos(a), 34f, 16f * sen(a)}, p1 = {-10f * cos(a + 0.6), 22f, -10f * sen(a + 0.6)};
                for (int k = 0; k < 10; k++) {
                    float v = cad - k * 0.025f;
                    if (v < 0) break;
                    ponto(d, I(), p0[0] + (p1[0] - p0[0]) * v, p0[1] + (p1[1] - p0[1]) * v, p0[2] + (p1[2] - p0[2]) * v, 0.28f - k * 0.024f, k < 3 ? 0xFFFFFF : 0xBFD8FF, 1f - k * 0.09f, true);
                }
            }
        }
    }

    /** Fantasmas do passado: as copias da sua skin sao desenhadas na camada do jogo e no menu; aqui ficam os rastros de alma em volta */
    static final class Ecos extends Aura {
        @Override
        void desenhar(Destino d, float t) {
            for (int i = 0; i < 22; i++) {
                float f = fr(t * 0.28f + i / 22f);
                double a = rnd(i, 61) * Math.PI * 2 + f * 2.2 * (i % 2 == 0 ? 1 : -1);
                float r = 3.5f + 5f * f + 1.5f * rnd(i, 62);
                float y = 3f + 26f * rnd(i, 63) + f * 4f;
                ponto(d, I(), r * sen(a), y, r * cos(a), 0.22f * (1f - f) + 0.05f, i % 3 == 0 ? 0xFFFFFF : 0x8AD0FF, 0.85f * sino(f), true);
                if (i % 2 == 0) ponto(d, I(), r * sen(a) * 0.9f, y - 0.6f, r * cos(a) * 0.9f, 0.5f, 0x6AB8FF, 0.07f * sino(f), true);
            }
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI * 2 / 24 + t * 0.25;
                ponto(d, I(), 6.5f * sen(a), 0.12f, 6.5f * cos(a), 0.45f, 0x8AD0FF, 0.12f + 0.08f * sen(t * 2 + i * 0.7), true);
            }
        }

        /** posicao, transparencia e atraso (em segundos) de cada fantasma k, no espaco do jogador (blocos: 1 = 16 pixels) */
        public static float[] fantasma(int k, float t) {
            float f = fr(t / 3.6f + k / 3f);
            float[][] dir = {{-0.85f, 0.55f}, {0.85f, 0.55f}, {0f, 1.15f}};
            float esp = 0.35f + 0.65f * f;
            float alfa = 0.42f * sen(f * Math.PI);
            return new float[]{dir[k][0] * esp, dir[k][1] * esp, alfa, 0.25f + k * 0.25f};
        }
    }
}
