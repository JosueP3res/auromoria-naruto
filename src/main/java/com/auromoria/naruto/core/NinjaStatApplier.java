package com.auromoria.naruto.core;

import com.auromoria.naruto.AuromoriaNarutoMod;
import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.passive.PassiveRegistry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.UUID;

public final class NinjaStatApplier {
    private static final UUID HEALTH_MOD_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000001");
    private static final UUID ATTACK_MOD_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000002");
    private static final UUID SPEED_MOD_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000003");
    private static final UUID ATTACK_SPEED_MOD_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000004");
    private static final UUID CHARGING_SLOW_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000005");
    private static final UUID STONE_ARMOR_SLOW_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000006");
    private static final UUID CUSTOM_SLOW_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000007");
    private static final UUID KAITEN_VULN_SLOW_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000008");
    private static final UUID PALMAS_ROOT_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000009");
    private static final UUID GENTLE_STEP_SPEED_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000010");
    private static final UUID KNOCKBACK_RES_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000011");
    private static final UUID ASHURA_SLOW_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000012");
    private static final UUID MOKUTON_ROOT_UUID = UUID.fromString("a2d8a6c1-3e20-4c9d-91d4-2240c1000013");

    private static final double UNLOCKED_ATTRIBUTE_MAX = 1_000_000_000.0D;

    private NinjaStatApplier() {
    }

    /**
     * Expande o limite padrão do Minecraft 1.16.5 (1024 de Vida / 2048 de Dano)
     * para permitir NPCs e jogadores de RPG com valores altos.
     */
    public static void unlockVanillaAttributeCaps() {
        try {
            Field maxValueField = ObfuscationReflectionHelper.findField(RangedAttribute.class, "field_111118_b");
            maxValueField.setAccessible(true);
            try {
                Field modifiersField = Field.class.getDeclaredField("modifiers");
                modifiersField.setAccessible(true);
                modifiersField.setInt(maxValueField, maxValueField.getModifiers() & ~Modifier.FINAL);
            } catch (NoSuchFieldException ignored) {
                // Em JVMs mais novas sem Field#modifiers, tentamos setar diretamente caso o acesso permita.
            }

            raiseAttributeMax(maxValueField, Attributes.MAX_HEALTH, UNLOCKED_ATTRIBUTE_MAX);
            raiseAttributeMax(maxValueField, Attributes.ATTACK_DAMAGE, UNLOCKED_ATTRIBUTE_MAX);
            AuromoriaNarutoMod.LOGGER.info("Limites de MAX_HEALTH e ATTACK_DAMAGE expandidos para {}.", UNLOCKED_ATTRIBUTE_MAX);
        } catch (Exception e) {
            AuromoriaNarutoMod.LOGGER.error("Não foi possível expandir o limite de atributos do Minecraft.", e);
        }
    }

    private static void raiseAttributeMax(Field maxValueField, Attribute attribute, double newMax) throws IllegalAccessException {
        if (attribute instanceof RangedAttribute) {
            RangedAttribute ranged = (RangedAttribute) attribute;
            if (maxValueField.getDouble(ranged) < newMax) {
                maxValueField.setDouble(ranged, newMax);
            }
        }
    }

