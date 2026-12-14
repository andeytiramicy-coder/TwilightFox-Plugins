package ru.twilightfox.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ShopListener implements Listener {

    private final TwilightShopPlugin plugin;
    private final EconomyManager economy;
    private final ShopGuiManager gui;
    private final Map<UUID, Long> clickCooldowns = new ConcurrentHashMap<>();

    public ShopListener(TwilightShopPlugin plugin, EconomyManager economy, ShopGuiManager gui) {
        this.plugin = plugin;
        this.economy = economy;
        this.gui = gui;
    }

    private boolean isShopView(InventoryView view) {
        if (view == null) return false;
        String title = PlainTextComponentSerializer.plainText().serialize(view.title());
        return title.equals(ShopGuiManager.MAIN_TITLE) || title.startsWith(ShopGuiManager.CAT_PREFIX);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent e) {
        if (isShopView(e.getView())) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent e) {
        if (!isShopView(e.getView())) return;

        e.setCancelled(true);

        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (e.getClickedInventory() == null || !e.getClickedInventory().equals(e.getView().getTopInventory())) {
            return;
        }
        if (e.isShiftClick() || e.getClick() == ClickType.NUMBER_KEY || e.getClick() == ClickType.DOUBLE_CLICK
                || e.getClick() == ClickType.SWAP_OFFHAND || e.getClick() == ClickType.DROP
                || e.getClick() == ClickType.CONTROL_DROP) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - clickCooldowns.getOrDefault(p.getUniqueId(), 0L) < 180L) {
            return;
        }
        clickCooldowns.put(p.getUniqueId(), now);

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType().isAir() || !clicked.hasItemMeta()) return;
        var pdc = clicked.getItemMeta().getPersistentDataContainer();

        String cat = pdc.get(gui.catKey, PersistentDataType.STRING);
        if (cat != null) {
            if ("__back__".equals(cat)) gui.openMainMenu(p);
            else gui.openCategory(p, cat);
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.2f);
            return;
        }

        String spec = pdc.get(gui.itemSpecKey, PersistentDataType.STRING);
        if (spec == null) return;
        String[] parts = spec.split(":");
        Material mat = Material.matchMaterial(parts[0]);
        if (mat == null || !mat.isItem()) return;

        int amt;
        double buy;
        double sell;
        try {
            amt = parts.length > 1 ? Math.max(1, Integer.parseInt(parts[1])) : 1;
            buy = parts.length > 2 ? Double.parseDouble(parts[2]) : 10.0;
            sell = parts.length > 3 ? Double.parseDouble(parts[3]) : 0.0;
        } catch (NumberFormatException ex) {
            plugin.getLogger().warning("Некорректный формат товара в магазине: " + spec);
            return;
        }

        if (e.isLeftClick()) {
            if (buy <= 0 || Double.isNaN(buy) || Double.isInfinite(buy)) {
                p.sendMessage(Component.text("Этот товар недоступен для покупки.", NamedTextColor.RED));
                return;
            }
            if (!economy.withdraw(p.getUniqueId(), buy)) {
                p.sendMessage(Component.text("Недостаточно монет!", NamedTextColor.RED));
                p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return;
            }
            ItemStack purchased = new ItemStack(mat, amt);
            Map<Integer, ItemStack> leftover = p.getInventory().addItem(purchased);
            if (!leftover.isEmpty()) {
                for (ItemStack drop : leftover.values()) {
                    p.getWorld().dropItemNaturally(p.getLocation(), drop);
                }
            }
            plugin.getLogger().info("[SHOP BUY] Игрок " + p.getName() + " (" + p.getUniqueId() + ") купил "
                    + mat.name() + " x" + amt + " за " + economy.format(buy)
                    + " | Остаток: " + economy.format(economy.getBalance(p.getUniqueId())));
            p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.2f);
            p.sendMessage(Component.text("Куплено " + mat.name() + " x" + amt + " за " + economy.format(buy), NamedTextColor.GREEN));
        } else if (e.isRightClick() && sell > 0) {
            if (Double.isNaN(sell) || Double.isInfinite(sell)) return;
            ItemStack probe = new ItemStack(mat);
            if (!p.getInventory().containsAtLeast(probe, amt)) {
                p.sendMessage(Component.text("У вас нет " + amt + " шт. этого предмета!", NamedTextColor.RED));
                p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 0.8f, 1.0f);
                return;
            }
            Map<Integer, ItemStack> unremoved = p.getInventory().removeItem(new ItemStack(mat, amt));
            if (!unremoved.isEmpty()) {
                p.sendMessage(Component.text("Не удалось списать предметы из инвентаря!", NamedTextColor.RED));
                return;
            }
            economy.deposit(p.getUniqueId(), sell);
            plugin.getLogger().info("[SHOP SELL] Игрок " + p.getName() + " (" + p.getUniqueId() + ") продал "
                    + mat.name() + " x" + amt + " за " + economy.format(sell)
                    + " | Баланс: " + economy.format(economy.getBalance(p.getUniqueId())));
            p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.5f);
            p.sendMessage(Component.text("Продано " + mat.name() + " x" + amt + " за " + economy.format(sell), NamedTextColor.GOLD));
        }
    }
}
