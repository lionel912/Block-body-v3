package com.example.blockbody.event;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.ModAttachments;
import com.example.blockbody.health.HealthBonus;
import com.example.blockbody.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = BlockBody.MODID)
public final class BodyEvents {
    private BodyEvents() {
    }

    // Breaking or picking up blocks intentionally does NOT auto-equip them.

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HealthBonus.apply(player);
            ModNetwork.syncToAll(player);
        }
    }

    /** Pindahkan data ke entity pemain yang baru (mati atau kembali dari End). */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.setData(ModAttachments.BODY, event.getOriginal().getData(ModAttachments.BODY));
            HealthBonus.apply(player);
            if (!event.isWasDeath()) {
                player.setHealth(Math.min(event.getOriginal().getHealth(), player.getMaxHealth()));
            }
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            HealthBonus.apply(player);
            // Respawn sesudah mati selalu penuh, sama seperti Minecraft biasa.
            if (!event.isEndConquered()) {
                player.setHealth(player.getMaxHealth());
            }
            ModNetwork.syncToAll(player);
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        ModNetwork.syncToAll(event.getEntity());
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer
                && event.getTarget() instanceof ServerPlayer target) {
            PacketDistributor.sendToPlayer(viewer, ModNetwork.payloadFor(target));
        }
    }
}
