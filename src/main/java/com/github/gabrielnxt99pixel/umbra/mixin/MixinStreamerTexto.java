package com.github.gabrielnxt99pixel.umbra.mixin;

import com.umbra.module.impl.StreamerModule;
import net.minecraft.client.gui.FontRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Modo streamer: troca o IP do servidor (e, se quiser, o seu nick) em todo texto que o Minecraft desenha. */
@Mixin(FontRenderer.class)
public abstract class MixinStreamerTexto {

    @ModifyVariable(method = "drawString(Ljava/lang/String;FFIZ)I", at = @At("HEAD"), ordinal = 0, require = 0)
    private String umbra$esconder(String texto) {
        try {
            return StreamerModule.filtrar(texto);
        } catch (Throwable t) {
            return texto;
        }
    }
}
