package com.github.gabrielnxt99pixel.umbra.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * AutoClicker (para farm):
 * 1) Clica em mobs e em NPCs (villagers/mobs de plugin que aparecem como "player", tipo Citizens).
 *    So nao clica em jogadores de verdade.
 * 2) Conserto das "travadas": no 1.8.9, clicar no ar trava o ataque por meio segundo.
 *    Agora ele so clica quando esta mirando em algo.
 */
@Mixin(targets = "com.umbra.module.impl.AutoClickerModule", remap = false)
public abstract class MixinAutoClicker {

    @Inject(method = "canAttack", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void umbra$alvo(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getMinecraft();
        MovingObjectPosition alvo = mc.objectMouseOver;
        if (alvo == null || alvo.typeOfHit == MovingObjectPosition.MovingObjectType.MISS) {
            cir.setReturnValue(false);
            return;
        }
        if (alvo.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && umbra$jogadorDeVerdade(mc, alvo.entityHit)) {
            cir.setReturnValue(false);
        }
    }

    /**
     * NPC de plugin tem corpo de "player", mas nao e jogador: nao aparece no TAB
     * e o UUID dele e de outro tipo (versao 2). Jogador de verdade aparece no TAB.
     */
    private static boolean umbra$jogadorDeVerdade(Minecraft mc, Entity e) {
        if (!(e instanceof EntityPlayer) || e == mc.thePlayer) return false;
        UUID id = ((EntityPlayer) e).getUniqueID();
        if (id == null || id.version() == 2) return false;
        NetHandlerPlayClient net = mc.getNetHandler();
        return net == null || net.getPlayerInfo(id) != null;
    }
}
