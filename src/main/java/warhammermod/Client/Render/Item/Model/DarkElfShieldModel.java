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
 * (warhammermod.Client.Render.Item.Model.DarkElfshieldmodel, texture sheet 64x64).
 * Geometry is in model space (Y down); the scale(1,-1,-1) flip lives in the item
 * definition transformation, exactly like the vanilla shield in 26.2.
 */
@Environment(EnvType.CLIENT)
public class DarkElfShieldModel extends Model<Unit> {

    public DarkElfShieldModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("plate", CubeListBuilder.create().texOffs(10, 0).addBox(-2F, -11.0F, -2.0F, 7, 19, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate2", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -8F, -2.0F, 4, 16, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate3", CubeListBuilder.create().texOffs(0, 20).addBox(-5F, 8F, -2.0F, 9, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate4", CubeListBuilder.create().texOffs(0, 22).addBox(-4F, 9F, -2.0F, 7, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate5", CubeListBuilder.create().texOffs(0, 24).addBox(-3F, 10F, -2.0F, 5, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate6", CubeListBuilder.create().texOffs(0, 27).addBox(-2F, 12F, -2.0F, 3, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate7", CubeListBuilder.create().texOffs(0, 29).addBox(-3F, -11F, -2.0F, 1, 1, 1).addBox(-6F, -9F, -2.0F, 1, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate8", CubeListBuilder.create().texOffs(0, 18).addBox(-3F, -11F, -2.0F, 1, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(48, 0).addBox(-1F, -3F, -1F, 2, 6, 6), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
