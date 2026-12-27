package warhammermod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import warhammermod.Entities.Living.AImanager.Data.SkavenTypeRecord;
import warhammermod.Entities.Living.SkavenEntity;
import warhammermod.utils.Registry.Entityinit;
import warhammermod.utils.Registry.WHRegistry;
import warhammermod.world.SkavenRaidData;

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
        if (!SkavenRaidData.isSkavenRaid(level, raid)) {
            raid.joinRaid(level, group, raider, pos, bonus);
            return;
        }
        SkavenEntity skaven = Entityinit.SKAVEN.create(level, EntitySpawnReason.EVENT);
        if (skaven == null) {
            raid.joinRaid(level, group, raider, pos, bonus);
            return;
        }
        if (raider.getType() == EntityTypes.EVOKER || raider.getType() == EntityTypes.WITCH) {
            skaven.setRaidType(SkavenTypeRecord.GLOBADIER);
        } else if (raider.getType() == EntityTypes.VINDICATOR || raider.getType() == EntityTypes.RAVAGER) {
            skaven.setRaidType(SkavenTypeRecord.STORMVERMIN);
        }
        skaven.setPatrolLeader(raider.isPatrolLeader());
        if (raid.getLeader(group) == raider) {
            raid.setLeader(group, skaven);
        }
        raid.joinRaid(level, group, skaven, pos, bonus);
    }

    @Redirect(
            method = "absorbRaidOmen",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerPlayer;getEffect(Lnet/minecraft/core/Holder;)Lnet/minecraft/world/effect/MobEffectInstance;"
            )
    )
    private MobEffectInstance warhammermod$getSkavenRaidOmen(ServerPlayer player, Holder<MobEffect> effect) {
        if (SkavenRaidData.isCreatingSkavenRaid()) {
            MobEffectInstance omen = player.getEffect(WHRegistry.SKAVEN_RAID_OMEN);
            if (omen != null) {
                return omen;
            }
        }
        return player.getEffect(effect);
    }
}
