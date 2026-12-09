package com.github.gabrielnxt99pixel.umbra.online;

import com.github.gabrielnxt99pixel.umbra.perf.UmbraPerf;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.umbra.Umbra;
import com.umbra.cosmetics.SkinManager;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Ponte entre as skins do UMBRA Client (com.umbra.cosmetics.SkinManager) e o UMBRA Online.
 * A sua skin vai para o servidor como PNG 64x64; a dos outros chega como um hash e e baixada de /skin/{hash}.
 */
public final class UmbraSkins {

    static final String BAIXAR = "https://umbra-online.gabrielnxt99.workers.dev/skin/";

    private static final Set<String> conhecidos = new HashSet<String>();

    private UmbraSkins() {}

    private static SkinManager sm() {
        try {
            return Umbra.skins();
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean souEu(String nome) {
        return nome.equalsIgnoreCase(Minecraft.getMinecraft().getSession().getUsername());
    }

    /** Skins que ja vem com o UMBRA: arquivos em assets/umbra/skins, listados em lista.txt (um por linha). */
    private static java.util.List<String> padrao() {
        java.util.List<String> out = new java.util.ArrayList<String>();
        try (java.io.InputStream in = UmbraSkins.class.getResourceAsStream("/assets/umbra/skins/lista.txt")) {
            if (in == null) return out;
            java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(in, "UTF-8"));
            for (String l; (l = r.readLine()) != null; ) if (l.trim().toLowerCase().endsWith(".png")) out.add(l.trim());
        } catch (Throwable ignored) {
        }
        return out;
    }
    private static boolean instaladas;

    /**
     * Copia as skins que vem com o UMBRA para a pasta de skins (uma vez por PC).
     * Se voce apagar alguma, ela nao volta: o arquivo .padrao guarda quais ja foram copiadas.
     */
    public static void instalarPadrao() {
        if (instaladas) return;
        instaladas = true;
        SkinManager s = sm();
        if (s == null) return;
        try {
            java.io.File pasta = s.folder();
            java.io.File marca = new java.io.File(pasta, ".padrao");
            Set<String> feitas = new HashSet<String>();
            if (marca.isFile()) feitas.addAll(java.nio.file.Files.readAllLines(marca.toPath(), java.nio.charset.StandardCharsets.UTF_8));
            boolean mudou = false;
            for (String nome : padrao()) {
                if (feitas.contains(nome)) continue;
                java.io.File destino = new java.io.File(pasta, nome);
                if (!destino.exists()) {
                    java.io.InputStream in = UmbraSkins.class.getResourceAsStream("/assets/umbra/skins/" + nome.replace(' ', '_')); // no jar: sem espaco
                    if (in == null) continue;
                    try {
                        java.nio.file.Files.copy(in, destino.toPath());
                    } finally {
                        in.close();
                    }
                }
                feitas.add(nome);
                mudou = true;
            }
            if (mudou) {
                java.nio.file.Files.write(marca.toPath(), feitas, java.nio.charset.StandardCharsets.UTF_8);
                s.reload();
            }
        } catch (Throwable ignored) {
        }
    }

    /** Skin que esse jogador deve usar, ou null para a skin normal do Minecraft. */
    public static ResourceLocation textura(String nome) {
        SkinManager s = sm();
        if (s == null || nome == null) return null;
        if (souEu(nome)) return s.selfTexture();
        if (!UmbraPerf.mostrarCosmeticosDe(nome)) return null;
        return s.remoteTexture(nome);
    }

    /** true = bracos finos (Alex), false = classicos (Steve), null = o que o Minecraft ja usa. */
    public static Boolean fino(String nome) {
        SkinManager s = sm();
        if (s == null || nome == null) return null;
        if (souEu(nome)) return s.selfTexture() != null ? s.selfSlim() : null;
        if (!UmbraPerf.mostrarCosmeticosDe(nome)) return null;
        return s.remoteSlim(nome);
    }

    /** Versao da sua skin (muda quando voce troca de skin ou de bracos). -1 se o client nao tem skins. */
    static int versao() {
        SkinManager s = sm();
        return s == null ? -1 : s.version();
    }

    /** Mensagem com a sua skin para o servidor ("png" vazio = sem skin). */
    static JsonObject mensagem() {
        SkinManager s = sm();
        JsonObject o = new JsonObject();
        o.addProperty("type", "skin");
        o.addProperty("png", s == null ? "" : s.uploadData());
        o.addProperty("slim", s != null && s.uploadSlim());
        return o;
    }

    /** Skins de quem esta online: { "Nome": { "h": "hash", "s": true } } */
    static synchronized void receber(JsonObject skins) {
        SkinManager s = sm();
        if (s == null) return;
        Set<String> agora = new HashSet<String>();
        for (Map.Entry<String, JsonElement> e : skins.entrySet()) {
            if (!e.getValue().isJsonObject()) continue;
            JsonObject v = e.getValue().getAsJsonObject();
            String hash = v.has("h") ? v.get("h").getAsString() : "";
            boolean slim = v.has("s") && v.get("s").getAsBoolean();
            s.setRemote(e.getKey(), hash, slim, BAIXAR);
            agora.add(e.getKey().toLowerCase());
        }
        for (String velho : conhecidos) if (!agora.contains(velho)) s.setRemote(velho, "", false, BAIXAR);
        conhecidos.clear();
        conhecidos.addAll(agora);
    }

    /** Sem conexao: ninguem tem skin do UMBRA ate reconectar. */
    static synchronized void limpar() {
        SkinManager s = sm();
        if (s != null) s.clearRemote();
        conhecidos.clear();
    }
}
