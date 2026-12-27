package warhammermod.world;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.raid.Raid;
import warhammermod.utils.Registry.WHRegistry;

public class SkavenBadOmenMobEffect extends MobEffect {
    public SkavenBadOmenMobEffect() {
        super(MobEffectCategory.NEUTRAL, 745784);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer player && !player.isSpectator()
                && level.getDifficulty() != Difficulty.PEACEFUL && level.isVillage(player.blockPosition())) {
            Raid raid = level.getRaidAt(player.blockPosition());
            if (raid != null && !SkavenRaidData.isSkavenRaid(level, raid)) {
                return true;
            }
            if (raid == null || raid.getRaidOmenLevel() < raid.getMaxRaidOmenLevel()) {
                player.addEffect(new MobEffectInstance(WHRegistry.SKAVEN_RAID_OMEN, 600, amplifier));
                ((SkavenRaidOmenAccess) player).warhammermod$setSkavenRaidOmenPosition(player.blockPosition());
                return false;
            }
        }
        return true;
    }
}
