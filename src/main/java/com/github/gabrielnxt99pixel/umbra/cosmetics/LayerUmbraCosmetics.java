package com.github.gabrielnxt99pixel.umbra.cosmetics;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Desenha os cosmeticos do UMBRA no jogador: aura, asas, mini dragoes e luvas.
 * Coordenadas no espaco do modelo: y cresce para BAIXO, pes em y ~ 1.5, cabeca em y ~ -0.5,
 * frente do jogador em -z, costas em +z. 1 unidade = 1 bloco.
 */
public class LayerUmbraCosmetics implements LayerRenderer<EntityLivingBase> {

    private static final ResourceLocation DRAGAO = new ResourceLocation("textures/entity/enderdragon/dragon.png");
    private static final float PES = 1.47f;

    private final RenderPlayer render;
    private static ModelDragon modeloDragao;
    private static EntityDragon dragaoFalso;
    private static World mundoDoDragao;

    /** Asas desenhadas pelo usuario: textura da asa ESQUERDA, com a raiz (onde encosta nas costas) na borda direita. */
    public static final class AsaDesenhada {
        final String arquivo;
        final float altura;   // altura da asa em blocos
        final float raizY;    // altura da raiz na imagem (0 = topo, 1 = base)
        final boolean brilhos;
        ResourceLocation tex;
        float proporcao = 1f; // largura / altura
        boolean falhou;
        AsaDesenhada(String arquivo, float altura, float raizY, boolean brilhos) {
            this.arquivo = arquivo; this.altura = altura; this.raizY = raizY; this.brilhos = brilhos;
        }
    }

    private static final Map<String, AsaDesenhada> DESENHADAS = new HashMap<String, AsaDesenhada>();
    static {
        DESENHADAS.put("galaxy", new AsaDesenhada("galaxy", 1.7f, 0.87f, true));
        DESENHADAS.put("crystal", new AsaDesenhada("crystal", 1.55f, 0.81f, true));
        DESENHADAS.put("prism", new AsaDesenhada("prism", 1.5f, 0.82f, false));
        DESENHADAS.put("chains", new AsaDesenhada("chains", 2.3f, 0.52f, false));
        DESENHADAS.put("seraph", new AsaDesenhada("seraph", 1.85f, 0.55f, false));
    }

    public static AsaDesenhada asaDesenhada(String estilo) {
        return DESENHADAS.get(estilo);
    }

    static boolean carregar(AsaDesenhada a) {
        if (a.tex != null) return true;
        if (a.falhou) return false;
        try (InputStream in = LayerUmbraCosmetics.class.getResourceAsStream("/assets/umbra/wings/" + a.arquivo + ".png")) {
            BufferedImage img = ImageIO.read(in);
            a.proporcao = img.getWidth() / (float) img.getHeight();
            a.tex = Minecraft.getMinecraft().getTextureManager()
                    .getDynamicTextureLocation("umbra_wing_" + a.arquivo, new DynamicTexture(img));
            return true;
        } catch (Exception ex) {
            a.falhou = true;
            System.out.println("[UMBRA] Nao consegui carregar a asa " + a.arquivo + ": " + ex);
            return false;
        }
    }

    public LayerUmbraCosmetics(RenderPlayer render) {
        this.render = render;
    }

    @Override
    public void doRenderLayer(EntityLivingBase e, float limbSwing, float limbSwingAmount, float partialTicks,
                              float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (!(e instanceof AbstractClientPlayer) || e.isInvisible()) return;
        AbstractClientPlayer p = (AbstractClientPlayer) e;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.getRenderViewEntity() != null && p != mc.getRenderViewEntity()
                && p.getDistanceSqToEntity(mc.getRenderViewEntity()) > 64 * 64) return;

        String nome = p.getName();
        String aura = UmbraCosmetics.de(nome, UmbraCosmetics.AURA);
        String asas = UmbraCosmetics.de(nome, UmbraCosmetics.WINGS);
        String pet = UmbraCosmetics.de(nome, UmbraCosmetics.PET);
        String luvas = UmbraCosmetics.de(nome, UmbraCosmetics.GLOVES);
        String chapeu = UmbraCosmetics.de(nome, UmbraCosmetics.HAT);
        String acess = UmbraCosmetics.de(nome, UmbraCosmetics.ACC);
        if (aura.isEmpty() && asas.isEmpty() && pet.isEmpty() && luvas.isEmpty() && chapeu.isEmpty() && acess.isEmpty()) return;

        float t = ageInTicks;
        GlStateManager.pushMatrix();
        try {
            if (!luvas.isEmpty()) {
                String est = UmbraCosmetics.estilo(luvas);
                if (CosmeticosUmbra.existe(est)) PetsUmbra.desenharNoMundo(p, render.getMainModel(), est, t, partialTicks, 1f);
                else luvas(p, luvas, t);
            }
            if (!chapeu.isEmpty()) {
                String est = UmbraCosmetics.estilo(chapeu);
                if (CosmeticosUmbra.existe(est)) PetsUmbra.desenharNoMundo(p, render.getMainModel(), est, t, partialTicks, 1f);
                else chapeu(chapeu, t);
            }
            if (!acess.isEmpty()) acessorio(acess, t);
            if (!asas.isEmpty()) {
                String est = UmbraCosmetics.estilo(asas);
                if (CosmeticosUmbra.existe(est)) {
                    // com capa: empurra as asas para tras junto com o balanco da capa
                    GlStateManager.pushMatrix();
                    if (temCapa(p)) {
                        float ang = (float) Math.toRadians(anguloCapa(p, partialTicks));
                        GlStateManager.translate(0f, 0f, Math.max(0f, 0.3f * (float) Math.sin(ang) + 0.01f));
                    }
                    PetsUmbra.desenharNoMundo(p, render.getMainModel(), est, t, partialTicks, UmbraCosmetics.tamanhoDe(asas) / 100f);
                    GlStateManager.popMatrix();
                } else asas(p, asas, t, partialTicks);
            }
            if (!pet.isEmpty()) {
                String est = UmbraCosmetics.estilo(pet);
                if (PetsUmbra.existe(est))
                    PetsUmbra.desenharNoMundo(p, render.getMainModel().bipedHead, est, t, partialTicks, UmbraCosmetics.tamanhoDe(pet) / 100f);
                else dragoes(p, pet, t, partialTicks);
            }
            if (!aura.isEmpty()) {
                String est = UmbraCosmetics.estilo(aura);
                if (AurasUmbra.existe(est)) {
                    if (est.equals("ecos")) ecos(p, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, partialTicks);
                    PetsUmbra.desenharNoMundo(p, render.getMainModel().bipedHead, est, t, partialTicks, 1f);
                }
                else aura(aura, t);
            }
        } catch (Throwable ignored) {
        } finally {
            restaurar();
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }

    // =====================================================================
    // utilidades
    // =====================================================================

    // =====================================================================
    // FANTASMAS DO PASSADO: copias translucidas da skin repetindo os movimentos com atraso
    // =====================================================================

    private static final Map<Integer, float[][]> HIST = new HashMap<Integer, float[][]>();
    private static final int NH = 90;

    /** guarda (tempo, balanco, forca do balanco, giro da cabeca, inclinacao) de cada quadro e devolve o de 'atras' ticks antes */
    private static float[] lembrar(AbstractClientPlayer p, float ls, float lsa, float age, float hy, float hp, float atras) {
        float[][] h = HIST.get(p.getEntityId());
        if (h == null) {
            if (HIST.size() > 100) HIST.clear();
            h = new float[NH + 1][];
            h[NH] = new float[]{0};
            HIST.put(p.getEntityId(), h);
        }
        int n = (int) h[NH][0];
        int ult = (n + NH - 1) % NH;
        if (h[ult] == null || Math.abs(h[ult][0] - age) > 0.01f) {
            h[n] = new float[]{age, ls, lsa, hy, hp};
            h[NH][0] = (n + 1) % NH;
            ult = n;
        }
        float alvo = age - atras;
        float[] melhor = h[ult];
        for (int i = 0; i < NH; i++) {
            float[] a = h[(ult - i + NH) % NH];
            if (a == null || a[0] > age + 0.01f) break;
            melhor = a;
            if (a[0] <= alvo) break;
        }
        return melhor;
    }

