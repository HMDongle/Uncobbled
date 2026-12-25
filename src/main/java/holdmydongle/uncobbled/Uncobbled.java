package holdmydongle.uncobbled;

import com.cobblemon.mod.common.api.Priority;
import generations.gg.generations.core.generationscore.common.GenerationsCore;
import generations.gg.generations.core.generationscore.common.client.GenerationsCoreClient;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.ModelRegistry;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.Pipelines;
import generations.gg.generations.core.generationscore.common.config.Config;
import generations.gg.generations.core.generationscore.fabric.client.GenerationsCoreClientFabric;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;

import java.util.function.Consumer;

/** Starts the model renderer of Generations-Core without the rest of that mod. */
public final class Uncobbled implements ClientModInitializer {
    @Override public void onInitializeClient() {
        GenerationsCore.INSTANCE.setCONFIG(new Config());
        GenerationsCoreClient.INSTANCE.onInitialize(new GenerationsCoreClientFabric());
        Pipelines.REGISTER.subscribe(Priority.NORMAL, (Consumer<Pipelines.PipelineRegister>) Pipelines::initGenerationsPipelines);
        Hotkey.register();
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            ModelRegistry.init();
            Pipelines.onInitialize(client.method_1478());
        });
    }
}
