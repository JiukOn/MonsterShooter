package com.jiukon.world;

public class Camera {
	
	public static int x = 0;
	public static int y = 0;
	
	public static final int HUD_TOP = 16;
	public static final int HUD_BOTTOM = 32;
	public static final int HUD_SHIFT = 12;
	
	public static int clamp(int Atual, int Min, int Max) {
		if(Atual < Min) {
			Atual = Min;
		}
		if(Atual > Max) {
			Atual = Max;
			}
		return Atual;
	}

	
}
