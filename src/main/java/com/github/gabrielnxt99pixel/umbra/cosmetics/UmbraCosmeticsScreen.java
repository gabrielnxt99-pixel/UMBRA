package com.github.gabrielnxt99pixel.umbra.cosmetics;

import com.github.gabrielnxt99pixel.umbra.online.UmbraCapes;
import com.umbra.gui.UScreen;
import com.umbra.render.Draw;
import com.umbra.render.UFont;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tela de cosmeticos do UmbraClient (tema neon roxo):
 * categorias na esquerda, grade 5x2 com paginas, busca, Remover/Equipar,
 * e o seu personagem na direita com aneis de aura, nome e raridade do item.
 */
public class UmbraCosmeticsScreen extends UScreen {

    // ---------- cores ----------
    private static final int ROXO = 0xFFFFC53D, ROXO_CLARO = 0xFFFFD36B, ROXO_ESC = 0xFF362C14, FUNDO = 0xF2100F0A,
            PAINEL = 0xFF16140E, CARTAO = 0xFF1B1811, BORDA = 0xFF342C19, TEXTO = 0xFFFFF9EC, CINZA = 0xFFB8AC90,
            APAGADO = 0xFF867A5F;

    private static final String CAPAS = "capes";
    private static final String[] ABAS = {CAPAS, UmbraCosmetics.WINGS, UmbraCosmetics.HAT, UmbraCosmetics.ACC,
            UmbraCosmetics.AURA, UmbraCosmetics.GLOVES, UmbraCosmetics.PET};
    private static final Map<String, String> NOME = new HashMap<String, String>();
    private static final Map<String, String> ICONE = new HashMap<String, String>();
    static {
        NOME.put(CAPAS, "Capas"); ICONE.put(CAPAS, "shirt");
        NOME.put(UmbraCosmetics.WINGS, "Asas"); ICONE.put(UmbraCosmetics.WINGS, "wing");
        NOME.put(UmbraCosmetics.HAT, "Chapéus"); ICONE.put(UmbraCosmetics.HAT, "hat");
        NOME.put(UmbraCosmetics.ACC, "Acessórios"); ICONE.put(UmbraCosmetics.ACC, "sparkle");
        NOME.put(UmbraCosmetics.AURA, "Auras"); ICONE.put(UmbraCosmetics.AURA, "aura");
        NOME.put(UmbraCosmetics.GLOVES, "Mãos"); ICONE.put(UmbraCosmetics.GLOVES, "hand");
        NOME.put(UmbraCosmetics.PET, "Pets"); ICONE.put(UmbraCosmetics.PET, "paw");
    }

    // ---------- raridades ----------
    private static final String[] RARIDADE_NOME = {"Comum", "Rara", "Épica", "Lendária"};
    private static final int[] RARIDADE_COR = {0xFFB8B8C8, 0xFF4FA3FF, 0xFFB36BFF, 0xFFFFC23D};
    private static final Map<String, Integer> RARIDADE = new HashMap<String, Integer>();
    static {
        String[] lend = {"wings:galaxy", "wings:crystal", "wings:chains", "wings:seraph", "wings:prism", "hat:crown",
                "aura:full", "pet:dragon3", "pet:phoenix", "gloves:flame", "capes:eclipse"};
        String[] epic = {"wings:dragon", "wings:demon", "wings:angel", "hat:halo", "hat:wizard", "aura:spiral", "aura:orbs",
                "pet:dragon2", "pet:wisps", "gloves:void", "gloves:storm", "gloves:frost", "acc:shades", "capes:nebula"};
        String[] rara = {"hat:horns", "hat:tophat", "aura:halo", "pet:dragon1", "gloves:toxic", "acc:earmuffs",
                "acc:backpack", "capes:midnight"};
        for (String s : lend) RARIDADE.put(s, 3);
        for (String s : epic) RARIDADE.put(s, 2);
        for (String s : rara) RARIDADE.put(s, 1);
    }

    private static int raridade(String cat, String id) {
        Integer r = RARIDADE.get(cat + ":" + id);
        if (r != null) return r;
        return cat.equals(CAPAS) ? 2 : 0;
    }

