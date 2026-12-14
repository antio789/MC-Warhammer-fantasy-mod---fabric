package warhammermod.Client.Render.Item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import warhammermod.Client.Clientside;
import warhammermod.Client.Render.Item.Model.RatlingGunModel;
import warhammermod.Items.firecomponent;
import warhammermod.utils.Registry.WHRegistry;
import warhammermod.utils.reference;

/**
 * 26.2 replacement for the 1.21.3 BuiltinItemRendererRegistry RenderRatlingGun:
 * spins the cannonback barrel cluster by 50 * firecount (Fireorder component,
 * incremented per shot client-side in RatlingGun.fire, reset on release).
 * Registered in Clientside via SpecialModelRenderers.ID_MAPPER as warhammermod:ratling_gun.
 */
@Environment(EnvType.CLIENT)
public class RatlingGunSpecialRenderer implements SpecialModelRenderer<firecomponent> {
    public static final Identifier TEXTURE = reference.location("textures/item/ratling_gun.png");

    private final RatlingGunModel model;

    public RatlingGunSpecialRenderer(RatlingGunModel model) {
        this.model = model;
    }

    @Override
    public @Nullable firecomponent extractArgument(ItemStack stack) {
        return stack.getOrDefault(WHRegistry.Fireorder, firecomponent.DEFAULT);
    }

    @Override
    public void submit(@Nullable firecomponent fireorder, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        if (fireorder != null) {
            // stored on the model and applied in setupAnim - the 26.2 pipeline calls
            // Model.setupAnim (which resets poses) right before renderToBuffer
            this.model.cannonZRot = 50F * fireorder.firecount();
        }
        submitNodeCollector.order(0).submitModel(this.model, Unit.INSTANCE, poseStack, TEXTURE, lightCoords, overlayCoords, outlineColor, null);
        if (hasFoil) {
            submitNodeCollector.order(1).submitModel(this.model, Unit.INSTANCE, poseStack, RenderTypes.entityGlint(), lightCoords, overlayCoords, outlineColor, null);
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        this.model.root().getExtentsForGui(new PoseStack(), output);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked() implements SpecialModelRenderer.Unbaked<firecomponent> {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public RatlingGunSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
            return new RatlingGunSpecialRenderer(new RatlingGunModel(context.entityModelSet().bakeLayer(Clientside.RatlingGun)));
        }
    }
}
