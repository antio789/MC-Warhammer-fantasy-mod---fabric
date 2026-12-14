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
 * (warhammermod.Client.Render.Item.Model.DwarfshieldModel, texture sheet 64x64).
 * Geometry is in model space (Y down); the scale(1,-1,-1) flip lives in the item
 * definition transformation, exactly like the vanilla shield in 26.2.
 */
@Environment(EnvType.CLIENT)
public class DwarfShieldModel extends Model<Unit> {

    public DwarfShieldModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("plate1", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -11F, -2.0F, 6, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate2", CubeListBuilder.create().texOffs(0, 2).addBox(-5F, -10F, -2.0F, 10, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate3", CubeListBuilder.create().texOffs(0, 4).addBox(-6F, -9F, -2.0F, 12, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate4", CubeListBuilder.create().texOffs(0, 6).addBox(-7F, -8F, -2.0F, 14, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate5", CubeListBuilder.create().texOffs(0, 9).addBox(-8F, -6F, -2.0F, 16, 6, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate6", CubeListBuilder.create().texOffs(0, 16).addBox(-7F, 0F, -2.0F, 14, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate7", CubeListBuilder.create().texOffs(0, 19).addBox(-6F, 2F, -2.0F, 12, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate8", CubeListBuilder.create().texOffs(0, 21).addBox(-5F, 3F, -2.0F, 10, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("plate9", CubeListBuilder.create().texOffs(0, 23).addBox(-3F, 4F, -2.0F, 6, 1, 1), PartPose.ZERO);
        root.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(48, 0).addBox(-1F, -4F, -1F, 2, 6, 6), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
