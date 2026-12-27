package warhammermod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.raid.Raids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import warhammermod.Entities.Living.SkavenEntity;
import warhammermod.world.SkavenRaidData;

@Mixin(Raids.class)
public class SkavenRaidsMixin {
    @Inject(method = "canJoinRaid", at = @At("HEAD"), cancellable = true)
    private static void warhammermod$gateRaidJoining(Raider raider, CallbackInfoReturnable<Boolean> cir) {
        if (raider.level() instanceof ServerLevel level) {
            Raid nearby = level.getRaidAt(raider.blockPosition());
            if (nearby != null && (raider instanceof SkavenEntity) != SkavenRaidData.isSkavenRaid(level, nearby)) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "createOrExtendRaid", at = @At("HEAD"), cancellable = true)
    private void warhammermod$preventCrossTypeRaid(ServerPlayer player, BlockPos pos, CallbackInfoReturnable<Raid> cir) {
        if (SkavenRaidData.isCreatingSkavenRaid()) {
            return;
        }
        ServerLevel level = player.level();
        Raid existing = level.getRaidAt(pos);
        if (existing != null && SkavenRaidData.isSkavenRaid(level, existing)) {
            cir.setReturnValue(null);
        }
    }
}
