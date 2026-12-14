package ru.twilightfox.events;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public final class EventListener implements Listener {

    private final TwilightEventsPlugin plugin;
    private final EventManager events;

    public EventListener(TwilightEventsPlugin plugin, EventManager events) {
        this.plugin = plugin;
        this.events = events;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBossDamage(EntityDamageByEntityEvent e) {
        if (events.getActiveType() != EventManager.EventType.MYTHIC_BOSS) return;
        if (events.getActiveBoss() != null && e.getEntity().equals(events.getActiveBoss()) && e.getDamager() instanceof Player p) {
            events.recordBossDamage(p.getUniqueId(), e.getFinalDamage());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGoldRushMine(BlockBreakEvent e) {
        if (events.getActiveType() != EventManager.EventType.GOLD_RUSH) return;
        Block b = e.getBlock();
        if (b.getType().name().endsWith("_ORE")) {
            for (ItemStack drop : b.getDrops(e.getPlayer().getInventory().getItemInMainHand())) {
                b.getWorld().dropItemNaturally(b.getLocation().add(0.5, 0.5, 0.5), drop);
            }
            e.setExpToDrop(e.getExpToDrop() * 2);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSmugglerChestOpen(PlayerInteractEvent e) {
        if (events.getActiveType() != EventManager.EventType.SMUGGLER_CHEST) return;
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK || e.getClickedBlock() == null) return;
        Location loc = events.getEventLoc();
        if (loc != null && e.getClickedBlock().getLocation().equals(loc.getBlock().getLocation())) {
            long left = events.getUnlockAtMs() - System.currentTimeMillis();
            if (left > 0) {
                e.setCancelled(true);
                e.getPlayer().sendActionBar(Component.text("🔒 Сундук контрабандиста откроется через " + ((left / 1000) + 1) + " сек.!", NamedTextColor.RED));
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChatReaction(AsyncChatEvent e) {
        if (events.getActiveType() != EventManager.EventType.CHAT_REACTION) return;
        String target = events.getReactionWord();
        if (target == null) return;
        String msg = PlainTextComponentSerializer.plainText().serialize(e.message()).trim();
        if (msg.equalsIgnoreCase(target)) {
            Player winner = e.getPlayer();
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (events.getActiveType() == EventManager.EventType.CHAT_REACTION) {
                    Bukkit.broadcast(Component.text("⚡ " + winner.getName() + " первым написал слово '" + target + "' и победил!", NamedTextColor.GREEN));
                    events.giveRewards(winner);
                    events.stopCurrentEvent(false);
                }
            });
        }
    }
}
