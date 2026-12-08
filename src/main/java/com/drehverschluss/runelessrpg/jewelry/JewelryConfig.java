package com.drehverschluss.runelessrpg.jewelry;

import com.drehverschluss.runelessrpg.RunelessRPG;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Values of the rings, amulets and set bonuses ({@code config/runelessrpg-jewelry-server.toml}). A file of its own that
 * is only registered with Curios API, so without Curios the other config files are exactly the same as before.
 */
public final class JewelryConfig {
    public static final String FILE = "runelessrpg-jewelry-server.toml";
    public static final ModConfigSpec SPEC;

    /** All numbers the client needs (tooltips, cost check), in the order of {@code JewelryValuesPayload}. */
    private static final List<ModConfigSpec.DoubleValue> SYNCED = new ArrayList<>();

    public static final ModConfigSpec.DoubleValue WELLSPRING_MAX_MANA_PERCENT;
    public static final ModConfigSpec.DoubleValue WELLSPRING_MAX_MANA;
    public static final ModConfigSpec.DoubleValue WELLSPRING_MANA_REGEN;
    public static final ModConfigSpec.DoubleValue TRANQUIL_MAX_MANA;
    public static final ModConfigSpec.DoubleValue TRANQUIL_MANA_REGEN_PERCENT;
    public static final ModConfigSpec.DoubleValue TRANQUIL_MANA_COST_REDUCTION;
    public static final ModConfigSpec.DoubleValue HUNGERING_MANA_LEECH;
    public static final ModConfigSpec.DoubleValue HUNGERING_ATTACK_SPEED;
    public static final ModConfigSpec.DoubleValue HUNGERING_MAX_MANA;
    public static final ModConfigSpec.DoubleValue ECHO_SPELL_MANA_LEECH;
    public static final ModConfigSpec.DoubleValue ECHO_SPELL_POWER;
    public static final ModConfigSpec.DoubleValue ECHO_SPELL_CRIT_CHANCE;
    public static final ModConfigSpec.DoubleValue SIGNET_OVERCHARGE;
    public static final ModConfigSpec.DoubleValue SIGNET_SPELL_HASTE;
    public static final ModConfigSpec.DoubleValue ASCENDANT_AMULET_MAX_MANA;
    public static final ModConfigSpec.DoubleValue ASCENDANT_AMULET_SPELL_CRIT_DAMAGE;
    public static final ModConfigSpec.DoubleValue BLOODPRICE_RING_ATTACK_DAMAGE;
    public static final ModConfigSpec.DoubleValue BLOODPRICE_RING_MANA_LEECH;
    public static final ModConfigSpec.DoubleValue TALISMAN_MAX_HEALTH;
    public static final ModConfigSpec.DoubleValue TALISMAN_MAX_MANA;

    public static final ModConfigSpec.BooleanValue ASCENDANT_ENABLED;
    public static final ModConfigSpec.IntValue MAX_CHARGES;
    public static final ModConfigSpec.DoubleValue OVERCHARGE_PER_CHARGE;
    public static final ModConfigSpec.DoubleValue CHARGE_SECONDS;
    public static final ModConfigSpec.BooleanValue BLOODPRICE_ENABLED;
    public static final ModConfigSpec.DoubleValue MANA_PER_HEALTH;
    public static final ModConfigSpec.DoubleValue MIN_HEALTH_PERCENT;

    public static final ModConfigSpec.EnumValue<LootMode> LOOT_MODE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LOOT_UNIQUES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LOOT_SET_PIECES;

    /** When RunelessRPG adds the jewelry to loot tables itself. */
    public enum LootMode {
        /** Only without Jewelry (RPG Series); with it the items are in the RPG Series loot tags. */
        AUTO,
        /** Always, in addition to the loot tags. */
        ALWAYS,
        /** Never. */
        OFF
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Rings and amulets (only with Curios API). The values count in a ring or necklace slot, never in the hand.",
                "0 = the item does not have this value. Changes also apply to worn items; a value raised from 0 counts after",
                "putting the item on again").push("wellspring_band");
        WELLSPRING_MAX_MANA_PERCENT = synced(builder
                .comment("Max mana in percent of the base value plus all flat bonuses. Several percent bonuses add up")
                .defineInRange("maxManaPercent", 20.0, 0.0, 1000.0));
        WELLSPRING_MAX_MANA = maxMana(builder, 8.0);
        WELLSPRING_MANA_REGEN = synced(builder.comment("Mana per second").defineInRange("manaRegen", 0.2, 0.0, 1000.0));
        builder.pop();

