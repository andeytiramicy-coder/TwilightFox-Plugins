package ru.twilightfox.crafts;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;

public final class CraftItemListener implements Listener {

    private final TwilightCraftsPlugin plugin;
    private final CustomRecipeManager recipes;

    public CraftItemListener(TwilightCraftsPlugin plugin, CustomRecipeManager recipes) {
        this.plugin = plugin;
        this.recipes = recipes;
    }

    private String getType(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(recipes.typeKey, PersistentDataType.STRING);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareCraft(PrepareItemCraftEvent e) {
        CraftingInventory inv = e.getInventory();
        for (ItemStack matrixItem : inv.getMatrix()) {
            if (recipes.isCustomCraftItem(matrixItem)) {
                inv.setResult(null);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onWorkbenchClick(InventoryClickEvent e) {
        Inventory top = e.getView().getTopInventory();
        InventoryType topType = top.getType();
        if (topType != InventoryType.WORKBENCH && topType != InventoryType.CRAFTING) {
            return;
        }

        if (e.getSlotType() == InventoryType.SlotType.RESULT) {
            ItemStack result = e.getCurrentItem();
            if (!recipes.isCustomCraftItem(result)) return;

            if (e.getClick() == ClickType.NUMBER_KEY || e.getClick() == ClickType.SWAP_OFFHAND
                    || e.getClick() == ClickType.DROP || e.getClick() == ClickType.CONTROL_DROP) {
                e.setCancelled(true);
                return;
            }
            if (e.isShiftClick() && e.getWhoClicked() instanceof Player p && p.getInventory().firstEmpty() == -1) {
                e.setCancelled(true);
                p.sendActionBar(Component.text("⚠ Освободите слот в инвентаре для массового крафта!", NamedTextColor.RED));
                return;
            }
        }

        if (e.getClickedInventory() != null && e.getClickedInventory().equals(top) && e.getSlot() > 0) {
            ItemStack cursor = e.getCursor();
            if (recipes.isCustomCraftItem(cursor)) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onWorkbenchDrag(InventoryDragEvent e) {
        InventoryType topType = e.getView().getTopInventory().getType();
        if (topType != InventoryType.WORKBENCH && topType != InventoryType.CRAFTING) {
            return;
        }
        if (recipes.isCustomCraftItem(e.getOldCursor())) {
            for (int rawSlot : e.getRawSlots()) {
                if (rawSlot < e.getView().getTopInventory().getSize()) {
                    e.setCancelled(true);
                    return;
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFramePlace(HangingPlaceEvent e) {
        if (!(e.getEntity() instanceof ItemFrame frame)) return;
        String t = getType(e.getItemStack());
        if ("invis_frame".equals(t) || "invis_glow_frame".equals(t)) {
            frame.setVisible(false);
            frame.getPersistentDataContainer().set(recipes.typeKey, PersistentDataType.STRING, t);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFrameBreak(HangingBreakEvent e) {
        if (!(e.getEntity() instanceof ItemFrame frame)) return;
        String t = frame.getPersistentDataContainer().get(recipes.typeKey, PersistentDataType.STRING);
        if (!"invis_frame".equals(t) && !"invis_glow_frame".equals(t)) return;

        e.setCancelled(true);
        Location loc = frame.getLocation();
        ItemStack inside = frame.getItem();
        if (inside != null && inside.getType() != Material.AIR) {
            loc.getWorld().dropItemNaturally(loc, inside.clone());
        }
        boolean glow = "invis_glow_frame".equals(t);
        frame.remove();
        loc.getWorld().dropItemNaturally(loc, recipes.createInvisFrame(glow, 1));
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onCrystalUse(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack item = e.getItem();
        if (!"race_crystal".equals(getType(item))) return;

        e.setCancelled(true);
        Player p = e.getPlayer();
        if (plugin.getConfig().getBoolean("race-crystal.consume-on-use", true)) {
            item.setAmount(item.getAmount() - 1);
        }
        String cmd = plugin.getConfig().getString("race-crystal.command", "race gui {player}").replace("{player}", p.getName());
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        p.getWorld().playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.2f);
        p.sendMessage(Component.text("✦ Кристалл смены расы активирован!", NamedTextColor.LIGHT_PURPLE));
    }
}
