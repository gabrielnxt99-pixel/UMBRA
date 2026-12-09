package com.github.gabrielnxt99pixel.umbra.cosmetics;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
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
        DESENHADAS.put("galaxy", new AsaDesenhada("galaxy", 0.95f, 0.87f, true));
        DESENHADAS.put("crystal", new AsaDesenhada("crystal", 0.85f, 0.81f, true));
        DESENHADAS.put("prism", new AsaDesenhada("prism", 0.82f, 0.82f, false));
        DESENHADAS.put("chains", new AsaDesenhada("chains", 1.4f, 0.52f, false));
        DESENHADAS.put("seraph", new AsaDesenhada("seraph", 1.05f, 0.55f, false));
    }

    public static AsaDesenhada asaDesenhada(String estilo) {
        return DESENHADAS.get(estilo);
    }

    private static boolean carregar(AsaDesenhada a) {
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
        if (aura.isEmpty() && asas.isEmpty() && pet.isEmpty() && luvas.isEmpty()) return;

        float t = ageInTicks;
        GlStateManager.pushMatrix();
        try {
            if (!luvas.isEmpty()) luvas(p, luvas, t);
            if (!asas.isEmpty()) asas(p, asas, t);
            if (!pet.isEmpty()) dragoes(p, pet, t, partialTicks);
            if (!aura.isEmpty()) aura(aura, t);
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

    private static void asas(AbstractClientPlayer p, String valor, float t) {
        String estilo = UmbraCosmetics.estilo(valor), corId = UmbraCosmetics.corDe(valor);
        int cor = UmbraCosmetics.principal(corId, t), escura = UmbraCosmetics.detalhe(corId, t);
        semTextura(false);
        GlStateManager.depthMask(true);

        boolean voando = p.capabilities.isFlying || !p.onGround;
        float vel = voando ? 0.32f : (p.isSprinting() ? 0.22f : 0.11f);
        float bater = (float) Math.sin(t * vel);
        float abrir = voando ? 0f : 18f;

        GlStateManager.pushMatrix();
        GlStateManager.translate(0f, p.isSneaking() ? 0.33f : 0.12f, p.isSneaking() ? 0.3f : 0.15f);
        if (p.isSneaking()) GlStateManager.rotate(28f, 1f, 0f, 0f);
        for (int lado = -1; lado <= 1; lado += 2) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(lado, 1f, 1f);
            GlStateManager.translate(0.06f, 0f, 0f);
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

        braco(m.bipedRightArm, true, fino, boxe, cor, detalhe);
        braco(m.bipedLeftArm, false, fino, boxe, cor, detalhe);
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
        Tessellator tes = Tessellator.getInstance();
        WorldRenderer w = tes.getWorldRenderer();
        w.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        int topo = clarear(cor, 0.12f), lado = cor, lado2 = escurecer(cor, 0.18f), baixo = escurecer(cor, 0.35f);
        // y cresce para baixo: y0 = em cima, y1 = embaixo
        face(w, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, topo);
        face(w, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, baixo);
        face(w, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, lado);
        face(w, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, lado);
        face(w, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, lado2);
        face(w, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, lado2);
        tes.draw();
    }

    private static void face(WorldRenderer w, float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz, int cor) {
        v(w, ax, ay, az, cor, 1f);
        v(w, bx, by, bz, cor, 1f);
        v(w, cx, cy, cz, cor, 1f);
        v(w, dx, dy, dz, cor, 1f);
    }
}
