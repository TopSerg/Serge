package com.company;
import java.awt.*;import java.awt.geom.*;
/** Second half of the adventure. All hotspots share the original movement and inventory handlers. */
final class FinalChapter {
 static final String[] EXTRA={"can","oil","key","gear","lens","chart","courier","keeper"};
 static void hotspots(RemasterDisplay p){QuestState s=p.s;switch(s.room){
 case 4:
 p.add("courier","Stranded courier",410,300,150,210,()->{if(!s.done("taken:can")){p.item("can","Courier: The keeper needs oil. Take my empty can.");}else p.say("Courier: The observatory went dark after the flood. Help the keeper.");});break;
 case 5:
 p.add("barrel","Oil reservoir",180,285,185,215,()->{if(s.done("taken:oil"))p.say("Reservoir: the can is already filled.");else p.interact("barrel","A reservoir of lubricating oil. I need a container.","Oil can filled.");});
 p.add("keeper","Station keeper",780,285,180,220,()->{if(s.done("keeper"))p.say("Keeper: My joints work again. The archive has the plans for the city's signal.");else p.interact("keeper","Keeper: My joints are seized. Could you bring me oil?","Keeper: Thank you. Here is the archive key.");});break;
 case 6:
 p.add("cabinet","Locked archive cabinet",155,220,210,270,()->{if(s.done("cabinet"))p.say(s.chart());else p.interact("cabinet","A locked cabinet. The station keeper may have a key.","A star chart! It contains the lock settings and the broadcast code.");});
 if(!s.done("taken:gear"))p.add("gear","Spare drive gear",420,365,140,110,()->p.item("gear","A spare drive gear. Heavy, but useful."));
 for(int i=0;i<3;i++){final int k=i;p.add("dial"+i,"Archive dial "+(i+1),700+i*91,325,78,100,()->{if(!s.done("cabinet"))p.say("The cabinet must be unlocked first.");else{s.dial(k);p.say(s.done("archive")?"The archive safe opens. A signal lens is inside.":"The dial clicks into place.");}});}break;
 case 7:
 p.add("drive","Pump drive",150,270,270,220,()->{if(s.done("drive"))p.say("The drive is restored. Connect the pipe network.");else p.interact("drive","The pump is missing a drive gear.","Gear installed. The pressure grid is ready.");});
 for(int i=0;i<9;i++){final int k=i;p.add("pipe"+i,"Rotate pipe "+(i+1),710+(i%3)*78,240+(i/3)*78,76,76,()->{if(!s.done("drive"))p.say("The grid has no pressure. Repair the pump drive.");else{s.pipe(k);p.say(s.done("pump")?"Water is flowing. The flooded observatory is accessible.":"Pipe rotated. Connect the left inlet to the right outlet.");}});}break;
 case 8:
 p.add("telescope","Signal telescope",180,200,315,285,()->{if(s.done("lens"))p.say("Telescope aligned. The star chart contains the signal sequence.");else p.interact("telescope","The telescope is missing its focusing lens.","Lens installed. The transmitter can now read the star code.");});
 for(int i=0;i<4;i++){final int k=i;p.add("star"+i,new String[]{"Circle","Square","Triangle","Star"}[i],655+i*83,330,75,90,()->{if(!s.done("lens"))p.say("Install the lens first.");else if(s.done("stars"))p.say("The signal is locked. Pull the broadcast lever.");else{boolean correct=s.signal(k);p.say(s.done("stars")?"Signal authenticated. Pull the broadcast lever.":correct?"Signal accepted. Continue the sequence.":"Wrong signal. Sequence restarted.");}});}
 p.add("broadcast","Broadcast lever",1045,260,125,235,()->{if(s.finish())p.say("The last signal reaches every tower. The city wakes.");else p.say("The transmitter needs the complete signal sequence.");});break;
 }}
 static void draw(RemasterDisplay p,Graphics2D g){QuestState s=p.s;switch(s.room){
 case 4:p.draw(g,"courier",398,300,185,210);if(s.done("dock")){g.setColor(new Color(32,40,35));g.fillRoundRect(746,258,245,242,14,14);p.center(g,"OPEN",870,290,24,p.PAPER);p.lamp(g,870,420,true);}break;
 case 5:p.draw(g,"keeper",780,300,185,210);p.lamp(g,920,320,s.done("keeper"));if(s.done("taken:oil"))p.center(g,"EMPTY",271,401,21,p.PAPER);else p.center(g,"OIL",271,401,21,p.PAPER);break;
 case 6:
 if(s.done("cabinet")){g.setColor(p.DARK);g.fillRoundRect(173,237,174,237,10,10);p.draw(g,"chart",208,300,105,125);}
 if(!s.done("taken:gear"))p.draw(g,"gear",434,365,120,120);
 p.panel(g,690,309,285,133);for(int i=0;i<3;i++){int x=739+i*91;p.draw(g,"valve",x-34,331,68,68);p.center(g,Integer.toString(s.dials[i]),x,428,23,p.PAPER);}p.lamp(g,950,279,s.done("archive"));break;
 case 7:
 if(s.done("drive"))p.draw(g,"gear",232,321,118,118);else{p.panel(g,231,324,118,118);p.center(g,"EMPTY",290,392,19,p.BRASS);}
 p.panel(g,686,216,282,279);int col=s.done("pump")?0x8bc49b:0xc39960;
 g.setColor(new Color(col));g.setStroke(new BasicStroke(12,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.drawLine(669,278,710,278);g.drawLine(944,434,983,434);
 for(int i=0;i<9;i++){int x=710+i%3*78,y=240+i/3*78;g.setColor(new Color(60,53,43));g.fillRoundRect(x,y,74,74,8,8);g.setColor(p.BRASS);g.setStroke(new BasicStroke(1.5f));g.drawRoundRect(x,y,74,74,8,8);int m=s.mask(i);int cx=x+37,cy=y+37;for(int a=0;a<4;a++)if((m&(1<<a))!=0){int ex=cx+new int[]{0,38,0,-38}[a],ey=cy+new int[]{-38,0,38,0}[a];g.setColor(new Color(32,26,23));g.setStroke(new BasicStroke(21,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.drawLine(cx,cy,ex,ey);g.setColor(new Color(col));g.setStroke(new BasicStroke(13,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.drawLine(cx,cy,ex,ey);}g.setColor(new Color(col));g.fillOval(cx-10,cy-10,20,20);}
 p.center(g,"IN",668,259,16,p.PAPER);p.center(g,"OUT",984,467,16,p.PAPER);break;
 case 8:
 if(s.done("lens"))p.draw(g,"lens",288,294,100,100);
 p.panel(g,640,315,352,123);for(int i=0;i<4;i++){int x=692+i*83;p.panel(g,x-33,332,66,79);p.center(g,new String[]{"○","□","△","★"}[i],x,384,35,p.PAPER);}
 for(int i=0;i<5;i++)p.lamp(g,700+i*50,275,s.sequence>i);
 p.lamp(g,1100,300,s.done("stars"));if(s.done("stars")){g.setColor(new Color(168,222,174,80));g.fillOval(1061,325,80,80);}break;
 }}
 static void testUI(RemasterDisplay p,QuestState s){
 p.testClick(850,400);p.testClick(475,400);p.testClick(1200,400);p.select("can");p.testClick(270,390);p.select("oil");p.testClick(865,400);p.testClick(1200,400);
 p.select("key");p.testClick(250,380);p.testClick(490,410);for(int i=0;i<3;i++)p.testClick(739,375);p.testClick(830,375);p.testClick(921,375);p.testClick(921,375);p.testClick(1200,400);
 p.select("gear");p.testClick(290,380);for(int i=0;i<9;i++)while(s.pipes[i]!=0&&!s.done("pump"))p.testClick(745+i%3*78,275+i/3*78);p.testClick(1200,400);
 p.select("lens");p.testClick(340,350);p.testClick(775,375);for(int i:QuestState.CODE)p.testClick(692+i*83,375);p.testClick(1100,400);
 if(!s.done("win")||s.room!=8)throw new AssertionError("Full click route did not finish");
 }
}