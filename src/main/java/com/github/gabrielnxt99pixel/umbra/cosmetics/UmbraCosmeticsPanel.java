package com.github.gabrielnxt99pixel.umbra.cosmetics;

import com.github.gabrielnxt99pixel.umbra.online.UmbraCapes;
import com.umbra.Umbra;
import com.umbra.render.Draw;
import com.umbra.render.UFont;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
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

import java.awt.Desktop;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Conteudo da aba "Cosmetics" do UMBRA (substitui a aba original).
 * Esquerda: seu personagem com aura + Equipar/Desequipar. Direita: titulo, busca, categorias e cartoes.
 */
public final class UmbraCosmeticsPanel {

    private static final int ROXO = 0xFFFFC53D, ROXO_CLARO = 0xFFFFD36B, ROXO_ESC = 0xFF362C14, CARTAO = 0xFF18160F,
            BORDA = 0xFF342C19, TEXTO = 0xFFFFF9EC, CINZA = 0xFFB8AC90, APAGADO = 0xFF867A5F;

    private static final String CAPAS = "capes", PELES = "skins";
    private static final String[] ABAS = {PELES, UmbraCosmetics.WINGS, UmbraCosmetics.AURA, UmbraCosmetics.HAT, UmbraCosmetics.ACC,
            UmbraCosmetics.GLOVES, UmbraCosmetics.PET, CAPAS};
    private static final Map<String, String> NOME = new HashMap<String, String>();
    private static final Map<String, String> ICONE = new HashMap<String, String>();
    static {
        NOME.put(CAPAS, "Capas"); ICONE.put(CAPAS, "shirt");
        NOME.put(PELES, "Skins"); ICONE.put(PELES, "user");
        NOME.put(UmbraCosmetics.WINGS, "Asas"); ICONE.put(UmbraCosmetics.WINGS, "wing");
        NOME.put(UmbraCosmetics.HAT, "Chapéus"); ICONE.put(UmbraCosmetics.HAT, "hat");
        NOME.put(UmbraCosmetics.ACC, "Acessórios"); ICONE.put(UmbraCosmetics.ACC, "sparkle");
        NOME.put(UmbraCosmetics.AURA, "Auras"); ICONE.put(UmbraCosmetics.AURA, "aura");
        NOME.put(UmbraCosmetics.GLOVES, "Mãos"); ICONE.put(UmbraCosmetics.GLOVES, "hand");
        NOME.put(UmbraCosmetics.PET, "Pets"); ICONE.put(UmbraCosmetics.PET, "paw");
    }

    private static final String[] RAR_NOME = {"Comum", "Rara", "Épica", "Lendária"};
    private static final int[] RAR_COR = {0xFFB8B8C8, 0xFF4FA3FF, 0xFFB36BFF, 0xFFFFC23D};
    private static final Map<String, Integer> RAR = new HashMap<String, Integer>();
    static {
        for (String s : new String[]{"wings:galaxy", "wings:crystal", "wings:chains", "wings:seraph", "wings:prism", "hat:crown",
                "aura:full", "pet:dragon3", "pet:phoenix", "gloves:flame"}) RAR.put(s, 3);
        for (String[] p : PetsUmbra.LISTA) RAR.put("pet:" + p[0], 3);
        for (String[] p : AurasUmbra.LISTA) RAR.put("aura:" + p[0], 3);
        for (String[] p : CosmeticosUmbra.ASAS) RAR.put("wings:" + p[0], 3);
        for (String[] p : CosmeticosUmbra.CHAPEUS) RAR.put("hat:" + p[0], 3);
        for (String[] p : CosmeticosUmbra.MAOS) RAR.put("gloves:" + p[0], 3);
        for (String s : new String[]{"wings:dragon", "wings:demon", "wings:angel", "hat:halo", "hat:wizard", "aura:spiral",
                "aura:orbs", "pet:dragon2", "pet:wisps", "gloves:void", "gloves:storm", "gloves:frost", "acc:shades"}) RAR.put(s, 2);
        for (String s : new String[]{"hat:horns", "hat:tophat", "aura:halo", "aura:sparks", "pet:dragon1", "gloves:toxic",
                "acc:earmuffs", "acc:backpack", "hat:ears"}) RAR.put(s, 1);
    }

    private static int rar(String cat, String id) {
        Integer r = RAR.get(cat + ":" + id);
        return r != null ? r : (cat.equals(CAPAS) ? 2 : 0);
    }

    // ---------- estado ----------
    private static int aba = 0;
    private static String selecionado = null;
    private static String busca = "";
    private static boolean buscaAtiva = false;
    private static float scroll = 0, scrollMax = 0, giro = 0f, ultimoX;
    private static boolean girando = false, arrastandoBarra = false;
    private static String barCat = UmbraCosmetics.WINGS;
    private static float barX, barY, barW;

    // layout atual
    private static float L, T, Wd, Ht, prevW, gx, gy, gw, gh, cw, ch, k, telaH;
    private static float mxv, myv;
    private static final float GAP = 10;

    private UmbraCosmeticsPanel() {}

    public static boolean buscaAtiva() {
        return buscaAtiva;
    }

    private static boolean in(float x, float y, float rx, float ry, float rw, float rh) {
        return x >= rx && x < rx + rw && y >= ry && y < ry + rh;
    }

    // ==================================================================
    /** desenha tudo na area de conteudo (x, y, w, h) em unidades virtuais; escala = pixels por unidade */
    public static void desenhar(float x, float y, float w, float h, float mx, float my, float escala) {
        L = x; T = y; Wd = w; Ht = h; mxv = mx; myv = my; k = escala;
        telaH = Minecraft.getMinecraft().displayHeight;
        prevW = Math.max(210, Math.min(260, w * 0.27f));
        com.github.gabrielnxt99pixel.umbra.online.UmbraSkins.instalarPadrao();
        if (selecionado == null) selecionarEquipado();

        painelPrevia();
        painelDireito();
    }

