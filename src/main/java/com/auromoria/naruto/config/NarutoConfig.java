package com.auromoria.naruto.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class NarutoConfig {
    public static final ForgeConfigSpec SPEC;

    // Progressão / Economia
    public static final ForgeConfigSpec.BooleanValue GRANT_TP_ON_NPC_KILL;
    public static final ForgeConfigSpec.BooleanValue GRANT_TP_ON_MOB_KILL;
    public static final ForgeConfigSpec.BooleanValue GRANT_TP_ON_PLAYER_KILL;
    public static final ForgeConfigSpec.IntValue MAX_TP_PER_KILL;
    public static final ForgeConfigSpec.DoubleValue NPC_TP_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue MOB_TP_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue PLAYER_TP_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue STARTING_TP;
    public static final ForgeConfigSpec.BooleanValue KEEP_PROGRESS_ON_DEATH;
    public static final ForgeConfigSpec.IntValue STAT_COST_BASE;
    public static final ForgeConfigSpec.IntValue STAT_COST_STEP_INTERVAL;
    public static final ForgeConfigSpec.IntValue STAT_COST_STEP_INCREASE;

    // Atributos Base & Escalamento (Etapa 3A)
    public static final ForgeConfigSpec.DoubleValue BASE_HEALTH;
    public static final ForgeConfigSpec.DoubleValue HEALTH_PER_TOTAL_STAT_POINT;
    public static final ForgeConfigSpec.DoubleValue HEALTH_PER_VITALIDADE;
    public static final ForgeConfigSpec.DoubleValue TAIJUTSU_DAMAGE_PER_POINT;
    public static final ForgeConfigSpec.DoubleValue BASE_FIST_BONUS_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue NINJUTSU_MULTIPLIER_PER_POINT;
    public static final ForgeConfigSpec.DoubleValue AGI_DODGE_ASYMPTOTE;
    public static final ForgeConfigSpec.DoubleValue AGI_DODGE_HALF_SCALE;
    public static final ForgeConfigSpec.DoubleValue MAX_DODGE_CHANCE;
    public static final ForgeConfigSpec.DoubleValue AGI_CDR_MAX;
    public static final ForgeConfigSpec.DoubleValue AGI_CDR_HALF_SCALE;
    public static final ForgeConfigSpec.DoubleValue AGI_MOVE_SPEED_MAX;
    public static final ForgeConfigSpec.DoubleValue AGI_MOVE_SPEED_HALF_SCALE;
    public static final ForgeConfigSpec.DoubleValue VITALIDADE_DEFENSE_COEF;
    public static final ForgeConfigSpec.DoubleValue CHAKRA_REGEN_BASE;
    public static final ForgeConfigSpec.DoubleValue CHAKRA_REGEN_PER_ESPIRITO;
    public static final ForgeConfigSpec.DoubleValue ESP_MAX_CHAKRA_PER_POINT;
    public static final ForgeConfigSpec.DoubleValue COMBAT_REGEN_MULT;
    public static final ForgeConfigSpec.DoubleValue COMBAT_REGEN_DELAY_SECONDS;
    public static final ForgeConfigSpec.DoubleValue CHAKRA_CHARGE_BASE;
    public static final ForgeConfigSpec.DoubleValue CHAKRA_CHARGE_PER_ESPIRITO;
    public static final ForgeConfigSpec.DoubleValue CHARGE_RATE_MULT;
    public static final ForgeConfigSpec.DoubleValue CHARGE_INTERRUPT_SECONDS;
    public static final ForgeConfigSpec.DoubleValue STAT_CURVE_SCALE_S;
    public static final ForgeConfigSpec.DoubleValue STAT_CURVE_COEF_C;
    public static final ForgeConfigSpec.DoubleValue JUTSU_COST_NIN_SCALE_K;

    // Clãs & Sem Clã (Balanceamento Unificado)
    public static final ForgeConfigSpec.IntValue CLAN_STAT_BONUS_BASE;
    public static final ForgeConfigSpec.DoubleValue CLAN_STAT_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SEM_CLA_TP_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue SEM_CLA_UNIVERSAL_TP_DISCOUNT;

    // Passivas
    public static final ForgeConfigSpec.DoubleValue CORPO_CALEJADO_HEALTH_PERCENT;
    public static final ForgeConfigSpec.DoubleValue CORPO_CALEJADO_DEFENSE_X;
    public static final ForgeConfigSpec.DoubleValue VIGOR_SHINOBI_REGEN_PERCENT_PER_2S;
    public static final ForgeConfigSpec.DoubleValue REFLEXO_ANBU_DODGE_BONUS;
    public static final ForgeConfigSpec.DoubleValue PASSO_SILENCIOSO_MOVE_SPEED_BONUS;
    public static final ForgeConfigSpec.DoubleValue CONTROLE_REFINADO_REGEN_BONUS;
    public static final ForgeConfigSpec.DoubleValue SELO_RAPIDO_NINJUTSU_BONUS;
    public static final ForgeConfigSpec.DoubleValue MAESTRIA_ELEMENTAL_NINJUTSU_BONUS;
    public static final ForgeConfigSpec.DoubleValue FLUXO_ARMA_NINJUTSU_BONUS;
    public static final ForgeConfigSpec.DoubleValue SENJU_HERANCA_DEFENSE_X;
    public static final ForgeConfigSpec.DoubleValue SENJU_HERANCA_HEALTH_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_LACOS_HEALTH_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UCHIHA_INSTINTO_NINJUTSU_BONUS;
    public static final ForgeConfigSpec.DoubleValue UCHIHA_INSTINTO_DODGE_BONUS;

    // 10 Novas Passivas Universais
    public static final ForgeConfigSpec.DoubleValue PELE_DE_PEDRA_PHYSICAL_RES_PERCENT;
    public static final ForgeConfigSpec.DoubleValue VEU_CHAKRA_ELEMENTAL_RES_PERCENT;
    public static final ForgeConfigSpec.DoubleValue FOCO_ELEMENTAL_DAMAGE_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue RETORNO_CHAKRA_THRESHOLD_PERCENT;
    public static final ForgeConfigSpec.DoubleValue RETORNO_CHAKRA_REGEN_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue INSTINTO_SOBREVIVENCIA_HP_THRESHOLD_PERCENT;
    public static final ForgeConfigSpec.DoubleValue INSTINTO_SOBREVIVENCIA_DMG_RED_PERCENT;
    public static final ForgeConfigSpec.DoubleValue INSTINTO_SOBREVIVENCIA_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue INSTINTO_SOBREVIVENCIA_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue CONTRA_GOLPE_MELEE_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue CONTRA_GOLPE_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue GOLPE_DECISIVO_HP_THRESHOLD_PERCENT;
    public static final ForgeConfigSpec.DoubleValue GOLPE_DECISIVO_MELEE_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue PRESSAO_CONSTANTE_PER_HIT_PERCENT;
    public static final ForgeConfigSpec.DoubleValue PRESSAO_CONSTANTE_MAX_PERCENT;
    public static final ForgeConfigSpec.DoubleValue PRESSAO_CONSTANTE_WINDOW_SEC;
    public static final ForgeConfigSpec.DoubleValue MENTE_CALMA_DEBUFF_REDUCTION_PERCENT;
    public static final ForgeConfigSpec.DoubleValue RESPIRACAO_CONTROLADA_COST_REDUCTION_PERCENT;

    // 5 Novas Passivas Exclusivas Uchiha
    public static final ForgeConfigSpec.DoubleValue UCHIHA_OLHOS_LEEM_DODGE_BONUS;
    public static final ForgeConfigSpec.DoubleValue UCHIHA_CHAKRA_FOGO_COST_REDUCTION_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UCHIHA_CHAKRA_FOGO_DAMAGE_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UCHIHA_AFINIDADE_RAITON_DAMAGE_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UCHIHA_AFINIDADE_KATON_RAITON_RES_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UCHIHA_EFICIENCIA_SHARINGAN_UPKEEP_REDUCTION_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UCHIHA_SANGUE_DESPERTO_HP_THRESHOLD_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UCHIHA_SANGUE_DESPERTO_NIN_MULT_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UCHIHA_SANGUE_DESPERTO_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue UCHIHA_SANGUE_DESPERTO_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue MAX_PROJECTILE_JUTSU_DODGE_CHANCE;

    // 5 Novas Passivas Exclusivas Hyuga
    public static final ForgeConfigSpec.DoubleValue HYUGA_PRECISAO_CHAKRA_THRESHOLD_PERCENT;
    public static final ForgeConfigSpec.DoubleValue HYUGA_PRECISAO_MELEE_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue HYUGA_POSTURA_GENTIL_MELEE_DODGE_BONUS;
    public static final ForgeConfigSpec.DoubleValue HYUGA_CHAKRA_REFINADO_MAX_CK_PERCENT;
    public static final ForgeConfigSpec.DoubleValue HYUGA_CHAKRA_REFINADO_REGEN_BONUS;
    public static final ForgeConfigSpec.DoubleValue HYUGA_AVANCO_GENTIL_SPEED_BONUS;
    public static final ForgeConfigSpec.DoubleValue HYUGA_AVANCO_GENTIL_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue HYUGA_AVANCO_GENTIL_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue HYUGA_MARCA_TENKETSU_PHYSICAL_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue HYUGA_MARCA_TENKETSU_DURATION_SEC;

    // 5 Novas Passivas Exclusivas Uzumaki
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_CHAKRA_DENSO_MAX_CK_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_CHAKRA_DENSO_REGEN_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELOS_APRIMORADOS_DURATION_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_VONTADE_KNOCKBACK_RES;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_VONTADE_PHYSICAL_RES_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_LONGA_JORNADA_DELAY_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_LONGA_JORNADA_STEP_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_LONGA_JORNADA_STEP_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_LONGA_JORNADA_MAX_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_LONGA_JORNADA_COMBAT_TIMEOUT_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_MESTRE_SELOS_CD_REDUCTION_PERCENT;

    // 5 Novas Passivas Exclusivas Senju
    public static final ForgeConfigSpec.DoubleValue SENJU_FIBRA_MADEIRA_PHYSICAL_RES_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SENJU_SEIVA_VITAL_HEAL_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SENJU_SEIVA_VITAL_MAX_BONUS_HP_PER_HEAL;
    public static final ForgeConfigSpec.DoubleValue SENJU_RAIZES_PROFUNDAS_KNOCKBACK_RES;
    public static final ForgeConfigSpec.DoubleValue SENJU_RAIZES_PROFUNDAS_AOE_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SENJU_RAIZES_PROFUNDAS_AOE_MAX_BONUS_BLOCKS;
    public static final ForgeConfigSpec.DoubleValue SENJU_HARMONIA_OUT_OF_COMBAT_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_HARMONIA_HP_PERCENT_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_HARMONIA_MAX_HP_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_HARMONIA_CHAKRA_PERCENT_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_HARMONIA_MAX_CHAKRA_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MENTE_SERENA_POSITIVE_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SENJU_MENTE_SERENA_DEBUFF_REDUCTION_PERCENT;
    public static final ForgeConfigSpec.DoubleValue MAX_DEBUFF_DURATION_REDUCTION_PERCENT;

    // Jutsus (Dano / Cooldown s / Custo Chakra)
    public static final ForgeConfigSpec.DoubleValue FIREBALL_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue FIREBALL_CHAKRA_COST;
    public static final ForgeConfigSpec.IntValue FIREBALL_FIRE_SECONDS;

    public static final ForgeConfigSpec.DoubleValue PHOENIX_DAMAGE_PER_HIT;
    public static final ForgeConfigSpec.DoubleValue PHOENIX_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue PHOENIX_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue PHOENIX_PROJECTILE_SPEED;
    public static final ForgeConfigSpec.IntValue PHOENIX_FIRE_SECONDS;

    public static final ForgeConfigSpec.DoubleValue WATER_BALL_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue WATER_BALL_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue WATER_BALL_CHAKRA_COST;
    public static final ForgeConfigSpec.IntValue WATER_BALL_SLOW_TICKS;

    public static final ForgeConfigSpec.DoubleValue LEAF_HURRICANE_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue LEAF_HURRICANE_TAI_COEF;
    public static final ForgeConfigSpec.DoubleValue LEAF_HURRICANE_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue LEAF_HURRICANE_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue RASENGAN_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue RASENGAN_ESP_COEF;
    public static final ForgeConfigSpec.DoubleValue RASENGAN_NIN_COEF;
    public static final ForgeConfigSpec.DoubleValue RASENGAN_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue RASENGAN_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue KAWARIMI_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue KAWARIMI_CHAKRA_COST;

    // 10 Novas Skills Universais
    public static final ForgeConfigSpec.DoubleValue WIND_BLADE_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue WIND_BLADE_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue WIND_BLADE_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue WIND_BLADE_PROJECTILE_SPEED;
    public static final ForgeConfigSpec.DoubleValue WIND_BLADE_AREA_RADIUS;

    public static final ForgeConfigSpec.DoubleValue GREAT_BREAKTHROUGH_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue GREAT_BREAKTHROUGH_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue GREAT_BREAKTHROUGH_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue GREAT_BREAKTHROUGH_RANGE;
    public static final ForgeConfigSpec.DoubleValue GREAT_BREAKTHROUGH_PUSH;

    public static final ForgeConfigSpec.DoubleValue STONE_ARMOR_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue STONE_ARMOR_DMG_REDUCTION_PERCENT;
    public static final ForgeConfigSpec.DoubleValue STONE_ARMOR_SPEED_PENALTY_PERCENT;
    public static final ForgeConfigSpec.DoubleValue STONE_ARMOR_PHYSICAL_RES_PERCENT;
    public static final ForgeConfigSpec.DoubleValue STONE_ARMOR_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue STONE_ARMOR_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue EARTH_TREMOR_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue EARTH_TREMOR_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue EARTH_TREMOR_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue EARTH_TREMOR_RADIUS;
    public static final ForgeConfigSpec.DoubleValue EARTH_TREMOR_SLOW_PERCENT;
    public static final ForgeConfigSpec.DoubleValue EARTH_TREMOR_SLOW_SEC;

    public static final ForgeConfigSpec.DoubleValue LIGHTNING_DISCHARGE_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_DISCHARGE_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_DISCHARGE_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_DISCHARGE_RANGE;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_DISCHARGE_SLOW_PERCENT;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_DISCHARGE_SLOW_SEC;

    public static final ForgeConfigSpec.DoubleValue LIGHTNING_LANCE_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_LANCE_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_LANCE_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue LIGHTNING_LANCE_PROJECTILE_SPEED;

    public static final ForgeConfigSpec.DoubleValue SHUNSHIN_RANGE;
    public static final ForgeConfigSpec.DoubleValue SHUNSHIN_MELEE_BONUS_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SHUNSHIN_BUFF_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue SHUNSHIN_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue SHUNSHIN_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue WATER_DRAGON_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue WATER_DRAGON_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue WATER_DRAGON_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue WATER_DRAGON_SLOW_PERCENT;
    public static final ForgeConfigSpec.DoubleValue WATER_DRAGON_SLOW_SEC;
    public static final ForgeConfigSpec.DoubleValue WATER_DRAGON_PROJECTILE_SPEED;
    public static final ForgeConfigSpec.DoubleValue WATER_DRAGON_AREA_RADIUS;

    public static final ForgeConfigSpec.DoubleValue KAI_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue KAI_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue KAI_IMMUNITY_SEC;

    public static final ForgeConfigSpec.DoubleValue SHURIKEN_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue SHURIKEN_TAI_COEF;
    public static final ForgeConfigSpec.DoubleValue SHURIKEN_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue SHURIKEN_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue SHURIKEN_RANGE;
    public static final ForgeConfigSpec.DoubleValue SHURIKEN_PROJECTILE_SPEED;

    // Skills de Clã (Balanceamento Unificado)
    public static final ForgeConfigSpec.DoubleValue SHARINGAN_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue SHARINGAN_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue SHARINGAN_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue SHARINGAN_UPKEEP_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue SHARINGAN_NINJUTSU_BONUS;
    public static final ForgeConfigSpec.DoubleValue SHARINGAN_DODGE_BONUS;
    public static final ForgeConfigSpec.DoubleValue SHARINGAN_MOVE_SPEED_BONUS;
    public static final ForgeConfigSpec.DoubleValue SHARINGAN_2_PROJECTILE_DODGE_BONUS;
    public static final ForgeConfigSpec.DoubleValue SHARINGAN_2_NINJUTSU_MULT_ADD;
    public static final ForgeConfigSpec.DoubleValue SHARINGAN_2_UPKEEP_PER_SEC;

    public static final ForgeConfigSpec.DoubleValue GENJUTSU_ILUSAO_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue GENJUTSU_ILUSAO_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue GENJUTSU_ILUSAO_RANGE;
    public static final ForgeConfigSpec.DoubleValue GENJUTSU_ILUSAO_BLIND_SEC;
    public static final ForgeConfigSpec.DoubleValue GENJUTSU_ILUSAO_SLOW_PERCENT;
    public static final ForgeConfigSpec.DoubleValue GENJUTSU_ILUSAO_SLOW_SEC;
    public static final ForgeConfigSpec.DoubleValue GENJUTSU_ILUSAO_IMMUNITY_SEC;

    public static final ForgeConfigSpec.DoubleValue FIRE_DRAGON_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue FIRE_DRAGON_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue FIRE_DRAGON_CHAKRA_COST;
    public static final ForgeConfigSpec.IntValue FIRE_DRAGON_FIRE_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FIRE_DRAGON_PROJECTILE_SPEED;
    public static final ForgeConfigSpec.DoubleValue FIRE_DRAGON_AREA_RADIUS;

    public static final ForgeConfigSpec.DoubleValue CHAKRA_MIRROR_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue CHAKRA_MIRROR_MAX_REFLECT_TARGET_HP_PERCENT;
    public static final ForgeConfigSpec.DoubleValue CHAKRA_MIRROR_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue CHAKRA_MIRROR_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue CHIDORI_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue CHIDORI_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue CHIDORI_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue CHIDORI_RANGE;

    public static final ForgeConfigSpec.DoubleValue BYAKUGAN_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue BYAKUGAN_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue BYAKUGAN_UPKEEP_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue BYAKUGAN_MELEE_BONUS;
    public static final ForgeConfigSpec.DoubleValue BYAKUGAN_MOVE_SPEED_BONUS;
    public static final ForgeConfigSpec.DoubleValue BYAKUGAN_CHAKRA_DRAIN;
    public static final ForgeConfigSpec.DoubleValue BYAKUGAN_CHAKRA_DRAIN_PERCENT;
    public static final ForgeConfigSpec.DoubleValue BYAKUGAN_GENTLE_FIST_TARGET_HP_PERCENT;
    public static final ForgeConfigSpec.DoubleValue BYAKUGAN_GENTLE_FIST_TARGET_HP_CAP;
    public static final ForgeConfigSpec.IntValue TENKETSU_SEAL_HITS_REQUIRED;
    public static final ForgeConfigSpec.IntValue TENKETSU_SEAL_HIT_INTERVAL_TICKS;
    public static final ForgeConfigSpec.DoubleValue TENKETSU_SEAL_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue TENKETSU_SEAL_IMMUNITY_SEC;
    public static final ForgeConfigSpec.DoubleValue TENKETSU_SEAL_CHAKRA_DRAIN_PERCENT;

    // 5 Novas Skills Exclusivas Hyuga
    public static final ForgeConfigSpec.DoubleValue SEALING_PALM_CHAKRA_DRAIN_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SEALING_PALM_REGEN_BLOCK_SEC;
    public static final ForgeConfigSpec.DoubleValue SEALING_PALM_IMMUNITY_SEC;
    public static final ForgeConfigSpec.DoubleValue SEALING_PALM_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue SEALING_PALM_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue SEALING_PALM_RANGE;

    public static final ForgeConfigSpec.IntValue PALMAS_64_HITS;
    public static final ForgeConfigSpec.DoubleValue PALMAS_64_MELEE_HIT_PERCENT;
    public static final ForgeConfigSpec.DoubleValue PALMAS_64_CHAKRA_DRAIN_PERCENT;
    public static final ForgeConfigSpec.DoubleValue PALMAS_64_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue PALMAS_64_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue PALMAS_64_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue PALMAS_64_RANGE;

    public static final ForgeConfigSpec.DoubleValue KAITEN_IMMUNITY_SEC;
    public static final ForgeConfigSpec.DoubleValue KAITEN_RADIUS;
    public static final ForgeConfigSpec.DoubleValue KAITEN_PUSH_BLOCKS;
    public static final ForgeConfigSpec.DoubleValue KAITEN_VULN_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue KAITEN_VULN_SLOW_PERCENT;
    public static final ForgeConfigSpec.DoubleValue KAITEN_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue KAITEN_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue VACUUM_PALM_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue VACUUM_PALM_TAI_COEF;
    public static final ForgeConfigSpec.DoubleValue VACUUM_PALM_RANGE;
    public static final ForgeConfigSpec.DoubleValue VACUUM_PALM_PROJECTILE_SPEED;
    public static final ForgeConfigSpec.DoubleValue VACUUM_PALM_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue VACUUM_PALM_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue TOTAL_VISION_RADIUS;
    public static final ForgeConfigSpec.DoubleValue TOTAL_VISION_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue TOTAL_VISION_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue TOTAL_VISION_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue UZUMAKI_CHAINS_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_CHAINS_ESP_COEF;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_CHAINS_NIN_COEF;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_CHAINS_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_CHAINS_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_CHAINS_RANGE;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_CHAINS_PULL_STRENGTH;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_CHAINS_DEBUFF_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_CHAINS_NIN_SUPPRESSION_PERCENT;

    // 5 Novas Skills Exclusivas Uzumaki
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELO_CONTENCAO_RANGE;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELO_CONTENCAO_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELO_CONTENCAO_SLOW_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELO_CONTENCAO_IMMUNITY_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELO_CONTENCAO_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELO_CONTENCAO_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue UZUMAKI_ANCORAGEM_CAST_RANGE;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_ANCORAGEM_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_ANCORAGEM_LEASH_DISTANCE;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_ANCORAGEM_PULL_BLOCKS;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_ANCORAGEM_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_ANCORAGEM_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELO_ABSORCAO_RANGE;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELO_ABSORCAO_STEAL_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELO_ABSORCAO_RETURN_RATIO;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELO_ABSORCAO_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_SELO_ABSORCAO_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue UZUMAKI_RASENGAN_GIGANTE_MULT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_RASENGAN_GIGANTE_PUSH_BLOCKS;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_RASENGAN_GIGANTE_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_RASENGAN_GIGANTE_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue UZUMAKI_FOLEGO_CHAKRA_RESTORE_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_FOLEGO_HP_RESTORE_PERCENT;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_FOLEGO_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_FOLEGO_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue UZUMAKI_FOLEGO_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue SENJU_VITALITY_HEAL_BASE_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SENJU_VITALITY_HEAL_NIN_MAX_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SENJU_VITALITY_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_VITALITY_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue SENJU_VITALITY_COST_PCT_MAX_CHAKRA;
    public static final ForgeConfigSpec.DoubleValue SENJU_VITALITY_BUFF_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_VITALITY_REGEN_PERCENT_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_VITALITY_DAMAGE_REDUCTION_PERCENT;

    // 5 Novas Skills Exclusivas Senju
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_RAIZES_RANGE;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_RAIZES_ROOT_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_RAIZES_SLOW_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_RAIZES_SLOW_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_RAIZES_IMMUNITY_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_RAIZES_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_RAIZES_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_ESCUDO_HP_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_ESCUDO_MAX_ABSORB;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_ESCUDO_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_ESCUDO_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_ESCUDO_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_LANCA_DAMAGE_BASE;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_LANCA_PROJECTILE_SPEED;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_LANCA_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_LANCA_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_FLORESTA_RADIUS;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_FLORESTA_DURATION_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_FLORESTA_SLOW_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_FLORESTA_HEAL_PERCENT_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_FLORESTA_MAX_HEAL_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_FLORESTA_COOLDOWN_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_MOKUTON_FLORESTA_CHAKRA_COST;

    public static final ForgeConfigSpec.DoubleValue SENJU_ASHURA_DAMAGE_REDUCTION_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SENJU_ASHURA_HEAL_PERCENT_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_ASHURA_MAX_HEAL_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_ASHURA_SPEED_PENALTY_PERCENT;
    public static final ForgeConfigSpec.DoubleValue SENJU_ASHURA_UPKEEP_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue SENJU_ASHURA_CHAKRA_COST;
    public static final ForgeConfigSpec.DoubleValue SENJU_ASHURA_COOLDOWN_SEC;

    // Combate
    public static final ForgeConfigSpec.BooleanValue ALLOW_JUTSU_PVP;
    public static final ForgeConfigSpec.DoubleValue PLAYER_MAX_ELEMENTAL_RESISTANCE;
    public static final ForgeConfigSpec.DoubleValue MAX_CONDITIONAL_DAMAGE_REDUCTION_PERCENT;
    public static final ForgeConfigSpec.DoubleValue WEAKNESS_LEVEL1_REDUCTION_PERCENT;
    public static final ForgeConfigSpec.DoubleValue WEAKNESS_LEVEL2_REDUCTION_PERCENT;
    public static final ForgeConfigSpec.DoubleValue MIN_MELEE_DAMAGE_FLOOR;
    public static final ForgeConfigSpec.BooleanValue CONSECUTIVE_CAST_PENALTY_ENABLED;
    public static final ForgeConfigSpec.DoubleValue CONSECUTIVE_CAST_PENALTY_PERCENT;
    public static final ForgeConfigSpec.DoubleValue CONSECUTIVE_CAST_WINDOW_SEC;
    public static final ForgeConfigSpec.IntValue ITEM_STAT_BONUS_CAP_PERCENT;
    public static final ForgeConfigSpec.IntValue ITEM_STAT_BONUS_CAP_MIN;

    // Stamina
    public static final ForgeConfigSpec.BooleanValue STAMINA_ENABLED;
    public static final ForgeConfigSpec.DoubleValue STAMINA_BASE_MAX;
    public static final ForgeConfigSpec.DoubleValue STAMINA_SPRINT_COST_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue STAMINA_JUMP_COST;
    public static final ForgeConfigSpec.DoubleValue STAMINA_MELEE_ATTACK_COST;
    public static final ForgeConfigSpec.IntValue STAMINA_MELEE_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.DoubleValue STAMINA_REGEN_PER_SEC;
    public static final ForgeConfigSpec.DoubleValue STAMINA_REGEN_DELAY_SECONDS;
    public static final ForgeConfigSpec.DoubleValue STAMINA_EXHAUSTED_RECOVERY_THRESHOLD;

    // Comida / Regeneração RPG
    public static final ForgeConfigSpec.BooleanValue FOOD_HIDE_VANILLA_BAR;
    public static final ForgeConfigSpec.BooleanValue FOOD_ALLOW_EAT_WHEN_HURT;
    public static final ForgeConfigSpec.DoubleValue FOOD_EAT_HEAL_PERCENT_PER_NUTRITION;
    public static final ForgeConfigSpec.DoubleValue FOOD_NATURAL_REGEN_SCALE_MULT;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("progressao");
        GRANT_TP_ON_NPC_KILL = builder
            .comment("Se false (padrão), matar Custom NPCs NÃO dá TP automaticamente; TP deve ser dado por comandos/missões/treino.")
            .define("grantTpOnNpcKill", false);
        GRANT_TP_ON_MOB_KILL = builder
            .comment("Se false (padrão), matar mobs comuns NÃO dá TP automaticamente; TP vem apenas de comandos/missões/treino.")
            .define("grantTpOnMobKill", false);
        GRANT_TP_ON_PLAYER_KILL = builder
            .comment("Se false (padrão), derrotar jogadores NÃO dá TP automaticamente.")
            .define("grantTpOnPlayerKill", false);
        MAX_TP_PER_KILL = builder
            .comment("Limite máximo de TP ganho em um único abate caso algum ganho por abate esteja ativado.")
            .defineInRange("maxTpPerKill", 250, 1, 1_000_000);
        NPC_TP_MULTIPLIER = builder
            .comment("Multiplicador de TP baseado na vida máxima ao matar um Custom NPC (usado apenas se grantTpOnNpcKill = true).")
            .defineInRange("npcTpMultiplier", 0.25D, 0.0D, 100.0D);
        MOB_TP_MULTIPLIER = builder
            .comment("Multiplicador de TP baseado na vida máxima ao matar mobs hostis (usado apenas se grantTpOnMobKill = true).")
            .defineInRange("mobTpMultiplier", 0.20D, 0.0D, 100.0D);
        PLAYER_TP_MULTIPLIER = builder
            .comment("Multiplicador de TP baseado na vida máxima ao derrotar outro jogador (usado apenas se grantTpOnPlayerKill = true).")
            .defineInRange("playerTpMultiplier", 0.30D, 0.0D, 100.0D);
        STARTING_TP = builder
            .comment("Quantidade de TP inicial concedida na primeira entrada do jogador.")
            .defineInRange("startingTp", 0, 0, 100_000);
        KEEP_PROGRESS_ON_DEATH = builder
            .comment("Se true, o jogador mantém TP, Status, Skills e Passivas ao morrer.")
            .define("keepProgressOnDeath", true);
        STAT_COST_BASE = builder
            .comment("Custo inicial em TP para comprar o 1º ponto de qualquer atributo.")
            .defineInRange("statCostBase", 2, 1, 100_000);
        STAT_COST_STEP_INTERVAL = builder
            .comment("A cada quantos pontos totais upados (somando todos os atributos) o custo sobe.")
            .defineInRange("statCostStepInterval", 2, 1, 1000);
        STAT_COST_STEP_INCREASE = builder
            .comment("Quanto de TP o custo aumenta a cada intervalo atingido (fórmula: base + (totalPontos / intervalo) * aumento).")
            .defineInRange("statCostStepIncrease", 1, 0, 10_000);
        builder.pop();

        builder.push("atributos");
        BASE_HEALTH = builder
            .comment("Vida máxima base com 0 pontos investidos (padrão 3A: 30.0).")
            .defineInRange("baseHealth", 30.0D, 1.0D, 10_000.0D);
        HEALTH_PER_TOTAL_STAT_POINT = builder
            .comment("Vida extra ganha por ponto base investido em QUALQUER atributo (padrão 3A: 1.25).")
            .defineInRange("healthPerTotalStatPoint", 1.25D, 0.0D, 1000.0D);
        HEALTH_PER_VITALIDADE = builder
            .comment("Vida extra adicional por ponto efetivo de Vitalidade (soma-se ao ganho por ponto total; padrão 3A: 1.65).")
            .defineInRange("healthPerVitalidade", 1.65D, 0.0D, 1000.0D);
        TAIJUTSU_DAMAGE_PER_POINT = builder
            .comment("Dano corpo a corpo adicionado por ponto efetivo de Taijutsu (padrão 3A: 0.13).")
            .defineInRange("taijutsuDamagePerPoint", 0.13D, 0.0D, 100.0D);
        BASE_FIST_BONUS_DAMAGE = builder
            .comment("Bônus fixo de ataque somado ao 1.0 vanilla do punho (1.0 => punho base = 2.0; padrão 3A: 1.0).")
            .defineInRange("baseFistBonusDamage", 1.0D, 0.0D, 100.0D);
        NINJUTSU_MULTIPLIER_PER_POINT = builder
            .comment("Multiplicador adicional de Ninjutsu por ponto efetivo de NIN (padrão 3A: 0.068 = +6.8%/ponto).")
            .defineInRange("ninjutsuMultiplierPerPoint", 0.068D, 0.0D, 10.0D);
        STAT_CURVE_SCALE_S = builder
            .comment("Escala S da curva de retorno decrescente em VIT, TAI, NIN e ESP: efetivo = pts * S / (S + c * pts). Padrão: 100.")
            .defineInRange("statCurveScaleS", 100.0D, 1.0D, 10_000.0D);
        STAT_CURVE_COEF_C = builder
            .comment("Coeficiente c da curva de retorno decrescente em VIT, TAI, NIN e ESP (0 = desativado). Padrão: 0.5.")
            .defineInRange("statCurveCoefC", 0.5D, 0.0D, 100.0D);
        JUTSU_COST_NIN_SCALE_K = builder
            .comment("Fator k do custo de chakra escalado com Ninjutsu: base * (1 + k * (ninMult - 1)). Padrão: 1.0.")
            .defineInRange("jutsuCostNinScaleK", 1.0D, 0.0D, 10.0D);
        AGI_DODGE_ASYMPTOTE = builder
            .comment("Assíntota máxima de esquiva fornecida por Agilidade (fórmula: assintota * AGI / (AGI + escala)).")
            .defineInRange("agiDodgeAsymptote", 0.28D, 0.0D, 0.90D);
        AGI_DODGE_HALF_SCALE = builder
            .comment("Pontos de Agilidade necessários para atingir metade da assíntota de esquiva.")
            .defineInRange("agiDodgeHalfScale", 120.0D, 1.0D, 10_000.0D);
        MAX_DODGE_CHANCE = builder
            .comment("Teto máximo de esquiva total (AGI + passivas + Sharingan; padrão 3A: 0.35 = 35%).")
            .defineInRange("maxDodgeChance", 0.35D, 0.0D, 0.90D);
        AGI_CDR_MAX = builder
            .comment("Redução máxima de cooldown de Jutsus por Agilidade (padrão 3A: 0.35 = 35%).")
            .defineInRange("agiCooldownReductionMax", 0.35D, 0.0D, 0.80D);
        AGI_CDR_HALF_SCALE = builder
            .comment("Pontos de Agilidade necessários para atingir metade da redução máxima de cooldown.")
            .defineInRange("agiCooldownReductionHalfScale", 150.0D, 1.0D, 10_000.0D);
        AGI_MOVE_SPEED_MAX = builder
            .comment("Teto máximo do bônus de velocidade de movimento por Agilidade + passivas (padrão 3A: 0.60 = +60%).")
            .defineInRange("agiMoveSpeedMax", 0.60D, 0.0D, 5.0D);
        AGI_MOVE_SPEED_HALF_SCALE = builder
            .comment("Pontos de Agilidade para metade do ganho assintótico de velocidade de movimento.")
            .defineInRange("agiMoveSpeedHalfScale", 150.0D, 1.0D, 10_000.0D);
        VITALIDADE_DEFENSE_COEF = builder
            .comment("Contribuição de cada ponto de Vitalidade para o fator X da defesa 100/(100+X) (padrão 3A: 0.35).")
            .defineInRange("vitalidadeDefenseCoef", 0.35D, 0.0D, 100.0D);
        ESP_MAX_CHAKRA_PER_POINT = builder
            .comment("Chakra máximo adicional por ponto efetivo (curvo) de Espírito. Padrão: 10.0.")
            .defineInRange("espMaxChakraPerPoint", 10.0D, 0.0D, 1000.0D);
        CHAKRA_REGEN_BASE = builder
            .comment("Regeneração passiva base de chakra/s com 0 ESP (padrão 3A: 1.2).")
            .defineInRange("chakraRegenBase", 1.2D, 0.0D, 1000.0D);
        CHAKRA_REGEN_PER_ESPIRITO = builder
            .comment("Regeneração passiva de chakra/s adicionada por ponto efetivo de Espírito (padrão 3A: 0.14).")
            .defineInRange("chakraRegenPerEspirito", 0.14D, 0.0D, 100.0D);
        COMBAT_REGEN_MULT = builder
            .comment("Multiplicador da regeneração passiva de chakra durante a janela de combate após lançar um jutsu (padrão: 0.25 = 25%).")
            .defineInRange("combatRegenMult", 0.25D, 0.0D, 2.0D);
        COMBAT_REGEN_DELAY_SECONDS = builder
            .comment("Duração em segundos da regeneração reduzida de combate após lançar um jutsu (padrão: 6.0s).")
            .defineInRange("combatRegenDelaySeconds", 6.0D, 0.0D, 60.0D);
        CHAKRA_CHARGE_BASE = builder
            .comment("Carga ativa base de chakra/s segurando [C] com 0 ESP (padrão 3A: 14.0).")
            .defineInRange("chakraChargeBase", 14.0D, 0.0D, 1000.0D);
        CHAKRA_CHARGE_PER_ESPIRITO = builder
            .comment("Carga ativa de chakra/s adicionada por ponto efetivo de Espírito (padrão 3A: 0.80).")
            .defineInRange("chakraChargePerEspirito", 0.80D, 0.0D, 100.0D);
        CHARGE_RATE_MULT = builder
            .comment("Multiplicador global da velocidade de carga segurando [C] (padrão: 0.5 = 50%).")
            .defineInRange("chargeRateMult", 0.5D, 0.05D, 5.0D);
        CHARGE_INTERRUPT_SECONDS = builder
            .comment("Tempo em segundos que [C] fica bloqueado após o jogador receber dano (padrão: 1.5s).")
            .defineInRange("chargeInterruptSeconds", 1.5D, 0.0D, 30.0D);
        builder.pop();

        builder.push("clas");
        CLAN_STAT_BONUS_BASE = builder
            .comment("Pontos base do bônus escalonado de clã (pool = base + round(totalPontos * pct)).")
            .defineInRange("clanStatBonusBase", 4, 0, 100);
        CLAN_STAT_BONUS_PERCENT = builder
            .comment("Fração do total de pontos base somada ao bônus de clã (0.04 = +4%). Sem Clã recebe o mesmo pool como pontos livres.")
            .defineInRange("clanStatBonusPercent", 0.04D, 0.0D, 1.0D);
        SEM_CLA_TP_MULTIPLIER = builder
            .comment("Multiplicador de ganho de TP em missões/abates para Sem Clã (1.25 = +25% TP).")
            .defineInRange("semClaTpMultiplier", 1.25D, 1.0D, 5.0D);
        SEM_CLA_UNIVERSAL_TP_DISCOUNT = builder
            .comment("Desconto de custo em TP para Sem Clã na árvore universal de skills e passivas (0.20 = -20%).")
            .defineInRange("semClaUniversalTpDiscount", 0.20D, 0.0D, 0.80D);
        builder.pop();

        builder.push("passivas");
        CORPO_CALEJADO_HEALTH_PERCENT = builder
            .comment("Bônus percentual de vida máxima concedido por Corpo Calejado (0.05 = +5%).")
            .defineInRange("corpoCalejadoHealthPercent", 0.05D, 0.0D, 5.0D);
        CORPO_CALEJADO_DEFENSE_X = builder
            .comment("Pontos adicionados ao fator X da defesa 100/(100+X) por Corpo Calejado (padrão 3A: 12.0).")
            .defineInRange("corpoCalejadoDefenseX", 12.0D, 0.0D, 1000.0D);
        VIGOR_SHINOBI_REGEN_PERCENT_PER_2S = builder
            .comment("Fração da vida máxima regenerada a cada 2s por Vigor Shinobi (0.002 = 0.2% HP Máx/2s).")
            .defineInRange("vigorShinobiRegenPercentPer2s", 0.002D, 0.0D, 0.5D);
        REFLEXO_ANBU_DODGE_BONUS = builder
            .comment("Bônus de esquiva concedido por Reflexos da ANBU (padrão 3A: 0.04 = +4%).")
            .defineInRange("reflexoAnbuDodgeBonus", 0.04D, 0.0D, 0.5D);
        PASSO_SILENCIOSO_MOVE_SPEED_BONUS = builder
            .comment("Bônus adicional de velocidade concedido por Passo Silencioso (padrão: 0.05 = +5%).")
            .defineInRange("passoSilenciosoMoveSpeedBonus", 0.05D, 0.0D, 1.0D);
        CONTROLE_REFINADO_REGEN_BONUS = builder
            .comment("Regeneração passiva de chakra/s adicional concedida por Controle Refinado (padrão 3A: 1.2).")
            .defineInRange("controleRefinadoRegenBonus", 1.2D, 0.0D, 100.0D);
        SELO_RAPIDO_NINJUTSU_BONUS = builder
            .comment("Bônus de Ninjutsu concedido por Selos de Mão Ágeis (padrão 3A: 0.12 = +12%).")
            .defineInRange("seloRapidoNinjutsuBonus", 0.12D, 0.0D, 5.0D);
        MAESTRIA_ELEMENTAL_NINJUTSU_BONUS = builder
            .comment("Bônus de Ninjutsu concedido por Maestria Elemental (padrão 3A: 0.18 = +18%).")
            .defineInRange("maestriaElementalNinjutsuBonus", 0.18D, 0.0D, 5.0D);
        FLUXO_ARMA_NINJUTSU_BONUS = builder
            .comment("Bônus de Ninjutsu concedido por Fluxo de Chakra em Armas (padrão 3A: 0.06 = +6%).")
            .defineInRange("fluxoArmaNinjutsuBonus", 0.06D, 0.0D, 5.0D);
        SENJU_HERANCA_DEFENSE_X = builder
            .comment("Pontos adicionados ao fator X da defesa 100/(100+X) por Herança Corporal Senju (padrão: 7.0).")
            .defineInRange("senjuHerancaDefenseX", 7.0D, 0.0D, 1000.0D);
        SENJU_HERANCA_HEALTH_PERCENT = builder
            .comment("Bônus percentual de vida máxima por Herança Corporal Senju (0.04 = +4%).")
            .defineInRange("senjuHerancaHealthPercent", 0.04D, 0.0D, 5.0D);
        UZUMAKI_LACOS_HEALTH_PERCENT = builder
            .comment("Bônus percentual de vida máxima por Linhagem Vital Uzumaki (0.075 = +7.5%).")
            .defineInRange("uzumakiLacosHealthPercent", 0.075D, 0.0D, 5.0D);
        UCHIHA_INSTINTO_NINJUTSU_BONUS = builder
            .comment("Bônus de Ninjutsu de Instinto Uchiha (0.06 = +6%).")
            .defineInRange("uchihaInstintoNinjutsuBonus", 0.06D, 0.0D, 5.0D);
        UCHIHA_INSTINTO_DODGE_BONUS = builder
            .comment("Bônus de esquiva de Instinto Uchiha (0.02 = +2%).")
            .defineInRange("uchihaInstintoDodgeBonus", 0.02D, 0.0D, 0.5D);
        PELE_DE_PEDRA_PHYSICAL_RES_PERCENT = builder
            .comment("Resistência Física (%) concedida por Pele de Pedra (padrão: 4.0%).")
            .defineInRange("peleDePedraPhysicalResPercent", 4.0D, 0.0D, 100.0D);
        VEU_CHAKRA_ELEMENTAL_RES_PERCENT = builder
            .comment("Resistência aos 5 elementos (%) concedida por Véu de Chakra Elemental (padrão: 8.0%).")
            .defineInRange("veuChakraElementalResPercent", 8.0D, 0.0D, 100.0D);
        FOCO_ELEMENTAL_DAMAGE_BONUS_PERCENT = builder
            .comment("Bônus de dano elemental (%) nos 5 elementos concedido por Foco Elemental (padrão: 6.0%).")
            .defineInRange("focoElementalDamageBonusPercent", 6.0D, 0.0D, 500.0D);
        RETORNO_CHAKRA_THRESHOLD_PERCENT = builder
            .comment("Limiar de Chakra (%) para ativar Retorno de Chakra (padrão: 25.0%).")
            .defineInRange("retornoChakraThresholdPercent", 25.0D, 0.0D, 100.0D);
        RETORNO_CHAKRA_REGEN_BONUS_PERCENT = builder
            .comment("Bônus percentual de regeneração passiva em Retorno de Chakra (padrão: 30.0%).")
            .defineInRange("retornoChakraRegenBonusPercent", 30.0D, 0.0D, 500.0D);
        INSTINTO_SOBREVIVENCIA_HP_THRESHOLD_PERCENT = builder
            .comment("Limiar de Vida (%) para ativar Instinto de Sobrevivência (padrão: 30.0%).")
            .defineInRange("instintoSobrevivenciaHpThresholdPercent", 30.0D, 0.0D, 100.0D);
        INSTINTO_SOBREVIVENCIA_DMG_RED_PERCENT = builder
            .comment("Redução de dano recebido (%) durante Instinto de Sobrevivência (padrão: 10.0%).")
            .defineInRange("instintoSobrevivenciaDmgRedPercent", 10.0D, 0.0D, 90.0D);
        INSTINTO_SOBREVIVENCIA_DURATION_SEC = builder
            .comment("Duração em segundos de Instinto de Sobrevivência (padrão: 5.0s).")
            .defineInRange("instintoSobrevivenciaDurationSec", 5.0D, 0.5D, 60.0D);
        INSTINTO_SOBREVIVENCIA_COOLDOWN_SEC = builder
            .comment("Cooldown em segundos de Instinto de Sobrevivência (padrão: 60.0s).")
            .defineInRange("instintoSobrevivenciaCooldownSec", 60.0D, 1.0D, 600.0D);
        CONTRA_GOLPE_MELEE_BONUS_PERCENT = builder
            .comment("Bônus de dano melee (%) após esquivar com Contra-golpe (padrão: 15.0%).")
            .defineInRange("contraGolpeMeleeBonusPercent", 15.0D, 0.0D, 200.0D);
        CONTRA_GOLPE_DURATION_SEC = builder
            .comment("Janela em segundos para usar o Contra-golpe após esquivar (padrão: 3.0s).")
            .defineInRange("contraGolpeDurationSec", 3.0D, 0.5D, 30.0D);
        GOLPE_DECISIVO_HP_THRESHOLD_PERCENT = builder
            .comment("Limiar de Vida (%) do alvo para ativar Golpe Decisivo (padrão: 35.0%).")
            .defineInRange("golpeDecisivoHpThresholdPercent", 35.0D, 0.0D, 100.0D);
        GOLPE_DECISIVO_MELEE_BONUS_PERCENT = builder
            .comment("Bônus de dano melee (%) de Golpe Decisivo contra alvos feridos (padrão: 10.0%).")
            .defineInRange("golpeDecisivoMeleeBonusPercent", 10.0D, 0.0D, 200.0D);
        PRESSAO_CONSTANTE_PER_HIT_PERCENT = builder
            .comment("Bônus melee (%) por golpe consecutivo em Pressão Constante (padrão: 2.0%).")
            .defineInRange("pressaoConstantePerHitPercent", 2.0D, 0.0D, 50.0D);
        PRESSAO_CONSTANTE_MAX_PERCENT = builder
            .comment("Teto máximo de bônus melee (%) em Pressão Constante (padrão: 10.0%).")
            .defineInRange("pressaoConstanteMaxPercent", 10.0D, 0.0D, 200.0D);
        PRESSAO_CONSTANTE_WINDOW_SEC = builder
            .comment("Janela em segundos para manter combo de Pressão Constante no mesmo alvo (padrão: 3.0s).")
            .defineInRange("pressaoConstanteWindowSec", 3.0D, 0.5D, 30.0D);
        MENTE_CALMA_DEBUFF_REDUCTION_PERCENT = builder
            .comment("Redução percentual na duração de efeitos negativos por Mente Calma (padrão: 25.0%).")
            .defineInRange("menteCalmaDebuffReductionPercent", 25.0D, 0.0D, 90.0D);
        RESPIRACAO_CONTROLADA_COST_REDUCTION_PERCENT = builder
            .comment("Redução (%) do custo de Caminhar na Água e Escalar Paredes com Respiração Controlada (padrão: 30.0%).")
            .defineInRange("respiracaoControladaCostReductionPercent", 30.0D, 0.0D, 90.0D);

        UCHIHA_OLHOS_LEEM_DODGE_BONUS = builder
            .comment("Esquiva extra contra projéteis e jutsus de Olhos que Leem (padrão: 0.06 = +6%).")
            .defineInRange("uchihaOlhosLeemDodgeBonus", 0.06D, 0.0D, 0.50D);
        UCHIHA_CHAKRA_FOGO_COST_REDUCTION_PERCENT = builder
            .comment("Redução de custo de chakra (%) em jutsus Katon por Chakra do Fogo (padrão: 15.0%).")
            .defineInRange("uchihaChakraFogoCostReductionPercent", 15.0D, 0.0D, 80.0D);
        UCHIHA_CHAKRA_FOGO_DAMAGE_BONUS_PERCENT = builder
            .comment("Bônus de dano Katon (%) por Chakra do Fogo (padrão: 8.0%).")
            .defineInRange("uchihaChakraFogoDamageBonusPercent", 8.0D, 0.0D, 500.0D);
        UCHIHA_AFINIDADE_RAITON_DAMAGE_BONUS_PERCENT = builder
            .comment("Bônus de dano Raiton (%) por Afinidade de Fogo e Raio (padrão: 10.0%).")
            .defineInRange("uchihaAfinidadeRaitonDamageBonusPercent", 10.0D, 0.0D, 500.0D);
        UCHIHA_AFINIDADE_KATON_RAITON_RES_PERCENT = builder
            .comment("Resistência a Katon e Raiton (%) por Afinidade de Fogo e Raio (padrão: 10.0%).")
            .defineInRange("uchihaAfinidadeKatonRaitonResPercent", 10.0D, 0.0D, 100.0D);
        UCHIHA_EFICIENCIA_SHARINGAN_UPKEEP_REDUCTION_PERCENT = builder
            .comment("Redução (%) na manutenção por segundo do Sharingan por Eficiência Sharingan (padrão: 25.0%).")
            .defineInRange("uchihaEficienciaSharinganUpkeepReductionPercent", 25.0D, 0.0D, 90.0D);
        UCHIHA_SANGUE_DESPERTO_HP_THRESHOLD_PERCENT = builder
            .comment("Limiar de Vida (%) para ativar Sangue Desperto (padrão: 35.0%).")
            .defineInRange("uchihaSangueDespertoHpThresholdPercent", 35.0D, 0.0D, 100.0D);
        UCHIHA_SANGUE_DESPERTO_NIN_MULT_BONUS_PERCENT = builder
            .comment("Bônus sobre ninMult (%) durante Sangue Desperto (padrão: 12.0%).")
            .defineInRange("uchihaSangueDespertoNinMultBonusPercent", 12.0D, 0.0D, 200.0D);
        UCHIHA_SANGUE_DESPERTO_DURATION_SEC = builder
            .comment("Duração em segundos de Sangue Desperto (padrão: 6.0s).")
            .defineInRange("uchihaSangueDespertoDurationSec", 6.0D, 0.5D, 60.0D);
        UCHIHA_SANGUE_DESPERTO_COOLDOWN_SEC = builder
            .comment("Cooldown em segundos de Sangue Desperto (padrão: 90.0s).")
            .defineInRange("uchihaSangueDespertoCooldownSec", 90.0D, 1.0D, 600.0D);

        HYUGA_PRECISAO_CHAKRA_THRESHOLD_PERCENT = builder
            .comment("Limiar de Chakra (%) do alvo para ativar Precisão Cirúrgica (padrão: 40.0%).")
            .defineInRange("hyugaPrecisaoChakraThresholdPercent", 40.0D, 0.0D, 100.0D);
        HYUGA_PRECISAO_MELEE_BONUS_PERCENT = builder
            .comment("Bônus de dano melee (%) de Precisão Cirúrgica (padrão: 8.0%).")
            .defineInRange("hyugaPrecisaoMeleeBonusPercent", 8.0D, 0.0D, 200.0D);
        HYUGA_POSTURA_GENTIL_MELEE_DODGE_BONUS = builder
            .comment("Esquiva extra contra melee com Byakugan ativo por Postura Gentil (padrão: 0.08 = +8%).")
            .defineInRange("hyugaPosturaGentilMeleeDodgeBonus", 0.08D, 0.0D, 0.50D);
        HYUGA_CHAKRA_REFINADO_MAX_CK_PERCENT = builder
            .comment("Bônus de Chakra Máximo (%) de Chakra Refinado Hyuga (padrão: 10.0%).")
            .defineInRange("hyugaChakraRefinadoMaxCkPercent", 10.0D, 0.0D, 200.0D);
        HYUGA_CHAKRA_REFINADO_REGEN_BONUS = builder
            .comment("Regeneração passiva adicional de Chakra/s de Chakra Refinado Hyuga (padrão: 0.8).")
            .defineInRange("hyugaChakraRefinadoRegenBonus", 0.8D, 0.0D, 100.0D);
        HYUGA_AVANCO_GENTIL_SPEED_BONUS = builder
            .comment("Bônus de velocidade ao sofrer dano à distância com Avanço Gentil (padrão: 0.20 = +20%).")
            .defineInRange("hyugaAvancoGentilSpeedBonus", 0.20D, 0.0D, 2.0D);
        HYUGA_AVANCO_GENTIL_DURATION_SEC = builder
            .comment("Duração do buff de velocidade de Avanço Gentil em segundos (padrão: 2.0s).")
            .defineInRange("hyugaAvancoGentilDurationSec", 2.0D, 0.2D, 30.0D);
        HYUGA_AVANCO_GENTIL_COOLDOWN_SEC = builder
            .comment("Cooldown em segundos do gatilho de Avanço Gentil (padrão: 6.0s).")
            .defineInRange("hyugaAvancoGentilCooldownSec", 6.0D, 0.5D, 120.0D);
        HYUGA_MARCA_TENKETSU_PHYSICAL_BONUS_PERCENT = builder
            .comment("Dano físico extra (%) recebido pelo alvo marcado por Marca de Tenketsu (padrão: 6.0%).")
            .defineInRange("hyugaMarcaTenketsuPhysicalBonusPercent", 6.0D, 0.0D, 200.0D);
        HYUGA_MARCA_TENKETSU_DURATION_SEC = builder
            .comment("Duração da Marca de Tenketsu em segundos (padrão: 5.0s).")
            .defineInRange("hyugaMarcaTenketsuDurationSec", 5.0D, 0.5D, 60.0D);

        UZUMAKI_CHAKRA_DENSO_MAX_CK_PERCENT = builder
            .comment("Bônus de Chakra Máximo (%) de Chakra Denso Uzumaki (padrão: 10.0%).")
            .defineInRange("uzumakiChakraDensoMaxCkPercent", 10.0D, 0.0D, 200.0D);
        UZUMAKI_CHAKRA_DENSO_REGEN_BONUS_PERCENT = builder
            .comment("Bônus de regeneração passiva (%) de Chakra Denso Uzumaki (padrão: 20.0%).")
            .defineInRange("uzumakiChakraDensoRegenBonusPercent", 20.0D, 0.0D, 500.0D);
        UZUMAKI_SELOS_APRIMORADOS_DURATION_BONUS_PERCENT = builder
            .comment("Aumento percentual de duração nos efeitos de controle com Selos Aprimorados (padrão: 20.0%).")
            .defineInRange("uzumakiSelosAprimoradosDurationBonusPercent", 20.0D, 0.0D, 200.0D);
        UZUMAKI_VONTADE_KNOCKBACK_RES = builder
            .comment("Resistência a repulsão de Vontade Inabalável (0.50 = -50% repulsão).")
            .defineInRange("uzumakiVontadeKnockbackRes", 0.50D, 0.0D, 1.0D);
        UZUMAKI_VONTADE_PHYSICAL_RES_PERCENT = builder
            .comment("Resistência Física (%) de Vontade Inabalável (padrão: 4.0%).")
            .defineInRange("uzumakiVontadePhysicalResPercent", 4.0D, 0.0D, 100.0D);
        UZUMAKI_LONGA_JORNADA_DELAY_SEC = builder
            .comment("Tempo inicial em combate (s) antes de Longa Jornada começar a escalar (padrão: 10.0s).")
            .defineInRange("uzumakiLongaJornadaDelaySec", 10.0D, 0.0D, 120.0D);
        UZUMAKI_LONGA_JORNADA_STEP_SEC = builder
            .comment("Intervalo em segundos para cada +1% redução de Longa Jornada (padrão: 5.0s).")
            .defineInRange("uzumakiLongaJornadaStepSec", 5.0D, 1.0D, 60.0D);
        UZUMAKI_LONGA_JORNADA_STEP_PERCENT = builder
            .comment("Redução de dano (%) ganha por intervalo de Longa Jornada (padrão: 1.0%).")
            .defineInRange("uzumakiLongaJornadaStepPercent", 1.0D, 0.0D, 50.0D);
        UZUMAKI_LONGA_JORNADA_MAX_PERCENT = builder
            .comment("Teto máximo de redução de dano (%) de Longa Jornada (padrão: 6.0%).")
            .defineInRange("uzumakiLongaJornadaMaxPercent", 6.0D, 0.0D, 80.0D);
        UZUMAKI_LONGA_JORNADA_COMBAT_TIMEOUT_SEC = builder
            .comment("Tempo sem atividade de combate (s) para resetar Longa Jornada (padrão: 10.0s).")
            .defineInRange("uzumakiLongaJornadaCombatTimeoutSec", 10.0D, 2.0D, 120.0D);
        UZUMAKI_MESTRE_SELOS_CD_REDUCTION_PERCENT = builder
            .comment("Redução de cooldown (%) em skills de controle com Mestre dos Selos (padrão: 15.0%).")
            .defineInRange("uzumakiMestreSelosCdReductionPercent", 15.0D, 0.0D, 80.0D);

        SENJU_FIBRA_MADEIRA_PHYSICAL_RES_PERCENT = builder
            .comment("Resistência Física (%) concedida por Fibra de Madeira Senju (padrão: 6.0%).")
            .defineInRange("senjuFibraMadeiraPhysicalResPercent", 6.0D, 0.0D, 100.0D);
        SENJU_SEIVA_VITAL_HEAL_BONUS_PERCENT = builder
            .comment("Bônus de cura recebida (%) por Seiva Vital Senju (padrão: 12.0%).")
            .defineInRange("senjuSeivaVitalHealBonusPercent", 12.0D, 0.0D, 200.0D);
        SENJU_SEIVA_VITAL_MAX_BONUS_HP_PER_HEAL = builder
            .comment("Teto máximo de HP extra adicionado por Seiva Vital em uma única cura (padrão: 4.0 HP).")
            .defineInRange("senjuSeivaVitalMaxBonusHpPerHeal", 4.0D, 0.0D, 1000.0D);
        SENJU_RAIZES_PROFUNDAS_KNOCKBACK_RES = builder
            .comment("Resistência a repulsão de Raízes Profundas (0.40 = -40% repulsão).")
            .defineInRange("senjuRaizesProfundasKnockbackRes", 0.40D, 0.0D, 1.0D);
        SENJU_RAIZES_PROFUNDAS_AOE_BONUS_PERCENT = builder
            .comment("Aumento percentual de raio em skills de área com Raízes Profundas (padrão: 15.0%).")
            .defineInRange("senjuRaizesProfundasAoeBonusPercent", 15.0D, 0.0D, 200.0D);
        SENJU_RAIZES_PROFUNDAS_AOE_MAX_BONUS_BLOCKS = builder
            .comment("Teto máximo de expansão em blocos concedido por Raízes Profundas (padrão: 1.5 blocos).")
            .defineInRange("senjuRaizesProfundasAoeMaxBonusBlocks", 1.5D, 0.0D, 16.0D);
        SENJU_HARMONIA_OUT_OF_COMBAT_SEC = builder
            .comment("Tempo fora de combate (s) para ativar Harmonia Natural Senju (padrão: 5.0s).")
            .defineInRange("senjuHarmoniaOutOfCombatSec", 5.0D, 1.0D, 120.0D);
        SENJU_HARMONIA_HP_PERCENT_PER_SEC = builder
            .comment("Regeneração fora de combate (% HP máx/s) de Harmonia Natural (padrão: 0.4%).")
            .defineInRange("senjuHarmoniaHpPercentPerSec", 0.40D, 0.0D, 25.0D);
        SENJU_HARMONIA_MAX_HP_PER_SEC = builder
            .comment("Teto absoluto de HP/s regenerado por Harmonia Natural (padrão: 2.5 HP/s).")
            .defineInRange("senjuHarmoniaMaxHpPerSec", 2.5D, 0.0D, 500.0D);
        SENJU_HARMONIA_CHAKRA_PERCENT_PER_SEC = builder
            .comment("Regeneração fora de combate (% CK máx/s) de Harmonia Natural (padrão: 3.0%).")
            .defineInRange("senjuHarmoniaChakraPercentPerSec", 3.0D, 0.0D, 50.0D);
        SENJU_HARMONIA_MAX_CHAKRA_PER_SEC = builder
            .comment("Teto absoluto de CK/s regenerado por Harmonia Natural (padrão: 25.0 CK/s).")
            .defineInRange("senjuHarmoniaMaxChakraPerSec", 25.0D, 0.0D, 1000.0D);
        SENJU_MENTE_SERENA_POSITIVE_BONUS_PERCENT = builder
            .comment("Aumento percentual de duração de efeitos positivos por Mente Serena (padrão: 25.0%).")
            .defineInRange("senjuMenteSerenaPositiveBonusPercent", 25.0D, 0.0D, 200.0D);
        SENJU_MENTE_SERENA_DEBUFF_REDUCTION_PERCENT = builder
            .comment("Redução percentual na duração de efeitos negativos por Mente Serena (padrão: 20.0%).")
            .defineInRange("senjuMenteSerenaDebuffReductionPercent", 20.0D, 0.0D, 90.0D);
        MAX_DEBUFF_DURATION_REDUCTION_PERCENT = builder
            .comment("Teto máximo somado para reduções de duração de debuffs (Mente Calma + Mente Serena; padrão: 50.0%).")
            .defineInRange("maxDebuffDurationReductionPercent", 50.0D, 0.0D, 90.0D);
        builder.pop();

        builder.push("jutsus");
        FIREBALL_DAMAGE_BASE = builder.defineInRange("fireballDamageBase", 6.0D, 0.0D, 10_000.0D);
        FIREBALL_COOLDOWN_SEC = builder.defineInRange("fireballCooldownSec", 2.7D, 0.5D, 300.0D);
        FIREBALL_CHAKRA_COST = builder.defineInRange("fireballChakraCost", 18.0D, 0.0D, 10_000.0D);
        FIREBALL_FIRE_SECONDS = builder.defineInRange("fireballFireSeconds", 3, 0, 60);

        PHOENIX_DAMAGE_PER_HIT = builder.defineInRange("phoenixDamagePerHit", 7.2D, 0.0D, 10_000.0D);
        PHOENIX_COOLDOWN_SEC = builder.defineInRange("phoenixCooldownSec", 3.4D, 0.5D, 300.0D);
        PHOENIX_CHAKRA_COST = builder.defineInRange("phoenixChakraCost", 24.0D, 0.0D, 10_000.0D);
        PHOENIX_PROJECTILE_SPEED = builder
            .comment("Velocidade das bolas da Flor da Fênix (2.15 = projétil rápido anti-esquiva).")
            .defineInRange("phoenixProjectileSpeed", 2.15D, 0.3D, 10.0D);
        PHOENIX_FIRE_SECONDS = builder.defineInRange("phoenixFireSeconds", 3, 0, 60);

        WATER_BALL_DAMAGE_BASE = builder.defineInRange("waterBallDamageBase", 5.6D, 0.0D, 10_000.0D);
        WATER_BALL_COOLDOWN_SEC = builder.defineInRange("waterBallCooldownSec", 2.4D, 0.5D, 300.0D);
        WATER_BALL_CHAKRA_COST = builder.defineInRange("waterBallChakraCost", 16.0D, 0.0D, 10_000.0D);
        WATER_BALL_SLOW_TICKS = builder.defineInRange("waterBallSlowTicks", 30, 0, 600);

        LEAF_HURRICANE_DAMAGE_BASE = builder.defineInRange("leafHurricaneDamageBase", 6.5D, 0.0D, 10_000.0D);
        LEAF_HURRICANE_TAI_COEF = builder.defineInRange("leafHurricaneTaiCoef", 0.17D, 0.0D, 100.0D);
        LEAF_HURRICANE_COOLDOWN_SEC = builder.defineInRange("leafHurricaneCooldownSec", 5.5D, 0.5D, 300.0D);
        LEAF_HURRICANE_CHAKRA_COST = builder.defineInRange("leafHurricaneChakraCost", 22.0D, 0.0D, 10_000.0D);

        RASENGAN_DAMAGE_BASE = builder.defineInRange("rasenganDamageBase", 9.0D, 0.0D, 10_000.0D);
        RASENGAN_ESP_COEF = builder.defineInRange("rasenganEspCoef", 0.18D, 0.0D, 100.0D);
        RASENGAN_NIN_COEF = builder.defineInRange("rasenganNinCoef", 0.24D, 0.0D, 100.0D);
        RASENGAN_COOLDOWN_SEC = builder.defineInRange("rasenganCooldownSec", 8.0D, 0.5D, 300.0D);
        RASENGAN_CHAKRA_COST = builder.defineInRange("rasenganChakraCost", 36.0D, 0.0D, 10_000.0D);

        KAWARIMI_COOLDOWN_SEC = builder.defineInRange("kawarimiCooldownSec", 14.0D, 0.5D, 300.0D);
        KAWARIMI_CHAKRA_COST = builder.defineInRange("kawarimiChakraCost", 25.0D, 0.0D, 10_000.0D);

        WIND_BLADE_DAMAGE_BASE = builder.defineInRange("windBladeDamageBase", 5.2D, 0.0D, 10_000.0D);
        WIND_BLADE_COOLDOWN_SEC = builder.defineInRange("windBladeCooldownSec", 2.4D, 0.5D, 300.0D);
        WIND_BLADE_CHAKRA_COST = builder.defineInRange("windBladeChakraCost", 16.0D, 0.0D, 10_000.0D);
        WIND_BLADE_PROJECTILE_SPEED = builder
            .comment("Velocidade da Lâmina de Vento (2.90 = 2x mais rápido que a Bola de Fogo).")
            .defineInRange("windBladeProjectileSpeed", 2.90D, 0.3D, 10.0D);
        WIND_BLADE_AREA_RADIUS = builder.defineInRange("windBladeAreaRadius", 0.9D, 0.2D, 10.0D);

        GREAT_BREAKTHROUGH_DAMAGE_BASE = builder.defineInRange("greatBreakthroughDamageBase", 3.0D, 0.0D, 10_000.0D);
        GREAT_BREAKTHROUGH_COOLDOWN_SEC = builder.defineInRange("greatBreakthroughCooldownSec", 9.0D, 0.5D, 300.0D);
        GREAT_BREAKTHROUGH_CHAKRA_COST = builder.defineInRange("greatBreakthroughChakraCost", 22.0D, 0.0D, 10_000.0D);
        GREAT_BREAKTHROUGH_RANGE = builder.defineInRange("greatBreakthroughRange", 5.0D, 1.0D, 32.0D);
        GREAT_BREAKTHROUGH_PUSH = builder.defineInRange("greatBreakthroughPush", 1.6D, 0.0D, 10.0D);

        STONE_ARMOR_DURATION_SEC = builder.defineInRange("stoneArmorDurationSec", 5.0D, 0.5D, 120.0D);
        STONE_ARMOR_DMG_REDUCTION_PERCENT = builder.defineInRange("stoneArmorDmgReductionPercent", 20.0D, 0.0D, 90.0D);
        STONE_ARMOR_SPEED_PENALTY_PERCENT = builder.defineInRange("stoneArmorSpeedPenaltyPercent", 15.0D, 0.0D, 90.0D);
        STONE_ARMOR_PHYSICAL_RES_PERCENT = builder.defineInRange("stoneArmorPhysicalResPercent", 10.0D, 0.0D, 100.0D);
        STONE_ARMOR_COOLDOWN_SEC = builder.defineInRange("stoneArmorCooldownSec", 16.0D, 0.5D, 300.0D);
        STONE_ARMOR_CHAKRA_COST = builder.defineInRange("stoneArmorChakraCost", 30.0D, 0.0D, 10_000.0D);

        EARTH_TREMOR_DAMAGE_BASE = builder.defineInRange("earthTremorDamageBase", 4.0D, 0.0D, 10_000.0D);
        EARTH_TREMOR_COOLDOWN_SEC = builder.defineInRange("earthTremorCooldownSec", 7.0D, 0.5D, 300.0D);
        EARTH_TREMOR_CHAKRA_COST = builder.defineInRange("earthTremorChakraCost", 26.0D, 0.0D, 10_000.0D);
        EARTH_TREMOR_RADIUS = builder.defineInRange("earthTremorRadius", 4.0D, 1.0D, 32.0D);
        EARTH_TREMOR_SLOW_PERCENT = builder.defineInRange("earthTremorSlowPercent", 25.0D, 0.0D, 90.0D);
        EARTH_TREMOR_SLOW_SEC = builder.defineInRange("earthTremorSlowSec", 2.0D, 0.0D, 60.0D);

        LIGHTNING_DISCHARGE_DAMAGE_BASE = builder.defineInRange("lightningDischargeDamageBase", 6.8D, 0.0D, 10_000.0D);
        LIGHTNING_DISCHARGE_COOLDOWN_SEC = builder.defineInRange("lightningDischargeCooldownSec", 3.2D, 0.5D, 300.0D);
        LIGHTNING_DISCHARGE_CHAKRA_COST = builder.defineInRange("lightningDischargeChakraCost", 21.0D, 0.0D, 10_000.0D);
        LIGHTNING_DISCHARGE_RANGE = builder.defineInRange("lightningDischargeRange", 7.0D, 1.0D, 32.0D);
        LIGHTNING_DISCHARGE_SLOW_PERCENT = builder.defineInRange("lightningDischargeSlowPercent", 15.0D, 0.0D, 90.0D);
        LIGHTNING_DISCHARGE_SLOW_SEC = builder.defineInRange("lightningDischargeSlowSec", 1.0D, 0.0D, 60.0D);

        LIGHTNING_LANCE_DAMAGE_BASE = builder.defineInRange("lightningLanceDamageBase", 13.0D, 0.0D, 10_000.0D);
        LIGHTNING_LANCE_COOLDOWN_SEC = builder.defineInRange("lightningLanceCooldownSec", 8.0D, 0.5D, 300.0D);
        LIGHTNING_LANCE_CHAKRA_COST = builder.defineInRange("lightningLanceChakraCost", 48.0D, 0.0D, 10_000.0D);
        LIGHTNING_LANCE_PROJECTILE_SPEED = builder.defineInRange("lightningLanceProjectileSpeed", 2.40D, 0.3D, 10.0D);

        SHUNSHIN_RANGE = builder.defineInRange("shunshinRange", 8.0D, 1.0D, 32.0D);
        SHUNSHIN_MELEE_BONUS_PERCENT = builder.defineInRange("shunshinMeleeBonusPercent", 15.0D, 0.0D, 200.0D);
        SHUNSHIN_BUFF_DURATION_SEC = builder.defineInRange("shunshinBuffDurationSec", 2.0D, 0.2D, 30.0D);
        SHUNSHIN_COOLDOWN_SEC = builder.defineInRange("shunshinCooldownSec", 10.0D, 0.5D, 300.0D);
        SHUNSHIN_CHAKRA_COST = builder.defineInRange("shunshinChakraCost", 22.0D, 0.0D, 10_000.0D);

        WATER_DRAGON_DAMAGE_BASE = builder.defineInRange("waterDragonDamageBase", 10.5D, 0.0D, 10_000.0D);
        WATER_DRAGON_COOLDOWN_SEC = builder.defineInRange("waterDragonCooldownSec", 7.0D, 0.5D, 300.0D);
        WATER_DRAGON_CHAKRA_COST = builder.defineInRange("waterDragonChakraCost", 44.0D, 0.0D, 10_000.0D);
        WATER_DRAGON_SLOW_PERCENT = builder.defineInRange("waterDragonSlowPercent", 25.0D, 0.0D, 90.0D);
        WATER_DRAGON_SLOW_SEC = builder.defineInRange("waterDragonSlowSec", 2.0D, 0.0D, 60.0D);
        WATER_DRAGON_PROJECTILE_SPEED = builder.defineInRange("waterDragonProjectileSpeed", 1.65D, 0.3D, 10.0D);
        WATER_DRAGON_AREA_RADIUS = builder.defineInRange("waterDragonAreaRadius", 3.2D, 0.5D, 12.0D);

        KAI_COOLDOWN_SEC = builder.defineInRange("kaiCooldownSec", 28.0D, 0.5D, 300.0D);
        KAI_CHAKRA_COST = builder.defineInRange("kaiChakraCost", 28.0D, 0.0D, 10_000.0D);
        KAI_IMMUNITY_SEC = builder.defineInRange("kaiImmunitySec", 2.0D, 0.0D, 30.0D);

        SHURIKEN_DAMAGE_BASE = builder.defineInRange("shurikenDamageBase", 4.5D, 0.0D, 10_000.0D);
        SHURIKEN_TAI_COEF = builder.defineInRange("shurikenTaiCoef", 0.12D, 0.0D, 100.0D);
        SHURIKEN_COOLDOWN_SEC = builder.defineInRange("shurikenCooldownSec", 2.2D, 0.5D, 300.0D);
        SHURIKEN_CHAKRA_COST = builder.defineInRange("shurikenChakraCost", 10.0D, 0.0D, 10_000.0D);
        SHURIKEN_RANGE = builder.defineInRange("shurikenRange", 20.0D, 2.0D, 64.0D);
        SHURIKEN_PROJECTILE_SPEED = builder.defineInRange("shurikenProjectileSpeed", 2.20D, 0.3D, 10.0D);

        // Skills de clã — Balanceamento Unificado
        SHARINGAN_COOLDOWN_SEC = builder.defineInRange("sharinganCooldownSec", 3.0D, 0.5D, 300.0D);
        SHARINGAN_DURATION_SEC = builder
            .comment("Legado (mantido por compatibilidade; Sharingan é toggle contínuo em [G] e não expira automaticamente).")
            .defineInRange("sharinganDurationSec", 0.0D, 0.0D, 300.0D);
        SHARINGAN_CHAKRA_COST = builder.defineInRange("sharinganChakraCost", 24.0D, 0.0D, 10_000.0D);
        SHARINGAN_UPKEEP_PER_SEC = builder.defineInRange("sharinganUpkeepPerSec", 1.2D, 0.0D, 1000.0D);
        SHARINGAN_NINJUTSU_BONUS = builder
            .comment("Bônus multiplicativo de Ninjutsu enquanto Sharingan estiver ativo (0.12 = 1.12x).")
            .defineInRange("sharinganNinjutsuBonus", 0.12D, 0.0D, 5.0D);
        SHARINGAN_DODGE_BONUS = builder.defineInRange("sharinganDodgeBonus", 0.06D, 0.0D, 0.90D);
        SHARINGAN_MOVE_SPEED_BONUS = builder.defineInRange("sharinganMoveSpeedBonus", 0.12D, 0.0D, 2.0D);
        SHARINGAN_2_PROJECTILE_DODGE_BONUS = builder
            .comment("Esquiva extra contra projéteis e jutsus com Sharingan (2 Tomoe) ativo (padrão: 0.08 = +8%).")
            .defineInRange("sharingan2ProjectileDodgeBonus", 0.08D, 0.0D, 0.50D);
        SHARINGAN_2_NINJUTSU_MULT_ADD = builder
            .comment("Adicional direto ao ninMult enquanto Sharingan (2 Tomoe) estiver ativo (padrão: 0.10).")
            .defineInRange("sharingan2NinjutsuMultAdd", 0.10D, 0.0D, 5.0D);
        SHARINGAN_2_UPKEEP_PER_SEC = builder
            .comment("Custo adicional de manutenção/s do Sharingan (2 Tomoe) (padrão: 0.5 CK/s).")
            .defineInRange("sharingan2UpkeepPerSec", 0.5D, 0.0D, 100.0D);

        GENJUTSU_ILUSAO_COOLDOWN_SEC = builder.defineInRange("genjutsuIlusaoCooldownSec", 20.0D, 0.5D, 300.0D);
        GENJUTSU_ILUSAO_CHAKRA_COST = builder.defineInRange("genjutsuIlusaoChakraCost", 30.0D, 0.0D, 10_000.0D);
        GENJUTSU_ILUSAO_RANGE = builder.defineInRange("genjutsuIlusaoRange", 12.0D, 1.0D, 64.0D);
        GENJUTSU_ILUSAO_BLIND_SEC = builder.defineInRange("genjutsuIlusaoBlindSec", 1.5D, 0.0D, 30.0D);
        GENJUTSU_ILUSAO_SLOW_PERCENT = builder.defineInRange("genjutsuIlusaoSlowPercent", 20.0D, 0.0D, 90.0D);
        GENJUTSU_ILUSAO_SLOW_SEC = builder.defineInRange("genjutsuIlusaoSlowSec", 3.0D, 0.0D, 60.0D);
        GENJUTSU_ILUSAO_IMMUNITY_SEC = builder.defineInRange("genjutsuIlusaoImmunitySec", 10.0D, 0.0D, 300.0D);

        FIRE_DRAGON_DAMAGE_BASE = builder.defineInRange("fireDragonDamageBase", 11.5D, 0.0D, 10_000.0D);
        FIRE_DRAGON_COOLDOWN_SEC = builder.defineInRange("fireDragonCooldownSec", 5.5D, 0.5D, 300.0D);
        FIRE_DRAGON_CHAKRA_COST = builder.defineInRange("fireDragonChakraCost", 37.0D, 0.0D, 10_000.0D);
        FIRE_DRAGON_FIRE_SECONDS = builder.defineInRange("fireDragonFireSeconds", 2, 0, 60);
        FIRE_DRAGON_PROJECTILE_SPEED = builder.defineInRange("fireDragonProjectileSpeed", 2.00D, 0.3D, 10.0D);
        FIRE_DRAGON_AREA_RADIUS = builder.defineInRange("fireDragonAreaRadius", 2.8D, 0.5D, 12.0D);

        CHAKRA_MIRROR_DURATION_SEC = builder.defineInRange("chakraMirrorDurationSec", 2.5D, 0.2D, 30.0D);
        CHAKRA_MIRROR_MAX_REFLECT_TARGET_HP_PERCENT = builder.defineInRange("chakraMirrorMaxReflectTargetHpPercent", 20.0D, 0.0D, 100.0D);
        CHAKRA_MIRROR_COOLDOWN_SEC = builder.defineInRange("chakraMirrorCooldownSec", 16.0D, 0.5D, 300.0D);
        CHAKRA_MIRROR_CHAKRA_COST = builder.defineInRange("chakraMirrorChakraCost", 28.0D, 0.0D, 10_000.0D);

        CHIDORI_DAMAGE_BASE = builder.defineInRange("chidoriDamageBase", 12.0D, 0.0D, 10_000.0D);
        CHIDORI_COOLDOWN_SEC = builder.defineInRange("chidoriCooldownSec", 9.0D, 0.5D, 300.0D);
        CHIDORI_CHAKRA_COST = builder.defineInRange("chidoriChakraCost", 40.0D, 0.0D, 10_000.0D);
        CHIDORI_RANGE = builder.defineInRange("chidoriRange", 6.0D, 1.0D, 32.0D);

        BYAKUGAN_COOLDOWN_SEC = builder.defineInRange("byakuganCooldownSec", 3.0D, 0.5D, 300.0D);
        BYAKUGAN_CHAKRA_COST = builder.defineInRange("byakuganChakraCost", 16.0D, 0.0D, 10_000.0D);
        BYAKUGAN_UPKEEP_PER_SEC = builder.defineInRange("byakuganUpkeepPerSec", 1.0D, 0.0D, 1000.0D);
        BYAKUGAN_MELEE_BONUS = builder.defineInRange("byakuganMeleeBonus", 0.05D, 0.0D, 5.0D);
        BYAKUGAN_MOVE_SPEED_BONUS = builder.defineInRange("byakuganMoveSpeedBonus", 0.05D, 0.0D, 2.0D);
        BYAKUGAN_CHAKRA_DRAIN = builder.defineInRange("byakuganChakraDrain", 0.0D, 0.0D, 1000.0D);
        BYAKUGAN_CHAKRA_DRAIN_PERCENT = builder
            .comment("Percentual do Chakra Máximo drenado por golpe melee com Byakugan ativo (1.5 = 1.5%).")
            .defineInRange("byakuganChakraDrainPercent", 1.5D, 0.0D, 50.0D);
        BYAKUGAN_GENTLE_FIST_TARGET_HP_PERCENT = builder
            .comment("Fração da Vida Máxima do alvo aplicada como dano interno Punho Gentil (0.0046 = 0.46%), atravessando Defesa X/Res.")
            .defineInRange("byakuganGentleFistTargetHpPercent", 0.0046D, 0.0D, 0.25D);
        BYAKUGAN_GENTLE_FIST_TARGET_HP_CAP = builder
            .comment("Teto absoluto de dano interno do Punho Gentil por golpe (evita abuso contra Bosses Custom NPC).")
            .defineInRange("byakuganGentleFistTargetHpCap", 25.0D, 0.0D, 10_000.0D);
        TENKETSU_SEAL_HITS_REQUIRED = builder
            .comment("Golpes melee com Byakugan espaçados para ativar Selamento de Tenketsu (0 = desativado).")
            .defineInRange("tenketsuSealHitsRequired", 4, 0, 50);
        TENKETSU_SEAL_HIT_INTERVAL_TICKS = builder
            .comment("Intervalo mínimo em ticks entre golpes válidos para stack de Tenketsu (9 ticks = 0.45s).")
            .defineInRange("tenketsuSealHitIntervalTicks", 9, 1, 200);
        TENKETSU_SEAL_DURATION_SEC = builder
            .comment("Duração do bloqueio de skills/dōjutsus ao selar Tenketsu.")
            .defineInRange("tenketsuSealDurationSec", 1.4D, 0.1D, 60.0D);
        TENKETSU_SEAL_IMMUNITY_SEC = builder
            .comment("Janela de imunidade do alvo a novo Selamento de Tenketsu após o fim do selo.")
            .defineInRange("tenketsuSealImmunitySec", 13.0D, 0.0D, 300.0D);
        TENKETSU_SEAL_CHAKRA_DRAIN_PERCENT = builder
            .comment("Percentual do Chakra Máximo drenado no instante do Selamento de Tenketsu (5.0 = 5%).")
            .defineInRange("tenketsuSealChakraDrainPercent", 5.0D, 0.0D, 100.0D);

        SEALING_PALM_CHAKRA_DRAIN_PERCENT = builder.defineInRange("sealingPalmChakraDrainPercent", 20.0D, 0.0D, 100.0D);
        SEALING_PALM_REGEN_BLOCK_SEC = builder.defineInRange("sealingPalmRegenBlockSec", 2.5D, 0.2D, 30.0D);
        SEALING_PALM_IMMUNITY_SEC = builder.defineInRange("sealingPalmImmunitySec", 10.0D, 0.0D, 120.0D);
        SEALING_PALM_COOLDOWN_SEC = builder.defineInRange("sealingPalmCooldownSec", 12.0D, 0.5D, 300.0D);
        SEALING_PALM_CHAKRA_COST = builder.defineInRange("sealingPalmChakraCost", 20.0D, 0.0D, 10_000.0D);
        SEALING_PALM_RANGE = builder.defineInRange("sealingPalmRange", 4.0D, 1.5D, 16.0D);

        PALMAS_64_HITS = builder.defineInRange("palmas64Hits", 4, 1, 16);
        PALMAS_64_MELEE_HIT_PERCENT = builder.defineInRange("palmas64MeleeHitPercent", 40.0D, 1.0D, 500.0D);
        PALMAS_64_CHAKRA_DRAIN_PERCENT = builder.defineInRange("palmas64ChakraDrainPercent", 2.0D, 0.0D, 50.0D);
        PALMAS_64_DURATION_SEC = builder.defineInRange("palmas64DurationSec", 2.0D, 0.5D, 15.0D);
        PALMAS_64_COOLDOWN_SEC = builder.defineInRange("palmas64CooldownSec", 18.0D, 0.5D, 300.0D);
        PALMAS_64_CHAKRA_COST = builder.defineInRange("palmas64ChakraCost", 45.0D, 0.0D, 10_000.0D);
        PALMAS_64_RANGE = builder.defineInRange("palmas64Range", 4.5D, 1.5D, 16.0D);

        KAITEN_IMMUNITY_SEC = builder.defineInRange("kaitenImmunitySec", 0.8D, 0.1D, 10.0D);
        KAITEN_RADIUS = builder.defineInRange("kaitenRadius", 3.0D, 1.0D, 16.0D);
        KAITEN_PUSH_BLOCKS = builder.defineInRange("kaitenPushBlocks", 3.0D, 0.0D, 16.0D);
        KAITEN_VULN_DURATION_SEC = builder.defineInRange("kaitenVulnDurationSec", 1.5D, 0.0D, 30.0D);
        KAITEN_VULN_SLOW_PERCENT = builder.defineInRange("kaitenVulnSlowPercent", 30.0D, 0.0D, 90.0D);
        KAITEN_COOLDOWN_SEC = builder.defineInRange("kaitenCooldownSec", 22.0D, 0.5D, 300.0D);
        KAITEN_CHAKRA_COST = builder.defineInRange("kaitenChakraCost", 35.0D, 0.0D, 10_000.0D);

        VACUUM_PALM_DAMAGE_BASE = builder.defineInRange("vacuumPalmDamageBase", 5.0D, 0.0D, 10_000.0D);
        VACUUM_PALM_TAI_COEF = builder.defineInRange("vacuumPalmTaiCoef", 0.15D, 0.0D, 100.0D);
        VACUUM_PALM_RANGE = builder.defineInRange("vacuumPalmRange", 6.0D, 2.0D, 32.0D);
        VACUUM_PALM_PROJECTILE_SPEED = builder.defineInRange("vacuumPalmProjectileSpeed", 2.40D, 0.3D, 10.0D);
        VACUUM_PALM_COOLDOWN_SEC = builder.defineInRange("vacuumPalmCooldownSec", 5.0D, 0.5D, 300.0D);
        VACUUM_PALM_CHAKRA_COST = builder.defineInRange("vacuumPalmChakraCost", 16.0D, 0.0D, 10_000.0D);

        TOTAL_VISION_RADIUS = builder.defineInRange("totalVisionRadius", 30.0D, 5.0D, 128.0D);
        TOTAL_VISION_DURATION_SEC = builder.defineInRange("totalVisionDurationSec", 8.0D, 0.5D, 120.0D);
        TOTAL_VISION_COOLDOWN_SEC = builder.defineInRange("totalVisionCooldownSec", 30.0D, 0.5D, 300.0D);
        TOTAL_VISION_CHAKRA_COST = builder.defineInRange("totalVisionChakraCost", 25.0D, 0.0D, 10_000.0D);

        UZUMAKI_CHAINS_DAMAGE_BASE = builder.defineInRange("uzumakiChainsDamageBase", 4.5D, 0.0D, 10_000.0D);
        UZUMAKI_CHAINS_ESP_COEF = builder.defineInRange("uzumakiChainsEspCoef", 0.18D, 0.0D, 100.0D);
        UZUMAKI_CHAINS_NIN_COEF = builder.defineInRange("uzumakiChainsNinCoef", 0.18D, 0.0D, 100.0D);
        UZUMAKI_CHAINS_COOLDOWN_SEC = builder.defineInRange("uzumakiChainsCooldownSec", 8.0D, 0.5D, 300.0D);
        UZUMAKI_CHAINS_CHAKRA_COST = builder.defineInRange("uzumakiChainsChakraCost", 28.0D, 0.0D, 10_000.0D);
        UZUMAKI_CHAINS_RANGE = builder.defineInRange("uzumakiChainsRange", 8.5D, 1.0D, 64.0D);
        UZUMAKI_CHAINS_PULL_STRENGTH = builder.defineInRange("uzumakiChainsPullStrength", 0.85D, 0.0D, 10.0D);
        UZUMAKI_CHAINS_DEBUFF_DURATION_SEC = builder.defineInRange("uzumakiChainsDebuffDurationSec", 4.5D, 0.0D, 60.0D);
        UZUMAKI_CHAINS_NIN_SUPPRESSION_PERCENT = builder
            .comment("Redução percentual no poder de Ninjutsu dos alvos atingidos pelas Correntes (24.0 = -24%).")
            .defineInRange("uzumakiChainsNinSuppressionPercent", 24.0D, 0.0D, 90.0D);

        UZUMAKI_SELO_CONTENCAO_RANGE = builder.defineInRange("uzumakiSeloContencaoRange", 8.0D, 2.0D, 32.0D);
        UZUMAKI_SELO_CONTENCAO_DURATION_SEC = builder.defineInRange("uzumakiSeloContencaoDurationSec", 4.0D, 0.5D, 30.0D);
        UZUMAKI_SELO_CONTENCAO_SLOW_PERCENT = builder.defineInRange("uzumakiSeloContencaoSlowPercent", 15.0D, 0.0D, 90.0D);
        UZUMAKI_SELO_CONTENCAO_IMMUNITY_SEC = builder.defineInRange("uzumakiSeloContencaoImmunitySec", 10.0D, 0.0D, 120.0D);
        UZUMAKI_SELO_CONTENCAO_COOLDOWN_SEC = builder.defineInRange("uzumakiSeloContencaoCooldownSec", 16.0D, 0.5D, 300.0D);
        UZUMAKI_SELO_CONTENCAO_CHAKRA_COST = builder.defineInRange("uzumakiSeloContencaoChakraCost", 30.0D, 0.0D, 10_000.0D);

        UZUMAKI_ANCORAGEM_CAST_RANGE = builder.defineInRange("uzumakiAncoragemCastRange", 10.0D, 2.0D, 32.0D);
        UZUMAKI_ANCORAGEM_DURATION_SEC = builder.defineInRange("uzumakiAncoragemDurationSec", 4.0D, 0.5D, 30.0D);
        UZUMAKI_ANCORAGEM_LEASH_DISTANCE = builder.defineInRange("uzumakiAncoragemLeashDistance", 7.0D, 2.0D, 32.0D);
        UZUMAKI_ANCORAGEM_PULL_BLOCKS = builder.defineInRange("uzumakiAncoragemPullBlocks", 3.0D, 0.5D, 16.0D);
        UZUMAKI_ANCORAGEM_COOLDOWN_SEC = builder.defineInRange("uzumakiAncoragemCooldownSec", 14.0D, 0.5D, 300.0D);
        UZUMAKI_ANCORAGEM_CHAKRA_COST = builder.defineInRange("uzumakiAncoragemChakraCost", 28.0D, 0.0D, 10_000.0D);

        UZUMAKI_SELO_ABSORCAO_RANGE = builder.defineInRange("uzumakiSeloAbsorcaoRange", 3.0D, 1.5D, 12.0D);
        UZUMAKI_SELO_ABSORCAO_STEAL_PERCENT = builder.defineInRange("uzumakiSeloAbsorcaoStealPercent", 6.0D, 0.0D, 100.0D);
        UZUMAKI_SELO_ABSORCAO_RETURN_RATIO = builder.defineInRange("uzumakiSeloAbsorcaoReturnRatio", 0.50D, 0.0D, 2.0D);
        UZUMAKI_SELO_ABSORCAO_COOLDOWN_SEC = builder.defineInRange("uzumakiSeloAbsorcaoCooldownSec", 20.0D, 0.5D, 300.0D);
        UZUMAKI_SELO_ABSORCAO_CHAKRA_COST = builder.defineInRange("uzumakiSeloAbsorcaoChakraCost", 20.0D, 0.0D, 10_000.0D);

        UZUMAKI_RASENGAN_GIGANTE_MULT = builder.defineInRange("uzumakiRasenganGiganteMult", 1.5D, 1.0D, 5.0D);
        UZUMAKI_RASENGAN_GIGANTE_PUSH_BLOCKS = builder.defineInRange("uzumakiRasenganGigantePushBlocks", 6.0D, 0.0D, 24.0D);
        UZUMAKI_RASENGAN_GIGANTE_COOLDOWN_SEC = builder.defineInRange("uzumakiRasenganGiganteCooldownSec", 15.0D, 0.5D, 300.0D);
        UZUMAKI_RASENGAN_GIGANTE_CHAKRA_COST = builder.defineInRange("uzumakiRasenganGiganteChakraCost", 60.0D, 0.0D, 10_000.0D);

        UZUMAKI_FOLEGO_CHAKRA_RESTORE_PERCENT = builder.defineInRange("uzumakiFolegoChakraRestorePercent", 12.0D, 0.0D, 100.0D);
        UZUMAKI_FOLEGO_HP_RESTORE_PERCENT = builder.defineInRange("uzumakiFolegoHpRestorePercent", 5.0D, 0.0D, 100.0D);
        UZUMAKI_FOLEGO_DURATION_SEC = builder.defineInRange("uzumakiFolegoDurationSec", 4.0D, 0.5D, 30.0D);
        UZUMAKI_FOLEGO_COOLDOWN_SEC = builder.defineInRange("uzumakiFolegoCooldownSec", 45.0D, 0.5D, 300.0D);
        UZUMAKI_FOLEGO_CHAKRA_COST = builder.defineInRange("uzumakiFolegoChakraCost", 0.0D, 0.0D, 10_000.0D);

        SENJU_VITALITY_HEAL_BASE_PERCENT = builder
            .comment("Fração da Vida Máxima curada instantaneamente por Vitalidade Senju (0.072 = 7.2%).")
            .defineInRange("senjuVitalityHealBasePercent", 0.072D, 0.0D, 1.0D);
        SENJU_VITALITY_HEAL_NIN_MAX_PERCENT = builder
            .comment("Cura adicional máxima (% HP Máx) escalada por NIN (0.020 = até +2.0%).")
            .defineInRange("senjuVitalityHealNinMaxPercent", 0.020D, 0.0D, 1.0D);
        SENJU_VITALITY_COOLDOWN_SEC = builder.defineInRange("senjuVitalityCooldownSec", 15.0D, 0.5D, 300.0D);
        SENJU_VITALITY_CHAKRA_COST = builder.defineInRange("senjuVitalityChakraCost", 18.0D, 0.0D, 10_000.0D);
        SENJU_VITALITY_COST_PCT_MAX_CHAKRA = builder
            .comment("Parcela do Chakra Máximo somada ao custo da Vitalidade Senju (0.02 = +2% CK Máx).")
            .defineInRange("senjuVitalityCostPctMaxChakra", 0.020D, 0.0D, 1.0D);
        SENJU_VITALITY_BUFF_DURATION_SEC = builder.defineInRange("senjuVitalityBuffDurationSec", 5.0D, 0.0D, 60.0D);
        SENJU_VITALITY_REGEN_PERCENT_PER_SEC = builder
            .comment("Regeneração proporcional por segundo da Vitalidade Senju (0.006 = 0.6% HP Máx/s).")
            .defineInRange("senjuVitalityRegenPercentPerSec", 0.006D, 0.0D, 0.5D);
        SENJU_VITALITY_DAMAGE_REDUCTION_PERCENT = builder
            .comment("Redução percentual de dano recebido durante Vitalidade Senju (9.0 = -9%).")
            .defineInRange("senjuVitalityDamageReductionPercent", 9.0D, 0.0D, 80.0D);

        SENJU_MOKUTON_RAIZES_RANGE = builder.defineInRange("senjuMokutonRaizesRange", 8.0D, 2.0D, 32.0D);
        SENJU_MOKUTON_RAIZES_ROOT_SEC = builder.defineInRange("senjuMokutonRaizesRootSec", 1.2D, 0.2D, 10.0D);
        SENJU_MOKUTON_RAIZES_SLOW_PERCENT = builder.defineInRange("senjuMokutonRaizesSlowPercent", 20.0D, 0.0D, 90.0D);
        SENJU_MOKUTON_RAIZES_SLOW_SEC = builder.defineInRange("senjuMokutonRaizesSlowSec", 2.0D, 0.2D, 20.0D);
        SENJU_MOKUTON_RAIZES_IMMUNITY_SEC = builder.defineInRange("senjuMokutonRaizesImmunitySec", 8.0D, 0.0D, 120.0D);
        SENJU_MOKUTON_RAIZES_COOLDOWN_SEC = builder.defineInRange("senjuMokutonRaizesCooldownSec", 16.0D, 0.5D, 300.0D);
        SENJU_MOKUTON_RAIZES_CHAKRA_COST = builder.defineInRange("senjuMokutonRaizesChakraCost", 32.0D, 0.0D, 10_000.0D);

        SENJU_MOKUTON_ESCUDO_HP_PERCENT = builder.defineInRange("senjuMokutonEscudoHpPercent", 15.0D, 1.0D, 100.0D);
        SENJU_MOKUTON_ESCUDO_MAX_ABSORB = builder
            .comment("Teto absoluto de absorção do Escudo de Madeira Senju (padrão: 45.0 HP).")
            .defineInRange("senjuMokutonEscudoMaxAbsorb", 45.0D, 1.0D, 10_000.0D);
        SENJU_MOKUTON_ESCUDO_DURATION_SEC = builder.defineInRange("senjuMokutonEscudoDurationSec", 5.0D, 0.5D, 60.0D);
        SENJU_MOKUTON_ESCUDO_COOLDOWN_SEC = builder.defineInRange("senjuMokutonEscudoCooldownSec", 18.0D, 0.5D, 300.0D);
        SENJU_MOKUTON_ESCUDO_CHAKRA_COST = builder.defineInRange("senjuMokutonEscudoChakraCost", 30.0D, 0.0D, 10_000.0D);

        SENJU_MOKUTON_LANCA_DAMAGE_BASE = builder.defineInRange("senjuMokutonLancaDamageBase", 7.5D, 0.0D, 10_000.0D);
        SENJU_MOKUTON_LANCA_PROJECTILE_SPEED = builder.defineInRange("senjuMokutonLancaProjectileSpeed", 2.10D, 0.3D, 10.0D);
        SENJU_MOKUTON_LANCA_COOLDOWN_SEC = builder.defineInRange("senjuMokutonLancaCooldownSec", 3.5D, 0.5D, 300.0D);
        SENJU_MOKUTON_LANCA_CHAKRA_COST = builder.defineInRange("senjuMokutonLancaChakraCost", 22.0D, 0.0D, 10_000.0D);

        SENJU_MOKUTON_FLORESTA_RADIUS = builder.defineInRange("senjuMokutonFlorestaRadius", 5.0D, 1.0D, 24.0D);
        SENJU_MOKUTON_FLORESTA_DURATION_SEC = builder.defineInRange("senjuMokutonFlorestaDurationSec", 6.0D, 0.5D, 60.0D);
        SENJU_MOKUTON_FLORESTA_SLOW_PERCENT = builder.defineInRange("senjuMokutonFlorestaSlowPercent", 25.0D, 0.0D, 90.0D);
        SENJU_MOKUTON_FLORESTA_HEAL_PERCENT_PER_SEC = builder.defineInRange("senjuMokutonFlorestaHealPercentPerSec", 1.0D, 0.0D, 25.0D);
        SENJU_MOKUTON_FLORESTA_MAX_HEAL_PER_SEC = builder
            .comment("Teto absoluto de cura/s em Surgimento da Floresta (padrão: 6.0 HP/s).")
            .defineInRange("senjuMokutonFlorestaMaxHealPerSec", 6.0D, 0.0D, 500.0D);
        SENJU_MOKUTON_FLORESTA_COOLDOWN_SEC = builder.defineInRange("senjuMokutonFlorestaCooldownSec", 24.0D, 0.5D, 300.0D);
        SENJU_MOKUTON_FLORESTA_CHAKRA_COST = builder.defineInRange("senjuMokutonFlorestaChakraCost", 50.0D, 0.0D, 10_000.0D);

        SENJU_ASHURA_DAMAGE_REDUCTION_PERCENT = builder.defineInRange("senjuAshuraDamageReductionPercent", 10.0D, 0.0D, 80.0D);
        SENJU_ASHURA_HEAL_PERCENT_PER_SEC = builder.defineInRange("senjuAshuraHealPercentPerSec", 0.5D, 0.0D, 25.0D);
        SENJU_ASHURA_MAX_HEAL_PER_SEC = builder
            .comment("Teto absoluto de cura/s do Modo Ashura (padrão: 4.0 HP/s).")
            .defineInRange("senjuAshuraMaxHealPerSec", 4.0D, 0.0D, 500.0D);
        SENJU_ASHURA_SPEED_PENALTY_PERCENT = builder.defineInRange("senjuAshuraSpeedPenaltyPercent", 15.0D, 0.0D, 90.0D);
        SENJU_ASHURA_UPKEEP_PER_SEC = builder.defineInRange("senjuAshuraUpkeepPerSec", 3.0D, 0.0D, 1000.0D);
        SENJU_ASHURA_CHAKRA_COST = builder.defineInRange("senjuAshuraChakraCost", 20.0D, 0.0D, 10_000.0D);
        SENJU_ASHURA_COOLDOWN_SEC = builder.defineInRange("senjuAshuraCooldownSec", 3.0D, 0.5D, 300.0D);
        builder.pop();

        builder.push("combate");
        ALLOW_JUTSU_PVP = builder
            .comment("Se false, Jutsus de área e projéteis não causam dano em outros jogadores.")
            .define("allowJutsuPvp", true);
        PLAYER_MAX_ELEMENTAL_RESISTANCE = builder
            .comment("Teto máximo de resistência elemental/física (%) para jogadores (padrão: 75%).")
            .defineInRange("playerMaxElementalResistance", 75.0D, 0.0D, 100.0D);
        MAX_CONDITIONAL_DAMAGE_REDUCTION_PERCENT = builder
            .comment("Teto máximo de redução percentual combinada de buffs defensivos/posturas (Armadura de Pedra, Instinto, Longa Jornada, Vitalidade Senju, Modo Ashura; padrão: 40.0%).")
            .defineInRange("maxConditionalDamageReductionPercent", 40.0D, 0.0D, 90.0D);
        WEAKNESS_LEVEL1_REDUCTION_PERCENT = builder
            .comment("Redução percentual de dano melee aplicada por Fraqueza I (Byakugan; padrão 3A: 15%).")
            .defineInRange("weaknessLevel1ReductionPercent", 15.0D, 0.0D, 90.0D);
        WEAKNESS_LEVEL2_REDUCTION_PERCENT = builder
            .comment("Redução percentual de dano melee aplicada por Fraqueza II (Correntes; padrão 3A: 22%).")
            .defineInRange("weaknessLevel2ReductionPercent", 22.0D, 0.0D, 90.0D);
        MIN_MELEE_DAMAGE_FLOOR = builder
            .comment("Piso mínimo de dano bruto melee após Fraqueza proporcional, garantindo que o Rasengan nunca seja bloqueado.")
            .defineInRange("minMeleeDamageFloor", 1.0D, 0.1D, 100.0D);
        CONSECUTIVE_CAST_PENALTY_ENABLED = builder
            .comment("Se true (desligado por padrão), lançamentos seguidos dentro da janela aumentam o custo de chakra.")
            .define("consecutiveCastPenaltyEnabled", false);
        CONSECUTIVE_CAST_PENALTY_PERCENT = builder
            .comment("Aumento no custo de chakra por lançamento seguido dentro da janela (0.25 = +25% por lançamento consecutivo).")
            .defineInRange("consecutiveCastPenaltyPercent", 0.25D, 0.0D, 5.0D);
        CONSECUTIVE_CAST_WINDOW_SEC = builder
            .comment("Janela em segundos para contar lançamentos seguidos de jutsu (padrão: 10.0s).")
            .defineInRange("consecutiveCastWindowSec", 10.0D, 0.5D, 120.0D);
        MAX_PROJECTILE_JUTSU_DODGE_CHANCE = builder
            .comment("Teto máximo de esquiva total contra projéteis e jutsus somando bônus Uchiha (padrão: 0.50 = 50%).")
            .defineInRange("maxProjectileJutsuDodgeChance", 0.50D, 0.0D, 0.90D);
        ITEM_STAT_BONUS_CAP_PERCENT = builder
            .comment("Teto percentual para bônus de status de itens sobre os pontos brutos do jogador (0 = sem teto; padrão: 0).")
            .defineInRange("itemStatBonusCapPercent", 0, 0, 10_000);
        ITEM_STAT_BONUS_CAP_MIN = builder
            .comment("Piso mínimo do teto de bônus de item em pontos quando itemStatBonusCapPercent > 0 (padrão: 20).")
            .defineInRange("itemStatBonusCapMin", 20, 0, 10_000);
        builder.pop();

        builder.push("stamina");
        STAMINA_ENABLED = builder
            .comment("Ativa ou desativa o sistema de stamina física (padrão: true).")
            .define("staminaEnabled", true);
        STAMINA_BASE_MAX = builder
            .comment("Valor base máximo de stamina do personagem (padrão: 100.0).")
            .defineInRange("staminaBaseMax", 100.0D, 1.0D, 100_000.0D);
        STAMINA_SPRINT_COST_PER_SEC = builder
            .comment("Custo de stamina por segundo durante a corrida (padrão: 4.0).")
            .defineInRange("staminaSprintCostPerSec", 4.0D, 0.0D, 1_000.0D);
        STAMINA_JUMP_COST = builder
            .comment("Custo de stamina por pulo (padrão: 2.5).")
            .defineInRange("staminaJumpCost", 2.5D, 0.0D, 1_000.0D);
        STAMINA_MELEE_ATTACK_COST = builder
            .comment("Custo de stamina ao acertar um ataque físico direto que cause dano (padrão: 4.5).")
            .defineInRange("staminaMeleeAttackCost", 4.5D, 0.0D, 1_000.0D);
        STAMINA_MELEE_COOLDOWN_TICKS = builder
            .comment("Intervalo mínimo em ticks entre cobranças de stamina por ataque físico para evitar spam/multi-hit (padrão: 10 ticks = 0.5s).")
            .defineInRange("staminaMeleeCooldownTicks", 10, 0, 200);
        STAMINA_REGEN_PER_SEC = builder
            .comment("Regeneração passiva de stamina por segundo fora de esforço físico (padrão: 9.0).")
            .defineInRange("staminaRegenPerSec", 9.0D, 0.0D, 1_000.0D);
        STAMINA_REGEN_DELAY_SECONDS = builder
            .comment("Atraso em segundos após esforço físico antes de iniciar a regeneração de stamina (padrão: 1.5s).")
            .defineInRange("staminaRegenDelaySeconds", 1.5D, 0.0D, 60.0D);
        STAMINA_EXHAUSTED_RECOVERY_THRESHOLD = builder
            .comment("Quantidade mínima de stamina necessária para sair do estado visual de exaustão (padrão: 15.0).")
            .defineInRange("staminaExhaustedRecoveryThreshold", 15.0D, 0.0D, 10_000.0D);
        builder.pop();

        builder.push("comida");
        FOOD_HIDE_VANILLA_BAR = builder
            .comment("Oculta os ícones de comida (pernis) da HUD vanilla do Minecraft (padrão: true).")
            .define("foodHideVanillaBar", true);
        FOOD_ALLOW_EAT_WHEN_HURT = builder
            .comment("Permite comer alimentos normais mesmo com fome cheia quando estiver com vida abaixo do máximo (padrão: true).")
            .define("foodAllowEatWhenHurt", true);
        FOOD_EAT_HEAL_PERCENT_PER_NUTRITION = builder
            .comment("Cura instantânea (% da Vida Máxima) por ponto de nutrição ao terminar de comer (padrão: 0.5% -> Bife 8 = 4% HP).")
            .defineInRange("foodEatHealPercentPerNutrition", 0.50D, 0.0D, 25.0D);
        FOOD_NATURAL_REGEN_SCALE_MULT = builder
            .comment("Multiplicador de escala da regeneração natural da fome com a Vida Máxima (padrão: 0.15 -> 0.75% HP máx por tick vanilla de 1 HP).")
            .defineInRange("foodNaturalRegenScaleMult", 0.15D, 0.0D, 5.0D);
        builder.pop();

        SPEC = builder.build();
    }

    private NarutoConfig() {
    }
}
