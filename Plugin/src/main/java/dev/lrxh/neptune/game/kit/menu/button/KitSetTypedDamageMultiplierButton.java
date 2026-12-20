package dev.lrxh.neptune.game.kit.menu.button;

import dev.lrxh.neptune.game.kit.Kit;
import dev.lrxh.neptune.game.kit.KitService;
import dev.lrxh.neptune.game.kit.menu.KitManagementMenu;
import dev.lrxh.neptune.utils.CC;
import dev.lrxh.neptune.utils.ItemBuilder;
import dev.lrxh.neptune.utils.menu.Button;
import dev.lrxh.neptune.utils.sign.SignInputMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

public class KitSetTypedDamageMultiplierButton extends Button {
    private final Kit kit;
    private final Type type;

    public KitSetTypedDamageMultiplierButton(int slot, Kit kit, Type type) {
        super(slot, false);
        this.kit = kit;
        this.type = type;
    }

    @Override
    public void onClick(ClickType clickType, Player player) {
        player.closeInventory();
        SignInputMenu.open(player, "", "Enter " + type.getName().toLowerCase() + " damage multiplier", input -> {
            try {
                type.setMultiplier(kit, Double.parseDouble(input));
                player.sendMessage(CC.success("Set " + type.getName().toLowerCase() + " damage multiplier"));
                new KitManagementMenu(kit).open(player);
                KitService.get().save();
            } catch (NumberFormatException e) {
                player.sendMessage(CC.error("Invalid number."));
            }
        });
    }

    @Override
    public ItemStack getItemStack(Player player) {
        return new ItemBuilder(type.getMaterial())
                .name("&9Change " + type.getName() + " Damage Multiplier &7(x" + type.getMultiplier(kit) + ")")
                .lore("&7Click to change the " + type.getName().toLowerCase() + " damage multiplier for this kit")
                .build();
    }

    public enum Type {
        MELEE("Melee", Material.IRON_SWORD),
        CRYSTAL("Crystal", Material.END_CRYSTAL),
        EXPLOSION("Explosion", Material.TNT);

        private final String name;
        private final Material material;

        Type(String name, Material material) {
            this.name = name;
            this.material = material;
        }

        public String getName() {
            return name;
        }

        public Material getMaterial() {
            return material;
        }

        public double getMultiplier(Kit kit) {
            return switch (this) {
                case MELEE -> kit.getMeleeDamageMultiplier();
                case CRYSTAL -> kit.getCrystalDamageMultiplier();
                case EXPLOSION -> kit.getExplosionDamageMultiplier();
            };
        }

        public void setMultiplier(Kit kit, double multiplier) {
            switch (this) {
                case MELEE -> kit.setMeleeDamageMultiplier(multiplier);
                case CRYSTAL -> kit.setCrystalDamageMultiplier(multiplier);
                case EXPLOSION -> kit.setExplosionDamageMultiplier(multiplier);
            }
        }
    }
}
