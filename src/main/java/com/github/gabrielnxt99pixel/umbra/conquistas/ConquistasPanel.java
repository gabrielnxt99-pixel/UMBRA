package com.github.gabrielnxt99pixel.umbra.conquistas;

import com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.Medalha;
import com.umbra.render.Draw;
import com.umbra.render.UFont;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Aba "Conquistas" do menu do UMBRA: nivel, XP e todas as medalhas (as que faltam aparecem apagadas). */
public final class ConquistasPanel {

    private static final int TEXTO = 0xFFF4EFE6, APAGADO = 0xFF8C8475, OURO = 0xFFFFD36B;
    private static float L, T, W, H, mxv, myv, k, telaH;
    private static int categoria = -1; // -1 = todas
    private static String selecionada = "primeiros_passos";
    private static float rolagem, rolagemAlvo, rolagemMax;
    private static float gx, gy, gw, gh, cel, celH;
    private static int colunas;
    private static final List<Medalha> VISIVEIS = new ArrayList<Medalha>();
    private static final float[] pilX = new float[UmbraConquistas.CATEGORIAS.length + 1], pilW = new float[UmbraConquistas.CATEGORIAS.length + 1];
    private static float pilY, vitX, vitY, vitW;
    private static String avisoVitrine = "";
    private static long avisoVitrineEm;

    private ConquistasPanel() {}

