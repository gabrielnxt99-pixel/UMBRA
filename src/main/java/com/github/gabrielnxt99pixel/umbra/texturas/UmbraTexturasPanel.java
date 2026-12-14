package com.github.gabrielnxt99pixel.umbra.texturas;

import com.github.gabrielnxt99pixel.umbra.cosmetics.BonecoSkin;
import com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturas.Conjunto;
import com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturas.Variante;
import com.umbra.Umbra;
import com.umbra.render.Draw;
import com.umbra.render.UFont;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * Conteudo da aba "Textures" (mesmo lugar e estilo da aba Cosmetics).
 * Esquerda: previa grande da variante (na Armadura, o boneco 3D vestindo) + Equipar/Remover.
 * Direita: titulo, busca, sub-abas e a grade de variantes em paginas.
 * Nada pesado por frame: a lista filtrada e os nomes cortados so sao refeitos quando algo muda.
 */
public final class UmbraTexturasPanel {

    private static final int OURO = 0xFFFFC53D, OURO_CLARO = 0xFFFFD36B, CARTAO = 0xFF18160F, BORDA = 0xFF342C19,
            TEXTO = 0xFFFFF9EC, CINZA = 0xFFB8AC90, APAGADO = 0xFF867A5F, ESCURO = 0xFF1A1408;
    /** cor do liquido nos cartoes da Pocao (pocao de cura) */
    private static final int COR_POCAO = 0xFFF82423;
    private static final String[] PECAS = {"Conjunto", "Capacete", "Peitoral", "Calça", "Botas"};
    private static final int[] PECAS_BITS = {BonecoSkin.CONJUNTO, BonecoSkin.CAPACETE, BonecoSkin.PEITORAL, BonecoSkin.CALCA, BonecoSkin.BOTAS};
    private static final float GAP = 10;
    /** aba extra depois das categorias: Conjunto (um texture pack inteiro de uma vez) */
    private static final int CONJ = UmbraTexturas.TOTAL, ABAS = UmbraTexturas.TOTAL + 1;
    /** ordem dos itens na grade 3x3 do conjunto */
    private static final int[] ORDEM_CONJ = {UmbraTexturas.ESPADA, UmbraTexturas.MACHADO, UmbraTexturas.PICARETA,
            UmbraTexturas.MACA, UmbraTexturas.PEROLA, UmbraTexturas.POCAO, UmbraTexturas.BEDROCK, UmbraTexturas.ENDSTONE,
            UmbraTexturas.ARMADURA};
    private static final List<Conjunto> filtradaConj = new ArrayList<Conjunto>();
    private static List<Conjunto> filtroConjLista = null;

    // ---------- estado ----------
    private static int aba = 0, pagina = 0, paginas = 1, pecas = 0;
    /** variante selecionada em cada categoria (null = ainda nao escolheu: mostra a equipada) */
    private static final String[] selecionado = new String[UmbraTexturas.TOTAL + 1];
    private static String busca = "";
    private static boolean buscaAtiva = false, girando = false;
    private static float giro = 25f, incl = 8f, ultimoX, ultimoY;
    private static long ultimoMs;

    // ---------- lista filtrada (refeita so quando muda) ----------
    private static final List<Variante> filtrada = new ArrayList<Variante>();
    private static final List<String> nomesCortados = new ArrayList<String>();
    private static int filtroAba = -1;
    private static String filtroBusca = null;
    private static List<Variante> filtroLista = null;
    private static float nomesW = -1;
    private static String textoPagina = "";
    private static int textoPag = -1, textoPags = -1, textoTotal = -1;

    // ---------- layout atual ----------
    private static float L, T, Wd, Ht, prevW, gx, gy, gw, gh, cw, ch, k, telaH, mxv, myv;
    private static int cols, porPagina;
    private static final float[] pilX = new float[UmbraTexturas.TOTAL + 1], pilW = new float[UmbraTexturas.TOTAL + 1];
    private static float pilY, pilFonte;
    private static final ResourceLocation[] armaduraPrevia = new ResourceLocation[2];

