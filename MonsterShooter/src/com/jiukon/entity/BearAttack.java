package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jiukon.world.Camera;

public abstract class BearAttack {

	protected static final Color OUTLINE = new Color(27, 63, 67);
	protected static final Color GREEN = new Color(92, 200, 120);
	protected static final Color LIGHT = new Color(212, 255, 208);

	protected final Enemy3 bear;
	protected int ticks = 0;

	protected BearAttack(Enemy3 bear) {
		this.bear = bear;
	}

	public abstract boolean tick();

	public abstract Enemy3.Mouth mouth();

	public int damage(int touchDamage) {
		return touchDamage;
	}

	public boolean isHidden() {
		return false;
	}

	public void hitPlayer() {
	}

	public void renderGround(Graphics g) {
	}

	public void renderBody(Graphics g, BufferedImage sprite) {
		g.drawImage(sprite, bear.getX() - Camera.x, bear.getY() - Camera.y, null);
	}

	public void render(Graphics g) {
	}
}
