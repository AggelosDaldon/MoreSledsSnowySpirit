package gr.daldon.moresleds;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;

public final class ExpeditionItem extends Item {
    private final boolean cargo;
    public ExpeditionItem(Properties properties,boolean cargo) { super(properties); this.cargo=cargo; }
    @Override public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        var hit = m_41435_(level, player, ClipContext.Fluid.NONE);
        if (hit.m_6662_() != HitResult.Type.BLOCK) return InteractionResultHolder.m_19098_(stack);
        var at = hit.m_82450_();
        ExpeditionSled sled = new ExpeditionSled((cargo?MoreSleds.EXPEDITION:MoreSleds.PASSENGER).get(), level);
        sled.m_6034_(at.f_82479_, at.f_82480_, at.f_82481_);
        sled.m_146922_(player.m_146908_());
        sled.setWoodType(WoodTypeRegistry.fromNBT("minecraft:spruce"));
        if (!level.m_45756_(sled,sled.m_20191_())) return InteractionResultHolder.m_19100_(stack);
        if (!level.f_46443_) {
            if (!level.m_7967_(sled)) return InteractionResultHolder.m_19100_(stack);
            if (!player.m_150110_().f_35937_) stack.m_41774_(1);
        }
        return InteractionResultHolder.m_19092_(stack,level.f_46443_);
    }
}
