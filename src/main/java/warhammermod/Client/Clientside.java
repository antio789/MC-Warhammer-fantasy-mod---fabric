package warhammermod.Client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import warhammermod.Client.Render.Entity.Renders.DwarfRenderer;
import warhammermod.Client.Render.Item.EmptyMagProperty;
import warhammermod.Client.Render.Item.Model.DarkElfShieldModel;
import warhammermod.Client.Render.Item.Model.DwarfShieldModel;
import warhammermod.Client.Render.Item.Model.EmpireShieldModel;
import warhammermod.Client.Render.Item.Model.HighElfShieldModel;
import warhammermod.Client.Render.Item.Model.RatlingGunModel;
import warhammermod.Client.Render.Item.Model.RepeaterModel;
import warhammermod.Client.Render.Item.Model.SkavenShieldModel;
import warhammermod.Client.Render.Item.Model.SlingModel;
import warhammermod.Client.Render.Item.PortalShieldSpecialRenderer;
import warhammermod.Client.Render.Item.RatlingGunSpecialRenderer;
import warhammermod.Client.Render.Item.RepeaterSpecialRenderer;
import warhammermod.Client.Render.Item.ShieldSpecialRenderer;
import warhammermod.Client.Render.Item.SlingSpecialRenderer;
import warhammermod.Client.Render.Entity.Renders.Models.DwarfModel;
import warhammermod.Client.Render.Entity.Renders.Models.PegasusModel;
import warhammermod.Client.Render.Entity.Renders.Models.SkavenModel;
import warhammermod.Client.Render.Entity.Renders.PegasusRenderer;
import warhammermod.Client.Render.Entity.Renders.SkavenRenderer;
import warhammermod.Client.Render.Entity.projectiles.Render.Model.GrapeshotModel;
import warhammermod.Client.Render.Entity.projectiles.Render.Model.GrenadeModel;
import warhammermod.Client.Render.Entity.projectiles.Render.Model.WarpBulletModel;
import warhammermod.Client.Render.Entity.projectiles.Render.Model.ProjectileModel;
import warhammermod.Client.Render.Entity.projectiles.Render.ProjectileCubeRenderer;
import warhammermod.Client.particles.warpparticle;
import warhammermod.utils.Registry.Entityinit;
import warhammermod.utils.Registry.WHRegistry;
import warhammermod.utils.reference;

@Environment(EnvType.CLIENT)
public class Clientside implements ClientModInitializer {

    public static KeyMapping pegasus_down;

    // model layers
    public static final ModelLayerLocation Skaven = new ModelLayerLocation(location("skaven"), "main");
    public static final ModelLayerLocation Pegasus = new ModelLayerLocation(location("pegasus"), "main");
    public static final ModelLayerLocation Pegasus_baby = new ModelLayerLocation(location("pegasus"), "baby");
    public static final ModelLayerLocation Dwarf = new ModelLayerLocation(location("dwarf"), "main");
    public static final ModelLayerLocation Bullet = new ModelLayerLocation(location("bullet"), "main");
    public static final ModelLayerLocation WarpBullet = new ModelLayerLocation(location("warpbullet"), "main");
    public static final ModelLayerLocation Grenade = new ModelLayerLocation(location("grenade"), "main");
    public static final ModelLayerLocation Grapeshot = new ModelLayerLocation(location("grapeshot"), "main");
    public static final ModelLayerLocation Repeater = new ModelLayerLocation(location("repeater"), "main");
    public static final ModelLayerLocation RatlingGun = new ModelLayerLocation(location("ratlinggun"), "main");
    public static final ModelLayerLocation DEShield = new ModelLayerLocation(location("deshield"), "main");
    public static final ModelLayerLocation HEShield = new ModelLayerLocation(location("heshield"), "main");
    public static final ModelLayerLocation EMShield = new ModelLayerLocation(location("emshield"), "main");
    public static final ModelLayerLocation SKShield = new ModelLayerLocation(location("skshield"), "main");
    public static final ModelLayerLocation DWShield = new ModelLayerLocation(location("dwshield"), "main");
    public static final ModelLayerLocation Sling = new ModelLayerLocation(location("sling"), "main");

