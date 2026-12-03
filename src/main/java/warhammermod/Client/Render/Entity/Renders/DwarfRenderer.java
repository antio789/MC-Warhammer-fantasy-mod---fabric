package warhammermod.Client.Render.Entity.Renders;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import warhammermod.Client.Clientside;
import warhammermod.Client.Render.Entity.Renders.Layers.DwarfLevelLayer;
import warhammermod.Client.Render.Entity.Renders.Models.DwarfModel;
import warhammermod.Entities.Living.DwarfEntity;

/**
 * Structured like vanilla 26.2 IllagerRenderer/VindicatorRenderer: extends MobRenderer
 * directly (so no always-on ItemInHandLayer is auto-added), adds a CustomHeadLayer and
 * a vindicator-style ItemInHandLayer that renders held items only while aggressive.
 */
public class DwarfRenderer extends MobRenderer<DwarfEntity, DwarfRenderer.DwarfRenderState, DwarfModel<DwarfRenderer.DwarfRenderState>> {

    public static class DwarfRenderState extends HumanoidRenderState {
        public int profession = 1;
        public int professionLevel = 1;
        public boolean isAggressive;
        public AbstractIllager.IllagerArmPose armPose = AbstractIllager.IllagerArmPose.CROSSED;
        public boolean isMiner;
    }

    private static final Identifier MINER = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/dwarf/miner.png");
    private static final Identifier WARRIOR = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/dwarf/warrior.png");
    private static final Identifier BUILDER = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/dwarf/builder.png");
    private static final Identifier ENGINEER = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/dwarf/engineer.png");
    private static final Identifier FARMER = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/dwarf/farmer.png");
    private static final Identifier SLAYER = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/dwarf/slayer.png");
    private static final Identifier LORD = Identifier.fromNamespaceAndPath("warhammermod", "textures/entity/dwarf/lord.png");

    public DwarfRenderer(EntityRendererProvider.Context context) {
        super(context, new DwarfModel<>(context.bakeLayer(Clientside.Dwarf)), 0.5F);
        // IllagerRenderer pattern
        this.addLayer(new CustomHeadLayer(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        // VindicatorRenderer pattern: held items only while aggressive, both hands then
        this.addLayer(
                new ItemInHandLayer<>(this) {
                    public void submit(
                            final PoseStack poseStack,
                            final SubmitNodeCollector submitNodeCollector,
                            final int lightCoords,
                            final DwarfRenderState state,
                            final float yRot,
                            final float xRot
                    ) {
                        if (state.isAggressive) {
                            super.submit(poseStack, submitNodeCollector, lightCoords, state, yRot, xRot);
                        }
                    }
                }
        );
        this.addLayer(new DwarfLevelLayer(this));
    }

    @Override
    public DwarfRenderState createRenderState() {
        return new DwarfRenderState();
    }

    @Override
    public void extractRenderState(DwarfEntity entity, DwarfRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTick);
        state.profession = entity.getProfessionID();
        state.professionLevel = entity.getProfessionLevel();
        // piglin/zombified-piglin pattern: aggression is the synced Mob flag,
        // illager pattern: arm pose comes from the entity like IllagerRenderer
        state.isAggressive = entity.isAggressive();
        state.armPose = entity.getArmPose();
        state.isMiner = entity.getProfession().equals(
                warhammermod.Entities.Living.AImanager.Data.DwarfProfessionRecord.Miner);
    }

    @Override
    public Identifier getTextureLocation(DwarfRenderState state) {
        return switch (state.profession) {
            case 1 -> BUILDER;
            case 2 -> ENGINEER;
            case 3 -> FARMER;
            case 4 -> SLAYER;
            case 5 -> LORD;
            case 6 -> WARRIOR;
            default -> MINER;
        };
    }

    @Override
    protected int getBlockLightLevel(DwarfEntity entity, net.minecraft.core.BlockPos pos) {
        // Miners glow faintly, like the reference renderer
        if (entity.isOnFire() || (entity.getProfession().equals(
                warhammermod.Entities.Living.AImanager.Data.DwarfProfessionRecord.Miner)
                && entity.level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos) < 14)) {
            return 15;
        }
        return super.getBlockLightLevel(entity, pos);
    }
}
