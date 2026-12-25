package com.example.blockbody.menu;

import com.example.blockbody.ModMenus;
import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.BodyPart;
import com.example.blockbody.data.ModAttachments;
import com.example.blockbody.health.HealthBonus;
import com.example.blockbody.network.ModNetwork;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.RenderShape;

/**
 * Slot 0-5 bagian tubuh, 6-9 armor, 10-36 inventory, 37-45 hotbar, 46 offhand.
 * Server adalah pemegang data asli; client hanya menerima salinan slot.
 */
public class BodyMenu extends AbstractContainerMenu {
    public static final int BODY_SLOTS = BodyData.SIZE;
    private static final int ARMOR_START = BODY_SLOTS;
    private static final int INV_START = ARMOR_START + 4;
    private static final int INV_END = INV_START + 36;

    /** Ukuran panel di kiri inventory (dipakai juga oleh screen). */
    public static final int PANEL_WIDTH = 120;
    public static final int PANEL_X = -(PANEL_WIDTH + 2);

    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final ResourceLocation[] ARMOR_ICONS = {
            InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
    };

    /** Constructor sisi client (dipanggil oleh MenuType). */
    public BodyMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, newBodyContainer());
    }

    private BodyMenu(int containerId, Inventory inventory, SimpleContainer body) {
        super(ModMenus.BODY.get(), containerId);
        Player player = inventory.player;

        // Dua kolom: kiri Head / Right Arm / Right Leg, kanan Body / Left Arm / Left Leg
        for (int i = 0; i < BODY_SLOTS; i++) {
            int x = PANEL_X + (i % 2 == 0 ? 10 : 94);
            int y = 22 + (i / 2) * 44;
            addSlot(new Slot(body, i, x, y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return isBodyBlock(stack);
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            });
        }

        for (int i = 0; i < ARMOR.length; i++) {
            addSlot(armorSlot(inventory, player, ARMOR[i], ARMOR_ICONS[i], 39 - i, 8 + i * 18));
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }

        addSlot(new Slot(inventory, 40, 77, 62) {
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

    /** Sisi server: isi slot dari data pemain dan simpan setiap ada perubahan. */
    public static BodyMenu forServer(int containerId, Inventory inventory, ServerPlayer player) {
        SimpleContainer body = newBodyContainer();
        BodyData data = player.getData(ModAttachments.BODY);
        for (BodyPart part : BodyPart.values()) {
            body.setItem(part.ordinal(), data.item(part));
        }
        body.addListener(changed -> {
            BodyData updated = BodyData.createDefault();
            for (BodyPart part : BodyPart.values()) {
                updated = updated.withItem(part, changed.getItem(part.ordinal()));
            }
            save(player, updated);
        });
        return new BodyMenu(containerId, inventory, body);
    }

    public static void save(ServerPlayer player, BodyData data) {
        player.setData(ModAttachments.BODY, data);
        HealthBonus.apply(player);
        ModNetwork.syncToAll(player);
    }

    public static boolean isBodyBlock(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock().defaultBlockState().getRenderShape() != RenderShape.INVISIBLE;
    }

    private static SimpleContainer newBodyContainer() {
        return new SimpleContainer(BODY_SLOTS) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
        };
    }

    private static Slot armorSlot(Inventory inventory, Player owner, EquipmentSlot type,
                                  ResourceLocation icon, int index, int y) {
        return new Slot(inventory, index, 8, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.canEquip(type, owner);
            }

            @Override
            public boolean mayPickup(Player player) {
                ItemStack stack = getItem();
                if (!stack.isEmpty() && !player.isCreative()
                        && EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
                    return false;
                }
                return super.mayPickup(player);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
                owner.onEquipItem(type, oldStack, newStack);
                super.setByPlayer(newStack, oldStack);
            }

            @Override
            public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                return Pair.of(InventoryMenu.BLOCK_ATLAS, icon);
            }
        };
    }

    /** Shift-klik. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean equippedBody = false;

        if (index < INV_START || index >= INV_END) {
            // Dari bagian tubuh, armor, atau offhand -> inventory
            if (!moveItemStackTo(stack, INV_START, INV_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (isBodyBlock(stack) && moveItemStackTo(stack, 0, BODY_SLOTS, false)) {
            equippedBody = true;
        } else if (!moveItemStackTo(stack, ARMOR_START, INV_START, false)) {
            int hotbarStart = INV_START + 27;
            boolean moved = index < hotbarStart
                    ? moveItemStackTo(stack, hotbarStart, INV_END, false)
                    : moveItemStackTo(stack, INV_START, hotbarStart, false);
            if (!moved) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY, original);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        // EMPTY menghentikan pengulangan vanilla: satu shift-klik hanya memasang satu bagian.
        return equippedBody ? ItemStack.EMPTY : original;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive() && !player.isSpectator();
    }
}
