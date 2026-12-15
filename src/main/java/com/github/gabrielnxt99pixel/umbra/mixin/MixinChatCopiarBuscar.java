package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.chat.ChatAcesso;
import com.github.gabrielnxt99pixel.umbra.chat.ChatBuscaScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Chat aberto: botao direito numa mensagem copia o texto dela; Ctrl+F abre a busca no historico.
 */
@Mixin(GuiChat.class)
public abstract class MixinChatCopiarBuscar {

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true, require = 0)
    private void umbra$copiar(int mouseX, int mouseY, int botao, CallbackInfo ci) {
        if (botao != 1) return;
        try {
            Minecraft mc = Minecraft.getMinecraft();
            GuiNewChat chat = mc.ingameGUI.getChatGUI();
            if (!(chat instanceof ChatAcesso)) return;
            ChatAcesso a = (ChatAcesso) chat;
            List<ChatLine> desenhadas = a.umbra$linhasDesenhadas();
            ScaledResolution sr = new ScaledResolution(mc);
            int escala = sr.getScaleFactor();
            float chatEsc = chat.getChatScale();
            int x = MathHelper.floor_float((Mouse.getX() / escala - 3) / chatEsc);
            int y = MathHelper.floor_float((Mouse.getY() / escala - 27) / chatEsc);
            if (x < 0 || y < 0) return;
            int linhas = Math.min(chat.getLineCount(), desenhadas.size());
            if (x > MathHelper.floor_float(chat.getChatWidth() / chatEsc) || y >= mc.fontRendererObj.FONT_HEIGHT * linhas + linhas) return;
            int idx = y / mc.fontRendererObj.FONT_HEIGHT + a.umbra$rolagem();
            if (idx < 0 || idx >= desenhadas.size()) return;
            ChatLine linha = desenhadas.get(idx);
            String texto = linha.getChatComponent().getUnformattedText();
            // a mensagem inteira (se ela foi quebrada em varias linhas na tela)
            for (ChatLine l : a.umbra$linhas()) {
                if (l.getUpdatedCounter() == linha.getUpdatedCounter() && l.getChatLineID() == linha.getChatLineID()) {
                    texto = l.getChatComponent().getUnformattedText();
                    break;
                }
            }
            texto = EnumChatFormatting.getTextWithoutFormattingCodes(texto);
            GuiScreen.setClipboardString(texto);
            mc.ingameGUI.setRecordPlaying(EnumChatFormatting.GREEN + "Mensagem copiada!", false);
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true, require = 0)
    private void umbra$buscar(char c, int code, CallbackInfo ci) {
        if (code == Keyboard.KEY_F && GuiScreen.isCtrlKeyDown()) {
            Minecraft.getMinecraft().displayGuiScreen(new ChatBuscaScreen());
            ci.cancel();
        }
    }
}
