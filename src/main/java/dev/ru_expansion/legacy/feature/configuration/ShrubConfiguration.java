// Ported from the user-provided RU source snapshot 1252f374. See SOURCE_PROVENANCE.md.
package dev.ru_expansion.legacy.feature.configuration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class ShrubConfiguration implements FeatureConfiguration {
    public static final Codec<ShrubConfiguration> CODEC = RecordCodecBuilder.create((codec) -> {
        return codec.group(BlockStateProvider.CODEC.fieldOf("sapling_provider").forGetter((DoubleTallSaplingBlock) -> {
            return DoubleTallSaplingBlock.saplingProvider;
        })).apply(codec, ShrubConfiguration::new);
    });

    public final BlockStateProvider saplingProvider;

    public ShrubConfiguration(BlockStateProvider tallSapling) {
        this.saplingProvider = tallSapling;
    }
}
