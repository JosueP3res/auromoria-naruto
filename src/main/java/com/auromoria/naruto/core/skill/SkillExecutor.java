package com.auromoria.naruto.core.skill;

import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.ElementalDamageSource;
import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.NinjaDataCapability;
import com.auromoria.naruto.core.NinjaElement;
import com.auromoria.naruto.core.NinjaFormulas;
import com.auromoria.naruto.core.NinjaStat;
import com.auromoria.naruto.core.NinjaStatApplier;
import com.auromoria.naruto.entity.JutsuProjectileEntity;
import com.auromoria.naruto.event.NinjaEvents;
import com.auromoria.naruto.network.ModNetwork;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.server.ServerWorld;

import java.util.List;

public final class SkillExecutor {
    private static final RedstoneParticleData UZUMAKI_CHAIN_PARTICLE = new RedstoneParticleData(0.95F, 0.65F, 0.20F, 1.1F);
    private static final RedstoneParticleData WIND_PARTICLE = new RedstoneParticleData(0.60F, 0.96F, 0.75F, 1.05F);
    private static final RedstoneParticleData LIGHTNING_GOLD_PARTICLE = new RedstoneParticleData(0.98F, 0.90F, 0.25F, 1.15F);
    private static final RedstoneParticleData LIGHTNING_CYAN_PARTICLE = new RedstoneParticleData(0.45F, 0.90F, 1.00F, 1.0F);
    private static final RedstoneParticleData KAI_GOLD_PARTICLE = new RedstoneParticleData(1.00F, 0.86F, 0.30F, 1.15F);
    private static final RedstoneParticleData WOOD_BARK_PARTICLE = new RedstoneParticleData(0.45F, 0.28F, 0.14F, 1.15F);
    private static final RedstoneParticleData WOOD_LEAF_PARTICLE = new RedstoneParticleData(0.24F, 0.72F, 0.34F, 1.15F);
    private static final BlockParticleData STONE_PARTICLE = new BlockParticleData(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState());
    private static final BlockParticleData DIRT_PARTICLE = new BlockParticleData(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState());

    private SkillExecutor() {
    }

