package com.drehverschluss.runelessrpg.compat.curios;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

/**
 * Gate to Curios API (or Accessories through its Curios compatibility layer). This class has no Curios reference;
 * {@link CuriosIntegration} and {@link JewelryCurioItem} are only touched after {@link #isLoaded()}, so RunelessRPG loads
 * without Curios (the rings and amulets then do not exist).
 */
public final class CuriosCompat {
    private CuriosCompat() {}

    public static boolean isLoaded() {
        return ModList.get().isLoaded("curios");
    }

    /** Registers the rings and amulets. Only call when {@link #isLoaded()}. */
    public static void register(IEventBus modBus) {
        CuriosIntegration.register(modBus);
    }

    /** True if the entity wears the item in a working slot (not a cosmetic one). Client and server. */
    public static boolean isWorn(LivingEntity entity, Item item) {
        return isLoaded() && CuriosIntegration.isWorn(entity, item);
    }
}
