package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.Setting;

/**
 * Nick dourado animado de quem usa o UMBRA. No TAB e sempre ligado; este modulo liga tambem na nametag
 * (em cima da cabeca dos jogadores).
 */
public final class NickBrilhanteModule extends Module {

    public static NickBrilhanteModule INSTANCIA;

    public NickBrilhanteModule() {
        super("shinynick", "Shiny Nick", "Animated gold nick for UMBRA users on nametags (always on in the TAB).", "tag", Category.VISUAL, false);
        INSTANCIA = this;
    }

    @Override
    public Setting[] settings() {
        return new Setting[0];
    }

    public static boolean naNametag() {
        return INSTANCIA != null && INSTANCIA.enabled();
    }

    /** cor do caractere i do nick no instante agora (brilho que passa da esquerda para a direita) */
    public static int cor(int i, long agora) {
        double fase = i * 0.55 - (agora % 100000) / 220.0;
        float brilho = (float) Math.max(0, Math.cos(fase % (Math.PI * 2.4)));
        brilho = brilho * brilho * brilho;
        int r = 0xFF, g = (int) (0xC2 + (0xFF - 0xC2) * brilho), b = (int) (0x3D + (0xE8 - 0x3D) * brilho);
        return r << 16 | g << 8 | b;
    }
}