    public static void tryToggleDojutsu(ServerPlayerEntity player) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        NinjaDataCapability.get(player).ifPresent(data -> {
            SkillNode dojutsuNode = findPlayerDojutsuNode(data);
            if (dojutsuNode == null || !data.hasSkill(dojutsuNode.getId()) || !dojutsuNode.meetsClanRequirement(data)) {
                player.displayClientMessage(
                    new StringTextComponent("Você precisa liberar seu Dōjutsu (Sharingan/Byakugan) na Skill Tree [K].").withStyle(TextFormatting.YELLOW),
                    true
                );
                return;
            }
            handleToggle(player, data, dojutsuNode, player.level.getGameTime());
        });
    }

    private static SkillNode findPlayerDojutsuNode(INinjaData data) {
        SkillNode sharingan = SkillRegistry.get(SkillRegistry.UCHIHA_SHARINGAN);
        if (sharingan != null && sharingan.meetsClanRequirement(data) && data.hasSkill(sharingan.getId())) {
            return sharingan;
        }
        SkillNode byakugan = SkillRegistry.get(SkillRegistry.HYUGA_BYAKUGAN);
        if (byakugan != null && byakugan.meetsClanRequirement(data) && data.hasSkill(byakugan.getId())) {
            return byakugan;
        }
        for (SkillNode node : SkillRegistry.all()) {
            if (node.isDojutsuToggle() && node.meetsClanRequirement(data)) {
                return node;
            }
        }
        return null;
    }

    public static void tryCastSelected(ServerPlayerEntity player) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        NinjaDataCapability.get(player).ifPresent(data -> {
            String selectedId = data.getSelectedSkillId();
            SkillNode node = SkillRegistry.get(selectedId);
            if (node == null || !data.hasSkill(selectedId) || !node.isSelectable() || !node.meetsClanRequirement(data)) {
                player.displayClientMessage(
                    new StringTextComponent("Nenhum Jutsu selecionado. Abra [K] -> Skill Tree para liberar.").withStyle(TextFormatting.YELLOW),
                    true
                );
                return;
            }

            long now = player.level.getGameTime();
            if (NinjaEvents.isTenketsuSealed(player, now)) {
                double remSec = NinjaEvents.getRemainingTenketsuSealSeconds(player, now);
                player.displayClientMessage(
                    new StringTextComponent(String.format("Tenketsu selados! Jutsus bloqueados (%.1fs).", remSec)).withStyle(TextFormatting.DARK_AQUA),
                    true
                );
                return;
            }
            if ((SkillRegistry.KAWARIMI.equals(node.getId())
                || SkillRegistry.SHUNSHIN.equals(node.getId())
                || SkillRegistry.UCHIHA_CHIDORI.equals(node.getId()))
                && NinjaEvents.isContainmentSealed(player, now)) {
                double remSec = NinjaEvents.getRemainingContainmentSeconds(player, now);
                player.displayClientMessage(
                    new StringTextComponent(String.format("Selo de Contenção! %s bloqueado (%.1fs).", node.getName(), remSec)).withStyle(TextFormatting.GOLD),
                    true
                );
                return;
            }
            if (node.getKind() == SkillNode.Kind.TOGGLE) {
                player.displayClientMessage(
                    new StringTextComponent("Use [G] para ativar ou desativar " + node.getName() + ".").withStyle(TextFormatting.YELLOW),
                    true
                );
                return;
            }
            if (SkillRegistry.SENJU_MODO_ASHURA.equals(node.getId()) && data.isAshuraModeActive()) {
                data.setAshuraModeActive(false);
                NinjaStatApplier.applyAshuraModeSlow(player, false);
                ModNetwork.syncSkillState(player, data);
                player.displayClientMessage(
                    new StringTextComponent("Modo Ashura desativado.").withStyle(TextFormatting.GRAY),
                    true
                );
                return;
            }

            int cdRemaining = data.getRemainingCooldownSeconds(node.getId(), now);
            if (cdRemaining > 0) {
                player.displayClientMessage(
                    new StringTextComponent(node.getName() + " em recarga (" + cdRemaining + "s).").withStyle(TextFormatting.RED),
                    true
                );
                return;
            }

            if (!validateActiveCast(player, data, node, now)) {
                return;
            }

            NinjaEvents.tryTriggerAwakenedBlood(player, data, now);

            float chakraCost = SkillRegistry.getEffectiveChakraCost(node, data) * data.getConsecutiveCastCostMultiplier(now);
            if (!data.consumeChakra(chakraCost)) {
                player.displayClientMessage(
                    new StringTextComponent("Chakra insuficiente para " + node.getName() + "!").withStyle(TextFormatting.RED),
                    true
                );
                return;
            }

            boolean casted = executeActive(player, data, node, now);
            if (casted) {
                data.recordJutsuCast(now);
                long combatTimeout = Math.max(20L, Math.round(NarutoConfig.UZUMAKI_LONGA_JORNADA_COMBAT_TIMEOUT_SEC.get() * 20.0D));
                data.markInCombat(now, combatTimeout);
                int baseCdTicks = SkillRegistry.getEffectiveCooldownTicks(node);
                int effectiveCdTicks = Math.max(10, Math.round(baseCdTicks * data.getEffectiveCooldownMultiplierForSkill(node.getId())));
                data.setSkillCooldownUntil(node.getId(), now + effectiveCdTicks);
                ModNetwork.syncChakra(player, data);
                ModNetwork.syncSkillState(player, data);
            }
        });
    }

    private static void handleToggle(ServerPlayerEntity player, INinjaData data, SkillNode node, long now) {
        boolean isSharingan = SkillRegistry.UCHIHA_SHARINGAN.equals(node.getId());
        boolean currentlyActive = isSharingan ? data.isSharinganActive() : data.isByakuganActive();

        if (currentlyActive) {
            if (isSharingan) {
                data.setSharinganActive(false);
            } else {
                data.setByakuganActive(false);
            }
            NinjaStatApplier.apply(player, data);
            ModNetwork.syncSkillState(player, data);
            player.displayClientMessage(
                new StringTextComponent(node.getName() + " desativado.").withStyle(TextFormatting.GRAY),
                true
            );
            return;
        }

        if (NinjaEvents.isTenketsuSealed(player, now)) {
            double remSec = NinjaEvents.getRemainingTenketsuSealSeconds(player, now);
            player.displayClientMessage(
                new StringTextComponent(String.format("Tenketsu selados! Não é possível ativar %s agora (%.1fs).", node.getName(), remSec)).withStyle(TextFormatting.DARK_AQUA),
                true
            );
            return;
        }

        int cdRemaining = data.getRemainingCooldownSeconds(node.getId(), now);
        if (cdRemaining > 0) {
            player.displayClientMessage(
                new StringTextComponent(node.getName() + " em recarga (" + cdRemaining + "s).").withStyle(TextFormatting.RED),
                true
            );
            return;
        }

        float toggleCost = SkillRegistry.getEffectiveChakraCost(node, data) * data.getConsecutiveCastCostMultiplier(now);
        if (!data.consumeChakra(toggleCost)) {
            player.displayClientMessage(
                new StringTextComponent("Chakra insuficiente para ativar " + node.getName() + "!").withStyle(TextFormatting.RED),
                true
            );
            return;
        }
        data.recordJutsuCast(now);

        if (isSharingan) {
            data.setSharinganActive(true);
            data.setSharinganExpireTick(0L);
        } else {
            data.setByakuganActive(true);
        }
        int baseCdTicks = SkillRegistry.getEffectiveCooldownTicks(node);
        data.setSkillCooldownUntil(node.getId(), now + Math.max(10, Math.round(baseCdTicks * data.getCooldownMultiplier())));
        NinjaStatApplier.apply(player, data);
        ModNetwork.syncChakra(player, data);
        ModNetwork.syncSkillState(player, data);

        player.level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.8F, 1.4F);
        player.displayClientMessage(
            new StringTextComponent(node.getName() + " ATIVADO! ([G] para desativar)").withStyle(isSharingan ? TextFormatting.RED : TextFormatting.AQUA),
            true
        );
    }

    private static boolean executeActive(ServerPlayerEntity player, INinjaData data, SkillNode node, long now) {
        switch (node.getId()) {
            case SkillRegistry.KAWARIMI:
                return castKawarimi(player);
            case SkillRegistry.KATON_BOLA_FOGO:
                return castFireball(player, data);
            case SkillRegistry.KATON_FLOR_FENIX:
                return castPhoenixFlower(player, data);
            case SkillRegistry.KATON_DRAGAO_FOGO:
                return castFireDragon(player, data);
            case SkillRegistry.UCHIHA_GENJUTSU_ILUSAO:
                return castGenjutsuIlusao(player, data, now);
            case SkillRegistry.UCHIHA_ESPELHO_CHAKRA:
                return castChakraMirror(player, data, now);
            case SkillRegistry.UCHIHA_CHIDORI:
                return castChidori(player, data);
            case SkillRegistry.SUITON_BALA_AGUA:
                return castWaterBall(player, data);
            case SkillRegistry.SUITON_DRAGAO_AGUA:
                return castWaterDragon(player, data);
            case SkillRegistry.FUTON_LAMINA_VENTO:
                return castWindBlade(player, data);
            case SkillRegistry.FUTON_GRANDE_AVANCO:
                return castGreatBreakthrough(player, data);
            case SkillRegistry.DOTON_ARMADURA_PEDRA:
                return castStoneArmor(player, data, now);
            case SkillRegistry.DOTON_TREMOR:
                return castEarthTremor(player, data);
            case SkillRegistry.RAITON_DESCARGA_ESTATICA:
                return castLightningDischarge(player, data);
            case SkillRegistry.RAITON_LANCA_RELAMPAGO:
                return castLightningLance(player, data);
            case SkillRegistry.SHUNSHIN:
                return castShunshin(player, data, now);
            case SkillRegistry.KAI:
                return castKai(player);
            case SkillRegistry.TAIJUTSU_SHURIKEN:
                return castShuriken(player, data);
            case SkillRegistry.TAIJUTSU_FURACAO:
                return castLeafHurricane(player, data);
            case SkillRegistry.RASENGAN:
                return castRasengan(player, data, now);
            case SkillRegistry.UZUMAKI_CORRENTES:
                return castUzumakiChains(player, data);
            case SkillRegistry.UZUMAKI_SELO_CONTENCAO:
                return castUzumakiSeloContencao(player, data, now);
            case SkillRegistry.UZUMAKI_ANCORAGEM:
                return castUzumakiAncoragem(player, data, now);
            case SkillRegistry.UZUMAKI_SELO_ABSORCAO:
                return castUzumakiSeloAbsorcao(player, data);
            case SkillRegistry.UZUMAKI_RASENGAN_GIGANTE:
                return castUzumakiRasenganGigante(player, data, now);
            case SkillRegistry.UZUMAKI_FOLEGO:
                return castUzumakiFolego(player, data, now);
            case SkillRegistry.SENJU_VITALIDADE_FLORESTA:
                return castSenjuVitality(player, data);
            case SkillRegistry.SENJU_MOKUTON_RAIZES:
                return castMokutonRaizes(player);
            case SkillRegistry.SENJU_MOKUTON_ESCUDO:
                return castMokutonEscudo(player, data, now);
            case SkillRegistry.SENJU_MOKUTON_LANCA:
                return castMokutonLanca(player, data);
            case SkillRegistry.SENJU_MOKUTON_FLORESTA:
                return castMokutonFloresta(player, data, now);
            case SkillRegistry.SENJU_MODO_ASHURA:
                return castAshuraModeOn(player, data);
            case SkillRegistry.HYUGA_PALMA_SELAMENTO:
                return castPalmaSelamento(player, data, now);
            case SkillRegistry.HYUGA_64_PALMAS:
                return cast64Palmas(player, data, now);
            case SkillRegistry.HYUGA_KAITEN:
                return castKaiten(player, data, now);
            case SkillRegistry.HYUGA_PALMA_VACUO:
                return castVacuumPalm(player, data);
            case SkillRegistry.HYUGA_VISAO_TOTAL:
                return castVisaoTotal(player);
            default:
                return false;
        }
    }

    private static boolean castKawarimi(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.level;
        double oldX = player.getX();
        double oldY = player.getY();
        double oldZ = player.getZ();

        Vector3d look = player.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        if (look.lengthSqr() < 0.01D) {
            look = new Vector3d(0.0D, 0.0D, 1.0D);
        }
        look = look.normalize();

        // Tenta recuar para longe do perigo (ou avançar se trás estiver bloqueado)
        Vector3d targetPos = findSafeTeleportSpot(world, player, look.scale(-1.0D), 6);
        if (targetPos == null) {
            targetPos = findSafeTeleportSpot(world, player, look, 5);
        }

        world.sendParticles(ParticleTypes.CLOUD, oldX, oldY + 1.0D, oldZ, 24, 0.45D, 0.6D, 0.45D, 0.04D);
        world.playSound(null, new BlockPos(oldX, oldY, oldZ), SoundEvents.WOOD_PLACE, SoundCategory.PLAYERS, 1.0F, 0.9F);

        if (targetPos != null) {
            player.teleportTo(targetPos.x, targetPos.y, targetPos.z);
            world.sendParticles(ParticleTypes.CLOUD, targetPos.x, targetPos.y + 0.8D, targetPos.z, 12, 0.3D, 0.4D, 0.3D, 0.03D);
        }

        player.addEffect(new EffectInstance(Effects.INVISIBILITY, 30, 0, false, false));
        player.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 40, 1, false, true));
        player.displayClientMessage(new StringTextComponent("Kawarimi no Jutsu!").withStyle(TextFormatting.GOLD), true);
        return true;
    }

    private static Vector3d findSafeTeleportSpot(ServerWorld world, ServerPlayerEntity player, Vector3d dir, int maxDist) {
        for (int dist = maxDist; dist >= 2; dist--) {
            double x = player.getX() + dir.x * dist;
            double z = player.getZ() + dir.z * dist;
            for (int dy = 1; dy >= -1; dy--) {
                BlockPos feet = new BlockPos(x, player.getY() + dy, z);
                BlockPos head = feet.above();
                BlockState feetState = world.getBlockState(feet);
                BlockState headState = world.getBlockState(head);
                if (!feetState.getMaterial().blocksMotion() && !headState.getMaterial().blocksMotion()) {
                    return new Vector3d(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D);
                }
            }
        }
        return null;
    }

    private static float getCombatNinjutsuMultiplier(ServerPlayerEntity player, INinjaData data) {
        long now = player.level.getGameTime();
        float suppPct = NinjaEvents.getActiveNinjutsuSuppressionPercent(player, now);
        return NinjaFormulas.applyNinjutsuSuppression(data.getEffectiveNinjutsuMultiplier(now), suppPct);
    }

    private static float getCombatPassiveNinjutsuMultiplier(ServerPlayerEntity player, INinjaData data) {
        long now = player.level.getGameTime();
        float suppPct = NinjaEvents.getActiveNinjutsuSuppressionPercent(player, now);
        return NinjaFormulas.applyNinjutsuSuppression(data.getEffectivePassiveNinjutsuFlatMultiplier(now), suppPct);
    }

    private static boolean validateActiveCast(ServerPlayerEntity player, INinjaData data, SkillNode node, long now) {
        String id = node.getId();
        if (SkillRegistry.UCHIHA_GENJUTSU_ILUSAO.equals(id)) {
            if (!data.isSharinganActive()) {
                player.displayClientMessage(new StringTextComponent("Genjutsu: Ilusão Sombria exige Sharingan ativo!").withStyle(TextFormatting.RED), true);
                return false;
            }
            LivingEntity target = findGenjutsuTarget(player, NarutoConfig.GENJUTSU_ILUSAO_RANGE.get());
            if (target == null) {
                player.displayClientMessage(new StringTextComponent("Nenhum alvo na mira a até 12 blocos!").withStyle(TextFormatting.YELLOW), true);
                return false;
            }
            if (NinjaEvents.isDebuffImmune(target, now) || NinjaEvents.isGenjutsuImmune(target, now)) {
                player.displayClientMessage(new StringTextComponent(target.getName().getString() + " está imune a Genjutsu!").withStyle(TextFormatting.GRAY), true);
                return false;
            }
        } else if (SkillRegistry.UCHIHA_ESPELHO_CHAKRA.equals(id)) {
            if (!data.isSharinganActive()) {
                player.displayClientMessage(new StringTextComponent("Espelho de Chakra exige Sharingan ativo!").withStyle(TextFormatting.RED), true);
                return false;
            }
        } else if (SkillRegistry.HYUGA_PALMA_SELAMENTO.equals(id)) {
            if (!data.isByakuganActive()) {
                player.displayClientMessage(new StringTextComponent("Palma de Selamento exige Byakugan ativo!").withStyle(TextFormatting.RED), true);
                return false;
            }
            LivingEntity target = findTargetInLookCone(player, NarutoConfig.SEALING_PALM_RANGE.get(), 0.75D);
            if (target == null) {
                player.displayClientMessage(new StringTextComponent("Nenhum alvo ao alcance da Palma de Selamento!").withStyle(TextFormatting.YELLOW), true);
                return false;
            }
            if (NinjaEvents.isDebuffImmune(target, now) || NinjaEvents.isSealingPalmImmune(target, now)) {
                player.displayClientMessage(new StringTextComponent(target.getName().getString() + " está imune à Palma de Selamento!").withStyle(TextFormatting.GRAY), true);
                return false;
            }
        } else if (SkillRegistry.HYUGA_64_PALMAS.equals(id)) {
            if (!data.isByakuganActive()) {
                player.displayClientMessage(new StringTextComponent("64 Palmas exige Byakugan ativo!").withStyle(TextFormatting.RED), true);
                return false;
            }
            LivingEntity target = findTargetInLookCone(player, NarutoConfig.PALMAS_64_RANGE.get(), 1.2D);
            if (target == null) {
                player.displayClientMessage(new StringTextComponent("Nenhum alvo ao alcance de 64 Palmas!").withStyle(TextFormatting.YELLOW), true);
                return false;
            }
        } else if (SkillRegistry.UZUMAKI_SELO_CONTENCAO.equals(id)) {
            LivingEntity target = findTargetInLookCone(player, NarutoConfig.UZUMAKI_SELO_CONTENCAO_RANGE.get(), 0.85D);
            if (target == null) {
                player.displayClientMessage(new StringTextComponent("Nenhum alvo na mira a até 8 blocos!").withStyle(TextFormatting.YELLOW), true);
                return false;
            }
            if (NinjaEvents.isDebuffImmune(target, now) || NinjaEvents.isContainmentImmune(target, now)) {
                player.displayClientMessage(new StringTextComponent(target.getName().getString() + " está imune ao Selo de Contenção!").withStyle(TextFormatting.GRAY), true);
                return false;
            }
        } else if (SkillRegistry.UZUMAKI_ANCORAGEM.equals(id)) {
            LivingEntity target = findTargetInLookCone(player, NarutoConfig.UZUMAKI_ANCORAGEM_CAST_RANGE.get(), 0.85D);
            if (target == null) {
                player.displayClientMessage(new StringTextComponent("Nenhum alvo na mira para Ancoragem!").withStyle(TextFormatting.YELLOW), true);
                return false;
            }
            if (NinjaEvents.isDebuffImmune(target, now)) {
                player.displayClientMessage(new StringTextComponent(target.getName().getString() + " está imune a controles!").withStyle(TextFormatting.GRAY), true);
                return false;
            }
        } else if (SkillRegistry.UZUMAKI_SELO_ABSORCAO.equals(id)) {
            LivingEntity target = findTargetInLookCone(player, NarutoConfig.UZUMAKI_SELO_ABSORCAO_RANGE.get(), 0.75D);
            if (target == null) {
                player.displayClientMessage(new StringTextComponent("Aproxime-se do alvo (3 blocos) para Selo de Absorção!").withStyle(TextFormatting.YELLOW), true);
                return false;
            }
        } else if (SkillRegistry.SENJU_MOKUTON_RAIZES.equals(id)) {
            LivingEntity target = findTargetInLookCone(player, NarutoConfig.SENJU_MOKUTON_RAIZES_RANGE.get(), 0.85D);
            if (target == null) {
                player.displayClientMessage(new StringTextComponent("Nenhum alvo na mira a até 8 blocos!").withStyle(TextFormatting.YELLOW), true);
                return false;
            }
            if (NinjaEvents.isDebuffImmune(target, now) || NinjaEvents.isMokutonRootImmune(target, now)) {
                player.displayClientMessage(new StringTextComponent(target.getName().getString() + " está imune às Raízes Prisioneiras!").withStyle(TextFormatting.GRAY), true);
                return false;
            }
        }
        return true;
    }

    private static LivingEntity findGenjutsuTarget(ServerPlayerEntity player, double maxRange) {
        return findTargetInLookCone(player, maxRange, 0.85D);
    }

    private static LivingEntity findTargetInLookCone(ServerPlayerEntity player, double maxRange, double boxInflate) {
        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d look = player.getLookAngle().normalize();
        Vector3d maxEnd = eye.add(look.scale(maxRange));
        BlockRayTraceResult wall = player.level.clip(new RayTraceContext(
            eye, maxEnd, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, player
        ));
        double effectiveRange = wall.getType() == RayTraceResult.Type.MISS ? maxRange : eye.distanceTo(wall.getLocation());

        AxisAlignedBB area = player.getBoundingBox().inflate(maxRange);
        List<LivingEntity> candidates = player.level.getEntitiesOfClass(LivingEntity.class, area);
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity cand : candidates) {
            if (cand == player || !cand.isAlive()) {
                continue;
            }
            if (cand instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
                continue;
            }
            double dist = eye.distanceTo(cand.getEyePosition(1.0F));
            if (dist > effectiveRange) {
                continue;
            }
            if (!cand.getBoundingBox().inflate(boxInflate).clip(eye, eye.add(look.scale(effectiveRange))).isPresent()) {
                continue;
            }
            if (dist < bestDist) {
                bestDist = dist;
                best = cand;
            }
        }
        return best;
    }

    private static boolean castFireball(ServerPlayerEntity player, INinjaData data) {
        float damage = NinjaFormulas.calculateFireballDamage(
            NarutoConfig.FIREBALL_DAMAGE_BASE.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        JutsuProjectileEntity proj = new JutsuProjectileEntity(
            player.level, player, JutsuProjectileEntity.KIND_FIREBALL, damage, (float) NinjaEvents.adjustAreaRadius(player, 3.0D)
        );
        proj.setPos(player.getX(), player.getEyeY() - 0.15D, player.getZ());
        proj.shootFromRotation(player, player.xRot, player.yRot, 0.0F, 1.45F, 0.5F);
        player.level.addFreshEntity(proj);
        player.level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundCategory.PLAYERS, 1.0F, 0.85F);
        player.displayClientMessage(new StringTextComponent("Katon: Gōkakyū no Jutsu!").withStyle(TextFormatting.GOLD), true);
        return true;
    }

    private static boolean castPhoenixFlower(ServerPlayerEntity player, INinjaData data) {
        float damagePerBall = NinjaFormulas.calculatePhoenixBallDamage(
            NarutoConfig.PHOENIX_DAMAGE_PER_HIT.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        float speed = NarutoConfig.PHOENIX_PROJECTILE_SPEED.get().floatValue();
        float[] yawOffsets = {-12.0F, -6.0F, 0.0F, 6.0F, 12.0F};
        for (float offset : yawOffsets) {
            JutsuProjectileEntity proj = new JutsuProjectileEntity(
                player.level, player, JutsuProjectileEntity.KIND_PHOENIX, damagePerBall, 1.2F
            );
            proj.setPos(player.getX(), player.getEyeY() - 0.15D, player.getZ());
            proj.shootFromRotation(player, player.xRot, player.yRot + offset, 0.0F, speed, 1.0F);
            player.level.addFreshEntity(proj);
        }
        player.level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundCategory.PLAYERS, 1.0F, 1.25F);
        player.displayClientMessage(new StringTextComponent("Katon: Hōsenka no Jutsu!").withStyle(TextFormatting.RED), true);
        return true;
    }

    private static boolean castFireDragon(ServerPlayerEntity player, INinjaData data) {
        float damage = NinjaFormulas.calculateFireDragonDamage(
            NarutoConfig.FIRE_DRAGON_DAMAGE_BASE.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        float speed = NarutoConfig.FIRE_DRAGON_PROJECTILE_SPEED.get().floatValue();
        float radius = (float) NinjaEvents.adjustAreaRadius(player, NarutoConfig.FIRE_DRAGON_AREA_RADIUS.get());
        JutsuProjectileEntity proj = new JutsuProjectileEntity(
            player.level, player, JutsuProjectileEntity.KIND_FIRE_DRAGON, damage, radius
        );
        proj.setPos(player.getX(), player.getEyeY() - 0.15D, player.getZ());
        proj.shootFromRotation(player, player.xRot, player.yRot, 0.0F, speed, 0.3F);
        player.level.addFreshEntity(proj);
        player.level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundCategory.PLAYERS, 1.2F, 0.65F);
        player.displayClientMessage(new StringTextComponent("Katon: Ryūka no Jutsu (Dragão de Fogo)!").withStyle(TextFormatting.RED, TextFormatting.BOLD), true);
        return true;
    }

    private static boolean castGenjutsuIlusao(ServerPlayerEntity player, INinjaData data, long now) {
        LivingEntity target = findGenjutsuTarget(player, NarutoConfig.GENJUTSU_ILUSAO_RANGE.get());
        if (target == null || NinjaEvents.isDebuffImmune(target, now) || NinjaEvents.isGenjutsuImmune(target, now)) {
            return false;
        }
        int rawBlindTicks = Math.max(2, (int) Math.round(NarutoConfig.GENJUTSU_ILUSAO_BLIND_SEC.get() * 20.0D));
        int adjBlindTicks = NinjaEvents.adjustNegativeEffectDuration(target, rawBlindTicks);
        target.addEffect(new EffectInstance(Effects.BLINDNESS, adjBlindTicks, 0));

        float slowPct = NarutoConfig.GENJUTSU_ILUSAO_SLOW_PERCENT.get().floatValue();
        int rawSlowTicks = Math.max(0, (int) Math.round(NarutoConfig.GENJUTSU_ILUSAO_SLOW_SEC.get() * 20.0D));
        int slowTicks = NinjaEvents.adjustControlDuration(player, rawSlowTicks);
        NinjaEvents.applyCustomSlow(target, slowPct, slowTicks);

        int immuneTicks = Math.max(0, (int) Math.round(NarutoConfig.GENJUTSU_ILUSAO_IMMUNITY_SEC.get() * 20.0D));
        NinjaEvents.grantGenjutsuImmunity(target, immuneTicks);

        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            RedstoneParticleData crimson = new RedstoneParticleData(0.85F, 0.08F, 0.25F, 1.3F);
            world.sendParticles(crimson, target.getX(), target.getEyeY(), target.getZ(), 28, 0.45D, 0.45D, 0.45D, 0.04D);
            world.playSound(null, target.blockPosition(), SoundEvents.ENDERMAN_SCREAM, SoundCategory.PLAYERS, 0.7F, 1.4F);
        }
        if (target instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity) target).displayClientMessage(
                new StringTextComponent("Você caiu em Genjutsu: Ilusão Sombria!").withStyle(TextFormatting.DARK_RED),
                true
            );
        }
        player.displayClientMessage(new StringTextComponent("Genjutsu: Ilusão Sombria em " + target.getName().getString() + "!").withStyle(TextFormatting.DARK_RED), true);
        return true;
    }

    private static boolean castChakraMirror(ServerPlayerEntity player, INinjaData data, long now) {
        long durTicks = Math.max(5L, NinjaEvents.adjustPositiveEffectDuration(
            player, (int) Math.round(NarutoConfig.CHAKRA_MIRROR_DURATION_SEC.get() * 20.0D)
        ));
        data.setChakraMirrorExpireTick(now + durTicks);
        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            RedstoneParticleData mirrorCrimson = new RedstoneParticleData(0.95F, 0.20F, 0.45F, 1.2F);
            world.sendParticles(mirrorCrimson, player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.55D, 0.65D, 0.55D, 0.05D);
            world.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 0.9F, 1.5F);
        }
        player.displayClientMessage(new StringTextComponent("Espelho de Chakra ativo (2.5s)!").withStyle(TextFormatting.LIGHT_PURPLE, TextFormatting.BOLD), true);
        return true;
    }

    private static boolean castChidori(ServerPlayerEntity player, INinjaData data) {
        ServerWorld world = (ServerWorld) player.level;
        float damage = NinjaFormulas.calculateChidoriDamage(
            NarutoConfig.CHIDORI_DAMAGE_BASE.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        double oldX = player.getX();
        double oldY = player.getY();
        double oldZ = player.getZ();
        double maxDist = NarutoConfig.CHIDORI_RANGE.get();
        Vector3d look = player.getLookAngle().normalize();

        Vector3d bestSpot = new Vector3d(oldX, oldY, oldZ);
        int steps = Math.max(4, (int) Math.round(maxDist * 2.0D));
        for (int i = 1; i <= steps; i++) {
            double dist = (maxDist * i) / steps;
            double tx = oldX + look.x * dist;
            double ty = oldY + look.y * dist;
            double tz = oldZ + look.z * dist;

            BlockPos candidate = null;
            for (int dy = 0; dy >= -1; dy--) {
                BlockPos feet = new BlockPos(tx, ty + dy, tz);
                BlockPos head = feet.above();
                if (!world.getBlockState(feet).getMaterial().blocksMotion()
                    && !world.getBlockState(head).getMaterial().blocksMotion()) {
                    candidate = feet;
                    break;
                }
            }
            if (candidate == null) {
                break;
            }
            bestSpot = new Vector3d(tx, candidate.getY(), tz);
        }

        Vector3d startEye = new Vector3d(oldX, oldY + 1.0D, oldZ);
        Vector3d endEye = bestSpot.add(0.0D, 1.0D, 0.0D);

        if (bestSpot.distanceToSqr(oldX, oldY, oldZ) > 0.05D) {
            player.teleportTo(bestSpot.x, bestSpot.y, bestSpot.z);
            player.fallDistance = 0.0F;
        }

        AxisAlignedBB sweepBox = new AxisAlignedBB(startEye, endEye).inflate(2.0D);
        List<LivingEntity> candidates = world.getEntitiesOfClass(LivingEntity.class, sweepBox);
        DamageSource source = new ElementalDamageSource("indirectMagic", player, player, NinjaElement.RAITON);
        for (LivingEntity target : candidates) {
            if (target == player || !target.isAlive()) {
                continue;
            }
            if (target instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
                continue;
            }
            boolean alongPath = target.getBoundingBox().inflate(0.9D).clip(startEye, endEye).isPresent();
            boolean nearArrival = target.distanceToSqr(bestSpot.x, bestSpot.y, bestSpot.z) <= 4.84D; // <= 2.2 blocos
            if (!alongPath && !nearArrival) {
                continue;
            }
            if (target.hurt(source, damage)) {
                world.sendParticles(LIGHTNING_CYAN_PARTICLE, target.getX(), target.getY() + 1.0D, target.getZ(), 20, 0.45D, 0.55D, 0.45D, 0.08D);
                world.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + 1.0D, target.getZ(), 10, 0.3D, 0.4D, 0.3D, 0.06D);
            }
        }

        Vector3d delta = endEye.subtract(startEye);
        for (int i = 0; i <= 12; i++) {
            Vector3d pt = startEye.add(delta.scale(i / 12.0D));
            world.sendParticles(LIGHTNING_CYAN_PARTICLE, pt.x, pt.y, pt.z, 3, 0.18D, 0.22D, 0.18D, 0.02D);
            if (i % 2 == 0) {
                world.sendParticles(ParticleTypes.END_ROD, pt.x, pt.y, pt.z, 1, 0.1D, 0.1D, 0.1D, 0.01D);
            }
        }
        world.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundCategory.PLAYERS, 0.9F, 1.4F);
        player.displayClientMessage(new StringTextComponent("Raiton: Chidori!").withStyle(TextFormatting.AQUA, TextFormatting.BOLD), true);
        return true;
    }

    private static boolean castWaterBall(ServerPlayerEntity player, INinjaData data) {
        player.clearFire();
        float damage = NinjaFormulas.calculateWaterBallDamage(
            NarutoConfig.WATER_BALL_DAMAGE_BASE.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        JutsuProjectileEntity proj = new JutsuProjectileEntity(
            player.level, player, JutsuProjectileEntity.KIND_WATER_BALL, damage, (float) NinjaEvents.adjustAreaRadius(player, 2.2D)
        );
        proj.setPos(player.getX(), player.getEyeY() - 0.15D, player.getZ());
        proj.shootFromRotation(player, player.xRot, player.yRot, 0.0F, 1.55F, 0.5F);
        player.level.addFreshEntity(proj);
        player.level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundCategory.PLAYERS, 1.0F, 1.1F);
        player.displayClientMessage(new StringTextComponent("Suiton: Teppōdama!").withStyle(TextFormatting.AQUA), true);
        return true;
    }

    private static boolean castWaterDragon(ServerPlayerEntity player, INinjaData data) {
        player.clearFire();
        float damage = NinjaFormulas.calculateWaterDragonDamage(
            NarutoConfig.WATER_DRAGON_DAMAGE_BASE.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        float speed = NarutoConfig.WATER_DRAGON_PROJECTILE_SPEED.get().floatValue();
        float radius = (float) NinjaEvents.adjustAreaRadius(player, NarutoConfig.WATER_DRAGON_AREA_RADIUS.get());
        JutsuProjectileEntity proj = new JutsuProjectileEntity(
            player.level, player, JutsuProjectileEntity.KIND_WATER_DRAGON, damage, radius
        );
        proj.setPos(player.getX(), player.getEyeY() - 0.15D, player.getZ());
        proj.shootFromRotation(player, player.xRot, player.yRot, 0.0F, speed, 0.5F);
        player.level.addFreshEntity(proj);
        player.level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundCategory.PLAYERS, 1.2F, 0.85F);
        player.displayClientMessage(new StringTextComponent("Suiton: Suiryūdan no Jutsu!").withStyle(TextFormatting.BLUE), true);
        return true;
    }

    private static boolean castWindBlade(ServerPlayerEntity player, INinjaData data) {
        float damage = NinjaFormulas.calculateWindBladeDamage(
            NarutoConfig.WIND_BLADE_DAMAGE_BASE.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        float speed = NarutoConfig.WIND_BLADE_PROJECTILE_SPEED.get().floatValue();
        float radius = NarutoConfig.WIND_BLADE_AREA_RADIUS.get().floatValue();
        JutsuProjectileEntity proj = new JutsuProjectileEntity(
            player.level, player, JutsuProjectileEntity.KIND_WIND_BLADE, damage, radius
        );
        proj.setPos(player.getX(), player.getEyeY() - 0.12D, player.getZ());
        proj.shootFromRotation(player, player.xRot, player.yRot, 0.0F, speed, 0.2F);
        player.level.addFreshEntity(proj);
        player.level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 1.5F);
        player.displayClientMessage(new StringTextComponent("Fūton: Lâmina de Vento!").withStyle(TextFormatting.GREEN), true);
        return true;
    }

    private static boolean castGreatBreakthrough(ServerPlayerEntity player, INinjaData data) {
        ServerWorld world = (ServerWorld) player.level;
        float damage = NinjaFormulas.calculateGreatBreakthroughDamage(
            NarutoConfig.GREAT_BREAKTHROUGH_DAMAGE_BASE.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        double range = NinjaEvents.adjustAreaRadius(player, NarutoConfig.GREAT_BREAKTHROUGH_RANGE.get());
        double pushStrength = NarutoConfig.GREAT_BREAKTHROUGH_PUSH.get();

        Vector3d look = player.getLookAngle();
        Vector3d eye = player.getEyePosition(1.0F);
        AxisAlignedBB area = player.getBoundingBox().inflate(range);
        List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class, area);
        DamageSource source = new ElementalDamageSource("indirectMagic", player, player, NinjaElement.FUTON);

        for (LivingEntity target : targets) {
            if (target == player || !target.isAlive() || target.distanceTo(player) > range) {
                continue;
            }
            if (target instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
                continue;
            }
            Vector3d toTarget = target.getEyePosition(1.0F).subtract(eye);
            if (toTarget.lengthSqr() > 0.001D && toTarget.normalize().dot(look) < 0.45D) {
                continue;
            }
            if (!target.hurt(source, damage)) {
                continue;
            }
            Vector3d push = target.position().subtract(player.position());
            Vector3d horiz = new Vector3d(push.x, 0.0D, push.z);
            if (horiz.lengthSqr() < 0.001D) {
                horiz = new Vector3d(look.x, 0.0D, look.z);
            }
            if (horiz.lengthSqr() > 0.001D) {
                horiz = horiz.normalize();
                NinjaEvents.applyScaledPush(target, horiz.x * pushStrength, 0.40D, horiz.z * pushStrength);
            }
        }

        // Partículas em cone frontal
        for (int step = 1; step <= 5; step++) {
            double dist = (range / 5.0D) * step;
            double spread = 0.25D + step * 0.28D;
            Vector3d pt = eye.add(look.scale(dist));
            world.sendParticles(ParticleTypes.CLOUD, pt.x, pt.y - 0.15D, pt.z, 5, spread, spread * 0.6D, spread, 0.04D);
            world.sendParticles(WIND_PARTICLE, pt.x, pt.y - 0.15D, pt.z, 4, spread, spread * 0.6D, spread, 0.02D);
        }
        world.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundCategory.PLAYERS, 1.0F, 1.25F);
        player.displayClientMessage(new StringTextComponent("Fūton: Grande Avanço!").withStyle(TextFormatting.GREEN), true);
        return true;
    }

    private static boolean castStoneArmor(ServerPlayerEntity player, INinjaData data, long now) {
        ServerWorld world = (ServerWorld) player.level;
        long durTicks = Math.max(10L, NinjaEvents.adjustPositiveEffectDuration(
            player, (int) Math.round(NarutoConfig.STONE_ARMOR_DURATION_SEC.get() * 20.0D)
        ));
        data.setStoneArmorActive(true);
        data.setStoneArmorExpireTick(now + durTicks);
        NinjaStatApplier.applyStoneArmorModifier(player, true);

        world.sendParticles(STONE_PARTICLE, player.getX(), player.getY() + 1.0D, player.getZ(), 28, 0.55D, 0.7D, 0.55D, 0.08D);
        world.playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundCategory.PLAYERS, 0.6F, 0.7F);
        player.displayClientMessage(new StringTextComponent("Doton: Armadura de Pedra ativada!").withStyle(TextFormatting.GRAY, TextFormatting.BOLD), true);
        return true;
    }

    private static boolean castEarthTremor(ServerPlayerEntity player, INinjaData data) {
        ServerWorld world = (ServerWorld) player.level;
        float damage = NinjaFormulas.calculateEarthTremorDamage(
            NarutoConfig.EARTH_TREMOR_DAMAGE_BASE.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        double radius = NinjaEvents.adjustAreaRadius(player, NarutoConfig.EARTH_TREMOR_RADIUS.get());
        float slowPct = NarutoConfig.EARTH_TREMOR_SLOW_PERCENT.get().floatValue();
        int slowTicks = Math.max(0, (int) Math.round(NarutoConfig.EARTH_TREMOR_SLOW_SEC.get() * 20.0D));

        AxisAlignedBB area = player.getBoundingBox().inflate(radius, 2.0D, radius);
        List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class, area);
        DamageSource source = new ElementalDamageSource("indirectMagic", player, player, NinjaElement.DOTON);

        for (LivingEntity target : targets) {
            if (target == player || !target.isAlive() || target.distanceTo(player) > radius || !target.isOnGround()) {
                continue;
            }
            if (target instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
                continue;
            }
            if (!target.hurt(source, damage)) {
                continue;
            }
            NinjaEvents.applyCustomSlow(target, slowPct, slowTicks);
        }

        world.sendParticles(DIRT_PARTICLE, player.getX(), player.getY() + 0.15D, player.getZ(), 48, radius * 0.48D, 0.15D, radius * 0.48D, 0.12D);
        world.sendParticles(STONE_PARTICLE, player.getX(), player.getY() + 0.15D, player.getZ(), 32, radius * 0.45D, 0.2D, radius * 0.45D, 0.12D);
        world.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.9F, 0.65F);
        player.displayClientMessage(new StringTextComponent("Doton: Tremor!").withStyle(TextFormatting.GOLD), true);
        return true;
    }

    private static boolean castLightningDischarge(ServerPlayerEntity player, INinjaData data) {
        ServerWorld world = (ServerWorld) player.level;
        float damage = NinjaFormulas.calculateLightningDischargeDamage(
            NarutoConfig.LIGHTNING_DISCHARGE_DAMAGE_BASE.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        double maxRange = NarutoConfig.LIGHTNING_DISCHARGE_RANGE.get();
        float slowPct = NarutoConfig.LIGHTNING_DISCHARGE_SLOW_PERCENT.get().floatValue();
        int slowTicks = Math.max(0, (int) Math.round(NarutoConfig.LIGHTNING_DISCHARGE_SLOW_SEC.get() * 20.0D));

        Vector3d eye = player.getEyePosition(1.0F);
        Vector3d look = player.getLookAngle().normalize();
        Vector3d maxEnd = eye.add(look.scale(maxRange));

        BlockRayTraceResult blockHit = world.clip(new RayTraceContext(
            eye, maxEnd, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, player
        ));
        Vector3d beamEnd = blockHit.getType() == RayTraceResult.Type.MISS ? maxEnd : blockHit.getLocation();

        AxisAlignedBB lineBox = new AxisAlignedBB(eye, beamEnd).inflate(0.75D);
        List<LivingEntity> candidates = world.getEntitiesOfClass(LivingEntity.class, lineBox);
        DamageSource source = new ElementalDamageSource("indirectMagic", player, player, NinjaElement.RAITON);

        for (LivingEntity target : candidates) {
            if (target == player || !target.isAlive()) {
                continue;
            }
            if (target instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
                continue;
            }
            if (!target.getBoundingBox().inflate(0.45D).clip(eye, beamEnd).isPresent()) {
                continue;
            }
            if (target.hurt(source, damage)) {
                NinjaEvents.applyCustomSlow(target, slowPct, slowTicks);
            }
        }

        double beamLen = eye.distanceTo(beamEnd);
        int steps = Math.max(6, (int) Math.ceil(beamLen * 4.0D));
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            Vector3d pt = eye.add(beamEnd.subtract(eye).scale(t));
            world.sendParticles(LIGHTNING_GOLD_PARTICLE, pt.x, pt.y, pt.z, 2, 0.08D, 0.08D, 0.08D, 0.01D);
            if (i % 2 == 0) {
                world.sendParticles(LIGHTNING_CYAN_PARTICLE, pt.x, pt.y, pt.z, 1, 0.1D, 0.1D, 0.1D, 0.01D);
            }
        }
        world.sendParticles(ParticleTypes.END_ROD, beamEnd.x, beamEnd.y, beamEnd.z, 8, 0.2D, 0.2D, 0.2D, 0.04D);
        world.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundCategory.PLAYERS, 0.9F, 1.8F);
        player.displayClientMessage(new StringTextComponent("Raiton: Descarga Estática!").withStyle(TextFormatting.YELLOW), true);
        return true;
    }

    private static boolean castLightningLance(ServerPlayerEntity player, INinjaData data) {
        float damage = NinjaFormulas.calculateLightningLanceDamage(
            NarutoConfig.LIGHTNING_LANCE_DAMAGE_BASE.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        float speed = NarutoConfig.LIGHTNING_LANCE_PROJECTILE_SPEED.get().floatValue();
        JutsuProjectileEntity proj = new JutsuProjectileEntity(
            player.level, player, JutsuProjectileEntity.KIND_LIGHTNING_LANCE, damage, 0.9F
        );
        proj.setPiercing(true);
        proj.setPos(player.getX(), player.getEyeY() - 0.12D, player.getZ());
        proj.shootFromRotation(player, player.xRot, player.yRot, 0.0F, speed, 0.1F);
        player.level.addFreshEntity(proj);
        player.level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundCategory.PLAYERS, 0.7F, 1.5F);
        player.displayClientMessage(new StringTextComponent("Raiton: Lança de Relâmpago!").withStyle(TextFormatting.YELLOW, TextFormatting.BOLD), true);
        return true;
    }

    private static boolean castShunshin(ServerPlayerEntity player, INinjaData data, long now) {
        ServerWorld world = (ServerWorld) player.level;
        double oldX = player.getX();
        double oldY = player.getY();
        double oldZ = player.getZ();

        double maxDist = NarutoConfig.SHUNSHIN_RANGE.get();
        Vector3d look = player.getLookAngle().normalize();
        Vector3d bestSpot = null;

        int steps = Math.max(4, (int) Math.round(maxDist * 2.0D));
        for (int i = 1; i <= steps; i++) {
            double dist = (maxDist * i) / steps;
            double tx = oldX + look.x * dist;
            double ty = oldY + look.y * dist;
            double tz = oldZ + look.z * dist;

            BlockPos candidate = null;
            for (int dy = 0; dy >= -1; dy--) {
                BlockPos feet = new BlockPos(tx, ty + dy, tz);
                BlockPos head = feet.above();
                if (!world.getBlockState(feet).getMaterial().blocksMotion()
                    && !world.getBlockState(head).getMaterial().blocksMotion()) {
                    candidate = feet;
                    break;
                }
            }
            if (candidate == null) {
                BlockPos upFeet = new BlockPos(tx, ty + 1.0D, tz);
                BlockPos upHead = upFeet.above();
                if (!world.getBlockState(upFeet).getMaterial().blocksMotion()
                    && !world.getBlockState(upHead).getMaterial().blocksMotion()) {
                    candidate = upFeet;
                }
            }
            if (candidate == null) {
                break;
            }
            bestSpot = new Vector3d(tx, candidate.getY(), tz);
        }

        if (bestSpot != null) {
            player.teleportTo(bestSpot.x, bestSpot.y, bestSpot.z);
            player.fallDistance = 0.0F;
            Vector3d end = bestSpot;
            Vector3d start = new Vector3d(oldX, oldY + 0.9D, oldZ);
            Vector3d delta = end.add(0.0D, 0.9D, 0.0D).subtract(start);
            for (int i = 0; i <= 10; i++) {
                Vector3d pt = start.add(delta.scale(i / 10.0D));
                world.sendParticles(ParticleTypes.CLOUD, pt.x, pt.y, pt.z, 2, 0.15D, 0.25D, 0.15D, 0.01D);
            }
        } else {
            world.sendParticles(ParticleTypes.CLOUD, oldX, oldY + 0.9D, oldZ, 12, 0.3D, 0.4D, 0.3D, 0.03D);
        }

        long buffTicks = Math.max(5L, NinjaEvents.adjustPositiveEffectDuration(
            player, (int) Math.round(NarutoConfig.SHUNSHIN_BUFF_DURATION_SEC.get() * 20.0D)
        ));
        data.setShunshinExpireTick(now + buffTicks);
        world.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.7F, 1.5F);
        player.displayClientMessage(new StringTextComponent("Shunshin! Próximo golpe +15%!").withStyle(TextFormatting.AQUA), true);
        return true;
    }

    private static boolean castKai(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.level;
        NinjaEvents.clearAllNegativeEffects(player);
        int immTicks = Math.max(0, NinjaEvents.adjustPositiveEffectDuration(
            player, (int) Math.round(NarutoConfig.KAI_IMMUNITY_SEC.get() * 20.0D)
        ));
        NinjaEvents.grantDebuffImmunity(player, immTicks);

        world.sendParticles(KAI_GOLD_PARTICLE, player.getX(), player.getY() + 1.0D, player.getZ(), 28, 0.6D, 0.7D, 0.6D, 0.06D);
        world.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(), 12, 0.4D, 0.6D, 0.4D, 0.06D);
        world.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.8F, 1.7F);
        player.displayClientMessage(new StringTextComponent("Kai! Debuffs dissipados (2s imune)!").withStyle(TextFormatting.YELLOW), true);
        return true;
    }

    private static boolean castShuriken(ServerPlayerEntity player, INinjaData data) {
        float damage = NinjaFormulas.calculateShurikenDamage(
            NarutoConfig.SHURIKEN_DAMAGE_BASE.get().floatValue(),
            NarutoConfig.SHURIKEN_TAI_COEF.get().floatValue(),
            data.getCurvedStat(NinjaStat.TAIJUTSU),
            data.getMeleeDamageMultiplier()
        );
        float speed = NarutoConfig.SHURIKEN_PROJECTILE_SPEED.get().floatValue();
        float maxDist = NarutoConfig.SHURIKEN_RANGE.get().floatValue();
        JutsuProjectileEntity proj = new JutsuProjectileEntity(
            player.level, player, JutsuProjectileEntity.KIND_SHURIKEN, damage, 0.5F
        );
        proj.setMaxDistance(maxDist);
        proj.setPos(player.getX(), player.getEyeY() - 0.12D, player.getZ());
        proj.shootFromRotation(player, player.xRot, player.yRot, 0.0F, speed, 0.1F);
        player.level.addFreshEntity(proj);
        player.level.playSound(null, player.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundCategory.PLAYERS, 0.9F, 1.5F);
        player.displayClientMessage(new StringTextComponent("Tiro de Shuriken!").withStyle(TextFormatting.WHITE), true);
        return true;
    }

    private static boolean castLeafHurricane(ServerPlayerEntity player, INinjaData data) {
        ServerWorld world = (ServerWorld) player.level;
        float damage = NinjaFormulas.calculateLeafHurricaneDamage(
            NarutoConfig.LEAF_HURRICANE_DAMAGE_BASE.get().floatValue(),
            NarutoConfig.LEAF_HURRICANE_TAI_COEF.get().floatValue(),
            data.getCurvedStat(NinjaStat.TAIJUTSU),
            data.getMeleeDamageMultiplier()
        );

        AxisAlignedBB area = player.getBoundingBox().inflate(3.5D, 1.5D, 3.5D);
        List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class, area);
        NinjaEvents.enterSkillDamageScope();
        try {
            for (LivingEntity target : targets) {
                if (target == player || !target.isAlive()) {
                    continue;
                }
                if (target instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
                    continue;
                }
                if (!target.hurt(DamageSource.playerAttack(player), damage)) {
                    continue;
                }
                Vector3d push = target.position().subtract(player.position()).normalize();
                if (push.lengthSqr() > 0.001D) {
                    NinjaEvents.applyScaledPush(target, push.x * 1.1D, 0.45D, push.z * 1.1D);
                }
            }
        } finally {
            NinjaEvents.exitSkillDamageScope();
        }

        world.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY() + 1.0D, player.getZ(), 10, 1.6D, 0.3D, 1.6D, 0.0D);
        world.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.1F, 0.9F);
        player.displayClientMessage(new StringTextComponent("Konoha Senpū!").withStyle(TextFormatting.GREEN), true);
        return true;
    }

    private static boolean castRasengan(ServerPlayerEntity player, INinjaData data, long now) {
        data.setRasenganExpireTick(now + 120L); // 6 segundos pronto para acertar o alvo
        ServerWorld world = (ServerWorld) player.level;
        world.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.8F, 1.6F);
        player.displayClientMessage(
            new StringTextComponent("RASENGAN pronto! Acerte um inimigo em 6s!").withStyle(TextFormatting.AQUA, TextFormatting.BOLD),
            true
        );
        return true;
    }

    private static boolean castUzumakiChains(ServerPlayerEntity player, INinjaData data) {
        ServerWorld world = (ServerWorld) player.level;
        float damage = NinjaFormulas.calculateUzumakiChainsDamage(
            NarutoConfig.UZUMAKI_CHAINS_DAMAGE_BASE.get().floatValue(),
            NarutoConfig.UZUMAKI_CHAINS_ESP_COEF.get().floatValue(),
            NarutoConfig.UZUMAKI_CHAINS_NIN_COEF.get().floatValue(),
            data.getCurvedStat(NinjaStat.ESPIRITO),
            data.getCurvedStat(NinjaStat.NINJUTSU),
            getCombatPassiveNinjutsuMultiplier(player, data)
        );

        double range = NinjaEvents.adjustAreaRadius(player, NarutoConfig.UZUMAKI_CHAINS_RANGE.get());
        double pullStrength = NarutoConfig.UZUMAKI_CHAINS_PULL_STRENGTH.get();
        int debuffTicks = NinjaEvents.adjustControlDuration(
            player,
            Math.max(10, (int) Math.round(NarutoConfig.UZUMAKI_CHAINS_DEBUFF_DURATION_SEC.get() * 20.0D))
        );
        float ninSuppressPct = NarutoConfig.UZUMAKI_CHAINS_NIN_SUPPRESSION_PERCENT.get().floatValue();

        AxisAlignedBB area = player.getBoundingBox().inflate(range, 2.5D, range);
        List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class, area);
        DamageSource source = new ElementalDamageSource("indirectMagic", player, player, NinjaElement.FISICO);
        for (LivingEntity target : targets) {
            if (target == player || !target.isAlive() || target.distanceTo(player) > range) {
                continue;
            }
            if (target instanceof PlayerEntity && !NarutoConfig.ALLOW_JUTSU_PVP.get()) {
                continue;
            }
            if (!target.hurt(source, damage)) {
                continue;
            }
            if (pullStrength > 0.0D) {
                Vector3d toCaster = player.position().subtract(target.position());
                double horizDist = Math.hypot(toCaster.x, toCaster.z);
                if (horizDist > 1.2D) {
                    Vector3d pullDir = new Vector3d(toCaster.x / horizDist, 0.0D, toCaster.z / horizDist);
                    double scaledPull = Math.min(pullStrength, (horizDist - 1.0D) * 0.28D);
                    NinjaEvents.applyScaledPush(target, pullDir.x * scaledPull, 0.18D, pullDir.z * scaledPull);
                }
            }
            int adjSlowTicks = NinjaEvents.adjustNegativeEffectDuration(target, debuffTicks);
            if (!NinjaEvents.isDebuffImmune(target, world.getGameTime())) {
                target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, adjSlowTicks, 2));
            }
            NinjaEvents.applyProportionalWeakness(target, 2, debuffTicks);
            NinjaEvents.applyNinjutsuSuppression(target, ninSuppressPct, debuffTicks);
        }

        world.sendParticles(UZUMAKI_CHAIN_PARTICLE, player.getX(), player.getY() + 1.0D, player.getZ(), 55, range * 0.45D, 0.8D, range * 0.45D, 0.03D);
        world.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundCategory.PLAYERS, 0.6F, 1.4F);
        player.displayClientMessage(new StringTextComponent("Correntes de Chakra Uzumaki!").withStyle(TextFormatting.GOLD), true);
        return true;
    }

    private static boolean castUzumakiSeloContencao(ServerPlayerEntity player, INinjaData data, long now) {
        LivingEntity target = findTargetInLookCone(player, NarutoConfig.UZUMAKI_SELO_CONTENCAO_RANGE.get(), 0.85D);
        if (target == null || NinjaEvents.isDebuffImmune(target, now) || NinjaEvents.isContainmentImmune(target, now)) {
            return false;
        }
        int rawTicks = Math.max(5, (int) Math.round(NarutoConfig.UZUMAKI_SELO_CONTENCAO_DURATION_SEC.get() * 20.0D));
        int ctrlTicks = NinjaEvents.adjustControlDuration(player, rawTicks);
        int effTicks = NinjaEvents.adjustNegativeEffectDuration(target, ctrlTicks);
        int immuneTicks = Math.max(0, (int) Math.round(NarutoConfig.UZUMAKI_SELO_CONTENCAO_IMMUNITY_SEC.get() * 20.0D));
        float slowPct = NarutoConfig.UZUMAKI_SELO_CONTENCAO_SLOW_PERCENT.get().floatValue();

        NinjaEvents.applyContainmentSeal(target, effTicks, immuneTicks);
        NinjaEvents.applyCustomSlow(target, slowPct, ctrlTicks);

        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            world.sendParticles(UZUMAKI_CHAIN_PARTICLE, target.getX(), target.getY() + 1.0D, target.getZ(), 28, 0.45D, 0.6D, 0.45D, 0.04D);
            world.playSound(null, target.blockPosition(), SoundEvents.ANVIL_LAND, SoundCategory.PLAYERS, 0.7F, 1.6F);
        }
        if (target instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity) target).displayClientMessage(
                new StringTextComponent("Selo de Contenção Uzumaki! Fugas bloqueadas!").withStyle(TextFormatting.GOLD),
                true
            );
        }
        player.displayClientMessage(new StringTextComponent("Fūinjutsu: Selo de Contenção em " + target.getName().getString() + "!").withStyle(TextFormatting.GOLD), true);
        return true;
    }

    private static boolean castUzumakiAncoragem(ServerPlayerEntity player, INinjaData data, long now) {
        LivingEntity target = findTargetInLookCone(player, NarutoConfig.UZUMAKI_ANCORAGEM_CAST_RANGE.get(), 0.85D);
        if (target == null || NinjaEvents.isDebuffImmune(target, now)) {
            return false;
        }
        int rawTicks = Math.max(5, (int) Math.round(NarutoConfig.UZUMAKI_ANCORAGEM_DURATION_SEC.get() * 20.0D));
        int ctrlTicks = NinjaEvents.adjustControlDuration(player, rawTicks);
        int effTicks = NinjaEvents.adjustNegativeEffectDuration(target, ctrlTicks);
        NinjaEvents.applyAnchorLeash(target, effTicks);

        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            world.sendParticles(UZUMAKI_CHAIN_PARTICLE, target.getX(), target.getY() + 0.8D, target.getZ(), 32, 0.5D, 0.5D, 0.5D, 0.04D);
            world.playSound(null, target.blockPosition(), SoundEvents.ANVIL_PLACE, SoundCategory.PLAYERS, 0.8F, 1.3F);
        }
        if (target instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity) target).displayClientMessage(
                new StringTextComponent("Correntes: Ancoragem! Não se afaste mais de 7 blocos!").withStyle(TextFormatting.GOLD),
                true
            );
        }
        player.displayClientMessage(new StringTextComponent("Correntes: Ancoragem em " + target.getName().getString() + "!").withStyle(TextFormatting.GOLD), true);
        return true;
    }

    private static boolean castUzumakiSeloAbsorcao(ServerPlayerEntity player, INinjaData data) {
        LivingEntity target = findTargetInLookCone(player, NarutoConfig.UZUMAKI_SELO_ABSORCAO_RANGE.get(), 0.75D);
        if (target == null) {
            return false;
        }
        DamageSource source = new ElementalDamageSource("auromoria_selo_absorcao", player, player, NinjaElement.FISICO);
        if (!target.hurt(source, 1.0F)) {
            return false;
        }

        final float[] stolenOut = new float[]{0.0F};
        float stealPct = NarutoConfig.UZUMAKI_SELO_ABSORCAO_STEAL_PERCENT.get().floatValue();
        float returnRatio = NarutoConfig.UZUMAKI_SELO_ABSORCAO_RETURN_RATIO.get().floatValue();
        if (stealPct > 0.0F && target instanceof ServerPlayerEntity) {
            ServerPlayerEntity victimPlayer = (ServerPlayerEntity) target;
            NinjaDataCapability.get(victimPlayer).ifPresent(vData -> {
                float before = vData.getCurrentChakra();
                float stealAmt = vData.getMaxChakra() * (stealPct / 100.0F);
                vData.addChakra(-stealAmt);
                stolenOut[0] = Math.max(0.0F, before - vData.getCurrentChakra());
                ModNetwork.syncChakra(victimPlayer, vData);
            });
        }
        if (stolenOut[0] > 0.0F && returnRatio > 0.0F) {
            data.addChakra(stolenOut[0] * returnRatio);
        }

        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            world.sendParticles(UZUMAKI_CHAIN_PARTICLE, target.getX(), target.getY() + 1.0D, target.getZ(), 20, 0.4D, 0.5D, 0.4D, 0.05D);
            world.playSound(null, target.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9F, 0.8F);
        }
        player.displayClientMessage(
            new StringTextComponent(String.format("Selo de Absorção! +%.1f CK absorvido!", stolenOut[0] * returnRatio)).withStyle(TextFormatting.GOLD),
            true
        );
        return true;
    }

    private static boolean castUzumakiRasenganGigante(ServerPlayerEntity player, INinjaData data, long now) {
        data.setGiantRasenganExpireTick(now + 120L);
        ServerWorld world = (ServerWorld) player.level;
        world.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0F, 1.2F);
        player.displayClientMessage(
            new StringTextComponent("RASENGAN GIGANTE pronto! Acerte um inimigo em 6s!").withStyle(TextFormatting.BLUE, TextFormatting.BOLD),
            true
        );
        return true;
    }

    private static boolean castUzumakiFolego(ServerPlayerEntity player, INinjaData data, long now) {
        ServerWorld world = (ServerWorld) player.level;
        long durTicks = Math.max(20L, NinjaEvents.adjustPositiveEffectDuration(
            player, (int) Math.round(NarutoConfig.UZUMAKI_FOLEGO_DURATION_SEC.get() * 20.0D)
        ));
        data.startUzumakiBreath(now, durTicks);
        world.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.6D, 0.7D, 0.6D, 0.05D);
        world.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0F, 1.4F);
        player.displayClientMessage(new StringTextComponent("Fôlego Uzumaki ativo (recuperando Vida e Chakra)!").withStyle(TextFormatting.GREEN), true);
        return true;
    }

    private static boolean castSenjuVitality(ServerPlayerEntity player, INinjaData data) {
        ServerWorld world = (ServerWorld) player.level;
        float healAmount = NinjaFormulas.calculateSenjuHealAmount(
            player.getMaxHealth(),
            NarutoConfig.SENJU_VITALITY_HEAL_BASE_PERCENT.get().floatValue(),
            NarutoConfig.SENJU_VITALITY_HEAL_NIN_MAX_PERCENT.get().floatValue(),
            data.getCurvedStat(NinjaStat.NINJUTSU)
        );
        NinjaEvents.healFromMod(player, healAmount);

        int buffTicks = Math.max(10, NinjaEvents.adjustPositiveEffectDuration(
            player, (int) Math.round(NarutoConfig.SENJU_VITALITY_BUFF_DURATION_SEC.get() * 20.0D)
        ));
        float regenPctSec = NarutoConfig.SENJU_VITALITY_REGEN_PERCENT_PER_SEC.get().floatValue();
        float dmgRedPct = NarutoConfig.SENJU_VITALITY_DAMAGE_REDUCTION_PERCENT.get().floatValue();
        NinjaEvents.applySenjuVitalityBuffs(player, buffTicks, regenPctSec, dmgRedPct);

        world.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.8D, 0.8D, 0.8D, 0.05D);
        world.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0F, 1.2F);
        player.displayClientMessage(new StringTextComponent("Vitalidade da Floresta Senju!").withStyle(TextFormatting.GREEN), true);
        return true;
    }

    private static boolean castMokutonRaizes(ServerPlayerEntity player) {
        LivingEntity target = findTargetInLookCone(player, NarutoConfig.SENJU_MOKUTON_RAIZES_RANGE.get(), 0.85D);
        long now = player.level.getGameTime();
        if (target == null || NinjaEvents.isDebuffImmune(target, now) || NinjaEvents.isMokutonRootImmune(target, now)) {
            return false;
        }
        int rootTicks = Math.max(2, (int) Math.round(NarutoConfig.SENJU_MOKUTON_RAIZES_ROOT_SEC.get() * 20.0D));
        int slowTicks = Math.max(rootTicks, (int) Math.round(NarutoConfig.SENJU_MOKUTON_RAIZES_SLOW_SEC.get() * 20.0D));
        float slowPct = NarutoConfig.SENJU_MOKUTON_RAIZES_SLOW_PERCENT.get().floatValue();
        int immuneTicks = Math.max(0, (int) Math.round(NarutoConfig.SENJU_MOKUTON_RAIZES_IMMUNITY_SEC.get() * 20.0D));
        NinjaEvents.applyMokutonRoot(target, rootTicks, slowTicks, slowPct, immuneTicks);

        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            world.sendParticles(WOOD_BARK_PARTICLE, target.getX(), target.getY() + 0.5D, target.getZ(), 24, 0.45D, 0.5D, 0.45D, 0.04D);
            world.sendParticles(WOOD_LEAF_PARTICLE, target.getX(), target.getY() + 0.8D, target.getZ(), 16, 0.4D, 0.5D, 0.4D, 0.04D);
            world.playSound(null, target.blockPosition(), SoundEvents.WOOD_PLACE, SoundCategory.PLAYERS, 1.0F, 0.7F);
        }
        if (target instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity) target).displayClientMessage(
                new StringTextComponent("Mokuton: Raízes Prisioneiras prenderam você!").withStyle(TextFormatting.DARK_GREEN),
                true
            );
        }
        player.displayClientMessage(
            new StringTextComponent("Mokuton: Raízes Prisioneiras em " + target.getName().getString() + "!").withStyle(TextFormatting.GREEN),
            true
        );
        return true;
    }

    private static boolean castMokutonEscudo(ServerPlayerEntity player, INinjaData data, long now) {
        float shieldAmt = NinjaFormulas.calculateWoodShieldCapacity(
            player.getMaxHealth(),
            NarutoConfig.SENJU_MOKUTON_ESCUDO_HP_PERCENT.get().floatValue(),
            NarutoConfig.SENJU_MOKUTON_ESCUDO_MAX_ABSORB.get().floatValue()
        );
        long durTicks = Math.max(10L, NinjaEvents.adjustPositiveEffectDuration(
            player, (int) Math.round(NarutoConfig.SENJU_MOKUTON_ESCUDO_DURATION_SEC.get() * 20.0D)
        ));
        data.activateMokutonShield(shieldAmt, now + durTicks);
        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            world.sendParticles(WOOD_BARK_PARTICLE, player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.6D, 0.7D, 0.6D, 0.05D);
            world.sendParticles(WOOD_LEAF_PARTICLE, player.getX(), player.getY() + 1.0D, player.getZ(), 18, 0.6D, 0.7D, 0.6D, 0.05D);
            world.playSound(null, player.blockPosition(), SoundEvents.WOOD_PLACE, SoundCategory.PLAYERS, 1.0F, 0.85F);
        }
        player.displayClientMessage(
            new StringTextComponent(String.format("Mokuton: Escudo de Madeira ativo (%.1f absorção)!", shieldAmt)).withStyle(TextFormatting.GREEN, TextFormatting.BOLD),
            true
        );
        return true;
    }

    private static boolean castMokutonLanca(ServerPlayerEntity player, INinjaData data) {
        float damage = NinjaFormulas.calculateWoodLanceDamage(
            NarutoConfig.SENJU_MOKUTON_LANCA_DAMAGE_BASE.get().floatValue(),
            getCombatNinjutsuMultiplier(player, data)
        );
        float speed = NarutoConfig.SENJU_MOKUTON_LANCA_PROJECTILE_SPEED.get().floatValue();
        JutsuProjectileEntity proj = new JutsuProjectileEntity(
            player.level, player, JutsuProjectileEntity.KIND_WOOD_LANCE, damage, 0.9F
        );
        proj.setPiercing(true);
        proj.setPos(player.getX(), player.getEyeY() - 0.12D, player.getZ());
        proj.shootFromRotation(player, player.xRot, player.yRot, 0.0F, speed, 0.15F);
        player.level.addFreshEntity(proj);
        player.level.playSound(null, player.blockPosition(), SoundEvents.WOOD_BREAK, SoundCategory.PLAYERS, 0.9F, 1.1F);
        player.displayClientMessage(new StringTextComponent("Mokuton: Lança de Madeira!").withStyle(TextFormatting.GREEN), true);
        return true;
    }

    private static boolean castMokutonFloresta(ServerPlayerEntity player, INinjaData data, long now) {
        double radius = NinjaEvents.adjustAreaRadius(player, NarutoConfig.SENJU_MOKUTON_FLORESTA_RADIUS.get());
        long durTicks = Math.max(20L, NinjaEvents.adjustPositiveEffectDuration(
            player, (int) Math.round(NarutoConfig.SENJU_MOKUTON_FLORESTA_DURATION_SEC.get() * 20.0D)
        ));
        data.startWoodForest(player.getX(), player.getY(), player.getZ(), radius, now + durTicks);
        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            world.sendParticles(WOOD_LEAF_PARTICLE, player.getX(), player.getY() + 0.4D, player.getZ(), 42, radius * 0.55D, 0.4D, radius * 0.55D, 0.04D);
            world.sendParticles(WOOD_BARK_PARTICLE, player.getX(), player.getY() + 0.3D, player.getZ(), 28, radius * 0.45D, 0.3D, radius * 0.45D, 0.04D);
            world.playSound(null, player.blockPosition(), SoundEvents.GRASS_PLACE, SoundCategory.PLAYERS, 1.1F, 0.7F);
        }
        player.displayClientMessage(new StringTextComponent("Mokuton: Surgimento da Floresta!").withStyle(TextFormatting.DARK_GREEN, TextFormatting.BOLD), true);
        return true;
    }

    private static boolean castAshuraModeOn(ServerPlayerEntity player, INinjaData data) {
        data.setAshuraModeActive(true);
        NinjaStatApplier.applyAshuraModeSlow(player, true);
        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            world.sendParticles(WOOD_LEAF_PARTICLE, player.getX(), player.getY() + 1.0D, player.getZ(), 26, 0.5D, 0.7D, 0.5D, 0.05D);
            world.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0F, 1.1F);
        }
        player.displayClientMessage(new StringTextComponent("Modo Ashura ATIVADO! ([V] para desativar)").withStyle(TextFormatting.GREEN, TextFormatting.BOLD), true);
        return true;
    }

    private static boolean castPalmaSelamento(ServerPlayerEntity player, INinjaData data, long now) {
        LivingEntity target = findTargetInLookCone(player, NarutoConfig.SEALING_PALM_RANGE.get(), 0.75D);
        if (target == null || NinjaEvents.isDebuffImmune(target, now) || NinjaEvents.isSealingPalmImmune(target, now)) {
            return false;
        }
        DamageSource source = new ElementalDamageSource("auromoria_palma_selamento", player, player, NinjaElement.FISICO);
        if (!target.hurt(source, 1.0F)) {
            return false;
        }

        float drainPct = NarutoConfig.SEALING_PALM_CHAKRA_DRAIN_PERCENT.get().floatValue();
        if (drainPct > 0.0F && target instanceof ServerPlayerEntity) {
            ServerPlayerEntity victimPlayer = (ServerPlayerEntity) target;
            NinjaDataCapability.get(victimPlayer).ifPresent(vData -> {
                vData.addChakra(-(vData.getMaxChakra() * (drainPct / 100.0F)));
                ModNetwork.syncChakra(victimPlayer, vData);
            });
        }

        int rawBlockTicks = Math.max(2, (int) Math.round(NarutoConfig.SEALING_PALM_REGEN_BLOCK_SEC.get() * 20.0D));
        int effBlockTicks = NinjaEvents.adjustNegativeEffectDuration(target, rawBlockTicks);
        int immuneTicks = Math.max(0, (int) Math.round(NarutoConfig.SEALING_PALM_IMMUNITY_SEC.get() * 20.0D));
        NinjaEvents.applyChakraRegenBlockAndImmunity(target, effBlockTicks, immuneTicks);

        if (data.hasPassive(com.auromoria.naruto.core.passive.PassiveRegistry.HYUGA_MARCA_TENKETSU)) {
            int rawMarkTicks = Math.max(10, (int) Math.round(NarutoConfig.HYUGA_MARCA_TENKETSU_DURATION_SEC.get() * 20.0D));
            int effMarkTicks = NinjaEvents.adjustNegativeEffectDuration(target, rawMarkTicks);
            NinjaEvents.applyTenketsuMark(target, player.getUUID(), effMarkTicks);
        }

        if (player.level instanceof ServerWorld) {
            ServerWorld world = (ServerWorld) player.level;
            RedstoneParticleData palmAqua = new RedstoneParticleData(0.35F, 0.85F, 1.00F, 1.25F);
            world.sendParticles(palmAqua, target.getX(), target.getY() + 1.0D, target.getZ(), 24, 0.45D, 0.55D, 0.45D, 0.05D);
            world.playSound(null, target.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 0.9F, 1.4F);
        }
        if (target instanceof ServerPlayerEntity) {
            ((ServerPlayerEntity) target).displayClientMessage(
                new StringTextComponent("Palma de Selamento! Regeneração de chakra bloqueada!").withStyle(TextFormatting.AQUA),
                true
            );
        }
        player.displayClientMessage(new StringTextComponent("Palma de Selamento em " + target.getName().getString() + "!").withStyle(TextFormatting.AQUA), true);
        return true;
    }

    private static boolean cast64Palmas(ServerPlayerEntity player, INinjaData data, long now) {
        LivingEntity target = findTargetInLookCone(player, NarutoConfig.PALMAS_64_RANGE.get(), 1.2D);
        if (target == null) {
            return false;
        }
        int totalHits = Math.max(1, NarutoConfig.PALMAS_64_HITS.get());
        long durTicks = Math.max(10L, Math.round(NarutoConfig.PALMAS_64_DURATION_SEC.get() * 20.0D));
        long intervalTicks = totalHits > 1 ? Math.max(5L, (durTicks - 4L) / (totalHits - 1)) : durTicks;

        data.startPalmas64(now, durTicks, totalHits - 1, now + intervalTicks, target.getUUID());
        NinjaStatApplier.applyPalmasRoot(player, true);
        NinjaEvents.execute64PalmasStrike(player, data, target, now);

        player.displayClientMessage(new StringTextComponent("Hakke Rokujūyon Shō (64 Palmas)!").withStyle(TextFormatting.AQUA, TextFormatting.BOLD), true);
        return true;
    }

    private static boolean castKaiten(ServerPlayerEntity player, INinjaData data, long now) {
        ServerWorld world = (ServerWorld) player.level;
        long immuneTicks = Math.max(2L, NinjaEvents.adjustPositiveEffectDuration(
            player, (int) Math.round(NarutoConfig.KAITEN_IMMUNITY_SEC.get() * 20.0D)
        ));
        long vulnTicks = Math.max(0L, Math.round(NarutoConfig.KAITEN_VULN_DURATION_SEC.get() * 20.0D));
        data.triggerKaiten(now, immuneTicks, vulnTicks);

        NinjaEvents.pushKaitenNeighbors(player, world);
        world.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1.0D, player.getZ(), 32, 1.5D, 0.7D, 1.5D, 0.08D);
        world.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3, SoundCategory.PLAYERS, 1.0F, 1.1F);
        player.displayClientMessage(new StringTextComponent("Hakkeshō Kaiten!").withStyle(TextFormatting.AQUA, TextFormatting.BOLD), true);
        return true;
    }

    private static boolean castVacuumPalm(ServerPlayerEntity player, INinjaData data) {
        float damage = NinjaFormulas.calculateVacuumPalmDamage(
            NarutoConfig.VACUUM_PALM_DAMAGE_BASE.get().floatValue(),
            NarutoConfig.VACUUM_PALM_TAI_COEF.get().floatValue(),
            data.getCurvedStat(NinjaStat.TAIJUTSU),
            data.getMeleeDamageMultiplier()
        );
        float speed = NarutoConfig.VACUUM_PALM_PROJECTILE_SPEED.get().floatValue();
        float maxDist = NarutoConfig.VACUUM_PALM_RANGE.get().floatValue();
        JutsuProjectileEntity proj = new JutsuProjectileEntity(
            player.level, player, JutsuProjectileEntity.KIND_VACUUM_PALM, damage, 1.0F
        );
        proj.setMaxDistance(maxDist);
        proj.setPos(player.getX(), player.getEyeY() - 0.12D, player.getZ());
        proj.shootFromRotation(player, player.xRot, player.yRot, 0.0F, speed, 0.2F);
        player.level.addFreshEntity(proj);
        player.level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 0.9F);
        player.displayClientMessage(new StringTextComponent("Hakke Kūshō (Palma de Vácuo)!").withStyle(TextFormatting.AQUA), true);
        return true;
    }

    private static boolean castVisaoTotal(ServerPlayerEntity player) {
        ServerWorld world = (ServerWorld) player.level;
        double radius = NarutoConfig.TOTAL_VISION_RADIUS.get();
        int durTicks = Math.max(10, (int) Math.round(NarutoConfig.TOTAL_VISION_DURATION_SEC.get() * 20.0D));

        AxisAlignedBB area = player.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class, area);
        int revealedCount = 0;
        StringBuilder names = new StringBuilder();
        for (LivingEntity target : targets) {
            if (target == player || !target.isAlive() || target.distanceTo(player) > radius) {
                continue;
            }
            if (!(target instanceof PlayerEntity) && !com.auromoria.naruto.compat.CustomNpcCompat.isCustomNpc(target)) {
                continue;
            }
            target.addEffect(new EffectInstance(Effects.GLOWING, durTicks, 0, true, false));
            boolean wasHidden = target.hasEffect(Effects.INVISIBILITY) || target.isInvisible();
            if (wasHidden) {
                target.removeEffect(Effects.INVISIBILITY);
                target.setInvisible(false);
                if (target instanceof ServerPlayerEntity) {
                    ((ServerPlayerEntity) target).displayClientMessage(
                        new StringTextComponent("Você foi revelado pelo Byakugan: Visão Total!").withStyle(TextFormatting.AQUA),
                        true
                    );
                }
            }
            RedstoneParticleData revealPulse = new RedstoneParticleData(0.75F, 0.92F, 1.00F, 1.2F);
            world.sendParticles(revealPulse, target.getX(), target.getY() + 1.0D, target.getZ(), 10, 0.3D, 0.4D, 0.3D, 0.02D);
            if (revealedCount < 5) {
                if (revealedCount > 0) {
                    names.append(", ");
                }
                names.append(target.getName().getString()).append(" (").append(Math.round(target.distanceTo(player))).append("m)");
            }
            revealedCount++;
        }

        world.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9F, 1.7F);
        String msg = revealedCount > 0
            ? "Visão Total revelou " + revealedCount + " alvo(s): " + names
            : "Visão Total ativa (8s): nenhum jogador/NPC no raio de 30m.";
        player.displayClientMessage(new StringTextComponent(msg).withStyle(TextFormatting.AQUA), true);
        return true;
    }
}
