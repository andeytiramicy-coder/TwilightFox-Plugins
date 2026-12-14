package ru.twilightfox.shop;

import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

public final class EconomyManager {

    private final TwilightShopPlugin plugin;
    private final File file;
    private final YamlConfiguration cfg;

    public EconomyManager(TwilightShopPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "balances.yml");
        this.cfg = YamlConfiguration.loadConfiguration(file);
    }

    public double getBalance(UUID uuid) {
        String key = "balances." + uuid;
        if (!cfg.contains(key)) {
            cfg.set(key, plugin.getConfig().getDouble("starting-balance", 100.0));
        }
        return cfg.getDouble(key);
    }

    public void setBalance(UUID uuid, double amount) {
        cfg.set("balances." + uuid, Math.max(0.0, amount));
        save();
    }

    public void deposit(UUID uuid, double amount) {
        if (amount > 0) setBalance(uuid, getBalance(uuid) + amount);
    }

    public boolean withdraw(UUID uuid, double amount) {
        double bal = getBalance(uuid);
        if (amount <= 0 || bal < amount) return false;
        setBalance(uuid, bal - amount);
        return true;
    }

    public String format(double amount) {
        String sym = plugin.getConfig().getString("currency-symbol", " ⛃");
        return String.format(Locale.US, "%.2f%s", amount, sym);
    }

    public void save() {
        try { cfg.save(file); } catch (IOException ignored) {}
    }
}