    // ---------------- previa (esquerda) ----------------
    private static void painelPrevia() {
        float x = L, y = T, w = prevW, h = Ht;
        Draw.glow(x, y, w, h, 12, 0x55FFC53D);
        Draw.panel(x, y, w, h, 12, 0xFF14120C, 0xFFE0B03F);
        com.umbra.render.Draw.moldura(x, y, w, h, 12);
        String cat = ABAS[aba];
        long ms = System.currentTimeMillis();
        boolean asas = cat.equals(UmbraCosmetics.WINGS) && !UmbraCosmetics.meu(cat).isEmpty();
        float areaH = h - (asas ? 172 : 150), cx = x + w / 2f, pe = y + areaH;

        anel(cx, pe - 4, w * 0.36f, 13, 0x99FFC53D, true);
        anel(cx, y + areaH * 0.5f, w * 0.42f, 20, 0x66FFC53D, true);
        Minecraft mc = Minecraft.getMinecraft();
        if (cat.equals(PELES)) {
            previaPele(x, y, w, areaH, cx, pe, ms);
        } else if (mc.thePlayer == null && (cat.equals(UmbraCosmetics.PET) || cat.equals(UmbraCosmetics.AURA) || novoNoMenu(cat))) {
            previaPetMenu(cat, x, y, w, areaH, cx, pe, ms);
        } else if (mc.thePlayer != null) {
            Map<String, String> pv = UmbraCosmetics.copiaMeus();
            if (selecionado != null && !cat.equals(CAPAS) && !cat.equals(PELES)) {
                if (selecionado.isEmpty()) pv.remove(cat);
                else pv.put(cat, UmbraCosmetics.montarValor(cat, selecionado));
            }
            UmbraCosmetics.previa = pv;
            tesoura(x + 2, y + 2, w - 4, areaH + 6);
            jogador(cx, pe - 6, Math.min(areaH * 0.44f, w * 0.5f), giro);
            semTesoura();
            UmbraCosmetics.previa = null;
        } else {
            UFont.REGULAR.center("Entre em um mundo", cx, y + areaH / 2f - 10, 14, CINZA);
            UFont.REGULAR.center("para ver a prévia", cx, y + areaH / 2f + 8, 14, CINZA);
        }
        anel(cx, pe - 4, w * 0.36f, 13, 0xDDFFD36B, false);
        anel(cx, y + areaH * 0.5f, w * 0.42f, 20, 0x88FFD36B, false);
        float[][] br = {{0.12f, 0.1f}, {0.85f, 0.08f}, {0.92f, 0.4f}, {0.07f, 0.52f}, {0.9f, 0.7f}, {0.15f, 0.82f}, {0.5f, 0.05f}};
        for (int i = 0; i < br.length; i++) {
            float a = (float) (0.5 + 0.5 * Math.sin(ms / 400.0 + i * 1.7));
            float s = 8 + 7 * a;
            Draw.icon("sparkle", x + br[i][0] * w - s / 2f, y + br[i][1] * areaH - s / 2f, s, Draw.alpha(ROXO_CLARO, 0.3f + 0.7f * a));
        }

        // nome + raridade
        float iy = y + areaH + 4;
        if (selecionado != null && !selecionado.isEmpty()) {
            UFont.SEMIBOLD.center(UFont.SEMIBOLD.trim(nomeDe(cat, selecionado), 15, w - 20), cx, iy, 15, TEXTO);
            if (cat.equals(PELES)) {
                UFont.MEDIUM.center("Quem usa UMBRA vê", cx, iy + 18, 12, ROXO_CLARO);
            } else {
                int r = rar(cat, selecionado);
                UFont.MEDIUM.center(RAR_NOME[r], cx, iy + 18, 12, RAR_COR[r]);
            }
        } else {
            UFont.MEDIUM.center("Nenhum", cx, iy + 8, 14, CINZA);
        }

        // cores / tamanho
        float oy = iy + 38;
        barW = 0;
        if (cat.equals(PELES)) {
            if (selecionado != null && !selecionado.isEmpty()) {
                boolean fino = Umbra.skins().slim(selecionado);
                float pw2 = (w - 30) / 2f;
                pilulaEscolha(x + 12, oy - 3, pw2, "Braço clássico", !fino);
                pilulaEscolha(x + 18 + pw2, oy - 3, pw2, "Braço fino", fino);
            }
        } else if (!cat.equals(CAPAS)) {
            String est = selecionado == null ? "" : selecionado;
            if (UmbraCosmetics.temCoresProprias(cat, est)) {
                UFont.REGULAR.center("Cores do próprio desenho", cx, oy + 3, 12, APAGADO);
            } else {
                String corAtual = UmbraCosmetics.corEscolhida(cat);
                float s = 15, g = 4, total = UmbraCosmetics.CORES.length * (s + g) - g, sx = cx - total / 2f;
                for (int i = 0; i < UmbraCosmetics.CORES.length; i++) {
                    String c = UmbraCosmetics.CORES[i];
                    float px = sx + i * (s + g);
                    if (c.equals(corAtual)) Draw.round(px - 2, oy - 2, s + 4, s + 4, 5, 0xFFFFFFFF);
                    Draw.round(px, oy, s, s, 4, 0xFF000000 | UmbraCosmetics.swatch(c));
                }
            }
            if (UmbraCosmetics.temTamanho(cat) && !UmbraCosmetics.meu(cat).isEmpty()) {
                float sy = oy + 22;
                UFont.MEDIUM.draw("Tamanho", x + 14, sy, 12, ROXO_CLARO);
                barX = x + 70; barY = sy + 1; barW = w - 122;
                barCat = cat;
                int tam = UmbraCosmetics.tamanho(cat);
                float f = (tam - UmbraCosmetics.TAM_MIN) / (float) (UmbraCosmetics.TAM_MAX - UmbraCosmetics.TAM_MIN);
                Draw.round(barX, barY + 4, barW, 5, 2.5f, 0xFF29261D);
                Draw.round(barX, barY + 4, barW * f, 5, 2.5f, ROXO);
                Draw.circle(barX + barW * f, barY + 6.5f, 6, 0xFFFFFFFF);
                UFont.MEDIUM.draw(tam + "%", barX + barW + 8, sy, 12, TEXTO);
            }
        }

        // Outros ON/OFF e Remover tudo
        float by = y + h - 48, bw = (w - 30) / 2f;
        boolean outros = UmbraCosmetics.mostrandoOutros();
        pilulaPequena(x + 12, by - 28, bw, "Outros: " + (outros ? "ON" : "OFF"), outros ? 0xFF3DDC84 : 0xFFFF5A6A);
        pilulaPequena(x + 18 + bw, by - 28, bw, "Remover tudo", 0xFFFF8A9A);

        // Equipar / Desequipar
        boolean podeEquipar = selecionado != null && !selecionado.equals(equipadoId(cat) == null ? "" : equipadoId(cat));
        boolean emE = in(mxv, myv, x + 12, by, bw, 36);
        if (podeEquipar) Draw.glow(x + 12, by, bw, 36, 8, 0x55FFC53D);
        Draw.panel(x + 12, by, bw, 36, 10, podeEquipar ? (emE ? 0xFFFFCC55 : 0xFFE0AB2F) : 0xFF2C271E, 0xFFFFD36B);
        botaoConteudo(x + 12, by, bw, "check", "Equipar", 0xFFFFFFFF);
        boolean temEq = equipado(cat), emD = in(mxv, myv, x + 18 + bw, by, bw, 36);
        Draw.panel(x + 18 + bw, by, bw, 36, 10, emD && temEq ? 0xFF252016 : 0xFF16140E, temEq ? 0xFF80704A : 0xFF2F2B22);
        botaoConteudo(x + 18 + bw, by, bw, "refresh", "Desequipar", temEq ? TEXTO : APAGADO);
    }

