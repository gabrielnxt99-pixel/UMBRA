package com.umbra.gui;

import com.umbra.Umbra;
import com.umbra.account.Account;
import com.umbra.account.AccountManager;
import com.umbra.account.SkinHeads;
import com.umbra.render.Draw;
import com.umbra.render.Theme;
import com.umbra.render.UFont;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

/** Alt Manager: offline nicks ("Pirata") and the launcher's account ("Original"). */
public final class AltManagerScreen extends UScreen {

    private static final int LINE = 0x66D6AE4F, FILL = 0xD90F0D09, FIELD = 0xCC1A1610, BLUE = 0xFFB89645, BLUE_H = 0xFFD0AB55;

    private final GuiScreen parent;
    private final TextField searchField = new TextField("Pesquisar contas...", 16, false);
    private final TextField nickField = new TextField("Digite um nick", 16, true);
    private boolean original;
    private boolean remember = true;
    private String selectedName;
    private String message = "";
    private int messageColor = Theme.GREEN;
    private float scrollY;
    private long lastClick;

    // layout
    private float lx, ly, lw, lh, rx, rw;

    public AltManagerScreen(GuiScreen parent) {
        this.parent = parent;
        nickField.text = Umbra.accounts().current();
        if (!AccountManager.validName(nickField.text)) nickField.text = "";
        original = Umbra.accounts().currentIsOriginal();
    }

    private void layoutPanels() {
        lx = 60;
        ly = 96;
        lh = 380;
        rw = Math.min(330, vw * 0.32f);
        rx = vw - 60 - rw;
        lw = rx - 18 - lx;
    }

    private List<Account> filtered() {
        List<Account> all = Umbra.accounts().list(), out = new ArrayList<>();
        String q = searchField.text.trim().toLowerCase();
        for (Account a : all) if (q.isEmpty() || a.name.toLowerCase().contains(q)) out.add(a);
        return out;
    }

