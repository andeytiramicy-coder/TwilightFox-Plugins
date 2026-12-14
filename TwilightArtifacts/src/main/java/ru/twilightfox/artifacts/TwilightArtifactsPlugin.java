package ru.twilightfox.artifacts;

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

public final class TwilightArtifactsPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private ArtifactFactory factory;
    private ArtifactListener listener;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        this.factory = new ArtifactFactory(this);
        this.listener = new ArtifactListener(this, factory);
        Bukkit.getPluginManager().registerEvents(listener, this);

        var cmd = Objects.requireNonNull(getCommand("artifact"));
        cmd.setExecutor(this);
        cmd.setTabCompleter(this);

        Bukkit.getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(listener::applyHeldPassives), 40L, 60L);
        getLogger().info("TwilightArtifacts включён.");
    }

    public ArtifactFactory getFactory() { return factory; }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("twilightartifacts.admin")) {
            sender.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            listener.rebuildPassiveCache();
            sender.sendMessage(Component.text("TwilightArtifacts перезагружен!", NamedTextColor.GREEN));
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("list")) {
            ConfigurationSection sec = getConfig().getConfigurationSection("artifacts");
            sender.sendMessage(Component.text("Доступные артефакты: " + (sec != null ? String.join(", ", sec.getKeys(false)) : "нет"), NamedTextColor.GOLD));
            return true;
        }
        if (args.length >= 3 && args[0].equalsIgnoreCase("give")) {
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(Component.text("Игрок не в сети.", NamedTextColor.RED));
                return true;
            }
            ItemStack item = factory.createArtifact(args[2]);
            if (item == null) {
                sender.sendMessage(Component.text("Неизвестный ID артефакта.", NamedTextColor.RED));
                return true;
            }
            target.getInventory().addItem(item);
            sender.sendMessage(Component.text("Артефакт " + args[2] + " выдан игроку " + target.getName(), NamedTextColor.GREEN));
            return true;
        }
        sender.sendMessage(Component.text("Использование: /artifact <give <игрок> <id>|list|reload>", NamedTextColor.YELLOW));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender s, @NotNull Command c, @NotNull String a, @NotNull String[] args) {
        if (args.length == 1) return List.of("give", "list", "reload");
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) return null;
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            var sec = getConfig().getConfigurationSection("artifacts");
            return sec != null ? List.copyOf(sec.getKeys(false)) : List.of();
        }
        return List.of();
    }
}
