package com.github.gabrielnxt99pixel.umbra.online;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Conexao do UMBRA com o backend na Cloudflare (chat entre usuarios + lista online).
 * Requer a biblioteca org.java-websocket:Java-WebSocket embutida (shade) no jar do mod.
 */
public final class UmbraOnline {

    // Troque pelo endereco que o "wrangler deploy" mostrar
    private static final String ENDERECO = "wss://umbra-online.gabrielnxt99.workers.dev/ws";

    /** Jogadores do UMBRA online agora (seguro para ler de qualquer thread, ex.: no HUD). */
    public static final List<String> ONLINE = new CopyOnWriteArrayList<String>();
    private static final java.util.Set<String> ONLINE_LOWER =
            java.util.Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    /** Capa escolhida por cada jogador online (nome em minusculas -> id da capa). */
    public static final Map<String, String> CAPAS = new ConcurrentHashMap<String, String>();

    private static volatile String capaEnviada = null;
    private static volatile int skinEnviada = -2;

    private static WebSocketClient conexao;
    private static String meuNome;
    private static boolean encerrado = false;
    private static final Timer timer = new Timer("UMBRA-Online", true);

    private UmbraOnline() {}

    /** Chame depois que o jogo abrir, ex.: conectar(Minecraft.getMinecraft().getSession().getUsername()) */
    public static synchronized void conectar(String nome) {
        meuNome = nome;
        encerrado = false;
        try {
            String capa = UmbraCapes.selecionada();
            if (capa == null) capa = "";
            capaEnviada = capa;
            URI uri = new URI(ENDERECO + "?name=" + URLEncoder.encode(nome, "UTF-8")
                    + "&cape=" + URLEncoder.encode(capa, "UTF-8"));
            conexao = new WebSocketClient(uri) {
                @Override public void onOpen(ServerHandshake h) {
                    enviarCosmeticos();
                    skinEnviada = -2; // manda a skin de novo nesta conexao
                    atualizarMinhaSkin();
                    mostrar(EnumChatFormatting.DARK_PURPLE + "[UMBRA] " + EnumChatFormatting.GRAY + "Conectado ao chat do UMBRA.");
                }
                @Override public void onMessage(String msg) { tratar(msg); }
                @Override public void onClose(int code, String reason, boolean remote) {
                    ONLINE.clear();
                    ONLINE_LOWER.clear();
                    CAPAS.clear();
                    UmbraSkins.limpar();
                    reconectarDepois();
                }
                @Override public void onError(Exception ex) { /* onClose e chamado em seguida */ }
            };
            conexao.setConnectionLostTimeout(60); // manda ping a cada 60s
            conexao.connect();
        } catch (Exception e) {
            reconectarDepois();
        }
    }

    /** true se esse nick esta na lista de amigos do UMBRA Client */
    private static boolean ehAmigo(String nome) {
        try {
            Object amigos = Class.forName("com.umbra.Umbra").getMethod("friends").invoke(null);
            return (Boolean) amigos.getClass().getMethod("isFriend", String.class).invoke(amigos, nome);
        } catch (Throwable t) {
            return false;
        }
    }

    /** id da capa que esse jogador escolheu no UMBRA, ou null */
    public static String capaDe(String nome) {
        return nome == null ? null : CAPAS.get(nome.toLowerCase());
    }

    /** Avisa o servidor quando voce troca de capa no menu do UMBRA (chamado a cada segundo). */
    public static void atualizarMinhaCapa() {
        String capa = UmbraCapes.selecionada();
        if (capa == null || conexao == null || !conexao.isOpen()) return;
        if (capa.equals(capaEnviada)) return;
        JsonObject o = new JsonObject();
        o.addProperty("type", "cape");
        o.addProperty("cape", capa);
        conexao.send(o.toString());
        capaEnviada = capa;
    }

    /** Avisa o servidor quando voce troca de skin (ou de bracos) no menu do UMBRA (chamado a cada segundo). */
    public static void atualizarMinhaSkin() {
        int v = UmbraSkins.versao();
        if (v == -1 || v == skinEnviada || conexao == null || !conexao.isOpen()) return;
        conexao.send(UmbraSkins.mensagem().toString());
        skinEnviada = v;
    }

    /** Quem saiu ha pouco (nome em minusculas -> hora). Se voltar em ate 45 s, nao aparece nada no chat. */
    private static final Map<String, Long> SAIDAS = new ConcurrentHashMap<String, Long>();
    private static final long ESPERA_SAIDA = 45000L;

