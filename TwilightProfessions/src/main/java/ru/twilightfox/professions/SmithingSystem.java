package ru.twilightfox.professions;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.*;

public final class SmithingSystem {

    private final TwilightProfessionsPlugin plugin;
    public final NamespacedKey temperKey;

    public SmithingSystem(TwilightProfessionsPlugin plugin) {
        this.plugin = plugin;
        this.temperKey = new NamespacedKey(plugin, "temper_level");
    }

    public void temperHeldItem(Player p) {
        if (!plugin.getConfig().getBoolean("smithing.enabled", true)) return;
        ItemStack item = p.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR || item.getType().getMaxDurability() <= 0) {
            p.sendMessage(Component.text("Возьмите в основную руку оружие, инструмент или броню!", NamedTextColor.RED));
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        int max = plugin.getConfig().getInt("smithing.max-temper-level", 5);
        int cur = meta.getPersistentDataContainer().getOrDefault(temperKey, PersistentDataType.INTEGER, 0);
        if (cur >= max) {
            p.sendMessage(Component.text("Предмет уже закалён до максимума (+" + max + ")!", NamedTextColor.YELLOW));
            return;
        }

        Material catMat = Material.matchMaterial(plugin.getConfig().getString("smithing.catalyst", "NETHERITE_SCRAP"));
        if (catMat == null) catMat = Material.NETHERITE_SCRAP;
        if (!p.getInventory().containsAtLeast(new ItemStack(catMat), 1)) {
            p.sendMessage(Component.text("Для закалки требуется: " + catMat.name() + " x1", NamedTextColor.RED));
            return;
        }

        p.getInventory().removeItem(new ItemStack(catMat, 1));
        int next = cur + 1;
        meta.getPersistentDataContainer().set(temperKey, PersistentDataType.INTEGER, next);

        boolean isArmor = item.getType().name().endsWith("_HELMET") || item.getType().name().endsWith("_CHESTPLATE")
                || item.getType().name().endsWith("_LEGGINGS") || item.getType().name().endsWith("_BOOTS");
        NamespacedKey modKey = new NamespacedKey(plugin, "smithing_bonus");
        if (isArmor) {
            meta.removeAttributeModifier(Attribute.ARMOR);
            double bonus = next * plugin.getConfig().getDouble("smithing.armor-bonus-per-level", 1.0);
            meta.addAttributeModifier(Attribute.ARMOR, new AttributeModifier(modKey, bonus, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.ARMOR));
        } else {
            meta.removeAttributeModifier(Attribute.ATTACK_DAMAGE);
            double bonus = next * plugin.getConfig().getDouble("smithing.damage-bonus-per-level", 1.5);
            meta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(modKey, bonus, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
        }

        List<Component> lore = meta.hasLore() && meta.lore() != null ? new ArrayList<>(Objects.requireNonNull(meta.lore())) : new ArrayList<>();
        lore.removeIf(c -> c.toString().contains("Закалка кузнеца"));
        lore.add(Component.text("⚒ Закалка кузнеца: +" + next + "/" + max, NamedTextColor.GOLD));
        meta.lore(lore);
        item.setItemMeta(meta);

        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.2f);
        p.getWorld().spawnParticle(Particle.LAVA, p.getLocation().add(0, 1, 0), 12, 0.3, 0.3, 0.3);
        p.sendMessage(Component.text("⚒ Предмет закалён до +" + next + "!", NamedTextColor.GREEN));
        plugin.addXp(p, "smithing", plugin.getConfig().getInt("smithing.xp-per-temper", 25));
    }
}
