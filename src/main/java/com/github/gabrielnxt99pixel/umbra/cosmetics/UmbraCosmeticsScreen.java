package com.github.gabrielnxt99pixel.umbra.cosmetics;

import com.github.gabrielnxt99pixel.umbra.online.UmbraCapes;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * UMBRA Locker: categorias na esquerda, itens em cartoes com previa no meio,
 * seu personagem (girando, arraste para girar) na direita com cores e opcoes.
 */
public class UmbraCosmeticsScreen extends GuiScreen {

    // cores do tema UMBRA
    private static final int FUNDO = 0xF20C0814, LATERAL = 0xFF120C1E, CARTAO = 0xFF1A1229, CARTAO_EM = 0xFF241838,
            EQUIP = 0xFF1E3B22, EQUIP_BARRA = 0xFF2FAE4E, ROXO = 0xFF8A5CD6, ROXO_ESC = 0xFF3A2766, TEXTO = 0xFFEDE7F6,
            CINZA = 0xFF9A90AE, ESCURO = 0xFF6F6585;

    private static final String CAPES = "capes";
    private static final String[] ABAS = {CAPES, UmbraCosmetics.WINGS, UmbraCosmetics.HAT, UmbraCosmetics.ACC,
            UmbraCosmetics.AURA, UmbraCosmetics.GLOVES, UmbraCosmetics.PET};
    private static final Map<String, String> NOMES = new HashMap<String, String>();
    private static final Map<String, String> ICONES = new HashMap<String, String>();
    static {
        NOMES.put(CAPES, "Capes"); ICONES.put(CAPES, "⚑");
        NOMES.put(UmbraCosmetics.WINGS, "Wings"); ICONES.put(UmbraCosmetics.WINGS, "❦");
        NOMES.put(UmbraCosmetics.HAT, "Hats"); ICONES.put(UmbraCosmetics.HAT, "♛");
        NOMES.put(UmbraCosmetics.ACC, "Accessories"); ICONES.put(UmbraCosmetics.ACC, "✦");
        NOMES.put(UmbraCosmetics.AURA, "Auras"); ICONES.put(UmbraCosmetics.AURA, "✵");
        NOMES.put(UmbraCosmetics.GLOVES, "Hands"); ICONES.put(UmbraCosmetics.GLOVES, "✋");
        NOMES.put(UmbraCosmetics.PET, "Pets"); ICONES.put(UmbraCosmetics.PET, "❈");
    }

    private final GuiScreen anterior;
    private static int abaAtual = 1;
    private float scroll = 0, scrollMax = 0;
    private float giro = 210f;
    private boolean girandoMouse = false, arrastandoBarra = false;
    private int ultimoMx;
    private int px, py, pw, ph, sideW, gridX, gridW, prevX, prevW, topo;
    private int barX, barY, barW;
    private boolean barraVisivel;
    private final List<Area> areas = new ArrayList<Area>();