        builder.push("tranquil_pendant");
        TRANQUIL_MAX_MANA = maxMana(builder, 12.0);
        TRANQUIL_MANA_REGEN_PERCENT = synced(builder
                .comment("Mana regeneration in percent of the base value plus all flat bonuses")
                .defineInRange("manaRegenPercent", 10.0, 0.0, 1000.0));
        TRANQUIL_MANA_COST_REDUCTION = synced(builder
                .comment("Lowers runelessrpg:mana_cost by this many points. The floor minManaCostPercent still applies")
                .defineInRange("manaCostReductionPercent", 6.0, 0.0, 100.0));
        builder.pop();

        builder.push("hungering_band");
        HUNGERING_MANA_LEECH = manaLeech(builder, 2.0);
        HUNGERING_ATTACK_SPEED = synced(builder
                .comment("Melee attack speed; with Ranged Weapon API the same value also as ranged haste")
                .defineInRange("attackSpeedPercent", 5.0, 0.0, 1000.0));
        HUNGERING_MAX_MANA = maxMana(builder, 8.0);
        builder.pop();

        builder.push("arcane_echo");
        ECHO_SPELL_MANA_LEECH = synced(builder
                .comment("Spell mana leech: this percentage of the damage of direct spell hits comes back as mana")
                .defineInRange("spellManaLeechPercent", 1.5, 0.0, 100.0));
        ECHO_SPELL_POWER = synced(builder
                .comment("Spell power of all schools (spell_power:generic)")
                .defineInRange("spellPowerPercent", 8.0, 0.0, 1000.0));
        ECHO_SPELL_CRIT_CHANCE = synced(builder
                .comment("Spell critical chance")
                .defineInRange("spellCritChancePercent", 3.0, 0.0, 100.0));
        builder.pop();

        builder.push("ascendant_signet");
        SIGNET_OVERCHARGE = synced(builder
                .comment("Overcharge: spells cost this much more, the damage bonus is this value x overchargeDamageFactor")
                .defineInRange("overchargePercent", 10.0, 0.0, 1000.0));
        SIGNET_SPELL_HASTE = synced(builder.comment("Spell haste").defineInRange("spellHastePercent", 4.0, 0.0, 1000.0));
        builder.pop();

        builder.push("ascendant_amulet");
        ASCENDANT_AMULET_MAX_MANA = maxMana(builder, 15.0);
        ASCENDANT_AMULET_SPELL_CRIT_DAMAGE = synced(builder
                .comment("Spell critical damage")
                .defineInRange("spellCritDamagePercent", 10.0, 0.0, 1000.0));
        builder.pop();

        builder.push("bloodprice_ring");
        BLOODPRICE_RING_ATTACK_DAMAGE = synced(builder
                .comment("Melee attack damage; with Ranged Weapon API the same value also as ranged damage")
                .defineInRange("attackDamagePercent", 6.0, 0.0, 1000.0));
        BLOODPRICE_RING_MANA_LEECH = manaLeech(builder, 1.5);
        builder.pop();

        builder.push("bloodprice_talisman");
        TALISMAN_MAX_HEALTH = synced(builder.comment("Health points (2 = one heart)").defineInRange("maxHealth", 4.0, 0.0, 1024.0));
        TALISMAN_MAX_MANA = maxMana(builder, 10.0);
        builder.pop();

        builder.comment("Set bonus of Ascendant Signet + Ascendant Amulet.",
                "Only one set bonus is active at a time: the set that was complete first").push("ascendant_set");
        ASCENDANT_ENABLED = builder.comment("Set bonus on/off").define("enabled", true);
        MAX_CHARGES = builder
                .comment("Every cast that costs mana adds one charge (a channeled spell once, with its first tick), up to this many.",
                        "Passive spells and triggers do not count")
                .defineInRange("maxCharges", 5, 1, 100);
        OVERCHARGE_PER_CHARGE = synced(builder
                .comment("Overcharge per charge, shown as the effect runelessrpg:ascendance")
                .defineInRange("overchargePercentPerCharge", 8.0, 0.0, 1000.0));
        CHARGE_SECONDS = synced(builder
                .comment("All charges are lost this many seconds after the last cast or channel tick")
                .defineInRange("chargeSeconds", 4.0, 0.1, 3600.0));
        builder.pop();

        builder.comment("Set bonus of Bloodprice Ring + Bloodprice Talisman: missing mana is paid with health (spells, skills, channel ticks).",
                "Order: mana, health down to the limit, then debt (Borrowed Power, debt modes). The health is taken directly: armor,",
                "absorption and damage effects play no part, and Bloodprice itself never kills").push("bloodprice_set");
        BLOODPRICE_ENABLED = builder.comment("Set bonus on/off").define("enabled", true);
        MANA_PER_HEALTH = synced(builder
                .comment("Missing mana one health point pays for")
                .defineInRange("manaPerHealth", 2.0, 0.01, 1000.0));
        MIN_HEALTH_PERCENT = synced(builder
                .comment("Never takes health below this percentage of max health (and never below 1 health point)")
                .defineInRange("minHealthPercent", 30.0, 0.0, 100.0));
        builder.pop();

