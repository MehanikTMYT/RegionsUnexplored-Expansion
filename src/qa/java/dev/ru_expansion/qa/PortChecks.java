package dev.ru_expansion.qa;
import java.nio.file.*;
import java.util.*;
import com.google.gson.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.util.RandomSource;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
@Mod("expansion_qa")
public final class PortChecks {
 static int checks;
 public PortChecks(){NeoForge.EVENT_BUS.addListener((ServerStartedEvent event)->{
  try{run(event.getServer().overworld());System.out.println("EXPANSION_QA_PASS checks="+checks);}
  catch(Throwable t){System.out.println("EXPANSION_QA_FAIL");t.printStackTrace();}
  finally{event.getServer().halt(false);}
 });}
 static void check(boolean ok,String label){checks++;if(!ok)throw new AssertionError(label);}
 static Identifier id(String s){return Identifier.parse(s);}
 static void run(ServerLevel level)throws Exception{
  Path root=Path.of("../src/main/resources");
  var cf=level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE);
  var pf=level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE);
  var biomes=level.registryAccess().lookupOrThrow(Registries.BIOME);
  for(String kind:new String[]{"configured_feature","placed_feature"}){
   Path dir=root.resolve("data/ru_expansion/worldgen/"+kind);
   try(var files=Files.walk(dir)){
    for(Path p:files.filter(x->x.toString().endsWith(".json")).toList()){
     String name="ru_expansion:"+dir.relativize(p).toString().replace(".json","");
     check((kind.equals("configured_feature")?cf.getValue(id(name)):pf.getValue(id(name)))!=null,name);
    }
   }
  }
  Path biomeDir=root.resolve("data/minecraft/worldgen/biome");
  try(var files=Files.list(biomeDir)){
   for(Path p:files.toList()){
    var expected=JsonParser.parseString(Files.readString(p)).getAsJsonObject().getAsJsonArray("features");
    var biome=biomes.getValue(id("minecraft:"+p.getFileName().toString().replace(".json","")));
    check(biome!=null,"biome "+p);
    var actual=biome.getGenerationSettings().features();
    for(int step=0;step<expected.size();step++){
     List<String> want=new ArrayList<>();
     for(var v:expected.get(step).getAsJsonArray())want.add(v.getAsString());
     List<String> got=actual.get(step).stream().map(h->h.unwrapKey().orElseThrow().identifier().toString()).toList();
     check(got.equals(want),"biome feature parity "+p.getFileName()+" step "+step+" actual="+got+" expected="+want);
    }
   }
  }
  var pos=new BlockPos(0,180,0);
  for(String name:new String[]{"medium_grass","sandy_grass","stone_bud","small_desert_shrub","dead_steppe_shrub"}){
   var block=BuiltInRegistries.BLOCK.getValue(id("ru_expansion:"+name));
   check(block!=null&&block!=Blocks.AIR,"block "+name);
   var compost=block.asItem().builtInRegistryHolder().getData(net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps.COMPOSTABLES);
   check(compost!=null&&Math.abs(compost.chance()-0.3f)<0.0001f,"compost "+name);
   check(block.defaultBlockState().getFlammability(level,pos,Direction.UP)==100,"flammability "+name);
   check(block.defaultBlockState().getFireSpreadSpeed(level,pos,Direction.UP)==60,"fire spread "+name);
   Block ground=name.equals("stone_bud")?Blocks.STONE:name.equals("medium_grass")?Blocks.GRASS_BLOCK:Blocks.SAND;
   level.setBlock(pos.below(),ground.defaultBlockState(),2);
   level.setBlock(pos,block.defaultBlockState(),2);
   check(block.defaultBlockState().canSurvive(level,pos),"survival "+name);
   var drops=Block.getDrops(block.defaultBlockState(),level,pos,null,null,new ItemStack(Items.SHEARS));
   check(drops.stream().anyMatch(s->s.is(block.asItem())),"shears drop "+name+" "+drops);
  }
  var medium=BuiltInRegistries.BLOCK.getValue(id("ru_expansion:medium_grass"));
  level.setBlock(pos.below(),Blocks.GRASS_BLOCK.defaultBlockState(),2);
  level.setBlock(pos,medium.defaultBlockState(),2);
  ((BonemealableBlock)medium).performBonemeal(level,RandomSource.create(1),pos,medium.defaultBlockState());
  check(level.getBlockState(pos).is(Blocks.SHORT_GRASS),"medium grass bonemeal");
  var sandy=BuiltInRegistries.BLOCK.getValue(id("ru_expansion:sandy_grass"));
  var red=dev.ru_expansion.legacy.block.LegacySandyGrassBlock.IS_RED;
  level.setBlock(pos.below(),Blocks.RED_SAND.defaultBlockState(),2);
  var redstate=sandy.defaultBlockState().setValue(red,true);
  level.setBlock(pos,redstate,2);level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),2);
  ((BonemealableBlock)sandy).performBonemeal(level,RandomSource.create(2),pos,redstate);
  check(level.getBlockState(pos).is(BuiltInRegistries.BLOCK.getValue(id("regions_unexplored:tall_red_sandy_grass"))),"red sandy bonemeal");
  check(level.getBlockState(pos.above()).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.UPPER,"red sandy upper half");
  for(String name:new String[]{"birch_shrub_mix","fallen_birch_tree","fallen_snow_pine_tree","dead_tree_shrub_short","legacy/ru/pine_tree","legacy/ru/rock","legacy/ru/big_blue_magnolia_tree","legacy/ru/big_willow_tree","patch_plains_vegetation"}){
   for(int x=-15;x<=15;x++)for(int z=-15;z<=15;z++){
    for(int y=180;y<=213;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
    level.setBlock(new BlockPos(x,179,z),Blocks.GRASS_BLOCK.defaultBlockState(),2);
    for(int y=174;y<179;y++)level.setBlock(new BlockPos(x,y,z),Blocks.DIRT.defaultBlockState(),2);
   }
   boolean placed=cf.getValue(id("ru_expansion:"+name)).place(level,level.getChunkSource().getGenerator(),RandomSource.create(42),pos);
   check(placed,"actual feature placement "+name);
   int changed=0;
   for(int x=-15;x<=15;x++)for(int z=-15;z<=15;z++)for(int y=180;y<=213;y++)
    if(!level.getBlockState(new BlockPos(x,y,z)).isAir())changed++;
   check(changed>0,"feature produced blocks "+name);
  }
  var cattail=BuiltInRegistries.BLOCK.getValue(id("regions_unexplored:cattail"));
  for(boolean fen:new boolean[]{true,false}){
   level.setBlock(pos.below(),Blocks.DIRT.defaultBlockState(),2);
   level.setBlock(pos,Blocks.WATER.defaultBlockState(),2);
   level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),2);
   if(fen)new dev.ru_expansion.legacy.feature.FenCattailFeature(net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC).placeCattail(level,pos);
   else new dev.ru_expansion.legacy.feature.WaterCattailFeature(net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC).placeCattail(level,pos);
   check(level.getBlockState(pos).is(cattail),"cattail lower "+fen);
   check(level.getBlockState(pos).getValue(BlockStateProperties.WATERLOGGED),"cattail waterlogged "+fen);
   check(level.getBlockState(pos.above()).is(cattail)&&level.getBlockState(pos.above()).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)==DoubleBlockHalf.UPPER,"cattail upper "+fen);
  }
 }
}
