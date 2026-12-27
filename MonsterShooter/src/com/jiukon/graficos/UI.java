package com.jiukon.graficos;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jiukon.entity.Gun;
import com.jiukon.entity.Inventory;
import com.jiukon.main.Game;
import com.jiukon.main.Lap;

public class UI {

	public static int Points = 0;
	public static int maxPoints = 0;
	public static int lapStart = 0;

	private static final Color BORDER = new Color(28, 8, 38);
	private static final Color BACKGROUND = new Color(44, 0, 54);
	private static final Color LIFE = new Color(144, 0, 255);
	private static final Color STAMINA = new Color(64, 140, 255);
	private static final Color STAMINA_TIRED = new Color(52, 74, 150);
	private static final Color AMMO = new Color(184, 56, 128);
	private static final Color AMMO_EMPTY = new Color(84, 40, 96);
	private static final Color LOW_AMMO = new Color(255, 140, 150);
	private static final Color RESERVE = new Color(200, 160, 225);
	private static final Color BOSS_READY = new Color(130, 230, 140);

	private static final Color SLOT_SELECTED = new Color(225, 191, 255);
	private static final Color SLOT_LOCKED = new Color(84, 40, 96);
	private static final Color LEVEL = new Color(255, 214, 110);

	private static final int PANEL_WIDTH = 72;
	private static final int SCORE_ICON = 19;
	private static final int SLOT_WIDTH = 18;
	private static final int SLOT_HEIGHT = 18;
	private static final int LOW_SHOTS = 10;
	private static final int AMMO_BLOCKS = 12;

	private final BufferedImage bossOn = Game.spritesheet.getSprite(32, 224, 11, 8);
	private final BufferedImage bossOff = Game.spritesheet.getSprite(32, 232, 11, 8);
	private final BufferedImage bullet = Game.spritesheet.getSprite(48, 224, 8, 8);
	private final BufferedImage[] locked = new BufferedImage[Gun.values().length];

	public UI() {
		for(Gun gun : Gun.values()) {
			locked[gun.ordinal()] = silhouette(gun.right);
		}
	}

	private static BufferedImage silhouette(BufferedImage sprite) {
		BufferedImage shape = new BufferedImage(sprite.getWidth(), sprite.getHeight(), BufferedImage.TYPE_INT_ARGB);
		for(int x = 0; x < sprite.getWidth(); x++) {
			for(int y = 0; y < sprite.getHeight(); y++) {
				if(sprite.getRGB(x, y) >>> 24 != 0) {
					shape.setRGB(x, y, SLOT_LOCKED.getRGB());
				}
			}
		}
		return shape;
	}

	public void render(Graphics g) {
		int width = panelWidth();
		renderLife(g, 9, 6, width);
		renderScore(g, 9, 18, width);
		renderWeapon(g, 164, Game.Height - 30);
		renderStamina(g, 9, Game.Height - 30);
		renderInventory(g, 9, Game.Height - 24);
	}

	private static int panelWidth() {
		int goal = Lap.bossGoal();
		return Math.max(PANEL_WIDTH, PixelFont.width(goal + "/" + goal) + SCORE_ICON);
	}

	private void renderLife(Graphics g, int x, int y, int width) {
		g.setColor(BORDER);
		g.fillRect(x, y, width, 10);
		g.setColor(BACKGROUND);
		g.fillRect(x + 1, y + 1, width - 2, 8);
		g.setColor(LIFE);
		g.fillRect(x + 1, y + 1, (int) ((Game.player.life / Game.player.maxlife) * (width - 2)), 8);
		PixelFont.draw(g, (int) Math.ceil(Math.max(0, Game.player.life)) + "/" + (int) Game.player.maxlife, x + 3, y + 2, Color.white);
	}

	private void renderScore(Graphics g, int x, int y, int width) {
		int points = Points;
		int goal = Lap.bossGoal();
		boolean ready = points >= goal;
		String text = ready ? "" + points : points + "/" + goal;
		g.setColor(BACKGROUND);
		g.fillRect(x, y, width, 12);
		g.drawImage(ready ? bossOn : bossOff, x + 3, y + 2, null);
		PixelFont.drawRight(g, text, x + width - 3, y + 3, ready ? BOSS_READY : Color.white);
	}

	private void renderWeapon(Graphics g, int x, int y) {
		int ammo = Game.player.ammo;
		Gun gun = Game.player.inventory.getEquipped();

		g.setColor(BACKGROUND);
		g.fillRect(x, y, 67, 24);
		if(gun != null) {
			g.drawImage(gun.item, x + 3, y + 1, null);
			int loaded = Game.player.getLoaded(gun);
			int reserve = Game.player.getReserve(gun);
			String reserveText = "/" + reserve;
			boolean low = loaded + reserve < LOW_SHOTS;
			PixelFont.drawRight(g, reserveText, x + 63, y + 6, low ? LOW_AMMO : RESERVE);
			boolean empty = low || loaded == 0 || Game.player.isReloading();
			PixelFont.drawRight(g, "" + loaded, x + 62 - PixelFont.width(reserveText), y + 6, empty ? LOW_AMMO : Color.white);
		}else {
			g.drawImage(bullet, x + 6, y + 5, null);
			PixelFont.drawRight(g, "x" + ammo, x + 63, y + 6, Color.white);
		}

		int full = (ammo * AMMO_BLOCKS + Game.player.maxammo - 1) / Game.player.maxammo;
		for(int i = 0; i < AMMO_BLOCKS; i++) {
			g.setColor(i < full ? AMMO : AMMO_EMPTY);
			g.fillRect(x + 4 + i * 5, y + 17, 4, 4);
		}
	}

	private void renderStamina(Graphics g, int x, int y) {
		int width = SLOT_WIDTH * Gun.values().length;
		g.setColor(BACKGROUND);
		g.fillRect(x, y, width, 4);
		g.setColor(Game.player.isTired() ? STAMINA_TIRED : STAMINA);
		g.fillRect(x + 1, y + 1, (int) Math.ceil(Game.player.getStamina() * (width - 2)), 2);
	}

	private void renderInventory(Graphics g, int x, int y) {
		Inventory inventory = Game.player.inventory;
		for(Gun gun : Gun.values()) {
			int level = inventory.getLevel(gun);
			g.setColor(BACKGROUND);
			g.fillRect(x, y, SLOT_WIDTH, SLOT_HEIGHT);
			g.drawImage(level > 0 ? gun.right : locked[gun.ordinal()], x + 1, y - 1, null);
			for(int i = 0; i < Gun.MAX_LEVEL && level > 0; i++) {
				g.setColor(i < level ? LEVEL : AMMO_EMPTY);
				g.fillRect(x + 3 + i * 4, y + 14, 3, 2);
			}
			if(gun == inventory.getEquipped()) {
				g.setColor(SLOT_SELECTED);
				g.drawRect(x, y, SLOT_WIDTH - 1, SLOT_HEIGHT - 1);
			}
			x += SLOT_WIDTH;
		}
	}
}
