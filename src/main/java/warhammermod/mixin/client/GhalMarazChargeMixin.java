package warhammermod.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.effects.SpearAnimations;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import warhammermod.Client.GhalMarazAnimations;
import warhammermod.Items.melee.specials.Ghal_Maraz;

/**
 * First-person charge animation for Ghal Maraz. Ghal_Maraz reports ItemUseAnimation.SPEAR,
 * so while using an item the SPEAR case of ItemInHandRenderer.submitArmWithItem calls
 * SpearAnimations.firstPersonUse (the trident/spear charge). Here we redirect it:
 * Ghal Maraz -> our own half-circle-up charge curve, everything else -> vanilla.
 */
@Mixin(ItemInHandRenderer.class)
public class GhalMarazChargeMixin {

    @Redirect(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/model/effects/SpearAnimations;firstPersonUse(FLcom/mojang/blaze3d/vertex/PoseStack;FLnet/minecraft/world/entity/HumanoidArm;Lnet/minecraft/world/item/ItemStack;)V"
            )
    )
    private void warhammermod$ghalMarazCharge(float ticksSinceKineticHitFeedback, PoseStack poseStack, float timeHeld, HumanoidArm arm, ItemStack stackArg, AbstractClientPlayer player, float frameInterp, float xRot, InteractionHand hand, float swingAttack, ItemStack itemStack, float inverseArmHeight, PoseStack handPoseStack, SubmitNodeCollector submitNodeCollector, int lightCoords) {
        if (stackArg.getItem() instanceof Ghal_Maraz) {
            GhalMarazAnimations.firstPersonCharge(poseStack, timeHeld, arm);
        } else {
            SpearAnimations.firstPersonUse(ticksSinceKineticHitFeedback, poseStack, timeHeld, arm, stackArg);
        }
    }
}
