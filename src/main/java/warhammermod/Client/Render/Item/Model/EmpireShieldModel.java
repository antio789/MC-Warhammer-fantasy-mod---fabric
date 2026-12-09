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
 * (warhammermod.Client.Render.Item.Model.EmpireShieldmodel, texture sheet 64x64).
 * Geometry is in model space (Y down); the scale(1,-1,-1) flip lives in the item
 * definition transformation, exactly like the vanilla shield in 26.2.
 */
@Environment(EnvType.CLIENT)
public class EmpireShieldModel extends Model<Unit> {

    public EmpireShieldModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("plate2", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -11F, -2.0F, 12, 14, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate3", CubeListBuilder.create().texOffs(0, 20).addBox(-5F, 3F, -2.0F, 10, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate4", CubeListBuilder.create().texOffs(0, 22).addBox(-4F, 4F, -2.0F, 8, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate5", CubeListBuilder.create().texOffs(0, 24).addBox(-3F, 5F, -2.0F, 6, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate6", CubeListBuilder.create().texOffs(0, 26).addBox(-2F, 6F, -2.0F, 4, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate7", CubeListBuilder.create().texOffs(0, 28).addBox(-1F, 7F, -2.0F, 2, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate8", CubeListBuilder.create().texOffs(0, 30).addBox(-0.5F, 8F, -2.0F, 1, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(26, 0).addBox(-1.0F, -4.0F, -1.0F, 2, 6, 6), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
