package com.example.blockbody.client;

import com.example.blockbody.BlockBody;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(
    modid = BlockBody.MODID,
    value = Dist.CLIENT
)
public final class BlockBodyScreenEvents {

    private BlockBodyScreenEvents() {
    }

    @SubscribeEvent
    public static void onInventoryOpen(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen)) {
            return;
        }

        int x = event.getScreen().width / 2 + 65;
        int y = event.getScreen().height / 2 - 40;

        event.addListener(
            Button.builder(
                net.minecraft.network.chat.Component.literal("BB"),
                button -> Minecraft.getInstance().setScreen(
                    new BlockBodyScreen()
                )
            ).bounds(x, y, 24, 20).build()
        );
    }
}
