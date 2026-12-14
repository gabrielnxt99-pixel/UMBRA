package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.online.UmbraBadge;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mesmo selo do MixinNametagBadge, para a nametag de quem esta agachado (o Minecraft desenha essa em outro lugar). */
@Mixin(RendererLivingEntity.class)
public abstract class MixinNametagBadgeAgachado {

    private static boolean umbra$seloAgachado;
    private static String umbra$nomeAg;

    @Inject(method = "renderName(Lnet/minecraft/entity/EntityLivingBase;DDD)V", at = @At("HEAD"), require = 0)
    private void umbra$inicio(EntityLivingBase e, double x, double y, double z, CallbackInfo ci) {
        umbra$seloAgachado = false;
        try {
            if (e instanceof EntityPlayer && e.isSneaking()) {
                umbra$nomeAg = ((EntityPlayer) e).getGameProfile().getName();
                umbra$seloAgachado = UmbraBadge.tem(umbra$nomeAg);
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "renderName(Lnet/minecraft/entity/EntityLivingBase;DDD)V", at = @At("RETURN"), require = 0)
    private void umbra$fim(EntityLivingBase e, double x, double y, double z, CallbackInfo ci) {
        umbra$seloAgachado = false;
    }

    @Redirect(method = "renderName(Lnet/minecraft/entity/EntityLivingBase;DDD)V", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;getStringWidth(Ljava/lang/String;)I"))
    private int umbra$largura(FontRenderer f, String s) {
        return f.getStringWidth(s) + (umbra$seloAgachado ? 10 : 0);
    }

    @Redirect(method = "renderName(Lnet/minecraft/entity/EntityLivingBase;DDD)V", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"))
    private int umbra$texto(FontRenderer f, String s, int x, int y, int cor) {
        if (!umbra$seloAgachado) return f.drawString(s, x, y, cor);
        try {
            int a = cor >>> 24;
            UmbraBadge.desenhar(x, y - 0.5f, 8f, a == 0 ? 1f : a / 255f);
        } catch (Throwable ignored) {
        }
        return umbra$escreverAg(f, s, x + 10, y, cor);
    }

    /** escreve a nametag; com o Nick Brilhante ligado, o nick sai com o brilho dourado */
    private static int umbra$escreverAg(FontRenderer f, String s, int x, int y, int cor) {
        String nick = umbra$nomeAg;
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
