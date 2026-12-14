package ru.twilightfox.artifacts;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.*;

public final class ArtifactFactory {

    private final TwilightArtifactsPlugin plugin;
    public final NamespacedKey artifactKey;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public ArtifactFactory(TwilightArtifactsPlugin plugin) {
        this.plugin = plugin;
        this.artifactKey = new NamespacedKey(plugin, "artifact_id");
    }

    public ItemStack createArtifact(String id) {
        ConfigurationSection sub = plugin.getConfig().getConfigurationSection("artifacts." + id);
        if (sub == null) return null;

        Material mat = Material.matchMaterial(sub.getString("material", "NETHER_STAR"));
        ItemStack item = new ItemStack(mat != null ? mat : Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        meta.displayName(mm.deserialize(sub.getString("name", id)));
        List<Component> lore = new ArrayList<>();
        for (String line : sub.getStringList("lore")) {
            lore.add(mm.deserialize(line));
        }
        meta.lore(lore);
        meta.getPersistentDataContainer().set(artifactKey, PersistentDataType.STRING, id);

        ConfigurationSection attrs = sub.getConfigurationSection("attributes");
        if (attrs != null) {
            for (String attrName : attrs.getKeys(false)) {
                Attribute attr = Registry.ATTRIBUTE.get(NamespacedKey.minecraft(attrName.toLowerCase(Locale.ROOT)));
                if (attr == null) continue;
                double val = attrs.getDouble(attrName);
                NamespacedKey modKey = new NamespacedKey(plugin, "art_" + id + "_" + attrName.toLowerCase(Locale.ROOT));
                meta.addAttributeModifier(attr, new AttributeModifier(modKey, val, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.HAND));
            }
        }
        item.setItemMeta(meta);
        return item;
    }

    public String getArtifactId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(artifactKey, PersistentDataType.STRING);
    }
}
