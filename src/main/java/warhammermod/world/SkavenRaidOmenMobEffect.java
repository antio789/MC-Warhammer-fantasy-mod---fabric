package warhammermod.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.raid.Raid;

public class SkavenRaidOmenMobEffect extends MobEffect {
    public SkavenRaidOmenMobEffect() {
        super(MobEffectCategory.NEUTRAL, 14565464, ParticleTypes.RAID_OMEN);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration == 1;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer player && !player.isSpectator()) {
            SkavenRaidOmenAccess access = (SkavenRaidOmenAccess) player;
            BlockPos pos = access.warhammermod$getSkavenRaidOmenPosition();
            if (pos != null) {
                Raid existing = level.getRaidAt(pos);
                if (existing == null || SkavenRaidData.isSkavenRaid(level, existing)) {
                    Raid raid;
                    SkavenRaidData.beginSkavenRaidCreation();
                    try {
                        raid = level.getRaids().createOrExtendRaid(player, pos);
                    } finally {
                        SkavenRaidData.endSkavenRaidCreation();
                    }
                    if (raid != null) {
                        SkavenRaidData.mark(level, raid);
                    }
                }
                access.warhammermod$clearSkavenRaidOmenPosition();
                return false;
            }
        }
        return true;
    }
}