    public static void apply(PlayerEntity player, INinjaData data) {
        if (player == null || data == null || player.level.isClientSide) {
            return;
        }

        int agiForEffects = data.getStatWithItemBonus(NinjaStat.AGILIDADE);
        double healthBonus = getHealthBonus(data);
        double attackBonus = getAttackDamageBonus(data.getCurvedStat(NinjaStat.TAIJUTSU));
        double speedBonus = getMoveSpeedBonus(
            agiForEffects,
            data.hasPassive(PassiveRegistry.PASSO_SILENCIOSO),
            data.isSharinganActive(),
            data.isByakuganActive()
        );
        double attackSpeedBonus = NinjaFormulas.calculateAttackSpeedBonus(
            agiForEffects,
            data.isSharinganActive()
        );

        replaceModifier(player, Attributes.MAX_HEALTH, HEALTH_MOD_UUID, "auromoria_vitalidade", healthBonus, AttributeModifier.Operation.ADDITION);
        replaceModifier(player, Attributes.ATTACK_DAMAGE, ATTACK_MOD_UUID, "auromoria_taijutsu", attackBonus, AttributeModifier.Operation.ADDITION);
        replaceModifier(player, Attributes.MOVEMENT_SPEED, SPEED_MOD_UUID, "auromoria_agilidade_move", speedBonus, AttributeModifier.Operation.MULTIPLY_BASE);
        replaceModifier(player, Attributes.ATTACK_SPEED, ATTACK_SPEED_MOD_UUID, "auromoria_agilidade_atk", attackSpeedBonus, AttributeModifier.Operation.ADDITION);
        replaceModifier(
            player,
            Attributes.MOVEMENT_SPEED,
            CHARGING_SLOW_UUID,
            "auromoria_charging_chakra",
            data.isChargingChakra() ? -0.35D : 0.0D,
            AttributeModifier.Operation.MULTIPLY_TOTAL
        );
        applyStoneArmorModifier(player, data.isStoneArmorActive());
        applyAshuraModeSlow(player, data.isAshuraModeActive());
        double kbRes = 0.0D;
        if (data.hasPassive(PassiveRegistry.UZUMAKI_VONTADE_INABALAVEL)) {
            kbRes += NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UZUMAKI_VONTADE_KNOCKBACK_RES.get() : 0.50D;
        }
        if (data.hasPassive(PassiveRegistry.SENJU_RAIZES_PROFUNDAS)) {
            kbRes += NarutoConfig.SPEC.isLoaded() ? NarutoConfig.SENJU_RAIZES_PROFUNDAS_KNOCKBACK_RES.get() : 0.40D;
        }
        kbRes = Math.max(0.0D, Math.min(1.0D, kbRes));
        replaceModifier(player, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RES_UUID, "auromoria_passive_kb_res", kbRes, AttributeModifier.Operation.ADDITION);

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    public static void applyChargingModifier(PlayerEntity player, boolean charging) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        replaceModifier(
            player,
            Attributes.MOVEMENT_SPEED,
            CHARGING_SLOW_UUID,
            "auromoria_charging_chakra",
            charging ? -0.35D : 0.0D,
            AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }

    public static void applyStoneArmorModifier(PlayerEntity player, boolean active) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        double slowFrac = NarutoConfig.SPEC.isLoaded()
            ? Math.max(0.0D, Math.min(0.90D, NarutoConfig.STONE_ARMOR_SPEED_PENALTY_PERCENT.get() / 100.0D))
            : 0.15D;
        replaceModifier(
            player,
            Attributes.MOVEMENT_SPEED,
            STONE_ARMOR_SLOW_UUID,
            "auromoria_stone_armor_slow",
            active ? -slowFrac : 0.0D,
            AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }

    public static void applyCustomTargetSlow(LivingEntity target, double slowFrac) {
        if (target == null || target.level.isClientSide) {
            return;
        }
        double clamped = Math.max(0.0D, Math.min(0.90D, slowFrac));
        replaceModifier(
            target,
            Attributes.MOVEMENT_SPEED,
            CUSTOM_SLOW_UUID,
            "auromoria_jutsu_slow",
            clamped > 0.0D ? -clamped : 0.0D,
            AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }

    public static void applyKaitenVulnerabilitySlow(PlayerEntity player, boolean active) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        double slowFrac = NarutoConfig.SPEC.isLoaded()
            ? Math.max(0.0D, Math.min(0.90D, NarutoConfig.KAITEN_VULN_SLOW_PERCENT.get() / 100.0D))
            : 0.30D;
        replaceModifier(
            player,
            Attributes.MOVEMENT_SPEED,
            KAITEN_VULN_SLOW_UUID,
            "auromoria_kaiten_vuln_slow",
            active ? -slowFrac : 0.0D,
            AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }

    public static void applyPalmasRoot(PlayerEntity player, boolean active) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        replaceModifier(
            player,
            Attributes.MOVEMENT_SPEED,
            PALMAS_ROOT_UUID,
            "auromoria_palmas_root",
            active ? -1.0D : 0.0D,
            AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }

    public static void applyAshuraModeSlow(PlayerEntity player, boolean active) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        double slowFrac = NarutoConfig.SPEC.isLoaded()
            ? Math.max(0.0D, Math.min(0.90D, NarutoConfig.SENJU_ASHURA_SPEED_PENALTY_PERCENT.get() / 100.0D))
            : 0.15D;
        replaceModifier(
            player,
            Attributes.MOVEMENT_SPEED,
            ASHURA_SLOW_UUID,
            "auromoria_ashura_slow",
            active ? -slowFrac : 0.0D,
            AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }

    public static void applyMokutonRoot(LivingEntity target, boolean active) {
        if (target == null || target.level.isClientSide) {
            return;
        }
        replaceModifier(
            target,
            Attributes.MOVEMENT_SPEED,
            MOKUTON_ROOT_UUID,
            "auromoria_mokuton_root",
            active ? -1.0D : 0.0D,
            AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }

    public static void applyGentleStepSpeed(PlayerEntity player, boolean active) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        double bonus = NarutoConfig.SPEC.isLoaded()
            ? Math.max(0.0D, NarutoConfig.HYUGA_AVANCO_GENTIL_SPEED_BONUS.get())
            : 0.20D;
        replaceModifier(
            player,
            Attributes.MOVEMENT_SPEED,
            GENTLE_STEP_SPEED_UUID,
            "auromoria_avanco_gentil_speed",
            active ? bonus : 0.0D,
            AttributeModifier.Operation.MULTIPLY_BASE
        );
    }

    public static double getHealthBonus(INinjaData data) {
        if (data == null) {
            return 0.0D;
        }
        boolean loaded = NarutoConfig.SPEC.isLoaded();
        double baseHp = loaded ? NarutoConfig.BASE_HEALTH.get() : NinjaFormulas.DEFAULT_BASE_HEALTH;
        double perTotal = loaded ? NarutoConfig.HEALTH_PER_TOTAL_STAT_POINT.get() : NinjaFormulas.DEFAULT_HP_PER_TOTAL_STAT;
        double perVit = loaded ? NarutoConfig.HEALTH_PER_VITALIDADE.get() : NinjaFormulas.DEFAULT_HP_PER_VIT;
        double corpoPct = loaded ? NarutoConfig.CORPO_CALEJADO_HEALTH_PERCENT.get() : NinjaFormulas.DEFAULT_CORPO_CALEJADO_HP_PCT;
        double uzuPct = loaded ? NarutoConfig.UZUMAKI_LACOS_HEALTH_PERCENT.get() : NinjaFormulas.DEFAULT_UZUMAKI_HP_PCT;
        double senPct = loaded ? NarutoConfig.SENJU_HERANCA_HEALTH_PERCENT.get() : NinjaFormulas.DEFAULT_SENJU_HP_PCT;

        return NinjaFormulas.calculateHealthAttributeModifier(
            data.getTotalAllocatedStats(),
            data.getCurvedStat(NinjaStat.VITALIDADE),
            baseHp,
            perTotal,
            perVit,
            data.hasPassive(PassiveRegistry.CORPO_CALEJADO), corpoPct,
            data.hasPassive(PassiveRegistry.UZUMAKI_LACOS_VITAIS), uzuPct,
            data.hasPassive(PassiveRegistry.SENJU_HERANCA_ASHURA), senPct
        );
    }

    public static double getHealthBonus(int effectiveVitalidade) {
        boolean loaded = NarutoConfig.SPEC.isLoaded();
        double perVit = loaded ? NarutoConfig.HEALTH_PER_VITALIDADE.get() : NinjaFormulas.DEFAULT_HP_PER_VIT;
        double s = loaded ? NarutoConfig.STAT_CURVE_SCALE_S.get() : NinjaFormulas.DEFAULT_STAT_CURVE_S;
        double c = loaded ? NarutoConfig.STAT_CURVE_COEF_C.get() : NinjaFormulas.DEFAULT_STAT_CURVE_C;
        return NinjaFormulas.calculateCurvedStatPoints(effectiveVitalidade, s, c) * perVit;
    }

    public static double getAttackDamageBonus(double curvedTaijutsu) {
        boolean loaded = NarutoConfig.SPEC.isLoaded();
        double taiPerPt = loaded ? NarutoConfig.TAIJUTSU_DAMAGE_PER_POINT.get() : NinjaFormulas.DEFAULT_TAI_DAMAGE_PER_PT;
        double baseFist = loaded ? NarutoConfig.BASE_FIST_BONUS_DAMAGE.get() : NinjaFormulas.DEFAULT_BASE_FIST_BONUS;
        return NinjaFormulas.calculateAttackDamageBonus(curvedTaijutsu, taiPerPt, baseFist);
    }

    public static double getAttackDamageBonus(int effectiveTaijutsu) {
        boolean loaded = NarutoConfig.SPEC.isLoaded();
        double s = loaded ? NarutoConfig.STAT_CURVE_SCALE_S.get() : NinjaFormulas.DEFAULT_STAT_CURVE_S;
        double c = loaded ? NarutoConfig.STAT_CURVE_COEF_C.get() : NinjaFormulas.DEFAULT_STAT_CURVE_C;
        return getAttackDamageBonus(NinjaFormulas.calculateCurvedStatPoints(effectiveTaijutsu, s, c));
    }

    public static double getMoveSpeedBonus(
        int effectiveAgilidade,
        boolean hasPassoSilencioso,
        boolean sharinganActive,
        boolean byakuganActive
    ) {
        boolean loaded = NarutoConfig.SPEC.isLoaded();
        double max = loaded ? NarutoConfig.AGI_MOVE_SPEED_MAX.get() : NinjaFormulas.DEFAULT_AGI_SPEED_MAX;
        double scale = loaded ? NarutoConfig.AGI_MOVE_SPEED_HALF_SCALE.get() : NinjaFormulas.DEFAULT_AGI_SPEED_SCALE;
        double passo = loaded ? NarutoConfig.PASSO_SILENCIOSO_MOVE_SPEED_BONUS.get() : 0.05D;
        double base = NinjaFormulas.calculateMoveSpeedBonus(effectiveAgilidade, hasPassoSilencioso, max, scale, passo);
        if (sharinganActive) {
            base += loaded ? NarutoConfig.SHARINGAN_MOVE_SPEED_BONUS.get() : 0.12D;
        }
        if (byakuganActive) {
            base += loaded ? NarutoConfig.BYAKUGAN_MOVE_SPEED_BONUS.get() : 0.05D;
        }
        return base;
    }

    public static double getMoveSpeedBonus(int effectiveAgilidade, boolean hasPassoSilencioso) {
        return getMoveSpeedBonus(effectiveAgilidade, hasPassoSilencioso, false, false);
    }

    public static double getMoveSpeedBonus(int effectiveAgilidade) {
        return getMoveSpeedBonus(effectiveAgilidade, false);
    }

    public static double getAttackSpeedBonus(int effectiveAgilidade) {
        return NinjaFormulas.calculateAttackSpeedBonus(effectiveAgilidade, false);
    }

    private static void replaceModifier(
        LivingEntity entity,
        Attribute attribute,
        UUID uuid,
        String name,
        double amount,
        AttributeModifier.Operation operation
    ) {
        ModifiableAttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(uuid);
        if (amount != 0.0D) {
            instance.addTransientModifier(new AttributeModifier(uuid, name, amount, operation));
        }
    }
}
