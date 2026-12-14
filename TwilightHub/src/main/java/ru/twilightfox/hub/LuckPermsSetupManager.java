package ru.twilightfox.hub;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public final class LuckPermsSetupManager {

    private final TwilightHubPlugin plugin;

    public LuckPermsSetupManager(@NotNull TwilightHubPlugin plugin) {
        this.plugin = plugin;
        ensureDefaultFile();
    }

    public void ensureDefaultFile() {
        File target = new File(plugin.getDataFolder(), "luckperms_groups.yml");
        if (!target.exists()) {
            plugin.saveResource("luckperms_groups.yml", false);
        }
    }

    public List<String> buildLpCommands() {
        ensureDefaultFile();
        File file = new File(plugin.getDataFolder(), "luckperms_groups.yml");
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection groupsSec = cfg.getConfigurationSection("groups");
        List<String> commands = new ArrayList<>();
        if (groupsSec == null) {
            return commands;
        }

        for (String group : groupsSec.getKeys(false)) {
            ConfigurationSection sec = groupsSec.getConfigurationSection(group);
            if (sec == null) continue;

            commands.add("lp creategroup " + group);
            int weight = sec.getInt("weight", 10);
            commands.add("lp group " + group + " setweight " + weight);

            String prefix = sec.getString("prefix", "");
            if (!prefix.isEmpty()) {
                commands.add("lp group " + group + " meta setprefix " + weight + " \"" + prefix + "\"");
            }

            for (String parent : sec.getStringList("parents")) {
                commands.add("lp group " + group + " parent add " + parent);
            }

            for (String perm : sec.getStringList("permissions")) {
                if (perm.startsWith("-")) {
                    commands.add("lp group " + group + " permission set " + perm.substring(1) + " false");
                } else {
                    commands.add("lp group " + group + " permission set " + perm + " true");
                }
            }
        }
        return commands;
    }

    public void exportScript(@NotNull CommandSender sender) {
        List<String> cmds = buildLpCommands();
        if (cmds.isEmpty()) {
            sender.sendMessage(Component.text("Файл luckperms_groups.yml пуст или повреждён.", NamedTextColor.RED));
            return;
        }
        File out = new File(plugin.getDataFolder(), "luckperms_setup.txt");
        try {
            Files.write(out.toPath(), cmds, StandardCharsets.UTF_8);
            sender.sendMessage(Component.text("Экспортировано " + cmds.size() + " команд LuckPerms в " + out.getName(), NamedTextColor.GREEN));
        } catch (IOException ex) {
            sender.sendMessage(Component.text("Ошибка записи скрипта: " + ex.getMessage(), NamedTextColor.RED));
        }
    }

    public void applyToLuckPerms(@NotNull CommandSender sender) {
        if (Bukkit.getPluginManager().getPlugin("LuckPerms") == null) {
            sender.sendMessage(Component.text("Плагин LuckPerms не найден на сервере! Используйте /twilighthub lpexport.", NamedTextColor.RED));
            return;
        }
        List<String> cmds = buildLpCommands();
        if (cmds.isEmpty()) {
            sender.sendMessage(Component.text("Нет команд для применения из luckperms_groups.yml.", NamedTextColor.RED));
            return;
        }
        CommandSender console = Bukkit.getConsoleSender();
        for (String cmd : cmds) {
            Bukkit.dispatchCommand(console, cmd);
        }
        sender.sendMessage(Component.text("Успешно применено " + cmds.size() + " правил LuckPerms!", NamedTextColor.GREEN));
    }
}
