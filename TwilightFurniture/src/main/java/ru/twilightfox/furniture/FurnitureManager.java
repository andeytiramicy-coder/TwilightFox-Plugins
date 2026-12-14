package ru.twilightfox.furniture;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;
import java.util.*;

public final class FurnitureManager {

    private final TwilightFurniturePlugin plugin;
    public final NamespacedKey furnitureKey;
    private final List<NamespacedKey> recipeKeys = new ArrayList<>();
    private final MiniMessage mm = MiniMessage.miniMessage();

    public FurnitureManager(TwilightFurniturePlugin plugin) {
        this.plugin = plugin;
        this.furnitureKey = new NamespacedKey(plugin, "furniture_id");
    }

    public void registerRecipes() {
        unregisterRecipes();
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("furniture");
        if (sec == null) return;
        for (String id : sec.getKeys(false)) {
            ConfigurationSection sub = sec.getConfigurationSection(id);
            if (sub == null) continue;
            List<String> shape = sub.getStringList("shape");
            ConfigurationSection ings = sub.getConfigurationSection("ingredients");
            if (shape.size() != 3 || ings == null) continue;

            NamespacedKey key = new NamespacedKey(plugin, "furn_" + id);
            ItemStack result = createFurnitureItem(id);
            if (result == null) continue;

            ShapedRecipe recipe = new ShapedRecipe(key, result);
            recipe.shape(shape.get(0), shape.get(1), shape.get(2));
            for (String ch : ings.getKeys(false)) {
                Material mat = Material.matchMaterial(ings.getString(ch, ""));
                if (mat != null && !ch.isEmpty()) {
                    recipe.setIngredient(ch.charAt(0), mat);
                }
            }
            Bukkit.removeRecipe(key);
            Bukkit.addRecipe(recipe);
            recipeKeys.add(key);
        }
    }

    public void unregisterRecipes() {
        recipeKeys.forEach(Bukkit::removeRecipe);
        recipeKeys.clear();
    }

    public boolean isFurnitureEntity(Entity ent) {
        return ent != null && ent.getPersistentDataContainer().has(furnitureKey, PersistentDataType.STRING);
    }

    public ItemStack createFurnitureItem(String id) {
        ConfigurationSection sub = plugin.getConfig().getConfigurationSection("furniture." + id);
        if (sub == null) return null;
        Material mat = Material.matchMaterial(sub.getString("material", "OAK_STAIRS"));
        ItemStack it = new ItemStack(mat != null ? mat : Material.OAK_STAIRS);
        ItemMeta m = it.getItemMeta();
        if (m != null) {
            m.displayName(mm.deserialize(sub.getString("name", id)));
            m.setCustomModelData(sub.getInt("custom-model-data", 1000));
            List<Component> lore = new ArrayList<>();
            lore.add(mm.deserialize("<gray>3D-мебель TwilightFox (ПКМ по блоку — поставить)</gray>"));
            if (sub.getBoolean("sittable", false)) {
                lore.add(mm.deserialize("<yellow>Можно сесть по ПКМ</yellow>"));
            }
            m.lore(lore);
            m.getPersistentDataContainer().set(furnitureKey, PersistentDataType.STRING, id);
            it.setItemMeta(m);
        }
        return it;
    }

    public String getFurnitureId(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(furnitureKey, PersistentDataType.STRING);
    }

    public void removeEntitiesAt(Location blockLoc) {
        World w = blockLoc.getWorld();
        if (w == null) return;
        Location center = blockLoc.clone().add(0.5, 0.5, 0.5);
        for (Entity ent : w.getNearbyEntities(center, 0.75, 1.85, 0.75)) {
            if (isFurnitureEntity(ent)) {
                ent.eject();
                ent.remove();
            }
        }
    }

    public void cleanupOrphansInChunk(Chunk chunk) {
        if (chunk == null) return;
        for (Entity ent : chunk.getEntities()) {
            if (!isFurnitureEntity(ent)) continue;
            if (ent instanceof ArmorStand) {
                ent.eject();
            }
            Location loc = ent.getLocation();
            int bx = loc.getBlockX();
            int by = (ent instanceof ArmorStand) ? (int) Math.floor(loc.getY() + 1.4) : loc.getBlockY();
            int bz = loc.getBlockZ();
            if (chunk.getWorld().getBlockAt(bx, by, bz).getType() != Material.BARRIER) {
                ent.remove();
            }
        }
    }

    public void spawnFurniture(Location blockLoc, String id, float yaw) {
        ConfigurationSection sub = plugin.getConfig().getConfigurationSection("furniture." + id);
        if (sub == null) return;
        World w = blockLoc.getWorld();
        if (w == null) return;

        removeEntitiesAt(blockLoc);

        float snappedYaw = Math.round(yaw / 90f) * 90f;
        float scale = (float) sub.getDouble("scale", 1.0);

        blockLoc.getBlock().setType(Material.BARRIER);
        Location center = blockLoc.clone().add(0.5, 0.5, 0.5);
        center.setYaw(snappedYaw);

        w.spawn(center, ItemDisplay.class, disp -> {
            disp.setItemStack(createFurnitureItem(id));
            disp.setPersistent(true);
            disp.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(scale, scale, scale),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
            disp.getPersistentDataContainer().set(furnitureKey, PersistentDataType.STRING, id);
        });

        if (sub.getBoolean("sittable", false)) {
            double offsetY = sub.getDouble("seat-offset-y", 0.45);
            Location seatLoc = blockLoc.clone().add(0.5, offsetY - 1.7, 0.5);
            seatLoc.setYaw(snappedYaw + 180f);
            w.spawn(seatLoc, ArmorStand.class, stand -> {
                stand.setVisible(false);
                stand.setGravity(false);
                stand.setInvulnerable(true);
                stand.setMarker(false);
                stand.setSmall(true);
                stand.setPersistent(true);
                stand.getPersistentDataContainer().set(furnitureKey, PersistentDataType.STRING, id);
            });
        }
    }
}
