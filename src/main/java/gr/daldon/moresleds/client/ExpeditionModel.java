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
import net.minecraftforge.registries.ForgeRegistries;
import java.util.ArrayList;
import java.util.List;

/** Original expedition geometry in model pixels. Textures are resolved at runtime from Snowy Spirit. */
public final class ExpeditionModel {
    private static final ResourceLocation WOOD = new ResourceLocation("snowyspirit","textures/entity/sled/spruce.png");
    private static final ResourceLocation CANVAS = new ResourceLocation("snowyspirit","textures/entity/sled/quilt/white.png");
    private record Face(float[][] points, float shade, boolean fabric) {}
    private static final List<Face> BODY = new ArrayList<>(), COVER = new ArrayList<>(), LEFT = new ArrayList<>(), RIGHT = new ArrayList<>();
    static {
        for(int side:new int[]{-1,1}) {
            float x=side*14.6f;
            prism(BODY,x,2.95f,new float[][]{{-24,1.2f},{-22,.65f},{17.9f,.65f},{21,1.1f},{24,2.5f},{27,5.45f},{28,7.1f},{26,8},{24.5f,5.9f},{21.6f,4},{17.4f,3.55f},{-22,3.55f},{-24,2.75f}},.72f,false);
            for(int z:new int[]{-19,-3,13}) box(BODY,x,4.9f,z,2.6f,4.4f,3.2f,.86f,false);
            box(BODY,x,7.3f,-2,3.1f,2.8f,42.2f,.70f,false);
            box(BODY,side*17,8.65f,-2.5f,1.65f,2.3f,42.3f,1,false);
        }
        for(int z:new int[]{-18,-4,12,17})box(BODY,0,5.8f,z,33,2.1f,2.7f,.73f,false);
        for(int i=0;i<8;i++)box(BODY,-14.9f+i*4.25f,8.25f,-2.5f,4.18f,1.65f,41.5f,.95f,false);
        for(float z:new float[]{-23.5f,18.3f})box(BODY,0,8.75f,z,35.2f,2.5f,1.6f,.87f,false);
        for(float x:new float[]{-15.8f,15.8f})box(BODY,x,11.4f,17.5f,2.15f,4.8f,2,.77f,false);
        box(BODY,0,12.5f,18,33.5f,2.45f,1.75f,1,false);
        box(BODY,0,8,19.5f,5.5f,2.2f,3.3f,.64f,false);
        for(float x:new float[]{-1.9f,1.9f})box(BODY,x,8.25f,21.5f,.8f,.8f,2.6f,.34f,false);
        box(BODY,0,8.25f,22.9f,4.6f,.8f,.8f,.34f,false);
        for(int side:new int[]{-1,1}) {
            float x=side*8.05f;
            for(float z:new float[]{-2,6})for(float dx:new float[]{-5.8f,5.8f})box(BODY,x+dx,10.6f,z,1.75f,3.5f,2.4f,.73f,false);
            box(BODY,x,12.15f,2.1f,14.6f,2,12.8f,.90f,false);
            for(int j=0;j<3;j++)boxRot(BODY,x,15+j*3.1f,-4.5f-j*.465f,14.2f,3,1.75f,-8,0,.90f,false);
            for(float dx:new float[]{-6.85f,6.85f})boxRot(BODY,x+dx,18.4f,-5.1f,1.3f,10.3f,1.7f,-8,0,1,false);
            box(BODY,x,23.1f,-5.85f,15.1f,1.5f,2.2f,1,false);
            float ax=side*16.1f;
            for(float az:new float[]{-3,5.6f})box(BODY,ax,14.4f,az,1.5f,6.15f,1.65f,.73f,false);
            box(BODY,ax,17.75f,1.3f,2.4f,1.2f,11.2f,1,false);
            List<Face> blanket=side<0?LEFT:RIGHT;
            box(blanket,x,13.50f,1.8f,13.1f,.64f,11.7f,1,true);
            box(blanket,x,12.03f,7.75f,13.1f,3.12f,.64f,.95f,true);
            boxRot(blanket,x,17.06f,-3.28f,12.9f,7.4f,.47f,-8,0,1,true);
        }
        // Integrated chest, not another passenger. The canopy covers just the chest.
        box(BODY,0,9.85f,-14.5f,26,1.4f,12.7f,.68f,false);
        box(BODY,0,14.3f,-14.5f,25.8f,8,12.6f,.92f,false);
        box(BODY,0,19.25f,-14.5f,26.25f,2,12.95f,1,false);
        for(float x:new float[]{-10.9f,10.9f}) {
            box(BODY,x,14.6f,-21.03f,1.75f,9.2f,.65f,.58f,false);
            box(BODY,x,20.41f,-14.5f,1.75f,.22f,12.8f,.58f,false);
        }
        box(BODY,0,17.8f,-21.60f,2.6f,3.1f,.7f,.46f,false);
        box(BODY,0,17.6f,-22.01f,.6f,.8f,.12f,.24f,false);
        for(float x:new float[]{-14.4f,14.4f}) {
            for(float z:new float[]{-21.7f,-8.4f})box(BODY,x,16.3f,z,1.2f,14.3f,1.25f,.72f,false);
            box(BODY,x,23.05f,-15.05f,1.5f,1.45f,14.7f,.88f,false);
            box(BODY,x,23.18f,-15.05f,1,1.05f,15.9f,.63f,false);
        }
        // Two sloped side panels and broad flat ridge, slight gaps avoided by matching seams.
        for(int s:new int[]{-1,1})boxRot(COVER,s*10.5f,24.33f,-15.05f,8.6f,.8f,15.7f,0,-s*16,.95f,true);
        box(COVER,0,25.52f,-15.05f,13.6f,.8f,15.7f,1,true);
        for(float z:new float[]{-22.80f,-7.30f}) {
            for(int s:new int[]{-1,1})boxRot(BODY,s*10.5f,24.37f,z,8.5f,.9f,.75f,0,-s*16,.85f,false);
            box(BODY,0,25.6f,z,13.6f,.85f,.75f,.85f,false);
        }
        box(BODY,14.9f,11.8f,15,1.85f,6,1.85f,.73f,false);
        box(BODY,14.9f,14.7f,15,4.8f,1.25f,4.8f,.87f,false);
    }
    private static void box(List<Face> mesh,float x,float y,float z,float dx,float dy,float dz,float shade,boolean cloth) {
        boxRot(mesh,x,y,z,dx,dy,dz,0,0,shade,cloth);
    }
    private static void boxRot(List<Face> mesh,float x,float y,float z,float dx,float dy,float dz,float rx,float rz,float shade,boolean cloth) {
        float[][] v=new float[8][3];
        double a=Math.toRadians(rx), b=Math.toRadians(rz);
        for(int i=0;i<8;i++){
            double xx=((i&1)==0?-1:1)*dx/2, yy=((i&2)==0?-1:1)*dy/2, zz=((i&4)==0?-1:1)*dz/2;
            double y1=yy*Math.cos(a)-zz*Math.sin(a), z1=yy*Math.sin(a)+zz*Math.cos(a);
            v[i]=new float[]{x+(float)(xx*Math.cos(b)-y1*Math.sin(b)),y+(float)(xx*Math.sin(b)+y1*Math.cos(b)),z+(float)z1};
        }
        for(int[] indices:new int[][]{{0,4,6,2},{1,3,7,5},{0,1,5,4},{2,6,7,3},{0,2,3,1},{4,5,7,6}}) face(mesh,v,indices,shade,cloth);
    }
    private static void face(List<Face> mesh,float[][] vertices,int[] ind,float shade,boolean cloth) {
        mesh.add(new Face(new float[][]{vertices[ind[0]],vertices[ind[1]],vertices[ind[2]],vertices[ind[3]]},shade,cloth));
    }
    // Continuous runner side surface: no overlapping runner segment faces.
    private static void prism(List<Face> mesh,float x,float width,float[][] yz,float shade,boolean cloth) {
        float[][] v=new float[yz.length*2][3];int n=yz.length;
        for(int k=0;k<n;k++){ v[k]=new float[]{x-width/2,yz[k][1],yz[k][0]};v[k+n]=new float[]{x+width/2,yz[k][1],yz[k][0]}; }
        for(int i=0;i<n;i++)face(mesh,v,new int[]{i,(i+1)%n,(i+1)%n+n,i+n},shade,cloth);
        // Ear clipping for the concave runner, avoiding overlapping coplanar faces.
        java.util.ArrayList<Integer> remaining=new java.util.ArrayList<>();
        for(int i=0;i<n;i++)remaining.add(i);
        float area=0;for(int i=0;i<n;i++){float[] a=yz[i],b=yz[(i+1)%n];area+=a[0]*b[1]-b[0]*a[1];}
        int sign=area>0?1:-1;
        while(remaining.size()>2) {
            boolean clipped=false;
            for(int j=0;j<remaining.size();j++) {
                int a=remaining.get((j+remaining.size()-1)%remaining.size()),b=remaining.get(j),c=remaining.get((j+1)%remaining.size());
                if(sign*cross(yz[a],yz[b],yz[c])<=0.0001f)continue;
                boolean contains=false;
                for(int k:remaining)if(k!=a&&k!=b&&k!=c&&sign*cross(yz[a],yz[b],yz[k])>=0&&sign*cross(yz[b],yz[c],yz[k])>=0&&sign*cross(yz[c],yz[a],yz[k])>=0){contains=true;break;}
                if(contains)continue;
                if(sign>0){ face(mesh,v,new int[]{a,b,c,c},shade,cloth);face(mesh,v,new int[]{n+a,n+c,n+b,n+b},shade,cloth); }
                else { face(mesh,v,new int[]{a,c,b,b},shade,cloth);face(mesh,v,new int[]{n+a,n+b,n+c,n+c},shade,cloth); }
                remaining.remove(j);clipped=true;break;
            }
            if(!clipped)break;
        }
    }
    private static float cross(float[] a,float[] b,float[] c){return (b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0]);}
    private static void emit(List<Face> faces,ResourceLocation tex,PoseStack pose,MultiBufferSource buffers,int light) {
        VertexConsumer out=buffers.m_6299_(RenderType.m_110431_(tex));
        var mat=pose.m_85850_();
        for(Face f:faces) {
            float[][] p=f.points;float ax=p[1][0]-p[0][0],ay=p[1][1]-p[0][1],az=p[1][2]-p[0][2],bx=p[2][0]-p[0][0],by=p[2][1]-p[0][1],bz=p[2][2]-p[0][2];
            float nx=ay*bz-az*by,ny=az*bx-ax*bz,nz=ax*by-ay*bx;float len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
            if(len<0.00001f)continue;
            // Keep UVs inside opaque parts of the upstream atlases.
            float u0=f.fabric?0.02f:0.005f, v0=f.fabric?0.04f:14.5f/32, u1=f.fabric?15.5f/32:51.5f/128,v1=f.fabric?20.5f/32:29.5f/32;
            for(int i=0;i<4;i++) {
                float[] v=p[i];out.m_252986_(mat.m_252922_(),v[0]/16,v[1]/16,v[2]/16)
                    .m_85950_(f.shade,f.shade,f.shade,1).m_7421_(i==1||i==2?u1:u0,i>=2?v1:v0)
                    .m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(mat.m_252943_(),nx/len,ny/len,nz/len).m_5752_();
            }
        }
    }
    private static ResourceLocation quilt(int id){return new ResourceLocation("snowyspirit","textures/entity/sled/quilt/"+DyeColor.m_41053_(id).m_41065_()+".png");}
    public static void render(ExpeditionSled sled,float yaw,float partial,PoseStack pose,MultiBufferSource buf,int light) {
        pose.m_85836_();
        pose.m_85837_(0,sled.prevAdditionalY+(sled.cachedAdditionalY-sled.prevAdditionalY)*partial,0);
        pose.m_252781_(Axis.f_252436_.m_252977_(-yaw));
        pose.m_252781_(Axis.f_252495_.m_252977_(-sled.m_5686_(partial)));
        emit(BODY,WOOD,pose,buf,light);emit(COVER,CANVAS,pose,buf,light);
        if(sled.blanket(0)>=0)emit(LEFT,quilt(sled.blanket(0)),pose,buf,light);
        if(sled.blanket(1)>=0)emit(RIGHT,quilt(sled.blanket(1)),pose,buf,light);
        // Render the actual vanilla block model; no copied lantern model or assets.
        var lantern=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft","lantern"));
        if(lantern!=null) {
            pose.m_85836_();pose.m_85837_(14.9/16-.5,15.4/16,15/16.0-.5);
            Minecraft.m_91087_().m_91289_().m_110912_(lantern.m_49966_(),pose,buf,sled.lanternOn()?0xF000F0:light,OverlayTexture.f_118083_);
            pose.m_85849_();
        }
        pose.m_85849_();
    }
}
