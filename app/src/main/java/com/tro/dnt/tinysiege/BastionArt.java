package com.tro.dnt.tinysiege;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.Arrays;

/** Cached pixel sprites. Coordinates are shared with BattleWorld's two decks
 * and side gates; only the artwork changes, not the collision geometry. */
final class BastionArt {
 static final int W=256,H=178,CX=128,GROUND=170;
 static final int DARK=0xff333e3d, MORTAR=0xff414c47, EDGE=0xffa5ad9e;
 static final int[] STONE={0xff70776f,0xff81887e,0xff90988b,0xff606c64};
 static final int WOOD=0xff8c623b,WOOD_DARK=0xff49372a,WOOD_LIGHT=0xffc89b60;
 final Bitmap[][] sprites=new Bitmap[3][3];
 final Paint paint=new Paint();
 BastionArt(){paint.setFilterBitmap(false);paint.setAntiAlias(false);}
 Bitmap sprite(int level,int team){
  int l=Math.max(1,Math.min(3,level))-1,t=team==1?0:team==-1?1:2;
  Bitmap b=sprites[l][t];
  if(b==null){b=Bitmap.createBitmap(make(l+1,t),W,H,Bitmap.Config.ARGB_8888);sprites[l][t]=b;}
  return b;
 }
 void draw(Canvas c,int level,int team,float x,float y){c.drawBitmap(sprite(level,team),x-CX,y-GROUND,paint);}
 static final class Pixels{
  final int[] a=new int[W*H];
  void r(int x,int y,int w,int h,int co){int l=Math.max(0,x),right=Math.min(W,x+w),top=Math.max(0,y),bottom=Math.min(H,y+h);if(right<=l||bottom<=top)return;for(int j=top;j<bottom;j++)Arrays.fill(a,j*W+l,j*W+right,co);}
  void stone(int x,int y,int w,int h,int seed){
   r(x,y,w,h,MORTAR);
   for(int j=0;j<h;j+=8){int hh=Math.min(7,h-j);for(int i=-(j/8%2)*5;i<w;i+=11){int l=Math.max(0,i),right=Math.min(w,i+10);if(right<=l)continue;
    int v=(seed*173+j*71+i*193);v^=v>>>7;v*=0x45d9f3b;v^=v>>>16;int n=v&3;r(x+l,y+j,right-l,hh,STONE[n]);
    r(x+l,y+j,right-l,1,EDGE);if(hh>3){r(x+right-1,y+j+1,1,hh-1,0xff59675d);r(x+l,y+j+hh-1,right-l,1,0xff505c55);if(right-l>5){r(x+l+2+(v>>>5&1),y+j+2,3,1,0xffa0a698);if((v&7)==0)r(x+l+4,y+j+4,2,2,0xff5e6b60);}}
    if(n==1&&j>8&&hh>=5&&right-l>=5){r(x+l+1,y+j+hh-2,3,2,0xff586d43);r(x+l+1,y+j+hh-3,2,1,0xff789052);}
   }}
  }
  void beam(int x,int y,int w,int h){r(x,y,w,h,WOOD_DARK);r(x+1,y+1,w-2,h-2,WOOD);r(x+1,y+1,w-2,1,WOOD_LIGHT);}
  void rail(int x,int y,int w){beam(x,y-12,w,3);beam(x,y-4,w,3);for(int k=0;k<w;k+=19){beam(x+k,y-15,4,15);r(x+k,y-15,4,2,WOOD_LIGHT);}beam(x+w-4,y-15,4,15);}
  void deck(int x,int y,int w){stone(x,y,w,8,5);r(x,y,w,2,EDGE);r(x,y+7,w,2,DARK);}
  void banner(int x,int y,int h,int co){beam(x-1,y-2,12,3);r(x,y,10,h-3,DARK);r(x+1,y+1,8,h-4,co);r(x+2,y+h-3,6,2,co);r(x+4,y+h-1,2,1,co);r(x+2,y+2,1,h-7,0xffd4b779);r(x+7,y+2,1,h-7,0xffd4b779);r(x+3,y+6,4,2,0xfff2dfb4);r(x+4,y+4,2,6,0xfff2dfb4);}
  void crate(int x,int y){beam(x,y-10,10,10);r(x+2,y-8,1,6,WOOD_DARK);r(x+7,y-8,1,6,WOOD_DARK);for(int k=2;k<8;k++)r(x+k,y-10+k,1,1,WOOD_LIGHT);}
  void ladder(int x,int y,int ground){beam(x-4,y,3,ground-y);beam(x+2,y,3,ground-y);for(int j=y+5;j<ground;j+=8){r(x-4,j,9,3,WOOD_DARK);r(x-3,j,7,1,WOOD_LIGHT);}}
  void awning(int x,int y,int w,int co){beam(x+2,y-24,4,24);beam(x+w-6,y-24,4,24);beam(x+3,y-8,w-6,3);int shade=0xff000000|((co&0xfefefe)>>>1);r(x-3,y-23,w+6,3,DARK);r(x-2,y-26,w+4,4,shade);r(x+1,y-30,w-2,5,co);r(x+5,y-32,w-10,2,co);r(x+6,y-32,w-12,1,0xff9caeb2);for(int k=0;k<w;k+=9){r(x+k,y-27,2,5,shade);r(x+k,y-23,5,4,co);}r(x-2,y-20,w+4,1,WOOD_DARK);}
  void brazier(int x,int y){r(x-5,y-4,10,4,DARK);r(x-7,y-6,14,3,0xff79867b);r(x-3,y-1,6,2,0xff4e5c52);}
 }
 static int[] make(int level,int team){
  Pixels p=new Pixels();int x=CX,g=GROUND,d=g-68,roof=level==1?d:d-54;
  int co=team==0?0xff3979ae:team==1?0xffb45146:0xffbca577;
  // Broad bastion: stone abutments on either side of a genuinely transparent
  // open passage. Side gates at +/-100, decks at +/-110, ladders +/-92.
  // Thick, stepped buttresses are masonry, not vertical wooden scaffolds.
  for(int side:new int[]{-1,1}){
   int l=side<0?x-110:x+63;
   p.stone(l,d+9,47,59,side+3);
   int foot=side<0?x-118:x+63;
   p.stone(foot,g-12,55,12,side+5);
   p.stone(side<0?x-114:x+63,g-25,51,13,side+6);
   p.stone(side<0?x-111:x+64,g-38,47,13,side+1);
   p.r(side<0?x-111:x+109,g-12,2,12,DARK);
   // A narrow slit is behind the fighter, never a face-on door.
   int slit=x+side*80;p.r(slit-3,g-45,6,14,DARK);p.r(slit-2,g-44,2,11,0xff53625a);
   p.banner(x+side*67-5,d+18,level==1?23:27,co);
  }
  // Stone arch across the opening, with individually stepped voussoirs.
  p.stone(x-110,d+8,220,12,3);
  for(int k=0;k<4;k++){
   int yy=d+20+k*5,ww=Math.max(4,22-k*6);
   p.stone(x-63,yy,ww,5,k+2);p.stone(x+63-ww,yy,ww,5,k+1);
  }
  p.deck(x-110,d,220);
  if(level>1){
   // Full width bridge-like upper floor; solid end towers with broad open
   // central firing gallery. At level 3, end towers have stone crenels.
   p.stone(x-110,roof+8,42,46,2);p.stone(x+68,roof+8,42,46,3);
   p.beam(x-68,roof+8,136,6);
   for(int j=-2;j<=2;j++){
    int q=x+j*27;p.beam(q-2,roof+14,4,36);
    for(int k=0;k<9;k++){p.r(q+2+k,roof+14+k,2,2,WOOD);}
   }
   p.rail(x-68,d,136);p.beam(x-66,d-5,132,3);
   if(level==3){
    p.stone(x-68,roof+14,136,11,2);p.stone(x-68,d-17,136,9,1);
    p.stone(x-26,roof+25,7,12,3);p.stone(x+19,roof+25,7,12,1);
    p.banner(x-5,roof+15,19,co);
   }
   p.deck(x-110,roof,220);
  }
  // Horizontal silhouette, heavy stone ends, open railing and supply shelters.
  p.rail(x-108,roof,216);
  if(level==1){for(int k=-2;k<=2;k++){int bx=x+k*35;p.stone(bx-5,roof-8,10,8,k+4);}}
  if(level==3){for(int k=-2;k<=2;k++){int bx=x+k*34;p.stone(bx-8,roof-10,16,10,k+5);p.stone(bx-8,roof-14,6,4,k+1);p.stone(bx+2,roof-14,6,4,k+2);}}
  for(int side:new int[]{-1,1}){
   int end=x+side*96;
   int wide=level==3?36:28;
   p.stone(end-wide/2,roof-10,wide,18,side+4);
   p.stone(end-wide/2,roof-17,8,7,2);
   p.stone(end+wide/2-8,roof-17,8,7,1);
   if(level==3){p.stone(end-wide/2-2,roof-20,wide+4,5,side+2);p.brazier(end,roof-20);}
   p.ladder(x+side*92,roof,g);
  }
  if(level==2){p.awning(x-55,roof,46,co);p.awning(x+9,roof,46,co);p.banner(x-5,d+1,19,co);}
  if(level==3){p.awning(x-75,roof,48,co);p.awning(x+27,roof,48,co);p.banner(x-52,d+4,25,co);p.banner(x+42,d+4,25,co);}
  for(int side:new int[]{-1,1}){
   p.crate(x+side*49-5,g);if(level>=2){int bx=x+side*44-4;p.r(bx,g-13,8,12,WOOD_DARK);p.r(bx+1,g-12,6,10,WOOD);p.r(bx,g-10,8,2,0xff59645c);p.r(bx,g-4,8,2,0xff59645c);}
   if(level>=2)p.crate(x+side*62-5,g-2);
   // Moss at the feet; irregular, chunky pixels.
   for(int k=0;k<5;k++){int xx=x+side*(98+k*3);p.r(xx,g-3-k%2,3,3+k%2,0xff617b48);p.r(xx,g-4-k%2,2,1,0xff91a363);}
  }
  if(team!=2){p.r(x-8,g-17,16,13,0xff355141);p.r(x-2,g-15,4,9,0xffa0df9f);p.r(x-5,g-12,10,3,0xffa0df9f);}
  return p.a;
 }
 static void selfTest(){
  for(int l=1;l<=3;l++)for(int t=0;t<3;t++){
   int[] a=make(l,t);if(a.length!=W*H||a[(GROUND-32)*W+CX]!=0||a[(GROUND-68)*W+CX]==0||a[(GROUND-68)*W+CX+100]==0||a[(GROUND-68)*W+CX-100]==0)throw new AssertionError("Bastion passage/deck "+l+"/"+t);
  }
 }
}
