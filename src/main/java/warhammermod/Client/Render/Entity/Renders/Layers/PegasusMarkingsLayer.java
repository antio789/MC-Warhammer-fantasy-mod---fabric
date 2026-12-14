package warhammermod.Client.Render.Entity.Renders.Layers;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.equine.Markings;
import warhammermod.Client.Render.Entity.Renders.Models.PegasusModel;
import warhammermod.Client.Render.Entity.Renders.PegasusRenderer;

/**
 * 26.2 port of the 1.21.3 PegasusMarkingsLayer. Vanilla's HorseMarkingLayer is
 * generic-invariant (RenderLayerParent<HorseRenderState, HorseModel>) so it can't
 * be used with the PegasusModel renderer; this copy uses the same vanilla horse
 * marking textures the 1.21.3 layer used.
 */
public class PegasusMarkingsLayer extends RenderLayer<PegasusRenderer.PegasusRenderState, PegasusModel> {

    private static final Identifier INVISIBLE_TEXTURE = Identifier.withDefaultNamespace("invisible");
    private static final Map<Markings, Identifier> LOCATION_BY_MARKINGS = new EnumMap<>(Markings.class);

    static {
        LOCATION_BY_MARKINGS.put(Markings.NONE, INVISIBLE_TEXTURE);
        LOCATION_BY_MARKINGS.put(Markings.WHITE, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_white.png"));
        LOCATION_BY_MARKINGS.put(Markings.WHITE_FIELD, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_whitefield.png"));
        LOCATION_BY_MARKINGS.put(Markings.WHITE_DOTS, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_whitedots.png"));
        LOCATION_BY_MARKINGS.put(Markings.BLACK_DOTS, Identifier.withDefaultNamespace("textures/entity/horse/horse_markings_blackdots.png"));
    }

    public PegasusMarkingsLayer(RenderLayerParent<PegasusRenderer.PegasusRenderState, PegasusModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
                       PegasusRenderer.PegasusRenderState state, float yRot, float xRot) {
        Identifier texture = LOCATION_BY_MARKINGS.get(state.markings);
        if (texture != INVISIBLE_TEXTURE && !state.isInvisible) {
            submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack,
                    RenderTypes.entityTranslucent(texture), lightCoords,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F), state.outlineColor, null);
        }
    }
}
