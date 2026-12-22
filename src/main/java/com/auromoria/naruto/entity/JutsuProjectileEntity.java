package com.auromoria.naruto.entity;

import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.ElementalDamageSource;
import com.auromoria.naruto.core.NinjaElement;
import com.auromoria.naruto.event.NinjaEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ThrowableEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkHooks;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class JutsuProjectileEntity extends ThrowableEntity {
    public static final int KIND_FIREBALL = 0;
    public static final int KIND_PHOENIX = 1;
    public static final int KIND_WATER_BALL = 2;
    public static final int KIND_WIND_BLADE = 3;
    public static final int KIND_WATER_DRAGON = 4;
    public static final int KIND_LIGHTNING_LANCE = 5;
    public static final int KIND_SHURIKEN = 6;
    public static final int KIND_FIRE_DRAGON = 7;
    public static final int KIND_VACUUM_PALM = 8;
    public static final int KIND_WOOD_LANCE = 9;

    private static final RedstoneParticleData WIND_PARTICLE = new RedstoneParticleData(0.60F, 0.96F, 0.75F, 0.95F);
    private static final RedstoneParticleData WATER_DRAGON_PARTICLE = new RedstoneParticleData(0.15F, 0.62F, 0.98F, 1.35F);
    private static final RedstoneParticleData FIRE_DRAGON_PARTICLE = new RedstoneParticleData(1.00F, 0.35F, 0.05F, 1.40F);
    private static final RedstoneParticleData VACUUM_PALM_PARTICLE = new RedstoneParticleData(0.75F, 0.94F, 1.00F, 1.15F);
    private static final RedstoneParticleData WOOD_BARK_PARTICLE = new RedstoneParticleData(0.45F, 0.28F, 0.14F, 1.25F);
    private static final RedstoneParticleData WOOD_LEAF_PARTICLE = new RedstoneParticleData(0.24F, 0.72F, 0.34F, 1.10F);
    private static final RedstoneParticleData LIGHTNING_GOLD_PARTICLE = new RedstoneParticleData(0.98F, 0.90F, 0.25F, 1.2F);
    private static final RedstoneParticleData LIGHTNING_CYAN_PARTICLE = new RedstoneParticleData(0.45F, 0.90F, 1.00F, 1.0F);

    private static final DataParameter<Integer> KIND =
        EntityDataManager.defineId(JutsuProjectileEntity.class, DataSerializers.INT);

    private float damage = 6.0F;
    private float aoeRadius = 2.0F;
    private float maxDistance = 0.0F;
    private boolean piercing = false;
    private boolean hasOrigin = false;
    private double originX = 0.0D;
    private double originY = 0.0D;
    private double originZ = 0.0D;
    private final Set<Integer> hitEntityIds = new HashSet<>();

    public JutsuProjectileEntity(EntityType<? extends JutsuProjectileEntity> type, World level) {
        super(type, level);
    }

    public JutsuProjectileEntity(World level, LivingEntity owner, int kind, float damage, float aoeRadius) {
        super(ModEntities.JUTSU_PROJECTILE.get(), owner, level);
        this.entityData.set(KIND, kind);
        this.damage = damage;
        this.aoeRadius = aoeRadius;
    }

    public void setMaxDistance(float maxDistance) {
        this.maxDistance = Math.max(0.0F, maxDistance);
    }

    public void setPiercing(boolean piercing) {
        this.piercing = piercing;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(KIND, KIND_FIREBALL);
    }

    public int getKind() {
        return this.entityData.get(KIND);
    }

    public NinjaElement getElement() {
        switch (getKind()) {
            case KIND_WATER_BALL:
            case KIND_WATER_DRAGON:
                return NinjaElement.SUITON;
            case KIND_WIND_BLADE:
                return NinjaElement.FUTON;
            case KIND_LIGHTNING_LANCE:
                return NinjaElement.RAITON;
            case KIND_SHURIKEN:
            case KIND_VACUUM_PALM:
            case KIND_WOOD_LANCE:
                return NinjaElement.FISICO;
            default:
                return NinjaElement.KATON;
        }
    }

    @Override
    protected float getGravity() {
        switch (getKind()) {
            case KIND_FIREBALL:
            case KIND_FIRE_DRAGON:
            case KIND_WIND_BLADE:
            case KIND_LIGHTNING_LANCE:
            case KIND_VACUUM_PALM:
            case KIND_WOOD_LANCE:
                return 0.0F;
            case KIND_WATER_DRAGON:
            case KIND_SHURIKEN:
                return 0.008F;
            default:
                return 0.015F;
        }
    }

    @Override
    public void tick() {
        if (!hasOrigin) {
            this.originX = this.getX();
            this.originY = this.getY();
            this.originZ = this.getZ();
            this.hasOrigin = true;
        }
        super.tick();
        if (!this.level.isClientSide) {
            if (this.tickCount > 60) {
                this.remove();
                return;
            }
            if (this.maxDistance > 0.0F) {
                double distSq = this.distanceToSqr(this.originX, this.originY, this.originZ);
                if (distSq > (double) this.maxDistance * this.maxDistance) {
                    this.remove();
                    return;
                }
            }
        }

        if (this.level.isClientSide) {
            spawnClientTrailParticles(getKind());
        }
    }

    private void spawnClientTrailParticles(int kind) {
        switch (kind) {
            case KIND_WATER_BALL:
                for (int i = 0; i < 3; i++) {
                    this.level.addParticle(
                        ParticleTypes.SPLASH,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.4D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.4D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.4D,
                        0.0D, 0.0D, 0.0D
                    );
                }
                this.level.addParticle(ParticleTypes.BUBBLE, this.getX(), this.getY(), this.getZ(), 0.0D, 0.02D, 0.0D);
                break;
            case KIND_WATER_DRAGON:
                for (int i = 0; i < 6; i++) {
                    this.level.addParticle(
                        ParticleTypes.SPLASH,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.8D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.8D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.8D,
                        0.0D, 0.02D, 0.0D
                    );
                    this.level.addParticle(
                        WATER_DRAGON_PARTICLE,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.7D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.7D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.7D,
                        0.0D, 0.0D, 0.0D
                    );
                }
                this.level.addParticle(ParticleTypes.BUBBLE, this.getX(), this.getY(), this.getZ(), 0.0D, 0.04D, 0.0D);
                break;
            case KIND_WIND_BLADE:
                for (int i = 0; i < 3; i++) {
                    this.level.addParticle(
                        WIND_PARTICLE,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.14D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.14D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.14D,
                        0.0D, 0.0D, 0.0D
                    );
                }
                this.level.addParticle(ParticleTypes.CLOUD, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
                break;
            case KIND_LIGHTNING_LANCE:
                for (int i = 0; i < 4; i++) {
                    this.level.addParticle(
                        LIGHTNING_GOLD_PARTICLE,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.25D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.25D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.25D,
                        0.0D, 0.0D, 0.0D
                    );
                    this.level.addParticle(
                        LIGHTNING_CYAN_PARTICLE,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.25D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.25D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.25D,
                        0.0D, 0.0D, 0.0D
                    );
                }
                this.level.addParticle(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
                break;
            case KIND_SHURIKEN:
                for (int i = 0; i < 2; i++) {
                    this.level.addParticle(
                        ParticleTypes.CRIT,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.12D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.12D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.12D,
                        0.0D, 0.0D, 0.0D
                    );
                }
                this.level.addParticle(ParticleTypes.SMOKE, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
                break;
            case KIND_FIRE_DRAGON:
                for (int i = 0; i < 6; i++) {
                    this.level.addParticle(
                        ParticleTypes.FLAME,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.75D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.75D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.75D,
                        0.0D, 0.02D, 0.0D
                    );
                    this.level.addParticle(
                        FIRE_DRAGON_PARTICLE,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.65D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.65D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.65D,
                        0.0D, 0.0D, 0.0D
                    );
                }
                this.level.addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(), 0.0D, 0.03D, 0.0D);
                break;
            case KIND_VACUUM_PALM:
                for (int i = 0; i < 4; i++) {
                    this.level.addParticle(
                        VACUUM_PALM_PARTICLE,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.4D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.4D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.4D,
                        0.0D, 0.0D, 0.0D
                    );
                }
                this.level.addParticle(ParticleTypes.CLOUD, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
                break;
            case KIND_WOOD_LANCE:
                for (int i = 0; i < 4; i++) {
                    this.level.addParticle(
                        WOOD_BARK_PARTICLE,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.25D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.25D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.25D,
                        0.0D, 0.0D, 0.0D
                    );
                    this.level.addParticle(
                        WOOD_LEAF_PARTICLE,
                        this.getX() + (random.nextDouble() - 0.5D) * 0.25D,
                        this.getY() + (random.nextDouble() - 0.5D) * 0.25D,
                        this.getZ() + (random.nextDouble() - 0.5D) * 0.25D,
                        0.0D, 0.0D, 0.0D
                    );
                }
                break;
            default:
                int count = kind == KIND_FIREBALL ? 4 : 2;
                double spread = kind == KIND_FIREBALL ? 0.55D : 0.25D;
                for (int i = 0; i < count; i++) {
                    this.level.addParticle(
                        ParticleTypes.FLAME,
                        this.getX() + (random.nextDouble() - 0.5D) * spread,
                        this.getY() + (random.nextDouble() - 0.5D) * spread,
                        this.getZ() + (random.nextDouble() - 0.5D) * spread,
                        0.0D, 0.01D, 0.0D
                    );
                }
                this.level.addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY(), this.getZ(), 0.0D, 0.02D, 0.0D);
                break;
        }
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && entity != this.getOwner() && !hitEntityIds.contains(entity.getId());
    }

    @Override
    protected void onHitEntity(EntityRayTraceResult result) {
        super.onHitEntity(result);
        if (!this.level.isClientSide) {
            if (this.piercing) {
                hitPiercingTarget(result.getEntity());
            } else {
                explodeAtImpact(result.getEntity());
                this.remove();
            }
        }
    }

    @Override
    protected void onHitBlock(BlockRayTraceResult result) {
        super.onHitBlock(result);
        if (!this.level.isClientSide) {
            if (!this.piercing) {
                explodeAtImpact(null);
            } else {
                spawnImpactFeedback(getKind());
            }
            this.remove();
        }
    }

    private void hitPiercingTarget(Entity directHit) {
        if (!(directHit instanceof LivingEntity)) {
            return;
        }
        LivingEntity target = (LivingEntity) directHit;
        Entity owner = this.getOwner();
        if (target == owner || !target.isAlive() || !hitEntityIds.add(target.getId())) {
            return;
        }
        if (owner instanceof PlayerEntity && target instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
            return;
        }
        DamageSource source = owner != null
            ? new ElementalDamageSource("indirectMagic", this, owner, getElement()).setProjectile()
            : DamageSource.MAGIC;
        if (target.hurt(source, this.damage) && this.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) this.level;
            if (getKind() == KIND_WOOD_LANCE) {
                world.sendParticles(WOOD_BARK_PARTICLE, target.getX(), target.getY() + 1.0D, target.getZ(), 16, 0.4D, 0.5D, 0.4D, 0.05D);
                world.sendParticles(WOOD_LEAF_PARTICLE, target.getX(), target.getY() + 1.0D, target.getZ(), 10, 0.35D, 0.45D, 0.35D, 0.05D);
                world.playSound(null, target.blockPosition(), SoundEvents.WOOD_HIT, SoundCategory.PLAYERS, 0.85F, 0.9F);
            } else {
                world.sendParticles(LIGHTNING_GOLD_PARTICLE, target.getX(), target.getY() + 1.0D, target.getZ(), 18, 0.4D, 0.5D, 0.4D, 0.06D);
                world.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + 1.0D, target.getZ(), 10, 0.3D, 0.4D, 0.3D, 0.08D);
                world.playSound(null, target.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundCategory.PLAYERS, 0.7F, 1.6F);
            }
        }
    }

    private void explodeAtImpact(Entity directHit) {
        Entity owner = this.getOwner();
        NinjaElement element = getElement();
        DamageSource source = owner != null
            ? new ElementalDamageSource("indirectMagic", this, owner, element).setProjectile()
            : DamageSource.MAGIC;

        double r = Math.max(0.25D, this.aoeRadius);
        AxisAlignedBB box = this.getBoundingBox().inflate(r);
        List<LivingEntity> targets = this.level.getEntitiesOfClass(LivingEntity.class, box);

        if (directHit instanceof LivingEntity && !targets.contains(directHit)) {
            targets.add((LivingEntity) directHit);
        }

        int kind = getKind();
        long now = this.level.getGameTime();
        for (LivingEntity target : targets) {
            if (target == owner || !target.isAlive()) {
                continue;
            }
            if (owner instanceof PlayerEntity && target instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
                continue;
            }
            if (!target.hurt(source, this.damage)) {
                continue;
            }
            if (kind == KIND_WATER_BALL) {
                target.clearFire();
                int ctrlTicks = NinjaEvents.adjustControlDuration(owner, NarutoConfig.WATER_BALL_SLOW_TICKS.get());
                int slowTicks = NinjaEvents.adjustNegativeEffectDuration(target, ctrlTicks);
                if (slowTicks > 0 && !NinjaEvents.isDebuffImmune(target, now)) {
                    target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, slowTicks, 1));
                }
                Vector3d push = target.position().subtract(this.position()).normalize();
                if (push.lengthSqr() > 0.001D) {
                    NinjaEvents.applyScaledPush(target, push.x * 0.7D, 0.3D, push.z * 0.7D);
                }
            } else if (kind == KIND_WATER_DRAGON) {
                target.clearFire();
                float slowPct = NarutoConfig.WATER_DRAGON_SLOW_PERCENT.get().floatValue();
                int rawSlowTicks = Math.max(0, (int) Math.round(NarutoConfig.WATER_DRAGON_SLOW_SEC.get() * 20.0D));
                NinjaEvents.applyCustomSlow(target, slowPct, NinjaEvents.adjustControlDuration(owner, rawSlowTicks));
                Vector3d push = target.position().subtract(this.position()).normalize();
                if (push.lengthSqr() > 0.001D) {
                    NinjaEvents.applyScaledPush(target, push.x * 0.9D, 0.35D, push.z * 0.9D);
                }
            } else if (kind == KIND_VACUUM_PALM) {
                Vector3d push = target.position().subtract(this.position());
                Vector3d horiz = new Vector3d(push.x, 0.0D, push.z);
                if (horiz.lengthSqr() < 0.001D) {
                    horiz = new Vector3d(this.getDeltaMovement().x, 0.0D, this.getDeltaMovement().z);
                }
                if (horiz.lengthSqr() > 0.001D) {
                    horiz = horiz.normalize();
                    NinjaEvents.applyScaledPush(target, horiz.x * 0.85D, 0.25D, horiz.z * 0.85D);
                    target.hurtMarked = true;
                }
            } else if (kind == KIND_FIREBALL || kind == KIND_PHOENIX || kind == KIND_FIRE_DRAGON) {
                int fireSec;
                if (kind == KIND_FIREBALL) {
                    fireSec = NarutoConfig.FIREBALL_FIRE_SECONDS.get();
                } else if (kind == KIND_FIRE_DRAGON) {
                    fireSec = NarutoConfig.FIRE_DRAGON_FIRE_SECONDS.get();
                } else {
                    fireSec = NarutoConfig.PHOENIX_FIRE_SECONDS.get();
                }
                if (fireSec > 0 && !NinjaEvents.isDebuffImmune(target, now)) {
                    int adjSec = Math.max(1, Math.round(NinjaEvents.adjustNegativeEffectDuration(target, fireSec * 20) / 20.0F));
                    target.setSecondsOnFire(adjSec);
                }
            }
        }

        spawnImpactFeedback(kind);
    }

    private void spawnImpactFeedback(int kind) {
        if (!(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) this.level;
        switch (kind) {
            case KIND_WATER_BALL:
                world.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY(), this.getZ(), 24, 0.7D, 0.5D, 0.7D, 0.1D);
                world.playSound(null, this.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundCategory.PLAYERS, 1.0F, 1.0F);
                break;
            case KIND_WATER_DRAGON:
                world.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY(), this.getZ(), 42, 1.2D, 0.8D, 1.2D, 0.15D);
                world.sendParticles(WATER_DRAGON_PARTICLE, this.getX(), this.getY(), this.getZ(), 28, 1.0D, 0.7D, 1.0D, 0.06D);
                world.playSound(null, this.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundCategory.PLAYERS, 1.2F, 0.75F);
                break;
            case KIND_WIND_BLADE:
                world.sendParticles(WIND_PARTICLE, this.getX(), this.getY(), this.getZ(), 16, 0.35D, 0.35D, 0.35D, 0.05D);
                world.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY(), this.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.0D);
                world.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.9F, 1.6F);
                break;
            case KIND_LIGHTNING_LANCE:
                world.sendParticles(LIGHTNING_GOLD_PARTICLE, this.getX(), this.getY(), this.getZ(), 22, 0.45D, 0.45D, 0.45D, 0.08D);
                world.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.05D);
                world.playSound(null, this.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundCategory.PLAYERS, 0.7F, 1.5F);
                break;
            case KIND_SHURIKEN:
                world.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 12, 0.25D, 0.25D, 0.25D, 0.08D);
                world.playSound(null, this.blockPosition(), SoundEvents.ANVIL_HIT, SoundCategory.PLAYERS, 0.5F, 1.8F);
                break;
            case KIND_FIRE_DRAGON:
                world.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 6, 0.7D, 0.7D, 0.7D, 0.06D);
                world.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 40, 1.1D, 0.9D, 1.1D, 0.12D);
                world.sendParticles(FIRE_DRAGON_PARTICLE, this.getX(), this.getY(), this.getZ(), 24, 1.0D, 0.8D, 1.0D, 0.05D);
                world.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.1F, 0.85F);
                break;
            case KIND_VACUUM_PALM:
                world.sendParticles(VACUUM_PALM_PARTICLE, this.getX(), this.getY(), this.getZ(), 18, 0.45D, 0.45D, 0.45D, 0.06D);
                world.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY(), this.getZ(), 2, 0.25D, 0.25D, 0.25D, 0.0D);
                world.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 1.2F);
                break;
            case KIND_WOOD_LANCE:
                world.sendParticles(WOOD_BARK_PARTICLE, this.getX(), this.getY(), this.getZ(), 16, 0.4D, 0.4D, 0.4D, 0.05D);
                world.sendParticles(WOOD_LEAF_PARTICLE, this.getX(), this.getY(), this.getZ(), 10, 0.35D, 0.35D, 0.35D, 0.04D);
                world.playSound(null, this.blockPosition(), SoundEvents.WOOD_HIT, SoundCategory.PLAYERS, 0.85F, 0.9F);
                break;
            default:
                world.sendParticles(
                    kind == KIND_FIREBALL ? ParticleTypes.EXPLOSION : ParticleTypes.FLAME,
                    this.getX(), this.getY(), this.getZ(),
                    kind == KIND_FIREBALL ? 4 : 16,
                    0.5D, 0.5D, 0.5D,
                    0.05D
                );
                world.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 24, 0.8D, 0.6D, 0.8D, 0.08D);
                world.playSound(
                    null,
                    this.blockPosition(),
                    kind == KIND_FIREBALL ? SoundEvents.GENERIC_EXPLODE : SoundEvents.BLAZE_SHOOT,
                    SoundCategory.PLAYERS,
                    kind == KIND_FIREBALL ? 0.9F : 0.7F,
                    1.0F
                );
                break;
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("JutsuKind", getKind());
        nbt.putFloat("JutsuDamage", this.damage);
        nbt.putFloat("JutsuRadius", this.aoeRadius);
        nbt.putFloat("JutsuMaxDist", this.maxDistance);
        nbt.putBoolean("JutsuPiercing", this.piercing);
        nbt.putBoolean("JutsuHasOrigin", this.hasOrigin);
        nbt.putDouble("JutsuOriginX", this.originX);
        nbt.putDouble("JutsuOriginY", this.originY);
        nbt.putDouble("JutsuOriginZ", this.originZ);
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT nbt) {
        super.readAdditionalSaveData(nbt);
        this.entityData.set(KIND, nbt.getInt("JutsuKind"));
        if (nbt.contains("JutsuDamage")) {
            this.damage = nbt.getFloat("JutsuDamage");
        }
        if (nbt.contains("JutsuRadius")) {
            this.aoeRadius = nbt.getFloat("JutsuRadius");
        }
        this.maxDistance = nbt.getFloat("JutsuMaxDist");
        this.piercing = nbt.getBoolean("JutsuPiercing");
        this.hasOrigin = nbt.getBoolean("JutsuHasOrigin");
        this.originX = nbt.getDouble("JutsuOriginX");
        this.originY = nbt.getDouble("JutsuOriginY");
        this.originZ = nbt.getDouble("JutsuOriginZ");
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
