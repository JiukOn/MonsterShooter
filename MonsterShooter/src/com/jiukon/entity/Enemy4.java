package com.jiukon.entity;

import java.awt.image.BufferedImage;
import java.util.List;

import com.jiukon.main.Game;

public class Enemy4 extends Ghost {

	private static final int SIGHT = 120;
	private static final double SPEED = 0.6;
	private static final double SWING = 1.1;
	private static final int HOP = 28;

	private double phase = Game.rand.nextDouble() * Math.PI * 2;

	public Enemy4(int x, int y, int height, int width, BufferedImage sprite) {
		super(x, y, height, width, 1, 2, 1, 48, 160, 0, 176, 16, 176);
	}

	@Override
	protected List<Enemy4> peers() {
		return Game.enemies4;
	}

	@Override
	protected void act() {
		if(seesPlayer(SIGHT)) {
			phase += 0.1;
			stepAngle(playerAngle() + Math.sin(phase) * SWING, SPEED);
		}else {
			chase(SPEED, 75);
		}
	}

	@Override
	protected int recoilDistance() {
		return HOP;
	}
}
