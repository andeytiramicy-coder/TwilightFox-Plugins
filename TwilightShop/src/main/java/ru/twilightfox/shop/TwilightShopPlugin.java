package ru.twilightfox.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.*;

public final class TwilightShopPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private EconomyManager economy;
    private ShopGuiManager shopGui;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        this.economy = new EconomyManager(this);
        this.shopGui = new ShopGuiManager(this, economy);

        Bukkit.getPluginManager().registerEvents(new ShopListener(this, economy, shopGui), this);
        for (String name : List.of("shop", "balance", "pay", "eco")) {
            var cmd = Objects.requireNonNull(getCommand(name));
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
        }
        getLogger().info("TwilightShop включён.");
    }

    @Override
    public void onDisable() {
        if (economy != null) economy.save();
    }

    public EconomyManager getEconomy() { return economy; }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        String c = cmd.getName().toLowerCase(Locale.ROOT);
        if (c.equals("shop") && sender instanceof Player p) {
            shopGui.openMainMenu(p);
            return true;
        }
        if (c.equals("balance")) {
            OfflinePlayer target = args.length > 0 ? Bukkit.getOfflinePlayer(args[0]) : (sender instanceof Player p ? p : null);
            if (target == null) return true;
            sender.sendMessage(Component.text("Баланс " + (target.getName() != null ? target.getName() : args[0]) + ": " + economy.format(economy.getBalance(target.getUniqueId())), NamedTextColor.GOLD));
            return true;
        }
        if (c.equals("pay") && sender instanceof Player p) {
            if (args.length < 2) {
                p.sendMessage(Component.text("Использование: /pay <игрок> <сумма>", NamedTextColor.YELLOW));
                return true;
            }
            Player target = Bukkit.getPlayerExact(args[0]);
            double amount = parsePositive(args[1]);
            if (target == null || target.equals(p) || amount <= 0) {
                p.sendMessage(Component.text("Некорректный получатель или сумма.", NamedTextColor.RED));
                return true;
            }
            if (!economy.withdraw(p.getUniqueId(), amount)) {
                p.sendMessage(Component.text("Недостаточно монет!", NamedTextColor.RED));
                return true;
            }
            economy.deposit(target.getUniqueId(), amount);
            p.sendMessage(Component.text("Переведено " + economy.format(amount) + " игроку " + target.getName(), NamedTextColor.GREEN));
            target.sendMessage(Component.text("Вы получили " + economy.format(amount) + " от " + p.getName(), NamedTextColor.GREEN));
            return true;
        }
        if (c.equals("eco")) {
            if (!sender.hasPermission("twilightshop.admin")) {
                sender.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
                return true;
            }
            if (args.length < 3) {
                sender.sendMessage(Component.text("Использование: /eco <give|take|set> <игрок> <сумма>", NamedTextColor.YELLOW));
                return true;
            }
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            double amount = parsePositive(args[2]);
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "give" -> economy.deposit(target.getUniqueId(), amount);
                case "take" -> economy.withdraw(target.getUniqueId(), amount);
                case "set" -> economy.setBalance(target.getUniqueId(), amount);
            }
            sender.sendMessage(Component.text("Баланс обновлён: " + economy.format(economy.getBalance(target.getUniqueId())), NamedTextColor.GREEN));
        }
        return true;
    }

    private double parsePositive(String s) {
        try { return Math.max(0, Double.parseDouble(s)); } catch (NumberFormatException e) { return 0; }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender s, @NotNull Command cmd, @NotNull String a, @NotNull String[] args) {
        if (cmd.getName().equalsIgnoreCase("eco") && args.length == 1) return List.of("give", "take", "set");
        if (args.length == 1 && (cmd.getName().equalsIgnoreCase("pay") || cmd.getName().equalsIgnoreCase("balance"))) return null;
        if (cmd.getName().equalsIgnoreCase("eco") && args.length == 2) return null;
        return List.of();
    }
}
