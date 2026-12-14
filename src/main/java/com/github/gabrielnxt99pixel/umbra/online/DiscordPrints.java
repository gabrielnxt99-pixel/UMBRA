package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

/**
 * Envia prints para um canal do Discord por webhook.
 * O link fica SO no PC do jogador (config/umbra-discord.txt): nunca no codigo nem no GitHub.
 */
public final class DiscordPrints {

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final Pattern WEBHOOK = Pattern.compile(
            "^https://(?:(?:canary|ptb)\\.)?discord(?:app)?\\.com/api/(?:v\\d+/)?webhooks/\\d{5,25}/[A-Za-z0-9_\\-]{20,100}$");
    private static final String PREFIXO = EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.RESET;

    private static String url;
    private static boolean carregado;

    private DiscordPrints() {}

    private static File arquivo() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/umbra-discord.txt");
    }

    public static synchronized String url() {
        if (!carregado) {
            carregado = true;
            try {
                File f = arquivo();
                if (f.isFile()) {
                    String s = new String(Files.readAllBytes(f.toPath()), UTF8).trim();
                    url = WEBHOOK.matcher(s).matches() ? s : null;
                }
            } catch (Exception ignored) {
            }
        }
        return url;
    }

    public static boolean linkValido(String s) {
        return s != null && WEBHOOK.matcher(s.trim()).matches();
    }

    /** salva (ou apaga, com null) o link do webhook */
    public static synchronized void definir(String novo) throws Exception {
        File f = arquivo();
        if (novo == null) {
            url = null;
            if (f.isFile() && !f.delete()) throw new Exception("nao consegui apagar " + f.getName());
        } else {
            f.getParentFile().mkdirs();
            Files.write(f.toPath(), novo.trim().getBytes(UTF8));
            url = novo.trim();
        }
        carregado = true;
    }

    /** link sem a parte secreta, para mostrar no chat */
    public static String mascarado(String u) {
        if (u == null) return "-";
        int i = u.lastIndexOf('/');
        return u.substring(0, i + 1) + u.substring(i + 1, Math.min(u.length(), i + 5)) + "...";
    }

    /** true se os prints devem ir para o Discord agora */
    public static boolean ativo() {
        return com.umbra.module.impl.DiscordPrintsModule.ligado() && url() != null;
    }

    public static boolean salvarNaPasta() {
        return com.umbra.module.impl.DiscordPrintsModule.SALVAR_PASTA.value;
    }

    /** envia em segundo plano; se falhar e o print nao foi salvo, salva em 'reserva' para nao perder */
    public static void enviar(final BufferedImage img, final File reserva, final boolean jaSalvo) {
        final String link = url();
        if (link == null || img == null) return;
        final String legenda = legenda();
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                String erro = null;
                try {
                    ByteArrayOutputStream png = new ByteArrayOutputStream();
                    ImageIO.write(img, "png", png);
                    int code = postar(link, legenda, png.toByteArray(), reserva != null ? reserva.getName() : "print.png");
                    if (code < 200 || code >= 300) erro = code == 404 || code == 401 ? "link do webhook invalido ou apagado (use .discord <link>)" : "Discord respondeu " + code;
                } catch (Throwable e) {
                    erro = e.getClass().getSimpleName() + (e.getMessage() != null ? ": " + e.getMessage() : "");
                }
                if (erro == null) {
                    avisar(EnumChatFormatting.GREEN + "Print enviado pro Discord ✔");
                    return;
                }
                String extra = "";
                if (!jaSalvo && reserva != null) {
                    try {
                        reserva.getParentFile().mkdirs();
                        ImageIO.write(img, "png", reserva);
                        extra = EnumChatFormatting.GRAY + " Salvei na pasta: " + reserva.getName();
                    } catch (Throwable e2) {
                        extra = EnumChatFormatting.GRAY + " Tambem nao consegui salvar na pasta.";
                    }
                }
                avisar(EnumChatFormatting.RED + "Nao consegui enviar o print pro Discord: " + erro + "." + extra);
            }
        }, "UMBRA-DiscordPrint");
        t.setDaemon(true);
        t.start();
    }

    private static String legenda() {
        Minecraft mc = Minecraft.getMinecraft();
        String nick = mc.getSession() != null ? mc.getSession().getUsername() : "?";
        String sv = UmbraOnline.meuServidor();
        String onde = sv.isEmpty() ? "no menu" : sv.equals("singleplayer") ? "no singleplayer" : "em " + sv;
        String hora = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
        return "📸 Print de **" + nick.replace("*", "").replace("_", "\\_") + "** " + onde + " • " + hora;
    }

    private static int postar(String link, String texto, byte[] png, String nomeArquivo) throws Exception {
        String limite = "----UMBRA" + Long.toHexString(System.nanoTime());
        HttpURLConnection c = (HttpURLConnection) new URL(link + (link.contains("?") ? "&" : "?") + "wait=true").openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(30000);
        c.setDoOutput(true);
        c.setRequestMethod("POST");
        c.setRequestProperty("User-Agent", "UmbraClient");
        c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + limite);
        String json = "{\"content\":" + jsonTexto(texto) + ",\"username\":\"UMBRA Client\",\"allowed_mentions\":{\"parse\":[]}}";
        OutputStream o = c.getOutputStream();
        try {
            o.write(("--" + limite + "\r\nContent-Disposition: form-data; name=\"payload_json\"\r\nContent-Type: application/json\r\n\r\n").getBytes(UTF8));
            o.write(json.getBytes(UTF8));
            o.write(("\r\n--" + limite + "\r\nContent-Disposition: form-data; name=\"files[0]\"; filename=\"" + nomeArquivo.replace("\"", "")
                    + "\"\r\nContent-Type: image/png\r\n\r\n").getBytes(UTF8));
            o.write(png);
            o.write(("\r\n--" + limite + "--\r\n").getBytes(UTF8));
        } finally {
            o.close();
        }
        int code = c.getResponseCode();
        try {
            InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
            if (in != null) in.close();
        } catch (Exception ignored) {
        }
        return code;
    }

    private static String jsonTexto(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char ch : s.toCharArray()) {
            if (ch == '"' || ch == '\\') b.append('\\').append(ch);
            else if (ch < 0x20) b.append(String.format("\\u%04x", (int) ch));
            else b.append(ch);
        }
        return b.append('"').toString();
    }

    private static void avisar(final String s) {
        final Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(new Runnable() {
            @Override public void run() {
                if (mc.thePlayer != null) mc.thePlayer.addChatMessage(new ChatComponentText(PREFIXO + s));
            }
        });
    }
}
