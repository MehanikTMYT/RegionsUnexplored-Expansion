# Port validation — 2026-10-26

Environment: NL, Java 25, Minecraft 26.1.2, NeoForge 26.1.2.122,
RU 0.7.0+beta4 fleet.1 (bundled Apollib 1.2.0, Lithostitched 1.8.1).

* Gradle build and separate qaJar build: passed.
* Fresh dedicated world, seed 8675309: startup, spawn generation and clean
  shutdown passed. EXPANSION_QA_PASS checks=884.
* Live checks cover 227 feature registrations, all 50 biome feature lists
  across 11 generation steps, five restored plants (survival, shears loot,
  composting, flammability), bonemeal conversion, nine actual feature
  placements with non-air output, and both cattail variants' waterlogged
  lower/upper halves.
* Client under Xvfb/llvmpipe: EXPANSION_CLIENT_QA_PASS checks=17, clean exit.
  All six restored block states have baked models and their own particle
  sprites; all five item definitions load. No missing model/texture warnings.
* Resource generation was checked for stable output under different Python
  hash seeds. Git whitespace checks passed.
* The QA classes and QA mod descriptor are not in the release JAR.

The upstream RU dedicated-client mixin warning and ocelot spawn-category
warnings remain. The environment also logs the Netty optional kqueue probe
on Linux. None prevent startup or the explicit QA assertions.

Full build/client/server logs, tested JAR and SHA256SUMS are preserved on NL
at /root/home/scratch/ru-expansion/port-validation/.
The test JAR was removed from run/mods after validation so normal client
launches will not immediately exit.

These are startup/resource and focused runtime regression checks. They do
not establish identical terrain across Minecraft versions or compatibility
with every third-party worldgen mod; see README.md for intentional port
adaptations.
