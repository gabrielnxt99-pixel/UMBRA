package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.client.Minecraft;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.UUID;

/**
 * Arquivos locais do UMBRA online, na pasta config do Minecraft:
 *  - config/umbra-admin.txt : a chave de admin (so existe no PC de quem fez /ub login; nunca vai para o GitHub)
 *  - config/umbra-id.txt    : o ID desta instalacao (UUID aleatorio criado na primeira abertura)
 * A chave so e enviada ao Worker; quem decide se ela vale e o Worker.
 */
public final class UmbraAdmin {

    private static final String ARQ_CHAVE = "umbra-admin.txt";
    private static final String ARQ_ID = "umbra-id.txt";

    private static String id;

    private UmbraAdmin() {}

    private static File pasta() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    private static String ler(String nome) {
        try {
            File f = new File(pasta(), nome);
            if (!f.isFile()) return null;
            String s = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim();
            return s.isEmpty() ? null : s;
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean gravar(String nome, String texto) {
        try {
            Files.write(new File(pasta(), nome).toPath(), texto.getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** chave de admin salva neste PC, ou null */
    public static synchronized String chave() {
        return ler(ARQ_CHAVE);
    }

    /** salva a chave (vem do /ub login); devolve false se nao conseguiu gravar o arquivo */
    public static synchronized boolean salvarChave(String chave) {
        return gravar(ARQ_CHAVE, chave.trim());
    }

    /** ID desta instalacao: criado uma vez e guardado em config/umbra-id.txt */
    public static synchronized String idInstalacao() {
        if (id != null) return id;
        String salvo = ler(ARQ_ID);
        try {
            if (salvo != null) id = UUID.fromString(salvo).toString();
        } catch (Exception e) {
            id = null;
        }
        if (id == null) {
            id = UUID.randomUUID().toString();
            gravar(ARQ_ID, id);
        }
        return id;
    }
}
