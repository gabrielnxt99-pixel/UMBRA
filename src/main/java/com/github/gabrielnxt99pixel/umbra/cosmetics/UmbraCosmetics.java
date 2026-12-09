package com.github.gabrielnxt99pixel.umbra.cosmetics;

import com.github.gabrielnxt99pixel.umbra.online.UmbraOnline;
import com.github.gabrielnxt99pixel.umbra.perf.UmbraPerf;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

import java.awt.Color;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cosmeticos do UMBRA: aura, asas, pet (mini dragoes) e luvas.
 * Cada um e salvo como "estilo_cor" (ex.: "dragon_umbra"); vazio = desligado.
 * As escolhas vao para o servidor do UMBRA e aparecem para os outros usuarios.
 */
public final class UmbraCosmetics {

    public static final String AURA = "aura", WINGS = "wings", PET = "pet", GLOVES = "gloves";
    public static final String[] CATEGORIAS = {AURA, WINGS, PET, GLOVES};

    /** Estilos de cada categoria (id -> nome na tela). */
    public static final Map<String, String[][]> ESTILOS = new LinkedHashMap<String, String[][]>();
    static {
        ESTILOS.put(AURA, new String[][]{{"halo", "Halo"}, {"orbs", "Orbs"}, {"full", "Full"}});
        ESTILOS.put(WINGS, new String[][]{{"galaxy", "Galaxy"}, {"crystal", "Crystal"}, {"prism", "Rainbow"},
                {"chains", "Chains"}, {"seraph", "Seraph"}, {"dragon", "Dragon"}, {"angel", "Angel"}, {"demon", "Demon"}});
        ESTILOS.put(PET, new String[][]{{"dragon1", "1 Dragon"}, {"dragon2", "2 Dragons"}, {"dragon3", "3 Dragons"}});
        ESTILOS.put(GLOVES, new String[][]{{"classic", "Classic"}, {"boxing", "Boxing"}});
    }

    /** Paleta de cores (id, nome, cor principal, cor de detalhe). */
    public static final String[] CORES = {"umbra", "city", "gold", "inferno", "emerald", "ice", "rose", "shadow", "white", "rainbow"};
    private static final Map<String, int[]> RGB = new LinkedHashMap<String, int[]>();
    private static final Map<String, String> NOME_COR = new LinkedHashMap<String, String>();
    static {
        cor("umbra", "Umbra", 0x8A5CD6, 0x1C0F33);
        cor("city", "City", 0x6CABDD, 0x1C2C5B);
        cor("gold", "Gold", 0xFFC83D, 0x7A4E00);
        cor("inferno", "Inferno", 0xFF5A1C, 0x5A0A02);
        cor("emerald", "Emerald", 0x3DDC84, 0x0B3D22);
        cor("ice", "Ice", 0x8FE9FF, 0x1F4E66);
        cor("rose", "Rose", 0xFF6FB5, 0x5C1036);
        cor("shadow", "Shadow", 0x3A3A44, 0x08080C);
        cor("white", "White", 0xF4F4FA, 0x9AA3B5);
        cor("rainbow", "Rainbow", 0xFFFFFF, 0x444444);
    }

    private static void cor(String id, String nome, int principal, int detalhe) {
        RGB.put(id, new int[]{principal, detalhe});
        NOME_COR.put(id, nome);
    }

    public static String nomeCor(String id) {
        String n = NOME_COR.get(id);
        return n == null ? id : n;
    }

    /** Cor principal (rainbow muda com o tempo). */
    public static int principal(String cor, float t) {
        if ("rainbow".equals(cor)) return Color.HSBtoRGB((t * 0.01f) % 1f, 0.75f, 1f) & 0xFFFFFF;
        int[] c = RGB.get(cor);
        return c == null ? 0x8A5CD6 : c[0];
    }

    public static int detalhe(String cor, float t) {
        if ("rainbow".equals(cor)) return Color.HSBtoRGB((t * 0.01f + 0.5f) % 1f, 0.8f, 0.45f) & 0xFFFFFF;
        int[] c = RGB.get(cor);
        return c == null ? 0x1C0F33 : c[1];
    }

    public static int swatch(String cor) {
        if ("rainbow".equals(cor)) return Color.HSBtoRGB((System.currentTimeMillis() % 3000) / 3000f, 0.75f, 1f) & 0xFFFFFF;
        return RGB.get(cor)[0];
    }

