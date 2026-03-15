package com.example.customexplosives.commands;

import com.example.customexplosives.CustomExplosives;
import com.example.customexplosives.TNTs.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GiveCustomTNTCommand implements CommandExecutor, TabCompleter {

    private final CustomExplosives plugin;

    public GiveCustomTNTCommand(CustomExplosives plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("customtnt.give")) {
            sender.sendMessage(ChatColor.RED + "У вас немає прав!");
            return true;
        }

        if (args.length < 2 || args.length > 3) {
            sender.sendMessage(ChatColor.RED + "Використання: /givecustomtnt <гравець> <тип> [кількість]");
            sender.sendMessage(ChatColor.RED + "Доступні TNT: cobaltnuclear, tntx, launch, impact, blackhole, fireballstorm, throwable, void, starlight, skyline, nature, healing, lightning, rain, nuclear, shockwave, arrow, cascade, water, lava");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Гравця не знайдено.");
            return true;
        }

        String type = args[1].toLowerCase();
        int amount = 1;

        if (args.length == 3) {
            try {
                amount = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Кількість має бути числом.");
                return true;
            }
        }

        ItemStack tntItem;

        switch (type) {
            case "cobaltnuclear" -> tntItem = new CobaltNuclearTNT(plugin).getItem();
            case "tntx" -> tntItem = new TNTX(plugin).getItem();
            case "launch" -> tntItem = new LaunchTNT(plugin).getItem();
            case "impact" -> tntItem = new ImpactTNT(plugin).getItem();
            case "blackhole" -> tntItem = new BlackHoleTNT(plugin).getItem();
            case "fireballstorm" -> tntItem = new FireballStormTNT(plugin).getItem();
            case "throwable" -> tntItem = new ThrowableTNT(plugin).getItem();
            case "void" -> tntItem = new VoidTNT(plugin).getItem();
            case "starlight" -> tntItem = new StarlightTNT(plugin).getItem();
            case "skyline" -> tntItem = new SkyLineTNT(plugin).getItem();
            case "nature" -> tntItem = new NatureTNT(plugin).getItem();
            case "healing" -> tntItem = new HealingTNT(plugin).getItem();
            case "lightning" -> tntItem = new LightningTNT(plugin).getItem();
            case "rain" -> tntItem = new RainTNT(plugin).getItem();
            case "nuclear" -> tntItem = new NuclearTNT(plugin).getItem();
            case "shockwave" -> tntItem = new ShockwaveTNT(plugin).getItem();
            case "arrow" -> tntItem = new ArrowTNT(plugin).getItem();
            case "cascade" -> tntItem = new CascadeTNT(plugin).getItem();
            case "water" -> tntItem = new WaterTNT(plugin).getItem();
            case "lava" -> tntItem = new LavaTNT(plugin).getItem();
            default -> {
                sender.sendMessage(ChatColor.RED + "Невідомий тип TNT: " + type);
                return true;
            }
        }

        tntItem.setAmount(amount);
        target.getInventory().addItem(tntItem);

        sender.sendMessage(ChatColor.GREEN + "Видано " + amount + " " + type + " TNT для " + target.getName() + ".");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("customtnt.give")) return null;

        if (args.length == 1) {
            List<String> names = new ArrayList<>();
            for (Player player : Bukkit.getOnlinePlayers()) {
                names.add(player.getName());
            }
            return names;
        }

        if (args.length == 2) {
            return Arrays.asList(
                    "cobaltnuclear", "tntx", "launch", "impact", "blackhole",
                    "fireballstorm", "throwable", "void", "starlight", "skyline",
                    "nature", "healing", "lightning", "rain", "nuclear",
                    "shockwave", "arrow", "cascade", "water", "lava"
            );
        }

        if (args.length == 3) {
            return Arrays.asList("1", "8", "16", "32", "64");
        }

        return null;
    }
}
