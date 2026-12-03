package warhammermod.Client.Render.Entity.Renders.Layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import warhammermod.Client.Render.Entity.Renders.DwarfRenderer;
import warhammermod.Client.Render.Entity.Renders.Models.DwarfModel;

/**
 * Vanilla 26.2 VindicatorRenderer pattern, verbatim: the anonymous ItemInHandLayer
 * renders held items only while the entity is aggressive - nothing in normal
 * (crossed-arms) mode, and when aggressive BOTH hands render via super.submit
 * (vanilla hand positions). The dwarf's profession axe/shield are therefore only
 * visible while fighting, like a vindicator.
 */
public class DwarfItemInHandLayer extends ItemInHandLayer<DwarfRenderer.DwarfRenderState, DwarfModel<DwarfRenderer.DwarfRenderState>> {

    public DwarfItemInHandLayer(RenderLayerParent<DwarfRenderer.DwarfRenderState, DwarfModel<DwarfRenderer.DwarfRenderState>> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                       DwarfRenderer.DwarfRenderState state, float yRot, float xRot) {
        if (state.isAggressive) {
            super.submit(poseStack, submitNodeCollector, lightCoords, state, yRot, xRot);
        }
    }
}
