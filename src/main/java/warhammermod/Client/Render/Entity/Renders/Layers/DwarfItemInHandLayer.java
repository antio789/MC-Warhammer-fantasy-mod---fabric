package warhammermod.Client.Render.Entity.Renders.Layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import warhammermod.Client.Render.Entity.Renders.DwarfRenderer;
import warhammermod.Client.Render.Entity.Renders.Models.DwarfModel;

/**
 * 26.2 port of the 1.21.3 DwarfRenderer's custom HeldItemFeatureRenderer, which
 * only rendered held items while the dwarf was attacking - so the profession axe
 * is NOT visible in normal (crossed-arms) mode. The offhand is still rendered
 * normally so the villager "show what they sell" trade offer (held in the
 * offhand by HoldTradeOffersTaskDwarf) keeps working while trading.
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
        } else {
            // normal mode: only the offhand (trade offer / shield), never the mainhand axe
            this.submitArmWithItem(state, state.leftHandItemState, state.leftHandItemStack, HumanoidArm.LEFT,
                    poseStack, submitNodeCollector, lightCoords);
        }
    }
}
