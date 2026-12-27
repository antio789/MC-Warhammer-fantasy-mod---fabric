package warhammermod.world;

import net.minecraft.core.BlockPos;

public interface SkavenRaidOmenAccess {
    void warhammermod$setSkavenRaidOmenPosition(BlockPos pos);

    BlockPos warhammermod$getSkavenRaidOmenPosition();

    void warhammermod$clearSkavenRaidOmenPosition();
}
