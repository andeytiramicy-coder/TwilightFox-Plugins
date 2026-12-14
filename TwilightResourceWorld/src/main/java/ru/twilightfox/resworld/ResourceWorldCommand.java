package ru.twilightfox.resworld;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.*;

public final class ResourceWorldCommand implements CommandExecutor, TabCompleter {

    private final TwilightResourceWorldPlugin plugin;
    private final ResourceWorldManager manager;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public ResourceWorldCommand(TwilightResourceWorldPlugin plugin, ResourceWorldManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        String c = cmd.getName().toLowerCase(Locale.ROOT);
        if (c.equals("resource") || c.equals("rtp")) {
            if (!(sender instanceof Player p)) {
                sender.sendMessage(Component.text("Эта команда доступна только игрокам.", NamedTextColor.RED));
                return true;
            }
            if (!p.hasPermission("twilightresworld.use")) {
                p.sendMessage(Component.text("Нет прав на телепортацию в ресурсный мир.", NamedTextColor.RED));
                return true;
            }
            long now = System.currentTimeMillis();
            long cdMs = Math.max(0, plugin.getConfig().getInt("rtp-cooldown-seconds", 30)) * 1000L;
            long left = cooldowns.getOrDefault(p.getUniqueId(), 0L) - now;
            if (left > 0 && !p.hasPermission("twilightresworld.admin")) {
                p.sendMessage(Component.text("⏳ Подождите " + ((left / 1000) + 1) + " сек. перед телепортацией.", NamedTextColor.RED));
                return true;
            }
            if (manager.teleportRandomSafe(p)) {
                cooldowns.put(p.getUniqueId(), now + cdMs);
            }
            return true;
        }

        if (c.equals("resworld")) {
            if (!sender.hasPermission("twilightresworld.admin")) {
                sender.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
                return true;
            }
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                plugin.reloadConfig();
                manager.ensureWorldLoaded();
                sender.sendMessage(Component.text("TwilightResourceWorld перезагружен!", NamedTextColor.GREEN));
                return true;
            }
            if (args.length > 0 && args[0].equalsIgnoreCase("reset")) {
                sender.sendMessage(Component.text("⏳ Выполняется вайп и пересоздание ресурсного мира...", NamedTextColor.YELLOW));
                manager.resetResourceWorld(sender instanceof Player p ? p : null);
                return true;
            }
            if (args.length > 0 && args[0].equalsIgnoreCase("info")) {
                World rw = Bukkit.getWorld(manager.getWorldName());
                int playersCount = rw != null ? rw.getPlayers().size() : 0;
                int size = plugin.getConfig().getInt("border-size", 10000);
                sender.sendMessage(Component.text("Мир: " + manager.getWorldName()
                        + " | Статус: " + (rw != null ? "загружен" : "выгружен")
                        + " | Игроков: " + playersCount
                        + " | Граница: " + size + "x" + size, NamedTextColor.GOLD));
                return true;
            }
            sender.sendMessage(Component.text("Использование: /resworld <reset|info|reload>", NamedTextColor.YELLOW));
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender s, @NotNull Command c, @NotNull String a, @NotNull String[] args) {
        if (c.getName().equalsIgnoreCase("resworld") && args.length == 1 && s.hasPermission("twilightresworld.admin")) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            return List.of("reset", "info", "reload").stream().filter(it -> it.startsWith(prefix)).toList();
        }
        return List.of();
    }
}
