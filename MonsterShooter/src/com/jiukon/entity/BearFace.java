package com.jiukon.entity;

import java.awt.image.BufferedImage;

import com.jiukon.main.Game;

public class BearFace {

	public static final int CLOSED = -10;
	public static final int OPEN = 4;

	private static final int SIZE = Enemy3.SIZE;
	private static final int JAW_LEFT = 15;
	private static final int JAW_RIGHT = 33;
	private static final int JAW_TOP = 30;
	private static final int LOWER_TEETH = 38;
	private static final int GUM = 22;
	private static final int TOOTH_X = 20;
	private static final int TOOTH_Y = 24;

	private final BufferedImage[] normal = frames(240);
	private final BufferedImage[] hurt = frames(336);
	private final BufferedImage[] teeth = teeth(normal);

	private static BufferedImage[] frames(int sheetY) {
		BufferedImage face = Game.spritesheet.getSprite(0, sheetY, SIZE, SIZE);
		BufferedImage[] frames = new BufferedImage[OPEN - CLOSED + 1];
		for(int i = 0; i < frames.length; i++) {
			frames[i] = moveJaw(face, CLOSED + i);
		}
		return frames;
	}

	private static BufferedImage moveJaw(BufferedImage face, int drop) {
		BufferedImage frame = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
		int tooth = face.getRGB(TOOTH_X, TOOTH_Y);
		int top = Math.min(JAW_TOP, LOWER_TEETH + drop);
		for(int x = 0; x < SIZE; x++) {
			for(int y = 0; y < SIZE; y++) {
				int from = y;
				if(x >= JAW_LEFT && x < JAW_RIGHT && y >= top) {
					boolean fang = y == JAW_TOP && top == JAW_TOP && face.getRGB(x, y) == tooth;
					if(!fang && (drop < 0 || y > JAW_TOP)) {
						from = drop > 0 ? Math.max(JAW_TOP + 1, y - drop) : y - drop;
					}
				}
				frame.setRGB(x, y, from < SIZE ? face.getRGB(x, from) : 0);
			}
		}
		return frame;
	}

	private static BufferedImage[] teeth(BufferedImage[] faces) {
		BufferedImage[] teeth = new BufferedImage[faces.length];
		for(int i = 0; i < teeth.length; i++) {
			teeth[i] = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
			int tooth = faces[i].getRGB(TOOTH_X, TOOTH_Y);
			int chin = LOWER_TEETH + CLOSED + i;
			for(int x = JAW_LEFT; x < JAW_RIGHT; x++) {
				for(int y = GUM; y < SIZE; y++) {
					if(y >= chin || faces[i].getRGB(x, y) == tooth) {
						teeth[i].setRGB(x, y, faces[i].getRGB(x, y));
					}
				}
			}
		}
		return teeth;
	}

	private static int index(double jaw) {
		return Math.max(0, Math.min(OPEN - CLOSED, (int) Math.round(jaw) - CLOSED));
	}

	public BufferedImage at(double jaw, boolean isHurt) {
		return (isHurt ? hurt : normal)[index(jaw)];
	}

	public BufferedImage teethAt(double jaw) {
		return teeth[index(jaw)];
	}
}
