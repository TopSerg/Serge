package com.company;
import java.util.*;
import java.util.prefs.Preferences;
/** Persistent quest logic, independent of Swing and textures. */
final class QuestState {
 boolean persist=true; int room=0; int[] valves={0,0,0}; int[] relay={0,0,0,0}; Set<String> bag=new LinkedHashSet<>(),flags=new HashSet<>();
 static final String[] ROOMS={"SCRAP YARD","BOILER HOUSE","WORKSHOP","SIGNAL TOWER","SKY DOCK"};
 static final Map<String,String> NAMES=Map.of("wrench","Wrench","wire","Copper wire","coil","Coil","fuse","Fuse","cell","Power cell","badge","Transit token");
 boolean has(String a){return bag.contains(a);} boolean done(String a){return flags.contains(a);}
 void take(String a){bag.add(a);flags.add("taken:"+a);}
 boolean combine(String a,String b){if(has(a)&&has(b)&&!a.equals(b)&&Set.of(a,b).equals(Set.of("wire","coil"))){bag.remove(a);bag.remove(b);take("cell");return true;}return false;}
 boolean use(String item,String target){
 if(!has(item))return false;
 if(item.equals("wrench")&&target.equals("hatch")){flags.add("hatch");return true;}
 if(item.equals("fuse")&&target.equals("socket")&&done("steam")){bag.remove(item);flags.add("power");return true;}
 if(item.equals("cell")&&target.equals("console")&&done("power")){bag.remove(item);flags.add("console");return true;}
 if(item.equals("badge")&&target.equals("gate")&&done("signal")){bag.remove(item);flags.add("win");return true;}
 return false;
 }
 void valve(int i){if(!done("steam")){valves[i]=(valves[i]+1)%4;if(Arrays.equals(valves,new int[]{2,1,3}))flags.add("steam");}}
 void relay(int i){if(done("console")&&!done("signal")){relay[i]^=1;relay[(i+1)%4]^=1;if(Arrays.equals(relay,new int[]{1,0,1,0})){flags.add("signal");take("badge");}}}
 boolean canEnter(int i){return i>=0&&i<5&&(i<=1||i==2&&done("steam")||i==3&&done("power")||i==4&&done("signal"));}
 String hint(){if(!has("wrench"))return "Search the scrap pile for a tool.";if(!done("hatch"))return "The bolted hatch needs a tool.";if(!done("steam"))return "The pressure plate in the boiler room shows the three settings.";if(!done("power"))return "Find a fuse in the workshop and fit it into the socket.";if(!done("console"))return "Combine copper wire and a coil, then power the tower console.";if(!done("signal"))return "Toggle pairs of relays to match the etched pattern.";return "Use the transit token at the dock gate.";}
 void save(){if(!persist)return;try{Preferences p=Preferences.userNodeForPackage(QuestState.class);p.put("serge2",room+";"+String.join(",",bag)+";"+String.join(",",flags)+";"+digits(valves)+";"+digits(relay));p.flush();}catch(Exception ignored){}}
 static String digits(int[] a){StringBuilder b=new StringBuilder();for(int i:a)b.append(i);return b.toString();}
 static QuestState load(){QuestState s=new QuestState();try{String[] a=Preferences.userNodeForPackage(QuestState.class).get("serge2","").split(";",-1);if(a.length==5){s.room=Math.max(0,Math.min(4,Integer.parseInt(a[0])));if(!a[1].isEmpty())s.bag.addAll(Arrays.asList(a[1].split(",")));if(!a[2].isEmpty())s.flags.addAll(Arrays.asList(a[2].split(",")));for(int i=0;i<3;i++)s.valves[i]=a[3].charAt(i)-'0';for(int i=0;i<4;i++)s.relay[i]=a[4].charAt(i)-'0';}}catch(Exception ignored){return new QuestState();}return s;}
 static void test(){QuestState s=new QuestState();if(s.canEnter(2))throw new AssertionError();s.take("wrench");if(!s.use("wrench","hatch"))throw new AssertionError();s.take("wire");s.valve(0);s.valve(0);s.valve(1);s.valve(2);s.valve(2);s.valve(2);if(!s.canEnter(2))throw new AssertionError();s.take("fuse");s.take("coil");if(!s.combine("wire","coil")||!s.use("fuse","socket")||!s.canEnter(3)||!s.use("cell","console"))throw new AssertionError();s.relay(0);s.relay(1);if(!s.canEnter(4)||!s.use("badge","gate")||!s.done("win"))throw new AssertionError();System.out.println("PASS: complete quest, gating, combining, both puzzles, ending");}
}