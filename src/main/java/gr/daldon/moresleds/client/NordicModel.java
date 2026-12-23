package gr.daldon.moresleds.client;

import gr.daldon.moresleds.ExpeditionSled;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/** Exact neutral meshes and UV atlases imported from the two supplied Blockbench models. */
public final class NordicModel {
    private record Face(float nx,float ny,float nz,float[][] vertices) {}
    private record Mesh(ResourceLocation texture,List<List<Face>> parts) {}
    private static final Mesh PASSENGER=load("nordic_passenger"),CARGO=load("nordic_cargo");
    private static Mesh load(String name) {
        try(var stream=NordicModel.class.getResourceAsStream("/assets/moresleds/models/entity/"+name+".bin")) {
            if(stream==null) throw new IOException("Missing model "+name);
            var in=new DataInputStream(new BufferedInputStream(stream));
            if(in.readInt()!=0x4e534c32) throw new IOException("Invalid model "+name);
            int count=in.readInt();
            if(count<0||count>100000) throw new IOException("Invalid face count");
            List<List<Face>> parts=new ArrayList<>();
            for(int i=0;i<6;i++)parts.add(new ArrayList<>());
            for(int i=0;i<count;i++){
                int group=in.readUnsignedByte();
                float nx=in.readFloat(),ny=in.readFloat(),nz=in.readFloat();
                float[][] points=new float[4][5];
                for(int v=0;v<4;v++)for(int k=0;k<5;k++)points[v][k]=in.readFloat();
                parts.get(group).add(new Face(nx,ny,nz,points));
            }
            return new Mesh(new ResourceLocation("moresleds","textures/entity/"+name+".png"),parts);
        } catch(IOException e) { throw new IllegalStateException("Cannot read Nordic sled model",e); }
    }
    private static final float[] WHITE={1,1,1};
    private static void draw(Mesh mesh,int group,PoseStack pose,MultiBufferSource buffers,int light,float[] color) {
        var out=buffers.m_6299_(RenderType.m_110458_(mesh.texture()));
        var mat=pose.m_85850_();
        for(Face f:mesh.parts().get(group))for(float[] v:f.vertices()){
            out.m_252986_(mat.m_252922_(),v[0],v[1],v[2]).m_85950_(color[0],color[1],color[2],1).m_7421_(v[3],v[4])
                .m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(mat.m_252943_(),f.nx(),f.ny(),f.nz()).m_5752_();
        }
    }
    public static void render(ExpeditionSled sled,float yaw,float partial,PoseStack pose,MultiBufferSource buf,int light) {
        Mesh mesh=sled.hasCargo()?CARGO:PASSENGER;
        double height=sled.prevAdditionalY+(sled.cachedAdditionalY-sled.prevAdditionalY)*partial;
        float pitch=sled.m_5686_(partial);
        pose.m_85836_();
        pose.m_85837_(0,height,0);
        pose.m_252781_(Axis.f_252436_.m_252977_(-yaw));
        pose.m_252781_(Axis.f_252495_.m_252977_(-pitch));
        draw(mesh,0,pose,buf,light,WHITE);
        for(int i=0;i<2;i++)if(sled.blanket(i)>=0)draw(mesh,i+1,pose,buf,light,DyeColor.m_41053_(sled.blanket(i)).m_41068_());
        if(sled.hasCargo()) {
            pose.m_85836_();
            pose.m_85837_(0,.8125,-.28125);
            pose.m_252781_(Axis.f_252495_.m_252977_(-65*sled.lidProgress(partial)));
            pose.m_85837_(0,-.8125,.28125);
            draw(mesh,3,pose,buf,light,WHITE);
            pose.m_85849_();
        }
        draw(mesh,4,pose,buf,light,WHITE);
        draw(mesh,5,pose,buf,sled.lanternOn()?0xF000F0:light,WHITE);
        pose.m_85849_();
        renderTowLines(sled,yaw,partial,pitch,height,pose,buf,light);
    }
    private static final ResourceLocation ROPE=new ResourceLocation("snowyspirit","textures/entity/sled/spruce.png");
    private static void ribbon(PoseStack pose,VertexConsumer out,int light,float[][] p,float nx,float ny,float nz) {
        var mat=pose.m_85850_();
        for(int i=0;i<4;i++){
            float[] x=p[i];
            out.m_252986_(mat.m_252922_(),x[0],x[1],x[2]).m_85950_(.72f,.60f,.47f,1).m_7421_((1+(i==1||i==2?5:0))/128f,(15+(i>=2?4:0))/32f)
                .m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(mat.m_252943_(),nx,ny,nz).m_5752_();
        }
    }
    private static void renderTowLines(ExpeditionSled sled,float yaw,float partial,float pitch,double height,PoseStack pose,MultiBufferSource buf,int light){
        if(sled.pullerCount()==0||sled.pullerPos==null)return;
        Vec3 now=sled.pullerPos,old=sled.prevPullerPos==null?now:sled.prevPullerPos;
        Vec3 local=new Vec3(old.f_82479_+(now.f_82479_-old.f_82479_)*partial,old.f_82480_+(now.f_82480_-old.f_82480_)*partial,old.f_82481_+(now.f_82481_-old.f_82481_)*partial).m_82524_((float)Math.toRadians(yaw));
        double r=Math.toRadians(pitch);
        float startY=(float)(.46875*Math.cos(r)-1.1875*Math.sin(r)+height), startZ=(float)(.46875*Math.sin(r)+1.1875*Math.cos(r));
        float width=sled.hasCargo()?.80f:.49f,t=.009f;
        pose.m_85836_();pose.m_252781_(Axis.f_252436_.m_252977_(-yaw));
        var out=buf.m_6299_(RenderType.m_110458_(ROPE));
        for(Entity e:sled.m_20197_())if(sled.isMyPuller(e)){
            double lane=sled.pullerLane(e);
            for(int side:new int[]{-1,1}){
                float sx=(float)(sled.pullerCount()==1?side*width:Math.copySign(width*.78,lane)+side*.055);
                float ex=(float)(local.f_82479_+lane+side*.20),ey=(float)(local.f_82480_+e.m_20206_()*.66),ez=(float)(local.f_82481_-.17);
                ribbon(pose,out,light,new float[][]{{sx-t,startY,startZ},{ex-t,ey,ez},{ex+t,ey,ez},{sx+t,startY,startZ}},0,1,0);
                ribbon(pose,out,light,new float[][]{{sx,startY-t,startZ},{ex,ey-t,ez},{ex,ey+t,ez},{sx,startY+t,startZ}},1,0,0);
            }
        }
        pose.m_85849_();
    }
}
