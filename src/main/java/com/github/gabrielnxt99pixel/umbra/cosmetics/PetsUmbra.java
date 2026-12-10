package com.github.gabrielnxt99pixel.umbra.cosmetics;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pets 3D do UMBRA, montados com cubinhos (voxels), cada um com a sua animacao.
 *
 * Espaco do jogador ("P"): 1 unidade = 1 pixel da skin (1/16 de bloco), pes em y = 0, pescoco em y = 24,
 * topo da cabeca em y = 32, frente do jogador em +z, lado DIREITO do jogador em -x.
 * Cada pet e desenhado de frente para +z, com y para cima.
 *
 * O mesmo desenho serve para o jogo (OpenGL, com listas de desenho) e para as telas do UMBRA
 * (conta 3D feita aqui e faces desenhadas de tras para frente), entao funciona ate no menu.
 */
public final class PetsUmbra {

    private PetsUmbra() {}

    /** id -> nome provisorio (o dono escolhe os nomes certos) */
    public static final String[][] LISTA = juntar(new String[][]{
            {"dragaoouro", "Dragão Dourado Imperial"}, {"loong", "Dragão Chinês"}, {"sombra", "Dragão Sombrio"}, {"jockey", "Zumbi e Galinha"}, {"diabinho", "Diabinho"},
            {"buraco", "Buraco Negro"}, {"ceifador", "Ceifador"}, {"rubro", "Dragão Rubro"}, {"aries", "Áries"}}, PetsExtras.LISTA);

    private static String[][] juntar(String[][] a, String[][] b) {
        String[][] r = new String[a.length + b.length][];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }

    private static final Map<String, Pet> PETS = new HashMap<String, Pet>();

    static {
        PETS.put("loong", new Loong());
        PETS.put("sombra", new Sombra());
        PETS.put("jockey", new Jockey());
        PETS.put("diabinho", new Diabinho());
        PETS.put("buraco", new BuracoNegro());
        PETS.put("ceifador", new Ceifador());
        PETS.put("rubro", new Rubro());
        PETS.put("aries", new Aries());
        PetsExtras.registrar(PETS);
        AurasUmbra.registrar(PETS);
        CosmeticosUmbra.registrar(PETS);
        AurasEpicas.registrar(PETS);
        PETS.put("dragaoouro", new DragaoDourado());
    }

    public static boolean existe(String id) {
        return id != null && PETS.containsKey(id);
    }

    private static Pet pet(String id) {
        Pet p = PETS.get(id);
        if (p != null && !p.pronto) {
            p.montar();
            p.pronto = true;
        }
        return p;
    }

    // =====================================================================
    // contas (matrizes 4x4 em colunas, igual ao OpenGL)
    // =====================================================================

    static float[] I() {
        return new float[]{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
    }

    static float[] T(float x, float y, float z) {
        float[] m = I();
        m[12] = x; m[13] = y; m[14] = z;
        return m;
    }

    static float[] S(float s) {
        float[] m = I();
        m[0] = s; m[5] = s; m[10] = s;
        return m;
    }

    /** escala diferente em cada eixo */
    static float[] S3(float x, float y, float z) {
        float[] m = I();
        m[0] = x; m[5] = y; m[10] = z;
        return m;
    }

    static float[] RX(float g) {
        float c = (float) Math.cos(Math.toRadians(g)), s = (float) Math.sin(Math.toRadians(g));
        float[] m = I();
        m[5] = c; m[6] = s; m[9] = -s; m[10] = c;
        return m;
    }

    static float[] RY(float g) {
        float c = (float) Math.cos(Math.toRadians(g)), s = (float) Math.sin(Math.toRadians(g));
        float[] m = I();
        m[0] = c; m[2] = -s; m[8] = s; m[10] = c;
        return m;
    }

    static float[] RZ(float g) {
        float c = (float) Math.cos(Math.toRadians(g)), s = (float) Math.sin(Math.toRadians(g));
        float[] m = I();
        m[0] = c; m[1] = s; m[4] = -s; m[5] = c;
        return m;
    }

    /** a * b (b e aplicada primeiro) */
    static float[] mul(float[] a, float[] b) {
        float[] r = new float[16];
        for (int c = 0; c < 4; c++)
            for (int l = 0; l < 4; l++)
                r[c * 4 + l] = a[l] * b[c * 4] + a[4 + l] * b[c * 4 + 1] + a[8 + l] * b[c * 4 + 2] + a[12 + l] * b[c * 4 + 3];
        return r;
    }

    static float[] mul(float[]... ms) {
        float[] r = ms[0];
        for (int i = 1; i < ms.length; i++) r = mul(r, ms[i]);
        return r;
    }

    static float px(float[] m, float x, float y, float z) { return m[0] * x + m[4] * y + m[8] * z + m[12]; }
    static float py(float[] m, float x, float y, float z) { return m[1] * x + m[5] * y + m[9] * z + m[13]; }
    static float pz(float[] m, float x, float y, float z) { return m[2] * x + m[6] * y + m[10] * z + m[14]; }

    /** matriz de uma peca: gira em volta do pivo (primeiro X, depois Y, depois Z) */
    static float[] giro(Parte p, float rx, float ry, float rz) {
        return mul(T(p.px, p.py, p.pz), RZ(rz), RY(ry), RX(rx), T(-p.px, -p.py, -p.pz));
    }

    static float sen(double v) { return (float) Math.sin(v); }
    static float cos(double v) { return (float) Math.cos(v); }
    static float liso(float a, float b, float u) { u = Math.max(0, Math.min(1, u)); u = u * u * (3 - 2 * u); return a + (b - a) * u; }
    static float entre(float u, float a, float b) { return Math.max(0f, Math.min(1f, (u - a) / (b - a))); }

    // =====================================================================
    // cubinhos
    // =====================================================================

    static final int BRILHO = 1 << 24;

    /** cor de cada cubinho (-1 = sem cubinho). BRILHO = brilha no escuro */
    interface Tinta {
        int c(int x, int y, int z);
    }

    static int hash(int x, int y, int z, int seed) {
        int h = x * 73856093 ^ y * 19349663 ^ z * 83492791 ^ seed * 668265263;
        h ^= h >>> 13;
        h *= 0x5bd1e995;
        h ^= h >>> 15;
        return h & 0x7fffffff;
    }

    static Tinta cor(final int rgb) {
        return (x, y, z) -> rgb;
    }

    /** cores sorteadas por posicao (sempre iguais) */
    static Tinta ruido(final int seed, final int... cores) {
        return (x, y, z) -> cores[hash(x, y, z, seed) % cores.length];
    }

    static Tinta brilha(final Tinta t) {
        return (x, y, z) -> {
            int c = t.c(x, y, z);
            return c < 0 ? c : c | BRILHO;
        };
    }

    static int misturar(int a, int b, float f) {
        f = Math.max(0, Math.min(1, f));
        int r = (int) (((a >> 16) & 255) * (1 - f) + ((b >> 16) & 255) * f);
        int g = (int) (((a >> 8) & 255) * (1 - f) + ((b >> 8) & 255) * f);
        int bl = (int) ((a & 255) * (1 - f) + (b & 255) * f);
        return (r << 16) | (g << 8) | bl;
    }

    /** Uma peca do pet: um monte de cubinhos que gira junto em volta do pivo. */
    static final class Parte {
        final HashMap<Integer, Integer> vox = new HashMap<Integer, Integer>();
        float px, py, pz;
        float[] fv; // 12 por face
        int[] fc;   // cor ja com a sombra
        boolean[] fb;
        float[] fp; // quanto a face "salta" na frente na tela (detalhes finos colados no corpo)
        int nf;
        boolean temBrilho;
        int lista;

        Parte(float px, float py, float pz) {
            this.px = px; this.py = py; this.pz = pz;
        }

        static int k(int x, int y, int z) {
            return ((x + 512) << 20) | ((y + 512) << 10) | (z + 512);
        }

        void set(int x, int y, int z, int c) {
            if (c < 0) vox.remove(k(x, y, z));
            else vox.put(k(x, y, z), c);
            fv = null;
        }

        int get(int x, int y, int z) {
            Integer c = vox.get(k(x, y, z));
            return c == null ? -1 : c;
        }

        boolean tem(int x, int y, int z) {
            return vox.containsKey(k(x, y, z));
        }

        void tira(int x, int y, int z) {
            vox.remove(k(x, y, z));
            fv = null;
        }

        /** caixa cheia (limites incluidos) */
        Parte caixa(int x0, int y0, int z0, int x1, int y1, int z1, Tinta t) {
            for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
                for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
                    for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) set(x, y, z, t.c(x, y, z));
            return this;
        }

        /** so pinta cubinhos que ja existem */
        Parte pinta(int x0, int y0, int z0, int x1, int y1, int z1, Tinta t) {
            for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
                for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
                    for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++)
                        if (tem(x, y, z)) set(x, y, z, t.c(x, y, z));
            return this;
        }

        /** elipsoide (centro e raios em unidades de cubinho) */
        Parte bola(float cx, float cy, float cz, float rx, float ry, float rz, Tinta t) {
            for (int x = (int) Math.floor(cx - rx - 1); x <= (int) Math.ceil(cx + rx); x++)
                for (int y = (int) Math.floor(cy - ry - 1); y <= (int) Math.ceil(cy + ry); y++)
                    for (int z = (int) Math.floor(cz - rz - 1); z <= (int) Math.ceil(cz + rz); z++) {
                        float dx = (x + 0.5f - cx) / rx, dy = (y + 0.5f - cy) / ry, dz = (z + 0.5f - cz) / rz;
                        if (dx * dx + dy * dy + dz * dz <= 1f) set(x, y, z, t.c(x, y, z));
                    }
            return this;
        }

        /** tubo passando pelos pontos, com o raio indo de r0 (inicio) a r1 (fim) */
        Parte tubo(float[][] pts, float r0, float r1, Tinta t) {
            float total = 0;
            for (int i = 1; i < pts.length; i++) total += dist(pts[i - 1], pts[i]);
            float andado = 0;
            for (int i = 1; i < pts.length; i++) {
                float[] a = pts[i - 1], b = pts[i];
                float len = dist(a, b);
                int passos = Math.max(1, (int) Math.ceil(len * 3));
                for (int s = 0; s <= passos; s++) {
                    float u = s / (float) passos;
                    float x = a[0] + (b[0] - a[0]) * u, y = a[1] + (b[1] - a[1]) * u, z = a[2] + (b[2] - a[2]) * u;
                    float r = r0 + (r1 - r0) * ((andado + len * u) / Math.max(0.001f, total));
                    int ri = (int) Math.ceil(r);
                    for (int dx = -ri - 1; dx <= ri; dx++)
                        for (int dy = -ri - 1; dy <= ri; dy++)
                            for (int dz = -ri - 1; dz <= ri; dz++) {
                                int vx = (int) Math.floor(x) + dx, vy = (int) Math.floor(y) + dy, vz = (int) Math.floor(z) + dz;
                                float ex = vx + 0.5f - x, ey = vy + 0.5f - y, ez = vz + 0.5f - z;
                                if (ex * ex + ey * ey + ez * ez <= r * r + 0.05f) set(vx, vy, vz, t.c(vx, vy, vz));
                            }
                }
                andado += len;
            }
            return this;
        }

        /** placa fina: poligono (u,v) num plano. plano 'z' = (x,y) na altura z=fixo; plano 'y' = (x,z) em y=fixo */
        Parte placa(float[][] poli, char plano, int fixo, Tinta t) {
            float minU = 1e9f, maxU = -1e9f, minV = 1e9f, maxV = -1e9f;
            for (float[] p : poli) {
                minU = Math.min(minU, p[0]); maxU = Math.max(maxU, p[0]);
                minV = Math.min(minV, p[1]); maxV = Math.max(maxV, p[1]);
            }
            for (int u = (int) Math.floor(minU) - 1; u <= (int) Math.ceil(maxU); u++)
                for (int v = (int) Math.floor(minV) - 1; v <= (int) Math.ceil(maxV); v++) {
                    if (!dentro(poli, u + 0.5f, v + 0.5f)) continue;
                    if (plano == 'z') set(u, v, fixo, t.c(u, v, fixo));
                    else set(u, fixo, v, t.c(u, fixo, v));
                }
            return this;
        }

        private float[] meio;

        /** meio da peca (media dos cantos das faces) */
        float[] centro() {
            faces();
            if (meio == null) {
                float x = 0, y = 0, z = 0;
                int n = Math.max(1, nf * 4);
                for (int i = 0; i < nf * 4; i++) { x += fv[i * 3]; y += fv[i * 3 + 1]; z += fv[i * 3 + 2]; }
                meio = new float[]{x / n, y / n, z / n};
            }
            return meio;
        }

        /** blocos lisos (podem ser girados): matriz + limites + cor */
        final List<float[]> blocos = new ArrayList<float[]>();

        Parte bloco(float[] m, float x0, float y0, float z0, float x1, float y1, float z1, int cor) {
            float[] b = new float[23];
            System.arraycopy(m, 0, b, 0, 16);
            b[16] = Math.min(x0, x1); b[17] = Math.min(y0, y1); b[18] = Math.min(z0, z1);
            b[19] = Math.max(x0, x1); b[20] = Math.max(y0, y1); b[21] = Math.max(z0, z1);
            b[22] = Float.intBitsToFloat(cor);
            blocos.add(b);
            fv = null;
            return this;
        }

