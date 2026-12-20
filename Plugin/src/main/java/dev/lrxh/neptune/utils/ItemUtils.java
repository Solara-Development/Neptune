package dev.lrxh.neptune.utils;

import dev.lrxh.neptune.feature.cosmetics.impl.cosmetics.armortrims.ArmorTrimPackage;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.profile.data.CustomTrim;
import dev.lrxh.neptune.profile.data.KitData;
import dev.lrxh.neptune.profile.impl.Profile;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

@UtilityClass
public class ItemUtils {

    public ItemStack[] color(ItemStack[] itemStackList, Color color) {
        ItemStack[] items = new ItemStack[itemStackList.length];

        for (int i = 0; i < itemStackList.length; i++) {
            ItemStack itemStack = itemStackList[i];

            if (itemStack == null) {
                continue;
            }

            if (itemStack.getType() == Material.LEATHER_BOOTS || itemStack.getType() == Material.LEATHER_CHESTPLATE
                    || itemStack.getType() == Material.LEATHER_HELMET
                    || itemStack.getType() == Material.LEATHER_LEGGINGS) {
                LeatherArmorMeta meta = (LeatherArmorMeta) itemStack.getItemMeta();
                meta.setColor(color);
                itemStack.setItemMeta(meta);
            } else if (itemStack.getType().name().contains("WOOL")) {
                itemStack.setType(color.equals(Color.BLUE) ? Material.BLUE_WOOL : Material.RED_WOOL);
            }

            items[i] = itemStack;
        }

        return items;
    }

    public String serialize(List<ItemStack> items) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (items == null) {
            items = new ArrayList<>();
        }

        try {
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(new GZIPOutputStream(outputStream));

            dataOutput.writeInt(items.size());

            for (ItemStack item : items) {
                if (item == null) {
                    item = new ItemStack(Material.AIR);
                }
                dataOutput.writeObject(item);
            }

            dataOutput.close();
        } catch (IOException e) {
            ServerUtils.error("Occurred while saving items " + e.getMessage());
            return null;
        }

