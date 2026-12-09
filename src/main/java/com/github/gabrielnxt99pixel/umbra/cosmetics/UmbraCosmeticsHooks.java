package com.github.gabrielnxt99pixel.umbra.cosmetics;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/** Liga os cosmeticos no jogo: desenho nos jogadores, tecla J, /cosmeticos e botao na aba Cosmetics. */
public class UmbraCosmeticsHooks {

    private static final KeyBinding TECLA = new KeyBinding("UMBRA Cosmetics", Keyboard.KEY_J, "UMBRA");
    private static boolean abrirNoProximoTick = false;
    private static final int BW = 120, BH = 18;

    public static void iniciar() {
        UmbraCosmetics.carregar();
        ClientRegistry.registerKeyBinding(TECLA);
        ClientCommandHandler.instance.registerCommand(new Comando());
        MinecraftForge.EVENT_BUS.register(new UmbraCosmeticsHooks());
    }

    /** Chamado no post-init: adiciona a camada de cosmeticos nos dois modelos de jogador (normal e slim). */
    @SuppressWarnings("unchecked")
    public static void registrarCamada() {
        for (RenderPlayer r : Minecraft.getMinecraft().getRenderManager().getSkinMap().values()) {
            try {
                Field f = null;
                for (String nome : Arrays.asList("layerRenderers", "field_177097_h")) {
                    try {
                        f = RendererLivingEntity.class.getDeclaredField(nome);
                        break;
                    } catch (NoSuchFieldException ignored) {
                    }
                }
                if (f == null) continue;
                f.setAccessible(true);
                ((List<Object>) f.get(r)).add(new LayerUmbraCosmetics(r));
            } catch (Throwable t) {
                System.out.println("[UMBRA] Nao consegui adicionar os cosmeticos: " + t);
            }
        }
    }

    public static void abrir(GuiScreen anterior) {
        Minecraft.getMinecraft().displayGuiScreen(new UmbraCosmeticsScreen(anterior));
    }

    @SubscribeEvent
    public void onTecla(InputEvent.KeyInputEvent e) {
        if (TECLA.isPressed() && Minecraft.getMinecraft().currentScreen == null) abrir(null);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.END && abrirNoProximoTick) {
            abrirNoProximoTick = false;
            abrir(null);
        }
    }

    // ---------- botao dentro da aba "Cosmetics" do UMBRA ----------
    private static boolean naAbaCosmeticos(GuiScreen g) {
        if (g == null || !g.getClass().getName().equals("com.umbra.gui.ClickGuiScreen")) return false;
        try {
            Field f = g.getClass().getDeclaredField("tab");
            f.setAccessible(true);
            return f.getInt(null) == 2;
        } catch (Throwable t) {
            return false;
        }
    }

    private static int bx(GuiScreen g) { return g.width - BW - 6; }
    private static int by(GuiScreen g) { return g.height - BH - 6; }

    @SubscribeEvent
    public void onDesenhar(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (!naAbaCosmeticos(e.gui)) return;
        int x = bx(e.gui), y = by(e.gui);
        boolean em = e.mouseX >= x && e.mouseX < x + BW && e.mouseY >= y && e.mouseY < y + BH;
        Gui.drawRect(x - 1, y - 1, x + BW + 1, y + BH + 1, 0xFF8A5CD6);
        Gui.drawRect(x, y, x + BW, y + BH, em ? 0xFF6B2FB3 : 0xFF1C0F33);
        FontRenderer f = Minecraft.getMinecraft().fontRendererObj;
        String s = "Wings, Auras & more  »";
        f.drawStringWithShadow(s, x + (BW - f.getStringWidth(s)) / 2, y + 5, 0xFFFFFF);
    }

    @SubscribeEvent
    public void onClique(GuiScreenEvent.MouseInputEvent.Pre e) {
        if (!Mouse.getEventButtonState() || Mouse.getEventButton() != 0 || !naAbaCosmeticos(e.gui)) return;
        Minecraft mc = Minecraft.getMinecraft();
        int mx = Mouse.getEventX() * e.gui.width / mc.displayWidth;
        int my = e.gui.height - Mouse.getEventY() * e.gui.height / mc.displayHeight - 1;
        int x = bx(e.gui), y = by(e.gui);
        if (mx >= x && mx < x + BW && my >= y && my < y + BH) {
            abrir(e.gui);
            e.setCanceled(true);
        }
    }

    /** /cosmeticos (ou /cosmetics) abre a tela */
    private static class Comando extends CommandBase {
        @Override public String getCommandName() { return "cosmeticos"; }
        @Override public List<String> getCommandAliases() { return Arrays.asList("cosmetics", "umbracosmetics"); }
        @Override public String getCommandUsage(ICommandSender s) { return "/cosmeticos"; }
        @Override public int getRequiredPermissionLevel() { return 0; }
        @Override public boolean canCommandSenderUseCommand(ICommandSender s) { return true; }
        @Override public void processCommand(ICommandSender s, String[] args) { abrirNoProximoTick = true; }
    }
}
