package com.example.blockbody.health;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.ModAttachments;
import com.example.blockbody.network.BouncePayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Efek yang hanya berlaku saat kejadiannya terjadi (damage dan jatuh). Semua di server. */
@EventBusSubscriber(modid = BlockBody.MODID)
public final class BodyEffects {
    private BodyEffects() {}

    private static BodyStats stats(ServerPlayer player) {
        return BodyStats.of(player.getData(ModAttachments.BODY), player.level(), player.blockPosition());
    }

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        DamageSource source = event.getSource();
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;

        BodyStats stats = stats(player);
        float multiplier = 1.0F;
        if (source.is(DamageTypeTags.IS_FIRE)) {
            multiplier = (1.0F + stats.fireWeakness()) * (1.0F - stats.fireResist());
        } else if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            multiplier = 1.0F - stats.blastReduction();
        } else if (source.is(DamageTypeTags.IS_FALL)) {
            multiplier = 1.0F - stats.fallReduction();
        } else if (!source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            multiplier = 1.0F - stats.physicalReduction();
        }
        event.setAmount(event.getAmount() * multiplier);
    }

    /** Slime di kaki: memantul, kecuali sambil jongkok. Pantulan mengecil sampai berhenti. */
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        float distance = event.getDistance();
        if (distance < 2.0F || player.isShiftKeyDown() || !stats(player).slimeLegs()) return;

        event.setCanceled(true);
        float velocity = (float) Math.min(1.6, Math.sqrt(2 * 0.08 * distance) * 0.8);
        PacketDistributor.sendToPlayer(player, new BouncePayload(velocity));
        player.level().playSound(null, player.blockPosition(), SoundEvents.SLIME_BLOCK_FALL,
                player.getSoundSource(), 1.0F, 1.0F);
    }
}