    /** icone + texto centralizados no botao */
    private static void botaoConteudo(float x, float y, float w, String icone, String texto, int cor) {
        float tam = 13;
        float tw = UFont.MEDIUM.width(texto, tam);
        while (tw + 20 > w - 10 && tam > 9) { tam -= 1; tw = UFont.MEDIUM.width(texto, tam); }
        float total = 14 + 6 + tw, sx = x + (w - total) / 2f;
        Draw.icon(icone, sx, y + 11, 14, cor);
        UFont.MEDIUM.middle(texto, sx + 20, y + 18, tam, cor);
    }

    // ---------------- direita ----------------
    private static float dirX() { return L + prevW + 14; }

    private static void painelDireito() {
        float x = dirX(), y = T, w = L + Wd - x, h = Ht;
        Draw.panel(x, y, w, h, 12, 0xFF13110C, 0xFF665222);
        Draw.moldura(x, y, w, h, 12);
        Draw.divisor(x + 16, y + 61, w - 32, 0x77F2C94C);

        // cabecalho
        Draw.icon("shirt", x + 18, y + 16, 36, ROXO_CLARO);
        float sw = Math.min(210, w * 0.28f), sx = x + w - sw - 16, sy = y + 20;
        UFont.SEMIBOLD.draw("Cosmetics", x + 64, y + 14, 22, 0xFFFFFFFF);
        UFont.REGULAR.draw(UFont.REGULAR.trim("Personalize seu personagem com estilos únicos!", 12, sx - 126 - (x + 64) - 12),
                x + 64, y + 41, 12, CINZA);
        // guarda-roupa
        float gbx = sx - 126, gby = sy;
        boolean gem = in(mxv, myv, gbx, gby, 118, 30);
        Draw.panel(gbx, gby, 118, 30, 15, gem ? 0xFF2A2417 : 0xFF0F0D09, gem ? 0xFFFFD36B : 0xFF5E4E2A);
        Draw.icon("shirt", gbx + 12, gby + 8, 14, 0xFFFFD36B);
        UFont.MEDIUM.middle("Guarda-roupa", gbx + 32, gby + 15, 10.5f, TEXTO);
        Draw.panel(sx, sy, sw, 30, 15, 0xFF0F0D09, buscaAtiva ? ROXO : 0xFF5E4E2A);
        Draw.icon("search", sx + 12, sy + 8, 14, CINZA);
        String t = busca.isEmpty() && !buscaAtiva ? "Pesquisar cosméticos..." :
                busca + (buscaAtiva && (System.currentTimeMillis() / 500) % 2 == 0 ? "|" : "");
        UFont.REGULAR.draw(UFont.REGULAR.trim(t, 12, sw - 44), sx + 34, sy + 9, 12, busca.isEmpty() && !buscaAtiva ? APAGADO : TEXTO);

        // categorias
        float py = y + 66, pg = 6, pw = (w - 32 - pg * (ABAS.length - 1)) / ABAS.length;
        boolean todosIcones = true;
        for (String a2 : ABAS) if (18 + UFont.MEDIUM.width(NOME.get(a2), 12) + 12 > pw) todosIcones = false;
        for (int i = 0; i < ABAS.length; i++) {
            float px = x + 16 + i * (pw + pg);
            boolean sel = aba == i, em = in(mxv, myv, px, py, pw, 32);
            if (sel) {
                Draw.glow(px, py, pw, 32, 6, 0x55FFC53D);
                Draw.panel(px, py, pw, 32, 16, 0xFFE0AB2F, 0xFFFFD36B);
            } else {
                Draw.panel(px, py, pw, 32, 16, em ? 0xFF252016 : 0xFF18160F, 0xFF342C19);
            }
            String nome = NOME.get(ABAS[i]);
            float fs = Math.max(9f, Math.min(12f, 12f * (pw - 14) / UFont.MEDIUM.width(nome, 12)));
            float tw = UFont.MEDIUM.width(nome, fs), total = 18 + tw;
            boolean cabeIcone = todosIcones;
            float ix = px + (pw - (cabeIcone ? total : tw)) / 2f;
            if (cabeIcone) {
                Draw.icon(ICONE.get(ABAS[i]), ix, py + 9, 14, sel ? 0xFF1A1408 : ROXO_CLARO);
                ix += 18;
            }
            UFont.MEDIUM.middle(nome, ix, py + 16, fs, sel ? 0xFF1A1408 : TEXTO);
            if (equipado(ABAS[i]) && !sel) Draw.circle(px + pw - 10, py + 9, 3, 0xFF3DDC84);
        }

        // grade
        gx = x + 16; gy = py + 42; gw = w - 32 - 8; gh = y + h - 12 - gy - (cat0().equals(PELES) ? 40 : 0);
        int cols = 5;
        cw = (gw - GAP * (cols - 1)) / cols;
        ch = cw * 0.92f + 22;
        List<String[]> itens = itensFiltrados();
        int linhas = (itens.size() + cols - 1) / cols;
        scrollMax = Math.max(0, linhas * (ch + GAP) - GAP - gh);
        scroll = Math.max(0, Math.min(scroll, scrollMax));

        String cat = ABAS[aba];
        String eq = equipadoId(cat);
        if (eq == null) eq = "";
        for (int i = 0; i < itens.size(); i++) {
            String[] it = itens.get(i);
            float cx = gx + (i % cols) * (cw + GAP), cy = gy + (i / cols) * (ch + GAP) - scroll;
            if (cy + ch < gy || cy > gy + gh) continue;
            tesoura(gx - 4, gy, gw + 8, gh);
            boolean sel = it[0].equals(selecionado), isEq = it[0].equals(eq);
            boolean em = in(mxv, myv, cx, cy, cw, ch) && in(mxv, myv, gx, gy, gw, gh);
            if (sel) Draw.glow(cx, cy, cw, ch, 8, 0x66FFC53D);
            Draw.panel(cx, cy, cw, ch, 10, em && !sel ? 0xFF231F15 : CARTAO, sel ? 0xFFFFE5A8 : (em ? 0xFF786434 : BORDA));

            // imagem do item (recortada no cartao)
            float ih = ch - 24;
            tesouraDentro(cx + 2, cy + 2, cw - 4, ih - 2);
            imagem(cat, it[0], cx, cy, cw, ih, em);
            tesoura(gx - 4, gy, gw + 8, gh);

            String nome = UFont.MEDIUM.trim(it[1], 12, cw - 10);
            UFont.MEDIUM.center(nome, cx + cw / 2f, cy + ch - (isEq ? 31 : 20), 12, TEXTO);
            if (isEq && !it[0].isEmpty()) {
                float tw = UFont.MEDIUM.width("Equipado", 11) + 14;
                Draw.round(cx + (cw - tw) / 2f, cy + ch - 16, tw, 14, 5, 0xFFE0AB2F);
                UFont.MEDIUM.center("Equipado", cx + cw / 2f, cy + ch - 14, 11, 0xFFFFFFFF);
                Draw.circle(cx + cw - 13, cy + 13, 9, 0xFFFFD36B);
                Draw.icon("check", cx + cw - 19, cy + 7, 12, 0xFFFFFFFF);
            }
        }
        semTesoura();
        if (scrollMax > 0) {
            float bh = Math.max(24, gh * gh / (gh + scrollMax)), by = gy + (gh - bh) * (scroll / scrollMax);
            Draw.round(gx + gw + 3, by, 4, bh, 2, 0xFFE0AB2F);
        }

        // skins: adicionar / abrir pasta / recarregar
        if (cat.equals(PELES)) {
            // skin nova adicionada pelo botao: ja vem equipada, entao deixa ela selecionada na lista
            int v = Umbra.skins().version();
            if (v != versaoPele) { versaoPele = v; selecionado = Umbra.skins().selectedId(); }
            String m = Umbra.skins().takeMessage();
            if (m != null) { aviso = traduzir(m); avisoAte = System.currentTimeMillis() + 6000; }
            float by2 = y + h - 44;
            boolean escolhendo = Umbra.skins().picking();
            botaoRodape(x + 16, by2, 142, "plus", escolhendo ? "Escolhendo..." : "Adicionar skin", true);
            botaoRodape(x + 164, by2, 112, "file", "Abrir pasta", false);
            botaoRodape(x + 282, by2, 112, "refresh", "Recarregar", false);
            float tx = x + 406, tl = x + w - 16 - tx;
            if (System.currentTimeMillis() < avisoAte) {
                String[] l2 = duasLinhas(aviso, tl);
                UFont.MEDIUM.draw(l2[0], tx, by2 + (l2[1].isEmpty() ? 10 : 3), 11, ROXO_CLARO);
                UFont.MEDIUM.draw(l2[1], tx, by2 + 17, 11, ROXO_CLARO);
            } else {
                UFont.REGULAR.draw(UFont.REGULAR.trim("PNG 64x64 ou 64x32", 11, tl), tx, by2 + 3, 11, APAGADO);
                UFont.REGULAR.draw(UFont.REGULAR.trim("Quem usa UMBRA vê", 11, tl), tx, by2 + 17, 11, APAGADO);
            }
        }

        // capas: abrir pasta / recarregar
        if (cat.equals(CAPAS)) {
            float bw2 = 110, by2 = y + h - 4;
            UFont.REGULAR.draw("Capas próprias: PNG 64x32 na pasta config/umbra/capes", x + 16, by2 - 2, 11, APAGADO);
        }
    }

