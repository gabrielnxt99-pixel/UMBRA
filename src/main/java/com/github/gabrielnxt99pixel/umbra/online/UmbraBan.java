package com.github.gabrielnxt99pixel.umbra.online;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Banimento do UMBRA no proprio client.
 * Quando o Worker avisa que este client foi banido: sai do servidor/mundo na hora e fica preso na tela de banido.
 * Fica salvo em config/umbra-ban.txt, entao ao abrir o jogo de novo a tela de banido aparece direto.
 * Se um admin der unban, na proxima vez que o client conectar e o Worker aceitar, o arquivo e apagado e libera.
 */
public final class UmbraBan {

    private static volatile String motivo = ler();

    private UmbraBan() {}

    public static void iniciar() {
        Object ouvinte = new Object() {
            @SubscribeEvent(priority = EventPriority.LOWEST)
            public void abrir(GuiOpenEvent e) {
                if (motivo != null && !(e.gui instanceof UmbraBanScreen)) e.gui = new UmbraBanScreen(motivo);
            }

            @SubscribeEvent
            public void tick(TickEvent.ClientTickEvent e) {
                if (e.phase == TickEvent.Phase.END && motivo != null) aplicar();
            }
        };
        MinecraftForge.EVENT_BUS.register(ouvinte);
    }

    public static boolean banido() {
        return motivo != null;
    }

    public static String motivo() {
        return motivo;
    }

    /** chamado pelo UmbraOnline (thread da rede): salva e trava o jogo na thread do Minecraft */
    static void banir(String m) {
        motivo = m == null || m.trim().isEmpty() ? "sem motivo" : m.trim();
        salvar(motivo);
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() { aplicar(); }
        });
    }

    /** o Worker aceitou a conexao: nao esta mais banido */
    static void liberar() {
        if (motivo == null) return;
        motivo = null;
        try {
            Files.deleteIfExists(arquivo().toPath());
        } catch (Exception ignored) {}
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() {
                Minecraft mc = Minecraft.getMinecraft();
                if (mc.currentScreen instanceof UmbraBanScreen) mc.displayGuiScreen(null); // volta para o menu
            }
        });
    }

    /** tira do servidor/mundo e mostra a tela de banido (nada mais abre por cima dela) */
    private static void aplicar() {
        Minecraft mc = Minecraft.getMinecraft();
        if (motivo == null) return;
        if (mc.theWorld != null) {
            try {
                mc.theWorld.sendQuittingDisconnectingPacket();
            } catch (Exception ignored) {}
            mc.loadWorld(null);
        }
        if (!(mc.currentScreen instanceof UmbraBanScreen)) mc.displayGuiScreen(new UmbraBanScreen(motivo));
    }

    private static File arquivo() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "config");
        dir.mkdirs();
        return new File(dir, "umbra-ban.txt");
    }

    private static String ler() {
        try {
            File f = arquivo();
            if (!f.isFile()) return null;
            String s = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim();
            return s.isEmpty() ? "sem motivo" : s;
        } catch (Exception e) {
            return null;
        }
    }

    private static void salvar(String m) {
        try {
            Files.write(arquivo().toPath(), m.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) {}
    }
}
