package com.example.blockbody.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BlockBodyScreen extends Screen {

    public BlockBodyScreen() {
        super(Component.literal("BlockBody"));
    }

    @Override
    protected void init() {
        int buttonWidth = 100;
        int buttonHeight = 20;

        addRenderableWidget(
            net.minecraft.client.gui.components.Button.builder(
                Component.literal("Tutup"),
                button -> onClose()
            ).bounds(
                width / 2 - buttonWidth / 2,
                height - 35,
                buttonWidth,
                buttonHeight
            ).build()
        );
    }

    @Override
    public void render(
        GuiGraphics graphics,
        int mouseX,
        int mouseY,
        float partialTick
    ) {
        renderBackground(graphics, mouseX, mouseY, partialTick);

        graphics.drawCenteredString(
            font,
            "BLOCKBODY",
            width / 2,
            25,
            0xFFFFFF
        );

        String[] parts = {
            "Head",
            "Body",
            "Left Arm",
            "Right Arm",
            "Legs"
        };

        int slotSize = 40;
        int gap = 10;
        int totalWidth = parts.length * slotSize
            + (parts.length - 1) * gap;
        int startX = (width - totalWidth) / 2;
        int slotY = height / 2 - 15;

        for (int i = 0; i < parts.length; i++) {
            int x = startX + i * (slotSize + gap);

            graphics.fill(
                x, slotY,
                x + slotSize, slotY + slotSize,
                0xFF555555
            );

            graphics.fill(
                x + 2, slotY + 2,
                x + slotSize - 2, slotY + slotSize - 2,
                0xFF222222
            );

            graphics.drawCenteredString(
                font,
                parts[i],
                x + slotSize / 2,
                slotY + slotSize + 6,
                0xFFFFFF
            );
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
