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
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.JFrame;

import com.jiukon.entity.BShoot;
import com.jiukon.entity.Enemy1;
import com.jiukon.entity.Enemy2;
import com.jiukon.entity.Enemy3;
import com.jiukon.entity.Enemy4;
import com.jiukon.entity.Enemy5;
import com.jiukon.entity.Enemy6;
import com.jiukon.entity.Enemy7;
import com.jiukon.entity.Entity;
import com.jiukon.entity.Gun;
import com.jiukon.entity.Inventory;
import com.jiukon.entity.Player;
import com.jiukon.graficos.CrtScreen;
import com.jiukon.graficos.Spritesheet;
import com.jiukon.graficos.UI;
import com.jiukon.world.World;

public class Game extends Canvas implements Runnable, KeyListener, MouseListener, MouseMotionListener, MouseWheelListener {
    private static final long serialVersionUID = 1L;
    
	public static JFrame frame;
    public static final int Width = 240;
    public static final int Height = 160;
    public static final int Scale = 4;
    private boolean isRunning = true;
    public static String gameStatus = "Menu";
    public boolean saveGame = false;
    public boolean restartGame = false;
    public boolean gameoverMessage = false;
    public int gameoverFrames = 0;
    
    private static final int MESSAGE_TICKS = 120;
    private static final int MAX_PENDING_TICKS = 5;
    private static final int IDLE_RENDER_TICKS = 3;
    private static String message = "";
    private static int messageTicks = 0;
    private int idleTicks = 0;
    
    public static int CUR_LEVEL = 1;
    public static final int MAX_LEVEL = 20;
    public static final int BOSS_MIN_POINTS = 28500;
    public static int levelPoints = 0;
    public static int levelLife = 100;
    public static int levelAmmo = 0;
    public static Inventory levelInventory;
   
    private Thread thread;
    private BufferedImage image;
    private BufferedImage screen;
    private CrtScreen crt;
   
    public static Spritesheet spritesheet;

    public InputStream stream = ClassLoader.getSystemClassLoader().getResourceAsStream("OldBrothers.ttf");
    public static Font OldBrothers;
    
    public InputStream stream2 = ClassLoader.getSystemClassLoader().getResourceAsStream("MeltedMonster.ttf");
    public static Font MeltedMonster;
    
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
    
    public Game() {
  //open program
    	rand = new Random();
    	addKeyListener(this);
    	addMouseListener(this);
    	addMouseMotionListener(this);
    	addMouseWheelListener(this);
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
    	spritesheet = new Spritesheet("/SpriteSheet.png");
    	ui = new UI();
    	player= new Player (0,0,16,16,spritesheet.getSprite(0,16,16,16));
    	entities.add(player);
    	world = new World("/Map1.png");
    
    	//novas fontes
    	try {
			OldBrothers = Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(40f);
		} catch (FontFormatException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
    	
    	try {
			MeltedMonster = Font.createFont(Font.TRUETYPE_FONT, stream2).deriveFont(60f);
		} catch (FontFormatException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
    	
    	//menu
    	menu = new Menu();
    	Menu.loadRecord();
     	
    }
    
    public void initFrame(){
    	frame = new JFrame("MonsterShooter");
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
				String[] opt1 = {"Map","Score","Points","Life","Ammo","Weapons","Slot","Lap"};
				Gun levelGun = levelInventory.getEquipped();
				int[] opt2 = {Game.CUR_LEVEL,UI.maxPoints,levelPoints,levelLife,levelAmmo,
						levelInventory.toCode(),levelGun == null ? 0 : levelGun.ordinal(),UI.lapStart};
				boolean saved = Menu.saveGame(opt1,opt2,10);
				showMessage(saved ? "Game saved - Level " + CUR_LEVEL : "Could not save the game");
				
			}
			if(messageTicks > 0) {
				messageTicks--;
			}
			restartGame = false;
	 for(int i = 0; i < entities.size(); i++) {
		 Entity e = entities.get(i);
		 e.tick();
	    }
	 
	 for(int i = shoots.size() - 1; i >= 0; i--) {
		 shoots.get(i).tick();
	     }
	 
	 if(enemies.size() == 0 && enemies2.size() == 0 && enemies3.size() == 0 && enemies4.size() == 0 && enemies5.size() == 0 && enemies6.size() == 0 && enemies7.size() == 0 ) {
		 Menu.updateRecord();
		 CUR_LEVEL ++;
		 if(CUR_LEVEL == MAX_LEVEL) {
			    if(UI.getLapPoints() < BOSS_MIN_POINTS) {
			     CUR_LEVEL = 1;
			     showMessage("Boss needs " + BOSS_MIN_POINTS + " points - Try again");
			    }
			 }
		 if(CUR_LEVEL > MAX_LEVEL) {
			 CUR_LEVEL = 1;
		    }
		 if(CUR_LEVEL == 1) {
			 UI.lapStart = UI.Points;
		 }
		 String newWorld = "Map" + CUR_LEVEL + ".png";
		 World.nextLevel(newWorld);
	      }
		}else if(gameStatus == "Game Over") {
			UI.Points = 0;
			UI.lapStart = 0;
			gameoverFrames++;
			if(gameoverFrames == 25) {
				gameoverFrames = 0;
				if(gameoverMessage) {
					gameoverMessage = false;
				}else {
					gameoverMessage = true;
				}
			}
		 }else if(gameStatus == "Menu") {
			 menu.tick();
		 }
		
		if(restartGame) {
			gameStatus = "Run";
			 CUR_LEVEL = 1;
			 restartGame = false;
			String newWorld = "Map" + CUR_LEVEL + ".png";
			 World.restartLevel(newWorld);
		}
	}
	
