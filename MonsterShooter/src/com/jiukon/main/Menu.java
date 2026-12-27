package com.jiukon.main;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;

import com.jiukon.entity.Entity;
import com.jiukon.entity.Gun;
import com.jiukon.entity.Inventory;
import com.jiukon.graficos.PixelFont;
import com.jiukon.graficos.UI;
import com.jiukon.world.World;



public class Menu {
	
	private static final String NEW_GAME = "New Game";
	private static final String CONTINUE = "Continue";
	private static final String SAVE_GAME = "Save Game";
	private static final String LOAD_GAME = "Load Game";
	private static final String CONTROLS = "Controls";
	private static final String TRY_AGAIN = "Try Again";
	private static final String MAIN_MENU = "Main Menu";
	private static final String EXIT = "Exit";
	private static final String BACK = "Back";
	private static final String SOUND = "Sound";
	private static final String MUSIC = "Music";
	private static final String EFFECTS = "Effects";
	
	private enum Screen {
		MAIN(340, NEW_GAME, LOAD_GAME, CONTROLS, SOUND, EXIT),
		PAUSE(270, CONTINUE, SAVE_GAME, LOAD_GAME, CONTROLS, SOUND, MAIN_MENU),
		GAME_OVER(440, TRY_AGAIN, MAIN_MENU),
		CONTROLS_LIST(560, BACK),
		SOUND_LIST(300, MUSIC, EFFECTS, BACK);
		
		final int firstLine;
		final String[] options;
		
		Screen(int firstLine, String... options) {
			this.firstLine = firstLine;
			this.options = options;
		}
	}
	
	public static final Color TEXT = new Color(225, 191, 255);
	public static final Color KEY = new Color(184, 110, 245);
	
	private static final Color BACKGROUND = new Color(20, 10, 39);
	private static final Color BACKGROUND_OVER_GAME = new Color(20, 10, 39, 225);
	private static final Color OPTION = new Color(142, 58, 210);
	private static final Color OPTION_LOCKED = new Color(100, 64, 136);
	private static final Color[] TITLE = {new Color(158, 66, 226), new Color(128, 40, 194), new Color(98, 22, 158)};
	
	private static final int CENTER = Game.Width * Game.Scale / 2;
	private static final int SCREEN_HEIGHT = Game.Height * Game.Scale;
	private static final int SPRITE_SIZE = 16 * Game.Scale;
	private static final int COLUMN_GAP = 32;
	private static final int TITLE_LINE = 140;
	private static final float TITLE_SIZE = 76f;
	private static final float KEYS_SIZE = 34f;
	private static final int KEYS_LINE = 206;
	private static final int OPTION_STEP = 50;
	private static final int OPTION_REACH = 200;
	private static final int NOTICE_LINE = 574;
	private static final int VOLUME_WIDTH = 300;
	private static final int VOLUME_BLOCK = 24;
	private static final int VOLUME_STEP = 28;
	private static final int NOTICE_TICKS = 120;
	private static final int CLICK_DELAY = 45;
	private static final int SWAY_TICKS = 30;
	private static final String VOLUME_HELP = "Left / Right arrows to change";
	private static final BufferedImage HERO = outlined(Game.spritesheet.getSprite(0, 16, 16, 16), KEY);
	
	public int currentOption = 0;
	public boolean up,down, left,right, enter, back;
	public static boolean pause = false;
	
	public static boolean saveExists = false;
	public static boolean showControls = false;
	public static boolean showSound = false;
	public static boolean newRecord = false;
	
	private Screen openScreen = Screen.MAIN;
	private int openTicks = 0;
	private String notice = "";
	private int noticeTicks = 0;
	private Point pointer;
	private boolean clicked = false;
	
	private static final String SAVE_FILE = "save.txt";
	private static final String RECORD_FILE = "record.txt";
	private static final String SOUND_FILE = "sound.txt";
	private static final String[][] CONTROL_KEYS = {
		{"WASD / Arrows","Move"},
		{"Shift","Run"},
		{"Mouse click or hold","Aim and shoot"},
		{"X / F","Shoot forward"},
		{"R","Reload"},
		{"Q / E / Wheel / 1 to 7","Switch weapon"},
		{"P / Esc","Pause"},
		{"0","Save game"}
	};
	
