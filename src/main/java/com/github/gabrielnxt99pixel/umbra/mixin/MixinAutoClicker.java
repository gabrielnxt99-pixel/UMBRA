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

import com.github.gabrielnxt99pixel.umbra.online.UmbraOnline;

import java.util.UUID;

/**
 * AutoClicker (segurando o botao, no CPS escolhido):
 * 1) Mirando no ar: so balanca o braco (todo mundo ve voce batendo). Um clique de verdade no ar, no 1.8.9,
 *    trava o ataque por meio segundo (leftClickCounter = 10) e o proximo hit em quem entra na mira se perde.
 *    Balancando o braco nao trava: quando alguem entra na mira, o clique ja vale.
 * 2) Mirando em mob, NPC ou jogador: clica normal. So nao bate em amigo seu que esta com o UMBRA aberto
 *    (o "Don't hit friends" do proprio AutoClicker continua valendo para todos os amigos).
 */
@Mixin(targets = "com.umbra.module.impl.AutoClickerModule", remap = false)
public abstract class MixinAutoClicker {

    @Inject(method = "canAttack", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void umbra$alvo(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getMinecraft();
        MovingObjectPosition alvo = mc.objectMouseOver;
        if (alvo == null || alvo.typeOfHit == MovingObjectPosition.MovingObjectType.MISS) {
            if (mc.thePlayer != null) {
                mc.thePlayer.swingItem();
                try { com.umbra.util.CpsTracker.click(0); } catch (Throwable ignored) { }
            }
            cir.setReturnValue(false);
            return;
        }
        if (alvo.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && umbra$jogadorDeVerdade(mc, alvo.entityHit)) {
            String nome = alvo.entityHit.getName();
            if (UmbraOnline.temUmbra(nome) && umbra$amigo(nome)) cir.setReturnValue(false);
        }
    }

    private static boolean umbra$amigo(String nome) {
        try {
            return com.umbra.Umbra.friends().isFriend(nome);
        } catch (Throwable t) {
            return false;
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
