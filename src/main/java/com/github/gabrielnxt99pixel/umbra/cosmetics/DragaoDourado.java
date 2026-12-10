package com.github.gabrielnxt99pixel.umbra.cosmetics;

import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Destino;
import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Parte;
import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Pet;

import static com.github.gabrielnxt99pixel.umbra.cosmetics.CosmeticosUmbra.ao;
import static com.github.gabrielnxt99pixel.umbra.cosmetics.PetsExtras.*;
import static com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.*;

/**
 * Dragao Dourado Imperial: dragao chines comprido, de escamas douradas, juba e barbatanas de fogo,
 * galhadas de coral, bigodes compridos e cinco garras em cada pata. Da voltas em volta do jogador
 * nadando no ar, correndo atras da perola flamejante, passando por nuvens da sorte; de vez em quando
 * tenta pegar a perola com a garra e solta um rugido dourado.
 * Espaco P: pes do jogador y=0, topo da cabeca y=32, frente +z. Cabeca do dragao olhando para +z.
 */
final class DragaoDourado extends Pet {

    static final int OURO = 0xF2C230, OURO2 = 0xE0A820, OURO3 = 0xFFE27A, OURO4 = 0xC8901A, CREME = 0xFFF0C0, CREME2 = 0xEAD39A,
            VERM = 0xC8281E, LARANJA = 0xF06A1A, AMARELO = 0xFFC83A, CORAL = 0xD8781A, MARFIM = 0xF4ECD8, JADE = 0x2AE0A0;

    static final int N = 46;
    static final float PASSO = 1.25f;

    Parte gomoA, gomoB, aleta, cabeca, mandibula, juba, perola, nuvem, cauda;
    Parte[] patas;

    /** pata com cinco garras: ombro na origem, para o lado l (-1 direita, 1 esquerda) */
    static Parte pata(int l) {
        Parte p = new Parte(0, 0, 0);
        float[] o = {0, 0, 0}, cot = {l * 1.4f, -2.2f, 1.0f}, pul = {l * 1.5f, -4.1f, 2.4f};
        p.seg(o, cot, 1.25f, OURO2);
        p.seg(cot, pul, 1.0f, OURO);
        p.seg(new float[]{l * 0.2f, -0.3f, 0.3f}, new float[]{l * 1.3f, -2.1f, 1.4f}, 0.6f, CREME2);
        rb(p, pul[0], pul[1] - 0.35f, pul[2] + 0.5f, 1.6f, 0.8f, 1.5f, OURO, 0.3f);
        chama(p, new float[][]{{l * 1.6f, -2.0f, 0.6f}, {l * 2.3f, -1.6f, -0.8f}, {l * 2.7f, -1.0f, -2.2f}}, 0.6f, 0.2f);
        chama(p, new float[][]{{l * 1.2f, -1.2f, 0.2f}, {l * 1.9f, -0.6f, -1.0f}, {l * 2.2f, 0.1f, -2.0f}}, 0.45f, 0.15f);
        for (int g = 0; g < 5; g++) {
            double ang = Math.toRadians(-50 + g * 25);
            float sx = l * (float) Math.sin(ang), cz = (float) Math.cos(ang);
            float[] b = {pul[0] + 0.55f * sx, pul[1] - 0.6f, pul[2] + 0.6f + 0.45f * cz};
            float[] e = {b[0] + 0.7f * sx, b[1] - 0.35f, b[2] + 0.7f * cz};
            float[] f = {e[0] + 0.3f * sx, e[1] - 0.6f, e[2] + 0.35f * cz};
            p.seg(b, e, 0.32f, OURO2);
            p.seg(e, f, 0.24f, MARFIM);
        }
        return p;
    }

    // ------------------------------------------------------------------ pecas

    /** mecha de fogo: varios trechos afinando, do vermelho na raiz ao amarelo na ponta */
    static void chama(Parte p, float[][] pts, float g0, float g1) {
        int n = pts.length - 1;
        for (int i = 0; i < n; i++) {
            float u = i / (float) Math.max(1, n - 1);
            int c = u < 0.34f ? VERM : (u < 0.7f ? LARANJA : AMARELO);
            p.seg(pts[i], pts[i + 1], g0 + (g1 - g0) * (i / (float) n), c);
        }
    }

