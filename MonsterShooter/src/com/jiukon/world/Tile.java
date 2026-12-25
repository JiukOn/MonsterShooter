package com.jiukon.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jiukon.main.Game;

public class Tile {

	public static BufferedImage TILE_FLOOR = Game.spritesheet.getSprite(16,0,16,16);
    public static BufferedImage TILE_FLOOR2 = Game.spritesheet.getSprite(0,0,16,16);
	public static BufferedImage TILE_FLOOR3 = Game.spritesheet.getSprite(48,144,16,16);
	public static BufferedImage TILE_FLOOR4 = Game.spritesheet.getSprite(0,384,16,16);
	
	public static BufferedImage TILE_WALL = Game.spritesheet.getSprite(32,0,16,16);
	public static BufferedImage TILE_WALL_TOP = Game.spritesheet.getSprite(48,240,16,16);
	public static BufferedImage TILE_WALL_TOP2 = Game.spritesheet.getSprite(48,256,16,16);
	public static BufferedImage TILE_WALL2 = Game.spritesheet.getSprite(16,112,16,16);
	public static BufferedImage TILE_WALL2_TOP = Game.spritesheet.getSprite(48,272,16,16);
	public static BufferedImage TILE_WALL2_TOP2 = Game.spritesheet.getSprite(48,288,16,16);
	public static BufferedImage TILE_WALL3 = Game.spritesheet.getSprite(32,144,16,16);
	public static BufferedImage TILE_WALL3_TOP = Game.spritesheet.getSprite(48,304,16,16);
	public static BufferedImage TILE_WALL3_TOP2 = Game.spritesheet.getSprite(48,320,16,16);
	public static BufferedImage TILE_WALL4 = Game.spritesheet.getSprite(16,384,16,16);
	public static BufferedImage TILE_WALL4_TOP2 = Game.spritesheet.getSprite(0,432,16,16);
	public static BufferedImage TILE_WALL4_PLAIN = Game.spritesheet.getSprite(16,432,16,16);
	
	public static BufferedImage TILE_FLOOR5 = Game.spritesheet.getSprite(0,448,16,16);
	public static BufferedImage TILE_FLOOR6 = Game.spritesheet.getSprite(0,528,16,16);
	public static BufferedImage TILE_WALL5 = Game.spritesheet.getSprite(16,448,16,16);
	public static BufferedImage TILE_WALL5_BLOCKS = Game.spritesheet.getSprite(0,496,16,16);
	public static BufferedImage TILE_WALL5_CRACK = Game.spritesheet.getSprite(16,496,16,16);
	public static BufferedImage TILE_WALL5_SAND = Game.spritesheet.getSprite(32,496,16,16);
	public static BufferedImage TILE_WALL5_BLOCKS_SAND = Game.spritesheet.getSprite(48,496,16,16);
	public static BufferedImage TILE_WALL5_CRACK_SAND = Game.spritesheet.getSprite(0,512,16,16);
	public static BufferedImage TILE_WALL6 = Game.spritesheet.getSprite(16,528,16,16);
	public static BufferedImage TILE_WALL6_TOP2 = Game.spritesheet.getSprite(0,576,16,16);
	public static BufferedImage TILE_WALL6_PLAIN = Game.spritesheet.getSprite(16,576,16,16);
	
	public BufferedImage sprite;
	public int x,y;
	
	public Tile(int x, int y, BufferedImage sprite) {
		this.x = x;
		this.y = y;
		this.sprite = sprite;
	}
	
	public void render(Graphics g) {
		g.drawImage(sprite,x - Camera.x,y - Camera.y, null);
	}
	
}
