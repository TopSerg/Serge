package com.company;
import javax.swing.*;
/** Original desktop entry point, now launches the remastered chapter. */
public class Makaka {
 public static void main(String[] args) throws Exception {
 if(args.length>0&&args[0].equals("--test")){QuestState.test();RemasterDisplay.testUI();return;}
 if(args.length>0&&args[0].equals("--art")){TexturePack.main(new String[0]);return;}
 if(args.length>0&&args[0].equals("--render")){RemasterDisplay.renderPreviews();return;}
 SwingUtilities.invokeLater(()->{JFrame frame=new JFrame("SERGE / The Last Signal");frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setContentPane(new RemasterDisplay());frame.pack();frame.setMinimumSize(new java.awt.Dimension(800,500));frame.setLocationRelativeTo(null);frame.setVisible(true);});
 }
}