        return Base64.getEncoder().encodeToString(outputStream.toByteArray());
    }

    public String serialize(ItemStack item) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(new GZIPOutputStream(outputStream));
            dataOutput.writeObject(item);

            dataOutput.close();
        } catch (IOException e) {
            ServerUtils.error("Occurred while saving item " + e.getMessage());
            return null;
        }

        return Base64.getEncoder().encodeToString(outputStream.toByteArray());
    }

    public List<ItemStack> deserialize(String base64) {
        List<ItemStack> items = new ArrayList<>();
        if (base64 == null)
            return items;
        byte[] data = Base64.getDecoder().decode(base64);

        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(new GZIPInputStream(inputStream));

            int size = dataInput.readInt();

            for (int i = 0; i < size; i++) {
                ItemStack item = (ItemStack) dataInput.readObject();
                items.add(item);
            }

            dataInput.close();
        } catch (IOException | ClassNotFoundException e) {
            ServerUtils.error("Occurred while loading items " + e.getMessage());
            return null;
        }
        return items;
    }

    public List<Component> getComponentLore(List<Component> lore) {
        return getComponentLore(lore, TagResolver.empty());
    }

    public List<Component> getComponentLore(List<Component> lore, TagResolver resolver) {
        if (resolver == TagResolver.empty()) return lore;

        List<Component> newLore = new ArrayList<>();
        for (Component component : lore) {
            String serialized = MiniMessage.miniMessage().serialize(component);
            Component deserialized = MiniMessage.miniMessage().deserialize(serialized, resolver);
            newLore.add(deserialized);
        }
        return newLore;
    }

    public List<Component> getLore(List<String> lore) {
        return getLore(lore, TagResolver.empty());
    }

    public List<Component> getLore(List<String> lore, TagResolver resolver) {
        List<Component> newLore = new ArrayList<>();

        for (String line : lore) {
            Component modifiedLine = MiniMessage.miniMessage().deserialize(line, resolver);
            newLore.add(modifiedLine);
        }

        return newLore;
    }

    public ItemStack deserializeItem(String base64) {
        byte[] data = Base64.getDecoder().decode(base64);
        ItemStack item = null;
        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(new GZIPInputStream(inputStream));
            item = (ItemStack) dataInput.readObject();
            dataInput.close();
        } catch (IOException | ClassNotFoundException e) {
            ServerUtils.error("Occurred while loading item!");
        }
        return item;
    }

    public Material getMaterial(String key) {
        return Registry.MATERIAL.get(Key.key(key));
    }

    public ArmorTrim getArmorTrim(String materialKey, String patternKey) {
        if (materialKey == null || patternKey == null || materialKey.isEmpty() || patternKey.isEmpty()) return null;
        try {
            RegistryAccess registry = RegistryAccess.registryAccess();
            NamespacedKey material = NamespacedKey.fromString(materialKey);
            NamespacedKey pattern = NamespacedKey.fromString(patternKey);
            if (material == null || pattern == null) return null;
            var trimMaterial = registry.getRegistry(RegistryKey.TRIM_MATERIAL).get(material);
            var trimPattern = registry.getRegistry(RegistryKey.TRIM_PATTERN).get(pattern);
            if (trimMaterial == null || trimPattern == null) return null;
            return new ArmorTrim(trimMaterial, trimPattern);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public void clearFlags(ItemStack item) {
        TooltipDisplay hideAttributes = TooltipDisplay.tooltipDisplay()
                .addHiddenComponents(
                        DataComponentTypes.POTION_CONTENTS,
                        DataComponentTypes.ENCHANTMENTS,
                        DataComponentTypes.ATTRIBUTE_MODIFIERS,
                        DataComponentTypes.DYED_COLOR,
                        DataComponentTypes.TRIM,
                        DataComponentTypes.BANNER_PATTERNS,
                        DataComponentTypes.FIREWORKS,
                        DataComponentTypes.JUKEBOX_PLAYABLE,
                        DataComponentTypes.PROVIDES_TRIM_MATERIAL
                ).build();
        item.setData(DataComponentTypes.TOOLTIP_DISPLAY, hideAttributes);
    }

    public void applyArmorTrim(Profile profile, Kit kit) {
        Player player = profile.getPlayer();
        if (player == null) return;
        ArmorTrimPackage trimPackage = profile.getSettingData().getArmorTrimPackage();
        CustomTrim selected = getCustomTrim(profile, kit);
        if (selected != null && selected.isNone()) return;
        ArmorTrim customTrim = selected == null ? null : getArmorTrim(selected.getMaterialKey(), selected.getPatternKey());
        if (selected != null && customTrim == null) return;
        if (selected == null && trimPackage == null) return;
        ItemStack helmet = player.getInventory().getHelmet();
        ItemStack chestplate = player.getInventory().getChestplate();
        ItemStack leggings = player.getInventory().getLeggings();
        ItemStack boots = player.getInventory().getBoots();
        if (helmet != null && (helmet.getItemMeta() instanceof ArmorMeta helmetMeta)) {
            ArmorTrim trim = customTrim == null ? trimPackage.getHelmetTrim() : customTrim;
            if (trim != null) helmetMeta.setTrim(trim);
            helmet.setItemMeta(helmetMeta);
            player.getInventory().setHelmet(helmet);
        }
        if (chestplate != null && (chestplate.getItemMeta() instanceof ArmorMeta chestplateMeta)) {
            ArmorTrim trim = customTrim == null ? trimPackage.getChestplateTrim() : customTrim;
            if (trim != null) chestplateMeta.setTrim(trim);
            chestplate.setItemMeta(chestplateMeta);
            player.getInventory().setChestplate(chestplate);
        }
        if (leggings != null && (leggings.getItemMeta() instanceof ArmorMeta leggingsMeta)) {
            ArmorTrim trim = customTrim == null ? trimPackage.getLeggingsTrim() : customTrim;
            if (trim != null) leggingsMeta.setTrim(trim);
            leggings.setItemMeta(leggingsMeta);
            player.getInventory().setLeggings(leggings);
        }
        if (boots != null && (boots.getItemMeta() instanceof ArmorMeta bootsMeta)) {
            ArmorTrim trim = customTrim == null ? trimPackage.getBootsTrim() : customTrim;
            if (trim != null) bootsMeta.setTrim(trim);
            boots.setItemMeta(bootsMeta);
            player.getInventory().setBoots(boots);
        }
    }

    private CustomTrim getCustomTrim(Profile profile, Kit kit) {
        KitData kitData = profile.getGameData().get(kit);
        CustomTrim kitTrim = kitData == null ? null : kitData.getCustomTrim();
        if (profile.getPlayer().hasPermission("neptune.trims.perkit") && isPermitted(profile.getPlayer(), kitTrim)) return kitTrim;
        CustomTrim globalTrim = profile.getSettingData().getCustomTrim();
        if (isPermitted(profile.getPlayer(), globalTrim)) return globalTrim;
        return null;
    }

    private boolean isPermitted(Player player, CustomTrim trim) {
        if (trim == null || trim.isNone()) return trim != null;
        String pattern = NamespacedKey.fromString(trim.getPatternKey()).getKey();
        String material = NamespacedKey.fromString(trim.getMaterialKey()).getKey();
        return player.hasPermission("neptune.trims.pattern." + pattern)
                && player.hasPermission("neptune.trims.material." + material);
    }
}
