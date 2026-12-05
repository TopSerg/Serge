package com.company;
import java.awt.*;import java.awt.geom.*;import java.awt.image.*;import java.io.*;import java.util.*;import javax.imageio.ImageIO;
/** Hand-composed Java2D scene art, baked into replaceable PNG files. */
final class ExtendedArt {
 static Graphics2D g(){return TexturePack.g;}
 static Color c(String s){return TexturePack.c(s);}
 static void metal(int x,int y,int w,int h,String a,String b){TexturePack.metal(x,y,w,h,a,b);}
 static void line(int x,int y,int x2,int y2,String a,float w){TexturePack.line(x,y,x2,y2,a,w);}
 static void pipe(int x,int y,int x2,int y2,int w){TexturePack.pipe(x,y,x2,y2,w);}
 static void gear(int x,int y,int r){TexturePack.gear(x,y,r);}
 static void oval(int x,int y,int w,int h,String a){TexturePack.ellipse(x,y,w,h,a);}
 static void rect(int x,int y,int w,int h,String a){TexturePack.rect(x,y,w,h,a);}
 static void beam(int x,int top,int bottom){metal(x,top,28,bottom-top,"756b54","302f2a");for(int y=top+20;y<bottom;y+=65){metal(x-4,y,36,13,"8e7854","383228");}}
 static void arch(int x,int y,int w,int h){Graphics2D g=g();g.setColor(c("242622"));g.fillRoundRect(x-14,y-14,w+28,h+28,w,w);g.setPaint(new GradientPaint(x,y,c("69807a"),x,y+h,c("d0ab71")));g.fillRoundRect(x,y,w,h,w,w);Shape old=g.getClip();g.clip(new RoundRectangle2D.Double(x,y,w,h,w,w));for(int i=0;i<18;i++){int bx=x+i*31,bh=40+TexturePack.r.nextInt(165);rect(bx,y+h-bh,24,bh,"4a574e");for(int yy=y+h-bh+13;yy<y+h-10;yy+=19)rect(bx+8,yy,5,8,"b69c65");}g.setClip(old);line(x+w/2,y+5,x+w/2,y+h,"3b3a31",8);line(x,y+h/2,x+w,y+h/2,"3b3a31",8);}
 static void lamp(int x,int y,int rad){Graphics2D g=g();g.setPaint(new RadialGradientPaint(new Point2D.Float(x,y),rad,new float[]{0f,.22f,1f},new Color[]{new Color(255,215,132,110),new Color(245,191,107,38),new Color(255,186,95,0)}));g.fillOval(x-rad,y-rad,2*rad,2*rad);oval(x-11,y-6,22,12,"e6be73");}
 static void floor(int id){Graphics2D g=g();g.setPaint(new GradientPaint(0,502,c(id==7?"475b53":"766449"),0,720,c("242823")));g.fillRect(0,502,1280,218);for(int y=507;y<720;y+=(y-470)/6+8)line(0,y,1280,y,"3a362d",2);for(int x=-1400;x<2700;x+=132)line(640+(x-640)/6,502,x,720,"4c4335",2);metal(0,492,1280,17,"81775d","2a2b26");}
 static void scene(int id)throws Exception{
 BufferedImage b=TexturePack.start(1280,720,1222+id);Graphics2D g=g();
 String[][] pal={{"7e8d82","353f3b"},{"a78a62","453c32"},{"455f60","263c3a"},{"354e56","1c3038"}};String[] p=pal[id-5];g.setPaint(new GradientPaint(0,0,c(p[0]),0,510,c(p[1])));g.fillRect(0,0,1280,720);
 for(int y=26;y<500;y+=46)for(int x=-75+((y/46)%2)*75;x<1280;x+=148){g.setColor(new Color(25,27,24,80));g.drawRect(x,y,146,44);g.setColor(new Color(199,180,132,22));g.drawLine(x+2,y+2,x+144,y+2);}
 arch(400,60,205,340);arch(655,62,220,340);for(int x:new int[]{140,630,1012,1120})beam(x,0,500);pipe(0,55,1280,55,24);pipe(1090,65,1090,500,24);pipe(92,65,92,497,19);
 if(id==5){metal(173,280,190,222,"877650","3f3c30");for(int i=0;i<4;i++)metal(170,303+i*51,195,14,"b09360","53483a");pipe(275,280,275,220,23);TexturePack.sign(420,181,"TRAM DEPOT");for(int i=0;i<4;i++){metal(405+i*43,391,37,106,"726c52","38392f");}metal(755,267,220,237,"827a61","404c42");}
 if(id==6){metal(155,220,210,270,"9b815b","433a2b");for(int i=0;i<4;i++){metal(168,237+i*57,183,48,"8e7951","54483a");oval(252,253+i*57,15,12,"c5ab68");}metal(405,350,181,145,"8f7951","463b30");for(int i=0;i<5;i++){int y=360+i*20;line(410,y,580,y,"bc9e6d",1);}metal(688,225,291,272,"827153","353830");TexturePack.sign(721,242,"CITY RECORDS");}
 if(id==7){for(int i=0;i<3;i++){pipe(110,110+i*66,650,110+i*66,22);pipe(590+i*18,110+i*66,590+i*18,490,20);}metal(150,270,270,225,"7b8068","303f37");gear(282,374,95);metal(675,200,310,300,"68775e","303b36");for(int i=0;i<7;i++)pipe(994,240+i*36,1070,240+i*36,13);TexturePack.sign(420,420,"PUMP / 09");}
 if(id==8){for(int i=0;i<55;i++){int x=TexturePack.r.nextInt(1280),y=TexturePack.r.nextInt(245);oval(x,y,TexturePack.r.nextInt(3)+1,2,"d6d4ad");}line(225,495,310,355,"353c33",23);line(395,495,310,355,"353c33",23);Graphics2D z=(Graphics2D)g.create();z.rotate(-.43,310,335);TexturePack.g=z;metal(179,283,282,95,"9e8d64","414d43");metal(168,275,45,110,"aca075","4d5949");metal(430,275,45,110,"8d835d","323d38");TexturePack.g=g;z.dispose();metal(629,207,376,290,"817d5e","313d38");TexturePack.sign(719,218,"STAR SIGNAL");metal(1043,260,127,235,"9f8760","37453c");line(1104,420,1080,350,"342f27",18);oval(1063,333,34,34,"a76c47");}
 floor(id);TexturePack.door(5,218);if(id<8)TexturePack.door(1149,218);for(int x:new int[]{270,660,980}){line(x,60,x,104,"282b27",3);metal(x-22,97,44,12,"a9956b","50473a");lamp(x,114,170);}
 TexturePack.grit(1280,720,22000);vignette(g);TexturePack.save(b,"room"+id);
 }
 static void vignette(Graphics2D g){g.setPaint(new RadialGradientPaint(new Point2D.Float(640,350),720,new float[]{0f,.55f,1f},new Color[]{new Color(0,0,0,0),new Color(0,0,0,0),new Color(11,14,12,175)}));g.fillRect(0,0,1280,720);}
 static void sprite(String n)throws Exception{BufferedImage b=TexturePack.start(160,160,n.hashCode());Graphics2D g=g();switch(n){
 case "can":case "oil":metal(40,55,85,80,"b19b69","4c6455");pipe(101,58,140,21,12);metal(45,28,30,34,"b29a6d","6a5139");if(n.equals("oil")){oval(61,76,45,42,"d4ba68");oval(69,83,29,25,"a46b37");}break;
 case "key":gear(55,51,30);metal(63,58,65,17,"d6b77c","846840");rect(116,73,11,24,"ac8b51");rect(96,73,9,16,"ac8b51");break;
 case "gear":gear(80,80,69);break;
 case "lens":oval(17,17,126,126,"4b4734");oval(24,24,112,112,"b9a372");oval(31,31,98,98,"395a63");g.setPaint(new GradientPaint(40,40,c("b3d6c6"),115,120,c("365967")));g.fillOval(36,36,88,88);oval(49,44,25,11,"e2f1d3");break;
 case "chart":metal(28,16,104,128,"d0b984","897653");for(int i=0;i<4;i++)line(43,39+i*20,117,39+i*20,"85704c",2);for(int i=0;i<5;i++){int x=43+i*17,y=118-i%2*13;oval(x,y,5,5,"3e5048");if(i>0)line(x-17,y+(i%2==0?-13:13),x,y,"5c5942",1);}break;
 case "courier":case "keeper":boolean keeper=n.equals("keeper");line(60,102,47,135,"292b26",16);line(99,102,112,135,"292b26",16);metal(31,129,40,16,"91835b","49483c");metal(93,129,40,16,"91835b","49483c");metal(39,53,82,72,keeper?"8d9974":"aa7950","434b3a");line(38,75,19,114,"4f4834",12);line(120,74,140,114,"4f4834",12);metal(30,14,100,47,"b1a176","535a45");oval(48,27,25,22,"263b36");oval(87,27,25,22,"263b36");oval(54,33,12,12,keeper?"cee5ad":"e8c175");oval(93,33,12,12,keeper?"cee5ad":"e8c175");if(keeper){metal(26,7,108,15,"587164","3c4b39");gear(79,87,22);}else{metal(45,4,70,15,"ae9362","6b5336");metal(50,76,60,25,"9a8563","524938");}break;
 }TexturePack.save(b,n);}
 static void finish()throws Exception{for(int i=5;i<9;i++)scene(i);for(String s:FinalChapter.EXTRA)sprite(s);System.out.println("Added four environments and eight original sprites");}
}