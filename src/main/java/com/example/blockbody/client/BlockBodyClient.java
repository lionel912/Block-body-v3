package com.example.blockbody.client;

import com.example.blockbody.BlockBody;
import com.example.blockbody.health.BodyAbilities;
import com.example.blockbody.network.OpenBodyMenuPayload;
import com.example.blockbody.network.OpenCraftingPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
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

    /** Badan Crafting Table: inventory diganti menu crafting 3x3 dari server. */
    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (!(event.getNewScreen() instanceof InventoryScreen)) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isCreative() || player.isSpectator()
                || !BodyAbilities.hasCraftingBody(player)) {
            return;
        }
        event.setCanceled(true);
        PacketDistributor.sendToServer(OpenCraftingPayload.INSTANCE);
    }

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
