package dev.lrxh.neptune.feature.cosmetics.menu.customTrims;

import dev.lrxh.neptune.configs.impl.MenusLocale;
import dev.lrxh.neptune.utils.ItemBuilder;
import dev.lrxh.neptune.utils.ItemUtils;
import dev.lrxh.neptune.utils.menu.Button;
import dev.lrxh.neptune.utils.menu.Menu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

public class CustomTrimBackButton extends Button {
    private final Menu menu;

    public CustomTrimBackButton(Menu menu) {
        super(MenusLocale.CUSTOM_TRIMS_BACK_SLOT.getInt(), false);
        this.menu = menu;
    }

    @Override
    public void onClick(ClickType type, Player player) {
        menu.open(player);
    }

    @Override
    public ItemStack getItemStack(Player player) {
        return new ItemBuilder(Material.valueOf(MenusLocale.CUSTOM_TRIMS_BACK_MATERIAL.getString()))
                .name(MenusLocale.CUSTOM_TRIMS_BACK_NAME.getString())
                .componentLore(ItemUtils.getLore(MenusLocale.CUSTOM_TRIMS_BACK_LORE.getStringList()), player).build();
    }
}
