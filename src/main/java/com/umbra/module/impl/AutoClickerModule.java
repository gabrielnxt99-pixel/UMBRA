package com.umbra.module.impl;

import com.umbra.Umbra;
import com.umbra.module.Module;
import com.umbra.module.ModuleManager;
import com.umbra.module.Setting;
import com.umbra.module.Slider;
import com.umbra.util.CpsTracker;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.input.Mouse;

import java.util.Random;

/**
 * Hold the left or right mouse button to keep clicking at the chosen CPS, on everything you aim at (air, players,
 * mobs). The 1.8 miss delay is cleared before each left click, so swinging at air never blocks the next hit.
 * Each click goes through the normal attack / use key, so it does exactly what a real click does.
 */
public final class AutoClickerModule extends Module implements ModuleManager.Frame {

    private static final Setting LEFT = new Setting("left", "Left click", true);
    private static final Setting RIGHT = new Setting("right", "Right click", true);
    private static final Setting BLOCKS = new Setting("blocks", "Break blocks normally", true);
    private static final Setting FRIENDS = new Setting("friends", "Don't hit friends", true);
    private static final Setting RANDOM = new Setting("random", "Randomize timing", true);
    private static final Setting[] SETTINGS = {LEFT, RIGHT, BLOCKS, FRIENDS, RANDOM};
    private static final Slider LEFT_CPS = new Slider("leftCps", "Left CPS", 1, 25, 1, 12);
    private static final Slider RIGHT_CPS = new Slider("rightCps", "Right CPS", 1, 25, 1, 12);
    private static final Slider[] SLIDERS = {LEFT_CPS, RIGHT_CPS};

    private final Random random = new Random();
    private boolean heldLeft, heldRight;
    private long nextLeft, nextRight;

    public AutoClickerModule() {
        super("autoclicker", "AutoClicker", "Hold a mouse button to click at your chosen CPS.", "mouseclick", Category.FACTIONS, false);
    }

    @Override
    public Setting[] settings() {
        return SETTINGS;
    }

    @Override
    public Slider[] sliders() {
        return SLIDERS;
    }

    @Override
    public void onFrame() {
        if (mc.currentScreen != null || mc.thePlayer == null || !mc.inGameHasFocus || Umbra.modules().freeCam.active()) {
            heldLeft = heldRight = false;
            return;
        }
        long now = System.nanoTime();

        if (LEFT.value && Mouse.isButtonDown(0)) {
            if (!heldLeft) {
                heldLeft = true; // the press itself already clicked once
                nextLeft = now + interval(LEFT_CPS);
            } else if (now >= nextLeft) {
                if (canAttack()) {
                    noMissDelay(); // clicar no ar nao pode travar o proximo hit
                    click(mc.gameSettings.keyBindAttack, 0);
                }
                nextLeft = advance(nextLeft, now, LEFT_CPS);
            }
        } else {
            heldLeft = false;
        }

        if (RIGHT.value && Mouse.isButtonDown(1)) {
            if (!heldRight) {
                heldRight = true;
                nextRight = now + interval(RIGHT_CPS);
            } else if (now >= nextRight) {
                click(mc.gameSettings.keyBindUseItem, 1);
                nextRight = advance(nextRight, now, RIGHT_CPS);
            }
        } else {
            heldRight = false;
        }
    }

    // No 1.8, clicar no ar trava os ataques por 10 ticks (leftClickCounter). Zera antes de cada clique
    // para o proximo hit sair na hora quando a mira passar num jogador.
    private static java.lang.reflect.Field missDelay;
    private static boolean missDelayLooked;

    private void noMissDelay() {
        if (!missDelayLooked) {
            missDelayLooked = true;
            for (String name : new String[]{"leftClickCounter", "field_71429_W"}) {
                try {
                    java.lang.reflect.Field f = net.minecraft.client.Minecraft.class.getDeclaredField(name);
                    f.setAccessible(true);
                    missDelay = f;
                    break;
                } catch (Throwable ignored) {
                }
            }
        }
        if (missDelay == null) return;
        try {
            missDelay.setInt(mc, 0);
        } catch (Throwable ignored) {
        }
    }

    private boolean canAttack() {
        MovingObjectPosition hit = mc.objectMouseOver;
        if (hit == null) return true;
        if (BLOCKS.value && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) return false;
        return !(FRIENDS.value && hit.entityHit instanceof EntityPlayer && Umbra.friends().isFriend(hit.entityHit.getName()));
    }

    private static void click(KeyBinding key, int button) {
        KeyBinding.onTick(key.getKeyCode());
        CpsTracker.click(button);
    }

    private long interval(Slider cps) {
        double base = 1_000_000_000.0 / cps.value;
        if (RANDOM.value) base *= 0.8 + random.nextDouble() * 0.4;
        return (long) base;
    }

    private long advance(long next, long now, Slider cps) {
        next += interval(cps);
        return now - next > 250_000_000L ? now + interval(cps) : next;
    }
}
