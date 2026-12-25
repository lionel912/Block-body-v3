package com.example.blockbody.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Item blok yang terpasang di tiap bagian tubuh (urutan = BodyPart).
 * ItemStack disimpan utuh supaya nama, enchantment, dan data lain tidak hilang.
 */
public record BodyData(List<ItemStack> items) {
    public static final int SIZE = BodyPart.values().length;

    public static final Codec<BodyData> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.OPTIONAL_CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(BodyData::items)
    ).apply(i, BodyData::new));

    /** Selalu enam entri, dan selalu salinan supaya data tidak bisa diubah dari luar. */
    public BodyData {
        List<ItemStack> copy = new ArrayList<>(SIZE);
        for (int n = 0; n < SIZE; n++) {
            copy.add(n < items.size() ? items.get(n).copy() : ItemStack.EMPTY);
        }
        items = List.copyOf(copy);
    }

    public static BodyData createDefault() {
        return new BodyData(List.of());
    }

    public ItemStack item(BodyPart part) {
        return items.get(part.ordinal()).copy();
    }

    public BlockState state(BodyPart part) {
        ItemStack stack = items.get(part.ordinal());
        if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
            return blockItem.getBlock().defaultBlockState();
        }
        return Blocks.AIR.defaultBlockState();
    }

    public BodyData withItem(BodyPart part, ItemStack stack) {
        List<ItemStack> copy = new ArrayList<>(items);
        copy.set(part.ordinal(), stack);
        return new BodyData(copy);
    }

    /** ID blok untuk dikirim ke client (hanya untuk rendering). */
    public List<ResourceLocation> blockIds() {
        List<ResourceLocation> ids = new ArrayList<>(SIZE);
        for (BodyPart part : BodyPart.values()) {
            ids.add(BuiltInRegistries.BLOCK.getKey(state(part).getBlock()));
        }
        return ids;
    }

    /** Dipakai client untuk membangun data tampilan dari paket sinkronisasi. */
    public static BodyData fromBlockIds(List<ResourceLocation> ids) {
        List<ItemStack> stacks = new ArrayList<>(SIZE);
        for (ResourceLocation id : ids) {
            Block block = BuiltInRegistries.BLOCK.get(id);
            stacks.add(new ItemStack(block));
        }
        return new BodyData(stacks);
    }
}
