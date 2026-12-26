package com.jiukon.entity;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;

import com.jiukon.main.Game;
import com.jiukon.main.Lap;
import com.jiukon.world.World;

public class Enemy3 extends Ghost {

	public static final int SIZE = 48;
	private static final int MAX_LIFE = 140;
	private static final double SPEED = 0.36;
	private static final double FURY_SPEED = 0.44;
	private static final int TILES = SIZE / World.TILES_SIZE;
	private static final int PATH_TICKS = 15;
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

	private int pathTicks = 0;
	private boolean direct = true;
	private int goalX, goalY;
	private final int fullLife;

	public Enemy3(int x, int y, int height, int width, BufferedImage sprite) {
		super(x, y, height, width, MAX_LIFE, 14, 5, 0, 240, 0, 288, 0, 336);
		this.fullLife = life;
		maskx = 4;
		masky = 8;
		maskw = 40;
		maskh = 35;
		setMask(1, 3, 46, 42);
	}

	@Override
	protected List<Enemy3> peers() {
		return Game.enemies3;
	}

	@Override
	protected void act() {
		double speed = life <= fullLife / 2 ? FURY_SPEED : SPEED;
		if(pathTicks == 0) {
			pathTicks = PATH_TICKS;
			direct = hasStraightPath();
			if(!direct) {
				findPath();
			}
		}
		pathTicks--;
		if(direct) {
			stepAngle(playerAngle(), speed);
		}else {
			walkTo(goalX, goalY, Lap.speed(speed));
		}
	}

	private void walkTo(int targetX, int targetY, double speed) {
		int cellX = (int) Math.round(x / World.TILES_SIZE) * World.TILES_SIZE;
		int cellY = (int) Math.round(y / World.TILES_SIZE) * World.TILES_SIZE;
		if(targetX != cellX && y != cellY) {
			y = approach(y, cellY, speed);
		}else if(targetX != cellX || targetY == cellY && x != cellX) {
			x = approach(x, targetX, speed);
		}else if(x != cellX) {
			x = approach(x, cellX, speed);
		}else {
			y = approach(y, targetY, speed);
		}
	}

	private static double approach(double from, double to, double speed) {
		return Math.abs(to - from) <= speed ? to : from + Math.signum(to - from) * speed;
	}

	private boolean hasStraightPath() {
		double angle = playerAngle();
		double distance = playerDistance() - SIZE / 2;
		for(double step = 0; step < distance; step += 4) {
			if(!canMove((int) (x + Math.cos(angle) * step), (int) (y + Math.sin(angle) * step))) {
				return false;
			}
		}
		return true;
	}

	private void findPath() {
		int start = (int) Math.round(x / World.TILES_SIZE) + (int) Math.round(y / World.TILES_SIZE) * World.WIDTH;
		int[] from = new int[World.WIDTH * World.HEIGHT];
		int[] queue = new int[from.length];
		Arrays.fill(from, -1);
		from[start] = start;
		queue[0] = start;
		int size = 1;
		int best = start;
		double bestDistance = Double.MAX_VALUE;
		for(int i = 0; i < size; i++) {
			int cellX = queue[i] % World.WIDTH;
			int cellY = queue[i] / World.WIDTH;
			double distance = Math.hypot(cellX * World.TILES_SIZE + SIZE / 2 - Game.player.x - 8, cellY * World.TILES_SIZE + SIZE / 2 - Game.player.y - 8);
			if(distance < bestDistance) {
				bestDistance = distance;
				best = queue[i];
			}
			for(int[] side : SIDES) {
				int nextX = cellX + side[0];
				int nextY = cellY + side[1];
				if(nextX < 0 || nextY < 0 || nextX > World.WIDTH - TILES || nextY > World.HEIGHT - TILES) {
					continue;
				}
				int next = nextX + nextY * World.WIDTH;
				if(from[next] < 0 && World.isfree(nextX * World.TILES_SIZE, nextY * World.TILES_SIZE, SIZE, SIZE)) {
					from[next] = queue[i];
					queue[size++] = next;
				}
			}
		}
		while(from[best] != start) {
			best = from[best];
		}
		goalX = best % World.WIDTH * World.TILES_SIZE;
		goalY = best / World.WIDTH * World.TILES_SIZE;
	}

	@Override
	public void push(double dx, double dy, int distance) {
	}

	@Override
	protected boolean canMove(int xnext, int ynext) {
		return World.isfree(xnext, ynext + 3, SIZE, 42) && !isColliding(xnext, ynext);
	}
}
