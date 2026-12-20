package dev.travelboy.e4mcvoicebridge;

import io.netty.channel.local.LocalAddress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Locale;

/** The client's half: decides whether this connection's voice goes through the game connection. */
public final class ClientLink {
    private ClientLink() {}

    /** The voice chat's socket while it is linked through the game connection. */
    static volatile LinkedClientSocket socket;

    /**
     * True when the voice chat cannot reach the server on its own UDP link: the game connection is not a plain
     * internet address (e4mc's own link), or the address is an e4mc domain (its relay). The server must have
     * this mod too. Integrated (own world) and plain addresses, LAN or internet, keep the UDP link.
     */
    public static boolean shouldLink() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener listener = mc.getConnection();
        if (listener == null || !listener.hasChannel(VoiceUpPayload.TYPE)) return false;
        SocketAddress remote = listener.getConnection().getRemoteAddress();
        if (remote instanceof LocalAddress) return false;
        if (!(remote instanceof InetSocketAddress)) return true;
        ServerData server = mc.getCurrentServer();
        return server != null && isE4mcAddress(server.ip);
    }

    static boolean isE4mcAddress(String address) {
        String host = address.trim().toLowerCase(Locale.ROOT);
        int colon = host.lastIndexOf(':');
        if (colon > 0 && host.indexOf(':') == colon) host = host.substring(0, colon);
        if (host.endsWith(".")) host = host.substring(0, host.length() - 1);
        return host.equals("e4mc.link") || host.endsWith(".e4mc.link");
    }

    /** Called from the voice chat as it makes its socket; null keeps its own UDP socket. */
    static LinkedClientSocket newSocket() {
        if (!shouldLink()) return null;
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        if (listener == null) return null;
        E4mcVoiceBridge.LOGGER.info("Voice chat goes through the game connection ({})",
            listener.getConnection().getRemoteAddress().getClass().getSimpleName());
        return new LinkedClientSocket(listener.getConnection());
    }

    /** On the network thread: a voice packet from the server arrived. */
    static void received(byte[] data) {
        LinkedClientSocket s = socket;
        if (s != null) s.deliver(data);
    }
}