    private static final class Area {
        final int x, y, w, h;
        final Runnable acao;
        Area(int x, int y, int w, int h, Runnable acao) { this.x = x; this.y = y; this.w = w; this.h = h; this.acao = acao; }
        boolean em(int mx, int my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    public UmbraCosmeticsScreen(GuiScreen anterior) {
        this.anterior = anterior;
    }

    @Override
    public void initGui() {
        pw = Math.min(width - 12, 520);
        ph = Math.min(height - 12, 300);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        sideW = 92;
        prevW = Math.max(120, pw / 4);
        gridX = px + sideW + 8;
        gridW = pw - sideW - prevW - 22;
        prevX = gridX + gridW + 8;
        topo = py + 26;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void onGuiClosed() {
        UmbraCosmetics.previa = null;
    }

    // ==================================================================
    @Override
    public void drawScreen(int mx, int my, float pt) {
        areas.clear();
        drawRect(0, 0, width, height, 0x88000000);
        drawRect(px - 1, py - 1, px + pw + 1, py + ph + 1, 0xFF2E2147);
        drawRect(px, py, px + pw, py + ph, FUNDO);

        // cabecalho
        fontRendererObj.drawStringWithShadow(EnumChatFormatting.BOLD + "UMBRA", px + 10, py + 9, 0xFFFFFF);
        fontRendererObj.drawString("Locker", px + 14 + fontRendererObj.getStringWidth(EnumChatFormatting.BOLD + "UMBRA"), py + 9, CINZA);
        botaoTexto(px + pw - 16, py + 6, "✕", mx, my, new Runnable() { public void run() { mc.displayGuiScreen(anterior); } });

        lateral(mx, my);
        String hover = grade(mx, my);
        previa(mx, my, hover);
        super.drawScreen(mx, my, pt);
    }

    private void botaoTexto(int x, int y, String s, int mx, int my, Runnable r) {
        boolean em = mx >= x && mx < x + 12 && my >= y && my < y + 12;
        fontRendererObj.drawString(s, x + 2, y + 2, em ? 0xFFFFFF : CINZA);
        areas.add(new Area(x, y, 12, 12, r));
    }

    // ---------------- lateral: categorias ----------------
    private void lateral(int mx, int my) {
        int x = px + 6, y = topo;
        drawRect(x, y, x + sideW - 2, py + ph - 6, LATERAL);
        fontRendererObj.drawString("COSMETICS", x + 6, y + 5, ESCURO);
        y += 16;
        for (int i = 0; i < ABAS.length; i++) {
            final int idx = i;
            String cat = ABAS[i];
            boolean sel = abaAtual == i, em = mx >= x && mx < x + sideW - 2 && my >= y && my < y + 16;
            if (sel) drawRect(x + 2, y, x + sideW - 4, y + 16, 0xFF2A1D45);
            else if (em) drawRect(x + 2, y, x + sideW - 4, y + 16, 0xFF1E152F);
            if (sel) drawRect(x + 2, y, x + 4, y + 16, ROXO);
            fontRendererObj.drawString(ICONES.get(cat), x + 8, y + 4, sel ? 0xFFFFFF : CINZA);
            fontRendererObj.drawString(NOMES.get(cat) + " " + EnumChatFormatting.DARK_GRAY + "(" + total(cat) + ")", x + 20, y + 4, sel ? 0xFFFFFF : TEXTO);
            if (equipado(cat)) drawRect(x + sideW - 12, y + 6, x + sideW - 8, y + 10, EQUIP_BARRA);
            areas.add(new Area(x, y, sideW - 2, 16, new Runnable() { public void run() { abaAtual = idx; scroll = 0; } }));
            y += 17;
        }
        // rodape da lateral
        int yb = py + ph - 46;
        boolean outros = UmbraCosmetics.mostrandoOutros();
        botaoLateral(x + 3, yb, sideW - 8, "Others: " + (outros ? EnumChatFormatting.GREEN + "ON" : EnumChatFormatting.RED + "OFF"),
                0xFF241838, mx, my, new Runnable() { public void run() { UmbraCosmetics.alternarOutros(); } });
        botaoLateral(x + 3, yb + 19, sideW - 8, "Remove all", 0xFF5A1622, mx, my, new Runnable() {
            public void run() { UmbraCosmetics.removerTodos(); UmbraCapes.selecionar(""); }
        });
    }

    private void botaoLateral(int x, int y, int w, String s, int cor, int mx, int my, Runnable r) {
        boolean em = mx >= x && mx < x + w && my >= y && my < y + 15;
        drawRect(x, y, x + w, y + 15, em ? clarear(cor) : cor);
        fontRendererObj.drawStringWithShadow(s, x + (w - fontRendererObj.getStringWidth(s)) / 2, y + 4, 0xFFFFFF);
        areas.add(new Area(x, y, w, 15, r));
    }

    private static int clarear(int c) {
        int r = Math.min(255, ((c >> 16) & 255) + 25), g = Math.min(255, ((c >> 8) & 255) + 25), b = Math.min(255, (c & 255) + 25);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private int total(String cat) {
        if (cat.equals(CAPES)) return UmbraCapes.lista().size();
        return UmbraCosmetics.ESTILOS.get(cat).length;
    }

    private boolean equipado(String cat) {
        if (cat.equals(CAPES)) {
            String s = UmbraCapes.selecionada();
            return s != null && !s.isEmpty();
        }
        return !UmbraCosmetics.meu(cat).isEmpty();
    }

    // ---------------- grade de cartoes ----------------
    private String grade(int mx, int my) {
        final String cat = ABAS[abaAtual];
        int y0 = topo, x0 = gridX;
        fontRendererObj.drawStringWithShadow(NOMES.get(cat), x0, y0 + 4, 0xFFFFFF);
        fontRendererObj.drawString(total(cat) + " items", x0 + fontRendererObj.getStringWidth(NOMES.get(cat)) + 6, y0 + 4, ESCURO);
        int gy = y0 + 18, gh = py + ph - 6 - gy;

        // lista de itens desta categoria: {id, nome}
        List<String[]> itens = new ArrayList<String[]>();
        if (cat.equals(CAPES)) itens.addAll(UmbraCapes.lista());
        else for (String[] e : UmbraCosmetics.ESTILOS.get(cat)) itens.add(e);

        int cw = 66, ch = 82, gap = 6;
        int cols = Math.max(1, (gridW + gap) / (cw + gap));
        cw = (gridW - gap * (cols - 1)) / cols;
        int linhas = (itens.size() + cols - 1) / cols;
        scrollMax = Math.max(0, linhas * (ch + gap) - gap - gh);
        scroll = Math.max(0, Math.min(scroll, scrollMax));

        String hover = null;
        tesoura(gridX, gy, gridW, gh);
        for (int i = 0; i < itens.size(); i++) {
            final String[] it = itens.get(i);
            int x = x0 + (i % cols) * (cw + gap), y = gy + (i / cols) * (ch + gap) - (int) scroll;
            if (y + ch < gy || y > gy + gh) continue;
            final boolean eq = cat.equals(CAPES) ? it[0].equals(UmbraCapes.selecionada())
                    : UmbraCosmetics.estilo(UmbraCosmetics.meu(cat)).equals(it[0]);
            boolean em = mx >= x && mx < x + cw && my >= y && my < y + ch && my >= gy && my < gy + gh;
            if (em) hover = it[0];
            drawRect(x, y, x + cw, y + ch, eq ? EQUIP : (em ? CARTAO_EM : CARTAO));
            if (em) contorno(x, y, cw, ch, ROXO);

            // previa do item
            if (cat.equals(CAPES)) desenharCapa(it[0], x + cw / 2, y + 8);
            else miniatura(cat, it[0], x + cw / 2, y + ch - 30, em);

            // nome + equipado
            String nome = fontRendererObj.trimStringToWidth(it[1], cw - 6);
            if (eq) {
                drawRect(x, y + ch - 24, x + cw, y + ch - 13, EQUIP_BARRA);
                String s = "✔ Equipped";
                fontRendererObj.drawString(s, x + (cw - fontRendererObj.getStringWidth(s)) / 2, y + ch - 22, 0xFFFFFF);
            }
            fontRendererObj.drawString(nome, x + (cw - fontRendererObj.getStringWidth(nome)) / 2, y + ch - 10, TEXTO);
            if (my >= gy && my < gy + gh) {
                areas.add(new Area(x, Math.max(y, gy), cw, Math.min(y + ch, gy + gh) - Math.max(y, gy), new Runnable() {
                    public void run() { equipar(cat, it[0], eq); }
                }));
            }
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        if (scrollMax > 0) {
            int bh = Math.max(20, (int) (gh * gh / (gh + scrollMax)));
            int by = gy + (int) ((gh - bh) * (scroll / scrollMax));
            drawRect(gridX + gridW + 2, by, gridX + gridW + 4, by + bh, ROXO_ESC);
        }
        return hover;
    }

    private void equipar(String cat, String id, boolean jaEquipado) {
        if (cat.equals(CAPES)) {
            UmbraCapes.selecionar(jaEquipado ? "" : id);
        } else {
            UmbraCosmetics.escolherEstilo(cat, jaEquipado ? "" : id);
        }
    }

    private void contorno(int x, int y, int w, int h, int cor) {
        drawRect(x, y, x + w, y + 1, cor);
        drawRect(x, y + h - 1, x + w, y + h, cor);
        drawRect(x, y, x + 1, y + h, cor);
        drawRect(x + w - 1, y, x + w, y + h, cor);
    }

    private void tesoura(int x, int y, int w, int h) {
        ScaledResolution sr = new ScaledResolution(mc);
        int f = sr.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x * f, (height - y - h) * f, w * f, h * f);
    }

    /** capa: desenha a frente da textura */
    private void desenharCapa(String id, int cx, int y) {
        ResourceLocation tex = UmbraCapes.textura(id);
        if (tex == null) return;
        int w = 26, h = 42;
        GlStateManager.enableTexture2D();
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(tex);
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        float u0 = 1 / 64f, u1 = 11 / 64f, v0 = 1 / 32f, v1 = 17 / 32f;
        int x = cx - w / 2;
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        wr.pos(x, y + h, 0).tex(u0, v1).endVertex();
        wr.pos(x + w, y + h, 0).tex(u1, v1).endVertex();
        wr.pos(x + w, y, 0).tex(u1, v0).endVertex();
        wr.pos(x, y, 0).tex(u0, v0).endVertex();
        t.draw();
    }

    /** miniatura: seu personagem usando SO esse item */
    private void miniatura(String cat, String id, int cx, int pe, boolean em) {
        EntityPlayerSP p = mc.thePlayer;
        if (p == null) {
            String s = ICONES.get(cat);
            GlStateManager.pushMatrix();
            GlStateManager.translate(cx, pe - 28, 0);
            GlStateManager.scale(3f, 3f, 1f);
            fontRendererObj.drawStringWithShadow(s, -fontRendererObj.getStringWidth(s) / 2f, 0, 0xFFB79CF0);
            GlStateManager.popMatrix();
            return;
        }
        Map<String, String> so = new HashMap<String, String>();
        so.put(cat, UmbraCosmetics.montarValor(cat, id));
        UmbraCosmetics.previa = so;
        boolean costas = cat.equals(UmbraCosmetics.WINGS) || (cat.equals(UmbraCosmetics.ACC) && id.equals("backpack"));
        float ang = costas ? 200f : 335f;
        if (em) ang += (System.currentTimeMillis() % 6000) / 6000f * 360f;
        float escala = cat.equals(UmbraCosmetics.WINGS) ? 15f : (cat.equals(UmbraCosmetics.HAT) || cat.equals(UmbraCosmetics.ACC) ? 26f : 20f);
        int y = cat.equals(UmbraCosmetics.HAT) || (cat.equals(UmbraCosmetics.ACC) && !id.equals("backpack") && !id.equals("scarf")) ? pe + 30 : pe;
        desenharJogador(cx, y, escala, ang);
        UmbraCosmetics.previa = null;
    }

    /** desenha o jogador girado no angulo pedido (como na tela de inventario, mas girando 360) */
    private void desenharJogador(int x, int y, float escala, float yaw) {
        EntityPlayerSP e = mc.thePlayer;
        if (e == null) return;
        GlStateManager.enableColorMaterial();
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, 100f);
        GlStateManager.scale(-escala, escala, escala);
        GlStateManager.rotate(180f, 0f, 0f, 1f);
        float a = e.renderYawOffset, b = e.rotationYaw, c = e.rotationPitch, d = e.prevRotationYawHead, f = e.rotationYawHead,
                g = e.prevRenderYawOffset, h = e.prevRotationYaw, i = e.prevRotationPitch;
        GlStateManager.rotate(135f, 0f, 1f, 0f);
        RenderHelper.enableStandardItemLighting();
        GlStateManager.rotate(-135f, 0f, 1f, 0f);
        GlStateManager.rotate(-10f, 1f, 0f, 0f);
        e.renderYawOffset = e.prevRenderYawOffset = yaw;
        e.rotationYaw = e.prevRotationYaw = yaw;
        e.rotationYawHead = e.prevRotationYawHead = yaw;
        e.rotationPitch = e.prevRotationPitch = 0f;
        RenderManager rm = mc.getRenderManager();
        rm.setPlayerViewY(180f);
        rm.setRenderShadow(false);
        rm.renderEntityWithPosYaw(e, 0, 0, 0, 0f, 1f);
        rm.setRenderShadow(true);
        e.renderYawOffset = a; e.rotationYaw = b; e.rotationPitch = c; e.prevRotationYawHead = d; e.rotationYawHead = f;
        e.prevRenderYawOffset = g; e.prevRotationYaw = h; e.prevRotationPitch = i;
        GlStateManager.popMatrix();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.disableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GlStateManager.enableTexture2D();
    }

    // ---------------- painel da direita: seu visual ----------------
    private void previa(int mx, int my, String hover) {
        int x = prevX, y = topo, w = prevW, h = py + ph - 6 - topo;
        drawRect(x, y, x + w, y + h, LATERAL);
        fontRendererObj.drawStringWithShadow("Your Loadout", x + 6, y + 5, 0xFFFFFF);

        String cat = ABAS[abaAtual];
        boolean temCor = !cat.equals(CAPES);
        int areaH = h - (temCor ? 96 : 30);
        if (!girandoMouse) giro += 0.6f;

        if (mc.thePlayer != null) {
            if (hover != null && !cat.equals(CAPES)) {
                Map<String, String> pv = UmbraCosmetics.copiaMeus();
                pv.put(cat, UmbraCosmetics.montarValor(cat, hover));
                UmbraCosmetics.previa = pv;
            }
            float escala = Math.min(areaH / 3.4f, w / 2.4f);
            desenharJogador(x + w / 2, y + 18 + (int) (areaH * 0.78f), escala, giro);
            UmbraCosmetics.previa = null;
            areas.add(new Area(x, y + 14, w, areaH, new Runnable() { public void run() { girandoMouse = true; } }));
        } else {
            String s1 = "Join a world", s2 = "to see your loadout";
            fontRendererObj.drawString(s1, x + (w - fontRendererObj.getStringWidth(s1)) / 2, y + areaH / 2, CINZA);
            fontRendererObj.drawString(s2, x + (w - fontRendererObj.getStringWidth(s2)) / 2, y + areaH / 2 + 10, CINZA);
        }
        if (hover != null) {
            String s = "Previewing";
            fontRendererObj.drawString(s, x + (w - fontRendererObj.getStringWidth(s)) / 2, y + 16, 0xFFB79CF0);
        }

        // opcoes da categoria
        int oy = y + h - (temCor ? 92 : 26);
        barraVisivel = false;
        if (temCor) {
            String estiloAtual = UmbraCosmetics.estilo(UmbraCosmetics.meu(cat));
            if (cat.equals(UmbraCosmetics.WINGS) && !estiloAtual.isEmpty()) {
                fontRendererObj.drawString("SIZE", x + 6, oy, 0xFFB79CF0);
                barX = x + 32; barY = oy - 1; barW = w - 70;
                int tam = UmbraCosmetics.tamanhoAsa();
                float f = (tam - UmbraCosmetics.TAM_MIN) / (float) (UmbraCosmetics.TAM_MAX - UmbraCosmetics.TAM_MIN);
                drawRect(barX, barY + 3, barX + barW, barY + 6, 0xFF2A1F3D);
                drawRect(barX, barY + 3, barX + (int) (barW * f), barY + 6, ROXO);
                int kx = barX + (int) (barW * f);
                drawRect(kx - 2, barY, kx + 3, barY + 9, 0xFFFFFFFF);
                fontRendererObj.drawString(tam + "%", barX + barW + 5, oy, 0xFFFFFF);
                barraVisivel = true;
                oy += 13;
                boolean capa = UmbraCosmetics.capaComAsas();
                String sc = "Cape: " + (capa ? EnumChatFormatting.GREEN + "Shown" : EnumChatFormatting.RED + "Hidden");
                boolean em = mx >= x + 6 && mx < x + w - 6 && my >= oy && my < oy + 12;
                drawRect(x + 6, oy, x + w - 6, oy + 12, em ? 0xFF2E1D4D : 0xFF1E152F);
                fontRendererObj.drawString(sc, x + 10, oy + 2, TEXTO);
                areas.add(new Area(x + 6, oy, w - 12, 12, new Runnable() { public void run() { UmbraCosmetics.alternarCapaComAsas(); } }));
                oy += 16;
            } else {
                oy += 29;
            }
            fontRendererObj.drawString("COLOR", x + 6, oy, 0xFFB79CF0);
            oy += 11;
            if (UmbraCosmetics.temCoresProprias(cat, estiloAtual)) {
                fontRendererObj.drawString("Uses its own colors", x + 6, oy + 2, ESCURO);
            } else {
                final String c = cat;
                String corAtual = UmbraCosmetics.corEscolhida(cat);
                int sw = 12, gap = 3, porLinha = Math.max(1, (w - 12 + gap) / (sw + gap));
                for (int i = 0; i < UmbraCosmetics.CORES.length; i++) {
                    final String cor = UmbraCosmetics.CORES[i];
                    int cx = x + 6 + (i % porLinha) * (sw + gap), cy = oy + (i / porLinha) * (sw + gap);
                    boolean sel = cor.equals(corAtual), em = mx >= cx && mx < cx + sw && my >= cy && my < cy + sw;
                    drawRect(cx - 1, cy - 1, cx + sw + 1, cy + sw + 1, sel ? 0xFFFFFFFF : (em ? ROXO : 0xFF2A1F3D));
                    drawRect(cx, cy, cx + sw, cy + sw, 0xFF000000 | UmbraCosmetics.swatch(cor));
                    areas.add(new Area(cx, cy, sw, sw, new Runnable() { public void run() { UmbraCosmetics.escolherCor(c, cor); } }));
                    if (em) fontRendererObj.drawStringWithShadow(UmbraCosmetics.nomeCor(cor), mx + 6, my - 10, 0xFFFFFF);
                }
            }
        } else {
            fontRendererObj.drawString("Capes from UMBRA Client", x + 6, oy + 4, ESCURO);
        }
    }

    // ==================================================================
    @Override
    protected void mouseClicked(int mx, int my, int botao) throws IOException {
        if (botao == 0 && barraVisivel && mx >= barX - 4 && mx <= barX + barW + 4 && my >= barY - 2 && my <= barY + 11) {
            arrastandoBarra = true;
            moverBarra(mx, false);
            return;
        }
        if (botao == 0) {
            for (int i = areas.size() - 1; i >= 0; i--) {
                Area a = areas.get(i);
                if (a.em(mx, my)) {
                    ultimoMx = mx;
                    mc.getSoundHandler().playSound(net.minecraft.client.audio.PositionedSoundRecord.create(
                            new ResourceLocation("gui.button.press"), 1.0F));
                    a.acao.run();
                    return;
                }
            }
        }
        super.mouseClicked(mx, my, botao);
    }

    private void moverBarra(int mx, boolean enviar) {
        float f = Math.max(0f, Math.min(1f, (mx - barX) / (float) barW));
        UmbraCosmetics.escolherTamanho(Math.round(UmbraCosmetics.TAM_MIN + f * (UmbraCosmetics.TAM_MAX - UmbraCosmetics.TAM_MIN)), enviar);
    }

    @Override
    protected void mouseClickMove(int mx, int my, int botao, long tempo) {
        if (arrastandoBarra) moverBarra(mx, false);
        else if (girandoMouse) {
            giro -= (mx - ultimoMx) * 2.5f;
            ultimoMx = mx;
        }
        super.mouseClickMove(mx, my, botao, tempo);
    }

    @Override
    protected void mouseReleased(int mx, int my, int estado) {
        if (arrastandoBarra) {
            arrastandoBarra = false;
            moverBarra(mx, true);
        }
        girandoMouse = false;
        super.mouseReleased(mx, my, estado);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int d = Mouse.getEventDWheel();
        if (d != 0) scroll = Math.max(0, Math.min(scrollMax, scroll - Integer.signum(d) * 30));
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(anterior);
            return;
        }
        super.keyTyped(c, key);
    }
}
