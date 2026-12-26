package com.jiukon.entity;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jiukon.main.Game;
import com.jiukon.main.Menu;
import com.jiukon.world.Camera;
import com.jiukon.world.World;

public class Player extends Entity {
	
	public int right_dir = 0;
	public int left_dir = 1;
	public int dir = right_dir;
	public boolean right,left,up,down;
	public double speed = 0.6;
	
	public double life = 100, maxlife = 100;
	public  int ammo = 0, maxammo = 204;
	
	private int frames = 0,maxFrames = 5, index = 0,maxIndex = 3;
	private boolean moved = false;
	private BufferedImage[] rightPlayer;
	private BufferedImage[] leftPlayer;
	
	private BufferedImage rightDamage;
	private BufferedImage leftDamage;
	private int Damageframes;
	public static boolean isDamage = false;
	
	public Inventory inventory = new Inventory();
	
	public boolean Shoot = false, MouseShoot = false;
	public int mx,my;

	public Player(int x, int y, int height, int width, BufferedImage sprite) {
		super(x, y, height, width, sprite);
		
		rightPlayer = new BufferedImage[4];
		leftPlayer = new BufferedImage[4];
		rightDamage = Game.spritesheet.getSprite(0, 64, 16,16);
		leftDamage =  Game.spritesheet.getSprite(16, 64, 16,16);
		
		for(int i = 0; i < 4; i++) {
		rightPlayer[i] = Game.spritesheet.getSprite(0+(i*16), 16, 16,16);
		}
		for(int i = 0; i < 4; i++) {
			leftPlayer[i] = Game.spritesheet.getSprite(0+(i*16), 48, 16,16);
			}
	}
public void tick() {
	moved = false;
	if(right && World.isfree((int)(x + speed),this.getY())) {
		moved = true;
		dir = right_dir;
		x+=speed;
	
	}else if(left && World.isfree((int)(x - speed),this.getY())) {
		moved = true;
		dir = left_dir;
		x-= speed;

	}
	if(up && World.isfree(this.getX(), (int) (y- speed))) {
		moved = true;
		y-= speed;

	}else if(down && World.isfree(this.getX(), (int) (y+ speed))) {
		moved = true;
		y+= speed;

	}
	
	//animação do player
	if(moved) {
		frames++;
		if(frames == maxFrames) {
			frames = 0;
			index++;
			if(index> maxIndex) 
				index = 0;	
		}
	}	
	
	if(isDamage) {
		this.Damageframes ++;
		if(Damageframes == 8) {
			Damageframes = 0;
			isDamage = false;
		}
	}
		
	this.checkWeaponC();
	
	if(MouseShoot) {	
		MouseShoot = false;
		int px = dir == right_dir ? 16 : -6;
		int py = 10;
		double angle = Math.atan2(my - (this.getY()+py - Camera.y),mx - (this.getX()+px - Camera.x));
		fire(px, py, Math.cos(angle), Math.sin(angle));
	}
	
	if(Shoot) {
		Shoot = false;
		fire(dir == right_dir ? 18 : -8, 8, dir == right_dir ? 1 : -1, 0);
	}
	
	this.checkLifeC();
	this.checkBulletC();
	
	if (life <= 0) {
 	//game over
		life = 0;
		Menu.updateRecord();
		Game.gameStatus = "Game Over";
	}
updateCamera();

}

private void fire(int px, int py, double dx, double dy) {
	Gun gun = inventory.getEquipped();
	if(gun == null || ammo < gun.cost) {
		return;
	}
	ammo -= gun.cost;
	int damage = inventory.getDamage();
	Game.shoots.add(new BShoot(this.getX() + px, this.getY() + py, gun.shotSize, gun.shotSize, null, dx, dy, damage));
	if(gun.twin) {
		Game.shoots.add(new BShoot(this.getX() + px + 2, this.getY() + py + 10, gun.shotSize, gun.shotSize, null, dx, dy, damage));
	}
}

public int getShots() {
	Gun gun = inventory.getEquipped();
	return gun == null ? ammo : ammo / gun.cost;
}

private void updateCamera() {
	Camera.x = Camera.clamp(this.getX() - (Game.Width/2),0, World.WIDTH*16 - Game.Width) ;
	Camera.y = Camera.clamp(this.getY() - (Game.Height/2),0, World.HEIGHT*16 - Game.Height) ;
}

private void checkLifeC() {
	for(int i = 0; i < Game.entities.size(); i++) {
		Entity atual = Game.entities.get(i);
		if(atual instanceof Life) {
			if(Entity.isColliding(this, atual)) {
				int cura = 10;
				if(Game.CUR_LEVEL >= 6) {
					cura = 15;
				}
				if(Game.player.life <= Game.player.maxlife - cura) {
				life += cura;
				Game.entities.remove(atual);
				}
			}
		}
	}
}

private void checkBulletC() {
	for(int i = 0; i < Game.entities.size(); i++) {
		Entity atual = Game.entities.get(i);
		if(atual instanceof Bullet) {
			if(Entity.isColliding(this, atual) && addAmmo()) {
				Game.entities.remove(atual);
			}
		}
	}
}

private boolean addAmmo() {
	if(ammo >= maxammo) {
		return false;
	}
	ammo = Math.min(maxammo, ammo + 20);
	return true;
}

private void checkWeaponC() {
	for(int i = 0; i < Game.entities.size(); i++) {
		Entity atual = Game.entities.get(i);
		if(atual instanceof Weapon && Entity.isColliding(this, atual)) {
			Gun gun = ((Weapon) atual).gun;
			boolean isNew = inventory.getLevel(gun) == 0;
			boolean collected = inventory.collect(gun);
			if(collected) {
				Game.showMessage(isNew ? "New weapon!" : "Weapon level " + inventory.getLevel(gun) + "!");
			}
			if(collected || addAmmo()) {
				Game.entities.remove(atual);
				return;
			}
		}
	}
}

public void render(Graphics g) {
	int GunDistanceX = 10;
	int GunDistanceY = 2;
	int px = this.getX() - Camera.x;
	int py = this.getY() - Camera.y;
	Gun gun = inventory.getEquipped();
	if(dir == right_dir) {
		g.drawImage(isDamage ? rightDamage : rightPlayer[index], px, py, null);
		if(gun != null) {
			g.drawImage(isDamage ? gun.rightDamage : gun.right, px + GunDistanceX, py + GunDistanceY, null);
		}
	}else if(dir == left_dir) {
		g.drawImage(isDamage ? leftDamage : leftPlayer[index], px, py, null);
		if(gun != null) {
			g.drawImage(isDamage ? gun.leftDamage : gun.left, px - GunDistanceX, py + GunDistanceY, null);
		}
	}
}
}
