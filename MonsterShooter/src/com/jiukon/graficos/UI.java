package com.jiukon.graficos;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jiukon.main.Game;

public class UI {

	public static int Points = 0;
	public static int maxPoints = 0;

	private static final Color BORDER = new Color(28, 8, 38);
	private static final Color BACKGROUND = new Color(44, 0, 54);
	private static final Color LIFE = new Color(144, 0, 255);
	private static final Color AMMO = new Color(184, 56, 128);
	private static final Color AMMO_EMPTY = new Color(84, 40, 96);
	private static final Color LOW_AMMO = new Color(255, 140, 150);
	private static final Color BOSS_READY = new Color(130, 230, 140);

	private static final int LOW_SHOTS = 10;
	private static final int AMMO_BLOCKS = 12;

	private final BufferedImage bossOn = Game.spritesheet.getSprite(32, 224, 11, 8);
	private final BufferedImage bossOff = Game.spritesheet.getSprite(32, 232, 11, 8);
	private final BufferedImage bullet = Game.spritesheet.getSprite(48, 224, 8, 8);

	public void render(Graphics g) {
		renderLife(g, 9, 6);
		renderScore(g, 9, 18);
		renderWeapon(g, 164, Game.Height - 30);
	}

	private void renderLife(Graphics g, int x, int y) {
		g.setColor(BORDER);
		g.fillRect(x, y, 72, 10);
		g.setColor(BACKGROUND);
		g.fillRect(x + 1, y + 1, 70, 8);
		g.setColor(LIFE);
		g.fillRect(x + 1, y + 1, (int) ((Game.player.life / Game.player.maxlife) * 70), 8);
		PixelFont.draw(g, (int) Math.max(0, Game.player.life) + "/" + (int) Game.player.maxlife, x + 3, y + 2, Color.white);
	}

	private void renderScore(Graphics g, int x, int y) {
		boolean ready = Points >= Game.BOSS_MIN_POINTS;
		g.setColor(BACKGROUND);
		g.fillRect(x, y, 72, 12);
		g.drawImage(ready ? bossOn : bossOff, x + 3, y + 2, null);
		String text = ready ? "" + Points : Points + "/" + Game.BOSS_MIN_POINTS;
		PixelFont.drawRight(g, text, x + 69, y + 3, ready ? BOSS_READY : Color.white);
	}

	private void renderWeapon(Graphics g, int x, int y) {
		int ammo = Game.player.ammo;
		int shots = ammo / Game.player.shot;
		BufferedImage weapon = Game.player.getWeaponSprite();

		g.setColor(BACKGROUND);
		g.fillRect(x, y, 67, 24);
		if(weapon != null) {
			g.drawImage(weapon, x + 3, y + 2, null);
		}else {
			g.drawImage(bullet, x + 6, y + 5, null);
		}
		boolean low = weapon != null && shots < LOW_SHOTS;
		PixelFont.drawRight(g, "x" + shots, x + 63, y + 6, low ? LOW_AMMO : Color.white);

		int full = (ammo * AMMO_BLOCKS + Game.player.maxammo - 1) / Game.player.maxammo;
		for(int i = 0; i < AMMO_BLOCKS; i++) {
			g.setColor(i < full ? AMMO : AMMO_EMPTY);
			g.fillRect(x + 4 + i * 5, y + 17, 4, 4);
		}
	}
}
