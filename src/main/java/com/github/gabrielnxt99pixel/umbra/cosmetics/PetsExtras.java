package com.github.gabrielnxt99pixel.umbra.cosmetics;

import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Destino;
import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Parte;
import com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.Pet;

import java.util.Map;

import static com.github.gabrielnxt99pixel.umbra.cosmetics.PetsUmbra.*;

/**
 * Pets novos (mitologicos, criados e animais especiais). Mesmo sistema do PetsUmbra:
 * cada pet e feito de blocos lisos (estilo Blockbench, podem se cruzar) e desenhado no mundo, no cartao e no menu.
 * Espaco P: pes do jogador y=0, cabeca em cima y=32, frente +z, lado direito do jogador -x.
 * Cada pet tem o seu movimento de sempre e uma "acao" propria que acontece de tempos em tempos.
 */
final class PetsExtras {

    private PetsExtras() {}

    /** id -> nome. ids curtos: o servidor aceita no maximo 24 letras no valor inteiro (id_cor_sTAM) */
    static final String[][] LISTA = {
            {"fenixgelo", "Fênix de Gelo"}, {"kitsune", "Kitsune"}, {"grifo", "Grifo"}, {"hidra", "Hidra"},
            {"pegaso", "Pégaso"}, {"kraken", "Kraken"}, {"anubis", "Anúbis"}, {"cerbero", "Cérbero"},
            {"leviata", "Leviatã"}, {"lobo", "Lobo Espectral"}, {"aguaviva", "Água-viva Cósmica"},
            {"golem", "Golem de Cristal"}, {"coruja", "Coruja do Eclipse"}, {"escorpiao", "Escorpião de Lava"},
            {"baleia", "Baleia do Céu"}, {"morcego", "Morcego Vampiro"}, {"gatoastral", "Gato Astral"},
            {"raio", "Serpente de Raio"}, {"tartaruga", "Tartaruga-ilha"}, {"abelha", "Abelha Rainha"},
            {"leaofogo", "Leão de Fogo"}, {"tubarao", "Tubarão-fantasma"}, {"pinguim", "Pinguim Samurai"},
            {"polvo", "Polvo Pirata"}};

    static void registrar(Map<String, Pet> m) {
        m.put("fenixgelo", new FenixGelo());
        m.put("kitsune", new Kitsune());
        m.put("grifo", new Grifo());
        m.put("hidra", new Hidra());
        m.put("pegaso", new Pegaso());
        m.put("kraken", new Kraken());
        m.put("anubis", new Anubis());
        m.put("cerbero", new Cerbero());
        m.put("leviata", new Leviata());
        m.put("lobo", new Lobo());
        m.put("aguaviva", new AguaViva());
        m.put("golem", new Golem());
        m.put("coruja", new Coruja());
        m.put("escorpiao", new Escorpiao());
        m.put("baleia", new Baleia());
        m.put("morcego", new Morcego());
        m.put("gatoastral", new GatoAstral());
        m.put("raio", new Raio());
        m.put("tartaruga", new Tartaruga());
        m.put("abelha", new Abelha());
        m.put("leaofogo", new LeaoFogo());
        m.put("tubarao", new Tubarao());
        m.put("pinguim", new Pinguim());
        m.put("polvo", new Polvo());
    }

    // =====================================================================
    // ajudantes de modelo
    // =====================================================================

    static final int LUZ = 0xFFFFFF | BRILHO;

    /** bloco liso centrado em (x,y,z) com tamanho (w,h,d) */
    static void bx(Parte p, float x, float y, float z, float w, float h, float d, int c) {
        p.bloco(I(), x - w / 2f, y - h / 2f, z - d / 2f, x + w / 2f, y + h / 2f, z + d / 2f, c);
    }

    /** bloco liso centrado na origem da matriz m */
    static void bxm(Parte p, float[] m, float w, float h, float d, int c) {
        p.bloco(m, -w / 2f, -h / 2f, -d / 2f, w / 2f, h / 2f, d / 2f, c);
    }

    /** bloco arredondado: tres caixas cruzadas deixam todas as quinas chanfradas (c = chanfro) */
    static void rb(Parte p, float x, float y, float z, float w, float h, float d, int cor, float c) {
        rbm(p, T(x, y, z), w, h, d, cor, c);
    }

    static void rbm(Parte p, float[] m, float w, float h, float d, int cor, float c) {
        c = Math.min(c, Math.min(w, Math.min(h, d)) * 0.3f);
        float a = w / 2f, b = h / 2f, e = d / 2f;
        p.bloco(m, -a, -b + c, -e + c, a, b - c, e - c, cor);
        p.bloco(m, -a + c, -b, -e + c, a - c, b, e - c, cor);
        p.bloco(m, -a + c, -b + c, -e, a - c, b - c, e, cor);
    }

    /** chanfro so nas quinas que correm ao longo de z (bom para corpos compridos feitos em fatias) */
    static void rbz(Parte p, float x, float y, float z, float w, float h, float d, int cor, float c) {
        c = Math.min(c, Math.min(w, h) * 0.3f);
        p.bloco(I(), x - w / 2f, y - h / 2f + c, z - d / 2f, x + w / 2f, y + h / 2f - c, z + d / 2f, cor);
        p.bloco(I(), x - w / 2f + c, y - h / 2f, z - d / 2f, x + w / 2f - c, y + h / 2f, z + d / 2f, cor);
    }

    /** chanfro so nas quinas em pe (corpos sentados/em pe feitos em camadas) */
    static void rby(Parte p, float x, float y, float z, float w, float h, float d, int cor, float c) {
        c = Math.min(c, Math.min(w, d) * 0.3f);
        p.bloco(I(), x - w / 2f, y - h / 2f, z - d / 2f + c, x + w / 2f, y + h / 2f, z + d / 2f - c, cor);
        p.bloco(I(), x - w / 2f + c, y - h / 2f, z - d / 2f, x + w / 2f - c, y + h / 2f, z + d / 2f, cor);
    }

    /** corpo comprido ao longo de z: fatias de z0 a z1 com largura/altura/subida de cada fatia (de tras pra frente) */
    static void fuso(Parte p, float x, float y, float z0, float z1, float[] larg, float[] alt, float[] sobe, int cor, float c) {
        int n = larg.length;
        float passo = (z1 - z0) / n;
        for (int i = 0; i < n; i++)
            rbz(p, x, y + (sobe == null ? 0 : sobe[i]), z0 + passo * (i + 0.5f), larg[i], alt[i], passo + 0.04f, cor, c);
    }

    /** corpo em pe: camadas de y0 a y1 com largura/profundidade/avanco de cada camada (de baixo pra cima) */
    static void pilha(Parte p, float x, float z, float y0, float y1, float[] larg, float[] prof, float[] frente, int cor, float c) {
        int n = larg.length;
        float passo = (y1 - y0) / n;
        for (int i = 0; i < n; i++)
            rby(p, x, y0 + passo * (i + 0.5f), z + (frente == null ? 0 : frente[i]), larg[i], passo + 0.04f, prof[i], cor, c);
    }

    static float[] M(float x, float y, float z, float ry, float rx, float rz) {
        return mul(T(x, y, z), RY(ry), RX(rx), RZ(rz));
    }

    /** olho olhando para a frente (+z): iris, pupila (pw x ph) e um pontinho de luz */
    static void olhoZ(Parte p, float x, float y, float z, float w, float h, int iris, int pupila, float pw, float ph) {
        bx(p, x, y, z, w, h, 0.18f, iris);
        if (pupila >= 0) bx(p, x, y - h * 0.06f, z + 0.12f, pw, ph, 0.1f, pupila);
        float s = Math.min(w, h) * 0.3f;
        bx(p, x - w * 0.22f, y + h * 0.22f, z + 0.2f, s, s, 0.06f, LUZ);
    }

    /** olho no lado da cabeca (lado -1 = lado direito do pet, olhando para -x) */
    static void olhoX(Parte p, int lado, float x, float y, float z, float w, float h, int iris, int pupila, float pw, float ph) {
        bx(p, x, y, z, 0.18f, h, w, iris);
        if (pupila >= 0) bx(p, x + lado * 0.12f, y - h * 0.06f, z + w * 0.08f, 0.1f, ph, pw, pupila);
        float s = Math.min(w, h) * 0.3f;
        bx(p, x + lado * 0.2f, y + h * 0.22f, z + w * 0.22f, 0.06f, s, s, LUZ);
    }

    /** garrinhas: n unhas na frente de um pe centrado em (x,y,z) */
    static void unhas(Parte p, float x, float y, float z, float largura, int n, float tam, int cor) {
        for (int i = 0; i < n; i++) {
            float ux = x - largura / 2f + largura * (i + 0.5f) / n;
            p.seg(new float[]{ux, y, z}, new float[]{ux, y - tam * 0.35f, z + tam}, Math.max(0.22f, largura / n * 0.55f), cor);
        }
    }

    static float fr(double v) {
        return (float) (v - Math.floor(v));
    }

    /** numero "sorteado" fixo de 0 a 1 */
    static float rnd(int i, int s) {
        return Math.abs(hash(i, s, 7, 3) % 1000) / 1000f;
    }

