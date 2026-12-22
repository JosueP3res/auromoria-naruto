package com.auromoria.naruto.event;

import com.auromoria.naruto.AuromoriaNarutoMod;
import com.auromoria.naruto.compat.CustomNpcCompat;
import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.ElementalDamageSource;
import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.NinjaDataCapability;
import com.auromoria.naruto.core.NinjaElement;
import com.auromoria.naruto.core.NinjaFormulas;
import com.auromoria.naruto.core.NinjaStat;
import com.auromoria.naruto.core.NinjaStatApplier;
import com.auromoria.naruto.core.npc.NpcElementCapability;
import com.auromoria.naruto.core.passive.PassiveRegistry;
import com.auromoria.naruto.core.skill.SkillRegistry;
import com.auromoria.naruto.entity.JutsuProjectileEntity;
import com.auromoria.naruto.network.ModNetwork;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Food;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.EffectType;
import net.minecraft.potion.Effects;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = AuromoriaNarutoMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class NinjaEvents {
    private static final RedstoneParticleData CHAKRA_PARTICLE = new RedstoneParticleData(0.18F, 0.78F, 1.0F, 0.9F);
    private static final String NBT_WEAKNESS_LEVEL = "auromoria_weakness_lvl";
    private static final String NBT_WEAKNESS_UNTIL = "auromoria_weakness_until";
    private static final String NBT_NIN_SUPPRESS_PCT = "auromoria_nin_suppress_pct";
    private static final String NBT_NIN_SUPPRESS_UNTIL = "auromoria_nin_suppress_until";
    private static final String NBT_TENKETSU_HITS = "auromoria_tenketsu_hits";
    private static final String NBT_TENKETSU_LAST_HIT = "auromoria_tenketsu_last_hit";
    private static final String NBT_TENKETSU_SEALED_UNTIL = "auromoria_tenketsu_sealed_until";
    private static final String NBT_TENKETSU_IMMUNE_UNTIL = "auromoria_tenketsu_immune_until";
    private static final String NBT_SENJU_REGEN_UNTIL = "auromoria_senju_regen_until";
    private static final String NBT_SENJU_REGEN_PCT_SEC = "auromoria_senju_regen_pct_sec";
    private static final String NBT_SENJU_RES_UNTIL = "auromoria_senju_res_until";
    private static final String NBT_SENJU_RES_PCT = "auromoria_senju_res_pct";
    private static final String NBT_DEBUFF_IMMUNE_UNTIL = "auromoria_debuff_immune_until";
    private static final String NBT_GENJUTSU_IMMUNE_UNTIL = "auromoria_genjutsu_immune_until";
    private static final String NBT_SEALING_PALM_IMMUNE_UNTIL = "auromoria_sealing_palm_immune_until";
    private static final String NBT_CHAKRA_REGEN_BLOCK_UNTIL = "auromoria_ck_regen_block_until";
    private static final String NBT_TENKETSU_MARK_UNTIL = "auromoria_tenketsu_mark_until";
    private static final String NBT_TENKETSU_MARK_OWNER = "auromoria_tenketsu_mark_owner";
    private static final String NBT_CONTAINMENT_SEAL_UNTIL = "auromoria_containment_seal_until";
    private static final String NBT_CONTAINMENT_IMMUNE_UNTIL = "auromoria_containment_immune_until";
    private static final String NBT_ANCHOR_UNTIL = "auromoria_anchor_until";
    private static final String NBT_ANCHOR_X = "auromoria_anchor_x";
    private static final String NBT_ANCHOR_Y = "auromoria_anchor_y";
    private static final String NBT_ANCHOR_Z = "auromoria_anchor_z";
    private static final String NBT_ANCHOR_NEXT_PULL = "auromoria_anchor_next_pull";
    private static final String NBT_CUSTOM_SLOW_FRAC = "auromoria_custom_slow_frac";
    private static final String NBT_CUSTOM_SLOW_UNTIL = "auromoria_custom_slow_until";
    private static final String NBT_MOKUTON_ROOT_UNTIL = "auromoria_mokuton_root_until";
    private static final String NBT_MOKUTON_IMMUNE_UNTIL = "auromoria_mokuton_immune_until";
    private static final String NBT_POSITIVE_EXTENDED_GUARD = "auromoria_positive_extended_guard";
    private static final BlockParticleData STONE_PARTICLE = new BlockParticleData(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState());
    private static final RedstoneParticleData WOOD_BARK_PARTICLE = new RedstoneParticleData(0.45F, 0.28F, 0.14F, 1.15F);
    private static final RedstoneParticleData WOOD_LEAF_PARTICLE = new RedstoneParticleData(0.24F, 0.72F, 0.34F, 1.15F);
    private static Field effectDurationField;
    private static final ThreadLocal<Integer> SKILL_DAMAGE_SCOPE_DEPTH = ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<Integer> MOD_HEAL_SCOPE_DEPTH = ThreadLocal.withInitial(() -> 0);

    private NinjaEvents() {
    }

    public static void healFromMod(PlayerEntity player, float amount) {
        if (player == null || amount <= 0.0F) {
            return;
        }
        MOD_HEAL_SCOPE_DEPTH.set(MOD_HEAL_SCOPE_DEPTH.get() + 1);
        try {
            player.heal(amount);
        } finally {
            int next = Math.max(0, MOD_HEAL_SCOPE_DEPTH.get() - 1);
            if (next == 0) {
                MOD_HEAL_SCOPE_DEPTH.remove();
            } else {
                MOD_HEAL_SCOPE_DEPTH.set(next);
            }
        }
    }

    private static boolean isInsideModHealScope() {
        return MOD_HEAL_SCOPE_DEPTH.get() > 0;
    }

    public static void enterSkillDamageScope() {
        SKILL_DAMAGE_SCOPE_DEPTH.set(SKILL_DAMAGE_SCOPE_DEPTH.get() + 1);
    }

    public static void exitSkillDamageScope() {
        int next = Math.max(0, SKILL_DAMAGE_SCOPE_DEPTH.get() - 1);
        if (next == 0) {
            SKILL_DAMAGE_SCOPE_DEPTH.remove();
        } else {
            SKILL_DAMAGE_SCOPE_DEPTH.set(next);
        }
    }

    private static boolean isInsideSkillDamageScope() {
        return SKILL_DAMAGE_SCOPE_DEPTH.get() > 0;
    }

    public static int adjustControlDuration(Entity attacker, int baseTicks) {
        if (baseTicks <= 0 || !(attacker instanceof PlayerEntity)) {
            return baseTicks;
        }
        boolean hasImprovedSeals = NinjaDataCapability.get((PlayerEntity) attacker)
            .map(data -> data.hasPassive(PassiveRegistry.UZUMAKI_SELOS_APRIMORADOS))
            .orElse(false);
        if (!hasImprovedSeals) {
            return baseTicks;
        }
        float bonusPct = NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.UZUMAKI_SELOS_APRIMORADOS_DURATION_BONUS_PERCENT.get().floatValue()
            : 20.0F;
        return NinjaFormulas.calculateExtendedControlDurationTicks(baseTicks, true, bonusPct);
    }

    public static void applyScaledPush(LivingEntity target, double dx, double dy, double dz) {
        if (target == null) {
            return;
        }
        double scale = 1.0D;
        if (target instanceof PlayerEntity) {
            double totalKbRes = NinjaDataCapability.get((PlayerEntity) target).map(data -> {
                double res = 0.0D;
                if (data.hasPassive(PassiveRegistry.UZUMAKI_VONTADE_INABALAVEL)) {
                    res += NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UZUMAKI_VONTADE_KNOCKBACK_RES.get() : 0.50D;
                }
                if (data.hasPassive(PassiveRegistry.SENJU_RAIZES_PROFUNDAS)) {
                    res += NarutoConfig.SPEC.isLoaded() ? NarutoConfig.SENJU_RAIZES_PROFUNDAS_KNOCKBACK_RES.get() : 0.40D;
                }
                return Math.min(0.90D, Math.max(0.0D, res));
            }).orElse(0.0D);
            scale = Math.max(0.10D, 1.0D - totalKbRes);
        }
        target.push(dx * scale, dy * scale, dz * scale);
        target.hurtMarked = true;
    }

    public static double adjustAreaRadius(Entity caster, double baseRadius) {
        if (baseRadius <= 0.0D || !(caster instanceof PlayerEntity)) {
            return Math.max(0.0D, baseRadius);
        }
        boolean hasDeepRoots = NinjaDataCapability.get((PlayerEntity) caster)
            .map(data -> data.hasPassive(PassiveRegistry.SENJU_RAIZES_PROFUNDAS))
            .orElse(false);
        if (!hasDeepRoots) {
            return baseRadius;
        }
        double bonusPct = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.SENJU_RAIZES_PROFUNDAS_AOE_BONUS_PERCENT.get() : 15.0D;
        double maxBonus = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.SENJU_RAIZES_PROFUNDAS_AOE_MAX_BONUS_BLOCKS.get() : 1.5D;
        return NinjaFormulas.calculateExpandedAreaRadius(baseRadius, true, bonusPct, maxBonus);
    }

    public static int adjustPositiveEffectDuration(LivingEntity target, int baseTicks) {
        if (baseTicks <= 0 || !(target instanceof PlayerEntity)) {
            return baseTicks;
        }
        boolean hasSereneMind = NinjaDataCapability.get((PlayerEntity) target)
            .map(data -> data.hasPassive(PassiveRegistry.SENJU_MENTE_SERENA))
            .orElse(false);
        if (!hasSereneMind) {
            return baseTicks;
        }
        float bonusPct = NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.SENJU_MENTE_SERENA_POSITIVE_BONUS_PERCENT.get().floatValue()
            : 25.0F;
        return NinjaFormulas.calculateExtendedPositiveDurationTicks(baseTicks, true, bonusPct);
    }

    public static boolean isMokutonRootImmune(LivingEntity target, long gameTime) {
        if (target == null) {
            return false;
        }
        return target.getPersistentData().getLong(NBT_MOKUTON_IMMUNE_UNTIL) > gameTime;
    }

    public static void applyMokutonRoot(LivingEntity target, int rootTicks, int slowTicks, float slowPct, int postImmunityTicks) {
        if (target == null || target.level.isClientSide) {
            return;
        }
        long now = target.level.getGameTime();
        int effRoot = adjustNegativeEffectDuration(target, Math.max(1, rootTicks));
        int effSlow = adjustNegativeEffectDuration(target, Math.max(effRoot, slowTicks));
        long rootEnd = now + effRoot;
        long effectEnd = now + Math.max(effRoot, effSlow);
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        tag.putLong(NBT_MOKUTON_ROOT_UNTIL, Math.max(tag.getLong(NBT_MOKUTON_ROOT_UNTIL), rootEnd));
        NinjaStatApplier.applyMokutonRoot(target, true);
        if (slowTicks > 0 && slowPct > 0.0F) {
            applyCustomSlow(target, slowPct, effSlow);
        }
        if (postImmunityTicks > 0) {
            tag.putLong(NBT_MOKUTON_IMMUNE_UNTIL, Math.max(tag.getLong(NBT_MOKUTON_IMMUNE_UNTIL), effectEnd + postImmunityTicks));
        }
    }

    public static boolean isContainmentSealed(LivingEntity target, long gameTime) {
        if (target == null) {
            return false;
        }
        return target.getPersistentData().getLong(NBT_CONTAINMENT_SEAL_UNTIL) > gameTime;
    }

    public static double getRemainingContainmentSeconds(LivingEntity target, long gameTime) {
        if (target == null) {
            return 0.0D;
        }
        long until = target.getPersistentData().getLong(NBT_CONTAINMENT_SEAL_UNTIL);
        return until > gameTime ? (until - gameTime) / 20.0D : 0.0D;
    }

    public static boolean isContainmentImmune(LivingEntity target, long gameTime) {
        if (target == null) {
            return false;
        }
        return target.getPersistentData().getLong(NBT_CONTAINMENT_IMMUNE_UNTIL) > gameTime;
    }

    public static void applyContainmentSeal(LivingEntity target, int durationTicks, int postImmunityTicks) {
        if (target == null || target.level.isClientSide || durationTicks <= 0) {
            return;
        }
        long now = target.level.getGameTime();
        long sealEnd = now + durationTicks;
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        tag.putLong(NBT_CONTAINMENT_SEAL_UNTIL, Math.max(tag.getLong(NBT_CONTAINMENT_SEAL_UNTIL), sealEnd));
        if (postImmunityTicks > 0) {
            tag.putLong(NBT_CONTAINMENT_IMMUNE_UNTIL, Math.max(tag.getLong(NBT_CONTAINMENT_IMMUNE_UNTIL), sealEnd + postImmunityTicks));
        }
    }

    public static void applyAnchorLeash(LivingEntity target, int durationTicks) {
        if (target == null || target.level.isClientSide || durationTicks <= 0) {
            return;
        }
        long now = target.level.getGameTime();
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        tag.putLong(NBT_ANCHOR_UNTIL, Math.max(tag.getLong(NBT_ANCHOR_UNTIL), now + durationTicks));
        tag.putDouble(NBT_ANCHOR_X, target.getX());
        tag.putDouble(NBT_ANCHOR_Y, target.getY());
        tag.putDouble(NBT_ANCHOR_Z, target.getZ());
        tag.putLong(NBT_ANCHOR_NEXT_PULL, 0L);
    }

    public static int adjustNegativeEffectDuration(LivingEntity target, int durationTicks) {
        if (target == null || durationTicks <= 0 || !(target instanceof PlayerEntity)) {
            return durationTicks;
        }
        float totalRedPct = NinjaDataCapability.get((PlayerEntity) target).map(data -> {
            boolean hasCalmMind = data.hasPassive(PassiveRegistry.MENTE_CALMA);
            boolean hasSereneMind = data.hasPassive(PassiveRegistry.SENJU_MENTE_SERENA);
            float calmPct = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.MENTE_CALMA_DEBUFF_REDUCTION_PERCENT.get().floatValue() : 25.0F;
            float serenePct = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.SENJU_MENTE_SERENA_DEBUFF_REDUCTION_PERCENT.get().floatValue() : 20.0F;
            float maxCap = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.MAX_DEBUFF_DURATION_REDUCTION_PERCENT.get().floatValue() : 50.0F;
            return NinjaFormulas.calculateCombinedDebuffReductionPercent(hasCalmMind, calmPct, hasSereneMind, serenePct, maxCap);
        }).orElse(0.0F);
        if (totalRedPct <= 0.0F) {
            return durationTicks;
        }
        float maxCap = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.MAX_DEBUFF_DURATION_REDUCTION_PERCENT.get().floatValue() : 50.0F;
        return NinjaFormulas.calculateCombinedReducedDebuffDurationTicks(durationTicks, totalRedPct, maxCap);
    }

    private static void shrinkEffectDurationInPlace(EffectInstance inst, int newDuration) {
        try {
            if (effectDurationField == null) {
                effectDurationField = ObfuscationReflectionHelper.findField(EffectInstance.class, "field_76460_b");
                effectDurationField.setAccessible(true);
            }
            effectDurationField.setInt(inst, Math.max(1, newDuration));
        } catch (Exception ignored) {
            // Ignora com segurança caso o runtime não exponha o campo
        }
    }

    public static void grantDebuffImmunity(LivingEntity target, int durationTicks) {
        if (target == null || target.level.isClientSide || durationTicks <= 0) {
            return;
        }
        long until = target.level.getGameTime() + durationTicks;
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        tag.putLong(NBT_DEBUFF_IMMUNE_UNTIL, Math.max(tag.getLong(NBT_DEBUFF_IMMUNE_UNTIL), until));
    }

    public static boolean isDebuffImmune(LivingEntity target, long gameTime) {
        if (target == null) {
            return false;
        }
        return target.getPersistentData().getLong(NBT_DEBUFF_IMMUNE_UNTIL) > gameTime;
    }

    public static void grantGenjutsuImmunity(LivingEntity target, int durationTicks) {
        if (target == null || target.level.isClientSide || durationTicks <= 0) {
            return;
        }
        long until = target.level.getGameTime() + durationTicks;
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        tag.putLong(NBT_GENJUTSU_IMMUNE_UNTIL, Math.max(tag.getLong(NBT_GENJUTSU_IMMUNE_UNTIL), until));
    }

    public static boolean isGenjutsuImmune(LivingEntity target, long gameTime) {
        if (target == null) {
            return false;
        }
        return target.getPersistentData().getLong(NBT_GENJUTSU_IMMUNE_UNTIL) > gameTime;
    }

    public static boolean isSealingPalmImmune(LivingEntity target, long gameTime) {
        if (target == null) {
            return false;
        }
        return target.getPersistentData().getLong(NBT_SEALING_PALM_IMMUNE_UNTIL) > gameTime;
    }

    public static boolean isChakraRegenBlocked(LivingEntity target, long gameTime) {
        if (target == null) {
            return false;
        }
        return target.getPersistentData().getLong(NBT_CHAKRA_REGEN_BLOCK_UNTIL) > gameTime;
    }

    public static void applyChakraRegenBlockAndImmunity(LivingEntity target, int regenBlockTicks, int postEffectImmunityTicks) {
        if (target == null || target.level.isClientSide) {
            return;
        }
        long now = target.level.getGameTime();
        long blockEnd = now + Math.max(0, regenBlockTicks);
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        if (regenBlockTicks > 0) {
            tag.putLong(NBT_CHAKRA_REGEN_BLOCK_UNTIL, Math.max(tag.getLong(NBT_CHAKRA_REGEN_BLOCK_UNTIL), blockEnd));
        }
        if (postEffectImmunityTicks > 0) {
            tag.putLong(NBT_SEALING_PALM_IMMUNE_UNTIL, Math.max(tag.getLong(NBT_SEALING_PALM_IMMUNE_UNTIL), blockEnd + postEffectImmunityTicks));
        }
    }

    public static void applyTenketsuMark(LivingEntity target, java.util.UUID ownerUuid, int durationTicks) {
        if (target == null || ownerUuid == null || target.level.isClientSide || durationTicks <= 0) {
            return;
        }
        long now = target.level.getGameTime();
        if (isDebuffImmune(target, now)) {
            return;
        }
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        tag.putLong(NBT_TENKETSU_MARK_UNTIL, Math.max(tag.getLong(NBT_TENKETSU_MARK_UNTIL), now + durationTicks));
        tag.putUUID(NBT_TENKETSU_MARK_OWNER, ownerUuid);
    }

    public static void pushKaitenNeighbors(ServerPlayerEntity caster, ServerWorld world) {
        double radius = NarutoConfig.KAITEN_RADIUS.get();
        double pushBlocks = NarutoConfig.KAITEN_PUSH_BLOCKS.get();
        double pushStrength = Math.max(0.2D, pushBlocks * 0.45D);
        net.minecraft.util.math.AxisAlignedBB area = caster.getBoundingBox().inflate(radius);
        List<LivingEntity> neighbors = world.getEntitiesOfClass(LivingEntity.class, area);
        for (LivingEntity target : neighbors) {
            if (target == caster || !target.isAlive() || target.distanceTo(caster) > radius) {
                continue;
            }
            if (target instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
                continue;
            }
            Vector3d push = target.position().subtract(caster.position());
            Vector3d horiz = new Vector3d(push.x, 0.0D, push.z);
            if (horiz.lengthSqr() < 0.001D) {
                Vector3d look = caster.getLookAngle();
                horiz = new Vector3d(look.x, 0.0D, look.z);
            }
            if (horiz.lengthSqr() > 0.001D) {
                horiz = horiz.normalize();
                applyScaledPush(target, horiz.x * pushStrength, 0.35D, horiz.z * pushStrength);
            }
        }
    }

    public static void execute64PalmasStrike(ServerPlayerEntity attacker, INinjaData data, LivingEntity explicitTarget, long now) {
        if (attacker == null || data == null || attacker.level.isClientSide) {
            return;
        }
        LivingEntity target = explicitTarget;
        double range = NarutoConfig.PALMAS_64_RANGE.get();
        if (target == null || !target.isAlive() || target.distanceTo(attacker) > range + 1.0D) {
            net.minecraft.util.math.AxisAlignedBB area = attacker.getBoundingBox().inflate(range);
            List<LivingEntity> list = attacker.level.getEntitiesOfClass(LivingEntity.class, area);
            double bestDist = Double.MAX_VALUE;
            for (LivingEntity cand : list) {
                if (cand == attacker || !cand.isAlive() || (cand instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get())) {
                    continue;
                }
                double d = cand.distanceTo(attacker);
                if (d <= range && d < bestDist) {
                    bestDist = d;
                    target = cand;
                }
            }
        }
        if (target == null || !target.isAlive()) {
            return;
        }
        if (target instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
            return;
        }

        double baseAttrDmg = attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
        double hitFraction = NarutoConfig.PALMAS_64_MELEE_HIT_PERCENT.get() / 100.0D;
        float strikeDamage = (float) (baseAttrDmg * data.getMeleeDamageMultiplier() * hitFraction);
        float weakPct = getActiveProportionalWeaknessPercent(attacker, now);
        if (weakPct > 0.0F) {
            strikeDamage = NinjaFormulas.applyProportionalWeakness(
                strikeDamage, weakPct, NarutoConfig.MIN_MELEE_DAMAGE_FLOOR.get().floatValue()
            );
        }

        target.invulnerableTime = Math.min(target.invulnerableTime, 10);
        DamageSource source = new ElementalDamageSource("auromoria_palmas_64", attacker, attacker, NinjaElement.FISICO);
        if (!target.hurt(source, strikeDamage)) {
            return;
        }

        float drainPct = NarutoConfig.PALMAS_64_CHAKRA_DRAIN_PERCENT.get().floatValue();
        if (drainPct > 0.0F && target instanceof ServerPlayerEntity) {
            ServerPlayerEntity victimPlayer = (ServerPlayerEntity) target;
            NinjaDataCapability.get(victimPlayer).ifPresent(vData -> {
                vData.addChakra(-(vData.getMaxChakra() * (drainPct / 100.0F)));
                ModNetwork.syncChakra(victimPlayer, vData);
            });
        }

        if (attacker.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) attacker.level;
            RedstoneParticleData palmSpark = new RedstoneParticleData(0.45F, 0.88F, 1.00F, 1.1F);
            world.sendParticles(palmSpark, target.getX(), target.getY() + 1.0D, target.getZ(), 14, 0.35D, 0.45D, 0.35D, 0.05D);
            world.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundCategory.PLAYERS, 0.8F, 1.6F);
        }
    }

    public static void tryTriggerAwakenedBlood(ServerPlayerEntity player, INinjaData data, long now) {
        if (player == null || data == null || player.level.isClientSide) {
            return;
        }
        if (!data.hasPassive(PassiveRegistry.UCHIHA_SANGUE_DESPERTO)
            || data.isAwakenedBloodActive(now)
            || !data.canTriggerAwakenedBlood(now)) {
            return;
        }
        float thresholdPct = NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.UCHIHA_SANGUE_DESPERTO_HP_THRESHOLD_PERCENT.get().floatValue()
            : 35.0F;
        if (player.getHealth() > 0.0F && player.getHealth() < player.getMaxHealth() * (thresholdPct / 100.0F)) {
            triggerAwakenedBloodWithFeedback(player, data, now);
        }
    }

    private static void triggerAwakenedBloodWithFeedback(ServerPlayerEntity player, INinjaData data, long now) {
        double durSec = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UCHIHA_SANGUE_DESPERTO_DURATION_SEC.get() : 6.0D;
        double cdSec = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UCHIHA_SANGUE_DESPERTO_COOLDOWN_SEC.get() : 90.0D;
        long durTicks = Math.max(10L, Math.round(durSec * 20.0D));
        long cdTicks = Math.max(20L, Math.round(cdSec * 20.0D));
        data.triggerAwakenedBlood(now, durTicks, cdTicks);
        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            RedstoneParticleData crimson = new RedstoneParticleData(0.90F, 0.10F, 0.15F, 1.2F);
            world.sendParticles(crimson, player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.5D, 0.6D, 0.5D, 0.06D);
            world.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundCategory.PLAYERS, 0.9F, 1.3F);
        }
        player.displayClientMessage(
            new StringTextComponent("Sangue Desperto ativado (+12% Ninjutsu por 6s)!").withStyle(TextFormatting.DARK_RED, TextFormatting.BOLD),
            true
        );
    }

    public static void applyCustomSlow(LivingEntity target, float reductionPercent, int durationTicks) {
        if (target == null || target.level.isClientSide || durationTicks <= 0 || reductionPercent <= 0.0F) {
            return;
        }
        long now = target.level.getGameTime();
        if (isDebuffImmune(target, now)) {
            return;
        }
        int effectiveTicks = adjustNegativeEffectDuration(target, durationTicks);
        double frac = Math.max(0.0D, Math.min(0.90D, reductionPercent / 100.0D));
        long until = now + effectiveTicks;
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        long prevUntil = tag.getLong(NBT_CUSTOM_SLOW_UNTIL);
        double prevFrac = prevUntil > now ? tag.getDouble(NBT_CUSTOM_SLOW_FRAC) : 0.0D;
        double applied = Math.max(prevFrac, frac);
        tag.putDouble(NBT_CUSTOM_SLOW_FRAC, applied);
        tag.putLong(NBT_CUSTOM_SLOW_UNTIL, Math.max(prevUntil, until));
        NinjaStatApplier.applyCustomTargetSlow(target, applied);
    }

    public static void clearAllNegativeEffects(ServerPlayerEntity player) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        player.clearFire();
        List<Effect> toRemove = new ArrayList<>();
        for (EffectInstance inst : player.getActiveEffects()) {
            if (inst.getEffect().getCategory() == EffectType.HARMFUL) {
                toRemove.add(inst.getEffect());
            }
        }
        for (Effect eff : toRemove) {
            player.removeEffect(eff);
        }
        net.minecraft.nbt.CompoundNBT tag = player.getPersistentData();
        tag.remove(NBT_WEAKNESS_LEVEL);
        tag.remove(NBT_WEAKNESS_UNTIL);
        tag.remove(NBT_NIN_SUPPRESS_PCT);
        tag.remove(NBT_NIN_SUPPRESS_UNTIL);
        tag.remove(NBT_CUSTOM_SLOW_FRAC);
        tag.remove(NBT_CUSTOM_SLOW_UNTIL);
        tag.remove(NBT_TENKETSU_HITS);
        tag.remove(NBT_TENKETSU_SEALED_UNTIL);
        tag.remove(NBT_CHAKRA_REGEN_BLOCK_UNTIL);
        tag.remove(NBT_CONTAINMENT_SEAL_UNTIL);
        tag.remove(NBT_ANCHOR_UNTIL);
        tag.remove(NBT_MOKUTON_ROOT_UNTIL);
        NinjaStatApplier.applyCustomTargetSlow(player, 0.0D);
        NinjaStatApplier.applyMokutonRoot(player, false);
    }

    public static void applyProportionalWeakness(LivingEntity target, int level, int durationTicks) {
        if (target == null || target.level.isClientSide || durationTicks <= 0 || level <= 0) {
            return;
        }
        long now = target.level.getGameTime();
        if (isDebuffImmune(target, now)) {
            return;
        }
        int effectiveTicks = adjustNegativeEffectDuration(target, durationTicks);
        long until = now + effectiveTicks;
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        long prevUntil = tag.getLong(NBT_WEAKNESS_UNTIL);
        int prevLvl = prevUntil > now ? tag.getInt(NBT_WEAKNESS_LEVEL) : 0;
        tag.putInt(NBT_WEAKNESS_LEVEL, Math.max(prevLvl, level));
        tag.putLong(NBT_WEAKNESS_UNTIL, Math.max(prevUntil, until));
    }

    public static float getActiveProportionalWeaknessPercent(LivingEntity attacker, long gameTime) {
        if (attacker == null) {
            return 0.0F;
        }
        net.minecraft.nbt.CompoundNBT tag = attacker.getPersistentData();
        long until = tag.getLong(NBT_WEAKNESS_UNTIL);
        if (until <= gameTime) {
            return 0.0F;
        }
        int lvl = tag.getInt(NBT_WEAKNESS_LEVEL);
        if (lvl >= 2) {
            return NarutoConfig.WEAKNESS_LEVEL2_REDUCTION_PERCENT.get().floatValue();
        }
        if (lvl == 1) {
            return NarutoConfig.WEAKNESS_LEVEL1_REDUCTION_PERCENT.get().floatValue();
        }
        return 0.0F;
    }

    public static void applyNinjutsuSuppression(LivingEntity target, float reductionPercent, int durationTicks) {
        if (target == null || target.level.isClientSide || durationTicks <= 0 || reductionPercent <= 0.0F) {
            return;
        }
        long now = target.level.getGameTime();
        if (isDebuffImmune(target, now)) {
            return;
        }
        int effectiveTicks = adjustNegativeEffectDuration(target, durationTicks);
        long until = now + effectiveTicks;
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        long prevUntil = tag.getLong(NBT_NIN_SUPPRESS_UNTIL);
        float prevPct = prevUntil > now ? tag.getFloat(NBT_NIN_SUPPRESS_PCT) : 0.0F;
        tag.putFloat(NBT_NIN_SUPPRESS_PCT, Math.max(prevPct, reductionPercent));
        tag.putLong(NBT_NIN_SUPPRESS_UNTIL, Math.max(prevUntil, until));
    }

    public static float getActiveNinjutsuSuppressionPercent(LivingEntity attacker, long gameTime) {
        if (attacker == null) {
            return 0.0F;
        }
        net.minecraft.nbt.CompoundNBT tag = attacker.getPersistentData();
        long until = tag.getLong(NBT_NIN_SUPPRESS_UNTIL);
        if (until <= gameTime) {
            return 0.0F;
        }
        return tag.getFloat(NBT_NIN_SUPPRESS_PCT);
    }

    public static boolean isTenketsuSealed(LivingEntity target, long gameTime) {
        if (target == null) {
            return false;
        }
        return target.getPersistentData().getLong(NBT_TENKETSU_SEALED_UNTIL) > gameTime;
    }

    public static double getRemainingTenketsuSealSeconds(LivingEntity target, long gameTime) {
        if (target == null) {
            return 0.0D;
        }
        long until = target.getPersistentData().getLong(NBT_TENKETSU_SEALED_UNTIL);
        return until > gameTime ? (until - gameTime) / 20.0D : 0.0D;
    }

    public static void applySenjuVitalityBuffs(LivingEntity target, int durationTicks, float regenPercentPerSec, float damageReductionPercent) {
        if (target == null || target.level.isClientSide || durationTicks <= 0) {
            return;
        }
        long now = target.level.getGameTime();
        long until = now + durationTicks;
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        if (regenPercentPerSec > 0.0F) {
            tag.putFloat(NBT_SENJU_REGEN_PCT_SEC, regenPercentPerSec);
            tag.putLong(NBT_SENJU_REGEN_UNTIL, Math.max(tag.getLong(NBT_SENJU_REGEN_UNTIL), until));
        }
        if (damageReductionPercent > 0.0F) {
            tag.putFloat(NBT_SENJU_RES_PCT, damageReductionPercent);
            tag.putLong(NBT_SENJU_RES_UNTIL, Math.max(tag.getLong(NBT_SENJU_RES_UNTIL), until));
        }
    }

    public static float getActiveSenjuDamageReductionPercent(LivingEntity target, long gameTime) {
        if (target == null) {
            return 0.0F;
        }
        net.minecraft.nbt.CompoundNBT tag = target.getPersistentData();
        return tag.getLong(NBT_SENJU_RES_UNTIL) > gameTime ? tag.getFloat(NBT_SENJU_RES_PCT) : 0.0F;
    }

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof PlayerEntity) {
            NinjaDataCapability.Provider provider = new NinjaDataCapability.Provider();
            event.addCapability(NinjaDataCapability.ID, provider);
            event.addListener(provider::invalidate);
        } else if (CustomNpcCompat.isCustomNpc(event.getObject())) {
            NpcElementCapability.Provider provider = new NpcElementCapability.Provider();
            event.addCapability(NpcElementCapability.ID, provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        PlayerEntity original = event.getOriginal();
        PlayerEntity clone = event.getPlayer();

        NinjaDataCapability.get(original).ifPresent(oldData ->
            NinjaDataCapability.get(clone).ifPresent(newData -> {
                if (!event.isWasDeath() || NarutoConfig.KEEP_PROGRESS_ON_DEATH.get()) {
                    newData.copyFrom(oldData);
                } else {
                    newData.setClan(oldData.getClan());
                    newData.setHasChosenClan(oldData.hasChosenClan());
                    newData.setStarterTpGranted(oldData.isStarterTpGranted());
                }
                newData.setChargingChakra(false);
                if (event.isWasDeath() && !NarutoConfig.KEEP_PROGRESS_ON_DEATH.get()) {
                    newData.setSharinganActive(false);
                    newData.setByakuganActive(false);
                }
                newData.setRasenganExpireTick(0L);
                newData.setStoneArmorActive(false);
                newData.setShunshinExpireTick(0L);
                newData.setChakraMirrorExpireTick(0L);
                newData.setAshuraModeActive(false);
                newData.clearMokutonShield();
                newData.clearWoodForest();
                newData.resetConsecutiveCastTracker();
                newData.resetCombatPassiveTimers();
                newData.clearItemStatBonuses();
                newData.clearItemStaminaBonus();
                newData.resetStaminaTimers();
                if (event.isWasDeath()) {
                    newData.setCurrentChakra(newData.getMaxChakra());
                    newData.refillStamina();
                }
            })
        );
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        NinjaDataCapability.get(event.getPlayer()).ifPresent(data -> {
            data.setChargingChakra(false);
            data.setRasenganExpireTick(0L);
            data.setStoneArmorActive(false);
            data.setShunshinExpireTick(0L);
            data.setChakraMirrorExpireTick(0L);
            data.setAshuraModeActive(false);
            data.clearMokutonShield();
            data.clearWoodForest();
            data.resetConsecutiveCastTracker();
            data.resetCombatPassiveTimers();
            data.clearItemStatBonuses();
            data.clearItemStaminaBonus();
            data.resetStaminaTimers();
            data.ensureStaminaInitialized();
            if (!data.isStarterTpGranted()) {
                int starter = NarutoConfig.STARTING_TP.get();
                if (starter > 0) {
                    data.addTpPoints(starter);
                }
                data.setStarterTpGranted(true);
            }
        });
        syncAndApply(event.getPlayer());
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        NinjaDataCapability.get(event.getPlayer()).ifPresent(data -> {
            data.setChargingChakra(false);
            data.setRasenganExpireTick(0L);
            data.setStoneArmorActive(false);
            data.setShunshinExpireTick(0L);
            data.setChakraMirrorExpireTick(0L);
            data.setAshuraModeActive(false);
            data.clearMokutonShield();
            data.clearWoodForest();
            data.resetConsecutiveCastTracker();
            data.resetCombatPassiveTimers();
            data.clearItemStatBonuses();
            data.clearItemStaminaBonus();
            data.resetStaminaTimers();
            NinjaStatApplier.apply(event.getPlayer(), data);
            NinjaStatApplier.applyChargingModifier(event.getPlayer(), false);
            NinjaStatApplier.applyStoneArmorModifier(event.getPlayer(), false);
            NinjaStatApplier.applyKaitenVulnerabilitySlow(event.getPlayer(), false);
            NinjaStatApplier.applyPalmasRoot(event.getPlayer(), false);
            NinjaStatApplier.applyGentleStepSpeed(event.getPlayer(), false);
            NinjaStatApplier.applyAshuraModeSlow(event.getPlayer(), false);
        });
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        NinjaDataCapability.get(event.getPlayer()).ifPresent(data -> {
            data.setChargingChakra(false);
            data.setRasenganExpireTick(0L);
            data.setStoneArmorActive(false);
            data.setShunshinExpireTick(0L);
            data.setChakraMirrorExpireTick(0L);
            data.setAshuraModeActive(false);
            data.clearMokutonShield();
            data.clearWoodForest();
            data.resetConsecutiveCastTracker();
            data.resetCombatPassiveTimers();
            data.clearItemStatBonuses();
            data.clearItemStaminaBonus();
            data.resetStaminaTimers();
        });
        syncAndApply(event.getPlayer());
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        NinjaDataCapability.get(event.getPlayer()).ifPresent(data -> data.setChargingChakra(false));
        syncAndApply(event.getPlayer());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide) {
            return;
        }
        if (!(event.player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.player;
        if (!player.isAlive()) {
            return;
        }

        long now = player.level.getGameTime();
        NinjaDataCapability.get(player).ifPresent(data -> {
            boolean chakraChanged = false;
            boolean skillStateChanged = false;
            boolean sealed = isTenketsuSealed(player, now);

            // Sharingan e Byakugan são alternados manualmente via [G] e nunca desativam automaticamente.
            if (data.getSharinganExpireTick() > 0L) {
                data.setSharinganExpireTick(0L);
            }

            // Expiração de Armadura de Pedra e Shunshin
            if (data.isStoneArmorActive()) {
                if (now >= data.getStoneArmorExpireTick()) {
                    data.setStoneArmorActive(false);
                    NinjaStatApplier.applyStoneArmorModifier(player, false);
                    skillStateChanged = true;
                    player.displayClientMessage(
                        new StringTextComponent("Doton: Armadura de Pedra encerrada.").withStyle(TextFormatting.GRAY),
                        true
                    );
                } else if (player.tickCount % 5 == 0 && player.level instanceof ServerWorld) {
                    ((ServerWorld) player.level).sendParticles(
                        STONE_PARTICLE,
                        player.getX(),
                        player.getY() + 0.9D,
                        player.getZ(),
                        4, 0.35D, 0.45D, 0.35D, 0.02D
                    );
                }
            }
            if (data.getShunshinExpireTick() > 0L && now >= data.getShunshinExpireTick()) {
                data.setShunshinExpireTick(0L);
                skillStateChanged = true;
            }
            if (data.getChakraMirrorExpireTick() > 0L) {
                if (now >= data.getChakraMirrorExpireTick()) {
                    data.setChakraMirrorExpireTick(0L);
                    skillStateChanged = true;
                } else if (player.tickCount % 4 == 0 && player.level instanceof ServerWorld) {
                    RedstoneParticleData mirrorCrimson = new RedstoneParticleData(0.95F, 0.20F, 0.45F, 1.0F);
                    ((ServerWorld) player.level).sendParticles(
                        mirrorCrimson, player.getX(), player.getY() + 1.0D, player.getZ(), 4, 0.4D, 0.5D, 0.4D, 0.01D
                    );
                }
            }

            // Kaiten: imunidade com empurrão seguido de janela de vulnerabilidade (-30% vel., sem regen CK)
            if (data.isKaitenActive(now)) {
                if (player.level instanceof ServerWorld && player.tickCount % 2 == 0) {
                    ServerWorld world = (ServerWorld) player.level;
                    world.sendParticles(CHAKRA_PARTICLE, player.getX(), player.getY() + 1.0D, player.getZ(), 10, 1.2D, 0.5D, 1.2D, 0.05D);
                    pushKaitenNeighbors(player, world);
                }
            } else {
                if (data.getKaitenExpireTick() > 0L && now >= data.getKaitenExpireTick() && now <= data.getKaitenExpireTick() + 1L) {
                    skillStateChanged = true;
                }
                boolean kaitenVuln = data.isKaitenVulnerable(now);
                NinjaStatApplier.applyKaitenVulnerabilitySlow(player, kaitenVuln);
                if (!kaitenVuln && data.getKaitenExpireTick() > 0L && now >= data.getKaitenExpireTick()) {
                    data.clearKaitenState();
                    skillStateChanged = true;
                }
            }

            // 64 Palmas: mantém o Hyuga parado e dispara os golpes programados
            if (data.isPalmas64Active(now)) {
                if (!data.isByakuganActive() || sealed) {
                    data.clearPalmas64();
                    NinjaStatApplier.applyPalmasRoot(player, false);
                } else {
                    NinjaStatApplier.applyPalmasRoot(player, true);
                    Vector3d motion = player.getDeltaMovement();
                    if (motion.x != 0.0D || motion.z != 0.0D) {
                        player.setDeltaMovement(0.0D, Math.min(0.0D, motion.y), 0.0D);
                    }
                    if (data.getPalmas64RemainingHits() > 0 && now >= data.getPalmas64NextHitTick()) {
                        int remBefore = data.getPalmas64RemainingHits();
                        long remainingSpan = Math.max(1L, data.getPalmas64EndTick() - now);
                        long nextInterval = remBefore > 1 ? Math.max(5L, remainingSpan / remBefore) : remainingSpan;
                        data.consumePalmas64Hit(now + nextInterval);
                        LivingEntity target = null;
                        if (data.getPalmas64TargetUuid() != null && player.level instanceof ServerWorld) {
                            Entity e = ((ServerWorld) player.level).getEntity(data.getPalmas64TargetUuid());
                            if (e instanceof LivingEntity) {
                                target = (LivingEntity) e;
                            }
                        }
                        execute64PalmasStrike(player, data, target, now);
                    }
                }
            } else if (data.getPalmas64EndTick() > 0L) {
                data.clearPalmas64();
                NinjaStatApplier.applyPalmasRoot(player, false);
            }

            // Avanço Gentil: expira modificador de velocidade
            NinjaStatApplier.applyGentleStepSpeed(player, data.isGentleStepActive(now));

            // Partículas de Rasengan / Rasengan Gigante pronto
            if ((data.isRasenganReady(now) || data.isGiantRasenganReady(now)) && player.tickCount % 2 == 0 && player.level instanceof ServerWorld) {
                ServerWorld world = (ServerWorld) player.level;
                Vector3d look = player.getLookAngle();
                int count = data.isGiantRasenganReady(now) ? 7 : 3;
                double spread = data.isGiantRasenganReady(now) ? 0.25D : 0.12D;
                world.sendParticles(
                    CHAKRA_PARTICLE,
                    player.getX() + look.x * 0.60D,
                    player.getY() + 1.15D,
                    player.getZ() + look.z * 0.60D,
                    count, spread, spread, spread, 0.02D
                );
            }

            // Fôlego Uzumaki: restaura 12% CK máx e 5% HP máx em 4s (pulsos de 0.5s)
            if (data.isUzumakiBreathActive(now) && player.tickCount % 10 == 0) {
                double durSec = Math.max(0.5D, NarutoConfig.UZUMAKI_FOLEGO_DURATION_SEC.get());
                float pulses = (float) Math.max(1.0D, durSec * 2.0D);
                float hpRestore = player.getMaxHealth() * (NarutoConfig.UZUMAKI_FOLEGO_HP_RESTORE_PERCENT.get().floatValue() / 100.0F) / pulses;
                float ckRestore = data.getMaxChakra() * (NarutoConfig.UZUMAKI_FOLEGO_CHAKRA_RESTORE_PERCENT.get().floatValue() / 100.0F) / pulses;
                healFromMod(player, hpRestore);
                data.addChakra(ckRestore);
                chakraChanged = true;
                if (player.level instanceof ServerWorld) {
                    ((ServerWorld) player.level).sendParticles(
                        ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0D, player.getZ(), 5, 0.45D, 0.5D, 0.45D, 0.02D
                    );
                }
            }

            // Expiração do Escudo de Madeira Senju
            if (data.getMokutonShieldExpireTick() > 0L && now >= data.getMokutonShieldExpireTick()) {
                data.clearMokutonShield();
                skillStateChanged = true;
            }

            // Mokuton: Surgimento da Floresta (zona de controle por partículas + slow + regen do Senju)
            if (data.isWoodForestActive(now) && player.tickCount % 10 == 0) {
                double fx = data.getWoodForestX();
                double fy = data.getWoodForestY();
                double fz = data.getWoodForestZ();
                double fr = data.getWoodForestRadius();
                if (player.level instanceof ServerWorld) {
                    ServerWorld world = (ServerWorld) player.level;
                    for (int i = 0; i < 18; i++) {
                        double ang = (Math.PI * 2.0D * i) / 18.0D;
                        double dist = fr * (0.35D + 0.65D * player.getRandom().nextDouble());
                        world.sendParticles(WOOD_LEAF_PARTICLE, fx + Math.cos(ang) * dist, fy + 0.25D, fz + Math.sin(ang) * dist, 1, 0.1D, 0.15D, 0.1D, 0.01D);
                        if (i % 3 == 0) {
                            world.sendParticles(WOOD_BARK_PARTICLE, fx + Math.cos(ang) * dist * 0.7D, fy + 0.15D, fz + Math.sin(ang) * dist * 0.7D, 1, 0.08D, 0.1D, 0.08D, 0.01D);
                        }
                    }
                    float slowPct = NarutoConfig.SENJU_MOKUTON_FLORESTA_SLOW_PERCENT.get().floatValue();
                    net.minecraft.util.math.AxisAlignedBB box = new net.minecraft.util.math.AxisAlignedBB(
                        fx - fr, fy - 2.0D, fz - fr,
                        fx + fr, fy + 3.5D, fz + fr
                    );
                    for (LivingEntity target : world.getEntitiesOfClass(LivingEntity.class, box)) {
                        if (target == player || !target.isAlive()) {
                            continue;
                        }
                        if (target instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
                            continue;
                        }
                        double dx = target.getX() - fx;
                        double dz = target.getZ() - fz;
                        if (dx * dx + dz * dz <= fr * fr) {
                            applyCustomSlow(target, slowPct, 20);
                        }
                    }
                }
                double pdx = player.getX() - fx;
                double pdz = player.getZ() - fz;
                if (pdx * pdx + pdz * pdz <= (fr + 1.0D) * (fr + 1.0D) && player.getHealth() < player.getMaxHealth()) {
                    float healSec = player.getMaxHealth() * (NarutoConfig.SENJU_MOKUTON_FLORESTA_HEAL_PERCENT_PER_SEC.get().floatValue() / 100.0F);
                    float maxHealSec = NarutoConfig.SENJU_MOKUTON_FLORESTA_MAX_HEAL_PER_SEC.get().floatValue();
                    float cappedHealSec = maxHealSec > 0.0F ? Math.min(maxHealSec, healSec) : healSec;
                    if (cappedHealSec > 0.0F) {
                        healFromMod(player, cappedHealSec * 0.5F);
                    }
                }
            } else if (data.getWoodForestExpireTick() > 0L && now >= data.getWoodForestExpireTick()) {
                data.clearWoodForest();
                skillStateChanged = true;
            }

            // Respiração Controlada: respira debaixo d'água
            if (data.hasPassive(PassiveRegistry.RESPIRACAO_CONTROLADA) && player.getAirSupply() < player.getMaxAirSupply()) {
                player.setAirSupply(player.getMaxAirSupply());
            }

            // Gasto/Manutenção a cada 10 ticks (0.5s) para modos e controle de chakra
            if (player.tickCount % 10 == 0) {
                if (data.isSharinganActive()) {
                    float upkeepPerSec = NinjaFormulas.calculateSharinganUpkeepPerSecond(
                        NarutoConfig.SHARINGAN_UPKEEP_PER_SEC.get().floatValue(),
                        data.hasSkill(SkillRegistry.UCHIHA_SHARINGAN_2),
                        NarutoConfig.SHARINGAN_2_UPKEEP_PER_SEC.get().floatValue(),
                        data.hasPassive(PassiveRegistry.UCHIHA_EFICIENCIA_SHARINGAN),
                        NarutoConfig.UCHIHA_EFICIENCIA_SHARINGAN_UPKEEP_REDUCTION_PERCENT.get().floatValue()
                    );
                    float upkeep = upkeepPerSec * 0.5F;
                    if (upkeep > 0.0F && data.getCurrentChakra() > 0.0F) {
                        float effectiveUpkeep = upkeep * data.getChakraCostMultiplier();
                        if (data.getCurrentChakra() >= effectiveUpkeep) {
                            data.consumeChakra(upkeep);
                        } else {
                            data.setCurrentChakra(0.0F);
                        }
                        chakraChanged = true;
                    }
                    player.addEffect(new EffectInstance(Effects.NIGHT_VISION, 240, 0, true, false));
                }

                if (data.isByakuganActive()) {
                    float upkeep = NarutoConfig.BYAKUGAN_UPKEEP_PER_SEC.get().floatValue() * 0.5F;
                    if (upkeep > 0.0F && data.getCurrentChakra() > 0.0F) {
                        float effectiveUpkeep = upkeep * data.getChakraCostMultiplier();
                        if (data.getCurrentChakra() >= effectiveUpkeep) {
                            data.consumeChakra(upkeep);
                        } else {
                            data.setCurrentChakra(0.0F);
                        }
                        chakraChanged = true;
                    }
                    player.addEffect(new EffectInstance(Effects.NIGHT_VISION, 240, 0, true, false));
                }

                if (data.isAshuraModeActive()) {
                    float upkeep = NarutoConfig.SENJU_ASHURA_UPKEEP_PER_SEC.get().floatValue() * 0.5F;
                    if (upkeep > 0.0F && !data.consumeChakra(upkeep)) {
                        data.setAshuraModeActive(false);
                        NinjaStatApplier.applyAshuraModeSlow(player, false);
                        skillStateChanged = true;
                        player.displayClientMessage(
                            new StringTextComponent("Chakra esgotado: Modo Ashura desativado.").withStyle(TextFormatting.RED),
                            true
                        );
                    } else {
                        chakraChanged = chakraChanged || upkeep > 0.0F;
                        if (player.getHealth() < player.getMaxHealth()) {
                            float healSec = player.getMaxHealth() * (NarutoConfig.SENJU_ASHURA_HEAL_PERCENT_PER_SEC.get().floatValue() / 100.0F);
                            float maxHealSec = NarutoConfig.SENJU_ASHURA_MAX_HEAL_PER_SEC.get().floatValue();
                            float cappedHealSec = maxHealSec > 0.0F ? Math.min(maxHealSec, healSec) : healSec;
                            if (cappedHealSec > 0.0F) {
                                healFromMod(player, cappedHealSec * 0.5F);
                            }
                        }
                        if (player.level instanceof ServerWorld) {
                            ((ServerWorld) player.level).sendParticles(
                                WOOD_LEAF_PARTICLE, player.getX(), player.getY() + 1.0D, player.getZ(), 4, 0.4D, 0.5D, 0.4D, 0.02D
                            );
                        }
                    }
                }

                if (data.hasPassive(PassiveRegistry.SENJU_HARMONIA_NATURAL)) {
                    long reqTicks = Math.max(20L, Math.round(NarutoConfig.SENJU_HARMONIA_OUT_OF_COMBAT_SEC.get() * 20.0D));
                    if (data.isOutOfCombatFor(now, reqTicks)) {
                        if (player.getHealth() < player.getMaxHealth()) {
                            float hpSec = player.getMaxHealth() * (NarutoConfig.SENJU_HARMONIA_HP_PERCENT_PER_SEC.get().floatValue() / 100.0F);
                            float maxHpSec = NarutoConfig.SENJU_HARMONIA_MAX_HP_PER_SEC.get().floatValue();
                            float cappedHpSec = maxHpSec > 0.0F ? Math.min(maxHpSec, hpSec) : hpSec;
                            if (cappedHpSec > 0.0F) {
                                healFromMod(player, cappedHpSec * 0.5F);
                            }
                        }
                        if (!sealed && !isChakraRegenBlocked(player, now) && data.getCurrentChakra() < data.getMaxChakra()) {
                            float ckSec = data.getMaxChakra() * (NarutoConfig.SENJU_HARMONIA_CHAKRA_PERCENT_PER_SEC.get().floatValue() / 100.0F);
                            float maxCkSec = NarutoConfig.SENJU_HARMONIA_MAX_CHAKRA_PER_SEC.get().floatValue();
                            float cappedCkSec = maxCkSec > 0.0F ? Math.min(maxCkSec, ckSec) : ckSec;
                            if (cappedCkSec > 0.0F) {
                                data.addChakra(cappedCkSec * 0.5F);
                                chakraChanged = true;
                            }
                        }
                    }
                }

                float controlCostMult = data.getChakraControlCostMultiplier();
                float waterWalkCost = 0.6F * controlCostMult;
                if (data.hasSkill(SkillRegistry.ANDAR_AGUA) && isStandingOnWater(player) && data.getCurrentChakra() >= waterWalkCost) {
                    data.consumeChakra(waterWalkCost);
                    player.fallDistance = 0.0F;
                    chakraChanged = true;
                }

                float wallWalkCost = 0.75F * controlCostMult;
                if (data.hasSkill(SkillRegistry.ANDAR_PAREDE) && player.horizontalCollision && player.zza > 0.0F && !player.isShiftKeyDown() && data.getCurrentChakra() >= wallWalkCost) {
                    data.consumeChakra(wallWalkCost);
                    player.fallDistance = 0.0F;
                    chakraChanged = true;
                }
            }

            // Carregamento e regeneração de chakra
            if (player.tickCount % 5 == 0) {
                if (data.isChargingChakra() && data.isChargeBlocked(now)) {
                    data.setChargingChakra(false);
                    NinjaStatApplier.applyChargingModifier(player, false);
                    chakraChanged = true;
                }
                if (data.isChargingChakra()) {
                    if (player.isSprinting()) {
                        player.setSprinting(false);
                    }
                    float prev = data.getCurrentChakra();
                    float gain = data.getChakraChargePerSecond() * 0.25F;
                    data.addChakra(gain);

                    if (player.level instanceof ServerWorld && data.getCurrentChakra() < data.getMaxChakra()) {
                        ServerWorld world = (ServerWorld) player.level;
                        world.sendParticles(
                            CHAKRA_PARTICLE,
                            player.getX(),
                            player.getY() + 0.9D,
                            player.getZ(),
                            4, 0.35D, 0.45D, 0.35D, 0.01D
                        );
                    }

                    if (Math.abs(data.getCurrentChakra() - prev) > 0.01F) {
                        chakraChanged = true;
                    }
                } else if (player.tickCount % 10 == 0
                    && !sealed
                    && !isChakraRegenBlocked(player, now)
                    && !data.isKaitenVulnerable(now)
                    && data.getCurrentChakra() < data.getMaxChakra()) {
                    float prev = data.getCurrentChakra();
                    data.addChakra(data.getEffectiveChakraRegenPerSecond(now) * 0.5F);
                    if (Math.abs(data.getCurrentChakra() - prev) > 0.01F) {
                        chakraChanged = true;
                    }
                }
            }

            if (chakraChanged) {
                ModNetwork.syncChakra(player, data);
            }
            if (skillStateChanged) {
                ModNetwork.syncSkillState(player, data);
            }

            if (NarutoConfig.STAMINA_ENABLED.get()) {
                data.ensureStaminaInitialized();
                boolean exempt = player.abilities.instabuild || player.isSpectator();
                if (!exempt && player.isSprinting() && !player.isPassenger()) {
                    float sprintCostPerTick = NarutoConfig.STAMINA_SPRINT_COST_PER_SEC.get().floatValue() / 20.0F;
                    data.consumeStamina(sprintCostPerTick, now);
                } else if (data.getCurrentStamina() < data.getMaxStamina() && data.canRegenerateStamina(now)) {
                    float regenPerTick = data.getStaminaRegenPerSecond() / 20.0F;
                    if (regenPerTick > 0.0F) {
                        data.addStamina(regenPerTick);
                    }
                }
                if (data.shouldSyncStamina()) {
                    ModNetwork.syncStamina(player, data);
                }
            }

            if (player.tickCount % 20 == 0 && player.getHealth() < player.getMaxHealth()) {
                net.minecraft.nbt.CompoundNBT tag = player.getPersistentData();
                if (tag.getLong(NBT_SENJU_REGEN_UNTIL) > now) {
                    float pctSec = tag.getFloat(NBT_SENJU_REGEN_PCT_SEC);
                    if (pctSec > 0.0F) {
                        healFromMod(player, Math.max(0.25F, player.getMaxHealth() * pctSec));
                    }
                }
            }

            if (player.tickCount % 40 == 0
                && data.hasPassive(PassiveRegistry.REGENERACAO_CELULAR)
                && player.getHealth() < player.getMaxHealth()
                && player.getFoodData().getFoodLevel() >= 6) {
                float healAmt = Math.max(
                    0.25F,
                    player.getMaxHealth() * NarutoConfig.VIGOR_SHINOBI_REGEN_PERCENT_PER_2S.get().floatValue()
                );
                healFromMod(player, healAmt);
            }
        });
    }

    public static boolean isStandingOnWater(PlayerEntity player) {
        if (player.isShiftKeyDown()) {
            return false;
        }
        BlockPos feetPos = player.blockPosition();
        BlockPos belowPos = new BlockPos(player.getX(), player.getY() - 0.2D, player.getZ());
        return player.level.getFluidState(feetPos).is(FluidTags.WATER)
            || player.level.getFluidState(belowPos).is(FluidTags.WATER);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntityLiving();
        if (victim.level.isClientSide) {
            return;
        }

        DamageSource source = event.getSource();
        if ("auromoria_reflect".equals(source.getMsgId())) {
            return;
        }
        Entity attacker = source.getEntity();
        final float[] gentleFistTrueDmg = new float[]{0.0F};
        final long now = victim.level.getGameTime();

        // Kaiten ativo ou Espelho de Chakra: anulam o impacto recebido
        if (victim instanceof ServerPlayerEntity && !source.isBypassInvul() && event.getAmount() > 0.0F) {
            ServerPlayerEntity victimPlayer = (ServerPlayerEntity) victim;
            final boolean[] blocked = new boolean[]{false};
            NinjaDataCapability.get(victimPlayer).ifPresent(data -> {
                if (data.isKaitenActive(now)) {
                    event.setCanceled(true);
                    blocked[0] = true;
                    if (victimPlayer.level instanceof ServerWorld) {
                        ServerWorld sw = (ServerWorld) victimPlayer.level;
                        sw.sendParticles(CHAKRA_PARTICLE, victimPlayer.getX(), victimPlayer.getY() + 1.0D, victimPlayer.getZ(), 12, 1.0D, 0.5D, 1.0D, 0.04D);
                        sw.playSound(null, victimPlayer.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundCategory.PLAYERS, 0.8F, 1.6F);
                    }
                    return;
                }
                if (data.isChakraMirrorActive(now)) {
                    data.setChakraMirrorExpireTick(0L);
                    event.setCanceled(true);
                    blocked[0] = true;
                    ModNetwork.syncSkillState(victimPlayer, data);
                    if (victimPlayer.level instanceof ServerWorld) {
                        ServerWorld sw = (ServerWorld) victimPlayer.level;
                        RedstoneParticleData mirrorFlash = new RedstoneParticleData(1.0F, 0.25F, 0.55F, 1.3F);
                        sw.sendParticles(mirrorFlash, victimPlayer.getX(), victimPlayer.getY() + 1.0D, victimPlayer.getZ(), 24, 0.55D, 0.65D, 0.55D, 0.06D);
                        sw.playSound(null, victimPlayer.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundCategory.PLAYERS, 1.0F, 1.4F);
                    }
                    victimPlayer.displayClientMessage(
                        new StringTextComponent("Espelho de Chakra refletiu o ataque!").withStyle(TextFormatting.LIGHT_PURPLE),
                        true
                    );
                    if (attacker instanceof LivingEntity && attacker != victimPlayer) {
                        LivingEntity livingAttacker = (LivingEntity) attacker;
                        if (!(livingAttacker instanceof PlayerEntity) || NarutoConfig.ALLOW_JUTSU_PVP.get()) {
                            float reflectDmg = NinjaFormulas.calculateChakraMirrorReflectDamage(
                                event.getAmount(),
                                livingAttacker.getMaxHealth(),
                                NarutoConfig.CHAKRA_MIRROR_MAX_REFLECT_TARGET_HP_PERCENT.get().floatValue()
                            );
                            if (reflectDmg > 0.0F) {
                                livingAttacker.hurt(new EntityDamageSource("auromoria_reflect", victimPlayer).setMagic(), reflectDmg);
                            }
                        }
                    }
                }
            });
            if (blocked[0]) {
                return;
            }
        }

        // Bônus corpo a corpo: Passivas + Byakugan + Rasengan
        if (attacker instanceof ServerPlayerEntity
            && source.getDirectEntity() == attacker
            && !"auromoria_palmas_64".equals(source.getMsgId())
            && !"auromoria_palma_selamento".equals(source.getMsgId())
            && !"auromoria_selo_absorcao".equals(source.getMsgId())) {
            ServerPlayerEntity attackerPlayer = (ServerPlayerEntity) attacker;
            NinjaDataCapability.get(attackerPlayer).ifPresent(data -> {
                long combatTimeout = Math.max(20L, Math.round(NarutoConfig.UZUMAKI_LONGA_JORNADA_COMBAT_TIMEOUT_SEC.get() * 20.0D));
                data.markInCombat(now, combatTimeout);
                double mult = data.getMeleeDamageMultiplier();
                if (data.isShunshinReady(now)) {
                    data.setShunshinExpireTick(0L);
                    mult *= (1.0D + (NarutoConfig.SHUNSHIN_MELEE_BONUS_PERCENT.get() / 100.0D));
                    if (attackerPlayer.level instanceof ServerWorld) {
                        ServerWorld sw = (ServerWorld) attackerPlayer.level;
                        sw.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY() + 1.0D, victim.getZ(), 14, 0.35D, 0.4D, 0.35D, 0.1D);
                        sw.playSound(null, victim.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 0.9F, 1.3F);
                    }
                    ModNetwork.syncSkillState(attackerPlayer, data);
                }
                if (data.hasPassive(PassiveRegistry.CONTRA_GOLPE) && data.isCounterStrikeReady(now)) {
                    data.setCounterStrikeExpireTick(0L);
                    mult *= (1.0D + (NarutoConfig.CONTRA_GOLPE_MELEE_BONUS_PERCENT.get() / 100.0D));
                    if (attackerPlayer.level instanceof ServerWorld) {
                        ServerWorld sw = (ServerWorld) attackerPlayer.level;
                        sw.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY() + 1.0D, victim.getZ(), 12, 0.3D, 0.4D, 0.3D, 0.12D);
                        sw.playSound(null, victim.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 0.9F, 1.5F);
                    }
                }
                mult *= NinjaFormulas.calculateDecisiveStrikeMultiplier(
                    victim.getHealth(),
                    victim.getMaxHealth(),
                    data.hasPassive(PassiveRegistry.GOLPE_DECISIVO),
                    NarutoConfig.GOLPE_DECISIVO_HP_THRESHOLD_PERCENT.get(),
                    NarutoConfig.GOLPE_DECISIVO_MELEE_BONUS_PERCENT.get()
                );
                if (data.hasPassive(PassiveRegistry.HYUGA_PRECISAO_CIRURGICA) && victim instanceof ServerPlayerEntity) {
                    double[] targetCk = new double[]{0.0D, 0.0D};
                    NinjaDataCapability.get((ServerPlayerEntity) victim).ifPresent(vData -> {
                        targetCk[0] = vData.getCurrentChakra();
                        targetCk[1] = vData.getMaxChakra();
                    });
                    mult *= NinjaFormulas.calculateSurgicalPrecisionMultiplier(
                        targetCk[0],
                        targetCk[1],
                        true,
                        NarutoConfig.HYUGA_PRECISAO_CHAKRA_THRESHOLD_PERCENT.get(),
                        NarutoConfig.HYUGA_PRECISAO_MELEE_BONUS_PERCENT.get()
                    );
                }
                if (data.hasPassive(PassiveRegistry.PRESSAO_CONSTANTE)) {
                    long windowTicks = Math.max(5L, Math.round(NarutoConfig.PRESSAO_CONSTANTE_WINDOW_SEC.get() * 20.0D));
                    double perHitPct = NarutoConfig.PRESSAO_CONSTANTE_PER_HIT_PERCENT.get();
                    double maxPct = NarutoConfig.PRESSAO_CONSTANTE_MAX_PERCENT.get();
                    int maxStacks = perHitPct > 0.0D ? Math.max(1, (int) Math.floor(maxPct / perHitPct)) : 0;
                    int stacks = data.updateConstantPressureHit(victim.getUUID(), now, windowTicks, maxStacks);
                    mult *= NinjaFormulas.calculateConstantPressureMultiplier(stacks, true, perHitPct, maxPct);
                }
                float meleeAmount = (float) (event.getAmount() * mult);
                float weakPct = getActiveProportionalWeaknessPercent(attackerPlayer, now);
                if (weakPct > 0.0F) {
                    meleeAmount = NinjaFormulas.applyProportionalWeakness(
                        meleeAmount,
                        weakPct,
                        NarutoConfig.MIN_MELEE_DAMAGE_FLOOR.get().floatValue()
                    );
                }
                event.setAmount(meleeAmount);

                if (data.isByakuganActive()) {
                    applyProportionalWeakness(victim, 1, 50);
                    gentleFistTrueDmg[0] = NinjaFormulas.calculateGentleFistInternalDamage(
                        victim.getMaxHealth(),
                        NarutoConfig.BYAKUGAN_GENTLE_FIST_TARGET_HP_PERCENT.get().floatValue(),
                        NarutoConfig.BYAKUGAN_GENTLE_FIST_TARGET_HP_CAP.get().floatValue()
                    );

                    float flatDrain = NarutoConfig.BYAKUGAN_CHAKRA_DRAIN.get().floatValue();
                    float pctDrain = NarutoConfig.BYAKUGAN_CHAKRA_DRAIN_PERCENT.get().floatValue();
                    if ((flatDrain > 0.0F || pctDrain > 0.0F) && victim instanceof ServerPlayerEntity) {
                        ServerPlayerEntity victimPlayer = (ServerPlayerEntity) victim;
                        NinjaDataCapability.get(victimPlayer).ifPresent(vData -> {
                            float totalDrain = flatDrain + (vData.getMaxChakra() * (pctDrain / 100.0F));
                            vData.addChakra(-totalDrain);
                            ModNetwork.syncChakra(victimPlayer, vData);
                        });
                    }

                    // Selamento de Tenketsu (stacks + janela + imunidade)
                    int hitsReq = NarutoConfig.TENKETSU_SEAL_HITS_REQUIRED.get();
                    if (hitsReq > 0 && !isDebuffImmune(victim, now)) {
                        net.minecraft.nbt.CompoundNBT vTag = victim.getPersistentData();
                        long immuneUntil = vTag.getLong(NBT_TENKETSU_IMMUNE_UNTIL);
                        long lastHit = vTag.getLong(NBT_TENKETSU_LAST_HIT);
                        int interval = NarutoConfig.TENKETSU_SEAL_HIT_INTERVAL_TICKS.get();
                        if (now >= immuneUntil && (now - lastHit) >= interval) {
                            vTag.putLong(NBT_TENKETSU_LAST_HIT, now);
                            int hits = vTag.getInt(NBT_TENKETSU_HITS) + 1;
                            if (hits >= hitsReq) {
                                vTag.putInt(NBT_TENKETSU_HITS, 0);
                                long rawSealTicks = Math.max(2L, Math.round(NarutoConfig.TENKETSU_SEAL_DURATION_SEC.get() * 20.0D));
                                long sealTicks = adjustNegativeEffectDuration(victim, (int) rawSealTicks);
                                long immuneTicks = Math.max(0L, Math.round(NarutoConfig.TENKETSU_SEAL_IMMUNITY_SEC.get() * 20.0D));
                                vTag.putLong(NBT_TENKETSU_SEALED_UNTIL, now + sealTicks);
                                vTag.putLong(NBT_TENKETSU_IMMUNE_UNTIL, now + sealTicks + immuneTicks);
                                if (victim instanceof ServerPlayerEntity) {
                                    ServerPlayerEntity victimPlayer = (ServerPlayerEntity) victim;
                                    NinjaDataCapability.get(victimPlayer).ifPresent(vData -> {
                                        float sealDrainPct = NarutoConfig.TENKETSU_SEAL_CHAKRA_DRAIN_PERCENT.get().floatValue();
                                        if (sealDrainPct > 0.0F) {
                                            vData.addChakra(-(vData.getMaxChakra() * (sealDrainPct / 100.0F)));
                                            ModNetwork.syncChakra(victimPlayer, vData);
                                        }
                                    });
                                    victimPlayer.displayClientMessage(
                                        new StringTextComponent("Seus Tenketsu foram selados!").withStyle(TextFormatting.DARK_AQUA),
                                        true
                                    );
                                }
                                attackerPlayer.displayClientMessage(
                                    new StringTextComponent("Tenketsu de " + victim.getName().getString() + " selado!").withStyle(TextFormatting.AQUA),
                                    true
                                );
                                if (victim.level instanceof ServerWorld) {
                                    ((ServerWorld) victim.level).playSound(
                                        null, victim.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9F, 0.6F
                                    );
                                }
                            } else {
                                vTag.putInt(NBT_TENKETSU_HITS, hits);
                            }
                        }
                    }
                }

                if (data.isRasenganReady(now)) {
                    data.setRasenganExpireTick(0L);
                    float suppPct = getActiveNinjutsuSuppressionPercent(attackerPlayer, now);
                    float effectiveFlatNin = NinjaFormulas.applyNinjutsuSuppression(
                        data.getEffectivePassiveNinjutsuFlatMultiplier(now),
                        suppPct
                    );
                    float rasenganBonus = NinjaFormulas.calculateRasenganBonusDamage(
                        NarutoConfig.RASENGAN_DAMAGE_BASE.get().floatValue(),
                        NarutoConfig.RASENGAN_ESP_COEF.get().floatValue(),
                        NarutoConfig.RASENGAN_NIN_COEF.get().floatValue(),
                        data.getCurvedStat(NinjaStat.ESPIRITO),
                        data.getCurvedStat(NinjaStat.NINJUTSU),
                        effectiveFlatNin
                    );
                    event.setAmount(event.getAmount() + rasenganBonus);

                    Vector3d push = victim.position().subtract(attackerPlayer.position()).normalize();
                    if (push.lengthSqr() > 0.001D) {
                        applyScaledPush(victim, push.x * 1.4D, 0.55D, push.z * 1.4D);
                    }
                    if (!isDebuffImmune(victim, now)) {
                        int rasenganSlowTicks = adjustNegativeEffectDuration(victim, 60);
                        victim.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, rasenganSlowTicks, 2));
                    }

                    if (attackerPlayer.level instanceof ServerWorld) {
                        ServerWorld world = (ServerWorld) attackerPlayer.level;
                        world.sendParticles(ParticleTypes.EXPLOSION, victim.getX(), victim.getY() + 1.0D, victim.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.05D);
                        world.sendParticles(CHAKRA_PARTICLE, victim.getX(), victim.getY() + 1.0D, victim.getZ(), 36, 0.7D, 0.7D, 0.7D, 0.08D);
                        world.playSound(null, victim.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.9F, 1.3F);
                    }
                    ModNetwork.syncSkillState(attackerPlayer, data);
                }

                if (data.isGiantRasenganReady(now)) {
                    data.setGiantRasenganExpireTick(0L);
                    float suppPct = getActiveNinjutsuSuppressionPercent(attackerPlayer, now);
                    float effectiveFlatNin = NinjaFormulas.applyNinjutsuSuppression(
                        data.getEffectivePassiveNinjutsuFlatMultiplier(now),
                        suppPct
                    );
                    float baseRasengan = NinjaFormulas.calculateRasenganBonusDamage(
                        NarutoConfig.RASENGAN_DAMAGE_BASE.get().floatValue(),
                        NarutoConfig.RASENGAN_ESP_COEF.get().floatValue(),
                        NarutoConfig.RASENGAN_NIN_COEF.get().floatValue(),
                        data.getCurvedStat(NinjaStat.ESPIRITO),
                        data.getCurvedStat(NinjaStat.NINJUTSU),
                        effectiveFlatNin
                    );
                    float giantBonus = baseRasengan * NarutoConfig.UZUMAKI_RASENGAN_GIGANTE_MULT.get().floatValue();
                    event.setAmount(event.getAmount() + giantBonus);

                    Vector3d push = victim.position().subtract(attackerPlayer.position()).normalize();
                    double pushBlocks = NarutoConfig.UZUMAKI_RASENGAN_GIGANTE_PUSH_BLOCKS.get();
                    double pushStrength = Math.max(0.5D, pushBlocks * 0.38D);
                    if (push.lengthSqr() > 0.001D) {
                        applyScaledPush(victim, push.x * pushStrength, 0.70D, push.z * pushStrength);
                    }
                    if (!isDebuffImmune(victim, now)) {
                        int rasenganSlowTicks = adjustNegativeEffectDuration(victim, 60);
                        victim.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, rasenganSlowTicks, 2));
                    }

                    if (attackerPlayer.level instanceof ServerWorld) {
                        ServerWorld world = (ServerWorld) attackerPlayer.level;
                        world.sendParticles(ParticleTypes.EXPLOSION, victim.getX(), victim.getY() + 1.0D, victim.getZ(), 6, 0.5D, 0.5D, 0.5D, 0.06D);
                        world.sendParticles(CHAKRA_PARTICLE, victim.getX(), victim.getY() + 1.0D, victim.getZ(), 60, 1.0D, 1.0D, 1.0D, 0.10D);
                        world.playSound(null, victim.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.2F, 0.85F);
                    }
                    ModNetwork.syncSkillState(attackerPlayer, data);
                }
            });
        }

        // Passivas defensivas & Sharingan do jogador atingido
        if (victim instanceof ServerPlayerEntity) {
            ServerPlayerEntity victimPlayer = (ServerPlayerEntity) victim;
            NinjaDataCapability.get(victimPlayer).ifPresent(data -> {
                boolean isProjectileOrJutsu = source.isProjectile()
                    || source instanceof ElementalDamageSource
                    || source.getDirectEntity() instanceof JutsuProjectileEntity
                    || source.isMagic();
                double dodgeChance = data.getDodgeChance(isProjectileOrJutsu);
                if (dodgeChance > 0.0D
                    && !source.isBypassInvul()
                    && source != DamageSource.FALL
                    && victimPlayer.getRandom().nextDouble() < dodgeChance) {
                    event.setCanceled(true);
                    if (data.hasPassive(PassiveRegistry.CONTRA_GOLPE)) {
                        long csTicks = Math.max(5L, Math.round(NarutoConfig.CONTRA_GOLPE_DURATION_SEC.get() * 20.0D));
                        data.setCounterStrikeExpireTick(now + csTicks);
                    }
                    if (victimPlayer.level instanceof ServerWorld) {
                        ServerWorld world = (ServerWorld) victimPlayer.level;
                        world.sendParticles(
                            ParticleTypes.CLOUD,
                            victimPlayer.getX(),
                            victimPlayer.getY() + 1.0D,
                            victimPlayer.getZ(),
                            6, 0.25D, 0.35D, 0.25D, 0.02D
                        );
                        world.playSound(
                            null,
                            victimPlayer.blockPosition(),
                            SoundEvents.PLAYER_ATTACK_SWEEP,
                            SoundCategory.PLAYERS,
                            0.6F,
                            1.6F
                        );
                    }
                    return;
                }

                float amount = event.getAmount();
                if (source == DamageSource.FALL) {
                    amount *= data.getFallDamageMultiplier();
                }
                if (!source.isBypassInvul()) {
                    amount = (float) (amount * data.getDamageReductionMultiplier());
                    float stoneRedPct = data.isStoneArmorActive() ? NarutoConfig.STONE_ARMOR_DMG_REDUCTION_PERCENT.get().floatValue() : 0.0F;
                    float instRedPct = 0.0F;
                    if (data.hasPassive(PassiveRegistry.INSTINTO_SOBREVIVENCIA)) {
                        float thresholdPct = NarutoConfig.INSTINTO_SOBREVIVENCIA_HP_THRESHOLD_PERCENT.get().floatValue();
                        if (!data.isSurvivalInstinctActive(now)
                            && victimPlayer.getHealth() < victimPlayer.getMaxHealth() * (thresholdPct / 100.0F)
                            && data.canTriggerSurvivalInstinct(now)) {
                            triggerSurvivalInstinctWithFeedback(victimPlayer, data, now);
                        }
                        if (data.isSurvivalInstinctActive(now)) {
                            instRedPct = NarutoConfig.INSTINTO_SOBREVIVENCIA_DMG_RED_PERCENT.get().floatValue();
                        }
                    }
                    tryTriggerAwakenedBlood(victimPlayer, data, now);
                    long combatTimeout = Math.max(20L, Math.round(NarutoConfig.UZUMAKI_LONGA_JORNADA_COMBAT_TIMEOUT_SEC.get() * 20.0D));
                    data.markInCombat(now, combatTimeout);
                    float ljRedPct = data.getLongaJornadaDamageReductionPercent(now);
                    float senjuResPct = getActiveSenjuDamageReductionPercent(victimPlayer, now);
                    float ashuraResPct = data.isAshuraModeActive() ? NarutoConfig.SENJU_ASHURA_DAMAGE_REDUCTION_PERCENT.get().floatValue() : 0.0F;
                    float maxCondCap = NarutoConfig.MAX_CONDITIONAL_DAMAGE_REDUCTION_PERCENT.get().floatValue();
                    amount = NinjaFormulas.applyCappedConditionalDamageReductionWithCap(
                        amount, maxCondCap, stoneRedPct, instRedPct, ljRedPct, senjuResPct, ashuraResPct
                    );
                    boolean isRangedAttack = source.isProjectile()
                        || source instanceof ElementalDamageSource
                        || source.getDirectEntity() instanceof JutsuProjectileEntity
                        || source.isMagic();
                    if (isRangedAttack
                        && amount > 0.0F
                        && data.hasPassive(PassiveRegistry.HYUGA_AVANCO_GENTIL)
                        && data.canTriggerGentleStep(now)) {
                        long durTicks = Math.max(5L, Math.round(NarutoConfig.HYUGA_AVANCO_GENTIL_DURATION_SEC.get() * 20.0D));
                        long cdTicks = Math.max(10L, Math.round(NarutoConfig.HYUGA_AVANCO_GENTIL_COOLDOWN_SEC.get() * 20.0D));
                        data.triggerGentleStep(now, durTicks, cdTicks);
                        NinjaStatApplier.applyGentleStepSpeed(victimPlayer, true);
                    }
                }
                event.setAmount(amount);
            });
        }

        if (event.isCanceled()) {
            return;
        }

        if (!source.isBypassInvul() && !(victim instanceof ServerPlayerEntity)) {
            float senjuResPct = getActiveSenjuDamageReductionPercent(victim, now);
            if (senjuResPct > 0.0F) {
                event.setAmount(Math.max(0.0F, event.getAmount() * (1.0F - (senjuResPct / 100.0F))));
            }
        }

        // Bônus de Dano Elemental (%) e Resistência Elemental (%)
        applyElementalCombat(event, victim, source, attacker);

        // Punho Gentil interno (atravessa Defesa X, Resistência Senju e Resistência Elemental, mas respeita Esquiva)
        if (!event.isCanceled() && gentleFistTrueDmg[0] > 0.0F && !source.isBypassInvul()) {
            event.setAmount(event.getAmount() + gentleFistTrueDmg[0]);
        }

        // Escudo de Madeira Senju: absorve o dano restante
        if (!event.isCanceled() && event.getAmount() > 0.0F && !source.isBypassInvul() && victim instanceof ServerPlayerEntity) {
            ServerPlayerEntity victimPlayer = (ServerPlayerEntity) victim;
            NinjaDataCapability.get(victimPlayer).ifPresent(vData -> {
                float absorbed = vData.consumeMokutonShield(event.getAmount(), now);
                if (absorbed > 0.0F) {
                    float remainingDmg = Math.max(0.0F, event.getAmount() - absorbed);
                    if (remainingDmg <= 0.0F) {
                        event.setCanceled(true);
                    } else {
                        event.setAmount(remainingDmg);
                    }
                    if (victimPlayer.level instanceof ServerWorld) {
                        ((ServerWorld) victimPlayer.level).sendParticles(
                            WOOD_BARK_PARTICLE, victimPlayer.getX(), victimPlayer.getY() + 1.0D, victimPlayer.getZ(), 10, 0.4D, 0.5D, 0.4D, 0.04D
                        );
                        ((ServerWorld) victimPlayer.level).playSound(null, victimPlayer.blockPosition(), SoundEvents.WOOD_HIT, SoundCategory.PLAYERS, 0.8F, 0.9F);
                    }
                    ModNetwork.syncSkillState(victimPlayer, vData);
                }
            });
        }

        // Receber dano real interrompe carga de chakra [C] por chargeInterruptSeconds
        if (!event.isCanceled() && event.getAmount() > 0.0F && victim instanceof ServerPlayerEntity) {
            ServerPlayerEntity victimPlayer = (ServerPlayerEntity) victim;
            long interruptTicks = Math.round(NarutoConfig.CHARGE_INTERRUPT_SECONDS.get() * 20.0D);
            NinjaDataCapability.get(victimPlayer).ifPresent(vData -> {
                boolean wasCharging = vData.isChargingChakra();
                if (wasCharging || interruptTicks > 0L) {
                    vData.interruptChakraCharge(now, interruptTicks);
                }
                if (wasCharging) {
                    NinjaStatApplier.applyChargingModifier(victimPlayer, false);
                    ModNetwork.syncChakra(victimPlayer, vData);
                    victimPlayer.displayClientMessage(
                        new StringTextComponent("Carga de chakra interrompida!").withStyle(TextFormatting.YELLOW),
                        true
                    );
                }
            });
        }
    }

    private static void applyElementalCombat(LivingHurtEvent event, LivingEntity victim, DamageSource source, Entity attacker) {
        if (event.isCanceled() || event.getAmount() <= 0.0F || source.isBypassInvul()) {
            return;
        }

        NinjaElement element = resolveAttackElement(source, attacker);
        if (element == null || !element.isCombatType()) {
            return;
        }

        float amount = event.getAmount();
        float attackerBonus = 0.0F;
        float targetResistance = 0.0F;

        if (CustomNpcCompat.isCustomNpc(attacker)) {
            attackerBonus = NpcElementCapability.get(attacker)
                .map(npc -> npc.getDamageBonusPercent(element))
                .orElse(0.0F);
        } else if (attacker instanceof ServerPlayerEntity) {
            attackerBonus = NinjaDataCapability.get((ServerPlayerEntity) attacker)
                .map(pData -> {
                    float bonus = pData.getElementalDamageBonusPercent(element);
                    if (element == NinjaElement.FISICO && pData.hasPassive(PassiveRegistry.HYUGA_MARCA_TENKETSU)) {
                        net.minecraft.nbt.CompoundNBT vTag = victim.getPersistentData();
                        long markUntil = vTag.getLong(NBT_TENKETSU_MARK_UNTIL);
                        if (markUntil > victim.level.getGameTime()
                            && vTag.hasUUID(NBT_TENKETSU_MARK_OWNER)
                            && attacker.getUUID().equals(vTag.getUUID(NBT_TENKETSU_MARK_OWNER))) {
                            bonus += NarutoConfig.HYUGA_MARCA_TENKETSU_PHYSICAL_BONUS_PERCENT.get().floatValue();
                        }
                    }
                    return bonus;
                })
                .orElse(0.0F);
        }

        if (CustomNpcCompat.isCustomNpc(victim)) {
            targetResistance = NpcElementCapability.get(victim)
                .map(npc -> npc.getResistancePercent(element))
                .orElse(0.0F);
        } else if (victim instanceof ServerPlayerEntity) {
            targetResistance = NinjaDataCapability.get((ServerPlayerEntity) victim)
                .map(pData -> pData.getElementalResistancePercent(element))
                .orElse(0.0F);
        }

        amount = NinjaFormulas.calculateElementalDamage(amount, attackerBonus, targetResistance);
        if (amount <= 0.0F) {
            event.setCanceled(true);
        } else {
            event.setAmount(amount);
        }
    }

    private static NinjaElement resolveAttackElement(DamageSource source, Entity attacker) {
        if (source instanceof ElementalDamageSource) {
            return ((ElementalDamageSource) source).getElement();
        }
        if (source.getDirectEntity() instanceof JutsuProjectileEntity) {
            return ((JutsuProjectileEntity) source.getDirectEntity()).getElement();
        }
        if (CustomNpcCompat.isCustomNpc(attacker)) {
            return NpcElementCapability.get(attacker)
                .map(npc -> npc.getDamageElement())
                .orElse(NinjaElement.FISICO);
        }
        if (attacker instanceof PlayerEntity) {
            return NinjaElement.FISICO;
        }
        return NinjaElement.NENHUM;
    }

    @SubscribeEvent
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity == null || entity.level.isClientSide || !(entity instanceof ServerPlayerEntity)) {
            return;
        }
        if (!NarutoConfig.STAMINA_ENABLED.get()) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) entity;
        if (!player.isAlive() || player.abilities.instabuild || player.isSpectator()) {
            return;
        }
        long now = player.level.getGameTime();
        float jumpCost = NarutoConfig.STAMINA_JUMP_COST.get().floatValue();
        NinjaDataCapability.get(player).ifPresent(data -> {
            if (data.tryConsumeJumpStamina(now, jumpCost) && data.shouldSyncStamina()) {
                ModNetwork.syncStamina(player, data);
            }
        });
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamageStamina(LivingDamageEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0.0F || isInsideSkillDamageScope()) {
            return;
        }
        LivingEntity victim = event.getEntityLiving();
        if (victim == null || victim.level.isClientSide || !victim.isAlive()) {
            return;
        }
        if (!NarutoConfig.STAMINA_ENABLED.get()) {
            return;
        }
        DamageSource source = event.getSource();
        if (!isDirectPhysicalPlayerAttack(source, victim)) {
            return;
        }
        ServerPlayerEntity attacker = (ServerPlayerEntity) source.getDirectEntity();
        if (attacker.abilities.instabuild || attacker.isSpectator()) {
            return;
        }
        long now = attacker.level.getGameTime();
        int cooldownTicks = NarutoConfig.STAMINA_MELEE_COOLDOWN_TICKS.get();
        float meleeCost = NarutoConfig.STAMINA_MELEE_ATTACK_COST.get().floatValue();
        NinjaDataCapability.get(attacker).ifPresent(data -> {
            if (data.canConsumeMeleeStamina(now, cooldownTicks)) {
                data.recordMeleeStaminaUse(now);
                data.consumeStamina(meleeCost, now);
                if (data.shouldSyncStamina()) {
                    ModNetwork.syncStamina(attacker, data);
                }
            }
        });
    }

    public static boolean isDirectPhysicalPlayerAttack(DamageSource source, LivingEntity victim) {
        if (source == null || !(source.getDirectEntity() instanceof ServerPlayerEntity)) {
            return false;
        }
        ServerPlayerEntity attacker = (ServerPlayerEntity) source.getDirectEntity();
        boolean isThorns = source instanceof EntityDamageSource && ((EntityDamageSource) source).isThorns();
        return NinjaFormulas.isDirectPhysicalPlayerAttack(
            source.getMsgId(),
            true,
            source.getEntity() == attacker,
            attacker == victim,
            source instanceof ElementalDamageSource,
            source.isProjectile(),
            source.isMagic(),
            source.isExplosion(),
            source.isFire(),
            source.isBypassInvul(),
            isThorns,
            isInsideSkillDamageScope()
        );
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        LivingEntity victim = event.getEntityLiving();
        if (victim.level.isClientSide || !(victim instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) victim;
        float dmg = event.getAmount();
        float afterHp = Math.max(0.0F, player.getHealth() - dmg);

        // Dispara Instinto de Sobrevivência e Sangue Desperto quando o dano derrubar a vida abaixo do limiar
        if (dmg > 0.0F && afterHp > 0.0F) {
            long now = player.level.getGameTime();
            NinjaDataCapability.get(player).ifPresent(data -> {
                if (data.hasPassive(PassiveRegistry.INSTINTO_SOBREVIVENCIA)
                    && !data.isSurvivalInstinctActive(now)
                    && data.canTriggerSurvivalInstinct(now)) {
                    float thresholdPct = NarutoConfig.INSTINTO_SOBREVIVENCIA_HP_THRESHOLD_PERCENT.get().floatValue();
                    if (afterHp < player.getMaxHealth() * (thresholdPct / 100.0F)) {
                        triggerSurvivalInstinctWithFeedback(player, data, now);
                    }
                }
                if (data.hasPassive(PassiveRegistry.UCHIHA_SANGUE_DESPERTO)
                    && !data.isAwakenedBloodActive(now)
                    && data.canTriggerAwakenedBlood(now)) {
                    float thresholdPct = NarutoConfig.UCHIHA_SANGUE_DESPERTO_HP_THRESHOLD_PERCENT.get().floatValue();
                    if (afterHp < player.getMaxHealth() * (thresholdPct / 100.0F)) {
                        triggerAwakenedBloodWithFeedback(player, data, now);
                    }
                }
            });
        }

        if (!player.hasPermissions(2) || dmg <= 0.0F) {
            return;
        }

        DamageSource source = event.getSource();
        String sourceName = source.getEntity() != null
            ? source.getEntity().getName().getString()
            : source.getMsgId();

        player.sendMessage(
            new StringTextComponent(String.format(
                "[Admin] Dano recebido: -%.1f HP | Origem: %s | Vida após golpe: %.1f/%.1f",
                dmg, sourceName, afterHp, player.getMaxHealth()
            )).withStyle(TextFormatting.RED),
            Util.NIL_UUID
        );
    }

    private static void triggerSurvivalInstinctWithFeedback(ServerPlayerEntity player, INinjaData data, long now) {
        long durTicks = Math.max(10L, Math.round(NarutoConfig.INSTINTO_SOBREVIVENCIA_DURATION_SEC.get() * 20.0D));
        long cdTicks = Math.max(20L, Math.round(NarutoConfig.INSTINTO_SOBREVIVENCIA_COOLDOWN_SEC.get() * 20.0D));
        data.triggerSurvivalInstinct(now, durTicks, cdTicks);
        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            world.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0D, player.getZ(), 18, 0.5D, 0.6D, 0.5D, 0.05D);
            world.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundCategory.PLAYERS, 0.9F, 1.2F);
        }
        player.displayClientMessage(
            new StringTextComponent("Instinto de Sobrevivência ativado (-10% dano por 5s)!").withStyle(TextFormatting.GOLD),
            true
        );
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntityLiving().level.isClientSide) {
            return;
        }
        if (event.getEntityLiving() instanceof PlayerEntity) {
            NinjaDataCapability.get((PlayerEntity) event.getEntityLiving()).ifPresent(data -> {
                data.setChargingChakra(false);
                data.setRasenganExpireTick(0L);
                data.setStoneArmorActive(false);
                data.setShunshinExpireTick(0L);
                data.setChakraMirrorExpireTick(0L);
                data.setAshuraModeActive(false);
                data.clearMokutonShield();
                data.clearWoodForest();
                data.resetCombatPassiveTimers();
                data.clearItemStatBonuses();
                data.clearItemStaminaBonus();
                data.resetStaminaTimers();
                NinjaStatApplier.apply((PlayerEntity) event.getEntityLiving(), data);
            });
            NinjaStatApplier.applyStoneArmorModifier((PlayerEntity) event.getEntityLiving(), false);
            NinjaStatApplier.applyKaitenVulnerabilitySlow((PlayerEntity) event.getEntityLiving(), false);
            NinjaStatApplier.applyPalmasRoot((PlayerEntity) event.getEntityLiving(), false);
            NinjaStatApplier.applyGentleStepSpeed((PlayerEntity) event.getEntityLiving(), false);
            NinjaStatApplier.applyAshuraModeSlow((PlayerEntity) event.getEntityLiving(), false);
        }
        Entity killer = event.getSource().getEntity();
        if (!(killer instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) killer;
        LivingEntity victim = event.getEntityLiving();
        if (victim == player) {
            return;
        }

        int baseTp = calculateTpReward(victim);
        if (baseTp <= 0) {
            return;
        }

        NinjaDataCapability.get(player).ifPresent(data -> {
            int maxTp = NarutoConfig.MAX_TP_PER_KILL.get();
            int finalTp = Math.max(1, Math.min(maxTp, Math.round(baseTp * data.getClan().getTpMultiplier())));
            data.addTpPoints(finalTp);
            ModNetwork.syncToPlayer(player);
        });
    }

    private static int calculateTpReward(LivingEntity victim) {
        float maxHealth = victim.getMaxHealth();
        int maxTp = NarutoConfig.MAX_TP_PER_KILL.get();
        int reward = 0;
        if (CustomNpcCompat.isCustomNpc(victim)) {
            if (!NarutoConfig.GRANT_TP_ON_NPC_KILL.get()) {
                return 0;
            }
            reward = Math.max(5, Math.round(maxHealth * NarutoConfig.NPC_TP_MULTIPLIER.get().floatValue()));
        } else if (victim instanceof PlayerEntity) {
            if (!NarutoConfig.GRANT_TP_ON_PLAYER_KILL.get()) {
                return 0;
            }
            reward = Math.max(10, Math.round(maxHealth * NarutoConfig.PLAYER_TP_MULTIPLIER.get().floatValue()));
        } else if (victim instanceof IMob) {
            if (!NarutoConfig.GRANT_TP_ON_MOB_KILL.get()) {
                return 0;
            }
            reward = Math.max(2, Math.round(maxHealth * NarutoConfig.MOB_TP_MULTIPLIER.get().floatValue()));
        }
        return Math.min(maxTp, reward);
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity.level.isClientSide || entity.tickCount % 5 != 0) {
            return;
        }
        net.minecraft.nbt.CompoundNBT tag = entity.getPersistentData();
        long now = entity.level.getGameTime();
        if (tag.contains(NBT_CUSTOM_SLOW_UNTIL)) {
            if (now >= tag.getLong(NBT_CUSTOM_SLOW_UNTIL)) {
                tag.remove(NBT_CUSTOM_SLOW_UNTIL);
                tag.remove(NBT_CUSTOM_SLOW_FRAC);
                NinjaStatApplier.applyCustomTargetSlow(entity, 0.0D);
            }
        }
        if (tag.contains(NBT_MOKUTON_ROOT_UNTIL)) {
            if (now >= tag.getLong(NBT_MOKUTON_ROOT_UNTIL)) {
                tag.remove(NBT_MOKUTON_ROOT_UNTIL);
                NinjaStatApplier.applyMokutonRoot(entity, false);
            } else {
                Vector3d mot = entity.getDeltaMovement();
                entity.setDeltaMovement(0.0D, Math.min(0.0D, mot.y), 0.0D);
                entity.hurtMarked = true;
            }
        }
        if (tag.contains(NBT_ANCHOR_UNTIL)) {
            if (now >= tag.getLong(NBT_ANCHOR_UNTIL)) {
                tag.remove(NBT_ANCHOR_UNTIL);
                tag.remove(NBT_ANCHOR_X);
                tag.remove(NBT_ANCHOR_Y);
                tag.remove(NBT_ANCHOR_Z);
                tag.remove(NBT_ANCHOR_NEXT_PULL);
            } else {
                double ax = tag.getDouble(NBT_ANCHOR_X);
                double ay = tag.getDouble(NBT_ANCHOR_Y);
                double az = tag.getDouble(NBT_ANCHOR_Z);
                double leashDist = NarutoConfig.UZUMAKI_ANCORAGEM_LEASH_DISTANCE.get();
                if (entity.distanceToSqr(ax, ay, az) > leashDist * leashDist && now >= tag.getLong(NBT_ANCHOR_NEXT_PULL)) {
                    Vector3d toAnchor = new Vector3d(ax - entity.getX(), 0.0D, az - entity.getZ());
                    if (toAnchor.lengthSqr() > 0.001D) {
                        toAnchor = toAnchor.normalize();
                        double pullBlocks = NarutoConfig.UZUMAKI_ANCORAGEM_PULL_BLOCKS.get();
                        double pullStrength = Math.max(0.4D, pullBlocks * 0.45D);
                        applyScaledPush(entity, toAnchor.x * pullStrength, 0.25D, toAnchor.z * pullStrength);
                    }
                    tag.putLong(NBT_ANCHOR_NEXT_PULL, now + 10L);
                    if (entity.level instanceof ServerWorld) {
                        RedstoneParticleData chainGold = new RedstoneParticleData(0.95F, 0.65F, 0.20F, 1.1F);
                        ((ServerWorld) entity.level).sendParticles(chainGold, entity.getX(), entity.getY() + 1.0D, entity.getZ(), 14, 0.4D, 0.4D, 0.4D, 0.04D);
                        ((ServerWorld) entity.level).playSound(null, entity.blockPosition(), SoundEvents.ANVIL_LAND, SoundCategory.PLAYERS, 0.5F, 1.5F);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPotionApplicable(PotionEvent.PotionApplicableEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity == null || entity.level.isClientSide || event.getPotionEffect() == null) {
            return;
        }
        if (event.getPotionEffect().getEffect().getCategory() == EffectType.HARMFUL
            && isDebuffImmune(entity, entity.level.getGameTime())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onPotionAdded(PotionEvent.PotionAddedEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity == null || entity.level.isClientSide || event.getPotionEffect() == null) {
            return;
        }
        EffectInstance inst = event.getPotionEffect();
        if (inst.getEffect().getCategory() == EffectType.HARMFUL && inst.getDuration() > 4) {
            int reduced = adjustNegativeEffectDuration(entity, inst.getDuration());
            if (reduced < inst.getDuration()) {
                shrinkEffectDurationInPlace(inst, reduced);
            }
        } else if (inst.getEffect().getCategory() == EffectType.BENEFICIAL && !inst.isAmbient() && inst.getDuration() >= 20) {
            net.minecraft.nbt.CompoundNBT tag = entity.getPersistentData();
            long guardTick = tag.getLong(NBT_POSITIVE_EXTENDED_GUARD);
            long now = entity.level.getGameTime();
            if (guardTick != now) {
                int extended = adjustPositiveEffectDuration(entity, inst.getDuration());
                if (extended > inst.getDuration()) {
                    tag.putLong(NBT_POSITIVE_EXTENDED_GUARD, now);
                    shrinkEffectDurationInPlace(inst, extended);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!NarutoConfig.SPEC.isLoaded() || !NarutoConfig.FOOD_ALLOW_EAT_WHEN_HURT.get()) {
            return;
        }
        PlayerEntity player = event.getPlayer();
        ItemStack stack = event.getItemStack();
        if (player == null || stack.isEmpty() || !stack.getItem().isEdible()) {
            return;
        }
        Food food = stack.getItem().getFoodProperties();
        if (food == null || food.getNutrition() <= 0 || player.abilities.instabuild || !player.isAlive()) {
            return;
        }
        if (player.getHealth() < player.getMaxHealth() && !player.canEat(false)) {
            player.startUsingItem(event.getHand());
            event.setCancellationResult(ActionResultType.CONSUME);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onUseItemFinish(LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntityLiving();
        if (!(entity instanceof ServerPlayerEntity) || entity.level.isClientSide || !entity.isAlive()) {
            return;
        }
        ItemStack stack = event.getItem();
        if (stack.isEmpty() || !stack.getItem().isEdible()) {
            return;
        }
        Food food = stack.getItem().getFoodProperties();
        if (food == null || food.getNutrition() <= 0) {
            return;
        }
        float pctPerNutrition = NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.FOOD_EAT_HEAL_PERCENT_PER_NUTRITION.get().floatValue()
            : 0.50F;
        if (pctPerNutrition > 0.0F && entity.getHealth() < entity.getMaxHealth()) {
            float healAmt = NinjaFormulas.calculateFoodEatHeal(entity.getMaxHealth(), food.getNutrition(), pctPerNutrition);
            if (healAmt > 0.0F) {
                healFromMod((ServerPlayerEntity) entity, healAmt);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity == null || entity.level.isClientSide || event.getAmount() <= 0.0F || !(entity instanceof PlayerEntity)) {
            return;
        }
        PlayerEntity player = (PlayerEntity) entity;
        if (!isInsideModHealScope()
            && !player.hasEffect(Effects.REGENERATION)
            && player.getFoodData().getFoodLevel() >= 18
            && event.getAmount() <= 1.05F) {
            float scaleMult = NarutoConfig.SPEC.isLoaded()
                ? NarutoConfig.FOOD_NATURAL_REGEN_SCALE_MULT.get().floatValue()
                : 0.15F;
            if (scaleMult > 0.0F) {
                event.setAmount(NinjaFormulas.calculateScaledFoodNaturalRegen(
                    event.getAmount(),
                    player.getMaxHealth(),
                    scaleMult
                ));
            }
        }
        NinjaDataCapability.get(player).ifPresent(data -> {
            if (data.hasPassive(PassiveRegistry.SENJU_SEIVA_VITAL)) {
                float bonusPct = NarutoConfig.SENJU_SEIVA_VITAL_HEAL_BONUS_PERCENT.get().floatValue();
                float maxBonusHp = NarutoConfig.SENJU_SEIVA_VITAL_MAX_BONUS_HP_PER_HEAL.get().floatValue();
                event.setAmount(NinjaFormulas.calculateBoostedHealAmount(event.getAmount(), true, bonusPct, maxBonusHp));
            }
        });
    }

    private static void syncAndApply(PlayerEntity player) {
        if (!(player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
        NinjaDataCapability.get(serverPlayer).ifPresent((INinjaData data) -> {
            NinjaStatApplier.apply(serverPlayer, data);
            ModNetwork.syncToPlayer(serverPlayer);
        });
    }
}
