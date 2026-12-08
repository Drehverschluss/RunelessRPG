package com.drehverschluss.runelessrpg.jewelry;

import com.drehverschluss.runelessrpg.RunelessRPG;
import com.drehverschluss.runelessrpg.attribute.RunelessAttributes;
import com.drehverschluss.runelessrpg.cost.ManaCosts;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Set bonus Ascendant: every cast that costs mana adds a charge, every charge gives overcharge, all charges are lost a
 * few seconds after the last cast. The charges are the level of the effect {@code runelessrpg:ascendance} (registered only
 * with Curios API), which carries the overcharge modifier; costs, damage, healing and snapshots follow from the attribute.
 * <p>
 * A cast is paid with the charges it started with; its own charge comes afterwards.
 */
public final class Ascendance {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, RunelessRPG.MODID);
    public static final DeferredHolder<MobEffect, MobEffect> EFFECT = EFFECTS.register("ascendance",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, JewelrySet.ASCENDANT.color()) {}.addAttributeModifier(RunelessAttributes.OVERCHARGE,
                    ResourceLocation.fromNamespaceAndPath(RunelessRPG.MODID, "effect.ascendance"), AttributeModifier.Operation.ADD_VALUE,
                    amplifier -> (amplifier + 1) * JewelryConfig.get(JewelryConfig.OVERCHARGE_PER_CHARGE, isClientThread()) / 100.0));

    /** Iron's Spells pays a continuous spell every 10 ticks, always the same price. */
    private static final int EXTERNAL_CHANNEL_INTERVAL = 10;
    private static final double SAME_PRICE = 1.0E-4;

    /** Last payment for another mod's spell: server tick, amount, amount without the overcharge factor. */
    private record Payment(int tick, double amount, double withoutOvercharge) {}

    private static final Map<UUID, Payment> LAST_EXTERNAL = new HashMap<>();

    private Ascendance() {}

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    private static boolean isClientThread() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server == null || !server.isSameThread();
    }

    private static boolean isActive(ServerPlayer player) {
        return Jewelry.activeSet(player) == JewelrySet.ASCENDANT;
    }

    /** A cast that costs mana was paid, or the first tick of a channeled spell is being performed. */
    public static void onCast(ServerPlayer player) {
        if (isActive(player)) {
            MobEffectInstance current = player.getEffect(EFFECT);
            int charges = current == null ? 0 : current.getAmplifier() + 1;
            set(player, Math.min(charges + 1, JewelryConfig.maxCharges(false)));
        }
    }

    /** A further tick of a channeled spell: no new charge, but the time starts again. */
    public static void onChannelTick(ServerPlayer player) {
        if (isActive(player)) {
            MobEffectInstance current = player.getEffect(EFFECT);
            if (current != null) {
                set(player, current.getAmplifier() + 1);
            }
        }
    }

    /**
     * Another mod's spell was paid through the API. Payments exactly {@value #EXTERNAL_CHANNEL_INTERVAL} ticks apart with
     * the same price are the ticks of one continuous spell; the charge of its first tick only changes the overcharge part.
     */
    public static void onExternalCast(ServerPlayer player, double amount) {
        if (!isActive(player)) {
            return;
        }
        // the charge of this cast is not there yet, so this is the factor the price was calculated with
        double factor = Math.max(1.0E-6, ManaCosts.overchargeCostFactor(player));
        Payment payment = new Payment(player.server.getTickCount(), amount, amount / factor);
        Payment last = LAST_EXTERNAL.put(player.getUUID(), payment);
        if (last != null && payment.tick() - last.tick() == EXTERNAL_CHANNEL_INTERVAL
                && (same(payment.amount(), last.amount()) || same(payment.withoutOvercharge(), last.withoutOvercharge()))) {
            onChannelTick(player);
        } else {
            onCast(player);
        }
    }

    private static boolean same(double a, double b) {
        return Math.abs(a - b) <= SAME_PRICE * Math.max(a, b);
    }

    private static void set(ServerPlayer player, int charges) {
        int ticks = Math.max(1, (int) Math.round(JewelryConfig.get(JewelryConfig.CHARGE_SECONDS, false) * 20.0));
        player.addEffect(new MobEffectInstance(EFFECT, ticks, charges - 1, false, false, true));
    }

    static void clear(ServerPlayer player) {
        if (player.hasEffect(EFFECT)) {
            player.removeEffect(EFFECT);
        }
    }

    static void forget(UUID player) {
        LAST_EXTERNAL.remove(player);
    }
}
