package ru.twilightfox.hub;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public final class HubListener implements Listener {

    private final TwilightHubPlugin plugin;
    private final HubGuiManager gui;

    public HubListener(TwilightHubPlugin plugin, HubGuiManager gui) {
        this.plugin = plugin;
        this.gui = gui;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (plugin.getConfig().getBoolean("compass.give-on-first-join", true)) {
            gui.giveCompass(e.getPlayer(), false);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onCompassUse(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (gui.isCompass(e.getItem())) {
            e.setCancelled(true);
            Player p = e.getPlayer();
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.3f);
            gui.openMainMenu(p);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCompassDrop(PlayerDropItemEvent e) {
        if (gui.isCompass(e.getItemDrop().getItemStack())) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMenuClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (gui.isCompass(e.getCurrentItem()) && !p.hasPermission("twilighthub.admin")) {
            e.setCancelled(true);
        }
        String title = PlainTextComponentSerializer.plainText().serialize(e.getView().title());
        if (!title.equals(gui.getMainTitlePlain()) && !title.equals(gui.getRecipesTitlePlain())) return;
        e.setCancelled(true);

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;
        String cmd = clicked.getItemMeta().getPersistentDataContainer().get(gui.cmdKey, PersistentDataType.STRING);
        if (cmd != null && !cmd.isEmpty()) {
            p.closeInventory();
            p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.2f);
            p.performCommand(cmd);
        }
    }
}
