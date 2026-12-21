from pathlib import Path
j=Path("src/main/java/fr/starling")
p=j/'Adventures.java';s=p.read_text()
a=s.index('   while(d.getInt("queue")');b=s.index(' static String action',a);s=s[:a]+'   Wardrobe.tick(p,s,now);\n }\n'+s[b:]
a=s.index('   if(r.op().equals("incubate"))');b=s.index('   long t=a.getLong',a);s=s[:a]+'''   if(r.op().equals("incubate"))return Wardrobe.start(p,r);
   var a=lookup(d,i);if(a==null)return "Sélectionne un familier";
'''+s[b:];p.write_text(s)
p=j/'Pets.java';s=p.read_text();i=s.index(' static int effect(');b=s.index(' static boolean free',i)
s=s[:i]+''' static int effect(CompoundTag a,int skill){return Wardrobe.bonus(Wardrobe.worn(a),skill)+(pet(a).skill==skill?power(a):pet(a).second()==skill?(power(a)+1)/2:0);}
'''+s[b:]
s=s.replace('if(Set.of("incubate","kit","trip")','if(Set.of("unlock","apply").contains(op))return Wardrobe.change(p,r);\n  if(Set.of("incubate","trip")')
s=s.replace('if(r.op().equals("hatch")','''if(r.op().equals("instant")&&i>=0&&i<4&&d.getInt("queue"+i)>0&&pets(d).size()<1200){
    int id=Wardrobe.finish(p,s,i);d.putLong("due"+i,System.currentTimeMillis()+60000);send(p,false,0,0,"",new int[]{id});return;
   }
   if(r.op().equals("hatch")''').replace('pets(d).size()+q<=1200','pets(d).size()+Wardrobe.queued(d)+q<=1200')
s=s.replace('result.putString("name",','result.putInt("unlocked",Wardrobe.owned(a)|Wardrobe.owned(b)|Wardrobe.owned(c));result.putInt("outfit",Wardrobe.worn(a));result.putString("name",')
p.write_text(s)
p=j/'Companion.java';s=p.read_text().replace(' int slot,uid;', ' static final EntityDataAccessor<Integer> OUTFIT=SynchedEntityData.defineId(Companion.class,EntityDataSerializers.INT);\n int slot,uid;').replace('entityData.define(LOOK,0);','entityData.define(LOOK,0);entityData.define(OUTFIT,0);').replace('uid=a.getInt','entityData.set(OUTFIT,Wardrobe.worn(a));uid=a.getInt');p.write_text(s)
p=j/'CompanionRenderer.java';s=p.read_text().replace('boxes=read();','boxes=read("companions"),gear=read("costumes");').replace('float[][][] read(){','float[][][] read(String file){').replace('/starling/companions.json','/starling/"+file+".json')
a=s.index('    var vertex=');b=s.index('    for(float[] a:boxes[n])');c=s.index('    pose.popPose();\n    if(Minecraft')
s=s[:a]+'''    model(n,g,c.getEntityData().get(Companion.OUTFIT),age,step,pose,buffers,light);
'''+s[c:s.rfind('}')]+'''
 static void model(int n,int g,int mask,float age,float step,PoseStack pose,MultiBufferSource buffers,int light){
   var vertex=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));
   draw(boxes[n],g,age,step,pose,vertex,light);
   String kind=Pets.roster[n].type();
   boolean low=Set.of("turtle","frog","axolotl","spider","hog").contains(kind),big=kind.equals("golem"),bird=Set.of("bird","griffin","bat").contains(kind),round=Set.of("bee","pumpkin","ghost","squid","duck","owl").contains(kind);
   float h=big?18:low?7.6f:bird||kind.equals("snake")?14:round?11.5f:Set.of("deer","pegasus").contains(kind)?15:13;
   float z=big||round?0:low?-5:bird||kind.equals("snake")?-1.6f:-4;
   for(int k=0;k<16;k++)if((mask&(1<<k))!=0){
    pose.pushPose();
    boolean glasses=k==1||k==8,neck=Wardrobe.slot[k]==2;
    float y=glasses?h-(low?2:big||bird?3:3.85f):neck?h-(low?4:big?6:7):k==12?h+4:Wardrobe.slot[k]==1||k==14?h-5:h;
    pose.translate(0,y,Wardrobe.slot[k]==1||k==14?2.45f:z);
    float scale=big?.88f:round?1.13f:bird?.82f:1;
    pose.scale(scale,low?.77f:1,kind.equals("bee")?1.4f:low?.76f:scale);
    draw(gear[k],0,age,0,pose,vertex,light);pose.popPose();
   }
 }
 static void draw(float[][] parts,int g,float age,float step,PoseStack pose,VertexConsumer vertex,int light){
'''+s[b:c].replace('boxes[n]','parts')+' }\n}\n'
p.write_text(s)
