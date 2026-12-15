package com.tro.dnt.tinysiege;
import android.content.Context;
import android.media.*;
import java.io.*;
import java.util.*;
final class SiegeAudio {
 static final int RATE=22050; AudioTrack music; SoundPool pool; int[] ids=new int[7]; boolean muted=false,active=false;
 SoundPool voices; final int[][] voiceIds=new int[5][4]; final Set<Integer> ready=Collections.synchronizedSet(new HashSet<Integer>()); final Random voiceRandom=new Random(412); final WeakHashMap<BattleWorld.Unit,Integer> previousHp=new WeakHashMap<>(); final WeakHashMap<BattleWorld.Unit,String> previousAction=new WeakHashMap<>(); float lastVoice=-20,lastTime=-1; int voiceStream;
 SiegeAudio(Context ctx){
 try{
 AudioAttributes attrs=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
 short[] song=SiegeScore.compose();music=new AudioTrack.Builder().setAudioAttributes(attrs).setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(song.length*2).build();
 music.write(song,0,song.length);music.setLoopPoints(0,song.length,-1);music.setVolume(.62f);
 }catch(Exception e){if(music!=null){music.release();music=null;}}
 try{pool=new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();for(int i=0;i<ids.length;i++){File f=new File(ctx.getCacheDir(),"siege-sound-v3-"+i+".wav");writeWav(f,effect(i));ids[i]=pool.load(f.getAbsolutePath(),1);}}catch(Exception ignored){}
  loadVoices(ctx);
 }
 // Short nonverbal vocalizations synthesized locally; no TTS engine or downloads.
 static short[] cry(int kind,int variation){
  Random rng=new Random(710+kind*37+variation);double duration=kind==1?.66:kind==3?.48:kind==4?.34:.27+variation*.045;
  short[] a=new short[(int)(RATE*duration)];double phase=0,rough=0,breath=0;
  double base=105+variation*13+(kind==2?38:0);
  for(int i=0;i<a.length;i++){double t=i/(double)RATE,u=t/duration;
   double env=Math.min(1,t/.028)*Math.pow(Math.max(0,1-u),.8)*Math.min(1,(1-u)*9);
   double pitch=base*(1+.50*Math.sin(Math.PI*u)-.24*u+(kind==3?.18:0));phase+=2*Math.PI*pitch/RATE;
   double noise=rng.nextDouble()*2-1;rough=.83*rough+.17*noise;breath=.35*breath+.65*noise;
   double f1=kind==2?430:kind==4?510:760,f2=kind==2?1750:kind==4?1100:1280;
   double value=0;for(int h=1;h<=32;h++){double hz=h*pitch;double weight=.16/h+.50*Math.exp(-Math.pow((hz-f1)/175,2))/Math.sqrt(h)+.28*Math.exp(-Math.pow((hz-f2)/240,2))/Math.sqrt(h);value+=weight*Math.sin(phase*h+.15*Math.sin(phase*.5)*h);}
   double pulse=.75+.25*Math.sin(phase*.5);double v=(value*pulse+rough*.36+breath*.08)*env;
   a[i]=clip(Math.tanh(v*2.2)*.75);
  }return a;
 }
 void loadVoices(Context ctx){try{voices=new SoundPool.Builder().setMaxStreams(1).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();voices.setOnLoadCompleteListener((sp,id,status)->{if(status==0)ready.add(id);});
  for(int k=0;k<5;k++)for(int j=0;j<4;j++){File f=new File(ctx.getCacheDir(),"siege-cry-v1-"+k+"-"+j+".wav");writeWav(f,cry(k,j));voiceIds[k][j]=voices.load(f.getAbsolutePath(),1);}
 }catch(Exception ignored){}}
 int cryKind(String a){if(a.contains("Удар с падения")||a.contains("Рывок")||a.contains("Штурм"))return 1;if(a.contains("Стрель")||a.contains("Прицел")||a.contains("Выстрел"))return 2;if(a.contains("Карабкается")||a.contains("Подъём"))return 4;if(a.contains("Бой")||a.contains("Замах")||a.equals("Удар"))return 0;return -1;}
 void battleVoices(BattleWorld w){
  if(w.time<lastTime){previousHp.clear();previousAction.clear();lastVoice=-20;}lastTime=w.time;
  if(!active||muted||voices==null)return;
  BattleWorld.Unit chosen=null;int kind=-1;float best=Float.MAX_VALUE;
  for(int n=-1;n<w.units.size();n++){BattleWorld.Unit u=n<0?w.player:w.units.get(n);String a=u.action==null?"":u.action;Integer hp=previousHp.put(u,u.hp);String old=previousAction.put(u,a);int k=hp!=null&&u.hp<hp?3:a.equals(old)?-1:cryKind(a);if(k<0||u.hp<=0&&k!=3)continue;
   float distance=Math.abs(u.x-w.player.x)+Math.abs(u.y-w.player.y)*.65f;float score=distance-(k==3?35:0);
   if(distance<250&&score<best){chosen=u;kind=k;best=score;}}
  if(chosen==null||w.time-lastVoice<.95f)return;int id=voiceIds[kind][voiceRandom.nextInt(4)];if(id==0||!ready.contains(id))return;
  float distance=Math.abs(chosen.x-w.player.x),volume=.66f*(1-distance/430);float pan=Math.max(-.55f,Math.min(.55f,(chosen.x-w.player.x)/240));float pitch=(chosen.archer?1.12f:.88f)+(voiceRandom.nextFloat()-.5f)*.10f;
  if(voiceStream!=0)voices.stop(voiceStream);voiceStream=voices.play(id,volume*(1-Math.max(0,pan)),volume*(1+Math.min(0,pan)),1,0,pitch);if(voiceStream!=0)lastVoice=w.time;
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
 void pause(){active=false;if(music!=null)try{music.pause();}catch(Exception ignored){}if(pool!=null)pool.autoPause();if(voices!=null&&voiceStream!=0)voices.stop(voiceStream);}
 void toggle(){muted=!muted;if(muted&&voices!=null&&voiceStream!=0)voices.stop(voiceStream);if(music!=null)try{if(muted)music.pause();else if(active)music.play();}catch(Exception ignored){}}
 void release(){pause();if(voices!=null){voices.release();voices=null;}if(music!=null){music.release();music=null;}if(pool!=null){pool.release();pool=null;}}
}
