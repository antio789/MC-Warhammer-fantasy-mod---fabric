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
import net.minecraft.util.Mth;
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
    private boolean isBaby;

    public PegasusModel(ModelPart root) {
        super(root);
        this.wingRbone = root.hasChild("rwing") ? root.getChild("rwing") : null;
        this.wingLbone = root.hasChild("lwing") ? root.getChild("lwing") : null;
        this.wingLlarge = this.wingLbone != null && this.wingLbone.hasChild("llarge") ? this.wingLbone.getChild("llarge") : null;
        this.wingLend = this.wingLbone != null && this.wingLbone.hasChild("leftend") ? this.wingLbone.getChild("leftend") : null;
        this.wingRlarge = this.wingRbone != null && this.wingRbone.hasChild("rlarge") ? this.wingRbone.getChild("rlarge") : null;
        this.wingRend = this.wingRbone != null && this.wingRbone.hasChild("rightend") ? this.wingRbone.getChild("rightend") : null;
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
     * Baby layer: the vanilla 26.2 baby-horse mesh (BabyHorseModel.createBabyMesh) plus
     * foal-sized wings (same rwing/lwing + large/end structure as the adult, scaled down
     * and sat on the foal's back). Declared 128x128: the body keeps its original 64x64
     * UVs in the top-left of the sheet (layer==texture size, so texel==texOffs and the
     * body renders identically to the old 64x64 layout), and the wings use the free
     * space at x>=64. Renders with the 128x128 pegasus_baby.png.
     */
    public static LayerDefinition createBabyLayer() {
        MeshDefinition mesh = net.minecraft.client.model.animal.equine.BabyHorseModel.createBabyMesh(CubeDeformation.NONE);
        PartDefinition root = mesh.getRoot();

        PartDefinition rightwing = root.addOrReplaceChild("rwing", CubeListBuilder.create().texOffs(64, 0).addBox(-10.0F, -0.5F, -0.5F, 10, 1, 1), PartPose.offset(-3.5F, 9.0F, -3.0F));
        PartDefinition leftwing = root.addOrReplaceChild("lwing", CubeListBuilder.create().texOffs(64, 0).addBox(0.0F, -0.5F, -0.5F, 10, 1, 1), PartPose.offset(3.5F, 9.0F, -3.0F));
        leftwing.addOrReplaceChild("llarge", CubeListBuilder.create().texOffs(64, 4).addBox(0.0F, -0.5F, 0.5F, 10, 1, 7), PartPose.ZERO);
        rightwing.addOrReplaceChild("rlarge", CubeListBuilder.create().texOffs(64, 4).addBox(0.0F, -0.5F, 0.5F, 10, 1, 7), PartPose.offset(-10.0F, 0.0F, 0.0F));
        leftwing.addOrReplaceChild("leftend", CubeListBuilder.create().texOffs(64, 14).addBox(0.0F, -0.5F, 0.5F, 8, 1, 7), PartPose.offset(10.0F, 0.0F, 0.0F));
        rightwing.addOrReplaceChild("rightend", CubeListBuilder.create().texOffs(64, 14).addBox(-8.0F, -0.5F, 0.5F, 8, 1, 7), PartPose.offset(-10.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    // BabyHorseModel animation overrides. PegasusModel extends HorseModel (adult), so the
    // foal would otherwise inherit the adult values. The isBaby flag is set from the render
    // state at the top of setupAnim(), before super.setupAnim() reads these.
    @Override
    protected float getTailXRotOffset() {
        return this.isBaby ? (float) (-Math.PI / 2) : super.getTailXRotOffset();
    }

    @Override
    protected float getLegStandingYOffset() {
        return this.isBaby ? 4.0F : super.getLegStandingYOffset();
    }

    @Override
    protected float getLegStandingZOffset() {
        return this.isBaby ? 0.0F : super.getLegStandingZOffset();
    }

    @Override
    protected void animateHeadPartsPlacement(float eating, float standing) {
        if (this.isBaby) {
            this.headParts.y = this.headParts.y + Mth.lerp(eating, Mth.lerp(standing, 0.0F, -2.0F), 2.0F);
            this.headParts.z = Mth.lerp(standing, this.headParts.z, -4.0F);
        } else {
            super.animateHeadPartsPlacement(eating, standing);
        }
    }

    @Override
    public void setupAnim(EquineRenderState state) {
        this.isBaby = state.isBaby;
        super.setupAnim(state);

        if (this.wingRbone == null) {
            return;
        }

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
