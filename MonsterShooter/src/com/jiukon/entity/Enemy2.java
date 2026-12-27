package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.List;

import com.jiukon.main.Game;
import com.jiukon.main.Sfx;
import com.jiukon.main.Sound;
import com.jiukon.world.Camera;

public class Enemy2 extends Ghost {

	private static final int DASH_DAMAGE = 4;
	private static final int SIGHT = 85;
	private static final int WINDUP_TICKS = 34;
	private static final int AIM_LOCK = 10;
	private static final int DASH_TICKS = 38;
	private static final double DASH_SPEED = 2.2;
	private static final int DIZZY_TICKS = 45;
	private static final int WAIT_TICKS = 140;
	private static final Color OUTLINE = new Color(35, 20, 82);
	private static final Color GLOW = new Color(255, 170, 255);

	private int windup = 0;
	private int dash = 0;
	private int wait = 40 + Game.rand.nextInt(WAIT_TICKS);
	private double angle;

	public Enemy2(int x, int y, int height, int width, BufferedImage sprite) {
		super(x, y, height, width, 20, 2, 2, 32, 112, 48, 112, 0, 128);
		pitch = 0.85;
	}

	@Override
	protected List<Enemy2> peers() {
		return Game.enemies2;
	}

	@Override
	protected void act() {
		if(dash > 0) {
			dash--;
			if(!stepAngle(angle, DASH_SPEED) || dash == 0) {
				interrupt();
			}
		}else if(windup > 0) {
			windup--;
			if(windup >= AIM_LOCK) {
				angle = playerAngle();
			}
			if(windup == 0) {
				dash = DASH_TICKS;
				Sound.play(Sfx.DASH);
			}
		}else if(wait > WAIT_TICKS) {
			wait--;
		}else {
			if(wait > 0) {
				wait--;
			}else if(isMyTurn() && seesPlayer(SIGHT)) {
				windup = WINDUP_TICKS;
				Sound.play(Sfx.DASH_WARNING);
				return;
			}
			chase(0.5, 72);
		}
	}

	private boolean isMyTurn() {
		for(Enemy2 other : peers()) {
			if(other.dash > 0 || other.windup > 0) {
				return false;
			}
		}
		return true;
	}

	@Override
	protected int strikeDamage() {
		return dash > 0 ? DASH_DAMAGE : super.strikeDamage();
	}

	@Override
	protected void interrupt() {
		if(dash > 0 || windup > 0) {
			Sound.stop(Sfx.DASH_WARNING);
			dash = 0;
			windup = 0;
			wait = WAIT_TICKS + DIZZY_TICKS;
		}
	}

	@Override
	public void render(Graphics g) {
		int left = this.getX() - Camera.x;
		int top = this.getY() - Camera.y;
		if(dash > 0) {
			for(int i = 3; i >= 1; i--) {
				int trailX = (int) (left + 8 - Math.cos(angle) * i * 8);
				int trailY = (int) (top + 10 - Math.sin(angle) * i * 8);
				BShoot.ball(g, trailX, trailY, 9 - i * 2, OUTLINE);
				BShoot.ball(g, trailX, trailY, 7 - i * 2, GLOW);
			}
		}
		super.render(g);
		if(windup > 0) {
			int size = 3 + (WINDUP_TICKS - windup) / 6;
			int shake = windup / 3 % 2;
			g.setColor(OUTLINE);
			g.fillRect(left + 7 - size + shake, top + 1, size * 2 + 1, 3);
			g.fillRect(left + 6 + shake, top + 2 - size, 3, size * 2 + 1);
			g.setColor(windup / 4 % 2 == 0 ? Color.WHITE : GLOW);
			g.fillRect(left + 8 - size + shake, top + 2, size * 2 - 1, 1);
			g.fillRect(left + 7 + shake, top + 3 - size, 1, size * 2 - 1);
		}else if(wait > WAIT_TICKS) {
			for(int i = 0; i < 3; i++) {
				double turn = wait * 0.15 + i * Math.PI * 2 / 3;
				int starX = left + 8 + (int) Math.round(Math.cos(turn) * 7);
				int starY = top - 2 + (int) Math.round(Math.sin(turn) * 2);
				BShoot.ball(g, starX, starY, 4, OUTLINE);
				BShoot.ball(g, starX, starY, 2, Color.WHITE);
			}
		}
	}
}