    /** gomo do corpo no tamanho 1 (raio 1, comprimento de -1 a 1 em z): escamas em telhado, barriga em placas e a faixa coral */
    static Parte gomo(boolean alterna) {
        Parte p = new Parte(0, 0, 0);
        rb(p, 0, 0.05f, 0, 2.0f, 1.85f, 2.0f, alterna ? OURO : OURO2, 0.55f);
        for (int r = 0; r < 2; r++) {
            float z0 = -0.95f + r * 1.0f;
            for (int k = -1; k <= 1; k++) {
                float[] m = mul(T(k * 0.56f, 0.86f - Math.abs(k) * 0.12f, z0), RZ(-k * 22f), RX(-14f));
                int c = (k + r + (alterna ? 1 : 0)) % 2 == 0 ? OURO : OURO2;
                p.bloco(m, -0.33f, -0.09f, 0, 0.33f, 0.09f, 0.98f, c);
                p.bloco(m, -0.33f, 0.06f, 0.78f, 0.33f, 0.11f, 0.98f, OURO3);
            }
            for (int s = -1; s <= 1; s += 2)
                for (int k = 0; k < 2; k++) {
                    float[] m = mul(T(s * (0.93f - k * 0.04f), 0.32f - k * 0.55f, z0 + 0.04f), RZ(s * (-62f - k * 22f)), RX(-12f));
                    p.bloco(m, -0.3f, -0.08f, 0, 0.3f, 0.08f, 0.96f, (k + r) % 2 == 0 ? OURO2 : OURO);
                    p.bloco(m, -0.3f, 0.05f, 0.78f, 0.3f, 0.1f, 0.96f, OURO3);
                }
        }
        for (int s = -1; s <= 1; s += 2) p.bloco(I(), s * 0.98f - 0.08f, -0.62f, -1f, s * 0.98f + 0.08f, -0.42f, 1f, CORAL);
        p.bloco(I(), -0.68f, -0.98f, -0.95f, 0.68f, -0.7f, 0.95f, CREME);
        for (int k = 0; k < 2; k++) p.bloco(I(), -0.66f, -1.0f, -0.08f + k - 0.5f, 0.66f, -0.94f, 0.04f + k - 0.5f, CREME2);
        return p;
    }

