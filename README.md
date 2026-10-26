# Regions Unexplored: Expansion — 26.1.2 port

Local NeoForge port of Expansion 1.0.1, preserving its 50 vanilla-biome designs
and restoring legacy RU vegetation removed from RU 0.7.

## Build

Use Java 25 and NeoForge 26.1.2.122:

```sh
./gradlew build
```

The local compile dependency is
`../RU-official/regions-unexplored-0.7.0+beta4-neoforge-26.1+fleet.1.jar`.
That fleet artifact includes the required Lithostitched and Apollib libraries.
Install Expansion on both client and server alongside the same RU dependency.
Use a separate new world when validating generation; existing chunks do not
regenerate automatically.

## Preservation and adaptations

* Original configured/placed feature parameters are retained in the imported
  dependency closure, under `ru_expansion:legacy/ru/`.
* Restored plants: medium grass, sandy grass (including its red-sand state),
  stone bud, small desert shrub and dead steppe shrub. Models, textures,
  shears drops and bonemeal behavior are restored where applicable. Original
  composting chances (30%), fire behavior and tag memberships are also restored.
  The plants appear in RU and vanilla Natural Blocks creative tabs.
* Restored legacy shrub, fallen-tree, pine, tree-shrub, rock and cattail
  generators, sakura/willow foliage, and the willow trunk decorator.
* Removed vanilla random-patch/flower types use the old triangular placement
  loop. Removed vanilla features are imported from historical data.
* Modern vanilla additions are retained. Feature order is reconciled with
  vanilla and RU to avoid FeatureSorter cycles without removing entries or
  changing placement counts. Rejected historical ordering constraints are
  recorded in `port-input/generation-report.json`.
* RU's vanilla-biome feature modifiers exclude these 50 biome overrides;
  their other targets and configuration predicates remain intact.
* The former cactus_flower block maps to saguaro_cactus_flower. Modern RU
  implementations remain in use for surviving feature types other than those
  explicitly restored above.
* Legacy carving-mask AIR placement uses the unified modern carving mask.
  LIQUID placement is empty: none of the original 50 biome definitions had
  liquid carvers, so their separate historical liquid masks were empty.
* Legacy block-tag members retired outside the imported content closure are
  optional; the port does not recreate unrelated RU content.
* Modern biome climate/spawn defaults are retained except where Expansion
  intentionally changed the old vanilla baseline. Legacy visual effects
  are converted to the modern biome attributes schema.

This is a behavioral restoration, not a promise of identical chunks between
Minecraft versions: vanilla terrain, surviving RU implementations and global
feature ordering changed upstream.

## Developer checks

```sh
./gradlew -I scripts/qa.gradle qaJar
```

The QA JAR is separate from the release mod. Run it only in a disposable
dedicated server with Expansion and RU, from `qa-server/` in this checkout.
It reads `../src/main/resources`, checks live registries and biome feature
lists, exercises restored plants and places representative legacy features.
It modifies terrain around (0, 180, 0), then shuts down the server.
The same QA JAR can be placed in `run/mods/` for `./gradlew runClient`: it
checks all restored block-state models and particle sprites and the five item
definitions, emits `EXPANSION_CLIENT_QA_PASS`, and closes the client. Remove
the QA JAR from `run/mods/` before normal interactive development.
Success is the explicit `EXPANSION_QA_PASS` log marker, not the process exit
code. Never install the QA JAR in a normal world.

Generated resources are committed. To regenerate, run
`python3 scripts/generate_resources.py` with the upstream extracted snapshots
available at the paths in the script. See SOURCE_PROVENANCE.md for origins
and licensing metadata.
