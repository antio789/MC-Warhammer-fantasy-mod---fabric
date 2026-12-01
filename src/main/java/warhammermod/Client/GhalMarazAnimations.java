package warhammermod.Client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import warhammermod.Items.melee.specials.Ghal_Maraz;

/**
 * Custom first-person charge animation for Ghal Maraz. Structure copied from the
 * TRIDENT case of ItemInHandRenderer.submitArmWithItem (the code that matters there):
 * a base pose, then "power" = timeHeld / chargeTicks drives a shake, a forward
 * push + stretch, and rotations. We route here via Ghal_Maraz's SPEAR use animation
 * (GhalMarazChargeMixin redirects SpearAnimations.firstPersonUse), and make the
 * power-driven part a half circle going UP: the hammer rotates around X from
 * horizontal (0 deg) to vertical (-ARC_DEGREES, pointing up) over the charge.
 * Frame at the call site: after the arm transform, +Z forward toward the crosshair,
 * +Y up, so XP(-90) maps forward -> up.
 */
@Environment(EnvType.CLIENT)
public final class GhalMarazAnimations {

    /** arc of the charge swing in degrees around X; 90 = horizontal -> vertical (pointing up) */
    public static float ARC_DEGREES = 90.0F;

    private GhalMarazAnimations() {
    }

    public static void firstPersonCharge(PoseStack poseStack, float timeHeld, HumanoidArm arm) {
        int invert = arm == HumanoidArm.RIGHT ? 1 : -1;
        // trident case: power = timeHeld / chargeTicks, clamped to 1; charge duration = CHARGE_READY_TICKS
        float power = Mth.clamp(timeHeld / Ghal_Maraz.CHARGE_READY_TICKS, 0.0F, 1.0F);

        // trident base pose
        poseStack.translate(invert * -0.5F, 0.2F, 0.1F);
        // the half circle going up, horizontal -> vertical, driven by the charge power
        // (reversed vs. the first version: -ARC at power=0 is horizontal here, 0 at power=1 is vertical)
        poseStack.mulPose(Axis.XP.rotationDegrees(-ARC_DEGREES * (1.0F - power)));
        poseStack.mulPose(Axis.YP.rotationDegrees(invert * 35.3F * power));
        poseStack.mulPose(Axis.ZP.rotationDegrees(invert * -9.785F * power));

        // trident's charge shake + forward push + stretch
        if (power > 0.1F) {
            float shakeOffset = Mth.sin((timeHeld - 0.1F) * 1.3F);
            float shake = shakeOffset * (power - 0.1F);
            poseStack.translate(shake * 0.0F, shake * 0.004F, shake * 0.0F);
        }
        poseStack.translate(0.0F, 0.0F, power * 0.2F);
        poseStack.scale(1.0F, 1.0F, 1.0F + power * 0.2F);
        poseStack.mulPose(Axis.YN.rotationDegrees(invert * 45.0F * power));
    }
}
