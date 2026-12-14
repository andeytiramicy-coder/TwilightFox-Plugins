package ru.twilightfox.races;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.*;
import java.io.File;
import java.io.IOException;
import java.util.*;

public final class RaceManager {

    public static final String GUI_TITLE = "✦ Выбор расы TwilightFox";
    private final TwilightRacesPlugin plugin;
    public final NamespacedKey raceIdKey;
    public final NamespacedKey pageKey;
    private final File dataFile;
    private final YamlConfiguration data;
    private final MiniMessage mm = MiniMessage.miniMessage();

    private final Map<String, List<PotionEffect>> basePassivesCache = new HashMap<>();
    private final Map<String, List<PotionEffect>> lvl5PassivesCache = new HashMap<>();
    private boolean dirty = false;

    public RaceManager(TwilightRacesPlugin plugin) {
        this.plugin = plugin;
        this.raceIdKey = new NamespacedKey(plugin, "race_id");
        this.pageKey = new NamespacedKey(plugin, "race_page");
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
        this.data = YamlConfiguration.loadConfiguration(dataFile);
        rebuildPassivesCache();
    }

    public void rebuildPassivesCache() {
        basePassivesCache.clear();
        lvl5PassivesCache.clear();
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("races");
        if (sec == null) return;
        for (String raceId : sec.getKeys(false)) {
            basePassivesCache.put(raceId, parseEffectList(sec.getStringList(raceId + ".passives")));
            lvl5PassivesCache.put(raceId, parseEffectList(sec.getStringList(raceId + ".level5-passives")));
        }
    }

    private List<PotionEffect> parseEffectList(List<String> rawList) {
        List<PotionEffect> parsed = new ArrayList<>();
        for (String raw : rawList) {
            if (raw == null || raw.isBlank()) continue;
            String[] parts = raw.split(":");
            String name = parts[0].trim();
            PotionEffectType type = Registry.EFFECT.get(NamespacedKey.minecraft(name.toLowerCase(Locale.ROOT)));
            if (type == null) type = PotionEffectType.getByName(name.toUpperCase(Locale.ROOT));
            if (type != null) {
                int amp = 0;
                if (parts.length > 1) {
                    try {
                        amp = Math.max(0, Integer.parseInt(parts[1].trim()));
                    } catch (NumberFormatException ignored) {
                    }
                }
                parsed.add(new PotionEffect(type, 240, amp, true, false, false));
            }
        }
        return List.copyOf(parsed);
    }

    public boolean hasRace(UUID uuid) { return data.contains("players." + uuid + ".race"); }
    public String getPlayerRace(UUID uuid) { return data.getString("players." + uuid + ".race"); }
    public int getPlayerXp(UUID uuid) { return data.getInt("players." + uuid + ".xp", 0); }

    public int getPlayerLevel(UUID uuid) {
        int maxLvl = plugin.getConfig().getInt("max-level", 10);
        int perLvl = Math.max(50, plugin.getConfig().getInt("xp-per-level", 250));
        return Math.min(maxLvl, 1 + (getPlayerXp(uuid) / perLvl));
    }

