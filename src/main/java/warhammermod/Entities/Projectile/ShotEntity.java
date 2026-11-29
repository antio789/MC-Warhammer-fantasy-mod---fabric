package warhammermod.Entities.Projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import warhammermod.utils.Registry.Entityinit;
import warhammermod.Items.ItemsInit;

public class ShotEntity extends ProjectileBase {
    public BlockPos Playerpos;
    // ticks since spawn; drives the damage falloff in onHitEntity via damagemodifier(timer)
    private int timer = 0;

    public ShotEntity(Level world) {
        super(Entityinit.Shotentity, world);
    }

    public ShotEntity(EntityType<? extends ShotEntity> type, Level level) {
        super(type, level);
    }

    public ShotEntity(Level worldin, LivingEntity shooter, float damageIn, EntityType<? extends ProjectileBase> type, ItemStack stack, ItemStack ammo) {
        super(type, worldin, shooter, ammo, damageIn, stack);
    }

    public ShotEntity(LivingEntity shooter, Level world, float damage, BlockPos blockPos, ItemStack stack, ItemStack ammo) {
        this(world, shooter, damage, Entityinit.Shotentity, stack, ammo);
        Playerpos = blockPos;
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        if (modifydamage(timer)) {
            super.onHitEntity(entityHitResult);
        } else this.discard();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ItemsInit.shotShell);
    }

    @Override
    public void tick() {
        super.tick();
        timer++;
        // the pellet's damage falloff (damagemodifier = max(-0.3*t + 1.3, 0)) reaches 0 at
        // timer >= 5 - once it can't deal damage anymore, delete the entity
        if (damagemodifier(timer) <= 0) {
            this.discard();
        }
    }

    public boolean modifydamage(double distance) {
        double modifier = damagemodifier(distance);
        projectiledamage = (float) (projectiledamage * modifier);
        extradamage = (float) (extradamage * modifier);
        return modifier != 0;
    }

    public double damagemodifier(double X) {
        if (X == 0) X = 1;
        return Math.max(-0.3 * X + 1.3, 0);
    }
}
