package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.texturas.UmbraTexturas;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockModelShapes;
import net.minecraft.client.resources.model.IBakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Aba Textures (Bedrock/Endstone): o modelo do bloco com a variante vem do cache.
 * Os chunks so sao reconstruidos uma vez, quando voce equipa ou remove (ver UmbraTexturas.reconstruirChunks).
 */
@Mixin(BlockModelShapes.class)
public abstract class MixinBlockModelShapes {

    @Inject(method = "getModelForState", at = @At("RETURN"), cancellable = true)
    private void umbra$textura(IBlockState state, CallbackInfoReturnable<IBakedModel> cir) {
        IBakedModel m = UmbraTexturas.trocarBloco(state, cir.getReturnValue());
        if (m != null) cir.setReturnValue(m);
    }
}
