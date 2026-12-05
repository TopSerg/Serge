package com.company;
import java.awt.*;import java.awt.event.*;import java.awt.geom.*;import java.awt.image.*;import java.io.*;import java.util.*;import javax.imageio.ImageIO;import javax.swing.*;
/** Resizable Swing adventure with logical coordinates, hit testing and a persistent inventory. */
final class RemasterDisplay extends JPanel {
 static final int W=1280,H=720;
 static final Color PAPER=new Color(232,215,175),DARK=new Color(32,29,25),BRASS=new Color(154,125,78);
 final Map<String,BufferedImage> art=new HashMap<>();
 QuestState s; Move move=new Move(null,7,310,600); int tx=310,ty=600,face=1,tick=0; Runnable pending; String chosen="",msg="Find a way out of the silent city."; int messageUntil=240; int mx=-1,my=-1; boolean menu=true, hintMode=false;
 record Hot(String id,String name,Rectangle bounds,Runnable action){}
 java.util.List<Hot> hot=new ArrayList<>();
 final javax.swing.Timer timer;
 RemasterDisplay(){this(QuestState.load(),true);}
 RemasterDisplay(QuestState state,boolean animate){s=state;setPreferredSize(new Dimension(W,H));setBackground(DARK);setFocusable(true);for(int i=0;i<QuestState.ROOMS.length;i++)load("room"+i);for(String n:new String[]{"robot","wrench","wire","coil","fuse","cell","badge","hatch","valve"})load(n);for(String n:FinalChapter.EXTRA)load(n);for(String n:new String[]{"walk0","walk1","walk2","walk3","blink","ending"})load(n);
 MouseAdapter m=new MouseAdapter(){public void mouseMoved(MouseEvent e){Point p=logical(e);mx=p.x;my=p.y;setCursor(Cursor.getPredefinedCursor(hit(mx,my)!=null||my>=635?Cursor.HAND_CURSOR:Cursor.DEFAULT_CURSOR));repaint();}public void mouseExited(MouseEvent e){mx=-1;my=-1;repaint();}public void mousePressed(MouseEvent e){Point p=logical(e);click(p.x,p.y,e.getButton());}};addMouseListener(m);addMouseMotionListener(m);
 getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"),"menu");getActionMap().put("menu",new AbstractAction(){public void actionPerformed(ActionEvent e){menu=!menu;pending=null;repaint();}});getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("H"),"hint");getActionMap().put("hint",new AbstractAction(){public void actionPerformed(ActionEvent e){say(s.hint());}});
 timer=new javax.swing.Timer(20,e->{tick++;if(!menu&&!s.done("win")){int[] pos=move.getXY();if(tx!=pos[0])face=tx>pos[0]?1:-1;if(move.stepToward(tx,ty,7)&&pending!=null){Runnable a=pending;pending=null;a.run();s.save();}}repaint();});if(animate){timer.start();Soundscape.start();}getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("M"),"mute");getActionMap().put("mute",new AbstractAction(){public void actionPerformed(ActionEvent e){say(Soundscape.toggle()?"Sound muted.":"Sound enabled.");}});getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("L"),"language");getActionMap().put("language",new AbstractAction(){public void actionPerformed(ActionEvent e){LocaleText.russian=!LocaleText.russian;repaint();}});}
 static File textureFile(String n)throws Exception{
 File local=new File("textures",n+".png");
 if(local.isFile())return local;
 File base=new File(RemasterDisplay.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getParentFile();
 return new File(new File(base,"textures"),n+".png");
 }
 void load(String n){try{art.put(n,ImageIO.read(textureFile(n)));}catch(Exception e){throw new IllegalStateException("Missing texture: "+n,e);}}
 Point logical(MouseEvent e){double z=Math.min(getWidth()/(double)W,getHeight()/(double)H);return new Point((int)((e.getX()-(getWidth()-W*z)/2)/z),(int)((e.getY()-(getHeight()-H*z)/2)/z));}
 void say(String text){msg=text;messageUntil=tick+240;}
 void setRoom(int i){if(!s.canEnter(i)){say("Locked. Something is still missing.");return;}boolean right=i>s.room;s.room=i;int x=right?150:1100;move.setXY(x,580);tx=x;ty=580;pending=null;chosen="";say(QuestState.ROOMS[i]);s.save();}
 void item(String id,String text){if(s.done("taken:"+id)){say("Nothing else here.");return;}s.take(id);chosen="";say(text);}
 void interact(String target,String fail,String success){if(s.use(chosen,target)){chosen="";say(success);}else say(fail);}
 void add(String id,String n,int x,int y,int w,int h,Runnable a){hot.add(new Hot(id,n,new Rectangle(x,y,w,h),a));}
 void define(){hot.clear();if(s.room>0)add("back","Previous area",5,218,126,287,()->setRoom(s.room-1));if(s.room<QuestState.ROOMS.length-1)add("next","Next area",1149,218,126,287,()->setRoom(s.room+1));
 switch(s.room){
 case 0:
 if(!s.done("taken:wrench"))add("wrench","Scrap pile",145,340,170,155,()->item("wrench","A wrench. Still useful."));
 add("hatch","Bolted hatch",435,280,185,210,()->{if(!s.done("hatch"))interact("hatch","Four bolts. I need a tool.","The hatch is open. Copper wire inside.");else if(!s.done("taken:wire"))item("wire","Copper wire collected.");else say("An empty hatch.");});
 break;
 case 1:
 for(int i=0;i<3;i++){final int k=i;add("v"+i,"Pressure valve "+(i+1),180+i*160,320,100,100,()->{s.valve(k);say(s.done("steam")?"Steam pressure stabilized. The workshop is accessible.":"Pressure adjusted.");});}
 add("plate","Pressure specification",750,280,240,200,()->say("Etched into brass: II / I / III. Set the valves to these values."));break;
 case 2:
 if(!s.done("taken:fuse"))add("fuse","Spare fuse",180,375,130,100,()->item("fuse","A spare fuse."));
 if(!s.done("taken:coil"))add("coil","Copper coil",450,375,130,100,()->item("coil","A coil. It needs a copper lead."));
 add("socket","Power socket",760,280,185,180,()->{if(s.done("power"))say("The tower has power.");else interact("socket","Empty fuse socket.","The signal tower wakes up.");});break;
 case 3:
 add("console","Signal console",160,250,330,240,()->{if(s.done("console"))say("The relay controller is active.");else interact("console","The console needs a portable power cell.","Power cell connected. The relays are ready.");});
 for(int i=0;i<4;i++){final int k=i;add("r"+i,"Relay "+(i+1),677+i*78,330,70,100,()->{if(!s.done("console"))say("The control circuit is off.");else {s.relay(k);say(s.done("signal")?"Signal restored. Transit token released.":"A pair of relays switched.");}});}
 add("pattern","Relay target pattern",695,240,260,70,()->say("Target: ON / OFF / ON / OFF. Each lever flips itself and its neighbour."));break;
 case 4:
 add("gate","Transit gate",735,245,255,255,()->{if(s.done("dock"))say("The transit gate is open. Continue to the station.");else interact("gate","The gate reads an official transit token.","The dock gate opens. The tram station is beyond.");});break;
 }FinalChapter.hotspots(this);}
 Hot hit(int x,int y){for(Hot h:hot)if(h.bounds.contains(x,y))return h;return null;}
 void click(int x,int y,int button){if(x<0||x>=W||y<0||y>=H)return;
 if(s.persist)Soundscape.click();if(button==3){chosen="";pending=null;repaint();return;}
 if(menu||s.done("win")){if(x>=470&&x<=810&&y>=370&&y<=422){if(s.done("win")){s=new QuestState();move.setXY(310,600);tx=310;ty=600;chosen="";s.save();}menu=false;repaint();}else if(menu&&x>=470&&x<=810&&y>=440&&y<=492){s=new QuestState();move.setXY(310,600);tx=310;ty=600;chosen="";pending=null;s.save();menu=false;}return;}
 if(y<55){if(x>1150){menu=true;pending=null;}else if(x>1020){say(s.hint());}else if(x>880){say(Soundscape.toggle()?"Sound muted.":"Sound enabled.");}else if(x>770){LocaleText.russian=!LocaleText.russian;repaint();}return;}
 if(y>=635){int index=(x-190)/103;if(x>=190&&index>=0&&index<s.bag.size()){String a=new ArrayList<>(s.bag).get(index);if(a.equals("chart")){chosen="";say(s.chart());return;}if(!chosen.isEmpty()&&!chosen.equals(a)){if(s.combine(chosen,a)){chosen="";say("Copper lead + coil = a working power cell.");s.save();}else{chosen=a;say("Selected: "+QuestState.NAMES.get(a));}}else{chosen=chosen.equals(a)?"":a;if(!chosen.isEmpty())say("Selected: "+QuestState.NAMES.get(a));}}else chosen="";return;}
 define();Hot h=hit(x,y);if(h!=null){tx=Math.max(42,Math.min(1238,(int)h.bounds.getCenterX()));ty=540;pending=h.action;}else{tx=Math.max(42,Math.min(1238,x));ty=Math.max(535,Math.min(620,y));pending=null;chosen="";}}
 void draw(Graphics2D g,String n,int x,int y,int w,int h){g.drawImage(art.get(n),x,y,w,h,null);}
 void text(Graphics2D g,String s,int x,int y,int size,Color c){g.setFont(new Font("Serif",Font.BOLD,size));g.setColor(c);g.drawString(LocaleText.tr(s),x,y);}
 void center(Graphics2D g,String s,int x,int y,int size,Color c){g.setFont(new Font("Serif",Font.BOLD,size));g.setColor(c);String translated=LocaleText.tr(s);g.drawString(translated,x-g.getFontMetrics().stringWidth(translated)/2,y);}
 void panel(Graphics2D g,int x,int y,int w,int h){g.setColor(new Color(28,26,23,230));g.fillRoundRect(x,y,w,h,12,12);g.setColor(BRASS);g.setStroke(new BasicStroke(2));g.drawRoundRect(x,y,w,h,12,12);}
 void lamp(Graphics2D g,int x,int y,boolean on){g.setColor(on?new Color(166,221,151):new Color(65,49,39));g.fillOval(x-10,y-10,20,20);g.setColor(BRASS);g.drawOval(x-10,y-10,20,20);}
 void scene(Graphics2D g){draw(g,"room"+s.room,0,0,W,H);define();
 switch(s.room){case 0:if(!s.done("taken:wrench"))draw(g,"wrench",194,390,85,85);if(!s.done("hatch"))draw(g,"hatch",445,300,155,175);else{g.setColor(DARK);g.fillRoundRect(460,317,125,144,14,14);if(!s.done("taken:wire"))draw(g,"wire",476,340,93,93);}break;
 case 1:for(int i=0;i<3;i++){Graphics2D v=(Graphics2D)g.create();v.rotate(s.valves[i]*Math.PI/2,230+i*160,370);draw(v,"valve",180+i*160,320,100,100);v.dispose();panel(g,208+i*160,427,44,37);center(g,Integer.toString(s.valves[i]),230+i*160,453,23,PAPER);}lamp(g,942,320,s.done("steam"));break;
 case 2:if(!s.done("taken:fuse"))draw(g,"fuse",190,377,120,120);if(!s.done("taken:coil"))draw(g,"coil",451,375,112,112);panel(g,794,332,105,66);if(s.done("power"))draw(g,"fuse",810,330,75,75);else{g.setColor(BRASS);g.drawRect(813,353,68,25);}lamp(g,928,315,s.done("power"));break;
 case 3:panel(g,235,365,160,87);if(s.done("console"))draw(g,"cell",267,363,90,90);else center(g,"EMPTY",315,417,20,BRASS);panel(g,670,329,318,120);for(int i=0;i<4;i++){int x=712+i*78;lamp(g,x,353,s.relay[i]==1);g.setColor(BRASS);g.setStroke(new BasicStroke(7));g.drawLine(x,406,x+(s.relay[i]==1?15:-15),381);ellipse(g,x+(s.relay[i]==1?15:-15),381);center(g,""+(i+1),x,437,16,PAPER);}panel(g,700,252,250,50);center(g,"●  ○  ●  ○",825,285,23,PAPER);break;
 case 4:panel(g,793,333,150,95);center(g,"TOKEN",868,369,20,PAPER);lamp(g,868,403,s.done("dock"));break;}FinalChapter.draw(this,g);
 for(int j=0;j<20;j++){int x=(j*173+tick/2)%W,y=(j*71+tick/3)%505;g.setColor(new Color(221,200,152,45));g.fillOval(x,y,2,2);}
 int[] pos=move.getXY();int x=pos[0],y=pos[1];boolean walking=x!=tx||y!=ty;int bob=walking?(int)(Math.sin(tick*.35)*3):0;String sprite=walking?"walk"+((tick/5)%4):(tick%170>163?"blink":"robot");g.setColor(new Color(15,14,12,100));g.fillOval(x-48,y-13,96,19);if(face>0)draw(g,sprite,x-67,y-140+bob,134,148);else{Graphics2D a=(Graphics2D)g.create();a.translate(x*2,0);a.scale(-1,1);draw(a,sprite,x-67,y-140+bob,134,148);a.dispose();}
 Hot h=hit(mx,my);if(h!=null){g.setColor(new Color(232,215,175,145));g.setStroke(new BasicStroke(2));g.drawRoundRect(h.bounds.x,h.bounds.y,h.bounds.width,h.bounds.height,15,15);int xx=Math.max(115,Math.min(1165,(int)h.bounds.getCenterX()));panel(g,xx-110,Math.max(58,h.bounds.y-39),220,33);center(g,h.name,xx,Math.max(81,h.bounds.y-16),16,PAPER);}
 panel(g,12,9,1256,44);text(g,"SERGE  /  "+QuestState.ROOMS[s.room],28,39,22,PAPER);text(g,LocaleText.russian?"L  EN":"L  RU",780,38,17,PAPER);text(g,"M  SOUND",887,38,17,PAPER);text(g,"H  HINT",1030,38,19,PAPER);text(g,"ESC  MENU",1154,38,18,PAPER);
 if(tick<messageUntil){panel(g,115,584,1050,43);int fs=20;g.setFont(new Font("Serif",Font.BOLD,fs));while(g.getFontMetrics().stringWidth(LocaleText.tr(msg))>1010&&fs>12){g.setFont(new Font("Serif",Font.BOLD,--fs));}center(g,msg,640,612,fs,PAPER);}
 panel(g,12,636,1256,76);text(g,"INVENTORY",28,671,20,PAPER);text(g,"Click to use",28,694,14,BRASS);int idx=0;for(String item:s.bag){int ix=190+idx++*103;panel(g,ix,640,96,68);if(item.equals(chosen)){g.setColor(new Color(224,190,115));g.setStroke(new BasicStroke(3));g.drawRoundRect(ix,640,96,68,8,8);}draw(g,item,ix+25,640,47,47);String itemName=QuestState.NAMES.get(item);g.setFont(new Font("Serif",Font.BOLD,12));int fs=g.getFontMetrics().stringWidth(LocaleText.tr(itemName))>90?10:12;center(g,itemName,ix+48,700,fs,PAPER);}
 text(g,"RMB: cancel",1110,693,15,BRASS);}
 void ellipse(Graphics2D g,int x,int y){g.setColor(new Color(172,134,74));g.fillOval(x-8,y-8,16,16);}
 void overlay(Graphics2D g){if(s.done("win"))draw(g,"ending",0,0,W,H);g.setColor(new Color(14,15,14,s.done("win")?100:205));g.fillRect(0,0,W,H);panel(g,370,145,540,435);center(g,"S E R G E",640,224,53,PAPER);center(g,s.done("win")?"THE CITY BREATHES AGAIN":"T H E  L A S T  S I G N A L",640,272,23,BRASS);center(g,s.done("win")?"The little repair robot has restored the signal.":"A little repair robot in a silent industrial city.",640,322,19,PAPER);panel(g,470,370,340,52);center(g,s.done("win")?"PLAY AGAIN":"CONTINUE / PLAY",640,403,22,PAPER);if(!s.done("win")){panel(g,470,440,340,52);center(g,"NEW GAME",640,473,22,PAPER);}center(g,"Point and click  •  Inventory combinations  •  H for hints",640,543,16,BRASS);}
 @Override protected void paintComponent(Graphics gg){super.paintComponent(gg);Graphics2D g=(Graphics2D)gg.create();double z=Math.min(getWidth()/(double)W,getHeight()/(double)H);g.translate((getWidth()-W*z)/2,(getHeight()-H*z)/2);g.scale(z,z);g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);scene(g);if(menu||s.done("win"))overlay(g);g.dispose();}
 static void renderPreviews()throws Exception{new File("build/previews").mkdirs();RemasterDisplay p=new RemasterDisplay(new QuestState(),false);p.setSize(W,H);p.menu=false;for(int i=0;i<QuestState.ROOMS.length;i++){p.s.room=i;BufferedImage img=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);Graphics2D g=img.createGraphics();p.paint(g);g.dispose();ImageIO.write(img,"png",new File("build/previews/room"+i+".png"));}p.s.flags.add("win");BufferedImage ending=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);Graphics2D eg=ending.createGraphics();p.paint(eg);eg.dispose();ImageIO.write(ending,"png",new File("build/previews/ending.png"));System.out.println("Rendered all nine rooms and the ending");}
 // Exercise the same hit boxes and click handlers used during play.
 void testClick(int x,int y){
  click(x,y,1);
  int steps=0;
  while(pending!=null&&steps++<300){
   if(move.stepToward(tx,ty,7)){Runnable a=pending;pending=null;a.run();s.save();}
  }
  if(pending!=null)throw new AssertionError("Movement did not reach hotspot");
 }
 void select(String name){int k=new ArrayList<>(s.bag).indexOf(name);if(k<0)throw new AssertionError("Missing "+name);testClick(230+k*103,670);}
 static void testUI() throws Exception{
  QuestState state=new QuestState();state.persist=false;
  RemasterDisplay p=new RemasterDisplay(state,false);p.menu=false;p.setSize(W,H);
  p.testClick(240,420);p.select("wrench");p.testClick(510,400);p.testClick(510,400);
  p.testClick(1200,400);p.testClick(1200,400);if(state.room!=1)throw new AssertionError("Gate bypass");
  p.testClick(230,370);p.testClick(230,370);p.testClick(390,370);
  p.testClick(550,370);p.testClick(550,370);p.testClick(550,370);p.testClick(1200,400);
  p.testClick(240,420);p.testClick(505,420);p.select("wire");p.select("coil");
  p.select("fuse");p.testClick(850,400);p.testClick(1200,400);
  p.select("cell");p.testClick(300,400);p.testClick(710,385);p.testClick(790,385);p.testClick(1200,400);
  p.select("badge");FinalChapter.testUI(p,state);
  if(!state.done("win")||state.room!=8)throw new AssertionError("UI route did not finish");
  System.out.println("PASS: actual click hitboxes, movement, inventory selection, locked door, full UI quest");
 }}