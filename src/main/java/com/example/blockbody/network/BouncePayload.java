package com.example.blockbody.network;

import com.example.blockbody.BlockBody;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Server -> client: pantulan slime. Hanya kecepatan vertikal yang diganti. */
public record BouncePayload(float velocity) implements CustomPacketPayload {
    public static final Type<BouncePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BlockBody.MODID, "bounce"));

    public static final StreamCodec<ByteBuf, BouncePayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.FLOAT, BouncePayload::velocity, BouncePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BouncePayload payload, IPayloadContext context) {
        Player player = context.player();
        Vec3 motion = player.getDeltaMovement();
        player.setDeltaMovement(motion.x, payload.velocity(), motion.z);
    }
}
