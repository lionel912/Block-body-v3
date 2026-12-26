package com.example.blockbody.network;

import com.example.blockbody.BlockBody;
import com.example.blockbody.menu.BodyCraftingMenu;
import com.example.blockbody.menu.BodyMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client -> server: minta membuka menu BlockBody. Tidak membawa data apa pun. */
public record OpenBodyMenuPayload() implements CustomPacketPayload {
    public static final OpenBodyMenuPayload INSTANCE = new OpenBodyMenuPayload();

    public static final Type<OpenBodyMenuPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BlockBody.MODID, "open_body_menu"));

    public static final StreamCodec<ByteBuf, OpenBodyMenuPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenBodyMenuPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        // Hanya dari inventory biasa, dan tidak sambil memegang item di kursor.
        if (!player.isAlive() || player.isSpectator()
                || (player.containerMenu != player.inventoryMenu
                        && !(player.containerMenu instanceof BodyCraftingMenu))
                || !player.containerMenu.getCarried().isEmpty()) {
            return;
        }
        // Kembalikan isi grid crafting 2x2 ke inventory sebelum pindah menu.
        player.inventoryMenu.removed(player);
        player.openMenu(new SimpleMenuProvider(
                (id, inventory, p) -> BodyMenu.forServer(id, inventory, player),
                Component.literal("BlockBody")));
    }
}
