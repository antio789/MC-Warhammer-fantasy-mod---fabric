package warhammermod.Client.Render.Item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import warhammermod.Client.Clientside;
import warhammermod.Client.Render.Item.Model.EmpireShieldModel;
import warhammermod.utils.reference;

/**
 * Test shield with the vanilla end portal effect on the plate.
 *
 * The portal look is not a texture: RenderTypes.endPortal() binds end_sky.png +
 * end_portal.png and the rendertype_end_portal shader layers 15 scrolling samples
 * animated by GameTime, using projective UVs from the vertex position (POSITION-only
 * vertex format). So the plate is submitted as a raw quad box via
 * AbstractEndPortalRenderer.submitSpecial, slightly larger than the model plate to
 * avoid z-fighting; the rim + handle keep the normal textured model.
 */
@Environment(EnvType.CLIENT)
public class PortalShieldSpecialRenderer implements SpecialModelRenderer<Unit> {
    public static final Identifier TEXTURE = reference.location("textures/item/shields/empire_shield.png");

    private final EmpireShieldModel model;

    public PortalShieldSpecialRenderer(EmpireShieldModel model) {
        this.model = model;
    }

    @Override
    public @Nullable Unit extractArgument(ItemStack stack) {
        return Unit.INSTANCE;
    }

    @Override
    public void submit(@Nullable Unit arg, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        // textured rim + handle (empire shield geometry, reused for the test)
        submitNodeCollector.order(0).submitModel(this.model, Unit.INSTANCE, poseStack, TEXTURE, lightCoords, overlayCoords, outlineColor, null);
        // end portal slab over the plate (model space plate bounds: x -6..6, y -11..9, z -2..-1)
        poseStack.pushPose();
        poseStack.translate(-6.2F, -11.2F, -2.2F);
        poseStack.scale(12.4F, 20.4F, 1.4F);
        AbstractEndPortalRenderer.submitSpecial(RenderTypes.endPortal(), poseStack, submitNodeCollector);
        poseStack.popPose();
        if (hasFoil) {
            submitNodeCollector.order(1).submitModel(this.model, Unit.INSTANCE, poseStack, RenderTypes.entityGlint(), lightCoords, overlayCoords, outlineColor, null);
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        this.model.root().getExtentsForGui(new PoseStack(), output);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked() implements SpecialModelRenderer.Unbaked<Unit> {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public PortalShieldSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
            return new PortalShieldSpecialRenderer(new EmpireShieldModel(context.entityModelSet().bakeLayer(Clientside.EMShield)));
        }
    }
}
