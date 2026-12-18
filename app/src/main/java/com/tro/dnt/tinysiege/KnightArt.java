package com.tro.dnt.tinysiege;
import android.graphics.*;
import android.util.Base64;
import java.util.*;
import static com.tro.dnt.tinysiege.BattleWorld.*;

// Nine original-reference frames per class, aligned to the ground plane.
final class KnightArt {
 static final int W=44,H=36;
 static final String PNG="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";
 final Bitmap[] atlas=new Bitmap[2];
 final Paint paint=new Paint();
 final Rect src=new Rect();
 final RectF dst=new RectF();
 final IdentityHashMap<Unit,Boolean> seen=new IdentityHashMap<>();
 final ArrayList<Fall> fallen=new ArrayList<>();
 static final class Fall {float x,y,born;int team,face;boolean archer;Fall(Unit u,float time){x=u.x;y=u.y;team=u.team;face=u.face;archer=u.archer;born=time;}}
 KnightArt(){
  byte[] raw=Base64.decode(PNG,Base64.DEFAULT);Bitmap blue=BitmapFactory.decodeByteArray(raw,0,raw.length);
  if(blue==null||blue.getWidth()!=396||blue.getHeight()!=72)throw new IllegalStateException("invalid sprites");
  atlas[0]=blue;Bitmap red=blue.copy(Bitmap.Config.ARGB_8888,true);
  int[] px=new int[396*72];red.getPixels(px,0,396,0,0,396,72);float[] hsv=new float[3];
  for(int i=0;i<px.length;i++){int alpha=Color.alpha(px[i]);if(alpha==0)continue;Color.colorToHSV(px[i],hsv);if(hsv[0]>194&&hsv[0]<255&&hsv[1]>.39f){hsv[0]=6;hsv[1]=Math.min(.85f,hsv[1]*1.06f);px[i]=Color.HSVToColor(alpha,hsv);}}
  red.setPixels(px,0,396,0,0,396,72);atlas[1]=red;paint.setFilterBitmap(false);paint.setAntiAlias(false);
 }
 void reset(){seen.clear();fallen.clear();guardLift.clear();}
 void update(BattleWorld world){
  for(Iterator<Unit> it=seen.keySet().iterator();it.hasNext();){Unit u=it.next();if(u.hp<=0){fallen.add(new Fall(u,world.time));guardLift.remove(u);it.remove();}}
  for(Unit u:world.units)if(u.hp>0)seen.put(u,Boolean.TRUE);
  if(world.player.hp>0)seen.put(world.player,Boolean.TRUE);
  for(int i=fallen.size()-1;i>=0;i--)if(world.time-fallen.get(i).born>1.8f)fallen.remove(i);
 }
 void region(Canvas c,int team,boolean archer,int index,int l,int t,int r,int b,int dx,int dy){
  int row=archer?H:0;src.set(index*W+l,row+t,index*W+r,row+b);
  dst.set(l+dx-22,t+dy-35,r+dx-22,b+dy-35);c.drawBitmap(atlas[team==1?0:1],src,dst,paint);
 }
 void shield(Canvas c,int team,int dx,int dy){
  // Isolate the shield silhouette, without copying the knight's head or limbs.
  c.save();Path mask=new Path();
  mask.moveTo(24+dx-22,16+dy-35);mask.lineTo(34+dx-22,16+dy-35);mask.lineTo(36+dx-22,21+dy-35);
  mask.lineTo(36+dx-22,28+dy-35);mask.lineTo(33+dx-22,32+dy-35);mask.lineTo(29+dx-22,34+dy-35);
  mask.lineTo(24+dx-22,29+dy-35);mask.lineTo(23+dx-22,20+dy-35);mask.close();c.clipPath(mask);
  region(c,team,false,3,23,16,36,34,dx,dy);c.restore();
 }
 // New locomotion is articulated: the torso stays upright while the feet
 // alternate contact and swing phases. All drawing uses the sprite's pixel grid.
 void pixel(Canvas c,int x,int y,int w,int h,int color){paint.setColor(color);c.drawRect(x-22,y-35,x-22+w,y-35+h,paint);paint.setColor(Color.WHITE);}
 void leg(Canvas c,Unit u,int hip,int foot,int footY,boolean far){
  // Short legs with a bent knee; feet never rotate. Stance slides backward
  // relative to the moving body, swing returns forward above the ground.
  int dark=0xff292629,mid=u.archer?(far?0xff60462e:0xff80603c):(far?0xff54565e:0xff85858e),light=u.archer?0xffb18a52:0xffb7b7bd;
  int knee=Math.round(hip+(foot-hip)*.48f)+(footY<34?1:0),ky=30-(35-footY)/2;
  for(int n=0;n<=3;n++){float t=n/3f;int x=Math.round(hip+(knee-hip)*t),y=Math.round(27+(ky-27)*t);pixel(c,x-1,y-1,4,3,dark);pixel(c,x,y,2,2,mid);}
  for(int n=0;n<=3;n++){float t=n/3f;int x=Math.round(knee+(foot-knee)*t),y=Math.round(ky+(footY-3-ky)*t);pixel(c,x-1,y,4,3,dark);pixel(c,x,y,2,2,mid);}
  pixel(c,foot-1,footY-3,6,3,dark);pixel(c,foot,footY-3,4,2,mid);pixel(c,foot+1,footY-3,3,1,light);
 }
 void runFrame(Canvas c,Unit u,int phase){
  // Contact -> passing -> toe-off -> forward swing. The feet travel in
  // opposite phases, but the planted foot always sweeps FRONT TO BACK.
  int[] offsets={4,2,0,-2,-4,-3,0,3};
  int[] soles={35,35,35,35,35,33,32,33};
  int a=phase&7,b=(a+4)&7;
  leg(c,u,17,17+offsets[b],soles[b],true);
  leg(c,u,21,21+offsets[a],soles[a],false);
  // Keep the original torso, armor and weapon. A tiny upper-body bounce
  // at each contact is independent of the grounded boots.
  // Upper body moves independently around the hip; legs remain planted.
  float cycle=a*(float)Math.PI/4f;
  int bob=Math.round((float)Math.cos(cycle*2)*1.15f);
  c.save();c.translate(0,bob);c.rotate(3.5f+2.0f*(float)Math.sin(cycle),-2,-8);
  region(c,u.team,u.archer,0,0,0,W,28,0,0);
  if(u.archer){
   region(c,u.team,true,0,31,28,37,32,0,0);
   region(c,u.team,true,0,28,32,36,35,0,0);
  }else{
   region(c,u.team,false,0,26,28,36,31,0,0);
   region(c,u.team,false,0,23,31,34,34,0,0);
  }
  c.restore();
 }
 void idleFrame(Canvas c,Unit u,float time){
  // Visible two-to-three pixel chest/shoulder motion; boots stay anchored.
  int rise=Math.round(1.5f*(1+(float)Math.sin(time*3.1f+u.x*.009f)));
  region(c,u.team,u.archer,0,0,28,W,H,0,0);
  int row=u.archer?H:0;src.set(0,row,W,row+28);
  dst.set(-22,-35-rise,W-22,28-35);
  c.drawBitmap(atlas[u.team==1?0:1],src,dst,paint);
 }
 void raisedShield(Canvas c,int team,int lift){
  // The lowered shield is never drawn in this pose: one shield, lifted over the visor.
  region(c,team,false,0,0,0,24,H,0,0);
  int y=16-lift;int rim=0xffb59455,bright=0xffebce85,shadow=0xff4b3b32,fill=team==1?0xff326eac:0xffb54a43;
  pixel(c,21,19,6,5,0xff444b54);pixel(c,22,18,4,3,0xffa4adb3);
  pixel(c,25,y,10,2,shadow);pixel(c,23,y+2,14,12,shadow);pixel(c,25,y+14,10,3,shadow);pixel(c,27,y+17,6,2,shadow);
  pixel(c,25,y+1,10,2,bright);pixel(c,24,y+3,12,10,rim);pixel(c,26,y+13,8,3,rim);pixel(c,28,y+16,4,2,rim);
  pixel(c,26,y+3,8,10,fill);pixel(c,28,y+13,4,2,fill);pixel(c,29,y+5,2,7,bright);pixel(c,27,y+7,6,2,bright);
 }
 final IdentityHashMap<Unit,Float> guardLift=new IdentityHashMap<>();
 void frame(Canvas c,int team,boolean archer,int index,float x,float y,int face){
  c.save();c.translate(x,y);c.scale(face<0?-1.16f:1.16f,1.16f);
  region(c,team,archer,index,0,0,W,H,0,0);c.restore();
 }
 void draw(Canvas c,Unit u,float time){
  boolean walking=Math.abs(u.vx)>4||u.climbing;int index=0;
  if(u.hp<=0){guardLift.remove(u);return;}
  float g=guardLift.containsKey(u)?guardLift.get(u):0;
  float target=!u.archer&&u.guard>0&&u.stun<=0?9:0;
  g+=Math.max(-3,Math.min(3,target-g));guardLift.put(u,g);
  c.save();c.translate(u.x,u.y);c.scale(u.face<0?-1.16f:1.16f,1.16f);
  if(g>.1f&&!u.archer&&u.stun<=0){raisedShield(c,u.team,Math.round(g));c.restore();return;}
  if(u.stun>0||u.flash>0)index=6;
  else if(u.archer){
   if(u.charging)index=u.charge>=CHARGE_TIME*.5f?4:3;
   else if(u.windup>0)index=u.windup>.18f?3:4;
   else if(u.shootFlash>0)index=5;
   else if(!u.grounded&&!u.climbing)index=2;
   else if(walking){runFrame(c,u,(int)(u.walk/12.5f));c.restore();return;}
  }else if(u.slamming||u.slamFlash>0||u.dash>0)index=5;
  else if(u.charging||u.windup>0)index=4;
  else if(u.slashFlash>0)index=5;
  else if(!u.grounded&&!u.climbing)index=2;
  else if(walking){runFrame(c,u,(int)(u.walk/12.5f));c.restore();return;}
  if(index==0)idleFrame(c,u,time);else region(c,u.team,u.archer,index,0,0,W,H,0,0);c.restore();
 }
 void corpses(Canvas c,float time){for(Fall f:fallen){float t=time-f.born;paint.setAlpha((int)(255*Math.max(0,Math.min(1,(1.8f-t)/.4f))));frame(c,f.team,f.archer,t<.22f?7:8,f.x,f.y,f.face);paint.setAlpha(255);}}
}
