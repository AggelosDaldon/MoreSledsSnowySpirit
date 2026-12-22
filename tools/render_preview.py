"""Offline geometry-only illustration and original item sprite. No upstream
texture/model pixels are embedded; material colors are illustrative."""
from pathlib import Path
import json, math
import numpy as np
from PIL import Image,ImageDraw,ImageFont
root=Path(__file__).resolve().parents[1]
mesh=json.loads((root/'build/mesh.json').read_text())
colors={'BODY':(119,82,43),'TRIM':(84,58,35),'METAL':(43,45,48),'CRATES':(171,113,60),'HARDWARE':(201,150,71),'COVER':(197,195,171),'LEFT':(153,48,42),'RIGHT':(153,48,42),'LAMP':(232,154,53),'LAMP_METAL':(48,52,59)}
def box(x,y,z,dx,dy,dz,material):
 v=[[x+(1 if i&1 else -1)*dx/2,y+(1 if i&2 else -1)*dy/2,z+(1 if i&4 else -1)*dz/2] for i in range(8)]
 for f in [[0,4,6,2],[1,3,7,5],[0,1,5,4],[2,6,7,3],[0,2,3,1],[4,5,7,6]]:mesh.append({'material':material,'points':[v[i] for i in f],'shade':1})
# Approximate lantern only for preview; the actual mod renders the vanilla hanging block.
box(-8.25,17.4,13.8,5.8,6.6,5.8,'LAMP')
box(-8.25,14.05,13.8,6.25,1.3,6.25,'LAMP_METAL')
box(-8.25,20.8,13.8,6.25,1.3,6.25,'LAMP_METAL')
box(-8.25,22.0,13.8,2.1,1.1,2.1,'LAMP_METAL')
box(-8.25,22.95,13.8,.7,1.3,1.4,'LAMP_METAL')
def render(size,angle,blankets=True):
 view=np.array([math.cos(angle),.64,math.sin(angle)]);view/=np.linalg.norm(view)
 right=np.cross(view,[0,1,0]);right/=np.linalg.norm(right);up=np.cross(right,view);up/=np.linalg.norm(up)
 selected=[q for q in mesh if blankets or q['material'] not in ('LEFT','RIGHT')]
 allp=np.array([p for q in selected for p in q['points']]);xx=allp@right; yy=allp@up
 scale=(size*.86)/max(xx.max()-xx.min(),yy.max()-yy.min())
 center=[(xx.max()+xx.min())/2,(yy.max()+yy.min())/2]
 frame=np.zeros((size,size,4),np.uint8); depth=np.full((size,size),-np.inf)
 for face in selected:
  p=np.array(face['points']); n=np.cross(p[1]-p[0],p[3]-p[0]);l=np.linalg.norm(n)
  if l<1e-8:continue
  n/=l
  if n@view<=0:continue
  image=np.column_stack(((p@right-center[0])*scale+size/2, -(p@up-center[1])*scale+size/2,p@view))
  base=np.array(colors[face['material']])*face['shade']*(.66+.34*max(0,n@np.array([.32,.82,.46])))
  for ids in ((0,1,2),(0,2,3)):
   a,b,c=image[list(ids)];av,bv,cv=p[list(ids)]
   xmin=max(0,int(np.floor(min(a[0],b[0],c[0]))));xmax=min(size-1,int(np.ceil(max(a[0],b[0],c[0]))))
   ymin=max(0,int(np.floor(min(a[1],b[1],c[1]))));ymax=min(size-1,int(np.ceil(max(a[1],b[1],c[1]))))
   if xmax<xmin or ymax<ymin:continue
   yy,xx=np.mgrid[ymin:ymax+1,xmin:xmax+1];x=xx+.5;y=yy+.5
   den=(b[1]-c[1])*(a[0]-c[0])+(c[0]-b[0])*(a[1]-c[1])
   if abs(den)<1e-9:continue
   u=((b[1]-c[1])*(x-c[0])+(c[0]-b[0])*(y-c[1]))/den
   v=((c[1]-a[1])*(x-c[0])+(a[0]-c[0])*(y-c[1]))/den;w=1-u-v
   z=u*a[2]+v*b[2]+w*c[2];valid=(u>=-1e-6)&(v>=-1e-6)&(w>=-1e-6)&(z>depth[yy,xx])
   if not valid.any():continue
   pos=np.floor(u[...,None]*av+v[...,None]*bv+w[...,None]*cv).astype(int)
   px,py,pz=[pos[...,i] for i in range(3)]
   mat=face['material']
   var=((px*13+py*23+pz*7)%7-3)*1.5
   if mat in ('BODY','TRIM','CRATES'):var+=((py+px//4)%4==0)*-10+((py+px//4)%4==1)*3
   elif mat in ('LEFT','RIGHT','COVER'):var+=((px+pz)%4==0)*-6
   pix=np.clip(base[None,None,:]+var[...,None],0,255).astype(np.uint8)
   frame[yy[valid],xx[valid],:3]=pix[valid];frame[yy[valid],xx[valid],3]=255;depth[yy[valid],xx[valid]]=z[valid]
 return Image.fromarray(frame)
# Pixel sprite, each pixel sampled directly rather than blurry resampling.
icon=render(32,.82,False)
# Add a single dark silhouette border only where there is room.
arr=np.array(icon);a=arr[:,:,3]>0;outline=np.zeros_like(a)
for dy,dx in ((1,0),(-1,0),(0,1),(0,-1)):outline|=np.roll(a,(dy,dx),(0,1))
arr[outline&~a]=[49,36,23,255]
icon=Image.fromarray(arr);icon.save(root/'src/main/resources/assets/moresleds/textures/item/expedition_sled.png')
# Large two-angle preview of the same compiled geometry.
canvas=Image.new('RGB',(1260,690),(223,232,238));d=ImageDraw.Draw(canvas)
font='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'
bold='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
def F(size,b=False):return ImageFont.truetype(bold if b else font,size)
d.text((36,25),'EXPEDITION SLED',fill=(36,45,51),font=F(29,True))
d.text((37,67),'Geometry preview • revised long chassis / dual cargo / hanging lantern',fill=(71,84,93),font=F(17))
for i,(angle,label) in enumerate(((.70,'FRONT / TWO SEATS'),(-.76,'REAR / DOUBLE STORAGE'))):
 im=render(580,angle,True);canvas.paste(im,(i*620+20,77),im)
 d.text((i*620+38,643),label,fill=(60,71,79),font=F(18,True))
canvas.save(root/'build/Expedition_Sled_0.1.1_Preview.png')
