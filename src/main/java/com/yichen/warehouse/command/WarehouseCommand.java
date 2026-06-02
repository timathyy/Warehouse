package com.yichen.warehouse.command;

import com.yichen.warehouse.WarehousePlugin;
import com.yichen.warehouse.model.Warehouse;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WarehouseCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Player only.");
            return true;
        }

        if(args.length == 2
                && args[0].equalsIgnoreCase("worth")) {
            return handleWorth(player, Material.matchMaterial(args[1]));
        }

        if(args.length == 1
                && args[0].equalsIgnoreCase("bind")) {
            return handleBind(player);
        }

        if(args.length == 1
                && args[0].equalsIgnoreCase("money")) {
            return handleMoney(player);
        }

        if(args.length == 1
                && args[0].equalsIgnoreCase("del")) {
            return handleDel(player);
        }

        if(args.length == 1
                && args[0].equalsIgnoreCase("update")) {
            return handleUpdate(player);
        }

        if(args.length == 2
                && args[0].equalsIgnoreCase("create")) {
            return handleCreate(player, Material.matchMaterial(args[1]));
        }

        player.sendMessage("Unknown command, try /warehouse help");
        return true;
    }

    private boolean handleCreate(Player player, Material material){
        if(!player.hasPermission("warehouse")) {
            return true;
        }

        if (material == null) {
            player.sendMessage("Invalid material.");
            return true;
        }

        //获取玩家看的方块
        Block block =
                player.getTargetBlockExact(5);

        if (block == null) {
            player.sendMessage(
                    "Look at a sign."
            );
            return true;
        }

        if (!(block.getState() instanceof Sign sign)) {
            player.sendMessage(
                    "Target must be a sign."
            );
            return true;
        }

        //创建仓库
        Warehouse warehouse =
                new Warehouse(
                        sign.getLocation(),
                        material
                );

        WarehousePlugin.getInstance()
                .getWarehouseManager()
                .addWarehouse(warehouse);
        WarehousePlugin.getInstance()
                .getWarehouseManager()
                .saveWarehouse(warehouse);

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
                0,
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

        //返回消息
        player.sendMessage(
                "Warehouse created."
        );

        player.playSound(
                player.getLocation(),
                Sound.ENTITY_EXPERIENCE_ORB_PICKUP,
                1.0f,
                1.0f
        );

        return true;
    }

    private boolean handleBind(Player player) {
        if(!player.hasPermission("warehouse")) {
            return true;
        }

        Block block =
                player.getTargetBlockExact(5);

        if(block == null) {

            player.sendMessage(
                    "Look at sign or chest."
            );

            return true;
        }

        if(block.getState() instanceof Sign) {

            Warehouse warehouse =
                    WarehousePlugin
                            .getInstance()
                            .getWarehouseManager()
                            .getWarehouseBySign(
                                    block.getLocation()
                            );

            if(warehouse == null) {

                player.sendMessage(
                        "Not a warehouse sign."
                );

                return true;
            }

            WarehousePlugin
                    .getInstance()
                    .getBindManager()
                    .setSelectedWarehouse(
                            player,
                            block.getLocation()
                    );

            player.sendMessage(
                    "Warehouse selected."
            );

            player.playSound(
                    player.getLocation(),
                    Sound.ENTITY_EXPERIENCE_ORB_PICKUP,
                    1.0f,
                    1.0f
            );

            return true;
        }

        if(block.getState() instanceof Chest) {

            Location warehouseLoc =
                    WarehousePlugin
                            .getInstance()
                            .getBindManager()
                            .getSelectedWarehouse(
                                    player
                            );

            if(warehouseLoc == null) {

                player.sendMessage(
                        "Select warehouse first."
                );

                return true;
            }

            Warehouse warehouse =
                    WarehousePlugin
                            .getInstance()
                            .getWarehouseManager()
                            .getWarehouseBySign(
                                    warehouseLoc
                            );

            warehouse.addChest(
                    block.getLocation()
            );
            WarehousePlugin
                    .getInstance()
                    .getWarehouseManager()
                    .saveWarehouse(
                            warehouse
                    );

            player.sendMessage(
                    "Chest bound."
            );

            player.playSound(
                    player.getLocation(),
                    Sound.ENTITY_EXPERIENCE_ORB_PICKUP,
                    1.0f,
                    1.0f
            );

            WarehousePlugin
                    .getInstance()
                    .getBindManager()
                    .clear(player);

            WarehousePlugin.getInstance()
                    .getWarehouseManager()
                    .updateSign(warehouse);

            return true;
        }

        player.sendMessage(
                "Look at sign or chest."
        );

        return true;
    }

    private boolean handleMoney(Player player){
        double balance =
                WarehousePlugin
                        .getInstance()
                        .getEconomyManager()
                        .getEconomy()
                        .getBalance(player);

        player.sendMessage(
                "Balance: "
                        + balance
        );

        return true;
    }

    private boolean handleWorth(Player player, Material material){
        if(material == null) {
            player.sendMessage(
                    "Invalid material."
            );
            return true;
        }

        double price =
                WarehousePlugin
                        .getInstance()
                        .getWorthManager()
                        .getWorth(material);

        player.sendMessage(
                "Worth: " + price
        );

        return true;
    }

    private boolean handleDel(Player player) {
        if(!player.hasPermission("warehouse")) {
            return true;
        }

        //获取玩家看的方块
        Block block =
                player.getTargetBlockExact(5);

        if (block == null) {
            player.sendMessage(
                    "Look at a sign."
            );
            return true;
        }

        if (!(block.getState() instanceof Sign sign)) {
            player.sendMessage(
                    "Target must be a sign."
            );
            return true;
        }

        if( WarehousePlugin.getInstance()
                .getWarehouseManager()
                .getWarehouseBySign(sign.getLocation()) == null) {
            player.sendMessage("No binding warehouse found!");
            return true;
        }

        WarehousePlugin.getInstance()
                .getWarehouseManager()
                .deleteWarehouse(sign.getLocation());

        player.sendMessage("Warehouse deleted!");

        player.playSound(
                player.getLocation(),
                Sound.ENTITY_EXPERIENCE_ORB_PICKUP,
                1.0f,
                1.0f
        );

        return true;
    }

    private boolean handleUpdate(Player player) {
        if(!player.hasPermission("warehouse")) {
            return true;
        }

        WarehousePlugin.getInstance()
                .getWarehouseManager()
                .updateAllSign();

        player.sendMessage("Warehouses updated!");

        player.playSound(
                player.getLocation(),
                Sound.ENTITY_EXPERIENCE_ORB_PICKUP,
                1.0f,
                1.0f
        );

        return true;
    }
}
