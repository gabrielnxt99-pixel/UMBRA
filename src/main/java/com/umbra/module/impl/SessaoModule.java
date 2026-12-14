package com.umbra.module.impl;

import com.umbra.module.Setting;
import com.umbra.module.Slider;
import com.umbra.module.TextHudModule;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;

/** HUD com o tempo desta sessao e o total de hoje; avisa (opcional) a cada X horas jogadas. */
public final class SessaoModule extends TextHudModule {

    private static final Setting MOSTRAR_HOJE = new Setting("today", "Show today's total", true);
    private static final Setting AVISAR = new Setting("warn", "Warn me after the time below", false);
    private static final Slider HORAS = new Slider("hours", "Warn after (hours)", 0.5f, 8f, 0.5f, 2f);
    private static final Slider[] SLIDERS = {HORAS};

    private static long sessaoMs, ultimo, hojeSeg, salvoEm;
    private static String dia = "";
    private static int avisos;
    private long ultimoMinutoTexto = -1;

    public SessaoModule() {
        super("session", "Session Time", "Shows how long you've been playing (this session and today).", "clock",
                Category.UTILITY, false, 0.005f, 0.24f, MOSTRAR_HOJE, AVISAR);
        carregar();
    }

    @Override
    public Slider[] sliders() {
        return SLIDERS;
    }

    /** chamado todo frame pelo HUD (e pelo tick do mod) */
    public static void contar() {
        long agora = System.currentTimeMillis();
        long dt = ultimo == 0 ? 0 : Math.min(1000, agora - ultimo);
        ultimo = agora;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) return;
        String hoje = new SimpleDateFormat("yyyy-MM-dd").format(new Date(agora));
        if (!hoje.equals(dia)) { dia = hoje; hojeSeg = 0; }
        long antes = sessaoMs / 1000;
        sessaoMs += dt;
        if (sessaoMs / 1000 != antes) hojeSeg++;
        if (agora - salvoEm > 30000) salvar(agora);
        if (AVISAR.value && HORAS.value > 0) {
            long limite = (long) (HORAS.value * 3600000L);
            int n = (int) (sessaoMs / limite);
            if (n > avisos) {
                avisos = n;
                if (mc.thePlayer != null) mc.thePlayer.addChatMessage(new ChatComponentText(EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.YELLOW
                        + "Você já está jogando há " + formatar(sessaoMs / 1000) + ". Que tal uma pausa?"));
            }
        }
    }

    @Override
    public void update() {
        long seg = sessaoMs / 1000;
        if (seg / 60 == ultimoMinutoTexto && !editing()) return;
        ultimoMinutoTexto = seg / 60;
        text("Sessão " + formatar(seg) + (MOSTRAR_HOJE.value ? "  §7•  §fHoje " + formatar(hojeSeg) : ""));
    }

    static String formatar(long seg) {
        long h = seg / 3600, m = seg % 3600 / 60;
        return h > 0 ? h + "h " + (m < 10 ? "0" : "") + m + "m" : m + "m";
    }

    private static File arquivo() {
        return new File(com.umbra.Umbra.configDir(), "tempo-hoje.txt");
    }

    private static void carregar() {
        try {
            File f = arquivo();
            if (!f.isFile()) return;
            String[] p = new String(Files.readAllBytes(f.toPath()), Charset.forName("UTF-8")).trim().split("\\|");
            String hoje = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            if (p.length == 2 && p[0].equals(hoje)) { dia = hoje; hojeSeg = Long.parseLong(p[1]); }
        } catch (Throwable ignored) {
        }
    }

    private static void salvar(long agora) {
        salvoEm = agora;
        try {
            Files.write(arquivo().toPath(), (dia + "|" + hojeSeg).getBytes(Charset.forName("UTF-8")));
        } catch (Throwable ignored) {
        }
    }
}
