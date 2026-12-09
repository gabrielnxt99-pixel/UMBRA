package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.perf.UmbraPerf;
import net.minecraft.client.renderer.tileentity.TileEntityMobSpawnerRenderer;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** "Hide spawner mobs": nao desenha o mob girando dentro do spawner. */
@Mixin(TileEntityMobSpawnerRenderer.class)
public abstract class MixinSpawnerRenderer {

    @Inject(method = "renderMob", at = @At("HEAD"), cancellable = true, require = 0)
    private static void umbra$semMob(MobSpawnerBaseLogic logic, double x, double y, double z, float partialTicks, CallbackInfo ci) {
        if (UmbraPerf.on(UmbraPerf.SPAWNER_MOBS)) ci.cancel();
    }
}
