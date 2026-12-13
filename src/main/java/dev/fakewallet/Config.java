package dev.fakewallet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;

import net.fabricmc.loader.api.FabricLoader;

public class Config {
    private static final Gson GSON = new Gson();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fakewallet.json");
    public static Config current = new Config();

    public boolean visible = true;
    public String amount = "999B";
    public int color = 0;
    public float size = 1.0f;
    public float x = 0.02f;
    public float y = 0.30f;

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config read = GSON.fromJson(Files.readString(FILE), Config.class);
                if (read != null && read.amount != null) current = read;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[FakeWallet] Could not read config: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(current));
        } catch (IOException e) {
            System.err.println("[FakeWallet] Could not save config: " + e);
        }
    }
}