    static float lim(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    static float suave(float u) {
        u = lim(u);
        return u * u * (3f - 2f * u);
    }

    /** 0 -> 1 -> 0 */
    static float sino(float u) {
        return u <= 0f || u >= 1f ? 0f : sen(u * Math.PI);
    }

    /** acao que acontece a cada 'cada' segundos e dura 'dura': progresso 0..1, ou -1 fora dela */
    static float acao(float t, float cada, float dura, float atraso) {
        float f = fr((t + atraso) / cada) * cada;
        return f < dura ? f / dura : -1f;
    }

    /** dentro de uma acao: sobe suave, segura, desce suave */
    static float plato(float u, float sobe, float desce) {
        if (u < 0f) return 0f;
        if (u < sobe) return suave(u / sobe);
        if (u > 1f - desce) return suave((1f - u) / desce);
        return 1f;
    }

    /** piscar de olho: true durante uma piscada rapida */
    static boolean piscando(float t, float semente) {
        return acao(t, 3.1f + semente, 0.14f, semente * 1.7f) >= 0f;
    }

    /** gomo padrao: cubo arredondado de -1 a 1 (esticado pela corrente) */
    static Parte gomo(int cor, int barriga) {
        Parte g = new Parte(0, 0, 0);
        rb(g, 0, 0, 0, 2, 2, 2, cor, 0.35f);
        if (barriga >= 0) bx(g, 0, -0.92f, 0, 1.4f, 0.3f, 2.02f, barriga);
        return g;
    }

    /** desenha o gomo ligando os pontos (tentaculo, pescoco, cauda); raio vai de r0 a r1 */
    static void corrente(Destino d, float[] raiz, Parte g, float[][] p, float r0, float r1) {
        int n = p.length;
        for (int i = 0; i < n - 1; i++) {
            float[] a = p[i], b = p[i + 1];
            float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
            float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len < 0.001f) continue;
            float yaw = (float) Math.toDegrees(Math.atan2(dx, dz));
            float pitch = (float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)));
            float r = r0 + (r1 - r0) * (i / (float) Math.max(1, n - 2));
            d.parte(g, mul(raiz, T((a[0] + b[0]) / 2f, (a[1] + b[1]) / 2f, (a[2] + b[2]) / 2f), RY(yaw), RX(pitch),
                    S3(r, r, len * 0.5f * 1.18f)));
        }
    }

    /** matriz na ponta b, olhando de a para b */
    static float[] olhando(float[] a, float[] b) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        float yaw = (float) Math.toDegrees(Math.atan2(dx, dz));
        float pitch = (float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)));
        return mul(T(b[0], b[1], b[2]), RY(yaw), RX(pitch));
    }

    /** brilhinho/particula: cubo de lado 2s */
    static void ponto(Destino d, float[] m, float x, float y, float z, float s, int cor, float a, boolean brilho) {
        if (a <= 0.01f || s <= 0.01f) return;
        d.caixa(m, x - s, y - s, z - s, x + s, y + s, z + s, cor, Math.min(1f, a), brilho);
    }

    /** linha brilhante solta (tentaculos de luz, raios, rastros) */
    static void fio(Destino d, float[] m, float[] a, float[] b, float grossura, int cor, float alfa) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.001f || alfa <= 0.01f) return;
        float yaw = (float) Math.toDegrees(Math.atan2(dx, dz));
        float pitch = (float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)));
        float e = grossura / 2f;
        d.caixa(mul(m, T(a[0], a[1], a[2]), RY(yaw), RX(pitch)), -e, -e, -e * 0.5f, e, e, len + e * 0.5f, cor, Math.min(1f, alfa), true);
    }

    /** anel de particulas (onda de choque, uivo, rugido): raio r no plano xz da matriz */
    static void anel(Destino d, float[] m, float r, float y, int n, float s, int cor, float a) {
        for (int i = 0; i < n; i++) {
            double ang = i * Math.PI * 2 / n;
            ponto(d, m, r * sen(ang), y, r * cos(ang), s, cor, a, true);
        }
    }

    // ---------------------------------------------------------------- asas e pernas articuladas

    /**
     * Asa de penas com pulso: [0] = braco (pivo no ombro), [1] = mao (pivo no pulso, desenhada presa ao braco).
     * lado -1 = asa direita (vai para -x). vao = comprimento total, fundo = tamanho das penas para tras.
     */
    static Parte[] asaPenas(int lado, float ox, float oy, float oz, float vao, float fundo, int cor1, int cor2, int coberta, int ponta) {
        float l = lado, px = ox + vao * 0.42f;
        Parte a = new Parte(l * ox, oy, oz), b = new Parte(l * px, oy + 0.6f, oz);
        // braco: osso da frente, penas secundarias (para tras) e penas cobertas por cima
        a.seg(new float[]{l * ox, oy, oz}, new float[]{l * px, oy + 0.6f, oz}, 1.4f, coberta);
        for (int i = 0; i < 4; i++) {
            float x = ox + (px - ox) * (i + 0.6f) / 4.2f;
            a.seg(new float[]{l * x, oy + 0.1f, oz - 0.3f}, new float[]{l * (x + 0.5f), oy - 0.5f, oz - fundo * (0.85f - i * 0.04f)},
                    1.35f, i % 2 == 0 ? cor1 : cor2);
        }
        for (int i = 0; i < 3; i++) {
            float x = ox + (px - ox) * (i + 0.5f) / 3f;
            rbm(a, M(l * x, oy + 0.45f, oz - fundo * 0.22f, 0, 0, 0), (px - ox) / 3f + 0.3f, 0.7f, fundo * 0.42f, i % 2 == 0 ? coberta : cor2, 0.2f);
        }
        // mao: penas primarias em leque, mais compridas, com a ponta colorida
        b.seg(new float[]{l * px, oy + 0.6f, oz}, new float[]{l * (ox + vao * 0.75f), oy + 1.0f, oz - 0.3f}, 1.0f, coberta);
        for (int i = 0; i < 5; i++) {
            float ang = (float) Math.toRadians(8 + i * 17);
            float comp = fundo * (1.35f - i * 0.1f) + vao * 0.25f;
            float[] base = {l * (px + 0.5f + i * 0.5f), oy + 0.5f, oz - 0.4f - i * 0.25f};
            float[] fim = {base[0] + l * comp * (float) Math.cos(ang), oy + 0.2f - i * 0.25f, base[2] - comp * (float) Math.sin(ang)};
            b.seg(base, fim, 1.25f - i * 0.05f, i % 2 == 0 ? cor1 : cor2);
            if (ponta >= 0) {
                float dx = fim[0] - base[0], dz = fim[2] - base[2], k = 2.0f / (float) Math.sqrt(dx * dx + dz * dz);
                b.seg(fim, new float[]{fim[0] + dx * k, fim[1] - 0.1f, fim[2] + dz * k}, 1.0f, ponta);
            }
        }
        return new Parte[]{a, b};
    }

    /** desenha a asa articulada: bate = subida do braco, dobra = quanto a mao fecha, atraso = mao atrasada */
    static void asaDesenha(Destino d, float[] raiz, Parte[] asa, int lado, float bate, float maoBate, float dobra) {
        float[] a = mul(raiz, giro(asa[0], 0, 0, -lado * bate));
        d.parte(asa[0], a);
        d.parte(asa[1], mul(a, giro(asa[1], 0, lado * dobra, -lado * maoBate)));
    }

    /**
     * Perna com joelho: [0] coxa (pivo no quadril), [1] canela + pe (pivo no joelho).
     * joelhoTras = joelho dobra para tras (patas de tras de cavalo/cachorro).
     */
    static Parte[] perna(float x, float yq, float z, float coxa, float canela, float g1, float g2, int cor1, int cor2,
                         int corPe, float peW, float peH, float peL, boolean joelhoTras) {
        float zj = z + (joelhoTras ? -0.5f : 0.4f);
        float yj = yq - coxa, yt = yj - canela;
        Parte a = new Parte(x, yq, z), b = new Parte(x, yj, zj);
        a.seg(new float[]{x, yq + g1 * 0.3f, z}, new float[]{x, yj, zj}, g1, cor1);
        rb(a, x, yq - coxa * 0.2f, z, g1 * 1.25f, coxa * 0.55f, g1 * 1.3f, cor1, 0.3f);
        b.seg(new float[]{x, yj + g2 * 0.3f, zj}, new float[]{x, yt + peH * 0.5f, z}, g2, cor2);
        rb(b, x, yt + peH / 2f, z + peL * 0.2f, peW, peH, peL, corPe, Math.min(peH, peW) * 0.3f);
        return new Parte[]{a, b};
    }

    /** desenha a perna: quadril (graus para frente) e joelho (graus dobrando) */
    static void pernaDesenha(Destino d, float[] raiz, Parte[] p, float quadril, float joelho) {
        float[] a = mul(raiz, giro(p[0], -quadril, 0, 0));
        d.parte(p[0], a);
        d.parte(p[1], mul(a, giro(p[1], joelho, 0, 0)));
    }

    /** passo de caminhada: angulo do quadril e do joelho para a fase f (radianos) */
    static float quadril(float f, float amp) {
        return amp * sen(f);
    }

    static float joelho(float f, float amp) {
        return amp * Math.max(0f, sen(f + Math.PI / 2));
    }

    // =====================================================================
    // bases
    // =====================================================================

    /** pet que voa do lado do jogador */
    abstract static class Bicho extends Pet {
        float E = 0.5f, lx = -16f, ly = 24f, lz = -2f, giroCartao = -28f, viraPraDentro = 10f;

        abstract void tudo(Destino d, float[] raiz, float t);

        float[] lugar(float t) {
            return mul(T(lx, ly + 1.3f * sen(t * 1.7), lz), RY(viraPraDentro + 8f * sen(t * 0.45)), S(E));
        }

        @Override
        void desenhar(Destino d, float t) {
            tudo(d, lugar(t), t);
        }

        @Override
        void cartao(Destino d, float t) {
            tudo(d, RY(giroCartao), t);
        }
    }

    /** pet que anda no chao do lado do jogador (modelo com os pes em y=0) */
    abstract static class Andador extends Bicho {
        Andador() {
            lx = -15f;
            lz = 1f;
            viraPraDentro = 0f;
        }

        @Override
        float[] lugar(float t) {
            return mul(T(lx, 0, lz), RY(viraPraDentro), S(E));
        }

        @Override
        boolean noChao() {
            return true;
        }
    }

    /** pet que voa em volta do jogador */
    abstract static class Voador extends Bicho {
        float raio = 16f, altura = 26f, periodo = 9f, onda = 2.5f, inclina = -16f;

        @Override
        float[] lugar(float t) {
            double a = t * Math.PI * 2 / periodo;
            float y = altura + onda * sen(a * 2);
            float sobe = (float) Math.toDegrees(Math.atan2(onda * 2 * cos(a * 2), raio));
            return mul(T(raio * sen(a), y, raio * cos(a)), RY((float) Math.toDegrees(a) + 90f), RX(-sobe), RZ(inclina), S(E));
        }
    }

    /** serpente comprida que nada/voa em volta do jogador (gomos seguindo o caminho) */
    abstract static class Serpente extends Pet {
        int N = 24;
        float E = 0.42f, raio = 15f, altura = 18f, periodo = 8f, sobeDesce = 4f, passo = 1.5f;
        Parte gomo, cabeca, mandibula, cauda;

        float[] caminho(double s, boolean cartao) {
            double th = s * (Math.PI * 2 / periodo);
            float r = cartao ? raio * 0.6f : raio;
            return new float[]{r * sen(th), (cartao ? 0f : altura) + sobeDesce * (cartao ? 0.6f : 1f) * sen(th * 2 + 0.5),
                    r * cos(th)};
        }

        /** grossura do gomo i (0 = pescoco) */
        float grossura(int i) {
            float u = i / (float) (N - 1);
            return E * (1.2f - 0.85f * u * u) * (i < 2 ? 0.9f : 1f);
        }

        /** giro do corpo em volta do proprio eixo no gomo i */
        float rolagem(int i, float t) {
            return -18f;
        }

        /** detalhes por gomo (barbatanas, pintas): m = matriz do gomo sem a escala, g = grossura */
        void gomoExtra(Destino d, float[] m, int i, float g, float t) {
        }

        void extras(Destino d, float[] raiz, float[][] p, float t, boolean cartao) {
        }

        float aberta(float t) {
            float a = sen(t * 1.3);
            return a > 0.6f ? (a - 0.6f) * 70f : 0f;
        }

        float[] cabecaGiro(float t) {
            return I();
        }

        /** tempo do caminho (pode acelerar e frear) */
        float tempo(float t) {
            return t;
        }

        void tudo(Destino d, float[] raiz, float t, boolean cartao) {
            float r = cartao ? raio * 0.6f : raio;
            float vel = r * (float) (Math.PI * 2 / periodo);
            float dt = passo / vel;
            float[][] p = new float[N][];
            float tt = tempo(t);
            for (int i = 0; i < N; i++) p[i] = caminho(tt - i * dt, cartao);
            for (int i = 0; i < N - 1; i++) {
                float[] a = p[i + 1], b = p[i];
                float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
                float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                float yaw = (float) Math.toDegrees(Math.atan2(dx, dz));
                float pitch = (float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)));
                float g = grossura(i);
                float[] m = mul(raiz, T((a[0] + b[0]) / 2f, (a[1] + b[1]) / 2f, (a[2] + b[2]) / 2f), RY(yaw), RX(pitch), RZ(rolagem(i, t)));
                d.parte(gomo, mul(m, S3(g, g, len * 0.5f * 1.2f)));
                gomoExtra(d, m, i, g, t);
            }
            float[] cab = mul(raiz, olhando(p[1], p[0]), RZ(rolagem(0, t)), cabecaGiro(t), S(E));
            d.parte(cabeca, cab);
            if (mandibula != null) d.parte(mandibula, mul(cab, giro(mandibula, aberta(t), 0, 0)));
            if (cauda != null) {
                float[] fim = mul(raiz, olhando(p[N - 2], p[N - 1]), RZ(rolagem(N - 1, t)), S(E));
                d.parte(cauda, mul(fim, RX(10f * sen(t * 4))));
            }
            extras(d, raiz, p, t, cartao);
        }

        @Override
        void desenhar(Destino d, float t) {
            tudo(d, I(), t, false);
        }

        @Override
        void cartao(Destino d, float t) {
            tudo(d, RY(-20f), t, true);
        }
    }

    // =====================================================================
    // MITOLOGICOS
    // =====================================================================

    /** Fenix de gelo: asas com pulso que batem e planam, cauda de fitas de cristal e o "grito de gelo" */
    static final class FenixGelo extends Bicho {
        Parte corpo, cabeca, bico, crista, gomoCauda, pontaCauda;
        Parte[] asaD, asaE;
        static final int CORPO = 0xA6D9F5, COSTAS = 0x84C2EC, PEITO = 0xE6F6FF, PEITO2 = 0xCDEBFB, CABECA = 0xBDE5FA;
        static final int BICO = 0x5E9FD6, BICO2 = 0x4A86C0, CRISTAL = 0xDDF4FF | BRILHO, CRISTAL2 = 0x9EE0FF | BRILHO;

        FenixGelo() { E = 0.62f; lx = -17f; ly = 26f; lz = -3f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            fuso(c, 0, 0, -4.5f, 4.5f, new float[]{4.2f, 5.4f, 6.0f, 5.8f, 5.0f}, new float[]{3.8f, 5.0f, 5.8f, 5.8f, 5.2f},
                    new float[]{0.6f, 0.2f, 0, 0, 0.3f}, CORPO, 0.8f);
            rb(c, 0, -0.4f, 2.6f, 4.8f, 5.0f, 3.0f, PEITO, 0.9f);
            rb(c, 0, 2.5f, -0.5f, 4.2f, 1.0f, 6.5f, COSTAS, 0.4f);
            for (int r = 0; r < 3; r++)
                for (int s = -1; s <= 1; s += 2)
                    c.bloco(M(s * (0.8f + r * 0.5f), 1.0f - r * 1.3f, 4.15f - r * 0.2f, 0, 0, s * 25), -0.6f, -0.45f, 0, 0.6f, 0.45f, 0.3f, PEITO2);
            rb(c, 0, 2.6f, 3.8f, 3.6f, 3.6f, 3.0f, CABECA, 0.8f);
            rb(c, 0, 0.6f, -5.2f, 3.4f, 1.2f, 2.4f, 0xC4E8FB, 0.4f);
            for (int l = -1; l <= 1; l += 2) {
                c.seg(new float[]{l * 1.4f, -2.6f, 0.6f}, new float[]{l * 1.5f, -4.6f, 1.8f}, 0.8f, 0x7FA6C8);
                unhas(c, l * 1.5f, -4.8f, 2.0f, 1.3f, 3, 0.9f, 0x5C7FA0);
            }
            Parte h = cabeca = new Parte(0, 3.6f, 4.4f);
            rb(h, 0, 4.9f, 5.6f, 4.6f, 4.4f, 4.6f, CABECA, 1.0f);
            for (int l = -1; l <= 1; l += 2) {
                rb(h, l * 1.9f, 4.2f, 6.6f, 1.0f, 1.6f, 2.0f, PEITO, 0.3f);
                olhoX(h, l, l * 2.32f, 5.3f, 6.4f, 1.3f, 1.3f, 0x2C6BFF | BRILHO, 0x0A1A40, 0.55f, 0.7f);
                h.seg(new float[]{l * 1.6f, 6.3f, 7.0f}, new float[]{l * 2.4f, 7.0f, 4.6f}, 0.5f, CRISTAL);
            }
            h.seg(new float[]{0, 4.7f, 7.6f}, new float[]{0, 4.1f, 10.2f}, 1.5f, BICO);
            h.seg(new float[]{0, 4.1f, 10.2f}, new float[]{0, 3.3f, 10.5f}, 0.8f, BICO2);
            Parte j = bico = new Parte(0, 3.9f, 7.6f);
            j.seg(new float[]{0, 3.7f, 7.8f}, new float[]{0, 3.5f, 9.6f}, 1.0f, BICO2);
            Parte k = crista = new Parte(0, 6.8f, 4.8f);
            k.seg(new float[]{0, 6.8f, 5.2f}, new float[]{0, 10.6f, 3.0f}, 1.1f, CRISTAL2);
            k.seg(new float[]{0, 10.6f, 3.0f}, new float[]{0, 12.4f, 0.8f}, 0.7f, CRISTAL);
            for (int l = -1; l <= 1; l += 2) {
                k.seg(new float[]{l * 1.0f, 6.6f, 4.6f}, new float[]{l * 2.2f, 9.6f, 2.0f}, 0.8f, CRISTAL2);
                k.seg(new float[]{l * 2.2f, 9.6f, 2.0f}, new float[]{l * 2.8f, 10.9f, 0.4f}, 0.5f, CRISTAL);
            }
            gomoCauda = gomo(0x8CCBF2, 0xC6ECFF);
            Parte pc = pontaCauda = new Parte(0, 0, 0);
            bxm(pc, M(0, 0, 0.9f, 0, 0, 45), 1.0f, 1.0f, 2.0f, CRISTAL);
            bxm(pc, M(0, 0, 2.2f, 0, 0, 45), 0.55f, 0.55f, 1.2f, LUZ);
            asaD = asaPenas(-1, 2.6f, 2.2f, 1.4f, 12.5f, 6.5f, 0xA8DCF8, 0x86C6EE, 0xC4E8FB, CRISTAL);
            asaE = asaPenas(1, 2.6f, 2.2f, 1.4f, 12.5f, 6.5f, 0xA8DCF8, 0x86C6EE, 0xC4E8FB, CRISTAL);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float f = t * 5.2f;
            float plana = plato(acao(t, 7f, 2.2f, 0f), 0.15f, 0.2f);
            float grito = acao(t, 9f, 1.8f, 4f), g = plato(grito, 0.2f, 0.3f);
            float bate = (12f + 34f * sen(f)) * (1f - plana) + 6f * plana + g * 20f;
            float mao = (10f + 30f * sen(f - 0.7f)) * (1f - plana) + 2f * plana + g * 10f;
            float dobra = 18f * Math.max(0f, -sen(f)) * (1f - plana);
            float[] r = mul(raiz, T(0, -0.5f * sen(f) * (1f - plana), 0), RX(-4f * plana + 3f * sen(t * 0.8)));
            d.parte(corpo, r);
            float[] h = mul(r, giro(cabeca, -25f * g + 4f * sen(t * 1.3), 18f * sen(t * 0.6) * (1f - g), 6f * sen(t * 0.9)));
            d.parte(cabeca, h);
            d.parte(bico, mul(h, giro(bico, 35f * g + (sen(t * 0.7) > 0.95f ? 12f : 0f), 0, 0)));
            d.parte(crista, mul(h, giro(crista, -8f * sen(t * 2.1) - 15f * g, 0, 4f * sen(t * 1.7))));
            asaDesenha(d, r, asaD, -1, bate, mao, dobra);
            asaDesenha(d, r, asaE, 1, bate, mao, dobra);
            for (int k = 0; k < 5; k++) {
                float[][] p = new float[6][];
                double ang = Math.toRadians(-34 + k * 17);
                float comp = k == 2 ? 16f : 13f - Math.abs(k - 2) * 0.6f;
                for (int i = 0; i < 6; i++) {
                    float u = i / 5f;
                    float onda = 1.2f * sen(t * 3 - i * 0.8f + k) * u, lado = 0.8f * sen(t * 2.2 - i * 0.7f + k * 1.3f) * u;
                    p[i] = new float[]{(float) Math.sin(ang) * comp * u + lado, 0.2f - u * 3.5f + onda, -4.6f - (float) Math.cos(ang) * comp * u};
                }
                corrente(d, r, gomoCauda, p, 0.6f, 0.28f);
                d.parte(pontaCauda, mul(r, olhando(p[4], p[5])));
            }
            for (int i = 0; i < 12; i++) {
                float q = fr(t * 0.35f + i / 12f);
                ponto(d, raiz, (rnd(i, 1) - 0.5f) * 30f, 3f - q * 18f, (rnd(i, 2) - 0.5f) * 10f, 0.3f, 0xFFFFFF, (1f - q) * 0.85f, true);
            }
            if (grito > 0.25f) {
                float u = (grito - 0.25f) / 0.75f;
                float[] boca = mul(h, T(0, 4.2f, 10f));
                for (int i = 0; i < 14; i++) {
                    double a = i * 2.39996, b = (rnd(i, 9) - 0.5f) * 2.2f;
                    float rr = 1f + u * 14f;
                    ponto(d, boca, rr * cos(a) * cos(b), rr * sen(b), rr * sen(a) * cos(b) * 0.6f + rr * 0.5f, 0.45f * (1f - u) + 0.1f, 0xCFF2FF, 1f - u, true);
                }
                anel(d, mul(r, T(0, 4f, 6f), RX(90)), 2f + u * 12f, 0, 18, 0.3f, 0xE6F8FF, (1f - u) * 0.8f);
            }
        }
    }

    /** Kitsune: 9 caudas que ondulam e abrem em leque, fogo de raposa girando, orelhas que mexem e pisca */
    static final class Kitsune extends Bicho {
        Parte corpo, cabeca, orelhaD, orelhaE, palpebras, sino, gomoCauda, pontaCauda;
        static final int BRANCO = 0xF7F5F2, CREME = 0xEDE6DA, SOMBRA = 0xE0D8CC, VERMELHO = 0xD8283C, ROSA = 0xF2A0B8, OURO = 0xE8C24A;
        static final int FOGO = 0x6FD0FF | BRILHO, FOGO2 = 0xD8F6FF | BRILHO, PRETO = 0x1A1A1A;

        Kitsune() { E = 0.72f; lx = -18f; ly = 19f; lz = -2f; giroCartao = -24f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            pilha(c, 0, 0, 0.8f, 8.2f, new float[]{5.4f, 5.6f, 5.4f, 5.0f, 4.4f}, new float[]{6.4f, 6.0f, 5.4f, 4.6f, 4.0f},
                    new float[]{-0.8f, -0.6f, -0.2f, 0.3f, 0.8f}, BRANCO, 0.9f);
            rb(c, 0, 5.2f, 2.6f, 4.4f, 4.6f, 1.6f, 0xFFFFFF, 0.6f);
            for (int k = -1; k <= 1; k++) c.seg(new float[]{k * 1.1f, 4.2f, 3.2f}, new float[]{k * 1.3f, 2.9f, 3.5f}, 1.0f, 0xFFFFFF);
            for (int l = -1; l <= 1; l += 2) {
                rb(c, l * 2.5f, 2.0f, -1.4f, 2.6f, 3.6f, 5.2f, CREME, 0.8f);
                rb(c, l * 2.4f, 0.4f, 0.9f, 1.8f, 0.8f, 2.4f, SOMBRA, 0.3f);
                rb(c, l * 1.5f, 2.6f, 2.6f, 1.5f, 4.6f, 1.5f, BRANCO, 0.4f);
                bx(c, l * 1.5f, 3.4f, 2.6f, 1.6f, 0.35f, 1.6f, VERMELHO);
                rb(c, l * 1.5f, 0.35f, 3.1f, 1.8f, 0.7f, 2.2f, SOMBRA, 0.3f);
            }
            rb(c, 0, 7.8f, 1.2f, 5.0f, 0.9f, 4.4f, VERMELHO, 0.3f);
            bx(c, 0, 7.8f, 1.2f, 5.1f, 0.25f, 4.5f, 0xFFFFFF);
            bx(c, -1.0f, 6.9f, 3.45f, 0.6f, 1.1f, 0.12f, 0xFFFFFF);
            bx(c, -0.7f, 6.1f, 3.45f, 0.6f, 0.9f, 0.12f, 0xFFFFFF);
            bx(c, 1.0f, 6.9f, 3.45f, 0.6f, 1.1f, 0.12f, 0xFFFFFF);
            bx(c, 0.7f, 6.1f, 3.45f, 0.6f, 0.9f, 0.12f, 0xFFFFFF);
            Parte s = sino = new Parte(0, 7.4f, 3.4f);
            rb(s, 0, 6.5f, 3.6f, 1.4f, 1.4f, 1.4f, OURO, 0.4f);
            bx(s, 0, 6.2f, 4.32f, 0.8f, 0.15f, 0.08f, 0x7A5A1A);
            Parte h = cabeca = new Parte(0, 9f, 2.2f);
            rb(h, 0, 10.4f, 2.4f, 5.6f, 4.6f, 4.8f, BRANCO, 1.0f);
            for (int l = -1; l <= 1; l += 2) {
                h.seg(new float[]{l * 2.6f, 9.4f, 2.8f}, new float[]{l * 3.9f, 8.6f, 2.4f}, 1.2f, BRANCO);
                h.seg(new float[]{l * 2.5f, 8.8f, 2.4f}, new float[]{l * 3.5f, 7.8f, 1.6f}, 0.9f, BRANCO);
                olhoZ(h, l * 1.45f, 10.7f, 4.85f, 1.3f, 0.75f, 0xFFC83A | BRILHO, PRETO, 0.25f, 0.7f);
                h.bloco(M(l * 2.35f, 11.2f, 4.82f, 0, 0, -l * 20), -0.8f, -0.15f, 0, 0.8f, 0.15f, 0.12f, VERMELHO);
                h.bloco(M(l * 0.8f, 8.25f, 7.55f, 0, 0, l * 25), -0.45f, -0.08f, 0, 0.45f, 0.08f, 0.1f, 0x8A2A2A);
            }
            rb(h, 0, 9.3f, 5.4f, 2.8f, 2.2f, 3.0f, BRANCO, 0.6f);
            rb(h, 0, 9.0f, 7.0f, 2.0f, 1.6f, 1.4f, CREME, 0.4f);
            rb(h, 0, 9.7f, 7.75f, 0.9f, 0.7f, 0.35f, PRETO, 0.15f);
            bx(h, 0, 12.0f, 4.82f, 0.45f, 1.3f, 0.12f, VERMELHO);
            bx(h, 0, 12.75f, 4.82f, 0.25f, 0.5f, 0.12f, VERMELHO);
            orelhaD = orelha(-1);
            orelhaE = orelha(1);
            Parte pp = palpebras = new Parte(0, 0, 0);
            for (int l = -1; l <= 1; l += 2) bx(pp, l * 1.45f, 10.72f, 4.98f, 1.45f, 0.9f, 0.16f, BRANCO);
            Parte g = gomoCauda = new Parte(0, 0, 0);
            rb(g, 0, 0, 0, 2, 2, 2, BRANCO, 0.45f);
            bx(g, 0, 0.95f, 0, 1.2f, 0.2f, 1.6f, CREME);
            Parte pc = pontaCauda = new Parte(0, 0, 0);
            rb(pc, 0, 0, 0.6f, 2.3f, 2.3f, 2.0f, 0xFFFFFF, 0.6f);
            rb(pc, 0, 0, 2.1f, 1.7f, 1.7f, 1.6f, FOGO, 0.45f);
            bx(pc, 0, 0, 3.2f, 0.9f, 0.9f, 1.2f, FOGO2);
        }

        private static Parte orelha(int l) {
            Parte o = new Parte(l * 2.0f, 12.2f, 2.0f);
            float[] e = M(l * 2.0f, 12.2f, 2.0f, 0, -6, -l * 10);
            rbm(o, mul(e, T(0, 1.6f, 0)), 2.2f, 3.4f, 1.0f, BRANCO, 0.3f);
            o.bloco(mul(e, T(0, 1.4f, 0.5f)), -0.6f, -1.2f, 0, 0.6f, 1.2f, 0.12f, ROSA);
            rbm(o, mul(e, T(0, 3.45f, 0)), 1.5f, 0.9f, 1.04f, VERMELHO, 0.2f);
            return o;
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float leque = plato(acao(t, 10f, 2.6f, 3f), 0.2f, 0.3f);
            d.parte(corpo, raiz);
            float[] h = mul(raiz, giro(cabeca, -10f * leque + 3f * sen(t * 1.1), 22f * sen(t * 0.4) * (1f - leque), 10f * sen(t * 0.7)));
            d.parte(cabeca, h);
            float od = sino(acao(t, 4.3f, 0.3f, 0f)), oe = sino(acao(t, 5.1f, 0.3f, 2.1f));
            d.parte(orelhaD, mul(h, giro(orelhaD, -15f * od, 0, -25f * od)));
            d.parte(orelhaE, mul(h, giro(orelhaE, -15f * oe, 0, 25f * oe)));
            if (piscando(t, 0.4f)) d.parte(palpebras, h);
            d.parte(sino, mul(raiz, giro(sino, 18f * sen(t * 2.3), 0, 14f * sen(t * 1.9))));
            for (int i = 0; i < 9; i++) {
                double th = Math.toRadians((-72 + i * 18) * (1f + 0.35f * leque));
                float sth = (float) Math.sin(th), cth = (float) Math.cos(th);
                float[][] p = new float[6][];
                for (int j = 0; j < 6; j++) {
                    float u = j / 5f;
                    float lx = 1.3f * sen(t * 2 - u * 3 + i) * u * (1f - leque * 0.6f);
                    float ly = 10.5f * u + 0.8f * sen(t * 1.6 - u * 3 + i) * u + leque * 2.5f * u;
                    float lz = -3.0f * u - 3.0f * u * u * (1f - leque * 0.5f);
                    p[j] = new float[]{lx * cth - ly * sth, 2.2f + lx * sth + ly * cth, -3.4f + lz};
                }
                corrente(d, raiz, gomoCauda, p, 1.35f, 1.05f);
                d.parte(pontaCauda, mul(raiz, olhando(p[4], p[5])));
                float[] q = p[5];
                for (int k = 0; k < 2; k++) {
                    float f = fr(t * 1.4f + i * 0.37f + k * 0.5f);
                    ponto(d, raiz, q[0] + sen(t * 6 + i + k) * 0.4f, q[1] + 1.6f + f * (3.2f + leque * 3f), q[2], (0.5f + leque * 0.3f) * (1f - f) + 0.12f,
                            0x8FDCFF, (1f - f) * 0.8f, true);
                }
            }
            for (int k = 0; k < 3; k++) {
                double a = t * 1.3 + k * Math.PI * 2 / 3;
                float rr = 9f + 4f * leque;
                float x = rr * sen(a), y = 6f + 2f * sen(t * 2 + k) + 3f * leque, z = rr * cos(a) * 0.7f - 1f;
                ponto(d, raiz, x, y, z, 0.42f, 0xFFFFFF, 1f, true);
                ponto(d, raiz, x, y + 0.2f, z, 0.85f + 0.3f * leque, 0x6FD0FF, 0.5f, true);
                for (int j = 0; j < 2; j++) {
                    float f = fr(t * 2.2f + j * 0.5f + k * 0.3f);
                    ponto(d, raiz, x, y + 0.8f + f * 2f, z, 0.45f * (1f - f), 0x9FE6FF, 0.7f * (1f - f), true);
                }
            }
        }
    }

    /** Grifo: bate as asas e plana, pernas de aguia e leao, e da um grasnado abrindo as asas */
    static final class Grifo extends Voador {
        Parte corpo, cabeca, bico, gomoRabo, tufo;
        Parte[] asaD, asaE, pFD, pFE, pTD, pTE;
        static final int LEAO = 0xC99A55, LEAO2 = 0xB0823F, BARRIGA = 0xE3C48E, BRANCO = 0xF4F1EA, BRANCO2 = 0xE2DACB;
        static final int BICO = 0xF2B33D, BICO2 = 0xD48E22, GARRA = 0x3A3A3A;

        Grifo() { E = 0.5f; raio = 17f; altura = 27f; periodo = 9f; giroCartao = -35f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            fuso(c, 0, 0, -6.5f, 5f, new float[]{3.6f, 4.8f, 5.6f, 6.0f, 6.2f, 6.0f}, new float[]{3.8f, 4.8f, 5.6f, 5.8f, 6.0f, 6.2f},
                    new float[]{0.4f, 0.2f, 0, 0, 0.2f, 0.6f}, LEAO, 0.9f);
            rb(c, 0, -2.6f, -0.5f, 4.2f, 1.0f, 9.0f, BARRIGA, 0.3f);
            rb(c, 0, 0.9f, 4.6f, 6.6f, 6.8f, 3.4f, BRANCO, 1.0f);
            for (int r = 0; r < 2; r++)
                for (int k = -1; k <= 1; k++) rb(c, k * 1.7f, 1.6f - r * 2.0f, 6.25f, 1.6f, 1.3f, 0.5f, BRANCO2, 0.2f);
            for (int l = -1; l <= 1; l += 2)
                for (int k = 0; k < 3; k++)
                    c.seg(new float[]{l * 3.0f, 2.4f - k * 1.4f, 3.4f}, new float[]{l * 3.2f, 1.6f - k * 1.4f, 2.0f}, 0.9f, BRANCO);
            Parte h = cabeca = new Parte(0, 3.4f, 6.4f);
            rb(h, 0, 4.6f, 8.4f, 4.8f, 4.8f, 4.6f, BRANCO, 1.0f);
            rb(h, 0, 3.2f, 6.8f, 5.4f, 4.0f, 2.8f, BRANCO2, 0.8f);
            for (int l = -1; l <= 1; l += 2) {
                h.bloco(M(l * 1.4f, 6.4f, 9.7f, 0, 0, -l * 12), -0.8f, -0.35f, -0.8f, 0.8f, 0.35f, 0.8f, BRANCO2);
                olhoX(h, l, l * 2.42f, 5.0f, 9.2f, 1.3f, 1.1f, 0xFFB000 | BRILHO, 0x1A1A1A, 0.6f, 0.6f);
                h.seg(new float[]{l * 1.6f, 6.6f, 7.4f}, new float[]{l * 2.2f, 8.4f, 6.0f}, 0.7f, BRANCO2);
            }
            rbm(h, M(0, 4.7f, 11.2f, 0, 12, 0), 1.9f, 1.7f, 2.6f, BICO, 0.35f);
            h.seg(new float[]{0, 4.4f, 12.4f}, new float[]{0, 3.3f, 12.9f}, 0.9f, BICO2);
            bx(h, 0, 5.3f, 10.15f, 2.0f, 0.8f, 0.4f, 0xE8C07A);
            Parte j = bico = new Parte(0, 3.8f, 10.2f);
            rbm(j, M(0, 3.5f, 11.4f, 0, 6, 0), 1.5f, 0.7f, 2.0f, BICO2, 0.2f);
            pFD = perna(-2.2f, -1.6f, 4.2f, 2.6f, 2.6f, 1.3f, 0.9f, BRANCO, BICO, BICO, 1.6f, 0.6f, 2.2f, false);
            pFE = perna(2.2f, -1.6f, 4.2f, 2.6f, 2.6f, 1.3f, 0.9f, BRANCO, BICO, BICO, 1.6f, 0.6f, 2.2f, false);
            unhas(pFD[1], -2.2f, -6.5f, 5.3f, 1.4f, 3, 1.0f, GARRA);
            unhas(pFE[1], 2.2f, -6.5f, 5.3f, 1.4f, 3, 1.0f, GARRA);
            pTD = perna(-2.4f, -1.2f, -4.0f, 2.8f, 2.8f, 1.9f, 1.4f, LEAO, LEAO2, LEAO, 1.8f, 0.8f, 2.2f, true);
            pTE = perna(2.4f, -1.2f, -4.0f, 2.8f, 2.8f, 1.9f, 1.4f, LEAO, LEAO2, LEAO, 1.8f, 0.8f, 2.2f, true);
            gomoRabo = gomo(LEAO, -1);
            Parte tf = tufo = new Parte(0, 0, 0);
            rb(tf, 0, 0, 0.8f, 1.8f, 1.8f, 2.2f, 0x6E4A22, 0.5f);
            asaD = asaPenas(-1, 2.8f, 2.6f, 3.0f, 18f, 8f, 0x8A5A2E, 0x6E4520, 0xA87440, 0xF0E8DA);
            asaE = asaPenas(1, 2.8f, 2.6f, 3.0f, 18f, 8f, 0x8A5A2E, 0x6E4520, 0xA87440, 0xF0E8DA);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float ciclo = fr(t / 5f), gl = ciclo > 0.6f ? plato((ciclo - 0.6f) / 0.4f, 0.2f, 0.2f) : 0f;
            float grito = acao(t, 9f, 1.6f, 5f), g = plato(grito, 0.2f, 0.3f);
            float f = t * 4.4f;
            float bate = (10f + 34f * sen(f)) * (1f - gl) + 6f * gl, mao = (8f + 30f * sen(f - 0.7f)) * (1f - gl) + 2f * gl;
            float dobra = 20f * Math.max(0f, -sen(f)) * (1f - gl);
            bate = bate * (1f - g) + 42f * g;
            mao = mao * (1f - g) + 20f * g;
            float[] r = mul(raiz, T(0, -0.6f * sen(f) * (1f - gl), 0), RX(-8f * g));
            d.parte(corpo, r);
            float[] h = mul(r, giro(cabeca, -30f * g + 5f * sen(t * 1.2), 12f * sen(t * 0.5) * (1f - g), 0));
            d.parte(cabeca, h);
            d.parte(bico, mul(h, giro(bico, 32f * g, 0, 0)));
            asaDesenha(d, r, asaD, -1, bate, mao, dobra);
            asaDesenha(d, r, asaE, 1, bate, mao, dobra);
            pernaDesenha(d, r, pFD, -45f + 6f * sen(t * 2), 70f);
            pernaDesenha(d, r, pFE, -45f + 6f * sen(t * 2 + 1), 70f);
            pernaDesenha(d, r, pTD, -55f + 5f * sen(t * 2), -20f);
            pernaDesenha(d, r, pTE, -55f + 5f * sen(t * 2 + 1), -20f);
            float[][] p = new float[5][];
            for (int i = 0; i < 5; i++) {
                float u = i / 4f;
                p[i] = new float[]{1.2f * sen(t * 2.5 - u * 2) * u, 0.6f - u * 1.5f + 1.0f * sen(t * 1.8 - u * 2) * u, -6.6f - u * 7f};
            }
            corrente(d, r, gomoRabo, p, 0.55f, 0.45f);
            d.parte(tufo, mul(r, olhando(p[3], p[4])));
            if (grito > 0f)
                for (int i = 0; i < 6; i++) {
                    float q = fr(grito * 1.5f + i / 6f);
                    ponto(d, r, (rnd(i, 41) - 0.5f) * 30f, -q * 10f, (rnd(i, 42) - 0.5f) * 8f, 0.35f, i % 2 == 0 ? 0x8A5A2E : 0xF0E8DA, 1f - q, false);
                }
        }
    }

    /** Hidra: 3 cabecas com jeitos diferentes (curiosa, sibilando com a lingua, mordendo) que de vez em quando brigam */
    static final class Hidra extends Andador {
        Parte corpo, gomo, gomoRabo, cabeca, mandibula, lingua;
        Parte[][] pernas = new Parte[4][];
        static final int VERDE = 0x2F7A4A, VERDE2 = 0x245E3A, ESCAMA = 0x3A8C56, BARRIGA = 0xB9D98C, BARRIGA2 = 0xA5C878;
        static final int CHIFRE = 0xD9C25A, CHIFRE2 = 0xB89A3A, DENTE = 0xF4F0E0;

        Hidra() { E = 0.66f; lx = -16f; lz = -1f; viraPraDentro = 12f; giroCartao = -30f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            fuso(c, 0, 5.4f, -5.5f, 5.0f, new float[]{6.0f, 7.8f, 8.8f, 9.0f, 8.4f, 7.0f}, new float[]{4.6f, 5.8f, 6.6f, 6.8f, 6.4f, 5.6f},
                    null, VERDE, 1.2f);
            for (int i = 0; i < 5; i++)
                for (int s = -1; s <= 1; s += 2) rb(c, s * 1.9f, 8.6f, 3.2f - i * 1.9f, 1.8f, 0.5f, 1.5f, ESCAMA, 0.15f);
            for (int k = 0; k < 6; k++) {
                float[] m = M(0, 8.8f, 3.8f - k * 1.8f, 0, -25, 0);
                rbm(c, mul(m, T(0, 0.8f, 0)), 0.9f, 1.8f, 0.9f, CHIFRE, 0.2f);
                bxm(c, mul(m, T(0, 1.95f, 0)), 0.45f, 0.6f, 0.45f, CHIFRE2);
            }
            rb(c, 0, 2.5f, 0, 6.6f, 1.0f, 9.0f, BARRIGA, 0.3f);
            for (int k = 0; k < 6; k++) bx(c, 0, 2.0f, -3.6f + k * 1.5f, 5.8f, 0.12f, 0.25f, BARRIGA2);
            for (int k = -1; k <= 1; k++) rb(c, k * 2.6f, 7.4f, 4.4f, 2.6f, 2.6f, 2.6f, VERDE, 0.6f);
            float[][] onde = {{-3.4f, 3.0f}, {3.4f, 3.0f}, {-3.4f, -3.0f}, {3.4f, -3.0f}};
            for (int i = 0; i < 4; i++) {
                Parte[] p = pernas[i] = perna(onde[i][0], 4.2f, onde[i][1], 2.0f, 2.2f, 2.4f, 2.0f, VERDE2, VERDE2, VERDE2, 2.6f, 0.9f, 3.0f, false);
                unhas(p[1], onde[i][0], 0.4f, onde[i][1] + 1.6f, 2.2f, 3, 0.9f, DENTE);
            }
            Parte g = gomo = new Parte(0, 0, 0);
            rb(g, 0, 0, 0, 2, 2, 2, VERDE, 0.4f);
            bx(g, 0, -0.92f, 0, 1.4f, 0.3f, 2.02f, BARRIGA);
            bxm(g, M(0, 1.05f, 0, 0, -30, 0), 0.4f, 0.8f, 0.4f, CHIFRE);
            Parte gr = gomoRabo = new Parte(0, 0, 0);
            rb(gr, 0, 0, 0, 2, 2, 2, VERDE, 0.4f);
            bxm(gr, M(0, 1.1f, 0, 0, -35, 0), 0.5f, 1.0f, 0.5f, CHIFRE);
            Parte h = cabeca = new Parte(0, 0, 0);
            rb(h, 0, 0.7f, 1.4f, 3.4f, 2.6f, 4.0f, VERDE, 0.6f);
            rb(h, 0, 0.3f, 4.2f, 2.6f, 1.6f, 2.8f, VERDE, 0.4f);
            for (int l = -1; l <= 1; l += 2) {
                bx(h, l * 0.6f, 0.95f, 5.55f, 0.35f, 0.2f, 0.12f, 0x10301C);
                h.bloco(M(l * 1.2f, 1.9f, 2.6f, 0, 0, -l * 12), -0.7f, -0.3f, -1.1f, 0.7f, 0.3f, 1.1f, VERDE2);
                olhoX(h, l, l * 1.72f, 1.3f, 2.6f, 1.0f, 0.8f, 0xFFD43A | BRILHO, 0x1A1A0A, 0.25f, 0.75f);
                h.seg(new float[]{l * 1.0f, 2.0f, 0.6f}, new float[]{l * 1.6f, 3.2f, -1.2f}, 0.7f, CHIFRE);
                h.seg(new float[]{l * 1.6f, 3.2f, -1.2f}, new float[]{l * 1.5f, 3.4f, -2.6f}, 0.45f, CHIFRE2);
                h.bloco(M(l * 1.9f, 0.6f, 0.2f, l * 30, 0, 0), -0.12f, -1.1f, -1.0f, 0.12f, 1.1f, 1.0f, CHIFRE2);
                bx(h, l * 0.85f, -0.6f, 5.0f, 0.3f, 0.6f, 0.3f, DENTE);
                bx(h, l * 0.7f, -0.5f, 3.8f, 0.25f, 0.5f, 0.25f, DENTE);
            }
            Parte j = mandibula = new Parte(0, -0.4f, 0.6f);
            rb(j, 0, -0.95f, 3.2f, 2.3f, 0.8f, 4.6f, VERDE2, 0.25f);
            bx(j, 0, -1.3f, 3.0f, 1.6f, 0.15f, 4.0f, BARRIGA);
            for (int l = -1; l <= 1; l += 2) bx(j, l * 0.75f, -0.4f, 4.9f, 0.28f, 0.5f, 0.28f, DENTE);
            Parte lg = lingua = new Parte(0, -0.5f, 3.0f);
            lg.seg(new float[]{0, -0.55f, 2.6f}, new float[]{0, -0.6f, 6.0f}, 0.3f, 0xC8344A);
            for (int l = -1; l <= 1; l += 2) lg.seg(new float[]{0, -0.6f, 6.0f}, new float[]{l * 0.4f, -0.6f, 6.8f}, 0.2f, 0xC8344A);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float briga = acao(t, 8f, 2.2f, 2f), b = plato(briga, 0.2f, 0.25f);
            float f = t * 3.5f;
            float[] r = mul(raiz, T(0, 0.25f * Math.abs(sen(f)), 0), RZ(3f * sen(f)));
            d.parte(corpo, r);
            for (int i = 0; i < 4; i++) {
                float fase = f + (i == 0 || i == 3 ? 0f : (float) Math.PI);
                pernaDesenha(d, raiz, pernas[i], quadril(fase, 22f), joelho(fase, 30f));
            }
            float[][] rabo = new float[7][];
            for (int i = 0; i < 7; i++) {
                float u = i / 6f;
                rabo[i] = new float[]{2.4f * sen(t * 1.4 - u * 2.5) * u, 5.0f - u * 3.6f, -5.6f - u * 9f};
            }
            corrente(d, r, gomoRabo, rabo, 1.6f, 0.45f);
            for (int k = -1; k <= 1; k++) {
                float[][] p = new float[7][];
                float lunge = k == 1 ? sino(acao(t, 3.3f, 0.5f, 1f)) : 0f;
                for (int j = 0; j < 7; j++) {
                    float u = j / 6f;
                    float bx0 = k * 2.6f + k * u * 5f * (1f - 0.5f * b) + sen(t * 1.3 + k * 2.1 + u * 2) * 1.3f * u;
                    p[j] = new float[]{bx0, 6.8f + u * 11f + sen(t * 1.7 + k) * 0.8f * u - (k == 0 ? 0 : 1.2f) * u,
                            4.5f + u * (3f + lunge * 4f) + sen(u * 3.14f) * 1.5f + cos(t * 1.1 + k * 1.7) * 1.3f * u};
                }
                corrente(d, r, gomo, p, 1.55f, 1.05f);
                float yaw, pitch, boca;
                if (k == -1) {
                    yaw = 40f * sen(t * 0.6) * (1f - b) + 55f * b;
                    pitch = 6f + 10f * sen(t * 0.9);
                    boca = 30f * b * Math.abs(sen(t * 18));
                } else if (k == 1) {
                    yaw = 18f * (1f - b) - 55f * b;
                    pitch = 10f - 12f * lunge;
                    boca = Math.max(40f * lunge, 30f * b * Math.abs(sen(t * 18 + 1)));
                } else {
                    yaw = 10f * sen(t * 0.8);
                    pitch = 4f - 18f * b;
                    boca = 22f * Math.max(0f, sen(t * 1.9));
                }
                float[] h = mul(r, T(p[6][0], p[6][1], p[6][2]), RY(yaw), RX(pitch));
                d.parte(cabeca, h);
                d.parte(mandibula, mul(h, giro(mandibula, boca, 0, 0)));
                if (k == 0) {
                    float sai = sino(acao(t, 1.2f, 0.45f, 0f));
                    d.parte(lingua, mul(h, T(0, 0, -3f + 3.4f * sai), giro(lingua, boca * 0.5f, 0, 0)));
                }
            }
            if (b > 0.6f)
                for (int i = 0; i < 4; i++) {
                    float q = fr(t * 3 + i / 4f);
                    ponto(d, r, (rnd(i, 3) - 0.5f) * 2f, 18.5f + q * 2f, 9f + (rnd(i, 4) - 0.5f) * 2f, 0.3f, 0xFFE07A, 1f - q, true);
                }
        }
    }

    /** Pegaso: galopa no ar (joelhos dobrando), crina e cauda douradas ao vento, e empina abrindo as asas */
    static final class Pegaso extends Voador {
        Parte corpo, cabeca, gomoOuro;
        Parte[] asaD, asaE;
        Parte[][] pernas = new Parte[4][];
        static final int BRANCO = 0xF6F6FA, BRANCO2 = 0xE4E6EE, CINZA = 0xC8CAD6, OURO = 0xFFD45A | BRILHO, CASCO = 0xD9B040;

        Pegaso() { E = 0.5f; raio = 15f; altura = 25f; periodo = 8f; giroCartao = -35f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            fuso(c, 0, 0, -5.5f, 5.5f, new float[]{4.4f, 5.2f, 5.6f, 5.6f, 5.4f, 5.2f}, new float[]{4.8f, 5.6f, 5.8f, 5.8f, 6.0f, 6.2f},
                    new float[]{0.3f, 0, -0.1f, -0.1f, 0, 0.3f}, BRANCO, 1.0f);
            rb(c, 0, -0.2f, 5.4f, 4.8f, 5.6f, 2.2f, BRANCO, 0.9f);
            rbm(c, M(0, 2.8f, 6.2f, 0, 38, 0), 3.0f, 6.4f, 3.4f, BRANCO, 0.8f);
            Parte h = cabeca = new Parte(0, 6.0f, 7.8f);
            rb(h, 0, 7.6f, 8.4f, 2.8f, 2.8f, 3.0f, BRANCO, 0.7f);
            rbm(h, M(0, 6.8f, 10.3f, 0, 20, 0), 2.4f, 2.2f, 3.0f, BRANCO2, 0.6f);
            rb(h, 0, 6.3f, 11.6f, 2.2f, 1.8f, 0.8f, CINZA, 0.4f);
            for (int l = -1; l <= 1; l += 2) {
                bx(h, l * 0.6f, 6.6f, 12.02f, 0.4f, 0.4f, 0.1f, 0x6A6A7A);
                olhoX(h, l, l * 1.42f, 7.8f, 9.0f, 1.0f, 0.9f, 0x3A6BD8 | BRILHO, 0x0A1A40, 0.5f, 0.6f);
                bx(h, l * 1.5f, 8.35f, 9.0f, 0.1f, 0.14f, 1.1f, 0x3A3A4A);
                h.seg(new float[]{l * 0.8f, 8.9f, 7.6f}, new float[]{l * 1.0f, 10.4f, 7.4f}, 0.7f, BRANCO);
                bx(h, l * 0.85f, 9.6f, 7.85f, 0.3f, 0.9f, 0.1f, 0xF2C8D8);
            }
            bx(h, 0, 5.75f, 11.2f, 1.8f, 0.12f, 1.6f, 0x9A9AA8);
            rbm(h, M(0, 9.2f, 8.8f, 0, 30, 0), 1.2f, 0.8f, 2.0f, OURO, 0.2f);
            float[][] onde = {{-1.6f, 3.6f}, {1.6f, 3.6f}, {-1.6f, -3.8f}, {1.6f, -3.8f}};
            for (int i = 0; i < 4; i++) {
                boolean tras = i >= 2;
                Parte[] p = pernas[i] = perna(onde[i][0], -1.7f, onde[i][1], 3.0f, tras ? 3.2f : 3.0f, tras ? 1.8f : 1.4f, 1.0f, BRANCO, BRANCO2, CASCO, 1.3f, 0.9f, 1.5f, tras);
                float yt = -1.7f - 3.0f - (tras ? 3.2f : 3.0f);
                rb(p[1], onde[i][0], yt + 1.4f, onde[i][1], 1.5f, 1.0f, 1.5f, BRANCO2, 0.3f);
            }
            gomoOuro = gomo(OURO, -1);
            asaD = asaPenas(-1, 2.4f, 2.4f, 2.6f, 15f, 7f, BRANCO, BRANCO2, 0xFFFFFF, OURO);
            asaE = asaPenas(1, 2.4f, 2.4f, 2.6f, 15f, 7f, BRANCO, BRANCO2, 0xFFFFFF, OURO);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float emp = acao(t, 10f, 2.2f, 6f), e = plato(emp, 0.25f, 0.3f);
            float f = t * 6f;
            float[] r = mul(raiz, T(0, 0, -2f * e), RX(-35f * e + 4f * sen(f) * (1f - e)));
            d.parte(corpo, r);
            d.parte(cabeca, mul(r, giro(cabeca, -12f * e + 6f * sen(f + 1), 8f * sen(t * 0.7), 0)));
            for (int i = 0; i < 4; i++) {
                boolean frente = i < 2;
                float fase = f + (frente ? 0f : (float) Math.PI) + (i % 2) * 0.45f;
                float q = quadril(fase, 38f), j = joelho(fase, frente ? 70f : -55f);
                if (frente && e > 0f) { q = q * (1f - e) + (55f + 30f * sen(t * 14 + i)) * e; j = j * (1f - e) + 80f * e; }
                pernaDesenha(d, r, pernas[i], q, j);
            }
            float bate = (8f + 32f * sen(t * 3.6)) * (1f - e) + 40f * e, mao = (6f + 28f * sen(t * 3.6 - 0.7f)) * (1f - e) + 22f * e;
            asaDesenha(d, r, asaD, -1, bate, mao, 15f * Math.max(0f, -sen(t * 3.6)) * (1f - e));
            asaDesenha(d, r, asaE, 1, bate, mao, 15f * Math.max(0f, -sen(t * 3.6)) * (1f - e));
            for (int k = 0; k < 6; k++) {
                float[][] p = new float[4][];
                for (int j = 0; j < 4; j++) {
                    float u = j / 3f;
                    p[j] = new float[]{0.6f * sen(t * 6 - j - k) * u, 4.5f + k * 0.8f - u * 0.6f + 0.4f * sen(t * 5 - j * 0.8f - k) * u,
                            4.6f + k * 0.55f - u * 3.4f};
                }
                corrente(d, r, gomoOuro, p, 0.7f, 0.3f);
            }
            for (int k = -1; k <= 1; k++) {
                float[][] p = new float[5][];
                for (int j = 0; j < 5; j++) {
                    float u = j / 4f;
                    p[j] = new float[]{k * 0.6f * u + 0.8f * sen(t * 5 - u * 3 + k) * u, 1.6f - u * 3.5f + 0.7f * sen(t * 4 - u * 2.5f + k) * u, -5.6f - u * 7.5f};
                }
                corrente(d, r, gomoOuro, p, 0.75f, 0.3f);
            }
            int nb = e > 0.5f ? 12 : 5;
            for (int i = 0; i < nb; i++) {
                float q = fr(t * 0.9f + i / (float) nb);
                float sp = e > 0.5f ? 10f : 4f;
                ponto(d, r, (rnd(i, 4) - 0.5f) * sp, -1f + (rnd(i, 5) - 0.5f) * sp, -11f - q * 9f + e * 8f, 0.35f, 0xFFE28A, (1f - q) * 0.9f, true);
            }
        }
    }

    /** Kraken: nada pulsando (o manto encolhe e os tentaculos varrem), acena com um tentaculo e solta tinta */
    static final class Kraken extends Bicho {
        Parte corpo, palpebras, sifao, gomo, clava;
        static final int ROXO = 0x6E3AA8, ROXO2 = 0x8B52C9, ESCURO = 0x4E2680, CLARO = 0xC9A2F0, PINTA = 0x9C63DA;

        Kraken() { E = 0.7f; lx = -18f; ly = 21f; lz = -2f; giroCartao = -20f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            pilha(c, 0, 0, 2.8f, 11.2f, new float[]{8.0f, 8.4f, 8.0f, 7.0f, 5.4f}, new float[]{8.0f, 8.4f, 8.2f, 7.4f, 5.8f},
                    new float[]{0.3f, 0f, -0.5f, -1.0f, -1.5f}, ROXO, 1.4f);
            rb(c, 0, 2.2f, 0.3f, 8.6f, 1.4f, 8.6f, ESCURO, 0.6f);
            for (int l = -1; l <= 1; l += 2) {
                olhoZ(c, l * 2.1f, 5.2f, 4.28f, 2.4f, 2.2f, 0xFFD23A | BRILHO, 0x120A18, 1.9f, 0.55f);
                c.bloco(M(l * 2.1f, 6.7f, 3.95f, 0, 0, -l * 10), -1.4f, -0.3f, -0.4f, 1.4f, 0.3f, 0.4f, ESCURO);
            }
            float[][] pintas = {{-1.8f, 8.6f, 2.75f, 1.3f}, {1.6f, 10.2f, 1.45f, 1.0f}, {0.4f, 7.0f, 3.65f, 0.8f}, {-0.6f, 10.8f, 1.45f, 0.9f}};
            for (float[] q : pintas) bx(c, q[0], q[1], q[2], q[3], q[3], 0.12f, PINTA);
            bx(c, 4.05f, 7.0f, -0.5f, 0.12f, 1.2f, 1.2f, PINTA);
            bx(c, -3.55f, 8.8f, -1.2f, 0.12f, 1.0f, 1.0f, PINTA);
            bx(c, 2.75f, 10.2f, -1.6f, 0.12f, 0.9f, 0.9f, PINTA);
            for (int i = 0; i < 8; i++) bx(c, (rnd(i, 5) - 0.5f) * 5f, 8.0f + rnd(i, 6) * 1.4f, 2.75f, 0.3f, 0.3f, 0.1f, CLARO);
            Parte pp = palpebras = new Parte(0, 0, 0);
            for (int l = -1; l <= 1; l += 2) bx(pp, l * 2.1f, 5.25f, 4.42f, 2.5f, 2.3f, 0.16f, ROXO2);
            Parte s = sifao = new Parte(3.6f, 4.8f, -0.8f);
            s.seg(new float[]{3.4f, 4.8f, -0.6f}, new float[]{4.8f, 4.2f, -1.8f}, 1.1f, ESCURO);
            bxm(s, M(4.9f, 4.15f, -1.9f, 50, 0, 0), 1.3f, 1.3f, 0.4f, ROXO2);
            Parte g = gomo = new Parte(0, 0, 0);
            rb(g, 0, 0, 0, 2, 2, 2, ROXO, 0.4f);
            for (int l = -1; l <= 1; l += 2) bx(g, l * 0.45f, -0.92f, 0, 0.6f, 0.3f, 0.7f, CLARO);
            Parte cl = clava = new Parte(0, 0, 0);
            rb(cl, 0, 0, 0.8f, 1.8f, 1.4f, 2.6f, ROXO2, 0.4f);
            bx(cl, 0, -0.65f, 0.8f, 1.2f, 0.2f, 2.2f, CLARO);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float pulso = Math.max(0f, sen(t * Math.PI * 2 / 2.4));
            float tinta = acao(t, 9f, 1.6f, 3f), jato = sino(tinta);
            float aceno = plato(acao(t, 7f, 2.2f, 1f), 0.2f, 0.25f);
            float[] r = mul(raiz, T(0, 1.0f * pulso + 3f * jato, 0));
            d.parte(corpo, mul(r, S3(1f - 0.06f * pulso, 1f + 0.05f * pulso, 1f - 0.06f * pulso)));
            if (piscando(t, 1.2f)) d.parte(palpebras, r);
            d.parte(sifao, mul(r, giro(sifao, 0, 0, 0), T(0.3f * pulso, 0, 0)));
            for (int k = 0; k < 10; k++) {
                boolean longo = k >= 8;
                int n = longo ? 10 : 8;
                float[][] p = new float[n][];
                double ang = longo ? Math.toRadians(k == 8 ? -25 : 25) : Math.toRadians(k * 45 + 22.5);
                for (int j = 0; j < n; j++) {
                    float u = j / (float) (n - 1);
                    double th = ang + Math.toRadians(18 * sen(t * 1.8 + k + u * 3) * u);
                    float rr = (2.6f + u * (longo ? 9f : 6.5f)) * (1f - 0.35f * pulso * u);
                    float y = 2.6f - u * (7f + 2f * pulso) + 2.2f * sen(t * 2.2 + k * 0.9 - u * 4) * u + u * u * u * 3.5f * (0.5f + 0.5f * sen(t + k));
                    if (longo) y += u * 3f;
                    if (k == 1 && aceno > 0f) {
                        y += aceno * (u * 12f + 2f * sen(t * 9 - u * 3) * u);
                        rr *= 1f - 0.4f * aceno * u;
                    }
                    p[j] = new float[]{rr * (float) Math.sin(th), y, rr * (float) Math.cos(th)};
                }
                corrente(d, r, gomo, p, longo ? 0.95f : 1.25f, longo ? 0.4f : 0.45f);
                if (longo) d.parte(clava, mul(r, olhando(p[n - 2], p[n - 1])));
            }
            for (int i = 0; i < 6; i++) {
                float q = fr(t * 0.4f + i / 6f);
                ponto(d, raiz, (rnd(i, 7) - 0.5f) * 12f + sen(t * 2 + i) * 0.6f, 2f + q * 18f, (rnd(i, 8) - 0.5f) * 8f, 0.45f, 0xBFE8FF, 0.6f * (1f - q), false);
            }
            if (tinta >= 0f)
                for (int i = 0; i < 14; i++) {
                    float q = lim(tinta * 1.3f - rnd(i, 9) * 0.3f);
                    float a = i * 2.39996f, rr = 1f + q * 9f;
                    ponto(d, raiz, rr * cos(a), 1f - q * 4f + rnd(i, 10) * 2f, rr * sen(a), 0.8f + q * 1.6f, 0x1A0E26, 0.75f * (1f - q), false);
                }
        }
    }

    /** Anubis: chacal sentado de nemes listrado, cetro dourado flutuando, areia girando e o "julgamento" */
    static final class Anubis extends Bicho {
        Parte corpo, cabeca, cetro, gomoRabo;
        static final int PRETO = 0x1C1C22, PRETO2 = 0x2A2A34, OURO = 0xE3B23C, OURO2 = 0xC4922A, AZUL = 0x2F5FD0, TURQ = 0x2FB8B0;

        Anubis() { E = 0.75f; lx = -17f; ly = 19f; lz = -2f; giroCartao = -26f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            pilha(c, 0, 0, 0.8f, 8.0f, new float[]{4.6f, 4.8f, 4.6f, 4.2f, 3.8f}, new float[]{6.0f, 5.4f, 4.8f, 4.2f, 3.8f},
                    new float[]{-1.0f, -0.8f, -0.4f, 0.1f, 0.5f}, PRETO, 0.8f);
            for (int l = -1; l <= 1; l += 2) {
                rb(c, l * 2.2f, 1.9f, -1.6f, 2.2f, 3.6f, 5.0f, PRETO2, 0.7f);
                rb(c, l * 2.0f, 0.35f, 0.8f, 1.6f, 0.7f, 2.2f, PRETO2, 0.25f);
                rb(c, l * 1.35f, 2.4f, 2.2f, 1.3f, 4.8f, 1.3f, PRETO, 0.35f);
                bx(c, l * 1.35f, 3.0f, 2.2f, 1.5f, 0.5f, 1.5f, OURO);
                bx(c, l * 1.35f, 3.55f, 2.2f, 1.45f, 0.25f, 1.45f, AZUL);
                rb(c, l * 1.35f, 0.3f, 2.7f, 1.5f, 0.6f, 2.0f, PRETO2, 0.2f);
            }
            rb(c, 0, 7.7f, 0.9f, 5.4f, 0.9f, 5.0f, OURO, 0.3f);
            rb(c, 0, 7.0f, 1.2f, 5.2f, 0.7f, 4.6f, AZUL, 0.25f);
            rb(c, 0, 6.4f, 1.45f, 4.8f, 0.6f, 4.2f, TURQ, 0.2f);
            rb(c, 0, 5.85f, 1.65f, 4.4f, 0.55f, 3.8f, OURO, 0.2f);
            rb(c, 0, 6.6f, 3.9f, 1.2f, 1.4f, 0.4f, 0x1E6E8A, 0.15f);
            for (int l = -1; l <= 1; l += 2) bx(c, l * 0.8f, 6.6f, 3.95f, 0.5f, 0.15f, 0.2f, OURO);
            Parte h = cabeca = new Parte(0, 9f, 1.2f);
            rb(h, 0, 10.2f, 1.2f, 3.8f, 3.4f, 3.8f, PRETO, 0.8f);
            rb(h, 0, 9.5f, 4.0f, 2.2f, 1.9f, 2.4f, PRETO, 0.5f);
            rb(h, 0, 9.3f, 5.7f, 1.6f, 1.4f, 1.4f, PRETO2, 0.35f);
            rb(h, 0, 9.8f, 6.45f, 0.8f, 0.6f, 0.3f, 0x0A0A0A, 0.1f);
            for (int l = -1; l <= 1; l += 2) {
                olhoZ(h, l * 1.05f, 10.7f, 3.15f, 1.1f, 0.55f, 0xFFCC33 | BRILHO, 0x2A1A00, 0.3f, 0.5f);
                h.bloco(M(l * 1.75f, 10.55f, 3.12f, 0, 0, -l * 8), -0.7f, -0.1f, 0, 0.7f, 0.1f, 0.12f, OURO);
                float[] o = M(l * 1.1f, 13.6f, 0.6f, 0, 0, -l * 6);
                rbm(h, o, 1.5f, 4.0f, 0.8f, PRETO, 0.25f);
                h.bloco(mul(o, T(0, -0.2f, 0.4f)), -0.45f, -1.5f, 0, 0.45f, 1.5f, 0.12f, OURO);
                bxm(h, mul(o, T(0, -1.6f, 0)), 1.7f, 0.35f, 1.0f, OURO);
                for (int k = 0; k < 4; k++) rb(h, l * 2.15f, 10.6f - k * 1.1f, 0.0f, 0.7f, 1.0f, 2.6f, k % 2 == 0 ? OURO : AZUL, 0.15f);
            }
            for (int k = 0; k < 4; k++) rb(h, 0, 10.6f - k * 1.1f, -0.9f, 3.4f, 1.0f, 0.8f, k % 2 == 0 ? OURO : AZUL, 0.15f);
            rb(h, 0, 11.75f, 1.2f, 4.0f, 0.5f, 4.0f, OURO, 0.15f);
            Parte cs = cetro = new Parte(0, 5f, 0);
            cs.seg(new float[]{0, -1, 0}, new float[]{0, 11, 0}, 0.55f, OURO);
            for (int k = 0; k < 3; k++) bx(cs, 0, 2f + k * 3f, 0, 0.75f, 0.3f, 0.75f, AZUL);
            rbm(cs, M(0, 11.3f, 0.5f, 0, 50, 0), 0.7f, 0.7f, 2.0f, OURO, 0.15f);
            for (int l = -1; l <= 1; l += 2) cs.seg(new float[]{0, -1, 0}, new float[]{l * 0.6f, -2.1f, 0}, 0.35f, OURO2);
            gomoRabo = gomo(PRETO, -1);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float jul = acao(t, 9f, 2.4f, 2f), j = plato(jul, 0.2f, 0.3f);
            d.parte(corpo, raiz);
            float[] h = mul(raiz, giro(cabeca, -8f * j + 3f * sen(t * 0.9), 25f * sen(t * 0.35) * (1f - j), 0));
            d.parte(cabeca, h);
            float[] cx = mul(raiz, T(-5f + 2f * j, 3f + 0.6f * sen(t * 1.5) + 5f * j, 1.5f + 2f * j), RY(t * 25f + j * 400f * jul), RZ(8f * sen(t * 0.8)));
            d.parte(cetro, cx);
            float[][] p = new float[4][];
            for (int i = 0; i < 4; i++) {
                float u = i / 3f;
                p[i] = new float[]{1.2f * sen(t * 1.1 - u * 2) * u, 1.2f - u * 0.8f + u * u * 1.4f, -3.2f - u * 5f};
            }
            corrente(d, raiz, gomoRabo, p, 0.6f, 0.45f);
            for (int i = 0; i < 12; i++) {
                double a = t * 1.6 + i * 0.52;
                float q = fr(t * 0.3f + i / 12f), rr = 6.5f - q * 2f;
                ponto(d, raiz, rr * sen(a), q * 9f, rr * cos(a), 0.22f, 0xE8CC7A, 0.8f * sino(q), false);
            }
            if (j > 0f) {
                for (int l = -1; l <= 1; l += 2) ponto(d, h, l * 1.05f, 10.7f, 3.4f, 0.5f + 0.3f * sen(t * 20), 0xFFD84A, 0.7f * j, true);
                float rr = 4f + jul * 6f;
                for (int i = 0; i < 16; i++) {
                    double a = i * Math.PI / 8 + t * 2;
                    ponto(d, raiz, rr * sen(a), 6f + 2f * sen(a * 3 + t * 4), rr * cos(a), 0.3f, i % 4 == 0 ? 0x2FB8B0 : 0xFFD45A, j, true);
                }
            }
        }
    }

    /** Cerbero: 3 cabecas com jeitos diferentes (fareja, late com fogo, ofega com a lingua), cauda de serpente e o uivo triplo */
    static final class Cerbero extends Andador {
        Parte corpo, cabeca, mandibula, lingua, gomoCobra, cobra, corrente;
        Parte[][] pernas = new Parte[4][];
        static final int PELO = 0x3A2C28, PELO2 = 0x2C201D, PELO3 = 0x4A3832, BRASA = 0xFF5A1A | BRILHO, OLHO = 0xFF3A2A | BRILHO;
        static final int COLEIRA = 0xB02828, CRAVO = 0xC8C8D0, DENTE = 0xF4F0E0;

        Cerbero() { E = 0.9f; lx = -15f; lz = 2f; giroCartao = -30f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            fuso(c, 0, 5.4f, -4.8f, 4.2f, new float[]{4.0f, 4.6f, 5.0f, 5.8f, 6.6f}, new float[]{3.8f, 4.2f, 4.6f, 5.4f, 6.0f},
                    new float[]{0.4f, 0.2f, 0, 0.2f, 0.5f}, PELO, 0.8f);
            for (int l = -1; l <= 1; l += 2) {
                rb(c, l * 2.6f, 6.9f, 2.4f, 1.6f, 2.8f, 3.2f, PELO3, 0.5f);
                c.bloco(M(l * 2.55f, 5.2f, 0.4f, 0, 0, l * 20), -0.06f, -1.0f, -0.15f, 0.06f, 1.0f, 0.15f, BRASA);
                c.bloco(M(l * 2.45f, 5.6f, -1.6f, 0, 0, -l * 25), -0.06f, -0.8f, -0.15f, 0.06f, 0.8f, 0.15f, BRASA);
            }
            for (int k = 0; k < 4; k++) c.seg(new float[]{0, 7.6f, 1.5f - k * 1.6f}, new float[]{0, 8.6f, 0.6f - k * 1.6f}, 0.7f, PELO2);
            for (int k = -1; k <= 1; k++) {
                rb(c, k * 2.3f, 7.6f, 4.4f, 2.6f, 3.0f, 2.6f, PELO, 0.6f);
                rb(c, k * 2.3f, 7.4f, 4.5f, 2.9f, 0.8f, 2.9f, COLEIRA, 0.2f);
                for (int l = -1; l <= 1; l += 2) bx(c, k * 2.3f + l * 1.55f, 7.4f, 4.5f, 0.5f, 0.5f, 0.5f, CRAVO);
                bx(c, k * 2.3f, 7.4f, 6.05f, 0.5f, 0.5f, 0.5f, CRAVO);
            }
            Parte cr = corrente = new Parte(0, 7.0f, 6.0f);
            for (int k = 0; k < 3; k++) rb(cr, 0, 6.3f - k * 0.8f, 6.1f, k % 2 == 0 ? 0.7f : 0.25f, 0.9f, k % 2 == 0 ? 0.25f : 0.7f, 0x8A8A96, 0.08f);
            float[][] onde = {{-2.0f, 3.2f}, {2.0f, 3.2f}, {-2.0f, -3.6f}, {2.0f, -3.6f}};
            for (int i = 0; i < 4; i++) {
                boolean tras = i >= 2;
                Parte[] p = pernas[i] = perna(onde[i][0], tras ? 4.2f : 4.0f, onde[i][1], tras ? 2.2f : 2.0f, 2.2f, tras ? 1.9f : 1.6f, 1.3f, PELO, PELO2, PELO2, 1.8f, 0.7f, 2.2f, tras);
                unhas(p[1], onde[i][0], 0.35f, onde[i][1] + 1.2f, 1.6f, 3, 0.6f, DENTE);
            }
            gomoCobra = gomo(0x2E4A2E, 0x8A9A5A);
            Parte sn = cobra = new Parte(0, 0, 0);
            rb(sn, 0, 0.2f, 0.8f, 1.4f, 1.0f, 1.8f, 0x2E4A2E, 0.3f);
            for (int l = -1; l <= 1; l += 2) bx(sn, l * 0.6f, 0.5f, 1.2f, 0.25f, 0.25f, 0.25f, 0xFFE040 | BRILHO);
            sn.seg(new float[]{0, 0, 1.7f}, new float[]{0, 0, 2.5f}, 0.15f, 0xD83040);
            Parte h = cabeca = new Parte(0, 0, 0);
            rb(h, 0, 0.5f, 1.4f, 3.4f, 3.0f, 3.2f, PELO, 0.7f);
            rb(h, 0, 1.6f, 2.6f, 3.0f, 0.7f, 1.2f, PELO2, 0.2f);
            rb(h, 0, -0.2f, 3.7f, 2.2f, 1.6f, 2.4f, PELO3, 0.45f);
            rb(h, 0, 0.35f, 4.9f, 1.0f, 0.7f, 0.3f, 0x111111, 0.1f);
            for (int l = -1; l <= 1; l += 2) {
                olhoZ(h, l * 0.95f, 1.05f, 3.05f, 0.75f, 0.55f, OLHO, -1, 0, 0);
                h.bloco(M(l * 1.2f, 2.4f, 0.9f, 0, -15, -l * 15), -0.5f, -0.9f, -0.3f, 0.5f, 0.9f, 0.3f, PELO2);
                bx(h, l * 0.75f, -0.95f, 4.4f, 0.28f, 0.6f, 0.28f, DENTE);
            }
            Parte j = mandibula = new Parte(0, -0.9f, 2.6f);
            rb(j, 0, -1.3f, 3.6f, 2.0f, 0.6f, 2.2f, PELO2, 0.2f);
            for (int l = -1; l <= 1; l += 2) bx(j, l * 0.6f, -0.95f, 4.4f, 0.28f, 0.45f, 0.28f, DENTE);
            Parte tg = lingua = new Parte(0, -1.05f, 3.6f);
            rb(tg, 0, -1.05f, 4.2f, 0.9f, 0.2f, 1.8f, 0xD8506A, 0.05f);
            tg.seg(new float[]{0, -1.05f, 4.9f}, new float[]{0, -1.9f, 5.3f}, 0.8f, 0xD8506A);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float uivo = acao(t, 10f, 2.6f, 5f), u = plato(uivo, 0.2f, 0.25f);
            float f = t * 7f * (1f - u);
            float[] r = mul(raiz, T(0, 0.35f * Math.abs(sen(f)) * (1f - u), 0), RX(-6f * u));
            d.parte(corpo, r);
            d.parte(corrente, mul(r, giro(corrente, 25f * sen(t * 7), 0, 15f * sen(t * 5))));
            for (int i = 0; i < 4; i++) {
                float fase = f + (i == 0 || i == 3 ? 0f : (float) Math.PI);
                pernaDesenha(d, raiz, pernas[i], quadril(fase, 28f) * (1f - u), joelho(fase, i < 2 ? 40f : -40f) * (1f - u));
            }
            float[][] p = new float[6][];
            for (int i = 0; i < 6; i++) {
                float q = i / 5f;
                p[i] = new float[]{2f * sen(t * 2.2 - q * 3) * q, 6.0f + q * 4.5f + 0.8f * sen(t * 1.6 - q * 2) * q, -4.9f - q * 5f + q * q * 2f};
            }
            corrente(d, r, gomoCobra, p, 0.7f, 0.4f);
            d.parte(cobra, mul(r, olhando(p[4], p[5]), RY(20f * sen(t * 3))));
            for (int k = -1; k <= 1; k++) {
                float yaw = k * 28f, pitch = 0f, boca = 0f;
                if (k == -1) {
                    float fareja = plato(acao(t, 5f, 2f, 0.5f), 0.2f, 0.2f);
                    pitch = 35f * fareja + 4f * sen(t * 14) * fareja;
                    yaw += 10f * sen(t * 0.9);
                } else if (k == 0) {
                    float late = Math.max(0f, sen(t * 3));
                    late *= late;
                    boca = 34f * late;
                    pitch = -10f * late;
                } else {
                    boca = 14f + 4f * sen(t * 8);
                    yaw += 6f * sen(t * 0.7);
                }
                pitch = pitch * (1f - u) - 45f * u;
                boca = boca * (1f - u) + 36f * u;
                float[] h = mul(r, T(k * 2.4f, 8.6f, 5.6f), RY(yaw * (1f - u * 0.5f)), RX(pitch), RZ(k == 1 ? 12f * sen(t * 0.8) : 0f));
                d.parte(cabeca, h);
                d.parte(mandibula, mul(h, giro(mandibula, boca, 0, 0)));
                if (k == 1 && u < 0.5f) d.parte(lingua, mul(h, giro(mandibula, boca, 0, 0), T(0, 0.15f * sen(t * 8), 0)));
                if ((k == 0 && boca > 20f) || u > 0.3f)
                    for (int i = 0; i < 5; i++) {
                        float q = fr(t * 2.5f + i / 5f + k * 0.3f);
                        ponto(d, h, (rnd(i, k + 5) - 0.5f) * (1f + q * 2f), -0.8f + q * (1.5f + u * 4f), 5f + q * (3f + u * 2f), 0.45f * (1f - q) + 0.12f,
                                q < 0.4f ? 0xFFD040 : 0xFF5A1A, 1f - q, true);
                    }
            }
            if (u > 0.4f) anel(d, mul(r, T(0, 10f, 5f)), 2f + fr(t * 1.5f) * 9f, 0, 16, 0.3f, 0xFF4A2A, (1f - fr(t * 1.5f)) * u);
        }
    }

    /** Leviata: serpente do mar que ondula, rema com as barbatanas e mergulha e salta de tempos em tempos */
    static final class Leviata extends Serpente {
        Parte barbatana;
        static final int AZUL = 0x1F6FB2, AZUL2 = 0x175A94, BARRIGA = 0x9FE0E8, BARB = 0x2FC0D0, BARB2 = 0x7FF0E8;

        Leviata() { N = 28; E = 0.45f; raio = 15f; altura = 18f; periodo = 9f; sobeDesce = 3f; passo = 1.4f; }

        @Override
        void montar() {
            Parte g = gomo = new Parte(0, 0, 0);
            rb(g, 0, 0, 0, 2, 2, 2, AZUL, 0.45f);
            bx(g, 0, -0.92f, 0, 1.5f, 0.3f, 2.02f, BARRIGA);
            for (int l = -1; l <= 1; l += 2) {
                bx(g, l * 0.98f, 0.3f, 0, 0.1f, 0.35f, 2.02f, AZUL2);
                bx(g, l * 0.99f, -0.35f, 0.4f, 0.06f, 0.3f, 0.3f, 0x6FFFF0 | BRILHO);
            }
            g.bloco(M(0, 0.9f, 0, 0, -20, 0), -0.12f, 0, -0.7f, 0.12f, 1.2f, 0.7f, BARB);
            Parte b = barbatana = new Parte(0, 0, 0);
            for (int l = -1; l <= 1; l += 2) {
                b.bloco(M(l * 1.0f, -0.2f, 0, 0, 0, l * 25), l < 0 ? -2.6f : 0, -0.12f, -0.9f, l < 0 ? 0 : 2.6f, 0.12f, 0.9f, BARB);
                b.bloco(M(l * 1.0f, -0.2f, 0, 0, 0, l * 25), l < 0 ? -2.7f : 2.0f, -0.14f, -0.95f, l < 0 ? -2.0f : 2.7f, 0.14f, 0.95f, BARB2);
            }
            Parte h = cabeca = new Parte(0, 0, 0);
            rb(h, 0, 0.3f, 1.4f, 2.8f, 2.4f, 3.8f, AZUL, 0.5f);
            rb(h, 0, 0.1f, 4.0f, 2.2f, 1.5f, 2.6f, AZUL, 0.4f);
            rb(h, 0, -0.55f, 1.9f, 2.4f, 0.4f, 3.0f, BARRIGA, 0.1f);
            for (int l = -1; l <= 1; l += 2) {
                bx(h, l * 0.55f, 0.75f, 5.3f, 0.3f, 0.2f, 0.1f, 0x0A2A40);
                olhoX(h, l, l * 1.42f, 0.9f, 2.4f, 1.0f, 0.7f, 0x6FFFF0 | BRILHO, 0x05303A, 0.25f, 0.6f);
                h.bloco(M(l * 1.0f, 1.45f, 2.2f, 0, 0, -l * 15), -0.6f, -0.25f, -1.2f, 0.6f, 0.25f, 1.2f, AZUL2);
                for (int k = 0; k < 3; k++) {
                    float[] a = {l * 1.3f, 0.6f - k * 0.5f, 0.6f - k * 0.3f}, e = {l * 3.0f, 1.6f - k * 1.2f, -1.4f - k * 0.4f};
                    h.seg(a, e, 0.3f, BARB2);
                }
                h.bloco(M(l * 2.0f, 0.4f, -0.6f, -l * 35, 0, 0), -0.08f, -1.4f, -1.0f, 0.08f, 1.0f, 1.0f, BARB);
                h.seg(new float[]{l * 0.8f, 1.3f, 0.6f}, new float[]{l * 1.4f, 2.5f, -1.6f}, 0.5f, BARB2);
                bx(h, l * 0.7f, -0.75f, 5.0f, 0.3f, 0.45f, 0.3f, 0xFFFFFF);
            }
            Parte j = mandibula = new Parte(0, -0.6f, 0.4f);
            rb(j, 0, -1.0f, 3.0f, 2.0f, 0.7f, 4.4f, BARRIGA, 0.2f);
            for (int l = -1; l <= 1; l += 2) bx(j, l * 0.6f, -0.55f, 4.6f, 0.3f, 0.45f, 0.3f, 0xFFFFFF);
            Parte k = cauda = new Parte(0, 0, 0);
            for (int l = -1; l <= 1; l += 2) {
                k.bloco(M(0, 0, 0.5f, 0, 0, l * 35), -0.2f, -0.5f, 0, 0.2f, 4.2f, 2.2f, BARB);
                k.bloco(M(0, 0, 0.5f, 0, 0, l * 35), -0.22f, 3.6f, 0.2f, 0.22f, 4.4f, 2.4f, BARB2);
            }
            rb(k, 0, 0, 1.2f, 1.3f, 1.3f, 2.4f, AZUL, 0.3f);
        }

        @Override
        float[] caminho(double s, boolean cartao) {
            float[] p = super.caminho(s, cartao);
            double th = s * (Math.PI * 2 / periodo);
            float lado = 1.4f * sen(s * 2.6);
            p[0] += lado * sen(th);
            p[2] += lado * cos(th);
            if (!cartao) {
                float q = fr((s + 3) / 11.0);
                if (q < 0.3f) p[1] += -6f * sen(q / 0.3f * Math.PI * 2) * sino(q / 0.3f);
            }
            return p;
        }

        @Override
        float rolagem(int i, float t) {
            return -18f + 10f * sen(t * 1.5 - i * 0.3);
        }

        @Override
        void gomoExtra(Destino d, float[] m, int i, float g, float t) {
            if (i % 6 == 3 && i < N - 4) d.parte(barbatana, mul(m, S(g), RZ(15f * sen(t * 4 + i))));
        }

        @Override
        float aberta(float t) {
            float a = acao(t, 4.5f, 0.6f, 1f);
            return a < 0 ? 4f : 40f * sino(a);
        }

        @Override
        void extras(Destino d, float[] raiz, float[][] p, float t, boolean cartao) {
            float[] cab = mul(raiz, olhando(p[1], p[0]), RZ(rolagem(0, t)), S(E));
            for (int l = -1; l <= 1; l += 2) {
                float[] a = {l * 1.0f, -0.4f, 4.8f};
                float[] ant = a;
                for (int k = 1; k <= 4; k++) {
                    float[] b = {l * (1.0f + k * 0.7f), -0.4f - k * 0.5f + 0.4f * sen(t * 4 - k), 4.8f - k * 1.6f};
                    fio(d, cab, ant, b, 0.22f, 0x9FF6F0, 0.9f);
                    ant = b;
                }
            }
            for (int i = 0; i < 8; i++) {
                int s = 2 + (int) (rnd(i, 9) * (N - 4));
                float q = fr(t * 0.6f + i / 8f);
                ponto(d, raiz, p[s][0] + sen(i * 3 + t) * 0.4f, p[s][1] + q * 5f, p[s][2], 0.3f, 0xCFF4FF, 0.6f * (1f - q), false);
            }
            if (!cartao) {
                float q = fr((t + 3) / 11f);
                if (q > 0.12f && q < 0.3f) {
                    float u = (q - 0.12f) / 0.18f;
                    for (int i = 0; i < 12; i++) {
                        double a = i * 0.5236;
                        ponto(d, raiz, p[0][0] + (1f + u * 5f) * cos(a), altura - 1f + u * 4f - u * u * 6f, p[0][2] + (1f + u * 5f) * sen(a), 0.35f,
                                0xDDF8FF, 1f - u, false);
                    }
                }
            }
        }
    }

    /** Lobo espectral: corre do seu lado com rastro fantasma e de vez em quando senta e uiva soltando aneis */
    static final class Lobo extends Andador {
        Parte corpo, cabeca, mandibula, gomoRabo, pontaRabo;
        Parte[][] pernas = new Parte[4][];
        static final int CORPO = 0x86DDF5, CORPO2 = 0x5CBEE2, CORPO3 = 0x3E9EC8, CLARO = 0xCFF6FF, GLOW = 0xA8F0FF | BRILHO, OLHO = 0xEFFFFF | BRILHO;

        Lobo() { E = 0.85f; lx = -15f; lz = 1f; giroCartao = -32f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            fuso(c, 0, 6.2f, -5f, 4.6f, new float[]{3.4f, 4.0f, 4.4f, 4.8f, 5.4f}, new float[]{3.6f, 4.0f, 4.4f, 5.0f, 5.6f},
                    new float[]{0.4f, 0.2f, 0, 0.1f, 0.3f}, CORPO, 0.8f);
            rb(c, 0, 6.8f, 4.2f, 5.6f, 5.8f, 2.6f, CLARO, 0.9f);
            for (int k = 0; k < 6; k++) {
                double a = Math.toRadians(-90 + k * 36);
                c.seg(new float[]{2.2f * (float) Math.sin(a), 6.8f + 2.2f * (float) Math.cos(a), 4.6f},
                        new float[]{3.8f * (float) Math.sin(a), 6.8f + 3.6f * (float) Math.cos(a), 3.4f}, 1.0f, CLARO);
            }
            for (int k = 0; k < 5; k++) c.seg(new float[]{0, 8.3f, 2.4f - k * 1.6f}, new float[]{0, 9.1f, 1.4f - k * 1.6f}, 0.8f, CORPO2);
            rb(c, 0, 4.2f, 0, 3.2f, 0.5f, 7.5f, CLARO, 0.2f);
            Parte h = cabeca = new Parte(0, 8.4f, 5.6f);
            rb(h, 0, 8.9f, 7.0f, 3.8f, 3.4f, 3.4f, CORPO, 0.7f);
            rb(h, 0, 8.1f, 9.6f, 2.0f, 1.6f, 2.8f, CORPO2, 0.4f);
            rb(h, 0, 8.7f, 11.0f, 0.8f, 0.6f, 0.3f, 0x1A3A4A, 0.1f);
            for (int l = -1; l <= 1; l += 2) {
                h.bloco(M(l * 1.05f, 9.3f, 8.72f, 0, 0, l * 15), -0.55f, -0.2f, 0, 0.55f, 0.2f, 0.12f, OLHO);
                h.seg(new float[]{l * 1.8f, 8.4f, 7.2f}, new float[]{l * 2.8f, 7.6f, 6.4f}, 0.9f, CLARO);
                float[] o = M(l * 1.15f, 11.3f, 6.4f, 0, -10, -l * 8);
                rbm(h, o, 1.1f, 2.2f, 0.7f, CORPO2, 0.2f);
                h.bloco(mul(o, T(0, -0.1f, 0.35f)), -0.3f, -0.7f, 0, 0.3f, 0.7f, 0.1f, CORPO3);
            }
            Parte j = mandibula = new Parte(0, 7.6f, 8.0f);
            rb(j, 0, 7.3f, 9.3f, 1.7f, 0.5f, 2.6f, CORPO3, 0.15f);
            for (int l = -1; l <= 1; l += 2) bx(j, l * 0.55f, 7.65f, 10.3f, 0.25f, 0.4f, 0.25f, 0xFFFFFF);
            float[][] onde = {{-1.6f, 3.4f}, {1.6f, 3.4f}, {-1.6f, -3.6f}, {1.6f, -3.6f}};
            for (int i = 0; i < 4; i++) {
                boolean tras = i >= 2;
                pernas[i] = perna(onde[i][0], tras ? 4.6f : 4.4f, onde[i][1], tras ? 2.4f : 2.2f, 2.2f, tras ? 1.8f : 1.4f, 1.0f, CORPO2, CORPO2, CLARO, 1.3f, 0.6f, 1.8f, tras);
            }
            Parte g = gomoRabo = new Parte(0, 0, 0);
            rb(g, 0, 0, 0, 2, 2, 2, CORPO, 0.5f);
            Parte pr = pontaRabo = new Parte(0, 0, 0);
            rb(pr, 0, 0, 0.6f, 2.0f, 2.0f, 2.2f, CLARO, 0.5f);
            rb(pr, 0, 0, 1.9f, 1.3f, 1.3f, 1.2f, GLOW, 0.3f);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float uivo = acao(t, 8f, 2.6f, 3f), u = plato(uivo, 0.2f, 0.2f);
            float f = t * 9f;
            float[] r = mul(raiz, T(0, 0.4f * Math.abs(sen(f)) * (1f - u) - 1.2f * u, -0.8f * u), RX(3f * sen(f) * (1f - u) - 22f * u));
            d.parte(corpo, r);
            float[] h = mul(r, giro(cabeca, 4f * sen(f) * (1f - u) - 45f * u, 6f * sen(t * 0.7) * (1f - u), 0));
            d.parte(cabeca, h);
            d.parte(mandibula, mul(h, giro(mandibula, 6f + 22f * u, 0, 0)));
            for (int i = 0; i < 4; i++) {
                boolean frente = i < 2;
                float fase = f + (frente ? 0f : (float) Math.PI) + (i % 2) * 0.35f;
                float q = quadril(fase, 40f) * (1f - u), jo = joelho(fase, frente ? 55f : -55f) * (1f - u);
                if (!frente) { q += -45f * u; jo += 85f * u; }
                else q += 18f * u;
                pernaDesenha(d, raiz, pernas[i], q, jo);
            }
            float[][] p = new float[5][];
            for (int i = 0; i < 5; i++) {
                float q = i / 4f;
                p[i] = new float[]{1.4f * sen(t * 5 - q * 2) * q * (1f - u), 7.2f - q * 1.6f + 0.8f * sen(f - q * 2) * q - u * q * 4f, -5.0f - q * 6f};
            }
            corrente(d, r, gomoRabo, p, 1.3f, 1.0f);
            d.parte(pontaRabo, mul(r, olhando(p[3], p[4])));
            for (int i = 0; i < 14; i++) {
                float q = fr(t * 0.8f + i / 14f);
                ponto(d, raiz, (rnd(i, 3) - 0.5f) * 4f + sen(t * 2 + i) * 0.5f, 3f + rnd(i, 4) * 6f + q * 2f, -6f - q * 12f * (1f - u),
                        0.3f + q * 0.45f, 0xBFF2FF, 0.45f * (1f - q), true);
            }
            for (int i = 0; i < 4; i++) {
                float q = fr(t * 3f + i * 0.25f);
                ponto(d, raiz, (i % 2 == 0 ? -1.6f : 1.6f), 0.3f + q * 1.5f, i < 2 ? 3.8f : -3.2f, 0.3f * (1f - q) + 0.1f, 0x9FEFFF, (1f - q) * 0.8f, true);
            }
            if (uivo > 0.2f) {
                float[] boca = mul(h, T(0, 8.2f, 10.5f), RX(-90));
                for (int k = 0; k < 3; k++) {
                    float q = fr((uivo - 0.2f) * 2.2f + k / 3f);
                    anel(d, boca, 1f + q * 8f, q * 6f, 14, 0.28f, 0xCFF6FF, (1f - q) * 0.8f);
                }
            }
        }
    }

    // =====================================================================
    // CRIATURAS CRIADAS
    // =====================================================================

    /** Agua-viva cosmica: sino que pulsa e empurra para cima, bracos de babado, tentaculos de luz e a "supernova" */
    static final class AguaViva extends Bicho {
        Parte sino, braco;
        static final int[] CAMADA = {0x3A2380, 0x35207A, 0x301D72, 0x2C1A6B, 0x281864, 0x25165C, 0x221455};

        AguaViva() { E = 0.66f; lx = -16f; ly = 29f; lz = -3f; giroCartao = -15f; }

        @Override
        void montar() {
            Parte c = sino = new Parte(0, 0, 0);
            float[] larg = {9.4f, 9.2f, 8.6f, 7.8f, 6.6f, 5.0f, 3.0f};
            for (int i = 0; i < 7; i++) rby(c, 0, 0.6f + i * 1.0f + 0.5f, 0, larg[i], 1.04f, larg[i], CAMADA[i], larg[i] * 0.28f);
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6;
                rbm(c, M(4.5f * sen(a), 0.35f, 4.5f * cos(a), (float) Math.toDegrees(a), 0, 0), 1.5f, 0.6f, 0.7f, 0x7A4DFF | BRILHO, 0.15f);
            }
            rb(c, 0, -0.15f, 0, 6.2f, 0.4f, 6.2f, 0xFF7AD8 | BRILHO, 1.2f);
            for (int i = 0; i < 4; i++) {
                double a = i * Math.PI / 2 + Math.PI / 4;
                rb(c, 1.4f * sen(a), -0.42f, 1.4f * cos(a), 1.5f, 0.2f, 1.5f, 0xFFB8EC | BRILHO, 0.3f);
            }
            for (int i = 0; i < 26; i++) {
                int camada = (int) (rnd(i, 11) * 6);
                float meia = larg[camada] / 2f + 0.04f, y = 0.6f + camada + 0.5f + (rnd(i, 13) - 0.5f) * 0.6f;
                float u = (rnd(i, 12) - 0.5f) * larg[camada] * 0.5f;
                int cor = (i % 3 == 0 ? 0xBFA8FF : (i % 5 == 0 ? 0x8FE8FF : 0xFFFFFF)) | BRILHO;
                float s = i % 4 == 0 ? 0.5f : 0.32f;
                int lado = i % 4;
                if (lado == 0) bx(c, u, y, meia, s, s, 0.1f, cor);
                else if (lado == 1) bx(c, u, y, -meia, s, s, 0.1f, cor);
                else if (lado == 2) bx(c, meia, y, u, 0.1f, s, s, cor);
                else bx(c, -meia, y, u, 0.1f, s, s, cor);
            }
            for (int i = 0; i < 5; i++) bx(c, (rnd(i, 14) - 0.5f) * 2.2f, 7.65f, (rnd(i, 15) - 0.5f) * 2.2f, 0.4f, 0.1f, 0.4f, LUZ);
            Parte b = braco = new Parte(0, 0, 0);
            rb(b, 0, 0, 0, 1.6f, 1.6f, 2, 0xB58CFF, 0.4f);
            for (int l = -1; l <= 1; l += 2) b.bloco(M(l * 0.9f, 0, 0, 0, 0, l * 20), -0.3f, -0.9f, -1.0f, 0.3f, 0.9f, 1.0f, 0xD8B8FF);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float ciclo = sen(t * Math.PI * 2 / 1.8);
            float aperta = (float) Math.pow(Math.max(0f, ciclo), 1.5);
            float nova = acao(t, 9f, 1.8f, 4f), n = plato(nova, 0.1f, 0.5f);
            float[] r = mul(raiz, T(0, 1.0f * sen(t * Math.PI * 2 / 1.8 - 0.8), 0));
            float abre = 1f + 0.15f * n;
            d.parte(sino, mul(r, S3((1f - 0.12f * aperta) * abre, (1f + 0.1f * aperta) * abre, (1f - 0.12f * aperta) * abre)));
            for (int k = 0; k < 4; k++) {
                double a = k * Math.PI / 2 + t * 0.4;
                float[][] p = new float[6][];
                for (int j = 0; j < 6; j++) {
                    float u = j / 5f;
                    double aa = a + u * 1.2;
                    p[j] = new float[]{(0.8f + u * 1.5f) * sen(aa), -0.6f - u * 9f + aperta * u * 1.5f, (0.8f + u * 1.5f) * cos(aa)};
                }
                corrente(d, r, braco, p, 1.0f, 0.55f);
            }
            for (int k = 0; k < 16; k++) {
                double a = Math.toRadians(k * 22.5 + 11);
                float rr = 4.2f * (1f - 0.12f * aperta);
                float[] ant = {rr * (float) Math.sin(a), 0, rr * (float) Math.cos(a)};
                for (int j = 1; j <= 7; j++) {
                    float u = j / 7f;
                    float atras = sen(t * Math.PI * 2 / 1.8 - u * 2.2f);
                    float[] p = {ant[0] * (1f - u * 0.12f) + sen(t * 1.8 + k + u * 4) * 1.1f * u, -u * 13f + 2.2f * atras * u,
                            ant[2] * (1f - u * 0.12f) + cos(t * 1.5 + k * 1.3 + u * 3) * 1.1f * u};
                    fio(d, r, ant, p, 0.36f - u * 0.18f, k % 2 == 0 ? 0xD8B8FF : 0x8FE8FF, 0.85f - u * 0.45f);
                    ant = p;
                }
            }
            for (int i = 0; i < 10; i++) {
                float f = fr(t * 0.5f + rnd(i, 16));
                ponto(d, raiz, (rnd(i, 17) - 0.5f) * 20f, (rnd(i, 18) - 0.5f) * 20f, (rnd(i, 19) - 0.5f) * 10f, 0.26f, 0xFFFFFF, sino(f), true);
            }
            if (nova >= 0f) {
                ponto(d, r, 0, -0.5f, 0, 1.5f + 3f * sino(nova), 0xFFB8EC, 0.6f * (1f - nova), true);
                for (int i = 0; i < 24; i++) {
                    double a = i * 2.39996, b = Math.acos(1 - 2 * (i + 0.5) / 24.0) - Math.PI / 2;
                    float rr = 2f + nova * 16f;
                    ponto(d, r, rr * cos(a) * cos(b), 3f + rr * sen(b), rr * sen(a) * cos(b), 0.4f * (1f - nova) + 0.1f,
                            i % 3 == 0 ? 0xFFB8EC : (i % 3 == 1 ? 0x8FE8FF : 0xFFFFFF), 1f - nova, true);
                }
            }
        }
    }

    /** Golem de cristal: rochas, nucleo girando numa gaiola, maos soltas, pedras orbitando e as "palmas de cristal" */
    static final class Golem extends Bicho {
        Parte corpo, nucleo, maoD, maoE, pedra, lasca;
        static final int PEDRA = 0x4A3A66, PEDRA2 = 0x3B2E52, PEDRA3 = 0x5C4A7E, CRISTAL = 0xB57CFF, CRISTAL2 = 0xD9B8FF, RACHA = 0xE6C2FF | BRILHO;

        Golem() { E = 0.72f; lx = -18f; ly = 20f; lz = -2f; giroCartao = -25f; }

        static void prisma(Parte p, float[] m, float w, float h, int cor) {
            rbm(p, mul(m, T(0, h / 2f, 0)), w, h, w, cor, w * 0.3f);
            rbm(p, mul(m, T(0, h + w * 0.3f, 0)), w * 0.62f, w * 0.65f, w * 0.62f, CRISTAL2, w * 0.18f);
            bxm(p, mul(m, T(0, h + w * 0.75f, 0)), w * 0.26f, w * 0.35f, w * 0.26f, LUZ);
        }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            rb(c, 0, 6.2f, 0, 8.4f, 7.2f, 5.4f, PEDRA, 1.2f);
            rb(c, -2.6f, 7.8f, -0.6f, 3.6f, 3.4f, 4.6f, PEDRA3, 0.8f);
            rb(c, 2.8f, 4.6f, 0.3f, 3.2f, 3.0f, 4.6f, PEDRA2, 0.7f);
            rb(c, 0.8f, 9.6f, -1.2f, 5.0f, 1.6f, 3.8f, PEDRA2, 0.5f);
            rb(c, 0, 6.6f, 2.6f, 3.2f, 3.2f, 0.4f, 0x1C1430, 0.3f);
            bx(c, 0, 6.6f, 2.95f, 3.4f, 0.4f, 0.35f, PEDRA3);
            bx(c, 0, 6.6f, 2.95f, 0.4f, 3.4f, 0.35f, PEDRA3);
            float[][] rachas = {{-3.0f, 4.6f, 2.72f, 0.3f, 2.4f, 25}, {2.6f, 8.3f, 2.72f, 1.8f, 0.3f, -15}, {3.4f, 6.6f, 2.72f, 0.3f, 1.6f, 0},
                    {-1.6f, 9.2f, 2.72f, 1.4f, 0.3f, 20}};
            for (float[] q : rachas) c.bloco(M(q[0], q[1], q[2], 0, 0, q[5]), -q[3] / 2f, -q[4] / 2f, 0, q[3] / 2f, q[4] / 2f, 0.12f, RACHA);
            rb(c, 0, 11.4f, 0.6f, 4.0f, 3.4f, 3.6f, PEDRA, 0.6f);
            rb(c, 0, 12.3f, 2.3f, 4.4f, 1.0f, 0.8f, PEDRA2, 0.3f);
            rb(c, 0, 10.0f, 1.5f, 3.2f, 0.8f, 2.8f, PEDRA2, 0.2f);
            for (int l = -1; l <= 1; l += 2) {
                c.bloco(M(l * 1.0f, 11.45f, 2.42f, 0, 0, l * 10), -0.5f, -0.22f, 0, 0.5f, 0.22f, 0.14f, 0xF0D0FF | BRILHO);
                rb(c, l * 1.8f, 1.0f, 0, 2.6f, 3.0f, 2.8f, PEDRA, 0.6f);
                prisma(c, M(l * 4.2f, 9.2f, 0, 0, 0, -l * 25), 1.6f, 3.6f, CRISTAL);
                prisma(c, M(l * 3.4f, 9.8f, -1.3f, 0, -20, -l * 10), 1.2f, 4.6f, CRISTAL2 & 0xFFFFFF);
                prisma(c, M(l * 4.6f, 8.8f, 1.2f, 0, 25, -l * 45), 1.0f, 2.4f, CRISTAL);
            }
            prisma(c, M(0, 9.2f, -2.6f, 0, -35, 0), 1.8f, 4.8f, CRISTAL);
            prisma(c, M(-1.4f, 9.6f, -2.2f, 0, -30, 20), 1.2f, 3.2f, CRISTAL);
            prisma(c, M(-1.0f, 12.8f, -0.2f, 0, -15, 15), 0.9f, 2.0f, CRISTAL);
            prisma(c, M(0.9f, 12.9f, 0.2f, 0, -10, -20), 0.7f, 1.4f, CRISTAL);
            Parte nu = nucleo = new Parte(0, 0, 0);
            bxm(nu, M(0, 0, 0, 45, 35, 0), 1.6f, 1.6f, 1.6f, 0xFF7AF0 | BRILHO);
            maoD = mao(-1);
            maoE = mao(1);
            Parte pd = pedra = new Parte(0, 0, 0);
            rb(pd, 0, 0, 0, 1.6f, 1.2f, 1.4f, PEDRA2, 0.4f);
            bx(pd, 0.2f, 0.62f, 0, 0.6f, 0.1f, 0.4f, RACHA);
            lasca = new Parte(0, 0, 0);
            prisma(lasca, M(0, -1.2f, 0, 0, 0, 0), 0.8f, 1.8f, CRISTAL);
        }

        private static Parte mao(int l) {
            Parte m = new Parte(l * 6.6f, 4.6f, 0.8f);
            rb(m, l * 6.6f, 4.6f, 0.8f, 3.2f, 3.8f, 3.2f, PEDRA, 0.7f);
            for (int k = 0; k < 4; k++) rb(m, l * 6.6f - 1.05f + k * 0.7f, 3.0f, 2.5f, 0.7f, 0.9f, 0.6f, PEDRA3, 0.15f);
            for (int k = 0; k < 3; k++) prisma(m, M(l * 6.6f - 0.8f + k * 0.8f, 3.6f, 2.6f, 0, 70, 0), 0.5f, 0.8f, CRISTAL);
            m.bloco(M(l * 8.22f, 5.0f, 0.8f, 0, 0, 10), -0.06f, -1.1f, -0.15f, 0.06f, 1.1f, 0.15f, RACHA);
            prisma(m, M(l * 7.6f, 6.2f, 0.4f, 0, 0, -l * 30), 0.8f, 1.6f, CRISTAL);
            return m;
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float palma = acao(t, 7f, 1.6f, 2f), p = plato(palma, 0.35f, 0.3f);
            float[] r = mul(raiz, RX(8f * p), RY(4f * sen(t * 0.6)));
            d.parte(corpo, r);
            d.parte(nucleo, mul(r, T(0, 6.6f, 2.0f), RY(t * 90f), RX(t * 50f)));
            ponto(d, r, 0, 6.6f, 2.4f, 1.1f + 0.3f * sen(t * 4), 0xFF9AF4, 0.35f + 0.2f * sen(t * 4), true);
            for (int l = -1; l <= 1; l += 2) {
                Parte m = l < 0 ? maoD : maoE;
                float bob = 0.9f * sen(t * 2.1 + (l < 0 ? 0 : 1.6));
                float[] mm = mul(r, T(-l * 5.2f * p, bob * (1f - p) + 1.5f * p, 3.5f * p), giro(m, 14f * sen(t * 1.3) * l * (1f - p) - 20f * p, 0, l * 6f * (1f - p)));
                d.parte(m, mm);
            }
            for (int i = 0; i < 4; i++) {
                double a = t * 0.9 + i * Math.PI / 2;
                d.parte(pedra, mul(r, T(9f * sen(a), 3f + 1.5f * sen(t * 1.7 + i), 9f * cos(a)), RY(t * 60f + i * 40), RX(t * 35f)));
            }
            for (int i = 0; i < 3; i++) {
                double a = -t * 1.3 + i * Math.PI * 2 / 3;
                d.parte(lasca, mul(r, T(7f * sen(a), 12f + 1f * sen(t * 2 + i), 7f * cos(a)), RY((float) Math.toDegrees(a) * 2f), RZ(20)));
            }
            if (palma > 0.45f) {
                float u = (palma - 0.45f) / 0.55f;
                for (int i = 0; i < 16; i++) {
                    double a = i * 2.39996, b = (rnd(i, 21) - 0.5f) * 2.4f;
                    float rr = 1f + u * 10f;
                    ponto(d, r, rr * cos(a) * cos(b), 5f + rr * sen(b), 4f + rr * sen(a) * cos(b), 0.4f * (1f - u) + 0.1f, i % 2 == 0 ? 0xD9B8FF : 0xFFFFFF, 1f - u, true);
                }
                anel(d, mul(r, T(0, 5f, 4f), RX(90)), 1.5f + u * 9f, 0, 16, 0.3f, 0xE6C2FF, (1f - u) * 0.9f);
            }
        }
    }

    /** Coruja do eclipse: no ombro, gira a cabeca de repente, pisca um olho de cada vez e abre as asas com o eclipse brilhando */
    static final class Coruja extends Bicho {
        Parte corpo, cabeca, palpD, palpE, asaD, asaE, eclipse;
        static final int PENA = 0x2B2A3A, PENA2 = 0x3C3652, PENA3 = 0x4E4766, PEITO = 0x5A5476, PEITO2 = 0x6E6690;

        Coruja() { E = 0.5f; giroCartao = -20f; }

        @Override
        float[] lugar(float t) {
            return mul(T(-6.2f, 24.2f, 0.2f), RY(-8f), S(E));
        }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            pilha(c, 0, 0, 0.8f, 8.2f, new float[]{5.0f, 5.8f, 6.0f, 5.8f, 5.2f}, new float[]{4.4f, 5.0f, 5.2f, 5.0f, 4.6f},
                    new float[]{0.2f, 0.2f, 0.1f, 0, -0.1f}, PENA, 1.0f);
            rb(c, 0, 4.4f, 2.2f, 4.2f, 5.6f, 1.4f, PEITO, 0.6f);
            for (int r = 0; r < 2; r++)
                for (int k = -1; k <= 1; k += 2)
                    c.bloco(M(k * (0.8f + r * 0.3f), 5.6f - r * 1.8f, 2.95f, 0, 0, k * 25), -0.6f, -0.18f, 0, 0.6f, 0.18f, 0.2f, PEITO2);
            rb(c, 0, 1.4f, -2.8f, 3.0f, 1.2f, 2.4f, PENA2, 0.3f);
            for (int k = -1; k <= 1; k++) c.seg(new float[]{k * 0.9f, 1.3f, -3.6f}, new float[]{k * 1.1f, 0.6f, -4.6f}, 0.7f, PENA3);
            for (int l = -1; l <= 1; l += 2) {
                rb(c, l * 1.2f, 0.5f, 1.4f, 1.4f, 1.0f, 2.0f, 0x8A7A5A, 0.3f);
                unhas(c, l * 1.2f, 0.3f, 2.3f, 1.2f, 3, 0.6f, 0x2A2A2A);
            }
            Parte h = cabeca = new Parte(0, 8.2f, 0.2f);
            rb(h, 0, 10.2f, 0.4f, 6.4f, 5.0f, 5.2f, PENA, 1.2f);
            rb(h, 0, 10.0f, 2.85f, 6.0f, 4.6f, 0.3f, PENA3, 0.8f);
            rb(h, 0, 10.0f, 3.0f, 5.4f, 4.0f, 0.3f, 0x5A5470, 0.7f);
            for (int l = -1; l <= 1; l += 2) {
                h.bloco(M(l * 1.4f, 11.7f, 3.15f, 0, 0, -l * 18), -1.1f, -0.2f, 0, 1.1f, 0.2f, 0.14f, PENA3);
                h.seg(new float[]{l * 2.0f, 12.2f, 0.8f}, new float[]{l * 2.8f, 14.0f, 0.2f}, 0.9f, PENA2);
                h.seg(new float[]{l * 2.8f, 14.0f, 0.2f}, new float[]{l * 3.1f, 14.8f, -0.2f}, 0.5f, PENA3);
            }
            rb(h, -1.45f, 10.3f, 3.2f, 1.9f, 1.9f, 0.2f, 0xEAF0FF | BRILHO, 0.5f);
            bx(h, -1.05f, 10.45f, 3.33f, 1.0f, 1.3f, 0.06f, 0x8A96BA);
            rb(h, 1.45f, 10.3f, 3.2f, 1.9f, 1.9f, 0.2f, 0xFFC23A | BRILHO, 0.5f);
            bx(h, 1.45f, 10.3f, 3.35f, 0.7f, 0.7f, 0.06f, 0xFF7A1A | BRILHO);
            for (int k = 0; k < 8; k++) {
                double a = k * Math.PI / 4;
                bx(h, 1.45f + 1.2f * sen(a), 10.3f + 1.2f * cos(a), 3.2f, 0.3f, 0.3f, 0.16f, 0xFFE08A | BRILHO);
            }
            rbm(h, M(0, 9.4f, 3.35f, 0, 15, 0), 0.8f, 1.3f, 0.8f, 0x9A9AAA, 0.2f);
            palpD = new Parte(0, 0, 0);
            rb(palpD, -1.45f, 10.3f, 3.36f, 2.1f, 2.1f, 0.16f, PENA2, 0.5f);
            palpE = new Parte(0, 0, 0);
            rb(palpE, 1.45f, 10.3f, 3.36f, 2.1f, 2.1f, 0.16f, PENA2, 0.5f);
            asaD = asa(-1);
            asaE = asa(1);
            Parte ec = eclipse = new Parte(0, 0, 0);
            rb(ec, 0, 0, 0, 4.6f, 4.6f, 0.3f, 0x0E0C18, 1.2f);
            for (int k = 0; k < 12; k++) {
                double a = k * Math.PI / 6;
                bxm(ec, M(2.9f * sen(a), 2.9f * cos(a), -0.05f, 0, 0, -(float) Math.toDegrees(a)), 0.6f, k % 2 == 0 ? 1.3f : 0.8f, 0.2f,
                        (k % 2 == 0 ? 0xFFE08A : 0xFFF4C8) | BRILHO);
            }
            bx(ec, 2.0f, 2.0f, 0.1f, 0.7f, 0.7f, 0.2f, LUZ);
        }

        private static Parte asa(int l) {
            Parte a = new Parte(l * 3.0f, 7.4f, 0);
            rb(a, l * 3.1f, 4.4f, -0.4f, 1.0f, 6.4f, 4.6f, PENA2, 0.4f);
            for (int k = 0; k < 3; k++) bx(a, l * 3.62f, 6.0f - k * 1.6f, -0.4f, 0.08f, 0.35f, 4.0f, PENA3);
            for (int k = 0; k < 4; k++) a.seg(new float[]{l * 3.1f, 1.8f, 1.0f - k * 1.1f}, new float[]{l * 3.2f, 0.4f, 0.2f - k * 1.3f}, 0.8f, PENA3);
            return a;
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float abre = acao(t, 9f, 2.2f, 4f), a = plato(abre, 0.2f, 0.25f);
            int k = (int) Math.floor(t / 2.5f);
            float alvoAnt = k % 2 == 0 ? 0f : (rnd(k, 31) - 0.5f) * 200f, alvo = (k + 1) % 2 == 0 ? 0f : (rnd(k + 1, 31) - 0.5f) * 200f;
            float passo = suave((t - k * 2.5f - 2.0f) / 0.3f);
            float vira = alvoAnt + (alvo - alvoAnt) * passo;
            float incAnt = k % 2 == 0 ? 0f : (rnd(k, 32) - 0.5f) * 40f, incNovo = (k + 1) % 2 == 0 ? 0f : (rnd(k + 1, 32) - 0.5f) * 40f;
            float inclina = incAnt + (incNovo - incAnt) * passo;
            float pufe = 1f + 0.06f * a;
            float[] r = mul(raiz, S3(pufe, 1f + 0.02f * sen(t * 2.5), pufe));
            d.parte(corpo, r);
            float[] h = mul(r, giro(cabeca, -10f * a, vira * (1f - a), inclina * (1f - a)));
            d.parte(cabeca, h);
            if (piscando(t, 0.3f) || a > 0.5f) d.parte(palpD, h);
            if (piscando(t, 1.9f)) d.parte(palpE, h);
            d.parte(asaD, mul(r, giro(asaD, -20f * a, 0, -75f * a)));
            d.parte(asaE, mul(r, giro(asaE, -20f * a, 0, 75f * a)));
            float[] ec = mul(h, T(0, 10.6f, -3.4f), RZ(t * 20f + a * 200f * abre), S(1f + 0.25f * a));
            d.parte(eclipse, ec);
            for (int i = 0; i < 8; i++) {
                double an = i * Math.PI / 4 + t * 1.5;
                ponto(d, ec, 3.4f * sen(an), 3.4f * cos(an), -0.2f, 0.22f + 0.25f * a, 0xFFE08A, 0.35f + 0.6f * a, true);
            }
        }
    }

    /** Escorpiao de lava: anda com 8 pernas, belisca com as pincas, pinga lava do ferrao e da a "ferroada" */
    static final class Escorpiao extends Andador {
        Parte corpo, queliceras, gomo, ferrao;
        Parte[] braco = new Parte[2], dedo = new Parte[2], coxa = new Parte[8], canela = new Parte[8];
        static final int BASALTO = 0x2A1E1A, BASALTO2 = 0x3A2A24, BASALTO3 = 0x4A3630, LAVA = 0xFF6A1A | BRILHO, LAVA2 = 0xFFB02A | BRILHO;

        Escorpiao() { E = 0.85f; lx = -15f; lz = 2f; giroCartao = -35f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            rb(c, 0, 2.4f, 2.4f, 5.2f, 2.4f, 4.6f, BASALTO, 0.6f);
            rb(c, 0, 3.5f, 2.2f, 4.6f, 0.5f, 4.0f, BASALTO3, 0.3f);
            for (int l = -1; l <= 1; l += 2) {
                bx(c, l * 0.55f, 3.85f, 3.6f, 0.45f, 0.35f, 0.45f, LAVA2);
                bx(c, l * 1.6f, 3.55f, 3.9f, 0.28f, 0.28f, 0.28f, LAVA2);
                bx(c, l * 1.9f, 3.45f, 3.5f, 0.22f, 0.22f, 0.22f, LAVA2);
            }
            c.bloco(M(-0.9f, 3.78f, 1.6f, 0, 0, 0), -0.12f, -0.04f, -1.2f, 0.12f, 0.04f, 1.2f, LAVA);
            c.bloco(M(1.0f, 3.78f, 2.0f, 30, 0, 0), -0.12f, -0.04f, -0.9f, 0.12f, 0.04f, 0.9f, LAVA);
            for (int k = 0; k < 5; k++) {
                rb(c, 0, 2.5f, -0.2f - k * 1.6f, 5.6f - k * 0.5f, 2.3f - k * 0.1f, 1.9f, BASALTO2, 0.5f);
                bx(c, 0, 2.55f, 0.75f - k * 1.6f, 5.0f - k * 0.5f, 2.1f, 0.3f, LAVA);
                bx(c, (k % 2 == 0 ? -1 : 1) * 0.8f, 3.68f, -0.2f - k * 1.6f, 0.9f, 0.05f, 0.12f, LAVA);
            }
            Parte q = queliceras = new Parte(0, 2.0f, 4.6f);
            for (int l = -1; l <= 1; l += 2) rb(q, l * 0.5f, 2.0f, 5.0f, 0.7f, 0.6f, 1.0f, BASALTO3, 0.15f);
            for (int s = 0; s < 2; s++) {
                int l = s == 0 ? -1 : 1;
                Parte b = braco[s] = new Parte(l * 2.2f, 2.4f, 4.2f);
                b.seg(new float[]{l * 2.2f, 2.4f, 4.2f}, new float[]{l * 3.8f, 2.8f, 6.4f}, 1.0f, BASALTO2);
                b.seg(new float[]{l * 3.8f, 2.8f, 6.4f}, new float[]{l * 3.2f, 3.0f, 8.2f}, 1.2f, BASALTO);
                bx(b, l * 3.8f, 2.8f, 6.4f, 0.7f, 0.7f, 0.7f, LAVA);
                rb(b, l * 3.2f, 3.0f, 9.4f, 2.2f, 1.6f, 2.6f, BASALTO, 0.4f);
                bx(b, l * 3.2f, 3.82f, 9.4f, 1.2f, 0.05f, 1.6f, LAVA);
                rbm(b, M(l * 3.8f, 3.0f, 11.3f, -l * 8, 0, 0), 0.8f, 1.0f, 2.2f, BASALTO2, 0.25f);
                Parte dd = dedo[s] = new Parte(l * 2.6f, 3.0f, 10.4f);
                rbm(dd, M(l * 2.5f, 3.0f, 11.2f, l * 8, 0, 0), 0.7f, 0.9f, 1.9f, BASALTO3, 0.2f);
                bx(dd, l * 2.75f, 3.0f, 11.2f, 0.1f, 0.4f, 1.4f, LAVA);
            }
            for (int i = 0; i < 8; i++) {
                int l = i < 4 ? -1 : 1;
                float z = 3.2f - (i % 4) * 1.6f;
                Parte a = coxa[i] = new Parte(l * 2.4f, 2.3f, z), b = canela[i] = new Parte(l * 4.4f, 3.4f, z + 0.3f);
                a.seg(new float[]{l * 2.4f, 2.3f, z}, new float[]{l * 4.4f, 3.4f, z + 0.3f}, 0.75f, BASALTO2);
                bx(a, l * 4.4f, 3.4f, z + 0.3f, 0.6f, 0.6f, 0.6f, LAVA);
                b.seg(new float[]{l * 4.4f, 3.4f, z + 0.3f}, new float[]{l * 5.6f, 0.15f, z + 0.5f}, 0.55f, BASALTO);
            }
            Parte g = gomo = new Parte(0, 0, 0);
            rb(g, 0, 0, 0, 2, 2, 2, BASALTO2, 0.35f);
            bx(g, 0, 0, 0.6f, 2.06f, 2.06f, 0.35f, LAVA);
            bxm(g, M(0, 1.05f, -0.2f, 0, -30, 0), 0.4f, 0.8f, 0.4f, BASALTO3);
            Parte f = ferrao = new Parte(0, 0, 0);
            rb(f, 0, 0, 0.8f, 1.8f, 1.8f, 2.0f, BASALTO, 0.45f);
            bx(f, 0, 0, 0.8f, 1.85f, 0.3f, 1.4f, LAVA);
            f.seg(new float[]{0, -0.2f, 1.6f}, new float[]{0, -0.9f, 3.2f}, 0.7f, LAVA2);
            f.seg(new float[]{0, -0.9f, 3.2f}, new float[]{0, -1.8f, 3.8f}, 0.4f, 0xFFE07A | BRILHO);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float ferroada = acao(t, 6f, 1.0f, 2f), fe = ferroada < 0 ? 0f : (ferroada < 0.3f ? suave(ferroada / 0.3f) : suave((1f - ferroada) / 0.7f));
            float f = t * 8f;
            float[] r = mul(raiz, T(0, 0.1f * sen(f * 2), 0));
            d.parte(corpo, r);
            d.parte(queliceras, mul(r, T(0, 0, 0.15f * sen(t * 10))));
            for (int s = 0; s < 2; s++) {
                int l = s == 0 ? -1 : 1;
                float belisca = sino(acao(t, 2.6f + s * 0.7f, 0.5f, s * 1.1f));
                float[] b = mul(r, giro(braco[s], -6f * belisca + 4f * sen(t * 1.5 + s), l * (12f * sen(t * 0.9 + s) - 10f * belisca), 0));
                d.parte(braco[s], b);
                d.parte(dedo[s], mul(b, giro(dedo[s], 0, l * 35f * (0.5f + 0.5f * sen(t * 6 + s * 2)) * (1f - belisca), 0)));
            }
            for (int i = 0; i < 8; i++) {
                int l = i < 4 ? -1 : 1;
                float fase = f + ((i % 2 == 0) == (l < 0) ? 0f : (float) Math.PI);
                float[] a = mul(r, giro(coxa[i], 0, 18f * sen(fase), l * 12f * Math.max(0f, sen(fase + Math.PI / 2))));
                d.parte(coxa[i], a);
                d.parte(canela[i], mul(a, giro(canela[i], 0, 0, -l * 8f * Math.max(0f, sen(fase + Math.PI / 2)))));
            }
            float[][] p = new float[8][];
            float balanca = 8f * sen(t * 1.6);
            for (int j = 0; j < 8; j++) {
                double th = Math.toRadians(-80 + j * (34 + 12 * fe) + balanca * j / 7f);
                float R = 4.2f + 0.3f * sen(t * 3) + 1.5f * fe;
                p[j] = new float[]{0.4f * sen(t * 1.3 + j), 5.8f + R * (float) Math.sin(th) - fe * 1.5f, -5.8f - R * (float) Math.cos(th) + fe * 2f};
            }
            corrente(d, r, gomo, p, 1.25f, 0.75f);
            float[] fm = mul(r, olhando(p[6], p[7]));
            d.parte(ferrao, fm);
            float pulso = 0.5f + 0.5f * sen(t * 4);
            ponto(d, fm, 0, -1.2f, 3.4f, 0.7f, 0xFFB02A, 0.25f + 0.5f * pulso, true);
            for (int i = 0; i < 3; i++) {
                float q = fr(t * 0.8f + i / 3f);
                float[] w = {px(fm, 0, -1.8f, 3.8f), py(fm, 0, -1.8f, 3.8f) - q * 6f, pz(fm, 0, -1.8f, 3.8f)};
                ponto(d, I(), w[0], w[1], w[2], 0.25f * E, 0xFF8A2A, 1f - q, true);
            }
            for (int i = 0; i < 6; i++) {
                float q = fr(t * 0.7f + i / 6f);
                ponto(d, raiz, (rnd(i, 21) - 0.5f) * 4f, 3.5f + q * 7f, (rnd(i, 22) - 0.5f) * 8f, 0.25f, 0xFF8A2A, (1f - q), true);
            }
            if (ferroada > 0.25f && ferroada < 0.7f) {
                float u = (ferroada - 0.25f) / 0.45f;
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    ponto(d, fm, (0.5f + u * 3f) * cos(a), -1.8f + u * 2f - u * u * 3f, 3.8f + (0.5f + u * 3f) * sen(a), 0.3f, 0xFFB02A, 1f - u, true);
                }
            }
        }
    }

    /** Baleia do ceu: corpo em partes que ondulam, barbatanas longas, jato d'agua, nuvens e um giro de barril */
    static final class Baleia extends Voador {
        Parte frente, meio, rabo, cauda, finD, finE, nuvem;
        static final int AZUL = 0x2F4E8C, AZUL2 = 0x3A5FA4, AZUL3 = 0x24406E, BARRIGA = 0xD8E4F2, SULCO = 0xA8B8CC, CRACA = 0xE8E4DA;

        Baleia() { E = 0.5f; raio = 19f; altura = 37f; periodo = 16f; onda = 1.5f; inclina = -8f; giroCartao = -35f; }

        @Override
        void montar() {
            Parte f = frente = new Parte(0, 0, 0);
            fuso(f, 0, 0, 0, 11f, new float[]{7.4f, 7.2f, 6.8f, 6.2f, 5.4f}, new float[]{6.4f, 6.2f, 5.8f, 5.0f, 4.2f},
                    new float[]{0, 0, -0.2f, -0.4f, -0.6f}, AZUL, 1.4f);
            rb(f, 0, -2.5f, 5.2f, 6.4f, 1.2f, 9.6f, BARRIGA, 0.4f);
            for (int k = 0; k < 5; k++) bx(f, -2.0f + k * 1.0f, -3.15f, 5.4f, 0.25f, 0.1f, 8.6f, SULCO);
            for (int k = 0; k < 8; k++) rb(f, (rnd(k, 41) - 0.5f) * 3.6f, 2.3f + rnd(k, 42) * 0.4f, 6.5f + rnd(k, 43) * 4f, 0.7f, 0.6f, 0.7f, AZUL3, 0.2f);
            for (int l = -1; l <= 1; l += 2) {
                olhoX(f, l, l * 3.15f, -0.6f, 7.4f, 0.8f, 0.7f, 0x0E1A30, -1, 0, 0);
                f.bloco(M(l * 3.05f, -1.3f, 7.5f, 0, -6 * l, 0), -0.08f, -0.08f, -3.6f, 0.08f, 0.08f, 3.6f, 0x1E3264);
                rb(f, l * 2.2f, -1.9f, 10.4f, 0.8f, 0.6f, 0.8f, CRACA, 0.2f);
                rb(f, l * 1.6f, -2.3f, 10.6f, 0.5f, 0.5f, 0.5f, CRACA, 0.15f);
            }
            bx(f, 0, 3.05f, 5.4f, 1.0f, 0.15f, 0.5f, 0x1E3264);
            for (int i = 0; i < 6; i++) bx(f, (rnd(i, 31) - 0.5f) * 4f, 3.0f, 1.5f + rnd(i, 32) * 4f, 0.4f, 0.12f, 0.4f, 0xBFE0FF | BRILHO);
            Parte m = meio = new Parte(0, 0, 0);
            fuso(m, 0, 0, -9f, 0.2f, new float[]{4.4f, 5.2f, 5.8f, 6.6f}, new float[]{3.8f, 4.4f, 4.8f, 5.6f}, new float[]{0.2f, 0.1f, 0, 0}, AZUL, 1.1f);
            rb(m, 0, -2.1f, -4.5f, 4.4f, 0.8f, 8.4f, BARRIGA, 0.3f);
            rbm(m, M(0, 2.4f, -6.2f, 0, -30, 0), 0.6f, 1.8f, 2.0f, AZUL3, 0.2f);
            for (int i = 0; i < 4; i++) bx(m, (rnd(i, 33) - 0.5f) * 3f, 2.5f + 0.2f * rnd(i, 35), -1.5f - rnd(i, 34) * 6f, 0.35f, 0.12f, 0.35f, 0xBFE0FF | BRILHO);
            Parte r = rabo = new Parte(0, 0, -9f);
            fuso(r, 0, 0.2f, -17f, -8.8f, new float[]{1.8f, 2.4f, 3.2f, 4.2f}, new float[]{2.2f, 2.8f, 3.4f, 3.8f}, null, AZUL, 0.6f);
            rb(r, 0, -1.2f, -12.5f, 2.6f, 0.6f, 7.0f, BARRIGA, 0.2f);
            Parte c = cauda = new Parte(0, 0.2f, -17f);
            for (int l = -1; l <= 1; l += 2) {
                c.bloco(M(l * 0.4f, 0.2f, -17.2f, l * 30, 0, 0), l < 0 ? -6.0f : 0, -0.28f, -1.6f, l < 0 ? 0 : 6.0f, 0.28f, 1.6f, AZUL2);
                c.bloco(M(l * 0.4f, 0.2f, -17.2f, l * 30, 0, 0), l < 0 ? -5.6f : 0.2f, -0.42f, -1.3f, l < 0 ? -0.2f : 5.6f, -0.28f, 1.3f, BARRIGA);
            }
            rb(c, 0, 0.2f, -17.6f, 1.6f, 0.8f, 1.6f, AZUL, 0.3f);
            finD = fin(-1);
            finE = fin(1);
            Parte nv = nuvem = new Parte(0, 0, 0);
            rb(nv, 0, 0, 0, 5, 1.8f, 3, 0xF4F8FF, 0.8f);
            rb(nv, 1.0f, 0.9f, 0, 2.6f, 1.6f, 2.4f, 0xFFFFFF, 0.7f);
            rb(nv, -1.4f, 0.6f, 0.2f, 2.0f, 1.2f, 2.0f, 0xFFFFFF, 0.6f);
        }

        private static Parte fin(int l) {
            Parte p = new Parte(l * 3.3f, -1.8f, 6.0f);
            float[] m = M(l * 3.3f, -1.8f, 6.0f, -l * 12, 0, -l * 25);
            p.bloco(m, l < 0 ? -8.5f : 0, -0.3f, -1.3f, l < 0 ? 0 : 8.5f, 0.3f, 1.3f, AZUL2);
            p.bloco(m, l < 0 ? -8.2f : 0.2f, -0.45f, -1.1f, l < 0 ? -0.2f : 8.2f, -0.3f, 1.1f, BARRIGA);
            for (int k = 0; k < 4; k++) p.bloco(m, l * (1.5f + k * 1.9f) - 0.4f, -0.2f, 1.2f, l * (1.5f + k * 1.9f) + 0.4f, 0.2f, 1.6f, AZUL3);
            return p;
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float barril = acao(t, 12f, 2.6f, 6f);
            float rola = barril < 0 ? 0f : 360f * suave(barril);
            float w = t * (float) (Math.PI * 2 / 3.5);
            float[] r = mul(raiz, T(0, 0, 4f), RZ(rola));
            d.parte(frente, r);
            float[] mm = mul(r, RX(6f * sen(w)));
            d.parte(meio, mm);
            float[] rr = mul(mm, giro(rabo, 9f * sen(w - 0.9f), 0, 0));
            d.parte(rabo, rr);
            d.parte(cauda, mul(rr, giro(cauda, 18f * sen(w - 1.8f), 0, 0)));
            d.parte(finD, mul(r, giro(finD, 8f * sen(w + 0.5f), 0, -18f * sen(w))));
            d.parte(finE, mul(r, giro(finE, 8f * sen(w + 0.5f), 0, 18f * sen(w))));
            float jato = acao(t, 7f, 2f, 0f);
            if (jato >= 0f)
                for (int i = 0; i < 10; i++) {
                    float q = fr(jato * 2f + i / 10f);
                    ponto(d, r, (rnd(i, 33) - 0.5f) * (1f + q * 4f), 3.4f + q * 8f - q * q * 3f, 5.4f + (rnd(i, 34) - 0.5f) * q * 3f, 0.45f, 0xE6F4FF, (1f - q) * 0.85f, false);
                }
            if (barril >= 0f)
                for (int k = 0; k < 2; k++) {
                    float q = fr(barril * 1.5f + k * 0.5f);
                    anel(d, mul(r, T(0, 0, 11f + q * 6f), RX(90)), 2f + q * 8f, 0, 18, 0.3f, 0xDDEEFF, (1f - q) * 0.7f);
                }
            for (int i = 0; i < 3; i++) {
                float q = fr(t * 0.05f + i / 3f);
                d.parte(nuvem, mul(raiz, T((rnd(i, 51) - 0.5f) * 14f, -7f - rnd(i, 52) * 3f, 16f - q * 32f), S(0.8f + 0.4f * sino(q))));
            }
        }
    }

    /** Morcego vampiro: voo agitado, asas com dedos que dobram, capa balancando e de vez em quando fica de cabeca pra baixo */
    static final class Morcego extends Bicho {
        Parte corpo, cabeca, capa;
        Parte[] bracoD = new Parte[2], bracoE = new Parte[2];
        static final int PELO = 0x2A2230, PELO2 = 0x3A2E44, PELO3 = 0x4A3C56, CAPA = 0x15121A, CAPA2 = 0xA0182A, MEMB = 0x4A3A58, MEMB2 = 0x3A2C46, OSSO = 0x241C2C;

        Morcego() { E = 0.8f; lx = -16f; ly = 28f; lz = -2f; giroCartao = -15f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            rb(c, 0, 0, 0, 4.0f, 5.0f, 3.4f, PELO, 0.9f);
            rb(c, 0, 1.0f, 1.3f, 3.4f, 2.4f, 1.2f, PELO3, 0.5f);
            rb(c, 0, -1.2f, 1.2f, 2.8f, 2.0f, 1.0f, PELO2, 0.4f);
            rb(c, 0, 2.1f, 1.85f, 0.9f, 0.9f, 0.2f, 0xE3B23C, 0.15f);
            bx(c, 0, 2.1f, 1.98f, 0.4f, 0.4f, 0.1f, 0xE0103A | BRILHO);
            for (int l = -1; l <= 1; l += 2) {
                c.seg(new float[]{l * 0.8f, -2.4f, 0}, new float[]{l * 0.9f, -3.4f, 0.2f}, 0.5f, PELO2);
                unhas(c, l * 0.9f, -3.5f, 0.3f, 0.8f, 2, 0.5f, 0xC8C0D0);
            }
            Parte h = cabeca = new Parte(0, 2.4f, 0.2f);
            rb(h, 0, 4.0f, 0.2f, 4.2f, 3.6f, 3.6f, PELO, 0.9f);
            rb(h, 0, 3.4f, 2.1f, 1.8f, 1.4f, 1.0f, PELO2, 0.3f);
            bxm(h, M(0, 4.15f, 2.62f, 0, 0, 45), 0.7f, 0.7f, 0.15f, 0x5A3A4A);
            for (int l = -1; l <= 1; l += 2) {
                olhoZ(h, l * 0.9f, 4.6f, 2.05f, 0.75f, 0.65f, 0xFF2A2A | BRILHO, 0x3A0000, 0.22f, 0.45f);
                h.bloco(M(l * 0.95f, 5.15f, 2.02f, 0, 0, l * 18), -0.5f, -0.12f, 0, 0.5f, 0.12f, 0.12f, PELO2);
                bx(h, l * 0.45f, 2.55f, 2.45f, 0.3f, 0.7f, 0.3f, 0xFFFFFF);
                float[] o = M(l * 1.5f, 6.9f, 0.2f, 0, 0, -l * 14);
                rbm(h, o, 1.5f, 3.4f, 0.6f, PELO, 0.2f);
                h.bloco(mul(o, T(0, -0.2f, 0.3f)), -0.45f, -1.2f, 0, 0.45f, 1.2f, 0.1f, 0xC86A8A);
                h.bloco(mul(o, T(0, -0.2f, 0.36f)), -0.06f, -1.0f, 0, 0.06f, 1.0f, 0.08f, 0x9A4A6A);
            }
            bx(h, 0, 2.85f, 2.62f, 1.2f, 0.1f, 0.1f, 0x150A10);
            Parte cp = capa = new Parte(0, 2.4f, -1.8f);
            rb(cp, 0, -0.6f, -2.0f, 5.6f, 6.4f, 0.5f, CAPA, 0.2f);
            bx(cp, 0, -0.6f, -1.72f, 5.0f, 5.8f, 0.1f, CAPA2);
            for (int k = -1; k <= 1; k++) bxm(cp, M(k * 1.8f, -3.9f, -2.0f, 0, 0, 45), 1.3f, 1.3f, 0.5f, CAPA);
            for (int l = -1; l <= 1; l += 2) {
                float[] m = M(l * 1.6f, 3.4f, -1.5f, -l * 25, -15, 0);
                cp.bloco(m, -1.4f, -0.2f, -0.15f, 1.4f, 2.6f, 0.15f, CAPA);
                cp.bloco(m, -1.25f, -0.1f, 0.15f, 1.25f, 2.4f, 0.22f, CAPA2);
            }
            montarAsa(bracoD, -1);
            montarAsa(bracoE, 1);
        }

        private static void montarAsa(Parte[] a, int l) {
            Parte b = a[0] = new Parte(l * 2.0f, 1.5f, 0), m = a[1] = new Parte(l * 5.6f, 2.8f, -0.2f);
            b.seg(new float[]{l * 2.0f, 1.5f, 0}, new float[]{l * 5.6f, 2.8f, -0.2f}, 0.65f, OSSO);
            b.bloco(I(), Math.min(l * 2.0f, l * 5.6f), -1.6f, -0.45f, Math.max(l * 2.0f, l * 5.6f), 2.4f, -0.2f, MEMB);
            float[] pu = {l * 5.6f, 2.8f, -0.2f};
            float[][] dedos = {{l * 11.5f, 1.8f, -0.6f}, {l * 10f, -1.6f, -0.6f}, {l * 6.8f, -3.0f, -0.4f}};
            for (float[] f : dedos) m.seg(pu, f, 0.42f, OSSO);
            m.seg(pu, new float[]{l * 6.0f, 3.8f, 0.2f}, 0.35f, OSSO);
            m.bloco(M(l * 8.6f, 0.7f, -0.45f, 0, 0, l * 8), -2.8f, -2.0f, -0.12f, 2.8f, 1.6f, 0.12f, MEMB);
            m.bloco(M(l * 7.4f, -1.4f, -0.4f, 0, 0, l * 35), -1.7f, -1.5f, -0.12f, 1.7f, 1.2f, 0.12f, MEMB2);
            m.bloco(M(l * 10.4f, 0.4f, -0.5f, 0, 0, l * 40), -1.0f, -0.9f, -0.1f, 1.0f, 0.6f, 0.1f, MEMB2);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float pend = acao(t, 9f, 2.8f, 3f), p = plato(pend, 0.18f, 0.18f);
            float[] r = mul(raiz, T((1.2f * sen(t * 3.1) + 0.6f * sen(t * 7.3)) * (1f - p), (1.0f * sen(t * 4.7)) * (1f - p) + 2f * p, 0),
                    RZ(180f * p + 6f * sen(t * 2.3) * (1f - p) + 5f * sen(t * 2) * p));
            d.parte(corpo, r);
            d.parte(cabeca, mul(r, giro(cabeca, 6f * sen(t * 1.7), 25f * sen(t * 0.9) * (1f - p), 0)));
            d.parte(capa, mul(r, giro(capa, -10f * sen(t * 3) * (1f - p) - 8f * p, 0, 4f * sen(t * 2.2))));
            float f = t * 13f;
            float bate = (10f + 42f * sen(f)) * (1f - p) - 70f * p, mao = (8f + 36f * sen(f - 0.8f)) * (1f - p) - 40f * p;
            float dobra = 25f * Math.max(0f, -sen(f)) * (1f - p) + 75f * p;
            for (int l = -1; l <= 1; l += 2) {
                Parte[] a = l < 0 ? bracoD : bracoE;
                float[] b = mul(r, giro(a[0], 0, l * 20f * p, -l * bate));
                d.parte(a[0], b);
                d.parte(a[1], mul(b, giro(a[1], 0, l * dobra, -l * mao)));
            }
            if (p > 0.5f)
                for (int l = -1; l <= 1; l += 2) ponto(d, r, l * 0.9f, 4.6f, 2.3f, 0.35f + 0.15f * sen(t * 8), 0xFF2A2A, 0.6f, true);
        }
    }

    /** Gato astral: cauda de galaxia, planetinha orbitando, orelhas que mexem, piscada lenta, espreguica e lambe a pata */
    static final class GatoAstral extends Bicho {
        Parte corpo, cabeca, orelhaD, orelhaE, palpebras, boca, pataD, pataE, gomoRoxo, gomoNoite, planeta;
        static final int ROXO = 0x6B4BC8, ROXO2 = 0x9C82F0, ESCURO = 0x4A3496, ROSA = 0xF27AB8, NOITE = 0x1B1446, ESTRELA = 0xFFE07A | BRILHO;

        GatoAstral() { E = 0.85f; lx = -17f; ly = 22f; lz = -2f; giroCartao = -30f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            rb(c, 0, 2.6f, -0.5f, 5.6f, 4.4f, 8.2f, ROXO, 1.4f);
            rb(c, 0, 2.8f, 3.3f, 4.4f, 3.6f, 1.4f, ROXO2, 0.6f);
            rb(c, 0, 0.6f, -0.2f, 4.2f, 0.6f, 6.4f, ROXO2, 0.2f);
            for (int k = 0; k < 3; k++) bx(c, 0, 4.82f, 0.4f - k * 2f, 3.8f, 0.1f, 0.55f, ESCURO);
            for (int l = -1; l <= 1; l += 2) rb(c, l * 2.3f, 1.6f, -2.6f, 1.8f, 2.8f, 3.6f, ROXO, 0.7f);
            float[][] est = {{1.5f, 3.4f}, {-0.6f, 4.0f}, {-2.4f, 2.8f}, {-3.4f, 3.8f}};
            for (int i = 0; i < est.length; i++) {
                bx(c, 2.82f, est[i][1], est[i][0], 0.08f, 0.35f, 0.35f, LUZ);
                if (i > 0) {
                    float z0 = est[i - 1][0], y0 = est[i - 1][1], z1 = est[i][0], y1 = est[i][1];
                    float len = (float) Math.sqrt((z1 - z0) * (z1 - z0) + (y1 - y0) * (y1 - y0));
                    float ang = (float) Math.toDegrees(Math.atan2(y1 - y0, z1 - z0));
                    c.bloco(mul(T(2.8f, (y0 + y1) / 2f, (z0 + z1) / 2f), RX(-ang)), -0.05f, -0.05f, -len / 2f, 0.05f, 0.05f, len / 2f, 0xBFA8FF | BRILHO);
                }
            }
            rb(c, 0, 4.3f, 2.6f, 4.6f, 0.6f, 3.6f, 0x2A1A6A, 0.2f);
            bx(c, -0.15f, 3.6f, 4.5f, 0.3f, 0.9f, 0.15f, ESTRELA);
            bx(c, 0.15f, 3.95f, 4.5f, 0.3f, 0.3f, 0.15f, ESTRELA);
            bx(c, 0.15f, 3.25f, 4.5f, 0.3f, 0.3f, 0.15f, ESTRELA);
            pataD = pata(-1);
            pataE = pata(1);
            Parte h = cabeca = new Parte(0, 4.2f, 2.6f);
            rb(h, 0, 5.6f, 3.6f, 5.2f, 4.4f, 4.2f, ROXO, 1.1f);
            for (int l = -1; l <= 1; l += 2) {
                rb(h, l * 2.4f, 4.8f, 3.9f, 1.4f, 2.0f, 2.6f, ROXO2, 0.5f);
                h.seg(new float[]{l * 2.8f, 4.4f, 3.8f}, new float[]{l * 3.6f, 4.0f, 3.2f}, 0.7f, ROXO2);
                olhoZ(h, l * 1.2f, 6.1f, 5.72f, 1.2f, 1.3f, 0x7DF9FF | BRILHO, NOITE, 0.45f, 1.15f);
                bx(h, l * 1.35f, 5.7f, 5.92f, 0.15f, 0.15f, 0.05f, LUZ);
                h.bloco(M(l * 0.35f, 4.35f, 6.02f, 0, 0, l * 30), -0.3f, -0.06f, 0, 0.3f, 0.06f, 0.06f, 0x3A1A5A);
                for (int k = 0; k < 2; k++) bx(h, l * 2.8f, 4.85f - k * 0.35f, 5.6f, 2.0f, 0.1f, 0.1f, 0xE6E0FF);
            }
            rb(h, 0, 4.7f, 5.6f, 2.4f, 1.5f, 0.8f, ROXO2, 0.4f);
            bx(h, 0, 5.1f, 6.02f, 0.6f, 0.45f, 0.1f, ROSA);
            bx(h, 0, 7.45f, 5.72f, 0.9f, 0.3f, 0.12f, ESTRELA);
            bx(h, 0, 7.45f, 5.72f, 0.3f, 0.9f, 0.12f, ESTRELA);
            orelhaD = orelha(-1);
            orelhaE = orelha(1);
            Parte pp = palpebras = new Parte(0, 0, 0);
            for (int l = -1; l <= 1; l += 2) bx(pp, l * 1.2f, 6.1f, 5.86f, 1.35f, 1.45f, 0.12f, ROXO);
            Parte bo = boca = new Parte(0, 4.6f, 5.2f);
            rb(bo, 0, 4.1f, 5.4f, 1.6f, 0.9f, 1.2f, 0x2A0E3A, 0.2f);
            bx(bo, 0, 3.75f, 5.6f, 0.9f, 0.2f, 0.9f, ROSA);
            Parte g0 = gomoRoxo = new Parte(0, 0, 0);
            rb(g0, 0, 0, 0, 2, 2, 2, ROXO, 0.45f);
            Parte g = gomoNoite = new Parte(0, 0, 0);
            rb(g, 0, 0, 0, 2, 2, 2, NOITE, 0.45f);
            bx(g, 0.5f, 1.02f, 0.3f, 0.4f, 0.06f, 0.4f, LUZ);
            bx(g, -1.02f, -0.3f, -0.4f, 0.06f, 0.35f, 0.35f, 0xBFA8FF | BRILHO);
            bx(g, 0.2f, -0.4f, 1.02f, 0.3f, 0.3f, 0.06f, 0x7DF9FF | BRILHO);
            Parte pl = planeta = new Parte(0, 0, 0);
            rb(pl, 0, 0, 0, 1.6f, 1.6f, 1.6f, 0x5AC8FF, 0.5f);
            bx(pl, 0.3f, 0.5f, 0.3f, 0.6f, 0.4f, 1.0f, 0x8AE0FF);
            for (int k = 0; k < 4; k++) pl.bloco(mul(RZ(20), RY(k * 90)), -1.7f, -0.06f, 1.4f, 1.7f, 0.06f, 1.7f, ESTRELA);
        }

        private static Parte pata(int l) {
            Parte p = new Parte(l * 1.3f, 1.4f, 2.6f);
            rb(p, l * 1.3f, 0.6f, 3.8f, 1.6f, 1.2f, 2.0f, ROXO2, 0.4f);
            bx(p, l * 1.3f, 0.55f, 4.82f, 0.55f, 0.45f, 0.08f, ROSA);
            for (int k = -1; k <= 1; k++) bx(p, l * 1.3f + k * 0.45f, 1.0f, 4.82f, 0.28f, 0.25f, 0.08f, ROSA);
            return p;
        }

        private static Parte orelha(int l) {
            Parte o = new Parte(l * 1.5f, 7.4f, 3.4f);
            float[] m = M(l * 1.5f, 8.2f, 3.4f, 0, 0, -l * 10);
            rbm(o, m, 1.7f, 2.0f, 0.8f, ROXO, 0.25f);
            o.bloco(mul(m, T(0, -0.1f, 0.4f)), -0.5f, -0.7f, 0, 0.5f, 0.6f, 0.1f, ROXO2);
            bxm(o, mul(m, T(0, 1.15f, 0)), 0.35f, 0.4f, 0.35f, LUZ);
            return o;
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float esp = acao(t, 9f, 3.2f, 2f);
            float estica = esp < 0 ? 0f : plato(esp / 0.45f, 0.3f, 0.3f) * (esp < 0.45f ? 1f : 0f);
            float lambe = esp < 0.5f ? 0f : plato((esp - 0.5f) / 0.5f, 0.2f, 0.2f);
            float[] r = mul(raiz, RX(10f * estica), RZ(4f * sen(t * 0.8) * (1f - estica)));
            d.parte(corpo, r);
            d.parte(pataD, mul(r, T(0, 0, 2f * estica), giro(pataD, -70f * lambe, 0, 10f * lambe)));
            d.parte(pataE, mul(r, T(0, 0, 2f * estica), giro(pataE, 0, 0, 0)));
            float[] h = mul(r, giro(cabeca, -20f * estica + 25f * lambe, 15f * sen(t * 0.5) * (1f - estica - lambe) - 15f * lambe, 10f * lambe));
            d.parte(cabeca, h);
            float od = sino(acao(t, 3.7f, 0.25f, 0f)), oe = sino(acao(t, 4.9f, 0.25f, 1.5f));
            d.parte(orelhaD, mul(h, giro(orelhaD, 0, 0, -30f * od)));
            d.parte(orelhaE, mul(h, giro(orelhaE, 0, 0, 30f * oe)));
            if (acao(t, 5f, 0.6f, 0.7f) >= 0f || estica > 0.4f || lambe > 0.4f) d.parte(palpebras, h);
            if (estica > 0.2f || lambe > 0.3f) d.parte(boca, mul(h, giro(boca, 25f * estica + 8f * lambe, 0, 0)));
            float[][] p = new float[12][];
            for (int j = 0; j < 12; j++) {
                float u = j / 11f;
                double a = t * 1.2 + u * 4.5;
                float rr = 0.4f + u * 4f;
                p[j] = new float[]{rr * cos(a), 3f + u * 5f + 0.6f * sen(t * 2 + u * 3), -4.5f - u * 2.5f + rr * sen(a) * 0.6f};
            }
            corrente(d, r, gomoRoxo, java.util.Arrays.copyOfRange(p, 0, 4), 0.9f, 0.85f);
            corrente(d, r, gomoNoite, java.util.Arrays.copyOfRange(p, 3, 12), 0.85f, 0.45f);
            float[] ponta = p[11];
            for (int i = 0; i < 6; i++) {
                double a = t * 2.5 + i * Math.PI / 3;
                ponto(d, r, ponta[0] + 1.8f * cos(a), ponta[1] + 0.6f * sen(a * 2), ponta[2] + 1.8f * sen(a), 0.22f,
                        i % 2 == 0 ? 0xFFFFFF : 0xFFE07A, 0.5f + 0.5f * sen(t * 5 + i), true);
            }
            double ap = t * 0.8;
            d.parte(planeta, mul(raiz, T(7f * sen(ap), 6f + 1.5f * sen(ap * 2), 7f * cos(ap) * 0.8f), RY(t * 40f)));
            for (int i = 0; i < 6; i++) {
                float q = fr(t * 0.45f + rnd(i, 61));
                ponto(d, raiz, (rnd(i, 62) - 0.5f) * 16f, rnd(i, 63) * 12f, (rnd(i, 64) - 0.5f) * 10f, 0.2f, 0xFFFFFF, sino(q), true);
            }
        }
    }

    /** Serpente de raio: corpo eletrico que treme e acelera, arcos entre os gomos e o relampago que cai no chao */
    static final class Raio extends Serpente {
        float agora;

        Raio() { N = 24; E = 0.45f; raio = 14f; altura = 22f; periodo = 6f; sobeDesce = 3f; passo = 1.4f; }

        @Override
        void montar() {
            Parte g = gomo = new Parte(0, 0, 0);
            rb(g, 0, 0, 0, 2, 2, 2, 0x8FD8FF | BRILHO, 0.5f);
            bx(g, 0, 0, 0, 1.0f, 2.06f, 1.0f, LUZ);
            bxm(g, M(0, 1.1f, 0, 0, -30, 0), 0.4f, 0.9f, 0.4f, 0xFFF6A0 | BRILHO);
            Parte h = cabeca = new Parte(0, 0, 0);
            rb(h, 0, 0.2f, 1.4f, 2.6f, 2.0f, 3.6f, 0x8FD8FF | BRILHO, 0.4f);
            bxm(h, M(0, 0.1f, 3.4f, 0, 0, 45), 1.8f, 1.8f, 1.4f, 0xBFEAFF | BRILHO);
            for (int l = -1; l <= 1; l += 2) {
                bx(h, l * 1.32f, 0.6f, 2.2f, 0.15f, 0.5f, 0.9f, 0xFFF6A0 | BRILHO);
                h.seg(new float[]{l * 0.8f, 1.0f, 0.6f}, new float[]{l * 1.4f, 2.2f, -0.2f}, 0.45f, 0xFFF6A0 | BRILHO);
                h.seg(new float[]{l * 1.4f, 2.2f, -0.2f}, new float[]{l * 1.0f, 2.8f, -1.0f}, 0.4f, 0xFFF6A0 | BRILHO);
                h.seg(new float[]{l * 1.0f, 2.8f, -1.0f}, new float[]{l * 1.6f, 3.8f, -1.8f}, 0.3f, LUZ);
            }
            Parte j = mandibula = new Parte(0, -0.5f, 0.4f);
            rb(j, 0, -0.9f, 2.6f, 1.9f, 0.6f, 3.6f, 0x5AB8FF | BRILHO, 0.2f);
            for (int l = -1; l <= 1; l += 2) bx(j, l * 0.6f, -0.5f, 4.0f, 0.25f, 0.45f, 0.25f, LUZ);
            Parte k = cauda = new Parte(0, 0, 0);
            k.seg(new float[]{0, 0, 0}, new float[]{0.7f, 0.4f, 1.6f}, 0.6f, LUZ);
            k.seg(new float[]{0.7f, 0.4f, 1.6f}, new float[]{-0.5f, 0.2f, 2.8f}, 0.45f, 0xFFF6A0 | BRILHO);
            k.seg(new float[]{-0.5f, 0.2f, 2.8f}, new float[]{0.3f, 0.1f, 4.0f}, 0.3f, LUZ);
            k.seg(new float[]{0.7f, 0.4f, 1.6f}, new float[]{1.6f, 0.2f, 2.4f}, 0.3f, 0x8FD8FF | BRILHO);
        }

        @Override
        float tempo(float t) {
            return t + 1.1f * sen(t * 0.5);
        }

        @Override
        float[] caminho(double s, boolean cartao) {
            float[] p = super.caminho(s, cartao);
            int quadro = (int) (agora * 14);
            int i = (int) Math.floor(s * 7);
            p[1] += (rnd(i, quadro) - 0.5f) * 1.1f;
            p[0] += (rnd(i, quadro + 99) - 0.5f) * 0.8f;
            p[2] += (rnd(i, quadro + 7) - 0.5f) * 0.8f;
            return p;
        }

        @Override
        float aberta(float t) {
            float a = acao(t, 6f, 0.7f, 0f);
            return a < 0 ? 0f : 35f * sino(a);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t, boolean cartao) {
            agora = t;
            super.tudo(d, raiz, t, cartao);
        }

        @Override
        void extras(Destino d, float[] raiz, float[][] p, float t, boolean cartao) {
            int quadro = (int) (t * 10);
            for (int i = 0; i < 6; i++) {
                int s = 1 + (int) (rnd(i, quadro) * (N - 2));
                float[] a = p[s];
                float[] b = {a[0] + (rnd(i, quadro + 3) - 0.5f) * 5f, a[1] + (rnd(i, quadro + 4) - 0.5f) * 5f, a[2] + (rnd(i, quadro + 5) - 0.5f) * 5f};
                float[] m = {(a[0] + b[0]) / 2f + (rnd(i, quadro + 6) - 0.5f) * 1.5f, (a[1] + b[1]) / 2f, (a[2] + b[2]) / 2f};
                fio(d, raiz, a, m, 0.2f, 0xEAF8FF, 0.9f);
                fio(d, raiz, m, b, 0.16f, 0x9FE0FF, 0.8f);
            }
            for (int i = 0; i < N; i += 4) ponto(d, raiz, p[i][0], p[i][1], p[i][2], 1.0f * E * 2f, 0x8FD8FF, 0.18f, true);
            float rel = acao(t, 6f, 0.7f, 0f);
            if (rel >= 0f && !cartao) {
                float[] a = p[0];
                float[] ant = a;
                int sq = (int) (t * 20);
                for (int k = 1; k <= 8; k++) {
                    float u = k / 8f;
                    float[] b = {a[0] * (1f - u) + (rnd(k, sq) - 0.5f) * 3f * (1f - u * 0.5f), a[1] * (1f - u), a[2] * (1f - u) + (rnd(k, sq + 1) - 0.5f) * 3f};
                    fio(d, raiz, ant, b, 0.35f, 0xFFFFFF, 1f - rel * 0.6f);
                    if (k == 4) fio(d, raiz, b, new float[]{b[0] + 3f, b[1] - 2f, b[2] + 1f}, 0.2f, 0x9FE0FF, 0.8f);
                    ant = b;
                }
                for (int i = 0; i < 10; i++) {
                    double ang = i * Math.PI / 5;
                    ponto(d, raiz, a[0] * 0.05f + (1f + rel * 4f) * cos(ang), 0.3f, a[2] * 0.05f + (1f + rel * 4f) * sen(ang), 0.3f, 0xFFF6A0, 1f - rel, true);
                }
                for (int i = 0; i < N; i += 2) ponto(d, raiz, p[i][0], p[i][1], p[i][2], 0.9f, 0xFFFFFF, 0.35f * (1f - rel), true);
            }
        }
    }

    /** Tartaruga-ilha: nada com as nadadeiras, ilha com arvore que balanca, cachoeira, passarinho e se esconde no casco */
    static final class Tartaruga extends Bicho {
        Parte corpo, cabeca, arvore, passaro, asaPassaro;
        Parte[] nadadeiras = new Parte[4];
        static final int PELE = 0x5E9E4E, PELE2 = 0x4C8540, PELE3 = 0x7AB866, CASCO = 0x6B4A2B, CASCO2 = 0x4A3018, CASCO3 = 0x86603A;
        static final int GRAMA = 0x5DBB3F, GRAMA2 = 0x4AA838, TERRA = 0x8B5A2B, PEDRA = 0x8A8A8A;

        Tartaruga() { E = 0.75f; lx = -18f; ly = 20f; lz = -2f; giroCartao = -30f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            rb(c, 0, 2.2f, 0, 9.4f, 2.8f, 11.4f, CASCO, 0.9f);
            rb(c, 0, 1.15f, 0, 10.0f, 0.7f, 12.0f, CASCO2, 0.3f);
            rb(c, 0, 0.4f, 0, 7.6f, 1.0f, 9.2f, 0xD8C27A, 0.4f);
            for (int l = -1; l <= 1; l += 2)
                for (int k = 0; k < 3; k++) rb(c, l * 4.72f, 2.3f, -3.2f + k * 3.2f, 0.2f, 1.8f, 2.4f, CASCO3, 0.1f);
            for (int k = 0; k < 3; k++) rb(c, -2f + k * 2f, 2.3f, 5.72f, 1.6f, 1.6f, 0.2f, CASCO3, 0.1f);
            rb(c, 0, 4.0f, 0, 8.4f, 1.4f, 10.2f, TERRA, 0.5f);
            for (int i = 0; i < 8; i++) bx(c, (rnd(i, 81) - 0.5f) * 7f, 3.7f + rnd(i, 82) * 0.6f, 5.12f, 0.4f, 0.3f, 0.1f, 0x6E4522);
            rb(c, 0, 4.95f, 0, 8.6f, 0.6f, 10.4f, GRAMA, 0.3f);
            rb(c, -1.4f, 5.6f, -2.4f, 4.0f, 1.2f, 4.0f, GRAMA, 0.6f);
            for (int i = 0; i < 14; i++) bx(c, (rnd(i, 83) - 0.5f) * 7.6f, 5.4f, (rnd(i, 84) - 0.5f) * 9.4f, 0.25f, 0.5f, 0.25f, GRAMA2);
            rb(c, 3.4f, 5.4f, 3.0f, 1.6f, 1.0f, 1.4f, PEDRA, 0.3f);
            rb(c, 3.9f, 4.6f, 3.2f, 1.2f, 1.6f, 1.6f, 0x7A7A7A, 0.3f);
            rb(c, -2.8f, 5.4f, 3.0f, 1.0f, 0.6f, 1.0f, PEDRA, 0.2f);
            bx(c, 2.4f, 5.28f, 0.4f, 2.6f, 0.1f, 2.0f, 0x4AA8E8);
            float[][] flores = {{-2.6f, -0.4f, 0xFF5A8A}, {0.2f, 3.4f, 0xFFE04A}, {-0.8f, 1.2f, 0xFFFFFF}, {2.0f, -3.4f, 0xB070FF}};
            for (float[] f : flores) {
                bx(c, f[0], 5.6f, f[1], 0.12f, 0.8f, 0.12f, GRAMA2);
                bx(c, f[0], 6.05f, f[1], 0.5f, 0.3f, 0.5f, (int) f[2]);
            }
            bx(c, -2.9f, 5.55f, 1.8f, 0.25f, 0.6f, 0.25f, 0xF0E8D8);
            rb(c, -2.9f, 5.95f, 1.8f, 0.9f, 0.4f, 0.9f, 0xD83030, 0.15f);
            Parte a = arvore = new Parte(1.6f, 5.2f, -1.2f);
            rb(a, 1.6f, 7.0f, -1.2f, 1.0f, 4.0f, 1.0f, 0x6B4423, 0.2f);
            a.seg(new float[]{1.6f, 7.6f, -1.2f}, new float[]{2.8f, 8.6f, -0.4f}, 0.5f, 0x6B4423);
            rb(a, 1.6f, 9.6f, -1.2f, 4.6f, 1.8f, 4.6f, 0x3E9E3A, 0.6f);
            rb(a, 1.6f, 11.0f, -1.2f, 3.2f, 1.3f, 3.2f, 0x52B848, 0.5f);
            rb(a, 1.6f, 11.9f, -1.2f, 1.6f, 0.8f, 1.6f, 0x3E9E3A, 0.3f);
            rb(a, 3.0f, 9.0f, 0.1f, 1.6f, 1.2f, 1.6f, 0x52B848, 0.3f);
            bx(a, 3.2f, 8.8f, 1.0f, 0.5f, 0.5f, 0.5f, 0xE84A4A);
            bx(a, 0.2f, 9.2f, -0.2f, 0.5f, 0.5f, 0.5f, 0xE84A4A);
            Parte h = cabeca = new Parte(0, 2, 5.4f);
            rb(h, 0, 2.0f, 6.2f, 2.2f, 2.0f, 2.4f, PELE, 0.5f);
            rb(h, 0, 2.5f, 8.2f, 2.8f, 2.4f, 2.8f, PELE, 0.6f);
            rb(h, 0, 2.2f, 9.5f, 2.0f, 1.2f, 0.6f, PELE2, 0.3f);
            for (int l = -1; l <= 1; l += 2) {
                olhoX(h, l, l * 1.42f, 3.0f, 8.6f, 0.7f, 0.7f, 0x111111, -1, 0, 0);
                bx(h, l * 1.12f, 2.6f, 6.8f, 0.1f, 0.5f, 0.5f, PELE3);
                h.bloco(M(l * 0.5f, 1.75f, 9.8f, 0, 0, -l * 15), -0.4f, -0.06f, 0, 0.4f, 0.06f, 0.06f, PELE2);
            }
            bx(h, 0, 3.72f, 8.0f, 0.6f, 0.08f, 0.6f, PELE3);
            float[][] onde = {{-4.6f, 1.4f, 3.4f, 1}, {4.6f, 1.4f, 3.4f, 1}, {-4.0f, 1.2f, -4.4f, 0.7f}, {4.0f, 1.2f, -4.4f, 0.7f}};
            for (int i = 0; i < 4; i++) {
                float[] q = onde[i];
                int l = q[0] < 0 ? -1 : 1;
                Parte p = nadadeiras[i] = new Parte(q[0], q[1], q[2]);
                float[] m = M(q[0] + l * 1.6f * q[3], q[1], q[2], -l * 30, 0, 0);
                rbm(p, m, 4.8f * q[3], 0.7f, 2.0f * q[3], PELE, 0.25f);
                p.bloco(m, -0.8f * q[3], 0.35f, -0.4f, 0.2f * q[3], 0.4f, 0.4f, PELE3);
            }
            Parte pa = passaro = new Parte(0, 0, 0);
            rb(pa, 0, 0, 0, 0.8f, 0.8f, 1.3f, 0xF2F2F2, 0.25f);
            rb(pa, 0, 0.4f, 0.7f, 0.6f, 0.6f, 0.6f, 0xF2F2F2, 0.15f);
            bx(pa, 0, 0.35f, 1.15f, 0.2f, 0.2f, 0.4f, 0xF2A12E);
            Parte asp = asaPassaro = new Parte(0, 0.1f, 0);
            for (int l = -1; l <= 1; l += 2) asp.bloco(I(), l < 0 ? -1.4f : 0.3f, 0, -0.4f, l < 0 ? -0.3f : 1.4f, 0.12f, 0.4f, 0xDADADA);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float esc = acao(t, 10f, 2.2f, 5f), e = plato(esc, 0.15f, 0.3f);
            float[] r = mul(raiz, RX(2f * sen(t * 1.2)));
            d.parte(corpo, r);
            d.parte(arvore, mul(r, giro(arvore, 3f * sen(t * 1.1), 0, 4f * sen(t * 0.9))));
            d.parte(cabeca, mul(r, T(0, 0, -3.5f * e), giro(cabeca, 6f * sen(t * 0.9) * (1f - e), 18f * sen(t * 0.6) * (1f - e), 0)));
            float rema = sen(t * 2);
            for (int i = 0; i < 4; i++) {
                int l = i % 2 == 0 ? -1 : 1;
                float ang = i < 2 ? 30f * rema : 22f * sen(t * 2 + 1.5);
                d.parte(nadadeiras[i], mul(r, giro(nadadeiras[i], 0, l * ang * (1f - e * 0.7f), l * 10f * Math.max(0f, rema))));
            }
            for (int i = 0; i < 8; i++) {
                float q = fr(t * 0.9f + i / 8f);
                float x = 3.7f + q * 1.6f, y = 5.2f - q * q * 9f;
                ponto(d, r, x, y, 0.4f + (rnd(i, 85) - 0.5f) * 0.8f, 0.3f + q * 0.15f, q < 0.6f ? 0x6EC0FF : 0xDDF2FF, 0.85f - q * 0.5f, false);
            }
            for (int i = 0; i < 3; i++) {
                float q = fr(t * 1.2f + i / 3f);
                ponto(d, r, 5.0f + (rnd(i, 86) - 0.5f) * 2f, -4.2f + q * 1.5f, 0.4f + (rnd(i, 87) - 0.5f) * 2f, 0.6f * q, 0xFFFFFF, 0.5f * (1f - q), false);
            }
            double ap = t * 1.1;
            float[] pa = mul(r, T(1.6f + 4.5f * sen(ap), 12.5f + 0.6f * sen(t * 3), -1.2f + 4.5f * cos(ap)), RY((float) Math.toDegrees(ap) + 90f), RZ(-20f));
            d.parte(passaro, pa);
            d.parte(asaPassaro, mul(pa, RZ(35f * sen(t * 16))));
            float folha = fr(t * 0.2f);
            ponto(d, r, 1.6f + 3f * folha + sen(t * 3) * 0.6f, 9.6f - folha * 12f, -1.2f + sen(t * 2) * 1.5f, 0.3f, 0x52B848, 1f - folha, false);
            for (int i = 0; i < 4; i++) {
                float q = fr(t * 0.15f + i / 4f);
                for (int b = 0; b < 3; b++)
                    ponto(d, raiz, -9f + q * 18f + b * 1.2f, -2.4f + (b == 1 ? 0.5f : 0f), (rnd(i, 41) - 0.5f) * 8f, 0.9f, 0xFFFFFF, 0.5f * sino(q), false);
            }
        }
    }

    /** Abelha rainha mecanica: olhos de favo, mandibulas que batem, engrenagens girando, asas de vitral e a "danca do 8" */
    static final class Abelha extends Bicho {
        Parte corpo, cabeca, mandD, mandE, engrenagem, antena, asaD, asaE;
        static final int OURO = 0xE0B040, OURO2 = 0xC8942A, OURO3 = 0xF2CC66, BRONZE = 0x5A4520, BRONZE2 = 0x7A5E30, ACO = 0xB8BCC8;

        Abelha() { E = 0.95f; lx = -16f; ly = 26f; lz = -2f; giroCartao = -30f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            rb(c, 0, 1.2f, 1.4f, 3.8f, 3.6f, 3.4f, OURO2, 0.7f);
            bx(c, 0, 1.2f, 1.4f, 3.9f, 0.12f, 3.5f, BRONZE);
            for (int l = -1; l <= 1; l += 2)
                for (int k = 0; k < 2; k++) bx(c, l * 1.96f, 2.3f - k * 2.2f, 0.4f + k * 2f, 0.1f, 0.25f, 0.25f, ACO);
            float[] lg = {4.4f, 4.0f, 3.4f, 2.6f}, al = {3.8f, 3.5f, 3.0f, 2.2f};
            for (int k = 0; k < 4; k++) {
                rb(c, 0, 0.6f - k * 0.35f, -1.6f - k * 1.5f, lg[k], al[k], 1.6f, k % 2 == 0 ? OURO : BRONZE, 0.55f);
                if (k % 2 == 0) for (int l = -1; l <= 1; l += 2) bx(c, l * lg[k] * 0.5f, 0.6f - k * 0.35f, -1.6f - k * 1.5f, 0.1f, 0.3f, 0.3f, ACO);
            }
            c.seg(new float[]{0, -0.6f, -7.2f}, new float[]{0, -1.4f, -9.0f}, 0.55f, ACO);
            bx(c, 0, -1.45f, -9.1f, 0.3f, 0.3f, 0.3f, 0x6FF2FF | BRILHO);
            for (int l = -1; l <= 1; l += 2)
                for (int k = 0; k < 3; k++) {
                    float[] a = {l * 1.2f, -0.2f, 2.2f - k * 1.0f}, b = {l * 2.2f, -1.2f, 2.5f - k * 1.1f}, e = {l * 2.4f, -2.4f, 2.8f - k * 1.2f};
                    c.seg(a, b, 0.35f, BRONZE2);
                    c.seg(b, e, 0.28f, BRONZE);
                }
            Parte h = cabeca = new Parte(0, 1.4f, 3.0f);
            rb(h, 0, 1.4f, 4.2f, 3.4f, 3.0f, 2.6f, OURO, 0.6f);
            for (int l = -1; l <= 1; l += 2)
                for (int a = 0; a < 2; a++)
                    for (int b = 0; b < 3; b++)
                        bx(h, l * 1.74f, 0.9f + b * 0.55f, 3.7f + a * 0.6f + (b % 2) * 0.3f, 0.12f, 0.45f, 0.5f, (a + b) % 2 == 0 ? 0x6FF2FF | BRILHO : 0x3AC8E8 | BRILHO);
            for (int k = 0; k < 3; k++) bx(h, 0, 0.5f + k * 0.35f, 5.52f, 1.4f, 0.15f, 0.1f, BRONZE);
            rb(h, 0, 3.15f, 4.2f, 2.6f, 0.5f, 2.2f, OURO2, 0.15f);
            for (int k = -2; k <= 2; k++) bx(h, k * 0.55f, 3.6f + (k == 0 ? 0.3f : 0f), 5.1f, 0.3f, 0.6f + (k == 0 ? 0.6f : 0f), 0.3f, 0xFFD84A | BRILHO);
            bx(h, 0, 3.3f, 5.33f, 0.5f, 0.5f, 0.1f, 0xE0306A | BRILHO);
            mandD = new Parte(-0.5f, 0.2f, 5.2f);
            mandD.seg(new float[]{-0.5f, 0.2f, 5.2f}, new float[]{-0.2f, -0.3f, 6.1f}, 0.35f, BRONZE2);
            mandE = new Parte(0.5f, 0.2f, 5.2f);
            mandE.seg(new float[]{0.5f, 0.2f, 5.2f}, new float[]{0.2f, -0.3f, 6.1f}, 0.35f, BRONZE2);
            Parte an = antena = new Parte(0, 0, 0);
            an.seg(new float[]{0, 0, 0}, new float[]{0, 1.2f, 0.6f}, 0.28f, BRONZE);
            bx(an, 0, 1.2f, 0.6f, 0.4f, 0.4f, 0.4f, BRONZE2);
            an.seg(new float[]{0, 1.2f, 0.6f}, new float[]{0, 1.8f, 1.8f}, 0.22f, BRONZE);
            bx(an, 0, 1.8f, 1.85f, 0.5f, 0.5f, 0.5f, 0x6FF2FF | BRILHO);
            Parte g = engrenagem = new Parte(0, 0, 0);
            bx(g, 0, 0, 0, 2.4f, 2.4f, 0.4f, OURO3);
            for (int k = 0; k < 8; k++) bxm(g, mul(RZ(k * 45), T(0, 1.5f, 0)), 0.6f, 0.7f, 0.4f, OURO3);
            bx(g, 0, 0, 0, 0.8f, 0.8f, 0.5f, BRONZE);
            asaD = asaFrame(-1);
            asaE = asaFrame(1);
        }

        private static Parte asaFrame(int l) {
            Parte af = new Parte(0, 0, 0);
            af.seg(new float[]{0, 0, 0}, new float[]{l * 6.4f, 0.2f, 0.6f}, 0.2f, ACO);
            af.seg(new float[]{l * 6.4f, 0.2f, 0.6f}, new float[]{l * 5.4f, 0.1f, -1.6f}, 0.18f, ACO);
            af.seg(new float[]{l * 5.4f, 0.1f, -1.6f}, new float[]{0, 0, -0.8f}, 0.18f, ACO);
            af.seg(new float[]{l * 0.5f, 0.05f, -0.2f}, new float[]{l * 5.2f, 0.15f, -0.4f}, 0.12f, BRONZE2);
            return af;
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float danca = acao(t, 8f, 2.6f, 3f), dn = plato(danca, 0.1f, 0.1f);
            float dx = 0f, dz = 0f;
            if (danca >= 0f) {
                double a = danca * Math.PI * 4;
                dx = 3.5f * sen(a) * dn;
                dz = 2.5f * sen(a * 2) * dn;
            }
            float dash = sino(acao(t, 3.3f, 0.4f, 0.5f));
            float[] r = mul(raiz, T(dx + 0.3f * sen(t * 23) + 2.5f * dash, 0.5f * sen(t * 3) + 0.2f * sen(t * 31), dz),
                    RY(dn * 25f * sen(t * 6)), RZ(-15f * dash));
            d.parte(corpo, mul(r, RY(dn * 12f * sen(t * 30))));
            float[] h = mul(r, giro(cabeca, 6f * sen(t * 1.4), 10f * sen(t * 0.8), 0));
            d.parte(cabeca, h);
            float clack = 12f * Math.abs(sen(t * 7));
            d.parte(mandD, mul(h, giro(mandD, 0, -clack, 0)));
            d.parte(mandE, mul(h, giro(mandE, 0, clack, 0)));
            for (int l = -1; l <= 1; l += 2) {
                d.parte(antena, mul(h, T(l * 0.6f, 2.8f, 5.0f), RZ(-l * 15f + 8f * sen(t * 3 + l)), RX(-10f + 6f * sen(t * 2.4 + l))));
                d.parte(engrenagem, mul(r, T(l * 1.95f, 1.3f, 1.3f), RY(90), RZ(l * t * 140f)));
                for (int a = 0; a < 2; a++) {
                    float ang = l * (15f + 45f * sen(t * 40 + a));
                    float[] m = mul(r, T(l * 1.1f, 2.9f, 1.4f - a * 1.6f), RY(l * (12f + a * 25f)), RZ(ang), S3(1f, 1f, 1f - a * 0.25f));
                    d.parte(l < 0 ? asaD : asaE, m);
                    d.caixa(m, l < 0 ? -5.9f : 0.2f, -0.04f, -1.3f, l < 0 ? -0.2f : 5.9f, 0.04f, 0.4f, 0xCDEFFF, 0.4f, false);
                }
            }
            d.parte(engrenagem, mul(r, T(0, 2.85f, -3.2f), RX(90), RZ(-t * 110f), S(0.8f)));
            if (danca >= 0f)
                for (int i = 0; i < 6; i++) {
                    float q = fr(t * 1.5f + i / 6f);
                    ponto(d, raiz, dx + (rnd(i, 91) - 0.5f) * 3f, -1f - q * 6f, dz + (rnd(i, 92) - 0.5f) * 3f, 0.3f, 0xFFC83A, (1f - q) * dn, true);
                }
        }
    }

    // =====================================================================
    // ANIMAIS COM TOQUE ESPECIAL
    // =====================================================================

    /** Leao de fogo: anda rondando, juba de chamas em camadas, cauda em brasa e o rugido que espalha fogo */
    static final class LeaoFogo extends Andador {
        Parte corpo, cabeca, mandibula, gomoRabo, tufo;
        Parte[][] pernas = new Parte[4][];
        static final int PELO = 0xD9822B, PELO2 = 0xB8661E, PELO3 = 0xE8A04A, BARRIGA = 0xEBB36A, FOCINHO = 0xF2CC8A;
        static final int FOGO1 = 0xFF4A10 | BRILHO, FOGO2 = 0xFF9A1A | BRILHO, FOGO3 = 0xFFE04A | BRILHO;

        LeaoFogo() { E = 0.8f; lx = -15f; lz = 1f; giroCartao = -32f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            fuso(c, 0, 6.2f, -5.5f, 5f, new float[]{3.8f, 4.6f, 5.0f, 5.4f, 5.8f}, new float[]{3.8f, 4.4f, 4.8f, 5.2f, 5.6f},
                    new float[]{0.5f, 0.2f, 0, 0.1f, 0.3f}, PELO, 0.9f);
            for (int l = -1; l <= 1; l += 2) rb(c, l * 2.4f, 6.8f, 3.0f, 1.4f, 3.6f, 3.4f, PELO3, 0.5f);
            rb(c, 0, 3.9f, 0, 4.0f, 0.6f, 8.6f, BARRIGA, 0.2f);
            bx(c, 0, 8.75f, -1f, 2.0f, 0.1f, 7.0f, PELO2);
            float[][] onde = {{-1.8f, 3.6f}, {1.8f, 3.6f}, {-1.8f, -3.8f}, {1.8f, -3.8f}};
            for (int i = 0; i < 4; i++) {
                boolean tras = i >= 2;
                Parte[] p = pernas[i] = perna(onde[i][0], tras ? 4.8f : 4.6f, onde[i][1], tras ? 2.5f : 2.3f, 2.2f, tras ? 2.2f : 1.8f, 1.4f, PELO, PELO2, PELO, 1.9f, 0.7f, 2.3f, tras);
                unhas(p[1], onde[i][0], 0.35f, onde[i][1] + 1.2f, 1.6f, 3, 0.6f, 0xF4ECD8);
            }
            Parte h = cabeca = new Parte(0, 8f, 6f);
            rb(h, 0, 8.6f, 5.3f, 7.6f, 7.6f, 1.6f, FOGO1, 1.8f);
            for (int k = 0; k < 12; k++) {
                float[] m = mul(T(0, 8.6f, 5.7f), RZ(k * 30f), T(0, 3.7f, 0));
                rbm(h, m, 1.8f, 2.6f, 1.6f, k % 3 == 1 ? FOGO2 : FOGO1, 0.4f);
                bxm(h, mul(m, T(0, 1.6f, 0)), 0.9f, 1.2f, 0.9f, FOGO3);
            }
            for (int k = 0; k < 12; k++) {
                float[] m = mul(T(0, 8.6f, 6.3f), RZ(k * 30f + 15f), T(0, 2.9f, 0));
                rbm(h, m, 1.4f, 1.8f, 1.2f, FOGO2, 0.3f);
            }
            rb(h, 0, 8.6f, 7.4f, 4.4f, 4.2f, 3.6f, PELO, 0.8f);
            rb(h, 0, 9.9f, 8.8f, 3.6f, 0.7f, 1.0f, PELO2, 0.2f);
            rb(h, 0, 9.0f, 9.4f, 1.4f, 1.4f, 1.6f, PELO3, 0.3f);
            rb(h, 0, 7.7f, 9.6f, 2.8f, 1.8f, 1.8f, FOCINHO, 0.6f);
            rb(h, 0, 8.4f, 10.4f, 1.2f, 0.8f, 0.3f, 0x4A2418, 0.15f);
            for (int l = -1; l <= 1; l += 2) {
                olhoZ(h, l * 1.2f, 9.4f, 9.25f, 0.9f, 0.55f, FOGO3, 0x5A1A00, 0.3f, 0.5f);
                rb(h, l * 1.8f, 10.8f, 6.9f, 1.1f, 1.1f, 0.6f, PELO2, 0.25f);
                for (int k = 0; k < 3; k++) bx(h, l * (0.6f + k * 0.35f), 7.6f + (k % 2) * 0.3f, 10.52f, 0.15f, 0.15f, 0.06f, 0x6A3A1A);
            }
            Parte j = mandibula = new Parte(0, 7.0f, 8.4f);
            rb(j, 0, 6.6f, 9.4f, 2.2f, 0.7f, 1.8f, FOCINHO, 0.25f);
            bx(j, 0, 6.95f, 9.2f, 1.4f, 0.12f, 1.2f, 0xC83040);
            for (int l = -1; l <= 1; l += 2) {
                bx(j, l * 0.7f, 7.1f, 10.1f, 0.25f, 0.5f, 0.25f, 0xFFFFFF);
                bx(h, l * 0.7f, 6.95f, 10.2f, 0.25f, 0.55f, 0.25f, 0xFFFFFF);
            }
            gomoRabo = gomo(PELO, -1);
            Parte tf = tufo = new Parte(0, 0, 0);
            rb(tf, 0, 0, 0.6f, 1.6f, 1.8f, 1.8f, FOGO1, 0.4f);
            rb(tf, 0, 0.2f, 1.6f, 1.0f, 1.2f, 1.2f, FOGO3, 0.3f);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float rugido = acao(t, 8f, 2.2f, 3f), g = plato(rugido, 0.2f, 0.3f);
            float f = t * 4.4f * (1f - g);
            float[] r = mul(raiz, T(0, 0.3f * Math.abs(sen(f)) * (1f - g), 0), RX(6f * g), RZ(3f * sen(f) * (1f - g)));
            d.parte(corpo, r);
            float[] h = mul(r, giro(cabeca, -15f * g + 3f * sen(f * 2) * (1f - g), 10f * sen(t * 0.6) * (1f - g), 0), T(0, 0, 0.6f * g));
            float infla = 1f + 0.12f * g;
            d.parte(cabeca, mul(h, T(0, 8.6f, 5.7f), S(infla), T(0, -8.6f, -5.7f)));
            d.parte(mandibula, mul(h, giro(mandibula, 40f * g + 4f * sen(t * 1.3), 0, 0)));
            for (int i = 0; i < 4; i++) {
                float fase = f + (i == 0 || i == 3 ? 0f : (float) Math.PI);
                pernaDesenha(d, raiz, pernas[i], quadril(fase, 24f) * (1f - g) + (i < 2 ? 8f * g : 0f), joelho(fase, i < 2 ? 35f : -35f) * (1f - g));
            }
            float[][] p = new float[5][];
            for (int i = 0; i < 5; i++) {
                float q = i / 4f;
                p[i] = new float[]{1.6f * sen(t * 2.4 - q * 2) * q, 7.0f + q * 1.6f + 1.4f * q * q + 0.6f * sen(t * 1.7 - q * 2) * q, -5.5f - q * 6f};
            }
            corrente(d, r, gomoRabo, p, 0.5f, 0.42f);
            float[] tm = mul(r, olhando(p[3], p[4]));
            d.parte(tufo, tm);
            for (int i = 0; i < 18; i++) {
                double a = Math.toRadians(i * 20);
                float q = fr(t * 1.6f + rnd(i, 51));
                int cor = q < 0.35f ? 0xFFE04A : (q < 0.7f ? 0xFF9A1A : 0xFF4A10);
                float rr = 4.0f * infla;
                ponto(d, h, rr * (float) Math.sin(a), 8.6f + rr * (float) Math.cos(a) + q * 4.5f, 5.6f - q * 1.5f, 0.75f * (1f - q) + 0.2f, cor, 0.9f * (1f - q), true);
            }
            for (int i = 0; i < 4; i++) {
                float q = fr(t * 2f + i / 4f);
                ponto(d, tm, sen(t * 7 + i) * 0.4f, 0.4f + q * 3f, 1.0f, 0.6f * (1f - q) + 0.15f, q < 0.5f ? 0xFFB02A : 0xFF4A10, 1f - q, true);
            }
            if (rugido > 0.2f) {
                float u = (rugido - 0.2f) / 0.8f;
                float[] boca = mul(h, T(0, 7.4f, 10.6f));
                for (int i = 0; i < 16; i++) {
                    double a = i * 2.39996;
                    float rr = 0.5f + u * 3f;
                    ponto(d, boca, rr * cos(a) * 0.8f, rr * sen(a) * 0.6f, u * 12f, 0.7f * (1f - u) + 0.2f, i % 2 == 0 ? 0xFF9A1A : 0xFFE04A, 1f - u, true);
                }
                anel(d, mul(r, T(0, 0.3f, 4f)), 2f + u * 14f, 0, 20, 0.35f, 0xFF7A2A, (1f - u) * 0.8f);
            }
        }
    }

    /** Tubarao-fantasma: corpo em duas partes que nadam em S, corrente fantasma pendurada, ectoplasma e a mordida */
    static final class Tubarao extends Voador {
        Parte frente, tras, mandibula, elo;
        static final int CINZA = 0x9CCFE0, CINZA2 = 0x7DB6CC, CINZA3 = 0x6AA0B8, BARRIGA = 0xE6F6FA, ESCURO = 0x2A3A44, ECTO = 0x7FFFD8 | BRILHO;

        Tubarao() { E = 0.5f; raio = 17f; altura = 19f; periodo = 10f; onda = 2f; inclina = -10f; giroCartao = -35f; }

        @Override
        void montar() {
            Parte f = frente = new Parte(0, 0, 0);
            fuso(f, 0, 0, 0, 9f, new float[]{5.0f, 5.0f, 4.8f, 4.2f, 3.2f}, new float[]{5.0f, 5.0f, 4.6f, 4.0f, 3.0f},
                    new float[]{0, 0, 0, 0.1f, 0.3f}, CINZA, 1.2f);
            rb(f, 0, 0.4f, 9.6f, 2.4f, 2.0f, 1.4f, CINZA2, 0.5f);
            rb(f, 0, -2.2f, 4f, 4.2f, 0.6f, 9.0f, BARRIGA, 0.2f);
            rb(f, 0, -1.7f, 8.0f, 3.0f, 0.5f, 2.2f, ESCURO, 0.1f);
            for (int k = 0; k < 6; k++) bx(f, -1.25f + k * 0.5f, -1.5f, 9.0f, 0.22f, 0.4f, 0.12f, 0xFFFFFF);
            for (int l = -1; l <= 1; l += 2) {
                olhoX(f, l, l * 2.12f, 0.8f, 7.4f, 0.8f, 0.8f, 0x9FFFFF | BRILHO, -1, 0, 0);
                for (int k = 0; k < 5; k++) bx(f, l * 2.52f, 0, 5.6f - k * 0.6f, 0.06f, 1.8f, 0.18f, CINZA3);
                f.bloco(M(l * 2.4f, -1.6f, 5.0f, 0, 25, -l * 40), l < 0 ? -4.6f : 0, -0.25f, -1.0f, l < 0 ? 0 : 4.6f, 0.25f, 1.3f, CINZA2);
                for (int k = 0; k < 3; k++) bx(f, l * 2.42f, -0.8f + k * 0.9f, 2.0f + k * 1.3f, 0.1f, 0.35f, 0.35f, ECTO);
            }
            f.bloco(M(0, 2.3f, 2.4f, 0, -30, 0), -0.3f, 0, -1.8f, 0.3f, 4.6f, 1.6f, CINZA2);
            f.bloco(M(0, 2.3f, 2.4f, 0, -30, 0), -0.32f, 3.0f, -1.9f, 0.32f, 3.6f, -1.2f, ESCURO);
            Parte j = mandibula = new Parte(0, -1.6f, 7.0f);
            rb(j, 0, -2.1f, 8.2f, 2.6f, 0.6f, 2.4f, BARRIGA, 0.2f);
            for (int k = 0; k < 5; k++) bx(j, -1.0f + k * 0.5f, -1.75f, 9.2f, 0.22f, 0.35f, 0.12f, 0xFFFFFF);
            Parte tr = tras = new Parte(0, 0, 0);
            fuso(tr, 0, 0.2f, -8f, 0.2f, new float[]{1.6f, 2.4f, 3.4f, 4.6f}, new float[]{1.8f, 2.8f, 3.8f, 4.8f}, null, CINZA, 0.7f);
            rb(tr, 0, -1.6f, -3.5f, 2.6f, 0.5f, 6.0f, BARRIGA, 0.15f);
            tr.bloco(M(0, 0.2f, -8.4f, 0, -40, 0), -0.3f, 0, -0.8f, 0.3f, 5.2f, 1.2f, CINZA2);
            tr.bloco(M(0, 0.2f, -8.4f, 0, 40, 0), -0.3f, -3.2f, -0.8f, 0.3f, 0, 1.2f, CINZA2);
            tr.bloco(M(0, 2.2f, -4.6f, 0, -30, 0), -0.2f, 0, -0.6f, 0.2f, 1.4f, 0.6f, CINZA2);
            for (int l = -1; l <= 1; l += 2) tr.bloco(M(l * 1.4f, -1.6f, -2.8f, 0, 30, -l * 50), l < 0 ? -1.8f : 0, -0.15f, -0.5f, l < 0 ? 0 : 1.8f, 0.15f, 0.6f, CINZA2);
            Parte e = elo = new Parte(0, 0, 0);
            rb(e, 0, 0, 0, 0.5f, 1.0f, 1.4f, 0x8AA8B0, 0.15f);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float morde = acao(t, 8f, 1.2f, 4f);
            float avanca = morde < 0 ? 0f : sino(morde);
            float boca = morde < 0 ? 4f : (morde < 0.55f ? 45f * suave(morde / 0.55f) : 45f * (1f - suave((morde - 0.55f) / 0.15f)));
            float[] r = mul(raiz, T(0, 0, 4f * avanca), RY(5f * sen(t * 4)));
            d.parte(frente, r);
            d.parte(mandibula, mul(r, giro(mandibula, boca, 0, 0)));
            d.parte(tras, mul(r, RY(-20f * sen(t * 4 - 0.8f))));
            float[] ant = {0, -2.2f, 3.0f};
            for (int k = 0; k < 5; k++) {
                float[] b = {0.6f * sen(t * 3 - k), -2.6f - k * 1.0f + 0.3f * sen(t * 2 + k), 2.8f - k * 1.2f};
                d.parte(elo, mul(r, olhando(ant, b), RZ(k % 2 == 0 ? 0f : 90f)));
                ant = b;
            }
            for (int i = 0; i < 10; i++) {
                float q = fr(t * 0.9f + i / 10f);
                ponto(d, raiz, (rnd(i, 61) - 0.5f) * 3f + sen(t * 3 + i) * 0.6f, (rnd(i, 62) - 0.5f) * 3f, -9f - q * 12f, 0.3f + q * 0.4f, 0xCFF6FF, 0.4f * (1f - q), true);
            }
            for (int i = 0; i < 4; i++) {
                float q = fr(t * 0.6f + i / 4f);
                ponto(d, r, (rnd(i, 63) - 0.5f) * 4f, -2.4f - q * 6f, 2f + rnd(i, 64) * 4f, 0.22f, 0x7FFFD8, (1f - q) * 0.8f, true);
            }
            if (morde > 0.5f && morde < 0.8f)
                for (int i = 0; i < 6; i++) ponto(d, r, -1.2f + i * 0.5f, -1.6f, 10.5f, 0.25f, 0xFFFFFF, 1f, true);
        }
    }

    /** Pinguim samurai: anda gingando e faz um kata (ergue, corta, gira cortando, guarda e faz reverencia) */
    static final class Pinguim extends Andador {
        Parte corpo, cabeca, braco, bracoE, peD, peE;
        static final int PRETO = 0x1E2028, BRANCO = 0xF2F2F2, LARANJA = 0xF2A12E, LARANJA2 = 0xD8862A, AMARELO = 0xF2CC4A;
        static final int ELMO = 0x8E1F1F, ELMO2 = 0x6A1616, OURO = 0xE8C04A, CORDA = 0xE8D8B8, LAMINA = 0xDDE3EA;

        Pinguim() { E = 0.8f; lx = -14f; lz = 2f; giroCartao = -25f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            pilha(c, 0, 0, 1.0f, 8.4f, new float[]{5.2f, 5.8f, 6.0f, 5.8f, 5.2f}, new float[]{4.8f, 5.2f, 5.2f, 5.0f, 4.6f}, null, PRETO, 1.2f);
            rb(c, 0, 4.0f, 2.45f, 4.4f, 5.8f, 0.3f, BRANCO, 0.8f);
            rb(c, 0, 5.5f, 2.72f, 4.6f, 2.6f, 0.4f, ELMO, 0.3f);
            for (int r = 0; r < 3; r++)
                for (int k = -2; k <= 2; k++) bx(c, k * 0.8f, 4.6f + r * 0.8f, 2.95f, 0.22f, 0.22f, 0.08f, CORDA);
            for (int k = -1; k <= 1; k += 2) {
                rb(c, k * 1.3f, 2.6f, 2.65f, 2.0f, 1.6f, 0.4f, ELMO2, 0.15f);
                bx(c, k * 1.3f, 2.4f, 2.88f, 1.8f, 0.12f, 0.06f, OURO);
                rb(c, k * 2.9f, 2.6f, 0.4f, 0.4f, 1.6f, 2.6f, ELMO2, 0.15f);
                c.bloco(M(k * 3.2f, 6.6f, 0.2f, 0, 0, -k * 15), -0.3f, -1.2f, -1.5f, 0.3f, 1.2f, 1.5f, ELMO);
                for (int r = 0; r < 2; r++) c.bloco(M(k * 3.2f, 6.6f, 0.2f, 0, 0, -k * 15), k < 0 ? -0.36f : 0.3f, -0.6f + r * 0.8f, -1.4f, k < 0 ? -0.3f : 0.36f, -0.45f + r * 0.8f, 1.4f, CORDA);
            }
            rb(c, 0, 3.4f, 0, 6.0f, 0.7f, 5.4f, 0x3A3A8A, 0.2f);
            rb(c, 0, 3.4f, -2.8f, 1.4f, 1.0f, 0.6f, 0x3A3A8A, 0.2f);
            c.bloco(M(2.6f, 3.0f, -0.6f, 0, 15, 0), -0.25f, -0.25f, -3.6f, 0.25f, 0.25f, 0.6f, 0x2A2A40);
            bx(c, 2.6f, 3.1f, 0.8f, 0.8f, 0.8f, 0.2f, OURO);
            c.seg(new float[]{2.6f, 3.15f, 0.9f}, new float[]{2.6f, 3.4f, 2.2f}, 0.4f, 0x2A2A6A);
            peD = new Parte(0, 0, 0);
            rb(peD, -1.2f, 0.35f, 1.4f, 1.6f, 0.7f, 2.6f, LARANJA, 0.3f);
            peE = new Parte(0, 0, 0);
            rb(peE, 1.2f, 0.35f, 1.4f, 1.6f, 0.7f, 2.6f, LARANJA, 0.3f);
            Parte h = cabeca = new Parte(0, 8.4f, 0.2f);
            rb(h, 0, 9.8f, 0.2f, 4.8f, 3.8f, 4.4f, PRETO, 1.1f);
            for (int l = -1; l <= 1; l += 2) {
                rb(h, l * 1.05f, 9.6f, 2.42f, 1.7f, 2.0f, 0.2f, BRANCO, 0.4f);
                bx(h, l * 2.42f, 9.1f, 1.4f, 0.12f, 1.2f, 1.0f, AMARELO);
                olhoZ(h, l * 1.0f, 9.85f, 2.55f, 0.5f, 0.65f, 0x111111, -1, 0, 0);
                h.bloco(M(l * 1.05f, 10.6f, 2.5f, 0, 0, l * 20), -0.55f, -0.1f, 0, 0.55f, 0.1f, 0.12f, PRETO);
                h.bloco(M(l * 2.75f, 11.0f, 1.6f, -l * 30, 0, 0), -0.18f, -0.7f, -0.7f, 0.18f, 0.7f, 0.7f, ELMO);
                h.bloco(M(l * 2.75f, 11.0f, 1.6f, -l * 30, 0, 0), -0.2f, 0.55f, -0.72f, 0.2f, 0.72f, 0.72f, OURO);
                h.seg(new float[]{l * 0.2f, 12.5f, 2.65f}, new float[]{l * 1.6f, 14.6f, 3.0f}, 0.45f, OURO);
            }
            rbm(h, M(0, 9.0f, 2.9f, 0, 10, 0), 1.2f, 0.6f, 1.6f, LARANJA, 0.2f);
            rb(h, 0, 8.55f, 2.7f, 1.0f, 0.3f, 1.2f, LARANJA2, 0.1f);
            rb(h, 0, 11.9f, 0.2f, 5.2f, 1.4f, 4.8f, ELMO, 0.6f);
            for (int k = -1; k <= 1; k++) bx(h, k * 1.2f, 12.62f, 0.2f, 0.15f, 0.06f, 4.4f, OURO);
            rb(h, 0, 11.3f, 2.55f, 4.4f, 0.35f, 0.9f, ELMO2, 0.1f);
            for (int k = 0; k < 3; k++) rb(h, 0, 10.8f - k * 0.6f, -2.0f - k * 0.25f, 5.6f + k * 0.4f, 0.55f, 0.5f, k % 2 == 0 ? ELMO2 : ELMO, 0.1f);
            rb(h, 0, 12.4f, 2.75f, 0.9f, 0.9f, 0.3f, OURO, 0.15f);
            bx(h, 0, 12.4f, 2.93f, 0.5f, 0.5f, 0.06f, 0xE0302A);
            Parte b = braco = new Parte(-2.9f, 7.2f, 0);
            b.bloco(I(), -3.2f, 3.0f, -1.1f, -2.7f, 7.4f, 1.1f, PRETO);
            for (int k = 0; k < 4; k++) bx(b, -3.4f, 3.6f, 0.8f + k * 0.5f, 0.62f, 0.62f, 0.45f, k % 2 == 0 ? 0x2A2A6A : CORDA);
            rb(b, -3.4f, 3.6f, 3.0f, 1.5f, 1.5f, 0.3f, OURO, 0.4f);
            b.bloco(I(), -3.52f, 3.25f, 3.15f, -3.28f, 3.95f, 10.6f, LAMINA);
            b.bloco(I(), -3.53f, 3.25f, 3.15f, -3.27f, 3.42f, 10.6f, LUZ);
            b.bloco(M(-3.4f, 3.6f, 10.6f, 0, -35, 0), -0.12f, -0.35f, 0, 0.12f, 0.35f, 0.9f, LAMINA);
            Parte be = bracoE = new Parte(2.9f, 7.2f, 0);
            be.bloco(I(), 2.7f, 3.0f, -1.1f, 3.2f, 7.4f, 1.1f, PRETO);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float kata = acao(t, 6f, 2.6f, 1.5f);
            float ergue = 0f, giraCorpo = 0f, reverencia = 0f, ab = -20f + 3f * sen(t * 2);
            boolean rastro = false;
            if (kata >= 0f) {
                if (kata < 0.2f) ab = -20f - 100f * suave(kata / 0.2f);
                else if (kata < 0.32f) { ab = -120f + 160f * suave((kata - 0.2f) / 0.12f); rastro = true; }
                else if (kata < 0.6f) { ab = 40f - 110f * suave((kata - 0.32f) / 0.06f); giraCorpo = 360f * suave((kata - 0.36f) / 0.24f); rastro = kata < 0.58f; }
                else if (kata < 0.78f) ab = -70f + 50f * suave((kata - 0.6f) / 0.18f);
                else { ab = -20f + 40f * sino((kata - 0.78f) / 0.22f); reverencia = 28f * sino((kata - 0.78f) / 0.22f); }
                ergue = kata < 0.6f ? 1f : 0f;
            }
            float anda = kata >= 0f ? 0f : 1f;
            float[] r = mul(raiz, RY(giraCorpo), RX(reverencia), RZ(7f * sen(t * 5) * anda), T(0, 0.25f * Math.abs(sen(t * 5)) * anda, 0));
            d.parte(corpo, r);
            d.parte(peD, mul(raiz, RY(giraCorpo), T(0, 0.3f * Math.max(0f, sen(t * 5)) * anda, 0.5f * sen(t * 5) * anda)));
            d.parte(peE, mul(raiz, RY(giraCorpo), T(0, 0.3f * Math.max(0f, -sen(t * 5)) * anda, -0.5f * sen(t * 5) * anda)));
            d.parte(cabeca, mul(r, giro(cabeca, -8f * ergue + 4f * sen(t * 1.1), 10f * sen(t * 0.5) * anda, 0)));
            float[] b = mul(r, giro(braco, ab, 0, 0));
            d.parte(this.braco, b);
            d.parte(bracoE, mul(r, giro(bracoE, kata >= 0f && kata < 0.32f ? ab * 0.6f : -10f * sen(t * 5) * anda, 0, 0)));
            if (rastro)
                for (int i = 0; i < 7; i++) ponto(d, b, -3.4f, 3.6f, 4.5f + i * 1.0f, 0.3f, 0xFFFFFF, 0.75f - i * 0.08f, true);
        }
    }

    /** Polvo pirata: chapeu de pluma, tapa-olho, brinco, olha pela luneta, joga uma moeda e segura o mapa */
    static final class Polvo extends Bicho {
        Parte corpo, chapeu, palpebra, brinco, gomo, mapa, luneta, moeda;
        static final int LARANJA = 0xD9573B, LARANJA2 = 0xB8402B, CLARO = 0xF2A08A, CHAPEU = 0x1E1A1A, OURO = 0xE3B23C;

        Polvo() { E = 0.7f; lx = -18f; ly = 21f; lz = -2f; giroCartao = -20f; }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 0, 0);
            pilha(c, 0, 0, 2.8f, 10.4f, new float[]{7.2f, 7.0f, 6.4f, 5.6f}, new float[]{7.2f, 7.0f, 6.6f, 5.8f},
                    new float[]{0.2f, 0, -0.4f, -0.8f}, LARANJA, 1.4f);
            bx(c, 3.52f, 7.4f, -1.0f, 0.1f, 1.2f, 1.2f, LARANJA2);
            bx(c, -3.32f, 7.0f, 0.6f, 0.1f, 1.0f, 1.0f, LARANJA2);
            bx(c, 1.4f, 9.6f, 2.15f, 1.0f, 1.0f, 0.1f, LARANJA2);
            for (int i = 0; i < 8; i++) bx(c, (rnd(i, 71) - 0.5f) * 5f, 7f + rnd(i, 72) * 2.4f, 2.9f - rnd(i, 72) * 1.5f, 0.28f, 0.28f, 0.1f, CLARO);
            olhoZ(c, 2.0f, 5.2f, 3.65f, 2.1f, 2.1f, 0xFFE04A | BRILHO, 0x1A0A0A, 0.6f, 1.4f);
            c.bloco(M(2.1f, 6.7f, 3.55f, 0, 0, 12), -1.2f, -0.25f, 0, 1.2f, 0.25f, 0.3f, LARANJA2);
            rb(c, -2.0f, 5.2f, 3.65f, 2.5f, 2.5f, 0.35f, CHAPEU, 0.5f);
            c.bloco(M(0, 6.4f, 3.62f, 0, 0, -28), -3.8f, -0.22f, 0, 3.8f, 0.22f, 0.12f, CHAPEU);
            c.bloco(M(0.6f, 3.6f, 3.62f, 0, 0, 8), -0.8f, -0.12f, 0, 0.8f, 0.12f, 0.1f, LARANJA2);
            bx(c, 1.0f, 3.4f, 3.68f, 0.3f, 0.3f, 0.08f, OURO);
            Parte ch = chapeu = new Parte(0, 10.6f, -0.4f);
            rb(ch, 0, 10.9f, -0.4f, 8.6f, 0.6f, 7.8f, CHAPEU, 1.0f);
            rb(ch, 0, 12.1f, -0.6f, 5.4f, 2.2f, 5.0f, CHAPEU, 0.6f);
            for (int l = -1; l <= 1; l += 2) ch.bloco(M(l * 4.0f, 11.6f, -0.4f, 0, 0, -l * 50), -0.3f, -1.2f, -3.6f, 0.3f, 1.2f, 3.6f, CHAPEU);
            ch.bloco(M(0, 11.6f, -4.1f, 0, 50, 0), -4, -1.2f, -0.3f, 4, 1.2f, 0.3f, CHAPEU);
            bx(ch, 0, 11.2f, 3.42f, 8.6f, 0.3f, 0.12f, OURO);
            bx(ch, 0, 12.3f, 1.86f, 1.4f, 1.2f, 0.1f, 0xF0F0F0);
            for (int l = -1; l <= 1; l += 2) {
                bx(ch, l * 0.35f, 12.4f, 1.92f, 0.35f, 0.35f, 0.06f, CHAPEU);
                ch.bloco(M(0, 11.5f, 1.87f, 0, 0, l * 35), -1.0f, -0.15f, 0, 1.0f, 0.15f, 0.06f, 0xF0F0F0);
            }
            ch.seg(new float[]{-2.4f, 12.4f, -0.8f}, new float[]{-3.4f, 14.2f, -2.2f}, 0.7f, 0xD83040);
            ch.seg(new float[]{-3.4f, 14.2f, -2.2f}, new float[]{-3.6f, 15.0f, -4.2f}, 0.55f, 0xD83040);
            ch.seg(new float[]{-3.6f, 15.0f, -4.2f}, new float[]{-3.2f, 14.6f, -5.6f}, 0.4f, 0xF06070);
            Parte pp = palpebra = new Parte(0, 0, 0);
            rb(pp, 2.0f, 5.25f, 3.82f, 2.3f, 2.3f, 0.15f, LARANJA, 0.4f);
            Parte br = brinco = new Parte(-3.6f, 4.8f, 0.6f);
            bx(br, -3.7f, 4.4f, 0.6f, 0.15f, 0.8f, 0.15f, OURO);
            bx(br, -3.7f, 3.7f, 0.6f, 0.15f, 0.15f, 0.9f, OURO);
            bx(br, -3.7f, 4.0f, 1.0f, 0.15f, 0.7f, 0.15f, OURO);
            bx(br, -3.7f, 4.0f, 0.2f, 0.15f, 0.7f, 0.15f, OURO);
            gomo = gomo(LARANJA, CLARO);
            Parte m = mapa = new Parte(0, 0, 0);
            bx(m, 0, 0, 0, 4.6f, 1.0f, 1.0f, 0xE8D6A8);
            for (int l = -1; l <= 1; l += 2) bx(m, l * 2.5f, 0, 0, 0.4f, 1.3f, 1.3f, 0x8A5A2B);
            bx(m, 0, -1.6f, 0.2f, 4.0f, 2.6f, 0.12f, 0xE8D6A8);
            bx(m, -1.2f, -1.2f, 0.28f, 0.5f, 0.12f, 0.06f, 0x8A3A2A);
            bx(m, -0.4f, -1.5f, 0.28f, 0.5f, 0.12f, 0.06f, 0x8A3A2A);
            for (int l = -1; l <= 1; l += 2) m.bloco(M(0.9f, -2.1f, 0.28f, 0, 0, l * 45), -0.45f, -0.1f, 0, 0.45f, 0.1f, 0.06f, 0xC0302A);
            Parte lu = luneta = new Parte(0, 0, 0);
            lu.seg(new float[]{0, 0, -1.2f}, new float[]{0, 0, 1.0f}, 0.9f, 0xB8862A);
            lu.seg(new float[]{0, 0, 1.0f}, new float[]{0, 0, 2.6f}, 0.75f, 0x8A6420);
            lu.seg(new float[]{0, 0, 2.6f}, new float[]{0, 0, 3.6f}, 0.6f, 0xB8862A);
            bx(lu, 0, 0, 3.65f, 0.5f, 0.5f, 0.1f, 0x8FD8FF | BRILHO);
            bx(lu, 0, 0, 0.0f, 1.0f, 1.0f, 0.25f, OURO);
            Parte mo = moeda = new Parte(0, 0, 0);
            rb(mo, 0, 0, 0, 1.0f, 1.0f, 0.18f, 0xFFD84A | BRILHO, 0.3f);
            bx(mo, 0, 0, 0.1f, 0.4f, 0.4f, 0.04f, 0xC8942A);
        }

        @Override
        void tudo(Destino d, float[] raiz, float t) {
            float olha = acao(t, 10f, 3.2f, 4f), o = plato(olha, 0.2f, 0.2f);
            float jogo = acao(t, 4f, 1.2f, 0.5f);
            float[] r = mul(raiz, T(0, 0.5f * sen(t * 2), 0), RZ(4f * sen(t * 1.1) - 6f * o), RY(-10f * o));
            d.parte(corpo, r);
            d.parte(chapeu, mul(r, giro(chapeu, -4f * o, 0, 6f * sen(t * 0.9) - 8f * o)));
            if (piscando(t, 0.8f)) d.parte(palpebra, r);
            d.parte(brinco, mul(r, giro(brinco, 0, 0, 20f * sen(t * 3))));
            for (int k = 0; k < 8; k++) {
                float[][] p = new float[8][];
                double ang = Math.toRadians(k * 45 + 22.5);
                for (int j = 0; j < 8; j++) {
                    float u = j / 7f;
                    double th = ang + Math.toRadians(16 * sen(t * 1.7 + k + u * 3) * u);
                    float rr = 2.6f + u * 6f;
                    float[] livre = {rr * (float) Math.sin(th), 2.6f - u * 6.5f + 2f * sen(t * 2 + k * 0.9 - u * 4) * u + u * u * 2f, rr * (float) Math.cos(th)};
                    if (k == 7) livre = new float[]{-2.4f - u * 6.5f, 3f + u * 6f + u * u * 2f + 0.5f * sen(t * 1.5) * u, 2.0f + u * 3.5f};
                    if (k == 0) {
                        float[] alvo = {2.4f + u * 1.2f - u * u * 1.4f, 2.6f + u * 2.6f, 2.6f + u * 2.4f};
                        for (int e = 0; e < 3; e++) livre[e] = livre[e] * (1f - o) + alvo[e] * o;
                    }
                    if (k == 1 && jogo >= 0f) livre[1] += sino(jogo) * u * 3f;
                    p[j] = livre;
                }
                corrente(d, r, gomo, p, 1.2f, 0.45f);
                if (k == 7)
                    d.parte(mapa, mul(r, T(p[7][0], p[7][1] + 0.6f, p[7][2]), RY(-25f + 6f * sen(t * 1.5)), RZ(8f * sen(t * 1.2))));
                if (k == 0) {
                    float[] lm = o > 0.01f ? mul(r, T(p[7][0], p[7][1] + 0.4f, p[7][2]), RX(-8f * o)) : mul(r, olhando(p[6], p[7]));
                    d.parte(luneta, lm);
                    if (o > 0.8f) ponto(d, lm, 0, 0, 3.8f, 0.3f + 0.2f * sen(t * 12), 0xFFFFFF, 0.9f, true);
                }
                if (k == 1) {
                    float[] pm = p[7];
                    float sobe = jogo >= 0f ? 7f * sino(jogo) : 0f;
                    d.parte(moeda, mul(r, T(pm[0], pm[1] + 0.8f + sobe, pm[2]), RX(jogo >= 0f ? jogo * 1440f : 90f)));
                }
            }
            for (int i = 0; i < 5; i++) {
                float q = fr(t * 0.4f + i / 5f);
                ponto(d, raiz, (rnd(i, 71) - 0.5f) * 10f, 2f + q * 16f, (rnd(i, 72) - 0.5f) * 8f, 0.4f, 0xBFE8FF, 0.55f * (1f - q), false);
            }
        }
    }
}
