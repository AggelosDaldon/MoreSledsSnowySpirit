package gr.daldon.moresleds.client;

import gr.daldon.moresleds.ExpeditionSled;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.ArrayList;
import java.util.List;

/** Long touring sled, model pixels. Materials are sampled from existing runtime
 * resources with one texture pixel per model pixel, never stretched over a beam. */
public final class ExpeditionModel {
    private static ResourceLocation mc(String name){return new ResourceLocation("minecraft","textures/block/"+name+".png");}
    private static final ResourceLocation WOOD=new ResourceLocation("snowyspirit","textures/entity/sled/spruce.png");
    private static final ResourceLocation FRAME=mc("stripped_spruce_log"), IRON=mc("polished_blackstone"), CHEST=mc("oak_planks"), BRASS=mc("raw_gold_block");
    private static final ResourceLocation CANVAS=new ResourceLocation("snowyspirit","textures/entity/sled/quilt/white.png");
    private record Patch(float u,float v,float w,float h,float tw,float th) {}
    private static final Patch WOOD_UV=new Patch(0,14,16,16,128,32), CLOTH_UV=new Patch(0,1,16,16,32,32), BLOCK_UV=new Patch(0,0,16,16,16,16);
    private record Quad(float[][] p,float[][] uv,float shade,float nx,float ny,float nz) {}
    private static final List<Quad> BODY=new ArrayList<>(), TRIM=new ArrayList<>(), METAL=new ArrayList<>(), CRATES=new ArrayList<>(), HARDWARE=new ArrayList<>(), COVER=new ArrayList<>(), LEFT=new ArrayList<>(), RIGHT=new ArrayList<>();
    static {
        // Black forged runner with a tapered, upturned nose. No intersecting segment caps.
        float[][] runner={{-34,1,3.0f},{-31,.25f,2.4f},{13,.25f,2.4f},{17,.5f,2.6f},{20,1.9f,2.8f},{23,4.0f,2.8f},{25,7.1f,2.2f}};
        for(int side:new int[]{-1,1}) {
            float x=side*12.7f;
            runner(x,2.4f,runner);
            for(float z:new float[]{-28,-14,2,13})box(METAL,x,3.85f,z,2.1f,4.6f,2.6f,.68f);
            box(TRIM,x,6.1f,-8.5f,2.4f,2.2f,49,.86f);
            box(TRIM,side*14.9f,7.25f,-8.5f,1.6f,2.05f,49,.88f);
        }
        for(float z:new float[]{-29,-16,-2,12})box(METAL,0,4.85f,z,27,1.6f,2.1f,.66f);
        for(int i=0;i<8;i++)box(BODY,-13.1f+i*3.74f,6.9f,-8.5f,3.62f,1.35f,49,.98f);
        for(float z:new float[]{-33.5f,16.5f})box(TRIM,0,7.15f,z,31.2f,2.0f,1.45f,.97f);
        // Long footwell with a modest front guard, not a wall in the first-person view.
        for(int side:new int[]{-1,1}) {
            box(TRIM,side*14.7f,9.3f,12.7f,1.35f,5.7f,1.45f,.94f);
            box(BODY,side*14.85f,10.75f,9.15f,1.15f,1.9f,7.5f,.95f);
        }
        box(BODY,0,10.75f,15.55f,30,1.8f,1.35f,.97f);
        // Two passenger seats. +X is driver's left looking down +Z.
        for(int side:new int[]{-1,1}) {
            float x=side*7.35f;
            for(float z:new float[]{-5.3f,4.7f}) for(float dx:new float[]{-5.1f,5.1f})box(TRIM,x+dx,8.0f,z,1.5f,1.8f,1.8f,.82f);
            box(BODY,x,9.05f,0,13.4f,1.25f,12.5f,.98f);
            for(int j=0;j<3;j++)boxRot(BODY,x,11.3f+j*2.7f,-6.5f-j*.40f,13.2f,2.6f,1.35f,-8,.98f);
            for(float dx:new float[]{-6.3f,6.3f})boxRot(TRIM,x+dx,13.2f,-6.76f,1.0f,9,1.4f,-8,.84f);
            box(TRIM,x,17,-7.2f,13.6f,1.2f,1.85f,.97f);
            float ax=side*14.2f;
            for(float z:new float[]{-6,4.6f})box(TRIM,ax,11.8f,z,1.4f,6.2f,1.4f,.82f);
            box(BODY,ax,15,0,1.8f,1.2f,12.9f,.95f);
            List<Quad> blanket=side>0?LEFT:RIGHT;
            box(blanket,x,9.95f,0,12.5f,.52f,11.6f,1);
            box(blanket,x,8.7f,5.95f,12.5f,2.0f,.44f,.98f);
            boxRot(blanket,x,13.1f,-5.75f,11.9f,6.5f,.42f,-8,1);
        }
        // A pair of finished luggage chests, each with a separate lid, band and fastening.
        for(int side:new int[]{-1,1}) {
            float x=side*6.9f;
            box(CRATES,x,12.3f,-22.5f,12.6f,9.4f,14.4f,.91f);
            box(CRATES,x,18.0f,-22.5f,13.0f,1.8f,14.8f,1);
            box(TRIM,x,16.97f,-22.5f,13.0f,.25f,14.8f,.56f);
            for(float dx:new float[]{-4.9f,4.9f}){
                box(METAL,x+dx,12.65f,-29.77f,1.25f,8.8f,.33f,.88f);
                box(METAL,x+dx,19.01f,-22.5f,1.25f,.24f,14.8f,.88f);
                box(METAL,x+dx,17.6f,-15.10f,1.35f,2.7f,.32f,.78f);
            }
            box(METAL,x,16.8f,-30.03f,2.65f,3,.43f,.90f);
            box(HARDWARE,x,16.8f,-30.32f,1.6f,1.8f,.30f,.84f);
        }
        // Canvas cover, supported by four posts and pitched ribs; rear remains accessible.
        for(float x:new float[]{-14.4f,14.4f}) {
            for(float z:new float[]{-31.7f,-13.3f})box(TRIM,x,14.5f,z,1.2f,15.4f,1.2f,.94f);
            box(TRIM,x,22.0f,-22.5f,1.35f,1.3f,19.3f,.93f);
        }
        for(int side:new int[]{-1,1})boxZ(COVER,side*7.5f,24.2f,-22.5f,15.4f,.68f,20.8f,-side*16f,1);
        for(float z:new float[]{-32.65f,-12.35f})for(int side:new int[]{-1,1})boxZ(TRIM,side*7.5f,23.65f,z,15.3f,.65f,.7f,-side*16,.95f);
        box(TRIM,0,26.35f,-22.5f,1.1f,.7f,21,.96f);
        // Hanging lantern: a side post with an inward cantilever and metal hook.
        box(TRIM,-14.5f,16.08f,13.8f,1.6f,17.6f,1.6f,.90f);
        box(METAL,-11.4f,24.64f,13.8f,7.2f,.7f,1.2f,.90f);
        box(METAL,-8.25f,23.85f,13.8f,.7f,.95f,.7f,.90f);
        // Two towing eyes, independent from the wooden deck.
        for(float x:new float[]{-8.3f,8.3f})box(METAL,x,7.15f,17.10f,2.2f,1.15f,2.60f,.85f);
    }
    private static void box(List<Quad> m,float x,float y,float z,float dx,float dy,float dz,float shade){boxRot(m,x,y,z,dx,dy,dz,0,shade);}
    private static void boxRot(List<Quad> m,float x,float y,float z,float dx,float dy,float dz,float rx,float shade){cuboid(m,x,y,z,dx,dy,dz,rx,0,shade);}
    private static void boxZ(List<Quad> m,float x,float y,float z,float dx,float dy,float dz,float rz,float shade){cuboid(m,x,y,z,dx,dy,dz,0,rz,shade);}
    private static void cuboid(List<Quad> m,float x,float y,float z,float dx,float dy,float dz,float rx,float rz,float shade){
        float[][] v=new float[8][3];double a=Math.toRadians(rx),b=Math.toRadians(rz);
        for(int i=0;i<8;i++){
            double xx=((i&1)==0?-1:1)*dx/2,yy=((i&2)==0?-1:1)*dy/2,zz=((i&4)==0?-1:1)*dz/2;
            double ay=yy*Math.cos(a)-zz*Math.sin(a),az=yy*Math.sin(a)+zz*Math.cos(a);
            v[i]=new float[]{x+(float)(xx*Math.cos(b)-ay*Math.sin(b)),y+(float)(xx*Math.sin(b)+ay*Math.cos(b)),z+(float)az};
        }
        for(int[] f:new int[][]{{0,4,6,2},{1,3,7,5},{0,1,5,4},{2,6,7,3},{0,2,3,1},{4,5,7,6}})tile(m,v[f[0]],v[f[1]],v[f[2]],v[f[3]],shade);
    }
    private static void runner(float x,float width,float[][] path){
        float[][][] v=new float[path.length][4][3];
        for(int i=0;i<path.length;i++){
            float z=path[i][0],y=path[i][1],h=path[i][2];
            v[i]=new float[][]{{x-width/2,y,z},{x+width/2,y,z},{x+width/2,y+h,z},{x-width/2,y+h,z}};
        }
        for(int i=0;i<path.length-1;i++)for(int k=0;k<4;k++){
            int next=(k+1)%4;tile(METAL,v[i][k],v[i][next],v[i+1][next],v[i+1][k],.83f);
        }
        int n=path.length-1;
        tile(METAL,v[0][3],v[0][2],v[0][1],v[0][0],.78f);
        tile(METAL,v[n][0],v[n][1],v[n][2],v[n][3],.90f);
    }
    private static float len(float[] a,float[] b){return (float)Math.sqrt(Math.pow(a[0]-b[0],2)+Math.pow(a[1]-b[1],2)+Math.pow(a[2]-b[2],2));}
    private static float[] point(float[] a,float[] b,float[] d,float u,float v){return new float[]{a[0]+(b[0]-a[0])*u+(d[0]-a[0])*v,a[1]+(b[1]-a[1])*u+(d[1]-a[1])*v,a[2]+(b[2]-a[2])*u+(d[2]-a[2])*v};}
    // Baked tile mesh: every face repeats a 16 px square, with fractional UVs
    // on short faces. Rotated/long boards align grain to their long axis.
    private static void tile(List<Quad> m,float[] a,float[] b,float[] c,float[] d,float shade) {
        float w=len(a,b),h=len(a,d);if(w<.001||h<.001)return;
        // A cyclic rotation preserves winding and aligns long grain.
        if(h>w){float[] old=a;a=b;b=c;c=d;d=old;float t=w;w=h;h=t;}
        float ax=b[0]-a[0],ay=b[1]-a[1],az=b[2]-a[2],bx=d[0]-a[0],by=d[1]-a[1],bz=d[2]-a[2];
        float nx=ay*bz-az*by,ny=az*bx-ax*bz,nz=ax*by-ay*bx,n=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
        if(n<.00001)return;
        // Tapered runners use bilinear interpolation (not an extrapolated parallelogram).
        for(float u=0;u<w;u+=16)for(float v=0;v<h;v+=16){
            float u1=Math.min(u+16,w),v1=Math.min(v+16,h);
            float[][] p={bilinear(a,b,c,d,u/w,v/h),bilinear(a,b,c,d,u1/w,v/h),bilinear(a,b,c,d,u1/w,v1/h),bilinear(a,b,c,d,u/w,v1/h)};
            float U=(u1-u)/16,V=(v1-v)/16;
            m.add(new Quad(p,new float[][]{{0,0},{U,0},{U,V},{0,V}},shade,nx/n,ny/n,nz/n));
        }
    }
    private static float[] bilinear(float[] a,float[] b,float[] c,float[] d,float u,float v){
        float[] p=new float[3];for(int i=0;i<3;i++)p[i]=a[i]*(1-u)*(1-v)+b[i]*u*(1-v)+c[i]*u*v+d[i]*(1-u)*v;return p;
    }
    private static void emit(List<Quad> faces,ResourceLocation tex,Patch uv,PoseStack pose,MultiBufferSource buffers,int light){
        var out=buffers.m_6299_(RenderType.m_110458_(tex));var mat=pose.m_85850_();
        for(Quad q:faces)for(int i=0;i<4;i++){
            float[] p=q.p[i],t=q.uv[i];float u=(uv.u+.025f+(uv.w-.05f)*t[0])/uv.tw,v=(uv.v+.025f+(uv.h-.05f)*t[1])/uv.th;
            out.m_252986_(mat.m_252922_(),p[0]/16,p[1]/16,p[2]/16).m_85950_(q.shade,q.shade,q.shade,1).m_7421_(u,v)
                .m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(mat.m_252943_(),q.nx,q.ny,q.nz).m_5752_();
        }
    }
    private static ResourceLocation quilt(int id){return new ResourceLocation("snowyspirit","textures/entity/sled/quilt/"+DyeColor.m_41053_(id).m_41065_()+".png");}
    public static void render(ExpeditionSled sled,float yaw,float partial,PoseStack pose,MultiBufferSource buf,int light){
        double height=sled.prevAdditionalY+(sled.cachedAdditionalY-sled.prevAdditionalY)*partial;
        float pitch=sled.m_5686_(partial);
        pose.m_85836_();pose.m_85837_(0,height,0);pose.m_252781_(Axis.f_252436_.m_252977_(-yaw));pose.m_252781_(Axis.f_252495_.m_252977_(-pitch));
        emit(BODY,WOOD,WOOD_UV,pose,buf,light);emit(TRIM,FRAME,BLOCK_UV,pose,buf,light);emit(METAL,IRON,BLOCK_UV,pose,buf,light);
        emit(CRATES,CHEST,BLOCK_UV,pose,buf,light);emit(HARDWARE,BRASS,BLOCK_UV,pose,buf,light);emit(COVER,CANVAS,CLOTH_UV,pose,buf,light);
        if(sled.blanket(0)>=0)emit(LEFT,quilt(sled.blanket(0)),CLOTH_UV,pose,buf,light);
        if(sled.blanket(1)>=0)emit(RIGHT,quilt(sled.blanket(1)),CLOTH_UV,pose,buf,light);
        var lantern=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft","lantern"));
        if(lantern!=null){
            pose.m_85836_();pose.m_85837_(-8.25/16-.5,23.38/16-1,13.8/16-.5);
            var hanging=lantern.m_49966_().m_61124_(BlockStateProperties.f_61435_,true);
            Minecraft.m_91087_().m_91289_().m_110912_(hanging,pose,buf,sled.lanternOn()?0xF000F0:light,OverlayTexture.f_118083_);
            pose.m_85849_();
        }
        pose.m_85849_();
        renderTowLines(sled,yaw,partial,pitch,height,pose,buf,light);
    }
    private static void renderTowLines(ExpeditionSled sled,float yaw,float partial,float pitch,double height,PoseStack pose,MultiBufferSource buf,int light){
        if(sled.pullerCount()==0||sled.pullerPos==null)return;
        Vec3 now=sled.pullerPos,old=sled.prevPullerPos==null?now:sled.prevPullerPos;
        Vec3 local=new Vec3(old.f_82479_+(now.f_82479_-old.f_82479_)*partial,old.f_82480_+(now.f_82480_-old.f_82480_)*partial,old.f_82481_+(now.f_82481_-old.f_82481_)*partial).m_82524_((float)Math.toRadians(yaw));
        double r=Math.toRadians(pitch);
        float startY=(float)(7.15*Math.cos(r)-18*Math.sin(r)+height*16),startZ=(float)(7.15*Math.sin(r)+18*Math.cos(r));
        List<Quad> rope=new ArrayList<>();
        for(Entity e:sled.m_20197_())if(sled.isMyPuller(e)){
            double lane=sled.pullerLane(e);
            for(int side:new int[]{-1,1}){
                float sx=(float)(sled.pullerCount()==1?side*8.3:Math.copySign(8.3,lane)+side*.55);
                float ex=(float)((local.f_82479_+lane)*16+side*.20*16);
                float ey=(float)(local.f_82480_*16+e.m_20206_()*16*.66);
                float ez=(float)(local.f_82481_*16-2.7);
                float[] a={sx,startY,startZ},b={ex,ey,ez};
                float thick=.12f;
                tile(rope,new float[]{a[0]-thick,a[1],a[2]},new float[]{b[0]-thick,b[1],b[2]},new float[]{b[0]+thick,b[1],b[2]},new float[]{a[0]+thick,a[1],a[2]},.84f);
                tile(rope,new float[]{a[0],a[1]-thick,a[2]},new float[]{b[0],b[1]-thick,b[2]},new float[]{b[0],b[1]+thick,b[2]},new float[]{a[0],a[1]+thick,a[2]},.76f);
            }
        }
        pose.m_85836_();pose.m_252781_(Axis.f_252436_.m_252977_(-yaw));emit(rope,WOOD,WOOD_UV,pose,buf,light);pose.m_85849_();
    }
}
