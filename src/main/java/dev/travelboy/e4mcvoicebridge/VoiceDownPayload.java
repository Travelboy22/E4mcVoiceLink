package dev.travelboy.e4mcvoicebridge;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** One voice chat packet from the server to a player, as the voice chat made it (already encrypted). */
public record VoiceDownPayload(byte[] data) implements CustomPacketPayload {
    public static final Type<VoiceDownPayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(E4mcVoiceBridge.MOD_ID, "down"));
    public static final StreamCodec<RegistryFriendlyByteBuf, VoiceDownPayload> CODEC =
        ByteBufCodecs.byteArray(VoiceLimits.MAX_PACKET).map(VoiceDownPayload::new, VoiceDownPayload::data).cast();

    @Override
    public Type<VoiceDownPayload> type() { return TYPE; }
}
