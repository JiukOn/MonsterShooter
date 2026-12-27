package com.jiukon.world;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jiukon.entity.Enemy3;
import com.jiukon.entity.Entity;
import com.jiukon.entity.Gun;
import com.jiukon.main.Game;
import com.jiukon.main.Menu;
import com.jiukon.main.Sfx;
import com.jiukon.main.Sound;

public class EndingRoom extends World {

	private enum Group {
		PURPLE(Theme.PURPLE, Gun.PURPLE, 32, 32),
		YELLOW(Theme.YELLOW, Gun.TRUMPET, 0, 464),
		BLUE(Theme.BLUE, Gun.BLUE, 32, 112),
		TURQUOISE(Theme.TURQUOISE, Gun.FISH, 0, 544),
		SALMON(Theme.SALMON, Gun.CANDLE, 0, 400),
		GREEN(Theme.GREEN, Gun.GREEN, 48, 160);

		final Theme theme;
		final Gun gun;
		final BufferedImage enemy;

		Group(Theme theme, Gun gun, int enemyX, int enemyY) {
			this.theme = theme;
			this.gun = gun;
			this.enemy = Game.spritesheet.getSprite(enemyX, enemyY, 16, 16);
		}
	}

	private static final int ROOM_WIDTH = 9;
	private static final int GROUP_HEIGHT = 3;
	private static final int BOSS_TILES = Enemy3.SIZE / TILES_SIZE;
	private static final int BOSS_ROW = 2;
	private static final int FIRST_GROUP_ROW = BOSS_ROW + BOSS_TILES + 2;
	private static final int ENTRANCE_ROWS = 2;
	private static final int CREDITS_DISTANCE = 26;

	private static final Color FADE = new Color(20, 10, 39);
	private static final int CREDITS_SHADE = 225;
	private static final int FADE_TICKS = 40;
	private static final double CREDITS_SPEED = 2.5;
	private static final int CREDITS_HEIGHT = 330;
	private static final int SCREEN_WIDTH = Game.Width * Game.Scale;
	private static final int SCREEN_HEIGHT = Game.Height * Game.Scale;
	private static final int CREDITS_TICKS = (int) ((SCREEN_HEIGHT + CREDITS_HEIGHT) / CREDITS_SPEED);

	private static final String YEARS = "2021-2026";
	private static final int COPYRIGHT_SCALE = 3;
	private static final int COPYRIGHT_GAP = 14;
	private static final String[] COPYRIGHT = {
		"..#####..",
		".#.....#.",
		"#..###..#",
		"#.#.....#",
		"#.#.....#",
		"#.#.....#",
		"#..###..#",
		".#.....#.",
		"..#####.."
	};

	private final int left;
	private final int right;
	private int openTicks = 0;
	private int creditsTicks = 0;

	public EndingRoom() {
		super(Group.PURPLE.theme.wall);
		WIDTH = Game.Width / TILES_SIZE;
		HEIGHT = FIRST_GROUP_ROW + Group.values().length * GROUP_HEIGHT + ENTRANCE_ROWS + 1;
		tiles = new Tile[WIDTH * HEIGHT];
		left = (WIDTH - ROOM_WIDTH) / 2;
		right = left + ROOM_WIDTH - 1;
		buildFloorAndWalls();
		placeBoss();
		for(Group group : Group.values()) {
			placeGroup(group);
		}
		Game.player.setX(WIDTH / 2 * TILES_SIZE);
		Game.player.setY((HEIGHT - 2) * TILES_SIZE);
	}

	private static int topOf(Group group) {
		return FIRST_GROUP_ROW + (Group.values().length - 1 - group.ordinal()) * GROUP_HEIGHT;
	}

	private static Group groupAt(int y) {
		for(Group group : Group.values()) {
			if(y >= topOf(group)) {
				return group;
			}
		}
		return Group.GREEN;
	}

	private void buildFloorAndWalls() {
		for(int y = 0; y < HEIGHT; y++) {
			Theme theme = groupAt(y).theme;
			boolean sameWallAbove = y > 0 && groupAt(y - 1).theme == theme;
			for(int x = 0; x < WIDTH; x++) {
				boolean inside = x >= left && x <= right;
				if(inside && y > 0 && y < HEIGHT - 1) {
					setTile(new TileFloor(x * TILES_SIZE, y * TILES_SIZE, theme.floor));
				}else {
					boolean wallAbove = sameWallAbove && !(inside && y == HEIGHT - 1);
					setTile(new TileWall(x * TILES_SIZE, y * TILES_SIZE, theme.wallAt(x, y, wallAbove)));
				}
			}
		}
	}

