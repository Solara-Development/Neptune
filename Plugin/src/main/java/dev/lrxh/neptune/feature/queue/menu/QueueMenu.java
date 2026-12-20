package dev.lrxh.neptune.feature.queue.menu;

import dev.lrxh.neptune.configs.impl.MenusLocale;
import dev.lrxh.neptune.configs.impl.SettingsLocale;
import dev.lrxh.neptune.feature.customkit.queue.CustomKitListingsMenu;
import dev.lrxh.neptune.feature.queue.TeamQueueSettings;
import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.game.kit.KitService;
import dev.lrxh.neptune.game.kit.impl.KitRule;
import dev.lrxh.neptune.utils.ItemBuilder;
import dev.lrxh.neptune.utils.menu.Button;
import dev.lrxh.neptune.utils.menu.Filter;
import dev.lrxh.neptune.utils.menu.Menu;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QueueMenu extends Menu {
    private final int teamSize;

    public QueueMenu() {
        this(1);
    }

    public QueueMenu(int teamSize) {
        super(MenusLocale.QUEUE_SELECT_TITLE.getString(), MenusLocale.QUEUE_SELECT_SIZE.getInt(),
                Filter.valueOf(MenusLocale.QUEUE_SELECT_FILTER.getString()));
        this.teamSize = teamSize;
    }

    @Override
    public List<Button> getButtons(Player player) {
        List<Button> buttons = new ArrayList<>();
        for (Kit kit : KitService.get().kits) {
            if (kit.getRules().get(KitRule.HIDDEN)) continue;
            if (!TeamQueueSettings.isAvailable(kit, teamSize)) continue;
            buttons.add(new QueueSelectButton(kit.getSlot(), kit, teamSize));
        }
        if (SettingsLocale.TEAM_QUEUE_ENABLED.getBoolean()) buttons.add(modeButton());
        if (teamSize == 1) buttons.add(customKitButton());
        return buttons;
    }

    private Button modeButton() {
        return new Button(MenusLocale.QUEUE_MODE_BUTTON_SLOT.getInt()) {
            @Override
            public ItemStack getItemStack(Player player) {
                List<Integer> sizes = availableSizes();
                String mode = teamSize + "v" + teamSize;
                String sizeList = String.join(", ", sizes.stream().map(size -> size + "v" + size).toList());
                return new ItemBuilder(MenusLocale.QUEUE_MODE_BUTTON_MATERIAL.getString())
                        .name(MenusLocale.QUEUE_MODE_BUTTON_NAME.getString().replace("<mode>", mode))
                        .lore(MenusLocale.QUEUE_MODE_BUTTON_LORE.getStringList().stream()
                                .map(line -> line.replace("<mode>", mode).replace("<sizes>", sizeList)).toList(), player)
                        .build();
            }

            @Override
            public void onClick(ClickType type, Player player) {
                List<Integer> sizes = availableSizes();
                int index = sizes.indexOf(teamSize);
                if (index < 0) index = 0;
                int next = type.isRightClick()
                        ? sizes.get((index - 1 + sizes.size()) % sizes.size())
                        : sizes.get((index + 1) % sizes.size());
                new QueueMenu(next).open(player);
            }
        };
    }

    private List<Integer> availableSizes() {
        List<Integer> sizes = new ArrayList<>();
        sizes.add(1);
        for (Kit kit : KitService.get().kits) {
            for (int size : TeamQueueSettings.getSizes(kit)) {
                if (!sizes.contains(size)) sizes.add(size);
            }
        }
        Collections.sort(sizes);
        return sizes;
    }

    private Button customKitButton() {
        return new Button(MenusLocale.CUSTOM_KIT_QUEUE_BUTTON_SLOT.getInt()) {
            @Override
            public ItemStack getItemStack(Player player) {
                return new ItemBuilder(MenusLocale.CUSTOM_KIT_QUEUE_BUTTON_MATERIAL.getString())
                        .name(MenusLocale.CUSTOM_KIT_QUEUE_BUTTON_NAME.getString())
                        .lore(MenusLocale.CUSTOM_KIT_QUEUE_BUTTON_LORE.getStringList())
                        .build();
            }

            @Override
            public void onClick(ClickType type, Player player) {
                new CustomKitListingsMenu().open(player);
            }
        };
    }
}
