package com.example.blockbody.health;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.ModAttachments;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Kecepatan dan berat. Modifier lama selalu dibuang dulu sehingga tidak menumpuk. */
public final class BodyAttributes {
    private BodyAttributes() {}

    private static final ResourceLocation SPEED =
            ResourceLocation.fromNamespaceAndPath(BlockBody.MODID, "body_speed");

    public static void apply(ServerPlayer player) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        speed.removeModifier(SPEED);
        BodyStats stats = BodyStats.of(player.getData(ModAttachments.BODY), player.level(), player.blockPosition());
        double change = stats.speedBonus() - stats.heavyPenalty();
        if (change != 0) {
            speed.addTransientModifier(new AttributeModifier(
                    SPEED, change, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }
}
