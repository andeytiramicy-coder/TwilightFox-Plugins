package ru.twilightfox.professions;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.*;

public final class EnchantSystem {

    public static final String GUI_TITLE = "✦ Магический стол TwilightFox";
    private final TwilightProfessionsPlugin plugin;
    public final NamespacedKey enchantKey;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public EnchantSystem(TwilightProfessionsPlugin plugin) {
        this.plugin = plugin;
        this.enchantKey = new NamespacedKey(plugin, "custom_enchant");
    }

    public void openMenu(Player p) {
        if (!plugin.getConfig().getBoolean("enchanting.enabled", true)) return;
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (hand.getType() == Material.AIR || hand.getType().getMaxDurability() <= 0) {
            p.sendMessage(Component.text("Возьмите в основную руку оружие, инструмент или броню!", NamedTextColor.RED));
            return;
        }
        Inventory inv = Bukkit.createInventory(null, 27, Component.text(GUI_TITLE));
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("enchanting.enchants");
        if (sec != null) {
            for (String key : sec.getKeys(false)) {
                ConfigurationSection sub = sec.getConfigurationSection(key);
                if (sub == null) continue;
                Material mat = Material.matchMaterial(sub.getString("icon", "ENCHANTED_BOOK"));
                ItemStack it = new ItemStack(mat != null ? mat : Material.ENCHANTED_BOOK);
                ItemMeta m = it.getItemMeta();
                if (m != null) {
                    int lvl = sub.getInt("exp-levels", 10);
                    int lapis = sub.getInt("lapis-cost", 8);
                    m.displayName(mm.deserialize(sub.getString("name", key)));
                    m.lore(List.of(
                            mm.deserialize(sub.getString("description", "")),
                            Component.empty(),
                            mm.deserialize("<aqua>Цена: " + lvl + " ур. опыта + " + lapis + " лазурита</aqua>"),
                            mm.deserialize("<yellow>Нажмите, чтобы наложить на предмет в руке</yellow>")
                    ));
                    m.getPersistentDataContainer().set(enchantKey, PersistentDataType.STRING, key);
                    it.setItemMeta(m);
                }
                inv.setItem(sub.getInt("slot", 11), it);
            }
        }
        p.openInventory(inv);
    }

    public void applyEnchant(Player p, String enchantId) {
        ConfigurationSection sub = plugin.getConfig().getConfigurationSection("enchanting.enchants." + enchantId);
        if (sub == null) return;
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (hand.getType() == Material.AIR || hand.getType().getMaxDurability() <= 0) {
            p.sendMessage(Component.text("Предмет исчез из основной руки!", NamedTextColor.RED));
            return;
        }
        int expCost = sub.getInt("exp-levels", 10);
        int lapisCost = sub.getInt("lapis-cost", 8);
        if (p.getLevel() < expCost) {
            p.sendMessage(Component.text("Недостаточно уровней опыта (нужно " + expCost + ")!", NamedTextColor.RED));
            return;
        }
        if (!p.getInventory().containsAtLeast(new ItemStack(Material.LAPIS_LAZULI), lapisCost)) {
            p.sendMessage(Component.text("Недостаточно лазурита (нужно " + lapisCost + " шт.)!", NamedTextColor.RED));
            return;
        }

        ItemMeta meta = hand.getItemMeta();
        if (meta == null) return;
        String current = meta.getPersistentDataContainer().getOrDefault(enchantKey, PersistentDataType.STRING, "");
        if (current.contains(enchantId)) {
            p.sendMessage(Component.text("Это зачарование уже наложено на предмет!", NamedTextColor.YELLOW));
            return;
        }

        p.setLevel(p.getLevel() - expCost);
        p.getInventory().removeItem(new ItemStack(Material.LAPIS_LAZULI, lapisCost));
        String updated = current.isEmpty() ? enchantId : current + "," + enchantId;
        meta.getPersistentDataContainer().set(enchantKey, PersistentDataType.STRING, updated);

        List<Component> lore = meta.hasLore() && meta.lore() != null ? new ArrayList<>(Objects.requireNonNull(meta.lore())) : new ArrayList<>();
        lore.add(mm.deserialize(sub.getString("name", enchantId)));
        meta.lore(lore);
        hand.setItemMeta(meta);

        p.closeInventory();
        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.2f);
        p.sendMessage(Component.text("✦ Предмет успешно зачарован!", NamedTextColor.LIGHT_PURPLE));
        plugin.addXp(p, "enchanting", 30);
    }
}
