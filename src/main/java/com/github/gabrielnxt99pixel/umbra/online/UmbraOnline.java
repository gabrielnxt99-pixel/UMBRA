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

    /** Codigos de fechamento que o Worker usa: banido (nao reconecta) e kick (espera 2 minutos). */
    private static final int FECHA_BANIDO = 4003, FECHA_KICK = 4001;
    private static final long ESPERA_NORMAL = 10000L, ESPERA_KICK = 120000L;

    /** true depois de receber "banned": nao reconecta mais e as funcoes online ficam desligadas */
    private static volatile boolean banido = false;
    /** espera da proxima reconexao (vira 2 minutos depois de um kick) */
    private static volatile long proximaEspera = ESPERA_NORMAL;

    private UmbraOnline() {}

    /** Chame depois que o jogo abrir, ex.: conectar(Minecraft.getMinecraft().getSession().getUsername()) */
    public static synchronized void conectar(String nome) {
        meuNome = nome;
        if (banido) return; // banido: nao conecta de novo nesta sessao
        encerrado = false;
        try {
            String capa = UmbraCapes.selecionada();
            if (capa == null) capa = "";
            capaEnviada = capa;
            URI uri = new URI(ENDERECO + "?name=" + URLEncoder.encode(nome, "UTF-8")
                    + "&cape=" + URLEncoder.encode(capa, "UTF-8")
                    + "&iid=" + URLEncoder.encode(UmbraAdmin.idInstalacao(), "UTF-8"));
            conexao = new WebSocketClient(uri) {
                @Override public void onOpen(ServerHandshake h) {
                    if (this != conexao) return;
                    proximaEspera = ESPERA_NORMAL;
                    enviarCosmeticos();
                    skinEnviada = -2; // manda a skin de novo nesta conexao
                    atualizarMinhaSkin();
                    servidorEnviado = null; // e o servidor em que voce esta
                    atualizarMeuServidor();
                    mostrar(EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.GRAY + "Conectado ao chat do UMBRA.");
                }
                @Override public void onMessage(String msg) {
                    if (this == conexao) tratar(msg);
                }
                @Override public void onClose(int code, String reason, boolean remote) {
                    if (this != conexao) return; // conexao antiga (ex.: trocada pelo /ub login): ignora
                    ONLINE.clear();
                    ONLINE_LOWER.clear();
                    CAPAS.clear();
                    SERVIDORES.clear();
                    com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.conexaoPerdida();
                    UmbraSkins.limpar();
                    if (code == FECHA_BANIDO) {
                        // caso a mensagem "banned" nao tenha chegado antes do fechamento
                        foiBanido(reason != null && reason.startsWith("banido: ") ? reason.substring(8) : reason);
                        return;
                    }
                    if (code == FECHA_KICK) proximaEspera = ESPERA_KICK;
                    reconectarDepois();
                }
                @Override public void onError(Exception ex) { /* onClose e chamado em seguida */ }
            };
            // a chave de admin vai no cabecalho do WebSocket, nunca na URL
            String chave = UmbraAdmin.chave();
            if (chave != null) conexao.addHeader("X-Umbra-Key", chave);
            conexao.setConnectionLostTimeout(60); // manda ping a cada 60s
            conexao.connect();
        } catch (Exception e) {
            reconectarDepois();
        }
    }

    /** Depois do /ub login: fecha a conexao atual e abre outra ja mandando a chave salva. */
    public static synchronized void reconectar() {
        if (meuNome == null) meuNome = Minecraft.getMinecraft().getSession().getUsername();
        banido = false; // admin entra mesmo se o IP estiver banido; se nao for admin, o Worker recusa de novo
        proximaEspera = ESPERA_NORMAL;
        WebSocketClient velha = conexao;
        conexao = null;
        if (velha != null) {
            try { velha.close(); } catch (Exception ignored) {}
        }
        conectar(meuNome);
    }

    /** true se este client foi banido do UMBRA (as funcoes online ficam desligadas) */
    public static boolean estaBanido() {
        return banido;
    }

    /** Recebeu "banned": avisa, para de reconectar e desliga chat, lista online, cosmeticos e texturas dos outros. */
    private static synchronized void foiBanido(String motivo) {
        if (banido) return;
        banido = true;
        encerrado = true;
        ONLINE.clear();
        ONLINE_LOWER.clear();
        CAPAS.clear();
        SERVIDORES.clear();
        com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.conexaoPerdida();
        UmbraSkins.limpar();
        try {
            com.github.gabrielnxt99pixel.umbra.cosmetics.UmbraCosmetics.receber(new JsonObject());
        } catch (Throwable ignored) {}
        if (motivo == null || motivo.trim().isEmpty()) motivo = "sem motivo";
        mostrar(EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.RED + "Você foi banido do UMBRA: " + motivo);
        UmbraBan.banir(motivo); // sai do servidor na hora e trava o client na tela de banido
        WebSocketClient c = conexao;
        if (c != null) {
            try { c.close(); } catch (Exception ignored) {}
        }
    }

    /** Manda um comando de admin para o Worker (que confere a permissao e responde com "admin_resp"). */
    public static void enviarAdmin(String cmd, String nick, String motivo, String texto) {
        if (banido) {
            mostrar(EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.RED + "Você está banido do UMBRA.");
            return;
        }
        if (conexao == null || !conexao.isOpen()) {
            mostrar(EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.RED + "Sem conexão com o UMBRA.");
            return;
        }
        JsonObject o = new JsonObject();
        o.addProperty("type", "admin");
        o.addProperty("cmd", cmd);
        if (nick != null) o.addProperty("nick", nick);
        if (motivo != null && !motivo.isEmpty()) o.addProperty("reason", motivo);
        if (texto != null) o.addProperty("text", texto);
        conexao.send(o.toString());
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

    /** servidor de Minecraft em que cada um esta (nick minusculo -> endereco, "singleplayer" ou "" = menu) */
    private static final Map<String, String> SERVIDORES = new ConcurrentHashMap<String, String>();
    private static volatile String servidorEnviado;

    /** endereco do servidor em que esse jogador esta, "singleplayer", "" (no menu) ou null (nao sabemos) */
    public static String servidorDe(String nome) {
        return nome == null ? null : SERVIDORES.get(nome.toLowerCase());
    }

    /** o servidor em que VOCE esta agora, no mesmo formato */
    public static String meuServidor() {
        try {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
            if (mc.theWorld == null) return "";
            if (mc.isSingleplayer()) return "singleplayer";
            net.minecraft.client.multiplayer.ServerData d = mc.getCurrentServerData();
            if (d == null || d.serverIP == null) return "";
            String ip = d.serverIP.trim().toLowerCase();
            if (ip.endsWith(":25565")) ip = ip.substring(0, ip.length() - 6);
            if (ip.endsWith(".")) ip = ip.substring(0, ip.length() - 1);
            return ip;
        } catch (Throwable t) {
            return "";
        }
    }

    /** manda uma mensagem pronta para o Worker; false se nao estiver conectado */
    public static boolean enviarJson(JsonObject o) {
        WebSocketClient c = conexao;
        if (banido || c == null || !c.isOpen()) return false;
        try {
            c.send(o.toString());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Avisa o servidor do UMBRA quando voce entra ou sai de um servidor (chamado a cada segundo). */
    public static void atualizarMeuServidor() {
        if (conexao == null || !conexao.isOpen()) return;
        String sv = meuServidor();
        if (sv.equals(servidorEnviado)) return;
        JsonObject o = new JsonObject();
        o.addProperty("type", "server");
        o.addProperty("server", sv);
        conexao.send(o.toString());
        servidorEnviado = sv;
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
        mostrar(EnumChatFormatting.GOLD + "[UMBRA] " + estrela + EnumChatFormatting.WHITE + quem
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
        if (banido) {
            mostrar(EnumChatFormatting.RED + "[UMBRA] Você está banido do UMBRA.");
            return;
        }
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
        if (encerrado || banido || meuNome == null) return;
        long espera = proximaEspera;
        timer.schedule(new TimerTask() {
            @Override public void run() { if (!encerrado && !banido) conectar(meuNome); }
        }, espera);
    }

    private static void tratar(String bruto) {
        JsonObject o;
        try { o = new JsonParser().parse(bruto).getAsJsonObject(); } catch (Exception e) { return; }
        String tipo = o.has("type") ? o.get("type").getAsString() : "";

        // ---------- admin e banimento ----------
        if ("banned".equals(tipo)) {
            foiBanido(texto(o, "reason"));
            return;
        }
        if ("kicked".equals(tipo)) {
            proximaEspera = ESPERA_KICK;
            mostrar(EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.RED + "Você foi desconectado por um admin: "
                    + texto(o, "reason") + EnumChatFormatting.GRAY + " (reconectando em 2 minutos)");
            return;
        }
        if ("admin_ok".equals(tipo)) {
            mostrar(EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.GREEN + "Conectado como admin.");
            return;
        }
        if ("admin_invalido".equals(tipo)) {
            mostrar(EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.RED + "Chave de admin inválida");
            return;
        }
        if ("admin_resp".equals(tipo)) {
            boolean ok = o.has("ok") && o.get("ok").getAsBoolean();
            mostrar(EnumChatFormatting.GOLD + "[UMBRA] " + (ok ? EnumChatFormatting.GREEN : EnumChatFormatting.RED) + texto(o, "text"));
            return;
        }
        // ---------- conquistas e .config ----------
        if ("stats".equals(tipo)) {
            com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.receberStats(o);
            return;
        }
        if ("conquista".equals(tipo)) {
            com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.avisoConquista(texto(o, "name"), texto(o, "id"));
            return;
        }
        if ("cfg_code".equals(tipo)) {
            UmbraConfigShare.codigoRecebido(texto(o, "code"));
            return;
        }
        if ("cfg_data".equals(tipo)) {
            UmbraConfigShare.dadosRecebidos(texto(o, "code"), texto(o, "nome"), texto(o, "data"));
            return;
        }
        if ("cfg_erro".equals(tipo)) {
            UmbraConfigShare.erro(texto(o, "text"));
            return;
        }

        if ("anuncio".equals(tipo)) {
            mostrar(EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.GOLD + "[Anúncio] " + EnumChatFormatting.YELLOW + texto(o, "text"));
            return;
        }

        if (o.has("online")) {
            UmbraBan.liberar(); // o Worker aceitou a conexao: se estava banido aqui, foi desbanido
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

        if (o.has("perfis") && o.get("perfis").isJsonObject()) {
            com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.receberPerfis(o.getAsJsonObject("perfis"));
        }

        if (o.has("servers") && o.get("servers").isJsonObject()) {
            SERVIDORES.clear();
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("servers").entrySet()) {
                if (e.getValue().isJsonPrimitive()) SERVIDORES.put(e.getKey().toLowerCase(), e.getValue().getAsString());
            }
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
            if ("join".equals(tipo) && o.has("novo") && o.get("novo").getAsBoolean() && !quem.equalsIgnoreCase(meuNome) && ehAmigo(quem)) {
                com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.evento("recrutador");
            }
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
            mostrar(EnumChatFormatting.GOLD + "[UMBRA] "
                    + EnumChatFormatting.WHITE + o.get("name").getAsString()
                    + EnumChatFormatting.GRAY + ": " + o.get("text").getAsString());
        }
    }

    private static String texto(JsonObject o, String campo) {
        return o.has(campo) && !o.get(campo).isJsonNull() ? o.get(campo).getAsString() : "";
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
