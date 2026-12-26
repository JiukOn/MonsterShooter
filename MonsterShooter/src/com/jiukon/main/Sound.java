package com.jiukon.main;

import java.io.BufferedInputStream;
import java.io.InputStream;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public class Sound {

	public static final int MAX_VOLUME = 5;

	private static final int BLOCK_BYTES = 512 * 4;
	private static final int LINE_BYTES = BLOCK_BYTES * 6;
	private static final double SHOT_VARIATION = 0.08;

	private static final Mixer MIXER = createMixer();
	private static boolean ready = openLine();
	private static int musicVolume = MAX_VOLUME;
	private static int effectsVolume = MAX_VOLUME;

	public static void play(Sfx sfx) {
		play(sfx, 1);
	}

	public static void playVaried(Sfx sfx) {
		playVaried(sfx, 1);
	}

	public static void playVaried(Sfx sfx, double speed) {
		play(sfx, speed * (1 + (Math.random() - 0.5) * SHOT_VARIATION));
	}

	private static void play(Sfx sfx, double speed) {
		if(ready) {
			MIXER.play(sfx, speed);
		}
	}

	public static void stop(Sfx sfx) {
		MIXER.stop(sfx);
	}

	public static void startMusic() {
		MIXER.startMusic();
	}

	public static int getMusicVolume() {
		return musicVolume;
	}

	public static int getEffectsVolume() {
		return effectsVolume;
	}

	public static void setVolumes(int music, int effects) {
		musicVolume = Math.max(0, Math.min(MAX_VOLUME, music));
		effectsVolume = Math.max(0, Math.min(MAX_VOLUME, effects));
		MIXER.setVolumes(strength(musicVolume), strength(effectsVolume));
	}

	private static double strength(int volume) {
		return Math.pow((double) volume / MAX_VOLUME, 1.5);
	}

	private static Mixer createMixer() {
		Sfx[] list = Sfx.values();
		short[][] effects = new short[list.length][];
		for(Sfx sfx : list) {
			effects[sfx.ordinal()] = load(sfx.file);
		}
		return new Mixer(effects, load("/backgroundMusic.wav"));
	}

	private static short[] load(String name) {
		try(InputStream file = Sound.class.getResourceAsStream(name);
				AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(file))) {
			byte[] data = audio.readAllBytes();
			short[] samples = new short[data.length / 2];
			for(int i = 0; i < samples.length; i++) {
				samples[i] = (short) (data[i * 2] & 0xFF | data[i * 2 + 1] << 8);
			}
			return samples;
		}catch(Exception e) {
			e.printStackTrace();
			return new short[0];
		}
	}

	private static boolean openLine() {
		try {
			AudioFormat format = new AudioFormat(Mixer.RATE, 16, 2, true, false);
			SourceDataLine line = AudioSystem.getSourceDataLine(format);
			line.open(format, LINE_BYTES);
			line.start();
			Thread thread = new Thread(() -> feed(line), "Sound");
			thread.setDaemon(true);
			thread.setPriority(Thread.MAX_PRIORITY);
			thread.start();
			return true;
		}catch(Exception e) {
			System.err.println("Sound is off: " + e.getMessage());
			return false;
		}
	}

	private static void feed(SourceDataLine line) {
		byte[] block = new byte[BLOCK_BYTES];
		while(line.isOpen()) {
			MIXER.mix(block);
			line.write(block, 0, block.length);
		}
	}
}
