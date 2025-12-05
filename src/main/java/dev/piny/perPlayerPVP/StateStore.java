package dev.piny.perPlayerPVP;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import javax.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.UUID;
import java.util.logging.Level;

public class StateStore {
    private static StateStore instance;
    private final PerPlayerPVP plugin;
    private final HashMap<UUID, Boolean> playerPVPStates = new HashMap<>();
    private Boolean defaultPVPState = false;
    private String mode = "shared";
    private File dataFile;
    private FileConfiguration dataConfig;

    private StateStore(PerPlayerPVP plugin) {
        this.plugin = plugin;
        instance = this;
        initDataFile();
    }

    public static StateStore getInstance(@Nullable PerPlayerPVP plugin) {
        if (instance == null) {
            instance = new StateStore(plugin);
        }
        return instance;
    }

    private void initDataFile() {
        dataFile = new File(plugin.getDataFolder(), "playerdata.yml");
        if (!dataFile.exists()) {
            try {
                if (!dataFile.getParentFile().exists() && !dataFile.getParentFile().mkdirs()) {
                    plugin.getLogger().log(Level.SEVERE, "Could not create plugin data directory");
                }
                if (!dataFile.createNewFile()) {
                    plugin.getLogger().log(Level.WARNING, "playerdata.yml already exists");
                }
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not create playerdata.yml", e);
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    private void loadPlayerState(UUID playerUUID) {
        if (!playerPVPStates.containsKey(playerUUID)) {
            if (dataConfig.contains("players." + playerUUID.toString())) {
                boolean state = dataConfig.getBoolean("players." + playerUUID.toString());
                playerPVPStates.put(playerUUID, state);
                plugin.getLogger().info("Loaded PVP state for player " + playerUUID + ": " + state);
            }
        }
    }

    public void loadPlayerOnJoin(UUID playerUUID) {
        loadPlayerState(playerUUID);
    }

    private void savePlayerStates() {
        for (UUID uuid : playerPVPStates.keySet()) {
            dataConfig.set("players." + uuid.toString(), playerPVPStates.get(uuid));
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save playerdata.yml", e);
        }
    }

    public void saveAllPlayerStates() {
        savePlayerStates();
        plugin.getLogger().info("Saved PVP states for " + playerPVPStates.size() + " player(s)");
    }

    public void reloadConfig() {
        mode = plugin.getConfig().get("mode", "shared").toString();
        defaultPVPState = plugin.getConfig().getBoolean("default", false);
    }

    public void setPVPState(UUID playerUUID, boolean isPVPEnabled) {
        playerPVPStates.put(playerUUID, isPVPEnabled);
        savePlayerStates();
    }

    public boolean isPVPEnabled(UUID playerUUID) {
        loadPlayerState(playerUUID);
        return playerPVPStates.getOrDefault(playerUUID, defaultPVPState);
    }

    public boolean isPVPEnabled(UUID attackerUUID, UUID vitimUUID) {
        loadPlayerState(attackerUUID);
        loadPlayerState(vitimUUID);
        boolean attackerPVP = playerPVPStates.getOrDefault(attackerUUID, defaultPVPState);
        boolean vitimPVP = playerPVPStates.getOrDefault(vitimUUID, defaultPVPState);

        if (mode.equals("shared")) {
            return attackerPVP && vitimPVP;
        } else if (mode.equals("receiving")) {
            return vitimPVP;
        } else {
            // Default to shared mode behavior if mode is unrecognized
            return attackerPVP && vitimPVP;
        }
    }
}
