package org.betterx.betterend.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.phys.AABB;
import org.betterx.bclib.blocks.BaseCropBlock;
import org.betterx.betterend.blocks.SilkMothHiveBlock;
import org.betterx.betterend.blocks.UmbrellaTreeClusterBlock;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndEntities;
import org.betterx.betterend.registry.EndItems;
import org.betterx.betterend.world.structures.features.CrashedShipStructure;

import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("betterend")
@PrefixGameTestTemplate(false)
public final class BetterEndSurvivalGameTests {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    @GameTest(template = "biome/lantern_woods/stump_1")
    public static void boneMealGrowsShadowBerriesToHarvest(GameTestHelper helper) {
        helper.setBlock(POS.below(), EndBlocks.SHADOW_GRASS);
        helper.setBlock(POS, EndBlocks.SHADOW_BERRY);
        var level = helper.getLevel();
        var pos = helper.absolutePos(POS);
        var boneMeal = new ItemStack(Items.BONE_MEAL, 4);
        for (int age = 1; age <= 3; age++) {
            helper.assertTrue(BoneMealItem.growCrop(boneMeal, level, pos), "Bone meal rejected an immature Shadow Berry");
            helper.assertTrue(level.getBlockState(pos).getValue(BaseCropBlock.AGE) == age,
                    "Shadow Berry should reach growth stage " + age);
        }
        helper.assertTrue(!BoneMealItem.growCrop(boneMeal, level, pos) && boneMeal.getCount() == 1,
                "A mature crop must not consume any more bone meal");
        var drops = Block.getDrops(level.getBlockState(pos), level, pos, null, null, ItemStack.EMPTY);
        helper.assertTrue(drops.stream().anyMatch(stack -> stack.is(EndItems.SHADOW_BERRY_RAW)),
                "Harvesting mature Shadow Berries must yield berries");
        helper.succeed();
    }