	public void render() {
		BufferStrategy bs = getBufferStrategy();
		if(bs == null) {
			createBufferStrategy(3);
			return;
		}
		Graphics g = image.getGraphics();
		g.setColor( new Color (50,40, 60));
		g.fillRect(0,0, Width, Height);
		
		world.render(g);
		 for(int i = 0; i < entities.size(); i++) {
			 Entity e = entities.get(i);
			 e.render(g);
		 }
		 
		 for(int i = 0; i < shoots.size(); i++) {
			 shoots.get(i).render(g);
		 }
		 
	  ui.render(g);
		g = screen.getGraphics();
		g.drawImage(image,0,0,Width*Scale,Height*Scale,null);
		
		if(gameStatus == "Game Over") {
			Graphics2D g2 =  (Graphics2D) g;
			g2.setColor(new Color(0,0,0,150));
			g2.fillRect(0, 0, Width *Scale, Height*Scale);
			g.setFont(new Font("arial", Font.BOLD,50));
			g.setColor(new Color(241, 224, 255,230));
			g.drawString("Game Over",(Width *Scale - 240) / 2, (Height*Scale - 30) / 2);
			g.setFont(new Font("arial", Font.BOLD,20));
			g.setColor(new Color(225, 191, 255,230));
			String record = "Record: " + UI.maxPoints;
			g.drawString(record,(Width *Scale - g.getFontMetrics().stringWidth(record)) / 2, (Height*Scale + 100) / 2);
			 if(gameoverMessage) {
			g.drawString("Press SPACE to restart",(Width *Scale - 230) / 2, (Height*Scale + 30) / 2);
			 }
		}else if(gameStatus == "Menu") {
			menu.render(g);
		}else {
			renderMessages(g);
		}
		
		Graphics2D window = (Graphics2D) bs.getDrawGraphics();
		window.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		window.drawImage(crt.apply(screen),0,0,null);
		window.dispose();
		bs.show();
	}
	
	public static void showMessage(String text) {
		message = text;
		messageTicks = MESSAGE_TICKS;
	}
	
	private void renderMessages(Graphics g) {
		g.setFont(OldBrothers.deriveFont(30f));
		if(messageTicks > 0) {
			renderBand(g, 125, message);
		}
		if(CUR_LEVEL == 1 && player.inventory.getEquipped() == null) {
			renderBand(g, 35, "WASD / Arrows to move", "Grab a weapon, hold click to shoot", "R to reload", "Q / E to switch weapons");
		}
	}
	
