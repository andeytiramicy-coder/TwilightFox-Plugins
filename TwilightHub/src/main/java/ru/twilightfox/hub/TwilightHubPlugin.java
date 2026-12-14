package ru.twilightfox.hub;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.*;

public final class TwilightHubPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private HubGuiManager guiManager;
    private HubListener hubListener;
    private LuckPermsSetupManager lpManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        HandlerList.unregisterAll(this);
        this.lpManager = new LuckPermsSetupManager(this);
        this.guiManager = new HubGuiManager(this);
        this.hubListener = new HubListener(this, guiManager);
        Bukkit.getPluginManager().registerEvents(hubListener, this);

        for (String name : List.of("menu", "recipes", "twilighthub")) {
            var cmd = getCommand(name);
            if (cmd != null) {
                cmd.setExecutor(this);
                cmd.setTabCompleter(this);
            }
        }
        getLogger().info("TwilightHub включён.");
    }

    @Override
    public void onDisable() {
        HandlerList.unregisterAll(this);
        this.hubListener = null;
    }

    public HubGuiManager getGuiManager() {
        return guiManager;
    }

    public LuckPermsSetupManager getLpManager() {
        return lpManager;
    }

    private void handleReload(@NotNull CommandSender sender) {
        if (!sender.hasPermission("twilighthub.admin")) {
            sender.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
            return;
        }
        reloadConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();
        this.lpManager = new LuckPermsSetupManager(this);
        this.guiManager = new HubGuiManager(this);
        HandlerList.unregisterAll(this);
        this.hubListener = new HubListener(this, guiManager);
        Bukkit.getPluginManager().registerEvents(hubListener, this);
        sender.sendMessage(Component.text("TwilightHub перезагружен!", NamedTextColor.GREEN));
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        String c = cmd.getName().toLowerCase(Locale.ROOT);
        if (c.equals("twilighthub")) {
            if (!sender.hasPermission("twilighthub.admin")) {
                sender.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
                return true;
            }
            if (args.length > 0) {
                String sub = args[0].toLowerCase(Locale.ROOT);
                if (sub.equals("reload")) {
                    handleReload(sender);
                    return true;
                }
                if (sub.equals("lpapply")) {
                    lpManager.applyToLuckPerms(sender);
                    return true;
                }
                if (sub.equals("lpexport")) {
                    lpManager.exportScript(sender);
                    return true;
                }
            }
            sender.sendMessage(Component.text("Использование: /twilighthub <reload|lpapply|lpexport>", NamedTextColor.YELLOW));
            return true;
        }
        if (c.equals("recipes") && sender instanceof Player p) {
            guiManager.openRecipesMenu(p);
            return true;
        }
        if (c.equals("menu")) {
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                handleReload(sender);
                return true;
            }
            if (sender instanceof Player p) {
                if (args.length > 0 && args[0].equalsIgnoreCase("compass")) {
                    guiManager.giveCompass(p, true);
                    p.sendMessage(Component.text("✦ Компас Сумерек выдан!", NamedTextColor.GOLD));
                    return true;
                }
                guiManager.openMainMenu(p);
            }
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender s, @NotNull Command cmd, @NotNull String a, @NotNull String[] args) {
        String c = cmd.getName().toLowerCase(Locale.ROOT);
        if (c.equals("twilighthub") && args.length == 1) {
            return s.hasPermission("twilighthub.admin") ? List.of("reload", "lpapply", "lpexport") : List.of();
        }
        if (c.equals("menu") && args.length == 1) {
            return s.hasPermission("twilighthub.admin") ? List.of("compass", "reload") : List.of("compass");
        }
        return List.of();
    }
}
