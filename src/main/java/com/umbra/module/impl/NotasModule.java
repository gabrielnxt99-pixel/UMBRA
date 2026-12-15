package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.Setting;

/** Bloco de notas: ative pela tecla do modulo (Keybind) para abrir o bloquinho sem sair do jogo. */
public final class NotasModule extends Module {

    public NotasModule() {
        super("notepad", "Notepad", "Opens a notepad to write things down without leaving the game. Set a Keybind to open it.", "file", Category.UTILITY, false);
    }

    @Override
    public Setting[] settings() {
        return new Setting[0];
    }

    @Override
    protected void onEnable() {
        mc.addScheduledTask(new Runnable() {
            @Override public void run() {
                setEnabled(false);
                mc.displayGuiScreen(new com.github.gabrielnxt99pixel.umbra.chat.NotasScreen(mc.currentScreen));
            }
        });
    }

    @Override
    protected boolean persistent() {
        return false;
    }
}
