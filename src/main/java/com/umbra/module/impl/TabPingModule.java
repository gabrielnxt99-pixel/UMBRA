package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.Setting;

/** TAB: mostra o ping de cada jogador em numero colorido (ex.: 45) no lugar das barrinhas. */
public final class TabPingModule extends Module {

    public static TabPingModule INSTANCIA;

    public TabPingModule() {
        super("tabping", "Tab Ping", "Shows each player's ping as a colored number in the TAB list.", "signal", Category.VISUAL, true);
        INSTANCIA = this;
    }

    @Override
    public Setting[] settings() {
        return new Setting[0];
    }

    public static boolean ligado() {
        return INSTANCIA != null && INSTANCIA.enabled();
    }

    public static int cor(int ping) {
        if (ping <= 0) return 0xFF9A9A9A;
        if (ping < 80) return 0xFF4CFF7A;
        if (ping < 150) return 0xFFB6F04A;
        if (ping < 250) return 0xFFFFD34A;
        if (ping < 400) return 0xFFFF9A3D;
        return 0xFFFF4B4B;
    }
}
