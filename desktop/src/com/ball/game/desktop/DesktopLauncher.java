package com.ball.game.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.ball.game.screens.Main;

public class DesktopLauncher {
	public static void main (String[] arg) {
		// macOS needs -XstartOnFirstThread for LWJGL3/GLFW; this relaunches the JVM
		// with it so `java -jar` works without the caller passing the flag.
		if (StartupHelper.startNewJvmIfRequired()) return;

		Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
		config.setTitle("The BALL");
		// 640x480 was the LwjglApplicationConfiguration default this game was built
		// against. Registry derives every layout constant from the launch resolution
		// once and never recomputes, so the window is fixed rather than resizable.
		config.setWindowedMode(640, 480);
		config.setResizable(false);
		config.useVsync(true);
		config.setForegroundFPS(60);
		new Lwjgl3Application(new Main(), config);
	}
}
