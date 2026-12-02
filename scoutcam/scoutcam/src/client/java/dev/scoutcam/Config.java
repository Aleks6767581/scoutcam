package dev.scoutcam;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Simple JSON config stored in config/scoutcam.json. */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("scoutcam.json");

    public static Config INSTANCE = new Config();

    // ESP
    public boolean espEnabled = false;
    public int espRangeChunks = 8;          // scan radius in chunks
    public boolean showStorage = true;      // chests, barrels, shulkers, ender chests
    public boolean showSpawners = true;
    public boolean showBeds = true;
    public boolean showFurnaces = false;
    public boolean showClusters = true;     // highlight chunks that look like a base
    public int clusterThreshold = 6;        // block entities per chunk to count as "base"
    public boolean tracers = true;
    public float lineWidth = 2.0f;

    // Freecam
    public float freecamSpeed = 1.0f;       // blocks per tick at base speed
    public boolean freecamHideHud = false;

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                Config c = GSON.fromJson(Files.readString(PATH), Config.class);
                if (c != null) INSTANCE = c;
            }
        } catch (IOException | RuntimeException e) {
            ScoutCamClient.LOGGER.warn("Could not read config, using defaults", e);
        }
        save();
    }

    public static void save() {
        try {
            Files.writeString(PATH, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            ScoutCamClient.LOGGER.warn("Could not save config", e);
        }
    }
}
