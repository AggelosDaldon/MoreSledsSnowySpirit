"""Render the actual baked quad mesh/atlas, no external art."""
import struct
from pathlib import Path
import numpy as np
from PIL import Image,ImageDraw,ImageFont
ROOT=Path(__file__).resolve().parents[1]
ASSET=ROOT/'src/main/resources/assets/moresleds'
def render(name,size=620,view=(.78,.59,1),blankets=True,opened=False):
    data=(ASSET/'models/entity'/f'{name}.bin').read_bytes()
    atlas=np.array(Image.open(ASSET/'textures/entity'/f'{name}.png').convert('RGBA'))
    H,W=atlas.shape[:2]; faces=[]
    camera=np.array(view,float);camera/=np.linalg.norm(camera)
    right=np.cross([0,1,0],camera);right/=np.linalg.norm(right)
    up=np.cross(camera,right)
    for i in range(8,len(data),93):
        g,*v=struct.unpack_from('>B23f',data,i)
        if g in (1,2) and not blankets:continue
        n=np.array(v[:3]);p=np.array(v[3:]).reshape(4,5)
        if g==3 and opened:
            angle=np.deg2rad(65);c,s=np.cos(angle),np.sin(angle)
            M=np.array([[1,0,0],[0,c,-s],[0,s,c]])
            center=np.array([0,.8125,-.28125]);p[:,:3]=(p[:,:3]-center)@M.T+center;n=M@n
        if n@camera<=0:continue
        xyz=p[:,:3];proj=np.column_stack([xyz@right,-xyz@up,xyz@camera]);faces.append((g,n,proj,p[:,3:]))
    allpts=np.concatenate([f[2] for f in faces]);lo=allpts[:,:2].min(0);hi=allpts[:,:2].max(0)
    scale=(size*.86)/max(hi-lo);offset=(size-(hi-lo)*scale)/2-lo*scale
    rgba=np.zeros((size,size,4),np.uint8);depth=np.full((size,size),-np.inf)
    for g,n,proj,uv in faces:
        proj=proj.copy();proj[:,:2]=proj[:,:2]*scale+offset
        for ids in ((0,1,2),(0,2,3)):
            tri=proj[list(ids)];t=uv[list(ids)];a,b,c=tri[:,:2]
            l=np.maximum(0,np.floor(tri[:,:2].min(0)).astype(int));h=np.minimum(size-1,np.ceil(tri[:,:2].max(0)).astype(int))
            if np.any(h<l):continue
            X,Y=np.meshgrid(np.arange(l[0],h[0]+1)+.5,np.arange(l[1],h[1]+1)+.5)
            v0=b-a;v1=c-a;den=v0[0]*v1[1]-v0[1]*v1[0]
            if abs(den)<1e-8:continue
            u=((X-a[0])*v1[1]-(Y-a[1])*v1[0])/den;v=(v0[0]*(Y-a[1])-v0[1]*(X-a[0]))/den
            z=(1-u-v)*tri[0,2]+u*tri[1,2]+v*tri[2,2]
            U=(1-u-v)*t[0,0]+u*t[1,0]+v*t[2,0];V=(1-u-v)*t[0,1]+u*t[1,1]+v*t[2,1]
            pix=atlas[np.clip((V*H).astype(int),0,H-1),np.clip((U*W).astype(int),0,W-1)].copy()
            light=.72+.28*max(0,n@np.array([.35,.86,.37]))
            tint=np.array([.51,.27,.25] if g==1 else [.40,.58,.41] if g==2 else [1,1,1])
            pix[:,:,:3]=(pix[:,:,:3]*light*tint).clip(0,255).astype(np.uint8)
            ds=depth[l[1]:h[1]+1,l[0]:h[0]+1];rs=rgba[l[1]:h[1]+1,l[0]:h[0]+1]
            mask=(u>=-1e-5)&(v>=-1e-5)&(u+v<=1.00001)&(z>ds)&(pix[:,:,3]>127)
            ds[mask]=z[mask];rs[mask]=pix[mask]
    return Image.fromarray(rgba)
def main():
    out=ROOT/'build';out.mkdir(exist_ok=True)
    names=['nordic_passenger','nordic_cargo']
    for name,item in zip(names,['nordic_passenger_sled','expedition_sled']):
        im=render(name,128,view=(.85,.85,1),blankets=False)
        # Largest readable sprite, retaining model pixel character.
        im=im.crop(im.getbbox());im.thumbnail((29,29),Image.Resampling.NEAREST)
        icon=Image.new('RGBA',(32,32));icon.alpha_composite(im,((32-im.width)//2,(32-im.height)//2))
        icon.save(ASSET/'textures/item'/f'{item}.png')
    canvas=Image.new('RGB',(1400,760),'#e2e8eb');draw=ImageDraw.Draw(canvas)
    font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',26)
    small=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',19)
    for i,name in enumerate(names):
        im=render(name,680,view=(.86,.70,1.0));canvas.paste(im,(i*700,0),im);draw.text((i*700+350,665),['NORDIC PASSENGER SLED','NORDIC CARGO SLED'][i],font=font,fill='#23303a',anchor='mm');draw.text((i*700+350,705),['Two tandem seats','Two side-by-side seats · 54 slots'][i],font=small,fill='#495761',anchor='mm')
    canvas.save(out/'Nordic_Sleds_0.2.0_Preview.png')
    render('nordic_cargo',640,view=(.75,.65,-1),opened=True).save(out/'Nordic_Cargo_Open.png')
if __name__=='__main__':main()
