package com.github.gabrielnxt99pixel.umbra.cosmetics;

import com.github.gabrielnxt99pixel.umbra.online.UmbraCapes;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.umbra.Umbra;
import com.umbra.cosmetics.Backgrounds;
import com.umbra.gui.UScreen;
import com.umbra.render.Draw;
import com.umbra.render.Theme;
import com.umbra.render.UFont;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda-roupa: salva combinacoes de skin, capa e cosmeticos ("PvP", "Role", "Natal")
 * e troca tudo com um clique. Fica em config/umbra/guarda-roupa.json.
 */
public final class GuardaRoupaScreen extends UScreen {

    private static final int MAX = 12;
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private static final class Visual {
        String nome, capa = "", skin = "";
        final Map<String, String> cos = new HashMap<String, String>();
    }

    private final GuiScreen parent;
    private final List<Visual> visuais = new ArrayList<Visual>();
    private String nomeNovo = "";
    private boolean digitando;
    private int confirmarApagar = -1;
    private String aviso = "";
    private long avisoEm;

    public GuardaRoupaScreen(GuiScreen parent) {
        this.parent = parent;
        carregar();
    }

    // ------------------------------------------------------------------ arquivo

    private static File arquivo() {
        return new File(Umbra.configDir(), "guarda-roupa.json");
    }

    private void carregar() {
        visuais.clear();
        try {
            File f = arquivo();
            if (!f.isFile()) return;
            JsonArray a = new JsonParser().parse(new String(Files.readAllBytes(f.toPath()), UTF8)).getAsJsonArray();
            for (JsonElement e : a) {
                JsonObject o = e.getAsJsonObject();
                Visual v = new Visual();
                v.nome = o.has("nome") ? o.get("nome").getAsString() : "Visual";
                v.capa = o.has("capa") ? o.get("capa").getAsString() : "";
                v.skin = o.has("skin") ? o.get("skin").getAsString() : "";
                if (o.has("cos")) for (Map.Entry<String, JsonElement> c : o.getAsJsonObject("cos").entrySet()) v.cos.put(c.getKey(), c.getValue().getAsString());
                visuais.add(v);
            }
        } catch (Throwable ignored) {
        }
    }

    private void salvar() {
        try {
            JsonArray a = new JsonArray();
            for (Visual v : visuais) {
                JsonObject o = new JsonObject();
                o.addProperty("nome", v.nome);
                o.addProperty("capa", v.capa);
                o.addProperty("skin", v.skin);
                JsonObject c = new JsonObject();
                for (Map.Entry<String, String> e : v.cos.entrySet()) c.addProperty(e.getKey(), e.getValue());
                o.add("cos", c);
                a.add(o);
            }
            Files.write(arquivo().toPath(), a.toString().getBytes(UTF8));
        } catch (Throwable ignored) {
        }
    }

    private static Visual atual(String nome) {
        Visual v = new Visual();
        v.nome = nome;
        String capa = UmbraCapes.selecionada();
        v.capa = capa == null ? "" : capa;
        String skin = Umbra.skins().selectedId();
        v.skin = skin == null ? "" : skin;
        v.cos.putAll(UmbraCosmetics.copiaMeus());
        return v;
    }

    private void vestir(Visual v) {
        UmbraCosmetics.aplicarTodos(v.cos);
        UmbraCapes.selecionar(v.capa);
        Umbra.skins().select(v.skin);
        avisar("Visual \"" + v.nome + "\" equipado!");
    }

    private void avisar(String s) {
        aviso = s;
        avisoEm = System.currentTimeMillis();
    }

    // ------------------------------------------------------------------ tela

    private float painelW() { return Math.min(720, vw - 40); }

