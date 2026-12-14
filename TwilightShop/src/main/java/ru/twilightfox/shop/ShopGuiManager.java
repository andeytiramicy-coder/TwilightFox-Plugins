package ru.twilightfox.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.*;

public final class ShopGuiManager {

    public static final String MAIN_TITLE = "✦ Магазин TwilightFox";
    public static final String CAT_PREFIX = "✦ Магазин: ";
    private final TwilightShopPlugin plugin;
    private final EconomyManager economy;
    public final NamespacedKey catKey;
    public final NamespacedKey itemSpecKey;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public ShopGuiManager(TwilightShopPlugin plugin, EconomyManager economy) {
        this.plugin = plugin;
        this.economy = economy;
        this.catKey = new NamespacedKey(plugin, "shop_cat");
        this.itemSpecKey = new NamespacedKey(plugin, "shop_spec");
    }

    public void openMainMenu(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text(MAIN_TITLE));
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("categories");
        if (sec != null) {
            for (String key : sec.getKeys(false)) {
                ConfigurationSection sub = sec.getConfigurationSection(key);
                if (sub == null) continue;
                Material mat = Material.matchMaterial(sub.getString("icon", "CHEST"));
                ItemStack it = new ItemStack(mat != null ? mat : Material.CHEST);
                ItemMeta m = it.getItemMeta();
                if (m != null) {
                    m.displayName(mm.deserialize(sub.getString("title", key)));
                    m.lore(List.of(mm.deserialize("<gray>Нажмите, чтобы открыть категорию</gray>")));
                    m.getPersistentDataContainer().set(catKey, PersistentDataType.STRING, key);
                    it.setItemMeta(m);
                }
                inv.setItem(sub.getInt("slot", 10), it);
            }
        }
        ItemStack bal = new ItemStack(Material.GOLD_INGOT);
        ItemMeta bm = bal.getItemMeta();
        if (bm != null) {
            bm.displayName(mm.deserialize("<gold><bold>Ваш баланс:</bold> " + economy.format(economy.getBalance(p.getUniqueId())) + "</gold>"));
            bal.setItemMeta(bm);
        }
        inv.setItem(22, bal);
        p.openInventory(inv);
    }

    public void openCategory(Player p, String catId) {
        ConfigurationSection sub = plugin.getConfig().getConfigurationSection("categories." + catId);
        if (sub == null) return;
        Inventory inv = Bukkit.createInventory(null, 36, Component.text(CAT_PREFIX + catId));
        int slot = 10;
        for (String spec : sub.getStringList("items")) {
            String[] parts = spec.split(":");
            Material mat = Material.matchMaterial(parts[0]);
            if (mat == null) continue;
            int amt = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            double buy = parts.length > 2 ? Double.parseDouble(parts[2]) : 10.0;
            double sell = parts.length > 3 ? Double.parseDouble(parts[3]) : 0.0;

            ItemStack it = new ItemStack(mat, Math.min(64, amt));
            ItemMeta m = it.getItemMeta();
            if (m != null) {
                List<Component> lore = new ArrayList<>();
                lore.add(mm.deserialize("<green>ЛКМ — Купить (" + amt + " шт.): <white>" + economy.format(buy) + "</white></green>"));
                if (sell > 0) lore.add(mm.deserialize("<yellow>ПКМ — Продать (" + amt + " шт.): <white>" + economy.format(sell) + "</white></yellow>"));
                m.lore(lore);
                m.getPersistentDataContainer().set(itemSpecKey, PersistentDataType.STRING, spec);
                it.setItemMeta(m);
            }
            if (slot == 17) slot = 19;
            if (slot >= 26) break;
            inv.setItem(slot++, it);
        }

        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta bm = back.getItemMeta();
        if (bm != null) {
            bm.displayName(mm.deserialize("<red>← Назад в категории</red>"));
            bm.getPersistentDataContainer().set(catKey, PersistentDataType.STRING, "__back__");
            back.setItemMeta(bm);
        }
        inv.setItem(31, back);
        p.openInventory(inv);
    }
}
