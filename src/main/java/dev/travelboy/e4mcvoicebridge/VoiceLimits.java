package dev.travelboy.e4mcvoicebridge;

final class VoiceLimits {
    private VoiceLimits() {}

    /** The voice chat's own UDP reader refuses anything of 4096 bytes or more. */
    static final int MAX_PACKET = 4095;
    /** Packets waiting to be read; about 20 s of one voice. A full queue drops, as UDP would. */
    static final int QUEUE = 1024;
}