	private void renderBand(Graphics g, int y, String... lines) {
		int width = 0;
		for(String line : lines) {
			width = Math.max(width, Menu.textWidth(g, line));
		}
		int x = Width*Scale - 40 - width;
		g.setColor(new Color(28, 8, 38, 215));
		g.fillRect(x - 20, y, width + 40, lines.length * 36 + 16);
		g.setColor(new Color(241, 224, 255));
		for(int i = 0; i < lines.length; i++) {
			Menu.drawText(g, lines[i], x + (width - Menu.textWidth(g, lines[i])) / 2, y + 34 + i * 36);
		}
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
				if (gameStatus == "Run" || idleTicks >= IDLE_RENDER_TICKS) {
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
		if(e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) {
			player.right = true;
		}else if(e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) {
			player.left = true;
		}
		if(e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_W) {
			player.up = true;
			
			if(gameStatus == "Menu") {
				menu.up = true;
			}
			
		}else if(e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_S) {
			player.down = true;
			
			if(gameStatus == "Menu") {
				menu.down = true;
			}
		  }
		if(e.getKeyCode() == KeyEvent.VK_X) {
			if(gameStatus == "Run") {
			player.Shoot = true;
			player.shootHeld = true;
			}
		}
		if(e.getKeyCode() == KeyEvent.VK_SPACE) {
			if(gameStatus == "Game Over") {
				restartGame = true;
			}
		}
		if(e.getKeyCode() == KeyEvent.VK_ENTER) {
			if(gameStatus == "Menu") {
				menu.enter = true;
			}
		}
		if(e.getKeyCode() == KeyEvent.VK_P) {
			if(gameStatus == "Run" || gameStatus == "Game Over") {
				Menu.pause = gameStatus == "Run";
				gameStatus = "Menu";
			}
		}
		if(e.getKeyCode() == KeyEvent.VK_0) {
			if(gameStatus == "Run") {
		this.saveGame = true;
			}
		}
		if(gameStatus == "Run") {
			if(e.getKeyCode() == KeyEvent.VK_R) {
				player.reload();
			}else if(e.getKeyCode() == KeyEvent.VK_Q) {
				player.inventory.cycle(-1);
			}else if(e.getKeyCode() == KeyEvent.VK_E) {
				player.inventory.cycle(1);
			}else if(e.getKeyCode() >= KeyEvent.VK_1 && e.getKeyCode() <= KeyEvent.VK_7) {
				player.inventory.equip(e.getKeyCode() - KeyEvent.VK_1);
			}
		}
		if(e.getKeyCode() == KeyEvent.VK_F) {
			if(gameStatus == "Run") {
			player.Shoot = true;
			player.shootHeld = true;
			}
		 }
		}
		
   public void keyReleased(KeyEvent e) {
	   if(e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) {
			player.right = false;
		}else if(e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) {
			player.left = false;
		}
		if(e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_W) {
			player.up =false;
		}else if(e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_S) {
			player.down = false;
		}
		if(e.getKeyCode() == KeyEvent.VK_X || e.getKeyCode() == KeyEvent.VK_F) {
			player.shootHeld = false;
		}
	
		
	}  
   
	public void keyTyped(KeyEvent e) {

	
	}

	
//mouse
	public void mouseClicked(MouseEvent e) {

		
	}

	public void mousePressed(MouseEvent e) {
	if(gameStatus == "Run") {
	aim(e);
	player.MouseShoot = true;
	player.mouseHeld = true;
	}
	
	
	}

	public void mouseWheelMoved(MouseWheelEvent e) {
		if(gameStatus == "Run" && e.getWheelRotation() != 0) {
			player.inventory.cycle(e.getWheelRotation() > 0 ? 1 : -1);
		}
	}

	private void aim(MouseEvent e) {
		Point target = crt.toGame(e.getX(), e.getY());
		player.mx = target.x;
		player.my = target.y;
	}

	public void mouseDragged(MouseEvent e) {
		aim(e);
	}

	public void mouseMoved(MouseEvent e) {
		
	}

	public void mouseReleased(MouseEvent e) {
		player.mouseHeld = false;
	}

	public void mouseEntered(MouseEvent e) {
	
		
	}

	public void mouseExited(MouseEvent e) {
	
		
	}

} 