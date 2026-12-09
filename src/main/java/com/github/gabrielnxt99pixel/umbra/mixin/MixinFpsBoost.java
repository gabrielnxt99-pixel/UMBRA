package com.github.gabrielnxt99pixel.umbra.mixin;

import com.github.gabrielnxt99pixel.umbra.perf.UmbraPerf;
import com.umbra.module.Setting;
import com.umbra.module.Slider;
import com.umbra.perf.FpsBoost;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Constructor;
import java.util.Arrays;

/** Adiciona o grupo "UMBRA Extras" na aba FPS Boost (e faz as opcoes serem salvas). */
@Mixin(value = FpsBoost.class, remap = false)
public abstract class MixinFpsBoost {

    @Shadow @Final @Mutable public static FpsBoost.Group[] GROUPS;
    @Shadow @Final @Mutable private static Setting[] SETTINGS;
    @Shadow @Final @Mutable private static Slider[] SLIDERS;

    @Inject(method = "<clinit>", at = @At("RETURN"), require = 0)
    private static void umbra$extras(CallbackInfo ci) {
        try {
            Constructor<FpsBoost.Option> op = FpsBoost.Option.class
                    .getDeclaredConstructor(Setting.class, String.class, Slider.class);
            op.setAccessible(true);
            Constructor<FpsBoost.Group> gr = FpsBoost.Group.class
                    .getDeclaredConstructor(String.class, String.class, FpsBoost.Option[].class);
            gr.setAccessible(true);

            FpsBoost.Group extras = gr.newInstance("UMBRA Extras", "globe", new FpsBoost.Option[]{
                    op.newInstance(UmbraPerf.SPAWNER_MOBS, "The spinning mob inside spawners is not drawn.", null),
                    op.newInstance(UmbraPerf.TILE_DISTANCE, "Far chests, signs, skulls and banners are not drawn.", UmbraPerf.TILE_RANGE),
                    op.newInstance(UmbraPerf.HIDE_OTHERS, "Only your cosmetics show. Also applies to future cosmetics.", null),
                    op.newInstance(UmbraPerf.FRIENDS_ONLY, "Only you and your friends show cosmetics.", null)
            });

            FpsBoost.Group[] g = Arrays.copyOf(GROUPS, GROUPS.length + 1);
            g[GROUPS.length] = extras;
            GROUPS = g;

            Setting[] s = Arrays.copyOf(SETTINGS, SETTINGS.length + 4);
            s[SETTINGS.length] = UmbraPerf.SPAWNER_MOBS;
            s[SETTINGS.length + 1] = UmbraPerf.TILE_DISTANCE;
            s[SETTINGS.length + 2] = UmbraPerf.HIDE_OTHERS;
            s[SETTINGS.length + 3] = UmbraPerf.FRIENDS_ONLY;
            SETTINGS = s;

            Slider[] sl = Arrays.copyOf(SLIDERS, SLIDERS.length + 1);
            sl[SLIDERS.length] = UmbraPerf.TILE_RANGE;
            SLIDERS = sl;
        } catch (Throwable t) {
            System.out.println("[UMBRA] Nao foi possivel adicionar UMBRA Extras ao FPS Boost: " + t);
        }
    }
}
