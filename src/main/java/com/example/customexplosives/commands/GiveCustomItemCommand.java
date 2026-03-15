package com.example.customexplosives.commands;

import com.example.customexplosives.Items.TriplePickaxe;
import com.example.customexplosives.Items.WideShovel;
import com.example.customexplosives.Items.ExplosionResistantChestplate;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GiveCustomItemCommand implements CommandExecutor, TabCompleter {

    private final JavaPlugin plugin;

    public GiveCustomItemCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("customitem.give")) {
            sender.sendMessage(ChatColor.RED + "У вас немає прав!");
            return true;
        }

        if (args.length < 2 || args.length > 3) {
            sender.sendMessage(ChatColor.RED + "Використання: /givecustomitem <гравець> <предмет> [кількість]");
            sender.sendMessage(ChatColor.RED + "Доступні предмети: triplepickaxe, shovel6x1x6, explosionchest20, explosionchest40, explosionchest70, explosionchest90, explosionchest100");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Гравця не знайдено.");
            return true;
        }

        String itemName = args[1].toLowerCase();
        int amount = 1;

        if (args.length == 3) {
            try {
                amount = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Кількість має бути числом.");
                return true;
            }
        }

        ItemStack item;

        switch (itemName) {
            case "triplepickaxe" -> {
                TriplePickaxe triplePickaxe = new TriplePickaxe(plugin);
                item = triplePickaxe.createTriplePickaxe();
            }
            case "shovel6x1x6" -> {
                WideShovel shovel = new WideShovel(plugin);
                item = shovel.createWideShovel();
            }
            case "explosionchest20", "explosionchest40", "explosionchest70", "explosionchest90", "explosionchest100" -> {
                double protection = switch (itemName) {
                    case "explosionchest20" -> 0.2;
                    case "explosionchest40" -> 0.4;
                    case "explosionchest70" -> 0.7;
                    case "explosionchest90" -> 0.9;
                    case "explosionchest100" -> 1.0;
                    default -> 0;
                };
                ExplosionResistantChestplate chest = new ExplosionResistantChestplate(plugin);
                item = chest.createChestplate(protection);

                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    int percent = (int) (protection * 100);
                    String currentName = meta.hasDisplayName() ? meta.getDisplayName() : "Explosion Chestplate";
                    meta.setDisplayName(currentName + " " + percent + "%");
                    item.setItemMeta(meta);
                }
            }
            default -> {
                sender.sendMessage(ChatColor.RED + "Невідомий предмет: " + itemName);
                return true;
            }
        }

        item.setAmount(amount);
        target.getInventory().addItem(item);

        sender.sendMessage(ChatColor.GREEN + "Видано " + amount + " " + itemName + " для " + target.getName() + ".");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("customitem.give")) return null;

        if (args.length == 1) {
            List<String> names = new ArrayList<>();
            for (Player player : Bukkit.getOnlinePlayers()) {
                names.add(player.getName());
            }
            return names;
        }

        if (args.length == 2) {
            return Arrays.asList(
                    "triplepickaxe", "shovel6x1x6",
                    "explosionchest20", "explosionchest40", "explosionchest70",
                    "explosionchest90", "explosionchest100"
            );
        }

        if (args.length == 3) {
            return Arrays.asList("1", "8", "16", "32", "64");
        }

        return null;
    }
}
