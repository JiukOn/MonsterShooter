package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Polygon;

import com.jiukon.main.Game;
import com.jiukon.main.Sfx;
import com.jiukon.main.Sound;
import com.jiukon.world.Camera;
import com.jiukon.world.World;

public class BearBeam extends BearAttack {

	private static final int DAMAGE = 20;
	private static final int AIM_TICKS = 34;
	private static final int LOCK_TICKS = 46;
	private static final int FIRE_TICKS = 24;
	private static final int REST_TICKS = 14;
	private static final int MAX_AIM_TICKS = 110;
	private static final int REACTION_TICKS = 21;
	private static final int HALF_WIDTH = 5;
	private static final int PLAYER_HALF = 6;
	private static final int LENGTH = 700;
	private static final int MOUTH_X = 24;
	private static final int MOUTH_Y = 32;
	private static final Color CORE = new Color(246, 255, 240);

	private enum Step { AIM, LOCK, FIRE, REST }

	private Step step = Step.AIM;
	private int shots;
	private double angle;
	private boolean hit = false;

	public BearBeam(Enemy3 bear, int shots) {
		super(bear);
		this.shots = shots;
		aim();
		Sound.play(Sfx.BEAM_AIM);
	}

	@Override
	public boolean tick() {
		ticks++;
		switch(step) {
		case AIM:
			aim();
			if(ticks >= AIM_TICKS && canEscape()) {
				start(Step.LOCK);
			}else if(ticks >= MAX_AIM_TICKS) {
				return true;
			}
			return false;
		case LOCK:
			if(ticks >= LOCK_TICKS) {
				hit = false;
				start(Step.FIRE);
			}
			return false;
		case FIRE:
			if(!hit && touches(Game.player.x, Game.player.y)) {
				hit = true;
				Game.player.hurt(DAMAGE);
			}
			if(ticks >= FIRE_TICKS) {
				shots--;
				start(shots > 0 ? Step.AIM : Step.REST);
			}
			return false;
		default:
			return ticks >= REST_TICKS;
		}
	}

	private void start(Step next) {
		step = next;
		ticks = 0;
		if(step != Step.REST) {
			Sound.play(step == Step.AIM ? Sfx.BEAM_AIM : step == Step.LOCK ? Sfx.BEAM_LOCK : Sfx.BEAM);
		}
	}

	private double mouthX() {
		return bear.x + MOUTH_X;
	}

	private double mouthY() {
		return bear.y + MOUTH_Y;
	}

	private void aim() {
		angle = Math.atan2(Game.player.y + 8 - mouthY(), Game.player.x + 8 - mouthX());
	}

	private boolean touches(double playerX, double playerY) {
		double offsetX = playerX + 8 - mouthX();
		double offsetY = playerY + 8 - mouthY();
		double ahead = offsetX * Math.cos(angle) + offsetY * Math.sin(angle);
		double side = offsetY * Math.cos(angle) - offsetX * Math.sin(angle);
		return ahead > 0 && Math.abs(side) < HALF_WIDTH + PLAYER_HALF;
	}

	private boolean canEscape() {
		for(int dx = -1; dx <= 1; dx++) {
			for(int dy = -1; dy <= 1; dy++) {
				double playerX = Game.player.x;
				double playerY = Game.player.y;
				for(int i = REACTION_TICKS; i < LOCK_TICKS; i++) {
					double nextX = playerX + dx * Game.player.speed;
					double nextY = playerY + dy * Game.player.speed;
					if(World.isfree((int) nextX, (int) playerY)) {
						playerX = nextX;
					}
					if(World.isfree((int) playerX, (int) nextY)) {
						playerY = nextY;
					}
				}
				if(!touches(playerX, playerY)) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public int jaw() {
		return step == Step.REST ? BearFace.CLOSED : BearFace.OPEN;
	}

	@Override
	public void render(Graphics g) {
		if(step == Step.REST) {
			return;
		}
		int cx = (int) mouthX() - Camera.x;
		int cy = (int) mouthY() - Camera.y;
		if(step == Step.AIM) {
			dashes(g, 3, OUTLINE);
			dashes(g, 1, GREEN);
			glow(g, cx, cy, 3 + Math.min(ticks, AIM_TICKS) / 7);
		}else if(step == Step.LOCK) {
			strip(g, -HALF_WIDTH - 1, -HALF_WIDTH + 2, OUTLINE);
			strip(g, HALF_WIDTH - 2, HALF_WIDTH + 1, OUTLINE);
			Color flash = ticks / 4 % 2 == 0 ? LIGHT : GREEN;
			strip(g, -HALF_WIDTH, -HALF_WIDTH + 1, flash);
			strip(g, HALF_WIDTH - 1, HALF_WIDTH, flash);
			glow(g, cx, cy, 8 + ticks / 12);
		}else {
			int fade = Math.max(0, ticks - FIRE_TICKS + 5);
			int pulse = ticks / 3 % 2;
			strip(g, -HALF_WIDTH - 2 + fade, HALF_WIDTH + 2 - fade, OUTLINE);
			strip(g, -HALF_WIDTH + fade, HALF_WIDTH - fade, GREEN);
			strip(g, -HALF_WIDTH + 2 + fade, HALF_WIDTH - 2 - fade, LIGHT);
			strip(g, -1 - pulse, 1 + pulse, CORE);
			glow(g, cx, cy, 13 + pulse - fade);
		}
	}

	private static void glow(Graphics g, int cx, int cy, int size) {
		BShoot.ball(g, cx, cy, size + 2, OUTLINE);
		BShoot.ball(g, cx, cy, size, GREEN);
		BShoot.ball(g, cx, cy, size - 3, LIGHT);
	}

	private void dashes(Graphics g, int size, Color color) {
		g.setColor(color);
		for(int distance = ticks / 2 % 8; distance < LENGTH; distance += 8) {
			for(int i = 0; i < 4; i++) {
				int px = (int) Math.round(mouthX() + Math.cos(angle) * (distance + i)) - Camera.x;
				int py = (int) Math.round(mouthY() + Math.sin(angle) * (distance + i)) - Camera.y;
				g.fillRect(px - size / 2, py - size / 2, size, size);
			}
		}
	}

	private void strip(Graphics g, double from, double to, Color color) {
		if(to <= from) {
			return;
		}
		Polygon strip = new Polygon();
		addPoint(strip, 0, from);
		addPoint(strip, LENGTH, from);
		addPoint(strip, LENGTH, to);
		addPoint(strip, 0, to);
		g.setColor(color);
		g.fillPolygon(strip);
		g.drawPolygon(strip);
	}

	private void addPoint(Polygon strip, double ahead, double side) {
		double px = mouthX() + Math.cos(angle) * ahead - Math.sin(angle) * side;
		double py = mouthY() + Math.sin(angle) * ahead + Math.cos(angle) * side;
		strip.addPoint((int) Math.round(px) - Camera.x, (int) Math.round(py) - Camera.y);
	}
}
