package dev.travelboy.e4mcvoicebridge;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** One voice chat packet from a player to the server, as the voice chat made it (already encrypted). */
public record VoiceUpPayload(byte[] data) implements CustomPacketPayload {
    public static final Type<VoiceUpPayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(E4mcVoiceBridge.MOD_ID, "up"));
    public static final StreamCodec<RegistryFriendlyByteBuf, VoiceUpPayload> CODEC =
        ByteBufCodecs.byteArray(VoiceLimits.MAX_PACKET).map(VoiceUpPayload::new, VoiceUpPayload::data).cast();

    @Override
    public Type<VoiceUpPayload> type() { return TYPE; }
}
