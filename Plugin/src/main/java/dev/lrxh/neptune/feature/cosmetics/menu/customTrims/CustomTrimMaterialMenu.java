package dev.lrxh.neptune.feature.cosmetics.menu.customTrims;

import dev.lrxh.neptune.configs.impl.MenusLocale;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.profile.data.CustomTrim;
import dev.lrxh.neptune.utils.ItemBuilder;
import dev.lrxh.neptune.utils.ItemUtils;
import dev.lrxh.neptune.utils.menu.Button;
import dev.lrxh.neptune.utils.menu.Filter;
import dev.lrxh.neptune.utils.menu.PaginatedMenu;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.TrimMaterial;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CustomTrimMaterialMenu extends PaginatedMenu {
    private final Kit kit;
    private final String patternKey;

    public CustomTrimMaterialMenu(Kit kit, String patternKey) {
        super(MenusLocale.CUSTOM_TRIMS_MATERIAL_TITLE.getString(), MenusLocale.CUSTOM_TRIMS_MATERIAL_SIZE.getInt(),
                Filter.valueOf(MenusLocale.CUSTOM_TRIMS_MATERIAL_FILTER.getString()), true);
        this.kit = kit;
        this.patternKey = patternKey;
    }

    @Override
    public int getMaxItemsPerPage() {
        return MenusLocale.CUSTOM_TRIMS_PAGE_SIZE.getInt();
    }

    @Override
    public List<Button> getAllPagesButtons(Player player) {
        List<Button> buttons = new ArrayList<>();
        List<TrimMaterial> materials = new ArrayList<>();
        Registry.TRIM_MATERIAL.forEach(materials::add);
        materials.sort(Comparator.comparing(material -> material.getKey().asString()));
        for (int slot = 0; slot < materials.size(); slot++) buttons.add(new MaterialButton(slot, materials.get(slot)));
        return buttons;
    }

    @Override
    public List<Button> getGlobalButtons(Player player) {
        return List.of(new CustomTrimBackButton(new CustomTrimPatternMenu(kit)));
    }

    private class MaterialButton extends Button {
        private final TrimMaterial material;

        private MaterialButton(int slot, TrimMaterial material) {
            super(slot);
            this.material = material;
        }

        @Override
        public void onClick(ClickType type, Player player) {
            if (!player.hasPermission("neptune.trims.material." + material.getKey().getKey())) return;
            CustomTrimMenus.setTrim(player, kit, new CustomTrim(patternKey, material.getKey().asString()));
            CustomTrimMenus.sendSelected(player);
            new CustomTrimTargetMenu().open(player);
        }

        @Override
        public ItemStack getItemStack(Player player) {
            boolean permitted = player.hasPermission("neptune.trims.material." + material.getKey().getKey());
            ItemStack stack = new ItemBuilder(org.bukkit.Material.valueOf(MenusLocale.CUSTOM_TRIMS_MATERIAL_ICON.getString()))
                    .name(MenusLocale.CUSTOM_TRIMS_MATERIAL_NAME.getString()
                            .replace("<material>", CustomTrimMenus.readable(material.getKey().asString())))
                    .componentLore(ItemUtils.getLore(permitted ? MenusLocale.CUSTOM_TRIMS_MATERIAL_LORE.getStringList()
                            : MenusLocale.CUSTOM_TRIMS_NO_PERMISSION_LORE.getStringList()), player).build();
            if (stack.getItemMeta() instanceof ArmorMeta meta) {
                meta.setTrim(ItemUtils.getArmorTrim(material.getKey().asString(), patternKey));
                stack.setItemMeta(meta);
            }
            return stack;
        }
    }
}
