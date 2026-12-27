package warhammermod.Client.Render.Item.Model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Unit;

/**
 * Ported verbatim from the 1.21.3 Tabula model
 * (warhammermod.Client.Render.Item.Model.SkavenShieldModel, texture sheet 64x64).
 * Geometry is in model space (Y down); the scale(1,-1,-1) flip lives in the item
 * definition transformation, exactly like the vanilla shield in 26.2.
 */
@Environment(EnvType.CLIENT)
public class SkavenShieldModel extends Model<Unit> {

    public SkavenShieldModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("plate1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, 5F, -2F, 1, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate2", CubeListBuilder.create().texOffs(0, 2).addBox(-1.5F, 4F, -2F, 3, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate3", CubeListBuilder.create().texOffs(0, 4).addBox(-2.5F, 2F, -2F, 5, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate4", CubeListBuilder.create().texOffs(0, 7).addBox(-3.5F, 0F, -2F, 7, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate5", CubeListBuilder.create().texOffs(0, 10).addBox(-4.5F, -2F, -2F, 9, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate6", CubeListBuilder.create().texOffs(0, 13).addBox(-5.5F, -4F, -2F, 11, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate7", CubeListBuilder.create().texOffs(0, 16).addBox(-6.5F, -6F, -2F, 13, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate8", CubeListBuilder.create().texOffs(0, 19).addBox(-7.5F, -8F, -2F, 15, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate9", CubeListBuilder.create().texOffs(0, 22).addBox(-8.5F, -9F, -2F, 17, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(48, 0).addBox(-1F, -3F, -1F, 2, 6, 6), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
