package warhammermod.Entities.Living;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.Variant;
import net.minecraft.world.entity.animal.equine.Markings;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import warhammermod.utils.Registry.Entityinit;

public class PegasusEntity extends Horse {

    public static final EntityDataAccessor<Integer> Texture_parameter = SynchedEntityData.defineId(PegasusEntity.class, EntityDataSerializers.INT);

    public PegasusEntity(EntityType<? extends Horse> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Texture_parameter, 0);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("ModVariant", this.getTypeVariant());
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
        super.readAdditionalSaveData(in);
        this.setTypeVariant(in.getIntOr("ModVariant", 0));
    }

    private void setTypeVariant(int variant) {
        this.entityData.set(Texture_parameter, variant);
    }

    private int getTypeVariant() {
        return this.entityData.get(Texture_parameter);
    }

    public void setVariantAndMarkings(Variant variant, Markings markings) {
        this.setTypeVariant(variant.getId() & 255 | markings.getId() << 8 & 0xFF00);
    }

    @Override
    public Variant getVariant() {
        return Variant.byId(this.getTypeVariant() & 255);
    }

    @Override
    public Markings getMarkings() {
        return Markings.byId((this.getTypeVariant() & 0xFF00) >> 8);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        if (!(partner instanceof Horse otherParent)) {
            return super.getBreedOffspring(level, partner);
        }
        PegasusEntity baby = Entityinit.Pegasus.create(level, EntitySpawnReason.BREEDING);
        if (baby == null) {
            return null;
        }
        int j = this.random.nextInt(9);
        Variant variant = j < 4 ? this.getVariant() : j < 8 ? otherParent.getVariant() : Util.getRandom(Variant.values(), this.random);
        int k = this.random.nextInt(5);
        Markings markings = k < 2 ? this.getMarkings() : k < 4 ? otherParent.getMarkings() : Util.getRandom(Markings.values(), this.random);
        baby.setVariantAndMarkings(variant, markings);
        this.setOffspringAttributes(partner, baby);
        return baby;
    }

    /**
     * flight
     * Ridden movement is client-authoritative in 26.2 (the server defers to the
     * rider's client), so flight physics run on the client where the keys are read.
     * flyMode: 0 = ground, 1 = hover, 2 = glide.
     */
    private static final int MODE_GROUND = 0;
    private static final int MODE_HOVER = 1;
    private static final int MODE_GLIDE = 2;

    private static final double HOVER_UP_SPEED = 0.2625;
    private static final double HOVER_DOWN_SPEED = 0.35;
    private static final double HOVER_RESPONSE = 0.2;
    private static final float HOVER_SPEED_MULT = 1.5F;
    private static final double AIR_DRAG = 0.91;
    private static final double GLIDE_DOWN_SPEED = 0.6;
    private static final double TAKEOFF_IMPULSE = 0.4;
    private static final double HOVER_BOB_AMPLITUDE = 0.03;
    private static final double HOVER_BOB_PERIOD = 30.0;
    private static final double GLIDE_WING_PUSH = 0.2;
    private static final double GLIDE_DESCENT_SLOW = 0.7;
    private static final double GLIDE_LEVEL_ANGLE = 0.35;
    private static final double GLIDE_CRUISE_SPEED = 0.8;
    private static final double GLIDE_LEVEL_THRUST = 0.05;
    private static final double GLIDE_TO_HOVER_SPEED = 0.25;
    private static final int GLIDE_HOVER_GRACE = 10;
    private static final int MODE_SWITCH_COOLDOWN = 30;
    private static final double NOT_RIDDEN_FALL_MULT = 0.6;

    private int flyMode = MODE_GROUND;
    private int flyTime = 0;
    private int jumpTriggerTime = 0;
    private boolean lastJumpHeld = false;
    private boolean ascendHeld = false;
    private boolean descendHeld = false;
    private int flapTimer = 0;
    private int glideTime = 0;
    private int modeSwitchCooldown = 0;

    public boolean isIselytrafly() {
        return this.flyMode == MODE_GLIDE && this.isVehicle();
    }

    public boolean isIsstationaryflying() {
        return this.flyMode == MODE_HOVER && this.isVehicle();
    }

    public boolean isFlying() {
        return this.flyMode != MODE_GROUND;
    }

    private void cycleFlyMode() {
        this.modeSwitchCooldown = MODE_SWITCH_COOLDOWN;
        if (this.flyMode == MODE_GROUND) {
            this.flyMode = MODE_HOVER;
            Vec3 delta = this.getDeltaMovement();
            this.setDeltaMovement(delta.x, Math.max(delta.y, TAKEOFF_IMPULSE), delta.z);
        } else if (this.flyMode == MODE_HOVER) {
            this.flyMode = MODE_GLIDE;
        } else {
            this.flyMode = MODE_HOVER;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isVehicle()) {
            this.flyMode = MODE_GROUND;
            this.flyTime = 0;
        }
    }

    @Override
    protected void tickRidden(Player controller, Vec3 riddenInput) {
        super.tickRidden(controller, riddenInput);
        if (this.level().isClientSide() && controller instanceof net.minecraft.client.player.LocalPlayer local) {
            boolean jumpHeld = local.input.keyPresses.jump();
            if (jumpHeld && !this.lastJumpHeld) {
                if (this.jumpTriggerTime > 0) {
                    this.cycleFlyMode();
                    this.jumpTriggerTime = 0;
                } else {
                    this.jumpTriggerTime = 7;
                }
            }
            this.lastJumpHeld = jumpHeld;
            if (this.jumpTriggerTime > 0) {
                this.jumpTriggerTime--;
            }
            if (this.modeSwitchCooldown > 0) {
                this.modeSwitchCooldown--;
            }
            this.ascendHeld = jumpHeld;
            this.descendHeld = warhammermod.Client.Clientside.pegasus_down != null
                    && warhammermod.Client.Clientside.pegasus_down.isDown();
            if (this.isFlying()) {
                this.flyTime++;
                this.playerJumpPendingScale = 0.0F;
                if (this.flyMode == MODE_GLIDE) {
                    this.glideTime++;
                    if (this.modeSwitchCooldown == 0 && this.glideTime > GLIDE_HOVER_GRACE
                            && this.getDeltaMovement().horizontalDistance() < GLIDE_TO_HOVER_SPEED) {
                        this.flyMode = MODE_HOVER;
                        this.glideTime = 0;
                    }
                } else {
                    this.glideTime = 0;
                }
                if (this.flyTime > 5 && this.onGround()) {
                    this.flyMode = MODE_GROUND;
                    this.flyTime = 0;
                }
            } else {
                this.flyTime = 0;
                this.glideTime = 0;
            }
        }
    }

    @Override
    public void onPlayerJump(int jumpAmount) {
        if (this.isFlying()) {
            return;
        }
        super.onPlayerJump(jumpAmount);
    }

    @Override
    public boolean canJump() {
        return !this.isFlying() && super.canJump();
    }

    @Override
    protected Vec2 getRiddenRotation(LivingEntity controller) {
        if (this.isFlying()) {
            return new Vec2(controller.getXRot(), controller.getYRot());
        }
        return super.getRiddenRotation(controller);
    }

    @Override
    public void travel(Vec3 input) {
        boolean riddenByPlayer = this.isVehicle() && this.getControllingPassenger() instanceof Player;
        if (this.isAlive() && riddenByPlayer && this.isFlying() && this.level().isClientSide()) {
            if (this.flyMode == MODE_HOVER) {
                this.travelHover(input);
            } else {
                this.travelGlide();
            }
            this.playFlapSound();
            return;
        }
        if (!this.isVehicle() && !this.onGround() && this.getDeltaMovement().y < 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, NOT_RIDDEN_FALL_MULT, 1.0));
        }
        if (!riddenByPlayer) {
            this.flyMode = MODE_GROUND;
        }
        super.travel(input);
    }

    private void playFlapSound() {
        if (this.flapTimer > 25) {
            this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 0.65F, 3.0F);
            this.flapTimer = 0;
        } else {
            this.flapTimer++;
        }
    }

    private double getJumpScale() {
        return Mth.clamp(this.getAttributeValue(Attributes.JUMP_STRENGTH) / 0.7, 0.5, 1.5);
    }

    private double getSpeedScale() {
        return Mth.clamp(this.getAttributeValue(Attributes.MOVEMENT_SPEED) / 0.225, 0.5, 1.5);
    }

    private double getHoverAscendSpeed() {
        return HOVER_UP_SPEED * this.getJumpScale();
    }

    private void travelHover(Vec3 input) {
        float hoverSpeed = (float) (this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.1F * HOVER_SPEED_MULT);
        this.moveRelative(hoverSpeed, new Vec3(input.x, 0.0, input.z));
        Vec3 delta = this.getDeltaMovement();
        double targetY;
        if (this.ascendHeld) {
            targetY = this.getHoverAscendSpeed();
        } else if (this.descendHeld) {
            targetY = -HOVER_DOWN_SPEED;
        } else {
            targetY = HOVER_BOB_AMPLITUDE * Math.sin(2.0 * Math.PI * this.tickCount / HOVER_BOB_PERIOD);
        }
        double newY = delta.y + (targetY - delta.y) * HOVER_RESPONSE;
        this.setDeltaMovement(delta.x * AIR_DRAG, newY, delta.z * AIR_DRAG);
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    private void travelGlide() {
        double lastSpeed = this.getDeltaMovement().horizontalDistance();
        Vec3 movement = this.updateGlideMovement(this.getDeltaMovement());
        if (this.descendHeld) {
            movement = movement.add(0.0, (-GLIDE_DOWN_SPEED - movement.y) * 0.3, 0.0);
        }
        this.setDeltaMovement(movement);
        this.move(MoverType.SELF, movement);
        if (this.horizontalCollision) {
            double newSpeed = this.getDeltaMovement().horizontalDistance();
            float dmg = (float) ((lastSpeed - newSpeed) * 10.0 - 3.0);
            if (dmg > 0.0F) {
                net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
                        new warhammermod.network.PegasusCrashPayload(dmg));
            }
        }
    }

    private Vec3 updateGlideMovement(Vec3 movement) {
        Vec3 lookAngle = this.getLookAngle();
        float leanAngle = this.getXRot() * (float) (Math.PI / 180.0);
        double lookHorLength = Math.sqrt(lookAngle.x * lookAngle.x + lookAngle.z * lookAngle.z);
        double moveHorLength = movement.horizontalDistance();
        double gravity = this.getEffectiveGravity();
        double liftForce = Mth.square(Math.cos(leanAngle));
        double gravityEffect = gravity * (-1.0 + liftForce * 0.75);
        if (gravityEffect < 0.0) {
            gravityEffect *= GLIDE_DESCENT_SLOW;
        }
        movement = movement.add(0.0, gravityEffect, 0.0);
        if (movement.y < 0.0 && lookHorLength > 0.0) {
            double convert = movement.y * -0.1 * liftForce;
            movement = movement.add(lookAngle.x * convert / lookHorLength, convert, lookAngle.z * convert / lookHorLength);
        }
        if (leanAngle < 0.0F && lookHorLength > 0.0) {
            double convert = moveHorLength * -Mth.sin(leanAngle) * 0.04;
            movement = movement.add(-lookAngle.x * convert / lookHorLength, convert * 3.2, -lookAngle.z * convert / lookHorLength);
            if (movement.y < -0.05) {
                movement = movement.add(0.0, GLIDE_WING_PUSH * this.getJumpScale(), 0.0);
            }
        }
        if (lookHorLength > 0.0) {
            movement = movement.add(
                    (lookAngle.x / lookHorLength * moveHorLength - movement.x) * 0.1,
                    0.0,
                    (lookAngle.z / lookHorLength * moveHorLength - movement.z) * 0.1);
        }
        if (lookHorLength > 0.0 && Math.abs(leanAngle) < GLIDE_LEVEL_ANGLE) {
            double deficit = GLIDE_CRUISE_SPEED * this.getSpeedScale() - movement.horizontalDistance();
            if (deficit > 0.0) {
                double thrust = deficit * GLIDE_LEVEL_THRUST;
                movement = movement.add(lookAngle.x / lookHorLength * thrust, 0.0, lookAngle.z / lookHorLength * thrust);
            }
        }
        return movement.multiply(0.99F, 0.98F, 0.99F);
    }
}
