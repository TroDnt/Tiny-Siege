package com.tro.dnt.tinysiege;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.util.SparseIntArray;
import java.util.*;
import static com.tro.dnt.tinysiege.BattleWorld.*;

public class MainActivity extends Activity {
 Game game;
 public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(128);getWindow().getDecorView().setSystemUiVisibility(5894);game=new Game(this);setContentView(game);}
 protected void onResume(){super.onResume();if(game!=null)game.resumeGame();}
 protected void onPause(){if(game!=null)game.pauseGame();super.onPause();}
 protected void onDestroy(){if(game!=null)game.audio.release();super.onDestroy();}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)getWindow().getDecorView().setSystemUiVisibility(5894);}
 static final class Game extends View {
  final BattleWorld world=new BattleWorld(); final SiegeAudio audio; final Paint p=new Paint();final SparseIntArray held=new SparseIntArray();
  final RectF[] buttons=new RectF[9]; final Typeface font=Typeface.create("sans-serif-condensed",Typeface.BOLD);
  Bitmap bitmap;Canvas c;int W=640,H=360,mode=WOOD;boolean portrait,paused;
  float camX,camY,zoom=1,scale=1,ox,oy,top=52,bottom,acc,shakeX;long last;int lastTile=-1;
  Game(Activity a){super(a);audio=new SiegeAudio(a);for(int i=0;i<9;i++)buttons[i]=new RectF();setFocusable(true);}
  void resumeGame(){paused=false;last=0;audio.resume();invalidate();}
  void pauseGame(){paused=true;held.clear();audio.pause();}
  protected void onSizeChanged(int w,int h,int ow,int oh){if(w<=0||h<=0)return;portrait=h>w;
   if(portrait){W=360;H=Math.round(360f*h/w);}else{H=360;W=Math.round(360f*w/h);}
   if(bitmap!=null)bitmap.recycle();bitmap=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);c=new Canvas(bitmap);held.clear();layout();camera(1);}
  void layout(){float pad=7,gap=5;bottom=H-(portrait?132:86);
   float y=H-(portrait?94:48);int n=portrait?4:7;float bw=(W-pad*2-gap*(n-1))/n;
   for(int i=0;i<7;i++){int col=portrait?(i<3?i:i-3):i;float yy=y+(portrait&&i>=3?46:0);buttons[i].set(pad+col*(bw+gap),yy,pad+col*(bw+gap)+bw,yy+40);}
   if(portrait)buttons[2].right=W-pad;
   buttons[7].set(W-50,5,W-5,28);buttons[8].set(W-102,5,W-54,28);
   zoom=portrait?Math.max(.95f,Math.min(1.38f,(bottom-top)/350f)):.93f;
  }
  boolean down(int k){return held.indexOfValue(k)>=0;}
  float clamp(float n,float a,float b){return Math.max(a,Math.min(b,n));}
  void camera(float amount){float vw=W/zoom,vh=(bottom-top)/zoom;float aimX=clamp(world.player.x-vw*.48f,0,Math.max(0,WIDTH-vw));
   float aimY=clamp(world.player.y-vh*.71f,0,Math.max(0,HEIGHT-vh));camX+=(aimX-camX)*amount;camY+=(aimY-camY)*amount;}
  void reset(){world.reset();mode=WOOD;held.clear();acc=0;camera(1);}
  void rect(float x,float y,float w,float h,int color){if(w<=0||h<=0)return;p.setColor(color);c.drawRect((int)Math.floor(x),(int)Math.floor(y),(int)Math.ceil(x+w),(int)Math.ceil(y+h),p);}
  void text(String s,float x,float y,int size,int color){p.setTypeface(font);p.setTextSize(size);p.setColor(color);p.setAntiAlias(true);c.drawText(s,x,y,p);p.setAntiAlias(false);}
  void centered(String s,float x,float y,int size,int color){p.setTypeface(font);p.setTextSize(size);text(s,x-p.measureText(s)/2,y,size,color);}
  void polygon(int color,float... xy){Path q=new Path();q.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)q.lineTo(xy[i],xy[i+1]);q.close();p.setColor(color);c.drawPath(q,p);}
  void sky(){int viewH=(int)(bottom-top);for(int y=0;y<viewH;y+=3){float f=y/(float)Math.max(1,viewH);rect(0,top+y,W,3,Color.rgb((int)(69+113*f),(int)(113+78*f),(int)(153+52*f)));}
   float sunX=W*.77f-camX*.025f,sunY=top+viewH*.19f;rect(sunX-13,sunY-18,26,36,0xfff7dba0);rect(sunX-18,sunY-13,36,26,0xfff7dba0);
   for(int i=0;i<14;i++){float x=(i*173-camX*.12f+world.time*2)%(W+220)-100,y=top+25+(i%4)*17;rect(x,y,65,5,0xffd6e2df);rect(x+8,y-5,42,5,0xffe7e8d9);rect(x+20,y-9,18,4,0xffe7e8d9);}
   for(int k=0;k<2;k++){int col=k==0?0xff78959c:0xff527d81;float base=bottom-(k==0?35:5);
    for(int i=-2;i<20;i++){float x=i*125-camX*(k==0?.17f:.34f);float h=(k==0?90:65)+(i*i*17%55);polygon(col,x,base,x+42,base-h*.72f,x+63,base-h,x+86,base-h*.64f,x+135,base,x+135,bottom,x,bottom);}
   }
  }
  void tree(float x,float y,int variant){rect(x-4,y-63,8,63,0xff51483a);rect(x-2,y-63,3,60,0xff77624a);int dark=variant==0?0xff294e43:0xff3e6350,light=variant==0?0xff47745a:0xff64875b;
   for(int i=0;i<4;i++){int w=14+i*10;float yy=y-90+i*13;rect(x-w/2,yy,w,15,dark);rect(x-w/2+3,yy,w-9,5,light);}rect(x-18,y-10,36,4,0xff465d44);
  }
  void tile(int i,int j,int type){float x=i*T,y=j*T;
   if(type==EARTH){boolean surface=j==world.ground[i];rect(x,y,T,T,0xff644c3b);rect(x+2,y+2,20,20,0xff785b43);
    int n=(i*37+j*19)&7;rect(x+2+n,y+8,5,3,0xff937154);rect(x+15,y+17-n,4,2,0xff4e4037);
    if(surface){rect(x,y,T,5,0xff436541);rect(x,y,T,3,0xff82a657);rect(x+3+n,y+4,3,4,0xff526e3e);if(i%6==0){rect(x+16,y-4,2,5,0xff87a862);rect(x+14,y-5,6,2,0xff9fb574);}}
    return;
   }
   int base=type==WOOD?0xffa46b3c:world.owner[i][j]<0?0xff9e7771:0xff8795a2;
   rect(x,y,T,T,0xff3d4149);rect(x+1,y+1,T-2,T-2,base);rect(x+2,y+2,T-4,3,type==WOOD?0xffd4a063:0xffbfc6c7);
   if(type==WOOD){for(int k=0;k<3;k++){rect(x+3+k*7,y+5,1,16,0xff714f37);rect(x+4+k*7,y+8+(i+k)%5,3,1,0xffd2a16c);}rect(x+3,y+18,18,2,0xff684d3a);}
   else{rect(x+2,y+12,T-4,2,0xff626a73);rect(x+11,y+4,2,8,0xff626a73);rect(x+6,y+14,2,7,0xff626a73);rect(x+18,y+14,2,7,0xff626a73);}
   int max=type==WOOD?48:100;if(world.hp[i][j]<max*.7){rect(x+9,y+5,2,7,0xff4d4140);rect(x+11,y+11,5,2,0xff4d4140);if(world.hp[i][j]<max*.35){rect(x+15,y+13,2,8,0xff4d4140);rect(x+5,y+19,10,2,0xff4d4140);}}
  }
  void core(int team){float x=world.coreX(team),y=world.coreY(team);int co=team==1?0xff4db4f0:0xffe26155;
   rect(x-17,y-5,34,5,0xff414957);rect(x-12,y-9,24,4,0xffa8a29a);float bob=(float)Math.sin(world.time*3)*2;
   polygon(co,x,y-40+bob,x+12,y-25+bob,x+9,y-12+bob,x-9,y-12+bob,x-12,y-25+bob);
   polygon(0xffe1f5e2,x,y-38+bob,x-8,y-25+bob,x-4,y-15+bob,x+2,y-26+bob);
   float flagY=y-151;rect(x-1,flagY,3,40,0xff5b493a);for(int k=0;k<5;k++){float dy=(float)Math.sin(world.time*4-k*.8)*2;rect(x+2+k*5,flagY+dy,5,15,co);}
  }
  void unit(Unit u){float x=u.x,y=u.y;boolean moving=Math.abs(u.vx)>4,attack=u.attack>.36f;
   int dir=u.face,coat=u.engineer?0xffd8a650:u.team==1?0xff397bb7:0xffba5146,trim=u.engineer?0xfff1ce80:u.team==1?0xff80c4ed:0xfff29780;
   c.save();c.translate(x,y);if(dir<0)c.scale(-1,1);
   int step=moving?(int)(Math.sin(u.walk*.23)*3):0;
   if(u.grounded){rect(-10,-2,20,2,0xff4e493d);}rect(-7,-9+step,6,9-step,0xff394151);rect(2,-9-step,6,9+step,0xff394151);rect(-8,-3+step,7,3,0xff242e39);rect(2,-3-step,8,3,0xff242e39);
   rect(-8,-22,16,14,coat);rect(-8,-22,16,3,trim);rect(-8,-13,16,3,0xff514237);rect(-2,-13,4,3,0xffe6bb65);
   rect(-6,-31,13,10,0xffdba77c);rect(-8,-34,16,7,u.engineer?0xff765638:0xff627586);rect(-6,-35,12,2,u.engineer?0xffb58c51:0xffb4c1c5);rect(-9,-28,18,2,u.engineer?0xffa87c44:0xff354c60);rect(3,-25,2,2,0xff29333d);
   rect(6,-20,5,9,trim);rect(8,-13,4,4,0xffdfb28c);
   if(u.engineer){rect(-12,-22,5,13,0xff795c3d);rect(11,-17,3,14,0xff855936);rect(8,-19,9,5,0xffa5acaa);}
   else{rect(-12,-22,6,13,0xff526d85);rect(-12,-22,6,2,trim);if(attack){polygon(0xffe3e6d5,10,-13,27,-22,29,-20,13,-10);rect(10,-15,3,7,0xffc99b52);rect(24,-26,3,3,0xfff8df9f);}else{rect(11,-27,3,14,0xffc9d2cc);rect(10,-13,5,2,0xffd5aa58);rect(12,-11,2,5,0xff684c36);}}
   if(u.flash>0){rect(-8,-21,16,3,0xffffe4c1);}
   c.restore();if(!u.engineer){rect(x-10,y-42,20,3,0xff33434b);rect(x-10,y-42,20*Math.max(0,u.hp)/65f,3,u.team==1?0xff8ed1b0:0xffe89a75);}
  }
  void scene(){sky();c.save();c.clipRect(0,top,W,bottom);c.translate(shakeX,top);c.scale(zoom,zoom);c.translate(-camX,-camY);
   int from=Math.max(0,(int)(camX/T)-2),to=Math.min(N,(int)((camX+W/zoom)/T)+3);
   for(int i=from;i<to;i++)if(i%7==2&&i>10&&i<71)tree(i*T+9,world.floor(i*T+9),i%2);
   for(int i=from;i<to;i++)for(int j=Math.max(0,(int)(camY/T)-1);j<Math.min(R,(int)((camY+(bottom-top)/zoom)/T)+2);j++)if(world.tile[i][j]!=0)tile(i,j,world.tile[i][j]);
   core(1);core(-1);for(Unit u:world.units)if(u.x>=camX-40&&u.x<=camX+W/zoom+40)unit(u);
   for(Debris d:world.debris){c.save();c.translate(d.x,d.y);c.rotate(d.angle);rect(-10,-10,20,20,d.type==WOOD?0xffa46b3c:0xff929ba2);rect(-9,-9,18,3,0xffd2c2ac);c.restore();}
   for(Spark s:world.sparks)rect(s.x,s.y,3,3,s.color);
   unit(world.player);float x=world.player.x,y=world.player.y;polygon(0xffffd981,x-5,y-46,x+5,y-46,x,y-40);
   c.restore();
  }
  void button(int i,String s,boolean on){RectF b=buttons[i];rect(b.left,b.top,b.width(),b.height(),0xff15212a);rect(b.left+1,b.top+1,b.width()-2,b.height()-3,on?0xff9f7540:0xff344d5b);rect(b.left+2,b.top+2,b.width()-4,2,on?0xffe6c17b:0xff6d8992);int fs=i>=7?10:14;p.setTypeface(font);p.setTextSize(fs);while(fs>9&&p.measureText(s)>b.width()-6)p.setTextSize(--fs);centered(s,b.centerX(),b.centerY()+fs*.33f,fs,0xfff1e5c9);}
  void hud(){rect(0,0,W,top,0xff203342);rect(0,top-2,W,2,0xff7b9a96);
   text("TINY SIEGE",8,19,14,0xfff1e3c5);text("Золото "+(int)world.gold,portrait?111:140,19,13,0xffffd382);button(7,"Заново",false);button(8,audio.muted?"Звук -":"Звук +",!audio.muted);
   float bw=(W-25)/2f;text("Синие "+Math.max(0,world.blue),8,36,11,0xffa6d7fa);text("Красные "+Math.max(0,world.red),W/2f+4,36,11,0xffffb3a5);rect(8,40,bw,6,0xff14242e);rect(8,40,bw*Math.max(0,world.blue)/300f,6,0xff4a9fdb);rect(W/2f+4,40,bw,6,0xff14242e);rect(W/2f+4,40,bw*Math.max(0,world.red)/300f,6,0xffd96956);
   rect(0,bottom,W,H-bottom,0xff20303c);float mx=8,my=bottom+5,mw=W-16;rect(mx,my,mw,13,0xff111f2a);
   for(int i=0;i<N;i++){float sx=mx+mw*i/N,hh=3+(20-world.ground[i])*1.1f;rect(sx,my+13-hh,mw/N+1,hh,0xff62785c);}
   rect(mx+mw*world.coreX(1)/WIDTH,my,5,9,0xff5cb0ee);rect(mx+mw*world.coreX(-1)/WIDTH,my,5,9,0xffe27765);for(Unit u:world.units)rect(mx+mw*u.x/WIDTH,my+3,2,4,u.team==1?0xffa0cfff:0xffff9a86);rect(mx+mw*world.player.x/WIDTH,my,3,12,0xffffd071);
   String status="Волна "+world.wave+" • Побеждено "+world.kills+" • Атака через "+(int)Math.ceil(world.enemyClock)+"с";text(status,8,bottom+31,11,0xffe0e6db);
   if(portrait&&world.noticeTime>0)text(world.notice.length()>48?world.notice.substring(0,48):world.notice,8,top+16,12,0xffffd987);
   else if(!portrait&&world.noticeTime>0)text(world.notice,Math.max(W*.51f,265),bottom+31,11,0xffffd987);
   button(0,"◀",down(1));button(1,"▶",down(2));button(2,"Прыжок",down(3));button(3,"Дерево 5",mode==WOOD);button(4,"Камень 10",mode==STONE);button(5,"Ломать",mode==0);button(6,"Солдат 25",false);
   if(world.outcome!=0){float yy=(bottom+top)/2-60;rect(0,top,W,bottom-top,0x8a13202c);rect(W/2f-145,yy,290,120,0xff253b49);centered(world.outcome==1?"ПОБЕДА!":"КРЕПОСТЬ ПАЛА",W/2f,yy+36,22,0xffffd480);centered("Побеждено врагов: "+world.kills,W/2f,yy+62,14,0xffe4eadf);centered("Коснись экрана для новой битвы",W/2f,yy+93,12,0xffe4eadf);}
  }
  protected void onDraw(Canvas out){if(bitmap==null||paused)return;long now=System.nanoTime();float dt=last==0?0:Math.min(.10f,(now-last)/1e9f);last=now;acc+=dt;
   while(acc>=1f/60){world.step(1f/60,(down(2)?1:0)-(down(1)?1:0),down(3));acc-=1f/60;}
   for(int i=0;i<world.sounds.length;i++)if(world.sounds[i]!=0){audio.play(i);world.sounds[i]=0;}
   camera(Math.min(1,dt*9));shakeX=(float)Math.sin(now*.000000073)*world.shake;scene();hud();
   scale=Math.min(getWidth()/(float)W,getHeight()/(float)H);ox=(getWidth()-W*scale)/2;oy=(getHeight()-H*scale)/2;out.drawColor(0xff13202a);p.setFilterBitmap(false);out.drawBitmap(bitmap,null,new RectF(ox,oy,ox+W*scale,oy+H*scale),p);postInvalidateOnAnimation();
  }
  void editAt(float a,float b){if(b<top||b>=bottom)return;float x=camX+(a-shakeX)/zoom,y=camY+(b-top)/zoom;int key=world.col(x)*R+world.row(y);if(key!=lastTile){world.edit(x,y,mode);lastTile=key;}}
  public boolean onTouchEvent(MotionEvent e){int action=e.getActionMasked(),idx=e.getActionIndex(),id=e.getPointerId(idx);if(action==MotionEvent.ACTION_CANCEL){held.clear();lastTile=-1;return true;}
   if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP){held.delete(id);lastTile=-1;return true;}
   if(action==MotionEvent.ACTION_MOVE){for(int i=0;i<e.getPointerCount();i++)if(held.get(e.getPointerId(i))==4)editAt((e.getX(i)-ox)/scale,(e.getY(i)-oy)/scale);return true;}
   if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){float a=(e.getX(idx)-ox)/scale,b=(e.getY(idx)-oy)/scale;if(world.outcome!=0){reset();return true;}
    for(int i=0;i<9;i++)if(buttons[i].contains(a,b)){if(i<3)held.put(id,i+1);else if(i<=5){mode=i==5?0:i-2;audio.play(0);}else if(i==6)world.hire();else if(i==7)reset();else audio.toggle();return true;}
    if(b>=top&&b<bottom){held.put(id,4);lastTile=-1;editAt(a,b);}return true;
   }return true;
  }
 }
}