	private static void setTile(Tile tile) {
		tiles[tile.x / TILES_SIZE + tile.y / TILES_SIZE * WIDTH] = tile;
	}

	private void placeBoss() {
		int x = (WIDTH - BOSS_TILES) / 2;
		place(x, BOSS_ROW, BOSS_TILES, Theme.GREEN, Game.spritesheet.getSprite(0, 240, Enemy3.SIZE, Enemy3.SIZE));
	}

	private void placeGroup(Group group) {
		int top = topOf(group);
		for(int x : new int[] {left, right}) {
			place(x, top, 1, group.theme, group.theme.deco1);
			place(x, top + GROUP_HEIGHT - 1, 1, group.theme, group.theme.deco2);
		}
		place(left, top + 1, 1, group.theme, group.enemy);
		place(right, top + 1, 1, group.theme, group.gun.item);
	}

	private void place(int x, int y, int size, Theme theme, BufferedImage sprite) {
		for(int xx = x; xx < x + size; xx++) {
			for(int yy = y; yy < y + size; yy++) {
				setTile(new TileWall(xx * TILES_SIZE, yy * TILES_SIZE, theme.floor));
			}
		}
		Game.entities.add(new Entity(x * TILES_SIZE, y * TILES_SIZE, size * TILES_SIZE, size * TILES_SIZE, sprite));
	}

	public boolean isShowingCredits() {
		return creditsTicks > 0;
	}

	public void skipCredits() {
		if(creditsTicks > FADE_TICKS) {
			creditsTicks = Math.max(creditsTicks, CREDITS_TICKS - FADE_TICKS);
			Sound.stop(Sfx.CREDITS);
		}
	}

	public void tick() {
		openTicks++;
		if(isShowingCredits()) {
			creditsTicks++;
		}else if(Game.player.getY() <= (BOSS_ROW + BOSS_TILES) * TILES_SIZE + CREDITS_DISTANCE) {
			creditsTicks = 1;
			Sound.play(Sfx.CREDITS);
		}
		if(creditsTicks >= CREDITS_TICKS) {
			Game.startNextLap();
			Sound.play(Sfx.NEXT_LEVEL);
		}
	}

	public void renderScreen(Graphics g) {
		if(openTicks < FADE_TICKS) {
			shade(g, 255 - 255 * openTicks / FADE_TICKS);
		}
		if(!isShowingCredits()) {
			return;
		}
		int ticksLeft = CREDITS_TICKS - creditsTicks;
		shade(g, CREDITS_SHADE * Math.min(creditsTicks, FADE_TICKS) / FADE_TICKS);
		int top = SCREEN_HEIGHT - (int) (creditsTicks * CREDITS_SPEED);
		Menu.drawTitle(g, "Monster Shoter", top + 60, 76f);
		g.setFont(Game.textFont);
		g.setColor(Menu.TEXT);
		Menu.drawCentered(g, "A game by Jiuk", top + 160);
		Menu.drawCentered(g, "Bad Joke Indie", top + 260);
		g.setColor(Menu.KEY);
		drawYears(g, top + 315);
		if(ticksLeft < FADE_TICKS) {
			shade(g, 255 - 255 * Math.max(0, ticksLeft) / FADE_TICKS);
		}
	}

	private static void drawYears(Graphics g, int y) {
		int symbolWidth = COPYRIGHT[0].length() * COPYRIGHT_SCALE;
		int x = (SCREEN_WIDTH - symbolWidth - COPYRIGHT_GAP - Menu.textWidth(g, YEARS)) / 2;
		int symbolTop = y - COPYRIGHT.length * COPYRIGHT_SCALE;
		for(int yy = 0; yy < COPYRIGHT.length; yy++) {
			for(int xx = 0; xx < COPYRIGHT[yy].length(); xx++) {
				if(COPYRIGHT[yy].charAt(xx) == '#') {
					g.fillRect(x + xx * COPYRIGHT_SCALE, symbolTop + yy * COPYRIGHT_SCALE, COPYRIGHT_SCALE, COPYRIGHT_SCALE);
				}
			}
		}
		Menu.drawText(g, YEARS, x + symbolWidth + COPYRIGHT_GAP, y);
	}

	private static void shade(Graphics g, int alpha) {
		g.setColor(new Color(FADE.getRed(), FADE.getGreen(), FADE.getBlue(), alpha));
		g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
	}
}
