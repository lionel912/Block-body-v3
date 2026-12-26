package com.example.blockbody.health;

import com.example.blockbody.BlockBody;
import com.example.blockbody.data.BodyData;
import com.example.blockbody.data.BodyPart;
import com.example.blockbody.data.ModAttachments;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class HealthBonus {
    private HealthBonus() {
    }

    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(BlockBody.MODID, "body_health");
    private static final TagKey<Block> TIER_2 = tag("tier_2");
    private static final TagKey<Block> TIER_3 = tag("tier_3");
    private static final TagKey<Block> TIER_4 = tag("tier_4");
    private static final TagKey<Block> EASY_BREAK = tag("easy_break");

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(BlockBody.MODID, name));
    }

    private static double valueOf(BlockState state) {
        if (state.isAir()) return 0.0;

        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String name = key.getPath();
        boolean vanilla = "minecraft".equals(key.getNamespace());

        // Tag kustom tetap bisa dipakai untuk mengatur tier secara manual.
        int tier = 1;
        if (state.is(TIER_4) || (vanilla && isTier4(name))) tier = 4;
        else if (state.is(TIER_3) || (vanilla && isTier3(name))) tier = 3;
        else if (state.is(TIER_2) || (vanilla && isTier2(name))) tier = 2;

        double base = switch (tier) {
            case 4 -> ModConfigs.TIER4.get();
            case 3 -> ModConfigs.TIER3.get();
            case 2 -> ModConfigs.TIER2.get();
            default -> ModConfigs.TIER1.get();
        };

        // Semua blok vanilla diproses otomatis, termasuk varian tangga, slab,
        // pagar, pintu, tombol, dan dekorasi yang tidak tercantum satu per satu.
        boolean easy = state.is(EASY_BREAK) || (vanilla && isEasyBlock(name));
        return easy ? base * 0.35 : base;
    }

    private static boolean hasAny(String name, String... parts) {
        for (String part : parts) if (name.contains(part)) return true;
        return false;
    }

    private static boolean isTier4(String n) {
        return hasAny(n, "netherite", "ancient_debris", "reinforced_deepslate");
    }

    private static boolean isTier3(String n) {
        return hasAny(n, "diamond", "emerald", "obsidian", "crying_obsidian", "netherite_ore");
    }

    private static boolean isTier2(String n) {
        return hasAny(n, "iron", "gold", "copper", "lapis", "redstone", "amethyst",
                "quartz_block", "prismarine", "deepslate", "raw_iron", "raw_gold", "raw_copper");
    }

    private static boolean isEasyBlock(String n) {
        if (n.contains("sandstone")) return false;
        return hasAny(n, "dirt", "grass_block", "sand", "gravel", "clay", "leaves", "wool",
                "carpet", "glass", "pane", "flower", "tulip", "orchid", "daisy", "poppy",
                "torch", "button", "pressure_plate", "sapling", "mushroom", "moss_carpet",
                "vine", "lichen", "kelp", "seagrass", "coral", "azalea", "candle",
                "rail", "ladder", "scaffolding", "snow", "ice", "hay_block", "sponge",
                "dead_bush", "fern", "roots", "crop", "wheat", "carrots", "potatoes",
                "beetroots", "melon", "pumpkin", "cactus", "sugar_cane", "bamboo", "cobweb");
    }

    /** Jumlah bagian tubuh yang terisi blok non-air. */
    public static int filledParts(BodyData data) {
        int count = 0;
        for (BodyPart part : BodyPart.values()) {
            if (!data.state(part).isAir()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Setiap bagian tubuh dihitung sendiri-sendiri berdasarkan tier bloknya.
     * Jadi bonus dipengaruhi sekaligus oleh banyaknya bagian terisi dan jenis/tier blok.
     */
    public static double total(BodyData data) {
        double sum = 0.0;
        for (BodyPart part : BodyPart.values()) {
            sum += valueOf(data.state(part));
        }
        return sum;
    }

    /**
     * Hitung ulang dari nol: modifier lama dibuang dulu, jadi tidak pernah menumpuk.
     * Modifier permanen ikut tersimpan, sehingga darah tidak terpotong saat masuk dunia lagi.
     */
    public static void apply(ServerPlayer player) {
        BodyAttributes.apply(player);
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }
        double bonus = total(player.getData(ModAttachments.BODY));
        maxHealth.removeModifier(ID);
        if (bonus > 0.0) {
            maxHealth.addPermanentModifier(
                    new AttributeModifier(ID, bonus, AttributeModifier.Operation.ADD_VALUE));
        }
        // Tidak menyembuhkan; hanya memotong darah yang melebihi batas.
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }
}
