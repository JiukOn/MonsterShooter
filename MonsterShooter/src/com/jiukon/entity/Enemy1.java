package com.jiukon.entity;

import java.awt.image.BufferedImage;
import java.util.List;

import com.jiukon.main.Game;

public class Enemy1 extends Ghost {

	public Enemy1(int x, int y, int height, int width, BufferedImage sprite) {
		super(x, y, height, width, 18, 2, 1, 32, 32, 48, 32, 32, 64);
	}

	@Override
	protected List<Enemy1> peers() {
		return Game.enemies;
	}

	@Override
	protected void act() {
		chase(0.4, 80);
	}
}
