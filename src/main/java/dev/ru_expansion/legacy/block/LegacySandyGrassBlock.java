package dev.ru_expansion.legacy.block;
import com.mojang.serialization.MapCodec;
import dev.ru_expansion.legacy.RuTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
public class LegacySandyGrassBlock extends VegetationBlock implements BonemealableBlock, LegacyPlantFlammability {
 public static final MapCodec<LegacySandyGrassBlock> CODEC=simpleCodec(LegacySandyGrassBlock::new);
 public static final BooleanProperty IS_RED=BooleanProperty.create("is_red");
 public LegacySandyGrassBlock(Properties props){super(props);registerDefaultState(defaultBlockState().setValue(IS_RED,false));}
 protected MapCodec<? extends VegetationBlock> codec(){return CODEC;}
 protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(IS_RED);}
 protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Block.box(2,0,2,14,13,14);}
 protected boolean mayPlaceOn(BlockState s,BlockGetter l,BlockPos p){return s.is(RuTags.SANDY_PLANT_CAN_SURVIVE_ON);}
 private static boolean red(BlockState s){
  if(s.is(Blocks.RED_SAND)||s.is(Blocks.RED_SANDSTONE)) return true;
  for(String tag:new String[]{"red_sandstone","sandstone/red","red_sand","sand/red"})
   if(s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,Identifier.fromNamespaceAndPath("c",tag)))) return true;
  return false;
 }
 public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(IS_RED,red(c.getLevel().getBlockState(c.getClickedPos().below())));}
 protected BlockState updateShape(BlockState s,LevelReader l,ScheduledTickAccess t,BlockPos p,Direction dir,BlockPos np,BlockState ns,RandomSource r){
  return super.updateShape(s.setValue(IS_RED,red(l.getBlockState(p.below()))),l,t,p,dir,np,ns,r);
 }
 public boolean isValidBonemealTarget(LevelReader l,BlockPos p,BlockState s){return true;}
 public boolean isBonemealSuccess(Level l,RandomSource r,BlockPos p,BlockState s){return true;}
 public void performBonemeal(ServerLevel l,RandomSource r,BlockPos p,BlockState s){
  String id=s.getValue(IS_RED)?"tall_red_sandy_grass":"tall_sandy_grass";
  BlockState tall=BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("regions_unexplored",id)).defaultBlockState();
  if(tall.canSurvive(l,p)&&l.isEmptyBlock(p.above())) DoublePlantBlock.placeAt(l,tall,p,2);
 }
}
