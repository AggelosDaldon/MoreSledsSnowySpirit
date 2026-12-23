package gr.daldon.moresleds.client;
import gr.daldon.moresleds.MoreSleds;
import net.mehvahdjukaar.snowyspirit.client.SledEntityRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=MoreSleds.ID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ClientSetup {
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(MoreSleds.EXPEDITION.get(), SledEntityRenderer::new);
        e.registerEntityRenderer(MoreSleds.PASSENGER.get(), SledEntityRenderer::new);
    }
}
