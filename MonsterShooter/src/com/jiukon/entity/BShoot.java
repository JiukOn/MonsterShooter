package com.jiukon.entity;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

import com.jiukon.main.Game;
import com.jiukon.main.Sfx;
import com.jiukon.main.Sound;
import com.jiukon.world.Camera;
import com.jiukon.world.Theme;
import com.jiukon.world.World;

public class BShoot extends Entity{

	private static final int[] BOUNCES = {1, 2, 3};
	private static final int[] PUSH_DISTANCE = {10, 14, 20};
	private static final int[] PIERCED = {2, 3, Integer.MAX_VALUE};
	private static final int[] CHASE_DISTANCE = {60, 80, 100};
	private static final double[] CHASE_TURN = {0.05, 0.08, 0.12};
	private static final int[] FIRE_RADIUS = {22, 26, 30};
	private static final int[] BURN_TIMES = {2, 3, 4};
	private static final int SLOW_TICKS = 100;

	public final Gun gun;
	public final int damage;

	private final int tier;
	private double dx, dy;
	private int ticks = 0;
	private int bounces;
	private final List<Ghost> alreadyHit = new ArrayList<Ghost>();

	public BShoot(double x, double y, Gun gun, double dx, double dy, int level, int damage) {
		super(0, 0, gun.shotSize, gun.shotSize, null);
		this.x = x;
		this.y = y;
		this.gun = gun;
		this.dx = dx;
		this.dy = dy;
		this.tier = level - 1;
		this.damage = damage;
		this.bounces = gun == Gun.PINK ? BOUNCES[tier] : 0;
	}

	public void tick() {
		if(gun == Gun.FISH) {
			chase();
		}
		ticks++;
		double nextX = x + dx * gun.shotSpeed;
		double nextY = y + dy * gun.shotSpeed;
		if(touchesWall(nextX, nextY)) {
			if(bounces == 0) {
				Game.shoots.remove(this);
				return;
			}
			bounces--;
			Sound.playVaried(Sfx.BOUNCE);
			boolean wallX = touchesWall(nextX, y);
			boolean wallY = touchesWall(x, nextY);
			if(wallX || !wallY) {
				dx = -dx;
				nextX = x;
			}
			if(wallY || !wallX) {
				dy = -dy;
				nextY = y;
			}
		}
		x = nextX;
		y = nextY;
		if(ticks * gun.shotSpeed >= gun.range) {
			Game.shoots.remove(this);
		}
	}

	private boolean touchesWall(double x, double y) {
		return World.hitsWall((int) x, (int) y, width, height);
	}

	private void chase() {
		Ghost target = null;
		double nearest = CHASE_DISTANCE[tier];
		for(Entity entity : Game.entities) {
			if(entity instanceof Ghost && !((Ghost) entity).isHidden()) {
				double distance = Math.hypot(offsetX(entity), offsetY(entity));
				if(distance < nearest && seesThrough(entity, distance)) {
					nearest = distance;
					target = (Ghost) entity;
				}
			}
		}
		if(target == null) {
			return;
		}
		double angle = Math.atan2(dy, dx);
		double turn = Math.atan2(offsetY(target), offsetX(target)) - angle;
		turn = Math.atan2(Math.sin(turn), Math.cos(turn));
		angle += Math.max(-CHASE_TURN[tier], Math.min(CHASE_TURN[tier], turn));
		dx = Math.cos(angle);
		dy = Math.sin(angle);
	}

	private double offsetX(Entity entity) {
		return entity.x + entity.width / 2.0 - x - width / 2.0;
	}

	private double offsetY(Entity entity) {
		return entity.y + entity.height / 2.0 - y - height / 2.0;
	}

	private boolean seesThrough(Entity entity, double distance) {
		for(double step = 0; step < distance; step += 4) {
			if(touchesWall(x + offsetX(entity) * step / distance, y + offsetY(entity) * step / distance)) {
				return false;
			}
		}
		return true;
	}

	public boolean canHit(Ghost ghost) {
		return !alreadyHit.contains(ghost);
	}

	public void hit(Ghost ghost) {
		if(gun == Gun.BLUE) {
			alreadyHit.add(ghost);
			if(alreadyHit.size() == PIERCED[tier]) {
				Game.shoots.remove(this);
			}
			return;
		}
		if(gun == Gun.TRUMPET) {
			ghost.push(dx, dy, PUSH_DISTANCE[tier]);
		}else if(gun == Gun.CANDLE) {
			spreadFire(ghost);
		}else if(gun == Gun.GREEN) {
			ghost.slow(SLOW_TICKS, tier + 1);
		}
		Game.shoots.remove(this);
	}

