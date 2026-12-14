package com.github.gabrielnxt99pixel.umbra.conquistas;

import com.github.gabrielnxt99pixel.umbra.online.DiscordPrints;
import com.umbra.render.Draw;
import com.umbra.render.Tex;
import com.umbra.render.UFont;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.Sys;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/** Aba "Prints": seus prints da pasta screenshots, para ver, apagar ou mandar de novo pro Discord. */
public final class GaleriaPanel {

    private static final int TEXTO = 0xFFF4EFE6, APAGADO = 0xFF8C8475;
    private static float L, T, W, H, mxv, myv, k, telaH;
    private static final List<File> ARQUIVOS = new ArrayList<File>();
    private static long listadoEm;
    private static float rolagem, rolagemAlvo, rolagemMax, gx, gy, gw, gh, cw, ch;
    private static int colunas;
    private static File aberto;
    private static boolean confirmarApagar;
    private static String aviso = "";
    private static long avisoEm;

    // miniaturas: arquivo -> textura (carregadas em segundo plano)
    private static final Map<String, Tex.Image> MINIS = new LinkedHashMap<String, Tex.Image>(64, 0.75f, true);
    private static final Map<String, BufferedImage> PRONTAS = new HashMap<String, BufferedImage>();
    private static final Map<String, Boolean> CARREGANDO = new HashMap<String, Boolean>();
    private static Tex.Image grande;
    private static String grandeDe;
    private static final ExecutorService FILA = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "UMBRA-Galeria");
            t.setDaemon(true);
            return t;
        }
    });

    private GaleriaPanel() {}

    private static File pasta() {
        return new File(Minecraft.getMinecraft().mcDataDir, "screenshots");
    }

    private static void listar(boolean forcar) {
        long agora = System.currentTimeMillis();
        if (!forcar && agora - listadoEm < 3000) return;
        listadoEm = agora;
        ARQUIVOS.clear();
        File[] fs = pasta().listFiles();
        if (fs == null) return;
        for (File f : fs) if (f.isFile() && f.getName().toLowerCase().endsWith(".png")) ARQUIVOS.add(f);
        File[] arr = ARQUIVOS.toArray(new File[0]);
        Arrays.sort(arr, new Comparator<File>() {
            @Override public int compare(File a, File b) { return Long.compare(b.lastModified(), a.lastModified()); }
        });
        ARQUIVOS.clear();
        ARQUIVOS.addAll(Arrays.asList(arr));
    }

    public static void desenhar(float x, float y, float w, float h, float mx, float my, float escala) {
        L = x; T = y; W = w; H = h; mxv = mx; myv = my; k = escala;
        telaH = Minecraft.getMinecraft().displayHeight;
        listar(false);
        subirProntas();

        // cabecalho
        UFont.SEMIBOLD.draw("Prints", x, y + 2, 15, TEXTO);
        UFont.REGULAR.draw(ARQUIVOS.size() + (ARQUIVOS.size() == 1 ? " print" : " prints") + " em .minecraft/screenshots", x + 58, y + 8, 8, APAGADO);
        botao(x + w - 120, y, 120, 24, "Abrir pasta", "file", false);

        gx = x; gy = y + 34; gw = w; gh = h - 34;
        colunas = Math.max(2, (int) (gw / 170));
        cw = (gw - (colunas - 1) * 8) / colunas;
        ch = cw * 9f / 16f + 22;
        int linhas = (ARQUIVOS.size() + colunas - 1) / colunas;
        rolagemMax = Math.max(0, linhas * (ch + 8) - 8 - gh);
        rolagemAlvo = Math.max(0, Math.min(rolagemMax, rolagemAlvo));
        rolagem += (rolagemAlvo - rolagem) * 0.3f;
        if (Math.abs(rolagem - rolagemAlvo) < 0.3f) rolagem = rolagemAlvo;

        if (ARQUIVOS.isEmpty()) {
            Draw.icon("camera", x + w / 2f - 16, y + h / 2f - 40, 32, APAGADO);
            UFont.REGULAR.center("Nenhum print ainda. Aperte F2 no jogo!", x + w / 2f, y + h / 2f, 10, APAGADO);
        }
        tesoura(gx - 2, gy - 2, gw + 4, gh + 4);
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm");
        for (int i = 0; i < ARQUIVOS.size(); i++) {
            float cx = gx + (i % colunas) * (cw + 8), cy = gy + (i / colunas) * (ch + 8) - rolagem;
            if (cy + ch < gy || cy > gy + gh) continue;
            File f = ARQUIVOS.get(i);
            boolean em = aberto == null && in(mxv, myv, cx, cy, cw, ch) && in(mxv, myv, gx, gy, gw, gh);
            Draw.panel(cx, cy, cw, ch, 8, em ? 0xFF2A2417 : 0xFF17140E, em ? 0xFFFFD36B : 0x33FFFFFF);
            Tex.Image mini = miniatura(f);
            float ih = ch - 24;
            if (mini != null) Draw.cover(mini, cx + 4, cy + 4, cw - 8, ih, 0xFFFFFFFF);
            else Draw.round(cx + 4, cy + 4, cw - 8, ih, 5, 0xFF0E0C08);
            UFont.REGULAR.draw(fmt.format(new Date(f.lastModified())), cx + 8, cy + ch - 15, 8, em ? TEXTO : APAGADO);
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        if (rolagemMax > 0) {
            float bh = Math.max(30, gh * gh / (gh + rolagemMax)), by = gy + (gh - bh) * (rolagem / rolagemMax);
            Draw.round(x + w + 3, by, 3, bh, 1.5f, 0x88FFD36B);
        }

        if (aberto != null) previa();
        if (!aviso.isEmpty() && System.currentTimeMillis() - avisoEm < 3500) {
            float aw = UFont.MEDIUM.width(aviso, 9) + 24;
            Draw.panel(x + (w - aw) / 2f, y + h - 30, aw, 24, 12, 0xF0141210, 0xFFE0B03F);
            UFont.MEDIUM.center(aviso, x + w / 2f, y + h - 24, 9, TEXTO);
        }
    }

    private static void previa() {
        Draw.rect(L - 20, T - 8, W + 40, H + 16, 0xD8000000);
        if (!aberto.equals(grandeDe == null ? null : new File(grandeDe))) carregarGrande(aberto);
        float bw = W - 40, bh = H - 70, bx = L + 20, by = T + 6;
        if (grande != null) {
            float a = grande.width / (float) grande.height;
            float w = bw, h = w / a;
            if (h > bh) { h = bh; w = h * a; }
            Draw.glow(bx + (bw - w) / 2f, by + (bh - h) / 2f, w, h, 12, 0x55000000);
            Draw.cover(grande, bx + (bw - w) / 2f, by + (bh - h) / 2f, w, h, 0xFFFFFFFF);
        } else {
            UFont.REGULAR.center("Carregando...", L + W / 2f, T + H / 2f - 30, 10, APAGADO);
        }
        float y = T + H - 52, tw = 4 * 130 + 3 * 8, x = L + (W - tw) / 2f;
        UFont.REGULAR.center(aberto.getName(), L + W / 2f, y - 14, 8, APAGADO);
        botao(x, y, 130, 30, "Mandar pro Discord", "chat", false);
        botao(x + 138, y, 130, 30, "Abrir pasta", "file", false);
        botao(x + 276, y, 130, 30, confirmarApagar ? "Confirmar?" : "Apagar", "trash", true);
        botao(x + 414, y, 130, 30, "Fechar", "close", false);
    }

    private static void botao(float x, float y, float w, float h, String t, String icone, boolean perigo) {
        boolean em = in(mxv, myv, x, y, w, h);
        int borda = perigo ? 0xFFF0525A : 0xFFE0AB2F;
        Draw.panel(x, y, w, h, h / 2f, em ? (perigo ? 0xFF3A1A1A : 0xFF2A2417) : 0xFF16140E, em ? borda : Draw.alpha(borda, 0.6f));
        float tw = UFont.MEDIUM.width(t, 9) + 18, ix = x + (w - tw) / 2f;
        Draw.icon(icone, ix, y + h / 2f - 6, 12, perigo ? 0xFFF0525A : 0xFFFFE7B0);
        UFont.MEDIUM.middle(t, ix + 18, y + h / 2f, 9, TEXTO);
    }

    // ------------------------------------------------------------------ texturas

    private static Tex.Image miniatura(final File f) {
        final String chave = f.getAbsolutePath() + "|" + f.lastModified();
        Tex.Image t = MINIS.get(chave);
        if (t != null) return t;
        synchronized (CARREGANDO) {
            if (CARREGANDO.containsKey(chave)) return null;
            CARREGANDO.put(chave, true);
        }
        FILA.submit(new Runnable() {
            @Override public void run() {
                BufferedImage img = ler(f, 320);
                synchronized (PRONTAS) { PRONTAS.put(chave, img); }
            }
        });
        return null;
    }

    private static void subirProntas() {
        synchronized (PRONTAS) {
            for (Map.Entry<String, BufferedImage> e : PRONTAS.entrySet()) {
                if (e.getValue() == null) continue;
                if (e.getKey().startsWith("GRANDE|")) {
                    if (grande != null) GL11.glDeleteTextures(grande.id);
                    grande = Tex.upload(e.getValue(), true);
                } else {
                    MINIS.put(e.getKey(), Tex.upload(e.getValue(), true));
                }
            }
            PRONTAS.clear();
        }
        // limita a memoria: no maximo 120 miniaturas
        while (MINIS.size() > 120) {
            Iterator<Map.Entry<String, Tex.Image>> it = MINIS.entrySet().iterator();
            Map.Entry<String, Tex.Image> velho = it.next();
            GL11.glDeleteTextures(velho.getValue().id);
            it.remove();
            synchronized (CARREGANDO) { CARREGANDO.remove(velho.getKey()); }
        }
    }

    private static void carregarGrande(final File f) {
        grandeDe = f.getAbsolutePath();
        if (grande != null) { GL11.glDeleteTextures(grande.id); grande = null; }
        FILA.submit(new Runnable() {
            @Override public void run() {
                BufferedImage img = ler(f, 1600);
                synchronized (PRONTAS) { PRONTAS.put("GRANDE|" + f.getAbsolutePath(), img); }
            }
        });
    }

    private static BufferedImage ler(File f, int largura) {
        try {
            BufferedImage src = ImageIO.read(f);
            if (src == null) return null;
            int w = Math.min(largura, src.getWidth()), h = Math.max(1, Math.round(src.getHeight() * (w / (float) src.getWidth())));
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, w, h, null);
            g.dispose();
            return out;
        } catch (Throwable t) {
            return null;
        }
    }

    // ------------------------------------------------------------------ entrada

    public static boolean clicar(float x, float y, int botao) {
        if (botao != 0 || !in(x, y, L - 20, T - 8, W + 40, H + 16)) return false;
        if (aberto != null) {
            float yb = T + H - 52, tw = 4 * 130 + 3 * 8, xb = L + (W - tw) / 2f;
            if (in(x, y, xb, yb, 130, 30)) {
                enviarDiscord(aberto);
            } else if (in(x, y, xb + 138, yb, 130, 30)) {
                Sys.openURL(pasta().toURI().toString());
            } else if (in(x, y, xb + 276, yb, 130, 30)) {
                if (!confirmarApagar) confirmarApagar = true;
                else {
                    boolean ok = aberto.delete();
                    avisar(ok ? "Print apagado." : "Não consegui apagar esse print.");
                    aberto = null;
                    confirmarApagar = false;
                    listar(true);
                }
            } else if (in(x, y, xb + 414, yb, 130, 30) || !in(x, y, L + 20, T + 6, W - 40, H - 70)) {
                aberto = null;
                confirmarApagar = false;
            }
            som();
            return true;
        }
        if (in(x, y, L + W - 120, T, 120, 24)) {
            Sys.openURL(pasta().toURI().toString());
            som();
            return true;
        }
        if (in(x, y, gx, gy, gw, gh)) {
            for (int i = 0; i < ARQUIVOS.size(); i++) {
                float cx = gx + (i % colunas) * (cw + 8), cy = gy + (i / colunas) * (ch + 8) - rolagem;
                if (in(x, y, cx, cy, cw, ch)) {
                    aberto = ARQUIVOS.get(i);
                    confirmarApagar = false;
                    som();
                    return true;
                }
            }
        }
        return true;
    }

    private static void enviarDiscord(final File f) {
        if (DiscordPrints.url() == null) {
            avisar("Configure o Discord primeiro: copie o link e digite .discord colar");
            return;
        }
        FILA.submit(new Runnable() {
            @Override public void run() {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) DiscordPrints.enviar(img, f, true);
                } catch (Throwable ignored) {
                }
            }
        });
        avisar("Enviando pro Discord...");
    }

    public static boolean tecla(int code) {
        if (aberto != null && code == org.lwjgl.input.Keyboard.KEY_ESCAPE) {
            aberto = null;
            confirmarApagar = false;
            return true;
        }
        return false;
    }

    public static void rolar(int dir) {
        if (aberto == null) rolagemAlvo -= dir * 50;
    }

    private static void avisar(String s) {
        aviso = s;
        avisoEm = System.currentTimeMillis();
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
