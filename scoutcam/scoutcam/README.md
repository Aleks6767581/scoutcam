# ScoutCam (Fabric, Minecraft 26.2)

Client-side freecam + block-entity ESP with base-cluster detection, for **singleplayer and servers you own / have permission to test on**.

## Features
- **Freecam** (F6): spectator-style flight. Your real player stays put. WASD to fly in the direction you look, Space/Shift for up/down, Sprint for 2.5x speed.
- **ESP** (F7): outlines chests, barrels, shulkers, ender chests, spawners, beds (furnaces optional) within a configurable chunk radius.
- **Base detection**: chunks containing >= N storage/bed/furnace block entities are boxed in magenta with a tracer to the cluster centre. Threshold is configurable.
- **Menu** (Right Shift): toggle categories, scan range, threshold, line width, freecam speed. Saved to `config/scoutcam.json`.

## Build
Requires JDK 25.

    gradle wrapper --gradle-version 9.3   # once, if you have no wrapper yet
    ./gradlew build

The jar lands in `build/libs/scoutcam-1.0.0.jar`. Drop it into `mods/` with Fabric Loader 0.19.3+ and Fabric API 0.154.0+26.2.

## Notes
- This was written without being able to compile against 26.2, so expect to fix a name or two. Most likely spot: `EspRenderer.java` (rendering API changes fast). `KeyboardInputMixin` is the second.
- ESP only sees block entities in chunks the client has loaded, so it is limited by render distance.
- Do not use on servers that prohibit it.
