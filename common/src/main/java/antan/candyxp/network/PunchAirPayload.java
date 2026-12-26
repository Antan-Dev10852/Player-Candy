package antan.candyxp.network;

import antan.candyxp.CandyXp;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record PunchAirPayload() implements CustomPacketPayload {
    public static final PunchAirPayload INSTANCE = new PunchAirPayload();
    public static final CustomPacketPayload.Type<PunchAirPayload> TYPE = new CustomPacketPayload.Type<>(CandyXp.id("punch_air"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PunchAirPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
