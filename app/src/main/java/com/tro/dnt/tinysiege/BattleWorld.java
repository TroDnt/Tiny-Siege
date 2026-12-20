package com.tro.dnt.tinysiege;
import java.util.*;

final class BattleWorld {
 static final int T=24,N=112,R=34,WIDTH=N*T,HEIGHT=R*T;
 int mapSize=2,mapColumns=N;int width(){return mapColumns*T;}void setMapSize(int size){mapSize=Math.max(0,Math.min(2,size));}
 static final int WOOD=1,STONE=2,EARTH=3; static final int DIG_LIMIT=4; static final float GATE_HEIGHT=68f,BOW_CD=.60f,BOW_CHARGED_CD=1.15f;
 static final int GATE_MAX=150,ARMY_CAP=5,WOOD_HP=48;
 static final int POST_HALF=80,POST_GATE=70,POST_LADDER=62,POST_SEG=32;
 int alliedBots=4,enemyBots=5,allyMix=0,enemyMix=0,difficulty=1,startClass=0;
 int cap(int team){return team==1?1+alliedBots:enemyBots;}
 int aiLevel(Unit u){return u.team==-1?difficulty:1;}
 void configure(int allies,int enemies,int alliesType,int enemiesType,int ai,int hero){alliedBots=Math.max(0,Math.min(7,allies));enemyBots=Math.max(1,Math.min(8,enemies));allyMix=Math.max(0,Math.min(2,alliesType));enemyMix=Math.max(0,Math.min(2,enemiesType));difficulty=Math.max(0,Math.min(2,ai));startClass=Math.max(0,Math.min(1,hero));}
 int brokenWood,brokenEarth,brokenStone,bombsUsed,healed; static final int BOMB_COST=20,BOMB_MAX=2; static final float BOMB_RADIUS=64;
 final ArrayList<Bomb> bombs=new ArrayList<>(); final ArrayList<Blast> blasts=new ArrayList<>(); final ArrayList<Fire> fires=new ArrayList<>();
 static final class Bomb{Unit owner;float x,y,vx,vy,fuse=1.1f;Bomb(Unit u){owner=u;x=u.x+u.face*12;y=u.y-22;vx=u.face*155;vy=-145;}}
 static final class Blast{float x,y,life=.45f;Blast(float x,float y){this.x=x;this.y=y;}}
 static final class Fire{int i,j,panel;Post post;float life=2.8f,tick=.65f;Fire(int i,int j){this.i=i;this.j=j;}Fire(Post p,int k){post=p;panel=k;}}
 static final class StoneCell{int i,j;Post p;int k,seg;float x,y,d;StoneCell(int i,int j,float x,float y,float d){this.i=i;this.j=j;this.x=x;this.y=y;this.d=d;}StoneCell(Post p,int k,int seg,float x,float y,float d){this.p=p;this.k=k;this.seg=seg;this.x=x;this.y=y;this.d=d;}} final Random terrainRng=new Random(9021);
 static final float SWORD_CD=.75f,SWORD_WINDUP=.20f,PARRY_STUN=.78f,PARRY_PUSH=76f;
 int parries,counterHits;
 static final float CHARGE_TIME=.65f,SKILL_CD=3.5f,DASH_TIME=.24f,DASH_SPEED=230f,AIR_RADIUS=43f;
 int chargedHits,volleys,airHits,slams;
 static final int ASSAULT=0,HOLD=1,DEFEND=2,SUPPORT=3;
 static final float SLAM_RADIUS=56; float tacticsClock;
 static final int UNIT_UPGRADE=32,POST_UPGRADE=65,BASE_UPGRADE=100;
 int blueLevel=1,redLevel=1;float playerRespawn,baseDecision;
 boolean playerAttack,playerGuard,attackHeld,attackQueued; boolean aimLocked,highArc; float aimX,aimY;
 int maxCore(int team){return 300+75*((team==1?blueLevel:redLevel)-1);}
 int levelCost(Unit u){return UNIT_UPGRADE+16*(u.level-1);}
 final ArrayList<Post> posts=new ArrayList<>();

 static final class Post {final int col;final String name;boolean centered;int team,gate=GATE_MAX,capturing,level=1;float progress,repairClock;final float[] gateAnim=new float[2];boolean ruins;final int[][] masonryHp=new int[9][5],floorHp=new int[3][5];final int[] panels={48,48,48,48,48,48}; final boolean[][] masonry=new boolean[9][5]; final boolean[][] floors=new boolean[3][5]; int maxGate(){return GATE_MAX+75*(level-1);} float captureSeconds(){return team==0?4f:5.5f+1.5f*(level-1);}int cost(){return POST_UPGRADE+35*(level-1);}Post(int c,String n){col=c;name=n;for(int k=0;k<3;k++){Arrays.fill(masonry[k],true);Arrays.fill(masonryHp[k],100);}Arrays.fill(floors[0],true);Arrays.fill(floorHp[0],100);}int stories(){return Math.min(2,level);}float x(){return centered?col*T:(col+.5f)*T;} int maxHealth(){return 260+100*(level-1);}int health=260; }
 static final float BODY_W=8,BODY_H=29,GRAVITY=820,JUMP=348;
 final int[][] tile=new int[N][R],owner=new int[N][R],hp=new int[N][R];
 final int[] ground=new int[N],originalGround=new int[N];final int[][] castleGates=new int[2][2];final float[][] castleGateAnim=new float[2][2];
 final ArrayList<Rubble> rubble=new ArrayList<>(); final Random fxRng=new Random(773); int climbs,excavations;
 static final class Rubble{float x,y,vx,vy,angle,spin;int type,size;boolean settled;Rubble(float x,float y,int t,int size,float vx,float vy,float spin){this.x=x;this.y=y;type=t;this.size=size;this.vx=vx;this.vy=vy;this.spin=spin;}}
 final ArrayList<Unit> units=new ArrayList<>();
 final ArrayList<Arrow> arrows=new ArrayList<>();
 static final float ARROW_G=210,ARROW_SPEED=430;
 static final class Arrow {float x,y,vx,vy,life=3; final Unit shooter; final int strength; Arrow(Unit u,float x,float y,float vx,float vy,int strength){shooter=u;this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.strength=strength;}}
 int arrowsFired,arrowHits;
 final ArrayList<Debris> debris=new ArrayList<>();
 final ArrayList<Spark> sparks=new ArrayList<>();
 final ArrayList<Blood> blood=new ArrayList<>();
 static final class Blood{float x,y,vx,vy,life=8;boolean settled;int size;Blood(float x,float y,float vx,float vy,int size){this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.size=size;}}
 void bleed(Unit u,int direction,int damage){int n=Math.min(9,3+damage/5);for(int k=0;k<n;k++){if(blood.size()>=180)blood.remove(0);blood.add(new Blood(u.x,u.y-17,direction*(25+fxRng.nextFloat()*65)+(fxRng.nextFloat()-.5f)*40,-35-fxRng.nextFloat()*90,2+fxRng.nextInt(2)));}}
 void updateBlood(float dt){for(int k=blood.size()-1;k>=0;k--){Blood b=blood.get(k);b.life-=dt;if(b.life<=0){blood.remove(k);continue;}if(b.settled){if(at(col(b.x),row(b.y+1))==0){b.settled=false;b.vy=0;}else continue;}float old=b.y;b.vy+=380*dt;b.x+=b.vx*dt;b.y+=b.vy*dt;if(b.vy>0){for(int j=row(old);j<=row(b.y+1);j++)if(at(col(b.x),j)!=0){b.y=j*T-.5f;b.settled=true;b.vx=b.vy=0;break;}}if(b.y>HEIGHT||b.x<0||b.x>width())blood.remove(k);}}