    // ---------- escolha deste jogador ----------
    private static final Map<String, String> meus = new ConcurrentHashMap<String, String>();
    /** Ultima cor escolhida por categoria (para lembrar a cor quando religar). */
    private static final Map<String, String> ultimaCor = new ConcurrentHashMap<String, String>();
    /** Cosmeticos dos outros jogadores (nome em minusculas -> categoria -> valor). */
    public static final Map<String, Map<String, String>> OUTROS = new ConcurrentHashMap<String, Map<String, String>>();

    private UmbraCosmetics() {}

    /** Asas desenhadas (textura propria): a cor nao muda nada nelas. */
    public static boolean temCoresProprias(String categoria, String estilo) {
        return WINGS.equals(categoria) && LayerUmbraCosmetics.asaDesenhada(estilo) != null;
    }

    public static String estilo(String valor) {
        if (valor == null || valor.isEmpty()) return "";
        int i = valor.indexOf('_');
        return i < 0 ? valor : valor.substring(0, i);
    }

    public static String corDe(String valor) {
        if (valor == null) return "umbra";
        int i = valor.indexOf('_');
        return i < 0 ? "umbra" : valor.substring(i + 1);
    }

    public static String meu(String categoria) {
        String v = meus.get(categoria);
        return v == null ? "" : v;
    }

    public static String corEscolhida(String categoria) {
        String v = meus.get(categoria);
        if (v != null && !v.isEmpty()) return corDe(v);
        String u = ultimaCor.get(categoria);
        return u == null ? "umbra" : u;
    }

    public static void escolherEstilo(String categoria, String estilo) {
        if (estilo == null || estilo.isEmpty()) meus.remove(categoria);
        else meus.put(categoria, estilo + "_" + corEscolhida(categoria));
        mudou();
    }

    public static void escolherCor(String categoria, String cor) {
        ultimaCor.put(categoria, cor);
        String est = estilo(meu(categoria));
        if (!est.isEmpty()) meus.put(categoria, est + "_" + cor);
        mudou();
    }

    private static void mudou() {
        salvar();
        UmbraOnline.enviarCosmeticos();
    }

    public static JsonObject meusJson() {
        JsonObject o = new JsonObject();
        for (Map.Entry<String, String> e : meus.entrySet()) o.addProperty(e.getKey(), e.getValue());
        return o;
    }

    /** O que desenhar nesse jogador (respeita as opcoes de cosmeticos do FPS Boost). */
    public static String de(String nome, String categoria) {
        if (nome == null) return "";
        Minecraft mc = Minecraft.getMinecraft();
        if (nome.equalsIgnoreCase(mc.getSession().getUsername())) return meu(categoria);
        if (!UmbraPerf.mostrarCosmeticosDe(nome)) return "";
        Map<String, String> m = OUTROS.get(nome.toLowerCase());
        if (m == null) return "";
        String v = m.get(categoria);
        return v == null ? "" : v;
    }

    public static void receber(JsonObject todos) {
        OUTROS.clear();
        for (Map.Entry<String, JsonElement> e : todos.entrySet()) {
            if (!e.getValue().isJsonObject()) continue;
            Map<String, String> m = new ConcurrentHashMap<String, String>();
            for (Map.Entry<String, JsonElement> c : e.getValue().getAsJsonObject().entrySet()) {
                m.put(c.getKey(), c.getValue().getAsString());
            }
            OUTROS.put(e.getKey().toLowerCase(), m);
        }
    }

    // ---------- salvar / carregar ----------
    private static File arquivo() {
        File dir;
        try {
            dir = com.umbra.Umbra.configDir();
        } catch (Throwable t) {
            dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        }
        dir.mkdirs();
        return new File(dir, "umbra-cosmetics.json");
    }

    public static void carregar() {
        try {
            File f = arquivo();
            if (!f.isFile()) return;
            try (InputStreamReader r = new InputStreamReader(new FileInputStream(f), "UTF-8")) {
                JsonObject o = new JsonParser().parse(r).getAsJsonObject();
                for (String c : CATEGORIAS) {
                    if (o.has(c)) {
                        String v = o.get(c).getAsString();
                        if (!v.isEmpty()) meus.put(c, v);
                    }
                    if (o.has(c + "Color")) ultimaCor.put(c, o.get(c + "Color").getAsString());
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static void salvar() {
        try {
            JsonObject o = meusJson();
            for (Map.Entry<String, String> e : ultimaCor.entrySet()) o.addProperty(e.getKey() + "Color", e.getValue());
            try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(arquivo()), "UTF-8")) {
                w.write(o.toString());
            }
        } catch (Exception ignored) {
        }
    }
}
