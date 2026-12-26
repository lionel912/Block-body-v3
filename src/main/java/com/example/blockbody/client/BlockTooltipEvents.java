package com.example.blockbody.client;

import com.example.blockbody.health.BodyAbilities;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Menampilkan tooltip efek/kategori BlockBody pada blok di inventory (sisi client).
 * Tidak mengubah UI pemasangan blok (BlockBodyScreen).
 */
@EventBusSubscriber(modid = "blockbody", value = Dist.CLIENT)
public class BlockTooltipEvents {

    private static final TagKey<Block> EASY_BREAK = tag("easy_break");
    private static final TagKey<Block> TIER_2 = tag("tier_2");
    private static final TagKey<Block> TIER_3 = tag("tier_3");
    private static final TagKey<Block> TIER_4 = tag("tier_4");
    private static final TagKey<Block> HEAVY = tag("heavy");
    private static final TagKey<Block> FALL_SOFT = tag("fall_soft");
    private static final TagKey<Block> SPEEDY = tag("speedy");
    private static final TagKey<Block> FIRE_RESISTANT = tag("fire_resistant");

    private static TagKey<Block> tag(String path) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("blockbody", path));
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof BlockItem blockItem)) {
            return;
        }

        BlockState state = blockItem.getBlock().defaultBlockState();
        List<Component> lines = new ArrayList<>();

        if (state.is(BodyAbilities.GRANTS_FIRE_RESISTANCE)) {
            lines.add(Component.literal(" • Efek Fire Resistance").withStyle(ChatFormatting.GOLD));
        }
        if (state.is(BodyAbilities.GRANTS_NIGHT_VISION)) {
            lines.add(Component.literal(" • Kepala: Night Vision").withStyle(ChatFormatting.AQUA));
        }
        if (state.is(Blocks.CRAFTING_TABLE)) {
            lines.add(Component.literal(" • Badan: Crafting 3x3").withStyle(ChatFormatting.GREEN));
        }
        if (state.is(FALL_SOFT)) {
            lines.add(Component.literal(" • Feather Falling (Fall Soft)").withStyle(ChatFormatting.AQUA));
        }
        if (state.is(SPEEDY)) {
            lines.add(Component.literal(" • Speed").withStyle(ChatFormatting.GREEN));
        }
        if (state.is(FIRE_RESISTANT)) {
            lines.add(Component.literal(" • Tahan api -15% per bagian").withStyle(ChatFormatting.GOLD));
        }
        if (state.is(HEAVY)) {
            lines.add(Component.literal(" • Heavy").withStyle(ChatFormatting.GRAY));
        }
        if (state.is(EASY_BREAK)) {
            lines.add(Component.literal(" • Rapuh (bonus HP kecil)").withStyle(ChatFormatting.RED));
        }

        if (state.is(TIER_4)) {
            lines.add(Component.literal(" • Tier 4 (Max HP / Defense +)").withStyle(ChatFormatting.LIGHT_PURPLE));
        } else if (state.is(TIER_3)) {
            lines.add(Component.literal(" • Tier 3 (Max HP / Defense +)").withStyle(ChatFormatting.BLUE));
        } else if (state.is(TIER_2)) {
            lines.add(Component.literal(" • Tier 2 (Max HP / Defense +)").withStyle(ChatFormatting.YELLOW));
        }

        if (!lines.isEmpty()) {
            event.getToolTip().add(Component.literal("[BlockBody]").withStyle(ChatFormatting.DARK_AQUA));
            event.getToolTip().addAll(lines);
        }
    }
}
