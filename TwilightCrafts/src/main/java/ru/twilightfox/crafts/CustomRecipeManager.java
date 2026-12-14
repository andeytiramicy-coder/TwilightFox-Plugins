package ru.twilightfox.crafts;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.block.data.type.Light;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.BlockDataMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.*;

public final class CustomRecipeManager {

    private final TwilightCraftsPlugin plugin;
    public final NamespacedKey typeKey;
    private final List<NamespacedKey> keys = new ArrayList<>();
    private final MiniMessage mm = MiniMessage.miniMessage();

    public CustomRecipeManager(TwilightCraftsPlugin plugin) {
        this.plugin = plugin;
        this.typeKey = new NamespacedKey(plugin, "twilight_craft_type");
    }

    public void registerAll() {
        unregisterAll();
        int registered = 0;

        NamespacedKey kFrame = new NamespacedKey(plugin, "invis_frame");
        ShapedRecipe rFrame = new ShapedRecipe(kFrame, createInvisFrame(false, 4));
        rFrame.shape("GGG", "GFG", "GGG");
        rFrame.setIngredient('G', Material.GLASS_PANE);
        rFrame.setIngredient('F', Material.ITEM_FRAME);
        if (validateAndAdd(rFrame, kFrame)) registered++;

        NamespacedKey kGlow = new NamespacedKey(plugin, "invis_glow_frame");
        ShapedRecipe rGlow = new ShapedRecipe(kGlow, createInvisFrame(true, 4));
        rGlow.shape("GGG", "GFG", "GGG");
        rGlow.setIngredient('G', Material.GLASS_PANE);
        rGlow.setIngredient('F', Material.GLOW_ITEM_FRAME);
        if (validateAndAdd(rGlow, kGlow)) registered++;

        int lightAmt = Math.max(1, Math.min(64, plugin.getConfig().getInt("light-block.craft-amount", 8)));
        NamespacedKey kLight = new NamespacedKey(plugin, "invis_light_block");
        ShapedRecipe rLight = new ShapedRecipe(kLight, createLightBlock(lightAmt));
        rLight.shape("TTT", "TGT", "TTT");
        rLight.setIngredient('T', Material.GLOWSTONE_DUST);
        rLight.setIngredient('G', Material.GLASS);
        if (validateAndAdd(rLight, kLight)) registered++;

        NamespacedKey kCrystal = new NamespacedKey(plugin, "race_crystal");
        ShapedRecipe rCrystal = new ShapedRecipe(kCrystal, createRaceCrystal());
        rCrystal.shape("DED", "NSN", "DED");
        rCrystal.setIngredient('D', Material.DIAMOND_BLOCK);
        rCrystal.setIngredient('E', Material.ECHO_SHARD);
        rCrystal.setIngredient('N', Material.NETHERITE_INGOT);
        rCrystal.setIngredient('S', Material.NETHER_STAR);
        if (validateAndAdd(rCrystal, kCrystal)) registered++;

        plugin.getLogger().info("Валидация и регистрация рецептов TwilightCrafts завершена: " + registered + "/4.");
    }

    private boolean validateAndAdd(ShapedRecipe recipe, NamespacedKey key) {
        ItemStack result = recipe.getResult();
        if (result.getType().isAir() || result.getAmount() < 1 || result.getAmount() > result.getMaxStackSize()) {
            plugin.getLogger().warning("Рецепт " + key + " отклонён: некорректный результат крафта.");
            return false;
        }
        String[] shape = recipe.getShape();
        if (shape.length == 0 || shape.length > 3) {
            plugin.getLogger().warning("Рецепт " + key + " отклонён: некорректная сетка крафта.");
            return false;
        }
        Map<Character, RecipeChoice> ingMap = recipe.getChoiceMap();
        boolean hasAnyIngredient = false;
        for (String row : shape) {
            if (row == null || row.length() > 3) {
                plugin.getLogger().warning("Рецепт " + key + " отклонён: строка сетки длиннее 3 символов.");
                return false;
            }
            for (char ch : row.toCharArray()) {
                if (ch == ' ') continue;
                RecipeChoice choice = ingMap.get(ch);
                if (choice == null) {
                    plugin.getLogger().warning("Рецепт " + key + " отклонён: не задан ингредиент для символа '" + ch + "'.");
                    return false;
                }
                hasAnyIngredient = true;
            }
        }
        if (!hasAnyIngredient) {
            plugin.getLogger().warning("Рецепт " + key + " отклонён: список ингредиентов пуст.");
            return false;
        }
        try {
            Bukkit.removeRecipe(key);
            if (!Bukkit.addRecipe(recipe)) {
                plugin.getLogger().warning("Не удалось зарегистрировать рецепт " + key + " в Bukkit.");
                return false;
            }
            keys.add(key);
            return true;
        } catch (Exception ex) {
            plugin.getLogger().severe("Ошибка при регистрации рецепта " + key + ": " + ex.getMessage());
            return false;
        }
    }

    public void unregisterAll() {
        keys.forEach(Bukkit::removeRecipe);
        keys.clear();
    }

    public boolean isCustomCraftItem(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(typeKey, PersistentDataType.STRING);
    }

    public ItemStack createInvisFrame(boolean glow, int amount) {
        ItemStack it = new ItemStack(glow ? Material.GLOW_ITEM_FRAME : Material.ITEM_FRAME, amount);
        ItemMeta m = it.getItemMeta();
        if (m != null) {
            String raw = plugin.getConfig().getString(glow ? "invisible-frame.glow-name" : "invisible-frame.name", "<aqua>Невидимая рамка</aqua>");
            m.displayName(mm.deserialize(raw));
            m.lore(List.of(mm.deserialize("<gray>Исчезает после размещения предмета.</gray>")));
            m.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, glow ? "invis_glow_frame" : "invis_frame");
            it.setItemMeta(m);
        }
        return it;
    }

    public ItemStack createLightBlock(int amount) {
        ItemStack it = new ItemStack(Material.LIGHT, amount);
        ItemMeta m = it.getItemMeta();
        if (m instanceof BlockDataMeta bdm) {
            int lvl = Math.max(1, Math.min(15, plugin.getConfig().getInt("light-block.default-level", 15)));
            if (Bukkit.createBlockData(Material.LIGHT) instanceof Light lightData) {
                lightData.setLevel(lvl);
                bdm.setBlockData(lightData);
            }
            bdm.displayName(mm.deserialize(plugin.getConfig().getString("light-block.name", "<gold>Невидимый блок света</gold>")));
            bdm.lore(List.of(mm.deserialize("<gray>Невидимый источник освещения (" + lvl + ").</gray>")));
            bdm.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, "invis_light");
            it.setItemMeta(bdm);
        }
        return it;
    }

    public ItemStack createRaceCrystal() {
        ItemStack it = new ItemStack(Material.NETHER_STAR, 1);
        ItemMeta m = it.getItemMeta();
        if (m != null) {
            m.displayName(mm.deserialize(plugin.getConfig().getString("race-crystal.name", "<light_purple>Кристалл смены расы</light_purple>")));
            List<Component> lore = new ArrayList<>();
            for (String line : plugin.getConfig().getStringList("race-crystal.lore")) lore.add(mm.deserialize(line));
            m.lore(lore);
            m.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, "race_crystal");
            it.setItemMeta(m);
        }
        return it;
    }
}