    // ---------- estado ----------
    private final GuiScreen anterior;
    private static int aba = 0;
    private int pagina = 0;
    private String selecionado = null;
    private String busca = "";
    private boolean buscaAtiva = false;
    private float giro = 200f, ultimoMx;
    private boolean girando = false, arrastandoBarra = false;

    // layout (unidades virtuais da tela do UMBRA: 540 de altura)
    private float X, Y, W, H, sideX, sideW, midX, midW, rightX, rightW, corpoY;
    private float gx, gy, cw, ch, gap = 12;
    private float barX, barY, barW;

    public UmbraCosmeticsScreen(GuiScreen anterior) {
        this.anterior = anterior;
        selecionarEquipado();
    }

    private void calcular() {
        W = Math.min(vw - 40f, 1000f);
        H = Math.min(vh - 40f, 500f);
        X = (vw - W) / 2f;
        Y = (vh - H) / 2f;
        corpoY = Y + 70;
        sideX = X + 14; sideW = 196;
        rightW = 270; rightX = X + W - rightW - 14;
        midX = sideX + sideW + 18; midW = rightX - 16 - midX;
        cw = (midW - gap * 4) / 5f;
        ch = cw * 1.12f;
        gx = midX;
        gy = corpoY + 64;
    }

    // ==================================================================
    @Override
    protected void render(float pt) {
        calcular();
        Draw.rect(0, 0, vw, vh, 0x99000000);
        Draw.glow(X, Y, W, H, 18, 0x66FFC53D);
        Draw.panel(X, Y, W, H, 16, FUNDO, 0xFF665222);
        Draw.moldura(X, Y, W, H, 16);

        cabecalho();
        lateral();
        List<String[]> itens = itensFiltrados();
        grade(itens);
        rodapeGrade(itens);
        painelDireito(pt);
    }

    private void cabecalho() {
        Draw.icon("moon", X + 22, Y + 12, 44, ROXO_CLARO);
        float w = UFont.SEMIBOLD.draw("Umbra", X + 76, Y + 18, 30, 0xFFFFFFFF);
        UFont.SEMIBOLD.draw("Client", X + 76 + w, Y + 18, 30, ROXO_CLARO);
        float bx = X + W - 50, by = Y + 14;
        boolean em = in(mx, my, bx, by, 34, 34);
        Draw.panel(bx, by, 34, 34, 8, em ? ROXO_ESC : 0x00000000, ROXO);
        Draw.icon("close", bx + 9, by + 9, 16, 0xFFFFFFFF);
        Draw.rect(X + 14, Y + 62, W - 28, 1, 0xFF302B1E);
    }

