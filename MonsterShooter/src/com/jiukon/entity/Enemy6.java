package com.jiukon.entity;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import com.jiukon.graficos.UI;
import com.jiukon.main.Game;
import com.jiukon.main.Sound;
import com.jiukon.world.Camera;
import com.jiukon.world.World;

public class Enemy6 extends Entity {

	private double speed = 0.5;

	private int maskx = 8 , masky = 8, maskw = 10, maskh = 10;
	
	public int Enemy6Life = 3;
	
	private int frames = 0,maxFrames = 10, index = 0,maxIndex = 1;
	private BufferedImage[] Enemy6spr;
	
	private BufferedImage Enemy6Damagespr;
	private int DamageFrames = 10, DamageCurrent = 0;
	private boolean isDamage = false;
	
	public Enemy6(int x, int y, int height, int width, BufferedImage sprite) {
		super(x, y, height, width, sprite);
		 
		Enemy6spr = new BufferedImage [2];
		Enemy6spr [0] = Game.spritesheet.getSprite(0,464, 16 , 16);
		Enemy6spr [1] = Game.spritesheet.getSprite(16,464, 16 , 16);
		
		Enemy6Damagespr = Game.spritesheet.getSprite(32,464, 16 , 16);
	}
	public void tick() {

		if(isCollidingwithPlayer() == false) {
		if(Game.rand.nextInt(100) < 72) {

		if((int)x < Game.player.getX()  && World.isfree((int)(x+speed), this.getY()) && !isColliding((int)(x+speed), this.getY())) {
			x += speed;
		}else if((int)x > Game.player.getX()  && World.isfree((int)(x-speed), this.getY()) && !isColliding ((int)(x-speed), this.getY())) {
			x -= speed;
		}
		if((int)y < Game.player.getY() && World.isfree(this.getX(), (int)(y + speed)) && !isColliding (this.getX(), (int)(y + speed))) {
			y += speed;
		}else if((int)y > Game.player.getY() && World.isfree(this.getX(), (int)(y - speed)) && !isColliding(this.getX(), (int)(y - speed))) {
			y -= speed;
		 }
		}
		
			frames++;
			if(frames == maxFrames) {
				frames = 0;
				index++;
				if(index> maxIndex) 
					index = 0;	
				}
		}else {
			if(Game.rand.nextInt(100) < 18) {
				     Sound.HurtSound.play();
				Game.player.life -= 2;
			Player.isDamage = true;
			}
		}
		
		isCollidingwithBullet();
		
		if(isDamage) {
			DamageCurrent ++;
			if(DamageCurrent >= DamageFrames) {
				DamageCurrent = 0;
				isDamage = false;
			}
		}
		
		if(Enemy6Life <= 0) {
			DestroySelf();
			UI.Points += 2 * Game.player.life;
			return;
		}
		
	}

	public void DestroySelf() {

		Game.enemies6.remove(this);
		Game.entities.remove(this);
	}

	public void isCollidingwithBullet() {
		for(int i = 0; i < Game.shoots.size(); i++) {
			Entity e = Game.shoots.get(i);
			if(e instanceof BShoot) {
				if(Entity.isColliding(this , e)) {
				isDamage = true;
				Enemy6Life -= ((BShoot) e).damage;
	            Game.shoots.remove(i);
				return;
				}
			}
		}
		}

	public boolean isCollidingwithPlayer () {
		Rectangle enemy6Current = new Rectangle(this.getX() + maskx, this.getY() + masky, maskw, maskh);
		Rectangle player = new Rectangle(Game.player.getX(), Game.player.getY(),16,16);

		return enemy6Current.intersects(player);
	}

	public boolean isColliding(int xnext, int ynext) {
		Rectangle enemy6Current = new Rectangle(xnext + maskx, ynext + masky, maskw, maskh);
		for(int i = 0; i< Game.enemies6.size(); i++) {
			Enemy6 e  = Game.enemies6.get(i);
			if (e == this) 
				continue;
			Rectangle enemy6Target = new Rectangle(e.getX() + maskx,e.getY() + masky, maskw, maskh);
			if(enemy6Current.intersects(enemy6Target)) {
				return true;
			}
		}
		return false;
		
	}
		public void render(Graphics g) {
			if(!isDamage) {
			g.drawImage(Enemy6spr[index],this.getX() - Camera.x ,this.getY() - Camera.y, null);
			}else {
				g.drawImage(Enemy6Damagespr,this.getX() - Camera.x ,this.getY() - Camera.y, null);
			}
			
		}

	}
