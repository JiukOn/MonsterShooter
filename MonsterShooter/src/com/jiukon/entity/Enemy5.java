package com.jiukon.entity;

import java.awt.image.BufferedImage;
import java.util.List;

import com.jiukon.main.Game;
import com.jiukon.main.Sfx;
import com.jiukon.main.Sound;

public class Enemy5 extends Ghost {

	private static final int LEAD = 32;
	private static final int LEAD_DISTANCE = 36;
	private static final int FIRE_GAP = 14;
	private static final int FIRE_SIGHT = 130;

	private double fireX = x, fireY = y;

	public Enemy5(int x, int y, int height, int width, BufferedImage sprite) {
		super(x, y, height, width, 24, 3, 3, 0, 400, 16, 400, 32, 400);
		pitch = 0.75;
	}

	@Override
	protected List<Enemy5> peers() {
		return Game.enemies5;
	}

	@Override
	protected void act() {
		int lead = playerDistance() > LEAD_DISTANCE ? LEAD : 0;
		chase(Game.player.getX() + Game.player.moveX() * lead, Game.player.getY() + Game.player.moveY() * lead, 0.5, 72);
		if(Math.hypot(x - fireX, y - fireY) >= FIRE_GAP) {
			if(playerDistance() < FIRE_SIGHT) {
				Game.fires.add(new Fire((int) fireX, (int) fireY));
				Sound.playVaried(Sfx.FLAME);
			}
			fireX = x;
			fireY = y;
		}
	}
}
