package com.example.blockbody.client;

import com.example.blockbody.BlockBody;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(
    modid = BlockBody.MODID,
    value = Dist.CLIENT
)
public final class BlockBodyClient {
    private static boolean open = false;

    private BlockBodyClient() {}

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen)) {
            return;
        }

        int left = (event.getScreen().width - 176) / 2;
        int top = (event.getScreen().height - 166) / 2;

        event.addListener(Button.builder(
            Component.literal("B"),
            button -> open = !open
        ).bounds(left + 4, top + 5, 18, 18).build());
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (!open ||
            !(event.getScreen() instanceof InventoryScreen)) {
            return;
        }

        GuiGraphics g = event.getGuiGraphics();

        int x = (event.getScreen().width - 176) / 2 + 180;
        int y = (event.getScreen().height - 166) / 2;

        // Panel BlockBody.
        g.fill(x, y, x + 120, y + 150, 0xFF373737);
        g.fill(x + 1, y + 1, x + 119, y + 149, 0xFFC6C6C6);

        g.drawString(
            event.getScreen().getFont(),
            "BlockBody",
            x + 8, y + 8, 0xFF303030, false
        );

        String[] parts = {
            "Kepala", "Badan", "Tangan kiri",
            "Tangan kanan", "Kaki"
        };

        for (int i = 0; i < parts.length; i++) {
            int sy = y + 29 + i * 23;

            g.fill(x + 8, sy, x + 29, sy + 21, 0xFF555555);
            g.fill(x + 10, sy + 2, x + 27, sy + 19, 0xFF999999);

            g.drawString(
                event.getScreen().getFont(),
                parts[i],
                x + 34, sy + 7, 0xFF303030, false
            );
        }
    }
}
