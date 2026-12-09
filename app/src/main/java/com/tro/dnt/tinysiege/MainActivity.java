package com.tro.dnt.tinysiege;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.util.SparseIntArray;
import java.util.*;
public class MainActivity extends Activity {
 Game game;
 public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(128);getWindow().getDecorView().setSystemUiVisibility(5894);game=new Game(this);setContentView(game);}
 protected void onResume(){super.onResume();if(game!=null)game.resumeGame();}
 protected void onPause(){if(game!=null)game.pauseGame();super.onPause();}
 protected void onDestroy(){if(game!=null)game.audio.release();super.onDestroy();}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)getWindow().getDecorView().setSystemUiVisibility(5894);}
 static class Game extends View {
 static final int T=12,N=100,R=21,G=252;
 int W=640,H=360,shift=0; boolean portrait=false,paused=false; Bitmap bitmap; Canvas c;
 final SiegeAudio audio; float soundClock; int kills,wave; final RectF[] buttons=new RectF[9];final Paint p=new Paint();final Random random=new Random(22);
 final int[][] tiles=new int[N][R],hp=new int[N][R];
 final ArrayList<Soldier> soldiers=new ArrayList<>();final ArrayList<Particle> particles=new ArrayList<>();
 final SparseIntArray held=new SparseIntArray();
 float x,y,vy,cam,gold,elapsed,aClock,eClock,scale=1,ox,oy,noticeTime;int blue,red,mode=1,end,face=1;boolean grounded;long last;String notice="";
 static class Soldier{float x,cd;int team,hp=45;Soldier(float x,int t){this.x=x;team=t;}}
 static class Particle{float x,y,vx,vy,life=1.4f;int color;Particle(float x,float y,float vx,float vy,int color){this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.color=color;}}
 Game(Activity a){super(a);audio=new SiegeAudio(a);for(int i=0;i<buttons.length;i++)buttons[i]=new RectF();reset();}
 void resumeGame(){paused=false;last=0;audio.resume();invalidate();}
 void pauseGame(){paused=true;held.clear();audio.pause();}
 protected void onSizeChanged(int w,int h,int ow,int oh){if(w<=0||h<=0)return;portrait=h>w;if(portrait){W=360;H=Math.round(360f*h/w);}else{H=360;W=Math.round(360f*w/h);}shift=portrait?Math.round(H*.64f)-G:0;if(bitmap!=null)bitmap.recycle();bitmap=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);c=new Canvas(bitmap);held.clear();layoutButtons();}
 void layoutButtons(){float gap=5,pad=8;int n=portrait?4:7;float bw=(W-pad*2-gap*(n-1))/n;float y=H-(portrait?100:51);for(int i=0;i<7;i++){int col=portrait?(i<3?i:i-3):i;float yy=y+(portrait&&i>=3?47:0);buttons[i].set(pad+col*(bw+gap),yy,pad+col*(bw+gap)+bw,yy+42);}if(portrait)buttons[2].right=W-pad;buttons[7].set(W-46,5,W-5,30);buttons[8].set(W-95,5,W-50,30);}
 void reset(){for(int i=0;i<N;i++){Arrays.fill(tiles[i],0);Arrays.fill(hp[i],0);}soldiers.clear();particles.clear();held.clear();x=170;y=G;vy=cam=elapsed=0;gold=100;blue=red=200;end=0;aClock=2;eClock=4;mode=1;noticeTime=4;notice="Защити синий кристалл!";kills=0;wave=0;soundClock=0;grounded=false;
 for(int j=17;j<R;j++){put(5,j,2);put(12,j,2);put(87,j,3);put(94,j,3);}for(int i=5;i<=12;i++)put(i,17,2);for(int i=87;i<=94;i++)put(i,17,3);for(int i:new int[]{5,7,10,12})put(i,16,2);for(int i:new int[]{87,89,92,94})put(i,16,3);}
 boolean valid(int a,int b){return a>=0&&a<N&&b>=0&&b<R;}
 void put(int a,int b,int type){tiles[a][b]=type;hp[a][b]=type==1?35:65;}
 int color(int t){return t==1?0xffa66b43:t==2?0xff8494a4:0xffad7770;}
 boolean solid(float a,float b){int i=(int)Math.floor(a/T),j=(int)Math.floor(b/T);return a<0||a>=N*T||b>=G||(valid(i,j)&&tiles[i][j]!=0);}
 boolean blocked(float a,float b){return solid(a-4,b-1)||solid(a+4,b-1)||solid(a-4,b-14)||solid(a+4,b-14);}
 boolean down(int n){return held.indexOfValue(n)>=0;}
 void say(String s){notice=s;noticeTime=2;}
 void fx(int n){if(n==2||n==3){if(soundClock>0&&n==2)return;soundClock=.10f;}audio.play(n);}
 void burst(float a,float b,int col){for(int i=0;i<6&&particles.size()<400;i++)particles.add(new Particle(a+random.nextInt(6),b,(random.nextFloat()-.5f)*110,-random.nextFloat()*120,col));}
 void damage(int a,int b,int d){if(!valid(a,b)||tiles[a][b]==0)return;hp[a][b]-=d;fx(2);if(hp[a][b]<=0){fx(3);burst(a*T,b*T,color(tiles[a][b]));tiles[a][b]=0;collapse();}}
 void collapse(){boolean[][] s=new boolean[N][R];ArrayDeque<Integer> q=new ArrayDeque<>();for(int i=0;i<N;i++)if(tiles[i][R-1]!=0){s[i][R-1]=true;q.add(i*R+R-1);}int[] dx={1,-1,0,0},dy={0,0,1,-1};while(!q.isEmpty()){int n=q.remove(),a=n/R,b=n%R;for(int k=0;k<4;k++){int i=a+dx[k],j=b+dy[k];if(valid(i,j)&&tiles[i][j]!=0&&!s[i][j]){s[i][j]=true;q.add(i*R+j);}}}for(int i=0;i<N;i++)for(int j=0;j<R;j++)if(tiles[i][j]!=0&&!s[i][j]){burst(i*T,j*T,color(tiles[i][j]));tiles[i][j]=0;}}
 void edit(float a,float b){int i=(int)Math.floor((a+cam)/T),j=(int)Math.floor(b/T);if(!valid(i,j))return;if(Math.abs(i*T+6-x)>145||Math.abs(j*T+6-y)>125){say("Подойди ближе");return;}if(mode==0){if(tiles[i][j]!=0)damage(i,j,25);else if(i>=87&&i<=94&&j>=18)red-=12;return;}if(tiles[i][j]!=0)return;int cost=mode==1?5:10;if(gold<cost){say("Мало золота");return;}if(i*T<x+6&&(i+1)*T>x-6&&j*T<y&&(j+1)*T>y-16)return;boolean support=j==R-1||(valid(i,j+1)&&tiles[i][j+1]!=0)||(valid(i,j-1)&&tiles[i][j-1]!=0)||(valid(i-1,j)&&tiles[i-1][j]!=0)||(valid(i+1,j)&&tiles[i+1][j]!=0);if(!support){say("Нужна опора");return;}put(i,j,mode);gold-=cost;fx(0);burst(i*T+3,j*T+3,color(mode));}
 void spawn(int team){if(soldiers.size()<75)soldiers.add(new Soldier(team==1?158:1036,team));}
 void tick(float dt){if(end!=0||paused)return;elapsed+=dt;soundClock-=dt;gold=Math.min(999,gold+dt*5);noticeTime-=dt;int dir=(down(2)?1:0)-(down(1)?1:0);if(dir!=0){face=dir;float nx=x+dir*108*dt;if(!blocked(nx,y))x=nx;}if(down(3)&&grounded){vy=-265;fx(1);}vy=Math.min(340,vy+550*dt);float d=vy*dt;int n=Math.max(1,(int)Math.ceil(Math.abs(d)));grounded=false;for(int i=0;i<n;i++){float ny=y+d/n;if(blocked(x,ny)){if(vy>0)grounded=true;vy=0;break;}y=ny;}cam=Math.max(0,Math.min(N*T-W,x-W/2f));aClock-=dt;eClock-=dt;if(aClock<=0){spawn(1);aClock=8;}if(eClock<=0){wave++;spawn(-1);if(wave>=5)spawn(-1);if(wave>=12)spawn(-1);eClock=Math.max(4,10-elapsed/50);if(wave%5==0){say("Вражеское подкрепление!");fx(4);}}
 for(Soldier u:soldiers){if(u.hp<=0)continue;u.cd-=dt;Soldier target=null;float nearest=20;for(Soldier v:soldiers)if(v.team!=u.team&&v.hp>0&&Math.abs(v.x-u.x)<nearest){target=v;nearest=Math.abs(v.x-u.x);}if(target!=null){if(u.cd<=0){target.hp-=10;u.cd=.65f;if(Math.abs(u.x-x)<W*.55f)fx(2);}continue;}
 int i=(int)Math.floor((u.x+u.team*8)/T);int j=R-1;boolean wall=valid(i,j)&&tiles[i][j]!=0&&(u.team==1?tiles[i][j]==3:tiles[i][j]!=3);
 if(wall){if(u.cd<=0){damage(i,j,12);u.cd=.65f;}continue;}
 if(u.team==1&&u.x>=1090||u.team==-1&&u.x<=105){if(u.cd<=0){if(u.team==1)red-=9;else blue-=9;u.cd=.65f;fx(3);}}else u.x+=u.team*32*dt;}
 for(int i=soldiers.size()-1;i>=0;i--)if(soldiers.get(i).hp<=0){Soldier u=soldiers.remove(i);if(u.team==-1){gold+=8;kills++;}burst(u.x,G-8,u.team==1?0xff55a8da:0xffcf574e);}
 for(int i=particles.size()-1;i>=0;i--){Particle a=particles.get(i);a.life-=dt;a.vy+=300*dt;a.x+=a.vx*dt;a.y+=a.vy*dt;if(a.y>G-2){a.y=G-2;a.vy*=-.25f;a.vx*=.7f;}if(a.life<=0)particles.remove(i);}if(blue<=0||red<=0){end=blue<=0?-1:1;held.clear();fx(end==1?5:6);}}
 void rect(float a,float b,float w,float h,int col){p.setColor(col);c.drawRect((int)a,(int)b,(int)(a+w),(int)(b+h),p);}
 void label(String s,float a,float b,int size,int col){p.setColor(col);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setAntiAlias(true);c.drawText(s,a,b,p);p.setAntiAlias(false);}
 void uiButton(int i,String s,boolean active){RectF b=buttons[i];rect(b.left,b.top,b.width(),b.height(),0xff111c28);rect(b.left+1,b.top+1,b.width()-2,b.height()-4,active?0xffa97b3c:0xff344c60);rect(b.left+2,b.top+2,b.width()-4,2,active?0xffffd58a:0xff7894a0);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));int fs=i>=7?11:14;p.setTextSize(fs);while(p.measureText(s)>b.width()-8&&fs>9){p.setTextSize(--fs);}label(s,b.centerX()-p.measureText(s)/2,b.centerY()+fs*.34f,fs,0xfff9eaca);}
 void person(float a,float b,int team,boolean engineer){int col=engineer?0xffe5b55e:team==1?0xff4b9bd2:0xffd85c57;rect(a-5,b-15,10,5,0xff536071);rect(a-3,b-10,6,4,0xffe6b88c);rect(a-5,b-6,10,5,col);int step=(int)(elapsed*10)%2;boolean moving=!engineer||down(1)||down(2);rect(a-4,b-1-(moving?step*2:0),3,3,0xff293241);rect(a+1,b-1-(moving?(1-step)*2:0),3,3,0xff293241);rect(a-5,b-15,10,1,0xffadbbc1);rect(a+(team>=0?5:-8),b-9,3,8,engineer?0xffaa7849:0xffd5d9d7);}
 void flag(float a,int team){rect(a,170,2,30,0xff635244);rect(a+2,170,20,12,team==1?0xff4b9bd2:0xffd85c57);}
 void drawGame(){c.drawColor(0xff8fbac8);c.save();c.translate(0,shift);
 for(int k=-Math.max(0,shift);k<155;k+=5){float f=Math.max(0,Math.min(1,(k+shift)/(155f+shift)));rect(0,k,W,5,Color.rgb((int)(105+55*f),(int)(157+42*f),(int)(184+25*f)));}
 rect(W*.76f,40,27,27,0xfff6d797);rect(W*.76f+4,36,19,35,0xfff6d797);
 for(int i=0;i<8;i++){float a=(i*157-cam*.12f+elapsed*2)%(W+160)-80;float b=28+(i%3)*21;rect(a,b,51,7,0xffd4e2df);rect(a+10,b-5,26,7,0xffd4e2df);}
 rect(0,155,W,97,0xff7c9b9b);
 for(int i=0;i<19;i++){float a=i*100-cam*.28f;rect(a,143+(i%3)*10,85,110,0xff78958f);rect(a+12,130+(i%3)*10,57,120,0xff78958f);}
 for(int i=0;i<25;i++){float a=i*75-cam*.65f;rect(a+15,204,7,48,0xff586f62);rect(a,190,37,35,0xff648778);rect(a+8,181,22,18,0xff648778);}
 rect(0,G,W,H-shift-G,0xff655040);rect(0,G,W,6,0xff759052);for(int i=0;i<100;i++){float a=i*17-cam;rect(a,G+15+(i*7)%30,5,3,0xff80634a);}
 for(int i=Math.max(0,(int)(cam/T));i<Math.min(N,(int)((cam+W)/T)+2);i++)for(int j=0;j<R;j++){int t=tiles[i][j];if(t==0)continue;float a=i*T-cam,b=j*T;rect(a,b,T,T,0xff454754);rect(a+1,b+1,T-2,T-2,color(t));rect(a+1,b+1,T-2,2,t==1?0xffca9059:0xffb5bfc1);if(t==1){rect(a+4,b+3,1,8,0xff805234);rect(a+8,b+5,1,5,0xff805234);}else{rect(a+2,b+6,8,1,0xff626c79);rect(a+6,b+2,1,4,0xff626c79);}if(hp[i][j]<25)rect(a+5,b+4,2,6,0xff453b38);}
 flag(108-cam,1);flag(1092-cam,-1);crystal(107-cam,1);crystal(1092-cam,-1);
 for(Soldier u:soldiers){person(u.x-cam,G-1,u.team,false);rect(u.x-cam-5,G-20,10*u.hp/45f,2,0xffa5db82);}
 for(Particle a:particles)rect(a.x-cam,a.y,4,4,a.color);
 person(x-cam,y-1,face,true);
 c.restore();drawHud();
 }
 void crystal(float a,int team){int col=team==1?0xff61c3ff:0xffff7375;rect(a-10,G-4,20,4,0xff444957);int z=(int)(Math.sin(elapsed*3)*2);rect(a-5,G-19+z,10,14,col);rect(a-3,G-23+z,6,22,col);rect(a-2,G-19+z,2,8,0xfff3f6e6);}
 void drawHud(){rect(0,0,W,56,0xff233645);rect(0,54,W,2,0xff6c8b90);label("TINY SIEGE",9,20,15,0xfff5e8ca);label("Золото "+(int)gold,portrait?113:136,20,14,0xffffd77a);uiButton(8,audio.muted?"Звук -":"Звук +",!audio.muted);uiButton(7,"Заново",false);
 float b=(W-28)/2f;label("Синие "+Math.max(0,blue),9,38,11,0xffb6dcff);label("Красные "+Math.max(0,red),W/2f+5,38,11,0xffffc6bf);rect(9,43,b,6,0xff152431);rect(9,43,b*Math.max(0,blue)/200f,6,0xff4b9bd2);rect(W/2f+5,43,b,6,0xff152431);rect(W/2f+5,43,b*Math.max(0,red)/200f,6,0xffdf665b);
 float ground=G+shift;float panel=portrait?ground+22:ground+17;rect(0,panel,W,H-panel,0xff202f3c);float mapX=10,mapY=panel+8,mapW=W-20;rect(mapX,mapY,mapW,8,0xff101c26);rect(mapX+mapW*5/100f,mapY,8,8,0xff4b9bd2);rect(mapX+mapW*91/100f,mapY,8,8,0xffd85c57);for(Soldier u:soldiers)rect(mapX+mapW*u.x/(N*T),mapY+2,2,4,u.team==1?0xff82c7ff:0xffff897c);rect(mapX+mapW*x/(N*T),mapY,3,8,0xffffd77a);
 label("Волна "+wave+"   •   Врагов побеждено: "+kills,10,mapY+25,12,0xffd2e1dd);
 if(portrait){label("Следующая атака: "+(int)Math.ceil(eClock)+" с",10,mapY+44,12,0xffd2e1dd);label(noticeTime>0?notice:"Строй укрепления и атакуй!",10,mapY+66,13,0xffffdca0);}else if(noticeTime>0){label(notice,Math.max(270,W*.50f),mapY+25,12,0xffffdca0);}
 uiButton(0,"◀",down(1));uiButton(1,"▶",down(2));uiButton(2,"Прыжок",down(3));uiButton(3,"Дерево 5",mode==1);uiButton(4,"Камень 10",mode==2);uiButton(5,"Ломать",mode==0);uiButton(6,"Солдат 25",false);
 if(end!=0){float a=(W-300)/2f,yy=Math.max(80,(ground-120)/2);rect(a,yy,300,120,0xff243749);label(end==1?"ПОБЕДА!":"КРЕПОСТЬ ПАЛА",a+28,yy+37,24,0xffffd77a);label("Побеждено врагов: "+kills,a+28,yy+64,14,0xffe0ebdf);label("Нажми, чтобы начать заново",a+28,yy+90,15,0xfff5e8ca);}
 }
 protected void onDraw(Canvas out){if(bitmap==null||paused)return;long now=System.nanoTime();float dt=last==0?0:Math.min(.04f,(now-last)/1e9f);last=now;tick(dt);drawGame();scale=Math.min(getWidth()/(float)W,getHeight()/(float)H);if(scale<=0)return;ox=(getWidth()-W*scale)/2;oy=(getHeight()-H*scale)/2;out.drawColor(0xff141e28);p.setFilterBitmap(false);out.drawBitmap(bitmap,null,new RectF(ox,oy,ox+W*scale,oy+H*scale),p);postInvalidateOnAnimation();}
 public boolean onTouchEvent(MotionEvent e){int action=e.getActionMasked(),idx=e.getActionIndex(),id=e.getPointerId(idx);if(action==MotionEvent.ACTION_CANCEL){held.clear();return true;}if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP){held.delete(id);return true;}if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){float a=(e.getX(idx)-ox)/scale,b=(e.getY(idx)-oy)/scale;if(end!=0){reset();return true;}for(int i=0;i<buttons.length;i++){if(!buttons[i].contains(a,b))continue;if(i<3)held.put(id,i+1);else if(i==3||i==4||i==5){mode=i==5?0:i-2;fx(0);}else if(i==6){if(gold>=25){gold-=25;spawn(1);fx(4);}else say("Мало золота");}else if(i==7)reset();else audio.toggle();return true;}if(b>=56&&b<G+shift)edit(a,b-shift);return true;}return true;}
 }
}
