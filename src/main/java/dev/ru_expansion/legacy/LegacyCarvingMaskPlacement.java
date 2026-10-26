package dev.ru_expansion.legacy;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.*;
import java.util.stream.Stream;
public final class LegacyCarvingMaskPlacement extends PlacementModifier {
 public static final MapCodec<LegacyCarvingMaskPlacement> CODEC=Codec.STRING.fieldOf("step").xmap(LegacyCarvingMaskPlacement::new,p->p.step);
 public static final PlacementModifierType<LegacyCarvingMaskPlacement> TYPE=()->CODEC;
 private final String step;
 public LegacyCarvingMaskPlacement(String step){
  if(!step.equals("air")&&!step.equals("liquid")) throw new IllegalArgumentException(step);
  this.step=step;
 }
 public Stream<BlockPos> getPositions(PlacementContext c,RandomSource r,BlockPos p){
  // The addon never declared liquid carvers. Preserve the empty historical liquid mask.
  return step.equals("liquid")?Stream.empty():c.getCarvingMask(new ChunkPos(p.getX() >> 4, p.getZ() >> 4)).stream(new ChunkPos(p.getX() >> 4, p.getZ() >> 4));
 }
 public PlacementModifierType<?> type(){return TYPE;}
}
