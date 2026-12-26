package com.jiukon.graficos;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

public class GameCursor {

	private static final Color OUTLINE = new Color(28, 8, 38);
	private static final Color LIGHT = new Color(225, 191, 255);
	private static final Color MIDDLE = new Color(184, 110, 245);
	private static final Color SHADOW = new Color(128, 40, 194);
	private static final Color AIM = new Color(255, 244, 255);

	private static final String[] CROSSHAIR = {
		".......###.......",
		".......#o#.......",
		".......#o#.......",
		".......#o#.......",
		".......###.......",
		".................",
		".................",
		"#####...#...#####",
		"#ooo#..#o#..#ooo#",
		"#####...#...#####",
		".................",
		".................",
		".......###.......",
		".......#o#.......",
		".......#o#.......",
		".......#o#.......",
		".......###......."
	};
	private static final String[] ARROW = {
		"##.........",
		"#l#........",
		"#ll#.......",
		"#lmm#......",
		"#lmmm#.....",
		"#lmmmm#....",
		"#lmmmmm#...",
		"#lmmmmmm#..",
		"#lmmmmsss#.",
		"#lmmss#####",
		"#lms#s#....",
		"#ss##ms#...",
		"#s#.#ms#...",
		"##...#ss#..",
		".....####.."
	};

	private static final long REST_NANOS = 1500000000L;

	private final int scale;
	private final BufferedImage crosshair = paint(CROSSHAIR);
	private final BufferedImage arrow = paint(ARROW);

	private volatile Point position;
	private volatile boolean visible = false;
	private volatile boolean changed = false;
	private volatile long lastMove = 0;

	public GameCursor(int scale) {
		this.scale = scale;
	}

	public static Cursor invisible() {
		BufferedImage empty = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		return Toolkit.getDefaultToolkit().createCustomCursor(empty, new Point(0, 0), "invisible");
	}

	public void moveTo(Point point) {
		position = point;
		lastMove = System.nanoTime();
		visible = true;
		changed = true;
	}

	public void hide() {
		visible = false;
		changed = true;
	}

	public boolean takeChange() {
		boolean result = changed;
		changed = false;
		return result;
	}

	public boolean isResting() {
		return System.nanoTime() - lastMove > REST_NANOS;
	}

	public void renderCrosshair(Graphics g, CrtScreen crt) {
		render(g, crt, crosshair, CROSSHAIR.length / 2);
	}

	public void renderArrow(Graphics g, CrtScreen crt) {
		render(g, crt, arrow, 1);
	}

	private void render(Graphics g, CrtScreen crt, BufferedImage sprite, int hotSpot) {
		Point point = position;
		if(!visible || point == null) {
			return;
		}
		Point2D.Double target = crt.toScreen(point.x, point.y);
		double offset = (hotSpot + 0.5) * scale;
		int x = (int) Math.round(target.x + 0.5 - offset);
		int y = (int) Math.round(target.y + 0.5 - offset);
		g.drawImage(sprite, x, y, sprite.getWidth() * scale, sprite.getHeight() * scale, null);
	}

	private static BufferedImage paint(String[] rows) {
		BufferedImage sprite = new BufferedImage(rows[0].length(), rows.length, BufferedImage.TYPE_INT_ARGB);
		for(int y = 0; y < rows.length; y++) {
			for(int x = 0; x < rows[y].length(); x++) {
				Color color = colorOf(rows[y].charAt(x));
				if(color != null) {
					sprite.setRGB(x, y, color.getRGB());
				}
			}
		}
		return sprite;
	}

	private static Color colorOf(char symbol) {
		switch(symbol) {
		case '#':
			return OUTLINE;
		case 'l':
			return LIGHT;
		case 'm':
			return MIDDLE;
		case 's':
			return SHADOW;
		case 'o':
			return AIM;
		default:
			return null;
		}
	}
}
