package com.jiukon.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import com.jiukon.entity.BShoot;
import com.jiukon.entity.Bullet;
import com.jiukon.entity.Deco;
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
import com.jiukon.entity.Life;
import com.jiukon.entity.Player;
import com.jiukon.entity.Weapon;
import com.jiukon.graficos.Spritesheet;
import com.jiukon.graficos.UI;
import com.jiukon.main.Game;


public class World {

	public static Tile[] tiles;
	public static int WIDTH, HEIGHT;
	public static final int TILES_SIZE = 16;

	protected World() {
	}

	public World(String path) {
		try {
			BufferedImage map = ImageIO.read(getClass().getResource(path));
			// Calcular os pixels do mapa
			int[] pixels = new int[map.getWidth() * map.getHeight()];
			WIDTH = map.getWidth();
			HEIGHT = map.getHeight();
			tiles = new Tile[map.getWidth() * map.getHeight()];

			Enemy3 boss = null;
			Theme theme = Theme.of(Game.CUR_LEVEL);

			map.getRGB(0, 0, map.getWidth(), map.getHeight(), pixels, 0, map.getWidth());

			for (int xx = 0; xx < map.getWidth(); xx++) {
				for (int yy = 0; yy < map.getHeight(); yy++) {
					int pixelV = pixels[xx + (yy * map.getWidth())];
					
					tiles[xx + (yy * WIDTH)] = new TileFloor(xx * 16, yy * 16, theme.floor);

					if (pixelV == 0xFFACACAC) {
						// Decoration
						BufferedImage deco = Game.rand.nextInt(100) < 50 ? theme.deco1 : theme.deco2;
						Game.entities.add(new Deco(xx*16,yy*16,16,16,deco));

					} else if (pixelV == 0xFFff0000) {
						// wall
						boolean wallAbove = yy > 0 && pixels[xx + ((yy - 1) * WIDTH)] == 0xFFff0000;
						tiles[xx + (yy * WIDTH)] = new TileWall(xx * 16, yy * 16, theme.wallAt(xx, yy, wallAbove));

					} else if (pixelV == 0xFFa600ff) {
						// player
					Game.player.setX(xx*16);
					Game.player.setY(yy*16);

					} else if  (pixelV == 0xFF0008ff) {
					//enemy
						Enemy1 en = new Enemy1(xx*16,yy*16,16,16,Entity.ENEMY1_EN);
						Game.entities.add(en);
						Game.enemies.add(en);
						
					}else if(pixelV == 0xFF00ffff) {
						//enemy2
						Enemy2 en = new Enemy2(xx*16,yy*16,16,16,Entity.ENEMY2_EN);
						Game.entities.add(en);
						Game.enemies2.add(en);
						
					}else if(pixelV == 0xFF6900FF) {
						//enemy3/boss
						int offset = (Enemy3.SIZE - TILES_SIZE) / 2;
						boss = new Enemy3(xx*16 - offset,yy*16 - offset,Enemy3.SIZE,Enemy3.SIZE,Entity.ENEMY3_EN);
						Game.enemies3.add(boss);
						
					}else if(pixelV == 0xFFFF0092) {
						//enemy4
						Enemy4 en = new Enemy4(xx*16,yy*16,16,16,Entity.ENEMY4_EN);
						Game.entities.add(en);
						Game.enemies4.add(en);
						
					}else if(pixelV == 0xFFFF7850) {
						//enemy5
						Enemy5 en = new Enemy5(xx*16,yy*16,16,16,Entity.ENEMY5_EN);
						Game.entities.add(en);
						Game.enemies5.add(en);
						
					}else if(pixelV == 0xFFF2C14A) {
						Enemy6 en = new Enemy6(xx*16,yy*16,16,16,Entity.ENEMY6_EN);
						Game.entities.add(en);
						Game.enemies6.add(en);
						
					}else if(pixelV == 0xFF00C8B4) {
						Enemy7 en = new Enemy7(xx*16,yy*16,16,16,Entity.ENEMY7_EN);
						Game.entities.add(en);
						Game.enemies7.add(en);
						
					}else if (pixelV == 0xFF00ff00) {
						//life
						Life lpack = new Life(xx*16,yy*16,16,16,theme.life);
						Game.entities.add(lpack);
						
					}else if(pixelV == 0xFFffffff) {
						//bullet
						Game.entities.add(new Bullet(xx*16,yy*16,16,16,theme.bullet));
						
					}else if(Gun.fromColor(pixelV) != null) {
						//weapon
						Gun gun = Gun.fromColor(pixelV);
						if(Game.player.inventory.isMaxed(gun)) {
							Game.entities.add(new Bullet(xx*16,yy*16,16,16,theme.bullet));
						}else {
							Game.entities.add(new Weapon(xx*16,yy*16,gun));
						}
						
					}
				}
			}
			if(boss != null) {
				Game.entities.add(boss);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public static boolean isfree(int xnext, int ynext) {
		int x1 = xnext / TILES_SIZE;
		int y1 = ynext / TILES_SIZE;
		
		int x2 = (xnext +TILES_SIZE - 1) / TILES_SIZE;
		int y2 = ynext / TILES_SIZE;
		
		int x3 = xnext / TILES_SIZE;
		int y3 = (ynext +TILES_SIZE - 1) / TILES_SIZE;
		
		int x4 = (xnext +TILES_SIZE - 1) / TILES_SIZE;
		int y4 = (ynext +TILES_SIZE - 1) / TILES_SIZE;
		
		return !((tiles[ x1 + (y1 * World.WIDTH)] instanceof TileWall) || 
				(tiles[ x2 + (y2 * World.WIDTH)] instanceof TileWall) || 
				(tiles[ x3 + (y3 * World.WIDTH)] instanceof TileWall) || 
				(tiles[ x4 + (y4 * World.WIDTH)] instanceof TileWall));
	}

	public static boolean isfree(int x, int y, int width, int height) {
		for(int xx = x; xx < x + width + TILES_SIZE - 1; xx += TILES_SIZE) {
			for(int yy = y; yy < y + height + TILES_SIZE - 1; yy += TILES_SIZE) {
				if(isWall(Math.min(xx, x + width - 1), Math.min(yy, y + height - 1))) {
					return false;
				}
			}
		}
		return true;
	}

	public static boolean hitsWall(int x, int y, int width, int height) {
		return isWall(x, y) || isWall(x + width - 1, y) || 
				isWall(x, y + height - 1) || isWall(x + width - 1, y + height - 1);
	}
	
	private static boolean isWall(int x, int y) {
		if(x < 0 || y < 0 || x >= WIDTH * TILES_SIZE || y >= HEIGHT * TILES_SIZE) {
			return true;
		}
		return tiles[(x / TILES_SIZE) + ((y / TILES_SIZE) * WIDTH)] instanceof TileWall;
	}

	public void render(Graphics g) {

		int xstart = Camera.x >> 4;
		int ystart = Camera.y >> 4;

		int xfinal = xstart + (Game.Width >> 4);
		int yfinal = ystart + (Game.Height >> 4);

		for (int xx = xstart; xx <= xfinal; xx++) {
			for (int yy = ystart; yy <= yfinal; yy++) {

				if (xx < 0 || yy < 0 || xx >= WIDTH || yy >= HEIGHT) {
					continue;
				}

				Tile tile = tiles[xx + (yy * WIDTH)];
				tile.render(g);
			}
		}
	}
	
	public static Inventory inventoryAt(int level) {
		Inventory inventory = new Inventory();
		for(int i = 1; i < level; i++) {
			try {
				BufferedImage map = ImageIO.read(World.class.getResource("/Map" + i + ".png"));
				for(int xx = 0; xx < map.getWidth(); xx++) {
					for(int yy = 0; yy < map.getHeight(); yy++) {
						Gun gun = Gun.fromColor(map.getRGB(xx, yy));
						if(gun != null) {
							inventory.collect(gun);
						}
					}
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return inventory;
	}
	
	public static void nextLevel(String level) {
		int life = (int) Math.ceil((Game.player.life + Game.player.maxlife) / 2);
		restartLevel(level, life, Game.player.maxammo, Game.player.inventory);
	}
	
	public static void restartLevel(String level) {
		restartLevel(level, 100, 0, new Inventory());
	}
	
	public static void restartLevel(String level, int life, int ammo, Inventory inventory) {
		Game.entities = new ArrayList<Entity>();
		Game.enemies = new ArrayList<Enemy1>();
		Game.enemies2 = new ArrayList<Enemy2>();
		Game.enemies3= new ArrayList<Enemy3>();
		Game.enemies4= new ArrayList<Enemy4>();
		Game.enemies5= new ArrayList<Enemy5>();
		Game.enemies6= new ArrayList<Enemy6>();
		Game.enemies7= new ArrayList<Enemy7>();
		Game.shoots = new ArrayList<BShoot>();
		Game.enemyShots = new ArrayList<EnemyShot>();
		Game.fires = new ArrayList<Fire>();
		Game.spritesheet = new Spritesheet("/SpriteSheet.png");
		Player oldPlayer = Game.player;
		Game.player= new Player (0,0,16,16,Game.spritesheet.getSprite(0,16,16,16));
		Game.player.right = oldPlayer.right;
		Game.player.left = oldPlayer.left;
		Game.player.up = oldPlayer.up;
		Game.player.down = oldPlayer.down;
		Game.player.shootHeld = oldPlayer.shootHeld;
		Game.player.mouseHeld = oldPlayer.mouseHeld;
		Game.player.mx = oldPlayer.mx;
		Game.player.my = oldPlayer.my;
		Game.player.life = life;
		Game.player.ammo = ammo;
		Game.player.inventory = inventory;
		Game.levelPoints = UI.Points;
		Game.levelLife = life;
		Game.levelAmmo = ammo;
		Game.levelInventory = inventory.copy();
		Game.entities.add(Game.player);
    	Game.world = Game.CUR_LEVEL == Game.ENDING_LEVEL ? new EndingRoom() : new World("/" + level);
     	return;
	}
	
}