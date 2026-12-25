package com.example.blockbody.data;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockTraits {

    private BlockTraits() {}

    public enum Trait {
        SPEED,
        FEATHER_FALLING,
        SLOWNESS,
        BOUNCE,
        FIRE_RESISTANCE,
        FIRE_VULNERABILITY,
        DEFENSE,
        BLOCK_BREAKING
    }

    public static boolean has(BlockState state, Trait trait) {
        Block block = state.getBlock();

        return switch (trait) {
            case SPEED ->
                    block == Blocks.MOSS_BLOCK
                    || block == Blocks.SUGAR_CANE
                    || block == Blocks.SHORT_GRASS;

            case FEATHER_FALLING ->
                    block == Blocks.HAY_BLOCK
                    || block == Blocks.WHITE_WOOL
                    || block == Blocks.MOSS_BLOCK;

            case SLOWNESS ->
                    block == Blocks.HONEY_BLOCK
                    || block == Blocks.SOUL_SAND
                    || block == Blocks.SOUL_SOIL;

            case BOUNCE ->
                    block == Blocks.SLIME_BLOCK;

            case FIRE_RESISTANCE ->
                    block == Blocks.OBSIDIAN
                    || block == Blocks.CRYING_OBSIDIAN
                    || block == Blocks.NETHERITE_BLOCK;

            case FIRE_VULNERABILITY ->
                    block == Blocks.WHITE_WOOL
                    || block == Blocks.HAY_BLOCK
                    || block == Blocks.OAK_PLANKS;

            case DEFENSE ->
                    block == Blocks.OBSIDIAN
                    || block == Blocks.CRYING_OBSIDIAN
                    || block == Blocks.NETHERITE_BLOCK
                    || block == Blocks.DIAMOND_BLOCK
                    || block == Blocks.IRON_BLOCK
                    || block == Blocks.STONE;

            case BLOCK_BREAKING ->
                    state.getDestroySpeed(
                            net.minecraft.world.level.EmptyBlockGetter.INSTANCE,
                            net.minecraft.core.BlockPos.ZERO
                    ) >= 0;
        };
    }

    public static float hardness(BlockState state) {
        return state.getDestroySpeed(
                net.minecraft.world.level.EmptyBlockGetter.INSTANCE,
                net.minecraft.core.BlockPos.ZERO
        );
    }

    public static int defenseLevel(BlockState state) {
        float hardness = hardness(state);

        if (hardness >= 50.0F) return 5;
        if (hardness >= 10.0F) return 4;
        if (hardness >= 5.0F) return 3;
        if (hardness >= 2.0F) return 2;
        if (hardness >= 0.5F) return 1;

        return 0;
    }

    public static int breakingLevel(BlockState state) {
        return defenseLevel(state);
    }
}
