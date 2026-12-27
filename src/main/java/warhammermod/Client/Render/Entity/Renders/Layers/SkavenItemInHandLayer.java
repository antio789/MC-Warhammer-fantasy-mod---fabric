package warhammermod.Client.Render.Entity.Renders.Layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import warhammermod.Client.Render.Entity.Renders.Models.SkavenModel;
import warhammermod.Client.Render.Entity.Renders.SkavenRenderer;

/**
 * Item-in-hand layer for skaven. The vanilla ItemInHandLayer hardcodes the held-item
 * offset for VANILLA humanoid arm proportions: after translateToHand (arm pivot) it
 * rotates XP(-90)/YP(180) and translates (+-1/16, 2/16, -10/16). The skaven's Tabula
 * arms are thin (1x10x1) with pivot (+-3.5, 4.5, -3.4) on a hunched body, so that fixed
 * offset misses the hand. The 1.21.3 layer compensated with translate(1/16, 0.1,
 * -0.625) and an extra scale(0.8) - we replicate exactly that here (copy of the vanilla
 * 26.2 submitArmWithItem with the skaven offsets instead).
 */
public class SkavenItemInHandLayer extends ItemInHandLayer<SkavenRenderer.SkavenRenderState, SkavenModel> {

    public SkavenItemInHandLayer(RenderLayerParent<SkavenRenderer.SkavenRenderState, SkavenModel> parent) {
        super(parent);
    }

    @Override
    protected void submitArmWithItem(SkavenRenderer.SkavenRenderState state, ItemStackRenderState itemState,
                                     ItemStack stack, HumanoidArm arm, PoseStack poseStack, SubmitNodeCollector collector, int packedLight) {
        if (itemState.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        this.getParentModel().translateToHand(state, arm, poseStack);
        poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90.0F));
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
        boolean isLeftHand = arm == HumanoidArm.LEFT;
        // 1.21.3 SkavenItemInHandLayer offsets (instead of vanilla's +-1/16, 2/16, -10/16)
        poseStack.translate((isLeftHand ? -1.0F : 1.0F) / 160.0F, 0.1F, - 0.625F);//- 0.625F
        float scale = 0.8F;
        poseStack.scale(scale, scale, scale);
        if (state.attackTime > 0.0F && state.attackArm == arm && state.swingAnimationType == SwingAnimationType.STAB) {
            net.minecraft.client.model.effects.SpearAnimations.thirdPersonAttackItem(state, poseStack);
        }
        float ticksUsingItem = state.ticksUsingItem(arm);
        if (ticksUsingItem != 0.0F) {
            (arm == HumanoidArm.RIGHT ? state.rightArmPose : state.leftArmPose).animateUseItem(state, poseStack, ticksUsingItem, arm, stack);
        }
        itemState.submit(poseStack, collector, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
