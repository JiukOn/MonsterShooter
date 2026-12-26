package com.jiukon.entity;

public class Inventory {

	private final int[] levels = new int[Gun.values().length];
	private Gun equipped;

	public int getLevel(Gun gun) {
		return levels[gun.ordinal()];
	}

	public Gun getEquipped() {
		return equipped;
	}

	public boolean collect(Gun gun) {
		if(getLevel(gun) == Gun.MAX_LEVEL) {
			return false;
		}
		levels[gun.ordinal()]++;
		if(getLevel(gun) == 1) {
			equipped = gun;
		}
		return true;
	}

	public void equip(int slot) {
		if(slot >= 0 && slot < levels.length && levels[slot] > 0) {
			equipped = Gun.values()[slot];
		}
	}

	public void cycle(int step) {
		if(equipped == null) {
			return;
		}
		int slot = equipped.ordinal();
		do {
			slot = Math.floorMod(slot + step, levels.length);
		} while(levels[slot] == 0);
		equipped = Gun.values()[slot];
	}

	public int getDamage() {
		return equipped.damageAt(getLevel(equipped));
	}

	public Inventory copy() {
		Inventory copy = new Inventory();
		System.arraycopy(levels, 0, copy.levels, 0, levels.length);
		copy.equipped = equipped;
		return copy;
	}

	public int toCode() {
		int code = 0;
		for(int i = levels.length - 1; i >= 0; i--) {
			code = code * 10 + levels[i];
		}
		return code;
	}

	public static Inventory fromCode(int code, int slot) {
		Inventory inventory = new Inventory();
		for(int i = 0; i < inventory.levels.length; i++) {
			int level = code % 10;
			if(level < 0 || level > Gun.MAX_LEVEL) {
				return null;
			}
			inventory.levels[i] = level;
			if(level > 0) {
				inventory.equipped = Gun.values()[i];
			}
			code /= 10;
		}
		if(code != 0) {
			return null;
		}
		inventory.equip(slot);
		return inventory;
	}
}
