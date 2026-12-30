# Chunkumulator (UNOFFICIAL)

This server-side Fabric port adapts DuncanRuns' chunk delivery algorithm to Minecraft 1.21.1. Each remote connection gets its own timing history. Players with slow acknowledgements receive smaller bursts, which may take longer to deliver the entire view.

## How it works

Minecraft handles chunk selection, distance ordering and acknowledgements. This port uses those acknowledgements instead of extra keep-alive packets. It permits up to two outstanding batches and spaces the second using half the smoothed round-trip time. The adaptive cap ranges from 8 to 64 chunks. Lower client requests still take priority. Local connections skip the limiter.

## Installation

Install on a Minecraft 1.21.1 server running Fabric Loader 0.16.14 or newer and Java 21. No client download required. Avoid combining with other chunk-sending modifications. Compatibility with C2ME and Krypton has not been verified.

## Test results

In a local server test with view distance 3, a client requested 64 chunks per tick and delayed acknowledgements by 650 ms. Both runs delivered 77 unique chunks. The largest batch fell from 64 chunks without this mod to 12 with it. With no added delay the largest modded batch was 52. These measurements describe burst size on one setup. Real-world performance will vary.

## Build

Run `gradle build` with Java 21 and Gradle 8.14.3. Run `java -cp build/classes/java/main src/test/java/PacerTest.java` for timing and isolation checks.

## Credits

Original [Chunkumulator](https://www.curseforge.com/minecraft/mc-mods/chunkumulator) by DuncanRuns, [MIT source](https://github.com/DuncanRuns/Chunkumulator/tree/9902867ef423c920ac0fc0f9994be901414ba6f8). [Unofficial port source and issues](https://github.com/JustHari01/Chunkumulator-1.21.1-Fabric-Port).

AI tools assisted with porting, testing, icon preparation and documentation.
