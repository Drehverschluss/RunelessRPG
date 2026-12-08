package com.drehverschluss.runelessrpg.network;

import com.drehverschluss.runelessrpg.RunelessRPG;
import com.drehverschluss.runelessrpg.jewelry.JewelryConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/** Server → client (only with Curios API): values of {@link JewelryConfig} for tooltips and the cost check, on login and after a reload. */
public record JewelryValuesPayload(List<Double> values, int maxCharges) implements CustomPacketPayload {
    public static final Type<JewelryValuesPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RunelessRPG.MODID, "jewelry_values"));
    public static final StreamCodec<ByteBuf, JewelryValuesPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE.apply(ByteBufCodecs.list()), JewelryValuesPayload::values, ByteBufCodecs.VAR_INT, JewelryValuesPayload::maxCharges,
            JewelryValuesPayload::new);

    public static JewelryValuesPayload server() {
        return new JewelryValuesPayload(JewelryConfig.serverValues(), JewelryConfig.maxCharges(false));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
