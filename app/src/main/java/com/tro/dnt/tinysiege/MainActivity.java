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
 public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(128);getWindow().getDecorView().setSystemUiVisibility(5894);game=new Game(this);setContentView(game);}
 @Override public void onBackPressed(){if(game!=null&&game.backMenu())return;super.onBackPressed();}
 protected void onResume(){super.onResume();if(game!=null)game.resumeGame();}
 protected void onPause(){if(game!=null)game.pauseGame();super.onPause();}
 protected void onDestroy(){if(game!=null)game.audio.release();super.onDestroy();}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)getWindow().getDecorView().setSystemUiVisibility(5894);}
 static final class Game extends View {
  final BattleWorld world=new BattleWorld(); final KnightArt knightArt=new KnightArt(); final SiegeAudio audio; final Paint p=new Paint();final SparseIntArray held=new SparseIntArray();
  final RectF[] buttons=new RectF[13]; int controlMode=0,stickId=-1,stickDirection=0; float stickX,stickY,stickOrigin,stickKnob,aimStartX,aimStartY; int aimId=-1; boolean fieldAim; final Typeface font=Typeface.create("sans-serif-condensed",Typeface.BOLD);
  Bitmap bitmap;Canvas c;int W=640,H=360;boolean portrait,paused;
  static final int HOME=0,MATCH=1,SETTINGS=2,PLAY=3,PAUSE=4;int page=HOME,settingsReturn=HOME;boolean hasMatch=false,showBlood=true,screenShake=true;
  int allies=4,enemies=5,allyType=0,enemyType=0,aiDifficulty=1,hero=0,musicLevel=7,effectsLevel=10;
  final SharedPreferences prefs;final ArrayList<RectF> menuBounds=new ArrayList<>();final ArrayList<Runnable> menuActions=new ArrayList<>();
  float camX,camY,zoom=1,scale=1,ox,oy,top=52,bottom,acc,shakeX;long last;int lastTile=-1;
  Game(Activity a){super(a);audio=new SiegeAudio(a);for(int i=0;i<buttons.length;i++)buttons[i]=new RectF();prefs=a.getPreferences(0);controlMode=prefs.getInt("controls10",1);allies=prefs.getInt("allies",4);enemies=prefs.getInt("enemies",5);allyType=prefs.getInt("allyType",0);enemyType=prefs.getInt("enemyType",0);aiDifficulty=prefs.getInt("difficulty",1);hero=prefs.getInt("hero",0);musicLevel=prefs.getInt("musicVolume",7);effectsLevel=prefs.getInt("effectsVolume",10);showBlood=prefs.getBoolean("showBlood",true);screenShake=prefs.getBoolean("screenShake",true);allies=Math.max(0,Math.min(7,allies));enemies=Math.max(1,Math.min(8,enemies));allyType=Math.max(0,Math.min(2,allyType));enemyType=Math.max(0,Math.min(2,enemyType));aiDifficulty=Math.max(0,Math.min(2,aiDifficulty));hero=Math.max(0,Math.min(1,hero));audio.setVolumes(musicLevel/10f,effectsLevel/10f);setFocusable(true);}
  void resumeGame(){paused=false;last=0;audio.resume();invalidate();}
  void pauseGame(){paused=true;clearControls();audio.pause();}
  protected void onSizeChanged(int w,int h,int ow,int oh){if(w<=0||h<=0)return;portrait=h>w;
   if(portrait){W=360;H=Math.round(360f*h/w);}else{H=360;W=Math.round(360f*w/h);}
   if(bitmap!=null)bitmap.recycle();bitmap=Bitmap.createBitmap(W*2,H*2,Bitmap.Config.ARGB_8888);c=new Canvas(bitmap);c.scale(2,2);clearControls();layout();camera(1);}
  void saveOptions(){prefs.edit().putInt("allies",allies).putInt("enemies",enemies).putInt("allyType",allyType).putInt("enemyType",enemyType).putInt("difficulty",aiDifficulty).putInt("hero",hero).putInt("musicVolume",musicLevel).putInt("effectsVolume",effectsLevel).putInt("controls10",controlMode).putBoolean("showBlood",showBlood).putBoolean("screenShake",screenShake).apply();audio.setVolumes(musicLevel/10f,effectsLevel/10f);}
  void switchPage(int next){clearControls();acc=0;last=0;page=next;menuBounds.clear();menuActions.clear();invalidate();}
  boolean backMenu(){if(page==HOME)return false;if(page==PLAY)switchPage(PAUSE);else if(page==PAUSE)switchPage(PLAY);else if(page==SETTINGS)switchPage(settingsReturn);else switchPage(HOME);return true;}
  void beginMatch(){saveOptions();world.configure(allies,enemies,allyType,enemyType,aiDifficulty,hero);reset();hasMatch=true;switchPage(PLAY);}
  void menuButton(float x,float y,float w,float h,String label,boolean primary,Runnable action){
   rect(x,y,w,h,0xff15232c);rect(x+1,y+1,w-2,h-3,primary?0xff99703d:0xff354e59);rect(x+2,y+2,w-4,2,primary?0xffe4bd79:0xff718f93);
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
    menuButton(x,yy,w,38,"Выход",false,()->((Activity)getContext()).finish());centered("v0.15.7",W/2f,H-16,11,0xffa7b7b4);return;
   }
   if(page==PAUSE){float y=H/2f-105;centered("ПАУЗА",W/2f,y,26,0xffffd99a);y+=22;
    menuButton(x,y,w,37,"Продолжить",true,()->switchPage(PLAY));y+=46;
    menuButton(x,y,w,37,"Начать заново",false,()->{reset();switchPage(PLAY);});y+=46;
    menuButton(x,y,w,37,"Настройки",false,()->{settingsReturn=PAUSE;switchPage(SETTINGS);});y+=46;
    menuButton(x,y,w,37,"Главное меню",false,()->switchPage(HOME));return;
   }
   boolean match=page==MATCH;centered(match?"НОВОЕ СРАЖЕНИЕ":"НАСТРОЙКИ",W/2f,25,22,0xffffd99a);
   float gap=45, start=match?43:49;boolean two=!portrait||H<440;float cw=two?Math.min(250,(W-52)/2f):Math.min(320,W-28);float lx=two?W/2f-cw-8:(W-cw)/2f;float rx=two?W/2f+8:lx;
   float y=start;String[] types={"Смешанные","Мечники","Лучники"},diff={"Лёгкий","Средний","Сложный"};
   if(match){
    centered("Режим: Осада • 3 аванпоста",W/2f,41,10,0xffbbcecb);y=49;
    option(lx,y,cw,"Союзники (без игрока)",""+allies,()->{allies=Math.max(0,allies-1);saveOptions();},()->{allies=Math.min(7,allies+1);saveOptions();});
    option(lx,y+gap,cw,"Состав союзников",types[allyType],()->{allyType=(allyType+2)%3;saveOptions();},()->{allyType=(allyType+1)%3;saveOptions();});
    option(two?rx:lx,two?y:y+gap*2,cw,"Противники",""+enemies,()->{enemies=Math.max(1,enemies-1);saveOptions();},()->{enemies=Math.min(8,enemies+1);saveOptions();});
    option(two?rx:lx,two?y+gap:y+gap*3,cw,"Состав противников",types[enemyType],()->{enemyType=(enemyType+2)%3;saveOptions();},()->{enemyType=(enemyType+1)%3;saveOptions();});
    option(lx,two?y+gap*2:y+gap*4,cw,"Сложность противника",diff[aiDifficulty],()->{aiDifficulty=(aiDifficulty+2)%3;saveOptions();},()->{aiDifficulty=(aiDifficulty+1)%3;saveOptions();});
    option(two?rx:lx,two?y+gap*2:y+gap*5,cw,"Класс игрока",hero==0?"Мечник":"Лучник",()->{hero=1-hero;saveOptions();},()->{hero=1-hero;saveOptions();});
   }else{
    option(lx,y,cw,"Музыка",musicLevel*10+"%",()->{musicLevel=Math.max(0,musicLevel-1);saveOptions();},()->{musicLevel=Math.min(10,musicLevel+1);saveOptions();});
    option(lx,y+gap,cw,"Звуки и голоса",effectsLevel*10+"%",()->{effectsLevel=Math.max(0,effectsLevel-1);saveOptions();},()->{effectsLevel=Math.min(10,effectsLevel+1);saveOptions();});
    option(two?rx:lx,two?y:y+gap*2,cw,"Управление",controlMode==1?"Джойстик":"Кнопки",()->{controlMode=1-controlMode;saveOptions();},()->{controlMode=1-controlMode;saveOptions();});
    option(two?rx:lx,two?y+gap:y+gap*3,cw,"Тряска камеры",screenShake?"Включена":"Выключена",()->{screenShake=!screenShake;saveOptions();},()->{screenShake=!screenShake;saveOptions();});
    option(lx,two?y+gap*2:y+gap*4,cw,"Кровь",showBlood?"Включена":"Выключена",()->{showBlood=!showBlood;saveOptions();},()->{showBlood=!showBlood;saveOptions();});
   }
   float by=two?Math.min(H-48,y+gap*3+16):Math.max(y+gap*(match?6:5)+7,H-92);
   if(match){menuButton(x,by,w,34,"НАЧАТЬ БОЙ",true,()->beginMatch());menuButton(x,by+40,w,30,"Назад",false,()->switchPage(HOME));}
   else menuButton(x,Math.min(H-43,by),w,34,"Назад",true,()->switchPage(settingsReturn));
  }
  void clearControls(){held.clear();stickId=-1;stickDirection=0;stickKnob=0;aimId=-1;fieldAim=false;world.cancelPlayerCharge();}
  void layout(){bottom=H-(portrait?101:86);float y=bottom+37;
   buttons[0].set(8,H-62,62,H-8);buttons[1].set(67,H-62,121,H-8);
   buttons[2].set(W-61,H-61,W-9,H-9);
   buttons[4].set(W-181,H-61,W-129,H-9);
   buttons[3].set(W-124,H-64,W-66,H-6);
   buttons[5].set(W-136,bottom+3,W-73,bottom+20);buttons[6].set(W-69,bottom+3,W-8,bottom+20);
   buttons[7].set(W-50,5,W-5,28);buttons[8].set(W-102,5,W-54,28);buttons[9].set(W-153,5,W-106,28);
   buttons[10].set(8,top+38,124,top+61);buttons[11].set(W-211,bottom+3,W-140,bottom+20);buttons[12].set(W/2f-34,top+38,W/2f+34,top+61);
   stickX=65;stickY=H-35;stickOrigin=stickX;stickKnob=0;zoom=portrait?.94f:.84f;
  }
  int movement(){return controlMode==1?stickDirection:(down(2)?1:0)-(down(1)?1:0);}
  void updateStick(float x){float dx=x-stickOrigin;stickKnob=clamp(dx,-25,25);stickDirection=dx<-7?-1:dx>7?1:0;}
  void roundControl(int index,String label,boolean active){RectF q=buttons[index];float rad=Math.min(q.width(),q.height())/2;
   p.setColor(0xff17232c);c.drawCircle(q.centerX(),q.centerY(),rad,p);p.setColor(active?0xffa47b42:0xff3d5966);c.drawCircle(q.centerX(),q.centerY(),rad-2,p);
   p.setColor(active?0xfff0c778:0xff86a1a7);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);c.drawCircle(q.centerX(),q.centerY(),rad-4,p);p.setStyle(Paint.Style.FILL);
   centered(label,q.centerX(),q.centerY()+4,index==3?13:12,0xfff5e6c5);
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
   float aimX=clamp(world.player.x-vw*.48f+cameraLook,0,Math.max(0,WIDTH-vw));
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
  void driftingLeaves(int from,int to){
   // Analytic particles: no growing arrays, no physics writes, and stable world coordinates.
   for(int i=0;i<110;i++){float phase=noise(3000+i*13),t=visualTime*(.13f+noise(5000+i)*.10f)+phase;float f=t-(float)Math.floor(t);
    float x=((noise(i*31+771)*WIDTH+visualTime*(14+noise(i+51)*14))%WIDTH+WIDTH)%WIDTH;
    x+=wave(visualTime*1.7f+i)*11;int col=world.col(x);if(col<from||col>=to||col<0||col>=N)continue;
    float y=world.floor(x)-100+f*97+wave(visualTime*2.1f+i*3)*6;if(world.at(col,world.row(y))!=0)continue;
    float alpha=Math.min(1,Math.min(f*9,(1-f)*9));int color=((int)(alpha*210)<<24)|(i%4==0?0xd4bb70:i%4==1?0x9ab963:0x688f4e);
    float width=2+Math.abs(wave(visualTime*4+i))*3;
    c.save();c.translate(x,y);c.rotate(visualTime*75+i*71);rect(-width*.5f,-1,width,2,color);rect(0,-2,1,1,color);c.restore();
   }
   for(int i=0;i<36;i++){float x=(noise(i+809)*WIDTH+visualTime*30)%WIDTH;if(x<from*T||x>to*T)continue;float y=world.floor(x)-35-noise(i+891)*65;float a=wave(visualTime*1.2f+i);if(a>.18f)rect(x,y,9+noise(i+981)*15,1,0x459ed0aa);}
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
    if(world.footing(i,j)){rect(x,y,T,T,0xff695440);for(int k=0;k<6;k++){int q=hash(h+k*37);float xx=x+1+(k%2)*12+((q>>>5)&1),yy=y+1+(k/2)*8;float w=8+(q&3),hh=5+((q>>>3)&1);int rock=(q&4)==0?0xff848377:0xff777b70;rect(xx+1,yy,w-2,hh,rock);rect(xx,yy+1,w,hh-2,rock);rect(xx+2,yy+1,w-4,1,0xffa09b87);if((q&3)!=0){rect(xx+1,yy+hh-1,4,2,0xff657549);rect(xx+3,yy+hh,2,1,0xff849457);}}if(surface){rect(x,y,T,2,0xff7f9256);rect(x+3,y-1,4,2,0xff8fa35c);}}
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
  void bastionStone(float x,float y,float w,float h,int seed,boolean dark){
   int mortar=dark?0xff354745:0xff3b4947;
   rect(x,y,w,h,mortar);
   for(int row=0;row<(int)Math.ceil(h/8);row++){
    float yy=y+row*8,hh=Math.min(7,h-row*8);
    for(int col=-1;col<(int)Math.ceil(w/13)+1;col++){
     float start=col*13+(row%2==0?0:6),left=Math.max(0,start),right=Math.min(w,start+12);
     if(right<=left||hh<1)continue;
     int n=hash(seed+row*53+col*97)&3;
     int base=dark?(n==0?0xff52605c:n==1?0xff485753:0xff4e5b56):(n==0?0xff929c90:n==1?0xff7a877e:n==2?0xff68776f:0xff838e83);
     rect(x+left,yy,right-left,hh,base);
     rect(x+left,yy,right-left,1,dark?0xff606f68:0xffb1b9a7);
     if(hh>5&&right-left>5)rect(x+right-2,yy+2,1,hh-3,dark?0xff3c4b48:0xff58655e);
     if(!dark&&n==2&&row>1&&col%3==0)rect(x+left+1,yy+hh-2,Math.min(4,right-left-1),2,0xff526a47);
    }
   }
  }
  void bastionBeam(float x,float y,float w,float h){
   rect(x,y,w,h,0xff3d3128);rect(x+1,y+1,w-2,h-2,0xff896342);
   rect(x+1,y+1,w-2,1,0xffc49a63);
   for(float xx=x+4;xx<x+w-2;xx+=10)rect(xx,y+h-2,2,1,0xff5a4433);
  }
  void bastionBanner(float x,float y,int team,int h){
   int co=teamColor(team);rect(x-7,y-2,14,3,0xff684932);
   polygon(0xff35413d,x-6,y,x+6,y,x+6,y+h-3,x,y+h,x-6,y+h-3);
   polygon(co,x-5,y+1,x+5,y+1,x+5,y+h-5,x,y+h-2,x-5,y+h-5);
   rect(x-4,y+2,1,h-7,0xffd5bd79);rect(x+3,y+2,1,h-7,0xffd5bd79);
   if(team!=0){rect(x-3,y+7,6,2,0xfff3dfad);rect(x-1,y+5,2,7,0xfff3dfad);}
  }
  void bastionCrate(float x,float y,int size){
   rect(x,y-size,size,size,0xff493a2c);rect(x+1,y-size+1,size-2,size-2,0xff88613b);
   rect(x+1,y-size+1,size-2,2,0xffc1965c);rect(x+2,y-size+2,2,size-4,0xffa47b49);
   rect(x+size-3,y-size+2,1,size-4,0xff5a402d);
   for(int i=2;i<size-2;i+=2)rect(x+i,y-size+i,2,2,0xffbc8b50);
  }
  void bastionRail(float x,float y,float w){
   bastionBeam(x,y-3,w,4);bastionBeam(x,y-15,w,3);
   for(float xx=x+1;xx<x+w-1;xx+=12){bastionBeam(xx,y-17,3,17);}
  }
  void bastionLadder(float x,float topY,float ground){
   bastionBeam(x-4,topY,2,ground-topY);bastionBeam(x+3,topY,2,ground-topY);
   for(float yy=topY+4;yy<ground;yy+=8){rect(x-4,yy,9,3,0xff4c382b);rect(x-3,yy,7,1,0xffc69b62);}
  }
  void bastionBrazier(float x,float y){
   rect(x-6,y-4,12,4,0xff333b39);rect(x-7,y-5,14,2,0xff8c9184);rect(x-2,y,4,3,0xff4d5852);
   for(int k=-1;k<=1;k++){float h=5+3*wave(visualTime*12+k*2+x);rect(x+k*3-1,y-5-h,3,h,0xffe78a32);rect(x+k*3,y-4-h,2,Math.max(1,h-2),0xffffd270);}
  }
  void bastionAwning(float x,float y,float w,int team){
   // Cloth canopy and narrow supports are background scenery on the usable roof.
   bastionBeam(x+2,y-21,3,21);bastionBeam(x+w-5,y-21,3,21);
   int co=teamColor(team);polygon(0xff38453e,x-2,y-22,x+3,y-27,x+w-3,y-27,x+w+2,y-22,x+w+2,y-19,x-2,y-19);
   rect(x,y-25,w,4,co);rect(x+1,y-25,w-2,1,0xffa2bbbd);rect(x,y-21,w,2,0xff444e4a);
  }
  void bastionGate(float gx,float y,float opened,int health){
   // Actual portcullis at x +/-43; no facade-facing doors.
   rect(gx-7,y-68,14,7,0xff3b4542);rect(gx-8,y-68,16,3,0xffa1aa9d);
   if(health<=0)return;
   float h=68*(1-opened);if(h<.5f)return;
   c.save();c.clipRect(gx-6,y-68,gx+6,y-68+h);
   for(int k=0;k<3;k++){float xx=gx-5+k*4;rect(xx,y-68,3,h,0xff46524f);rect(xx, y-68,1,h,0xffbac2b7);}
   for(float yy=y-63;yy<y-68+h;yy+=12){rect(gx-6,yy,12,3,0xff59655e);rect(gx-5,yy,10,1,0xff9ba69a);}
   c.restore();
  }
  boolean bastionFailed=false,firstFrame=true;
  void outpost(Post o){
   // Avoid drawing expensive off-screen structures. Menu uses the proven
   // renderer, and live matches keep the new design.
   if(o.x()<camX-140||o.x()>camX+W/zoom+140)return;
   if(page!=PLAY||bastionFailed){legacyOutpost(o);return;}
   int saved=c.save();
   try{drawBastion(o);}catch(RuntimeException e){android.util.Log.e("TinySiege","Bastion renderer failed",e);bastionFailed=true;}finally{c.restoreToCount(saved);}
   if(bastionFailed)legacyOutpost(o);
  }
  void legacyOutpost(Post o){float x=o.x(),y=world.postY(o),roof=world.roofY(o);int co=teamColor(o.team);
   if(o.ruins){
    for(int k=0;k<11;k++){int h=hash(o.col*117+k*61);float xx=x-46+k*9,hh=5+(h&7);rect(xx,y-hh,9,hh,0xff444d47);rect(xx+1,y-hh+1,7,hh-2,0xff68756e);rect(xx+1,y-hh+1,6,2,0xff929b8e);}
    for(int k=0;k<8;k++){float phase=(world.time*.38f+k/8f)%1f;float xx=x-12+k%3*12+(float)Math.sin(phase*5+k)*9+phase*12;float yy=y-9-phase*61;int alpha=(int)(105*(1-phase));int shade=(alpha<<24)|0x52605d;float size=5+phase*9;rect(xx-size/2,yy,size,size,shade);rect(xx-size/2+2,yy-3,size-3,3,shade);}
    centered(o.name+" • разрушен",x,y-48,11,0xffbbb8aa);return;
   }

   for(int k=0;k<o.stories()*3;k++)for(int seg=0;seg<5;seg++)if(o.masonry[k][seg]){
    float xx=world.segmentX(o,seg)-10,yy=world.masonryY(o,k)-9;
    if(o.level==2&&k>=3&&seg%2==1){rect(xx,yy,20,4,0xff737e79);rect(xx,yy,4,18,0xff69766e);continue;}
    rect(xx,yy,20,18,0xff434c49);rect(xx+1,yy+1,18,16,((k+seg)%3==0)?0xff737e79:0xff65716b);rect(xx+2,yy+2,16,2,0xff899588);rect(xx+9,yy+8,1,8,0xff4d5951);cracks(xx,yy,20,18,(100-o.masonryHp[k][seg]+19)/20);
   }
   for(int k=0;k<o.stories();k++){float h=y-68-54*k;for(int seg=0;seg<5;seg++)if(o.floors[k][seg]){float xx=world.segmentX(o,seg)-10;rect(xx,h,20,7,0xff424b47);rect(xx+1,h,18,4,0xffa0aa9e);cracks(xx,h,20,7,(100-o.floorHp[k][seg]+19)/20);
    if(k==o.stories()-1&&seg%2==0){rect(xx+2,h-10,14,10,0xff737e79);rect(xx+2,h-10,14,2,0xffa0aa9e);}
   }}
   if(!o.ruins){for(int side=0;side<2;side++){float gx=world.gateX(o,side);if(o.stories()>1&&o.masonry[3][side==0?0:4]){for(float yy=roof;yy<y-GATE_HEIGHT;yy+=14){float hh=Math.min(14,y-GATE_HEIGHT-yy);rect(gx-9,yy,18,hh,0xff65716b);rect(gx-8,yy+1,16,2,0xff899588);}}ironGate(gx,y,GATE_HEIGHT,o.gateAnim[side],o.gate,o.maxGate());}
    for(int side:new int[]{-1,1}){float lx=x+side*35;rect(lx-5,roof,2,y-roof,0xff68756e);rect(lx+3,roof,2,y-roof,0xffa0aa9e);for(float yy=roof+2;yy<y;yy+=10)rect(lx-5,yy,10,2,0xffa0aa9e);torch(x+side*30,y-39);}
    if(o.team!=0){rect(x-10,y-18,20,14,0xff344b3b);rect(x-2,y-16,4,10,0xffa0df9f);rect(x-5,y-13,10,4,0xffa0df9f);}
   }
   float label=o.ruins?y-35:roof-52;flag(x+23,label,o.team);rect(x-25,label-12,50,4,0xff27363b);rect(x-25,label-12,50*world.integrity(o),4,0xffd2a66a);
   if(o.capturing!=0){rect(x-30,label-20,60,5,0xff293438);rect(x-30,label-20,60*o.progress,5,teamColor(o.capturing));}
   centered(o.name+" • "+o.health+"/"+o.maxHealth()+" HP",x,label-25,11,0xffe5e1d0);centered("Ур. "+o.level,x,label-38,10,0xffcbd3ca);
  }
  void drawBastion(Post o){float x=o.x(),y=world.postY(o),roof=world.roofY(o);int co=teamColor(o.team);
   if(o.ruins){
    for(int k=0;k<11;k++){int h=hash(o.col*117+k*61);float xx=x-46+k*9,hh=5+(h&7);rect(xx,y-hh,9,hh,0xff444d47);rect(xx+1,y-hh+1,7,hh-2,0xff68756e);rect(xx+1,y-hh+1,6,2,0xff929b8e);}
    for(int k=0;k<8;k++){float phase=(world.time*.38f+k/8f)%1f;float xx=x-12+k%3*12+(float)Math.sin(phase*5+k)*9+phase*12;float yy=y-9-phase*61;int alpha=(int)(105*(1-phase));int shade=(alpha<<24)|0x52605d;float size=5+phase*9;rect(xx-size/2,yy,size,size,shade);rect(xx-size/2+2,yy-3,size-3,3,shade);}
    centered(o.name+" • разрушен",x,y-48,11,0xffbbb8aa);return;
   }
   int seed=o.col*131;
   // Recessed, shadowed interior. The centre remains an unobstructed passage
   // from either end, with a clearly visible walkable ground line.
   rect(x-49,y-68,98,68,0xff374743);
   bastionStone(x-34,y-64,68,63,seed+17,true);
   rect(x-30,y-51,60,49,0xff354641);
   rect(x-27,y-55,54,4,0xff354641);rect(x-23,y-59,46,4,0xff354641);
   rect(x-30,y-3,60,3,0xff59634f);
   // Stepped stone buttresses at the sides, not solid blocks across the lane.
   for(int side:new int[]{-1,1}){
    float gx=x+side*43,base=side<0?x-50:x+35;
    bastionStone(base,y-61,15,61,seed+side,false);
    float foot=side<0?x-54:x+35;
    bastionStone(foot,y-12,19,12,seed+side*5,false);
    bastionStone(base-1,y-66,17,7,seed+side*11,false);
    rect(gx-2,y-53,4,8,0xff34413d);
    bastionBanner(x+side*27,y-60,o.team,o.level==1?17:23);
    torch(x+side*22,y-31);
    bastionGate(gx,y,o.gateAnim[side],o.gate);
   }
   // Real deck segments remain aligned with the current physics engine.
   for(int k=0;k<o.stories();k++){
    float deck=y-68-54*k;
    for(int seg=0;seg<5;seg++)if(o.floors[k][seg]){
     float xx=world.segmentX(o,seg)-10;
     bastionStone(xx,deck,20,8,seed+seg*17+k*73,false);
     rect(xx,deck,20,2,0xffbec3af);
    }
   }
   if(o.level>=2){
    float lower=y-68;
    // Open second storey, with timber bracing and archer openings.
    for(int seg=0;seg<5;seg++)if(o.masonry[3][seg]){
     float xx=world.segmentX(o,seg)-10;
     if(seg==0||seg==4){bastionStone(xx,roof+8,20,lower-roof-8,seed+seg*37,false);}
     else{
      if(o.level==3){rect(xx+1,roof+9,18,lower-roof-10,0xff475752);bastionStone(xx+1,roof+9,18,12,seed+seg*9,true);rect(xx+3,roof+25,14,23,0xff719298);}
      bastionBeam(xx,roof+8,3,lower-roof-8);
      bastionBeam(xx+3,lower-11,17,3);
      polygon(0xff76563a,xx+3,roof+8,xx+13,roof+8,xx+3,roof+18);
     }
    }
    bastionRail(x-30,lower,60);
    bastionBanner(x,lower-16,o.team,16);
   }
   // Keep the top platform wide, not a decorative inaccessible third floor.
   bastionRail(x-48,roof,96);
   for(int side:new int[]{-1,1}){
    float end=x+side*41;
    bastionStone(end-9,roof-(o.level==3?12:8),18,o.level==3?12:8,seed+side*7,false);
    if(o.level==3){bastionStone(end-10,roof-16,7,5,seed+side*12,false);bastionStone(end+3,roof-16,7,5,seed+side*13,false);bastionBrazier(end,roof-16);}
    bastionLadder(x+side*39,roof,y);
   }
   if(o.level==2){bastionAwning(x-17,roof,34,o.team);}
   if(o.level==3){bastionAwning(x-34,roof,26,o.team);bastionAwning(x+8,roof,26,o.team);}
   bastionCrate(x-30,y,11);if(o.level>=2)bastionCrate(x+17,y,10);
   if(o.team!=0){rect(x-10,y-18,20,14,0xff263a30);rect(x-9,y-17,18,12,0xff3a5940);rect(x-2,y-16,4,10,0xffa0df9f);rect(x-5,y-13,10,4,0xffa0df9f);}
   float label=roof-52;flag(x-4,label,o.team);
   rect(x-35,label-11,70,5,0xff24383b);rect(x-34,label-10,68*world.integrity(o),3,0xffd2a66a);
   if(o.capturing!=0){rect(x-35,label-20,70,5,0xff293438);rect(x-35,label-20,70*o.progress,5,teamColor(o.capturing));}
   centered(o.name+" • "+o.health+"/"+o.maxHealth()+" HP",x,label-25,11,0xffe5e1d0);centered("Ур. "+o.level,x,label-38,10,0xffcbd3ca);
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
   rect(0,HEIGHT,WIDTH,500,0xff4f4035);
   int from=Math.max(0,(int)(camX/T)-2),to=Math.min(N,(int)((camX+W/zoom)/T)+3);
   for(int i=from;i<to;i++)if(i>10&&i<N-11){boolean near=false;for(Post o:world.posts)if(Math.abs(i*T+12-o.x())<65)near=true;if(!near&&!world.protectedGround(i)&&world.ground[i]==world.originalGround[i]){if(i%5==2||i%11==4)tree(i*T+9,world.floor(i*T+9),i%2);else if(i%4==1)bush(i*T+12,world.floor(i*T+12));}}
   castleBackdrop(1);castleBackdrop(-1);
   for(int i=from;i<to;i++)for(int j=world.originalGround[i];j<R;j++)if(world.at(i,j)==0){float x=i*T,y=j*T;rect(x,y,T,T,0xff45362c);int h=hash(i*157+j*89);for(int n=0;n<5;n++){int q=hash(h+n*29);rect(x+((q>>>4)&19),y+((q>>>10)&19),2+(q&3),2,0xff624a36);}if(world.at(i,j-1)!=0)rect(x,y,T,4,0xff352b24);if(world.at(i-1,j)!=0)rect(x,y,3,T,0xff55402d);}
   for(int i=from;i<to;i++)for(int j=Math.max(0,(int)(camY/T)-1);j<Math.min(R,(int)((camY+(bottom-top)/zoom)/T)+2);j++)if(world.tile[i][j]!=0)tile(i,j,world.tile[i][j]);
   for(int i=from;i<to;i++)grass(i);driftingLeaves(from,to);core(1);core(-1);for(Post o:world.posts)outpost(o);knightArt.corpses(c,world.time);for(Unit u:world.units)if(u.x>=camX-40&&u.x<=camX+W/zoom+40)unit(u);
   for(Debris d:world.debris){c.save();c.translate(d.x,d.y);c.rotate(d.angle);rect(-10,-10,20,20,d.type==WOOD?0xffa46b3c:0xff929ba2);rect(-9,-9,18,3,0xffd2c2ac);c.restore();}
   for(Rubble d:world.rubble){c.save();c.translate(d.x,d.y);c.rotate(d.angle);int co=d.type==WOOD?0xffa77743:d.type==STONE?0xff969e97:0xff96704b;rect(-d.size*.5f,-d.size*.5f,d.size,d.type==WOOD?Math.max(2,d.size*.55f):d.size,0xff55412f);rect(-d.size*.5f,-d.size*.5f,Math.max(1,d.size-1),Math.max(1,d.size*.55f),co);c.restore();}
   for(Fire f:world.fires){float x=f.post==null?f.i*T+12:f.post.x()+(f.panel%2==0?-43:43),y=f.post==null?f.j*T+12:world.panelY(f.post,f.panel/2)-12;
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
  void hud(){rect(0,0,W,top,0xff203342);rect(0,top-2,W,2,0xff7b9a96);
   text("TINY SIEGE",8,19,14,0xfff1e3c5);text("Казна "+(int)world.gold,portrait?111:140,19,13,0xffffd382);button(7,"Пауза",false);button(8,audio.muted?"Звук -":"Звук +",!audio.muted);button(9,controlMode==0?"Упр. A":"Упр. B",false);
   float bw=(W-25)/2f;text("Синие "+Math.max(0,world.blue)+" • ур."+world.blueLevel,8,36,11,0xffa6d7fa);text("Красные "+Math.max(0,world.red)+" • ур."+world.redLevel,W/2f+4,36,11,0xffffb3a5);rect(8,40,bw,6,0xff14242e);rect(8,40,bw*Math.max(0,world.blue)/world.maxCore(1),6,0xff4a9fdb);rect(W/2f+4,40,bw,6,0xff14242e);rect(W/2f+4,40,bw*Math.max(0,world.red)/world.maxCore(-1),6,0xffd96956);
   rect(0,bottom,W,H-bottom,0xff20303c);
   int owned=0,enemy=0,neutral=0;for(Post o:world.posts)if(!o.ruins){if(o.team==1)owned++;else if(o.team==-1)enemy++;else neutral++;}
   String status=  "Форты "+owned+":"+neutral+":"+enemy+" • "+world.count(1)+":"+world.count(-1);text(status,8,bottom+16,11,0xffe0e6db);
   String personal="HP "+world.player.hp+"/"+world.player.maxHp()+"  •  Личное золото "+world.player.coins+"  •  Ур. "+world.player.level;
   rect(0,top,W,20,0xb020303c);text(personal,8,top+14,11,0xfff3d9a1);
   if(portrait&&world.noticeTime>0)text(world.notice.length()>48?world.notice.substring(0,48):world.notice,8,top+34,12,0xffffd987);
   else if(!portrait&&world.noticeTime>0)text(world.notice,Math.max(W*.40f,180),top+34,11,0xffffd987);
   if(controlMode==0){roundControl(0,"◀",down(1));roundControl(1,"▶",down(2));}else{float sx=stickId<0?stickX:stickOrigin;p.setColor(0xff17252f);c.drawCircle(sx,stickY,32,p);p.setColor(0xff54707b);c.drawCircle(sx,stickY,29,p);p.setColor(0xff91a8ad);c.drawCircle(sx+stickKnob,stickY,16,p);centered("◀ ▶",sx,stickY+4,11,0xfff3e5cc);}
   roundControl(2,"↑",down(3));roundControl(3,world.player.stun>0?"Стан":world.player.charging?(world.player.charge>=CHARGE_TIME?(world.player.archer?"Залп":"Рывок"):"Заряд"):world.player.attack>0?String.format(java.util.Locale.US,"%.1f с",world.player.attack):(world.player.archer?"Лук":"Меч"),world.player.charging);roundControl(4,world.player.archer?(world.highArc?"Дуга ↑":"Дуга ↓"):world.player.guard>0?"Блок":"Щит",down(5));if(world.canChangeClass())button(10,world.player.archer?"Класс: рыцарь":"Класс: лучник",false);
   if(world.player.charging){RectF q=buttons[3];rect(q.left+3,q.bottom-7,(q.width()-6)*world.player.charge/CHARGE_TIME,4,0xffffd36b);}
   RectF sword=buttons[3];if(world.player.attack>0||world.player.stun>0){float fraction=world.player.stun>0?world.player.stun/PARRY_STUN:world.player.attack/SWORD_CD;rect(sword.left+3,sword.bottom-7,(sword.width()-6)*Math.min(1,fraction),3,world.player.stun>0?0xffda7764:0xffd3ad62);}
   if(world.player.stun>0)centered("ОГЛУШЁН",W/2f,top+48,13,0xffffc16f);else if(world.player.riposte>0)centered("КОНТРАТАКА!",W/2f,top+48,13,0xffffd96c);button(5,"Форт ↑",false);button(6,"Боец ↑",false);button(11,"Бомба "+world.player.bombs,false);if(world.shopNear(world.player)&&world.player.bombs<BOMB_MAX)button(12,"Купить 20",false);
   if(world.player.hp<=0&&world.outcome==0){float cy=(top+bottom)/2;rect(W/2f-105,cy-25,210,50,0xdd22333d);centered("Возрождение "+Math.max(0,(int)Math.ceil(world.playerRespawn))+" с",W/2f,cy+5,16,0xfff3d7a0);}
   if(world.outcome!=0){float yy=(bottom+top)/2-60;rect(0,top,W,bottom-top,0x8a13202c);rect(W/2f-145,yy,290,120,0xff253b49);centered(world.outcome==1?"ПОБЕДА!":"КРЕПОСТЬ ПАЛА",W/2f,yy+36,22,0xffffd480);centered("Побеждено врагов: "+world.kills,W/2f,yy+62,14,0xffe4eadf);centered("Коснись экрана для выхода в меню",W/2f,yy+93,12,0xffe4eadf);}
  }
  protected void onDraw(Canvas out){if(bitmap==null||c==null||paused)return;long now=System.nanoTime();float dt=last==0?0:Math.min(.10f,(now-last)/1e9f);last=now;acc+=dt;visualTime+=dt;
   if(page==PLAY){world.playerAttack=false;world.playerGuard=down(5);
   while(acc>=1f/60){world.step(1f/60,movement(),down(3));knightArt.update(world);acc-=1f/60;}
   for(int i=0;i<world.sounds.length;i++)if(world.sounds[i]!=0){audio.play(i);world.sounds[i]=0;}
   audio.battleVoices(world);
   camera(Math.min(1,dt*9));shakeX=screenShake?(float)Math.sin(now*.000000073)*world.shake:0;scene();hud();}else{acc=0;shakeX=0;menu();}
   scale=Math.min(getWidth()/(float)W,getHeight()/(float)H);ox=(getWidth()-W*scale)/2;oy=(getHeight()-H*scale)/2;out.drawColor(0xff13202a);p.setFilterBitmap(false);out.drawBitmap(bitmap,null,new RectF(ox,oy,ox+W*scale,oy+H*scale),p);postInvalidateOnAnimation();
  }
  public boolean onTouchEvent(MotionEvent e){int action=e.getActionMasked(),idx=e.getActionIndex(),id=e.getPointerId(idx);
   if(page!=PLAY){if(action==MotionEvent.ACTION_DOWN){float x=(e.getX(idx)-ox)/scale,y=(e.getY(idx)-oy)/scale;for(int k=0;k<menuBounds.size();k++)if(menuBounds.get(k).contains(x,y)){menuActions.get(k).run();break;}}return true;}
   if(action==MotionEvent.ACTION_CANCEL){clearControls();return true;}
   if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP){int key=held.get(id);held.delete(id);if(id==aimId){dragAim((e.getX(idx)-ox)/scale,(e.getY(idx)-oy)/scale);aimId=-1;fieldAim=false;world.releasePlayerCharge();}else if(key==4)world.releasePlayerCharge();if(id==stickId){stickId=-1;stickDirection=0;stickKnob=0;}return true;}
   if(action==MotionEvent.ACTION_MOVE){for(int i=0;i<e.getPointerCount();i++){int pid=e.getPointerId(i);float x=(e.getX(i)-ox)/scale;if(pid==aimId)dragAim(x,(e.getY(i)-oy)/scale);else if(pid==stickId)updateStick(x);else if(controlMode==0&&(held.get(pid)==1||held.get(pid)==2))held.put(pid,x<69?1:2);}return true;}
   if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){float a=(e.getX(idx)-ox)/scale,b=(e.getY(idx)-oy)/scale;if(world.outcome!=0){hasMatch=false;switchPage(HOME);return true;}
    if(controlMode==1&&a>=4&&a<=145&&b>=bottom+21&&b<=H&&stickId==-1){stickId=id;stickOrigin=clamp(a,34,112);updateStick(a);return true;}
    for(int i=0;i<buttons.length;i++)if(buttons[i].contains(a,b)){
     if(i==11){if(!world.throwBomb(world.player))world.message("Нет бомбы или перезарядка");return true;}
     if(i==12){if(world.shopNear(world.player)&&world.player.bombs<BOMB_MAX){if(!world.buyBomb(world.player))world.message("Нужно 20 золота");return true;}continue;}
     if(i==10){if(world.canChangeClass()){clearControls();world.changeClass();return true;}continue;}
     if(i<2&&controlMode==1)return true;
     if(i<5){if(i==4&&world.player.archer){world.highArc=!world.highArc;world.refreshAim();return true;}if(i==3&&!down(4)&&aimId<0){world.beginPlayerCharge();if(world.player.archer){aimId=id;fieldAim=false;aimStartX=a;aimStartY=b;}}held.put(id,i+1);}
     else if(i==5)world.improveNearby();else if(i==6)world.improveUnit(world.player,true);else if(i==7)switchPage(PAUSE);else if(i==8)audio.toggle();else{clearControls();controlMode=1-controlMode;((Activity)getContext()).getPreferences(0).edit().putInt("controls10",controlMode).apply();}return true;
    }
    if(world.player.archer&&b>=top+20&&b<bottom&&aimId<0&&!down(4)){aimId=id;fieldAim=true;aimAtScene(a,b);world.beginPlayerCharge();}
    return true;
   }return true;
  }
 }
}
