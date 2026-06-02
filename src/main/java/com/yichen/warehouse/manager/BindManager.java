package com.yichen.warehouse.manager;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BindManager {

    private final Map<UUID, Location> selectedWarehouse =
            new HashMap<>();

    public void setSelectedWarehouse(
            Player player,
            Location location
    ) {
        selectedWarehouse.put(
                player.getUniqueId(),
                location
        );
    }

    public Location getSelectedWarehouse(
            Player player
    ) {
        return selectedWarehouse.get(
                player.getUniqueId()
        );
    }

    public void clear(
            Player player
    ) {
        selectedWarehouse.remove(
                player.getUniqueId()
        );
    }

}