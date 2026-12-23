"""Bake the supplied neutral Blockbench models into textured quads.
Coordinates are Y-up, four model pixels per normal Minecraft pixel.
Usage: python tools/import_nordic.py passenger.bbmodel cargo.zip
"""
import sys, json, zipfile, struct, base64, math
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
ASSET=ROOT/'src/main/resources/assets/moresleds'
GROUP={'front_blanket':1,'left_blanket':1,'rear_blanket':2,'right_blanket':2,'storage_lid':3,'lantern':4,'lantern_light':5}
def bake(model, name):
    atlas=base64.b64decode(model['textures'][0]['source'].split(',',1)[1])
    W,H=model['resolution']['width'],model['resolution']['height']
    assert struct.unpack_from('>II',atlas,16)==(W,H)
    groups={}
    def walk(children,g=0):
        for c in children:
            if isinstance(c,str): groups[c]=g
            else:
                assert not any(c.get('rotation',[0,0,0]))
                walk(c['children'],GROUP.get(c['name'],g))
    walk(model['outliner'])
    records=[]
    for e in model['elements']:
        if e.get('visibility',True)==False: continue
        assert not any(e.get('rotation',[0,0,0]))
        x,y,z=e['from'];X,Y,Z=e['to']
        f={
        'north':[(x,Y,z),(X,Y,z),(X,y,z),(x,y,z)],
        'south':[(X,Y,Z),(x,Y,Z),(x,y,Z),(X,y,Z)],
        'east':[(X,Y,z),(X,Y,Z),(X,y,Z),(X,y,z)],
        'west':[(x,Y,Z),(x,Y,z),(x,y,z),(x,y,Z)],
        'up':[(x,Y,z),(x,Y,Z),(X,Y,Z),(X,Y,z)],
        'down':[(x,y,z),(X,y,z),(X,y,Z),(x,y,Z)]}
        for side,face in e['faces'].items():
            if face.get('texture') is None or not face.get('enabled',True):continue
            assert not face.get('rotation',0)
            a,b,c,d=face['uv']; assert 0<=min(a,c)<=max(a,c)<=W and 0<=min(b,d)<=max(b,d)<=H
            aa,cc=a+math.copysign(.02,c-a),c-math.copysign(.02,c-a)
            bb,dd=b+math.copysign(.02,d-b),d-math.copysign(.02,d-b)
            uv=[(aa,bb),(cc,bb),(cc,dd),(aa,dd)]
            if side=='up': uv=[(aa,bb),(aa,dd),(cc,dd),(cc,bb)]
            pts=[(-p[0]/64,p[1]/64,-p[2]/64) for p in f[side]]
            p,q,r=pts[:3];u=[q[i]-p[i] for i in range(3)];v=[r[i]-p[i] for i in range(3)]
            n=[u[1]*v[2]-u[2]*v[1],u[2]*v[0]-u[0]*v[2],u[0]*v[1]-u[1]*v[0]]
            l=math.sqrt(sum(t*t for t in n))
            if l<1e-8:continue
            flat=[t/l for t in n]
            for p,(u,v) in zip(pts,uv): flat.extend((*p,u/W,v/H))
            records.append(struct.pack('>B23f',groups[e['uuid']],*flat))
    data=struct.pack('>II',0x4e534c32,len(records))+b''.join(records)
    for sub,suffix,content in [('models/entity','bin',data),('textures/entity','png',atlas)]:
        path=ASSET/sub/f'{name}.{suffix}';path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(content)
    print(name,len(records),'quads',W,H)
if __name__=='__main__':
    bake(json.loads(Path(sys.argv[1]).read_text()),'nordic_passenger')
    with zipfile.ZipFile(sys.argv[2]) as z:
        bake(json.loads(z.read(next(n for n in z.namelist() if n.endswith('/Nordic_Passenger_Sled_V2.bbmodel')))),'nordic_cargo')
