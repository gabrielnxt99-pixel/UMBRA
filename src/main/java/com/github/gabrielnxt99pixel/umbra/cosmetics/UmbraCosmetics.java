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

    public static final String AURA = "aura", WINGS = "wings", PET = "pet", GLOVES = "gloves", HAT = "hat", ACC = "acc";
    public static final String[] CATEGORIAS = {WINGS, HAT, ACC, AURA, GLOVES, PET};

    /** Estilos de cada categoria (id -> nome na tela). */
    public static final Map<String, String[][]> ESTILOS = new LinkedHashMap<String, String[][]>();
    static {
        ESTILOS.put(WINGS, juntar(CosmeticosUmbra.ASAS, new String[][]{{"galaxy", "Galaxy Wings"}, {"crystal", "Crystal Wings"}, {"prism", "Rainbow Wings"},
                {"chains", "Chained Wings"}, {"seraph", "Seraph Wings"}, {"dragon", "Dragon Wings"}, {"angel", "Angel Wings"}, {"demon", "Demon Wings"}}));
        ESTILOS.put(HAT, juntar(CosmeticosUmbra.CHAPEUS, new String[][]{{"crown", "Crown"}, {"halo", "Angel Halo"}, {"horns", "Horns"},
                {"tophat", "Top Hat"}, {"wizard", "Wizard Hat"}, {"ears", "Cat Ears"}}));
        ESTILOS.put(ACC, new String[][]{{"earmuffs", "Earmuffs"}, {"shades", "Shades"}, {"bandana", "Bandana"},
                {"scarf", "Scarf"}, {"backpack", "Backpack"}});
        String[][] aurasAntigas = {{"sparks", "Small Particles"}, {"halo", "Halo"}, {"orbs", "Orbs"},
                {"spiral", "Spiral"}, {"full", "Halo + Orbs"}};
        String[][] auras = new String[AurasUmbra.LISTA.length + aurasAntigas.length][];
        System.arraycopy(AurasUmbra.LISTA, 0, auras, 0, AurasUmbra.LISTA.length);
        System.arraycopy(aurasAntigas, 0, auras, AurasUmbra.LISTA.length, aurasAntigas.length);
        ESTILOS.put(AURA, auras);
        ESTILOS.put(GLOVES, juntar(CosmeticosUmbra.MAOS, new String[][]{{"flame", "Flame Hands"}, {"frost", "Frost Hands"}, {"void", "Void Hands"},
                {"toxic", "Toxic Hands"}, {"storm", "Storm Hands"}, {"classic", "Gloves"}, {"boxing", "Boxing Gloves"}}));
        String[][] antigos = {{"dragon1", "Mini Dragon"}, {"dragon2", "Dragon Duo"}, {"dragon3", "Dragon Trio"},
                {"phoenix", "Phoenix"}, {"wisps", "Wisps"}};
        String[][] pets = new String[PetsUmbra.LISTA.length + antigos.length][];
        System.arraycopy(PetsUmbra.LISTA, 0, pets, 0, PetsUmbra.LISTA.length);
        System.arraycopy(antigos, 0, pets, PetsUmbra.LISTA.length, antigos.length);
        ESTILOS.put(PET, pets);
    }

    private static String[][] juntar(String[][] a, String[][] b) {
        String[][] r = new String[a.length + b.length][];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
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
        if (WINGS.equals(categoria)) return LayerUmbraCosmetics.asaDesenhada(estilo) != null || CosmeticosUmbra.existe(estilo);
        if (GLOVES.equals(categoria)) return LayerUmbraCosmetics.luvaTematica(estilo) || CosmeticosUmbra.existe(estilo);
        if (HAT.equals(categoria)) return CosmeticosUmbra.existe(estilo);
        if (PET.equals(categoria)) return PetsUmbra.existe(estilo);
        if (AURA.equals(categoria)) return AurasUmbra.existe(estilo);
        return false;
    }

    public static String estilo(String valor) {
        if (valor == null || valor.isEmpty()) return "";
        return valor.split("_")[0];
    }

    public static String corDe(String valor) {
        if (valor == null) return "umbra";
        String[] p = valor.split("_");
        return p.length > 1 && !p[1].startsWith("s") ? p[1] : "umbra";
    }

    /** tamanho em % (asas). 100 = normal */
    public static int tamanhoDe(String valor) {
        if (valor == null) return 100;
        for (String p : valor.split("_")) {
            if (p.length() > 1 && p.charAt(0) == 's') {
                try {
                    int n = Integer.parseInt(p.substring(1));
                    return Math.max(TAM_MIN, Math.min(TAM_MAX, n));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return 100;
    }

    public static final int TAM_MIN = 50, TAM_MAX = 200;

    /** Capa junto com asas (asas por cima da capa). false = esconder a capa de quem usa asas */
    private static volatile boolean capaComAsas = true;

    public static boolean capaComAsas() {
        return capaComAsas;
    }

    public static void alternarCapaComAsas() {
        capaComAsas = !capaComAsas;
        salvar();
    }
    private static volatile int tamanhoAsa = 100, tamanhoPet = 100;

    public static int tamanhoAsa() {
        return tamanhoAsa;
    }

    /** asas e pets tem tamanho ajustavel */
    public static boolean temTamanho(String categoria) {
        return WINGS.equals(categoria) || PET.equals(categoria);
    }

    public static int tamanho(String categoria) {
        return PET.equals(categoria) ? tamanhoPet : tamanhoAsa;
    }

    /** muda o tamanho das asas; enviar=false enquanto arrasta, true ao soltar */
    public static void escolherTamanho(int pct, boolean enviar) {
        escolherTamanho(WINGS, pct, enviar);
    }

    /** muda o tamanho das asas ou do pet; enviar=false enquanto arrasta, true ao soltar */
    public static void escolherTamanho(String categoria, int pct, boolean enviar) {
        int v = Math.max(TAM_MIN, Math.min(TAM_MAX, Math.round(pct / 5f) * 5));
        if (PET.equals(categoria)) tamanhoPet = v;
        else tamanhoAsa = v;
        String est = estilo(meu(categoria));
        if (!est.isEmpty()) meus.put(categoria, montar(categoria, est, corEscolhida(categoria)));
        if (enviar) mudou();
    }

    private static String montar(String categoria, String estilo, String cor) {
        String v = estilo + "_" + cor;
        if (temTamanho(categoria) && tamanho(categoria) != 100) v += "_s" + tamanho(categoria);
        return v;
    }

    /** Guarda-roupa: troca todos os cosmeticos de uma vez pelos de uma combinacao salva */
    public static void aplicarTodos(Map<String, String> combinacao) {
        meus.clear();
        if (combinacao != null) for (String cat : CATEGORIAS) {
            String v = combinacao.get(cat);
            if (v != null && !v.isEmpty()) meus.put(cat, v);
        }
        mudou();
    }

    /** "Remove all my cosmetics": desliga tudo (some para voce e para os outros) */
    public static void removerTodos() {
        meus.clear();
        mudou();
    }

    /** Mostrar cosmeticos (e capas) dos outros jogadores - mesma opcao do FPS Boost */
    public static boolean mostrandoOutros() {
        return !UmbraPerf.HIDE_OTHERS.value;
    }

    public static void alternarOutros() {
        UmbraPerf.HIDE_OTHERS.value = !UmbraPerf.HIDE_OTHERS.value;
        try {
            com.umbra.Umbra.config().markDirty();
        } catch (Throwable ignored) {
        }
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
        else meus.put(categoria, montar(categoria, estilo, corEscolhida(categoria)));
        mudou();
    }

    public static void escolherCor(String categoria, String cor) {
        ultimaCor.put(categoria, cor);
        String est = estilo(meu(categoria));
        if (!est.isEmpty()) meus.put(categoria, montar(categoria, est, cor));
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

    /** Previa na tela de cosmeticos: troca temporariamente o que aparece em VOCE. null = normal */
    public static volatile Map<String, String> previa = null;

    public static Map<String, String> copiaMeus() {
        return new java.util.HashMap<String, String>(meus);
    }

    public static String montarValor(String categoria, String estilo) {
        return montar(categoria, estilo, corEscolhida(categoria));
    }

    /** O que desenhar nesse jogador (respeita as opcoes de cosmeticos do FPS Boost). */
    public static String de(String nome, String categoria) {
        if (nome == null) return "";
        Minecraft mc = Minecraft.getMinecraft();
        if (nome.equalsIgnoreCase(mc.getSession().getUsername())) {
            Map<String, String> pv = previa;
            if (pv != null) {
                String v = pv.get(categoria);
                return v == null ? "" : v;
            }
            return meu(categoria);
        }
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
                if (o.has("wingsSize")) tamanhoAsa = o.get("wingsSize").getAsInt();
                if (o.has("petSize")) tamanhoPet = o.get("petSize").getAsInt();
                if (o.has("capeWithWings2")) capaComAsas = o.get("capeWithWings2").getAsBoolean();
            }
        } catch (Exception ignored) {
        }
    }

    private static void salvar() {
        try {
            JsonObject o = meusJson();
            for (Map.Entry<String, String> e : ultimaCor.entrySet()) o.addProperty(e.getKey() + "Color", e.getValue());
            o.addProperty("wingsSize", tamanhoAsa);
            o.addProperty("petSize", tamanhoPet);
            o.addProperty("capeWithWings2", capaComAsas);
            try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(arquivo()), "UTF-8")) {
                w.write(o.toString());
            }
        } catch (Exception ignored) {
        }
    }
}
