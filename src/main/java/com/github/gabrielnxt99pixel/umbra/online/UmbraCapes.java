package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.util.ResourceLocation;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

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

    /** textura da capa com esse id, ou null se nao existir neste PC */
    public static ResourceLocation textura(String id) {
        if (id == null || id.isEmpty() || !iniciar()) return null;
        try {
            for (Object c : (List<?>) mLista.invoke(manager)) {
                if (id.equals(fId.get(c))) {
                    return (ResourceLocation) mTextura.invoke(c);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