    @Override
    protected void render(float partial) {
        Umbra.backgrounds().draw(Backgrounds.Target.MAIN, 0, 0, vw, vh);
        Draw.rect(0, 0, vw, vh, 0x99000000);
        float pw = painelW(), ph = vh - 50, px = (vw - pw) / 2f, py = 25;
        Draw.panel(px, py, pw, ph, 12, 0xF0141210, 0x66F2C94C);
        Draw.moldura(px, py, pw, ph, 12);
        Draw.icon("shirt", px + 20, py + 16, 24, 0xFFFFD36B);
        UFont.SEMIBOLD.draw("Guarda-roupa", px + 52, py + 14, 18, 0xFFFFFFFF);
        UFont.REGULAR.draw("Salve combinações de skin, capa e cosméticos e troque com um clique.", px + 52, py + 37, 9, Theme.MUTED);
        float fx = px + pw - 40, fy = py + 16;
        boolean fh = hover(fx, fy, 24, 24);
        Draw.panel(fx, fy, 24, 24, 12, fh ? 0xFF2A2417 : 0xFF16140E, fh ? 0xFFFFD36B : 0xFF5E4E2A);
        Draw.icon("close", fx + 6, fy + 6, 12, fh ? 0xFFFFFFFF : Theme.MUTED);

        // salvar o visual atual
        float sy = py + 62, campoW = pw - 32 - 190;
        Draw.panel(px + 16, sy, campoW, 30, 8, 0xFF0F0D09, digitando ? 0xFFFFD36B : 0xFF5E4E2A);
        String t = nomeNovo.isEmpty() && !digitando ? "Nome do visual (ex.: PvP, Rolê, Natal)" : nomeNovo + (digitando && System.currentTimeMillis() / 500 % 2 == 0 ? "|" : "");
        UFont.REGULAR.draw(UFont.REGULAR.trim(t, 10, campoW - 20), px + 28, sy + 10, 10, nomeNovo.isEmpty() && !digitando ? 0xFF6E6656 : Theme.TEXT);
        float bx = px + pw - 16 - 180;
        boolean bh = hover(bx, sy, 180, 30), cheio = visuais.size() >= MAX;
        Draw.panel(bx, sy, 180, 30, 8, cheio ? 0xFF2C271E : (bh ? 0xFFFFCC55 : 0xFFE0AB2F), 0xFFFFD36B);
        UFont.MEDIUM.center(cheio ? "Limite de " + MAX + " visuais" : "Salvar visual atual", bx + 90, sy + 10, 10, cheio ? Theme.MUTED : 0xFF1A1408);

        // lista
        float gy = sy + 44, gx = px + 16, gw = pw - 32;
        int cols = Math.max(2, Math.min(4, (int) (gw / 160)));
        float cw = (gw - (cols - 1) * 10) / cols, ch = Math.min(200, (py + ph - 14 - gy - 10) / 2f);
        if (visuais.isEmpty()) {
            UFont.REGULAR.center("Nenhum visual salvo ainda. Monte seu visual na aba Cosmetics e salve aqui!", px + pw / 2f, gy + 60, 10, Theme.MUTED);
        }
        long ms = System.currentTimeMillis();
        for (int i = 0; i < visuais.size(); i++) {
            Visual v = visuais.get(i);
            float cx = gx + (i % cols) * (cw + 10), cy = gy + (i / cols) * (ch + 10);
            if (cy + ch > py + ph - 8) break;
            boolean em = hover(cx, cy, cw, ch);
            Draw.panel(cx, cy, cw, ch, 10, em ? 0xFF201C14 : 0xFF17140E, em ? 0xAAFFD36B : 0x33FFFFFF);
            // boneco do visual
            ResourceLocation skin = v.skin.isEmpty() ? null : Umbra.skins().texture(v.skin);
            boolean fino = !v.skin.isEmpty() && Umbra.skins().slim(v.skin);
            if (skin == null) {
                skin = Umbra.skins().selfTexture();
                fino = Umbra.skins().selfSlim();
            }
            if (skin == null) { skin = BonecoSkin.skinDaConta(); fino = BonecoSkin.contaFina(); }
            ResourceLocation capa = v.capa.isEmpty() ? null : UmbraCapes.textura(v.capa);
            float alt = ch - 84;
            if (skin != null && alt > 30) {
                BonecoSkin.desenhar(skin, fino, capa, cx + cw / 2f, cy + 12 + alt, alt, 20f + (em ? (ms % 6000) / 6000f * 360f : 0f), 6f, BonecoSkin.Pose.parado());
                Draw.begin();
            }
            UFont.SEMIBOLD.center(UFont.SEMIBOLD.trim(v.nome, 11, cw - 12), cx + cw / 2f, cy + ch - 66, 11, Theme.TEXT);
            int qtd = v.cos.size() + (v.capa.isEmpty() ? 0 : 1) + (v.skin.isEmpty() ? 0 : 1);
            UFont.REGULAR.center(qtd + (qtd == 1 ? " item" : " itens"), cx + cw / 2f, cy + ch - 50, 8.5f, Theme.MUTED);
            float b1 = cx + 8, bw = (cw - 24) / 2f, by = cy + ch - 34;
            boolean h1 = hover(b1, by, bw, 26), h2 = hover(b1 + bw + 8, by, bw, 26);
            Draw.panel(b1, by, bw, 26, 7, h1 ? 0xFFFFCC55 : 0xFFE0AB2F, 0xFFFFD36B);
            UFont.MEDIUM.center("Equipar", b1 + bw / 2f, by + 8, 9, 0xFF1A1408);
            boolean conf = confirmarApagar == i;
            Draw.panel(b1 + bw + 8, by, bw, 26, 7, h2 ? 0xFF3A1A1A : 0xFF16140E, conf ? 0xFFF0525A : 0xFF6A3030);
            UFont.MEDIUM.center(conf ? "Confirmar?" : "Apagar", b1 + bw + 8 + bw / 2f, by + 8, 9, conf ? 0xFFFF8A8A : Theme.TEXT);
            // atualizar com o visual atual (icone no canto)
            boolean h3 = hover(cx + cw - 30, cy + 6, 24, 24);
            Draw.panel(cx + cw - 30, cy + 6, 24, 24, 12, h3 ? 0xFF2A2417 : 0xCC16140E, h3 ? 0xFFFFD36B : 0x445E4E2A);
            Draw.icon("refresh", cx + cw - 24, cy + 12, 12, h3 ? 0xFFFFFFFF : Theme.MUTED);
        }
        if (!aviso.isEmpty() && System.currentTimeMillis() - avisoEm < 3000) {
            float aw = UFont.MEDIUM.width(aviso, 10) + 28;
            Draw.panel((vw - aw) / 2f, py + ph - 40, aw, 26, 13, 0xF0141210, 0xFFE0B03F);
            UFont.MEDIUM.center(aviso, vw / 2f, py + ph - 33, 10, Theme.TEXT);
        }
    }

