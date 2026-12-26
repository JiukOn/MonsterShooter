package com.jiukon.entity;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import com.jiukon.main.Game;
import com.jiukon.main.Sfx;
import com.jiukon.main.Sound;

public class BearBite extends BearAttack {

	public static final int TRIGGER_GAP = 20;

	private static final int DAMAGE = 22;
	private static final int WARN_TICKS = 42;
	private static final int AIM_TICKS = 6;
	private static final int REACH = 36;
	private static final double LUNGE_SPEED = 3.6;
	private static final int REST_TICKS = 14;
	private static final int HOLD_TICKS = 22;
	private static final int CHEW_TICKS = 5;
	private static final int GRIP = -3;
	private static final int GRIP_OPEN = 2;
	private static final double GRIP_SPEED = 3;
	private static final int JUMP_BACK = 36;
	private static final int PULL_BACK = 6;
	private static final int SHAKE_TICKS = 16;
	private static final int MOUTH_X = 24;
	private static final int MOUTH_Y = 32;
	private static final int MOUTH_HALF = 11;
	private static final int PLAYER_MARGIN = 2;

	private enum Step { WARN, LUNGE, HOLD, REST }

	private Step step = Step.WARN;
	private double angle;
	private double lunged = 0;

	public BearBite(Enemy3 bear) {
		super(bear);
		aim();
		Sound.play(Sfx.BITE_WARNING);
	}

	private void aim() {
		angle = Math.atan2(Game.player.y + 8 - bear.y - MOUTH_Y, Game.player.x + 8 - bear.x - MOUTH_X);
	}

	private void start(Step next) {
		if(step == Step.LUNGE) {
			Sound.play(Sfx.BITE);
		}
		step = next;
		ticks = 0;
	}

	@Override
	public boolean tick() {
		ticks++;
		switch(step) {
		case WARN:
			if(ticks <= AIM_TICKS) {
				aim();
			}
			if(ticks >= WARN_TICKS) {
				start(Step.LUNGE);
			}
			return false;
		case LUNGE:
			lunged += LUNGE_SPEED;
			if(!bear.stepAngle(angle, LUNGE_SPEED) || lunged >= REACH) {
				start(Step.REST);
			}
			return false;
		case HOLD:
			followPlayer();
			if(ticks >= HOLD_TICKS) {
				bear.startPush(-Math.cos(angle), -Math.sin(angle), JUMP_BACK);
				start(Step.REST);
			}
			return false;
		default:
			return ticks >= REST_TICKS;
		}
	}

	private void followPlayer() {
		double offsetX = Game.player.x + 8 - bear.x - MOUTH_X;
		double offsetY = Game.player.y + 8 - bear.y - MOUTH_Y;
		bear.step(limit(offsetX), limit(offsetY));
	}

	private static double limit(double offset) {
		return Math.max(-GRIP_SPEED, Math.min(GRIP_SPEED, offset));
	}

	@Override
	public boolean touchesPlayer(boolean touchingBody) {
		if(step == Step.WARN) {
			return touchingBody;
		}
		if(step != Step.LUNGE) {
			return false;
		}
		Rectangle mouth = new Rectangle(bear.getX() + MOUTH_X - MOUTH_HALF, bear.getY() + MOUTH_Y - MOUTH_HALF, MOUTH_HALF * 2, MOUTH_HALF * 2);
		return mouth.intersects(Game.player.getX() + PLAYER_MARGIN, Game.player.getY() + PLAYER_MARGIN, 16 - PLAYER_MARGIN * 2, 16 - PLAYER_MARGIN * 2);
	}

	@Override
	public void hitPlayer() {
		if(step == Step.LUNGE) {
			start(Step.HOLD);
		}
	}

	@Override
	public int damage(int touchDamage) {
		return step == Step.LUNGE ? DAMAGE : touchDamage;
	}

	@Override
	public int jaw() {
		if(step == Step.WARN || step == Step.LUNGE) {
			return BearFace.OPEN;
		}
		if(step == Step.HOLD) {
			return ticks / CHEW_TICKS % 2 == 0 ? GRIP : GRIP_OPEN;
		}
		return BearFace.CLOSED;
	}

	@Override
	public double jawSpeed() {
		return step == Step.WARN ? 0.4 : step == Step.HOLD ? 1.5 : 3;
	}

	@Override
	public void renderBody(Graphics g, BufferedImage sprite) {
		double back = 0;
		int shake = 0;
		if(step == Step.WARN) {
			back = PULL_BACK * Math.min(1, ticks * 1.5 / WARN_TICKS);
			shake = ticks > WARN_TICKS - SHAKE_TICKS ? ticks / 2 % 2 : 0;
		}else if(step == Step.LUNGE) {
			back = Math.max(0, PULL_BACK - lunged);
		}
		int offsetX = (int) Math.round(-Math.cos(angle) * back) + shake;
		int offsetY = (int) Math.round(-Math.sin(angle) * back);
		drawAt(g, sprite, offsetX, offsetY);
	}

	@Override
	public void render(Graphics g) {
		if(step == Step.HOLD) {
			Game.player.render(g);
			drawAt(g, bear.teeth(), 0, 0);
		}
	}
}
