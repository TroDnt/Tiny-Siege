package com.tro.dnt.tinysiege;

import java.util.Random;

/** Original 32-bar instrumental march, written for Tiny Siege. */
final class SiegeScore {
 static final int RATE=22050,BPM=116,BEAT=(int)(RATE*60.0/BPM),BARS=32,LEN=BEAT*4*BARS;
 static final double TAU=2*Math.PI;
 static final float[] SIN=new float[4096];
 static {for(int i=0;i<SIN.length;i++)SIN[i]=(float)Math.sin(TAU*i/SIN.length);}
 static float sin(double cycles){return SIN[((int)(cycles*4096))&4095];}
 static double hz(int note){return 440*Math.pow(2,(note-69)/12.0);}
 static void add(float[] out,double beat,int note,double dur,float vol,int instrument){
  int start=(int)(beat*BEAT),n=(int)(dur*BEAT);double f=hz(note),length=n/(double)RATE;
  for(int k=0;k<n;k++){double t=k/(double)RATE,phase=t*f,env;float v;
   if(instrument==0){ // lute: woody pluck with bright attack
    env=Math.min(1,t/.007)*Math.exp(-t*4.3)*Math.min(1,(length-t)/.035);
    v=sin(phase)+.38f*sin(phase*2)+.17f*sin(phase*3)+.10f*sin(phase*5);
   }else if(instrument==1){ // whistle: breathing attack, gentle vibrato
    env=Math.min(1,t/.055)*Math.min(1,(length-t)/.09)*(.88+.12*sin(t*4));
    double p=phase+.055*sin(t*5.4);v=sin(p)+.17f*sin(p*2)+.065f*sin(p*3);
   }else if(instrument==2){ // low strings / bowed drone
    env=Math.min(1,t/.075)*Math.min(1,(length-t)/.10);
    v=.75f*sin(phase)+.21f*sin(phase*2)+.13f*sin(phase*3)+.09f*sin(phase*4);
   }else{ // soft horns on the refrain
    env=Math.min(1,t/.09)*Math.min(1,(length-t)/.12);
    v=.72f*sin(phase)+.29f*sin(phase*2)+.17f*sin(phase*3)+.10f*sin(phase*4);
   }
   int i=(start+k)%out.length;out[i]+=v*vol*env;
  }
 }
 static void drum(float[] out,double beat,int kind,float volume,Random rng){
  int st=(int)(beat*BEAT),n=(int)(RATE*(kind==0?.28:kind==1?.18:.075));double low=0;
  for(int k=0;k<n;k++){double t=k/(double)RATE,noise=rng.nextFloat()*2-1;low=.75*low+.25*noise;double v;
   if(kind==0)v=(sin(48*t+1.9*(1-Math.exp(-t*25)))*.8+low*.45)*Math.exp(-t*15);
   else if(kind==1)v=(low*.8+noise*.25+sin(142*t)*.25)*Math.exp(-t*24);
   else v=(noise-low)*Math.exp(-t*60)*.65;
   out[(st+k)%out.length]+=v*volume*Math.min(1,t/.003);
  }
 }
 // 8 bars per section. Durations are in quarter notes; rests use pitch 0.
 static final int[][] NOTES={
  {69,72,74,76,74,72},{69,67,69,72},{65,69,72,74,72,69},{67,71,74,72,71},
  {69,72,76,81,79,76},{74,72,69,67},{65,69,72,74,76},{71,68,69,0},
  {76,76,79,81,79,76},{74,72,74,76},{77,76,74,72,69,72},{71,74,76,79,76},
  {81,79,76,74,76,81},{84,81,79,76},{77,76,74,72,69},{71,68,69,0},
  {72,0,69,72,74},{76,74,72,69},{65,67,69,72},{74,71,67,0},
  {72,74,76,79,76},{74,72,69,67},{69,72,74,76},{71,68,69,0},
  {69,72,74,76,79,81},{79,76,74,72},{77,76,74,72,69,72},{71,74,76,79,76},
  {81,79,76,74,76,81},{84,81,79,76},{77,76,74,72,69},{71,68,69,0}
 };
 static final double[][] DUR={
  {.5,.5,1,.75,.25,1},{1,.5,.5,2},{.5,.5,1,.75,.25,1},{.5,.5,1,1,1},
  {.5,.5,1,.5,.5,1},{1,.5,.5,2},{.5,.5,1,1,1},{.5,.5,2,1},
  {.5,.5,1,.75,.25,1},{1,.5,.5,2},{.5,.5,.5,.5,1,1},{.5,.5,1,1,1},
  {.5,.5,.5,.5,1,1},{1,.5,.5,2},{.5,.5,1,1,1},{.5,.5,2,1},
  {1,.5,.5,1,1},{1,.5,.5,2},{1,.5,.5,2},{1,1,1,1},
  {.5,.5,1,1,1},{1,.5,.5,2},{1,.5,.5,2},{.5,.5,2,1},
  {.5,.5,.5,.5,1,1},{1,.5,.5,2},{.5,.5,.5,.5,1,1},{.5,.5,1,1,1},
  {.5,.5,.5,.5,1,1},{1,.5,.5,2},{.5,.5,1,1,1},{.5,.5,2,1}
 };
 static final int[][] CHORD={{45,57,60,64},{43,55,59,62},{41,53,57,60},{43,55,59,62},{45,57,60,64},{48,55,60,64},{41,53,57,60},{40,52,56,59}};
 static short[] compose(){
  float[] mix=new float[LEN];Random random=new Random(410);
  for(int bar=0;bar<BARS;bar++){double start=bar*4;int section=bar/8;int[] chord=CHORD[bar%8];float drumVol=section==2?.5f:1f;
   add(mix,start,chord[0],3.95,.105f,2);add(mix,start,chord[3]-12,3.95,.055f,2);
   for(int j=0;j<8;j++){int[] arp={1,3,2,3,1,2,3,2};add(mix,start+j*.5,chord[arp[j]],.44,.11f,0);}
   if(section==1||section==3){for(int j=1;j<4;j++)add(mix,start,chord[j],3.75,.046f,3);}
   double beat=start;
   for(int k=0;k<NOTES[bar].length;k++){int note=NOTES[bar][k];double duration=DUR[bar][k];
    if(note>0){int voice=section==0?0:1;add(mix,beat,note,duration*.93,section==2?.15f:.20f,voice);
     add(mix,beat+.375,note,duration*.78,.035f,voice);
     if(section==3)add(mix,beat,note-12,duration*.91,.068f,3);
     if(section==1&&k%2==0)add(mix,beat,note-12,duration*.80,.040f,0);}
    beat+=duration;
   }
   drum(mix,start,0,.16f*drumVol,random);drum(mix,start+2,0,.12f*drumVol,random);
   if(section!=2){drum(mix,start+1,1,.12f,random);drum(mix,start+3,1,.13f,random);}
   if(section==1||section==3){for(int k=0;k<8;k++)drum(mix,start+k*.5,2,k%2==0?.045f:.027f,random);if(bar%4==3)drum(mix,start+3.5,1,.095f,random);}
  }
  short[] out=new short[LEN];for(int i=0;i<LEN;i++){float sample=mix[i];sample=sample/(1+.55f*Math.abs(sample));out[i]=(short)Math.max(-32767,Math.min(32767,sample*32767));}return out;
 }
 public static void main(String[] args){short[] s=compose();int max=0;long squares=0;for(short x:s){max=Math.max(max,Math.abs((int)x));squares+=(long)x*x;}if(s.length/RATE<60||max<3000||max>32000||squares==0)throw new AssertionError("music duration or level");System.out.println("PASS: original score "+s.length/(float)RATE+" seconds, peak "+max);}
}
