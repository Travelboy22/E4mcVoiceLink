package dev.travelboy.e4mcvoicebridge;

import de.maxhenkel.voicechat.api.RawUdpPacket;

import java.net.SocketAddress;

/** A voice chat packet that came through the game connection, in the shape the voice chat reads. */
record Packet(byte[] data, long timestamp, SocketAddress from) implements RawUdpPacket {
    /** Put into a queue to wake its reader when the socket closes. */
    static final Packet CLOSED = new Packet(new byte[0], 0L, null);

    @Override public byte[] getData() { return data; }
    @Override public long getTimestamp() { return timestamp; }
    @Override public SocketAddress getSocketAddress() { return from; }
}
