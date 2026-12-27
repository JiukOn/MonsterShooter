package com.jiukon.main;

public class Lap {
	
	private static final int GROWTH_PERCENT = 10;
	private static final int REST_PERCENT = 5;
	private static final double ENEMY_PACE = 1.1;
	
	public static int bossGoal() {
		return Game.BOSS_MIN_POINTS * (Game.bossWins + 1);
	}
	
	public static double speed(double base) {
		return base * ENEMY_PACE * growth(GROWTH_PERCENT);
	}
	
	public static int rest(int ticks) {
		return (int) (ticks / growth(REST_PERCENT));
	}
	
	public static double damage(double base) {
		return base * growth(GROWTH_PERCENT);
	}
	
	private static double growth(int percent) {
		return (100 + percent * Game.bossWins) / 100.0;
	}
}
