package dev.lrxh.neptune.feature.cosmetics.menu.customTrims;

import dev.lrxh.neptune.API;
import dev.lrxh.neptune.configs.impl.MenusLocale;
import dev.lrxh.neptune.feature.cosmetics.menu.CosmeticsManageMenu;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.game.kit.KitService;
import dev.lrxh.neptune.game.kit.impl.KitRule;
import dev.lrxh.neptune.profile.data.CustomTrim;
import dev.lrxh.neptune.utils.ItemBuilder;
import dev.lrxh.neptune.utils.ItemUtils;
import dev.lrxh.neptune.utils.menu.Button;
import dev.lrxh.neptune.utils.menu.Filter;
import dev.lrxh.neptune.utils.menu.PaginatedMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class CustomTrimTargetMenu extends PaginatedMenu {
    public CustomTrimTargetMenu() {
        super(MenusLocale.CUSTOM_TRIMS_TARGET_TITLE.getString(), MenusLocale.CUSTOM_TRIMS_TARGET_SIZE.getInt(),
                Filter.valueOf(MenusLocale.CUSTOM_TRIMS_TARGET_FILTER.getString()), true);
    }

    @Override
    public int getMaxItemsPerPage() {
        return MenusLocale.CUSTOM_TRIMS_PAGE_SIZE.getInt();
    }

    @Override
    public List<Button> getAllPagesButtons(Player player) {
        List<Button> buttons = new ArrayList<>();
        buttons.add(new TargetButton(0, null));
        int slot = 1;
        for (Kit kit : KitService.get().kits) {
            if (kit.is(KitRule.HIDDEN) || !hasArmor(kit)) continue;
            buttons.add(new TargetButton(slot++, kit));
        }
        return buttons;
    }

    @Override
    public List<Button> getGlobalButtons(Player player) {
        return List.of(new CustomTrimBackButton(new CosmeticsManageMenu()));
    }

    private boolean hasArmor(Kit kit) {
        return kit.getItems().stream().filter(item -> item != null).anyMatch(item -> item.getItemMeta() instanceof org.bukkit.inventory.meta.ArmorMeta);
    }

    private static class TargetButton extends Button {
        private final Kit kit;

        private TargetButton(int slot, Kit kit) {
            super(slot);
            this.kit = kit;
        }

        @Override
        public void onClick(ClickType type, Player player) {
            if (kit != null && !player.hasPermission("neptune.trims.perkit")) return;
            if (type.isRightClick()) {
                setTrim(player, null);
                return;
            }
            new CustomTrimPatternMenu(kit).open(player);
        }

        @Override
        public ItemStack getItemStack(Player player) {
            boolean permitted = kit == null || player.hasPermission("neptune.trims.perkit");
            CustomTrim trim = getTrim(player);
            String choice = trim == null ? MenusLocale.CUSTOM_TRIMS_PRESET.getString()
                    : trim.isNone() ? MenusLocale.CUSTOM_TRIMS_NONE.getString()
                    : CustomTrimMenus.readable(trim.getPatternKey()) + " / " + CustomTrimMenus.readable(trim.getMaterialKey());
            List<String> lore = permitted ? MenusLocale.CUSTOM_TRIMS_TARGET_LORE.getStringList()
                    : MenusLocale.CUSTOM_TRIMS_NO_PERMISSION_LORE.getStringList();
            ItemStack icon = kit == null ? new ItemStack(Material.valueOf(MenusLocale.CUSTOM_TRIMS_ALL_MATERIAL.getString())) : kit.getIcon().clone();
            return new ItemBuilder(icon).name((kit == null ? MenusLocale.CUSTOM_TRIMS_ALL_NAME : MenusLocale.CUSTOM_TRIMS_KIT_NAME)
                    .getString().replace("<kit>", kit == null ? "" : kit.getDisplayName()))
                    .componentLore(ItemUtils.getLore(lore.stream().map(line -> line.replace("<choice>", choice)).toList()), player).build();
        }

        private CustomTrim getTrim(Player player) {
            if (kit == null) return API.getProfile(player).getSettingData().getCustomTrim();
            return API.getProfile(player).getGameData().get(kit).getCustomTrim();
        }

        private void setTrim(Player player, CustomTrim trim) {
            if (kit == null) API.getProfile(player).getSettingData().setCustomTrim(trim);
            else API.getProfile(player).getGameData().get(kit).setCustomTrim(trim);
        }
    }
}