    // ---------------- lateral ----------------
    private void lateral() {
        float x = sideX, y = corpoY, h = Y + H - 14 - corpoY;
        Draw.round(x, y, sideW, h, 12, PAINEL);
        Draw.rect(x, y + 14, 3, 26, ROXO);
        UFont.SEMIBOLD.spaced("COSMETICS", x + 18, y + 18, 15, 1.2f, ROXO_CLARO);

        float iy = y + 52;
        for (int i = 0; i < ABAS.length; i++) {
            String cat = ABAS[i];
            boolean sel = aba == i, em = in(mx, my, x + 8, iy, sideW - 16, 40);
            if (sel) {
                Draw.glow(x + 8, iy, sideW - 16, 40, 8, 0x55FFC53D);
                Draw.round(x + 8, iy, sideW - 16, 40, 8, 0xFF8F6D1F);
                Draw.border(x + 8, iy, sideW - 16, 40, 8, ROXO);
                Draw.rect(x + 8, iy + 8, 3, 24, 0xFFFFEAB8);
                Draw.icon("arrow_right", x + sideW - 30, iy + 13, 14, 0xFFFFFFFF);
            } else if (em) {
                Draw.round(x + 8, iy, sideW - 16, 40, 8, 0xFF252016);
            }
            Draw.icon(ICONE.get(cat), x + 20, iy + 10, 20, sel ? 0xFFFFFFFF : ROXO_CLARO);
            float w = UFont.MEDIUM.draw(NOME.get(cat), x + 50, iy + 12, 17, sel ? 0xFFFFFFFF : TEXTO);
            UFont.REGULAR.draw("(" + total(cat) + ")", x + 54 + w, iy + 13, 15, sel ? 0xFFFFF3D6 : CINZA);
            if (equipado(cat) && !sel) Draw.circle(x + sideW - 22, iy + 20, 3.5f, 0xFF3DDC84);
            iy += 46;
        }

        // opcoes gerais
        float oy = y + h - 132;
        boolean outros = UmbraCosmetics.mostrandoOutros();
        botaoPequeno(x + 14, oy, sideW - 28, 26, (outros ? "Cosméticos dos outros: ON" : "Cosméticos dos outros: OFF"),
                outros ? 0xFF252016 : 0xFF3A1020, outros ? 0xFF3DDC84 : 0xFFFF5A6A);
        botaoPequeno(x + 14, oy + 32, sideW - 28, 26, "Remover tudo", 0xFF252016, 0xFFFF8A9A);

        // logo
        Draw.icon("moon", x + sideW / 2f - 20, y + h - 66, 40, ROXO_CLARO);
        UFont.MEDIUM.center("UmbraClient", x + sideW / 2f, y + h - 24, 16, ROXO_CLARO);
    }

    private void botaoPequeno(float x, float y, float w, float h, String t, int fundo, int corTexto) {
        boolean em = in(mx, my, x, y, w, h);
        Draw.panel(x, y, w, h, 7, em ? ROXO_ESC : fundo, BORDA);
        UFont.MEDIUM.center(t, x + w / 2f, y + h / 2f - UFont.MEDIUM.height(13) / 2f, 13, corTexto);
    }

    private int total(String cat) {
        if (cat.equals(CAPAS)) return UmbraCapes.lista().size();
        return UmbraCosmetics.ESTILOS.get(cat).length;
    }

    private boolean equipado(String cat) {
        String e = equipadoId(cat);
        return e != null && !e.isEmpty();
    }

    private String equipadoId(String cat) {
        if (cat.equals(CAPAS)) return UmbraCapes.selecionada();
        return UmbraCosmetics.estilo(UmbraCosmetics.meu(cat));
    }

    // ---------------- grade ----------------
    private List<String[]> itens(String cat) {
        List<String[]> l = new ArrayList<String[]>();
        if (cat.equals(CAPAS)) l.addAll(UmbraCapes.lista());
        else for (String[] e : UmbraCosmetics.ESTILOS.get(cat)) l.add(e);
        return l;
    }

    private List<String[]> itensFiltrados() {
        List<String[]> out = new ArrayList<String[]>();
        String b = busca.trim().toLowerCase();
        for (String[] it : itens(ABAS[aba])) if (b.isEmpty() || it[1].toLowerCase().contains(b)) out.add(it);
        return out;
    }

    private String nomeDe(String cat, String id) {
        for (String[] it : itens(cat)) if (it[0].equals(id)) return it[1];
        return id;
    }