        builder.comment("Where the rings and amulets come from. With Jewelry (RPG Series) they are in the RPG Series loot tags",
                "tier_3_accessories (single uniques) and tier_4_accessories (set pieces)").push("loot");
        LOOT_MODE = builder
                .comment("RunelessRPG's own loot below:",
                        "AUTO   = only without Jewelry",
                        "ALWAYS = in addition to the loot tags",
                        "OFF    = never")
                .defineEnum("mode", LootMode.AUTO);
        LOOT_UNIQUES = builder
                .comment("\"<loot table> <chance in percent>\": one random item from #runelessrpg:jewelry/uniques")
                .defineListAllowEmpty("uniques", List.of("minecraft:chests/bastion_treasure 10", "minecraft:chests/stronghold_library 5",
                        "minecraft:chests/woodland_mansion 4", "minecraft:chests/ancient_city 4",
                        "minecraft:chests/trial_chambers/reward_ominous 4"), () -> "minecraft:chests/simple_dungeon 1", JewelryConfig::isLootEntry);
        LOOT_SET_PIECES = builder
                .comment("Same format: one random item from #runelessrpg:jewelry/set_pieces")
                .defineListAllowEmpty("setPieces", List.of("minecraft:chests/end_city_treasure 4", "minecraft:chests/ancient_city 1",
                        "minecraft:chests/trial_chambers/reward_ominous 2"), () -> "minecraft:chests/simple_dungeon 1", JewelryConfig::isLootEntry);
        builder.pop();

        SPEC = builder.build();
    }

    private static volatile double[] clientValues;
    private static volatile int clientMaxCharges = 5;

    private JewelryConfig() {}

    private static ModConfigSpec.DoubleValue synced(ModConfigSpec.DoubleValue value) {
        SYNCED.add(value);
        return value;
    }

    private static ModConfigSpec.DoubleValue maxMana(ModConfigSpec.Builder builder, double value) {
        return synced(builder.comment("Flat max mana").defineInRange("maxMana", value, 0.0, 100000.0));
    }

    private static ModConfigSpec.DoubleValue manaLeech(ModConfigSpec.Builder builder, double value) {
        return synced(builder
                .comment("Mana leech: this percentage of weapon damage comes back as mana (manaLeechMaxPerSecond still applies)")
                .defineInRange("manaLeechPercent", value, 0.0, 100.0));
    }

    // ------------------------------------------------------------------ values by side

    /** A value on the server (config) or on the client (what the server sent, the default before that). */
    public static double get(ModConfigSpec.DoubleValue value, boolean clientSide) {
        if (!clientSide) {
            return SPEC.isLoaded() ? value.get() : value.getDefault();
        }
        double[] values = clientValues;
        int index = SYNCED.indexOf(value);
        return values != null && index < values.length ? values[index] : value.getDefault();
    }

    public static int maxCharges(boolean clientSide) {
        return clientSide ? clientMaxCharges : MAX_CHARGES.get();
    }

    /** The values for {@link #setClient}, in the same order on both sides. */
    public static List<Double> serverValues() {
        return SYNCED.stream().map(ModConfigSpec.DoubleValue::get).toList();
    }

    /** Values from the server. */
    static void setClient(List<Double> values, int maxCharges) {
        clientValues = values.stream().mapToDouble(Double::doubleValue).toArray();
        clientMaxCharges = maxCharges;
    }

    static void resetClient() {
        clientValues = null;
        clientMaxCharges = MAX_CHARGES.getDefault();
    }

    // ------------------------------------------------------------------ own loot

    private static boolean isLootEntry(Object value) {
        return value instanceof String text && parse(text) != null;
    }

    private static Map.Entry<ResourceLocation, Double> parse(String text) {
        String[] parts = text.trim().split("\\s+");
        ResourceLocation table = parts.length == 2 ? ResourceLocation.tryParse(parts[0]) : null;
        if (table == null) {
            return null;
        }
        try {
            double chance = Double.parseDouble(parts[1]);
            return chance >= 0.0 && chance <= 100.0 ? Map.entry(table, chance) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Loot table → chance in percent. */
    static Map<ResourceLocation, Double> lootChances(ModConfigSpec.ConfigValue<List<? extends String>> config) {
        Map<ResourceLocation, Double> result = new LinkedHashMap<>();
        for (String text : config.get()) {
            Map.Entry<ResourceLocation, Double> entry = parse(text);
            if (entry == null) {
                RunelessRPG.LOGGER.warn("{}: \"{}\" is not \"<loot table> <chance>\", ignored", FILE, text);
            } else {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }
}
