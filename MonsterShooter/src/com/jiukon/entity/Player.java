package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jiukon.main.Game;
import com.jiukon.main.Lap;
import com.jiukon.main.Menu;
import com.jiukon.main.Sfx;
import com.jiukon.main.Sound;
import com.jiukon.world.Camera;
import com.jiukon.world.Theme;
import com.jiukon.world.World;

public class Player extends Entity {
	
	public int right_dir = 0;
	public int left_dir = 1;
	public int dir = right_dir;
	public boolean right,left,up,down;
	public double speed = 0.6;
	
	public double life = 100, maxlife = 100;
	public  int ammo = 0, maxammo = 60;
	
	private int frames = 0,maxFrames = 5, index = 0,maxIndex = 3;
	private boolean moved = false;
	private BufferedImage[] rightPlayer;
	private BufferedImage[] leftPlayer;
	
	private BufferedImage rightDamage;
	private BufferedImage leftDamage;
	private int Damageframes;
	public static boolean isDamage = false;
	
	public Inventory inventory = new Inventory();
	
	private static final Color RELOAD_BORDER = new Color(28, 8, 38);
	private static final Color RELOAD = new Color(255, 214, 110);
	private static final int AMMO_PACK = 10;
	private static final int PACK_RETURN_TICKS = 480;
	private static final double WAVE_SPREAD = 0.35;
	private static final int CLAW_GAP = 4;
	private static final int BURN_WAIT = 45;
	
	private final int[] clips = new int[Gun.values().length];
	private Gun reloading;
	private int reloadTicks = 0;
	private int cooldown = 0;
	private int packX = -1, packY = -1;
	private int emptyTicks = 0;
	private int burnWait = 0;
	
	public boolean Shoot = false, MouseShoot = false;
	public boolean shootHeld = false, mouseHeld = false;
	public double mx,my;

