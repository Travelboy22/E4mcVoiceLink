package dev.travelboy.e4mcvoicebridge;

import de.maxhenkel.voicechat.api.RawUdpPacket;
import de.maxhenkel.voicechat.api.VoicechatSocket;

import java.net.SocketAddress;
import java.net.SocketException;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * The voice chat server's socket: its own UDP socket for everyone as before, plus the game connections of
 * players whose client chose the game connection. Both kinds of packet come out of one {@link #read()}.
 */
final class LinkedServerSocket implements VoicechatSocket {
    private final VoicechatSocket udp;
    private final LinkedBlockingQueue<RawUdpPacket> queue = new LinkedBlockingQueue<>(VoiceLimits.QUEUE * 4);
    private volatile boolean closed;

    LinkedServerSocket(VoicechatSocket udp) {
        this.udp = udp;
    }

    @Override
    public void open(int port, String bindAddress) throws Exception {
        udp.open(port, bindAddress);
        ServerLink.socket = this;
        Thread reader = new Thread(this::readUdp, "e4mc Voice Link UDP reader");
        reader.setDaemon(true);
        reader.start();
    }

    private void readUdp() {
        while (!closed && !udp.isClosed()) {
            try {
                RawUdpPacket p = udp.read();
                if (p != null) queue.offer(p);
            } catch (Exception e) {
                if (closed || udp.isClosed()) break;
            }
        }
    }

    void deliver(RawUdpPacket packet) {
        if (!closed) queue.offer(packet);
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
    public void send(byte[] data, SocketAddress address) throws Exception {
        if (address instanceof LinkAddress linked) ServerLink.send(linked.player, data);
        else udp.send(data, address);
    }

    @Override
    public int getLocalPort() {
        return udp.getLocalPort();
    }

    @Override
    public void close() {
        closed = true;
        udp.close();
        if (ServerLink.socket == this) ServerLink.socket = null;
        queue.offer(Packet.CLOSED);
    }

    @Override
    public boolean isClosed() {
        return closed;
    }
}
