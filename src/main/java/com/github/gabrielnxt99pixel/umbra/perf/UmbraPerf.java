package com.github.gabrielnxt99pixel.umbra.perf;

import com.umbra.module.Setting;
import com.umbra.module.Slider;
import com.umbra.perf.FpsBoost;

/**
 * Opcoes extras que aparecem na aba FPS Boost do UMBRA (grupo "UMBRA Extras").
 * Sao salvas junto com as outras opcoes do FPS Boost.
 */
public final class UmbraPerf {

    // Desempenho
    public static final Setting SPAWNER_MOBS = new Setting("umbraSpawnerMobs", "Hide spawner mobs", false);
    public static final Setting TILE_DISTANCE = new Setting("umbraTileDistance", "Limit chests & signs distance", false);
    public static final Slider TILE_RANGE = new Slider("umbraTileRange", "Distance (blocks)", 8f, 64f, 4f, 32f);

    // Cosmeticos (vale para capas e para os cosmeticos que vierem no futuro)
    public static final Setting HIDE_OTHERS = new Setting("umbraHideOthersCosmetics", "Hide other players' cosmetics", false);
    public static final Setting FRIENDS_ONLY = new Setting("umbraFriendsCosmetics", "Friends' cosmetics only", false);

    private UmbraPerf() {}

    /** Opcoes de desempenho so valem com o FPS Boost ligado (igual as outras da aba). */
    public static boolean on(Setting s) {
        try {
            return FpsBoost.ENABLED.value && s.value;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Deve mostrar os cosmeticos desse jogador? (voce mesmo sempre aparece) */
    public static boolean mostrarCosmeticosDe(String nome) {
        if (HIDE_OTHERS.value) return false;
        if (FRIENDS_ONLY.value) {
            try {
                return com.umbra.Umbra.friends().isFriend(nome);
            } catch (Throwable t) {
                return false;
            }
        }
        return true;
    }
}
