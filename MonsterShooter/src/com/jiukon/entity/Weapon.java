package com.jiukon.entity;

public class Weapon extends Entity {

	public final Gun gun;

	public Weapon(int x, int y, Gun gun) {
		super(x, y, 16, 16, gun.item);
		this.gun = gun;
	}

}
