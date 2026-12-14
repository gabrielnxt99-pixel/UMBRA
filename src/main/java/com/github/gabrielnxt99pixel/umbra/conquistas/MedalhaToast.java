package com.github.gabrielnxt99pixel.umbra.conquistas;

import com.umbra.render.Draw;
import com.umbra.render.UFont;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.concurrent.ConcurrentLinkedQueue;

/** Aviso animado no topo da tela quando voce desbloqueia uma medalha. */
public final class MedalhaToast {

    public static final MedalhaToast EVENTOS = new MedalhaToast();
    private static final ConcurrentLinkedQueue<UmbraConquistas.Medalha> FILA = new ConcurrentLinkedQueue<UmbraConquistas.Medalha>();
    private static final long DURACAO = 5200, ENTRADA = 350, SAIDA = 400;

    private static UmbraConquistas.Medalha atual;
    private static long inicio;

    private MedalhaToast() {}

    public static void mostrar(UmbraConquistas.Medalha m) {
        FILA.add(m);
    }

    @SubscribeEvent
    public void desenhar(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        long agora = System.currentTimeMillis();
        if (atual == null || agora - inicio > DURACAO) {
            atual = FILA.poll();
            if (atual == null) return;
            inicio = agora;
            som(atual);
        }
        try {
            render(e.resolution, agora - inicio);
        } catch (Throwable ignored) {
        }
    }

    private static void som(UmbraConquistas.Medalha m) {
        try {
            boolean grande = UmbraConquistas.EPICA.equals(m.rar) || UmbraConquistas.LENDARIA.equals(m.rar);
            Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(
                    new ResourceLocation(grande ? "random.levelup" : "random.orb"), grande ? 1.0f : 1.4f));
        } catch (Throwable ignored) {
        }
    }

    private static void render(ScaledResolution sr, long t) {
        UmbraConquistas.Medalha m = atual;
        float entrada = Math.min(1f, t / (float) ENTRADA);
        float saida = t > DURACAO - SAIDA ? Math.max(0f, (DURACAO - t) / (float) SAIDA) : 1f;
        float a = Math.min(entrada, saida);
        float suave = 1f - (1f - entrada) * (1f - entrada) * (1f - entrada);
        int cor = UmbraConquistas.corRaridade(m.rar);
        boolean lendaria = UmbraConquistas.LENDARIA.equals(m.rar), epica = UmbraConquistas.EPICA.equals(m.rar);

        float w = 230, h = 56, x = (sr.getScaledWidth() - w) / 2f, y = 6 - (1f - suave) * 70;
        Draw.begin();
        if (lendaria || epica) {
            float pulso = 0.6f + 0.4f * (float) Math.sin(t / 180.0);
            Draw.glow(x, y, w, h, 16, Draw.alpha(cor, 0.55f * a * pulso));
        }
        Draw.panel(x, y, w, h, 10, Draw.alpha(0xF0120F0A, a), Draw.alpha(cor, a));
        Draw.gradientH(x + 10, y + h - 3, w - 20, 1.2f, Draw.alpha(cor & 0xFFFFFF, 0), Draw.alpha(cor, a));
        // medalha com um "pulo" quando entra
        float s = 44 * (t < 600 ? 1f + 0.25f * (float) Math.sin(Math.PI * t / 600.0) : 1f);
        float mx = x + 8 + (44 - s) / 2f, my = y + 6 + (44 - s) / 2f;
        if (lendaria) Draw.glow(x + 8, y + 6, 44, 44, 10, Draw.alpha(0xFFFFB000, 0.5f * a));
        Draw.image("medalhas/" + m.id + ".png", mx, my, s, s, Draw.alpha(0xFFFFFFFF, a));
        float tx = x + 60;
        UFont.MEDIUM.draw("CONQUISTA DESBLOQUEADA  •  " + UmbraConquistas.nomeRaridade(m.rar).toUpperCase(), tx, y + 8, 6.5f, Draw.alpha(cor, a));
        UFont.SEMIBOLD.draw(m.nome, tx, y + 18, 11.5f, Draw.alpha(0xFFFFFFFF, a));
        UFont.REGULAR.draw(UFont.REGULAR.trim(m.desc, 7.5f, w - 70), tx, y + 35, 7.5f, Draw.alpha(0xFFB8B0A0, a));
        Draw.end();
    }
}
