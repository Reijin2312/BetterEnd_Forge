package org.betterx.betterend.registry;

import org.betterx.bclib.api.v2.ComposterAPI;
import org.betterx.bclib.api.v3.tag.BCLBlockTags;
import org.betterx.betterend.BetterEnd;
import org.betterx.betterend.item.tool.EndHammerItem;
import org.betterx.betterend.world.biome.EndBiome;
import org.betterx.worlds.together.tag.v3.CommonBlockTags;
import org.betterx.worlds.together.tag.v3.CommonItemTags;
import org.betterx.worlds.together.tag.v3.TagManager;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import com.google.common.collect.Lists;

import java.util.List;

public class EndTags {
    // Table with common (c) tags:
    // https://fabricmc.net/wiki/tutorial:tags

    // Block Tags
    public static final TagKey<Block> PORTALS = TagManager.BLOCKS.makeTag("minecraft", "portals");
    public static final TagKey<Block> PEDESTALS = TagManager.BLOCKS.makeTag(BetterEnd.MOD_ID, "pedestal");

    // Item Tags
    public static final TagKey<Item> ENDER_PEARL_DUSTS = TagManager.ITEMS.makeCommonTag("dusts/ender_pearl");
    private static final TagKey<Item> LEGACY_ENDER_PEARL_DUSTS = TagManager.ITEMS.makeTag("forge", "dusts/ender_pearl");
    public static final TagKey<Item> ALLOYING_IRON = TagManager.ITEMS.makeTag(BetterEnd.MOD_ID, "alloying_iron");
    public static final TagKey<Item> ALLOYING_GOLD = TagManager.ITEMS.makeTag(BetterEnd.MOD_ID, "alloying_gold");
    public static final TagKey<Item> ALLOYING_COPPER = TagManager.ITEMS.makeTag(BetterEnd.MOD_ID, "alloying_copper");

    public static final TagKey<Block> BONEMEAL_SOURCE_DRAGON_BONE = TagManager.BLOCKS.makeTogetherTag(
            "bonemeal/source/dragon_bone"
    );
    public static final TagKey<Block> BONEMEAL_TARGET_DRAGON_BONE = TagManager.BLOCKS.makeTogetherTag(
            "bonemeal/target/dragon_bone"
    );

    public static final TagKey<Block> BONEMEAL_SOURCE_WATER_GRASS = TagManager.BLOCKS.makeTag(
            BetterEnd.MOD_ID,
            "bonemeal/source/water_grass"
    );

    public static final TagKey<Block> BONEMEAL_TARGET_WATER_GRASS = TagManager.BLOCKS.makeTag(
            BetterEnd.MOD_ID,
            "bonemeal/target/water_grass"
    );

