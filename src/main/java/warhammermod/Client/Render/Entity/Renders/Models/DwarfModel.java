package warhammermod.Client.Render.Entity.Renders.Models;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import warhammermod.Client.Render.Entity.Renders.DwarfRenderer;
import warhammermod.Entities.Living.DwarfEntity;

/**
 * Dwarf model, ported from the 1.21.3 reference DwarfModel (Yarn) to the
 * 26.2 render-state based model system. Structure/UVs kept identical.
 */
public class DwarfModel<S extends DwarfRenderer.DwarfRenderState> extends EntityModel<S> implements ArmedModel<S>, HeadedModel{
    private final ModelPart head;
    private final ModelPart hat;
    private final ModelPart arms;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart hatRim;


    public DwarfModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.hat = this.head.getChild("hat");
        this.hatRim = this.hat.getChild("hat_rim");
        this.arms = root.getChild("arms");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");

    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition partDefinition = meshDefinition.getRoot();
        CubeDeformation f05 = new CubeDeformation(0.5F);
        CubeDeformation f09 = new CubeDeformation(0.009F);

        PartDefinition head = partDefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -6.0F, -4.0F, 8, 10, 8), PartPose.ZERO);
        PartDefinition hat = head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(65, 0).addBox(-4.0F, -6.0F, -4.0F, 8.0F, 10.0F, 8.0F, f05), PartPose.ZERO);
        hat.addOrReplaceChild("hat_rim", CubeListBuilder.create().texOffs(65, 25).addBox(-8.0F, -8.0F, -3.0F, 16.0F, 16.0F, 1.0F), PartPose.offsetAndRotation(0, 0, 0, -(float) Math.PI / 2F, 0, 0));

        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, 2.0F, -6.0F, 2, 4, 2), PartPose.offset(0.0F, -2, 0));
        head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(36, 38).addBox(-4.0F, 6.0F, -5.0F, 8, 6, 1), PartPose.offset(0.0F, -2, 0));
        head.addOrReplaceChild("mustache1", CubeListBuilder.create().texOffs(36, 38)
                .addBox(-4.0F, 3.0F, -5.0F, 2, 3, 1)
                .addBox(2.0F, 3.0F, -5.0F, 2, 3, 1)
                .addBox(-2.0F, 3.0F, -5.0F, 1, 1, 1)
                .addBox(1.0F, 3.0F, -5.0F, 1, 1, 1), PartPose.offset(0, -2, 0));
        partDefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 19).addBox(-5.0F, 4.0F, -3.0F, 10, 10, 7), PartPose.ZERO);
        partDefinition.addOrReplaceChild("jacket", CubeListBuilder.create().texOffs(0, 38).addBox(-5.0F, 4.0F, -3.0F, 10, 16, 7, f05), PartPose.ZERO);
        partDefinition.addOrReplaceChild("arms", CubeListBuilder.create()
                        .texOffs(40, 16).addBox(-8.0F, 1.0F, 1.0F, 4, 8, 4, f09)
                        .texOffs(40, 16).addBox(4.0F, 1.0F, 1.0F, 4, 8, 4, f09)
                        .texOffs(36, 29).addBox(-4.0F, 5.0F, 1.0F, 8, 4, 4, f09),
                PartPose.offset(0, 4, 0));
        partDefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(34, 0).addBox(-3F, 2.0F, -2.0F, 5, 10, 5), PartPose.offset(-2.0F, 12.0F, 0.0F));
        partDefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(34, 0).addBox(-2F, 2.0F, -2.0F, 5, 10, 5).mirror(), PartPose.offset(2.0F, 12.0F, 0.0F));
        partDefinition.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(35, 46).addBox(-3F, -2F, 2F, 4, 10, 4).mirror(), PartPose.offset(-5.0F, 2.0F, 0.0F));
        partDefinition.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(35, 46).addBox(-1.0F, 2.0F, -2F, 4, 10, 4).mirror(), PartPose.offset(5.0F, 2.0F, 0.0F));
        return LayerDefinition.create(meshDefinition, 128, 128);
    }

    @Override
    public void setupAnim(final S state) {
        super.setupAnim(state);

        this.head.yRot = state.yRot * (float) (Math.PI / 180.0);
        this.head.xRot = state.xRot * (float) (Math.PI / 180.0);

        float animationSpeed = state.walkAnimationSpeed;
        float animationPos = state.walkAnimationPos;
        this.rightArm.xRot = Mth.cos(animationPos * 0.6662F + (float) Math.PI) * 2.0F * animationSpeed * 0.5F;
        this.rightArm.yRot = 0.0F;
        this.rightArm.zRot = 0.0F;
        this.leftArm.xRot = Mth.cos(animationPos * 0.6662F) * 2.0F * animationSpeed * 0.5F;
        this.leftArm.yRot = 0.0F;
        this.leftArm.zRot = 0.0F;
        this.rightLeg.xRot = Mth.cos(animationPos * 0.6662F) * 1.4F * animationSpeed * 0.5F;
        this.rightLeg.yRot = 0.0F;
        this.rightLeg.zRot = 0.0F;
        this.leftLeg.xRot = Mth.cos(animationPos * 0.6662F + (float) Math.PI) * 1.4F * animationSpeed * 0.5F;
        this.leftLeg.yRot = 0.0F;
        this.leftLeg.zRot = 0.0F;


        DwarfEntity.DwarfArmPose pose = state instanceof DwarfRenderer.DwarfRenderState dwarfState ? dwarfState.armPose : DwarfEntity.DwarfArmPose.CROSSED;
        boolean crossedArms = pose == DwarfEntity.DwarfArmPose.CROSSED;

        if (!crossedArms)
        {
            float f = Mth.sin(state.attackTime * (float) Math.PI);
            float f1 = Mth.sin((1.0F - (1.0F - state.attackTime) * (1.0F - state.attackTime)) * (float) Math.PI);
            this.rightArm.zRot = 0.0F;
            this.leftArm.zRot = 0.0F;
            this.rightArm.yRot = 0.15707964F;
            this.leftArm.yRot = -0.15707964F;

            if(pose == DwarfEntity.DwarfArmPose.SLAYER){
                this.rightArm.xRot = -1.8849558F + Mth.cos(state.ageInTicks * 0.09F) * 0.15F;
                this.leftArm.xRot = -1.8849558F + Mth.cos(state.ageInTicks * 0.09F) * 0.15F;
                this.rightArm.xRot += f * 2.2F - f1 * 0.4F;
                this.leftArm.xRot += f * 2.2F - f1 * 0.4F;
            }
            else {
                this.rightArm.xRot = -1.8849558F + Mth.cos(state.ageInTicks * 0.09F) * 0.15F;
                this.leftArm.xRot = -0.0F + Mth.cos(state.ageInTicks * 0.19F) * 0.5F;
                this.rightArm.xRot += f * 2.2F - f1 * 0.4F;
                this.leftArm.xRot += f * 1.2F - f1 * 0.4F;
            }


            this.rightArm.zRot += Mth.cos(state.ageInTicks * 0.09F) * 0.05F + 0.05F;
            this.leftArm.zRot -= Mth.cos(state.ageInTicks * 0.09F) * 0.05F + 0.05F;
            this.rightArm.xRot += Mth.sin(state.ageInTicks * 0.067F) * 0.05F;
            this.leftArm.xRot -= Mth.sin(state.ageInTicks * 0.067F) * 0.05F;
        }

        this.arms.visible = crossedArms;
        this.rightArm.visible = !crossedArms;
        this.leftArm.visible = !crossedArms;
        // villager-style crossed arms pose (1.21.3 DwarfModel)
        this.arms.xRot = -0.75F;
        this.arms.z = -0.5F;
        this.arms.x = 0.0F;
        this.arms.y = 4.5F;
    }

    private ModelPart getArm(final HumanoidArm arm) {
        return arm == HumanoidArm.LEFT ? this.leftArm : this.rightArm;
    }

    public ModelPart getHat() {
        return this.hat;
    }

    @Override
    public ModelPart getHead() {
        return this.head;
    }

    public void translateToHand(final DwarfRenderer.DwarfRenderState state, final HumanoidArm arm, final PoseStack poseStack) {
        this.root.translateAndRotate(poseStack);
        this.getArm(arm).translateAndRotate(poseStack);
    }
}
