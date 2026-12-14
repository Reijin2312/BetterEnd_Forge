package org.betterx.betterend.item.model;

import org.betterx.betterend.registry.EndEntitiesRenders;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

public class CrystaliteChestplateModel extends HumanoidModel<LivingEntity> {

    private final boolean thinArms;

    public static LayerDefinition getRegularTexturedModelData() {
        return getTexturedModelData(false);
    }

    public static LayerDefinition getThinTexturedModelData() {
        return getTexturedModelData(true);
    }

    private static LayerDefinition getTexturedModelData(boolean thinArms) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild(PartNames.HAT, CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild(
                PartNames.BODY,
                CubeListBuilder.create().texOffs(16, 16)
                        .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.25F)),
                PartPose.ZERO
        );

        CubeDeformation shoulder = new CubeDeformation(1.45F);
        float armPivotY = thinArms ? 2.5F : 2.0F;
        root.addOrReplaceChild(
                PartNames.LEFT_ARM,
                CubeListBuilder.create().mirror().texOffs(40, 32)
                        .addBox(-1.0F, -2.5F, -2.0F, 4.0F, 12.0F, 4.0F, shoulder),
                PartPose.offset(5.0F, armPivotY, 0.0F)
        );
        root.addOrReplaceChild(
                PartNames.RIGHT_ARM,
                CubeListBuilder.create().texOffs(40, 16)
                        .addBox(-3.0F, -2.5F, -2.0F, 4.0F, 12.0F, 4.0F, shoulder),
                PartPose.offset(-5.0F, armPivotY, 0.0F)
        );
        return LayerDefinition.create(mesh, 64, 48);
    }

    public static CrystaliteChestplateModel createRegularModel(EntityModelSet entityModelSet) {
        return new CrystaliteChestplateModel(
                entityModelSet == null
                        ? getRegularTexturedModelData().bakeRoot()
                        : entityModelSet
                                .bakeLayer(EndEntitiesRenders.CRYSTALITE_CHESTPLATE),
                false
        );
    }

    public static CrystaliteChestplateModel createThinModel(EntityModelSet entityModelSet) {
        return new CrystaliteChestplateModel(
                entityModelSet == null
                        ? getThinTexturedModelData().bakeRoot()
                        : entityModelSet
                                .bakeLayer(EndEntitiesRenders.CRYSTALITE_CHESTPLATE_THIN),
                true
        );
    }

    protected CrystaliteChestplateModel(ModelPart modelPart, boolean thinArms) {
        super(modelPart, RenderType::entityTranslucent);
        this.thinArms = thinArms;
    }

    @Override
    public void translateToHand(HumanoidArm arm, PoseStack matrices) {
        ModelPart modelPart = this.getArm(arm);
        if (this.thinArms) {
            float f = 0.5F * (float) (arm == HumanoidArm.RIGHT ? 1 : -1);
            modelPart.x += f;
            modelPart.translateAndRotate(matrices);
            modelPart.x -= f;
        } else {
            modelPart.translateAndRotate(matrices);
        }
    }
}
