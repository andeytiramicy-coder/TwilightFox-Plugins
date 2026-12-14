package ru.twilightfox.races;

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

public final class TwilightRacesPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private RaceManager raceManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        HandlerList.unregisterAll(this);
        this.raceManager = new RaceManager(this);
        var pm = Bukkit.getPluginManager();
        pm.registerEvents(new RaceGuiListener(this, raceManager), this);
        pm.registerEvents(new RaceAbilityListener(this, raceManager), this);

        var cmd = Objects.requireNonNull(getCommand("race"));
        cmd.setExecutor(this);
        cmd.setTabCompleter(this);

        Bukkit.getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(raceManager::applyPassives), 40L, 100L);
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> raceManager.flushIfDirty(), 600L, 600L);
        getLogger().info("TwilightRaces включён.");
    }

    @Override
    public void onDisable() {
        HandlerList.unregisterAll(this);
        if (raceManager != null) raceManager.saveData();
    }

    public RaceManager getRaceManager() { return raceManager; }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("twilightraces.admin")) {
                sender.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
                return true;
            }
            reloadConfig();
            raceManager.rebuildPassivesCache();
            Bukkit.getOnlinePlayers().forEach(raceManager::applyPassives);
            sender.sendMessage(Component.text("TwilightRaces перезагружен!", NamedTextColor.GREEN));
            return true;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("gui")) {
            if (!sender.hasPermission("twilightraces.admin")) {
                sender.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
                return true;
            }
            Player target = args.length >= 2 ? Bukkit.getPlayerExact(args[1]) : (sender instanceof Player p ? p : null);
            if (target == null) {
                sender.sendMessage(Component.text("Игрок не в сети.", NamedTextColor.RED));
                return true;
            }
            raceManager.openRaceGui(target);
            return true;
        }
        if (sender instanceof Player p) {
            if (args.length > 0 && args[0].equalsIgnoreCase("info")) {
                String r = raceManager.getPlayerRace(p.getUniqueId());
                int lvl = raceManager.getPlayerLevel(p.getUniqueId());
                int xp = raceManager.getPlayerXp(p.getUniqueId());
                p.sendMessage(Component.text("Ваша раса: " + (r != null ? raceManager.getRaceDisplayName(r) : "не выбрана") + " | Уровень: " + lvl + " (" + xp + " XP)", NamedTextColor.GOLD));
                return true;
            }
            if (!raceManager.hasRace(p.getUniqueId()) || p.hasPermission("twilightraces.admin")) {
                raceManager.openRaceGui(p);
            } else {
                p.sendMessage(Component.text("Для смены расы используйте Кристалл смены расы!", NamedTextColor.YELLOW));
            }
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender s, @NotNull Command c, @NotNull String a, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> subs = s.hasPermission("twilightraces.admin") ? List.of("gui", "info", "reload") : List.of("info");
            String prefix = args[0].toLowerCase(Locale.ROOT);
            return subs.stream().filter(it -> it.startsWith(prefix)).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("gui") && s.hasPermission("twilightraces.admin")) {
            String prefix = args[1].toLowerCase(Locale.ROOT);
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
                    .toList();
        }
        return List.of();
    }
}
