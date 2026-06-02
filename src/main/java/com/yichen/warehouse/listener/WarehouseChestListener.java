package com.yichen.warehouse.listener;

import com.yichen.warehouse.model.Warehouse;
import com.yichen.warehouse.WarehousePlugin;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.block.Chest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.DoubleChestInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class WarehouseChestListener implements Listener {

    /**
     * 判断一个坐标是否为仓库绑定箱子
     */
    private boolean isWarehouseChest(
            Location location
    ) {

        for(Warehouse warehouse :
                WarehousePlugin
                        .getInstance()
                        .getWarehouseManager()
                        .getWarehouses()) {

            if(warehouse
                    .getChests()
                    .contains(location)) {

                return true;
            }
        }

        return false;
    }

    /**
     * 从 InventoryHolder 获取箱子坐标
     */
    private Location getChestLocation(
            InventoryHolder holder
    ) {

        if(holder instanceof Chest chest) {
            return chest.getLocation();
        }

        return null;
    }

    /**
     * 从 Inventory 获取箱子坐标
     */
    private Location getChestLocation(
            Inventory inventory
    ) {

        InventoryHolder holder =
                inventory.getHolder();

        if(holder instanceof Chest chest) {
            return chest.getLocation();
        }

        if(inventory instanceof DoubleChestInventory doubleChestInventory) {

            InventoryHolder left =
                    doubleChestInventory
                            .getLeftSide()
                            .getHolder();

            if(left instanceof Chest chest) {
                return chest.getLocation();
            }

            InventoryHolder right =
                    doubleChestInventory
                            .getRightSide()
                            .getHolder();

            if(right instanceof Chest chest) {
                return chest.getLocation();
            }
        }

        return null;
    }

    /**
     * 打开仓库箱子时显示提示
     */
    @EventHandler
    public void onInventoryOpen(
            InventoryOpenEvent event
    ) {

        Location location =
                getChestLocation(
                        event.getInventory()
                );

        if(location == null) {
            return;
        }

        if(!isWarehouseChest(location)) {
            return;
        }

        event.getPlayer()
                .sendActionBar(
                        Component.text(
                                "This chest is managed by Warehouse."
                        )
                );
    }

    /**
     * 禁止点击箱子内容
     */
    @EventHandler
    public void onInventoryClick(
            InventoryClickEvent event
    ) {

        Location location =
                getChestLocation(
                        event.getInventory()
                );

        if(location == null) {
            return;
        }

        if(!isWarehouseChest(location)) {
            return;
        }

        event.setCancelled(true);
    }

    /**
     * 禁止拖动物品
     */
    @EventHandler
    public void onInventoryDrag(
            InventoryDragEvent event
    ) {

        Location location =
                getChestLocation(
                        event.getInventory()
                );

        if(location == null) {
            return;
        }

        if(!isWarehouseChest(location)) {
            return;
        }

        event.setCancelled(true);
    }

    /**
     * 禁止漏斗输入输出
     */
    @EventHandler
    public void onMoveItem(
            InventoryMoveItemEvent event
    ) {

        Location source =
                getChestLocation(
                        event.getSource()
                );

        Location destination =
                getChestLocation(
                        event.getDestination()
                );

        if(source != null
                && isWarehouseChest(source)) {

            event.setCancelled(true);
            return;
        }

        if(destination != null
                && isWarehouseChest(destination)) {

            event.setCancelled(true);
        }
    }
}