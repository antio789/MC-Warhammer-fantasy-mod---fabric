package warhammermod.utils;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

public class ModTags {

    /** damage types that count as pure "magic" (potion harm/heal etc.) - unlike
     *  minecraft:witch_resistant_to this excludes sonic_boom and thorns */
    public static final TagKey<DamageType> IS_MAGIC = TagKey.create(Registries.DAMAGE_TYPE, reference.location("is_magic"));
}
