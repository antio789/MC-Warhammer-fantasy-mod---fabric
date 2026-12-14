package warhammermod.Entities.Living.AImanager;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.BowItem;
import warhammermod.Entities.Living.SkavenEntity;
import warhammermod.Items.AutogunBase;
import warhammermod.Items.ranged.RatlingGun;
import warhammermod.Items.ranged.SlingTemplate;
import warhammermod.Items.ranged.WarpgunTemplate;
import warhammermod.Entities.Living.AImanager.Data.SkavenTypeRecord;

import java.util.EnumSet;

public class SkavenRangedAttackGoal<T extends SkavenEntity> extends Goal {
    private final T actor;
    private final double speed;
    private int attackInterval;
    private final float squaredRange;
    private int cooldown = -1;
    private int seeingTargetTicker;
    private boolean canStrafe = true;
    private boolean backward;
    private int combatTicks = -1;

    public SkavenRangedAttackGoal(T actor, double speed, int attackInterval, float range) {
        this.actor = actor;
        this.speed = speed;
        this.attackInterval = attackInterval;
        this.squaredRange = range * range;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public SkavenRangedAttackGoal(T actor, double speed, int attackInterval, float range, boolean canstrafe) {
        this(actor, speed, attackInterval, range);
        this.canStrafe = canstrafe;
    }

    public void setAttackInterval(int attackInterval) {
        this.attackInterval = attackInterval;
    }

    @Override
    public boolean canUse() {
        return this.actor.getTarget() != null && this.isHoldingBow();
    }

    protected boolean isHoldingBow() {
        return this.actor.isHolding(item -> (item.getItem() instanceof WarpgunTemplate || item.getItem() instanceof RatlingGun || item.getItem() instanceof SlingTemplate)) || actor.getSkavenTypeData() == SkavenTypeRecord.GLOBADIER;
    }

    @Override
    public boolean canContinueToUse() {
        return (this.canUse() || !this.actor.getNavigation().isDone()) && this.isHoldingBow();
    }

    @Override
    public void start() {
        super.start();
        this.actor.setAggressive(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.actor.setAggressive(false);
        this.seeingTargetTicker = 0;
        this.cooldown = -1;
        this.actor.stopUsingItem();
        resetSlingDraw(this.actor);
    }

    /**
     * 26.2's stopUsingItem() never runs Item.releaseUsing (on either side), so the
     * sling's Fireorder component would stay > 0 and the held sling would keep
     * spinning in rest pose. Reset it here and re-set the slot with a COPY so the
     * equipment data item is marked dirty and the reset actually syncs to clients
     * (in-place stack.set on an equipped stack is the same object -> never dirty).
     */
    private static void resetSlingDraw(SkavenEntity actor) {
        ItemStack hand = actor.getMainHandItem();
        if (hand.getItem() instanceof warhammermod.Items.ranged.SlingTemplate) {
            hand.set(warhammermod.utils.Registry.WHRegistry.Fireorder, warhammermod.Items.firecomponent.DEFAULT);
            actor.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, hand.copy());
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity livingEntity = this.actor.getTarget();
        if (livingEntity == null) {
            return;
        }

        boolean canSee = this.actor.getSensing().hasLineOfSight(livingEntity);
        boolean bl2 = this.seeingTargetTicker > 0;
        if (canSee != bl2) {
            this.seeingTargetTicker = 0;
        }
        if (canSee) {
            ++this.seeingTargetTicker;
        } else {
            --this.seeingTargetTicker;
        }
        double d = this.actor.distanceToSqr(livingEntity.getX(), livingEntity.getY(), livingEntity.getZ());
        if (d > (double) this.squaredRange || this.seeingTargetTicker < 20) {
            this.actor.getNavigation().moveTo(livingEntity, this.speed);
            this.combatTicks = -1;
        } else {
            this.actor.getNavigation().stop();
            ++this.combatTicks;
        }
        if (this.combatTicks > -1) {
            if (d > (double) (this.squaredRange * 0.75f)) {
                this.backward = false;
            } else if (d < (double) (this.squaredRange * 0.25f)) {
                this.backward = true;
            }
            if (canStrafe) this.actor.getMoveControl().strafe(this.backward ? -0.5f : 0.5f, 0);
            Entity entity = this.actor.getControllingPassenger();
            if (entity instanceof net.minecraft.world.entity.Mob mobEntity) {
                mobEntity.lookAt(livingEntity, 30.0f, 30.0f);
            }
            this.actor.lookAt(livingEntity, 30.0f, 30.0f);
        }
        this.actor.getLookControl().setLookAt(livingEntity, 30.0f, 30.0f);

        if (this.actor.isUsingItem()) {
            int i;
            if (!canSee && this.seeingTargetTicker < -60) {
                this.actor.stopUsingItem();
                resetSlingDraw(this.actor);
            } else if (canSee && this.actor.getMainHandItem().getItem() instanceof AutogunBase autogun) {
                // repeating rifle (ratling gun): keep aiming and fire every FireRate
                // ticks instead of a single charged shot per draw - the item's own
                // onUseTick only auto-fires for players, so the mob path needs this
                i = this.actor.getTicksUsingItem();
                if (i >= 10 && i % autogun.getFireRate() == 0) {
                    ((RangedAttackMob) this.actor).performRangedAttack(livingEntity, BowItem.getPowerForTime(i));
                }
            } else if (canSee && (i = this.actor.getTicksUsingItem()) >= 10) {
                this.actor.stopUsingItem();
                ((RangedAttackMob) this.actor).performRangedAttack(livingEntity, BowItem.getPowerForTime(i));
                resetSlingDraw(this.actor);
                this.cooldown = this.attackInterval;
            }
        } else if (--this.cooldown <= 0 && this.seeingTargetTicker >= -60) {
            this.actor.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
        }
    }
}