    @Override
    void montar() {
        gomoA = gomo(true);
        gomoB = gomo(false);

        // barbatana das costas (no tamanho 1, em cima do gomo, inclinada para tras)
        Parte a = aleta = new Parte(0, 0.9f, 0);
        a.bloco(mul(T(0, 0.85f, 0.3f), RX(-35f)), -0.09f, 0, -0.45f, 0.09f, 0.75f, 0.45f, VERM);
        a.bloco(mul(T(0, 0.85f, 0.3f), RX(-35f)), -0.08f, 0.75f, -0.32f, 0.08f, 1.2f, 0.28f, LARANJA);
        a.bloco(mul(T(0, 0.85f, 0.3f), RX(-35f)), -0.07f, 1.2f, -0.18f, 0.07f, 1.5f, 0.12f, AMARELO);

        // ---------------- cabeca (nuca na origem, olhando para +z)
        Parte c = cabeca = new Parte(0, 0, 0);
        rb(c, 0, 1.2f, 1.7f, 4.8f, 3.9f, 4.6f, OURO, 0.95f);
        rb(c, 0, 0.6f, 1.2f, 4.2f, 3.0f, 3.6f, OURO2, 0.8f);
        rb(c, 0, 0.55f, 6.2f, 3.4f, 2.4f, 5.2f, OURO, 0.6f);
        rb(c, 0, 1.55f, 8.5f, 3.1f, 1.7f, 1.7f, OURO2, 0.5f);
        rb(c, 0, 2.15f, 8.9f, 1.8f, 0.7f, 1.0f, OURO3, 0.25f);
        for (int s = -1; s <= 1; s += 2) {
            bx(c, s * 0.75f, 1.95f, 9.4f, 0.55f, 0.45f, 0.25f, 0x3A1A0A);
            bx(c, s * 0.75f, 2.1f, 9.35f, 0.75f, 0.25f, 0.3f, VERM);
        }
        for (int k = 0; k < 4; k++) bx(c, 0, 1.95f + k * 0.08f, 4.8f + k * 1.0f, 0.55f, 0.35f, 0.7f, k % 2 == 0 ? OURO3 : OURO4);
        for (int s = -1; s <= 1; s += 2) {
            c.bloco(I(), s * 1.62f - 0.12f, -0.5f, 3.8f, s * 1.62f + 0.12f, -0.2f, 9.0f, VERM);
            for (int k = 0; k < 5; k++) bx(c, s * 1.4f, -0.55f, 4.6f + k * 0.9f, 0.3f, 0.35f, 0.3f, 0xFFFFF4);
            c.seg(new float[]{s * 1.3f, -0.4f, 8.4f}, new float[]{s * 1.25f, -1.6f, 8.7f}, 0.45f, 0xFFFFF0);
            // sobrancelha forte e olho de jade
            rb(c, s * 1.35f, 2.95f, 3.4f, 1.7f, 0.85f, 1.7f, 0xE89A20, 0.3f);
            rb(c, s * 1.75f, 2.0f, 4.1f, 1.0f, 1.0f, 1.2f, 0xFFFDF0, 0.15f);
            bx(c, s * 2.25f, 2.0f, 4.2f, 0.12f, 0.75f, 0.75f, JADE | BRILHO);
            bx(c, s * 2.3f, 2.0f, 4.2f, 0.1f, 0.62f, 0.2f, 0x0A140E);
            bx(c, s * 2.3f, 2.25f, 4.45f, 0.08f, 0.18f, 0.18f, 0xFFFFFF | BRILHO);
            c.bloco(I(), s * 1.25f - 0.6f, 2.5f, 3.4f, s * 1.25f + 0.6f + s * 0.4f, 2.75f, 4.9f, OURO2);
            chama(c, new float[][]{{s * 1.6f, 3.3f, 3.6f}, {s * 2.6f, 4.0f, 2.6f}, {s * 3.4f, 4.4f, 1.2f}, {s * 3.8f, 4.5f, -0.2f}}, 0.55f, 0.2f);
            chama(c, new float[][]{{s * 2.1f, 3.0f, 3.9f}, {s * 3.0f, 3.2f, 3.0f}, {s * 3.7f, 3.0f, 2.0f}}, 0.4f, 0.15f);
            // barbatanas das bochechas
            for (int k = 0; k < 3; k++) {
                float y = 1.7f - k * 0.9f;
                chama(c, new float[][]{{s * 2.3f, y, 2.6f}, {s * (3.2f + k * 0.2f), y + 0.2f - k * 0.15f, 1.4f}, {s * (4.0f + k * 0.3f), y + 0.3f - k * 0.3f, -0.2f}, {s * (4.3f + k * 0.3f), y + 0.5f - k * 0.4f, -1.6f}}, 0.55f, 0.18f);
            }
            // galhadas de coral
            float[][] gal = {{s * 1.1f, 3.0f, 1.4f}, {s * 1.5f, 4.7f, 0.7f}, {s * 2.1f, 6.4f, -0.3f}, {s * 2.5f, 7.9f, -1.7f}, {s * 2.3f, 9.0f, -3.2f}};
            float[] gg = {0.85f, 0.72f, 0.6f, 0.45f};
            int[] gc = {CORAL, 0xE08A22, 0xE8A02A, 0xFFE6A0};
            for (int k = 0; k < 4; k++) c.seg(gal[k], gal[k + 1], gg[k], gc[k]);
            c.seg(gal[1], new float[]{s * 1.7f, 6.2f, 1.6f}, 0.45f, 0xE08A22);
            c.seg(new float[]{s * 1.7f, 6.2f, 1.6f}, new float[]{s * 1.6f, 7.1f, 2.3f}, 0.3f, 0xFFE6A0);
            c.seg(gal[2], new float[]{s * 3.1f, 8.1f, 0.2f}, 0.4f, 0xE8A02A);
            c.seg(new float[]{s * 3.1f, 8.1f, 0.2f}, new float[]{s * 3.3f, 9.0f, 0.6f}, 0.28f, 0xFFE6A0);
            c.seg(gal[3], new float[]{s * 3.3f, 8.9f, -1.2f}, 0.32f, 0xFFE6A0);
        }
        // crista de fogo na testa
        chama(c, new float[][]{{0, 3.1f, 3.3f}, {0, 4.2f, 2.4f}, {0, 4.9f, 1.0f}, {0, 5.1f, -0.4f}}, 0.6f, 0.2f);

        // ---------------- mandibula
        Parte m = mandibula = new Parte(0, -0.3f, 2.4f);
        rb(m, 0, -1.0f, 5.2f, 2.8f, 1.0f, 5.8f, OURO2, 0.3f);
        m.bloco(I(), -1.3f, -1.55f, 2.6f, 1.3f, -1.4f, 7.9f, CREME);
        m.bloco(I(), -0.9f, -0.55f, 3.2f, 0.9f, -0.45f, 7.6f, 0x7A1018);
        m.bloco(I(), -0.4f, -0.5f, 3.4f, 0.4f, -0.38f, 7.9f, 0xE04A68);
        m.bloco(I(), -0.25f, -0.45f, 7.8f, 0.25f, -0.1f, 8.4f, 0xF06A84);
        for (int s = -1; s <= 1; s += 2) {
            for (int k = 0; k < 4; k++) bx(m, s * 1.15f, -0.4f, 4.4f + k * 0.9f, 0.28f, 0.3f, 0.28f, 0xFFFFF4);
            m.seg(new float[]{s * 1.05f, -0.6f, 7.7f}, new float[]{s * 1.05f, 0.5f, 7.9f}, 0.4f, 0xFFFFF0);
        }
        for (int k = 0; k < 5; k++) {
            float z = 3.2f + k * 1.0f, x = (k % 2 == 0 ? -0.6f : 0.6f);
            float[][] b = {{x, -1.5f, z}, {x * 1.2f, -2.6f, z - 0.8f}, {x * 1.3f, -3.6f + k * 0.15f, z - 2.0f}, {x * 1.2f, -4.2f + k * 0.2f, z - 3.2f}};
            for (int i = 0; i < 3; i++) m.seg(b[i], b[i + 1], 0.55f - i * 0.12f, i == 0 ? CREME : (i == 1 ? 0xFFE6A0 : AMARELO));
        }

        // ---------------- juba (atras da cabeca, balanca)
        Parte j = juba = new Parte(0, 1.4f, 0.2f);
        float[][] raiz = {{-2.1f, 2.6f}, {-1.0f, 3.4f}, {0.2f, 3.6f}, {1.3f, 3.3f}, {2.2f, 2.4f}, {-2.5f, 1.0f}, {2.5f, 1.0f}, {-2.0f, -0.4f}, {2.0f, -0.4f}, {-0.8f, 2.0f}, {0.9f, 2.0f}};
        for (int i = 0; i < raiz.length; i++) {
            float x = raiz[i][0], y = raiz[i][1];
            float l = 0.78f + 0.3f * rnd(i, 7);
            chama(j, new float[][]{{x * 0.9f, y, 0.6f}, {x * 1.25f, y + 0.7f * l, -1.2f * l}, {x * 1.5f, y + 0.9f * l, -2.9f * l}, {x * 1.6f, y + 0.5f * l, -4.6f * l}, {x * 1.5f, y - 0.2f, -6.0f * l}},
                    0.95f, 0.28f);
        }

        patas = new Parte[]{pata(-1), pata(1)};

        // ---------------- ponta do rabo: leque de fogo
        Parte r = cauda = new Parte(0, 0, 0);
        for (int i = 0; i < 9; i++) {
            float ang = -60f + i * 15f;
            double a2 = Math.toRadians(ang);
            float l = 3.2f + 1.6f * (1f - Math.abs(i - 4) / 4f);
            chama(r, new float[][]{{0, 0, 0}, {0, (float) Math.sin(a2) * l * 0.4f, -l * 0.35f}, {0, (float) Math.sin(a2) * l * 0.8f, -l * 0.7f}, {0, (float) Math.sin(a2) * l, -l}}, 0.6f, 0.2f);
        }

        // ---------------- perola flamejante
        Parte q = perola = new Parte(0, 0, 0);
        rb(q, 0, 0, 0, 2.2f, 2.2f, 2.2f, 0xFFF8E8 | BRILHO, 0.7f);
        rb(q, 0, 0, 0, 1.7f, 2.4f, 1.7f, 0xFFFCF4 | BRILHO, 0.5f);
        bx(q, 0.45f, 0.5f, 0.9f, 0.5f, 0.5f, 0.2f, 0xFFFFFF | BRILHO);
        for (int k = 0; k < 6; k++) {
            double a2 = k * Math.PI / 3;
            q.seg(new float[]{1.05f * (float) Math.cos(a2), -0.6f + k * 0.2f, 1.05f * (float) Math.sin(a2)},
                    new float[]{1.05f * (float) Math.cos(a2 + 0.8), -0.2f + k * 0.2f, 1.05f * (float) Math.sin(a2 + 0.8)}, 0.18f, 0xFFD27A | BRILHO);
        }

        // ---------------- nuvem da sorte: blocos fofos + caracol nas pontas
        Parte n = nuvem = new Parte(0, 0, 0);
        float[][] bol = {{0, 0, 0, 3.4f, 2.4f}, {-2.6f, -0.4f, 0, 2.6f, 1.8f}, {2.8f, -0.3f, 0, 2.8f, 2.0f}, {-1.0f, 1.2f, 0, 2.4f, 1.8f}, {1.3f, 1.1f, 0, 2.2f, 1.7f}};
        for (float[] b : bol) {
            rb(n, b[0], b[1], b[2], b[3], b[4], 2.2f, 0xF4F6FA, 0.6f);
            rb(n, b[0], b[1] - b[4] * 0.32f, b[2], b[3] * 0.92f, b[4] * 0.4f, 2.25f, 0xCFE0F0, 0.3f);
        }
        for (int s = -1; s <= 1; s += 2) {
            float cx = s * 5.0f, cy = -0.6f;
            float[] ant = null;
            for (int k = 0; k <= 14; k++) {
                double a2 = k * 0.42;
                float rr = 1.4f * (1f - k / 18f);
                float[] pt = {cx + s * rr * (float) Math.cos(a2), cy + rr * (float) Math.sin(a2), 0};
                if (ant != null) n.seg(ant, pt, 0.5f, k % 3 == 0 ? 0xFFE6A0 : 0xF4F6FA);
                ant = pt;
            }
        }
        n.bloco(I(), -4.6f, -1.35f, 1.1f, 4.6f, -1.2f, 1.2f, 0xFFD27A);
    }

