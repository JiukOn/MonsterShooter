package com.jiukon.entity;

import java.awt.image.BufferedImage;
import java.util.List;

import com.jiukon.main.Game;
import com.jiukon.main.Sound;

public class Enemy1 extends Ghost {

	public Enemy1(int x, int y, int height, int width, BufferedImage sprite) {
		super(x, y, height, width, 2, 3, 1, 32, 32, 48, 32, 32, 64);
	}

	@Override
	protected List<Enemy1> peers() {
		return Game.enemies;
	}

	@Override
	protected void act() {
		chase(0.4, 80);
	}

	@Override
	protected void hurt(int damage) {
		Sound.EnemyHurtSound.play();
		super.hurt(damage);
	}
}
