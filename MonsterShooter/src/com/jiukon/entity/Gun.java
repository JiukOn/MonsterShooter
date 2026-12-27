package com.jiukon.entity;

import java.awt.Color;
import java.awt.image.BufferedImage;

import com.jiukon.main.Game;
import com.jiukon.main.Sfx;

public enum Gun {

	PURPLE(0xFFFFFF00, "Rapid fire", Sfx.SHOT_PURPLE, 1, new int[] {5, 6, 8}, new Clip(16, 7, 45), new Shot(4, 4, 112, 0xB98BE0, 0xFFFFFF, 0x3A1450),
			0, 32, 0, 80, 16, 80, 32, 80, 48, 80),
	PINK(0xFFF000FF, "Bouncing shots", Sfx.SHOT_PINK, 1, new int[] {7, 9, 11}, new Clip(8, 13, 55), new Shot(5, 4, 280, 0xFF7FC4, 0xFFE3F4, 0x5A1040),
			32, 96, 0, 96, 16, 96, 48, 96, 0, 112),
	TRUMPET(0xFF2F9A94, "Pushing blast", Sfx.SHOT_TRUMPET, 2, new int[] {3, 4, 5}, new Clip(5, 22, 65), new Shot(5, 4, 60, 0xF0C860, 0xFFF3C8, 0x41301B),
			48, 464, 0, 480, 16, 480, 32, 480, 48, 480),
	BLUE(0xFFB8FF00, "Piercing claws", Sfx.SHOT_BLUE, 2, new int[] {5, 7, 8}, new Clip(6, 18, 65), new Shot(4, 6, 240, 0x8E8CF0, 0xF2F2FF, 0x231452),
			16, 128, 32, 128, 48, 128, 0, 144, 16, 144),
	FISH(0xFFFF6E8C, "Chasing bubbles", Sfx.SHOT_FISH, 2, new int[] {10, 13, 16}, new Clip(5, 24, 70), new Shot(6, 2, 200, 0xD8FAFF, 0x4FC4DC, 0x10263C),
			48, 544, 0, 560, 16, 560, 32, 560, 48, 560),
	CANDLE(0xFFFFD9A0, "Spreading fire", Sfx.SHOT_CANDLE, 2, new int[] {10, 11, 26}, new Clip(4, 30, 90), new Shot(5, 3.5, 150, 0xFF9A30, 0xFFF0A0, 0x5A1C14),
			48, 400, 0, 416, 16, 416, 32, 416, 48, 416),
	GREEN(0xFFFFA900, "Slowing slime", Sfx.SHOT_GREEN, 1, new int[] {8, 10, 12}, new Clip(4, 24, 80), new Shot(7, 3.5, 170, 0x5CC878, 0xD4FFD0, 0x143C2C),
			32, 176, 48, 176, 0, 192, 16, 192, 32, 192);

	public static final int MAX_LEVEL = 3;

	public final int firstLevel;
	public final int mapColor;
	public final String trait;
	public final Sfx sound;
	public final int cost;
	public final int clipSize;
	public final int cooldown;
	public final int reloadTicks;
	public final int shotSize;
	public final double shotSpeed;
	public final int range;
	public final Color shotColor;
	public final Color shotCore;
	public final Color shotOutline;
	public final BufferedImage item;
	public final BufferedImage right;
	public final BufferedImage left;
	public final BufferedImage rightDamage;
	public final BufferedImage leftDamage;
	private final int[] damage;

	private Gun(int mapColor, String trait, Sfx sound, int cost, int[] damage, Clip clip, Shot shot, int... sprites) {
		this.mapColor = mapColor;
		this.trait = trait;
		this.sound = sound;
		this.cost = cost;
		this.clipSize = clip.size;
		this.cooldown = clip.cooldown;
		this.reloadTicks = clip.reloadTicks;
		this.shotSize = shot.size;
		this.shotSpeed = shot.speed;
		this.range = shot.range;
		this.shotColor = shot.color;
		this.shotCore = shot.core;
		this.shotOutline = shot.outline;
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

	private static class Clip {

		final int size, cooldown, reloadTicks;

		Clip(int size, int cooldown, int reloadTicks) {
			this.size = size;
			this.cooldown = cooldown;
			this.reloadTicks = reloadTicks;
		}
	}

	private static class Shot {

		final int size, range;
		final double speed;
		final Color color, core, outline;

		Shot(int size, double speed, int range, int color, int core, int outline) {
			this.size = size;
			this.speed = speed;
			this.range = range;
			this.color = new Color(color);
			this.core = new Color(core);
			this.outline = new Color(outline);
		}
	}
}