 private static Screen currentScreen() {
	 if(showControls) {
		 return Screen.CONTROLS_LIST;
	 }
	 if(showSound) {
		 return Screen.SOUND_LIST;
	 }
	 if(Game.gameStatus == "Game Over") {
		 return Screen.GAME_OVER;
	 }
	 return pause ? Screen.PAUSE : Screen.MAIN;
 }
 
 public void point(Point gamePoint, boolean click) {
	 pointer = gamePoint;
	 clicked = clicked || click;
 }
 
 public void tick() {
	 saveExists = SaveFolder.file(SAVE_FILE).exists();
	 
	 Screen screen = currentScreen();
	 if(screen != openScreen) {
		 open(screen);
	 }
	 openTicks++;
	 if(noticeTicks > 0) {
		 noticeTicks--;
	 }
	 
	 if(up) {
		 up = false;
		 move(screen, -1);
	 }else if(down) {
		 down = false;
		 move(screen, 1);
	 }
	 
	 if(left || right) {
		 changeVolume(screen.options[currentOption], right ? 1 : -1);
		 left = false;
		 right = false;
	 }
	 
	 usePointer(screen);
	 
	 if(back) {
		 back = false;
		 enter = false;
		 goBack(screen);
	 }else if(enter) {
		 enter = false;
		 choose(screen.options[currentOption]);
	 }
 }
 
 private void open(Screen screen) {
	 currentOption = 0;
	 if(openScreen == Screen.CONTROLS_LIST) {
		 currentOption = Math.max(0, Arrays.asList(screen.options).indexOf(CONTROLS));
	 }else if(openScreen == Screen.SOUND_LIST) {
		 currentOption = Math.max(0, Arrays.asList(screen.options).indexOf(SOUND));
	 }
	 openScreen = screen;
	 openTicks = 0;
	 noticeTicks = 0;
	 pointer = null;
	 clicked = false;
	 up = false;
	 down = false;
	 left = false;
	 right = false;
	 enter = false;
	 back = false;
 }
 
 private void move(Screen screen, int step) {
	 do {
		 currentOption = Math.floorMod(currentOption + step, screen.options.length);
	 } while(!isAvailable(screen.options[currentOption]));
	 if(screen.options.length > 1) {
		 Sound.play(Sfx.MENU_MOVE);
	 }
 }

 private static boolean isVolume(String option) {
	 return option == MUSIC || option == EFFECTS;
 }

 private static int volumeOf(String option) {
	 return option == MUSIC ? Sound.getMusicVolume() : Sound.getEffectsVolume();
 }

 private void changeVolume(String option, int step) {
	 if(!isVolume(option)) {
		 return;
	 }
	 Sound.setVolumes(Sound.getMusicVolume() + (option == MUSIC ? step : 0), Sound.getEffectsVolume() + (option == EFFECTS ? step : 0));
	 Sound.play(Sfx.MENU_MOVE);
	 writeFile(SOUND_FILE, new String[] {MUSIC, EFFECTS}, new int[] {Sound.getMusicVolume(), Sound.getEffectsVolume()}, 10);
 }
 
 private static boolean isAvailable(String option) {
	 return option != LOAD_GAME || saveExists;
 }
 
 private void usePointer(Screen screen) {
	 Point target = pointer;
	 boolean click = clicked;
	 pointer = null;
	 clicked = false;
	 if(target == null || Math.abs(target.x * Game.Scale - CENTER) > OPTION_REACH) {
		 return;
	 }
	 int top = screen.firstLine - 36;
	 int option = Math.floorDiv(target.y * Game.Scale - top, OPTION_STEP);
	 if(option < 0 || option >= screen.options.length || !isAvailable(screen.options[option])) {
		 return;
	 }
	 if(currentOption != option) {
		 currentOption = option;
		 Sound.play(Sfx.MENU_MOVE);
	 }
	 if(click && (screen != Screen.GAME_OVER || openTicks > CLICK_DELAY)) {
		 enter = true;
	 }
 }
 
 private void goBack(Screen screen) {
	 if(screen == Screen.CONTROLS_LIST || screen == Screen.SOUND_LIST) {
		 choose(BACK);
	 }else if(screen == Screen.PAUSE) {
		 choose(CONTINUE);
	 }else if(screen == Screen.GAME_OVER) {
		 choose(MAIN_MENU);
	 }
 }
 
