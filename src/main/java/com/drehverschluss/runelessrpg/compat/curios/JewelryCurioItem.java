package com.drehverschluss.runelessrpg.compat.curios;

import com.drehverschluss.runelessrpg.jewelry.JewelryPiece;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.fml.util.thread.EffectiveSide;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * A ring or amulet in a Curios slot. The values come from {@code runelessrpg-jewelry-server.toml} and are only given
 * through {@link #getAttributeModifiers} (no vanilla attribute component, so they never work from the hand). Every piece can
 * be worn only once, see {@link #canEquip}. The set lines of the tooltip are in {@code client.JewelryTooltip}.
 */
public class JewelryCurioItem extends Item implements ICurioItem {
    private final JewelryPiece piece;

    public JewelryCurioItem(Properties properties, JewelryPiece piece) {
        super(properties);
        this.piece = piece;
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation id, ItemStack stack) {
        LivingEntity entity = slotContext == null ? null : slotContext.entity();
        boolean clientSide = entity != null ? entity.level().isClientSide() : EffectiveSide.get().isClient();
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = LinkedHashMultimap.create();
        for (JewelryPiece.Value value : piece.values()) {
            double amount = value.amount(clientSide);
            if (amount != 0.0) {
                value.attribute().ifPresent(attribute -> modifiers.put(attribute,
                        new AttributeModifier(id.withSuffix(piece.modifierKey(value)), amount, value.operation())));
            }
        }
        return modifiers;
    }

    /** Only once: no other working slot may hold the same item. The slot itself does not count (swapping, checks while worn). */
    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        if (slotContext.cosmetic() || slotContext.entity() == null) {
            return true;
        }
        return CuriosApi.getCuriosInventory(slotContext.entity()).map(inventory -> inventory.findCurios(this).stream()
                .map(result -> result.slotContext())
                .allMatch(other -> other.cosmetic()
                        || other.index() == slotContext.index() && other.identifier().equals(slotContext.identifier()))).orElse(true);
    }

    @Override
    public ICurio.SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
        return new ICurio.SoundInfo(SoundEvents.ARMOR_EQUIP_GOLD.value(), 1.0F, 1.0F);
    }

    /** Like the jewelry of the RPG Series: a sound, but not while the player logs in (everything is put on again then). */
    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity != null && !entity.level().isClientSide() && entity.tickCount > 100 && !prevStack.is(this)) {
            entity.level().playSound(null, entity.blockPosition(), SoundEvents.ARMOR_EQUIP_GOLD.value(), entity.getSoundSource(), 1.0F, 1.0F);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.runelessrpg.jewelry.unique").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
