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
	public double stickX, stickY;
	private int lastX, lastY;
	private int tapX, tapY;
	public double speed = 0.6;
	public boolean running = false;
	
	public double life = 100, maxlife = 100;
	public  int ammo = 0, maxammo = 80;
	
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
	private static final int AMMO_PACK = 15;
	private static final int PACK_RETURN_TICKS = 480;
	private static final double WAVE_SPREAD = 0.35;
	private static final int CLAW_GAP = 4;
	private static final int BURN_WAIT = 45;
	private static final int CORNER_REACH = 5;
	private static final double STICK_AXIS = 0.38;
	private static final double RUN_BOOST = 2.1;
	private static final double MAX_STAMINA = 180;
	private static final double STAMINA_GAIN = 0.75;
	private static final double TIRED_UNTIL = 0.3;
	private static final int STAMINA_WAIT = 25;
	private static final int BASH_REACH = 10;
	private static final int BASH_PUSH = 24;
	private static final int BASH_COOLDOWN = 50;
	private static final int BASH_TICKS = 8;
	private static final int BASH_LUNGE = 5;
	
	private final int[] clips = new int[Gun.values().length];
	private Gun reloading;
	private int reloadTicks = 0;
	private int cooldown = 0;
	private int packX = -1, packY = -1;
	private int emptyTicks = 0;
	private int burnWait = 0;
	private int bashTicks = 0;
	private double stamina = MAX_STAMINA;
	private int staminaWait = 0;
	private boolean tired = false;
	private boolean warnedNoAmmo = false;
	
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
	boolean sprinting = running && !tired;
	walk(sprinting ? speed * RUN_BOOST : speed);
	tickStamina(sprinting && moved);
	
	//animação do player
	if(moved) {
		frames += sprinting ? 2 : 1;
		if(frames >= maxFrames) {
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
	
	if(bashTicks > 0) {
		bashTicks--;
	}
	tickReload();
	if(cooldown > 0) {
		cooldown--;
	}else if(MouseShoot || mouseHeld) {
		fire(muzzleX(), 10, true);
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
	return direction(stickX, stickY, left, right, lastX);
}

public int moveY() {
	return direction(stickY, stickX, up, down, lastY);
}

private int direction(double stick, double other, boolean less, boolean more, int last) {
	if(stick != 0 || other != 0) {
		return Math.abs(stick) > Math.hypot(stick, other) * STICK_AXIS ? (int) Math.signum(stick) : 0;
	}
	return less && more && last != 0 ? last : more ? 1 : less ? -1 : 0;
}

public void pressX(int direction) {
	lastX = direction;
	tapX = direction;
}

public void pressY(int direction) {
	lastY = direction;
	tapY = direction;
}

public void takeControls(Player old) {
	right = old.right;
	left = old.left;
	up = old.up;
	down = old.down;
	stickX = old.stickX;
	stickY = old.stickY;
	lastX = old.lastX;
	lastY = old.lastY;
	running = old.running;
	shootHeld = old.shootHeld;
	mouseHeld = old.mouseHeld;
	mx = old.mx;
	my = old.my;
}

private void tickStamina(boolean spending) {
	if(spending) {
		stamina = Math.max(0, stamina - 1);
		staminaWait = STAMINA_WAIT;
		tired = stamina == 0;
	}else if(staminaWait > 0) {
		staminaWait--;
	}else {
		stamina = Math.min(MAX_STAMINA, stamina + STAMINA_GAIN);
		tired = tired && getStamina() < TIRED_UNTIL;
	}
}

public double getStamina() {
	return stamina / MAX_STAMINA;
}

public boolean isTired() {
	return tired;
}

private void walk(double pace) {
	double stepX = 0;
	double stepY = 0;
	if(stickX != 0 || stickY != 0) {
		double scale = pace * Math.hypot(stickX, stickY) / Math.max(Math.abs(stickX), Math.abs(stickY));
		stepX = stickX * scale;
		stepY = stickY * scale;
	}else {
		stepX = (moveX() != 0 ? moveX() : tapX) * pace;
		stepY = (moveY() != 0 ? moveY() : tapY) * pace;
	}
	tapX = 0;
	tapY = 0;
	
	int parts = (int) Math.ceil(pace / speed);
	for(int i = 0; i < parts; i++) {
		walkStep(stepX / parts, stepY / parts);
	}
}

private void walkStep(double stepX, double stepY) {
	if(stepX != 0 && !walkX(stepX) && stepY == 0) {
		int side = findOpening((int)(x + stepX), this.getY(), 0, 1);
		walkY(side * Math.abs(stepX));
	}
	if(stepY != 0 && !walkY(stepY) && stepX == 0) {
		int side = findOpening(this.getX(), (int)(y + stepY), 1, 0);
		walkX(side * Math.abs(stepY));
	}
}

private boolean walkX(double step) {
	if(step == 0 || !World.isfree((int)(x + step), this.getY())) {
		return false;
	}
	moved = true;
	x += step;
	if(moveX() != 0 || (stickX == 0 && stickY == 0)) {
		dir = step > 0 ? right_dir : left_dir;
	}
	return true;
}

private boolean walkY(double step) {
	if(step == 0 || !World.isfree(this.getX(), (int)(y + step))) {
		return false;
	}
	moved = true;
	y += step;
	return true;
}

private int findOpening(int nextX, int nextY, int alongX, int alongY) {
	for(int i = 1; i <= CORNER_REACH; i++) {
		if(World.isfree(nextX + alongX * i, nextY + alongY * i)) {
			return 1;
		}
		if(World.isfree(nextX - alongX * i, nextY - alongY * i)) {
			return -1;
		}
	}
	return 0;
}

public double shotX() {
	return startsInWall() ? this.getX() + width / 2.0 : this.getX() + muzzleX() + shotHalf();
}

public double shotY() {
	return startsInWall() ? this.getY() + height / 2.0 : this.getY() + 10 + shotHalf();
}

private int muzzleX() {
	return dir == right_dir ? 16 : -6;
}

private double shotHalf() {
	Gun gun = inventory.getEquipped();
	return gun == null ? 0 : gun.shotSize / 2.0;
}

private boolean startsInWall() {
	Gun gun = inventory.getEquipped();
	return gun != null && World.hitsWall(this.getX() + muzzleX(), this.getY() + 10, gun.shotSize, gun.shotSize);
}

private void fire(int px, int py, boolean atMouse) {
	Gun gun = inventory.getEquipped();
	if(gun == null || Game.getEnding() != null || reloading != null) {
		return;
	}
	if(ammo < gun.cost) {
		bash();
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

private void bash() {
	cooldown = BASH_COOLDOWN;
	bashTicks = BASH_TICKS;
	if(!warnedNoAmmo) {
		warnedNoAmmo = true;
		Game.showMessage("No ammo - Hit up close!");
	}
	Ghost target = null;
	double nearest = BASH_REACH;
	for(Entity entity : Game.entities) {
		if(entity instanceof Ghost && !((Ghost) entity).isHidden() && ((Ghost) entity).playerGap() <= nearest) {
			target = (Ghost) entity;
			nearest = target.playerGap();
		}
	}
	if(target == null) {
		Sound.play(Sfx.EMPTY_CLIP);
		return;
	}
	double angle = target.playerAngle() + Math.PI;
	dir = Math.cos(angle) >= 0 ? right_dir : left_dir;
	target.hurt(Gun.PURPLE.damageAt(1));
	target.push(Math.cos(angle), Math.sin(angle), BASH_PUSH);
}

private void addShot(Gun gun, double x, double y, double dx, double dy) {
	Game.shoots.add(new BShoot(x, y, gun, dx, dy, inventory.getLevel(gun), inventory.getDamage()));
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
	int bottom = World.HEIGHT*16 - Game.Height;
	if(Game.getEnding() != null) {
		Camera.y = Camera.clamp(this.getY() - (Game.Height/2), 0, bottom);
	}else {
		Camera.y = Camera.clamp(this.getY() - (Game.Height/2) + Camera.HUD_SHIFT, -Camera.HUD_TOP, bottom + Camera.HUD_BOTTOM);
	}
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
			inventory.collect(gun);
			Game.showMessage(isNew ? gun.trait + "!" : "Weapon level " + inventory.getLevel(gun) + "!");
			Sound.play(isNew ? Sfx.NEW_WEAPON : Sfx.WEAPON_LEVEL);
			Game.entities.remove(atual);
			return;
		}
	}
}

public void render(Graphics g) {
	int GunDistanceX = bashTicks > 0 ? 10 + BASH_LUNGE : 10;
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
