package com.example.blockbody.client;

import com.example.blockbody.menu.BodyCraftingMenu;
import com.example.blockbody.network.OpenBodyMenuPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;

/** Layar crafting table vanilla ditambah kolom armor, offhand, dan tombol BlockBody. */
public class BodyCraftingScreen extends CraftingScreen {
    private static final int SIDE_WIDTH = 24;

    public BodyCraftingScreen(CraftingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new BlockBodyButton(this, BodyCraftingMenu.SIDE_X + 1, 108, () -> {
            if (menu.getCarried().isEmpty()) {
                PacketDistributor.sendToServer(OpenBodyMenuPayload.INSTANCE);
            }
        }));
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        int x = leftPos + imageWidth;
        g.fill(x, topPos, x + SIDE_WIDTH, topPos + 126, 0xFF000000);
        g.fill(x, topPos + 1, x + SIDE_WIDTH - 1, topPos + 125, 0xFFC6C6C6);
        for (int i = 46; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            int sx = leftPos + slot.x;
            int sy = topPos + slot.y;
            g.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFFFFFFFF);
            g.fill(sx - 1, sy - 1, sx + 16, sy + 16, 0xFF373737);
            g.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
        }
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int button) {
        boolean inSide = mouseX >= guiLeft + imageWidth && mouseX < guiLeft + imageWidth + SIDE_WIDTH
                && mouseY >= guiTop && mouseY < guiTop + 126;
        return !inSide && super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, button);
    }
}
