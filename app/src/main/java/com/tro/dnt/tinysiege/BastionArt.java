package com.tro.dnt.tinysiege;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.Arrays;

/** Cached pixel sprites. Coordinates are shared with BattleWorld's two decks
 * and side gates; only the artwork changes, not the collision geometry. */
final class BastionArt {
 static final int W=196,H=178,CX=98,GROUND=170;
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
  // 160px wide, two side gates, open lower passage. No canopies.
  for(int side:new int[]{-1,1}){
   int l=side<0?x-80:x+48;
   p.stone(l,d+8,32,60,side+3);
   p.stone(side<0?x-86:x+48,g-12,38,12,side+5);
   p.stone(side<0?x-83:x+48,g-24,35,12,side+6);
   p.banner(x+side*43-5,d+17,level==1?18:22,co);
  }
  p.stone(x-80,d+8,160,9,3);
  for(int k=0;k<4;k++){int w=Math.max(3,18-k*5),yy=d+17+k*4;p.stone(x-48,yy,w,4,k+2);p.stone(x+48-w,yy,w,4,k+1);}
  p.deck(x-80,d,160);
  if(level>1){
   p.stone(x-80,roof+8,31,46,2);p.stone(x+49,roof+8,31,46,3);
   p.beam(x-49,roof+8,98,5);
   if(level==2){
    for(int j=-1;j<=1;j++){int q=x+j*33;p.beam(q-2,roof+13,4,39);for(int k=0;k<8;k++)p.r(q+2+k,roof+13+k,2,2,WOOD);}
    p.rail(x-49,d,98);
   }else{
    p.stone(x-49,roof+13,98,10,2);p.stone(x-49,d-14,98,7,1);
    for(int j=-1;j<=1;j++){int q=x+j*32;p.stone(q-3,roof+23,6,17,j+4);}
    p.banner(x-5,roof+15,19,co);
   }
   p.deck(x-80,roof,160);
  }
  // Real stone battlements: taller end merlons and a clear central fighting deck.
  p.stone(x-80,roof-6,160,6,4);
  for(int j=-3;j<=3;j++){int q=x+j*23;int h=level==3?15:level==2?11:8;p.stone(q-7,roof-h,14,h,j+5);p.r(q-7,roof-h,14,2,EDGE);}
  for(int side:new int[]{-1,1}){
   int end=x+side*67;
   p.stone(end-15,roof-10,30,18,side+4);
   p.stone(end-15,roof-(level==3?23:15),9,level==3?13:5,2);
   p.stone(end+6,roof-(level==3?23:15),9,level==3?13:5,1);
   if(level==3)p.brazier(end,roof-13);
   p.ladder(x+side*62,roof,g);
   p.crate(x+side*34-5,g);
   for(int k=0;k<4;k++){int xx=x+side*(75+k*3);p.r(xx,g-3-k%2,3,3+k%2,0xff617b48);}
  }
  if(team!=2){p.r(x-8,g-17,16,13,0xff355141);p.r(x-2,g-15,4,9,0xffa0df9f);p.r(x-5,g-12,10,3,0xffa0df9f);}
  return p.a;
 }
 static void selfTest(){
  for(int l=1;l<=3;l++)for(int t=0;t<3;t++){
   int[] a=make(l,t);if(a.length!=W*H||a[(GROUND-32)*W+CX]!=0||a[(GROUND-68)*W+CX]==0||a[(GROUND-68)*W+CX+70]==0||a[(GROUND-68)*W+CX-70]==0)throw new AssertionError("Bastion passage/deck "+l+"/"+t);
  }
 }
}
