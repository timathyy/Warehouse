package com.yichen.warehouse;

import com.yichen.warehouse.command.WarehouseCommand;
import com.yichen.warehouse.command.WarehouseTabCompleter;
import com.yichen.warehouse.listener.WarehouseChestListener;
import com.yichen.warehouse.manager.EconomyManager;
import com.yichen.warehouse.manager.WorthManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import com.yichen.warehouse.manager.WarehouseManager;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import com.yichen.warehouse.manager.BindManager;
import com.yichen.warehouse.listener.WarehouseListener;

import java.io.File;

public class WarehousePlugin extends JavaPlugin {
    private static WarehousePlugin instance;
    private WarehouseManager warehouseManager;
    private File warehouseFile;
    private FileConfiguration warehouseConfig;
    private BindManager bindManager;
    private WorthManager worthManager;
    private EconomyManager economyManager;


    @Override
    public void onEnable() {
        loadWarehouseFile();

        getLogger().info("Warehouse Enabled!");

        WarehouseCommand warehouseCommand =
                new WarehouseCommand();

        PluginCommand cmd =
                getCommand("warehouse");

        if(cmd != null) {
            cmd.setExecutor(warehouseCommand);
            cmd.setTabCompleter(new WarehouseTabCompleter());
        } else {
            getLogger().severe(
                    "Command warehouse not found!"
            );
        }

        instance = this;
        bindManager = new BindManager();

        warehouseManager = new WarehouseManager();
        warehouseManager.loadWarehouses();

        worthManager = new WorthManager();
        worthManager.load();

        economyManager = new EconomyManager();

        getServer()
                .getPluginManager()
                .registerEvents(
                        new WarehouseListener(),
                        this
                );

        getServer()
                .getPluginManager()
                .registerEvents(
                        new WarehouseChestListener(),
                        this
                );

        if(!economyManager.setup()) {
            getLogger().severe(
                    "Vault not found!"
            );
            getServer()
                    .getPluginManager()
                    .disablePlugin(this);
            return;
        }
    }

    @Override
    public void onDisable() {

        getLogger().info("Warehouse Disabled!");

    }

    public static WarehousePlugin getInstance() {
        return instance;
    }

    public WarehouseManager getWarehouseManager() {
        return warehouseManager;
    }

    public void loadWarehouseFile() {
        getDataFolder().mkdirs();

        warehouseFile =
                new File(
                        getDataFolder(),
                        "warehouses.yml"
                );

        if (!warehouseFile.exists()) {
            try {
                warehouseFile.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        warehouseConfig =
                YamlConfiguration.loadConfiguration(
                        warehouseFile
                );

    }

    public FileConfiguration getWarehouseConfig() {
        return warehouseConfig;
    }

    public File getWarehouseFile() {
        return warehouseFile;
    }

    public BindManager getBindManager() {
        return bindManager;
    }

    public WorthManager getWorthManager() {
        return worthManager;
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }
}