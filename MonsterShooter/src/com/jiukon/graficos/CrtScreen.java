package com.jiukon.graficos;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.stream.IntStream;

public class CrtScreen {

	private static final double CURVE_X = 0.035;
	private static final double CURVE_Y = 0.055;
	private static final double SCANLINE = 0.62;
	private static final double MASK = 0.20;
	private static final double GLOW = 0.26;
	private static final double VIGNETTE = 0.34;
	private static final int CORNER = 34;
	private static final int PHASES = 16;

	private final int width;
	private final int height;
	private final int scale;
	private final int lowWidth;
	private final int lowHeight;

	private final int[] source;
	private final int[] fractionX;
	private final int[] fractionY;
	private final int[] shade;
	private final byte[] phase;
	private final int[][] scanline = new int[PHASES][256];
	private final int bright = 256;
	private final int dim = (int) (256 * (1 - MASK));

	private final int[] low;
	private final int[] lowBlur;
	private final int[] lit;
	private final int[] pixels;
	private final BufferedImage output;

	public CrtScreen(int lowWidth, int lowHeight, int scale) {
		this.lowWidth = lowWidth;
		this.lowHeight = lowHeight;
		this.scale = scale;
		width = lowWidth * scale;
		height = lowHeight * scale;

		source = new int[width * height];
		fractionX = new int[width * height];
		fractionY = new int[width * height];
		shade = new int[width * height];
		phase = new byte[width * height];
		low = new int[lowWidth * lowHeight];
		lowBlur = new int[lowWidth * lowHeight];
		lit = new int[width * height];
		output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		pixels = ((DataBufferInt) output.getRaster().getDataBuffer()).getData();

		buildScanlines();
		buildCurve();
	}

	public BufferedImage apply(BufferedImage image) {
		int[] frame = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
		for(int y = 0; y < lowHeight; y++) {
			for(int x = 0; x < lowWidth; x++) {
				low[y * lowWidth + x] = frame[(y * scale + 1) * width + x * scale + 1] & 0xffffff;
			}
		}
		blur(low, lowBlur, lowWidth, lowHeight, 1, lowWidth);
		blur(lowBlur, low, lowHeight, lowWidth, lowWidth, 1);
		IntStream.range(0, height).parallel().forEach(y -> glowRow(frame, y));
		IntStream.range(0, height).parallel().forEach(this::screenRow);
		return output;
	}

	public Point toGame(int x, int y) {
		Point2D.Double point = toScreen(x, y);
		return new Point((int) (point.x / scale), (int) (point.y / scale));
	}

	public Point2D.Double toScreen(int x, int y) {
		return new Point2D.Double(clamp(curveX(x, y), 0, width - 1), clamp(curveY(x, y), 0, height - 1));
	}

	private double curveX(int x, int y) {
		double u = (x + 0.5) / width * 2 - 1;
		double v = (y + 0.5) / height * 2 - 1;
		return (u * (1 + CURVE_X * v * v) + 1) / 2 * width - 0.5;
	}

	private double curveY(int x, int y) {
		double u = (x + 0.5) / width * 2 - 1;
		double v = (y + 0.5) / height * 2 - 1;
		return (v * (1 + CURVE_Y * u * u) + 1) / 2 * height - 0.5;
	}

	private void buildScanlines() {
		double maskGain = 1 / (1 - MASK * 2 / 3);
		for(int light = 0; light < 256; light++) {
			double depth = SCANLINE * (1 - 0.55 * light / 255.0);
			double full = maskGain / (1 - depth * 0.3125);
			double gain = 1 + (full - 1) * (1 - Math.pow(light / 255.0, 2));
			for(int p = 0; p < PHASES; p++) {
				double distance = Math.abs((p + 0.5) / PHASES - 0.5);
				scanline[p][light] = (int) (256 * gain * (1 - depth * distance * distance * 4));
			}
		}
	}

