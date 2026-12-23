package pl.totemhelper;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("totemhelper.json");
    public boolean totemHelper, invMove, viewModel, autoSprint;
    public float x, y, z, scale = 1;

    static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(PATH), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) {}
        return new Config();
    }

    public void save() {
        try { Files.writeString(PATH, new Gson().toJson(this)); } catch (IOException ignored) {}
    }
}
