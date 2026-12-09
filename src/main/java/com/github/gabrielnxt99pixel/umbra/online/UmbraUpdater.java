package com.github.gabrielnxt99pixel.umbra.online;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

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
 * Confere no GitHub ao abrir o jogo, a cada 5 minutos, ao voltar ao menu principal
 * e quando o jogador clica em "Verificar atualizacao" (ou usa /umbraupdate).
 * Se tiver build nova, baixa e troca o jar da pasta mods quando o jogo for fechado.
 */
public final class UmbraUpdater {

    private static final String REPO = "gabrielnxt99-pixel/UMBRA";
    private static final String API = "https://api.github.com/repos/" + REPO + "/releases/latest";
    private static final String DOWNLOAD = "https://github.com/" + REPO + "/releases/latest/download/UMBRA-Client.jar";
    // Caminho principal: pela Cloudflare (o Java antigo do Minecraft as vezes nao conecta direto no GitHub)
    private static final String SERVIDOR = "https://umbra-online.gabrielnxt99.workers.dev";

    public static final long INTERVALO = 5 * 60 * 1000L; // 5 minutos
    private static final long MINIMO_ENTRE_CHECAGENS = 30 * 1000L;

    /** Build nova encontrada no GitHub (0 = nenhuma). */
    public static volatile int novaBuild = 0;
    /** Pagina da versao nova no GitHub. */
    public static volatile String link = "https://github.com/" + REPO + "/releases/latest";
    /** true quando o jar novo ja foi baixado e sera instalado ao fechar o jogo. */
    public static volatile boolean pronto = false;
    /** Resultado da ultima verificacao feita pelo botao (para mostrar na tela). */
    public static volatile String status = null;
    public static volatile long statusAte = 0;
    /** true quando a verificacao foi pedida pelo /umbraupdate (resultado vai pro chat) */
    public static volatile boolean pedidoPeloChat = false;
    /** so mostra "Build X disponivel" depois que o jogador clica em Verificar atualizacao */
    public static volatile boolean mostrarAviso = false;

    private static volatile boolean verificando = false;
    private static volatile boolean fecharQuandoPronto = false;
    private static volatile long ultimaChecagem = 0;
    private static boolean trocaRegistrada = false;
    private static File jarAtual, pastaJogo;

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

    /** Chamado ao abrir o jogo. jar = UMBRA-Client.jar da pasta mods; pasta = .minecraft */
    public static void iniciar(File jar, File pasta) {
        pastaJogo = pasta;
        if (!ehJar(jar)) jar = acharJar(pasta);
        log("build atual " + minhaBuild() + ", jar " + jar + ", sistema " + System.getProperty("os.name"));
        if (!ehJar(jar) || minhaBuild() <= 0) return;
        jarAtual = jar;
        verificar(false);
    }

    private static boolean ehJar(File f) {
        return f != null && f.isFile() && f.getName().toLowerCase().endsWith(".jar");
    }

