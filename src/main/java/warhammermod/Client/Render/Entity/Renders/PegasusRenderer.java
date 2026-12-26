package warhammermod.Client.Render.Entity.Renders;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.model.animal.equine.EquineSaddleModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import warhammermod.Client.Render.Entity.Renders.Layers.PegasusMarkingsLayer;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.equine.Variant;
import warhammermod.Client.Clientside;
import warhammermod.Client.Render.Entity.Renders.Models.PegasusModel;
import warhammermod.Entities.Living.PegasusEntity;

/**
 * 26.2 port of the 1.21.3 PegasusRenderer: uses the custom winged PegasusModel
 * (registered as Clientside.Pegasus) instead of the vanilla horse model, keeps
 * the vanilla markings + body-armor + saddle layers, and picks the coat texture
 * from the entity variant (adult/baby), mirroring the vanilla HorseRenderer.
 */
public class PegasusRenderer extends AbstractHorseRenderer<PegasusEntity, PegasusRenderer.PegasusRenderState, PegasusModel> {

    public static class PegasusRenderState extends HorseRenderState {
        public boolean stationaryFlying;
        public boolean elytraFly;
        public double velocityY;
        public boolean hasPassengers;
        public float pitch;
    }

    private static Identifier tex(String file) {
        return Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/pegasus/" + file);
    }

    private static final Map<Variant, Identifier> ADULT_TEXTURE = new EnumMap<>(Variant.class);
    private static final Map<Variant, Identifier> BABY_TEXTURE = new EnumMap<>(Variant.class);

    static {
        ADULT_TEXTURE.put(Variant.WHITE, Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/pegasus.png"));
        ADULT_TEXTURE.put(Variant.CREAMY, tex("pegasus_creamy.png"));
        ADULT_TEXTURE.put(Variant.CHESTNUT, tex("pegasus_chestnut.png"));
        ADULT_TEXTURE.put(Variant.BROWN, tex("pegasus_brown.png"));
        ADULT_TEXTURE.put(Variant.BLACK, tex("pegasus_black.png"));
        ADULT_TEXTURE.put(Variant.GRAY, tex("pegasus_gray.png"));
        ADULT_TEXTURE.put(Variant.DARK_BROWN, tex("pegasus_darkbrown.png"));
        BABY_TEXTURE.put(Variant.WHITE, tex("pegasus_baby.png"));
        BABY_TEXTURE.put(Variant.CREAMY, tex("pegasus_baby_creamy.png"));
        BABY_TEXTURE.put(Variant.CHESTNUT, tex("pegasus_baby_chestnut.png"));
        BABY_TEXTURE.put(Variant.BROWN, tex("pegasus_baby_brown.png"));
        BABY_TEXTURE.put(Variant.BLACK, tex("pegasus_baby_black.png"));
        BABY_TEXTURE.put(Variant.GRAY, tex("pegasus_baby_gray.png"));
        BABY_TEXTURE.put(Variant.DARK_BROWN, tex("pegasus_baby_darkbrown.png"));
    }

    public PegasusRenderer(EntityRendererProvider.Context context) {
        // 26.2 AgeableMobRenderer swaps to babyModel when state.isBaby: pass the real
        // baby-horse-shaped PegasusModel (Pegasus_baby layer, texOffs remapped to the
        // pegasus texture layout)
        super(context, new PegasusModel(context.bakeLayer(Clientside.Pegasus)), new PegasusModel(context.bakeLayer(Clientside.Pegasus_baby)));
        // markings overlay (state.markings is set in extractRenderState)
        this.addLayer(new PegasusMarkingsLayer(this));
        // horse body armor (state.bodyArmorItem, filled by AbstractHorseRenderer.extractRenderState).
        // Use the dedicated HORSE_ARMOR model like vanilla 26.2 HorseRenderer and the 1.21.3
        // PegasusArmorFeatureRenderer - the armor textures are laid out for that model, not for
        // the pegasus body model
        this.addLayer(new SimpleEquipmentLayer<>(this, context.getEquipmentRenderer(),
                EquipmentClientInfo.LayerType.HORSE_BODY, state -> state.bodyArmorItem,
                new net.minecraft.client.model.animal.equine.HorseModel(context.bakeLayer(ModelLayers.HORSE_ARMOR)), null, 2));
        // saddle (state.saddle)
        this.addLayer(new SimpleEquipmentLayer<>(this, context.getEquipmentRenderer(),
                // no saddle on babies (vanilla blocks equipping it on babies via
                // canUseSlot, but a dispenser/item-command saddle would still render)
                EquipmentClientInfo.LayerType.HORSE_SADDLE, state -> state.isBaby ? net.minecraft.world.item.ItemStack.EMPTY : state.saddle,
                new EquineSaddleModel(context.bakeLayer(ModelLayers.HORSE_SADDLE)), null, 2));
    }

    @Override
    public PegasusRenderState createRenderState() {
        return new PegasusRenderState();
    }

    @Override
    public void extractRenderState(PegasusEntity entity, PegasusRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.variant = entity.getVariant();
        state.markings = entity.getMarkings();
        // wing animation inputs for PegasusModel.setupAnim
        state.stationaryFlying = entity.isIsstationaryflying();
        state.elytraFly = entity.isIselytrafly();
        state.velocityY = entity.getDeltaMovement().y;
        state.hasPassengers = entity.isVehicle();
        state.pitch = entity.getXRot();
    }

    @Override
    public Identifier getTextureLocation(PegasusRenderState state) {
        return state.isBaby ? BABY_TEXTURE.get(state.variant) : ADULT_TEXTURE.get(state.variant);
    }
}
