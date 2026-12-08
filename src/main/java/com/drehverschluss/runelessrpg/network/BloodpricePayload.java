package com.drehverschluss.runelessrpg.network;

import com.drehverschluss.runelessrpg.RunelessRPG;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server → client (only with Curios API): the player's health after a Bloodprice payment in quick succession. The client
 * sets it before vanilla's health packet arrives, so the camera does not tilt with every channel tick.
 */
public record BloodpricePayload(float health) implements CustomPacketPayload {
    public static final Type<BloodpricePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RunelessRPG.MODID, "bloodprice"));
    public static final StreamCodec<ByteBuf, BloodpricePayload> STREAM_CODEC = ByteBufCodecs.FLOAT.map(BloodpricePayload::new, BloodpricePayload::health);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
