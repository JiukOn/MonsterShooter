package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;

import com.jiukon.main.Game;
import com.jiukon.world.Camera;

public class Fire extends Entity {

	private static final int LIFE_TICKS = 150;
	private static final int DAMAGE = 2;
	private static final Color OUTLINE = new Color(90, 28, 20);
	private static final Color FLAME = new Color(255, 142, 40);
	private static final Color CORE = new Color(255, 240, 160);

	private int ticks = LIFE_TICKS;

	public Fire(int x, int y) {
		super(x, y, 16, 16, null);
		setMask(4, 6, 8, 8);
	}

	@Override
	public void tick() {
		ticks--;
		if(isColliding(this, Game.player)) {
			Game.player.burn(DAMAGE);
		}
		if(ticks == 0) {
			Game.fires.remove(this);
		}
	}

	@Override
	public void render(Graphics g) {
		int size = Math.min(8, 2 + ticks / 10);
		int cx = this.getX() + 8 - Camera.x;
		int bottom = this.getY() + 14 - Camera.y;
		int sway = ticks / 8 % 2 * 2 - 1;
		flame(g, cx, bottom + 1, size + 2, sway, OUTLINE);
		flame(g, cx, bottom, size, sway, FLAME);
		flame(g, cx, bottom, size - 4, sway, CORE);
	}

	private static void flame(Graphics g, int cx, int bottom, int size, int sway, Color color) {
		int height = size * 3 / 2;
		g.setColor(color);
		for(int row = 0; row < height; row++) {
			double up = (double) row / height;
			int rowWidth = (int) Math.round(size * (up < 0.3 ? 0.7 + up : 1.43 * (1 - up)));
			int lean = up > 0.6 ? sway : 0;
			g.fillRect(cx - rowWidth / 2 + lean, bottom - row - 1, Math.max(1, rowWidth), 1);
		}
	}
}
