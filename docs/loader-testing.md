# Loader build and verification

Daycare has one shared source and resource tree and two loader builds. Use JDK 21. Build independently with `./gradlew :fabric:build` and `./gradlew :neoforge:build`. On Windows, use `gradlew.bat`. Both targets default to the respective Cobblemon 1.8.4 release for Minecraft 1.21.1. You can override the Cobblemon file with `-PcobblemonJar=/absolute/fabric.jar` or `-PcobblemonNeoForgeJar=/absolute/neoforge.jar`. Use only the JAR for the loader the world uses. NeoForge uses its official binary-patched game artifact by default; use `-PneoBinaryArtifacts=false` if you need the generated Minecraft sources.

The public source snapshot omits texture and sound files (see NOTICE). For local visual tests, put authorized PNG/OGG resources under `common/src/main/resources/assets/cobblemondaycare/` in a disposable checkout. Do not stage media from the test checkout or publish a new artifact without reviewing its media rights.

## Smoke checklist

1. Launch a fresh dedicated 1.21.1 server with the target loader and only its required dependencies; confirm Daycare loads and no required mixin fails. Join using the matching loader and build.
2. Place a terminal and a nest. Open the terminal, assign two compatible Pokémon and start the first yard. Verify the UI responds, the block display updates, and the client PC's egg-group tab renders.
3. Claim one egg from the terminal, put it in the nest and hatch it. Verify it reaches the player's party once. Reload while another egg is incubating; verify it remains present and the clock resumes.
4. Authorize the terminal's hopper export, then fill its destination. Its egg queue must not shrink. Free a destination slot; exactly one egg must move. Route the output to a nest and confirm the owner, capacity and manual retrieval rules. Repeat with the hopper disabled and with a second player.
5. Break a nest with a valid egg as the owner. Check that each egg is recovered exactly once. Try as another player and confirm a protected nest remains intact. Check support, stacking, and existing-world Poké Center generation on a fresh region.
6. Repeat the gameplay checklist on Fabric before merging. Keep the old release available separately.
