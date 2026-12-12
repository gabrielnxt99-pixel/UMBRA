package com.umbra.module.impl;

import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MovementInput;
import org.lwjgl.input.Keyboard;

/**
 * Free camera: the view detaches into a camera that flies through walls, while your real
 * character stays exactly where it was (a copy of it is drawn there so you can see yourself).
 * Your player never moves, so the server only sees you standing still.
 */
public final class FreeCamModule extends Module implements ModuleManager.Ticking {

    public static final int BODY_ID = -918273;

    private static final Setting FAST = new Setting("fast", "Faster speed", false);
    private static final Setting[] SETTINGS = {FAST};

    private EntityOtherPlayerMP camera, body;
    private EntityPlayerSP player;
    private Object world;
    private MovementInput savedInput;
    private int savedView;
    private boolean savedChunks;

    public FreeCamModule() {
        super("freecam", "FreeCam", "Fly a free camera through walls; you stay put. Key: F6.", "camera", Category.FACTIONS, false);
        defaultKey(Keyboard.KEY_F6);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    protected boolean persistent() {
        return false;
    }

    public boolean active() {
        return camera != null;
    }

    @Override
    protected void onEnable() {
        if (mc.thePlayer == null || mc.theWorld == null) return;
        player = mc.thePlayer;
        world = mc.theWorld;

        camera = new EntityOtherPlayerMP(mc.theWorld, player.getGameProfile());
        camera.copyLocationAndAnglesFrom(player);
        camera.prevPosX = camera.lastTickPosX = camera.posX;
        camera.prevPosY = camera.lastTickPosY = camera.posY;
        camera.prevPosZ = camera.lastTickPosZ = camera.posZ;
        camera.inventory.copyInventory(player.inventory);
        camera.setHealth(player.getHealth());

        body = new EntityOtherPlayerMP(mc.theWorld, player.getGameProfile());
        body.copyLocationAndAnglesFrom(player);
        body.rotationYawHead = body.prevRotationYawHead = player.rotationYawHead;
        body.renderYawOffset = body.prevRenderYawOffset = player.renderYawOffset;
        body.inventory.copyInventory(player.inventory);
        mc.theWorld.addEntityToWorld(BODY_ID, body);

        savedInput = player.movementInput;
        player.movementInput = new MovementInput();
        savedView = mc.gameSettings.thirdPersonView;
        mc.gameSettings.thirdPersonView = 0;
        savedChunks = mc.renderChunksMany;
        mc.renderChunksMany = false;
        mc.setRenderViewEntity(camera);
    }

    @Override
    protected void onDisable() {
        if (camera == null) return;
        if (player != null && savedInput != null) player.movementInput = savedInput;
        mc.gameSettings.thirdPersonView = savedView;
        mc.renderChunksMany = savedChunks;
        if (mc.thePlayer != null) mc.setRenderViewEntity(mc.thePlayer);
        if (mc.theWorld != null && mc.theWorld == world) mc.theWorld.removeEntityFromWorld(BODY_ID);
        camera = body = null;
        player = null;
        world = null;
        savedInput = null;
    }

    @Override
    public void onTick() {
        if (camera == null || mc.thePlayer != player || mc.theWorld != world) {
            setEnabled(false);
            return;
        }
        syncRotation();
        // the HUD (hotbar, hearts, armor) reads the view entity, so mirror the real player's state
        camera.inventory.copyInventory(player.inventory);
        camera.setHealth(player.getHealth());
        camera.prevPosX = camera.lastTickPosX = camera.posX;
        camera.prevPosY = camera.lastTickPosY = camera.posY;
        camera.prevPosZ = camera.lastTickPosZ = camera.posZ;
        if (mc.currentScreen != null) return;

        GameSettings gs = mc.gameSettings;
        float forward = (down(gs.keyBindForward.getKeyCode()) ? 1 : 0) - (down(gs.keyBindBack.getKeyCode()) ? 1 : 0);
        float strafe = (down(gs.keyBindLeft.getKeyCode()) ? 1 : 0) - (down(gs.keyBindRight.getKeyCode()) ? 1 : 0);
        float vertical = (down(gs.keyBindJump.getKeyCode()) ? 1 : 0) - (down(gs.keyBindSneak.getKeyCode()) ? 1 : 0);
        double speed = (FAST.value ? 1.2 : 0.6) * (down(gs.keyBindSprint.getKeyCode()) ? 2.0 : 1.0);
        double len = Math.sqrt(forward * forward + strafe * strafe);
        if (len > 1) {
            forward /= len;
            strafe /= len;
        }
        double yaw = Math.toRadians(camera.rotationYaw);
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        camera.posX += (strafe * cos - forward * sin) * speed;
        camera.posZ += (forward * cos + strafe * sin) * speed;
        camera.posY += vertical * speed;
    }

    /** Camera looks where the mouse points (mouse input still turns the real player). */
    public void syncRotation() {
        if (camera == null || player == null) return;
        camera.rotationYaw = player.rotationYaw;
        camera.prevRotationYaw = player.prevRotationYaw;
        camera.rotationPitch = player.rotationPitch;
        camera.prevRotationPitch = player.prevRotationPitch;
        camera.rotationYawHead = camera.prevRotationYawHead = player.rotationYaw;
    }

    private static boolean down(int code) {
        if (code == 0) return false;
        if (code < 0) return org.lwjgl.input.Mouse.isButtonDown(code + 100);
        return code < 256 && Keyboard.isKeyDown(code);
    }
}
