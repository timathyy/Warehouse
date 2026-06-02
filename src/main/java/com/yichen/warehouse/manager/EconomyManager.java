package com.yichen.warehouse.manager;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;

import com.yichen.warehouse.WarehousePlugin;

public class EconomyManager {

    private Economy economy;

    public boolean setup() {

        RegisteredServiceProvider<Economy> rsp =
                WarehousePlugin
                        .getInstance()
                        .getServer()
                        .getServicesManager()
                        .getRegistration(Economy.class);

        if (rsp == null) {
            return false;
        }

        economy = rsp.getProvider();

        return economy != null;
    }

    public Economy getEconomy() {
        return economy;
    }
}