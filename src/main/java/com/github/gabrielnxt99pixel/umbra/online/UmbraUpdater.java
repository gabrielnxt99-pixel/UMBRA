package com.github.gabrielnxt99pixel.umbra.online;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.EnumChatFormatting;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Properties;

/**
 * Atualizacao automatica do UMBRA.
 * Ao abrir o jogo, confere no GitHub se existe build mais nova. Se existir, baixa
 * e troca o jar da pasta mods quando o jogo for fechado.
 */
public final class UmbraUpdater {

    private static final String REPO = "gabrielnxt99-pixel/UMBRA";
    private static final String API = "https://api.github.com/repos/" + REPO + "/releases/latest";
    private static final String DOWNLOAD = "https://github.com/" + REPO + "/releases/latest/download/UMBRA-Client.jar";

    /** Mensagem para mostrar no chat assim que o jogador entrar num mundo. */
    public static volatile String aviso = null;

    /** Build nova encontrada no GitHub (0 = nenhuma). */
    public static volatile int novaBuild = 0;
    /** Pagina da versao nova no GitHub. */
    public static volatile String link = "https://github.com/" + REPO + "/releases/latest";
    /** true quando o jar novo ja foi baixado e sera instalado ao fechar o jogo. */
    public static volatile boolean pronto = false;
    /** o jogador pediu para atualizar: fecha o jogo assim que terminar de baixar */
    private static volatile boolean fecharQuandoPronto = false;

    /** Botao "Atualizar agora": fecha o Minecraft; o jar novo e instalado logo em seguida. */
    public static void atualizarAgora() {
        if (novaBuild <= 0) return;
        if (pronto) {
            fecharJogo();
        } else {
            fecharQuandoPronto = true; // ainda baixando: fecha sozinho quando terminar
        }
    }

    private static void fecharJogo() {
        final net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
        mc.addScheduledTask(new Runnable() {
            @Override public void run() { mc.shutdown(); }
        });
    }

    private UmbraUpdater() {}

    public static int minhaBuild() {
        try (InputStream in = UmbraUpdater.class.getResourceAsStream("/umbra-build.properties")) {
            if (in == null) return 0;
            Properties p = new Properties();
            p.load(in);
            return Integer.parseInt(p.getProperty("build", "0").trim());
        } catch (Exception e) {
            return 0;
        }
    }

    /** jarAtual = o UMBRA-Client.jar que esta na pasta mods; pastaJogo = .minecraft */
    public static void verificar(final File jarAtual, final File pastaJogo) {
        if (jarAtual == null || !jarAtual.isFile() || !jarAtual.getName().toLowerCase().endsWith(".jar")) return;
        final int minha = minhaBuild();
        if (minha <= 0) return;

        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    int remota = buildRemota();
                    if (remota <= minha) return;
                    novaBuild = remota;

                    File pasta = new File(pastaJogo, "umbra-update");
                    pasta.mkdirs();
                    File parcial = new File(pasta, "UMBRA-Client.jar.part");
                    File pronto = new File(pasta, "UMBRA-Client.jar");
                    baixar(DOWNLOAD, parcial);
                    if (parcial.length() < 100000) { parcial.delete(); return; }
                    pronto.delete();
                    if (!parcial.renameTo(pronto)) return;

                    trocarAoFechar(pronto, jarAtual);
                    UmbraUpdater.pronto = true;
                    if (fecharQuandoPronto) fecharJogo();
                    aviso = EnumChatFormatting.DARK_PURPLE + "[UMBRA] " + EnumChatFormatting.GREEN
                            + "Nova versao baixada (build " + remota + ")! "
                            + EnumChatFormatting.GRAY + "Feche e abra o jogo para atualizar.";
                } catch (Exception ignored) {
                    // sem internet ou GitHub fora: tenta de novo na proxima vez que abrir o jogo
                }
            }
        }, "UMBRA-Updater");
        t.setDaemon(true);
        t.start();
    }

    private static int buildRemota() throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(API).openConnection();
        c.setRequestProperty("User-Agent", "UMBRA-Client");
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        try (InputStreamReader r = new InputStreamReader(c.getInputStream(), "UTF-8")) {
            JsonObject o = new JsonParser().parse(r).getAsJsonObject();
            String tag = o.get("tag_name").getAsString(); // ex.: build-42
            if (o.has("html_url")) link = o.get("html_url").getAsString();
            return Integer.parseInt(tag.replaceAll("[^0-9]", ""));
        }
    }

    private static void baixar(String endereco, File destino) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(endereco).openConnection();
        c.setRequestProperty("User-Agent", "UMBRA-Client");
        c.setInstanceFollowRedirects(true);
        c.setConnectTimeout(10000);
        c.setReadTimeout(30000);
        try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(destino)) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
    }

    /** O Windows nao deixa trocar o jar com o jogo aberto, entao a troca e feita logo depois de fechar. */
    private static void trocarAoFechar(final File novo, final File atual) {
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String os = System.getProperty("os.name", "").toLowerCase();
                    if (os.contains("win")) {
                        new ProcessBuilder("cmd", "/c",
                                "ping -n 4 127.0.0.1 >nul & move /y \"" + novo.getAbsolutePath()
                                        + "\" \"" + atual.getAbsolutePath() + "\"").start();
                    } else {
                        new ProcessBuilder("sh", "-c",
                                "sleep 3; mv -f '" + novo.getAbsolutePath() + "' '" + atual.getAbsolutePath() + "'").start();
                    }
                } catch (Exception ignored) {
                }
            }
        }, "UMBRA-Updater-Swap"));
    }
}
