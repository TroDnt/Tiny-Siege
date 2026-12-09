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
 short[] song=compose();music=new AudioTrack.Builder().setAudioAttributes(attrs).setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(song.length*2).build();
 music.write(song,0,song.length);music.setLoopPoints(0,song.length,-1);music.setVolume(.30f);
 }catch(Exception e){if(music!=null){music.release();music=null;}}
 try{pool=new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();for(int i=0;i<ids.length;i++){File f=new File(ctx.getCacheDir(),"siege-sound-v2-"+i+".wav");writeWav(f,effect(i));ids[i]=pool.load(f.getAbsolutePath(),1);}}catch(Exception ignored){}
 }
 static double hz(int midi){return 440*Math.pow(2,(midi-69)/12.0);}
 static short clip(double x){return (short)Math.max(-32767,Math.min(32767,x*32767));}
 static double pluck(double t,double f,double length){if(t<0||t>=length)return 0;double a=Math.min(1,t/.012)*Math.exp(-t*5.5)*Math.min(1,(length-t)/.04);return a*(Math.sin(6.2831853*f*t)+.30*Math.sin(12.56637*f*t)+.12*Math.sin(18.84956*f*t))/1.42;}
 static short[] compose(){
 int[] melody={69,72,76,74,72,69,67,69,65,69,72,76,74,72,69,67,64,67,71,74,72,71,67,64,69,72,76,81,79,76,72,67,69,72,76,79,76,74,72,69,65,69,72,77,76,72,69,65,67,71,74,79,77,74,71,67,69,72,76,74,72,69,67,69};
 int[] bass={45,41,40,45,45,41,43,45};int step=RATE*60/108/2;short[] pcm=new short[step*melody.length];Random rng=new Random(7);
 for(int i=0;i<pcm.length;i++){int n=i/step;double t=(i%step)/(double)RATE,bt=(i%(step*2))/(double)RATE;double lead=pluck(t,hz(melody[n]),step/(double)RATE)*.45;double lower=pluck(bt,hz(bass[n/8]),step*2/(double)RATE)*.33;double harmony=pluck(t,hz(melody[n]-12),step/(double)RATE)*.07;double drum=(n%4==0?Math.sin(6.2831853*(70*t+22*(1-Math.exp(-t*24))/24))*Math.exp(-t*18)*.20:0);double hat=(rng.nextDouble()*2-1)*Math.exp(-t*65)*.065;pcm[i]=clip(lead+lower+harmony+drum+hat);}return pcm;}
 static short[] effect(int k){int len=(int)(RATE*(k>=5?.72:k==4?.30:.17));short[] a=new short[len];Random rng=new Random(11+k);for(int i=0;i<len;i++){double t=i/(double)RATE,u=i/(double)len,f;switch(k){case 0:f=420+160*u;break;case 1:f=300+500*u;break;case 2:f=160-75*u;break;case 3:f=90-42*u;break;case 4:f=u<.5?440:660;break;case 5:f=u<.33?523:u<.66?659:784;break;default:f=u<.33?392:u<.66?330:262;}double env=Math.min(1,t/.008)*Math.pow(1-u,1.3);double noise=(k==2||k==3)?(rng.nextDouble()*2-1)*.38:0;a[i]=clip((Math.sin(6.2831853*f*t)*.65+noise)*env*.65);}return a;}
 static void little(DataOutputStream o,int n,int bytes)throws IOException{for(int i=0;i<bytes;i++)o.writeByte(n>>(8*i));}
 static void writeWav(File f,short[] a)throws IOException{try(DataOutputStream o=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(f)))){o.writeBytes("RIFF");little(o,36+a.length*2,4);o.writeBytes("WAVEfmt ");little(o,16,4);little(o,1,2);little(o,1,2);little(o,RATE,4);little(o,RATE*2,4);little(o,2,2);little(o,16,2);o.writeBytes("data");little(o,a.length*2,4);for(short n:a)little(o,n,2);}}
 void play(int n){if(active&&!muted&&pool!=null&&ids[n]!=0)pool.play(ids[n],.45f,.45f,1,0,1);}
 void resume(){active=true;if(music!=null&&!muted)try{music.play();}catch(Exception ignored){}}
 void pause(){active=false;if(music!=null)try{music.pause();}catch(Exception ignored){}if(pool!=null)pool.autoPause();}
 void toggle(){muted=!muted;if(music!=null)try{if(muted)music.pause();else if(active)music.play();}catch(Exception ignored){}}
 void release(){pause();if(music!=null){music.release();music=null;}if(pool!=null){pool.release();pool=null;}}
}
