# e4mc Voice Link (NeoForge 1.21.1)

Simple Voice Chat for players who join a world over an e4mc address.

e4mc only carries the game's own connection. Simple Voice Chat sends sound over a separate UDP port, so a
player who joins over an e4mc address gets "Failed to connect to voice chat server" and hears nobody. With
this mod on both sides, that player's voice goes through the game connection instead.

- Only players whose connection is not a plain internet address (e4mc's own link), or whose server address is
  an `*.e4mc.link` domain, use the game connection. Everyone else, on LAN, on normal servers and the host of
  the world, keeps Simple Voice Chat's own UDP link.
- Both the host (or server) and the player need the mod. Without it on the server, nothing changes.
- No settings. Simple Voice Chat's own settings (range, groups, whisper) all apply as before.

## Requirements
- NeoForge 21.1.200 or later for Minecraft 1.21.1
- Simple Voice Chat 1.21.1-2.6.x (tested with 2.6.22)
- e4mc (tested with 6.2.3); not needed to load, only to have something to link through

## How it works
- Simple Voice Chat's interface for other mods lets a mod replace its sockets
  (`VoicechatServerStartingEvent`, `ClientVoicechatInitializationEvent`).
- Server: its UDP socket is kept and wrapped. Packets from linked players arrive as a payload on their game
  connection and are read next to the UDP ones; packets for them go back the same way.
- Client: when linked, the socket sends and reads only payloads on the game connection.
- One client mixin: Simple Voice Chat refuses to start when the game connection's address is not an internet
  address (`ClientManager.resolveAddress`). When linked, that address is never used, so it gets a stand-in.
- The packets are passed on exactly as Simple Voice Chat made them (already encrypted by it).

## Build
```
JAVA_HOME="/f/claude minecraft modding/tools/jdk-21.0.13.1+2" ./gradlew build
```
Jar: `build/libs/e4mcVoiceLink-<version>-neoforge-1.21.1.jar`.

## Tests (2026-12-19)
Two games (Simple Voice Chat 2.6.22, e4mc 6.2.3, Krypton FNP, E4mc Krypton Compat), a test tone of 100 packets
(the voice chat adds 5 closing packets):
- Over the host's real e4mc address (`*.na.e4mc.link`, e4mc's own link): 105 of 105 played both ways,
  right tone; 20 s: 1005 of 1005 both ways, longest gap 31 ms; 60 blocks apart (range 48): nothing heard;
  after leaving and joining again: 105 of 105 both ways.
- Same world joined at a plain address: voice chat's own UDP socket, 105 of 105 both ways.
- Dedicated server, both joined at a plain address: UDP port 24454, 105 of 105 both ways, nobody linked.

Full Terraforma Roma pack, two clones of the pack instance, TFC world, real e4mc address:
- 105 of 105 both ways; 20 s: 1005 of 1005 both ways (longest gap 112 to 126 ms right after the join while the
  world loaded, 35 to 43 ms once settled); 60 blocks apart: nothing; after a guest restart: 105 of 105 both ways.
- Guest without this mod: joins normally, voice chat unconnected as before (DialtoneAddress error), nothing in
  the host's log.

## License
MIT. Author: Travelboy22.
