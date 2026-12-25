package com.example.blockbody.health;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.BodyPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Semua angka efek dihitung di sini dari properti blok dan tag.
 * Nilai positif pada *Reduction berarti damage berkurang (0.25 = -25%).
 */
public record BodyStats(float physicalReduction, float blastReduction, float fireResist, float fireWeakness,
                        float fallReduction, double speedBonus, double heavyPenalty, boolean slimeLegs) {

    public static final TagKey<Block> HEAVY = tag("heavy");
    public static final TagKey<Block> FALL_SOFT = tag("fall_soft");
    public static final TagKey<Block> SPEEDY = tag("speedy");
    public static final TagKey<Block> FIRE_RESISTANT = tag("fire_resistant");

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(BlockBody.MODID, name));
    }

    /** Porsi tiap bagian; jumlahnya 1.0. Urutan sama dengan BodyPart. */
    private static final float[] WEIGHT = {0.15F, 0.35F, 0.10F, 0.10F, 0.15F, 0.15F};

    /** Kekerasan mining 0..1 (skala logaritma, obsidian = 1). Negatif = tak bisa dihancurkan. */
    public static float hardnessScore(float hardness) {
        if (hardness < 0) return 1.0F;
        return (float) Math.min(1.0, Math.log1p(hardness) / Math.log1p(50.0));
    }

    /** Ketahanan ledakan 0..1, terpisah dari kekerasan (obsidian = 1). */
    private static float blastScore(float resistance) {
        return (float) Math.min(1.0, Math.log1p(Math.max(0, resistance)) / Math.log1p(1200.0));
    }

    public static BodyStats of(BodyData data, Level level, BlockPos pos) {
        float physical = 0, blast = 0, resist = 0, weak = 0, fall = 0;
        double speed = 0, heavy = 0;
        boolean slime = false;

        for (BodyPart part : BodyPart.values()) {
            BlockState state = data.state(part);
            if (state.isAir()) continue;
            float weight = WEIGHT[part.ordinal()];
            boolean leg = part == BodyPart.RIGHT_LEG || part == BodyPart.LEFT_LEG;

            physical += 0.40F * weight * hardnessScore(state.getDestroySpeed(level, pos));
            blast += 0.60F * weight * blastScore(state.getBlock().getExplosionResistance());

            if (state.is(FIRE_RESISTANT)) {
                resist += 0.15F;
            } else if (state.ignitedByLava() || state.getFlammability(level, pos, Direction.UP) > 0) {
                weak += 0.12F;
            }
            if (state.is(FALL_SOFT)) fall += leg ? 0.30F : 0.08F;
            if (state.is(HEAVY)) heavy += 0.04;
            if (leg && state.is(SPEEDY)) speed += 0.08;
            if (leg && state.is(Blocks.SLIME_BLOCK)) slime = true;
        }
        return new BodyStats(physical, blast, Math.min(resist, 0.90F), weak,
                Math.min(fall, 0.85F), speed, heavy, slime);
    }
}
