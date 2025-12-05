package dev.piny.perPlayerPVP;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.persistence.PersistentDataType;

public class EntityTagger implements Listener {
    public EntityTagger(PerPlayerPVP plugin) {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onPlayerShootsArrow(EntityShootBowEvent event) { // Probably a better event for this
        if (!(event.getEntity() instanceof Player shooter)) {
            return;
        }

        Entity proj = event.getProjectile();
        proj.getPersistentDataContainer().set(PerPlayerPVP.OWNER_TAG, PersistentDataType.STRING, shooter.getUniqueId().toString());
    }
}
