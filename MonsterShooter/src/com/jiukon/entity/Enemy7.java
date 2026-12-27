package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.List;

import com.jiukon.main.Game;
import com.jiukon.main.Sfx;
import com.jiukon.main.Sound;
import com.jiukon.world.Camera;

public class Enemy7 extends Ghost {

	private static final int SIGHT = 100;
	private static final int SHOCK_START = 34;
	private static final int SHOCK_RADIUS = 34;
	private static final int SHOCK_DAMAGE = 5;
	private static final int CHARGE_TICKS = 40;
	private static final int FLASH_TICKS = 14;
	private static final int WAIT_TICKS = 120;
	private static final int SWIM_TICKS = 48;
	private static final Color OUTLINE = new Color(16, 38, 60);
	private static final Color SHOCK = new Color(255, 236, 120);

	private final int side = Game.rand.nextBoolean() ? 1 : -1;
	private int swim = Game.rand.nextInt(SWIM_TICKS);
	private int charge = 0;
	private int flash = 0;
	private int wait = 0;

	public Enemy7(int x, int y, int height, int width, BufferedImage sprite) {
		super(x, y, height, width, 22, 4, 3, 0, 544, 16, 544, 32, 544);
		pitch = 0.95;
	}

	@Override
	protected List<Enemy7> peers() {
		return Game.enemies7;
	}

	@Override
	public void tick() {
		if(flash > 0) {
			flash--;
		}
		super.tick();
	}

	@Override
	protected void act() {
		if(charge > 0) {
			charge--;
			if(charge == 0) {
				shock();
			}
			return;
		}
		if(wait > 0) {
			wait--;
		}
		if(!seesPlayer(SIGHT)) {
			chase(0.5, 72);
			return;
		}
		if(wait == 0 && playerDistance() < SHOCK_START) {
			charge = CHARGE_TICKS;
			Sound.play(Sfx.SHOCK_WARNING);
			return;
		}
		swim = (swim + 1) % SWIM_TICKS;
		double impulse = Math.max(0.1, 1.1 - swim * 0.04);
		stepAngle(playerAngle() + side * (wait > 0 ? 1.4 : 0.7), impulse);
	}

	private void shock() {
		flash = FLASH_TICKS;
		wait = WAIT_TICKS;
		Sound.play(Sfx.SHOCK);
		if(seesPlayer(SHOCK_RADIUS)) {
			Game.player.hurt(SHOCK_DAMAGE);
			recoil(recoilDistance());
		}
	}

	@Override
	protected void interrupt() {
		if(charge > 0) {
			charge = 0;
			Sound.stop(Sfx.SHOCK_WARNING);
			wait = WAIT_TICKS;
		}
	}

	@Override
	public void render(Graphics g) {
		int cx = (int) centerX() - Camera.x;
		int cy = (int) centerY() - Camera.y;
		if(charge > 0) {
			int radius = SHOCK_RADIUS * (CHARGE_TICKS - charge) / CHARGE_TICKS;
			renderRing(g, cx, cy, SHOCK_RADIUS, 20, 0);
			renderRing(g, cx, cy, radius, 12, 0);
		}
		super.render(g);
		if(flash > 0) {
			renderRing(g, cx, cy, SHOCK_RADIUS - flash, 40, 3);
			renderRing(g, cx, cy, SHOCK_RADIUS * 2 / 3, 26, 3);
		}
	}

	private void renderRing(Graphics g, int cx, int cy, int radius, int dots, int zigzag) {
		for(int layer = 0; layer < 2; layer++) {
			g.setColor(layer == 0 ? OUTLINE : flash / 3 % 2 == 1 ? Color.WHITE : SHOCK);
			for(int i = 0; i < dots; i++) {
				double turn = Math.PI * 2 * i / dots;
				int reach = radius + (i % 2 == 0 ? zigzag : -zigzag);
				int dotX = cx + (int) Math.round(Math.cos(turn) * reach);
				int dotY = cy + (int) Math.round(Math.sin(turn) * reach);
				g.fillRect(dotX - 2 + layer, dotY - 2 + layer, layer == 0 ? 4 : 2, layer == 0 ? 4 : 2);
			}
		}
	}
}
