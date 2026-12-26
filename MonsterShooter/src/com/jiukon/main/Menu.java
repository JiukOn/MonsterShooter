package com.jiukon.main;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import com.jiukon.entity.Inventory;
import com.jiukon.graficos.PixelFont;
import com.jiukon.graficos.UI;
import com.jiukon.world.World;



public class Menu {
	
	public String[] Options = {"Novo jogo","Carregar","Controles","Sair"};
	
	public int currentOption = 0;
	public int maxOption = Options.length - 1;
	public boolean up,down, enter;
	public static boolean pause = false;
	
	public static boolean saveExists = false;
	public static boolean saveGame = false;
	public static boolean showControls = false;
	
	private static final String SAVE_FILE = "save.txt";
	private static final String RECORD_FILE = "record.txt";
	private static final String[][] CONTROLS = {
		{"WASD / Arrows","Move"},
		{"Mouse click or hold","Aim and shoot"},
		{"X / F","Shoot forward"},
		{"R","Reload"},
		{"Q / E / Wheel / 1 to 7","Switch weapon"},
		{"P","Pause"},
		{"0","Save game"}
	};
	
 public void tick() {
	 if(showControls) {
		 up = false;
		 down = false;
		 if(enter) {
			 enter = false;
			 showControls = false;
		 }
		 return;
	 }
	 
	 File file = new File(SAVE_FILE);
	 if(file.exists()) {
		 saveExists = true;
	 }else {
		 saveExists = false;
	 }
	 
	  if(up) {
		  up = false;
		  currentOption --;
		  if(currentOption < 0) {
			  currentOption = maxOption;
		  }
	  } else if(down) {
		  down = false;
		  currentOption ++;
		  if(currentOption > maxOption) {
			  currentOption = 0;
		  }
	  }
	  
	  if(enter) {
		  
		  enter = false;
		  if(Options[currentOption] == "Novo jogo" || Options[currentOption] == "Continuar" ) {
			  Sound.BackMusic.loop();
			  if(pause == false) {
				  UI.Points = 0;
				  UI.lapStart = 0;
				  Game.CUR_LEVEL = 1;
				  World.restartLevel("Map1.png");
			  }
			  Game.gameStatus = "Run";
			  pause = false;
			  
	}else if(Options[currentOption] == "Carregar"){
		  if(file.exists()) {
			  String saver = loadGame(10);
			  if(applySave(saver)) {
				  Sound.BackMusic.loop();
			  }
		  }
		  
	}else if(Options[currentOption] == "Controles") {
		  showControls = true;
	}else if(Options[currentOption] == "Sair") {
			   updateRecord();
			   System.exit(1);
		  }
	  }
 }
 