    private void grade(List<String[]> itens) {
        String cat = ABAS[aba];
        float w = UFont.SEMIBOLD.draw(NOME.get(cat), midX, corpoY + 10, 24, 0xFFFFFFFF);
        UFont.REGULAR.draw("(" + itens.size() + " itens)", midX + w + 10, corpoY + 14, 18, CINZA);
        Draw.rect(midX, corpoY + 44, midW, 1, 0xFF302B1E);
        Draw.rect(midX, corpoY + 43, Math.min(140, midW), 3, ROXO);

        // busca
        float sw = Math.min(250, midW * 0.42f), sx = midX + midW - sw, sy = corpoY + 4;
        Draw.panel(sx, sy, sw, 32, 8, 0xFF13110C, buscaAtiva ? ROXO : 0xFF5E4E2A);
        Draw.icon("search", sx + 10, sy + 8, 16, CINZA);
        String t = busca.isEmpty() && !buscaAtiva ? "Buscar..." : busca + (buscaAtiva && (System.currentTimeMillis() / 500) % 2 == 0 ? "|" : "");
        UFont.REGULAR.draw(t, sx + 34, sy + 9, 15, busca.isEmpty() && !buscaAtiva ? APAGADO : TEXTO);

        int porPagina = 10, paginas = Math.max(1, (itens.size() + porPagina - 1) / porPagina);
        pagina = Math.max(0, Math.min(pagina, paginas - 1));
        String eq = equipadoId(cat);
        for (int i = 0; i < porPagina; i++) {
            int idx = pagina * porPagina + i;
            if (idx >= itens.size()) break;
            String[] it = itens.get(idx);
            float x = gx + (i % 5) * (cw + gap), y = gy + (i / 5) * (ch + gap);
            boolean sel = it[0].equals(selecionado), em = in(mx, my, x, y, cw, ch), isEq = it[0].equals(eq);
            if (sel) Draw.glow(x, y, cw, ch, 10, 0x66FFC53D);
            Draw.panel(x, y, cw, ch, 10, em && !sel ? 0xFF252016 : CARTAO, sel ? ROXO_CLARO : (em ? 0xFF786434 : BORDA));
            if (sel) Draw.border(x + 1, y + 1, cw - 2, ch - 2, 9, ROXO);

            if (cat.equals(CAPAS)) capa(it[0], x + cw / 2f, y + 16, cw * 0.46f, ch * 0.74f);
            else miniatura(cat, it[0], x + cw / 2f, y + ch * 0.86f, ch, em);

            if (isEq) {
                Draw.round(x + cw - 26, y + 6, 20, 20, 5, ROXO);
                Draw.icon("check", x + cw - 22, y + 10, 12, 0xFFFFFFFF);
            }
            int r = raridade(cat, it[0]);
            Draw.rect(x + 12, y + ch - 4, cw - 24, 2, RARIDADE_COR[r] & 0x99FFFFFF);
        }
    }

    private void rodapeGrade(List<String[]> itens) {
        String cat = ABAS[aba];
        float by = Y + H - 14 - 54;
        // Remover
        boolean temEq = equipado(cat);
        float rx = midX, rw = 140;
        boolean emR = in(mx, my, rx, by, rw, 42);
        Draw.panel(rx, by, rw, 42, 9, emR && temEq ? 0xFF252016 : 0x00000000, temEq ? 0xFF80704A : 0xFF2F2B22);
        Draw.icon("trash", rx + 22, by + 12, 18, temEq ? TEXTO : APAGADO);
        UFont.MEDIUM.draw("Remover", rx + 50, by + 12, 18, temEq ? TEXTO : APAGADO);
        // Equipar
        boolean jaEq = selecionado != null && selecionado.equals(equipadoId(cat));
        float ex = rx + rw + 14, ew = 180;
        boolean emE = in(mx, my, ex, by, ew, 42);
        if (!jaEq && selecionado != null) Draw.glow(ex, by, ew, 42, 8, 0x55FFC53D);
        Draw.panel(ex, by, ew, 42, 9, jaEq || selecionado == null ? 0xFF2C271E : (emE ? 0xFFFFCC55 : ROXO), 0xFFFFD36B);
        Draw.icon("check", ex + 30, by + 12, 18, 0xFFFFFFFF);
        UFont.MEDIUM.draw(jaEq ? "Equipado" : "Equipar", ex + 58, by + 12, 18, 0xFFFFFFFF);
        // paginas
        int paginas = Math.max(1, (itens.size() + 9) / 10);
        float px = midX + midW - 150;
        setaPagina(px, by, "arrow_left", pagina > 0);
        UFont.MEDIUM.center((pagina + 1) + " / " + paginas, px + 75, by + 12, 18, TEXTO);
        setaPagina(px + 108, by, "arrow_right", pagina < paginas - 1);
    }

