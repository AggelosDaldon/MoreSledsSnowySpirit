package gr.daldon.moresleds.mixin;
import gr.daldon.moresleds.ExpeditionSled;
import net.mehvahdjukaar.snowyspirit.common.entity.SledEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Scale the native forward acceleration, not the accumulated velocity.
 * Only Expedition and only positive forward drive on an actual uphill slope. */
@Mixin(value=SledEntity.class,remap=false)
public abstract class ExpeditionDriveMixin {
    @Redirect(method="controlSled()V",at=@At(value="INVOKE",target="Lnet/minecraft/world/phys/Vec3;m_82520_(DDD)Lnet/minecraft/world/phys/Vec3;",remap=false),remap=false)
    private Vec3 moresleds$twoDogDrive(Vec3 velocity,double x,double y,double z) {
        if((Object)this instanceof ExpeditionSled sled) {
            double yaw=Math.toRadians(sled.m_146908_());
            if(-x*Math.sin(yaw)+z*Math.cos(yaw)>0) {
                double assist=sled.uphillAssist();
                x*=assist;z*=assist;
            }
        }
        return velocity.m_82520_(x,y,z);
    }
}
