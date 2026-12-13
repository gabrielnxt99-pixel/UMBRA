package com.github.gabrielnxt99pixel.umbra.texturas;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.model.IColoredBakedQuad;
import net.minecraftforge.client.model.IFlexibleBakedModel;
import net.minecraftforge.client.model.IPerspectiveAwareModel;
import org.apache.commons.lang3.tuple.Pair;

import javax.vecmath.Matrix4f;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Modelo de uma variante: os quads ja prontos (montados uma vez) e o resto copiado do modelo original do item/bloco
 * (posicao na mao, no inventario, no chao...). Nada e criado enquanto desenha: as listas devolvidas sao sempre as mesmas.
 */
public class ModeloTextura implements IBakedModel {

    private static final List<BakedQuad> VAZIO = Collections.emptyList();

    protected final IBakedModel base;
    private final List<BakedQuad> gerais;
    private final List<BakedQuad>[] faces;
    private final TextureAtlasSprite particula;

    @SuppressWarnings("unchecked")
    ModeloTextura(IBakedModel base, List<BakedQuad> gerais, List<BakedQuad>[] faces, TextureAtlasSprite particula) {
        this.base = base;
        this.gerais = gerais == null ? VAZIO : Collections.unmodifiableList(new ArrayList<BakedQuad>(gerais));
        this.faces = new List[EnumFacing.values().length];
        for (int i = 0; i < this.faces.length; i++) {
            List<BakedQuad> f = faces == null ? null : faces[i];
            this.faces[i] = f == null || f.isEmpty() ? VAZIO : Collections.unmodifiableList(new ArrayList<BakedQuad>(f));
        }
        this.particula = particula;
    }

    /** item com posicoes do Forge (todos os itens normais) precisa continuar sendo IPerspectiveAwareModel */
    static IBakedModel criar(IBakedModel base, List<BakedQuad> gerais, List<BakedQuad>[] faces, TextureAtlasSprite particula) {
        if (base instanceof IPerspectiveAwareModel) return new Perspectiva((IPerspectiveAwareModel) base, gerais, faces, particula);
        return new ModeloTextura(base, gerais, faces, particula);
    }

    @Override public List<BakedQuad> getFaceQuads(EnumFacing f) { return faces[f.ordinal()]; }
    @Override public List<BakedQuad> getGeneralQuads() { return gerais; }
    @Override public boolean isAmbientOcclusion() { return base.isAmbientOcclusion(); }
    @Override public boolean isGui3d() { return base.isGui3d(); }
    @Override public boolean isBuiltInRenderer() { return false; }
    @Override public TextureAtlasSprite getParticleTexture() { return particula != null ? particula : base.getParticleTexture(); }

    @SuppressWarnings("deprecation")
    @Override public ItemCameraTransforms getItemCameraTransforms() { return base.getItemCameraTransforms(); }

    /** mesma posicao do original em cada visao (mao, inventario, chao); os pares ficam guardados, nada por frame */
    static final class Perspectiva extends ModeloTextura implements IPerspectiveAwareModel {
        private final Object[] pares = new Object[ItemCameraTransforms.TransformType.values().length];

        Perspectiva(IPerspectiveAwareModel base, List<BakedQuad> gerais, List<BakedQuad>[] faces, TextureAtlasSprite particula) {
            super(base, gerais, faces, particula);
        }

        @SuppressWarnings("unchecked")
        @Override
        public Pair<? extends IFlexibleBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType tipo) {
            int i = tipo.ordinal();
            Pair<? extends IFlexibleBakedModel, Matrix4f> p = (Pair<? extends IFlexibleBakedModel, Matrix4f>) pares[i];
            if (p == null) {
                Pair<? extends IFlexibleBakedModel, Matrix4f> o = ((IPerspectiveAwareModel) base).handlePerspective(tipo);
                p = Pair.of(this, o == null ? null : o.getRight());
                pares[i] = p;
            }
            return p;
        }

