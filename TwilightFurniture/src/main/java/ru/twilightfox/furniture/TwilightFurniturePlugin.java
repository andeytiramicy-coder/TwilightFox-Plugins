package ru.twilightfox.furniture;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.*;

public final class TwilightFurniturePlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private FurnitureManager manager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        this.manager = new FurnitureManager(this);
        manager.registerRecipes();

        Bukkit.getPluginManager().registerEvents(new FurnitureListener(this, manager), this);
        var cmd = Objects.requireNonNull(getCommand("furniture"));
        cmd.setExecutor(this);
        cmd.setTabCompleter(this);
        getLogger().info("TwilightFurniture включён.");
    }

    @Override
    public void onDisable() {
        if (manager != null) manager.unregisterRecipes();
    }

    public FurnitureManager getManager() { return manager; }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("twilightfurniture.admin")) {
            sender.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            manager.unregisterRecipes();
            manager.registerRecipes();
            sender.sendMessage(Component.text("TwilightFurniture перезагружен!", NamedTextColor.GREEN));
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("list")) {
            ConfigurationSection sec = getConfig().getConfigurationSection("furniture");
            sender.sendMessage(Component.text("Доступная мебель: " + (sec != null ? String.join(", ", sec.getKeys(false)) : "нет"), NamedTextColor.GOLD));
            return true;
        }
        if (args.length >= 3 && args[0].equalsIgnoreCase("give")) {
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(Component.text("Игрок не в сети.", NamedTextColor.RED));
                return true;
            }
            ItemStack item = manager.createFurnitureItem(args[2]);
            if (item == null) {
                sender.sendMessage(Component.text("Неизвестный ID мебели.", NamedTextColor.RED));
                return true;
            }
            target.getInventory().addItem(item);
            sender.sendMessage(Component.text("Мебель " + args[2] + " выдана игроку " + target.getName(), NamedTextColor.GREEN));
            return true;
        }
        sender.sendMessage(Component.text("Использование: /furniture <give <игрок> <id>|list|reload>", NamedTextColor.YELLOW));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender s, @NotNull Command c, @NotNull String a, @NotNull String[] args) {
        if (args.length == 1) return List.of("give", "list", "reload");
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) return null;
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            var sec = getConfig().getConfigurationSection("furniture");
            return sec != null ? List.copyOf(sec.getKeys(false)) : List.of();
        }
        return List.of();
    }
}
