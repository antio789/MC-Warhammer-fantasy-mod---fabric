package warhammermod.Client.Render.Entity.Renders.Models;

import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import warhammermod.Client.Render.Entity.Renders.PegasusRenderer;

/**
 * 26.2 port of the 1.21.3 Pegasusmodel: vanilla horse body mesh plus the two
 * wings (rwing/lwing with large/end segments), 128x128 texture sheet.
 * The wing flap animation from 1.21.3's animateModel is applied in setupAnim
 * (26.2 calls setupAnim -> resetPose right before rendering, so the accumulators
 * live on the model and the pose is set after super.setupAnim).
 */
public class PegasusModel extends HorseModel {

    public final ModelPart wingRbone;
    public final ModelPart wingLbone;
    public final ModelPart wingLlarge;
    public final ModelPart wingRlarge;
    public final ModelPart wingRend;
    public final ModelPart wingLend;

    private float wingAngle = 0.2F;
    private float wingDirection = 0.08F;
    private float wingAngleElytra = 0.1F;
    private float prevAgeInTicks;

    public PegasusModel(ModelPart root) {
        super(root);
        this.wingRbone = root.getChild("rwing");
        this.wingLbone = root.getChild("lwing");
        this.wingLlarge = this.wingLbone.getChild("llarge");
        this.wingLend = this.wingLbone.getChild("leftend");
        this.wingRlarge = this.wingRbone.getChild("rlarge");
        this.wingRend = this.wingRbone.getChild("rightend");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = AbstractEquineModel.createBodyMesh(CubeDeformation.NONE);
        PartDefinition root = mesh.getRoot();

        PartDefinition rightwing = root.addOrReplaceChild("rwing", CubeListBuilder.create().texOffs(0, 65).addBox(-21.0F, -1.0F, -1.0F, 21, 2, 2), PartPose.offset(-4.5F, 5.0F, -6.5F));
        PartDefinition leftwing = root.addOrReplaceChild("lwing", CubeListBuilder.create().texOffs(0, 65).addBox(0.0F, -1.0F, -1.0F, 21, 2, 2), PartPose.offset(4.5F, 5.0F, -6.5F));
        leftwing.addOrReplaceChild("llarge", CubeListBuilder.create().texOffs(0, 70).addBox(0.0F, -0.5F, 0.5F, 20, 1, 15), PartPose.ZERO);
        rightwing.addOrReplaceChild("rlarge", CubeListBuilder.create().texOffs(0, 70).addBox(0.0F, -0.5F, 0.5F, 20, 1, 15), PartPose.offset(-20.0F, 0.0F, 0.0F));
        leftwing.addOrReplaceChild("leftend", CubeListBuilder.create().texOffs(8, 87).addBox(0.0F, -0.5F, 0.5F, 20, 1, 15), PartPose.offset(20.0F, 0.0F, 0.0F));
        rightwing.addOrReplaceChild("rightend", CubeListBuilder.create().texOffs(8, 104).addBox(-15.0F, -0.5F, 0.5F, 15, 1, 15), PartPose.offset(-20.0F, 0.0F, 0.0F));

        // 26.2 scales the vanilla horse mesh (and saddle) by 1.1 at bake time
        // (LayerDefinitions: horseBodyLayer.apply(MeshTransformer.scaling(1.1F))).
        // Without it the pegasus body renders ~9% smaller and lower than a horse and
        // the (1.1-scaled) saddle floats above it.
        return LayerDefinition.create(mesh, 128, 128).apply(net.minecraft.client.model.geom.builders.MeshTransformer.scaling(1.1F));
    }