 private void choose(String option) {
	 if(option == BACK || option == CONTINUE || option == MAIN_MENU) {
		 Sound.play(Sfx.MENU_BACK);
	 }else if(!isVolume(option) && option != SAVE_GAME) {
		 Sound.play(Sfx.MENU_SELECT);
	 }
	 switch(option) {
	 case NEW_GAME:
	 case TRY_AGAIN:
		 Sound.startMusic();
		 Game.startNewGame();
		 break;
	 case CONTINUE:
		 Sound.startMusic();
		 pause = false;
		 Game.gameStatus = "Run";
		 break;
	 case SAVE_GAME:
		 showNotice(Game.saveProgress());
		 break;
	 case LOAD_GAME:
		 if(applySave(loadGame(10))) {
			 Sound.startMusic();
		 }else {
			 showNotice("Could not load the game");
			 Sound.play(Sfx.ERROR);
		 }
		 break;
	 case CONTROLS:
		 showControls = true;
		 break;
	 case SOUND:
		 showSound = true;
		 break;
	 case MUSIC:
	 case EFFECTS:
		 changeVolume(option, volumeOf(option) < Sound.MAX_VOLUME ? 1 : -Sound.MAX_VOLUME);
		 break;
	 case BACK:
		 showControls = false;
		 showSound = false;
		 break;
	 case MAIN_MENU:
		 updateRecord();
		 pause = false;
		 Game.gameStatus = "Menu";
		 break;
	 case EXIT:
		 updateRecord();
		 System.exit(0);
		 break;
	 }
 }
 
 private void showNotice(String text) {
	 notice = text;
	 noticeTicks = NOTICE_TICKS;
 }
 
 public void render(Graphics g) {
	 Screen screen = currentScreen();
	 boolean overGame = pause || Game.gameStatus == "Game Over";
	 g.setColor(overGame ? BACKGROUND_OVER_GAME : BACKGROUND);
	 g.fillRect(0, 0, Game.Width * Game.Scale, SCREEN_HEIGHT);
	 
	 String footer = "";
	 switch(screen) {
	 case MAIN:
		 drawTrio(g, 76, HERO);
		 drawTitle(g, "Monster Shoter", 228, TITLE_SIZE);
		 if(UI.maxPoints > 0) {
			 drawLine(g, "Record: " + UI.maxPoints, 278, KEY);
		 }
		 break;
	 case PAUSE:
		 drawTitle(g, "Paused", TITLE_LINE, TITLE_SIZE);
		 drawLine(g, (Game.bossWins > 0 ? "Lap " + (Game.bossWins + 1) + " - " : "") + Game.levelName() + " - Score " + UI.Points, 212, KEY);
		 break;
	 case GAME_OVER:
		 drawTrio(g, 104, Entity.ENEMY1_EN);
		 drawTitle(g, "Game Over", 256, TITLE_SIZE);
		 drawLine(g, "Score: " + UI.Points, 316, TEXT);
		 drawLine(g, newRecord ? "New record!" : "Record: " + UI.maxPoints, 356, KEY);
		 break;
	 case CONTROLS_LIST:
		 drawTitle(g, "Controls", TITLE_LINE, TITLE_SIZE);
		 g.setFont(Game.textFont.deriveFont(KEYS_SIZE));
		 drawColumns(g, CONTROL_KEYS, CENTER - columnsWidth(g, CONTROL_KEYS) / 2, KEYS_LINE, lineStep(g) + 4);
		 break;
	 case SOUND_LIST:
		 drawTitle(g, "Sound", TITLE_LINE, TITLE_SIZE);
		 footer = VOLUME_HELP;
		 break;
	 }
	 
	 drawOptions(g, screen);
	 if(noticeTicks > 0) {
		 drawLine(g, notice, NOTICE_LINE, TEXT);
	 }else {
		 drawLine(g, footer, NOTICE_LINE, KEY);
	 }
 }
 
 private void drawOptions(Graphics g, Screen screen) {
	 int selection = screen == openScreen ? currentOption : 0;
	 g.setFont(Game.textFont);
	 for(int i = 0; i < screen.options.length; i++) {
		 String option = screen.options[i];
		 int y = screen.firstLine + i * OPTION_STEP;
		 boolean selected = i == selection;
		 g.setColor(selected ? TEXT : isAvailable(option) ? OPTION : OPTION_LOCKED);
		 if(isVolume(option)) {
			 drawVolume(g, option, y);
		 }else {
			 drawCentered(g, option, y);
		 }
		 if(selected) {
			 int reach = (isVolume(option) ? VOLUME_WIDTH : textWidth(g, option)) / 2 + 16;
			 drawSprite(g, Gun.PURPLE.rightDamage, CENTER - reach - SPRITE_SIZE, y - 42);
			 drawSprite(g, Gun.PURPLE.leftDamage, CENTER + reach, y - 42);
		 }
	 }
 }
 