	private void buildCurve() {
		for(int y = 0; y < height; y++) {
			for(int x = 0; x < width; x++) {
				int i = y * width + x;
				double px = curveX(x, y);
				double py = curveY(x, y);
				double u = (px + 0.5) / width * 2 - 1;
				double v = (py + 0.5) / height * 2 - 1;

				double cornerX = Math.max(0, Math.abs(px + 0.5 - width / 2.0) - (width / 2.0 - CORNER));
				double cornerY = Math.max(0, Math.abs(py + 0.5 - height / 2.0) - (height / 2.0 - CORNER));
				double edge = clamp(CORNER - Math.hypot(cornerX, cornerY), 0, 1);
				shade[i] = (int) (256 * edge * (1 - VIGNETTE * Math.pow((u * u + v * v) / 2, 1.6)));

				px = clamp(px, 0, width - 1.001);
				py = clamp(py, 0, height - 1.001);
				source[i] = (int) py * width + (int) px;
				fractionX[i] = (int) ((px - (int) px) * 256);
				fractionY[i] = (int) ((py - (int) py) * 256);
				double line = (py + 0.5) / scale;
				phase[i] = (byte) ((line - Math.floor(line)) * PHASES);
			}
		}
	}

	private void glowRow(int[] frame, int y) {
		int glow = (int) (GLOW * 256);
		int half = scale / 2;
		int step = 256 / scale;
		int lowY = (int) clamp((y - half) / scale, 0, lowHeight - 2);
		int fy = (int) clamp((y - half - lowY * scale) * step + step / 2, 0, 256);
		int lowRow = lowY * lowWidth;
		int row = y * width;
		int left = mix(low[lowRow], low[lowRow + lowWidth], fy);
		for(int x = 0; x < half; x++) {
			lit[row + x] = mix(frame[row + x], left, glow);
		}
		for(int lowX = 0; lowX < lowWidth; lowX++) {
			int next = lowRow + Math.min(lowX + 1, lowWidth - 1);
			int right = mix(low[next], low[next + lowWidth], fy);
			for(int k = 0; k < scale; k++) {
				int x = lowX * scale + half + k;
				if(x < width) {
					lit[row + x] = mix(frame[row + x], mix(left, right, k * step + step / 2), glow);
				}
			}
			left = right;
		}
	}

	private void screenRow(int y) {
		int i = y * width;
		for(int x = 0; x < width; x++, i++) {
			if(shade[i] == 0) {
				pixels[i] = 0;
				continue;
			}
			int s = source[i];
			int top = mix(lit[s], lit[s + 1], fractionX[i]);
			int bottom = mix(lit[s + width], lit[s + width + 1], fractionX[i]);
			int color = mix(top, bottom, fractionY[i]);
			int r = color >> 16 & 255;
			int g = color >> 8 & 255;
			int b = color & 255;
			int light = scanline[phase[i]][(r * 2 + g * 5 + b) >> 3] * shade[i] >> 8;
			int stripe = x % 3;
			r = Math.min(255, r * light * (stripe == 0 ? bright : dim) >> 16);
			g = Math.min(255, g * light * (stripe == 1 ? bright : dim) >> 16);
			b = Math.min(255, b * light * (stripe == 2 ? bright : dim) >> 16);
			pixels[i] = r << 16 | g << 8 | b;
		}
	}

	private static void blur(int[] from, int[] to, int length, int lines, int step, int stride) {
		for(int line = 0; line < lines; line++) {
			int base = line * stride;
			for(int i = 0; i < length; i++) {
				int redBlue = 0;
				int green = 0;
				for(int k = -2; k <= 2; k++) {
					int color = from[base + Math.max(0, Math.min(length - 1, i + k)) * step];
					int weight = k == 0 ? 6 : Math.abs(k) == 1 ? 4 : 1;
					redBlue += (color & 0xff00ff) * weight;
					green += (color >> 8 & 0xff) * weight;
				}
				to[base + i * step] = redBlue >>> 4 & 0xff00ff | green >>> 4 << 8;
			}
		}
	}

	private static int mix(int a, int b, int amount) {
		int redBlue = ((a & 0xff00ff) * (256 - amount) + (b & 0xff00ff) * amount) >>> 8 & 0xff00ff;
		int green = ((a & 0xff00) * (256 - amount) + (b & 0xff00) * amount) >>> 8 & 0xff00;
		return redBlue | green;
	}

	private static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}
}
