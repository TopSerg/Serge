package com.company;
import java.util.*;
import java.util.prefs.Preferences;
/** Quest progression, inventory, puzzle rules and save migration. */
final class QuestState {
 boolean persist=true; int room=0; int[] valves={0,0,0},relay={0,0,0,0},dials={0,0,0},pipes={1,1,2,1,1,1,3,1,1}; int sequence=0;
 Set<String> bag=new LinkedHashSet<>(),flags=new HashSet<>();
 static final String[] ROOMS={"SCRAP YARD","BOILER HOUSE","WORKSHOP","SIGNAL TOWER","SKY DOCK","TRAM STATION","CITY ARCHIVE","PUMP CHAMBER","OBSERVATORY"};
 static final Map<String,String> NAMES=Map.ofEntries(Map.entry("wrench","Wrench"),Map.entry("wire","Copper wire"),Map.entry("coil","Coil"),Map.entry("fuse","Fuse"),Map.entry("cell","Power cell"),Map.entry("badge","Transit token"),Map.entry("can","Oil can"),Map.entry("oil","Filled oil can"),Map.entry("key","Archive key"),Map.entry("gear","Drive gear"),Map.entry("lens","Signal lens"),Map.entry("chart","Star chart"));
 static final int[] PIPE_MASK={10,10,12,6,10,9,3,10,10};
 static final int[] CODE={2,0,3,1,2};
 boolean has(String a){return bag.contains(a);} boolean done(String a){return flags.contains(a);}
 void take(String a){bag.add(a);flags.add("taken:"+a);}
 boolean combine(String a,String b){if(has(a)&&has(b)&&!a.equals(b)&&Set.of(a,b).equals(Set.of("wire","coil"))){bag.remove(a);bag.remove(b);take("cell");return true;}return false;}
 boolean use(String item,String target){
 if(!has(item))return false;
 if(item.equals("wrench")&&target.equals("hatch")){flags.add("hatch");return true;}
 if(item.equals("fuse")&&target.equals("socket")&&done("steam")){bag.remove(item);flags.add("power");return true;}
 if(item.equals("cell")&&target.equals("console")&&done("power")){bag.remove(item);flags.add("console");return true;}
 if(item.equals("badge")&&target.equals("gate")&&done("signal")){bag.remove(item);flags.add("dock");return true;}
 if(item.equals("can")&&target.equals("barrel")){bag.remove(item);take("oil");return true;}
 if(item.equals("oil")&&target.equals("keeper")){bag.remove(item);flags.add("keeper");take("key");return true;}
 if(item.equals("key")&&target.equals("cabinet")){bag.remove(item);flags.add("cabinet");take("chart");return true;}
 if(item.equals("gear")&&target.equals("drive")){bag.remove(item);flags.add("drive");return true;}
 if(item.equals("lens")&&target.equals("telescope")){bag.remove(item);flags.add("lens");return true;}
 return false;
 }
 void valve(int i){if(!done("steam")){valves[i]=(valves[i]+1)%4;if(Arrays.equals(valves,new int[]{2,1,3}))flags.add("steam");}}
 void relay(int i){if(done("console")&&!done("signal")){relay[i]^=1;relay[(i+1)%4]^=1;if(Arrays.equals(relay,new int[]{1,0,1,0})){flags.add("signal");take("badge");}}}
 void dial(int i){if(done("cabinet")&&!done("archive")){dials[i]=(dials[i]+1)%4;if(Arrays.equals(dials,new int[]{3,1,2})){flags.add("archive");take("lens");}}}
 static int rotate(int mask,int times){for(int i=0;i<times;i++)mask=((mask<<1)&15)|(mask>>3);return mask;}
 int mask(int i){return rotate(PIPE_MASK[i],pipes[i]);}
 boolean pipesConnected(){
  for(int i=0;i<9;i++){int x=i%3,y=i/3,m=mask(i);
   for(int dir=0;dir<4;dir++){int nx=x+new int[]{0,1,0,-1}[dir],ny=y+new int[]{-1,0,1,0}[dir];boolean open=(m&(1<<dir))!=0;
    if(nx<0||nx>2||ny<0||ny>2){if(open!=(i==0&&dir==3||i==8&&dir==1))return false;}
    else if(open!=((mask(ny*3+nx)&(1<<((dir+2)%4)))!=0))return false;
   }
  }
  Set<Integer> visited=new HashSet<>();ArrayDeque<Integer> q=new ArrayDeque<>();q.add(0);visited.add(0);
  while(!q.isEmpty()){int i=q.remove();for(int dir=0;dir<4;dir++){if((mask(i)&(1<<dir))==0)continue;int x=i%3+new int[]{0,1,0,-1}[dir],y=i/3+new int[]{-1,0,1,0}[dir];if(x>=0&&x<3&&y>=0&&y<3&&visited.add(y*3+x))q.add(y*3+x);}}
  return visited.size()==9;
 }
 void pipe(int i){if(done("drive")&&!done("pump")){pipes[i]=(pipes[i]+1)%4;if(pipesConnected())flags.add("pump");}}
 boolean signal(int i){if(!done("lens")||done("stars"))return false;if(CODE[sequence]!=i){sequence=i==CODE[0]?1:0;return false;}if(++sequence==CODE.length){flags.add("stars");return true;}return true;}
 boolean finish(){if(!done("stars"))return false;flags.add("win");return true;}
 boolean canEnter(int i){return i>=0&&i<ROOMS.length&&(i<=1||i==2&&done("steam")||i==3&&done("power")||i==4&&done("signal")||i==5&&done("dock")||i==6&&done("keeper")||i==7&&done("archive")||i==8&&done("pump"));}
 String hint(){
 if(!has("wrench"))return "Search the scrap pile for a tool.";if(!done("hatch"))return "The bolted hatch needs a tool.";if(!done("taken:wire"))return "Search inside the open hatch.";
 if(!done("steam"))return "The pressure plate in the boiler room shows the three settings.";if(!done("power"))return "Find a fuse in the workshop and fit it into the socket.";if(!done("console"))return "Combine copper wire and a coil, then power the tower console.";if(!done("signal"))return "Toggle pairs of relays to match the etched pattern.";if(!done("dock"))return "Use the transit token at the dock gate.";
 if(!done("keeper"))return has("oil")?"Give the filled oil can to the station keeper.":has("can")?"Fill the oil can at the station barrel.":"Talk to the stranded courier at the dock.";
 if(!done("cabinet"))return "Use the archive key on the cabinet.";if(!done("archive"))return "Read the star chart: the archive lock uses the first three numbers.";if(!done("drive"))return "Take the spare gear in the archive and fit it in the pump drive.";
 if(!done("pump"))return "Rotate the nine pipe tiles so all connect from inlet to outlet without leaks.";
 if(!done("lens"))return "Install the archive lens in the telescope.";if(!done("stars"))return "Read the chart in your inventory. Enter its five symbols at the observatory.";
 return "Pull the final broadcast lever.";
 }
 String chart(){return "LOCK: III / I / II     SIGNAL: TRIANGLE / CIRCLE / STAR / SQUARE / TRIANGLE";}
 void save(){if(!persist)return;try{Preferences p=Preferences.userNodeForPackage(QuestState.class);p.put("serge3",room+";"+String.join(",",bag)+";"+String.join(",",flags)+";"+digits(valves)+";"+digits(relay)+";"+digits(dials)+";"+digits(pipes)+";"+sequence);p.flush();}catch(Exception ignored){}}
 static String digits(int[] a){StringBuilder b=new StringBuilder();for(int i:a)b.append(i);return b.toString();}
 static void decode(int[] a,String v){if(v.length()!=a.length)throw new IllegalArgumentException();for(int i=0;i<a.length;i++){a[i]=v.charAt(i)-'0';if(a[i]<0||a[i]>3)throw new IllegalArgumentException();}}
 static QuestState load(){QuestState s=new QuestState();try{Preferences p=Preferences.userNodeForPackage(QuestState.class);String data=p.get("serge3","");boolean old=data.isEmpty();if(old)data=p.get("serge2","");String[] a=data.split(";",-1);if(a.length==5||a.length==8){s.room=Math.max(0,Math.min(ROOMS.length-1,Integer.parseInt(a[0])));if(!a[1].isEmpty())s.bag.addAll(Arrays.asList(a[1].split(",")));if(!a[2].isEmpty())s.flags.addAll(Arrays.asList(a[2].split(",")));decode(s.valves,a[3]);decode(s.relay,a[4]);if(a.length==8){decode(s.dials,a[5]);decode(s.pipes,a[6]);s.sequence=Integer.parseInt(a[7]);if(s.sequence<0||s.sequence>CODE.length||s.sequence==CODE.length&&!s.done("stars"))s.sequence=0;}else if(s.flags.remove("win"))s.flags.add("dock");if(!s.canEnter(s.room))s.room=0;}}catch(Exception ignored){return new QuestState();}return s;}
 static void check(boolean b){if(!b)throw new AssertionError();}
 static void test(){QuestState s=new QuestState();check(!s.canEnter(2));s.take("wrench");check(s.use("wrench","hatch"));s.take("wire");s.valve(0);s.valve(0);s.valve(1);s.valve(2);s.valve(2);s.valve(2);check(s.canEnter(2));s.take("fuse");s.take("coil");check(s.combine("wire","coil")&&s.use("fuse","socket")&&s.canEnter(3)&&s.use("cell","console"));s.relay(0);s.relay(1);check(s.canEnter(4)&&s.use("badge","gate")&&s.canEnter(5)&&!s.done("win"));
 s.take("can");check(s.use("can","barrel")&&s.use("oil","keeper")&&s.canEnter(6)&&s.use("key","cabinet"));for(int i=0;i<3;i++)s.dial(0);s.dial(1);s.dial(2);s.dial(2);check(s.canEnter(7)&&s.has("lens"));s.take("gear");check(s.use("gear","drive")&&!s.pipesConnected());for(int i=0;i<9;i++)while(s.pipes[i]!=0&&!s.done("pump"))s.pipe(i);check(s.pipesConnected()&&s.canEnter(8));check(!s.finish()&&s.use("lens","telescope"));check(!s.signal(1));for(int a:CODE)check(s.signal(a));check(s.finish()&&s.done("win"));System.out.println("PASS: nine-room quest, inventory, gates, four puzzles and final broadcast");}
}