 private static void drawVolume(Graphics g, String option, int y) {
	 drawText(g, option, CENTER - VOLUME_WIDTH / 2, y);
	 Color color = g.getColor();
	 int x = CENTER + VOLUME_WIDTH / 2 - VOLUME_STEP * Sound.MAX_VOLUME + VOLUME_STEP - VOLUME_BLOCK;
	 for(int i = 0; i < Sound.MAX_VOLUME; i++) {
		 g.setColor(i < volumeOf(option) ? color : OPTION_LOCKED);
		 g.fillRect(x + i * VOLUME_STEP, y - VOLUME_BLOCK, VOLUME_BLOCK, VOLUME_BLOCK);
	 }
 }
 
 private void drawTrio(Graphics g, int y, BufferedImage middle) {
	 int sway = openTicks / SWAY_TICKS % 2 * Game.Scale;
	 drawSprite(g, Entity.ENEMY1_EN, CENTER - SPRITE_SIZE * 2, y + sway);
	 int border = (middle.getWidth() - Entity.ENEMY1_EN.getWidth()) / 2 * Game.Scale;
	 int size = SPRITE_SIZE + border * 2;
	 g.drawImage(middle, CENTER - size / 2, y + Game.Scale - sway - border, size, size, null);
	 drawSprite(g, Entity.ENEMY1_EN, CENTER + SPRITE_SIZE, y + sway);
 }
 
 private static void drawSprite(Graphics g, BufferedImage sprite, int x, int y) {
	 g.drawImage(sprite, x, y, SPRITE_SIZE, SPRITE_SIZE, null);
 }
 
 private static BufferedImage outlined(BufferedImage sprite, Color color) {
	 int width = sprite.getWidth();
	 int height = sprite.getHeight();
	 BufferedImage result = new BufferedImage(width + 2, height + 2, BufferedImage.TYPE_INT_ARGB);
	 for(int x = -1; x <= width; x++) {
		 for(int y = -1; y <= height; y++) {
			 if(isSolid(sprite, x, y)) {
				 result.setRGB(x + 1, y + 1, sprite.getRGB(x, y));
			 }else if(isSolid(sprite, x - 1, y) || isSolid(sprite, x + 1, y) || isSolid(sprite, x, y - 1) || isSolid(sprite, x, y + 1)) {
				 result.setRGB(x + 1, y + 1, color.getRGB());
			 }
		 }
	 }
	 return result;
 }
 
 private static boolean isSolid(BufferedImage sprite, int x, int y) {
	 return x >= 0 && y >= 0 && x < sprite.getWidth() && y < sprite.getHeight() && sprite.getRGB(x, y) >>> 24 != 0;
 }
 
 public static void drawTitle(Graphics g, String text, int y, float size) {
	 g.setFont(Game.titleFont.deriveFont(size));
	 int top = y - (int) (size * 0.7f);
	 int band = (int) (size * 0.3f);
	 for(int i = 0; i < TITLE.length; i++) {
		 int from = i == 0 ? 0 : top + band * i;
		 int to = i == TITLE.length - 1 ? SCREEN_HEIGHT : top + band * (i + 1);
		 Graphics tone = g.create(0, from, Game.Width * Game.Scale, to - from);
		 tone.setColor(TITLE[i]);
		 drawCentered(tone, text, y - from);
		 tone.dispose();
	 }
 }
 
 private static void drawLine(Graphics g, String text, int y, Color color) {
	 g.setFont(Game.textFont.deriveFont(34f));
	 g.setColor(color);
	 drawCentered(g, text, y);
 }
 
 public static int columnsWidth(Graphics g, String[][] rows) {
	 return keysWidth(g, rows) + COLUMN_GAP + actionsWidth(g, rows);
 }
 
 private static int keysWidth(Graphics g, String[][] rows) {
	 int width = 0;
	 for(String[] row : rows) {
		 width = Math.max(width, keyWidth(g, row[0]));
	 }
	 return width;
 }
 
 private static int actionsWidth(Graphics g, String[][] rows) {
	 int width = 0;
	 for(String[] row : rows) {
		 width = Math.max(width, textWidth(g, row[1]));
	 }
	 return width;
 }
 
