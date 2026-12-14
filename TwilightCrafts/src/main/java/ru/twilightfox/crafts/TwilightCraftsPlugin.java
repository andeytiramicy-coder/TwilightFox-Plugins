package ru.twilightfox.crafts;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.*;

public final class TwilightCraftsPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private CustomRecipeManager recipeManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        this.recipeManager = new CustomRecipeManager(this);
        recipeManager.registerAll();

        Bukkit.getPluginManager().registerEvents(new CraftItemListener(this, recipeManager), this);
        var cmd = Objects.requireNonNull(getCommand("twcrafts"));
        cmd.setExecutor(this);
        cmd.setTabCompleter(this);
        getLogger().info("TwilightCrafts включён.");
    }

    @Override
    public void onDisable() {
        if (recipeManager != null) recipeManager.unregisterAll();
    }

    public CustomRecipeManager getRecipeManager() { return recipeManager; }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("twilightcrafts.admin")) {
            sender.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            recipeManager.unregisterAll();
            recipeManager.registerAll();
            sender.sendMessage(Component.text("TwilightCrafts перезагружен!", NamedTextColor.GREEN));
            return true;
        }
        if (args.length >= 2 && args[0].equalsIgnoreCase("give") && sender instanceof Player p) {
            ItemStack item = switch (args[1].toLowerCase(Locale.ROOT)) {
                case "frame" -> recipeManager.createInvisFrame(false, 1);
                case "glow_frame" -> recipeManager.createInvisFrame(true, 1);
                case "light" -> recipeManager.createLightBlock(8);
                case "crystal" -> recipeManager.createRaceCrystal();
                default -> null;
            };
            if (item == null) {
                sender.sendMessage(Component.text("Доступно: frame, glow_frame, light, crystal", NamedTextColor.RED));
                return true;
            }
            p.getInventory().addItem(item);
            sender.sendMessage(Component.text("Выдан предмет: " + args[1], NamedTextColor.GREEN));
            return true;
        }
        sender.sendMessage(Component.text("Использование: /twcrafts <reload|give <frame|glow_frame|light|crystal>>", NamedTextColor.YELLOW));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender s, @NotNull Command c, @NotNull String a, @NotNull String[] args) {
        if (!s.hasPermission("twilightcrafts.admin")) return List.of();
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            return List.of("reload", "give").stream().filter(it -> it.startsWith(prefix)).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            String prefix = args[1].toLowerCase(Locale.ROOT);
            return List.of("frame", "glow_frame", "light", "crystal").stream().filter(it -> it.startsWith(prefix)).toList();
        }
        return List.of();
    }
}
