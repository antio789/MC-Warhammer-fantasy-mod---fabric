package warhammermod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import warhammermod.world.SkavenRaidOmenAccess;

@Mixin(ServerPlayer.class)
public class SkavenServerPlayerMixin implements SkavenRaidOmenAccess {
    @Unique
    private BlockPos warhammermod$skavenRaidOmenPosition;

    @Override
    public void warhammermod$setSkavenRaidOmenPosition(BlockPos pos) {
        this.warhammermod$skavenRaidOmenPosition = pos;
    }

    @Override
    public BlockPos warhammermod$getSkavenRaidOmenPosition() {
        return this.warhammermod$skavenRaidOmenPosition;
    }

    @Override
    public void warhammermod$clearSkavenRaidOmenPosition() {
        this.warhammermod$skavenRaidOmenPosition = null;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void warhammermod$readSkavenRaidOmen(ValueInput input, CallbackInfo ci) {
        this.warhammermod$skavenRaidOmenPosition = input.read("warhammermod:skaven_raid_omen_position", BlockPos.CODEC).orElse(null);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void warhammermod$saveSkavenRaidOmen(ValueOutput output, CallbackInfo ci) {
        output.storeNullable("warhammermod:skaven_raid_omen_position", BlockPos.CODEC, this.warhammermod$skavenRaidOmenPosition);
    }
}
