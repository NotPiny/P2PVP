package dev.piny.perPlayerPVP;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.persistence.PersistentDataType;

import java.util.Objects;
import java.util.UUID;

public class DamageListener implements Listener {
    private final PerPlayerPVP plugin;

    public DamageListener(PerPlayerPVP plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onPlayerTakesDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }

        DamageSource source = event.getDamageSource();
        if (source.getCausingEntity() instanceof Player attacker) {
            // Allow self-damage regardless of PVP settings
            if (attacker.getUniqueId().equals(victim.getUniqueId())) {
                return;
            }

            StateStore stateStore = StateStore.getInstance(null);
            boolean pvpAllowed = stateStore.isPVPEnabled(attacker.getUniqueId(), victim.getUniqueId());
            String mode = plugin.getConfig().getString("mode", "shared");

            if (!pvpAllowed) {
                event.setCancelled(true);

                if (mode.equals("shared")) {
                    attacker.sendMessage(
                            Component.text("You cannot damage " + victim.getName() + " because PVP is disabled for one of you. (/pvpToggle to check your PVP state)")
                                    .color(NamedTextColor.RED)
                    );
                } else if (mode.equals("receiving")) {
                    attacker.sendMessage(
                            Component.text("You cannot damage " + victim.getName() + " because they have PVP disabled.")
                                    .color(NamedTextColor.RED)
                    );
                }
            }
        }

        if (source.getCausingEntity() instanceof Arrow arrow) {
            String ownerUUIDStr = arrow.getPersistentDataContainer().get(PerPlayerPVP.OWNER_TAG, PersistentDataType.STRING);
            if (ownerUUIDStr == null) {
                return;
            }
            UUID ownerUUID = UUID.fromString(ownerUUIDStr);

            if (Objects.equals(ownerUUID, victim.getUniqueId())) {
                return; // Prevent self-damage checks
            }

            Player attacker = victim.getServer().getPlayer(ownerUUID);
            if (attacker == null) {
                plugin.getLogger().warning("Could not find player with UUID: " + ownerUUID);
                return;
            }

            StateStore stateStore = StateStore.getInstance(null);
            boolean pvpAllowed = stateStore.isPVPEnabled(attacker.getUniqueId(), victim.getUniqueId());
            String mode = plugin.getConfig().getString("mode", "shared");

            if (!pvpAllowed) {
                event.setCancelled(true);

                if (mode.equals("shared")) {
                    attacker.sendMessage(
                            Component.text("You cannot damage " + victim.getName() + " because PVP is disabled for one of you. (/pvpToggle to check your PVP state)")
                                    .color(NamedTextColor.RED)
                    );
                } else if (mode.equals("receiving")) {
                    attacker.sendMessage(
                            Component.text("You cannot damage " + victim.getName() + " because they have PVP disabled. (/pvpToggle to check your PVP state)")
                                    .color(NamedTextColor.RED)
                    );
                }
            }
        }
    }
}
