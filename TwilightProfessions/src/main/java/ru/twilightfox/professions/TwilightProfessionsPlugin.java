package ru.twilightfox.professions;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class TwilightProfessionsPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private SmithingSystem smithing;
    private AlchemySystem alchemy;
    private EnchantSystem enchanting;
    private File dataFile;
    private YamlConfiguration data;

    private final Map<String, Long> xpCooldowns = new ConcurrentHashMap<>();
    private final Map<String, WindowCounter> xpRateLimiter = new ConcurrentHashMap<>();
    private boolean dirty = false;

    private static final long XP_COOLDOWN_MS = 1200L;
    private static final long RATE_WINDOW_MS = 60_000L;
    private static final int MAX_XP_PER_MINUTE = 150;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        this.dataFile = new File(getDataFolder(), "professions.yml");
        this.data = YamlConfiguration.loadConfiguration(dataFile);
        this.smithing = new SmithingSystem(this);
        this.alchemy = new AlchemySystem(this);
        this.enchanting = new EnchantSystem(this);

        HandlerList.unregisterAll(this);
        Bukkit.getPluginManager().registerEvents(new ProfessionListener(this, smithing, alchemy, enchanting), this);

        for (String cmdName : List.of("prof", "forge", "enchantcustom")) {
            var cmd = getCommand(cmdName);
            if (cmd != null) {
                cmd.setExecutor(this);
                cmd.setTabCompleter(this);
            }
        }

        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> {
            if (dirty) {
                dirty = false;
                saveData();
            }
        }, 600L, 600L);

        getLogger().info("TwilightProfessions включён.");
    }

    @Override
    public void onDisable() {
        HandlerList.unregisterAll(this);
        saveData();
    }

    public void addXp(Player p, String branch, int amount) {
        if (p == null || amount <= 0) return;

        long now = System.currentTimeMillis();
        String rateKey = p.getUniqueId() + ":" + branch;

        long lastTs = xpCooldowns.getOrDefault(rateKey, 0L);
        if (now - lastTs < XP_COOLDOWN_MS) {
            return;
        }

        WindowCounter counter = xpRateLimiter.compute(rateKey, (k, v) -> {
            if (v == null || now - v.windowStart >= RATE_WINDOW_MS) {
                return new WindowCounter(now, 0);
            }
            return v;
        });

        int allowed = Math.min(amount, MAX_XP_PER_MINUTE - counter.earned);
        if (allowed <= 0) {
            p.sendActionBar(Component.text("⏳ Достигнут минутный лимит опыта для профессии (" + branchName(branch) + ")", NamedTextColor.GRAY));
            return;
        }
        counter.earned += allowed;
        xpCooldowns.put(rateKey, now);

        String key = "players." + p.getUniqueId() + "." + branch;
        int prevTotal = data.getInt(key, 0);
        int prevLvl = calcLevel(prevTotal);

        int total = prevTotal + allowed;
        data.set(key, total);
        dirty = true;

        int lvl = calcLevel(total);
        int progress = total % 100;

        if (lvl > prevLvl) {
            p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.3f);
            p.sendMessage(Component.text("★ Повышение профессии! ", NamedTextColor.GOLD, TextDecoration.BOLD)
                    .append(Component.text(branchName(branch) + " достигло уровня " + lvl + "!", NamedTextColor.YELLOW)));
        }

        p.sendActionBar(Component.text("✦ " + branchName(branch) + " ", NamedTextColor.GOLD)
                .append(Component.text("Ур. " + lvl + " ", NamedTextColor.YELLOW))
                .append(Component.text("[" + progress + "/100 XP] ", NamedTextColor.GRAY))
                .append(Component.text("(+" + allowed + " XP)", NamedTextColor.GREEN)));
    }

    private int calcLevel(int totalXp) {
        return 1 + (Math.max(0, totalXp) / 100);
    }

    public int getXp(UUID uuid, String branch) {
        return data.getInt("players." + uuid + "." + branch, 0);
    }

    public int getLevel(UUID uuid, String branch) {
        return calcLevel(getXp(uuid, branch));
    }

    private String branchName(String b) {
        return switch (b) {
            case "smithing" -> "Кузнечное дело";
            case "alchemy" -> "Зельеварение";
            default -> "Зачарование";
        };
    }

    public synchronized void saveData() {
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().warning("Ошибка сохранения professions.yml: " + e.getMessage());
        }
    }

    private Component buildProgressBar(int xpInLevel) {
        int filled = Math.max(0, Math.min(10, xpInLevel / 10));
        return Component.text("[" + "■".repeat(filled), NamedTextColor.GREEN)
                .append(Component.text("□".repeat(10 - filled) + "]", NamedTextColor.DARK_GRAY));
    }

    private void sendBranchLine(Player p, UUID u, String branch, String label, NamedTextColor color, String hint) {
        int xp = getXp(u, branch);
        int lvl = calcLevel(xp);
        int rem = xp % 100;
        p.sendMessage(Component.text(" • ", NamedTextColor.DARK_GRAY)
                .append(Component.text(label + ": ", color, TextDecoration.BOLD))
                .append(Component.text("Ур. " + lvl + " ", NamedTextColor.WHITE))
                .append(buildProgressBar(rem))
                .append(Component.text(" " + rem + "/100 XP ", NamedTextColor.GRAY))
                .append(Component.text("(" + hint + ")", NamedTextColor.DARK_AQUA)));
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        String c = cmd.getName().toLowerCase(Locale.ROOT);
        if (c.equals("prof")) {
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                if (!sender.hasPermission("twilightprofessions.admin")) {
                    sender.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
                    return true;
                }
                reloadConfig();
                sender.sendMessage(Component.text("TwilightProfessions перезагружен!", NamedTextColor.GREEN));
                return true;
            }
            if (sender instanceof Player p) {
                UUID u = p.getUniqueId();
                p.sendMessage(Component.text("╔══════════════════════════════════════╗", NamedTextColor.GOLD));
                p.sendMessage(Component.text("   ✦ РЕМЁСЛА И ПРОФЕССИИ TWILIGHTFOX ✦", NamedTextColor.YELLOW, TextDecoration.BOLD));
                sendBranchLine(p, u, "smithing", "Кузнечное дело", NamedTextColor.GOLD, "/forge — закалить");
                sendBranchLine(p, u, "alchemy", "Зельеварение", NamedTextColor.LIGHT_PURPLE, "варочная стойка");
                sendBranchLine(p, u, "enchanting", "Зачарование", NamedTextColor.AQUA, "/enchantcustom");
                p.sendMessage(Component.text("╚══════════════════════════════════════╝", NamedTextColor.GOLD));
            }
            return true;
        }
        if (c.equals("forge") && sender instanceof Player p) {
            smithing.temperHeldItem(p);
            return true;
        }
        if (c.equals("enchantcustom") && sender instanceof Player p) {
            enchanting.openMenu(p);
            return true;
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender s, @NotNull Command cmd, @NotNull String a, @NotNull String[] args) {
        if (cmd.getName().equalsIgnoreCase("prof") && args.length == 1 && s.hasPermission("twilightprofessions.admin")) {
            return List.of("reload");
        }
        return List.of();
    }

    private static final class WindowCounter {
        final long windowStart;
        int earned;

        WindowCounter(long windowStart, int earned) {
            this.windowStart = windowStart;
            this.earned = earned;
        }
    }
}
