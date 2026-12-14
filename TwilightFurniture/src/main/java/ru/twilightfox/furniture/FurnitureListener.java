package ru.twilightfox.furniture;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;

public final class FurnitureListener implements Listener {

    private final TwilightFurniturePlugin plugin;
    private final FurnitureManager manager;

    public FurnitureListener(TwilightFurniturePlugin plugin, FurnitureManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkLoad(ChunkLoadEvent e) {
        manager.cleanupOrphansInChunk(e.getChunk());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkUnload(ChunkUnloadEvent e) {
        for (Entity ent : e.getChunk().getEntities()) {
            if (ent instanceof ArmorStand stand && manager.isFurnitureEntity(stand)) {
                stand.eject();
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlaceOrSit(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND || e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block clicked = e.getClickedBlock();
        if (clicked == null) return;
        Player p = e.getPlayer();

        if (clicked.getType() == Material.BARRIER) {
            Location center = clicked.getLocation().add(0.5, 0.5, 0.5);
            for (Entity ent : center.getWorld().getNearbyEntities(center, 0.6, 1.5, 0.6)) {
                if (ent instanceof ArmorStand stand && manager.isFurnitureEntity(stand)) {
                    e.setCancelled(true);
                    if (!p.hasPermission("twilightfurniture.use")) {
                        p.sendActionBar(Component.text("Нет прав на использование мебели.", NamedTextColor.RED));
                        return;
                    }
                    if (stand.getPassengers().isEmpty()) {
                        stand.addPassenger(p);
                    }
                    return;
                }
            }
        }

        ItemStack hand = e.getItem();
        String id = manager.getFurnitureId(hand);
        if (id == null) return;

        e.setCancelled(true);
        if (!p.hasPermission("twilightfurniture.place") && !p.hasPermission("twilightfurniture.admin")) {
            p.sendActionBar(Component.text("Нет прав на установку 3D-мебели.", NamedTextColor.RED));
            return;
        }

        Block placeAt = clicked.getRelative(e.getBlockFace());
        if (!placeAt.getType().isAir()) return;

        if (p.getGameMode() != GameMode.CREATIVE) {
            hand.setAmount(hand.getAmount() - 1);
        }
        manager.spawnFurniture(placeAt.getLocation(), id, p.getLocation().getYaw());
        placeAt.getWorld().playSound(placeAt.getLocation(), Sound.BLOCK_WOOD_PLACE, 1.0f, 1.0f);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        Block b = e.getBlock();
        if (b.getType() != Material.BARRIER) return;

        Location center = b.getLocation().add(0.5, 0.5, 0.5);
        String foundId = null;
        for (Entity ent : center.getWorld().getNearbyEntities(center, 0.75, 1.85, 0.75)) {
            String id = ent.getPersistentDataContainer().get(manager.furnitureKey, PersistentDataType.STRING);
            if (id != null) {
                foundId = id;
                break;
            }
        }
        if (foundId != null) {
            e.setCancelled(true);
            Player p = e.getPlayer();
            if (!p.hasPermission("twilightfurniture.break") && !p.hasPermission("twilightfurniture.admin")) {
                p.sendActionBar(Component.text("Нет прав на демонтаж 3D-мебели.", NamedTextColor.RED));
                return;
            }
            manager.removeEntitiesAt(b.getLocation());
            b.setType(Material.AIR);
            ItemStack drop = manager.createFurnitureItem(foundId);
            if (drop != null && p.getGameMode() != GameMode.CREATIVE) {
                b.getWorld().dropItemNaturally(center, drop);
            }
            b.getWorld().playSound(center, Sound.BLOCK_WOOD_BREAK, 1.0f, 1.0f);
        }
    }
}
