package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.List;

import com.jiukon.main.Game;
import com.jiukon.main.Sfx;
import com.jiukon.main.Sound;
import com.jiukon.world.Camera;

public class Enemy6 extends Ghost {

	private static final int SIGHT = 90;
	private static final int NEAR = 44;
	private static final int FAR = 72;
	private static final int CAST_TICKS = 28;
	private static final int WAIT_TICKS = 200;
	private static final Color OUTLINE = new Color(65, 45, 27);
	private static final Color GEM = new Color(60, 190, 175);

	private int cast = 0;
	private int wait = 60 + Game.rand.nextInt(WAIT_TICKS);

	public Enemy6(int x, int y, int height, int width, BufferedImage sprite) {
		super(x, y, height, width, 18, 2, 2, 0, 464, 16, 464, 32, 464);
		pitch = 1.15;
	}

	@Override
	protected List<Enemy6> peers() {
		return Game.enemies6;
	}

	@Override
	protected void act() {
		if(wait > 0) {
			wait--;
		}
		if(cast > 0) {
			cast--;
			if(cast == 0) {
				Game.enemyShots.add(new EnemyShot(centerX(), centerY(), playerAngle()));
				Sound.play(Sfx.GEM_SHOT);
				wait = WAIT_TICKS;
			}
			return;
		}
		if(!seesPlayer(SIGHT)) {
			chase(0.5, 72);
			return;
		}
		if(wait == 0 && isMyTurn()) {
			cast = CAST_TICKS;
			Sound.play(Sfx.CAST_WARNING);
			return;
		}
		double distance = playerDistance();
		if(distance < NEAR) {
			stepAngle(playerAngle() + Math.PI, 0.3);
		}else if(distance > FAR) {
			chase(0.5, 72);
		}
	}

	private boolean isMyTurn() {
		for(Enemy6 other : peers()) {
			if(other.cast > 0) {
				return false;
			}
		}
		return Game.enemyShots.isEmpty();
	}

	@Override
	protected void interrupt() {
		if(cast > 0) {
			cast = 0;
			Sound.stop(Sfx.CAST_WARNING);
			wait = WAIT_TICKS;
		}
	}

	@Override
	public void render(Graphics g) {
		super.render(g);
		if(cast > 0) {
			int size = 4 + (CAST_TICKS - cast) / 5;
			int cx = this.getX() + 8 - Camera.x;
			int cy = this.getY() + 1 - Camera.y;
			BShoot.ball(g, cx, cy, size + 2, OUTLINE);
			BShoot.ball(g, cx, cy, size, GEM);
			BShoot.ball(g, cx, cy, size - 3, Color.WHITE);
		}
	}
}