    @Override
    protected void render(float partial) {
        layoutPanels();
        AccountManager acc = Umbra.accounts();
        // mesmo papel de parede do menu principal (inclusive o que voce escolheu no editor de fundos)
        Umbra.backgrounds().draw(com.umbra.cosmetics.Backgrounds.Target.MAIN, 0, 0, vw, vh);

        UFont.REGULAR.draw("UMBRA", lx, 40, 26, 0xFFF2C94C);
        Draw.gradientH(lx, 72, 180, 0.8f, 0xCCF2C94C, 0x00F2C94C);

        // ---- left: saved accounts
        Draw.panel(lx, ly, lw, lh, 10, FILL, LINE);
        Draw.moldura(lx, ly, lw, lh, 10);
        List<Account> list = filtered();
        UFont.SEMIBOLD.draw("CONTAS SALVAS (" + acc.list().size() + ")", lx + 22, ly + 18, 13, 0xFFFFFCF4);
        UFont.REGULAR.spaced("SEUS MUNDOS, SEMPRE À MÃO.", lx + 22, ly + 37, 6.5f, 0.3f, 0xFFD4C9AE);
        float sw = lw - 44 - 34;
        searchField.draw(lx + 22, ly + 56, sw, 28, 9, FIELD, 0x40B89C5A);
        float px = lx + 22 + sw + 8;
        boolean ph = hover(px, ly + 56, 28, 28);
        Draw.round(px, ly + 56, 28, 28, 5, ph ? BLUE_H : BLUE);
        Draw.icon("plus", px + 7, ly + 63, 14, 0xFFFFFFFF);

        float listY = ly + 96, listH = lh - 96 - 14;
        float maxScroll = Math.max(0, list.size() * 52 - 6 - listH);
        scrollY = Math.max(0, Math.min(scrollY, maxScroll));
        scissor(lx + 16, listY - 2, lw - 32, listH + 4);
        String current = acc.current();
        for (int i = 0; i < list.size(); i++) {
            Account a = list.get(i);
            float iy = listY + i * 52 - scrollY;
            if (iy > listY + listH || iy + 46 < listY) continue;
            boolean sel = a.name.equals(selectedName) && a.original == original;
            boolean h = hover(lx + 22, iy, lw - 44, 46) && my >= listY && my < listY + listH;
            Draw.panel(lx + 22, iy, lw - 44, 46, 6, sel ? 0xB3453C26 : (h ? 0x993A321F : 0x802B2517), sel ? 0x99E0BE6F : 0x40B89B58);
            if (sel || a.name.equals(current)) Draw.round(lx + 22, iy + 2, 3, 42, 1.5f, a.name.equals(current) ? 0xFFF0C96F : 0x80F0C96F);
            Draw.round(lx + 34, iy + 9, 28, 28, 3, 0xFF3A321F);
            SkinHeads.draw(a.name, lx + 36, iy + 11, 24);
            UFont.SEMIBOLD.draw(a.name, lx + 72, iy + 9, 11, 0xFFFFFCF4);
            String sub = a.original ? "Conta original" : "Conta offline";
            if (a.name.equals(current) && (a.original == acc.currentIsOriginal())) sub += "  -  em uso";
            UFont.REGULAR.draw(sub, lx + 72, iy + 26, 8, a.name.equals(current) ? 0xFF8FE3B0 : 0xFFD4C9AE);
            ClickGuiScreen.badge(a.original ? "ORIGINAL" : "OFFLINE", lx + lw - 34, iy + 16, a.original);
        }
        endScissor();
        if (list.isEmpty()) UFont.REGULAR.center("Nenhuma conta encontrada.", lx + lw / 2, listY + 20, 9, 0xFFB0A280);

        // ---- right: login form
        Draw.panel(rx, ly, rw, lh, 10, FILL, LINE);
        Draw.moldura(rx, ly, rw, lh, 10);
        float fx = rx + 22, fw = rw - 44;
        UFont.SEMIBOLD.draw("ENTRAR", fx, ly + 20, 14, 0xFFFFFCF4);
        Draw.rect(fx + 76, ly + 28, 56, 0.7f, 0x80FFE7AF);
        UFont.REGULAR.draw(original ? "Use a conta que abriu o jogo." : "Acesse sua conta offline.", fx, ly + 40, 8.5f, 0xFFEEE3C9);

        // type toggle
        float ty = ly + 64, half = (fw - 6) / 2;
        segment("PIRATA", fx, ty, half, !original);
        segment("ORIGINAL", fx + half + 6, ty, half, original);

        float y = ty + 44;
        if (!original) {
            UFont.SEMIBOLD.spaced("USUÁRIO", fx, y, 7, 0.3f, 0xFFEEE3C9);
            nickField.draw(fx, y + 14, fw, 32, 10, FIELD, 0x66B89C5A);
            boolean rh = hover(fx, y + 54, 110, 14);
            Draw.checkbox(fx, y + 55, 11, remember, rh);
            UFont.REGULAR.middle("Lembrar conta", fx + 19, y + 60.5f, 8.5f, 0xFFF2EBDC);
            button("Entrar  >", fx, y + 80, fw, 36, true);
        } else {
            boolean premium = acc.launcherPremium();
            Draw.panel(fx, y, fw, 62, 6, FIELD, 0x40B89C5A);
            Draw.round(fx + 10, y + 11, 40, 40, 4, 0xFF3A321F);
            SkinHeads.draw(acc.launcherName(), fx + 12, y + 13, 36);
            UFont.SEMIBOLD.draw(acc.launcherName(), fx + 60, y + 15, 11, 0xFFFFFCF4);
            UFont.REGULAR.draw(premium ? "Conta do launcher (Microsoft)" : "O launcher abriu em modo offline", fx + 60, y + 33, 8, premium ? 0xFFD4C9AE : 0xFFFFB86B);
            if (!premium) {
                UFont.REGULAR.draw("Para usar uma conta original, entre com", fx, y + 72, 8, 0xFFD4C9AE);
                UFont.REGULAR.draw("ela no launcher antes de abrir o jogo.", fx, y + 84, 8, 0xFFD4C9AE);
            }
            button(premium ? "Usar conta original  >" : "Voltar para a conta do launcher  >", fx, y + 100, fw, 36, true);
        }

        float by = ly + lh - 84;
        button("EXCLUIR CONTA SELECIONADA", fx, by, fw, 28, false);
        button("<  VOLTAR AO MENU PRINCIPAL", fx, by + 36, fw, 28, false);

        if (!message.isEmpty()) UFont.REGULAR.center(message, rx + rw / 2, by - 22, 8.5f, messageColor);
    }

    private void segment(String label, float x, float y, float w, boolean active) {
        boolean h = hover(x, y, w, 26);
        Draw.panel(x, y, w, 26, 5, active ? 0xCC80662A : (h ? 0x993A321F : FIELD), active ? 0xCCF0C96F : 0x40B89C5A);
        UFont.SEMIBOLD.center(label, x + w / 2, y + 8.5f, 8, active ? 0xFFFFFFFF : 0xFFD4C9AE);
    }