 public void render(Graphics g) {
	 Graphics2D g2 =  (Graphics2D) g;
	 if(pause == false) {
	 g.setColor(new Color(20, 10, 39));
	 }else {
		 g2.setColor(new Color(20, 10, 39,230));
	 }
     g.fillRect(0, 0, Game.Width *Game.Scale, Game.Height*Game.Scale);
     
     if(showControls) {
    	 renderControls(g);
    	 return;
     }
     
 	g.setFont(Game.MeltedMonster);
	g.setColor(new Color(85, 15, 140));
	g.drawString("Monster Shooter" , (Game.Width *Game.Scale - 470) / 2, (Game.Height*Game.Scale - 150) / 2);
	
	g.setFont(Game.OldBrothers);
	g.setColor(new Color(118, 35, 184));
	if(pause == false) {
	g.drawString("New Game" , (Game.Width *Game.Scale - 155) / 2, (Game.Height*Game.Scale - 30) / 2);
	}else {
	g.drawString("Continue" , (Game.Width *Game.Scale - 135) / 2, (Game.Height*Game.Scale - 30) / 2);
	}
	g.setColor(saveExists ? new Color(118, 35, 184) : new Color(62, 30, 92));
	g.drawString("Load Game" , (Game.Width *Game.Scale - 160) / 2, (Game.Height*Game.Scale + 50) / 2);
	g.setColor(new Color(118, 35, 184));
	g.drawString("Controls" , (Game.Width *Game.Scale - g.getFontMetrics().stringWidth("Controls")) / 2, (Game.Height*Game.Scale + 130) / 2);
	g.drawString("Exit" , (Game.Width *Game.Scale - 60) / 2, (Game.Height*Game.Scale + 210) / 2);
	
	if(UI.maxPoints > 0) {
		g.setFont(Game.OldBrothers.deriveFont(28f));
		drawCentered(g, "Record: " + UI.maxPoints, 530);
		g.setFont(Game.OldBrothers);
	}
	
	
	if(Options[currentOption] == "Novo jogo") {
		g2.setColor(new Color(118, 35, 184,200));
		g.drawString(">" , (Game.Width *Game.Scale - 210) / 2, (Game.Height*Game.Scale - 30) / 2);
	}else if(Options[currentOption] == "Carregar") {
		g2.setColor(new Color(118, 35, 184,200));
		g.drawString(">" , (Game.Width *Game.Scale - 225) / 2, (Game.Height*Game.Scale + 50) / 2);
	}else if(Options[currentOption] == "Controles") {
		g2.setColor(new Color(118, 35, 184,200));
		g.drawString(">" , (Game.Width *Game.Scale - 170) / 2, (Game.Height*Game.Scale + 130) / 2);
	}else if(Options[currentOption] == "Sair") {
		g2.setColor(new Color(118, 35, 184,200));
		g.drawString(">" , (Game.Width *Game.Scale - 115) / 2, (Game.Height*Game.Scale + 210) / 2);
	}
 }
 
 private void renderControls(Graphics g) {
	 Font text = Game.OldBrothers.deriveFont(34f);
	 g.setFont(Game.MeltedMonster);
	 g.setColor(new Color(85, 15, 140));
	 drawCentered(g, "Controls", 150);
	 
	 g.setFont(text);
	 for(int i = 0; i < CONTROLS.length; i++) {
		 int y = 225 + i * 44;
		 g.setColor(new Color(170, 90, 235));
		 drawText(g, CONTROLS[i][0], 480 - 30 - textWidth(g, CONTROLS[i][0]), y);
		 g.setColor(new Color(225, 191, 255));
		 g.drawString(CONTROLS[i][1], 480 + 30, y);
	 }
	 
	 g.setFont(Game.OldBrothers.deriveFont(28f));
	 g.setColor(new Color(118, 35, 184));
	 drawCentered(g, "Press ENTER to go back", 540);
 }
 
 public static void drawCentered(Graphics g, String text, int y) {
	 drawText(g, text, (Game.Width *Game.Scale - textWidth(g, text)) / 2, y);
 }
 
 private static int digitScale(Graphics g) {
	 return Math.max(1, Math.round(g.getFont().getSize2D() * 0.7f / 6));
 }
 
 public static int textWidth(Graphics g, String text) {
	 int width = 0;
	 for(char c : text.toCharArray()) {
		 width += Character.isDigit(c) ? (PixelFont.width("" + c) + 1) * digitScale(g) : g.getFontMetrics().charWidth(c);
	 }
	 return width;
 }
 
 public static void drawText(Graphics g, String text, int x, int y) {
	 int scale = digitScale(g);
	 for(char c : text.toCharArray()) {
		 if(Character.isDigit(c)) {
			 Graphics2D digit = (Graphics2D) g.create();
			 digit.translate(x, y - 6 * scale);
			 digit.scale(scale, scale);
			 PixelFont.draw(digit, "" + c, 0, 0, g.getColor());
			 digit.dispose();
		 }else {
			 g.drawString("" + c, x, y);
		 }
		 x += textWidth(g, "" + c);
	 }
 }
 
 public static void updateRecord() {
	 if(UI.Points > UI.maxPoints) {
		 UI.maxPoints = UI.Points;
		 writeFile(RECORD_FILE, new String[] {"Score"}, new int[] {UI.maxPoints}, 10);
	 }
 }
 
