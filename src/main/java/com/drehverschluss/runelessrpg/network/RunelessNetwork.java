package com.drehverschluss.runelessrpg.network;

import com.drehverschluss.runelessrpg.client.ClientPayloadHandler;
import com.drehverschluss.runelessrpg.jewelry.Jewelry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class RunelessNetwork {
    private static final String PROTOCOL_VERSION = "11";
    private static final String JEWELRY_VERSION = "1";

    private RunelessNetwork() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(RunelessNetwork::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        // The client handler class is only loaded when a payload actually arrives on the client.
        registrar.playToClient(ManaSyncPayload.TYPE, ManaSyncPayload.STREAM_CODEC,
                (payload, context) -> ClientPayloadHandler.handleManaSync(payload));
        registrar.playToClient(CostSettingsPayload.TYPE, CostSettingsPayload.STREAM_CODEC,
                (payload, context) -> ClientPayloadHandler.handleCostSettings(payload));
        registrar.playToClient(SpellCostOverridesPayload.TYPE, SpellCostOverridesPayload.STREAM_CODEC,
                (payload, context) -> ClientPayloadHandler.handleSpellCosts(payload));
        registrar.playToClient(ManaInsufficientPayload.TYPE, ManaInsufficientPayload.STREAM_CODEC,
                (payload, context) -> ClientPayloadHandler.handleManaInsufficient(payload));
        // Only with Curios API and with a version of their own: without Curios the channels are the same as in 0.4.x.
        if (Jewelry.isEnabled()) {
            PayloadRegistrar jewelry = event.registrar(JEWELRY_VERSION);
            jewelry.playToClient(JewelrySetPayload.TYPE, JewelrySetPayload.STREAM_CODEC, (payload, context) -> Jewelry.setClientActive(payload));
            jewelry.playToClient(JewelryValuesPayload.TYPE, JewelryValuesPayload.STREAM_CODEC, (payload, context) -> Jewelry.setClientValues(payload));
            jewelry.playToClient(BloodpricePayload.TYPE, BloodpricePayload.STREAM_CODEC, (payload, context) -> context.player().setHealth(payload.health()));
        }
    }
}