    private static String cat0() {
        return ABAS[aba];
    }

    private static String traduzir(String m) {
        if (m.startsWith("Skin added")) return "Skin adicionada e equipada!";
        if (m.startsWith("Couldn't open")) return "Não abriu a janela. Use Abrir pasta.";
        if (m.startsWith("Not a skin")) return "Não é skin. Use PNG 64x64.";
        return m;
    }

    /** quebra o texto em ate duas linhas que cabem na largura */
    private static String[] duasLinhas(String t, float larg) {
        if (UFont.MEDIUM.width(t, 11) <= larg) return new String[]{t, ""};
        int corte = t.lastIndexOf(' ');
        while (corte > 0 && UFont.MEDIUM.width(t.substring(0, corte), 11) > larg) corte = t.lastIndexOf(' ', corte - 1);
        if (corte <= 0) return new String[]{UFont.MEDIUM.trim(t, 11, larg), ""};
        return new String[]{t.substring(0, corte), UFont.MEDIUM.trim(t.substring(corte + 1), 11, larg)};
    }

    private static String aviso = "";
    private static int versaoPele = -1;
    private static long avisoAte = 0;

    private static void pilulaEscolha(float x, float y, float w, String t, boolean sel) {
        boolean em = in(mxv, myv, x, y, w, 20);
        Draw.panel(x, y, w, 20, 10, sel ? 0xFFE0AB2F : (em ? 0xFF252016 : 0xFF16140E), sel ? 0xFFFFD36B : 0xFF5E4E2A);
        UFont.MEDIUM.center(t, x + w / 2f, y + 5, 11, sel ? 0xFFFFFFFF : TEXTO);
    }

    private static void botaoRodape(float x, float y, float w, String icone, String t, boolean destaque) {
        boolean em = in(mxv, myv, x, y, w, 32);
        if (destaque) Draw.panel(x, y, w, 32, 10, em ? 0xFFFFCC55 : 0xFFE0AB2F, 0xFFFFD36B);
        else Draw.panel(x, y, w, 32, 10, em ? 0xFF252016 : 0xFF18160F, 0xFF5E4E2A);
        float tw = UFont.MEDIUM.width(t, 12), sx = x + (w - tw - 20) / 2f;
        Draw.icon(icone, sx, y + 9, 14, destaque ? 0xFFFFFFFF : ROXO_CLARO);
        UFont.MEDIUM.middle(t, sx + 20, y + 16, 12, 0xFFFFFFFF);
    }

