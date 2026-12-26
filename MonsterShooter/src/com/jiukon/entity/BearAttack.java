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

	public abstract int jaw();

	public double jawSpeed() {
		return 1;
	}

	public boolean touchesPlayer(boolean touchingBody) {
		return touchingBody;
	}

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
		drawAt(g, sprite, 0, 0);
	}

	protected void drawAt(Graphics g, BufferedImage sprite, int offsetX, int offsetY) {
		g.drawImage(sprite, bear.getX() + offsetX - Camera.x, bear.getY() + offsetY - Camera.y, null);
	}

	public void render(Graphics g) {
	}
}