    private UmbraTexturasPanel() {}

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
        long agora = System.currentTimeMillis();
        float dt = ultimoMs == 0 ? 0 : Math.min(0.1f, (agora - ultimoMs) / 1000f);
        ultimoMs = agora;
        if (!girando) giro += dt * 32f;
        atualizarFiltro();
        if (aba == CONJ) painelPreviaConj(agora);
        else painelPrevia(agora);
        painelDireito(agora);
        semTesoura();
    }

    private static String nomeAba(int i) {
        return i == CONJ ? "Conjunto" : UmbraTexturas.NOME[i];
    }

    /** conjunto equipado por inteiro agora (o primeiro), ou null */
    private static Conjunto conjEquipado() {
        for (Conjunto k : UmbraTexturas.conjuntos()) if (UmbraTexturas.conjuntoEquipado(k)) return k;
        return null;
    }

    private static Conjunto acharConj(String id) {
        if (id == null || id.isEmpty()) return null;
        for (Conjunto k : UmbraTexturas.conjuntos()) if (k.id.equals(id)) return k;
        return null;
    }

    private static String selConj() {
        if (selecionado[CONJ] != null) return selecionado[CONJ];
        Conjunto e = conjEquipado();
        if (e != null) return e.id;
        List<Conjunto> l = UmbraTexturas.conjuntos();
        return l.isEmpty() ? "" : l.get(0).id;
    }

    private static int qtdFiltrada() {
        return aba == CONJ ? filtradaConj.size() : filtrada.size();
    }

    private static String sel() {
        if (aba == CONJ) return selConj();
        String s = selecionado[aba];
        return s != null ? s : UmbraTexturas.escolhido(aba);
    }

    private static void atualizarFiltro() {
        if (aba == CONJ) {
            List<Conjunto> lc = UmbraTexturas.conjuntos();
            if (filtroAba == aba && busca.equals(filtroBusca) && filtroConjLista == lc) return;
            filtroAba = aba;
            filtroBusca = busca;
            filtroConjLista = lc;
            filtradaConj.clear();
            String b = busca.trim().toLowerCase();
            for (Conjunto k : lc) if (b.isEmpty() || k.nome.toLowerCase().contains(b) || k.id.contains(b)) filtradaConj.add(k);
            nomesW = -1;
            return;
        }
        List<Variante> lista = UmbraTexturas.lista(aba);
        if (filtroAba == aba && busca.equals(filtroBusca) && filtroLista == lista) return;
        filtroAba = aba;
        filtroBusca = busca;
        filtroLista = lista;
        filtrada.clear();
        String b = busca.trim().toLowerCase();
        if (b.isEmpty() || "padrão".contains(b) || "padrao".contains(b)) filtrada.add(null);
        for (Variante v : lista) if (b.isEmpty() || v.nome.toLowerCase().contains(b) || v.id.contains(b)) filtrada.add(v);
        nomesW = -1;
    }

    private static String nomeDe(Variante v) {
        return v == null ? "Padrão" : v.nome;
    }

    // ---------------- previa (esquerda) ----------------
    private static void painelPrevia(long ms) {
        float x = L, y = T, w = prevW, h = Ht;
        Draw.glow(x, y, w, h, 12, 0x55FFC53D);
        Draw.panel(x, y, w, h, 12, 0xFF14120C, 0xFFE0B03F);
        Draw.moldura(x, y, w, h, 12);
        boolean arm = aba == UmbraTexturas.ARMADURA;
        float areaH = h - (arm ? 196 : 150), cx = x + w / 2f;
        Variante v = UmbraTexturas.achar(aba, sel());

        // fundo: brilho e losangos dourados
        Draw.glow(cx - 12, y + areaH * 0.5f - 12, 24, 24, w * 0.34f, 0x40FFC53D);
        for (int i = 0; i < 6; i++) {
            float a = (float) (0.5 + 0.5 * Math.sin(ms / 450.0 + i * 1.9));
            float px = x + w * (0.12f + 0.155f * i), py = y + 18 + (i % 2) * (areaH - 40);
            Draw.losango(px, py, 2.5f + 2f * a, Draw.alpha(OURO_CLARO, 0.25f + 0.55f * a));
        }

        tesoura(x + 2, y + 2, w - 4, areaH);
        if (arm) {
            float ph = Math.min(areaH * 0.68f, w * 0.9f), pe = y + areaH - 24;
            Draw.round(cx - ph * 0.32f, pe - 3, ph * 0.64f, 6, 3, 0x55000000);
            armaduraDe(v);
            BonecoSkin.desenharComArmadura(skin(), fino(), armaduraPrevia[0], armaduraPrevia[1], PECAS_BITS[pecas],
                    cx, pe, ph, giro, incl, null);
            UFont.REGULAR.center("Arraste para girar", cx, y + areaH - 12, 10, APAGADO);
        } else {
            float tam = Math.min(w - 90, areaH - 70);
            float bob = (float) Math.sin(ms / 700.0) * 3f;
            float ix = cx - tam / 2f, iy = y + (areaH - tam) / 2f - 4 + bob;
            Draw.round(cx - tam * 0.3f, y + (areaH + tam) / 2f + 6, tam * 0.6f, 6, 3, 0x44000000);
            desenharTextura(aba, v, ix, iy, tam);
        }
        semTesoura();

        // nome + estado
        float iy = y + areaH + 6;
        Draw.divisor(x + 16, iy - 4, w - 32, 0x66F2C94C);
        UFont.SEMIBOLD.center(UFont.SEMIBOLD.trim(nomeDe(v), 15, w - 20), cx, iy + 4, 15, TEXTO);
        String eq = UmbraTexturas.escolhido(aba);
        String id = v == null ? "" : v.id;
        String estado = id.equals(eq) ? (v == null ? "Textura original do Minecraft" : "Equipado")
                : "Clique em Equipar para usar";
        UFont.MEDIUM.center(estado, cx, iy + 23, 11, id.equals(eq) && v != null ? 0xFF3DDC84 : OURO_CLARO);

        // armadura: qual peca mostrar no boneco
        if (arm) {
            float fs = 11f;
            for (int i = 0; i < PECAS.length; i++) {
                retPeca(i, x, iy, w);
                fs = Math.min(fs, 11f * (RP[2] - 10) / Math.max(1f, UFont.MEDIUM.width(PECAS[i], 11f)));
            }
            for (int i = 0; i < PECAS.length; i++) {
                retPeca(i, x, iy, w);
                float px = RP[0], py = RP[1], pw = RP[2];
                boolean s = pecas == i, em = in(mxv, myv, px, py, pw, 20);
                Draw.panel(px, py, pw, 20, 10, s ? 0xFFE0AB2F : (em ? 0xFF252016 : 0xFF16140E), s ? 0xFFFFD36B : 0xFF5E4E2A);
                UFont.MEDIUM.middle(PECAS[i], px + (pw - UFont.MEDIUM.width(PECAS[i], fs)) / 2f, py + 10, fs, s ? ESCURO : TEXTO);
            }
        }

        // Equipar / Remover
        float by = y + h - 48, bw = (w - 30) / 2f;
        boolean podeEquipar = !id.equals(eq);
        boolean emE = in(mxv, myv, x + 12, by, bw, 36);
        if (podeEquipar) Draw.glow(x + 12, by, bw, 36, 8, 0x55FFC53D);
        Draw.panel(x + 12, by, bw, 36, 10, podeEquipar ? (emE ? 0xFFFFCC55 : 0xFFE0AB2F) : 0xFF2C271E, 0xFFFFD36B);
        botaoConteudo(x + 12, by, bw, "check", "Equipar", podeEquipar ? 0xFFFFFFFF : APAGADO);
        boolean temEq = !eq.isEmpty(), emD = in(mxv, myv, x + 18 + bw, by, bw, 36);
        Draw.panel(x + 18 + bw, by, bw, 36, 10, emD && temEq ? 0xFF252016 : 0xFF16140E, temEq ? 0xFF80704A : 0xFF2F2B22);
        botaoConteudo(x + 18 + bw, by, bw, "refresh", "Remover", temEq ? TEXTO : APAGADO);
    }

    private static final float[] RP = new float[3];

    /** posicao da pilula da peca i (Conjunto, Capacete, Peitoral em cima; Calca, Botas embaixo) em RP = x, y, largura */
    private static void retPeca(int i, float x, float iy, float w) {
        float gap = 4;
        if (i < 3) {
            float pw = (w - 24 - gap * 2) / 3f;
            RP[0] = x + 12 + i * (pw + gap); RP[1] = iy + 42; RP[2] = pw;
        } else {
            float pw = (w - 24 - gap) / 2f;
            RP[0] = x + 12 + (i - 3) * (pw + gap); RP[1] = iy + 66; RP[2] = pw;
        }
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

    private static void painelDireito(long ms) {
        float x = dirX(), y = T, w = L + Wd - x, h = Ht;
        Draw.panel(x, y, w, h, 12, 0xFF13110C, 0xFF665222);
        Draw.moldura(x, y, w, h, 12);
        Draw.divisor(x + 16, y + 61, w - 32, 0x77F2C94C);

        // cabecalho
        Draw.icon("image", x + 18, y + 16, 36, OURO_CLARO);
        float sw = Math.min(210, w * 0.28f), sx = x + w - sw - 16, sy = y + 20;
        UFont.SEMIBOLD.draw("Textures", x + 64, y + 14, 22, 0xFFFFFFFF);
        UFont.REGULAR.draw(UFont.REGULAR.trim("Troque as texturas na hora, sem recarregar o jogo!", 12, sx - (x + 64) - 12),
                x + 64, y + 41, 12, CINZA);
        Draw.panel(sx, sy, sw, 30, 15, 0xFF0F0D09, buscaAtiva ? OURO : 0xFF5E4E2A);
        Draw.icon("search", sx + 12, sy + 8, 14, CINZA);
        boolean vazio = busca.isEmpty() && !buscaAtiva;
        if (vazio) UFont.REGULAR.draw("Pesquisar texturas...", sx + 34, sy + 9, 12, APAGADO);
        else {
            float bw = UFont.REGULAR.draw(busca, sx + 34, sy + 9, 12, TEXTO);
            if (buscaAtiva && (ms / 500) % 2 == 0) Draw.rect(sx + 35 + bw, sy + 9, 1, 13, TEXTO);
        }

        // sub-abas: largura de cada uma pelo tamanho do nome, encolhendo a fonte se nao couber
        pilY = y + 66;
        float pg = 6, disp = w - 32 - pg * (ABAS - 1), natural = 0;
        for (int i = 0; i < ABAS; i++) natural += UFont.MEDIUM.width(nomeAba(i), 12) + 22;
        float esc = Math.min(1.25f, disp / natural);
        pilFonte = Math.max(7.5f, Math.min(12f, 12f * esc));
        float px = x + 16;
        for (int i = 0; i < ABAS; i++) {
            pilX[i] = px;
            pilW[i] = (UFont.MEDIUM.width(nomeAba(i), 12) + 22) * esc;
            px += pilW[i] + pg;
        }
        for (int i = 0; i < ABAS; i++) {
            boolean s = aba == i, em = in(mxv, myv, pilX[i], pilY, pilW[i], 32);
            if (s) {
                Draw.glow(pilX[i], pilY, pilW[i], 32, 6, 0x55FFC53D);
                Draw.panel(pilX[i], pilY, pilW[i], 32, 16, 0xFFE0AB2F, 0xFFFFD36B);
            } else {
                Draw.panel(pilX[i], pilY, pilW[i], 32, 16, em ? 0xFF252016 : CARTAO, BORDA);
            }
            UFont.MEDIUM.center(nomeAba(i), pilX[i] + pilW[i] / 2f, pilY + 16 - UFont.MEDIUM.height(pilFonte) / 2f,
                    pilFonte, s ? ESCURO : TEXTO);
            boolean marcado = i == CONJ ? conjEquipado() != null : !UmbraTexturas.escolhido(i).isEmpty();
            if (!s && marcado) Draw.circle(pilX[i] + pilW[i] - 9, pilY + 8, 3, 0xFF3DDC84);
        }

        // grade em paginas
        gx = x + 16; gy = pilY + 44; gw = w - 32; gh = y + h - 44 - gy;
        cols = gw > 430 ? 5 : 4;
        cw = (gw - GAP * (cols - 1)) / cols;
        ch = cw * 0.92f + 22;
        int linhas = Math.max(1, Math.round((gh + GAP) / (ch + GAP)));
        if (linhas * (ch + GAP) - GAP > gh) ch = (gh - GAP * (linhas - 1)) / linhas;
        porPagina = cols * linhas;
        paginas = Math.max(1, (qtdFiltrada() + porPagina - 1) / porPagina);
        pagina = Math.max(0, Math.min(pagina, paginas - 1));
        if (aba == CONJ) {
            gradeConj(ms);
            rodape(x, y, w, h);
            return;
        }
        if (nomesW != cw) {
            nomesW = cw;
            nomesCortados.clear();
            for (Variante v : filtrada) nomesCortados.add(UFont.MEDIUM.trim(nomeDe(v), 12, cw - 10));
        }

        String eq = UmbraTexturas.escolhido(aba), s = sel();
        int ini = pagina * porPagina, fim = Math.min(filtrada.size(), ini + porPagina);
        for (int i = ini; i < fim; i++) {
            Variante v = filtrada.get(i);
            String id = v == null ? "" : v.id;
            int p = i - ini;
            float cx = gx + (p % cols) * (cw + GAP), cy = gy + (p / cols) * (ch + GAP);
            boolean selec = id.equals(s), isEq = id.equals(eq), em = in(mxv, myv, cx, cy, cw, ch);
            if (selec) Draw.glow(cx, cy, cw, ch, 8, 0x66FFC53D);
            Draw.panel(cx, cy, cw, ch, 10, em && !selec ? 0xFF231F15 : CARTAO, selec ? 0xFFFFE5A8 : (em ? 0xFF786434 : BORDA));

            float ih = ch - 24, tam = Math.min(cw - 22, ih - 12);
            tesoura(cx + 2, cy + 2, cw - 4, ih);
            if (aba == UmbraTexturas.ARMADURA) {
                armaduraDe(v);
                float ang = 25f + (em ? (ms % 7000) / 7000f * 360f : 0f);
                BonecoSkin.desenharComArmadura(skin(), fino(), armaduraPrevia[0], armaduraPrevia[1], BonecoSkin.CONJUNTO,
                        cx + cw / 2f, cy + ih - 5, ih - 18, ang, 8f, null);
            } else {
                desenharTextura(aba, v, cx + (cw - tam) / 2f, cy + (ih - tam) / 2f + 3, tam);
            }
            semTesoura();

            UFont.MEDIUM.center(nomesCortados.get(i), cx + cw / 2f, cy + ch - (isEq && v != null ? 31 : 20), 12, TEXTO);
            if (v == null) {
                Draw.round(cx + 6, cy + 6, UFont.MEDIUM.width("Original", 8) + 8, 12, 5, 0xAA000000);
                UFont.MEDIUM.draw("Original", cx + 10, cy + 8, 8, CINZA);
            }
            if (isEq && v != null) {
                float tw = UFont.MEDIUM.width("Equipado", 11) + 14;
                Draw.round(cx + (cw - tw) / 2f, cy + ch - 16, tw, 14, 5, 0xFFE0AB2F);
                UFont.MEDIUM.center("Equipado", cx + cw / 2f, cy + ch - 14, 11, 0xFFFFFFFF);
                Draw.circle(cx + cw - 13, cy + 13, 9, 0xFFFFD36B);
                Draw.icon("check", cx + cw - 19, cy + 7, 12, 0xFFFFFFFF);
            }
        }

        rodape(x, y, w, h);
    }

    /** rodape: quantidade + paginas */
    private static void rodape(float x, float y, float w, float h) {
        float ry = y + h - 36;
        Draw.divisor(x + 16, ry - 4, w - 32, 0x44F2C94C);
        int total = aba == CONJ ? UmbraTexturas.conjuntos().size() : UmbraTexturas.lista(aba).size();
        if (textoPag != pagina || textoPags != paginas || textoTotal != total) {
            textoPag = pagina; textoPags = paginas; textoTotal = total;
            textoPagina = "Página " + (pagina + 1) + " de " + paginas;
        }
        String qtd = aba == CONJ ? (total == 0 ? "Nenhum conjunto (texturas/conjuntos.txt)" : total + (total == 1 ? " conjunto" : " conjuntos"))
                : total == 0 ? "Nenhuma variante ainda (pasta texturas/" + UmbraTexturas.PASTA[aba] + ")"
                : total + (total == 1 ? " variante" : " variantes");
        UFont.REGULAR.draw(qtd, x + 18, ry + 9, 11, APAGADO);
        float aw = 26, ax2 = x + w - 16 - aw, ax1 = ax2 - aw - 8 - UFont.MEDIUM.width(textoPagina, 12) - 16;
        seta(ax1, ry + 2, aw, "arrow_left", pagina > 0);
        UFont.MEDIUM.center(textoPagina, (ax1 + aw + ax2) / 2f, ry + 8, 12, TEXTO);
        seta(ax2, ry + 2, aw, "arrow_right", pagina < paginas - 1);
    }

    // ---------------- Conjunto ----------------

    /** previa do conjunto: grade 3x3 com todos os itens do pack + Equipar/Remover */
    private static void painelPreviaConj(long ms) {
        float x = L, y = T, w = prevW, h = Ht;
        Draw.glow(x, y, w, h, 12, 0x55FFC53D);
        Draw.panel(x, y, w, h, 12, 0xFF14120C, 0xFFE0B03F);
        Draw.moldura(x, y, w, h, 12);
        float areaH = h - 150, cx = x + w / 2f;
        Conjunto k = acharConj(selConj());

        Draw.glow(cx - 12, y + areaH * 0.5f - 12, 24, 24, w * 0.34f, 0x40FFC53D);
        if (k == null) {
            UFont.REGULAR.center("Nenhum conjunto", cx, y + areaH / 2f - 6, 12, APAGADO);
        } else {
            float lado = Math.min(w - 36, areaH - 24), cel = (lado - 2 * 8) / 3f;
            float gx0 = cx - lado / 2f, gy0 = y + (areaH - lado) / 2f;
            for (int i = 0; i < 9; i++) {
                float tx = gx0 + (i % 3) * (cel + 8), ty = gy0 + (i / 3) * (cel + 8);
                celulaConj(k, ORDEM_CONJ[i], tx, ty, cel, ms, true);
            }
        }

        float iy = y + areaH + 6;
        Draw.divisor(x + 16, iy - 4, w - 32, 0x66F2C94C);
        UFont.SEMIBOLD.center(UFont.SEMIBOLD.trim(k == null ? "-" : k.nome, 15, w - 20), cx, iy + 4, 15, TEXTO);
        boolean eq = UmbraTexturas.conjuntoEquipado(k), uso = UmbraTexturas.conjuntoEmUso(k);
        String estado = k == null ? "" : eq ? "Conjunto equipado (" + k.quantidade + " itens)"
                : k.quantidade + " de " + UmbraTexturas.TOTAL + " itens  •  clique em Equipar";
        UFont.MEDIUM.center(estado, cx, iy + 23, 11, eq ? 0xFF3DDC84 : OURO_CLARO);

        float by = y + h - 48, bw = (w - 30) / 2f;
        boolean podeEquipar = k != null && !eq;
        boolean emE = in(mxv, myv, x + 12, by, bw, 36);
        if (podeEquipar) Draw.glow(x + 12, by, bw, 36, 8, 0x55FFC53D);
        Draw.panel(x + 12, by, bw, 36, 10, podeEquipar ? (emE ? 0xFFFFCC55 : 0xFFE0AB2F) : 0xFF2C271E, 0xFFFFD36B);
        botaoConteudo(x + 12, by, bw, "check", "Equipar", podeEquipar ? 0xFFFFFFFF : APAGADO);
        boolean emD = in(mxv, myv, x + 18 + bw, by, bw, 36);
        Draw.panel(x + 18 + bw, by, bw, 36, 10, emD && uso ? 0xFF252016 : 0xFF16140E, uso ? 0xFF80704A : 0xFF2F2B22);
        botaoConteudo(x + 18 + bw, by, bw, "refresh", "Remover", uso ? TEXTO : APAGADO);
    }

    /** uma celula com o item c do conjunto (ou vazia se o pack nao tem) */
    private static void celulaConj(Conjunto k, int c, float x, float y, float tam, long ms, boolean grande) {
        Variante v = k.itens[c];
        Draw.round(x, y, tam, tam, grande ? 7 : 4, v != null ? 0xFF1E1A12 : 0xFF100E0A);
        if (v == null) {
            if (grande) UFont.REGULAR.center("—", x + tam / 2f, y + tam / 2f - 6, 11, 0xFF4A4232);
            return;
        }
        float pad = tam * 0.14f;
        if (c == UmbraTexturas.ARMADURA) {
            TextureAtlasSprite ic = v.icones[1] != null ? v.icones[1] : null;
            if (ic != null) {
                sprite(ic, x + pad, y + pad, tam - pad * 2, 0xFFFFFFFF);
            } else {
                tesoura(x, y, tam, tam);
                armaduraDe(v);
                BonecoSkin.desenharComArmadura(skin(), fino(), armaduraPrevia[0], armaduraPrevia[1], BonecoSkin.CONJUNTO,
                        x + tam / 2f, y + tam - tam * 0.06f, tam * 0.9f, 25f + (grande ? (ms % 9000) / 9000f * 360f : 0f), 8f, null);
                semTesoura();
                Draw.begin();
            }
        } else {
            desenharTextura(c, v, x + pad, y + pad, tam - pad * 2);
        }
    }

    private static void gradeConj(long ms) {
        String s = selConj();
        if (nomesW != cw) {
            nomesW = cw;
            nomesCortados.clear();
            for (Conjunto k : filtradaConj) nomesCortados.add(UFont.MEDIUM.trim(k.nome, 12, cw - 10));
        }
        int ini = pagina * porPagina, fim = Math.min(filtradaConj.size(), ini + porPagina);
        for (int i = ini; i < fim; i++) {
            Conjunto k = filtradaConj.get(i);
            int p = i - ini;
            float cx = gx + (p % cols) * (cw + GAP), cy = gy + (p / cols) * (ch + GAP);
            boolean selec = k.id.equals(s), isEq = UmbraTexturas.conjuntoEquipado(k), em = in(mxv, myv, cx, cy, cw, ch);
            if (selec) Draw.glow(cx, cy, cw, ch, 8, 0x66FFC53D);
            Draw.panel(cx, cy, cw, ch, 10, em && !selec ? 0xFF231F15 : CARTAO, selec ? 0xFFFFE5A8 : (em ? 0xFF786434 : BORDA));

            // mini grade 3x3 com os itens do pack
            float ih = ch - 24, lado = Math.min(cw - 16, ih - 8), cel = (lado - 2 * 3) / 3f;
            float gx0 = cx + (cw - lado) / 2f, gy0 = cy + (ih - lado) / 2f + 3;
            for (int j = 0; j < 9; j++) {
                int c = ORDEM_CONJ[j];
                if (c == UmbraTexturas.ARMADURA && (k.itens[c] == null || k.itens[c].icones[1] == null)) {
                    // sem icone de inventario: so um quadradinho (o boneco aparece na previa grande)
                    Draw.round(gx0 + (j % 3) * (cel + 3), gy0 + (j / 3) * (cel + 3), cel, cel, 3, k.itens[c] != null ? 0xFF2A2418 : 0xFF100E0A);
                    if (k.itens[c] != null) Draw.icon("shield", gx0 + (j % 3) * (cel + 3) + cel * 0.2f, gy0 + (j / 3) * (cel + 3) + cel * 0.2f, cel * 0.6f, OURO_CLARO);
                    continue;
                }
                celulaConj(k, c, gx0 + (j % 3) * (cel + 3), gy0 + (j / 3) * (cel + 3), cel, ms, false);
            }

            UFont.MEDIUM.center(nomesCortados.get(i), cx + cw / 2f, cy + ch - (isEq ? 31 : 20), 12, TEXTO);
            if (isEq) {
                float tw = UFont.MEDIUM.width("Equipado", 11) + 14;
                Draw.round(cx + (cw - tw) / 2f, cy + ch - 16, tw, 14, 5, 0xFFE0AB2F);
                UFont.MEDIUM.center("Equipado", cx + cw / 2f, cy + ch - 14, 11, 0xFFFFFFFF);
                Draw.circle(cx + cw - 13, cy + 13, 9, 0xFFFFD36B);
                Draw.icon("check", cx + cw - 19, cy + 7, 12, 0xFFFFFFFF);
            }
            String q = k.quantidade + "/" + UmbraTexturas.TOTAL;
            Draw.round(cx + 6, cy + 6, UFont.MEDIUM.width(q, 8) + 8, 12, 5, 0xAA000000);
            UFont.MEDIUM.draw(q, cx + 10, cy + 8, 8, CINZA);
        }
    }

    private static void seta(float x, float y, float w, String icone, boolean ativa) {
        boolean em = ativa && in(mxv, myv, x, y, w, 26);
        Draw.panel(x, y, w, 26, 9, em ? 0xFF2A2417 : 0xFF16140E, ativa ? 0xFF80704A : 0xFF2F2B22);
        Draw.icon(icone, x + (w - 14) / 2f, y + 6, 14, ativa ? OURO_CLARO : APAGADO);
    }

    // ---------------- imagens ----------------

    /** textura da variante (ou a original) ampliada, nitida (nearest), tirada direto do atlas */
    private static void desenharTextura(int c, Variante v, float x, float y, float tam) {
        if (c == UmbraTexturas.POCAO) {
            boolean propria = v != null && v.liquido != null;
            // o liquido e sempre colorido pela pocao (no jogo e o tint 0); aqui, cor da pocao de cura
            sprite(propria ? v.liquido : UmbraTexturas.liquidoOriginal(), x, y, tam, COR_POCAO);
            sprite(v != null ? v.sprite : UmbraTexturas.original(c), x, y, tam, 0xFFFFFFFF);
        } else {
            sprite(v != null ? v.sprite : UmbraTexturas.original(c), x, y, tam, 0xFFFFFFFF);
        }
    }

    private static void sprite(TextureAtlasSprite s, float x, float y, float tam, int cor) {
        if (s == null) return;
        Minecraft.getMinecraft().getTextureManager().bindTexture(UmbraTexturas.atlas());
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GlStateManager.enableBlend();
        float w = tam, h = tam;
        int sw = s.getIconWidth(), sh = s.getIconHeight();
        if (sw > 0 && sh > 0 && sw != sh) { // blocos/itens nao quadrados: mantem a proporcao
            if (sw > sh) { h = tam * sh / sw; y += (tam - h) / 2f; }
            else { w = tam * sw / sh; x += (tam - w) / 2f; }
        }
        Draw.color(cor);
        Draw.tex(x, y, w, h, s.getMinU(), s.getMinV(), s.getMaxU(), s.getMaxV());
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private static void armaduraDe(Variante v) {
        armaduraPrevia[0] = v != null ? v.camada1 : UmbraTexturas.ARMADURA_1;
        armaduraPrevia[1] = v != null ? v.camada2 : UmbraTexturas.ARMADURA_2;
    }

    private static ResourceLocation skin() {
        ResourceLocation t = null;
        try {
            t = Umbra.skins().selfTexture();
        } catch (Throwable ignored) {
        }
        if (t == null) t = BonecoSkin.skinDaConta();
        if (t == null) t = DefaultPlayerSkin.getDefaultSkinLegacy();
        return t;
    }

    private static boolean fino() {
        try {
            if (Umbra.skins().selfTexture() != null) return Umbra.skins().selfSlim();
        } catch (Throwable ignored) {
        }
        return BonecoSkin.skinDaConta() != null && BonecoSkin.contaFina();
    }

    // ---------- recorte (scissor) em unidades virtuais ----------
    private static void tesoura(float x, float y, float w, float h) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (x * k), (int) (telaH - (y + h) * k), Math.max(0, (int) (w * k)), Math.max(0, (int) (h * k)));
    }

    private static void semTesoura() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    // ==================================================================
    /** clique na area da aba. true = foi nosso (nao passa para o UMBRA) */
    public static boolean clicar(float x, float y, int botao) {
        if (botao != 0 || !in(x, y, L, T, Wd, Ht)) { buscaAtiva = false; return false; }
        boolean arm = aba == UmbraTexturas.ARMADURA;
        // ---- previa / esquerda ----
        float w = prevW, h = Ht, areaH = h - (arm ? 196 : 150);
        float by = T + h - 48, bw = (w - 30) / 2f;
        if (aba == CONJ) {
            if (in(x, y, L + 12, by, bw, 36)) { UmbraTexturas.equiparConjunto(acharConj(selConj())); som(); return true; }
            if (in(x, y, L + 18 + bw, by, bw, 36)) { UmbraTexturas.removerConjunto(acharConj(selConj())); som(); return true; }
        } else {
            if (in(x, y, L + 12, by, bw, 36)) { equipar(); som(); return true; }
            if (in(x, y, L + 18 + bw, by, bw, 36)) { remover(); som(); return true; }
        }
        if (arm) {
            for (int i = 0; i < PECAS.length; i++) {
                retPeca(i, L, T + areaH + 6, w);
                if (in(x, y, RP[0], RP[1], RP[2], 20)) { pecas = i; som(); return true; }
            }
            if (in(x, y, L, T, w, areaH)) { girando = true; ultimoX = x; ultimoY = y; return true; }
        }
        // ---- direita ----
        float dx = dirX(), dw = L + Wd - dx;
        float sw = Math.min(210, dw * 0.28f), sx = dx + dw - sw - 16, sy = T + 20;
        buscaAtiva = in(x, y, sx, sy, sw, 30);
        if (buscaAtiva) return true;
        for (int i = 0; i < ABAS; i++) {
            if (in(x, y, pilX[i], pilY, pilW[i], 32)) {
                if (aba != i) { aba = i; pagina = 0; busca = ""; }
                som();
                return true;
            }
        }
        float ry = T + Ht - 36, aw = 26, ax2 = dx + dw - 16 - aw, ax1 = ax2 - aw - 8 - UFont.MEDIUM.width(textoPagina, 12) - 16;
        if (in(x, y, ax1, ry + 2, aw, 26)) { if (pagina > 0) { pagina--; som(); } return true; }
        if (in(x, y, ax2, ry + 2, aw, 26)) { if (pagina < paginas - 1) { pagina++; som(); } return true; }
        if (aba == CONJ) {
            int ini = pagina * porPagina, fim = Math.min(filtradaConj.size(), ini + porPagina);
            for (int i = ini; i < fim; i++) {
                int p = i - ini;
                float cx = gx + (p % cols) * (cw + GAP), cy = gy + (p / cols) * (ch + GAP);
                if (in(x, y, cx, cy, cw, ch)) {
                    Conjunto k = filtradaConj.get(i);
                    boolean dobro = k.id.equals(selConj());
                    selecionado[CONJ] = k.id;
                    if (dobro) UmbraTexturas.equiparConjunto(k); // dois cliques = equipar
                    som();
                    return true;
                }
            }
            return true;
        }
        int ini = pagina * porPagina, fim = Math.min(filtrada.size(), ini + porPagina);
        for (int i = ini; i < fim; i++) {
            int p = i - ini;
            float cx = gx + (p % cols) * (cw + GAP), cy = gy + (p / cols) * (ch + GAP);
            if (in(x, y, cx, cy, cw, ch)) {
                Variante v = filtrada.get(i);
                String id = v == null ? "" : v.id;
                boolean dobro = id.equals(sel());
                selecionado[aba] = id;
                if (dobro) equipar(); // dois cliques = equipar
                som();
                return true;
            }
        }
        return true;
    }

    public static void arrastar(float x, float y) {
        if (!girando) return;
        giro += (x - ultimoX) * 1.4f;
        incl = Math.max(-35f, Math.min(45f, incl + (y - ultimoY) * 0.9f));
        ultimoX = x;
        ultimoY = y;
    }

    public static void soltar(float x, float y) {
        girando = false;
    }

    /** rodinha do mouse troca de pagina */
    public static void rolar(int d) {
        if (d > 0 && pagina > 0) pagina--;
        else if (d < 0 && pagina < paginas - 1) pagina++;
    }

    /** teclado: so quando a busca esta ativa. true = consumiu */
    public static boolean tecla(char c, int code) {
        if (!buscaAtiva) return false;
        if (code == Keyboard.KEY_ESCAPE || code == Keyboard.KEY_RETURN) buscaAtiva = false;
        else if (code == Keyboard.KEY_BACK) { if (!busca.isEmpty()) busca = busca.substring(0, busca.length() - 1); }
        else if (c >= 32 && busca.length() < 24) busca += c;
        pagina = 0;
        return true;
    }

    private static void equipar() {
        UmbraTexturas.equipar(aba, sel());
    }

    private static void remover() {
        UmbraTexturas.equipar(aba, "");
        selecionado[aba] = "";
    }

    private static void som() {
        Minecraft.getMinecraft().getSoundHandler().playSound(net.minecraft.client.audio.PositionedSoundRecord.create(
                new ResourceLocation("gui.button.press"), 1.0F));
    }
}
