package com.jiukon.world;

import java.awt.Color;
import java.awt.image.BufferedImage;

import com.jiukon.entity.Entity;

public enum Theme {

	PURPLE(6, Tile.TILE_FLOOR, Tile.TILE_WALL, Entity.TILE_DECO3, Entity.TILE_DECO4, Entity.LIFE_EN, Entity.BULLET_EN, Tile.TILE_WALL_TOP, Tile.TILE_WALL_TOP2),
	YELLOW(3, Tile.TILE_FLOOR5, Tile.TILE_WALL5, Entity.TILE_DECO9, Entity.TILE_DECO10, Entity.LIFE2_EN, Entity.BULLET2_EN) {
		@Override
		public BufferedImage wallAt(int x, int y, boolean wallAbove) {
			int pick = (Math.min(x, World.WIDTH - 1 - x) * 7 + y * 5) % 12;
			if(pick < 6) {
				return wallAbove ? wall : Tile.TILE_WALL5_SAND;
			}else if(pick < 10) {
				return wallAbove ? Tile.TILE_WALL5_BLOCKS : Tile.TILE_WALL5_BLOCKS_SAND;
			}
			return wallAbove ? Tile.TILE_WALL5_CRACK : Tile.TILE_WALL5_CRACK_SAND;
		}

		@Override
		public Color shotOutline() {
			return SHOT_OUTLINE;
		}
	},
	BLUE(4, Tile.TILE_FLOOR2, Tile.TILE_WALL2, Entity.TILE_DECO5, Entity.TILE_DECO6, Entity.LIFE3_EN, Entity.BULLET3_EN, Tile.TILE_WALL2_TOP, Tile.TILE_WALL2_TOP2),
	TURQUOISE(2, Tile.TILE_FLOOR6, Tile.TILE_WALL6, Entity.TILE_DECO11, Entity.TILE_DECO12, Entity.LIFE4_EN, Entity.BULLET4_EN) {
		@Override
		public BufferedImage wallAt(int x, int y, boolean wallAbove) {
			if(wallAbove) {
				return Tile.TILE_WALL6_PLAIN;
			}
			int pick = (Math.min(x, World.WIDTH - 1 - x) * 7 + y * 3) % 10;
			return pick < 5 ? wall : Tile.TILE_WALL6_TOP2;
		}

		@Override
		public Color shotOutline() {
			return SEA_SHOT_OUTLINE;
		}
	},
	SALMON(4, Tile.TILE_FLOOR4, Tile.TILE_WALL4, Entity.TILE_DECO7, Entity.TILE_DECO8, Entity.LIFE5_EN, Entity.BULLET5_EN) {
		@Override
		public BufferedImage wallAt(int x, int y, boolean wallAbove) {
			if(wallAbove) {
				return Tile.TILE_WALL4_PLAIN;
			}
			int pick = (Math.min(x, World.WIDTH - 1 - x) * 7 + y * 3) % 10;
			return pick < 5 ? wall : Tile.TILE_WALL4_TOP2;
		}
	},
	GREEN(1, Tile.TILE_FLOOR3, Tile.TILE_WALL3, Entity.TILE_DECO, Entity.TILE_DECO2, Entity.LIFE6_EN, Entity.BULLET6_EN, Tile.TILE_WALL3_TOP, Tile.TILE_WALL3_TOP2);

	private static final Color SHOT_OUTLINE = new Color(65, 45, 27);
	private static final Color SEA_SHOT_OUTLINE = new Color(16, 38, 60);

	public final int levels;
	public final BufferedImage floor;
	public final BufferedImage wall;
	public final BufferedImage deco1;
	public final BufferedImage deco2;
	public final BufferedImage life;
	public final BufferedImage bullet;
	private final BufferedImage wallTop;
	private final BufferedImage wallTop2;

	private Theme(int levels, BufferedImage floor, BufferedImage wall, BufferedImage deco1, BufferedImage deco2, 
			BufferedImage life, BufferedImage bullet) {
		this(levels, floor, wall, deco1, deco2, life, bullet, wall, wall);
	}

	private Theme(int levels, BufferedImage floor, BufferedImage wall, BufferedImage deco1, BufferedImage deco2, 
			BufferedImage life, BufferedImage bullet, BufferedImage wallTop, BufferedImage wallTop2) {
		this.levels = levels;
		this.floor = floor;
		this.wall = wall;
		this.deco1 = deco1;
		this.deco2 = deco2;
		this.life = life;
		this.bullet = bullet;
		this.wallTop = wallTop;
		this.wallTop2 = wallTop2;
	}

	public BufferedImage wallAt(int x, int y, boolean wallAbove) {
		if(wallAbove) {
			return wall;
		}
		int pick = (Math.min(x, World.WIDTH - 1 - x) * 7 + y * 3) % 10;
		return pick < 5 ? wallTop : wallTop2;
	}

	public Color shotOutline() {
		return null;
	}

	public static Theme of(int level) {
		for(Theme theme : values()) {
			if(level <= theme.levels) {
				return theme;
			}
			level -= theme.levels;
		}
		return GREEN;
	}
}