        /** bloco comprido ligando dois pontos (osso, chifre), com grossura g */
        Parte seg(float[] a, float[] b, float g, int cor) {
            float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
            float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            float yaw = (float) Math.toDegrees(Math.atan2(dx, dz));
            float pitch = (float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)));
            float h = g / 2f;
            return bloco(mul(T(a[0], a[1], a[2]), RY(yaw), RX(pitch)), -h, -h, -h * 0.6f, h, h, len + h * 0.6f, cor);
        }

        /** placa lisa com o contorno claro nas beiradas da frente (como no video) */
        Parte painel(float[] m, float x0, float y0, float z0, float x1, float y1, float z1, int cor, int linha,
                     boolean esq, boolean dir, boolean baixo, boolean cima) {
            bloco(m, x0, y0, z0, x1, y1, z1, cor);
            float e = 0.6f, zf = z1 - 0.05f, zt = z1 + 0.6f;
            if (esq) bloco(m, x0 - 0.05f, y0 - 0.05f, zf, x0 + e, y1 + 0.05f, zt, linha);
            if (dir) bloco(m, x1 - e, y0 - 0.05f, zf, x1 + 0.05f, y1 + 0.05f, zt, linha);
            if (baixo) bloco(m, x0 - 0.05f, y0 - 0.05f, zf, x1 + 0.05f, y0 + e, zt, linha);
            if (cima) bloco(m, x0 - 0.05f, y1 - e, zf, x1 + 0.05f, y1 + 0.05f, zt, linha);
            return this;
        }

        /** os 5 pontos (4 cantos + meio) estao todos dentro de algum outro bloco? */
        private boolean escondido(int eu, float[] p, float[][] inv, float[][] cx) {
            float x0 = Math.min(Math.min(p[0], p[3]), Math.min(p[6], p[9])), x1 = Math.max(Math.max(p[0], p[3]), Math.max(p[6], p[9]));
            float y0 = Math.min(Math.min(p[1], p[4]), Math.min(p[7], p[10])), y1 = Math.max(Math.max(p[1], p[4]), Math.max(p[7], p[10]));
            float z0 = Math.min(Math.min(p[2], p[5]), Math.min(p[8], p[11])), z1 = Math.max(Math.max(p[2], p[5]), Math.max(p[8], p[11]));
            for (int j = 0; j < inv.length; j++) {
                if (j == eu) continue;
                float[] c = cx[j];
                if (x0 < c[0] || y0 < c[1] || z0 < c[2] || x1 > c[3] || y1 > c[4] || z1 > c[5]) continue;
                float[] m = inv[j], bl = blocos.get(j);
                boolean todos = true;
                for (int i = 0; i < 5 && todos; i++) {
                    float x = p[i * 3], y = p[i * 3 + 1], z = p[i * 3 + 2];
                    float lx = px(m, x, y, z), ly = py(m, x, y, z), lz = pz(m, x, y, z);
                    todos = lx >= bl[16] - 0.004f && lx <= bl[19] + 0.004f && ly >= bl[17] - 0.004f && ly <= bl[20] + 0.004f
                            && lz >= bl[18] - 0.004f && lz <= bl[21] + 0.004f;
                }
                if (todos) return true;
            }
            return false;
        }

        /** caixa alinhada (no espaco da peca) que envolve o bloco */
        static float[] caixaDe(float[] bl) {
            float[] r = {1e9f, 1e9f, 1e9f, -1e9f, -1e9f, -1e9f};
            for (int i = 0; i < 8; i++) {
                float x = (i & 1) == 0 ? bl[16] : bl[19], y = (i & 2) == 0 ? bl[17] : bl[20], z = (i & 4) == 0 ? bl[18] : bl[21];
                float X = px(bl, x, y, z), Y = py(bl, x, y, z), Z = pz(bl, x, y, z);
                r[0] = Math.min(r[0], X); r[1] = Math.min(r[1], Y); r[2] = Math.min(r[2], Z);
                r[3] = Math.max(r[3], X); r[4] = Math.max(r[4], Y); r[5] = Math.max(r[5], Z);
            }
            for (int i = 0; i < 3; i++) { r[i] -= 0.01f; r[i + 3] += 0.01f; }
            return r;
        }

        /** inversa de uma matriz 4x4 (so giro/escala + deslocamento) */
        static float[] inversa(float[] m) {
            float a = m[0], b = m[4], c = m[8], d = m[1], e = m[5], f = m[9], g = m[2], h = m[6], i = m[10];
            float A = e * i - f * h, B = -(d * i - f * g), C = d * h - e * g;
            float det = a * A + b * B + c * C;
            if (Math.abs(det) < 1e-9f) det = 1e-9f;
            float[] r = new float[16];
            r[0] = A / det; r[4] = -(b * i - c * h) / det; r[8] = (b * f - c * e) / det;
            r[1] = B / det; r[5] = (a * i - c * g) / det; r[9] = -(a * f - c * d) / det;
            r[2] = C / det; r[6] = -(a * h - b * g) / det; r[10] = (a * e - b * d) / det;
            r[12] = -(r[0] * m[12] + r[4] * m[13] + r[8] * m[14]);
            r[13] = -(r[1] * m[12] + r[5] * m[13] + r[9] * m[14]);
            r[14] = -(r[2] * m[12] + r[6] * m[13] + r[10] * m[14]);
            r[15] = 1;
            return r;
        }

        /** em quantos pedacos a face d do bloco e cortada no lado 0 (canto0->1) ou 1 (canto1->2) */
        static int partes(float[] bl, int d, int lado) {
            float[] q = CANTOS[d];
            int a = lado == 0 ? 0 : 1, b = lado == 0 ? 1 : 2;
            float dx = (q[b * 3] - q[a * 3]) * (bl[19] - bl[16]), dy = (q[b * 3 + 1] - q[a * 3 + 1]) * (bl[20] - bl[17]),
                    dz = (q[b * 3 + 2] - q[a * 3 + 2]) * (bl[21] - bl[18]);
            float X = bl[0] * dx + bl[4] * dy + bl[8] * dz, Y = bl[1] * dx + bl[5] * dy + bl[9] * dz, Z = bl[2] * dx + bl[6] * dy + bl[10] * dz;
            return Math.max(1, Math.min(24, (int) Math.ceil(Math.sqrt(X * X + Y * Y + Z * Z) / 1.1f - 0.05f)));
        }

        /** ponto (u,w) dentro do quadrilatero k (cantos 0..3), escrito em v[o..o+2] */
        static void ladrilho(float[] k, float[] v, int o, float u, float w) {
            for (int e = 0; e < 3; e++) {
                float a = k[e] + (k[3 + e] - k[e]) * u, b = k[9 + e] + (k[6 + e] - k[9 + e]) * u;
                v[o + e] = a + (b - a) * w;
            }
        }

        /** faces que aparecem (sem vizinho do lado), ja com a sombra de cada lado */
        void faces() {
            if (fv != null) return;
            // faces grandes dos blocos viram ladrilhos de ~1 pixel: assim a ordem de desenho
            // na tela (menu/cartao) fica certa e um detalhe na frente nunca some atras da placa
            int max = vox.size() * 6;
            for (float[] bl : blocos)
                for (int d = 0; d < 6; d++) max += partes(bl, d, 0) * partes(bl, d, 1);
            float[] v = new float[max * 12];
            int[] c = new int[max];
            boolean[] b = new boolean[max];
            float[] pr = new float[max];
            int n = 0;
            temBrilho = false;
            for (Map.Entry<Integer, Integer> e : vox.entrySet()) {
                int key = e.getKey();
                int x = (key >>> 20) - 512, y = ((key >>> 10) & 1023) - 512, z = (key & 1023) - 512;
                int cor = e.getValue();
                boolean br = (cor & BRILHO) != 0;
                for (int d = 0; d < 6; d++) {
                    int[] o = LADOS[d];
                    if (tem(x + o[0], y + o[1], z + o[2])) continue;
                    float[] q = CANTOS[d];
                    for (int i = 0; i < 4; i++) {
                        v[n * 12 + i * 3] = x + q[i * 3];
                        v[n * 12 + i * 3 + 1] = y + q[i * 3 + 1];
                        v[n * 12 + i * 3 + 2] = z + q[i * 3 + 2];
                    }
                    int rgb = cor & 0xFFFFFF;
                    c[n] = br ? misturar(rgb, 0, (1f - SOMBRA[d]) * 0.25f) : misturar(rgb, 0, 1f - SOMBRA[d]);
                    b[n] = br;
                    if (br) temBrilho = true;
                    n++;
                }
            }
            float[] k = new float[12];
            // blocos podem se cruzar (como no Blockbench): ladrilho que ficou todo dentro de outro bloco nao aparece
            int nb = blocos.size();
            float[][] inv = new float[nb][], cx = new float[nb][];
            for (int i = 0; i < nb; i++) {
                inv[i] = inversa(blocos.get(i));
                cx[i] = caixaDe(blocos.get(i));
            }
            float[] tp = new float[15];
            for (int bi = 0; bi < nb; bi++) {
                float[] bl = blocos.get(bi);
                int cor = Float.floatToRawIntBits(bl[22]);
                boolean br = (cor & BRILHO) != 0;
                for (int d = 0; d < 6; d++) {
                    float[] q = CANTOS[d];
                    for (int i = 0; i < 4; i++) {
                        float x = q[i * 3] == 0 ? bl[16] : bl[19], y = q[i * 3 + 1] == 0 ? bl[17] : bl[20], z = q[i * 3 + 2] == 0 ? bl[18] : bl[21];
                        k[i * 3] = px(bl, x, y, z);
                        k[i * 3 + 1] = py(bl, x, y, z);
                        k[i * 3 + 2] = pz(bl, x, y, z);
                    }
                    // sombra pela direcao da face depois de girar
                    int[] o = LADOS[d];
                    float nx = bl[0] * o[0] + bl[4] * o[1] + bl[8] * o[2], ny = bl[1] * o[0] + bl[5] * o[1] + bl[9] * o[2], nz = bl[2] * o[0] + bl[6] * o[1] + bl[10] * o[2];
                    float nn = nx * nx + ny * ny + nz * nz;
                    if (nn > 0) { nx /= Math.sqrt(nn); ny /= Math.sqrt(nn); nz /= Math.sqrt(nn); }
                    float sh = nx * nx * (nx > 0 ? SOMBRA[0] : SOMBRA[1]) + ny * ny * (ny > 0 ? SOMBRA[2] : SOMBRA[3]) + nz * nz * (nz > 0 ? SOMBRA[4] : SOMBRA[5]);
                    int rgb = cor & 0xFFFFFF, cf = br ? rgb : misturar(rgb, 0, 1f - sh);
                    if (br) temBrilho = true;
                    // placa fina (adesivo: olho, barriga, faixa): na tela ela tem que ganhar do corpo atras dela
                    int eixo = d / 2;
                    float esp = (bl[19 + eixo] - bl[16 + eixo]) * (float) Math.sqrt(bl[eixo * 4] * bl[eixo * 4] + bl[eixo * 4 + 1] * bl[eixo * 4 + 1] + bl[eixo * 4 + 2] * bl[eixo * 4 + 2]);
                    float salto = esp <= 0.45f ? 0.7f : 0f;
                    int nu = partes(bl, d, 0), nv = partes(bl, d, 1);
                    for (int u = 0; u < nu; u++)
                        for (int w = 0; w < nv; w++) {
                            float u0 = u / (float) nu, u1 = (u + 1) / (float) nu, w0 = w / (float) nv, w1 = (w + 1) / (float) nv;
                            ladrilho(k, v, n * 12, u0, w0);
                            ladrilho(k, v, n * 12 + 3, u1, w0);
                            ladrilho(k, v, n * 12 + 6, u1, w1);
                            ladrilho(k, v, n * 12 + 9, u0, w1);
                            if (nb > 1) {
                                float mx = 0, my = 0, mz = 0;
                                for (int i = 0; i < 4; i++) {
                                    tp[i * 3] = v[n * 12 + i * 3] + nx * 0.02f;
                                    tp[i * 3 + 1] = v[n * 12 + i * 3 + 1] + ny * 0.02f;
                                    tp[i * 3 + 2] = v[n * 12 + i * 3 + 2] + nz * 0.02f;
                                    mx += tp[i * 3]; my += tp[i * 3 + 1]; mz += tp[i * 3 + 2];
                                }
                                tp[12] = mx / 4f; tp[13] = my / 4f; tp[14] = mz / 4f;
                                if (escondido(bi, tp, inv, cx)) continue;
                            }
                            c[n] = cf;
                            b[n] = br;
                            pr[n] = salto;
                            n++;
                        }
                }
            }
            fv = v; fc = c; fb = b; fp = pr; nf = n;
            meio = null;
        }
    }

    static float dist(float[] a, float[] b) {
        float dx = a[0] - b[0], dy = a[1] - b[1], dz = a[2] - b[2];
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    static boolean dentro(float[][] poli, float u, float v) {
        boolean in = false;
        for (int i = 0, j = poli.length - 1; i < poli.length; j = i++) {
            float ui = poli[i][0], vi = poli[i][1], uj = poli[j][0], vj = poli[j][1];
            if ((vi > v) != (vj > v) && u < (uj - ui) * (v - vi) / (vj - vi) + ui) in = !in;
        }
        return in;
    }

    // +x, -x, +y, -y, +z, -z (cantos no sentido anti-horario visto de fora)
    static final int[][] LADOS = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
    static final float[] SOMBRA = {0.80f, 0.68f, 1.0f, 0.55f, 0.92f, 0.74f};
    static final float[][] CANTOS = {
            {1, 0, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1},
            {0, 0, 1, 0, 1, 1, 0, 1, 0, 0, 0, 0},
            {0, 1, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0},
            {0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 1},
            {0, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1, 1},
            {1, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1, 0}};

    // =====================================================================
    // onde desenhar: no jogo (OpenGL) ou numa tela do UMBRA
    // =====================================================================

    interface Destino {
        /** peca inteira com a matriz (espaco P) */
        void parte(Parte p, float[] m);

        /** caixinha solta (particulas, linhas, brilhos) */
        void caixa(float[] m, float x0, float y0, float z0, float x1, float y1, float z1, int rgb, float a, boolean brilho);

        /** quadrado solto (aureolas); aditivo = soma luz */
        void quad(float[] m, float[] q, int rgb, float a, boolean aditivo);

        /** o que vier depois acompanha a cabeca do jogador (so no jogo) */
        void cabeca(boolean sim);

        /** o que vier depois acompanha: 0 nada (corpo), 1 cabeca, 2 braco direito, 3 braco esquerdo, 4 tronco (so no jogo).
         *  As coordenadas continuam no espaco P do corpo parado. */
        default void membro(int qual) {
            cabeca(qual == 1);
        }
    }

    static final int CORPO = 0, CABECA = 1, BRACO_D = 2, BRACO_E = 3, TRONCO = 4;

    static final float[][] CAIXA_CANTOS = CANTOS;

    // ---------------------------------------------------------------- jogo

    private static final FloatBuffer MAT = BufferUtils.createFloatBuffer(16);

    static final class Mundo implements Destino {
        final ModelRenderer cabecaModelo, troncoModelo, bracoD, bracoE;
        final float luzX, luzY;
        int emCabeca;
        final List<Runnable> transparentes = new ArrayList<Runnable>();

        Mundo(ModelRenderer cabecaModelo, float luzX, float luzY) {
            this(cabecaModelo, null, null, null, luzX, luzY);
        }

        Mundo(ModelRenderer cabecaModelo, ModelRenderer troncoModelo, ModelRenderer bracoD, ModelRenderer bracoE, float luzX, float luzY) {
            this.cabecaModelo = cabecaModelo; this.troncoModelo = troncoModelo; this.bracoD = bracoD; this.bracoE = bracoE;
            this.luzX = luzX; this.luzY = luzY;
        }

        @Override public void cabeca(boolean sim) { emCabeca = sim ? CABECA : CORPO; }

        @Override public void membro(int qual) { emCabeca = qual; }

        boolean agachado;

        private void entrar(float[] m, int membro) {
            GlStateManager.pushMatrix();
            ModelRenderer mr = membro == CABECA ? cabecaModelo : membro == TRONCO ? troncoModelo
                    : membro == BRACO_D ? bracoD : membro == BRACO_E ? bracoE : null;
            // agachado, o modelo inteiro desce 0.2 (como nas camadas do jogo); chapeus, asas e maos acompanham
            if (mr != null && agachado) GlStateManager.translate(0f, 0.2f, 0f);
            if (mr != null) mr.postRender(0.0625f);
            // espaco P -> espaco do modelo do jogador (y para baixo, frente em -z, 1 = 1 bloco)
            GlStateManager.translate(0f, 1.5f, 0f);
            GlStateManager.scale(0.0625f, -0.0625f, -0.0625f);
            // bracos giram no ombro: tira o deslocamento do ombro para as coordenadas continuarem as do corpo parado
            if (mr != null && membro == BRACO_D) GlStateManager.translate(5f, 2f, 0f);
            if (mr != null && membro == BRACO_E) GlStateManager.translate(-5f, 2f, 0f);
            MAT.clear();
            MAT.put(m);
            MAT.flip();
            GL11.glMultMatrix(MAT);
        }

        private void luz(boolean forte) {
            if (forte) OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240f, 240f);
            else OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, luzX, luzY);
        }

        @Override
        public void parte(Parte p, float[] m) {
            if (p.lista == 0) compilar(p);
            entrar(m, emCabeca);
            GL11.glCallList(p.lista);
            if (p.temBrilho) {
                luz(true);
                GL11.glCallList(p.lista + 1);
                luz(false);
            }
            GlStateManager.popMatrix();
        }

        @Override
        public void caixa(final float[] m, final float x0, final float y0, final float z0, final float x1, final float y1,
                          final float z1, final int rgb, final float a, final boolean brilho) {
            final int nc = emCabeca;
            Lote l;
            if (a >= 0.99f) {
                int k = nc * 2 + (brilho ? 1 : 0);
                l = opacos[k];
                if (l == null) l = opacos[k] = new Lote(nc, brilho);
            } else if (ultimo != null && ultimo.membro == nc && ultimo.brilho == brilho && !transparentes.isEmpty()
                    && transparentes.get(transparentes.size() - 1) == ultimo.desenho) {
                l = ultimo;
            } else {
                final Lote novo = l = new Lote(nc, brilho);
                novo.desenho = () -> desenhar(novo);
                transparentes.add(novo.desenho);
                ultimo = novo;
            }
            float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
            for (int d = 0; d < 6; d++) {
                float sh = brilho ? 1f : SOMBRA[d];
                float[] q = CANTOS[d];
                for (int i = 0; i < 4; i++) {
                    float x = q[i * 3] == 0 ? x0 : x1, y = q[i * 3 + 1] == 0 ? y0 : y1, z = q[i * 3 + 2] == 0 ? z0 : z1;
                    l.add(px(m, x, y, z), py(m, x, y, z), pz(m, x, y, z), r * sh, g * sh, b * sh, a);
                }
            }
        }

        /** caixas soltas juntadas num desenho so (por membro e brilho): muito menos chamadas de desenho por quadro */
        static final class Lote {
            final int membro;
            final boolean brilho;
            float[] v = new float[7 * 24 * 16];
            int n;
            Runnable desenho;

            Lote(int membro, boolean brilho) {
                this.membro = membro;
                this.brilho = brilho;
            }

            void add(float x, float y, float z, float r, float g, float b, float a) {
                if (n + 7 > v.length) v = java.util.Arrays.copyOf(v, v.length * 2);
                v[n++] = x; v[n++] = y; v[n++] = z; v[n++] = r; v[n++] = g; v[n++] = b; v[n++] = a;
            }
        }

        private final Lote[] opacos = new Lote[10];
        private Lote ultimo;

        private void desenhar(Lote l) {
            if (l.n == 0) return;
            entrar(I(), l.membro);
            if (l.brilho) luz(true);
            Tessellator t = Tessellator.getInstance();
            WorldRenderer w = t.getWorldRenderer();
            w.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
            float[] v = l.v;
            for (int i = 0; i < l.n; i += 7) w.pos(v[i], v[i + 1], v[i + 2]).color(v[i + 3], v[i + 4], v[i + 5], v[i + 6]).endVertex();
            t.draw();
            if (l.brilho) luz(false);
            GlStateManager.popMatrix();
        }

        @Override
        public void quad(final float[] m, final float[] q, final int rgb, final float a, final boolean aditivo) {
            final int nc = emCabeca;
            transparentes.add(() -> {
                entrar(m, nc);
                luz(true);
                if (aditivo) GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
                Tessellator t = Tessellator.getInstance();
                WorldRenderer w = t.getWorldRenderer();
                w.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
                for (int i = 0; i < 4; i++)
                    w.pos(q[i * 3], q[i * 3 + 1], q[i * 3 + 2]).color(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f, a).endVertex();
                t.draw();
                if (aditivo) GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                luz(false);
                GlStateManager.popMatrix();
            });
        }

        void fim() {
            for (int k = 0; k < opacos.length; k++) {
                if (opacos[k] != null) desenhar(opacos[k]);
                opacos[k] = null;
            }
            ultimo = null;
            if (transparentes.isEmpty()) return;
            GlStateManager.depthMask(false);
            for (Runnable r : transparentes) r.run();
            GlStateManager.depthMask(true);
            transparentes.clear();
        }

        private static void compilar(Parte p) {
            p.faces();
            p.lista = GLAllocation.generateDisplayLists(2);
            for (int pass = 0; pass < 2; pass++) {
                GL11.glNewList(p.lista + pass, GL11.GL_COMPILE);
                Tessellator t = Tessellator.getInstance();
                WorldRenderer w = t.getWorldRenderer();
                w.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
                for (int f = 0; f < p.nf; f++) {
                    if (p.fb[f] != (pass == 1)) continue;
                    int c = p.fc[f];
                    float r = ((c >> 16) & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f;
                    for (int i = 0; i < 4; i++)
                        w.pos(p.fv[f * 12 + i * 3], p.fv[f * 12 + i * 3 + 1], p.fv[f * 12 + i * 3 + 2]).color(r, g, b, 1f).endVertex();
                }
                t.draw();
                GL11.glEndList();
            }
        }
    }

    /**
     * Desenha o pet no jogador (chamado pela camada de cosmeticos, no espaco do modelo do jogador).
     * t = idade em ticks.
     */
    public static void desenharNoMundo(AbstractClientPlayer p, ModelRenderer cabeca, String estilo, float ticks, float partialTicks) {
        desenharNoMundo(p, cabeca, estilo, ticks, partialTicks, 1f);
    }

    /** escala = tamanho escolhido (1 = normal): o pet cresce em volta do proprio meio, sem sair do lugar */
    public static void desenharNoMundo(AbstractClientPlayer p, ModelRenderer cabeca, String estilo, float ticks, float partialTicks, float escala) {
        desenhar(p, new Object[]{cabeca}, estilo, ticks, partialTicks, escala);
    }

    /** versao que sabe prender no tronco e nos bracos (asas, chapeus, maos) */
    public static void desenharNoMundo(AbstractClientPlayer p, ModelBiped modelo, String estilo, float ticks, float partialTicks, float escala) {
        desenhar(p, new Object[]{modelo.bipedHead, modelo.bipedBody, modelo.bipedRightArm, modelo.bipedLeftArm}, estilo, ticks, partialTicks, escala);
    }

    /** quanto o jogador desenhado agora esta parado: 0 andando .. 1 parado ha uns segundos; -1 = cartao/menu */
    static float quieto = -1f;
    private static final Map<Integer, float[]> PARADO = new HashMap<Integer, float[]>();

    private static void medirParado(AbstractClientPlayer p, float ticks) {
        float[] s = PARADO.get(p.getEntityId());
        if (s == null) {
            if (PARADO.size() > 200) PARADO.clear();
            s = new float[]{ticks, ticks, 0f};
            PARADO.put(p.getEntityId(), s);
        }
        double dx = p.posX - p.prevPosX, dz = p.posZ - p.prevPosZ;
        float dt = Math.max(0f, Math.min(0.5f, (ticks - s[0]) / 20f));
        s[0] = ticks;
        if (dx * dx + dz * dz > 0.0004) s[1] = ticks;
        boolean parado = (ticks - s[1]) / 20f > 2f;
        s[2] = parado ? Math.min(1f, s[2] + dt / 1.2f) : Math.max(0f, s[2] - dt / 0.7f);
        quieto = s[2];
    }

    private static void desenhar(AbstractClientPlayer p, Object[] partes, String estilo, float ticks, float partialTicks, float escala) {
        Pet pet = pet(estilo);
        if (pet == null) return;
        medirParado(p, ticks);
        int luz = p.getBrightnessForRender(partialTicks);
        Mundo m = partes.length == 1 ? new Mundo((ModelRenderer) partes[0], luz % 65536, luz / 65536)
                : new Mundo((ModelRenderer) partes[0], (ModelRenderer) partes[1], (ModelRenderer) partes[2], (ModelRenderer) partes[3], luz % 65536, luz / 65536);
        m.agachado = partes.length > 1 && p.isSneaking();
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.depthMask(true);
        GlStateManager.color(1f, 1f, 1f, 1f);
        try {
            desenharComTamanho(pet, m, ticks / 20f, escala);
            m.fim();
        } finally {
            GlStateManager.depthMask(true);
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, luz % 65536, luz / 65536);
            GlStateManager.enableTexture2D();
            GlStateManager.enableLighting();
            GlStateManager.color(1f, 1f, 1f, 1f);
            GlStateManager.popMatrix();
        }
    }

    // ---------------------------------------------------------------- telas

    /** Junta as faces ja giradas para a camera e desenha de tras para frente. */
    static final class Tela implements Destino {
        float cg = 1, sg = 0, ci = 1, si = 0;
        float[] pre = I();
        float[] qx = new float[2048 * 4], qy = new float[2048 * 4], qz = new float[2048];
        int[] qc = new int[2048];
        float[] qa = new float[2048];
        int n;
        int[] ordem;

        Tela limpar(float giro, float incl) {
            n = 0;
            ordem = null;
            pre = I();
            camera(giro, incl);
            return this;
        }

        void ordenar() {
            Integer[] o = new Integer[n];
            for (int i = 0; i < n; i++) o[i] = i;
            java.util.Arrays.sort(o, (a, b) -> Float.compare(qz[a], qz[b]));
            ordem = new int[n];
            for (int i = 0; i < n; i++) ordem[i] = o[i];
        }

        void camera(float giro, float incl) {
            cg = cos(Math.toRadians(giro)); sg = sen(Math.toRadians(giro));
            ci = cos(Math.toRadians(incl)); si = sen(Math.toRadians(incl));
        }

        @Override public void cabeca(boolean sim) { }

        private void garantir() {
            if (n < qc.length) return;
            int novo = qc.length * 2;
            qx = java.util.Arrays.copyOf(qx, novo * 4);
            qy = java.util.Arrays.copyOf(qy, novo * 4);
            qz = java.util.Arrays.copyOf(qz, novo);
            qc = java.util.Arrays.copyOf(qc, novo);
            qa = java.util.Arrays.copyOf(qa, novo);
        }

        private final float[] tx = new float[4], ty = new float[4], tz = new float[4];

        /** 4 cantos no espaco P -> camera; dupla = desenha dos dois lados */
        private void add(float[] m, float[] c, int off, int rgb, float a, boolean dupla) {
            float[] mm = mul(pre, m);
            for (int i = 0; i < 4; i++) {
                float x = c[off + i * 3], y = c[off + i * 3 + 1], z = c[off + i * 3 + 2];
                float X = px(mm, x, y, z), Y = py(mm, x, y, z), Z = pz(mm, x, y, z);
                float x2 = X * cg + Z * sg, z2 = -X * sg + Z * cg;
                tx[i] = x2;
                ty[i] = Y * ci - z2 * si;
                tz[i] = Y * si + z2 * ci;
            }
            if (!dupla) {
                float ax = tx[1] - tx[0], ay = ty[1] - ty[0], bx = tx[2] - tx[1], by = ty[2] - ty[1];
                if (ax * by - ay * bx <= 0.00001f) return;
            }
            garantir();
            for (int i = 0; i < 4; i++) {
                qx[n * 4 + i] = tx[i];
                qy[n * 4 + i] = ty[i];
            }
            qz[n] = (tz[0] + tz[1] + tz[2] + tz[3]) * 0.25f;
            qc[n] = rgb;
            qa[n] = a;
            n++;
        }

        @Override
        public void parte(Parte p, float[] m) {
            p.faces();
            float[] mm = mul(pre, m);
            float esc = (float) Math.sqrt((mm[0] * mm[0] + mm[1] * mm[1] + mm[2] * mm[2] + mm[4] * mm[4] + mm[5] * mm[5] + mm[6] * mm[6]
                    + mm[8] * mm[8] + mm[9] * mm[9] + mm[10] * mm[10]) / 3f);
            for (int f = 0; f < p.nf; f++) {
                int o = f * 12;
                for (int i = 0; i < 4; i++) {
                    float x = p.fv[o + i * 3], y = p.fv[o + i * 3 + 1], z = p.fv[o + i * 3 + 2];
                    float X = px(mm, x, y, z), Y = py(mm, x, y, z), Z = pz(mm, x, y, z);
                    float x2 = X * cg + Z * sg, z2 = -X * sg + Z * cg;
                    tx[i] = x2;
                    ty[i] = Y * ci - z2 * si;
                    tz[i] = Y * si + z2 * ci;
                }
                float ax = tx[1] - tx[0], ay = ty[1] - ty[0], bx = tx[2] - tx[1], by = ty[2] - ty[1];
                if (ax * by - ay * bx <= 0.00001f) continue;
                garantir();
                for (int i = 0; i < 4; i++) {
                    qx[n * 4 + i] = tx[i];
                    qy[n * 4 + i] = ty[i];
                }
                qz[n] = (tz[0] + tz[1] + tz[2] + tz[3]) * 0.25f + p.fp[f] * esc;
                qc[n] = p.fc[f];
                qa[n] = 1f;
                n++;
            }
        }

        private final float[] cx = new float[12];

        @Override
        public void caixa(float[] m, float x0, float y0, float z0, float x1, float y1, float z1, int rgb, float a, boolean brilho) {
            for (int d = 0; d < 6; d++) {
                float[] q = CANTOS[d];
                for (int i = 0; i < 4; i++) {
                    cx[i * 3] = q[i * 3] == 0 ? x0 : x1;
                    cx[i * 3 + 1] = q[i * 3 + 1] == 0 ? y0 : y1;
                    cx[i * 3 + 2] = q[i * 3 + 2] == 0 ? z0 : z1;
                }
                add(m, cx, 0, brilho ? rgb : misturar(rgb, 0, 1f - SOMBRA[d]), a, false);
            }
        }

        @Override
        public void quad(float[] m, float[] q, int rgb, float a, boolean aditivo) {
            add(m, q, 0, rgb, a * (aditivo ? 0.8f : 1f), true);
        }

        float[] limites() {
            float x0 = 1e9f, x1 = -1e9f, y0 = 1e9f, y1 = -1e9f;
            for (int i = 0; i < n * 4; i++) {
                x0 = Math.min(x0, qx[i]); x1 = Math.max(x1, qx[i]);
                y0 = Math.min(y0, qy[i]); y1 = Math.max(y1, qy[i]);
            }
            return new float[]{x0, y0, x1, y1};
        }

        /** tela: x = ox + x*s ; y = oy - y*s */
        void desenhar(float ox, float oy, float s) {
            if (n == 0) return;
            if (ordem == null || ordem.length != n) ordenar();
            GlStateManager.disableTexture2D();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.disableCull();
            GlStateManager.shadeModel(GL11.GL_FLAT);
            Tessellator t = Tessellator.getInstance();
            WorldRenderer w = t.getWorldRenderer();
            w.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
            for (int o : ordem) {
                int f = o, c = qc[f];
                float r = ((c >> 16) & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f, a = qa[f];
                for (int i = 0; i < 4; i++) w.pos(ox + qx[f * 4 + i] * s, oy - qy[f * 4 + i] * s, 0).color(r, g, b, a).endVertex();
            }
            t.draw();
            GlStateManager.enableTexture2D();
            com.umbra.render.Draw.begin();
        }
    }

    private static final Map<String, Tela> PARADOS = new HashMap<String, Tela>();
    private static final Tela VIVO = new Tela(), CENA = new Tela(), ATRAS = new Tela(), FRENTE = new Tela();
    private static final Map<String, float[]> LIMITES = new HashMap<String, float[]>();

    /** Desenho do pet sozinho num cartao (x, y, w, h). t em segundos; animado = girando/mexendo (mouse em cima). */
    public static void cartao(String estilo, float x, float y, float w, float h, float giro, float t, boolean animado) {
        Pet pet = pet(estilo);
        if (pet == null) return;
        Tela tela;
        if (animado) {
            tela = VIVO.limpar(giro, 12f);
            pet.cartao(tela, t);
        } else {
            tela = PARADOS.get(estilo);
            if (tela == null) {
                tela = new Tela().limpar(0f, 12f);
                pet.cartao(tela, 0.35f);
                tela.ordenar();
                PARADOS.put(estilo, tela);
                LIMITES.put(estilo, tela.limites());
            }
        }
        float[] lim = animado ? tela.limites() : LIMITES.get(estilo);
        float bw = lim[2] - lim[0], bh = lim[3] - lim[1];
        if (bw <= 0 || bh <= 0) return;
        float s = Math.min((w * 0.86f) / bw, (h * 0.86f) / bh);
        float ox = x + w / 2f - (lim[0] + bw / 2f) * s, oy = y + h / 2f + (lim[1] + bh / 2f) * s;
        tela.desenhar(ox, oy, s);
    }

    /**
     * Pet junto do boneco 3D (BonecoSkin), com a mesma camera: o que fica atras do boneco e desenhado antes dele.
     * cx, pe, altura, giro, incl = os mesmos do BonecoSkin.desenhar.
     */
    public static void cena(String estilo, float cx, float pe, float altura, float giro, float incl, float t, Runnable boneco) {
        cena(estilo, cx, pe, altura, giro, incl, t, boneco, 1f);
    }

    public static void cena(String estilo, float cx, float pe, float altura, float giro, float incl, float t, Runnable boneco, float escala) {
        Pet pet = pet(estilo);
        if (pet == null) {
            boneco.run();
            return;
        }
        quieto = -1f;
        Tela tela = CENA.limpar(giro, incl);
        tela.pre = T(0, -16, 0);
        desenharComTamanho(pet, tela, t, escala);
        float s = altura / 32f, baseY = pe - 16f * s;
        // atras do boneco = mais fundo que o meio do corpo
        Tela atras = ATRAS.limpar(giro, incl), frente = FRENTE.limpar(giro, incl);
        for (int i = 0; i < tela.n; i++) {
            Tela d = atrasDoBoneco(tela, i) ? atras : frente;
            d.garantir();
            System.arraycopy(tela.qx, i * 4, d.qx, d.n * 4, 4);
            System.arraycopy(tela.qy, i * 4, d.qy, d.n * 4, 4);
            d.qz[d.n] = tela.qz[i];
            d.qc[d.n] = tela.qc[i];
            d.qa[d.n] = tela.qa[i];
            d.n++;
        }
        atras.desenhar(cx, baseY, s);
        boneco.run();
        frente.desenhar(cx, baseY, s);
    }

    /** caixas do boneco parado no espaco da camera (pes em y=-16): cabeca, tronco, bracos e pernas */
    private static final float[][] BONECO = {{-4, 8, -4, 4, 16, 4}, {-4, -4, -2, 4, 8, 2}, {-8, -4, -2, -4, 8, 2}, {4, -4, -2, 8, 8, 2}, {-4, -16, -2, 4, -4, 2}};

    /** a face fica escondida atras do boneco? (o raio do meio dela ate a camera bate no corpo) */
    static boolean atrasDoBoneco(Tela t, int i) {
        float vx = (t.qx[i * 4] + t.qx[i * 4 + 1] + t.qx[i * 4 + 2] + t.qx[i * 4 + 3]) * 0.25f;
        float vy = (t.qy[i * 4] + t.qy[i * 4 + 1] + t.qy[i * 4 + 2] + t.qy[i * 4 + 3]) * 0.25f;
        float vz = t.qz[i];
        float z2 = -vy * t.si + vz * t.ci, y = vy * t.ci + vz * t.si;
        float x = vx * t.cg - z2 * t.sg, z = vx * t.sg + z2 * t.cg;
        float dx = -t.ci * t.sg, dy = t.si, dz = t.ci * t.cg;
        float[] o = {x, y, z}, dd = {dx, dy, dz};
        for (float[] b : BONECO) {
            float t0 = -1e9f, t1 = 1e9f;
            boolean ok = true;
            for (int k = 0; k < 3 && ok; k++) {
                float lo = b[k], hi = b[k + 3];
                if (Math.abs(dd[k]) < 1e-6f) {
                    if (o[k] < lo || o[k] > hi) ok = false;
                } else {
                    float a = (lo - o[k]) / dd[k], c = (hi - o[k]) / dd[k];
                    t0 = Math.max(t0, Math.min(a, c));
                    t1 = Math.min(t1, Math.max(a, c));
                    if (t0 > t1) ok = false;
                }
            }
            if (ok && t1 > 0.05f) return true;
        }
        return false;
    }

    private static final Escalado GRAVADOR = new Escalado();

    static void desenharComTamanho(Pet pet, Destino d, float t, float escala) {
        if (Math.abs(escala - 1f) < 0.01f) {
            pet.desenhar(d, t);
            return;
        }
        Escalado g = GRAVADOR.limpar();
        pet.desenhar(g, t);
        g.tocar(d, Math.max(0.3f, Math.min(3f, escala)), pet.noChao(), pet.ancora());
    }

    /** Grava o que o pet desenha e repete tudo maior ou menor em volta do meio dele. */
    static final class Escalado implements Destino {
        private static final class Op {
            int tipo; Parte p; float[] m, f; int cor; float a; boolean b;
        }

        private final List<Op> ops = new ArrayList<Op>();
        private final float[] soma = new float[20];
        private int emCabeca;

        Escalado limpar() {
            ops.clear();
            java.util.Arrays.fill(soma, 0f);
            emCabeca = CORPO;
            return this;
        }

        private Op op(int tipo, float[] m) {
            Op o = new Op();
            o.tipo = tipo;
            o.m = m == null ? null : m.clone();
            ops.add(o);
            return o;
        }

        @Override
        public void parte(Parte p, float[] m) {
            Op o = op(0, m);
            o.p = p;
            float[] c = p.centro();
            float w = Math.max(1, p.nf);
            int k = emCabeca * 4;
            soma[k] += px(m, c[0], c[1], c[2]) * w;
            soma[k + 1] += py(m, c[0], c[1], c[2]) * w;
            soma[k + 2] += pz(m, c[0], c[1], c[2]) * w;
            soma[k + 3] += w;
        }

        @Override
        public void caixa(float[] m, float x0, float y0, float z0, float x1, float y1, float z1, int rgb, float a, boolean brilho) {
            Op o = op(1, m);
            o.f = new float[]{x0, y0, z0, x1, y1, z1};
            o.cor = rgb; o.a = a; o.b = brilho;
        }

        @Override
        public void quad(float[] m, float[] q, int rgb, float a, boolean aditivo) {
            Op o = op(2, m);
            o.f = q.clone();
            o.cor = rgb; o.a = a; o.b = aditivo;
        }

        @Override
        public void cabeca(boolean sim) {
            membro(sim ? CABECA : CORPO);
        }

        @Override
        public void membro(int qual) {
            op(3, null).cor = qual;
            emCabeca = qual;
        }

        /** cresce em volta do meio; maior = se afasta um pouco do corpo do jogador; no chao = pes continuam no chao */
        private float[] em(int k, float esc, boolean chao, float[] ancora) {
            if (ancora != null) return mul(T(ancora[0], ancora[1], ancora[2]), S(esc), T(-ancora[0], -ancora[1], -ancora[2]));
            if (soma[k + 3] <= 0) return S(esc);
            float x = soma[k] / soma[k + 3], y = soma[k + 1] / soma[k + 3], z = soma[k + 2] / soma[k + 3];
            float fora = k == 0 && esc > 1f ? 1f + (esc - 1f) * 0.5f : 1f;
            float y0 = k == 0 && chao ? 0f : y;
            return mul(T(x * fora, y0, z * fora), S(esc), T(-x, -y0, -z));
        }

        void tocar(Destino d, float esc, boolean chao, float[] ancora) {
            float[][] por = new float[5][];
            for (int i = 0; i < 5; i++) por[i] = em(i * 4, esc, chao && i == 0, ancora);
            float[] c = por[0];
            for (Op o : ops) {
                switch (o.tipo) {
                    case 0: d.parte(o.p, mul(c, o.m)); break;
                    case 1: d.caixa(mul(c, o.m), o.f[0], o.f[1], o.f[2], o.f[3], o.f[4], o.f[5], o.cor, o.a, o.b); break;
                    case 2: d.quad(mul(c, o.m), o.f, o.cor, o.a, o.b); break;
                    default: d.membro(o.cor); c = por[Math.max(0, Math.min(4, o.cor))];
                }
            }
        }
    }

    // =====================================================================
    // os pets
    // =====================================================================

    abstract static class Pet {
        boolean pronto;

        abstract void montar();

        /** no espaco P, em volta do jogador. t em segundos */
        abstract void desenhar(Destino d, float t);

        /** sozinho, para o cartao */
        abstract void cartao(Destino d, float t);

        /** anda no chao (o tamanho cresce a partir dos pes) */
        boolean noChao() {
            return false;
        }

        /** ponto fixo para crescer/diminuir (asas crescem a partir das costas); null = meio da peca */
        float[] ancora() {
            return null;
        }
    }

    // ------------------------------------------------------------------
    // 1) DRAGAO SOMBRIO: dragaozinho preto de olhos brancos que voa em volta e passa por portais dourados
    // ------------------------------------------------------------------

    static final class Sombra extends Pet {
        Parte corpo, cabeca, mandibula, asaD, asaE, c1, c2, c3, pFD, pFE, pTD, pTE, portal;

        static final Tinta ESCAMA = (x, y, z) -> {
            int h = hash(x, y, z, 11) % 10;
            boolean borda = ((x + 64) + (z + 64) / 2 + (y + 64) / 2) % 3 == 0;
            if (h == 0) return 0x3A3A46;
            return borda ? 0x22222A : (h < 5 ? 0x2C2C35 : 0x30303A);
        };
        static final Tinta ESCURO = ruido(12, 0x18181E, 0x1D1D24, 0x15151A);
        static final Tinta BARRIGA = (x, y, z) -> ((z + 64) % 2 == 0) ? 0x4E4E5C : 0x43434F;
        static final Tinta OSSO = (x, y, z) -> {
            int h = hash(x, y, z, 15) % 3;
            return h == 0 ? 0xB4B4C0 : (h == 1 ? 0x9A9AA6 : 0xA6A6B2);
        };
        static final Tinta MEMB = ruido(16, 0x1A1A21, 0x202028, 0x16161C, 0x1D1D25);
        static final Tinta ESPINHO = (x, y, z) -> hash(x, y, z, 17) % 2 == 0 ? 0x17171C : 0x1E1E25;

        /** espinho que deita para tras, com a ponta clara */
        static void espinho(Parte p, float x, float y, float z, float alt) {
            final float y0 = y, a = alt;
            p.tubo(new float[][]{{x, y, z}, {x, y + alt, z - alt * 0.7f}}, 0.85f, 0.35f,
                    (vx, vy, vz) -> vy + 0.5f > y0 + a * 0.75f ? 0x6A6A78 : ESPINHO.c(vx, vy, vz));
        }

        @Override
        void montar() {
            corpo = new Parte(0, 4, 0);
            corpo.bola(-0.5f, 4.2f, -1.2f, 3.7f, 3.3f, 6.4f, ESCAMA);
            corpo.pinta(-4, 0, -8, 3, 2, 6, BARRIGA);
            corpo.tubo(new float[][]{{-0.5f, 5f, 3.5f}, {-0.5f, 7.2f, 7f}, {-0.5f, 8.8f, 9.6f}}, 2.6f, 2.1f, ESCAMA);
            corpo.pinta(-3, 3, 4, 2, 6, 10, (x, y, z) -> {
                int c = corpo.get(x, y, z);
                return y <= 5 && (c & 0xFFFFFF) != 0 && corpo.tem(x, y - 1, z) == false ? BARRIGA.c(x, y, z) : c;
            });
            float[][] costas = {{9.5f, 11.2f, 2.2f}, {7.5f, 10.3f, 2.6f}, {5.0f, 8.7f, 3.0f}, {2.5f, 7.9f, 3.4f}, {0f, 7.7f, 3.4f},
                    {-2.5f, 7.6f, 3.0f}, {-5f, 7.1f, 2.6f}};
            for (float[] e : costas) espinho(corpo, -0.5f, e[1] - 0.6f, e[0], e[2]);

            // ---- cabeca
            cabeca = new Parte(-0.5f, 9.5f, 9.5f);
            cabeca.caixa(-3, 8, 9, 2, 12, 14, ESCAMA);          // cranio
            cabeca.caixa(-2, 8, 15, 1, 10, 19, ESCAMA);         // focinho
            cabeca.caixa(-2, 11, 15, 1, 11, 16, ESCAMA);
            cabeca.caixa(-3, 13, 10, 2, 13, 12, ESCAMA);        // topo
            cabeca.caixa(-3, 12, 12, -2, 12, 14, ESCURO);       // sobrancelhas
            cabeca.caixa(1, 12, 12, 2, 12, 14, ESCURO);
            cabeca.caixa(-1, 11, 17, 0, 11, 18, ESCURO);        // crista do focinho
            cabeca.set(-2, 10, 19, 0x08080A); cabeca.set(1, 10, 19, 0x08080A); // narinas
            // olhos brancos brilhando (aparecem de frente e de lado)
            int W = 0xF4F6FF | BRILHO, P = 0x0A0A0E;
            for (int lado = 0; lado < 2; lado++) {
                int x = lado == 0 ? -3 : 2;
                cabeca.set(x, 11, 14, W); cabeca.set(x, 10, 14, W);
                cabeca.set(x, 11, 13, W); cabeca.set(x, 10, 13, P);
                cabeca.set(x, 11, 12, 0xD8DCEC | BRILHO);
            }
            // dentes do maxilar de cima
            int D = 0xF2F2F2;
            cabeca.set(-2, 7, 18, D); cabeca.set(1, 7, 18, D); cabeca.set(-2, 6, 18, 0xE4E4E4); cabeca.set(1, 6, 18, 0xE4E4E4);
            cabeca.set(-2, 7, 16, D); cabeca.set(1, 7, 16, D); cabeca.set(-2, 7, 14, D); cabeca.set(1, 7, 14, D);
            // chifres para tras, curvados
            for (int lado = -1; lado <= 1; lado += 2) {
                float x0 = lado < 0 ? -2.2f : 1.2f, l = lado;
                cabeca.tubo(new float[][]{{x0, 13, 11}, {x0 + l * 0.8f, 15, 8.5f}, {x0 + l * 1.3f, 16, 5.5f}, {x0 + l * 1.2f, 15.6f, 2.8f}},
                        1.15f, 0.35f, (x, y, z) -> z < 6 ? 0xC8C8D4 : OSSO.c(x, y, z));
                cabeca.tubo(new float[][]{{x0 + l * 1.2f, 10.5f, 10}, {x0 + l * 3.4f, 11.2f, 7.5f}}, 0.7f, 0.35f, ESPINHO);
                cabeca.tubo(new float[][]{{x0 + l * 1.2f, 8.8f, 10.5f}, {x0 + l * 3.2f, 8.6f, 8f}}, 0.6f, 0.3f, ESPINHO);
            }
            mandibula = new Parte(-0.5f, 8, 10);
            mandibula.caixa(-2, 6, 10, 1, 7, 18, ESCAMA);
            mandibula.pinta(-2, 6, 10, 1, 6, 18, BARRIGA);
            mandibula.caixa(-1, 7, 11, 0, 7, 17, cor(0x3A0A12));   // boca por dentro
            mandibula.set(-2, 8, 17, D); mandibula.set(1, 8, 17, D); mandibula.set(-2, 8, 15, D); mandibula.set(1, 8, 15, D);

            // ---- asas de morcego abertas (plano horizontal)
            asaD = asa(-1);
            asaE = asa(1);

            // ---- cauda em 3 partes, terminando numa ponta de lanca
            c1 = new Parte(-0.5f, 3.6f, -7);
            c1.tubo(new float[][]{{-0.5f, 3.6f, -6.5f}, {-0.5f, 3.2f, -12}}, 2.2f, 1.7f, ESCAMA);
            espinho(c1, -0.5f, 5f, -8.5f, 2.2f);
            espinho(c1, -0.5f, 4.8f, -11f, 1.9f);
            c2 = new Parte(-0.5f, 3.2f, -12);
            c2.tubo(new float[][]{{-0.5f, 3.2f, -12}, {-0.5f, 2.7f, -17.5f}}, 1.7f, 1.15f, ESCAMA);
            espinho(c2, -0.5f, 4.3f, -14f, 1.7f);
            espinho(c2, -0.5f, 3.9f, -16.5f, 1.4f);
            c3 = new Parte(-0.5f, 2.7f, -17.5f);
            c3.tubo(new float[][]{{-0.5f, 2.7f, -17.5f}, {-0.5f, 2.4f, -22}}, 1.15f, 0.6f, ESCAMA);
            c3.placa(new float[][]{{-0.5f, -21}, {-4f, -24.5f}, {-0.5f, -29.5f}, {3f, -24.5f}}, 'y', 2, (x, y, z) -> {
                boolean beira = !dentro(new float[][]{{-0.5f, -22}, {-3f, -24.5f}, {-0.5f, -28.5f}, {2f, -24.5f}}, x + 0.5f, z + 0.5f);
                return beira ? 0x50505E : 0x2A2A33;
            });

            // ---- pernas (recolhidas no voo)
            pFD = perna(-1, 2.5f, false);
            pFE = perna(1, 2.5f, false);
            pTD = perna(-1, -5f, true);
            pTE = perna(1, -5f, true);

            portal = new Parte(0, 0, 0);
            for (int x = -12; x <= 11; x++)
                for (int y = -12; y <= 11; y++) {
                    float r = (float) Math.sqrt((x + 0.5f) * (x + 0.5f) + (y + 0.5f) * (y + 0.5f));
                    float borda = 10.6f + (hash(x, y, 0, 21) % 3) * 0.45f - 0.45f;
                    if (r > borda) continue;
                    int c;
                    if (r > borda - 2.2f) {
                        int hsh = hash(x, y, 0, 22) % 10;
                        c = hsh == 0 ? 0x2A1A08 : (hsh < 4 ? 0xFF9A10 : (hsh < 7 ? 0xFFB21A : 0xFFD43A));
                    } else if (r > borda - 3.4f) c = 0xFFE6A8;
                    else c = hash(x, y, 0, 23) % 4 == 0 ? 0xFFF4DA : 0xFFFCF2;
                    portal.set(x, y, 0, c | BRILHO);
                }
        }

        private static Parte asa(int lado) {
            float r = lado;
            Parte a = new Parte(r * 2.8f, 7, 2.5f);
            float[][] poli = {{r * 2.5f, 4}, {r * 7, 6}, {r * 12, 5.5f}, {r * 17, 2.5f}, {r * 21, -1.5f}, {r * 17.5f, -3},
                    {r * 16.5f, -8.5f}, {r * 13.5f, -6}, {r * 11.5f, -10.5f}, {r * 9, -7}, {r * 6.5f, -9.5f}, {r * 4.5f, -5}, {r * 2.5f, -2}};
            a.placa(poli, 'y', 7, MEMB);
            Tinta osso = (x, y, z) -> hash(x, y, z, 18) % 3 == 0 ? 0x40404C : 0x363640;
            a.tubo(new float[][]{{r * 2.5f, 7.4f, 3}, {r * 7, 7.9f, 6}, {r * 12, 7.9f, 5.5f}, {r * 21, 7.4f, -1.5f}}, 1.05f, 0.5f, osso);
            a.tubo(new float[][]{{r * 12, 7.8f, 5.5f}, {r * 16.5f, 7.3f, -8.5f}}, 0.6f, 0.45f, osso);
            a.tubo(new float[][]{{r * 11.6f, 7.8f, 5.5f}, {r * 11.5f, 7.3f, -10.5f}}, 0.6f, 0.45f, osso);
            a.tubo(new float[][]{{r * 10.8f, 7.8f, 5.8f}, {r * 6.5f, 7.3f, -9.5f}}, 0.6f, 0.45f, osso);
            a.tubo(new float[][]{{r * 12, 8.2f, 5.8f}, {r * 12.6f, 9.6f, 7.5f}}, 0.55f, 0.35f, OSSO); // garra do dedao
            // beirada rasgadinha
            for (int i = 0; i < 18; i++) {
                int x = (int) (r * (5 + hash(i, 0, 0, 19) % 15)), z = -10 + hash(i, 1, 0, 20) % 8;
                if (a.tem(x, 7, z) && !a.tem(x, 7, z - 1)) a.tira(x, 7, z);
            }
            return a;
        }

        private static Parte perna(int lado, float z, boolean tras) {
            float l = lado, x0 = lado < 0 ? -3.6f : 2.6f;
            Parte p = new Parte(x0, 3.2f, z);
            float coxa = tras ? 1.6f : 1.2f;
            p.tubo(new float[][]{{x0, 3.2f, z}, {x0 + l * 0.7f, 0.2f, z + (tras ? 1.4f : 1)}}, coxa, 1.0f, ESCAMA);
            p.tubo(new float[][]{{x0 + l * 0.7f, 0.2f, z + (tras ? 1.4f : 1)}, {x0 + l * 0.6f, -2.4f, z - 0.2f}}, 1.0f, 0.8f, ESCAMA);
            float fx = x0 + l * 0.6f;
            p.caixa((int) Math.floor(fx) - 1, -3, (int) Math.floor(z) - 1, (int) Math.floor(fx) + 1, -3, (int) Math.floor(z) + 1, ESCURO);
            for (int g = -1; g <= 1; g++) p.set((int) Math.floor(fx) + g, -3, (int) Math.floor(z) + 2, 0xB4B4C0);
            return p;
        }

        void corpoTodo(Destino d, float[] raiz, float t) {
            float bate = 30f * sen(t * Math.PI * 2 * 1.4);
            float boca = (float) Math.pow(Math.max(0, sen(t * 0.9)), 10) * 28f;
            float onda = 14f;
            d.parte(corpo, raiz);
            float[] mc = mul(raiz, giro(cabeca, 6f * sen(t * 1.3) - boca * 0.3f, 10f * sen(t * 0.8), 0));
            d.parte(cabeca, mc);
            d.parte(mandibula, mul(mc, giro(mandibula, 4f + boca, 0, 0)));
            d.parte(asaD, mul(raiz, giro(asaD, 0, 0, bate)));
            d.parte(asaE, mul(raiz, giro(asaE, 0, 0, -bate)));
            float[] m1 = mul(raiz, giro(c1, 5f * sen(t * 2.2), onda * sen(t * 2.6), 0));
            float[] m2 = mul(m1, giro(c2, 4f * sen(t * 2.2 - 0.6), onda * sen(t * 2.6 - 0.8), 0));
            float[] m3 = mul(m2, giro(c3, 3f * sen(t * 2.2 - 1.2), onda * sen(t * 2.6 - 1.6), 0));
            d.parte(c1, m1);
            d.parte(c2, m2);
            d.parte(c3, m3);
            float rec = 28f + 6f * sen(t * 1.7);
            d.parte(pFD, mul(raiz, giro(pFD, rec, 0, 0)));
            d.parte(pFE, mul(raiz, giro(pFE, rec + 6f * sen(t * 3), 0, 0)));
            d.parte(pTD, mul(raiz, giro(pTD, rec + 14f, 0, 0)));
            d.parte(pTE, mul(raiz, giro(pTE, rec + 14f - 6f * sen(t * 3), 0, 0)));
        }

        static final float CICLO = 16f, ESC = 0.62f, PORTAL = 1.05f;

        /** onde o dragao esta (P) e para onde olha, sem portal */
        float[] posicao(float t, float extra) {
            float ang = 360f / 7f * t + extra;
            double a = Math.toRadians(ang);
            float r = 18f + 2f * sen(t * 0.9);
            float y = 22f + 4f * sen(t * 1.3);
            return new float[]{cos(a) * r, y, sen(a) * r, -ang};
        }

        @Override
        void desenhar(Destino d, float t) {
            int n = (int) Math.floor(t / CICLO);
            float tc = t - n * CICLO;
            float extra = n * 180f + (tc >= 11.2f ? 180f : 0f);
            float[] p = posicao(t, extra);
            float esc = 1f;
            if (tc >= 10.45f && tc < 10.6f) esc = 1f - (tc - 10.45f) / 0.15f;
            else if (tc >= 10.6f && tc < 11.2f) esc = 0f;
            else if (tc >= 11.2f && tc < 11.35f) esc = (tc - 11.2f) / 0.15f;
            if (esc > 0.01f) {
                float[] raiz = mul(T(p[0], p[1], p[2]), RY(p[3]), RZ(-14f), RX(4f * sen(t * 1.3)), S(ESC), T(0, 0, 8f), S(esc), T(0, 0, -8f));
                corpoTodo(d, raiz, t);
            }
            float a1 = entre(tc, 10.0f, 10.35f) * (1f - entre(tc, 10.7f, 11.05f));
            if (a1 > 0.01f) anel(d, posicao(n * CICLO + 10.55f, n * 180f), a1, t);
            float a2 = entre(tc, 10.85f, 11.2f) * (1f - entre(tc, 11.55f, 11.9f));
            if (a2 > 0.01f) anel(d, posicao(n * CICLO + 11.3f, n * 180f + 180f), a2, t);
        }

        private void anel(Destino d, float[] q, float abre, float t) {
            float s = liso(0f, 1f, abre) * PORTAL;
            float[] m = mul(T(q[0], q[1] + 3f, q[2]), RY(q[3]), T(0, 0, 10f * ESC), RZ(t * 40f), S(s));
            d.parte(portal, m);
            float[] g = new float[12];
            for (int k = 0; k < 16; k++) {
                double a0 = Math.PI * 2 * k / 16, a1 = Math.PI * 2 * (k + 1) / 16;
                float r0 = 10.5f, r1 = 14.5f;
                g[0] = cos(a0) * r0; g[1] = sen(a0) * r0; g[2] = 0.6f;
                g[3] = cos(a0) * r1; g[4] = sen(a0) * r1; g[5] = 0.6f;
                g[6] = cos(a1) * r1; g[7] = sen(a1) * r1; g[8] = 0.6f;
                g[9] = cos(a1) * r0; g[10] = sen(a1) * r0; g[11] = 0.6f;
                d.quad(m, g.clone(), 0xFFC040, 0.22f * abre, true);
            }
        }

        @Override
        void cartao(Destino d, float t) {
            corpoTodo(d, mul(RX(22f), RY(-38f)), t);
        }
    }

    // ------------------------------------------------------------------
    // 2) ZUMBI E GALINHA: os dois juntos do lado do ombro; de vez em quando o zumbi
    //    sobe na sua cabeca e a galinha desce para ciscar no chao
    // ------------------------------------------------------------------

    static final class Jockey extends Pet {
        Parte zCab, zCorpo, zBD, zBE, zPD, zPE;
        Parte gCab, gCorpo, gAD, gAE, gPD, gPE;

        static final Tinta PELE = ruido(31, 0x5E8E2E, 0x6A9C38, 0x557F27, 0x74A63F, 0x62932F);
        static final Tinta CABELO = ruido(32, 0x2B2521, 0x372E28, 0x221D1A, 0x2E2723);
        static final Tinta CAMISA = ruido(33, 0x2FB3B3, 0x39C1BF, 0x28A1A2, 0x33B9B8);
        static final Tinta CALCA = ruido(34, 0x3A43A8, 0x323A96, 0x4049B4);
        static final Tinta PENA = ruido(35, 0xF4F4F4, 0xEAEAEA, 0xFFFFFF, 0xE2E2E2);
        static final Tinta LARANJA = ruido(36, 0xF0A020, 0xE89018, 0xF6B030);

        @Override
        void montar() {
            // ---- zumbi bebe (cabecao)
            zCab = new Parte(-0.5f, 9, -0.5f);
            zCab.caixa(-4, 9, -4, 3, 16, 3, PELE);
            zCab.caixa(-4, 16, -4, 3, 16, 3, CABELO);
            zCab.caixa(-4, 13, -4, 3, 15, -4, CABELO);           // nuca
            zCab.caixa(-4, 14, -4, -4, 15, 3, CABELO);           // lados
            zCab.caixa(3, 14, -4, 3, 15, 3, CABELO);
            zCab.caixa(-4, 15, 3, 3, 15, 3, CABELO);             // franja
            int[] franja = {1, 0, 1, 1, 0, 1, 0, 1};
            for (int i = 0; i < 8; i++) if (franja[i] == 1) zCab.set(-4 + i, 14, 3, CABELO.c(i, 14, 3));
            zCab.set(-4, 13, 3, 0x2B2521); zCab.set(3, 13, 3, 0x2B2521); zCab.set(-4, 13, 2, 0x2B2521); zCab.set(3, 13, 2, 0x2B2521);
            // tufos espetados
            zCab.set(-3, 17, 0, 0x2B2521); zCab.set(1, 17, -2, 0x2B2521); zCab.set(-4, 17, -3, 0x221D1A); zCab.set(3, 16, 4, 0x2B2521);
            // olhos
            int A = 0xE6D35A, B = 0xFFFFFF, K = 0x101010;
            zCab.set(-4, 12, 3, A); zCab.set(-4, 11, 3, A);
            zCab.set(-3, 12, 3, K); zCab.set(-2, 12, 3, B); zCab.set(-3, 11, 3, K); zCab.set(-2, 11, 3, K);
            zCab.set(3, 12, 3, A); zCab.set(3, 11, 3, A);
            zCab.set(2, 12, 3, K); zCab.set(1, 12, 3, B); zCab.set(2, 11, 3, K); zCab.set(1, 11, 3, K);
            zCab.set(-1, 10, 3, 0x203414); zCab.set(0, 10, 3, 0x203414);
            zCab.set(-3, 13, 3, 0x46701F); zCab.set(2, 13, 3, 0x46701F);

            zCorpo = new Parte(0, 3, 0);
            zCorpo.caixa(-3, 3, -2, 2, 8, 0, CAMISA);
            zCorpo.pinta(-3, 3, -2, 2, 3, 0, ruido(37, 0x248C8C, 0x2A9696));
            zBD = new Parte(-4.5f, 7, -1);
            zBD.caixa(-5, 6, -2, -4, 7, 2, CAMISA);
            zBD.caixa(-5, 6, 3, -4, 7, 5, PELE);
            zBE = new Parte(3.5f, 7, -1);
            zBE.caixa(3, 6, -2, 4, 7, 2, CAMISA);
            zBE.caixa(3, 6, 3, 4, 7, 5, PELE);
            zPD = new Parte(-1.5f, 3, -1);
            zPD.caixa(-3, 0, -2, -1, 2, 0, CALCA);
            zPE = new Parte(1, 3, -1);
            zPE.caixa(0, 0, -2, 2, 2, 0, CALCA);

            // ---- galinha
            gCorpo = new Parte(0, 4, 0);
            gCorpo.caixa(-3, 4, -4, 2, 9, 3, PENA);
            gCorpo.caixa(-2, 7, -6, 1, 10, -5, PENA);            // rabinho
            gCab = new Parte(-0.5f, 9, 4);
            gCab.caixa(-2, 9, 3, 1, 14, 5, PENA);
            gCab.caixa(-2, 11, 6, 1, 12, 8, ruido(38, 0xF0B020, 0xE6A21A, 0xF6BE30));
            gCab.caixa(-1, 9, 6, 0, 10, 7, ruido(39, 0xD42020, 0xC01818));
            gCab.set(-2, 12, 5, 0x111111); gCab.set(-2, 13, 5, 0x111111); gCab.set(-1, 13, 5, 0x111111);
            gCab.set(1, 12, 5, 0x111111); gCab.set(1, 13, 5, 0x111111); gCab.set(0, 13, 5, 0x111111);
            gAD = new Parte(-3.5f, 9, 0);
            gAD.caixa(-4, 5, -3, -4, 8, 2, ruido(40, 0xEDEDED, 0xDCDCDC));
            gAE = new Parte(2.5f, 9, 0);
            gAE.caixa(3, 5, -3, 3, 8, 2, ruido(41, 0xEDEDED, 0xDCDCDC));
            gPD = new Parte(-1.5f, 4, 0.5f);
            gPD.caixa(-2, 1, 0, -2, 3, 0, LARANJA);
            gPD.caixa(-3, 0, -1, -1, 0, 1, LARANJA);
            gPE = new Parte(1.5f, 4, 0.5f);
            gPE.caixa(1, 1, 0, 1, 3, 0, LARANJA);
            gPE.caixa(0, 0, -1, 2, 0, 1, LARANJA);
        }

        void zumbi(Destino d, float[] raiz, float t, boolean sentado) {
            float braco = -6f + 7f * sen(t * 3.1);
            float perna = sentado ? -82f : 12f * sen(t * 2.6);
            d.parte(zCorpo, raiz);
            d.parte(zCab, mul(raiz, giro(zCab, 3f * sen(t * 1.9), 12f * sen(t * 0.8), 0)));
            d.parte(zBD, mul(raiz, giro(zBD, braco, 0, 0)));
            d.parte(zBE, mul(raiz, giro(zBE, -braco - 4f, 0, 0)));
            d.parte(zPD, mul(raiz, giro(zPD, perna, 0, sentado ? 4f : 0f)));
            d.parte(zPE, mul(raiz, giro(zPE, sentado ? perna : -perna, 0, sentado ? -4f : 0f)));
        }

        void galinha(Destino d, float[] raiz0, float t, boolean andando, boolean batendo) {
            float[] raiz = mul(raiz0, S(G));
            float passo = andando ? 32f * sen(t * 9) : 0f;
            float bica = andando && (t % 2.4f) < 0.5f ? 38f * sen((t % 2.4f) / 0.5f * Math.PI) : 4f * sen(t * 2);
            float asa = batendo ? 40f * Math.abs(sen(t * 20)) : ((t % 3f) < 0.45f ? 30f * Math.abs(sen(t * 22)) : 0f);
            d.parte(gCorpo, raiz);
            d.parte(gCab, mul(raiz, giro(gCab, bica, 0, 0)));
            d.parte(gAD, mul(raiz, giro(gAD, 0, 0, -asa)));
            d.parte(gAE, mul(raiz, giro(gAE, 0, 0, asa)));
            d.parte(gPD, mul(raiz, giro(gPD, passo, 0, 0)));
            d.parte(gPE, mul(raiz, giro(gPE, -passo, 0, 0)));
        }

        static final float E = 0.55f, CICLO = 28f, G = 1.45f;
        static final float[] OMBRO = {-13f, 24f, 3f};

        float[] chao(float t) {
            float a = t * 40f;
            double r = Math.toRadians(a);
            return new float[]{cos(r) * 15f, 0f, sen(r) * 15f, -a};
        }

        @Override
        void desenhar(Destino d, float t) {
            float tc = t % CICLO;
            float boia = 1.4f * sen(t * 2.2);
            float[] ombro = {OMBRO[0], OMBRO[1] + boia, OMBRO[2]};
            float[] dupla = mul(T(ombro[0], ombro[1], ombro[2]), RY(22f), S(E));
            if (tc < 14f) {
                juntos(d, dupla, t);
                return;
            }
            float[] noChao = chao(t);
            float[] chaoM = mul(T(noChao[0], noChao[1], noChao[2]), RY(noChao[3]), S(E * 0.6f));
            if (tc >= 15f && tc < 27f) {
                d.cabeca(true);
                zumbi(d, mul(T(0, 32f - 1.2f, 0.5f), S(E), T(0, -3f, 0)), t, true);
                d.cabeca(false);
                galinha(d, chaoM, t, true, false);
                return;
            }
            // pulando: de 14 a 15 (sobe na cabeca) e de 27 a 28 (volta para o ombro)
            boolean ida = tc < 15f;
            float u = ida ? tc - 14f : tc - 27f;
            float k = liso(0, 1, ida ? u : 1f - u);
            float arco = 4f * k * (1f - k);
            // zumbi: do ombro (dentro da dupla) ate sentado na cabeca
            float[] zIni = mul(dupla, T(0, 0, 3f));
            float zx0 = zIni[12], zy0 = zIni[13], zz0 = zIni[14];
            float zx = zx0 + (0f - zx0) * k, zy = zy0 + (32f - 1.2f - 3f * E - zy0) * k + 8f * arco, zz = zz0 + (0.5f - zz0) * k;
            zumbi(d, mul(T(zx, zy, zz), RY(22f * (1 - k)), S(E), T(0, -3f * k, 0)), t, k > 0.5f);
            // galinha: do ombro ate o chao
            float[] gIni = mul(dupla, T(0, 4.5f, -5f));
            float gx0 = gIni[12], gy0 = gIni[13], gz0 = gIni[14];
            float[] dest = chao(ida ? t + (1f - u) : t - u);
            float gx = gx0 + (dest[0] - gx0) * k, gy = gy0 + (0f - gy0) * k + 5f * arco, gz = gz0 + (dest[2] - gz0) * k;
            galinha(d, mul(T(gx, gy, gz), RY(22f + (dest[3] - 22f) * k), S(E * (1f - 0.4f * k))), t, false, true);
        }

        void juntos(Destino d, float[] raiz, float t) {
            galinha(d, mul(raiz, T(0, 4.5f, -5f)), t, false, false);
            zumbi(d, mul(raiz, T(0, 0, 3f)), t, false);
        }

        @Override
        void cartao(Destino d, float t) {
            juntos(d, RY(-26f), t);
        }
    }

    // ------------------------------------------------------------------
    // 3) DIABINHO: diabinho vermelho de asas de morcego, chifres em chamas e tridente dourado
    // ------------------------------------------------------------------

    static final class Diabinho extends Pet {
        Parte cab, corpo, bD, bE, pD, pE, asaD, asaE;

        static final Tinta VERMELHO = ruido(51, 0xD42A1E, 0xC8231A, 0xDE3524, 0xBF1F18, 0xD42A1E);
        static final Tinta VERM_ESC = ruido(52, 0xA8180F, 0xB51C14, 0x9C150E);
        static final Tinta CHIFRE = ruido(53, 0x3A2A2A, 0x2E2222, 0x463434);
        static final Tinta OSSO = ruido(54, 0xF0C4A4, 0xE8B090, 0xD89C80, 0xF6D2B8);
        static final Tinta MEMBRANA = ruido(55, 0x4A1018, 0x5C1420, 0x3A0C12, 0x52121C);
        static final Tinta OURO = ruido(56, 0xF0C030, 0xFFD84A, 0xE0A820, 0xFFE070);

        float[] pontaD = {-4f, 25.7f, 0}, pontaE = {5.5f, 26.2f, 0};

        @Override
        void montar() {
            cab = new Parte(0, 12, 0);
            cab.caixa(-4, 12, -3, 4, 19, 4, VERMELHO);
            cab.pinta(-4, 12, -3, 4, 12, 4, VERM_ESC);
            // olhos bravos (pretos, pontudos)
            int K = 0x120808;
            cab.caixa(-3, 14, 4, -1, 15, 4, cor(K)); cab.set(-2, 16, 4, K);
            cab.caixa(1, 14, 4, 3, 15, 4, cor(K)); cab.set(2, 16, 4, K);
            cab.set(-3, 17, 4, 0xB81C14); cab.set(3, 17, 4, 0xB81C14);
            cab.set(-1, 13, 4, 0x9E1610); cab.set(0, 13, 4, 0x9E1610); cab.set(1, 13, 4, 0x9E1610);
            // chifres: o direito sobe reto, o esquerdo dobra para fora
            Tinta gomos = (x, y, z) -> (y / 2) % 2 == 0 ? 0x3A2A2A : 0x4E3A3A;
            cab.tubo(new float[][]{{-3, 19.5f, 0}, {-3.5f, 22.5f, 0}, {-4, 24.5f, 0}}, 1.9f, 1.1f, gomos);
            cab.tubo(new float[][]{{3, 19.5f, 0}, {4.5f, 21.5f, 0}, {5.5f, 23.5f, 0}, {5.5f, 25, 0}}, 1.9f, 1.1f, gomos);

            corpo = new Parte(0, 6, 0);
            corpo.caixa(-3, 6, -2, 3, 11, 2, VERMELHO);
            corpo.pinta(-3, 6, -2, 3, 6, 2, VERM_ESC);
            corpo.set(0, 7, 3, 0xA8180F);
            corpo.tubo(new float[][]{{0, 7, -2.5f}, {0, 5, -6}, {0, 2.5f, -7.5f}, {0, 1, -7}}, 0.6f, 0.6f, VERM_ESC); // rabo
            corpo.caixa(-1, 0, -8, 1, 1, -6, VERMELHO);                                                             // ponta do rabo
            bD = new Parte(-4.5f, 10.5f, 0);
            bD.caixa(-5, 5, -1, -4, 11, 1, VERMELHO);
            bD.caixa(-5, 5, -1, -4, 5, 1, VERM_ESC);
            bE = new Parte(4.5f, 10.5f, 0);
            bE.caixa(4, 5, -1, 5, 11, 1, VERMELHO);
            bE.caixa(4, 5, -1, 5, 5, 1, VERM_ESC);
            // tridente na mao esquerda, apontando para fora (como na foto)
            bE.tubo(new float[][]{{2.5f, 3.5f, 0}, {15f, 7.5f, 2}}, 0.8f, 0.8f, OURO);
            bE.tubo(new float[][]{{15f, 4.6f, 2}, {15f, 10.4f, 2}}, 0.65f, 0.65f, OURO);
            for (int i = -1; i <= 1; i++)
                bE.tubo(new float[][]{{15f, 7.5f + i * 2.6f, 2}, {19.5f, 8.2f + i * 2.9f, 2.3f}}, 0.6f, 0.45f, OURO);
            bE.set(20, 5, 2, 0xFFE680); bE.set(20, 8, 2, 0xFFE680); bE.set(20, 11, 2, 0xFFE680);
            pD = new Parte(-1.5f, 6, 0);
            pD.caixa(-3, 0, -1, -1, 5, 1, VERMELHO);
            pD.caixa(-3, 0, -1, -1, 0, 1, VERM_ESC);
            pE = new Parte(1.5f, 6, 0);
            pE.caixa(1, 0, -1, 3, 5, 1, VERMELHO);
            pE.caixa(1, 0, -1, 3, 0, 1, VERM_ESC);

            asaD = asa(-1);
            asaE = asa(1);
        }

        private static Parte asa(int lado) {
            Parte a = new Parte(lado * 2f, 10, -2);
            float r = lado;
            // membrana escura com a beirada de baixo em ondas
            float[][] poli = {
                    {r * 2.5f, 10}, {r * 5, 14.5f}, {r * 8, 17}, {r * 10.5f, 17.2f}, {r * 12.5f, 15}, {r * 13.2f, 11},
                    {r * 13, 6}, {r * 12, 2.5f}, {r * 10.5f, 5.5f}, {r * 9, 2}, {r * 7.5f, 5}, {r * 6, 2.5f}, {r * 4.5f, 6}, {r * 3, 8}};
            a.placa(poli, 'z', -3, MEMBRANA);
            // osso grosso em arco (cor de pele), igual a foto
            a.tubo(new float[][]{{r * 2, 10, -2.5f}, {r * 5, 15, -2.6f}, {r * 8.5f, 17.8f, -2.8f}, {r * 11.5f, 16.8f, -2.9f},
                    {r * 13.2f, 12.5f, -3}, {r * 13.2f, 7, -3}}, 1.25f, 0.75f, OSSO);
            a.tubo(new float[][]{{r * 9, 17, -2.9f}, {r * 9.3f, 9, -3}, {r * 9.2f, 3.5f, -3}}, 0.5f, 0.45f, cor(0xC88A70));
            return a;
        }

        static final float E = 0.56f;

        void tudo(Destino d, float[] raiz, float t) {
            float bate = 18f + 24f * (0.5f + 0.5f * sen(t * Math.PI * 2 * 2.2));
            d.parte(corpo, raiz);
            d.parte(cab, mul(raiz, giro(cab, 3f * sen(t * 1.6), 6f * sen(t * 0.7), 0)));
            d.parte(bD, mul(raiz, giro(bD, 12f * sen(t * 1.8), 0, -6f)));
            d.parte(bE, mul(raiz, giro(bE, -14f + 6f * sen(t * 1.8 + 1), 0, 4f)));
            d.parte(pD, mul(raiz, giro(pD, 10f * sen(t * 2.2), 0, 0)));
            d.parte(pE, mul(raiz, giro(pE, -10f * sen(t * 2.2), 0, 0)));
            d.parte(asaD, mul(raiz, giro(asaD, 0, -bate, -6f)));
            d.parte(asaE, mul(raiz, giro(asaE, 0, bate, 6f)));
            // chamas nas pontas dos chifres
            float[] mc = mul(raiz, giro(cab, 3f * sen(t * 1.6), 6f * sen(t * 0.7), 0));
            for (int h = 0; h < 2; h++) {
                float[] pt = h == 0 ? pontaD : pontaE;
                for (int i = 0; i < 3; i++) {
                    float tremor = sen(t * 23 + i * 2.1 + h) * 0.35f;
                    float s = (1.3f - i * 0.35f) * (0.85f + 0.2f * sen(t * 17 + i + h * 3));
                    int c = i == 0 ? 0xFF7A10 : (i == 1 ? 0xFFB020 : 0xFFE680);
                    float y = pt[1] + i * 1.1f + Math.abs(tremor);
                    d.caixa(mc, pt[0] + tremor - s, y - s, pt[2] - s, pt[0] + tremor + s, y + s, pt[2] + s, c, 0.95f, true);
                }
            }
        }

        @Override
        void desenhar(Destino d, float t) {
            float[] raiz = mul(T(-14f, 25f + 1.5f * sen(t * 2.0), 2f), RY(26f + 8f * sen(t * 0.7)), RZ(4f * sen(t * 1.3)), S(E));
            tudo(d, raiz, t);
        }

        @Override
        void cartao(Destino d, float t) {
            tudo(d, RY(-18f), t);
        }
    }

    // ------------------------------------------------------------------
    // 4) BURACO NEGRO: bolinha preta de olhinhos com um disco brilhante girando, em cima da cabeca
    // ------------------------------------------------------------------

    static final class BuracoNegro extends Pet {
        Parte bola, disco;

        @Override
        void montar() {
            bola = new Parte(0, 0, 0);
            for (int x = -8; x <= 7; x++)
                for (int y = -8; y <= 7; y++)
                    for (int z = -8; z <= 7; z++) {
                        float dx = (x + 0.5f) / 7.0f, dy = (y + 0.5f) / 6.3f, dz = (z + 0.5f) / 6.8f;
                        float r = dx * dx + dy * dy + dz * dz;
                        float bump = (hash(x, y, z, 61) % 100) / 100f * 0.28f;
                        if (r <= 1f - 0.12f + bump) bola.set(x, y, z, hash(x, y, z, 62) % 3 == 0 ? 0x111114 : 0x0A0A0C);
                    }
            // olhinhos: ^ e _
            int C = 0xF5E6C0 | BRILHO;
            int fz = 0;
            for (int z = 6; z >= 0; z--) if (bola.tem(-2, 1, z)) { fz = z; break; }
            bola.set(-3, 1, fz + 1, C); bola.set(-2, 2, fz + 1, C); bola.set(-1, 1, fz + 1, C);
            bola.set(2, -1, fz + 1, C); bola.set(3, -1, fz + 1, C);

            disco = new Parte(0, 0, 0);
            for (int x = -17; x <= 16; x++)
                for (int z = -17; z <= 16; z++) {
                    float r = (float) Math.sqrt((x + 0.5f) * (x + 0.5f) + (z + 0.5f) * (z + 0.5f));
                    float fora = 15.2f + (hash(x, 0, z, 63) % 4) * 0.5f - 0.75f;
                    if (r < 7.4f || r > fora) continue;
                    float u = (r - 7.4f) / (fora - 7.4f);
                    int h = hash(x, 0, z, 64) % 10;
                    int c;
                    if (u < 0.25f) c = 0xFFFFFF;
                    else if (u < 0.7f) c = h < 3 ? 0xFFF8E6 : (h < 6 ? 0xFFF2D4 : 0xFFFCF4);
                    else if (u < 0.9f) c = h < 4 ? 0xFFE8B8 : 0xFFDDA0;
                    else c = h < 5 ? 0xF8C462 : 0xFFD27A;
                    disco.set(x, 0, z, c | BRILHO);
                    if (u < 0.6f && h < 3) disco.set(x, 1, z, (h == 0 ? 0xFFFFFF : 0xFFF4DE) | BRILHO);
                    if (u < 0.5f && h > 7) disco.set(x, -1, z, 0xFFF4DE | BRILHO);
                }
        }

        static final float E = 0.74f;

        void tudo(Destino d, float[] raiz, float t) {
            float[] incl = mul(raiz, RX(16f), RZ(-6f));
            d.parte(disco, mul(incl, RY(t * 38f)));
            d.parte(bola, mul(raiz, T(0, 3.5f + 0.6f * sen(t * 1.9), 0), RY(10f * sen(t * 0.6))));
            // jatos de luz para cima e para baixo
            float a = 0.45f + 0.25f * sen(t * 6);
            d.caixa(incl, -0.5f, 6.5f, -0.5f, 0.5f, 20f, 0.5f, 0xFFF2D0, a, true);
            d.caixa(incl, -0.5f, -11f, -0.5f, 0.5f, -6.5f, 0.5f, 0xFFF2D0, a, true);
            // pedacinhos girando no disco
            for (int i = 0; i < 7; i++) {
                double ang = Math.toRadians(t * (55 + i * 6) + i * 51.4);
                float r = 9.5f + (i % 3) * 2.2f, s = 0.55f + (i % 3) * 0.25f;
                float x = cos(ang) * r, z = sen(ang) * r, y = 0.8f + (i % 2) * 0.6f;
                d.caixa(incl, x - s, y - s, z - s, x + s, y + s, z + s, i % 2 == 0 ? 0x3A3530 : 0x6A6058, 1f, false);
            }
            // brilho em volta do disco
            float[] g = new float[12];
            for (int k = 0; k < 24; k++) {
                double a0 = Math.PI * 2 * k / 24, a1 = Math.PI * 2 * (k + 1) / 24;
                for (int anel = 0; anel < 2; anel++) {
                    float r0 = anel == 0 ? 6f : 15f, r1 = anel == 0 ? 15f : 21f;
                    g[0] = cos(a0) * r0; g[1] = 0.5f; g[2] = sen(a0) * r0;
                    g[3] = cos(a0) * r1; g[4] = 0.5f; g[5] = sen(a0) * r1;
                    g[6] = cos(a1) * r1; g[7] = 0.5f; g[8] = sen(a1) * r1;
                    g[9] = cos(a1) * r0; g[10] = 0.5f; g[11] = sen(a1) * r0;
                    d.quad(incl, g.clone(), 0xFFD890, anel == 0 ? 0.16f : 0.08f, true);
                }
            }
        }

        @Override
        void desenhar(Destino d, float t) {
            tudo(d, mul(T(0, 42.5f + 1.2f * sen(t * 1.5), -1f), S(E)), t);
        }

        @Override
        void cartao(Destino d, float t) {
            tudo(d, RY(-20f), t);
        }
    }

    // ------------------------------------------------------------------
    // 5) CEIFADOR: demonio de capa rasgada, capuz alto, chifres soltando fumaca e asas de morcego
    // ------------------------------------------------------------------

    static final class Ceifador extends Pet {
        Parte corpo, asaD, asaE, maoD, maoE;
        float[][] pontas = new float[2][];

        // cores lisas, como no video (sem salpicado)
        static final int MANTO = 0x2D2D34, MANTO2 = 0x35353D, DENTRO = 0x17171C, LINHA = 0x7C7C88;
        static final int OSSO = 0xB6B6C0, OSSO2 = 0x8E8E98, ASA = 0x26262C, ASA_OSSO = 0x3E3E47;

        static float[] M(float x, float y, float z, float ry, float rx, float rz) {
            return mul(T(x, y, z), RY(ry), RX(rx), RZ(rz));
        }

        @Override
        void montar() {
            Parte c = corpo = new Parte(0, 20, 0);
            // ---- por dentro: escuro, com coluna, costelas e bacia de osso
            c.bloco(I(), -4, 4, -2.5f, 4, 23, 1.5f, DENTRO);
            c.bloco(I(), -0.6f, 6, 1.2f, 0.6f, 22, 2.0f, OSSO2);
            for (float y = 13; y < 21; y += 2.2f) {
                c.bloco(I(), -3.4f, y, 1.3f, -0.9f, y + 0.9f, 2.1f, OSSO);
                c.bloco(I(), 0.9f, y, 1.3f, 3.4f, y + 0.9f, 2.1f, OSSO);
            }
            c.bloco(I(), -3.2f, 5.5f, 1.0f, 3.2f, 7.6f, 2.1f, OSSO);
            // pernas de osso
            for (int l = -1; l <= 1; l += 2) {
                c.seg(new float[]{l * 1.6f, 6, 0.5f}, new float[]{l * 2.0f, -1, 1.2f}, 1.3f, OSSO);
                c.seg(new float[]{l * 2.0f, -1, 1.2f}, new float[]{l * 2.1f, -6.5f, 0.4f}, 1.1f, OSSO);
                c.bloco(I(), l * 2.1f - 1.1f, -7.4f, -0.4f, l * 2.1f + 1.1f, -6.4f, 2.6f, OSSO2);
            }
            // cinto com o simbolo em losango
            c.painel(T(0, 9.6f, 2.2f), -3.6f, -1.1f, -0.4f, 3.6f, 1.1f, 0.4f, 0x222228, LINHA, false, false, true, true);
            float[] lz = mul(T(0, 9.6f, 2.75f), RZ(45));
            c.bloco(lz, -1.5f, -1.5f, 0, 1.5f, -1.0f, 0.35f, 0xB8B8C4);
            c.bloco(lz, -1.5f, 1.0f, 0, 1.5f, 1.5f, 0.35f, 0xB8B8C4);
            c.bloco(lz, -1.5f, -1.5f, 0, -1.0f, 1.5f, 0.35f, 0xB8B8C4);
            c.bloco(lz, 1.0f, -1.5f, 0, 1.5f, 1.5f, 0.35f, 0xB8B8C4);

            // ---- casaco: capa nas costas, lados e duas lapelas na frente
            c.bloco(M(0, 10, -4.3f, 0, -8, 0), -9.2f, -13.5f, -0.5f, 9.2f, 13, 0.5f, MANTO);
            for (int l = -1; l <= 1; l += 2) {
                c.bloco(M(l * 7.8f, 10.5f, -1, 0, 0, l * 8), -0.55f, -12.8f, -3.6f, 0.55f, 12.5f, 3.6f, MANTO);
                c.painel(M(l * 5.1f, 10.5f, 3.1f, l * 16, 0, l * 6), -3.3f, -12.8f, -0.5f, 3.3f, 12.5f, 0.5f, MANTO2, LINHA,
                        true, true, true, false);
                // gola larga dobrada
                c.painel(M(l * 5.0f, 19.6f, 3.5f, l * 26, -6, l * 12), -2.9f, -3.0f, -0.5f, 2.9f, 3.0f, 0.5f, MANTO2, LINHA,
                        l < 0, l > 0, false, true);
                // ombreiras em degraus
                for (int k = 0; k < 3; k++) {
                    float[] m = M(l * (8.2f + k * 1.8f), 22.8f - k * 2.0f, -0.4f, 0, 0, -l * (14 + k * 5));
                    c.painel(m, -3.2f, -1.0f, -4.1f, 3.2f, 1.0f, 4.1f, MANTO, LINHA, false, false, true, false);
                    c.bloco(m, l < 0 ? -3.3f : 2.75f, -1.05f, -4.15f, l < 0 ? -2.75f : 3.3f, 1.05f, 4.15f, LINHA);
                }
            }
            // tiras rasgadas na barra, de tamanhos diferentes
            float[][] tiras = {{-7.4f, 2.6f, 5}, {-5.3f, 3.5f, 8}, {-3.2f, 3.6f, 4}, {3.2f, 3.6f, 7}, {5.3f, 3.5f, 5}, {7.4f, 2.6f, 9},
                    {-8.6f, -1, 6}, {8.6f, -1, 7}, {-6.5f, -5.2f, 9}, {-2.2f, -5.4f, 6}, {2.2f, -5.4f, 8}, {6.5f, -5.2f, 5}};
            for (int i = 0; i < tiras.length; i++) {
                float[] t = tiras[i];
                float giroY = t[2] > 0 && Math.abs(t[0]) > 6.5f ? (t[0] < 0 ? -90 : 90) : (t[1] < 0 ? 180 : 0);
                float[] m = M(t[0], -1.6f, t[1], giroY + (i % 3 - 1) * 8, (i % 2 == 0 ? 6 : -4), (i % 3 - 1) * 5);
                c.painel(m, -1.0f, -t[2], -0.35f, 1.0f, 1.5f, 0.35f, MANTO, LINHA, false, false, true, false);
            }

            // ---- capuz alto em volta do rosto
            for (int l = -1; l <= 1; l += 2) {
                c.painel(M(l * 5.3f, 30.5f, 0, 0, 0, l * 5), -1.7f, -8.8f, -4.2f, 1.7f, 8.8f, 4.0f, MANTO, LINHA,
                        l > 0, l < 0, true, false);
            }
            c.bloco(T(0, 30.5f, -4.2f), -5.2f, -8.5f, -0.7f, 5.2f, 9, 0.7f, MANTO);
            c.painel(M(0, 39.2f, -0.4f, 0, -8, 0), -5.8f, -1.1f, -4.2f, 5.8f, 1.1f, 4.0f, MANTO, LINHA, false, false, true, false);
            c.bloco(M(0, 39.9f, -3.4f, 0, -35, 0), -3.0f, -0.8f, -1.6f, 3.0f, 1.0f, 1.6f, MANTO);
            // ---- rosto de caveira
            c.bloco(T(0, 29.2f, 0), -3.6f, -5.6f, -2.2f, 3.6f, 5.6f, 1.2f, 0x4A4A53);
            c.bloco(T(0, 33.6f, 1.15f), -3.5f, -1.0f, 0, 3.5f, 1.0f, 0.4f, 0x8E8E99);
            c.bloco(T(0, 33.6f, 1.2f), -0.5f, -1.0f, 0, 0.5f, 1.0f, 0.45f, 0x5E5E68);
            for (int l = -1; l <= 1; l += 2) {
                c.bloco(T(l * 1.85f, 30.7f, 1.15f), -1.25f, -1.0f, 0, 1.25f, 1.0f, 0.35f, 0x060608);
                c.bloco(T(l * 1.55f, 30.5f, 1.45f), -0.45f, -0.45f, 0, 0.45f, 0.45f, 0.25f, 0xDDE8FF | BRILHO);
                c.bloco(T(l * 3.0f, 28.4f, 1.15f), -0.6f, -0.7f, 0, 0.6f, 0.7f, 0.3f, 0x8E8E99);
            }
            c.bloco(M(0, 28.6f, 1.15f, 0, 0, 0), -0.6f, -0.9f, 0, 0.6f, 0.9f, 0.3f, 0x101013);
            for (int i = 0; i < 6; i++)
                c.bloco(T(-2.9f + i * 1.16f, 26.4f, 1.15f), -0.48f, -1.05f, 0, 0.48f, 1.05f, 0.45f, i % 2 == 0 ? 0xDCDCE6 : 0x1C1C20);
            c.bloco(T(0, 24.6f, 1.15f), -3.5f, -0.65f, 0, 3.5f, 0.65f, 0.4f, 0x7A7A84);

            // ---- chifres de boi, em gomos lisos
            for (int l = -1; l <= 1; l += 2) {
                float[][] pts = {{l * 5.6f, 36.6f, -1}, {l * 9.6f, 38.2f, -1.5f}, {l * 13.0f, 40.8f, -2}, {l * 14.8f, 44.6f, -2.5f},
                        {l * 14.2f, 48.4f, -3}, {l * 12.9f, 50.9f, -3}};
                float[] g = {3.4f, 3.0f, 2.6f, 2.1f, 1.5f};
                for (int i = 0; i < pts.length - 1; i++)
                    c.seg(pts[i], pts[i + 1], g[i], i == pts.length - 2 ? 0xA8A8B4 : (i % 2 == 0 ? 0x4A4A53 : 0x64646F));
                pontas[l < 0 ? 0 : 1] = new float[]{l * 12.9f, 51.5f, -3};
            }

            asaD = asa(-1);
            asaE = asa(1);
            maoD = mao(-1);
            maoE = mao(1);
        }

        private static Parte asa(int lado) {
            float r = lado;
            Parte a = new Parte(r * 5, 26, -4);
            float k = 1.3f;
            float[][] p0 = {{5, 26}, {9, 32}, {15, 36}, {21, 37}, {26, 35}, {24, 33}, {25, 29},
                    {22, 28}, {23, 23}, {19, 23}, {19, 17}, {15, 19}, {14, 14}, {11, 18}, {8, 16}, {6, 20}};
            float[][] poli = new float[p0.length][];
            for (int i = 0; i < p0.length; i++) poli[i] = new float[]{r * (5 + (p0[i][0] - 5) * k), 26 + (p0[i][1] - 26) * k};
            a.placa(poli, 'z', -5, cor(ASA));
            float[] om = {r * 5, 26, -4.6f}, cot = {r * (5 + 5 * k), 26 + 7 * k, -5}, pu = {r * (5 + 11 * k), 26 + 11 * k, -5};
            a.seg(om, cot, 2.0f, ASA_OSSO);
            a.seg(cot, pu, 1.6f, ASA_OSSO);
            a.seg(pu, new float[]{r * (5 + 16 * k), 26 + 11.5f * k, -5}, 1.2f, ASA_OSSO);
            a.seg(pu, new float[]{r * (5 + 21 * k), 26 + 9 * k, -5}, 1.0f, ASA_OSSO);
            a.seg(pu, new float[]{r * (5 + 18 * k), 26 - 3 * k, -5}, 0.9f, ASA_OSSO);
            a.seg(pu, new float[]{r * (5 + 14 * k), 26 - 9 * k, -5}, 0.9f, ASA_OSSO);
            a.seg(pu, new float[]{r * (5 + 9 * k), 26 - 12 * k, -5}, 0.9f, ASA_OSSO);
            a.seg(pu, new float[]{r * (5 + 11.8f * k), 26 + 13.2f * k, -4.6f}, 0.8f, 0x9A9AA6);   // garra
            return a;
        }

        private static Parte mao(int lado) {
            float l = lado;
            Parte m = new Parte(l * 8.2f, 19, 0);
            // manga de sino: em cima estreita, embaixo larga, com a borda clara
            m.bloco(M(l * 8.6f, 16.3f, 0, 0, 0, -l * 6), -1.8f, -3.2f, -2.0f, 1.8f, 3.2f, 2.0f, MANTO);
            float[] baixo = M(l * 9.3f, 11.4f, 0, 0, 0, -l * 8);
            m.bloco(baixo, -2.4f, -2.2f, -2.6f, 2.4f, 2.2f, 2.6f, MANTO2);
            m.bloco(baixo, -2.5f, -2.3f, -2.7f, 2.5f, -1.7f, 2.7f, LINHA);
            m.bloco(baixo, -1.7f, -2.31f, -1.9f, 1.7f, -1.6f, 1.9f, DENTRO);
            // mao de osso
            float hx = l * 9.6f;
            m.bloco(T(hx, 8.6f, 0), -0.9f, -0.9f, -0.9f, 0.9f, 0.9f, 0.9f, OSSO2);
            for (int f = 0; f < 4; f++) {
                float fx = hx - 1.2f + f * 0.8f;
                float[] a = {fx, 8, 0.2f}, b = {fx - 0.2f + f * 0.25f, 5.3f, 0.9f}, c = {fx - 0.3f + f * 0.35f, 3.4f, 0.3f};
                m.seg(a, b, 0.55f, OSSO);
                m.seg(b, c, 0.48f, OSSO);
            }
            return m;
        }

        static final float E = 0.42f;

        void tudo(Destino d, float[] raiz, float t) {
            float bate = 2f + 16f * (0.5f + 0.5f * sen(t * Math.PI * 2 * 0.7));
            d.parte(corpo, raiz);
            d.parte(asaD, mul(raiz, giro(asaD, 0, -bate, 4f * sen(t * 1.4))));
            d.parte(asaE, mul(raiz, giro(asaE, 0, bate, -4f * sen(t * 1.4))));
            d.parte(maoD, mul(raiz, giro(maoD, 8f * sen(t * 1.1), 0, -4f)));
            d.parte(maoE, mul(raiz, giro(maoE, -8f * sen(t * 1.1 + 0.8), 0, 4f)));
            // fumaca saindo das pontas dos chifres
            for (float[] p : pontas)
                for (int i = 0; i < 8; i++) {
                    float f = (t * 0.5f + i / 8f) % 1f;
                    float s = 0.85f * (1f - f) + 0.35f;
                    float x = p[0] + sen(i * 1.7 + t * 1.3 + f * 4) * 2.6f * f, y = p[1] + f * 14f, z = p[2] + cos(i * 2.1 + t + f * 3) * 1.8f * f;
                    d.caixa(raiz, x - s, y - s, z - s, x + s, y + s, z + s, 0xE8E8F0, 0.6f * (1f - f), true);
                }
            // fiapos de fumaca saindo das maos
            for (int lado = -1; lado <= 1; lado += 2)
                for (int i = 0; i < 4; i++) {
                    float f = (t * 0.7f + i / 4f) % 1f, s = 0.8f * (1f - f) + 0.3f;
                    float x = lado * 9.6f + sen(i * 2.3 + t) * 1.5f, y = 3f + f * 6f, z = 0.5f + cos(i * 1.3) * f;
                    d.caixa(raiz, x - s, y - s, z - s, x + s, y + s, z + s, 0xDADAE4, 0.55f * (1f - f), true);
                }
        }

        @Override
        void desenhar(Destino d, float t) {
            tudo(d, mul(T(-18f, 22f + 1.8f * sen(t * 1.4), -3f), RY(8f + 5f * sen(t * 0.5)), S(E)), t);
        }

        @Override
        void cartao(Destino d, float t) {
            tudo(d, RY(-12f), t);
        }
    }

    // ------------------------------------------------------------------
    // 6) DRAGAO RUBRO: dragao preto com cristais vermelhos que voa em volta de voce
    // ------------------------------------------------------------------

    static final class Rubro extends Pet {
        Parte corpo, cabeca, c1, c2, c3, asaD, asaE;

        static final Tinta PRETO = ruido(81, 0x151518, 0x1D1D22, 0x111114, 0x19191D);
        static final Tinta VERMELHO_ESC = ruido(82, 0x8A1020, 0xB0142A, 0x6E0C18);
        static final Tinta CRISTAL = ruido(83, 0xFF5A6A, 0xFF7080, 0xE83A4C, 0xFFB0B8);
        static final Tinta MEMBRANA = ruido(84, 0x5A0C18, 0x7A1020, 0x4A0A14, 0x6A0E1C);

        @Override
        void montar() {
            corpo = new Parte(0, 2, 0);
            corpo.caixa(-2, 0, -4, 2, 4, 4, PRETO);
            corpo.pinta(-2, 0, -4, 2, 0, 4, VERMELHO_ESC);
            corpo.caixa(-1, 2, 5, 1, 4, 7, PRETO);
            for (int z = -3; z <= 6; z += 3) espinho(corpo, 0, 5, z, 3);
            // patinhas
            corpo.caixa(-3, -2, 2, -2, 0, 3, PRETO); corpo.caixa(2, -2, 2, 3, 0, 3, PRETO);
            corpo.caixa(-3, -2, -3, -2, 0, -2, PRETO); corpo.caixa(2, -2, -3, 3, 0, -2, PRETO);
            corpo.caixa(-3, -3, 3, -2, -3, 4, CRISTAL); corpo.caixa(2, -3, 3, 3, -3, 4, CRISTAL);

            cabeca = new Parte(0, 4, 7);
            cabeca.tubo(new float[][]{{0, 4, 7}, {0, 6, 9.5f}, {0, 7.5f, 11}}, 1.6f, 1.4f, PRETO);
            cabeca.caixa(-2, 7, 10, 2, 10, 15, PRETO);
            cabeca.caixa(-1, 7, 16, 1, 9, 18, PRETO);
            cabeca.pinta(-2, 7, 10, 2, 7, 18, VERMELHO_ESC);
            cabeca.set(-2, 9, 14, 0xFF3040 | BRILHO); cabeca.set(2, 9, 14, 0xFF3040 | BRILHO);
            cabeca.set(-2, 9, 13, 0x8A0010); cabeca.set(2, 9, 13, 0x8A0010);
            cabeca.tubo(new float[][]{{-1.5f, 10.5f, 11}, {-2.5f, 13, 9}, {-3, 15, 7.5f}}, 0.9f, 0.5f, CRISTAL);
            cabeca.tubo(new float[][]{{1.5f, 10.5f, 11}, {2.5f, 13, 9}, {3, 15, 7.5f}}, 0.9f, 0.5f, CRISTAL);
            cabeca.set(-3, 15, 7, 0xFFE0E4 | BRILHO); cabeca.set(3, 15, 7, 0xFFE0E4 | BRILHO);

            c1 = new Parte(0, 2, -4);
            c1.tubo(new float[][]{{0, 2, -4}, {0, 2, -10}}, 1.7f, 1.3f, PRETO);
            espinho(c1, 0, 4, -7, 2);
            c2 = new Parte(0, 2, -10);
            c2.tubo(new float[][]{{0, 2, -10}, {0, 2, -16}}, 1.3f, 0.9f, PRETO);
            espinho(c2, 0, 3, -13, 2);
            c3 = new Parte(0, 2, -16);
            c3.tubo(new float[][]{{0, 2, -16}, {0, 2, -21}}, 0.9f, 0.6f, PRETO);
            c3.caixa(-1, 1, -24, 1, 3, -22, CRISTAL);
            c3.set(0, 2, -25, 0xFFD0D8 | BRILHO);
            c3.set(0, 4, -23, 0xFF7080); c3.set(0, 0, -23, 0xFF7080);

            asaD = asa(-1);
            asaE = asa(1);
        }

        private static void espinho(Parte p, int x, int y, int z, int alt) {
            for (int i = 0; i < alt; i++) p.set(x, y + i, z - i / 2, i == alt - 1 ? 0xFFB0B8 : 0xE0283C);
        }

        private static Parte asa(int lado) {
            float r = lado;
            Parte a = new Parte(r * 2, 4, 2);
            float[][] poli = {{r * 2, 4}, {r * 8, 7}, {r * 14, 6}, {r * 19, 2}, {r * 17, -1}, {r * 16, -6}, {r * 13, -3},
                    {r * 11, -8}, {r * 9, -4}, {r * 6, -7}, {r * 4, -2}};
            a.placa(poli, 'y', 4, MEMBRANA);
            for (int i = 0; i < 26; i++) {
                int x = (int) (r * (5 + hash(i, 0, 0, 85) % 14)), z = -8 + hash(i, 1, 0, 86) % 12;
                if (a.tem(x, 4, z) && hash(i, 2, 0, 87) % 2 == 0) a.set(x, 4, z, 0xC01830);
            }
            Tinta osso = PRETO;
            a.tubo(new float[][]{{r * 2, 4.5f, 3}, {r * 8, 5, 7.5f}, {r * 14, 5, 6.5f}, {r * 19, 5, 2.5f}}, 0.9f, 0.6f, osso);
            a.tubo(new float[][]{{r * 13, 5, 6}, {r * 16, 5, -6}}, 0.55f, 0.5f, osso);
            a.tubo(new float[][]{{r * 12, 5, 6}, {r * 11, 5, -8}}, 0.55f, 0.5f, osso);
            a.tubo(new float[][]{{r * 10, 5, 6.5f}, {r * 6, 5, -7}}, 0.55f, 0.5f, osso);
            a.set((int) (r * 19), 5, 2, 0xFF7080);
            return a;
        }

        static final float E = 0.45f;

        void tudo(Destino d, float[] raiz, float t) {
            float bate = 34f * sen(t * Math.PI * 2 * 2.1);
            d.parte(corpo, raiz);
            d.parte(cabeca, mul(raiz, giro(cabeca, 6f * sen(t * 1.7), 10f * sen(t * 1.2), 0)));
            float onda = 13f;
            float[] m1 = mul(raiz, giro(c1, 0, onda * sen(t * 3.0), 0));
            float[] m2 = mul(m1, giro(c2, 0, onda * sen(t * 3.0 - 0.7), 0));
            float[] m3 = mul(m2, giro(c3, 0, onda * sen(t * 3.0 - 1.4), 0));
            d.parte(c1, m1);
            d.parte(c2, m2);
            d.parte(c3, m3);
            d.parte(asaD, mul(raiz, giro(asaD, 0, 0, -bate)));
            d.parte(asaE, mul(raiz, giro(asaE, 0, 0, bate)));
        }

        @Override
        void desenhar(Destino d, float t) {
            float ang = t * 48f;
            double a = Math.toRadians(ang);
            float perto = (float) Math.pow(Math.max(0, sen(t * 0.21)), 6);
            float r = 28f + 7f * sen(t * 0.37) - 14f * perto;
            float y = 27f + 9f * sen(t * 0.53);
            float sobe = 9f * 0.53f * cos(t * 0.53);
            float vel = r * (float) Math.toRadians(48);
            float pitch = (float) Math.toDegrees(Math.atan2(sobe, vel));
            float[] raiz = mul(T(cos(a) * r, y, sen(a) * r), RY(-ang), RX(-pitch), RZ(-16f), S(E));
            tudo(d, raiz, t);
        }

        @Override
        void cartao(Destino d, float t) {
            tudo(d, mul(RX(28f), RY(-40f)), t);
        }
    }

    // ------------------------------------------------------------------
    // 7) ARIES: carneirinho de galaxia em cima da cabeca, com a constelacao do lado
    // ------------------------------------------------------------------

    static final class Aries extends Pet {
        Parte corpo, cabeca, p1, p2, p3, p4;
        final List<float[]> estrelas = new ArrayList<float[]>();

        static final Tinta GALAXIA = (x, y, z) -> {
            int h = hash(x, y, z, 91) % 100;
            if (h < 2) return 0xFFFFFF | BRILHO;
            if (h < 4) return 0xC8D0FF | BRILHO;
            int[] c = {0x1E2266, 0x26297A, 0x1A1C55, 0x2C2F8C, 0x232670};
            return c[h % c.length];
        };

        @Override
        void montar() {
            corpo = new Parte(0, 5, 0);
            corpo.caixa(-3, 5, -4, 2, 9, 4, GALAXIA);
            corpo.caixa(-1, 8, -6, 0, 9, -5, GALAXIA); // rabinho
            cabeca = new Parte(-0.5f, 9, 4);
            cabeca.caixa(-3, 9, 4, 2, 13, 9, GALAXIA);
            cabeca.caixa(-2, 9, 10, 1, 11, 10, ruido(92, 0x2C2F8C, 0x3A3EA0));
            cabeca.set(-3, 11, 7, 0x9AA0C8); cabeca.set(-3, 12, 7, 0x8A90B8);
            cabeca.set(2, 11, 7, 0x9AA0C8); cabeca.set(2, 12, 7, 0x8A90B8);
            // barbicha roxa
            cabeca.caixa(-1, 7, 9, 0, 8, 10, brilha(ruido(93, 0x8A3CFF, 0xB070FF)));
            // chifres enrolados
            for (int lado = -1; lado <= 1; lado += 2) {
                List<float[]> pts = new ArrayList<float[]>();
                for (int i = 0; i <= 30; i++) {
                    float u = i / 30f;
                    double th = Math.toRadians(70 - 325 * u);
                    float raio = 6.0f - 3.5f * u;
                    float x = lado * (3.0f + 2.6f * u) - 0.5f;
                    float y = 11.5f + cos(th) * raio;
                    float z = 2.5f + sen(th) * raio;
                    pts.add(new float[]{x, y, z});
                }
                final int L = lado;
                cabeca.tubo(pts.toArray(new float[0][]), 1.35f, 0.6f, (x, y, z) -> {
                    int h = hash(x, y, z, 94) % 12;
                    float alt = Math.max(0f, Math.min(1f, (y - 10f) / 8f));
                    int base = misturar(0x23257A, 0x5A4AD8, alt * 0.85f);
                    if (h == 0) return 0x8A78FF | BRILHO;
                    return h < 4 ? misturar(base, 0x000000, 0.15f) : base;
                });
            }
            p1 = perna(-3, -2, 2, 3);
            p2 = perna(1, 2, 2, 3);
            p3 = perna(-3, -2, -4, -3);
            p4 = perna(1, 2, -4, -3);
            // estrelas da constelacao (em pixels do jogador, do lado direito da cabeca)
            estrelas.add(new float[]{-7f, 35f, 1f});
            estrelas.add(new float[]{-10f, 37.5f, 0.5f});
            estrelas.add(new float[]{-11.5f, 42f, 0f});
            estrelas.add(new float[]{-10.5f, 46.5f, -0.5f});
        }

        private static Parte perna(int x0, int x1, int z0, int z1) {
            Parte p = new Parte((x0 + x1) / 2f + 0.5f, 5, (z0 + z1) / 2f + 0.5f);
            p.caixa(x0, -1, z0, x1, 4, z1, GALAXIA);
            p.caixa(x0, -2, z0, x1, -2, z1, cor(0x0E0E16));
            return p;
        }

        static final float E = 0.55f;

        void bicho(Destino d, float[] raiz, float t) {
            float passo = 6f * sen(t * 2.4);
            d.parte(corpo, mul(raiz, T(0, 0.25f * sen(t * 2.2), 0)));
            d.parte(cabeca, mul(raiz, giro(cabeca, 7f * sen(t * 1.6), 12f * sen(t * 0.55), 0)));
            d.parte(p1, mul(raiz, giro(p1, passo, 0, 0)));
            d.parte(p4, mul(raiz, giro(p4, passo, 0, 0)));
            d.parte(p2, mul(raiz, giro(p2, -passo, 0, 0)));
            d.parte(p3, mul(raiz, giro(p3, -passo, 0, 0)));
            // estrelinhas do corpo piscando
            for (int i = 0; i < 6; i++) {
                float f = (t * 0.8f + i * 0.37f) % 1f;
                if (f > 0.35f) continue;
                float s = 0.35f + 0.4f * sen(f / 0.35f * Math.PI);
                float x = -2.5f + (hash(i, 0, 0, 95) % 6), y = 6f + (hash(i, 1, 0, 95) % 4), z = -3.5f + (hash(i, 2, 0, 95) % 8);
                d.caixa(raiz, x - s, y - s, z - s, x + s, y + s, z + s, 0xFFFFFF, 0.9f, true);
            }
        }

        void constelacao(Destino d, float t) {
            float[] m = I();
            for (int i = 0; i < estrelas.size(); i++) {
                float[] a = estrelas.get(i);
                if (i + 1 < estrelas.size()) {
                    float[] b = estrelas.get(i + 1);
                    linha(d, m, a, b, 0.75f);
                }
                float br = 0.75f + 0.35f * sen(t * 3 + i * 1.7);
                float s = 0.45f * br;
                d.caixa(m, a[0] - s, a[1] - s, a[2] - s, a[0] + s, a[1] + s, a[2] + s, 0xFFFFFF, 1f, true);
                float c = 1.6f * br, f = 0.16f;
                d.caixa(m, a[0] - c, a[1] - f, a[2] - f, a[0] + c, a[1] + f, a[2] + f, 0xFFFFFF, 0.9f, true);
                d.caixa(m, a[0] - f, a[1] - c, a[2] - f, a[0] + f, a[1] + c, a[2] + f, 0xFFFFFF, 0.9f, true);
            }
        }

        /** linha fina entre dois pontos */
        static void linha(Destino d, float[] m, float[] a, float[] b, float alfa) {
            linha(d, m, a, b, alfa, 0.22f, 0xDDE4FF);
        }

        static void linha(Destino d, float[] m, float[] a, float[] b, float alfa, float grossura, int cor) {
            float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
            float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            float yaw = (float) Math.toDegrees(Math.atan2(dx, dz));
            float pitch = (float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)));
            float[] mm = mul(m, T(a[0], a[1], a[2]), RY(yaw), RX(pitch));
            float e = grossura / 2f;
            boolean grossa = grossura > 0.25f;
            d.caixa(mm, -e, -e, grossa ? -e : 0.6f, e, e, grossa ? len + e : len - 0.6f, cor, alfa, !grossa);
        }

        @Override
        void desenhar(Destino d, float t) {
            d.cabeca(true);
            bicho(d, mul(T(0, 32f, -0.5f), RY(14f * sen(t * 0.45)), S(E), T(0, 2f, -0.5f)), t);
            constelacao(d, t);
            d.cabeca(false);
        }

        @Override
        void cartao(Destino d, float t) {
            bicho(d, RY(-62f), t);
        }
    }
    // ------------------------------------------------------------------
    // 8) DRAGAO DO ANO NOVO CHINES: dragao comprido vermelho e dourado que fica dando voltas
    //    em espiral em volta do jogador, correndo atras da perola de fogo
    // ------------------------------------------------------------------

    static final class Loong extends Pet {
        Parte cabeca, mandibula, segA, segB, segC, pernaD, pernaE, cauda, perola;

        static final int N = 34;
        static final float E = 0.36f;

        /** escamas vermelhas com a borda mais escura */
        static final Tinta VERM = (x, y, z) -> {
            int h = hash(x, y, z, 101) % 12;
            boolean borda = (((x + 64) / 2) + ((z + 64) / 2) + ((y + 64) / 2)) % 2 == 0 && ((x + y + z + 192) % 2 == 0);
            if (h == 0) return 0xEC4A34;
            return borda ? 0xA9170F : (h < 6 ? 0xD8261C : 0xCC2017);
        };
        static final Tinta OURO = (x, y, z) -> {
            int h = hash(x, y, z, 102) % 6;
            return h == 0 ? 0xFFE58A : (h < 3 ? 0xF7C53A : 0xFFD24A);
        };
        static final Tinta BARRIGA = (x, y, z) -> ((z + 64) % 2 == 0) ? 0xFFE08A : 0xEDB948;
        static final Tinta GALHADA = (x, y, z) -> y > 13 ? 0xFFE27A : (y > 9 ? 0xF2BC3E : 0xD99A26);

        /** cor de chama: perto da base dourado, depois laranja, a ponta vermelha */
        static int chama(float u) {
            if (u < 0.35f) return 0xFFD24A;
            if (u < 0.6f) return 0xFFA428;
            if (u < 0.82f) return 0xFF6A1A;
            return 0xE0301C;
        }

        static void tufo(Parte p, float[] a, float[] b, float r0, float r1) {
            final float[] A = a;
            final float L = dist(a, b);
            p.tubo(new float[][]{a, b}, r0, r1, (x, y, z) -> {
                float dx = x + 0.5f - A[0], dy = y + 0.5f - A[1], dz = z + 0.5f - A[2];
                return chama((float) Math.sqrt(dx * dx + dy * dy + dz * dz) / Math.max(0.1f, L));
            });
        }

        private static Parte segmento(int tipo) {
            Parte s = new Parte(-0.5f, 0, 0);
            for (int z = -2; z <= 1; z++)
                for (int x = -5; x <= 4; x++)
                    for (int y = -4; y <= 4; y++) {
                        float dx = (x + 0.5f + 0.5f) / 3.7f, dy = (y + 0.5f) / 3.3f;
                        if (dx * dx + dy * dy > 1f) continue;
                        int c;
                        if (y + 0.5f < -1.7f) c = BARRIGA.c(x, y, z);
                        else if (y + 0.5f > 2.3f && Math.abs(x + 1) < 1.3f) c = OURO.c(x, y, z);
                        else c = VERM.c(x, y, z);
                        s.set(x, y, z, c);
                    }
            // linhas douradas dos lados (onde o vermelho encontra a barriga)
            for (int z = -2; z <= 1; z++) {
                s.pinta(-5, -2, z, -4, -1, z, OURO);
                s.pinta(3, -2, z, 4, -1, z, OURO);
            }
            if (tipo == 1) tufo(s, new float[]{-0.5f, 3.2f, 0.5f}, new float[]{-0.5f, 6.8f, -2.2f}, 1.05f, 0.4f);
            if (tipo == 2) { // juba nos primeiros pedacos
                tufo(s, new float[]{-0.5f, 3.2f, 0.5f}, new float[]{-0.5f, 7.5f, -3f}, 1.2f, 0.4f);
                tufo(s, new float[]{-3.2f, 2.4f, 0}, new float[]{-6.3f, 4.8f, -3.2f}, 1.0f, 0.35f);
                tufo(s, new float[]{2.2f, 2.4f, 0}, new float[]{5.3f, 4.8f, -3.2f}, 1.0f, 0.35f);
            }
            return s;
        }

        private static Parte perna(int lado) {
            float l = lado, x0 = lado < 0 ? -3.6f : 2.6f;
            Parte p = new Parte(x0, -1, 0);
            p.tubo(new float[][]{{x0, -1, 0}, {x0 + l * 2.6f, -4, 1}}, 1.4f, 1.1f, VERM);
            p.tubo(new float[][]{{x0 + l * 2.6f, -4, 1}, {x0 + l * 2.8f, -7, 3}}, 1.1f, 0.9f, VERM);
            tufo(p, new float[]{x0 + l * 2.8f, -3.6f, 0.4f}, new float[]{x0 + l * 4.4f, -2.6f, -3f}, 0.8f, 0.3f); // tufo do cotovelo
            float fx = x0 + l * 2.8f;
            Tinta garra = (x, y, z) -> z > 5 ? 0xFFF6DA : 0xF2C84A;
            for (int g = -1; g <= 1; g++)
                p.tubo(new float[][]{{fx + g * 0.9f, -7, 3}, {fx + g * 1.3f, -8.2f, 5.8f}}, 0.55f, 0.35f, garra);
            return p;
        }

        @Override
        void montar() {
            segA = segmento(1);
            segB = segmento(0);
            segC = segmento(2);
            pernaD = perna(-1);
            pernaE = perna(1);

            // ---- cabeca (nuca na origem, olhando para +z)
            cabeca = new Parte(-0.5f, 0, 0);
            cabeca.bola(-0.5f, 2.2f, 4.6f, 5.3f, 4.5f, 5.3f, VERM);
            cabeca.caixa(-4, -1, 8, 3, 3, 17, VERM);                    // focinho
            cabeca.caixa(-4, 2, 16, 3, 5, 19, VERM);                    // nariz levantado
            cabeca.caixa(-3, 2, 20, 2, 5, 20, OURO);                    // frente do nariz
            cabeca.caixa(-5, 4, 17, -5, 5, 19, OURO);                   // abas das narinas
            cabeca.caixa(4, 4, 17, 4, 5, 19, OURO);
            cabeca.set(-3, 4, 20, 0x5A0A0A); cabeca.set(-2, 4, 20, 0x5A0A0A);
            cabeca.set(1, 4, 20, 0x5A0A0A); cabeca.set(2, 4, 20, 0x5A0A0A);
            cabeca.caixa(-1, 4, 9, 0, 4, 15, OURO);                     // crista dourada do focinho
            cabeca.caixa(-1, 6, 2, 0, 7, 8, OURO);                      // crista da testa
            cabeca.pinta(-5, -2, 0, 4, -1, 8, BARRIGA);                 // queixo de baixo
            // olhos grandes: branco, pupila preta com brilho, contorno dourado
            for (int lado = 0; lado < 2; lado++) {
                int x0 = lado == 0 ? -5 : 2;
                cabeca.caixa(x0, 3, 9, x0 + 2, 5, 10, cor(0xFFFDF2));
                int px = lado == 0 ? x0 + 1 : x0;
                cabeca.set(px, 3, 10, 0x111111); cabeca.set(px + 1, 3, 10, 0x111111);
                cabeca.set(px, 4, 10, 0x111111); cabeca.set(px + 1, 4, 10, 0xFFFFFF);
                cabeca.caixa(x0 - (lado == 0 ? 1 : 0), 6, 8, x0 + 2 + (lado == 1 ? 1 : 0), 6, 10, OURO);   // palpebra
                cabeca.caixa(x0 - (lado == 0 ? 1 : 0), 2, 9, x0 - (lado == 0 ? 1 : 0), 5, 9, OURO);
                float l = lado == 0 ? -1 : 1, bx = lado == 0 ? -4.5f : 3.5f;
                tufo(cabeca, new float[]{bx, 6.8f, 9}, new float[]{bx + l * 2.5f, 9.5f, 6}, 0.8f, 0.35f);  // sobrancelha espetada
                tufo(cabeca, new float[]{bx + l * 0.5f, 6.5f, 8}, new float[]{bx + l * 3.2f, 8f, 4.5f}, 0.7f, 0.3f);
            }
            // dentes de cima e presas
            for (int z = 10; z <= 17; z += 2) { cabeca.set(-4, -2, z, 0xFFFFFF); cabeca.set(3, -2, z, 0xFFFFFF); }
            for (int x = -3; x <= 2; x++) cabeca.set(x, -2, 17, x % 2 == 0 ? 0xFFFFFF : 0xF2F2F2);
            cabeca.caixa(-4, -4, 16, -4, -2, 16, cor(0xFFFFFF));
            cabeca.caixa(3, -4, 16, 3, -2, 16, cor(0xFFFFFF));
            // galhadas de cervo
            for (int lado = -1; lado <= 1; lado += 2) {
                float l = lado, b = lado < 0 ? -3f : 2f;
                cabeca.tubo(new float[][]{{b, 6, 4}, {b + l * 1.2f, 9.5f, 2}, {b + l * 2.2f, 13, -1}, {b + l * 2.6f, 15.5f, -5}}, 1.05f, 0.55f, GALHADA);
                cabeca.tubo(new float[][]{{b + l * 0.6f, 8, 3}, {b + l * 0.8f, 11, 6}, {b + l * 0.9f, 12.6f, 7.2f}}, 0.7f, 0.4f, GALHADA);
                cabeca.tubo(new float[][]{{b + l * 1.9f, 12, 0}, {b + l * 3.2f, 15.5f, 1.2f}, {b + l * 3.6f, 17.2f, 0.6f}}, 0.65f, 0.4f, GALHADA);
            }
            // barbatanas das bochechas (leque de chamas para tras)
            for (int lado = -1; lado <= 1; lado += 2) {
                float l = lado, b = lado < 0 ? -5.3f : 4.3f;
                tufo(cabeca, new float[]{b, 2.5f, 3}, new float[]{b + l * 3.5f, 4.8f, -3.5f}, 1.0f, 0.35f);
                tufo(cabeca, new float[]{b + l * 0.2f, 0.5f, 3}, new float[]{b + l * 4f, 0.5f, -3}, 1.0f, 0.35f);
                tufo(cabeca, new float[]{b, -1.5f, 3.5f}, new float[]{b + l * 3.2f, -4f, -2.5f}, 0.9f, 0.35f);
            }
            // juba de fogo na nuca
            float[][] juba = {{-4, 4}, {-2, 6}, {1, 6}, {3, 4}, {-4.5f, 1}, {3.5f, 1}, {-0.5f, 7.2f}, {-3, -1}, {2, -1}};
            for (int i = 0; i < juba.length; i++) {
                float x = juba[i][0], y = juba[i][1];
                tufo(cabeca, new float[]{x, y, 1}, new float[]{x * 1.5f - 0.25f, y + 2.5f, -7f - (i % 3) * 1.5f}, 1.2f, 0.4f);
            }

            mandibula = new Parte(-0.5f, -1.5f, 3);
            mandibula.caixa(-3, -4, 3, 2, -3, 16, VERM);
            mandibula.pinta(-3, -4, 3, 2, -4, 16, BARRIGA);
            mandibula.caixa(-2, -2, 5, 1, -2, 15, cor(0x7A1018));          // boca por dentro
            mandibula.caixa(-1, -2, 6, 0, -2, 15, cor(0xE04A68));          // lingua
            mandibula.caixa(-1, -1, 15, 0, 0, 16, cor(0xF06A84));          // ponta da lingua levantada
            for (int z = 9; z <= 15; z += 2) { mandibula.set(-3, -2, z, 0xFFFFFF); mandibula.set(2, -2, z, 0xFFFFFF); }
            mandibula.caixa(-3, -2, 16, -3, -1, 16, cor(0xFFFFFF));
            mandibula.caixa(2, -2, 16, 2, -1, 16, cor(0xFFFFFF));
            for (int i = 0; i < 4; i++) {                                    // barba dourada
                float z = 6 + i * 3f, x = -0.5f + (i % 2 == 0 ? -1.2f : 1.2f);
                tufo(mandibula, new float[]{x, -4.5f, z}, new float[]{x, -8.5f + i * 0.3f, z - 3.5f}, 0.9f, 0.35f);
            }

            // ---- rabo em leque de fogo
            cauda = new Parte(-0.5f, 0, 0);
            float[][] leque = {{1, 1.5f}, {-3, 5.5f}, {-5, 3.5f}, {-8, 8.5f}, {-9.5f, 4.5f}, {-12.5f, 7.5f}, {-12, 2}, {-14.5f, 0},
                    {-12, -2}, {-12.5f, -6.5f}, {-9.5f, -4}, {-8, -7.5f}, {-5.5f, -3}, {-3, -4}, {1, -1.5f}};
            for (int x = -1; x <= 0; x++) {
                final int fx = x;
                for (int z = -16; z <= 2; z++)
                    for (int y = -9; y <= 9; y++) {
                        if (!dentro(leque, z + 0.5f, y + 0.5f)) continue;
                        float u = Math.max(0f, Math.min(1f, (-(z + 0.5f) + Math.abs(y + 0.5f) * 0.4f) / 15f));
                        cauda.set(fx, y, z, chama(u));
                    }
            }

            // ---- perola de fogo
            perola = new Parte(0, 0, 0);
            perola.bola(0, 0, 0, 2.7f, 2.7f, 2.7f, (x, y, z) -> (hash(x, y, z, 105) % 4 == 0 ? 0xFFF2C8 : 0xFFFCF0) | BRILHO);
        }

        /** caminho da cabeca: espiral subindo e descendo em volta do jogador */
        static float[] caminho(float s, boolean cartao) {
            double th = s * (Math.PI * 2 / 7.0);
            float r = (cartao ? 9f : 13.5f) + 1.1f * sen(s * 3.1);
            float y = (cartao ? 0f : 21f) + (cartao ? 3.2f : 10f) * sen(th * 0.5) + 0.9f * sen(s * 5.3);
            return new float[]{cos(th) * r, y, sen(th) * r};
        }

        /** matriz de um ponto do caminho, virado para onde o caminho vai */
        static float[] quadro(float s, boolean cartao, float esc) {
            float[] p = caminho(s, cartao), a = caminho(s - 0.03f, cartao), b = caminho(s + 0.03f, cartao);
            float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
            float yaw = (float) Math.toDegrees(Math.atan2(dx, dz));
            float pitch = (float) Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
            float[] sc = I();
            sc[0] = esc; sc[5] = esc; sc[10] = E * 1.15f;
            return mul(T(p[0], p[1], p[2]), RY(yaw), RX(-pitch), RZ(-20f), sc, T(0.5f, 0, 0));
        }

        void tudo(Destino d, float t, boolean cartao) {
            float vel = (cartao ? 9f : 13.5f) * (float) (Math.PI * 2 / 7.0);
            float passo = 1.26f / vel;
            // cabeca, boca e bigodes
            float[] mh = mul(quadro(t, cartao, E), T(-0.5f, 0, 0), RY(8f * sen(t * 0.8)), RX(-4f * sen(t * 1.1)), T(0.5f, 0, 0));
            d.parte(cabeca, mh);
            d.parte(mandibula, mul(mh, giro(mandibula, 14f + 10f * sen(t * 1.7), 0, 0)));
            for (int lado = -1; lado <= 1; lado += 2) {
                float[] prev = {lado < 0 ? -5.3f : 4.3f, 2.5f, 18.5f};
                for (int i = 1; i <= 11; i++) {
                    float[] nx = {prev[0] + lado * (i < 4 ? 1.1f : 0.5f), 2.5f - i * 0.45f + sen(t * 4.2 - i * 0.55) * 1.3f, 18.5f - i * 2.3f};
                    Aries.linha(d, mh, prev, nx, 1f, 0.32f, 0xFFD24A);
                    prev = nx;
                }
            }
            // corpo
            for (int i = 0; i < N; i++) {
                float s = t - (i + 1) * passo;
                float u = i / (float) (N - 1);
                float esc = E * (1f - 0.55f * (float) Math.pow(u, 1.5));
                float[] m = quadro(s, cartao, esc);
                Parte seg = i < 4 ? segC : (i % 2 == 0 ? segA : segB);
                d.parte(seg, m);
                if (i == 4 || i == 18) {
                    float rema = 26f * sen(t * 4.2 + (i == 18 ? 1.6f : 0f));
                    d.parte(pernaD, mul(m, giro(pernaD, rema, 0, -8f)));
                    d.parte(pernaE, mul(m, giro(pernaE, -rema, 0, 8f)));
                }
                if (i == N - 1) d.parte(cauda, mul(m, T(-0.5f, 0, -1.5f), RY(14f * sen(t * 3.3)), T(0.5f, 0, 0)));
            }
            // perola de fogo la na frente
            float[] pp = caminho(t + 0.5f, cartao);
            float[] mp = mul(T(pp[0], pp[1] + 2.5f, pp[2]), RY(t * 90f), S(E));
            d.parte(perola, mp);
            for (int i = 0; i < 8; i++) {
                double a = Math.toRadians(i * 45 + t * 160);
                float f = (t * 1.6f + i * 0.37f) % 1f;
                float r = 3.4f + f * 1.8f, s = 1.0f * (1f - f) + 0.3f;
                float x = cos(a) * r, z = sen(a) * r, y = sen(a * 2 + t * 3) * 1.2f + f * 2.5f;
                d.caixa(mp, x - s, y - s, z - s, x + s, y + s, z + s, chama(0.2f + f * 0.8f), 0.9f * (1f - f * 0.6f), true);
            }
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

}
