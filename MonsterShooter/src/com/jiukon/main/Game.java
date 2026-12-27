package com.jiukon.main;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.geom.Point2D;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import javax.swing.JFrame;

import com.jiukon.entity.BShoot;
import com.jiukon.entity.Enemy1;
import com.jiukon.entity.Enemy2;
import com.jiukon.entity.Enemy3;
import com.jiukon.entity.Enemy4;
import com.jiukon.entity.Enemy5;
import com.jiukon.entity.Enemy6;
import com.jiukon.entity.Enemy7;
import com.jiukon.entity.EnemyShot;
import com.jiukon.entity.Entity;
import com.jiukon.entity.Fire;
import com.jiukon.entity.Gun;
import com.jiukon.entity.Inventory;
import com.jiukon.entity.Player;
import com.jiukon.graficos.CrtScreen;
import com.jiukon.graficos.GameCursor;
import com.jiukon.graficos.Spritesheet;
import com.jiukon.graficos.UI;
import com.jiukon.world.EndingRoom;
import com.jiukon.world.World;

public class Game extends Canvas implements Runnable, KeyListener, MouseListener, MouseMotionListener, MouseWheelListener, FocusListener {
    private static final long serialVersionUID = 1L;
    
	public static JFrame frame;
    public static final int Width = 240;
    public static final int Height = 160;
    public static final int Scale = 4;
    private boolean isRunning = true;
    public static String gameStatus = "Menu";
    public boolean saveGame = false;
    
    private static final int MESSAGE_TICKS = 120;
    private static final int MAX_PENDING_TICKS = 5;
    private static final int IDLE_RENDER_TICKS = 3;
    private static final Color BAND = new Color(44, 0, 54, 235);
    private static final Color BAND_BORDER = new Color(28, 8, 38);
    private static final int SCREEN_WIDTH = Width * Scale;
    private static final int MESSAGE_LINE = 490;
    private static final int HINT_LINE = 62;
    private static final float HINT_SIZE = 34f;
    private static final String[][] HINT = {
    	{"WASD","Move"},
    	{"Shift","Run"},
    	{"Click","Shoot"},
    	{"R","Reload"},
    	{"Q / E","Weapon"}
    };
    private static String message = "";
    private static int messageTicks = 0;
    private int idleTicks = 0;
    private final Set<Integer> pressed = new HashSet<Integer>();
    
    public static int CUR_LEVEL = 1;
    public static final int MAX_LEVEL = 20;
    public static final int ENDING_LEVEL = MAX_LEVEL + 1;
    public static final int BOSS_MIN_POINTS = 28500;
    public static int bossWins = 0;
    public static int levelPoints = 0;
    public static int levelLife = 100;
    public static int levelAmmo = 0;
    public static Inventory levelInventory;
   
    private Thread thread;
    private BufferedImage image;
    private BufferedImage screen;
    private CrtScreen crt;
    private final GameCursor cursor = new GameCursor(Scale);
   
    public static Spritesheet spritesheet;

    public InputStream stream = ClassLoader.getSystemClassLoader().getResourceAsStream("MonsterText.ttf");
    public static Font textFont;
    
    public InputStream stream2 = ClassLoader.getSystemClassLoader().getResourceAsStream("MonsterTitle.ttf");
    public static Font titleFont;
    
    public static Player  player;
    public static UI ui;
    public static Sound sound;
    public static World world;
    public static Random rand;
    public static Menu menu;
    
    public static List<Entity> entities;
    public static List<Enemy1> enemies;
    public static List<Enemy2> enemies2;
    public static List<Enemy3> enemies3;
    public static List<Enemy4> enemies4;
    public static List<Enemy5> enemies5;
    public static List<Enemy6> enemies6;
    public static List<Enemy7> enemies7;
    public static List<BShoot> shoots;
    public static List<EnemyShot> enemyShots;
    public static List<Fire> fires;
    
