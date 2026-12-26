package com.example.blockbody.network;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.ModAttachments;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(
        modid = BlockBody.MODID,
        bus = EventBusSubscriber.Bus.MOD
)
public final class ModNetwork {
    private ModNetwork() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("4");
        registrar.playToServer(
                OpenBodyMenuPayload.TYPE,
                OpenBodyMenuPayload.STREAM_CODEC,
                OpenBodyMenuPayload::handle
        );
        registrar.playToServer(
                OpenCraftingPayload.TYPE,
                OpenCraftingPayload.STREAM_CODEC,
                OpenCraftingPayload::handle
        );
        registrar.playToClient(
                BouncePayload.TYPE,
                BouncePayload.STREAM_CODEC,
                BouncePayload::handle
        );
        registrar.playToClient(
                BodySyncPayload.TYPE,
                BodySyncPayload.STREAM_CODEC,
                BodySyncPayload::handle
        );
    }

    public static BodySyncPayload payloadFor(Player player) {
        return new BodySyncPayload(
                player.getId(),
                player.getData(ModAttachments.BODY).blockIds()
        );
    }

    public static void syncToAll(Player player) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                player,
                payloadFor(player)
        );
    }
}

