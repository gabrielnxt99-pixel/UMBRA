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
        try {
            Field f = Class.forName("com.umbra.gui.ClickGuiScreen").getDeclaredField("tab");
            f.setAccessible(true);
            f.setInt(null, 2);
            Minecraft.getMinecraft().displayGuiScreen(new com.umbra.gui.ClickGuiScreen());
        } catch (Throwable t) {
            Minecraft.getMinecraft().displayGuiScreen(new UmbraCosmeticsScreen(anterior));
        }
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
