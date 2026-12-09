package com.github.gabrielnxt99pixel.umbra.mixin;

import net.minecraft.client.renderer.entity.layers.LayerCape;
import org.spongepowered.asm.mixin.Mixin;

/** (desativado) a capa e desenhada normalmente; as asas se posicionam atras dela (ver LayerUmbraCosmetics.asas) */
@Mixin(LayerCape.class)
public abstract class MixinLayerCape {
}
