package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Shape;
import java.awt.image.BufferedImage;

import com.jiukon.main.Game;
import com.jiukon.main.Lap;
import com.jiukon.main.Sfx;
import com.jiukon.main.Sound;
import com.jiukon.world.Camera;
import com.jiukon.world.World;

public class BearBurrow extends BearAttack {

	private static final int SIZE = Enemy3.SIZE;
	private static final int SINK_TICKS = 36;
	private static final int RISE_TICKS = 16;
	private static final int WARN_TICKS = 48;
	private static final int REST_TICKS = 26;
	private static final int MAX_DIG_TICKS = 120;
	private static final int MAX_MOVES = 2;
	private static final double DIG_SPEED = 1.5;
	private static final int NEAR = 72;
	private static final int MIN_GAP = 18;
	private static final int BEST_GAP = 26;
	private static final int TRAIL = 14;
	private static final int TRAIL_STEP = 5;
	private static final int DIG_SOUND_TICKS = 20;
	private static final int GROUND = 44;
	private static final Color DIRT = new Color(70, 92, 58);
	private static final Color DIRT_LIGHT = new Color(122, 150, 92);

	private enum Step { SINK, DIG, WARN, RISE, REST }

	private final double[] trailX = new double[TRAIL];
	private final double[] trailY = new double[TRAIL];
	private Step step = Step.SINK;
	private int trailSize = 0;
	private int digTicks = 0;
	private int moves = 0;
	private double speed;
	private int[] exit;

	public BearBurrow(Enemy3 bear) {
		super(bear);
		Sound.play(Sfx.SINK);
	}

	@Override
	public boolean tick() {
		ticks++;
		switch(step) {
		case SINK:
			if(ticks >= SINK_TICKS) {
				speed = Math.max(Lap.speed(DIG_SPEED), bear.playerDistance() / (MAX_DIG_TICKS * 0.6));
				start(Step.DIG);
			}
			return false;
		case DIG:
			dig();
			return false;
		case WARN:
			if(ticks >= WARN_TICKS) {
				comeOut();
			}
			return false;
		case RISE:
			if(ticks >= RISE_TICKS) {
				start(Step.REST);
			}
			return false;
		default:
			return ticks >= REST_TICKS;
		}
	}

	private void start(Step next) {
		step = next;
		ticks = 0;
	}

	private void dig() {
		if(digTicks % DIG_SOUND_TICKS == 0) {
			Sound.playVaried(Sfx.DIG);
		}
		if(digTicks % TRAIL_STEP == 0) {
			for(int i = TRAIL - 1; i > 0; i--) {
				trailX[i] = trailX[i - 1];
				trailY[i] = trailY[i - 1];
			}
			trailX[0] = bear.x + SIZE / 2;
			trailY[0] = bear.y + GROUND;
			trailSize = Math.min(TRAIL, trailSize + 1);
		}
		digTicks++;
		if(exit == null && (bear.playerDistance() < NEAR || digTicks >= MAX_DIG_TICKS / 2)) {
			exit = findExit();
		}
		if(exit == null) {
			move(Game.player.x + 8 - SIZE / 2, Game.player.y + 8 - SIZE / 2);
		}else if(move(exit[0], exit[1]) || digTicks >= MAX_DIG_TICKS) {
			bear.x = exit[0];
			bear.y = exit[1];
			start(Step.WARN);
			Sound.play(Sfx.RISE_WARNING);
		}
	}

	private boolean move(double targetX, double targetY) {
		double distance = Math.hypot(targetX - bear.x, targetY - bear.y);
		if(distance <= speed) {
			bear.x = targetX;
			bear.y = targetY;
			return true;
		}
		bear.x += (targetX - bear.x) / distance * speed;
		bear.y += (targetY - bear.y) / distance * speed;
		return false;
	}

	private void comeOut() {
		if(gapToPlayer(bear.getX(), bear.getY()) < 4) {
			exit = findExit();
			moves++;
			if(moves <= MAX_MOVES) {
				start(Step.DIG);
				digTicks = MAX_DIG_TICKS / 2;
				return;
			}
			bear.x = exit[0];
			bear.y = exit[1];
		}
		start(Step.RISE);
		Sound.play(Sfx.RISE);
		bear.surface();
	}

	private static double gapToPlayer(int x, int y) {
		double gapX = Math.max(x - Game.player.x - 16, Game.player.x - x - SIZE);
		double gapY = Math.max(y - Game.player.y - 16, Game.player.y - y - SIZE);
		return Math.max(gapX, gapY);
	}

