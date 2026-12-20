package dev.travelboy.e4mcvoicebridge;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.HandlerThread;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

/**
 * e4mc Voice Link: Simple Voice Chat's sound packets go through the game connection for players whose
 * connection is not a plain internet address (an e4mc address). Everyone else keeps the voice chat's own UDP link.
 * <p>
 * The voice chat itself finds {@link VoiceLinkPlugin} by its mark; this class only registers the two payloads.
 */
@Mod(E4mcVoiceBridge.MOD_ID)
public final class E4mcVoiceBridge {
    public static final String MOD_ID = "e4mcvoicebridge";
    public static final Logger LOGGER = LogUtils.getLogger();

    public E4mcVoiceBridge(IEventBus modBus) {
        modBus.addListener(E4mcVoiceBridge::registerPayloads);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> ServerLink.forget(e.getEntity().getUUID()));
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // Optional: players and servers without this mod still join. Handled on the network thread, where the
        // packet arrives, and only handed to a queue there: voice must not wait for a game tick.
        PayloadRegistrar r = event.registrar("1").optional().executesOn(HandlerThread.NETWORK);
        r.playToServer(VoiceUpPayload.TYPE, VoiceUpPayload.CODEC, ServerLink::received);
        r.playToClient(VoiceDownPayload.TYPE, VoiceDownPayload.CODEC, (p, ctx) -> ClientLink.received(p.data()));
    }
}
