package com.yichen.warehouse.command;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;

public class WarehouseTabCompleter
        implements TabCompleter {

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {

        List<String> result =
                new ArrayList<>();

        // /warehouse <tab>

        if(args.length == 1) {

            result.add("create");
            result.add("bind");
            result.add("del");
            result.add("update");
            result.add("worth");
            result.add("money");

            return partialMatch(
                    args[0],
                    result
            );
        }

        // /warehouse create <tab>

        if(args.length == 2
                && args[0].equalsIgnoreCase("create")) {

            for(Material material :
                    Material.values()) {

                if(material.isItem()) {

                    result.add(
                            material.name()
                                    .toLowerCase()
                    );
                }
            }

            return partialMatch(
                    args[1],
                    result
            );
        }

        // /warehouse worth <tab>

        if(args.length == 2
                && args[0].equalsIgnoreCase("worth")) {

            for(Material material :
                    Material.values()) {

                if(material.isItem()) {

                    result.add(
                            material.name()
                                    .toLowerCase()
                    );
                }
            }

            return partialMatch(
                    args[1],
                    result
            );
        }

        return List.of();
    }

    private List<String> partialMatch(
            String input,
            List<String> candidates
    ) {

        List<String> result =
                new ArrayList<>();

        String lower =
                input.toLowerCase();

        for(String candidate :
                candidates) {

            if(candidate
                    .toLowerCase()
                    .startsWith(lower)) {

                result.add(candidate);
            }
        }

        return result;
    }
}