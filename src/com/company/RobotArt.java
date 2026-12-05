package com.company;
import java.awt.*;import java.awt.geom.*;import java.awt.image.*;
/** Animated robot sprites and the ending cityscape, all original artwork. */
final class RobotArt {
 static Graphics2D g(){return TexturePack.g;}
 static Color c(String s){return TexturePack.c(s);}
 static void bolt(int x,int y){TexturePack.ellipse(x-3,y-3,6,6,"534938");TexturePack.line(x-2,y+1,x+2,y-1,"c1a06e",1);}
 static void limb(int x,int y,int kx,int ky,int fx,int fy,int thick){TexturePack.line(x,y,kx,ky,"302d26",thick+4);TexturePack.line(kx,ky,fx,fy,"302d26",thick+4);TexturePack.line(x,y,kx,ky,"827057",thick);TexturePack.line(kx,ky,fx,fy,"a28a62",thick-2);TexturePack.ellipse(kx-6,ky-6,12,12,"403a2e");TexturePack.ellipse(kx-3,ky-3,6,6,"b19c71");}
 static void frame(String name,int phase,boolean blink)throws Exception{
 BufferedImage b=TexturePack.start(160,160,346);Graphics2D g=g();int d=(int)Math.round(Math.sin(phase*Math.PI/2)*15);int lift=(int)Math.round(Math.abs(Math.cos(phase*Math.PI/2))*4);if(phase<0){d=0;lift=0;}
 limb(58,107,52+d/2,120,53+d,138-lift,13);limb(102,107,108-d/2,121,107-d,138-(phase<0?0:4-lift),13);
 TexturePack.metal(37+d,134-lift,35,13,"9d8c65","3d3c31");TexturePack.metal(90-d,134-(phase<0?0:4-lift),35,13,"9d8c65","3d3c31");
 limb(50,66,33-d/3,88,24-d/2,105,10);limb(110,66,127+d/3,88,136+d/2,105,10);
 TexturePack.metal(14-d/2,99,19,17,"8e7c56","3f3c30");TexturePack.metal(127+d/2,99,19,17,"8e7c56","3f3c30");
 TexturePack.metal(46,57,68,64,"b5a078","4d5140");
 TexturePack.metal(53,67,54,43,"8f7f5e","4c4434");TexturePack.gear(80,87,18);
 for(int i=0;i<5;i++){TexturePack.line(55+i*7,112,58+i*7,115,"c1a578",1);}
 TexturePack.pipe(80,50,80,61,11);TexturePack.metal(34,12,92,49,"b7a481","4b5445");
 TexturePack.metal(40,20,80,34,"777965","3f4a40");for(int x:new int[]{59,100}){TexturePack.ellipse(x-15,23,30,29,"3a3b30");TexturePack.ellipse(x-12,26,24,23,"283b36");if(blink){TexturePack.line(x-7,37,x+7,37,"b6d1a1",3);}else{g.setPaint(new RadialGradientPaint(new Point2D.Float(x,37),10,new float[]{0f,1f},new Color[]{c("e5f1c0"),c("669883")}));g.fillOval(x-10,27,20,20);TexturePack.ellipse(x-5,29,5,5,"f0e9c5");}}
 for(int x:new int[]{42,118}){bolt(x,19);bolt(x,53);}for(int x:new int[]{52,107})bolt(x,116);
 TexturePack.line(80,12,83,3,"77684e",3);TexturePack.ellipse(79,0,9,9,"e7ba6c");TexturePack.line(39,16,75,15,"e0c49a",1);TexturePack.line(49,60,78,59,"d0b38b",1);
 TexturePack.save(b,name);}
 static void ending()throws Exception{
 BufferedImage b=TexturePack.start(1280,720,123);Graphics2D g=g();g.setPaint(new GradientPaint(0,0,c("263842"),0,720,c("c29660")));g.fillRect(0,0,1280,720);g.setPaint(new RadialGradientPaint(new Point2D.Float(640,265),300,new float[]{0f,1f},new Color[]{new Color(230,197,122,140),new Color(230,197,122,0)}));g.fillOval(340,-35,600,600);
 for(int i=0;i<85;i++){int x=TexturePack.r.nextInt(1280),y=TexturePack.r.nextInt(270);TexturePack.ellipse(x,y,2,2,"e6d9aa");}
 for(int layer=0;layer<3;layer++){int floor=510+layer*90;String[] colors={"6c776a","49564e","292f2b"};for(int x=-25;x<1280;){int w=35+TexturePack.r.nextInt(85),h=70+TexturePack.r.nextInt(200);TexturePack.rect(x,floor-h,w,h+180,colors[layer]);if(layer>0){TexturePack.rect(x+10,floor-h-18,w-20,20,colors[layer]);TexturePack.line(x+w/2,floor-h-18,x+w/2,floor-h-50,colors[layer],4);}for(int a=x+8;a<x+w-5;a+=15)for(int y=floor-h+12;y<floor-10;y+=20)if(TexturePack.r.nextInt(3)!=0)TexturePack.rect(a,y,5,9,layer==2?"c7ad71":"9b966b");x+=w+5;}}
 for(int x:new int[]{160,390,860,1100}){TexturePack.pipe(x,460,x,710,22);TexturePack.ellipse(x-5,452,11,11,"e4cc89");}
 TexturePack.grit(1280,720,16000);ExtendedArt.vignette(g);TexturePack.save(b,"ending");
 }
 static void generate()throws Exception{frame("robot",-1,false);for(int i=0;i<4;i++)frame("walk"+i,i,false);frame("blink",-1,true);ending();}
}