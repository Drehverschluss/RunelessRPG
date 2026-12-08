package com.drehverschluss.runelessrpg.compat.curios;

import com.drehverschluss.runelessrpg.RunelessRPG;
import com.drehverschluss.runelessrpg.jewelry.Jewelry;
import com.drehverschluss.runelessrpg.jewelry.JewelryPiece;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

/** Everything that touches Curios classes besides the item itself; only loaded with Curios API. */
final class CuriosIntegration {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RunelessRPG.MODID);

    private CuriosIntegration() {}

    static void register(IEventBus modBus) {
        for (JewelryPiece piece : JewelryPiece.ALL) {
            ITEMS.register(piece.path(), () -> new JewelryCurioItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant(), piece));
        }
        ITEMS.register(modBus);
        NeoForge.EVENT_BUS.addListener(CurioChangeEvent.class, event -> {
            if (event.getEntity() instanceof Player player) {
                Jewelry.markDirty(player);
            }
        });
    }

    static boolean isWorn(LivingEntity entity, Item item) {
        return CuriosApi.getCuriosInventory(entity).map(inventory -> inventory.isEquipped(item)).orElse(false);
    }
}
