package ru.twilightfox.hub;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class HubGuiManager {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final TwilightHubPlugin plugin;
    public final NamespacedKey cmdKey;
    public final NamespacedKey compassKey;

    public HubGuiManager(@NotNull TwilightHubPlugin plugin) {
        this.plugin = plugin;
        this.cmdKey = new NamespacedKey(plugin, "hub_cmd");
        this.compassKey = new NamespacedKey(plugin, "twilight_compass");
    }

    public Component getMainTitle() {
        String raw = plugin.getConfig().getString("main-menu-title", "<gradient:#ff8800:#aa55ff><bold>✦ Меню сервера TwilightFox</bold></gradient>");
        return MM.deserialize(raw);
    }

    public Component getRecipesTitle() {
        String raw = plugin.getConfig().getString("recipes-menu-title", "<gold><bold>✦ Энциклопедия крафтов TwilightFox</bold></gold>");
        return MM.deserialize(raw);
    }

    public String getMainTitlePlain() {
        return PlainTextComponentSerializer.plainText().serialize(getMainTitle());
    }

    public String getRecipesTitlePlain() {
        return PlainTextComponentSerializer.plainText().serialize(getRecipesTitle());
    }

    public boolean isCompass(@Nullable ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(compassKey, PersistentDataType.BYTE);
    }

    public void giveCompass(@NotNull Player player, boolean force) {
        if (!plugin.getConfig().getBoolean("compass.enabled", true)) return;
        for (ItemStack it : player.getInventory().getContents()) {
            if (isCompass(it)) return;
        }
        if (!force && player.hasPlayedBefore()) return;

        ItemStack compass = new ItemStack(Material.COMPASS);
        ItemMeta meta = compass.getItemMeta();
        if (meta != null) {
            String nameRaw = plugin.getConfig().getString("compass.name", "<gradient:#ff8800:#aa55ff><bold>✦ Компас Сумерек</bold></gradient>");
            meta.displayName(MM.deserialize(nameRaw));
            List<Component> lore = new ArrayList<>();
            for (String line : plugin.getConfig().getStringList("compass.lore")) {
                lore.add(MM.deserialize(line));
            }
            meta.lore(lore);
            meta.getPersistentDataContainer().set(compassKey, PersistentDataType.BYTE, (byte) 1);
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            compass.setItemMeta(meta);
        }

        int slot = Math.max(0, Math.min(8, plugin.getConfig().getInt("compass.slot", 8)));
        ItemStack existing = player.getInventory().getItem(slot);
        if (existing == null || existing.getType().isAir()) {
            player.getInventory().setItem(slot, compass);
        } else {
            player.getInventory().addItem(compass);
        }
    }

    public void openMainMenu(@NotNull Player player) {
        Inventory inv = Bukkit.createInventory(null, 45, getMainTitle());
        fillBorders(inv, 45);
        populateSection(inv, plugin.getConfig().getConfigurationSection("sections"), true);
        player.openInventory(inv);
    }

    public void openRecipesMenu(@NotNull Player player) {
        Inventory inv = Bukkit.createInventory(null, 36, getRecipesTitle());
        fillBorders(inv, 36);
        populateSection(inv, plugin.getConfig().getConfigurationSection("recipes-guide"), false);

        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta bm = back.getItemMeta();
        if (bm != null) {
            bm.displayName(MM.deserialize("<yellow><bold>← Вернуться в главное меню</bold></yellow>"));
            bm.getPersistentDataContainer().set(cmdKey, PersistentDataType.STRING, "menu");
            back.setItemMeta(bm);
        }
        inv.setItem(31, back);
        player.openInventory(inv);
    }

    private void populateSection(@NotNull Inventory inv, @Nullable ConfigurationSection root, boolean withCommand) {
        if (root == null) return;
        for (String key : root.getKeys(false)) {
            ConfigurationSection sec = root.getConfigurationSection(key);
            if (sec == null) continue;
            int slot = sec.getInt("slot", -1);
            if (slot < 0 || slot >= inv.getSize()) continue;

            Material mat = Material.matchMaterial(sec.getString("icon", "PAPER"));
            if (mat == null || mat.isAir()) mat = Material.PAPER;

            ItemStack item = new ItemStack(mat);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(MM.deserialize(sec.getString("name", key)));
                List<Component> lore = new ArrayList<>();
                for (String line : sec.getStringList("lore")) {
                    lore.add(MM.deserialize(line));
                }
                meta.lore(lore);
                meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
                if (withCommand) {
                    String cmd = sec.getString("command", "");
                    if (!cmd.isEmpty()) {
                        meta.getPersistentDataContainer().set(cmdKey, PersistentDataType.STRING, cmd);
                    }
                }
                item.setItemMeta(meta);
            }
            inv.setItem(slot, item);
        }
    }

    private void fillBorders(@NotNull Inventory inv, int size) {
        ItemStack pane = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta pm = pane.getItemMeta();
        if (pm != null) {
            pm.displayName(Component.empty());
            pane.setItemMeta(pm);
        }
        for (int i = 0; i < size; i++) {
            int row = i / 9;
            int col = i % 9;
            if (row == 0 || row == (size / 9) - 1 || col == 0 || col == 8) {
                inv.setItem(i, pane);
            }
        }
    }
}
