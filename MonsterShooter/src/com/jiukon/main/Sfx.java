package com.jiukon.main;

public enum Sfx {

	SHOT_PURPLE("ShotPurple", 0.5, 60),
	SHOT_PINK("ShotPink", 0.6, 60),
	SHOT_TRUMPET("ShotTrumpet", 0.7, 60),
	SHOT_BLUE("ShotBlue", 0.6, 60),
	SHOT_FISH("ShotFish", 0.7, 60),
	SHOT_CANDLE("ShotCandle", 0.7, 60),
	SHOT_GREEN("ShotGreen", 0.8, 60),
	BOUNCE("Bounce", 0.3, 80),
	RELOAD_START("ReloadStart", 0.6, 100),
	RELOAD_DONE("ReloadDone", 0.7, 100),
	EMPTY_CLIP("EmptyClip", 0.7, 350),
	SWITCH_WEAPON("SwitchWeapon", 0.5, 40),

	TAKE_AMMO("TakeAmmo", 0.8, 60),
	TAKE_LIFE("TakeLife", 0.9, 60),
	NEW_WEAPON("NewWeapon", 1.1, 100),
	WEAPON_LEVEL("WeaponLevel", 1.1, 100),

	PLAYER_HURT("hurt", 2.0, 100),
	GHOST_HURT("EnemyHurt", 1.5, 70),
	GHOST_DEATH("GhostDeath", 0.7, 70),
	GHOST_GIGGLE("GhostGiggle", 0.7, 900),
	DASH_WARNING("DashWarning"),
	DASH("Dash", 0.8, 100),
	CAST_WARNING("CastWarning"),
	GEM_SHOT("GemShot", 0.8, 100),
	SHOCK_WARNING("ShockWarning"),
	SHOCK("Shock", 1, 100),
	FLAME("Flame", 0.4, 450),

	BEAR_HURT("BossHurt", 0.8, 180),
	BITE_WARNING("BiteWarning"),
	BITE("Bite", 1.1, 100),
	BEAM_AIM("BeamAim"),
	BEAM_LOCK("BeamLock"),
	BEAM("Beam", 1.2, 100),
	SINK("Sink"),
	DIG("Dig", 0.9, 250),
	RISE_WARNING("RiseWarning"),
	RISE("Rise", 1.2, 100),
	FURY("Fury"),
	BEAR_DEATH("BossDeath", 1.2, 100),

	MENU_MOVE("MenuMove", 0.5, 30),
	MENU_SELECT("MenuSelect", 0.7, 30),
	MENU_BACK("MenuBack", 0.7, 30),
	PAUSE("Pause", 0.8, 30),
	SAVE("Save", 0.9, 100),
	ERROR("Error", 0.8, 100),
	NEXT_LEVEL("NextLevel", 1, 100),
	TRY_AGAIN("TryAgain", 1.1, 100),
	GAME_OVER("GameOver", 1.2, 100, 0.15),
	VICTORY("Victory", 1.2, 100, 0.15),
	CREDITS("Credits", 1.2, 100, 0.1);

	private static final double WARNING_VOLUME = 1.3;
	private static final int WARNING_GAP = 100;
	private static final double WARNING_MUSIC = 0.5;

	public final String file;
	public final double volume;
	public final int gapMillis;
	public final double musicVolume;

	private Sfx(String file) {
		this(file, WARNING_VOLUME, WARNING_GAP, WARNING_MUSIC);
	}

	private Sfx(String file, double volume, int gapMillis) {
		this(file, volume, gapMillis, 1);
	}

	private Sfx(String file, double volume, int gapMillis, double musicVolume) {
		this.file = "/" + file + ".wav";
		this.volume = volume;
		this.gapMillis = gapMillis;
		this.musicVolume = musicVolume;
	}

	public boolean isImportant() {
		return musicVolume < 1;
	}
}
