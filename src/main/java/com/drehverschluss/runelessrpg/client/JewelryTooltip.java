package com.drehverschluss.runelessrpg.client;

import com.drehverschluss.runelessrpg.RunelessRPG;
import com.drehverschluss.runelessrpg.compat.curios.CuriosCompat;
import com.drehverschluss.runelessrpg.jewelry.Jewelry;
import com.drehverschluss.runelessrpg.jewelry.JewelryConfig;
import com.drehverschluss.runelessrpg.jewelry.JewelryPiece;
import com.drehverschluss.runelessrpg.jewelry.JewelrySet;
import com.drehverschluss.runelessrpg.util.CostFormat;
import com.drehverschluss.runelessrpg.util.DisplayUnit;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Set lines of the set pieces, below the attribute lines: set name with the number of worn pieces, both pieces with a
 * check mark, and the bonus (gray until it is active). Numbers come from the server config.
 */
public final class JewelryTooltip {
    private static final String KEY = "tooltip.runelessrpg.jewelry.";
    private static boolean errorLogged;

    private JewelryTooltip() {}

    public static void onItemTooltip(ItemTooltipEvent event) {
        try {
            for (JewelryPiece piece : JewelryPiece.ALL) {
                if (piece.set() != null && event.getItemStack().is(piece.item())) {
                    List<Component> tooltip = event.getToolTip();
                    tooltip.addAll(endOfText(event, piece), lines(piece.set(), event.getEntity()));
                }
            }
        } catch (RuntimeException e) {
            if (!errorLogged) {
                errorLogged = true;
                RunelessRPG.LOGGER.error("Could not add the set lines of a ring or amulet", e);
            }
        }
    }

    /** Above the item id of the advanced tooltips (F3 + H), otherwise at the end. */
    private static int endOfText(ItemTooltipEvent event, JewelryPiece piece) {
        List<Component> tooltip = event.getToolTip();
        if (event.getFlags().isAdvanced()) {
            String id = piece.id().toString();
            for (int i = tooltip.size() - 1; i > 0; i--) {
                if (tooltip.get(i).getString().equals(id)) {
                    return i;
                }
            }
        }
        return tooltip.size();
    }

    private static List<Component> lines(JewelrySet set, Player player) {
        List<Component> pieces = new ArrayList<>();
        int worn = 0;
        for (JewelryPiece piece : set.pieces()) {
            boolean wears = player != null && CuriosCompat.isWorn(player, piece.item());
            worn += wears ? 1 : 0;
            pieces.add(Component.literal(wears ? " ✔ " : " ✘ ").append(new ItemStack(piece.item()).getHoverName())
                    .withStyle(wears ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        }
        boolean active = player != null && Jewelry.activeSet(player) == set;
        boolean otherActive = player != null && worn == pieces.size() && !active;
        Style bonusStyle = active ? Style.EMPTY.withColor(set.color()) : Style.EMPTY.withColor(ChatFormatting.GRAY);

        List<Component> lines = new ArrayList<>();
        lines.add(Component.empty());
        lines.add(Component.translatable(KEY + "set." + set.id(), worn, pieces.size()).withStyle(Style.EMPTY.withColor(set.color())));
        lines.addAll(pieces);
        lines.add(Component.translatable(KEY + "bonus").withStyle(bonusStyle));
        Object[] numbers = numbers(set);
        for (int i = 1; i <= 3; i++) {
            lines.add(Component.literal(" ").append(Component.translatable(KEY + "bonus." + set.id() + "." + i, numbers)).withStyle(bonusStyle));
        }
        if (otherActive) {
            lines.add(Component.translatable(KEY + "inactive").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
        return lines;
    }

    private static Object[] numbers(JewelrySet set) {
        if (set == JewelrySet.ASCENDANT) {
            return new Object[] {String.valueOf(JewelryConfig.maxCharges(true)),
                    CostFormat.format(JewelryConfig.get(JewelryConfig.OVERCHARGE_PER_CHARGE, true)),
                    CostFormat.format(JewelryConfig.get(JewelryConfig.CHARGE_SECONDS, true))};
        }
        return new Object[] {CostFormat.format(JewelryConfig.get(JewelryConfig.MANA_PER_HEALTH, true) * DisplayUnit.factor()),
                CostFormat.format(JewelryConfig.get(JewelryConfig.MIN_HEALTH_PERCENT, true))};
    }
}
