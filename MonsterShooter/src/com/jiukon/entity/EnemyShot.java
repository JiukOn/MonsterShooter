package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;

import com.jiukon.main.Game;
import com.jiukon.world.Camera;
import com.jiukon.world.World;

public class EnemyShot extends Entity {

	private static final int SIZE = 6;
	private static final int DAMAGE = 2;
	private static final double SPEED = 1.1;
	private static final int RANGE = 150;
	private static final Color OUTLINE = new Color(65, 45, 27);
	private static final Color GEM = new Color(24, 150, 140);
	private static final Color CORE = new Color(190, 255, 240);

	private final double dx, dy;
	private int ticks = 0;

	public EnemyShot(double centerX, double centerY, double angle) {
		super(0, 0, SIZE, SIZE, null);
		this.x = centerX - SIZE / 2;
		this.y = centerY - SIZE / 2;
		this.dx = Math.cos(angle) * SPEED;
		this.dy = Math.sin(angle) * SPEED;
	}

	@Override
	public void tick() {
		ticks++;
		x += dx;
		y += dy;
		if(ticks * SPEED >= RANGE || World.hitsWall(this.getX(), this.getY(), SIZE, SIZE)) {
			Game.enemyShots.remove(this);
		}else if(isColliding(this, Game.player)) {
			Game.player.hurt(DAMAGE);
			Game.enemyShots.remove(this);
		}
	}

	@Override
	public void render(Graphics g) {
		int cx = this.getX() + SIZE / 2 - Camera.x;
		int cy = this.getY() + SIZE / 2 - Camera.y;
		BShoot.ball(g, (int) (cx - dx * 5), (int) (cy - dy * 5), 6, OUTLINE);
		BShoot.ball(g, (int) (cx - dx * 5), (int) (cy - dy * 5), 4, GEM);
		BShoot.ball(g, cx, cy, 10, OUTLINE);
		BShoot.ball(g, cx, cy, 8, GEM);
		BShoot.ball(g, cx, cy, 4, CORE);
	}
}
