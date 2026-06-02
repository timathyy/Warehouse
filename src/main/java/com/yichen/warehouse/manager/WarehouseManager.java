package com.yichen.warehouse.manager;

import com.yichen.warehouse.WarehousePlugin;
import com.yichen.warehouse.model.Warehouse;
import com.yichen.warehouse.util.LocationUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class WarehouseManager {

    private final Map<Location, Warehouse> warehouses = new HashMap<>();

    public void addWarehouse(Warehouse warehouse) {
        warehouses.put(
                warehouse.getSignLocation(),
                warehouse
        );
    }

    public Warehouse getWarehouse(Location location) {
        return warehouses.get(location);
    }

    public boolean exists(Location location) {
        return warehouses.containsKey(location);
    }

    public Collection<Warehouse> getWarehouses() {
        return warehouses.values();
    }

    public void saveWarehouse(
            Warehouse warehouse
    ) {

        String key =
                LocationUtil.toString(
                        warehouse.getSignLocation()
                );

        FileConfiguration config =
                WarehousePlugin
                        .getInstance()
                        .getWarehouseConfig();

        config.set(
                "warehouses."
                        + key
                        + ".material",
                warehouse.getMaterial().name()
        );

        List<String> chestList =
                new ArrayList<>();

        for(Location chest :
                warehouse.getChests()) {

            chestList.add(
                    LocationUtil.toString(
                            chest
                    )
            );

        }

        config.set(
                "warehouses."
                        + key
                        + ".chests",
                chestList
        );

        try {
            config.save(
                    WarehousePlugin
                            .getInstance()
                            .getWarehouseFile()
            );
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public Warehouse getWarehouseBySign(
            Location location
    ) {
        return warehouses.get(location);
    }

    public void loadWarehouses() {

        warehouses.clear();

        FileConfiguration config =
                WarehousePlugin
                        .getInstance()
                        .getWarehouseConfig();

        ConfigurationSection section =
                config.getConfigurationSection(
                        "warehouses"
                );

        if(section == null) {
            return;
        }

        for(String key :
                section.getKeys(false)) {

            Location signLoc =
                    LocationUtil.fromString(
                            key
                    );

            String materialName =
                    config.getString(
                            "warehouses."
                                    + key
                                    + ".material"
                    );

            Material material =
                    Material.valueOf(
                            materialName
                    );

            Warehouse warehouse =
                    new Warehouse(
                            signLoc,
                            material
                    );

            List<String> chests =
                    config.getStringList(
                            "warehouses."
                                    + key
                                    + ".chests"
                    );

            for(String chest :
                    chests) {

                warehouse.addChest(
                        LocationUtil.fromString(
                                chest
                        )
                );

            }

            warehouses.put(
                    signLoc,
                    warehouse
            );
        }
    }

    public int getStock(Warehouse warehouse) {

        int total = 0;

        for (Location location : warehouse.getChests()) {

            Block block = location.getBlock();

            if (!(block.getState() instanceof Chest chest)) {
                continue;
            }

            Inventory inventory = chest.getInventory();

            for (ItemStack item : inventory.getContents()) {

                if (item == null) {
                    continue;
                }

                if (item.getType() != warehouse.getMaterial()) {
                    continue;
                }

                total += item.getAmount();
            }
        }

        return total;
    }

    public boolean removeItems(
            Warehouse warehouse,
            int amount
    ) {

        if(getStock(warehouse) < amount) {
            return false;
        }

        int remaining = amount;

        for(Location location : warehouse.getChests()) {

            Block block = location.getBlock();

            if(!(block.getState() instanceof Chest chest)) {
                continue;
            }

            Inventory inventory =
                    chest.getInventory();

            for(ItemStack item :
                    inventory.getContents()) {

                if(item == null) {
                    continue;
                }

                if(item.getType()
                        != warehouse.getMaterial()) {
                    continue;
                }

                int stackAmount =
                        item.getAmount();

                if(stackAmount <= remaining) {

                    remaining -= stackAmount;

                    item.setAmount(0);

                } else {

                    item.setAmount(
                            stackAmount - remaining
                    );

                    remaining = 0;
                }

                if(remaining <= 0) {
                    return true;
                }
            }
        }

        return true;
    }

    public boolean addItems(
            Warehouse warehouse,
            int amount
    ) {
        if(getFreeSpace(warehouse) < amount) return false;

        int remaining = amount;

        Material material =
                warehouse.getMaterial();

        // 第一轮：填充已有堆

        for (Location location : warehouse.getChests()) {

            Block block = location.getBlock();

            if (!(block.getState() instanceof Chest chest)) {
                continue;
            }

            Inventory inventory =
                    chest.getInventory();

            for (ItemStack item :
                    inventory.getContents()) {

                if (remaining <= 0) {
                    return true;
                }

                if (item == null) {
                    continue;
                }

                if (item.getType() != material) {
                    continue;
                }

                int free =
                        item.getMaxStackSize()
                                - item.getAmount();

                if (free <= 0) {
                    continue;
                }

                int add =
                        Math.min(
                                free,
                                remaining
                        );

                item.setAmount(
                        item.getAmount()
                                + add
                );

                remaining -= add;
            }
        }

        // 第二轮：使用空槽位

        for (Location location : warehouse.getChests()) {

            Block block = location.getBlock();

            if (!(block.getState() instanceof Chest chest)) {
                continue;
            }

            Inventory inventory =
                    chest.getInventory();

            for (int i = 0;
                 i < inventory.getSize();
                 i++) {

                if (remaining <= 0) {
                    return true;
                }

                if (inventory.getItem(i) != null) {
                    continue;
                }

                int add =
                        Math.min(
                                material.getMaxStackSize(),
                                remaining
                        );

                inventory.setItem(
                        i,
                        new ItemStack(
                                material,
                                add
                        )
                );

                remaining -= add;
            }
        }

        return true;
    }

    public int getFreeSpace(Warehouse warehouse) {

        int free = 0;

        for (Location location : warehouse.getChests()) {

            Block block = location.getBlock();

            if (!(block.getState() instanceof Chest chest)) {
                continue;
            }

            Inventory inventory = chest.getInventory();

            for (ItemStack item : inventory.getContents()) {

                if (item == null) {

                    free += warehouse.getMaterial()
                            .getMaxStackSize();

                    continue;
                }

                if (item.getType() != warehouse.getMaterial()) {
                    continue;
                }

                free += item.getMaxStackSize()
                        - item.getAmount();
            }
        }

        return free;
    }

    public boolean deleteWarehouse(
            Location signLocation
    ) {

        Warehouse warehouse =
                warehouses.remove(signLocation);

        if(warehouse == null) {
            return false;
        }

        String key =
                LocationUtil.toString(
                        signLocation
                );

        FileConfiguration config =
                YamlConfiguration.loadConfiguration(
                        WarehousePlugin
                                .getInstance()
                                .getWarehouseFile()
                );

        config.set(
                "warehouses." + key,
                null
        );

        try {

            config.save(
                    WarehousePlugin
                            .getInstance()
                            .getWarehouseFile()
            );

        } catch (IOException e) {

            e.printStackTrace();

            return false;
        }

        return true;
    }

    public boolean updateSign(Warehouse warehouse) {
        Location location = warehouse.getSignLocation();
        Block signBlock = location.getBlock();

        if (signBlock.getState() instanceof Sign sign) {
            //设置告示牌
            sign.line(0, Component.text(
                    "[Warehouse]",
                    NamedTextColor.GOLD
            ));
            sign.line(1, Component.text(
                    warehouse.getMaterial().name(),
                    NamedTextColor.BLUE
            ));
            sign.line(2, Component.text(
                    WarehousePlugin.getInstance().getWarehouseManager().getStock(warehouse),
                    NamedTextColor.BLACK
            ));

            double price = WarehousePlugin
                    .getInstance()
                    .getWorthManager()
                    .getWorth(
                            warehouse.getMaterial()
                    );

            sign.line(3, Component.text(
                    String.format("$%.2f", price),
                    NamedTextColor.YELLOW
            ));

            sign.update();
        }

        return true;
    }

    public boolean updateAllSign() {
        for( Warehouse warehouse : WarehousePlugin.getInstance().getWarehouseManager().warehouses.values() ){
            updateSign(warehouse);
        }
        return true;
    }
}