    /**
     * Baby layer: vanilla BabyHorseModel.createBabyMesh plus the wings (26.2 registers
     * ModelLayers.HORSE_BABY unscaled, so no 1.1 transform here either).
     */
    public static LayerDefinition createBabyLayer() {
        MeshDefinition mesh = net.minecraft.client.model.animal.equine.BabyHorseModel.createBabyMesh(CubeDeformation.NONE);
        PartDefinition root = mesh.getRoot();
        PartDefinition rightwing = root.addOrReplaceChild("rwing", CubeListBuilder.create().texOffs(0, 65).addBox(-21.0F, -1.0F, -1.0F, 21, 2, 2), PartPose.offset(-4.5F, 5.0F, -6.5F));
        PartDefinition leftwing = root.addOrReplaceChild("lwing", CubeListBuilder.create().texOffs(0, 65).addBox(0.0F, -1.0F, -1.0F, 21, 2, 2), PartPose.offset(4.5F, 5.0F, -6.5F));
        leftwing.addOrReplaceChild("llarge", CubeListBuilder.create().texOffs(0, 70).addBox(0.0F, -0.5F, 0.5F, 20, 1, 15), PartPose.ZERO);
        rightwing.addOrReplaceChild("rlarge", CubeListBuilder.create().texOffs(0, 70).addBox(0.0F, -0.5F, 0.5F, 20, 1, 15), PartPose.offset(-20.0F, 0.0F, 0.0F));
        leftwing.addOrReplaceChild("leftend", CubeListBuilder.create().texOffs(8, 87).addBox(0.0F, -0.5F, 0.5F, 20, 1, 15), PartPose.offset(20.0F, 0.0F, 0.0F));
        rightwing.addOrReplaceChild("rightend", CubeListBuilder.create().texOffs(8, 104).addBox(-15.0F, -0.5F, 0.5F, 15, 1, 15), PartPose.offset(-20.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(EquineRenderState state) {
        super.setupAnim(state);

        // scale the wings down on babies (children inherit the bone's scale)
        float wingScale = state.isBaby ? 0.5F : 1.0F;
        this.wingRbone.xScale = wingScale;
        this.wingRbone.yScale = wingScale;
        this.wingRbone.zScale = wingScale;
        this.wingLbone.xScale = wingScale;
        this.wingLbone.yScale = wingScale;
        this.wingLbone.zScale = wingScale;

        boolean stationaryFlying = false;
        boolean elytraFly = false;
        boolean fallingFast = false;
        float pitch = 0.0F;
        if (state instanceof PegasusRenderer.PegasusRenderState ps) {
            stationaryFlying = ps.stationaryFlying;
            elytraFly = ps.elytraFly;
            fallingFast = ps.velocityY < -0.745 && !ps.hasPassengers;
            pitch = ps.pitch;
        }
        float dt = Math.abs(state.ageInTicks - this.prevAgeInTicks);
        this.prevAgeInTicks = state.ageInTicks;

        if (stationaryFlying) {
            if (this.wingAngle > 0.6F) {
                this.wingDirection = -Math.abs(this.wingDirection);
            } else if (this.wingAngle < -0.6F) {
                this.wingDirection = Math.abs(this.wingDirection);
            }
            this.wingLbone.zRot = this.wingAngle;
            this.wingLend.zRot = this.wingAngle / 2.1F;
            this.wingRbone.zRot = -this.wingAngle;
            this.wingRend.zRot = -this.wingAngle / 2.1F;
            this.wingAngle += this.wingDirection * dt;
            this.wingRbone.xRot = 0.0F;
            this.wingRbone.yRot = 0.0F;
            this.wingLbone.xRot = 0.0F;
            this.wingLbone.yRot = 0.0F;
            this.wingLend.yRot = 0.0F;
            this.wingRend.yRot = 0.0F;
            this.wingRend.xRot = 0.0F;
            this.wingLend.xRot = 0.0F;
        } else if (elytraFly) {
            if (pitch > 0) {
                this.wingAngleElytra = 0.1F;
            } else if (Math.abs(this.wingAngleElytra) > 0.2F) {
                this.wingDirection *= -1.0F;
            }
            this.wingLbone.zRot = -this.wingAngleElytra;
            this.wingLend.zRot = this.wingAngleElytra;
            this.wingRbone.zRot = this.wingAngleElytra;
            this.wingRend.zRot = -this.wingAngleElytra;
            this.wingLbone.yRot = -0.15F;
            this.wingRbone.yRot = 0.15F;
            this.wingLend.yRot = 0.0F;
            this.wingRend.yRot = 0.0F;
            this.wingRend.xRot = 0.0F;
            this.wingLend.xRot = 0.0F;
            this.wingRbone.xRot = 0.0F;
            this.wingLbone.xRot = 0.0F;
            this.wingAngleElytra += this.wingDirection * 0.2F;
        } else if (fallingFast) {
            // diving without a rider: wings swept back
            this.wingLbone.zRot = -0.1F;
            this.wingLend.zRot = 0.1F;
            this.wingRbone.zRot = 0.1F;
            this.wingRend.zRot = -0.1F;
            this.wingLbone.yRot = -0.15F;
            this.wingRbone.yRot = 0.15F;
            this.wingLend.yRot = 0.0F;
            this.wingRend.yRot = 0.0F;
            this.wingRend.xRot = 0.0F;
            this.wingLend.xRot = 0.0F;
            this.wingRbone.xRot = 0.0F;
            this.wingLbone.xRot = 0.0F;
        } else {
            // on ground: wings folded
            this.wingRbone.xRot = 0.61F;
            this.wingRbone.yRot = 0.94F;
            this.wingRbone.zRot = -1.04F;
            this.wingLbone.xRot = 0.61F;
            this.wingLbone.yRot = -0.94F;
            this.wingLbone.zRot = 1.04F;
            this.wingLend.yRot = -0.82F;
            this.wingRend.yRot = 0.82F;
            this.wingRend.xRot = -0.06F;
            this.wingLend.xRot = -0.06F;
        }
    }
}
