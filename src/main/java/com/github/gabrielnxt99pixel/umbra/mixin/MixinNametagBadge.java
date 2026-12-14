package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.online.UmbraBadge;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Nametag normal do Minecraft (em cima da cabeca): selo dourado do UMBRA antes do nick.
 * O fundo da nametag fica 10 px mais largo e o texto anda para a direita, abrindo lugar para o selo.
 */
@Mixin(Render.class)
public abstract class MixinNametagBadge {

    private static boolean umbra$selo;
    private static String umbra$nome;

    @Inject(method = "renderLivingLabel", at = @At("HEAD"), require = 0)
    private void umbra$inicio(Entity e, String str, double x, double y, double z, int dist, CallbackInfo ci) {
        umbra$selo = false;
        try {
            if (e instanceof EntityPlayer && str != null) {
                String nome = ((EntityPlayer) e).getGameProfile().getName();
                umbra$selo = nome != null && str.contains(nome) && UmbraBadge.tem(nome);
                umbra$nome = nome;
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "renderLivingLabel", at = @At("RETURN"), require = 0)
    private void umbra$fim(Entity e, String str, double x, double y, double z, int dist, CallbackInfo ci) {
        umbra$selo = false;
    }

    @Redirect(method = "renderLivingLabel", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;getStringWidth(Ljava/lang/String;)I"))
    private int umbra$largura(FontRenderer f, String s) {
        return f.getStringWidth(s) + (umbra$selo ? 10 : 0);
    }

    @Redirect(method = "renderLivingLabel", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"))
    private int umbra$texto(FontRenderer f, String s, int x, int y, int cor) {
        if (!umbra$selo) return f.drawString(s, x, y, cor);
        try {
            int a = cor >>> 24;
            UmbraBadge.desenhar(x, y - 0.5f, 8f, a == 0 ? 1f : a / 255f);
        } catch (Throwable ignored) {
        }
        return umbra$escrever(f, s, x + 10, y, cor);
    }

    /** escreve a nametag; com o Nick Brilhante ligado, o nick sai com o brilho dourado */
    private static int umbra$escrever(FontRenderer f, String s, int x, int y, int cor) {
        String nick = umbra$nome;
        int i = nick == null || !com.umbra.module.impl.NickBrilhanteModule.naNametag() ? -1 : s.indexOf(nick);
        if (i < 0) return f.drawString(s, x, y, cor);
        String antes = s.substring(0, i), depois = s.substring(i + nick.length());
        f.drawString(antes, x, y, cor);
        int cx = x + f.getStringWidth(antes);
        long agora = System.currentTimeMillis();
        int alfa = cor & 0xFF000000;
        if (alfa == 0) alfa = 0xFF000000;
        for (int k = 0; k < nick.length(); k++) {
            char c = nick.charAt(k);
            f.drawString(String.valueOf(c), cx, y, alfa | com.umbra.module.impl.NickBrilhanteModule.cor(k, agora));
            cx += f.getCharWidth(c);
        }
        return f.drawString(depois, cx, y, cor);
    }
}
