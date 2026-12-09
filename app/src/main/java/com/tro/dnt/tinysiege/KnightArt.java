package com.tro.dnt.tinysiege;
import android.graphics.*;
import android.util.Base64;
import java.util.*;
import static com.tro.dnt.tinysiege.BattleWorld.*;

// Artwork derived directly from the approved variant 1; no gameplay changes.
// Atlas: full original pose, reconstructed body, shield, sword. 54 x 80 per cell.
final class KnightArt {
 static final int W=54,H=80;
 static final String PNG="iVBORw0KGgoAAAANSUhEUgAAANgAAABQCAMAAABMHUtqAAAAwFBMVEXhplE0KCuVbE/t39ell5yzhk4bJk5tZWaOXDB0TTrIusNfOSfFejEpO4PJr6L01qb1xl2+hDnrqT07UHA4TKFGVYoAAAAaExgRCw8wRowqOGx1Zm1VSE6Whoy1pasvJi/opUdmVViklpojKk8rQnuFdXgjGBwoMlhONzCrmqNvRzRrXGTMhza0dDbZlTjWmEmoaTKLeoLx5+0zVJPUxs7npDsbGCfFtbpHKyMmHCFIPELJikjkmzj59vZdUVeIVjO4GvUnAAAAQHRSTlP/////////////////////////////AP//////////////////////////////////////////////////////15ytDAAAColJREFUeNrdXNl24rgWtYEwpFJV3X3vRbI12LLxPAFhHv//r+4RhITBDm71Wn5oPSSLkM3eW8M5R5ITbfgvbVrpT9FNq/tZaqgmjXHMO79msr0uecepKVIN1agxhig0zyNkwiaTJKknUQ3VsDEhCCWdiE+jSUKiusZUUI0ac5A4HASJImfKJ4yQehLVUI0aQx6lhBAnYlM+43UnlRqqYWNCMCnRmS5nUd2+V0M1bOxwlhjNlpzXN6aCatQYTkSyoZ3X1+V0OuO8ZhhQQzVrjNJQp8xHGPmMw7d6xpRQTRpDBPLRhjLOZ/v9a8R5rb5XQzVrzKOnBqulwzlv1VstaqjmjSUEUm2Hv/49Y38b1awxSg8HyEgMRx3MuWXVM6aEatZYSDdTKTGSXR8lNUdMCdWkMcQYpZasIVi0fI0iUUuiGqoxYxjRNUKgD7GEONhhMKnw0+JIDdWkMUdOpZnMRBh7UMlC7Ob86aRSQzVnDIHAScdhrTbGSIc9MIn4kkcRZfgbjWqoJo3hDvS74zjtNpnhge5bluUjCzYhPbQhlWWEGqpRYw5JGHOiaZtHHsyrvo6oZcHSgRnGSeWCUUM1aQxDfp1M+HQ6lZU5x+Oxhi0qLISPmMN+n5YPmBKqUWPoABLluo+iyYRGfpemmq21+lm+GOOll+gfvY+hfQ1EXZRau+VSNAb93GaTiHcYY17CfNM0//xT0+y3LMhQ6Al9fT5hw7rlfy2deii1ds+lbow70PUg0BMEj1PDMLrdbtAdjfo/sAezS54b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";
 final Bitmap[] atlas=new Bitmap[2];
 final Paint paint=new Paint();
 final Rect source=new Rect();
 final RectF dest=new RectF();
 final IdentityHashMap<Unit,Boolean> seen=new IdentityHashMap<>();
 final ArrayList<Fall> fallen=new ArrayList<>();
 static final class Fall {float x,y,born;int team,face;Fall(Unit u,float time){x=u.x;y=u.y;team=u.team;face=u.face;born=time;}}
 KnightArt(){
  byte[] raw=Base64.decode(PNG,Base64.DEFAULT);
  Bitmap blue=BitmapFactory.decodeByteArray(raw,0,raw.length);
  if(blue==null||blue.getWidth()!=W*4||blue.getHeight()!=H)throw new IllegalStateException("Knight atlas invalid");
  atlas[0]=blue;
  Bitmap red=blue.copy(Bitmap.Config.ARGB_8888,true);
  int[] pixels=new int[W*4*H];red.getPixels(pixels,0,W*4,0,0,W*4,H);
  float[] hsv=new float[3];
  for(int i=0;i<pixels.length;i++){int a=Color.alpha(pixels[i]);if(a==0)continue;Color.colorToHSV(pixels[i],hsv);
   if(hsv[0]>194&&hsv[0]<260&&hsv[1]>.34f){hsv[0]=7;hsv[1]=Math.min(.82f,hsv[1]*1.10f);pixels[i]=Color.HSVToColor(a,hsv);}
  }
  red.setPixels(pixels,0,W*4,0,0,W*4,H);atlas[1]=red;
  paint.setFilterBitmap(false);paint.setAntiAlias(false);
 }
 void reset(){seen.clear();fallen.clear();}
 void update(BattleWorld world){
  for(Iterator<Unit> it=seen.keySet().iterator();it.hasNext();){Unit u=it.next();if(u.hp<=0){fallen.add(new Fall(u,world.time));it.remove();}}
  for(Unit u:world.units)if(u.hp>0)seen.put(u,Boolean.TRUE);
  if(world.player.hp>0)seen.put(world.player,Boolean.TRUE);
  for(int i=fallen.size()-1;i>=0;i--)if(world.time-fallen.get(i).born>1.35f)fallen.remove(i);
 }
 void piece(Canvas c,int team,int part,int l,int t,int r,int b,float dx,float dy){
  source.set(part*W+l,t,part*W+r,b);dest.set(l+dx,t+dy,r+dx,b+dy);
  c.drawBitmap(atlas[team==1?0:1],source,dest,paint);
 }
 void full(Canvas c,int team,int part){piece(c,team,part,0,0,W,H,0,0);}
 void begin(Canvas c,float x,float y,int face){c.save();c.translate(x,y);c.scale(face<0?-.47f:.47f,.47f);c.translate(-25,-80);}
 void draw(Canvas c,Unit u,float time){
  begin(c,u.x,u.y,u.face);
  boolean walking=Math.abs(u.vx)>4||u.climbing;
  float stride=walking?(float)Math.sin(u.walk*.21f):0;
  float bob=walking?(float)Math.abs(Math.sin(u.walk*.21f))*2:0;
  boolean guard=u.guard>0,wind=u.windup>0,attack=u.attack>.31f,repair=u.repair>0,hit=u.flash>0&&!guard;
  if(hit)c.rotate(-7,24,65);
  if(!walking&&!guard&&!wind&&!attack&&!repair&&!hit){full(c,u.team,0);}
  else {
   // Keep the same helmet/torso proportions in every animation.
   if(guard){c.translate(-2,2);c.rotate(-4,24,65);}
   if(attack&&!wind)c.rotate(5,24,65);
   if(walking){
    int d=Math.round(stride*3);float lift1=stride>0?1:0,lift2=stride<0?1:0;
    piece(c,u.team,1,0,63,25,80,d,-lift1);
    piece(c,u.team,1,29,63,54,80,-d,-lift2);
    piece(c,u.team,1,25,63,29,80,0,0);
    piece(c,u.team,1,0,0,54,65,0,-bob);
   }else full(c,u.team,1);
   float angle=0;
   if(wind)angle=-105f;
   else if(repair)angle=-55+(float)Math.sin(time*21)*45;
   else if(attack)angle=-22+Math.max(0,Math.min(1,(.58f-u.attack)/.27f))*52;
   else if(guard)angle=22;
   else if(walking)angle=stride*7;
   c.save();c.translate(0,-bob);c.rotate(angle,13,51);full(c,u.team,3);c.restore();
   if(guard)piece(c,u.team,2,0,0,W,H,-3,-8);
   else piece(c,u.team,2,0,0,W,H,attack?2:0,-bob);
  }
  c.restore();
 }
 void corpses(Canvas c,float time){
  for(Fall f:fallen){float t=time-f.born;float frac=Math.max(0,Math.min(1,t/.30f));
   c.save();c.translate(f.x,f.y);c.rotate(-f.face*88*frac);begin(c,0,0,f.face);paint.setAlpha((int)(255*Math.min(1,(1.35f-t)/.30f)));full(c,f.team,0);paint.setAlpha(255);c.restore();c.restore();
  }
 }
}
