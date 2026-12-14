package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.Setting;

/**
 * Prints (F2) vao direto para um canal do Discord por webhook.
 * O link do webhook fica so no PC do jogador (config/umbra-discord.txt), configurado com ".discord <link>".
 * Quem faz o envio: com.github.gabrielnxt99pixel.umbra.online.DiscordPrints + MixinScreenshotDiscord.
 */
public final class DiscordPrintsModule extends Module {

    public static final Setting SALVAR_PASTA = new Setting("savefolder", "Also save to the screenshots folder", false);
    private static final Setting[] SETTINGS = {SALVAR_PASTA};

    public static DiscordPrintsModule INSTANCIA;

    public DiscordPrintsModule() {
        super("discordprints", "Discord Prints", "F2 sends your screenshot to a Discord channel. Set it with .discord <webhook link>.", "camera", Category.UTILITY, true);
        INSTANCIA = this;
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    public static boolean ligado() {
        return INSTANCIA != null && INSTANCIA.enabled();
    }
}