	public Player(int x, int y, int height, int width, BufferedImage sprite) {
		super(x, y, height, width, sprite);
		
		for(Gun gun : Gun.values()) {
			clips[gun.ordinal()] = gun.clipSize;
		}
		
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
	
	if(burnWait > 0) {
		burnWait--;
	}
	
	if(isDamage) {
		this.Damageframes ++;
		if(Damageframes == 8) {
			Damageframes = 0;
			isDamage = false;
		}
	}
		
	this.checkWeaponC();
	
	tickReload();
	if(cooldown > 0) {
		cooldown--;
	}else if(MouseShoot || mouseHeld) {
		fire(dir == right_dir ? 16 : -6, 10, true);
		MouseShoot = false;
	}else if(Shoot || shootHeld) {
		fire(dir == right_dir ? 18 : -8, 8, false);
		Shoot = false;
	}
	
	this.checkLifeC();
	this.checkBulletC();
	
	if (life <= 0) {
 	//game over
		life = 0;
		Menu.updateRecord();
		Game.gameStatus = "Game Over";
		Sound.play(Sfx.GAME_OVER);
	}
updateCamera();

}

public void hurt(int damage) {
	Sound.play(Sfx.PLAYER_HURT);
	life -= Lap.damage(damage);
	isDamage = true;
}

public void burn(int damage) {
	if(burnWait == 0) {
		burnWait = BURN_WAIT;
		hurt(damage);
	}
}

public int moveX() {
	return right ? 1 : left ? -1 : 0;
}

public int moveY() {
	return up ? -1 : down ? 1 : 0;
}

private void fire(int px, int py, boolean atMouse) {
	Gun gun = inventory.getEquipped();
	if(gun == null || Game.getEnding() != null || reloading != null) {
		return;
	}
	if(getLoaded(gun) == 0) {
		Sound.play(Sfx.EMPTY_CLIP);
		return;
	}
	Sound.playVaried(gun.sound);
	clips[gun.ordinal()] = getLoaded(gun) - 1;
	ammo -= gun.cost;
	cooldown = gun.cooldown;
	int startX = this.getX() + px;
	int startY = this.getY() + py;
	if(World.hitsWall(startX, startY, gun.shotSize, gun.shotSize)) {
		startX = this.getX() + (width - gun.shotSize) / 2;
		startY = this.getY() + (height - gun.shotSize) / 2;
	}
	double dx = dir == right_dir ? 1 : -1;
	double dy = 0;
	if(atMouse) {
		double half = gun.shotSize / 2.0;
		double angle = Math.atan2(my + Camera.y - startY - half, mx + Camera.x - startX - half);
		dx = Math.cos(angle);
		dy = Math.sin(angle);
	}
	if(gun == Gun.TRUMPET) {
		double angle = Math.atan2(dy, dx);
		for(int i = -1; i <= 1; i++) {
			addShot(gun, startX, startY, Math.cos(angle + i * WAVE_SPREAD), Math.sin(angle + i * WAVE_SPREAD));
		}
	}else if(gun == Gun.BLUE) {
		addShot(gun, startX - dy * CLAW_GAP, startY + dx * CLAW_GAP, dx, dy);
		addShot(gun, startX + dy * CLAW_GAP, startY - dx * CLAW_GAP, dx, dy);
	}else {
		addShot(gun, startX, startY, dx, dy);
	}
}

private void addShot(Gun gun, double x, double y, double dx, double dy) {
	Game.shoots.add(new BShoot(x, y, gun, dx, dy, inventory.getDamage()));
}

private void tickReload() {
	Gun gun = inventory.getEquipped();
	if(reloading != gun) {
		reloading = null;
	}
	if(reloading != null) {
		reloadTicks++;
		if(reloadTicks >= reloading.reloadTicks) {
			clips[reloading.ordinal()] = reloading.clipSize;
			Sound.play(Sfx.RELOAD_DONE);
			reloading = null;
		}
	}else if(gun != null && getLoaded(gun) == 0) {
		reload();
	}
}

public void reload() {
	Gun gun = inventory.getEquipped();
	if(gun != null && reloading == null && clips[gun.ordinal()] < gun.clipSize && getReserve(gun) > 0) {
		reloading = gun;
		Sound.play(Sfx.RELOAD_START);
		reloadTicks = 0;
	}
}

public boolean isReloading() {
	return reloading != null;
}

public int getLoaded(Gun gun) {
	return Math.min(clips[gun.ordinal()], ammo / gun.cost);
}

public int getReserve(Gun gun) {
	return ammo / gun.cost - getLoaded(gun);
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
				Sound.play(Sfx.TAKE_LIFE);
				}
			}
		}
	}
}

private void checkBulletC() {
	boolean packLeft = false;
	for(int i = 0; i < Game.entities.size(); i++) {
		Entity atual = Game.entities.get(i);
		if(atual instanceof Bullet) {
			packLeft = true;
			if(Entity.isColliding(this, atual) && addAmmo()) {
				Game.entities.remove(atual);
				packX = atual.getX();
				packY = atual.getY();
			}
		}
	}
	emptyTicks = ammo == 0 && !packLeft && packX >= 0 ? emptyTicks + 1 : 0;
	if(emptyTicks == PACK_RETURN_TICKS) {
		Game.entities.add(new Bullet(packX, packY, 16, 16, Theme.of(Game.CUR_LEVEL).bullet));
	}
}

private boolean addAmmo() {
	if(ammo >= maxammo) {
		return false;
	}
	ammo = Math.min(maxammo, ammo + AMMO_PACK);
	Sound.play(Sfx.TAKE_AMMO);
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
				Game.showMessage(isNew ? gun.trait + "!" : "Weapon level " + inventory.getLevel(gun) + "!");
				Sound.play(isNew ? Sfx.NEW_WEAPON : Sfx.WEAPON_LEVEL);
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
	if(reloading != null) {
		g.setColor(RELOAD_BORDER);
		g.fillRect(px - 1, py - 6, 18, 4);
		g.setColor(RELOAD);
		g.fillRect(px, py - 5, 16 * reloadTicks / reloading.reloadTicks, 2);
	}
}
}
