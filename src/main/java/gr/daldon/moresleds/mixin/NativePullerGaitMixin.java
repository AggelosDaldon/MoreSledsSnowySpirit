package gr.daldon.moresleds.mixin;
import net.mehvahdjukaar.snowyspirit.common.entity.SledEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Cap the upstream vanilla WalkAnimationState for every sled puller,
 * including other modded animals that use vanilla's walk animation. */
@Mixin(value=SledEntity.class,remap=false)
public abstract class NativePullerGaitMixin {
    @ModifyArg(method="updatePullerAnimations()V",
        at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/WalkAnimationState;m_267566_(FF)V",remap=false),
        index=0,remap=false)
    private float moresleds$capStride(float requested) {
        return Float.isFinite(requested)?Math.max(0,Math.min(.57f,requested)):0;
    }
}