        @Override
        public VertexFormat getFormat() {
            return ((IFlexibleBakedModel) base).getFormat();
        }
    }

    // ================================================================== quads

    private static final float Z0 = 7.5f / 16f, Z1 = 8.5f / 16f, EPS = 3e-4f, EPS_Z = 4.5e-4f;

    /**
     * Item "achatado" igual ao do Minecraft: frente, verso e as bordas nas partes opacas.
     * Frente/verso usam a textura inteira (qualquer resolucao). Bordas seguem a Mascara (no maximo 64x64 celulas).
     */
    static void quadsItem(List<BakedQuad> out, TextureAtlasSprite s, Mascara m, int tint) {
        float u0 = s.getMinU(), u1 = s.getMaxU(), v0 = s.getMinV(), v1 = s.getMaxV();
        // frente e verso (y = 1 em cima da imagem)
        quad(out, tint, EnumFacing.NORTH,
                0, 0, Z0, u0, v1,
                0, 1, Z0, u0, v0,
                1, 1, Z0, u1, v0,
                1, 0, Z0, u1, v1);
        quad(out, tint, EnumFacing.SOUTH,
                0, 0, Z1, u0, v1,
                1, 0, Z1, u1, v1,
                1, 1, Z1, u1, v0,
                0, 1, Z1, u0, v0);
        if (m == null) return;
        float du = u1 - u0, dv = v1 - v0;
        float za = Z0 - EPS_Z, zb = Z1 + EPS_Z;

        // Bordas. Textura ate 64px: uma faixa por sequencia de pixels (igual ao Minecraft).
        // Textura HD: uma faixa por celula, com a cor de um texel OPACO da celula. Antes a faixa pegava a linha de
        // texels da beirada, que em HD muitas vezes e transparente: a borda saia "picotada" (pente) na mao.
        boolean hd = m.celula > 1;
        for (int lin = 0; lin < m.linhas; lin++) {
            for (int lado = 0; lado < 2; lado++) {
                boolean cima = lado == 0;
                int viz = cima ? lin - 1 : lin + 1;
                int col = 0;
                while (col < m.colunas) {
                    if (!(m.cheio(col, lin) && !m.cheio(col, viz))) { col++; continue; }
                    int ini = col;
                    if (hd) col++;
                    else while (col < m.colunas && m.cheio(col, lin) && !m.cheio(col, viz)) col++;
                    float xa = m.fx(ini), xb = m.fx(col);
                    float y = cima ? 1f - m.fy(lin) + EPS : 1f - m.fy(lin + 1) - EPS;
                    float ua, ub, vv;
                    if (hd) {
                        int t = m.texel(ini, lin, cima ? 0 : 1);
                        ua = ub = u0 + du * ((t % m.larg) + 0.5f) / m.larg;
                        vv = v0 + dv * ((t / m.larg) + 0.5f) / m.alt;
                    } else {
                        float tv = cima ? (lin + 0.5f) / m.alt : (lin + 0.5f) / m.alt;
                        vv = v0 + dv * tv;
                        ua = u0 + du * (xa + 0.1f / m.larg);
                        ub = u0 + du * (xb - 0.1f / m.larg);
                    }
                    quad(out, tint, cima ? EnumFacing.UP : EnumFacing.DOWN,
                            xa - EPS_Z, y, za, ua, vv,
                            xb + EPS_Z, y, za, ub, vv,
                            xb + EPS_Z, y, zb, ub, vv,
                            xa - EPS_Z, y, zb, ua, vv);
                }
            }
        }
        for (int col = 0; col < m.colunas; col++) {
            for (int lado = 0; lado < 2; lado++) {
                boolean esq = lado == 0;
                int viz = esq ? col - 1 : col + 1;
                int lin = 0;
                while (lin < m.linhas) {
                    if (!(m.cheio(col, lin) && !m.cheio(viz, lin))) { lin++; continue; }
                    int ini = lin;
                    if (hd) lin++;
                    else while (lin < m.linhas && m.cheio(col, lin) && !m.cheio(viz, lin)) lin++;
                    float ya = 1f - m.fy(ini), yb = 1f - m.fy(lin);
                    float x = esq ? m.fx(col) - EPS : m.fx(col + 1) + EPS;
                    float uu, va, vb;
                    if (hd) {
                        int t = m.texel(col, ini, esq ? 2 : 3);
                        uu = u0 + du * ((t % m.larg) + 0.5f) / m.larg;
                        va = vb = v0 + dv * ((t / m.larg) + 0.5f) / m.alt;
                    } else {
                        uu = u0 + du * (col + 0.5f) / m.larg;
                        va = v0 + dv * (m.fy(ini) + 0.1f / m.alt);
                        vb = v0 + dv * (m.fy(lin) - 0.1f / m.alt);
                    }
                    quad(out, tint, esq ? EnumFacing.WEST : EnumFacing.EAST,
                            x, ya + EPS_Z, za, uu, va,
                            x, yb - EPS_Z, za, uu, vb,
                            x, yb - EPS_Z, zb, uu, vb,
                            x, ya + EPS_Z, zb, uu, va);
                }
            }
        }
    }

    /** um quad no formato do Minecraft (7 ints por vertice: posicao, cor, uv, normal), virado para fora */
    private static void quad(List<BakedQuad> out, int tint, EnumFacing face,
                             float x0, float y0, float z0, float u0, float v0,
                             float x1, float y1, float z1, float u1, float v1,
                             float x2, float y2, float z2, float u2, float v2,
                             float x3, float y3, float z3, float u3, float v3) {
        float nx = face.getFrontOffsetX(), ny = face.getFrontOffsetY(), nz = face.getFrontOffsetZ();
        // sentido anti-horario visto de fora (por causa do cull)
        float ax = x1 - x0, ay = y1 - y0, az = z1 - z0, bx = x2 - x0, by = y2 - y0, bz = z2 - z0;
        float cx = ay * bz - az * by, cy = az * bx - ax * bz, cz = ax * by - ay * bx;
        boolean inverter = cx * nx + cy * ny + cz * nz < 0;
        int normal = (((byte) (nx * 127)) & 0xFF) | ((((byte) (ny * 127)) & 0xFF) << 8) | ((((byte) (nz * 127)) & 0xFF) << 16);
        int[] d = new int[28];
        if (!inverter) {
            vert(d, 0, x0, y0, z0, u0, v0, normal);
            vert(d, 1, x1, y1, z1, u1, v1, normal);
            vert(d, 2, x2, y2, z2, u2, v2, normal);
            vert(d, 3, x3, y3, z3, u3, v3, normal);
        } else {
            vert(d, 0, x0, y0, z0, u0, v0, normal);
            vert(d, 1, x3, y3, z3, u3, v3, normal);
            vert(d, 2, x2, y2, z2, u2, v2, normal);
            vert(d, 3, x1, y1, z1, u1, v1, normal);
        }
        out.add(new BakedQuad(d, tint, face));
    }

    private static void vert(int[] d, int i, float x, float y, float z, float u, float v, int normal) {
        int o = i * 7;
        d[o] = Float.floatToRawIntBits(x);
        d[o + 1] = Float.floatToRawIntBits(y);
        d[o + 2] = Float.floatToRawIntBits(z);
        d[o + 3] = -1;
        d[o + 4] = Float.floatToRawIntBits(u);
        d[o + 5] = Float.floatToRawIntBits(v);
        d[o + 6] = normal;
    }

    /**
     * Copia os quads trocando o sprite "de" pelo "para" (mesma posicao relativa dentro do sprite).
     * Usado no Bedrock/Endstone (bloco e bloco na mao). Quads de outro sprite ficam como estao.
     */
    static List<BakedQuad> remapear(List<BakedQuad> src, TextureAtlasSprite de, TextureAtlasSprite para) {
        List<BakedQuad> out = new ArrayList<BakedQuad>(src == null ? 0 : src.size());
        if (src == null) return out;
        float du = de.getMaxU() - de.getMinU(), dv = de.getMaxV() - de.getMinV();
        float pu = para.getMaxU() - para.getMinU(), pv = para.getMaxV() - para.getMinV();
        for (BakedQuad q : src) {
            int[] d = q.getVertexData().clone();
            int st = d.length / 4;
            if (st < 6 || du == 0 || dv == 0) { out.add(q); continue; }
            float mu = 0, mv = 0;
            for (int i = 0; i < 4; i++) {
                mu += Float.intBitsToFloat(d[i * st + 4]);
                mv += Float.intBitsToFloat(d[i * st + 5]);
            }
            mu /= 4; mv /= 4;
            if (mu < de.getMinU() || mu > de.getMaxU() || mv < de.getMinV() || mv > de.getMaxV()) { out.add(q); continue; }
            for (int i = 0; i < 4; i++) {
                int o = i * st;
                float fu = (Float.intBitsToFloat(d[o + 4]) - de.getMinU()) / du;
                float fv = (Float.intBitsToFloat(d[o + 5]) - de.getMinV()) / dv;
                d[o + 4] = Float.floatToRawIntBits(para.getMinU() + fu * pu);
                d[o + 5] = Float.floatToRawIntBits(para.getMinV() + fv * pv);
            }
            out.add(q instanceof IColoredBakedQuad ? new IColoredBakedQuad.ColoredBakedQuad(d, q.getTintIndex(), q.getFace())
                    : new BakedQuad(d, q.getTintIndex(), q.getFace()));
        }
        return out;
    }
}
