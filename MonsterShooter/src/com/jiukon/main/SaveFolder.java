package com.jiukon.main;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

class SaveFolder {

	private static final String NAME = "Monster Shoter";
	private static final File OLD_FOLDER = new File(System.getProperty("user.dir"));
	private static final File FOLDER = open();

	static File file(String name) {
		return new File(FOLDER, name);
	}

	static void importOld(String... names) {
		for(String name : names) {
			File old = new File(OLD_FOLDER, name);
			if(!old.isFile() || file(name).exists()) {
				continue;
			}
			try {
				Files.copy(old.toPath(), file(name).toPath());
			}catch(IOException e) {
				e.printStackTrace();
			}
		}
	}

	private static File open() {
		String appData = System.getenv("APPDATA");
		File parent = new File(appData != null ? appData : System.getProperty("user.home"));
		File folder = new File(parent, appData != null ? NAME : "." + NAME.toLowerCase().replace(' ', '-'));
		return folder.isDirectory() || folder.mkdirs() ? folder : OLD_FOLDER;
	}
}