 public static void loadRecord() {
	 if(!new File(RECORD_FILE).exists()) {
		 return;
	 }
	 String[] record = readFile(RECORD_FILE, 10).split("[:/]");
	 try {
		 if(record.length >= 2) {
			 UI.maxPoints = Math.max(UI.maxPoints, Integer.parseInt(record[1]));
		 }
	 }catch(NumberFormatException e) {
		 e.printStackTrace();
	 }
 }
 
 public static String loadGame(int encode) {
	 return readFile(SAVE_FILE, encode);
 }
 
 private static String readFile(String name, int encode) {
	 String line = "";
	 try(BufferedReader reader = new BufferedReader(new FileReader(name))) {
		 String singleLine = null;
		 while((singleLine = reader.readLine()) != null) {
			 String[] trans = singleLine.split(":", 2);
			 if(trans.length < 2) {
				 continue;
			 }
			 char[] val = trans[1].toCharArray();
			 for(int i = 0; i < val.length; i++) {
				 val[i] -= encode;
			 }
			 line += trans[0] + ":" + new String(val) + "/";
		 }
	 }catch(IOException e) {
		 e.printStackTrace();
	 }
	 
	 return line;
 }
 
 public static boolean applySave(String str) {
	 int level = 0;
	 int maxPoints = 0;
	 int points = 0;
	 int life = 100;
	 int ammo = 0;
	 int weapons = -1;
	 int slot = -1;
	 int lapStart = 0;
	 try {
		 String[] spl = str.split("/");
		 for(int i = 0; i < spl.length; i++) {
			 String[] spl2 = spl[i].split(":");
			 if(spl2.length < 2) {
				 continue;
			 }
			 switch(spl2[0]) {
			 case "Map" :
				 level = Integer.parseInt(spl2[1]);
				 break;
			 case "Score":
				 maxPoints = Integer.parseInt(spl2[1]);
				 break;
			 case "Points":
				 points = Integer.parseInt(spl2[1]);
				 break;
			 case "Life":
				 life = Integer.parseInt(spl2[1]);
				 break;
			 case "Ammo":
				 ammo = Integer.parseInt(spl2[1]);
				 break;
			 case "Weapons":
				 weapons = Integer.parseInt(spl2[1]);
				 break;
			 case "Slot":
				 slot = Integer.parseInt(spl2[1]);
				 break;
			 case "Lap":
				 lapStart = Integer.parseInt(spl2[1]);
				 break;
			 }
		 }
	 }catch(NumberFormatException e) {
		 return false;
	 }
	 if(level < 1 || level > Game.MAX_LEVEL || life < 1 || life > 100 || ammo < 0 || lapStart < 0 || lapStart > points) {
		 return false;
	 }
	 Inventory inventory = weapons < 0 ? World.inventoryAt(level) : Inventory.fromCode(weapons, slot);
	 if(inventory == null) {
		 return false;
	 }
	 
	 UI.maxPoints = Math.max(UI.maxPoints, maxPoints);
	 UI.Points = points;
	 UI.lapStart = lapStart;
	 Game.CUR_LEVEL = level;
	 World.restartLevel("Map" + level + ".png", life, Math.min(ammo, Game.player.maxammo), inventory);
	 Game.gameStatus = "Run";
	 pause = false;
	 return true;
 }
 
 public static boolean saveGame(String[ ] val1,int[] val2, int encode){
	 return writeFile(SAVE_FILE, val1, val2, encode);
 }
 
 private static boolean writeFile(String name, String[] val1, int[] val2, int encode) {
	 try(BufferedWriter write = new BufferedWriter(new FileWriter(name))) {
		 for(int i = 0; i < val1.length; i++) {
			 char[] value = Integer.toString(val2[i]).toCharArray();
			 for(int n = 0; n < value.length ; n++) {
				 value[n] += encode;
			 }
			 write.write(val1[i] + ":" + new String(value));
			 if(i < val1.length - 1) {
				 write.newLine();
			 }
		 }
		 return true;
	 }catch(IOException e){
		 e.printStackTrace();
		 return false;
	 }
 }
 
}
