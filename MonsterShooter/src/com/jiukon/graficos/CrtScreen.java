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
	private static final int BANDS = 16;

	private final int width;
	private final int height;
	private final int scale;
	private final int lowWidth;
	private final int lowHeight;

	private final int[] source;
	private final int[] weights;
	private final int[] firstRow;
	private final int[] lastRow;
	private final int[] scanline = new int[PHASES * 256];
	private final int dim = (int) (256 * (1 - MASK));

	private final int[] low;
	private final int[] lowBlur;
	private final int[] lit;
	private final int[] lastFrame;
	private final int[] lastLow;
	private final boolean[] litChanged;
	private final boolean[] rowChanged;
	private boolean started = false;
	private final int[] pixels;
	private final BufferedImage output;
	private final int[] glowLeft;
	private final int[] glowRight;
	private final int[] glowPart;
	private final int[] maskRed;
	private final int[] maskGreen;
	private final int[] maskBlue;
	private final Band[] bands = new Band[BANDS];

	private class Band {

		private final int first;
		private final int last;
		private final int[] glow = new int[lowWidth];
		private final int[] a = new int[width];
		private final int[] b = new int[width];
		private final int[] c = new int[width];
		private final int[] d = new int[width];
		private final int[] partX = new int[width];
		private final int[] partY = new int[width];

		Band(int index) {
			first = height * index / BANDS;
			last = height * (index + 1) / BANDS;
		}
	}

	public CrtScreen(int lowWidth, int lowHeight, int scale) {
		this.lowWidth = lowWidth;
		this.lowHeight = lowHeight;
		this.scale = scale;
		width = lowWidth * scale;
		height = lowHeight * scale;

		source = new int[width * height];
		weights = new int[width * height];
		firstRow = new int[height];
		lastRow = new int[height];
		low = new int[lowWidth * lowHeight];
		lowBlur = new int[lowWidth * lowHeight];
		lit = new int[width * height];
		lastFrame = new int[width * height];
		lastLow = new int[lowWidth * lowHeight];
		litChanged = new boolean[height];
		rowChanged = new boolean[height];
		output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		pixels = ((DataBufferInt) output.getRaster().getDataBuffer()).getData();

		buildScanlines();
		buildCurve();

		glowLeft = new int[width];
		glowRight = new int[width];
		glowPart = new int[width];
		buildGlow();
		maskRed = buildMask(0);
		maskGreen = buildMask(1);
		maskBlue = buildMask(2);
		for(int i = 0; i < BANDS; i++) {
			bands[i] = new Band(i);
		}
	}

	public BufferedImage apply(BufferedImage image) {
		int[] frame = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
		for(int y = 0; y < lowHeight; y++) {
			for(int x = 0; x < lowWidth; x++) {
				low[y * lowWidth + x] = frame[(y * scale + 1) * width + x * scale + 1] & 0xffffff;
			}
		}
		for(int y = 0; y < lowHeight; y++) {
			blurAcross(y * lowWidth);
		}
		for(int y = 0; y < lowHeight; y++) {
			blurDown(y);
		}
		IntStream.range(0, BANDS).parallel().forEach(i -> {
			for(int y = bands[i].first; y < bands[i].last; y++) {
				updateLit(frame, y, bands[i]);
			}
		});
		started = true;
		System.arraycopy(low, 0, lastLow, 0, low.length);
		for(int y = 0; y < height; y++) {
			rowChanged[y] = hasChange(firstRow[y], lastRow[y]);
		}
		IntStream.range(0, BANDS).parallel().forEach(i -> {
			for(int y = bands[i].first; y < bands[i].last; y++) {
				screenRow(y, bands[i]);
			}
		});
		return output;
	}

	private void updateLit(int[] frame, int y, Band band) {
		int row = y * width;
		litChanged[y] = !started || differs(frame, lastFrame, row, width) || differs(low, lastLow, lowRowAt(y) * lowWidth, lowWidth * 2);
		if(litChanged[y]) {
			System.arraycopy(frame, row, lastFrame, row, width);
			glowRow(frame, y, band);
		}
	}

	private boolean hasChange(int first, int last) {
		for(int y = first; y <= last; y++) {
			if(litChanged[y]) {
				return true;
			}
		}
		return false;
	}

	private static boolean differs(int[] now, int[] before, int from, int length) {
		for(int i = from; i < from + length; i++) {
			if(now[i] != before[i]) {
				return true;
			}
		}
		return false;
	}

	private int lowRowAt(int y) {
		return (int) clamp((y - scale / 2) / scale, 0, lowHeight - 2);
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
				scanline[p * 256 + light] = (int) (256 * gain * (1 - depth * distance * distance * 4));
			}
		}
	}

	private void buildCurve() {
		for(int y = 0; y < height; y++) {
			firstRow[y] = height;
			for(int x = 0; x < width; x++) {
				int i = y * width + x;
				double px = curveX(x, y);
				double py = curveY(x, y);
				double u = (px + 0.5) / width * 2 - 1;
				double v = (py + 0.5) / height * 2 - 1;

				double cornerX = Math.max(0, Math.abs(px + 0.5 - width / 2.0) - (width / 2.0 - CORNER));
				double cornerY = Math.max(0, Math.abs(py + 0.5 - height / 2.0) - (height / 2.0 - CORNER));
				double edge = clamp(CORNER - Math.hypot(cornerX, cornerY), 0, 1);
				int shade = (int) (256 * edge * (1 - VIGNETTE * Math.pow((u * u + v * v) / 2, 1.6)));

				px = clamp(px, 0, width - 1.001);
				py = clamp(py, 0, height - 1.001);
				source[i] = (int) py * width + (int) px;
				int fractionX = (int) ((px - (int) px) * 256);
				int fractionY = (int) ((py - (int) py) * 256);
				double line = (py + 0.5) / scale;
				int phase = (int) ((line - Math.floor(line)) * PHASES);
				weights[i] = fractionX | fractionY << 8 | phase << 16 | shade << 20;
				firstRow[y] = Math.min(firstRow[y], (int) py);
				lastRow[y] = Math.max(lastRow[y], (int) py + 1);
			}
		}
	}

	private void buildGlow() {
		int half = scale / 2;
		int step = 256 / scale;
		for(int x = 0; x < width; x++) {
			int lowX = Math.max(0, x - half) / scale;
			glowLeft[x] = lowX;
			glowRight[x] = x < half ? 0 : Math.min(lowX + 1, lowWidth - 1);
			glowPart[x] = x < half ? 0 : (x - half) % scale * step + step / 2;
		}
	}

	private int[] buildMask(int stripe) {
		int[] mask = new int[width];
		for(int x = 0; x < width; x++) {
			mask[x] = x % 3 == stripe ? 256 : dim;
		}
		return mask;
	}

	private void glowRow(int[] frame, int y, Band band) {
		int step = 256 / scale;
		int lowY = lowRowAt(y);
		int fy = (int) clamp((y - scale / 2 - lowY * scale) * step + step / 2, 0, 256);
		int[] glow = band.glow;
		mixRow(low, lowY * lowWidth, low, (lowY + 1) * lowWidth, fy, glow, 0, lowWidth);
		int[] left = band.a;
		int[] right = band.b;
		for(int x = 0; x < width; x++) {
			left[x] = glow[glowLeft[x]];
			right[x] = glow[glowRight[x]];
		}
		mixRow(left, right, glowPart, left, width);
		mixRow(frame, y * width, left, 0, (int) (GLOW * 256), lit, y * width, width);
	}

	private void screenRow(int y, Band band) {
		if(!rowChanged[y]) {
			return;
		}
		int[] a = band.a;
		int[] b = band.b;
		int[] c = band.c;
		int[] d = band.d;
		int[] partX = band.partX;
		int[] partY = band.partY;
		int row = y * width;
		for(int x = 0; x < width; x++) {
			int s = source[row + x];
			int weight = weights[row + x];
			a[x] = lit[s];
			b[x] = lit[s + 1];
			c[x] = lit[s + width];
			d[x] = lit[s + width + 1];
			partX[x] = weight & 255;
			partY[x] = weight >> 8 & 255;
		}
		mixRow(a, b, partX, a, width);
		mixRow(c, d, partX, c, width);
		mixRow(a, c, partY, a, width);
		int[] light = b;
		for(int x = 0; x < width; x++) {
			int color = a[x];
			int weight = weights[row + x];
			int bright = (color >> 16 & 255) * 2 + (color >> 8 & 255) * 5 + (color & 255) >> 3;
			light[x] = scanline[(weight >> 16 & 15) << 8 | bright] * (weight >>> 20) >> 8;
		}
		for(int x = 0; x < width; x++) {
			int color = a[x];
			int r = Math.min(255, (color >> 16 & 255) * (light[x] * maskRed[x]) >> 16);
			int g = Math.min(255, (color >> 8 & 255) * (light[x] * maskGreen[x]) >> 16);
			int blue = Math.min(255, (color & 255) * (light[x] * maskBlue[x]) >> 16);
			pixels[row + x] = r << 16 | g << 8 | blue;
		}
	}

	private static void mixRow(int[] a, int fromA, int[] b, int fromB, int amount, int[] to, int start, int length) {
		for(int i = 0; i < length; i++) {
			to[start + i] = mix(a[fromA + i], b[fromB + i], amount);
		}
	}

	private static void mixRow(int[] a, int[] b, int[] amount, int[] to, int length) {
		for(int i = 0; i < length; i++) {
			to[i] = mix(a[i], b[i], amount[i]);
		}
	}

	private void blurAcross(int row) {
		int last = lowWidth - 1;
		for(int x = 2; x < last - 1; x++) {
			int i = row + x;
			lowBlur[i] = blend(low[i - 2], low[i - 1], low[i], low[i + 1], low[i + 2]);
		}
		for(int x : new int[] {0, 1, last - 1, last}) {
			lowBlur[row + x] = blend(low[row + Math.max(0, x - 2)], low[row + Math.max(0, x - 1)], low[row + x],
					low[row + Math.min(last, x + 1)], low[row + Math.min(last, x + 2)]);
		}
	}

	private void blurDown(int y) {
		int row = y * lowWidth;
		int above2 = Math.max(0, y - 2) * lowWidth;
		int above = Math.max(0, y - 1) * lowWidth;
		int below = Math.min(lowHeight - 1, y + 1) * lowWidth;
		int below2 = Math.min(lowHeight - 1, y + 2) * lowWidth;
		for(int x = 0; x < lowWidth; x++) {
			low[row + x] = blend(lowBlur[above2 + x], lowBlur[above + x], lowBlur[row + x], lowBlur[below + x], lowBlur[below2 + x]);
		}
	}

	private static int blend(int a, int b, int c, int d, int e) {
		int redBlue = (a & 0xff00ff) + (e & 0xff00ff) + ((b & 0xff00ff) + (d & 0xff00ff)) * 4 + (c & 0xff00ff) * 6;
		int green = (a >> 8 & 0xff) + (e >> 8 & 0xff) + ((b >> 8 & 0xff) + (d >> 8 & 0xff)) * 4 + (c >> 8 & 0xff) * 6;
		return redBlue >>> 4 & 0xff00ff | green >>> 4 << 8;
	}

	private static int mix(int a, int b, int amount) {
		int redBlue = a & 0xff00ff;
		int green = a & 0xff00;
		redBlue = (redBlue << 8) + ((b & 0xff00ff) - redBlue) * amount >>> 8 & 0xff00ff;
		green = (green << 8) + ((b & 0xff00) - green) * amount >>> 8 & 0xff00;
		return redBlue | green;
	}

	private static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}
}