    private void ecos(AbstractClientPlayer p, float ls, float lsa, float age, float hy, float hp, float sc, float pt) {
        ModelPlayer m = render.getMainModel();
        float[][] f = new float[3][], s = new float[3][];
        for (int k = 0; k < 3; k++) {
            f[k] = AurasEpicas.Ecos.fantasma(k, age / 20f);
            s[k] = lembrar(p, ls, lsa, age, hy, hp, f[k][3] * 20f);
        }
        GlStateManager.pushMatrix();
        try {
            GlStateManager.enableTexture2D();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.depthMask(false);
            GlStateManager.disableLighting();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240f, 240f);
            Minecraft.getMinecraft().getTextureManager().bindTexture(p.getLocationSkin());
            for (int k = 0; k < 3; k++) {
                if (f[k][2] < 0.02f) continue;
                GlStateManager.pushMatrix();
                GlStateManager.translate(f[k][0], 0f, f[k][1]);
                GlStateManager.color(0.62f, 0.86f, 1f, f[k][2]);
                m.render(p, s[k][1], s[k][2], s[k][0], s[k][3], s[k][4], sc);
                GlStateManager.popMatrix();
            }
        } finally {
            m.setRotationAngles(ls, lsa, age, hy, hp, sc, p);
            int luz = p.getBrightnessForRender(pt);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, luz % 65536, luz / 65536f);
            GlStateManager.color(1f, 1f, 1f, 1f);
            GlStateManager.depthMask(true);
            GlStateManager.enableLighting();
            GlStateManager.popMatrix();
        }
    }

    private static void semTextura(boolean aditivo) {
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        if (aditivo) GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        else GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableCull();
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private static void restaurar() {
        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.depthMask(true);
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GL11.glLineWidth(1f);
    }

    private static void v(WorldRenderer w, double x, double y, double z, int rgb, float a) {
        w.pos(x, y, z).color(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f, a).endVertex();
    }

    private static int misturar(int a, int b, float f) {
        int r = (int) (((a >> 16) & 255) * (1 - f) + ((b >> 16) & 255) * f);
        int g = (int) (((a >> 8) & 255) * (1 - f) + ((b >> 8) & 255) * f);
        int bl = (int) ((a & 255) * (1 - f) + (b & 255) * f);
        return (r << 16) | (g << 8) | bl;
    }

    private static int clarear(int c, float f) {
        return misturar(c, 0xFFFFFF, f);
    }

    private static int escurecer(int c, float f) {
        return misturar(c, 0x000000, f);
    }

    /** anel horizontal na altura y, com transparencia indo de aIn (dentro) para aOut (fora) */
    private static void anel(double y, double rIn, double rOut, int cor, float aIn, float aOut, int seg) {
        Tessellator tes = Tessellator.getInstance();
        WorldRenderer w = tes.getWorldRenderer();
        w.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < seg; i++) {
            double a1 = Math.PI * 2 * i / seg, a2 = Math.PI * 2 * (i + 1) / seg;
            v(w, Math.cos(a1) * rIn, y, Math.sin(a1) * rIn, cor, aIn);
            v(w, Math.cos(a1) * rOut, y, Math.sin(a1) * rOut, cor, aOut);
            v(w, Math.cos(a2) * rOut, y, Math.sin(a2) * rOut, cor, aOut);
            v(w, Math.cos(a2) * rIn, y, Math.sin(a2) * rIn, cor, aIn);
        }
        tes.draw();
    }

    /** cristal (octaedro) brilhante */
    private static void cristal(double x, double y, double z, double r, int cor, float a) {
        Tessellator tes = Tessellator.getInstance();
        WorldRenderer w = tes.getWorldRenderer();
        w.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        double[][] eq = {{r, 0}, {0, r}, {-r, 0}, {0, -r}};
        for (int i = 0; i < 4; i++) {
            double[] p1 = eq[i], p2 = eq[(i + 1) % 4];
            for (int s = -1; s <= 1; s += 2) {
                v(w, x, y + s * r * 1.4, z, clarear(cor, 0.6f), a);
                v(w, x + p1[0], y, z + p1[1], cor, a * 0.8f);
                v(w, x + p2[0], y, z + p2[1], cor, a * 0.8f);
            }
        }
        tes.draw();
    }

    // =====================================================================
    // AURA
    // =====================================================================

    private static void aura(String valor, float t) {
        String estilo = UmbraCosmetics.estilo(valor), corId = UmbraCosmetics.corDe(valor);
        int cor = UmbraCosmetics.principal(corId, t);
        semTextura(true);
        GlStateManager.depthMask(false);

        if (estilo.equals("sparks")) { particulas(corId, t); return; }
        if (estilo.equals("spiral")) { espiral(corId, t); return; }
        boolean halo = estilo.equals("halo") || estilo.equals("full");
        boolean orbs = estilo.equals("orbs") || estilo.equals("full");
        float pulso = 0.75f + 0.25f * (float) Math.sin(t * 0.15);

        if (halo) {
            // anel brilhante nos pes
            anel(PES, 0.38, 0.55, cor, 0f, 0.85f * pulso, 48);
            anel(PES, 0.55, 0.72, cor, 0.85f * pulso, 0f, 48);
            // brilho subindo do chao
            Tessellator tes = Tessellator.getInstance();
            WorldRenderer w = tes.getWorldRenderer();
            w.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
            int seg = 32;
            double r = 0.58, topo = PES - 0.9;
            for (int i = 0; i < seg; i++) {
                double a1 = Math.PI * 2 * i / seg, a2 = Math.PI * 2 * (i + 1) / seg;
                v(w, Math.cos(a1) * r, PES, Math.sin(a1) * r, cor, 0.32f * pulso);
                v(w, Math.cos(a1) * r * 0.9, topo, Math.sin(a1) * r * 0.9, cor, 0f);
                v(w, Math.cos(a2) * r * 0.9, topo, Math.sin(a2) * r * 0.9, cor, 0f);
                v(w, Math.cos(a2) * r, PES, Math.sin(a2) * r, cor, 0.32f * pulso);
            }
            tes.draw();
            // dois aneis subindo pelo corpo
            for (int k = 0; k < 2; k++) {
                float fase = ((t * 0.018f) + k * 0.5f) % 1f;
                double y = PES - fase * 2.05;
                float a = (float) Math.sin(Math.PI * fase) * 0.75f;
                double raio = 0.52 - 0.12 * fase;
                anel(y, raio - 0.05, raio, cor, 0f, a, 40);
                anel(y, raio, raio + 0.05, cor, a, 0f, 40);
            }
        }

        if (orbs) {
            int n = 3;
            for (int i = 0; i < n; i++) {
                for (int rastro = 0; rastro < 7; rastro++) {
                    float tt = t - rastro * 1.2f;
                    double ang = Math.toRadians(tt * 4.5 + i * 360.0 / n);
                    double y = 0.55 + 0.38 * Math.sin(tt * 0.07 + i * 2.1);
                    double x = Math.cos(ang) * 0.78, z = Math.sin(ang) * 0.78;
                    float a = 1f - rastro / 7f;
                    if (rastro == 0) {
                        cristal(x, y, z, 0.16, cor, 0.25f);
                        cristal(x, y, z, 0.075, clarear(cor, 0.4f), 0.95f);
                    } else {
                        cristal(x, y, z, 0.05 * a, cor, 0.5f * a);
                    }
                }
            }
        }
    }

    // =====================================================================
    // ASAS
    // =====================================================================

    /** angulo da capa (mesma conta da capa do Minecraft), em graus */
    private static float anguloCapa(AbstractClientPlayer p, float pt) {
        double d0 = p.prevChasingPosX + (p.chasingPosX - p.prevChasingPosX) * pt - (p.prevPosX + (p.posX - p.prevPosX) * pt);
        double d1 = p.prevChasingPosY + (p.chasingPosY - p.prevChasingPosY) * pt - (p.prevPosY + (p.posY - p.prevPosY) * pt);
        double d2 = p.prevChasingPosZ + (p.chasingPosZ - p.prevChasingPosZ) * pt - (p.prevPosZ + (p.posZ - p.prevPosZ) * pt);
        float f = p.prevRenderYawOffset + (p.renderYawOffset - p.prevRenderYawOffset) * pt;
        double d3 = Math.sin(f * Math.PI / 180.0), d4 = -Math.cos(f * Math.PI / 180.0);
        float f1 = (float) d1 * 10f;
        f1 = Math.max(-6f, Math.min(32f, f1));
        float f2 = (float) (d0 * d3 + d2 * d4) * 100f;
        if (f2 < 0f) f2 = 0f;
        float f4 = p.prevCameraYaw + (p.cameraYaw - p.prevCameraYaw) * pt;
        f1 += (float) Math.sin((p.prevDistanceWalkedModified + (p.distanceWalkedModified - p.prevDistanceWalkedModified) * pt) * 6f) * 32f * f4;
        if (p.isSneaking()) f1 += 25f;
        return Math.max(0f, Math.min(110f, 6f + f2 / 2f + f1));
    }

    private static boolean temCapa(AbstractClientPlayer p) {
        try {
            return p.hasPlayerInfo() && p.getLocationCape() != null
                    && p.isWearing(net.minecraft.entity.player.EnumPlayerModelParts.CAPE);
        } catch (Throwable t) {
            return false;
        }
    }

    private static void asas(AbstractClientPlayer p, String valor, float t, float pt) {
        String estilo = UmbraCosmetics.estilo(valor), corId = UmbraCosmetics.corDe(valor);
        int cor = UmbraCosmetics.principal(corId, t), escura = UmbraCosmetics.detalhe(corId, t);
        semTextura(false);
        GlStateManager.depthMask(true);

        boolean voando = p.capabilities.isFlying || !p.onGround;
        float vel = voando ? 0.32f : (p.isSprinting() ? 0.22f : 0.11f);
        float bater = (float) Math.sin(t * vel);
        float abrir = voando ? 0f : 18f;

        GlStateManager.pushMatrix();
        // com capa: as asas ficam logo atras da capa (por cima dela, vendo de costas), acompanhando o balanco
        // raiz da asa encostada nas costas (como se saisse do corpo).
        // com capa: a raiz sai de cima da capa, na altura dos ombros, acompanhando o balanco dela
        float zAsa = p.isSneaking() ? 0.28f : 0.135f;
        if (temCapa(p)) {
            float ang = (float) Math.toRadians(anguloCapa(p, pt));
            zAsa = Math.max(zAsa, 0.125f + 0.3f * (float) Math.sin(ang) + 0.02f);
        }
        GlStateManager.translate(0f, p.isSneaking() ? 0.33f : 0.12f, zAsa);
        if (p.isSneaking()) GlStateManager.rotate(28f, 1f, 0f, 0f);
        float k = UmbraCosmetics.tamanhoDe(valor) / 100f;
        GlStateManager.scale(k, k, k);
        for (int lado = -1; lado <= 1; lado += 2) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(lado, 1f, 1f);
            GlStateManager.translate(0.02f, 0f, 0f);
            GlStateManager.rotate(-(12f + abrir + bater * 16f), 0f, 1f, 0f); // abre/fecha para tras
            GlStateManager.rotate(bater * 10f, 0f, 0f, 1f);                   // sobe/desce
            AsaDesenhada desenhada = DESENHADAS.get(estilo);
            if (desenhada != null) asaTextura(desenhada, t, lado);
            else if (estilo.equals("angel")) asaAnjo(cor, escura, t);
            else asaDragao(cor, escura, estilo.equals("demon"));
            GlStateManager.popMatrix();
        }
        GlStateManager.popMatrix();
    }

    /** asa desenhada: quad com a textura, raiz encostada nas costas e ponta para fora */
    private static void asaTextura(AsaDesenhada a, float t, int lado) {
        if (!carregar(a)) return;
        float h = a.altura, w = h * a.proporcao;
        float yTopo = -a.raizY * h, yBase = (1f - a.raizY) * h;

        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1f);
        GlStateManager.disableCull();
        GlStateManager.disableLighting();
        GlStateManager.color(1f, 1f, 1f, 1f);
        Minecraft.getMinecraft().getTextureManager().bindTexture(a.tex);

        Tessellator tes = Tessellator.getInstance();
        WorldRenderer wr = tes.getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        // u=1 (borda direita da imagem) = raiz, em x=0; u=0 (ponta) = x=w
        wr.pos(0, yTopo, 0).tex(1, 0).endVertex();
        wr.pos(w, yTopo, 0).tex(0, 0).endVertex();
        wr.pos(w, yBase, 0).tex(0, 1).endVertex();
        wr.pos(0, yBase, 0).tex(1, 1).endVertex();
        tes.draw();

        // brilhinhos piscando em cima das asas de galaxia/cristal
        if (a.brilhos) {
            semTextura(true);
            GlStateManager.depthMask(false);
            float[][] pontos = {{0.25f, 0.2f}, {0.55f, 0.35f}, {0.4f, 0.6f}, {0.75f, 0.55f}, {0.15f, 0.45f}, {0.65f, 0.15f}};
            for (int i = 0; i < pontos.length; i++) {
                float pisca = (float) Math.max(0, Math.sin(t * 0.12 + i * 1.7 + (lado > 0 ? 0 : 0.9)));
                if (pisca < 0.05f) continue;
                double x = w * (1 - pontos[i][0]), y = yTopo + (yBase - yTopo) * pontos[i][1];
                cristal(x, y, -0.01, 0.035 * pisca, 0xFFFFFF, 0.9f * pisca);
            }
        }
    }

    private static void asaDragao(int cor, int escura, boolean demonio) {
        float k = demonio ? 1.15f : 1f;
        double[] R = {0, 0, 0};
        double[] E = {0.42 * k, -0.42 * k, 0.05};
        double[] T = {1.28 * k, -0.62 * k, 0.14};
        double[][] dedos = demonio
                ? new double[][]{{1.22 * k, 0.02, 0.18}, {1.0 * k, 0.38 * k, 0.15}, {0.66 * k, 0.6 * k, 0.11}, {0.28 * k, 0.5 * k, 0.06}}
                : new double[][]{{1.12, 0.05, 0.17}, {0.88, 0.42, 0.13}, {0.5, 0.55, 0.08}};

        Tessellator tes = Tessellator.getInstance();
        WorldRenderer w = tes.getWorldRenderer();

        // membrana: do escuro (raiz) para a cor (pontas), com recortes entre os dedos
        w.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        double[] anterior = T;
        for (double[] d : dedos) {
            double[] meio = {(anterior[0] + d[0]) / 2 * 0.86 + E[0] * 0.14, (anterior[1] + d[1]) / 2 * 0.86 + E[1] * 0.14,
                    (anterior[2] + d[2]) / 2};
            tri(w, E, anterior, meio, escura, cor, cor, 0.92f, 0.82f);
            tri(w, E, meio, d, escura, cor, cor, 0.92f, 0.82f);
            anterior = d;
        }
        tri(w, R, E, anterior, escura, escura, cor, 0.95f, 0.85f);
        tes.draw();

        // ossos
        int osso = demonio ? escurecer(escura, 0.5f) : clarear(escura, 0.15f);
        GL11.glLineWidth(3.2f);
        w.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        linha(w, R, E, osso);
        linha(w, E, T, osso);
        for (double[] d : dedos) linha(w, E, d, osso);
        tes.draw();

        // garras/espinhos
        w.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_COLOR);
        int garra = demonio ? cor : clarear(cor, 0.5f);
        espinho(w, E, 0, -0.14 * k, garra);
        espinho(w, T, 0.12 * k, -0.06 * k, garra);
        if (demonio) for (double[] d : dedos) espinho(w, d, 0.04, 0.1, garra);
        tes.draw();
    }

    private static void asaAnjo(int cor, int escura, float t) {
        Tessellator tes = Tessellator.getInstance();
        WorldRenderer w = tes.getWorldRenderer();
        double[] R = {0, 0, 0}, A1 = {0.38, -0.36, 0.04}, A2 = {1.0, -0.5, 0.12};
        int clara = clarear(cor, 0.55f);
        w.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        // duas camadas de penas: longas (fundo) e curtas (frente)
        for (int camada = 0; camada < 2; camada++) {
            int n = camada == 0 ? 11 : 9;
            for (int i = 0; i < n; i++) {
                double u = i / (double) (n - 1);
                double[] base = u < 0.4 ? lerp(R, A1, u / 0.4) : lerp(A1, A2, (u - 0.4) / 0.6);
                double comp = camada == 0 ? 0.45 + 0.55 * u : 0.25 + 0.3 * u;
                double ang = Math.toRadians(70 - 55 * u + 4 * Math.sin(t * 0.08 + i));
                double dx = Math.cos(ang) * comp * 0.55, dy = Math.sin(ang) * comp;
                double larg = 0.055 + 0.03 * u;
                double z = base[2] + (camada == 0 ? 0.0 : -0.02);
                int c1 = camada == 0 ? cor : clara, c2 = camada == 0 ? clara : 0xFFFFFF;
                float a = camada == 0 ? 0.9f : 0.95f;
                v(w, base[0] - larg, base[1], z, c1, a);
                v(w, base[0] + larg, base[1], z, c1, a);
                v(w, base[0] + dx + larg * 0.4, base[1] + dy, z + 0.02, c2, a * 0.85f);
                v(w, base[0] + dx - larg * 0.6, base[1] + dy * 0.97, z + 0.02, c2, a * 0.85f);
            }
        }
        tes.draw();
        GL11.glLineWidth(2.6f);
        w.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        linha(w, R, A1, escura);
        linha(w, A1, A2, escura);
        tes.draw();
    }

    private static double[] lerp(double[] a, double[] b, double f) {
        return new double[]{a[0] + (b[0] - a[0]) * f, a[1] + (b[1] - a[1]) * f, a[2] + (b[2] - a[2]) * f};
    }

    private static void tri(WorldRenderer w, double[] a, double[] b, double[] c, int ca, int cb, int cc, float aa, float ab) {
        v(w, a[0], a[1], a[2], ca, aa);
        v(w, b[0], b[1], b[2], cb, ab);
        v(w, c[0], c[1], c[2], cc, ab);
    }

    private static void linha(WorldRenderer w, double[] a, double[] b, int cor) {
        v(w, a[0], a[1], a[2], cor, 1f);
        v(w, b[0], b[1], b[2], cor, 1f);
    }

    private static void espinho(WorldRenderer w, double[] p, double dx, double dy, int cor) {
        v(w, p[0] - 0.025, p[1], p[2], cor, 1f);
        v(w, p[0] + 0.025, p[1], p[2], cor, 1f);
        v(w, p[0] + dx, p[1] + dy, p[2] + 0.01, clarear(cor, 0.4f), 1f);
    }

    // =====================================================================
    // MINI DRAGOES
    // =====================================================================

    private static void dragoes(AbstractClientPlayer p, String valor, float t, float partialTicks) {
        String estilo = UmbraCosmetics.estilo(valor), corId = UmbraCosmetics.corDe(valor);
        if (estilo.equals("phoenix")) { fenix(corId, t); return; }
        if (estilo.equals("wisps")) { wisps(corId, t); return; }
        int n = estilo.endsWith("3") ? 3 : estilo.endsWith("2") ? 2 : 1;
        World mundo = p.worldObj;
        if (mundo == null) return;
        if (dragaoFalso == null || mundoDoDragao != mundo) {
            dragaoFalso = new EntityDragon(mundo);
            mundoDoDragao = mundo;
        }
        if (modeloDragao == null) modeloDragao = new ModelDragon(0f);
        int cor = UmbraCosmetics.principal(corId, t);

        for (int i = 0; i < n; i++) {
            double fase = t * 2.4 + i * 360.0 / n;
            double rad = Math.toRadians(fase);
            double raio = 1.25 + 0.1 * i;
            double x = Math.cos(rad) * raio, z = Math.sin(rad) * raio;
            double y = -0.25 + 0.15 * Math.sin(t * 0.09 + i * 2.0);

            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, z);
            GlStateManager.rotate((float) (180.0 - fase), 0f, 1f, 0f); // olhando para onde voa
            GlStateManager.scale(0.07f, 0.07f, 0.07f);
            GlStateManager.translate(0f, -1.2f, 0f);

            dragaoFalso.prevAnimTime = t * 0.035f + i * 0.33f;
            dragaoFalso.animTime = dragaoFalso.prevAnimTime;

            // 1) o dragao com a textura dele
            GlStateManager.enableTexture2D();
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color(1f, 1f, 1f, 1f);
            Minecraft.getMinecraft().getTextureManager().bindTexture(DRAGAO);
            modeloDragao.setLivingAnimations(dragaoFalso, 0f, 0f, partialTicks);
            modeloDragao.render(dragaoFalso, 0f, 0f, t, 0f, 0f, 0.0625f);

            // 2) brilho colorido por cima (a cor escolhida)
            semTextura(true);
            GlStateManager.depthMask(false);
            GlStateManager.color(((cor >> 16) & 255) / 255f, ((cor >> 8) & 255) / 255f, (cor & 255) / 255f, 0.55f);
            GlStateManager.scale(1.04f, 1.04f, 1.04f);
            modeloDragao.render(dragaoFalso, 0f, 0f, t, 0f, 0f, 0.0625f);
            GlStateManager.depthMask(true);
            GlStateManager.shadeModel(GL11.GL_FLAT);
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GlStateManager.popMatrix();
        }

        // rastro brilhante atras de cada dragao
        semTextura(true);
        GlStateManager.depthMask(false);
        for (int i = 0; i < n; i++) {
            for (int r = 1; r < 9; r++) {
                double fase = (t - r * 1.4) * 2.4 + i * 360.0 / n;
                double rad = Math.toRadians(fase);
                double raio = 1.25 + 0.1 * i;
                double y = -0.25 + 0.15 * Math.sin((t - r * 1.4) * 0.09 + i * 2.0) - 0.02;
                float a = 0.5f * (1f - r / 9f);
                cristal(Math.cos(rad) * raio, y, Math.sin(rad) * raio, 0.04 * (1f - r / 10f), cor, a);
            }
        }
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    // =====================================================================
    // LUVAS
    // =====================================================================

    private void luvas(AbstractClientPlayer p, String valor, float t) {
        String estilo = UmbraCosmetics.estilo(valor), corId = UmbraCosmetics.corDe(valor);
        int cor = UmbraCosmetics.principal(corId, t), detalhe = UmbraCosmetics.detalhe(corId, t);
        boolean fino = "slim".equals(p.getSkinType());
        boolean boxe = estilo.equals("boxing");
        ModelPlayer m = render.getMainModel();
        semTextura(false);
        GlStateManager.depthMask(true);

        if (estilo.equals("classic") || estilo.equals("boxing") || estilo.equals("voxel")) {
            braco(m.bipedRightArm, true, fino, boxe, cor, detalhe);
            braco(m.bipedLeftArm, false, fino, boxe, cor, detalhe);
        } else {
            if (estilo.equals("blaze")) estilo = "flame";
            maoEfeito(m.bipedRightArm, true, fino, estilo, corId, t);
            maoEfeito(m.bipedLeftArm, false, fino, estilo, corId, t);
        }
    }

    // ---------- luvas voxel (Frost, Blaze, Void, Toxic, Storm, Voxel) ----------

    private static final Map<String, int[]> TEMAS = new HashMap<String, int[]>();
    static {
        TEMAS.put("frost", new int[]{0x7FE8F2, 0x45C8E0, 0x2BA6C9, 0xB8F6FF, 0x1F86A8});
        TEMAS.put("blaze", new int[]{0xFFB020, 0xFF7A10, 0xFFE04A, 0xE84A10, 0xFFC94A});
        TEMAS.put("void", new int[]{0x0B0A12, 0x15131F, 0x1F1A2E, 0x050508, 0x2A2340});
        TEMAS.put("toxic", new int[]{0x5BE35B, 0x2FB52F, 0x9CFF6E, 0x1F7A1F, 0x7CF07C});
        TEMAS.put("storm", new int[]{0xDDF6FF, 0x9FD8FF, 0x5FAFFF, 0xFFFFFF, 0x3C7CE0});
    }

    /** Luvas com cores proprias (nao usam a paleta) */
    public static boolean luvaTematica(String estilo) {
        return TEMAS.containsKey(estilo);
    }

    /** cubinhos da luva, gerados uma vez por estilo/lado/tipo de braco: {x0,y0,z0,x1,y1,z1,indiceCor} */
    private static final Map<String, float[][]> VOXELS = new HashMap<String, float[][]>();

    private static float[][] voxels(String estilo, boolean direito, boolean fino) {
        String chave = estilo + direito + fino;
        float[][] v = VOXELS.get(chave);
        if (v != null) return v;
        java.util.Random r = new java.util.Random(estilo.hashCode() * 31L + (direito ? 1 : 2));
        float largura = fino ? 3f : 4f;
        float x0 = direito ? (fino ? -2f : -3f) : -1f, x1 = x0 + largura;
        boolean grande = estilo.equals("void");
        float inf = grande ? 1.0f : 0.6f;
        float yTopo = grande ? 5.5f : 6.4f, yFim = 10f + inf;
        java.util.List<float[]> lista = new java.util.ArrayList<float[]>();
        // corpo da luva em fatias (cada fatia com um tom)
        int fatias = 4;
        for (int i = 0; i < fatias; i++) {
            float a = yTopo + (yFim - yTopo) * i / fatias, b = yTopo + (yFim - yTopo) * (i + 1) / fatias;
            lista.add(new float[]{x0 - inf, a, -2f - inf, x1 + inf, b, 2f + inf, r.nextInt(5)});
        }
        // cubinhos saindo da superficie (o visual "voxel")
        int n = grande ? 22 : 18;
        for (int i = 0; i < n; i++) {
            float tam = 0.7f + r.nextFloat() * (grande ? 1.1f : 0.8f);
            float y = yTopo + r.nextFloat() * (yFim - yTopo - tam);
            int lado = r.nextInt(4);
            float px, pz;
            if (lado == 0) { px = x0 - inf - tam * 0.5f; pz = -2f - inf + r.nextFloat() * (4f + 2 * inf - tam); }
            else if (lado == 1) { px = x1 + inf - tam * 0.5f; pz = -2f - inf + r.nextFloat() * (4f + 2 * inf - tam); }
            else if (lado == 2) { pz = -2f - inf - tam * 0.5f; px = x0 - inf + r.nextFloat() * (largura + 2 * inf - tam); }
            else { pz = 2f + inf - tam * 0.5f; px = x0 - inf + r.nextFloat() * (largura + 2 * inf - tam); }
            lista.add(new float[]{px, y, pz, px + tam, y + tam, pz + tam, r.nextInt(5)});
        }
        // punho
        lista.add(new float[]{x0 - inf - 0.25f, yTopo - 0.3f, -2f - inf - 0.25f, x1 + inf + 0.25f, yTopo + 0.9f, 2f + inf + 0.25f, 4});
        v = lista.toArray(new float[0][]);
        VOXELS.put(chave, v);
        return v;
    }

    private static void bracoVoxel(ModelRenderer arm, boolean direito, boolean fino, String estilo, String corId, float t) {
        int[] pal = TEMAS.get(estilo);
        if (pal == null) {
            int c = UmbraCosmetics.principal(corId, t);
            pal = new int[]{c, clarear(c, 0.25f), escurecer(c, 0.2f), clarear(c, 0.45f), escurecer(c, 0.35f)};
        }
        GlStateManager.pushMatrix();
        arm.postRender(0.0625f);
        float s = 0.0625f;
        semTextura(false);
        GlStateManager.depthMask(true);
        for (float[] c : voxels(estilo, direito, fino)) {
            caixa(c[0] * s, c[1] * s, c[2] * s, c[3] * s, c[4] * s, c[5] * s, pal[(int) c[6]], 1f);
        }

        // particulas de cada tema (cubinhos)
        float cx = direito ? (fino ? -0.5f : -1f) : (fino ? 0.5f : 1f);
        int seed = direito ? 0 : 7;
        if (estilo.equals("frost")) {
            // cubos de gelo flutuando em volta da mao
            for (int i = 0; i < 6; i++) {
                double ang = t * 0.05 + i * Math.PI / 3 + seed;
                float x = cx + (float) Math.cos(ang) * 4.6f, z = (float) Math.sin(ang) * 4.6f;
                float y = 8.5f + (float) Math.sin(t * 0.08 + i * 1.3) * 2.2f;
                float tam = 0.55f + 0.25f * (i % 3);
                caixa((x) * s, y * s, z * s, (x + tam) * s, (y + tam) * s, (z + tam) * s, pal[i % 5], 0.95f);
            }
        } else if (estilo.equals("blaze") || estilo.equals("void")) {
            // fogo / fumaca subindo
            boolean fogo = estilo.equals("blaze");
            if (fogo) GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GlStateManager.depthMask(false);
            int n = fogo ? 9 : 7;
            for (int i = 0; i < n; i++) {
                float fase = ((t * (fogo ? 0.045f : 0.025f)) + i / (float) n + seed * 0.13f) % 1f;
                float x = cx + (float) Math.sin(i * 2.4 + seed) * 3.2f, z = (float) Math.cos(i * 1.7 + seed) * 3.2f;
                float y = 9.5f - fase * (fogo ? 9f : 7f);
                float tam = (fogo ? 1.0f : 1.4f) * (1f - fase * 0.7f);
                int cor = fogo ? misturar(0xFFE04A, 0xE8300A, fase) : misturar(0x2A2340, 0x050508, fase);
                caixa(x * s, y * s, z * s, (x + tam) * s, (y + tam) * s, (z + tam) * s, cor, (1f - fase) * 0.9f);
            }
        } else if (estilo.equals("toxic")) {
            // gotas pingando
            GlStateManager.depthMask(false);
            for (int i = 0; i < 5; i++) {
                float fase = ((t * 0.03f) + i / 5f + seed * 0.21f) % 1f;
                float x = cx + (float) Math.sin(i * 2.1 + seed) * 2.2f, z = (float) Math.cos(i * 1.3 + seed) * 2.2f;
                float y = 10.5f + fase * 9f;
                float tam = 0.7f * (1f - fase * 0.5f);
                caixa(x * s, y * s, z * s, (x + tam) * s, (y + tam * 1.4f) * s, (z + tam) * s, pal[i % 5], (1f - fase) * 0.95f);
            }
        } else if (estilo.equals("storm")) {
            // faiscas piscando
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GlStateManager.depthMask(false);
            long tick = (long) (t * 0.5f);
            java.util.Random r = new java.util.Random(tick * 131 + seed);
            for (int i = 0; i < 7; i++) {
                float x = cx + (r.nextFloat() - 0.5f) * 9f, z = (r.nextFloat() - 0.5f) * 9f, y = 6f + r.nextFloat() * 7f;
                float tam = 0.35f + r.nextFloat() * 0.45f;
                caixa(x * s, y * s, z * s, (x + tam) * s, (y + tam) * s, (z + tam) * s, i % 2 == 0 ? 0xFFFFFF : 0x9FD8FF, 0.9f);
            }
        }
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    private static void braco(ModelRenderer arm, boolean direito, boolean fino, boolean boxe, int cor, int detalhe) {
        GlStateManager.pushMatrix();
        arm.postRender(0.0625f);
        float s = 0.0625f;
        float largura = fino ? 3f : 4f;
        float x0 = direito ? (fino ? -2f : -3f) : -1f;
        float x1 = x0 + largura;
        float inf = boxe ? 0.9f : 0.32f;
        float yTopo = boxe ? 5.6f : 6.9f, yFim = 10f + inf;

        // luva
        caixa((x0 - inf) * s, yTopo * s, (-2f - inf) * s, (x1 + inf) * s, yFim * s, (2f + inf) * s, cor);
        // punho (faixa de detalhe)
        float p = inf + 0.18f;
        caixa((x0 - p) * s, yTopo * s, (-2f - p) * s, (x1 + p) * s, (yTopo + 1.1f) * s, (2f + p) * s, detalhe);
        if (boxe) {
            // cordao na frente
            caixa((x0 + largura / 2 - 0.35f) * s, (yTopo + 1.1f) * s, (-2f - inf - 0.12f) * s,
                    (x0 + largura / 2 + 0.35f) * s, (yTopo + 3.2f) * s, (-2f - inf) * s, 0xFFFFFF);
        }
        GlStateManager.popMatrix();
    }

    /** caixa colorida com sombreado por face (sem luz do jogo) */
    private static void caixa(float x0, float y0, float z0, float x1, float y1, float z1, int cor) {
        caixa(x0, y0, z0, x1, y1, z1, cor, 1f);
    }

    private static void caixa(float x0, float y0, float z0, float x1, float y1, float z1, int cor, float a) {
        Tessellator tes = Tessellator.getInstance();
        WorldRenderer w = tes.getWorldRenderer();
        w.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        int topo = clarear(cor, 0.12f), lado = cor, lado2 = escurecer(cor, 0.18f), baixo = escurecer(cor, 0.35f);
        // y cresce para baixo: y0 = em cima, y1 = embaixo
        face(w, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, topo, a);
        face(w, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, baixo, a);
        face(w, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, lado, a);
        face(w, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, lado, a);
        face(w, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, lado2, a);
        face(w, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, lado2, a);
        tes.draw();
    }

    private static void face(WorldRenderer w, float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz, int cor, float a) {
        v(w, ax, ay, az, cor, a);
        v(w, bx, by, bz, cor, a);
        v(w, cx, cy, cz, cor, a);
        v(w, dx, dy, dz, cor, a);
    }

    // =====================================================================
    // MAOS (efeitos de chamas em volta da mao, estilo "flame hands")
    // =====================================================================

    /** cubinhos que abracam a mao: {x, y, z, tamanho, fase} em pixels do braco */
    private static final Map<String, float[][]> CASCA = new HashMap<String, float[][]>();

    private static float[][] casca(boolean direito, boolean fino) {
        String k = direito + "" + fino;
        float[][] c = CASCA.get(k);
        if (c != null) return c;
        java.util.Random r = new java.util.Random(direito ? 11 : 23);
        float x0 = direito ? (fino ? -2f : -3f) : -1f, x1 = x0 + (fino ? 3f : 4f);
        c = new float[26][];
        for (int i = 0; i < c.length; i++) {
            float y = 7.2f + r.nextFloat() * 3.6f;
            int lado = r.nextInt(5);
            float x, z;
            if (lado == 0) { x = x0 - 0.5f; z = -2.3f + r.nextFloat() * 4.6f; }
            else if (lado == 1) { x = x1 + 0.5f; z = -2.3f + r.nextFloat() * 4.6f; }
            else if (lado == 2) { z = -2.5f; x = x0 + r.nextFloat() * (x1 - x0); }
            else if (lado == 3) { z = 2.5f; x = x0 + r.nextFloat() * (x1 - x0); }
            else { y = 10.6f + r.nextFloat() * 0.4f; x = x0 + r.nextFloat() * (x1 - x0); z = -2f + r.nextFloat() * 4f; }
            c[i] = new float[]{x, y, z, 0.8f + r.nextFloat() * 0.7f, r.nextFloat() * 6.28f};
        }
        CASCA.put(k, c);
        return c;
    }

    private static void cubo(float cx, float cy, float cz, float tam, int cor, float a) {
        float s = 0.0625f, h = tam / 2f;
        caixa((cx - h) * s, (cy - h) * s, (cz - h) * s, (cx + h) * s, (cy + h) * s, (cz + h) * s, cor, a);
    }

    private static void maoEfeito(ModelRenderer arm, boolean direito, boolean fino, String estilo, String corId, float t) {
        int base, claro, escuro;
        if (estilo.equals("frost")) { base = 0x7FE8F2; claro = 0xE6FCFF; escuro = 0x2BA6C9; }
        else if (estilo.equals("void")) { base = 0x2A1A45; claro = 0x8A5CD6; escuro = 0x07050C; }
        else if (estilo.equals("toxic")) { base = 0x5BE35B; claro = 0xC8FF9E; escuro = 0x1F7A1F; }
        else if (estilo.equals("storm")) { base = 0x9FD8FF; claro = 0xFFFFFF; escuro = 0x3C7CE0; }
        else { base = UmbraCosmetics.principal(corId, t); claro = clarear(base, 0.55f); escuro = escurecer(base, 0.45f); }

        GlStateManager.pushMatrix();
        arm.postRender(0.0625f);
        semTextura(false);
        GlStateManager.depthMask(false);
        float cx = direito ? (fino ? -0.5f : -1f) : (fino ? 0.5f : 1f);

        // 1) "casca" de cubinhos piscando em volta da mao
        float[][] c = casca(direito, fino);
        for (int i = 0; i < c.length; i++) {
            float pisca = 0.75f + 0.35f * (float) Math.sin(t * 0.35f + c[i][4]);
            int cor = i % 3 == 0 ? claro : (i % 3 == 1 ? base : escuro);
            cubo(c[i][0], c[i][1], c[i][2], c[i][3] * pisca, cor, 0.85f);
        }

        // 2) movimento de cada tipo
        boolean sobe = estilo.equals("flame") || estilo.equals("void");
        if (sobe) GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, estilo.equals("void") ? GL11.GL_ONE_MINUS_SRC_ALPHA : GL11.GL_ONE);
        int n = 14;
        for (int i = 0; i < n; i++) {
            float fase = ((t * 0.04f) + i / (float) n + (direito ? 0 : 0.37f)) % 1f;
            float ang = i * 2.39f + (direito ? 0 : 1.1f);
            float raio = 1.8f + 1.4f * (float) Math.sin(i * 1.7f);
            float x = cx + (float) Math.cos(ang) * raio, z = (float) Math.sin(ang) * raio;
            float y, tam, a;
            int cor;
            if (sobe) {             // chamas / fumaca subindo (em direcao ao ombro)
                y = 10.5f - fase * 8f; tam = 1.3f * (1f - fase); a = 1f - fase;
                cor = misturar(claro, escuro, fase);
                x += (float) Math.sin(t * 0.2f + i) * 0.4f;
            } else if (estilo.equals("toxic")) {   // gotas caindo
                y = 11f + fase * 8f; tam = 0.8f * (1f - fase * 0.5f); a = 1f - fase; cor = i % 2 == 0 ? base : claro;
            } else if (estilo.equals("frost")) {   // flocos girando devagar
                float g = t * 0.03f + i * 0.45f;
                x = cx + (float) Math.cos(g) * 4f; z = (float) Math.sin(g) * 4f;
                y = 6.5f + 5f * (float) Math.sin(i * 1.3f + t * 0.02f) * 0.5f + 2.5f;
                tam = 0.5f; a = 0.9f; cor = i % 2 == 0 ? claro : base;
            } else {                                // storm: faiscas
                java.util.Random r = new java.util.Random((long) (t * 0.6f) * 97 + i + (direito ? 0 : 500));
                if (r.nextFloat() > 0.55f) continue;
                x = cx + (r.nextFloat() - 0.5f) * 8f; z = (r.nextFloat() - 0.5f) * 8f; y = 6f + r.nextFloat() * 7f;
                tam = 0.4f + r.nextFloat() * 0.4f; a = 1f; cor = r.nextBoolean() ? claro : base;
            }
            cubo(x, y, z, tam, cor, a);
        }
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    // =====================================================================
    // CHAPEUS (espaco da cabeca: x -4..4, y -8..0 (negativo = para cima), frente em z = -4)
    // =====================================================================

    private void chapeu(String valor, float t) {
        String estilo = UmbraCosmetics.estilo(valor), corId = UmbraCosmetics.corDe(valor);
        int cor = UmbraCosmetics.principal(corId, t), det = UmbraCosmetics.detalhe(corId, t);
        GlStateManager.pushMatrix();
        render.getMainModel().bipedHead.postRender(0.0625f);
        semTextura(false);
        GlStateManager.depthMask(true);
        float s = 0.0625f;

        if (estilo.equals("crown")) {
            int ouro = 0xFFC83D, ouroE = 0xC8901A;
            float y0 = -9.6f, y1 = -8f, e = 4.3f, g = 0.7f;
            caixa(-e * s, y0 * s, -e * s, e * s, y1 * s, (-e + g) * s, ouro);
            caixa(-e * s, y0 * s, (e - g) * s, e * s, y1 * s, e * s, ouro);
            caixa(-e * s, y0 * s, -e * s, (-e + g) * s, y1 * s, e * s, ouroE);
            caixa((e - g) * s, y0 * s, -e * s, e * s, y1 * s, e * s, ouroE);
            float[][] pontas = {{-e, -e}, {0, -e}, {e, -e}, {-e, 0}, {e, 0}, {-e, e}, {0, e}, {e, e}};
            for (float[] pt : pontas) cubo(pt[0] * 0.92f, y0 - 0.7f, pt[1] * 0.92f, 1.1f, ouro, 1f);
            // joias na cor escolhida, brilhando
            float[][] joias = {{0, -e - 0.05f}, {-e - 0.05f, 0}, {e + 0.05f, 0}, {0, e + 0.05f}};
            for (float[] j : joias) cubo(j[0], -8.8f, j[1], 1.0f, cor, 1f);
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GlStateManager.depthMask(false);
            float br = 0.4f + 0.3f * (float) Math.sin(t * 0.15f);
            for (float[] j : joias) cubo(j[0], -8.8f, j[1], 1.6f, cor, br);
        } else if (estilo.equals("halo")) {
            semTextura(true);
            GlStateManager.depthMask(false);
            float y = (-11f + 0.4f * (float) Math.sin(t * 0.08f)) * s;
            float br = 0.75f + 0.25f * (float) Math.sin(t * 0.12f);
            anel(y, 0.17, 0.215, cor, 0.2f, br, 40);
            anel(y, 0.215, 0.26, cor, br, 0.2f, 40);
            anel(y, 0.13, 0.17, cor, 0f, 0.35f * br, 40);
            anel(y, 0.26, 0.31, cor, 0.35f * br, 0f, 40);
        } else if (estilo.equals("horns")) {
            for (int lado = -1; lado <= 1; lado += 2) {
                for (int i = 0; i < 6; i++) {
                    float f = i / 5f;
                    float x = lado * (2.6f + i * 0.55f), y = -8.2f - i * 1.05f + i * i * 0.06f, z = -0.5f + i * 0.35f;
                    float tam = 1.9f - i * 0.25f;
                    cubo(x, y, z, tam, misturar(det, cor, f), 1f);
                }
            }
        } else if (estilo.equals("tophat")) {
            int preto = 0x18181E, preto2 = 0x24242C;
            caixa(-5.2f * s, -8.7f * s, -5.2f * s, 5.2f * s, -8f * s, 5.2f * s, preto2);
            caixa(-3.6f * s, -15f * s, -3.6f * s, 3.6f * s, -8.7f * s, 3.6f * s, preto);
            caixa(-3.7f * s, -10.2f * s, -3.7f * s, 3.7f * s, -8.7f * s, 3.7f * s, cor);
        } else if (estilo.equals("wizard")) {
            caixa(-6f * s, -8.6f * s, -6f * s, 6f * s, -8f * s, 6f * s, det);
            for (int i = 0; i < 8; i++) {
                float tam = 8.4f - i * 1.05f, cxx = i * i * 0.07f;
                float y0 = -8.6f - (i + 1) * 1.25f, y1 = -8.6f - i * 1.25f;
                caixa((cxx - tam / 2) * s, y0 * s, (-tam / 2) * s, (cxx + tam / 2) * s, y1 * s, (tam / 2) * s,
                        i % 3 == 1 ? escurecer(cor, 0.12f) : cor);
            }
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GlStateManager.depthMask(false);
            float[][] est = {{-2.5f, -10.5f, -3.6f}, {1.8f, -12.5f, -2.6f}, {-1f, -14.5f, -1.9f}, {2.8f, -10f, 2f}};
            for (int i = 0; i < est.length; i++) {
                float br = 0.5f + 0.5f * (float) Math.sin(t * 0.2f + i * 1.9f);
                cubo(est[i][0], est[i][1], est[i][2], 0.7f, 0xFFF3B0, br);
            }
        } else if (estilo.equals("ears")) {
            for (int lado = -1; lado <= 1; lado += 2) {
                float mexe = (float) Math.sin(t * 0.1f + lado) * 0.25f;
                cubo(lado * 2.6f, -8.8f, 0f, 3.0f, cor, 1f);
                cubo(lado * 2.6f + mexe, -10.4f, 0f, 2.0f, cor, 1f);
                cubo(lado * 2.6f + mexe * 1.5f, -11.6f, 0f, 1.0f, cor, 1f);
                cubo(lado * 2.6f, -9.3f, -1.05f, 1.4f, 0xFF9BC8, 1f);
            }
        }
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    // =====================================================================
    // ACESSORIOS
    // =====================================================================

    private void acessorio(String valor, float t) {
        String estilo = UmbraCosmetics.estilo(valor), corId = UmbraCosmetics.corDe(valor);
        int cor = UmbraCosmetics.principal(corId, t), det = UmbraCosmetics.detalhe(corId, t);
        ModelPlayer m = render.getMainModel();
        float s = 0.0625f;
        GlStateManager.pushMatrix();
        boolean naCabeca = estilo.equals("earmuffs") || estilo.equals("shades") || estilo.equals("bandana");
        if (naCabeca) m.bipedHead.postRender(0.0625f);
        else m.bipedBody.postRender(0.0625f);
        semTextura(false);
        GlStateManager.depthMask(true);

        if (estilo.equals("earmuffs")) {
            caixa(-4.7f * s, -9f * s, -0.6f * s, 4.7f * s, -8.3f * s, 0.6f * s, det);
            for (int lado = -1; lado <= 1; lado += 2) {
                float xa = lado < 0 ? -4.9f : 4.3f;
                caixa(xa * s, -8.6f * s, -0.6f * s, (xa + 0.6f) * s, -5.8f * s, 0.6f * s, det);
                float x0 = lado < 0 ? -6.2f : 4.2f;
                caixa(x0 * s, -6.4f * s, -2.2f * s, (x0 + 2f) * s, -1.8f * s, 2.2f * s, cor);
                // pelinhos
                for (int i = 0; i < 6; i++) {
                    float y = -6.2f + (i % 3) * 1.6f, z = -1.8f + (i / 3) * 3.4f;
                    cubo(lado < 0 ? -6.3f : 6.3f, y, z, 0.8f, clarear(cor, 0.25f), 1f);
                }
            }
        } else if (estilo.equals("shades")) {
            int lente = 0x111116;
            caixa(-3.8f * s, -5.2f * s, -4.7f * s, -0.4f * s, -3.2f * s, -4.2f * s, lente);
            caixa(0.4f * s, -5.2f * s, -4.7f * s, 3.8f * s, -3.2f * s, -4.2f * s, lente);
            caixa(-0.4f * s, -4.9f * s, -4.6f * s, 0.4f * s, -4.4f * s, -4.2f * s, cor);
            caixa(-4.4f * s, -5.2f * s, -4.6f * s, -3.8f * s, -4.6f * s, 0f, cor);
            caixa(3.8f * s, -5.2f * s, -4.6f * s, 4.4f * s, -4.6f * s, 0f, cor);
            caixa(-3.8f * s, -5.4f * s, -4.75f * s, 3.8f * s, -5.1f * s, -4.2f * s, cor);
            // brilho passando nas lentes
            float f = (t * 0.02f) % 1f;
            if (f < 0.35f) {
                GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
                float x = -3.5f + f / 0.35f * 7f;
                caixa((x - 0.25f) * s, -5.1f * s, -4.8f * s, (x + 0.25f) * s, -3.3f * s, -4.72f * s, 0xFFFFFF, 0.5f);
            }
        } else if (estilo.equals("bandana")) {
            // faixa na testa, em volta da cabeca, com o no atras
            float e = 4.3f;
            caixa(-e * s, -7.9f * s, -e * s, e * s, -6.1f * s, e * s, cor);
            for (int i = 0; i < 4; i++) cubo(-3f + i * 2f, -7f, -e - 0.04f, 0.55f, 0xFFFFFF, 1f);
            for (int i = 0; i < 3; i++) cubo(-e - 0.04f, -7f, -2.5f + i * 2.5f, 0.55f, 0xFFFFFF, 1f);
            for (int i = 0; i < 3; i++) cubo(e + 0.04f, -7f, -2.5f + i * 2.5f, 0.55f, 0xFFFFFF, 1f);
            float bal = (float) Math.sin(t * 0.15f) * 0.35f;
            caixa(-0.9f * s, -7.8f * s, e * s, 0.9f * s, -6.2f * s, (e + 0.7f) * s, det);
            caixa((-1.4f + bal) * s, -6.4f * s, (e + 0.3f) * s, (-0.3f + bal) * s, -3.4f * s, (e + 0.8f) * s, cor);
            caixa((0.4f - bal) * s, -6.4f * s, (e + 0.3f) * s, (1.5f - bal) * s, -3.9f * s, (e + 0.8f) * s, cor);
        } else if (estilo.equals("scarf")) {
            caixa(-4.6f * s, -0.4f * s, -2.6f * s, 4.6f * s, 1.8f * s, 2.6f * s, cor);
            for (int i = 0; i < 5; i++) {
                float bal = (float) Math.sin(t * 0.12f + i * 0.6f) * 0.25f * i;
                caixa((-3.4f + bal) * s, (1.8f + i * 1.2f) * s, -3.1f * s, (-1.4f + bal) * s, (3f + i * 1.2f) * s, -2.6f * s,
                        i % 2 == 0 ? cor : det);
            }
        } else if (estilo.equals("backpack")) {
            caixa(-3.6f * s, 1f * s, 2f * s, 3.6f * s, 9.5f * s, 5.2f * s, cor);
            caixa(-2.6f * s, 5.4f * s, 5.2f * s, 2.6f * s, 8.6f * s, 5.9f * s, det);
            caixa(-0.5f * s, 5f * s, 5.9f * s, 0.5f * s, 5.6f * s, 6.1f * s, 0xD8D8D8);
            caixa(-3.8f * s, 0.6f * s, 1.6f * s, 3.8f * s, 1.6f * s, 5.4f * s, det);
            for (int lado = -1; lado <= 1; lado += 2) {
                float x0 = lado < 0 ? -3f : 1.8f;
                caixa(x0 * s, -0.2f * s, -2.35f * s, (x0 + 1.2f) * s, 8f * s, -2.05f * s, det);
                caixa(x0 * s, -0.4f * s, -2.35f * s, (x0 + 1.2f) * s, 0.3f * s, 2.2f * s, det);
            }
        }
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    // =====================================================================
    // AURAS NOVAS
    // =====================================================================

    /** "Small Particles": cubinhos flutuando em volta do corpo */
    private static void particulas(String corId, float t) {
        int cor = UmbraCosmetics.principal(corId, t);
        semTextura(true);
        GlStateManager.depthMask(false);
        for (int i = 0; i < 30; i++) {
            float fase = ((t * 0.006f) + i * 0.618f) % 1f;
            double ang = i * 2.399 + t * 0.004 * (i % 2 == 0 ? 1 : -1);
            double raio = 0.45 + 0.4 * ((i * 37) % 10) / 10.0;
            double x = Math.cos(ang) * raio, z = Math.sin(ang) * raio;
            double y = PES + 0.1 - fase * 2.3;
            float a = (float) Math.sin(Math.PI * fase) * 0.9f;
            float tam = 0.035f + 0.02f * (i % 3);
            int c = i % 4 == 0 ? clarear(cor, 0.5f) : cor;
            caixa((float) (x - tam), (float) (y - tam), (float) (z - tam), (float) (x + tam), (float) (y + tam), (float) (z + tam), c, a);
        }
    }

    /** "Spiral": duas fitas de luz subindo em espiral */
    private static void espiral(String corId, float t) {
        int cor = UmbraCosmetics.principal(corId, t);
        semTextura(true);
        GlStateManager.depthMask(false);
        for (int fita = 0; fita < 2; fita++) {
            for (int i = 0; i < 46; i++) {
                float f = i / 45f;
                double y = PES - f * 2.1;
                double ang = f * 9.5 + t * 0.09 + fita * Math.PI;
                double raio = 0.62 - f * 0.12;
                float a = (float) Math.sin(Math.PI * f) * 0.85f;
                cristal(Math.cos(ang) * raio, y, Math.sin(ang) * raio, 0.035 + 0.02 * Math.sin(f * 12 + t * 0.2),
                        fita == 0 ? cor : clarear(cor, 0.45f), a);
            }
        }
    }

    // =====================================================================
    // PETS NOVOS
    // =====================================================================

    /** Fenix: passaro de fogo voando em volta, com asas batendo e rastro de chamas */
    private static void fenix(String corId, float t) {
        int cor = "umbra".equals(corId) ? 0xFF7A10 : UmbraCosmetics.principal(corId, t);
        int claro = clarear(cor, 0.5f), escuro = escurecer(cor, 0.35f);
        double fase = t * 2.2, rad = Math.toRadians(fase), raio = 1.3;
        double x = Math.cos(rad) * raio, z = Math.sin(rad) * raio, y = -0.35 + 0.15 * Math.sin(t * 0.1);

        // rastro
        semTextura(true);
        GlStateManager.depthMask(false);
        for (int r = 1; r < 14; r++) {
            double f2 = Math.toRadians((t - r * 0.9) * 2.2);
            double yy = -0.35 + 0.15 * Math.sin((t - r * 0.9) * 0.1);
            float a = 0.7f * (1f - r / 14f);
            cristal(Math.cos(f2) * raio, yy + 0.02 * r, Math.sin(f2) * raio, 0.06 * (1f - r / 16f), misturar(claro, escuro, r / 14f), a);
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate((float) (180.0 - fase), 0f, 1f, 0f);
        semTextura(false);
        GlStateManager.depthMask(true);
        float s = 0.03f;
        caixa(-1.5f * s, -1.5f * s, -3f * s, 1.5f * s, 1.5f * s, 3f * s, cor);          // corpo
        caixa(-1.1f * s, -3f * s, -5.2f * s, 1.1f * s, -0.6f * s, -2.8f * s, claro);   // cabeca
        caixa(-0.4f * s, -2f * s, -6.4f * s, 0.4f * s, -1.4f * s, -5.2f * s, 0xFFD34A); // bico
        caixa(-1f * s, -0.5f * s, 3f * s, 1f * s, 0.5f * s, 7f * s, escuro);            // cauda
        float bate = (float) Math.sin(t * 0.45f) * 40f;
        for (int lado = -1; lado <= 1; lado += 2) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(lado, 1f, 1f);
            GlStateManager.translate(1.5f * s, -1f * s, 0f);
            GlStateManager.rotate(bate, 0f, 0f, 1f);
            caixa(0f, -0.3f * s, -2f * s, 6f * s, 0.3f * s, 2f * s, cor);
            caixa(6f * s, -0.25f * s, -1.5f * s, 10f * s, 0.25f * s, 1.5f * s, claro);
            GlStateManager.popMatrix();
        }
        semTextura(true);
        GlStateManager.depthMask(false);
        caixa(-2.2f * s, -2.2f * s, -4f * s, 2.2f * s, 2.2f * s, 4f * s, claro, 0.25f); // brilho
        GlStateManager.popMatrix();
    }

    /** Wisps: tres espiritos de luz flutuando perto da cabeca */
    private static void wisps(String corId, float t) {
        int cor = UmbraCosmetics.principal(corId, t);
        semTextura(true);
        GlStateManager.depthMask(false);
        for (int i = 0; i < 3; i++) {
            for (int r = 0; r < 10; r++) {
                float tt = t - r * 0.8f;
                double ang = tt * 0.05 + i * 2.094;
                double x = Math.cos(ang) * 0.85, z = Math.sin(ang) * 0.85;
                double y = -0.55 + 0.25 * Math.sin(tt * 0.07 + i * 1.7);
                if (r == 0) {
                    cristal(x, y, z, 0.13, cor, 0.25f);
                    cristal(x, y, z, 0.07, clarear(cor, 0.5f), 0.9f);
                    cristal(x, y, z, 0.035, 0xFFFFFF, 1f);
                } else {
                    float a = 0.55f * (1f - r / 10f);
                    cristal(x, y, z, 0.045 * (1f - r / 12f), cor, a);
                }
            }
        }
    }
}