    @Override
    protected void click(float x, float y, int button) {
        if (button != 0) return;
        float pw = painelW(), ph = vh - 50, px = (vw - pw) / 2f, py = 25;
        if (in(x, y, px + pw - 40, py + 16, 24, 24) || !in(x, y, px, py, pw, ph)) {
            clickSound();
            mc.displayGuiScreen(parent);
            return;
        }
        float sy = py + 62, campoW = pw - 32 - 190;
        digitando = in(x, y, px + 16, sy, campoW, 30);
        float bx = px + pw - 16 - 180;
        if (in(x, y, bx, sy, 180, 30)) {
            if (visuais.size() >= MAX) return;
            String nome = nomeNovo.trim().isEmpty() ? "Visual " + (visuais.size() + 1) : nomeNovo.trim();
            visuais.add(atual(nome));
            salvar();
            nomeNovo = "";
            digitando = false;
            clickSound();
            avisar("Visual \"" + nome + "\" salvo!");
            return;
        }
        float gy = sy + 44, gx = px + 16, gw = pw - 32;
        int cols = Math.max(2, Math.min(4, (int) (gw / 160)));
        float cw = (gw - (cols - 1) * 10) / cols, ch = Math.min(200, (py + ph - 14 - gy - 10) / 2f);
        for (int i = 0; i < visuais.size(); i++) {
            float cx = gx + (i % cols) * (cw + 10), cy = gy + (i / cols) * (ch + 10);
            if (!in(x, y, cx, cy, cw, ch)) continue;
            Visual v = visuais.get(i);
            float b1 = cx + 8, bw = (cw - 24) / 2f, by = cy + ch - 34;
            if (in(x, y, b1, by, bw, 26)) {
                confirmarApagar = -1;
                vestir(v);
            } else if (in(x, y, b1 + bw + 8, by, bw, 26)) {
                if (confirmarApagar == i) {
                    visuais.remove(i);
                    salvar();
                    confirmarApagar = -1;
                    avisar("Visual apagado.");
                } else confirmarApagar = i;
            } else if (in(x, y, cx + cw - 30, cy + 6, 24, 24)) {
                Visual novo = atual(v.nome);
                visuais.set(i, novo);
                salvar();
                avisar("\"" + v.nome + "\" atualizado com o visual atual.");
            }
            clickSound();
            return;
        }
        confirmarApagar = -1;
    }

    @Override
    protected void key(char c, int code) {
        if (code == Keyboard.KEY_ESCAPE) {
            if (digitando) { digitando = false; return; }
            mc.displayGuiScreen(parent);
            return;
        }
        if (!digitando) return;
        if (code == Keyboard.KEY_BACK) {
            if (!nomeNovo.isEmpty()) nomeNovo = nomeNovo.substring(0, nomeNovo.length() - 1);
        } else if (code == Keyboard.KEY_RETURN) {
            digitando = false;
        } else if (c >= ' ' && c != 127 && nomeNovo.length() < 20) {
            nomeNovo += c;
        }
    }
}