 final Random rng=new Random(181);
 final Unit player=new Unit(1,false);
 float time,enemyClock,allyClock,shake,noticeTime;
 int blue,red,wave,kills,outcome,combatDeaths; String notice="";
 final int[] sounds=new int[7];
 static final class Unit {
  float x,y,vx,vy,attack,flash,walk,stuck,guard,guardCd,windup,repair; int team,hp=60,face,level=1,coins; float incomeRemainder; float choice,retreat; boolean grounded,engineer,climbing,archer; float aimAngle,shootFlash,stun,parryFlash,riposte,slashFlash; boolean guardHeld,charging,chargedShot,slamming; int bombs; float bombCd,healClock; Post healPost; float slamFlash,skillFlash,roleClock,slamStartY,slamDrop; int wallDir; int role; Post station; float charge,skillCd,dash; int dashDir; final HashSet<Unit> dashVictims=new HashSet<>(); Unit target; Post guardPost; String action=""; int maxHp(){return (archer?42:60)+8*(level-1);} int power(){return (archer?9:12)+3*(level-1);}
  Unit(int t,boolean e){team=t;face=t;engineer=e;}
 }
 static final class Debris{float x,y,vy,vx,angle,spin,life=4;int type;Debris(float a,float b,int t){x=a;y=b;type=t;}}
 static final class Spark{float x,y,vx,vy,life;int color;Spark(float x,float y,float vx,float vy,int color,float life){this.x=x;this.y=y;this.vx=vx;this.vy=vy;this.color=color;this.life=life;}}
 BattleWorld(){reset();}
 void reset(){
  mapColumns=mapSize==0?64:mapSize==1?88:N;
  for(int i=0;i<mapColumns;i++){Arrays.fill(tile[i],0);Arrays.fill(owner[i],0);Arrays.fill(hp[i],0);
   int h=17;
   if(i>=12&&i<20)h=17-Math.min(3,Math.min(i-11,20-i));
   if(i>=25&&i<39)h=17+Math.min(3,Math.min(i-24,39-i));
   if(i>=45&&i<57)h=17-Math.min(4,Math.min(i-44,57-i));
   if(i>=62&&i<70)h=17+Math.min(2,Math.min(i-61,70-i));
   if(i>=75&&i<86)h=17-Math.min(3,Math.min(i-74,86-i));
   if(mapSize!=2){int k=Math.min(i,mapColumns-1-i);h=17;if(k>=13&&k<20)h-=Math.min(2,Math.min(k-12,20-k));if(k>=23&&k<30)h+=Math.min(2,Math.min(k-22,30-k));if(k>=34&&k<41)h-=Math.min(2,Math.min(k-33,41-k));}
   ground[i]=originalGround[i]=h;for(int j=h;j<R;j++)put(i,j,EARTH,0);
  }
  brokenWood=brokenEarth=brokenStone=bombsUsed=healed=climbs=excavations=0;bombs.clear();blasts.clear();fires.clear();rubble.clear();fxRng.setSeed(773);aimLocked=highArc=false;terrainRng.setSeed(9021);units.clear();arrows.clear();arrowsFired=arrowHits=parries=counterHits=chargedHits=volleys=airHits=slams=0;tacticsClock=0;player.archer=startClass==1;debris.clear();sparks.clear();blood.clear();posts.clear();Arrays.fill(sounds,0);if(mapSize==0){Post center=new Post(mapColumns/2,"Центральный форт");center.centered=true;posts.add(center);}else if(mapSize==1){posts.add(new Post(mapColumns/3,"Западный форт"));posts.add(new Post(mapColumns-1-mapColumns/3,"Восточный форт"));}else{posts.add(new Post(24,"Западный форт"));Post center=new Post(mapColumns/2,"Центральный форт");center.centered=true;posts.add(center);posts.add(new Post(mapColumns-25,"Восточный форт"));}
  for(Post p:posts){int base=originalGround[p.col];for(int i=p.col-4;i<=p.col+4;i++){int old=originalGround[i];if(old<base)for(int j=old;j<base;j++)clear(i,j);else for(int j=base;j<old;j++)put(i,j,EARTH,0);ground[i]=originalGround[i]=base;}}
  // Blend the level fort terrace into the landscape, one tile of rise or fall per step.
  for(Post p:posts)for(int side:new int[]{-1,1}){
   int prev=originalGround[p.col];
   for(int d=5;d<=10;d++){
    int i=p.col+d*side;if(i<10||i>=mapColumns-10)break;
    int old=originalGround[i],next=Math.max(prev-1,Math.min(prev+1,old));
    if(next==old)break;
    if(next>old)for(int j=old;j<next;j++)clear(i,j);
    else for(int j=next;j<old;j++)put(i,j,EARTH,0);
    ground[i]=originalGround[i]=next;prev=next;
   }
  }
  for(int i=0;i<mapColumns;i++){if(protectedGround(i)){put(i,originalGround[i],STONE,0);}for(int j=originalGround[i];j<originalGround[i]+DIG_LIMIT;j++)if(footing(i,j))put(i,j,STONE,0);for(int j=originalGround[i]+DIG_LIMIT;j<R;j++)put(i,j,STONE,0);}
  for(int t=0;t<2;t++){Arrays.fill(castleGates[t],200);Arrays.fill(castleGateAnim[t],0);}fort(3,1);fort(mapColumns-10,-1);placeUnit(player,coreX(1));player.level=1;player.coins=55;player.incomeRemainder=0;player.hp=player.maxHp();blueLevel=redLevel=1;playerRespawn=0;baseDecision=6;playerAttack=playerGuard=false;attackHeld=attackQueued=false;
  time=0;blue=red=300;wave=kills=outcome=combatDeaths=0;enemyClock=1.5f;allyClock=1;shake=0;message("Захватывай форты, защищай их и штурмуй крепость!");
 }
 void fort(int col,int team){
  int g=ground[col];int outer=team==1?col:col+6,inner=team==1?col+6:col;
  // Open inner passage at ground level: friendly soldiers can leave; attackers hit the outer tower.
  for(int j=g-5;j<g-3;j++)put(outer,j,STONE,team);
  for(int j=g-4;j<g-3;j++)put(inner,j,STONE,team);
  for(int i=col;i<=col+6;i++)put(i,g-4,STONE,team);
  // Inner pillar is deliberately a shorter, jumpable buttress, joined to ground.
  // Gate openings are now stone-framed and unobstructed for friendly traffic.
  for(int i=col;i<=col+6;i+=2)put(i,g-5,STONE,team);
 }
 boolean valid(int i,int j){return i>=0&&i<mapColumns&&j>=0&&j<R;}
 int at(int i,int j){return valid(i,j)?tile[i][j]:0;}
 int col(float x){return (int)Math.floor(x/T);}
 int row(float y){return (int)Math.floor(y/T);}
 float floor(float x){return ground[Math.max(0,Math.min(mapColumns-1,col(x)))]*T;}
 void put(int i,int j,int t,int o){if(!valid(i,j))return;tile[i][j]=t;owner[i][j]=o;hp[i][j]=t==EARTH?32:t==WOOD?48:100;}
 void placeUnit(Unit u,float x){u.x=x;u.y=floor(x)-.02f;u.vx=u.vy=u.attack=u.flash=u.walk=u.stuck=0;u.grounded=true;u.face=u.team;u.guard=u.guardCd=u.windup=u.repair=0;u.target=null;u.guardPost=null;u.climbing=false;u.choice=u.retreat=u.shootFlash=u.stun=u.parryFlash=u.riposte=u.slashFlash=0;u.guardHeld=false;u.slamming=false;u.wallDir=0;u.slamStartY=u.slamDrop=0;u.bombs=0;u.bombCd=u.healClock=0;u.healPost=null;u.slamFlash=u.skillFlash=u.roleClock=0;u.role=ASSAULT;u.station=null;u.charging=u.chargedShot=false;u.charge=u.skillCd=u.dash=0;u.dashVictims.clear();u.aimAngle=0;u.action="";}
 float coreX(int team){return (team==1?6.5f:mapColumns-6.5f)*T;}
 float coreY(int team){return floor(coreX(team));}
 boolean overlap(float x,float y,float half,float height,int i,int j){return x+half>i*T+.01f&&x-half<(i+1)*T-.01f&&y>j*T+.01f&&y-height<(j+1)*T-.01f;}
 float postY(Post p){return originalGround[p.col]*T;}
 int segment(Post p,float x){return (int)Math.floor((x-p.x()+POST_HALF)/POST_SEG);}
 float masonryY(Post p,int row){return postY(p)-((row/3)*54+(row%3)*18+9);}
 float segmentX(Post p,int seg){return p.x()-POST_HALF+POST_SEG/2+seg*POST_SEG;}
 boolean floorIntact(Post p,int k,float x){int seg=segment(p,x);return seg>=0&&seg<5&&p.floors[k][seg];}
 boolean gateBlocks(Post p,int team){return !p.ruins&&p.gate>0&&p.team!=0&&p.team!=team;}
 float gateX(Post p,int side){return p.x()+(side==0?-POST_GATE:POST_GATE);}
 float gateDistance(Post p,float x){return Math.min(Math.abs(x-gateX(p,0)),Math.abs(x-gateX(p,1)));}
 boolean gateOverlap(Post p,float x,float y){return gateDistance(p,x)<BODY_W+5&&y>0&&y-BODY_H<HEIGHT;}
 int castleIndex(int team){return team==1?0:1;}
 float castleGateX(int team,int side){return coreX(team)+(side==0?-70:70);}
 float castleGateDistance(int team,float x){return Math.min(Math.abs(x-castleGateX(team,0)),Math.abs(x-castleGateX(team,1)));}
 boolean blocked(float x,float y){return blocked(x,y,1);}
 boolean blocked(float x,float y,int team){
  for(Post p:posts)if(gateBlocks(p,team)&&gateOverlap(p,x,y))return true;
  int enemy=-team;for(int side=0;side<2;side++)if(castleGates[castleIndex(enemy)][side]>0&&Math.abs(x-castleGateX(enemy,side))<BODY_W+5)return true;
  if(x-BODY_W<0||x+BODY_W>width()||y>HEIGHT||y-BODY_H<0)return true;
  int l=col(x-BODY_W+.02f),r=col(x+BODY_W-.02f),a=row(y-BODY_H+.02f),b=row(y-.02f);
  for(int i=l;i<=r;i++)for(int j=a;j<=b;j++)if(at(i,j)!=0)return true;return false;
 }
 float roofY(Post p){return postY(p)-(68+54*(p.stories()-1));}
 float platformContact(float x,float from,float to){return platformContact(x,from,to,1);}
 float platformContact(float x,float from,float to,int team){float nearest=Float.POSITIVE_INFINITY;for(Post p:posts)if(!gateBlocks(p,team)&&Math.abs(x-p.x())<POST_HALF-1)for(int k=0;k<p.stories();k++){float h=postY(p)-68-54*k;if(floorIntact(p,k,x)&&from<=h+.05f&&to>=h)nearest=Math.min(nearest,h);}return nearest;}
 // One tap drops through the currently occupied one-way deck only.
 // Starting below its collision plane preserves the next platform and ground.
 boolean canDrop(Unit u){
  if(u.hp<=0||!u.grounded||u.stun>0||u.dash>0||u.slamming||u.windup>0)return false;
  for(Post p:posts)if(!p.ruins&&!gateBlocks(p,u.team)&&Math.abs(u.x-p.x())<POST_HALF-1)
   for(int k=0;k<p.stories();k++)if(floorIntact(p,k,u.x)&&Math.abs(u.y-(postY(p)-68-54*k))<1.6f)return true;
  return false;
 }
 boolean drop(Unit u){
  if(!canDrop(u)||blocked(u.x,u.y+2,u.team))return false;
  cancelDropCharge(u);u.y+=2;u.vy=65;u.grounded=false;u.climbing=false;u.wallDir=0;return true;
 }
 void cancelDropCharge(Unit u){if(u==player){cancelPlayerCharge();}else{u.charging=false;u.charge=0;}}
 boolean roofContact(float x,float from,float to){return platformContact(x,from,to)!=Float.POSITIVE_INFINITY;}
 Post ladderNear(Unit u){for(Post p:posts)if(!p.ruins&&(p.team==0||p.team==u.team||p.gate==0)&&Math.abs(Math.abs(u.x-p.x())-POST_LADDER)<9&&u.y<=postY(p)+1&&u.y>roofY(p)+.05f)return p;return null;}
 boolean climb(Unit u,Post p,float dt){if(p.ruins||gateBlocks(p,u.team))return false;float ny=Math.max(roofY(p),u.y-93*dt);if(blocked(u.x,ny,u.team))return false;u.y=ny;u.vx=u.vy=0;u.grounded=u.y<=roofY(p)+.05f;u.climbing=!u.grounded;u.walk+=90*dt;return true;}
 void move(Unit u,float dt){
  u.climbing=false;
  float dx=u.vx*dt,dy;int steps=Math.max(1,(int)Math.ceil(Math.abs(dx)/1.5f));
  for(int n=0;n<steps;n++){float nx=u.x+dx/steps;if(blocked(nx,u.y,u.team)){u.vx=0;break;}u.x=nx;}
  u.vy=Math.min(520,u.vy+GRAVITY*dt);dy=u.vy*dt;steps=Math.max(1,(int)Math.ceil(Math.abs(dy)/1.5f));u.grounded=false;
  for(int n=0;n<steps;n++){float ny=u.y+dy/steps;if(dy>0){float landing=platformContact(u.x,u.y,ny,u.team);if(landing!=Float.POSITIVE_INFINITY){u.y=landing;u.vy=0;u.grounded=true;break;}}if(blocked(u.x,ny,u.team)){if(u.vy>0)u.grounded=true;u.vy=0;break;}u.y=ny;}
  if(!u.grounded&&blocked(u.x,u.y+1.5f,u.team)&&u.vy>=0){u.grounded=true;u.vy=0;}
  u.walk+=Math.abs(u.vx)*dt;
 }
 void jump(Unit u){if(u.grounded){u.vy=-JUMP;u.grounded=false;if(u==player)emit(1);}}
 void message(String s){notice=s;noticeTime=3;}
 void emit(int k){sounds[k]=1;}
 void dust(float x,float y,int color,int count){for(int i=0;i<count&&sparks.size()<240;i++)sparks.add(new Spark(x,y,(rng.nextFloat()-.5f)*145,-30-rng.nextFloat()*100,color,.25f+rng.nextFloat()*.35f));}
 boolean protectedGround(int i){if(i>=3&&i<=9||i>=mapColumns-10&&i<=mapColumns-4)return true;for(Post p:posts)if(Math.abs(i-p.col)<=4)return true;return false;}
 boolean footing(int i,int j){
  if(!valid(i,j)||j<originalGround[i]||j>=originalGround[i]+DIG_LIMIT)return false;
  float x=i+.5f;
  for(Post p:posts){int depth=j-originalGround[p.col];if(depth>=0&&depth<DIG_LIMIT&&Math.abs(x-p.x()/T)<=4.1f+depth*.45f)return true;}
  for(int team:new int[]{1,-1}){float center=coreX(team)/T;int depth=j-originalGround[(int)center];if(depth>=0&&depth<DIG_LIMIT&&Math.abs(x-center)<=2.9f+depth*.45f)return true;}
  return false;
 }
 boolean withinDigDepth(int i,int j){return valid(i,j)&&j<originalGround[i]+DIG_LIMIT&&!footing(i,j);}
 boolean diggable(int i,int j){
  if(!withinDigDepth(i,j)||at(i,j)!=EARTH)return false;
  return at(i-1,j)==0||at(i+1,j)==0||at(i,j-1)==0||at(i,j+1)==0;
 }
 void fragments(float x,float y,int type,int n){
  for(int k=0;k<n;k++){if(rubble.size()>=220){int old=-1;for(int q=0;q<rubble.size();q++)if(rubble.get(q).settled){old=q;break;}rubble.remove(old<0?0:old);}
   rubble.add(new Rubble(x+(fxRng.nextFloat()-.5f)*15,y+(fxRng.nextFloat()-.5f)*8,type,2+fxRng.nextInt(5),(fxRng.nextFloat()-.5f)*130,-28-fxRng.nextFloat()*115,(fxRng.nextFloat()-.5f)*480));}
 }
 void updateRubble(float dt){
  for(Rubble d:rubble){if(d.settled){if(at(col(d.x),row(d.y+d.size*.5f+2))==0){d.settled=false;d.vy=0;}else continue;}
   d.vy+=GRAVITY*dt;float nx=d.x+d.vx*dt;if(at(col(nx),row(d.y))==0)d.x=nx;else d.vx*=-.25f;
   float ny=d.y+d.vy*dt;int steps=Math.max(1,(int)Math.ceil(Math.abs(ny-d.y)/2));float dy=(ny-d.y)/steps;
   for(int k=0;k<steps;k++){if(at(col(d.x),row(d.y+dy+d.size*.5f))!=0||d.y+dy>=HEIGHT-2){if(dy>0){d.vy=0;d.vx=0;d.settled=true;break;}d.vy=0;break;}d.y+=dy;}if(!d.settled)d.angle+=d.spin*dt;
  }
 }
 void damage(int i,int j,int amount){
  if(!valid(i,j)||amount<=0||!withinDigDepth(i,j))return;int t=at(i,j);
  if(t==0||t==EARTH&&!diggable(i,j))return;
  hp[i][j]-=amount;dust(i*T+12,j*T+12,t==EARTH?0xff99734c:0xffa7a99d,4);
  if(hp[i][j]>0){emit(2);return;}
  clear(i,j);while(ground[i]<R-1&&at(i,ground[i])==0)ground[i]++;
  if(t==EARTH)brokenEarth++;else if(t==STONE)brokenStone++;else brokenWood++;
  fragments(i*T+12,j*T+12,t,8);emit(3);collapse();
 }
 void incidentalDamage(Unit u,int chance){
  if(terrainRng.nextInt(100)>=chance)return;
  ArrayList<int[]> choices=new ArrayList<>();
  for(int i=col(u.x)-1;i<=col(u.x)+1;i++)for(int j=row(u.y)-2;j<=row(u.y)+1;j++)if(valid(i,j)&&(at(i,j)==WOOD||diggable(i,j))&&Math.abs(i*T+12-u.x)<38)choices.add(new int[]{i,j});
  if(!choices.isEmpty()){int[] cell=choices.get(terrainRng.nextInt(choices.size()));if(u!=player&&at(cell[0],cell[1])==EARTH&&cell[0]==col(u.x)&&cell[1]>=row(u.y))return;damage(cell[0],cell[1],16);}
 }
 boolean woodenPanel(Post p,int floor){return false;}
 float panelY(Post p,int floor){return postY(p)-68-54*floor;}
 int panelAt(Post p,float x,float y){for(int k=0;k<p.stories();k++)if(woodenPanel(p,k)){float top=panelY(p,k);if(y<top-24||y>top)continue;for(int side=0;side<2;side++){int id=k*2+side;if(p.panels[id]>0&&Math.abs(x-(p.x()+(side==0?-POST_GATE:POST_GATE)))<4)return id;}}return -1;}
 void damagePanel(Post p,int id,int amount){if(id<0||id>=p.panels.length||p.panels[id]<=0)return;p.panels[id]=Math.max(0,p.panels[id]-amount);dust(p.x()+(id%2==0?-POST_GATE:POST_GATE),panelY(p,id/2)-12,0xffb68b52,5);if(p.panels[id]==0){brokenWood++;fragments(p.x()+(id%2==0?-POST_GATE:POST_GATE),panelY(p,id/2)-12,WOOD,8);emit(3);}else emit(2);}
 void strikePanel(Unit u){for(Post p:posts)for(int k=0;k<p.stories();k++)if(woodenPanel(p,k))for(int side=0;side<2;side++){float x=p.x()+(side==0?-POST_GATE:POST_GATE);int id=k*2+side;if(p.panels[id]>0&&Math.abs(x-u.x)<33&&Math.abs(panelY(p,k)-u.y)<28&&(x-u.x)*u.face>=-5){damagePanel(p,id,16);return;}}}

