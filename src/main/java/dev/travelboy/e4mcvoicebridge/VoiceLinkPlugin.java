package dev.travelboy.e4mcvoicebridge;

import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatSocket;
import de.maxhenkel.voicechat.api.events.ClientVoicechatInitializationEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.VoicechatServerStartingEvent;
import de.maxhenkel.voicechat.plugins.impl.VoicechatSocketImpl;

/** Found by Simple Voice Chat by its mark. Puts this mod's sockets in place of the voice chat's own. */
@ForgeVoicechatPlugin
public final class VoiceLinkPlugin implements VoicechatPlugin {
    @Override
    public String getPluginId() {
        return E4mcVoiceBridge.MOD_ID;
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        // Late, so a socket another mod put in place is the one wrapped.
        registration.registerEvent(VoicechatServerStartingEvent.class, VoiceLinkPlugin::serverStarting, -100);
        registration.registerEvent(ClientVoicechatInitializationEvent.class, VoiceLinkPlugin::clientStarting, -100);
    }

    private static void serverStarting(VoicechatServerStartingEvent event) {
        VoicechatSocket own = event.getSocketImplementation();
        event.setSocketImplementation(new LinkedServerSocket(own != null ? own : new VoicechatSocketImpl()));
    }

    private static void clientStarting(ClientVoicechatInitializationEvent event) {
        LinkedClientSocket socket = ClientLink.newSocket();
        if (socket != null) event.setSocketImplementation(socket);
    }
}
