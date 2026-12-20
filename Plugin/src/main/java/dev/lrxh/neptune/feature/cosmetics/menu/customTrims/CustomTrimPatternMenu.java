package dev.lrxh.neptune.feature.cosmetics.menu.customTrims;

import dev.lrxh.neptune.configs.impl.MenusLocale;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.profile.data.CustomTrim;
import dev.lrxh.neptune.utils.ItemBuilder;
import dev.lrxh.neptune.utils.ItemUtils;
import dev.lrxh.neptune.utils.menu.Button;
import dev.lrxh.neptune.utils.menu.Filter;
import dev.lrxh.neptune.utils.menu.PaginatedMenu;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.trim.TrimPattern;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CustomTrimPatternMenu extends PaginatedMenu {
    private final Kit kit;

    public CustomTrimPatternMenu(Kit kit) {
        super(MenusLocale.CUSTOM_TRIMS_PATTERN_TITLE.getString(), MenusLocale.CUSTOM_TRIMS_PATTERN_SIZE.getInt(),
                Filter.valueOf(MenusLocale.CUSTOM_TRIMS_PATTERN_FILTER.getString()), true);
        this.kit = kit;
    }

    @Override
    public int getMaxItemsPerPage() {
        return MenusLocale.CUSTOM_TRIMS_PAGE_SIZE.getInt();
    }

    @Override
    public List<Button> getAllPagesButtons(Player player) {
        List<Button> buttons = new ArrayList<>();
        buttons.add(new NoneButton(0));
        int slot = 1;
        List<TrimPattern> patterns = new ArrayList<>();
        Registry.TRIM_PATTERN.forEach(patterns::add);
        patterns.sort(Comparator.comparing(pattern -> pattern.getKey().asString()));
        for (TrimPattern pattern : patterns) buttons.add(new PatternButton(slot++, pattern));
        return buttons;
    }

    @Override
    public List<Button> getGlobalButtons(Player player) {
        return List.of(new CustomTrimBackButton(new CustomTrimTargetMenu()));
    }

    private class NoneButton extends Button {
        private NoneButton(int slot) {
            super(slot);
        }

        @Override
        public void onClick(ClickType type, Player player) {
            CustomTrimMenus.setTrim(player, kit, CustomTrim.NONE);
            CustomTrimMenus.sendSelected(player);
            new CustomTrimTargetMenu().open(player);
        }

        @Override
        public ItemStack getItemStack(Player player) {
            return new ItemBuilder(Material.valueOf(MenusLocale.CUSTOM_TRIMS_NONE_MATERIAL.getString()))
                    .name(MenusLocale.CUSTOM_TRIMS_NONE.getString())
                    .componentLore(ItemUtils.getLore(MenusLocale.CUSTOM_TRIMS_NONE_LORE.getStringList()), player).build();
        }
    }

    private class PatternButton extends Button {
        private final TrimPattern pattern;

        private PatternButton(int slot, TrimPattern pattern) {
            super(slot);
            this.pattern = pattern;
        }

        @Override
        public void onClick(ClickType type, Player player) {
            if (!player.hasPermission("neptune.trims.pattern." + pattern.getKey().getKey())) return;
            new CustomTrimMaterialMenu(kit, pattern.getKey().asString()).open(player);
        }

        @Override
        public ItemStack getItemStack(Player player) {
            boolean permitted = player.hasPermission("neptune.trims.pattern." + pattern.getKey().getKey());
            Material material = Material.getMaterial((pattern.getKey().getKey() + "_armor_trim_smithing_template").toUpperCase());
            if (material == null) material = Material.valueOf(MenusLocale.CUSTOM_TRIMS_PATTERN_FALLBACK_MATERIAL.getString());
            return new ItemBuilder(material).name(MenusLocale.CUSTOM_TRIMS_PATTERN_NAME.getString()
                    .replace("<pattern>", CustomTrimMenus.readable(pattern.getKey().asString())))
                    .componentLore(ItemUtils.getLore(permitted ? MenusLocale.CUSTOM_TRIMS_PATTERN_LORE.getStringList()
                            : MenusLocale.CUSTOM_TRIMS_NO_PERMISSION_LORE.getStringList()), player).build();
        }
    }
}