    private static void avisoEntrouSaiu(String quem, boolean entrou) {
        String estrela = ehAmigo(quem) ? EnumChatFormatting.GOLD + "\u2605 " : "";
        mostrar(EnumChatFormatting.DARK_PURPLE + "[UMBRA] " + estrela + EnumChatFormatting.WHITE + quem
                + (entrou ? EnumChatFormatting.GREEN + " entrou no UMBRA" : EnumChatFormatting.RED + " saiu do UMBRA"));
    }

    /** Manda para o servidor os cosmeticos escolhidos (aura, asas, pet, luvas). */
    public static void enviarCosmeticos() {
        if (conexao == null || !conexao.isOpen()) return;
        JsonObject o = new JsonObject();
        o.addProperty("type", "cosm");
        o.add("cosm", com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmetics.meusJson());
        conexao.send(o.toString());
    }

    /** true se esse jogador esta com o UMBRA aberto agora */
    public static boolean temUmbra(String nome) {
        return nome != null && ONLINE_LOWER.contains(nome.toLowerCase());
    }

    public static void enviarChat(String texto) {
        if (conexao == null || !conexao.isOpen()) {
            mostrar(EnumChatFormatting.RED + "[UMBRA] Sem conexao com o chat.");
            return;
        }
        JsonObject o = new JsonObject();
        o.addProperty("type", "chat");
        o.addProperty("text", texto);
        conexao.send(o.toString());
    }

    public static synchronized void desconectar() {
        encerrado = true;
        if (conexao != null) conexao.close();
    }

    private static void reconectarDepois() {
        if (encerrado || meuNome == null) return;
        timer.schedule(new TimerTask() {
            @Override public void run() { if (!encerrado) conectar(meuNome); }
        }, 10000);
    }

    private static void tratar(String bruto) {
        JsonObject o;
        try { o = new JsonParser().parse(bruto).getAsJsonObject(); } catch (Exception e) { return; }
        String tipo = o.has("type") ? o.get("type").getAsString() : "";

        if (o.has("online")) {
            JsonArray arr = o.getAsJsonArray("online");
            ONLINE.clear();
            ONLINE_LOWER.clear();
            for (JsonElement el : arr) {
                ONLINE.add(el.getAsString());
                ONLINE_LOWER.add(el.getAsString().toLowerCase());
            }
        }

        if (o.has("cosm") && o.get("cosm").isJsonObject()) {
            com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmetics.receber(o.getAsJsonObject("cosm"));
        }

        if (o.has("skins") && o.get("skins").isJsonObject()) {
            UmbraSkins.receber(o.getAsJsonObject("skins"));
        }

        if (o.has("capes") && o.get("capes").isJsonObject()) {
            JsonObject capes = o.getAsJsonObject("capes");
            CAPAS.clear();
            for (Map.Entry<String, JsonElement> e : capes.entrySet()) {
                CAPAS.put(e.getKey().toLowerCase(), e.getValue().getAsString());
            }
        }

        if (("join".equals(tipo) || "leave".equals(tipo)) && o.has("name") && !o.get("name").isJsonNull()) {
            final String quem = o.get("name").getAsString();
            if (!quem.equalsIgnoreCase(meuNome)) {
                final String chave = quem.toLowerCase();
                if ("leave".equals(tipo)) {
                    // espera um pouco: se a pessoa voltar logo (trocou de servidor, conexao piscou), nao avisa nada
                    final long quando = System.currentTimeMillis();
                    SAIDAS.put(chave, quando);
                    timer.schedule(new TimerTask() {
                        @Override public void run() {
                            Long t = SAIDAS.get(chave);
                            if (t == null || t != quando || temUmbra(quem)) return;
                            SAIDAS.remove(chave);
                            avisoEntrouSaiu(quem, false);
                        }
                    }, ESPERA_SAIDA);
                } else {
                    // voltou antes do aviso de saida: e so uma reconexao, nao avisa
                    if (SAIDAS.remove(chave) == null) avisoEntrouSaiu(quem, true);
                }
            }
        }

        if ("chat".equals(tipo)) {
            mostrar(EnumChatFormatting.DARK_PURPLE + "[UMBRA] "
                    + EnumChatFormatting.WHITE + o.get("name").getAsString()
                    + EnumChatFormatting.GRAY + ": " + o.get("text").getAsString());
        }
    }

    /** Mensagens chegam numa thread de rede; o chat do Minecraft so pode ser mexido na thread principal. */
    private static void mostrar(final String texto) {
        final Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(new Runnable() {
            @Override public void run() {
                if (mc.thePlayer != null) mc.thePlayer.addChatMessage(new ChatComponentText(texto));
            }
        });
    }
}
