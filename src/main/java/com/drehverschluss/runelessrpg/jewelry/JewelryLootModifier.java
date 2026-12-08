package com.drehverschluss.runelessrpg.jewelry;

import com.drehverschluss.runelessrpg.RunelessRPG;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Map;

/**
 * Global loot modifier {@code runelessrpg:jewelry} (loaded only with Curios API): RunelessRPG's own way to hand out the
 * rings and amulets, with the loot tables and chances of the {@code [loot]} section. By default only without Jewelry
 * (RPG Series), so nothing drops twice.
 */
public final class JewelryLootModifier extends LootModifier {
    public static final MapCodec<JewelryLootModifier> CODEC = RecordCodecBuilder.mapCodec(
            instance -> codecStart(instance).apply(instance, JewelryLootModifier::new));

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, RunelessRPG.MODID);
    private static final TagKey<Item> UNIQUES = tag("jewelry/uniques");
    private static final TagKey<Item> SET_PIECES = tag("jewelry/set_pieces");

    private record Chances(Map<ResourceLocation, Double> uniques, Map<ResourceLocation, Double> setPieces) {}

    private static volatile Chances cache;

    static {
        SERIALIZERS.register("jewelry", () -> CODEC);
    }

    public JewelryLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    private static TagKey<Item> tag(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(RunelessRPG.MODID, path));
    }

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    static void clearCache() {
        cache = null;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        JewelryConfig.LootMode mode = JewelryConfig.LOOT_MODE.get();
        if (mode == JewelryConfig.LootMode.OFF || mode == JewelryConfig.LootMode.AUTO && Jewelry.usesRpgSeriesLoot()) {
            return generatedLoot;
        }
        Chances chances = cache;
        if (chances == null) {
            chances = new Chances(JewelryConfig.lootChances(JewelryConfig.LOOT_UNIQUES), JewelryConfig.lootChances(JewelryConfig.LOOT_SET_PIECES));
            cache = chances;
        }
        roll(generatedLoot, context, chances.uniques(), UNIQUES);
        roll(generatedLoot, context, chances.setPieces(), SET_PIECES);
        return generatedLoot;
    }

    private static void roll(ObjectArrayList<ItemStack> loot, LootContext context, Map<ResourceLocation, Double> chances, TagKey<Item> items) {
        Double chance = chances.get(context.getQueriedLootTableId());
        if (chance != null && context.getRandom().nextDouble() * 100.0 < chance) {
            BuiltInRegistries.ITEM.getRandomElementOf(items, context.getRandom()).ifPresent(item -> loot.add(new ItemStack(item)));
        }
    }
}
