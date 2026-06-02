package com.yichen.warehouse.manager;

import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class WorthManager {

    private YamlConfiguration worthConfig;

    public void load() {

        File file = new File(
                "plugins/Essentials/worth.yml"
        );

        worthConfig =
                YamlConfiguration
                        .loadConfiguration(file);

    }

    public double getWorth(
            Material material
    ) {

        if (worthConfig == null) {
            return 0;
        }

        return worthConfig.getDouble(
                "worth."
                        + material.name()
                        .toLowerCase(),
                0
        );

    }

}