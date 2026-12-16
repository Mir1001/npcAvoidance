package um.lpm.rri.npc.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.glutils.HdpiMode;

import um.lpm.rri.npc.NpcAvoidanceGame;

/** Namizni zagon. Gradle nastavi delovni imenik na assets in na macOS doda -XstartOnFirstThread. */
public class Lwjgl3Launcher {
    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) return;
        new Lwjgl3Application(new NpcAvoidanceGame(), configuration());
    }

    private static Lwjgl3ApplicationConfiguration configuration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("NPC izogibanje");
        configuration.useVsync(true);
        configuration.setForegroundFPS(60);
        configuration.setHdpiMode(HdpiMode.Logical);
        configuration.setWindowedMode(1100, 740);
        configuration.setWindowSizeLimits(960, 640, -1, -1);
        return configuration;
    }
}
