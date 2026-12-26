package com.example.blockbody.health;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.BodyPart;
import com.example.blockbody.data.ModAttachments;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Kemampuan yang aktif selama blok terpasang. Efek potion dikelola di server. */
@EventBusSubscriber(modid = BlockBody.MODID)
public final class BodyAbilities {
    private BodyAbilities() {}

    public static final TagKey<Block> GRANTS_FIRE_RESISTANCE = tag("grants_fire_resistance");
    public static final TagKey<Block> GRANTS_NIGHT_VISION = tag("grants_night_vision");

    // Night Vision mulai berkedip di bawah 200 tick, jadi diperbarui sebelum itu.
    private static final int DURATION = 400;
    private static final int REFRESH_BELOW = 300;

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(BlockBody.MODID, name));
    }

    public static boolean hasCraftingBody(Player player) {
        return player.getData(ModAttachments.BODY).state(BodyPart.BODY).is(Blocks.CRAFTING_TABLE);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) return;
        BodyData data = player.getData(ModAttachments.BODY);

        boolean fire = false;
        for (BodyPart part : BodyPart.values()) {
            if (data.state(part).is(GRANTS_FIRE_RESISTANCE)) {
                fire = true;
                break;
            }
        }
        update(player, MobEffects.FIRE_RESISTANCE, fire);
        update(player, MobEffects.NIGHT_VISION, data.state(BodyPart.HEAD).is(GRANTS_NIGHT_VISION));
    }

    /** Efek buatan mod ditandai ambient, tanpa partikel, dan berdurasi pendek. */
    private static void update(ServerPlayer player, Holder<MobEffect> effect, boolean wanted) {
        MobEffectInstance current = player.getEffect(effect);
        if (wanted) {
            // Efek yang lebih lama (potion, /effect) tidak disentuh.
            if (current == null || (!current.isInfiniteDuration() && current.getDuration() < REFRESH_BELOW)) {
                player.addEffect(new MobEffectInstance(effect, DURATION, 0, true, false, true));
            }
        } else if (current != null && current.isAmbient() && !current.isVisible()
                && !current.isInfiniteDuration() && current.getDuration() <= DURATION) {
            player.removeEffect(effect);
        }
    }
}
