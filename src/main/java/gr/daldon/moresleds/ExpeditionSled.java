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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.animal.Fox;
import net.mehvahdjukaar.snowyspirit.configs.CommonConfigs;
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
    private static final EntityDataAccessor<Integer> OPEN = SynchedEntityData.m_135353_(ExpeditionSled.class, EntityDataSerializers.f_135028_);
    private final java.util.Set<java.util.UUID> viewers = new java.util.HashSet<>();
    private float lid, prevLid;
    public boolean hasCargo() { return m_6095_()==MoreSleds.EXPEDITION.get(); }
    @Override public void m_8119_() {
        super.m_8119_();
        if(m_9236_().f_46443_) {
            prevLid=lid;
            lid=Math.max(0,Math.min(1,lid+(f_19804_.m_135370_(OPEN)==1?.12f:-.12f)));
        }
    }
    public float lidProgress(float partial) { return prevLid+(lid-prevLid)*partial; }
    private final SimpleContainer cargo = new SimpleContainer(54) {
        @Override public boolean m_6542_(Player player) {
            return hasCargo() && !ExpeditionSled.this.m_213877_() && player.m_20280_(ExpeditionSled.this) < 64;
        }
        @Override public void m_5856_(Player p) {
            if(!m_9236_().f_46443_) { viewers.add(p.m_20148_()); f_19804_.m_135381_(OPEN,1); }
        }
        @Override public void m_5785_(Player p) {
            if(!m_9236_().f_46443_) { viewers.remove(p.m_20148_()); f_19804_.m_135381_(OPEN,viewers.isEmpty()?0:1); }
        }
    };
    public ExpeditionSled(EntityType<? extends ExpeditionSled> type, Level level) { super(type, level); }
    @Override protected void m_8097_() {
        super.m_8097_(); f_19804_.m_135372_(LEFT,-1); f_19804_.m_135372_(RIGHT,-1); f_19804_.m_135372_(OPEN,0);
    }
    private static int valid(int id) { return id >= 0 && id < 16 ? id : -1; }
    public int blanket(int seat) { return f_19804_.m_135370_(seat==0?LEFT:RIGHT); }
    private void blanket(int seat,int color) { f_19804_.m_135381_(seat==0?LEFT:RIGHT,valid(color)); }
    @Override public Item getSledItem() { return (hasCargo()?MoreSleds.EXPEDITION_ITEM:MoreSleds.PASSENGER_ITEM).get(); }
    @Override public ContainerHolderEntity tryAddingChest(ItemStack stack) { return null; } // integrated chest, no duplicate holder
    @Override protected boolean m_7310_(Entity passenger) {
        if (m_204029_(FluidTags.f_13131_)) return false;
        int people=0, animals=0;
        for (Entity p:m_20197_()) { if(p instanceof Player) people++; else animals++; }
        if (passenger instanceof Player) return people<2;
        return passenger instanceof Animal && passenger.m_6095_().m_204039_(net.mehvahdjukaar.snowyspirit.reg.ModTags.WOLVES) && animals<2 && passenger.m_20205_()<CommonConfigs.MAX_SLED_PULLER_SIZE.get();
    }
    @Override public LivingEntity m_6688_() {
        for (Entity e:m_20197_()) if(e instanceof Player p) return p;
        return null;
    }
    public int pullerCount() {
        int count=0;
        for(Entity e:m_20197_()) if(e instanceof Animal && e.m_6095_().m_204039_(net.mehvahdjukaar.snowyspirit.reg.ModTags.WOLVES)) count++;
        return count;
    }
    @Override public boolean isMyPuller(Entity e) {
        return e instanceof Animal && m_20363_(e) && e.m_6095_().m_204039_(net.mehvahdjukaar.snowyspirit.reg.ModTags.WOLVES);
    }
    // Preserve the native primary field/index. The second puller is an ordinary
    // serialized passenger, rather than a second independent entity link.
    @Override public boolean tryConnectingPuller(Entity e) {
        if(!hasPuller() && pullerCount()==0) return super.tryConnectingPuller(e);
        if(!(e instanceof Animal dog) || !m_7310_(dog) || m_20363_(dog)) return false;
        if(m_9236_().f_46443_) return true;
        if(!dog.m_20329_(this) || !m_20363_(dog)) return false;
        dog.m_21455_(true,false);
        dog.m_20331_(true);
        return true;
    }
    @Override public void updatePuller() {
        super.updatePuller();
        if(!m_9236_().f_46443_ && !hasPuller()) {
            for(Entity e:m_20197_()) if(isMyPuller(e) && !e.m_213877_()) {
                setPullerIndex(m_20197_().indexOf(e));
                super.updatePuller();
                break;
            }
        }
        if(!m_9236_().f_46443_) for(Entity e:m_20197_())if(isMyPuller(e))e.m_20331_(true);
    }
    @Override protected void m_20351_(Entity passenger) {
        super.m_20351_(passenger);
        if(!m_9236_().f_46443_) {
            if(passenger instanceof Animal)passenger.m_20331_(false);
            if(passenger instanceof TamableAnimal dog) dog.m_21837_(false);
            if(passenger instanceof Fox fox) fox.m_28610_(false);
        }
    }
    public double pullerLane(Entity dog) {
        if(pullerCount()<2) return 0;
        Animal primary=getSledPuller();
        double lane=.52;
        if(primary!=null) for(Entity e:m_20197_())if(isMyPuller(e)&&e!=primary)
            lane=Math.max(lane,(primary.m_20205_()+e.m_20205_())/4.0+.07);
        if(primary!=null) return dog==primary ? lane : -lane;
        for(Entity e:m_20197_()) if(isMyPuller(e)) return dog==e ? .52 : -.52;
        return 0;
    }
    @Override public float m_5686_(float partial) {
        float nativePitch=super.m_5686_(partial);
        return nativePitch>0 ? nativePitch*.34f : nativePitch;
    }
    public double uphillAssist() {
        // Native pitch and projected slope are retained; only forward drive is boosted.
        return pullerCount()==2 && projectedPos!=null && projectedPos.f_82480_>.08
            ? 1+Math.min(.42,projectedPos.f_82480_*.65) : 1;
    }
    @Override public double m_6048_(){return .62+getAdditionalY();}
    @Override protected void m_19956_(Entity passenger, Entity.MoveFunction move) {
        if(!m_20363_(passenger)) return;
        float heading=(float)Math.toRadians(-m_146908_());
        if(isMyPuller(passenger) && pullerPos!=null) {
            Vec3 lane=new Vec3(pullerLane(passenger),0,0).m_82524_(heading);
            if(super.isMyPuller(passenger)) {
                super.m_19956_(passenger,(p,x,y,z)->move.m_20372_(p,x+lane.f_82479_,y,z+lane.f_82481_));
            } else if(passenger instanceof Animal dog) {
                dog.m_146922_(m_146908_()); dog.m_5618_(m_146908_()); dog.m_5616_(m_146908_());
                move.m_20372_(dog,m_20185_()+pullerPos.f_82479_+lane.f_82479_,m_20186_()+pullerPos.f_82480_,m_20189_()+pullerPos.f_82481_+lane.f_82481_);
                Animal first=getSledPuller();
                if(first!=null) {
                    dog.f_267362_.m_267771_(first.f_267362_.m_267731_());
                    dog.f_267362_.f_267358_=first.f_267362_.f_267358_;
                    dog.f_267362_.f_267406_=first.f_267362_.f_267406_;
                    boolean still=first.f_267362_.m_267731_()<.015f;
                    if(dog instanceof TamableAnimal tame && tame.m_21825_()!=still) tame.m_21837_(still);
                    if(dog instanceof Fox fox && fox.m_28555_()!=still) fox.m_28610_(still);
                }
            }
            return;
        }
        if(!(passenger instanceof Player)) {super.m_19956_(passenger,move);return;}
        int index=0;
        for(Entity e:m_20197_()) {if(e==passenger)break;if(e instanceof Player)index++;}
        double pitch=Math.toRadians(m_5686_(1));
        double y=.62+(blanket(index)>=0?.035:0),z=hasCargo()?.25:(index==0?.21875:-.8125);
        double x=hasCargo()?(index==0?.4375:-.4375):0;
        Vec3 offset=new Vec3(x,y*Math.cos(pitch)-z*Math.sin(pitch),y*Math.sin(pitch)+z*Math.cos(pitch)).m_82524_(heading);
        move.m_20372_(passenger,m_20185_()+offset.f_82479_,m_20186_()+getAdditionalY()+offset.f_82480_+passenger.m_6049_(),m_20189_()+offset.f_82481_);
        clampRotation(passenger);
    }
    private int nearestSeat(Player player) {
        double dyaw=Math.toRadians(m_146908_());
        double localX=(player.m_20185_()-m_20185_())*Math.cos(dyaw)+(player.m_20189_()-m_20189_())*Math.sin(dyaw);
        double localZ=-(player.m_20185_()-m_20185_())*Math.sin(dyaw)+(player.m_20189_()-m_20189_())*Math.cos(dyaw);
        return hasCargo()?(localX>=0?0:1):(localZ>=-.296875?0:1);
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
        if(player.m_6144_() && held.m_41720_()==ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft","shears"))) {
            int seat=nearestSeat(player);
            if(blanket(seat)<0) return InteractionResult.PASS;
            if(!level.f_46443_) { dropBlanket(seat); }
            return InteractionResult.m_19078_(level.f_46443_);
        }
        // Sneak-use opens the integrated 54-slot storage; use without sneak hitches or boards.
        if(hasCargo() && player.m_6144_()) {
            if(!level.f_46443_) player.m_5893_(new SimpleMenuProvider((id,inv,p)->ChestMenu.m_39246_(id,inv,cargo),Component.m_237115_("container.moresleds.expedition")));
            return InteractionResult.m_19078_(level.f_46443_);
        }
        if(hasPuller() && pullerCount()<2) {
            double x=player.m_20185_(),y=player.m_20186_(),z=player.m_20189_();
            for(Mob mob:level.m_45976_(Mob.class,new AABB(x-7,y-7,z-7,x+7,y+7,z+7))) {
                if(mob.m_21524_()!=player || !m_7310_(mob)) continue;
                boolean owned=mob instanceof TamableAnimal tame && tame.m_269323_()==player
                    || mob instanceof Fox fox && fox.m_28529_(player.m_20148_());
                if(owned && tryConnectingPuller(mob)) return InteractionResult.m_19078_(level.f_46443_);
            }
        }
        return super.m_6096_(player,hand);
    }
    @Override protected void m_7380_(CompoundTag nbt) {
        super.m_7380_(nbt);
        nbt.m_128405_("BlanketLeft",blanket(0)); nbt.m_128405_("BlanketRight",blanket(1));
        if(!hasCargo()) return;
        CompoundTag inventory=new CompoundTag();
        for(int i=0;i<54;i++) if(!cargo.m_8020_(i).m_41619_()) inventory.m_128365_("Slot"+i,cargo.m_8020_(i).m_41739_(new CompoundTag()));
        nbt.m_128365_("ExpeditionCargo",inventory);
    }
    @Override protected void m_7378_(CompoundTag nbt) {
        super.m_7378_(nbt);
        blanket(0,nbt.m_128425_("BlanketLeft",99)?nbt.m_128451_("BlanketLeft"):-1);
        blanket(1,nbt.m_128425_("BlanketRight",99)?nbt.m_128451_("BlanketRight"):-1);
        if(!hasCargo()) return;
        CompoundTag inv=nbt.m_128469_("ExpeditionCargo");
        for(int i=0;i<54;i++) cargo.m_6836_(i,inv.m_128425_("Slot"+i,10)?ItemStack.m_41712_(inv.m_128469_("Slot"+i)):ItemStack.f_41583_);
    }
    @Override public void m_142687_(Entity.RemovalReason reason) {
        if(!m_9236_().f_46443_ && reason.m_146965_() && !m_213877_() && m_9236_().m_46469_().m_46207_(GameRules.f_46137_)) {
            if(hasCargo()) Containers.m_18998_(m_9236_(),this,cargo);
            for(int i=0;i<2;i++) if(blanket(i)>=0) dropBlanket(i);
        }
        super.m_142687_(reason);
    }
    private void dropBlanket(int seat) {
        Item carpet=ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft",DyeColor.m_41053_(blanket(seat)).m_41065_()+"_carpet"));
        if(carpet!=null)m_19983_(new ItemStack(carpet));
        blanket(seat,-1);
    }
    public boolean lanternOn() { long time=Math.floorMod(m_9236_().m_46468_(),24000L); return time>=12500 && time<23500; }
}
