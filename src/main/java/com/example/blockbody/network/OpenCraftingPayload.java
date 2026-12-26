package com.example.blockbody.network;

import com.example.blockbody.BlockBody;
import com.example.blockbody.health.BodyAbilities;
import com.example.blockbody.menu.BodyCraftingMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client -> server: buka inventory crafting 3x3. Server memeriksa ulang syaratnya. */
public record OpenCraftingPayload() implements CustomPacketPayload {
    public static final OpenCraftingPayload INSTANCE = new OpenCraftingPayload();

    public static final Type<OpenCraftingPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BlockBody.MODID, "open_crafting"));

    public static final StreamCodec<ByteBuf, OpenCraftingPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenCraftingPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        if (!player.isAlive() || player.isSpectator() || player.isCreative()
                || player.containerMenu != player.inventoryMenu
                || !BodyAbilities.hasCraftingBody(player)) {
            return;
        }
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, p) -> new BodyCraftingMenu(id, inventory,
                        ContainerLevelAccess.create(player.level(), player.blockPosition())),
                Component.translatable("container.crafting")));
    }
}