    // ---------- skins: boneco 3D ----------
    private static float giroPele = 28f, inclPele = 10f, ultimoY;
    private static boolean animando = false;

    /** asas, chapeus e maos novos tem previa propria no menu (sem mundo) */
    private static boolean novoNoMenu(String cat) {
        if (!cat.equals(UmbraCosmetics.WINGS) && !cat.equals(UmbraCosmetics.HAT) && !cat.equals(UmbraCosmetics.GLOVES)) return false;
        String id = selecionado != null ? selecionado : UmbraCosmetics.estilo(UmbraCosmetics.meu(cat));
        return CosmeticosUmbra.existe(id);
    }

    /** Menu (sem mundo): boneco 3D da sua skin com o pet escolhido do lado. Arrasta para girar. */
    private static void previaPetMenu(String cat, float x, float y, float w, float areaH, float cx, float pe, long ms) {
        String pet = selecionado != null ? selecionado : UmbraCosmetics.estilo(UmbraCosmetics.meu(cat));
        boolean ehAura = cat.equals(UmbraCosmetics.AURA);
        ResourceLocation tex = Umbra.skins().selfTexture();
        boolean fino = Umbra.skins().selfSlim();
        if (tex == null) {
            tex = BonecoSkin.skinDaConta();
            fino = BonecoSkin.contaFina();
        }
        final ResourceLocation skin = tex;
        final boolean braco = fino;
        String capaId = UmbraCapes.selecionada();
        final ResourceLocation capa = capaId == null || capaId.isEmpty() ? null : UmbraCapes.textura(capaId);
        float ph = Math.min(areaH * 0.5f, w * 0.62f);
        final float fx = cx, fpe = pe - 26, fph = ph;
        tesoura(x + 2, y + 2, w - 4, areaH + 6);
        final float tt = ms / 1000f;
        final boolean ecos = ehAura && "ecos".equals(pet);
        Runnable boneco = () -> {
            if (skin == null) return;
            if (ecos) BonecoSkin.fantasmas(skin, braco, fx, fpe, fph, giroPele, inclPele, tt, true);
            BonecoSkin.desenhar(skin, braco, capa, fx, fpe, fph, giroPele, inclPele, BonecoSkin.Pose.parado());
            if (ecos) BonecoSkin.fantasmas(skin, braco, fx, fpe, fph, giroPele, inclPele, tt, false);
        };
        boolean novo = CosmeticosUmbra.existe(pet);
        float esc = cat.equals(UmbraCosmetics.PET) ? UmbraCosmetics.tamanho(UmbraCosmetics.PET) / 100f
                : cat.equals(UmbraCosmetics.WINGS) ? UmbraCosmetics.tamanho(UmbraCosmetics.WINGS) / 100f : 1f;
        if (novo || (PetsUmbra.existe(pet) && (!ehAura || AurasUmbra.existe(pet))))
            PetsUmbra.cena(pet, fx, fpe, fph, giroPele, inclPele, ms / 1000f, boneco, esc);
        else boneco.run();
        semTesoura();
        UFont.REGULAR.center("Arraste para girar", cx, y + 12, 11, APAGADO);
    }

    /** Boneco 3D da skin escolhida (ou da sua skin normal), com a sua capa. Arrasta para girar. */
    private static void previaPele(float x, float y, float w, float areaH, float cx, float pe, long ms) {
        Minecraft mc = Minecraft.getMinecraft();
        ResourceLocation tex;
        boolean fino;
        if (selecionado != null && !selecionado.isEmpty()) {
            tex = Umbra.skins().texture(selecionado);
            fino = Umbra.skins().slim(selecionado);
        } else if (mc.thePlayer != null) {
            Umbra.skins().setPreview(""); // a skin normal, sem a do UMBRA por cima
            try {
                tex = mc.thePlayer.getLocationSkin();
                fino = "slim".equals(mc.thePlayer.getSkinType());
            } finally {
                Umbra.skins().setPreview(null);
            }
        } else {
            tex = BonecoSkin.skinDaConta();
            fino = BonecoSkin.contaFina();
        }
        String capaId = UmbraCapes.selecionada();
        ResourceLocation capa = capaId == null || capaId.isEmpty() ? null : UmbraCapes.textura(capaId);
        float ph = Math.min(areaH * 0.7f, w * 1.0f);
        if (tex == null) {
            UFont.REGULAR.center("Carregando sua skin...", cx, y + areaH / 2f - 6, 13, CINZA);
        } else {
            tesoura(x + 2, y + 2, w - 4, areaH + 6);
            BonecoSkin.desenhar(tex, fino, capa, cx, pe - 12, ph, giroPele, inclPele,
                    animando ? BonecoSkin.Pose.andando(ms / 1000.0 * 5.5) : BonecoSkin.Pose.parado());
            semTesoura();
        }
        // dica e botao de animacao
        UFont.REGULAR.center("Arraste para girar", cx, y + 12, 11, APAGADO);
        float bx = x + w - 34, by = y + 8;
        boolean em = in(mxv, myv, bx, by, 24, 24);
        Draw.panel(bx, by, 24, 24, 12, animando ? 0xFFE0AB2F : (em ? 0xFF252016 : 0xFF18160F), animando ? 0xFFFFD36B : 0xFF5E4E2A);
        Draw.icon("run", bx + 5, by + 5, 14, animando ? 0xFFFFFFFF : ROXO_CLARO);
    }

    private static void pilulaPequena(float x, float y, float w, String t, int cor) {
        boolean em = in(mxv, myv, x, y, w, 18);
        Draw.panel(x, y, w, 18, 9, em ? 0xFF252016 : 0xFF16140E, 0xFF5E4E2A);
        UFont.MEDIUM.center(t, x + w / 2f, y + 4, 11, cor);
    }