	private void spreadFire(Ghost target) {
		target.burn(BURN_TIMES[tier]);
		for(Entity entity : Game.entities) {
			if(entity instanceof Ghost && !((Ghost) entity).isHidden()) {
				double distance = Math.hypot(offsetX(entity), offsetY(entity));
				if(distance <= FIRE_RADIUS[tier] && seesThrough(entity, distance)) {
					((Ghost) entity).burn(BURN_TIMES[tier]);
				}
			}
		}
	}

	public void render(Graphics g) {
		Color outline = Theme.of(Game.CUR_LEVEL).shotOutline();
		if(outline == null) {
			outline = gun.shotOutline;
		}
		int cx = this.getX() + width / 2 - Camera.x;
		int cy = this.getY() + height / 2 - Camera.y;
		if(gun == Gun.TRUMPET) {
			renderWave(g, cx, cy, outline);
		}else if(gun == Gun.BLUE) {
			renderClaw(g, cx, cy, outline);
		}else if(gun == Gun.FISH) {
			ball(g, cx, cy, 8, outline);
			ball(g, cx, cy, 6, gun.shotColor);
			ball(g, cx, cy, 4, gun.shotCore);
			g.setColor(Color.WHITE);
			g.fillRect(cx - 2, cy - 2, 2, 1);
			g.fillRect(cx - 2, cy - 1, 1, 1);
		}else if(gun == Gun.CANDLE) {
			for(int i = 3; i >= 1; i--) {
				int trailX = (int) Math.round(cx - dx * i * 3);
				int trailY = (int) Math.round(cy - dy * i * 3) - (ticks / 3 + i) % 2;
				ball(g, trailX, trailY, 7 - i, outline);
			}
			for(int i = 3; i >= 1; i--) {
				int trailX = (int) Math.round(cx - dx * i * 3);
				int trailY = (int) Math.round(cy - dy * i * 3) - (ticks / 3 + i) % 2;
				ball(g, trailX, trailY, 5 - i, gun.shotColor);
			}
			ball(g, cx, cy, 7, outline);
			ball(g, cx, cy, 5, gun.shotColor);
			ball(g, cx, cy, 3, gun.shotCore);
		}else {
			ball(g, cx, cy, width + 2, outline);
			ball(g, cx, cy, width, gun.shotColor);
			ball(g, cx, cy, width - 2, gun.shotCore);
		}
	}

	private void renderWave(Graphics g, int cx, int cy, Color outline) {
		int reach = 3 + ticks / 6;
		for(int layer = 0; layer < 2; layer++) {
			for(int i = -reach; i <= reach; i++) {
				double back = i * i / (reach * 1.5);
				int px = (int) Math.round(cx - dx * back - dy * i);
				int py = (int) Math.round(cy - dy * back + dx * i);
				g.setColor(layer == 0 ? outline : gun.shotCore);
				g.fillRect(px - 1 + layer, py - 1 + layer, layer == 0 ? 4 : 2, layer == 0 ? 4 : 2);
			}
		}
	}

	private void renderClaw(Graphics g, int cx, int cy, Color outline) {
		for(int layer = 0; layer < 2; layer++) {
			for(int i = 0; i < 9; i++) {
				int px = (int) Math.round(cx - dx * i);
				int py = (int) Math.round(cy - dy * i);
				g.setColor(layer == 0 ? outline : i < 5 ? gun.shotCore : gun.shotColor);
				g.fillRect(px - 1 + layer, py - 1 + layer, layer == 0 ? 4 : 2, layer == 0 ? 4 : 2);
			}
		}
	}

	static void ball(Graphics g, int cx, int cy, int size, Color color) {
		if(size < 1) {
			return;
		}
		int left = cx - size / 2;
		int top = cy - size / 2;
		int corner = size > 5 ? 2 : size > 2 ? 1 : 0;
		g.setColor(color);
		g.fillRect(left + corner, top, size - corner * 2, size);
		g.fillRect(left, top + corner, size, size - corner * 2);
		if(corner == 2) {
			g.fillRect(left + 1, top + 1, size - 2, size - 2);
		}
	}

}
