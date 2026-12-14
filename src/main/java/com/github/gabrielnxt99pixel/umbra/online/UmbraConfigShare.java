package com.github.gabrielnxt99pixel.umbra.online;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Files;

/**
 * .config enviar  -> manda seus modulos, HUD e texturas para o servidor do UMBRA e mostra um codigo (vale 30 dias)
 * .config usar X  -> baixa a config do codigo X e aplica (a sua atual fica salva em config/umbra/config-backup.json)
 */
public final class UmbraConfigShare {

    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final String PREFIXO = EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.RESET;

    private UmbraConfigShare() {}

    private static File pasta() {
        return com.umbra.Umbra.configDir();
    }

    private static String ler(File f) throws Exception {
        return f.isFile() ? new String(Files.readAllBytes(f.toPath()), UTF8) : "";
    }

    public static void enviar() {
        try {
            com.umbra.Umbra.config().save();
            JsonObject pacote = new JsonObject();
            pacote.addProperty("v", 1);
            String cfg = ler(new File(pasta(), "config.json"));
            if (cfg.isEmpty()) { dizer(EnumChatFormatting.RED + "Nao achei sua config para enviar."); return; }
            pacote.addProperty("config", cfg);
            pacote.addProperty("texturas", ler(new File(pasta(), "texturas.properties")));
            JsonObject o = new JsonObject();
            o.addProperty("type", "cfg_put");
            o.addProperty("data", pacote.toString());
            if (o.toString().length() > 60000) { dizer(EnumChatFormatting.RED + "Sua config e grande demais para compartilhar."); return; }
            if (!UmbraOnline.enviarJson(o)) { dizer(EnumChatFormatting.RED + "Sem conexao com o UMBRA agora. Tente de novo daqui a pouco."); return; }
            dizer(EnumChatFormatting.GRAY + "Enviando sua config...");
        } catch (Throwable t) {
            dizer(EnumChatFormatting.RED + "Erro ao enviar a config: " + t.getMessage());
        }
    }

    public static void usar(String codigo) {
        if (codigo == null || !codigo.trim().toUpperCase().matches("[A-Z2-9]{6}")) {
            dizer(EnumChatFormatting.RED + "Use: .config usar <codigo de 6 letras>");
            return;
        }
        JsonObject o = new JsonObject();
        o.addProperty("type", "cfg_get");
        o.addProperty("code", codigo.trim().toUpperCase());
        if (!UmbraOnline.enviarJson(o)) { dizer(EnumChatFormatting.RED + "Sem conexao com o UMBRA agora."); return; }
        dizer(EnumChatFormatting.GRAY + "Baixando a config " + codigo.trim().toUpperCase() + "...");
    }

    /** "cfg_code" do Worker */
    static void codigoRecebido(final String code) {
        dizer(EnumChatFormatting.GREEN + "Config compartilhada! " + EnumChatFormatting.WHITE + "Codigo: " + EnumChatFormatting.GOLD
                + EnumChatFormatting.BOLD + code + EnumChatFormatting.GRAY + "  (quem digitar .config usar " + code + " fica igual a voce; vale 30 dias)");
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() {
                try { net.minecraft.client.gui.GuiScreen.setClipboardString(".config usar " + code); } catch (Throwable ignored) {}
            }
        });
    }

    /** "cfg_data" do Worker: aplica na thread do jogo */
    static void dadosRecebidos(final String code, final String nome, final String data) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() {
                try {
                    JsonObject p = new JsonParser().parse(data).getAsJsonObject();
                    String cfg = p.has("config") ? p.get("config").getAsString() : "";
                    String tex = p.has("texturas") ? p.get("texturas").getAsString() : "";
                    new JsonParser().parse(cfg).getAsJsonObject(); // confere se e JSON valido antes de trocar
                    com.umbra.Umbra.config().save();
                    File atual = new File(pasta(), "config.json");
                    if (atual.isFile()) Files.write(new File(pasta(), "config-backup.json").toPath(), Files.readAllBytes(atual.toPath()));
                    Files.write(atual.toPath(), cfg.getBytes(UTF8));
                    if (!tex.isEmpty()) {
                        File ft = new File(pasta(), "texturas.properties");
                        if (ft.isFile()) Files.write(new File(pasta(), "texturas-backup.properties").toPath(), Files.readAllBytes(ft.toPath()));
                        Files.write(ft.toPath(), tex.getBytes(UTF8));
                        com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturas.recarregarConfig();
                    }
                    com.umbra.Umbra.config().load();
                    dizerAgora(EnumChatFormatting.GREEN + "Config de " + EnumChatFormatting.WHITE + nome + EnumChatFormatting.GREEN + " aplicada! "
                            + EnumChatFormatting.GRAY + "(a sua antiga ficou em config/umbra/config-backup.json)");
                } catch (Throwable t) {
                    dizerAgora(EnumChatFormatting.RED + "Essa config veio com defeito e nao foi aplicada.");
                }
            }
        });
    }

    static void erro(String texto) {
        dizer(EnumChatFormatting.RED + texto);
    }

    private static void dizer(final String s) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() { dizerAgora(s); }
        });
    }

    private static void dizerAgora(String s) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) mc.thePlayer.addChatMessage(new ChatComponentText(PREFIXO + s));
    }
}