    public Game() {
  //open program
    	rand = new Random();
    	setCursor(GameCursor.invisible());
    	setPreferredSize(new Dimension(Width*Scale,Height*Scale));
    	initFrame();
    	
    	//instances
    	image = new BufferedImage(Width, Height,BufferedImage.TYPE_INT_RGB);
    	screen = new BufferedImage(Width*Scale, Height*Scale,BufferedImage.TYPE_INT_RGB);
    	crt = new CrtScreen(Width, Height, Scale);
    	entities = new ArrayList<Entity>();
      	enemies = new ArrayList<Enemy1>();
      	enemies2 = new ArrayList<Enemy2>();
      	enemies3= new ArrayList<Enemy3>();
      	enemies4= new ArrayList<Enemy4>();
      	enemies5= new ArrayList<Enemy5>();
      	enemies6= new ArrayList<Enemy6>();
      	enemies7= new ArrayList<Enemy7>();
      	shoots = new ArrayList<BShoot>();
      	enemyShots = new ArrayList<EnemyShot>();
      	fires = new ArrayList<Fire>();
    	spritesheet = new Spritesheet("/SpriteSheet.png");
    	ui = new UI();
    	player= new Player (0,0,16,16,spritesheet.getSprite(0,16,16,16));
    	entities.add(player);
    	world = new World("/Map1.png");
    
    	//novas fontes
    	try {
			textFont = Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(40f);
		} catch (FontFormatException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
    	
    	try {
			titleFont = Font.createFont(Font.TRUETYPE_FONT, stream2).deriveFont(60f);
		} catch (FontFormatException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
    	
    	//menu
    	menu = new Menu();
    	Menu.prepareSaves();
    	Menu.loadRecord();
    	Menu.loadVolumes();
    	addKeyListener(this);
    	addMouseListener(this);
    	addMouseMotionListener(this);
    	addMouseWheelListener(this);
    	addFocusListener(this);
     	
    }
    
    public void initFrame(){
    	frame = new JFrame("Monster Shoter");
    	frame.add(this);
    	frame.setResizable(false);
    	 frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    	 frame.setVisible(true);
    	 frame.pack();
    	 frame.setLocationRelativeTo(null);
    	
    }
    
    public synchronized void start() {
    	thread = new Thread(this);
    	isRunning = true;
    	thread.start();
    	
    }
    
  public synchronized void stop() {
	  isRunning = false;
    	try {
			thread.join();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
    	
    }
	
	public static void main( String args[]) {
	Game game = new Game();
	game.start();
	
 }
	public void tick() {
		if(gameStatus == "Run") {
			
			if(this.saveGame) {
				this.saveGame = false;
				showMessage(saveProgress());
			}
			if(messageTicks > 0) {
				messageTicks--;
			}
			EndingRoom ending = getEnding();
			if(ending != null) {
				ending.tick();
				if(!ending.isShowingCredits()) {
					player.tick();
				}
				return;
			}
	 for(int i = 0; i < entities.size(); i++) {
		 Entity e = entities.get(i);
		 e.tick();
	    }
	 
	 for(int i = shoots.size() - 1; i >= 0; i--) {
		 shoots.get(i).tick();
	     }
	 
	 for(int i = enemyShots.size() - 1; i >= 0; i--) {
		 enemyShots.get(i).tick();
	     }
	 
	 for(int i = fires.size() - 1; i >= 0; i--) {
		 fires.get(i).tick();
	     }
	 
	 if(enemies.size() == 0 && enemies2.size() == 0 && enemies3.size() == 0 && enemies4.size() == 0 && enemies5.size() == 0 && enemies6.size() == 0 && enemies7.size() == 0 ) {
		 Menu.updateRecord();
		 CUR_LEVEL ++;
		 if(CUR_LEVEL == MAX_LEVEL) {
			    if(UI.Points < Lap.bossGoal()) {
			     CUR_LEVEL = 1;
			     UI.Points = UI.lapStart;
			     showMessage("Boss needs " + Lap.bossGoal() + " points - Try again");
			     Sound.play(Sfx.TRY_AGAIN);
			    }
			 }
		 if(CUR_LEVEL > MAX_LEVEL) {
			 Sound.play(Sfx.VICTORY);
		    }else if(CUR_LEVEL > 1) {
			 Sound.play(Sfx.NEXT_LEVEL);
		    }
		 if(CUR_LEVEL > MAX_LEVEL && bossWins == 0) {
			 startEnding();
		    }else if(CUR_LEVEL > MAX_LEVEL) {
			 startNextLap();
		    }else {
			 World.nextLevel("Map" + CUR_LEVEL + ".png");
		    }
	      }
		}else {
			menu.tick();
		}
	}
	
	public static EndingRoom getEnding() {
		return world instanceof EndingRoom ? (EndingRoom) world : null;
	}
	
	private static void startEnding() {
		CUR_LEVEL = ENDING_LEVEL;
		messageTicks = 0;
		World.restartLevel("", (int) Math.ceil(player.life), player.ammo, player.inventory);
	}
	
	public static String levelName() {
		return CUR_LEVEL == ENDING_LEVEL ? "The End" : "Level " + CUR_LEVEL;
	}
	
	public static void startNextLap() {
		bossWins++;
		CUR_LEVEL = 1;
		UI.lapStart = UI.Points;
		World.nextLevel("Map1.png");
		showMessage("Lap " + (bossWins + 1) + " - Stronger enemies!");
	}
	
	public static void startNewGame() {
		bossWins = 0;
		UI.Points = 0;
		UI.lapStart = 0;
		CUR_LEVEL = 1;
		Menu.pause = false;
		Menu.newRecord = false;
		World.restartLevel("Map1.png");
		showMessage("Find a weapon!");
		gameStatus = "Run";
	}
	
	public static String saveProgress() {
		String[] names = {"Map","Score","Points","Life","Ammo","Weapons","Slot","Lap","Wins"};
		Gun levelGun = levelInventory.getEquipped();
		int[] values = {CUR_LEVEL,UI.maxPoints,levelPoints,levelLife,levelAmmo,
				levelInventory.toCode(),levelGun == null ? 0 : levelGun.ordinal(),UI.lapStart,bossWins};
		boolean saved = Menu.saveGame(names,values,10);
		Sound.play(saved ? Sfx.SAVE : Sfx.ERROR);
		return saved ? "Game saved - " + levelName() : "Could not save the game";
	}
	
	public void render() {
		BufferStrategy bs = getBufferStrategy();
		if(bs == null) {
			createBufferStrategy(2);
			return;
		}
		Graphics g = image.getGraphics();
		g.setColor( new Color (50,40, 60));
		g.fillRect(0,0, Width, Height);
		
		world.render(g);
		 for(int i = 0; i < fires.size(); i++) {
			 fires.get(i).render(g);
		 }
		 
		 for(int i = 0; i < enemies3.size(); i++) {
			 enemies3.get(i).renderGround(g);
		 }
		 
		 for(int i = 0; i < entities.size(); i++) {
			 Entity e = entities.get(i);
			 e.render(g);
		 }
		 
		 for(int i = 0; i < shoots.size(); i++) {
			 shoots.get(i).render(g);
		 }
		 
		 for(int i = 0; i < enemyShots.size(); i++) {
			 enemyShots.get(i).render(g);
		 }
		 
		EndingRoom ending = getEnding();
		if(ending == null && gameStatus == "Run") {
			ui.render(g);
		}
		g = screen.getGraphics();
		g.drawImage(image,0,0,Width*Scale,Height*Scale,null);
		
		if(gameStatus == "Run") {
			if(ending != null) {
				ending.renderScreen(g);
			}
			renderMessages(g);
		}else {
			menu.render(g);
		}
		renderCursor(g);
		
		Graphics2D window = (Graphics2D) bs.getDrawGraphics();
		window.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		window.drawImage(crt.apply(screen),0,0,null);
		window.dispose();
		bs.show();
	}
	
	private void renderCursor(Graphics g) {
		if(gameStatus != "Run") {
			cursor.renderArrow(g, crt);
		}else if(getEnding() == null) {
			cursor.renderCrosshair(g, crt);
		}else if(!cursor.isResting()) {
			cursor.renderArrow(g, crt);
		}
	}
	
	public static void showMessage(String text) {
		message = text;
		messageTicks = MESSAGE_TICKS;
	}
	
	private void renderMessages(Graphics g) {
		if(messageTicks > 0) {
			g.setFont(textFont.deriveFont(34f));
			int width = Menu.textWidth(g, message);
			renderBand(g, (SCREEN_WIDTH - width) / 2, MESSAGE_LINE, width, 0);
			g.setColor(Menu.TEXT);
			Menu.drawCentered(g, message, MESSAGE_LINE);
		}
		if(CUR_LEVEL == 1 && player.inventory.getEquipped() == null) {
			g.setFont(textFont.deriveFont(HINT_SIZE));
			int step = Menu.lineStep(g);
			int width = Menu.columnsWidth(g, HINT);
			int x = SCREEN_WIDTH - 60 - width;
			renderBand(g, x, HINT_LINE, width, (HINT.length - 1) * step);
			Menu.drawColumns(g, HINT, x, HINT_LINE, step);
		}
	}
	
	private void renderBand(Graphics g, int x, int firstLine, int width, int linesHeight) {
		int left = x / Scale * Scale - 20;
		int top = firstLine / Scale * Scale - 36;
		int bandWidth = (width / Scale + 1) * Scale + 40;
		int bandHeight = linesHeight / Scale * Scale + 52;
		g.setColor(BAND_BORDER);
		g.fillRect(left, top, bandWidth, Scale);
		g.fillRect(left, top + bandHeight - Scale, bandWidth, Scale);
		g.fillRect(left, top + Scale, Scale, bandHeight - Scale * 2);
		g.fillRect(left + bandWidth - Scale, top + Scale, Scale, bandHeight - Scale * 2);
		g.setColor(BAND);
		g.fillRect(left + Scale, top + Scale, bandWidth - Scale * 2, bandHeight - Scale * 2);
	}
	
	public void run() {
		
		long lastTime = System.nanoTime();
		double amountOfTicks = 60.0;
		double ns = 1000000000 / amountOfTicks;
		double delta = 0;
		//int frames = 0;
		double timer = System.currentTimeMillis();
		requestFocus();
		
		while (isRunning == true) {
			long now = System.nanoTime();
			delta += (now - lastTime) / ns;
			lastTime = now;

			if (delta >= 1) {
				delta = Math.min(delta, MAX_PENDING_TICKS);
				while (delta >= 1) {
					tick();
					idleTicks++;
					delta--;
				}
				if (cursor.takeChange() || gameStatus == "Run" || idleTicks >= IDLE_RENDER_TICKS) {
					idleTicks = 0;
					render();
				}
				//frames++;
			} else {
				try {
					Thread.sleep(1);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}

			if (System.currentTimeMillis() - timer >= 1000) {
				//frames = 0;
				timer += 1000;
			}
		}

		stop(); 
	}
	
	//teclado
	public void keyPressed(KeyEvent e) {
		boolean isNew = pressed.add(e.getKeyCode());
		if(!isNew && !isMenuMove(e.getKeyCode())) {
			return;
		}
		if(isKeyboardChoice(e.getKeyCode()) && !player.mouseHeld) {
			cursor.hide();
		}
		readDirections();
		if(isNew) {
			pressDirection(e.getKeyCode());
		}
		if(gameStatus != "Run") {
			if(e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_W) {
				menu.up = true;
			}else if(e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_S) {
				menu.down = true;
			}
		}
		if(gameStatus != "Run") {
			if(e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) {
				menu.left = true;
			}else if(e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) {
				menu.right = true;
			}
		}
		if(e.getKeyCode() == KeyEvent.VK_X) {
			if(gameStatus == "Run") {
			player.Shoot = true;
			player.shootHeld = true;
			}
		}
		if(e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
			if(gameStatus != "Run") {
				menu.enter = true;
			}else if(getEnding() != null) {
				getEnding().skipCredits();
			}
		}
		if(e.getKeyCode() == KeyEvent.VK_P || e.getKeyCode() == KeyEvent.VK_ESCAPE) {
			if(gameStatus == "Run") {
				Menu.pause = true;
				Sound.play(Sfx.PAUSE);
				gameStatus = "Menu";
			}else {
				menu.back = true;
			}
		}
		if(e.getKeyCode() == KeyEvent.VK_0) {
			if(gameStatus == "Run") {
		this.saveGame = true;
			}
		}
		if(gameStatus == "Run") {
			Gun before = player.inventory.getEquipped();
			if(e.getKeyCode() == KeyEvent.VK_R) {
				player.reload();
			}else if(e.getKeyCode() == KeyEvent.VK_Q) {
				player.inventory.cycle(-1);
			}else if(e.getKeyCode() == KeyEvent.VK_E) {
				player.inventory.cycle(1);
			}else if(e.getKeyCode() >= KeyEvent.VK_1 && e.getKeyCode() <= KeyEvent.VK_7) {
				player.inventory.equip(e.getKeyCode() - KeyEvent.VK_1);
			}
			playSwitch(before);
		}
		if(e.getKeyCode() == KeyEvent.VK_F) {
			if(gameStatus == "Run") {
			player.Shoot = true;
			player.shootHeld = true;
			}
		 }
		}
		
	private boolean isDown(int key, int otherKey) {
		return pressed.contains(key) || pressed.contains(otherKey);
	}
	
	private void readDirections() {
		player.right = isDown(KeyEvent.VK_RIGHT, KeyEvent.VK_D);
		player.left = isDown(KeyEvent.VK_LEFT, KeyEvent.VK_A);
		player.up = isDown(KeyEvent.VK_UP, KeyEvent.VK_W);
		player.down = isDown(KeyEvent.VK_DOWN, KeyEvent.VK_S);
		player.running = pressed.contains(KeyEvent.VK_SHIFT);
	}
	
	private void pressDirection(int key) {
		if(gameStatus != "Run") {
			return;
		}
		if(key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
			player.pressX(1);
		}else if(key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
			player.pressX(-1);
		}else if(key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
			player.pressY(-1);
		}else if(key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
			player.pressY(1);
		}
	}
	
	private static boolean isMenuMove(int key) {
		return gameStatus != "Run" && isKeyboardChoice(key) && key != KeyEvent.VK_ENTER && key != KeyEvent.VK_SPACE;
	}
	
	private static boolean isKeyboardChoice(int key) {
		if(gameStatus == "Run") {
			return key == KeyEvent.VK_X || key == KeyEvent.VK_F;
		}
		return key == KeyEvent.VK_UP || key == KeyEvent.VK_W || key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S
				|| key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A || key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D
				|| key == KeyEvent.VK_ENTER || key == KeyEvent.VK_SPACE;
	}

   public void keyReleased(KeyEvent e) {
		pressed.remove(e.getKeyCode());
		readDirections();
		player.shootHeld = isDown(KeyEvent.VK_X, KeyEvent.VK_F) && player.shootHeld;
	}
   
	public void focusGained(FocusEvent e) {
	}

	public void focusLost(FocusEvent e) {
		pressed.clear();
		readDirections();
		player.shootHeld = false;
		player.mouseHeld = false;
	}

	public void keyTyped(KeyEvent e) {

	
	}

	
//mouse
	public void mouseClicked(MouseEvent e) {

		
	}

	public void mousePressed(MouseEvent e) {
	cursor.moveTo(e.getPoint());
	if(gameStatus == "Run") {
	aim(e);
	player.MouseShoot = true;
	player.mouseHeld = true;
	}else {
		menu.point(crt.toGame(e.getX(), e.getY()), true);
	}
	
	
	}

	public void mouseWheelMoved(MouseWheelEvent e) {
		if(gameStatus == "Run" && e.getWheelRotation() != 0) {
			Gun before = player.inventory.getEquipped();
			player.inventory.cycle(e.getWheelRotation() > 0 ? 1 : -1);
			playSwitch(before);
		}
	}

	private void playSwitch(Gun before) {
		if(player.inventory.getEquipped() != before) {
			Sound.play(Sfx.SWITCH_WEAPON);
		}
	}

	private void aim(MouseEvent e) {
		Point2D.Double target = crt.toScreen(e.getX(), e.getY());
		player.mx = (target.x + 0.5) / Scale;
		player.my = (target.y + 0.5) / Scale;
	}

	public void mouseDragged(MouseEvent e) {
		cursor.moveTo(e.getPoint());
		aim(e);
	}

	public void mouseMoved(MouseEvent e) {
		cursor.moveTo(e.getPoint());
		if(gameStatus != "Run") {
			menu.point(crt.toGame(e.getX(), e.getY()), false);
		}
	}

	public void mouseReleased(MouseEvent e) {
		player.mouseHeld = false;
		if(!contains(e.getPoint())) {
			cursor.hide();
		}
	}

	public void mouseEntered(MouseEvent e) {
		cursor.moveTo(e.getPoint());
	}

	public void mouseExited(MouseEvent e) {
		if(!player.mouseHeld) {
			cursor.hide();
		}
	}

} 
