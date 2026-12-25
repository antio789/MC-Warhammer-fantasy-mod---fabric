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
     * Baby layer: the real 26.2 baby-horse mesh (BabyHorseModel.createBabyMesh geometry,
     * bigger head) but with every part's texOffs remapped to the ADULT horse layout that
     * pegasus.png follows - the baby mesh's own UVs point into the 64x64 baby sheet and
     * would sample wrong/transparent regions of our texture. Wings added on top.
     * Declared 128x128 like the adult layer and NOT 1.1-scaled, mirroring vanilla
     * ModelLayers.HORSE_BABY.
     */
    public static LayerDefinition createBabyLayer() {
        CubeDeformation g = CubeDeformation.NONE;
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 32).addBox(-4.0F, -3.5F, -7.0F, 8.0F, 7.0F, 14.0F, g),
                PartPose.offset(0.0F, 12.5F, 0.0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(42, 36).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 8.0F, g),
                PartPose.offsetAndRotation(0.0F, -1.0F, 7.0F, -0.7418F, 0.0F, 0.0F));
        root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(48, 21).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, g), PartPose.offset(2.4F, 16.0F, 5.4F));
        root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(48, 21).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, g), PartPose.offset(-2.4F, 16.0F, 5.4F));
        root.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(48, 21).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, g), PartPose.offset(2.4F, 16.0F, -5.4F));
        root.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(48, 21).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, g), PartPose.offset(-2.4F, 16.0F, -5.4F));
        PartDefinition headParts = root.addOrReplaceChild("head_parts",
                CubeListBuilder.create().texOffs(0, 35).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 8.0F, 4.0F, g),
                PartPose.offsetAndRotation(0.0F, 10.0F, -6.0F, 0.6109F, 0.0F, 0.0F));
        PartDefinition head = headParts.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 13).addBox(-3.0F, -3.9484F, -6.705F, 6.0F, 4.0F, 9.0F, g),
                PartPose.offset(0.0F, -6.0516F, -0.2951F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(19, 16).addBox(-1.0F, -2.5F, -0.8F, 2.0F, 3.0F, 1.0F, g), PartPose.offsetAndRotation(2.0F, -4.2484F, 1.9451F, 0.0F, 0.0F, 0.2618F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(19, 16).addBox(-1.0F, -2.5F, -0.5F, 2.0F, 3.0F, 1.0F, g), PartPose.offsetAndRotation(-2.0F, -4.2484F, 1.645F, 0.0F, 0.0F, -0.2618F));
        // wings (pegasus texture rows 65+, i.e. within the 128x128 layout)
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

        // scale the wings down on babies (the baby mesh is used for them)
        float wingScale = state.isBaby ? 0.6F : 1.0F;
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
