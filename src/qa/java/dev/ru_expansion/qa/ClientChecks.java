package dev.ru_expansion.qa;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Resource-loading smoke check; installed only in disposable QA runs. */
@Mod(value = "expansion_qa", dist = Dist.CLIENT)
public final class ClientChecks {
    private int ticks;
    public ClientChecks() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            if (++ticks != 20) return;
            Minecraft mc = Minecraft.getInstance();
            try {
                int checks = 0;
                var models = mc.getModelManager().getBlockStateModelSet();
                for (String name : new String[]{"medium_grass", "sandy_grass", "stone_bud", "small_desert_shrub", "dead_steppe_shrub"}) {
                    var id = Identifier.fromNamespaceAndPath("ru_expansion", name);
                    var block = BuiltInRegistries.BLOCK.getValue(id);
                    for (var state : block.getStateDefinition().getPossibleStates()) {
                        var model = models.get(state);
                        if (model == models.missingModel()) throw new AssertionError("Missing model: " + state);
                        if (!model.particleMaterial().sprite().contents().name().getNamespace().equals("ru_expansion"))
                            throw new AssertionError("Missing sprite: " + state);
                        checks += 2;
                    }
                    if (mc.getResourceManager().getResource(Identifier.fromNamespaceAndPath("ru_expansion", "items/" + name + ".json")).isEmpty())
                        throw new AssertionError("Missing item definition: " + name);
                    mc.getModelManager().getItemModel(id);
                    checks++;
                }
                System.out.println("EXPANSION_CLIENT_QA_PASS checks=" + checks);
            } catch (Throwable t) {
                System.out.println("EXPANSION_CLIENT_QA_FAIL");
                t.printStackTrace();
            } finally {
                mc.stop();
            }
        });
    }
}
