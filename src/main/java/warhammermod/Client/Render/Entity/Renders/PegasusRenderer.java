package warhammermod.Client.Render.Entity.Renders;

import net.minecraft.client.model.animal.equine.EquineSaddleModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import warhammermod.Client.Render.Entity.Renders.Layers.PegasusMarkingsLayer;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import warhammermod.Client.Clientside;
import warhammermod.Client.Render.Entity.Renders.Models.PegasusModel;
import warhammermod.Entities.Living.PegasusEntity;

/**
 * 26.2 port of the 1.21.3 PegasusRenderer: uses the custom winged PegasusModel
 * (registered as Clientside.Pegasus) instead of the vanilla horse model, keeps
 * the vanilla markings + body-armor + saddle layers, and adds the 1.21.3
 * mixblood texture switch (pegasus.png vs the per-variant pegasus_<color>.png).
 */
public class PegasusRenderer extends AbstractHorseRenderer<PegasusEntity, PegasusRenderer.PegasusRenderState, PegasusModel> {

    public static class PegasusRenderState extends HorseRenderState {
        public boolean mixblood;
        public boolean stationaryFlying;
        public boolean elytraFly;
        public double velocityY;
        public boolean hasPassengers;
        public float pitch;
    }

    private static final Identifier PEGASUS_TEXTURE = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/pegasus.png");
    private static final Identifier PEGASUS_BABY_TEXTURE = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/pegasus/pegasus_baby.png");
    private static final Identifier PEGASUS_WHITE = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/pegasus/pegasus_white.png");
    private static final Identifier PEGASUS_BLACK = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/pegasus/pegasus_black.png");
    private static final Identifier PEGASUS_BROWN = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/pegasus/pegasus_brown.png");
    private static final Identifier PEGASUS_CHESTNUT = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/pegasus/pegasus_chestnut.png");
    private static final Identifier PEGASUS_CREAMY = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/pegasus/pegasus_creamy.png");
    private static final Identifier PEGASUS_GRAY = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/pegasus/pegasus_gray.png");
    private static final Identifier PEGASUS_DARK_BROWN = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/pegasus/pegasus_darkbrown.png");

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
        state.mixblood = entity.ismixblood();
        // wing animation inputs for PegasusModel.setupAnim
        state.stationaryFlying = entity.isIsstationaryflying();
        state.elytraFly = entity.isIselytrafly();
        state.velocityY = entity.getDeltaMovement().y;
        state.hasPassengers = entity.isVehicle();
        state.pitch = entity.getXRot();
    }

    @Override
    public Identifier getTextureLocation(PegasusRenderState state) {
        // the baby model uses the 64x64 baby sheet (vanilla baby-horse UV layout)
        if (state.isBaby) {
            return PEGASUS_BABY_TEXTURE;
        }
        if (state.mixblood) {
            return switch (state.variant) {
                case BLACK -> PEGASUS_BLACK;
                case BROWN -> PEGASUS_BROWN;
                case CHESTNUT -> PEGASUS_CHESTNUT;
                case CREAMY -> PEGASUS_CREAMY;
                case GRAY -> PEGASUS_GRAY;
                case DARK_BROWN -> PEGASUS_DARK_BROWN;
                default -> PEGASUS_WHITE;
            };
        }
        return PEGASUS_TEXTURE;
    }
}
