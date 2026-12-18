package com.tro.dnt.tinysiege;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import java.util.Arrays;

/** Cached pixel sprites. Coordinates are shared with BattleWorld's two decks
 * and side gates; only the artwork changes, not the collision geometry. */
final class BastionArt {
 static final int W=124,H=170,CX=62,GROUND=165;
 static final int DARK=0xff333e3d, MORTAR=0xff414c47, EDGE=0xffa5ad9e;
 static final int[] STONE={0xff707d74,0xff7b877c,0xff8d988a,0xff647269};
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
    int n=(seed+j*17+i*23) & 3;r(x+l,y+j,right-l,hh,STONE[n]);
    r(x+l,y+j,right-l,1,EDGE);if(hh>3)r(x+right-1,y+j+1,1,hh-1,0xff59675d);
    if(n==1&&j>8&&hh>=5&&right-l>=5){r(x+l+1,y+j+hh-2,3,2,0xff586d43);r(x+l+1,y+j+hh-3,2,1,0xff789052);}
   }}
  }
  void beam(int x,int y,int w,int h){r(x,y,w,h,WOOD_DARK);r(x+1,y+1,w-2,h-2,WOOD);r(x+1,y+1,w-2,1,WOOD_LIGHT);}
  void rail(int x,int y,int w){beam(x,y-12,w,4);beam(x,y-4,w,4);for(int k=0;k<w;k+=12)beam(x+k,y-15,4,15);beam(x+w-4,y-15,4,15);}
  void deck(int x,int y,int w){stone(x,y,w,8,5);r(x,y,w,2,EDGE);r(x,y+7,w,2,DARK);}
  void banner(int x,int y,int h,int co){beam(x-1,y-2,12,3);r(x,y,10,h-3,DARK);r(x+1,y+1,8,h-4,co);r(x+2,y+h-3,6,2,co);r(x+4,y+h-1,2,1,co);r(x+2,y+2,1,h-7,0xffd4b779);r(x+7,y+2,1,h-7,0xffd4b779);r(x+3,y+6,4,2,0xfff2dfb4);r(x+4,y+4,2,6,0xfff2dfb4);}
  void crate(int x,int y){beam(x,y-10,10,10);r(x+2,y-8,1,6,WOOD_DARK);r(x+7,y-8,1,6,WOOD_DARK);for(int k=2;k<8;k++)r(x+k,y-10+k,1,1,WOOD_LIGHT);}
  void ladder(int x,int y,int ground){beam(x-4,y,3,ground-y);beam(x+2,y,3,ground-y);for(int j=y+5;j<ground;j+=8){r(x-4,j,9,3,WOOD_DARK);r(x-3,j,7,1,WOOD_LIGHT);}}
  void awning(int x,int y,int w,int co){beam(x+1,y-21,3,21);beam(x+w-4,y-21,3,21);r(x-2,y-22,w+4,4,DARK);r(x,y-26,w,5,co);r(x+3,y-28,w-6,3,co);r(x+3,y-28,w-6,1,0xff9caeb2);r(x-1,y-22,w+2,1,0xff637e84);r(x-1,y-19,w+2,2,WOOD_DARK);}
  void brazier(int x,int y){r(x-5,y-4,10,4,DARK);r(x-7,y-6,14,3,0xff79867b);r(x-3,y-1,6,2,0xff4e5c52);}
 }
 static int[] make(int level,int team){
  Pixels p=new Pixels();int x=CX,g=GROUND,d=g-68,roof=level==1?d:d-54;
  int co=team==0?0xff3979ae:team==1?0xffb45146:0xffbca577;
  // Broad stone arch lintel: its open centre shows the real landscape.
  // The narrow side pillars are the background frame, with actual gates
  // separately animated at x +/-43. No facade facing the camera.
  p.stone(x-50,d+8,18,60,1);p.stone(x+32,d+8,18,60,2);
  p.stone(x-54,g-12,22,12,3);p.stone(x+32,g-12,22,12,1);
  p.stone(x-52,d+8,104,12,2);
  for(int k=0;k<4;k++){int xx=29-k*3,yy=d+19+k*4;p.stone(x-32,yy,Math.max(3,xx-17),4,k);p.stone(x+32-Math.max(3,xx-17),yy,Math.max(3,xx-17),4,k+1);}
  p.deck(x-50,d,100);
  // Stout horizontal bastion silhouettes at every level.
  if(level>1){
   p.stone(x-50,roof+8,20,54-8,2);p.stone(x+30,roof+8,20,54-8,1);
   p.beam(x-30,roof+8,60,5);
   for(int j=-1;j<=1;j++){int q=x+j*20;p.beam(q-1,roof+13,3,39);for(int k=0;k<8;k++){p.r(q+2+k,roof+13+k,2,2,WOOD);}}
   p.rail(x-30,d,60);
   if(level==3){p.stone(x-30,roof+13,60,9,2);p.stone(x-30,d-18,60,9,1);p.stone(x-12,roof+22,5,14,3);p.stone(x+7,roof+22,5,14,1);}
   p.deck(x-50,roof,100);
  }
  p.rail(x-48,roof,96);
  for(int side:new int[]{-1,1}){
   int end=x+side*41;
   if(level==3){p.stone(end-12,roof-10,24,18,side);p.stone(end-12,roof-17,7,7,1);p.stone(end+5,roof-17,7,7,2);p.brazier(end,roof-10);}
   else{p.stone(end-9,roof-8,18,10,side);p.stone(end-9,roof-12,5,4,2);p.stone(end+4,roof-12,5,4,1);}
   p.ladder(x+side*39,roof,g);
   p.banner(x+side*25-5,d+10,level==1?17:23,co);
  }
  if(level==2)p.awning(x-18,roof,36,co);
  if(level==3){p.awning(x-34,roof,27,co);p.awning(x+7,roof,27,co);p.banner(x-5,roof+11,18,co);}
  p.crate(x-29,g);if(level>1)p.crate(x+19,g);
  if(team!=2){p.r(x-8,g-17,16,13,0xff355141);p.r(x-2,g-15,4,9,0xffa0df9f);p.r(x-5,g-12,10,3,0xffa0df9f);}
  return p.a;
 }
 static void selfTest(){
  for(int l=1;l<=3;l++)for(int t=0;t<3;t++){
   int[] a=make(l,t);if(a.length!=W*H||a[(GROUND-32)*W+CX]!=0||a[(GROUND-68)*W+CX]==0)throw new AssertionError("Bastion passage/deck "+l+"/"+t);
  }
 }
}