    @Override
    public void onInitializeClient() {
        registerkeys();
        registerRenderer();
        registerModelLayer();

        ParticleProviderRegistry.getInstance().register(WHRegistry.WARP, warpparticle.InstantFactory::new);
    }

    public static Identifier location(String string) {
        return reference.location(string);
    }

    public void registerkeys() {
        pegasus_down = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key_" + reference.modid + "_pegasus_down",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyMapping.Category.MISC));
    }

    public void registerRenderer() {
        // entities
        EntityRendererRegistry.register(Entityinit.SKAVEN, SkavenRenderer::new);
        EntityRendererRegistry.register(Entityinit.Pegasus, PegasusRenderer::new);
        EntityRendererRegistry.register(Entityinit.DWARF, DwarfRenderer::new);

        // projectiles
        EntityRendererRegistry.register(Entityinit.STONEENTITY, ThrownItemRenderer::new);
        EntityRendererRegistry.register(Entityinit.Flame, ThrownItemRenderer::new);
        EntityRendererRegistry.register(Entityinit.Bullet, ProjectileCubeRenderer.BulletRenderer::new);
        EntityRendererRegistry.register(Entityinit.WarpBullet, ProjectileCubeRenderer.WarpBulletRenderer::new);
        EntityRendererRegistry.register(Entityinit.Shotentity, ProjectileCubeRenderer.ShotRenderer::new);
        EntityRendererRegistry.register(Entityinit.Grenade, ProjectileCubeRenderer.GrenadeRenderer::new);
    }

    public void registerModelLayer() {
        // special item renderer for the repeater handgun (replaces 1.21.3 BuiltinItemRendererRegistry)
        SpecialModelRenderers.ID_MAPPER.put(location("repeater"), RepeaterSpecialRenderer.Unbaked.MAP_CODEC);
        SpecialModelRenderers.ID_MAPPER.put(location("ratling_gun"), RatlingGunSpecialRenderer.Unbaked.MAP_CODEC);
        // vanilla-style special renderer for the 5 faction shields (replaces 1.21.3 BuiltinItemRendererRegistry RenderShield)
        SpecialModelRenderers.ID_MAPPER.put(location("shield"), ShieldSpecialRenderer.Unbaked.MAP_CODEC);
        // test shield with the vanilla end portal effect on the plate
        SpecialModelRenderers.ID_MAPPER.put(location("portal_shield"), PortalShieldSpecialRenderer.Unbaked.MAP_CODEC);
        // 3D sling (replaces 1.21.3 BuiltinItemRendererRegistry RenderSling)
        SpecialModelRenderers.ID_MAPPER.put(location("sling"), SlingSpecialRenderer.Unbaked.MAP_CODEC);
        ModelLayerRegistry.registerModelLayer(Sling, SlingModel::createLayer);
        ModelLayerRegistry.registerModelLayer(DEShield, DarkElfShieldModel::createLayer);
        ModelLayerRegistry.registerModelLayer(HEShield, HighElfShieldModel::createLayer);
        ModelLayerRegistry.registerModelLayer(EMShield, EmpireShieldModel::createLayer);
        ModelLayerRegistry.registerModelLayer(SKShield, SkavenShieldModel::createLayer);
        ModelLayerRegistry.registerModelLayer(DWShield, DwarfShieldModel::createLayer);
        ModelLayerRegistry.registerModelLayer(RatlingGun, RatlingGunModel::createLayer);
        // custom gun condition (replaces 1.21.3 "reloading" model predicate)
        ConditionalItemModelProperties.ID_MAPPER.put(location("empty_mag"), EmptyMagProperty.MAP_CODEC);
        ModelLayerRegistry.registerModelLayer(Repeater, RepeaterModel::createLayer);
        ModelLayerRegistry.registerModelLayer(Skaven, SkavenModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(Pegasus, PegasusModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(Pegasus_baby, PegasusModel::createBabyLayer);
        ModelLayerRegistry.registerModelLayer(Dwarf, DwarfModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(Bullet, ProjectileModel::createLayer);
        ModelLayerRegistry.registerModelLayer(WarpBullet, WarpBulletModel::createLayer);
        ModelLayerRegistry.registerModelLayer(Grenade, GrenadeModel::createLayer);
        ModelLayerRegistry.registerModelLayer(Grapeshot, GrapeshotModel::createLayer);
    }
}
