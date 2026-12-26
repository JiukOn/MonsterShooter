package com.jiukon.entity;

import java.awt.image.BufferedImage;

import com.jiukon.main.Game;

public enum Gun {

	PURPLE(0xFFFFFF00, 1, 2, false, new int[] {1, 2, 3}, 0, 32, 0, 80, 16, 80, 32, 80, 48, 80),
	PINK(0xFFF000FF, 1, 3, false, new int[] {2, 3, 4}, 32, 96, 0, 96, 16, 96, 48, 96, 0, 112),
	TRUMPET(0xFF2F9A94, 2, 5, false, new int[] {3, 4, 5}, 48, 464, 0, 480, 16, 480, 32, 480, 48, 480),
	BLUE(0xFFB8FF00, 2, 4, true, new int[] {2, 3, 4}, 16, 128, 32, 128, 48, 128, 0, 144, 16, 144),
	FISH(0xFFFF6E8C, 1, 5, false, new int[] {3, 4, 5}, 48, 544, 0, 560, 16, 560, 32, 560, 48, 560),
	CANDLE(0xFFFFD9A0, 2, 5, false, new int[] {4, 5, 6}, 48, 400, 0, 416, 16, 416, 32, 416, 48, 416),
	GREEN(0xFFFFA900, 5, 6, false, new int[] {14}, 32, 176, 48, 176, 0, 192, 16, 192, 32, 192);

	public static final int MAX_LEVEL = 3;

	public final int firstLevel;
	public final int mapColor;
	public final int cost;
	public final int shotSize;
	public final boolean twin;
	public final BufferedImage item;
	public final BufferedImage right;
	public final BufferedImage left;
	public final BufferedImage rightDamage;
	public final BufferedImage leftDamage;
	private final int[] damage;

	private Gun(int mapColor, int cost, int shotSize, boolean twin, int[] damage, int... sprites) {
		this.mapColor = mapColor;
		this.cost = cost;
		this.shotSize = shotSize;
		this.twin = twin;
		this.damage = damage;
		this.firstLevel = MAX_LEVEL - damage.length + 1;
		this.item = sprite(sprites, 0);
		this.right = sprite(sprites, 1);
		this.left = sprite(sprites, 2);
		this.rightDamage = sprite(sprites, 3);
		this.leftDamage = sprite(sprites, 4);
	}

	private static BufferedImage sprite(int[] sprites, int index) {
		return Game.spritesheet.getSprite(sprites[index * 2], sprites[index * 2 + 1], 16, 16);
	}

	public int damageAt(int level) {
		return damage[level - firstLevel];
	}

	public static Gun fromColor(int color) {
		for(Gun gun : values()) {
			if(gun.mapColor == color) {
				return gun;
			}
		}
		return null;
	}
}
