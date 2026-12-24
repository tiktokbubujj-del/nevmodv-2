package pl.bj.mods;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class BjMods implements ClientModInitializer {
    public static float blur = 0.4f;        // 0 - 0.9
    public static float saturation = 1.2f;  // 0 - 2
    public static int distance = 64;        // 0 - 128 kratek
    public static boolean culling = true;
    public static KeyBinding menuKey;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bjmods.properties");

    @Override
    public void onInitializeClient() {
        load();
        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Menu", GLFW.GLFW_KEY_RIGHT_SHIFT, "BJ Mods"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new Hud());
        });
    }

    private static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            blur = Float.parseFloat(p.getProperty("blur", "0.4"));
            saturation = Float.parseFloat(p.getProperty("saturation", "1.2"));
            distance = Integer.parseInt(p.getProperty("distance", "64"));
        } catch (IOException | NumberFormatException ignored) { }
        culling = distance > 0;
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("blur", String.valueOf(blur));
        p.setProperty("saturation", String.valueOf(saturation));
        p.setProperty("distance", String.valueOf(distance));
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, "BJ Mods"); }
        catch (IOException ignored) { }
    }
}
