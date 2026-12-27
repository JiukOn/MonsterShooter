package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;

import com.jiukon.graficos.UI;
import com.jiukon.main.Game;
import com.jiukon.main.Lap;
import com.jiukon.main.Sfx;
import com.jiukon.main.Sound;
import com.jiukon.world.Camera;
import com.jiukon.world.World;

public abstract class Ghost extends Entity {

	private static final int DAMAGE_TICKS = 10;
	private static final int BURN_INTERVAL = 20;
	private static final int BURN_DAMAGE = 2;
	private static final int PUSH_SPEED = 2;
	private static final int RECOIL = 16;
	private static final int STRIKE_REST = 60;
	private static final int FRAME_TICKS = 10;
	private static final Color FLAME = new Color(255, 142, 40);
	private static final Color FLAME_CORE = new Color(255, 230, 120);
	private static final Color SLIME = new Color(20, 60, 44);
	private static final Color SLIME_LIGHT = new Color(196, 255, 140);

	protected int life;
	protected double pitch = 1;
	protected boolean isDamage = false;
	protected int maskx = 8, masky = 8, maskw = 10, maskh = 10;

	private final BufferedImage[] sprites;
	private final int damage;
	private final int points;
	private int frames = 0, index = 0;
	private int restTicks = 0;
	private int damageTicks = 0;
	private int burnTicks = 0;
	private int slowTicks = 0;
	private int slowLevel = 0;
	private int pushTicks = 0;
	private double pushX, pushY;

	public Ghost(int x, int y, int height, int width, int life, int damage, int points, int... spriteAt) {
		super(x, y, height, width, null);
		this.life = Lap.life(life);
		this.damage = damage;
		this.points = points;
		this.sprites = new BufferedImage[3];
		for(int i = 0; i < sprites.length; i++) {
			sprites[i] = Game.spritesheet.getSprite(spriteAt[i * 2], spriteAt[i * 2 + 1], width, height);
		}
	}

	protected abstract List<? extends Ghost> peers();

	protected abstract void act();

	public void tick() {
		if(restTicks > 0) {
			restTicks--;
		}
		boolean touching = !isHidden() && isCollidingwithPlayer();
		if(touching && restTicks == 0) {
			strike();
		}
		if(!touching || isAttacking()) {
			if(pushTicks == 0 && (!isHeldBySlime() || isAttacking())) {
				act();
			}
			animate();
		}
		takeHits();
		if(life <= 0) {
			DestroySelf();
			UI.Points += points * Game.player.life;
			Sound.playVaried(deathSound(), pitch);
		}
	}

	private void animate() {
		frames++;
		if(frames == FRAME_TICKS) {
			frames = 0;
			index = 1 - index;
		}
	}

	private void strike() {
		Game.player.hurt(strikeDamage());
		interrupt();
		restTicks = STRIKE_REST;
		recoil(recoilDistance());
	}

	protected boolean isAttacking() {
		return false;
	}

	public boolean isHidden() {
		return false;
	}

	protected int strikeDamage() {
		return damage;
	}

	protected int recoilDistance() {
		return RECOIL;
	}

	protected void interrupt() {
	}

	protected void recoil(int distance) {
		double angle = playerDistance() == 0 ? -Math.PI / 2 : playerAngle() + Math.PI;
		startPush(Math.cos(angle), Math.sin(angle), distance);
	}

	public void DestroySelf() {
		peers().remove(this);
		Game.entities.remove(this);
	}

	private Rectangle bodyAt(int x, int y) {
		return new Rectangle(x + maskx, y + masky, maskw, maskh);
	}

	public boolean isCollidingwithPlayer() {
		return bodyAt(this.getX(), this.getY()).intersects(new Rectangle(Game.player.getX(), Game.player.getY(), 16, 16));
	}

	public boolean isColliding(int xnext, int ynext) {
		Rectangle body = bodyAt(xnext, ynext);
		for(Ghost ghost : peers()) {
			if(ghost != this && body.intersects(bodyAt(ghost.getX(), ghost.getY()))) {
				return true;
			}
		}
		return false;
	}

	protected boolean canMove(int xnext, int ynext) {
		return World.isfree(xnext, ynext) && !isColliding(xnext, ynext);
	}

	protected boolean step(double dx, double dy) {
		boolean moved = false;
		if(dx != 0 && canMove((int) (x + dx), this.getY())) {
			x += dx;
			moved = true;
		}
		if(dy != 0 && canMove(this.getX(), (int) (y + dy))) {
			y += dy;
			moved = true;
		}
		return moved;
	}

	protected boolean stepAngle(double angle, double speed) {
		return step(Math.cos(angle) * Lap.speed(speed), Math.sin(angle) * Lap.speed(speed));
	}

	protected void chase(double speed, int chance) {
		chase(Game.player.getX(), Game.player.getY(), speed, chance);
	}

	protected void chase(int targetX, int targetY, double speed, int chance) {
		if(Game.rand.nextInt(100) < chance) {
			step(Integer.signum(targetX - this.getX()) * Lap.speed(speed), Integer.signum(targetY - this.getY()) * Lap.speed(speed));
		}
	}

