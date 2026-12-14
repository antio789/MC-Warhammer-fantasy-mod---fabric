package warhammermod.Client.Render.Item.Model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Unit;

/**
 * Ported from the 1.21.3 Tabula model (warhammermod.Client.Render.Item.Model.RatlingGunModel).
 * Texture sheet is 64x64 (textures/item/ratling_gun.png).
 */
@Environment(EnvType.CLIENT)
public class RatlingGunModel extends Model<Unit> {
    public final ModelPart cannonback;
    /**
     * Barrel-cluster spin angle (radians), set by RatlingGunSpecialRenderer each frame from
     * the Fireorder component (50 * firecount in 1.21.3). Applied in setupAnim because the
     * 26.2 render pipeline calls setupAnim (which resets part poses) right before renderToBuffer.
     */
    public float cannonZRot;

    public RatlingGunModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);
        this.cannonback = root.getChild("cannonback");
    }

    @Override
    public void setupAnim(Unit state) {
        super.setupAnim(state);
        this.cannonback.zRot = this.cannonZRot;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        CubeDeformation barrelsize = new CubeDeformation(0.1F);
        CubeDeformation f03 = new CubeDeformation(0.3F);
        CubeDeformation f02 = new CubeDeformation(0.2F);

        PartDefinition cannonback = root.addOrReplaceChild("cannonback",
                CubeListBuilder.create().texOffs(45, 16).addBox(-2F, -2F, 0F, 4F, 4F, 1F, f03),
                PartPose.offset(0F, 10.8F, -15F));

        root.addOrReplaceChild("recipient", CubeListBuilder.create().texOffs(0, 26).addBox(-1.5F, -2.5F, -1.5F, 3F, 5F, 3F), PartPose.offset(0F, 12F, -9.5F));
        cannonback.addOrReplaceChild("cannon1", CubeListBuilder.create().texOffs(35, 0).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 13F, barrelsize), PartPose.offset(0F, -1.7F, -8F));
        cannonback.addOrReplaceChild("cannon2", CubeListBuilder.create().texOffs(35, 0).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 13F, barrelsize), PartPose.offsetAndRotation(1.4F, -0.9F, -8F, 0F, 0F, -0.5235988F));
        cannonback.addOrReplaceChild("cannon3", CubeListBuilder.create().texOffs(35, 0).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 13F, barrelsize), PartPose.offsetAndRotation(1.4F, 0.7F, -8F, 0F, 0F, 0.5235988F));
        cannonback.addOrReplaceChild("cannon4", CubeListBuilder.create().texOffs(35, 0).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 13F, barrelsize), PartPose.offset(0F, 1.5F, -8F));
        cannonback.addOrReplaceChild("cannon5", CubeListBuilder.create().texOffs(35, 0).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 13F, barrelsize), PartPose.offsetAndRotation(-1.4F, 0.7F, -8F, 0F, 0F, -0.5235988F));
        cannonback.addOrReplaceChild("cannon6", CubeListBuilder.create().texOffs(35, 0).addBox(-0.5F, -0.5F, -5F, 1F, 1F, 13F, barrelsize), PartPose.offsetAndRotation(-1.4F, -0.9F, -8F, 0F, 0F, 0.5235988F));
        cannonback.addOrReplaceChild("cannonfront", CubeListBuilder.create().texOffs(45, 16).addBox(-2F, -2F, 0F, 4F, 4F, 1F, f03), PartPose.offset(0F, -0.1F, -10F));

        root.addOrReplaceChild("core1", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -2.5F, -3F, 5F, 5F, 6F), PartPose.offset(0F, 10F, -5F));
        root.addOrReplaceChild("core2", CubeListBuilder.create().texOffs(0, 12).addBox(-2.5F, -2.5F, -2F, 4F, 5F, 1F), PartPose.offset(0.5F, 10F, -12F));
        root.addOrReplaceChild("core3", CubeListBuilder.create().texOffs(0, 19).addBox(-1.5F, -1.5F, -1F, 3F, 4F, 2F), PartPose.offset(0F, 10.2F, -12F));

        root.addOrReplaceChild("tube1", CubeListBuilder.create().texOffs(25, 35).addBox(0F, 0F, 0F, 1F, 1F, 1F), PartPose.offset(-0.5F, 8.5F, -10F));
        root.addOrReplaceChild("tube2", CubeListBuilder.create().texOffs(25, 37).addBox(0F, 0F, 0F, 1F, 1F, 4F), PartPose.offset(-0.5F, 7.5F, -13F));
        root.addOrReplaceChild("tube3", CubeListBuilder.create().texOffs(23, 45).addBox(0F, 0F, -2F, 1F, 1F, 6F, f02), PartPose.offset(-5.1F, 10.4F, -3F));
        root.addOrReplaceChild("tube4", CubeListBuilder.create().texOffs(25, 35).addBox(0F, 0F, 0F, 1F, 1F, 1F, f02), PartPose.offset(-3.7F, 10.4F, -5F));
        root.addOrReplaceChild("tube5", CubeListBuilder.create().texOffs(25, 35).addBox(0F, 0F, 0F, 1F, 1F, 1F, f02), PartPose.offset(-3.7F, 10.4F, 0F));
        root.addOrReplaceChild("handle1", CubeListBuilder.create().texOffs(0, 50).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F), PartPose.offset(1.5F, 7.5F, -13.5F));
        root.addOrReplaceChild("handle2", CubeListBuilder.create().texOffs(0, 50).addBox(-0.5F, -1F, -0.5F, 1F, 1F, 1F), PartPose.offset(-1.5F, 7.5F, -13.5F));
        root.addOrReplaceChild("handlebar", CubeListBuilder.create().texOffs(0, 50).addBox(-2F, 0F, 0F, 4F, 1F, 1F), PartPose.offset(0F, 5.5F, -14F));
        root.addOrReplaceChild("handleback", CubeListBuilder.create().texOffs(14, 12).addBox(0F, 0F, 0F, 2F, 2F, 4F), PartPose.offset(-1F, 13F, 3F));
        root.addOrReplaceChild("container", CubeListBuilder.create().texOffs(0, 35).addBox(-2.5F, -4F, -2.5F, 5F, 8F, 5F), PartPose.offset(0F, 14F, 0.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