    private void setaPagina(float x, float y, String icone, boolean ativo) {
        boolean em = ativo && in(mx, my, x, y, 42, 42);
        Draw.panel(x, y, 42, 42, 8, em ? ROXO_ESC : 0x00000000, ativo ? 0xFF80704A : 0xFF2F2B22);
        Draw.icon(icone, x + 13, y + 13, 16, ativo ? ROXO_CLARO : APAGADO);
    }

    /** frente da capa, com os ganchinhos em cima */
    private void capa(String id, float cx, float y, float w, float h) {
        ResourceLocation tex = UmbraCapes.textura(id);
        if (tex == null) return;
        Draw.rect(cx - w / 2f + 4, y - 4, 4, 7, 0xFF44423D);
        Draw.rect(cx + w / 2f - 8, y - 4, 4, 7, 0xFF44423D);
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(tex);
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        float u0 = 1 / 64f, u1 = 11 / 64f, v0 = 1 / 32f, v1 = 17 / 32f, x = cx - w / 2f;
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        wr.pos(x, y + h, 0).tex(u0, v1).endVertex();
        wr.pos(x + w, y + h, 0).tex(u1, v1).endVertex();
        wr.pos(x + w, y, 0).tex(u1, v0).endVertex();
        wr.pos(x, y, 0).tex(u0, v0).endVertex();
        t.draw();
        Draw.begin();
    }

    /** seu personagem usando SO esse item */
    private void miniatura(String cat, String id, float cx, float pe, float altCartao, boolean em) {
        if (mc.thePlayer == null) {
            Draw.icon(ICONE.get(cat), cx - 22, pe - altCartao * 0.55f, 44, ROXO_CLARO);
            return;
        }
        Map<String, String> so = new HashMap<String, String>();
        so.put(cat, UmbraCosmetics.montarValor(cat, id));
        UmbraCosmetics.previa = so;
        boolean costas = cat.equals(UmbraCosmetics.WINGS) || (cat.equals(UmbraCosmetics.ACC) && id.equals("backpack"));
        float ang = costas ? 200f : 335f;
        if (em) ang += (System.currentTimeMillis() % 6000) / 6000f * 360f;
        float esc = altCartao * (cat.equals(UmbraCosmetics.WINGS) ? 0.2f : 0.27f);
        boolean cabeca = cat.equals(UmbraCosmetics.HAT) || (cat.equals(UmbraCosmetics.ACC) && !id.equals("backpack") && !id.equals("scarf"));
        if (cabeca) { esc = altCartao * 0.42f; pe += altCartao * 0.55f; }
        jogador(cx, pe, esc, ang);
        UmbraCosmetics.previa = null;
    }

