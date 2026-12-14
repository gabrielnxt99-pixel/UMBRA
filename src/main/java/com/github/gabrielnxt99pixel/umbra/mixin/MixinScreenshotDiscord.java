package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.online.DiscordPrints;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ScreenShotHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;

/**
 * F2: em vez de (ou alem de) salvar na pasta screenshots, manda o print pro Discord.
 * Pega a imagem no momento em que o Minecraft ia gravar o arquivo.
 */
@Mixin(ScreenShotHelper.class)
public abstract class MixinScreenshotDiscord {

    private static boolean umbra$enviado;

    @Redirect(method = "saveScreenshot(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;",
            require = 0, at = @At(value = "INVOKE", remap = false,
            target = "Ljavax/imageio/ImageIO;write(Ljava/awt/image/RenderedImage;Ljava/lang/String;Ljava/io/File;)Z"))
    private static boolean umbra$gravar(RenderedImage img, String formato, File arquivo) throws IOException {
        umbra$enviado = false;
        com.github.gabrielnxt99pixel.umbra.conquistas.UmbraConquistas.somar("prints", 1);
        if (!DiscordPrints.ativo() || !(img instanceof BufferedImage)) return ImageIO.write(img, formato, arquivo);
        boolean salvar = DiscordPrints.salvarNaPasta();
        boolean ok = !salvar || ImageIO.write(img, formato, arquivo);
        DiscordPrints.enviar((BufferedImage) img, arquivo, salvar && ok);
        umbra$enviado = true;
        return ok;
    }

    @Inject(method = "saveScreenshot(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;",
            require = 0, at = @At("RETURN"), cancellable = true)
    private static void umbra$mensagem(File dir, String nome, int w, int h, Framebuffer fb, CallbackInfoReturnable<IChatComponent> cir) {
        if (!umbra$enviado) return;
        umbra$enviado = false;
        if (DiscordPrints.salvarNaPasta()) return; // mantem a mensagem normal "Saved screenshot as ..."
        cir.setReturnValue(new ChatComponentText(EnumChatFormatting.GOLD + "[UMBRA] " + EnumChatFormatting.GRAY + "Enviando print pro Discord..."));
    }
}
