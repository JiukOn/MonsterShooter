package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jiukon.main.Game;
import com.jiukon.world.Camera;
import com.jiukon.world.Theme;
import com.jiukon.world.World;

public class BShoot extends Entity{

	private double dx, dy;
	private double speed = 4;
	
	public final int damage;
	
	private int Life = 40, curlLife = 0;
	
	public BShoot(int x, int y, int height, int width, BufferedImage sprite,double dx,double dy,int damage) {
		super(x, y, height, width, sprite);
		
		this.dx = dx;
		this.dy = dy;
		this.damage = damage;
		
	}

	public void tick() {
		x+=dx*speed;
		y+=dy*speed;
		curlLife++;
		if(curlLife == Life || World.hitsWall(this.getX(), this.getY(), width, height)) {
			
			Game.shoots.remove(this);
			
			return;
		}
		
	}
	public void render(Graphics g) {
		int sx = this.getX() - Camera.x;
		int sy = this.getY() - Camera.y;
		Color outline = Theme.of(Game.CUR_LEVEL).shotOutline();
		if(outline != null) {
			g.setColor(outline);
			g.fillRect(sx - 1, sy, width + 2, height);
			g.fillRect(sx, sy - 1, width, height + 2);
			g.setColor(Color.WHITE);
			g.fillRect(sx, sy, width, height);
			return;
		}
		g.setColor(Color.WHITE);
		g.fillOval(sx, sy, width, height);
	}
	
}