    public void addRaceXp(Player p, int amount) {
        if (p == null || amount <= 0 || !hasRace(p.getUniqueId())) return;
        int oldLvl = getPlayerLevel(p.getUniqueId());
        int newXp = getPlayerXp(p.getUniqueId()) + amount;
        data.set("players." + p.getUniqueId() + ".xp", newXp);
        dirty = true;
        int newLvl = getPlayerLevel(p.getUniqueId());
        if (newLvl > oldLvl) {
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.3f);
            p.sendMessage(Component.text("✦ Уровень вашей расы повысился до " + newLvl + " ур.!", NamedTextColor.GOLD));
            applyPassives(p);
        }
    }

    public void setPlayerRace(Player p, String raceId) {
        String oldRace = getPlayerRace(p.getUniqueId());
        if (oldRace != null) {
            clearRacePassives(p, oldRace);
        }
        data.set("players." + p.getUniqueId() + ".race", raceId);
        if (!data.contains("players." + p.getUniqueId() + ".xp")) {
            data.set("players." + p.getUniqueId() + ".xp", 0);
        }
        dirty = true;
        saveData();
        applyPassives(p);
    }

    private void clearRacePassives(Player p, String raceId) {
        for (PotionEffect eff : basePassivesCache.getOrDefault(raceId, List.of())) {
            p.removePotionEffect(eff.getType());
        }
        for (PotionEffect eff : lvl5PassivesCache.getOrDefault(raceId, List.of())) {
            p.removePotionEffect(eff.getType());
        }
    }

    public String getRaceDisplayName(String raceId) {
        String raw = plugin.getConfig().getString("races." + raceId + ".name", raceId);
        return PlainTextComponentSerializer.plainText().serialize(mm.deserialize(raw));
    }

    public void openRaceGui(Player p) {
        openRaceGui(p, 0);
    }

    public void openRaceGui(Player p, int page) {
        Inventory inv = Bukkit.createInventory(null, 36, Component.text(GUI_TITLE));
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("races");
        int unlockedWave = plugin.getConfig().getInt("unlocked-wave", 1);

        if (sec != null) {
            List<String> keys = new ArrayList<>(sec.getKeys(false));
            int perPage = 14;
            int maxPage = Math.max(0, (keys.size() - 1) / perPage);
            int curPage = Math.max(0, Math.min(page, maxPage));
            int start = curPage * perPage;

            int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25};
            for (int i = 0; i < slots.length && (start + i) < keys.size(); i++) {
                String key = keys.get(start + i);
                ConfigurationSection sub = sec.getConfigurationSection(key);
                if (sub == null) continue;
                int wave = sub.getInt("wave", 1);
                boolean locked = wave > unlockedWave && !p.hasPermission("twilightraces.admin");

                Material icon = locked ? Material.BARRIER : Material.matchMaterial(sub.getString("icon", "NETHER_STAR"));
                ItemStack it = new ItemStack(icon != null ? icon : Material.NETHER_STAR);
                ItemMeta m = it.getItemMeta();
                if (m != null) {
                    if (locked) {
                        m.displayName(mm.deserialize("<red><bold>🔒 Скоро в обновлении (Волна " + wave + ")</bold></red>"));
                        m.lore(List.of(mm.deserialize("<gray>Эта раса откроется в следующих обновлениях TwilightFox.</gray>")));
                    } else {
                        m.displayName(mm.deserialize(sub.getString("name", key)));
                        List<Component> lore = new ArrayList<>();
                        for (String l : sub.getStringList("lore")) lore.add(mm.deserialize(l));
                        lore.add(Component.empty());
                        lore.add(mm.deserialize("<yellow>Нажмите, чтобы выбрать эту расу</yellow>"));
                        m.lore(lore);
                        m.getPersistentDataContainer().set(raceIdKey, PersistentDataType.STRING, key);
                    }
                    it.setItemMeta(m);
                }
                inv.setItem(slots[i], it);
            }

            if (curPage > 0) {
                inv.setItem(27, navBtn("<yellow>← Предыдущая страница</yellow>", curPage - 1));
            }
            if (curPage < maxPage) {
                inv.setItem(35, navBtn("<yellow>Следующая страница →</yellow>", curPage + 1));
            }
        }
        p.openInventory(inv);
    }

    private ItemStack navBtn(String title, int targetPage) {
        ItemStack it = new ItemStack(Material.ARROW);
        ItemMeta m = it.getItemMeta();
        if (m != null) {
            m.displayName(mm.deserialize(title));
            m.getPersistentDataContainer().set(pageKey, PersistentDataType.INTEGER, targetPage);
            it.setItemMeta(m);
        }
        return it;
    }

    public void applyPassives(Player p) {
        if (p == null || !p.isOnline()) return;
        String raceId = getPlayerRace(p.getUniqueId());
        if (raceId == null) return;

        applyCachedEffects(p, basePassivesCache.get(raceId));
        if (getPlayerLevel(p.getUniqueId()) >= 5) {
            applyCachedEffects(p, lvl5PassivesCache.get(raceId));
        }
    }

    private void applyCachedEffects(Player p, List<PotionEffect> effects) {
        if (effects == null || effects.isEmpty()) return;
        for (PotionEffect eff : effects) {
            PotionEffect active = p.getPotionEffect(eff.getType());
            if (active == null || active.getAmplifier() < eff.getAmplifier() || active.getDuration() <= 110) {
                p.addPotionEffect(eff);
            }
        }
    }

    public void flushIfDirty() {
        if (dirty) {
            dirty = false;
            saveData();
        }
    }

    public synchronized void saveData() {
        try {
            data.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Ошибка сохранения data.yml: " + e.getMessage());
        }
    }
}
