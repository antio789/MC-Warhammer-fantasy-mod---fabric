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
import warhammermod.Client.Render.Item.Model.SlingModel;
import warhammermod.Items.firecomponent;
import warhammermod.utils.Registry.WHRegistry;
import warhammermod.utils.reference;

/**
 * 26.2 replacement for the 1.21.3 BuiltinItemRendererRegistry RenderSling.
 * Vanilla-style special model renderer (same approach as minecraft:shield):
 * renders the 3D sling model with textures/item/sling.png. While the sling is
 * being drawn (Fireorder.firecount > 0, set in SlingTemplate.onUseTick like the
 * old "pull" predicate did), it switches to the cord2+stone part and spins it
 * (roll += 0.25 * firecount/20 per frame, as SlingModel.render did in 1.21.3).
 */
@Environment(EnvType.CLIENT)
public class SlingSpecialRenderer implements SpecialModelRenderer<firecomponent> {
    public static final Identifier TEXTURE = reference.location("textures/item/sling.png");

    private final SlingModel model;

    public SlingSpecialRenderer(SlingModel model) {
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
            int firecount = fireorder.firecount();
            this.model.pulling = firecount > 0;
            if (this.model.pulling) {
                this.model.pullRoll += 0.25F * (firecount / 20F);
            } else {
                // not drawn anymore: stop and reset the accumulator so a stale
                // component value can never keep the stone spinning after release
                this.model.pullRoll = 0.0F;
            }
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
        public SlingSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
            return new SlingSpecialRenderer(new SlingModel(context.entityModelSet().bakeLayer(Clientside.Sling)));
        }
    }
}
