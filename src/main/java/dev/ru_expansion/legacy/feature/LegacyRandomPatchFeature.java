package dev.ru_expansion.legacy.feature;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
/** Historical triangular-offset random patches, including the former flower feature. */
public final class LegacyRandomPatchFeature extends Feature<LegacyRandomPatchFeature.Config> {
 public record Config(int tries,int xzSpread,int ySpread,Holder<PlacedFeature> feature) implements FeatureConfiguration {
  public static final Codec<Config> CODEC=RecordCodecBuilder.create(i->i.group(
   Codec.intRange(1,4096).fieldOf("tries").orElse(128).forGetter(Config::tries),
   Codec.intRange(0,64).fieldOf("xz_spread").orElse(7).forGetter(Config::xzSpread),
   Codec.intRange(0,64).fieldOf("y_spread").orElse(3).forGetter(Config::ySpread),
   PlacedFeature.CODEC.fieldOf("feature").forGetter(Config::feature)).apply(i,Config::new));
 }
 public LegacyRandomPatchFeature(){super(Config.CODEC);}
 public boolean place(FeaturePlaceContext<Config> c){
  var d=c.config();var random=c.random();var pos=c.origin().mutable();int successes=0;
  int xz=d.xzSpread()+1,y=d.ySpread()+1;
  for(int n=0;n<d.tries();n++){
   pos.setWithOffset(c.origin(),random.nextInt(xz)-random.nextInt(xz),random.nextInt(y)-random.nextInt(y),random.nextInt(xz)-random.nextInt(xz));
   if(d.feature().value().place(c.level(),c.chunkGenerator(),random,pos)) successes++;
  }
  return successes>0;
 }
}
