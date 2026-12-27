package warhammermod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import warhammermod.Entities.Living.SkavenEntity;
import warhammermod.utils.Registry.Entityinit;

@Mixin(Raid.class)
public class SkavenRaidMixin {

    @Redirect(
            method = "spawnGroup",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/raid/Raid;joinRaid(Lnet/minecraft/server/level/ServerLevel;ILnet/minecraft/world/entity/raid/Raider;Lnet/minecraft/core/BlockPos;Z)V"
            )
    )
    private void warhammermod$joinSkavenRaid(Raid raid, ServerLevel level, int group, Raider raider, BlockPos pos, boolean bonus) {
        SkavenEntity skaven = Entityinit.SKAVEN.create(level, EntitySpawnReason.EVENT);
        if (skaven == null) {
            raid.joinRaid(level, group, raider, pos, bonus);
            return;
        }
        skaven.setPatrolLeader(raider.isPatrolLeader());
        if (raid.getLeader(group) == raider) {
            raid.setLeader(group, skaven);
        }
        raid.joinRaid(level, group, skaven, pos, bonus);
    }
}
