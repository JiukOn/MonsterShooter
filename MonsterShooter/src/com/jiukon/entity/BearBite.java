package com.jiukon.entity;

import java.awt.Graphics;
import java.awt.Polygon;

import com.jiukon.world.Camera;

public class BearBite extends BearAttack {

	public static final int REACH = 24;

	private static final int DAMAGE = 22;
	private static final int WARN_TICKS = 50;
	private static final int AIM_TICKS = 6;
	private static final double LUNGE_SPEED = 2.6;
	private static final int REST_TICKS = 20;
	private static final int TEETH = 5;

	private double angle;
	private double lunged = 0;
	private int rest = 0;

	public BearBite(Enemy3 bear) {
		super(bear);
		angle = bear.playerAngle();
	}

	@Override
	public boolean tick() {
		ticks++;
		if(ticks <= WARN_TICKS) {
			if(ticks <= AIM_TICKS) {
				angle = bear.playerAngle();
			}
			return false;
		}
		if(rest > 0) {
			rest--;
			return rest == 0;
		}
		lunged += LUNGE_SPEED;
		if(!bear.stepAngle(angle, LUNGE_SPEED) || lunged >= REACH) {
			rest = REST_TICKS;
		}
		return false;
	}

	@Override
	public void hitPlayer() {
		if(ticks > WARN_TICKS && rest == 0) {
			rest = REST_TICKS;
		}
	}

	@Override
	public int damage(int touchDamage) {
		return ticks > WARN_TICKS && rest == 0 ? DAMAGE : touchDamage;
	}

	@Override
	public Enemy3.Mouth mouth() {
		return rest > 0 ? Enemy3.Mouth.SHUT : Enemy3.Mouth.WIDE;
	}

	@Override
	public void renderGround(Graphics g) {
		if(rest > 0) {
			return;
		}
		double dx = Math.cos(angle);
		double dy = Math.sin(angle);
		double centerX = bear.bodyCenterX() - Camera.x;
		double centerY = bear.bodyCenterY() - Camera.y;
		double side = Math.abs(dx) * 18 + Math.abs(dy) * 20;
		double edge = Math.min(20 / Math.max(0.01, Math.abs(dx)), 18 / Math.max(0.01, Math.abs(dy)));
		double far = edge + REACH - lunged;
		boolean blink = ticks / 5 % 2 == 0;
		for(int i = 0; i < TEETH; i++) {
			double from = -side + side * 2 * i / TEETH;
			double to = from + side * 2 / TEETH;
			g.setColor(OUTLINE);
			g.fillPolygon(tooth(centerX, centerY, dx, dy, from, to, far, 13));
			g.setColor(blink ? LIGHT : GREEN);
			g.fillPolygon(tooth(centerX, centerY, dx, dy, from + 1.5, to - 1.5, far - 2, 9));
		}
	}

	private static Polygon tooth(double centerX, double centerY, double dx, double dy, double from, double to, double far, int length) {
		Polygon tooth = new Polygon();
		addPoint(tooth, centerX, centerY, dx, dy, far, (from + to) / 2);
		addPoint(tooth, centerX, centerY, dx, dy, far - length, from);
		addPoint(tooth, centerX, centerY, dx, dy, far - length, to);
		return tooth;
	}

	private static void addPoint(Polygon shape, double centerX, double centerY, double dx, double dy, double ahead, double side) {
		shape.addPoint((int) Math.round(centerX + dx * ahead - dy * side), (int) Math.round(centerY + dy * ahead + dx * side));
	}
}
