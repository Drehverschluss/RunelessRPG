package com.drehverschluss.runelessrpg.jewelry;

import com.drehverschluss.runelessrpg.RunelessRPG;
import com.drehverschluss.runelessrpg.compat.curios.CuriosCompat;
import com.drehverschluss.runelessrpg.network.JewelrySetPayload;
import com.drehverschluss.runelessrpg.network.JewelryValuesPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Rings, amulets and their sets: registration (only with Curios API) and the active set bonus of every player.
 * <p>
 * Only one set bonus is active at a time. A complete set stays active until it is no longer complete, so with several
 * necklace slots the set that was complete first counts. The active set is saved in the player's persisted data (kept on
 * logout and death, then checked against what is worn).
 */
public final class Jewelry {
    private static final String SAVED_SET = "runelessrpg_active_set";
    /** Sets are checked after every change of a slot; an active set also every second (slots removed by a pack or mod). */
    private static final int RECHECK_TICKS = 20;

    private static final class State {
        @Nullable
        private JewelrySet active;
        private boolean dirty = true;
        /** The client knows {@link #active}. */
        private boolean synced;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    /** Active set of the local player, sent by the server. */
    @Nullable
    private static volatile JewelrySet clientActive;

    private Jewelry() {}

    /** True if the rings and amulets exist. */
    public static boolean isEnabled() {
        return CuriosCompat.isLoaded();
    }

    /** True if the items are in the RPG Series loot tags: the other accessories in them come from Jewelry. */
    static boolean usesRpgSeriesLoot() {
        return ModList.get().isLoaded("jewelry");
    }

    /** Only call with {@link #isEnabled()}: without Curios API nothing of this is registered. */
    public static void register(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, JewelryConfig.SPEC, JewelryConfig.FILE);
        CuriosCompat.register(modBus);
        Ascendance.register(modBus);
        modBus.addListener(Jewelry::onConfigLoading);
        modBus.addListener(Jewelry::onConfigReloading);
        modBus.addListener(Jewelry::onAddPackFinders);
        modBus.addListener(Jewelry::onCreativeTab);
        NeoForge.EVENT_BUS.addListener(Jewelry::onLogin);
        NeoForge.EVENT_BUS.addListener(Jewelry::onLogout);
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerRespawnEvent.class, event -> markDirty(event.getEntity()));
        NeoForge.EVENT_BUS.addListener(Jewelry::onPlayerTick);
    }

    // ------------------------------------------------------------------ active set

    /** The active set bonus; on the client only known for the local player. */
    @Nullable
    public static JewelrySet activeSet(Player player) {
        if (player instanceof ServerPlayer) {
            State state = STATES.get(player.getUUID());
            return state == null ? null : state.active;
        }
        return player.isLocalPlayer() ? clientActive : null;
    }

    /** Something in the player's slots changed: check the sets at the end of the player's tick. */
    public static void markDirty(Player player) {
        if (player instanceof ServerPlayer) {
            STATES.computeIfAbsent(player.getUUID(), id -> new State()).dirty = true;
        }
    }

    private static boolean isComplete(ServerPlayer player, JewelrySet set) {
        return set.enabled() && set.pieces().stream().allMatch(piece -> CuriosCompat.isWorn(player, piece.item()));
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        State state = STATES.computeIfAbsent(player.getUUID(), id -> new State());
        if (state.dirty || state.active != null && player.tickCount % RECHECK_TICKS == 0) {
            state.dirty = false;
            update(player, state);
        }
        if (state.active != JewelrySet.ASCENDANT) {
            Ascendance.clear(player);
        }
    }

    private static void update(ServerPlayer player, State state) {
        JewelrySet next = state.active;
        if (next == null || !isComplete(player, next)) {
            next = null;
            for (JewelrySet set : JewelrySet.values()) {
                if (isComplete(player, set)) {
                    next = set;
                    break;
                }
            }
        }
        if (next == state.active && state.synced) {
            return;
        }
        state.active = next;
        state.synced = true;
        save(player, next);
        PacketDistributor.sendToPlayer(player, JewelrySetPayload.of(next));
    }

    private static void save(ServerPlayer player, @Nullable JewelrySet set) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (set != null) {
            persisted.putString(SAVED_SET, set.id());
            player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        } else {
            persisted.remove(SAVED_SET);
        }
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            State state = new State();
            state.active = JewelrySet.byId(player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getString(SAVED_SET));
            STATES.put(player.getUUID(), state);
            Ascendance.clear(player);
            PacketDistributor.sendToPlayer(player, JewelryValuesPayload.server());
        }
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        STATES.remove(id);
        Ascendance.forget(id);
        Bloodprice.forget(id);
    }

    // ------------------------------------------------------------------ client copy

    public static void setClientActive(JewelrySetPayload payload) {
        clientActive = JewelrySet.byId(payload.set());
    }

    public static void setClientValues(JewelryValuesPayload payload) {
        JewelryConfig.setClient(payload.values(), payload.maxCharges());
    }

    /** Back to the defaults when leaving a server. */
    public static void resetClient() {
        clientActive = null;
        JewelryConfig.resetClient();
    }

    // ------------------------------------------------------------------ config, creative tab, loot tags

    private static void onConfigLoading(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == JewelryConfig.SPEC) {
            JewelryLootModifier.clearCache();
        }
    }

    // The config watcher fires on its own thread; apply on the server thread.
    private static void onConfigReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != JewelryConfig.SPEC) {
            return;
        }
        JewelryLootModifier.clearCache();
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            server.execute(() -> {
                PacketDistributor.sendToAllPlayers(JewelryValuesPayload.server());
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    refreshWornValues(player);
                    markDirty(player);
                }
            });
        }
    }

    /** Puts the current config values into the modifiers of worn pieces (the slot mods only set them when an item changes). */
    private static void refreshWornValues(ServerPlayer player) {
        for (JewelryPiece piece : JewelryPiece.ALL) {
            for (JewelryPiece.Value value : piece.values()) {
                AttributeInstance instance = value.attribute().map(player::getAttribute).orElse(null);
                if (instance == null) {
                    continue;
                }
                String key = piece.modifierKey(value);
                double amount = value.amount(false);
                for (AttributeModifier modifier : List.copyOf(instance.getModifiers())) {
                    if (modifier.id().getPath().contains(key) && modifier.amount() != amount) {
                        instance.removeModifier(modifier.id());
                        if (amount != 0.0) {
                            instance.addTransientModifier(new AttributeModifier(modifier.id(), amount, modifier.operation()));
                        }
                    }
                }
            }
        }
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void onCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            JewelryPiece.ALL.forEach(piece -> event.accept(piece.item()));
        }
    }

    /**
     * The RPG Series loot tags as a built-in data pack that only exists with Jewelry. Tag files have no load conditions,
     * and Spell Engine hands out these tags even without any RPG Series mod: alone in them, our items would be in every
     * chest. At the bottom, so that every other data pack can still remove the entries.
     */
    private static void onAddPackFinders(AddPackFindersEvent event) {
        if (usesRpgSeriesLoot()) {
            event.addPackFinders(ResourceLocation.fromNamespaceAndPath(RunelessRPG.MODID, "datapacks/jewelry_loot"), PackType.SERVER_DATA,
                    Component.literal("RunelessRPG jewelry in RPG Series loot"), PackSource.BUILT_IN, true, Pack.Position.BOTTOM);
        }
    }
}
