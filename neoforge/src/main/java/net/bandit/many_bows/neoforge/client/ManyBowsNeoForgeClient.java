package net.bandit.many_bows.neoforge.client;

import net.bandit.many_bows.ManyBowsMod;
import net.bandit.many_bows.client.ManyBowsClient;
import net.bandit.many_bows.neoforge.client.curio.LanternCurioRenderer;
import net.bandit.many_bows.registry.ItemRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import top.theillusivec4.curios.api.client.ICurioRenderer;

@EventBusSubscriber(modid = ManyBowsMod.MOD_ID, value = Dist.CLIENT)
public final class ManyBowsNeoForgeClient {

    private ManyBowsNeoForgeClient() {
    }

    @SubscribeEvent
    public static void clientSetup(final FMLClientSetupEvent event) {
        // Architectury performs the entity renderer registration for both loaders.
        ManyBowsClient.init();

        event.enqueueWork(() -> {
            ICurioRenderer.register(ItemRegistry.SOUL_LANTERN.get(), LanternCurioRenderer::new);
            ICurioRenderer.register(ItemRegistry.CURSED_LANTERN.get(), LanternCurioRenderer::new);
        });
    }
}
