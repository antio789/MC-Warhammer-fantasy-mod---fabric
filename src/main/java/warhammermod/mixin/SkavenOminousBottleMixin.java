package warhammermod.mixin;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.OminousBottleAmplifier;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import warhammermod.Items.ItemsInit;
import warhammermod.utils.Registry.WHRegistry;

@Mixin(OminousBottleAmplifier.class)
public class SkavenOminousBottleMixin {
    @Inject(method = "onConsume", at = @At("HEAD"), cancellable = true)
    private void warhammermod$consumeSkavenBottle(Level level, LivingEntity entity, ItemStack stack, Consumable consumable, CallbackInfo ci) {
        if (stack.getItem() == ItemsInit.SKAVEN_OMINOUS_BOTTLE) {
            int amplifier = ((OminousBottleAmplifier) (Object) this).value();
            entity.addEffect(new MobEffectInstance(WHRegistry.SKAVEN_BAD_OMEN, 120000, amplifier, false, false, true));
            ci.cancel();
        }
    }
}