	private int[] findExit() {
		int[] best = {bear.getX(), bear.getY()};
		double bestCost = Double.MAX_VALUE;
		for(int cellX = 0; cellX <= World.WIDTH - SIZE / World.TILES_SIZE; cellX++) {
			for(int cellY = 0; cellY <= World.HEIGHT - SIZE / World.TILES_SIZE; cellY++) {
				int x = cellX * World.TILES_SIZE;
				int y = cellY * World.TILES_SIZE;
				double gap = gapToPlayer(x, y);
				if(gap < MIN_GAP || !World.isfree(x, y, SIZE, SIZE)) {
					continue;
				}
				double cost = Math.abs(gap - BEST_GAP) * 4 + Math.hypot(x - bear.x, y - bear.y) / 2;
				if(cost < bestCost) {
					bestCost = cost;
					best = new int[] {x, y};
				}
			}
		}
		return best;
	}

	@Override
	public boolean isHidden() {
		return step == Step.SINK && ticks > SINK_TICKS / 2 || step == Step.DIG || step == Step.WARN;
	}

	@Override
	public int jaw() {
		return step == Step.SINK || step == Step.REST ? BearFace.CLOSED : BearFace.OPEN;
	}

	private int sunk() {
		switch(step) {
		case SINK:
			return GROUND * ticks / SINK_TICKS;
		case RISE:
			return GROUND - GROUND * ticks / RISE_TICKS;
		case REST:
			return 0;
		default:
			return GROUND;
		}
	}

	@Override
	public void renderBody(Graphics g, BufferedImage sprite) {
		int left = bear.getX() - Camera.x;
		int top = bear.getY() - Camera.y;
		if(step == Step.REST) {
			super.renderBody(g, sprite);
		}else if(step == Step.SINK || step == Step.RISE) {
			int shake = ticks / 3 % 2;
			Shape clip = g.getClip();
			g.clipRect(left - 1, top, SIZE + 2, GROUND);
			g.drawImage(sprite, left + shake, top + sunk(), null);
			g.setClip(clip);
			dirt(g, left + SIZE / 2, top + GROUND, 23, 6);
		}else {
			drawStem(g, sprite, left, top);
		}
	}

	private void drawStem(Graphics g, BufferedImage sprite, int left, int top) {
		int sway = ticks / 6 % 2;
		int bottom = top + GROUND;
		dirt(g, left + SIZE / 2, bottom, 13, 5);
		g.drawImage(sprite.getSubimage(20, 3, 8, 9), left + 20 + sway, bottom - 11, null);
		dirt(g, left + SIZE / 2, bottom + 1, 7, 3);
	}

	private void dirt(Graphics g, int cx, int cy, int reach, int size) {
		for(int layer = 0; layer < 3; layer++) {
			for(int i = -reach; i <= reach; i += 4) {
				int bump = (Math.abs(i * 7) + ticks / 4) % 3;
				BShoot.ball(g, cx + i, cy - bump - layer, size + 2 - layer * 2, layer == 0 ? OUTLINE : layer == 1 ? DIRT : DIRT_LIGHT);
			}
		}
	}

	@Override
	public void renderGround(Graphics g) {
		if(step == Step.WARN || step == Step.RISE) {
			ring(g);
		}
		if(step == Step.DIG || step == Step.WARN) {
			trail(g);
		}
	}

	private void trail(Graphics g) {
		int left = step == Step.WARN ? Math.max(0, trailSize - ticks / 3) : trailSize;
		for(int i = left - 1; i >= 0; i--) {
			int size = Math.max(3, 8 - i / 2);
			int cx = (int) trailX[i] - Camera.x;
			int cy = (int) trailY[i] - Camera.y;
			BShoot.ball(g, cx, cy, size + 2, OUTLINE);
			BShoot.ball(g, cx, cy, size, DIRT);
			BShoot.ball(g, cx, cy - 1, size - 3, DIRT_LIGHT);
		}
	}

	private void ring(Graphics g) {
		int left = bear.getX() - Camera.x;
		int top = bear.getY() - Camera.y;
		int shake = ticks / 4 % 2;
		Color flash = ticks / 6 % 2 == 0 ? LIGHT : GREEN;
		for(int layer = 0; layer < 2; layer++) {
			for(int i = 0; i < 20; i++) {
				double angle = Math.PI * 2 * i / 20;
				int px = left + SIZE / 2 + (int) Math.round(Math.cos(angle) * (SIZE / 2 - 2)) + shake;
				int py = top + SIZE / 2 + (int) Math.round(Math.sin(angle) * (SIZE / 2 - 2));
				BShoot.ball(g, px, py, layer == 0 ? 6 : 4, layer == 0 ? OUTLINE : flash);
			}
		}
	}
}
