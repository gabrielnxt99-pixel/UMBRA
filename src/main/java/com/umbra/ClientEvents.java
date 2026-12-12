package com.umbra;

import com.umbra.gui.ClickGuiScreen;
import com.umbra.gui.HudEditorScreen;
import com.umbra.gui.MainMenuScreen;
import com.umbra.gui.ServerListScreen;
import com.umbra.module.HudModule;
import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.impl.ZoomModule;
import com.umbra.util.CpsTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.lang.reflect.Field;
import java.util.List;

public final class ClientEvents {

    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        while (Umbra.KEY_MENU.isPressed()) {
            if (mc.currentScreen == null && mc.thePlayer != null) mc.displayGuiScreen(new ClickGuiScreen());
        }
        tickModules(false);
        Umbra.capes().tick();
        Umbra.fpsBoost().tick();
        Umbra.backgrounds().poll();
        Umbra.skins().poll();
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent e) {
        tickModules(true);
        if (Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()) {
            int code = Keyboard.getEventKey();
            if (code != 0) pressBind(code);
        }
    }

    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent e) {
        tickModules(true);
        int b = Mouse.getEventButton();
        if (b >= 2 && Mouse.getEventButtonState()) pressBind(b - 100);
    }

    /** Toggles modules bound to this key and fires AutoText messages. */
    private void pressBind(int code) {
        if (mc.currentScreen != null || mc.thePlayer == null) return;
        List<Module> all = Umbra.modules().all();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).key() == code) all.get(i).toggle();
        }
        Umbra.modules().autoText.press(code);
    }

    private void tickModules(boolean input) {
        List<Module> list = Umbra.modules().tickers();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            if (!m.enabled()) continue;
            if (input) m.onInput();
            else m.onTick();
        }
    }

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (mc.currentScreen != null) return;
        if (Umbra.modules().freeCam.active() && e.buttonstate && e.button >= 0) {
            e.setCanceled(true); // no attacking / using items from the free camera
            return;
        }
        if (e.buttonstate && (e.button == 0 || e.button == 1)) CpsTracker.click(e.button);
        if (e.buttonstate && e.button == 2 && Config.MIDDLE_FRIEND.value && mc.objectMouseOver != null
                && mc.objectMouseOver.entityHit instanceof EntityPlayer) {
            String name = mc.objectMouseOver.entityHit.getName();
            boolean now = Umbra.friends().toggle(name);
            mc.thePlayer.addChatMessage(new ChatComponentText("\u00a78[\u00a7dUmbra\u00a78] \u00a7f" + name
                    + (now ? " \u00a7afoi adicionado aos amigos." : " \u00a7cfoi removido dos amigos.")));
            e.setCanceled(true);
            return;
        }
        if (e.dwheel != 0 && Umbra.modules().zoom.scroll(e.dwheel)) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onFov(FOVUpdateEvent e) {
        ZoomModule z = Umbra.modules().zoom;
        if (z.zooming()) e.newfov = z.factor();
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent e) {
        if (!Config.MAIN_MENU.value || e.gui == null) return;
        if (e.gui instanceof GuiMainMenu) e.gui = new MainMenuScreen();
        else if (e.gui.getClass() == GuiMultiplayer.class) e.gui = new ServerListScreen(parentOf(e.gui));
    }

    /** The screen a vanilla Multiplayer screen would return to. */
    private static GuiScreen parentOf(GuiScreen multiplayer) {
        try {
            for (Field f : GuiMultiplayer.class.getDeclaredFields()) {
                if (f.getType() == GuiScreen.class) {
                    f.setAccessible(true);
                    GuiScreen p = (GuiScreen) f.get(multiplayer);
                    if (p != null && !(p instanceof GuiMainMenu)) return p;
                }
            }
        } catch (Exception ignored) {
        }
        return new MainMenuScreen();
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START) return;
        Umbra.modules().freeCam.syncRotation();
        Umbra.fpsBoost().frame();
        List<ModuleManager.Frame> frames = Umbra.modules().frames();
        for (int i = 0; i < frames.size(); i++) {
            if (((Module) frames.get(i)).enabled()) frames.get(i).onFrame();
        }
    }

    @SubscribeEvent
    public void onHand(RenderHandEvent e) {
        if (Umbra.modules().freeCam.active()) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onRenderLiving(RenderLivingEvent.Pre e) {
        if (Umbra.fpsBoost().hideLiving(e.entity, e.x, e.y, e.z)) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onNameTag(RenderLivingEvent.Specials.Pre e) {
        if (Umbra.modules().nameTags.replaces(e.entity)) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onWorldRender(RenderWorldLastEvent e) {
        List<ModuleManager.World3D> list = Umbra.modules().world3d();
        for (int i = 0; i < list.size(); i++) {
            ModuleManager.World3D m = list.get(i);
            if (((Module) m).enabled()) m.render3D(e.partialTicks);
        }
    }

    @SubscribeEvent
    public void onOverlayPre(RenderGameOverlayEvent.Pre e) {
        if (e.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS || !Umbra.modules().crosshair.enabled()) return;
        e.setCanceled(true);
        Umbra.modules().crosshair.render(e.resolution);
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (mc.currentScreen instanceof HudEditorScreen || Config.HIDE_IN_F3.value && mc.gameSettings.showDebugInfo) return;
        List<HudModule> list = Umbra.modules().hud();
        for (int i = 0; i < list.size(); i++) {
            HudModule m = list.get(i);
            if (m.enabled()) m.renderAt(e.resolution);
        }
        List<ModuleManager.Overlay2D> overlays = Umbra.modules().overlays();
        for (int i = 0; i < overlays.size(); i++) {
            if (((Module) overlays.get(i)).enabled()) overlays.get(i).render2D(e.resolution);
        }
        GlStateManager.color(1f, 1f, 1f, 1f);
    }
}
