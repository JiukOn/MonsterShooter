package com.jiukon.main;

import java.util.ArrayList;
import java.util.List;

class Mixer {

	static final int RATE = 44100;

	private static final int MAX_VOICES = 12;
	private static final int MAX_REPEATS = 2;
	private static final double MUSIC_VOLUME = 0.6;
	private static final double QUIET_EFFECTS = 0.65;
	private static final double FADE_STEP = 1.0 / (RATE * 0.006);
	private static final double MUSIC_STEP = 1.0 / (RATE * 0.08);
	private static final double SOFT_LIMIT = 0.75;

	private static class Voice {

		final Sfx sfx;
		final short[] samples;
		final double speed;
		double position = 0;
		double fade = 1;
		boolean stopping = false;

		Voice(Sfx sfx, short[] samples, double speed) {
			this.sfx = sfx;
			this.samples = samples;
			this.speed = speed;
		}

		double next() {
			int index = (int) position;
			if(index + 1 >= samples.length || fade <= 0) {
				fade = 0;
				return 0;
			}
			double part = position - index;
			double sample = samples[index] * (1 - part) + samples[index + 1] * part;
			position += speed;
			if(stopping) {
				fade -= FADE_STEP;
			}
			return sample / Short.MAX_VALUE * Math.max(0, fade);
		}
	}

	private final short[][] effects;
	private final short[] music;
	private final long[] lastPlay;
	private final List<Voice> voices = new ArrayList<Voice>();
	private boolean musicOn = false;
	private int musicPosition = 0;
	private double musicFade = 1;
	private double quiet = 1;
	private double musicVolume = 1;
	private double effectsVolume = 1;
	private long clock = 0;

	Mixer(short[][] effects, short[] music) {
		this.effects = effects;
		this.music = music;
		lastPlay = new long[effects.length];
		for(int i = 0; i < lastPlay.length; i++) {
			lastPlay[i] = -RATE;
		}
	}

	synchronized void setVolumes(double musicVolume, double effectsVolume) {
		this.musicVolume = musicVolume;
		this.effectsVolume = effectsVolume;
	}

	synchronized void startMusic() {
		musicOn = true;
	}

	synchronized void play(Sfx sfx, double speed) {
		int id = sfx.ordinal();
		if(effects[id].length == 0 || clock - lastPlay[id] < sfx.gapMillis * RATE / 1000) {
			return;
		}
		lastPlay[id] = clock;
		stopOldest(sfx);
		if(voices.size() >= MAX_VOICES && !dropVoice()) {
			return;
		}
		voices.add(new Voice(sfx, effects[id], speed));
	}

	synchronized void stop(Sfx sfx) {
		for(Voice voice : voices) {
			if(voice.sfx == sfx) {
				voice.stopping = true;
			}
		}
	}

	private void stopOldest(Sfx sfx) {
		int repeats = 1;
		for(int i = voices.size() - 1; i >= 0; i--) {
			Voice voice = voices.get(i);
			if(voice.sfx == sfx && !voice.stopping && ++repeats > (sfx.isImportant() ? 1 : MAX_REPEATS)) {
				voice.stopping = true;
			}
		}
	}

	private boolean dropVoice() {
		for(int i = 0; i < voices.size(); i++) {
			if(!voices.get(i).sfx.isImportant()) {
				voices.remove(i);
				return true;
			}
		}
		return false;
	}

	synchronized void mix(byte[] buffer) {
		double musicGoal = 1;
		boolean important = false;
		for(Voice voice : voices) {
			if(!voice.stopping) {
				musicGoal = Math.min(musicGoal, voice.sfx.musicVolume);
				important = important || voice.sfx.isImportant();
			}
		}
		double quietGoal = important ? QUIET_EFFECTS : 1;
		for(int i = 0; i < buffer.length; i += 4) {
			musicFade = approach(musicFade, musicGoal);
			quiet = approach(quiet, quietGoal);
			double left = 0;
			for(int v = 0; v < voices.size(); v++) {
				Voice voice = voices.get(v);
				left += voice.next() * voice.sfx.volume * (voice.sfx.isImportant() ? 1 : quiet);
			}
			left *= effectsVolume;
			double right = left;
			if(musicOn && music.length > 1) {
				double volume = MUSIC_VOLUME * musicVolume * musicFade / Short.MAX_VALUE;
				left += music[musicPosition] * volume;
				right += music[musicPosition + 1] * volume;
				musicPosition = (musicPosition + 2) % music.length;
			}
			write(buffer, i, left);
			write(buffer, i + 2, right);
		}
		voices.removeIf(voice -> voice.fade <= 0);
		clock += buffer.length / 4;
	}

	private static double approach(double value, double goal) {
		return value < goal ? Math.min(goal, value + MUSIC_STEP) : Math.max(goal, value - MUSIC_STEP);
	}

	private static void write(byte[] buffer, int at, double value) {
		double size = Math.abs(value);
		if(size > SOFT_LIMIT) {
			size = SOFT_LIMIT + (1 - SOFT_LIMIT) * Math.tanh((size - SOFT_LIMIT) / (1 - SOFT_LIMIT));
		}
		int sample = (int) (Math.signum(value) * size * Short.MAX_VALUE);
		buffer[at] = (byte) sample;
		buffer[at + 1] = (byte) (sample >> 8);
	}
}
