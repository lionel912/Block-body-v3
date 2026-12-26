package com.example.blockbody.menu;

import com.example.blockbody.ModMenus;
import com.example.blockbody.health.BodyAbilities;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Crafting 3x3 dari inventory. Mewarisi CraftingMenu vanilla, jadi resep, sisa bahan,
 * dan recipe book sama persis. Slot 0-45 vanilla, 46-49 armor, 50 offhand.
 */
public class BodyCraftingMenu extends CraftingMenu {
    private static final int INV_START = 10;
    private static final int INV_END = 46;
    /** Posisi x kolom armor, di kanan GUI supaya tidak tertutup recipe book. */
    public static final int SIDE_X = 180;

    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final ResourceLocation[] ICONS = {
            InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
    };

    /** Sisi client. */
    public BodyCraftingMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public BodyCraftingMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(containerId, inventory, access);
        Player player = inventory.player;
        for (int i = 0; i < ARMOR.length; i++) {
            Slot vanilla = BodyMenu.armorSlot(inventory, player, ARMOR[i], ICONS[i], 39 - i, 8 + i * 18);
            addSlot(moved(vanilla));
        }
        addSlot(new Slot(inventory, 40, SIDE_X, 84) {
            @Override
            public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                return Pair.of(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD);
            }

            @Override
            public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
                player.onEquipItem(EquipmentSlot.OFFHAND, oldStack, newStack);
                super.setByPlayer(newStack, oldStack);
            }
        });
    }

    /** Slot armor yang sama, digeser ke kolom kanan. */
    private static Slot moved(Slot source) {
        return new Slot(source.container, source.getContainerSlot(), SIDE_X, source.y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return source.mayPlace(stack);
            }

            @Override
            public boolean mayPickup(Player player) {
                return source.mayPickup(player);
            }

            @Override
            public int getMaxStackSize() {
                return source.getMaxStackSize();
            }

            @Override
            public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
                source.setByPlayer(newStack, oldStack);
            }

            @Override
            public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                return source.getNoItemIcon();
            }
        };
    }

    @Override
    public MenuType<?> getType() {
        return ModMenus.CRAFTING.get();
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive() && !player.isSpectator() && BodyAbilities.hasCraftingBody(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();

        boolean fromSide = index >= INV_END;
        boolean toArmor = false;
        if (index >= INV_START && index < INV_END) {
            for (int i = INV_END; i < INV_END + ARMOR.length; i++) {
                if (!slots.get(i).hasItem() && slots.get(i).mayPlace(stack)) toArmor = true;
            }
        }
        if (!fromSide && !toArmor) return super.quickMoveStack(player, index);

        ItemStack original = stack.copy();
        boolean moved = fromSide
                ? moveItemStackTo(stack, INV_START, INV_END, false)
                : moveItemStackTo(stack, INV_END, INV_END + ARMOR.length, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY, original);
        } else {
            slot.setChanged();
        }
        slot.onTake(player, stack);
        return original;
    }
}
