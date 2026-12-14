package ru.twilightfox.events;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class EventCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("start", "stop", "setkoth", "info", "reload");
    private final TwilightEventsPlugin plugin;

    public EventCommand(TwilightEventsPlugin plugin, EventManager events) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("twilightevents.admin")) {
            sender.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
            return true;
        }

        EventManager events = plugin.getEventManager();
        if (args.length == 0) {
            sender.sendMessage(Component.text("Использование: /" + label + " <start <тип>|stop|setkoth|info|reload>", NamedTextColor.YELLOW));
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "reload" -> {
                plugin.reloadPlugin();
                sender.sendMessage(Component.text("TwilightEvents перезагружен, таймеры и сущности очищены!", NamedTextColor.GREEN));
            }
            case "stop" -> {
                if (events.getActiveType() == null) {
                    sender.sendMessage(Component.text("Сейчас нет активного ивента.", NamedTextColor.GRAY));
                } else {
                    events.stopCurrentEvent(true);
                    sender.sendMessage(Component.text("Текущий ивент остановлен.", NamedTextColor.YELLOW));
                }
            }
            case "setkoth" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(Component.text("Команда доступна только игрокам.", NamedTextColor.RED));
                    return true;
                }
                Location loc = p.getLocation();
                plugin.getConfig().set("world-name", loc.getWorld().getName());
                plugin.getConfig().set("koth.x", loc.getX());
                plugin.getConfig().set("koth.y", loc.getY());
                plugin.getConfig().set("koth.z", loc.getZ());
                plugin.saveConfig();
                sender.sendMessage(Component.text("Точка Царя горы установлена на ваши координаты!", NamedTextColor.GREEN));
            }
            case "info" -> {
                var act = events.getActiveType();
                sender.sendMessage(Component.text("Активный ивент: " + (act != null ? act.name() : "нет"), NamedTextColor.GOLD));
            }
            case "start" -> {
                if (args.length < 2) {
                    sender.sendMessage(Component.text("Укажите тип ивента: /" + label + " start <тип>", NamedTextColor.RED));
                    return true;
                }
                try {
                    EventManager.EventType type = EventManager.EventType.valueOf(args[1].toUpperCase(Locale.ROOT));
                    if (events.startEvent(type)) {
                        sender.sendMessage(Component.text("Ивент " + type.name() + " запущен!", NamedTextColor.GREEN));
                    } else {
                        sender.sendMessage(Component.text("Не удалось запустить ивент (возможно, другой ивент уже активен).", NamedTextColor.RED));
                    }
                } catch (IllegalArgumentException ex) {
                    String available = String.join(", ", Arrays.stream(EventManager.EventType.values()).map(Enum::name).toList());
                    sender.sendMessage(Component.text("Неизвестный тип ивента. Доступно: " + available, NamedTextColor.RED));
                }
            }
            default -> sender.sendMessage(Component.text("Использование: /" + label + " <start <тип>|stop|setkoth|info|reload>", NamedTextColor.YELLOW));
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("twilightevents.admin")) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return StringUtil.copyPartialMatches(args[0], SUBCOMMANDS, new ArrayList<>());
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("start")) {
            List<String> types = Arrays.stream(EventManager.EventType.values())
                    .map(Enum::name)
                    .toList();
            return StringUtil.copyPartialMatches(args[1], types, new ArrayList<>());
        }
        return Collections.emptyList();
    }
}