    // ------------------------------------------------------------------ caminho

    /** ponto do caminho da cabeca no tempo s: voltas em volta do jogador subindo e descendo */
    static float[] caminho(double s, boolean cartao) {
        double th = s * (Math.PI * 2 / 9.0);
        float r = (cartao ? 9.5f : 15f) + (cartao ? 1.2f : 2.2f) * sen(s * 0.9);
        float y = (cartao ? 0f : 22f) + (cartao ? 3.2f : 5f) * sen(th * 1.5 + 0.7) + 1.6f * sen(s * 2.3);
        return new float[]{r * sen(th), y, r * cos(th)};
    }

    void tudo(Destino d, float t, boolean cartao) {
        float r = cartao ? 9.5f : 15f;
        float vel = r * (float) (Math.PI * 2 / 9.0);
        float dt = PASSO / vel;
        float[][] p = new float[N][];
        for (int i = 0; i < N; i++) {
            float[] c = caminho(t - i * dt, cartao);
            float u = i / (float) (N - 1);
            float onda = sen(t * 2.6 - i * 0.42) * 1.3f * u, sobe = sen(t * 2.0 - i * 0.33) * 0.9f * u;
            float rx = c[0], rz = c[2], rn = (float) Math.sqrt(rx * rx + rz * rz) + 1e-4f;
            p[i] = new float[]{c[0] + rx / rn * onda, c[1] + sobe, c[2] + rz / rn * onda};
        }
        float rugido = acao(t, 11f, 1.8f, 4f), garra = acao(t, 7f, 1.4f, 1.5f);
        float abre = rugido >= 0f ? 38f * plato(rugido, 0.12f, 0.3f) : 6f + 5f * Math.max(0f, sen(t * 1.4));

        // corpo
        for (int i = 0; i < N - 1; i++) {
            float[] a = p[i + 1], b = p[i];
            float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
            float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            float yaw = (float) Math.toDegrees(Math.atan2(dx, dz)), pitch = (float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)));
            float u = i / (float) (N - 2);
            float g = i < 3 ? 1.85f + i * 0.1f : 2.05f * (1f - 0.78f * (float) Math.pow(u, 1.3)) + (u < 0.2f ? 0.15f : 0f);
            float[] m = mul(T((a[0] + b[0]) / 2f, (a[1] + b[1]) / 2f, (a[2] + b[2]) / 2f), RY(yaw), RX(pitch), RZ(8f * sen(t * 0.8 - i * 0.2)));
            d.parte(i % 2 == 0 ? gomoA : gomoB, mul(m, S3(g, g, len * 0.5f * 1.25f)));
            if (i >= 2 && i < N - 4) d.parte(aleta, mul(m, S(g * (i < 6 ? 1.15f : 0.95f)), giro(aleta, 10f * sen(t * 3.2 - i * 0.5), 0, 0)));
            float brilho = (float) Math.pow(Math.max(0f, sen(t * 3.5 - i * 0.32)), 14);
            if (brilho > 0.05f) d.caixa(m, -g * 0.85f, g * 0.55f, -len * 0.55f, g * 0.85f, g * 1.02f, len * 0.55f, 0xFFF6C8, 0.42f * brilho, true);
            if (i == 6 || i == 26) {
                boolean frente = i == 6;
                for (int s = -1; s <= 1; s += 2) {
                    float rema = 32f * sen(t * 3.4 + (frente ? 0f : 1.7f) + (s > 0 ? Math.PI : 0));
                    float alcanca = frente && s < 0 && garra >= 0f ? plato(garra, 0.25f, 0.3f) : 0f;
                    float[] mo = mul(m, T(s * g * 0.75f, -g * 0.35f, 0));
                    d.parte(patas[s < 0 ? 0 : 1], mul(mo, RX(-rema * (1f - alcanca) - 75f * alcanca), RZ(s * (-12f - 10f * alcanca)), RY(s * (-20f * alcanca))));
                }
            }
            if (i == N - 2) d.parte(cauda, mul(m, T(0, 0, -len * 0.5f), RY(18f * sen(t * 3.1)), RX(8f * sen(t * 2.3))));
            if (i % 3 == 0) {
                float f = fr(t * 0.9f + i * 0.13f);
                ponto(d, m, (rnd(i, 3) - 0.5f) * g * 2f, g * 0.6f + f * 1.5f, (rnd(i, 4) - 0.5f) * len, 0.14f, 0xFFE27A, 0.9f * (1f - f), true);
            }
        }

        // cabeca: olha um pouco para a perola, sacode quando ruge
        float[] cab = mul(olhando(p[1], p[0]), RY(10f * sen(t * 0.7)), RX(-6f * sen(t * 0.9) - (rugido >= 0f ? 14f * plato(rugido, 0.12f, 0.3f) : 0f)),
                RZ(rugido >= 0f ? 6f * sen(t * 30) * plato(rugido, 0.1f, 0.3f) : 0f), S(1.32f));
        d.parte(cabeca, cab);
        d.parte(mandibula, mul(cab, giro(mandibula, abre, 0, 0)));
        d.parte(juba, mul(cab, giro(juba, 8f * sen(t * 2.4), 10f * sen(t * 1.7), 0)));
        // bigodes compridos que ondulam para tras
        for (int s = -1; s <= 1; s += 2) {
            float[] ant = {s * 1.55f, 0.5f, 8.7f};
            for (int k = 1; k <= 16; k++) {
                float v = k / 16f;
                float[] q = {s * (1.55f + 1.6f * (float) Math.sin(Math.min(1f, v * 2.2f) * Math.PI / 2) + 0.6f * v), 0.5f - 0.9f * v + 1.1f * sen(t * 3.6 - k * 0.5) * v,
                        8.7f + 1.0f * (1f - v) - 11.5f * v * v + 0.7f * sen(t * 2.4 - k * 0.4) * v};
                float[] wa = {px(cab, ant[0], ant[1], ant[2]), py(cab, ant[0], ant[1], ant[2]), pz(cab, ant[0], ant[1], ant[2])};
                float[] wb = {px(cab, q[0], q[1], q[2]), py(cab, q[0], q[1], q[2]), pz(cab, q[0], q[1], q[2])};
                float gg = 0.42f - 0.3f * v;
                float dx = wb[0] - wa[0], dy = wb[1] - wa[1], dz = wb[2] - wa[2];
                float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (len > 0.01f) d.caixa(ao(wa, wb), -gg / 2f, -gg / 2f, -0.05f, gg / 2f, gg / 2f, len + 0.05f, k > 12 ? 0xFFE6A0 : AMARELO, 1f, false);
                ant = q;
            }
        }
        // rugido: aneis dourados saindo da boca e bafo de luz
        if (rugido >= 0f) {
            float forca = plato(rugido, 0.12f, 0.3f);
            for (int k = 0; k < 3; k++) {
                float f = fr(rugido * 2.2f + k / 3f);
                float rr = 1.2f + f * 6f;
                float[] mr = mul(cab, T(0, -0.2f, 10f + f * 9f), RX(90f));
                for (int i = 0; i < 16; i++) {
                    double a = i * Math.PI / 8;
                    ponto(d, mr, rr * cos(a), 0, rr * sen(a), 0.22f, 0xFFE27A, forca * (1f - f), true);
                }
            }
            for (int i = 0; i < 14; i++) {
                float f = fr(t * 2.5f + i / 14f);
                ponto(d, cab, (rnd(i, 5) - 0.5f) * 2f * f * 3f, -0.2f + (rnd(i, 6) - 0.5f) * 2f * f * 2f, 9.5f + f * 8f, 0.35f + f * 0.6f, f < 0.4f ? 0xFFF6C8 : 0xFFC83A, forca * (1f - f) * 0.8f, true);
            }
        }

        // perola flamejante na frente, a garra tenta pegar
        float adiante = 1.8f - (garra >= 0f ? 0.65f * plato(garra, 0.25f, 0.3f) : 0f);
        float[] pp = caminho(t + adiante, cartao);
        float[] mp = mul(T(pp[0], pp[1] + 4.2f + 0.6f * sen(t * 2.2), pp[2]), RY(t * 120f), RX(15f * sen(t)), S(1.5f));
        d.parte(perola, mp);
        for (int i = 0; i < 12; i++) {
            double a = Math.toRadians(i * 30 + t * 220);
            float f = fr(t * 1.8f + i * 0.29f);
            float rr = 1.4f + f * 1.6f;
            int cor = f < 0.3f ? 0xFFF0A0 : (f < 0.6f ? 0xFFA428 : 0xE0301C);
            ponto(d, mp, cos(a) * rr, sen(a * 2 + t * 3) * 0.7f + f * 2.2f, sen(a) * rr, 0.42f * (1f - f) + 0.1f, cor, 0.9f * (1f - f * 0.5f), true);
        }
        ponto(d, mp, 0, 0, 0, 1.45f, 0xFFE6A0, 0.18f, true);

        // nuvens da sorte girando ao contrario
        for (int k = 0; k < 3; k++) {
            double a = -t * 0.18 + k * Math.PI * 2 / 3;
            float rr = r + (cartao ? 0.5f : 1.5f);
            float y = (cartao ? -4.5f : 15f) + (cartao ? 1.5f : 5f) * k + 0.7f * sen(t * 0.9 + k);
            float[] mn = mul(T(rr * sen(a), y, rr * cos(a)), RY(graus(a) + 90f), S(cartao ? 0.8f : 1f));
            d.parte(nuvem, mn);
        }
    }

    static float graus(double a) {
        return (float) Math.toDegrees(a);
    }

    @Override
    void desenhar(Destino d, float t) {
        tudo(d, t, false);
    }

    @Override
    void cartao(Destino d, float t) {
        tudo(d, t, true);
    }
}
