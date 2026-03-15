package com.example.customexplosives;

import com.example.customexplosives.Items.ExplosionResistantChestplate;
import com.example.customexplosives.Items.TriplePickaxe;
import com.example.customexplosives.Items.WideShovel;
import com.example.customexplosives.TNTs.*;
import com.example.customexplosives.commands.GiveCustomItemCommand;
import com.example.customexplosives.commands.GiveCustomTNTCommand;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class CustomExplosives extends JavaPlugin implements Listener, TabCompleter {

    private static TNTManager tntManager;

    @Override
    public void onEnable() {

        String RESET = "\u001B[0m";
        String RED = "\u001B[31m";
        String YELLOW = "\u001B[33m";
        String GRAY = "\u001B[37m";
        String DARK_GREEN = "\u001B[32m";

        getLogger().info("");
        getLogger().info(RED + "   ____" + YELLOW + "    ____ ");
        getLogger().info(RED + "  /     " + YELLOW + "  |   ");
        getLogger().info(RED + " |      " + YELLOW + "  |____");
        getLogger().info(RED + " |      " + YELLOW + "  |    ");
        getLogger().info(RED + "  \\____ " + YELLOW + "  |____  ");
getLogger().info("");
        getLogger().info(GRAY + "  CustomExplosives v1.0");
        getLogger().info(DARK_GREEN + "  Plugin by Brukivka");

        getLogger().info("");
        getLogger().info("");
        tntManager = new TNTManager();
        registerTNTs();

        for (CustomTNT tnt : tntManager.getAllTNTs().values()) {
            if (tnt instanceof Listener listener) {
                getServer().getPluginManager().registerEvents(listener, this);
            }
        }

        getServer().getPluginManager().registerEvents(new TNTExplodeListener(tntManager, this), this);

        getServer().getPluginManager().registerEvents(new TriplePickaxe(this), this);
        getServer().getPluginManager().registerEvents(new WideShovel(this), this);
        getServer().getPluginManager().registerEvents(new ExplosionResistantChestplate(this), this);

        if (getCommand("givecustomtnt") != null) {
            getCommand("givecustomtnt").setExecutor(new GiveCustomTNTCommand(this));
            getCommand("givecustomtnt").setTabCompleter(this);
        }

        if (getCommand("givecustomitem") != null) {
            GiveCustomItemCommand cmd = new GiveCustomItemCommand(this);
            getCommand("givecustomitem").setExecutor(cmd);
            getCommand("givecustomitem").setTabCompleter(cmd);
        }

        getLogger().info(GRAY + "CustomExplosives enabled!" + RESET);
    }


    public static TNTManager getTNTManager() {
        return tntManager;
    }

    private void registerTNTs() {
        tntManager.registerTNT(new ArrowTNT(this));
        tntManager.registerTNT(new BlackHoleTNT(this));
        tntManager.registerTNT(new CascadeTNT(this));
        tntManager.registerTNT(new CobaltNuclearTNT(this));
        tntManager.registerTNT(new FireballStormTNT(this));
        tntManager.registerTNT(new HealingTNT(this));
        tntManager.registerTNT(new ImpactTNT(this));
        tntManager.registerTNT(new LaunchTNT(this));
        tntManager.registerTNT(new LavaTNT(this));
        tntManager.registerTNT(new LightningTNT(this));
        tntManager.registerTNT(new NatureTNT(this));
        tntManager.registerTNT(new NuclearTNT(this));
        tntManager.registerTNT(new RainTNT(this));
        tntManager.registerTNT(new ShockwaveTNT(this));
        tntManager.registerTNT(new SkyLineTNT(this));
        tntManager.registerTNT(new StarlightTNT(this));
        tntManager.registerTNT(new ThrowableTNT(this));
        tntManager.registerTNT(new VoidTNT(this));
        tntManager.registerTNT(new WaterTNT(this));
        tntManager.registerTNT(new TNTX(this));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("givecustomtnt")) {
            if (args.length == 1) {
                List<String> players = new ArrayList<>();
                for (Player player : Bukkit.getOnlinePlayers()) {
                    players.add(player.getName());
                }
                return players;
            } else if (args.length == 2) {
                String current = args[1].toLowerCase();
                List<String> suggestions = new ArrayList<>();
                for (String id : tntManager.getAllTNTs().keySet()) {
                    if (id.startsWith(current)) {
                        suggestions.add(id);
                    }
                }
                return suggestions;
            }
        }
        return null;
    }
}
