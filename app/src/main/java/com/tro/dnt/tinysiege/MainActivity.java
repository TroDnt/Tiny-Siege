package com.tro.dnt.tinysiege;
import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.util.SparseIntArray;
import java.util.*;
import static com.tro.dnt.tinysiege.BattleWorld.*;

public class MainActivity extends Activity {
 Game game;
 public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(128);getWindow().getDecorView().setSystemUiVisibility(5894);game=new Game(this);setContentView(game);if(getIntent().getBooleanExtra("render_smoke",false))game.postDelayed(()->game.verifyBastionRendering(),700);}
 @Override public void onBackPressed(){if(game!=null&&game.backMenu())return;super.onBackPressed();}
 protected void onResume(){super.onResume();if(game!=null)game.resumeGame();}
 protected void onPause(){if(game!=null)game.pauseGame();super.onPause();}
 protected void onDestroy(){if(game!=null)game.audio.release();super.onDestroy();}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)getWindow().getDecorView().setSystemUiVisibility(5894);}
 static final class Game extends View {
  final BattleWorld world=new BattleWorld(); final KnightArt knightArt=new KnightArt(); final SiegeAudio audio; final Paint p=new Paint();final SparseIntArray held=new SparseIntArray();
  final RectF[] buttons=new RectF[14]; int controlMode=1,stickId=-1,stickDirection=0,vertical=0; float stickX,stickY,stickOrigin,stickOriginY,stickKnob,stickKnobY,aimStartX,aimStartY; float jumpBuffer; final float[] pressFx=new float[14]; final boolean[] visible=new boolean[14]; int aimId=-1; boolean fieldAim; final Typeface font=Typeface.create("sans-serif-condensed",Typeface.BOLD);
  Bitmap bitmap;Canvas c;int W=640,H=360;boolean portrait,paused;
  static final int HOME=0,MATCH=1,SETTINGS=2,PLAY=3,PAUSE=4;int page=HOME,settingsReturn=HOME;boolean hasMatch=false,showBlood=true,screenShake=true;
  int mapSize=2;int allies=4,enemies=5,allyType=0,enemyType=0,aiDifficulty=1,hero=0,musicLevel=7,effectsLevel=10;
  final SharedPreferences prefs;final ArrayList<RectF> menuBounds=new ArrayList<>();final ArrayList<Runnable> menuActions=new ArrayList<>();
  float camX,camY,zoom=1,scale=1,ox,oy,top=52,bottom,acc,shakeX;long last;int lastTile=-1;
  Game(Activity a){super(a);audio=new SiegeAudio(a);for(int i=0;i<buttons.length;i++)buttons[i]=new RectF();prefs=a.getPreferences(0);controlMode=1;mapSize=Math.max(0,Math.min(2,prefs.getInt("mapSize",2)));allies=prefs.getInt("allies",4);enemies=prefs.getInt("enemies",5);allyType=prefs.getInt("allyType",0);enemyType=prefs.getInt("enemyType",0);aiDifficulty=prefs.getInt("difficulty",1);hero=prefs.getInt("hero",0);musicLevel=prefs.getInt("musicVolume",7);effectsLevel=prefs.getInt("effectsVolume",10);showBlood=prefs.getBoolean("showBlood",true);screenShake=prefs.getBoolean("screenShake",true);allies=Math.max(0,Math.min(7,allies));enemies=Math.max(1,Math.min(8,enemies));allyType=Math.max(0,Math.min(2,allyType));enemyType=Math.max(0,Math.min(2,enemyType));aiDifficulty=Math.max(0,Math.min(2,aiDifficulty));hero=Math.max(0,Math.min(1,hero));audio.setVolumes(musicLevel/10f,effectsLevel/10f);setFocusable(true);}
  void resumeGame(){paused=false;last=0;audio.resume();invalidate();}
  void pauseGame(){paused=true;clearControls();audio.pause();}
  protected void onSizeChanged(int w,int h,int ow,int oh){if(w<=0||h<=0)return;portrait=h>w;
   if(portrait){W=360;H=Math.round(360f*h/w);}else{H=360;W=Math.round(360f*w/h);}
   if(bitmap!=null)bitmap.recycle();bitmap=Bitmap.createBitmap(W*2,H*2,Bitmap.Config.ARGB_8888);c=new Canvas(bitmap);c.scale(2,2);clearControls();layout();camera(1);}
  void saveOptions(){prefs.edit().putInt("mapSize",mapSize).putInt("allies",allies).putInt("enemies",enemies).putInt("allyType",allyType).putInt("enemyType",enemyType).putInt("difficulty",aiDifficulty).putInt("hero",hero).putInt("musicVolume",musicLevel).putInt("effectsVolume",effectsLevel).putInt("controls10",controlMode).putBoolean("showBlood",showBlood).putBoolean("screenShake",screenShake).apply();audio.setVolumes(musicLevel/10f,effectsLevel/10f);}
  void switchPage(int next){clearControls();acc=0;last=0;page=next;menuBounds.clear();menuActions.clear();invalidate();}
  boolean backMenu(){if(page==HOME)return false;if(page==PLAY)switchPage(PAUSE);else if(page==PAUSE)switchPage(PLAY);else if(page==SETTINGS)switchPage(settingsReturn);else switchPage(HOME);return true;}
  void beginMatch(){saveOptions();world.configure(allies,enemies,allyType,enemyType,aiDifficulty,hero);world.setMapSize(mapSize);reset();hasMatch=true;switchPage(PLAY);}
  void menuButton(float x,float y,float w,float h,String label,boolean primary,Runnable action){
   pixelFrame(x,y,w,h,primary?0xff806039:0xff44545a,primary?0xffd2ab67:0xff9f9e89);
   int fs=14;p.setTypeface(font);p.setTextSize(fs);while(fs>9&&p.measureText(label)>w-10)p.setTextSize(--fs);
   centered(label,x+w/2,y+h/2+fs*.34f,fs,0xfff4e7c9);menuBounds.add(new RectF(x,y,x+w,y+h));menuActions.add(action);
  }
  void option(float x,float y,float w,String label,String value,Runnable minus,Runnable plus){
   text(label,x+6,y+12,11,0xffc6d9d7);
   float q=y+16;rect(x,q,w,25,0xff172b37);
   menuButton(x,q,36,25,"−",false,minus);menuButton(x+w-36,q,36,25,"+",false,plus);
   centered(value,x+w/2,q+17,13,0xffffddb0);
  }
  void menu(){
   menuBounds.clear();menuActions.clear();if(page==HOME&&!hasMatch){sky();rect(0,bottom,W,H-bottom,0xff20303c);}else scene();rect(0,0,W,H,0xab11212b);
   float w=Math.min(310,W-28),x=(W-w)/2f;
   if(page==HOME){float y=Math.max(20,Math.min(H*.17f,H-270));centered("TINY SIEGE",W/2f,y,34,0xffffd99a);centered("СРЕДНЕВЕКОВАЯ ОСАДА",W/2f,y+22,13,0xffc4d9d8);
    float yy=y+44;menuButton(x,yy,w,42,"ИГРАТЬ",true,()->switchPage(MATCH));yy+=52;
    if(hasMatch&&world.outcome==0){menuButton(x,yy,w,38,"Продолжить бой",false,()->switchPage(PLAY));yy+=48;}
    menuButton(x,yy,w,38,"Настройки",false,()->{settingsReturn=HOME;switchPage(SETTINGS);});yy+=48;
    menuButton(x,yy,w,38,"Выход",false,()->((Activity)getContext()).finish());centered("v0.16.2",W/2f,H-16,11,0xffa7b7b4);return;
   }
   if(page==PAUSE){float y=H/2f-105;centered("ПАУЗА",W/2f,y,26,0xffffd99a);y+=22;
    menuButton(x,y,w,37,"Продолжить",true,()->switchPage(PLAY));y+=46;
    menuButton(x,y,w,37,"Начать заново",false,()->{reset();switchPage(PLAY);});y+=46;
    menuButton(x,y,w,37,"Настройки",false,()->{settingsReturn=PAUSE;switchPage(SETTINGS);});y+=46;
    menuButton(x,y,w,37,"Главное меню",false,()->switchPage(HOME));return;
   }
   boolean match=page==MATCH;centered(match?"НОВОЕ СРАЖЕНИЕ":"НАСТРОЙКИ",W/2f,25,22,0xffffd99a);
   float gap=match?42:45, start=match?43:49;boolean two=!portrait||H<440;float cw=two?Math.min(250,(W-52)/2f):Math.min(320,W-28);float lx=two?W/2f-cw-8:(W-cw)/2f;float rx=two?W/2f+8:lx;
   float y=start;String[] types={"Смешанные","Мечники","Лучники"},diff={"Лёгкий","Средний","Сложный"};
   if(match){
    centered("Режим: Осада • "+(mapSize+1)+" "+(mapSize==0?"аванпост":"аванпоста"),W/2f,41,10,0xffbbcecb);y=49;
    option(lx,y,cw,"Союзники (без игрока)",""+allies,()->{allies=Math.max(0,allies-1);saveOptions();},()->{allies=Math.min(7,allies+1);saveOptions();});
    option(lx,y+gap,cw,"Состав союзников",types[allyType],()->{allyType=(allyType+2)%3;saveOptions();},()->{allyType=(allyType+1)%3;saveOptions();});
    option(two?rx:lx,two?y:y+gap*2,cw,"Противники",""+enemies,()->{enemies=Math.max(1,enemies-1);saveOptions();},()->{enemies=Math.min(8,enemies+1);saveOptions();});
    option(two?rx:lx,two?y+gap:y+gap*3,cw,"Состав противников",types[enemyType],()->{enemyType=(enemyType+2)%3;saveOptions();},()->{enemyType=(enemyType+1)%3;saveOptions();});
    option(lx,two?y+gap*2:y+gap*4,cw,"Сложность противника",diff[aiDifficulty],()->{aiDifficulty=(aiDifficulty+2)%3;saveOptions();},()->{aiDifficulty=(aiDifficulty+1)%3;saveOptions();});
    option(two?rx:lx,two?y+gap*2:y+gap*5,cw,"Класс игрока",hero==0?"Мечник":"Лучник",()->{hero=1-hero;saveOptions();},()->{hero=1-hero;saveOptions();});
    String[] sizes={"Малая • 1 форт","Средняя • 2 форта","Большая • 3 форта"};option(lx,two?y+gap*3:y+gap*6,cw,"Размер карты",sizes[mapSize],()->{mapSize=(mapSize+2)%3;saveOptions();},()->{mapSize=(mapSize+1)%3;saveOptions();});
   }else{
    option(lx,y,cw,"Музыка",musicLevel*10+"%",()->{musicLevel=Math.max(0,musicLevel-1);saveOptions();},()->{musicLevel=Math.min(10,musicLevel+1);saveOptions();});
    option(lx,y+gap,cw,"Звуки и голоса",effectsLevel*10+"%",()->{effectsLevel=Math.max(0,effectsLevel-1);saveOptions();},()->{effectsLevel=Math.min(10,effectsLevel+1);saveOptions();});
    centered("Стик: ← → движение, ↑ прыжок, ↓ спуск",two?rx+cw/2:lx+cw/2,two?y+26:y+gap*2+26,11,0xffd5c9a8);
    option(two?rx:lx,two?y+gap:y+gap*3,cw,"Тряска камеры",screenShake?"Включена":"Выключена",()->{screenShake=!screenShake;saveOptions();},()->{screenShake=!screenShake;saveOptions();});
    option(lx,two?y+gap*2:y+gap*4,cw,"Кровь",showBlood?"Включена":"Выключена",()->{showBlood=!showBlood;saveOptions();},()->{showBlood=!showBlood;saveOptions();});
   }
   float by=two?Math.min(H-78,y+gap*(match?4:3)+7):Math.max(y+gap*(match?7:5)+7,H-92);
   if(match){menuButton(x,by,w,34,"НАЧАТЬ БОЙ",true,()->beginMatch());menuButton(x,by+40,w,30,"Назад",false,()->switchPage(HOME));}
   else menuButton(x,Math.min(H-43,by),w,34,"Назад",true,()->switchPage(settingsReturn));
  }
  void clearControls(){held.clear();releaseStick();jumpBuffer=0;aimId=-1;fieldAim=false;world.cancelPlayerCharge();}
  void releaseStick(){stickId=-1;stickDirection=vertical=0;stickKnob=stickKnobY=0;}
  void layout(){bottom=H-(portrait?101:86);
   for(RectF q:buttons)q.setEmpty();
   stickX=63;stickY=H-47;stickOrigin=stickX;stickOriginY=stickY;
   buttons[3].set(W-75,H-77,W-9,H-11);buttons[4].set(W-137,H-64,W-83,H-10);
   buttons[11].set(W-187,H-49,W-145,H-7);
   buttons[7].set(W-49,4,W-5,25);
   // Contextual actions in one unobtrusive strip above the thumb controls.
   float cw=Math.min(113,(W-16)/3f);
   buttons[5].set(5,bottom-39,5+cw,bottom-5);
   buttons[6].set(W/2f-cw/2,bottom-39,W/2f+cw/2,bottom-5);
   buttons[12].set(W-5-cw,bottom-39,W-5,bottom-5);
   buttons[10].set(W/2f-57,top+42,W/2f+57,top+69);
   zoom=portrait?.94f:.84f;
  }
  int movement(){return stickDirection;}
  void updateStick(float x,float y){
   float dx=x-stickOrigin,dy=y-stickOriginY,len=(float)Math.hypot(dx,dy),factor=len>30?30/len:1;
   stickKnob=dx*factor;stickKnobY=dy*factor;stickDirection=dx<-8?-1:dx>8?1:0;
   int next=dy<-13? -1:dy>17?1:Math.abs(dy)<8?0:vertical;
   if(next==-1&&vertical!=-1)jumpBuffer=.18f;
   if(next==1&&vertical!=1){jumpBuffer=0;world.drop(world.player);}
   vertical=next;
  }
  void pixelFrame(float x,float y,float w,float h,int fill,int edge){
   rect(x+3,y,w-6,h,0xff151e21);rect(x,y+3,w,h-6,0xff151e21);
   rect(x+2,y+4,w-4,h-8,edge);rect(x+4,y+2,w-8,h-4,edge);
   rect(x+4,y+5,w-8,h-10,fill);rect(x+5,y+5,w-10,2,blend(edge,0xffd5c6a0,.25f));
   rect(x+5,y+h-7,w-10,2,0xff292f31);
   for(float xx:new float[]{x+5,x+w-7})for(float yy:new float[]{y+5,y+h-7})rect(xx,yy,2,2,0xffd2b17b);
  }
  void coinIcon(float x,float y){rect(x+2,y,7,11,0xff8a612e);rect(x,y+2,11,7,0xff8a612e);rect(x+2,y+1,7,9,0xffd4a449);rect(x+1,y+3,9,5,0xffe6bc64);rect(x+4,y+2,3,7,0xfff8d993);}
  void stickArt(){
   float x=stickId<0?stickX:stickOrigin,y=stickId<0?stickY:stickOriginY;
   pixelFrame(x-43,y-43,86,86,0xff354347,0xff8d8972);
   rect(x-32,y-32,64,64,0xff232f35);
   centered("↑",x,y-23,13,vertical==-1?0xffffd681:0xffb7b9ac);
   centered("↓",x,y+33,13,vertical==1?0xffffd681:0xffb7b9ac);
   centered("◀",x-27,y+4,12,0xffc7c2ac);centered("▶",x+27,y+4,12,0xffc7c2ac);
   float kx=x+stickKnob,ky=y+stickKnobY;pixelFrame(kx-16,ky-16,32,32,stickId<0?0xff756955:0xffaa824b,0xffc5b18a);
   rect(kx-7,ky-7,14,14,0xff655c4d);rect(kx-5,ky-5,10,2,0xffd5bc8a);
  }
  void combatIcon(int i,float x,float y,int co){
   if(i==11){rect(x-6,y-5,12,10,0xff263035);rect(x-4,y-7,8,2,0xff647477);rect(x+1,y-10,4,4,0xffbc905d);rect(x+4,y-12,3,3,0xffffc65b);rect(x-4,y-3,3,2,0xffa5b1ad);}
   else if(i==4&&!world.player.archer){rect(x-9,y-9,18,14,0xffd7b272);rect(x-7,y-7,14,12,0xff477d9f);rect(x-5,y+5,10,3,0xffd7b272);rect(x-2,y+8,4,2,0xffd7b272);rect(x-1,y-5,2,10,co);rect(x-4,y-2,8,2,co);}
   else if(world.player.archer){for(int k=0;k<8;k++){int dx=(int)Math.round(6*Math.sin(k*Math.PI/7));rect(x+dx-1,y-9+k*2,3,3,0xffbe905a);}rect(x-2,y-9,1,16,co);rect(x-8,y-1,18,2,co);rect(x+8,y-3,3,6,co);}
   else{for(int k=0;k<12;k++)rect(x-5+k,y+5-k,3,3,co);rect(x-8,y+1,10,3,0xffc69b58);rect(x-6,y+5,3,5,0xff987049);}
  }
  void actionButton(int i,String label,boolean active){
   visible[i]=true;RectF q=buttons[i];float f=pressFx[i];boolean pressed=active||f>0;float inset=pressed?2:0;
   pixelFrame(q.left+inset,q.top+inset,q.width()-2*inset,q.height()-2*inset,pressed?0xff806039:0xff44545a,pressed?0xffd2ab67:0xff9f9e89);
   combatIcon(i,q.centerX(),q.centerY()-7,0xffe9e3ca);centered(label,q.centerX(),q.bottom-9,i==11?10:12,0xfff5e8ce);
  }
  void contextButton(int i,String label,String detail,boolean ready){
   visible[i]=true;RectF q=buttons[i];float in=pressFx[i]>0?1:0;
   pixelFrame(q.left+in,q.top+in,q.width()-2*in,q.height()-2*in,ready?0xff5d553e:0xff3d4344,ready?0xffc2a16a:0xff777b74);
   int fs=11;p.setTypeface(font);p.setTextSize(fs);while(fs>9&&p.measureText(label)>q.width()-10)p.setTextSize(--fs);
   centered(label,q.centerX(),q.top+13,fs,ready?0xffffe2a5:0xffd4d3c7);
   centered(detail,q.centerX(),q.top+26,10,ready?0xffeee0c2:0xffe4b7a0);
  }
  boolean down(int k){return held.indexOfValue(k)>=0;}
  float clamp(float n,float a,float b){return Math.max(a,Math.min(b,n));}
  float cameraLook,cameraAim;
  void camera(float amount){
   boolean bow=world.player.archer;float targetZoom=bow?(portrait?.73f:.72f):(portrait?.94f:.84f);
   float blend=amount>=1?1:Math.min(1,amount*.28f);
   zoom+=(targetZoom-zoom)*blend;
   float vw=W/zoom,vh=(bottom-top)/zoom;
   float targetLook=bow?world.player.face*vw*.23f:0,targetAim=bow?clamp(world.player.aimAngle/80f,-1,1)*vh*.10f:0;
   cameraLook+=(targetLook-cameraLook)*blend;cameraAim+=(targetAim-cameraAim)*blend;
   float aimX=clamp(world.player.x-vw*.48f+cameraLook,0,Math.max(0,world.width()-vw));
   float aimY=clamp(world.player.y-vh*.64f+cameraAim,-140,Math.max(-140,HEIGHT-vh));
   float follow=amount>=1?1:amount*(bow?.48f:.85f);
   camX+=(aimX-camX)*follow;camY+=(aimY-camY)*follow;
  }
  void reset(){world.reset();visualTime=0;knightArt.reset();clearControls();acc=0;camera(1);}
  void rect(float x,float y,float w,float h,int color){if(w<=0||h<=0)return;p.setColor(color);c.drawRect((int)Math.floor(x),(int)Math.floor(y),(int)Math.ceil(x+w),(int)Math.ceil(y+h),p);}
  void text(String s,float x,float y,int size,int color){p.setTypeface(font);p.setTextSize(size);p.setColor(color);p.setAntiAlias(true);c.drawText(s,x,y,p);p.setAntiAlias(false);}
  void centered(String s,float x,float y,int size,int color){p.setTypeface(font);p.setTextSize(size);text(s,x-p.measureText(s)/2,y,size,color);}
  void polygon(int color,float... xy){Path q=new Path();q.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)q.lineTo(xy[i],xy[i+1]);q.close();p.setColor(color);c.drawPath(q,p);}
  int teamColor(int team){return team==1?0xff4c99db:team==-1?0xffc95347:0xffc6b38a;}
  int hash(int n){n=(n^61)^(n>>>16);n*=9;n=n^(n>>>4);n*=0x27d4eb2d;return n^(n>>>15);}
  // Visual time is independent of the combat RNG and never changes simulation state.
  float visualTime;
  final Path landscapePath=new Path();
  float wave(float phase){return (float)Math.sin(phase);}
  float wind(float x){return 2.6f*wave(visualTime*1.35f+x*.016f)+1.15f*wave(visualTime*3.1f-x*.035f)+1.2f;}
  float noise(int n){return (hash(n)&65535)/65535f;}
  float smoothNoise(float x,int seed){int i=(int)Math.floor(x);float t=x-i;t=t*t*(3-2*t);return noise(i+seed)*(1-t)+noise(i+seed+1)*t;}
  int blend(int a,int b,float t){t=clamp(t,0,1);return Color.rgb((int)(Color.red(a)+(Color.red(b)-Color.red(a))*t),(int)(Color.green(a)+(Color.green(b)-Color.green(a))*t),(int)(Color.blue(a)+(Color.blue(b)-Color.blue(a))*t));}
  void ridge(float base,float amp,float par,int seed,int color,int highlight){
   landscapePath.reset();landscapePath.moveTo(-8,bottom+4);
   for(int x=-8;x<=W+12;x+=4){float q=(x+camX*par);float yy=base-amp*(.58f*smoothNoise(q/105,seed)+.30f*smoothNoise(q/37,seed+231)+.12f*smoothNoise(q/12,seed+529));landscapePath.lineTo(x,(int)(yy/2)*2);}
   landscapePath.lineTo(W+12,bottom+4);landscapePath.close();p.setColor(color);c.drawPath(landscapePath,p);
   for(int x=0;x<W;x+=4){float q=x+camX*par;float yy=base-amp*(.58f*smoothNoise(q/105,seed)+.30f*smoothNoise(q/37,seed+231)+.12f*smoothNoise(q/12,seed+529));if(noise((int)(q/4)+seed)>.65f)rect(x,(int)(yy/2)*2,4,2,highlight);}
  }
  void cloudPuff(float x,float y,float w,float h,int color){
   // Closed rounded-square silhouette, snapped to the pixel grid.
   float l=Math.round((x-w/2)/2)*2,r=Math.round((x+w/2)/2)*2;
   for(float xx=l;xx<r;xx+=2){float t=Math.abs((xx+1-x)/(w/2));if(t>=1)continue;
    float arc=(float)Math.pow(Math.max(0,1-Math.pow(t,3.3)),.52);
    float half=h*.5f*arc,top=(float)Math.floor((y-half)/2)*2,bot=(float)Math.ceil((y+half)/2)*2;
    rect(xx,top,2,bot-top,color);
   }
  }
  void cloud(float x,float y,float size,int seed,int shade,int light){
   if(x+size<0||x-size>W)return;
   boolean near=size>100;int middle=blend(shade,light,.52f),lit=near?0xfffff3dc:light;
   int count=near?8:4;
   // Separate overlapping rounded puffs taper at BOTH ends; no clipped
   // bounding strip or artificial vertical end wall.
   for(int layer=0;layer<3;layer++)for(int k=0;k<count;k++){
    float t=k/(float)(count-1),edge=(float)Math.sin(Math.PI*(.13+.74*t));
    float px=x+(t-.5f)*size*.90f;
    float ww=size*(near?.24f:.34f)*(.78f+.30f*noise(seed+k*13))*edge;
    float hh=size*(near?.31f:.20f)*(.70f+.48f*noise(seed+k*21+5))*edge;
    float py=y-hh*.25f+size*.035f*(noise(seed+k*7)-.5f);
    if(layer==0)cloudPuff(px,py+hh*.12f,ww*1.13f,hh*.94f,shade);
    else if(layer==1)cloudPuff(px,py-hh*.05f,ww*1.05f,hh*.91f,middle);
    else cloudPuff(px,py-hh*.20f,ww*.94f,hh*.72f,light);
   }
   if(near)for(int k=1;k<count-1;k+=2){float t=k/(float)(count-1),edge=(float)Math.sin(Math.PI*(.13+.74*t));float px=x+(t-.5f)*size*.90f,hh=size*.31f*(.70f+.48f*noise(seed+k*21+5))*edge;cloudPuff(px-size*.023f,y-hh*.56f,size*.125f*edge,hh*.28f,lit);}
  }
  void distantPine(float x,float y,float h,int co,int edge,int seed){
   float w=h*(.25f+noise(seed)*.16f);rect(x-1,y-h,2,h,co);
   for(int k=0;k<4;k++){float yy=y-h+k*h*.185f,ww=w*(.25f+k*.25f);polygon(co,x,yy-h*.08f,x-ww,yy+h*.33f,x+ww,yy+h*.33f);if(k>0)rect(x-ww*.45f,yy+h*.22f,ww*.6f,2,edge);}
  }
  void forest(float base,float par,float spacing,float height,int seed,int co,int edge){
   float offset=camX*par;int start=(int)Math.floor(offset/spacing)-3,end=start+(int)(W/spacing)+7;
   for(int i=start;i<=end;i++){float x=i*spacing-offset+(noise(i+seed)*.6f-.3f)*spacing;
    float y=base+12*smoothNoise(i*.21f,seed+70),h=height*(.57f+noise(i*19+seed)*.68f);
    distantPine(x,y,h,co,edge,i+seed);}
   rect(0,base+12,W,Math.max(0,bottom-base-12),co);
  }
  void sky(){
   float vh=bottom-top;float horizon=top+(408-camY)*zoom;
   float land=clamp(top+vh*.63f+(horizon-(top+vh*.63f))*.34f,top+vh*.28f,bottom+vh*.14f);
   for(int y=0;y<vh;y+=3){float t=y/Math.max(1,vh);int col=t<.63f?blend(0xff537da0,0xffa4c5c6,t/.63f):blend(0xffa4c5c6,0xffe6d7ab,(t-.63f)/.37f);rect(0,top+y,W,3,col);}
   float sx=W*.74f-camX*.018f,sy=top+vh*.18f;
   p.setColor(0x12ffe8af);c.drawCircle(sx,sy,45,p);p.setColor(0x20ffe9b5);c.drawCircle(sx,sy,31,p);p.setColor(0xfff8dfa2);c.drawCircle(sx,sy,20,p);
   for(int layer=0;layer<2;layer++)for(int i=0;i<3;i++){
    float span=W+(layer==0?260:680),margin=layer==0?130:340;
    int seed=41+i*31+layer*103;float travel=visualTime*(layer==0?.35f:10.5f+noise(seed+93)*3)-camX*(layer==0?.008f:.22f);
    float x=((i*span/3+travel)%span+span)%span-margin;
    float y=top+vh*(layer==0?.10f+noise(seed)*.22f:.19f+noise(seed)*.25f)+wave(visualTime*.22f+i)*(layer==0?.25f:1.6f);
    float size=(layer==0?38:172)*(1+noise(seed+7)*.42f);
    cloud(x,y,size,seed,layer==0?0xff98b6c0:0xffb7ced2,layer==0?0xffaec8ce:0xfff0e8d4);
   }
   ridge(land+32,Math.max(85,vh*.35f),.075f,310,0xff91a9b5,0xffa8bac3);
   ridge(land+43,Math.max(72,vh*.27f),.14f,487,0xff79969d,0xff8ca6aa);
   // Ruins and a village sit behind the forest; their position is world anchored.
   float q=290-camX*.21f,yy=land-25;int far=0xff718c8e;
   // Castle and village share the same ground plane; the hill extends below their foundations.
   polygon(0xff718c8e,q-52,yy+40,q-24,yy+12,q-5,yy+4,q+80,yy+4,q+107,yy+18,q+142,yy+48,q+142,bottom,q-52,bottom);
   rect(q,yy-37,76,45,far);rect(q-5,yy-58,23,66,far);rect(q+58,yy-69,22,77,far);
   for(int k=0;k<3;k++){rect(q-5+k*8,yy-63,5,7,far);rect(q+58+k*7,yy-74,4,7,far);}
   rect(q+30,yy-23,9,23,0xff536f79);
   polygon(0xff78918c,570-camX*.22f,land+50,610-camX*.22f,land-20,775-camX*.22f,land-20,830-camX*.22f,land+55,830-camX*.22f,bottom,570-camX*.22f,bottom);
   for(int i=0;i<4;i++){float x=620+i*37-camX*.22f,y=land-25+noise(i+909)*9;rect(x,y-15,23,17,0xff78918c);polygon(0xff607f83,x-4,y-15,x+11,y-26,x+27,y-15);rect(x+7,y-9,3,5,0xffb7bca4);}
   ridge(land+65,Math.max(58,vh*.20f),.25f,718,0xff63888a,0xff789a95);
   forest(land+35,.30f,19,45,1510,0xff5e8585,0xff6c9190);
   // Thin mist bands soften the boundary between the two wooded ridges.
   for(int k=0;k<5;k++){float yy2=land-8+k*11;float xx=((visualTime*(4+k)+k*137-camX*.24f)%(W+230)+W+230)%(W+230)-150;rect(xx,yy2,130+k*17,8,0x146ed2c2);}
   ridge(land+83,Math.max(48,vh*.16f),.42f,937,0xff426f6c,0xff567d76);
   forest(land+50,.49f,26,63,1921,0xff38645f,0xff47766a);
   forest(land+94,.85f,42,79,2107,0xff30594f,0xff3d6c5d);
   // A small flock glides through the high, distant layer.
   for(int k=0;k<6;k++){float span=W+200,xx=((visualTime*8+k*14-camX*.10f+span*10)%span+span)%span-100,yy2=top+vh*.32f+k%3*5+wave(visualTime*.8f+k)*3;float flap=wave(visualTime*6+k*.8f)*3;
    polygon(0xff496a79,xx-5,yy2-flap,xx,yy2,xx+5,yy2-flap,xx,yy2+2);}
  }
  void leafCluster(float x,float y,float w,float h,int seed,int dark,int mid,int light){
   // Staggered canopy clusters avoid the old rectangular tree look.
   for(int k=0;k<6;k++){float xx=x+(noise(seed+k*13)-.5f)*w*.73f,yy=y+(noise(seed+k*31+7)-.5f)*h*.64f;float ww=w*(.33f+noise(seed+k*9)*.22f),hh=h*(.32f+noise(seed+k*23)*.26f);
    rect(xx-ww*.5f,yy-hh*.35f,ww,hh*.7f,dark);rect(xx-ww*.38f,yy-hh*.5f,ww*.76f,hh, dark);
    rect(xx-ww*.37f,yy-hh*.39f,ww*.68f,hh*.61f,mid);
    rect(xx-ww*.28f,yy-hh*.38f,ww*.45f,Math.max(2,hh*.20f),light);
    rect(xx-ww*.32f,yy-hh*.08f,Math.max(2,ww*.12f),Math.max(2,hh*.16f),light);
   }
  }
  void tree(float x,float y,int variant){
   int seed=hash((int)x),h=62+(seed&39);
   float sway=wind(x)*1.8f;
   int dark=variant==0?0xff244d40:0xff36543b,mid=variant==0?0xff3d7254:0xff577e43,light=variant==0?0xff629369:0xff87a55b;
   polygon(0xff453c31,x-5,y,x+5,y,x+3+sway*.65f,y-h,x-3+sway*.65f,y-h);
   polygon(0xff896b48,x-2,y-2,x+1,y-2,x+sway*.65f,y-h,x-2+sway*.65f,y-h);
   rect(x-10,y-4,9,4,0xff554b35);rect(x+3,y-3,8,3,0xff554b35);
   if(variant==0){for(int k=0;k<5;k++){float yy=y-h-22+k*12,w=15+k*10,xx=x+sway*(1-k*.14f);polygon(dark,xx,yy-17,xx-w*.52f,yy+13,xx+w*.52f,yy+13);polygon(mid,xx,yy-13,xx-w*.41f,yy+8,xx+w*.27f,yy+8);rect(xx-w*.31f,yy+4,w*.35f,3,light);rect(xx-2,yy-7,3,5,light);}}
   else{
    polygon(0xff674c35,x,y-h*.42f,x-19+sway,y-h+10,x-16+sway,y-h+5,x+3,y-h*.50f);
    polygon(0xff674c35,x,y-h*.58f,x+18+sway,y-h-3,x+15+sway,y-h-8,x-3,y-h*.66f);
    leafCluster(x-16+sway,y-h+1,36,39,seed+19,dark,mid,light);
    leafCluster(x+15+sway,y-h+2,37,35,seed+71,dark,mid,light);
    leafCluster(x+sway*1.3f,y-h-20,48,38,seed+101,dark,mid,light);
   }
  }
  void grass(int i){if(world.ground[i]!=world.originalGround[i])return;if(world.at(i,world.ground[i])==STONE&&hash(i)%3!=0)return;float x=i*T,y=world.floor(x+12);int seed=hash(i*79);
   for(int k=0;k<6;k++){int a=hash(seed+k*11);float xx=x+2+k*4,h=3+(a&7),bend=wind(xx)*(.32f+h*.12f);int co=k%3==0?0xffa3bd6c:k%3==1?0xff638c49:0xff7ca253;
    polygon(co,xx-1,y+1,xx+1,y+1,xx+bend*.55f+1,y-h*.55f,xx+bend,y-h,xx+bend*.55f-1,y-h*.55f);}
   if((seed&7)==0){float bend=wind(x)*1.5f;polygon(0xff7e9f56,x+10,y,x+12,y,x+11+bend,y-12,x+9+bend,y-12);rect(x+7+bend,y-14,6,3,0xffd9ba75);rect(x+9+bend,y-15,2,2,0xfff0d998);}
   if((seed&15)==3){rect(x+4,y-4,9,4,0xff626f61);rect(x+6,y-6,6,3,0xffa2a795);}
  }
  void bush(float x,float y){float d=wind(x)*.7f;leafCluster(x+d,y-8,30,17,hash((int)x)+9,0xff315c40,0xff537a49,0xff8da85b);}
  void fallenTree(float x,float y,int seed){
   // Background prop; leaves and timber never create hidden collision.
   rect(x-23,y-2,49,3,0x44413229);
   polygon(0xff463d31,x-27,y-5,x-23,y-16,x+19,y-11,x+28,y-5,x+25,y-2,x-23,y-3);
   polygon(0xff8b6945,x-24,y-12,x+20,y-8,x+25,y-5,x-23,y-5);
   rect(x-26,y-13,5,9,0xffb39160);rect(x-25,y-11,3,5,0xff72543b);rect(x-23,y-10,1,3,0xffd0ac72);
   polygon(0xff75563a,x+4,y-8,x+13,y-25,x+16,y-24,x+9,y-7);
   polygon(0xff6b5138,x+15,y-7,x+30,y-18,x+33,y-16,x+20,y-5);
   leafCluster(x+25,y-10,27,17,seed,0xff385643,0xff527747,0xff819958);
   rect(x-18,y-5,9,2,0xff809451);rect(x+1,y-8,7,2,0xff7c9051);
  }
  void stump(float x,float y){
   polygon(0xff524332,x-9,y,x-5,y-14,x+5,y-14,x+7,y-3,x+11,y,x+1,y-1,x-5,y);
   rect(x-5,y-15,11,4,0xffba9562);rect(x-2,y-14,6,2,0xff79583d);
   rect(x-4,y-10,2,9,0xff967248);rect(x+3,y-9,1,7,0xffa07b4c);
  }
  void fieldStone(float x,float y,int seed){
   polygon(0xff4c5a50,x-10,y,x-8,y-7,x-3,y-10,x+6,y-9,x+11,y-3,x+8,y);
   rect(x-6,y-8,10,3,0xff889488);rect(x-7,y-4,4,2,0xff687c50);rect(x+2,y-2,7,2,0xff61734d);
   if((seed&1)==0){rect(x+13,y-4,6,4,0xff6c796d);rect(x+14,y-5,4,2,0xff9aa398);}
  }
  void driftingLeaves(int from,int to){
   // Analytic particles: no growing arrays, no physics writes, and stable world coordinates.
   for(int i=0;i<110;i++){float phase=noise(3000+i*13),t=visualTime*(.13f+noise(5000+i)*.10f)+phase;float f=t-(float)Math.floor(t);
    float x=((noise(i*31+771)*world.width()+visualTime*(14+noise(i+51)*14))%world.width()+world.width())%world.width();
    x+=wave(visualTime*1.7f+i)*11;int col=world.col(x);if(col<from||col>=to||col<0||col>=world.mapColumns)continue;
    float y=world.floor(x)-100+f*97+wave(visualTime*2.1f+i*3)*6;if(world.at(col,world.row(y))!=0)continue;
    float alpha=Math.min(1,Math.min(f*9,(1-f)*9));int color=((int)(alpha*210)<<24)|(i%4==0?0xd4bb70:i%4==1?0x9ab963:0x688f4e);
    float width=2+Math.abs(wave(visualTime*4+i))*3;
    c.save();c.translate(x,y);c.rotate(visualTime*75+i*71);rect(-width*.5f,-1,width,2,color);rect(0,-2,1,1,color);c.restore();
   }
   for(int i=0;i<36;i++){float x=(noise(i+809)*world.width()+visualTime*30)%world.width();if(x<from*T||x>to*T)continue;float y=world.floor(x)-35-noise(i+891)*65;float a=wave(visualTime*1.2f+i);if(a>.18f)rect(x,y,9+noise(i+981)*15,1,0x459ed0aa);}
  }
  void tile(int i,int j,int type){float x=i*T,y=j*T;
   if(type==EARTH){boolean surface=j==world.ground[i];int h=hash(i*57+j*117);int shade=j-world.ground[i];int dirt=shade<2?0xff72543b:shade<4?0xff614837:0xff4f4035;
    rect(x,y,T,T,dirt);for(int k=0;k<4;k++){int v=hash(h+k*17);float xx=x+((v>>>5)&15),yy=y+((v>>>12)&15);rect(xx,yy,2+(v&3),2,shade<2?0xff94704b:0xff75604c);}
    if(surface&&j==world.originalGround[i]){rect(x,y,T,5,0xff35523a);rect(x,y,T,3,0xff8bac59);for(int k=0;k<4;k++){int h2=hash(i*11+k);rect(x+k*6,y-1-(h2&3),2,3+(h2&3),0xff739951);}rect(x+3,y+5,4,3,0xff4f6b40);}
    if(world.at(i-1,j)==0){rect(x,y,2,T,0xffbc905d);rect(x+2,y+2,2,9,0xff876043);}if(world.at(i+1,j)==0){rect(x+T-3,y,3,T,0xff4c382b);}
    if(world.at(i,j-1)==0&&j!=world.originalGround[i]){rect(x,y,T,3,0xffa27b51);rect(x+2,y+3,6,2,0xffc09765);rect(x+13,y+4,8,2,0xff644831);}
    if(world.at(i,j+1)==0){rect(x,y+T-3,T,3,0xff43352e);rect(x+3,y+T-5,5,2,0xff6a4c37);}
    if(world.protectedGround(i)&&j==world.originalGround[i]){rect(x,y+5,T,4,0xff81837a);rect(x,y+5,T,1,0xffb2b09a);rect(x+T-2,y+5,2,4,0xff4c504c);}
    if(world.hp[i][j]<32)cracks(x,y,T,T,2);return;
   }
   int base=type==WOOD?0xff9b6c41:0xff777d7e;
   rect(x,y,T,T,0xff42494a);rect(x+1,y+1,T-2,T-2,base);rect(x+2,y+2,T-4,2,type==WOOD?0xffc5985f:0xffa2aaa5);
   if(type==WOOD){for(int k=0;k<3;k++){rect(x+3+k*7,y+5,1,16,0xff714f37);rect(x+4+k*7,y+8+(i+k)%5,3,1,0xffd2a16c);}rect(x+3,y+18,18,2,0xff684d3a);}
   else{rect(x+1,y+12,T-2,1,0xff52595b);rect(x+11,y+3,1,9,0xff52595b);rect(x+5,y+13,1,10,0xff52595b);rect(x+18,y+13,1,10,0xff52595b);int n=hash(i*19+j*31)&7;rect(x+3+n,y+5,4,2,0xff909894);rect(x+14,y+17,3,1,0xff666d6c);}
   if(type==STONE&&j>=world.originalGround[i]){
    int h=hash(i*79+j*127);boolean surface=world.at(i,j-1)==0;
    if(world.footing(i,j)){float density=1f;for(Post o:world.posts){float distance=Math.abs(x+T*.5f-o.x());if(distance<190){float depth=Math.max(0,j-world.originalGround[o.col]);density=Math.min(density,clamp(1.15f-distance/205f-depth*.12f,.18f,1));}}rect(x,y,T,T,blend(0xff695440,0xff594536,1-density));for(int k=0;k<6;k++){int q=hash(h+k*37);if((q&255)>density*255){rect(x+((q>>>5)&19),y+((q>>>12)&19),3,2,0xff806448);continue;}float xx=x+1+(k%2)*12+((q>>>5)&1),yy=y+1+(k/2)*8;float w=8+(q&3),hh=5+((q>>>3)&1);int rock=(q&4)==0?0xff848377:0xff777b70;rect(xx+1,yy,w-2,hh,rock);rect(xx,yy+1,w,hh-2,rock);rect(xx+2,yy+1,w-4,1,0xffa09b87);if((q&3)!=0){rect(xx+1,yy+hh-1,4,2,0xff657549);rect(xx+3,yy+hh,2,1,0xff849457);}}if(surface){rect(x,y,T,2,0xff7f9256);rect(x+3,y-1,4,2,0xff8fa35c);}}
    else if(j>=world.originalGround[i]+DIG_LIMIT){rect(x,y,T,T,0xff51463b);for(int k=0;k<4;k++){int q=hash(h+k*29);rect(x+((q>>>5)&15),y+((q>>>12)&15),3+(q&3),2,0xff66584a);}if(j==world.originalGround[i]+DIG_LIMIT){rect(x,y,T,3,0xff6d6251);rect(x+3,y+3,6,2,0xff796d58);}}
    else if(surface){rect(x,y,T,T,0xff756b54);rect(x+1,y+1,11,8,0xff83877a);rect(x+13,y+1,10,8,0xff777e72);rect(x+2,y+2,9,2,0xffa4aa90);rect(x+14,y+2,8,2,0xffa4aa90);rect(x,y+10,T,2,0xff5d6256);rect(x,y, T,1,0xff9ca58a);for(int k=0;k<4;k++){int q=hash(h+k*23);float xx=x+2+k*6;rect(xx,y+2,3+(q&3),2+(q&1),0xff60774c);if((q&3)==0)rect(xx+1,y-2,2,4,0xff89a259);}}
    else if((h&3)==0){rect(x+1,y+11,7,2,0xff657452);rect(x+6,y+12,3,3,0xff75845a);}
   }
   if(type==STONE&&!world.footing(i,j)&&world.hp[i][j]<100)cracks(x,y,T,T,(100-world.hp[i][j]+19)/20);
   int max=type==WOOD?48:100;if(type==WOOD&&world.hp[i][j]<max*.7){rect(x+9,y+5,2,7,0xff4d4140);rect(x+11,y+11,5,2,0xff4d4140);if(world.hp[i][j]<max*.35){rect(x+15,y+13,2,8,0xff4d4140);rect(x+5,y+19,10,2,0xff4d4140);}}
  }
  void flag(float x,float y,int team){int col=teamColor(team);rect(x-2,y,4,43,0xff493d31);rect(x-1,y,1,43,0xffbc9a6b);rect(x-3,y-3,6,4,0xffd5b375);
   for(int k=0;k<16;k++){float dy=wave(visualTime*4.3f-k*.40f+x*.019f)*(1.2f+k*.23f)+wind(x)*k*.10f;int h=18-(k>10?k-10:0);rect(x+2+k*3,y+3+dy,3,h,col);if(k<15)rect(x+2+k*3,y+3+dy,3,2,0xff000000|((col&0xfefefe)>>>1));}
   float d=wave(visualTime*4.3f-2.8f+x*.019f)*2.8f+wind(x)*.7f;rect(x+18,y+9+d,9,2,0xfff0dfb5);rect(x+21,y+6+d,3,8,0xfff0dfb5);
  }
  void torch(float x,float y){rect(x-2,y-3,4,13,0xff4f3826);rect(x-4,y-4,8,3,0xff9a7044);int h=7+(int)(Math.sin(world.time*14+x)*2);rect(x-3,y-5-h,6,h,0xffc67d32);rect(x-1,y-3-h,3,h-1,0xffffda85);}
  void castleTower(float x,float y,int width,int h,int team,int level){
   int shadow=0xff424b4b,stone=0xff737e79,light=0xffa5ada0;
   rect(x-width/2,y-h,width,h,shadow);
   for(int j=0;j<h/9;j++)for(int i=0;i<width/11;i++){float xx=x-width/2+2+i*11,yy=y-h+2+j*9;rect(xx,yy,10,8,(i+j)%3==0?0xff808a81:stone);rect(xx,yy,9,1,light);}
   rect(x-width/2-3,y-h,width+6,5,light);rect(x-width/2-4,y-h-4,width+8,4,shadow);
   for(int j=0;j<3;j++){float xx=x-width/2-3+j*(width+6)/3f;rect(xx,y-h-13,9,9,stone);rect(xx,y-h-13,9,2,light);}
   for(int j=0;j<level+1;j++){float yy=y-h+22+j*32;if(yy<y-10){rect(x-4,yy,8,17,0xff283538);rect(x-3,yy-3,6,3,0xff283538);rect(x-5,yy+17,10,2,light);}}
  }
  void castleBackdrop(int team){float x=world.coreX(team),y=world.coreY(team);int level=team==1?world.blueLevel:world.redLevel,co=teamColor(team);int h=118+32*(level-1);
   rect(x-66,y-h+24,132,h-24,0xff495452);
   for(int j=0;j<(h-24)/11;j++)for(int i=0;i<11;i++){float xx=x-64+i*12,yy=y-h+26+j*11;rect(xx,yy,11,10,(i+j)%4==0?0xff65716b:0xff58635f);}
   rect(x-67,y-h+24,134,4,0xff909b8e);
   castleTower(x-52,y,35,h,team,level);castleTower(x+52,y,35,h,team,level);
   if(level>=2)castleTower(x,y,42,h+24,team,level);
   rect(x-24,y-50,48,50,0xff35413f);rect(x-18,y-57,36,10,0xff35413f);
   flag(x-52,y-h-53,team);flag(x+52,y-h-53,team);for(int side=0;side<2;side++){int idx=world.castleIndex(team);ironGate(world.castleGateX(team,side),y,GATE_HEIGHT,world.castleGateAnim[idx][side],world.castleGates[idx][side],200);}
  }
  void core(int team){float x=world.coreX(team),y=world.coreY(team);int co=teamColor(team);
   rect(x-23,y-76,46,34,0xff303e3d);rect(x-20,y-73,40,30,co);polygon(co,x-20,y-43,x+20,y-43,x,y-34);rect(x-3,y-69,6,17,0xffecd7a1);rect(x-9,y-63,18,4,0xffecd7a1);
   torch(x-30,y-35);torch(x+30,y-35);
   rect(x-17,y-5,34,5,0xff414957);rect(x-12,y-9,24,4,0xffa8a29a);float bob=(float)Math.sin(world.time*3)*2;
   polygon(co,x,y-39+bob,x+12,y-25+bob,x+9,y-12+bob,x-9,y-12+bob,x-12,y-25+bob);
   polygon(0xffe1f5e2,x,y-37+bob,x-8,y-25+bob,x-4,y-15+bob,x+2,y-26+bob);
  }
  void cracks(float x,float y,float w,float h,int n){if(n<=0)return;int dark=0xff353e38;rect(x+w*.48f,y+2,2,h*.27f,dark);rect(x+w*.36f,y+h*.26f,w*.16f,2,dark);rect(x+w*.36f,y+h*.26f,2,h*.30f,dark);if(n>=2){rect(x+w*.36f,y+h*.55f,w*.28f,2,dark);rect(x+w*.62f,y+h*.55f,2,h*.40f,dark);}if(n>=3){rect(x+1,y+h*.38f,w*.37f,2,dark);rect(x+w*.72f,y+h*.25f,w*.25f,2,dark);}if(n>=4){rect(x+1,y+1,w*.22f,4,dark);rect(x+w*.75f,y+h-5,w*.23f,4,dark);}}
  void ironGate(float x,float y,float h,float open,int health,int max){if(health<=0)return;float top=y-h,visible=h*(1-open);if(visible<.5f)return;rect(x-9,top,18,h,0xff293735);rect(x-11,top-4,22,5,0xff8a9588);rect(x-8,top,16,visible,0xff46534f);for(int k=0;k<4;k++)rect(x-7+k*4,top,2,visible,0xff9aa79d);for(float yy=top+7;yy<top+visible;yy+=14)rect(x-8,yy,16,3,0xff69766f);if(health<max)cracks(x-8,top,16,Math.max(4,visible),(max-health)*5/max+1);}
  // Bastion concept: strict side-on cutaway. All deck and gate coordinates
  // are shared with the simulation; decorations never add invisible collision.
  final BastionArt bastionArt=new BastionArt();
  int bastionsDrawn=0;
  void outpost(Post o){float x=o.x(),y=world.postY(o),roof=world.roofY(o);
   if(x<camX-170||x>camX+W/zoom+170)return;
   if(o.ruins){
    for(int k=0;k<11;k++){int h=hash(o.col*117+k*61);float xx=x-46+k*9,hh=5+(h&7);rect(xx,y-hh,9,hh,0xff444d47);rect(xx+1,y-hh+1,7,hh-2,0xff68756e);rect(xx+1,y-hh+1,6,2,0xff929b8e);}
    for(int k=0;k<8;k++){float phase=(world.time*.38f+k/8f)%1f;float xx=x-12+k%3*12+(float)Math.sin(phase*5+k)*9+phase*12;float yy=y-9-phase*61;int alpha=(int)(105*(1-phase));int shade=(alpha<<24)|0x52605d;float size=5+phase*9;rect(xx-size/2,yy,size,size,shade);rect(xx-size/2+2,yy-3,size-3,3,shade);}
    centered(o.name+" • разрушен",x,y-48,11,0xffbbb8aa);return;
   }
   bastionArt.draw(c,o.level,o.team,x,y);bastionsDrawn++;
   for(int side=0;side<2;side++){
    float gx=world.gateX(o,side);
    ironGate(gx,y,GATE_HEIGHT,o.gateAnim[side],o.gate,o.maxGate());
    torch(x+(side==0?-43:43),y-29);
    if(o.level==3){float xx=x+(side==0?-67:67),yy=roof-19;
     for(int j=-1;j<=1;j++){float h=5+3*wave(visualTime*12+j*2+xx);rect(xx+j*3-1,yy-h,3,h,0xffe78a32);rect(xx+j*3,yy-h+2,2,Math.max(1,h-2),0xffffd270);}
    }
   }
   float label=roof-56;flag(x-4,label,o.team);
   rect(x-35,label-11,70,5,0xff24383b);rect(x-34,label-10,68*world.integrity(o),3,0xffd2a66a);
   if(o.capturing!=0){rect(x-35,label-20,70,5,0xff293438);rect(x-35,label-20,70*o.progress,5,teamColor(o.capturing));}
   rect(x-87,label-44,174,25,0xb023343d);centered(o.name+" • "+o.health+"/"+o.maxHealth()+" HP",x,label-25,11,0xfff0e5cc);centered("Ур. "+o.level,x,label-35,10,0xffe1e6d9);
  }
  // Opt-in emulator smoke test; normal launches never alter the match.
  void verifyBastionRendering(){
   if(bitmap==null||c==null)throw new IllegalStateException("View not laid out");
   BastionArt.selfTest();
   Post o=world.posts.get(world.posts.size()/2);int level=o.level,team=o.team,gate=o.gate;float oldX=camX,oldY=camY;
   camX=o.x()-W/(2*zoom);camY=world.postY(o)-(bottom-top)*.7f/zoom;
   for(int l=1;l<=3;l++)for(int t=-1;t<=1;t++){
    o.level=l;o.team=t;o.gate=t==0?0:o.maxGate();int before=bastionsDrawn;
    scene();if(bastionsDrawn<=before)throw new AssertionError("Bastion was not drawn");
    if(t==1){try(java.io.FileOutputStream stream=getContext().openFileOutput("bastion-level-"+l+".png",0)){bitmap.compress(Bitmap.CompressFormat.PNG,100,stream);}catch(java.io.IOException e){throw new IllegalStateException(e);}}
   }
   o.level=level;o.team=team;o.gate=gate;camX=oldX;camY=oldY;
   int chosen=world.mapSize;for(int sz=0;sz<3;sz++){world.setMapSize(sz);world.reset();camera(1);scene();hud();}world.setMapSize(chosen);world.reset();camera(1);
   android.util.Log.i("TinySiege","PASS: all nine bastion sprites rendered through actual scene");
   invalidate();
  }
  void aimPreview(){Unit u=world.player;if(!u.archer||u.hp<=0||(!world.aimLocked&&!u.charging))return;
   float[] a=world.manualTrajectory(u);int color=u.charging&&u.charge>=CHARGE_TIME?0xffa4f4d0:0xfff8e6ab;
   float x=a[0],y=a[1],vx=a[2],vy=a[3],dt=.005f;
   for(int k=1;k<=400;k++){x+=vx*dt;y+=vy*dt+.5f*ARROW_G*dt*dt;vy+=ARROW_G*dt;
    boolean hit=world.arrowSolid(x,y,u.team);
    if(!hit)for(Unit v:world.units)if(v.hp>0&&v.team!=u.team&&Math.abs(x-v.x)<=BODY_W&&y>=v.y-BODY_H&&y<=v.y){hit=true;break;}
    if(hit){rect(x-5,y-1,11,2,color);rect(x-1,y-5,2,11,color);break;}if(k%14==0){rect(x-2,y-2,4,4,0x882b3534);rect(x-1,y-1,2,2,color);}
   }
   if(world.aimLocked){float xx=world.aimX,yy=world.aimY;p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);c.drawCircle(xx,yy,7,p);p.setStyle(Paint.Style.FILL);rect(xx-11,yy,6,1,color);rect(xx+6,yy,6,1,color);rect(xx,yy-11,1,6,color);rect(xx,yy+6,1,6,color);}
  }
  void aimAtScene(float sx,float sy){world.targetAim(camX+(sx-shakeX)/zoom,camY+(sy-top)/zoom);}
  void dragAim(float sx,float sy){if(fieldAim||sy<bottom-3){fieldAim=true;aimAtScene(sx,sy);}}
  void unit(Unit u){
   if(u.hp<=0)return;
   if(u.grounded)rect(u.x-10,u.y-1,20,2,0x55302c25);
   knightArt.draw(c,u,world.time);
   if(u.slamming){for(int j=0;j<3;j++)rect(u.x-8+j*7,u.y-49-j*3,2,15,0xffeddb9d);polygon(0xffffe7b0,u.x-12,u.y-9,u.x+12,u.y-9,u.x,u.y+8);}
   if(u.slamFlash>0){float radius=SLAM_RADIUS*(1-u.slamFlash/.32f);for(int j=0;j<8;j++){float a=j*.785f;rect(u.x+(float)Math.cos(a)*radius-3,u.y-3+(float)Math.sin(a)*radius*.18f,6,3,0xffffd67e);}}
   if(u.charging||(u.archer&&u.chargedShot)){int col=u.archer?0xff9eead4:0xffffd36b;for(int j=0;j<4;j++){float a=world.time*8+j*1.57f;rect(u.x+(float)Math.cos(a)*18-1,u.y-19+(float)Math.sin(a)*18,3,3,col);}}
   if(u.dash>0){polygon(0xffe9bf64,u.x-u.face*35,u.y-21,u.x-u.face*8,u.y-34,u.x+u.face*12,u.y-18,u.x-u.face*8,u.y-8);}
   if(u.archer&&u.skillFlash>0){for(int j=-1;j<=1;j++)rect(u.x+u.face*17-2,u.y-22+j*5,9,2,0xffc7f6dc);}

   if(u.hp<u.maxHp()){rect(u.x-10,u.y-44,20,3,0xff33434b);rect(u.x-10,u.y-44,20*Math.max(0,u.hp)/u.maxHp(),3,u.team==1?0xff8ed1b0:0xffe89a75);}
   if(u.charging||(u.archer&&u.chargedShot&&u.windup>0)){float progress=u.charging?u.charge/CHARGE_TIME:1-u.windup/CHARGE_TIME;rect(u.x-15,u.y-51,30,4,0xff29363b);rect(u.x-15,u.y-51,30*Math.max(0,Math.min(1,progress)),4,0xffffd36b);}
   if(u.dash>0){for(int k=0;k<3;k++)rect(u.x-u.dashDir*(12+k*8)-4,u.y-18+k*5,9,2,0xffefcb8c);}
   if(u.stun>0){for(int k=0;k<3;k++){float a=world.time*9+k*2.094f;float x=u.x+(float)Math.cos(a)*10,y=u.y-40+(float)Math.sin(a)*3;rect(x-1,y-3,3,7,0xffffd96c);rect(x-3,y-1,7,3,0xffffd96c);}}
   if(u.parryFlash>0){float x=u.x+u.face*13,y=u.y-23;rect(x-2,y-9,4,18,0xffffe2a4);rect(x-8,y-2,16,4,0xffffe2a4);}
   if(u.healClock>0&&u.hp<u.maxHp()){float yy=u.y-47-(world.time*15%12);rect(u.x+11,yy,3,9,0xffa0df9f);rect(u.x+8,yy+3,9,3,0xffa0df9f);}
   if(u.level>1)text("★"+u.level,u.x+13,u.y-38,9,0xffffda86);
  }
  void scene(){sky();c.save();c.clipRect(0,top,W,bottom);c.translate(shakeX,top);c.scale(zoom,zoom);c.translate(-camX,-camY);
   rect(0,HEIGHT,world.width(),500,0xff4f4035);
   int from=Math.max(0,(int)(camX/T)-2),to=Math.min(world.mapColumns,(int)((camX+W/zoom)/T)+3);
   for(int i=from;i<to;i++)if(i>10&&i<world.mapColumns-11){boolean near=false;for(Post o:world.posts)if(Math.abs(i*T+12-o.x())<POST_HALF+20)near=true;if(!near&&!world.protectedGround(i)&&world.ground[i]==world.originalGround[i]){float xx=i*T+12,yy=world.floor(xx);if(i%13==2&&i>1&&i+1<world.mapColumns&&world.ground[i-1]==world.ground[i]&&world.ground[i+1]==world.ground[i])fallenTree(xx,yy,hash(i));else if(i%9==3)stump(xx,yy);else if(i%5==2||i%11==4)tree(xx,yy,i%2);else if(i%4==1)bush(xx,yy);else if(i%3==0)fieldStone(xx,yy,hash(i));}}
   castleBackdrop(1);castleBackdrop(-1);
   for(int i=from;i<to;i++)for(int j=world.originalGround[i];j<R;j++)if(world.at(i,j)==0){float x=i*T,y=j*T;rect(x,y,T,T,0xff45362c);int h=hash(i*157+j*89);for(int n=0;n<5;n++){int q=hash(h+n*29);rect(x+((q>>>4)&19),y+((q>>>10)&19),2+(q&3),2,0xff624a36);}if(world.at(i,j-1)!=0)rect(x,y,T,4,0xff352b24);if(world.at(i-1,j)!=0)rect(x,y,3,T,0xff55402d);}
   for(int i=from;i<to;i++)for(int j=Math.max(0,(int)(camY/T)-1);j<Math.min(R,(int)((camY+(bottom-top)/zoom)/T)+2);j++)if(world.tile[i][j]!=0)tile(i,j,world.tile[i][j]);
   for(int i=from;i<to;i++)grass(i);driftingLeaves(from,to);core(1);core(-1);for(Post o:world.posts)outpost(o);knightArt.corpses(c,world.time);for(Unit u:world.units)if(u.x>=camX-40&&u.x<=camX+W/zoom+40)unit(u);
   for(Debris d:world.debris){c.save();c.translate(d.x,d.y);c.rotate(d.angle);rect(-10,-10,20,20,d.type==WOOD?0xffa46b3c:0xff929ba2);rect(-9,-9,18,3,0xffd2c2ac);c.restore();}
   for(Rubble d:world.rubble){c.save();c.translate(d.x,d.y);c.rotate(d.angle);int co=d.type==WOOD?0xffa77743:d.type==STONE?0xff969e97:0xff96704b;rect(-d.size*.5f,-d.size*.5f,d.size,d.type==WOOD?Math.max(2,d.size*.55f):d.size,0xff55412f);rect(-d.size*.5f,-d.size*.5f,Math.max(1,d.size-1),Math.max(1,d.size*.55f),co);c.restore();}
   for(Fire f:world.fires){float x=f.post==null?f.i*T+12:f.post.x()+(f.panel%2==0?-POST_GATE:POST_GATE),y=f.post==null?f.j*T+12:world.panelY(f.post,f.panel/2)-12;
    for(int k=0;k<3;k++){float xx=x-6+k*6,hh=6+(float)(Math.sin(world.time*19+k*3)*3+3);rect(xx,y-hh,5,hh,0xffca6634);rect(xx+1,y-hh+2,3,hh-2,0xffffca62);rect(xx+1,y-2,2,3,0xffffed9c);}
    float t=(world.time*18+x)%17;rect(x-2+(float)Math.sin(t)*5,y-10-t,5,3,0x9970685d);
   }
   for(Bomb b:world.bombs){rect(b.x-5,b.y-4,10,8,0xff343b3b);rect(b.x-4,b.y-5,8,10,0xff232d30);rect(b.x-3,b.y-4,4,2,0xff8c9491);rect(b.x+2,b.y-8,2,4,0xffb08750);rect(b.x+3,b.y-9,3,3,0xffffd475);if(b.fuse<.4f)rect(b.x-2,b.y-2,4,4,0xffcc5a3b);}
   for(Blast b:world.blasts){float t=1-b.life/.45f,rad=BOMB_RADIUS*(.2f+t*.8f);p.setColor((Math.max(0,Math.min(210,(int)(b.life/.45f*210)))<<24)|0xf7b45a);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawCircle(b.x,b.y,rad,p);p.setStyle(Paint.Style.FILL);
    if(t<.4f){p.setColor(0x88fbc16a);c.drawCircle(b.x,b.y,rad*.7f,p);p.setColor(0xfffce3a1);c.drawCircle(b.x,b.y,rad*.38f,p);}
    for(int k=0;k<9;k++){float aa=k*.698f;rect(b.x+(float)Math.cos(aa)*rad*.8f-3,b.y+(float)Math.sin(aa)*rad*.8f-3,6,6,0x99776c5b);}
   }
   for(Arrow a:world.arrows){c.save();c.translate(a.x,a.y);c.rotate((float)Math.toDegrees(Math.atan2(a.vy,a.vx)));rect(-13,-1,12,2,0xffa97944);rect(-14,-2,4,4,0xffe8e4d3);polygon(0xffdce3db,0,-3,5,0,0,3);c.restore();}
   if(showBlood)for(Blood b:world.blood){int alpha=(int)(255*Math.min(1,b.life/1.5f));rect(b.x,b.y,b.settled?b.size+2:b.size,b.settled?1.5f:b.size,(alpha<<24)|0x8e2228);if(!b.settled)rect(b.x,b.y,1,1,(alpha<<24)|0xc94a43);}
   for(Spark s:world.sparks)rect(s.x,s.y,3,3,s.color);
   if(world.player.hp>0){aimPreview();unit(world.player);float x=world.player.x,y=world.player.y;polygon(0xffffd981,x-5,y-54,x+5,y-54,x,y-48);}
   c.restore();
  }
  void button(int i,String s,boolean on){RectF b=buttons[i];rect(b.left,b.top,b.width(),b.height(),0xff15212a);rect(b.left+1,b.top+1,b.width()-2,b.height()-3,on?0xff9f7540:0xff344d5b);rect(b.left+2,b.top+2,b.width()-4,2,on?0xffe6c17b:0xff6d8992);int fs=i>=7?10:14;p.setTypeface(font);p.setTextSize(fs);while(fs>9&&p.measureText(s)>b.width()-6)p.setTextSize(--fs);centered(s,b.centerX(),b.centerY()+fs*.33f,fs,0xfff1e5c9);}
  void hud(){
   Arrays.fill(visible,false);Unit u=world.player;
   rect(0,0,W,top+20,0xff232f36);rect(0,top+19,W,2,0xff9a8868);
   text("TINY SIEGE",8,18,13,0xffe8ddc0);
   coinIcon(119,7);text("Золото "+u.coins,135,18,13,0xffffd382);
   visible[7]=true;button(7,"II",false);
   float bw=(W-25)/2f;
   text("Синие "+Math.max(0,world.blue)+" • ур."+world.blueLevel,8,34,11,0xffa6d7fa);
   text("Красные "+Math.max(0,world.red)+" • ур."+world.redLevel,W/2f+4,34,11,0xffffb3a5);
   rect(8,38,bw,6,0xff14242e);rect(8,38,bw*Math.max(0,world.blue)/world.maxCore(1),6,0xff4a9fdb);
   rect(W/2f+4,38,bw,6,0xff14242e);rect(W/2f+4,38,bw*Math.max(0,world.red)/world.maxCore(-1),6,0xffd96956);
   rect(8,52,84,8,0xff17252a);rect(9,53,82*Math.max(0,u.hp)/u.maxHp(),6,0xff6ba56b);
   text("HP "+u.hp+"/"+u.maxHp(),100,61,11,0xffe8e5ca);text((u.archer?"Лучник":"Мечник")+" • ур."+u.level,190,61,11,0xffe8e5ca);
   rect(0,bottom,W,H-bottom,0xff28353a);rect(0,bottom,W,2,0xff918061);
   int owned=0,enemy=0,neutral=0;for(Post o:world.posts)if(!o.ruins){if(o.team==1)owned++;else if(o.team==-1)enemy++;else neutral++;}
   text("Форты "+owned+":"+neutral+":"+enemy+"  •  Бойцы "+world.count(1)+":"+world.count(-1),8,bottom+12,10,0xffd4d8c8);
   stickArt();
   String atk=u.stun>0?"Стан":u.charging?(u.charge>=CHARGE_TIME?(u.archer?"Залп":"Рывок"):"Заряд"):u.attack>0?String.format(java.util.Locale.US,"%.1f с",u.attack):(u.archer?"Лук":"Меч");
   actionButton(3,atk,u.charging||down(4));
   if(!u.archer)actionButton(4,u.guard>0?"Блок":"Щит",down(5));
   if(u.bombs>0){if(u.archer)buttons[11].set(W-130,H-57,W-83,H-10);else buttons[11].set(W-187,H-49,W-145,H-7);actionButton(11,"Бомба "+u.bombs,u.bombCd>0);}
   RectF q=buttons[3];if(u.charging||u.attack>0||u.stun>0){float fr=u.charging?u.charge/CHARGE_TIME:u.stun>0?u.stun/PARRY_STUN:u.attack/(u.archer?BOW_CD:SWORD_CD);rect(q.left+6,q.bottom-5,(q.width()-12)*Math.min(1,fr),3,u.stun>0?0xffda7764:0xffe3b65e);}
   if(u.hp>0){
    Post near=world.nearbyOwnPost(u);boolean base=near==null&&world.nearBase(u);
    if(near!=null||base){int level=near!=null?near.level:world.blueLevel,cost=near!=null?near.cost():world.baseCost(u);String why=near!=null?world.postProblem(u,near):world.baseProblem(u);
     contextButton(5,(near!=null?"Форт":"Замок")+(level<3?" ↑ "+cost:""),why.isEmpty()?"Уровень "+(level+1):why,why.isEmpty());}
    if(u.level<3){int cost=world.levelCost(u);contextButton(6,"Боец ↑ "+cost,u.coins>=cost?"Уровень "+(u.level+1):"Не хватает "+(cost-u.coins),u.coins>=cost);}
    if(world.shopNear(u)&&u.bombs<BOMB_MAX)contextButton(12,"Бомба +20",u.coins>=BOMB_COST?"Купить":"Не хватает "+(BOMB_COST-u.coins),u.coins>=BOMB_COST);
    if(world.canChangeClass()){visible[10]=true;button(10,u.archer?"Стать мечником":"Стать лучником",false);}
   }
   if(world.noticeTime>0){p.setTypeface(font);p.setTextSize(11);String msg=world.notice;while(msg.length()>1&&p.measureText(msg)>W-20)msg=msg.substring(0,msg.length()-1);centered(msg,W/2f,top+35,11,0xffffd987);}
   if(world.player.hp<=0&&world.outcome==0){float cy=(top+bottom)/2;rect(W/2f-105,cy-25,210,50,0xdd22333d);centered("Возрождение "+Math.max(0,(int)Math.ceil(world.playerRespawn))+" с",W/2f,cy+5,16,0xfff3d7a0);}
   if(world.outcome!=0){float yy=(bottom+top)/2-60;rect(0,top,W,bottom-top,0x8a13202c);rect(W/2f-145,yy,290,120,0xff253b49);centered(world.outcome==1?"ПОБЕДА!":"КРЕПОСТЬ ПАЛА",W/2f,yy+36,22,0xffffd480);centered("Побеждено врагов: "+world.kills,W/2f,yy+62,14,0xffe4eadf);centered("Коснись экрана для выхода в меню",W/2f,yy+93,12,0xffe4eadf);}
  }
  protected void onDraw(Canvas out){if(bitmap==null||c==null||paused)return;long now=System.nanoTime();float dt=last==0?0:Math.min(.10f,(now-last)/1e9f);last=now;acc+=dt;visualTime+=dt;
   for(int i=0;i<pressFx.length;i++)pressFx[i]=Math.max(0,pressFx[i]-dt);
   if(page==PLAY){world.playerAttack=false;world.playerGuard=down(5);
   while(acc>=1f/60){boolean climbHold=vertical==-1&&world.ladderNear(world.player)!=null;boolean jumpNow=jumpBuffer>0&&world.player.grounded;world.step(1f/60,movement(),jumpNow||climbHold);jumpBuffer=jumpNow||climbHold?0:Math.max(0,jumpBuffer-1f/60);knightArt.update(world);acc-=1f/60;}
   for(int i=0;i<world.sounds.length;i++)if(world.sounds[i]!=0){audio.play(i);world.sounds[i]=0;}
   audio.battleVoices(world);
   camera(Math.min(1,dt*9));shakeX=screenShake?(float)Math.sin(now*.000000073)*world.shake:0;scene();hud();}else{acc=0;shakeX=0;menu();}
   scale=Math.min(getWidth()/(float)W,getHeight()/(float)H);ox=(getWidth()-W*scale)/2;oy=(getHeight()-H*scale)/2;out.drawColor(0xff13202a);p.setFilterBitmap(false);out.drawBitmap(bitmap,null,new RectF(ox,oy,ox+W*scale,oy+H*scale),p);postInvalidateOnAnimation();
  }
  public boolean onTouchEvent(MotionEvent e){int action=e.getActionMasked(),idx=e.getActionIndex(),id=e.getPointerId(idx);
   if(page!=PLAY){if(action==MotionEvent.ACTION_DOWN){float x=(e.getX(idx)-ox)/scale,y=(e.getY(idx)-oy)/scale;for(int k=0;k<menuBounds.size();k++)if(menuBounds.get(k).contains(x,y)){menuActions.get(k).run();break;}}return true;}
   if(action==MotionEvent.ACTION_CANCEL){clearControls();return true;}
   if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP){int key=held.get(id);held.delete(id);if(id==aimId){dragAim((e.getX(idx)-ox)/scale,(e.getY(idx)-oy)/scale);aimId=-1;fieldAim=false;world.releasePlayerCharge();}else if(key==4)world.releasePlayerCharge();if(id==stickId)releaseStick();return true;}
   if(action==MotionEvent.ACTION_MOVE){for(int i=0;i<e.getPointerCount();i++){int pid=e.getPointerId(i);float x=(e.getX(i)-ox)/scale;if(pid==aimId)dragAim(x,(e.getY(i)-oy)/scale);else if(pid==stickId)updateStick(x,(e.getY(i)-oy)/scale);}return true;}
   if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){float a=(e.getX(idx)-ox)/scale,b=(e.getY(idx)-oy)/scale;if(world.outcome!=0){hasMatch=false;switchPage(HOME);return true;}
    if(a>=4&&a<=125&&b>=bottom+5&&b<=H&&stickId==-1){stickId=id;stickOrigin=stickX;stickOriginY=stickY;updateStick(a,b);return true;}
    for(int i=0;i<buttons.length;i++)if(visible[i]&&buttons[i].contains(a,b)){
     pressFx[i]=.16f;
     if(i==11){if(!world.throwBomb(world.player))world.message("Бомба: перезарядка");return true;}
     if(i==12){if(!world.buyBomb(world.player))world.message("Не хватает золота или магазин недоступен");return true;}
     if(i==10){if(world.canChangeClass()){clearControls();world.changeClass();}return true;}
     if(i==4&&world.player.archer)continue;
     if(i==3||i==4){if(i==3&&!down(4)&&aimId<0){world.beginPlayerCharge();if(world.player.archer){aimId=id;fieldAim=false;aimStartX=a;aimStartY=b;}}held.put(id,i+1);return true;}
     if(i==5)world.improveNearby();else if(i==6)world.improveUnit(world.player,true);else if(i==7)switchPage(PAUSE);return true;
    }
    if(world.player.archer&&b>=top+20&&b<bottom&&aimId<0&&!down(4)){aimId=id;fieldAim=true;aimAtScene(a,b);world.beginPlayerCharge();}
    return true;
   }return true;
  }
 }
}
