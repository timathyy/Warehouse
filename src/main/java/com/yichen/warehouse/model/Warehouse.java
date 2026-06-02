package com.yichen.warehouse.model;

import org.bukkit.Location;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

public class Warehouse {

    private Location signLocation;

    private Material material;

    private List<Location> chests = new ArrayList<>();

    public Warehouse(Location signLocation, Material material) {
        this.signLocation = signLocation;
        this.material = material;
    }

    public Location getSignLocation() {
        return signLocation;
    }

    public Material getMaterial() {
        return material;
    }

    public List<Location> getChests() {
        return chests;
    }

    public void addChest(
            Location location
    ) {
        chests.add(location);
    }
}
