package com.tro.dnt.tinysiege;
import android.content.Context;
import android.media.*;
import java.io.*;
import java.util.Random;
final class SiegeAudio {
 static final int RATE=22050; AudioTrack music; SoundPool pool; int[] ids=new int[7]; boolean muted=false,active=false;
 SiegeAudio(Context ctx){
 try{
 AudioAttributes attrs=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
 short[] song=SiegeScore.compose();music=new AudioTrack.Builder().setAudioAttributes(attrs).setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(song.length*2).build();
 music.write(song,0,song.length);music.setLoopPoints(0,song.length,-1);music.setVolume(.62f);
 }catch(Exception e){if(music!=null){music.release();music=null;}}
 try{pool=new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();for(int i=0;i<ids.length;i++){File f=new File(ctx.getCacheDir(),"siege-sound-v3-"+i+".wav");writeWav(f,effect(i));ids[i]=pool.load(f.getAbsolutePath(),1);}}catch(Exception ignored){}
 }
 static double hz(int midi){return 440*Math.pow(2,(midi-69)/12.0);}
 static short clip(double x){return (short)Math.max(-32767,Math.min(32767,x*32767));}
 static double pluck(double t,double f,double length){if(t<0||t>=length)return 0;double a=Math.min(1,t/.012)*Math.exp(-t*5.5)*Math.min(1,(length-t)/.04);return a*(Math.sin(6.2831853*f*t)+.30*Math.sin(12.56637*f*t)+.12*Math.sin(18.84956*f*t))/1.42;}
 static short[] effect(int k){
  int len=(int)(RATE*(k>=5?1.25:k==4?.46:k==3?.38:.22));short[] a=new short[len];Random rng=new Random(11+k);double filtered=0;
  for(int i=0;i<len;i++){double t=i/(double)RATE,u=i/(double)len,noise=rng.nextDouble()*2-1;filtered=.70*filtered+.30*noise;double v=0;
   switch(k){
    case 0: v=(Math.sin(6.2831853*(270*t+12*(1-Math.exp(-t*35))))*.45+filtered*.65)*Math.exp(-t*19);break;
    case 1: v=(Math.sin(6.2831853*(230*t+900*t*t))*.40+filtered*.15)*Math.exp(-t*13);break;
    case 2: v=(Math.sin(6.2831853*1320*t)*.22+Math.sin(6.2831853*1877*t)*.18+Math.sin(6.2831853*631*t)*.17)*Math.exp(-t*23)+noise*.38*Math.exp(-t*45);break;
    case 3: v=(Math.sin(6.2831853*(58*t+1.6*(1-Math.exp(-t*22))))*.50+filtered*.9)*Math.exp(-t*8)+noise*.20*Math.exp(-t*28);break;
    case 4: {int n=u<.36?64:69;v=pluck(t%(len/(double)RATE*.5),hz(n),.26)*.7;break;}
    default: {int[] chord=k==5?new int[]{69,73,76,81}:new int[]{69,65,60,57};for(int n=0;n<4;n++)v+=pluck(t-n*.13,hz(chord[n]),.80)*.27;break;}
   }
   a[i]=clip(v*Math.min(1,t/.005)*Math.min(1,(1-u)*15)*.74);
  }return a;
 }
 static void little(DataOutputStream o,int n,int bytes)throws IOException{for(int i=0;i<bytes;i++)o.writeByte(n>>(8*i));}
 static void writeWav(File f,short[] a)throws IOException{try(DataOutputStream o=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(f)))){o.writeBytes("RIFF");little(o,36+a.length*2,4);o.writeBytes("WAVEfmt ");little(o,16,4);little(o,1,2);little(o,1,2);little(o,RATE,4);little(o,RATE*2,4);little(o,2,2);little(o,16,2);o.writeBytes("data");little(o,a.length*2,4);for(short n:a)little(o,n,2);}}
 void play(int n){if(active&&!muted&&pool!=null&&ids[n]!=0)pool.play(ids[n],n==2?.48f:.68f,n==2?.48f:.68f,1,0,1);}
 void resume(){active=true;if(music!=null&&!muted)try{music.play();}catch(Exception ignored){}}
 void pause(){active=false;if(music!=null)try{music.pause();}catch(Exception ignored){}if(pool!=null)pool.autoPause();}
 void toggle(){muted=!muted;if(music!=null)try{if(muted)music.pause();else if(active)music.play();}catch(Exception ignored){}}
 void release(){pause();if(music!=null){music.release();music=null;}if(pool!=null){pool.release();pool=null;}}
}
