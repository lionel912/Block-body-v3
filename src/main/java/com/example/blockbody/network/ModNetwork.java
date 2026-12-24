package com.example.blockbody.client;

import com.example.blockbody.BlockBody;
import net.minecraft.client.Minecraft;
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
            open = false;
            return;
        }

        int left = (event.getScreen().width - 176) / 2;
        int top = (event.getScreen().height - 166) / 2;

        event.addListener(Button.builder(
            Component.empty(),
            button -> open = !open
        ).bounds(left + 4, top + 5, 18, 18).build());
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen)) {
            return;
        }

        GuiGraphics g = event.getGuiGraphics();
        int left = (event.getScreen().width - 176) / 2;
        int top = (event.getScreen().height - 166) / 2;

        // Pixel-art muka Steve
        int x = left + 7;
        int y = top + 8;
        int s = 2;

        int hair = 0xFF51351F;
        int skin = 0xFFC58B58;
        int eye = 0xFF202D39;
        int dark = 0xFF68442B;

        g.fill(x, y, x + 12, y + 12, skin);

        // Rambut
        g.fill(x, y, x + 12, y + 4, hair);
        g.fill(x, y + 2, x + 2, y + 6, hair);
        g.fill(x + 10, y + 2, x + 12, y + 6, hair);

        // Mata
        g.fill(x + s, y + 6, x + 2 * s, y + 8, eye);
        g.fill(x + 4 * s, y + 6, x + 5 * s, y + 8, eye);

        // Hidung dan mulut
        g.fill(x + 5, y + 8, x + 7, y + 10, dark);
        g.fill(x + 4, y + 10, x + 8, y + 12, dark);

        if (!open) {
            return;
        }

        int px = left + 180;
        int py = top;

        g.fill(px, py, px + 120, py + 150, 0xFF373737);
        g.fill(px + 1, py + 1, px + 119, py + 149, 0xFFC6C6C6);

        var font = Minecraft.getInstance().font;
        g.drawString(font, "BlockBody",
                px + 8, py + 8, 0xFF303030, false);

        String[] parts = {
            "Kepala", "Badan", "Tangan kiri",
            "Tangan kanan", "Kaki"
        };

        for (int i = 0; i < parts.length; i++) {
            int sy = py + 29 + i * 23;

            g.fill(px + 8, sy, px + 29, sy + 21, 0xFF555555);
            g.fill(px + 10, sy + 2, px + 27, sy + 19, 0xFF999999);

            g.drawString(font, parts[i],
                    px + 34, sy + 7, 0xFF303030, false);
        }
    }
}
