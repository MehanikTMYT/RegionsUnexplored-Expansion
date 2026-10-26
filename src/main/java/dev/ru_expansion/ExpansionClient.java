package dev.ru_expansion;
import java.util.List;
import dev.ru_expansion.legacy.RuBlocks;
import net.minecraft.client.color.block.BlockTintSources;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
@Mod(value="ru_expansion",dist=Dist.CLIENT)
public final class ExpansionClient {
 public ExpansionClient(IEventBus bus){bus.addListener(ExpansionClient::colors);}
 private static void colors(RegisterColorHandlersEvent.BlockTintSources event){
  event.register(List.of(BlockTintSources.grass()),RuBlocks.MEDIUM_GRASS.get(),RuBlocks.STONE_BUD.get());
 }
}
