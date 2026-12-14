package ru.twilightfox.professions;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public final class AlchemySystem {

    private final TwilightProfessionsPlugin plugin;

    public AlchemySystem(TwilightProfessionsPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean enhancePotion(Player p, ItemStack potionItem, Material catalyst) {
        if (!plugin.getConfig().getBoolean("alchemy.enabled", true)) return false;
        List<String> allowed = plugin.getConfig().getStringList("alchemy.catalysts");
        if (!allowed.contains(catalyst.name())) return false;
        if (!(potionItem.getItemMeta() instanceof PotionMeta meta)) return false;

        List<PotionEffect> effects = new ArrayList<>(meta.getCustomEffects());
        if (effects.isEmpty() && meta.getBasePotionType() != null) {
            effects.addAll(meta.getBasePotionType().getPotionEffects());
        }
        if (effects.isEmpty()) return false;

        double mult = plugin.getConfig().getDouble("alchemy.duration-multiplier", 1.5);
        double chance = plugin.getConfig().getDouble("alchemy.amplifier-boost-chance", 0.35);

        meta.clearCustomEffects();
        for (PotionEffect eff : effects) {
            int dur = (int) Math.round(eff.getDuration() * mult);
            int amp = eff.getAmplifier() + (ThreadLocalRandom.current().nextDouble() < chance ? 1 : 0);
            meta.addCustomEffect(new PotionEffect(eff.getType(), dur, amp), true);
        }

        List<Component> lore = meta.hasLore() && meta.lore() != null ? new ArrayList<>(Objects.requireNonNull(meta.lore())) : new ArrayList<>();
        lore.add(Component.text("⚗ Усилено алхимиком (" + catalyst.name() + ")", NamedTextColor.LIGHT_PURPLE));
        meta.lore(lore);
        potionItem.setItemMeta(meta);

        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_BREWING_STAND_BREW, 1.0f, 1.3f);
        p.sendMessage(Component.text("⚗ Зелье успешно усилено катализатором!", NamedTextColor.LIGHT_PURPLE));
        plugin.addXp(p, "alchemy", plugin.getConfig().getInt("alchemy.xp-per-brew", 20));
        return true;
    }
}
