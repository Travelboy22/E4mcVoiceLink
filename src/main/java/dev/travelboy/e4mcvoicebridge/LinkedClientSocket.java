package dev.travelboy.e4mcvoicebridge;

import de.maxhenkel.voicechat.api.ClientVoicechatSocket;
import de.maxhenkel.voicechat.api.RawUdpPacket;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.SocketException;
import java.util.concurrent.LinkedBlockingQueue;

/** The voice chat client's socket when it goes through the game connection: no UDP at all. */
final class LinkedClientSocket implements ClientVoicechatSocket {
    private static final SocketAddress SERVER = new InetSocketAddress(InetAddress.getLoopbackAddress(), 0);

    private final Connection connection;
    private final LinkedBlockingQueue<RawUdpPacket> queue = new LinkedBlockingQueue<>(VoiceLimits.QUEUE);
    private volatile boolean closed;

    LinkedClientSocket(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void open() {
        ClientLink.socket = this;
    }

    void deliver(byte[] data) {
        if (!closed) queue.offer(new Packet(data, System.currentTimeMillis(), SERVER));
    }

    @Override
    public RawUdpPacket read() throws Exception {
        RawUdpPacket p = queue.take();
        if (p == Packet.CLOSED) {
            queue.offer(Packet.CLOSED);
            throw new SocketException("Voice chat socket closed");
        }
        return p;
    }

    @Override
    public void send(byte[] data, SocketAddress address) {
        if (closed || !connection.isConnected() || data.length > VoiceLimits.MAX_PACKET) return;
        connection.send(new ServerboundCustomPayloadPacket(new VoiceUpPayload(data)));
    }

    @Override
    public void close() {
        closed = true;
        if (ClientLink.socket == this) ClientLink.socket = null;
        queue.offer(Packet.CLOSED);
    }

    @Override
    public boolean isClosed() {
        return closed;
    }
}
