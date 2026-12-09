package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.perf.UmbraPerf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** "Limit chests & signs distance": baus, placas, cabecas e banners longe nao sao desenhados. */
@Mixin(TileEntityRendererDispatcher.class)
public abstract class MixinTileEntityDispatcher {

    @Inject(method = "renderTileEntity", at = @At("HEAD"), cancellable = true, require = 0)
    private void umbra$distancia(TileEntity te, float partialTicks, int destroyStage, CallbackInfo ci) {
        if (te instanceof TileEntityBeacon || !UmbraPerf.on(UmbraPerf.TILE_DISTANCE)) return;
        Entity olho = Minecraft.getMinecraft().getRenderViewEntity();
        if (olho == null) return;
        double max = UmbraPerf.TILE_RANGE.value;
        if (te.getDistanceSq(olho.posX, olho.posY, olho.posZ) > max * max) ci.cancel();
    }
}
