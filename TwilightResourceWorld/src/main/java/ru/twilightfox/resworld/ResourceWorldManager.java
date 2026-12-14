package ru.twilightfox.resworld;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import java.io.File;
import java.util.concurrent.ThreadLocalRandom;

public final class ResourceWorldManager {

    private final TwilightResourceWorldPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public ResourceWorldManager(TwilightResourceWorldPlugin plugin) {
        this.plugin = plugin;
    }

    public String getWorldName() {
        return plugin.getConfig().getString("world-name", "resource_world");
    }

    public World ensureWorldLoaded() {
        String name = getWorldName();
        World world = Bukkit.getWorld(name);
        if (world == null) {
            WorldCreator wc = new WorldCreator(name);
            wc.environment(World.Environment.NORMAL);
            wc.type(WorldType.NORMAL);
            world = wc.createWorld();
        }
        if (world != null) {
            double size = plugin.getConfig().getDouble("border-size", 10000.0);
            WorldBorder border = world.getWorldBorder();
            border.setCenter(0.0, 0.0);
            border.setSize(size);
        }
        return world;
    }

    private boolean isSafeSpot(World w, int x, int y, int z) {
        int minY = w.getMinHeight();
        int maxY = w.getMaxHeight();
        if (y <= minY + 1 || y >= maxY - 2) {
            return false;
        }
        Block ground = w.getBlockAt(x, y, z);
        if (!ground.getType().isSolid() || ground.isLiquid()) {
            return false;
        }
        Material mat = ground.getType();
        if (mat == Material.LAVA || mat == Material.MAGMA_BLOCK || mat == Material.CACTUS
                || mat == Material.FIRE || mat == Material.SOUL_FIRE || mat == Material.CAMPFIRE
                || mat == Material.SOUL_CAMPFIRE || mat == Material.POWDER_SNOW || mat == Material.SWEET_BERRY_BUSH) {
            return false;
        }

        Block feet = ground.getRelative(BlockFace.UP);
        Block head = feet.getRelative(BlockFace.UP);
        if (!feet.isPassable() || feet.isLiquid() || !head.isPassable() || head.isLiquid()) {
            return false;
        }
        Material feetMat = feet.getType();
        Material headMat = head.getType();
        return feetMat != Material.LAVA && feetMat != Material.FIRE && feetMat != Material.SOUL_FIRE
                && feetMat != Material.POWDER_SNOW && headMat != Material.LAVA && headMat != Material.POWDER_SNOW;
    }

    public boolean teleportRandomSafe(Player p) {
        World w = ensureWorldLoaded();
        if (w == null) {
            p.sendMessage(Component.text("❌ Ресурсный мир сейчас недоступен.", NamedTextColor.RED));
            return false;
        }
        int borderHalf = Math.max(200, (int) (plugin.getConfig().getDouble("border-size", 10000.0) / 2.0) - 64);
        int radius = Math.min(borderHalf, Math.max(200, plugin.getConfig().getInt("rtp-radius", 4500)));

        for (int attempt = 0; attempt < 35; attempt++) {
            int x = ThreadLocalRandom.current().nextInt(-radius, radius + 1);
            int z = ThreadLocalRandom.current().nextInt(-radius, radius + 1);
            w.getChunkAt(x >> 4, z >> 4);
            int y = w.getHighestBlockYAt(x, z, HeightMap.MOTION_BLOCKING_NO_LEAVES);
            if (!isSafeSpot(w, x, y, z)) {
                continue;
            }

            Location target = new Location(w, x + 0.5, y + 1.0, z + 0.5);
            p.setFallDistance(0.0f);
            p.setInvulnerable(true);
            p.teleport(target);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (p.isOnline()) {
                    p.setInvulnerable(false);
                }
            }, 60L);

            p.playSound(target, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.1f);
            String notice = plugin.getConfig().getString("wipe-notice", "");
            if (!notice.isEmpty()) p.sendMessage(mm.deserialize(notice));
            return true;
        }
        p.sendMessage(Component.text("Не удалось найти безопасную точку, попробуйте ещё раз.", NamedTextColor.RED));
        return false;
    }

    public void resetResourceWorld(Player initiator) {
        String name = getWorldName();
        World w = Bukkit.getWorld(name);
        World fallback = Bukkit.getWorlds().get(0);

        Bukkit.broadcast(Component.text("⚠ Внимание! Начинается плановый сброс (вайп) ресурсного мира '" + name + "'!", NamedTextColor.GOLD));

        int evacuated = 0;
        if (w != null) {
            for (Player p : w.getPlayers()) {
                p.setFallDistance(0.0f);
                p.teleport(fallback.getSpawnLocation());
                p.sendMessage(Component.text("⚠ Ресурсный мир перезагружается (вайп)! Вы перенесены на спавн.", NamedTextColor.YELLOW));
                evacuated++;
            }
            if (!Bukkit.unloadWorld(w, false)) {
                String err = "❌ Не удалось выгрузить ресурсный мир '" + name + "' перед сбросом!";
                plugin.getLogger().warning(err);
                if (initiator != null) initiator.sendMessage(Component.text(err, NamedTextColor.RED));
                return;
            }
        }

        File folder = new File(Bukkit.getWorldContainer(), name);
        deleteRecursive(folder);

        World recreated = ensureWorldLoaded();
        if (recreated != null) {
            Bukkit.broadcast(Component.text("✦ Ресурсный мир '" + name + "' успешно обновлён! Используйте /rtp для поиска ресурсов.", NamedTextColor.GREEN));
            if (initiator != null) {
                initiator.sendMessage(Component.text("✦ Сброс завершён! Эвакуировано игроков: " + evacuated + ".", NamedTextColor.GREEN));
            }
        } else if (initiator != null) {
            initiator.sendMessage(Component.text("❌ Ошибка при повторной генерации мира '" + name + "'.", NamedTextColor.RED));
        }
    }

    private void deleteRecursive(File file) {
        if (file == null || !file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteRecursive(child);
        }
        file.delete();
    }
}
