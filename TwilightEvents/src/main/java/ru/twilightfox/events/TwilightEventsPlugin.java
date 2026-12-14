package ru.twilightfox.events;

import org.bukkit.Bukkit;
import org.bukkit.boss.KeyedBossBar;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Iterator;
import java.util.Objects;

public final class TwilightEventsPlugin extends JavaPlugin {

    private EventManager eventManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        cleanupOrphanedEventData();

        this.eventManager = new EventManager(this);
        Bukkit.getPluginManager().registerEvents(new EventListener(this, eventManager), this);

        EventCommand cmd = new EventCommand(this, eventManager);
        PluginCommand c = Objects.requireNonNull(getCommand("twevent"), "Команда twevent не найдена в plugin.yml");
        c.setExecutor(cmd);
        c.setTabCompleter(cmd);

        eventManager.startScheduler();
        getLogger().info("TwilightEvents включён.");
    }

    @Override
    public void onDisable() {
        shutdownEventSystem();
        getLogger().info("TwilightEvents выключен, ресурсы очищены.");
    }

    public void reloadPlugin() {
        shutdownEventSystem();
        reloadConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        this.eventManager = new EventManager(this);
        this.eventManager.startScheduler();
    }

    private void shutdownEventSystem() {
        if (eventManager != null) {
            eventManager.stopCurrentEvent(false);
        }
        Bukkit.getScheduler().cancelTasks(this);
        cleanupOrphanedEventData();
    }

    private void cleanupOrphanedEventData() {
        Iterator<KeyedBossBar> bars = Bukkit.getBossBars();
        while (bars.hasNext()) {
            KeyedBossBar bar = bars.next();
            if (bar.getKey().getNamespace().equalsIgnoreCase(getName())) {
                bar.removeAll();
                Bukkit.removeBossBar(bar.getKey());
            }
        }

        Bukkit.getWorlds().forEach(world -> {
            for (Entity entity : world.getEntities()) {
                if (entity.getScoreboardTags().contains("twilight_event_entity")) {
                    entity.remove();
                }
            }
        });
    }

    public EventManager getEventManager() {
        return eventManager;
    }
}
