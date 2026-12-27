package com.jiukon.main;

public class Lap {
	
	private static final int GROWTH_PERCENT = 5;
	private static final double ENEMY_PACE = 1.1;
	
	public static int bossGoal() {
		return Game.BOSS_MIN_POINTS * (Game.bossWins + 1);
	}
	
	public static int life(int base) {
		int hundredths = base * (100 + GROWTH_PERCENT * Game.bossWins);
		int life = hundredths / 100;
		return Game.rand.nextInt(100) < hundredths % 100 ? life + 1 : life;
	}
	
	public static double speed(double base) {
		return base * ENEMY_PACE * growth();
	}
	
	public static int rest(int ticks) {
		return (int) (ticks / growth());
	}
	
	public static double damage(double base) {
		return base * growth();
	}
	
	private static double growth() {
		return (100 + GROWTH_PERCENT * Game.bossWins) / 100.0;
	}
}
