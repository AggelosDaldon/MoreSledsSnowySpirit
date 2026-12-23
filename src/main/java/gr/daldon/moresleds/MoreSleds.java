package gr.daldon.moresleds;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(MoreSleds.ID)
public final class MoreSleds {
    public static final String ID = "moresleds";
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final RegistryObject<EntityType<ExpeditionSled>> EXPEDITION = ENTITIES.register("expedition_sled",
        () -> EntityType.Builder.<ExpeditionSled>m_20704_(ExpeditionSled::new, MobCategory.MISC)
            .m_20699_(2.20f, 1.15f).m_20702_(10).m_20712_(ID+":expedition_sled"));
    public static final RegistryObject<Item> EXPEDITION_ITEM = ITEMS.register("expedition_sled",
        () -> new ExpeditionItem(new Item.Properties().m_41487_(1),true));
    public static final RegistryObject<EntityType<ExpeditionSled>> PASSENGER = ENTITIES.register("nordic_passenger_sled",
        () -> EntityType.Builder.<ExpeditionSled>m_20704_(ExpeditionSled::new, MobCategory.MISC)
            .m_20699_(1.40f, 1.15f).m_20702_(10).m_20712_(ID+":nordic_passenger_sled"));
    public static final RegistryObject<Item> PASSENGER_ITEM = ITEMS.register("nordic_passenger_sled",
        () -> new ExpeditionItem(new Item.Properties().m_41487_(1),false));
    public MoreSleds() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus); ITEMS.register(bus);
        bus.addListener(MoreSleds::creative);
    }
    private static void creative(net.minecraftforge.event.BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().m_135782_().toString().equals("minecraft:tools_and_utilities"))
            { event.accept(EXPEDITION_ITEM); event.accept(PASSENGER_ITEM); }
    }
}
