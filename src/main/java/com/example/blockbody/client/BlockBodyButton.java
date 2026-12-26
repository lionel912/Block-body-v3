package com.example.blockbody.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;

/** Tombol bulat kecil di pojok kiri atas model pemain. */
public class BlockBodyButton extends AbstractButton {
    private static final int SIZE = 13;
    private final AbstractContainerScreen<?> screen;
    private final Runnable action;
    private final int offsetX;
    private final int offsetY;

    public BlockBodyButton(AbstractContainerScreen<?> screen, Runnable action) {
        this(screen, 27, 9, action);
    }

    public BlockBodyButton(AbstractContainerScreen<?> screen, int offsetX, int offsetY, Runnable action) {
        super(screen.getGuiLeft() + offsetX, screen.getGuiTop() + offsetY, SIZE, SIZE, Component.literal("BlockBody"));
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.screen = screen;
        this.action = action;
        setTooltip(Tooltip.create(Component.literal("BlockBody")));
    }

    @Override
    public void onPress() {
        action.run();
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Ikut bergeser saat recipe book dibuka atau ditutup.
        setPosition(screen.getGuiLeft() + offsetX, screen.getGuiTop() + offsetY);
        int border = isHoveredOrFocused() ? 0xFFFFFFFF : 0xFF373737;
        fillCircle(g, SIZE / 2.0F, border);
        fillCircle(g, SIZE / 2.0F - 1.0F, 0xFFC6C6C6);

        // Ikon blok kecil
        int x = getX() + 3;
        int y = getY() + 3;
        g.fill(x, y, x + 7, y + 7, 0xFF866043);
        g.fill(x, y, x + 7, y + 3, 0xFF5D9C3C);
    }

    private void fillCircle(GuiGraphics g, float radius, int color) {
        float center = SIZE / 2.0F;
        for (int row = 0; row < SIZE; row++) {
            float dy = row + 0.5F - center;
            if (Math.abs(dy) > radius) continue;
            int half = Math.round((float) Math.sqrt(radius * radius - dy * dy));
            g.fill(getX() + (int) center - half, getY() + row,
                    getX() + (int) center + half + 1, getY() + row + 1, color);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