    /** imagem do cartao */
    private static void imagem(String cat, String id, float x, float y, float w, float h, boolean em) {
        float cx = x + w / 2f;
        if (id.isEmpty()) {
            Draw.icon("close", cx - 18, y + h / 2f - 16, 36, 0xFFA69B80);
            return;
        }
        if (cat.equals(CAPAS)) {
            capa(id, cx, y + 10, h * 0.48f, h * 0.78f);
            return;
        }
        if (cat.equals(PELES)) {
            ResourceLocation tex = Umbra.skins().texture(id);
            if (tex == null) { Draw.icon("user", cx - 20, y + h / 2f - 22, 40, 0xFFA69B80); return; }
            float ph = h * 0.8f;
            float ang = 28f + (em ? (System.currentTimeMillis() % 6000) / 6000f * 360f : 0f);
            BonecoSkin.desenhar(tex, Umbra.skins().slim(id), null, cx, y + (h + ph) / 2f + 1, ph, ang, 10f, BonecoSkin.Pose.parado());
            return;
        }
        if (cat.equals(UmbraCosmetics.WINGS)) {
            LayerUmbraCosmetics.AsaDesenhada a = LayerUmbraCosmetics.asaDesenhada(id);
            if (a != null && LayerUmbraCosmetics.carregar(a)) {
                float ah = h * 0.78f, aw = ah * a.proporcao;
                if (aw * 2 > w - 10) { aw = (w - 10) / 2f; ah = aw / a.proporcao; }
                float ay = y + (h - ah) / 2f + 2;
                textura(a.tex, cx - aw, ay, aw, ah, false);
                textura(a.tex, cx, ay, aw, ah, true);
                return;
            }
        }
        if (cat.equals(UmbraCosmetics.AURA) && AurasUmbra.existe(id)) {
            cartaoAura(id, x, y, w, h, em);
            return;
        }
        if (CosmeticosUmbra.existe(id)) {
            cartaoNovo(cat, id, x, y, w, h, em);
            return;
        }
        if (cat.equals(UmbraCosmetics.PET) && PetsUmbra.existe(id)) {
            long agora = System.currentTimeMillis();
            float ang = em ? (agora % 7000) / 7000f * 360f : 0f;
            PetsUmbra.cartao(id, x + 4, y + 2, w - 8, h - 4, ang, agora / 1000f, em);
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) {
            Draw.icon(ICONE.get(cat), cx - 20, y + h / 2f - 22, 40, ROXO_CLARO);
            return;
        }
        Map<String, String> so = new HashMap<String, String>();
        so.put(cat, UmbraCosmetics.montarValor(cat, id));
        UmbraCosmetics.previa = so;
        boolean costas = cat.equals(UmbraCosmetics.WINGS) || (cat.equals(UmbraCosmetics.ACC) && id.equals("backpack"));
        float ang = (costas ? 200f : 330f) + (em ? (System.currentTimeMillis() % 6000) / 6000f * 360f : 0f);
        float esc, pe;
        boolean cabeca = cat.equals(UmbraCosmetics.HAT);
        boolean rosto = cat.equals(UmbraCosmetics.ACC) && !id.equals("backpack") && !id.equals("scarf");
        if (cabeca) { esc = h / 1.2f; pe = y + 0.04f * h + 2.5f * esc; }
        else if (rosto) { esc = h / 0.9f; pe = y + 0.08f * h + 2.0f * esc; }
        else if (cat.equals(UmbraCosmetics.WINGS)) { esc = h / 2.6f; pe = y + h * 0.97f; }
        else if (cat.equals(UmbraCosmetics.GLOVES)) { esc = h / 1.3f; pe = y + 0.05f * h + 1.6f * esc; }
        else if (cat.equals(UmbraCosmetics.ACC)) { esc = h / 1.6f; pe = y + 0.05f * h + 1.6f * esc; }
        else if (cat.equals(UmbraCosmetics.PET)) { esc = Math.min(h / 2.4f, w / 3.0f); pe = y + h * 0.93f; }
        else { esc = h / 2.4f; pe = y + h * 0.93f; }
        jogador(cx, pe, esc, ang);
        UmbraCosmetics.previa = null;
    }

    /** cartao das asas, chapeus e maos novos: bonequinho com a sua skin, enquadrado no lugar do item */
    private static void cartaoNovo(String cat, String id, float x, float y, float w, float h, boolean em) {
        ResourceLocation tex = Umbra.skins().selfTexture();
        boolean fino = Umbra.skins().selfSlim();
        if (tex == null) {
            tex = BonecoSkin.skinDaConta();
            fino = BonecoSkin.contaFina();
        }
        long agora = System.currentTimeMillis();
        boolean asas = cat.equals(UmbraCosmetics.WINGS), chapeu = cat.equals(UmbraCosmetics.HAT);
        final float ang = (asas ? 200f : (chapeu ? 25f : 30f)) + (em ? (agora % 7000) / 7000f * 360f : 0f);
        final float ph, pe, cx = x + w / 2f;
        if (asas) { ph = Math.min(h * 0.56f, w * 0.5f); pe = y + h * 0.84f; }
        else if (chapeu) { ph = Math.min(h * 1.2f, w * 1.45f); pe = y + h * 0.5f + 33f / 32f * ph; }
        else { ph = Math.min(h * 1.05f, w * 1.35f); pe = y + h * 0.5f + 11.5f / 32f * ph; }
        final ResourceLocation skin = tex;
        final boolean braco = fino;
        float[] antes = recorte;
        tesouraDentro(x + 2, y + 2, w - 4, h - 4);
        Runnable boneco = () -> {
            if (skin != null) BonecoSkin.desenhar(skin, braco, null, cx, pe, ph, ang, 8f, BonecoSkin.Pose.parado());
        };
        PetsUmbra.cena(id, cx, pe, ph, ang, 8f, agora / 1000f, boneco, 1f);
        if (antes != null) aplicar(antes[0], antes[1], antes[2], antes[3]);
        else GL11.glDisable(GL11.GL_SCISSOR_TEST);
        Draw.begin();
    }

    /** cartao de aura: bonequinho com a sua skin e a aura em volta (gira quando o mouse esta em cima) */
    private static void cartaoAura(String id, float x, float y, float w, float h, boolean em) {
        ResourceLocation tex = Umbra.skins().selfTexture();
        boolean fino = Umbra.skins().selfSlim();
        if (tex == null) {
            tex = BonecoSkin.skinDaConta();
            fino = BonecoSkin.contaFina();
        }
        long agora = System.currentTimeMillis();
        final float ang = 25f + (em ? (agora % 7000) / 7000f * 360f : 0f);
        final float ph = Math.min(h * 0.5f, w * 0.55f), cx = x + w / 2f, pe = y + h * 0.82f;
        final ResourceLocation skin = tex;
        final boolean braco = fino;
        float[] antes = recorte;
        tesouraDentro(x + 2, y + 2, w - 4, h - 4);
        final float tt = agora / 1000f;
        final boolean ecos = id.equals("ecos");
        Runnable boneco = () -> {
            if (skin == null) return;
            if (ecos) BonecoSkin.fantasmas(skin, braco, cx, pe, ph, ang, 8f, tt, true);
            BonecoSkin.desenhar(skin, braco, null, cx, pe, ph, ang, 8f, BonecoSkin.Pose.parado());
            if (ecos) BonecoSkin.fantasmas(skin, braco, cx, pe, ph, ang, 8f, tt, false);
        };
        PetsUmbra.cena(id, cx, pe, ph, ang, 8f, tt, boneco, 1f);
        if (antes != null) aplicar(antes[0], antes[1], antes[2], antes[3]);
        else GL11.glDisable(GL11.GL_SCISSOR_TEST);
        Draw.begin();
    }

