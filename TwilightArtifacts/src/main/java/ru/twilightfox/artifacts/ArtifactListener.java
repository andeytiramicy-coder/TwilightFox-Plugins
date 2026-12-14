package ru.twilightfox.artifacts;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.*;
import org.bukkit.potion.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class ArtifactListener implements Listener {

    private final TwilightArtifactsPlugin plugin;
    private final ArtifactFactory factory;
    private final Map<String, Long> cooldowns = new ConcurrentHashMap<>();
    private final Map<String, List<PotionEffect>> passiveCache = new HashMap<>();

    public ArtifactListener(TwilightArtifactsPlugin plugin, ArtifactFactory factory) {
        this.plugin = plugin;
        this.factory = factory;
        rebuildPassiveCache();
    }

    public void rebuildPassiveCache() {
        passiveCache.clear();
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("artifacts");
        if (sec == null) return;
        for (String id : sec.getKeys(false)) {
            List<PotionEffect> parsed = new ArrayList<>();
            for (String raw : sec.getStringList(id + ".passive-effects")) {
                String[] parts = raw.split(":");
                PotionEffectType type = Registry.EFFECT.get(NamespacedKey.minecraft(parts[0].trim().toLowerCase(Locale.ROOT)));
                if (type == null) type = PotionEffectType.getByName(parts[0].trim().toUpperCase(Locale.ROOT));
                if (type != null) {
                    int amp = 0;
                    if (parts.length > 1) {
                        try {
                            amp = Math.max(0, Integer.parseInt(parts[1].trim()));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    parsed.add(new PotionEffect(type, 100, amp, true, false, false));
                }
            }
            if (!parsed.isEmpty()) {
                passiveCache.put(id, List.copyOf(parsed));
            }
        }
    }

    public void applyHeldPassives(Player p) {
        if (p == null || !p.isOnline() || passiveCache.isEmpty()) return;
        PlayerInventory inv = p.getInventory();
        String mainId = factory.getArtifactId(inv.getItemInMainHand());
        if (mainId != null) {
            applyCachedEffects(p, mainId);
        }
        String offId = factory.getArtifactId(inv.getItemInOffHand());
        if (offId != null && !offId.equals(mainId)) {
            applyCachedEffects(p, offId);
        }
    }

    private void applyCachedEffects(Player p, String id) {
        List<PotionEffect> effects = passiveCache.get(id);
        if (effects == null) return;
        for (PotionEffect effect : effects) {
            PotionEffect active = p.getPotionEffect(effect.getType());
            if (active == null || active.getAmplifier() < effect.getAmplifier() || active.getDuration() <= 45) {
                p.addPotionEffect(effect);
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e) {
        String prefix = e.getPlayer().getUniqueId() + ":";
        long now = System.currentTimeMillis();
        cooldowns.entrySet().removeIf(entry -> entry.getKey().startsWith(prefix) && entry.getValue() <= now);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onUse(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (e.getHand() != EquipmentSlot.HAND && e.getHand() != EquipmentSlot.OFF_HAND) return;

        ItemStack item = e.getItem();
        if (item == null || item.getType().isAir()) return;

        String id = factory.getArtifactId(item);
        if (id == null) return;

        ConfigurationSection ab = plugin.getConfig().getConfigurationSection("artifacts." + id + ".ability");
        if (ab == null) return;
        String type = ab.getString("type", "");
        if (type.isEmpty()) return;

        e.setCancelled(true);
        Player p = e.getPlayer();

        if (p.hasCooldown(item.getType())) {
            int remTicks = p.getCooldown(item.getType());
            int remSec = Math.max(1, (remTicks + 19) / 20);
            p.sendActionBar(Component.text("⏳ Перезарядка артефакта: " + remSec + " сек.", NamedTextColor.RED));
            return;
        }

        String cdKey = p.getUniqueId() + ":" + id;
        long now = System.currentTimeMillis();
        long left = cooldowns.getOrDefault(cdKey, 0L) - now;
        if (left > 0) {
            p.sendActionBar(Component.text("⏳ Перезарядка артефакта: " + ((left / 1000) + 1) + " сек.", NamedTextColor.RED));
            return;
        }

        int cdSeconds = Math.max(1, ab.getInt("cooldown", 30));
        cooldowns.put(cdKey, now + cdSeconds * 1000L);
        p.setCooldown(item.getType(), cdSeconds * 20);
        triggerAbility(p, type);
    }

    private void triggerAbility(Player p, String type) {
        World w = p.getWorld();
        Location loc = p.getLocation();
        switch (type.toUpperCase(Locale.ROOT)) {
            case "FOX_VEIL" -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 200, 0));
                p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 1));
                w.spawnParticle(Particle.SOUL_FIRE_FLAME, loc.clone().add(0, 1, 0), 25, 0.4, 0.4, 0.4, 0.04);
                p.sendActionBar(Component.text("✦ Сумеречная вуаль активирована!", NamedTextColor.LIGHT_PURPLE));
            }
            case "TITAN_GUARD" -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 240, 1));
                p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 240, 0));
                w.spawnParticle(Particle.TOTEM_OF_UNDYING, loc.clone().add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0.1);
                p.sendActionBar(Component.text("✦ Щит Титана активирован!", NamedTextColor.GOLD));
            }
            case "SHADOW_DASH" -> {
                p.setVelocity(loc.getDirection().setY(0.25).normalize().multiply(1.55));
                w.spawnParticle(Particle.SMOKE, loc.clone().add(0, 1, 0), 25, 0.3, 0.3, 0.3, 0.05);
                p.sendActionBar(Component.text("✦ Теневой скачок!", NamedTextColor.DARK_PURPLE));
            }
            case "SUNSET_WAVE" -> {
                for (Entity ent : p.getNearbyEntities(5, 3, 5)) {
                    if (ent instanceof LivingEntity target && !target.equals(p)) {
                        target.setFireTicks(100);
                        target.damage(6.0, p);
                    }
                }
                w.spawnParticle(Particle.FLAME, loc.clone().add(0, 1, 0), 40, 1.8, 0.3, 1.8, 0.05);
                p.sendActionBar(Component.text("✦ Огненная волна Заката!", NamedTextColor.RED));
            }
            case "PHOENIX_HEAL" -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 160, 1));
                w.spawnParticle(Particle.HEART, loc.clone().add(0, 1.2, 0), 15, 0.5, 0.4, 0.5);
                p.sendActionBar(Component.text("✦ Пламенное исцеление Феникса!", NamedTextColor.LIGHT_PURPLE));
            }
        }
        w.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 0.8f, 1.4f);
    }
}
