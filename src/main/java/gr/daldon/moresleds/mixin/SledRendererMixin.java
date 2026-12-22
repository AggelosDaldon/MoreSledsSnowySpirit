package gr.daldon.moresleds.mixin;
import gr.daldon.moresleds.ExpeditionSled;
import gr.daldon.moresleds.client.ExpeditionModel;
import net.mehvahdjukaar.snowyspirit.common.entity.SledEntity;
import net.mehvahdjukaar.snowyspirit.client.*;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=SledEntityRenderer.class,remap=false)
public abstract class SledRendererMixin {
    @Inject(method="render(Lnet/mehvahdjukaar/snowyspirit/common/entity/SledEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",at=@At("HEAD"),remap=false)
    private void moresleds$draw(SledEntity sled,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light,CallbackInfo ci){
        if(sled instanceof ExpeditionSled expedition)ExpeditionModel.render(expedition,yaw,partial,pose,buffers,light);
    }
    @Redirect(method="render(Lnet/mehvahdjukaar/snowyspirit/common/entity/SledEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
              at=@At(value="INVOKE",target="Lnet/mehvahdjukaar/snowyspirit/client/SledModel;m_7695_(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V",remap=false),remap=false)
    private void moresleds$skipOriginal(SledModel model,PoseStack pose,VertexConsumer consumer,int light,int overlay,float r,float g,float b,float a,
                                       SledEntity sled,float yaw,float partial,PoseStack original,MultiBufferSource buffers,int originalLight){
        if(!(sled instanceof ExpeditionSled))model.m_7695_(pose,consumer,light,overlay,r,g,b,a);
    }
    @Inject(method="renderLeash(Lnet/mehvahdjukaar/snowyspirit/common/entity/SledEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;FFFD)V",
            at=@At("HEAD"),cancellable=true,remap=false)
    private void moresleds$replaceRopes(SledEntity sled,float partial,PoseStack pose,MultiBufferSource buffers,float yaw,float pitch,float roll,double height,CallbackInfo ci) {
        if(sled instanceof ExpeditionSled)ci.cancel();
    }
}
