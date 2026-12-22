import concurrent.futures
import copy
import math
import os
import random
import sys
from dataclasses import dataclass, field, replace
from typing import Any, Dict, List, Optional, Set, Tuple

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from simulate_phase3a import (
    CLANS,
    PASSIVES_3A,
    allocate_by_weights,
    snap_tick,
)

# ==============================================================================
# Simulação Fase 3B (Etapa C — SOMENTE SIMULAÇÃO, CLÃS NÃO ALTERADOS NO MOD)
# Implementa as propostas de 3B:
#   - Bônus de clã escalonado (vs fixo +12)
#   - Hyuga: Punho Gentil (parcela de dano interno ignora Defesa/Res) + Selamento de Tenketsu
#   - Uchiha: Sharingan (10s/20s, kiting com velocidade + esquiva + knockback de Katon)
#   - Uzumaki: Correntes (alcance 9m, puxam, Slow III + Fraqueza -22% + Supressão NIN -22%)
#   - Senju: Vitalidade proporcional (custo escalonado, cura % + Regen II + Res I) + Herança
#   - Sem Clã: ZERO bônus de HP/dano; vantagem 100% fora de combate (+TP% + economia de árvore)
# ==============================================================================

PASSIVES_3B = PASSIVES_3A

SKILLS_3B = [
    ("andar_agua", None, None, {"esp": 8}),
    ("andar_parede", "andar_agua", None, {"esp": 15, "agi": 10}),
    ("kawarimi", "andar_agua", None, {"agi": 8, "esp": 8}),
    ("katon_bola_fogo", None, None, {"nin": 10}),
    ("katon_flor_fenix", "katon_bola_fogo", None, {"nin": 28}),
    ("suiton_bala_agua", None, None, {"nin": 10, "esp": 10}),
    ("taijutsu_furacao", None, None, {"tai": 14, "agi": 10}),
    ("rasengan", "andar_parede", None, {"nin": 28, "esp": 25}),
    ("uchiha_sharingan", "katon_bola_fogo", "uchiha", {"nin": 12, "esp": 10}),
    ("hyuga_byakugan", "taijutsu_furacao", "hyuga", {"tai": 12, "esp": 10}),
    ("uzumaki_correntes", None, "uzumaki", {"vit": 12, "esp": 10}),
    ("senju_vitalidade_floresta", None, "senju", {"vit": 12, "nin": 10}),
]

CLAN_SHARES = {
    "sem_cla": (0, 0, 0, 0, 0),
    "uchiha":  (0.00, 0.15, 0.25, 0.20, 0.40),
    "hyuga":   (0.10, 0.35, 0.15, 0.40, 0.00),
    "uzumaki": (0.50, 0.10, 0.00, 0.40, 0.00),
    "senju":   (0.35, 0.15, 0.10, 0.15, 0.25),
}


