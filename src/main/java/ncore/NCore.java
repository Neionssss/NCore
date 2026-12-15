package ncore;

import com.google.gson.*;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.world.scores.DisplaySlot;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static ncore.TextUtils.unformattedText;

public class NCore implements ClientModInitializer {

    public static final Minecraft mc = Minecraft.getInstance();
    public static boolean autoConnect = false;
    private static final Path path = Paths.get("config/ncore.json");

    public static void acToggle() {
        autoConnect = !autoConnect;
        saveConfig();
    }

    public static void connectIf() {
        if (!Files.exists(path)) {
            mc.gui.setScreen(new AutoConnectScreen());
            return;
        }
        if (autoConnect) connect(); else mc.setScreenAndShow(new TitleScreen());
    }

    public static void loadConfig() {
        if (!Files.exists(path)) return;

        try (Reader reader = Files.newBufferedReader(path)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            if (!parsed.isJsonObject()) throw new JsonSyntaxException("Config File is corrupted");
            JsonObject json = parsed.getAsJsonObject();
            autoConnect = json.get("AutoConnect").getAsBoolean();
        } catch (Exception e) {
            System.out.println("Error loading config (corrupted or unreadable): " + e);
        }
    }

    public static void saveConfig() {
        Path tempPath = Paths.get(path + ".tmp");

        JsonObject json = new JsonObject();
        json.addProperty("AutoConnect", autoConnect);
        String jsonText = new GsonBuilder().setPrettyPrinting().create().toJson(json);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(tempPath, jsonText);
            Files.move(tempPath, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            System.out.println("Error saving config: " + e);
            try { Files.deleteIfExists(tempPath); } catch (IOException ignored) {}
        }
    }

    public static String getGame() {
        if (mc.level == null || mc.player == null) return null;
        var objective = mc.level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR);
        if (objective == null) return null;
        return unformattedText(objective.getDisplayName().getString()).toUpperCase();
    }

    public static void connect() {
        var data = new ServerData("Hypixel", "mc.hypixel.net", ServerData.Type.OTHER);
        ConnectScreen.startConnecting(null, mc, ServerAddress.parseString("mc.hypixel.net"), data, false, null);
    }

    @Override
    public void onInitializeClient() {
        loadConfig();
    }
}
