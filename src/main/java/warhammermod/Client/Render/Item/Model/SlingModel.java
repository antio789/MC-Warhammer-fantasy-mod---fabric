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
 * (warhammermod.Client.Render.Item.Model.SlingModel, texture sheet 64x64).
 * cord1 = idle sling, cord2 (with the stone) = drawn/pulling; 1.21.3 spun
 * cord2's roll by 0.25 * firecount/20 per frame while pulling. In 26.2 the
 * pipeline calls setupAnim (which resets poses) right before rendering, so the
 * visibility switch and roll are stored on the model and applied in setupAnim.
 */
@Environment(EnvType.CLIENT)
public class SlingModel extends Model<Unit> {
    public final ModelPart cord1;
    public final ModelPart cord2;
    /** set by SlingSpecialRenderer from the Fireorder component each frame */
    public boolean pulling;
    public float pullRoll;

    public SlingModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);
        this.cord1 = root.getChild("cord1");
        this.cord2 = root.getChild("cord2");
    }

    @Override
    public void setupAnim(Unit state) {
        super.setupAnim(state);
        this.cord1.visible = !this.pulling;
        this.cord2.visible = this.pulling;
        this.cord2.zRot = this.pullRoll;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition cord1 = root.addOrReplaceChild("cord1",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(0.0F, 0.0F, 0.0F, 2, 1, 1)
                        .addBox(-1F, 1F, 0.0F, 2, 1, 1)
                        .addBox(0.0F, 2F, 0.0F, 1, 2, 1)
                        .addBox(-2F, 2F, 0.0F, 1, 1, 1)
                        .addBox(-1F, 4F, 0.0F, 1, 8, 1)
                        .addBox(-3F, 3F, 0.0F, 1, 7, 1)
                        .addBox(-4F, 10F, 0.0F, 1, 2, 1),
                PartPose.ZERO);
        cord1.addOrReplaceChild("back1", CubeListBuilder.create().texOffs(15, 0)
                .addBox(-4F, 12F, 0.0F, 4, 1, 1)
                .addBox(-3F, 13F, 0.0F, 2, 1, 1), PartPose.ZERO);

        PartDefinition cord2 = root.addOrReplaceChild("cord2",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(0, 0, 0, 1, 11, 1)
                        .addBox(-1, 4, 0, 1, 6, 1)
                        .addBox(1, 11, 0, 1, 2, 1)
                        .addBox(-2, 10, 0, 1, 3, 1),
                PartPose.ZERO);
        cord2.addOrReplaceChild("back2", CubeListBuilder.create().texOffs(15, 0)
                .addBox(1, 13, 0, 1, 1, 1)
                .addBox(-2, 13, 0, 1, 1, 1)
                .addBox(-1, 14, 0, 2, 1, 1), PartPose.ZERO);
        cord2.addOrReplaceChild("stone", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1, 12, 0, 2, 2, 1), PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }
}
