package org.betterx.betterend.integration;

import org.betterx.betterend.item.material.EndToolMaterial;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import vectorwing.farmersdelight.common.block.CabinetBlock;
import vectorwing.farmersdelight.common.item.KnifeItem;

import java.util.List;

public final class FarmersDelightCompat {
    private static final List<String> WOODS = List.of("dragon_tree", "end_lotus", "helix_tree", "jellyshroom", "lacugrove", "lucernia", "mossy_glowshroom", "pythadendron", "tenanea", "umbrella_tree");

    private FarmersDelightCompat() {
    }

    public static void registerCabinets() {
        for (String wood : WOODS) {
            String name = wood + "_cabinet";
            Block cabinet = new CabinetBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F).sound(SoundType.WOOD));
            EndBlocks.registerBlock(name, cabinet);
        }
    }

    public static void registerKnives() {
        EndItems.registerEndTool("thallasium_knife", knife(EndToolMaterial.THALLASIUM, false));
        EndItems.registerEndTool("terminite_knife", knife(EndToolMaterial.TERMINITE, false));
        EndItems.registerEndTool("aeternium_knife", knife(EndToolMaterial.AETERNIUM, true));
    }

    private static KnifeItem knife(Tier tier, boolean fireResistant) {
        var properties = new Item.Properties();
        if (fireResistant) properties.fireResistant();
        return new KnifeItem(tier, 0.5F, -2.0F, properties);
    }
}
