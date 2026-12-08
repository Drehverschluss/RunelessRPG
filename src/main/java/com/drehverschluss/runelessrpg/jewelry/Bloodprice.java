package com.drehverschluss.runelessrpg.jewelry;

import com.drehverschluss.runelessrpg.network.BloodpricePayload;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Set bonus Bloodprice: the part of a cost that the mana does not cover is paid with health, down to a share of max
 * health. Debt (Borrowed Power, debt modes) only takes what is left after that. An existing debt is not paid back.
 * <p>
 * The health is taken directly, not as damage: damage would give the player invulnerability ticks, could be changed or
 * cancelled by other mods (a free cast, or a deadly one) and would set off "when hurt" effects with every channel tick.
 */
public final class Bloodprice {
    private static final double EPSILON = 1.0E-9;
    /** Health is a float: a health bar that covers the cost up to this much mana pays all of it. */
    private static final double ROUNDING = 1.0E-3;
    private static final int FEEDBACK_INTERVAL = 10;
    /** Payments closer together than this (channel ticks) do not tilt the camera again. */
    private static final int QUICK_SUCCESSION = 20;
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.45F, 0.0F, 0.04F), 1.0F);

    private static final Map<UUID, Integer> LAST_FEEDBACK = new HashMap<>();
    private static final Map<UUID, Integer> LAST_PAYMENT = new HashMap<>();

    private Bloodprice() {}

    /**
     * How much of a cost health would pay right now, in mana (same on client and server).
     *
     * @param mana   the player's mana (may be negative)
     * @param amount the cost
     */
    public static double coverable(Player player, double mana, double amount) {
        if (Jewelry.activeSet(player) != JewelrySet.BLOODPRICE || player.getAbilities().invulnerable) {
            return 0.0;
        }
        double missing = amount - Math.max(0.0, mana);
        if (missing <= EPSILON) {
            return 0.0;
        }
        boolean clientSide = player.level().isClientSide();
        double health = Math.max(0.0, player.getHealth() - limit(player, clientSide));
        double covered = health * JewelryConfig.get(JewelryConfig.MANA_PER_HEALTH, clientSide);
        return health > 0.0 && covered + ROUNDING >= missing ? missing : covered;
    }

    /** Health the player always keeps. */
    private static double limit(Player player, boolean clientSide) {
        return Math.max(1.0, player.getMaxHealth() * JewelryConfig.get(JewelryConfig.MIN_HEALTH_PERCENT, clientSide) / 100.0);
    }

    /** Takes the health for the missing part of a cost. Returns what is left for mana (and debt). */
    public static double pay(ServerPlayer player, double mana, double amount) {
        double covered = coverable(player, mana, amount);
        if (covered <= 0.0) {
            return amount;
        }
        double health = player.getHealth() - covered / JewelryConfig.get(JewelryConfig.MANA_PER_HEALTH, false);
        player.setHealth((float) Math.max(limit(player, false), health));
        if (within(LAST_PAYMENT.put(player.getUUID(), player.server.getTickCount()), player, QUICK_SUCCESSION)) {
            PacketDistributor.sendToPlayer(player, new BloodpricePayload(player.getHealth()));
        }
        feedback(player);
        return amount - covered;
    }

    /** A quiet heartbeat and a few dark red particles, at most every {@value #FEEDBACK_INTERVAL} ticks. */
    private static void feedback(ServerPlayer player) {
        if (within(LAST_FEEDBACK.get(player.getUUID()), player, FEEDBACK_INTERVAL)) {
            return;
        }
        LAST_FEEDBACK.put(player.getUUID(), player.server.getTickCount());
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.6F, 1.3F);
        player.serverLevel().sendParticles(BLOOD, player.getX(), player.getY(0.3), player.getZ(), 6, 0.3, 0.2, 0.3, 0.0);
    }

    private static boolean within(@Nullable Integer tick, ServerPlayer player, int ticks) {
        return tick != null && player.server.getTickCount() - tick < ticks;
    }

    static void forget(UUID player) {
        LAST_FEEDBACK.remove(player);
        LAST_PAYMENT.remove(player);
    }
}
