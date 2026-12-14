package ru.twilightfox.resworld;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.List;
import java.util.Objects;

public final class TwilightResourceWorldPlugin extends JavaPlugin {

    private ResourceWorldManager worldManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        this.worldManager = new ResourceWorldManager(this);
        worldManager.ensureWorldLoaded();

        ResourceWorldCommand cmdHandler = new ResourceWorldCommand(this, worldManager);
        for (String name : List.of("resource", "rtp", "resworld")) {
            var cmd = Objects.requireNonNull(getCommand(name));
            cmd.setExecutor(cmdHandler);
            cmd.setTabCompleter(cmdHandler);
        }
        getLogger().info("TwilightResourceWorld включён.");
    }

    public ResourceWorldManager getWorldManager() { return worldManager; }
}
