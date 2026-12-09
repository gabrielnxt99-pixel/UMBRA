package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.util.ResourceLocation;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ponte com o sistema de capas do UMBRA Client (com.umbra.cosmetics.CapeManager).
 * Usa reflexao para nao depender do codigo-fonte do client.
 */
public final class UmbraCapes {

    private static boolean tentou = false;
    private static boolean disponivel = false;
    private static Object manager;
    private static Method mSelecionada, mLista, mTextura;
    private static Field fId;

    private UmbraCapes() {}

    private static synchronized boolean iniciar() {
        if (tentou) return disponivel;
        tentou = true;
        try {
            Class<?> umbra = Class.forName("com.umbra.Umbra");
            manager = umbra.getMethod("capes").invoke(null);
            Class<?> cm = manager.getClass();
            mSelecionada = cm.getMethod("selectedId");
            mLista = cm.getMethod("capes");
            Class<?> cape = Class.forName("com.umbra.cosmetics.CapeManager$Cape");
            fId = cape.getField("id");
            mTextura = cape.getMethod("texture");
            disponivel = manager != null;
        } catch (Throwable t) {
            disponivel = false;
        }
        return disponivel;
    }

    /** true se o UMBRA Client (com as capas) esta carregado */
    public static boolean disponivel() {
        return iniciar();
    }

    /** id da capa que este jogador escolheu no menu do UMBRA ("" = nenhuma) */
    public static String selecionada() {
        if (!iniciar()) return null;
        try {
            Object s = mSelecionada.invoke(manager);
            return s == null ? "" : s.toString();
        } catch (Throwable t) {
            return null;
        }
    }

    // cache id -> textura, para nao procurar na lista toda a cada frame
    private static final Map<String, ResourceLocation> cache = new HashMap<String, ResourceLocation>();
    private static int tamanhoCache = -1;

    private static Method mSelecionar, mNome;
    private static java.lang.reflect.Field fNome;

    /** lista de capas do UMBRA Client: {id, nome} */
    public static java.util.List<String[]> lista() {
        java.util.List<String[]> out = new java.util.ArrayList<String[]>();
        if (!iniciar()) return out;
        try {
            if (fNome == null) fNome = Class.forName("com.umbra.cosmetics.CapeManager$Cape").getField("name");
            for (Object c : (List<?>) mLista.invoke(manager)) {
                out.add(new String[]{(String) fId.get(c), (String) fNome.get(c)});
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /** escolhe a capa no UMBRA Client ("" = sem capa) */
    public static void selecionar(String id) {
        if (!iniciar()) return;
        try {
            if (mSelecionar == null) mSelecionar = manager.getClass().getMethod("select", String.class);
            mSelecionar.invoke(manager, id == null ? "" : id);
        } catch (Throwable ignored) {
        }
    }

    /** textura da capa com esse id, ou null se nao existir neste PC */
    public static ResourceLocation textura(String id) {
        if (id == null || id.isEmpty() || !iniciar()) return null;
        try {
            List<?> lista = (List<?>) mLista.invoke(manager);
            if (lista.size() != tamanhoCache) {
                cache.clear();
                for (Object c : lista) {
                    cache.put((String) fId.get(c), (ResourceLocation) mTextura.invoke(c));
                }
                tamanhoCache = lista.size();
            }
            return cache.get(id);
        } catch (Throwable ignored) {
        }
        return null;
    }
}
