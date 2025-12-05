package dev.piny.perPlayerPVP;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;

public class Greeter implements Listener {
    private final PerPlayerPVP plugin;

    public Greeter(PerPlayerPVP plugin) {
        this.plugin = plugin;
        Bukkit.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Load player's PVP state from disk when they join
        StateStore.getInstance(null).loadPlayerOnJoin(event.getPlayer().getUniqueId());

        boolean greeterEnabled = plugin.getConfig().getBoolean("greeter.enabled", true);
        if (!greeterEnabled) {
            return;
        }

        if (event.getPlayer().getPersistentDataContainer().getOrDefault(PerPlayerPVP.SEEN_TAG, PersistentDataType.BOOLEAN, false)) {
            return;
        }

        String greeterMessage = plugin.getConfig().getString("greeter.message", "<dark_gray>Welcome to the server! We use a plugin called PerPlayer PVP, by default you will be <u><hover:show_text:'This may change on it\\'s own unless you explicitly set it yourself'>opted-{inout_state}</hover></u> to PVP although you can change this with <click:suggest_command:'/pvpToggle'>/pvpToggle</click>.</dark_gray>");
        StateStore stateStore = StateStore.getInstance(null);
        boolean isPVPEnabled = stateStore.isPVPEnabled(event.getPlayer().getUniqueId());
        String inoutState = isPVPEnabled ? "in" : "out";
        greeterMessage = greeterMessage.replace("{inout_state}", inoutState);

        event.getPlayer().sendMessage(Component.text().append(MiniMessage.miniMessage().deserialize(greeterMessage)).build());
        event.getPlayer().getPersistentDataContainer().set(PerPlayerPVP.SEEN_TAG, PersistentDataType.BOOLEAN, true);
    }
}
