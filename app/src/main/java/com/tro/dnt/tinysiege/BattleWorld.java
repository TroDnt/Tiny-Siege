package com.tro.dnt.tinysiege;
import java.util.*;

final class BattleWorld {
 static final int T=24,N=82,R=24,WIDTH=N*T,HEIGHT=R*T;
 static final int WOOD=1,STONE=2,EARTH=3;
 static final float BODY_W=8,BODY_H=29,GRAVITY=820,JUMP=348;
 final int[][] tile=new int[N][R],owner=new int[N][R],hp=new int[N][R];
 final int[] ground=new int[N];
 final ArrayList<Unit> units=new ArrayList<>();
 final ArrayList<Debris> debris=new ArrayList<>();
 final ArrayList<Spark> sparks=new ArrayList<>();
 final Random rng=new Random(181);
 final Unit player=new Unit(1,true);
 float gold,time,enemyClock,allyClock,shake,noticeTime;
 int blue,red,wave,kills,outcome; String notice="";
 final int[] sounds=new int[7];
 static final class Unit {
  float x,y,vx,vy,attack,flash,walk,stuck; int team,hp=65,face; boolean grounded,engineer;
  Unit(int t,boolean e){team=t;face=t;engineer=e;}
 }
 static final class Debris{float x,y,vy,vx,angle,spin,life=4;int type;Debris(float a,float b,int t){x=a;y=b;type=t;}}
 static final class Spark{float x,y,vx,vy,life;int color;Spark(float x,float y,float vx,float vy,int color,float life){this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.color=color;this.life=life;}}
 BattleWorld(){reset();}
 void reset(){
  for(int i=0;i<N;i++){Arrays.fill(tile[i],0);Arrays.fill(owner[i],0);Arrays.fill(hp[i],0);
   int h=17;
   if(i>=12&&i<20)h=17-Math.min(3,Math.min(i-11,20-i));
   if(i>=25&&i<39)h=17+Math.min(3,Math.min(i-24,39-i));
   if(i>=45&&i<57)h=17-Math.min(4,Math.min(i-44,57-i));
   if(i>=62&&i<70)h=17+Math.min(2,Math.min(i-61,70-i));
   ground[i]=h;for(int j=h;j<R;j++)tile[i][j]=EARTH;
  }
  units.clear();debris.clear();sparks.clear();Arrays.fill(sounds,0);
  fort(3,1);fort(72,-1);placeUnit(player,11*T+12);player.hp=65;
  gold=110;time=0;blue=red=300;wave=kills=outcome=0;enemyClock=6;allyClock=2;shake=0;message("Защити крепость и разбей вражеский кристалл!");
 }
 void fort(int col,int team){
  int g=ground[col];int outer=team==1?col:col+6,inner=team==1?col+6:col;
  // Open inner passage at ground level: friendly soldiers can leave; attackers hit the outer tower.
  for(int j=g-5;j<g;j++)put(outer,j,STONE,team);
  for(int j=g-4;j<g-2;j++)put(inner,j,STONE,team);
  for(int i=col;i<=col+6;i++)put(i,g-4,STONE,team);
  // Inner pillar is deliberately a shorter, jumpable buttress, joined to ground.
  put(inner,g-2,WOOD,team);put(inner,g-1,WOOD,team);
  for(int i=col;i<=col+6;i+=2)put(i,g-5,STONE,team);
 }
 boolean valid(int i,int j){return i>=0&&i<N&&j>=0&&j<R;}
 int at(int i,int j){return valid(i,j)?tile[i][j]:0;}
 int col(float x){return (int)Math.floor(x/T);}
 int row(float y){return (int)Math.floor(y/T);}
 float floor(float x){return ground[Math.max(0,Math.min(N-1,col(x)))]*T;}
 void put(int i,int j,int t,int o){if(!valid(i,j))return;tile[i][j]=t;owner[i][j]=o;hp[i][j]=t==WOOD?48:100;}
 void placeUnit(Unit u,float x){u.x=x;u.y=floor(x)-.02f;u.vx=u.vy=u.attack=u.flash=u.walk=u.stuck=0;u.grounded=true;u.face=u.team;}
 float coreX(int team){return (team==1?6.5f:75.5f)*T;}
 float coreY(int team){return floor(coreX(team));}
 boolean overlap(float x,float y,float half,float height,int i,int j){return x+half>i*T+.01f&&x-half<(i+1)*T-.01f&&y>j*T+.01f&&y-height<(j+1)*T-.01f;}
 boolean blocked(float x,float y){
  if(x-BODY_W<0||x+BODY_W>WIDTH||y>HEIGHT||y-BODY_H<0)return true;
  int l=col(x-BODY_W+.02f),r=col(x+BODY_W-.02f),a=row(y-BODY_H+.02f),b=row(y-.02f);
  for(int i=l;i<=r;i++)for(int j=a;j<=b;j++)if(at(i,j)!=0)return true;return false;
 }
 void move(Unit u,float dt){
  float dx=u.vx*dt,dy;int steps=Math.max(1,(int)Math.ceil(Math.abs(dx)/1.5f));
  for(int n=0;n<steps;n++){float nx=u.x+dx/steps;if(blocked(nx,u.y)){u.vx=0;break;}u.x=nx;}
  u.vy=Math.min(520,u.vy+GRAVITY*dt);dy=u.vy*dt;steps=Math.max(1,(int)Math.ceil(Math.abs(dy)/1.5f));u.grounded=false;
  for(int n=0;n<steps;n++){float ny=u.y+dy/steps;if(blocked(u.x,ny)){if(u.vy>0)u.grounded=true;u.vy=0;break;}u.y=ny;}
  if(!u.grounded&&blocked(u.x,u.y+1.5f)&&u.vy>=0){u.grounded=true;u.vy=0;}
  u.walk+=Math.abs(u.vx)*dt;
 }
 void jump(Unit u){if(u.grounded){u.vy=-JUMP;u.grounded=false;if(u.engineer)emit(1);}}
 void message(String s){notice=s;noticeTime=3;}
 void emit(int k){sounds[k]=1;}
 void dust(float x,float y,int color,int count){for(int i=0;i<count&&sparks.size()<240;i++)sparks.add(new Spark(x,y,(rng.nextFloat()-.5f)*145,-30-rng.nextFloat()*100,color,.25f+rng.nextFloat()*.35f));}
 void damage(int i,int j,int amount){if(!valid(i,j)||tile[i][j]==0||tile[i][j]==EARTH)return;hp[i][j]-=amount;emit(2);dust(i*T+12,j*T+12,0xffdbc6a0,3);if(hp[i][j]<=0){int t=tile[i][j];clear(i,j);dust(i*T+12,j*T+12,t==WOOD?0xffba8851:0xffa0a5ad,9);emit(3);shake=Math.max(shake,3);collapse();}}
 void clear(int i,int j){tile[i][j]=owner[i][j]=hp[i][j]=0;}
 void collapse(){
  boolean[][] supported=new boolean[N][R];ArrayDeque<Integer> q=new ArrayDeque<>();
  for(int i=0;i<N;i++)for(int j=ground[i];j<R;j++){supported[i][j]=true;q.add(i*R+j);}
  int[] dx={1,-1,0,0},dy={0,0,1,-1};
  while(!q.isEmpty()){int a=q.remove(),i=a/R,j=a%R;for(int k=0;k<4;k++){int x=i+dx[k],y=j+dy[k];if(valid(x,y)&&tile[x][y]!=0&&!supported[x][y]){supported[x][y]=true;q.add(x*R+y);}}}
  for(int i=0;i<N;i++)for(int j=0;j<R;j++)if(tile[i][j]!=0&&!supported[i][j]){Debris d=new Debris(i*T+12,j*T+12,tile[i][j]);d.vx=(rng.nextFloat()-.5f)*40;d.spin=(rng.nextFloat()-.5f)*230;debris.add(d);clear(i,j);}
 }
 boolean canBuild(int i,int j){if(!valid(i,j)||tile[i][j]!=0)return false;
  if(at(i+1,j)==0&&at(i-1,j)==0&&at(i,j+1)==0&&at(i,j-1)==0)return false;
  if(overlap(player.x,player.y,BODY_W,BODY_H,i,j))return false;
  for(Unit u:units)if(overlap(u.x,u.y,BODY_W,BODY_H,i,j))return false;
  return true;}
 boolean edit(float x,float y,int mode){
  int i=col(x),j=row(y);if(!valid(i,j))return false;
  if(Math.hypot(i*T+12-player.x,j*T+12-(player.y-15))>150){message("Подойди ближе");return false;}
  if(mode==0){if(at(i,j)==EARTH){message("Грунт не разрушается");return false;}if(at(i,j)!=0){damage(i,j,32);return true;}if(Math.abs(x-coreX(-1))<20&&Math.abs(y-(coreY(-1)-15))<25){red-=18;emit(2);return true;}return false;}
  if(!canBuild(i,j)){message("Нужна опора или свободное место");return false;}
  int cost=mode==WOOD?5:10;if(gold<cost){message("Мало золота");return false;}
  gold-=cost;put(i,j,mode,1);emit(0);dust(i*T+12,j*T+12,0xffd4b18a,5);return true;
 }
 void spawn(int team){if(units.size()>=70)return;Unit u=new Unit(team,false);placeUnit(u,(team==1?11.5f:70.5f)*T);units.add(u);}
 void hire(){if(gold>=25){gold-=25;spawn(1);emit(4);}else message("Мало золота");}
 int[] obstruction(Unit u,int dir){
  int i=col(u.x+dir*(BODY_W+4));int a=row(u.y-BODY_H+2),b=row(u.y-2);
  for(int j=b;j>=a;j--)if(at(i,j)!=0)return new int[]{i,j};return null;
 }
 boolean canJumpOver(Unit u,int dir){float xx=u.x+dir*(BODY_W+T+2);float yy=u.y-2*T-3;return !blocked(u.x,u.y-T)&&!blocked(u.x,yy)&&!blocked(xx,yy);}
 boolean clearStrike(Unit a,Unit b){for(int k=1;k<5;k++){float t=k/5f;if(at(col(a.x+(b.x-a.x)*t),row(a.y-14+(b.y-a.y)*t))!=0)return false;}return true;}
 void attack(Unit u,Unit target){if(u.attack>0)return;u.attack=.62f;target.hp-=13;target.flash=.16f;target.vx=u.face*55;target.vy=Math.min(target.vy,-65);dust(target.x,target.y-16,0xffffd195,5);emit(2);}
 void ai(Unit u,float dt){
  u.attack=Math.max(0,u.attack-dt);u.flash=Math.max(0,u.flash-dt);if(u.flash>0){move(u,dt);return;}int dir=u.team;Unit target=null;float nearest=35;
  for(Unit v:units)if(v.team!=u.team&&v.hp>0&&Math.abs(v.y-u.y)<26){float d=Math.abs(v.x-u.x);if(d<nearest&&clearStrike(u,v)){nearest=d;target=v;}}
  if(target!=null){u.face=target.x>=u.x?1:-1;u.vx=0;attack(u,target);move(u,dt);return;}
  float core=coreX(-u.team);dir=core>u.x?1:-1;u.face=dir;
  if(Math.abs(core-u.x)<24&&Math.abs(u.y-coreY(-u.team))<30){u.vx=0;if(u.attack<=0){u.attack=.75f;if(u.team==1)red-=12;else blue-=12;emit(2);shake=2;dust(core,coreY(-u.team)-15,0xffffd181,5);}move(u,dt);return;}
  u.vx=dir*61;int[] o=obstruction(u,dir);
  if(o!=null&&u.grounded){
   int type=at(o[0],o[1]),own=owner[o[0]][o[1]];
   if(type!=EARTH&&own!=u.team){u.vx=0;if(u.attack<=0){u.attack=.7f;damage(o[0],o[1],16);}}
   else if(canJumpOver(u,dir)){jump(u);}
   else if(type!=EARTH){u.vx=0;} // friendly walls are never damaged by friendly troops
  }
  // Avoid all same-team units stacking on one pixel; troops queue behind a fighter.
  if(u.grounded)for(Unit v:units)if(v!=u&&v.team==u.team&&v.hp>0&&Math.abs(v.y-u.y)<20&&(v.x-u.x)*dir>0&&(v.x-u.x)*dir<15&&Math.abs(v.vx)<10){u.vx=0;break;}
  move(u,dt);
 }
 void step(float dt,int direction,boolean jumping){
  if(outcome!=0)return;time+=dt;noticeTime-=dt;shake=Math.max(0,shake-dt*18);gold=Math.min(999,gold+dt*4);
  player.vx=direction*142;if(direction!=0)player.face=direction;if(jumping)jump(player);move(player,dt);
  allyClock-=dt;enemyClock-=dt;if(allyClock<=0){spawn(1);allyClock=9;}if(enemyClock<=0){wave++;spawn(-1);if(wave>=4)spawn(-1);if(wave>=10)spawn(-1);enemyClock=Math.max(5,11-wave*.33f);if(wave%4==0){message("Враг получил подкрепление!");emit(4);}}
  for(Unit u:units)if(u.hp>0)ai(u,dt);
  for(int i=units.size()-1;i>=0;i--){Unit u=units.get(i);if(u.hp<=0){if(u.team==-1){gold+=8;kills++;}dust(u.x,u.y-12,u.team==1?0xff8bc5ff:0xffd76d59,12);units.remove(i);}}
  for(int i=debris.size()-1;i>=0;i--){Debris d=debris.get(i);d.life-=dt;d.vy+=GRAVITY*dt;d.x+=d.vx*dt;d.y+=d.vy*dt;d.angle+=d.spin*dt;boolean hit=at(col(d.x),row(d.y+10))!=0||d.y+10>=HEIGHT;
   if(hit||d.life<=0){if(hit){dust(d.x,d.y,0xffad9e84,8);shake=Math.max(shake,2);for(Unit u:units)if(Math.abs(u.x-d.x)<21&&Math.abs(u.y-d.y)<32){u.hp-=10;u.flash=.2f;}}debris.remove(i);}}
  for(int i=sparks.size()-1;i>=0;i--){Spark p=sparks.get(i);p.life-=dt;p.vy+=420*dt;p.x+=p.vx*dt;p.y+=p.vy*dt;if(p.life<=0)sparks.remove(i);}
  if(blue<=0||red<=0){outcome=blue<=0?-1:1;emit(outcome==1?5:6);}
 }
 // Executable deterministic regression checks, independent of Android.
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  BattleWorld w=new BattleWorld();check(w.ground[15]<w.ground[10]&&w.ground[31]>w.ground[10],"terrain hills and valley");
  check(!w.blocked(w.player.x,w.player.y),"spawn must be clear");
  float start=w.player.x;for(int i=0;i<180;i++)w.step(1f/60,1,true);
  check(w.player.x>start+150,"player crosses hill using jump");check(!w.blocked(w.player.x,w.player.y),"player not inside terrain");
  w.reset();int i=20,j=w.ground[20]-1;w.put(i,j,WOOD,1);w.put(i,j-1,WOOD,1);w.damage(i,j,100);check(w.at(i,j-1)==0&&!w.debris.isEmpty(),"unsupported blocks fall");
  w.reset();w.spawn(1);Unit u=w.units.get(0);float a=u.x;for(int k=0;k<540;k++)w.step(1f/60,0,false);check(u.x>a+280,"AI traverses first hill");check(!w.blocked(u.x,u.y),"AI outside terrain");
  w.reset();w.allyClock=999;w.enemyClock=999;w.spawn(1);for(int k=0;k<3600;k++)w.step(1f/60,0,false);check(w.red<300,"AI reaches enemy core");
  System.out.println("PASS: terrain, collision, jump, collapse and AI assault");
 }
}
