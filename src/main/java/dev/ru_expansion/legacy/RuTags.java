package dev.ru_expansion.legacy;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
public final class RuTags {
 public static final TagKey<Block> REPLACEABLE_BLOCKS = TagKey.create(Registries.BLOCK, Identifier.parse("ru_expansion:legacy/replaceable_blocks"));
 public static final TagKey<Block> TREE_GRASS_REPLACEABLES = TagKey.create(Registries.BLOCK, Identifier.parse("ru_expansion:legacy/tree_grass_replaceables"));
 public static final TagKey<Block> CATTAIL_CAN_SURVIVE_ON = TagKey.create(Registries.BLOCK, Identifier.parse("ru_expansion:legacy/cattail_can_survive_on"));
 public static final TagKey<Block> SANDY_PLANT_CAN_SURVIVE_ON = TagKey.create(Registries.BLOCK, Identifier.parse("ru_expansion:legacy/sandy_plant_can_survive_on"));
 public static final TagKey<Block> STONE_PLANT_CAN_SURVIVE_ON = TagKey.create(Registries.BLOCK, Identifier.parse("ru_expansion:legacy/stone_plant_can_survive_on"));
}
