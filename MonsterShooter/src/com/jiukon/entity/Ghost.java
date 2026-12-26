package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jiukon.main.Game;
import com.jiukon.main.Lap;
import com.jiukon.world.Camera;
import com.jiukon.world.World;

public abstract class Ghost extends Entity {

	private static final int DAMAGE_TICKS = 10;
	private static final int BURN_INTERVAL = 20;
	private static final int PUSH_SPEED = 2;
	private static final Color FLAME = new Color(255, 142, 40);
	private static final Color FLAME_CORE = new Color(255, 230, 120);
	private static final Color SLIME = new Color(20, 60, 44);
	private static final Color SLIME_LIGHT = new Color(196, 255, 140);

	protected int life;
	protected boolean isDamage = false;

	private int damageTicks = 0;
	private int burnTicks = 0;
	private int slowTicks = 0;
	private int pushTicks = 0;
	private double pushX, pushY;

	public Ghost(int x, int y, int height, int width, BufferedImage sprite, int life) {
		super(x, y, height, width, sprite);
		this.life = Lap.life(life);
	}

	public abstract boolean isColliding(int xnext, int ynext);

	protected boolean canMove(int xnext, int ynext) {
		return World.isfree(xnext, ynext) && !isColliding(xnext, ynext);
	}

	protected boolean canChase() {
		return pushTicks == 0 && slowTicks % 3 == 0;
	}

	protected void takeHits() {
		for(int i = 0; i < Game.shoots.size(); i++) {
			BShoot shot = Game.shoots.get(i);
			if(shot.canHit(this) && Entity.isColliding(this, shot)) {
				hurt(shot.damage);
				shot.hit(this);
				break;
			}
		}
		tickEffects();
		if(isDamage) {
			damageTicks++;
			if(damageTicks >= DAMAGE_TICKS) {
				damageTicks = 0;
				isDamage = false;
			}
		}
	}

	protected void hurt(int damage) {
		isDamage = true;
		life -= damage;
	}

	public void burn(int times) {
		burnTicks = Math.max(burnTicks, times * BURN_INTERVAL);
	}

	public void slow(int ticks) {
		slowTicks = ticks;
	}

	public void push(double dx, double dy, int distance) {
		pushX = dx * PUSH_SPEED;
		pushY = dy * PUSH_SPEED;
		pushTicks = distance / PUSH_SPEED;
	}

	private void tickEffects() {
		if(slowTicks > 0) {
			slowTicks--;
		}
		if(burnTicks > 0) {
			burnTicks--;
			if(burnTicks % BURN_INTERVAL == 0) {
				hurt(1);
			}
		}
		if(pushTicks > 0) {
			pushTicks--;
			if(canMove((int) (x + pushX), this.getY())) {
				x += pushX;
			}
			if(canMove(this.getX(), (int) (y + pushY))) {
				y += pushY;
			}
		}
	}

	protected void renderEffects(Graphics g) {
		int left = this.getX() - Camera.x;
		int top = this.getY() - Camera.y;
		if(burnTicks > 0) {
			for(int i = 0; i < 3; i++) {
				int flameX = left + width * (i + 1) / 4 - 1;
				int size = 3 + (burnTicks / 4 + i) % 3;
				int flameY = top + height * 3 / 4 - i % 2 * 4;
				g.setColor(FLAME);
				g.fillRect(flameX, flameY - size, 3, size);
				g.fillRect(flameX + 1, flameY - size - 1, 1, 1);
				g.setColor(FLAME_CORE);
				g.fillRect(flameX + 1, flameY - size + 2, 1, size - 2);
			}
		}
		if(slowTicks > 0) {
			int size = 2 + width / 48;
			for(int i = 0; i < 4; i++) {
				int dropX = left + width * (2 * i + 1) / 8 - size / 2;
				int drop = size * 2 + (i * 2 + slowTicks / 15) % 4;
				g.setColor(SLIME);
				g.fillRect(dropX - 1, top + height * 4 / 5 - 1, size + 2, drop + 2);
				g.setColor(SLIME_LIGHT);
				g.fillRect(dropX, top + height * 4 / 5, size, drop);
			}
		}
	}
}
