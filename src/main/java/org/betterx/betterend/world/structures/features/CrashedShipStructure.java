package org.betterx.betterend.world.structures.features;

import org.betterx.betterend.BetterEnd;
import org.betterx.betterend.registry.EndStructures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.Optional;

public final class CrashedShipStructure extends Structure {
    public static final ResourceKey<StructureTemplatePool> START_POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, BetterEnd.makeID("crashed_ship"));

    public CrashedShipStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public StructureType<CrashedShipStructure> type() {
        return EndStructures.CRASHED_SHIP.structureType;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        var chunk = context.chunkPos();
        var pool = context.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL)
                .getHolderOrThrow(START_POOL);
        var origin = new BlockPos(chunk.getMinBlockX(), -5 + context.random().nextInt(4), chunk.getMinBlockZ());
        // 1.20.1 JigsawPlacement does not have the dimension padding field used by newer versions.
        // Its projected position also identifies the column the jigsaw will actually build on.
        return JigsawPlacement.addPieces(context, pool, Optional.empty(), 1, origin, false,
                        Optional.of(Heightmap.Types.WORLD_SURFACE_WG), 80)
                .filter(stub -> stub.position().getY() >= context.heightAccessor().getMinBuildHeight() + 8);
    }
}
