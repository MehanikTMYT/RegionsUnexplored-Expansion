package dev.ru_expansion;
import dev.ru_expansion.legacy.block.*;
import dev.ru_expansion.legacy.feature.*;
import dev.ru_expansion.legacy.feature.tree.PineTreeFeature;
import dev.ru_expansion.legacy.feature.configuration.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.*;
@Mod("ru_expansion")
public final class Expansion {
 public static final DeferredRegister<net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType<?>> FOLIAGE=DeferredRegister.create(Registries.FOLIAGE_PLACER_TYPE,"ru_expansion");
 public static final DeferredRegister<net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<?>> DECORATORS=DeferredRegister.create(Registries.TREE_DECORATOR_TYPE,"ru_expansion");
 public static final DeferredRegister<net.minecraft.world.level.levelgen.placement.PlacementModifierType<?>> PLACEMENT=DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE,"ru_expansion");
 public static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks("ru_expansion");
 public static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("ru_expansion");
 public static final DeferredRegister<Feature<?>> FEATURES=DeferredRegister.create(Registries.FEATURE,"ru_expansion");
 static {
  FOLIAGE.register("sakura",()->dev.ru_expansion.legacy.foliageplacers.SakuraFoliagePlacer.SAKURA_FOLIAGE_PLACER);
  FOLIAGE.register("willow",()->dev.ru_expansion.legacy.foliageplacers.WillowFoliagePlacer.WILLOW_FOLIAGE_PLACER);
  DECORATORS.register("chance_willow_trunk",()->dev.ru_expansion.legacy.treedecorators.ChanceWillowTrunkDecorator.CHANCE_WILLOW_TRUNK_DECORATOR);
  PLACEMENT.register("carving_mask",()->dev.ru_expansion.legacy.LegacyCarvingMaskPlacement.TYPE);
  FEATURES.register("random_patch",LegacyRandomPatchFeature::new);
  FEATURES.register("rock",()->new RockFeature(NoneFeatureConfiguration.CODEC));
  FEATURES.register("tree_shrub",()->new dev.ru_expansion.legacy.feature.tree.TreeShrubFeature(RuTreeConfiguration.CODEC));
  var medium=BLOCKS.registerBlock("medium_grass",RuPlantBlock::new,()->BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS));
  var sandy=BLOCKS.registerBlock("sandy_grass",LegacySandyGrassBlock::new,()->BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS));
  var stone=BLOCKS.registerBlock("stone_bud",RuStonePlantBlock::new,()->BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS));
  var small=BLOCKS.registerBlock("small_desert_shrub",DeadShrubBlock::new,()->BlockBehaviour.Properties.ofFullCopy(Blocks.DEAD_BUSH));
  var dead=BLOCKS.registerBlock("dead_steppe_shrub",DeadShrubBlock::new,()->BlockBehaviour.Properties.ofFullCopy(Blocks.DEAD_BUSH).offsetType(BlockBehaviour.OffsetType.XZ));
  ITEMS.registerSimpleBlockItem(medium);ITEMS.registerSimpleBlockItem(sandy);ITEMS.registerSimpleBlockItem(stone);
  ITEMS.registerSimpleBlockItem(small);ITEMS.registerSimpleBlockItem(dead);
  FEATURES.register("shrub",()->new ShrubFeature(ShrubConfiguration.CODEC));
  FEATURES.register("fallen_blob_tree",()->new FallenBlobTreeFeature(FallenTreeConfiguration.CODEC));
  FEATURES.register("fallen_snow_tree",()->new FallenSnowTreeFeature(FallenTreeConfiguration.CODEC));
  FEATURES.register("pine_tree",()->new PineTreeFeature(RuTreeConfiguration.CODEC));
  FEATURES.register("fen_cattail",()->new FenCattailFeature(NoneFeatureConfiguration.CODEC));
  FEATURES.register("water_cattail",()->new WaterCattailFeature(NoneFeatureConfiguration.CODEC));
 }
 private static void creative(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event) {
  if (event.getTab() == net.regions_unexplored.registry.RUCreativeModeTabs.MAIN.get()
      || event.getTabKey().equals(net.minecraft.world.item.CreativeModeTabs.NATURAL_BLOCKS)) {
   for (var item : ITEMS.getEntries()) event.accept(item.get());
  }
 }
 public Expansion(IEventBus bus){bus.addListener(Expansion::creative);BLOCKS.register(bus);ITEMS.register(bus);FEATURES.register(bus);FOLIAGE.register(bus);DECORATORS.register(bus);PLACEMENT.register(bus);}
}
