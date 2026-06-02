package com.yichen.warehouse.listener;

import com.yichen.warehouse.WarehousePlugin;
import com.yichen.warehouse.model.Warehouse;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.block.Sign;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class WarehouseListener implements Listener {
    @EventHandler
    public void onClick(
            PlayerInteractEvent event
    ) {

        if(event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if(event.getClickedBlock() == null) {
            return;
        }

        if(!(event.getClickedBlock()
                .getState()
                instanceof Sign sign)) {
            return;
        }

        Warehouse warehouse =
                WarehousePlugin
                        .getInstance()
                        .getWarehouseManager()
                        .getWarehouseBySign(
                                sign.getLocation()
                        );

        if(warehouse == null) {
            return;
        }

        event.setCancelled(true);

        Player player = event.getPlayer();

        Action action = event.getAction();

        // 左键购买

        if(action == Action.LEFT_CLICK_BLOCK) {

            if(player.isSneaking()) {

                // Shift + 左键
                buyMaterial(
                        event,
                        warehouse,
                        warehouse.getMaterial()
                                .getMaxStackSize()
                );

            } else {

                // 普通左键
                buyMaterial(
                        event,
                        warehouse,
                        1
                );

            }
        }

        // 右键出售

        if(action == Action.RIGHT_CLICK_BLOCK) {

            if(player.isSneaking()) {

                ItemStack handItem =
                        player.getInventory()
                                .getItemInMainHand();

                sellMaterial(
                        event,
                        warehouse,
                        handItem.getAmount()
                );

            } else {

                sellMaterial(
                        event,
                        warehouse,
                        1
                );

            }
        }
    }

    private void buyMaterial(PlayerInteractEvent event, Warehouse warehouse, int amount){
        double price =
                WarehousePlugin
                        .getInstance()
                        .getWorthManager()
                        .getWorth(
                                warehouse.getMaterial()
                        );

        Economy economy =
                WarehousePlugin
                        .getInstance()
                        .getEconomyManager()
                        .getEconomy();

        if(economy.getBalance(event.getPlayer()) < price * amount) {
            event.getPlayer()
                    .sendMessage(
                            "Not enough money."
                    );
            return;
        }

        int stock = WarehousePlugin
                .getInstance()
                .getWarehouseManager()
                .getStock(warehouse);

        Player player = event.getPlayer();

        if(stock < amount) {
            player.sendMessage(String.format("Out of stock! $d remaining.", stock));
            return;
        }

        // todo: 检查玩家背包空间是否足够

        economy.withdrawPlayer(
                player,
                price * amount
        );

        player.getInventory()
                .addItem(
                        new ItemStack(
                                warehouse.getMaterial(),
                                amount
                        )
                );

        WarehousePlugin
                .getInstance()
                .getWarehouseManager()
                .removeItems(warehouse, amount);

        player.sendMessage(String.format("Successfully purchased %d diamond, costing $%.2f", amount, price * amount));

        WarehousePlugin.getInstance()
                .getWarehouseManager()
                .updateSign(warehouse);

        player.playSound(
                player.getLocation(),
                Sound.BLOCK_NOTE_BLOCK_PLING,
                1.0f,
                1.2f
        );
    }

    private void sellMaterial(PlayerInteractEvent event,Warehouse warehouse, int amount){

        Player player = event.getPlayer();

        // 获取主手物品
        ItemStack handItem =
                player.getInventory()
                        .getItemInMainHand();

        Material handMaterial =
                handItem.getType();

        if(handMaterial != warehouse.getMaterial()) {
            player.sendMessage(
                    "Hold the materials you wanna sell!"
            );
            return;
        }

        // 检查玩家手上数量是否足够

        if(handItem.getAmount() < amount) {
            player.sendMessage(
                    "Not enough items!"
            );
            return;
        }

        double price =
                WarehousePlugin
                        .getInstance()
                        .getWorthManager()
                        .getWorth(
                                warehouse.getMaterial()
                        );

        Economy economy =
                WarehousePlugin
                        .getInstance()
                        .getEconomyManager()
                        .getEconomy();

        // 检测仓库是否有足够空间

        int freeSpace =
                WarehousePlugin
                        .getInstance()
                        .getWarehouseManager()
                        .getFreeSpace(
                                warehouse
                        );

        if(freeSpace < amount) {
            player.sendMessage(
                    "Warehouse is full!"
            );
            return;
        }

        economy.depositPlayer(
                player,
                price * amount
        );

        // 扣除主手物品

        if(handItem.getAmount() == amount) {
            player.getInventory()
                    .setItemInMainHand(null);
        } else {
            handItem.setAmount(
                    handItem.getAmount()
                            - amount
            );
        }

        WarehousePlugin
                .getInstance()
                .getWarehouseManager()
                .addItems(
                        warehouse,
                        amount
                );

        player.sendMessage(
                "Sold "
                        + amount
                        + " "
                        + warehouse.getMaterial()
                        + " for $"
                        + (price * amount)
        );

        WarehousePlugin.getInstance()
                .getWarehouseManager()
                .updateSign(warehouse);

        player.playSound(
                player.getLocation(),
                Sound.BLOCK_NOTE_BLOCK_PLING,
                1.0f,
                1.2f
        );
    }
}