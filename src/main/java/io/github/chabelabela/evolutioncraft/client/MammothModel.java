package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** The boxes that a mammoth is made of. tools/art.py paints them, and has the same numbers. */
final class MammothModel extends QuadrupedModel<MammothRenderer.State> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(EvolutionCraft.id("mammoth"), "main");
    private final ModelPart trunk;
    private final ModelPart trunkMiddle;
    private final ModelPart trunkTip;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart tail;

    MammothModel(ModelPart root) {
        super(root);
        this.trunk = this.head.getChild("trunk");
        this.trunkMiddle = this.trunk.getChild("middle");
        this.trunkTip = this.trunkMiddle.getChild("tip");
        this.rightEar = this.head.getChild("right_ear");
        this.leftEar = this.head.getChild("left_ear");
        this.tail = this.body.getChild("tail");
    }

    static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-14, -14, -21, 28, 28, 42)
                .texOffs(140, 0).addBox(-11, -20, -19, 22, 6, 14)
                .texOffs(0, 70).addBox(-14, 14, -21, 28, 9, 42), PartPose.offset(0, -8, 1));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(224, 109).addBox(-1.5F, 0, -1.5F, 3, 16, 3), PartPose.offset(0, -8, 21));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(140, 20).addBox(-10, -12, -16, 20, 20, 16)
                .texOffs(140, 56).addBox(-7, -17, -14, 14, 5, 12), PartPose.offset(0, -15, -18));
        PartDefinition trunk = head.addOrReplaceChild("trunk", CubeListBuilder.create().texOffs(180, 73).addBox(-4, 0, -4, 8, 12, 8), PartPose.offset(0, 2, -15));
        trunk.addOrReplaceChild("middle", CubeListBuilder.create().texOffs(212, 73).addBox(-3, 0, -3, 6, 12, 6), PartPose.offset(0, 11, 0))
                .addOrReplaceChild("tip", CubeListBuilder.create().texOffs(236, 73).addBox(-2.5F, 0, -2.5F, 5, 7, 5), PartPose.offset(0, 11, 0));
        for (int side : new int[] {-1, 1}) { // the animal's right is on the left when you look at it
            String name = side < 0 ? "right" : "left";
            boolean mirrored = side > 0;
            head.addOrReplaceChild(name + "_tusk", CubeListBuilder.create().mirror(mirrored).texOffs(140, 103).addBox(-2, -2, -12, 4, 4, 12),
                            PartPose.offsetAndRotation(side * 7, 6, -12, 0.75F, side * -0.2F, 0))
                    .addOrReplaceChild("middle", CubeListBuilder.create().mirror(mirrored).texOffs(172, 103).addBox(-1.5F, -1.5F, -12, 3, 3, 12),
                            PartPose.offsetAndRotation(0, 0, -11, -0.75F, side * -0.1F, 0))
                    .addOrReplaceChild("tip", CubeListBuilder.create().mirror(mirrored).texOffs(202, 103).addBox(-1, -1, -9, 2, 2, 9),
                            PartPose.offsetAndRotation(0, 0, -11, -0.7F, side * 0.45F, 0));
            head.addOrReplaceChild(name + "_ear", CubeListBuilder.create().mirror(mirrored).texOffs(224, 90).addBox(side < 0 ? -8 : 0, 0, -1, 8, 10, 2),
                    PartPose.offsetAndRotation(side * 9.5F, -7, -4, 0, side * -0.5F, side * 0.35F));
            CubeListBuilder leg = CubeListBuilder.create().mirror(mirrored).texOffs(140, 73).addBox(-5, 0, -5, 10, 20, 10);
            root.addOrReplaceChild(name + "_hind_leg", leg, PartPose.offset(side * 8, 4, 16));
            root.addOrReplaceChild(name + "_front_leg", leg, PartPose.offset(side * 8, 4, -13));
        }
        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public void setupAnim(MammothRenderer.State state) {
        super.setupAnim(state);
        for (ModelPart leg : new ModelPart[] {this.rightHindLeg, this.leftHindLeg, this.rightFrontLeg, this.leftFrontLeg}) {
            leg.xRot *= 0.5F; // it's too heavy for big steps
        }
        float slowly = state.ageInTicks * 0.05F;
        this.trunk.zRot = Mth.sin(slowly) * 0.08F;
        this.trunk.xRot = 0.1F + Mth.sin(slowly * 0.7F) * 0.06F - state.raised * 1.5F + state.lowered * 0.5F;
        this.trunkMiddle.xRot = 0.12F - state.raised * 0.9F + state.lowered * 0.5F;
        this.trunkTip.xRot = 0.25F - state.raised * 0.7F + state.lowered * 0.7F;
        this.head.xRot = this.head.xRot * 0.5F - state.raised * 0.3F + state.lowered * 0.45F;
        float flap = Mth.sin(slowly * 2) * 0.1F + state.raised * 0.5F;
        this.rightEar.yRot += flap;
        this.leftEar.yRot -= flap;
        this.tail.xRot = 0.15F + Mth.sin(slowly * 1.3F) * 0.1F;
    }
}