def total_tp_for_points(total_pts: int, base: int = 2, interval: int = 2, inc: int = 1) -> int:
    return sum(base + (i // interval) * inc for i in range(total_pts))


def max_points_for_tp(tp_budget: int, base: int = 2, interval: int = 2, inc: int = 1) -> int:
    pts, spent = 0, 0
    while True:
        c = base + (pts // interval) * inc
        if spent + c > tp_budget:
            break
        spent += c
        pts += 1
    return pts


def get_clan_bonus(
    clan: str,
    total_base_pts: int,
    scaled_clan_bonus: bool,
    zero_clan_bonus: bool = False,
    clan_bonus_base: int = 4,
    clan_bonus_pct: float = 0.04,
) -> Tuple[int, int, int, int, int]:
    if clan == "sem_cla" or zero_clan_bonus:
        return (0, 0, 0, 0, 0)
    if not scaled_clan_bonus:
        return CLANS[clan]["bonus"]
    pool = clan_bonus_base + int(round(total_base_pts * clan_bonus_pct))
    w = CLAN_SHARES[clan]
    raw = [pool * x for x in w]
    fl = [int(math.floor(x)) for x in raw]
    rem = pool - sum(fl)
    for idx in sorted(range(5), key=lambda i: raw[i] - fl[i], reverse=True)[:rem]:
        fl[idx] += 1
    return tuple(fl)  # type: ignore


@dataclass
class Params3B:
    # Alavanca (a): bônus de atributos de clã
    scaled_clan_bonus: bool = False
    clan_bonus_base: int = 0
    clan_bonus_pct: float = 0.06
    zero_clan_bonus: bool = False
    # Sem Clã: ZERO bônus de HP/dano (apenas vantagem fora de combate fixa em +35% TP)
    sem_cla_tp_mult: float = 1.35
    # Alavanca (c) — Sharingan
    enable_sharingan: bool = True
    sharingan_dur: float = 10.0
    sharingan_cd: float = 20.0
    sharingan_init_cost: float = 26.0
    sharingan_upkeep_sec: float = 1.5
    sharingan_nin_mult: float = 1.18
    sharingan_dodge_bonus: float = 0.06
    sharingan_speed_mult: float = 1.10
    proj_knockback: float = 0.00
    # Alavanca (b) — Uchiha Passiva
    enable_uchiha_passive: bool = True
    uchiha_passive_nin_bonus: float = 0.08
    uchiha_passive_dodge_bonus: float = 0.02
    # Alavanca (b) — Hyuga Byakugan & Passiva | Alavanca (c) — Selamento Tenketsu
    enable_byakugan: bool = True
    byakugan_init_cost: float = 20.0
    byakugan_upkeep_sec: float = 1.5
    byakugan_max_dur: float = 120.0
    byakugan_cd: float = 3.0
    byakugan_melee_bonus: float = 0.12
    byakugan_true_base: float = 0.0
    byakugan_true_tai_coef: float = 0.0
    byakugan_true_esp_coef: float = 0.0
    byakugan_true_target_hp_pct: float = 0.000
    byakugan_gf_asymp_max: float = 0.0
    byakugan_gf_asymp_k: float = 40.0
    fluxo_true_tai_coef: float = 0.0
    fluxo_true_esp_coef: float = 0.0
    fluxo_true_target_hp_pct: float = 0.000
    fluxo_gf_bonus: float = 0.0
    byakugan_weak_mult: float = 0.90
    byakugan_drain_base: float = 4.0
    byakugan_drain_pct: float = 0.02
    byakugan_proj_evade: float = 0.00
    enable_hyuga_passive: bool = True
    hyuga_passive_melee_bonus: float = 0.10
    # Alavanca (c) — Hyuga Selamento de Tenketsu
    enable_tenketsu_seal: bool = True
    tenketsu_hits_req: int = 3
    tenketsu_seal_dur: float = 2.0
    tenketsu_immunity_dur: float = 10.0
    tenketsu_drain_pct: float = 0.07
    # Alavanca (b) — Uzumaki Correntes & Passiva
    enable_correntes: bool = True
    correntes_range: float = 8.5
    correntes_pull: float = 3.0
    correntes_base: float = 8.5
    correntes_esp_coef: float = 0.20
    correntes_nin_coef: float = 0.22
    correntes_cd: float = 7.5
    correntes_cost: float = 32.0
    correntes_debuff_dur: float = 4.0
    weak2_mult: float = 0.78
    chains_nin_suppress_mult: float = 0.80
    enable_uzumaki_passive: bool = True
    uzumaki_hp_pct: float = 0.10
    # Alavanca (b) — Senju Vitalidade & Herança Ashura
    enable_vitalidade_senju: bool = True
    senju_cd: float = 18.0
    senju_cost_base: float = 24.0
    senju_cost_pct_maxck: float = 0.025
    senju_buff_dur: float = 4.0
    senju_heal_base_pct: float = 0.065
    senju_heal_nin_cap: float = 0.020
    senju_regen2_pct_sec: float = 0.006
    senju_res1_mult: float = 0.91
    enable_senju_passive: bool = True
    senju_hp_pct: float = 0.05
    senju_def_x: float = 7.0
    # Flags diagnósticas (não alteram o modelo padrão)
    disable_all_passives: bool = False
    projectile_evade_p: float = 0.24


@dataclass
class Build3B:
    name: str
    clan: str
    base_pts: int
    eff_vit: int
    eff_tai: int
    eff_agi: int
    eff_esp: int
    eff_nin: int
    passives: Set[str]
    skills: Set[str]
    max_hp: float
    max_chakra: float
    regen_sec: float
    charge_sec: float
    cost_mult: float
    nin_mult_base: float
    passive_nin_flat: float
    melee_mult_base: float
    dodge_base: float
    cdr_mult: float
    move_speed_bps: float
    dmg_red_mult: float
    melee_hit_fist: float
    p: Params3B


def resolve_unlocks_3b(clan: str, eff: Dict[str, int], p: Params3B) -> Tuple[Set[str], Set[str]]:
    passives: Set[str] = set()
    if p.disable_all_passives:
        passives = set()
    else:
        changed = True
        while changed:
            changed = False
            for pid, parent, req_clan, reqs in PASSIVES_3B:
                if pid in passives:
                    continue
                if req_clan is not None and req_clan != clan:
                    continue
                if pid == "uchiha_olho_perspicaz" and not p.enable_uchiha_passive:
                    continue
                if pid == "hyuga_fluxo_tenketsu" and not p.enable_hyuga_passive:
                    continue
                if pid == "uzumaki_lacos_vitais" and not p.enable_uzumaki_passive:
                    continue
                if pid == "senju_heranca_ashura" and not p.enable_senju_passive:
                    continue
                if parent is not None and parent not in passives:
                    continue
                if all(eff[k] >= v for k, v in reqs.items()):
                    passives.add(pid)
                    changed = True

    skills: Set[str] = set()
    changed = True
    while changed:
        changed = False
        for sid, parent, req_clan, reqs in SKILLS_3B:
            if sid in skills:
                continue
            if req_clan is not None and req_clan != clan:
                continue
            if sid == "uchiha_sharingan" and not p.enable_sharingan:
                continue
            if sid == "hyuga_byakugan" and not p.enable_byakugan:
                continue
            if sid == "uzumaki_correntes" and not p.enable_correntes:
                continue
            if sid == "senju_vitalidade_floresta" and not p.enable_vitalidade_senju:
                continue
            if parent is not None and parent not in skills:
                continue
            if all(eff[k] >= v for k, v in reqs.items()):
                skills.add(sid)
                changed = True
    return passives, skills


def build_3b(name: str, clan: str, alloc: Tuple[int, int, int, int, int], p: Params3B) -> Build3B:
    bv, bt, ba, be, bn = alloc
    base_total = bv + bt + ba + be + bn
    cv, ct, ca, ce, cn = get_clan_bonus(
        clan, base_total, p.scaled_clan_bonus, p.zero_clan_bonus, p.clan_bonus_base, p.clan_bonus_pct
    )
    ev, et, ea, ee, en = bv + cv, bt + ct, ba + ca, be + ce, bn + cn
    eff = {"vit": ev, "tai": et, "agi": ea, "esp": ee, "nin": en}
    passives, skills = resolve_unlocks_3b(clan, eff, p)

    # Fórmulas 3A base
    max_hp = 30.0 + base_total * 1.25 + ev * 1.65
    if "corpo_calejado" in passives:
        max_hp *= 1.05
    if "uzumaki_lacos_vitais" in passives:
        max_hp *= (1.0 + p.uzumaki_hp_pct)
    if "senju_heranca_ashura" in passives:
        max_hp *= (1.0 + p.senju_hp_pct)

    ck_base = 100.0 + ee * 15.0 + (25.0 if "moldagem_basica" in passives else 0.0)
    ck_mult = 1.0 + (0.15 if "reserva_profunda" in passives else 0.0) + (0.20 if "uzumaki_lacos_vitais" in passives else 0.0)
    max_ck = ck_base * ck_mult

    regen_sec = 1.2 + ee * 0.14 + (1.2 if "controle_refinado" in passives else 0.0)
    charge_sec = (14.0 + ee * 0.80) * (1.0 + (0.10 if "moldagem_basica" in passives else 0.0) + (0.35 if "concentracao_shinobi" in passives else 0.0))
    cost_red = (0.10 if "controle_refinado" in passives else 0.0) + (0.10 if "maestria_elemental" in passives else 0.0) + (0.10 if "hyuga_fluxo_tenketsu" in passives else 0.0)
    cost_mult = max(0.40, 1.0 - cost_red)

    passive_nin_flat = 1.0
    if "selo_rapido" in passives:
        passive_nin_flat += 0.12
    if "maestria_elemental" in passives:
        passive_nin_flat += 0.18
    if "fluxo_chakra_arma" in passives:
        passive_nin_flat += 0.06
    if "uchiha_olho_perspicaz" in passives:
        passive_nin_flat += p.uchiha_passive_nin_bonus
    nin_mult_base = passive_nin_flat + en * 0.068

    melee_mult = 1.0
    if "forca_explosiva" in passives:
        melee_mult += 0.10
    if "fluxo_chakra_arma" in passives:
        melee_mult += 0.08
    if "hyuga_fluxo_tenketsu" in passives:
        melee_mult += p.hyuga_passive_melee_bonus

    dodge_agi = 0.28 * (ea / (ea + 120.0)) if ea > 0 else 0.0
    dodge_pass = (0.04 if "reflexo_anbu" in passives else 0.0) + (p.uchiha_passive_dodge_bonus if "uchiha_olho_perspicaz" in passives else 0.0)
    dodge_base = min(0.35, dodge_agi + dodge_pass)

    cdr_agi = 0.35 * (ea / (ea + 150.0)) if ea > 0 else 0.0
    cdr_mult = max(0.65, 1.0 - cdr_agi)

    ms_bonus = min(0.60, 0.60 * (ea / (ea + 150.0)) + (0.05 if "passo_silencioso" in passives else 0.0))
    move_speed_bps = 4.317 * (1.0 + ms_bonus)

    def_x = ev * 0.35 + (12.0 if "corpo_calejado" in passives else 0.0) + (p.senju_def_x if "senju_heranca_ashura" in passives else 0.0)
    dmg_red_mult = 100.0 / (100.0 + def_x)
    melee_hit_fist = (2.0 + et * 0.13) * melee_mult

    return Build3B(
        name=name, clan=clan, base_pts=base_total,
        eff_vit=ev, eff_tai=et, eff_agi=ea, eff_esp=ee, eff_nin=en,
        passives=passives, skills=skills,
        max_hp=max_hp, max_chakra=max_ck, regen_sec=regen_sec, charge_sec=charge_sec,
        cost_mult=cost_mult, nin_mult_base=nin_mult_base, passive_nin_flat=passive_nin_flat,
        melee_mult_base=melee_mult, dodge_base=dodge_base, cdr_mult=cdr_mult,
        move_speed_bps=move_speed_bps, dmg_red_mult=dmg_red_mult,
        melee_hit_fist=melee_hit_fist, p=p,
    )


@dataclass
class Fighter3B:
    build: Build3B
    hp: float
    chakra: float
    charging: bool = False
    sharingan_until: float = -1.0
    byakugan_on: bool = False
    byakugan_until: float = -1.0
    rasengan_until: float = -1.0
    cds: Dict[str, float] = field(default_factory=dict)
    next_melee_t: float = 0.0
    next_action_t: float = 0.0
    heal_reaction_t: float = -1.0
    kawarimi_reaction_t: float = -1.0
    iframe_until: float = -1.0
    last_hurt_raw: float = 0.0
    # Tenketsu (Hyuga)
    tenketsu_stacks: int = 0
    tenketsu_last_stack_t: float = -99.0
    tenketsu_sealed_until: float = -1.0
    tenketsu_immune_until: float = -1.0
    # Buffs/Debuffs
    slow_level: int = 0
    slow_until: float = -1.0
    weakness_level: int = 0
    weakness_until: float = -1.0
    regen2_until: float = -1.0
    res1_until: float = -1.0
    fire_ticks: List[float] = field(default_factory=list)
    last_regen_passive_t: float = 0.0
    last_regen2_t: float = 0.0
    kawarimi_evade_until: float = -1.0

    # Supressão de Ninjutsu e Fraqueza aplicadas pelo atacante (para ablação fiel)
    chains_suppress_until: float = -1.0
    chains_suppress_mult_applied: float = 1.0
    weak2_mult_applied: float = 1.0
    weak1_mult_applied: float = 1.0

    def is_sharingan_on(self, t: float) -> bool:
        return t < self.sharingan_until

    def active_nin_mult(self, t: float) -> float:
        m = self.build.nin_mult_base * (self.build.p.sharingan_nin_mult if self.is_sharingan_on(t) else 1.0)
        if t < self.chains_suppress_until:
            m *= self.chains_suppress_mult_applied
        return m

    def active_flat_nin(self, t: float) -> float:
        m = self.build.passive_nin_flat * (self.build.p.sharingan_nin_mult if self.is_sharingan_on(t) else 1.0)
        if t < self.chains_suppress_until:
            m *= self.chains_suppress_mult_applied
        return m

    def active_melee_mult(self) -> float:
        return self.build.melee_mult_base + (self.build.p.byakugan_melee_bonus if self.byakugan_on else 0.0)

    def active_dodge(self, t: float) -> float:
        return min(0.35, self.build.dodge_base + (self.build.p.sharingan_dodge_bonus if self.is_sharingan_on(t) else 0.0))

    def active_atk_spd(self, t: float) -> float:
        return 4.0 + min(4.0, self.build.eff_agi * 0.02) + (0.6 if self.is_sharingan_on(t) else 0.0)


def apply_dmg_3b(
    atk: Fighter3B,
    dfn: Fighter3B,
    raw_hurt_base: float,
    t: float,
    rng: random.Random,
    is_melee: bool = False,
    melee_mult_event: float = 1.0,
    weak_mult_event: float = 1.0,
    rasengan_bonus_event: float = 0.0,
    gentle_fist_true_dmg: float = 0.0,
    can_dodge: bool = True,
    ignores_res: bool = False,
    is_projectile: bool = False,
) -> float:
    if raw_hurt_base <= 0.0:
        return 0.0
    p = dfn.build.p
    if is_projectile:
        evade_p = p.projectile_evade_p + (p.byakugan_proj_evade if dfn.byakugan_on else 0.0)
        if rng.random() < evade_p:
            return 0.0

    if t < dfn.iframe_until - 1e-6:
        if raw_hurt_base <= dfn.last_hurt_raw + 1e-6:
            return 0.0
        hurt_after_iframe = raw_hurt_base - dfn.last_hurt_raw
        dfn.last_hurt_raw = raw_hurt_base
    else:
        hurt_after_iframe = raw_hurt_base
        dfn.last_hurt_raw = raw_hurt_base
        dfn.iframe_until = t + 0.50

    dmg = hurt_after_iframe
    if is_melee:
        dmg = max(1.0, dmg * melee_mult_event * weak_mult_event) + rasengan_bonus_event

    if can_dodge:
        if t < dfn.kawarimi_evade_until or rng.random() < dfn.active_dodge(t):
            return 0.0

    if not ignores_res:
        dmg *= dfn.build.dmg_red_mult
        if t < dfn.res1_until:
            dmg *= p.senju_res1_mult

    # Punho Gentil (Byakugan): parcela de dano interno que atravessa Defesa X e Resistance I
    if is_melee and gentle_fist_true_dmg > 0.0:
        dmg += gentle_fist_true_dmg

    dfn.hp -= dmg
    return dmg


def simulate_pvp_3b(
    b1: Build3B,
    b2: Build3B,
    rng: random.Random,
    first_actor: int = 1,
    max_time: float = 120.0,
    telemetry: Optional[Dict[str, float]] = None,
) -> Tuple[int, float]:
    dt = 0.05
    r1 = snap_tick(rng.uniform(0.20, 0.50))
    r2 = snap_tick(rng.uniform(0.20, 0.50))
    f1 = Fighter3B(build=b1, hp=b1.max_hp, chakra=b1.max_chakra, next_action_t=r1, next_melee_t=r1)
    f2 = Fighter3B(build=b2, hp=b2.max_hp, chakra=b2.max_chakra, next_action_t=r2, next_melee_t=r2)
    distance = 5.0
    if telemetry is not None:
        telemetry["opp_ck_drained"] = 0.0
        telemetry["opp_seals"] = 0.0
        telemetry["opp_min_ck"] = b2.max_chakra
        telemetry["opp_oom_steps"] = 0.0
        telemetry["atk_melee_hits"] = 0.0

    def human_delay() -> float:
        return snap_tick(rng.uniform(0.20, 0.50))

    def step_fighter(me: Fighter3B, opp: Fighter3B, t: float, step: int) -> None:
        nonlocal distance
        p = me.build.p

        still = []
        for ft in me.fire_ticks:
            if abs(t - ft) < dt * 0.5:
                apply_dmg_3b(opp, me, 1.0, t, rng, can_dodge=False, ignores_res=True)
            elif ft > t:
                still.append(ft)
        me.fire_ticks = still

        # Selamento de Tenketsu / duração Byakugan
        if me.byakugan_on and t >= me.byakugan_until:
            me.byakugan_on = False
        if t < me.tenketsu_sealed_until:
            me.sharingan_until = -1.0
            me.byakugan_on = False

        if step % 10 == 0 and step > 0:
            if me.is_sharingan_on(t):
                up = (p.sharingan_upkeep_sec * 0.5) * me.build.cost_mult
                if me.chakra >= up:
                    me.chakra -= up
                else:
                    me.sharingan_until = -1.0
            if me.byakugan_on:
                up = (p.byakugan_upkeep_sec * 0.5) * me.build.cost_mult
                if me.chakra >= up:
                    me.chakra -= up
                else:
                    me.byakugan_on = False
            if not me.charging and t >= me.tenketsu_sealed_until:
                me.chakra = min(me.build.max_chakra, me.chakra + me.build.regen_sec * 0.5)

        if t < me.regen2_until - 1e-6 and (t - me.last_regen2_t) >= 1.0 - 1e-6:
            me.last_regen2_t = t
            me.hp = min(me.build.max_hp, me.hp + me.build.max_hp * p.senju_regen2_pct_sec)

        if "regeneracao_celular" in me.build.passives and (t - me.last_regen_passive_t) >= 2.0 - 1e-6:
            me.last_regen_passive_t = t
            me.hp = min(me.build.max_hp, me.hp + me.build.max_hp * 0.005)

        if me.hp <= 0.0:
            return

        if "senju_vitalidade_floresta" in me.build.skills and me.hp < me.build.max_hp * 0.76:
            if me.heal_reaction_t < 0.0:
                me.heal_reaction_t = t + human_delay()
        else:
            me.heal_reaction_t = -1.0

        if "kawarimi" in me.build.skills and me.hp < me.build.max_hp * 0.55:
            if me.kawarimi_reaction_t < 0.0:
                me.kawarimi_reaction_t = t + human_delay()
        else:
            me.kawarimi_reaction_t = -1.0

        # Movimento realista (kiter NIN/ESP mantém distância com Sharingan/esquiva vs perseguidor melee)
        slow_f = 0.40 if (t < me.slow_until and me.slow_level >= 3) else (0.70 if t < me.slow_until else 1.0)
        bya_spd = 1.05 if me.byakugan_on else 1.0
        sh_spd = p.sharingan_speed_mult if me.is_sharingan_on(t) else 1.0
        my_spd = me.build.move_speed_bps * bya_spd * sh_spd * slow_f * (0.65 if me.charging else 1.0) * dt
        prefers_ranged = (me.build.eff_nin > me.build.eff_tai * 1.35) and not me.charging
        if prefers_ranged:
            if distance < 8.5:
                distance = min(10.0, distance + my_spd * (0.76 if me.is_sharingan_on(t) else 0.62))
        else:
            if distance > 2.2:
                distance = max(2.0, distance - my_spd * 1.10)

        if t < me.next_action_t - 1e-6:
            return

        if me.charging:
            if step % 5 == 0 and step > 0:
                me.chakra = min(me.build.max_chakra, me.chakra + me.build.charge_sec * 0.25)
            if me.chakra >= min(me.build.max_chakra * 0.65, 65.0 * me.build.cost_mult):
                me.charging = False
                me.next_action_t = t + human_delay()
            return

        sealed = t < me.tenketsu_sealed_until

        if not sealed and "uchiha_sharingan" in me.build.skills and not me.is_sharingan_on(t) and t >= me.cds.get("uchiha_sharingan", 0.0):
            c = p.sharingan_init_cost * me.build.cost_mult
            if me.chakra >= c + 15.0:
                me.chakra -= c
                me.sharingan_until = t + p.sharingan_dur
                me.cds["uchiha_sharingan"] = t + p.sharingan_cd * me.build.cdr_mult
                me.next_action_t = t + human_delay()
                return

        if not sealed and "hyuga_byakugan" in me.build.skills and not me.byakugan_on and t >= me.cds.get("hyuga_byakugan", 0.0):
            c = p.byakugan_init_cost * me.build.cost_mult
            if me.chakra >= c + 10.0:
                me.chakra -= c
                me.byakugan_on = True
                me.byakugan_until = t + p.byakugan_max_dur
                me.cds["hyuga_byakugan"] = t + p.byakugan_cd * me.build.cdr_mult
                me.next_action_t = t + human_delay()
                return

        if (not sealed and "senju_vitalidade_floresta" in me.build.skills
                and me.hp < me.build.max_hp * 0.76
                and t >= me.heal_reaction_t - 1e-6
                and t >= me.cds.get("senju_vitalidade_floresta", 0.0)):
            c = (p.senju_cost_base + me.build.max_chakra * p.senju_cost_pct_maxck) * me.build.cost_mult
            if me.chakra >= c:
                me.chakra -= c
                me.cds["senju_vitalidade_floresta"] = t + p.senju_cd * me.build.cdr_mult
                heal_pct = p.senju_heal_base_pct + min(p.senju_heal_nin_cap, me.build.eff_nin * 0.00025)
                me.hp = min(me.build.max_hp, me.hp + me.build.max_hp * heal_pct)
                me.regen2_until = t + p.senju_buff_dur
                me.res1_until = t + p.senju_buff_dur
                me.heal_reaction_t = -1.0
                me.next_action_t = t + human_delay()
                return

        if (not sealed and "kawarimi" in me.build.skills
                and me.hp < me.build.max_hp * 0.55
                and t >= me.kawarimi_reaction_t - 1e-6
                and t >= me.cds.get("kawarimi", 0.0)):
            c = 25.0 * me.build.cost_mult
            if me.chakra >= c:
                me.chakra -= c
                me.cds["kawarimi"] = t + 14.0 * me.build.cdr_mult
                me.kawarimi_evade_until = t + 1.0
                distance = min(9.0, distance + 3.0)
                me.kawarimi_reaction_t = -1.0
                me.next_action_t = t + human_delay()
                return

        nin_m = me.active_nin_mult(t)
        flat_m = me.active_flat_nin(t)
        melee_m = me.active_melee_mult()
        can_hit = t >= opp.iframe_until - 1e-6
        used = False

        if not sealed:
            if "uzumaki_correntes" in me.build.skills and distance <= p.correntes_range and t >= me.cds.get("uzumaki_correntes", 0.0):
                ck = p.correntes_cost * me.build.cost_mult
                raw = (p.correntes_base + me.build.eff_esp * p.correntes_esp_coef + me.build.eff_nin * p.correntes_nin_coef) * flat_m
                if me.chakra >= ck and (can_hit or raw > opp.last_hurt_raw + 1.0):
                    me.chakra -= ck
                    me.cds["uzumaki_correntes"] = t + p.correntes_cd * me.build.cdr_mult
                    if apply_dmg_3b(me, opp, raw, t, rng) > 0:
                        opp.slow_level = max(opp.slow_level, 3)
                        opp.slow_until = t + p.correntes_debuff_dur
                        opp.weakness_level = max(opp.weakness_level, 2)
                        opp.weakness_until = t + p.correntes_debuff_dur
                        opp.weak2_mult_applied = p.weak2_mult
                        opp.chains_suppress_until = t + p.correntes_debuff_dur
                        opp.chains_suppress_mult_applied = p.chains_nin_suppress_mult
                        distance = max(2.0, distance - p.correntes_pull)
                    used = True

            if not used and "rasengan" in me.build.skills and distance <= 4.5 and t >= me.cds.get("rasengan", 0.0) and me.rasengan_until < t:
                ck = 36.0 * me.build.cost_mult
                if me.chakra >= ck:
                    me.chakra -= ck
                    me.cds["rasengan"] = t + 8.0 * me.build.cdr_mult
                    me.rasengan_until = t + 6.0
                    used = True

            if not used and "katon_flor_fenix" in me.build.skills and t >= me.cds.get("katon_flor_fenix", 0.0):
                ck = 22.0 * me.build.cost_mult
                raw = 6.2 * nin_m
                if me.chakra >= ck and (can_hit or raw > opp.last_hurt_raw + 1.0):
                    me.chakra -= ck
                    me.cds["katon_flor_fenix"] = t + 3.1 * me.build.cdr_mult
                    if apply_dmg_3b(me, opp, raw, t, rng, is_projectile=True) > 0:
                        opp.fire_ticks.extend([t + 1.0, t + 2.0])
                        distance = min(11.0, distance + p.proj_knockback)
                    used = True

            if not used and "katon_bola_fogo" in me.build.skills and t >= me.cds.get("katon_bola_fogo", 0.0):
                ck = 18.0 * me.build.cost_mult
                raw = 6.0 * nin_m
                if me.chakra >= ck and (can_hit or raw > opp.last_hurt_raw + 1.0):
                    me.chakra -= ck
                    me.cds["katon_bola_fogo"] = t + 2.7 * me.build.cdr_mult
                    if apply_dmg_3b(me, opp, raw, t, rng, is_projectile=True) > 0:
                        opp.fire_ticks.extend([t + 1.0, t + 2.0])
                        distance = min(11.0, distance + p.proj_knockback)
                    used = True

            if not used and "suiton_bala_agua" in me.build.skills and t >= me.cds.get("suiton_bala_agua", 0.0):
                ck = 16.0 * me.build.cost_mult
                raw = 5.6 * nin_m
                if me.chakra >= ck and (can_hit or raw > opp.last_hurt_raw + 1.0):
                    me.chakra -= ck
                    me.cds["suiton_bala_agua"] = t + 2.4 * me.build.cdr_mult
                    me.fire_ticks.clear()
                    if apply_dmg_3b(me, opp, raw, t, rng, is_projectile=True) > 0:
                        opp.fire_ticks.clear()
                        opp.slow_level = max(opp.slow_level, 2)
                        opp.slow_until = t + 1.5
                        distance = min(11.0, distance + p.proj_knockback * 0.7)
                    used = True

            if not used and "taijutsu_furacao" in me.build.skills and distance <= 3.5 and t >= me.cds.get("taijutsu_furacao", 0.0):
                ck = 22.0 * me.build.cost_mult
                raw = (6.5 + me.build.eff_tai * 0.17) * melee_m
                if me.chakra >= ck and (can_hit or raw > opp.last_hurt_raw + 1.0):
                    me.chakra -= ck
                    me.cds["taijutsu_furacao"] = t + 5.5 * me.build.cdr_mult
                    apply_dmg_3b(me, opp, raw, t, rng)
                    used = True

        if used:
            me.next_action_t = t + human_delay()
            return

        if not sealed and not used and me.build.eff_nin > me.build.eff_tai and me.chakra < 16.0 * me.build.cost_mult and me.build.melee_hit_fist < 12.0:
            me.charging = True
            return

        if distance <= 3.0 and t >= me.next_melee_t - 1e-6:
            raw_m = 2.0 + me.build.eff_tai * 0.13
            if t >= opp.iframe_until - 1e-6 or raw_m > opp.last_hurt_raw + 1.0:
                weak_mult = me.weak2_mult_applied if (t < me.weakness_until and me.weakness_level >= 2) else (me.weak1_mult_applied if t < me.weakness_until else 1.0)
                ras_b = 0.0
                if t <= me.rasengan_until + 1e-6:
                    ras_b = (9.0 + me.build.eff_esp * 0.18 + me.build.eff_nin * 0.24) * flat_m
                    me.rasengan_until = -1.0
                has_fluxo = "hyuga_fluxo_tenketsu" in me.build.passives
                gf_tai = p.byakugan_true_tai_coef + (p.fluxo_true_tai_coef if has_fluxo else 0.0)
                gf_esp = p.byakugan_true_esp_coef + (p.fluxo_true_esp_coef if has_fluxo else 0.0)
                gf_hp_pct = p.byakugan_true_target_hp_pct + (p.fluxo_true_target_hp_pct if has_fluxo else 0.0)
                gf_asymp = p.byakugan_gf_asymp_max * (me.build.eff_esp / (me.build.eff_esp + p.byakugan_gf_asymp_k)) if me.build.eff_esp > 0 else 0.0
                gf_true = (
                    p.byakugan_true_base
                    + gf_asymp
                    + (p.fluxo_gf_bonus if has_fluxo else 0.0)
                    + me.build.eff_tai * gf_tai
                    + me.build.eff_esp * gf_esp
                    + opp.build.max_hp * gf_hp_pct
                ) if me.byakugan_on else 0.0
                if apply_dmg_3b(me, opp, raw_m, t, rng, is_melee=True, melee_mult_event=melee_m, weak_mult_event=weak_mult, rasengan_bonus_event=ras_b, gentle_fist_true_dmg=gf_true) > 0:
                    if telemetry is not None and me is f1:
                        telemetry["atk_melee_hits"] += 1.0
                    if me.byakugan_on:
                        opp.weakness_level = max(opp.weakness_level, 1)
                        opp.weakness_until = t + 2.5
                        opp.weak1_mult_applied = p.byakugan_weak_mult
                        drain = p.byakugan_drain_base + opp.build.max_chakra * p.byakugan_drain_pct
                        actual_drain = min(opp.chakra, drain)
                        opp.chakra = max(0.0, opp.chakra - drain)
                        if telemetry is not None and me is f1:
                            telemetry["opp_ck_drained"] += actual_drain
                        # Selamento de Tenketsu (com limite de acúmulos, janela e imunidade)
                        if p.enable_tenketsu_seal and t >= opp.tenketsu_immune_until and (t - opp.tenketsu_last_stack_t) >= 0.45:
                            opp.tenketsu_last_stack_t = t
                            opp.tenketsu_stacks += 1
                            if opp.tenketsu_stacks >= p.tenketsu_hits_req:
                                opp.tenketsu_stacks = 0
                                opp.tenketsu_sealed_until = t + p.tenketsu_seal_dur
                                opp.tenketsu_immune_until = t + p.tenketsu_seal_dur + p.tenketsu_immunity_dur
                                seal_drain = opp.build.max_chakra * p.tenketsu_drain_pct
                                actual_sdrain = min(opp.chakra, seal_drain)
                                opp.chakra = max(0.0, opp.chakra - seal_drain)
                                if telemetry is not None and me is f1:
                                    telemetry["opp_ck_drained"] += actual_sdrain
                                    telemetry["opp_seals"] += 1.0
                me.next_melee_t = snap_tick(t + (1.0 / me.active_atk_spd(t)))

    steps = int(round(max_time / dt))
    for step in range(steps):
        t = round(step * dt, 4)
        order = (f1, f2) if first_actor == 1 else (f2, f1)
        step_fighter(order[0], order[1], t, step)
        if telemetry is not None:
            telemetry["opp_min_ck"] = min(telemetry["opp_min_ck"], f2.chakra)
            if f2.chakra < 16.0:
                telemetry["opp_oom_steps"] += 1.0
        if f2.hp <= 0.0:
            if telemetry is not None:
                telemetry["opp_ck_end"] = f2.chakra
            return 1, t
        if f1.hp <= 0.0:
            if telemetry is not None:
                telemetry["opp_ck_end"] = f2.chakra
            return 2, t
        step_fighter(order[1], order[0], t, step)
        if telemetry is not None:
            telemetry["opp_min_ck"] = min(telemetry["opp_min_ck"], f2.chakra)
            if f2.chakra < 16.0:
                telemetry["opp_oom_steps"] += 1.0
        if f2.hp <= 0.0:
            if telemetry is not None:
                telemetry["opp_ck_end"] = f2.chakra
            return 1, t
        if f1.hp <= 0.0:
            if telemetry is not None:
                telemetry["opp_ck_end"] = f2.chakra
            return 2, t

    r1_hp = f1.hp / f1.build.max_hp
    r2_hp = f2.hp / f2.build.max_hp
    if telemetry is not None:
        telemetry["opp_ck_end"] = f2.chakra
    return (1 if r1_hp > r2_hp else (2 if r2_hp > r1_hp else 0)), max_time


def sim_pair_3b(b1: Build3B, b2: Build3B, seed: int, half_duels: int = 1000) -> Tuple[float, float]:
    wins1 = 0.0
    tot_d = 0.0
    for i in range(half_duels):
        ps = seed * 10007 + i
        first = 1 if (i % 2 == 0) else 2
        w1, d1 = simulate_pvp_3b(b1, b2, random.Random(ps), first_actor=first)
        wins1 += 1.0 if w1 == 1 else (0.5 if w1 == 0 else 0.0)
        tot_d += d1
        w2, d2 = simulate_pvp_3b(b2, b1, random.Random(ps), first_actor=first)
        wins1 += 1.0 if w2 == 2 else (0.5 if w2 == 0 else 0.0)
        tot_d += d2
    n = half_duels * 2
    return 100.0 * wins1 / n, tot_d / n


def _worker_pair(args: Tuple[int, int, str, str, Build3B, Build3B, int, int]) -> Tuple[int, str, str, float, float]:
    tier, kind, c1, c2, b1, b2, seed, hd = args
    wr, dur = sim_pair_3b(b1, b2, seed, half_duels=hd)
    return tier, kind, c1, c2, wr, dur


CLAN_VARIANTS_3B = {
    "sem_cla": {
        "Atual":  (0.26, 0.21, 0.17, 0.17, 0.19),
        "Dano":   (0.18, 0.25, 0.15, 0.18, 0.24),
        "Defesa": (0.42, 0.22, 0.12, 0.14, 0.10),
    },
    "uchiha": {
        "Atual":  (0.26, 0.10, 0.14, 0.20, 0.30),
        "Dano":   (0.15, 0.10, 0.15, 0.25, 0.35),
        "Defesa": (0.40, 0.10, 0.15, 0.15, 0.20),
    },
    "hyuga": {
        "Atual":  (0.24, 0.36, 0.20, 0.20, 0.00),
        "Dano":   (0.15, 0.45, 0.18, 0.22, 0.00),
        "Defesa": (0.45, 0.25, 0.10, 0.20, 0.00),
    },
    "uzumaki": {
        "Atual":  (0.25, 0.18, 0.12, 0.22, 0.23),
        "Dano":   (0.15, 0.25, 0.10, 0.25, 0.25),
        "Defesa": (0.40, 0.15, 0.10, 0.20, 0.15),
    },
    "senju": {
        "Atual":  (0.26, 0.20, 0.14, 0.20, 0.20),
        "Dano":   (0.20, 0.32, 0.10, 0.16, 0.22),
        "Defesa": (0.42, 0.20, 0.10, 0.16, 0.12),
    },
}

COUNTER_PAIRS = [
    ("hyuga", "senju", "Hyuga > Senju"),
    ("senju", "uzumaki", "Senju > Uzumaki"),
    ("uzumaki", "uchiha", "Uzumaki > Uchiha"),
    ("uchiha", "hyuga", "Uchiha > Hyuga"),
]


def evaluate_params(
    pool: concurrent.futures.ProcessPoolExecutor,
    p: Params3B,
    half_duels: int = 1000,
) -> Dict[str, Any]:
    tiers = [50, 100, 200, 400]
    clan_keys = list(CLANS.keys())
    four_clans = ["uchiha", "hyuga", "uzumaki", "senju"]
    tasks = []
    for tier in tiers:
        tp_ref = total_tp_for_points(tier)
        tp_builds = {}
        eq_builds = {}
        for ck in clan_keys:
            pts_tp = max_points_for_tp(int(round(tp_ref * (p.sem_cla_tp_mult if ck == "sem_cla" else 1.0))))
            tp_builds[ck] = build_3b(CLANS[ck]["name"], ck, allocate_by_weights(pts_tp, CLAN_VARIANTS_3B[ck]["Atual"]), p)
            if ck != "sem_cla":
                eq_builds[ck] = build_3b(CLANS[ck]["name"], ck, allocate_by_weights(tier, CLAN_VARIANTS_3B[ck]["Atual"]), p)
        for i, c1 in enumerate(clan_keys):
            for j in range(i, len(clan_keys)):
                c2 = clan_keys[j]
                tasks.append((tier, 0, c1, c2, tp_builds[c1], tp_builds[c2], 10000 + tier * 20 + i * 5 + j, half_duels))
        for i, c1 in enumerate(four_clans):
            for j in range(i, len(four_clans)):
                c2 = four_clans[j]
                tasks.append((tier, 1, c1, c2, eq_builds[c1], eq_builds[c2], 20000 + tier * 20 + i * 5 + j, half_duels))

    tp_matrices: Dict[int, Dict[Tuple[str, str], Tuple[float, float]]] = {t: {} for t in tiers}
    eq_matrices: Dict[int, Dict[Tuple[str, str], Tuple[float, float]]] = {t: {} for t in tiers}
    for tier, kind, c1, c2, wr, dur in pool.map(_worker_pair, tasks):
        target = tp_matrices[tier] if kind == 0 else eq_matrices[tier]
        target[(c1, c2)] = (wr, dur)
        if c1 != c2:
            target[(c2, c1)] = (100.0 - wr, dur)

    wr5: Dict[str, List[float]] = {ck: [] for ck in clan_keys}
    for tier in tiers:
        for ck in clan_keys:
            ws = [tp_matrices[tier][(ck, ok)][0] for ok in clan_keys if ok != ck]
            wr5[ck].append(sum(ws) / len(ws))

    deltas5 = {ck: max(wr5[ck]) - min(wr5[ck]) for ck in clan_keys}
    cyc_means = {}
    cyc_tiers: Dict[Tuple[str, str], List[float]] = {}
    for a, b, _ in COUNTER_PAIRS:
        vals = [eq_matrices[t][(a, b)][0] for t in tiers]
        cyc_tiers[(a, b)] = vals
        cyc_means[(a, b)] = sum(vals) / len(vals)

    # Penalidade objetiva baseada nas Metas Relaxadas (item 2):
    #   WR geral 40-60% em todas as faixas | variação <= 15 p.p. | counters 55-65%
    pen_wr = sum(max(0.0, 40.0 - w) + max(0.0, w - 60.0) for ck in clan_keys for w in wr5[ck])
    pen_delta = sum(max(0.0, d - 15.0) for d in deltas5.values()) * 1.5
    pen_cyc = sum(max(0.0, 55.0 - v) + max(0.0, v - 65.0) for vals in cyc_tiers.values() for v in vals) * 0.5
    score = round(pen_wr + pen_delta + pen_cyc, 2)

    return {
        "tp_matrices": tp_matrices,
        "eq_matrices": eq_matrices,
        "wr5": wr5,
        "deltas5": deltas5,
        "cyc_means": cyc_means,
        "cyc_tiers": cyc_tiers,
        "score": score,
        "pen_wr": round(pen_wr, 2),
        "pen_delta": round(pen_delta, 2),
        "pen_cyc": round(pen_cyc, 2),
    }


def _fmt_summary(res: Dict[str, Any]) -> str:
    wrs = " ".join(
        f"{c[:3]}[{min(v):.1f}-{max(v):.1f},d={res['deltas5'][c]:.1f}]"
        for c, v in res["wr5"].items()
    )
    cyc = " ".join(f"{a[:2]}>{b[:2]}={res['cyc_means'][(a, b)]:.1f}%" for a, b, _ in COUNTER_PAIRS)
    return f"score={res['score']:.1f} (wr={res['pen_wr']:.1f},d={res['pen_delta']:.1f},c={res['pen_cyc']:.1f}) | {wrs} | {cyc}"


def main() -> None:
    hd_mat = 1000  # 2000 duelos por par (1000 em cada ordem A vs B e B vs A)
    hd_var = 250   # 500 duelos por par de variantes
    hd_abl = 1000  # 2000 duelos por par na ablação
    out_dir = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "DOCUMENTACAO_IA")
    tiers = [50, 100, 200, 400]
    clan_keys = list(CLANS.keys())
    four_clans = ["uchiha", "hyuga", "uzumaki", "senju"]
    workers = min(16, os.cpu_count() or 8)

    lever_log: List[Dict[str, Any]] = []

    with concurrent.futures.ProcessPoolExecutor(max_workers=workers) as pool:
        # 0) BASELINE (+12 fixo, parâmetros iniciais 3B)
        p_best = Params3B()
        best_res = evaluate_params(pool, p_best, half_duels=hd_mat)
        print("BASELINE:", _fmt_summary(best_res), flush=True)
        lever_log.append({"fase": "Baseline (+12 fixo)", "iter": "0", "status": "BASE", "res": best_res, "p": copy.deepcopy(p_best)})

        # ALAVANCA (a): Bônus fixo +12 -> % escalável por faixa (máx 5 iterações)
        cand_a = [
            ("(a.1) 4% escalonado", dict(scaled_clan_bonus=True, clan_bonus_base=0, clan_bonus_pct=0.04)),
            ("(a.2) 6% escalonado", dict(scaled_clan_bonus=True, clan_bonus_base=0, clan_bonus_pct=0.06)),
            ("(a.3) 8% escalonado", dict(scaled_clan_bonus=True, clan_bonus_base=0, clan_bonus_pct=0.08)),
            ("(a.4) 2 + 5% escalonado", dict(scaled_clan_bonus=True, clan_bonus_base=2, clan_bonus_pct=0.05)),
            ("(a.5) 4 + 4% escalonado", dict(scaled_clan_bonus=True, clan_bonus_base=4, clan_bonus_pct=0.04)),
        ]
        p_after_a = copy.deepcopy(p_best)
        res_after_a = best_res
        for lbl, kw in cand_a:
            pt = replace(p_best, **kw)
            r = evaluate_params(pool, pt, half_duels=hd_mat)
            kept = r["score"] < res_after_a["score"] - 0.05
            if kept:
                p_after_a = pt
                res_after_a = r
            print(f"  {lbl} -> {'MANTIDA' if kept else 'DESCARTADA'}: {_fmt_summary(r)}", flush=True)
            lever_log.append({"fase": "Alavanca (a)", "iter": lbl, "status": "MANTIDA" if kept else "DESCARTADA", "res": r, "p": copy.deepcopy(pt)})
        p_best, best_res = p_after_a, res_after_a

        # ALAVANCA (b): Skills e passivas exclusivas de cada clã — custo, cooldown, duração (máx 5 iterações)
        cand_b = [
            ("(b.1) Senju Vitalidade CD 15s / dur 5s / Res -10% + Herança Def+8 HP+4%",
             dict(senju_cd=15.0, senju_cost_base=18.0, senju_buff_dur=5.0, senju_heal_base_pct=0.068,
                  senju_regen2_pct_sec=0.006, senju_res1_mult=0.90, senju_hp_pct=0.04, senju_def_x=8.0)),
            ("(b.2) Uzumaki Correntes custo 28 / CD 7.8s / dur 4.5s / Supressão -28% + Linhagem +7% HP",
             dict(correntes_cost=28.0, correntes_cd=7.8, correntes_debuff_dur=4.5,
                  correntes_base=4.0, correntes_esp_coef=0.19, correntes_nin_coef=0.20,
                  weak2_mult=0.78, chains_nin_suppress_mult=0.72, uzumaki_hp_pct=0.075)),
            ("(b.3) Hyuga Byakugan custo 16 / upkeep 1.0 + Punho Gentil 0.50% maxHP alvo + Fluxo +12%",
             dict(byakugan_init_cost=16.0, byakugan_upkeep_sec=1.0, byakugan_melee_bonus=0.06,
                  byakugan_true_target_hp_pct=0.0050, byakugan_drain_base=0.0, byakugan_drain_pct=0.015,
                  hyuga_passive_melee_bonus=0.12)),
            ("(b.4) Uchiha Passiva Instinto +6% NIN/+2% esq + ajuste Senju/Uzumaki",
             dict(uchiha_passive_nin_bonus=0.06, uchiha_passive_dodge_bonus=0.02,
                  senju_cd=15.5, senju_hp_pct=0.032, senju_def_x=7.8,
                  chains_nin_suppress_mult=0.70, weak2_mult=0.76)),
            ("(b.5) Refino Byakugan 0.42% maxHP + Fluxo +10% + Senju Res -9.5%",
             dict(byakugan_true_target_hp_pct=0.0042, byakugan_melee_bonus=0.04,
                  hyuga_passive_melee_bonus=0.10, senju_res1_mult=0.905, correntes_cd=7.6)),
        ]
        p_after_b = copy.deepcopy(p_best)
        res_after_b = best_res
        for lbl, kw in cand_b:
            pt = replace(p_after_b, **kw)
            r = evaluate_params(pool, pt, half_duels=hd_mat)
            kept = r["score"] < res_after_b["score"] - 0.05
            if kept:
                p_after_b = pt
                res_after_b = r
            print(f"  {lbl} -> {'MANTIDA' if kept else 'DESCARTADA'}: {_fmt_summary(r)}", flush=True)
            lever_log.append({"fase": "Alavanca (b)", "iter": lbl, "status": "MANTIDA" if kept else "DESCARTADA", "res": r, "p": copy.deepcopy(pt)})
        p_best, best_res = p_after_b, res_after_b

        # ALAVANCA (c): Selamento de Tenketsu (Hyuga) e Sharingan (máx 5 iterações)
        cand_c = [
            ("(c.1) Sharingan 10s/20s 1.10x +6.5%esq +13%vel | Tenketsu 4hits/1.3s/13s imu",
             dict(sharingan_dur=10.0, sharingan_cd=20.0, sharingan_init_cost=24.0, sharingan_upkeep_sec=1.2,
                  sharingan_nin_mult=1.10, sharingan_dodge_bonus=0.065, sharingan_speed_mult=1.13,
                  tenketsu_hits_req=4, tenketsu_seal_dur=1.3, tenketsu_immunity_dur=13.0, tenketsu_drain_pct=0.045)),
            ("(c.2) Sharingan 8s/16s 1.12x +7%esq +15%vel | Tenketsu 4hits/1.2s/14s imu",
             dict(sharingan_dur=8.0, sharingan_cd=16.0, sharingan_init_cost=20.0, sharingan_upkeep_sec=1.2,
                  sharingan_nin_mult=1.12, sharingan_dodge_bonus=0.07, sharingan_speed_mult=1.15,
                  tenketsu_hits_req=4, tenketsu_seal_dur=1.2, tenketsu_immunity_dur=14.0, tenketsu_drain_pct=0.04)),
            ("(c.3) Sharingan 10s/18s 1.09x +6.5%esq +14%vel | Tenketsu 4hits/1.1s/14s imu",
             dict(sharingan_dur=10.0, sharingan_cd=18.0, sharingan_init_cost=22.0, sharingan_upkeep_sec=1.2,
                  sharingan_nin_mult=1.09, sharingan_dodge_bonus=0.065, sharingan_speed_mult=1.14,
                  tenketsu_hits_req=4, tenketsu_seal_dur=1.1, tenketsu_immunity_dur=14.0, tenketsu_drain_pct=0.04)),
            ("(c.4) Sharingan 9s/18s 1.08x +6.5%esq +15%vel | Tenketsu 3hits/1.1s/13s imu",
             dict(sharingan_dur=9.0, sharingan_cd=18.0, sharingan_init_cost=22.0, sharingan_upkeep_sec=1.2,
                  sharingan_nin_mult=1.08, sharingan_dodge_bonus=0.065, sharingan_speed_mult=1.15,
                  tenketsu_hits_req=3, tenketsu_seal_dur=1.1, tenketsu_immunity_dur=13.0, tenketsu_drain_pct=0.05)),
            ("(c.5) Sharingan 10s/20s 1.08x +7%esq +14%vel | Tenketsu 4hits/1.4s/12.5s imu",
             dict(sharingan_dur=10.0, sharingan_cd=20.0, sharingan_init_cost=22.0, sharingan_upkeep_sec=1.2,
                  sharingan_nin_mult=1.08, sharingan_dodge_bonus=0.07, sharingan_speed_mult=1.14,
                  tenketsu_hits_req=4, tenketsu_seal_dur=1.4, tenketsu_immunity_dur=12.5, tenketsu_drain_pct=0.05)),
        ]
        p_after_c = copy.deepcopy(p_best)
        res_after_c = best_res
        for lbl, kw in cand_c:
            pt = replace(p_after_c, **kw)
            r = evaluate_params(pool, pt, half_duels=hd_mat)
            kept = r["score"] < res_after_c["score"] - 0.05
            if kept:
                p_after_c = pt
                res_after_c = r
            print(f"  {lbl} -> {'MANTIDA' if kept else 'DESCARTADA'}: {_fmt_summary(r)}", flush=True)
            lever_log.append({"fase": "Alavanca (c)", "iter": lbl, "status": "MANTIDA" if kept else "DESCARTADA", "res": r, "p": copy.deepcopy(pt)})
        p_best, best_res = p_after_c, res_after_c
        print("MELHOR FINAL:", _fmt_summary(best_res), flush=True)

        # Comparação +12 fixo vs Melhor Escalonado (com demais parâmetros de p_best)
        p_fixed_comp = replace(p_best, scaled_clan_bonus=False)
        res_fixed_comp = evaluate_params(pool, p_fixed_comp, half_duels=hd_mat)

        # 3 Builds por Clã (200 pts, Mesmo Orçamento de TP)
        tp_ref_200 = total_tp_for_points(200)
        builds_200_all: Dict[str, Dict[str, Build3B]] = {}
        for ck in clan_keys:
            pts_c = max_points_for_tp(int(round(tp_ref_200 * (p_best.sem_cla_tp_mult if ck == "sem_cla" else 1.0))))
            builds_200_all[ck] = {
                vn: build_3b(f"{CLANS[ck]['name']} ({vn})", ck, allocate_by_weights(pts_c, w), p_best)
                for vn, w in CLAN_VARIANTS_3B[ck].items()
            }
        var_tasks = []
        for ck in clan_keys:
            for vn, bs in builds_200_all[ck].items():
                for ok in clan_keys:
                    if ok == ck:
                        continue
                    for ov, bo in builds_200_all[ok].items():
                        seed_v = 40000 + clan_keys.index(ck) * 300 + list(CLAN_VARIANTS_3B[ck]).index(vn) * 50 + clan_keys.index(ok) * 10 + list(CLAN_VARIANTS_3B[ok]).index(ov)
                        var_tasks.append((200, 0, f"{ck}:{vn}", f"{ok}:{ov}", bs, bo, seed_v, hd_var))
        var_scores: Dict[Tuple[str, str], List[float]] = {(ck, vn): [] for ck in clan_keys for vn in CLAN_VARIANTS_3B[ck]}
        for _, _, k1, _, wr, _ in pool.map(_worker_pair, var_tasks):
            ck, vn = k1.split(":")
            var_scores[(ck, vn)].append(wr)
        var_rows = []
        for ck in clan_keys:
            scores = []
            for vn, bs in builds_200_all[ck].items():
                ws = var_scores[(ck, vn)]
                scores.append((sum(ws) / len(ws), vn, bs))
            scores.sort(key=lambda x: x[0], reverse=True)
            atual_wr = next(x[0] for x in scores if x[1] == "Atual")
            var_rows.append({
                "cla": CLANS[ck]["name"], "atual": round(atual_wr, 1),
                "melhor": f"{scores[0][1]} ({scores[0][2].eff_vit}/{scores[0][2].eff_tai}/{scores[0][2].eff_agi}/{scores[0][2].eff_esp}/{scores[0][2].eff_nin})",
                "melhor_wr": round(scores[0][0], 1),
                "pior": f"{scores[-1][1]} ({scores[-1][2].eff_vit}/{scores[-1][2].eff_tai}/{scores[-1][2].eff_agi}/{scores[-1][2].eff_esp}/{scores[-1][2].eff_nin})",
                "pior_wr": round(scores[-1][0], 1),
                "amp": round(scores[0][0] - scores[-1][0], 1),
            })

        # Ablação por Clã (200 pts, 2000 duelos/par)
        ablation_specs = [
            ("uchiha", [
                ("Baseline Uchiha", dict()),
                ("- Sem Sharingan", dict(enable_sharingan=False)),
                ("- Sem Passiva Instinto Uchiha", dict(enable_uchiha_passive=False)),
                ("- Sem Bônus de Atributo do Clã", dict(zero_clan_bonus=True)),
            ]),
            ("hyuga", [
                ("Baseline Hyuga", dict()),
                ("- Sem Selamento de Tenketsu", dict(enable_tenketsu_seal=False)),
                ("- Sem Byakugan (ativo completo)", dict(enable_byakugan=False)),
                ("- Sem Passiva Fluxo Tenketsu", dict(enable_hyuga_passive=False)),
            ]),
            ("uzumaki", [
                ("Baseline Uzumaki", dict()),
                ("- Sem Correntes Adamantinas", dict(enable_correntes=False)),
                ("- Sem Fraqueza/Supressão das Correntes", dict(weak2_mult=1.0, chains_nin_suppress_mult=1.0)),
                ("- Sem Passiva Linhagem Vital", dict(enable_uzumaki_passive=False)),
            ]),
            ("senju", [
                ("Baseline Senju", dict()),
                ("- Sem Vitalidade Senju (skill completa)", dict(enable_vitalidade_senju=False)),
                ("- Sem Resistance I", dict(senju_res1_mult=1.0)),
                ("- Sem Passiva Herança Ashura", dict(enable_senju_passive=False)),
            ]),
            ("sem_cla", [
                ("Baseline Sem Clã (+35% TP)", dict()),
                ("- Sem Vantagem de TP (+0% TP)", dict(sem_cla_tp_mult=1.0)),
                ("- Com +20% TP atual", dict(sem_cla_tp_mult=1.20)),
            ]),
        ]
        opps_base = {}
        for ok in clan_keys:
            pts_o = max_points_for_tp(int(round(tp_ref_200 * (p_best.sem_cla_tp_mult if ok == "sem_cla" else 1.0))))
            opps_base[ok] = build_3b(CLANS[ok]["name"], ok, allocate_by_weights(pts_o, CLAN_VARIANTS_3B[ok]["Atual"]), p_best)

        abl_tasks = []
        abl_meta = []
        for target_ck, cfgs in ablation_specs:
            for idx_c, (label, kw) in enumerate(cfgs):
                par_a = replace(p_best, **kw)
                pts_s = max_points_for_tp(int(round(tp_ref_200 * (par_a.sem_cla_tp_mult if target_ck == "sem_cla" else 1.0))))
                b_self = build_3b(CLANS[target_ck]["name"], target_ck, allocate_by_weights(pts_s, CLAN_VARIANTS_3B[target_ck]["Atual"]), par_a)
                abl_meta.append((target_ck, label))
                for ok in clan_keys:
                    if ok == target_ck:
                        continue
                    seed_a = 50000 + clan_keys.index(target_ck) * 200 + idx_c * 20 + clan_keys.index(ok)
                    abl_tasks.append((200, idx_c, f"{target_ck}|{label}", ok, b_self, opps_base[ok], seed_a, hd_abl))

        abl_acc: Dict[Tuple[str, str], List[float]] = {k: [] for k in abl_meta}
        for _, _, k1, _, wr, _ in pool.map(_worker_pair, abl_tasks):
            tck, lbl = k1.split("|", 1)
            abl_acc[(tck, lbl)].append(wr)

        ablation_rows = []
        base_map: Dict[str, float] = {}
        for target_ck, label in abl_meta:
            ws = abl_acc[(target_ck, label)]
            avg_w = sum(ws) / len(ws)
            if target_ck not in base_map:
                base_map[target_ck] = avg_w
            ablation_rows.append({
                "cla": CLANS[target_ck]["name"],
                "config": label,
                "wr": round(avg_w, 1),
                "delta": round(avg_w - base_map[target_ck], 1),
            })

    # Verificação de Metas Relaxadas (Item 2)
    unmet: List[str] = []
    for ck in clan_keys:
        for t, w in zip(tiers, best_res["wr5"][ck]):
            if not (40.0 <= w <= 60.0):
                unmet.append(f"WR Geral {CLANS[ck]['name']} em {t} pts = {w:.1f}% (meta 40.0%–60.0%)")
        d = best_res["deltas5"][ck]
        if d > 15.0:
            unmet.append(f"Variação entre faixas de {CLANS[ck]['name']} = {d:.1f} p.p. (meta <= 15.0 p.p.)")
    for a, b, cname in COUNTER_PAIRS:
        avg_c = best_res["cyc_means"][(a, b)]
        vals_str = ", ".join(f"{t}:{v:.1f}%" for t, v in zip(tiers, best_res["cyc_tiers"][(a, b)]))
        if not (55.0 <= avg_c <= 65.0):
            unmet.append(f"Counter {cname}: média {avg_c:.1f}% ({vals_str}) fora de 55.0%–65.0%")

    # Gerar DOCUMENTACAO_IA/09_PROPOSTA_FASE3B_CLAS.md
    tp_matrices = best_res["tp_matrices"]
    equal_4_matrices = best_res["eq_matrices"]
    tp_pct_lbl = int(round((p_best.sem_cla_tp_mult - 1.0) * 100))
    b_lbl = f"{p_best.clan_bonus_base} + {int(round(p_best.clan_bonus_pct * 100))}%"

    md: List[str] = [
        "# Proposta 3B em Simulação — Rodada Controlada (>= 2000 duelos/par, NÃO alterado no mod)",
        "",
        f"> Gerado por [`scripts/simulate_phase3b_clans.py`](../scripts/simulate_phase3b_clans.py) com **`{hd_mat * 2}` duelos por par** e sementes fixas (`10000 + faixa*20 + i*5 + j`). **Clãs NÃO foram alterados no código Java.**",
        "",
        "## Parâmetros do Melhor Resultado Alcançado",
        f"- **Alavanca (a) — Bônus de clã:** `{'Escalonado (' + b_lbl + ')' if p_best.scaled_clan_bonus else 'Fixo +12 atual'}`",
        f"- **Alavanca (b) — Skills e passivas de clã:** `Senju Vitalidade` (CD `{p_best.senju_cd}s`, custo `{p_best.senju_cost_base} + {p_best.senju_cost_pct_maxck*100:.1f}% CK`, dur `{p_best.senju_buff_dur}s`, cura `{p_best.senju_heal_base_pct*100:.1f}%`, Res I `{p_best.senju_res1_mult:.3f}`), `Herança Ashura` (`+{p_best.senju_hp_pct*100:.1f}% HP`, `+{p_best.senju_def_x:.1f} Def X`), `Uzumaki Correntes` (custo `{p_best.correntes_cost}`, CD `{p_best.correntes_cd}s`, dur `{p_best.correntes_debuff_dur}s`, `-{int(round((1-p_best.weak2_mult)*100))}% melee`, `-{int(round((1-p_best.chains_nin_suppress_mult)*100))}% NIN`), `Linhagem Vital` (`+{p_best.uzumaki_hp_pct*100:.1f}% HP`), `Hyuga Byakugan` (custo `{p_best.byakugan_init_cost}`, upkeep `{p_best.byakugan_upkeep_sec}/s`, `+{p_best.byakugan_melee_bonus*100:.0f}% melee`, `{p_best.byakugan_true_target_hp_pct*100:.2f}% maxHP` interno), `Fluxo Tenketsu` (`+{p_best.hyuga_passive_melee_bonus*100:.0f}% melee`), `Instinto Uchiha` (`+{p_best.uchiha_passive_nin_bonus*100:.0f}% NIN`, `+{p_best.uchiha_passive_dodge_bonus*100:.1f}% esq`).",
        f"- **Alavanca (c) — Sharingan e Selamento Tenketsu:** `Sharingan` (`{p_best.sharingan_dur}s` ativo / `{p_best.sharingan_cd}s` CD, custo `{p_best.sharingan_init_cost}` + `{p_best.sharingan_upkeep_sec}/s`, `{p_best.sharingan_nin_mult:.2f}x NIN`, `+{p_best.sharingan_dodge_bonus*100:.1f}%` esq, `{p_best.sharingan_speed_mult:.2f}x` vel); `Tenketsu` (`{p_best.tenketsu_hits_req}` golpes -> sela `{p_best.tenketsu_seal_dur}s` + `{p_best.tenketsu_drain_pct*100:.1f}%` CK, imunidade `{p_best.tenketsu_immunity_dur}s`).",
        f"- **Sem Clã:** Zero bônus de HP/dano (`+{tp_pct_lbl}%` TP apenas fora de combate no cenário de mesmo orçamento de TP).",
        "",
        "## Histórico das 3 Alavancas (2000 duelos/par, 1 alavanca por vez)",
        "",
        "| Fase | Iteração | Decisão | Score | Uchiha | Hyuga | Uzumaki | Senju | Sem Clã | Counters Médios (H>S / S>Uz / Uz>Uc / Uc>H) |",
        "| :--- | :--- | :--- | ---: | :--- | :--- | :--- | :--- | :--- | :--- |",
    ]
    for entry in lever_log:
        r = entry["res"]
        c_str = " / ".join(f"{r['cyc_means'][(a, b)]:.1f}%" for a, b, _ in COUNTER_PAIRS)
        cols = [f"{min(r['wr5'][ck]):.1f}-{max(r['wr5'][ck]):.1f}% (Δ{r['deltas5'][ck]:.1f})" for ck in ["uchiha", "hyuga", "uzumaki", "senju", "sem_cla"]]
        md.append(f"| {entry['fase']} | {entry['iter']} | **{entry['status']}** | {r['score']:.1f} | " + " | ".join(cols) + f" | {c_str} |")

    md.extend([
        "",
        "## Verificação das Metas Relaxadas (Item 2)",
        f"- **WR 40%–60% em todas as faixas:** {'ATINGIDA' if best_res['pen_wr'] == 0 else 'NÃO ATINGIDA'}",
        f"- **Variação entre faixas <= 15 p.p.:** {'ATINGIDA' if best_res['pen_delta'] == 0 else 'NÃO ATINGIDA'}",
        f"- **Counters médios 55%–65%:** {'ATINGIDA' if not any(not (55.0 <= best_res['cyc_means'][(a, b)] <= 65.0) for a, b, _ in COUNTER_PAIRS) else 'PARCIAL / NÃO ATINGIDA'}",
        "",
        "### Lista de Metas Não Atingidas",
    ])
    if unmet:
        for u in unmet:
            md.append(f"- {u}")
    else:
        md.append("- Nenhuma: todas as metas relaxadas foram atingidas.")

    md.extend(["", "---", "", f"## Matriz Simétrica dos 5 Clãs — Mesmo Orçamento de TP (`+{tp_pct_lbl}% TP` Sem Clã, 2000 duelos/par)", ""])
    for tier in tiers:
        tp_ref = total_tp_for_points(tier)
        sem_pts = max_points_for_tp(int(round(tp_ref * p_best.sem_cla_tp_mult)))
        md.append(f"### Faixa {tier} pts (Clãs = {tier} pts | Sem Clã = {sem_pts} pts com +{tp_pct_lbl}% TP)")
        md.append("")
        md.append("| Clã A \\ Clã B | " + " | ".join(CLANS[c]["name"] for c in clan_keys) + " | **WR Geral (4 oponentes)** |")
        md.append("| :--- | " + " | ".join("---:" for _ in clan_keys) + " | ---: |")
        for c1 in clan_keys:
            cells = []
            non_m = []
            for c2 in clan_keys:
                wr, dur = tp_matrices[tier][(c1, c2)]
                cells.append(f"{wr:.1f}% ({dur:.1f}s)")
                if c1 != c2:
                    non_m.append(wr)
            md.append(f"| **{CLANS[c1]['name']}** | " + " | ".join(cells) + f" | **{sum(non_m)/len(non_m):.1f}%** |")
        md.append("")

    md.extend(["## Matriz dos 4 Clãs — Mesma Faixa de Pontos (Ciclo de Counters, 2000 duelos/par)", ""])
    for tier in tiers:
        md.append(f"### Faixa {tier} pts (4 Clãs)")
        md.append("")
        md.append("| Clã A \\ Clã B | " + " | ".join(CLANS[c]["name"] for c in four_clans) + " | **WR Geral** |")
        md.append("| :--- | " + " | ".join("---:" for _ in four_clans) + " | ---: |")
        for c1 in four_clans:
            cells = []
            non_m = []
            for c2 in four_clans:
                wr, dur = equal_4_matrices[tier][(c1, c2)]
                cells.append(f"{wr:.1f}% ({dur:.1f}s)")
                if c1 != c2:
                    non_m.append(wr)
            md.append(f"| **{CLANS[c1]['name']}** | " + " | ".join(cells) + f" | **{sum(non_m)/len(non_m):.1f}%** |")
        md.append("")

    md.extend([
        "---",
        "",
        f"## Estabilidade Entre Faixas: Bônus Fixo `+12` vs Escalonado (`{b_lbl}`)",
        "",
        "| Modelo de Bônus | Clã | 50 pts | 100 pts | 200 pts | 400 pts | Variação (Máx−Mín) |",
        "| :--- | :--- | ---: | ---: | ---: | ---: | ---: |",
    ])
    for mode_lbl, robj in [("Bônus Fixo +12", res_fixed_comp), (f"Escalonado ({b_lbl})", best_res)]:
        for ck in clan_keys:
            vals = [round(v, 1) for v in robj["wr5"][ck]]
            md.append(f"| {mode_lbl} | **{CLANS[ck]['name']}** | {vals[0]}% | {vals[1]}% | {vals[2]}% | {vals[3]}% | **{round(max(vals) - min(vals), 1)} p.p.** |")

    md.extend([
        "",
        "---",
        "",
        "## 3 Builds por Clã (200 pts — Atual, Dano e Defesa)",
        "",
        "| Clã | WR Atual | Melhor Build (Stats) | WR Melhor | Pior Build (Stats) | WR Pior | Amplitude |",
        "| :--- | ---: | :--- | ---: | :--- | ---: | ---: |",
    ])
    for r in var_rows:
        md.append(f"| **{r['cla']}** | {r['atual']}% | {r['melhor']} | **{r['melhor_wr']}%** | {r['pior']} | {r['pior_wr']}% | {r['amp']} p.p. |")

    md.extend([
        "",
        "---",
        "",
        "## Ablação por Clã (200 pts — 2000 duelos/par)",
        "",
        "| Clã | Configuração Testada | WR Geral | Δ WR (p.p.) |",
        "| :--- | :--- | ---: | ---: |",
    ])
    for r in ablation_rows:
        md.append(f"| **{r['cla']}** | {r['config']} | **{r['wr']}%** | {r['delta']:+.1f} |")

    out_path = os.path.join(out_dir, "09_PROPOSTA_FASE3B_CLAS.md")
    with open(out_path, "w", encoding="utf-8") as f:
        f.write("\n".join(md))
    print("Simulação 3B Clãs concluída:", out_path)


def best_b4_params() -> Params3B:
    return Params3B(
        scaled_clan_bonus=False,
        sem_cla_tp_mult=1.35,
        senju_cd=15.5, senju_cost_base=18.0, senju_buff_dur=5.0, senju_heal_base_pct=0.068,
        senju_regen2_pct_sec=0.006, senju_res1_mult=0.90, senju_hp_pct=0.032, senju_def_x=7.8,
        correntes_cost=28.0, correntes_cd=7.8, correntes_debuff_dur=4.5,
        correntes_base=4.0, correntes_esp_coef=0.19, correntes_nin_coef=0.20,
        weak2_mult=0.76, chains_nin_suppress_mult=0.70, uzumaki_hp_pct=0.075,
        byakugan_init_cost=16.0, byakugan_upkeep_sec=1.0, byakugan_melee_bonus=0.06,
        byakugan_true_target_hp_pct=0.0050, byakugan_drain_base=0.0, byakugan_drain_pct=0.015,
        hyuga_passive_melee_bonus=0.12,
        uchiha_passive_nin_bonus=0.06, uchiha_passive_dodge_bonus=0.02,
    )


def run_diagnostics() -> None:
    hd_diag = 1000  # 2000 duelos por par
    tiers = [50, 100, 200, 400]
    clan_keys = list(CLANS.keys())
    out_dir = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "DOCUMENTACAO_IA")
    p_b4 = best_b4_params()
    workers = min(16, os.cpu_count() or 8)

    # 1) Diagnóstico Hyuga em 400 pts (Ablação detalhada + Defesa + Telemetria de Chakra)
    tp_ref_400 = total_tp_for_points(400)
    opps_400: Dict[str, Build3B] = {}
    opps_400_nodef: Dict[str, Build3B] = {}
    for ok in clan_keys:
        if ok == "hyuga":
            continue
        pts_o = max_points_for_tp(int(round(tp_ref_400 * (p_b4.sem_cla_tp_mult if ok == "sem_cla" else 1.0))))
        bo = build_3b(CLANS[ok]["name"], ok, allocate_by_weights(pts_o, CLAN_VARIANTS_3B[ok]["Atual"]), p_b4)
        opps_400[ok] = bo
        opps_400_nodef[ok] = replace(bo, dmg_red_mult=1.0)

    hyuga_variants_400 = [
        ("Baseline Hyuga (b.4) — Atual (100/148/82/82/0)", p_b4, "Atual", False),
        ("- Sem Byakugan (ativo completo)", replace(p_b4, enable_byakugan=False), "Atual", False),
        ("- Sem Dreno de Chakra (Byakugan + Tenketsu)", replace(p_b4, byakugan_drain_base=0.0, byakugan_drain_pct=0.0, tenketsu_drain_pct=0.0), "Atual", False),
        ("- Sem Palma / Punho Gentil interno (0.50% maxHP)", replace(p_b4, byakugan_true_target_hp_pct=0.0), "Atual", False),
        ("- Sem Selamento de Tenketsu", replace(p_b4, enable_tenketsu_seal=False), "Atual", False),
        ("- Sem Passiva Fluxo Tenketsu (clã)", replace(p_b4, enable_hyuga_passive=False), "Atual", False),
        ("- Sem Todas as Passivas do Hyuga", replace(p_b4, disable_all_passives=True), "Atual", False),
        ("- Sem Defesa 100/(100+X) dos adversários", p_b4, "Atual", True),
        ("Build Defesa Hyuga (181/104/42/85/0)", p_b4, "Defesa", False),
    ]

    with concurrent.futures.ProcessPoolExecutor(max_workers=workers) as pool:
        h_tasks = []
        for idx_h, (lbl, ph, vkey, use_nodef) in enumerate(hyuga_variants_400):
            bh = build_3b(f"Hyuga ({vkey})", "hyuga", allocate_by_weights(400, CLAN_VARIANTS_3B["hyuga"][vkey]), ph)
            omap = opps_400_nodef if use_nodef else opps_400
            for ok, bo in omap.items():
                seed_h = 60000 + idx_h * 50 + clan_keys.index(ok)
                h_tasks.append((400, idx_h, lbl, ok, bh, bo, seed_h, hd_diag))

        h_results: Dict[Tuple[int, str], Tuple[float, float]] = {}
        for _, kind_idx, _, ok, wr, dur in pool.map(_worker_pair, h_tasks):
            h_results[(kind_idx, ok)] = (wr, dur)

        # 2) Diagnóstico Sem Clã: mult = 1.00 (sem multiplicador) e mult = 1.20 (valor atual do mod)
        p_sem_100 = replace(p_b4, sem_cla_tp_mult=1.00)
        p_sem_120 = replace(p_b4, sem_cla_tp_mult=1.20)
        res_sem_100 = evaluate_params(pool, p_sem_100, half_duels=hd_diag)
        res_sem_120 = evaluate_params(pool, p_sem_120, half_duels=hd_diag)

    # Telemetria de chakra do Hyuga 400 pts contra cada adversário (200 duelos determinísticos por oponente)
    bh_base = build_3b("Hyuga (Atual)", "hyuga", allocate_by_weights(400, CLAN_VARIANTS_3B["hyuga"]["Atual"]), p_b4)
    ck_rows = []
    for ok, bo in opps_400.items():
        n_tel = 200
        durs, drained, ck_end, ck_min, oom_cnt, hits, seals = 0.0, 0.0, 0.0, 0.0, 0, 0.0, 0.0
        for i in range(n_tel):
            tel: Dict[str, float] = {}
            first = 1 if (i % 2 == 0) else 2
            _, dur = simulate_pvp_3b(bh_base, bo, random.Random(70000 + clan_keys.index(ok) * 1000 + i), first_actor=first, telemetry=tel)
            durs += dur
            drained += tel["opp_ck_drained"]
            ck_end += tel["opp_ck_end"]
            ck_min += tel["opp_min_ck"]
            oom_cnt += 1 if tel["opp_min_ck"] < 16.0 else 0
            hits += tel["atk_melee_hits"]
            seals += tel["opp_seals"]
        ck_rows.append({
            "opp": CLANS[ok]["name"],
            "max_ck": round(bo.max_chakra, 0),
            "regen_s": round(bo.regen_sec, 1),
            "dur": round(durs / n_tel, 1),
            "hits": round(hits / n_tel, 1),
            "seals": round(seals / n_tel, 2),
            "drained": round(drained / n_tel, 1),
            "ck_end": round(ck_end / n_tel, 1),
            "ck_min": round(ck_min / n_tel, 1),
            "oom_pct": round(100.0 * oom_cnt / n_tel, 1),
        })

    # Montar DOCUMENTACAO_IA/10_DIAGNOSTICOS_3B.md
    md: List[str] = [
        "# Diagnósticos 3B (Somente Simulação — 2000 duelos/par, semente fixa)",
        "",
        "> Gerado por [`scripts/simulate_phase3b_clans.py`](../scripts/simulate_phase3b_clans.py) (`--diagnose`) sobre o estado `(b.4)`. **Nenhum arquivo do mod foi alterado.**",
        "",
        "## 1) Diagnóstico Hyuga em 400 pts (WR base = 23.5%)",
        "",
        "### Ablação de Componentes + Build Defesa (400 pts, 2000 duelos/par)",
        "",
        "| Configuração Hyuga | WR Geral | Δ WR vs Base | vs Sem Clã | vs Uchiha | vs Uzumaki | vs Senju |",
        "| :--- | ---: | ---: | ---: | ---: | ---: | ---: |",
    ]
    base_h_wr: Optional[float] = None
    opp_order = ["sem_cla", "uchiha", "uzumaki", "senju"]
    for idx_h, (lbl, _, _, _) in enumerate(hyuga_variants_400):
        wrs = [h_results[(idx_h, ok)][0] for ok in opp_order]
        avg_h = sum(wrs) / len(wrs)
        if base_h_wr is None:
            base_h_wr = avg_h
        md.append(
            f"| {lbl} | **{avg_h:.1f}%** | {avg_h - base_h_wr:+.1f} p.p. | "
            + " | ".join(f"{w:.1f}%" for w in wrs)
            + " |"
        )

    md.extend([
        "",
        "### Telemetria de Chakra dos Oponentes em 400 pts (Hyuga Atual vs Cada Oponente)",
        "",
        "| Oponente | CK Máx | Regen Passiva | Duração Média | Golpes Hyuga | Selamentos | CK Drenado | CK Mínimo | CK no Fim | % Lutas sem CK (<16) |",
        "| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
    ])
    for r in ck_rows:
        md.append(
            f"| **{r['opp']}** | {r['max_ck']:.0f} | {r['regen_s']:.1f}/s | {r['dur']:.1f}s | {r['hits']:.1f} | {r['seals']:.2f} | "
            f"{r['drained']:.0f} | {r['ck_min']:.0f} | {r['ck_end']:.0f} | **{r['oom_pct']:.1f}%** |"
        )

    md.extend([
        "",
        "---",
        "",
        "## 2) Diagnóstico Sem Clã — Comparação sem_cla_tp_mult (`1.00`, `1.20` e `1.35`, 2000 duelos/par)",
        "",
        "| Cenário TP Sem Clã | 50 pts (pts Sem Clã) | 100 pts (pts Sem Clã) | 200 pts (pts Sem Clã) | 400 pts (pts Sem Clã) | Variação (Máx−Mín) |",
        "| :--- | ---: | ---: | ---: | ---: | ---: |",
    ])
    for lbl_s, m_val, res_s in [("Sem multiplicador (`1.00`)", 1.00, res_sem_100), ("Valor do mod (`1.20`)", 1.20, res_sem_120)]:
        pts_list = [max_points_for_tp(int(round(total_tp_for_points(t) * m_val))) for t in tiers]
        vals = res_s["wr5"]["sem_cla"]
        d_s = res_s["deltas5"]["sem_cla"]
        cells = [f"{w:.1f}% ({pt} pts)" for w, pt in zip(vals, pts_list)]
        md.append(f"| {lbl_s} | " + " | ".join(cells) + f" | **{d_s:.1f} p.p.** |")

    md.extend(["", "### Matrizes Completas (5 Clãs) para `1.00` e `1.20` (2000 duelos/par)", ""])
    for lbl_s, m_val, res_s in [("sem_cla_tp_mult = 1.00 (Sem bônus TP)", 1.00, res_sem_100), ("sem_cla_tp_mult = 1.20 (Valor do mod)", 1.20, res_sem_120)]:
        md.append(f"#### {lbl_s}")
        md.append("")
        md.append("| Faixa | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju |")
        md.append("| :--- | ---: | ---: | ---: | ---: | ---: |")
        for idx_t, t in enumerate(tiers):
            md.append(
                f"| **{t} pts** | "
                + " | ".join(f"{res_s['wr5'][ck][idx_t]:.1f}%" for ck in clan_keys)
                + " |"
            )
        md.append("")

    out_path = os.path.join(out_dir, "10_DIAGNOSTICOS_3B.md")
    with open(out_path, "w", encoding="utf-8") as f:
        f.write("\n".join(md))
    print("Diagnósticos 3B concluídos:", out_path)


if __name__ == "__main__":
    if "--diagnose" in sys.argv:
        run_diagnostics()
    else:
        main()
