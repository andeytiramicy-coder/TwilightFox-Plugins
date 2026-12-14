package ru.twilightfox.professions;

import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.*;
import java.util.*;

public final class ProfessionListener implements Listener {

    private final TwilightProfessionsPlugin plugin;
    private final SmithingSystem smithing;
    private final AlchemySystem alchemy;
    private final EnchantSystem enchanting;

    public ProfessionListener(TwilightProfessionsPlugin plugin, SmithingSystem smithing, AlchemySystem alchemy, EnchantSystem enchanting) {
        this.plugin = plugin;
        this.smithing = smithing;
        this.alchemy = alchemy;
        this.enchanting = enchanting;
    }

    private String getEnchants(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return "";
        return item.getItemMeta().getPersistentDataContainer().getOrDefault(enchanting.enchantKey, PersistentDataType.STRING, "");
    }

    @EventHandler
    public void onEnchantGuiClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        String title = PlainTextComponentSerializer.plainText().serialize(e.getView().title());
        if (!EnchantSystem.GUI_TITLE.equals(title)) return;
        e.setCancelled(true);
        ItemStack it = e.getCurrentItem();
        if (it == null || !it.hasItemMeta()) return;
        String id = it.getItemMeta().getPersistentDataContainer().get(enchanting.enchantKey, PersistentDataType.STRING);
        if (id != null) enchanting.applyEnchant(p, id);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAlchemyInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND || e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block b = e.getClickedBlock();
        if (b == null || b.getType() != Material.BREWING_STAND) return;
        Player p = e.getPlayer();
        if (!p.isSneaking()) return;
        ItemStack main = p.getInventory().getItemInMainHand();
        ItemStack off = p.getInventory().getItemInOffHand();
        if (main.getType() == Material.POTION && off.getType() != Material.AIR) {
            if (alchemy.enhancePotion(p, main, off.getType())) {
                e.setCancelled(true);
                off.setAmount(off.getAmount() - 1);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCombat(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player att && e.getEntity() instanceof LivingEntity target) {
            String ench = getEnchants(att.getInventory().getItemInMainHand());
            if (ench.contains("vampirism")) {
                double maxHp = att.getMaxHealth();
                att.setHealth(Math.min(maxHp, att.getHealth() + Math.max(0.5, e.getFinalDamage() * 0.2)));
            }
        }
        if (e.getEntity() instanceof Player def && e.getDamager() instanceof LivingEntity att) {
            for (ItemStack armor : def.getInventory().getArmorContents()) {
                if (getEnchants(armor).contains("fireshield")) {
                    att.setFireTicks(80);
                    break;
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        String ench = getEnchants(p.getInventory().getItemInMainHand());
        Block b = e.getBlock();
        if (ench.contains("autosmelt")) {
            Material smelted = switch (b.getType()) {
                case IRON_ORE, DEEPSLATE_IRON_ORE -> Material.IRON_INGOT;
                case GOLD_ORE, DEEPSLATE_GOLD_ORE -> Material.GOLD_INGOT;
                case COPPER_ORE, DEEPSLATE_COPPER_ORE -> Material.COPPER_INGOT;
                case ANCIENT_DEBRIS -> Material.NETHERITE_SCRAP;
                default -> null;
            };
            if (smelted != null) {
                e.setDropItems(false);
                b.getWorld().dropItemNaturally(b.getLocation().add(0.5, 0.5, 0.5), new ItemStack(smelted));
            }
        }
        if (ench.contains("lumberjack") && b.getType().name().endsWith("_LOG")) {
            Block up = b.getRelative(BlockFace.UP);
            int cut = 0;
            while (up.getType() == b.getType() && cut++ < 16) {
                up.breakNaturally(p.getInventory().getItemInMainHand());
                up = up.getRelative(BlockFace.UP);
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (!e.hasChangedBlock()) return;
        Player p = e.getPlayer();
        ItemStack boots = p.getInventory().getBoots();
        if (getEnchants(boots).contains("swiftstep")) {
            p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0, true, false, false));
        }
    }
}
