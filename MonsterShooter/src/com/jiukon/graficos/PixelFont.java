package com.jiukon.graficos;

import java.awt.Color;
import java.awt.Graphics;

public class PixelFont {

	private static final String CHARS = "0123456789/x";
	private static final String[][] GLYPHS = {
		{".##.", "#..#", "#..#", "#..#", "#..#", ".##."},
		{".#.", "##.", ".#.", ".#.", ".#.", "###"},
		{"###.", "...#", "..#.", ".#..", "#...", "####"},
		{"###.", "...#", ".##.", "...#", "...#", "###."},
		{"#..#", "#..#", "####", "...#", "...#", "...#"},
		{"####", "#...", "###.", "...#", "...#", "###."},
		{".##.", "#...", "###.", "#..#", "#..#", ".##."},
		{"####", "...#", "..#.", "..#.", ".#..", ".#.."},
		{".##.", "#..#", ".##.", "#..#", "#..#", ".##."},
		{".##.", "#..#", "#..#", ".###", "...#", ".##."},
		{"..#", "..#", ".#.", ".#.", "#..", "#.."},
		{"...", "...", "#.#", ".#.", "#.#", "..."}
	};

	public static int width(String text) {
		int total = -1;
		for(int i = 0; i < text.length(); i++) {
			total += glyph(text.charAt(i))[0].length() + 1;
		}
		return total;
	}

	public static void draw(Graphics g, String text, int x, int y, Color color) {
		g.setColor(color);
		for(int i = 0; i < text.length(); i++) {
			String[] glyph = glyph(text.charAt(i));
			for(int yy = 0; yy < glyph.length; yy++) {
				for(int xx = 0; xx < glyph[yy].length(); xx++) {
					if(glyph[yy].charAt(xx) == '#') {
						g.fillRect(x + xx, y + yy, 1, 1);
					}
				}
			}
			x += glyph[0].length() + 1;
		}
	}

	public static void drawRight(Graphics g, String text, int right, int y, Color color) {
		draw(g, text, right - width(text), y, color);
	}

	private static String[] glyph(char c) {
		return GLYPHS[CHARS.indexOf(c)];
	}
}
