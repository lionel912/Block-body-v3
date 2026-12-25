package com.example.blockbody.event;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.BodyPart;
import com.example.blockbody.data.ModAttachments;
import com.example.blockbody.health.BodyStats;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Menambang dengan lengan berlapis blok: hanya saat tangan utama kosong, dan hanya untuk
 * target yang lebih lunak daripada blok di lengan utama. Jalan di client dan server.
 */
@EventBusSubscriber(modid = BlockBody.MODID)
public final class MiningEvents {
    private MiningEvents() {}

    /** Kekerasan lengan jika lebih keras dari target, selain itu -1. */
    private static float armHardness(Player player, BlockState target, BlockPos pos) {
        if (!player.getMainHandItem().isEmpty()) return -1;
        BodyPart arm = player.getMainArm() == HumanoidArm.RIGHT ? BodyPart.RIGHT_ARM : BodyPart.LEFT_ARM;
        BlockState block = player.getData(ModAttachments.BODY).state(arm);
        if (block.isAir()) return -1;
        float own = block.getDestroySpeed(player.level(), pos);
        float other = target.getDestroySpeed(player.level(), pos);
        return other >= 0 && own > other ? own : -1;
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        float arm = armHardness(player, event.getState(), event.getPosition().orElse(player.blockPosition()));
        if (arm < 0) return;
        // 1x (tangan kosong) sampai 6x (setara pickaxe besi) untuk obsidian.
        event.setNewSpeed(event.getNewSpeed() * (1.0F + 5.0F * BodyStats.hardnessScore(arm)));
    }

    @SubscribeEvent
    public static void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        Player player = event.getEntity();
        BlockState target = event.getTargetBlock();
        float arm = armHardness(player, target, player.blockPosition());
        if (arm < 0) return;
        // Batas tingkatan supaya blok lemah tidak bisa mengambil blok berharga.
        if (target.is(BlockTags.NEEDS_DIAMOND_TOOL) && arm < 30) return;
        if (target.is(BlockTags.NEEDS_IRON_TOOL) && arm < 5) return;
        if (arm >= 1.5F) {
            event.setCanHarvest(true);
        }
    }
}
