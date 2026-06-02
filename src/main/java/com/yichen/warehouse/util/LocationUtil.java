package com.yichen.warehouse.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class LocationUtil {

    public static String toString(
            Location location
    ) {

        return location.getWorld().getName()
                + ","
                + location.getBlockX()
                + ","
                + location.getBlockY()
                + ","
                + location.getBlockZ();

    }

    public static Location fromString(
            String str
    ) {

        String[] split = str.split(",");

        World world =
                Bukkit.getWorld(split[0]);

        return new Location(
                world,
                Integer.parseInt(split[1]),
                Integer.parseInt(split[2]),
                Integer.parseInt(split[3])
        );
    }
}