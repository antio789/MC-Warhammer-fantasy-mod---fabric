package warhammermod.Client.Render.Item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import warhammermod.Client.Clientside;
import warhammermod.Client.Render.Item.Model.DarkElfShieldModel;
import warhammermod.Client.Render.Item.Model.DwarfShieldModel;
import warhammermod.Client.Render.Item.Model.EmpireShieldModel;
import warhammermod.Client.Render.Item.Model.HighElfShieldModel;
import warhammermod.Client.Render.Item.Model.SkavenShieldModel;
import warhammermod.Items.ItemsInit;
import warhammermod.utils.reference;

/**
 * 26.2 replacement for the 1.21.3 BuiltinItemRendererRegistry RenderShield:
 * a vanilla-style special model renderer (same approach as minecraft:shield in 26.2,
 * see assets/minecraft/items/shield.json). One renderer id (warhammermod:shield)
 * dispatches model + texture by item, like RenderShield did with its isItem checks.
 * The scale(1,-1,-1) flip that RenderShield applied to the matrix stack in 1.21.3
 * now lives in the item definition "transformation" (items/<shield>.json).
 */
@Environment(EnvType.CLIENT)
public class ShieldSpecialRenderer implements SpecialModelRenderer<Item> {

    private record ShieldEntry(Model<Unit> model, Identifier texture) {
    }

    private final Map<Item, ShieldEntry> entries;

    public ShieldSpecialRenderer(Map<Item, ShieldEntry> entries) {
        this.entries = entries;
    }

    @Override
    public @Nullable Item extractArgument(ItemStack stack) {
        return stack.getItem();
    }

    @Override
    public void submit(@Nullable Item item, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor) {
        ShieldEntry entry = item == null ? null : this.entries.get(item);
        if (entry == null) {
            return;
        }
        submitNodeCollector.order(0).submitModel(entry.model(), Unit.INSTANCE, poseStack, entry.texture(), lightCoords, overlayCoords, outlineColor, null);
        if (hasFoil) {
            submitNodeCollector.order(1).submitModel(entry.model(), Unit.INSTANCE, poseStack, RenderTypes.entityGlint(), lightCoords, overlayCoords, outlineColor, null);
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        PoseStack poseStack = new PoseStack();
        for (ShieldEntry entry : this.entries.values()) {
            entry.model().root().getExtentsForGui(poseStack, output);
        }
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked() implements SpecialModelRenderer.Unbaked<Item> {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public ShieldSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
            Map<Item, ShieldEntry> entries = new HashMap<>();
            entries.put(ItemsInit.Dark_Elf_Shield, new ShieldEntry(
                    new DarkElfShieldModel(context.entityModelSet().bakeLayer(Clientside.DEShield)),
                    reference.location("textures/item/shields/dark_elf_shield.png")));
            entries.put(ItemsInit.High_Elf_Shield, new ShieldEntry(
                    new HighElfShieldModel(context.entityModelSet().bakeLayer(Clientside.HEShield)),
                    reference.location("textures/item/shields/high_elf_shield.png")));
            entries.put(ItemsInit.Imperial_shield, new ShieldEntry(
                    new EmpireShieldModel(context.entityModelSet().bakeLayer(Clientside.EMShield)),
                    reference.location("textures/item/shields/empire_shield.png")));
            entries.put(ItemsInit.Skaven_shield, new ShieldEntry(
                    new SkavenShieldModel(context.entityModelSet().bakeLayer(Clientside.SKShield)),
                    reference.location("textures/item/shields/skaven_shield.png")));
            entries.put(ItemsInit.Dwarf_shield, new ShieldEntry(
                    new DwarfShieldModel(context.entityModelSet().bakeLayer(Clientside.DWShield)),
                    reference.location("textures/item/shields/dwarf_shield.png")));
            return new ShieldSpecialRenderer(entries);
        }
    }
}