    /** Alguns launchers (ex.: celular) nao informam o arquivo do mod: procura de outros jeitos */
    private static File acharJar(File pasta) {
        // 1) de onde esta classe foi carregada
        try {
            java.net.URL u = UmbraUpdater.class.getProtectionDomain().getCodeSource().getLocation();
            String caminho = java.net.URLDecoder.decode(u.getPath(), "UTF-8");
            if (caminho.startsWith("file:")) caminho = caminho.substring(5);
            int i = caminho.indexOf(".jar!");
            if (i >= 0) caminho = caminho.substring(0, i + 4);
            File f = new File(caminho);
            if (ehJar(f)) return f;
        } catch (Throwable ignored) {
        }
        // 2) procura na pasta mods um jar com o UMBRA dentro
        try {
            File mods = new File(pasta, "mods");
            File[] lista = mods.listFiles();
            if (lista != null) {
                for (File f : lista) {
                    if (!ehJar(f)) continue;
                    if (f.getName().toLowerCase().contains("umbra")) return f;
                }
                for (File f : lista) {
                    if (!ehJar(f)) continue;
                    try (java.util.zip.ZipFile z = new java.util.zip.ZipFile(f)) {
                        if (z.getEntry("umbra-build.properties") != null) return f;
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** o botao aparece sempre no menu; se o arquivo nao foi achado, so avisa e copia o link */
    public static boolean botaoVisivel() {
        return minhaBuild() > 0;
    }

    public static boolean ativo() {
        return jarAtual != null;
    }

    /** Chamado a cada tick: confere de 5 em 5 minutos. */
    public static void talvezVerificar() {
        if (ativo() && System.currentTimeMillis() - ultimaChecagem >= INTERVALO) verificar(false);
    }

    /** Ao voltar ao menu principal: confere se faz mais de 30 s da ultima vez. */
    public static void aoVoltarMenu() {
        if (ativo() && System.currentTimeMillis() - ultimaChecagem >= MINIMO_ENTRE_CHECAGENS) verificar(false);
    }

    /** Botao "Verificar atualizacao" / comando: confere agora e mostra o resultado. */
    public static void verificar(final boolean manual) {
        if (!ativo()) {
            if (!manual) return;
            mostrarStatus("Verificando atualizacao...");
            Thread t = new Thread(new Runnable() {
                @Override public void run() {
                    try {
                        int remota = buildRemota();
                        if (remota <= minhaBuild()) {
                            mostrarStatus("Voce ja esta na versao mais nova (build " + minhaBuild() + ").");
                        } else {
                            net.minecraft.client.gui.GuiScreen.setClipboardString(DOWNLOAD);
                            mostrarStatus("Build " + remota + " disponivel! Link copiado: baixe e troque na pasta mods.");
                        }
                    } catch (Exception e) {
                        mostrarStatus("Nao consegui verificar agora (sem internet?).");
                    }
                }
            }, "UMBRA-Updater");
            t.setDaemon(true);
            t.start();
            return;
        }
        if (verificando) {
            if (manual) mostrarStatus("Ja estou verificando...");
            return;
        }
        verificando = true;
        ultimaChecagem = System.currentTimeMillis();
        if (manual) mostrarStatus("Verificando atualizacao...");

        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    int minha = minhaBuild();
                    int remota = buildRemota();
                    if (remota <= minha) {
                        fecharQuandoPronto = false;
                        if (manual) mostrarStatus("Voce ja esta na versao mais nova (build " + minha + ").");
                        return;
                    }
                    if (manual) mostrarAviso = true;
                    if (remota == novaBuild && pronto) {
                        if (fecharQuandoPronto) { fecharJogo(); return; }
                        if (manual) mostrarStatus("Build " + remota + " ja baixada. Clique em Atualizar agora.");
                        return;
                    }
                    if (manual) mostrarAviso = true;
                    novaBuild = remota;
                    pronto = false;
                    if (manual) mostrarStatus("Build " + remota + " encontrada! Baixando...");

                    File pasta = new File(pastaJogo, "umbra-update");
                    pasta.mkdirs();
                    File parcial = new File(pasta, "UMBRA-Client.jar.part");
                    File novo = new File(pasta, "UMBRA-Client.jar");
                    try {
                        baixar(SERVIDOR + "/download?build=" + remota, parcial);
                    } catch (Exception e) {
                        log("servidor do UMBRA falhou ao baixar: " + e);
                        baixar(DOWNLOAD, parcial);
                    }
                    if (parcial.length() < 100000) { log("download pequeno demais: " + parcial.length()); parcial.delete(); return; }
                    novo.delete();
                    if (!parcial.renameTo(novo)) return;

                    if (!windows() && trocarAgora(novo, jarAtual)) {
                        log("instalado direto (sem Windows): " + jarAtual);
                    } else {
                        registrarTroca(novo, jarAtual);
                    }
                    pronto = true;
                    if (fecharQuandoPronto) fecharJogo();
                } catch (Exception e) {
                    log("falhou: " + e);
                    // sem internet na hora de atualizar: instala o que ja foi baixado
                    if (fecharQuandoPronto && pronto) fecharJogo();
                    if (manual) mostrarStatus("Nao consegui verificar agora (sem internet?). Tente de novo.");
                } finally {
                    verificando = false;
                }
            }
        }, "UMBRA-Updater");
        t.setDaemon(true);
        t.start();
    }

    private static boolean windows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    /**
     * Fora do Windows (Android/PojavLauncher, Linux, Mac) da pra trocar o arquivo com o jogo aberto:
     * o jogo continua usando o arquivo antigo ate fechar, e na proxima vez ja abre a versao nova.
     * No celular nao existe "depois de fechar" (o app encerra tudo), entao a troca tem que ser agora.
     */
    private static boolean trocarAgora(File novo, File atual) {
        try {
            java.nio.file.Files.move(novo.toPath(), atual.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (Exception e) {
            try {
                java.nio.file.Files.copy(novo.toPath(), atual.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                novo.delete();
                return true;
            } catch (Exception e2) {
                log("nao deu pra trocar agora: " + e2);
                return false;
            }
        }
    }

    private static void log(String s) {
        System.out.println("[UMBRA-Update] " + s);
    }

    private static void mostrarStatus(String s) {
        status = s;
        statusAte = System.currentTimeMillis() + 9000;
    }

    /** Botao "Atualizar agora": fecha o Minecraft; o jar novo e instalado logo em seguida. */
    public static void atualizarAgora() {
        if (novaBuild <= 0) return;
        // antes de fechar, confere de novo: se saiu uma build ainda mais nova, baixa ela (pula direto pra ultima)
        fecharQuandoPronto = true;
        mostrarStatus("Conferindo a versao mais nova...");
        if (!verificando) verificar(false);
    }

    private static void fecharJogo() {
        final Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(new Runnable() {
            @Override public void run() { mc.shutdown(); }
        });
    }

    private static int buildRemota() throws Exception {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(SERVIDOR + "/update").openConnection();
            c.setRequestProperty("User-Agent", "UMBRA-Client");
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            try (InputStreamReader r = new InputStreamReader(c.getInputStream(), "UTF-8")) {
                JsonObject o = new JsonParser().parse(r).getAsJsonObject();
                if (o.has("url")) link = o.get("url").getAsString();
                return o.get("build").getAsInt();
            }
        } catch (Exception e) {
            log("servidor do UMBRA falhou ao verificar: " + e);
        }
        return buildRemotaGithub();
    }

    private static int buildRemotaGithub() throws Exception {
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
    private static synchronized void registrarTroca(final File novo, final File atual) {
        if (trocaRegistrada) return; // o arquivo baixado e sempre o mesmo; basta registrar uma vez
        trocaRegistrada = true;
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override public void run() {
                if (!novo.isFile()) return;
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
