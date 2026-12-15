package com.github.gabrielnxt99pixel.umbra.chat;

import com.umbra.gui.UScreen;
import com.umbra.render.Draw;
import com.umbra.render.Theme;
import com.umbra.render.UFont;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

/** Busca no historico do chat (Ctrl+F com o chat aberto). Clique numa mensagem para copiar. */
public final class ChatBuscaScreen extends UScreen {

    private String busca = "";
    private final List<String[]> resultados = new ArrayList<String[]>(); // {formatado, puro}
    private String buscaFeita = null;
    private int totalFeito = -1;
    private float rolagem, rolagemAlvo, rolagemMax;
    private String aviso = "";
    private long avisoEm;

    private static final float LH = 15;

    private List<ChatLine> historico() {
        GuiNewChat chat = mc.ingameGUI.getChatGUI();
        if (chat instanceof ChatAcesso) return ((ChatAcesso) chat).umbra$linhas();
        return new ArrayList<ChatLine>();
    }

    private void filtrar() {
        List<ChatLine> h = historico();
        if (busca.equals(buscaFeita) && h.size() == totalFeito) return;
        buscaFeita = busca;
        totalFeito = h.size();
        resultados.clear();
        String b = busca.trim().toLowerCase();
        for (ChatLine l : new ArrayList<ChatLine>(h)) {
            String fmt = l.getChatComponent().getFormattedText();
            String puro = EnumChatFormatting.getTextWithoutFormattingCodes(l.getChatComponent().getUnformattedText());
            if (b.isEmpty() || puro.toLowerCase().contains(b)) resultados.add(new String[]{fmt, puro});
        }
    }

    /** corta um texto com codigos de cor do Minecraft para caber na largura */
    private static String cortarMC(String s, float tam, float max) {
        if (UFont.REGULAR.widthMC(s, tam) <= max) return s;
        int fim = s.length();
        while (fim > 1 && UFont.REGULAR.widthMC(s.substring(0, fim) + "...", tam) > max) fim -= Math.max(1, (fim / 12));
        return s.substring(0, fim) + "...";
    }

    private float painelW() { return Math.min(760, vw - 40); }

    @Override
    protected void render(float partial) {
        Draw.rect(0, 0, vw, vh, 0xB0000000);
        float pw = painelW(), ph = vh - 40, px = (vw - pw) / 2f, py = 20;
        Draw.panel(px, py, pw, ph, 12, 0xF5141210, 0x88F2C94C);
        Draw.icon("search", px + 18, py + 16, 18, 0xFFFFD36B);
        UFont.SEMIBOLD.draw("Buscar no chat", px + 44, py + 14, 15, 0xFFFFFFFF);
        filtrar();
        UFont.REGULAR.draw(resultados.size() + " de " + totalFeito + " mensagens  •  clique para copiar  •  Esc para voltar", px + 44, py + 33, 8.5f, Theme.MUTED);

        float cy = py + 52;
        Draw.panel(px + 16, cy, pw - 32, 30, 8, 0xFF0F0D09, 0xFFFFD36B);
        String t = busca.isEmpty() ? "Digite para buscar..." : busca;
        UFont.REGULAR.draw(t + (System.currentTimeMillis() / 500 % 2 == 0 ? "|" : ""), px + 28, cy + 10, 10.5f, busca.isEmpty() ? 0xFF6E6656 : Theme.TEXT);

        float ly = cy + 40, lh = py + ph - 12 - ly;
        rolagemMax = Math.max(0, resultados.size() * LH - lh);
        rolagemAlvo = Math.max(0, Math.min(rolagemMax, rolagemAlvo));
        rolagem += (rolagemAlvo - rolagem) * 0.35f;
        if (Math.abs(rolagem - rolagemAlvo) < 0.3f) rolagem = rolagemAlvo;
        scissor(px + 4, ly, pw - 8, lh);
        // mais nova embaixo, como no chat
        for (int i = 0; i < resultados.size(); i++) {
            float y = ly + lh - (i + 1) * LH + rolagem;
            if (y + LH < ly || y > ly + lh) continue;
            boolean em = hover(px + 16, y, pw - 32, LH) && in(mx, my, px, ly, pw, lh);
            if (em) Draw.round(px + 14, y - 1, pw - 28, LH, 4, 0x33FFC53D);
            UFont.REGULAR.drawMC(cortarMC(resultados.get(i)[0], 9.5f, pw - 44), px + 20, y + 2, 9.5f, 0xFFFFFFFF);
        }
        endScissor();
        if (resultados.isEmpty()) UFont.REGULAR.center(busca.isEmpty() ? "O chat está vazio." : "Nada encontrado.", px + pw / 2f, ly + lh / 2f, 10, Theme.MUTED);
        if (!aviso.isEmpty() && System.currentTimeMillis() - avisoEm < 2000) {
            float aw = UFont.MEDIUM.width(aviso, 10) + 28;
            Draw.panel((vw - aw) / 2f, py + ph - 44, aw, 26, 13, 0xF0141210, 0xFF3DDC84);
            UFont.MEDIUM.center(aviso, vw / 2f, py + ph - 37, 10, Theme.TEXT);
        }
    }

    @Override
    protected void click(float x, float y, int button) {
        if (button != 0) return;
        float pw = painelW(), ph = vh - 40, px = (vw - pw) / 2f, py = 20;
        float ly = py + 92, lh = py + ph - 12 - ly;
        if (!in(x, y, px, ly, pw, lh)) return;
        for (int i = 0; i < resultados.size(); i++) {
            float ry = ly + lh - (i + 1) * LH + rolagem;
            if (in(x, y, px + 16, ry, pw - 32, LH)) {
                GuiScreen.setClipboardString(resultados.get(i)[1]);
                aviso = "Mensagem copiada!";
                avisoEm = System.currentTimeMillis();
                clickSound();
                return;
            }
        }
    }

    @Override
    protected void scroll(float x, float y, int dir) {
        rolagemAlvo += dir * LH * 3;
    }

    @Override
    protected void key(char c, int code) {
        if (code == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(new GuiChat());
            return;
        }
        if (code == Keyboard.KEY_BACK) {
            if (!busca.isEmpty()) busca = busca.substring(0, busca.length() - 1);
        } else if (code == Keyboard.KEY_V && GuiScreen.isCtrlKeyDown()) {
            String cl = GuiScreen.getClipboardString();
            if (cl != null) busca = (busca + cl.replace("\n", " ")).substring(0, Math.min(60, (busca + cl).length()));
        } else if (c >= ' ' && c != 127 && busca.length() < 60) {
            busca += c;
        }
        rolagemAlvo = 0;
    }
}
