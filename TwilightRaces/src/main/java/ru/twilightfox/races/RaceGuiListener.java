package ru.twilightfox.races;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public final class RaceGuiListener implements Listener {

    private final TwilightRacesPlugin plugin;
    private final RaceManager races;

    public RaceGuiListener(TwilightRacesPlugin plugin, RaceManager races) {
        this.plugin = plugin;
        this.races = races;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        if (!races.hasRace(p.getUniqueId())) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (p.isOnline() && !races.hasRace(p.getUniqueId())) races.openRaceGui(p);
            }, 15L);
        } else {
            races.applyPassives(p);
        }
    }

    @EventHandler
    public void onGuiClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        String title = PlainTextComponentSerializer.plainText().serialize(e.getView().title());
        if (!RaceManager.GUI_TITLE.equals(title)) return;
        e.setCancelled(true);

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;
        var pdc = clicked.getItemMeta().getPersistentDataContainer();
        Integer page = pdc.get(races.pageKey, PersistentDataType.INTEGER);
        if (page != null) {
            races.openRaceGui(p, page);
            return;
        }
        String raceId = pdc.get(races.raceIdKey, PersistentDataType.STRING);
        if (raceId == null) return;

        races.setPlayerRace(p, raceId);
        p.closeInventory();
        p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.1f);
        p.sendMessage(Component.text("✦ Вы выбрали расу: " + races.getRaceDisplayName(raceId) + "! (Shift+F — активный навык)", NamedTextColor.GOLD));
    }

    @EventHandler
    public void onGuiClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player p)) return;
        String title = PlainTextComponentSerializer.plainText().serialize(e.getView().title());
        if (RaceManager.GUI_TITLE.equals(title) && !races.hasRace(p.getUniqueId())) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (p.isOnline() && !races.hasRace(p.getUniqueId())) races.openRaceGui(p);
            }, 10L);
        }
    }
}
