package dev.travelboy.e4mcvoicebridge;

import java.net.SocketAddress;
import java.util.UUID;

/**
 * Where the voice chat server thinks a linked player's packets come from. It only compares these and sends to
 * them, so one per player is enough; {@link LinkedServerSocket} turns a send to one into a payload for that player.
 */
final class LinkAddress extends SocketAddress {
    final UUID player;

    LinkAddress(UUID player) { this.player = player; }

    @Override public boolean equals(Object o) { return o instanceof LinkAddress a && a.player.equals(player); }
    @Override public int hashCode() { return player.hashCode(); }
    @Override public String toString() { return "game connection of " + player; }
}
