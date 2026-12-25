package com.example.blockbody.command;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.BodyPart;
import com.example.blockbody.data.ModAttachments;
import com.example.blockbody.health.BodyStats;
import com.example.blockbody.health.HealthBonus;
import com.example.blockbody.menu.BodyMenu;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Locale;

/** /blockbody status | reset [bagian] | set <bagian> <blok> */
@EventBusSubscriber(modid = BlockBody.MODID)
public final class BodyCommand {
    private BodyCommand() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> reset = Commands.literal("reset")
                .executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    for (BodyPart part : BodyPart.values()) {
                        replace(player, part, ItemStack.EMPTY);
                    }
                    return 1;
                });
        LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set")
                .requires(source -> source.hasPermission(2));

        for (BodyPart part : BodyPart.values()) {
            String name = part.name().toLowerCase(Locale.ROOT);
            reset.then(Commands.literal(name)
                    .executes(c -> setPart(c.getSource(), part, Blocks.AIR)));
            set.then(Commands.literal(name)
                    .then(Commands.argument("blok", BlockStateArgument.block(event.getBuildContext()))
                            .executes(c -> setPart(c.getSource(), part,
                                    BlockStateArgument.getBlock(c, "blok").getState().getBlock()))));
        }

        event.getDispatcher().register(Commands.literal("blockbody")
                .then(reset)
                .then(set)
                .then(Commands.literal("status").executes(c -> {
                    ServerPlayer player = c.getSource().getPlayerOrException();
                    var data = player.getData(ModAttachments.BODY);
                    double bonus = HealthBonus.total(data);
                    int filled = HealthBonus.filledParts(data);
                    c.getSource().sendSuccess(() -> Component.literal(
                            "Bagian tubuh terisi: " + filled + "/" + BodyPart.values().length
                                    + " | Bonus Max Health: +" + bonus
                                    + " poin darah (" + (bonus / 2.0) + " hati)"), false);
                    BodyStats s = BodyStats.of(data, player.level(), player.blockPosition());
                    c.getSource().sendSuccess(() -> Component.literal(String.format(Locale.ROOT,
                            "Serangan -%.0f%% | Ledakan -%.0f%% | Jatuh -%.0f%%\nApi -%.0f%% / +%.0f%% | Speed %+.0f%% | Slime: %s",
                            s.physicalReduction() * 100, s.blastReduction() * 100, s.fallReduction() * 100,
                            s.fireResist() * 100, s.fireWeakness() * 100,
                            (s.speedBonus() - s.heavyPenalty()) * 100, s.slimeLegs() ? "ya" : "tidak")), false);
                    return 1;
                })));
    }

    private static int setPart(CommandSourceStack source, BodyPart part, Block block)
            throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack stack = new ItemStack(block);
        if (block != Blocks.AIR && !BodyMenu.isBodyBlock(stack)) {
            source.sendFailure(Component.literal("Blok itu tidak bisa dipasang ke tubuh."));
            return 0;
        }
        replace(player, part, stack);
        return 1;
    }

    /** Ganti isi satu bagian; item lama dikembalikan ke pemain. */
    private static void replace(ServerPlayer player, BodyPart part, ItemStack stack) {
        // Tutup menu dulu supaya isi slot yang terbuka tidak menimpa data (mencegah duplikasi).
        if (player.containerMenu instanceof BodyMenu) {
            player.closeContainer();
        }
        BodyData data = player.getData(ModAttachments.BODY);
        ItemStack old = data.item(part);
        BodyMenu.save(player, data.withItem(part, stack));
        if (!old.isEmpty()) {
            player.getInventory().placeItemBackInInventory(old);
        }
    }
}
