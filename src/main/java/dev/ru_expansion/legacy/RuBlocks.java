package dev.ru_expansion.legacy;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
public final class RuBlocks {
 public static final Supplier<Block> ALPHA_GRASS_BLOCK = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("regions_unexplored:alpha_grass_block"));
 public static final Supplier<Block> CATTAIL = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("regions_unexplored:cattail"));
 public static final Supplier<Block> DEAD_STEPPE_SHRUB = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("ru_expansion:dead_steppe_shrub"));
 public static final Supplier<Block> MEDIUM_GRASS = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("ru_expansion:medium_grass"));
 public static final Supplier<Block> PEAT_DIRT = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("regions_unexplored:peat_dirt"));
 public static final Supplier<Block> PEAT_GRASS_BLOCK = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("regions_unexplored:peat_grass_block"));
 public static final Supplier<Block> SANDY_GRASS = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("ru_expansion:sandy_grass"));
 public static final Supplier<Block> SILT_DIRT = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("regions_unexplored:silt_dirt"));
 public static final Supplier<Block> SILT_GRASS_BLOCK = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("regions_unexplored:silt_grass_block"));
 public static final Supplier<Block> SMALL_DESERT_SHRUB = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("ru_expansion:small_desert_shrub"));
 public static final Supplier<Block> STEPPE_GRASS = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("regions_unexplored:steppe_grass"));
 public static final Supplier<Block> STEPPE_SHRUB = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("ru_expansion:dead_steppe_shrub"));
 public static final Supplier<Block> STEPPE_TALL_GRASS = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("regions_unexplored:steppe_tall_grass"));
 public static final Supplier<Block> STONE_BUD = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("ru_expansion:stone_bud"));
 public static final Supplier<Block> WILLOW_LOG = () -> BuiltInRegistries.BLOCK.getValue(Identifier.parse("regions_unexplored:willow_log"));
}
