package com.jiukon.world;

import java.awt.image.BufferedImage;

import com.jiukon.entity.Entity;

public enum Theme {

	PURPLE(6, Tile.TILE_FLOOR, Tile.TILE_WALL, Entity.TILE_DECO3, Entity.TILE_DECO4),
	BLUE(4, Tile.TILE_FLOOR2, Tile.TILE_WALL2, Entity.TILE_DECO5, Entity.TILE_DECO6),
	SALMON(4, Tile.TILE_FLOOR4, Tile.TILE_WALL4, Entity.TILE_DECO7, Entity.TILE_DECO8) {
		@Override
		public BufferedImage wallAt(int x, int y, boolean wallAbove) {
			int pick = (Math.min(x, World.WIDTH - 1 - x) * 7 + y * 3) % 10;
			if(!wallAbove) {
				return pick < 5 ? wall : Tile.TILE_WALL4_TOP2;
			}
			if(pick < 5) {
				return Tile.TILE_WALL4_PLAIN;
			}
			return pick < 9 ? Tile.TILE_WALL4_DROP : Tile.TILE_WALL4_NICHE;
		}
	},
	GREEN(1, Tile.TILE_FLOOR3, Tile.TILE_WALL3, Entity.TILE_DECO, Entity.TILE_DECO2);

	public final int levels;
	public final BufferedImage floor;
	public final BufferedImage wall;
	public final BufferedImage deco1;
	public final BufferedImage deco2;

	private Theme(int levels, BufferedImage floor, BufferedImage wall, BufferedImage deco1, BufferedImage deco2) {
		this.levels = levels;
		this.floor = floor;
		this.wall = wall;
		this.deco1 = deco1;
		this.deco2 = deco2;
	}

	public BufferedImage wallAt(int x, int y, boolean wallAbove) {
		return wall;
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
