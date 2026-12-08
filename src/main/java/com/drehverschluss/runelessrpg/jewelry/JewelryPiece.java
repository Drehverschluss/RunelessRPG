package com.drehverschluss.runelessrpg.jewelry;

import com.drehverschluss.runelessrpg.RunelessRPG;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * The rings and amulets with their values. The items only exist with Curios API ({@code compat.curios}); this class has
 * no Curios reference.
 *
 * @param set the set the piece belongs to, null for the single uniques
 */
public record JewelryPiece(String path, @Nullable JewelrySet set, List<Value> values) {
    private static final String MAX_MANA = "runelessrpg:max_mana";
    private static final String MANA_REGEN = "runelessrpg:mana_regen";
    private static final String MANA_LEECH = "runelessrpg:mana_leech";

    public static final List<JewelryPiece> ALL = List.of(
            new JewelryPiece("wellspring_band", null, List.of(
                    percent(MAX_MANA, JewelryConfig.WELLSPRING_MAX_MANA_PERCENT),
                    flat(MAX_MANA, JewelryConfig.WELLSPRING_MAX_MANA),
                    flat(MANA_REGEN, JewelryConfig.WELLSPRING_MANA_REGEN))),
            new JewelryPiece("tranquil_pendant", null, List.of(
                    flat(MAX_MANA, JewelryConfig.TRANQUIL_MAX_MANA),
                    percent(MANA_REGEN, JewelryConfig.TRANQUIL_MANA_REGEN_PERCENT),
                    new Value("runelessrpg:mana_cost", Operation.ADD_VALUE, JewelryConfig.TRANQUIL_MANA_COST_REDUCTION, -0.01))),
            new JewelryPiece("hungering_band", null, List.of(
                    points(MANA_LEECH, JewelryConfig.HUNGERING_MANA_LEECH),
                    percent("minecraft:generic.attack_speed", JewelryConfig.HUNGERING_ATTACK_SPEED),
                    percent("ranged_weapon:haste", JewelryConfig.HUNGERING_ATTACK_SPEED),
                    flat(MAX_MANA, JewelryConfig.HUNGERING_MAX_MANA))),
            new JewelryPiece("arcane_echo", null, List.of(
                    points("runelessrpg:spell_mana_leech", JewelryConfig.ECHO_SPELL_MANA_LEECH),
                    percent("spell_power:generic", JewelryConfig.ECHO_SPELL_POWER),
                    percent("spell_power:critical_chance", JewelryConfig.ECHO_SPELL_CRIT_CHANCE))),
            new JewelryPiece("ascendant_signet", JewelrySet.ASCENDANT, List.of(
                    points("runelessrpg:overcharge", JewelryConfig.SIGNET_OVERCHARGE),
                    percent("spell_power:haste", JewelryConfig.SIGNET_SPELL_HASTE))),
            new JewelryPiece("ascendant_amulet", JewelrySet.ASCENDANT, List.of(
                    flat(MAX_MANA, JewelryConfig.ASCENDANT_AMULET_MAX_MANA),
                    percent("spell_power:critical_damage", JewelryConfig.ASCENDANT_AMULET_SPELL_CRIT_DAMAGE))),
            new JewelryPiece("bloodprice_ring", JewelrySet.BLOODPRICE, List.of(
                    percent("minecraft:generic.attack_damage", JewelryConfig.BLOODPRICE_RING_ATTACK_DAMAGE),
                    percent("ranged_weapon:damage", JewelryConfig.BLOODPRICE_RING_ATTACK_DAMAGE),
                    points(MANA_LEECH, JewelryConfig.BLOODPRICE_RING_MANA_LEECH))),
            new JewelryPiece("bloodprice_talisman", JewelrySet.BLOODPRICE, List.of(
                    flat("minecraft:generic.max_health", JewelryConfig.TALISMAN_MAX_HEALTH),
                    flat(MAX_MANA, JewelryConfig.TALISMAN_MAX_MANA))));

    /**
     * One value of a piece: {@code config × scale} on the attribute. Attributes of mods that are not installed
     * (Ranged Weapon API) are left out.
     */
    public record Value(ResourceLocation attributeId, Operation operation, DoubleValue config, double scale) {
        private Value(String attributeId, Operation operation, DoubleValue config, double scale) {
            this(ResourceLocation.parse(attributeId), operation, config, scale);
        }

        public Optional<Holder.Reference<Attribute>> attribute() {
            return BuiltInRegistries.ATTRIBUTE.getHolder(attributeId);
        }

        public double amount(boolean clientSide) {
            return JewelryConfig.get(config, clientSide) * scale;
        }
    }

    private static Value flat(String attribute, DoubleValue config) {
        return new Value(attribute, Operation.ADD_VALUE, config, 1.0);
    }

    /** Percentage points on an attribute that is a percentage itself (leech, overcharge). */
    private static Value points(String attribute, DoubleValue config) {
        return new Value(attribute, Operation.ADD_VALUE, config, 0.01);
    }

    private static Value percent(String attribute, DoubleValue config) {
        return new Value(attribute, Operation.ADD_MULTIPLIED_BASE, config, 0.01);
    }

    public ResourceLocation id() {
        return ResourceLocation.fromNamespaceAndPath(RunelessRPG.MODID, path);
    }

    /** The item (only exists with Curios API). */
    public Item item() {
        return BuiltInRegistries.ITEM.get(id());
    }

    /**
     * Part of the modifier id that names the piece and the value, after the id of the slot. The slot mods keep it
     * (Accessories replaces only the slot part).
     */
    public String modifierKey(Value value) {
        String operation = value.operation() == Operation.ADD_VALUE ? "flat" : "percent";
        return "/" + path + "/" + operation + "/" + value.attributeId().getPath();
    }
}
