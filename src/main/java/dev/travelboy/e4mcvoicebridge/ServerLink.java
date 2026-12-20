package dev.travelboy.e4mcvoicebridge;

import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** The server's half: voice packets of linked players in, and out to them, on their game connections. */
final class ServerLink {
    private ServerLink() {}

    /** The voice chat server's socket while one runs in this game. */
    static volatile LinkedServerSocket socket;
    /** Players who sent voice through their game connection, and that connection. */
    private static final Map<UUID, ServerGamePacketListenerImpl> LINKED = new ConcurrentHashMap<>();

    /** On the network thread: a linked player's voice packet arrived. */
    static void received(VoiceUpPayload payload, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) return;
        UUID id = player.getUUID();
        if (LINKED.put(id, player.connection) == null) {
            E4mcVoiceBridge.LOGGER.info("Voice chat of {} goes through the game connection", player.getGameProfile().getName());
        }
        LinkedServerSocket s = socket;
        if (s != null) s.deliver(new Packet(payload.data(), System.currentTimeMillis(), new LinkAddress(id)));
    }

    /** On the voice chat's thread: send one packet to a linked player. */
    static void send(UUID player, byte[] data) {
        ServerGamePacketListenerImpl listener = LINKED.get(player);
        if (listener != null) listener.send(new ClientboundCustomPayloadPacket(new VoiceDownPayload(data)));
    }

    static void forget(UUID player) {
        LINKED.remove(player);
    }
}