    public static void register() {
        TagManager.BLOCKS.add(PORTALS, EndBlocks.END_PORTAL_BLOCK);
        TagManager.ITEMS.add(ENDER_PEARL_DUSTS, EndItems.ENDER_DUST);
        TagManager.ITEMS.add(LEGACY_ENDER_PEARL_DUSTS, EndItems.ENDER_DUST);
        TagManager.ITEMS.addOptionalOtherTags(ENDER_PEARL_DUSTS, LEGACY_ENDER_PEARL_DUSTS);
        TagManager.BLOCKS.addOptionalOtherTags(BlockTags.MINEABLE_WITH_AXE,
                TagManager.BLOCKS.makeTag(BetterEnd.MOD_ID, "farmers_delight_cabinets"));
        addEndGround(EndBlocks.THALLASIUM.ore);
        addEndGround(EndBlocks.ENDSTONE_DUST);
        addEndGround(EndBlocks.AMBER_ORE);
        addEndGround(EndBlocks.CAVE_MOSS);

        List<Item> ITEM_HAMMERS = Lists.newArrayList();
        EndItems.getModItems().forEach(item -> {
            if (item.isEdible()) {
                FoodProperties food = item.getFoodProperties();
                if (food != null) {
                    float compost = food.getNutrition() * food.getSaturationModifier() * 0.18F;
                    ComposterAPI.allowCompost(compost, item);
                }
            }
            if (item instanceof EndHammerItem) {
                ITEM_HAMMERS.add(item);
            }
        });
        if (!ITEM_HAMMERS.isEmpty()) {
            TagManager.ITEMS.add(CommonItemTags.HAMMERS, ITEM_HAMMERS.toArray(new Item[0]));
        }

        TagManager.BLOCKS.add(
                CommonBlockTags.END_STONES,
                EndBlocks.ENDER_ORE,
                EndBlocks.BRIMSTONE
        );
        TagManager.BLOCKS.add(CommonBlockTags.END_STONES, EndBlocks.BRIMSTONE);
        TagManager.BLOCKS.add(BlockTags.ANVIL, EndBlocks.AETERNIUM_ANVIL);
        TagManager.BLOCKS.add(BlockTags.BEACON_BASE_BLOCKS, EndBlocks.AETERNIUM_BLOCK);
        TagManager.BLOCKS.add(BlockTags.MINEABLE_WITH_AXE, EndBlocks.AMARANITA_STEM, EndBlocks.AMARANITA_HYPHAE);
        TagManager.ITEMS.add(ItemTags.BEACON_PAYMENT_ITEMS, EndItems.AETERNIUM_INGOT);
        TagManager.BLOCKS.add(
                BlockTags.DRAGON_IMMUNE,
                EndBlocks.ENDER_ORE,
                EndBlocks.ETERNAL_PEDESTAL,
                EndBlocks.FLAVOLITE_RUNED_ETERNAL,
                EndBlocks.FLAVOLITE_RUNED
        );

        TagManager.ITEMS.add(ALLOYING_IRON, Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE, Items.RAW_IRON);
        TagManager.ITEMS.add(ALLOYING_GOLD, Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE, Items.RAW_GOLD);
        TagManager.ITEMS.add(ALLOYING_COPPER, Items.COPPER_ORE, Items.DEEPSLATE_COPPER_ORE, Items.RAW_COPPER);

        TagManager.ITEMS.add(ItemTags.FISHES, EndItems.END_FISH_RAW, EndItems.END_FISH_COOKED);

        // Register bonemeal source/target tags after block registration is complete.
        TagManager.BLOCKS.add(
                BCLBlockTags.BONEMEAL_SOURCE_END_STONE,
                EndBlocks.END_MOSS,
                EndBlocks.CHORUS_NYLIUM,
                EndBlocks.CAVE_MOSS,
                EndBlocks.CRYSTAL_MOSS,
                EndBlocks.SHADOW_GRASS,
                EndBlocks.PINK_MOSS,
                EndBlocks.AMBER_MOSS,
                EndBlocks.JUNGLE_MOSS,
                EndBlocks.SANGNUM,
                EndBlocks.RUTISCUS,
                EndBlocks.PALLIDIUM_FULL,
                EndBlocks.PALLIDIUM_HEAVY,
                EndBlocks.PALLIDIUM_THIN,
                EndBlocks.PALLIDIUM_TINY
        );
        TagManager.BLOCKS.add(BCLBlockTags.BONEMEAL_SOURCE_OBSIDIAN, EndBlocks.MOSSY_OBSIDIAN);
        TagManager.BLOCKS.add(BONEMEAL_SOURCE_DRAGON_BONE, EndBlocks.MOSSY_DRAGON_BONE);
        TagManager.BLOCKS.add(BONEMEAL_TARGET_DRAGON_BONE, EndBlocks.DRAGON_BONE_BLOCK);

        TagManager.BLOCKS.addOtherTags(BONEMEAL_TARGET_WATER_GRASS, CommonBlockTags.END_STONES);
    }

    public static void addEndGround(Block bl) {
        TagManager.BLOCKS.add(CommonBlockTags.END_STONES, bl);
    }

    public static void addBiomeSurfaceToEndGroup(EndBiome b) {
        addEndGround(b.getTopMaterial().getBlock());
        addEndGround(b.getAltTopMaterial().getBlock());
        addEndGround(b.getUnderMaterial().getBlock());
    }
}
