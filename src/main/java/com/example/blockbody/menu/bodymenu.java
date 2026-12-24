package com.example.blockbody.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.MenuType;

public class BodyMenu extends AbstractContainerMenu {
    public static final int BODY_SLOTS = 6;

    public BodyMenu(
            MenuType<?> menuType,
            int containerId,
            Inventory inventory,
            Container bodyContainer
    ) {
        super(menuType, containerId);

        // Enam slot bagian tubuh
        for (int i = 0; i < BODY_SLOTS; i++) {
            int x = 8 + (i % 2) * 36;
            int y = 18 + (i / 2) * 36;

            addSlot(new Slot(bodyContainer, i, x, y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return !stack.isEmpty()
                            && stack.getItem() instanceof
                            net.minecraft.world.item.BlockItem;
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            });
        }

        // Inventory utama pemain (27 slot)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(
                        inventory,
                        col + row * 9 + 9,
                        8 + col * 18,
                        142 + row * 18
                ));
            }
        }

        // Hotbar pemain (9 slot)
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(
                    inventory,
                    col,
                    8 + col * 18,
                    200
            ));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack original = slot.getItem();
            result = original.copy();

            if (index < BODY_SLOTS) {
                if (!moveItemStackTo(
                        original, BODY_SLOTS, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!moveItemStackTo(
                        original, 0, BODY_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (original.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
