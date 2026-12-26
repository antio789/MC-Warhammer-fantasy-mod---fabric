package warhammermod.Items.melee;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShieldItem;

public class SmallShieldTemplate extends ShieldItem {
    public SmallShieldTemplate(Item.Properties properties) {
        super(ShieldTemplate.shieldProperties(properties));
    }
}
