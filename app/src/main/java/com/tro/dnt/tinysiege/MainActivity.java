package com.tro.dnt.tinysiege;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.util.SparseIntArray;
import java.util.*;
public class MainActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(128);getWindow().getDecorView().setSystemUiVisibility(5894);setContentView(new Game(this));}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)getWindow().getDecorView().setSystemUiVisibility(5894);}
 static class Game extends View {
 static final int W=640,H=360,T=12,N=100,R=21,G=252;
 final Bitmap bitmap=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);
 final Canvas c=new Canvas(bitmap);final Paint p=new Paint();final Random random=new Random(22);
 final int[][] tiles=new int[N][R],hp=new int[N][R];
 final ArrayList<Soldier> soldiers=new ArrayList<>();final ArrayList<Particle> particles=new ArrayList<>();
 final SparseIntArray held=new SparseIntArray();
 float x,y,vy,cam,gold,elapsed,aClock,eClock,scale=1,ox,oy,noticeTime;int blue,red,mode=1,end,face=1;boolean grounded;long last;String notice="";
 static class Soldier{float x,cd;int team,hp=45;Soldier(float x,int t){this.x=x;team=t;}}
 static class Particle{float x,y,vx,vy,life=1.4f;int color;Particle(float x,float y,float vx,float vy,int color){this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.color=color;}}
 Game(Activity a){super(a);reset();}
 void reset(){for(int i=0;i<N;i++){Arrays.fill(tiles[i],0);Arrays.fill(hp[i],0);}soldiers.clear();particles.clear();held.clear();x=170;y=G;vy=cam=elapsed=0;gold=100;blue=red=200;end=0;aClock=2;eClock=4;mode=1;noticeTime=0;
 for(int j=17;j<R;j++){put(5,j,2);put(12,j,2);put(87,j,3);put(94,j,3);}for(int i=5;i<=12;i++)put(i,17,2);for(int i=87;i<=94;i++)put(i,17,3);}
 boolean valid(int a,int b){return a>=0&&a<N&&b>=0&&b<R;}
 void put(int a,int b,int type){tiles[a][b]=type;hp[a][b]=type==1?35:65;}
 int color(int t){return t==1?0xffa66b43:t==2?0xff8494a4:0xffad7770;}
 boolean solid(float a,float b){int i=(int)Math.floor(a/T),j=(int)Math.floor(b/T);return a<0||a>=N*T||b>=G||(valid(i,j)&&tiles[i][j]!=0);}
 boolean blocked(float a,float b){return solid(a-4,b-1)||solid(a+4,b-1)||solid(a-4,b-14)||solid(a+4,b-14);}
 boolean down(int n){return held.indexOfValue(n)>=0;}
 void say(String s){notice=s;noticeTime=2;}
 void burst(float a,float b,int col){for(int i=0;i<6&&particles.size()<400;i++)particles.add(new Particle(a+random.nextInt(6),b,(random.nextFloat()-.5f)*110,-random.nextFloat()*120,col));}
 void damage(int a,int b,int d){if(!valid(a,b)||tiles[a][b]==0)return;hp[a][b]-=d;if(hp[a][b]<=0){burst(a*T,b*T,color(tiles[a][b]));tiles[a][b]=0;collapse();}}
 void collapse(){boolean[][] s=new boolean[N][R];ArrayDeque<Integer> q=new ArrayDeque<>();for(int i=0;i<N;i++)if(tiles[i][R-1]!=0){s[i][R-1]=true;q.add(i*R+R-1);}int[] dx={1,-1,0,0},dy={0,0,1,-1};while(!q.isEmpty()){int n=q.remove(),a=n/R,b=n%R;for(int k=0;k<4;k++){int i=a+dx[k],j=b+dy[k];if(valid(i,j)&&tiles[i][j]!=0&&!s[i][j]){s[i][j]=true;q.add(i*R+j);}}}for(int i=0;i<N;i++)for(int j=0;j<R;j++)if(tiles[i][j]!=0&&!s[i][j]){burst(i*T,j*T,color(tiles[i][j]));tiles[i][j]=0;}}
 void edit(float a,float b){int i=(int)Math.floor((a+cam)/T),j=(int)Math.floor(b/T);if(!valid(i,j))return;if(Math.abs(i*T+6-x)>145||Math.abs(j*T+6-y)>125){say("Подойди ближе");return;}if(mode==0){if(tiles[i][j]!=0)damage(i,j,25);else if(i>=87&&i<=94&&j>=18)red-=12;return;}if(tiles[i][j]!=0)return;int cost=mode==1?5:10;if(gold<cost){say("Мало золота");return;}if(i*T<x+6&&(i+1)*T>x-6&&j*T<y&&(j+1)*T>y-16)return;boolean support=j==R-1||(valid(i,j+1)&&tiles[i][j+1]!=0)||(valid(i,j-1)&&tiles[i][j-1]!=0)||(valid(i-1,j)&&tiles[i-1][j]!=0)||(valid(i+1,j)&&tiles[i+1][j]!=0);if(!support){say("Нужна опора");return;}put(i,j,mode);gold-=cost;}
 void spawn(int team){if(soldiers.size()<75)soldiers.add(new Soldier(team==1?158:1036,team));}
 void tick(float dt){if(end!=0)return;elapsed+=dt;gold=Math.min(999,gold+dt*5);noticeTime-=dt;int dir=(down(2)?1:0)-(down(1)?1:0);if(dir!=0){face=dir;float nx=x+dir*108*dt;if(!blocked(nx,y))x=nx;}if(down(3)&&grounded)vy=-220;vy=Math.min(340,vy+550*dt);float d=vy*dt;int n=Math.max(1,(int)Math.ceil(Math.abs(d)));grounded=false;for(int i=0;i<n;i++){float ny=y+d/n;if(blocked(x,ny)){if(vy>0)grounded=true;vy=0;break;}y=ny;}cam=Math.max(0,Math.min(N*T-W,x-W/2f));aClock-=dt;eClock-=dt;if(aClock<=0){spawn(1);aClock=8;}if(eClock<=0){spawn(-1);if(elapsed>50)spawn(-1);eClock=Math.max(4,9-elapsed/40);}
 for(Soldier u:soldiers){if(u.hp<=0)continue;u.cd-=dt;Soldier target=null;float nearest=20;for(Soldier v:soldiers)if(v.team!=u.team&&v.hp>0&&Math.abs(v.x-u.x)<nearest){target=v;nearest=Math.abs(v.x-u.x);}if(target!=null){if(u.cd<=0){target.hp-=10;u.cd=.65f;}continue;}
 int i=(int)Math.floor((u.x+u.team*8)/T);int j=R-1;boolean wall=valid(i,j)&&tiles[i][j]!=0&&(u.team==1?tiles[i][j]==3:tiles[i][j]!=3);
 if(wall){if(u.cd<=0){damage(i,j,12);u.cd=.65f;}continue;}
 if(u.team==1&&u.x>=1090||u.team==-1&&u.x<=105){if(u.cd<=0){if(u.team==1)red-=9;else blue-=9;u.cd=.65f;}}else u.x+=u.team*32*dt;}
 for(int i=soldiers.size()-1;i>=0;i--)if(soldiers.get(i).hp<=0){Soldier u=soldiers.remove(i);if(u.team==-1)gold+=8;burst(u.x,G-8,u.team==1?0xff55a8da:0xffcf574e);}
 for(int i=particles.size()-1;i>=0;i--){Particle a=particles.get(i);a.life-=dt;a.vy+=300*dt;a.x+=a.vx*dt;a.y+=a.vy*dt;if(a.y>G-2){a.y=G-2;a.vy*=-.25f;a.vx*=.7f;}if(a.life<=0)particles.remove(i);}if(blue<=0||red<=0){end=blue<=0?-1:1;held.clear();}}
 void rect(float a,float b,float w,float h,int col){p.setColor(col);c.drawRect((int)a,(int)b,(int)(a+w),(int)(b+h),p);}
 void label(String s,float a,float b,int size,int col){p.setColor(col);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setAntiAlias(true);c.drawText(s,a,b,p);p.setAntiAlias(false);}
 void button(float a,float b,float w,String s,boolean active){rect(a,b,w,41,active?0xffb08445:0xff34475a);rect(a,b,w,2,0xff7e91a0);label(s,a+8,b+26,14,0xfff5e8ca);}
 void person(float a,float b,int team,boolean engineer){int col=engineer?0xffe5b55e:team==1?0xff4b9bd2:0xffd85c57;rect(a-5,b-15,10,5,0xff536071);rect(a-3,b-10,6,4,0xffe6b88c);rect(a-5,b-6,10,5,col);rect(a-4,b-1,3,2,0xff293241);rect(a+1,b-1,3,2,0xff293241);rect(a+(team>=0?5:-8),b-9,3,8,engineer?0xffaa7849:0xffd5d9d7);}
 void flag(float a,int team){rect(a,170,2,30,0xff635244);rect(a+2,170,20,12,team==1?0xff4b9bd2:0xffd85c57);}
 void drawGame(){c.drawColor(0xff91b9c5);
 rect(0,155,W,97,0xff7c9b9b);
 for(int i=0;i<12;i++){float a=i*100-cam*.28f;rect(a,143+(i%3)*10,85,110,0xff78958f);rect(a+12,130+(i%3)*10,57,120,0xff78958f);}
 for(int i=0;i<18;i++){float a=i*75-cam*.65f;rect(a+15,204,7,48,0xff586f62);rect(a,190,37,35,0xff648778);rect(a+8,181,22,18,0xff648778);}
 rect(0,G,W,H-G,0xff655040);rect(0,G,W,6,0xff759052);for(int i=0;i<100;i++){float a=i*17-cam;rect(a,G+15+(i*7)%30,5,3,0xff80634a);}
 for(int i=Math.max(0,(int)(cam/T));i<Math.min(N,(int)((cam+W)/T)+2);i++)for(int j=0;j<R;j++){int t=tiles[i][j];if(t==0)continue;float a=i*T-cam,b=j*T;rect(a,b,T,T,0xff454754);rect(a+1,b+1,T-2,T-2,color(t));rect(a+1,b+1,T-2,2,t==1?0xffca9059:0xffb5bfc1);if(hp[i][j]<25)rect(a+5,b+4,2,6,0xff453b38);}
 flag(108-cam,1);flag(1092-cam,-1);rect(99-cam,234,15,18,0xff386eab);rect(1085-cam,234,15,18,0xffa83f3c);
 for(Soldier u:soldiers){person(u.x-cam,G-1,u.team,false);rect(u.x-cam-5,G-20,10*u.hp/45f,2,0xffa5db82);}
 for(Particle a:particles)rect(a.x-cam,a.y,4,4,a.color);
 person(x-cam,y-1,face,true);
 rect(0,0,W,34,0xff243749);label("TINY SIEGE",10,22,16,0xfff5e8ca);label("Золото "+(int)gold,120,22,14,0xffffd77a);label("Синие",254,15,11,0xffb6dcff);rect(254,20,95,6,0xff172331);rect(254,20,95*Math.max(0,blue)/200f,6,0xff4b9bd2);label("Красные",381,15,11,0xffffc6bf);rect(381,20,95,6,0xff172331);rect(381,20,95*Math.max(0,red)/200f,6,0xffd85c57);button(540,1,90,"Заново",false);
 rect(0,286,W,74,0xff1f2c38);
 button(10,305,48,"<",down(1));button(64,305,48,">",down(2));button(120,305,75,"Прыжок",down(3));
 button(210,305,85,"Дерево 5",mode==1);button(300,305,85,"Камень 10",mode==2);button(390,305,78,"Ломать",mode==0);button(480,305,150,"Солдат 25",false);
 label(noticeTime>0?notice:"Выбери материал и коснись карты",12,280,13,0xfff7e5c2);
 if(end!=0){rect(157,105,326,133,0xff243749);label(end==1?"ПОБЕДА!":"КРЕПОСТЬ ПАЛА",210,151,24,0xffffd77a);label("Нажми, чтобы начать заново",195,190,15,0xfff5e8ca);}
 }
 protected void onDraw(Canvas out){long now=System.nanoTime();float dt=last==0?0:Math.min(.04f,(now-last)/1e9f);last=now;tick(dt);drawGame();scale=Math.min(getWidth()/(float)W,getHeight()/(float)H);if(scale<=0)return;ox=(getWidth()-W*scale)/2;oy=(getHeight()-H*scale)/2;out.drawColor(0xff141e28);p.setFilterBitmap(false);out.drawBitmap(bitmap,null,new RectF(ox,oy,ox+W*scale,oy+H*scale),p);postInvalidateOnAnimation();}
 public boolean onTouchEvent(android.view.MotionEvent e){int action=e.getActionMasked(),idx=e.getActionIndex(),id=e.getPointerId(idx);if(action==MotionEvent.ACTION_CANCEL){held.clear();return true;}if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP){held.delete(id);return true;}if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){float a=(e.getX(idx)-ox)/scale,b=(e.getY(idx)-oy)/scale;if(end!=0){reset();return true;}if(b<35&&a>=540){reset();return true;}if(b>=295){if(a<60)held.put(id,1);else if(a<116)held.put(id,2);else if(a<200)held.put(id,3);else if(a<298)mode=1;else if(a<388)mode=2;else if(a<474)mode=0;else if(gold>=25){gold-=25;spawn(1);}else say("Мало золота");}else if(b>=35&&b<G)edit(a,b);return true;}return true;}
 }
}