 private static int keyWidth(Graphics g, String key) {
	 return PixelFont.width(key.toUpperCase()) * keyScale(g);
 }
 
 private static int keyScale(Graphics g) {
	 return Math.max(1, Math.round(g.getFont().getSize2D() * 0.58f / 6));
 }
 
 public static int lineStep(Graphics g) {
	 return Math.round(g.getFont().getSize2D() * 1.1f);
 }
 
 public static void drawColumns(Graphics g, String[][] rows, int x, int y, int step) {
	 int middle = x + keysWidth(g, rows);
	 for(int i = 0; i < rows.length; i++) {
		 drawKey(g, rows[i][0], middle - keyWidth(g, rows[i][0]), y + i * step);
		 g.setColor(TEXT);
		 drawText(g, rows[i][1], middle + COLUMN_GAP, y + i * step);
	 }
 }
 
 private static void drawKey(Graphics g, String key, int x, int y) {
	 int scale = keyScale(g);
	 Graphics2D pen = (Graphics2D) g.create();
	 pen.translate(x, y - 6 * scale);
	 pen.scale(scale, scale);
	 PixelFont.draw(pen, key.toUpperCase(), 0, 0, KEY);
	 pen.dispose();
 }
 
 public static void drawCentered(Graphics g, String text, int y) {
	 drawText(g, text, (Game.Width *Game.Scale - textWidth(g, text)) / 2, y);
 }
 
 private static int charWidth(Graphics g, char c) {
	 int width = g.getFontMetrics().charWidth(c);
	 return c == ' ' ? width + Math.round(g.getFont().getSize2D() * 0.1f) : width;
 }
 
 public static int textWidth(Graphics g, String text) {
	 int width = 0;
	 for(char c : text.toCharArray()) {
		 width += charWidth(g, c);
	 }
	 return width;
 }
 
 public static void drawText(Graphics g, String text, int x, int y) {
	 for(char c : text.toCharArray()) {
		 g.drawString("" + c, x, y);
		 x += charWidth(g, c);
	 }
 }
 
 public static void updateRecord() {
	 if(UI.Points > UI.maxPoints) {
		 UI.maxPoints = UI.Points;
		 newRecord = true;
		 writeFile(RECORD_FILE, new String[] {"Score"}, new int[] {UI.maxPoints}, 10);
	 }
 }
 
 public static void prepareSaves() {
	 SaveFolder.importOld(SAVE_FILE, RECORD_FILE, SOUND_FILE);
 }
 
 public static void loadRecord() {
	 if(!SaveFolder.file(RECORD_FILE).exists()) {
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
 
 public static void loadVolumes() {
	 int music = Sound.MAX_VOLUME;
	 int effects = Sound.MAX_VOLUME;
	 if(SaveFolder.file(SOUND_FILE).exists()) {
		 String[] volumes = readFile(SOUND_FILE, 10).split("[:/]");
		 try {
			 if(volumes.length >= 4) {
				 music = Integer.parseInt(volumes[1]);
				 effects = Integer.parseInt(volumes[3]);
			 }
		 }catch(NumberFormatException e) {
			 e.printStackTrace();
		 }
	 }
	 Sound.setVolumes(music, effects);
 }
 
 public static String loadGame(int encode) {
	 return readFile(SAVE_FILE, encode);
 }
 
 private static String readFile(String name, int encode) {
	 String line = "";
	 try(BufferedReader reader = new BufferedReader(new FileReader(SaveFolder.file(name)))) {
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
	 int wins = -1;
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
			 case "Wins":
				 wins = Integer.parseInt(spl2[1]);
				 break;
			 }
		 }
	 }catch(NumberFormatException e) {
		 return false;
	 }
	 if(level < 1 || level > Game.ENDING_LEVEL || life < 1 || life > 100 || ammo < 0 || lapStart < 0 || lapStart > points) {
		 return false;
	 }
	 Inventory inventory = weapons < 0 ? World.inventoryAt(level) : Inventory.fromCode(weapons, slot);
	 if(inventory == null) {
		 return false;
	 }
	 
	 if(wins < 0) {
		 wins = 0;
		 points -= lapStart;
		 lapStart = 0;
	 }
	 
	 newRecord = false;
	 Game.bossWins = wins;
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
	 try(BufferedWriter write = new BufferedWriter(new FileWriter(SaveFolder.file(name)))) {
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
