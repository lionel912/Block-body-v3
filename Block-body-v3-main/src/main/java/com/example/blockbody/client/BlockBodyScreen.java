package com.example.blockbody.client;

import com.example.blockbody.menu.BodyMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Inventory vanilla dengan panel BlockBody di sebelah kiri slot armor. */
public class BlockBodyScreen extends AbstractContainerScreen<BodyMenu> {
    private static final String[][] LABELS = {
            {"Head"}, {"Body"}, {"Right", "Arm"}, {"Left", "Arm"}, {"Right", "Leg"}, {"Left", "Leg"}
    };
    private static final String[] NAMES = {
            "Head", "Body", "Right Arm", "Left Arm", "Right Leg", "Left Leg"
    };

    public BlockBodyScreen(BodyMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        // Panel + inventory diletakkan di tengah layar sebagai satu kesatuan.
        leftPos = (width - imageWidth) / 2 - BodyMenu.PANEL_X / 2;

        addRenderableWidget(new BlockBodyButton(this, this::onClose));
        addRenderableWidget(Button.builder(Component.literal("x"), button -> onClose())
                .bounds(leftPos + BodyMenu.PANEL_X + BodyMenu.PANEL_WIDTH - 15, topPos + 4, 11, 11)
                .build());
    }

    /** Tombol, X, Esc, dan E semuanya kembali ke inventory biasa. */
    @Override
    public void onClose() {
        LocalPlayer player = minecraft.player;
        if (player == null) return;
        player.closeContainer();
        minecraft.setScreen(new InventoryScreen(player));
    }

    /** Klik di dalam panel tidak boleh dianggap "di luar" (item bisa terjatuh). */
    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int button) {
        boolean inPanel = mouseX >= guiLeft + BodyMenu.PANEL_X && mouseX < guiLeft
                && mouseY >= guiTop && mouseY < guiTop + imageHeight;
        return !inPanel && super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, button);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        Slot hovered = hoveredSlot;
        if (hovered != null && hovered.index < BodyMenu.BODY_SLOTS
                && !hovered.hasItem() && menu.getCarried().isEmpty()) {
            g.renderTooltip(font, Component.literal(NAMES[hovered.index]), mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int panelX = leftPos + BodyMenu.PANEL_X;

        // Inventory vanilla; area crafting ditutup karena tidak dipakai di layar ini.
        g.blit(INVENTORY_LOCATION, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        g.fill(leftPos + 96, topPos + 5, leftPos + 172, topPos + 76, 0xFFC6C6C6);
        g.drawString(font, "BlockBody", leftPos + 100, topPos + 10, 0x404040, false);
        g.drawString(font, "Pasang blok", leftPos + 100, topPos + 26, 0x606060, false);
        g.drawString(font, "di panel kiri", leftPos + 100, topPos + 36, 0x606060, false);

        // Panel bergaya vanilla
        int w = BodyMenu.PANEL_WIDTH;
        g.fill(panelX, topPos, panelX + w, topPos + imageHeight, 0xFF000000);
        g.fill(panelX + 1, topPos + 1, panelX + w - 1, topPos + imageHeight - 1, 0xFF555555);
        g.fill(panelX + 1, topPos + 1, panelX + w - 3, topPos + imageHeight - 3, 0xFFFFFFFF);
        g.fill(panelX + 3, topPos + 3, panelX + w - 3, topPos + imageHeight - 3, 0xFFC6C6C6);
        g.drawString(font, "Tubuh", panelX + 8, topPos + 7, 0x404040, false);

        for (int i = 0; i < BodyMenu.BODY_SLOTS; i++) {
            Slot slot = menu.slots.get(i);
            int x = leftPos + slot.x;
            int y = topPos + slot.y;
            g.fill(x - 1, y - 1, x + 17, y + 17, 0xFFFFFFFF);
            g.fill(x - 1, y - 1, x + 16, y + 16, 0xFF373737);
            g.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
            for (int line = 0; line < LABELS[i].length; line++) {
                String text = LABELS[i][line];
                g.drawString(font, text, x + 8 - font.width(text) / 2, y + 19 + line * 9, 0x404040, false);
            }
        }

        if (minecraft.player != null) {
            // Model referensi di panel (memakai skin pemain dan blok yang terpasang)
            g.fill(panelX + 34, topPos + 20, panelX + 86, topPos + 154, 0xFF000000);
            InventoryScreen.renderEntityInInventoryFollowsMouse(g,
                    panelX + 35, topPos + 21, panelX + 85, topPos + 153,
                    40, 0.0625F, mouseX, mouseY, minecraft.player);
            // Model kecil di kotak inventory vanilla
            InventoryScreen.renderEntityInInventoryFollowsMouse(g,
                    leftPos + 26, topPos + 8, leftPos + 75, topPos + 78,
                    30, 0.0625F, mouseX, mouseY, minecraft.player);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // Teks sudah digambar di renderBg.
    }
}