	protected double centerX() {
		return x + width / 2.0;
	}

	protected double centerY() {
		return y + height / 2.0;
	}

	protected double playerDistance() {
		return Math.hypot(Game.player.x + 8 - centerX(), Game.player.y + 8 - centerY());
	}

	protected double playerGap() {
		double gapX = Math.max(x + maskx - Game.player.x - 16, Game.player.x - x - maskx - maskw);
		double gapY = Math.max(y + masky - Game.player.y - 16, Game.player.y - y - masky - maskh);
		return Math.hypot(Math.max(0, gapX), Math.max(0, gapY));
	}

	protected double playerAngle() {
		return Math.atan2(Game.player.y + 8 - centerY(), Game.player.x + 8 - centerX());
	}

	protected boolean seesPlayer(double reach) {
		double distance = playerDistance();
		if(distance > reach) {
			return false;
		}
		double angle = playerAngle();
		for(double step = 0; step < distance; step += 4) {
			if(World.hitsWall((int) (centerX() + Math.cos(angle) * step) - 3, (int) (centerY() + Math.sin(angle) * step) - 3, 6, 6)) {
				return false;
			}
		}
		return true;
	}

	private void takeHits() {
		if(isHidden()) {
			burnTicks = 0;
			slowTicks = 0;
		}
		for(int i = 0; i < Game.shoots.size() && !isHidden(); i++) {
			BShoot shot = Game.shoots.get(i);
			if(shot.canHit(this) && Entity.isColliding(this, shot)) {
				hurt(shot.damage);
				shot.hit(this);
				break;
			}
		}
		tickEffects();
		if(isDamage) {
			damageTicks++;
			if(damageTicks >= DAMAGE_TICKS) {
				damageTicks = 0;
				isDamage = false;
			}
		}
	}

	protected void hurt(int damage) {
		isDamage = true;
		life -= damage;
		Sound.playVaried(hurtSound(), pitch);
	}

	protected Sfx hurtSound() {
		return Sfx.GHOST_HURT;
	}

	protected Sfx deathSound() {
		return Sfx.GHOST_DEATH;
	}

	public void burn(int times) {
		burnTicks = Math.max(burnTicks, times * BURN_INTERVAL);
	}

	public void slow(int ticks, int level) {
		slowTicks = ticks;
		slowLevel = level;
	}

	private boolean isHeldBySlime() {
		if(slowLevel == 1) {
			return slowTicks % 4 == 1;
		}
		return slowTicks % (slowLevel == 2 ? 2 : 3) != 0;
	}

	public void push(double dx, double dy, int distance) {
		interrupt();
		startPush(dx, dy, distance);
	}

	protected void startPush(double dx, double dy, int distance) {
		pushX = dx * PUSH_SPEED;
		pushY = dy * PUSH_SPEED;
		pushTicks = distance / PUSH_SPEED;
	}

	private void tickEffects() {
		if(slowTicks > 0) {
			slowTicks--;
		}
		if(burnTicks > 0) {
			burnTicks--;
			if(burnTicks % BURN_INTERVAL == 0) {
				hurt(BURN_DAMAGE);
			}
		}
		if(pushTicks > 0) {
			pushTicks--;
			step(pushX, pushY);
		}
	}

	public void render(Graphics g) {
		renderBody(g);
		renderEffects(g);
	}

	protected BufferedImage currentSprite() {
		return isDamage ? sprites[2] : sprites[index];
	}

	protected void renderBody(Graphics g) {
		g.drawImage(currentSprite(), this.getX() - Camera.x, this.getY() - Camera.y, null);
	}

	private void renderEffects(Graphics g) {
		int left = this.getX() - Camera.x;
		int top = this.getY() - Camera.y;
		if(burnTicks > 0) {
			for(int i = 0; i < 3; i++) {
				int flameX = left + width * (i + 1) / 4 - 1;
				int size = 3 + (burnTicks / 4 + i) % 3;
				int flameY = top + height * 3 / 4 - i % 2 * 4;
				g.setColor(FLAME);
				g.fillRect(flameX, flameY - size, 3, size);
				g.fillRect(flameX + 1, flameY - size - 1, 1, 1);
				g.setColor(FLAME_CORE);
				g.fillRect(flameX + 1, flameY - size + 2, 1, size - 2);
			}
		}
		if(slowTicks > 0) {
			int size = 2 + width / 48;
			for(int i = 0; i < 4; i++) {
				int dropX = left + width * (2 * i + 1) / 8 - size / 2;
				int drop = size * 2 + (i * 2 + slowTicks / 15) % 4;
				g.setColor(SLIME);
				g.fillRect(dropX - 1, top + height * 4 / 5 - 1, size + 2, drop + 2);
				g.setColor(SLIME_LIGHT);
				g.fillRect(dropX, top + height * 4 / 5, size, drop);
			}
		}
	}
}