    private void jogador(float x, float y, float escala, float yaw) {
        EntityPlayerSP e = mc.thePlayer;
        if (e == null) return;
        GlStateManager.enableColorMaterial();
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 120f);
        GlStateManager.scale(-escala, escala, escala);
        GlStateManager.rotate(180f, 0f, 0f, 1f);
        float a = e.renderYawOffset, b = e.rotationYaw, c = e.rotationPitch, d = e.prevRotationYawHead, f = e.rotationYawHead,
                g = e.prevRenderYawOffset, h = e.prevRotationYaw, i = e.prevRotationPitch;
        GlStateManager.rotate(135f, 0f, 1f, 0f);
        RenderHelper.enableStandardItemLighting();
        GlStateManager.rotate(-135f, 0f, 1f, 0f);
        GlStateManager.rotate(-8f, 1f, 0f, 0f);
        e.renderYawOffset = e.prevRenderYawOffset = yaw;
        e.rotationYaw = e.prevRotationYaw = yaw;
        e.rotationYawHead = e.prevRotationYawHead = yaw;
        e.rotationPitch = e.prevRotationPitch = 0f;
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.enableTexture2D();
        GlStateManager.enableDepth();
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
        GlStateManager.disableDepth();
        Draw.begin();
    }

    // ---------------- painel direito ----------------
    private void painelDireito(float pt) {
        float x = rightX, y = corpoY, w = rightW, h = Y + H - 14 - corpoY;
        Draw.round(x, y, w, h, 12, PAINEL);
        String cat = ABAS[aba];
        String id = selecionado;

        float areaH = h - 170;
        float cx = x + w / 2f, base = y + areaH - 6;
        if (!girando) giro += 0.5f;
        long ms = System.currentTimeMillis();

        // aneis de aura atras
        anel(cx, base, w * 0.38f, 16, 0x99FFC53D, true);
        anel(cx, y + areaH * 0.45f, w * 0.42f, 22, 0x66FFC53D, true);
        if (mc.thePlayer != null) {
            Map<String, String> pv = UmbraCosmetics.copiaMeus();
            if (id != null && !cat.equals(CAPAS)) pv.put(cat, UmbraCosmetics.montarValor(cat, id));
            UmbraCosmetics.previa = pv;
            jogador(cx, base, areaH * 0.29f, giro);
            UmbraCosmetics.previa = null;
        } else {
            UFont.REGULAR.center("Entre em um mundo", cx, y + areaH / 2f - 10, 15, CINZA);
            UFont.REGULAR.center("para ver a prévia", cx, y + areaH / 2f + 8, 15, CINZA);
        }
        // aneis na frente + brilhos
        anel(cx, base, w * 0.38f, 16, 0xCCFFD36B, false);
        anel(cx, y + areaH * 0.45f, w * 0.42f, 22, 0x88FFD36B, false);
        float[][] br = {{0.12f, 0.12f}, {0.86f, 0.08f}, {0.92f, 0.42f}, {0.06f, 0.55f}, {0.88f, 0.72f}, {0.18f, 0.86f}, {0.5f, 0.04f}};
        for (int i = 0; i < br.length; i++) {
            float a = (float) (0.5 + 0.5 * Math.sin(ms / 400.0 + i * 1.7));
            float s = 10 + 8 * a;
            Draw.icon("sparkle", x + br[i][0] * w - s / 2f, y + br[i][1] * areaH - s / 2f, s, Draw.alpha(ROXO_CLARO, 0.35f + 0.65f * a));
        }

        // caixa com nome e raridade
        float iy = y + areaH + 4;
        Draw.panel(x + 12, iy, w - 24, 62, 10, 0xFF13110C, ROXO);
        Draw.icon(ICONE.get(cat), x + 26, iy + 15, 32, ROXO_CLARO);
        if (id != null) {
            String nome = UFont.MEDIUM.trim(nomeDe(cat, id), 19, w - 110);
            UFont.MEDIUM.draw(nome, x + 72, iy + 12, 19, TEXTO);
            int r = raridade(cat, id);
            UFont.MEDIUM.draw(RARIDADE_NOME[r], x + 72, iy + 35, 16, RARIDADE_COR[r]);
        } else {
            UFont.MEDIUM.draw("Nenhum item", x + 72, iy + 22, 17, CINZA);
        }

        // cor e tamanho
        float oy = iy + 74;
        if (cat.equals(CAPAS)) {
            UFont.REGULAR.draw("Capas do UmbraClient", x + 16, oy + 4, 14, APAGADO);
            return;
        }
        String estilo = id != null ? id : "";
        if (UmbraCosmetics.temCoresProprias(cat, estilo)) {
            UFont.REGULAR.draw("Cores do próprio desenho", x + 16, oy + 4, 14, APAGADO);
        } else {
            String corAtual = UmbraCosmetics.corEscolhida(cat);
            float s = 17, g = 6;
            for (int i = 0; i < UmbraCosmetics.CORES.length; i++) {
                String c = UmbraCosmetics.CORES[i];
                float sx = x + 16 + i * (s + g) - (i >= 10 ? 10 * (s + g) : 0);
                boolean sel = c.equals(corAtual);
                if (sel) Draw.round(sx - 2, oy - 2, s + 4, s + 4, 5, 0xFFFFFFFF);
                Draw.round(sx, oy, s, s, 4, 0xFF000000 | UmbraCosmetics.swatch(c));
                if (in(mx, my, sx, oy, s, s)) {
                    float tw = UFont.REGULAR.width(UmbraCosmetics.nomeCor(c), 13) + 12;
                    Draw.round(mx + 8, my - 22, tw, 18, 4, 0xEE211D14);
                    UFont.REGULAR.draw(UmbraCosmetics.nomeCor(c), mx + 14, my - 19, 13, TEXTO);
                }
            }
        }
        if (cat.equals(UmbraCosmetics.WINGS) && !UmbraCosmetics.meu(cat).isEmpty()) {
            float sy = oy + 30;
            UFont.MEDIUM.draw("Tamanho", x + 16, sy, 14, ROXO_CLARO);
            barX = x + 84; barY = sy + 2; barW = w - 140;
            int tam = UmbraCosmetics.tamanhoAsa();
            float f = (tam - UmbraCosmetics.TAM_MIN) / (float) (UmbraCosmetics.TAM_MAX - UmbraCosmetics.TAM_MIN);
            Draw.round(barX, barY + 4, barW, 6, 3, 0xFF29261D);
            Draw.round(barX, barY + 4, barW * f, 6, 3, ROXO);
            Draw.circle(barX + barW * f, barY + 7, 7, 0xFFFFFFFF);
            UFont.MEDIUM.draw(tam + "%", barX + barW + 12, sy, 14, TEXTO);
        } else {
            barW = 0;
        }
    }

    /** anel (elipse) de aura: metade de tras ou da frente */
    private void anel(float cx, float cy, float rx, float ry, int cor, boolean tras) {
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GL11.glLineWidth(2.5f);
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        wr.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);
        float a = ((cor >> 24) & 255) / 255f, r = ((cor >> 16) & 255) / 255f, g = ((cor >> 8) & 255) / 255f, b = (cor & 255) / 255f;
        double desl = (System.currentTimeMillis() % 8000) / 8000.0 * Math.PI * 2;
        for (int i = 0; i <= 40; i++) {
            double ang = (tras ? Math.PI : 0) + Math.PI * i / 40.0;
            float brilho = (float) (0.55 + 0.45 * Math.sin(ang * 3 + desl));
            wr.pos(cx + Math.cos(ang) * rx, cy + Math.sin(ang) * ry, 0).color(r, g, b, a * brilho).endVertex();
        }
        t.draw();
        GL11.glLineWidth(1f);
        Draw.begin();
    }

    // ==================================================================
    @Override
    protected void click(float x, float y, int botao) {
        if (botao != 0) return;
        calcular();
        // fechar
        if (in(x, y, X + W - 50, Y + 14, 34, 34)) { fechar(); return; }
        // categorias
        float iy = corpoY + 52;
        for (int i = 0; i < ABAS.length; i++) {
            if (in(x, y, sideX + 8, iy, sideW - 16, 40)) {
                aba = i; pagina = 0; busca = ""; selecionarEquipado(); som(); return;
            }
            iy += 46;
        }
        float h = Y + H - 14 - corpoY, oy = corpoY + h - 132;
        if (in(x, y, sideX + 14, oy, sideW - 28, 26)) { UmbraCosmetics.alternarOutros(); som(); return; }
        if (in(x, y, sideX + 14, oy + 32, sideW - 28, 26)) { UmbraCosmetics.removerTodos(); UmbraCapes.selecionar(""); som(); return; }
        // busca
        float sw = Math.min(250, midW * 0.42f), sx = midX + midW - sw, sy = corpoY + 4;
        buscaAtiva = in(x, y, sx, sy, sw, 32);
        if (buscaAtiva) return;
        // cartoes
        List<String[]> itens = itensFiltrados();
        for (int i = 0; i < 10; i++) {
            int idx = pagina * 10 + i;
            if (idx >= itens.size()) break;
            float cx = gx + (i % 5) * (cw + gap), cy = gy + (i / 5) * (ch + gap);
            if (in(x, y, cx, cy, cw, ch)) {
                String id = itens.get(idx)[0];
                if (id.equals(selecionado)) equipar(); // clique duplo = equipar
                selecionado = id;
                som();
                return;
            }
        }
        // botoes de baixo
        float by = Y + H - 14 - 54, rx = midX;
        if (in(x, y, rx, by, 140, 42)) { remover(); som(); return; }
        if (in(x, y, rx + 154, by, 180, 42)) { equipar(); som(); return; }
        float px = midX + midW - 150;
        int paginas = Math.max(1, (itens.size() + 9) / 10);
        if (in(x, y, px, by, 42, 42) && pagina > 0) { pagina--; som(); return; }
        if (in(x, y, px + 108, by, 42, 42) && pagina < paginas - 1) { pagina++; som(); return; }
        // cores
        String cat = ABAS[aba];
        if (!cat.equals(CAPAS)) {
            float oy2 = corpoY + (Y + H - 14 - corpoY) - 170 + 4 + 74;
            float s = 17, g = 6;
            for (int i = 0; i < UmbraCosmetics.CORES.length; i++) {
                float cx = rightX + 16 + i * (s + g);
                if (in(x, y, cx, oy2, s, s)) { UmbraCosmetics.escolherCor(cat, UmbraCosmetics.CORES[i]); som(); return; }
            }
        }
        // barra de tamanho
        if (barW > 0 && in(x, y, barX - 6, barY - 4, barW + 12, 22)) { arrastandoBarra = true; moverBarra(x, false); return; }
        // girar personagem
        if (in(x, y, rightX, corpoY, rightW, (Y + H - 14 - corpoY) - 170)) { girando = true; ultimoMx = x; }
    }

    @Override
    protected void drag(float x, float y) {
        if (arrastandoBarra) moverBarra(x, false);
        else if (girando) { giro -= (x - ultimoMx) * 1.5f; ultimoMx = x; }
    }

    @Override
    protected void release(float x, float y, int botao) {
        if (arrastandoBarra) { arrastandoBarra = false; moverBarra(x, true); }
        girando = false;
    }

    @Override
    protected void scroll(float x, float y, int d) {
        int paginas = Math.max(1, (itensFiltrados().size() + 9) / 10);
        if (d < 0 && pagina < paginas - 1) pagina++;
        else if (d > 0 && pagina > 0) pagina--;
    }

    @Override
    protected void key(char c, int k) {
        if (k == Keyboard.KEY_ESCAPE) { fechar(); return; }
        if (!buscaAtiva) return;
        if (k == Keyboard.KEY_BACK) { if (!busca.isEmpty()) busca = busca.substring(0, busca.length() - 1); }
        else if (k == Keyboard.KEY_RETURN) buscaAtiva = false;
        else if (c >= 32 && busca.length() < 24) busca += c;
        pagina = 0;
    }

    private void moverBarra(float x, boolean enviar) {
        float f = Math.max(0f, Math.min(1f, (x - barX) / barW));
        UmbraCosmetics.escolherTamanho(Math.round(UmbraCosmetics.TAM_MIN + f * (UmbraCosmetics.TAM_MAX - UmbraCosmetics.TAM_MIN)), enviar);
    }

    private void equipar() {
        if (selecionado == null) return;
        String cat = ABAS[aba];
        if (cat.equals(CAPAS)) UmbraCapes.selecionar(selecionado);
        else UmbraCosmetics.escolherEstilo(cat, selecionado);
    }

    private void remover() {
        String cat = ABAS[aba];
        if (cat.equals(CAPAS)) UmbraCapes.selecionar("");
        else UmbraCosmetics.escolherEstilo(cat, "");
    }

    private void selecionarEquipado() {
        String e = equipadoId(ABAS[aba]);
        if (e != null && !e.isEmpty()) selecionado = e;
        else {
            List<String[]> l = itens(ABAS[aba]);
            selecionado = l.isEmpty() ? null : l.get(0)[0];
        }
    }

    private void som() {
        mc.getSoundHandler().playSound(net.minecraft.client.audio.PositionedSoundRecord.create(
                new ResourceLocation("gui.button.press"), 1.0F));
    }

    private void fechar() {
        UmbraCosmetics.previa = null;
        mc.displayGuiScreen(anterior);
    }
}
