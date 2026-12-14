package ru.twilightfox.races;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.potion.*;
import org.bukkit.util.Vector;
import java.util.*;

public final class RaceAbilityListener implements Listener {

    private final TwilightRacesPlugin plugin;
    private final RaceManager races;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public RaceAbilityListener(TwilightRacesPlugin plugin, RaceManager races) {
        this.plugin = plugin;
        this.races = races;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMobKill(EntityDeathEvent e) {
        Player killer = e.getEntity().getKiller();
        if (killer != null) {
            races.addRaceXp(killer, e.getEntity() instanceof Monster ? 15 : 5);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onOreMine(BlockBreakEvent e) {
        if (e.getBlock().getType().name().endsWith("_ORE")) {
            races.addRaceXp(e.getPlayer(), 8);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onSwapHand(PlayerSwapHandItemsEvent e) {
        Player p = e.getPlayer();
        if (!p.isSneaking()) return;
        String raceId = races.getPlayerRace(p.getUniqueId());
        if (raceId == null) return;

        e.setCancelled(true);
        long now = System.currentTimeMillis();
        long cdMs = plugin.getConfig().getInt("ability-cooldown-seconds", 40) * 1000L;
        long left = cooldowns.getOrDefault(p.getUniqueId(), 0L) - now;
        if (left > 0) {
            p.sendActionBar(Component.text("⏳ Перезарядка способности: " + ((left / 1000) + 1) + " сек.", NamedTextColor.RED));
            return;
        }

        cooldowns.put(p.getUniqueId(), now + cdMs);
        int lvl = races.getPlayerLevel(p.getUniqueId());
        activateAbility(p, raceId, lvl);
    }

    private void activateAbility(Player p, String raceId, int lvl) {
        World w = p.getWorld();
        Location loc = p.getLocation();
        int bonusTicks = (lvl - 1) * 20;
        int amp = lvl >= 7 ? 2 : 1;

        switch (raceId) {
            case "human" -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 160 + bonusTicks, amp));
                p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 160 + bonusTicks, 0));
                w.spawnParticle(Particle.HAPPY_VILLAGER, loc.add(0, 1, 0), 20, 0.5, 0.5, 0.5);
                p.sendActionBar(Component.text("✦ Воодушевление (ур. " + lvl + ")!", NamedTextColor.WHITE));
            }
            case "elf" -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 160 + bonusTicks, 0));
                p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 140 + bonusTicks, 0));
                p.setVelocity(new Vector(0, 0.75, 0));
                w.spawnParticle(Particle.SPORE_BLOSSOM_AIR, loc.add(0, 1, 0), 25, 0.5, 0.5, 0.5);
                p.sendActionBar(Component.text("✦ Зов природы (ур. " + lvl + ")!", NamedTextColor.GREEN));
            }
            case "dwarf" -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 200 + bonusTicks, amp));
                p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 200 + bonusTicks, 0));
                pushEnemies(p, 4.5, 1.1);
                w.spawnParticle(Particle.CRIT, loc.add(0, 1, 0), 25, 0.5, 0.5, 0.5);
                p.sendActionBar(Component.text("✦ Каменная кожа (ур. " + lvl + ")!", NamedTextColor.GOLD));
            }
            case "kitsune" -> {
                p.setVelocity(loc.getDirection().setY(0.25).normalize().multiply(1.45 + (lvl * 0.04)));
                p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 180 + bonusTicks, 0));
                affectEnemies(p, 4.0, t -> t.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0)));
                w.spawnParticle(Particle.SOUL_FIRE_FLAME, loc.add(0, 1, 0), 25, 0.4, 0.4, 0.4, 0.05);
                p.sendActionBar(Component.text("✦ Сумеречный рывок (ур. " + lvl + ")!", NamedTextColor.LIGHT_PURPLE));
            }
            case "demon" -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 160 + bonusTicks, amp));
                affectEnemies(p, 5.0, t -> t.setFireTicks(80 + bonusTicks));
                w.spawnParticle(Particle.FLAME, loc.add(0, 1, 0), 30, 0.6, 0.5, 0.6, 0.05);
                p.sendActionBar(Component.text("✦ Адский всплеск (ур. " + lvl + ")!", NamedTextColor.DARK_RED));
            }
            case "high_elf" -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 180 + bonusTicks, amp));
                affectEnemies(p, 7.0, t -> t.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 160, 0)));
                w.spawnParticle(Particle.END_ROD, loc.add(0, 1, 0), 25, 0.6, 0.6, 0.6, 0.04);
                p.sendActionBar(Component.text("✦ Арканный щит (ур. " + lvl + ")!", NamedTextColor.AQUA));
            }
            case "golem" -> {
                pushEnemies(p, 5.5, 1.4);
                affectEnemies(p, 5.5, t -> t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 2)));
                w.spawnParticle(Particle.BLOCK, loc, 35, 1.5, 0.2, 1.5, Material.STONE.createBlockData());
                p.sendActionBar(Component.text("✦ Землетрясение (ур. " + lvl + ")!", NamedTextColor.GRAY));
            }
            case "triton" -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 180 + bonusTicks, amp));
                p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 160 + bonusTicks, 1));
                w.spawnParticle(Particle.SPLASH, loc.add(0, 1, 0), 35, 0.7, 0.5, 0.7);
                p.sendActionBar(Component.text("✦ Приливная волна (ур. " + lvl + ")!", NamedTextColor.DARK_AQUA));
            }
            case "vampire" -> {
                affectEnemies(p, 5.0, t -> {
                    t.damage(3.0 + lvl * 0.4, p);
                    p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + 2.0));
                });
                w.spawnParticle(Particle.DAMAGE_INDICATOR, loc.add(0, 1, 0), 20, 0.6, 0.5, 0.6);
                p.sendActionBar(Component.text("✦ Жажда крови (ур. " + lvl + ")!", NamedTextColor.RED));
            }
            case "werewolf" -> {
                p.setVelocity(loc.getDirection().setY(0.3).normalize().multiply(1.3));
                p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 160 + bonusTicks, amp));
                p.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 160 + bonusTicks, 1));
                w.spawnParticle(Particle.CRIT, loc.add(0, 1, 0), 25, 0.5, 0.5, 0.5);
                p.sendActionBar(Component.text("✦ Звериный натиск (ур. " + lvl + ")!", NamedTextColor.YELLOW));
            }
            case "dragonborn" -> {
                affectEnemies(p, 6.0, t -> {
                    t.setFireTicks(120 + bonusTicks);
                    t.damage(4.0 + lvl * 0.5, p);
                });
                w.spawnParticle(Particle.DRAGON_BREATH, loc.add(0, 1.2, 0), 40, 1.2, 0.4, 1.2, 0.04);
                p.sendActionBar(Component.text("✦ Дыхание дракона (ур. " + lvl + ")!", NamedTextColor.GOLD));
            }
            case "fairy" -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 160 + bonusTicks, amp));
                for (Entity ent : p.getNearbyEntities(6, 4, 6)) {
                    if (ent instanceof Player ally) {
                        ally.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 160 + bonusTicks, 1));
                    }
                }
                w.spawnParticle(Particle.HEART, loc.add(0, 1.2, 0), 20, 0.8, 0.5, 0.8);
                p.sendActionBar(Component.text("✦ Сияние жизни (ур. " + lvl + ")!", NamedTextColor.LIGHT_PURPLE));
            }
            case "necromancer" -> {
                affectEnemies(p, 6.0, t -> {
                    t.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 100 + bonusTicks, 1));
                    t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100 + bonusTicks, 1));
                });
                w.spawnParticle(Particle.SMOKE, loc.add(0, 1, 0), 35, 1.0, 0.5, 1.0, 0.04);
                p.sendActionBar(Component.text("✦ Проклятие тьмы (ур. " + lvl + ")!", NamedTextColor.DARK_PURPLE));
            }
        }
        w.playSound(p.getLocation(), Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1.0f, 1.2f);
    }

    private void pushEnemies(Player p, double radius, double power) {
        Location c = p.getLocation();
        for (Entity ent : p.getNearbyEntities(radius, 3, radius)) {
            if (ent instanceof LivingEntity target && !target.equals(p)) {
                Vector push = target.getLocation().toVector().subtract(c.toVector()).normalize().multiply(power).setY(0.45);
                target.setVelocity(push);
            }
        }
    }

    private void affectEnemies(Player p, double radius, java.util.function.Consumer<LivingEntity> action) {
        for (Entity ent : p.getNearbyEntities(radius, 3, radius)) {
            if (ent instanceof LivingEntity target && !target.equals(p)) {
                action.accept(target);
            }
        }
    }
}