    public static void desenhar(float x, float y, float w, float h, float mx, float my, float escala) {
        L = x; T = y; W = w; H = h; mxv = mx; myv = my; k = escala;
        telaH = Minecraft.getMinecraft().displayHeight;
        painelEsquerdo();
        painelDireito();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    // ------------------------------------------------------------------ esquerda: nivel + detalhes

    private static void painelEsquerdo() {
        vitW = 0;
        float x = L, y = T, w = Math.max(220, Math.min(260, W * 0.3f)), h = H;
        Draw.panel(x, y, w, h, 12, 0xFF14120C, 0x88E0B03F);
        Draw.moldura(x, y, w, h, 12);

        // nivel
        int lv = UmbraConquistas.nivel();
        float cx = x + 40, cy = y + 40;
        Draw.glow(cx - 22, cy - 22, 44, 44, 10, 0x66FFC53D);
        Draw.losango(cx, cy, 25, 0xFFE0AB2F);
        Draw.losango(cx, cy, 21, 0xFF2A2010);
        UFont.SEMIBOLD.center(String.valueOf(lv), cx, cy - UFont.SEMIBOLD.height(lv >= 100 ? 12 : 15) / 2f, lv >= 100 ? 12 : 15, OURO);
        UFont.SEMIBOLD.draw("Nível " + lv, x + 76, y + 20, 15, TEXTO);
        int xp = UmbraConquistas.xp(), ini = UmbraConquistas.xpNivel(), fim = Math.max(ini + 1, UmbraConquistas.xpProximo());
        float p = lv >= 100 ? 1f : Math.max(0, Math.min(1, (xp - ini) / (float) (fim - ini)));
        float bx = x + 76, bw = w - 92;
        Draw.round(bx, y + 42, bw, 8, 4, 0xFF2A2418);
        if (p > 0) Draw.round(bx, y + 42, Math.max(8, bw * p), 8, 4, 0xFFE0AB2F);
        UFont.REGULAR.draw(lv >= 100 ? xp + " XP  •  nível máximo" : (xp - ini) + " / " + (fim - ini) + " XP", bx, y + 54, 8, APAGADO);
        if (!UmbraConquistas.recebido()) UFont.REGULAR.draw("Conectando ao UMBRA...", x + 16, y + 74, 8, 0xFFF0525A);

        // contagem por raridade
        int total = UmbraConquistas.TODAS.size(), tenho = 0;
        int[] porRar = new int[5], totalRar = new int[5];
        for (Medalha m : UmbraConquistas.TODAS) {
            int r = UmbraConquistas.ordemRaridade(m.rar);
            totalRar[r]++;
            if (UmbraConquistas.tem(m.id)) { tenho++; porRar[r]++; }
        }
        Draw.divisor(x + 14, y + 88, w - 28, 0x55F2C94C);
        UFont.MEDIUM.draw(tenho + " de " + total + " medalhas", x + 16, y + 96, 10, TEXTO);
        String[] rars = {UmbraConquistas.COMUM, UmbraConquistas.INCOMUM, UmbraConquistas.RARA, UmbraConquistas.EPICA, UmbraConquistas.LENDARIA};
        float rx = x + 16;
        for (int i = 0; i < 5; i++) {
            String t = porRar[i] + "/" + totalRar[i];
            Draw.circle(rx + 4, y + 120, 3.5f, UmbraConquistas.corRaridade(rars[i]));
            UFont.REGULAR.draw(t, rx + 11, y + 115, 8, APAGADO);
            rx += UFont.REGULAR.width(t, 8) + 22;
        }

        // medalha selecionada
        Medalha m = UmbraConquistas.medalha(selecionada);
        if (m == null) return;
        boolean tem = UmbraConquistas.tem(m.id);
        boolean escondida = m.secreta() && !tem;
        int cor = UmbraConquistas.corRaridade(m.rar);
        float iy = y + 136, tam = Math.min(w - 80, h - 300);
        tam = Math.max(80, Math.min(130, tam));
        float ix = x + (w - tam) / 2f;
        Draw.divisor(x + 14, iy - 4, w - 28, 0x55F2C94C);
        if (tem) {
            float pulso = 0.6f + 0.4f * (float) Math.sin(System.currentTimeMillis() / 300.0);
            Draw.glow(ix + tam * 0.2f, iy + 10 + tam * 0.2f, tam * 0.6f, tam * 0.6f, tam * 0.35f, Draw.alpha(cor, UmbraConquistas.LENDARIA.equals(m.rar) ? 0.55f * pulso : 0.3f));
        }
        Draw.image("medalhas/" + m.id + ".png", ix, iy + 8, tam, tam, tem ? 0xFFFFFFFF : (escondida ? 0xFF181818 : 0xFF4A4A4A));
        float ty = iy + tam + 16;
        UFont.SEMIBOLD.center(escondida ? "???" : m.nome, x + w / 2f, ty, 14, TEXTO);
        UFont.MEDIUM.center(UmbraConquistas.nomeRaridade(m.rar) + "  •  " + m.cat, x + w / 2f, ty + 20, 8.5f, cor);
        List<String> linhas = quebrar(escondida ? "Medalha secreta. Descubra como conseguir!" : m.desc, 9, w - 30);
        float ly = ty + 38;
        for (String l : linhas) {
            UFont.REGULAR.center(l, x + w / 2f, ly, 9, APAGADO);
            ly += 13;
        }
        ly += 6;
        if (tem) {
            String d = new SimpleDateFormat("dd/MM/yyyy").format(new Date(UmbraConquistas.quando(m.id)));
            UFont.MEDIUM.center("Desbloqueada em " + d, x + w / 2f, ly, 9, 0xFF3DDC84);
            // vitrine do perfil
            boolean na = UmbraConquistas.naVitrine(m.id);
            vitX = x + 20; vitY = Math.min(ly + 18, y + h - 36); vitW = w - 40;
            boolean em = in(mxv, myv, vitX, vitY, vitW, 26);
            Draw.panel(vitX, vitY, vitW, 26, 13, na ? 0xFFE0AB2F : (em ? 0xFF2A2417 : 0xFF16140E), na ? 0xFFFFD36B : (em ? 0xFFFFD36B : 0xFF5E4E2A));
            String tv = na ? "Na vitrine do perfil  ✓" : "Mostrar no perfil (" + UmbraConquistas.tamanhoVitrine() + "/3)";
            UFont.MEDIUM.center(tv, x + w / 2f, vitY + 8, 9, na ? 0xFF1A1408 : TEXTO);
            if (!avisoVitrine.isEmpty() && System.currentTimeMillis() - avisoVitrineEm < 2500)
                UFont.REGULAR.center(avisoVitrine, x + w / 2f, vitY - 13, 8, 0xFFF0525A);
        } else if (m.contador != null && m.meta > 0) {
            long v = Math.min(m.meta, UmbraConquistas.contador(m.contador));
            float pp = v / (float) m.meta;
            float pbx = x + 20, pbw = w - 40;
            Draw.round(pbx, ly, pbw, 8, 4, 0xFF2A2418);
            if (pp > 0) Draw.round(pbx, ly, Math.max(8, pbw * pp), 8, 4, cor);
            UFont.REGULAR.center(formatar(m.contador, v) + " / " + formatar(m.contador, m.meta), x + w / 2f, ly + 13, 8.5f, APAGADO);
        } else {
            UFont.MEDIUM.center("Bloqueada", x + w / 2f, ly, 9, APAGADO);
        }
    }

    private static String formatar(String contador, long v) {
        if ("tempo".equals(contador)) {
            long hrs = v / 3600, min = v % 3600 / 60;
            return hrs > 0 ? hrs + "h" + (min > 0 && hrs < 10 ? " " + min + "min" : "") : min + "min";
        }
        if (v >= 1000) return String.format("%,d", v).replace(',', '.');
        return String.valueOf(v);
    }

    private static List<String> quebrar(String s, float tam, float largura) {
        List<String> out = new ArrayList<String>();
        String linha = "";
        for (String p : s.split(" ")) {
            String t = linha.isEmpty() ? p : linha + " " + p;
            if (UFont.REGULAR.width(t, tam) > largura && !linha.isEmpty()) { out.add(linha); linha = p; } else linha = t;
        }
        if (!linha.isEmpty()) out.add(linha);
        return out;
    }

    // ------------------------------------------------------------------ direita: categorias + grade

    private static void painelDireito() {
        float lw = Math.max(220, Math.min(260, W * 0.3f));
        float x = L + lw + 12, y = T, w = W - lw - 12, h = H;
        Draw.panel(x, y, w, h, 12, 0xFF14120C, 0x55E0B03F);

        // pilulas de categoria
        pilY = y + 12;
        float px = x + 14, disp = w - 28, natural = 0;
        String[] nomes = new String[UmbraConquistas.CATEGORIAS.length + 1];
        nomes[0] = "Todas";
        System.arraycopy(UmbraConquistas.CATEGORIAS, 0, nomes, 1, UmbraConquistas.CATEGORIAS.length);
        for (String n : nomes) natural += UFont.MEDIUM.width(n, 9) + 18;
        float pg = 5, esc = Math.min(1f, (disp - pg * (nomes.length - 1)) / natural);
        for (int i = 0; i < nomes.length; i++) {
            pilX[i] = px;
            pilW[i] = (UFont.MEDIUM.width(nomes[i], 9) + 18) * esc;
            boolean sel = categoria == i - 1, em = in(mxv, myv, px, pilY, pilW[i], 24);
            Draw.panel(px, pilY, pilW[i], 24, 12, sel ? 0xFFE0AB2F : (em ? 0xFF2A2417 : 0xFF1A1710), sel ? 0xFFFFD36B : 0x44E0B03F);
            UFont.MEDIUM.center(nomes[i], px + pilW[i] / 2f, pilY + 12 - UFont.MEDIUM.height(9 * esc) / 2f, 9 * esc, sel ? 0xFF1A1408 : TEXTO);
            px += pilW[i] + pg;
        }

        // grade
        VISIVEIS.clear();
        for (Medalha m : UmbraConquistas.TODAS) if (categoria < 0 || m.cat.equals(UmbraConquistas.CATEGORIAS[categoria])) VISIVEIS.add(m);
        gx = x + 12; gy = y + 46; gw = w - 24; gh = h - 56;
        colunas = Math.max(3, (int) (gw / 86));
        cel = (gw - (colunas - 1) * 6) / colunas;
        celH = cel + 22;
        int linhas = (VISIVEIS.size() + colunas - 1) / colunas;
        rolagemMax = Math.max(0, linhas * (celH + 6) - 6 - gh);
        rolagemAlvo = Math.max(0, Math.min(rolagemMax, rolagemAlvo));
        rolagem += (rolagemAlvo - rolagem) * 0.3f;
        if (Math.abs(rolagem - rolagemAlvo) < 0.3f) rolagem = rolagemAlvo;

        tesoura(gx - 2, gy - 2, gw + 4, gh + 4);
        long agora = System.currentTimeMillis();
        for (int i = 0; i < VISIVEIS.size(); i++) {
            Medalha m = VISIVEIS.get(i);
            float cx = gx + (i % colunas) * (cel + 6), cy = gy + (i / colunas) * (celH + 6) - rolagem;
            if (cy + celH < gy || cy > gy + gh) continue;
            boolean tem = UmbraConquistas.tem(m.id), sel = m.id.equals(selecionada), em = in(mxv, myv, cx, cy, cel, celH) && in(mxv, myv, gx, gy, gw, gh);
            boolean escondida = m.secreta() && !tem;
            int cor = UmbraConquistas.corRaridade(m.rar);
            Draw.panel(cx, cy, cel, celH, 8, sel ? 0xFF2A2417 : (em ? 0xFF201C14 : 0xFF17140E), sel ? cor : (em ? Draw.alpha(cor, 0.6f) : 0x22FFFFFF));
            float im = cel - 14;
            if (tem && (UmbraConquistas.LENDARIA.equals(m.rar) || UmbraConquistas.EPICA.equals(m.rar))) {
                float pulso = 0.5f + 0.5f * (float) Math.sin(agora / 350.0 + i);
                Draw.glow(cx + cel * 0.3f, cy + 7 + im * 0.3f, cel * 0.4f, im * 0.4f, im * 0.3f, Draw.alpha(cor, 0.35f * pulso));
            }
            Draw.image("medalhas/" + m.id + ".png", cx + 7, cy + 5, im, im, tem ? 0xFFFFFFFF : (escondida ? 0xFF181818 : 0xFF404040));
            String nome = escondida ? "???" : m.nome;
            UFont.MEDIUM.center(UFont.MEDIUM.trim(nome, 8, cel - 6), cx + cel / 2f, cy + celH - 15, 8, tem ? TEXTO : APAGADO);
            if (!tem && m.contador != null && m.meta > 0) {
                float pp = Math.min(1f, UmbraConquistas.contador(m.contador) / (float) m.meta);
                if (pp > 0) {
                    Draw.round(cx + 8, cy + celH - 4, cel - 16, 2.5f, 1.2f, 0xFF2A2418);
                    Draw.round(cx + 8, cy + celH - 4, Math.max(2.5f, (cel - 16) * pp), 2.5f, 1.2f, cor);
                }
            }
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        if (rolagemMax > 0) {
            float bh = Math.max(30, gh * gh / (gh + rolagemMax)), by = gy + (gh - bh) * (rolagem / rolagemMax);
            Draw.round(x + w - 6, by, 3, bh, 1.5f, 0x88FFD36B);
        }
    }

    // ------------------------------------------------------------------ entrada

    public static boolean clicar(float x, float y, int botao) {
        if (botao != 0 || !in(x, y, L, T, W, H)) return false;
        if (vitW > 0 && UmbraConquistas.tem(selecionada) && in(x, y, vitX, vitY, vitW, 26)) {
            if (!UmbraConquistas.alternarVitrine(selecionada)) {
                avisoVitrine = UmbraConquistas.tamanhoVitrine() >= 3 ? "Vitrine cheia: tire uma medalha primeiro" : "Sem conexão com o UMBRA agora";
                avisoVitrineEm = System.currentTimeMillis();
            }
            som();
            return true;
        }
        for (int i = 0; i < pilX.length; i++) {
            if (pilW[i] > 0 && in(x, y, pilX[i], pilY, pilW[i], 24)) {
                categoria = i - 1;
                rolagemAlvo = rolagem = 0;
                som();
                return true;
            }
        }
        if (in(x, y, gx, gy, gw, gh)) {
            for (int i = 0; i < VISIVEIS.size(); i++) {
                float cx = gx + (i % colunas) * (cel + 6), cy = gy + (i / colunas) * (celH + 6) - rolagem;
                if (in(x, y, cx, cy, cel, celH)) {
                    selecionada = VISIVEIS.get(i).id;
                    som();
                    return true;
                }
            }
        }
        return true;
    }

    public static void rolar(int dir) {
        rolagemAlvo -= dir * 40;
    }

    private static void som() {
        try {
            Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
        } catch (Throwable ignored) {
        }
    }

    private static boolean in(float x, float y, float rx, float ry, float rw, float rh) {
        return x >= rx && y >= ry && x < rx + rw && y < ry + rh;
    }

    private static void tesoura(float x, float y, float w, float h) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (x * k), (int) (telaH - (y + h) * k), Math.max(0, (int) (w * k)), Math.max(0, (int) (h * k)));
    }
}
