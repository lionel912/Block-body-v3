package com.example.blockbody.client;

import com.example.blockbody.BlockBody;
import com.example.blockbody.network.OpenBodyMenuPayload;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Menambahkan tombol BlockBody ke inventory survival. */
@EventBusSubscriber(modid = BlockBody.MODID, value = Dist.CLIENT)
public final class BlockBodyClient {
    private BlockBodyClient() {}

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen screen)) return;

        event.addListener(new BlockBodyButton(screen, () -> {
            if (screen.getMenu().getCarried().isEmpty()) {
                PacketDistributor.sendToServer(OpenBodyMenuPayload.INSTANCE);
            }
        }));
    }
}
