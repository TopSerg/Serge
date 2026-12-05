package com.company;
import javax.sound.sampled.*;import java.io.*;import java.util.*;
/** Original generated instrumental ambience and mechanical effects; audio is optional. */
final class Soundscape {
 static final int RATE=22050; static volatile boolean muted=false; static Clip ambience;static Clip effect;
 static File file(String n)throws Exception{File f=new File("audio",n+".wav");if(f.isFile())return f;File base=new File(Soundscape.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getParentFile();return new File(new File(base,"audio"),n+".wav");}
 static void start(){Thread t=new Thread(()->{try{Clip a=AudioSystem.getClip();try(AudioInputStream stream=AudioSystem.getAudioInputStream(file("ambience"))){a.open(stream);}ambience=a;if(!muted)a.loop(Clip.LOOP_CONTINUOUSLY);Clip e=AudioSystem.getClip();try(AudioInputStream stream=AudioSystem.getAudioInputStream(file("click"))){e.open(stream);}effect=e;}catch(Exception ignored){}},"serge-audio");t.setDaemon(true);t.start();}
 static void click(){Clip e=effect;if(e!=null&&!muted){e.stop();e.setFramePosition(0);e.start();}}
 static boolean toggle(){muted=!muted;Clip a=ambience;if(a!=null){if(muted)a.stop();else a.loop(Clip.LOOP_CONTINUOUSLY);}return muted;}
 static double sin(double hz,double t){return Math.sin(2*Math.PI*hz*t);}
 static void write(String name,int seconds,boolean music)throws Exception{byte[] pcm=new byte[RATE*seconds*2];Random r=new Random(923);double slow=0;double[] notes={130.8128,155.5635,196,233.0819,130.8128,174.6141,207.6523,155.5635};
 for(int i=0;i<pcm.length/2;i++){double t=i/(double)RATE,v;if(music){slow=.997*slow+.003*(r.nextDouble()*2-1);double beat=t%3.0;int k=(int)(t/3)%notes.length;double n=notes[k];double envelope=Math.pow(Math.sin(Math.PI*beat/3),2);v=.042*sin(65.4064,t)+.025*sin(98,t)+.13*slow+.05*envelope*(sin(n,t)+.4*sin(n*2,t)+.14*sin(n*3,t));double ping=t%1.5;v+=.024*Math.exp(-ping*5)*sin(n*4,ping);double edge=Math.min(1,Math.min(t,seconds-t)*2);v*=edge;}else{v=(r.nextDouble()*2-1)*Math.exp(-t*36)*.3+sin(560,t)*Math.exp(-t*30)*.15;}
 short a=(short)(Math.max(-1,Math.min(1,v))*32767);pcm[2*i]=(byte)a;pcm[2*i+1]=(byte)(a>>8);}
 AudioFormat fmt=new AudioFormat(RATE,16,1,true,false);try(AudioInputStream s=new AudioInputStream(new ByteArrayInputStream(pcm),fmt,pcm.length/2)){AudioSystem.write(s,AudioFileFormat.Type.WAVE,new File("audio",name+".wav"));}}
 static void generate()throws Exception{new File("audio").mkdirs();write("ambience",24,true);write("click",1,false);System.out.println("Generated original ambience and mechanical click WAV");}
}