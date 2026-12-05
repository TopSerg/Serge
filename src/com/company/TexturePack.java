package com.company;
import java.awt.*;import java.awt.geom.*;import java.awt.image.*;import java.io.*;import java.nio.file.*;import java.util.*;import javax.imageio.ImageIO;
/** Original procedural illustrations, exported to replaceable transparent PNG sprites and painted scene plates. */
final class TexturePack {
 static Graphics2D g; static Random r; static final Color INK=new Color(34,30,26);
 static Color c(String s){return Color.decode("#"+s);}
 static void rect(int x,int y,int w,int h,String a){g.setColor(c(a));g.fillRect(x,y,w,h);}
 static void line(int x,int y,int x2,int y2,String a,float w){g.setColor(c(a));g.setStroke(new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.drawLine(x,y,x2,y2);}
 static void ellipse(int x,int y,int w,int h,String a){g.setColor(c(a));g.fillOval(x,y,w,h);}
 static void metal(int x,int y,int w,int h,String a,String b){g.setPaint(new GradientPaint(x,y,c(a),x+w,y+h,c(b)));g.fillRoundRect(x,y,w,h,12,12);g.setColor(INK);g.setStroke(new BasicStroke(3));g.drawRoundRect(x,y,w,h,12,12);for(int xx:new int[]{x+8,x+w-12})for(int yy:new int[]{y+8,y+h-12}){ellipse(xx,yy,5,5,"211e18");line(xx,yy,xx+4,yy+1,"b0a078",1);}}
 static void pipe(int x,int y,int x2,int y2,int w){line(x,y,x2,y2,"292620",w+7);line(x,y,x2,y2,"6c5040",w);line(x-2,y-2,x2-2,y2-2,"a17d53",w/4f);for(int i=1;i<4;i++){int a=x+(x2-x)*i/4,b=y+(y2-y)*i/4;if(x==x2)metal(a-w/2-5,b-5,w+10,10,"98764d","514139");else if(y==y2)metal(a-5,b-w/2-5,10,w+10,"98764d","514139");}}
 static void gear(int x,int y,int rad){Path2D p=new Path2D.Double();for(int i=0;i<48;i++){double a=i*Math.PI/24;int q=i%4==0||i%4==3?rad:rad-8;double xx=x+q*Math.cos(a),yy=y+q*Math.sin(a);if(i==0)p.moveTo(xx,yy);else p.lineTo(xx,yy);}p.closePath();g.setPaint(new GradientPaint(x-rad,y-rad,c("b19055"),x+rad,y+rad,c("514033")));g.fill(p);g.setColor(INK);g.setStroke(new BasicStroke(3));g.draw(p);ellipse(x-rad/2,y-rad/2,rad,rad,"3a3028");ellipse(x-9,y-9,18,18,"b7a16d");}
 static BufferedImage start(int w,int h,long seed){BufferedImage b=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);r=new Random(seed);return b;}
 static void save(BufferedImage b,String name)throws Exception{g.dispose();ImageIO.write(b,"png",new File("textures",name+".png"));}
 static void grit(int w,int h,int n){for(int i=0;i<n;i++){int x=r.nextInt(w),y=r.nextInt(h);g.setColor(new Color(r.nextBoolean()?220:18,r.nextBoolean()?169:19,65,r.nextInt(26)+5));g.fillRect(x,y,r.nextInt(8)+1,r.nextInt(3)+1);}}
 static void sign(int x,int y,String s){metal(x,y,190,43,"b5a477","796447");g.setColor(INK);g.setFont(new Font("Serif",Font.BOLD,19));g.drawString(s,x+13,y+28);}
 static void door(int x,int y){metal(x,y,126,287,"80795c","40372e");metal(x+12,y+13,102,262,"574e3c","252621");for(int a=0;a<6;a++)line(x+22,y+35+a*35,x+100,y+35+a*35,"817157",3);ellipse(x+86,y+133,15,15,"b8a467");}
 static void window(int x,int y,int w,int h){g.setColor(INK);g.fillRoundRect(x-8,y-8,w+16,h+16,40,40);g.setPaint(new GradientPaint(x,y,c("d7b87d"),x,y+h,c("586963")));g.fillRoundRect(x,y,w,h,32,32);for(int a=0;a<12;a++){int bx=x+r.nextInt(w-12);int bh=20+r.nextInt(h/2);rect(bx,y+h-bh,12+r.nextInt(18),bh,"625f4e");}line(x+w/2,y,x+w/2,y+h,"3b3730",7);line(x,y+h/2,x+w,y+h/2,"3b3730",7);}
 static void machine(int x,int y,int w,int h,int variant){metal(x,y,w,h,"867052","413c31");metal(x+15,y+18,w-30,h-40,"514e42","282b26");if(variant%2==0){gear(x+w/2,y+h/2,Math.min(w,h)/3);}else{ellipse(x+w/2-40,y+32,80,80,"b6a377");ellipse(x+w/2-33,y+39,66,66,"423c32");for(int i=0;i<9;i++){double a=(i*.30)+3.45;line(x+w/2+(int)(25*Math.cos(a)),y+72+(int)(25*Math.sin(a)),x+w/2+(int)(31*Math.cos(a)),y+72+(int)(31*Math.sin(a)),"d1b981",2);}line(x+w/2,y+72,x+w/2+19,y+54,"e7ba6c",3);}for(int i=0;i<4;i++)ellipse(x+22+i*23,y+h-28,10,10,i==1?"ba9f53":"302c25");}
 static void scene(int id)throws Exception{BufferedImage b=start(1280,720,890+id);String[][] palettes={{"a89976","565b50"},{"887755","3d4c46"},{"9a7953","57483a"},{"627d76","384943"},{"b1a27e","586e69"}};String[] pal=palettes[id];g.setPaint(new GradientPaint(0,0,c(pal[0]),0,540,c(pal[1])));g.fillRect(0,0,1280,720);
 if(id==0||id==4){for(int i=0;i<37;i++){int x=i*37+r.nextInt(20),h=90+r.nextInt(240);rect(x,400-h,29+r.nextInt(55),h,"65695b");for(int yy=400-h+14;yy<389;yy+=19)rect(x+8,yy,5,8,"a79868");if(i%3==0)pipe(x+12,400-h,x+12,370-h,8);}g.setColor(new Color(220,190,140,38));g.fillOval(620,20,280,280);}
 else {for(int yy=25;yy<510;yy+=57){for(int xx=-60+(yy%2)*30;xx<1280;xx+=145){g.setColor(new Color(31,29,25,55));g.drawRect(xx,yy,142,54);line(xx+3,yy+2,xx+138,yy+2,"9e8a65",1);}}window(340,92,245,200);window(700,75,170,235);}
 for(int x:new int[]{45,610,1080}){metal(x,0,31,525,"796f55","3e3930");}
 pipe(0,59,1280,59,24);pipe(95,65,95,490,28);pipe(1030,64,1030,465,18);
 for(int i=0;i<5;i++){int x=125+i*220;line(x,0,x,75,"2d302a",2);ellipse(x-18,73,36,13,"c0a76e");}
 for(int i=0;i<5;i++)gear(150+i*225,130+(i%2)*32,18+i%3*7);
 if(id==0){for(int i=0;i<19;i++){int x=110+r.nextInt(260),y=330+r.nextInt(150);gear(x,y,12+r.nextInt(29));}machine(430,250,195,265,0);sign(755,245,"SALVAGE / 07");}
 if(id==1){for(int i=0;i<3;i++){int x=170+i*160;metal(x,215,120,295,"97805a","514437");pipe(x+60,205,x+60,65,22);}machine(755,270,240,240,1);sign(680,160,"PRESSURE");}
 if(id==2){metal(150,350,460,150,"876e4b","3c372c");for(int x=175;x<570;x+=44){gear(x,326,15);line(x,365,x,492,"393329",2);}machine(730,245,245,270,0);sign(750,185,"REPAIR SHOP");}
 if(id==3){machine(155,205,340,315,1);machine(660,200,330,315,0);pipe(470,250,660,250,26);sign(545,100,"RELAY / 04");}
 if(id==4){for(int i=0;i<9;i++)line(0+i*160,505,200+i*130,280,"494d43",3);machine(170,300,215,210,0);metal(720,235,285,270,"827b63","383f39");sign(755,185,"SKY TRANSIT");}
 g.setPaint(new GradientPaint(0,505,c("756751"),0,720,c("292824")));g.fillRect(0,505,1280,215);for(int y=510;y<720;y+=(y-470)/5+9)line(0,y,1280,y,"3a342a",2);for(int x=-900;x<2100;x+=110)line(640+(x-640)/5,505,x,720,"4c4334",2);rect(0,495,1280,13,"302d26");
 if(id>0)door(5,218);door(1149,218);grit(1280,720,28000);
 g.setPaint(new RadialGradientPaint(new Point2D.Float(640,350),730,new float[]{0f,.65f,1f},new Color[]{new Color(0,0,0,0),new Color(0,0,0,0),new Color(18,16,13,150)}));g.fillRect(0,0,1280,720);save(b,"room"+id);}
 static void sprite(String name)throws Exception{BufferedImage b=start(160,160,name.hashCode());switch(name){case "robot":line(55,91,46,132,"292824",17);line(100,91,109,132,"292824",17);metal(32,128,35,15,"a68b56","51463a");metal(96,128,35,15,"a68b56","51463a");line(48,68,24,105,"352d26",13);line(108,68,132,105,"352d26",13);metal(47,55,66,65,"b49a68","594a37");gear(80,85,18);metal(39,12,82,52,"ae9b71","51493b");ellipse(50,27,24,22,"262d2a");ellipse(86,27,24,22,"262d2a");ellipse(56,32,11,11,"b7e0b0");ellipse(92,32,11,11,"b7e0b0");line(79,12,79,3,"544639",4);ellipse(75,0,9,9,"debc66");break;
 case "wrench":g.rotate(-.63,80,80);metal(69,34,22,108,"c0aa7b","625a49");ellipse(52,12,56,55,"ab9a73");g.setComposite(AlphaComposite.Clear);g.fillRect(73,5,14,30);g.setComposite(AlphaComposite.SrcOver);break;
 case "wire":for(int i=0;i<7;i++){g.setColor(c(i%2==0?"c68a56":"6f4432"));g.setStroke(new BasicStroke(7));g.drawOval(24+i*3,40+i*3,104-i*6,75-i*6);}line(115,100,145,131,"b97c51",7);break;
 case "coil":metal(45,28,70,105,"806c4b","433a2b");for(int i=0;i<10;i++)line(38,35+i*10,122,35+i*10,i%2==0?"c58b57":"784730",7);break;
 case "fuse":metal(44,55,72,50,"b3c9b0","577b74");metal(27,48,20,64,"b5a36d","554937");metal(113,48,20,64,"b5a36d","554937");line(50,80,110,80,"dbb572",4);break;
 case "cell":metal(35,25,90,111,"a5b39a","48685d");metal(60,12,40,20,"b7a06a","6e5f40");ellipse(55,54,50,50,"26362d");ellipse(66,65,28,28,"b7db9e");break;
 case "badge":gear(80,80,57);ellipse(45,45,70,70,"727c58");g.setColor(c("e7cd84"));g.setFont(new Font("Serif",Font.BOLD,42));g.drawString("S",66,95);break;
 case "hatch":metal(15,35,130,100,"8b7454","39362d");gear(80,85,29);break;
 case "valve":gear(80,80,57);for(int i=0;i<4;i++){double a=i*Math.PI/2;line(80,80,80+(int)(42*Math.cos(a)),80+(int)(42*Math.sin(a)),"8b5541",11);}ellipse(69,69,22,22,"c6a363");break;
 }save(b,name);}
 public static void main(String[] args)throws Exception{Files.createDirectories(Path.of("textures"));for(int i=0;i<5;i++)scene(i);for(String s:new String[]{"robot","wrench","wire","coil","fuse","cell","badge","hatch","valve"})sprite(s);ExtendedArt.finish();RobotArt.generate();Soundscape.generate();System.out.println("Generated 32 original PNG textures");}
}