    @GameTest(template = "biome/lantern_woods/stump_1")
    public static void bottleCollectsJuiceAndPreservesNaturalCluster(GameTestHelper helper) {
        helper.setBlock(POS, EndBlocks.UMBRELLA_TREE_CLUSTER.defaultBlockState()
                .setValue(UmbrellaTreeClusterBlock.NATURAL, true));
        var player = helper.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 2));
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        var state = helper.getBlockState(POS);
        helper.assertTrue(state.is(EndBlocks.UMBRELLA_TREE_CLUSTER_EMPTY)
                        && state.getValue(UmbrellaTreeClusterBlock.NATURAL),
                "Bottling must empty the cluster and preserve its natural regrowth flag");
        helper.assertTrue(player.getMainHandItem().getCount() == 1
                        && player.getInventory().contains(new ItemStack(EndItems.UMBRELLA_CLUSTER_JUICE)),
                "Only the full cluster should exchange a glass bottle for juice");
        helper.succeed();
    }

    @GameTest(template = "biome/lantern_woods/stump_1")
    public static void silkMothsExitOnlyThroughAnOpenHiveEntrance(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(POS);
        var exit = POS.east();
        var state = EndBlocks.SILK_MOTH_HIVE.defaultBlockState().setValue(SilkMothHiveBlock.FACING, Direction.EAST);
        helper.setBlock(POS, state);
        helper.setBlock(exit, Blocks.STONE);
        state.randomTick(level, pos, level.getRandom());
        var bounds = new AABB(pos).inflate(3);
        var mothType = EndEntities.SILK_MOTH.type();
        helper.assertTrue(level.getEntities(mothType, bounds, entity -> true).isEmpty(),
                "The hive must not spawn a moth into a blocked exit");
        helper.setBlock(exit, Blocks.AIR);
        state.randomTick(level, pos, level.getRandom());
        var moths = level.getEntities(mothType, bounds, entity -> true);
        helper.assertTrue(moths.size() == 1 && moths.get(0).blockPosition().equals(helper.absolutePos(exit)),
                "Opening the hive must allow exactly one moth out through its front");
        helper.succeed();
    }

    @GameTest(template = "biome/lantern_woods/stump_1", timeoutTicks = 155)
    public static void crystaliteArmorGrantsIndividualAndFullSetEffects(GameTestHelper helper) {
        helper.setBlock(POS.below(), Blocks.STONE);
        helper.setBlock(POS, Blocks.AIR);
        helper.setBlock(POS.above(), Blocks.AIR);
        var wearer = helper.spawnWithNoFreeWill(EndEntities.SILK_MOTH.type(), POS);
        wearer.setItemSlot(EquipmentSlot.CHEST, new ItemStack(EndItems.CRYSTALITE_CHESTPLATE));
        wearer.setItemSlot(EquipmentSlot.LEGS, new ItemStack(EndItems.CRYSTALITE_LEGGINGS));
        wearer.setItemSlot(EquipmentSlot.FEET, new ItemStack(EndItems.CRYSTALITE_BOOTS));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(wearer.hasEffect(MobEffects.DIG_SPEED) && wearer.hasEffect(MobEffects.MOVEMENT_SPEED),
                        "Chestplate and boots must grant Haste and Speed"))
                .thenExecute(() -> {
                    helper.assertTrue(!wearer.hasEffect(MobEffects.REGENERATION), "Partial Crystalite set granted Regeneration");
                    wearer.setItemSlot(EquipmentSlot.HEAD, new ItemStack(EndItems.CRYSTALITE_HELMET));
                })
                .thenWaitUntil(() -> helper.assertTrue(wearer.hasEffect(MobEffects.REGENERATION),
                        "Full Crystalite set must grant Regeneration"))
                .thenSucceed();
    }

    @GameTest(template = "biome/lantern_woods/stump_1")
    public static void crashedShipStructurePlacesLootAndTrap(GameTestHelper helper) {
        var level = helper.getLevel();
        var registries = level.registryAccess();
        var id = new ResourceLocation("betterend", "crashed_ship");
        var structure = registries.registryOrThrow(Registries.STRUCTURE).get(id);
        var structureSet = registries.registryOrThrow(Registries.STRUCTURE_SET).get(id);
        helper.assertTrue(structure instanceof CrashedShipStructure && structureSet != null
                        && structureSet.structures().stream().anyMatch(entry -> entry.structure().value() == structure),
                "Crashed Ship must be registered for structure generation");

        var oldFeature = ResourceKey.create(Registries.PLACED_FEATURE, id);
        for (var entry : registries.registryOrThrow(Registries.BIOME).entrySet()) {
            if (!entry.getKey().location().getNamespace().equals("betterend")) continue;
            boolean stillPlacesShip = entry.getValue().getGenerationSettings().features().stream()
                    .flatMap(features -> features.stream()).anyMatch(feature -> feature.is(oldFeature));
            helper.assertTrue(!stillPlacesShip, entry.getKey().location() + " still generates the old Crashed Ship feature");
        }

        var pool = registries.registryOrThrow(Registries.TEMPLATE_POOL)
                .getHolderOrThrow(CrashedShipStructure.START_POOL).value();
        var origin = helper.absolutePos(BlockPos.ZERO).above(40);
        var room = BoundingBox.fromCorners(origin.offset(4, 1, 5), origin.offset(9, 5, 9));
        var piece = pool.getRandomTemplate(level.getRandom());
        helper.assertTrue(piece.place(level.getStructureManager(), level, level.structureManager(),
                level.getChunkSource().getGenerator(), origin, origin, Rotation.NONE, room, level.getRandom(), false),
                "The Crashed Ship pool must place its treasure room");

        assertShipChest(helper, origin.offset(5, 4, 7), Blocks.CHEST);
        assertShipChest(helper, origin.offset(7, 4, 7), Blocks.TRAPPED_CHEST);
        helper.assertTrue(level.getBlockState(origin.offset(7, 2, 7)).is(Blocks.TNT),
                "Crashed Ship trapped chest is missing its TNT");
        helper.succeed();
    }

    private static void assertShipChest(GameTestHelper helper, BlockPos pos, Block block) {
        var level = helper.getLevel();
        helper.assertTrue(level.getBlockState(pos).is(block)
                        && level.getBlockEntity(pos) instanceof ChestBlockEntity chest
                        && BuiltInLootTables.END_CITY_TREASURE.toString().equals(chest.saveWithFullMetadata().getString("LootTable"))
                        && level.getServer().getLootData().getKeys(LootDataType.TABLE).contains(BuiltInLootTables.END_CITY_TREASURE),
                "Placed " + block + " must use the loaded End City treasure table");
    }
}
