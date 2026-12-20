package dev.travelboy.e4mcvoicebridge.mixin;

import dev.travelboy.e4mcvoicebridge.ClientLink;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.net.SocketAddress;

/**
 * The voice chat client turns the game connection's address into the host it sends sound to, and gives up on
 * an address that is not a plain internet address (e4mc's own link). When the voice goes through the game
 * connection that host is never used, so any address that resolves will do.
 */
@Mixin(targets = "de.maxhenkel.voicechat.voice.client.ClientManager", remap = false)
public abstract class ClientManagerMixin {
    @Inject(method = "resolveAddress", at = @At("HEAD"), cancellable = true)
    private static void e4mcvoicebridge$linked(SocketAddress address, CallbackInfoReturnable<String> cir) {
        if (ClientLink.shouldLink()) cir.setReturnValue("127.0.0.1");
    }
}
