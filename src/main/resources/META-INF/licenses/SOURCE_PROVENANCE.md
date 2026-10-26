# Source provenance

This local port combines material from several upstream versions. It does not
relicense upstream material.

* Expansion 1.0.1 for Minecraft 1.21.1, by DropoutGuy: original biome designs,
  configured/placed features, icon and metadata. The supplied JAR declares MIT.
* Regions Unexplored 0.5.6.1 for Minecraft 1.21.1, by UHQ_Games and
  KirboSoftware: legacy worldgen data, block models, textures and loot tables.
* Legacy RU Java implementations come from the local RegionsUnexplored git
  commit 1252f374ba454f895913b253f83143e8868cd72f (2025-01-01),
  common/src/main/java/net/regions_unexplored. Classes in
  dev.ru_expansion.legacy preserve those algorithms with API adaptations.
  The historical checkout declares ARR and contains no LICENSE file.
  The current RU repository's later MIT license is not asserted to apply
  retroactively to this snapshot.
* Minecraft 1.20.1, 1.21.1 and 26.1.2 data: vanilla biome baselines and the
  handful of removed configured/placed features needed by Expansion.
* RU 0.7.0+beta4: current biome feature ordering and Lithostitched modifier
  definitions used to prevent duplicate vegetation in Expansion's biomes.

This work is a local compatibility port of the supplied workspace materials.
Upstream rights and attributions remain applicable; no blanket MIT claim is
made for the combined artifact.

Input JAR SHA-256 values are recorded in port-input/source-hashes.json.
Frozen legacy feature data and original biome definitions are in port-input.
The generator additionally reads extracted upstream data from
/root/home/scratch/ru-expansion; these external snapshots are not needed to
build the checked-in generated resources.
