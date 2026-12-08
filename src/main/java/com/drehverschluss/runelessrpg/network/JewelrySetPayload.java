package com.drehverschluss.runelessrpg.network;

import com.drehverschluss.runelessrpg.RunelessRPG;
import com.drehverschluss.runelessrpg.jewelry.JewelrySet;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** Server → client (only with Curios API): the active set bonus of the player, empty for none. */
public record JewelrySetPayload(String set) implements CustomPacketPayload {
    public static final Type<JewelrySetPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RunelessRPG.MODID, "jewelry_set"));
    public static final StreamCodec<ByteBuf, JewelrySetPayload> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(JewelrySetPayload::new, JewelrySetPayload::set);

    public static JewelrySetPayload of(@Nullable JewelrySet set) {
        return new JewelrySetPayload(set == null ? "" : set.id());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
