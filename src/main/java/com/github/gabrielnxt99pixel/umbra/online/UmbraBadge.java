package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Selo dourado do UMBRA (U com a lua) ao lado do nick de quem esta com o client aberto:
 * no TAB e na nametag em cima da cabeca.
 */
public final class UmbraBadge {

    public static final ResourceLocation TEX = new ResourceLocation("umbra", "textures/umbra_badge.png");
    /** codigo de cor invalido: o Minecraft nao desenha e nao conta largura. Marca onde vai o selo no texto do TAB. */
    public static final String MARCA = "§z";
    /** espaco reservado para o selo (3 espacos = 12 px: 8 do selo + 4 de folga) */
    public static final String ESPACO = "   ";
    /** espaco no fim do nome no TAB para o ping em numero caber (com uma marca invisivel no fim) */
    public static final String PING_ESPACO = "    \u00a7w";
    /** marcas invisiveis em volta do nick (codigos de cor que nao existem: o Minecraft ignora) */
    public static final String NICK_INI = "\u00a7y", NICK_FIM = "\u00a7x";

    private UmbraBadge() {}

    /** true se esse nick esta com o UMBRA aberto agora (voce sempre conta) */
    public static boolean tem(String nome) {
        if (nome == null || nome.isEmpty()) return false;
        try {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.getSession() != null && nome.equalsIgnoreCase(mc.getSession().getUsername())) return true;
        } catch (Throwable ignored) {
        }
        return UmbraOnline.temUmbra(nome);
    }

    /** desenha o selo (quadrado de lado s) com a transparencia alfa (0..1) */
    public static void desenhar(float x, float y, float s, float alfa) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEX);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1f, 1f, 1f, alfa);
        Tessellator t = Tessellator.getInstance();
        WorldRenderer w = t.getWorldRenderer();
        w.begin(7, DefaultVertexFormats.POSITION_TEX);
        w.pos(x, y + s, 0).tex(0, 1).endVertex();
        w.pos(x + s, y + s, 0).tex(1, 1).endVertex();
        w.pos(x + s, y, 0).tex(1, 0).endVertex();
        w.pos(x, y, 0).tex(0, 0).endVertex();
        t.draw();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }
}
