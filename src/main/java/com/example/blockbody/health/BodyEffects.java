package com.example.blockbody.health;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.BodyPart;
import com.example.blockbody.data.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Applies short refreshed effects based on currently equipped body blocks. */
@EventBusSubscriber(modid = BlockBody.MODID)
public final class BodyEffects {
    private BodyEffects() {}

    private static boolean isFireproof(Block block) {
        return block == Blocks.NETHERRACK || block == Blocks.OBSIDIAN
                || block == Blocks.CRYING_OBSIDIAN || block == Blocks.BASALT
                || block == Blocks.POLISHED_BASALT || block == Blocks.BLACKSTONE
                || block == Blocks.POLISHED_BLACKSTONE || block == Blocks.ANCIENT_DEBRIS
                || block == Blocks.NETHERITE_BLOCK || block == Blocks.MAGMA_BLOCK;
    }

    private static boolean isHeavy(Block block) {
        return block == Blocks.OBSIDIAN || block == Blocks.CRYING_OBSIDIAN
                || block == Blocks.ANVIL || block == Blocks.CHIPPED_ANVIL
                || block == Blocks.DAMAGED_ANVIL || block == Blocks.DEEPSLATE
                || block == Blocks.COBBLED_DEEPSLATE || block == Blocks.IRON_BLOCK
                || block == Blocks.GOLD_BLOCK || block == Blocks.COPPER_BLOCK
                || block == Blocks.RAW_IRON_BLOCK || block == Blocks.RAW_GOLD_BLOCK
                || block == Blocks.RAW_COPPER_BLOCK || block == Blocks.ANCIENT_DEBRIS
                || block == Blocks.NETHERITE_BLOCK;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;

        BodyData body = player.getData(ModAttachments.BODY);
        boolean fireproof = false;
        int heavyParts = 0;
        for (BodyPart part : BodyPart.values()) {
            BlockState state = body.state(part);
            if (state.isAir()) continue;
            Block block = state.getBlock();
            fireproof |= isFireproof(block);
            if (isHeavy(block)) heavyParts++;
        }

        // Refresh short duration while the qualifying block is equipped.
        if (fireproof) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 45, 0, true, false, true));
        }
        if (heavyParts > 0) {
            int amplifier = heavyParts >= 3 ? 1 : 0;
        
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, amplifier, true, false, true));
        }
    }
}