 void clear(int i,int j){tile[i][j]=owner[i][j]=hp[i][j]=0;}
 void collapse(){
  boolean[][] supported=new boolean[mapColumns][R];ArrayDeque<Integer> q=new ArrayDeque<>();
  for(int i=0;i<mapColumns;i++)for(int j=0;j<R;j++)if(at(i,j)==EARTH||at(i,j)==STONE){supported[i][j]=true;q.add(i*R+j);}
  int[] dx={1,-1,0,0},dy={0,0,1,-1};
  while(!q.isEmpty()){int a=q.remove(),i=a/R,j=a%R;for(int k=0;k<4;k++){int x=i+dx[k],y=j+dy[k];if(valid(x,y)&&tile[x][y]!=0&&!supported[x][y]){supported[x][y]=true;q.add(x*R+y);}}}
  for(int i=0;i<mapColumns;i++)for(int j=0;j<R;j++)if(tile[i][j]==WOOD&&!supported[i][j]){Debris d=new Debris(i*T+12,j*T+12,tile[i][j]);d.vx=(rng.nextFloat()-.5f)*40;d.spin=(rng.nextFloat()-.5f)*230;debris.add(d);clear(i,j);}
 }
 int count(int team){int n=team==1?1:0;for(Unit u:units)if(u.team==team&&u.hp>0)n++;return n;}
 boolean spawn(int team){if(count(team)>=cap(team))return false;int swords=0,bows=0;for(Unit v:units)if(v.team==team&&v.hp>0){if(v.archer)bows++;else swords++;}Unit u=new Unit(team,false);int mix=team==1?allyMix:enemyMix;u.archer=mix==2||(mix==0&&swords>0&&bows==0);u.hp=u.maxHp();float sx=coreX(team);for(int k=0;k<8&&blocked(sx,floor(sx)-.02f,team);k++)sx-=team*T;placeUnit(u,sx);if(blocked(u.x,u.y,team))return false;
  for(Unit v:units)if(v.team==team&&Math.abs(v.x-u.x)<20&&Math.abs(v.y-u.y)<20)return false;
  u.coins=25;units.add(u);return true;
 }
 void award(Unit u,int coins){if(u!=null)u.coins=Math.min(999,u.coins+coins);}
 void income(Unit u,float dt,int posts){if(u.hp<=0)return;u.incomeRemainder+=dt*(.35f+posts*.55f);int amount=(int)u.incomeRemainder;if(amount>0){u.incomeRemainder-=amount;award(u,amount);}}
 boolean improveUnit(Unit u,boolean announce){int cost=levelCost(u);if(u.hp<=0||u.level>=3||u.coins<cost){if(announce)message(u.level>=3?"Максимальный уровень":"Нужно "+cost+" личного золота");return false;}
  u.coins-=cost;u.level++;u.hp=Math.min(u.maxHp(),u.hp+8);emit(4);if(announce)message("Уровень бойца "+u.level);return true;
 }
 String postProblem(Unit u,Post p){if(u.hp<=0)return "Боец погиб";if(p.ruins)return "Форт разрушен";if(p.team!=u.team)return "Нужен свой форт";if(p.level>=3)return "Макс. уровень";if(Math.abs(u.x-p.x())>POST_HALF+40||Math.abs(u.y-postY(p))>160)return "Подойди ближе";if(enemyNear(u,85))return "Враг рядом";if(u.coins<p.cost())return "Не хватает "+(p.cost()-u.coins)+" золота";return "";}
 boolean improvePost(Unit u,Post p,boolean announce){String problem=postProblem(u,p);if(!problem.isEmpty()){if(announce)message(problem);return false;}
  int cost=p.cost();float oldRoof=roofY(p);u.coins-=cost;p.level++;p.health=Math.min(p.maxHealth(),p.health+100);if(p.level==2){for(int row=3;row<6;row++){Arrays.fill(p.masonry[row],true);Arrays.fill(p.masonryHp[row],100);}Arrays.fill(p.floors[1],true);Arrays.fill(p.floorHp[1],100);}else{for(int row=0;row<6;row++)for(int seg=0;seg<5;seg++)if(p.masonry[row][seg])p.masonryHp[row][seg]=100;}for(Unit v:units)if(v.team==p.team&&Math.abs(v.x-p.x())<POST_HALF-1&&Math.abs(v.y-oldRoof)<3){v.y=roofY(p);v.vy=0;}if(player.team==p.team&&Math.abs(player.x-p.x())<POST_HALF-1&&Math.abs(player.y-oldRoof)<3){player.y=roofY(p);player.vy=0;}p.gate=Math.min(p.maxGate(),p.gate+75);for(int k=0;k<p.panels.length;k++)p.panels[k]=WOOD_HP;award(u,3);emit(4);if(announce)message(p.name+": уровень "+p.level);return true;
 }
 int baseCost(Unit u){return BASE_UPGRADE+50*((u.team==1?blueLevel:redLevel)-1);}
 String baseProblem(Unit u){if(u.hp<=0)return "Боец погиб";if((u.team==1?blueLevel:redLevel)>=3)return "Макс. уровень";if(!nearBase(u))return "Подойди к замку";if(enemyNear(u,90))return "Враг рядом";if(u.coins<baseCost(u))return "Не хватает "+(baseCost(u)-u.coins)+" золота";return "";}
 boolean nearBase(Unit u){return Math.abs(u.x-coreX(u.team))<=180&&Math.abs(u.y-coreY(u.team))<160;}
 Post nearbyOwnPost(Unit u){Post best=null;float d=POST_HALF+40;for(Post p:posts)if(!p.ruins&&p.team==u.team&&Math.abs(u.y-postY(p))<=160&&Math.abs(u.x-p.x())<=d){d=Math.abs(u.x-p.x());best=p;}return best;}
 boolean improveBase(Unit u,boolean announce){int level=u.team==1?blueLevel:redLevel;int cost=baseCost(u);String problem=baseProblem(u);if(!problem.isEmpty()){if(announce)message(problem);return false;}
  u.coins-=cost;if(u.team==1){blueLevel++;blue=Math.min(maxCore(1),blue+75);}else{redLevel++;red=Math.min(maxCore(-1),red+75);}
  for(int i=0;i<mapColumns;i++)for(int j=0;j<R;j++)if(owner[i][j]==u.team&&tile[i][j]==STONE)hp[i][j]+=25;
  emit(4);if(announce)message("Крепость: уровень "+(level+1));return true;
 }
 void improveNearby(){if(player.hp<=0)return;Post p=nearbyOwnPost(player);if(p!=null)improvePost(player,p,true);else improveBase(player,true);}
 boolean canChangeClass(){return player.hp>0&&Math.abs(player.x-coreX(1))<=145&&Math.abs(player.y-coreY(1))<40&&!enemyNear(player,90)&&player.stun<=0&&!player.slamming&&player.dash<=0;}
 boolean changeClass(){if(!canChangeClass())return false;float ratio=player.hp/(float)player.maxHp();player.archer=!player.archer;aimLocked=false;highArc=false;player.hp=Math.max(1,Math.round(ratio*player.maxHp()));player.guard=player.windup=player.attack=player.charge=0;player.charging=player.chargedShot=false;attackHeld=attackQueued=false;player.target=null;message(player.archer?"Класс: лучник":"Класс: рыцарь");return true;}
 boolean startSlam(Unit u){if(u.archer||u.grounded||u.climbing||u.slamming||u.hp<=0||u.stun>0||u.attack>0||u.guard>0)return false;u.slamming=true;u.slamStartY=u.y;u.slamDrop=0;u.windup=0;u.charging=false;u.charge=0;u.vy=Math.max(280,u.vy);u.attack=1.15f;return true;}
 int slamDamage(Unit u){return u.power()+Math.max(-4,Math.min(18,Math.round((u.slamDrop-24)/8)));}
 void slamTarget(Unit u,Unit v){if(v==u||v.team==u.team||v.hp<=0||Math.abs(v.x-u.x)>SLAM_RADIUS||Math.abs(v.y-u.y)>28||!clearStrike(u,v))return;int dir=v.x>=u.x?1:-1;hurt(u,v,slamDamage(u),u.x,dir,false);airHits++;if(v.hp>0&&v.guard<=0){v.vx=dir*95;v.stun=Math.max(v.stun,.24f);}}
 boolean slamStep(Unit u,float dt){if(!u.slamming)return false;u.action="Удар с падения";u.vx*=.94f;u.vy=Math.max(280,u.vy);move(u,dt);if(u.grounded){u.slamDrop=Math.max(0,u.y-u.slamStartY);u.slamming=false;u.slamFlash=.32f;u.attack=Math.max(u.attack,.65f);slams++;if(u==player&&diggable(col(u.x),row(u.y+2)))damage(col(u.x),row(u.y+2),16);else incidentalDamage(u,55);for(Unit v:units)slamTarget(u,v);if(u.team==-1)slamTarget(u,player);dust(u.x,u.y-3,0xfff3cd86,12+Math.min(20,(int)(u.slamDrop/5)));shake=2+Math.min(7,u.slamDrop/20);emit(2);}return true;}
 boolean startSword(Unit u,Unit v){if(u.hp<=0||u.archer||u.stun>0||u.attack>0||u.guard>0||u.windup>0||u.dash>0||u.charging)return false;u.attack=SWORD_CD;u.windup=SWORD_WINDUP;u.target=v;u.action="Замах";return true;}
 void attackPlayer(){if(player.archer){firePlayerBow(false);return;}if(!player.grounded&&startSlam(player))return;startSword(player,null);}
 boolean attackReady(){Unit u=player;return u.hp>0&&u.stun<=0&&u.attack<=0&&u.guard<=0&&!playerGuard&&u.dash<=0&&u.windup<=0&&!u.slamming;}
 void beginPlayerCharge(){if(player.hp<=0)return;attackHeld=true;attackQueued=false;if(attackReady()&&!player.charging){player.charging=true;player.charge=0;}}
 void cancelPlayerCharge(){attackHeld=attackQueued=false;player.charging=false;player.charge=0;}
 void releasePlayerCharge(){Unit u=player;if(!attackHeld&&!u.charging)return;attackHeld=false;if(!u.charging||!attackReady()){u.charging=false;u.charge=0;attackQueued=u.hp>0&&!playerGuard;return;}boolean full=u.charge>=CHARGE_TIME&&u.skillCd<=0;cancelPlayerCharge();if(u.archer){firePlayerBow(full);return;}if(!u.grounded&&startSlam(u))return;if(full)beginDash(u);else startSword(u,null);}
 void consumeAttackBuffer(){if(!attackReady())return;if(attackQueued){attackQueued=false;attackPlayer();}else if(attackHeld&&!player.charging){player.charging=true;player.charge=0;}}
 int[] obstruction(Unit u,int dir){
  int i=col(u.x+dir*(BODY_W+4));int a=row(u.y-BODY_H+2),b=row(u.y-2);
  for(int j=b;j>=a;j--)if(at(i,j)!=0)return new int[]{i,j};return null;
 }
 boolean canJumpOver(Unit u,int dir){float xx=u.x+dir*(BODY_W+T+2);float yy=u.y-2*T-3;return !blocked(u.x,u.y-T,u.team)&&!blocked(u.x,yy,u.team)&&!blocked(xx,yy,u.team);}
 boolean clearStrike(Unit a,Unit b){
  for(Post p:posts)if(!p.ruins&&p.team!=0&&p.gate>0&&(p.team!=a.team||p.team!=b.team))for(int side=0;side<2;side++)if((a.x-gateX(p,side))*(b.x-gateX(p,side))<0)return false;
  for(int k=1;k<5;k++){float t=k/5f;if(at(col(a.x+(b.x-a.x)*t),row(a.y-14+(b.y-a.y)*t))!=0)return false;}return true;
 }
 void hitGate(Post p,int damage){if(p.ruins||p.gate<=0)return;int dealt=Math.min(p.gate,damage);p.gate=Math.max(0,p.gate-damage);hurtPost(p,Math.max(1,dealt/3));p.repairClock=8;emit(2);dust(p.x(),postY(p)-22,0xffd3ae77,5);if(p.gate==0){emit(3);shake=4;dust(p.x(),postY(p)-24,0xffa8784c,18);}}
 boolean inside(Post p,Unit u){return u.hp>0&&Math.abs(u.x-p.x())<POST_HALF-1&&u.y>=roofY(p)-38&&u.y<=Math.max(postY(p)+35,floor(p.x())+6);}
 boolean atFlag(Post p,Unit u){return inside(p,u)&&Math.abs(u.x-p.x())<28&&(Math.abs(u.y-postY(p))<34||Math.abs(u.y-floor(p.x()))<34);}
 void capture(float dt){
  for(Post p:posts){if(p.ruins)continue;p.repairClock=Math.max(0,p.repairClock-dt);
   for(int side=0;side<2;side++){float x=gateX(p,side);boolean near=player.hp>0&&player.team==p.team&&Math.abs(player.x-x)<65;for(Unit u:units)if(u.hp>0&&u.team==p.team&&Math.abs(u.x-x)<65)near=true;float target=p.team==0||p.gate==0||near?1:0;p.gateAnim[side]+=(target-p.gateAnim[side])*Math.min(1,dt*6);}
   int a=0,b=0;boolean flagA=player.team==1&&atFlag(p,player),flagB=false;if(inside(p,player))a++;
   for(Unit u:units)if(inside(p,u)){if(u.team==1){a++;flagA|=atFlag(p,u);}else{b++;flagB|=atFlag(p,u);}}
   int side=a>0&&b==0&&flagA?1:b>0&&a==0&&flagB?-1:0;
   if(side==0||side==p.team||gateBlocks(p,side)){p.progress=Math.max(0,p.progress-dt*.3f);if(p.progress==0)p.capturing=0;continue;}
   if(p.capturing!=side){p.progress=0;p.capturing=side;}p.progress+=dt/p.captureSeconds();
   if(p.progress>=1){p.team=side;p.progress=0;p.capturing=0;if(player.team==side&&inside(p,player))award(player,20);for(Unit u:units)if(u.team==side&&inside(p,u))award(u,20);message(p.name+": захвачен");emit(4);}
  }
 }
 Post objective(int team){Post best=null;for(Post p:posts)if(!p.ruins&&p.team!=team&&(best==null||p.x()*team<best.x()*team))best=p;return best;}
 boolean enemyNear(Unit u,float radius){if(u.team==-1&&player.hp>0&&Math.abs(player.x-u.x)<radius&&Math.abs(player.y-u.y)<55)return true;for(Unit v:units)if(v.hp>0&&v.team!=u.team&&Math.abs(v.x-u.x)<radius&&Math.abs(v.y-u.y)<55)return true;return false;}
 boolean repair(Unit u,float dt){return false;} // Repairs are handled once per outpost, independently of unit actions.
 void repairPosts(float dt){for(Post p:posts)updateRuins(p);} // Ruins and damage are permanent; only upgrades add new defenses.
 void hit(Unit a,Unit b){hurt(a,b,a.power(),a.x,a.face,true);}
 void hurt(Unit a,Unit b,int strength,float origin,int direction,boolean melee){
  if(b.hp<=0)return;boolean facing=(origin-b.x)*b.face>=0;int damage;
  if(b.guard>0&&facing&&b.stun<=0){damage=2;b.parryFlash=.22f;b.flash=.07f;b.guardCd=.85f;dust(b.x+b.face*9,b.y-19,0xffecf4d6,8);award(b,1);
   if(melee&&a.hp>0){parries++;a.stun=PARRY_STUN;a.vx=-direction*PARRY_PUSH;a.vy=Math.min(a.vy,-45);a.windup=0;a.target=null;a.guard=0;a.dash=0;a.slamming=false;a.charging=false;a.charge=0;a.slashFlash=0;a.flash=0;a.attack=Math.max(a.attack,PARRY_STUN);a.action="Оглушён";b.riposte=.95f;b.attack=0;shake=Math.max(shake,2);}
  }
  else{damage=strength;if(b.stun>0&&melee){damage=(int)Math.ceil(strength*1.5f);counterHits++;}b.flash=.14f;b.vx=direction*54;b.vy=Math.min(b.vy,-48);b.guard=0;b.windup=0;b.target=null;b.charging=false;b.charge=0;b.dash=0;b.slamming=false;b.chargedShot=false;dust(b.x,b.y-16,0xffffcf85,6);}
  if(damage>2)bleed(b,direction,damage);b.hp=Math.max(0,b.hp-damage);if(a.team!=b.team)award(a,damage>2?4:1);
  if(b.hp==0){combatDeaths++;if(a.team!=b.team)award(a,18);if(a.team==1&&b.team==-1)kills++;if(b==player){playerRespawn=5;message("Возрождение через 5 секунд");}}
  emit(2);
 }
 Unit nearest(Unit u,float range,float height,boolean requireClear){
  Unit best=null;float dBest=range;
  for(Unit v:units)if(v!=u&&v.team!=u.team&&v.hp>0&&Math.abs(v.y-u.y)<height){float d=Math.abs(v.x-u.x);if(d<dBest&&(!requireClear||clearStrike(u,v))){best=v;dBest=d;}}
  if(u.team==-1&&player.hp>0&&Math.abs(player.y-u.y)<height&&Math.abs(player.x-u.x)<dBest&&(!requireClear||clearStrike(u,player)))best=player;
  return best;
 }
 boolean strikeReach(Unit u,Unit v){return v!=null&&v.hp>0&&(u.grounded?Math.abs(v.x-u.x)<34&&Math.abs(v.y-u.y)<29:Math.hypot(v.x-u.x,v.y-u.y)<=AIR_RADIUS)&&clearStrike(u,v);}
 boolean airSweep(Unit u){boolean found=false;for(Unit v:units)if(v!=u&&v.team!=u.team&&strikeReach(u,v)&&u.stun<=0){hit(u,v);airHits++;found=true;}if(u.team==-1&&strikeReach(u,player)&&u.stun<=0){hit(u,player);airHits++;found=true;}return found;}
 boolean beginDash(Unit u){if(u.hp<=0||u.archer||u.stun>0||u.skillCd>0||u.attack>0||u.guard>0||u.windup>0)return false;u.charging=false;u.charge=0;u.dash=DASH_TIME;u.dashDir=u.face;u.dashVictims.clear();u.skillCd=SKILL_CD;u.skillFlash=.35f;u.attack=1.2f;u.action="Рывок";return true;}
 void dashContact(Unit u,Unit v){if(v==u||v.team==u.team||v.hp<=0||u.stun>0||u.dashVictims.contains(v)||Math.abs(v.x-u.x)>29||Math.abs(v.y-u.y)>35||(v.x-u.x)*u.dashDir<-5||!clearStrike(u,v))return;u.dashVictims.add(v);hurt(u,v,u.power()*2,u.x,u.dashDir,true);chargedHits++;}
 boolean dashStep(Unit u,float dt){if(u.dash<=0)return false;u.dash=Math.max(0,u.dash-dt);u.face=u.dashDir;u.vx=u.dashDir*DASH_SPEED;u.action="Рывок";move(u,dt);for(Unit v:units)dashContact(u,v);if(u.team==-1)dashContact(u,player);if(u.stun>0)return true;if(Math.abs(u.vx)<1){swingAtWorld(u);u.dash=0;}if(u.dash<=0){u.vx=0;u.slashFlash=.18f;}return true;}
 boolean strikeFrontBlock(Unit u){int[] rows={row(u.y-13),row(u.y-BODY_H+3),row(u.y+3)};for(int j:rows)for(float distance=BODY_W+2;distance<=34;distance+=3){int i=col(u.x+u.face*distance);if(i==col(u.x))continue;if(at(i,j)==STONE&&!withinDigDepth(i,j))break;if(at(i,j)==STONE||at(i,j)==WOOD||diggable(i,j)){damage(i,j,at(i,j)==STONE?20:16);excavations++;return true;}}return false;}
 boolean digAhead(Unit u){int i=col(u.x+u.face*(BODY_W+6));int[] rows={row(u.y-13),row(u.y-BODY_H+2),row(u.y+3)};for(int j:rows)if(diggable(i,j)){damage(i,j,16);excavations++;return true;}return false;}
 boolean coreInSiegeReach(Unit u,float reach){float dy=coreY(-u.team)-u.y;return Math.abs(coreX(-u.team)-u.x)<reach&&dy>=-30&&dy<=5*T+8&&u.grounded;}
 void swingAtWorld(Unit u){
  for(Post p:posts)if(gateBlocks(p,u.team)&&gateDistance(p,u.x)<34&&(Math.abs(u.y-postY(p))<80||Math.abs(u.y-floor(p.x()))<80)){hitGate(p,18+3*(u.level-1));award(u,2);return;}
  for(int side=0;side<2;side++){int idx=castleIndex(-u.team);if(castleGates[idx][side]>0&&Math.abs(u.x-castleGateX(-u.team,side))<34&&Math.abs(u.y-coreY(-u.team))<95){castleGates[idx][side]=Math.max(0,castleGates[idx][side]-20);dust(castleGateX(-u.team,side),coreY(-u.team)-30,0xffa7a99d,5);emit(2);return;}}
  if(coreInSiegeReach(u,32)){if(u.team==1)red-=u.power();else blue-=u.power();award(u,3);emit(2);shake=2;return;}
  if(strikeMasonry(u))return;strikeFrontBlock(u);
 }
 void timers(Unit u,float dt){
  u.bombCd=Math.max(0,u.bombCd-dt);u.slamFlash=Math.max(0,u.slamFlash-dt);u.skillFlash=Math.max(0,u.skillFlash-dt);u.skillCd=Math.max(0,u.skillCd-dt);u.shootFlash=Math.max(0,u.shootFlash-dt);u.parryFlash=Math.max(0,u.parryFlash-dt);u.riposte=Math.max(0,u.riposte-dt);u.slashFlash=Math.max(0,u.slashFlash-dt);u.attack=Math.max(0,u.attack-dt);u.flash=Math.max(0,u.flash-dt);u.guard=Math.max(0,u.guard-dt);u.guardCd=Math.max(0,u.guardCd-dt);u.repair=Math.max(0,u.repair-dt);u.choice=Math.max(0,u.choice-dt);u.retreat=Math.max(0,u.retreat-dt);
 }
 boolean stunned(Unit u,float dt){if(u.stun<=0)return false;u.stun=Math.max(0,u.stun-dt);u.action="Оглушён";u.guard=0;u.windup=0;u.target=null;u.charging=false;u.charge=0;u.dash=0;u.slamming=false;move(u,dt);u.vx*=Math.pow(.025,dt);if(u.stun<=0)u.vx=0;return true;}
 void resolveSwing(Unit u,float dt,boolean manual){
  u.windup-=dt;if(u.windup>0)return;u.slashFlash=.18f;Unit v=u.target;u.target=null;
  if(!u.grounded&&!u.archer){u.slamming=true;u.slamStartY=u.y;u.slamDrop=0;u.vy=Math.max(280,u.vy);return;}
  if(manual){v=nearest(u,34,29,true);if(v!=null&&(v.x-u.x)*u.face< -2)v=null;}
  if(strikeReach(u,v)){hit(u,v);if(u.stun<=0)strikeFrontBlock(u);}else if(manual||v==null)swingAtWorld(u);
 }
 boolean scramble(Unit u,int dir,float dt){
  if(dir==0)return false;
  for(Post p:posts)if(gateBlocks(p,u.team)&&gateOverlap(p,u.x+dir*4,u.y)){u.wallDir=0;return false;}
  // Contact is checked against the actual collision grid, not the original terrain height.
  boolean wall=false;int i=col(u.x+dir*(BODY_W+2));
  for(int j=row(u.y-1);j>=row(u.y-BODY_H+1);j--){int t=at(i,j);if(t==EARTH||t==STONE)wall=true;}
  boolean contact=blocked(u.x+dir*2,u.y,u.team);
  if(!wall||!contact){if(u.wallDir==dir&&!blocked(u.x+dir*4,u.y,u.team)){u.x+=dir*4;u.vy=-65;}u.wallDir=0;u.climbing=false;return false;}
  float ny=u.y-125*dt;if(blocked(u.x,ny,u.team)){u.wallDir=0;u.climbing=false;return false;}
  u.wallDir=dir;u.y=ny;u.vx=dir*35;u.vy=-65;u.grounded=false;u.climbing=true;u.walk+=75*dt;climbs++;u.action="Карабкается";return true;
 }
 void walkToward(Unit u,float goal,float speed,float dt){
  int dir=goal>=u.x?1:-1;u.face=dir;u.vx=dir*speed;
  if(scramble(u,dir,dt))return;
  if(u.stuck>1.1f&&u.grounded&&!blocked(u.x,u.y-4,u.team))jump(u);
  int[] o=obstruction(u,dir);
  if(o!=null&&u.grounded){int type=at(o[0],o[1]);if(type==WOOD&&owner[o[0]][o[1]]!=u.team){u.vx=0;startSword(u,null);}
   else if(canJumpOver(u,dir))jump(u);else if(type==EARTH&&diggable(o[0],o[1])&&u.stuck>.65f){if(!u.archer)startSword(u,null);else if(u.attack<=0){u.attack=.82f;launch(u,new float[]{u.x+dir*9,u.y-13,dir*ARROW_SPEED,0});}u.vx=0;}else if(type!=EARTH)u.vx=0;}
  // Only queue while the leading ally is close and is not moving. Never queue inside a duel.
  for(Unit v:units)if(v!=u&&v.team==u.team&&v.hp>0&&Math.abs(v.y-u.y)<19&&(v.x-u.x)*dir>0&&(v.x-u.x)*dir<17&&Math.abs(v.vx)<8&&!enemyNear(u,75)){u.vx=0;break;}
  float old=u.x;move(u,dt);u.stuck=Math.abs(u.x-old)<.15f?u.stuck+dt:0;
 }
 boolean arrowSolid(float x,float y,int team){
  if(x<0||x>=width()||y<0||y>=HEIGHT||at(col(x),row(y))!=0)return true;
  int castle=-team;for(int side=0;side<2;side++)if(castleGates[castleIndex(castle)][side]>0&&Math.abs(x-castleGateX(castle,side))<5&&y>=coreY(castle)-GATE_HEIGHT&&y<=coreY(castle))return true;
  for(Post p:posts){if(gateBlocks(p,team)&&gateDistance(p,x)<5&&y>=postY(p)-GATE_HEIGHT&&y<=postY(p))return true;if(!p.ruins&&p.team!=0&&p.team!=team&&p.gate==0&&Math.abs(x-p.x())<POST_HALF&&y>=postY(p)-36&&y<postY(p)){int seg=segment(p,x),k=(int)((postY(p)-y)/18);if(seg>=0&&seg<5&&k<3&&p.masonry[k][seg])return true;}if(Math.abs(x-p.x())<POST_HALF-1)for(int k=0;k<p.stories();k++)if(floorIntact(p,k,x)&&Math.abs(y-(postY(p)-68-54*k))<1.5f)return true;}
  return false;
 }
 float[] trajectory(Unit u,Unit v){
  float x=u.x+(v.x>=u.x?10:-10),y=u.y-21,dx=v.x-x,dy=v.y-17-y;
  int ai=aiLevel(u);if(Math.abs(dx)<8||Math.abs(dx)>(u==player?480:ai==0?185:ai==2?300:265)||Math.abs(dy)>(u==player?350:ai==0?110:ai==2?190:165))return null;
  // At close range do not lob through a closed gate to hit someone directly behind it.
  for(Post p:posts)if(gateBlocks(p,u.team))for(int side=0;side<2;side++){float gx=gateX(p,side);if((x-gx)*(v.x-gx)<0&&Math.abs(u.x-gx)<55&&Math.abs(v.x-gx)<55&&u.y>postY(p)-57&&v.y>postY(p)-57)return null;}
  float base=Math.max(.22f,Math.abs(dx)/ARROW_SPEED);
  for(float t=base;t<=2.75f;t+=.14f){float vx=dx/t,vy=(dy-.5f*ARROW_G*t*t)/t;if(Math.abs(vy)>440)continue;
   int n=Math.max(2,(int)(t*100));boolean clear=true;
   for(int i=1;i<=n;i++){float q=t*i/n;if(arrowSolid(x+vx*q,y+vy*q+.5f*ARROW_G*q*q,u.team)){clear=false;break;}}
   if(clear)return new float[]{x,y,vx,vy};
  }return null;
 }
 Unit rangedTarget(Unit u){
  Unit best=null;float score=Float.MAX_VALUE;
  for(Unit v:units)if(v.team!=u.team&&v.hp>0){float d=Math.abs(v.x-u.x);if(d<score&&trajectory(u,v)!=null){score=d;best=v;}}
  if(u.team==-1&&player.hp>0&&Math.abs(player.x-u.x)<score&&trajectory(u,player)!=null)best=player;
  return best;
 }
 float[] manualTrajectory(Unit u){float angle=(float)Math.toRadians(u.aimAngle);return new float[]{u.x+u.face*10,u.y-21,u.face*ARROW_SPEED*(float)Math.cos(angle),ARROW_SPEED*(float)Math.sin(angle)};}
 void targetAim(float x,float y){if(!player.archer)return;aimX=x;aimY=y;aimLocked=true;refreshAim();}
 void refreshAim(){Unit u=player;if(!u.archer||!aimLocked)return;float dir=aimX>=u.x?1:-1;u.face=(int)dir;double x=Math.abs(aimX-(u.x+dir*10)),dy=aimY-(u.y-21),v2=ARROW_SPEED*ARROW_SPEED;double disc=v2*v2-ARROW_G*(ARROW_G*x*x-2*dy*v2);double angle=x<3?Math.atan2(dy,Math.max(1,x)):disc>=0?Math.atan((v2-Math.sqrt(disc))/(ARROW_G*Math.max(1,x)))*-1:Math.atan2(dy,Math.max(1,x))-.45;u.aimAngle=(float)Math.max(-89,Math.min(89,Math.toDegrees(angle)));}
 void aimPlayer(float dx,float dy){aimLocked=false;if(!player.archer||Math.hypot(dx,dy)<4)return;if(Math.abs(dx)>2)player.face=dx<0?-1:1;player.aimAngle=(float)Math.max(-89,Math.min(85,Math.toDegrees(Math.atan2(dy,Math.abs(dx)))));}
 void firePlayerBow(boolean full){Unit u=player;if(u.hp<=0||u.stun>0||u.attack>0||u.windup>0||!u.archer)return;if(aimLocked)refreshAim();u.chargedShot=full&&u.skillCd<=0;if(u.chargedShot)u.skillCd=SKILL_CD;u.attack=u.chargedShot?BOW_CHARGED_CD:BOW_CD;launch(u,manualTrajectory(u));}
 void shoot(Unit u,Unit v){
  float[] a=v==null||v.hp<=0?null:trajectory(u,v);if(a==null||arrows.size()>=40){u.chargedShot=false;return;}
  launch(u,a);}
 void launch(Unit u,float[] a){int n=u.chargedShot?3:1;u.chargedShot=false;if(arrows.size()+n>40)return;for(int k=0;k<n;k++){float offset=n==3?(k-1)*4:0;arrows.add(new Arrow(u,a[0],a[1]+offset,a[2],a[3],n==3?Math.max(1,(int)Math.ceil(u.power()*.67f)):u.power()));arrowsFired++;}if(n==3){volleys++;u.skillFlash=.35f;}u.shootFlash=.18f;emit(1);
 }
 boolean arrowUnit(Arrow a,Unit v){
  if(v.hp<=0||v.team==a.shooter.team||Math.abs(a.x-v.x)>BODY_W||a.y<v.y-BODY_H||a.y>v.y)return false;
  // A knight can catch an incoming arrow with a raised shield.
  int dir=a.vx>=0?1:-1;hurt(a.shooter,v,a.strength,a.x-dir*20,dir,false);arrowHits++;return true;
 }
 void arrowImpact(Arrow a){
  int castle=-a.shooter.team;for(int side=0;side<2;side++){int idx=castleIndex(castle);if(castleGates[idx][side]>0&&Math.abs(a.x-castleGateX(castle,side))<5&&a.y>=coreY(castle)-GATE_HEIGHT&&a.y<=coreY(castle)){castleGates[idx][side]=Math.max(0,castleGates[idx][side]-4);return;}}
  int i=col(a.x),j=row(a.y);if(at(i,j)==WOOD||diggable(i,j)){damage(i,j,12);return;}
  for(Post p:posts)if(p.team!=0&&p.team!=a.shooter.team){if(gateBlocks(p,a.shooter.team)&&gateDistance(p,a.x)<5&&a.y>=postY(p)-GATE_HEIGHT&&a.y<=postY(p)){hitGate(p,Math.max(2,a.strength/2));return;}if(!p.ruins&&p.gate==0&&Math.abs(a.x-p.x())<POST_HALF&&a.y>=postY(p)-36&&a.y<postY(p)){int z=segment(p,a.x),k=(int)((postY(p)-a.y)/18);if(z>=0&&z<5&&k<3&&p.masonry[k][z]){hurtPost(p,3);if(p.ruins)return;p.masonryHp[k][z]-=8;if(p.masonryHp[k][z]<=0)breakStone(new StoneCell(p,k,z,a.x,a.y,0));updateRuins(p);return;}}}
 }
 void flyArrows(float dt){
  for(int i=arrows.size()-1;i>=0;i--){Arrow a=arrows.get(i);a.life-=dt;boolean done=a.life<=0;
   int n=Math.max(1,(int)Math.ceil(Math.max(Math.abs(a.vx),Math.abs(a.vy))*dt/2));float h=dt/n;
   for(int k=0;k<n&&!done;k++){a.x+=a.vx*h;a.y+=a.vy*h+.5f*ARROW_G*h*h;a.vy+=ARROW_G*h;
    if(arrowSolid(a.x,a.y,a.shooter.team)){arrowImpact(a);dust(a.x,a.y,0xffbf9d6c,3);done=true;break;}
    for(Unit v:units)if(arrowUnit(a,v)){done=true;break;}
    if(!done&&arrowUnit(a,player))done=true;
    if(!done){int enemy=-a.shooter.team,idx=castleIndex(enemy),side=a.vx>=0?0:1;float cx=coreX(enemy),cy=coreY(enemy);if(castleGates[idx][side]==0&&Math.abs(a.x-cx)<12&&a.y>=cy-39&&a.y<=cy-9){if(enemy==1)blue-=Math.max(2,a.strength/2);else red-=Math.max(2,a.strength/2);award(a.shooter,1);dust(a.x,a.y,0xffd7d7a8,4);done=true;}}
   }
   if(done)arrows.remove(i);
  }
 }
 void archerAI(Unit u,float dt){
  if(u.flash>0){move(u,dt);return;}
  if(u.climbing){Post p=ladderNear(u);if(p!=null&&p.team==u.team&&climb(u,p,dt)){u.action="На стену";return;}}
  if(u.windup>0){u.vx=0;u.windup-=dt;u.action="Прицел";if(u.windup<=0){shoot(u,u.target);u.target=null;}move(u,dt);return;}
  Unit danger=nearest(u,95,65,true);
  if(danger!=null){Post safe=null;float best=220;for(Post p:posts)if(!p.ruins&&p.team==u.team&&floorIntact(p,p.stories()-1,p.x())){float d=Math.abs(u.x-p.x());if(d<best&&u.y>roofY(p)+2){safe=p;best=d;}}if(safe!=null){float ladder=safe.x()+(u.x<safe.x()?-POST_LADDER:POST_LADDER);if(Math.abs(u.x-ladder)<7&&climb(u,safe,dt)){u.action="На стену";return;}if(Math.abs(u.x-ladder)>6){walkToward(u,ladder,96,dt);u.action="Укрытие";return;}}}
  if(danger!=null){u.action="Отход";int away=danger.x>=u.x?-1:1;
   if(!blocked(u.x+away*14,u.y,u.team)&&Math.abs(floor(u.x+away*22)-u.y)<32){walkToward(u,u.x+away*65,100,dt);return;}
  }
  Unit v=rangedTarget(u);
  if(v!=null){u.face=v.x>=u.x?1:-1;u.vx=0;float[] a=trajectory(u,v);u.aimAngle=(float)Math.toDegrees(Math.atan2(a[3],Math.abs(a[2])));
   u.action="Стрельба";if(u.attack<=0&&u.grounded){u.chargedShot=aiLevel(u)>0&&u.skillCd<=0&&Math.abs(v.x-u.x)>75;if(u.chargedShot)u.skillCd=SKILL_CD;u.attack=u.chargedShot?1.30f:aiLevel(u)==0?1.18f:aiLevel(u)==2?.72f:.82f;u.windup=u.chargedShot?CHARGE_TIME:aiLevel(u)==0?.38f:.23f;u.target=v;}move(u,dt);return;}
  if(u.choice<=0){u.choice=1;improveUnit(u,false);if(u.role==HOLD&&u.station!=null)improvePost(u,u.station,false);}
  if(u.role==HOLD&&repair(u,dt)){move(u,dt);return;}
  if(holdPosition(u,dt))return;
  // Prefer a nearby friendly tower with a useful view of advancing enemies.
  Post tower=null;float best=150;
  for(Post p:posts)if(!p.ruins&&p.team==u.team){float d=Math.abs(p.x()-u.x);if(d<best){best=d;tower=p;}}
  if(tower!=null){Unit threat=nearest(u,230,165,false);boolean hold=threat!=null&&Math.abs(threat.x-tower.x())<230;
   if(hold){float ladder=tower.x()-u.team*POST_LADDER;
    if(u.y>roofY(tower)+1){if(Math.abs(u.x-ladder)<5&&climb(u,tower,dt)){u.action="На стену";return;}walkToward(u,ladder,76,dt);return;}
    if(Math.abs(u.x-tower.x())>12){walkToward(u,tower.x(),65,dt);return;}u.vx=0;u.action="Дозор";move(u,dt);return;
   }
  }
  // Archers follow a swordsman rather than compete for the same capture spot.
  Unit lead=null;float far=-Float.MAX_VALUE;for(Unit q:units)if(q.team==u.team&&!q.archer&&q.hp>0&&q.x*u.team>far){far=q.x*u.team;lead=q;}
  if(u.team==1&&player.hp>0&&!player.archer&&player.x>far){lead=player;}
  Post obj=objective(u.team);float goal=obj!=null?obj.x()-u.team*(POST_GATE+20):coreX(-u.team)-u.team*100;
  if(lead!=null)goal=lead.x-u.team*64;
  if(obj==null&&(u.team==1?allyMix:enemyMix)==2){int enemy=-u.team,idx=castleIndex(enemy),side=u.team==1?0:1;float gx=castleGateX(enemy,side);boolean closed=castleGates[idx][side]>0;float target=closed?gx:coreX(enemy);goal=closed?gx-u.team*32:coreX(enemy)-u.team*25;if(Math.abs(u.x-target)<85&&Math.abs(u.y-coreY(enemy))<52&&u.grounded){u.face=target>=u.x?1:-1;u.vx=0;if(u.attack<=0){u.attack=BOW_CD+.18f;launch(u,new float[]{u.x+u.face*10,u.y-21,u.face*ARROW_SPEED,0});}u.action="Обстрел замка";move(u,dt);return;}}
  if(obj!=null&&obj.team!=0&&Math.abs(obj.x()-u.x)<POST_HALF+100&&u.attack<=0&&u.grounded){u.face=obj.x()>=u.x?1:-1;u.vx=0;u.attack=BOW_CD;launch(u,new float[]{u.x+u.face*10,u.y-20,u.face*ARROW_SPEED,0});u.action="Обстрел форта";move(u,dt);return;}
  for(Post p:posts)if(Math.abs(u.x-p.x())<POST_HALF-1&&Math.abs(u.y-roofY(p))<3){goal=p.x()+u.team*(POST_HALF+16);break;}
  if(obj!=null&&(obj.team==0||obj.gate==0)&&Math.abs(obj.x()-u.x)<POST_HALF+35)goal=obj.x();
  if(Math.abs(goal-u.x)<9){u.vx=0;u.action="Поддержка";move(u,dt);return;}
  // No sword attack against structures. If there is no escort, wait for reinforcement.
  for(Post p:posts)if(gateBlocks(p,u.team)&&gateDistance(p,u.x)<26&&Math.abs(u.y-postY(p))<80){u.vx=0;u.action="Обстрел ворот";if(u.attack<=0&&u.grounded){u.face=p.x()>u.x?1:-1;u.attack=BOW_CD+.2f;launch(u,new float[]{u.x+u.face*10,u.y-20,u.face*ARROW_SPEED,0});}move(u,dt);return;}
  u.action="Поддержка";walkToward(u,goal,77,dt);if(u.windup>0&&u.target==null){u.windup=0;u.attack=0;}
 }
 Post frontPost(int team){Post front=null;for(Post p:posts)if(!p.ruins&&p.team==team&&(front==null||p.x()*team>front.x()*team))front=p;return front;}
 boolean threatened(int team,float x,float radius){for(Unit e:units)if(e.hp>0&&e.team!=team&&Math.abs(e.x-x)<radius)return true;return team==-1&&player.hp>0&&Math.abs(player.x-x)<radius;}
 void assignTactics(){
  for(int team:new int[]{1,-1}){ArrayList<Unit> living=new ArrayList<>();for(Unit u:units)if(u.team==team&&u.hp>0)living.add(u);
   for(Unit u:living){u.role=u.archer?SUPPORT:ASSAULT;u.station=null;}
   if(living.size()<2)continue;
   Post front=frontPost(team);boolean danger=threatened(team,coreX(team),230);
   Unit defender=null;
   if(danger){for(Unit u:living)if(!u.archer&&(defender==null||Math.abs(u.x-coreX(team))<Math.abs(defender.x-coreX(team))))defender=u;
    if(defender!=null&&living.size()>=3)defender.role=DEFEND;else defender=null;}
   if(front!=null&&threatened(team,front.x(),220)){Unit sentry=null;for(Unit u:living)if(u!=defender&&u.archer&&(sentry==null||Math.abs(u.x-front.x())<Math.abs(sentry.x-front.x())))sentry=u;
    if(sentry==null&&living.size()>=3&&threatened(team,front.x(),175))for(Unit u:living)if(u!=defender&&(sentry==null||Math.abs(u.x-front.x())<Math.abs(sentry.x-front.x())))sentry=u;
    if(sentry!=null){sentry.role=HOLD;sentry.station=front;}}
   boolean attacker=false;for(Unit u:living)if(!u.archer&&u.role==ASSAULT)attacker=true;
   if(!attacker)for(Unit u:living)if(!u.archer){u.role=ASSAULT;u.station=null;break;}
  }
 }
 boolean holdPosition(Unit u,float dt){
  if(u.role==DEFEND){float goal=coreX(u.team)+u.team*110;if(Math.abs(u.x-goal)>12)walkToward(u,goal,83,dt);else{u.vx=0;u.face=u.team;move(u,dt);}u.action="Охрана базы";return true;}
  Post p=u.station;if(u.role!=HOLD||p==null||p.ruins||p.team!=u.team)return false;
  if(u.archer){float ladder=p.x()-u.team*POST_LADDER;
   if(u.y>roofY(p)+2){if(Math.abs(u.x-ladder)<6&&climb(u,p,dt)){u.action="Подъём на пост";return true;}walkToward(u,ladder,80,dt);}
   else if(Math.abs(u.x-p.x())>10)walkToward(u,p.x(),65,dt);
   else{u.face=u.team;u.vx=0;move(u,dt);}u.action="Дозор";return true;
  }
  float goal=p.x()+u.team*30;if(Math.abs(u.x-goal)>8)walkToward(u,goal,80,dt);else{u.vx=0;u.face=u.team;move(u,dt);}u.action="Оборона форта";return true;
 }
 boolean shopNear(Unit u){if(Math.abs(u.x-coreX(u.team))<145&&Math.abs(u.y-coreY(u.team))<65)return true;for(Post p:posts)if(!p.ruins&&p.team==u.team&&inside(p,u)&&!threatened(u.team,p.x(),65))return true;return false;}
 boolean buyBomb(Unit u){if(u.hp<=0||u.bombs>=BOMB_MAX||!shopNear(u)||u.coins<BOMB_COST)return false;u.coins-=BOMB_COST;u.bombs++;if(u==player)message("Бомба куплена: "+u.bombs);return true;}
 boolean throwBomb(Unit u){if(u.hp<=0||u.bombs<=0||u.bombCd>0||u.stun>0||u.slamming||u.dash>0||bombs.size()>=12)return false;u.bombs--;u.bombCd=2.5f;bombs.add(new Bomb(u));if(u==player)message("Бомба!");emit(1);return true;}
 void ignite(int i,int j){if(at(i,j)!=WOOD)return;for(Fire f:fires)if(f.post==null&&f.i==i&&f.j==j)return;if(fires.size()<60)fires.add(new Fire(i,j));}
 void ignite(Post p,int panel){if(!woodenPanel(p,panel/2)||p.panels[panel]<=0)return;for(Fire f:fires)if(f.post==p&&f.panel==panel)return;if(fires.size()<60)fires.add(new Fire(p,panel));}
 boolean strikeMasonry(Unit u){Post best=null;int row=0,seg=0;float dist=34;
  for(Post p:posts)if(p.team!=0&&p.team!=u.team&&!p.ruins)for(int k=0;k<p.stories()*3;k++)for(int z=0;z<5;z++)if(p.masonry[k][z]){float dx=segmentX(p,z)-u.x,dy=masonryY(p,k)-(u.y-15);float d=(float)Math.hypot(dx,dy);if(dx*u.face>=-3&&d<dist){best=p;row=k;seg=z;dist=d;}}
  for(Post p:posts)if(p.team!=0&&p.team!=u.team&&!p.ruins)for(int k=0;k<p.stories();k++)for(int z=0;z<5;z++)if(p.floors[k][z]){float dx=segmentX(p,z)-u.x,dy=postY(p)-68-54*k-(u.y-15);float d=(float)Math.hypot(dx,dy);if(dx*u.face>=-3&&d<dist){best=p;row=9+k;seg=z;dist=d;}}
  if(best==null){for(Post p:posts)if(!p.ruins&&p.team!=0&&p.team!=u.team&&p.gate==0&&Math.abs(u.x-p.x())<POST_HALF-4&&Math.abs(u.y-postY(p))<80){for(int k=0;k<p.stories()*3&&best==null;k++)for(int z=0;z<5;z++)if(p.masonry[k][z]){best=p;row=k;seg=z;break;}for(int k=0;k<p.stories()&&best==null;k++)for(int z=0;z<5;z++)if(p.floors[k][z]){best=p;row=9+k;seg=z;break;}}}if(best==null)return false;best.repairClock=8;hurtPost(best,12);if(best.ruins)return true;int[][] strength=row>=9?best.floorHp:best.masonryHp;int k=row>=9?row-9:row;strength[k][seg]-=20;float x=segmentX(best,seg),y=row>=9?postY(best)-68-54*k:masonryY(best,row);if(strength[k][seg]<=0)breakStone(new StoneCell(best,row,seg,x,y,0));else dust(x,y,0xffa7a99d,4);updateRuins(best);return true;
 }
 float integrity(Post p){return p.ruins?0:Math.max(0,p.health)/(float)p.maxHealth();}
 float blockIntegrity(Post p){int sum=0;for(int k=0;k<p.stories()*3;k++)for(int z=0;z<5;z++)sum+=Math.max(0,p.masonryHp[k][z]);for(int k=0;k<p.stories();k++)for(int z=0;z<5;z++)sum+=Math.max(0,p.floorHp[k][z]);return sum/(2000f*p.stories());}
 void hurtPost(Post p,int damage){if(p.ruins)return;p.health=Math.max(0,p.health-damage);updateRuins(p);}
 void updateRuins(Post p){if(p.ruins||p.health>0&&blockIntegrity(p)>.2f)return;p.health=0;p.progress=0;p.capturing=0;p.ruins=true;p.gate=0;p.repairClock=8;message(p.name+": уничтожен");for(int k=0;k<9;k++){Arrays.fill(p.masonry[k],false);Arrays.fill(p.masonryHp[k],0);}for(int k=0;k<3;k++){Arrays.fill(p.floors[k],false);Arrays.fill(p.floorHp[k],0);}Arrays.fill(p.panels,0);dust(p.x(),postY(p)-20,0xffa7a99d,20);shake=5;}
 void breakStone(StoneCell c){if(c.p==null){if(at(c.i,c.j)!=STONE||!withinDigDepth(c.i,c.j))return;clear(c.i,c.j);while(ground[c.i]<R-1&&at(c.i,ground[c.i])==0)ground[c.i]++;}
  else if(c.k>=9){c.p.floors[c.k-9][c.seg]=false;c.p.floorHp[c.k-9][c.seg]=0;c.p.repairClock=8;}else{c.p.masonry[c.k][c.seg]=false;c.p.masonryHp[c.k][c.seg]=0;c.p.repairClock=8;if(c.k==0){for(int k=1;k<c.p.stories()*3;k++){c.p.masonry[k][c.seg]=false;c.p.masonryHp[k][c.seg]=0;}for(int k=0;k<c.p.stories();k++){c.p.floors[k][c.seg]=false;c.p.floorHp[k][c.seg]=0;}fragments(c.x,c.y-24,STONE,8);}}
  brokenStone++;fragments(c.x,c.y,STONE,8);dust(c.x,c.y,0xffa7a99d,6);}
 void explode(Bomb b){
  bombsUsed++;blasts.add(new Blast(b.x,b.y));shake=9;emit(3);dust(b.x,b.y,0xffffd18b,28);
  ArrayList<StoneCell> stones=new ArrayList<>();ArrayList<int[]> earth=new ArrayList<>();
  for(int i=col(b.x-BOMB_RADIUS);i<=col(b.x+BOMB_RADIUS);i++)for(int j=row(b.y-BOMB_RADIUS);j<=row(b.y+BOMB_RADIUS);j++){if(!withinDigDepth(i,j))continue;float x=i*T+12,y=j*T+12;double d=Math.hypot(x-b.x,y-b.y);if(d>BOMB_RADIUS)continue;int t=at(i,j);if(t==STONE&&d<=40)stones.add(new StoneCell(i,j,x,y,(float)d));else if(t==EARTH)earth.add(new int[]{i,j});else if(t==WOOD){if(d<36)damage(i,j,48);else{damage(i,j,20);ignite(i,j);}}}
  for(Post p:posts){if(p.ruins||p.team==b.owner.team)continue;float gx=p.x(),gy=postY(p)-25;float dd=Math.min((float)Math.hypot(gx-b.x,gy-b.y),Math.min((float)Math.hypot(gateX(p,0)-b.x,gy-b.y),(float)Math.hypot(gateX(p,1)-b.x,gy-b.y)));if(dd<BOMB_RADIUS&&p.team!=0){hurtPost(p,55);if(!p.ruins&&p.gate>0)hitGate(p,85);}if(p.ruins)continue;
   for(int k=0;k<p.stories()*3;k++)for(int seg=0;seg<5;seg++)if(p.masonry[k][seg]){float x=segmentX(p,seg),y=masonryY(p,k);double d=Math.hypot(x-b.x,y-b.y);if(d<=40)stones.add(new StoneCell(p,k,seg,x,y,(float)d));}
   for(int k=0;k<p.stories();k++){for(int seg=0;seg<5;seg++)if(p.floors[k][seg]){float x=segmentX(p,seg),y=roofY(p)+54*(p.stories()-1-k);double d=Math.hypot(x-b.x,y-b.y);if(d<=40)stones.add(new StoneCell(p,9+k,seg,x,y,(float)d));}}}
  stones.sort(Comparator.comparingDouble(c->c.d));for(int k=0;k<Math.min(2,stones.size());k++)breakStone(stones.get(k));
  // Blast excavates solid earth directly, unlike contact weapons which need an exposed face.
  for(int[] cell:earth){int i=cell[0],j=cell[1];if(at(i,j)!=EARTH)continue;clear(i,j);brokenEarth++;fragments(i*T+12,j*T+9,EARTH,5);}
  for(int i=0;i<mapColumns;i++)while(ground[i]<R-1&&at(i,ground[i])==0)ground[i]++;
  collapse();for(Post p:posts)updateRuins(p);for(Unit v:units)blastUnit(b,v);blastUnit(b,player);
 }
 void blastUnit(Bomb b,Unit v){if(v.hp<=0||v.team==b.owner.team)return;float d=(float)Math.hypot(v.x-b.x,v.y-14-b.y);if(d>=BOMB_RADIUS)return;int dir=v.x>=b.x?1:-1;int amount=Math.max(4,Math.round(34*(1-d/BOMB_RADIUS)));hurt(b.owner,v,amount,b.x,dir,false);if(v.hp>0){v.vx=dir*110;v.vy=-105;}}
 void updateBombs(float dt){
  for(int i=bombs.size()-1;i>=0;i--){Bomb b=bombs.get(i);b.fuse-=dt;b.vy+=GRAVITY*.65f*dt;int n=Math.max(1,(int)Math.ceil(Math.max(Math.abs(b.vx),Math.abs(b.vy))*dt/2));float h=dt/n;for(int j=0;j<n;j++){float nx=b.x+b.vx*h,ny=b.y+b.vy*h;if(arrowSolid(nx,b.y,b.owner.team)){b.vx*=-.25f;}else b.x=nx;if(arrowSolid(b.x,ny,b.owner.team)){b.vy=b.vy>30?-b.vy*.26f:0;b.vx*=.6f;}else b.y=ny;}if(b.fuse<=0){bombs.remove(i);explode(b);}}
  for(int i=blasts.size()-1;i>=0;i--){Blast b=blasts.get(i);b.life-=dt;if(b.life<=0)blasts.remove(i);}
  for(int i=fires.size()-1;i>=0;i--){Fire f=fires.get(i);f.life-=dt;f.tick-=dt;if(f.life<=0||f.post==null&&at(f.i,f.j)!=WOOD||f.post!=null&&f.post.panels[f.panel]<=0){fires.remove(i);continue;}if(f.tick<=0){f.tick=.65f;if(f.post==null)damage(f.i,f.j,8);else damagePanel(f.post,f.panel,8);}}
 }
 boolean castleHealing(Unit u){return u.hp>0&&Math.abs(u.x-coreX(u.team))<70&&Math.abs(u.y-coreY(u.team))<135&&!threatened(u.team,coreX(u.team),90);}
 void healAtPost(Unit u,float dt){
  if(u.hp<=0||u.hp>=u.maxHp()){u.healClock=0;return;}if(castleHealing(u)){u.healClock+=dt;while(u.healClock>=.17f&&u.hp<u.maxHp()){u.healClock-=.17f;u.hp++;healed++;}return;}for(Post p:posts)if(!p.ruins&&p.team==u.team&&inside(p,u)&&!threatened(u.team,p.x(),65)){u.healClock+=dt;while(u.healClock>=.34f&&u.hp<u.maxHp()){u.healClock-=.34f;u.hp++;healed++;}return;}u.healClock=0;
 }
 boolean retreatForHeal(Unit u,float dt){
  if(u.healPost!=null&&(u.healPost.ruins||u.healPost.team!=u.team||threatened(u.team,u.healPost.x(),65)||u.hp>=u.maxHp()*.88f))u.healPost=null;
  if(u.healPost==null&&u.hp<=u.maxHp()*.43f){float best=270;for(Post p:posts)if(!p.ruins&&p.team==u.team&&!threatened(u.team,p.x(),65)){float d=Math.abs(u.x-p.x());if(d<best){best=d;u.healPost=p;}}}
  Post p=u.healPost;if(p==null){if(u.hp<u.maxHp()*.88f&&(castleHealing(u)||u.hp<=u.maxHp()*.43f&&Math.abs(u.x-coreX(u.team))<270&&!threatened(u.team,coreX(u.team),90))){u.charging=false;u.guard=0;if(castleHealing(u)){u.vx=0;move(u,dt);}else walkToward(u,coreX(u.team),95,dt);u.action="Лечение в замке";return true;}return false;}u.charging=false;u.charge=0;u.guard=0;
  if(inside(p,u)){u.vx=0;move(u,dt);u.action="Лечение";return true;}
  walkToward(u,p.x(),95,dt);u.action="Отход на лечение";return true;
 }
 void aiBomb(Unit u){
  if(u.archer||u.role==HOLD||u.role==DEFEND||aiLevel(u)==0)return;
  Post p=objective(u.team);
  if(u.bombs==0&&u.bombCd<=0&&shopNear(u)&&u.coins>=BOMB_COST+5)buyBomb(u);
  if(p==null||p.team==0||p.ruins||u.bombs<=0||u.bombCd>0||u.windup>0||u.charging||u.guard>0||!u.grounded)return;
  float gx=p.x()-u.team*POST_GATE,dist=Math.abs(gx-u.x);
  if(dist<22||dist>105||Math.abs(u.y-postY(p))>70)return;
  u.face=gx>u.x?1:-1;
  if(throwBomb(u)){Bomb q=bombs.get(bombs.size()-1);float target=gx-u.face*8;float t=Math.max(.24f,Math.min(.52f,Math.abs(target-q.x)/155f));q.vx=(target-q.x)/t;q.vy=(postY(p)-18-q.y-.5f*GRAVITY*.65f*t*t)/t;q.fuse=t;u.action="Бомба по форту";}
 }
 void ai(Unit u,float dt){
  timers(u,dt);if(stunned(u,dt))return;if(slamStep(u,dt))return;if(dashStep(u,dt))return;if(u.wallDir!=0&&scramble(u,u.wallDir,dt))return;if(u.windup<=0&&u.flash<=0&&retreatForHeal(u,dt))return;aiBomb(u);if(!u.archer&&u.climbing){Post p=ladderNear(u);if(p!=null&&p.gate==0&&p.team!=u.team&&climb(u,p,dt)){u.action="Штурм стены";return;}}if(u.archer){archerAI(u,dt);return;}if(u.windup>0){u.action="Удар";u.vx=0;resolveSwing(u,dt,false);move(u,dt);return;}
  if(u.flash>0){move(u,dt);return;}
  if(aiLevel(u)>0&&u.guardCd<=0&&u.grounded){for(Arrow a:arrows)if(a.shooter.team!=u.team&&Math.abs(a.x-u.x)<52&&Math.abs(a.y-(u.y-16))<15&&(u.x-a.x)*a.vx>0){u.face=a.x>=u.x?1:-1;u.guard=.34f;u.guardCd=aiLevel(u)==2?.75f:1.05f;break;}}
  if(u.guard>0&&u.parryFlash<=0){u.charging=false;u.charge=0;u.action="Щит";u.vx=0;move(u,dt);return;}
  if(u.riposte>0&&u.parryFlash<=0)u.guard=0;
  // An enemy can be approached from far outside sword reach; the old AI stopped at the flag first.
  Unit target=nearest(u,u.role==HOLD?85:u.role==DEFEND?105:190,65,true);
  if(target==null&&u.role==ASSAULT){Unit high=nearest(u,210,220,false);if(high!=null&&high.archer&&high.y<u.y-30){for(Post p:posts)if(inside(p,high)&&!gateBlocks(p,u.team)&&Math.abs(u.x-p.x())<210){float ladder=p.x()+(u.x<p.x()?-POST_LADDER:POST_LADDER);if(Math.abs(u.x-ladder)<7&&climb(u,p,dt)){u.action="Штурм стены";return;}walkToward(u,ladder,90,dt);return;}}}
  if(target!=null&&u.role==HOLD&&u.station!=null&&Math.abs(target.x-u.station.x())>POST_HALF+55)target=null;
  if(target!=null&&u.role==DEFEND&&Math.abs(target.x-coreX(u.team))>235)target=null;
  if(target!=null){
   float distance=Math.abs(target.x-u.x);int dir=target.x>=u.x?1:-1;u.face=dir;
   if(u.charging){if(target.guard>0||distance>100||u.role==DEFEND&&Math.abs(u.x-coreX(u.team))>190){u.charging=false;u.charge=0;}else{u.charge+=dt;u.vx=0;if(u.charge>=CHARGE_TIME)beginDash(u);move(u,dt);return;}}
   if(aiLevel(u)>0&&u.skillCd<=0&&u.attack<=0&&u.guard<=0&&u.grounded&&distance>=42&&distance<=76&&Math.abs(u.y-target.y)<22&&target.guard<=0&&target.stun<=0){u.charging=true;u.charge=0;u.vx=0;move(u,dt);return;}
   if(!u.grounded&&u.vy>=0&&Math.abs(u.x-target.x)<SLAM_RADIUS&&target.y>=u.y&&startSlam(u)){slamStep(u,dt);return;}
   if(strikeReach(u,target)){
    u.action="Бой";u.vx=0;
    if(aiLevel(u)>0&&(target.windup>0||target.dash>0||target.charging&&target.charge>.42f)&&(target.target==u||target==player||target.dash>0||target.charging)&&u.guardCd<=0&&u.grounded&&u.riposte<=0){u.guard=.31f;u.guardCd=1.05f;}
    if(u.guard>0){u.action="Щит";move(u,dt);return;}
    if(u.attack<=0){if(startSword(u,target)){if(aiLevel(u)==0)u.attack+=.28f;else if(aiLevel(u)==2)u.attack-=.08f;}}
    else if(u.attack<.32f&&u.riposte<=0&&distance<22&&u.grounded&&u.choice<=0){u.choice=.55f;if(rng.nextFloat()<.42f)u.retreat=.12f;}
    if(u.retreat>0&&u.windup<=0)u.vx=-dir*58;
    move(u,dt);return;
   }
   u.action="Сближение";walkToward(u,target.x,87,dt);return;
  }
  u.charging=false;u.charge=0;
  // If a gate separates enemies, break it instead of waiting for capture.
  Post obj=objective(u.team);float goal=obj!=null?obj.x():coreX(-u.team);
  if(obj!=null&&obj.gate==0&&Math.abs(obj.x()-u.x)<POST_HALF+35){
   boolean roofEnemy=false;for(Unit v:units)if(v.team!=u.team&&inside(obj,v)&&v.y<postY(obj)-45)roofEnemy=true;
   if(u.team==-1&&inside(obj,player)&&player.y<postY(obj)-45)roofEnemy=true;
   if(roofEnemy&&u.y>roofY(obj)+3){float ladder=obj.x()-u.team*POST_LADDER;if(Math.abs(u.x-ladder)<6&&climb(u,obj,dt)){u.action="Штурм стены";return;}walkToward(u,ladder,80,dt);return;}
  }
  if(obj!=null&&gateBlocks(obj,u.team)&&gateDistance(obj,u.x)<32&&(Math.abs(u.y-postY(obj))<60||Math.abs(u.y-floor(obj.x()))<60)){
   u.face=obj.x()>=u.x?1:-1;u.action="Штурм";u.vx=0;startSword(u,null);move(u,dt);return;
  }
  if(u.repair>0||repair(u,dt)){u.action="Ремонт";u.vx=0;move(u,dt);return;}
  if(u.choice<=0){u.choice=1.0f;improveUnit(u,false);for(Post p:posts)if(p.team==u.team&&p.gate>0&&improvePost(u,p,false))break;}
  if(holdPosition(u,dt))return;
  for(Post p:posts)if(Math.abs(u.x-p.x())<POST_HALF-1&&Math.abs(u.y-roofY(p))<3){goal=p.x()+u.team*(POST_HALF+16);break;}
  if(obj!=null&&!obj.ruins&&Math.abs(goal-obj.x())<1&&Math.abs(goal-u.x)<8&&Math.abs(u.y-postY(obj))<34){u.action="Захват форта";u.vx=0;move(u,dt);return;}
  if(obj==null&&Math.abs(goal-coreX(-u.team))<1&&coreInSiegeReach(u,28)){u.action="Штурм";u.face=goal>=u.x?1:-1;u.vx=0;startSword(u,null);move(u,dt);return;}
  if(obj==null&&castleGateDistance(-u.team,u.x)<32){int idx=castleIndex(-u.team);for(int side=0;side<2;side++)if(castleGates[idx][side]>0&&Math.abs(u.x-castleGateX(-u.team,side))<32){u.action="Штурм ворот";u.face=goal>=u.x?1:-1;u.vx=0;startSword(u,null);move(u,dt);return;}}
  u.action="Марш";walkToward(u,goal,84,dt);
 }
 // A short automatic hop for a single terrain step, not a gate or wall.
 boolean assistStep(Unit u,int dir){
  if(dir==0||!u.grounded||u.stun>0||u.dash>0||u.slamming||u.guard>0)return false;
  float front=u.x+dir*(BODY_W+2);
  if(!blocked(u.x+dir*2,u.y,u.team))return false;
  int i=col(front);if(i<0||i>=mapColumns)return false;
  float rise=u.y-floor(front);
  if(rise<2||rise>T+.1f)return false;
  int material=at(i,ground[i]);if(material!=EARTH&&material!=STONE)return false;
  float yy=u.y-rise-3;
  for(float d=0;d<=rise+3;d+=2)if(blocked(u.x,u.y-d,u.team))return false;
  if(blocked(u.x,yy,u.team)||blocked(u.x+dir*(BODY_W+4),yy,u.team))return false;
  u.vy=-(float)Math.sqrt(2*GRAVITY*(rise+8));u.grounded=false;return true;
 }
 void playerStep(float dt,int direction,boolean jumping){
  if(player.hp<=0){cancelPlayerCharge();playerRespawn-=dt;if(playerRespawn<=0){aimLocked=false;placeUnit(player,coreX(1));player.hp=player.maxHp();message("Снова в бой!");}return;}
  timers(player,dt);if(stunned(player,dt))return;if(slamStep(player,dt))return;if(dashStep(player,dt))return;if(player.windup>0)resolveSwing(player,dt,true);if(slamStep(player,dt))return;if(player.stun>0)return;
  if(playerGuard&&!player.archer&&player.windup<=0){cancelPlayerCharge();player.guard=.10f;}else player.guard=0;
  if(player.riposte>0&&playerAttack&&!playerGuard)player.guard=0;
  consumeAttackBuffer();if(player.charging)player.charge=Math.min(CHARGE_TIME,player.charge+dt);
  if(player.archer&&aimLocked)refreshAim();
  if(playerAttack&&player.attack<=0&&player.guard<=0&&!player.charging)attackPlayer();
  if(player.flash>0&&player.parryFlash<=0){move(player,dt);return;}
  player.vx=direction*(player.guard>0?55:player.charging?60:player.windup>0?65:142);if(direction!=0&&!(player.archer&&(player.charging||aimLocked)))player.face=direction;
  Post ladder=jumping?ladderNear(player):null;if(ladder==null||!climb(player,ladder,dt)){if(jumping&&scramble(player,direction,dt))return;if(jumping)jump(player);else assistStep(player,direction);move(player,dt);}
 }
 void step(float dt,int direction,boolean jumping){
  if(outcome!=0)return;time+=dt;noticeTime-=dt;shake=Math.max(0,shake-dt*18);int a=0,b=0;for(Post p:posts){if(!p.ruins&&p.team==1)a++;if(!p.ruins&&p.team==-1)b++;}income(player,dt,a);for(Unit u:units)income(u,dt,u.team==1?a:b);
  playerStep(dt,direction,jumping);for(int t:new int[]{1,-1})for(int side=0;side<2;side++){int idx=castleIndex(t);float gx=castleGateX(t,side);boolean near=player.hp>0&&player.team==t&&Math.abs(player.x-gx)<70;for(Unit u:units)if(u.hp>0&&u.team==t&&Math.abs(u.x-gx)<70)near=true;float target=near||castleGates[idx][side]==0?1:0;castleGateAnim[idx][side]+=(target-castleGateAnim[idx][side])*Math.min(1,dt*6);}
  allyClock-=dt;enemyClock-=dt;
  if(allyClock<=0){spawn(1);allyClock=6.5f;}
  if(enemyClock<=0){if(spawn(-1))wave++;enemyClock=6.5f;}
  baseDecision-=dt;if(baseDecision<=0){baseDecision=8;for(Unit u:units)if(u.hp>0&&Math.abs(u.x-coreX(u.team))<180){if(improveBase(u,false))break;}}
  tacticsClock-=dt;if(tacticsClock<=0){tacticsClock=2;assignTactics();}
  for(Unit u:units)if(u.hp>0)ai(u,dt);flyArrows(dt);updateBombs(dt);capture(dt);repairPosts(dt);healAtPost(player,dt);for(Unit u:units)healAtPost(u,dt);
  for(int i=units.size()-1;i>=0;i--){Unit u=units.get(i);if(u.hp<=0){dust(u.x,u.y-12,u.team==1?0xff8bc5ff:0xffd76d59,12);units.remove(i);}}
  for(int i=debris.size()-1;i>=0;i--){Debris d=debris.get(i);d.life-=dt;d.vy+=GRAVITY*dt;d.x+=d.vx*dt;d.y+=d.vy*dt;d.angle+=d.spin*dt;boolean hit=at(col(d.x),row(d.y+10))!=0||d.y+10>=HEIGHT;
   if(hit||d.life<=0){if(hit){fragments(d.x,d.y-10,d.type,7);dust(d.x,d.y,0xffad9e84,8);shake=Math.max(shake,2);for(Unit u:units)if(Math.abs(u.x-d.x)<21&&Math.abs(u.y-d.y)<32){u.hp=Math.max(0,u.hp-10);u.flash=.2f;}}debris.remove(i);}}
  updateRubble(dt);
  updateBlood(dt);
  for(int i=sparks.size()-1;i>=0;i--){Spark p=sparks.get(i);p.life-=dt;p.vy+=420*dt;p.x+=p.vx*dt;p.y+=p.vy*dt;if(p.life<=0)sparks.remove(i);}
  if(blue<=0||red<=0){outcome=blue<=0?-1:1;emit(outcome==1?5:6);}
 }
 // Executable deterministic regression checks, independent of Android.
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  BattleWorld w=new BattleWorld();check(w.ground[15]<w.ground[10]&&w.ground[31]>w.ground[10],"terrain");
  check(!w.blocked(w.player.x,w.player.y),"spawn");
  float start=w.player.x;for(int i=0;i<180;i++)w.step(1f/60,1,true);check(w.player.x>start+150,"player jump");
  w.reset();int i=20,j=w.ground[20]-1;w.put(i,j,WOOD,1);w.put(i,j-1,WOOD,1);w.damage(i,j,100);check(w.at(i,j-1)==0&&!w.debris.isEmpty(),"collapse");
  w.reset();Post p=w.posts.get(0);p.team=-1;for(int side=0;side<2;side++)check(w.blocked(w.gateX(p,side),w.postY(p)-.02f,1),"hostile gate");p.team=1;for(int side=0;side<2;side++)check(!w.blocked(w.gateX(p,side),w.postY(p)-.02f,1)&&w.blocked(w.gateX(p,side),w.postY(p)-.02f,-1),"team gates");
  p.team=-1;w.hitGate(p,GATE_MAX);w.placeUnit(w.player,p.x());w.capture(12f);check(p.team==1,"breached fort can be recaptured");
  Unit u=new Unit(1,false),v=new Unit(-1,false);u.x=10;v.x=25;u.face=1;v.face=-1;v.guard=1;w.hit(u,v);check(v.hp==58&&u.stun==PARRY_STUN&&u.vx<0&&v.attack==0,"shield parries, pushes and stuns attacker");check(!w.startSword(u,v),"stunned cannot attack");v.guard=0;w.hit(v,u);check(u.hp==42&&w.counterHits==1,"counterattack deals 150 percent");u.stun=0;v.stun=0;w.hit(u,v);check(v.hp==46&&u.coins>0,"normal damage and rewards");
  w.reset();p=w.posts.get(0);p.gate=0;p.team=1;w.placeUnit(u,p.x()-25);w.units.add(u);float cash=w.player.coins;p.repairClock=0;w.repairPosts(20);check(p.gate==0&&w.player.coins==cash,"no automatic repairs");
  w.reset();u=new Unit(1,false);v=new Unit(-1,false);p=w.posts.get(1);p.gate=0;w.placeUnit(u,p.x()-21);w.placeUnit(v,p.x()+21);w.units.add(u);w.units.add(v);w.allyClock=w.enemyClock=999;for(int n=0;n<1800;n++)w.step(1f/60,0,false);check(u.hp==0||v.hp==0,"contested outpost must resolve by combat");
  w.reset();p=w.posts.get(0);p.team=1;w.player.coins=300;w.placeUnit(w.player,p.x()-25);check(w.improvePost(w.player,p,false)&&p.level==2&&p.maxGate()==225,"post upgrades");w.player.coins=50;check(w.improveUnit(w.player,false)&&w.player.level==2&&w.player.maxHp()==68,"unit upgrades");w.placeUnit(w.player,w.coreX(1));w.player.coins=150;check(w.improveBase(w.player,false)&&w.maxCore(1)==375,"base upgrades");
  w.reset();w.allyClock=w.enemyClock=999;v=new Unit(-1,false);w.placeUnit(v,w.player.x+25);w.units.add(v);w.playerAttack=true;for(int n=0;n<50;n++)w.step(1f/60,0,false);check(v.hp<60,"player attack");
  w.reset();w.allyClock=999;w.enemyClock=999;w.spawn(1);for(int n=0;n<14400;n++)w.step(1f/60,0,false);System.out.println("Solo siege: posts="+w.posts.get(0).team+","+w.posts.get(1).team+" red="+w.red+" bombs="+w.bombsUsed);for(Unit q:w.units)System.out.println("Solo soldier x="+q.x+" y="+q.y+" action="+q.action+" stuck="+q.stuck);check(w.posts.get(0).team==1&&w.posts.get(1).team==1&&w.posts.get(2).team==1&&w.red<300,"AI captures neutral forts and attacks core");
  w.reset();for(int n=0;n<10800;n++){w.step(1f/60,0,false);check(w.count(1)<=ARMY_CAP&&w.count(-1)<=ARMY_CAP,"army cap");}System.out.println("Full match: time="+w.time+" kills blue="+w.kills+" total deaths="+w.combatDeaths+" posts="+w.posts.get(0).team+","+w.posts.get(1).team);for(Unit soldier:w.units)System.out.println("unit "+soldier.team+" x="+soldier.x+" y="+soldier.y+" hp="+soldier.hp+" action="+soldier.action);check(w.combatDeaths>0,"full match has combat deaths on either team");
  w.reset();w.allyClock=w.enemyClock=999;Unit bow=new Unit(1,false);bow.archer=true;bow.hp=bow.maxHp();Unit dummy=new Unit(-1,false);w.placeUnit(bow,240);w.placeUnit(dummy,310);w.units.add(bow);w.units.add(dummy);check(bow.maxHp()==42,"archer health");check(w.trajectory(bow,dummy)!=null,"clear arrow trajectory");w.shoot(bow,dummy);for(int n=0;n<60;n++)w.flyArrows(1f/60);check(dummy.hp<60&&w.arrowHits==1,"arrow flight and damage");
  w.reset();w.placeUnit(bow,240);w.placeUnit(dummy,310);dummy.hp=60;dummy.face=-1;dummy.guard=2;w.units.add(dummy);w.shoot(bow,dummy);for(int n=0;n<60;n++)w.flyArrows(1f/60);check(dummy.hp==58&&bow.stun==0,"front shield blocks arrow without remote stun");
  w.reset();Post gate=w.posts.get(0);gate.team=-1;w.placeUnit(bow,w.gateX(gate,0)-30);w.placeUnit(dummy,w.gateX(gate,0)+30);check(w.trajectory(bow,dummy)==null,"closed gate stops arrow");check(w.arrowSolid(w.gateX(gate,0),w.postY(gate)-20,1),"physical gate blocks projectile");
  w.reset();w.allyClock=w.enemyClock=999;check(w.spawn(1),"first sword");w.units.get(0).x+=50;check(w.spawn(1)&&w.units.get(1).archer,"mixed army");
  w.reset();w.allyClock=w.enemyClock=999;Unit test=w.player;check(w.startSword(test,null),"first swing");check(!w.startSword(test,null),"cooldown prevents spam");for(int n=0;n<36;n++)w.step(1f/60,0,false);check(!w.startSword(test,null),"cooldown persists after strike");for(int n=0;n<20;n++)w.step(1f/60,0,false);check(w.startSword(test,null),"cooldown ends");
  w.reset();test=w.player;Unit defender=new Unit(-1,false);w.placeUnit(defender,test.x+18);defender.face=-1;defender.guard=1;w.hit(test,defender);float px=test.x;w.playerAttack=w.playerGuard=true;for(int n=0;n<20;n++)w.playerStep(1f/60,1,true);check(test.x<px&&test.stun>0&&test.windup==0&&test.guard==0,"player stun overrides held input and recoils");
  w.reset();p=w.posts.get(0);p.team=-1;check(w.blocked(w.gateX(p,0),w.roofY(p)-100,1),"cannot jump over closed hostile fort");check(!w.climb(w.player,p,.016f),"no hostile ladders");p.gate=0;check(!w.blocked(w.gateX(p,0),w.roofY(p)-100,1),"breach opens route");p.team=1;w.player.coins=300;w.placeUnit(w.player,p.x()-25);float roof=w.roofY(p);check(w.improvePost(w.player,p,false)&&w.roofY(p)==roof-54,"second floor");check(w.improvePost(w.player,p,false)&&w.roofY(p)==roof-54,"third tier retains two floors");check(w.platformContact(p.x(),roof-1,roof+1)==roof,"intermediate floor remains walkable");
  w.reset();w.allyClock=w.enemyClock=999;test=w.player;w.placeUnit(test,275);test.grounded=false;test.y-=25;Unit e1=new Unit(-1,false),e2=new Unit(-1,false);w.placeUnit(e1,250);w.placeUnit(e2,300);w.units.add(e1);w.units.add(e2);check(w.airSweep(test)&&e1.hp==48&&e2.hp==48,"air sweep hits both sides");
  w.reset();test=w.player;w.placeUnit(test,250);e1=new Unit(-1,false);w.placeUnit(e1,280);w.units.add(e1);w.beginPlayerCharge();test.charge=CHARGE_TIME;w.releasePlayerCharge();check(test.dash>0&&test.skillCd>0,"hold release charge");for(int n=0;n<20;n++)w.dashStep(test,1f/60);check(e1.hp==36&&w.chargedHits==1,"dash hits once at double damage");
  w.reset();w.placeUnit(bow,240);w.placeUnit(dummy,310);dummy.hp=60;w.units.add(dummy);bow.chargedShot=true;w.shoot(bow,dummy);check(w.arrows.size()==3&&w.volleys==1&&w.arrows.get(0).vx==w.arrows.get(2).vx,"three parallel arrows");for(int n=0;n<60;n++)w.flyArrows(1f/60);check(dummy.hp<60,"volley damage");
  w.reset();check(w.canChangeClass()&&w.changeClass()&&w.player.archer&&w.player.hp==42,"base class switch");w.player.face=1;w.firePlayerBow(false);check(w.arrows.size()==1,"manual archer fires without target");w.player.attack=0;w.firePlayerBow(true);check(w.arrows.size()==4,"manual triple shot");w.placeUnit(w.player,900);check(!w.changeClass(),"class locked outside base");
  w.reset();test=w.player;w.placeUnit(test,275);test.y-=48;test.grounded=false;test.vy=0;e1=new Unit(-1,false);w.placeUnit(e1,260);e2=new Unit(-1,false);w.placeUnit(e2,300);w.units.add(e1);w.units.add(e2);check(w.startSlam(test),"air attack starts fall");check(e1.hp==60,"no damage before landing");for(int n=0;n<40;n++)w.slamStep(test,1f/60);check(w.slams==1&&e1.hp==60-w.slamDamage(test)&&e2.hp==60-w.slamDamage(test),"landing hits radius once");
  w.reset();p=w.posts.get(0);p.team=-1;w.placeUnit(w.player,p.x()-POST_LADDER);check(w.ladderNear(w.player)==null&&!w.climb(w.player,p,.016f)&&w.platformContact(p.x()-POST_LADDER,w.roofY(p)-1,w.roofY(p)+1,1)==Float.POSITIVE_INFINITY,"hostile ladder and roof denied");p.gate=0;check(w.ladderNear(w.player)==p,"breached ladder available");
  w.reset();p=w.posts.get(0);p.team=1;Unit assault=new Unit(1,false),watch=new Unit(1,false);watch.archer=true;w.placeUnit(assault,p.x()+80);w.placeUnit(watch,p.x()-POST_LADDER);w.units.add(assault);w.units.add(watch);w.assignTactics();check(assault.role==ASSAULT&&watch.role==SUPPORT&&watch.station==null,"no permanent archer garrison without enemy threat");p.team=-1;w.assignTactics();check(watch.role==SUPPORT&&watch.station==null,"lost fort releases garrison");Unit reserve=new Unit(1,false),invader=new Unit(-1,false);w.placeUnit(reserve,270);w.placeUnit(invader,300);w.units.add(reserve);w.units.add(invader);w.assignTactics();check(reserve.role==DEFEND&&assault.role==ASSAULT,"base threatened activates a defender but keeps an attacker");
  w.reset();int bx=33,by=w.ground[bx]-1;w.put(bx,by,WOOD,1);w.damage(bx,by,16);w.damage(bx,by,16);check(w.at(bx,by)==WOOD&&w.hp[bx][by]==16,"wood needs multiple hits");w.damage(bx,by,16);check(w.at(bx,by)==0,"third sword hit breaks wood");w.put(bx,by,STONE,1);for(int n=0;n<4;n++)w.damage(bx,by,20);check(w.at(bx,by)==STONE&&w.hp[bx][by]==20,"stone survives four sword hits");w.damage(bx,by,20);check(w.at(bx,by)==0,"fifth hit breaks stone");w.clear(bx,by);int gy=w.ground[bx];w.damage(bx,gy,16);check(w.at(bx,gy)==EARTH&&w.hp[bx][gy]==16,"earth survives first hit");w.damage(bx,gy,16);check(w.at(bx,gy)==0&&w.ground[bx]==gy+1,"earth breaks in two hits");w.damage(bx,gy+1,32);w.damage(bx,gy+2,32);check(w.ground[bx]==gy+3,"no two-block depth cap");while(w.diggable(bx,w.ground[bx]))w.damage(bx,w.ground[bx],32);check(w.ground[bx]==w.originalGround[bx]+DIG_LIMIT,"four block depth cap");check(!w.rubble.isEmpty(),"physical rubble emitted");for(int n=0;n<240;n++)w.updateRubble(1f/60);check(w.rubble.stream().anyMatch(d->d.settled),"rubble remains after settling");
  w.reset();p=w.posts.get(0);p.team=-1;p.gate=0;w.placeUnit(w.player,p.x());Unit roofGuard=new Unit(-1,false);w.placeUnit(roofGuard,p.x());roofGuard.y=w.roofY(p);w.units.add(roofGuard);w.capture(10);check(p.team==-1,"roof defender prevents capture");roofGuard.hp=0;w.capture(3);check(p.team==-1,"owned fort requires longer capture");w.capture(3);check(p.team==1,"capture after defenders defeated");check(!w.woodenPanel(p,0),"no wooden parapets");for(int k=0;k<3;k++)for(int z=0;z<5;z++){p.masonryHp[k][z]=0;p.masonry[k][z]=false;}for(int z=0;z<2;z++){p.floorHp[0][z]=0;p.floors[0][z]=false;}w.updateRuins(p);check(p.ruins&&p.gate==0,"collapse at twenty percent remaining");
  w.reset();w.changeClass();w.aimPlayer(-100,-100);w.firePlayerBow(false);check(w.arrows.get(0).vx<0&&w.arrows.get(0).vy<0,"manual aimed arrow follows selected direction");
  w.reset();w.placeUnit(bow,240);int wx=11,wy=w.ground[wx]-1;w.put(wx,wy,WOOD,-1);Arrow impact=new Arrow(bow,wx*T+12,wy*T+12,100,0,9);for(int n=0;n<3;n++)w.arrowImpact(impact);check(w.at(wx,wy)==WOOD,"three arrows do not break wood");w.arrowImpact(impact);check(w.at(wx,wy)==0,"four arrows break wood");
  w.reset();p=w.posts.get(0);int pi=p.col+7,pg=w.ground[pi];w.damage(pi,pg,999);check(w.at(pi,pg)==0,"earth beyond stone approaches can be dug");int tunnel=30,ty=w.ground[tunnel];w.damage(tunnel,ty,32);w.damage(tunnel,ty+1,32);w.damage(tunnel+1,ty+1,32);check(w.at(tunnel+1,ty+1)==0&&w.at(tunnel+1,ty)==EARTH,"side excavation makes roofed tunnel");
  w.reset();int pit=30;for(int k=0;k<5;k++)w.damage(pit,w.ground[pit],32);Unit crawler=new Unit(1,false);w.placeUnit(crawler,pit*T+12);float target=(pit+1)*T+12;for(int n=0;n<240;n++)w.walkToward(crawler,target,84,1f/60);check(crawler.x>pit*T+T&&w.climbs>0,"AI exits deep pit using wall climb");Unit climber=new Unit(-1,false);climber.archer=true;w.placeUnit(climber,pit*T+12);for(int n=0;n<360;n++)w.walkToward(climber,(pit-1)*T+12,84,1f/60);check(climber.x<pit*T,"archer escapes deep pit in opposite direction");
  w.reset();w.changeClass();w.targetAim(w.player.x+140,w.player.y-17);float[] aim=w.manualTrajectory(w.player);float flight=(w.aimX-aim[0])/aim[2];check(Math.abs(aim[1]+aim[3]*flight+.5f*ARROW_G*flight*flight-w.aimY)<2,"target aim ballistic solution");
  w.reset();p=w.posts.get(0);p.team=1;p.gate=0;w.placeUnit(w.player,p.x());w.player.hp=20;for(int n=0;n<180;n++)w.healAtPost(w.player,1f/60);check(w.player.hp>=28&&w.player.hp<60,"friendly fort heals gradually");Unit patient=new Unit(1,false);patient.archer=true;w.placeUnit(patient,p.x()-110);patient.hp=12;check(w.retreatForHeal(patient,1f/60)&&patient.healPost==p,"wounded archer seeks healing post");p.team=-1;check(!w.retreatForHeal(patient,1f/60),"lost post no longer heals");
  w.reset();float money=w.player.coins;check(w.buyBomb(w.player)&&w.player.coins==money-BOMB_COST&&w.player.bombs==1,"purchase deducts gold");check(w.throwBomb(w.player)&&w.player.bombs==0&&w.bombs.size()==1,"knight can throw");for(int n=0;n<100;n++)w.updateBombs(1f/60);check(w.bombsUsed==1,"bomb detonates after flight");w.reset();w.changeClass();check(w.buyBomb(w.player)&&w.throwBomb(w.player),"archer can buy and throw");
  w.reset();p=w.posts.get(0);p.team=-1;Bomb bmb=new Bomb(w.player);bmb.x=p.x();bmb.y=w.postY(p)-12;int before=w.brokenStone;w.explode(bmb);check(w.brokenStone-before>0&&w.brokenStone-before<=2,"bomb removes at most two stone blocks");check(p.gate<GATE_MAX,"blast damages stone fort gate");
  w.reset();int ci=30,cj=w.ground[ci]-1;w.put(ci,cj+1,STONE,1);w.put(ci,cj,WOOD,1);bmb=new Bomb(w.player);bmb.x=ci*T+12-47;bmb.y=cj*T+12;w.explode(bmb);check(w.at(ci,cj)==WOOD&&!w.fires.isEmpty(),"outer blast ignites surviving wood");for(int n=0;n<200;n++)w.updateBombs(1f/60);check(w.at(ci,cj)==0,"fire consumes damaged wood");
  w.reset();p=w.posts.get(0);p.team=1;p.gate=0;float h=w.roofY(p);check(w.platformContact(p.x(),h-1,h+1,1)==h,"stone platform supports unit");check(w.platformContact(p.x()+POST_HALF-5,h-1,h+1,1)==h,"wide platform supports unit near edge");w.breakStone(new StoneCell(p,9,2,p.x(),h,0));check(w.platformContact(p.x(),h-1,h+1,1)==Float.POSITIVE_INFINITY,"destroyed block creates actual platform hole");
  w.reset();test=w.player;w.placeUnit(test,30*T+12);int fi=w.col(test.x+20),fj=w.row(test.y-13);w.put(fi,fj,WOOD,-1);test.face=1;w.swingAtWorld(test);check(w.hp[fi][fj]==32,"normal sword damages block ahead");
  w.reset();Unit fall=new Unit(1,false);fall.slamDrop=12;int low=w.slamDamage(fall);fall.slamDrop=48;int mid=w.slamDamage(fall);fall.slamDrop=180;check(low<mid&&mid<w.slamDamage(fall),"fall height scales damage");fall.slamDrop=800;check(w.slamDamage(fall)==fall.power()+18,"fall damage capped");
  w.reset();w.posts.get(0).team=1;int cliff=30;for(int n=0;n<6;n++)w.damage(cliff,w.ground[cliff],32);Unit bot=new Unit(1,false);w.placeUnit(bot,cliff*T+12);w.units.add(bot);w.allyClock=w.enemyClock=999;for(int n=0;n<420;n++)w.ai(bot,1f/60);System.out.println("Climb test: x="+bot.x+" y="+bot.y+" climbs="+w.climbs+" action="+bot.action);check(bot.x>(cliff+1)*T&&w.climbs>0,"full AI escapes excavated wall toward next objective");
  w.reset();int col=30,base=w.originalGround[col];for(int k=0;k<9;k++)w.damage(col,w.ground[col],999);check(w.ground[col]==base+DIG_LIMIT,"sword depth limit");Bomb deep=new Bomb(w.player);deep.x=col*T+12;deep.y=(base+DIG_LIMIT)*T+12;w.explode(deep);check(w.at(col,base+DIG_LIMIT)==STONE&&w.ground[col]<=base+DIG_LIMIT,"bomb cannot break bedrock");p=w.posts.get(0);check(w.at(p.col,w.originalGround[p.col])==STONE,"fort has stone paving");Unit ghost=new Unit(1,false);w.placeUnit(ghost,29*T+12);ghost.wallDir=1;ghost.y-=100;check(!w.scramble(ghost,1,1f/60)&&ghost.wallDir==0,"no climbing without contact");w.reset();w.changeClass();w.firePlayerBow(false);check(w.player.attack==BOW_CD&&BOW_CD<SWORD_CD,"faster bow cooldown");
  w.reset();for(Post fort:w.posts)for(int foundationCol=fort.col-4;foundationCol<=fort.col+4;foundationCol++)check(w.floor(foundationCol*T+12)==w.postY(fort)&&w.at(foundationCol,w.originalGround[foundationCol])==STONE,"level continuous outpost foundation");
  w.reset();for(int xx=0;xx<N;xx++)for(int yy=0;yy<R;yy++)check(w.at(xx,yy)!=WOOD,"no wood generated in map");
  Post ruin=w.posts.get(0);ruin.team=1;w.placeUnit(w.player,ruin.x());for(int k=0;k<3;k++)for(int z=0;z<5;z++)w.breakStone(new StoneCell(ruin,k,z,w.segmentX(ruin,z),w.masonryY(ruin,k),0));for(int z=0;z<2;z++)w.breakStone(new StoneCell(ruin,9,z,w.segmentX(ruin,z),w.roofY(ruin),0));w.updateRuins(ruin);check(ruin.ruins&&ruin.gate==0,"ruins threshold");ruin.repairClock=0;float budget=w.player.coins;w.repairPosts(100);check(ruin.ruins&&ruin.masonryHp[0][0]==0&&w.player.coins==budget&&!w.improvePost(w.player,ruin,false),"ruins are permanent and cannot be upgraded");
  w.reset();w.allyClock=w.enemyClock=999;w.player.attack=.2f;w.beginPlayerCharge();w.releasePlayerCharge();check(w.attackQueued,"tap buffered during sword cooldown");for(int n=0;n<14;n++)w.playerStep(1f/60,0,false);check(!w.attackQueued&&w.player.windup>0,"buffered sword attack executes");
  w.reset();w.changeClass();w.player.attack=.2f;w.beginPlayerCharge();for(int n=0;n<14;n++)w.playerStep(1f/60,0,false);check(w.player.charging&&w.player.charge>0,"held attack starts charging after bow cooldown");w.releasePlayerCharge();check(w.arrows.size()==1,"release fires normal arrow");w.beginPlayerCharge();w.releasePlayerCharge();for(int n=0;n<40;n++)w.playerStep(1f/60,0,false);check(w.arrows.size()==2,"buffered bow tap fires once");
  w.reset();check(w.posts.size()==3&&w.posts.get(1).x()==WIDTH/2f,"three centered forts");Post cp=w.posts.get(1);w.placeUnit(w.player,cp.x());w.capture(4.1f);check(cp.team==1,"neutral capture without damage");w.hurtPost(cp,cp.maxHealth());w.capture(100);check(cp.ruins&&cp.health==0,"destroyed fort permanently unavailable");
  w.reset();Post targetPost=w.posts.get(0);targetPost.team=-1;Unit bomber=new Unit(1,false);w.placeUnit(bomber,w.gateX(targetPost,0)-26);bomber.bombs=1;int oldHP=targetPost.health;w.aiBomb(bomber);check(w.bombs.size()==1,"knight uses siege bomb");for(int n=0;n<60;n++)w.updateBombs(1f/60);check(targetPost.health<oldHP,"siege bomb damages overall fort HP");
  w.reset();w.configure(0,2,1,2,0,1);w.reset();check(w.player.archer&&w.cap(1)==1&&w.cap(-1)==2&&!w.spawn(1),"custom match setup and starting class");check(w.spawn(-1)&&w.units.get(0).archer,"archer-only enemy team");w.units.get(0).x-=60;check(w.spawn(-1)&&!w.spawn(-1),"custom enemy cap");check(w.aiLevel(w.units.get(0))==0&&w.aiLevel(w.player)==1,"difficulty only affects opponent");
  w.configure(2,1,1,1,2,0);w.reset();check(w.spawn(1)&&!w.units.get(0).archer&&w.aiLevel(new Unit(-1,false))==2,"sword-only allies and hard enemy AI");
  w.configure(1,1,2,2,1,0);w.reset();for(Post q:w.posts)q.team=1;Unit siegeBow=new Unit(1,false);siegeBow.archer=true;float gx=w.castleGateX(-1,0);w.placeUnit(siegeBow,gx-32);w.archerAI(siegeBow,1f/60);check(!w.arrows.isEmpty(),"archer-only army can attack castle gate");for(int n=0;n<30;n++)w.flyArrows(1f/60);check(w.castleGates[w.castleIndex(-1)][0]<200,"archer siege damages gate");w.arrows.clear();w.castleGates[w.castleIndex(-1)][0]=0;w.placeUnit(siegeBow,w.coreX(-1)-25);siegeBow.attack=0;w.archerAI(siegeBow,1f/60);for(int n=0;n<30;n++)w.flyArrows(1f/60);check(w.red<300,"archers can finish breached castle");
  w.configure(4,5,0,0,1,0);w.reset();Post dropFort=w.posts.get(1);dropFort.team=1;w.player.coins=999;w.placeUnit(w.player,dropFort.x());check(w.improvePost(w.player,dropFort,false),"drop test second deck");
  w.player.y=w.roofY(dropFort);w.player.grounded=true;check(w.canDrop(w.player)&&w.drop(w.player),"drop from upper deck");
  for(int n=0;n<60;n++)w.move(w.player,1f/60);check(Math.abs(w.player.y-(w.postY(dropFort)-68))<.1f&&w.player.grounded,"drop stops on next deck");
  check(w.drop(w.player),"drop from lower deck");for(int n=0;n<60;n++)w.move(w.player,1f/60);check(Math.abs(w.player.y-w.postY(dropFort))<2&&w.player.grounded&&!w.canDrop(w.player),"drop stops on ground");
  for(Post fort:w.posts)for(int side:new int[]{-1,1})for(int d=4;d<9;d++){int a=fort.col+side*d,b=a+side;check(Math.abs(w.originalGround[a]-w.originalGround[b])<=1,"stepped terrace approach");}
  w.reset();Post own=w.posts.get(1);own.team=1;w.placeUnit(w.player,own.x());w.player.coins=own.cost()-1;check(!w.improvePost(w.player,own,false)&&w.postProblem(w.player,own).contains("Не хватает"),"personal funds shortage");Unit friend=new Unit(1,false);w.placeUnit(friend,own.x());friend.coins=200;int beforeCoins=w.player.coins;check(w.improvePost(friend,own,false)&&w.player.coins==beforeCoins&&friend.coins==138,"ally upgrades using own wallet");
  w.reset();w.player.hp=20;for(int n=0;n<180;n++)w.healAtPost(w.player,1f/60);check(w.player.hp>=36&&w.player.hp<60,"castle healing");
  w.reset();int stepCol=13;int g=w.ground[stepCol];for(int j=g;j<w.ground[stepCol-1];j++)w.put(stepCol,j,EARTH,0);w.placeUnit(w.player,stepCol*T-BODY_W-.5f);w.player.y=w.floor(stepCol*T-1)-.02f;w.player.grounded=true;
  // Controlled flat test lane with a one-tile step.
  int sc=12;for(int c=sc-1;c<=sc+2;c++){for(int y=10;y<R;y++)w.clear(c,y);int h0=c<sc?17:16;w.ground[c]=w.originalGround[c]=h0;for(int y=h0;y<R;y++)w.put(c,y,EARTH,0);}w.placeUnit(w.player,sc*T-BODY_W-.5f);check(w.assistStep(w.player,1),"one block auto hop");for(int n=0;n<40;n++)w.playerStep(1f/60,1,false);check(w.player.x>sc*T+10,"auto hop clears step");
  w.reset();Post lock=w.posts.get(0);lock.team=-1;w.placeUnit(w.player,w.gateX(lock,0)-BODY_W-5.5f);check(!w.assistStep(w.player,1),"assist cannot cross hostile gate");
  for(int size=0;size<3;size++){w.setMapSize(size);w.reset();check(w.posts.size()==size+1&&w.width()==(size==0?64:size==1?88:112)*T,"map size geometry");check(!w.valid(w.mapColumns,17)&&w.coreX(-1)<w.width(),"map boundaries");if(size!=1)check(w.posts.get(size/2).x()==w.width()/2f,"exact center fort");for(int n=0;n<3600;n++)w.step(1f/60,0,false);check(w.count(1)<=w.cap(1)&&w.count(-1)<=w.cap(-1),"map simulation");}
  System.out.println("PASS: auto hop, castle healing, all three map sizes; configurable match setup, three capture points, permanent ruins, AI siege bombs and prior regressions; one-deck drop and stepped approaches");
 }
}