    private static void textura(ResourceLocation tex, float x, float y, float w, float h, boolean espelhar) {
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.color(1f, 1f, 1f, 1f);
        Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
        Tessellator t = Tessellator.getInstance();
        WorldRenderer wr = t.getWorldRenderer();
        float u0 = espelhar ? 1 : 0, u1 = espelhar ? 0 : 1;
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        wr.pos(x, y + h, 0).tex(u0, 1).endVertex();
        wr.pos(x + w, y + h, 0).tex(u1, 1).endVertex();
        wr.pos(x + w, y, 0).tex(u1, 0).endVertex();
        wr.pos(x, y, 0).tex(u0, 0).endVertex();
        t.draw();
        Draw.begin();
    }

    private static void capa(String id, float cx, float y, float w, float h) {
        ResourceLocation tex = UmbraCapes.textura(id);
        if (tex == null) return;
        GlStateManager.enableTexture2D();
        GlStateManager.color(1f, 1f, 1f, 1f);
        Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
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

    private static void jogador(float x, float y, float escala, float yaw) {
        Minecraft mc = Minecraft.getMinecraft();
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
        GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);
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

    private static void anel(float cx, float cy, float rx, float ry, int cor, boolean tras) {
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
            float br = (float) (0.55 + 0.45 * Math.sin(ang * 3 + desl));
            wr.pos(cx + Math.cos(ang) * rx, cy + Math.sin(ang) * ry, 0).color(r, g, b, a * br).endVertex();
        }
        t.draw();
        GL11.glLineWidth(1f);
        Draw.begin();
    }

    // ---------- recorte (scissor) em unidades virtuais ----------
    private static float[] recorte = null;

    private static void tesoura(float x, float y, float w, float h) {
        recorte = new float[]{x, y, w, h};
        aplicar(x, y, w, h);
    }

    /** recorte dentro do recorte atual (intersecao) */
    private static void tesouraDentro(float x, float y, float w, float h) {
        if (recorte != null) {
            float x0 = Math.max(x, recorte[0]), y0 = Math.max(y, recorte[1]);
            float x1 = Math.min(x + w, recorte[0] + recorte[2]), y1 = Math.min(y + h, recorte[1] + recorte[3]);
            aplicar(x0, y0, Math.max(0, x1 - x0), Math.max(0, y1 - y0));
        } else aplicar(x, y, w, h);
    }

