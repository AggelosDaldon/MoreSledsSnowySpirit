package gr.daldon.moresleds;

import net.mehvahdjukaar.snowyspirit.common.entity.SledEntity;
import net.mehvahdjukaar.snowyspirit.common.entity.ContainerHolderEntity;
import net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.*;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

/** Separate registration, with the original Snowy Spirit physics, hitch and networking. */
public final class ExpeditionSled extends SledEntity {
    // -1 is bare wood; colors are independently synchronized and persisted.
    private static final EntityDataAccessor<Integer> LEFT = SynchedEntityData.m_135353_(ExpeditionSled.class, EntityDataSerializers.f_135028_);
    private static final EntityDataAccessor<Integer> RIGHT = SynchedEntityData.m_135353_(ExpeditionSled.class, EntityDataSerializers.f_135028_);
    private final SimpleContainer cargo = new SimpleContainer(27) {
        @Override public boolean m_6542_(Player player) {
            return !ExpeditionSled.this.m_213877_() && player.m_20280_(ExpeditionSled.this) < 64;
        }
    };
    public ExpeditionSled(EntityType<? extends ExpeditionSled> type, Level level) { super(type, level); }
    @Override protected void m_8097_() {
        super.m_8097_(); f_19804_.m_135372_(LEFT,-1); f_19804_.m_135372_(RIGHT,-1);
    }
    private static int valid(int id) { return id >= 0 && id < 16 ? id : -1; }
    public int blanket(int seat) { return f_19804_.m_135370_(seat==0?LEFT:RIGHT); }
    private void blanket(int seat,int color) { f_19804_.m_135381_(seat==0?LEFT:RIGHT,valid(color)); }
    @Override public Item getSledItem() { return MoreSleds.EXPEDITION_ITEM.get(); }
    @Override public ContainerHolderEntity tryAddingChest(ItemStack stack) { return null; } // integrated chest, no duplicate holder
    @Override protected boolean m_7310_(Entity passenger) {
        if (m_204029_(FluidTags.f_13131_)) return false;
        int people=0, animals=0;
        for (Entity p:m_20197_()) { if(p instanceof Player) people++; else animals++; }
        if (passenger instanceof Player) return people<2;
        return passenger instanceof Animal && passenger.m_6095_().m_204039_(net.mehvahdjukaar.snowyspirit.reg.ModTags.WOLVES) && animals==0 && !hasPuller();
    }
    @Override public LivingEntity m_6688_() {
        for (Entity e:m_20197_()) if(e instanceof Player p) return p;
        return null;
    }
    @Override public double m_6048_(){return 0.83+getAdditionalY();}
    @Override protected void m_19956_(Entity passenger, Entity.MoveFunction move) {
        if (!(passenger instanceof Player) || !m_20363_(passenger)) { super.m_19956_(passenger,move); return; }
        int index=0;
        for(Entity e:m_20197_()) { if(e==passenger) break; if(e instanceof Player) index++; }
        // +z is forward at yaw zero, separate side-by-side seats.
        Vec3 offset = new Vec3(index==0 ? -0.50 : 0.50, 0, 0.13).m_82524_((float)Math.toRadians(-m_146908_()));
        move.m_20372_(passenger,m_20185_()+offset.f_82479_,m_20186_()+m_6048_()+passenger.m_6049_(),m_20189_()+offset.f_82481_);
        clampRotation(passenger);
    }
    private int nearestSeat(Player player) {
        double dyaw=Math.toRadians(m_146908_());
        double localX=(player.m_20185_()-m_20185_())*Math.cos(dyaw)+(player.m_20189_()-m_20189_())*Math.sin(dyaw);
        return localX<0?0:1;
    }
    @Override public InteractionResult m_6096_(Player player,InteractionHand hand) {
        ItemStack held=player.m_21120_(hand);
        Level level=m_9236_();
        if (held.m_204117_(ItemTags.f_215867_)) {
            DyeColor color=BlocksColorAPI.getColor(held.m_41720_());
            if(color==null) return InteractionResult.PASS;
            int seat=nearestSeat(player);
            if(blanket(seat)!=-1) seat=1-seat;
            if(blanket(seat)!=-1) return InteractionResult.PASS;
            if(!level.f_46443_) { blanket(seat,color.m_41060_()); if(!player.m_150110_().f_35937_) held.m_41774_(1); }
            return InteractionResult.m_19078_(level.f_46443_);
        }
        // Sneak-use opens the integrated 27-slot storage; use without sneak hitches or boards.
        if(player.m_6144_()) {
            if(!level.f_46443_) player.m_5893_(new SimpleMenuProvider((id,inv,p)->ChestMenu.m_39237_(id,inv,cargo),Component.m_237115_("container.moresleds.expedition")));
            return InteractionResult.m_19078_(level.f_46443_);
        }
        return super.m_6096_(player,hand);
    }
    @Override protected void m_7380_(CompoundTag nbt) {
        super.m_7380_(nbt);
        nbt.m_128405_("BlanketLeft",blanket(0)); nbt.m_128405_("BlanketRight",blanket(1));
        CompoundTag inventory=new CompoundTag();
        for(int i=0;i<27;i++) if(!cargo.m_8020_(i).m_41619_()) inventory.m_128365_("Slot"+i,cargo.m_8020_(i).m_41739_(new CompoundTag()));
        nbt.m_128365_("ExpeditionCargo",inventory);
    }
    @Override protected void m_7378_(CompoundTag nbt) {
        super.m_7378_(nbt);
        blanket(0,nbt.m_128425_("BlanketLeft",99)?nbt.m_128451_("BlanketLeft"):-1);
        blanket(1,nbt.m_128425_("BlanketRight",99)?nbt.m_128451_("BlanketRight"):-1);
        CompoundTag inv=nbt.m_128469_("ExpeditionCargo");
        for(int i=0;i<27;i++) cargo.m_6836_(i,inv.m_128425_("Slot"+i,10)?ItemStack.m_41712_(inv.m_128469_("Slot"+i)):ItemStack.f_41583_);
    }
    @Override public void m_142687_(Entity.RemovalReason reason) {
        if(!m_9236_().f_46443_ && reason.m_146965_() && !m_213877_() && m_9236_().m_46469_().m_46207_(GameRules.f_46137_)) {
            Containers.m_18998_(m_9236_(),this,cargo);
            for(int i=0;i<2;i++) if(blanket(i)>=0) {
                Item carpet=ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft",DyeColor.m_41053_(blanket(i)).m_41065_()+"_carpet"));
                if(carpet!=null)m_19983_(new ItemStack(carpet));
                blanket(i,-1);
            }
        }
        super.m_142687_(reason);
    }
    public boolean lanternOn() { long time=Math.floorMod(m_9236_().m_46468_(),24000L); return time>=12500 && time<23500; }
}
