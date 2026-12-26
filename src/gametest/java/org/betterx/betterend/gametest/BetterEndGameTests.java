package org.betterx.betterend.gametest;

import net.minecraft.world.item.TieredItem;
import org.betterx.bclib.config.WoodenContent;
import net.minecraft.world.item.BlockItem;
import org.betterx.bclib.config.Configs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraftforge.fml.ModList;
import org.betterx.betterend.blocks.HydrothermalVentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.betterx.betterend.config.FarmersDelightConfig;
import org.betterx.betterend.registry.EndItems;
import org.betterx.betterend.registry.EndEntities;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.InteractionHand;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import org.betterx.betterend.blocks.basis.EndLanternBlock;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndPortals;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder("betterend")
@PrefixGameTestTemplate(false)
public final class BetterEndGameTests {
    private static final String TEMPLATE = "biome/lantern_woods/stump_1";

    private BetterEndGameTests() {}

    @GameTest(template = TEMPLATE)
    public static void lacugroveBlocksCanBePicked(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(1, 2, 1));
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "end_pick_block_test"));
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        for (String name : new String[]{"lacugrove_log", "lacugrove_bark"}) {
            var id = new ResourceLocation("betterend", name);
            var block = BuiltInRegistries.BLOCK.get(id);
            var item = BuiltInRegistries.ITEM.get(id);
            helper.assertTrue(item instanceof BlockItem blockItem && blockItem.getBlock() == block,
                    name + " must have an item registered for its block");
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            var state = level.getBlockState(pos);
            helper.assertTrue(block.getCloneItemStack(state, hit, level, pos, player).is(item),
                    name + " must yield its own item when picked");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void farmersDelightCabinetsAndKnivesLoadInGame(GameTestHelper helper) {
        var level = helper.getLevel();
        var cabinetId = ResourceLocation.tryParse("betterend:dragon_tree_cabinet");
        var knifeId = ResourceLocation.tryParse("betterend:thallasium_knife");
        boolean installed = (FarmersDelightConfig.isEnabled() && ModList.get().isLoaded("farmersdelight"));
        var cabinet = BuiltInRegistries.BLOCK.getOptional(cabinetId);
        var knife = BuiltInRegistries.ITEM.getOptional(knifeId);
        helper.assertTrue(cabinet.isPresent() == installed && knife.isPresent() == installed,
                "Farmer's Delight entries must follow the installed mod");
        for (var itemId : java.util.List.of(cabinetId, knifeId)) {
            var recipeId = itemId.withPath("compat/farmersdelight/" + itemId.getPath());
            helper.assertTrue(level.getServer().getRecipeManager().byKey(recipeId).isPresent() == installed,
                    "Wrong availability of " + recipeId);
        }
        if (installed) {
            var pos = new BlockPos(1, 1, 1);
            helper.setBlock(pos, cabinet.orElseThrow());
            helper.assertTrue(level.getBlockState(helper.absolutePos(pos)).is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE),
                    "The Farmer's Delight cabinet must be mineable with an axe");
            var blockEntity = level.getBlockEntity(helper.absolutePos(pos));
            helper.assertTrue(blockEntity instanceof Container && blockEntity.getType().isValid(level.getBlockState(helper.absolutePos(pos))),
                    "The Farmer's Delight cabinet block entity must support the new block");
            var storage = (Container) blockEntity;
            storage.setItem(0, new ItemStack(net.minecraft.world.item.Items.STICK, 3));
            helper.assertTrue(storage.getItem(0).getCount() == 3, "Cabinet must store its inventory");
            var stack = new ItemStack(knife.orElseThrow());
            var knives = TagKey.create(Registries.ITEM, ResourceLocation.tryParse("forge:tools/knives"));
            helper.assertTrue(stack.is(knives) && stack.isDamageableItem(), "The knife must support durability and cutting recipes");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void vanillaBackportSpearsAreOptional(GameTestHelper helper) {
        var level = helper.getLevel();
        var id = ResourceLocation.tryParse("betterend:thallasium_spear");
        boolean installed = ModList.get().isLoaded("vanillabackport");
        var spear = BuiltInRegistries.ITEM.getOptional(id);
        var recipeId = ResourceLocation.tryParse("betterend:compat/vanillabackport/thallasium_spear");
        var recipe = level.getRecipeManager().byKey(recipeId);
        helper.assertTrue(spear.isPresent() == installed, "Spear must be registered only with Vanilla Backport");
        helper.assertTrue(recipe.isPresent() == installed, "Spear recipe must load only with Vanilla Backport");
        if (installed) {
            var stack = new ItemStack(spear.orElseThrow());
            var spearTag = TagKey.create(Registries.ITEM, ResourceLocation.tryParse("minecraft:spears"));
            helper.assertTrue(stack.is(spearTag) && stack.getItem() instanceof TieredItem,
                    "The new item must be a tiered spear");
            var stockSpear = BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse("minecraft:iron_spear"));
            helper.assertTrue(stockSpear.isPresent() && stack.getUseAnimation() == new ItemStack(stockSpear.orElseThrow()).getUseAnimation(),
                    "The new item must use the same charging animation as Vanilla Backport's iron spear");
            var result = recipe.orElseThrow().getResultItem(level.registryAccess());
            helper.assertTrue(result.is(stack.getItem()), "The recipe must produce the new spear");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void woodenLaddersIntegrateWithWoodworksAndQuark(GameTestHelper helper) {
        var level = helper.getLevel();
        var ladderId = ResourceLocation.tryParse("betterend:dragon_tree_ladder");
        var ladder = BuiltInRegistries.ITEM.get(ladderId);
        var quarkLadders = ResourceLocation.tryParse("quark:ladders");
        helper.assertTrue(new ItemStack(ladder).is(TagKey.create(Registries.ITEM, quarkLadders)),
                "Quark's item tag must include the wooden ladder");
        helper.assertTrue(BuiltInRegistries.BLOCK.get(ladderId).defaultBlockState().is(TagKey.create(Registries.BLOCK, quarkLadders)),
                "Quark's block tag must include the wooden ladder");

        var recipeId = ResourceLocation.tryParse("betterend:compat/woodworks/dragon_tree_ladder");
        var recipe = level.getRecipeManager().byKey(recipeId);
        var shouldBeLoaded = ModList.get().isLoaded("woodworks") && Configs.MAIN_CONFIG.woodenUtilityBlocks();
        helper.assertTrue(recipe.isPresent() == shouldBeLoaded, "Wrong presence of the optional Woodworks recipe");
        if (shouldBeLoaded) {
            var sawmillRecipe = recipe.orElseThrow();
            var serializer = BuiltInRegistries.RECIPE_SERIALIZER.getKey(sawmillRecipe.getSerializer());
            helper.assertTrue(ResourceLocation.tryParse("woodworks:sawmill").equals(serializer),
                    "The ladder recipe must use the Woodworks sawmill");
            var planks = BuiltInRegistries.ITEM.get(ResourceLocation.tryParse("betterend:dragon_tree_planks"));
            helper.assertTrue(sawmillRecipe.getIngredients().size() == 1
                            && sawmillRecipe.getIngredients().get(0).test(new ItemStack(planks)),
                    "The sawmill must accept planks of the matching wood");
            helper.assertTrue(sawmillRecipe.getResultItem(level.registryAccess()).is(ladder),
                    "The sawmill must produce the wooden ladder");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void lanternDefaultsToDry(GameTestHelper helper) {
        BlockState state = EndBlocks.END_STONE_LANTERN.defaultBlockState();
        helper.assertTrue(state.hasProperty(EndLanternBlock.WATERLOGGED), "End lantern has no waterlogged property");
        helper.assertTrue(!state.getValue(EndLanternBlock.WATERLOGGED), "End lantern defaults to waterlogged");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void invalidPortalIdsUseSafeFallbacks(GameTestHelper helper) {
        int fallback = EndPortals.getColor(0);
        helper.assertTrue(EndPortals.getColor(-1) == fallback, "Negative portal id has no safe color fallback");
        helper.assertTrue(EndPortals.getColor(Integer.MAX_VALUE) == fallback, "Large portal id has no safe color fallback");
        helper.assertTrue(EndPortals.getWorld(helper.getLevel().getServer(), Integer.MAX_VALUE)
                        == helper.getLevel().getServer().overworld(),
                "Large portal id has no safe world fallback");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void woodenContentConfigurationAppliesToLoadedRecipes(GameTestHelper helper) {
        var config = Configs.MAIN_CONFIG;
        var recipes = helper.getLevel().getServer().getRecipeManager();
        var checks = java.util.Map.of(
                "dragon_tree_chair", config.woodenFurniture(),
                "dragon_tree_chest", config.woodenUtilityBlocks(),
                "dragon_tree_planks", true
        );
        checks.forEach((name, enabled) -> {
            var id = ResourceLocation.tryParse("betterend:" + name);
            var item = BuiltInRegistries.ITEM.getOptional(id).orElseThrow();
            helper.assertTrue(item instanceof BlockItem, "Saved block item was unregistered: " + id);
            helper.assertTrue(WoodenContent.visibleInCreative(item) == enabled, "Wrong creative visibility: " + id);
            helper.assertTrue(recipes.byKey(id).isPresent() == enabled,
                    "Wrong availability in the live recipe manager: " + id);
        });
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void woodenChestsTransferItemsThroughHoppers(GameTestHelper helper) {
        var chest = BuiltInRegistries.BLOCK.stream()
                .filter(block -> BuiltInRegistries.BLOCK.getKey(block).toString().equals("betterend:dragon_tree_chest"))
                .findFirst().orElseThrow(() -> new AssertionError("Missing dragon_tree_chest"));
        var hopperPos = new BlockPos(1, 1, 1);
        var sourcePos = hopperPos.above();
        var destinationPos = hopperPos.below();
        helper.setBlock(destinationPos, chest);
        helper.setBlock(hopperPos, Blocks.HOPPER);
        helper.setBlock(sourcePos, chest);
        var level = helper.getLevel();
        var source = level.getBlockEntity(helper.absolutePos(sourcePos));
        var destination = level.getBlockEntity(helper.absolutePos(destinationPos));
        helper.assertTrue(source instanceof Container && destination instanceof Container,
                "Both wooden chests must have a container block entity");
        var input = (Container) source;
        var output = (Container) destination;
        input.setItem(0, new ItemStack(Items.STICK, 3));
        helper.succeedWhen(() -> {
            helper.assertTrue(input.isEmpty(), "Hopper did not extract all items from the wooden chest");
            var stack = output.getItem(0);
            helper.assertTrue(stack.is(Items.STICK) && stack.getCount() == 3,
                    "Hopper did not insert exactly three sticks into the wooden chest");
            var pos = helper.absolutePos(destinationPos);
            var restored = BlockEntity.loadStatic(pos, level.getBlockState(pos),
                    destination.saveWithFullMetadata());
            helper.assertTrue(restored instanceof Container, "Saved wooden chest did not load as a container");
            var savedStack = ((Container) restored).getItem(0);
            helper.assertTrue(savedStack.is(Items.STICK) && savedStack.getCount() == 3,
                    "Wooden chest lost its inventory after saving and loading");
        });
    }

    @GameTest(template = TEMPLATE)
    public static void endFishKeepsAppearanceWhenCaughtAndReleased(GameTestHelper helper) {
        var level = helper.getLevel();
        var type = EndEntities.END_FISH.type();
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.WATER);
        var fish = helper.spawn(type, pos);
        var appearance = new CompoundTag();
        appearance.putByte("Variant", (byte) 6);
        appearance.putByte("Scale", (byte) 12);
        fish.readAdditionalSaveData(appearance);
        fish.setPos(Vec3.atCenterOf(helper.absolutePos(pos)));
        helper.assertTrue(fish.getVariant() == 6 && fish.getScale() == 1.125F, "Invalid End Fish test fixture");

        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "end_fish_test"));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.assertTrue(fish.interact(player, InteractionHand.MAIN_HAND).consumesAction(),
                "The water bucket did not catch the End Fish");
        var filledBucket = player.getMainHandItem();
        helper.assertTrue(filledBucket.is(EndItems.BUCKET_END_FISH) && fish.isRemoved(),
                "Catching must replace the bucket and remove the fish from the world");

        var releasePos = helper.absolutePos(pos);
        var bucket = (MobBucketItem) filledBucket.getItem();
        bucket.checkExtraContent(player, level, filledBucket, releasePos);
        var released = level.getEntities(type, new AABB(releasePos).inflate(1), entity -> !entity.isRemoved());
        helper.assertTrue(released.size() == 1, "The bucket must release exactly one End Fish");
        var releasedFish = released.get(0);
        helper.assertTrue(releasedFish.fromBucket() && releasedFish.getVariant() == 6
                        && releasedFish.getScale() == 1.125F,
                "The released End Fish must retain its original variant and scale");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 120)
    public static void hydrothermalVentBuildsAndLosesItsBubbleColumn(GameTestHelper helper) {
        var vent = new BlockPos(1, 1, 1);
        var water = vent.above();
        helper.setBlock(vent.below(), EndBlocks.SULPHURIC_ROCK.stone);
        helper.setBlock(vent, EndBlocks.HYDROTHERMAL_VENT.defaultBlockState()
                .setValue(HydrothermalVentBlock.WATERLOGGED, true));
        helper.setBlock(water, Blocks.WATER);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(helper.getBlockState(water).is(EndBlocks.VENT_BUBBLE_COLUMN),
                        "A submerged hydrothermal vent must create a bubble column"))
                .thenExecute(() -> helper.setBlock(vent.below(), Blocks.STONE))
                .thenWaitUntil(() -> helper.assertTrue(helper.getBlockState(vent).is(Blocks.WATER)
                        && helper.getBlockState(water).is(Blocks.WATER),
                        "The vent and its column must turn back into water when the sulphuric rock is removed"))
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void tallUmbrellaMossDropsOnce(GameTestHelper helper) {
        var lower = new BlockPos(1, 2, 1);
        var upper = lower.above();
        helper.setBlock(lower.below(), EndBlocks.END_MOSS);
        var level = helper.getLevel();
        var player = helper.makeMockSurvivalPlayer();
        var hoe = new ItemStack(Items.WOODEN_HOE);
        var area = new net.minecraft.world.phys.AABB(helper.absolutePos(lower)).inflate(2);
        for (var moss : java.util.List.of(EndBlocks.UMBRELLA_MOSS_TALL, EndBlocks.TWISTED_UMBRELLA_MOSS_TALL)) {
            for (var broken : java.util.List.of(lower, upper)) {
                var state = moss.defaultBlockState();
                helper.setBlock(lower, state.setValue(org.betterx.bclib.blocks.BaseDoublePlantBlock.TOP, false));
                helper.setBlock(upper, state.setValue(org.betterx.bclib.blocks.BaseDoublePlantBlock.TOP, true));
                var pos = helper.absolutePos(broken);
                var brokenState = level.getBlockState(pos);
                moss.playerWillDestroy(level, pos, brokenState, player);
                helper.assertTrue(level.removeBlock(pos, false), "Expected to break tall moss");
                moss.playerDestroy(level, player, pos, brokenState, null, hoe);
                helper.assertTrue(helper.getBlockState(lower).isAir() && helper.getBlockState(upper).isAir(),
                        "Breaking either half must remove the whole plant");
                var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area,
                        entity -> entity.getItem().is(moss.asItem()));
                int count = drops.stream().mapToInt(entity -> entity.getItem().getCount()).sum();
                helper.assertTrue(count == 1, "Expected one tall moss from " + moss + " at " + broken + ", got " + count);
                drops.forEach(net.minecraft.world.entity.item.ItemEntity::discard);
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void shearingSilkMothHiveHarvestsOnce(GameTestHelper helper) {
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, EndBlocks.SILK_MOTH_HIVE.defaultBlockState()
                .setValue(org.betterx.betterend.blocks.SilkMothHiveBlock.FACING, net.minecraft.core.Direction.EAST).setValue(org.betterx.betterend.blocks.SilkMothHiveBlock.FULLNESS, 3));
        var player = helper.makeMockSurvivalPlayer();
        var shears = new ItemStack(Items.SHEARS);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, shears);
        helper.useBlock(pos, player);
        helper.useBlock(pos, player);
        var drops = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(helper.absolutePos(pos)).inflate(2), entity -> entity.getItem().is(EndItems.SILK_FIBER));
        helper.assertTrue(drops.size() == 1, "Only the full hive should drop a stack of silk fibre");
        int count = drops.get(0).getItem().getCount();
        helper.assertTrue(count >= 8 && count <= 16, "Expected 8–16 silk fibre, got " + count);
        helper.assertTrue(helper.getBlockState(pos).getValue(org.betterx.betterend.blocks.SilkMothHiveBlock.FULLNESS) == 0
                        && shears.getDamageValue() == 1,
                "One harvest must empty the hive and use one point of shears durability");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void endSlimeChildrenKeepTheParentVariant(GameTestHelper helper) {
        var type = org.betterx.betterend.registry.EndEntities.END_SLIME.type();
        var spawn = new BlockPos(1, 1, 1);
        var parent = helper.spawn(type, spawn);
        parent.setNoAi(true);
        parent.setSlimeType(3);
        parent.setSize(4, true);
        parent.hurt(helper.getLevel().damageSources().generic(), 1000);
        helper.succeedWhen(() -> {
            var area = new net.minecraft.world.phys.AABB(helper.absolutePos(spawn)).inflate(3);
            var children = helper.getLevel().getEntitiesOfClass(org.betterx.betterend.entity.EndSlimeEntity.class,
                    area, slime -> slime != parent);
            helper.assertTrue(children.size() >= 2 && children.size() <= 4,
                    "Expected two to four End Slime children, got " + children.size());
            helper.assertTrue(children.stream().allMatch(slime -> slime.getSlimeType() == 3 && slime.getSize() == 2),
                    "End Slime children must retain the parent variant and half its size");
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void dimensionUsesMultipleModBiomes(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.END);
        helper.assertTrue(level != null, "Missing End dimension");
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        var sampler = level.getChunkSource().randomState().sampler();
        var observed = new java.util.TreeSet<net.minecraft.resources.ResourceLocation>();
        for (int quartX = -512; quartX <= 512; quartX += 32) {
            for (int quartZ = -512; quartZ <= 512; quartZ += 32) {
                source.getNoiseBiome(quartX, 24, quartZ, sampler).unwrapKey().map(net.minecraft.resources.ResourceKey::location)
                        .filter(id -> id.getNamespace().equals("betterend")).ifPresent(observed::add);
            }
        }
        helper.assertTrue(observed.size() >= 3, "Expected distinct BetterEnd biomes from the active generator, got " + observed);
        org.slf4j.LoggerFactory.getLogger(BetterEndGameTests.class).info("Active End biome resolver selected {} mod biomes", observed.size());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void packagedRecipesAndLootTablesLoad(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var recipes = net.minecraft.resources.FileToIdConverter.json("recipes");
        var recipeIds = recipes.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betterend"))
                .map(recipes::fileToId)
                .filter(id -> (FarmersDelightConfig.isEnabled() && ModList.get().isLoaded("farmersdelight")) || !id.getPath().startsWith("compat/farmersdelight/"))
                .filter(id -> ModList.get().isLoaded("vanillabackport") || !id.getPath().startsWith("compat/vanillabackport/"))
                .filter(WoodenContent::generatedRecipeEnabled)
                .filter(id -> ModList.get().isLoaded("woodworks") || !id.getPath().startsWith("compat/woodworks/"))
                .sorted()
                .toList();
        var lootTables = net.minecraft.resources.FileToIdConverter.json("loot_tables");
        var lootIds = lootTables.listMatchingResources(server.getResourceManager()).keySet().stream()
                .filter(id -> id.getNamespace().equals("betterend"))
                .map(lootTables::fileToId)
                .filter(id -> (FarmersDelightConfig.isEnabled() && ModList.get().isLoaded("farmersdelight")) || !id.getPath().endsWith("_cabinet"))
                .sorted()
                .toList();
        if (recipeIds.isEmpty() || lootIds.isEmpty()) {
            throw new AssertionError("Expected the mod's recipes and loot tables in the active data packs");
        }
        var loadedLoot = server.getLootData().getKeys(net.minecraft.world.level.storage.loot.LootDataType.TABLE);
        var missingRecipes = recipeIds.stream().filter(id -> server.getRecipeManager().byKey(id).isEmpty()).toList();
        var missingLoot = lootIds.stream().filter(id -> !loadedLoot.contains(id)).toList();
        if (!missingRecipes.isEmpty() || !missingLoot.isEmpty()) {
            throw new AssertionError("Packaged data failed to load. Recipes: " + missingRecipes + ", loot tables: " + missingLoot);
        }
        org.slf4j.LoggerFactory.getLogger(BetterEndGameTests.class).info("Loaded all {} mod recipes and {} loot tables", recipeIds.size(), lootIds.size());
        helper.succeed();
    }
    @GameTest(template = TEMPLATE)
    public static void boneMealGrowsCharniaUnderwater(GameTestHelper helper) {
        var center = new BlockPos(4, 2, 4);
        var level = helper.getLevel();
        for (var soil : BlockPos.betweenClosed(center.offset(-4, 0, -4), center.offset(4, 0, 4))) {
            level.setBlock(helper.absolutePos(soil), Blocks.END_STONE.defaultBlockState(), 2);
            level.setBlock(helper.absolutePos(soil.above()), Blocks.WATER.defaultBlockState(), 2);
        }
        var powder = new ItemStack(Items.BONE_MEAL);
        helper.assertTrue(net.minecraft.world.item.BoneMealItem.growCrop(powder, level, helper.absolutePos(center)),
                "Submerged End Stone must accept bone meal");
        helper.assertTrue(powder.isEmpty(), "Bone meal must grow at least one Charnia and be consumed");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void biomeConfigKeepsDisabledBiomes(GameTestHelper helper) {
        try {
            org.betterx.betterend.config.BiomeConfigMigrationTest.run();
        } catch (java.io.IOException exception) {
            throw new java.io.UncheckedIOException(exception);
        }
        helper.succeed();
    }
}