    private void button(String label, float x, float y, float w, float h, boolean primary) {
        boolean hv = hover(x, y, w, h);
        if (primary) {
            if (hv) Draw.glow(x, y, w, h, 10, 0x60B89645);
            Draw.round(x, y, w, h, 6, hv ? BLUE_H : BLUE);
            UFont.SEMIBOLD.center(label, x + w / 2, y + h / 2 - UFont.SEMIBOLD.height(10.5f) / 2, 10.5f, 0xFFFFFFFF);
        } else {
            Draw.panel(x, y, w, h, 5, hv ? 0x993A321F : 0x802B2517, hv ? 0x99E0BE6F : 0x40B89C5A);
            UFont.SEMIBOLD.center(label, x + w / 2, y + h / 2 - UFont.SEMIBOLD.height(7.5f) / 2, 7.5f, hv ? 0xFFFFFCF4 : 0xFFD4C9AE);
        }
    }

    private void say(String text, boolean ok) {
        message = text;
        messageColor = ok ? Theme.GREEN : Theme.RED;
    }

    private void login() {
        AccountManager acc = Umbra.accounts();
        if (original) {
            acc.restoreOriginal();
            say("Logado como " + acc.current() + ".", true);
            return;
        }
        String n = nickField.text.trim();
        if (!AccountManager.validName(n)) {
            say("Nick inválido: use 3 a 16 letras, números ou _.", false);
            return;
        }
        if (acc.loginOffline(n, remember)) {
            selectedName = n;
            say("Logado como " + n + " (offline).", true);
        } else {
            say("Não foi possível trocar de conta.", false);
        }
    }

    @Override
    protected void click(float x, float y, int button) {
        if (button != 0) return;
        layoutPanels();
        if (searchField.click(x, y) || nickField.click(x, y)) return;
        float sw = lw - 44 - 34, px = lx + 22 + sw + 8;
        if (in(x, y, px, ly + 56, 28, 28)) {
            clickSound();
            original = false;
            nickField.text = "";
            selectedName = null;
            focus(nickField);
            return;
        }
        float listY = ly + 96, listH = lh - 96 - 14;
        if (in(x, y, lx + 22, listY, lw - 44, listH)) {
            List<Account> list = filtered();
            int i = (int) ((y - listY + scrollY) / 52);
            if (i >= 0 && i < list.size() && (y - listY + scrollY) % 52 < 46) {
                Account a = list.get(i);
                boolean dbl = a.name.equals(selectedName) && System.currentTimeMillis() - lastClick < 350;
                selectedName = a.name;
                original = a.original;
                if (!a.original) nickField.text = a.name;
                lastClick = System.currentTimeMillis();
                clickSound();
                if (dbl) login();
            }
            return;
        }
        float fx = rx + 22, fw = rw - 44, ty = ly + 64, half = (fw - 6) / 2;
        if (in(x, y, fx, ty, half, 26)) {
            original = false;
            clickSound();
            return;
        }
        if (in(x, y, fx + half + 6, ty, half, 26)) {
            original = true;
            clickSound();
            return;
        }
        float yy = ty + 44;
        if (!original && in(x, y, fx, yy + 54, 110, 14)) {
            remember = !remember;
            clickSound();
            return;
        }
        if (in(x, y, fx, original ? yy + 100 : yy + 80, fw, 36)) {
            clickSound();
            login();
            return;
        }
        float by = ly + lh - 84;
        if (in(x, y, fx, by, fw, 28)) {
            clickSound();
            if (selectedName == null || original) {
                say("Selecione uma conta offline para excluir.", false);
            } else {
                if (Umbra.accounts().remove(selectedName)) {
                    say("Conta " + selectedName + " excluída.", true);
                    selectedName = null;
                } else {
                    say("A conta do launcher não pode ser excluída.", false);
                }
            }
            return;
        }
        if (in(x, y, fx, by + 36, fw, 28)) {
            clickSound();
            mc.displayGuiScreen(parent);
        }
    }

    @Override
    protected void scroll(float x, float y, int dir) {
        scrollY = Math.max(0, scrollY - dir * 26);
    }

    @Override
    protected void key(char c, int code) {
        if (code == Keyboard.KEY_ESCAPE) mc.displayGuiScreen(parent);
        else if (code == Keyboard.KEY_RETURN) login();
    }
}
