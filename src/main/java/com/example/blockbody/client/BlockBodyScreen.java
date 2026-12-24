package com.example.blockbody.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public class BlockBodyScreen extends Screen {

    public BlockBodyScreen() {
        super(Component.literal("BlockBody"));
    }

    @Override
    protected void init() {
        addRenderableWidget(
            net.minecraft.client.gui.components.Button.builder(
                Component.literal("X"),
                button -> onClose()
            ).bounds(
                width / 2 + 77,
                height / 2 - 105,
                20,
                20
            ).build()
        );
    }

    private void drawSlot(
        GuiGraphics g, int x, int y, String label
    ) {
        g.fill(x, y, x + 36, y + 36, 0xFF111111);
        g.fill(x + 2, y + 2, x + 34, y + 34, 0xFF777777);
        g.fill(x + 4, y + 4, x + 32, y + 32, 0xFF303030);

        g.drawCenteredString(
            font, label, x + 18, y + 39, 0xFFFFFFFF
        );
    }

    @Override
    public void render(
        GuiGraphics g,
        int mouseX,
        int mouseY,
        float partialTick
    ) {
        renderBackground(g, mouseX, mouseY, partialTick);

        int cx = width / 2;
        int cy = height / 2;

        // Panel utama
        g.fill(cx - 105, cy - 110, cx + 105, cy + 110, 0xFF111111);
        g.fill(cx - 101, cy - 106, cx + 101, cy + 106, 0xFF454545);

        g.drawString(
            font, "BlockBody", cx - 90, cy - 96, 0xFFFFFFFF
        );

        // Preview pemain
        if (Minecraft.getInstance().player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                g,
                cx - 35, cy - 55,
                cx + 35, cy + 55,
                35, 0.0F,
                (float) mouseX,
                (float) mouseY,
                Minecraft.getInstance().player
            );
        }

        // Slot bagian tubuh
        drawSlot(g, cx - 18, cy - 76, "Head");
        drawSlot(g, cx - 77, cy - 18, "L Arm");
        drawSlot(g, cx + 41, cy - 18, "R Arm");
        drawSlot(g, cx - 18, cy + 47, "Legs");
        drawSlot(g, cx + 60, cy + 47, "Body");

        super.render(g, mouseX, mouseY, partialTick);
    }
}