    private static void aplicar(float x, float y, float w, float h) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (x * k), (int) (telaH - (y + h) * k), Math.max(0, (int) (w * k)), Math.max(0, (int) (h * k)));
    }

    private static void semTesoura() {
        recorte = null;
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    // ---------- dados ----------
    private static List<String[]> itens(String cat) {
        List<String[]> l = new ArrayList<String[]>();
        l.add(new String[]{"", "None"});
        if (cat.equals(CAPAS)) l.addAll(UmbraCapes.lista());
        else if (cat.equals(PELES)) {
            l.get(0)[1] = "Normal";
            for (String f : Umbra.skins().files()) l.add(new String[]{f, f.replaceAll("\\.[^.]*$", "")});
        } else for (String[] e : UmbraCosmetics.ESTILOS.get(cat)) l.add(e);
        return l;
    }

    private static List<String[]> itensFiltrados() {
        List<String[]> out = new ArrayList<String[]>();
        String b = busca.trim().toLowerCase();
        for (String[] it : itens(ABAS[aba])) if (b.isEmpty() || it[1].toLowerCase().contains(b)) out.add(it);
        return out;
    }

    private static String nomeDe(String cat, String id) {
        for (String[] it : itens(cat)) if (it[0].equals(id)) return it[1];
        return id;
    }

    private static String equipadoId(String cat) {
        if (cat.equals(CAPAS)) return UmbraCapes.selecionada();
        if (cat.equals(PELES)) return Umbra.skins().selectedId();
        return UmbraCosmetics.estilo(UmbraCosmetics.meu(cat));
    }

    private static boolean equipado(String cat) {
        String e = equipadoId(cat);
        return e != null && !e.isEmpty();
    }

    private static void selecionarEquipado() {
        String e = equipadoId(ABAS[aba]);
        selecionado = e == null ? "" : e;
    }

    // ==================================================================
    /** clique na area da aba. true = foi nosso (nao passa para o UMBRA) */
    public static boolean clicar(float x, float y, int botao) {
        if (botao != 0 || !in(x, y, L, T, Wd, Ht)) { buscaAtiva = false; return false; }
        String cat = ABAS[aba];

        // ---- previa / esquerda ----
        boolean asas = cat.equals(UmbraCosmetics.WINGS) && !UmbraCosmetics.meu(cat).isEmpty();
        float h = Ht, w = prevW, areaH = h - (asas ? 172 : 150);
        float by = T + h - 48, bw = (w - 30) / 2f;
        if (in(x, y, L + 12, by, bw, 36)) { equipar(); som(); return true; }
        if (in(x, y, L + 18 + bw, by, bw, 36)) { remover(); som(); return true; }
        if (in(x, y, L + 12, by - 28, bw, 18)) { UmbraCosmetics.alternarOutros(); som(); return true; }
        if (in(x, y, L + 18 + bw, by - 28, bw, 18)) {
            UmbraCosmetics.removerTodos(); UmbraCapes.selecionar(""); Umbra.skins().select(""); selecionarEquipado(); som(); return true;
        }
        if (barW > 0 && in(x, y, barX - 6, barY - 4, barW + 12, 18)) { arrastandoBarra = true; moverBarra(x, false); return true; }
        float oy = T + areaH + 4 + 38;
        if (cat.equals(PELES) && selecionado != null && !selecionado.isEmpty() && in(x, y, L, oy - 3, w, 20)) {
            float pw2 = (w - 30) / 2f;
            if (in(x, y, L + 12, oy - 3, pw2, 20)) { Umbra.skins().setSlim(selecionado, false); som(); return true; }
            if (in(x, y, L + 18 + pw2, oy - 3, pw2, 20)) { Umbra.skins().setSlim(selecionado, true); som(); return true; }
        }
        if (!cat.equals(CAPAS) && !cat.equals(PELES) && in(x, y, L, oy - 3, w, 21)) {
            float s = 15, g = 4, total = UmbraCosmetics.CORES.length * (s + g) - g, sx = L + w / 2f - total / 2f;
            for (int i = 0; i < UmbraCosmetics.CORES.length; i++) {
                if (in(x, y, sx + i * (s + g), oy, s, s)) { UmbraCosmetics.escolherCor(cat, UmbraCosmetics.CORES[i]); som(); return true; }
            }
        }
        if (cat.equals(PELES) && in(x, y, L + w - 34, T + 8, 24, 24)) { animando = !animando; som(); return true; }
        if (in(x, y, L, T, w, areaH)) { girando = true; ultimoX = x; ultimoY = y; return true; }

        // ---- direita ----
        {
            float dx = dirX(), dw = L + Wd - dx, dsw = Math.min(210, dw * 0.28f), dsx = dx + dw - dsw - 16;
            if (in(x, y, dsx - 126, T + 20, 118, 30)) {
                som();
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
                mc.displayGuiScreen(new GuardaRoupaScreen(mc.currentScreen));
                return true;
            }
        }
        float dx = dirX(), dw = L + Wd - dx;
        float sw = Math.min(210, dw * 0.28f), sx = dx + dw - sw - 16, sy = T + 20;
        buscaAtiva = in(x, y, sx, sy, sw, 30);
        if (buscaAtiva) return true;

        float py = T + 66, pg = 6, pw = (dw - 32 - pg * (ABAS.length - 1)) / ABAS.length;
        for (int i = 0; i < ABAS.length; i++) {
            if (in(x, y, dx + 16 + i * (pw + pg), py, pw, 32)) {
                aba = i; scroll = 0; busca = ""; selecionarEquipado(); som(); return true;
            }
        }
        if (cat.equals(PELES)) {
            float by2 = T + Ht - 44;
            if (in(x, y, dx + 16, by2, 142, 32)) { Umbra.skins().pick(); som(); return true; }
            if (in(x, y, dx + 164, by2, 112, 32)) { abrirPasta(Umbra.skins().folder()); som(); return true; }
            if (in(x, y, dx + 282, by2, 112, 32)) { Umbra.skins().reload(); som(); return true; }
        }
        if (in(x, y, gx, gy, gw, gh)) {
            List<String[]> itens = itensFiltrados();
            for (int i = 0; i < itens.size(); i++) {
                float cx = gx + (i % 5) * (cw + GAP), cy = gy + (i / 5) * (ch + GAP) - scroll;
                if (in(x, y, cx, cy, cw, ch)) {
                    String id = itens.get(i)[0];
                    if (id.equals(selecionado)) equipar(); // dois cliques = equipar
                    selecionado = id;
                    som();
                    return true;
                }
            }
        }
        return true;
    }

    public static void arrastar(float x, float y) {
        if (arrastandoBarra) moverBarra(x, false);
        else if (girando && (ABAS[aba].equals(PELES)
                || ((ABAS[aba].equals(UmbraCosmetics.PET) || ABAS[aba].equals(UmbraCosmetics.AURA) || novoNoMenu(ABAS[aba])) && Minecraft.getMinecraft().thePlayer == null))) {
            giroPele += (x - ultimoX) * 1.4f;
            inclPele = Math.max(-35f, Math.min(45f, inclPele + (y - ultimoY) * 0.9f));
            ultimoX = x; ultimoY = y;
        } else if (girando) { giro -= (x - ultimoX) * 1.5f; ultimoX = x; }
    }

    public static void soltar(float x, float y) {
        if (arrastandoBarra) { arrastandoBarra = false; moverBarra(x, true); }
        girando = false;
    }

    public static void rolar(int d) {
        scroll = Math.max(0, Math.min(scrollMax, scroll - Integer.signum(d) * 40));
    }

    /** teclado: so quando a busca esta ativa. true = consumiu */
    public static boolean tecla(char c, int k) {
        if (!buscaAtiva) return false;
        if (k == Keyboard.KEY_ESCAPE || k == Keyboard.KEY_RETURN) buscaAtiva = false;
        else if (k == Keyboard.KEY_BACK) { if (!busca.isEmpty()) busca = busca.substring(0, busca.length() - 1); }
        else if (c >= 32 && busca.length() < 24) busca += c;
        scroll = 0;
        return true;
    }

    private static void moverBarra(float x, boolean enviar) {
        float f = Math.max(0f, Math.min(1f, (x - barX) / barW));
        UmbraCosmetics.escolherTamanho(barCat, Math.round(UmbraCosmetics.TAM_MIN + f * (UmbraCosmetics.TAM_MAX - UmbraCosmetics.TAM_MIN)), enviar);
    }

    private static void equipar() {
        if (selecionado == null) return;
        String cat = ABAS[aba];
        if (cat.equals(CAPAS)) UmbraCapes.selecionar(selecionado);
        else if (cat.equals(PELES)) Umbra.skins().select(selecionado);
        else UmbraCosmetics.escolherEstilo(cat, selecionado);
    }

    private static void remover() {
        String cat = ABAS[aba];
        if (cat.equals(CAPAS)) UmbraCapes.selecionar("");
        else if (cat.equals(PELES)) Umbra.skins().select("");
        else UmbraCosmetics.escolherEstilo(cat, "");
        selecionado = "";
    }

    private static void som() {
        Minecraft.getMinecraft().getSoundHandler().playSound(net.minecraft.client.audio.PositionedSoundRecord.create(
                new ResourceLocation("gui.button.press"), 1.0F));
    }

    /** abre a pasta de capas proprias */
    public static void abrirPastaCapas() {
        abrirPasta(new File(com.umbra.Umbra.configDir(), "capes"));
    }

    private static void abrirPasta(File f) {
        try {
            f.mkdirs();
            Desktop.getDesktop().open(f);
        } catch (Throwable ignored) {
            try {
                org.lwjgl.Sys.openURL(f.toURI().toString());
            } catch (Throwable ignored2) {
            }
        }
    }
}
