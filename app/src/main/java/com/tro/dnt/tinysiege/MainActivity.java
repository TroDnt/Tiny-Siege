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
  Bitmap bitmap;Canvas c;int W=640,H=360;boolean portrait,paused;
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
   zoom=portrait?.94f:.84f;
  }
  boolean down(int k){return held.indexOfValue(k)>=0;}
  float clamp(float n,float a,float b){return Math.max(a,Math.min(b,n));}
  void camera(float amount){float vw=W/zoom,vh=(bottom-top)/zoom;float aimX=clamp(world.player.x-vw*.48f,0,Math.max(0,WIDTH-vw));
   float aimY=world.player.y-vh*.77f;aimY=Math.max(-140,Math.min(HEIGHT-vh,aimY));camX+=(aimX-camX)*amount;camY+=(aimY-camY)*amount;}
  void reset(){world.reset();held.clear();acc=0;camera(1);}
  void rect(float x,float y,float w,float h,int color){if(w<=0||h<=0)return;p.setColor(color);c.drawRect((int)Math.floor(x),(int)Math.floor(y),(int)Math.ceil(x+w),(int)Math.ceil(y+h),p);}
  void text(String s,float x,float y,int size,int color){p.setTypeface(font);p.setTextSize(size);p.setColor(color);p.setAntiAlias(true);c.drawText(s,x,y,p);p.setAntiAlias(false);}
  void centered(String s,float x,float y,int size,int color){p.setTypeface(font);p.setTextSize(size);text(s,x-p.measureText(s)/2,y,size,color);}
  void polygon(int color,float... xy){Path q=new Path();q.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)q.lineTo(xy[i],xy[i+1]);q.close();p.setColor(color);c.drawPath(q,p);}
  int teamColor(int team){return team==1?0xff4c99db:team==-1?0xffc95347:0xffc6b38a;}
  int hash(int n){n=(n^61)^(n>>>16);n*=9;n=n^(n>>>4);n*=0x27d4eb2d;return n^(n>>>15);}
  void sky(){int vh=(int)(bottom-top);for(int y=0;y<vh;y+=3){float f=y/(float)Math.max(1,vh);rect(0,top+y,W,3,Color.rgb((int)(79+116*f),(int)(123+78*f),(int)(156+50*f)));}
   float sx=W*.78f-camX*.025f,sy=top+vh*.19f;rect(sx-14,sy-20,28,40,0xfff4dba6);rect(sx-20,sy-14,40,28,0xfff4dba6);
   for(int i=-1;i<12;i++){float x=i*169-camX*.06f+world.time*.65f,y=top+25+(i*i%5)*12;
    rect(x,y+5,64,4,0xffc6d9d8);rect(x+7,y,45,7,0xffe5e8da);rect(x+19,y-5,22,6,0xffe5e8da);}
   for(int k=0;k<3;k++){int co=k==0?0xff8ca9b1:k==1?0xff739398:0xff557a7d;float base=bottom-vh*(k==0?.27f:k==1?.13f:.03f);
    for(int i=-3;i<24;i++){float x=i*115-camX*(.11f+k*.09f),h=vh*(.27f+k*.025f)+(hash(i+9*k)&31);
     polygon(co,x,base,x+20,base-h*.45f,x+43,base-h*.83f,x+60,base-h,x+72,base-h*.76f,x+95,base-h*.35f,x+128,base,x+128,bottom,x,bottom);}
   }
   // distant ruined keep: lower contrast than the foreground, and parallax independent of the playable terrain
   float q=410-camX*.22f,yy=bottom-vh*.31f;int far=0xff779497;
   rect(q,yy-48,65,50,far);rect(q-7,yy-65,23,65,far);rect(q+51,yy-73,22,73,far);
   for(int k=0;k<3;k++){rect(q-7+k*8,yy-70,5,7,far);rect(q+51+k*8,yy-78,5,7,far);}
   rect(q+27,yy-32,8,13,0xff88a4a7);
   for(int layer=0;layer<2;layer++){int col=layer==0?0xff66888a:0xff436a6d;float base=bottom-vh*(layer==0?.10f:.015f);
    for(int i=-3;i<42;i++){int h=hash(i+layer*81);float x=i*(layer==0?29:35)-camX*(layer==0?.30f:.45f),th=30+(h&31)+(layer*11);
     rect(x-1,base-th,3,th,col);for(int k=0;k<4;k++){float ww=6+k*7;rect(x-ww/2,base-th+k*th*.18f,ww,th*.22f,col);}rect(x-4,base-9,8,14,col);}
   }
   rect(0,bottom-3,W,3,0xff436a6d);
  }
  void tree(float x,float y,int variant){rect(x-4,y-63,8,63,0xff51483a);rect(x-2,y-63,3,60,0xff77624a);int dark=variant==0?0xff294e43:0xff3e6350,light=variant==0?0xff47745a:0xff64875b;
   for(int i=0;i<4;i++){int w=14+i*10;float yy=y-90+i*13;rect(x-w/2,yy,w,15,dark);rect(x-w/2+3,yy,w-9,5,light);}rect(x-18,y-10,36,4,0xff465d44);
  }
  void tile(int i,int j,int type){float x=i*T,y=j*T;
   if(type==EARTH){boolean surface=j==world.ground[i];int h=hash(i*57+j*117);int shade=j-world.ground[i];int dirt=shade<2?0xff72543b:shade<4?0xff614837:0xff4f4035;
    rect(x,y,T,T,dirt);for(int k=0;k<4;k++){int v=hash(h+k*17);float xx=x+((v>>>5)&15),yy=y+((v>>>12)&15);rect(xx,yy,2+(v&3),2,shade<2?0xff94704b:0xff75604c);}
    if(surface){rect(x,y,T,5,0xff35523a);rect(x,y,T,3,0xff8bac59);for(int k=0;k<4;k++){int h2=hash(i*11+k);rect(x+k*6,y-1-(h2&3),2,3+(h2&3),0xff739951);}rect(x+3,y+5,4,3,0xff4f6b40);}
    if(i>0&&world.ground[i-1]>j){rect(x,y,2,T,0xff463a31);}if(i<N-1&&world.ground[i+1]>j)rect(x+T-2,y,2,T,0xff463a31);
    return;
   }
   int base=type==WOOD?0xff9b6c41:0xff777d7e;
   rect(x,y,T,T,0xff42494a);rect(x+1,y+1,T-2,T-2,base);rect(x+2,y+2,T-4,2,type==WOOD?0xffc5985f:0xffa2aaa5);
   if(type==WOOD){for(int k=0;k<3;k++){rect(x+3+k*7,y+5,1,16,0xff714f37);rect(x+4+k*7,y+8+(i+k)%5,3,1,0xffd2a16c);}rect(x+3,y+18,18,2,0xff684d3a);}
   else{rect(x+1,y+12,T-2,1,0xff52595b);rect(x+11,y+3,1,9,0xff52595b);rect(x+5,y+13,1,10,0xff52595b);rect(x+18,y+13,1,10,0xff52595b);int n=hash(i*19+j*31)&7;rect(x+3+n,y+5,4,2,0xff909894);rect(x+14,y+17,3,1,0xff666d6c);}
   int max=type==WOOD?48:100;if(world.hp[i][j]<max*.7){rect(x+9,y+5,2,7,0xff4d4140);rect(x+11,y+11,5,2,0xff4d4140);if(world.hp[i][j]<max*.35){rect(x+15,y+13,2,8,0xff4d4140);rect(x+5,y+19,10,2,0xff4d4140);}}
  }
  void flag(float x,float y,int team){int col=teamColor(team);rect(x-2,y,4,43,0xff493d31);rect(x-1,y,1,43,0xffbc9a6b);rect(x-3,y-3,6,4,0xffd5b375);
   for(int k=0;k<16;k++){float dy=(float)Math.sin(world.time*4.7-k*.39)*3;int h=18-(k>10?k-10:0);rect(x+2+k*3,y+3+dy,3,h,col);if(k<15)rect(x+2+k*3,y+3+dy,3,2,0xff000000|((col&0xfefefe)>>>1));}
   float d=(float)Math.sin(world.time*4.7-2.8)*3;rect(x+18,y+9+d,9,2,0xfff0dfb5);rect(x+21,y+6+d,3,8,0xfff0dfb5);
  }
  void torch(float x,float y){rect(x-2,y-3,4,13,0xff4f3826);rect(x-4,y-4,8,3,0xff9a7044);int h=7+(int)(Math.sin(world.time*14+x)*2);rect(x-3,y-5-h,6,h,0xffc67d32);rect(x-1,y-3-h,3,h-1,0xffffda85);}
  void core(int team){float x=world.coreX(team),y=world.coreY(team);int co=teamColor(team);
   // readable team banners and torches behind the crystal
   rect(x-28,y-81,56,71,0xff4d5050);rect(x-24,y-77,48,67,0xff626968);
   for(int k=0;k<4;k++)rect(x-24,y-67+k*14,48,1,0xff484f50);
   rect(x-16,y-76,32,33,co);polygon(co,x-16,y-43,x+16,y-43,x,y-34);rect(x-3,y-69,6,17,0xffe5d5a8);rect(x-8,y-63,16,4,0xffe5d5a8);
   torch(x-32,y-43);torch(x+32,y-43);
   rect(x-17,y-5,34,5,0xff414957);rect(x-12,y-9,24,4,0xffa8a29a);float bob=(float)Math.sin(world.time*3)*2;
   polygon(co,x,y-39+bob,x+12,y-25+bob,x+9,y-12+bob,x-9,y-12+bob,x-12,y-25+bob);
   polygon(0xffe1f5e2,x,y-37+bob,x-8,y-25+bob,x-4,y-15+bob,x+2,y-26+bob);
   flag(x,y-166,team);int level=team==1?world.blueLevel:world.redLevel;if(level>1){for(int k=0;k<level;k++)rect(x-12+k*9,y-100,6,4,0xffd7b86c);}
  }
  void outpost(Post o){float x=o.x(),y=world.postY(o);int co=teamColor(o.team);
   // Masonry is scenic here; only the central gate is a physical obstruction.
   rect(x-49,y-85,98,85,0xff414d4d);rect(x-45,y-80,90,80,0xff58605b);
   for(int j=0;j<6;j++)for(int i=0;i<6;i++){float a=x-44+i*15-(j%2)*6,b=y-79+j*13;rect(a,b,14,12,((i+j)%3==0)?0xff6c746d:0xff606963);rect(a+1,b+1,12,1,0xff81887a);}
   rect(x-50,y-89,100,10,0xff444b4b);rect(x-50,y-89,100,3,0xffa3a99a);
   for(int k=0;k<5;k++){rect(x-50+k*22,y-103,13,14,0xff555e5b);rect(x-50+k*22,y-103,13,3,0xffa3a99a);}
   for(int side:new int[]{-1,1}){float a=x+side*42;rect(a-7,y-64,14,64,0xff424c4b);rect(a-6,y-64,4,64,0xff899087);torch(x+side*32,y-39);}
   rect(x-16,y-49,32,49,0xff242f32);rect(x-10,y-57,20,9,0xff242f32);rect(x-15,y-61,30,5,0xff929488);
   if(o.gate>0){boolean friendlyNear=o.team==1&&Math.abs(world.player.x-x)<55;for(Unit u:world.units)if(u.team==o.team&&Math.abs(u.x-x)<45)friendlyNear=true;
    float h=friendlyNear?16:57;rect(x-5,y-57,10,h,0xff785332);rect(x-4,y-57,2,h,0xffb28b58);rect(x+2,y-57,2,h,0xffb28b58);for(int k=0;k<h;k+=13)rect(x-7,y-57+k,14,3,0xff3e4546);
    if(o.level>=2){rect(x-7,y-43,14,4,0xffa8b0a5);rect(x-7,y-18,14,4,0xffa8b0a5);}if(o.gate<o.maxGate()){rect(x-3,y-43,3,10,0xff3d3330);}
   }else{rect(x-7,y-6,7,6,0xff88613e);rect(x+4,y-3,7,3,0xff88613e);}
   for(int side:new int[]{-1,1}){float lx=x+side*39;rect(lx-5,y-89,2,89,0xff6c4b31);rect(lx+3,y-89,2,89,0xffa0784b);for(int j=0;j<9;j++)rect(lx-5,y-87+j*10,10,2,0xffc09661);}
   rect(x-12,y-77,24,16,co);rect(x-2,y-75,4,10,0xffe9d5a5);rect(x-6,y-72,12,3,0xffe9d5a5);
   flag(x+23,y-146,o.team);
   if(o.gate<o.maxGate()){rect(x-25,y-114,50,4,0xff27363b);rect(x-25,y-114,50*o.gate/o.maxGate(),4,0xffd2a66a);}
   if(o.capturing!=0){rect(x-30,y-123,60,5,0xff293438);rect(x-30,y-123,60*o.progress,5,teamColor(o.capturing));}
   if(o.level>1){for(int i=0;i<o.level;i++)rect(x-12+i*9,y-101,6,3,0xffdfbf73);}centered(o.name+" • ур. "+o.level,x,y-153,11,0xffe5e1d0);
  }
  void unit(Unit u){float x=u.x,y=u.y;boolean moving=Math.abs(u.vx)>4||u.climbing,attack=u.attack>.31f;
   int dir=u.face,coat=u.engineer?0xffc39a52:teamColor(u.team),trim=u.engineer?0xffe7c47a:u.team==1?0xffa1cdeb:0xffec9c7b;
   c.save();c.translate(x,y);if(dir<0)c.scale(-1,1);
   if(u.grounded)rect(-11,-2,22,3,0xff413d33);
   int step=moving?(int)(Math.sin(u.walk*.24)*3):0;int bob=moving?(int)(Math.abs(Math.sin(u.walk*.24))*2):0;
   rect(-7,-10+step,6,10-step,0xff333d46);rect(2,-10-step,6,10+step,0xff333d46);rect(-8,-3+step,7,3,0xff202c33);rect(2,-3-step,8,3,0xff202c33);
   c.translate(0,-bob);
   rect(-9,-22,18,14,0xff27343a);rect(-8,-23,16,13,coat);rect(-7,-22,14,2,trim);rect(-7,-13,14,3,0xff4e4237);rect(-2,-13,4,3,0xffe1bb6b);
   rect(-6,-31,12,10,0xffd9a87f);rect(-8,-34,16,7,u.engineer?0xff795a3b:0xff647479);rect(-6,-35,12,2,u.engineer?0xffc3985a:0xffa5b5b7);rect(-9,-28,18,2,0xff38454a);rect(3,-25,2,2,0xff243137);rect(-7,-25,2,4,0xffaf805e);
   rect(6,-21,5,9,trim);rect(8,-13,4,4,0xffdbab80);
   if(u.engineer){rect(-12,-22,5,13,0xff795c3d);rect(11,-17,3,14,0xff855936);rect(8,-19,9,5,0xffa5acaa);}
   else{
    // wind-up, active swing and recovery are separate poses.
    if(u.repair>0){c.save();c.translate(9,-18);c.rotate((float)Math.sin(world.time*23)*38);rect(-1,-12,3,20,0xff815c38);rect(-6,-13,12,5,0xffb4c0b9);c.restore();}
    else if(u.windup>0){c.save();c.translate(9,-17);c.rotate(-120);rect(-1,-17,3,18,0xffdbe1d5);rect(-4,0,9,3,0xffcfa55c);rect(0,2,2,5,0xff725039);c.restore();}
    else if(attack){polygon(0xffdce5db,9,-15,25,-24,28,-21,12,-11);rect(9,-16,3,7,0xffc99b52);if(u.attack>.46f)polygon(0x88f1e4bb,22,-29,31,-21,28,-12,23,-17);}
    else{rect(11,-27,3,14,0xffc9d2cc);rect(10,-13,5,2,0xffd5aa58);rect(12,-11,2,5,0xff684c36);}
    float sh=u.guard>0?10:-8,sy=u.guard>0?-28:-23;
    polygon(0xff303d41,sh-7,sy,sh+7,sy,sh+7,sy+12,sh,sy+19,sh-7,sy+12);
    polygon(0xffb4b8ab,sh-6,sy+1,sh+6,sy+1,sh+6,sy+11,sh,sy+17,sh-6,sy+11);
    polygon(coat,sh-4,sy+3,sh+4,sy+3,sh+4,sy+10,sh,sy+14,sh-4,sy+10);
    rect(sh-1,sy+4,2,8,0xffead6a0);rect(sh-4,sy+7,8,2,0xffead6a0);
    if(u.guard>0&&u.flash>0){rect(sh+7,sy-1,3,3,0xffffebae);rect(sh+11,sy+4,3,2,0xffffebae);}
   }
   if(u.flash>0&&u.guard<=0)rect(-8,-21,16,2,0xfff3d7ab);if(u.level>1){rect(-6,-34,12,2,0xffe3bc65);if(u.level==3)rect(-3,-37,6,3,0xfff3d99c);}
   c.restore();if(u.hp<u.maxHp()){rect(x-10,y-42,20,3,0xff33434b);rect(x-10,y-42,20*Math.max(0,u.hp)/u.maxHp(),3,u.team==1?0xff8ed1b0:0xffe89a75);}if(u.level>1){text("★"+u.level,x+12,y-34,9,0xffffda86);}
  }
  void scene(){sky();c.save();c.clipRect(0,top,W,bottom);c.translate(shakeX,top);c.scale(zoom,zoom);c.translate(-camX,-camY);
   rect(0,HEIGHT,WIDTH,500,0xff4f4035);
   int from=Math.max(0,(int)(camX/T)-2),to=Math.min(N,(int)((camX+W/zoom)/T)+3);
   for(int i=from;i<to;i++)if(i%7==2&&i>10&&i<71)tree(i*T+9,world.floor(i*T+9),i%2);
   for(int i=from;i<to;i++)for(int j=Math.max(0,(int)(camY/T)-1);j<Math.min(R,(int)((camY+(bottom-top)/zoom)/T)+2);j++)if(world.tile[i][j]!=0)tile(i,j,world.tile[i][j]);
   core(1);core(-1);for(Post o:world.posts)outpost(o);for(Unit u:world.units)if(u.x>=camX-40&&u.x<=camX+W/zoom+40)unit(u);
   for(Debris d:world.debris){c.save();c.translate(d.x,d.y);c.rotate(d.angle);rect(-10,-10,20,20,d.type==WOOD?0xffa46b3c:0xff929ba2);rect(-9,-9,18,3,0xffd2c2ac);c.restore();}
   for(Spark s:world.sparks)rect(s.x,s.y,3,3,s.color);
   if(world.player.hp>0){unit(world.player);float x=world.player.x,y=world.player.y;polygon(0xffffd981,x-5,y-49,x+5,y-49,x,y-43);}
   c.restore();
  }
  void button(int i,String s,boolean on){RectF b=buttons[i];rect(b.left,b.top,b.width(),b.height(),0xff15212a);rect(b.left+1,b.top+1,b.width()-2,b.height()-3,on?0xff9f7540:0xff344d5b);rect(b.left+2,b.top+2,b.width()-4,2,on?0xffe6c17b:0xff6d8992);int fs=i>=7?10:14;p.setTypeface(font);p.setTextSize(fs);while(fs>9&&p.measureText(s)>b.width()-6)p.setTextSize(--fs);centered(s,b.centerX(),b.centerY()+fs*.33f,fs,0xfff1e5c9);}
  void hud(){rect(0,0,W,top,0xff203342);rect(0,top-2,W,2,0xff7b9a96);
   text("TINY SIEGE",8,19,14,0xfff1e3c5);text("Казна "+(int)world.gold,portrait?111:140,19,13,0xffffd382);button(7,"Заново",false);button(8,audio.muted?"Звук -":"Звук +",!audio.muted);
   float bw=(W-25)/2f;text("Синие "+Math.max(0,world.blue)+" • ур."+world.blueLevel,8,36,11,0xffa6d7fa);text("Красные "+Math.max(0,world.red)+" • ур."+world.redLevel,W/2f+4,36,11,0xffffb3a5);rect(8,40,bw,6,0xff14242e);rect(8,40,bw*Math.max(0,world.blue)/world.maxCore(1),6,0xff4a9fdb);rect(W/2f+4,40,bw,6,0xff14242e);rect(W/2f+4,40,bw*Math.max(0,world.red)/world.maxCore(-1),6,0xffd96956);
   rect(0,bottom,W,H-bottom,0xff20303c);float mx=8,my=bottom+5,mw=W-16;rect(mx,my,mw,13,0xff111f2a);
   for(int i=0;i<N;i++){float sx=mx+mw*i/N,hh=3+(20-world.ground[i])*1.1f;rect(sx,my+13-hh,mw/N+1,hh,0xff62785c);}
   rect(mx+mw*world.coreX(1)/WIDTH,my,5,9,0xff5cb0ee);rect(mx+mw*world.coreX(-1)/WIDTH,my,5,9,0xffe27765);for(Unit u:world.units)rect(mx+mw*u.x/WIDTH,my+3,2,4,u.team==1?0xffa0cfff:0xffff9a86);rect(mx+mw*world.player.x/WIDTH,my,3,12,0xffffd071);
   for(Post o:world.posts){float px=mx+mw*o.x()/WIDTH;rect(px-2,my,5,11,teamColor(o.team));}
   int owned=0;for(Post o:world.posts)if(o.team==1)owned++;
   String status="Форты "+owned+"/"+world.posts.size()+" • "+world.count(1)+":"+world.count(-1)+" бойцов • "+world.kills+" побед";text(status,8,bottom+31,11,0xffe0e6db);
   String personal="HP "+world.player.hp+"/"+world.player.maxHp()+"  •  Опыт "+world.player.xp+"  •  Личное золото "+world.player.coins+"  •  Ур. "+world.player.level;
   rect(0,top,W,20,0xb020303c);text(personal,8,top+14,11,0xfff3d9a1);
   if(portrait&&world.noticeTime>0)text(world.notice.length()>48?world.notice.substring(0,48):world.notice,8,top+34,12,0xffffd987);
   else if(!portrait&&world.noticeTime>0)text(world.notice,Math.max(W*.51f,265),bottom+31,11,0xffffd987);
   button(0,"◀",down(1));button(1,"▶",down(2));button(2,"Прыжок",down(3));button(3,"Меч",down(4));button(4,"Щит",down(5));button(5,"Форт ↑",false);button(6,"Боец ↑",false);
   if(world.player.hp<=0&&world.outcome==0){float cy=(top+bottom)/2;rect(W/2f-105,cy-25,210,50,0xdd22333d);centered("Возрождение "+Math.max(0,(int)Math.ceil(world.playerRespawn))+" с",W/2f,cy+5,16,0xfff3d7a0);}
   if(world.outcome!=0){float yy=(bottom+top)/2-60;rect(0,top,W,bottom-top,0x8a13202c);rect(W/2f-145,yy,290,120,0xff253b49);centered(world.outcome==1?"ПОБЕДА!":"КРЕПОСТЬ ПАЛА",W/2f,yy+36,22,0xffffd480);centered("Побеждено врагов: "+world.kills,W/2f,yy+62,14,0xffe4eadf);centered("Коснись экрана для новой битвы",W/2f,yy+93,12,0xffe4eadf);}
  }
  protected void onDraw(Canvas out){if(bitmap==null||paused)return;long now=System.nanoTime();float dt=last==0?0:Math.min(.10f,(now-last)/1e9f);last=now;acc+=dt;
   world.playerAttack=down(4);world.playerGuard=down(5);
   while(acc>=1f/60){world.step(1f/60,(down(2)?1:0)-(down(1)?1:0),down(3));acc-=1f/60;}
   for(int i=0;i<world.sounds.length;i++)if(world.sounds[i]!=0){audio.play(i);world.sounds[i]=0;}
   camera(Math.min(1,dt*9));shakeX=(float)Math.sin(now*.000000073)*world.shake;scene();hud();
   scale=Math.min(getWidth()/(float)W,getHeight()/(float)H);ox=(getWidth()-W*scale)/2;oy=(getHeight()-H*scale)/2;out.drawColor(0xff13202a);p.setFilterBitmap(false);out.drawBitmap(bitmap,null,new RectF(ox,oy,ox+W*scale,oy+H*scale),p);postInvalidateOnAnimation();
  }
  public boolean onTouchEvent(MotionEvent e){int action=e.getActionMasked(),idx=e.getActionIndex(),id=e.getPointerId(idx);if(action==MotionEvent.ACTION_CANCEL){held.clear();lastTile=-1;return true;}
   if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP){held.delete(id);lastTile=-1;return true;}
   if(action==MotionEvent.ACTION_MOVE)return true;
   if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){float a=(e.getX(idx)-ox)/scale,b=(e.getY(idx)-oy)/scale;if(world.outcome!=0){reset();return true;}
    for(int i=0;i<9;i++)if(buttons[i].contains(a,b)){if(i<5)held.put(id,i+1);else if(i==5)world.improveNearby();else if(i==6)world.improveUnit(world.player,true);else if(i==7)reset();else audio.toggle();return true;}
    if(b>=top+20&&b<bottom){float x=camX+(a-shakeX)/zoom;world.player.face=x>=world.player.x?1:-1;world.attackPlayer();}return true;
   }return true;
  }
 }
}
